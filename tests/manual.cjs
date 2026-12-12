// Update the illustrated sections of the musician's guide from the site data.
const fs=require('node:fs');
const vm=require('node:vm');
const {modulos,setups}=vm.runInNewContext(fs.readFileSync('docs/guia.js','utf8')+'\n;({modulos,setups})');
const original=fs.readFileSync('README.md','utf8');
let output=original;
function section(name,text){
  const start='<!-- '+name+' -->',end='<!-- /'+name+' -->';
  if(!output.includes(start)||!output.includes(end)) throw Error(name);
  output=output.slice(0,output.indexOf(start))+start+'\n\n'+text+'\n\n'+output.slice(output.indexOf(end));
}
section('setups',['| Setup | Quando usar | Efeitos ligados, na ordem em que você ouve |','| --- | --- | --- |',...setups.map(([name,desc,chain])=>{
  const path=chain?chain.split(' ').map(tag=>modulos.find(m=>m.sigla===tag).tipo.split(' e auto')[0]).join(' → '):'Todos desligados';
  return '| **'+name+'** | '+desc+' | '+path+' |';
})].join('\n'));
section('modulos',modulos.map((m,i)=>{
  const img='docs/img/'+m.id+'.webp';
  if(!fs.existsSync(img)) throw Error(img);
  return [
    '### '+String(i+1).padStart(2,'0')+' · '+m.nome+' — '+m.tipo,
    '<img align="right" width="155" alt="'+m.nome+' no Riffbox" src="'+img+'">',
    m.som,
    m.controles.map(([key,val])=>'- **'+key+'** '+val+'.').join('\n'),
    '**Experimente.** '+m.dica,
    '<br clear="all">'
  ].join('\n\n');
}).join('\n\n'));
if(process.argv.includes('--check')){
  if(original!==output) throw Error('Execute node tests/manual.cjs');
}else fs.writeFileSync('README.md',output);
