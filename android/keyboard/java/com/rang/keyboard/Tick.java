package com.rang.keyboard;
import android.animation.*;import android.content.Context;import android.graphics.*;import android.view.View;
/** A tick that draws itself once. */
final class Tick extends View {
  private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);private final Path all=new Path(),part=new Path();private final PathMeasure m=new PathMeasure();private float done=1;
  Tick(Context c,int colour){super(c);p.setColor(colour);p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
  /** Draws the tick over ms, or shows it right away when the phone has animations off. */
  void play(int ms){if(!Anim.on(getContext()))return;done=0;ValueAnimator a=ValueAnimator.ofFloat(0,1).setDuration(ms);a.setInterpolator(Ui.SMOOTH);a.addUpdateListener(x->{done=(float)x.getAnimatedValue();invalidate();});a.start();setScaleX(.5f);setScaleY(.5f);animate().scaleX(1).scaleY(1).setDuration(ms).setInterpolator(Ui.SPRING).start();}
  /** The tick draws itself from that time on, also when this view is made again on the way. */
  Tick since(long at){if(Anim.on(getContext()))from=at;return this;}private long from;
  @Override protected void onDraw(Canvas c){float s=Math.min(getWidth(),getHeight())/24f;if(from>0){float t=(android.os.SystemClock.uptimeMillis()-from)/300f;done=Ui.SMOOTH.getInterpolation(Anim.in01(t));if(t<1)postInvalidateOnAnimation();}if(s<=0||done<=0)return;c.translate((getWidth()-24*s)/2,(getHeight()-24*s)/2);p.setStrokeWidth(2.6f*s);all.reset();all.moveTo(5*s,12.6f*s);all.lineTo(10*s,17.4f*s);all.lineTo(19.2f*s,7.2f*s);m.setPath(all,false);part.reset();m.getSegment(0,m.getLength()*done,part,true);c.drawPath(part,p);}
}
