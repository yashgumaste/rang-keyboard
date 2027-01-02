package com.rang.keyboard;
import java.io.*;import java.nio.charset.StandardCharsets;import java.util.*;
/** Knows how likely a word is after the ones before it, and puts right words that are easily mixed up. No Android classes, so it can be tested on a desktop. */
final class Sense {
  /** The words that follow one word, or two: their numbers, in order, and how likely each is. */
  private static final class Row{char[] w;byte[] q;}
  private volatile Map<String,Integer> at=Collections.emptyMap();private byte[] usual=new byte[0];private Row[] one=new Row[0];private Map<Integer,Row> two=Collections.emptyMap();
  /** A word that is common in its own right but was never seen here is a little less likely than usual. */
  static float UNSEEN=.35f;

  /** The file is described in prototype-src/sense.py. */
  void load(InputStream in)throws IOException{try(DataInputStream d=new DataInputStream(new BufferedInputStream(in,1<<16))){int n=d.readInt();Map<String,Integer> m=new HashMap<>(n*2);ByteArrayOutputStream b=new ByteArrayOutputStream(24);
      for(int i=0;i<n;i++){b.reset();int c;while((c=d.readUnsignedByte())!='\n')b.write(c);m.put(new String(b.toByteArray(),StandardCharsets.UTF_8),i);}
      byte[] u=new byte[n];d.readFully(u);Row[] o=new Row[n];for(int i=d.readInt();i>0;i--){int k=d.readUnsignedShort();o[k]=row(d);}
      int t=d.readInt();Map<Integer,Row> w=new HashMap<>(t*2);while(t-->0){int k=d.readInt();w.put(k,row(d));}usual=u;one=o;two=w;at=m;}}
  private static Row row(DataInputStream d)throws IOException{Row r=new Row();int n=d.readUnsignedShort();r.w=new char[n];byte[] b=new byte[n*2];d.readFully(b);for(int i=0;i<n;i++)r.w[i]=(char)((b[2*i]&255)<<8|b[2*i+1]&255);r.q=new byte[n];d.readFully(r.q);return r;}
  private static int in(Row r,int w){if(r==null)return 0;int i=Arrays.binarySearch(r.w,(char)w);return i<0?0:r.q[i]&255;}

  /** What comes after certain words, "^" being the start of a sentence. Scores are like word frequencies: 7 is one word in a hundred, 4 one in a hundred thousand. */
  final class Now{private final Row a,b;/** The word before is one Rang has read about. */final boolean known;private Map<String,Integer> own=Collections.emptyMap();
    private Now(Row a,Row b){this.a=a;this.b=b;known=a!=null&&a.w.length>=8;}
    /** The score of w, in small letters. z is its usual score. */
    float score(String w,float z){Integer i=at.get(w);int q=i==null?0:in(b,i);if(q==0&&i!=null)q=in(a,i);float s=q>0?q/28f:known?z-UNSEEN:z;Integer n=own.get(w);return n!=null&&n>=2?Math.max(s,Math.min(7.6f,6.2f+.12f*n)):s;}
    float score(String w){Integer i=at.get(w);return score(w,i==null?0:(usual[i]&255)/28f);}
    /** Whether w is known to come here, so not only guessed from how common it is. */
    boolean seen(String w){Integer i=at.get(w);return i!=null&&(in(b,i)>0||in(a,i)>0)||own.containsKey(w);}
  }
  /** own: your own pairs, or null. Null when nothing is known about the words before. */
  Now after(Follow.Spot s,Learn own){if(s==null||s.one==null)return null;Integer b=at.get(s.one),a=s.two==null?null:at.get(s.two);Now n=new Now(b==null?null:one[b],a==null||b==null?null:two.get(a<<16|b));
    if(own!=null){n.own=own.after(s.one);if(s.two!=null){Map<String,Integer> m=new HashMap<>(n.own);for(Map.Entry<String,Integer> e:own.after(s.two+" "+s.one).entrySet())m.merge(e.getKey(),2*e.getValue(),Integer::sum);n.own=m;}}
    return n.a==null&&n.b==null&&n.own.isEmpty()?null:n;}
  /** The number of a word here, or null. */Integer number(String w){return at.get(w);}
  float usual(String w){return(usual[at.get(w)]&255)/28f;}
  boolean has(String w){return at.containsKey(w);}

  /** Words people mix up, whatever keys they are on. */
  private static final String[][] MIX={{"to","too"},{"then","than"},{"your","you're"},{"its","it's"},{"there","their","they're"},{"form","from"},{"of","off"},{"lose","loose"},{"were","where","we're"},{"weather","whether"},{"quite","quiet"},{"advice","advise"},{"affect","effect"},{"accept","except"},{"hear","here"},{"know","now"},{"know","no"},{"by","buy"},{"right","write"},{"week","weak"},{"break","brake"},{"wear","where"},{"piece","peace"},{"whose","who's"},{"passed","past"}};
  static Set<String> mix(String w){Set<String> o=new LinkedHashSet<>();for(String[] m:MIX)if(Arrays.asList(m).contains(w))o.addAll(Arrays.asList(m));o.remove(w);return o;}
  /** How much likelier another word must be, in powers of ten, before a word that is spelled right is changed. */
  static float SURE=2.2f;
  /** "a" or "an" by the sound a word starts with, or null when it can't be told. */
  static String article(String next){if(next.length()<2||!next.matches("[a-z']+"))return null;if(next.matches("(hour|honest|honou?r|heir).*"))return"an";if(next.matches("(one|once|uni([^nm]|$)|unif|unim|us(e|a|u)|uti|eu|ub|ur[aeiou]|ufo|ewe).*"))return next.matches("(unin|unim|urge).*")?null:"a";return"aeiou".indexOf(next.charAt(0))>=0?"an":next.matches(".*[aeiouy].*")?"a":null;}
  /** Whether b is known to come after a. */
  boolean pair(String a,String b){Integer i=at.get(a),k=at.get(b);return i!=null&&k!=null&&in(one[i],k)>0;}
  boolean common(String w){Integer n=at.get(w);return n!=null&&(usual[n]&255)>=28*2.8f;}
  /** What the word before should have been, now that next has followed it, or null when it is fine. before is what came before that. */
  String back(Follow.Spot before,String w,String next){if(!common(next))return null;
    if(w.equals("a")||w.equals("an")){String s=article(next);return s==null||s.equals(w)||now(s).score(next)<now(w).score(next)?null:s;}
    Set<String> l=mix(w);if(l.isEmpty()||!has(w))return null;Now now=after(before,null);String best=null;float mine=both(now,before,w,next),top=mine+SURE;for(String s:l){float v=both(now,before,s,next);if(v>top){top=v;best=s;}}return best;}
  private Now now(String w){return new Now(one[at.get(w)],null);}
  float both(Now now,Follow.Spot b,String w,String next){float v=now==null?(usual[at.get(w)]&255)/28f:now.score(w);Now then=after(new Follow.Spot(b==null?null:b.one,w),null);return v+(then==null?0:then.score(next));}
}
