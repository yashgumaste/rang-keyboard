package com.rang.keyboard;
/** Which version counts as newer. */
public class UpdateTest {
  static void is(boolean want,String a,String b){if(News.newer(a,b)!=want)throw new AssertionError(a+" newer than "+b+" should be "+want);}
  public static void main(String[] x){is(true,"3.0","2.1");is(true,"3.10","3.9");is(true,"3.0.1","3.0");is(true,"3.0","3.0-test2");is(true,"3.0","2.1-test1");
    is(false,"3.0","3.0");is(false,"2.0","3.0-test1");is(false,"3.0","3.0.0");is(false,"3.9","3.10");is(false,"2.0","2.1");System.out.println("versions passed");}
}
