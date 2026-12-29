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
  /** The shortcut the text ends with, as typed, or null. It can follow a space, a bracket or an emoji, but not be part of a link or an address. */
  static String find(Map<String,String> all,String before){int i=before.length();while(i>0&&!Character.isWhitespace(before.charAt(i-1)))i--;String s=before.substring(i);if(all.containsKey(key(s)))return s;
    int k=s.length();while(k>0&&(Character.isLetterOrDigit(s.charAt(k-1))))k--;if(k==0||k==s.length()||".@/\\_-#&=:'".indexOf(s.charAt(k-1))>=0)return null;s=s.substring(k);return all.containsKey(key(s))?s:null;}
}
