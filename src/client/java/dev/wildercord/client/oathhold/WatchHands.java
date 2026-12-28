package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.RailWatch;
import org.joml.Vector3f;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.WatchFleet.*;
import static java.lang.Math.*;

/** Each crew passes a different object down to the other watch.
 * Keep a mallet in one palm, a bolt of cloth between two. */
final class WatchHands {
    private WatchHands(){}
    private static final int[] SIDES={-1,1};
    private static final int WOOD=0x803629;
    static void draw(FairPaint d,RailWatch f,Vector3f hi,Vector3f lo,Vector3f mid,
                     double t,int side,int detail,double work,double lift){
        int i=f.berth()?f.boat():f.id()==17?3:f.id()==18?0:5;
        int dye=GLASS[i];
        boolean near=detail==2;
        double angle=atan2((hi.y-lo.y)*side,abs(hi.x-lo.x));
        double length=hi.distance(lo);
        // Long epaulette, brass chevron and silk tie. Day watch get
        // one stripe, the night watch two and a little silver crescent.
        int l=f.berth() && f.late()?SNOWCAP:GOLD;
        d.push(-side*6.12,21.95+lift,0).lean(.18*side);
        d.box(0,0,0,4.91,.72,5.7,dye);
        d.box(0,.424,0,4.42,.31,5.38,l);
        d.box(.3*side,-.62,-2.62,2.75,1.89,.54,dye);
        if(near){
            for(int k=-1;k<=1;k++)d.box(-side*2.26,-.34,k*1.61,.48,1.51,.62,l);
            d.push(.3*side,-.72,-2.96).lean(.79);
            d.box(0,0,0,1.04,1.04,.335,l);
            d.pop();
            if(f.berth() && f.late())d.box(0,.68,0,1.42,.27,5.51,dye);
        }
        d.pop();
        switch(f.gesture()){
            case TAPER -> {
                d.push(hi.x,hi.y,hi.z).tip(.139*sin(t*.083)).lean(.097*side);
                bend(d,GOLD,.204,0,.036,0,-1.476,-2.57,0,-1.61,-3.76,0,
                    1.61,-3.76,0,1.476,-2.57,0,0,.036,0);
                d.push(0,-7.478,0).scale(5.171);
                lamp(d,i,t,near);d.pop();
                d.pop();
                d.push(lo.x,lo.y,lo.z).lean(side*-.842).tip(.41);
                d.box(0,.762,0,.628,6.8,.626,WOOD);
                d.box(0,4.07,0,.921,1.46,.921,COPPER);
                oval(d,CANDLE,0,5.23+.22*sin(t*.641),0,.46,.89,.46,6);
                d.pop();
            }
            case CUTTER -> {
                d.push(lo.x,lo.y+.578,lo.z-.611).lean(-.084*side).yaw(.11*side);
                d.box(1.42*side,0,0,12.58,1.815,1.65,WOOD);
                d.box(side*1.42,.64,-.823,12.601,.37,.22,COPPER);
                for(double z:new double[]{-3,3.1,6.2})d.box(z*side,0,0,.39,1.961,1.73,z==3.1?dye:GOLD);
                if(near)for(int k=0;k<5;k++)d.box((.87*k-2.46)*side,0,-.897,.123,.821-.296*(k%2),.167,SILK);
                d.pop();
                d.push(hi.x,hi.y,hi.z).lean(side*(.28+.65*work*sin(t*.266+f.id()))).tip(-.23);
                d.box(0,.55,0,.794,5.7,.84,RUSSET);
                d.box(0,3.424,0,4.034,1.81,1.87,STEEL);
                d.box(0,3.424,0,.691,1.92,1.96,GOLD);
                for(int s:SIDES)d.box(1.94*s,3.424,0,.512,1.993,2.061,ASH);
                d.pop();
            }
            case PATCH,LACER,SPOOL -> {
                int thread=i==2?SNOWCAP:CORAL;
                d.push(lo.x,lo.y+.941,lo.z-.187).tip(.43).lean(side*.278);
                turn(d,8,thread,-1,1.43,.63,1.52,1.33,1.46);
                for(int s:SIDES)rim(d,s*1.33,1.747,.395,.167,GOLD,8);
                d.box(0,0,0,.541,3.92,.56,WOOD);
                d.pop();
                d.push(hi.x,hi.y,hi.z).lean(side*.319);
                d.box(0,.445,0,.139,4.81,.151,SNOWCAP);
                oval(d,GOLD,0,2.709,0,.316,.539,.318,6);
                d.pop();
                bend(d,thread,.105,hi.x-side*.34,hi.y+2,hi.z,mid.x,mid.y-.97,mid.z-.927,lo.x,lo.y,lo.z-1.451);
                d.push(hi.x,hi.y-2.3,hi.z).lean(.629*cos(t*.257));
                d.box(0,-1.37,0,3.416,3.83,.341,thread);
                d.box(0,-2.84,0,3.51,.387,.446,GOLD);
                if(i==4)for(int k=0;k<3;k++)d.box(0,-k*.914,0,.383,.381,.698,SNOWCAP);
                d.pop();
            }
            case FOLDER -> {
                d.push(mid.x,mid.y,mid.z).lean(angle).tip(.26);
                d.box(0,-1.81,0,length,4.58,.264,dye);
                d.box(0,-3.66,0,length,.37,.341,SILK);
                for(int s:SIDES)d.box(s*(length/2-.352),-1.797,0,.334,4.613,.31,GOLD);
                d.push(0,-1.68,0).lean(PI/4);
                d.box(0,0,0,1.691,1.691,.526,SNOWCAP);d.pop();
                d.pop();
            }
            case READER,LEDGER -> {
                d.push(mid.x,mid.y-.28,mid.z).lean(angle).tip(.483);
                for(int s:SIDES){
                    d.push(0,0,0).yaw(s*.293);
                    d.box(1.938*s,0,0,3.947,5.66,.887,dye);
                    d.box(1.944*s,.02,0,3.637,5.179,1.141,SILK);
                    if(near)for(int j=0;j<5;j++)d.box(s*1.874,1.61-j*.628,0,2.776-.49*(j%2),.28,1.17,j==1?CORAL:DARK);
                    d.pop();
                }
                d.pop();
                d.push(hi.x,hi.y,hi.z).lean(side*-.43);
                d.box(0,1.34,0,.29,7.124,.29,GOLD);
                oval(d,SNOWCAP,0,4.816,0,.821,2.45,.33,6);d.pop();
            }
            default -> {
                d.push(mid.x,mid.y,mid.z).lean(angle);
                turn(d,9,WOOD,-1.419,.041,-1.239,2.902,.53,4.109);
                rim(d,.492,4.221,.587,.213,COPPER,9);
                turn(d,9,i==5?0xf69837:GLASS[i],.533,4.123,.593,0);
                if(f.id()==7){
                    d.push(0,.61,0).scale(3.7);
                    LittleHull.bell(d,.18);d.pop();
                }else for(int s:SIDES){
                    oval(d,s<0?MOSS:SILK,1.466*s,.615,s*.674,1.01,.432,.832,6);
                    if(near)for(int k=0;k<3;k++){
                        double q=(t/32+k/3.+s*.11)%1;
                        double w=.37*(1-q);
                        d.box(1.17*s+.446*cos(q*7+s),1.19+q*3.56,s*.432,w,w*1.412,w,SNOWCAP);
                    }
                }
                d.pop();
            }
        }
    }
}
