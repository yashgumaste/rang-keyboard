package com.rang.keyboard;
import android.animation.*;import android.content.Context;import android.content.res.ColorStateList;import android.graphics.*;import android.graphics.drawable.*;import android.view.*;import android.view.animation.Interpolator;import android.view.animation.*;import android.widget.*;
/** The Material 3 Expressive pieces Rang's screens are built from. */
final class Ui {
  static final Interpolator SPRING=new PathInterpolator(.34f,1.56f,.64f,1),SMOOTH=new PathInterpolator(.2f,0,0,1);
  static float dp(View v,float x){return x*v.getResources().getDisplayMetrics().density;}
  static GradientDrawable round(int c,float r){return corners(c,r,r,r,r);}
  static GradientDrawable corners(int c,float a,float b,float e,float f){GradientDrawable g=new GradientDrawable();g.setColor(c);g.setCornerRadii(new float[]{a,a,b,b,e,e,f,f});return g;}
  static Drawable tap(GradientDrawable g,int ink){return new RippleDrawable(ColorStateList.valueOf(ink&0xffffff|0x22000000),g,null);}
  /** Shrinks a little while pressed and springs back. */
  static void press(View v){v.setOnTouchListener((x,e)->{int a=e.getActionMasked();if(a==MotionEvent.ACTION_DOWN)x.animate().scaleX(.965f).scaleY(.965f).setDuration(110).setInterpolator(SMOOTH);else if(a==MotionEvent.ACTION_UP||a==MotionEvent.ACTION_CANCEL)x.animate().scaleX(1).scaleY(1).setDuration(380).setInterpolator(SPRING);return false;});}

  /** A flower-edged circle, Material's "cookie". */
  static Path cookie(float x,float y,float r,int n,float turn){Path p=new Path();for(int i=0;i<=180;i++){double a=i*Math.PI/90,k=r*(.93+.07*Math.cos(n*a));float u=(float)(x+k*Math.cos(a+turn)),v=(float)(y+k*Math.sin(a+turn));if(i==0)p.moveTo(u,v);else p.lineTo(u,v);}p.close();return p;}
  /** A symbol or a few letters on a coloured shape. */
  static final class Badge extends View{
    int back,ink,petals=9;String s;Typeface f;float size;private float turn;private final Paint q=new Paint(Paint.ANTI_ALIAS_FLAG);
    Badge(Context c,String s,Typeface f,float size,int back,int ink){super(c);this.s=s;this.f=f;this.size=size;this.back=back;this.ink=ink;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
    /** Turns once into place. */
    Badge spin(){ValueAnimator a=ValueAnimator.ofFloat(-1.2f,0);a.setDuration(900);a.setInterpolator(new OvershootInterpolator(1.4f));a.addUpdateListener(v->{turn=(float)v.getAnimatedValue();invalidate();});a.start();return this;}
    @Override protected void onDraw(Canvas c){float x=getWidth()/2f,y=getHeight()/2f,r=Math.min(x,y);q.setColor(back);if(petals>0)c.drawPath(cookie(x,y,r,petals,turn),q);else c.drawRoundRect(0,0,getWidth(),getHeight(),r*.66f,r*.66f,q);
      q.setColor(ink);q.setTypeface(f);q.setTextSize(dp(this,size));q.setTextAlign(Paint.Align.CENTER);Paint.FontMetrics m=q.getFontMetrics();Rect b=new Rect();q.getTextBounds(s,0,s.length(),b);c.drawText(s,x,y-b.exactCenterY(),q);}
  }
  /** Two colours side by side in one shape. on: a ring and a tick. */
  static final class Swatch extends View{final int a,b;final boolean on;final int ink;private final Paint q=new Paint(Paint.ANTI_ALIAS_FLAG);
    Swatch(Context c,int a,int b,boolean on,int ink){super(c);this.a=a;this.b=b;this.on=on;this.ink=ink;}
    @Override protected void onDraw(Canvas c){float x=getWidth()/2f,y=getHeight()/2f,r=Math.min(x,y);if(on){q.setColor(ink);c.drawPath(cookie(x,y,r,9,0),q);r-=dp(this,3);}else r-=dp(this,1.5f);Path p=cookie(x,y,r,9,0);if(!on){q.setColor(ink&0xffffff|0x40000000);c.drawPath(cookie(x,y,r+dp(this,1),9,0),q);}
      c.save();c.clipPath(p);c.drawColor(a);q.setColor(b);c.drawRect(x,0,getWidth(),getHeight(),q);c.restore();
      if(on){float s=dp(this,1.7f);q.setColor(Palette.cr(Color.WHITE,a)>=3?Color.WHITE:Color.BLACK);q.setStyle(Paint.Style.STROKE);q.setStrokeWidth(2.2f*s);q.setStrokeCap(Paint.Cap.ROUND);q.setStrokeJoin(Paint.Join.ROUND);Path t=new Path();t.moveTo(x-5.2f*s,y+.4f*s);t.lineTo(x-1.6f*s,y+3.9f*s);t.lineTo(x+5.2f*s,y-3.5f*s);c.drawPath(t,q);q.setStyle(Paint.Style.FILL);}}}

  /** A Material 3 switch: the handle grows and shows a tick when it is on. */
  static final class Toggle extends CompoundButton{
    private final Look k;private final Paint q=new Paint(Paint.ANTI_ALIAS_FLAG);private float at;private boolean ready;private ValueAnimator go;
    Toggle(Context c,Look k){super(c);this.k=k;setButtonDrawable(null);setBackground(null);setMinWidth(0);setMinimumWidth(0);setMinHeight(0);setMinimumHeight(0);ready=true;}
    @Override protected void onMeasure(int w,int h){setMeasuredDimension(Math.round(dp(this,54)),Math.round(dp(this,32)));}
    @Override public CharSequence getAccessibilityClassName(){return Switch.class.getName();}
    @Override public void setChecked(boolean on){boolean was=isChecked();super.setChecked(on);if(!ready||on==was)return;if(go!=null)go.cancel();if(!isLaidOut()){at=on?1:0;invalidate();return;}go=ValueAnimator.ofFloat(at,on?1:0);go.setDuration(320);go.setInterpolator(new OvershootInterpolator(1.6f));go.addUpdateListener(v->{at=(float)v.getAnimatedValue();invalidate();});go.start();}
    @Override protected void onDraw(Canvas c){float w=getWidth(),h=getHeight(),t=Math.max(0,Math.min(1,at)),s=dp(this,1);q.setStyle(Paint.Style.FILL);q.setColor(Palette.mix(k.top,k.pri,t));c.drawRoundRect(0,0,w,h,h/2,h/2,q);
      float r=(8+4*at)*s,x=h/2+(w-h)*at;q.setColor(Palette.mix(k.faint,k.onPri,t));c.drawCircle(x,h/2,r,q);if(t>.4f){q.setColor(k.pri);q.setAlpha(Math.round(255*(t-.4f)/.6f));q.setStyle(Paint.Style.STROKE);q.setStrokeWidth(2.2f*s);q.setStrokeCap(Paint.Cap.ROUND);q.setStrokeJoin(Paint.Join.ROUND);Path p=new Path();p.moveTo(x-4.5f*s,h/2+.3f*s);p.lineTo(x-1.3f*s,h/2+3.4f*s);p.lineTo(x+4.7f*s,h/2-3.2f*s);c.drawPath(p,q);}}
  }
  /** A slider with a thick track and a bar for a handle. */
  static final class Slider extends SeekBar{private final Look k;private final Paint q=new Paint(Paint.ANTI_ALIAS_FLAG);
    Slider(Context c,Look k){super(c);this.k=k;setSplitTrack(false);setBackground(null);int e=Math.round(dp(this,8));setPadding(e,0,e,0);setThumbOffset(0);}
    @Override protected synchronized void onDraw(Canvas c){float s=dp(this,1),l=getPaddingLeft(),r=getWidth()-l,y=getHeight()/2f,x=l+(r-l)*getProgress()/Math.max(1,getMax()),h=9*s,g=6*s;q.setColor(k.pri);if(x-g>l)c.drawPath(bar(l,x-g,y,h,8*s,2*s),q);q.setColor(k.top);if(r>x+g)c.drawPath(bar(x+g,r,y,h,2*s,8*s),q);q.setColor(k.pri);float t=isPressed()?1.2f*s:2*s;c.drawRoundRect(x-t,y-21*s,x+t,y+21*s,2*s,2*s,q);}
    private static Path bar(float l,float r,float y,float h,float a,float b){Path p=new Path();p.addRoundRect(l,y-h,r,y+h,new float[]{a,a,b,b,b,b,a,a},Path.Direction.CW);return p;}}
  /** A progress bar with a moving wave. Below zero it only moves, because the size isn't known. */
  static final class Wavy extends View{private final Paint q=new Paint(Paint.ANTI_ALIAS_FLAG);private final int ink,rest;private float at,to;private final boolean move;
    Wavy(Context c,int ink,int rest,boolean move){super(c);this.ink=ink;this.rest=rest;this.move=move;}
    void set(float v){to=v;if(!move)at=v;invalidate();}
    @Override protected void onDraw(Canvas c){float s=dp(this,1),y=getHeight()/2f,w=getWidth()-6*s,o=3*s,time=move&&ValueAnimator.areAnimatorsEnabled()?(System.nanoTime()/1000000%100000)/160f:0;at+=(to-at)*.12f;float e=o+w*(to<0?1:Math.max(.02f,at));q.setStyle(Paint.Style.STROKE);q.setStrokeWidth(4.5f*s);q.setStrokeCap(Paint.Cap.ROUND);
      q.setColor(rest);if(e+10*s<o+w)c.drawLine(e+10*s,y,o+w,y,q);q.setColor(ink);Path p=new Path();for(float x=o;x<=e;x+=2*s){float v=y+(float)Math.sin(x/(5.2f*s)-time)*3.2f*s;if(x==o)p.moveTo(x,v);else p.lineTo(x,v);}c.drawPath(p,q);if(move&&ValueAnimator.areAnimatorsEnabled()&&isShown())postInvalidateOnAnimation();else if(Math.abs(to-at)>.002f&&to>=0)postInvalidateOnAnimation();}}

  /** Rows that belong together: a small gap between them, and big corners only on the outside. */
  static final class Rows extends LinearLayout{private final Look k;
    Rows(Context c,Look k){super(c);this.k=k;setOrientation(VERTICAL);}
    @Override public void onViewAdded(View v){super.onViewAdded(v);shape();}
    @Override public void onViewRemoved(View v){super.onViewRemoved(v);shape();}
    private void shape(){int n=getChildCount();float o=dp(this,28),i=dp(this,8);for(int j=0;j<n;j++){View v=getChildAt(j);float a=j==0?o:i,b=j==n-1?o:i;GradientDrawable g=corners(v.getTag() instanceof Integer?(int)v.getTag():k.card,a,a,b,b);v.setBackground(v.isClickable()?tap(g,k.ink):g);v.setClipToOutline(true);LayoutParams lp=(LayoutParams)v.getLayoutParams();lp.topMargin=j==0?0:Math.round(dp(this,3));}}}

  /** A picture of the keyboard in many colours, for the top of the home screen. */
  static final class Keys extends View{private static final int[] C={0xffff7fd6,0xffffd84a,0xff5cf2a6,0xff7ab8ff,0xffb9a2ff,0xffffa366};private final Paint q=new Paint(Paint.ANTI_ALIAS_FLAG);private final Look k;private final long t0=System.nanoTime();
    Keys(Context c,Look k){super(c);this.k=k;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
    @Override protected void onDraw(Canvas c){float s=dp(this,1),w=getWidth(),h=getHeight(),u=w/10,r=h/3;boolean run=ValueAnimator.areAnimatorsEnabled();float t=run?(System.nanoTime()-t0)/1e9f:9;int[] n={10,9,7};for(int y=0;y<3;y++)for(int x=0;x<n[y];x++){float cx=(10-n[y])/2f*u+(x+.5f)*u,cy=(y+.5f)*r,wave=(cx/w+y*.12f)*C.length*.85f;int i=(int)wave;int col=Palette.mix(C[i%C.length],C[(i+1)%C.length],wave-i);if(!k.dark)col=Palette.mix(col,k.pri,.12f);
          float in=Math.max(0,Math.min(1,(t-(x+y)*.045f)/.4f)),z=SPRING.getInterpolation(in),a=u/2-2.2f*s,b=r/2-2.2f*s;q.setColor(col);c.drawRoundRect(cx-a*z,cy-b*z,cx+a*z,cy+b*z,b,b,q);}if(run&&t<1.4f)postInvalidateOnAnimation();}}
}
