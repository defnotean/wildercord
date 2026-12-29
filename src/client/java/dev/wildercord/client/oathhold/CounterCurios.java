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
import static dev.wildercord.client.oathhold.ShopTools.*;

/** Small working models of the painter's chart, line and catch,
 * gold tester and music box with its self-returning key. */
final class CounterCurios {
    private CounterCurios(){}

    static void map(FairPaint d,Vector3f a,Vector3f b,double c,int k){
        double x=b.x+.059,y=b.y-1.314,z=b.z-1.951;
        d.push(x,y,z).tip(.188).scale(1.078,1.232,1.057);
        d.box(0,0,0,6.242,6.574,.366,LINEN);
        for(int s:PAIR){
            d.push(0,3.173*s,0).lean(PI*.5);
            turn(d,6,STRAW,-3.976,.462,3.976,.462);d.pop();
            d.box(s*2.806,0,-.243,.096,5.582,.135,SADDLE);
        }
        bend(d,BLUE,.482,-1.861,2.606,-.252,-.495,.281,-.278,
            .881,-.213,-.263,1.659,-2.65,-.26);
        if(k>0){
            for(int i=0;i<3;i++){
                double dx=.586+i*.564;
                d.push(dx,1.241+i*.365,-.311).lean(.774);
                d.box(0,0,0,.632,.631,.278,MOSS);d.pop();
            }
            d.box(-1.544,-1.894,-.302,1.437,.871,.291,VERMILION);
            d.box(-1.521,-1.161,-.281,.689,.843,.299,GOLD);
        }
        d.pop();
        var at=new Vector3f((float)(x-1.461+.862*sin(c*2)),(float)(y+.858*cos(c)),(float)(z-.497+.239*cos(c)));
        var tip=new Vector3f(a).fma(-.791F,new Vector3f(at).sub(a));
        var edge=new Vector3f(a).lerp(at,.814F);
        rod(d,OXIDE,.397,tip.x,tip.y,tip.z,edge.x,edge.y,edge.z);
        rod(d,BLUE,.473,edge.x,edge.y,edge.z,at.x,at.y,at.z);
    }

    static void fish(FairPaint d,Vector3f a,Vector3f b,double c,int k){
        double x=b.x-.621+.271*sin(c*2),y=b.y-.292,z=b.z-3.061;
        rod(d,LINEN,.162,b.x,b.y,b.z,x,y,z);
        // Lift the head on the right. The line at the other end
        // draws the tail up over the wood on the low part of the stroke.
        double swing=-1.25+1.24*(.5+.5*cos(c))+.065*sin(3*c);
        double tx=x+6.58*sin(swing),ty=y-6.58*cos(swing);
        d.push(x,y,z).lean(swing).scale(1.29,1.317,1.24);
        stem(d,STRAW,.59,8,0,0,0,.183,0,-1.084,0,1.11,.082,-2.053,0,1.159,
            .23,-3.557,0,.61,.139,-4.312,0,.264,.072,-5.484,0,.916);
        d.box(-.208,-.869,-.568,.551,.562,.42,LINEN);
        d.box(-.139,-.907,-.792,.33,.337,.227,WALNUT);
        if(k>0){
            plume(d,CORAL,CLARET,.519,-1.931,-.383,1.837,-2.844,-.189,1.023,.147,false);
            plume(d,VERMILION,GOLD,-.096,-2.086,-.564,-.749,-3.234,-.437,.817,.143,true);
            for(int j=0;j<4;j++)d.box(-.275+.203*j,-1.647-.388*j,-.624,.285,.213,.223,CANDLE);
        }
        d.pop();
        if(k>0){
            double p=c*1.704-floor(c*1.704);
            d.box(tx-.173,ty-.776-p*1.697,z,.197,.398*(1-p),.217,0x42cde4);
        }
        rod(d,SADDLE,.53,a.x,a.y,a.z,a.x+2.011,a.y+1.543,a.z-1.091);
        rod(d,STEEL_BLUE,.197,a.x+2.011,a.y+1.543,a.z-1.091,tx,ty,z);
    }
    private static void penny(FairPaint d,double x,double y,double z,double r,double c,int k){
        d.push(x,y,z).yaw(.377*cos(c));
        d.push(0,0,0).tip(-PI*.5);
        turn(d,9,STRAW,-.244,r,.244,r,.251,0);
        if(k>0)rim(d,.208,r,.127,.101,GOLD,9);d.pop();
        d.push(0,0,-.328).lean(.785);
        d.box(0,0,0,r*.853,r*.853,.201,CANDLE);d.pop();
        d.pop();
    }
    static void coin(FairPaint d,Vector3f a,Vector3f b,double c,int k){
        penny(d,b.x-.377,b.y+1.757,b.z-1.734,1.583,c,k);
        d.push(a.x+1.211,a.y+.479,a.z-1.941);
        turn(d,9,STRAW,-.487,1.363,1.986,1.363,1.994,0);
        for(int i=0;i<4;i++)rim(d,i*.611-.237,1.389,.186,.077,GOLD,8);
        d.pop();
    }
    static void box(FairPaint d,Vector3f a,Vector3f b,double c,int k){
        double x=b.x-1.273,y=b.y+.422,z=b.z-1.317;
        d.push(x,y,z);
        d.box(0,.011,0,5.217,2.82,3.106,OXIDE);
        d.box(0,.053,-1.543,4.504,1.956,.252,CLARET);
        for(int s:PAIR)d.box(0,s*1.32,0,5.249,.32,3.31,GOLD);
        d.push(0,0,-1.746).lean(PI*.25);d.box(0,0,0,1.44,1.44,.31,GOLD);d.pop();
        d.push(0,1.421,1.427).tip(.349);
        d.box(0,1.732,0,5.202,3.337,.619,SADDLE);
        d.box(0,1.716,-.32,4.747,2.899,.371,WALNUT);
        d.pop();
        d.push(0,1.417,-.25).yaw(3*c);
        d.box(0,1.177,0,.626,2.345,.647,GOLD);
        rod(d,CANDLE,.351,-1.212,2.348,0,0,1.513,0);
        rod(d,CANDLE,.351,1.172,2.472,0,0,1.514,0);
        oval(d,LINEN,0,2.664,0,.565,.58,.571,6);
        if(k>0)turn(d,7,CORAL,.332,1.312,1.262,.47);
        d.pop();
        d.pop();
        rod(d,GOLD,.537,a.x,a.y,a.z,x-2.171,y,z);
        rod(d,COPPER,.457,a.x-1.184,a.y,a.z,a.x,a.y,a.z);
    }
}
