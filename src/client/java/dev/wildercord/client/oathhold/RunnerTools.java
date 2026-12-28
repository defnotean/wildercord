package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.RingRunner;
import org.joml.Vector3f;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

/** A pair of running tags over the shoulder and the tools of the
 * receiving house. Tools and elbows follow the same moving grips. */
final class RunnerTools {
    private RunnerTools(){}
    private static final int[] SIDES={-1,1};
    static void draw(FairPaint d,RingRunner runner,Vector3f hand,Vector3f off,Vector3f m,
                     double t,int lead,int detail,double lift,double speed){
        double angle=atan2((hand.y-off.y)*lead,abs(hand.x-off.x));
        int ink=runner.sign().color,deep=tone(ink,128);
        boolean close=detail>1;
        d.push(-lead*6.06,22.58+lift,0).lean(.136*lead);
        d.box(0,.09,0,5.19,1.31,5.68,deep);
        d.box(0,.818,0,4.44,.623,5.19,ink);
        d.box(0,.04,-2.93,1.829,2.61,.43,SILK);
        d.box(0,-.516,-3.21,1.09,1.16,.188,GOLD);
        if(detail>0)for(int s:SIDES){
            double dx=s*1.33,dy=-.11,dz=2.33;
            for(int i=1;i<=6;i++){
                double z=2.33+i*(.44+1.109*speed);
                double x=s*1.33+lead*.18*i+.14*i*cos(t*.195-i*.62+s);
                double y=-i*(1.17-.643*speed)+.13*i*sin(t*.21-i*.528+s);
                beam(d,i==5?GOLD:s>0?ink:SILK,.411,.075,dx,dy,dz,x,y,z);
                dx=x;dy=y;dz=z;
            }
        }
        d.pop();
        d.push(off.x,off.y,off.z);
        switch(runner.sign()){
            case BELL -> {
                turn(d,8,OXIDE,-2,.137,-1.89,1.392,1.751,1.491,1.966,.116);
                for(int i=0;i<6;i++)rim(d,-1.53+.573*i,1.848,.56,.188,i%4==0?ink:SILK,8);
                rod(d,SILK,.215,0,0,0,hand.x-off.x,hand.y-off.y,hand.z-off.z);
                d.push(hand.x-off.x,hand.y-off.y,hand.z-off.z).lean(-.31*lead);
                turn(d,8,GOLD,-.42,1.395,.155,.999,1.118,.641,1.438,.18);
                d.box(0,-.562,0,.763,.713,.763,COPPER);d.pop();
            }
            case SHOE -> {
                for(int j:SIDES){
                    for(int i=1;i<=6;i++){
                        double x=PI*i/7,y=PI*(i-1)/7;
                        beam(d,i%3==1?COPPER:STEEL,.421,.364,j*1.821*sin(x),-2.48*cos(x),0,
                            j*1.821*sin(y),-2.48*cos(y),0);
                        if(close)oval(d,GOLD,j*1.821*sin(x),-2.48*cos(x),-.32,.18,.18,.164,5);
                    }
                }
                d.push(hand.x-off.x,hand.y-off.y,hand.z-off.z).lean(lead*.28);
                d.box(0,.61,0,.351,5.27,.353,RUSSET);
                d.box(0,2.38,0,2.958,1.171,1.264,STEEL);d.pop();
            }
            case BLADE -> {
                d.push(0,0,0).lean(-.318*lead);
                d.box(0,0,.328,.531,6.49,.585,OXIDE);
                d.box(0,2.31,.328,3.236,.59,.788,GOLD);
                d.box(0,6.861,.328,1.678,8.736,.547,ASH);
                d.box(-lead*.833,6.861,.328,.293,8.767,.469,SNOWCAP);
                d.box(0,11.62,.328,.784,.864,.527,SNOWCAP);d.pop();
                d.box(hand.x-off.x,hand.y-off.y,hand.z-off.z,2.617,.942,1.491,STEEL);
            }
            case BOW -> {
                for(int j=-1;j<=1;j++){
                    d.push(0,0,0).lean(j*.144-lead*.086);
                    d.box(0,.411,0,.193,13.112,.193,RUSSET);
                    if(close){
                        for(int s:SIDES)plume(d,ink,GOLD,0,4.63,0,s*.46,7.19,.119,.64,s*.54,false);
                    }else d.box(0,5.749,0,.839,2.522,.372,ink);
                    d.box(0,-6.148,0,.467,.773,.493,STEEL);d.pop();
                }
                rod(d,SILK,.111,0,0,0,hand.x-off.x,hand.y-off.y,hand.z-off.z);
                d.box(hand.x-off.x,hand.y-off.y,hand.z-off.z,1.332,1.908,1.472,GOLD);
            }
            case APPLE -> {
                d.push(0,.218,0).tip(-.624);
                turn(d,10,OXIDE,-1.214,.061,-1.17,2.173,.472,2.544,.478,.02);
                rim(d,.46,2.619,.412,.144,GOLD,10);
                for(int i=-1;i<=1;i++){
                    d.push(i*1.351,.474,0).yaw(PI*.17);
                    turn(d,6,i==0?CANDLE:ink,0,.941,.518,.884,.534,.027);d.pop();
                }
                d.pop();
                d.push(hand.x-off.x,hand.y-off.y,hand.z-off.z).lean(lead*-.513);
                d.box(0,0,0,.252,5.519,.252,OXIDE);
                for(int i=0;i<4;i++)rim(d,-2.58+.306*i,.733,.251,.08,COPPER,6);
                d.pop();
            }
            default -> {}
        }
        d.pop();
        if(runner.sign()==RingRunner.Sign.CUP){
            d.push(m.x,m.y,m.z).lean(angle).lean(PI/2);
            double r=.5*hand.distance(off);
            turn(d,10,SNOWCAP,-r,.063,-r,1.686,r,1.686,r,.063);
            for(int s:SIDES)rim(d,s*(r-1.29),1.753,.59,.064,ink,10);
            d.pop();
        }else if(runner.sign()==RingRunner.Sign.POT){
            d.push(m.x,m.y,m.z).lean(angle);
            turn(d,10,OXIDE,-2.461,.201,-2.412,2.83,-.93,3.891,1.063,3.46);
            rim(d,1.062,3.63,.487,.15,GOLD,10);
            turn(d,10,COPPER,1.114,3.518,1.97,1.118,1.981,.04);
            d.box(0,2.08,0,1.641,.814,1.642,DARK);
            for(int s:SIDES)d.box(s*4.19,.16,0,1.61,.628,1.19,STEEL);d.pop();
        }
    }
}
