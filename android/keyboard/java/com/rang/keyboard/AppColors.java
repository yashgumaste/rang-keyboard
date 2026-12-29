package com.rang.keyboard;
import android.content.*;import android.content.pm.*;import android.content.res.*;import android.graphics.*;import android.graphics.drawable.Drawable;
import java.util.*;
/** Works out an app's two colours without seeing the screen: its declared theme, then its icon. */
final class AppColors {
  static boolean night(Context c){return(c.getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;}
  static float sat(int c){float[] h=new float[3];Color.colorToHSV(c,h);return h[1]*Math.min(1,h[2]*1.6f);}
  static int[] guess(Context c,String pkg){boolean nt=night(c);int bg=nt?0xff121212:0xfffafafa,ac=0;
    try{PackageManager pm=c.getPackageManager();Intent li=pm.getLaunchIntentForPackage(pkg);Context t=c.createPackageContext(pkg,0).createConfigurationContext(c.getResources().getConfiguration());int th=0;
      if(li!=null&&li.getComponent()!=null)th=pm.getActivityInfo(li.getComponent(),0).getThemeResource();if(th==0)th=pm.getApplicationInfo(pkg,0).theme;
      if(th!=0){t.setTheme(th);TypedArray a=t.obtainStyledAttributes(new int[]{android.R.attr.colorBackground});int b=a.getColor(0,bg);a.recycle();if(Color.alpha(b)==255&&(Color.luminance(b)<.35)==nt)bg=b;
        a=t.obtainStyledAttributes(new int[]{android.R.attr.colorAccent});int x=a.getColor(0,0);a.recycle();a=t.obtainStyledAttributes(new int[]{android.R.attr.colorPrimary});int y=a.getColor(0,0);a.recycle();
        if(sat(x)>.35f&&!stock(x))ac=x;else if(sat(y)>.35f&&!stock(y))ac=y;}
    }catch(Exception e){}
    if(ac==0){List<Integer> l=icon(c,pkg);if(!l.isEmpty())ac=l.get(0);}
    if(ac==0)ac=nt?0xffd8dade:0xff3c4043;return new int[]{bg,ac};}
  private static boolean stock(int c){switch(c|0xff000000){case 0xff008577:case 0xff009688:case 0xff80cbc4:case 0xffff4081:case 0xff6750a4:case 0xffd0bcff:case 0xff6200ee:case 0xffbb86fc:case 0xff03dac5:case 0xff03dac6:case 0xff3f51b5:return true;}return false;}
  static List<Integer> icon(Context c,String pkg){List<Integer> out=new ArrayList<>();try{Drawable d=c.getPackageManager().getApplicationIcon(pkg);int n=64;Bitmap b=Bitmap.createBitmap(n,n,Bitmap.Config.ARGB_8888);d.setBounds(0,0,n,n);d.draw(new Canvas(b));
      int[] px=new int[n*n];b.getPixels(px,0,n,0,0,n,n);double[][] m=new double[24][4];for(int p:px){if(Color.alpha(p)<200)continue;float[] h=new float[3];Color.colorToHSV(p,h);if(h[1]<.35f||h[2]<.25f)continue;double[] q=m[(int)(h[0]/15)%24];double w=h[1];q[0]+=w;q[1]+=w*Color.red(p);q[2]+=w*Color.green(p);q[3]+=w*Color.blue(p);}
      Arrays.sort(m,(x,y)->Double.compare(y[0],x[0]));for(int i=0;i<4;i++)if(m[i][0]>40)out.add(Color.rgb((int)(m[i][1]/m[i][0]),(int)(m[i][2]/m[i][0]),(int)(m[i][3]/m[i][0])));
    }catch(Exception e){}return out;}
}
