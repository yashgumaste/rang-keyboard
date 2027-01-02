package com.rang.keyboard;
import android.content.Context;import android.graphics.*;import android.os.SystemClock;import android.widget.LinearLayout;
/** The row of emoji groups. The coloured shape behind the open one slides over from the one that was open before. */
final class Tabs extends LinearLayout {
  private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);private final float d;private int on;private float was;private long since;
  /** was: the group that was open, or -1. */
  Tabs(Context c,int on,int was){super(c);d=getResources().getDisplayMetrics().density;this.on=on;if(was>=0&&was!=on&&Anim.on(c)){this.was=was;since=SystemClock.uptimeMillis();}setWillNotDraw(false);}
  void colour(int c){p.setColor(c);invalidate();}
  @Override protected void onDraw(Canvas c){super.onDraw(c);if(on>=getChildCount()||p.getColor()==0)return;float t=(SystemClock.uptimeMillis()-since)/1000f,x=on,wide=0;if(since>0&&t<.5f){x=Anim.mix(was,on,Anim.spring(t,.34f,.72f));
      // Stretches while it travels, like a drop.
      wide=Math.min(.5f,Math.abs(on-was)*.18f)*(float)Math.sin(Math.PI*Anim.in01(t/.26f));postInvalidateOnAnimation();}float w=getChildAt(0).getWidth(),l=getChildAt(0).getLeft()+x*w-wide*w/2,r=l+w+wide*w,top=getChildAt(0).getTop()+3*d,b=getChildAt(0).getBottom()-3*d;c.drawRoundRect(l,top,r,b,15*d,15*d,p);}
}
