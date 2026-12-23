// Builds one exactly tuned mono WAV per semitone from the CC0 FreePats recordings.
import {load,midiOf,track,med,onset,partial,hz} from './lib.mjs';import fs from 'fs';import path from 'path';
const [,,inst,part]=process.argv;const OUT=32000,LEN=2.8,LO=40,HI=84;const dir='../dl/'+inst;
const files=fs.readdirSync(dir,{recursive:true}).filter(f=>f.endsWith('.flac')).map(f=>({f,m:midiOf(path.basename(f))})).filter(o=>o.m>=36&&o.m<=87&&!(inst=='grand'&&(o.m==69||o.m==39)));
const roots=[...new Set(files.map(o=>o.m))].sort((a,b)=>a-b);
const T=[];for(let t=.06;t<1.6;t+=.07)T.push(t);
const fold=c=>c-1200*Math.round(c/1200); // detector octave slips; the octave itself is checked in verify
fs.mkdirSync('out/'+inst,{recursive:true});
for(const root of roots.filter((_,i)=>i%4==part)){
 let best=null;
 for(const {f} of files.filter(o=>o.m==root)){const{x,sr}=await load(path.join(dir,f));const c=track(x,sr,root,T).filter(v=>!isNaN(v)).map(fold).filter(v=>Math.abs(v)<60);
  const md=med(c),sd=Math.sqrt(c.reduce((s,v)=>s+(v-md)**2,0)/c.length),inh=Math.abs(partial(x.subarray(onset(x)),sr,hz(root))-md),spread=sd+inh/3;if(!best||spread<best.spread)best={f,x,sr,md,spread,n:c.length}}
 const mine=[];for(let m=LO;m<=HI;m++){const near=roots.reduce((a,r)=>Math.abs(r-m)<Math.abs(a-m)?r:a);if(near==root)mine.push(m)}
 const {x,sr}=best,o=Math.max(0,onset(x)-Math.round(.004*sr));
 for(const m of mine){
  const step=sr/OUT*2**((m-root-best.md/100)/12),cut=Math.min(1,1/step)*.95,H=Math.ceil(32/cut),n=Math.round(LEN*OUT),y=new Float32Array(n);
  for(let i=0;i<n;i++){const p=o+i*step,b=Math.floor(p);let s=0;for(let k=b-H+1;k<=b+H;k++){if(k<0||k>=x.length)continue;const d=p-k,a=Math.PI*d*cut;s+=x[k]*cut*(d?Math.sin(a)/a:1)*(.5+.5*Math.cos(Math.PI*d/H))}y[i]=s}
  let e=0;for(let i=0;i<OUT;i++)e+=y[i]*y[i];let g=.12/Math.sqrt(e/OUT),pk=0;for(const v of y)pk=Math.max(pk,Math.abs(v));g=Math.min(g,.95/pk);
  const b=Buffer.alloc(44+n*2);b.write('RIFF');b.writeUInt32LE(36+n*2,4);b.write('WAVEfmt ',8);b.writeUInt32LE(16,16);b.writeUInt16LE(1,20);b.writeUInt16LE(1,22);b.writeUInt32LE(OUT,24);b.writeUInt32LE(OUT*2,28);b.writeUInt16LE(2,32);b.writeUInt16LE(16,34);b.write('data',36);b.writeUInt32LE(n*2,40);
  for(let i=0;i<n;i++){const fi=Math.min(1,i/64),fo=Math.min(1,(n-i)/(.15*OUT));b.writeInt16LE(Math.round(y[i]*g*fi*fo*32767),44+i*2)}
  fs.writeFileSync(`out/${inst}/${m}.wav`,b)}
 console.log(inst,root,path.basename(best.f),'was',best.md.toFixed(1),'spread',best.spread.toFixed(2),'->',mine.join(','))}
