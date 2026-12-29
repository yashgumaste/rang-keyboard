package com.rang.keyboard;
import android.content.Context;import android.graphics.*;import android.view.View;
/** The letters, coloured by how often they have been typed. */
final class HeatView extends View {
  private final long[] n;private final Palette p;private final Paint q=new Paint(Paint.ANTI_ALIAS_FLAG);private final float d;private long max=1,all;
  HeatView(Context c,long[] n,Palette p){super(c);this.n=n.clone();this.p=p;d=getResources().getDisplayMetrics().density;for(long v:n){max=Math.max(max,v);all+=v;}q.setTextAlign(Paint.Align.CENTER);q.setTypeface(Typeface.create("sans-serif-medium",0));}
  @Override protected void onMeasure(int w,int h){setMeasuredDimension(MeasureSpec.getSize(w),Math.round(3*58*d));}
  @Override protected void onDraw(Canvas c){float u=getWidth()/10f,h=getHeight()/3f;for(int r=0;r<3;r++){String s=Engine.PAGES[0][r];float x=(10-s.length())/2f*u;for(int i=0;i<s.length();i++,x+=u){int l=s.charAt(i)-'a';int col=Palette.mix(p.bg,p.ac,.08f+.92f*n[l]/max);
        q.setColor(col);c.drawRoundRect(x+2*d,r*h+3*d,x+u-2*d,(r+1)*h-3*d,9*d,9*d,q);q.setColor(Palette.read(col,p.ac));q.setTextSize(18*d);c.drawText(""+s.charAt(i),x+u/2,r*h+h*.48f,q);q.setTextSize(10.5f*d);c.drawText(all==0?"":share(n[l]),x+u/2,r*h+h*.76f,q);}}}
  String share(long v){double t=100d*v/Math.max(1,all);return t>0&&t<1?"<1%":Math.round(t)+"%";}
}
