#pragma once
#include <algorithm>
#include <array>
#include <cmath>
#include <vector>
#include <cstdint>

namespace riff {
constexpr float pi=3.14159265359f;
enum Slot { Gate, Comp, Wah, Fuzz, Drive, Dist, Tube, Cab, Phase, Flange, Chorus, Trem, Echo, Room, Count };
constexpr int Master=Count*5, Trim=Master+1, Eq=Trim+1, Words=Eq+3;
// Each pedal has an on/off flag and three controls in [0,1000], followed
// by the signal order, master level and input trim. Three appended values control the amp EQ.
using Patch = std::array<int,Words>;
inline float unit(float x){ return std::clamp(x,0.f,1.f); }
inline float blend(float a,float b,float f){ return a+(b-a)*f; }
inline float pole(float hz,float sr){ return 1-std::exp(-2*pi*hz/sr); }
inline float db(float d){ return std::exp(d*.11512925465f); }
struct Low {
    float z=0;
    float operator()(float x,float k){ return z+=k*(x-z); }
};
struct Ring {
    std::vector<float> buf;
    int head=0, valid=0;
    void init(int n){ buf.assign(n+2,0); head=valid=0; }
    void clear(){ valid=0; }
    void put(float x){
        buf[head]=x;
        if(++head==(int)buf.size()) head=0;
        if(valid<(int)buf.size()) valid++;
    }
    float tap(int n) const {
        if(n>valid) return 0;
        int i=head-n;
        return buf[i<0 ? i+(int)buf.size() : i];
    }
    float get(float d) const {
        int i=(int)d;
        return blend(tap(i),tap(i+1),d-i);
    }
};
struct Biquad {
    float a1=0,a2=0,b0=0,b1=0,b2=0,z1=0,z2=0;
    void design(int mode,float hz,float q,float sr,float gain=0){
        float w=2*pi*hz/sr,c=std::cos(w),alpha=std::sin(w)/(2*q),A=db(gain*.5f);
        float inv=1/(1+alpha/A);
        a1=-2*c*inv; a2=(1-alpha/A)*inv;
        if(mode==0){ b0=b2=(1-c)*.5f*inv; b1=2*b0; }
        if(mode==1){ b0=b2=(1+c)*.5f*inv; b1=-2*b0; }
        if(mode==2){ b0=(1+alpha*A)*inv; b1=a1; b2=(1-alpha*A)*inv; }
    }
    float tick(float x){
        float y=b0*x+z1;
        z1=b1*x-a1*y+z2;
        z2=b2*x-a2*y;
        return y;
    }
};
// Linear-phase half-band FIR. Two 2x stages on each side of a waveshaper.
// The odd phase is a pure delay. Each stage has unity DC gain.
struct Half {
    float x[8]={},y[4]={};
    float even(float v){
        for(int i=7;i>0;--i) x[i]=x[i-1];
        x[0]=v;
        return -.00365f*(x[0]+x[7])+.01618f*(x[1]+x[6])
               -.06841f*(x[2]+x[5])+.30588f*(x[3]+x[4]);
    }
    void up(float v,float& a,float& b){ a=2*even(v); b=x[3]; }
    float down(float a,float b){
        float v=even(a)+.5f*y[3];
        y[3]=y[2]; y[2]=y[1]; y[1]=y[0]; y[0]=b;
        return v;
    }
};
struct Oversample {
    Half u1,u2,d1,d2;
    template<class Fn> float tick(float x,Fn f){
        float a,b,c,d;
        u1.up(x,a,b);
        u2.up(a,c,d);
        float v=f(c),w=f(d);
        a=d2.down(v,w);
        u2.up(b,c,d);
        v=f(c); w=f(d);
        return d1.down(a,d2.down(v,w));
    }
};
inline float sat(float x){
    // Smooth, bounded rational approximation of tanh.
    x=std::clamp(x,-3.f,3.f);
    return x*(27+x*x)/(27+9*x*x);
}
// DC load line of a 12AX7 with a 100k plate resistor and 285 V supply.
// Koren plate-current model: https://www.normankoren.com/Audio/Spice_preamp_2.html
// Table construction happens only on the control thread, before stream start.
struct Curves {
    static constexpr int size=2048;
    std::array<float,size+1> plate{},feedback{},shunt{};
    static double plateVoltage(double grid){
        // Approximate grid conduction as a soft clamp above zero volts.
        if(grid>0) grid=.3*std::tanh(grid/.3);
        double lo=0,hi=285;
        for(int i=0;i<25;i++){
            double vp=(lo+hi)*.5;
            double t=600*(.01+grid/std::sqrt(300+vp*vp));
            double e=vp/600*std::log1p(std::exp(t));
            double amps=2*std::pow(e,1.4)/1060;
            if(amps*100000+vp>285) hi=vp; else lo=vp;
        }
        return (lo+hi)*.5;
    }
    // Current balance for two antiparallel diodes across a resistance.
    static float diodes(double drive,double resistance,double vt){
        double lo=0,hi=std::min(2.,drive);
        for(int i=0;i<24;i++){
            double v=.5*(lo+hi);
            if(v+2*resistance*2e-9*std::sinh(v/vt)>drive) hi=v; else lo=v;
        }
        return float(.5*(lo+hi));
    }
    Curves(){
        double idle=plateVoltage(-1.5);
        for(int i=0;i<=size;i++){
            double u=double(i)/size;
            plate[i]=float((plateVoltage((u-.5)*12-1.5)-idle)/103);
            feedback[i]=diodes(32*u,47000,.049);
            shunt[i]=diodes(32*u,2200,.043);
        }
    }
    static float at(const std::array<float,size+1>& table,float x){
        float scaled=unit(x)*size;
        int i=std::min(int(scaled),size-1);
        return blend(table[i],table[i+1],scaled-i);
    }
    float triode(float signal) const {return at(plate,.5f+signal/12);}
    float clip(float x,bool soft) const {
        return std::copysign(at(soft?feedback:shunt,std::abs(x)/32),x);
    }
};
struct Stage {
    Low env,filter,dc,bass,extra,toneLP;
    Oversample os;
    float mix=0,phase=0,feedback=0,sv1=0,sv2=0,a=0,b=0,c=0;
    float k=0,h=0,gain=0,speed=0;
    bool on=false;
    float lfo(){
        phase+=speed;
        if(phase>=1) phase-=1;
        return std::sin(2*pi*phase);
    }
};
class Board {
    Curves curves;
    Stage s[Count];
    int order[Count]={};
    Biquad cab[5],eq[3];
    Ring flanger,chorus,echo,comb[6],diff[3];
    Low combDamp[6],inputDC;
    float ap[6]={},rate,fade,atk,rel,drift,dcK,sagK,bassK,brightK,midK;
    float echoTime=0,master=0,trim=1,target=0,trimTarget=1;
    int combN[6],diffN[3];
public:
    explicit Board(float sr):rate(sr){
        fade=1/(.005f*sr); atk=pole(100,sr); rel=pole(2,sr);
        drift=pole(14,sr); dcK=pole(22,sr); sagK=pole(3,sr*4);
        bassK=pole(155,sr); brightK=pole(3100,sr*4); midK=pole(730,sr);
        flanger.init(int(sr*.012f)); chorus.init(int(sr*.05f)); echo.init(int(sr*1.1f));
        const float seconds[]={.0297f,.0371f,.0411f,.0437f,.0479f,.0531f,.0051f,.0017f,.0127f};
        for(int i=0;i<6;i++) comb[i].init(combN[i]=int(seconds[i]*sr)|1);
        for(int i=0;i<3;i++) diff[i].init(diffN[i]=int(seconds[i+6]*sr)|1);
    }
    void configure(const Patch& p,bool reset=false){
        if(reset){
            for(auto& v:s) v=Stage{};
            for(auto& v:eq) v=Biquad{};
            for(auto& v:cab) v=Biquad{};
            for(auto& v:ap) v=0;
            for(auto& v:combDamp) v=Low{};
            for(auto& v:comb) v.clear();
            for(auto& v:diff) v.clear();
            flanger.clear(); chorus.clear(); echo.clear(); echoTime=0;
            master=0; inputDC=Low{};
        }
        // Post-triode voicing: three broad overlapping bands, unity at noon.
        constexpr float centers[]={115,750,3300};
        for(int i=0;i<3;i++) eq[i].design(2,centers[i],i==1?.72f:.53f,rate,24.f*(p[Eq+i]-500)/1000);
        int mask=0;
        for(int i=0;i<Count;i++){
            int j=p[4*Count+i];
            if(j>=0 && j<Count) {order[i]=j;mask|=1<<j;}
            Stage& v=s[i];
            v.on=p[i*4]!=0;
            float a=v.a=unit(.001f*p[i*4+1]);
            float b=v.b=unit(.001f*p[i*4+2]);
            float c=v.c=unit(.001f*p[i*4+3]);
            switch(i){
                case Gate: v.gain=db(-80+60*a); v.k=pole(.35f+10*(1-b),rate); break;
                case Comp: v.gain=db(30*a); v.k=pole(5+145*(1-b),rate); v.h=db(-9+21*c); break;
                case Fuzz: case Drive: case Dist: case Tube:
                    v.gain=db((i==Fuzz?22:i==Drive?4:i==Dist?14:0)+(i==Tube?32:38)*a);
                    v.k=pole(700+7500*b*b,rate); v.h=db(-24+30*c);
                    break;
                case Cab:
                    cab[0].design(1,65+48*a,.88f,rate);
                    cab[1].design(2,105+65*a,1.5f,rate,2+5*a);
                    cab[2].design(2,460,.8f,rate,-4);
                    cab[3].design(2,1800+900*c,1.4f,rate,-3+10*c);
                    cab[4].design(0,2400+3500*b,.74f,rate);
                    v.k=pole(2000+4300*b,rate);
                    break;
                case Phase: case Flange: case Chorus: case Trem:
                    v.speed=(.06f+(i==Trem?12.f:5.f)*a*a)/rate; break;
                case Echo: v.k=pole(3900,rate); v.h=(.045f+.955f*a)*rate;
                    if(echoTime==0 || !v.mix) echoTime=v.h;
                    break;
                case Room: v.k=pole(8500-7600*b,rate); break;
                default: break;
            }
        }
        if(mask!=(1<<Count)-1) for(int i=0;i<Count;i++) order[i]=i;
        target=std::pow(unit(p[Count*5]*.001f),2.f)*1.6f;
        trimTarget=db(-12+36*unit(p[Count*5+1]*.001f));
        if(reset) trim=trimTarget;
    }
    float effect(int id,Stage& v,float x){
        float a=v.a,b=v.b,c=v.c;
        switch(id){
        case Gate: {
            float e=v.env(std::abs(x),std::abs(x)>v.env.z?atk:v.k);
            float g=unit((e/v.gain-.5f)*2);
            return x*v.filter(blend(1-c,g,c),atk);
        }
        case Comp: {
            float e=v.env(std::abs(x),std::abs(x)>v.env.z?v.k:rel);
            return x*v.h*(1+4*a)/std::sqrt(1+e*e*v.gain*v.gain);
        }
        case Wah: {
            float e=v.env(std::abs(x),std::abs(x)>v.env.z?atk:rel*2);
            float z=unit(a+e*b*6);
            float g=pi*(310+2190*z*z)/rate, q=1.1f-.94f*c;
            float bp=(v.sv1+g*(x-v.sv2))/(1+g*(g+q)), lp=v.sv2+g*bp;
            v.sv1=2*bp-v.sv1; v.sv2=2*lp-v.sv2;
            return .23f*x+1.1f*bp;
        }
        case Fuzz: case Drive: case Dist: case Tube: {
            float low=v.bass(x,id==Drive?midK:bassK);
            float u=(x-(id==Drive?.93f:id==Fuzz?.18f:.68f)*low)*v.gain;
            float y=v.os.tick(u,[&](float t){
                if(id==Fuzz){
                    float bias=.22f+.29f*v.env(unit(std::abs(t)),sagK);
                    return sat(3.3f*(sat(t+bias)-sat(bias)));
                }
                if(id==Drive) return curves.clip(t,true);
                if(id==Dist) return curves.clip(t,false);
                float sag=v.env(unit(std::abs(t)),sagK);
                float first=curves.triode(1.85f*t/(1+.55f*sag)-.18f*sag);
                float coupled=first-v.extra(first,dcK*.25f);
                return curves.triode(v.filter(coupled,brightK)*3.6f);
            });
            y-=v.dc(y,dcK);
            if(id==Tube) for(auto& band:eq) y=band.tick(y);
            if(id==Drive) y+=.72f*x;
            float tone=v.toneLP(y,v.k);
            return (tone+(y-tone)*b*.42f)*v.h;
        }
        case Cab: {
            for(auto& filter:cab) x=filter.tick(x);
            return v.filter(x,v.k);
        }
        case Phase: {
            float f=.5f+.5f*v.lfo(),w=pi*(180+2200*f*f*b)/rate;
            float k=(1-w)/(1+w), y=x+.55f*v.feedback;
            for(auto& state:ap){ float z=state-k*y; state=y+k*z; y=z; }
            v.feedback=y;
            return blend(x,y,c*.75f);
        }
        case Flange: {
            float y=flanger.get(rate*(.00055f+.004f*b*(1+v.lfo())));
            flanger.put(x+y*.83f*c);
            return .7f*(x+y);
        }
        case Chorus: {
            float y=chorus.get(rate*(.017f+.006f*b*v.lfo()));
            chorus.put(x);
            return blend(x,y,c*.8f);
        }
        case Trem: {
            float wave=v.lfo();
            return x*(1-b*.5f*(1+blend(wave,sat(8*wave),c)));
        }
        case Echo: {
            echoTime+=std::clamp((v.h-echoTime)*.0015f,-.45f,.45f);
            float y=echo.get(echoTime);
            echo.put(x+v.filter(sat(y),v.k)*b*.92f);
            return x+y*c;
        }
        case Room: {
            float y=0;
            for(int i=0;i<6;i++){
                float t=comb[i].tap(combN[i]);
                comb[i].put(x+combDamp[i](t,v.k)*(.46f+.51f*a)); y+=t;
            }
            y*=.22f;
            for(int i=0;i<3;i++){
                float t=diff[i].tap(diffN[i]);
                float w=y+.55f*t; diff[i].put(w); y=t-.55f*w;
            }
            return x+y*c;
        }
        default:return x;
        }
    }
    float tick(float x,float attenuation=1){
        if(!std::isfinite(x)) x=0;
        trim+=drift*(trimTarget-trim);
        x=(x-inputDC(x,dcK))*trim;
        for(int i:order){
            Stage& v=s[i];
            if(!v.on && v.mix==0) continue;
            v.mix=unit(v.mix+(v.on?fade:-fade));
            x=blend(x,effect(i,v,x),v.mix);
            if(!v.mix){
                if(i==Echo) echo.clear();
                if(i==Chorus) chorus.clear();
                if(i==Flange) flanger.clear();
                if(i==Room){ for(auto& r:comb) r.clear(); for(auto& r:diff) r.clear(); }
            }
        }
        master+=drift*(target-master);
        x*=master*attenuation;
        if(!std::isfinite(x)) return 0;
        if(std::abs(x)>.8f) x=std::copysign(.8f+.18f*sat((std::abs(x)-.8f)/.18f),x);
        return x;
    }
};
}
