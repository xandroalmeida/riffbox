#pragma once
#include <algorithm>
#include <cmath>

namespace riff {
// TRRS only. Constrain the gain of the complete path, including input trim,
// stacked nonlinear stages, the effects' dry paths and the master control.
// All envelopes use the *unamplified* input and there is no lookahead.
class FeedbackGuard {
    float sr, decay, tailDecay, release, dcRate, minCos;
    float dc=0, inputPeak=0, gain=1, startup=0;
    int window,n=0,stable=0;
    float last=0,older=0,prevCos=0;
    double power=0,cross=0,pairPower=0;
    bool stopped=false;
    // A sine satisfies y[n]+y[n-2] = 2*cos(w)*y[n-1]. Fit the coefficient
    // in 10 ms windows, requiring both spectral purity and stable pitch.
    void detect(float sample){
        float pair=sample+older;
        power+=last*last; cross+=pair*last; pairPower+=pair*pair;
        older=last;last=sample;
        if(++n<window) return;
        if(power>n*.0025){
            float cosine=float(.5*cross/power);
            double residual=std::max(0.,pairPower-cross*cross/power);
            bool high=cosine<minCos && cosine>=-1.001f;
            if(high && residual<.00008*power){
                stable=std::abs(cosine-prevCos)<.0015f?stable+1:1;
                prevCos=cosine;
            }else stable=0;
        }else stable=0;
        if(stable>=13) stopped=true;
        power=cross=pairPower=0;n=0;
    }
public:
    explicit FeedbackGuard(float rate):sr(rate),decay(std::exp(-1/(rate*.075f))),
        tailDecay(std::exp(-1/(rate*.18f))),release(1-std::exp(-1/(rate*.09f))),
        dcRate(1-std::exp(-125.66f/rate)),minCos(std::cos(2*3.14159265f*1500/rate)),
        window(int(rate*.01f)){}
    bool tripped() const {return stopped;}
    void restartRamp(){
        startup=0;inputPeak=0;
        // Do not clear a latched trip when switching presets.
    }
    float tick(float raw,float processed,bool ambience){
        if(stopped) return 0;
        if(!std::isfinite(raw)||!std::isfinite(processed)){stopped=true;return 0;}
        dc+=dcRate*(raw-dc);
        inputPeak=std::max(std::abs(raw-dc),inputPeak*(ambience?tailDecay:decay));
        // At most +18 dB relative to the recent input peak. Independent
        // absolute peak cap (-14 dBFS) even for very large input transients.
        float cap=std::min(.20f,8*inputPeak);
        float absY=std::abs(processed);
        if(absY>0.0000001f){
            float required=std::min(1.f,cap/absY);
            gain=std::min(required,gain+(1-gain)*release);
        }else gain+=(1-gain)*release;
        startup=std::min(1.f,startup+1/(.09f*sr));
        float y=processed*gain*startup;
        detect(y);
        return stopped?0:y;
    }
};
}
