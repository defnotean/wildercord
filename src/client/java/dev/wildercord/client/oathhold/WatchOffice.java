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

/** The sun office and its opposite number, the ready room.
 * The minute and hour hands read the overworld clock. */
final class WatchOffice {
    private WatchOffice(){}
    static double time(double sky,boolean minute){
        // Dawn is six o'clock. An overworld hour is a thousand ticks.
        return -2*PI*((sky+6000)%(minute?1000:12000))/(minute?1000:12000);
    }
    static void dial(FairPaint d,Silk colour,double sky,int lod){
        int rings=lod==2?32:lod==1?22:12;
        d.push(0,0,0).tip(.5*PI);
        turn(d,rings,BURL,-.242,.017,-.242,1.694,-.053,1.828,.038,1.68);
        turn(d,rings,0x121e53,.031,1.74,.041,.009);
        for(double r:new double[]{1.765,1.694,1.367,.466})rim(d,.078,r,r>1.7?.193:.057,.017,r>1.7?GOLD:HONEY,rings);
        d.pop();
        for(int j=0;j<24;j++){
            d.push(0,0,.125).lean(PI*j/12);
            if(j%3==0){
                double size=j%6==0?1.561:1.114;
                shard(d,j%6==0?HONEY:GOLD,LIGHT,0,.274,0,0,size,.068,.248,.134,lod>0);
                if(lod>0)d.box(0,1.857,0,.059,.237,.063,GOLD);
            }
            if(j%6==0 && lod>0)stone(d,colour.glass(),0,1.826,.006,.236,.376);
            if(lod>0){
                beam(d,GOLD,.034,.042,-.196,1.479,.036,0,1.626,.045);
                beam(d,BRASS,.034,.042,.196,1.479,.036,0,1.626,.045);
            }
            d.box(0,1.44,.047,j%2==0?.08:.046,j%2==0?.146:.074,.074,HONEY);
            d.pop();
        }
        for(boolean minute:new boolean[]{false,true}){
            d.push(0,0,minute?.349:.306).lean(time(sky,minute));
            double length=minute?1.423:.984;
            int ink=minute?CANDLE:HONEY;
            d.box(0,length*.358,0,.098,length*1.177,.067,0x6d250d);
            d.box(0,length*.348,.043,.062,length*1.134,.045,ink);
            shard(d,ink,GOLD,0,length-.473,.069,0,length,.069,.161,.066,lod>1);
            d.pop();
        }
        oval(d,GOLD,0,0,.449,.312,.312,.106,9);
        oval(d,colour.stone(),0,0,.531,.214,.214,.113,8);
        glint(d,0,0,.631,.142,CANDLE);
    }
    static void pennant(FairPaint d,GateQuarters q,Silk m,int lod,double t){
        int cloth=tone(q.archive()?m.dye():m.shade(),226);
        d.box(0,.057,0,1.034,.085,.104,GOLD);
        for(int i=-4;i<=4;i++){
            double off=.292*abs(i)/4.;
            double l=2.329+off;
            double z=.077*sin(i*1.61)+.036*cos(.062*t+i*.3);
            d.box(.094*i,-l*.5,z,.098,l,.067,abs(i)==4?GOLD:cloth);
            d.box(.094*i,.007,z,.105,.127,.155,abs(i)==3?HONEY:cloth);
            d.box(.094*i,-l+.051,z+.016,.109,.108,.094,GOLD);
        }
        d.push(0,-.999,.167);
        // A swallow woven in six long, gold stitches.
        for(int i:SIDE){
            shard(d,HONEY,GOLD,0,-.066,0,.332*i,.271,.032,.142,.049,false);
            shard(d,GOLD,HONEY,0,-.069,0,.183*i,-.416,.021,.077,.036,false);
        }
        d.box(0,.019,0,.091,.349,.059,CANDLE);
        if(lod==2)tassel(d,cloth,.393,-1.427,.049,.529,.063*sin(t*.08));
        d.pop();
    }

    static void lamp(FairPaint d,double x,double y,double z,boolean dark,int lod){
        int n=lod==2?10:7;
        d.push(x,y,z);
        turn(d,n,HONEY,0,.188,.063,.174,.113,.047,.658,.032,.717,.064,.739,0);
        d.box(-.083,.747,0,.338,.049,.047,BRASS);
        d.push(-.224,.657,0);
        glow(d);
        oval(d,LIGHT,0,-.024,0,.139,.138,.139,8);
        WatchCabinet.lamplight(d,dark);
        turn(d,n,0x097543,-.038,.31,.073,.273,.22,.162,.226,0);
        rim(d,.223,.146,.027,.011,GOLD,n);
        rim(d,-.047,.308,.041,.012,HONEY,n);
        d.pop();d.pop();
    }

    static void desk(FairPaint d,int wood,boolean dark,int lod){
        d.box(0,1.016,0,7.124,.087,1.125,BEAD);
        d.box(0,.953,.548,7.011,.071,.082,WALNUT);
        d.box(0,.983,.593,7.011,.033,.021,COPPER);
        d.box(0,.097,.53,7.044,.049,.047,BEAD);
        if(lod==0)return;
        for(int j=-3;j<=3;j++){
            d.push(j,.451,.518);
            drawer(d,.944,.826,lod);
            if(j%2==0)for(int s:SIDE){
                d.push(.226*s,0,.155).lean(PI/4);
                d.box(0,0,0,.183,.183,.047,BEAD);
                d.box(0,0,.023,.124,.124,.043,WALNUT);
                d.box(0,0,.058,.077,.077,.027,j==0?GOLD:COPPER);
                d.pop();
            }
            d.pop();
        }
        lamp(d,-1.471,1.05,-.097,dark,lod);
        stack(d,-2.239,1.063,.212,wood);
        stack(d,2.248,1.063,.037,BURL);
        d.push(-.36,1.061,-.219);
        turn(d,8,INDIGO,0,.153,.141,.156,.189,.071,.237,.082);
        rim(d,.233,.08,.043,.017,GOLD,8);
        plume(d,SNOWCAP,GOLD,0,.19,0,.413,.997,.02,.228,.456,true);
        d.pop();
        d.push(.605,1.067,.166).yaw(-.254);
        d.box(0,.034,0,.928,.084,.551,SILK);
        d.box(0,.093,0,.886,.036,.526,SNOWCAP);
        for(int j=0;j<4;j++)d.box(-.053,.119,-.165+.085*j,.559-.054*j,.022,.025,INK);
        d.box(.298,.139,.123,.13,.056,.13,CLARET);
        d.pop();
        d.push(1.326,1.067,.209);
        turn(d,7,GOLD,0,.131,.061,.134,.089,.057);
        turn(d,8,CLARET,.076,.056,.249,.061,.306,.099,.374,0);
        d.pop();
        d.box(-.862,1.192,.289,.429,.269,.391,0xe8c489);
        d.box(-.917,1.334,.26,.413,.031,.352,SILK);
    }
    static void draw(FairPaint d,GateQuarters q,Silk m,int rug,double t,double sky,boolean dark,int lod){
        int seed=q.gate().face().ordinal()+(q.gate().outer()?5:0);
        GuardRooms.rug(d,0,-.947,1.574,10.915,rug,lod);
        GuardRooms.rug(d,-4,-.297,1.253,8.107,rug,lod);
        d.push(0,4.154,-6.944).scale(.938);
        if(q.archive())dial(d,m,sky,lod);
        else WatchArms.crest(d,q,m,t,lod);
        d.pop();
        for(int s:SIDE){
            d.push(2.102*s,5.842,-7.019).scale(.944);
            pennant(d,q,m,lod,t+s*17);
            d.pop();
            tallLight(d,2.958*s,-5.181,t+s*13,dark,lod);
        }
        d.push(0,0,-6.479);
        shelf(d,seed,lod);
        if(lod>=1){
            d.push(-1.647,2.153,0);
            rolls(d,5,lod);
            d.pop();
            stack(d,1.289,2.154,.016,m.dye());
        }
        d.pop();
        d.push(q.archive()?2:3,0,0).yaw(-PI/2);
        if(q.archive())desk(d,m.dye(),dark,lod);
        else WatchArms.bench(d,m,dark,lod);
        d.pop();
        d.push(-6.496,0,0).yaw(PI/2);
        for(int s:SIDE){
            d.push(s*1.5,0,0);
            if(q.archive())bookcase(d,5,seed+8+s*3,lod);
            else WatchArms.rack(d,m,seed+s*5,lod);
            d.pop();
        }
        if(lod>0){
            for(int s:SIDE){
                d.push(4*s,0,1.016).scale(.551,.944,1);
                bookcase(d,4,seed-s,lod>1?1:0);
                d.pop();
            }
            d.box(0,2.447,.011,1.078,4.879,.114,WALNUT);
            for(double h:new double[]{.797,1.643,3.927,4.785})d.box(0,h,.104,1.112,.077,.416,BURL);
            d.push(0,3.991,.141);
            rolls(d,4,lod);
            d.pop();
            d.push(0,.866,.119);
            EnvelopeRack.packet(d,0,0,0,.634,.343,.13,rug,lod>1);
            d.pop();
            // A survey on linen, pegged between the bookcases.
            d.push(0,2.789,.127);
            d.box(0,0,0,1.111,1.852,.074,0xdab276);
            for(int s:SIDE)d.box(0,.902*s,.055,1.269,.13,.174,COPPER);
            for(int i=0;i<11;i++){
                d.box(.331*sin(1.16*i),.123*(i-5),.053,.201,.161,.042,0xc29b60);
                d.line(.376*cos(.68*i),.133*(i-5),.077,.376*cos(.68*(i+1)),.133*(i-4),.077,.026,PEACOCK);
            }
            d.pop();
        }
        d.pop();
    }
}
