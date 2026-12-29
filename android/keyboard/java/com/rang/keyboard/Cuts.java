package com.rang.keyboard;
import android.content.SharedPreferences;
import org.json.*;
import java.util.*;
/** Text shortcuts: a short form and what it turns into. */
final class Cuts {
  static final int MOST=20;
  static TreeMap<String,String> all(SharedPreferences sp){TreeMap<String,String> m=new TreeMap<>();try{JSONObject o=new JSONObject(sp.getString("cutList","{}"));for(Iterator<String> i=o.keys();i.hasNext();){String k=i.next();m.put(k,o.getString(k));}}catch(JSONException e){}return m;}
  static void save(SharedPreferences sp,Map<String,String> m){sp.edit().putString("cutList",new JSONObject(m).toString()).apply();}
  static String key(String s){return s.trim().toLowerCase(Locale.ENGLISH);}
  /** What was typed since the last space. */
  static String last(String before){int i=before.length();while(i>0&&!Character.isWhitespace(before.charAt(i-1)))i--;return before.substring(i);}
}
