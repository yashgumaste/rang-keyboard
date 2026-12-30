package com.rang.keyboard;
import android.content.*;
import java.util.*;
/** The colours kept for one app, by day and by night: your own choice, else the last reading, else a guess. */
final class AppTheme {
  static final int YOURS=0,SAVED=1,GUESS=2,FRESH=3;
  int bg,ac,send,how;long at;int[] more=new int[0];
  static String key(Context c,String a,String p){return a+(AppColors.night(c)?"N:":"D:")+p;}

  /** The last reading stays good until there is a newer one, so colour reading can be off most of the time. */
  static AppTheme of(Context c,SharedPreferences sp,String pkg){AppTheme saw=saw(c,sp,pkg);String s=sp.getString(key(c,"set",pkg),null);
    if(s!=null){AppTheme t=new AppTheme();String[] v=s.split(",");t.bg=Integer.parseInt(v[0]);t.ac=Integer.parseInt(v[1]);t.how=YOURS;if(saw!=null)t.more=saw.shades();return t;}
    if(saw!=null)return saw;
    AppTheme t=new AppTheme();int[] g=AppColors.guess(c,pkg);t.bg=g[0];t.ac=g[1];t.how=GUESS;return t;}
  /** Stored as background, accent, send button, time, then other accents. Version 1 stored only the first two. */
  static AppTheme saw(Context c,SharedPreferences sp,String pkg){String s=sp.getString(key(c,"saw",pkg),null);if(s==null)return null;String[] v=s.split(",");AppTheme t=new AppTheme();t.how=SAVED;
    t.bg=Integer.parseInt(v[0]);t.ac=Integer.parseInt(v[1]);if(v.length>3){t.send=Integer.parseInt(v[2]);t.at=Long.parseLong(v[3]);t.more=new int[v.length-4];for(int i=4;i<v.length;i++)t.more[i-4]=Integer.parseInt(v[i]);}return t;}
  /** Uses what Sampler found, and keeps it unless Rang is incognito. */
  static AppTheme keep(Context c,SharedPreferences sp,String pkg,int[] r){AppTheme t=new AppTheme();t.how=FRESH;t.at=System.currentTimeMillis();t.bg=r[0];t.ac=r[1]!=0?r[1]:AppColors.guess(c,pkg)[1];t.send=r[2];t.more=Arrays.copyOfRange(r,3,r.length);
    if(Conf.incognito(sp))return t;StringBuilder b=new StringBuilder().append(t.bg).append(',').append(t.ac).append(',').append(t.send).append(',').append(t.at);for(int m:t.more)b.append(',').append(m);sp.edit().putString(key(c,"saw",pkg),b.toString()).apply();return t;}
  int[] shades(){int[] o=Arrays.copyOf(more,more.length+2);o[more.length]=ac;o[more.length+1]=send==0?ac:send;return o;}
  String words(){switch(how){case YOURS:return"Chosen by you";case FRESH:return"Read from the screen just now";case GUESS:return"Guessed from the app's theme and icon";
      default:if(at==0)return"Saved by version 1";long m=(System.currentTimeMillis()-at)/60000;return"Read from the screen "+(m<2?"just now":m<60?m+" minutes ago":m<120?"an hour ago":m<48*60?m/60+" hours ago":m/1440+" days ago");}}

  /** Everything kept for one app: colours read from the screen, colours you chose, key shape, whether to read colours there, and whether it blocks screenshots.
   *  The first OWN of these are your own choices. A new setting for each app belongs in this list, so that forgetting an app clears it. */
  private static final String[] KEPT={"setD:","setN:","shape:","noRead:","sawD:","sawN:","blocks:"};private static final int OWN=4;
  static boolean own(SharedPreferences sp,String pkg){for(int i=0;i<OWN;i++)if(sp.contains(KEPT[i]+pkg))return true;return false;}
  /** The app a setting belongs to, or null. */
  private static String owner(String k){for(String x:KEPT)if(k.startsWith(x))return k.substring(x.length());return null;}
  /** Every app something is kept for, on the list or not. */
  static Set<String> known(SharedPreferences sp){Set<String> l=new LinkedHashSet<>(apps(sp));for(String k:sp.getAll().keySet()){String a=owner(k);if(a!=null)l.add(a);}return l;}
  /** Forgets these apps completely, also that you have typed in them. */
  static void forget(SharedPreferences sp,Collection<String> pkgs){SharedPreferences.Editor e=sp.edit();for(String a:pkgs)for(String x:KEPT)if(sp.contains(x+a))e.remove(x+a);List<String> l=apps(sp);l.removeAll(pkgs);e.putString("apps",String.join(",",l)).apply();}

  /** Apps you have typed in, newest first, for the list in settings. */
  static List<String> apps(SharedPreferences sp){String s=sp.getString("apps","");return s.isEmpty()?new ArrayList<>():new ArrayList<>(Arrays.asList(s.split(",")));}
  static void used(SharedPreferences sp,String pkg){List<String> l=apps(sp);if(pkg.isEmpty()||!l.isEmpty()&&l.get(0).equals(pkg))return;l.remove(pkg);l.add(0,pkg);sp.edit().putString("apps",String.join(",",l.subList(0,Math.min(40,l.size())))).apply();}
}
