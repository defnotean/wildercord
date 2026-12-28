package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.LoftFolk;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import dev.wildercord.world.sites.oathhold.Procession;
import org.joml.Vector3f;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

/** Two empty hands follow the pup's nose. Only a successful delivery
 * moves the roll to these wrists. Its scale matches Rusk's muzzle rig. */
record CrustHands(int id,PlannedSpawn post) implements Procession {
    @Override public String name(){return "Bread for a friend";}
    @Override public LoftFolk.Trade gesture(){return LoftFolk.Trade.HOST;}
    @Override public double local(double t){return t;}
    @Override public LoftFolk.Step step(double t){
        return new LoftFolk.Step(0,0,post.yaw(),span(t,-9,-3,47,56));
    }
    static double clock(long mark,long now,float partial){
        if(mark==0)return Double.NaN;
        long age=now-(abs(mark)-1);
        if(age<0 || age>=(mark<0?11:56))return Double.NaN;
        return mark<0?min(-.001,age+partial-8):age+partial;
    }
    double bite(double t){
        return span(t,10,16,18,24)+span(t,27,33,35,41);
    }
    double chew(double t){
        return span(t,15,17,23,26)+span(t,32,34,40,44);
    }
    double bow(double t){
        return 1.053*span(t,-9,-1,1,12)+.173*bite(t)+.316*span(t,38,45,47,55);
    }
    double gaze(double t){
        return -.211+.324*bite(t)-.134*span(t,38,42,45,49);
    }
    private double toss(double t){
        return span(t,34,43+id%3,46+id%3,55);
    }
    Vector3f reach(LampHands p,int s,boolean lead){
        double t=p.t(),b=bite(t),dip=span(t,-9,-.4,1,11);
        double take=span(t,-9,-2,35,43),salute=toss(t),shift=id%4-.5;
        double wrist=4.437-.958*take+.579*dip;
        double y=15.039+p.lift(),z=-2.849;
        if(lead){
            wrist-=1.548*b;
            y+=3.094*take+4.733*b-3.397*dip+.893*salute;
            z-=take*(5.554-1.939*b+3.22*dip);
        }else{
            wrist+=.558*(1-b);
            y+=take*(2.86+2.987*b)-2.817*dip+salute*(4.44+shift*.751);
            z-=take*(5.063-1.366*b+3.27*dip)+salute*5.411;
            wrist+=salute*(1.875+.811*sin(t*.876+id));
        }
        return new Vector3f((float)(s*(wrist+.283*(1-take)*shift)),
                (float)(y+.133*p.breath()),(float)z);
    }
    void draw(FairPaint d,LampHands p,Vector3f a,Vector3f b,int detail){
        if(p.t()<0 || detail<0)return;
        double t=p.t(),bite=bite(t);
        double size=1-.328*FairPaint.step(t,16,19)-.672*FairPaint.step(t,33,36);
        double x=(a.x+b.x)*.5+.322*sin(t*.22+id);
        double y=(a.y+b.y)*.5+.527+.872*bite;
        double z=(a.z+b.z)*.5-.512;
        if(size>.004){
            d.push(x,y,z).lean(.115*sin(t*.32+id)).tip(.183-.37*bite);
            BasketRope.bun(d,0,0,0,4.138*sqrt(size)/p.size(),detail);
            d.pop();
        }
        if(detail>0)for(int i=0;i<2;i++){
            double u=(t-(i==0?17:34))/7.75;
            if(u<0 || u>=1)continue;
            for(int j=-1;j<=1;j++){
                double r=(.273+j*.051)*(1-u*u);
                d.box(x+j*(2.476*u+.611),y-7*u*u+.391*sin(j*2.35),z-1.649*u,
                    r,r*.868,r*1.283,j==1?0xad5928:0xffd789);
            }
        }
    }
}
