package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.BellMould;
import dev.wildercord.world.sites.oathhold.FifthBell;

/** The two half dials turn in opposition. The key hand picks out
 * the casting in use. Leave the keyhole over the actual gold block. */
final class BellClockwork {
    private BellClockwork(){}
    static final int LAPIS=0x193064,NIGHT=0x0e1838,PINE=0x016879,FIG=0x4e2433;
    static void plate(FairPaint d,int c,double z,double r,double h,int steps){
        d.push(0,0,z).tip(PI/2);
        turn(d,steps,c,-h,r,0,r,0,.0001);
        d.pop();
    }
    static void hoop(FairPaint d,int c,double z,double r,double w,int steps){
        d.push(0,0,z).tip(PI/2);
        band(d,-w*.23,r+w*.63,0,r+w*.46,c,steps);
        band(d,0,r+w*.46,0,r-w*.37,brighten(c,30),steps);
        band(d,0,r-w*.37,-w*.24,r-w*.54,tone(c,149),steps);
        d.pop();
    }

    static void dial(FairPaint d,int lod,double t,int n,BellMould b,double age){
        boolean fine=lod==2,active=age>=0;
        double kick=active?step(age,1,27)-step(age,117,147):0;
        int edges=fine?48:lod==1?32:24;
        d.push(0,-.32,0);
        plate(d,OXIDE,-.41,3.266,1.76,edges);
        plate(d,LAPIS,-.318,3.023,.103,edges);
        plate(d,PINE,-.309,2.384,.061,edges);
        hoop(d,RUSSET,-.243,3.137,.381,edges);
        hoop(d,HONEY,-.207,3.009,.107,edges);
        hoop(d,GOLD,-.201,3.268,.067,edges);
        hoop(d,BRASS,-.267,2.368,.066,edges);
        if(lod>0){
            for(int i=-18;i<=18;i++){
                double turn=i*PI/24;
                d.push(0,0,0).lean(turn);
                d.box(0,3.159,-.207,.119,.137,.051,i%4==0?LIGHT:GOLD);
                if(fine){
                    for(int j=-2;j<2;j++){
                        double a=.06*j;
                        double x=sin(a)*2.966,y=cos(a)*2.966;
                        double k=sin(a+.06)*2.966,h=cos(a+.06)*2.966;
                        rod(d,GOLD,.034,x,y-.17*abs(j)/2,-.169,k,h-.17*abs(j+1)/2,-.169);
                    }
                    d.push(.342,2.766,-.162).lean(.785);
                    d.box(0,0,0,.088,.088,.076,HONEY);
                    d.pop();
                }
                if(i%2==0 && abs(i)<=12){
                    double r=.056+.041*abs(sin(t*.057+i*1.441));
                    glint(d,.042,2.636,-.216,r,i%4==0?CANDLE:GOLD);
                }
                d.pop();
            }
            for(int i=-4;i<=4;i++){
                d.push(0,0,0).lean(i*PI/14);
                glint(d,.054,2.174,-.236,.119-.028*cos(t*.096+i),CANDLE);
                d.pop();
            }
        }
        d.pop();
        for(int s:SIDE){
            if(lod>0){
                gear(d,2.412*s,.271,-.19,.34,12,(t*.018+kick*3)*s,fine);
                gear(d,.916*s,-.958,-.131,.372,11,(-t*.021-kick*3)*s,fine);
                gear(d,3.638*s,.25,-.43,.639,17,(t*.009+kick*1.6)*s,fine);
                pendulum(d,s,t,age,lod);
            }
        }
        for(var m:BellMould.ALL){
            boolean top=m==BellMould.WREN || m==BellMould.HERON;
            int s=m.house.side;
            d.push(s*(top?1.51:2.036),top?.972:-.758,-.145);
            medallion(d,m,lod,t,n,m==b?kick:0);
            d.pop();
        }
        // The long gilt key turns to its stop. On the final stroke
        // the sun itself opens and there is a fifth point of light.
        double stop=switch(b){case WREN->1.001;case MOTH->1.923;case HERON->-1.001;case LILY->-1.923;};
        double idle=.071*sin(t*.048);
        double reach=2.453-kick*(b.house.bank()<0?1.155:.977);
        d.push(0,0,.394).lean(idle*(1-kick)+kick*stop);
        d.box(0,reach*.5,0,.078,reach,.087,HONEY);
        d.box(0,reach*.5,.054,.026,reach,.031,CANDLE);
        d.push(0,reach,.012);
        hoop(d,HONEY,.051,.152,.062,12);
        if(lod>0){
            d.box(.123,-.244,.01,.224,.068,.085,BRASS);
            d.box(.138,-.434,.01,.237,.075,.082,HONEY);
            glint(d,0,.172,.066,.161,CANDLE);
        }
        d.pop();d.pop();
        hub(d,lod,n,t,kick);
    }

    private static void gear(FairPaint d,double x,double y,double z,double r,int teeth,double theta,boolean fine){
        d.push(x,y,z).lean(theta).scale(r);
        hoop(d,GOLD,.059,.765,.221,teeth);
        for(int j=0;j<teeth;j++){
            d.push(0,0,0).lean(j*2*PI/teeth);
            d.box(0,.877,-.056,.196,.27,.202,j%3==0?COPPER:GOLD);
            if(j%3==0)d.box(0,.42,-.078,.099,.722,.178,BRASS);
            d.pop();
        }
        plate(d,fine?COPPER:LIGHT,.091,.244,.181,8);
        if(fine)plate(d,LIGHT,.158,.103,.081,6);
        d.pop();
    }

    private static void pendulum(FairPaint d,int side,double t,double age,int lod){
        double blow=age<0?0:span(age,0,13,14,23)+span(age,102,115,116,127);
        double spring=age<0?0:age>115?age-115:age>13?age-13:100;
        d.push(side*3.688,.311,-.162).scale(side,1,1);
        d.box(-.476,1.273,0,1.272,.158,.2,OXIDE);
        d.box(-.564,1.271,.112,1.28,.071,.055,GOLD);
        d.box(-.991,1.254,0,.192,.217,.279,BRASS);
        for(int k=0;k<2;k++){
            d.push(-.57-.284*k,1.241-.527*k,.141)
                .lean(.044*sin(.083*t+k)+.309*exp(-spring*.058)*sin(.461*spring+k)).scale(.221-k*.033);
            SoundBow.cast(d,BellMould.ALL.get((side<0?0:3)+(side<0?k:-k)).house,0,t,.518*blow);
            d.pop();
        }
        d.push(0,0,.149).lean(-.233+.57*blow+.014*sin(t*.08));
        d.box(0,.696,0,.128,1.682,.159,RUSSET);
        d.box(0,1.378,0,.616,.436,.417,STEEL);
        d.box(.035,1.417,.177,.462,.283,.168,ASH);
        for(int s:SIDE)d.box(.268*s,1.384,0,.133,.447,.474,GOLD);
        plate(d,BRASS,.186,.161,.332,10);
        plate(d,STEEL,.214,.068,.086,7);
        d.pop();
        d.pop();
    }

    private static void medallion(FairPaint d,BellMould b,int lod,double t,int n,double rise){
        boolean bright=b.active(n),wax=b.started(n);
        int sides=lod==2?22:lod==1?16:10;
        int field=bright?b.house.dye:wax?0x096e80:0x064458;
        int metal=bright?LIGHT:wax?HONEY:GOLD;
        plate(d,NIGHT,.008,.701,.204,sides);
        plate(d,field,.046,.632,.061,sides);
        if(lod==2 && b!=BellMould.MOTH)for(int s:SIDE){
            glint(d,.426*s,.319,.094,.05,bright?CANDLE:GOLD);
            if(b==BellMould.HERON)
                for(int k=0;k<3;k++){
                    double h=.178+.079*cos(k*3),x=.398*s+.059*k;
                    d.box(x,-.337,.124,.023,h,.023,HONEY);
                    d.box(x,h*.5-.306,.124,.046,.099,.033,GOLD);
                }
        }
        hoop(d,metal,.097,.651,.066,sides);
        if(lod==2)for(int j=0;j<20;j++){
            d.push(0,0,0).lean(j*PI*.1);
            d.box(0,.652,.107,.048,.047,.038,j%5==0?SNOWCAP:metal);
            d.pop();
        }
        if(bright || wax){
            d.push(0,.65,.112).lean(.785);
            d.box(0,0,0,.159,.159,.071,GOLD);
            d.box(0,0,.052,.117,.117,.058,bright?JADE:HONEY);
            d.pop();
            if(bright && lod>0)glint(d,0,.65,.209,.108+.056*sin(t*.103),LIGHT);
        }
        double mirror=b==BellMould.HERON?-1:1;
        d.push(0,0,.114+.073*rise).lean(.114*rise*sin(t*.277)).scale(.543*mirror,.544,.417);
        BellBadge.face(d,b.house,lod==2?1:0);
        d.pop();
        if(lod==2 && b==BellMould.WREN){
            bend(d,COPPER,.046,-.398,-.173,.176,-.214,-.285,.177,.128,-.338,.174,.44,-.211,.175);
            for(int s:SIDE)plume(d,0x99ca49,MOSS,.333*s,-.246,.173,.432*s,-.076,.165,.102,.041,false);
        }
        if(lod>0 && b.mark(n)>0){
            int count=b.mark(n)==1?1:2;
            for(int j=0;j<count;j++)glint(d,.19*(j-(count-1)*.5),-.486,.255,.111,LIGHT);
        }
    }

    private static void hub(FairPaint d,int lod,int score,double t,double lift){
        boolean done=FifthBell.open(score);
        int edges=lod==2?32:20;
        plate(d,OXIDE,.514,1.054,.791,edges);
        hoop(d,COPPER,.526,1.016,.151,edges);
        hoop(d,CANDLE,.553,1.046,.028,edges);
        d.push(0,0,.558).lean(.14*lift);
        for(int k=0;k<16;k++){
            d.push(0,0,0).lean(k*PI/8);
            double r=k%2==0?.967:.762;
            if(lod==0)d.box(0,r*.5,.021,.124,r,.084,GOLD);
            else{
                plume(d,k%2==0?HONEY:BRASS,LIGHT,.008,.303,0,0,r,.024,
                    .224,k%2==0?.078:.451,true);
                if(k%2==0)d.box(0,.611,.078,.039,.389,.041,CANDLE);
            }
            d.pop();
        }
        d.pop();
        plate(d,COPPER,.704,.461,.191,edges);
        hoop(d,GOLD,.734,.426,.059,edges);
        plate(d,HONEY,.745,.369,.052,edges);
        if(lod>0)for(int i=0;i<10;i++){
            d.push(0,0,0).lean(i*.2*PI);
            d.box(0,.32,.759,.04,.037,.042,done?SNOWCAP:COPPER);
            d.pop();
        }
        int hollow=done?0x00a6b9:STEEL;
        d.push(0,.092,.747);
        plate(d,LIGHT,.019,.148,.03,14);
        plate(d,hollow,.039,.119,.037,14);
        d.box(0,-.186,.029,.114,.235,.053,hollow);
        d.box(0,-.284,.029,.158,.082,.057,hollow);
        if(done){
            if((score&FifthBell.KEY)!=0)glint(d,0,0,.085,.166+.037*sin(t*.17),SNOWCAP);
            else{
                d.push(0,-.1,.092).lean(.627+.096*sin(t*.144));
                d.box(.107,0,0,.268,.069,.033,SNOWCAP);
                d.box(.225,0,0,.05,.097,.047,SNOWCAP);
                d.pop();
            }
        }
        d.pop();
    }
}
