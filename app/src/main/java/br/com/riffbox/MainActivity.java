package br.com.riffbox;

import android.Manifest;
import android.app.*;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.graphics.drawable.ColorDrawable;
import android.content.DialogInterface;
import br.com.riffbox.Rack.Part;
import android.media.*;
import android.os.*;
import android.text.InputFilter;
import android.view.*;
import android.widget.*;
import java.util.*;

import static br.com.riffbox.Patch.*;

public final class MainActivity extends Activity {
    static final int ORANGE=0xffffbb64, WHITE=0xfff6f0e8, MUTED=0xffb6b7b8, BLACK=0xff111213;
    Patch patch;
    int pos,bursts,channel,inID,outID;
    String title;
    boolean running,dirty,visible;
    SharedPreferences prefs;
    AudioManager manager;
    final int[] stats=new int[9];
    PedalView pedal;
    TextView setup,power,status,chain,volume,route;
    LinearLayout tiles;
    HorizontalScrollView scroll;
    SeekBar master;
    Rack meter;
    TunerDialog tuner;
    TunerInput tunerInput;
    final Handler handler=new Handler(Looper.getMainLooper());
    final Runnable persist=()->saveSession();
    final Runnable monitor=new Runnable(){
        @Override public void run(){
            if(!running) return;
            Native.stats(stats);
            if(stats[0]!=0){
                stopAudio();
                if(stats[0]==-10001){
                    dialog("Proteção de áudio").setMessage("O áudio foi desligado após um tom agudo contínuo. Retire os fones e abaixe o volume físico. Verifique os cabos e reduza o ganho antes de ligar novamente.")
                        .setPositiveButton("Entendi",null).show();
                }else message("Áudio interrompido. Confira a conexão e toque em Ligar.");
                return;
            }
            meter.signal(stats[6]);
            status.setText(String.format(Locale.ROOT,"%.1f kHz  /  %d fr",stats[1]/1000f,stats[3]));
            route.setText(stats[6]>970?"PICO!":stats[4]+stats[5]>0?"ÁUDIO !":"ÁUDIO");
            route.setTextColor(stats[6]>970?0xffff574c:ORANGE);
            handler.postDelayed(this,250);
        }
    };
    final AudioDeviceCallback devices=new AudioDeviceCallback(){
        @Override public void onAudioDevicesRemoved(AudioDeviceInfo[] list){
            for(AudioDeviceInfo d:list) if(running && (inID==d.getId() || outID==d.getId())){
                stopAudio();message("Interface desconectada. Áudio desligado.");break;
            }
        }
    };
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    void message(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    LinearLayout box(boolean vertical){
        LinearLayout l=new LinearLayout(this);l.setOrientation(vertical?LinearLayout.VERTICAL:LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);return l;
    }
    void add(LinearLayout l,View child,int w,int h,float weight){
        l.addView(child,new LinearLayout.LayoutParams(w>0?dp(w):w,h>0?dp(h):h,weight));
    }
    TextView text(String str,int color,int size){
        TextView t=new TextView(this);t.setText(str);t.setTextColor(color);t.setTextSize(size);
        t.setGravity(Gravity.CENTER);t.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        t.setSingleLine();t.setEllipsize(android.text.TextUtils.TruncateAt.END);
        return t;
    }
    void engraved(TextView t){
        t.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD));
        t.setLetterSpacing(.055f);
        t.setShadowLayer(1.2f,0,dp(1),0xdd050504);
    }
    void amber(TextView t){
        t.setTextColor(Rack.AMBER);t.setTypeface(Typeface.MONOSPACE);
        t.setShadowLayer(dp(4),0,0,0x99ff7600);
    }
    void ivory(TextView t){
        t.setBackground(new Rack(this,Part.IVORY));t.setTextColor(Rack.INK);
        t.setShadowLayer(1,0,1,0x9affffff);
    }
    TextView button(String name,int color,int size,View.OnClickListener click){
        TextView t=text(name,color,size);t.setOnClickListener(click);engraved(t);
        t.setBackground(new Rack(this,Part.KEY));t.setPadding(dp(4),0,dp(4),dp(3));
        return t;
    }
    void rackPanel(LinearLayout l,boolean screws){
        l.setBackground(new Rack(this,Part.PANEL,screws?pedal.art.hardware:null));
    }
    SeekBar slider(int value,java.util.function.IntConsumer change){
        SeekBar seek=new Rack.Fader(this);seek.setMax(1000);seek.setProgress(value);
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onStartTrackingTouch(SeekBar s){}
            public void onStopTrackingTouch(SeekBar s){}
            public void onProgressChanged(SeekBar s,int v,boolean fromUser){s.invalidate();if(fromUser) change.accept(v);}
        });return seek;
    }
    @Override protected void onCreate(Bundle state){
        super.onCreate(state);
        prefs=getSharedPreferences("rig",MODE_PRIVATE);
        manager=getSystemService(AudioManager.class);
        bursts=prefs.getInt("bursts",2);channel=prefs.getInt("channel",0);
        patch=Patch.decode(prefs.getString("current",null));
        if(patch==null) patch=Patch.factory(0);
        pos=Math.max(0,Math.min(N-1,prefs.getInt("position",patch.position(4))));
        title=prefs.getString("name",factory[0]);dirty=prefs.getBoolean("dirty",false);
        int preset=Arrays.asList(factory).indexOf(title);
        if(prefs.getInt("schema",1)==1 && preset>=0 && patch.legacyOrder()){
            int focused=patch.id(pos);
            patch.factoryOrder(preset);
            pos=patch.position(focused);
        }
        LinearLayout root=box(true);root.setBackgroundColor(BLACK);
        if(Build.VERSION.SDK_INT>=30){
            getWindow().setDecorFitsSystemWindows(false);
            root.setOnApplyWindowInsetsListener((v,i)->{
                Insets b=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
                v.setPadding(b.left,b.top,b.right,b.bottom);return i;
            });
        }
        pedal=new PedalView(this);
        LinearLayout bar=box(false);bar.setPadding(dp(21),0,dp(19),0);
        rackPanel(bar,true);
        TextView logo=text("RIFFBOX",WHITE,23);
        logo.setTypeface(Typeface.create("sans-serif-black",Typeface.BOLD_ITALIC));
        logo.setLetterSpacing(-.045f);logo.setGravity(Gravity.CENTER_VERTICAL);
        logo.setShadowLayer(1,0,dp(1),0xff000000);
        logo.getPaint().setShader(new LinearGradient(0,dp(4),0,dp(24),
                new int[]{0xffc4bcaa,0xfffffef2,0xffe5ddca,0xffa79e8e},null,Shader.TileMode.CLAMP));
        add(bar,logo,103,-1,0);
        meter=new Rack(this,Part.METER);
        status=button("ÁUDIO DESLIGADO",0xffd6c8ac,11,v->audioSettings());
        status.setBackground(meter);status.setPadding(dp(6),dp(17),dp(6),0);
        add(bar,status,0,48,1);
        power=button("LIGAR",WHITE,13,v->{if(running) stopAudio();else requestAudio();});
        power.setBackground(new Rack(this,Part.POWER));power.setPadding(dp(5),0,dp(41),0);
        add(bar,power,94,50,0);
        add(root,bar,-1,57,0);
        LinearLayout selection=box(false);selection.setPadding(dp(11),dp(1),dp(9),dp(2));
        rackPanel(selection,false);
        setup=button("",WHITE,16,v->library());setup.setGravity(Gravity.CENTER_VERTICAL);
        amber(setup);setup.setBackground(new Rack(this,Part.DISPLAY));
        setup.setPadding(dp(14),0,dp(9),0);setup.setLetterSpacing(0);
        setup.setHorizontallyScrolling(false);
        setup.setAutoSizeTextTypeUniformWithConfiguration(11,16,1,android.util.TypedValue.COMPLEX_UNIT_SP);
        add(selection,setup,0,55,1);
        add(selection,new View(this),5,1,0);
        add(selection,button("AFINAR",ORANGE,14,v->{
            if(running) stopAudio();
            tuner=new TunerDialog(this);
            tuner.show();
        }),78,50,0);
        TextView save=button("SALVAR",WHITE,14,v->saveDialog());ivory(save);
        add(selection,save,82,50,0);
        add(root,selection,-1,61,0);
        add(root,pedal,-1,0,1);
        LinearLayout section=box(false);section.setPadding(dp(10),0,dp(9),0);
        rackPanel(section,false);
        chain=button("",WHITE,13,v->controls());chain.setGravity(Gravity.CENTER_VERTICAL);
        amber(chain);chain.setLetterSpacing(0);chain.setBackground(new Rack(this,Part.DISPLAY));
        chain.setPadding(dp(11),0,dp(7),0);
        chain.setAutoSizeTextTypeUniformWithConfiguration(10,13,1,android.util.TypedValue.COMPLEX_UNIT_SP);
        status.setAutoSizeTextTypeUniformWithConfiguration(9,11,1,android.util.TypedValue.COMPLEX_UNIT_SP);
        add(section,chain,0,45,1);
        add(section,new View(this),5,1,0);
        add(section,button("ORDEM",WHITE,14,v->orderDialog()),82,46,0);
        add(root,section,-1,50,0);
        scroll=new HorizontalScrollView(this);scroll.setHorizontalScrollBarEnabled(false);
        scroll.setClipToPadding(false);scroll.setPadding(dp(10),dp(3),dp(10),dp(3));
        scroll.setBackground(new Rack(this,Part.BED));
        tiles=box(false);
        scroll.addView(tiles);
        for(int i=0;i<N;i++) add(tiles,new Tile(i),57,69,0);
        add(root,scroll,-1,75,0);
        LinearLayout footer=box(false);footer.setPadding(dp(18),0,dp(18),0);
        rackPanel(footer,true);
        volume=text("",WHITE,12);amber(volume);
        volume.setBackground(new Rack(this,Part.DISPLAY));volume.setLetterSpacing(0);
        add(footer,volume,77,44,0);
        master=slider(patch.v[MASTER],v->{patch.v[MASTER]=v;changed(false);});
        master.setContentDescription("Volume geral");add(footer,master,0,48,1);
        route=button("ÁUDIO",ORANGE,14,v->audioSettings());add(footer,route,71,48,0);
        add(root,footer,-1,57,0);
        setContentView(root);
        selected();renderTitle();Native.set(patch.v,true);
        manager.registerAudioDeviceCallback(devices,handler);
        if(!prefs.getBoolean("tips",false)){
            help();prefs.edit().putBoolean("tips",true).apply();
        }
    }
    final class Tile extends View {
        final int index;
        Tile(int i){
            super(MainActivity.this);index=i;
            setOnClickListener(v->{pedal.cancelScroll();pos=index;selected();});
            setOnLongClickListener(v->{toggle(patch.id(index));return true;});
        }
        @Override protected void onDraw(Canvas c){
            PedalArt a=pedal.art;
            int id=patch.id(index);
            boolean on=patch.on(id);
            c.save();c.scale(getWidth()/57f,getHeight()/69f);
            a.paint.setColor(0xff060606);c.drawRoundRect(1,1,56,69,4,4,a.paint);
            a.paint.setColor(index==pos?0xffc08444:0xff464747);c.drawRoundRect(2,1,55,67,4,4,a.paint);
            a.paint.setColor(index==pos?0xff3f2e1c:0xff232426);c.drawRoundRect(3,2,54,66,3,3,a.paint);
            a.rect(c,6,2,51,3,index==pos?0xffffcc70:0xff626260);
            a.rect(c,0,25,57,28,0xff575554);
            c.save();c.translate(28.5f,26);c.scale(.095f,.095f);c.translate(-150,-225);
            a.face(c,id,on);
            PedalArt.Layout layout=PedalArt.L[id];
            for(int i=0;i<layout.dials.length;i+=3){
                float x=layout.dials[i],y=layout.dials[i+1],r=layout.dials[i+2];
                if(r<=0) continue;
                a.circle(c,x,y,r+2,0xffad9570);a.circle(c,x,y,r-2,BLACK);
                a.line(c,x,y,x,y-r+2,6,WHITE);
            }
            if(id==7) a.cabinetPower(c,layout,on,false);
            else if(id!=2 && id!=5 && id!=6){
                a.circle(c,layout.swX,layout.swY,31,BLACK);
                a.circle(c,layout.swX,layout.swY,25,0xffc8bda9);
            }
            c.restore();
            a.circle(c,46,9,3.8f,BLACK);
            a.circle(c,46,9,2.7f,on?0xffff954f:0xff494949);
            if(on){a.circle(c,45.5f,8.5f,1.3f,0xffffefba);a.circle(c,46,9,6,0x2bff8d14);}
            a.word(c,shortName[id],28.5f,61,11,46,a.label,index==pos?ORANGE:on?WHITE:MUTED,.04f);
            c.restore();
        }
    }
    void selected(){
        int id=patch.id(pos);
        chain.setText(String.format(Locale.ROOT,"%02d/%02d  %s  %s",pos+1,N,type[id],patch.on(id)?"ON":"OFF"));
        pedal.refresh();
        for(int i=0;i<N;i++){
            View v=tiles.getChildAt(i);v.setSelected(i==pos);v.invalidate();
            v.setContentDescription(type[patch.id(i)]+(patch.on(patch.id(i))?", ligado":", desligado"));
        }
        scroll.post(()->scroll.smoothScrollTo(tiles.getChildAt(pos).getLeft()+dp(39)-scroll.getWidth()/2,0));
    }
    void renderTitle(){
        setup.setText("▾  "+title+(dirty?" *":""));
        volume.setText("VOL "+Math.round(patch.v[MASTER]/10f)+"%");
    }
    void changed(boolean reset){
        dirty=true;Native.set(patch.v,reset);renderTitle();pedal.invalidate();
        handler.removeCallbacks(persist);handler.postDelayed(persist,350);
    }
    void toggle(int id){patch.v[id*4]^=1;changed(false);selected();}
    void saveSession(){
        prefs.edit().putInt("schema",2).putString("current",patch.encode()).putString("name",title).putBoolean("dirty",dirty)
            .putInt("position",pos).putInt("channel",channel).putInt("bursts",bursts).apply();
    }
    void load(String name,Patch p){
        if(p==null){message("Não foi possível abrir esse setup.");return;}
        pedal.cancelScroll();
        title=name;patch=p;dirty=false;pos=patch.position(4);
        for(int i=0;i<N;i++) if(patch.on(patch.id(i))){pos=i;break;}
        master.setProgress(p.v[MASTER]);Native.set(p.v,true);
        selected();renderTitle();saveSession();
    }
    // Floating units share the same faceplate, illuminated legends and keys.
    final class Sheet {
        final Dialog window=new Dialog(MainActivity.this);
        final LinearLayout root=box(true),actions=box(false);
        TextView positive;
        Sheet(String title){
            window.requestWindowFeature(Window.FEATURE_NO_TITLE);
            window.setTitle(title);
            window.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.getWindow().setDimAmount(.72f);
            window.setCanceledOnTouchOutside(true);
            root.setBackground(new Rack(MainActivity.this,Part.BED));
            LinearLayout bar=box(false);rackPanel(bar,true);
            bar.setPadding(dp(24),0,dp(24),0);
            TextView heading=text(title.toUpperCase(Locale.ROOT),WHITE,17);
            engraved(heading);heading.setSingleLine(false);heading.setGravity(Gravity.CENTER);
            heading.setPadding(0,dp(14),0,dp(14));
            add(bar,heading,0,-2,1);add(root,bar,-1,-2,0);
            rackPanel(actions,false);actions.setPadding(dp(10),dp(5),dp(10),dp(5));
        }
        Sheet setView(View content){add(root,content,-1,-2,1);return this;}
        Sheet setMessage(String message){
            LinearLayout l=panel();TextView t=text(message,WHITE,15);
            t.setSingleLine(false);t.setGravity(Gravity.START);t.setLineSpacing(0,1.25f);
            t.setPadding(0,dp(7),0,dp(7));add(l,t,-1,-2,0);
            return setView(scrolled(l));
        }
        Sheet action(String label,DialogInterface.OnClickListener listener,int which){
            TextView t=button(label.toUpperCase(Locale.ROOT),WHITE,13,v->{
                window.dismiss();
                if(listener!=null) listener.onClick(window,which);
            });
            t.setSingleLine(false);t.setMaxLines(2);t.setLetterSpacing(.025f);
            if(which==DialogInterface.BUTTON_POSITIVE){ivory(t);positive=t;}
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(49),1);
            actions.addView(t,which==DialogInterface.BUTTON_POSITIVE?-1:0,lp);
            return this;
        }
        Sheet setPositiveButton(String s,DialogInterface.OnClickListener cb){return action(s,cb,DialogInterface.BUTTON_POSITIVE);}
        Sheet setNegativeButton(String s,DialogInterface.OnClickListener cb){return action(s,cb,DialogInterface.BUTTON_NEGATIVE);}
        Sheet setNeutralButton(String s,DialogInterface.OnClickListener cb){return action(s,cb,DialogInterface.BUTTON_NEUTRAL);}
        Sheet show(){
            add(root,actions,-1,-2,0);
            window.setContentView(root);
            int width=Math.min(dp(480),getResources().getDisplayMetrics().widthPixels-dp(26));
            window.getWindow().setLayout(width,WindowManager.LayoutParams.WRAP_CONTENT);
            window.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            window.show();return this;
        }
        void dismiss(){window.dismiss();}
    }
    Sheet dialog(String name){return new Sheet(name);}
    LinearLayout panel(){
        LinearLayout l=box(true);l.setPadding(dp(14),dp(9),dp(14),dp(9));return l;
    }
    ScrollView scrolled(LinearLayout l){
        ScrollView s=new ScrollView(this);s.addView(l);return s;
    }
    void library(){
        List<String> custom=new ArrayList<>();
        for(String k:prefs.getAll().keySet()) if(k.startsWith("rig:")) custom.add(k.substring(4));
        Collections.sort(custom,String.CASE_INSENSITIVE_ORDER);
        Sheet list=dialog("Setups");
        LinearLayout slots=panel();
        for(int i=0;i<custom.size()+factory.length;i++){
            final int preset=i-custom.size();
            String name=preset<0?custom.get(i):factory[preset];
            LinearLayout row=box(false);
            row.setBackground(new Rack(this,Part.SELECT));
            row.setSelected(name.equals(title));
            row.setPadding(dp(26),0,dp(12),0);
            TextView caption=text(name,WHITE,15);caption.setGravity(Gravity.CENTER_VERTICAL);
            add(row,caption,0,-1,1);
            TextView bank=text(preset<0?"PESSOAL":"FÁBRICA",MUTED,11);
            engraved(bank);add(row,bank,61,-1,0);
            row.setOnClickListener(v->{
                list.dismiss();
                Patch p=preset<0?Patch.decode(prefs.getString("rig:"+name,null)):Patch.factory(preset);
                if(dirty) dialog("Trocar de setup?").setMessage("As alterações ainda não salvas serão descartadas.")
                    .setPositiveButton("Trocar",(a,b)->load(name,p)).setNeutralButton("Salvar atual",(a,b)->saveDialog())
                    .setNegativeButton("Cancelar",null).show();
                else load(name,p);
            });
            if(preset<0) row.setOnLongClickListener(v->{
                dialog("Excluir “"+name+"”?").setMessage("Este setup será removido da sua biblioteca.")
                    .setNegativeButton("Cancelar",null).setPositiveButton("Excluir",(a,b)->{
                        prefs.edit().remove("rig:"+name).apply();
                        if(name.equals(title)){dirty=true;renderTitle();saveSession();}
                        list.dismiss();library();
                    }).show();return true;
            });
            add(slots,row,-1,50,0);
        }
        list.setView(scrolled(slots)).setNegativeButton("Fechar",null).show();
    }
    CheckBox toggleSwitch(String label,boolean on){
        CheckBox b=new CheckBox(this);
        b.setButtonDrawable(null);b.setBackground(new Rack(this,Part.SWITCH));
        b.setChecked(on);b.setText(label);b.setPadding(dp(5),0,dp(68),0);
        b.setTextSize(15);b.setTextColor(WHITE);engraved(b);
        return b;
    }
    void saveDialog(){
        EditText field=new EditText(this);field.setSingleLine();field.setFilters(new InputFilter[]{new InputFilter.LengthFilter(34)});
        field.setText(Arrays.asList(factory).contains(title)?title+" 2":title);field.selectAll();
        amber(field);field.setBackground(new Rack(this,Part.DISPLAY));field.setTextSize(16);
        field.setPadding(dp(12),dp(8),dp(12),dp(8));field.setHint("Nome do setup");
        LinearLayout l=panel();add(l,field,-1,58,0);
        Sheet dialog=dialog("Salvar setup").setView(l).setPositiveButton("Salvar",null).setNegativeButton("Cancelar",null).show();
        dialog.positive.setOnClickListener(v->{
            String name=field.getText().toString().trim();
            if(name.isEmpty() || Arrays.asList(factory).contains(name)){field.setError("Use um nome diferente dos de fábrica.");return;}
            if(prefs.contains("rig:"+name)) dialog("Sobrescrever “"+name+"”?").setNegativeButton("Cancelar",null)
                .setPositiveButton("Salvar",(a,b)->{save(name);dialog.dismiss();}).show();
            else {save(name);dialog.dismiss();}
        });
    }
    void save(String name){
        title=name;dirty=false;prefs.edit().putString("rig:"+name,patch.encode()).apply();
        renderTitle();saveSession();message("Setup salvo.");
    }
    void controls(){
        int id=patch.id(pos);
        LinearLayout layout=panel();
        CheckBox enabled=toggleSwitch("EFEITO ATIVO",patch.on(id));
        enabled.setOnCheckedChangeListener((s,on)->toggle(id));
        add(layout,enabled,-1,48,0);
        for(int k=0;k<Patch.controls(id);k++){
            int j=k,idx=param(id,k);
            String label=knobs[id].split(" ")[k]+"   ";
            TextView value=text(label+patch.readout(id,k),WHITE,15);
            value.setBackground(new Rack(this,Part.DISPLAY));amber(value);
            add(layout,value,-1,39,0);
            SeekBar control=slider(patch.v[idx],v->{patch.v[idx]=v;value.setText(label+patch.readout(id,j));changed(false);});
            control.setContentDescription(label);add(layout,control,-1,48,0);
        }
        dialog(names[id]).setView(scrolled(layout)).setPositiveButton("Pronto",null).show();
    }
    void orderDialog(){
        LinearLayout list=panel();
        for(int i=0;i<N;i++){
            final int idx=i;
            LinearLayout row=box(false);add(list,row,-1,48,0);
            TextView t=button("",WHITE,15,v->{toggle(patch.id(idx));orderLabels(list);});
            t.setGravity(Gravity.CENTER_VERTICAL);t.setLetterSpacing(.015f);
            t.setBackground(new Rack(this,Part.SELECT));t.setPadding(dp(26),0,dp(5),0);
            add(row,t,0,-1,1);
            for(int j:new int[]{-1,1}){
                TextView move=button(j<0?"↑":"↓",ORANGE,21,v->{
                    int id=patch.id(pos);patch.swap(idx,idx+j);pos=patch.position(id);
                    changed(true);selected();orderLabels(list);
                });
                move.setContentDescription(j<0?"Mover antes":"Mover depois");
                if(idx+j<0||idx+j>=N) move.setVisibility(View.INVISIBLE);
                add(row,move,46,-1,0);
            }
        }
        orderLabels(list);
        dialog("Ordem do sinal").setView(scrolled(list)).setPositiveButton("Pronto",null)
            .setNeutralButton("Ordem padrão",(d,w)->{
                int id=patch.id(pos);patch.standardOrder();pos=patch.position(id);changed(true);selected();
            }).show();
    }
    void orderLabels(LinearLayout list){
        for(int i=0;i<N;i++){
            int id=patch.id(i);
            TextView t=(TextView)((LinearLayout)list.getChildAt(i)).getChildAt(0);
            t.setSelected(patch.on(id));t.setText(type[id]);t.setTextColor(patch.on(id)?WHITE:MUTED);
        }
    }
    // Pair only wired inputs and outputs on the same interface.
    AudioDeviceInfo[] pair(){
        AudioDeviceInfo[] devices=manager.getDevices(AudioManager.GET_DEVICES_ALL);
        for(int kind:new int[]{AudioDeviceInfo.TYPE_USB_HEADSET,AudioDeviceInfo.TYPE_USB_DEVICE,AudioDeviceInfo.TYPE_WIRED_HEADSET})
            for(AudioDeviceInfo a:devices) if(a.isSource() && a.getType()==kind)
                for(AudioDeviceInfo b:devices) if(b.isSink() && b.getType()==kind && a.getAddress().equals(b.getAddress()))
                    return new AudioDeviceInfo[]{a,b};
        return null;
    }
    void requestAudio(){
        if(pair()==null){
            dialog("Conecte a interface").setMessage("Conecte o iRig ao celular e o fone ou cubo à saída do iRig. O Android precisa reconhecer uma entrada e uma saída de áudio com fio ou USB. Comece com o volume baixo.")
                .setPositiveButton("Entendi",null).setNeutralButton("Ajuda",(d,w)->help()).show();return;
        }
        if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},10);return;
        }
        startAudio();
    }
    @Override public void onRequestPermissionsResult(int request,String[] permissions,int[] result){
        super.onRequestPermissionsResult(request,permissions,result);
        if(request==TunerDialog.PERMISSION){
            if(tuner!=null) tuner.permission(result.length>0 && result[0]==PackageManager.PERMISSION_GRANTED);
            return;
        }
        if(request!=10) return;
        if(result.length>0 && result[0]==PackageManager.PERMISSION_GRANTED && visible) startAudio();
        else message("Permita o acesso ao microfone para usar a entrada do iRig.");
    }
    void startAudio(){
        if(tuner!=null || tunerInput!=null){message("Espere o afinador fechar e toque em Ligar.");return;}
        AudioDeviceInfo[] p=pair();
        if(p==null || running) return;
        inID=p[0].getId();outID=p[1].getId();
        Native.set(patch.v,true);
        int code=Native.start(inID,outID,bursts,channel,p[0].getType()==AudioDeviceInfo.TYPE_WIRED_HEADSET);
        if(code!=0){
            dialog("Não foi possível abrir o áudio").setMessage("Confira a interface e as permissões. Feche outros apps de áudio e tente o canal esquerdo. Código AAudio "+code+".")
                .setPositiveButton("OK",null).setNeutralButton("Ajustes",(d,w)->audioSettings()).show();return;
        }
        running=true;
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        power.setText("PARAR");power.setSelected(true);
        monitor.run();
    }
    void stopAudio(){
        running=false;handler.removeCallbacks(monitor);Native.stop();
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        power.setText("LIGAR");power.setSelected(false);meter.signal(0);
        status.setText("ÁUDIO DESLIGADO");route.setText("ÁUDIO");route.setTextColor(ORANGE);
    }
    String gainLabel(int value){
        double db=Math.round((-12+value*.036)*10)/10.;
        return String.format(Locale.getDefault(),db==0?"Ganho de entrada  %.1f dB":"Ganho de entrada  %+.1f dB",db);
    }
    void audioSettings(){
        LinearLayout l=panel();
        AudioDeviceInfo[] p=pair();
        TextView info=text("",WHITE,14);info.setSingleLine(false);info.setGravity(Gravity.START);
        String desc=p==null?"Sem interface com entrada e saída":p[0].getType()==AudioDeviceInfo.TYPE_WIRED_HEADSET?"P2 / TRRS • proteção contra retorno":"USB • "+p[0].getProductName();
        if(running){
            desc+=String.format(Locale.getDefault(),"\n%d Hz · %s · %s\nBuffer de saída de %d quadros (%.2f ms)\nFalhas de saída %d · leituras parciais %d\nO buffer é só parte da latência total.",
                stats[1],stats[7]==1?"exclusivo":"compartilhado",stats[8]==1?"baixa latência":"padrão",stats[3],1000.*stats[3]/stats[1],stats[4],stats[5]);
        }
        info.setBackground(new Rack(this,Part.DISPLAY));amber(info);
        info.setPadding(dp(14),dp(16),dp(14),dp(16));
        info.setText(desc);add(l,info,-1,-2,0);
        TextView gain=text("",WHITE,15);
        gain.setText(gainLabel(patch.v[TRIM]));
        engraved(gain);add(l,gain,-1,46,0);
        SeekBar trim=slider(patch.v[TRIM],v->{
            patch.v[TRIM]=v;changed(false);gain.setText(gainLabel(v));
        });
        trim.setContentDescription("Ganho de entrada");add(l,trim,-1,46,0);
        RadioGroup buffer=new RadioGroup(this);
        add(l,text("Buffer de saída",MUTED,14),-1,34,0);
        for(int i:new int[]{1,2,4}){
            RadioButton b=new RadioButton(this);b.setId(100+i);b.setText(i==1?"Mínimo • 1 bloco":i==2?"Rápido • 2 blocos":"Estável • 4 blocos");
            b.setButtonDrawable(null);b.setBackground(new Rack(this,Part.SELECT));b.setPadding(dp(29),0,dp(5),0);
            b.setTextColor(WHITE);b.setTextSize(15);
            buffer.addView(b,new RadioGroup.LayoutParams(-1,dp(49)));if(i==bursts)b.setChecked(true);
        }
        add(l,buffer,-1,-2,0);
        CheckBox ch=toggleSwitch("Canal direito (USB estéreo)",channel==1);
        add(l,ch,-1,54,0);
        dialog("Áudio").setView(scrolled(l)).setPositiveButton("Aplicar",(d,w)->{
            int b=buffer.getCheckedRadioButtonId()-100,right=ch.isChecked()?1:0;
            if(b!=bursts || right!=channel){
                bursts=b;channel=right;saveSession();
                if(running){stopAudio();requestAudio();}
            }
        }).setNeutralButton("Ajuda",(d,w)->help()).show();
    }
    void help(){
        dialog("Como tocar").setMessage("Conecte a guitarra e o fone ou cubo ao iRig. Abaixe o volume físico antes de tocar em Ligar. O Android pede acesso ao microfone para receber a guitarra. O app não grava o som.\n\nPara afinar sem o iRig, toque em Afinar e escolha Microfone. A escuta começa ao abrir e termina ao fechar. Toque uma corda de cada vez. A saída fica desligada até você tocar em Ligar.\n\nDeslize para trocar de pedal. Arraste os botões na vertical. Toque na chave, no LED ou no apoio de borracha para ligar o efeito. No Wah, arraste o apoio para variar a abertura. No Hot Glass, toque em POWER. No Stack, a chave fica no alto à direita, ao lado dos controles. Toque no nome do efeito abaixo do pedal para ajustar com precisão.\n\nToque nas miniaturas para saltar entre pedais ou segure para ligar e desligar. Em Ordem, o primeiro recebe a guitarra. Para usar um cubo real, experimente desligar o CAB.\n\nEscolha um setup pelo nome no topo. Use Salvar para guardar outro timbre. Segure um setup pessoal na lista para excluí-lo.")
            .setPositiveButton("Entendi",null).show();
    }
    @Override protected void onStart(){super.onStart();visible=true;}
    @Override protected void onStop(){
        visible=false;handler.removeCallbacks(persist);saveSession();
        if(tuner!=null) tuner.dismiss();
        if(running) stopAudio();super.onStop();
    }
    @Override protected void onDestroy(){
        manager.unregisterAudioDeviceCallback(devices);
        handler.removeCallbacksAndMessages(null);super.onDestroy();
    }
}
