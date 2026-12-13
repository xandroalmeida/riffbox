'use strict';
const el=id=>document.getElementById(id);
const pad=n=>String(n).padStart(2,'0');
const audio=el('audio');
let sound=0, pedal=3;
function selectButtons(group,index) {
    [...el(group).children].forEach((b,i)=>b.setAttribute('aria-pressed',i===index?'true':'false'));
}
function playback(){
    const playing=!audio.paused;
    el('play').classList.toggle('playing',playing);
    el('play').setAttribute('aria-label',playing?'Pausar trecho':'Reproduzir trecho');
}
function clock(){
    const t=audio.currentTime;
    el('timer').textContent='0:'+pad(Math.floor(t))+' / 0:08';
    el('progress').style.width=Math.min(100,t/8*100)+'%';
}
function play(){
    el('error').hidden=true;
    audio.play().catch(err=>{if(err.name!=='AbortError')el('error').hidden=false;});
}
function choose(i){
    const resume=!audio.paused;
    sound=(i+setups.length)%setups.length;
    const [title,desc,path]=setups[sound];
    audio.src='audio/'+(sound+1)+'.wav';
    el('file').href=audio.src;
    el('bank').textContent='SETUP '+pad(sound+1)+' / 08';
    el('sound').textContent=title;
    el('about').textContent=desc;
    el('path').textContent=path?path.split(' ').join(' → '):'Todos desligados';
    el('error').hidden=true;
    selectButtons('sounds',sound);
    clock();
    if(resume)play();
}
audio.volume=.5;
for(const event of ['play','pause','ended']) audio.addEventListener(event,playback);
audio.addEventListener('timeupdate',clock);
el('play').onclick=()=>audio.paused?play():audio.pause();
el('next').onclick=()=>choose(sound+1);
el('back').onclick=()=>choose(sound-1);
setups.forEach(([name],i)=>{
    const b=document.createElement('button');
    b.className='key';b.textContent=name;b.onclick=()=>choose(i);
    el('sounds').append(b);
});
choose(0);

function show(i){
    pedal=(i+modulos.length)%modulos.length;
    const m=modulos[pedal];
    el('pedal').src='img/'+m.id+'.webp';
    el('pedal').alt=m.nome+' ligado';
    el('type').textContent=pad(pedal+1)+' / 14  ·  '+m.tipo;
    el('model').textContent=m.nome;
    el('tone').textContent=m.som;
    el('knobs').replaceChildren();
    for(const [key,val] of m.controles){
        const dt=document.createElement('dt'),dd=document.createElement('dd');
        dt.textContent=key;dd.textContent=val+'.';el('knobs').append(dt,dd);
    }
    el('tip').textContent=m.dica;
    selectButtons('modules',pedal);
}
modulos.forEach((m,i)=>{
    const b=document.createElement('button'),img=document.createElement('img');
    b.setAttribute('aria-label',m.nome+' · '+m.tipo);b.title=m.nome;
    img.src='img/'+m.id+'.webp';img.loading='lazy';img.alt='';
    b.append(img,m.sigla);b.onclick=()=>show(i);
    el('modules').append(b);
});
el('prevPedal').onclick=()=>show(pedal-1);
el('nextPedal').onclick=()=>show(pedal+1);
let start=null;
el('stage').addEventListener('pointerdown',e=>{
    if(!e.target.closest('button'))start=e.clientX;
});
el('stage').addEventListener('pointercancel',()=>start=null);
el('stage').addEventListener('pointerup',e=>{
    if(start!==null && Math.abs(e.clientX-start)>36)show(pedal+Math.sign(start-e.clientX));
    start=null;
});
show(3);

// Standard tuning, sixth to first string. This demo never requests microphone access.
const strings=[['E2','Mi',40],['A2','Lá',45],['D3','Ré',50],['G3','Sol',55],['B3','Si',59],['E4','Mi',64]];
let stringIndex=0;
function tune(){
    const [name,label,midi]=strings[stringIndex];
    const cents=el('deviation').valueAsNumber;
    const hz=440*2**((midi-69+cents/100)/12);
    const tuned=Math.abs(cents)<=3;
    const action=tuned?'Afinada':cents<0?'Aperte':'Solte';
    const text=(cents>0?'+':'')+cents+(Math.abs(cents)===1?' cent':' cents');
    el('needle').setAttribute('transform','rotate('+cents+' 170 164)');
    el('pitch').textContent=name;
    el('pitch').classList.toggle('tuned',tuned);
    el('frequency').textContent=label+' · '+hz.toFixed(1).replace('.',',')+' Hz';
    el('direction').textContent=text+' · '+action;
    el('deviation').setAttribute('aria-valuetext',text+', '+action);
    selectButtons('strings',stringIndex);
}
strings.forEach(([name,label],i)=>{
    const button=document.createElement('button');
    button.className='key';
    button.textContent=name;
    button.setAttribute('aria-label',(6-i)+'ª corda, '+label+' '+name);
    button.onclick=()=>{stringIndex=i;tune();};
    el('strings').append(button);
});
el('deviation').oninput=tune;
tune();
