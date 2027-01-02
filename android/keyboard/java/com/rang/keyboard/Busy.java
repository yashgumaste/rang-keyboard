package com.rang.keyboard;
import android.content.Context;import android.graphics.*;import android.os.SystemClock;import android.view.View;import android.widget.TextView;
/** What Rang shows while it checks or writes. All of it goes by the clock, so it runs on when a panel is made again on the way. */
final class Busy {
  private static long now(){return SystemClock.uptimeMillis();}
  /** Material's loading sign: one shape that keeps turning into the next. */
  static final class Load extends View{private static final float[][] S={{9,.13f},{5,.2f},{4,.22f},{12,.09f},{2,.26f},{7,.16f},{3,.18f}};private static final int EACH=700;private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);private final Path q=new Path();
    Load(Context c,int col){super(c);p.setColor(col);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
    @Override protected void onDraw(Canvas c){boolean on=Anim.on(getContext());long t=on?now():0;int i=(int)(t/EACH%S.length);float u=Anim.in01(Anim.spring(t%EACH/1000f,.4f,.75f)),x=getWidth()/2f,y=getHeight()/2f,r=Math.min(x,y)*.9f;double turn=t/EACH%8*Math.PI/4+u*Math.PI/4+t%8000*Math.PI/4000;float[] a=S[(i+S.length-1)%S.length],b=S[i];q.rewind();
      for(int k=0;k<120;k++){double w=k*Math.PI/60;float z=r*Anim.mix(edge(a,w),edge(b,w),u),px=x+z*(float)Math.cos(w+turn),py=y+z*(float)Math.sin(w+turn);if(k==0)q.moveTo(px,py);else q.lineTo(px,py);}q.close();c.drawPath(q,p);if(on&&isShown())postInvalidateOnAnimation();}
    private static float edge(float[] s,double w){return 1-s[1]*.5f+s[1]*.5f*(float)Math.cos(s[0]*w);}}
  /** Lines where the new message will stand, with light that keeps running over them. */
  static final class Lines extends View{private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);private final int dim,lit;private final Matrix m=new Matrix();private LinearGradient g;
    Lines(Context c,int dim,int lit){super(c);this.dim=dim;this.lit=lit;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
    @Override protected void onSizeChanged(int w,int h,int a,int b){g=new LinearGradient(0,0,w*.7f,w*.18f,new int[]{dim,lit,dim},null,Shader.TileMode.CLAMP);p.setShader(g);}
    @Override protected void onDraw(Canvas c){boolean on=Anim.on(getContext());float w=getWidth(),h=getHeight()/3f,t=on?now()%1300/1300f:.35f;m.setTranslate(w*(-.8f+1.9f*t),0);if(g!=null)g.setLocalMatrix(m);for(int i=0;i<3;i++)c.drawRoundRect(0,h*i+h*.18f,w*(i==2?.55f:i==1?.94f:1),h*(i+1)-h*.18f,h*.32f,h*.32f,p);if(on&&isShown())postInvalidateOnAnimation();}}
  /** Text that comes in from the top left, in a slanted line. */
  static final class Sweep extends TextView{private final long from;private final Paint p=new Paint();private static final int ALL=620;
    Sweep(Context c,long from){super(c);this.from=Anim.on(c)?from:0;p.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));}
    @Override protected void onDraw(Canvas c){float t=(now()-from)/(float)ALL;if(from==0||t>=1){super.onDraw(c);return;}float w=getWidth(),h=getHeight(),soft=w*.45f,far=(w+h*1.6f+soft)*Anim.in01(t);
      // The line goes through far on the top edge, and lower lines of text come a little later.
      int s=c.saveLayer(0,0,w,h,null);super.onDraw(c);p.setShader(new LinearGradient(far-soft,0,far-soft+soft*.38f,soft*.486f,0xff000000,0,Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,p);c.restoreToCount(s);postInvalidateOnAnimation();}}
}
