package com.rang.keyboard;
import android.content.Context;
import org.json.*;
import java.io.*;import java.nio.charset.StandardCharsets;import java.text.*;import java.util.*;
/** What's new: assets/changelog.json, newest version first. Updates bring their own copy from GitHub. */
final class News {
  static final class Item{final String icon,title,sub,text,where;
    Item(JSONObject o){icon=o.optString("icon","star");title=o.optString("title");sub=o.optString("sub");text=o.optString("text");where=o.optString("where");}}
  static final class Release{final String version,date;final List<Item> items=new ArrayList<>();
    Release(JSONObject o){version=o.optString("version");String d=o.optString("date");try{d=new SimpleDateFormat("d MMM yyyy",Locale.ENGLISH).format(new SimpleDateFormat("yyyy-MM-dd",Locale.ENGLISH).parse(d));}catch(ParseException e){}date=d;JSONArray a=o.optJSONArray("items");for(int i=0;a!=null&&i<a.length();i++)if(a.optJSONObject(i)!=null)items.add(new Item(a.optJSONObject(i)));}
    String titles(){StringJoiner s=new StringJoiner(", ");for(Item i:items)s.add(i.title);return s.toString();}}
  private static List<Release> all;
  static List<Release> all(Context c){if(all==null)try(InputStream i=c.getAssets().open("changelog.json")){all=read(text(i,1<<20));}catch(IOException|JSONException e){all=new ArrayList<>();}return all;}
  static List<Release> read(String s)throws JSONException{List<Release> l=new ArrayList<>();JSONArray a=new JSONObject(s).getJSONArray("releases");for(int i=0;i<a.length();i++)l.add(new Release(a.getJSONObject(i)));return l;}
  static Release find(List<Release> l,String v){for(Release r:l)if(r.version.equals(v))return r;return null;}
  static String text(InputStream i,int most)throws IOException{ByteArrayOutputStream o=new ByteArrayOutputStream();byte[] b=new byte[8192];for(int n;(n=i.read(b))>0;){o.write(b,0,n);if(o.size()>most)throw new IOException("too long");}return new String(o.toByteArray(),StandardCharsets.UTF_8);}
  /** The version without a test ending, as the changelog has it. */
  static String plain(String v){int i=v.indexOf('-');return i<0?v:v.substring(0,i);}
  /** A test version, such as 3.0-test1, comes before the finished 3.0. */
  static boolean newer(String a,String b){String[] x=plain(a).split("\\."),y=plain(b).split("\\.");for(int i=0;i<Math.max(x.length,y.length);i++){int d=num(x,i)-num(y,i);if(d!=0)return d>0;}return!a.contains("-")&&b.contains("-");}
  private static int num(String[] s,int i){try{return i<s.length?Integer.parseInt(s[i]):0;}catch(NumberFormatException e){return 0;}}
}
