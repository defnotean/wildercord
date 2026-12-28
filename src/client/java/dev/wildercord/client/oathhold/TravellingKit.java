package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.Outfit;
import dev.wildercord.world.sites.oathhold.Outrider;
import org.joml.Vector3f;

/** The four walkers keep hold of the same piece of kit both on the road
 * and under the flysheet. A tool and its hand share one clamped target. */
final class TravellingKit {
    private TravellingKit(){}
    private static final int STRAP=0x4c2730, OAK=0x985036;

    static double bow(Outrider f,double t,double duty){
        double a=f.gesture(t),wave=sin(.241*t+f.id());
        double q=switch(f.kit()){
            case NEEDLE,TAGS,JAR -> .05+a*(.239+.061*wave);
            case LEAD,WRAP -> .09+a*(.097-.042*wave);
            case TUTOR -> -.066-.069*a;
            case POLE,COLOURS -> -.044+.071*wave;
            case CHART,LAMP -> a*(.19+.064*wave);
            case ROPE -> .093+.119*a;
            case FOIL -> .063+.128*beat(f,t);
            case BUCKLER -> -.023+.177*beat(f,t-4);
            case PACK -> .13+.098*a;
            case SLING -> .193-.124*a+.037*wave;
            case BOW -> .047+.163*a;
            case BROTH -> -.092+.048*wave;
            case CRUTCH -> -.057+.115*a;
        };
        double travel=switch(f.kit()){case PACK -> .18;case SLING -> .163;case ROPE -> .092;default -> .044;};
        return travel*(1-duty)+duty*(q-.086*f.call(t));
    }
    private static double beat(Outrider f,double t){
        double k=f.beat(t);
        return span(k,399,417,422,449)+span(k,470,486,491,529);
    }
    static Vector3f hand(LampHands p,Outrider f,int s,boolean lead){
        double t=p.t(),a=f.gesture(t)*p.work(),q=f.call(t)*p.work();
        double stride=p.speed()*s*cos(p.stride()),breath=p.breath();
        double v=sin(t*.236+f.id()),u=sin(t*.129-f.id()),r=beat(f,t)*p.work();
        double x=6.591,y=14.144+.412*breath,z=-3.182+stride*3.414;
        switch(f.kit()){
            case NEEDLE -> {
                x=lead?3.373+a*2.116:4.276;
                y=lead?17.697+(3.526+3.02*v)*a:17.134+.872*breath;
                z=lead?-7.286:-7.542;
            }
            case LEAD -> {
                x=lead?6.667:4.222;
                y=lead?18.337+4.711*a:16.42+1.31*a*v;
                z=lead?-6.924:-6.446;
            }
            case POLE -> {
                if(lead){x=8.943;y=17.61+2.921*a+1.063*stride;z=-5.399-1.627*a;}
                else{x-=a*2.712;y+=a*4.846;z-=a*4.824;}
            }
            case CHART -> {
                x=5.66+1.133*a;y=18.11+1.091*a+.51*v*s;z=-6.699-.713*a;
            }
            case ROPE -> {
                x=lead?6.134:4.42;y=lead?18.093+2.776*a:17.983+.499*u;
                z=lead?-6.391:-6.092;
            }
            case LAMP -> {
                if(lead){x=7.282+.832*u;y=18.76+3.23*a+1.127*stride;z=-6.064-1.386*a;}
                else{y+=2.672*q;z-=2.189*q;}
            }
            case TAGS -> {
                x=lead?3.782:3.209;
                y=lead?19.121+a*(1.381+1.926*v):17.17+1.072*a;
                z=lead?-7.948:-7.446;
            }
            case TUTOR -> {
                if(lead){x=6.873-a*3.126;y=17.17+a*(4.506+1.43*v);z=-5.459-2.484*a;}
                else{x=4.96;y=16.123+1.12*q;z=-6.22;}
            }
            case FOIL -> {
                if(lead){x=7.372-2.411*r;y=15.943+3.981*a+4.161*r;z=-4.46-2.051*a-3.953*r;}
                else{x-=1.462*r;y+=3.762*r;z-=3.642*r;}
            }
            case BUCKLER -> {
                if(lead){x=5.428-2.213*r;y=16.575+1.158*a+4.433*r;z=-6.41-1.386*r;}
                else{y+=4.594*q;z-=3.542*q;}
            }
            case PACK -> {
                x=4.154+u*.423;y=19.311+2.163*a+.544*stride;z=-4.345-1.072*a;
            }
            case COLOURS -> {
                x=lead?7.548:1.987;y=lead?19.513+3.086*a:15.315+.523*a;z=lead?-6.702:-6.126;
            }
            case JAR -> {
                x=lead?3.523+.978*v:3.753;
                y=lead?19.347+(2.329+1.977*u)*a:16.47+1.698*a;
                z=lead?-6.851:-7.724;
            }
            case WRAP -> {
                x=3.971+a*(1.537+v);
                y=lead?18.367+1.476*a:16.962-.693*a;z=-6.927+s*.971*v;
            }
            case BOW -> {
                if(lead){x=7.372;y=17.81+2.118*a;z=-5.648-2.157*a;}
                else{x=6.318;y=15.378+1.49*q;z=-5.238;}
            }
            case SLING -> {
                x=lead?1.726:3.988;y=lead?18.638+.882*u:15.776;z=lead?-6.265:-5.619;
            }
            case BROTH -> {
                x=4.676;y=16.421+.982*a+.744*breath;z=-7.383;
            }
            case CRUTCH -> {
                if(lead){x=7.649;y=16.486+1.088*stride;z=-5.42-.781*a;}
                else{y+=2.917*a;z-=2.13*a;}
            }
        }
        if(!lead && f.kit()!=Outrider.Kit.SLING && f.kit()!=Outrider.Kit.BROTH &&
                f.kit()!=Outrider.Kit.CHART)y+=q*(3.35+.841*u);
        return new Vector3f((float)(s*x),(float)(y+p.lift()),(float)z);
    }

    static void draw(FairPaint d,LampHands p,Outrider f,Vector3f a,Vector3f b,int s,int lod){
        var team=f.team();
        int ink=team.dye,edge=team.light,k=f.slot();
        double t=p.t();
        d.push(0,11.4+p.lift(),0).rotate(p.spine());
        d.box(0,1,0,9.592,1.995,6.942,k==3?edge:team.shade);
        d.box(-.615,.957,-3.599,2.764,1.731,.553,GOLD);
        d.box(-.615,.953,-3.984,1.739,.975,.28,STRAP);
        // The diagonal scarf and the team brooch show above a map or a bowl.
        beam(d,ink,2.394,1.204,4.431*s,11.021,-2.558,-3.823*s,2.006,-3.939);
        beam(d,edge,.314,.496,4.534*s,11.392,-3.274,-3.912*s,2.16,-4.655);
        d.box(0,10.665,-.276,9.893,1.922,6.684,ink);
        d.box(.428*s,9.455,-3.697,5.293,1.236,1.066,team.shade);
        if(lod>0){
            d.push(-2.919*s,9.317,-4.131).lean(.785);
            d.box(0,0,0,1.967,1.967,.674,GOLD);
            d.box(0,0,-.442,1.261,1.261,.411,edge);
            d.pop();
            d.box(-4.382*s,.674,-1.882,2.632,3.36,3.769,k%2==0?OAK:team.shade);
            d.box(-4.382*s,.33,-3.859,1.881,.893,.346,BRASS);
        }
        if(f.kit()==Outrider.Kit.BROTH){
            // The cook has kept the floury apron on for the walk home.
            d.box(0,3.447,-3.964,6.849,5.376,.842,SILK);
            d.box(0,1.627,-4.437,7.752,.856,.486,CLARET);
            d.box(.334,4.671,-4.51,2.291,.832,.419,SNOWCAP);
        }else if(f.kit()==Outrider.Kit.BOW){
            d.push(4.056*s,7.377,4.773).lean(-s*.397);
            turn(d,7,OAK,-6.736,1.411,4.627,1.728);
            rim(d,4.648,1.861,.946,.194,BRASS,7);
            for(int j=-1;j<=1;j++){
                double y=10.673-.649*j;
                rod(d,SILK,.226,j,4.296,0,j,y,0);
                shard(d,CLARET,HONEY,j,y-2.391,0,j,y+.274,0,.831,.424,false);
            }
            d.pop();
        }
        if(!f.road()){
            d.box(0,4.169,-3.421,6.771,6.519,1.096,k==0?OAK:team.shade);
            d.box(0,2.265,-4.321,6.054,1.837,.756,ink);
        }else if(f.kit()==Outrider.Kit.PACK || f.kit()==Outrider.Kit.ROPE){
            double h=f.kit()==Outrider.Kit.PACK?15.784:9.486;
            d.box(0,5.636,5.832,10.424,h,5.563,STRAP);
            d.box(0,5.613,8.687,9.373,h*.91,.745,OAK);
            d.box(0,8.71,9.524,8.977,h*.356,1.281,team.shade);
            for(int side:SIDE){
                d.box(side*3.115,5.281,9.772,.908,h,.874,GOLD);
                d.box(side*4.195,6.128,-3.746,1.197,9.276,.709,STRAP);
            }
            d.push(0,6.391+h*.5,6.249).lean(PI/2);
            turn(d,8,ink,-7.332,0,-7.329,1.929,-6.922,2.301,6.922,2.301,7.329,1.929,7.332,0);
            for(int side:SIDE)rim(d,side*4.262,2.412,.821,.207,edge,8);
            d.pop();
        }else{
            // Shoulder half-capes. Each stride lifts the hem.
            int n=lod==0?3:7;
            double fall=7.965+.742*k;
            for(int i=0;i<n;i++){
                double x=(i+.5)*9.293/n-4.646;
                double v=.46*sin(t*.199+i*.668+f.id())+1.654*p.speed()+1.251*abs(x/4.646);
                int cloth=i==0 || i==n-1?team.shade:tone(ink,i%2==0?204:249);
                beam(d,cloth,9.723/n,1.211,x,10.38,3.383,x*1.238,10.38-fall+v*.41,5.682+v);
                d.box(x*1.238,10.4-fall+v*.41,5.799+v,11.667/n,.679,1.381,edge);
            }
        }
        d.pop();
        if(!p.portrait())PackRack.item(d,p,f,a,b,s,lod);
    }
}
