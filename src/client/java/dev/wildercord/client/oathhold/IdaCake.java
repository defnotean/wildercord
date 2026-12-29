package dev.wildercord.client.oathhold;

import dev.wildercord.folk.IdaPlate;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import org.joml.Vector3f;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

/** Ida cradles the tin, blows out the candle and offers this day's piece.
 * Both grips and the prop sample the same captured instant. Late observers
 * see only the remaining part of the action. */
final class IdaCake {
    private IdaCake(){}
    private static final int TIN=0x93bbbe,GLAZE=0xffefcd,CRUST=0xcf772c,
        CRUMB=0xffc86e,JAM=0xc22553,BERRY=0xd83735,WAX=0x5bb5c5;
    private static final double ARC=2*PI/7;

    static int frame(OathholdCitizen actor,double time){
        long stamp=IdaPlate.mark(actor);
        double t=time-(stamp>>>4);
        return stamp<0 || t<0 || t>=IdaPlate.LENGTH?0:(((int)(16*t)+1)<<4)|(int)(stamp&15);
    }
    private static double elapsed(int pose){return ((pose>>>4)-1)/16.;}
    static Vector3f hand(int pose,int side,Vector3f base,double lift,double breath){
        double t=elapsed(pose),offer=span(t,42,66,86,108);
        double rise=span(t,8,27,40,61),drift=(pose%2==1?1:-1)*offer;
        var palm=new Vector3f((float)(side*3.44+.49*drift),
            (float)(lift+16.53+1.67*rise+.17*breath+.61*offer+side*.1*drift),
            (float)(-6.73-.98*offer+.57*rise));
        return base.lerp(palm,(float)span(t,0,10,109,120));
    }
    static void serve(FairPaint d,int pose,Vector3f h,Vector3f b,Vector3f m,int side,int detail){
        double t=elapsed(pose),offer=span(t,42,66,86,108);
        double angle=atan2(side*(h.y-b.y),abs(h.x-b.x));
        int served=(pose>>1)&7;
        d.push(m.x,m.y+.245,m.z).lean(angle).tip(-.043-.103*offer);
        // The old battered rim rests on the two palms.
        turn(d,14,TIN,-.41,.008,-.36,2.903,.03,3.556,.18,3.58,.09,3.217,.046,.01);
        rim(d,.151,3.61,.208,.108,0xd9d3ac,14);
        for(int i=0;i<7-served;i++){
            d.push(0,0,0).yaw(ARC*i);
            if(i==0){
                double cut=step(t,53,77),taken=step(t,82,94);
                if(taken>=1){d.pop();continue;}
                d.push(0,.088+cut*.307+taken*.518,-cut*.846-taken*1.01).scale(1-.999*taken);
            }else d.push(0,.088,0);
            // The sponge, the jam seam and the icing share each cut.
            layer(d,0,.702,2.871,CRUST,CRUMB);
            layer(d,.702,.935,2.926,JAM,JAM);
            layer(d,.935,1.549,2.864,CRUST,CRUMB);
            layer(d,1.549,1.871,2.947,0xffcc91,GLAZE);
            d.box(.422,1.506,-2.813,.384,.536,.224,GLAZE);
            if(detail>0){
                d.box(-.593,1.583,-2.755,.319,.789,.236,GLAZE);
                oval(d,BERRY,0,1.961,-2.242,.455,.414,.427,5);
                d.box(.102,2.297,-2.212,.275,.173,.281,0x7c9a36);
                d.box(-.152,2.064,-2.532,.152,.152,.144,0xffac81);
            }
            if(i==0)candle(d,t,(pose&1)==1,detail);
            d.pop();d.pop();
        }
        if(detail>0 && t>80){
            for(int k=0;k<5;k++)d.box(sin(4*k)*.544,.148,-.87-k*.447,.213,.135,.202,k==3?JAM:CRUMB);
        }
        d.pop();
    }

    private static void layer(FairPaint d,double low,double high,double radius,int crust,int top){
        double w=sin(.49*ARC)*radius,z=-cos(.49*ARC)*radius;
        var a=d.pos(0,low,-.04);var b=d.pos(-w,low,z);var c=d.pos(0,low,-radius);var e=d.pos(w,low,z);
        var j=d.pos(0,high,-.04);var k=d.pos(-w,high,z);var l=d.pos(0,high,-radius);var n=d.pos(w,high,z);
        d.panel(a,j,k,b,tone(top,197));d.panel(b,k,l,c,tone(crust,223));
        d.panel(c,l,n,e,crust);d.panel(e,n,j,a,tone(top,224));
        d.panel(j,n,l,k,top);d.panel(a,b,c,e,tone(crust,175));
    }

    private static void candle(FairPaint d,double t,boolean right,int detail){
        d.push(0,1.882,-1.293);
        d.box(0,.624,0,.391,1.246,.39,WAX);
        d.box(0,1.304,0,.116,.197,.115,STEEL);
        if(detail>0)for(int i=0;i<3;i++){
            d.push(0,.205+.356*i,-.177).lean(.35);
            d.box(0,0,0,.424,.109,.085,GLAZE);
            d.pop();
        }
        double lit=1-step(t,40,48),s=right?1:-1;
        if(lit>0){
            d.push(0,1.384,0).tip(-.154-.53*(1-lit)).lean(s*.102+.115*sin(t*.87)).scale(lit);
            turn(d,6,GOLD,0,.018,.223,.304,.668,.131,.994,.008);
            d.box(0,.297,-.212,.226,.44,.146,CANDLE);
            d.pop();
        }else if(detail>0 && t<69){
            for(int i=0;i<3;i++){
                double p=(t-48-3*i)/15;
                if(p<=0 || p>=1)continue;
                double w=.23*sin(PI*p);
                d.box(s*.452*sin(5*p),1.38+p*1.272,-.964*p,w,w*1.242,w,0xdad4cc);
            }
        }
        d.pop();
    }
}
