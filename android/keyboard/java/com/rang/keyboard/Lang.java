package com.rang.keyboard;
import java.io.*;import java.util.*;
/** The word lists, suggestions and autocorrect. No Android classes, so it can be tested on a desktop. */
final class Lang {
  /** Where a letter was touched, in key widths and row heights. */
  static final class Tap{final char c;final float x,y;Tap(char c,float x,float y){this.c=c;this.x=x;this.y=y;}}
  static final class Found{final List<String> show=new ArrayList<>();/** What space will turn the word into, or null. */String fix;/** How much better another word fits the sentence than the real word that was typed. */float better;}
  private static final class W{final String s,show;final int z;final boolean offer,indian;W(String s,String show,int z,boolean offer,boolean indian){this.s=s;this.show=show;this.z=z;this.offer=offer;this.indian=indian;}}
  private static final class Hit{W w;float cost,score;}
  /** Short forms that are only ever missing an apostrophe, and pairs people write as one word. */
  private static final Map<String,String> FIX=new HashMap<>();
  static{String[] f=("i=I im=I'm ive=I've dont=don't doesnt=doesn't didnt=didn't cant=can't wont=won't isnt=isn't arent=aren't wasnt=wasn't werent=weren't hasnt=hasn't havent=haven't hadnt=hadn't couldnt=couldn't wouldnt=wouldn't shouldnt=shouldn't "
      +"thats=that's whats=what's theres=there's hes=he's shes=she's youre=you're theyre=they're youve=you've weve=we've theyve=they've youll=you'll theyll=they'll itll=it'll wheres=where's hows=how's whos=who's lets=let's "
      +"alot=a_lot aswell=as_well infact=in_fact atleast=at_least incase=in_case eachother=each_other thankyou=thank_you panner=paneer panneer=paneer paner=paneer pannir=paneer payed=paid").split(" ");for(String s:f){int i=s.indexOf('=');FIX.put(s.substring(0,i),s.substring(i+1).replace('_',' '));}}

  private volatile W[] words=new W[0];private volatile Map<String,W> set=new HashMap<>();private volatile String bi="";Sense sense=new Sense();/** Words that count as known, from calm. */Set<String> mine=Collections.emptySet();
  Learn learn;boolean indian=true,own=true;/** Words never to offer or to correct to, in lower case. */Set<String> blocked=Collections.emptySet();
  private boolean no(String s){return!blocked.isEmpty()&&blocked.contains(s.toLowerCase(Locale.ENGLISH));}
  /** Middles of the letter keys, from the keyboard on screen. */
  float[][] mid=new float[26][];

  void load(InputStream w,InputStream ind,InputStream next)throws IOException{List<W> l=new ArrayList<>(52000);Map<String,W> m=new HashMap<>(80000);
    try(BufferedReader r=new BufferedReader(new InputStreamReader(w,"UTF-8"))){String s;while((s=r.readLine())!=null){int i=s.indexOf(' ');if(i<1)continue;boolean no=s.charAt(0)=='!';String show=s.substring(no?1:0,i);W x=new W(show.toLowerCase(Locale.ENGLISH),show,Integer.parseInt(s.substring(i+1)),!no,false);l.add(x);m.put(x.s,x);}}
    try(BufferedReader r=new BufferedReader(new InputStreamReader(ind,"UTF-8"))){String s;while((s=r.readLine())!=null){if(s.isEmpty())continue;String k=s.toLowerCase(Locale.ENGLISH);W old=m.get(k);if(old!=null)l.remove(old);W x=new W(k,s,Math.max(37,old==null?0:old.z),true,old==null||!old.offer);l.add(x);m.put(k,x);}}
    l.sort((a,b)->b.z-a.z);try(BufferedReader r=new BufferedReader(new InputStreamReader(next,"UTF-8"))){String s=r.readLine();if(s!=null)bi=s;}set=m;words=l.toArray(new W[0]);}

  int[] next(char prev){prev=Character.toLowerCase(prev);int p=prev>='a'&&prev<='z'?prev-'a'+1:0;int[] o=new int[26];String b=bi;if(b.length()==702)for(int i=0;i<26;i++)o[i]=b.charAt(26*p+i)-'0';return o;}
  boolean knows(String l){W w=set.get(l);return w!=null&&(indian||!w.indian)||mine.contains(l)||own&&learn!=null&&learn.knows(l);}
  /** Hinglish or Marathi, and not a name or an English word. */
  boolean mixed(String l){W w=set.get(l);return w!=null&&w.indian&&w.show.equals(w.s);}
  /** A copy for another thread. It shares the lists, doesn't learn, and takes your words as they are now. */
  Lang calm(Set<String> mine,boolean indian,Set<String> blocked){Lang c=new Lang();c.words=words;c.set=set;c.bi=bi;c.sense=sense;c.mine=mine;c.own=false;c.indian=indian;c.blocked=blocked;String[] rows={"qwertyuiop","asdfghjkl","zxcvbnm"};for(int i=0;i<3;i++)for(int k=0;k<rows[i].length();k++){int q=rows[i].charAt(k)-'a';c.mid[q]=new float[]{k+.5f+(i==0?0:i==1?.5f:1.5f),i+.5f};}return c;}

  /** A lower case word as it should be written, or null if it is neither in the lists nor one of yours. */
  String show(String l){if(no(l))return null;W w=set.get(l);if(w!=null&&(indian||!w.indian))return w.show.equals("i")||w.show.startsWith("i'")?"I"+w.show.substring(1):w.show;return own&&learn!=null&&learn.knows(l)?l:null;}

  /** What was typed, then the fix, then the likeliest completions. taps may be null. */
  Found look(String typed,List<Tap> taps,boolean auto){return look(typed,taps,auto,null);}
  /** at is what comes before the word, or null. */
  Found look(String typed,List<Tap> taps,boolean auto,Follow.Spot at){Sense.Now now=at==null?null:sense.after(at,own?learn:null);Found f=new Found();boolean abc=typed.isEmpty()||typed.charAt(0)<0x900||typed.charAt(0)>0x97f;String l=typed.toLowerCase(Locale.ENGLISH);f.show.add(typed);if(l.isEmpty())return f;boolean food=indian&&Food.near(at);String quick=FIX.get(l);if(quick==null&&indian&&at!=null&&at.one!=null)quick=Food.meant((at.two==null?"":at.two+" ")+at.one,l,"");boolean mine=learn!=null&&own&&learn.knows(l);
    LinkedHashSet<String> o=new LinkedHashSet<>();
    if(quick!=null&&no(quick))quick=null;if(quick!=null&&!mine){String s=l.equals("i")?quick:cased(typed,quick);if(!s.equals(typed)){if(auto)f.fix=s;o.add(s);}}
    else if(abc&&l.length()>(now==null?2:1)&&!knows(l)){List<Hit> h=near(l,taps,now,food);if(!h.isEmpty()){Hit a=h.get(0);if(auto&&!drawn(l)&&sure(l,h,now,food)&&!shouty(typed))f.fix=cased(typed,a.w.show);for(int i=0;i<h.size()&&i<2;i++)if(h.get(i).cost<6.5f&&(l.length()>2||f.fix!=null))o.add(cased(typed,h.get(i).w.show));}}
    else if(abc&&now!=null&&now.known&&!mine&&!shouty(typed)){W w=meant(l,taps,now,f);if(w!=null){String s=cased(typed,w.show);if(f.better>=REAL&&auto)f.fix=s;o.add(s);}}
    if(o.size()<2&&own&&learn!=null)for(String w:learn.mine()){if(o.size()>=2)break;if(w.length()>l.length()&&w.startsWith(l)&&!no(w))o.add(cased(typed,w));}
    W same=set.get(l);if(same!=null&&same.offer&&(indian||!same.indian)&&!same.show.equals(same.s)&&!no(l))o.add(cased(typed,same.show));
    W[] top=new W[3];float[] best={-1,-1,-1};int more=3-o.size();for(W w:words){if(more<=0||w.z*.1f+(now==null?0:3)<=best[more-1])break;if(!w.offer||w.s.length()<=l.length()||w.indian&&!indian||!w.s.startsWith(l)||no(w.s))continue;
      float v=now==null?w.z*.1f:now.score(w.s,w.z*.1f);for(int i=0;i<more;i++)if(v>best[i]){for(int k=more-1;k>i;k--){best[k]=best[k-1];top[k]=top[k-1];}best[i]=v;top[i]=w;break;}}
    for(W w:top)if(w!=null)o.add(cased(typed,w.show));
    for(String s:o)if(f.show.size()<3&&!f.show.contains(s))f.show.add(s);return f;}
  /** The word that was meant when l is a real word but doesn't fit the sentence, or null. */
  private W meant(String l,List<Tap> taps,Sense.Now now,Found f){W me=set.get(l);if(me==null||me.indian||!me.offer&&l.length()<3)return null;float mine=now.score(l,me.z*.1f);W best=null;float top=HINT;Set<String> mix=Sense.mix(l);
    if(l.length()>2)for(Hit h:near(l,taps,now)){if(h.w==me||h.w.indian||h.cost>4.2f||!now.seen(h.w.s))continue;float v=(now.score(h.w.s,h.w.z*.1f)-mine)*UNIT-h.cost;if(v>top){top=v;best=h.w;}}
    for(String s:mix){W w=set.get(s);if(w==null||no(s)||!now.seen(s))continue;float v=(now.score(s,w.z*.1f)-mine)*UNIT-1.2f;if(v>top){top=v;best=w;}}
    f.better=top;return best;}
  /** What the finished word w should have been, now that next has followed it, or null when it is fine. at is what comes before w. All in small letters. */
  String back(Follow.Spot at,String w,String next){W me=set.get(w),to=set.get(next);if(me==null||to==null||me.indian||to.indian||own&&learn!=null&&learn.knows(w))return null;String s=sense.back(at,w,next);if(s==null&&w.length()>2&&!w.equals(next)&&sense.common(next)){Sense.Now now=sense.after(at,null);if(now==null)return null;
      Follow.Spot b=at;float mine=sense.both(now,b,w,next),top=BACK;for(Hit h:near(w,null,now)){if(h.w==me||h.w.indian||h.cost>4.2f||!sense.has(h.w.s)||!sense.pair(h.w.s,next))continue;float v=(sense.both(now,b,h.w.s,next)-mine)*UNIT-h.cost;if(v>top){top=v;s=h.w.s;}}}
    return s==null||no(s)?null:show(s);}
  static float BACK=3f;
  /** One step of ten in how common a word is, in the same coin as a missed touch. */
  private static final float UNIT=1.27f;
  /** From here a real word is changed, and from here another is offered next to it. */
  static float REAL=3f,HINT=.8f;
  /** The likeliest words for a swipe across the letters, best first. */
  List<String> glide(float[] xs,float[] ys,int n,float tall){return glide(xs,ys,n,tall,null);}
  List<String> glide(float[] xs,float[] ys,int n,float tall,Follow.Spot at){Sense.Now now=at==null?null:sense.after(at,own?learn:null);Glide g=new Glide(xs,ys,n,mid,tall,4);for(W w:words)if(w.offer&&(indian||!w.indian)&&!no(w.s))g.add(w.s,w.show,now==null?w.z:Math.round(10*now.score(w.s,w.z*.1f)));
    if(own&&learn!=null)for(String s:learn.mine())if(!set.containsKey(s)&&!no(s))g.add(s,s,42);return g.words();}
  /** Capitals inside a word are deliberate: a name, a code or an abbreviation. */
  private static boolean shouty(String t){for(int i=1;i<t.length();i++)if(Character.isUpperCase(t.charAt(i)))return!t.equals(t.toUpperCase(Locale.ENGLISH))||t.length()<5;return false;}
  /** "yesss", "hmmm": stretched on purpose. */
  private static boolean drawn(String l){for(int i=2;i<l.length();i++)if(l.charAt(i)==l.charAt(i-1)&&l.charAt(i)==l.charAt(i-2))return true;return false;}
  /** Close enough, common enough, and clearly ahead of the next best word. */
  private static boolean sure(String l,List<Hit> h,Sense.Now now,boolean food){Hit a=h.get(0);int n=l.length();
    if(n==2)return now!=null&&now.seen(a.w.s)&&a.cost<=2.8f&&now.score(a.w.s,a.w.z*.1f)>=5.9f&&(h.size()<2||h.get(1).score-a.score>1f);
    float most=n==3?2.7f:n==4?3.4f:n==5?4f:n<8?5.2f:6.4f;float z=now==null?a.w.z:Math.max(a.w.z,10*now.score(a.w.s,a.w.z*.1f));if(food&&Food.dish(a.w.s))z=Math.max(z,FOOD);if(z>65&&now!=null&&now.seen(a.w.s))most+=.8f;if(a.cost>most||z<(n<=4?42:n<=5?36:30))return false;return h.size()<2||h.get(1).score-a.score>(n<=4?.7f:.35f);}

  private List<Hit> near(String l,List<Tap> taps,Sense.Now now){return near(l,taps,now,false);}
  /** How common a food is after another. */private static final int FOOD=58;
  private List<Hit> near(String l,List<Tap> taps,Sense.Now now,boolean food){int n=l.length();if(n>24)return Collections.emptyList();float[][] sub=costs(l,taps);List<Hit> best=new ArrayList<>();float cut=9;float[] a=new float[27],b=new float[27],c=new float[27];int span=n<4?1:2;
    for(W w:words){if(!w.offer||w.indian&&!indian||no(w.s)||far(w.s,l,sub,span))continue;float z=now==null?w.z:now.score(w.s,w.z*.1f)*10;if(food&&z<FOOD&&Food.dish(w.s))z=FOOD;cut=add(best,w,z,w.s,l,sub,a,b,c,span,cut);}
    if(own&&learn!=null)for(String s:learn.mine())if(!set.containsKey(s)&&!no(s)&&!far(s,l,sub,span))cut=add(best,new W(s,s,42,true,false),now==null?42:now.score(s,4.2f)*10,s,l,sub,a,b,c,span,cut);return best;}
  /** Too long, too short or too different at the start to be worth a closer look. */
  private static boolean far(String s,String l,float[][] sub,int span){int m=s.length(),n=l.length();if(m>25||Math.abs(m-n)>span)return true;char f=s.charAt(0);return f!=l.charAt(0)&&(f<'a'||f>'z'||sub[0][f-'a']>3.4f)&&(n<2||f!=l.charAt(1));}
  private float add(List<Hit> best,W w,float z,String s,String l,float[][] sub,float[] a,float[] b,float[] c,int span,float cut){float base=(70-z)*.127f;if(base>=cut)return cut;
    float d=dist(l,s,sub,a,b,c,cut-base);float t=d+base;if(t>=cut)return cut;Hit h=new Hit();h.w=w;h.cost=d;h.score=t;int i=0;while(i<best.size()&&best.get(i).score<=t)i++;best.add(i,h);if(best.size()>3)best.remove(3);return best.size()<3?9:best.get(2).score;}
  /** sub[i][k]: how unlikely it is that touch i was meant for letter k. */
  private float[][] costs(String l,List<Tap> taps){boolean t=taps!=null&&taps.size()==l.length();float[][] o=new float[l.length()][26];
    for(int i=0;i<o.length;i++){int me=l.charAt(i)-'a';float x,y;boolean ok=me>=0&&me<26;if(t){x=taps.get(i).x;y=taps.get(i).y;}else if(ok&&mid[me]!=null){x=mid[me][0];y=mid[me][1];}else{x=y=-9;}
      for(int k=0;k<26;k++){if(k==me){o[i][k]=0;continue;}float v=5.5f;if(mid[k]!=null){float dx=x-mid[k][0],dy=y-mid[k][1];v=Math.min(5.5f,.55f+2.2f*(dx*dx+dy*dy));}if(ok&&learn!=null)v=Math.max(.5f,v-learn.eager(me,k));o[i][k]=v;}}return o;}
  /** Edit distance weighted by the touches: swapped, missed, doubled and extra letters each have their own price. */
  private static float dist(String t,String s,float[][] sub,float[] p2,float[] p,float[] q,float cut){int n=t.length(),m=s.length();for(int j=0;j<=m;j++)p[j]=j==0?0:p[j-1]+miss(s,j-1);
    for(int i=1;i<=n;i++){char a=t.charAt(i-1);q[0]=p[0]+3.4f;float low=q[0];for(int j=1;j<=m;j++){char b=s.charAt(j-1);float v=p[j-1]+(a==b?0:b>='a'&&b<='z'?sub[i-1][b-'a']+(i==1?.8f:0):6);
        v=Math.min(v,p[j]+(i>1&&t.charAt(i-2)==a?1.9f:i>1&&a>='a'&&a<='z'&&t.charAt(i-2)>='a'&&t.charAt(i-2)<='z'&&sub[i-1][t.charAt(i-2)-'a']<2.4f?2.6f:3.4f));v=Math.min(v,q[j-1]+miss(s,j-1));
        if(i>1&&j>1&&a==s.charAt(j-2)&&b==t.charAt(i-2)&&a!=b)v=Math.min(v,p2[j-2]+2.3f);q[j]=v;if(v<low)low=v;}
      if(low>=cut)return 99;float[] z=p2;p2=p;p=q;q=z;}return p[m];}
  private static float miss(String s,int j){char c=s.charAt(j);return c=='\''?1:j>0&&s.charAt(j-1)==c?1.8f:3f;}

  static String cased(String w,String x){if(w.length()>1&&w.equals(w.toUpperCase(Locale.ENGLISH)))return x.toUpperCase(Locale.ENGLISH);
    if(x.equals("i")||x.startsWith("i'")||Character.isUpperCase(w.charAt(0)))return Character.toUpperCase(x.charAt(0))+x.substring(1);return x;}
}
