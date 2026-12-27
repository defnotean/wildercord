package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.SupperWare.*;
import dev.wildercord.world.sites.oathhold.BarrowFolk;

/** Shafts lead from actual hand positions to an axle under the load.
 * Clock Road sells in the shade of round parasols. Lists Road has
 * ironwork and pennants. The abbey traders open a cabinet, and the
 * harbour carts carry a lateen rig and a little net. */
final class Handcart {
    private Handcart(){}
    private static final int[] COLORS={
        0x9e32d9,0xe92b53,0x2779e9,0xe43a9d,
        0x912631,0xd02e23,0x33635f,0xbd5314,
        0x227750,0x158376,0x6846c1,0x279edb,
        0x055a8b,0x0b8f97,0x2a67db,0xdb4e0a
    };
    static int cloth(BarrowFolk actor){return cloth(actor.cargo());}
    static int cloth(int cargo){return COLORS[cargo];}
    static void draw(FairPaint d,BarrowFolk role,double t,double angle,double greeting,
                     int level,int light){
        int cloth=cloth(role);
        boolean fine=level==2,near=level>0;
        int edge=role.ward()==1?STEEL:DARK;
        d.push(0,0,-BarrowFolk.REACH);
        d.box(0,.433,0,1.896,.139,.136,edge);
        d.box(0,.718,0,1.552,.368,1.315,RIM);
        d.box(0,.833,0,1.686,.166,1.432,cloth);
        d.box(0,.934,0,1.692,.104,1.451,RYE);
        for(int s:SIDE){
            d.box(.783*s,.761,0,.062,.391,1.428,edge);
            d.box(0,.799,.684*s,1.526,.163,.071,cloth);
            d.box(0,.649,.692*s,1.511,.044,.071,BRASS);
            for(int k:SIDE)d.box(.738*s,.824,.664*k,.102,.413,.118,BRASS);
            d.push(s*.852,.441,0).lean(-s*PI/2).yaw(s*angle);
            wheel(d,role.ward(),near,fine);
            d.pop();
            if(near)for(int k=-1;k<=1;k++){
                d.push(k*.369,.801,.733*s).lean(PI/4);
                d.box(0,0,0,.117,.117,.041,k==0?LIGHT:GOLD);
                d.pop();
            }
        }
        if(near)d.box(0,.697,-.735,.199,.179,.05,HONEY);
        if(!near){
            d.box(0,1.121,0,1.35,.281,.972,role.ward()==1?ASH:SILK);
            d.box(0,1.324,0,.846,.173,.624,cloth);
        }else Goods.sell(d,role,t,fine);
        switch(role.ward()){
            case 0->shade(d,role,cloth,t,near,fine);
            case 1->armoury(d,role,cloth,t,near,fine);
            case 2->house(d,role,cloth,t,near,fine);
            default->sail(d,role,cloth,t,near,fine);
        }
        // A bell on the opposite corner tips only when a real
        // customer reaches the counter. The wick stays lit at dusk.
        if(near){
            d.push(-.81*role.hand(),1.869,.609);
            d.box(0,-.473,0,.03,1.032,.03,BRASS);
            d.lean(.683*greeting*cos(t*.533));
            LittleHull.bell(d,.347);
            d.pop();
            if(greeting>.016)glint(d,-.83*role.hand(),1.941+.266*greeting,.578,.122*greeting,LIGHT);
        }
        d.push(.78*role.hand(),1.926,-.635);
        d.box(0,-.483,0,.047,1.061,.047,BRASS);
        d.lean(.074*sin(t*.193));
        d.box(0,0,0,.262,.331,.258,cloth);
        for(int k:SIDE)d.box(0,.175*k,0,.309,.058,.293,edge);
        glow(d);
        d.box(0,0,0,.275,.239,.27,CANDLE);
        if(fine){
            d.lit(light);
            for(int s:SIDE)for(int k:SIDE)d.box(.128*s,0,.126*k,.025,.304,.025,BRASS);
        }
        d.pop();
        d.lit(light);
        d.pop();
    }

    private static void wheel(FairPaint d,int ward,boolean near,boolean fine){
        int n=fine?16:near?11:8;
        int wood=ward==1?ASH:RYE;
        turn(d,n,STEEL,-.059,.389,-.058,.441,.059,.441,.059,.389,-.059,.389);
        if(near)turn(d,n,wood,-.053,.356,.061,.356,.066,.404,-.053,.404);
        for(int i=0;i<(fine?8:4);i++){
            d.yaw(2*PI/(fine?8:4));
            d.box(0,0,.237,.048,.061,.369,wood);
            if(fine)d.box(0,.066,.389,.029,.028,.029,GOLD);
        }
        turn(d,7,RIM,-.088,.099,.111,.114,.127,0);
        if(near)turn(d,7,BRASS,.11,.081,.154,.072,.173,0);
    }
    private static void shade(FairPaint d,BarrowFolk r,int cloth,double t,boolean near,boolean fine){
        d.box(0,1.722,0,.058,1.792,.058,BRASS);
        d.push(0,2.191,0).lean(.02*cos(t*.103));
        int seg=near?16:12;
        double angle=PI/seg;
        int accent=r.block()%2==0?SILK:LIGHT;
        double width=1.166;
        for(int i=0;i<seg;i++){
            int color=i%2==0?cloth:accent;
            d.yaw(2*angle);
            // Two pitched facets, with a separate underside and a
            // rolled fringe that sways on the outside of each rib.
            double w=width*tan(angle);
            var l=d.pos(-w,0,width);
            var h=d.pos(w,0,width);
            var p=d.pos(-w*.47,.351,width*.47);
            var q=d.pos(w*.47,.351,width*.47);
            var peak=d.pos(0,.674,0);
            d.panel(l,h,q,p,color);
            d.panel(p,q,h,l,tone(color,167));
            d.panel(p,q,peak,peak,color);
            d.panel(q,p,peak,peak,tone(color,191));
            d.push(0,0,width).tip(-.093+.065*cos(t*.127+i));
            d.box(0,-.067,0,2*w+.008,.151,.045,color);
            if(near){
                d.box(0,-.145,0,2*w-.058,.047,.041,i%2==0?GOLD:CRUMB);
                if(fine && i%2==0){
                    d.box(0,-.194,0,.117,.057,.037,HONEY);
                    d.box(0,-.237,0,.039,.067,.041,BRASS);
                }
            }
            d.pop();
            if(near && i%2==0)rod(d,COPPER,.018,0,.399,0,-w,-.016,width);
        }
        turn(d,9,GOLD,.568,.185,.698,.096,.729,.138,.866,.081,.977,0);
        d.pop();
    }
    private static void armoury(FairPaint d,BarrowFolk r,int cloth,double t,boolean near,boolean fine){
        // A rack of hooked lances and a pivoting iron sign.
        int h=r.hand();
        for(int s:SIDE){
            d.push(.626*s,.934,.379).lean(-s*.094);
            d.box(0,.847,0,.075,1.769,.075,STEEL);
            d.box(0,1.279,0,.096,.176,.096,BRASS);
            d.box(0,1.567,0,.123,.084,.111,HONEY);
            shard(d,ASH,BRASS,0,1.621,0,.017,2.137,0,.233,.111,near);
            d.push(0,1.551,0).yaw(.304*sin(t*.072+s)+s*.143);
            d.box(-.183*s,-.24,0,.365,.491,.046,cloth);
            d.box(-.183*s,-.42,0,.371,.041,.053,GOLD);
            if(near)for(int j=0;j<4;j++)d.box(-.183*s,-.496-.044*j,0,.327-.09*j,.053,.047,cloth);
            d.pop();
            d.pop();
        }
        d.box(0,2.514,.379,1.641,.055,.064,COPPER);
        d.push(0,2.508,.379).tip(sin(.092*t)*.192);
        for(int s:SIDE)d.box(.126*s,-.1,0,.029,.22,.044,GOLD);
        d.push(0,-.371,0).lean(PI/4);
        d.box(0,0,0,.457,.457,.076,STEEL);
        d.box(0,0,0,.391,.391,.088,BRASS);
        d.box(0,0,0,.32,.32,.096,LEAD);
        d.box(0,0,0,.16,.16,.101,cloth);
        d.pop();
        d.pop();
        if(fine){
            double a=.851*h;
            d.box(a,1.133,-.164,.098,.87,.092,STEEL);
            d.push(a,1.574,-.164);
            turn(d,9,STEEL,0,.062,.122,.225,.197,.26,.194,.196);
            turn(d,9,FIRE,.183,.194,.204,0);
            for(int j=0;j<7;j++){
                double p=t*.096+j*1.43;
                double u=p-floor(p);
                double len=.193+.146*cos(p*2.6);
                shard(d,j%2==0?HONEY:CORAL,FIRE,.087*cos(j*2),.203,.118*sin(j*2),
                    .15*cos(j*2),.204+len,.127*sin(j*2),.106,.085,false);
                d.box(.124*cos(p),.288+u*.44,.111*sin(p),.013,.035,.014,CANDLE);
            }
            d.pop();
        }
    }

    private static void house(FairPaint d,BarrowFolk r,int cloth,double t,boolean near,boolean fine){
        // A lacquered herb cabinet. The little side leaves fold out
        // on brass pins and herb packets swing beneath the canopy.
        for(int s:SIDE){
            d.box(.722*s,1.682,.311,.064,1.506,.066,BRASS);
            d.push(.716*s,1.424,.31).yaw(-.436*s);
            for(int k:SIDE)d.box(0,.37*k,0,.081,.059,.783,COPPER);
            for(int k=0;k<4;k++)d.box(0,0,.186*k-.287,.068,.732,.059,DARK);
            d.pop();
            d.push(.449*s,2.468,.027).lean(-.33*s);
            d.box(0,0,0,1.081,.162,1.551,cloth);
            d.box(.449*s,.081,0,.146,.114,1.62,BRASS);
            if(near)for(int k=-2;k<=2;k++)d.box(0,.072,k*.322,1.121,.069,.052,MOSS);
            d.pop();
            d.box(.954*s,2.463,0,.116,.201,1.637,cloth);
            d.box(0,2.196,.635*s,1.887,.093,.095,OXIDE);
            if(near){
                tassel(d,LIGHT,.835*s,2.348,-.739,.46,.111*cos(t*.082));
                for(int k:SIDE){
                    d.push(s*.648,2.181,.481*k).lean(.176*sin(t*.119+k));
                    d.box(0,-.169,0,.128,.319,.128,k==1?LIGHT:CRESS);
                    d.box(0,-.117,0,.134,.057,.141,ROOT);
                    d.pop();
                }
            }
        }
        d.box(0,2.669,0,.174,.113,1.678,GOLD);
        d.push(0,2.699,0);
        turn(d,9,BRASS,0,.19,.093,.11,.163,.177,.251,.157,.364,0);
        d.pop();
        if(fine)for(int s:SIDE){
            d.push(0,2.377,.719*s).yaw(s==1?0:PI);
            halo(d,.229,.038,10);
            d.box(0,0,0,.119,.109,.066,HONEY);
            d.pop();
        }
    }

    private static void sail(FairPaint d,BarrowFolk r,int cloth,double t,boolean near,boolean fine){
        int h=r.hand();
        d.box(-.09,2.013,.187,.046,2.151,.047,COPPER);
        d.push(-.09,2.237,.187).yaw(.136*cos(t*.083));
        rod(d,DARK,.032,-.71,.831,0,1.034,-.106,0);
        rod(d,RYE,.023,-.583,-.483,.033,1.019,-.143,.055);
        int n=near?9:5;
        for(int j=0;j<n;j++){
            double p=(double)j/n,q=(double)(j+1)/n;
            var a=corner(d,p,t,0);
            var b=corner(d,q,t,0);
            var c=corner(d,q,t,1);
            var e=corner(d,p,t,1);
            int dye=j%3==0?cloth:SILK;
            d.panel(a,b,c,e,dye);
            d.panel(e,c,b,a,tone(dye,204));
        }
        d.pop();
        if(near){
            d.push(-.09,2.999,.181).yaw(.539*sin(t*.087));
            d.box(.269,.015,0,.572,.14,.037,CORAL);
            d.box(.329,-.072,0,.441,.036,.041,LIGHT);
            d.pop();
            for(int k=0;k<=6;k++){
                double x=.65-k*.199;
                d.line(.669*h,.932,x,.867*h,.711-.102*sin(PI*k/6),x+.112,.016,PARCHMENT);
                if(fine)d.line(.853*h,.706-.094*sin(PI*k/6),x,.719*h,.968,x+.165,.016,MOSS);
            }
            for(int k:SIDE){
                d.push(.727*h,.893,.491*k).tip(.36*cos(t*.091+k));
                turn(d,7,CORAL,-.34,0,-.233,.121,-.099,.089,.003,0);
                rim(d,-.185,.123,.058,.012,LIGHT,8);
                d.pop();
            }
        }
    }
    private static org.joml.Vector3f corner(FairPaint d,double a,double t,int up){
        double billow=.166+.061*cos(t*.139+.68*a);
        double x=-.598+1.573*a;
        double y=up>0?.758-.867*a:-.469+.357*a;
        return d.pos(x,y,-billow*sin(a*PI));
    }
}
