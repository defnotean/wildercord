package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.masters.SectSilk;
import dev.wildercord.world.sites.oathhold.SandFighter;
import dev.wildercord.world.sites.oathhold.SandStand;
import dev.wildercord.client.oathhold.SandPaint.Mark;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.SandPaint.*;
import static java.lang.Math.*;

/** The opposing cloth houses wear their own embroidery. Each point
 * turns a scored pearl in its socket. A bell hangs between the names. */
final class GallerySilk {
    private GallerySilk(){}
    private static final int MIDNIGHT=0x221f33,IVORY=0xfff1c9,JADE=0x0d5c66;
    private static final int[] SIDE={-1,1};
    private static final int[] THREAD={
        0xff8146,0x68eecf,0xc0b7a6,0x9edafa,0xdaafff,0xa8ed70,0xc0aadc,0x9fceff,
        0xffce5c,0xfb697c,0x50d2c2,0xe1d5ce,0xea9866,0xef92cb,0xffe889,0xc6f269};
    private static final int[][] EMBROIDERY=sew();
    private static int[][] sew(){
        int[][] shapes=new int[16][7];
        for(var who:SandFighter.ALL){
            var cloth=SectSilk.of(who.school());
            for(int y=0;y<7;y++)for(int x=0;x<7;x++)
                if(cloth.stitch(x,y))shapes[who.ordinal()][y]|=1<<x;
        }
        return shapes;
    }

    static void standard(FairPaint d,SandStand guest,double time,double call,boolean fine){
        var who=guest.favourite();
        var post=guest.post();
        int side=who.side(),n=who.ordinal();
        double a=atan2(post.lx()-SandFighter.X,post.lz());
        int thread=THREAD[n],cloth=colour(side);
        d.push(0,25.63,0).yaw(a+PI);
        d.push(0,0,-45.73);
        d.box(0,0,0,6.446,.231,.263,OXIDE);
        d.box(0,.087,.094,6.219,.174,.159,GOLD);
        for(int k:SIDE){
            rod(d,OXIDE,.15,k*2.557,.022,0,k*2.557,.338,-1.516);
            rod(d,GOLD,.118,k*2.557,.022,0,k*2.557,1.166,-.87);
            if(fine)oval(d,CANDLE,k*3.139,.054,.031,.243,.241,.226,7);
        }
        double phase=time*.051+.731*n,z=0;
        for(int i=0;i<11;i++){
            double u=i*.1;
            double t=phase-.423*i;
            double wave=.211*sin(t)+.095*sin(2*t);
            z+=.53*u*(wave+.143+.35*call);
            d.push(0,-.371-i*.563,z).tip(-u*wave);
            int face=i==0 || i==9?GOLD:i==1 || i==10?cloth:side==1?0x182148:0x5c1629;
            d.box(0,0,0,4.844,.598,.123,face);
            for(int k:SIDE){
                d.box(2.321*k,0,.044,.311,.602,.147,cloth);
                if(fine)d.box(2.165*k,0,.115,.077,.583,.035,i%2==0?thread:GOLD);
            }
            if(i>=2 && i<9){
                int mask=EMBROIDERY[n][i-2];
                for(int j=0;j<7;j++)if((mask&1<<j)!=0)
                    d.box((j-3)*.525,0,.073,.533,.579,.061,call>.731?IVORY:thread);
            }
            if(i==10)for(int j=-3;j<=3;j++){
                double length=1.98-.364*abs(j);
                d.push(j*.678,-.21,0).tip(.146*sin(t+j*.54)-.117);
                d.box(0,-length*.5,0,.615,length,.117,j%2==0?cloth:tone(cloth,181));
                d.box(0,-length,0,.642,.227,.164,j==0?thread:GOLD);
                if(fine && j%2==0)tassel(d,thread,0,-length,0,.885,.143*sin(phase+j));
                d.pop();
            }
            d.pop();
        }
        d.pop();
        d.pop();
    }

    static void score(FairPaint d,Mark mark,double time,boolean fine){
        d.push(0,11.95,-30.75);
        if(mark!=null){
            d.box(0,2.121,.226,6.168,1.416,.681,GOLD);
            d.box(0,2.121,.469,5.968,1.215,.453,MIDNIGHT);
            for(int s:SIDE){
                d.box(s*2.376,1.411,0,.273,.688,.34,COPPER);
                d.push(3.072*s,2.12,.284).lean(PI/4);
                d.box(0,0,.142,.812,.812,.252,GOLD);
                d.box(0,0,.271,.524,.524,.266,JADE);
                d.pop();
            }
        }
        d.box(0,0,0,13.38,2.754,.74,OXIDE);
        d.box(0,.044,.116,13.48,2.526,.831,GOLD);
        d.box(0,.069,.283,13.262,2.34,.602,MIDNIGHT);
        for(int s:SIDE){
            int side=s<0?0:1;
            int points=mark==null?0:mark.score(side);
            double cheer=mark==null?0:mark.pulse(side);
            double t=time*.114+.24*s;
            int dye=points==2?GOLD:colour(side);
            d.box(s*3.407,.055,.546,6.104,2.243,.153,dye);
            d.box(s*3.616,.08,.597,5.226,1.967,.128,tone(colour(side),103));
            d.box(s*3.619,.051,.667,4.852,.062,.079,GOLD);
            for(int i=0;i<2;i++){
                double u=s*(1.213+4.797*i);
                boolean lit=points>i;
                d.push(u,.066,.713);
                d.push(0,0,.02).lean(.7854);
                d.box(0,0,0,.794,.792,.226,GOLD);
                d.box(0,0,.064,.68,.68,.27,OXIDE);
                d.pop();
                double pulse=lit && points==i+1?.117*cheer:0;
                if(fine){
                    oval(d,lit?CANDLE:STEEL,0,0,.292,.315+pulse,.324+pulse,.26,8);
                    if(lit)d.box(-.105,.104,.546,.181,.147,.083,0xffffff);
                }else d.box(0,0,.182,.512,.531,.281,lit?CANDLE:STEEL);
                d.pop();
            }
            d.box(s*6.429,1.147,-.889,.511,.516,3.678,OXIDE);
            rod(d,COPPER,.193,s*6.379,1.493,-.238,s*4.467,2.511,-2.23);
            d.push(6.43*s,.131,.296);
            for(int j=0;j<6;j++){
                double h=2.5-.335*j;
                d.push(s*.515*j,-.005+.113*j,0).lean(s*(.715-.068*j));
                d.box(0,h*.471,0,.602,h,.32,j%2==0?GOLD:COPPER);
                d.box(0,h*.631,.169,.373,h*.492,.213,j%2==0?CANDLE:GOLD);
                d.box(0,h,.138,.242,.381,.179,IVORY);
                d.pop();
            }
            d.pop();
            d.push(s*6.471,-1.086,0).lean(.078*sin(t)+s*.103);
            tassel(d,colour(side),0,0,.099,2.836,.05*sin(t*.587));
            if(fine)tassel(d,GOLD,.29*s,0,-.014,1.862,-.086*cos(t*.756));
            d.pop();
        }
        double strike=mark==null?0:mark.pulse(0)-mark.pulse(1);
        d.push(0,1.56,.871).lean(.48*strike+.039*sin(time*.063));
        rod(d,GOLD,.12,0,0,0,0,-.65,0);
        turn(d,10,COPPER,-.546,.032,-.647,.374,-.862,.52,-1.775,.579,-2.094,.876);
        rim(d,-2.074,.917,.249,.059,GOLD,10);
        rim(d,-.935,.566,.134,.046,CANDLE,10);
        d.box(0,-2.202,0,.115,.538,.106,OXIDE);
        oval(d,GOLD,0,-2.539,0,.271,.322,.258,7);
        if(fine){
            d.push(0,-1.469,.608).scale(.431);
            sun(d,.922,10);
            d.pop();
        }
        d.pop();
        d.pop();
    }
}
