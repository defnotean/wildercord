package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.SillFolk;
import org.joml.Vector3f;
import static dev.wildercord.client.oathhold.CrownWorkshop.PAIR;

import static dev.wildercord.client.oathhold.WindowDress.*;

/** Six ways of carrying things. Some people need both hands, others
 * have an arm free to talk. Put the heavy loads on shoulders or a
 * waist strap so they swing with the body rather than the forearm. */
final class ErrandBasket {
    private ErrandBasket(){}
    static void pack(FairPaint d,LampHands h,SillFolk f,int c,int k){
        switch(f.job()){
            case DANCER->{
                for(int j=-3;j<=3;j++){
                    d.push(j*1.364,.732,-4.117).lean(.244*cos(h.t()*.179+j));
                    rod(d,GOLD,.182,0,0,0,0,-1.371+abs(j)*.209,0);
                    d.box(0,-1.344+abs(j)*.208,0,.768,.856,.362,GOLD);
                    d.pop();
                }
                double v=.781*h.speed()*sin(h.stride());
                for(int s:PAIR)plume(d,CLARET,GOLD,0,2.08,4.172,s*(5.616+v),-4.116+s*v,8.667,3.101,.772*s,k>0);
            }
            case ROWER->{
                for(int i=0;i<(k>0?3:1);i++){
                    d.push(-5.677,5.838,1.516+i*.483).yaw(PI).scale(1,1.366,1);
                    halo(d,3.099+.576*i,.749,10);
                    d.pop();
                }
                d.box(-8.921,2.438,1.726,1.023,6.599,1.157,STRAW);
                d.box(-8.921,1.724,1.726,1.206,1.377,1.379,CLARET);
                d.box(0,8.871,.158,11.781,1.762,9.013,CLARET);
                if(k>0){
                    for(int j=0;j<3;j++)d.box(0,6.917-j*2.024,-3.919,8.91,.943,.383,LINEN);
                    d.box(0,4.998,-4.175,7.923,5.935,.362,c);
                    for(int j=0;j<3;j++)d.box(0,6.917-j*2.024,-4.401,7.967,.787,.245,LINEN);
                }
            }
            case PORTER->{
                for(int s:PAIR)beam(d,SADDLE,1.359,.763,s*3.933,10.334,-3.989,s*3.295,2.099,-4.297);
                d.box(0,5.018,6.693,11.931,11.258,6.296,WALNUT);
                d.box(0,7.881,6.991,12.245,5.799,6.732,SADDLE);
                for(int s:PAIR){
                    d.box(s*3.953,5.431,7.037,1.112,11.151,7.115,OXIDE);
                    d.box(s*3.953,5.157,10.691,1.621,1.626,.468,GOLD);
                }
                d.box(0,11.816,6.672,8.427,2.447,5.412,STRAW);
                d.box(.782,11.906,6.642,.719,2.615,5.616,LINEN);
                if(k>0){
                    d.push(-.94,8.321,10.539).lean(.244).yaw(PI);
                    letter(d,1);d.pop();
                    d.push(0,9.786,5.329).tip(-h.speed()*.393);
                    plume(d,CLARET,GOLD,4.991,0,.304,7.634+.68*cos(h.t()*.26),-4.388,3.111,2.045,-.412,true);d.pop();
                }
            }
            case READER,BLOOMS->{
                beam(d,SADDLE,1.351,.919,-3.984,10.196,-4.151,4.427,1.083,-4.494);
                beam(d,SADDLE,1.146,.667,-3.889,10.336,4.237,4.441,.974,4.137);
                d.box(4.677,1.69,.783,3.826,5.443,6.821,WALNUT);
                d.box(6.311,2.494,.871,1.492,3.423,7.085,SADDLE);
                d.box(7.182,2.469,.754,.367,1.166,1.438,GOLD);
            }
            case LUNCH->{
                d.box(0,1.001,0,11.22,1.763,8.688,LINEN);
                for(int s:PAIR)plume(d,SILK,LINEN,0,1.063,4.483,4.734*s,-1.003+.933*s,7.026,2.67,.361*s,false);
            }
            default->{}
        }
    }
    static void draw(FairPaint d,LampHands h,SillFolk f,Vector3f a,Vector3f b,int k){
        var m=a.lerp(b,.5F,new Vector3f());
        double t=h.t(),w=f.workTime(t),stride=h.speed()*sin(h.stride());
        switch(f.job()){
            case READER->{
                d.push(m.x,m.y-1.456,m.z-1.211).lean(-.107+.043*stride);
                for(int j=0;j<(k==0?3:4);j++){
                    int ink=switch(j){case 0->CLARET;case 1->MOSS;case 2->WALNUT;default->VERMILION;};
                    d.push(.19*cos(j),j*1.653,0).yaw(.068*cos(j*3.376));
                    d.box(0,0,0,7.227,1.663,5.251,ink);
                    d.box(.272,0,-.18,6.894,1.109,5.311,LINEN);
                    if(k>0)for(int s:PAIR)d.box(-3.481,0,s*1.672,.432,1.717,.518,GOLD);
                    d.pop();
                }
                d.pop();
            }
            case LUNCH->{
                d.push(m.x,m.y-.097,m.z-1.324).scale(1,.998,.847);
                turn(d,10,SADDLE,-2.044,0,-2.042,3.861,1.576,4.794,1.588,0);
                if(k>0){
                    for(int i=0;i<12;i++){
                        d.push(0,0,0).yaw(i*PI/6);
                        beam(d,STRAW,.429,.423,0,-1.793,3.912,0,1.444,4.78);
                        d.pop();
                    }
                    for(int i=0;i<4;i++)rim(d,i*.804-1.844,3.916+i*.203,.412,.093,STRAW,10);
                }
                rim(d,1.709,4.874,.381,.168,LINEN,10);
                d.push(0,1.85,-4.719).scale(1,.745,1).lean(PI/4);
                d.box(0,0,0,2.986,2.986,.391,SILK);
                d.box(-.491,-.491,-.239,1.429,1.429,.136,CORAL);
                d.pop();
                turn(d,10,STRAW,1.739,4.928,2.351,4.728,3.598,1.911,3.629,0);
                rim(d,2.47,4.367,.319,.163,SADDLE,10);
                d.box(0,4.024,0,1.986,.946,1.943,WALNUT);
                d.pop();
            }
            case DANCER->{
                double open=.47+.502*(.5+.5*cos(w));
                d.push(b.x,b.y+.88,b.z-1.243).lean(-.671+.124*sin(w)).tip(.246);
                for(int i=-4;i<=4;i++){
                    d.push(0,0,0).lean(i*.303*open);
                    plume(d,i%2==0?LINEN:0xffb67c,CLARET,0,1.014,-.016*i,0,6.32,-.019*i,2.203*open,.042,k>0);
                    d.box(0,3.839,-.28-.019*i,1.329*open,.963,.126,CLARET);
                    rod(d,GOLD,.166,0,0,0,0,3.517,-.319);
                    d.pop();
                }
                d.box(0,-.916,0,.433,3.416,.411,SADDLE);
                d.box(0,0,0,1.178,1.164,.894,GOLD);
                d.pop();
            }
            case ROWER->{
                bend(d,STRAW,.984,-6.047,19.943+h.lift(),.831,a.x,a.y,a.z,a.x+1.613,a.y-3.743,a.z+.472);
                d.box(a.x+1.521,a.y-3.652,a.z+.421,1.161,1.642,1.052,CLARET);
            }
            case PORTER->{
                d.push(b.x+.373,b.y+1.619,b.z-1.018).lean(.271+.142*h.breath()).yaw(.48);
                letter(d,k);d.pop();
            }
            case BLOOMS->{
                d.push(m.x,m.y,m.z-1.35).lean(-.357+.031*stride);
                turn(d,7,LINEN,-3.128,1.88,-.497,1.33,3.79,4.262,3.81,0);
                rim(d,-.271,1.556,.803,.27,CLARET,7);
                for(int i=0;i<5;i++){
                    d.push(0,3.271,0).yaw(i*PI*.4);
                    plume(d,JADE,LINEN,0,0,-1.282,0,i%2==0?3.816:2.917,-5.376,1.926,.107,k>0);
                    d.pop();
                }
                for(int i=0;i<4;i++){
                    d.push((i%2-.5)*3.678,4.48+(i/2)*2.312,(i/2-.5)*2.91).tip(.119+.151*i).scale(1.312);
                    flower(d,i==1?SNOWCAP:i==2?CLARET:CORAL,k);d.pop();
                }
                d.pop();
            }
            default->throw new IllegalArgumentException();
        }
    }
    private static void letter(FairPaint d,int k){
        d.box(0,0,0,5.866,3.693,.566,LINEN);
        if(k>0)bend(d,STRAW,.191,-2.799,1.686,-.34,0,-.219,-.34,2.799,1.686,-.34);
        oval(d,CLARET,0,-.246,-.376,.661,.682,.211,6);
    }
}
