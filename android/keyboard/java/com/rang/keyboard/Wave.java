package com.rang.keyboard;
import android.content.Context;import android.graphics.*;import android.os.SystemClock;import android.view.View;
/** How loud it was over the last few seconds, newest on the right. Dots are silence. */
final class Wave extends View {
  private static final int STEP=70;private final float[] v=new float[160];private int at;private long next;private float now;private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);private final float d;private int loud,quiet;
  Wave(Context c){super(c);d=getResources().getDisplayMetrics().density;p.setStrokeCap(Paint.Cap.ROUND);setContentDescription("Listening");}
  void colours(int loud,int quiet){this.loud=loud;this.quiet=quiet;invalidate();}
  void clear(){java.util.Arrays.fill(v,0);now=0;next=SystemClock.uptimeMillis();invalidate();}
  void level(float x){now=Math.max(now,x);}
  @Override protected void onDraw(Canvas c){long t=SystemClock.uptimeMillis();if(t-next>2000)next=t;while(t>=next){v[at=(at+1)%v.length]=now;now*=.55f;next+=STEP;}
    float gap=5.4f*d,y=getHeight()/2f,x=getWidth()-4*d-(1-(next-t)/(float)STEP)*gap;p.setStrokeWidth(2.8f*d);for(int i=0;i<v.length&&x>3*d;i++,x-=gap){float q=v[(at-i+v.length)%v.length],k=q<.08f?0:(q*.9f+.1f)*(getHeight()/2f-9*d);p.setColor(k==0?quiet:loud);c.drawLine(x,y-k,x,y+k+.01f,p);}postInvalidateDelayed(16);}
}
