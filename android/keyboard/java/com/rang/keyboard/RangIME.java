package com.rang.keyboard;
import android.animation.ValueAnimator;import android.content.*;import android.graphics.*;import android.graphics.drawable.*;import android.inputmethodservice.InputMethodService;import android.net.Uri;import android.os.*;import android.provider.Settings;import android.text.*;import android.view.*;import android.view.inputmethod.*;import android.widget.*;
import android.content.ClipboardManager;import com.rang.keyboard.Conf.Sw;
import java.util.*;
public class RangIME extends InputMethodService implements KeyView.Out,SharedPreferences.OnSharedPreferenceChangeListener {
  private static final int KEYS=0,CLIPS=1,SIZE=3,EMOJI=4;
  SharedPreferences sp;Conf cf;final Lang lang=new Lang();Learn learn;Clips clips;Shots shots;Palette pal=new Palette(0xfffafafa,0xff12805c,0);String pkg="";float d;
  /** pass: a password. quiet: nothing to suggest. plain: names, addresses and links, where words must stay as typed. secret: the app asked not to learn from this. */
  boolean pass,quiet,plain,secret;
  LinearLayout root,strip,sug,hits;HorizontalScrollView hitRow;FrameLayout body;KeyView kv;SizeView sv;ScrollView panel;Icon bClip,bMic,bSize;int open;
  ValueAnimator anim;final Handler h=new Handler(Looper.getMainLooper());ClipboardManager cm;Clips.Clip fresh;long freshAt;

  /* ---- start and stop ---- */
  final ClipboardManager.OnPrimaryClipChangedListener cl=this::copied;
  @Override public void onCreate(){super.onCreate();d=getResources().getDisplayMetrics().density;sp=Conf.sp(this);cf=new Conf(sp);sp.registerOnSharedPreferenceChangeListener(this);learn=Learn.get(this);lang.learn=learn;words();Updater.plan(this);
    new Thread(()->{try{lang.load(getAssets().open("words.txt"),getAssets().open("indian.txt"),getAssets().open("next.txt"));}catch(java.io.IOException e){}},"words").start();
    clips=new Clips(this,sp);cm=getSystemService(ClipboardManager.class);cm.addPrimaryClipChangedListener(cl);shots=new Shots(this,sp,(u,type)->{if(!pass)clips.add(getContentResolver(),u,type,"Screenshot",this::pictured);});}
  @Override public void onDestroy(){hush();h.removeCallbacksAndMessages(null);learn.save();if(anim!=null)anim.cancel();shots.set(false);sp.unregisterOnSharedPreferenceChangeListener(this);cm.removePrimaryClipChangedListener(cl);super.onDestroy();}
  @Override public boolean onEvaluateFullscreenMode(){return false;}
  int dp(float v){return Math.round(v*d);}
  private void words(){lang.indian=cf.on(Sw.INDIAN);lang.own=cf.on(Sw.OWN);cuts=cf.on(Sw.CUTS)?Cuts.all(sp):Collections.emptyMap();}

  @Override public View onCreateInputView(){
    root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setClipChildren(false);strip=new LinearLayout(this);strip.setGravity(Gravity.CENTER_VERTICAL);strip.setPadding(dp(4),0,dp(4),0);
    bClip=icon(R.drawable.clip,"Clipboard",CLIPS);sug=new LinearLayout(this);sug.setGravity(Gravity.CENTER_VERTICAL);strip.addView(bClip,dp(44),dp(42));strip.addView(sug,new LinearLayout.LayoutParams(0,-1,1));bMic=icon(R.drawable.mic,"Voice typing",0);bMic.setOnClickListener(v->speak());strip.addView(bMic,dp(44),dp(42));bSize=icon(R.drawable.resize,"Resize",SIZE);strip.addView(bSize,dp(44),dp(42));
    talk=new LinearLayout(this);talk.setGravity(Gravity.CENTER_VERTICAL);bDrop=new Icon(this,R.drawable.close,"Cancel voice typing");bDrop.setOnClickListener(v->cancelTalk());bStop=new Icon(this,R.drawable.stop,"Finish voice typing");bStop.setOnClickListener(v->voice.end());wave=new Wave(this);
    talk.addView(bDrop,dp(44),dp(42));LinearLayout.LayoutParams wl=new LinearLayout.LayoutParams(0,-1,1);wl.leftMargin=wl.rightMargin=dp(6);talk.addView(wave,wl);talk.addView(bStop,dp(44),dp(42));talk.setVisibility(View.GONE);strip.addView(talk,new LinearLayout.LayoutParams(-1,-1));
    root.addView(strip,new LinearLayout.LayoutParams(-1,dp(42)));
    hits=new LinearLayout(this);hits.setPadding(dp(8),0,dp(8),dp(6));hitRow=new HorizontalScrollView(this);hitRow.setHorizontalScrollBarEnabled(false);hitRow.addView(hits);hitRow.setVisibility(View.GONE);root.addView(hitRow,new LinearLayout.LayoutParams(-1,dp(62)));
    kv=new KeyView(this,cf,pal,this);body=new FrameLayout(this){@Override protected void onMeasure(int w,int hh){kv.measure(w,0);((LayoutParams)panel.getLayoutParams()).bottomMargin=kv.barPx();super.onMeasure(w,MeasureSpec.makeMeasureSpec(kv.getMeasuredHeight(),MeasureSpec.EXACTLY));}};body.setClipChildren(false);body.addView(kv,new FrameLayout.LayoutParams(-1,-2));
    panel=new ScrollView(this);panel.setOutlineProvider(ViewOutlineProvider.BOUNDS);panel.setClipToOutline(true);panel.setVisibility(View.GONE);body.addView(panel,new FrameLayout.LayoutParams(-1,-1));
    sv=new SizeView(this,kv,new SizeView.Out(){public void size(int r,int w,int k,boolean s){if(s)sp.edit().putInt("row",r).putInt("width",w).putInt("dock",k).apply();else{Conf c=Conf.sized(sp,r,w,k);c.app(sp,pkg);cf=c;kv.cf=c;kv.requestLayout();kv.build();sv.invalidate();}}public void done(){show(KEYS);}});sv.setVisibility(View.GONE);body.addView(sv,new FrameLayout.LayoutParams(-1,-1));
    root.addView(body,new LinearLayout.LayoutParams(-1,-2));buttons();tint();return root;}
  private Icon icon(int res,String l,int n){Icon i=new Icon(this,res,l);i.setOnClickListener(v->{query=null;show(open==n?KEYS:n);});return i;}
  private void buttons(){if(voice!=null)return;bClip.setVisibility(cf.on(Sw.CLIP)?View.VISIBLE:View.GONE);bSize.setVisibility(cf.on(Sw.SIZE)?View.VISIBLE:View.GONE);bMic.setVisibility(cf.on(Sw.VOICE)&&!pass&&Voice.possible(this)?View.VISIBLE:View.GONE);}

  @Override public void onStartInputView(EditorInfo e,boolean re){super.onStartInputView(e,re);pkg=e.packageName==null?"":e.packageName;int c=e.inputType&InputType.TYPE_MASK_CLASS,v=e.inputType&InputType.TYPE_MASK_VARIATION;boolean text=c==InputType.TYPE_CLASS_TEXT;
    pass=text&&(v==InputType.TYPE_TEXT_VARIATION_PASSWORD||v==InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD||v==InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD)||c==InputType.TYPE_CLASS_NUMBER&&v==InputType.TYPE_NUMBER_VARIATION_PASSWORD;quiet=pass||!text;
    plain=text&&(v==InputType.TYPE_TEXT_VARIATION_URI||v==InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS||v==InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS||v==InputType.TYPE_TEXT_VARIATION_FILTER);secret=pass||(e.imeOptions&EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING)!=0;
    kv.phone=c==InputType.TYPE_CLASS_PHONE;kv.page=c==InputType.TYPE_CLASS_NUMBER||c==InputType.TYPE_CLASS_PHONE||c==InputType.TYPE_CLASS_DATETIME?KeyView.PAD:KeyView.LETTERS;kv.shift=0;int a=(e.imeOptions&EditorInfo.IME_FLAG_NO_ENTER_ACTION)!=0?0:e.imeOptions&EditorInfo.IME_MASK_ACTION;
    kv.enter=a==EditorInfo.IME_ACTION_SEARCH?Icon.FIND:a==EditorInfo.IME_ACTION_SEND?Icon.SEND:a==EditorInfo.IME_ACTION_DONE||a==EditorInfo.IME_ACTION_GO?Icon.TICK:a==EditorInfo.IME_ACTION_NEXT?Icon.NEXT:Icon.ENTER;
    kv.deva=cf.on(Sw.DEVA)&&sp.getBoolean("devaOn",false)&&!quiet&&!plain;buttons();gl=null;noCut=null;query=null;last=null;said=null;off=false;forget();cf.app(sp,pkg);boolean own=pkg.equals(getPackageName());if(!own)AppTheme.used(sp,pkg);show(KEYS);theme();caps();suggest();shots.set(cf.on(Sw.CLIP)&&cf.on(Sw.SHOTS));
    turn++;tries=0;twice=false;h.removeCallbacks(ask);if(!own&&cf.on(Sw.READ)&&Reader.possible())h.postDelayed(ask,420);}
  @Override public void onFinishInputView(boolean f){super.onFinishInputView(f);hush();turn++;h.removeCallbacks(ask);query=null;learn.save();if(kv!=null)kv.cancel();}
  @Override public void onUpdateSelection(int a,int b,int c,int e,int f,int g){super.onUpdateSelection(a,b,c,e,f,g);if(kv!=null&&isInputViewShown()&&query==null){caps();joins();suggest();kv.relive();}}

  /* ---- colours ---- */
  /** turn changes whenever the keyboard opens or closes, so a late answer for another screen is dropped. */
  private int turn,tries,top;private boolean twice;/** Colour reading is not running. */private boolean off;
  private int top(){int[] p=new int[2];root.getLocationOnScreen(p);return p[1];}
  final Runnable ask=this::read;
  private void read(){if(root==null||!isInputViewShown())return;Reader r=Reader.me;if(r==null){off=true;note(Reader.OFF);suggest();return;}
    if(sp.getBoolean("hushed",false))sp.edit().remove("hushed").apply();final int mine=turn;top=top();
    r.sample(top,new Reader.Got(){
      @Override public void colours(int[] c){if(mine!=turn||!isInputViewShown())return;if(Math.abs(top()-top)>dp(3)&&again())return;note(1);AppTheme t=AppTheme.keep(RangIME.this,sp,pkg,c);if(!sp.contains(AppTheme.key(RangIME.this,"set",pkg)))paint(t,true);
        // Some apps move their text box up a moment late, so look once more for the send button.
        if(c[2]==0&&!twice){twice=true;h.postDelayed(ask,1100);}}
      @Override public void failed(int code){if(mine!=turn||!isInputViewShown()||code!=Reader.SECURE&&again())return;note(code==1?0:code);paint(AppTheme.of(RangIME.this,sp,pkg,false),true);}});}
  private boolean again(){if(++tries>=3)return false;h.removeCallbacks(ask);h.postDelayed(ask,500L*tries+300);return true;}
  /** For the settings screen: 1 the last reading worked, anything else is why it did not. */
  private void note(int code){if(sp.getInt("lastRead",1)!=code)sp.edit().putInt("lastRead",code).apply();}
  private void theme(){if(pkg.equals(getPackageName())){AppTheme t=new AppTheme();t.bg=sp.getInt("demoBg",0xffe9e2d6);t.ac=sp.getInt("demoAc",0xff12805c);paint(t,false);}else paint(AppTheme.of(this,sp,pkg,cf.on(Sw.READ)&&Reader.me!=null),false);}
  private void paint(AppTheme t,boolean ease){paint(t.bg,t.ac,cf.on(Sw.SEND)?t.send:0,ease);}
  private void paint(int bg,int ac,int send,boolean ease){if(anim!=null)anim.cancel();final int b0=pal.bg,a0=pal.ac,s0=pal.send;Palette to=new Palette(bg,ac,send,cf.style);if(!ease||root==null){pal=to;tint();return;}
    anim=ValueAnimator.ofFloat(0,1);anim.setDuration(240);anim.addUpdateListener(v->{float t=(float)v.getAnimatedValue();pal=t>=1?to:new Palette(Palette.mix(b0,to.bg,t),Palette.mix(a0,to.ac,t),Palette.mix(s0,to.send,t),cf.style);tint();});anim.start();}
  private void tint(){if(root==null)return;root.setBackgroundColor(pal.bg);kv.pal=pal;kv.invalidate();sv.invalidate();panel.setBackgroundColor(pal.bg);
    button(bClip,open==CLIPS||query!=null);button(bSize,open==SIZE);button(bMic,false);button(bDrop,false);button(bStop,true);wave.colours(pal.ink,Palette.mix(pal.bg,pal.ink,.45f));suggest();
    Window w=getWindow().getWindow();if(w!=null){w.setNavigationBarColor(pal.bg);View v=w.getDecorView();int f=v.getSystemUiVisibility();v.setSystemUiVisibility(Palette.lum(pal.bg)>.35?f|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR:f&~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);}}
  private void button(Icon i,boolean on){int t=on?pal.ac:pal.card();i.set(on?pal.on:Palette.read(t,pal.ac),t,on);}
  @Override public void onSharedPreferenceChanged(SharedPreferences s,String k){if(k==null)return;if(k.equals("clips")||k.equals("apps")||k.equals("shotAt")||k.equals("lastRead")||k.equals("devaOn")||k.equals("hushed")||k.startsWith("saw"))return;
    if(k.startsWith("setN:")||k.startsWith("setD:")){if(!pkg.equals(getPackageName()))theme();return;}if(k.startsWith("demo")){if(pkg.equals(getPackageName()))paint(s.getInt("demoBg",0xffe9e2d6),s.getInt("demoAc",0xff12805c),0,true);return;}
    cf=new Conf(s);cf.app(s,pkg);words();if(kv!=null){if(!cf.on(Sw.DEVA))kv.deva=false;kv.cf=cf;buttons();kv.requestLayout();kv.build();sv.invalidate();theme();}shots.set(cf.on(Sw.CLIP)&&cf.on(Sw.SHOTS));}

  /* ---- panels ---- */
  private void show(int n){if(n!=KEYS)hush();open=n;boolean over=n==CLIPS||n==EMOJI;panel.setVisibility(over?View.VISIBLE:View.GONE);sv.setVisibility(n==SIZE?View.VISIBLE:View.GONE);hitRow.setVisibility(query!=null&&n==KEYS?View.VISIBLE:View.GONE);
    kv.cancel();kv.bar=over;kv.build();lang.mid=kv.middles();panel.removeAllViews();if(n==CLIPS)panel.addView(clipPanel());if(n==EMOJI)panel.addView(emojiPanel());panel.scrollTo(0,0);tint();}
  private TextView tv(String s,float size,int col){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(col);t.setTypeface(Typeface.create("sans-serif-medium",0));return t;}
  static GradientDrawable round(int col,float r){GradientDrawable g=new GradientDrawable();g.setColor(col);g.setCornerRadius(r);return g;}
  private LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);l.setPadding(dp(12),dp(4),dp(12),dp(12));return l;}
  private Icon small(int res,String label,int col,int tone,boolean on,Runnable r){Icon i=new Icon(this,res,label);i.set(col,tone,on);i.setOnClickListener(v->r.run());return i;}
  private View clipPanel(){LinearLayout l=col();List<Clips.Clip> all=clips.list();LinearLayout hd=new LinearLayout(this);hd.setGravity(Gravity.CENTER_VERTICAL);hd.addView(tv("Clipboard",15,pal.ink),new LinearLayout.LayoutParams(0,-2,1));
    if(!all.isEmpty()){TextView x=tv("Clear unpinned",14,pal.ink);x.setPadding(dp(10),dp(10),dp(8),dp(10));x.setOnClickListener(v->{clips.all.removeIf(c->!c.pin);clips.save();fresh=null;show(CLIPS);});hd.addView(x);hd.addView(small(R.drawable.search,"Search the clipboard",pal.on,pal.ac,false,()->{query="";kv.page=KeyView.LETTERS;kv.shift=0;show(KEYS);}),dp(44),dp(42));}else hd.setMinimumHeight(dp(42));l.addView(hd);
    if(all.isEmpty())l.addView(tv(cf.on(Sw.PICS)?"Copy some text or a picture and it lands here. Unpinned clips go after an hour.":"Copy something and it lands here. Unpinned clips go after an hour.",15,pal.soft));
    for(Clips.Clip c:all){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(7);l.addView(clip(c),lp);}return l;}
  private View clip(Clips.Clip c){int card=pal.card();LinearLayout box=new LinearLayout(this),r=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setBackground(round(card,dp(16)));r.setGravity(Gravity.CENTER_VERTICAL);r.setPadding(dp(10),0,dp(2),0);box.addView(r);
    if(c.pic()){View p=picture(c,54);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(54),dp(54));lp.setMargins(0,dp(8),dp(4),dp(8));r.addView(p,lp);p.setOnClickListener(v->{paste(c);});}
    TextView t=tv(c.t.length()>240?c.t.substring(0,240):c.t,15,Palette.read(card,pal.ac));t.setMaxLines(2);t.setEllipsize(TextUtils.TruncateAt.END);t.setPadding(dp(8),dp(11),dp(6),dp(11));t.setOnClickListener(v->paste(c));r.addView(t,new LinearLayout.LayoutParams(0,-2,1));
    int soft=Palette.mix(Palette.read(card,pal.ac),card,.2f);r.addView(small(R.drawable.pin,c.pin?"Unpin":"Pin",c.pin?pal.on:soft,c.pin?pal.ac:0,c.pin,()->{c.pin=!c.pin;c.at=System.currentTimeMillis();clips.save();show(CLIPS);}),dp(42),dp(44));
    r.addView(small(R.drawable.delete,"Delete",soft,0,false,()->{clips.all.remove(c);if(fresh==c)fresh=null;clips.save();show(CLIPS);}),dp(42),dp(44));
    if(!c.pic()&&cf.on(Sw.PICKS)){List<Clips.Pick> ps=Clips.picks(c.t);if(!ps.isEmpty()){LinearLayout row=new LinearLayout(this);row.setPadding(dp(10),0,dp(10),dp(10));for(Clips.Pick p:ps)row.addView(chip(p),chipGap());HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);hs.addView(row);box.addView(hs);}}return box;}
  private LinearLayout.LayoutParams chipGap(){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,-2);p.rightMargin=dp(7);return p;}
  /** One piece of a longer clip, pasted on its own. */
  private TextView chip(Clips.Pick p){SpannableString s=new SpannableString(p.kind+"  "+p.text);s.setSpan(new android.text.style.StyleSpan(Typeface.BOLD),p.kind.length(),s.length(),0);TextView b=tv("",14,pal.on);b.setText(s);b.setSingleLine();b.setMaxWidth(dp(250));b.setEllipsize(TextUtils.TruncateAt.END);b.setBackground(round(pal.ac,dp(12)));b.setPadding(dp(11),dp(7),dp(11),dp(7));b.setOnClickListener(v->{fresh=null;put(p.text);leave();});return b;}
  private View picture(Clips.Clip c,int size){ImageView i=new ImageView(this);i.setImageBitmap(clips.small(c));i.setScaleType(ImageView.ScaleType.CENTER_CROP);i.setBackground(round(pal.fn,dp(10)));i.setClipToOutline(true);i.setContentDescription("Paste "+c.t);return i;}
  private void leave(){query=null;show(KEYS);suggest();}
  static final String EMO="😀 😁 😂 🤣 😊 😇 🙂 🙃 😉 😍 🥰 😘 😋 😜 🤪 🤗 🤔 🤐 😐 😑 😏 😒 🙄 😬 😌 😔 😴 😷 🤒 🥵 🥶 🥳 😎 🤓 😕 😟 😮 😲 😳 🥺 😢 😭 😤 😡 🤯 😱 😅 🙈 🙉 🙊 👍 👎 👌 ✌ 🤞 🤘 👋 🙏 👏 🙌 💪 🤝 ☝ 👇 👉 👈 ❤ 🧡 💛 💚 💙 💜 🖤 🤍 💔 💯 💥 🔥 ✨ ⭐ 🎉 🎂 🍰 🧁 🍫 🍩 ☕ 🍵 🍕 🍔 🍛 🥭 🍎 🌶 🏃 🚴 🏏 ⚽ 🎵 🎧 📷 📱 💻 💡 📌 📎 ✅ ❌ ❓ ❗ ⏰ 📅 🚌 🚆 🚗 🛵 ✈ 🏠 🌧 ☀ 🌙 🌈 🌸 🌹 🪔 🐶 🐱 🦁 🐘 💰 🛒 🎁";
  private View emojiPanel(){LinearLayout l=col();int n=8;LinearLayout r=null;int i=0;Paint p=new Paint();for(String e:EMO.split(" ")){if(!p.hasGlyph(e))continue;if(i++%n==0){r=new LinearLayout(this);l.addView(r,new LinearLayout.LayoutParams(-1,dp(46)));}TextView t=tv(e.length()==1?e+"\uFE0F":e,25,pal.ink);t.setGravity(Gravity.CENTER);t.setOnClickListener(v->put(((TextView)v).getText().toString()));r.addView(t,new LinearLayout.LayoutParams(0,-1,1));}while(i++%n!=0)r.addView(new View(this),new LinearLayout.LayoutParams(0,-1,1));return l;}

  /* ---- clipboard ---- */
  /** What is being searched for in the clipboard, or null. */
  private String query;
  private void copied(){try{if(pass||!cf.on(Sw.CLIP))return;ClipData c=cm.getPrimaryClip();if(c==null||c.getItemCount()==0)return;PersistableBundle x=c.getDescription().getExtras();if(x!=null&&x.getBoolean("android.content.extra.IS_SENSITIVE"))return;
      CharSequence t=c.getItemAt(0).getText();if(t!=null&&t.length()>0){clips.add(t.toString());pictured();return;}
      Uri u=c.getItemAt(0).getUri();if(u!=null&&cf.on(Sw.PICS)&&"content".equals(u.getScheme())){String m=null;ClipDescription ds=c.getDescription();for(int i=0;i<ds.getMimeTypeCount();i++)if(ds.getMimeType(i).startsWith("image/"))m=ds.getMimeType(i);clips.add(getContentResolver(),u,m,"Picture",this::pictured);}
    }catch(RuntimeException e){}}
  /** The newest clip is ready to offer. */
  private void pictured(){if(clips.all.isEmpty())return;fresh=clips.all.get(0);freshAt=SystemClock.uptimeMillis();suggest();if(open==CLIPS)show(CLIPS);}
  private void paste(Clips.Clip c){fresh=null;if(!c.pic()){put(c.t);leave();return;}
    InputConnection ic=getCurrentInputConnection();EditorInfo e=getCurrentInputEditorInfo();if(ic==null||e==null)return;String[] ok=Build.VERSION.SDK_INT>=25&&e.contentMimeTypes!=null?e.contentMimeTypes:new String[0];boolean same=false,png=false;for(String m:ok){same|=ClipDescription.compareMimeTypes(c.m,m);png|=ClipDescription.compareMimeTypes("image/png",m);}
    if(!same&&png){final int mine=turn;clips.png(c,()->{if(mine==turn)paste(c);},()->say("That picture could not be converted"));return;}
    boolean done=same&&ic.commitContent(new InputContentInfo(ClipFiles.uri(c),new ClipDescription(c.t,new String[]{c.m})),InputConnection.INPUT_CONTENT_GRANT_READ_URI_PERMISSION,null);leave();if(!done)say("This text box doesn't take pictures");}
  /** A short message on the strip. */
  private String said;private void say(String s){said=s;suggest();h.postDelayed(()->{if(s.equals(said)){said=null;suggest();}},4000);}
  private void search(){sug.removeAllViews();sug.addView(small(R.drawable.back,"Back to the clipboard",pal.ink,0,false,()->{query=null;show(CLIPS);}),dp(42),dp(42));TextView t=tv(query.isEmpty()?"Search the clipboard":query+"|",16,query.isEmpty()?pal.soft:pal.ink);t.setSingleLine();t.setEllipsize(TextUtils.TruncateAt.START);sug.addView(t,new LinearLayout.LayoutParams(0,-2,1));
    hits.removeAllViews();List<Clips.Clip> l=clips.find(query);if(l.isEmpty()){TextView n=tv("Nothing found",15,pal.soft);n.setPadding(dp(8),dp(16),0,0);hits.addView(n);}
    int card=pal.card();for(Clips.Clip c:l){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-1);lp.rightMargin=dp(7);if(c.pic()){View p=picture(c,56);p.setOnClickListener(v->paste(c));lp.width=dp(56);hits.addView(p,lp);continue;}
      TextView b=tv(around(c.t,query),14,Palette.read(card,pal.ac));b.setMaxLines(2);b.setEllipsize(TextUtils.TruncateAt.END);b.setGravity(Gravity.CENTER_VERTICAL);b.setMaxWidth(dp(210));b.setBackground(round(card,dp(14)));b.setPadding(dp(12),dp(6),dp(12),dp(6));b.setOnClickListener(v->paste(c));hits.addView(b,lp);}}
  /** Starts a long clip near the match, so the match can be seen. */
  private static String around(String t,String q){String s=t.replace('\n',' ');int i=s.toLowerCase(Locale.ROOT).indexOf(q.trim().toLowerCase(Locale.ROOT));int a=Math.max(0,i-12);return(a>0?"…":"")+s.substring(a,Math.min(s.length(),a+90));}

  /* ---- typing ---- */
  /** The touches of the word being typed, and the ones just rubbed out, by their place in the word. */
  private final List<Lang.Tap> taps=new ArrayList<>();private final Map<Integer,Lang.Tap> cut=new HashMap<>();
  /** The last autocorrection {typed, fixed, what followed}, so one backspace can undo it. */
  private String[] last;private final Set<String> kept=new HashSet<>();/** The last space came with a tapped word. */private boolean spaced;
  private void forget(){taps.clear();cut.clear();}
  private void put(String s){if(query!=null){query+=s;search();return;}InputConnection ic=getCurrentInputConnection();if(ic!=null)ic.commitText(s,1);}
  private String before(int n){InputConnection ic=getCurrentInputConnection();CharSequence c=ic==null?null:ic.getTextBeforeCursor(n,0);return c==null?"":c.toString();}
  private static boolean wordly(char c){int t=Character.getType(c);return Character.isLetter(c)||c=='\''||t==Character.NON_SPACING_MARK||t==Character.COMBINING_SPACING_MARK;}
  private static String tail(String b){int i=b.length();while(i>0&&wordly(b.charAt(i-1)))i--;return b.substring(i);}
  private String word(){return tail(before(40));}
  /** The touches, if they still match the word on the screen. */
  private List<Lang.Tap> synced(String w){if(taps.size()!=w.length())return null;for(int i=0;i<w.length();i++)if(taps.get(i).c!=Character.toLowerCase(w.charAt(i)))return null;return taps;}
  private void caps(){if(kv.shift==2||query!=null||kv.deva&&kv.page==KeyView.LETTERS)return;EditorInfo e=getCurrentInputEditorInfo();InputConnection ic=getCurrentInputConnection();int s=cf.on(Sw.CAPS)&&e!=null&&ic!=null&&!pass&&(e.inputType&InputType.TYPE_MASK_CLASS)==InputType.TYPE_CLASS_TEXT&&ic.getCursorCapsMode(e.inputType)!=0?1:0;if(s!=kv.shift){kv.shift=s;kv.invalidate();}}
  /** Words are only changed in ordinary text, and never inside a link, a handle or a code. */
  private boolean mayFix(String b,String w){EditorInfo e=getCurrentInputEditorInfo();if(!cf.on(Sw.AUTO)||quiet||plain||e==null||(e.inputType&InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS)!=0||kept.contains(w.toLowerCase(Locale.ENGLISH))||w.equals(gl)||cuts.containsKey(Cuts.key(w)))return false;int i=b.length()-w.length();return i<=0||"@/\\#_.~$&=-".indexOf(b.charAt(i-1))<0&&!Character.isDigit(b.charAt(i-1));}
  private boolean midWord(){InputConnection ic=getCurrentInputConnection();CharSequence c=ic==null?null:ic.getTextAfterCursor(1,0);return c!=null&&c.length()>0&&wordly(c.charAt(0));}

  /** Android can stop a keyboard without warning, so what was learned is written down soon after. */
  private final Runnable keep=()->learn.save();
  /** A word has ended with sep: fix it if needed, and learn from it. */
  private void end(InputConnection ic,String sep){String b=before(40),w=tail(b),c=cut(b);if(c!=null&&!midWord()){grow(ic,Cuts.last(b),c,sep);return;}noCut=null;if(w.isEmpty()||quiet||b.length()>=40&&w.length()>=40||midWord()){ic.commitText(sep,1);forget();return;}
    List<Lang.Tap> t=synced(w);String fix=mayFix(b,w)?lang.look(w,t,true).fix:null;
    if(fix!=null){ic.beginBatchEdit();ic.deleteSurroundingText(w.length(),0);ic.commitText(fix+sep,1);ic.endBatchEdit();last=new String[]{w,fix,sep};touches(t,fix);}else{ic.commitText(sep,1);done(w,t,1);}forget();}
  /* ---- shortcuts ---- */
  private Map<String,String> cuts=Collections.emptyMap();/** A shortcut that was just undone, so it stays as typed. */private String noCut;
  /** What the shortcut before the cursor stands for, or null. */
  private String cut(String b){if(quiet||cuts.isEmpty())return null;String k=Cuts.key(Cuts.last(b));return k.equals(noCut)?null:cuts.get(k);}
  private void grow(InputConnection ic,String typed,String full,String sep){ic.beginBatchEdit();ic.deleteSurroundingText(typed.length(),0);ic.commitText(full+sep,1);ic.endBatchEdit();last=new String[]{typed,full,sep,"cut"};gl=null;forget();}

  /* ---- sums ---- */
  private boolean sum(){if(pass||kv.phone||!cf.on(Sw.SUMS))return false;Sums.Sum s=Sums.find(before(60));if(s==null)return false;
    if(!s.equals&&!quiet){TextView t=tv(s.text+" = "+s.answer,15,pal.ink);t.setSingleLine();t.setEllipsize(TextUtils.TruncateAt.START);t.setGravity(Gravity.CENTER);t.setPadding(dp(8),dp(9),dp(8),dp(9));t.setContentDescription("Write out "+s.text+" = "+s.answer);t.setOnClickListener(v->answer(s,true));sug.addView(t,new LinearLayout.LayoutParams(0,-2,1));}
    TextView a=tv(s.answer,16,pal.on);a.setSingleLine();a.setBackground(round(pal.ac,dp(14)));a.setPadding(dp(14),dp(6),dp(14),dp(6));a.setContentDescription("Put in "+s.answer);a.setOnClickListener(v->answer(s,false));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);lp.leftMargin=lp.rightMargin=dp(6);sug.addView(a,lp);return true;}
  /** Writes the answer after the sum, or in its place. After an equals sign it always goes after. */
  private void answer(Sums.Sum was,boolean whole){InputConnection ic=getCurrentInputConnection();String b=before(60);Sums.Sum s=Sums.find(b);if(ic==null||s==null||!s.answer.equals(was.answer))return;ic.beginBatchEdit();
    if(s.equals)ic.commitText((b.endsWith(" ")?"":b.endsWith(" =")?" ":"")+s.answer,1);else if(whole)ic.commitText((s.text.contains(" ")?b.endsWith(" ")?"= ":" = ":"=")+s.answer,1);else{ic.deleteSurroundingText(b.length()-b.lastIndexOf(s.text),0);ic.commitText(s.answer,1);}ic.endBatchEdit();}

  /* ---- swiping ---- */
  /** The word just swiped, and what else it could have been. */
  private String gl;private List<String> also=Collections.emptyList();
  @Override public boolean swipes(){return cf.on(Sw.SWIPE)&&!quiet&&!plain&&query==null;}
  private boolean swiped(){return gl!=null&&before(gl.length()).equals(gl);}
  @Override public void glide(float[] x,float[] y,int n,float tall){InputConnection ic=getCurrentInputConnection();if(ic==null||!swipes())return;hush();List<String> found=lang.glide(x,y,n,tall);if(found.isEmpty())return;
    ic.beginBatchEdit();String b=before(40);if(!tail(b).isEmpty()||cut(b)!=null)end(ic," ");else if(!b.isEmpty()&&!Character.isWhitespace(b.charAt(b.length()-1))&&"([{<\"'“‘/@#_-=&₹$".indexOf(b.charAt(b.length()-1))<0)ic.commitText(" ",1);
    caps();also=new ArrayList<>();for(String s:found)also.add(kv.shift==2?s.toUpperCase(Locale.ENGLISH):kv.shift==1||s.startsWith("i'")?Character.toUpperCase(s.charAt(0))+s.substring(1):s);
    gl=also.get(0);ic.commitText(gl,1);ic.endBatchEdit();last=null;spaced=false;forget();if(mayLearn()&&cf.on(Sw.HEAT)){for(char c:gl.toLowerCase(Locale.ENGLISH).toCharArray())learn.count(c-'a');h.removeCallbacks(keep);h.postDelayed(keep,4000);}
    if(kv.shift==1){kv.shift=0;kv.invalidate();}suggest();}
  /** Another word was meant by the swipe. */
  private void swap(String s){InputConnection ic=getCurrentInputConnection();if(ic==null||!swiped())return;ic.beginBatchEdit();ic.deleteSurroundingText(gl.length(),0);gl=s;ic.commitText(s,1);ic.endBatchEdit();suggest();}

  /* ---- voice and Devanagari ---- */
  private LinearLayout talk;private Icon bDrop,bStop;private Wave wave;private Voice voice;/** Everything this dictation has put in, so Cancel can take it out again. */private String spoken="";/** The words that may still change. */private String unsure="";
  private void speak(){if(!Voice.allowed(this)){startActivity(new Intent(this,MicActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));return;}
    if(open!=KEYS)show(KEYS);query=null;hitRow.setVisibility(View.GONE);String w=word();if(!w.isEmpty()&&!midWord())done(w,synced(w),1);last=null;gl=null;forget();spoken=unsure="";wave.clear();
    voice=new Voice(this,!kv.deva?"en-IN":sp.getInt("devaVoice",0)==1?"hi-IN":"mr-IN",cf.on(Sw.LOCAL),new Voice.Out(){public void heard(String s,boolean sure){hear(s,sure);}public void level(float v){wave.level(v);}public void over(String why){hush();if(why!=null)say(why);}});talking(true);}
  private void talking(boolean on){for(int i=0;i<strip.getChildCount();i++)strip.getChildAt(i).setVisibility(View.VISIBLE);sug.setVisibility(on?View.GONE:View.VISIBLE);talk.setVisibility(on?View.VISIBLE:View.GONE);if(on){bClip.setVisibility(View.GONE);bMic.setVisibility(View.GONE);bSize.setVisibility(View.GONE);}else{buttons();suggest();}}
  private void hear(String s,boolean sure){InputConnection ic=getCurrentInputConnection();if(ic==null)return;ic.beginBatchEdit();
    if(unsure.isEmpty()){String b=before(1);if(!b.isEmpty()&&!Character.isWhitespace(b.charAt(0))&&"([{\"'“‘/@#_-".indexOf(b.charAt(0))<0&&Character.isLetterOrDigit(s.charAt(0))){ic.commitText(" ",1);spoken+=" ";}caps();lift=kv.shift==1;}
    if(lift)s=Character.toUpperCase(s.charAt(0))+s.substring(1);ic.setComposingText(s,1);unsure=s;if(sure){ic.finishComposingText();spoken+=s;unsure="";}ic.endBatchEdit();}
  private boolean lift;
  /** Ends dictation and keeps what was heard. */
  private void hush(){if(voice==null)return;voice.drop();voice=null;InputConnection ic=getCurrentInputConnection();if(ic!=null&&!unsure.isEmpty())ic.finishComposingText();unsure="";spoken="";if(strip!=null)talking(false);}
  private void cancelTalk(){InputConnection ic=getCurrentInputConnection();if(ic!=null){ic.beginBatchEdit();if(!unsure.isEmpty())ic.commitText("",1);unsure="";if(!spoken.isEmpty()&&before(spoken.length()).equals(spoken))ic.deleteSurroundingText(spoken.length(),0);ic.endBatchEdit();}hush();}
  private void joins(){if(!kv.deva)return;String b=query!=null?query:before(1);boolean j=!b.isEmpty()&&Engine.joins(b.charAt(b.length()-1));if(j!=kv.joins){kv.joins=j;kv.invalidate();}}
  private void deva(boolean on){kv.deva=on;sp.edit().putBoolean("devaOn",on).apply();gl=null;forget();kv.shift=0;kv.page=KeyView.LETTERS;kv.joins=false;joins();kv.build();lang.mid=kv.middles();caps();}

  private boolean mayLearn(){return!secret&&!quiet&&!plain;}
  private void done(String w,List<Lang.Tap> t,int by){h.removeCallbacks(keep);h.postDelayed(keep,4000);String l=w.toLowerCase(Locale.ENGLISH);if(!mayLearn()||l.length()<2||l.indexOf('\'')==0)return;if(by>1||!lang.knows(l)){if(cf.on(Sw.OWN)&&l.length()<=24)learn.word(l,by);}else touches(t,w);}
  /** Each touch now counts for the letter it turned out to mean. */
  private void touches(List<Lang.Tap> t,String w){if(t==null||t.size()!=w.length()||!mayLearn()||!cf.on(Sw.TOUCH))return;for(int i=0;i<w.length();i++)touch(t.get(i),Character.toLowerCase(w.charAt(i))-'a');}
  private void touch(Lang.Tap t,int l){if(l>=0&&l<26&&lang.mid[l]!=null)learn.touch(l,t.x-lang.mid[l][0],t.y-lang.mid[l][1]);}

  private void suggest(){if(sug==null||voice!=null)return;if(query!=null){search();return;}sug.removeAllViews();
    if(said!=null){notice(said,null,null,null);return;}
    String b=quiet?"":before(40),w=tail(b);boolean clip=fresh!=null&&SystemClock.uptimeMillis()-freshAt<60000&&clips.all.contains(fresh);
    if(open==CLIPS)return;if(w.isEmpty()&&sum())return;if(!pass&&w.isEmpty()&&clip){offer(fresh);return;}
    String c=cut(b),typed=Cuts.last(b);if(c!=null){word(typed,false,()->{noCut=Cuts.key(typed);suggest();});word(c.replace('\n',' '),true,()->{InputConnection ic=getCurrentInputConnection();if(ic!=null&&Cuts.last(before(40)).equals(typed))grow(ic,typed,c," ");});return;}
    if(w.isEmpty()){if(off&&cf.on(Sw.WARN)&&cf.on(Sw.READ)&&Reader.me==null&&!pass&&!sp.getBoolean("hushed",false))notice(Reader.enabled(this)?"Colour reading has stopped":"Colour reading is off","Turn on",()->go(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)),()->{sp.edit().putBoolean("hushed",true).apply();suggest();});else if(!pass&&!pkg.equals(getPackageName()))news();return;}
    if(swiped()){for(String s:also.subList(0,Math.min(3,also.size())))word(s,s.equals(gl),()->swap(s));return;}
    if(!cf.on(Sw.SUGGEST))return;Lang.Found f=lang.look(w,synced(w),mayFix(b,w));
    for(String s:f.show)word(s,s.equals(f.fix),()->choose(s));}
  /** One word on the strip. on: this is the one that will be used. */
  private void word(String s,boolean on,Runnable r){TextView t=tv(s,16,on?Palette.read(pal.card(),pal.ac):pal.ink);if(on)t.setBackground(new InsetDrawable(round(pal.card(),dp(14)),dp(3),dp(5),dp(3),dp(5)));t.setSingleLine();t.setEllipsize(TextUtils.TruncateAt.END);t.setGravity(Gravity.CENTER);t.setPadding(dp(6),0,dp(6),0);t.setOnClickListener(v->r.run());sug.addView(t,new LinearLayout.LayoutParams(0,-1,1));}
  /** Says once that a new version is ready, or that Rang was just updated. */
  private void news(){String[] n=Updater.hint(this);if(n==null)return;Runnable hide=()->Look.sp(this).edit().putString("hid",n[3]).apply();notice(n[0],n[1],()->{hide.run();go(new Intent(this,MainActivity.class).putExtra("page",n[2]));},()->{hide.run();suggest();});}
  private void choose(String s){InputConnection ic=getCurrentInputConnection();if(ic==null)return;String w=word();List<Lang.Tap> t=synced(w);ic.beginBatchEdit();ic.deleteSurroundingText(w.length(),0);ic.commitText(s+" ",1);ic.endBatchEdit();last=null;spaced=true;
    if(s.equals(w)){boolean odd=!lang.knows(w.toLowerCase(Locale.ENGLISH));kept.add(w.toLowerCase(Locale.ENGLISH));done(w,t,odd?Learn.KNOWN:1);}else if(t!=null&&(s.length()==w.length()||s.toLowerCase(Locale.ENGLISH).startsWith(w.toLowerCase(Locale.ENGLISH))))touches(t,s.substring(0,w.length()));forget();}
  /** Offers what was just copied. */
  private void offer(Clips.Clip c){LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER_VERTICAL);r.setPadding(dp(6),0,dp(6),0);HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);hs.addView(r);sug.addView(hs,new LinearLayout.LayoutParams(-1,-2));
    if(c.pic()){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(36),dp(36));lp.rightMargin=dp(8);View p=picture(c,36);p.setOnClickListener(v->paste(c));r.addView(p,lp);}
    else if(cf.on(Sw.PICKS))for(Clips.Pick p:Clips.picks(c.t))r.addView(chip(p),chipGap());
    TextView t=tv(c.pic()?"Paste "+c.t.toLowerCase(Locale.ENGLISH):"Paste "+c.t.trim().replace('\n',' '),16,pal.ink);t.setSingleLine();t.setMaxWidth(dp(230));t.setEllipsize(TextUtils.TruncateAt.END);t.setPadding(dp(4),dp(9),dp(4),dp(9));t.setOnClickListener(v->paste(c));r.addView(t);}
  private void notice(String s,String act,Runnable a,Runnable x){TextView t=tv(s,14,pal.ink);t.setSingleLine();t.setEllipsize(TextUtils.TruncateAt.END);t.setPadding(dp(8),0,dp(6),0);sug.addView(t,new LinearLayout.LayoutParams(0,-2,1));
    if(act!=null){TextView b=tv(act,14,pal.on);b.setBackground(round(pal.ac,dp(14)));b.setPadding(dp(12),dp(6),dp(12),dp(6));b.setOnClickListener(v->a.run());sug.addView(b);}if(x!=null)sug.addView(small(R.drawable.close,"Hide this",pal.ink,0,false,x),dp(38),dp(42));}
  private void go(Intent i){requestHideSelf(0);startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));}

  @Override public void key(String k,float x,float y){hush();joins();press(k,x,y);if(!k.equals("shift"))gl=null;joins();}
  private void press(String k,float x,float y){InputConnection ic=getCurrentInputConnection();boolean sp1=spaced;if(!k.equals("back"))last=null;if(!k.equals("shift"))spaced=false;switch(k){
      case"shift":if(kv.page==KeyView.LETTERS)kv.shift=(kv.shift+1)%3;else kv.page=kv.page==KeyView.SYMBOLS?KeyView.MORE:KeyView.SYMBOLS;kv.build();return;
      case"page":if(open!=KEYS){kv.page=KeyView.SYMBOLS;show(KEYS);}else page(kv.page==KeyView.LETTERS?KeyView.SYMBOLS:KeyView.LETTERS);return;
      case"lang":deva(!kv.deva);return;
      case"abc":kv.page=KeyView.LETTERS;show(KEYS);return;case"sym":page(KeyView.SYMBOLS);return;case"pad":page(KeyView.PAD);return;case"emoji":query=null;show(EMOJI);return;}
    if(query!=null){if(k.equals("back"))repeatBack();else if(k.equals("enter")){query=null;show(CLIPS);}else{query+=k.equals("space")?" ":kv.label(k);search();if(kv.shift==1)kv.shift=0;kv.invalidate();}return;}
    if(ic==null)return;EditorInfo e=getCurrentInputEditorInfo();switch(k){
      case"back":if(swiped()){ic.deleteSurroundingText(gl.length(),0);forget();return;}if(!undo(ic))rub(ic);return;
      case"enter":{String w=word();if(!w.isEmpty()&&!midWord())done(w,synced(w),1);forget();int a=e.imeOptions&EditorInfo.IME_MASK_ACTION;if((e.imeOptions&EditorInfo.IME_FLAG_NO_ENTER_ACTION)==0&&a!=EditorInfo.IME_ACTION_NONE&&a!=EditorInfo.IME_ACTION_UNSPECIFIED)ic.performEditorAction(a);else sendKeyChar('\n');return;}
      case"space":{String b=before(2);if(cf.on(Sw.DOT)&&!quiet&&b.length()==2&&b.charAt(1)==' '&&Character.isLetterOrDigit(b.charAt(0))){ic.beginBatchEdit();ic.deleteSurroundingText(1,0);ic.commitText(". ",1);ic.endBatchEdit();}else end(ic," ");if((kv.page==KeyView.SYMBOLS||kv.page==KeyView.MORE)&&!quiet)page(KeyView.LETTERS);return;}
      default:String s=kv.label(k);if(k.length()==1&&Character.isLetterOrDigit(k.charAt(0))&&swiped()){ic.commitText(" ",1);forget();}if(e!=null&&e.inputType==InputType.TYPE_NULL)sendKeyChar(s.charAt(0));
        else if(Engine.li(k)>=0)letter(ic,k.charAt(0),s,x,y);
        else if(".,!?;:".contains(k)){if(kv.shift==1&&kv.deva&&kv.page==KeyView.LETTERS){kv.shift=0;kv.invalidate();}if(sp1&&before(1).equals(" ")){ic.beginBatchEdit();ic.deleteSurroundingText(1,0);ic.commitText(s,1);ic.endBatchEdit();forget();}else end(ic,s);}
        else{ic.commitText(s,1);if(!k.equals("'"))forget();}
        if(kv.shift==1){kv.shift=0;kv.invalidate();}}}
  private void page(int p){kv.page=p;kv.build();if(p==KeyView.LETTERS)lang.mid=kv.middles();}
  private void letter(InputConnection ic,char c,String s,float x,float y){String w=quiet?"":word();if(w.isEmpty()||synced(w)==null){taps.clear();if(w.isEmpty()&&cut.size()>1)cut.keySet().removeIf(i->i>0);}
    if(w.length()==taps.size()){Lang.Tap was=cut.remove(taps.size()),now=new Lang.Tap(c,x,y);
      // Rubbed out and replaced by a letter next to it: the first touch was meant for this one.
      if(was!=null&&was.c!=c&&mayLearn()&&cf.on(Sw.TOUCH)){float[] m=lang.mid[c-'a'];if(m!=null&&Math.hypot(was.x-m[0],was.y-m[1])<1.3){learn.slip(was.c-'a',c-'a');touch(was,c-'a');}}taps.add(now);}
    if(mayLearn()&&cf.on(Sw.HEAT))learn.count(c-'a');ic.commitText(s,1);}
  /** One backspace right after an autocorrection brings back what was typed, and the word is left alone from then on. */
  private boolean undo(InputConnection ic){String[] l=last;last=null;if(l==null)return false;String now=l[1]+l[2];if(!before(now.length()).equals(now))return false;ic.beginBatchEdit();ic.deleteSurroundingText(now.length(),0);ic.commitText(l[0]+l[2],1);ic.endBatchEdit();if(l.length>3){noCut=Cuts.key(l[0]);return true;}kept.add(l[0].toLowerCase(Locale.ENGLISH));done(l[0],null,Learn.KNOWN);return true;}
  private void rub(InputConnection ic){if(!quiet&&!taps.isEmpty()){if(synced(word())!=null){int i=taps.size()-1;cut.put(i,taps.remove(i));}else forget();}sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL);}
  @Override public void repeatBack(){if(query!=null){if(!query.isEmpty())query=query.substring(0,query.offsetByCodePoints(query.length(),-1));search();return;}InputConnection ic=getCurrentInputConnection();if(ic!=null)rub(ic);}
  @Override public void digit(String s){hush();if(query==null&&swiped()&&getCurrentInputConnection()!=null)getCurrentInputConnection().commitText(" ",1);gl=null;forget();put(s);joins();}
  @Override public void cursor(int n){hush();if(query!=null)return;forget();last=null;gl=null;for(int i=0;i<Math.abs(n);i++){if(n<0?before(1).isEmpty():after())return;sendDownUpKeyEvents(n<0?KeyEvent.KEYCODE_DPAD_LEFT:KeyEvent.KEYCODE_DPAD_RIGHT);}}
  private boolean after(){InputConnection ic=getCurrentInputConnection();CharSequence c=ic==null?null:ic.getTextAfterCursor(1,0);return c==null||c.length()==0;}
  @Override public void pick(){getSystemService(InputMethodManager.class).showInputMethodPicker();}
  @Override public void settings(){go(new Intent(this,MainActivity.class));}
  @Override public int[] next(){if(pass)return null;String b=query!=null?query:before(1);return lang.next(b.isEmpty()?' ':b.charAt(b.length()-1));}
  @Override public float[][] touch(){return cf.on(Sw.TOUCH)?learn.shift():null;}
}
