package br.com.riffbox;

/** Stabilize the displayed pitch in semitones, sampled once per 32 ms input block. */
final class PitchTracker {
    private double current,candidate;
    private int confirmations,missing;
    private int note=-1;

    int note(){return note;}

    double update(double hz){
        if(hz<=0){
            confirmations=0;
            return hold();
        }
        double pitch=PitchDetector.midi(hz);
        if(note<0 || Math.abs(pitch-current)>.55){
            // A different string or an isolated harmonic must repeat before taking over.
            if(confirmations==0 || Math.abs(pitch-candidate)>.28){
                candidate=pitch;
                confirmations=1;
            }else{
                candidate+=(pitch-candidate)/++confirmations;
            }
            if(confirmations<(note<0?2:3)) return hold();
            current=candidate;
        }else{
            double delta=pitch-current;
            current+=delta*(Math.abs(delta)>.14?.40:.18);
        }
        missing=confirmations=0;
        // Hysteresis prevents full-scale flips at the midpoint between notes.
        if(note<0 || Math.abs(current-note)>.55) note=(int)Math.round(current);
        return frequency();
    }

    private double hold(){
        if(note<0) return 0;
        if(++missing<=10) return frequency();
        note=-1;
        return 0;
    }

    private double frequency(){return 440*Math.pow(2,(current-69)/12);}
}
