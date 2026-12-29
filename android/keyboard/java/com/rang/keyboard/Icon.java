package com.rang.keyboard;
import android.animation.ValueAnimator;import android.content.Context;import android.graphics.*;import android.graphics.drawable.Drawable;import android.view.View;
/** Line icons on a 24 grid. M x y, L x y, Z close, O cx cy r, R l t r b radius. */
final class Icon extends View {
  static final String SHIFT="M 12 4 L 20 13 L 16 13 L 16 20 L 8 20 L 8 13 L 4 13 Z",BACK="M 2 12 L 8 5 L 21 5 L 21 19 L 8 19 Z M 11 9 L 17 15 M 17 9 L 11 15",ENTER="M 20 6 L 20 13 L 5 13 M 9 8 L 4 13 L 9 18",FIND="O 11 11 6 M 15.5 15.5 L 20 20",SEND="M 4 5 L 21 12 L 4 19 L 7 12 Z M 7 12 L 13 12",TICK="M 5 13 L 10 18 L 19 7",NEXT="M 4 12 L 17 12 M 12 6 L 18 12 L 12 18 M 21 6 L 21 18",SPACE="M 4 10 L 4 15 L 20 15 L 20 10",SMILE="O 12 12 8.5 O 9 10 .6 O 15 10 .6 M 8 14.2 L 9.6 15.8 L 12 16.5 L 14.4 15.8 L 16 14.2";
  static Path path(String s){Path p=new Path();String[] t=s.split(" ");for(int i=0;i<t.length;){switch(t[i]){case"M":p.moveTo(f(t[i+1]),f(t[i+2]));i+=3;break;case"L":p.lineTo(f(t[i+1]),f(t[i+2]));i+=3;break;case"O":p.addCircle(f(t[i+1]),f(t[i+2]),f(t[i+3]),Path.Direction.CW);i+=4;break;case"R":p.addRoundRect(f(t[i+1]),f(t[i+2]),f(t[i+3]),f(t[i+4]),f(t[i+5]),f(t[i+5]),Path.Direction.CW);i+=6;break;default:p.close();i++;}}return p;}
  private static float f(String s){return Float.parseFloat(s);}
  static void draw(Canvas c,String s,float cx,float cy,float size,int col,boolean fill){Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(col);p.setStyle(fill?Paint.Style.FILL_AND_STROKE:Paint.Style.STROKE);p.setStrokeWidth(1.9f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);c.save();c.translate(cx-size/2,cy-size/2);c.scale(size/24,size/24);c.drawPath(path(s),p);c.restore();}
  static void gear(Canvas c,float x,float y,float size,int col,int hole){Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(col);p.setStrokeWidth(size*.2f);float r=size*.32f;for(int i=0;i<4;i++){double a=i*Math.PI/4;float s=(float)Math.sin(a)*size*.48f,k=(float)Math.cos(a)*size*.48f;c.drawLine(x-k,y-s,x+k,y+s,p);}c.drawCircle(x,y,r,p);p.setColor(hole);c.drawCircle(x,y,r*.45f,p);}

  /** A strip or panel button: a Material Symbol, on a tonal shape that squares up while it is on. */
  private final Drawable pic;private final Paint back=new Paint(Paint.ANTI_ALIAS_FLAG);private final float d;private int col,tone;private float corner=1;private ValueAnimator morph;
  Icon(Context c,int res,String label){super(c);d=getResources().getDisplayMetrics().density;pic=c.getDrawable(res).mutate();setContentDescription(label);setClickable(true);}
  /** tone 0 draws no shape. */
  void set(int col,int tone,boolean on){this.col=col;this.tone=tone;float to=on?.45f:1;if(to!=corner&&(morph==null||!morph.isRunning())){if(isLaidOut()){morph=ValueAnimator.ofFloat(corner,to);morph.setDuration(200);morph.addUpdateListener(v->{corner=(float)v.getAnimatedValue();invalidate();});morph.start();}else corner=to;}invalidate();}
  @Override protected void onDraw(Canvas c){float x=getWidth()/2f,y=getHeight()/2f,w=19*d,h=15.5f*d,i=(tone==0?11:10)*d;if(tone!=0){back.setColor(tone);w=Math.min(w,x-d);c.drawRoundRect(x-w,y-h,x+w,y+h,h*corner,h*corner,back);}pic.setTint(col);pic.setBounds(Math.round(x-i),Math.round(y-i),Math.round(x+i),Math.round(y+i));pic.draw(c);}
}
