package com.rang.keyboard;
import android.content.*;
import org.json.*;
import java.util.*;
/** What the keyboard has learned from you. It stays on the phone, in a file of its own. */
final class Learn {
  static SharedPreferences file(Context c){return c.getSharedPreferences("learned",0);}
  /** A word counts as yours once it has been typed this often without being changed. */
  static final int KNOWN=2;
  private static final int MOST=3000;
  private final SharedPreferences sp;private boolean dirty;
  /** For each letter: how many touches, and the sum of how far they landed from its middle. */
  final float[] n=new float[26];final float[][] sum=new float[26][2];
  /** slips[typed][meant]: letters you went back and changed. */
  final int[][] slips=new int[26][26];
  /** How often each letter has been typed, for the heatmap. Only totals, never the order. */
  final long[] count=new long[26];
  final LinkedHashMap<String,Integer> words=new LinkedHashMap<>();
  private static Learn one;
  /** The keyboard and its settings screen share one copy. */
  static Learn get(Context c){if(one==null)one=new Learn(c.getApplicationContext());return one;}
  private Learn(Context c){sp=file(c);load();}
  void clear(){sp.edit().clear().apply();load();}

  void load(){words.clear();Arrays.fill(n,0);Arrays.fill(count,0);for(int i=0;i<26;i++){Arrays.fill(sum[i],0);Arrays.fill(slips[i],0);}
    try{JSONObject w=new JSONObject(sp.getString("words","{}"));for(Iterator<String> i=w.keys();i.hasNext();){String k=i.next();words.put(k,w.getInt(k));}
      JSONArray t=new JSONArray(sp.getString("touch","[]"));for(int i=0;i<26&&i*3+2<t.length();i++){n[i]=(float)t.getDouble(i*3);sum[i][0]=(float)t.getDouble(i*3+1);sum[i][1]=(float)t.getDouble(i*3+2);}
      JSONArray s=new JSONArray(sp.getString("slips","[]"));for(int i=0;i<676&&i<s.length();i++)slips[i/26][i%26]=s.getInt(i);
      JSONArray c=new JSONArray(sp.getString("count","[]"));for(int i=0;i<26&&i<c.length();i++)count[i]=c.getLong(i);
    }catch(JSONException e){}dirty=false;}
  void save(){if(!dirty)return;dirty=false;try{JSONArray t=new JSONArray(),s=new JSONArray(),c=new JSONArray();for(long v:count)c.put(v);for(int i=0;i<26;i++)t.put(n[i]).put(sum[i][0]).put(sum[i][1]);for(int[] r:slips)for(int v:r)s.put(v);
      sp.edit().putString("words",new JSONObject(words).toString()).putString("touch",t.toString()).putString("slips",s.toString()).putString("count",c.toString()).apply();}catch(JSONException e){}}

  /** One touch that was meant for letter l, dx and dy from its middle in key widths and heights. */
  void touch(int l,float dx,float dy){if(l<0||l>25||Math.abs(dx)>1.2f||Math.abs(dy)>1.2f)return;if(n[l]>=300){n[l]/=2;sum[l][0]/=2;sum[l][1]/=2;}n[l]++;sum[l][0]+=dx;sum[l][1]+=dy;dirty=true;}
  void count(int l){if(l>=0&&l<26){count[l]++;dirty=true;}}
  void uncount(){Arrays.fill(count,0);dirty=true;save();}
  void slip(int typed,int meant){if(typed==meant||typed<0||meant<0)return;slips[typed][meant]=Math.min(50,slips[typed][meant]+1);dirty=true;}
  /** How far each letter's zone should move. Starts at nothing and follows you as touches add up, never by more than a quarter key. */
  float[][] shift(){float[][] o=new float[26][2];for(int i=0;i<26;i++)for(int k=0;k<2;k++)o[i][k]=Math.max(-.25f,Math.min(.25f,sum[i][k]/(n[i]+20)));return o;}
  float eager(int typed,int meant){return Math.min(1.2f,slips[typed][meant]*.25f);}

  void word(String w,int by){int v=words.containsKey(w)?words.remove(w):0;words.put(w,Math.min(999,v+by));dirty=true;
    if(words.size()>MOST){String drop=null;for(Map.Entry<String,Integer> e:words.entrySet())if(e.getValue()<KNOWN){drop=e.getKey();break;}if(drop==null)drop=words.keySet().iterator().next();words.remove(drop);}}
  boolean knows(String w){Integer v=words.get(w);return v!=null&&v>=KNOWN;}
  List<String> mine(){List<String> l=new ArrayList<>();for(Map.Entry<String,Integer> e:words.entrySet())if(e.getValue()>=KNOWN)l.add(e.getKey());Collections.reverse(l);return l;}
  void forget(String w){if(words.remove(w)!=null)dirty=true;}
}
