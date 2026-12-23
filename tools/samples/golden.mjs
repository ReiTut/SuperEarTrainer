// Independent music-theory answers from the "tonal" library, for all 12 roots.
import {Note,Interval,Chord,Scale} from 'tonal';import fs from 'fs';
const roots=['C','C#','Db','D','D#','Eb','E','F','F#','Gb','G','G#','Ab','A','A#','Bb','B'];const L=[];
for(const i of ['2m','2M','3m','3M','4P','4A','5P','6m','6M','7m','7M','8P','9m','9M','10m','10M','11P','11A','12P','13m','13M'])for(const r of roots)L.push(['I',i,r,Interval.semitones(i),Note.transpose(r,i)].join('|'));
for(const c of ['M','m','dim','aug','sus2','sus4','maj7','7','m7','m7b5','dim7','mMaj7','maj9','9','m9','7b9','7#9','7#11','13'])for(const r of roots){const x=Chord.getChord(c,r);if(x.empty)throw c;L.push(['C',c,r,x.intervals.map(i=>Interval.semitones(i)).join(' '),x.notes.join(' ')].join('|'))}
for(const s of ['major','minor','major pentatonic','minor pentatonic','harmonic minor','minor blues','dorian','phrygian','lydian','mixolydian','locrian','melodic minor','altered','lydian dominant','whole tone','half-whole diminished','diminished','phrygian dominant'])for(const r of roots){const x=Scale.get(r+' '+s);if(x.empty)throw s;L.push(['S',s,r,x.intervals.map(i=>Interval.semitones(i)).join(' '),x.notes.join(' ')].join('|'))}
fs.writeFileSync('theory.txt',L.join('\n')+'\n');console.log(L.length);console.log(L.filter(l=>l.split('|')[2]=='C').join('\n'))
