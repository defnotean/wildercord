package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static java.lang.Math.*;

import org.joml.Vector3f;

/** Cloth around the waist, work carried between the hands. */
final class WorkSmocks {
    private WorkSmocks(){}
    static boolean show(FairPaint d,WashDay f,Vector3f h,Vector3f l,Vector3f m,
                        double t,int s,int detail,double work,double breath,double lift){
        var a=f.lane();
        int c=a.primary(),r=a.contrast(),ink=tone(c,111);
        double phase=.266*t+f.id();
        d.push(0,13.471+lift,-2.697);
        d.box(0,-1.681,0,8.224,4.931,.811,ink);
        d.box(0,-2.441,-.24,8.291,2.879,.613,c);
        d.box(0,-3.731,-.31,8.283,.496,.623,GOLD);
        d.box(0,-.448,-.11,8.446,.641,1.027,r);
        d.box(-s*2.119,-1.418,-.641,2.383,2.181,.721,OXIDE);
        d.box(-s*2.119,-1.106,-.881,2.462,1.071,.392,BRASS);
        if(detail>0){
            for(int j=-1;j<=1;j++)d.box(-s*2.119+j*.603,-1.436,-1.091,.323,.621,.091,SILK);
            rod(d,c,1.547,3.611*s,6.819,0,-1.946*s,.152,-.584);
            rod(d,GOLD,.302,2.943*s,6.819,-.641,-2.328*s,.293,-1.216);
            d.box(.18*s,3.578,-1.115,1.391,1.291,.571,r);
        }
        d.pop();
        switch(a.craft()){
            case RYE->{
                d.push(m.x,m.y-.047,m.z).lean(atan2(s*(h.y-l.y),s*(h.x-l.x)));
                d.box(0,0,0,9.581,.661,5.859,OXIDE);
                d.push(0,.447,0).scale(8.44);
                MarketPacks.stock(d,a,phase,detail,0);
                d.pop();d.pop();
            }
            case ROSE->{
                for(int j=-1;j<=1;j++){
                    double u=j*1.062,lifted=h.y+(1+.31*cos(phase+j))*j;
                    rod(d,MOSS,.222,l.x,l.y-1.9,l.z,h.x+u,lifted,h.z+.437*j);
                    d.push(h.x+u,lifted,h.z+.437*j).scale(6.487).tip(-.691);
                    MarketPacks.flower(d,j==1?SILK:r,detail);
                    d.pop();
                }
            }
            case SAIL->{
                for(int k=-1;k<=1;k++){
                    double u=2.27*k;
                    bend(d,SILK,.189,h.x+u,h.y,h.z,m.x+u,m.y-2.35,m.z-.291,l.x+u,l.y,l.z);
                }
                d.push(m.x,m.y-2.31,m.z-.779).scale(7.553).yaw(s*.552);
                MarketPacks.fish(d,c,detail);d.pop();
                d.box(h.x,h.y+.551,h.z,5.153,.662,.607,COPPER);
                d.box(l.x,l.y-.12,l.z,5.194,.676,.617,COPPER);
            }
            case SOAP->{
                d.push(h.x,h.y+.291,h.z);
                d.box(0,0,0,2.631,1.552,2.188,brighten(c,111));
                d.box(0,0,0,.517,1.656,2.273,r);
                d.pop();
                d.push(l.x,l.y-.272,l.z);
                d.box(0,0,0,3.613,.957,5.673,SILK);
                d.box(0,-1.051,-2.807,3.338,2.414,.394,r);
                d.pop();
                if(detail>0)for(int i=0;i<3;i++){
                    double q=(t*.054+i/3.)%1;
                    double radius=.449*sin(PI*q);
                    d.box(h.x+sin(q*4.41+i),h.y+1.437+q*4.141,h.z,radius,radius,radius,LIGHT);
                }
            }
            case CITRUS->{
                d.push(l.x,l.y-.911,l.z).scale(8.548);
                MarketPacks.vase(d,GOLD,c,detail);
                d.pop();
                rod(d,OXIDE,.374,h.x,h.y+.498,h.z,l.x,l.y+2.636,l.z-.532);
                d.box(l.x,l.y+2.686,l.z,1.332,.982,1.416,VERMILION);
            }
            case LAMP->{
                d.push(h.x,h.y-.161,h.z).scale(8.381).lean(.081*cos(phase));
                MarketPacks.lamp(d,r,detail);d.pop();
                d.box(l.x,l.y,l.z,.718,5.133,.801,GOLD);
                d.box(l.x,l.y+2.636,l.z,1.307,1.291,1.331,SILK);
            }
            case SCREEN->{
                d.push(l.x-1.62*s,l.y,l.z).tip(-.114);
                d.box(0,0,0,6.64,.551,7.102,OXIDE);
                d.box(0,.341,0,6.126,.441,6.391,SILK);
                for(int i=-1;i<=1;i++)d.box(1.284*i,.626,0,.842,.187,4.297+i*.377,INDIGO);
                d.pop();
                d.box(h.x-.968*s,h.y,h.z,3.819,1.221,1.992,OXIDE);
                d.box(h.x-.968*s,h.y-.656,h.z,3.914,.363,1.991,c);
            }
            case RUG->{
                d.push(l.x,l.y,l.z).tip(.707);
                turn(d,7,c,-3.401,0,-3.367,1.474,3.278,1.474,3.312,0);
                for(int j:SIDE)rim(d,j*2.138,1.497,.534,.103,SILK,7);
                d.pop();
                d.push(h.x,h.y,h.z).lean(s*(.114+work*(.493+.301*sin(phase))));
                d.box(0,.361,0,.582,5.751,.633,OXIDE);
                d.box(0,3.192,0,2.512,2.638,.749,RUSSET);
                d.box(0,3.271,0,1.771,1.719,.831,BRASS);
                d.pop();
            }
        }
        return true;
    }
}
