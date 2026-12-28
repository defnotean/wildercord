package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

/** A square of paper rises into a warm octagonal lantern. Its
 * bamboo ribs stay at the corners, even during the opening fold. */
final class FestivalLamp {
    private FestivalLamp(){}
    static final int RICE=0xffefcf,CINNABAR=0xc51529,LAKE=0x056b89;
    static void light(FairPaint d,boolean blue,double u,double t,int detail){
        glow(d);
        int n=detail==0?6:8;
        int colour=blue?LAKE:CINNABAR,hue=blue?0x18d9ee:FIRE;
        double breath=.019*sin(t*.419)+.026*cos(t*.177);
        double r=.373+.031*u+.0095*cos(t*.089),h=.063+.471*u;
        d.push(0,0,0).scale(1,h,1);
        turn(d,n,colour,-1,0,-1,.241,-.856,.316);
        turn(d,n,hue,-.86,.313,-.146,r);
        turn(d,n,blue?0x67f5ff:0xffc13e,-.147,r,.506,r*1.087);
        turn(d,n,blue?0xa8f6ff:0xffdf81,.505,r*1.087,.961,r);
        turn(d,n,RICE,.96,r,.973,0);
        if(detail>0){
            for(int j=0;j<n;j++){
                double a=j*2*PI/n;
                d.push(0,0,0).yaw(a);
                beam(d,colour,.02,.017,0,-.92,.302,0,.508,r*1.1);
                beam(d,HONEY,.019,.017,0,.507,r*1.1,0,1,r);
                if(detail>1){
                    d.push(0,-.116,0).yaw(PI/n);
                    d.push(0,0,r*.96).lean(.785);
                    d.box(0,0,0,.164,.187,.022,colour);
                    d.box(0,0,.013,.105,.141,.021,LIGHT);
                    d.pop();d.pop();
                }
                d.pop();
            }
        }
        rim(d,.974,r+.014,.065,.016,RIM,n);
        rim(d,-.913,.294,.059,.011,RIM,n);
        rim(d,-.956,.266,.074,.01,HONEY,n);
        d.pop();
        if(detail>0){
            oval(d,LIGHT,0,-h,.003,.15,.093+breath,.15,7);
            if(detail>1)tassel(d,blue?JADE:CORAL,0,-h-.055,0,.351*u+.044,.115*cos(t*.13));
        }
    }
    static void fringe(FairPaint d,int side,int z,boolean blue,double t,int lod){
        // Both silk panels turn freely on a rod under the counter roof.
        for(int s:SIDE){
            double x=2.135*s;
            d.push(x,4.902,z*5.426).yaw(z<0?0:PI).tip(.099*sin(t*.049+s*.789)).lean(.053*cos(t*.037+x));
            rod(d,HONEY,.068,-.64,0,0,.64,0,0);
            int base=blue?LAKE:CINNABAR;
            d.box(0,-.854,0,1.02,1.688,.034,base);
            d.box(0,-.176,0,1.04,.072,.042,HONEY);
            d.box(0,-1.535,0,1.04,.053,.044,HONEY);
            for(int k:SIDE){
                d.box(.43*k,-.86,0,.041,1.58,.047,RICE);
                d.box(k*.246,-1.821,0,.473,.273,.027,base);
                if(lod>0)tassel(d,HONEY,.442*k,-1.648,0,.49,.086*cos(t*.1));
            }
            d.push(0,-.83,.024).lean(PI/4);
            d.box(0,0,0,.504,.504,.011,HONEY);
            d.box(0,0,.009,.451,.451,.011,base);
            d.pop();
            d.push(0,-.913,.046);
            for(int u:SIDE){
                d.push(0,0,0).scale(u,1,1);
                plume(d,SNOWCAP,GOLD,0,0,0,.246,.139,.025,.119,.132,false);
                if(lod>0)plume(d,RICE,GOLD,0,0,0,.294,.018,.015,.076,.181,false);
                d.pop();
            }
            d.pop();
            d.pop();
        }
        // A pair of carved red cranes supporting the beam above the counter.
        d.push(0,5.88,5.426*z).yaw(z<0?0:PI);
        d.box(0,0,0,3.74,.788,.265,LEAD);
        for(int s:SIDE){
            d.box(0,.326*s,0,3.817,.069,.321,HONEY);
            d.box(1.818*s,0,0,.081,.763,.324,HONEY);
            d.push(1.29*s,0,.145).lean(PI*.25);
            d.box(0,0,0,.345,.345,.057,blue?JADE:VERMILION);
            d.pop();
            d.push(0,-.131,.156).scale(s,1,1);
            plume(d,GOLD,BRASS,0,0,0,1,.282,.086,.23,.069,lod>1);
            d.pop();
        }
        d.pop();
    }
}
