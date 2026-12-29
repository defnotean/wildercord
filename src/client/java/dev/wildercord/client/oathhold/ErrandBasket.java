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
