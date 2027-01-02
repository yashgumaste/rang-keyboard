package com.rang.keyboard;
import android.os.Build;import android.service.textservice.SpellCheckerService;import android.view.textservice.*;
import com.rang.keyboard.Conf.Sw;
import java.util.*;
/** Android's spell checker, when you choose Rang for it: text boxes ask it about what you wrote and underline the answers themselves. */
public final class Speller extends SpellCheckerService {
  @Override public Session createSession(){return new Look();}
  private final class Look extends Session {
    @Override public void onCreate(){}
    @Override public SuggestionsInfo onGetSuggestions(TextInfo t,int most){SentenceSuggestionsInfo s=look(t,most);return s.getSuggestionsCount()>0?s.getSuggestionsInfoAt(0):new SuggestionsInfo(0,null);}
    @Override public SentenceSuggestionsInfo[] onGetSentenceSuggestionsMultiple(TextInfo[] t,int most){SentenceSuggestionsInfo[] o=new SentenceSuggestionsInfo[t.length];for(int i=0;i<t.length;i++)o[i]=look(t[i],most);return o;}
    private SentenceSuggestionsInfo look(TextInfo t,int most){String s=t.getText();List<Proof.Issue> l=s==null||s.isEmpty()||s.length()>Proofs.MOST||!Sw.PROOF.on(Conf.sp(Speller.this))?new ArrayList<>():Proofs.get(Speller.this).wait(s,8000);
      l.removeIf(i->i.asks()||i.fixes.isEmpty()||i.fixes.get(0).trim().isEmpty());int n=l.size();SuggestionsInfo[] o=new SuggestionsInfo[n];int[] at=new int[n],len=new int[n];
      for(int i=0;i<n;i++){Proof.Issue p=l.get(i);List<String> f=p.fixes.subList(0,Math.min(p.fixes.size(),Math.max(1,most)));o[i]=new SuggestionsInfo(attrs(p),f.toArray(new String[0]),t.getCookie(),t.getSequence());at[i]=p.start;len[i]=p.end-p.start;}return new SentenceSuggestionsInfo(o,at,len);}
    /** From Android 12 grammar has an underline of its own, if the text box knows it. */
    private int attrs(Proof.Issue p){int good=SuggestionsInfo.RESULT_ATTR_HAS_RECOMMENDED_SUGGESTIONS;if(Build.VERSION.SDK_INT>=31&&!p.kind.equals(Proof.SPELLING)&&(getSupportedAttributes()&SuggestionsInfo.RESULT_ATTR_LOOKS_LIKE_GRAMMAR_ERROR)!=0)return good|SuggestionsInfo.RESULT_ATTR_LOOKS_LIKE_GRAMMAR_ERROR;return good|SuggestionsInfo.RESULT_ATTR_LOOKS_LIKE_TYPO;}
  }
}
