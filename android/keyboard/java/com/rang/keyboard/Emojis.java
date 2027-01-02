package com.rang.keyboard;
import android.content.*;import android.graphics.Paint;
import org.json.*;
import java.io.*;import java.text.Normalizer;import java.util.*;
/** Every emoji this phone can draw, in groups, and the ones used most. What is used stays on the phone. */
final class Emojis {
  static final String[] NAMES={"Recent","Smileys","People","Animals and nature","Food and drink","Travel and places","Activities","Objects","Symbols","Flags"},TABS={"🕘","😀","👋","🐻","🍔","🚗","⚽","💡","🔣","🏁"};
  private static final String[] FIRST={"😂","❤️","👍","🙏","😊","😭","🔥","🎉","😍","👌"};private static final String[] TONES={"🏻","🏼","🏽","🏾","🏿"};
  private static final double DAY=86400000d;
  /** Null until they have been read. */
  volatile List<List<String>> groups;private volatile Set<String> toned=Collections.emptySet();private final SharedPreferences sp;private final Paint p=new Paint();
  /** For each emoji: a score that halves every ten days, and when it was last used. */
  private final Map<String,double[]> use=new HashMap<>();
  Emojis(Context c){sp=Learn.file(c);load();}
  void load(){use.clear();try{JSONObject o=new JSONObject(sp.getString("emoji","{}"));for(Iterator<String> i=o.keys();i.hasNext();){String k=i.next();JSONArray a=o.getJSONArray(k);use.put(k,new double[]{a.getDouble(0),a.getDouble(1)});}}catch(JSONException e){}}
  /** Slow the first time, so call it away from the main thread. */
  void read(InputStream in)throws IOException{List<List<String>> g=new ArrayList<>();Set<String> t=new HashSet<>();Paint q=new Paint();try(BufferedReader r=new BufferedReader(new InputStreamReader(in,"UTF-8"))){String s;while((s=r.readLine())!=null){List<String> l=new ArrayList<>();for(String e:s.split(" ")){boolean tone=e.endsWith("~");if(tone)e=e.substring(0,e.length()-1);if(!q.hasGlyph(e))continue;l.add(e);if(tone)t.add(e);}g.add(l);}}toned=t;groups=g;}
  private static double now(double[] v,long t){return v[0]*Math.pow(.5,Math.max(0,t-v[1])/(10*DAY));}
  void used(String e){long t=System.currentTimeMillis();double[] v=use.get(e);use.put(e,new double[]{(v==null?0:now(v,t))+1,t});if(use.size()>80){String low=null;double m=1e9;for(Map.Entry<String,double[]> x:use.entrySet()){double s=now(x.getValue(),t);if(s<m&&!x.getKey().equals(e)){m=s;low=x.getKey();}}use.remove(low);}
    JSONObject o=new JSONObject();try{for(Map.Entry<String,double[]> x:use.entrySet())o.put(x.getKey(),new JSONArray().put(x.getValue()[0]).put(x.getValue()[1]));}catch(JSONException x){}sp.edit().putString("emoji",o.toString()).apply();}
  List<String> recent(){List<String> l=new ArrayList<>(use.keySet());l.sort((a,b)->Double.compare(use.get(b)[1],use.get(a)[1]));return l;}
  /** The most used, filled up with popular ones. */
  String[] top(){long t=System.currentTimeMillis();List<String> l=new ArrayList<>(use.keySet());l.sort((a,b)->Double.compare(now(use.get(b),t),now(use.get(a),t)));for(String s:FIRST)if(!l.contains(s))l.add(s);return l.subList(0,10).toArray(new String[0]);}
  boolean draws(String e){return p.hasGlyph(e);}
  /** The skin tones an emoji comes in, or nothing. */
  List<String> tones(String e){List<String> o=new ArrayList<>();if(!toned.contains(e))return o;int n=Character.charCount(e.codePointAt(0)),m=n<e.length()&&e.charAt(n)=='\uFE0F'?n+1:n;for(String s:TONES){String x=e.substring(0,n)+s+e.substring(m);if(p.hasGlyph(x))o.add(x);}return o;}

  /* ---- search ---- */
  /** For each emoji the words it is the best match for, those it is the next best for, the words of its name and all its other words, with a space before and after every word. Made by prototype-src/emojifind.py. */
  private volatile String[][] index;/** The place of each in the list, popular ones first. */private final Map<String,Integer> rank=new HashMap<>();
  /** Call it after read, and away from the main thread. */
  void words(InputStream in)throws IOException{Set<String> can=new HashSet<>();for(List<String> g:groups)can.addAll(g);List<String[]> l=new ArrayList<>();try(BufferedReader r=new BufferedReader(new InputStreamReader(in,"UTF-8"))){for(String e:r.readLine().split(" "))rank.put(e,rank.size());
      for(String s;(s=r.readLine())!=null;){String[] w=s.split("\t",-1);if(w.length<5||!can.contains(w[0]))continue;rank.putIfAbsent(w[0],rank.size());for(int i=1;i<5;i++)w[i]=" "+w[i]+" ";l.add(w);}}index=l.toArray(new String[0][]);}
  /** Lower case without accents and marks that are often left out, as in the list. */
  static String plain(String s){StringBuilder o=new StringBuilder();for(char c:Normalizer.normalize(s.toLowerCase(Locale.ENGLISH),Normalizer.Form.NFD).toCharArray())if(!(c>=0x300&&c<=0x36f)&&"\u093c\u200c\u200d'’.".indexOf(c)<0)o.append(c==0x901?(char)0x902:c=='_'||c=='-'?' ':c);return o.toString().trim();}
  /** The emojis for what is typed, best first. The most used ones while nothing is typed, and null while the words are still being read. */
  List<String> find(String q,int most){String[][] all=index;if(all==null)return null;String s=plain(q);if(s.isEmpty())return Arrays.asList(top());String[] t=s.split("\\s+");String whole=String.join("_",t);long now=System.currentTimeMillis();Map<String,Integer> m=new HashMap<>();
    for(int slip=0;slip<2&&m.isEmpty();slip++)for(String[] e:all){int n=0;for(int i=0;i<t.length&&n>=0;i++){int x=slip==0?match(e,t[i]):Math.min(match(e,t[i]),near(e,t[i]));n=x>=99?-1:n+x;}if(t.length>1){int x=match(e,whole);if(x<99)n=n<0?x:Math.min(n,x);}if(n>=0)m.put(e[0],n);}
    List<String> o=new ArrayList<>(m.keySet());Map<String,Double> mine=new HashMap<>();for(Map.Entry<String,double[]> u:use.entrySet())mine.put(u.getKey(),now(u.getValue(),now));
    o.sort((a,b)->{int c=m.get(a)-m.get(b);if(c==0)c=Double.compare(mine.getOrDefault(b,0d),mine.getOrDefault(a,0d));return c!=0?c:rank.get(a)-rank.get(b);});return o.size()>most?new ArrayList<>(o.subList(0,most)):o;}
  /** How good a match is, from the kind of word it is with: for the whole word, and for the start of it. Lower is better. */
  private static final int[] WHOLE={0,1,1,2},START={3,4,3,4};
  /** The best match for t, or 99 for none. */
  private static int match(String[] e,String t){int o=99;for(int i=1;i<5;i++){if(!e[i].contains(" "+t))continue;if(e[i].contains(" "+t+" "))return WHOLE[i-1];o=Math.min(o,START[i-1]);}return o;}
  /** The same for a word with one wrong, missing, extra or swapped letter after the first. */
  private static int near(String[] e,String t){int n=t.length();if(n<4)return 99;for(int i=1;i<5;i++){String w=e[i];for(int a=w.indexOf(" "+t.charAt(0));a>=0;a=w.indexOf(" "+t.charAt(0),a+1)){int b=a+1,k=1;while(k<n&&w.charAt(b+k)==t.charAt(k))k++;int l=w.length()-b;if(k>=l)continue;
        if(w.regionMatches(b+k+1,t,k+1,n-k-1)||w.regionMatches(b+k,t,k+1,n-k-1)||w.regionMatches(b+k+1,t,k,n-k)||k+1<n&&k+1<l&&w.charAt(b+k)==t.charAt(k+1)&&w.charAt(b+k+1)==t.charAt(k)&&w.regionMatches(b+k+2,t,k+2,n-k-2))return 5+WHOLE[i-1];}}return 99;}
}
