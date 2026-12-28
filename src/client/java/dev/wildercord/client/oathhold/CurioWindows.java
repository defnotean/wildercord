package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.SecondHand;

/** Three window automata cut from wood, brass and watch glass.
 * On the left an empty suit, in the middle two hands on a rope,
 * on the right the lowering of the Stone Loach. Returning to Ollie
 * changes what comes up out of the water under the arch. */
final class CurioWindows {
    private CurioWindows(){}
    private static final int WHITE=0xfff4cc,BLUEGREY=0x566386,ENAMEL=0x194563,
        POLISH=0xbbdef0,FLAME=0xff7718,ROSE=0xb31243,WINE=0x671534;

    static void show(FairPaint d,double t,SecondHand b,int k){
        int dye=b.tie()==SecondHand.RED?CORAL:b.tie()==SecondHand.BRASS?GOLD:SILK;
        double q=t/220;
        double a=q-floor(q);
        double swing=sin(2*PI*a);
        double pull=span(a,.16,.43,.636,.799);
        for(int i=-1;i<=1;i++){
            int w=i==0?1:2;
            d.push(i*6,0,0);
            reveal(d,w,i==0?FIRE:CORAL,k);
            if(i<0)suit(d,swing,b.north()>=3,k);
            if(i>0)loach(d,a,pull,b.south()>=3,b.letter(),k);
            if(i==0)hands(d,pull,dye,b.tie()!=0,t,k);
            d.pop();
        }
        for(int s:SIDE){
            d.push(6.42*s,5.08,1.277).lean(.064*sin(s+t*.079));
            d.box(0,1.226,0,.124,2.857,.097,RIM);
            d.box(0,2.676,0,.365,.349,.177,HONEY);
            d.box(0,2.676,.102,.215,.184,.083,WHITE);
            d.push(0,0,0).scale(.883);
            seal(d,s,t,dye,k);
            d.pop();
            d.pop();
        }
        d.push(0,6.408,1.653);
        d.box(0,1.441,-.053,.233,2.936,.229,OXIDE);
        d.box(0,0,0,5.821,1.217,.246,WINE);
        d.box(0,0,.124,5.631,1.043,.139,ROSE);
        for(int s:SIDE){
            d.box(0,.58*s,.163,5.936,.127,.124,BRASS);
            d.box(0,.617*s,.218,5.994,.045,.043,LIGHT);
            plume(d,FLAME,GOLD,2.51*s,-.491,.21,3.638*s,.461,.21,.526,-.34,true);
            for(int i=0;i<3;i++){
                double u=1.13+.416*i;
                d.push(s*u,0,.251).lean(s*PI*.25);
                d.box(0,0,0,.263,.263,.104,HONEY);
                d.box(0,0,.073,.17,.17,.067,i==1?LIGHT:WINE);
                d.pop();
            }
        }
        d.push(0,.079,.343).scale(.88);
        halo(d,1,.153,18);
        d.push(0,-.09,.041).scale(.91);
        gauntlet(d,ENAMEL,GOLD,.78+.121*swing,k);
        d.pop();
        d.pop();
        d.pop();
    }

    private static void reveal(FairPaint d,int r,int dye,int k){
        double w=r*2+.935;
        d.box(0,1.217,-.404,w,2.435,.158,LEAD);
        d.box(0,1.176,-.312,w-.243,2.233,.051,ENAMEL);
        d.box(0,.082,.09,w+.034,.157,1.044,WINE);
        d.box(0,.104,.623,w+.053,.079,.053,HONEY);
        d.box(0,2.355,.19,w+.033,.155,.805,WINE);
        for(int s:SIDE){
            double x=s*(r+.322);
            d.box(x,1.239,.347,.213,2.423,.326,OXIDE);
            d.box(x,1.239,.521,.084,2.403,.051,GOLD);
            for(double y:new double[]{.23,2.032,2.254})d.box(x,y,.398,.326,.111,.367,HONEY);
            if(k>0){
                for(int j=0;j<3;j++){
                    double u=(r+.163-.143*j)*s;
                    plume(d,j==0?dye:CORAL,HONEY,u,2.38,.572,u-s*(.199+.162*j),
                        1.294+.272*j,.577,.206,s*.34,true);
                }
                tassel(d,dye,s*(r-.097),2.294,.622,.879,.036*s);
            }
        }
        for(int j=-2*r;j<=2*r;j++){
            double x=j*.452;
            d.box(x,2.292,.609,.417,.163,.067,j%2==0?dye:BRASS);
            d.push(x,2.198,.615).lean(PI*.25);
            d.box(0,0,0,.154,.154,.092,j%2==0?BRASS:LIGHT);
            d.pop();
        }
        if(k>0)for(int i=0;i<4*r;i++){
            double x=(i-2*r+.5)*.868*.5;
            glint(d,x,.715+.813*(.71+sin(i*83.51)), -.236,.082,i%2==0?JADE:GOLD);
        }
    }

    private static void seal(FairPaint d,int side,double t,int dye,int k){
        halo(d,.973,.172,14);
        d.push(0,0,0).tip(PI*.5);
        turn(d,14,WINE,-.081,0,-.08,.906,.091,.906,.092,0);
        d.pop();
        for(int s:SIDE){
            plume(d,HONEY,FLAME,.04*s,-.534,.147,.725*s,.451,.128,.239,s*.306,k>1);
            tassel(d,dye,s*.692,-.702,0,.898,.128*sin(t*.067+s));
        }
        d.push(0,-.029,.171);
        if(side<0)helm(d,false,k);
        else{
            stem(d,HONEY,.7,6,-.677,.05,0,.035,-.533,-.178,0,.154,.343,-.178,0,.163,.667,.047,0,.022);
            d.box(0,.232,.043,.074,.727,.062,BRASS);
            d.box(.227,.278,.106,.327,.348,.046,dye);
            d.box(-.16,.374,.108,.239,.248,.054,FLAME);
        }
        d.pop();
    }

    private static void suit(FairPaint d,double q,boolean done,int k){
        d.push(0,.253,.074).yaw(q*.424);
        turn(d,12,OXIDE,-.111,0,-.105,.717,0,.677,.065,.401,.068,0);
        rim(d,0,.609,.074,.038,GOLD,12);
        d.box(0,.632,0,.211,1.133,.224,DARK);
        d.push(0,.033,0);
        for(int j=0;j<4;j++){
            int col=j==0?ENAMEL:j==3?BLUEGREY:POLISH;
            double r=.365+.062*j,y=.478+.178*j;
            band(d,y,r,y+.185,r+.052,col,10);
            rim(d,y,r+.022,.064,.018,j==2?GOLD:BLUEGREY,10);
        }
        d.pop();
        for(int s:SIDE){
            plume(d,done?CORAL:ROSE,BRASS,.172*s,1.289,-.076,.722*s,.094,-.125,.525,-s*.176,k>1);
            d.push(.572*s,1.137,0).lean(-s*(.328+q*.16));
            for(int j=0;j<3;j++){
                double y=-j*.119;
                d.box(0,y,0,.38+j*.023,.194,.561,j==0?SILK:j==1?GOLD:POLISH);
                d.box(0,y-.086,0,.437,.051,.604,j==2?GOLD:ENAMEL);
            }
            d.pop();
        }
        d.box(0,.493,.393,.847,.18,.238,WINE);
        d.box(0,.495,.545,.18,.18,.103,HONEY);
        d.push(0,.886,.579).lean(PI*.25);
        d.box(0,0,0,.306,.302,.069,GOLD);
        d.box(0,0,.046,.194,.192,.067,done?JADE:ROSE);
        d.pop();
        d.push(0,1.413,0).yaw(-.36*q).scale(.698);
        helm(d,done,k);
        d.pop();
        d.pop();
        for(int u:new int[]{-2,-1,1,2}){
            int s=Integer.signum(u);
            d.push(s*(abs(u)==1?1.018:1.503),.168,.159).yaw(-s*.32);
            d.box(0,.134,.131,.31,.268,.465,STEEL);
            d.box(0,.207,.227,.324,.12,.336,BRASS);
            turn(d,7,BLUEGREY,.238,.121,.736,.184,1.013,.209,1.047,0);
            rim(d,.373,.164,.063,.026,GOLD,7);
            rim(d,.957,.229,.085,.036,SILK,7);
            d.box(0,.691,.147,.184,.482,.106,POLISH);
            d.pop();
        }
    }
    private static void helm(FairPaint d,boolean crest,int k){
        turn(d,10,BLUEGREY,-.389,.17,-.314,.374,.211,.445,.419,.236,.49,.06,.49,0);
        rim(d,.087,.476,.126,.031,GOLD,10);
        d.box(0,-.044,.419,.684,.126,.071,LEAD);
        for(int s:SIDE){
            d.box(.163*s,-.041,.458,.198,.051,.035,crest?JADE:HONEY);
            d.push(s*.246,-.221,.378).yaw(.471*s);
            d.box(0,0,0,.319,.217,.156,ENAMEL);
            d.box(0,-.109,0,.32,.04,.151,BRASS);
            d.pop();
        }
        d.box(0,-.092,.496,.093,.432,.104,SILK);
        d.box(-.112,.25,.369,.161,.102,.032,STEEL);
        if(crest)for(int i=0;i<3;i++)
            plume(d,FLAME,HONEY,0,.333,0,-.763+.24*i,.654+.114*i,-.091,.215,-.511,k>1);
    }

    private static void hands(FairPaint d,double pull,int dye,boolean tied,double t,int k){
        d.push(0,1.196,-.204);
        halo(d,.896,.107,16);
        d.push(0,0,0).lean(.31*sin(t*.041));
        sun(d,.728,9);
        d.pop();
        d.pop();
        for(int s:SIDE){
            double x=s*(.433+.24*pull);
            double y=1.23+s*(.258-.531*pull);
            d.push(x,y,.273).lean(s*(.344-.43*pull)).scale(s*.821,.836,.875);
            gauntlet(d,s>0?0xb24c24:0x803420,dye,.73+.24*pull,k);
            d.pop();
            if(tied)glint(d,x+.23*s,y+.652,.31,.088+.033*cos(t*.15+s),LIGHT);
        }
        stem(d,BRASS,.914,5,-1.302,1.39-pull*.43,.491,.068,-.643,1.229-pull*.52,.572,.072,
            0,1.164,.662,.085,.654,1.382+pull*.163,.618,.066,1.291,1.161+pull*.291,.536,.071);
        if(tied){
            d.push(0,1.16,.715).scale(.215);
            for(int s:SIDE){
                d.push(.629*s,0,0).scale(.841,.641,1);
                halo(d,.731,.226,8);
                d.pop();
                tassel(d,dye,s*.12,0,0,1.996,-.254*s);
            }
            d.pop();
        }
        d.push(0,.428,.047).tip(PI*.5);
        turn(d,12,RIM,-.303,.011,-.279,.32,.284,.32,.299,.011);
        for(int i=-2;i<=2;i++)rim(d,.094*i,.374,.112,.023,i==0?HONEY:dye,12);
        d.pop();
    }

    /** A stitched cuff and five separate plates. Curl each knuckle
     * around the rope, with the thumb crossing its outside edge. */
    static void gauntlet(FairPaint d,int leather,int dye,double grip,int k){
        d.box(0,-.092,0,.614,.686,.384,leather);
        d.box(0,-.108,.187,.54,.377,.107,OXIDE);
        d.box(0,-.104,.253,.446,.29,.039,leather);
        for(int i=0;i<4;i++){
            d.push((i-1.5)*.151,.192,0).tip(grip*.39);
            d.box(0,.148,0,.148,.308,.309,brighten(leather,22));
            d.box(0,.143,.158,.119,.186,.032,HONEY);
            d.push(0,.265,0).tip(grip*1.194);
            d.box(0,.119,0,.142,.161+.031*(3-i),.232,leather);
            d.box(0,.121,.121,.129,.063,.041,GOLD);
            d.pop();
            d.pop();
        }
        d.push(-.339,-.025,.09).lean(.433-.66*grip).tip(.7*grip);
        d.box(0,.064,0,.224,.456,.229,leather);
        d.box(0,.199,0,.244,.083,.259,BRASS);
        d.pop();
        for(int s:SIDE){
            d.box(0,-.453+.07*s,0,.738,.071,.517,GOLD);
            if(k>1)d.box(s*.288,-.12,.222,.031,.361,.047,SILK);
        }
        d.box(0,-.457,0,.796,.124,.569,dye);
        d.box(0,-.459,.299,.183,.188,.078,LEAD);
        d.box(0,-.459,.353,.107,.105,.031,LIGHT);
    }

    private static void loach(FairPaint d,double a,double load,boolean launch,boolean home,int k){
        double t=2*PI*a;
        for(int i=-4;i<=4;i++){
            double y=1.871-i*i*.053;
            d.box(.422*i,y,-.152,.456,.301,.191,i%2==0?BLUEGREY:POLISH);
            d.box(.422*i,y-.151,-.037,.447,.049,.077,HONEY);
            if(abs(i)==4)d.box(.422*i,.78,-.126,.294,.768,.212,STEEL);
        }
        for(int j=0;j<3;j++)for(int i=0;i<9;i++){
            double x=i*.441-1.76+.071*sin(t*3+j);
            double y=.293+.057*j+.062*cos(2*t+j+i*1.35);
            d.push(x,y,.739-j*.452).lean(.146*cos(t*2+i*1.31));
            d.box(0,0,0,.51,.167,.178,j==0?PEACOCK:j==1?BLUE:MOSS);
            d.box(0,.093,0,.348,.048,.177,(i*3+j)%5==0?WHITE:JADE);
            d.pop();
        }
        d.push(.44*cos(t)+.106,.732+.069*sin(t*3)-.113*load,.341).lean(.054*cos(2*t));
        stem(d,RIM,2.16,8,-1.282,.244,0,.066,-1.127,.012,0,.132,
            -.678,-.11,0,.21,.611,-.11,0,.218,1.087,.127,0,.163,1.286,.371,0,.019);
        stem(d,GOLD,1.535,6,-1.309,.303,.322,.047,-.76,.076,.311,.052,
            .621,.068,.332,.062,1.09,.213,.279,.055,1.28,.392,.247,.027);
        d.box(-.11,-.116,.366,1.503,.091,.124,WHITE);
        d.box(-.612,-.113,.436,.217,.107,.019,ROSE);
        for(int s:SIDE){
            d.box(s*.622,.416,0,.048,.937,.062,GOLD);
            d.box(s*.641,.807,.111,.093,.274,.087,HONEY);
            d.box(s*.622,.849,0,.182,.103,.183,WHITE);
        }
        for(int i=-3;i<=3;i++){
            d.push(i*.226,.933-abs(i)*.035,-.036).lean(i*-.056);
            d.box(0,0,0,.249,.128,.726,i%2==0?FLAME:0xf3490c);
            d.box(0,-.085,.349,.236,.109,.064,i%2==0?HONEY:CORAL);
            d.pop();
        }
        passenger(d,.406,.263,ROSE,.701,0x985633);
        if(launch)passenger(d,-.176,.078,BLUE,.96,0xe6a478);
        if(home){
            d.push(-.519,.152,.329).lean(-.137+.285*load).scale(.512);
            passenger(d,0,.087,JADE,2,0xc46c37);
            d.pop();
        }
        d.push(.818,.419,.265).lean(-.429+load*.868);
        d.box(0,0,0,.069,1.261,.089,HONEY);
        d.box(0,-.506,0,.163,.299,.119,BRASS);
        d.pop();
        d.pop();
        // Pavel comes up on his own feet once the ferryman has heard
        // where he lives. Until then only his orange cap shows.
        d.push(-1.642,home?.762:.453+.074*sin(4*t),.39);
        if(home)passenger(d,0,-.316,CORAL,1.036,0xc97946);
        d.box(0,home?.315:0,0,.346,.137,.303,FLAME);
        d.box(0,home?.372:.067,0,.282,.077,.237,HONEY);
        d.pop();
    }
    private static void passenger(FairPaint d,double x,double y,int coat,double size,int skin){
        d.push(x,y,.086).scale(size);
        d.box(0,.166,0,.303,.394,.236,coat);
        d.box(0,.205,.127,.248,.053,.062,BRASS);
        d.box(0,.464,0,.301,.294,.294,skin);
        d.box(0,.616,0,.321,.098,.32,LEAD);
        for(int s:SIDE){
            d.box(s*.073,.472,.151,.044,.057,.032,LEAD);
            d.box(s*.176,.264,.039,.082,.242,.152,tone(coat,204));
        }
        d.pop();
    }
}