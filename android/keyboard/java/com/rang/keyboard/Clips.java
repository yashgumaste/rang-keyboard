package com.rang.keyboard;
import android.content.*;import android.graphics.*;import android.net.Uri;import android.os.*;import org.json.*;
import java.io.*;import java.util.*;import java.util.concurrent.*;import java.util.regex.*;
/** The clipboard's memory: text and pictures. Anything not pinned goes after a time chosen in settings. */
final class Clips {
  /** Text clips have t. Picture clips also have a file f, its type m, and t names what it is. */
  static final class Clip{String t,f,m;long at;boolean pin;boolean pic(){return f!=null;}}
  static final class Pick{final String kind,text;Pick(String k,String t){kind=k;text=t;}}
  private static final int TEXTS=30,PICS=10;private static final long BIG=30L<<20;
  final List<Clip> all=new ArrayList<>();private final SharedPreferences sp;private final File dir;private final ExecutorService ex=Executors.newSingleThreadExecutor();private final Handler h=new Handler(Looper.getMainLooper());

  Clips(Context c,SharedPreferences sp){this.sp=sp;dir=folder(c);dir.mkdirs();try{JSONArray a=new JSONArray(sp.getString("clips","[]"));for(int i=0;i<a.length();i++){JSONObject o=a.getJSONObject(i);Clip k=new Clip();k.t=o.getString("t");k.at=o.getLong("at");k.pin=o.optBoolean("pin");k.f=o.optString("f",null);k.m=o.optString("m",null);if(k.f==null||new File(dir,k.f).exists())all.add(k);}}catch(JSONException e){}tidy();}
  static File folder(Context c){return new File(c.getFilesDir(),"clips");}
  File file(Clip c){return new File(dir,c.f);}
  /** A small copy for the list. */
  Bitmap small(Clip c){return BitmapFactory.decodeFile(new File(dir,c.f+".s").getPath());}

  void save(){JSONArray a=new JSONArray();try{for(Clip c:all){JSONObject o=new JSONObject().put("t",c.t).put("at",c.at).put("pin",c.pin);if(c.pic())o.put("f",c.f).put("m",c.m);a.put(o);}}catch(JSONException e){}sp.edit().putString("clips",a.toString()).apply();tidy();}
  /** Deletes picture files that no clip uses any more. */
  private void tidy(){Set<String> keep=new HashSet<>();for(Clip c:all)if(c.pic()){keep.add(c.f);keep.add(c.f+".s");}File[] fs=dir.listFiles();if(fs!=null)for(File f:fs)if(!keep.contains(f.getName())&&System.currentTimeMillis()-f.lastModified()>60000)f.delete();}
  void add(String t){if(t.trim().isEmpty()||t.length()>20000)return;boolean pin=false;for(Iterator<Clip> i=all.iterator();i.hasNext();){Clip c=i.next();if(!c.pic()&&c.t.equals(t)){pin=c.pin;i.remove();}}Clip c=new Clip();c.t=t;c.at=System.currentTimeMillis();c.pin=pin;all.add(0,c);list();save();}
  /** Copies a picture in the background, then calls done on the main thread. */
  void add(ContentResolver cr,Uri u,String type,String name,Runnable done){ex.execute(()->{String m=type;if(m==null||m.endsWith("*"))m=cr.getType(u);if(m==null||!m.startsWith("image/"))return;String f=UUID.randomUUID().toString().replace("-","");File o=new File(dir,f);
      try(InputStream i=cr.openInputStream(u);OutputStream w=new FileOutputStream(o)){byte[] b=new byte[65536];long n=0;int k;while((k=i.read(b))>0){n+=k;if(n>BIG)throw new IOException("too big");w.write(b,0,k);}}catch(Exception e){o.delete();return;}
      if(!shrink(o)){o.delete();return;}Clip c=new Clip();c.f=f;c.m=m;c.t=name;c.at=System.currentTimeMillis();h.post(()->{all.add(0,c);list();save();done.run();});});}
  private boolean shrink(File f){BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;BitmapFactory.decodeFile(f.getPath(),o);if(o.outWidth<1)return false;o.inJustDecodeBounds=false;o.inSampleSize=Math.max(1,Math.min(o.outWidth,o.outHeight)/180);Bitmap b=BitmapFactory.decodeFile(f.getPath(),o);if(b==null)return false;
    try(OutputStream w=new FileOutputStream(f.getPath()+".s")){return b.compress(Bitmap.CompressFormat.PNG,100,w);}catch(IOException e){return false;}}
  /** For apps that take PNG but not the picture's own type. */
  void png(Clip c,Runnable done,Runnable fail){ex.execute(()->{Bitmap b;try{b=BitmapFactory.decodeFile(file(c).getPath());}catch(OutOfMemoryError e){b=null;}boolean ok=false;File t=new File(dir,c.f+".t");if(b!=null)try(OutputStream w=new FileOutputStream(t)){ok=b.compress(Bitmap.CompressFormat.PNG,100,w);}catch(IOException e){}
      final boolean good=ok&&t.renameTo(file(c));h.post(()->{if(good){c.m="image/png";save();done.run();}else fail.run();});});}

  /** Pinned first, then newest. */
  List<Clip> list(){int keep=Conf.keep(sp);long cut=keep==0?Long.MIN_VALUE:System.currentTimeMillis()-keep*60000L;boolean ch=false;int n=0,p=0;for(Iterator<Clip> i=all.iterator();i.hasNext();){Clip c=i.next();if(!c.pin&&(c.at<cut||(c.pic()?++p>PICS:++n>TEXTS))){i.remove();ch=true;}}if(ch)save();List<Clip> o=new ArrayList<>(all);o.sort((a,b)->a.pin!=b.pin?(a.pin?-1:1):Long.compare(b.at,a.at));return o;}
  List<Clip> find(String q){String k=q.trim().toLowerCase(Locale.ROOT);List<Clip> o=new ArrayList<>();for(Clip c:list())if(c.t.toLowerCase(Locale.ROOT).contains(k))o.add(c);return o;}

  private static final Pattern LINK=Pattern.compile("(?:https?://|www\\.)[^\\s<>\"]+",Pattern.CASE_INSENSITIVE),MAIL=Pattern.compile("[\\w.+-]+@[\\w-]+(?:\\.[\\w-]+)+"),UPI=Pattern.compile("(?<![\\w.+-])[A-Za-z0-9][\\w.-]{1,255}@[A-Za-z][A-Za-z0-9]{1,63}(?![\\w@-]|\\.\\w)"),
    PHONE=Pattern.compile("(?<![\\w@.+-])(?:(?:\\+?91|0)[ -]?)?[6-9]\\d{4}[ -]?\\d{5}(?![\\w@])|(?<![\\w@.])\\+\\d[\\d ()-]{7,17}\\d(?!\\w)"),CODE=Pattern.compile("(?<![\\w.,/₹-])\\d{4,8}(?![\\w/-]|[.,]\\d)"),HINT=Pattern.compile("\\b(?:otp|code|pin|passcode|password|verification|verify)\\b",Pattern.CASE_INSENSITIVE);
  /** The useful pieces inside a longer text: code, UPI ID, link, email, phone number. */
  static List<Pick> picks(String t){List<Pick> o=new ArrayList<>();if(t.length()>5000)return o;Set<String> seen=new HashSet<>();seen.add(t.trim());if(HINT.matcher(t).find())pull(o,seen,"Code",CODE,t,1);
    String rest=LINK.matcher(t).replaceAll(" ");pull(o,seen,"UPI",UPI,rest,2);pull(o,seen,"Link",LINK,t,2);pull(o,seen,"Email",MAIL,rest,2);pull(o,seen,"Phone",PHONE,rest,2);return o;}
  private static void pull(List<Pick> o,Set<String> seen,String kind,Pattern p,String t,int most){Matcher m=p.matcher(t);while(most>0&&m.find()){String s=m.group();if(kind.equals("Phone"))s=s.replaceAll("[ ()-]","");if(kind.equals("Link"))s=s.replaceAll("[.,;:!?)\\]}'’”]+$","");if(seen.add(s)){o.add(new Pick(kind,s));most--;}}}
}
