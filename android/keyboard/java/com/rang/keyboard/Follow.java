package com.rang.keyboard;
import java.io.*;import java.util.*;
/** Guesses the next word, and finds emojis for a typed word. No Android classes, so it can be tested on a desktop. */
final class Follow {
  /** The words before the cursor that a guess is based on: "^" is the start of a sentence. two may be null. */
  static final class Spot{final String two,one;Spot(String two,String one){this.two=two;this.one=one;}}
  private volatile Map<String,String> next=Collections.emptyMap(),emo=Collections.emptyMap();private volatile Set<String> never=Collections.emptySet();
  private final Lang lang;Follow(Lang l){lang=l;}

  void load(InputStream words,InputStream emojis)throws IOException{Map<String,String> n=new HashMap<>(26000),e=new HashMap<>(4000);
    try(BufferedReader r=new BufferedReader(new InputStreamReader(words,"UTF-8"))){String s;while((s=r.readLine())!=null){if(s.startsWith("!")){never=new HashSet<>(Arrays.asList(s.substring(1).split(" ")));continue;}int i=s.indexOf('\t');if(i>0)n.put(s.substring(0,i),s.substring(i+1));}}
    try(BufferedReader r=new BufferedReader(new InputStreamReader(emojis,"UTF-8"))){String s;while((s=r.readLine())!=null){int i=s.indexOf('\t');if(i>0)for(String w:s.substring(i+1).split(" "))e.put(w.replace('_',' '),s.substring(0,i));}}
    emo=e;next=n;}

  /** Where the text ends, or null when nothing can be guessed: inside a word, or after a number, a sign or an emoji. whole: b is all the text there is. */
  static Spot spot(String b,boolean whole){int i=b.length();while(i>0&&Character.isWhitespace(b.charAt(i-1)))i--;boolean line=b.indexOf('\n',i)>=0;if(i==0)return whole||line?new Spot(null,"^"):null;if(i==b.length())return null;if(line)return new Spot(null,"^");
    String one=back(b,i,whole);if(one==null||one.equals("^")||one.equals(","))return one==null?null:new Spot(null,one);
    i-=one.length();int j=i;while(i>0&&(b.charAt(i-1)==' '||b.charAt(i-1)=='\t'))i--;String two=i==0?whole?"^":null:b.charAt(i-1)=='\n'?"^":i==j?null:back(b,i,whole);return new Spot(two,one);}
  static boolean wordly(char c){int t=Character.getType(c);return Character.isLetter(c)||c=='\''||t==Character.NON_SPACING_MARK||t==Character.COMBINING_SPACING_MARK;}
  /** The word, comma or sentence end that stops at i. */
  private static String back(String b,int i,boolean whole){char c=b.charAt(i-1);if(c==',')return",";if(".!?।…".indexOf(c)>=0)return"^";int k=i;while(k>0&&wordly(b.charAt(k-1)))k--;
    // A word cut off by the edge of what was read, or stuck to a digit, a handle or a link, is not a word.
    if(k==i||k==0&&!whole||k>0&&!Character.isWhitespace(b.charAt(k-1))&&"([{\"“‘,.!?".indexOf(b.charAt(k-1))<0)return null;return b.substring(k,i).toLowerCase(Locale.ENGLISH);}

  /** The likeliest next words, best first, in lower case unless they are names. What you often write comes before the list. */
  List<String> next(Spot s,int most,boolean deva){Map<String,Float> m=new LinkedHashMap<>();if(s==null)return new ArrayList<>();String both=s.two==null?null:s.two+" "+s.one;
    if(!deva){rank(m,both==null?null:next.get(both),9,2);rank(m,next.get(s.one),5,1);}
    Learn l=lang.own?lang.learn:null;if(l!=null){own(m,l.after(s.one),2,1.5f);if(both!=null)own(m,l.after(both),4,3);}
    List<String> k=new ArrayList<>(m.keySet());k.removeIf(w->never.contains(w)||deva!=(w.charAt(0)>=0x900&&w.charAt(0)<=0x97f));k.sort((a,b)->Float.compare(m.get(b),m.get(a)));
    List<String> o=new ArrayList<>();for(String w:k){if(o.size()>=most)break;String x=lang.show(w);if(x!=null)o.add(x);}return o;}
  private static void rank(Map<String,Float> m,String l,float top,float step){if(l!=null)for(String w:l.split(" ")){m.merge(w,top,Float::sum);top-=step;}}
  private static void own(Map<String,Float> m,Map<String,Integer> l,float base,float by){for(Map.Entry<String,Integer> e:l.entrySet())if(e.getValue()>=Learn.KNOWN)m.merge(e.getKey(),base+by*Math.min(20,e.getValue()),Float::sum);}

  /** Emojis for a word, or for it and the one before, such as "good night". */
  String[] emojis(String two,String one){if(one==null)return new String[0];one=one.toLowerCase(Locale.ENGLISH);String s=two==null?null:emo.get(two.toLowerCase(Locale.ENGLISH)+" "+one);if(s==null)s=emo.get(one);return s==null?new String[0]:s.split(" ");}
}
