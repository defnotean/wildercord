package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.GateQuarters;
import dev.wildercord.client.oathhold.HighBadges.Silk;
import static dev.wildercord.client.oathhold.WatchCabinet.*;

import dev.wildercord.cooking.SchoolDish;

/** One watch puts the kettle on, the other lays out clean linen.
 * A place is kept for their relief. Do not cover the pillows. */
final class WatchKitchen {
    private WatchKitchen(){}
    static SchoolDish special(GateQuarters q){
        int n=switch(q.gate().face()){
            case WEST -> 0;
            case NORTH -> 4;
            case SOUTH -> 8;
            case EAST -> 12;
            default -> throw new IllegalArgumentException("wall");
        };
        return SchoolDish.ALL.get(n+(q.archive()?0:1)+(q.gate().outer()?2:0));
    }

    static void bunk(FairPaint d,Silk m,int s,int cloth,double t,int lod){
        d.push(2*s,0,-6.489);
        d.box(0,.579,.562,.962,.071,.42,cloth);
        d.box(0,.624,.677,.965,.024,.051,GOLD);
        for(int j=-3;j<=3;j++)d.box(.12*j,.617,.866,.063,.027,.18,SILK);
        d.box(0,2.949,.92,1.198,.135,.119,BRASS);
        d.box(0,2.875,.957,1.074,.066,.091,HONEY);
        d.box(0,2.809,.937,1.031,.109,.088,cloth);
        d.box(s*.476,1.495,.964,.07,2.932,.071,BURL);
        for(int i=0;i<6;i++){
            // The curtain gathers at the knot and flares back out.
            double x=s*(.441-.155*i),z=.973+.046*cos(i*2.991);
            double end=s*(.471-.047*i);
            beam(d,i==5?GOLD:cloth,.141,.106,x,2.794,z,end,1.498,z+.033);
            beam(d,i==5?GOLD:cloth,.136,.095,end,1.489,z+.034,
                end-s*.026*i+.029*sin(.09*t+i),.372,z+.058);
        }
        d.box(.337*s,1.489,1.049,.421,.12,.219,HONEY);
        if(lod>0)tassel(d,GOLD,.227*s,1.49,1.191,.453,.081*sin(t*.137));
        for(int i=-1;i<=1;i++){
            d.box(0,3.633+.242*(i+1),.21,.757,.195,1.041,i==0?m.dye():SILK);
            d.box(0,3.645+.243*(i+1),.734,.759,.055,.042,i==0?GOLD:m.shade());
        }
        d.pop();
    }
    static void cup(FairPaint d,int colour,int lod){
        int n=lod>0?9:6;
        turn(d,n,colour,0,0,.045,.136,.292,.164,.296,.134,.18,.117);
        band(d,.259,.127,.26,0,0x6e2816,n);
        rim(d,.263,.158,.038,.014,HONEY,n);
        if(lod>0)bend(d,colour,.048,.135,.224,0,.236,.192,0,.222,.103,0,.127,.077,0);
    }
    static void kettle(FairPaint d,double t,boolean dark,int lod){
        int n=lod>0?12:7;
        turn(d,n,RUSSET,0,.247,.131,.37,.433,.396,.641,.204,.665,0);
        rim(d,.246,.396,.076,.017,GOLD,n);
        rim(d,.646,.195,.057,.013,HONEY,n);
        oval(d,STEEL,0,.707,0,.093,.068,.091,7);
        bend(d,STEEL,.074,-.339,.456,0,-.318,.93,0,0,1.079,0,.325,.923,0,.349,.42,0);
        stem(d,GOLD,1,6,-.339,.216,0,.126,-.537,.266,0,.091,-.589,.507,0,.069,-.739,.578,0,.085);
        if(lod>0){
            glow(d);
            for(int i=0;i<2;i++)for(int j=0;j<6;j++){
                double u=(t*.021+i*.5+j*.077)%1;
                double x=-.738+.094*sin(7*u+.03*t),y=.619+u*.975;
                d.line(x,y,0,x+.03*cos(5*u+.036*t),y+.071,0,.028*(1-u*u),SILK);
            }
            WatchCabinet.lamplight(d,dark);
        }
    }
    static void draw(FairPaint d,GateQuarters q,Silk m,int rug,double t,boolean dark,int lod){
        var dish=special(q);
        GuardRooms.rug(d,0,3.176,2.377,5.276,rug,lod);
        GuardRooms.rug(d,0,-4.293,4.885,1.482,m.dye(),lod);
        d.push(0,0,-1.5);
        d.box(0,1.014,0,3.067,.049,2.066,BEAD);
        d.box(0,1.044,0,1.161,.031,2.174,rug);
        d.box(0,.798,1.064,1.166,.503,.057,rug);
        for(int s:SIDE){
            d.box(.506*s,1.071,0,.058,.016,2.122,HONEY);
            d.box(.506*s,.803,1.101,.051,.491,.024,HONEY);
            d.push(s*.967,1.051,.31).yaw(s*.483).scale(.39);
            MenuCarving.serve(d,dish,lod>1?1:0);
            d.pop();
            d.push(s*.928,1.04,-.513).yaw(1.01*s);
            cup(d,m.dye(),lod);
            d.pop();
            d.box(.652*s,1.084,.33,.047,.059,.625,GOLD);
        }
        d.push(0,1.072,0);
        if(q.archive())kettle(d,t,dark,lod);
        else{
            stack(d,0,.019,-.364,m.dye());
            d.push(.141,.025,.461);
            EnvelopeRack.packet(d,0,0,0,.571,.358,.102,rug,lod>0);
            d.pop();
        }
        d.pop();d.pop();
        for(int s:SIDE){
            bunk(d,m,s,rug,t+23*s,lod);
            d.push(2*s,1,6).yaw(-.771*s).scale(.723);
            if(q.archive())MenuCarving.serve(d,s<0?SchoolDish.STONE:SchoolDish.EMBER,lod>1?1:0);
            else for(int i=0;i<4;i++){
                d.push(0,.291*i+.182,0).yaw(i*.177);
                d.box(0,0,0,1.323,.256,.92,i==3?m.dye():SILK);
                d.box(0,.047,.463,1.293,.06,.042,GOLD);
                d.pop();
            }
            d.pop();
        }
        d.push(0,4.919,-6.284);
        if(q.archive()){
            d.box(0,-1.326,-.107,1.289,.351,.438,STEEL);
            for(int s:SIDE)rod(d,COPPER,.146,.566*s,-1.274,0,.301*s,-.488,-.178);
            rod(d,GOLD,.073,-1.358,-1.542,0,1.344,-1.542,0);
            for(int i=-1;i<=1;i++){
                double x=i*.896;
                d.push(x,-1.554,0).lean(.097*sin(t*.072+i));
                d.box(0,-.423,0,.079,.858,.085,BURL);
                d.box(0,-.161,0,.112,.22,.114,BRASS);
                oval(d,i==1?STEEL:COPPER,0,-1.033,0,.295,.316,.099,9);
                oval(d,i==1?ASH:CANDLE,0,-1.024,.079,.247,.276,.038,7);
                d.pop();
            }
        }else WatchOffice.pennant(d,q,m,lod,t);
        d.pop();
        d.push(0,.06,6.481).yaw(PI);
        if(q.archive()){
            d.push(0,1,0).scale(.817);
            kettle(d,t+17,dark,lod);
            d.pop();
        }else{
            d.push(-1,1,.008);
            spines(d,.932,.88,5,24,lod);
            d.pop();
            WatchOffice.lamp(d,0,1.021,.02,dark,lod);
        }
        d.pop();
    }
}
