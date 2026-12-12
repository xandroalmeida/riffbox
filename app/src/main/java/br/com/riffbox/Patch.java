package br.com.riffbox;

import java.util.Arrays;
import java.util.Locale;

final class Patch {
    static final int N=14, ORDER=N*4, MASTER=N*5, TRIM=MASTER+1, EQ=TRIM+1;
    static final int[] DEFAULT_ORDER={3,2,1,4,5,0,6,8,9,10,11,12,13,7};
    static final int[] AMP_CONTROLS={25,EQ,EQ+1,EQ+2,26,27};
    static int controls(int id){return id==6?6:3;}
    static int param(int id,int k){return id==6?AMP_CONTROLS[k]:4*id+1+k;}
    void standardOrder(){System.arraycopy(DEFAULT_ORDER,0,v,ORDER,N);}
    void factoryOrder(int preset){
        standardOrder();
        if(preset==3) swap(position(8),position(6)); // Fuzz -> Phaser -> preamp -> cabinet
    }
    boolean legacyOrder(){
        for(int i=0;i<N;i++) if(id(i)!=i) return false;
        return true;
    }
    static final String[] type={"Noise gate","Compressor","Wah • Auto wah","Fuzz","Overdrive","Distortion","Pré valvulado","Caixa / Cab","Phaser","Flanger","Chorus","Tremolo","Delay","Reverb"};
    static final String[] names={"HUSH","SQUEEZE","VOODOO","WOOLLY","GREEN FIRE","RIOT","HOT GLASS","STACK","ORBIT","JET STREAM","PACIFIC","PULSE","TAPE ECHO","CATHEDRAL"};
    static final String[] shortName={"GATE","COMP","WAH","FUZZ","OD","DIST","PRÉ","CAB","PHAS","FLNG","CHOR","TREM","DLY","REV"};
    static final String[] knobs={"Limiar Suavizar Corte","Sustain Ataque Volume","Pedal Auto Pico","Fuzz Timbre Volume","Drive Timbre Volume","Ganho Timbre Volume","Ganho Graves Médios Agudos Presença Master","Corpo Agudos Médios","Veloc. Profund. Mix","Veloc. Profund. Retorno","Veloc. Profund. Mix","Veloc. Profund. Forma","Tempo Repetir Mix","Sala Abafar Mix"};
    static final String[] factory={"Chicago Blues","British Crunch","Texas Shuffle","Fuzz de garagem","Solo de arena","Clean espacial","Tremolo vintage","Direto • sem efeitos"};
    final int[] v=new int[EQ+3];
    Patch(){
        int[][] k={{250,520,960},{370,620,420},{120,540,760},{490,420,580},{365,565,640},
                   {440,500,545},{365,560,610},{480,510,550},{350,700,540},{230,540,625},
                   {380,470,460},{555,610,320},{300,350,240},{480,435,260}};
        for(int i=0;i<N;i++){

            System.arraycopy(k[i],0,v,i*4+1,3);
        }
        standardOrder();
        Arrays.fill(v,EQ,EQ+3,500);
        v[MASTER]=380; v[TRIM]=333;
    }
    void enable(int... ids){ for(int i:ids) v[4*i]=1; }
    static Patch factory(int i){
        Patch p=new Patch();
        p.factoryOrder(i);
        switch(i){
            case 0:p.enable(4,6,7,13); p.v[25]=210; p.v[55]=175; break;
            case 1:p.enable(0,6,7,13); p.v[27]=413; p.v[25]=760; p.v[26]=650; p.v[55]=130; break;
            case 2:p.enable(1,4,6,7,12); p.v[27]=427; p.v[17]=610; p.v[49]=65; p.v[50]=170; p.v[51]=215; break;
            case 3:p.enable(3,6,7,8); p.v[25]=220; p.v[13]=800; break;
            case 4:p.enable(0,5,6,7,12,13); p.v[21]=625; p.v[25]=190; break;
            case 5:p.enable(1,6,7,10,12,13); p.v[25]=48; p.v[49]=455; p.v[55]=430; break;
            case 6:p.enable(6,7,11,13); p.v[27]=735; p.v[25]=180; p.v[55]=360; break;
        }
        return p;
    }
    String encode(){return Arrays.toString(v);}
    static Patch decode(String s){
        try {
            if(s==null || !s.startsWith("[") || !s.endsWith("]")) return null;
            String[] words=s.substring(1,s.length()-1).split(", ");
            Patch p=new Patch();
            if(words.length!=EQ && words.length!=p.v.length) return null;
            for(int i=0;i<words.length;i++){
                int x=Integer.parseInt(words[i]);
                if(x<0 || x>1000 || (i<ORDER && i%4==0 && x>1)) return null;
                p.v[i]=x;
            }
            int seen=0;
            for(int i=ORDER;i<MASTER;i++){
                if(p.v[i]>=N) return null;
                seen|=1<<p.v[i];
            }
            return seen==(1<<N)-1?p:null;
        }catch(RuntimeException e){return null;}
    }
    int id(int pos){return v[ORDER+pos];}
    boolean on(int id){return v[4*id]!=0;}
    int position(int id){for(int i=0;i<N;i++) if(id(i)==id) return i; return 0;}
    void swap(int a,int b){int x=id(a); v[ORDER+a]=id(b); v[ORDER+b]=x;}
    String readout(int id,int knob){
        int n=v[param(id,knob)];
        float f=n/1000f;
        if(id==12 && knob==0) return Math.round(45+955*f)+" ms";
        if(id==0 && knob==0) return Math.round(-80+60*f)+" dB";
        if(id>=8 && id<=11 && knob==0) return String.format(Locale.US,"%.2f Hz",.06+(id==11?12:5)*f*f);
        if(id==6 && knob>=1 && knob<=3) return String.format(Locale.US,"%+.1f dB",24*f-12);
        if((id>=3 && id<=5 && knob==2) || (id==6 && knob==5)) return String.format(Locale.US,"%+.1f dB",-24+30*f);
        return Math.round(n*.1f)+"%";
    }
}
