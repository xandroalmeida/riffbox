package br.com.riffbox;

/** Monophonic pitch from PCM16. One update per ~32 ms, with three blocks of history. */
final class PitchDetector {
    static final String[] NOTES={"C","C#","D","D#","E","F","F#","G","G#","A","A#","B"};
    static final int[] STANDARD={40,45,50,55,59,64};
    static final int TOLERANCE=3;
    private final double rate;
    private final int block,maxLag;
    private final float[] samples;
    private final double[] correlation;
    private final boolean mic;
    private final float highPass,lowPass;
    private float dc,rumble,gain=1;
    private double lastPitch;
    private int misses;
    private float low1,low2,low3,low4;
    private int blocks;
    private double previous,older;

    PitchDetector(int sampleRate){this(sampleRate,false);}
    PitchDetector(int sampleRate,boolean mic){
        this.mic=mic;
        rate=sampleRate/4.;
        highPass=(float)(1-Math.exp(-2*Math.PI*42/rate));
        lowPass=mic?.25f:.35f;
        block=(int)Math.round(rate*.032);
        samples=new float[(mic?5:3)*block];
        maxLag=(int)Math.ceil(rate/50);
        correlation=new double[maxLag+2];
    }
    int frames(){return block*4;}

    static double midi(double hz){return 69+12*Math.log(hz/440)/Math.log(2);}
    static int note(double hz){return (int)Math.round(midi(hz));}
    static int cents(double hz){return (int)Math.round(100*(midi(hz)-note(hz)));}
    static String name(int note){return NOTES[note%12]+(note/12-1);}

    double read(short[] pcm,int channels,int channel){
        int start=samples.length-block;
        System.arraycopy(samples,block,samples,0,start);
        double energy=0;
        // Low-pass before decimating 4:1. Keep filter state across blocks.
        for(int i=0,j=channel;i<block;i++){
            for(int k=0;k<4;k++,j+=channels){
                if(!mic) energy+=(double)pcm[j]*pcm[j];
                low1+=lowPass*(pcm[j]-low1);
                low2+=lowPass*(low1-low2);
                low3+=lowPass*(low2-low3);
                low4+=lowPass*(low3-low4);
            }
            float x=low4;
            if(mic){
                dc+=highPass*(x-dc);
                x-=dc;
                rumble+=highPass*(x-rumble);
                x-=rumble;
                energy+=x*x;
            }
            samples[start+i]=x;
        }
        if(mic){
            // Analysis-only AGC. Fast reduction on a pluck, slower recovery on sustain.
            // Cap boost and keep the noise gate and periodicity checks independent.
            float desired=(float)Math.max(1,Math.min(64,192/Math.sqrt(energy/block+1)));
            float before=gain;
            gain+=desired<gain?desired-gain:.22f*(desired-gain);
            if(gain<before) before=gain;
            for(int i=0;i<block;i++) samples[start+i]*=before+(gain-before)*(i+1)/block;
        }
        if(mic?energy<block*.35:energy<frames()*12*12){
            blocks=0;
            previous=older=lastPitch=0;
            return 0;
        }
        if(blocks<samples.length/block) blocks++;
        if(blocks<3) return 0;
        double hz=estimate();
        if(mic){
            if(hz>0){lastPitch=hz;misses=0;}
            else if(++misses>=6) lastPitch=0;
        }
        // Median removes single-frame octave jumps without averaging different notes.
        double result=previous>0 && older>0 && hz>0
                ?Math.max(Math.min(previous,older),Math.min(hz,Math.max(previous,older))):hz;
        older=previous;
        previous=hz;
        return result;
    }

    private double estimate(){
        int n=blocks*block,offset=samples.length-n;
        double sum=0,square=0;
        for(int i=offset;i<samples.length;i++){float x=samples[i];sum+=x;square+=x*x;}
        double mean=sum/n,energy=square-sum*mean;
        if(energy<n*(mic?1:12*12)) return 0;
        // Normalized square difference (McLeod). Remove DC and account for
        // the changing overlap at each lag, including on a decaying string.
        double norm=2*energy;
        correlation[0]=1;
        for(int lag=1;lag<=maxLag+1;lag++){
            double a=samples[offset+lag-1]-mean,b=samples[samples.length-lag]-mean;
            norm-=a*a+b*b;
            double diff=0;
            for(int i=offset+lag;i<samples.length;i++){
                float d=samples[i]-samples[i-lag];
                diff+=d*d;
            }
            correlation[lag]=norm>0?1-diff/norm:0;
        }
        // Skip the zero-lag lobe. Prefer the earliest strong period over multiples.
        int first=1;
        while(first<=maxLag && correlation[first]>0) first++;
        double best=0;
        for(int i=first;i<=maxLag;i++) best=Math.max(best,peak(i));
        // A weak tail may continue a known note, but cannot start an unrelated one.
        boolean sustain=mic && lastPitch>0 && best<.70;
        if(best<(sustain?.34:mic?.70:.82)) return 0;
        for(int i=first;i<=maxLag;i++){
            if(peak(i)<best*(sustain?.80:.95)) continue;
            // Refine over multiple periods to reduce interpolation error at high pitches.
            double period=position(i);
            if(sustain && Math.abs(rate/(period*lastPitch)-1)>.025) continue;
            int count=(int)(maxLag/period);
            int j=(int)Math.round(count*period);
            if(count>1){
                for(int k=j-1;k<=Math.min(maxLag,j+1);k++){
                    if(peak(k)>(mic?best*.78:.8)){period=position(k)/count;break;}
                }
            }
            double hz=rate/period;
            return hz>=50 && hz<=1350?hz:0;
        }
        return 0;
    }
    private double peak(int i){
        double l=correlation[i-1],m=correlation[i],r=correlation[i+1];
        return m>l && m>=r ? m-.125*(l-r)*(l-r)/(l-2*m+r) : 0;
    }
    private double position(int i){
        double l=correlation[i-1],m=correlation[i],r=correlation[i+1];
        return i+.5*(l-r)/(l-2*m+r);
    }
}
