package com.rang.keyboard;
import android.Manifest;import android.content.*;import android.content.pm.PackageManager;import android.database.*;import android.net.Uri;import android.os.*;import android.provider.MediaStore.Images.Media;
/** Notices new screenshots. Off until you switch it on, because Android asks for access to photos. */
final class Shots {
  interface Got{void shot(Uri u,String type);}
  static String permission(){return Build.VERSION.SDK_INT>=33?Manifest.permission.READ_MEDIA_IMAGES:Manifest.permission.READ_EXTERNAL_STORAGE;}
  static boolean allowed(Context c){return c.checkSelfPermission(permission())==PackageManager.PERMISSION_GRANTED;}
  private final Context c;private final SharedPreferences sp;private final Got got;private final Handler h=new Handler(Looper.getMainLooper());private boolean on;private final Runnable look=this::look;
  private final ContentObserver ob=new ContentObserver(h){@Override public void onChange(boolean s){h.removeCallbacks(look);h.postDelayed(look,600);}};
  Shots(Context c,SharedPreferences sp,Got g){this.c=c;this.sp=sp;got=g;}
  /** Starts or stops watching, and picks up screenshots taken while the keyboard was not running. */
  void set(boolean want){want=want&&allowed(c);if(want!=on){on=want;if(on)c.getContentResolver().registerContentObserver(Media.EXTERNAL_CONTENT_URI,true,ob);else c.getContentResolver().unregisterContentObserver(ob);}h.removeCallbacks(look);if(on)h.post(look);}
  private void look(){if(!on)return;long now=System.currentTimeMillis()/1000,from=Math.max(sp.getLong("shotAt",now),now-3600);String where=Media.DATE_ADDED+">? AND ("+Media.BUCKET_DISPLAY_NAME+" LIKE '%screenshot%' OR "+Media.DISPLAY_NAME+" LIKE 'screenshot%')"+(Build.VERSION.SDK_INT>=29?" AND "+Media.IS_PENDING+"=0":"");
    long last=from;try(Cursor q=c.getContentResolver().query(Media.EXTERNAL_CONTENT_URI,new String[]{Media._ID,Media.DATE_ADDED,Media.MIME_TYPE},where,new String[]{""+from},Media.DATE_ADDED+" ASC")){while(q!=null&&q.moveToNext()){last=Math.max(last,q.getLong(1));got.shot(ContentUris.withAppendedId(Media.EXTERNAL_CONTENT_URI,q.getLong(0)),q.getString(2));}}catch(RuntimeException e){return;}
    if(last!=sp.getLong("shotAt",0))sp.edit().putLong("shotAt",last).apply();}
}
