package com.rang.keyboard;
import android.app.Service;import android.content.Intent;import android.os.*;
/** The offline grammar checker, in checker/. It needs a lot of memory, so it runs in a process of its own that ends as soon as nobody needs it. */
public final class Checker extends Service {
  /** Sentences in, and for each what the checker found, see checker/src/lib.rs. */
  static final int CHECK=IBinder.FIRST_CALL_TRANSACTION;
  static native String check(String text);
  private static final boolean HERE=load();
  private static boolean load(){try{System.loadLibrary("checker");return true;}catch(UnsatisfiedLinkError e){return false;}}
  private final Binder door=new Binder(){@Override protected boolean onTransact(int code,Parcel in,Parcel out,int flags)throws RemoteException{if(code!=CHECK)return super.onTransact(code,in,out,flags);String[] s=in.createStringArray();if(s==null||!HERE){out.writeStringArray(null);return true;}String[] r=new String[s.length];for(int i=0;i<r.length;i++)r[i]=check(s[i]);out.writeStringArray(r);return true;}};
  @Override public IBinder onBind(Intent i){return door;}
  @Override public void onDestroy(){super.onDestroy();android.os.Process.killProcess(android.os.Process.myPid());}
}
