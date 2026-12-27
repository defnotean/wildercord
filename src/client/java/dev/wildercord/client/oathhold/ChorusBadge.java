package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.StreetChorus;

/** Painted festival standards. Models point along local +Z, with a
 * return face for the street behind. A separate pivot for each load. */
final class ChorusBadge {
    private ChorusBadge(){}
    static int field(StreetChorus f){
        return switch(f.story()){
            case WEDDING->0x1459c9;
            case GLASS->0xd41c25;
            case DAWN->0x087260;
            case WHALE->0x11b3c1;
            case KITE->0xfa460e;
            case WHEEL->0x8023a3;
            case RAIN->0x6443d3;
            case SILK->0xa60b46;
            case OARS->0x206690;
            case LINE->0x087963;
        };
    }
    static int fringe(StreetChorus f){
        return switch(f.story()){
            case WEDDING,KITE,SILK->HONEY;
            case GLASS,WHEEL,LINE->CORAL;
            case DAWN,RAIN->0x82f6bd;
            case OARS,WHALE->JADE;
        };
    }
    static void standard(FairPaint d,StreetChorus f,double t,double cheer,int detail){
        double a=t*.115;
        boolean rich=detail==2;
        int color=field(f);
        d.push(0,0,0).yaw(PI+.37*sin(a*.57)+cheer*.46*sin(a*1.45));
        switch(f.story()){
            case WEDDING->sovereign(d,t,detail);
            case GLASS->lion(d,a,cheer,detail);
            case DAWN->highBell(d,a,detail);
            case KITE,WHALE->leap(d,f.story()==dev.wildercord.world.sites.oathhold.LanternStory.KITE,a,cheer,rich);
            case WHEEL->wheel(d,t,detail);
            case RAIN->rain(d,t,rich);
            case SILK->bloom(d,a,cheer,detail);
            case OARS->locks(d,a,rich);
            case LINE->rope(d,t,rich);
        }
        if(cheer>.28 && detail>0)for(int i=0;i<7;i++){
            double b=a*.71+i*PI*2/7,x=1.174*(1+.193*sin(a+i));
            glint(d,x*sin(b),x*cos(b),.05,.144*cheer*(.681+.311*sin(3*a+i)),i%2==0?LIGHT:fringe(f));
        }
        // Two tails fixed below the centre of gravity. They respond
        // later than the head when the bearer changes direction.
        for(int s:SIDE){
            double u=.324*s;
            d.box(u,-.49,0,.704,.058,.067,BRASS);
            d.push(.57*s,-.49,0).lean(s*.16+.17*sin(a-1.35+s*.54)).tip(.17*cos(.7*a+s));
            d.box(0,-.39,0,.141,.79,.037,color);
            d.box(0,-.65,0,.144,.083,.043,LIGHT);
            d.box(0,-.71,0,.144,.033,.043,HONEY);
            if(detail>0)tassel(d,fringe(f),0,-.78,0,.418,.31*sin(a-2.33+s*.26));
            d.pop();
        }
        d.pop();
    }
    private static void sovereign(FairPaint d,double t,int detail){
        d.push(0,0,0).lean(t*.0097);
        int n=detail==0?8:12;
        for(int i=0;i<n;i++){
            d.push(0,0,0).lean(i*PI*2/n);
            shard(d,i%2==0?GOLD:FIRE,HONEY,0,.324,0,.071,i%2==0?1.22:.962,0,.307,.117,false);
            if(detail>0)d.box(0,.79,.094,.056,.119,.078,LIGHT);
            d.pop();
        }
        if(detail>0)halo(d,.674,.06,20);
        d.pop();
        oval(d,INDIGO,0,0,0,.61,.61,.144,9);
        for(int i:SIDE){
            d.push(0,0,i*.112).yaw(i<0?PI:0);
            if(detail>0)halo(d,.486,.119,18);
            sun(d,.437,8);
            d.pop();
        }
    }
    private static void lion(FairPaint d,double a,double cheer,int quality){
        double blink=.83+.17*cos(1.47*a);
        double jaw=sin(2.38*a);
        d.push(0,.026*sin(a),0).lean(.101*cos(a));
        oval(d,CLARET,0,.085,-.114,.756,.721,.46,9);
        // A roundel of curled locks and a chased mirror. The back
        // faces the spectators opposite the drummer on this turn.
        d.push(0,.082,-.495).yaw(PI);
        for(int i=0;i<12;i++){
            d.push(0,0,0).lean(i*PI/6+.06*sin(a));
            plume(d,i%2==0?FIRE:CORAL,HONEY,0,.22,.083,.098,.67,-.182,.246,.273,false);
            if(quality>0)oval(d,i%2==0?SILK:GOLD,.086,.534,-.021,.056,.084,.09,5);
            d.pop();
        }
        oval(d,LEAD,0,0,.096,.427,.429,.148,8);
        oval(d,GOLD,0,0,.185,.389,.391,.169,8);
        oval(d,JADE,0,0,.235,.297,.298,.156,8);
        d.push(0,0,.359).lean(.037*a);
        sun(d,.215,8);
        d.pop();
        if(quality>0){
            for(int s:SIDE){
                stem(d,GOLD,.74,5,s*.267,-.176,.151,.051,s*.44,-.141,.041,.063,s*.589,-.243,-.094,.043,
                    s*.551,-.456,-.194,.032,s*.436,-.476,-.264,.018);
                tassel(d,CANDLE,s*.541,-.426,-.171,.454,.19*sin(a+1.113*s));
            }
        }
        d.pop();
        for(int s:SIDE){
            for(int k=0;k<5;k++){
                d.push(0,.087,-.02).lean(s*(.414+k*.554));
                plume(d,k%2==0?CORAL:FIRE,HONEY,0,.39,0,.33,.994,-.031,.516,.31,false);
                if(quality>0)oval(d,k%2==0?GOLD:SILK,0,.699,.082,.137,.141,.095,6);
                d.pop();
            }
            oval(d,VERMILION,.591*s,.539,-.04,.26,.32,.181,6);
            oval(d,HONEY,.568*s,.547,.12,.152,.217,.094,6);
            double x=.324*s;
            oval(d,LEAD,x,.167,.272,.33,.327,.148,8);
            oval(d,SNOWCAP,x,.167,.365,.279,.283*blink,.092,8);
            oval(d,JADE,x,.161,.42,.202,.202*blink,.093,7);
            oval(d,LEAD,x-s*.021,.158,.496,.144,.156*blink,.049,7);
            if(quality>0)oval(d,LIGHT,x-.062,.2,.538,.052,.059,.038,6);
            stem(d,HONEY,.84,6,.026,.295,.329,.022,x,.476,.404,.122,s*.616,.454,.285,.073,s*.762,.554,.12,.014);
            oval(d,CORAL,s*.451,-.136,.232,.253,.25,.196,7);
            plume(d,SNOWCAP,GOLD,.094*s,-.155,.551,.758*s,-.207,.379,.151,-.618,false);
            if(quality>0)tassel(d,HONEY,s*.664,-.192,.16,.61,.195*sin(a+s));
        }
        oval(d,BRASS,0,-.019,.433,.238,.138,.138,7);
        oval(d,LEAD,0,-.043,.564,.152,.097,.082,7);
        oval(d,LEAD,0,-.284,.284,.418,.179,.199,7);
        d.push(0,-.239,.036).tip(.336+(.194+cheer*.13)*jaw);
        oval(d,VERMILION,0,-.122,.31,.414,.114,.235,8);
        for(int i=-2;i<=2;i++)d.box(.13*i,-.032,.453-.024*abs(i),.103,.087,.093,LIGHT);
        if(quality>0)for(int i=-2;i<=2;i++)
            plume(d,i==0?HONEY:CORAL,GOLD,i*.081,-.156,.324,i*.123,-.69+abs(i)*.105,.217,.117,.34,false);
        d.pop();
        d.push(0,.643,.36);
        shard(d,JADE,LIGHT,0,-.237,0,0,.297,0,.34,.198,quality==2);
        d.pop();
        d.pop();
    }
    private static void highBell(FairPaint d,double a,int quality){
        for(int s:SIDE){
            for(int i=0;i<4;i++){
                double x=s*(1.18-.127*i),y=.573-i*.234+.099*cos(a-i*.47);
                plume(d,i%2==0?JADE:SNOWCAP,GOLD,s*.094,.107-i*.122,0,x,y,.074*i,.286,s*.53,quality==2);
            }
        }
        d.push(0,.496,0).lean(.297*sin(a));
        LittleHull.bell(d,.804);
        oval(d,DARK,0,-.958,0,.129,.161,.128,6);
        rim(d,-.468,.396,.133,.017,PEACOCK,9);
        if(quality>0)for(int k:SIDE){
            d.push(0,-.469,k*.403).yaw(k>0?0:PI);
            sun(d,.153,6);
            d.pop();
        }
        d.pop();
        d.push(0,.683,0);
        halo(d,.227,.089,10);
        d.pop();
    }
    static void leap(FairPaint d,boolean carp,double a,double cheer,boolean rich){
        int back=carp?VERMILION:PEACOCK,scale=carp?FIRE:JADE;
        d.push(0,0,0).lean(.23+.114*cos(a)).tip((.143+.27*cheer)*sin(a));
        oval(d,back,.044,0,0,.84,.411,.381,9);
        oval(d,carp?HONEY:SILK,.089,-.138,0,.714,.302,.33,8);
        d.push(-.642,0,0).yaw(.53*sin(a));
        for(int s:SIDE)plume(d,scale,LIGHT,.049,0,0,-.78,s*.592,.044,.44,.32*s,rich);
        d.pop();
        for(int s:SIDE){
            oval(d,LIGHT,.522,.089,.267*s,.149,.157,.069,7);
            oval(d,LEAD,.571,.084,.303*s,.083,.099,.059,6);
            if(rich)for(int k=0;k<4;k++)for(int i=0;i<3;i++){
                double x=.212-k*.201-.077*(i%2),y=.217-.16*i;
                double z=s*.397*sqrt(max(0,1-x*x/.65-y*y/.197));
                oval(d,(i+k)%2==0?scale:brighten(scale,44),x,y,z,.129,.099,.029,5);
            }
            int n=carp?2:4;
            for(int j=0;j<n;j++)plume(d,j%2==0?scale:SNOWCAP,LIGHT,.091,-.062,.319*s,
                -.717-j*.109,(carp?.199:.798)-j*.224+.229*cos(a-.28*j),s*(carp?.583:1.06),.28,.23,false);
            if(carp)stem(d,HONEY,.77,5,.68,-.169,.13*s,.043,1,-.204,.238*s,.031,1.201,-.066,.18*s,.008);
        }
        plume(d,scale,GOLD,.102,.296,0,-.52,.731,0,.342,.41,false);
        d.pop();
    }
    private static void wheel(FairPaint d,double t,int quality){
        double a=t*.037;
        d.push(0,0,0).lean(a);
        if(quality>0)halo(d,.851,.098,24);
        for(int i=0;i<8;i++){
            d.push(0,0,0).lean(i*PI*.25);
            d.box(0,.407,0,.063,.882,.069,quality>0?GOLD:HONEY);
            d.push(0,.847,0).lean(-a-i*PI*.25);
            int c=i%2==0?CORAL:PLUM;
            d.box(0,-.021,0,.272,.243,.232,c);
            d.box(0,.054,0,.239,.123,.238,LIGHT);
            d.box(0,.143,0,.326,.061,.299,CLARET);
            if(quality==2){
                d.box(0,.039,0,.033,.16,.251,RIM);
                d.box(0,-.098,0,.287,.038,.249,HONEY);
            }
            d.pop();
            d.pop();
        }
        oval(d,GOLD,0,0,0,.252,.252,.218,7);
        if(quality>0)for(int s:SIDE)glint(d,0,0,s*.221,.171,LIGHT);
        d.pop();
    }
    private static void rain(FairPaint d,double t,boolean rich){
        d.push(0,.24,0);
        oval(d,PLUM,0,0,0,.95,.253,.36,9);
        for(int i=-2;i<=2;i++){
            double h=.295+.131*cos(i*1.821+t*.076);
            oval(d,i%2==0?SNOWCAP:0xa795f1,i*.39,.119+.048*cos(i+t*.091),0,.372,h,.343,7);
            double p=(t*.02437+9.741*(i+2))%1;
            double y=-.132-1.11*p;
            shard(d,JADE,LIGHT,i*.396,y,.114,i*.396,y-.33*sin(PI*p),.114,.189,.109,rich);
        }
        sun(d,.164,6);
        if(rich)for(int i:SIDE){
            d.push(i*.522,.136,i*.368);
            glint(d,0,0,0,.162,LIGHT);
            d.pop();
        }
        d.pop();
    }
    private static void bloom(FairPaint d,double a,double cheer,int quality){
        d.push(0,0,0).lean(-a*.14);
        for(int k=0;k<(quality==0?1:2);k++){
            int n=k==0?11:9;
            for(int i=0;i<n;i++){
                double b=i*PI*2/n;
                double h=(1.04-k*.213)+.139*sin(b*3+a)+.24*cheer;
                d.push(0,0,0).lean(b+.37*k);
                plume(d,k==0?CORAL:BRASS,HONEY,0,.128,k*.167,.209,h,.22*cos(b+a)+k*.32,
                    .482,-.81,quality==2 && k==1);
                d.pop();
            }
        }
        oval(d,HONEY,0,0,0,.412,.401,.341,8);
        if(quality>0)for(int s:SIDE){
            d.push(0,0,s*.294).yaw(s==1?0:PI);
            sun(d,.35,7);
            d.pop();
        }
        d.pop();
    }
    private static void locks(FairPaint d,double a,boolean rich){
        for(int s:SIDE){
            d.push(0,0,0).lean(s*(.716+.147*sin(a)));
            d.box(0,-.199,s*.091,.112,1.803,.085,GOLD);
            shard(d,JADE,LIGHT,0,.381,s*.084,0,1.447,s*.084,.414,.124,rich);
            d.box(0,-1.082,s*.094,.264,.094,.106,HONEY);
            d.pop();
        }
        d.push(0,-.03+.103*cos(a),0).lean(.18*sin(a));
        stem(d,INDIGO,1.72,7,-.83,.028,0,.008,-.46,-.29,0,.147,.404,-.293,0,.154,.811,.066,0,.003);
        d.box(0,.184,0,.072,1.074,.079,BRASS);
        for(int s:SIDE){
            double h=s==1?.634:.487;
            plume(d,s==1?SILK:JADE,GOLD,s*.072,-.112,0,s*.27,h,.04,.531,.47*s,rich);
        }
        d.pop();
    }
    private static void rope(FairPaint d,double t,boolean rich){
        for(int s:SIDE){
            d.push(.464*s,.137,0).lean(-s*.38);
            stem(d,s>0?HONEY:JADE,1,rich?9:6,-s*.392,-.412,0,.062,-s*.413,.26,0,.091,
                 -s*.249,.621,.022,.101,s*.149,.72,.022,.091,s*.37,.347,0,.087,
                 s*.146,-.087,.089,.097,-.414*s,-.359,.124,.085,-.917*s,-.721,0,.044);
            d.pop();
            d.push(s*.53,.064,0).lean(.331*sin(t*.143+s));
            LittleHull.bell(d,.594);
            d.pop();
        }
        d.push(0,-.161,.184).lean(PI*.25);
        d.box(0,0,0,.351,.351,.147,VERMILION);
        d.box(0,0,0,.261,.261,.169,GOLD);
        d.pop();
        if(rich)tassel(d,CORAL,0,-.337,.218,.852,.371*sin(t*.154));
    }
}
