/* Reads a 2-gram file of Google Books Ngrams (20200217) and prints "a b<TAB>count since 1970" where both words are in the
   list, in small letters. gcc -O2 -o sense sense.c; the list is one word a line, with 's 'm 're 'll 've 'd and a comma. For each file:
   curl https://storage.googleapis.com/books/ngrams/books/20200217/eng-fiction/2-000NN-of-00047.gz | gzip -dc | ./sense list
   Then add up the lines that are the same and keep those of 3000 or more. */
#define _GNU_SOURCE
#include <ctype.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <search.h>
int main(int c,char**v){hcreate(400000);FILE*f=fopen(v[1],"r");char w[300];while(fscanf(f,"%299s",w)==1){ENTRY e={strdup(w),(void*)1};hsearch(e,ENTER);}
 char*l=0;size_t n=0;while(getline(&l,&n,stdin)>0){char*t=strchr(l,'\t');if(!t)continue;*t=0;char*s=strchr(l,' ');if(!s||strchr(s+1,' '))continue;*s=0;char*a=l,*b=s+1;int st=!strcmp(a,"_START_");if(!st&&strchr(a,'_')||strchr(b,'_'))continue;
  if(!st)for(char*p=a;*p;p++)*p=tolower(*p);for(char*p=b;*p;p++)*p=tolower(*p);ENTRY e={st?"^":a,0};if(!st&&strcmp(a,",")&&!hsearch(e,FIND))continue;e.key=b;if(!hsearch(e,FIND))continue;
  long sum=0;char*p=t+1;while(p&&*p){int y=atoi(p);char*q=strchr(p,',');if(!q)break;if(y>=1970)sum+=atol(q+1);p=strchr(q,'\t');if(p)p++;}
  if(sum>=40)printf("%s %s\t%ld\n",st?"^":a,b,sum);}}
