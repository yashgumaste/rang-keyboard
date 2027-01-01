package com.rang.keyboard;
import android.content.*;import android.content.pm.PackageManager;import android.os.*;
import com.rang.keyboard.Conf.Sw;
import java.io.*;import java.util.function.Consumer;
import moe.shizuku.server.*;import rikka.shizuku.Shizuku;
/** Developer mode: colour reading that is only on while a picture is taken. Android lets an app switch its own accessibility service on only with
 *  the permission below, which people can't give in Settings. Shizuku, or a command from a computer, gives it once and it stays. */
final class Dev {
  static final String PERM="android.permission.WRITE_SECURE_SETTINGS",APP="moe.shizuku.privileged.api",SITE="https://shizuku.rikka.app/";
  /** What is left to do. */
  static final int DONE=0,INSTALL=1,START=2,ALLOW=3;
  private static final int CODE=41;

  static boolean granted(Context c){return c.checkSelfPermission(PERM)==PackageManager.PERMISSION_GRANTED;}
  /** Rang switches colour reading on and off by itself. */
  static boolean on(Context c,SharedPreferences sp){return Reader.possible()&&Sw.DEV.on(sp)&&Sw.BLINK.on(sp)&&Sw.READ.on(sp)&&granted(c);}
  /** No pictures in this app: your own choice, else money apps and apps that block screenshots, while reading switches itself on. */
  static boolean skip(Context c,SharedPreferences sp,String pkg){String k="noRead:"+pkg;return sp.contains(k)?sp.getBoolean(k,false):on(c,sp)&&(blocks(sp,pkg)||Money.is(c,pkg)||Money.opens(c,pkg));}
  /** The last picture of this app came out black. */
  static boolean blocks(SharedPreferences sp,String pkg){return sp.getBoolean("blocks:"+pkg,false);}
  /** The line under an app's switch: says so when Rang, not you, switched it off. */
  static String why(Context c,SharedPreferences sp,String pkg){boolean off=skip(c,sp,pkg),me=sp.contains("noRead:"+pkg);
    if(blocks(sp,pkg))return off&&!me?"Rang turned this off, because the app blocks screenshots":"This app blocks screenshots, so Rang can't read its colours";
    if(off&&!me&&!Money.is(c,pkg))return"Rang turned this off, because you can open a bank app from here before reading is off again. You can turn it on.";
    return off&&!me?"Rang turned this off, because bank and payment apps can object to it. You can turn it on.":"Off means Rang never takes a picture here";}
  static int step(Context c){if(granted(c))return DONE;try{if(Shizuku.pingBinder()&&!Shizuku.isPreV11())return ALLOW;}catch(RuntimeException e){}
    try{c.getPackageManager().getPackageInfo(APP,0);return START;}catch(PackageManager.NameNotFoundException e){return INSTALL;}}

  /** Asks Shizuku for access if needed, then has it give Rang the permission. done gets null, or what went wrong. */
  static void allow(Context c,Consumer<String> done){Context a=c.getApplicationContext();try{if(Shizuku.checkSelfPermission()==PackageManager.PERMISSION_GRANTED){give(a,done);return;}
      if(Shizuku.shouldShowRequestPermissionRationale()){done.accept("Shizuku is set to refuse Rang. Open Shizuku, then Authorized apps, and allow Rang there.");return;}
      Shizuku.addRequestPermissionResultListener(new Shizuku.OnRequestPermissionResultListener(){@Override public void onRequestPermissionResult(int code,int r){if(code!=CODE)return;Shizuku.removeRequestPermissionResultListener(this);if(r==PackageManager.PERMISSION_GRANTED)give(a,done);else done.accept("Rang wasn't allowed in Shizuku.");}});
      Shizuku.requestPermission(CODE);
    }catch(RuntimeException e){done.accept("Shizuku isn't answering. Start it again.");}}
  private static void give(Context c,Consumer<String> done){Handler h=new Handler(Looper.getMainLooper());new Thread(()->{String s=null;
      try{IRemoteProcess p=IShizukuService.Stub.asInterface(Shizuku.getBinder()).newProcess(new String[]{"pm","grant","--user",""+android.os.Process.myUid()/100000,c.getPackageName(),PERM},null,null);
        try(InputStream i=new ParcelFileDescriptor.AutoCloseInputStream(p.getErrorStream())){while(i.read()>=0);}p.waitFor();p.destroy();
      }catch(RemoteException|IOException|RuntimeException e){s="Shizuku isn't answering. Start it again.";}
      final String x=granted(c)?null:s!=null?s:"This phone didn't let Shizuku give the permission. On Xiaomi phones, turn on USB debugging (Security settings) in Developer options. On Oppo, OnePlus and Realme, turn off Permission monitoring there. Then start Shizuku and try again.";
      h.post(()->done.accept(x));}).start();}
}
