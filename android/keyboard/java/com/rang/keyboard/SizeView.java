package com.rang.keyboard;
import android.content.Context;import android.graphics.*;import android.view.*;import java.util.*;
/** Drag the top bar for height, the side bars for width; buttons dock it to a hand. */
final class SizeView extends View {
  interface Out{void size(int row,int width,int dock,boolean save);void done();void lift();}
  final KeyView kv;final Out out;final float d;private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);private int mode;private float x0,y0;private int r0,w0;
  private static final String[] L={"Left hand","Full","Right hand","Float","Done"};private final RectF[] b=new RectF[5];
  SizeView(Context c,KeyView k,Out o){super(c);kv=k;out=o;d=getResources().getDisplayMetrics().density;}
  @Override protected void onDraw(Canvas c){Palette q=kv.pal;float l=kv.ox+1.5f*d,r=kv.ox+kv.wide()-1.5f*d,h=getHeight()-2*d;p.setStyle(Paint.Style.FILL);p.setColor(q.bg);p.setAlpha(165);c.drawRect(0,0,getWidth(),getHeight(),p);
    p.setColor(q.ac);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.5f*d);c.drawRoundRect(l,1.5f*d,r,h,16*d,16*d,p);p.setStyle(Paint.Style.FILL);float m=(l+r)/2;c.drawRoundRect(m-32*d,0,m+32*d,12*d,6*d,6*d,p);c.drawRoundRect(l-d,h/2-28*d,l+11*d,h/2+28*d,6*d,6*d,p);c.drawRoundRect(r-11*d,h/2-28*d,r+d,h/2+28*d,6*d,6*d,p);
    p.setTextSize(15*d);p.setTypeface(Typeface.create("sans-serif-medium",0));p.setTextAlign(Paint.Align.CENTER);float[] w=new float[5];for(int i=0;i<5;i++)w[i]=p.measureText(L[i])+30*d;boolean fl=kv.cf.on(Conf.Sw.FLOAT);float g=8*d,a=w[0]+w[1]+w[2]+2*g,x=m-a/2,y=h/2-48*d;for(int i=0;i<5;i++){if(i==3){x=m-(w[4]+(fl?w[3]+g:0))/2;y+=52*d;if(!fl){b[3]=null;continue;}}b[i]=new RectF(x,y,x+w[i],y+44*d);x+=w[i]+g;p.setColor(q.ac);c.drawRoundRect(b[i],22*d,22*d,p);p.setColor(q.on);c.drawText(L[i],b[i].centerX(),b[i].centerY()+5.3f*d,p);}}
  @Override public boolean onTouchEvent(MotionEvent e){float x=e.getX(),y=e.getY();Conf c=kv.cf;switch(e.getActionMasked()){
      case MotionEvent.ACTION_DOWN:mode=0;x0=e.getRawX();y0=e.getRawY();r0=Math.round(kv.rowPx()/d);w0=c.width;for(int i=0;i<5;i++)if(b[i]!=null&&b[i].contains(x,y)){if(i==4)out.done();else if(i==3)out.lift();else out.size(c.row,i==1?100:Math.min(c.width,82),i,true);return true;}
        if(y<34*d)mode=1;else if(Math.abs(x-kv.ox)<40*d)mode=2;else if(Math.abs(x-kv.ox-kv.wide())<40*d)mode=3;return true;
      case MotionEvent.ACTION_MOVE:case MotionEvent.ACTION_UP:if(mode==0)return true;boolean s=e.getActionMasked()==MotionEvent.ACTION_UP;if(mode==1)out.size(Math.max(42,Math.min(74,Math.round(r0+(y0-e.getRawY())/d/kv.rows()))),c.width,c.dock,s);
        else{float dx=(e.getRawX()-x0)/getWidth()*100*(mode==2?-1:1)*(c.dock==1?2:1);out.size(c.row,Math.max(68,Math.min(100,Math.round(w0+dx))),c.dock,s);}}
    return true;}
}
