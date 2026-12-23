import {track,med,hz,yin,partial,cents} from './lib.mjs';import fs from 'fs';
const inst=process.argv[2];let w=[0,0,0,0],bad=0;
for(let m=40;m<=84;m++){const b=fs.readFileSync(`out/${inst}/${m}.wav`),n=(b.length-44)/2,x=new Float32Array(n);for(let i=0;i<n;i++)x[i]=b.readInt16LE(44+2*i)/32768;const sr=b.readUInt32LE(24);
 const T=[];for(let t=.06;t<1.5;t+=.16)T.push(t);
 const a=track(x,sr,m,T,'mpm',4096),oct=a.filter(v=>Math.abs(v)<100),A=med(oct),ys=T.map(t=>cents(yin(x,Math.round(t*sr),2048,sr),m)),Y=med(ys),yo=ys.filter(v=>Math.abs(v)<100).length/ys.length,P=partial(x,sr,hz(m)),dr=Math.max(...oct.map(v=>Math.abs(v-A)));
 [A,Y,P,dr].forEach((v,i)=>w[i]=Math.max(w[i],Math.abs(v)));const f=Math.abs(A)>2||Math.abs(Y)>3||Math.abs(P)>(m<50?8:5)||yo<.9||dr>7;if(f)bad++;
 if(f)console.log(inst,m,'mpm',A.toFixed(2),'yin',Y.toFixed(2),'fund',P.toFixed(2),'drift',dr.toFixed(1),'octaveOK',yo.toFixed(2))}
console.log(inst,'WORST mpm/yin/fund/drift',w.map(v=>v.toFixed(2)).join(' '),'flagged',bad);
