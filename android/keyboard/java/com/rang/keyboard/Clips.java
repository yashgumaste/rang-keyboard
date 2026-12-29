package com.rang.keyboard;
import android.content.*;import org.json.*;import java.util.*;import java.util.regex.*;
final class Clips {
  static final class Clip{String t;long at;boolean pin;}
  final List<Clip> all=new ArrayList<>();private final SharedPreferences sp;
  Clips(SharedPreferences sp){this.sp=sp;try{JSONArray a=new JSONArray(sp.getString("clips","[]"));for(int i=0;i<a.length();i++){JSONObject o=a.getJSONObject(i);Clip c=new Clip();c.t=o.getString("t");c.at=o.getLong("at");c.pin=o.optBoolean("pin");all.add(c);}}catch(JSONException e){}}
  void save(){JSONArray a=new JSONArray();try{for(Clip c:all)a.put(new JSONObject().put("t",c.t).put("at",c.at).put("pin",c.pin));}catch(JSONException e){}sp.edit().putString("clips",a.toString()).apply();}
  void add(String t){if(t.trim().isEmpty()||t.length()>20000)return;boolean pin=false;for(Iterator<Clip> i=all.iterator();i.hasNext();){Clip c=i.next();if(c.t.equals(t)){pin=c.pin;i.remove();}}Clip c=new Clip();c.t=t;c.at=System.currentTimeMillis();c.pin=pin;all.add(0,c);list();save();}
  /** Pinned first. Anything unpinned disappears after an hour. */
  List<Clip> list(){long cut=System.currentTimeMillis()-3600000L;boolean ch=false;int n=0;for(Iterator<Clip> i=all.iterator();i.hasNext();){Clip c=i.next();if(!c.pin&&(c.at<cut||++n>30)){i.remove();ch=true;}}if(ch)save();List<Clip> o=new ArrayList<>(all);o.sort((a,b)->a.pin!=b.pin?(a.pin?-1:1):Long.compare(b.at,a.at));return o;}
  static String code(String t){Matcher m=Pattern.compile("\\b\\d{4,8}\\b").matcher(t);return t.length()>8&&m.find()?m.group():null;}
}
