package com.rang.keyboard;
import android.content.*;import android.os.*;import android.security.keystore.*;import android.util.Base64;
import org.json.*;
import java.io.*;import java.net.*;import java.nio.charset.StandardCharsets;import java.security.*;import java.util.*;import javax.crypto.*;import javax.crypto.spec.GCMParameterSpec;
/** Has one message rewritten online, when you tap a rewrite button. It sends that message to Groq with your own key, or with the one Rang was built with, and nothing about you, the app you are in or anything else you type.
 *  Nothing is sent without that tap, and with Rang's key nothing at all until you have read where it goes. Besides this, only Updater uses the internet. */
final class Writer {
  static final String KEYS="https://console.groq.com/keys",DATA="https://console.groq.com/docs/your-data";
  /** Tests put their own server here. */static String home="https://api.groq.com/openai/v1";
  /** The second one is asked when the first has reached its limit, or is gone. */
  private static final String[] MODELS={"openai/gpt-oss-120b","openai/gpt-oss-20b"};
  interface Out{/** text: the new message, or null and then why. key: the key is the problem. */void done(String text,String why,boolean key);}
  private static final Handler H=new Handler(Looper.getMainLooper());
  /** Changes with every question, so a late answer is dropped. */private static volatile int turn;private static volatile HttpURLConnection live;

  /* ---- asking. Call these from the main thread, and the answer comes there too ---- */
  static void ask(Context x,Rewrite.Tone t,String text,String before,Out out){stop();final int n=turn;Context c=x.getApplicationContext();new Thread(()->{Said s=new Said();try{s=say(n,key(c),!has(c),t,text,before);}catch(IOException e){s.why=cause(e);}catch(GeneralSecurityException|RuntimeException e){s.why="Rang can't read your key any more. Add it again.";s.key=true;}catch(JSONException e){s.why="Groq sent an answer that Rang doesn't understand. Try again.";}
      final Said r=s;H.post(()->{if(n==turn)out.done(r.text,r.why,r.key);});},"writer").start();}
  /** Hangs up, if something is still being asked. */
  static void stop(){turn++;HttpURLConnection h=live;live=null;if(h!=null)new Thread(h::disconnect,"writer stop").start();}
  /** Asks Groq whether it knows this key, and keeps it if so. Sends nothing else. */
  static void add(Context x,String k,Out out){stop();final int n=turn;Context c=x.getApplicationContext();new Thread(()->{String why=null;boolean bad=false;try{HttpURLConnection h=open("/models",k.trim());int code;try{code=h.getResponseCode();}finally{h.disconnect();}if(code==200)keep(c,k.trim());else{bad=code==401;why=bad?"Groq doesn't know this key. Copy it again, or make a new one.":why(code,0,false);}}catch(IOException e){why=cause(e);}catch(GeneralSecurityException|RuntimeException e){why="This phone couldn't lock the key away, so it wasn't kept.";}
      final String w=why;final boolean b=bad;H.post(()->{if(n==turn)out.done(w==null?"":null,w,b);});},"writer key").start();}

  private static final class Said{String text,why;boolean key;}
  private static Said say(int n,String key,boolean ours,Rewrite.Tone t,String text,String before)throws IOException,JSONException{Said s=new Said();JSONArray l=new JSONArray();for(String[] m:Rewrite.talk(t,text,before))l.put(new JSONObject().put("role",m[0]).put("content",m[1]));
    for(int i=0;i<MODELS.length;i++){byte[] b=new JSONObject().put("model",MODELS[i]).put("messages",l).put("temperature",before==null?.7:1).put("reasoning_effort","low").put("include_reasoning",false).put("max_completion_tokens",Rewrite.room(text)).toString().getBytes(StandardCharsets.UTF_8);
      HttpURLConnection h=open("/chat/completions",key);live=h;try{if(n!=turn)throw new IOException("stopped");h.setDoOutput(true);h.setRequestProperty("Content-Type","application/json");try(OutputStream o=h.getOutputStream()){o.write(b);}int code=h.getResponseCode();
        if(code==200){JSONObject a;try(InputStream in=h.getInputStream()){a=new JSONObject(News.text(in,1<<20)).getJSONArray("choices").getJSONObject(0);}JSONObject m=a.getJSONObject("message");String r=m.isNull("content")?"":Rewrite.clean(m.getString("content"),text);if(r.isEmpty()||"length".equals(a.optString("finish_reason")))s.why="Groq didn't finish the message. Try again.";else s.text=r;return s;}
        String e="";try(InputStream in=h.getErrorStream()){if(in!=null)e=News.text(in,1<<16);}catch(IOException x){}boolean gone=code==404||e.contains("model_decommissioned")||e.contains("model_not_found");s.key=code==401||code==429&&ours;s.why=gone?"Groq no longer has the AI model that Rang asks for. Look for an update to Rang.":why(code,wait(h.getHeaderField("retry-after")),ours);if(!gone&&code!=429)return s;
      }finally{if(live==h)live=null;h.disconnect();}}return s;}
  private static HttpURLConnection open(String path,String key)throws IOException{HttpURLConnection h=(HttpURLConnection)new URL(home+path).openConnection();h.setConnectTimeout(10000);h.setReadTimeout(30000);h.setInstanceFollowRedirects(false);h.setUseCaches(false);h.setRequestProperty("User-Agent","Rang-Keyboard");h.setRequestProperty("Authorization","Bearer "+key);return h;}
  private static long wait(String s){try{return s==null?0:(long)Math.ceil(Double.parseDouble(s.trim()));}catch(NumberFormatException e){return 0;}}
  private static String why(int code,long wait,boolean ours){switch(code){case 401:return ours?"Rang's key for Groq has stopped working. Look for an update to Rang, or add a free key of your own.":"Groq doesn't accept your key any more. Add a new one.";case 403:return"Groq refused this. Its service may not be open where you are, or to your account.";case 413:return"This message is too long for Groq's free plan.";case 429:return ours?"Everyone who uses Rang shares one free limit, and it is used up for now. Try again "+Rewrite.in(wait)+", or add a free key of your own.":"You have reached Groq's free limit. Try again "+Rewrite.in(wait)+".";default:return code>=498?"Groq is too busy right now. Try again in a moment.":"Groq didn't accept this (error "+code+"). Try again later.";}}
  private static String cause(IOException e){return e instanceof SocketTimeoutException?"Groq took too long to answer. Try again.":"Rang can't reach Groq. Check your internet and try again.";}

  /* ---- the key Rang was built with. The release workflow takes it from a GitHub secret, and android/build.sh puts it in the app. It is written backwards so that programs that search files for keys
   *  miss it, but anyone who takes the app apart can still read it. So it may only be a key on Groq's free plan, which can be replaced at any time. ---- */
  /** Null until looked for, and empty when there is none. Tests put their own here. */static String built;
  private static String built(Context c){if(built==null){String s="";try(InputStream in=c.getAssets().open("groq")){s=new StringBuilder(new String(Base64.decode(News.text(in,1000).trim(),0),StandardCharsets.UTF_8)).reverse().toString();}catch(IOException|RuntimeException e){}built=Rewrite.key(s)?s:"";}return built;}
  /** Rang came with a key. */
  static boolean stocked(Context c){return !built(c).isEmpty();}
  /** There is a key, yours or Rang's. */
  static boolean ready(Context c){return has(c)||stocked(c);}
  /** You have read that Rang's key sends your message to Groq. */
  static boolean told(Context c){return has(c)||sp(c).getBoolean("told",false);}
  static void tell(Context c){sp(c).edit().putBoolean("told",true).apply();}

  /* ---- your own key, which goes before Rang's. It is locked with a key that never leaves the phone's own key store, and never goes into a backup ---- */
  private static final String LOCK="rang.writer";
  private static SharedPreferences sp(Context c){return c.getSharedPreferences("writer",0);}
  /** You have added your own. */
  static boolean has(Context c){return sp(c).contains("key");}
  /** The last letters, to tell one key from another. */
  static String end(Context c){return sp(c).getString("end","");}
  static void forget(Context c){stop();sp(c).edit().clear().apply();try{KeyStore s=KeyStore.getInstance("AndroidKeyStore");s.load(null);s.deleteEntry(LOCK);}catch(GeneralSecurityException|IOException|RuntimeException e){}}
  private static void keep(Context c,String k)throws GeneralSecurityException,IOException{Cipher x=Cipher.getInstance("AES/GCM/NoPadding");x.init(Cipher.ENCRYPT_MODE,lock(true));byte[] b=x.doFinal(k.getBytes(StandardCharsets.UTF_8));sp(c).edit().putString("iv",Base64.encodeToString(x.getIV(),Base64.NO_WRAP)).putString("key",Base64.encodeToString(b,Base64.NO_WRAP)).putString("end",k.substring(k.length()-4)).commit();}
  private static String key(Context c)throws GeneralSecurityException,IOException{if(!has(c)&&stocked(c))return built(c);SharedPreferences p=sp(c);Key l=lock(false);if(l==null||!has(c))throw new KeyException("none");Cipher x=Cipher.getInstance("AES/GCM/NoPadding");x.init(Cipher.DECRYPT_MODE,l,new GCMParameterSpec(128,Base64.decode(p.getString("iv",""),0)));return new String(x.doFinal(Base64.decode(p.getString("key",""),0)),StandardCharsets.UTF_8);}
  private static Key lock(boolean make)throws GeneralSecurityException,IOException{KeyStore s=KeyStore.getInstance("AndroidKeyStore");s.load(null);Key k=s.getKey(LOCK,null);if(k!=null||!make)return k;KeyGenerator g=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");g.init(new KeyGenParameterSpec.Builder(LOCK,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());return g.generateKey();}
}
