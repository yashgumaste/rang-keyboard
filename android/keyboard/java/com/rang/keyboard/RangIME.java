package com.rang.keyboard;
import android.animation.ValueAnimator;import android.content.*;import android.graphics.*;import android.graphics.drawable.*;import android.inputmethodservice.InputMethodService;import android.net.Uri;import android.os.*;import android.provider.Settings;import android.text.*;import android.util.DisplayMetrics;import android.view.*;import android.view.inputmethod.*;import android.widget.*;
import android.content.ClipboardManager;import com.rang.keyboard.Conf.Sw;
import java.util.*;
public class RangIME extends InputMethodService implements KeyView.Out,SharedPreferences.OnSharedPreferenceChangeListener {
  private static final int KEYS=0,CLIPS=1,PROOF=2,SIZE=3,EMOJI=4;
  SharedPreferences sp;Conf cf;final Lang lang=new Lang();final Follow follow=new Follow(lang);Emojis emojis;Learn learn;Clips clips;Shots shots;Palette pal=new Palette(0xfffafafa,0xff12805c,0);String pkg="";float d;
  /** pass: a password. quiet: nothing to suggest. plain: names, addresses and links, where words must stay as typed. secret: the app asked not to learn from this. */
  boolean pass,quiet,plain,secret;/** The app itself asked not to learn. */private boolean asked;
  LinearLayout root,strip,sug,hits;HorizontalScrollView hitRow;FrameLayout body;KeyView kv;SizeView sv;ScrollView panel;LinearLayout emo;GridView grid;Icon bClip,bMask,bMic,bSize;int open;/** What the enter key shows in this text box. */private String enter=Icon.ENTER;
  ValueAnimator anim;final Handler h=new Handler(Looper.getMainLooper());ClipboardManager cm;Clips.Clip fresh;long freshAt;

  /* ---- start and stop ---- */
  final ClipboardManager.OnPrimaryClipChangedListener cl=this::copied;
  @Override public void onCreate(){super.onCreate();d=getResources().getDisplayMetrics().density;sp=Conf.sp(this);cf=new Conf(sp);sp.registerOnSharedPreferenceChangeListener(this);learn=Learn.get(this);lang.learn=learn;words();Updater.plan(this);emojis=new Emojis(this);
    new Thread(()->{try{lang.load(getAssets().open("words.txt"),getAssets().open("indian.txt"),getAssets().open("next.txt"));lang.sense.load(getAssets().open("sense.bin"));follow.load(getAssets().open("follow.txt"),getAssets().open("emoji-words.txt"));Proofs.words=lang;Proof.live(lang,"I going ");emojis.read(getAssets().open("emoji.txt"));h.post(()->{if(open==EMOJI)show(EMOJI);});emojis.words(getAssets().open("emoji-find.txt"));h.post(()->{if(seeking())search();});}catch(java.io.IOException e){}},"words").start();
    clips=new Clips(this,sp);cm=getSystemService(ClipboardManager.class);cm.addPrimaryClipChangedListener(cl);shots=new Shots(this,sp,(u,type)->{if(!pass&&!Conf.incognito(sp))clips.add(getContentResolver(),u,type,"Screenshot",this::pictured);});}
  @Override public void onDestroy(){hush();h.removeCallbacksAndMessages(null);learn.save();if(anim!=null)anim.cancel();shots.set(false);sp.unregisterOnSharedPreferenceChangeListener(this);cm.removePrimaryClipChangedListener(cl);super.onDestroy();}
  @Override public boolean onEvaluateFullscreenMode(){return false;}
  int dp(float v){return Math.round(v*d);}
  private void words(){lang.indian=cf.on(Sw.INDIAN);lang.own=cf.on(Sw.OWN);lang.blocked=cf.on(Sw.BLOCK)?blocked(sp):Collections.emptySet();cuts=cf.on(Sw.CUTS)?Cuts.all(sp):Collections.emptyMap();}

  @Override public View onCreateInputView(){
    root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setClipChildren(false);strip=new LinearLayout(this);strip.setGravity(Gravity.CENTER_VERTICAL);strip.setPadding(dp(4),0,dp(4),0);
    bClip=icon(R.drawable.clip,"Clipboard",CLIPS);sug=new Strip(this);sug.setGravity(Gravity.CENTER_VERTICAL);strip.addView(bClip,dp(44),dp(42));bMask=new Icon(this,R.drawable.mask,"Incognito");bMask.setOnClickListener(v->{if(Anim.on(this)){v.setRotationY(0);v.animate().rotationY(360).setDuration(520).setInterpolator(Ui.SMOOTH).start();}boolean on=!Conf.incognito(sp);sp.edit().putBoolean("incogOn",on).apply();say(on?"Incognito: nothing is learned":"Incognito is off");});strip.addView(bMask,dp(44),dp(42));strip.addView(sug,new LinearLayout.LayoutParams(0,-1,1));bProof=new Icon(this,R.drawable.check,"Check my writing");bProof.setVisibility(View.GONE);bProof.setOnClickListener(v->{if(open==PROOF)show(KEYS);else check();});strip.addView(bProof,dp(44),dp(42));bMic=icon(R.drawable.mic,"Voice typing",0);bMic.setOnClickListener(v->speak());strip.addView(bMic,dp(44),dp(42));bSize=icon(R.drawable.resize,"Resize",SIZE);bSize.setOnClickListener(v->{if(floats)floating(false);else{query=null;show(open==SIZE?KEYS:SIZE);}});strip.addView(bSize,dp(44),dp(42));
    talk=new LinearLayout(this);talk.setGravity(Gravity.CENTER_VERTICAL);bDrop=new Icon(this,R.drawable.close,"Cancel voice typing");bDrop.setOnClickListener(v->cancelTalk());bStop=new Icon(this,R.drawable.stop,"Finish voice typing");bStop.setOnClickListener(v->voice.end());wave=new Wave(this);
    talk.addView(bDrop,dp(44),dp(42));LinearLayout.LayoutParams wl=new LinearLayout.LayoutParams(0,-1,1);wl.leftMargin=wl.rightMargin=dp(6);talk.addView(wave,wl);talk.addView(bStop,dp(44),dp(42));talk.setVisibility(View.GONE);strip.addView(talk,new LinearLayout.LayoutParams(-1,-1));
    root.addView(strip,new LinearLayout.LayoutParams(-1,dp(42)));
    hits=new Strip(this);hits.setPadding(dp(8),0,dp(8),dp(6));hitRow=new HorizontalScrollView(this);hitRow.setHorizontalScrollBarEnabled(false);hitRow.addView(hits);hitRow.setVisibility(View.GONE);root.addView(hitRow,new LinearLayout.LayoutParams(-1,dp(62)));
    kv=new KeyView(this,cf,pal,this);body=new FrameLayout(this){@Override protected void onMeasure(int w,int hh){kv.measure(w,0);((LayoutParams)panel.getLayoutParams()).bottomMargin=((LayoutParams)emo.getLayoutParams()).bottomMargin=kv.barPx();super.onMeasure(w,MeasureSpec.makeMeasureSpec(kv.getMeasuredHeight(),MeasureSpec.EXACTLY));}};body.setClipChildren(false);body.addView(kv,new FrameLayout.LayoutParams(-1,-2));
    panel=new ScrollView(this);panel.setOutlineProvider(ViewOutlineProvider.BOUNDS);panel.setClipToOutline(true);panel.setVisibility(View.GONE);body.addView(panel,new FrameLayout.LayoutParams(-1,-1));
    emo=new LinearLayout(this);emo.setOrientation(LinearLayout.VERTICAL);emo.setVisibility(View.GONE);body.addView(emo,new FrameLayout.LayoutParams(-1,-1));
    sv=new SizeView(this,kv,new SizeView.Out(){public void size(int r,int w,int k,boolean s){if(s)sp.edit().putInt("row",r).putInt("width",w).putInt("dock",k).apply();else{Conf c=Conf.sized(sp,r,w,k);c.app(sp,who());cf=c;kv.cf=c;kv.requestLayout();kv.still=true;kv.build();kv.still=false;sv.invalidate();}}public void done(){show(KEYS);}public void lift(){floating(true);}});sv.setVisibility(View.GONE);body.addView(sv,new FrameLayout.LayoutParams(-1,-1));
    root.addView(body,new LinearLayout.LayoutParams(-1,-2));    grip=new View(this){final Paint q=new Paint(Paint.ANTI_ALIAS_FLAG);@Override protected void onDraw(Canvas c){float x=getWidth()/2f,y=getHeight()/2f-dp(2);q.setColor(Palette.mix(pal.bg,pal.ink,.55f));c.drawRoundRect(x-dp(26),y-dp(2.5f),x+dp(26),y+dp(2.5f),dp(3),dp(3),q);}};grip.setContentDescription("Move the keyboard");grip.setOnTouchListener(this::drag);root.addView(grip,new LinearLayout.LayoutParams(-1,dp(28)));
    stage=new FrameLayout(this){@Override protected void onMeasure(int w,int hh){if(floats&&MeasureSpec.getMode(hh)!=MeasureSpec.UNSPECIFIED)hh=MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(hh),MeasureSpec.EXACTLY);super.onMeasure(w,hh);}
      @Override protected void onLayout(boolean ch,int l,int t,int r,int b){super.onLayout(ch,l,t,r,b);if(floats)place();}};stage.setClipChildren(false);stage.addView(root);fx=new Fx(stage);for(Icon i:new Icon[]{bClip,bMask,bProof,bMic,bSize,bDrop,bStop})Ui.press(i);floats=cf.on(Sw.FLOAT)&&sp.getBoolean("floating",false);cf=conf();cf.app(sp,who());kv.cf=cf;settle();buttons();tint();return stage;}

  /** Once the keyboard is on the screen, its keys come up. */
  @Override public void onWindowShown(){super.onWindowShown();if(kv!=null&&open==KEYS)kv.opened();}
  /* ---- floating ---- */
  /** For what flies over the keyboard. */private Fx fx;private FrameLayout stage;private View grip;private boolean floats;private float gx,gy;
  /** The settings, with a smaller keyboard while it floats. */
  private Conf conf(){return floats?Conf.sized(sp,Math.round(sp.getInt("row",54)*.82f),100,1):new Conf(sp);}
  private void floating(boolean on){floats=on;sp.edit().putBoolean("floating",on).apply();cf=conf();cf.app(sp,who());kv.cf=cf;settle();buttons();show(KEYS);kv.requestLayout();if(Anim.on(this)){root.setScaleX(.88f);root.setScaleY(on?.88f:1);root.animate().scaleX(1).scaleY(1).setDuration(460).setInterpolator(Anim.POP).start();}}
  /** Sizes the keyboard for floating or for the bottom of the screen. */
  private void settle(){DisplayMetrics m=getResources().getDisplayMetrics();FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(floats?Math.min(dp(400),Math.round(m.widthPixels*.82f)):-1,-2);root.setLayoutParams(p);root.setElevation(floats?dp(8):0);root.setTranslationX(0);root.setTranslationY(0);grip.setVisibility(floats?View.VISIBLE:View.GONE);bSize.setContentDescription(floats?"Put the keyboard back at the bottom":"Resize");
    ViewGroup.LayoutParams s=stage.getLayoutParams();if(s!=null){s.height=floats?-1:-2;stage.setLayoutParams(s);}stage.requestLayout();}
  /** Puts the floating keyboard where it was left, kept inside the screen. */
  private void place(){float w=stage.getWidth()-root.getWidth(),hh=stage.getHeight()-root.getHeight();root.setTranslationX(Math.max(0,w)*sp.getFloat("floatX",.5f));root.setTranslationY(Math.max(0,hh)*sp.getFloat("floatY",.55f));}
  private boolean drag(View v,MotionEvent e){float w=Math.max(1,stage.getWidth()-root.getWidth()),hh=Math.max(1,stage.getHeight()-root.getHeight());switch(e.getActionMasked()){
      case MotionEvent.ACTION_DOWN:gx=e.getRawX()-root.getTranslationX();gy=e.getRawY()-root.getTranslationY();return true;
      case MotionEvent.ACTION_MOVE:root.setTranslationX(Math.max(0,Math.min(w,e.getRawX()-gx)));root.setTranslationY(Math.max(0,Math.min(hh,e.getRawY()-gy)));return true;
      case MotionEvent.ACTION_UP:case MotionEvent.ACTION_CANCEL:sp.edit().putFloat("floatX",root.getTranslationX()/w).putFloat("floatY",root.getTranslationY()/hh).apply();stage.requestLayout();}return true;}
  /** While it floats, the app keeps the whole screen and gets every touch outside the keyboard. */
  @Override public void onComputeInsets(Insets o){super.onComputeInsets(o);if(!floats||root==null||!root.isShown())return;View w=getWindow().getWindow().getDecorView();o.contentTopInsets=o.visibleTopInsets=w.getHeight();int[] p=new int[2];root.getLocationInWindow(p);o.touchableInsets=Insets.TOUCHABLE_INSETS_REGION;o.touchableRegion.set(p[0],p[1],p[0]+root.getWidth(),p[1]+root.getHeight());}
  private Icon icon(int res,String l,int n){Icon i=new Icon(this,res,l);i.setOnClickListener(v->{query=null;show(open==n?KEYS:n);});return i;}
  private void buttons(){if(voice!=null)return;bClip.setVisibility(cf.on(Sw.CLIP)?View.VISIBLE:View.GONE);bSize.setVisibility(cf.on(Sw.SIZE)||floats?View.VISIBLE:View.GONE);bMic.setVisibility(cf.on(Sw.VOICE)&&!pass&&Voice.possible(this)?View.VISIBLE:View.GONE);mask();}
  /* ---- incognito ---- */
  /** A letter has been typed since the keyboard opened. */private boolean begun;
  /** The incognito button makes room for the words once you type, but stays as a reminder while it is on. */
  private void mask(){if(bMask!=null&&voice==null)bMask.setVisibility(cf.on(Sw.INCOG)&&!pass&&(Conf.incognito(sp)||!begun||before(1).isEmpty()&&after())?View.VISIBLE:View.GONE);}
  /** Follows the incognito switch, here or in settings. */
  private void incognito(){boolean on=Conf.incognito(sp);secret=asked||on;if(on)fresh=null;if(kv==null)return;kv.priv=on;kv.invalidate();mask();if(bMask!=null)button(bMask,on);suggest();}


  @Override public void onStartInputView(EditorInfo e,boolean re){super.onStartInputView(e,re);pkg=e.packageName==null?"":e.packageName;int c=e.inputType&InputType.TYPE_MASK_CLASS,v=e.inputType&InputType.TYPE_MASK_VARIATION;boolean text=c==InputType.TYPE_CLASS_TEXT;
    pass=text&&(v==InputType.TYPE_TEXT_VARIATION_PASSWORD||v==InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD||v==InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD)||c==InputType.TYPE_CLASS_NUMBER&&v==InputType.TYPE_NUMBER_VARIATION_PASSWORD;quiet=pass||!text;
    plain=text&&(v==InputType.TYPE_TEXT_VARIATION_URI||v==InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS||v==InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS||v==InputType.TYPE_TEXT_VARIATION_FILTER);asked=pass||(e.imeOptions&EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING)!=0;secret=asked||Conf.incognito(sp);kv.priv=Conf.incognito(sp);begun=false;gone=null;picked=false;
    emojis.load();kv.emos=emojis.top();kv.phone=c==InputType.TYPE_CLASS_PHONE;kv.page=c==InputType.TYPE_CLASS_NUMBER||c==InputType.TYPE_CLASS_PHONE||c==InputType.TYPE_CLASS_DATETIME?KeyView.PAD:KeyView.LETTERS;kv.cancel();kv.shift=0;int a=(e.imeOptions&EditorInfo.IME_FLAG_NO_ENTER_ACTION)!=0?0:e.imeOptions&EditorInfo.IME_MASK_ACTION;
    enter=a==EditorInfo.IME_ACTION_SEARCH?Icon.FIND:a==EditorInfo.IME_ACTION_SEND?Icon.SEND:a==EditorInfo.IME_ACTION_DONE||a==EditorInfo.IME_ACTION_GO?Icon.TICK:a==EditorInfo.IME_ACTION_NEXT?Icon.NEXT:Icon.ENTER;
    kv.deva=cf.on(Sw.DEVA)&&sp.getBoolean("devaOn",false)&&!quiet&&!plain;buttons();gl=null;noCut=null;query=null;last=null;said=null;off=false;forget();cf.app(sp,who());boolean own=pkg.equals(getPackageName());if(!own&&!Conf.incognito(sp))AppTheme.used(sp,pkg);unproof();show(KEYS);theme();caps();suggest();shots.set(cf.on(Sw.CLIP)&&cf.on(Sw.SHOTS));
    turn++;tries=0;twice=false;h.removeCallbacks(ask);if(!re)seen=null;rest();if(!own&&!floats&&cf.on(Sw.READ)&&Reader.possible()&&!Dev.skip(this,sp,pkg)&&!(pkg.equals(seen)&&Dev.on(this,sp)))h.postDelayed(ask,420);}
  @Override public void onFinishInputView(boolean f){super.onFinishInputView(f);if(fx!=null)fx.clear();hush();drop();unproof();turn++;h.removeCallbacks(ask);rest(true);query=null;gone=null;learn.save();if(kv!=null)kv.cancel();}
  @Override public void onUpdateSelection(int a,int b,int c,int e,int f,int g){super.onUpdateSelection(a,b,c,e,f,g);picked=c!=e;if(kv!=null&&isInputViewShown()&&query==null){caps();joins();suggest();kv.relive();}}

  /* ---- colours ---- */
  /** turn changes whenever the keyboard opens or closes, so a late answer for another screen is dropped. */
  private int turn,tries,top;private boolean twice;/** Colour reading is not running. */private boolean off;
  private int top(){int[] p=new int[2];root.getLocationOnScreen(p);return p[1];}
  final Runnable ask=this::read;
  private void read(){if(root==null||!isInputViewShown())return;Reader r=Reader.me;if(r==null&&Dev.on(this,sp)){h.removeCallbacks(late);h.postDelayed(late,2500);Reader.wake(this,()->{h.removeCallbacks(late);if(isInputViewShown())read();else rest(true);});return;}if(r==null){off=true;note(Reader.OFF);suggest();return;}
    if(sp.getBoolean("hushed",false))sp.edit().remove("hushed").apply();final int mine=turn;top=top();busy++;
    r.sample(top,new Reader.Got(){
      @Override public void taken(){busy--;rest();}
      @Override public void colours(int[] c){got(c);}
      @Override public void failed(int code){fell(code);}
      private void got(int[] c){if(mine!=turn||!isInputViewShown())return;if(Math.abs(top()-top)>dp(3)&&again())return;note(1);blocks(false);AppTheme before=AppTheme.saw(RangIME.this,sp,pkg),t=AppTheme.keep(RangIME.this,sp,pkg,c);if(!sp.contains(AppTheme.key(RangIME.this,"set",pkg)))paint(t,true);
        seen=pkg;
        // Some apps move their text box up a moment late, so look once more for the send button. If Rang has to switch reading on for that, only when there may be one.
        if(c[2]==0&&!twice&&(before==null||before.send!=0||!Dev.on(RangIME.this,sp))){twice=true;h.postDelayed(ask,1100);}}
      private void fell(int code){if(mine!=turn||!isInputViewShown()||code!=Reader.SECURE&&again())return;note(code==1?0:code);if(code==Reader.SECURE)blocks(true);AppTheme t=AppTheme.of(RangIME.this,sp,pkg);paint(t,true);
      }
      /** An app that has never let a picture through won't start now. Dev.skip then stops switching reading on for it. */
      private void blocks(boolean b){if(Conf.incognito(sp))return;if(b?AppTheme.saw(RangIME.this,sp,pkg)==null&&!Dev.blocks(sp,pkg):Dev.blocks(sp,pkg)){if(b)sp.edit().putBoolean("blocks:"+pkg,true).apply();else sp.edit().remove("blocks:"+pkg).apply();}}});}
  /** Pictures being taken now. */private int busy;
  /** The app read since the keyboard opened. Some apps restart the keyboard at every letter, which is no reason to read again. */private String seen;
  /** The service didn't start in time. */private final Runnable late=()->{note(Reader.FAILED);rest(true);};
  private void rest(){rest(false);}
  /** Switches colour reading off again once nothing needs it, if Rang switches it by itself. now: even if a picture is still being taken. */
  private void rest(boolean now){if(Dev.on(this,sp)&&(now||busy==0)){h.removeCallbacks(late);Reader.sleep(this);}}
  private boolean again(){if(++tries>=3)return false;h.removeCallbacks(ask);h.postDelayed(ask,500L*tries+300);return true;}
  /** For the settings screen: 1 the last reading worked, anything else is why it did not. */
  private void note(int code){if(sp.getInt("lastRead",1)!=code)sp.edit().putInt("lastRead",code).apply();}
  /** The app whose looks the keyboard wears: the one you type in, or on an app's page in Rang, that app. */
  private String who(){return pkg.equals(getPackageName())?sp.getString("demoApp",""):pkg;}
  private void theme(){theme(false);}
  private void theme(boolean ease){String a=who();if(a.isEmpty()&&pkg.equals(getPackageName())){AppTheme t=new AppTheme();t.bg=sp.getInt("demoBg",0xffe9e2d6);t.ac=sp.getInt("demoAc",0xff12805c);paint(t,ease);}else paint(AppTheme.of(this,sp,a),ease);}
  private void paint(AppTheme t,boolean ease){paint(t.bg,t.ac,cf.on(Sw.SEND)?t.send:0,ease);}
  private void paint(int bg,int ac,int send,boolean ease){if(anim!=null)anim.cancel();final int b0=pal.bg,a0=pal.ac,s0=pal.send;float dim=Conf.dim(sp,Calendar.getInstance().get(Calendar.HOUR_OF_DAY));if(dim>0){bg=Palette.mix(bg,0xff000000,dim);ac=Palette.mix(ac,0xff000000,dim*.7f);if(send!=0)send=Palette.mix(send,0xff000000,dim*.7f);}Palette to=new Palette(bg,ac,send,cf.style);if(!ease||root==null){pal=to;if(kv!=null)kv.pour=null;tint();return;}if(to.bg!=b0||to.ac!=a0||to.send!=s0)kv.pour(pal,to);
    anim=ValueAnimator.ofFloat(0,1);anim.setDuration(240);anim.addUpdateListener(v->{float t=(float)v.getAnimatedValue();pal=t>=1?to:new Palette(Palette.mix(b0,to.bg,t),Palette.mix(a0,to.ac,t),Palette.mix(s0,to.send,t),cf.style);tint();});anim.start();}
  private void tint(){if(root==null)return;if(floats)root.setBackground(round(pal.bg,dp(22)));else root.setBackgroundColor(pal.bg);if(grip!=null)grip.invalidate();kv.pal=pal;kv.invalidate();sv.invalidate();panel.setBackgroundColor(pal.bg);emo.setBackgroundColor(pal.bg);tabs();
    button(bClip,open==CLIPS||query!=null&&!seek);button(bMask,Conf.incognito(sp));button(bSize,open==SIZE);badge();button(bMic,false);button(bDrop,false);button(bStop,true);wave.colours(pal.ink,Palette.mix(pal.bg,pal.ink,.45f));suggest();
    Window w=getWindow().getWindow();if(w!=null){w.setNavigationBarColor(floats?0:pal.bg);View v=w.getDecorView();int f=v.getSystemUiVisibility();v.setSystemUiVisibility(Palette.lum(pal.bg)>.35?f|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR:f&~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);}}
  private void button(Icon i,boolean on){int t=on?pal.ac:pal.card();i.set(on?pal.on:pal.over(t),t,on);}
  @Override public void onSharedPreferenceChanged(SharedPreferences s,String k){if(k==null)return;if(k.equals("clips")||k.equals("apps")||k.equals("shotAt")||k.equals("lastRead")||k.equals("devaOn")||k.startsWith("float")&&!k.equals("float")||k.equals("hushed")||k.equals("ignored")||k.startsWith("saw")||k.startsWith("blocks:"))return;
    if(k.startsWith("setN:")||k.startsWith("setD:")){if(k.substring(5).equals(who()))theme(true);return;}if(k.startsWith("demo")){if(!pkg.equals(getPackageName()))return;int was=cf.shape;cf.app(s,who());if(kv!=null&&cf.shape!=was){kv.requestLayout();kv.build();}theme(true);return;}
    if(k.equals("incogOn")){incognito();return;}if(k.equals("keyFont")||k.equals("font")){if(kv!=null)kv.font();return;}
    if(k.equals("float")&&floats&&stage!=null&&!Sw.FLOAT.on(s)){floats=false;settle();}about="";cf=conf();cf.app(s,who());words();if(kv!=null){if(!cf.on(Sw.DEVA))kv.deva=false;kv.cf=cf;buttons();kv.requestLayout();kv.build();sv.invalidate();theme();incognito();}shots.set(cf.on(Sw.CLIP)&&cf.on(Sw.SHOTS));}

  /* ---- panels ---- */
  private void show(int n){boolean same=open==n,hit=hitRow.getVisibility()==View.VISIBLE;if(n!=KEYS)hush();if(n!=PROOF)drop();open=n;boolean over=n==CLIPS||n==EMOJI||n==PROOF;panel.setVisibility(n==CLIPS||n==PROOF?View.VISIBLE:View.GONE);emo.setVisibility(n==EMOJI?View.VISIBLE:View.GONE);emo.removeAllViews();if(n!=EMOJI)tones=null;tabs=null;kv.enter=seeking()&&n==KEYS?Icon.TICK:enter;sv.setVisibility(n==SIZE?View.VISIBLE:View.GONE);hitRow.setVisibility(query!=null&&n==KEYS?View.VISIBLE:View.GONE);
    kv.cancel();kv.bar=over;kv.build();if(n==CLIPS||n==PROOF)fill(same);else{panel.removeAllViews();lay=null;}if(n==EMOJI)emojiPanel(same);tint();if(same||!Anim.on(this))return;if(n==SIZE){sv.setAlpha(0);sv.animate().alpha(1).setDuration(180).start();}if(!hit&&hitRow.getVisibility()==View.VISIBLE)Anim.rise(hitRow,0);}
  /** What happened to the clips or suggestions that are about to go from the panel: deleted, put right, or not wanted. */private static final int DUST=1,DONE=2,AWAY=3;private int how;/** Until when the rest stays where it is. */private long hold;
  /** Fills the open panel. same: it was open already, so it stays where it was scrolled to. What is still there slides to its new place, what is new comes up, and what has gone goes the way that how says. */
  /** Where everything in the panel was at the last change. */private Anim.Was lay;
  private void fill(boolean same){int y=same?panel.getScrollY():0,why=how;how=0;Anim.Was was=Anim.on(this)?new Anim.Was(same&&panel.getChildCount()>0?(ViewGroup)panel.getChildAt(0):new LinearLayout(this),same?lay:null):null;lay=was;panel.removeAllViews();LinearLayout l=open==CLIPS?clipPanel():proofPanel();panel.addView(l);
    if(y>0){Anim.next(panel,()->panel.scrollTo(0,y));panel.post(()->panel.scrollTo(0,y));}else panel.scrollTo(0,0);if(was==null)return;long now=SystemClock.uptimeMillis();if(!same)hold=0;
    if(why!=0&&was.gone(l,(v,at,n)->{if(!(v.getTag() instanceof Clips.Clip)&&!(v.getTag()+"").startsWith("fix:"))return false;Fx.Shot s=n>7?null:fx.shot(v,at,panel);if(s==null)return false;if(why==DUST)fx.dust(s,n*70,pal.ink,pal.ac,Palette.mix(pal.card(),pal.ink,.45f));else if(why==DONE)fx.done(s,n*60,pal.ac,pal.on);else fx.leave(s,n*50);return true;}))hold=now+(why==DUST?260:why==DONE?500:90);
    was.now(l,(int)Math.max(0,hold-now));}
  private TextView tv(String s,float size,int col){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(col);t.setTypeface(Typeface.create("sans-serif-medium",0));return t;}
  static GradientDrawable round(int col,float r){GradientDrawable g=new GradientDrawable();g.setColor(col);g.setCornerRadius(r);return g;}
  private LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);l.setPadding(dp(12),dp(4),dp(12),dp(12));return l;}
  private Icon small(int res,String label,int col,int tone,boolean on,Runnable r){Icon i=new Icon(this,res,label);i.set(col,tone,on);i.setOnClickListener(v->r.run());return i;}
  private LinearLayout clipPanel(){LinearLayout l=col();List<Clips.Clip> all=clips.list();LinearLayout hd=new LinearLayout(this);hd.setGravity(Gravity.CENTER_VERTICAL);hd.addView(tv("Clipboard",15,pal.ink),new LinearLayout.LayoutParams(0,-2,1));
    if(!all.isEmpty()){TextView x=tv("Clear unpinned",14,pal.ink);x.setPadding(dp(10),dp(10),dp(8),dp(10));x.setOnClickListener(v->{clips.all.removeIf(c->!c.pin);clips.save();fresh=null;how=DUST;show(CLIPS);});hd.addView(x);hd.addView(small(R.drawable.search,"Search the clipboard",pal.on,pal.ac,false,()->seek(false)),dp(44),dp(42));}else hd.setMinimumHeight(dp(42));hd.setTag("head");l.addView(hd);
    if(all.isEmpty()){TextView t=tv(cf.on(Sw.PICS)?"Copy some text or a picture and it lands here."+stay():"Copy something and it lands here."+stay(),15,pal.soft);t.setTag("none");l.addView(t);}
    for(Clips.Clip c:all){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(7);l.addView(clip(c),lp);}return l;}
  private String stay(){int i=Math.max(0,Math.min(4,sp.getInt("clipKeep",Conf.KEEP_DEF)));return Conf.KEEP_MIN[i]==0?" Clips stay until you delete them.":" Unpinned clips go after "+Conf.KEEP[i]+".";}
  private View clip(Clips.Clip c){int card=pal.card();LinearLayout box=new LinearLayout(this),r=new LinearLayout(this);box.setTag(c);box.setOrientation(LinearLayout.VERTICAL);box.setBackground(round(card,dp(16)));r.setGravity(Gravity.CENTER_VERTICAL);r.setPadding(dp(10),0,dp(2),0);box.addView(r);
    if(c.pic()){View p=picture(c,54);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(54),dp(54));lp.setMargins(0,dp(8),dp(4),dp(8));r.addView(p,lp);p.setOnClickListener(v->{paste(c);});}
    TextView t=tv(c.t.length()>240?c.t.substring(0,240):c.t,15,pal.over(card));t.setMaxLines(2);t.setEllipsize(TextUtils.TruncateAt.END);t.setPadding(dp(8),dp(11),dp(6),dp(11));t.setOnClickListener(v->paste(c));r.addView(t,new LinearLayout.LayoutParams(0,-2,1));
    int soft=Palette.mix(pal.over(card),card,.2f);r.addView(small(R.drawable.pin,c.pin?"Unpin":"Pin",c.pin?pal.on:soft,c.pin?pal.ac:0,c.pin,()->{c.pin=!c.pin;c.at=System.currentTimeMillis();clips.save();show(CLIPS);}),dp(42),dp(44));
    r.addView(small(R.drawable.delete,"Delete",soft,0,false,()->{clips.all.remove(c);if(fresh==c)fresh=null;clips.save();how=DUST;show(CLIPS);}),dp(42),dp(44));
    if(!c.pic()&&cf.on(Sw.PICKS)){List<Clips.Pick> ps=Clips.picks(c.t);if(!ps.isEmpty()){LinearLayout row=new LinearLayout(this);row.setPadding(dp(10),0,dp(10),dp(10));for(Clips.Pick p:ps)row.addView(chip(p),chipGap());HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);hs.addView(row);box.addView(hs);}}return box;}
  private LinearLayout.LayoutParams chipGap(){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,-2);p.rightMargin=dp(7);return p;}
  /** One piece of a longer clip, pasted on its own. */
  private TextView chip(Clips.Pick p){SpannableString s=new SpannableString(p.kind+"  "+p.text);s.setSpan(new android.text.style.StyleSpan(Typeface.BOLD),p.kind.length(),s.length(),0);TextView b=tv("",14,pal.on);b.setText(s);b.setSingleLine();b.setMaxWidth(dp(250));b.setEllipsize(TextUtils.TruncateAt.END);b.setBackground(round(pal.ac,dp(12)));b.setPadding(dp(11),dp(7),dp(11),dp(7));b.setOnClickListener(v->{fresh=null;put(p.text);leave();});return b;}
  private View picture(Clips.Clip c,int size){ImageView i=new ImageView(this);i.setImageBitmap(clips.small(c));i.setScaleType(ImageView.ScaleType.CENTER_CROP);i.setBackground(round(pal.fn,dp(10)));i.setClipToOutline(true);i.setContentDescription("Paste "+c.t);return i;}
  private void leave(){query=null;show(KEYS);suggest();}

  /* ---- emojis ---- */
  private int group=-1;/** The skin tones of the emoji being held, for the strip, or in a search for the row above the keys. */private List<String> tones;
  private void emoji(String s){if((query==null||seek)&&!secret)emojis.used(s);forget();if(!seeking()){put(s);return;}gone=null;InputConnection ic=getCurrentInputConnection();if(ic!=null)ic.commitText(s,1);}
  /** The groups, on a coloured bar so that they don't look like emojis to put in. */private Tabs tabs;/** The group that was open before, or -1. */private int before=-1;
  private void tabs(){if(tabs==null)return;tabs.setBackground(new InsetDrawable(round(pal.card(),dp(18)),dp(6),dp(2),dp(6),dp(4)));tabs.setPadding(dp(9),dp(2),dp(9),dp(4));for(int i=0;i<tabs.getChildCount();i++){TextView t=(TextView)tabs.getChildAt(i);t.setTextColor(pal.ink);t.setPadding(0,0,0,0);}tabs.colour(pal.ac);}
  /** same: the emojis were open already, so the next group comes in from its side. */
  private void emojiPanel(boolean same){if(group<0)group=emojis.recent().isEmpty()?1:0;int from=same?before:-1,side=from<0?0:Integer.signum(group-from);before=group;tabs=new Tabs(this,group,from);for(int i=0;i<Emojis.TABS.length;i++){final int n=i;TextView t=tv(Emojis.TABS[i],18,pal.ink);t.setGravity(Gravity.CENTER);t.setContentDescription(Emojis.NAMES[i]);t.setSelected(i==group);t.setOnClickListener(v->{group=n;tones=null;show(EMOJI);});tabs.addView(t,new LinearLayout.LayoutParams(0,-1,1));}emo.addView(tabs,new LinearLayout.LayoutParams(-1,dp(46)));
    List<List<String>> all=emojis.groups;final List<String> l=group==0?emojis.recent():all==null||group>all.size()?new ArrayList<>():all.get(group-1);if(l.isEmpty()){TextView t=tv(group==0?"Emojis you use show up here.":"Getting the emojis ready…",15,pal.soft);t.setPadding(dp(16),dp(14),dp(16),0);emo.addView(t);if(!same&&Anim.on(this))Anim.rise(t,1);return;}
    grid=new GridView(this);grid.setNumColumns(8);grid.setSelector(new ColorDrawable(0));grid.setPadding(dp(8),0,dp(8),dp(8));grid.setClipToPadding(false);grid.setVerticalScrollBarEnabled(false);
    grid.setAdapter(new BaseAdapter(){public int getCount(){return l.size();}public Object getItem(int i){return l.get(i);}public long getItemId(int i){return i;}public View getView(int i,View v,ViewGroup g){TextView t=v!=null?(TextView)v:tv("",25,pal.ink);t.setText(l.get(i));t.setGravity(Gravity.CENTER);t.setMaxLines(1);t.setLayoutParams(new AbsListView.LayoutParams(-1,dp(46)));return t;}});
    grid.setOnItemClickListener((g,v,i,id)->{tones=null;emoji(l.get(i));up(v,l.get(i),25);suggest();});grid.setOnItemLongClickListener((g,v,i,id)->{List<String> t=emojis.tones(l.get(i));if(t.isEmpty())return false;t.add(0,l.get(i));tones=t;suggest();return true;});emo.addView(grid,new LinearLayout.LayoutParams(-1,0,1));if(!Anim.on(this)||same&&side==0)return;if(side==0){Anim.rise(tabs,0);Anim.rise(grid,1);}else{grid.setAlpha(0);grid.setTranslationX(side*dp(44));grid.animate().alpha(1).translationX(0).setDuration(320).setInterpolator(Anim.MOVE).start();}}
  /** The emoji s was tapped on v: v hops, and the emoji floats up from it. size: of its text, in sp. */
  private void up(View v,String s,float size){if(!Anim.on(this))return;Anim.hop(v);int[] p=Anim.place(v);float[] q=fx.spot(new int[]{p[0]+v.getWidth()/2,p[1]+v.getHeight()/2});fx.up(s,q[0],q[1],android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,size,getResources().getDisplayMetrics()));}

  /* ---- emoji search ---- */
  /** What is searched for is an emoji, not a clip. */private boolean seek;
  private boolean seeking(){return query!=null&&seek;}
  private void seek(boolean emoji){query="";seek=emoji;kv.page=KeyView.LETTERS;kv.shift=0;show(KEYS);}
  /** The way into the emoji search, over the emojis. Where there is room, emojis that go with the last word stand next to it. */
  private void finder(String b){sug.addView(field(hint(0),pal.over(pal.card()),()->seek(true)),new LinearLayout.LayoutParams(0,-1,1));String t=b.trim();int most=Math.min(2,(sug.getWidth()-dp(170))/dp(42));if(most>0)faces(b,tail(t),most);}
  /** Shorter on a narrow strip. */
  private String hint(int less){int w=sug.getWidth();return w>0&&w<dp(160+less)?"Search":"Search emojis";}
  private TextView field(String s,int col,Runnable r){int c=pal.card();TextView t=tv(s,15,col);android.graphics.drawable.Drawable i=getDrawable(R.drawable.search).mutate();i.setTint(pal.over(c));i.setBounds(0,0,dp(18),dp(18));t.setCompoundDrawables(i,null,null,null);t.setCompoundDrawablePadding(dp(7));t.setContentDescription(s.startsWith("Search")?"Search emojis":s);t.setSingleLine();t.setGravity(Gravity.CENTER_VERTICAL);t.setBackground(new InsetDrawable(round(c,dp(16)),dp(4),dp(5),dp(4),dp(5)));t.setPadding(dp(16),0,dp(14),0);if(r!=null)t.setOnClickListener(v->r.run());return t;}
  /** What has been typed on the strip, and the emojis for it above the keys. */
  private void found(){sug.addView(small(R.drawable.back,"Back to the emojis",pal.ink,0,false,()->{query=null;show(EMOJI);}),dp(42),dp(42));int c=pal.card(),on=pal.over(c);TextView f=field(query.isEmpty()?hint(42):query+"|",query.isEmpty()?Palette.mix(on,c,.25f):on,null);f.setEllipsize(TextUtils.TruncateAt.START);sug.addView(f,new LinearLayout.LayoutParams(0,-1,1));
    hits.removeAllViews();hitRow.scrollTo(0,0);List<String> l=tones!=null?tones:emojis.find(query,40);if(l==null||l.isEmpty()){TextView n=tv(l==null?"Getting the emojis ready…":"Nothing found",15,pal.soft);n.setPadding(dp(8),dp(16),0,0);hits.addView(n);return;}
    for(String e:l){TextView t=tv(e,28,pal.ink);t.setGravity(Gravity.CENTER);t.setMaxLines(1);t.setContentDescription("Add "+e);t.setTag(Strip.POP);t.setOnClickListener(v->{boolean back=tones!=null;tones=null;emoji(e);up(v,e,28);if(back)search();});t.setOnLongClickListener(v->{List<String> o=emojis.tones(e);if(tones!=null||o.isEmpty())return false;o.add(0,e);tones=o;search();return true;});hits.addView(t,new LinearLayout.LayoutParams(dp(50),-1));}}

  /* ---- writing checks ---- */
  private Icon bProof;/** What the last check found, and the text it was about. */private List<Proof.Issue> issues=new ArrayList<>();private String about="";/** Changes with every check, so a late answer is dropped. */private int asks;
  private final Runnable proof=this::proof;
  /** Checks once the typing pauses. */
  private void soon(){h.removeCallbacks(proof);stale();if(cf.on(Sw.PROOF)&&guesses()&&!kv.deva&&open!=EMOJI)h.postDelayed(proof,open==PROOF?60:700);else if(!issues.isEmpty())unproof();else if(bProof!=null)badge();}
  /** The text at the last pause, to see what you change in it. */private String was;
  private void unproof(){was=null;asks++;h.removeCallbacks(proof);issues=new ArrayList<>();about="";looking=false;if(bProof!=null)tell();}
  /** All the text in the box, or null when the app doesn't say. */
  private ExtractedText whole(){InputConnection ic=getCurrentInputConnection();if(ic==null)return null;ExtractedTextRequest r=new ExtractedTextRequest();r.hintMaxChars=Proofs.MOST;r.hintMaxLines=200;ExtractedText t=ic.getExtractedText(r,0);return t==null||t.text==null||t.text.length()>Proofs.MOST?null:t;}
  private void proof(){ExtractedText t=whole();blind=t==null;if(t==null||quiet||voice!=null){unproof();return;}String s=t.text.toString();if(s.equals(about)){looking=false;tell();return;}if(s.trim().isEmpty()||open!=PROOF&&s.trim().indexOf(' ')<0){unproof();return;}int n=++asks,end=t.selectionStart;boolean done=end<=0||end>s.length()||!Character.isLetterOrDigit(s.charAt(end-1));
    // A word that you changed yourself
    if(done){if(was!=null&&!secret&&cf.on(Sw.SLIPS)){String[] c=Slips.change(lang,was,s);if(c!=null)sp.edit().putString("changed",Slips.add(sp.getString("changed",""),c)).apply();}if(was==null||s.trim().isEmpty()||!was.startsWith(s))was=s;}
    Proofs.get(this).check(s,l->{if(n!=asks||!cf.on(Sw.PROOF))return;
      // The word being typed isn't finished
      l.removeIf(i->i.end==end&&end>0&&Character.isLetterOrDigit(s.charAt(end-1))&&open!=PROOF);about=end>0&&end<=s.length()&&Character.isLetterOrDigit(s.charAt(end-1))?"":s;checked=s;issues=l;looking=false;tell();if(open==KEYS&&cf.on(Sw.LIVE)&&!l.isEmpty()){String b=before(160);if(b.endsWith(" ")&&near(b)!=null)suggest();}});}
  /** The text that issues are about. */private String checked="";
  private void tell(){badge();if(open==PROOF)fill(true);}
  /** The button is there in every ordinary text box. Its small number counts the suggestions. */
  private void badge(){int n=issues.size();boolean on=voice==null&&(cf.on(Sw.PROOF)||cf.on(Sw.REWRITE)&&Writer.ready(this))&&!kv.deva&&guesses();bProof.setVisibility(on?View.VISIBLE:View.GONE);if(!on)return;boolean up=open==PROOF;button(bProof,up);bProof.count(n,up?pal.on:pal.ac,up?pal.ac:pal.on);bProof.setContentDescription(n==0?"Check my writing":n==1?"1 writing suggestion":n+" writing suggestions");}
  /** Checks right now, when you ask for it. */
  private void check(){query=null;boolean on=cf.on(Sw.PROOF);looking=on&&issues.isEmpty();clean=0;about="";show(PROOF);h.removeCallbacks(proof);if(on)proof();}
  /** The panel waits for an answer. */private boolean looking;/** The app doesn't let Rang see the text. */private boolean blind;
  private LinearLayout proofPanel(){LinearLayout l=col(),hd=new LinearLayout(this);hd.setTag("head");if(cf.on(Sw.REWRITE))tones(l);if(!cf.on(Sw.PROOF))return l;hd.setGravity(Gravity.CENTER_VERTICAL);hd.setMinimumHeight(dp(42));int n=issues.size();if(looking)mark(hd,new Busy.Load(this,pal.ac));else if(n==0&&!blind&&clean>0)mark(hd,new Tick(this,pal.ink).since(clean));hd.addView(tv(looking?"Checking…":n==0?blind?"Can't check here":"Nothing to fix":n==1?"1 suggestion":n+" suggestions",15,pal.ink),new LinearLayout.LayoutParams(0,-2,1));int sure=0;for(Proof.Issue i:issues)if(!i.fixes.isEmpty()&&!i.asks())sure++;
    if(sure>1){TextView x=tv("Fix all",14,pal.ink);x.setPadding(dp(10),dp(10),dp(8),dp(10));x.setOnClickListener(v->fixAll());hd.addView(x);}l.addView(hd);if(n==0&&!looking&&tone==null){TextView y=tv(blind?"This app doesn't let the keyboard read the text, or the text is too long.":"Rang checks your English on this phone. Nothing is sent anywhere"+(cf.on(Sw.REWRITE)?", unless you tap a button above.":"."),15,pal.soft);y.setTag("none");l.addView(y);TextView x=tv("Check again",15,pal.on);x.setBackground(round(pal.ac,dp(14)));x.setPadding(dp(16),dp(9),dp(16),dp(9));x.setOnClickListener(v->check());LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);lp.topMargin=dp(12);x.setTag("again");l.addView(x,lp);}
    Map<String,Integer> seen=new HashMap<>();for(Proof.Issue i:issues){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(7);View v=issue(i);v.setTag("fix:"+i.key+seen.merge(i.key,1,Integer::sum));l.addView(v,lp);}
    if(!secret&&!looking&&!blind&&!checked.trim().isEmpty()){boolean told=checked.equals(reported);TextView x=tv(told?"Saved in Settings, Writing checks":"Rang missed something",14,told?pal.soft:pal.ink);x.setPadding(0,dp(10),dp(12),dp(12));x.setTag("missed");if(!told)x.setOnClickListener(v->missed());l.addView(x,new LinearLayout.LayoutParams(-2,-2));}return l;}
  /** When the last suggestion was put right, or 0. */private long clean;
  private void mark(LinearLayout hd,View v){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(24),dp(24));p.rightMargin=dp(9);hd.addView(v,p);}
  /** The text that you last marked. */private String reported;
  /** Keeps the sentence at the cursor, for you to send to whoever makes the rules. */
  private void missed(){ExtractedText t=whole();String s=checked;int at=t==null?s.length():t.selectionStart;String one=null;for(int[] q:Proof.sentences(s))if(one==null||q[0]<=at)one=s.substring(q[0],q[1]);if(one==null)return;if(one.length()>300)one=one.substring(0,300);List<String> l=Proofs.missed(sp);l.remove(one);l.add(0,one);Proofs.missed(sp,l);reported=checked;show(PROOF);}
  /** From the top: the sentence as it would be, what changes, why, and a way to leave it. */
  private View issue(Proof.Issue i){int card=pal.card(),ink=pal.over(card),soft=Palette.mix(ink,card,.2f);LinearLayout b=new LinearLayout(this);b.setOrientation(LinearLayout.VERTICAL);b.setBackground(round(card,dp(16)));b.setPadding(dp(16),dp(12),dp(8),dp(6));
    // The words around it, so it is clear which place is meant
    int a=Math.max(0,i.start-24),e1=Math.min(checked.length(),i.end+24);while(a>0&&a<i.start&&!Character.isWhitespace(checked.charAt(a-1)))a++;while(e1<checked.length()&&e1>i.end&&!Character.isWhitespace(checked.charAt(e1)))e1--;String now=i.fixes.isEmpty()?i.old:i.fixes.get(0),pre=(a>0?"…":"")+checked.substring(a,i.start);SpannableString s=new SpannableString((pre+now+checked.substring(i.end,e1)+(e1<checked.length()?"…":"")).replace('\n',' '));int p=pre.length();s.setSpan(new android.text.style.StyleSpan(Typeface.BOLD),p,p+now.length(),0);
    if(i.asks()){TextView q=tv(Proof.ASK,13,soft);q.setPadding(0,0,0,dp(3));b.addView(q);}TextView t=tv("",16,ink);t.setTypeface(Typeface.DEFAULT);t.setText(s);t.setMaxLines(3);t.setEllipsize(TextUtils.TruncateAt.END);t.setPadding(0,0,dp(8),0);b.addView(t);
    if(!i.fixes.isEmpty()){LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);SpannableString o=new SpannableString(i.old.replace('\n',' '));if(!i.asks())o.setSpan(new android.text.style.StrikethroughSpan(),0,o.length(),0);TextView was=tv("",15,soft);was.setText(o);was.setSingleLine();was.setMaxWidth(dp(150));was.setEllipsize(TextUtils.TruncateAt.END);was.setContentDescription("Instead of "+i.old);row.addView(was);TextView to=tv("→",17,ink);to.setPadding(dp(10),0,dp(10),0);to.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);row.addView(to);
      for(String f:i.fixes){TextView x=tv(f.trim().isEmpty()?"Take it out":f,15,pal.on);x.setSingleLine();x.setMaxWidth(dp(220));x.setEllipsize(TextUtils.TruncateAt.END);x.setBackground(round(pal.ac,dp(12)));x.setPadding(dp(13),dp(7),dp(13),dp(7));x.setContentDescription(f.trim().isEmpty()?"Take out "+i.old.trim():"Change to "+f);x.setOnClickListener(v->{if(fix(i,f))how=DONE;clean(0);show(PROOF);});row.addView(x,chipGap());}
      HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);hs.setBackground(round(Palette.mix(card,pal.bg,.55f),dp(14)));hs.setPadding(dp(12),dp(6),dp(6),dp(6));hs.addView(row);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);lp.setMargins(0,dp(9),dp(8),0);b.addView(hs,lp);}
    LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER_VERTICAL);TextView w=tv(i.why,13.5f,soft);w.setTypeface(Typeface.DEFAULT);r.addView(w,new LinearLayout.LayoutParams(0,-2,1));
    TextView no=tv(i.asks()?"It's right":"Ignore",14,ink);no.setBackground(new InsetDrawable(round(Palette.mix(card,pal.bg,.55f),dp(12)),0,dp(6),0,dp(6)));no.setPadding(dp(14),dp(13),dp(14),dp(13));no.setContentDescription("Ignore "+i.old);no.setOnClickListener(v->{if(!secret){Proofs.ignore(sp,i.key);if(Proofs.tire(sp,i.rule())){issues.removeIf(o->o.rule().equals(i.rule()));say("Rang will stop suggesting this kind");}}issues.remove(i);how=AWAY;show(PROOF);});LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-2,-2);np.setMargins(dp(8),0,dp(8),0);r.addView(no,np);b.addView(r);return b;}
  /** Puts one thing right, if the text is still what was checked. */
  private boolean fix(Proof.Issue i,String f){InputConnection ic=getCurrentInputConnection();ExtractedText t=whole();if(ic==null||t==null)return false;String s=t.text.toString();if(!s.equals(checked)){about="";soon();return false;}int at=t.startOffset,cur=t.selectionEnd,by=f.length()-(i.end-i.start),to=cur>=i.end?cur+by:cur>i.start?i.start+f.length():cur;
    ic.beginBatchEdit();ic.finishComposingText();ic.setSelection(at+i.start,at+i.end);ic.commitText(f,1);ic.setSelection(at+to,at+to);ic.endBatchEdit();was=checked=about=Proof.fixed(s,i,f);List<Proof.Issue> l=new ArrayList<>();for(Proof.Issue o:issues)if(o!=i)l.add(o.start>=i.end?o.by(by):o);issues=l;last=null;gl=null;forget();tally(Learn.FIXES,1);about="";return true;}
  private void fixAll(){int n=0;InputConnection ic=getCurrentInputConnection();if(ic==null)return;ic.beginBatchEdit();for(Proof.Issue i:new ArrayList<>(issues)){if(i.fixes.isEmpty()||i.asks())continue;Proof.Issue now=null;for(Proof.Issue o:issues)if(o.key.equals(i.key)&&!o.fixes.isEmpty()&&!o.asks()){now=o;break;}if(now==null||!fix(now,now.fixes.get(0)))break;how=DONE;n++;}ic.endBatchEdit();clean(n);show(PROOF);}
  /** Nothing is left to put right: once the cards have gone, a tick draws itself at the top. */
  private void clean(int n){clean=how==DONE&&issues.isEmpty()?SystemClock.uptimeMillis()+420+60*Math.min(7,n):0;}

  /* ---- rewrites ---- */
  /** The rewrite you asked for, or null. */private Rewrite.Tone tone;/** The message it is about, the new one, and why there is none. */private String from="",made,oops;/** When the new message came. */private long madeAt,usedAt;
  /** The key is the problem. */private boolean keyless;/** You haven't read yet where the message goes. */private boolean first;/** The new message is in the box. */private boolean used;
  private void drop(){if(tone==null)return;Writer.stop();tone=null;made=oops=null;keyless=first=used=false;}
  /** The box holds something else by now, such as after sending. */
  private void stale(){if(tone==null||keyless)return;ExtractedText t=whole();if(t==null||t.text.toString().equals(used?made:from))return;drop();if(open==PROOF)tell();}
  /** Sends the message to be rewritten. This is the only way to Writer, and only a tap leads here. */
  private void rewrite(Rewrite.Tone t,String not){Writer.stop();tone=t;made=oops=null;used=false;keyless=!Writer.ready(this);first=!keyless&&!Writer.told(this);ExtractedText x=whole();from=x==null?"":x.text.toString();
    if(keyless)oops="Groq, an online service, writes these, and it needs a free key of your own. Rang sends it only the message in this box, and only when you tap one of these buttons.";else if(first)oops="Groq, an online service, writes these. Rang sends it only the message in this box, and only when you tap one of these buttons. Groq is for people of 18 and over.";else if(x==null)oops="This app doesn't let Rang read the text, or the text is too long.";else if(from.trim().isEmpty())oops="Type a message first.";else if(from.length()>Rewrite.MOST)oops="This message is too long to rewrite. The most is "+Rewrite.MOST+" characters.";
    else Writer.ask(this,t,from.trim(),not,(s,why,key)->{if(tone!=t)return;made=s;madeAt=SystemClock.uptimeMillis();oops=why;keyless=key;tell();});tell();panel.scrollTo(0,0);}
  /** Puts other words in the box, if it still holds the ones this is about. */
  private boolean swap(String old,String now){InputConnection ic=getCurrentInputConnection();ExtractedText t=whole();if(ic==null||t==null||!t.text.toString().equals(old))return false;int at=t.startOffset;ic.beginBatchEdit();ic.finishComposingText();ic.setSelection(at,at+old.length());ic.commitText(now,1);ic.endBatchEdit();last=null;gl=null;gone=null;forget();unproof();looking=cf.on(Sw.PROOF);soon();return true;}
  private void tones(LinearLayout l){LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER_VERTICAL);r.setPadding(0,dp(4),0,dp(4));TextView m=tv("Make it",15,pal.ink);m.setPadding(0,0,dp(8),0);r.addView(m);
    for(Rewrite.Tone t:Rewrite.Tone.values()){boolean on=t==tone;int back=on?pal.ac:pal.card();TextView x=tv(t.name,14,on?pal.on:pal.over(back));x.setBackground(round(back,dp(on?10:17)));x.setPadding(dp(11),dp(8),dp(11),dp(8));x.setSelected(on);x.setContentDescription("Make it "+t.name.toLowerCase(Locale.ENGLISH));x.setOnClickListener(v->rewrite(t,null));r.addView(x,chipGap());}
    HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);hs.addView(r);hs.setTag("tones");l.addView(hs,new LinearLayout.LayoutParams(-1,-2));if(tone!=null){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(5);p.bottomMargin=dp(7);View a=answer();a.setTag("answer");l.addView(a,p);}}
  /** The new message, or what came in its way. The buttons are on top, so a long message doesn't push them out of sight. */
  private View answer(){int card=pal.card(),ink=pal.over(card),soft=Palette.mix(ink,card,.2f);LinearLayout b=new LinearLayout(this),hd=new LinearLayout(this);b.setOrientation(LinearLayout.VERTICAL);b.setBackground(round(card,dp(16)));b.setPadding(dp(12),dp(6),dp(6),dp(12));b.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);hd.setGravity(Gravity.CENTER_VERTICAL);
    boolean same=made!=null&&made.equals(from.trim()),may=!from.trim().isEmpty()&&from.length()<=Rewrite.MOST;boolean ours=keyless&&!Writer.has(this)&&Writer.stocked(this);String head=used?"Replaced":oops!=null?first?"Before you start":keyless&&!ours?"One step first":"":made==null?"Writing…":same?"Nothing to change":"";
    if(used)act(hd,"Undo",true,()->{String m=made,o=from;drop();if(!swap(m,o))say("The text has changed since");tell();});
    else if(first)act(hd,"Go on",true,()->{Writer.tell(this);rewrite(tone,null);});
    else if(keyless){act(hd,ours?"Add my key":Writer.has(this)?"Change the key":"Set it up",true,()->go(new Intent(this,MainActivity.class).putExtra("page","rewrite")));if(ours&&may)act(hd,"Try again",false,()->rewrite(tone,null));}
    else{if(made!=null&&!same)act(hd,"Use this",true,()->{used=true;usedAt=SystemClock.uptimeMillis();if(!swap(from,made)){drop();say("The text has changed since");}tell();});if(made!=null&&!same||oops!=null&&may)act(hd,"Try again",made==null,()->rewrite(tone,made));}
    boolean busy=made==null&&oops==null;if(busy)mark(hd,new Busy.Load(this,pal.ac));else if(used)mark(hd,new Tick(this,ink).since(usedAt+80));TextView w=tv(head,14,soft);w.setPadding(dp(4),0,0,0);hd.addView(w,new LinearLayout.LayoutParams(0,-2,1));hd.addView(small(R.drawable.close,"Close",soft,0,false,()->{drop();tell();}),dp(42),dp(42));b.addView(hd);
    if(busy){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(54));p.setMargins(dp(4),dp(6),dp(10),0);b.addView(new Busy.Lines(this,Palette.mix(card,ink,.13f),Palette.mix(card,pal.ac,.6f)),p);}
    String s=oops!=null?oops:used?null:made;if(s!=null){TextView t=new Busy.Sweep(this,oops!=null?0:madeAt);t.setText(s);t.setTextSize(oops!=null?15:16);t.setTextColor(ink);t.setTypeface(Typeface.DEFAULT);t.setPadding(dp(4),dp(6),dp(10),0);b.addView(t);}
    if(made!=null&&!used&&!same){List<String> no=Rewrite.lost(from,made);if(!no.isEmpty()){TextView t=tv("Left out: "+String.join(", ",no),14,ink);t.setPadding(dp(4),dp(8),dp(10),0);b.addView(t);}TextView t=tv("Written online by Groq. Read it before you send it.",13,soft);t.setTypeface(Typeface.DEFAULT);t.setPadding(dp(4),dp(8),dp(10),0);b.addView(t);}return b;}
  private void act(LinearLayout r,String s,boolean main,Runnable go){int back=main?pal.ac:Palette.mix(pal.card(),pal.bg,.55f);TextView x=tv(s,15,main?pal.on:pal.over(pal.card()));x.setBackground(round(back,dp(14)));x.setPadding(dp(16),dp(8),dp(16),dp(8));x.setOnClickListener(v->go.run());r.addView(x,chipGap());}

  /* ---- clipboard ---- */
  /** What is being searched for in the clipboard, or null. */
  private String query;
  private void copied(){try{if(pass||Conf.incognito(sp)||!cf.on(Sw.CLIP))return;ClipData c=cm.getPrimaryClip();if(c==null||c.getItemCount()==0)return;PersistableBundle x=c.getDescription().getExtras();if(x!=null&&x.getBoolean("android.content.extra.IS_SENSITIVE"))return;
      CharSequence t=c.getItemAt(0).getText();if(t!=null&&Rewrite.key(t.toString()))return;if(t!=null&&t.length()>0){clips.add(t.toString());pictured();return;}
      Uri u=c.getItemAt(0).getUri();if(u!=null&&cf.on(Sw.PICS)&&"content".equals(u.getScheme())){String m=null;ClipDescription ds=c.getDescription();for(int i=0;i<ds.getMimeTypeCount();i++)if(ds.getMimeType(i).startsWith("image/"))m=ds.getMimeType(i);clips.add(getContentResolver(),u,m,"Picture",this::pictured);}
    }catch(RuntimeException e){}}
  /** The newest clip is ready to offer. */
  private void pictured(){if(clips.all.isEmpty())return;fresh=clips.all.get(0);freshAt=SystemClock.uptimeMillis();suggest();if(open==CLIPS)show(CLIPS);else if(bClip!=null&&bClip.isShown()&&Anim.on(this))Anim.hop(bClip);}
  private void paste(Clips.Clip c){fresh=null;if(!c.pic()){put(c.t);leave();return;}
    InputConnection ic=getCurrentInputConnection();EditorInfo e=getCurrentInputEditorInfo();if(ic==null||e==null)return;String[] ok=Build.VERSION.SDK_INT>=25&&e.contentMimeTypes!=null?e.contentMimeTypes:new String[0];boolean same=false,png=false;for(String m:ok){same|=ClipDescription.compareMimeTypes(c.m,m);png|=ClipDescription.compareMimeTypes("image/png",m);}
    if(!same&&png){final int mine=turn;clips.png(c,()->{if(mine==turn)paste(c);},()->say("That picture could not be converted"));return;}
    boolean done=same&&ic.commitContent(new InputContentInfo(ClipFiles.uri(c),new ClipDescription(c.t,new String[]{c.m})),InputConnection.INPUT_CONTENT_GRANT_READ_URI_PERMISSION,null);leave();if(!done)say("This text box doesn't take pictures");}
  /** A short message on the strip. */
  private String said;private void say(String s){said=s;suggest();h.postDelayed(()->{if(s.equals(said)){said=null;suggest();}},4000);}
  private void search(){sug.removeAllViews();if(seek){found();return;}sug.addView(small(R.drawable.back,"Back to the clipboard",pal.ink,0,false,()->{query=null;show(CLIPS);}),dp(42),dp(42));TextView t=tv(query.isEmpty()?"Search the clipboard":query+"|",16,query.isEmpty()?pal.soft:pal.ink);t.setSingleLine();t.setEllipsize(TextUtils.TruncateAt.START);sug.addView(t,new LinearLayout.LayoutParams(0,-2,1));
    hits.removeAllViews();List<Clips.Clip> l=clips.find(query);if(l.isEmpty()){TextView n=tv("Nothing found",15,pal.soft);n.setPadding(dp(8),dp(16),0,0);hits.addView(n);}
    int card=pal.card();for(Clips.Clip c:l){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-1);lp.rightMargin=dp(7);if(c.pic()){View p=picture(c,56);p.setOnClickListener(v->paste(c));lp.width=dp(56);hits.addView(p,lp);continue;}
      TextView b=tv(around(c.t,query),14,pal.over(card));b.setMaxLines(2);b.setEllipsize(TextUtils.TruncateAt.END);b.setGravity(Gravity.CENTER_VERTICAL);b.setMaxWidth(dp(210));b.setBackground(round(card,dp(14)));b.setPadding(dp(12),dp(6),dp(12),dp(6));b.setOnClickListener(v->paste(c));hits.addView(b,lp);}}
  /** Starts a long clip near the match, so the match can be seen. */
  private static String around(String t,String q){String s=t.replace('\n',' ');int i=s.toLowerCase(Locale.ROOT).indexOf(q.trim().toLowerCase(Locale.ROOT));int a=Math.max(0,i-12);return(a>0?"…":"")+s.substring(a,Math.min(s.length(),a+90));}

  /* ---- typing ---- */
  /** The touches of the word being typed, and the ones just rubbed out, by their place in the word. */
  private final List<Lang.Tap> taps=new ArrayList<>();private final Map<Integer,Lang.Tap> cut=new HashMap<>();
  /** The last autocorrection {typed, fixed, what followed}, so one backspace can undo it. */
  private String[] last;private final Set<String> kept=new HashSet<>();/** The last space came with a tapped word. */private boolean spaced;
  private void forget(){taps.clear();cut.clear();}
  private void put(String s){gone=null;if(query!=null){tones=null;query+=s;search();return;}InputConnection ic=getCurrentInputConnection();if(ic!=null)ic.commitText(s,1);}
  private String before(int n){InputConnection ic=getCurrentInputConnection();CharSequence c=ic==null?null:ic.getTextBeforeCursor(n,0);return c==null?"":c.toString();}
  private static String tail(String b){int i=b.length();while(i>0&&Follow.wordly(b.charAt(i-1)))i--;return b.substring(i);}
  private String word(){return tail(before(40));}
  /** The touches, if they still match the word on the screen. */
  private List<Lang.Tap> synced(String w){if(taps.size()!=w.length())return null;for(int i=0;i<w.length();i++)if(taps.get(i).c!=Character.toLowerCase(w.charAt(i)))return null;return taps;}
  private void caps(){if(kv.shift==2||query!=null||kv.deva&&kv.page==KeyView.LETTERS)return;EditorInfo e=getCurrentInputEditorInfo();InputConnection ic=getCurrentInputConnection();int s=cf.on(Sw.CAPS)&&e!=null&&ic!=null&&!pass&&(e.inputType&InputType.TYPE_MASK_CLASS)==InputType.TYPE_CLASS_TEXT&&ic.getCursorCapsMode(e.inputType)!=0?1:0;if(s!=kv.shift){kv.shift=s;kv.invalidate();}}
  /** Words are only changed in ordinary text, and never inside a link, a handle or a code. */
  private boolean mayFix(String b,String w){EditorInfo e=getCurrentInputEditorInfo();if(!cf.on(Sw.AUTO)||quiet||plain||e==null||(e.inputType&InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS)!=0||kept.contains(w.toLowerCase(Locale.ENGLISH))||w.equals(gl)||cuts.containsKey(Cuts.key(w)))return false;int i=b.length()-w.length();return i<=0||"@/\\#_.~$&=-".indexOf(b.charAt(i-1))<0&&!Character.isDigit(b.charAt(i-1));}
  private boolean midWord(){InputConnection ic=getCurrentInputConnection();CharSequence c=ic==null?null:ic.getTextAfterCursor(1,0);return c!=null&&c.length()>0&&Follow.wordly(c.charAt(0));}

  /** Android can stop a keyboard without warning, so what was learned is written down soon after. */
  private final Runnable keep=()->learn.save();
  /** The word w at the end of b is finished, so remember what it came after. by is -1 to take that back. */
  private void pair(String b,String w,int by){if(!mayLearn()||!cf.on(Sw.OWN)||!cf.on(Sw.NEXT)||!b.endsWith(w))return;String l=w.toLowerCase(Locale.ENGLISH);Follow.Spot s=Follow.spot(b.substring(0,b.length()-w.length()),b.length()<LOOK);
    if(s==null||s.one.equals(",")||l.length()>24||s.one.length()>24||l.charAt(0)=='\'')return;learn.pair(",".equals(s.two)?null:s.two,s.one,l,by);h.removeCallbacks(keep);h.postDelayed(keep,4000);}
  private static final int LOOK=80;
  /** A word has ended with sep: fix it if needed, and learn from it. */
  private void end(InputConnection ic,String sep){String b=before(LOOK),w=tail(b),c=cut(b);if(c!=null&&!midWord()){grow(ic,c,cuts.get(Cuts.key(c)),sep);return;}noCut=null;if(!w.isEmpty())tally(Learn.WORDS,1);if(w.isEmpty()||quiet||w.length()>=40||midWord()){ic.commitText(sep,1);forget();return;}
    List<Lang.Tap> t=synced(w);String fix=mayFix(b,w)?lang.look(w,t,true,ahead(b,w)).fix:null,now=fix==null?w:fix;String[] k=back(b,w,now);if(k!=null){both(ic,b,w,now,k,sep);if(fix!=null)touches(t,fix);else done(w,t,1);forget();return;}String full=b.substring(0,b.length()-w.length());if(fix==null)pair(b,w,1);else if(fix.indexOf(' ')<0)pair(full+fix,fix,1);
    if(fix!=null){ic.beginBatchEdit();ic.deleteSurroundingText(w.length(),0);ic.commitText(fix+sep,1);ic.endBatchEdit();last=new String[]{w,fix,sep};tally(Learn.FIXES,1);touches(t,fix);}else{ic.commitText(sep,1);done(w,t,1);}forget();}
  /** What comes before the word w at the end of b, or null when the sentence shouldn't count. */
  private Follow.Spot ahead(String b,String w){return cf.on(Sw.SENSE)&&b.endsWith(w)?Follow.spot(b.substring(0,b.length()-w.length()),b.length()<LOOK):null;}
  /** {the word before w, what it should have been now that w has followed it}, or null when it is fine. */
  private String[] back(String b,String w,String now){int i=b.length()-w.length()-1;if(!cf.on(Sw.SENSE)||i<1||w.length()<2||b.charAt(i)!=' '||now.indexOf(' ')>=0||now.equals(now.toUpperCase(Locale.ENGLISH))||!mayFix(b,w))return null;
    String h=b.substring(0,i),one=tail(h);if(one.isEmpty()||one.length()==i&&b.length()>=LOOK||one.length()>1&&one.equals(one.toUpperCase(Locale.ENGLISH))||!mayFix(h,one)||kept.contains((one+" "+w).toLowerCase(Locale.ENGLISH)))return null;
    String r=lang.back(Follow.spot(h.substring(0,i-one.length()),b.length()<LOOK),one.toLowerCase(Locale.ENGLISH),now.toLowerCase(Locale.ENGLISH));return r==null?null:new String[]{one,Lang.cased(one,r)};}
  /** Changes the word before w as well as w. */
  private void both(InputConnection ic,String b,String w,String now,String[] k,String sep){String h=b.substring(0,b.length()-w.length()-1),was=k[0]+" "+w,is=k[1]+" "+now,start=h.substring(0,h.length()-k[0].length());ic.beginBatchEdit();ic.deleteSurroundingText(was.length(),0);ic.commitText(is+sep,1);ic.endBatchEdit();
    last=new String[]{was,is,sep,"both"};tally(Learn.FIXES,1);pair(h,k[0],-1);if(k[1].indexOf(' ')<0){pair(start+k[1],k[1],1);pair(start+is,now,1);}}

  /* ---- shortcuts ---- */
  private Map<String,String> cuts=Collections.emptyMap();/** A shortcut that was just undone, so it stays as typed. */private String noCut;
  /** The shortcut before the cursor as typed, or null. */
  private String cut(String b){if(quiet||cuts.isEmpty())return null;String k=Cuts.find(cuts,b);return k==null||Cuts.key(k).equals(noCut)?null:k;}
  private void grow(InputConnection ic,String typed,String full,String sep){ic.beginBatchEdit();ic.deleteSurroundingText(typed.length(),0);ic.commitText(full+sep,1);ic.endBatchEdit();last=new String[]{typed,full,sep,"cut"};gl=null;forget();}

  /* ---- sums ---- */
  private boolean sum(){if(pass||kv.phone||!cf.on(Sw.SUMS))return false;Sums.Sum s=Sums.find(before(60));if(s==null)return false;
    if(!s.equals&&!quiet){TextView t=tv(s.text+" = "+s.answer,15,pal.ink);t.setSingleLine();t.setEllipsize(TextUtils.TruncateAt.START);t.setGravity(Gravity.CENTER);t.setPadding(dp(8),dp(9),dp(8),dp(9));t.setContentDescription("Write out "+s.text+" = "+s.answer);t.setOnClickListener(v->answer(s,true));sug.addView(t,new LinearLayout.LayoutParams(0,-2,1));}
    TextView a=tv(s.answer,16,pal.on);a.setSingleLine();a.setBackground(round(pal.ac,dp(14)));a.setPadding(dp(14),dp(6),dp(14),dp(6));a.setContentDescription("Put in "+s.answer);a.setTag(Strip.CHIP);a.setOnClickListener(v->answer(s,false));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);lp.leftMargin=lp.rightMargin=dp(6);sug.addView(a,lp);return true;}
  /** Writes the answer after the sum, or in its place. After an equals sign it always goes after. */
  private void answer(Sums.Sum was,boolean whole){InputConnection ic=getCurrentInputConnection();String b=before(60);Sums.Sum s=Sums.find(b);if(ic==null||s==null||!s.answer.equals(was.answer))return;ic.beginBatchEdit();
    if(s.equals)ic.commitText((b.endsWith(" ")?"":b.endsWith(" =")?" ":"")+s.answer,1);else if(whole)ic.commitText((s.text.contains(" ")?b.endsWith(" ")?"= ":" = ":"=")+s.answer,1);else{ic.deleteSurroundingText(b.length()-b.lastIndexOf(s.text),0);ic.commitText(s.answer,1);}ic.endBatchEdit();}

  /* ---- swiping ---- */
  /** The word just swiped, and what else it could have been. */
  private String gl;private List<String> also=Collections.emptyList();
  @Override public void lowered(){caps();if(query==null)suggest();}
  @Override public boolean swipes(){return cf.on(Sw.SWIPE)&&!quiet&&!plain&&query==null;}
  private boolean swiped(){return gl!=null&&before(gl.length()).equals(gl);}
  @Override public void glide(float[] x,float[] y,int n,float tall){InputConnection ic=getCurrentInputConnection();if(ic==null||!swipes())return;hush();gone=null;List<String> found=lang.glide(x,y,n,tall,ahead(before(LOOK),swiped()?"":word()));if(found.isEmpty())return;
    ic.beginBatchEdit();String b=before(40);if(!tail(b).isEmpty()||cut(b)!=null)end(ic," ");else if(!b.isEmpty()&&!Character.isWhitespace(b.charAt(b.length()-1))&&"([{<\"'“‘/@#_-=&₹$".indexOf(b.charAt(b.length()-1))<0)ic.commitText(" ",1);
    caps();also=new ArrayList<>();for(String s:found)also.add(kv.shift==2?s.toUpperCase(Locale.ENGLISH):kv.shift==1||s.startsWith("i'")?Character.toUpperCase(s.charAt(0))+s.substring(1):s);
    gl=also.get(0);ic.commitText(gl,1);ic.endBatchEdit();typed(gl.length()+1);begun=true;last=null;spaced=false;forget();if(mayLearn()&&cf.on(Sw.HEAT)){for(char c:gl.toLowerCase(Locale.ENGLISH).toCharArray())learn.count(c-'a');h.removeCallbacks(keep);h.postDelayed(keep,4000);}
    if(kv.shift==1){kv.shift=0;kv.invalidate();}suggest();}
  /** Another word was meant by the swipe. */
  private void swap(String s){InputConnection ic=getCurrentInputConnection();if(ic==null||!swiped())return;ic.beginBatchEdit();ic.deleteSurroundingText(gl.length(),0);gl=s;ic.commitText(s,1);ic.endBatchEdit();suggest();}

  /* ---- voice and Devanagari ---- */
  private LinearLayout talk;private Icon bDrop,bStop;private Wave wave;private Voice voice;/** Everything this dictation has put in, so Cancel can take it out again. */private String spoken="";/** The words that may still change. */private String unsure="";
  private void speak(){if(!Voice.allowed(this)){startActivity(new Intent(this,MicActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));return;}
    gone=null;if(open!=KEYS)show(KEYS);query=null;kv.enter=enter;kv.invalidate();hitRow.setVisibility(View.GONE);String w=word();if(!w.isEmpty()&&!midWord())done(w,synced(w),1);last=null;gl=null;forget();spoken=unsure="";wave.clear();
    voice=new Voice(this,!kv.deva?"en-IN":sp.getInt("devaVoice",0)==1?"hi-IN":"mr-IN",cf.on(Sw.LOCAL),new Voice.Out(){public void heard(String s,boolean sure){hear(s,sure);}public void level(float v){wave.level(v);if(Anim.on(RangIME.this))bStop.loud(v);}public void over(String why){hush();if(why!=null)say(why);}});talking(true);}
  private void talking(boolean on){for(int i=0;i<strip.getChildCount();i++)strip.getChildAt(i).setVisibility(View.VISIBLE);sug.setVisibility(on?View.GONE:View.VISIBLE);talk.setVisibility(on?View.VISIBLE:View.GONE);if(on){bClip.setVisibility(View.GONE);bMask.setVisibility(View.GONE);bMic.setVisibility(View.GONE);bSize.setVisibility(View.GONE);if(Anim.on(this)){Anim.pop(bDrop,0);Anim.pop(bStop,60);wave.setScaleX(.3f);wave.animate().scaleX(1).setDuration(380).setInterpolator(Anim.MOVE).start();}}else{buttons();suggest();}}
  private void hear(String s,boolean sure){InputConnection ic=getCurrentInputConnection();if(ic==null)return;ic.beginBatchEdit();
    if(unsure.isEmpty()){String b=before(1);if(!b.isEmpty()&&!Character.isWhitespace(b.charAt(0))&&"([{\"'“‘/@#_-".indexOf(b.charAt(0))<0&&Character.isLetterOrDigit(s.charAt(0))){ic.commitText(" ",1);spoken+=" ";}caps();lift=kv.shift==1;}
    if(lift)s=Character.toUpperCase(s.charAt(0))+s.substring(1);ic.setComposingText(s,1);unsure=s;if(sure){ic.finishComposingText();spoken+=s;unsure="";}ic.endBatchEdit();}
  private boolean lift;
  /** Ends dictation and keeps what was heard. */
  private void hush(){if(voice==null)return;voice.drop();voice=null;InputConnection ic=getCurrentInputConnection();if(ic!=null&&!unsure.isEmpty())ic.finishComposingText();unsure="";spoken="";if(strip!=null)talking(false);}
  private void cancelTalk(){InputConnection ic=getCurrentInputConnection();if(ic!=null){ic.beginBatchEdit();if(!unsure.isEmpty())ic.commitText("",1);unsure="";if(!spoken.isEmpty()&&before(spoken.length()).equals(spoken))ic.deleteSurroundingText(spoken.length(),0);ic.endBatchEdit();}hush();}
  private void joins(){if(!kv.deva)return;String b=query!=null?query:before(1);boolean j=!b.isEmpty()&&Engine.joins(b.charAt(b.length()-1));if(j!=kv.joins){kv.joins=j;kv.invalidate();}}
  private void deva(boolean on){kv.deva=on;sp.edit().putBoolean("devaOn",on).apply();gl=null;forget();kv.shift=0;kv.page=KeyView.LETTERS;kv.joins=false;joins();kv.build();caps();}

  /** Typing stats, for ordinary text only. */
  private void tally(int i,int by){if(cf.on(Sw.STATS)&&mayLearn())learn.tally(i,by);}
  private void typed(int n){if(cf.on(Sw.STATS)&&mayLearn()&&query==null){learn.typed(n,SystemClock.uptimeMillis());h.removeCallbacks(keep);h.postDelayed(keep,4000);}}
  private boolean mayLearn(){return!secret&&!quiet&&!plain;}
  private void done(String w,List<Lang.Tap> t,int by){h.removeCallbacks(keep);h.postDelayed(keep,4000);String l=w.toLowerCase(Locale.ENGLISH);if(!mayLearn()||l.length()<2||l.indexOf('\'')==0)return;if(by>1||!lang.knows(l)){if(cf.on(Sw.OWN)&&l.length()<=24)learn.word(l,by);}else touches(t,w);}
  /** Each touch now counts for the letter it turned out to mean. */
  private void touches(List<Lang.Tap> t,String w){if(t==null||t.size()!=w.length()||!mayLearn()||!cf.on(Sw.TOUCH))return;for(int i=0;i<w.length();i++)touch(t.get(i),Character.toLowerCase(w.charAt(i))-'a');}
  private void touch(Lang.Tap t,int l){if(l>=0&&l<26&&lang.mid[l]!=null)learn.touch(l,t.x-lang.mid[l][0],t.y-lang.mid[l][1]);}

  private void suggest(){if(sug==null||voice!=null)return;soon();if(query!=null){search();return;}if(ticking())return;sug.removeAllViews();
    if(said!=null){notice(said,null,null,null);return;}
    mask();if(gone!=null&&!before(24).endsWith(gone[2]))gone=null;if(gone!=null&&open!=CLIPS){notice("Deleted","Undo",this::ungone,()->{gone=null;suggest();});return;}
    if(picked&&cf.on(Sw.SELECT)&&!pass&&open==KEYS){word("Cut",false,()->edit("edCut"));word("Copy",false,()->edit("edCopy"));word("Paste",false,()->edit("edPaste"));return;}
    String b=quiet?"":before(LOOK),w=tail(b);boolean clip=fresh!=null&&SystemClock.uptimeMillis()-freshAt<60000&&clips.all.contains(fresh);
    if(open==EMOJI&&tones!=null){for(String s:tones){word(s,false,()->emoji(s));sug.getChildAt(sug.getChildCount()-1).setTag(Strip.POP);}return;}if(open==EMOJI){finder(b);return;}
    if(open==CLIPS||open==PROOF)return;if(w.isEmpty()&&sum())return;if(!pass&&w.isEmpty()&&clip){offer(fresh);return;}
    String typed=cut(b);if(typed!=null){String c=cuts.get(Cuts.key(typed));word(typed,false,()->{noCut=Cuts.key(typed);suggest();});word(c.replace('\n',' '),true,()->{InputConnection ic=getCurrentInputConnection();if(ic!=null&&typed.equals(cut(before(40))))grow(ic,typed,c," ");});return;}
    if(w.isEmpty()){chip=live();if(!b.isEmpty()&&ahead(b)||chip)return;if(off&&cf.on(Sw.WARN)&&cf.on(Sw.READ)&&Reader.me==null&&!pass&&!sp.getBoolean("hushed",false))notice(Reader.enabled(this)?"Colour reading has stopped":"Colour reading is off","Turn on",()->go(Reader.enabled(this)?new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS):new Intent(this,MainActivity.class).putExtra("page","read")),()->{sp.edit().putBoolean("hushed",true).apply();suggest();});else if((pass||pkg.equals(getPackageName())||!news())&&b.isEmpty())ahead(b);return;}
    if(swiped()){for(String s:also.subList(0,Math.min(3,also.size()))){word(s,s.equals(gl),()->swap(s));blockable(s);}faces(b,gl,1);return;}
    if(!cf.on(Sw.SUGGEST)){faces(b,w,1);return;}Lang.Found f=lang.look(w,synced(w),mayFix(b,w),ahead(b,w));String now=f.fix!=null?f.fix:w;String[] k=back(b,w,now);if(k!=null){f.show.remove(now);f.show.add(0,w);if(f.show.size()>1&&f.show.get(1).equals(w))f.show.remove(1);word(w,false,()->choose(w));word(k[1]+" "+now,true,()->{InputConnection ic=getCurrentInputConnection();if(ic!=null){end(ic," ");spaced=true;}});if(f.show.size()>1){String s=f.show.get(1);word(s,false,()->choose(s));}faces(b,now,1);return;}
    for(String s:f.show){word(s,s.equals(f.fix),()->choose(s));if(!s.equals(w))blockable(s);}faces(b,f.fix!=null?f.fix:w,1);}
  /** A fix for what was just typed stands first on the strip. */private boolean chip;private String liveAt="";private Proof.Issue liveOn;
  private boolean live(){if(!cf.on(Sw.PROOF)||!cf.on(Sw.LIVE)||!guesses()||kv.deva||midWord()||query!=null)return false;String b=before(160);if(!b.endsWith(" "))return false;if(!b.equals(liveAt)){liveAt=b;int cut=0;if(b.length()>=160)while(cut<b.length()&&b.charAt(cut)!=' ')cut++;Proof.Issue i=null;try{i=Proof.live(lang,b.substring(cut));}catch(RuntimeException e){}if(i!=null&&(Proofs.quiet(sp,i)||i.kind.equals(Proof.CLEARER)&&!cf.on(Sw.STYLE)))i=null;liveOn=i==null?null:i.by(cut);}
    Proof.Issue i=liveOn;if(i==null)i=near(b);if(i==null)return false;Proof.Issue now=i;String f=i.fixes.get(0),say=f.trim();word(say,true,()->{InputConnection ic=getCurrentInputConnection();if(ic==null||!b.equals(before(160)))return;String rest=b.substring(now.end);ic.beginBatchEdit();ic.finishComposingText();ic.deleteSurroundingText(b.length()-now.start,0);ic.commitText(f+rest,1);ic.endBatchEdit();last=null;gl=null;spaced=true;forget();tally(Learn.FIXES,1);liveAt="";liveOn=null;ticked(b,b.substring(0,now.start)+f+rest,say);});
    View v=sug.getChildAt(sug.getChildCount()-1);((LinearLayout.LayoutParams)v.getLayoutParams()).weight=2;SpannableString q=new SpannableString(i.old.trim()+" → "+say);q.setSpan(new android.text.style.StrikethroughSpan(),0,i.old.trim().length(),0);((TextView)v).setText(q);v.setContentDescription("Change "+i.old.trim()+" to "+say);return true;}
  /** The text before and after a fix from the strip, while its tick shows. */private String[] tick;private View tickOn;private final Runnable untick=()->{View v=tickOn;if(v==null)return;Runnable end=()->{if(tickOn!=v)return;tick=null;tickOn=null;suggest();};if(!Anim.on(this)){end.run();return;}v.animate().alpha(0).scaleX(.85f).scaleY(.85f).setDuration(200).setInterpolator(Ui.SMOOTH).withEndAction(end).start();};
  /** The tick stays until it is done or you type on. Some apps are slow to show the change, so the old text counts too. */
  private boolean ticking(){if(tick==null)return false;String b=before(160);if(open==KEYS&&tickOn.getParent()==sug&&(b.endsWith(tick[1])||tick[1].endsWith(b)&&!b.isEmpty()||b.equals(tick[0])))return true;h.removeCallbacks(untick);tick=null;tickOn=null;return false;}
  /** Shows that the fix is in: a tick draws itself beside the word, and then the pill goes. */
  private void ticked(String was,String now,String word){h.removeCallbacks(untick);sug.removeAllViews();LinearLayout p=new LinearLayout(this);p.setGravity(Gravity.CENTER);p.setBackground(new InsetDrawable(round(pal.ac,dp(14)),dp(3),dp(5),dp(3),dp(5)));p.setPadding(dp(8),0,dp(12),0);Tick k=new Tick(this,pal.on);p.addView(k,new LinearLayout.LayoutParams(dp(22),dp(22)));
    TextView t=tv(word,16,pal.on);t.setSingleLine();t.setEllipsize(TextUtils.TruncateAt.END);t.setPadding(dp(6),0,0,0);p.addView(t);p.setContentDescription("Changed to "+word);sug.addView(p,new LinearLayout.LayoutParams(0,-1,1));tick=new String[]{was,now};tickOn=p;p.announceForAccessibility("Changed to "+word);k.play(260);
    if(Anim.on(this)){p.setScaleX(.92f);p.setScaleY(.92f);p.animate().scaleX(1).scaleY(1).setDuration(260).setInterpolator(Ui.SPRING).start();}h.postDelayed(untick,710);soon();}
  /** What the last check found in the words just before the cursor, which is at the end of the text. Its place is in b. */
  private Proof.Issue near(String b){if(issues.isEmpty()||!checked.endsWith(b)||about.isEmpty()||!about.equals(checked))return null;InputConnection ic=getCurrentInputConnection();CharSequence after=ic==null?null:ic.getTextAfterCursor(1,0);if(after==null||after.length()>0)return null;int cut=checked.length()-b.length();Proof.Issue o=null;for(Proof.Issue i:issues)if(i.start>=cut&&!i.fixes.isEmpty()&&!i.asks()&&!i.fixes.get(0).trim().isEmpty()&&i.end-i.start<40&&checked.substring(i.end).trim().split(" ").length<3)o=i;return o==null?null:o.by(-cut);}
  /** Words and emojis are only guessed in ordinary text. */
  private boolean guesses(){EditorInfo e=getCurrentInputEditorInfo();return!quiet&&!plain&&e!=null&&(e.inputType&InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS)==0;}
  /** The words likely to come next, and emojis for the word just finished. False when there is nothing to offer. */
  private boolean ahead(String b){if(!guesses()||midWord())return false;Follow.Spot at=Follow.spot(b,b.length()<LOOK);if(at==null)return false;
    if(cf.on(Sw.NEXT))for(String s:follow.next(at,chip?1:3,kv.deva)){String x=kv.shift==2&&!kv.deva?s.toUpperCase(Locale.ENGLISH):kv.shift==1&&!kv.deva?Character.toUpperCase(s.charAt(0))+s.substring(1):s;word(x,false,()->next(x));blockable(x);}
    String t=b.trim();faces(b,tail(t),2);return sug.getChildCount()>0;}
  /** Puts in a guessed word. */
  private void next(String s){InputConnection ic=getCurrentInputConnection();if(ic==null)return;String b=before(LOOK);if(!b.isEmpty()&&!Character.isWhitespace(b.charAt(b.length()-1)))return;last=null;gl=null;forget();ic.commitText(s+" ",1);spaced=true;typed(s.length()+1);tally(Learn.WORDS,1);pair(b+s,s,1);
    if(kv.shift==1){kv.shift=0;kv.invalidate();}}
  /** Emojis that go with the word w, at the end of the strip. On a narrow strip they take the place of the last word. */
  private void faces(String b,String w,int most){if(w.isEmpty()||!cf.on(Sw.EMOSUG)||!guesses()||midWord())return;String t=b.trim();int i=t.length()-tail(t).length();String two=i>1&&t.charAt(i-1)==' '?tail(t.substring(0,i-1)):null;int n=0;boolean narrow=sug.getWidth()<dp(300);
    for(String e:follow.emojis(two==null||two.isEmpty()?null:two,w)){if(n>=most)break;if(!emojis.draws(e))continue;if(n++==0&&narrow&&sug.getChildCount()>2)sug.removeViewAt(2);
      TextView v=tv(e,21,pal.ink);v.setGravity(Gravity.CENTER);v.setMaxLines(1);v.setContentDescription("Add "+e);v.setTag(Strip.POP);v.setOnClickListener(x->{up(v,e,21);face(e);});sug.addView(v,new LinearLayout.LayoutParams(dp(42),-1));}}
  /** Finishes the word, if there is one, and adds the emoji after it. */
  private void face(String e){InputConnection ic=getCurrentInputConnection();if(ic==null)return;ic.beginBatchEdit();if(!word().isEmpty()&&!midWord())end(ic," ");last=null;gl=null;spaced=false;emoji(e);ic.endBatchEdit();}
  /** One word on the strip. on: this is the one that will be used. */
  private void word(String s,boolean on,Runnable r){TextView t=tv(s,16,on?pal.over(pal.card()):pal.ink);if(on)t.setBackground(new InsetDrawable(round(pal.card(),dp(14)),dp(3),dp(5),dp(3),dp(5)));t.setMaxLines(1);t.setAutoSizeTextTypeUniformWithConfiguration(11,16,1,android.util.TypedValue.COMPLEX_UNIT_SP);t.setEllipsize(TextUtils.TruncateAt.END);t.setGravity(Gravity.CENTER);t.setPadding(dp(6),0,dp(6),0);t.setOnClickListener(v->r.run());if(on)t.setTag(Strip.CHIP);sug.addView(t,new LinearLayout.LayoutParams(0,-1,1));}
  /** Holding the suggestion that was just added stops it from ever coming back. */
  private void blockable(String s){if(cf.on(Sw.BLOCK)&&s.indexOf(' ')<0)sug.getChildAt(sug.getChildCount()-1).setOnLongClickListener(v->{Set<String> all=blocked(sp);all.add(s.toLowerCase(Locale.ENGLISH));block(sp,all);lang.blocked=all;say("Blocked "+s);return true;});}
  static Set<String> blocked(SharedPreferences sp){Set<String> l=new TreeSet<>(Arrays.asList(sp.getString("blocked","").split("\n")));l.remove("");return l;}
  static void block(SharedPreferences sp,Set<String> l){sp.edit().putString("blocked",String.join("\n",l)).apply();}
  /** Says once that a new version is ready, or that Rang was just updated. */
  private boolean news(){String[] n=Updater.hint(this);if(n==null)return false;Runnable hide=()->Look.sp(this).edit().putString("hid",n[3]).apply();notice(n[0],n[1],()->{hide.run();go(new Intent(this,MainActivity.class).putExtra("page",n[2]));},()->{hide.run();suggest();});return true;}
  private void choose(String s){InputConnection ic=getCurrentInputConnection();if(ic==null)return;String w=word();List<Lang.Tap> t=synced(w);String b=before(LOOK);ic.beginBatchEdit();ic.deleteSurroundingText(w.length(),0);ic.commitText(s+" ",1);ic.endBatchEdit();last=null;spaced=true;typed(Math.max(1,s.length()-w.length()+1));tally(Learn.WORDS,1);if(s.indexOf(' ')<0&&b.endsWith(w))pair(b.substring(0,b.length()-w.length())+s,s,1);
    if(s.equals(w)){boolean odd=!lang.knows(w.toLowerCase(Locale.ENGLISH));kept.add(w.toLowerCase(Locale.ENGLISH));done(w,t,odd?Learn.KNOWN:1);}else if(t!=null&&(s.length()==w.length()||s.toLowerCase(Locale.ENGLISH).startsWith(w.toLowerCase(Locale.ENGLISH))))touches(t,s.substring(0,w.length()));forget();}
  /** Offers what was just copied. */
  private void offer(Clips.Clip c){LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER_VERTICAL);r.setPadding(dp(6),0,dp(6),0);HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);hs.addView(r);hs.setTag(Strip.POP);hs.setContentDescription(null);sug.addView(hs,new LinearLayout.LayoutParams(-1,-2));
    if(c.pic()){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(36),dp(36));lp.rightMargin=dp(8);View p=picture(c,36);p.setOnClickListener(v->paste(c));r.addView(p,lp);}
    else if(cf.on(Sw.PICKS))for(Clips.Pick p:Clips.picks(c.t))r.addView(chip(p),chipGap());
    TextView t=tv(c.pic()?"Paste "+c.t.toLowerCase(Locale.ENGLISH):"Paste "+c.t.trim().replace('\n',' '),16,pal.ink);t.setSingleLine();t.setMaxWidth(dp(230));t.setEllipsize(TextUtils.TruncateAt.END);t.setPadding(dp(4),dp(9),dp(4),dp(9));t.setOnClickListener(v->paste(c));r.addView(t);}
  private void notice(String s,String act,Runnable a,Runnable x){TextView t=tv(s,14,pal.ink);t.setSingleLine();t.setEllipsize(TextUtils.TruncateAt.END);t.setPadding(dp(8),0,dp(6),0);t.setTag(Strip.FADE);sug.addView(t,new LinearLayout.LayoutParams(0,-2,1));
    if(act!=null){TextView b=tv(act,14,pal.on);b.setBackground(round(pal.ac,dp(14)));b.setPadding(dp(12),dp(6),dp(12),dp(6));b.setOnClickListener(v->a.run());b.setTag(Strip.POP);sug.addView(b);}if(x!=null)sug.addView(small(R.drawable.close,"Hide this",pal.ink,0,false,x),dp(38),dp(42));}
  private void go(Intent i){requestHideSelf(0);startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));}

  @Override public void key(String k,float x,float y){hush();joins();gone=null;if(k.length()==1||k.equals("space")){begun=true;typed(1);}press(k,x,y);if(!k.equals("shift"))gl=null;joins();}
  private void press(String k,float x,float y){InputConnection ic=getCurrentInputConnection();boolean sp1=spaced;if(!k.equals("back"))last=null;if(!k.equals("shift"))spaced=false;switch(k){
      case"shift":if(kv.page==KeyView.LETTERS)kv.shift=(kv.shift+1)%3;else kv.page=kv.page==KeyView.SYMBOLS?KeyView.MORE:KeyView.SYMBOLS;kv.build();return;
      case"page":if(open!=KEYS){kv.page=KeyView.SYMBOLS;show(KEYS);}else page(kv.page==KeyView.LETTERS?KeyView.SYMBOLS:KeyView.LETTERS);return;
      case"lang":deva(!kv.deva);return;
      case"edUndo":case"edRedo":case"edAll":case"edCut":case"edCopy":case"edPaste":if(query==null)edit(k);return;
      case"abc":kv.page=KeyView.LETTERS;show(KEYS);return;case"sym":page(KeyView.SYMBOLS);return;case"pad":page(KeyView.PAD);return;case"emoji":query=null;show(EMOJI);return;}
    if(query!=null){if(k.equals("back"))repeatBack();else if(k.equals("enter")){if(seek)leave();else{query=null;show(CLIPS);}}else if(seek&&k.startsWith("emo")){emoji(kv.label(k));rise(k,kv.label(k));}else{tones=null;query+=k.equals("space")?" ":kv.label(k);search();if(kv.shift==1)kv.shift=0;kv.invalidate();}return;}
    if(ic==null)return;EditorInfo e=getCurrentInputEditorInfo();switch(k){
      case"back":if(swiped()){ic.deleteSurroundingText(gl.length(),0);forget();return;}if(!undo(ic))rub(ic);return;
      case"enter":{String b=before(LOOK),w=tail(b);if(!w.isEmpty()&&!midWord()){tally(Learn.WORDS,1);pair(b,w,1);done(w,synced(w),1);}forget();int a=e.imeOptions&EditorInfo.IME_MASK_ACTION;if((e.imeOptions&EditorInfo.IME_FLAG_NO_ENTER_ACTION)==0&&a!=EditorInfo.IME_ACTION_NONE&&a!=EditorInfo.IME_ACTION_UNSPECIFIED)ic.performEditorAction(a);else sendKeyChar('\n');return;}
      case"space":{String b=before(2);if(cf.on(Sw.DOT)&&!quiet&&b.length()==2&&b.charAt(1)==' '&&Character.isLetterOrDigit(b.charAt(0))){ic.beginBatchEdit();ic.deleteSurroundingText(1,0);ic.commitText(". ",1);ic.endBatchEdit();}else end(ic," ");if((kv.page==KeyView.SYMBOLS||kv.page==KeyView.MORE)&&!quiet)page(KeyView.LETTERS);return;}
      default:String s=kv.label(k);if(k.startsWith("emo")){if(swiped())ic.commitText(" ",1);emoji(s);rise(k,s);return;}if(k.length()==1&&Character.isLetterOrDigit(k.charAt(0))&&swiped()){pair(before(LOOK),gl,1);ic.commitText(" ",1);forget();}if(e!=null&&e.inputType==InputType.TYPE_NULL)sendKeyChar(s.charAt(0));
        else if(Engine.li(k)>=0)letter(ic,k.charAt(0),s,x,y);
        else if(".,!?;:".contains(k)){if(kv.shift==1&&kv.deva&&kv.page==KeyView.LETTERS){kv.shift=0;kv.invalidate();}if(sp1&&before(1).equals(" ")){ic.beginBatchEdit();ic.deleteSurroundingText(1,0);ic.commitText(s,1);ic.endBatchEdit();forget();}else end(ic,s);}
        else{ic.commitText(s,1);if(!k.equals("'"))forget();}
        if(kv.shift==1){kv.shift=0;kv.invalidate();}}}
  /** The emoji on key k floats up. */
  private void rise(String k,String s){float[] m=Anim.on(this)?kv.mid(k):null;if(m==null)return;int[] p=Anim.place(kv);float[] q=fx.spot(p);fx.up(s,q[0]+m[0],q[1]+m[1],19*d);}
  private void page(int p){kv.page=p;kv.build();}
  @Override public void laid(){lang.mid=kv.middles();}
  private void letter(InputConnection ic,char c,String s,float x,float y){String w=quiet?"":word();if(w.isEmpty()||synced(w)==null){taps.clear();if(w.isEmpty()&&cut.size()>1)cut.keySet().removeIf(i->i>0);}
    if(w.length()==taps.size()){Lang.Tap was=cut.remove(taps.size()),now=new Lang.Tap(c,x,y);
      // Rubbed out and replaced by a letter next to it: the first touch was meant for this one.
      if(was!=null&&was.c!=c&&mayLearn()&&cf.on(Sw.TOUCH)){float[] m=lang.mid[c-'a'];if(m!=null&&Math.hypot(was.x-m[0],was.y-m[1])<1.3){learn.slip(was.c-'a',c-'a');touch(was,c-'a');}}taps.add(now);}
    if(mayLearn()&&cf.on(Sw.HEAT))learn.count(c-'a');ic.commitText(s,1);}
  /** One backspace right after an autocorrection brings back what was typed, and the word is left alone from then on. */
  private boolean undo(InputConnection ic){String[] l=last;last=null;if(l==null)return false;String now=l[1]+l[2],b=before(LOOK);if(!b.endsWith(now))return false;if(l.length==3&&l[1].indexOf(' ')<0)pair(b.substring(0,b.length()-l[2].length()),l[1],-1);ic.beginBatchEdit();ic.deleteSurroundingText(now.length(),0);ic.commitText(l[0]+l[2],1);ic.endBatchEdit();if(l.length>3&&l[3].equals("both")){kept.add(l[0].toLowerCase(Locale.ENGLISH));tally(Learn.FIXES,-1);return true;}if(l.length>3){noCut=Cuts.key(l[0]);return true;}kept.add(l[0].toLowerCase(Locale.ENGLISH));tally(Learn.FIXES,-1);done(l[0],null,Learn.KNOWN);return true;}
  private void rub(InputConnection ic){tally(Learn.BACKS,1);if(!quiet&&!taps.isEmpty()){if(synced(word())!=null){int i=taps.size()-1;cut.put(i,taps.remove(i));}else forget();}sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL);}
  @Override public void repeatBack(){if(query!=null){tones=null;if(!query.isEmpty())query=query.substring(0,query.offsetByCodePoints(query.length(),-1));search();return;}InputConnection ic=getCurrentInputConnection();if(ic!=null)rub(ic);}
  @Override public void digit(String s){hush();if(query==null&&swiped()&&getCurrentInputConnection()!=null)getCurrentInputConnection().commitText(" ",1);gl=null;forget();put(s);joins();}
  /** How far the finger has taken the end of the selection, to the right, since it began. */private int reach;/** Some text is selected. */private boolean picked;
  @Override public void cursor(int n,boolean select){hush();if(query!=null)return;forget();last=null;gl=null;gone=null;InputConnection ic=getCurrentInputConnection();if(ic==null)return;int way=n<0?-1:1,key=n<0?KeyEvent.KEYCODE_DPAD_LEFT:KeyEvent.KEYCODE_DPAD_RIGHT;
    if(!select){reach=0;for(int i=0;i<Math.abs(n);i++){if(n<0?before(1).isEmpty():after())return;sendDownUpKeyEvents(key);}return;}
    // Text boxes only stretch the selection while shift is held. Going back over what was taken is always possible, beyond that only up to the ends of the text.
    send(ic,KeyEvent.ACTION_DOWN,KeyEvent.KEYCODE_SHIFT_LEFT);for(int i=0;i<Math.abs(n);i++){if(reach*way>=0&&(n<0?before(1).isEmpty():after()))break;send(ic,KeyEvent.ACTION_DOWN,key);send(ic,KeyEvent.ACTION_UP,key);reach+=way;}send(ic,KeyEvent.ACTION_UP,KeyEvent.KEYCODE_SHIFT_LEFT);}
  private void send(InputConnection ic,int act,int key){long t=SystemClock.uptimeMillis();ic.sendKeyEvent(new KeyEvent(t,t,act,key,0,act==KeyEvent.ACTION_UP&&key==KeyEvent.KEYCODE_SHIFT_LEFT?0:KeyEvent.META_SHIFT_ON|KeyEvent.META_SHIFT_LEFT_ON,KeyCharacterMap.VIRTUAL_KEYBOARD,0,KeyEvent.FLAG_SOFT_KEYBOARD|KeyEvent.FLAG_KEEP_TOUCH_MODE));}
  /** The edit buttons do what the text box's own menu does. */
  private void edit(String k){InputConnection ic=getCurrentInputConnection();if(ic==null)return;ic.finishComposingText();forget();last=null;gl=null;gone=null;ic.performContextMenuAction(k.equals("edUndo")?android.R.id.undo:k.equals("edRedo")?android.R.id.redo:k.equals("edAll")?android.R.id.selectAll:k.equals("edCut")?android.R.id.cut:k.equals("edCopy")?android.R.id.copy:android.R.id.paste);}
  /** What a swipe on backspace took: the text before the cursor, the text after it, and what is left just before it. It is only kept until you type on. */
  private String[] gone;private static final int MOST=100000;
  @Override public void wipe(boolean all){hush();if(query!=null){tones=null;query=all?"":query.substring(0,query.length()-Edits.word(query));search();return;}InputConnection ic=getCurrentInputConnection();if(ic==null)return;ic.beginBatchEdit();ic.finishComposingText();CharSequence q=ic.getSelectedText(0);String sel=q==null?"":q.toString();if(!sel.isEmpty())ic.commitText("",1);
    String b=all?before(MOST):sel.isEmpty()?before(400):"",a="";if(all){CharSequence c=ic.getTextAfterCursor(MOST,0);if(c!=null)a=c.toString();}else b=b.substring(b.length()-Edits.word(b));
    if(b.isEmpty()&&a.isEmpty()&&sel.isEmpty()){ic.endBatchEdit();if(!all)sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL);return;}
    if(!b.isEmpty()||!a.isEmpty())ic.deleteSurroundingText(b.length(),a.length());String had=gone!=null?gone[0]+gone[1]:"";ic.endBatchEdit();gone=new String[]{b+sel+had,a,before(24)};picked=false;forget();last=null;gl=null;spaced=false;caps();joins();suggest();}
  private void ungone(){String[] g=gone;gone=null;InputConnection ic=getCurrentInputConnection();if(g==null||ic==null)return;ic.beginBatchEdit();if(!g[0].isEmpty())ic.commitText(g[0],1);if(!g[1].isEmpty())ic.commitText(g[1],0);ic.endBatchEdit();forget();caps();suggest();}
  /** From the full width to one hand, and back with a flick the other way. */
  @Override public void flick(int way){if(floats||open!=KEYS)return;int k=sp.getInt("dock",1),w=sp.getInt("width",100),to=k==1?way<0?0:2:k==(way<0?2:0)?1:k;if(to==k)return;SharedPreferences.Editor e=sp.edit().putInt("dock",to);if(k==1)e.putInt("wide",w).putInt("width",Math.min(w,82));else e.putInt("width",sp.getInt("wide",100));e.apply();}
  private boolean after(){InputConnection ic=getCurrentInputConnection();CharSequence c=ic==null?null:ic.getTextAfterCursor(1,0);return c==null||c.length()==0;}
  @Override public void pick(){getSystemService(InputMethodManager.class).showInputMethodPicker();}
  @Override public void settings(){go(new Intent(this,MainActivity.class));}
  @Override public int[] next(){if(pass)return null;String b=query!=null?query:before(1);return lang.next(b.isEmpty()?' ':b.charAt(b.length()-1));}
  @Override public float[][] touch(){return cf.on(Sw.TOUCH)?learn.shift():null;}
}
