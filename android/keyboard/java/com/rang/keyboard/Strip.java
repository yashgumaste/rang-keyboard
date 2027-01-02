package com.rang.keyboard;
import android.content.Context;import android.os.SystemClock;import android.view.*;import android.widget.*;import java.util.*;
/** A row that is filled again at every letter, such as the words above the keys. What is new and has the tag POP grows in, with FADE it fades in. CHIP is for the word that will be used: it grows in when there was none before. Any of these that was there before and has another place now slides to it. Plain words have no tag and simply change, so they stay easy to read while you type. */
final class Strip extends LinearLayout {
  static final String POP="pop",FADE="fade",CHIP="chip";/** There is a word with the tag CHIP. */private boolean chip;
  /** Where each view was, and when it came. */private final Map<String,Float> at=new HashMap<>();private final Map<String,Long> born=new HashMap<>();private boolean dirty;private boolean first=true;
  Strip(Context c){super(c);}
  private static String name(View v){CharSequence t=v instanceof TextView?((TextView)v).getText():null;return(t==null||t.length()==0?v.getContentDescription()==null?"":v.getContentDescription():t)+"";}
  @Override public void onViewRemoved(View v){super.onViewRemoved(v);begin();if(v.getWidth()>0)at.put(name(v),v.getX());v.animate().cancel();}
  @Override public void onViewAdded(View v){super.onViewAdded(v);begin();}
  private void begin(){if(!dirty){dirty=true;at.clear();}}
  @Override protected void onLayout(boolean ch,int l,int t,int r,int b){super.onLayout(ch,l,t,r,b);if(!dirty||getWidth()==0)return;dirty=false;long now=SystemClock.uptimeMillis();Map<String,Long> had=new HashMap<>(born);born.clear();boolean move=!first&&Anim.on(getContext());first=false;int n=0;boolean had1=chip;chip=false;
    for(int i=0;i<getChildCount();i++){View v=getChildAt(i);String s=name(v);if(v.getTag()==CHIP){chip=true;v.setTag(had1&&!had.containsKey(s)?null:POP);}Long since=had.get(s);boolean old=since!=null&&at.containsKey(s);if(!old)since=now+(v.getTag()==POP?34L*Math.min(7,n++):0);born.put(s,since);if(!move)continue;
      if(old&&v.getTag()!=null&&Math.abs(at.get(s)-v.getLeft())>1){v.setTranslationX(at.get(s)-v.getLeft());v.animate().translationX(0).setDuration(260).setInterpolator(Anim.MOVE).start();}
      // If the row was filled again while something was still coming in, it goes on from there.
      if(v.getTag()!=null&&now-since<420)come(v,since);}}
  private void come(View v,long since){boolean pop=v.getTag()==POP;long t=SystemClock.uptimeMillis()-since;float z=!pop||t>=420?1:.5f+.5f*Anim.spring(t/1000f,.28f,.58f);v.setScaleX(z);v.setScaleY(z);v.setAlpha(Anim.in01(t/110f));if(t<(pop?420:110))v.postOnAnimation(()->{if(v.getParent()==this)come(v,since);});}
}
