const fs=require('fs');eval(fs.readFileSync('engine.js','utf8').replace(/\bconst /g,'var ')+';Object.assign(globalThis,{sites,hit,cell,FREQ})');
const {bi,words}=JSON.parse(fs.readFileSync('lang.json'));
const W=68,H=68*(162/390); // mm: 68 mm wide pad, 54/390 rows
let seed=7;const rnd=()=>(seed=(seed*1664525+1013904223)>>>0)/2**32,g=()=>Math.sqrt(-2*Math.log(rnd()+1e-12))*Math.cos(6.2831853*rnd());
const nx=p=>[...bi.slice(26*p,26*p+26)].map(Number);
const cum=[];let t=0;words.forEach((w,i)=>{t+=1/(i+2.7);cum.push(t)});
const pick=()=>{const r=rnd()*t;let a=0,b=cum.length-1;while(a<b){const m=a+b>>1;cum[m]<r?a=m+1:b=m}return words[a].replace(/'/g,'')};
for(const sg of [1.4,1.8,2.2]){
 const run=(vary,s,dyn)=>{seed=7;const cache=[];for(let p=0;p<27;p++)cache[p]=sites(W,H,{strength:s,vary,next:dyn?nx(p):null});
  let e=0,n=0;for(let q=0;q<60000;q++){let p=0;for(const c of pick()){const S=cache[p],k=S.find(z=>z.k==c);const h=hit(S,k.x+g()*sg,k.y+g()*sg);n++;if(h.k!=c)e++;p=c.charCodeAt(0)-96}}return (100*e/n).toFixed(1)};
 console.log('sigma',sg,'classic',run(false,0,0),'| hidden .7',run(false,.7,0),'dyn',run(false,.7,1),'| pebble .7',run(true,.7,0),'dyn',run(true,.7,1),'| s1 dyn',run(false,1,1),run(true,1,1));}
const S=sites(390,162,{strength:.7});console.log(S.filter(s=>'qezat'.includes(s.k)).map(s=>s.k+(2*s.hw).toFixed(0)).join(' '));
