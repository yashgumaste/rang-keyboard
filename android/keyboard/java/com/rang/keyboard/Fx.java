package com.rang.keyboard;
import android.graphics.*;import android.graphics.drawable.Drawable;import android.os.SystemClock;import android.view.*;import java.util.*;
/** Short effects drawn over a view: dust, ticks, keys that fly and an emoji that floats up. They take no touches, and go by themselves.
 *  The dust follows RepGem's Dust Dissolve and the floating emoji follows Pow's Rise, both written again here for Rang. See NOTICE.md. */
final class Fx extends Drawable {
  interface Bit{/** Draws itself t seconds after it began. False once it is over. */boolean draw(Canvas c,float t);}
  private final ViewGroup host;private final float d;private final List<Bit> bits=new ArrayList<>();private final List<Long> from=new ArrayList<>();private final Runnable again=this::invalidateSelf;
  private static final Paint P=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
  Fx(ViewGroup host){this.host=host;d=host.getResources().getDisplayMetrics().density;}
  /** wait: milliseconds before it begins. Until then it is drawn as it is at the start. */
  void add(Bit b,int wait){if(bits.isEmpty())host.getOverlay().add(this);setBounds(0,0,host.getWidth(),host.getHeight());bits.add(b);from.add(SystemClock.uptimeMillis()+wait);invalidateSelf();}
  void clear(){bits.clear();from.clear();host.getOverlay().remove(this);}
  boolean busy(){return!bits.isEmpty();}
  @Override public void draw(Canvas c){long now=SystemClock.uptimeMillis();for(int i=0;i<bits.size();i++)if(!bits.get(i).draw(c,Math.max(0,now-from.get(i))/1000f)){bits.remove(i);from.remove(i--);}
    if(bits.isEmpty())host.post(()->{if(bits.isEmpty())host.getOverlay().remove(this);});else host.postOnAnimation(again);}
  @Override public void setAlpha(int a){}@Override public void setColorFilter(ColorFilter f){}@Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
  /** Where a place in the window is in the host. */
  float[] spot(int[] p){int[] h=Anim.place(host);return new float[]{p[0]-h[0],p[1]-h[1]};}
  /** A picture of something that has gone, and where it was. */
  static final class Shot{Bitmap b;float x,y;}
  /** at: where v was in the window. frame: the list it was in, which may have cut off a part of it. Null if nothing of it could be seen. */
  Shot shot(View v,int[] at,View frame){int[] f=Anim.place(frame);int t=Math.max(0,f[1]-at[1]),b=Math.min(v.getHeight(),f[1]+frame.getHeight()-at[1]);if(b-t<6*d)return null;Bitmap all=Anim.shot(v);if(all==null)return null;Shot s=new Shot();s.b=t==0&&b==v.getHeight()?all:Bitmap.createBitmap(all,0,t,all.getWidth(),b-t);float[] p=spot(at);s.x=p[0];s.y=p[1]+t;return s;}

  /** A number from 0 to 1 that is always the same for the same k and i. */
  private static float rnd(int k,int i){int z=k*374761393+i*668265263;z=(z^z>>>13)*1274126177;z^=z>>>16;return(z&0xfffff)/(float)0xfffff;}
  private static float ramp(float t,float a,float b){return Anim.in01((t-a)/(b-a));}

  /** A deleted thing is eaten away from the left and blows off as dots. */
  void dust(Shot s,int wait,int...cols){final Bitmap b=s.b;final float x0=s.x,y0=s.y,w=b.getWidth(),h=b.getHeight(),end=.42f;final int n=(int)Math.max(160,Math.min(620,w*h/(44*d*d)));final Path left=new Path();
    add((c,t)->{if(t<end){left.rewind();float th=t/end*1.22f-.06f;left.moveTo(x0+w+d,y0+h);left.lineTo(x0+w+d,y0);for(int j=0;j<=18;j++){float y=j/18f,x=0;while(x<1&&field(x,y)<th)x+=.02f;left.lineTo(x0+x*w,y0+y*h);}left.close();c.save();c.clipPath(left);P.setAlpha(255);c.drawBitmap(b,x0,y0,P);c.restore();}
      for(int i=0;i<n;i++){float x=rnd(7,i),y=.04f+.92f*rnd(8,i),age=t-Anim.in01((field(x,y)+.06f)/1.22f)*end;if(age<0)continue;float dur=.45f+.3f*rnd(13,i),u=Anim.in01((age-.08f*rnd(12,i))/dur);if(u>=1)continue;float e=Anim.smooth(u),q=1-(1-Math.min(1,age/.3f))*(1-Math.min(1,age/.3f)),far=(40+70*rnd(15,i))*d*e,a=-.3f+(rnd(16,i)*2-1)*.8f,sway=(float)Math.sin(e*7+rnd(19,i)*6.28f)*4*d*e;
        P.setColor(cols[(int)(rnd(18,i)*.999f*cols.length)]);P.setAlpha(Math.round(255*Math.min(1,age/.05f)*(1-ramp(u,.45f,1))));c.drawCircle(x0+x*w-(6+20*rnd(10,i))*d*q*(1-e)+(float)Math.cos(a)*far,y0+y*h+(float)Math.sin(a)*far+sway,(.8f+rnd(17,i)*.9f)*d,P);}
      P.setAlpha(255);return t<end+.85f;},wait);}
  private static float field(float x,float y){return x*.82f+((float)(Math.sin(x*17+y*6)*.5+Math.sin(x*7-y*13+1.7)*.35+Math.sin(y*21+x*3+.6)*.25)*.5f+.5f)*.22f;}

  /** A thing that was put right: colour runs over it, a tick draws itself, and it folds away. */
  void done(Shot o1,int wait,int back,int ink){final Bitmap b=o1.b;final float x=o1.x,y=o1.y,w=b.getWidth(),h=b.getHeight(),r=Math.min(16*d,h/2);final RectF o=new RectF(x,y,x+w,y+h);final Path in=new Path();in.addRoundRect(o,r,r,Path.Direction.CW);
    add((c,t)->{float u=Anim.smooth(ramp(t,.44f,.62f));if(u>=1)return false;c.save();c.scale(1-.12f*u,1-.5f*u,o.centerX(),o.centerY());int al=Math.round(255*(1-u));P.setColor(-1);P.setAlpha(al);float s=Anim.smooth(t/.2f);if(s<1)c.drawBitmap(b,x,y,P);
      if(s>0){c.save();c.clipPath(in);P.setColor(back);P.setAlpha(al);c.drawRect(x,y,x+w*s,y+h,P);c.restore();}tick(c,o.centerX(),o.centerY(),Math.min(30*d,h*.6f),ink,al,ramp(t,.14f,.36f));c.restore();return true;},wait);}
  /** Draws part of a tick, from 0 to 1. size: of the 24 by 24 grid that icons are on. */
  static void tick(Canvas c,float x,float y,float size,int col,int alpha,float part){if(part<=0)return;Paint q=new Paint(Paint.ANTI_ALIAS_FLAG);q.setStyle(Paint.Style.STROKE);q.setStrokeCap(Paint.Cap.ROUND);q.setStrokeJoin(Paint.Join.ROUND);q.setColor(col);q.setAlpha(alpha);float s=size/24;q.setStrokeWidth(2.8f*s);float a=5*1.414f,b=14.2f,l=part*(a+b);Path p=new Path();p.moveTo(x-7*s,y+s);float k=Math.min(1,l/a);p.lineTo(x+(-7+5*k)*s,y+(1+5*k)*s);if(l>a){k=(l-a)/b;p.lineTo(x+(-2+9*k)*s,y+(6-11*k)*s);}c.drawPath(p,q);}

  /** A thing you said no to slides off to the side. */
  void leave(Shot s,int wait){add((c,t)->{float u=t/.24f;if(u>=1)return false;P.setColor(-1);P.setAlpha(Math.round(255*(1-u)));c.drawBitmap(s.b,s.x+u*u*72*d,s.y,P);P.setAlpha(255);return true;},wait);}

  private int ups;
  /** An emoji that was put in floats up from where it was tapped. */
  void up(String s,float x,float y,float size){final int side=ups++%2==0?1:-1;final Paint q=new Paint(Paint.ANTI_ALIAS_FLAG);q.setTextAlign(Paint.Align.CENTER);q.setTextSize(size);final float mid=(q.ascent()+q.descent())/2;if(bits.size()>12)return;
    add((c,t)->{if(t>.85f)return false;float p=Anim.spring(t,.95f,.95f),z=.7f+.6f*Anim.spring(t,.32f,.55f);q.setAlpha(Math.round(255*(1-ramp(t,.5f,.85f))));c.save();c.translate(x+(float)Math.sin(p*4.4f)*9*d*side,y-p*58*d);c.rotate((1-p)*-9*side);c.scale(z,z);c.drawText(s,0,-mid,q);c.restore();return true;},0);}

  /** Coloured keys burst out of a few places and fall, when setup is finished. */
  void party(int...cols){final float w=host.getWidth(),h=host.getHeight();if(w<=0)return;for(int k=0;k<5;k++){final int id=k;final float x=w*(.5f+(k%2==0?1:-1)*.11f*k),y=h*(.2f+.1f*rnd(3,k));
      add((c,t)->{if(t>2)return false;float fade=1-ramp(t,1.1f,2);for(int i=0;i<46;i++){int n=id*100+i;double a=rnd(1,n)*6.283;float far=(60+150*rnd(2,n))*d*(1-(float)Math.exp(-3.6f*t)),z=(5+7*rnd(4,n))*d*Math.min(1,t/.1f),tall=.35f+.65f*(float)Math.abs(Math.cos(t*(4+5*rnd(5,n))+n));
          c.save();c.translate(x+(float)Math.cos(a)*far,y+(float)Math.sin(a)*far+150*d*t*t);c.rotate(rnd(6,n)*360+t*160*(rnd(7,n)-.5f));P.setColor(cols[n%cols.length]);P.setAlpha(Math.round(255*fade));c.drawRoundRect(-z*.6f,-z*.5f*tall,z*.6f,z*.5f*tall,z*.28f,z*.28f,P);c.restore();}P.setAlpha(255);return true;},k*170);}}

  /** The old look of the whole screen is wiped off at a slant, with a band of the new colour at the edge. */
  void wipe(Bitmap b,float x0,float y0,int band){final float w=b.getWidth(),h=b.getHeight(),lean=.28f*w;final Path p=new Path();add((c,t)->{float u=t/.46f;if(u>=1)return false;float x=-lean+(w+2*lean)*Anim.smooth(u);c.save();c.translate(x0,y0);c.clipRect(0,0,w,h);P.setColor(band);p.rewind();p.moveTo(x-46*d,h);p.lineTo(x-46*d+lean,0);p.lineTo(w+lean,0);p.lineTo(w+lean,h);p.close();c.drawPath(p,P);p.rewind();p.moveTo(x,h);p.lineTo(x+lean,0);p.lineTo(w+2*lean,0);p.lineTo(w+2*lean,h);p.close();c.save();c.clipPath(p);P.setColor(-1);c.drawBitmap(b,0,0,P);c.restore();c.restore();return true;},0);}
}
