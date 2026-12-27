package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.Cloisonne.*;
import net.minecraft.util.LightCoordsUtil;

/** The beast is on the roof. The big copper ladle is fed from
 * its tongue. Each hammer has its own flywheel and a guided fall. */
final class BlowingHouse {
    private BlowingHouse(){}
    static void draw(FairPaint d,double t,boolean fine,boolean night,int stage){
        RiverWyrm.draw(d,t,fine,night,stage);
        d.push(-3,0,-2);
        turn(d,16,STEEL,11,3.542,15.238,3.27,17.047,2.665,21.308,2.57,22.241,2.896);
        for(int i=0;i<12;i++){
            d.push(0,0,0).yaw(PI*i/6);
            beam(d,BRASS,.117,.122,0,11,3.524,0,16.27,3.146);
            beam(d,BRASS,.164,.122,0,16.27,2.77,0,22.11,2.689);
            if(fine)stone(d,FIRE,0,17.701,2.717,.42,.671);
            d.pop();
        }
        for(int y:new int[]{13,16,19,21,22})rim(d,y,y<=16?3.657:2.931,.319,.197,BRASS,16);
        turn(d,16,RIM,22.24,2.896,22.251,2.494,22,2.134,21.961,0);
        if(fine)for(int j=0;j<31;j++){
            double h=(t*.0112+j*.341)%1,r=.99-h*.798;
            d.push(sin(17*j)*1.446-h*3.947,22+h*6.77,cos(17*j)*1.4+h).lean(h*4.24);
            d.box(0,0,0,r,r,r,j%4==1?0xffa041:j%2==1?0xc29988:0x966875);
            d.pop();
        }
        d.pop();
        d.push(0,0,-1);
        turn(d,20,0x5d141f,6.761,9.379,7.966,8.73,9.341,6.421,10.395,3.474,10.826,.047);
        for(int i=0;i<4;i++){
            d.push(0,0,0).yaw(PI*.5*i);
            for(int k=-2;k<=2;k++){
                int x=k*3;
                if(abs(k)<2){
                    d.push(x,0,7.732);
                    for(int s:SIDE){
                        d.box(s*1.361,3.762,.573,.336,4.042,.213,STEEL);
                        d.box(s*1.372,3.762,.714,.083,3.721,.166,BRASS);
                        for(int h=2;h<=5;h+=3)d.box(s*1.372,h,.711,.413,.30,.236,HONEY);
                    }
                    d.box(0,5.793,.474,2.771,.492,.662,STEEL);
                    d.box(0,5.603,.828,2.771,.083,.146,BRASS);
                    stone(d,FIRE,0,5.696,.917,.589,.747);
                    bend(d,RIM,.34,-1.168,1,0,-1.168,4.593,0,-.758,5.191,0,0,5.374,0,.758,5.191,0,1.168,4.593,0,1.168,1,0);
                    for(int j=0;j<(fine?9:4);j++){
                        double u=j*.753,h=(sin(u+t*.307)*.317+.73)*2.208;
                        d.lit(LightCoordsUtil.FULL_BRIGHT);
                        shard(d,j%2==1?0xff5602:0xffbc12,0xff7d06,.854*sin(u),2,.095,.767*sin(u)+.21*sin(t*.171),2+h,.326,.677,.367,false);
                        d.stallLight(night);
                    }
                    d.pop();
                }else{
                    bend(d,BRASS,.298,x,1,6.972,x,5.872,6.972,x,6.497,6.451,x,6.497,4);
                }
            }
            d.pop();
        }
        rim(d,6.885,9.584,.417,.239,BRASS,24);
        rim(d,7.393,9.329,.146,.119,HONEY,24);
        if(fine)for(int i=0;i<38;i++){
            d.push(0,0,0).yaw(i*2*PI/38);
            for(int k=0;k<2;k++){
                double r=k==1?8.428:6.638,h=k==1?7.702:8.779;
                shard(d,(i+k)%2==1?0xa61917:0x81182a,0x541526,0,h+2.026,r-3.267,0,h,r+.818,2.091,.708,true);
            }
            d.pop();
        }
        d.pop();
        d.push(0,0,5);
        turn(d,24,STEEL,7.714,1.47,8.037,2.745,8.618,3.159,10.113,3.867,10.798,3.907,11.052,3.845,11.084,.001);
        for(int i=0;i<14;i++){
            d.push(0,0,0).yaw(i*PI/7);
            for(int s:SIDE)shard(d,GOLD,RIM,0,8.669,3.158,s*.912,10.321,3.864,.556,.446,false);
            stone(d,FIRE,0,9.272,3.531,.59,.733);
            d.pop();
        }
        rim(d,8.482,3.275,.364,.199,BRASS,20);
        rim(d,10.673,4.149,.531,.277,HONEY,24);
        d.lit(LightCoordsUtil.FULL_BRIGHT);
        turn(d,24,0xff9308,11.013,3.742,11.124,3.57,11.229,.017);
        for(int i=0;i<35;i++){
            double x=3.339*cos(i*2.91),z=3.422*sin(i*2.91);
            d.box(x,11.147+sin(t*.262+i)*.159,z,.541,.466,.449,i%2==1?0xffbd19:0xff7106);
        }
        d.stallLight(night);
        d.pop();
        for(int s:SIDE){
            d.push(s*10,13.459,7.696);
            standard(d,0x9a0314,t+s*7,true,fine);
            d.pop();
            d.push(s*6.474,0,8.038);
            hammer(d,t+(s>0?24:0),s,fine);
            d.pop();
        }
        if(fine){
            pavement(d);
            CraftTable.goods(d,true);
            for(int j=0;j<3;j++){
                d.push(4*(j-1),1.562,9.516);
                boolean on=switch(stage){case 0->j==0;case 1->j==2;case 2->j==1;case 3->j==2;default->false;};
                if(on)d.lit(LightCoordsUtil.FULL_BRIGHT);
                stone(d,on?0xffcd13:0xcb4413,0,0,0,.818,.821);
                if(on){
                    d.push(0,.955+.166*sin(t*.123),-.234).yaw(t*.104);
                    shard(d,FIRE,LIGHT,0,-.365,0,0,.528,0,.582,.566,true);
                    d.pop();
                }
                d.stallLight(night);
                d.pop();
            }
        }
    }

    private static void hammer(FairPaint d,double t,int s,boolean fine){
        double k=t%48,high=2.069*span(k,7,32,38,43);
        bend(d,STEEL,.468,-1.298,1,0,-.856,6.388,0,0,6.913,0,.856,6.388,0,1.298,1,0);
        for(int j:SIDE){
            beam(d,BRASS,.16,.16,1.298*j,1,.293,.856*j,6.388,.293);
            d.box(j,5.27,0,.683,.415,.717,HONEY);
        }
        d.push(0,6.549,.417).lean(t*PI/24).tip(PI*.5);
        turn(d,14,RIM,-.372,0,-.37,1.146,.312,1.146,.322,0);
        rim(d,.31,1.243,.31,.113,HONEY,14);
        if(fine)for(int i=0;i<8;i++){
            d.push(0,0,0).yaw(PI*.25*i);
            d.box(0,.387,.667,.174,.182,.937,BRASS);
            d.box(0,0,1.228,.276,.54,.318,BRASS);
            d.pop();
        }
        d.pop();
        for(int i:SIDE){
            oval(d,GOLD,.355*i,6.324,1.154,.469,.631,.582,8);
            d.box(.39*i,6.421,1.701,.206,.117,.093,LEAD);
            bend(d,BRASS,.267,.435*i,6.637,1.391,.859*i,7.012,1.378,1.401*i,6.792,1.136,1.504*i,6.076,1.13,1.244*i,5.81,1.143,.954*i,6.065,1.129);
        }
        oval(d,BRASS,0,5.946,1.484,.424,.475,.543,7);
        d.box(0,4.426+high*.5,0,.385,3.351-high,.447,BRASS);
        d.box(0,2.421+high,0,1.477,.864,1.776,STEEL);
        d.box(0,2.11+high,0,1.543,.277,1.827,0xaa7061);
        d.box(0,1.44,0,2.097,.87,2.081,STEEL);
        d.box(0,1.948,0,1.397,.219,1.942,FIRE);
        if(k>43 || k<6)for(int j=0;j<11;j++){
            double b=(k+5)%48*.094;
            d.box(sin(j*3)*b*2.094,2+4.3*b*(1-b),.967+b*1.193,.095,.129,.096,LIGHT);
        }
    }

    private static void pavement(FairPaint d){
        d.push(0,1.024,16);
        for(int i=0;i<32;i++){
            d.push(0,0,0).yaw(i*PI/16);
            d.box(0,0,5.541,1.121,.036,.13,HONEY);
            d.box(0,0,4.974,.687,.041,.111,BRASS);
            shard(d,i%2==0?GOLD:RIM,BRASS,0,0,4.176,0,0,4.888,.683,.122,false);
            d.pop();
        }
        for(int i=0;i<22;i++){
            double a=i*.238,r=4.247-i*.119;
            d.push(sin(a)*r,.04,cos(a)*r).yaw(a);
            shard(d,FIRE,HONEY,-.717,0,.042,.67,0,0,1.298-i*.024,.146,true);
            d.pop();
        }
        d.push(0,.056,0).tip(-PI*.5);
        sun(d,1.396,9);
        d.pop();
        d.pop();
    }
}
