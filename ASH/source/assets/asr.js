async function decode(lang,pcm,get){
const [w,a,v]=await Promise.all(['tinyasr.wasm',lang=='hi'?'hi-mr-ur.tzf':'en-ru-uk.tzf','silero_vad.onnx'].map(get))
const x=(await WebAssembly.instantiate(w,{env:{now:()=>performance.now()/1000}})).instance.exports
const mem=()=>new Uint8Array(x.memory.buffer),put=b=>{let p=x.tinyasr_alloc(b.length);mem().set(b,p);return p},str=p=>new TextDecoder().decode(mem().slice(p,mem().indexOf(0,p)))
let e=x.tinyasr_alloc(512),m=x.tinyasr_load(put(a),a.length,put(v),v.length,e,512)
if(!m)throw Error(str(e))
let f=x.tinyasr_file_new(m,put(new TextEncoder().encode(lang+'\0')),1,e,512)
if(!f)throw Error(str(e))
let samples=Float32Array.from(new Int16Array(pcm),s=>s/32768)
x.tinyasr_file_push(f,put(new Uint8Array(samples.buffer)),samples.length)
x.tinyasr_file_finish(f)
let result=[],p
while(p=x.tinyasr_file_next(f))result.push(...JSON.parse(str(p)))
return result.map(t=>t.text).join(' ').replace(/ +([.,!?])/g,'$1').trim()
}
