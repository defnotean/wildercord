package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;


import dev.wildercord.world.sites.oathhold.Listener;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

/** The six rooms behind the listeners and a reply carried by a paper bird.
 * Offsets are relative to the organ in world axes. Each flight records
 * its own start tick and seat, never an entity reference on the render thread. */
final class MessengerLoft {
    private MessengerLoft(){}
    static List<Long> gather(Minecraft mc,BlockPos h,double t){
        var result=new ArrayList<Long>();
        for(var a:mc.level.getEntitiesOfClass(OathholdCitizen.class,
                new AABB(h.offset(0,2,-687)).inflate(33,4,6),v->v.flight()!=0)){
            long note=a.flight();
            int id=(int)(note&31);
            double age=t-(note>>>5);
            if(id>0 && id<=Listener.ALL.size() && age>=0 && age<188 && !a.isInvisibleTo(mc.player))result.add(note);
        }
        return result;
    }
    static void draw(FairPaint d,double t,List<Long> letters,boolean fine,boolean night){
        for(int s:SIDE){
            for(int x=7;x<=31;x+=8){
                d.push(x*s,9.519,-23.308);
                console(d,t,s,x,fine,night);
                d.pop();
            }
            for(int bay=0;bay<3;bay++){
                d.push(s*(11+bay*8),10.983,-23.304);
                canopy(d,t,s,bay,fine,night);
                d.pop();
            }
        }
        for(long mark:letters){
            int index=(int)(mark&31)-1;
            if(index>=0 && index<24)carry(d,Listener.ALL.get(index),t-(mark>>>5),night);
        }
    }
    private static void console(FairPaint d,double t,int s,int x,boolean fine,boolean night){
        int enamel=s<0?SKY:CORAL;
        d.box(0,-2.002,0,.59,5.106,.16,INDIGO);
        for(int sign:SIDE){
            rod(d,HONEY,.062,.323*sign,.61,.042,.323*sign,-4.589,.042);
            plume(d,PEACOCK,HONEY,.217*sign,-2.574,0,1.114*sign,-1.329,.177,.316,.71*sign,fine);
        }
        d.push(0,-.452,.118);
        halo(d,.749,.149,fine?10:7);
        glow(d);
        stone(d,enamel,0,0,.07,.641,.849);
        d.push(0,0,.359).lean(s*t*.026+x*.47);
        sun(d,.521,6);
        d.pop();d.pop();
        shard(d,enamel,HONEY,0,-3.931,0,0,-5.418,.148,.433,.23,fine);
        d.stallLight(night);
        if(fine)tassel(d,enamel,0,-5.282,.197,.79,.119*cos(.063*t+x));
    }
    private static void canopy(FairPaint d,double t,int s,int j,boolean fine,boolean night){
        for(int b:SIDE){
            stem(d,BRASS,1.1,5,b*3.71,-3.793,0,.052,b*3.65,-2.833,0,.192,
                b*2.828,-1.621,0,.164,b*1.041,-.277,0,.122,0,0,0,.079);
            if(fine)for(int k=0;k<5;k++){
                double x=(k+1)*.529,y=-x*x*.213;
                plume(d,k%2==0?JADE:BLUE,HONEY,b*x,y,.052,
                    b*(x+.778),min(.788,y+.991),.096,.224,b*.177,true);
            }
            bend(d,HONEY,.048,b*3.447,-3.213,.048,b*2.678,-3.25,.093,
                b*1.916,-2.982,.097,b*.013,-.045,.011);
            glow(d);
            for(int k=0;k<4;k++){
                double x=(k+.48)*.418;
                double dz=.216*sin(t*.038+k+s+j);
                double start=-1.479*x;
                double end=start-.339-k*.318;
                rod(d,HONEY,.035,b*x,start,0,b*x+dz*.72,end,.157);
                d.push(b*x+dz*.72,end-.164,.157).yaw(t*.055+k+j).lean(-dz*.75);
                if(k%2==0)ClockChoir.moon(d,.363,b,false);
                else glint(d,0,0,0,.379,HONEY);
                d.pop();
            }
            d.stallLight(night);
        }
        d.push(0,-2.554,.302).yaw(.314*cos(.071*t+j));
        halo(d,.861,.117,fine?10:7);
        glow(d);
        d.push(0,0,0).lean(t*.063*s);
        sun(d,.712,7);
        d.pop();
        d.pop();
        d.stallLight(night);
    }

    static void carry(FairPaint d,Listener r,double elapsed,boolean night){
        if(elapsed<0 || elapsed>=188)return;
        double q=elapsed/188;
        double x=r.post().lx(),z=r.post().lz()+670;
        int s=r.side();
        double a=sin(PI*q);
        double y=3.87+5.625*a+.346*sin(q*PI*6);
        double depth=z+.416+4.374*a;
        d.push(x*cos(PI*q),y,depth).yaw(-s*PI*.5+.818*s*cos(PI*q)).lean(.217*sin(q*4*PI))
            .scale(min(.896,a*4+.097));
        Swallow.fly(d,elapsed);
        d.pop();
        glow(d);
        for(int j=1;j<=21;j++){
            double u=(elapsed-j*1.086)/188;
            if(u<0)break;
            double phase=elapsed*.157-j*.789;
            double h=3.87+5.625*sin(PI*u)+.346*sin(u*PI*6)+.357*cos(phase);
            d.push(x*cos(PI*u),h,z+.416+4.374*sin(PI*u)+.357*sin(phase)).yaw(phase).lean(phase);
            glint(d,0,0,0,(22-j)*.0088,HONEY);
            d.pop();
        }
        if(elapsed>147)for(int k=0;k<15;k++){
            double v=(elapsed-147)/41;
            double f=2*PI*k/15;
            double w=3.123*v;
            d.push(-x+w*cos(f),4+sin(v*PI)*2.999+w*sin(f),z+.38+1.226*cos(f*3)).lean(f-v*5);
            shard(d,k%2==0?JADE:LIGHT,HONEY,0,0,0,0,(1-v)*.747,0,.121,.121,false);
            d.pop();
        }
        d.stallLight(night);
    }
}
