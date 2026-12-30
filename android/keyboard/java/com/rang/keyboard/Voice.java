package com.rang.keyboard;
import android.Manifest;import android.content.*;import android.content.pm.PackageManager;import android.os.*;import android.speech.*;
import java.util.*;
/** Listens through the phone's own speech service, such as Google's. Rang sends the speech nowhere itself, but that service may use the internet. */
final class Voice implements RecognitionListener {
  interface Out{/** What has been heard so far in this stretch. sure: it won't change any more. */void heard(String s,boolean sure);void level(float v);/** Listening is over. why is a message for the user, or null. */void over(String why);}
  static boolean possible(Context c){return SpeechRecognizer.isRecognitionAvailable(c);}
  static boolean allowed(Context c){return c.checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED;}
  private final Context c;private final Out out;private final Intent ask;private SpeechRecognizer r;private boolean over,ending;private final Handler h=new Handler(Looper.getMainLooper());

  /** lang is a language tag such as mr-IN. local: keep speech on the phone if the speech service can. */
  Voice(Context c,String lang,boolean local,Out out){this.c=c;this.out=out;ask=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM).putExtra(RecognizerIntent.EXTRA_LANGUAGE,lang).putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS,true).putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE,c.getPackageName()).putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,local);listen();}
  private void listen(){try{if(r==null){r=SpeechRecognizer.createSpeechRecognizer(c);r.setRecognitionListener(this);}r.startListening(ask);}catch(RuntimeException e){finish("Voice typing could not start");}}
  /** Stop listening, and wait a moment for the last words. */
  void end(){if(over||ending)return;ending=true;try{r.stopListening();}catch(RuntimeException e){finish(null);return;}h.postDelayed(()->finish(null),2500);}
  /** Stop at once. Nothing more is reported. */
  void drop(){over=true;h.removeCallbacksAndMessages(null);if(r!=null){try{r.cancel();r.destroy();}catch(RuntimeException e){}r=null;}}
  private void finish(String why){if(over)return;drop();out.over(why);}
  private static String best(Bundle b){ArrayList<String> l=b==null?null:b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);return l==null||l.isEmpty()||l.get(0)==null?"":l.get(0).trim();}

  @Override public void onPartialResults(Bundle b){String s=best(b);if(over||s.isEmpty())return;out.heard(s,false);}
  /** The service stops at each pause, so start again until the user is done or stays quiet. */
  @Override public void onResults(Bundle b){if(over)return;String s=best(b);if(!s.isEmpty())out.heard(s,true);if(ending||s.isEmpty())finish(null);else h.postDelayed(()->{if(over)return;if(ending)finish(null);else listen();},60);}
  @Override public void onRmsChanged(float v){if(!over)out.level(Math.max(0,Math.min(1,(v+1)/11)));}
  @Override public void onError(int e){if(over)return;String why=null;if(!ending)switch(e){case SpeechRecognizer.ERROR_NETWORK:case SpeechRecognizer.ERROR_NETWORK_TIMEOUT:case SpeechRecognizer.ERROR_SERVER:why="The phone's speech service needs the internet";break;
      case SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS:why="The microphone isn't allowed";break;case SpeechRecognizer.ERROR_AUDIO:why="The microphone is busy";break;case 12:case 13:why="Your phone's speech service doesn't have this language";break;case SpeechRecognizer.ERROR_NO_MATCH:case SpeechRecognizer.ERROR_SPEECH_TIMEOUT:break;default:why="Voice typing stopped, try again";}finish(why);}
  @Override public void onReadyForSpeech(Bundle b){}@Override public void onBeginningOfSpeech(){}@Override public void onBufferReceived(byte[] b){}@Override public void onEndOfSpeech(){}@Override public void onEvent(int t,Bundle b){}
}
