package com.rang.reader;
import android.accessibilityservice.AccessibilityService;
import android.content.*;import android.graphics.*;import android.os.Build;import android.view.*;import android.view.accessibility.AccessibilityEvent;
import java.util.concurrent.*;
/** Waits for the keyboard to ask, takes one screenshot, answers with colours only. */
public class Reader extends AccessibilityService {
  static final String P="com.rang.COLOURS";final ExecutorService ex=Executors.newSingleThreadExecutor();boolean on;
  final BroadcastReceiver rx=new BroadcastReceiver(){public void onReceive(Context c,Intent i){sample(i.getIntExtra("top",0),i.getStringExtra("pkg"));}};
  @Override protected void onServiceConnected(){if(on)return;on=true;IntentFilter f=new IntentFilter("com.rang.ASK");
    if(Build.VERSION.SDK_INT>=33)registerReceiver(rx,f,P,null,Context.RECEIVER_EXPORTED);else registerReceiver(rx,f,P,null);}
  @Override public void onDestroy(){if(on)unregisterReceiver(rx);on=false;ex.shutdown();super.onDestroy();}
  @Override public void onAccessibilityEvent(AccessibilityEvent e){}
  @Override public void onInterrupt(){}
  void sample(final int top,final String pkg){
    takeScreenshot(Display.DEFAULT_DISPLAY,ex,new TakeScreenshotCallback(){
      public void onSuccess(ScreenshotResult r){int[] out=null;try{Bitmap h=Bitmap.wrapHardwareBuffer(r.getHardwareBuffer(),r.getColorSpace());
          if(h!=null){int w=h.getWidth(),t=Math.min(top,h.getHeight());if(t>80){Bitmap b=h.copy(Bitmap.Config.ARGB_8888,false);int[] px=new int[w*t];b.getPixels(px,0,w,0,0,w,t);b.recycle();out=Sampler.read(px,w,t,getResources().getDisplayMetrics().density);}h.recycle();}
        }catch(RuntimeException e){}finally{r.getHardwareBuffer().close();}
        if(out!=null)sendBroadcast(new Intent("com.rang.TELL").setPackage("com.rang.keyboard").putExtra("pkg",pkg).putExtra("c",out),P);}
      public void onFailure(int code){}});
  }
}
