import {FLACDecoder} from '@wasm-audio-decoders/flac'; import {PitchDetector} from 'pitchy'; import pf from 'pitchfinder'; import fs from 'fs';
export const N=['C','C#','D','D#','E','F','F#','G','G#','A','A#','B'];
export const midiOf=n=>{const m=/^([A-G]#?)(\d)/.exec(n);return N.indexOf(m[1])+12*(+m[2]+1)};
export const hz=m=>440*2**((m-69)/12); export const cents=(f,m)=>1200*Math.log2(f/hz(m));
export async function load(p){const d=new FLACDecoder();await d.ready;const r=await d.decodeFile(new Uint8Array(fs.readFileSync(p)));d.free();
 const c=r.channelData,n=c[0].length,x=new Float32Array(n);for(const ch of c)for(let i=0;i<n;i++)x[i]+=ch[i]/c.length;return{x,sr:r.sampleRate}}
export const med=a=>{a=[...a].sort((p,q)=>p-q);return a[a.length>>1]};
export function onset(x){let pk=0;for(const v of x)pk=Math.max(pk,Math.abs(v));let i=0;while(Math.abs(x[i])<pk*.05)i++;return i}
// cents vs midi m at several times, by McLeod (pitchy) or YIN (pitchfinder)
export function track(x,sr,m,times,which='mpm',W=8192){const o=onset(x),det=which=='mpm'?PitchDetector.forFloat32Array(W):null,yin=which=='yin'?pf.YIN({sampleRate:sr,threshold:.1}):null;
 return times.map(t=>{const s=o+Math.round(t*sr),w=x.slice(s,s+W);if(w.length<W)return NaN;const f=det?det.findPitch(w,sr)[0]:yin(w);return f?cents(f,m):NaN})}
// Own YIN with a sane minimum lag (independent of the McLeod tuner). Searches +-4 semitones an octave wide around nothing: lag 20..W/2.
export function yin(x,s,W,sr){const M=W>>1,d=new Float64Array(M);let run=0,best=-1;const c=new Float64Array(M).fill(1);
 for(let t=1;t<M;t++){let a=0;for(let i=0;i<M;i++){const e=x[s+i]-x[s+i+t];a+=e*e}d[t]=a;run+=a;c[t]=a*t/run}
 for(let t=20;t<M-1;t++)if(c[t]<.12){while(t<M-2&&c[t+1]<c[t])t++;best=t;break}
 if(best<0){let mn=9;for(let t=20;t<M-1;t++)if(c[t]<mn){mn=c[t];best=t}}
 const a=d[best-1],b=d[best],e=d[best+1];return sr/(best+(a-e)/(2*(a-2*b+e)))}
export function partial(x,sr,f,from=.1,to=1.4){const W=Math.round(.256*sr),H=W>>3,ph=s=>{let a=0,b=0;for(let i=0;i<W;i++){const w=.5-.5*Math.cos(2*Math.PI*i/W),t=2*Math.PI*f*i/sr;a+=x[s+i]*w*Math.cos(t);b-=x[s+i]*w*Math.sin(t)}return Math.atan2(b,a)};
 const r=[];for(let s=Math.round(from*sr);s<to*sr;s+=Math.round(.08*sr)){let d=ph(s+H)-ph(s)-2*Math.PI*f*H/sr;d-=2*Math.PI*Math.round(d/2/Math.PI);r.push(1200*Math.log2(1+d*sr/(2*Math.PI*H*f)))}return med(r)}
