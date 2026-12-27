package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.SandCard;
import dev.wildercord.aura.world.FencingPass;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

/** A pair of painted river carp cross the sand with the fighters.
 * One wears the red corner, the other wears blue. At each yield the
 * scales turn gold and another pearl settles under the winner. */
final class SandPaint {
    private SandPaint(){}
    private static final int RICE=0xffedc6,TEA=0x915337,INK=0x4a3234;
    private static final int[] SIDE={-1,1};
    static int colour(int side){return side==0?0xb51f37:0x154b9b;}
    static int silk(int side){return side==0?0xfa6543:0x42b9c8;}
    static int timeToYield(SandCard q){
        int last=q.pass().duration();
        for(int t=last-1;t>last-83 && t>0;t--){
            var b=q.pass().cue(t);
            if(b!=null && b.cue()==FencingPass.Cue.YIELD)return t;
        }
        return last;
    }

    record Mark(SandCard bout,double age,int yield){
        static Mark of(SandCard q,double time){
            if(q==null || time>q.start()+q.pass().duration()+5)return null;
            return new Mark(q,time-q.start()-1,timeToYield(q));
        }
        boolean won(int seat){return seat==bout.pass().winner() && age>yield;}
        int score(int seat){return bout.points(seat)+(won(seat)?1:0);}
        double pulse(int seat){return won(seat)?span(age,yield,yield+4,yield+9,yield+27):0;}
    }

    static void draw(FairPaint d,Mark mark,double time,boolean fine){
        var q=mark.bout();
        double size=q.lane()==0?1:.859;
        double t=time*.059;
        d.push(.5,1.011,SandCard.row(q.lane())).scale(size,1,size);
        // Grounded pigment. Leave actual sand under both sets of feet.
        int n=fine?64:36;
        band(d,0,5.831,0,5.55,TEA,n);
        band(d,.003,5.797,.003,5.642,RICE,n);
        band(d,.002,3.596,.002,3.473,TEA,n);
        band(d,.006,3.558,.006,3.503,GOLD,n);
        for(int k=0;k<32;k++){
            d.push(0,.004,0).yaw(k*PI/16);
            d.box(0,0,5.719,k%4==0?.27:.136,.012,k%4==0?.629:.288,k%4==0?INK:TEA);
            if(k%4==0){
                d.push(0,.009,6.006).yaw(PI/4);
                d.box(0,0,0,.414,.014,.414,GOLD);
                d.box(0,.007,0,.242,.021,.242,INK);
                d.pop();
            }
            d.pop();
        }
        for(int i=0;i<2;i++){
            double pulse=mark.pulse(i);
            d.push(0,.022,0).yaw(i*PI+.118*sin(t*.421)+.07*pulse);
            carp(d,i,t+.33*i,pulse,fine);
            d.pop();
            d.push(0,.018,0).yaw(i*PI);
            // A gold scallop in front of each corner. Pair of scoring stones.
            for(int j=0;j<2;j++){
                boolean filled=mark.score(i)>j;
                d.push(-3.111,0,-.512+j*1.024).scale(1+pulse*.174);
                band(d,0,.44,0,.001,INK,14);
                band(d,.004,.39,.004,.001,GOLD,14);
                band(d,.01,.314,.01,.001,filled?CANDLE:colour(i),14);
                if(filled){
                    d.push(0,.025,0).yaw(.7854);
                    d.box(0,0,0,.324,.017,.324,0xffffee);
                    d.pop();
                }
                d.pop();
            }
            d.pop();
        }
        d.pop();
    }

    private static void carp(FairPaint d,int i,double t,double flash,boolean fine){
        int c=colour(i),edge=silk(i);
        int back=brighten(c,(int)(flash*87));
        int stripe=flash>.51?GOLD:RICE;
        int steps=fine?22:15;
        for(int k=0;k<steps;k++){
            double u=(double)k/(steps-1),a=-1.154+2.177*u;
            double w=.165+.698*sin(pow(u,.61)*PI);
            double r=4.581+.219*sin(5.51*u+t)*u;
            double length=(11.686/steps);
            d.push(0,0,0).yaw(a);
            d.box(0,.007,r,length,.014,w*1.6+.117,INK);
            d.box(0,.015,r,length,.012,w*1.6,back);
            if(k>=1 && k<=steps-3){
                int hue=k%4==2 || k%6==4?stripe:edge;
                d.box(0,.025,r-w*.314,length*.83,.013,w*.693,hue);
                if(fine){
                    d.push(0,.032,r+w*.283).yaw(.672);
                    d.box(0,0,0,length*.38,.011,w*.664,k%3==1?stripe:GOLD);
                    d.pop();
                }
            }
            d.pop();
        }
        d.push(0,.038,0).yaw(-.924);
        d.box(-.107,0,4.577,1.043,.023,1.103,back);
        for(int s:SIDE){
            d.box(-.324,.019,4.568+s*.461,.227,.026,.219,CANDLE);
            d.box(-.339,.029,4.562+s*.46,.135,.029,.149,STEEL);
            d.push(.79,.025,4.598+s*.679).yaw(-s*(.312+sin(t)*.139));
            d.box(.434,0,0,1.06,.013,.398,edge);
            d.box(.293,.011,0,.692,.012,.109,GOLD);
            d.pop();
            if(fine){
                d.push(-.573,.008,4.596+.24*s).yaw(.671*s);
                d.box(-.306,0,0,.72,.013,.061,TEA);
                d.box(-.692,.01,0,.176,.014,.176,GOLD);
                d.pop();
            }
        }
        d.pop();
        d.push(0,.039,0).yaw(1.03);
        for(int s:SIDE){
            d.push(.16,0,4.575+.223*sin(t+5.51)).yaw(.207*sin(t*1.16)+s*.491);
            d.box(.513,0,0,1.186,.027,.338,back);
            d.box(.638,.013,0,1.219,.016,.175,edge);
            d.box(1.071,.028,0,.378,.016,.182,stripe);
            d.pop();
        }
        d.pop();
    }
}
