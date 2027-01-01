package com.rang.keyboard;
import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.provider.Settings;
import android.view.Display;
import android.view.accessibility.AccessibilityEvent;
import java.util.concurrent.*;
/** Optional accessibility service. When the keyboard asks, it takes a screenshot, answers with colours only and drops the picture. */
public class Reader extends AccessibilityService {
  static final int OFF=-1,FAILED=0,SECURE=6;
  interface Got{/** The picture is taken, or won't be. Comes before the answer, which takes a moment to work out. */void taken();void colours(int[] c);void failed(int code);}
  /** The running service. It lives in the keyboard's own process. */
  static Reader me;
  private final ExecutorService ex=Executors.newSingleThreadExecutor();private final Handler h=new Handler(Looper.getMainLooper());

  static boolean possible(){return Build.VERSION.SDK_INT>=30;}
  /** Switched on in Android's accessibility settings. It can be on without running, if Android stopped it. */
  static boolean enabled(Context c){String on=Settings.Secure.getString(c.getContentResolver(),Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);if(on==null)return false;
    ComponentName n=new ComponentName(c,Reader.class);for(String s:on.split(":"))if(n.equals(ComponentName.unflattenFromString(s)))return true;return false;}

  /** What is waiting for the service to start. */
  private static Runnable then;private static long since;
  /** How long the service was on last time, in milliseconds, for the Developer page. */
  static long was;
  /** Switches the service on, which only works with the permission in Dev. */
  static void wake(Context c,Runnable r){then=r;if(me!=null)return;try{ContentResolver q=c.getContentResolver();String on=Settings.Secure.getString(q,Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES),n=new ComponentName(c,Reader.class).flattenToString();
      since=SystemClock.elapsedRealtime();if(!enabled(c))Settings.Secure.putString(q,Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,on==null||on.isEmpty()?n:on+":"+n);Settings.Secure.putInt(q,Settings.Secure.ACCESSIBILITY_ENABLED,1);}catch(SecurityException e){then=null;}}
  /** Switches the service off. An app may always do this to its own running service. Other apps' services stay as they are. */
  static void sleep(Context c){then=null;Reader r=me;me=null;if(r!=null){r.disableSelf();if(since>0)was=SystemClock.elapsedRealtime()-since;since=0;return;}since=0;
    if(Dev.granted(c)&&enabled(c)){StringBuilder b=new StringBuilder();ComponentName n=new ComponentName(c,Reader.class);for(String s:Settings.Secure.getString(c.getContentResolver(),Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).split(":"))if(!n.equals(ComponentName.unflattenFromString(s)))b.append(b.length()==0?"":":").append(s);
      Settings.Secure.putString(c.getContentResolver(),Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,b.toString());}}

  @Override protected void onServiceConnected(){me=this;Runnable r=then;then=null;if(r!=null)r.run();else if(Dev.on(this,Conf.sp(this)))sleep(this);}
  @Override public boolean onUnbind(Intent i){if(me==this)me=null;return super.onUnbind(i);}
  @Override public void onDestroy(){if(me==this)me=null;ex.shutdown();super.onDestroy();}
  @Override public void onAccessibilityEvent(AccessibilityEvent e){}
  @Override public void onInterrupt(){}

  /** top: where the keyboard starts, in screen pixels. Always answers once, on the main thread. */
  void sample(int top,Got got){float d=getResources().getDisplayMetrics().density;
    try{takeScreenshot(Display.DEFAULT_DISPLAY,ex,new TakeScreenshotCallback(){
      @Override public void onSuccess(ScreenshotResult r){h.postAtFrontOfQueue(got::taken);int[] out=null;int code=FAILED;
        try{Bitmap hw=Bitmap.wrapHardwareBuffer(r.getHardwareBuffer(),r.getColorSpace());
          if(hw!=null){int w=hw.getWidth(),t=Math.min(top,hw.getHeight());
            if(t>80){Bitmap b=hw.copy(Bitmap.Config.ARGB_8888,false);int[] px=new int[w*t];b.getPixels(px,0,w,0,0,w,t);b.recycle();if(Sampler.blank(px,w,d))code=SECURE;else out=Sampler.read(px,w,t,d);}
            hw.recycle();}
        }catch(RuntimeException|OutOfMemoryError e){}finally{r.getHardwareBuffer().close();}
        final int[] o=out;final int c=code;h.post(()->{if(o!=null)got.colours(o);else got.failed(c);});}
      @Override public void onFailure(int code){h.post(()->{got.taken();got.failed(code);});}});
    }catch(RuntimeException e){h.post(()->{got.taken();got.failed(FAILED);});}}
}
