#include "../app/src/main/cpp/board.hpp"
#include <cassert>
#include <cstdio>
#include <chrono>
#include <random>
using namespace riff;
Patch init(){
    Patch p{};
    for(int i=0;i<Count;i++){
        p[Count*4+i]=i;
        p[4*i+1]=p[4*i+2]=p[4*i+3]=500;
    }
    p[Master]=700; p[Trim]=333; std::fill(p.begin()+Eq,p.end(),500);
    return p;
}
int main(){
    for(int sr:{44100,48000,96000}){
        Board b(sr);
        auto p=init();
        b.configure(p,true);
        for(int i=0;i<sr;i++) assert(b.tick(0)==0);
        assert(b.tick(.5f)>.38f); // no lookahead when bypassed
        for(int id=0;id<Count;id++){
            Board dry(sr);dry.configure(p,true);
            auto q=p;q[4*id]=1;
            if(id==Gate) q[4*id+1]=1000;
            b.configure(q,true);
            double energy=0,diff=0;
            for(int j=0;j<sr;j++){
                float x=(id==Gate?.006f:.21f)*std::sin(2*pi*330*j/sr);
                float y=b.tick(x),d=dry.tick(x);
                assert(std::isfinite(y)&&std::abs(y)<.981f);
                if(j>sr/4){energy+=y*y;diff+=std::abs(y-d);}
            }
            if(!(energy>0 && diff>.1)) printf("failure %d %f %f\n",id,energy,diff);
            assert(energy>0 && diff>.1);
        }
        for(int band=0;band<3;band++){
            const float hz[]={115,750,3300};
            auto response=[&](int value){
                auto q=p;q[Tube*4]=1;q[Tube*4+1]=0;q[Eq+band]=value;
                b.configure(q,true);
                double energy=0;
                for(int n=0;n<sr/2;n++){
                    float y=b.tick(.01f*std::sin(2*pi*n*hz[band]/sr));
                    if(n>sr/4) energy+=y*y;
                }
                return energy;
            };
            double neutral=response(500);
            assert(response(1000)>10*neutral && response(0)<.1*neutral);
        }
        auto q=p;
        q[Echo*4]=1; q[Echo*4+1]=0;
        b.configure(q,true);
        for(int j=0;j<sr;j++) b.tick(0);
        assert(b.tick(.4f)>.3f);
        int tap=int(.045f*sr);
        for(int j=1;j<tap;j++) assert(std::abs(b.tick(0))<.01f);
        float first=b.tick(0); assert(first+b.tick(0)>.14f);
        b.configure(p,true);
        for(int j=0;j<sr;j++) assert(b.tick(0)==0);
        std::mt19937 gen(1234);
        for(int i=0;i<Count;i++) p[4*i]=1;
        auto start=std::chrono::steady_clock::now();
        double e=0;
        for(int block=0;block<1000;block++){
            if(block%10==0){
                for(int i=0;i<Count;i++)
                    for(int j=1;j<=3;j++) p[4*i+j]=gen()%1001;
                for(int j=Eq;j<Words;j++)p[j]=gen()%1001;
                std::shuffle(p.begin()+4*Count,p.begin()+5*Count,gen);
                b.configure(p,block%100==0);
            }
            for(int j=0;j<192;j++){
                float y=b.tick(std::sin(.1f*j)*.3f);
                assert(std::isfinite(y)&&std::abs(y)<=.981f);
                e+=y*y;
            }
        }
        assert(e>0);
        double elapsed=std::chrono::duration<double>(std::chrono::steady_clock::now()-start).count();
        printf("%d Hz: all effects, 192 samples avg %.3f ms, budget %.3f ms\n",sr,elapsed,192000./sr);
    }
}
