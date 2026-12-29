package com.rang.keyboard;
import android.content.Context;import android.graphics.*;import android.view.View;
/** Line icons on a 24 grid. M x y, L x y, Z close, O cx cy r, R l t r b radius. */
final class Icon extends View {
  static final String CLIP="R 5 5 19 21 3 M 9 5 L 9 3 L 15 3 L 15 5 M 9 11 L 15 11 M 9 15 L 13 15",SIZE="M 14 4 L 20 4 L 20 10 M 10 20 L 4 20 L 4 14 M 20 4 L 13 11 M 4 20 L 11 13",
    DROP="M 12 3 L 17.2 9.6 L 18.6 13.4 L 17.6 17.4 L 14.6 20.2 L 12 20.8 L 9.4 20.2 L 6.4 17.4 L 5.4 13.4 L 6.8 9.6 Z M 9 14 L 9.6 16 L 11.4 17.4",PIN="M 9 4 L 15 4 L 14 10 L 17 13 L 7 13 L 10 10 Z M 12 13 L 12 20",X="M 6 6 L 18 18 M 18 6 L 6 18",
    SHIFT="M 12 4 L 20 13 L 16 13 L 16 20 L 8 20 L 8 13 L 4 13 Z",BACK="M 2 12 L 8 5 L 21 5 L 21 19 L 8 19 Z M 11 9 L 17 15 M 17 9 L 11 15",ENTER="M 20 6 L 20 13 L 5 13 M 9 8 L 4 13 L 9 18",FIND="O 11 11 6 M 15.5 15.5 L 20 20",SEND="M 4 5 L 21 12 L 4 19 L 7 12 Z M 7 12 L 13 12",TICK="M 5 13 L 10 18 L 19 7",NEXT="M 4 12 L 17 12 M 12 6 L 18 12 L 12 18 M 21 6 L 21 18",SMILE="O 12 12 8.5 O 9 10 .6 O 15 10 .6 M 8 14.2 L 9.6 15.8 L 12 16.5 L 14.4 15.8 L 16 14.2";
  static Path path(String s){Path p=new Path();String[] t=s.split(" ");for(int i=0;i<t.length;){switch(t[i]){case"M":p.moveTo(f(t[i+1]),f(t[i+2]));i+=3;break;case"L":p.lineTo(f(t[i+1]),f(t[i+2]));i+=3;break;case"O":p.addCircle(f(t[i+1]),f(t[i+2]),f(t[i+3]),Path.Direction.CW);i+=4;break;case"R":p.addRoundRect(f(t[i+1]),f(t[i+2]),f(t[i+3]),f(t[i+4]),f(t[i+5]),f(t[i+5]),Path.Direction.CW);i+=6;break;default:p.close();i++;}}return p;}
  private static float f(String s){return Float.parseFloat(s);}
  static void draw(Canvas c,String s,float cx,float cy,float size,int col,boolean fill){Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(col);p.setStyle(fill?Paint.Style.FILL_AND_STROKE:Paint.Style.STROKE);p.setStrokeWidth(1.9f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);c.save();c.translate(cx-size/2,cy-size/2);c.scale(size/24,size/24);c.drawPath(path(s),p);c.restore();}
  String s;int col;boolean fill;Icon(Context c,String s,String label){super(c);this.s=s;setContentDescription(label);setClickable(true);}
  void set(int col,boolean fill){this.col=col;this.fill=fill;invalidate();}
  @Override protected void onDraw(Canvas c){draw(c,s,getWidth()/2f,getHeight()/2f,22*getResources().getDisplayMetrics().density,col,fill);}
}
