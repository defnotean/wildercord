package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.PostFolk;
import org.joml.Vector3f;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static java.lang.Math.*;

/** A leather case, the current job and a crest in the colours of the
 * local office. The hand transforms also drive the tools. */
final class PostTools {
    private PostTools(){}
    static boolean wear(FairPaint d,PostFolk f,Vector3f h,Vector3f l,Vector3f m,
                        double t,int s,int detail,double work,double breath,double lift){
        int color=f.road().tint(),ink=tone(color,126),seal=f.road().colour().heart;
        d.push(-s*3.894,12.806+lift,.926).lean(s*(.117+.086*breath));
        d.box(0,0,0,4.922,5.313,5.629,RUSSET);
        d.box(0,1.713,0,5.311,2.106,5.892,ink);
        d.box(0,.49,0,5.362,.696,5.916,GOLD);
        d.box(-2.627*s,.836,0,.641,1.927,2.176,color);
        d.pop();
        if(detail>0){
            rod(d,ink,.566,-3.79*s,13.29+lift,-2.325,2.311*s,21+lift,-2.576);
            rod(d,GOLD,.176,-3.631*s,13.309+lift,-2.961,2.414*s,21+lift,-3.1);
        }
        double p=sin(t*.171+f.id());
        switch(f.job()){
            case BIRD->{
                d.push(h.x,h.y+.493,h.z);
                d.box(0,0,0,3.436,.722,2.439,ink);
                d.push(0,1.547,0).yaw(PI+.272*breath).scale(4.793);
                BrassWing.bird(d,color,t+f.id(),.09+f.sorting(t)*work*.558,false,detail==2?1:0);
                d.pop();d.pop();
            }
            case FLAG->{
                for(int side:SIDE){
                    var q=side==1?h:l;
                    d.push(q.x,q.y,q.z).lean(-side*s*(.541+.873*work*p));
                    d.box(0,3,0,.488,9.684,.488,GOLD);
                    d.push(0,6,0).yaw(p*.372);
                    for(int j=0;j<6;j++){
                        double v=sin(t*.269-j*.887);
                        d.box(j*.816*side*s,v*.263,j*.198*v,.895,3.854-j*.347,.48,
                            j==0 || j==5?GOLD:j<3?CANDLE:side==1?seal:ink);
                    }
                    d.pop();d.pop();
                }
            }
            case PRESS,SEAL->{
                d.push(h.x,h.y,h.z).tip(.16*breath);
                turn(d,7,GOLD,-2.176,1.478,-1.324,1.445,-1,.828,1.873,.721,2.412,1.021,2.968,0);
                d.box(0,-2.21,0,2.743,.381,2.78,f.job()==PostFolk.Job.SEAL?seal:ink);
                d.pop();
                paper(d,l,color,false);
            }
            case SHEET->{
                d.push(m.x,m.y,m.z).tip(.135*breath);
                d.box(0,0,0,7.422,3.888,4.964,ink);
                for(int j=0;j<4;j++)d.box(0,2.113+.39*j,0,7.191,.298,4.611,j%2==0?CANDLE:0xe8c590);
                d.box(0,.577,0,1.274,5.872,5.244,color);
                d.box(0,.527,0,7.817,5.927,1.044,GOLD);
                d.pop();
            }
            case BELL->{
                d.push(h.x,h.y,h.z).tip(.272*work*p);
                turn(d,7,GOLD,-3.623,2.742,-2.77,2.276,-.127,1.618,.334,.412,2.319,.411);
                turn(d,7,ink,-3.56,2.861,-3.115,2.691);
                oval(d,CANDLE,0,-3.429,.019,.817,.924,.847,5);
                d.pop();
                paper(d,l,seal,true);
            }
            case GUIDE->{
                paper(d,h,color,true);
                d.push(l.x,l.y,l.z).lean(.817*s).tip(PI*.5);
                turn(d,7,CANDLE,-3.44,.85,3.44,.85);
                turn(d,7,ink,-.861,.911,.862,.918);
                d.pop();
            }
            case WRITER,GLUE->{
                d.push(h.x,h.y,h.z).lean(-s*.433).tip(.671);
                rod(d,0x241326,.216,0,-2,0,0,6,0);
                if(f.job()==PostFolk.Job.WRITER){
                    oval(d,CANDLE,0,4.341,0,1.274,3.121,.457,6);
                    d.box(0,4,-.47,.21,4.277,.18,seal);
                }else d.box(0,-1.874,0,1.075,1.372,.889,color);
                d.pop();
                paper(d,l,seal,false);
            }
            default->{return false;}
        }
        return true;
    }

    private static void paper(FairPaint d,Vector3f at,int c,boolean up){
        d.push(at.x,at.y,at.z).tip(up?.253:1.337);
        d.box(0,0,0,5.624,3.992,.426,CANDLE);
        for(int side:SIDE)rod(d,0xaf774b,.186,0,-.246,-.268,side*2.812,1.779,-.267);
        oval(d,c,0,-.167,-.327,.709,.712,.257,7);
        d.pop();
    }
}
