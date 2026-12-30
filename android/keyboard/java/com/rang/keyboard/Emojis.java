package com.rang.keyboard;
import android.content.*;import android.graphics.Paint;
import org.json.*;
import java.io.*;import java.util.*;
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
}
