package com.rang.keyboard;
import android.app.PendingIntent;import android.app.job.*;import android.content.*;import android.content.pm.*;import android.net.Uri;import android.os.*;import android.provider.Settings;
import com.rang.keyboard.Conf.Sw;
import org.json.*;
import java.io.*;import java.net.*;import java.util.*;
/** Finds, downloads and installs new versions of Rang from its GitHub releases.
 *  This is the only class that uses the internet. It sends nothing about you or what you type: it only fetches three files from GitHub. */
final class Updater {
  static final String REPO="yashgumaste/rang-keyboard",PAGE="https://github.com/"+REPO+"/releases";
  static final int NONE=0,LOADING=1,READY=2,FAILED=3,INSTALLING=4;private static final int JOB=71;
  /** The download, for the screen to show. part is 0 to 1, or -1 while the size isn't known. */
  static volatile int state=NONE;static volatile float part;static volatile String why;
  /** Runs on the main thread when any of these change. */
  static Runnable watch;private static final Handler H=new Handler(Looper.getMainLooper());private static boolean checking;
  private static void say(int s,String w){H.post(()->{state=s;why=w;if(watch!=null)watch.run();});}

  /* ---- versions ---- */
  static PackageInfo mine(Context c){try{return c.getPackageManager().getPackageInfo(c.getPackageName(),0);}catch(PackageManager.NameNotFoundException e){throw new IllegalStateException(e);}}
  static String version(Context c){return mine(c).versionName;}

  /* ---- checking ---- */
  static final class Found{String version,url;long size;final List<News.Item> items=new ArrayList<>();}
  /** The newer version that was found last, or null. */
  static Found found(Context c){String s=Look.sp(c).getString("found",null);if(s==null)return null;try{JSONObject o=new JSONObject(s);if(!News.newer(o.getString("version"),version(c)))return null;Found f=new Found();f.version=o.getString("version");f.url=o.getString("url");f.size=o.optLong("size");f.items.addAll(new News.Release(o).items);return f;}catch(JSONException e){return null;}}
  interface Told{/** ok: GitHub answered. */void told(boolean ok);}
  static void check(Context x,Told t){Context c=x.getApplicationContext();if(checking){if(t!=null)H.postDelayed(()->check(c,t),400);return;}checking=true;new Thread(()->{boolean ok=false;try{look(c);ok=true;}catch(IOException|JSONException|RuntimeException e){}final boolean y=ok;H.post(()->{checking=false;if(t!=null)t.told(y);if(watch!=null)watch.run();});},"update").start();}
  private static void look(Context c)throws IOException,JSONException{
    JSONObject r=new JSONObject(get("https://api.github.com/repos/"+REPO+"/releases/latest"));String tag=r.getString("tag_name"),v=tag.startsWith("v")?tag.substring(1):tag;SharedPreferences.Editor e=Look.sp(c).edit().putLong("checked",System.currentTimeMillis());
    if(!v.matches("[0-9.]+")||!News.newer(v,version(c))){e.remove("found").apply();return;}
    JSONArray a=r.getJSONArray("assets");for(int i=0;i<a.length();i++){JSONObject f=a.getJSONObject(i);String u=f.getString("browser_download_url");if(!f.getString("name").equals("Rang-Keyboard.apk")||!u.startsWith(PAGE+"/download/"))continue;
      JSONObject o=new JSONObject().put("version",v).put("url",u).put("size",f.optLong("size")).put("items",notes(tag,v,r.optString("body")));e.putString("found",o.toString()).apply();return;}
    e.remove("found").apply();}
  /** The cards for a version: its own changelog, or else the bullet points of its release page. */
  private static JSONArray notes(String tag,String v,String body){
    try{JSONArray l=new JSONObject(get("https://raw.githubusercontent.com/"+REPO+"/"+tag+"/android/keyboard/assets/changelog.json")).getJSONArray("releases");for(int i=0;i<l.length();i++)if(l.getJSONObject(i).optString("version").equals(v))return l.getJSONObject(i).getJSONArray("items");}catch(IOException|JSONException e){}
    JSONArray o=new JSONArray();for(String s:body.split("\n")){s=s.trim();if(s.startsWith("- ")&&o.length()<12)try{o.put(new JSONObject().put("text",s.substring(2).replace("**","").replace("`","")));}catch(JSONException e){}}return o;}
  private static HttpURLConnection open(String u)throws IOException{HttpURLConnection h=(HttpURLConnection)new URL(u).openConnection();h.setConnectTimeout(15000);h.setReadTimeout(20000);h.setRequestProperty("User-Agent","Rang-Keyboard");if(h.getResponseCode()!=200){h.disconnect();throw new IOException("HTTP "+h.getResponseCode());}return h;}
  private static String get(String u)throws IOException{HttpURLConnection h=open(u);try(InputStream i=h.getInputStream()){return News.text(i,1<<20);}finally{h.disconnect();}}

  /* ---- downloading ---- */
  private static File dir(Context c){return new File(c.getCacheDir(),"update");}
  private static File file(Context c,String v){return new File(dir(c),v+".apk");}
  static boolean ready(Context c,Found f){return file(c,f.version).exists();}
  /** Removes downloads that are installed by now, or were left half done. */
  static void tidy(Context c){if(state==LOADING||state==INSTALLING)return;Found f=found(c);File[] l=dir(c).listFiles();if(l!=null)for(File x:l)if(f==null||!x.equals(file(c,f.version)))x.delete();}
  static void download(Context x,Found f){if(state==LOADING)return;state=LOADING;part=-1;why=null;Context c=x.getApplicationContext();new Thread(()->{File out=file(c,f.version),tmp=new File(dir(c),"part");
      try{dir(c).mkdirs();HttpURLConnection h=open(f.url);long size=h.getContentLengthLong(),done=0;if(size<=0)size=f.size;try(InputStream i=h.getInputStream();OutputStream o=new FileOutputStream(tmp)){byte[] b=new byte[32768];for(int n;(n=i.read(b))>0;){o.write(b,0,n);done+=n;part=size>0?Math.min(1,done/(float)size):-1;}}finally{h.disconnect();}
        if(f.size>0&&done!=f.size)throw new IOException("incomplete");String bad=bad(c,tmp);if(bad!=null){tmp.delete();say(FAILED,bad);return;}
        out.delete();if(!tmp.renameTo(out))throw new IOException("rename");say(READY,null);
      }catch(IOException|RuntimeException e){tmp.delete();say(FAILED,"The download didn't finish. Check your internet and try again.");}},"download").start();}
  /** Android refuses anything not signed with Rang's key too, but only after asking you to install it. */
  @SuppressWarnings("deprecation") private static String bad(Context c,File f){PackageManager m=c.getPackageManager();boolean p=Build.VERSION.SDK_INT>=28;int k=p?PackageManager.GET_SIGNING_CERTIFICATES:PackageManager.GET_SIGNATURES;PackageInfo a=m.getPackageArchiveInfo(f.getPath(),k),b;try{b=m.getPackageInfo(c.getPackageName(),k);}catch(PackageManager.NameNotFoundException e){return"Something went wrong. Try again.";}
    if(a==null||!c.getPackageName().equals(a.packageName))return"The download is damaged. Try again.";Signature[] x=p?a.signingInfo==null?null:a.signingInfo.getApkContentsSigners():a.signatures,y=p?b.signingInfo.getApkContentsSigners():b.signatures;
    if(x==null||!new HashSet<>(Arrays.asList(x)).equals(new HashSet<>(Arrays.asList(y))))return"This update isn't signed with the same key as your Rang, so it was deleted.";return a.versionCode<b.versionCode?"This update is older than your Rang, so it was deleted.":null;}

  /* ---- installing ---- */
  static boolean allowed(Context c){return c.getPackageManager().canRequestPackageInstalls();}
  static Intent allow(Context c){return new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.fromParts("package",c.getPackageName(),null));}
  /** Hands the file to Android, which asks before it installs. */
  static void install(Context x,Found f){if(state==INSTALLING)return;state=INSTALLING;why=null;Context c=x.getApplicationContext();new Thread(()->{PackageInstaller pi=c.getPackageManager().getPackageInstaller();int id=-1;
      try{File a=file(c,f.version);PackageInstaller.SessionParams p=new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);p.setAppPackageName(c.getPackageName());p.setSize(a.length());id=pi.createSession(p);
        try(PackageInstaller.Session s=pi.openSession(id)){try(InputStream i=new FileInputStream(a);OutputStream o=s.openWrite("rang",0,a.length())){byte[] b=new byte[65536];for(int n;(n=i.read(b))>0;)o.write(b,0,n);s.fsync(o);}
          s.commit(PendingIntent.getBroadcast(c,id,new Intent(c,Result.class),PendingIntent.FLAG_UPDATE_CURRENT|(Build.VERSION.SDK_INT>=31?PendingIntent.FLAG_MUTABLE:0)).getIntentSender());}
      }catch(IOException|RuntimeException e){if(id>=0)try{pi.abandonSession(id);}catch(RuntimeException z){}say(FAILED,"Android couldn't start the install. Try again.");}},"install").start();}
  /** What Android says about the install. */
  public static class Result extends BroadcastReceiver{@Override public void onReceive(Context c,Intent i){int s=i.getIntExtra(PackageInstaller.EXTRA_STATUS,PackageInstaller.STATUS_FAILURE);
      if(s==PackageInstaller.STATUS_PENDING_USER_ACTION){Intent go=i.getParcelableExtra(Intent.EXTRA_INTENT);if(go!=null)c.startActivity(go.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));say(READY,null);}
      else if(s==PackageInstaller.STATUS_FAILURE_ABORTED)say(READY,null);
      else if(s!=PackageInstaller.STATUS_SUCCESS)say(FAILED,s==PackageInstaller.STATUS_FAILURE_STORAGE?"There isn't enough space on this phone.":s==PackageInstaller.STATUS_FAILURE_BLOCKED?"Your phone blocked the install. Play Protect may be the reason.":"Android couldn't install it. Try again, or get it from GitHub.");}}

  /* ---- once a day ---- */
  static void plan(Context c){JobScheduler j=c.getSystemService(JobScheduler.class);if(!Sw.UPDATES.on(Conf.sp(c))){j.cancel(JOB);return;}if(j.getPendingJob(JOB)==null)j.schedule(new JobInfo.Builder(JOB,new ComponentName(c,Daily.class)).setPeriodic(24*3600000L).setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).build());}
  /** While Rang is open, look again if the last look was some hours ago. */
  static void peek(Context c){if(Sw.UPDATES.on(Conf.sp(c))&&Math.abs(System.currentTimeMillis()-Look.sp(c).getLong("checked",0))>6*3600000L)check(c,null);}
  public static class Daily extends JobService{@Override public boolean onStartJob(JobParameters p){check(this,ok->jobFinished(p,false));return true;}@Override public boolean onStopJob(JobParameters p){return false;}}

  /* ---- a line above the keys ---- */
  /** Text, button and the page it opens: a new version is ready, or this one is new. Null when there is nothing to say. */
  static String[] hint(Context c){SharedPreferences s=Look.sp(c);String v=version(c);if(fresh(c)&&!v.equals(s.getString("hid","")))return new String[]{"Rang is now "+News.plain(v),"What's new","news",v};
    Found f=Sw.UPDATES.on(Conf.sp(c))?found(c):null;return f==null||f.version.equals(s.getString("hid",""))?null:new String[]{"Rang "+f.version+" is ready","Update","updates",f.version};}
  /** Rang was updated and What's new hasn't been opened since. */
  static boolean fresh(Context c){SharedPreferences s=Look.sp(c);PackageInfo p=mine(c);String seen=s.getString("seen",null);if(seen==null&&p.firstInstallTime==p.lastUpdateTime){s.edit().putString("seen",p.versionName).apply();return false;}
    return!p.versionName.equals(seen)&&News.find(News.all(c),News.plain(p.versionName))!=null;}
}
