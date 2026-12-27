package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;

import dev.wildercord.world.sites.oathhold.FoldRace;
import dev.wildercord.world.sites.oathhold.PaperFleet;
import dev.wildercord.world.sites.oathhold.Season;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import static dev.wildercord.world.sites.oathhold.FoldRace.*;
import static dev.wildercord.world.sites.oathhold.RiverNames.*;

/** A small pair of swans sail the actual cut. The signal over the
 * arch, a halo on the water and the stripes under your feet agree.
 * Follow the large light. A pendant shows the following move. */
record PaddleLights(FoldRace heat,double u,double steer,int awards){
    static PaddleLights watch(Minecraft mc,BlockPos home,Season gate,float f){
        for(var p:mc.level.players()){
            var race=PaperFleet.current(p);
            if(race==null || race.gate()!=gate || !race.home().equals(home) || p.isInvisibleTo(mc.player))continue;
            double x=race.helm(p.getPosition(f).x);
            double strafe=gate.face*p.getDeltaMovement().x;
            return new PaddleLights(race,x,clamp(strafe*2.32,-.531,.531),gilded(card(p)));
        }
        return new PaddleLights(null,0,0,gilded(card(mc.player)));
    }

    double cheer(double t){
        if(heat==null || heat.score()<WIN)return 0;
        return span(t-heat.start(),heat.finish()-6,heat.finish()+7,heat.finish()+34,heat.finish()+51);
    }

    void draw(FairPaint d,Season g,double t,boolean night,int bits){
        d.stallLight(night);
        starter(d,t,g,bits);
        if(heat==null){
            // The boats waiting at the two cleats turn gently with the water.
            for(int s:SIDE){
                d.push(s*2.324,.181+.061*cos(t*.067+s),16.53+s*.841).yaw(-1.082*s+.082*cos(t*.027+s))
                    .scale(.544);
                RescuePaper.boat(d,t,s==1?BLUE:VERMILION,true,s==1?1:awards,0,0,true);
                d.pop();
            }
            return;
        }
        double k=clamp(t-heat.start(),0,heat.finish()+LAP);
        int goal=heat.due(k);
        if(goal<END){
            if(goal<END-1)hoop(d,t,goal+1,false,g,night);
            hoop(d,t,goal,true,g,night);
        }
        panels(d,t,goal,g);
        d.stallLight(night);
        // The pilot leads or follows by the score. At the bend their
        // blue boat yields sideways to the player without jumping lanes.
        double shift=0;
        for(int i=0;i<goal;i++){
            int lead=(heat.otherScore(heat.cross(i))-Integer.bitCount(heat.passed()&((1<<(i+1))-1)));
            int prev=(heat.otherScore(heat.cross(i)-.01)-Integer.bitCount(heat.passed()&((1<<i)-1)));
            shift+=step(k,heat.cross(i),heat.cross(i)+26)*(clamp(lead,-2,2)-clamp(prev,-2,2))*7;
        }
        double otherTime=k-10+shift;
        double y=heat.distance(k),yy=heat.distance(otherTime);
        double x=heat.otherU(otherTime);
        double gap=abs(y-yy);
        if(gap<1.896 && abs(x-u)<1.131){
            double dir=u>1.67?-1:u< -1.67?1:x>u?1:-1;
            double sep=1-step(gap,1.137,1.896);
            x+=(u+dir*1.131-x)*sep;
        }
        x=clamp(x,-2.81,2.81);
        hull(d,t,otherTime,x,yy,false,0);
        hull(d,t,k,u,y,true,steer);
        if(k>heat.finish() && heat.score()>=WIN)parade(d,t,k-heat.finish(),g,night);
    }

    private void hull(FairPaint d,double t,double k,double x,double v,boolean red,double steering){
        double q=step(k,heat.cross(3)+7,heat.cross(4)-7);
        double a=PI*(q-.5);
        double factor=span(k,READY-5,READY+6,heat.finish()-14,heat.finish()+1);
        double power=red?.415:.32;
        double pull=red?steering:.164*(heat.otherU(k+3)-heat.otherU(k-3));
        d.push(x,.146+.032*cos(t*.213+(red?0:2)),v).yaw(a-signum(a)*pull*.797)
            .tip(.071*sin(t*.179)-pull*.093).scale(power);
        double r=clamp(k-READY,0,heat.finish()-READY)*.287;
        int flag=red?0xf20c37:BLUE;
        RescuePaper.boat(d,t,flag,true,red?awards:1,r,r+.086,true);
        // A broad pennant over the stern reads from either bank, even
        // when the full sail is edge on.
        d.push(1.684,2.211,-.467).yaw(PI/2).lean(.057*sin(t*.146)).tip(.048*cos(t*.134));
        d.box(0,.38,0,.042,.813,.041,RIM);
        for(int side:SIDE){
            plume(d,flag,HONEY,0,.223,0,1.12*side,.869,.076,.656,.116*side,false);
            plume(d,flag,flag,0,.219,.045,.879*side,.491,.135,.416,-.087*side,false);
        }
        stone(d,flag,0,.456,0,.636,.733);
        d.pop();
        if(factor>0)for(int s:SIDE)for(int i=0;i<5;i++){
            double f=(t*.078+.211*i+.07*s)%1;
            double z=s*(.497+f*.87),u=1.25+f*2.862;
            d.push(u,-.367,z).yaw(-s*.432);
            d.box(0,.064+.038*sin(f*2*PI),0,(.32+.36*f)*factor,.069,.127-f*.08,i%2==0?0xbcf6ff:JADE);
            d.pop();
        }
        d.pop();
    }

    private void panels(FairPaint d,double t,int j,Season g){
        glow(d);
        double k=t-heat.start();
        for(int i=0;i<8;i++){
            int ink=i<j?(heat.through(i)?JADE:0xad3940):i==j?LIGHT:INDIGO;
            stone(d,ink,(i-3.5)*.746,5.001-.036*pow(i-3.5,2),2.31,.69,.834);
        }
        if(j==END)return;
        int target=heat.target(j);
        int next=j<7?heat.target(j+1):9;
        for(int n=-1;n<=1;n++){
            boolean now=n==target;
            d.push(n*PITCH,3.321+.1*sin(.134*t+n),2.421);
            double r=now?.676:.298;
            if(now){
                halo(d,.789,.127,16);
                for(int s:SIDE){
                    plume(d,HONEY,LIGHT,0,.191,0,.34*s,.924,0,.486,-s*.343,false);
                    if(target!=0)rod(d,LIGHT,.17,target*.476,0,.148,-target*.29,s*.402,.148);
                }
                if(target==0)stone(d,JADE,0,0,0,.841,.969);
            }else stone(d,n==next?g.rgb:INDIGO,0,0,0,r*1.75,r*2.03);
            d.pop();
        }
        double warm=fraction(k,j==0?READY:heat.cross(j-1),heat.cross(j));
        if(warm>0)d.box(-2.395*(1-warm),2.172,2.285,4.79*warm,.116,.157,JADE);
    }

    private void hoop(FairPaint d,double t,int i,boolean due,Season g,boolean night){
        double x=heat.u(i),v=heat.v(i);
        d.push(x,.131+.045*sin(t*.26+i),v);
        if(due)glow(d);
        for(int s:SIDE){
            d.push(s*1.032,0,0).tip(.087*cos(t*.127+s));
            turn(d,8,due?HONEY:PEACOCK,-.246,.134,.13,.196,.237,.136,.41,0);
            glint(d,0,.423,0,due?.201:.106,due?LIGHT:g.rgb);
            d.pop();
        }
        if(due){
            for(int j=0;j<=16;j++){
                double a=PI*j/16.;
                double w=j==0 || j==16?.086:.05;
                d.push(1.051*cos(a),1.493*sin(a),0).lean(a);
                d.box(0,0,0,w,.123+.037*cos(j+t*.223),w,j%2==0?LIGHT:g.rgb);
                d.pop();
            }
            d.push(0,1.822+.081*sin(t*.131),.028);
            switch(g){
                case SNOW -> SilverHart.flake(d,.314);
                case BUD -> LetterCrane.flower(d,.276,false);
                case SUN -> sun(d,.343,8);
                case LEAF -> stone(d,FIRE,0,0,0,.384,.598);
            }
            d.pop();
        }
        d.pop();
        d.stallLight(night);
    }

    private static void parade(FairPaint d,double t,double k,Season g,boolean night){
        glow(d);
        for(int i=0;i<28;i++){
            double q=fraction(k,i*.438,51+i*.396);
            if(q>=1 || q<=0)continue;
            double x=2.784*sin(i*5.331+q*2),y=q*(3.551+6.002*sin(i*.191))+1.537;
            double z=3.111+i*.671;
            if(y<=0)continue;
            d.push(x,y,z).yaw(.053*t+i).scale(.816*sin(PI*q));
            d.box(0,0,0,.367,.516,.354,i%3==0?g.rgb:HONEY);
            d.box(0,.261,0,.386,.096,.378,LIGHT);
            d.box(0,-.237,0,.391,.087,.382,COPPER);
            tassel(d,VERMILION,0,-.253,0,.44,sin(t*.117+i)*.187);
            d.pop();
        }
        d.stallLight(night);
    }

    private static void starter(FairPaint d,double t,Season g,int bits){
        d.push(0,1.014,Season.LINE).tip(-PI*.5).scale(.536);
        d.lean(t*.029);
        sun(d,.814,8);
        d.pop();
        for(int s:SIDE){
            d.push(s*4,2.482,21);
            turn(d,8,OXIDE,-.05,.396,.044,.411,.15,.253,.182,0);
            rim(d,.053,.393,.077,.014,BRASS,8);
            for(var club:Season.PORTS){
                int i=club.ordinal();
                double angle=(i-1.5)*.479;
                boolean perfect=best(bits,club)==8;
                d.push(0,.098,.026*i).lean(angle);
                rod(d,perfect?HONEY:0x894023,.042,0,0,0,0,.664,0);
                plume(d,perfect?HONEY:won(bits,club)?club.rgb:OXIDE,BRASS,
                    0,.503,0,0,1.168,0,.311,.03,false);
                if(won(bits,club))stone(d,perfect?LIGHT:club.rgb,0,.879,.046,.153,.33);
                d.pop();
            }
            d.push(0,.273,.159);
            stone(d,g.rgb,0,0,0,.458,.526);
            d.pop();
            d.pop();
        }
        if(won(bits,g))for(int s:SIDE){
            d.push(6*s,9.125,2.532);
            glint(d,0,0,0,best(bits,g)==8?1:.642,LIGHT);
            d.pop();
        }
    }
}
