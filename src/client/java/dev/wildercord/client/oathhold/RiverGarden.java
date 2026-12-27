package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;

import dev.wildercord.world.sites.oathhold.Season;
import static dev.wildercord.world.sites.oathhold.Season.*;

/** Silhouettes on both sides of the water. The taller boughs frame
 * the emblem, the near ones come over the awnings but stop at the walk. */
final class RiverGarden {
    private RiverGarden(){}
    private static final int BARK=0x562435, RIND=0x904135, PINE=0x164154;
    private static final int[] MAPLE={0xcb2113,0xfb5012,0xff922b,0xf23212,0xc12132,0xffb922};
    private static final int[] BLOOM={0xfc859e,0xffefe2,0xffb8c6,0xdf314d,0xff6694,0xffd2dd};

    static void draw(FairPaint d,Season port,double t,boolean fine,boolean night){
        for(int s:SIDE){
            for(int j=0;j<2;j++){
                d.push(11*s,j==0?7.71:6.031,j==0?5:16);
                if(j==1)d.scale(.74);
                double a=t+(s==1?45:0)+j*24;
                if(port==SNOW)pine(d,a,fine);
                else if(port==SUN)festival(d,s,a,fine,night);
                else orchard(d,port,s,a,j,fine);
                d.pop();
            }
            if(port==SNOW){
                d.push(11*s,0,0);
                chapel(d,s,t,fine);
                d.pop();
            }
            if(port==SUN){
                d.push(11*s,14.32,.69).lean(s*.054);
                standard(d,CLARET,t+22*s,true,fine);
                d.pop();
                d.push(11*s,9.86,.824).scale(1,1.32,1);
                tassel(d,MANE_RED,0,0,0,2.591,.154*sin(.088*t+s));
                d.pop();
            }
            if(port==LEAF || port==BUD){
                d.push(11*s,9.584,1.047).scale(.766);
                orchard(d,port,s,t+8,0,fine);
                d.pop();
            }
        }
        if(fine)motes(d,port,t);
    }
    private static final int MANE_RED=0xe31e1b;

    private static void festival(FairPaint d,int s,double t,boolean fine,boolean night){
        d.box(0,2.648,.026,.561,6.336,.59,RUST);
        d.box(0,5.861,.026,.628,.597,.63,GOLD);
        for(int j=0;j<3;j++){
            double y=j*2.22+.585;
            rod(d,HONEY,.173,-2.644,y,0,2.644,y,0);
            for(int q:SIDE){
                d.push(q*(2.243-.271*j),y-.086,0).lean(.13*sin(t*.052-.528*j+q));
                lantern(d,.973-.123*j,VERMILION,fine,night);
                d.pop();
            }
        }
        bend(d,HONEY,.067,0,5.96,.038,-s*3.101,4.276,-2,-s*4.271,4.006,-4,-s*3.611,5.426,-6.47);
        for(int i=0;i<6;i++){
            double q=i*.166;
            d.push(-3.786*s*sin(1.887*q),5.98-1.516*sin(PI*q),-6.369*q)
                .lean(-s*.142+.077*sin(t*.121+i));
            d.box(0,-.682,0,.756,1.468,.063,i%2==0?VERMILION:CLARET);
            d.box(0,-1.215,0,.777,.088,.073,HONEY);
            d.lean(PI/4);
            d.box(-.413,-.413,0,.448,.448,.078,HONEY);
            d.pop();
        }
    }
    private static final int RUST=0x941c2c;

    static void lantern(FairPaint d,double scale,int ink,boolean fine,boolean night){
        d.push(0,0,0).scale(scale);
        d.box(0,-.266,0,.076,.537,.075,DARK);
        turn(d,9,BRASS,-1.915,.317,-1.626,.483,-.603,.467,-.403,.328);
        glow(d);
        turn(d,9,ink,-1.717,.427,-1.367,.654,-.887,.641,-.531,.397);
        if(fine){
            rim(d,-1.375,.657,.058,.021,HONEY,9);
            rim(d,-.878,.656,.061,.023,HONEY,9);
            d.box(0,-1.147,.681,.271,.289,.071,LIGHT);
        }
        d.stallLight(night);
        tassel(d,ink,0,-1.82,0,.811,.043);
        d.pop();
    }

    private static void chapel(FairPaint d,int s,double t,boolean fine){
        d.box(0,7.486,2.593,1.86,8.232,.352,INDIGO);
        for(int q:SIDE){
            d.box(.947*q,7.482,2.836,.125,8.083,.191,HONEY);
            plume(d,BLUE,BRASS,.718*q,10.052,2.954,0,11.5,2.918,.587,.119*q,false);
            stem(d,HONEY,.86,6,1.748*q,13.483,.766,.183,1.721*q,15.423,.612,.324,1.777*q,19.563,.541,0);
            stem(d,BLUE,1,6,1.477*q,12.827,1.43,.52,1.671*q,14.013,1.59,.435,1.778*q,17.421,1.49,0);
        }
        for(int i=0;i<3;i++){
            stone(d,i%2==0?SKY:BLUE,0,5.031+2.211*i,2.905,1.603,2.308);
            if(fine)glint(d,0,5.031+2.211*i,3.196,.436,LIGHT);
        }
        stem(d,CAPE_BLUE,1,8,0,13.783,0,1.367,0,16.413,0,.937,0,20.196,0,0);
        glint(d,0,20.23,0,.813+.102*sin(t*.118+s),LIGHT);
    }
    private static final int CAPE_BLUE=0x233997;

    private static void pine(FairPaint d,double t,boolean fine){
        d.box(0,1.3,0,.617,8.621,.614,BARK);
        for(int i=0;i<6;i++){
            double r=3.581-.492*i,y=i*1.58-3.615;
            d.push(0,y,0).yaw(i*.872);
            turn(d,9,PINE,0,0,.065,r,2.494,r*.303);
            turn(d,9,SNOWCAP,.588,r*.964,.968,r*.879,2.761,r*.221,3.197,0);
            if(fine)for(int j=0;j<7;j++){
                d.yaw(PI*2/7);
                d.box(0,.661+.411*cos(4*i+j),r*.741,.814,.579+.054*sin(t*.061+j),r*.442,SNOWCAP);
            }
            d.pop();
        }
    }

    private static void orchard(FairPaint d,Season port,int s,double t,int tier,boolean fine){
        int[] inks=port==BUD?BLOOM:MAPLE;
        stem(d,BARK,1,7,0,-3.653,0,.27,0,-.064,0,.707,s*.891,1.876,0,.481,
            -.181*s,4.335,0,.426,-1.685*s,6.386,0,0);
        int count=fine?8:6;
        for(int i=0;i<count;i++){
            double a=i*2.41+.371*tier;
            double w=.036*sin(.076*t+i);
            double x=(2.054+1.964*abs(cos(i*3.671)))*s*cos(a);
            double z=1.746*sin(a),y=.927+i*(5.346/count)+.777*cos(a)+w;
            double h=i*.404;
            stem(d,i%2==0?BARK:RIND,.875,6,0,h,0,.316,.623*x,y-.651,z*.32,.228,x,y,z,.073,1.161*x,y+.421,z,0);
            d.push(x,y,z).lean(.445*cos(a)+w);
            for(int j=0;j<(fine?8:4);j++){
                double q=(i*5+j)*2.394;
                int ink=inks[(i*3+j)%inks.length];
                double size=j==0?2.093:1.564-.09*j;
                d.push(1.419*cos(q),.764*sin(q)+.5,1.221*cos(3*q)).yaw(q);
                d.box(0,0,0,size,.811*size,size*.93,ink);
                if(fine)d.box(.124,size*.422,.211,size*.761,.152*size,size*.734,brighten(ink,104));
                d.pop();
            }
            if(fine)for(int k=0;k<5;k++){
                double q=k*2.413+i*.3;
                d.push(1.94*cos(q),1.316*sin(q)+.118,1.379).lean(q+w);
                d.box(0,0,0,.474,.394,.42,inks[(i+k)%6]);
                d.pop();
            }
            d.pop();
        }
    }

    private static void motes(FairPaint d,Season port,double t){
        int count=port==SNOW?92:58;
        for(int i=0;i<count;i++){
            double q=(i*.4891+t*(.00291+.00019*(i%7)))%1;
            double y=1.265+(1-q)*(9.147+6.71*sin(2.782*i));
            double x=12.667*sin(8.27*i)+sin(q*6.27+1.744*i)*2.017;
            double z=11.415+10.438*cos(2.09*i)+q*2.143;
            if(abs(x)<4 && y<4)continue;
            d.push(x,y,z).lean(8*q+i).yaw(q*7.523-i);
            if(port==SNOW || port==SUN){
                d.box(0,0,0,.128,.128,.125,port==SUN?HONEY:SNOWCAP);
            }else if(port==BUD)d.box(0,0,0,.257,.149,.042,i%2==0?0xffb4c4:SNOWCAP);
            else{
                d.box(0,0,0,.347,.141,.037,MAPLE[i%6]);
                d.box(0,.076,0,.167,.346,.041,MAPLE[i%6]);
            }
            d.pop();
        }
    }
}
