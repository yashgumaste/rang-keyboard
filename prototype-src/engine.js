/* Zone engine: every key is a site with a "reach". A touch belongs to the key with the
   smallest (distance² − reach²), which carves the pad into gap-free cells (a power diagram). */
const FREQ={a:8.25,b:1.6,c:2.95,d:3.66,e:12.05,f:2.23,g:2.16,h:5.06,i:7.34,j:.22,k:.88,l:4.15,m:2.54,n:7.04,o:7.96,p:2.02,q:.09,r:6.02,s:6.32,t:9.18,u:2.91,v:1.05,w:1.98,x:.19,y:2.07,z:.08};
const PAGES={abc:['qwertyuiop','asdfghjkl','zxcvbnm'],sym:['1234567890','@#₹_&-+()/','*"\':;!?'],alt:['~`|•√π÷×§∆','£¢€¥^°={}\\','%©®™✓[]']};
const norm=c=>FREQ[c]?Math.sqrt(FREQ[c]/12.05):.5;           // 0 rare … 1 = e
const grow=(c,s)=>FREQ[c]?1+s*.6*(norm(c)-.5):1;             // q .75 … e 1.3 at full strength
// next: 26 digits 0-9, how likely each letter is after the last one typed
function sites(W,H,{page='abc',strength=.7,vary=true,next=null}={}){
  const u=W/10,h=H/3,out=[];
  PAGES[page].forEach((row,r)=>{
    const cs=[...row],n=cs.length,side=r==2?1.5:n==10?0:vary?.22:.5,span=10-2*side;
    const g=cs.map(c=>vary?grow(c,strength):1),k=span/g.reduce((a,b)=>a+b,0);
    const y=h*(r+.5);
    if(r==2)out.push({k:'shift',x:.75*u,y,hw:.75*u,a:.6*u});
    let x=side*u;
    cs.forEach((c,i)=>{const w=g[i]*k*u;let a=vary?w/2:u/2*grow(c,strength);
      if(next&&FREQ[c])a*=1+strength*.26*(next[c.charCodeAt(0)-97]/9-.33);
      out.push({k:c,x:x+w/2,y,hw:w/2,a});x+=w});
    if(r==2)out.push({k:'back',x:W-.75*u,y,hw:.75*u,a:.6*u});
  });
  out.W=W;out.H=H;out.m=(u/h)**2;return out;                  // m: vertical stretch so cells stay hexagonal
}
const hit=(S,x,y)=>{let b,m=1e9;for(const s of S){const d=(x-s.x)**2+S.m*(y-s.y)**2-s.a*s.a;if(d<m){m=d;b=s}}return b};
function cell(S,s,gap=0,cap=9){
  const l=Math.max(gap,s.x-s.hw*cap+gap),r=Math.min(S.W-gap,s.x+s.hw*cap-gap);
  const v=cap<9?S.H*.215:S.H,t=Math.max(gap,s.y-v),b=Math.min(S.H-gap,s.y+v);
  let P=[[l,t],[r,t],[r,b],[l,b]];
  for(const o of S){if(o===s||Math.abs(o.y-s.y)>S.H*.4)continue;
    let nx=2*(o.x-s.x),ny=2*S.m*(o.y-s.y),c=o.x**2-s.x**2+S.m*(o.y**2-s.y**2)+s.a**2-o.a**2;
    const L=Math.hypot(nx,ny);nx/=L;ny/=L;c=c/L-gap;
    const Q=[];P.forEach((p,i)=>{const q=P[(i+1)%P.length],dp=nx*p[0]+ny*p[1]-c,dq=nx*q[0]+ny*q[1]-c;
      if(dp<=0)Q.push(p);if(dp*dq<0){const t=dp/(dp-dq);Q.push([p[0]+t*(q[0]-p[0]),p[1]+t*(q[1]-p[1])])}});P=Q;}
  return P.filter((p,i)=>{const q=P[(i+1)%P.length];return Math.hypot(p[0]-q[0],p[1]-q[1])>.6});
}
function soft(P,r){ // rounded polygon path
  let d='';P.forEach((p,i)=>{const a=P[(i+P.length-1)%P.length],b=P[(i+1)%P.length];
    const e=(q)=>{const L=Math.hypot(q[0]-p[0],q[1]-p[1]),t=Math.min(r,L/2)/L;return[p[0]+t*(q[0]-p[0]),p[1]+t*(q[1]-p[1])]};
    const s=e(a),f=e(b);d+=(i?'L':'M')+s.map(v=>v.toFixed(1))+'Q'+p.map(v=>v.toFixed(1))+' '+f.map(v=>v.toFixed(1))});return d+'Z';
}
