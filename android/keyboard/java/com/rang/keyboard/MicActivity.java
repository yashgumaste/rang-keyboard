package com.rang.keyboard;
import android.Manifest;import android.app.Activity;import android.content.*;import android.net.Uri;import android.os.*;import android.provider.Settings;import android.widget.Toast;
/** A keyboard can't ask for the microphone itself, so this see-through screen asks and goes away. */
public class MicActivity extends Activity {
  /** An answer that comes back at once means Android no longer shows the question. */
  private long asked;
  @Override protected void onCreate(Bundle b){super.onCreate(b);asked=SystemClock.uptimeMillis();if(b==null)requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},1);}
  @Override public void onRequestPermissionsResult(int code,String[] n,int[] r){if(!Voice.allowed(this)&&n.length>0&&SystemClock.uptimeMillis()-asked<800&&!shouldShowRequestPermissionRationale(n[0])){Toast.makeText(this,"Allow the microphone under Permissions to use voice typing",Toast.LENGTH_LONG).show();startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.fromParts("package",getPackageName(),null)));}finish();}
}
