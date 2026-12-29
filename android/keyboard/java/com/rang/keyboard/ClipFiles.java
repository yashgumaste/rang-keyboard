package com.rang.keyboard;
import android.content.*;import android.database.*;import android.net.Uri;import android.os.ParcelFileDescriptor;import android.provider.OpenableColumns;
import java.io.*;
/** Hands one picture to the app you paste it into. Android only lets that app open the picture it was given. */
public class ClipFiles extends ContentProvider {
  static Uri uri(Clips.Clip c){return new Uri.Builder().scheme("content").authority("com.rang.keyboard.clips").appendPath(c.f).appendPath(c.m.substring(6)).build();}
  private File file(Uri u){String f=u.getPathSegments().isEmpty()?"":u.getPathSegments().get(0);return f.matches("[0-9a-f]{32}")?new File(Clips.folder(getContext()),f):null;}
  @Override public boolean onCreate(){return true;}
  @Override public String getType(Uri u){return u.getPathSegments().size()<2?null:"image/"+u.getPathSegments().get(1);}
  @Override public ParcelFileDescriptor openFile(Uri u,String mode)throws FileNotFoundException{File f=file(u);if(f==null||!mode.equals("r"))throw new FileNotFoundException();return ParcelFileDescriptor.open(f,ParcelFileDescriptor.MODE_READ_ONLY);}
  @Override public Cursor query(Uri u,String[] want,String s,String[] a,String o){String[] c=want==null?new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE}:want;MatrixCursor m=new MatrixCursor(c);File f=file(u);if(f==null||!f.exists())return m;Object[] v=new Object[c.length];
    for(int i=0;i<c.length;i++)v[i]=c[i].equals(OpenableColumns.DISPLAY_NAME)?"picture."+u.getPathSegments().get(1).replace("jpeg","jpg"):c[i].equals(OpenableColumns.SIZE)?(Object)f.length():null;m.addRow(v);return m;}
  @Override public Uri insert(Uri u,ContentValues v){return null;}
  @Override public int delete(Uri u,String s,String[] a){return 0;}
  @Override public int update(Uri u,ContentValues v,String s,String[] a){return 0;}
}
