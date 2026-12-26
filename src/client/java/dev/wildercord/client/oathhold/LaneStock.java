package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.Lane;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

/** Models are in blocks from the middle of the carved stone, with the
 * open street towards +Z. Keep the view through the middle of each shop. */
final class LaneStock {
    private LaneStock(){}
    private static final int[] ENDS={-1,1};
    static final int ASH=0xda9450,OAK=0x91482d,WAX=0xffe2a3,TEAL=0x1c8a88,
        BLUE=0x263d8e,DEEP=0x18193c,RED=0xbd2346,BLACK=0x291929,SILVER=0xa2b6c1;
    static final int[] DYES={RED,0x9c298c,0xf6752c,BLUE,TEAL,0x5c265f};
    private static final int[] SPICE={0xe93916,0xffb415,0x8fbe33,0x8d3517};

    static void goods(FairPaint d,Lane l,double t){
        d.box(0,-.034,.006,1.067,.091,1.075,DARK);
        d.box(0,.017,.008,1.028,.029,1.041,OAK);
        d.box(0,-.261,.532,.679,.389,.068,STEEL);
        d.box(0,-.255,.571,.602,.337,.025,GOLD);
        d.box(0,-.248,.59,.524,.284,.021,DARK);
        d.push(0,-.235,.613).lean(PI/4);
        d.box(0,0,0,.179,.179,.048,0x177451);
        d.box(-.018,.018,.031,.131,.131,.049,0x51d376);
        d.box(-.043,.041,.061,.051,.062,.02,0xecffdb);
        d.pop();
        for(int sign:ENDS)d.box(sign*.376,-.137,.565,.064,.081,.069,COPPER);
        switch(l.trade()){
            case ANVILS -> tools(d);
            case COOPERS -> tubs(d);
            case COPPERSMITHS -> pots(d);
            case LOCKS -> keys(d,t);
            case BOOKBINDERS -> library(d,l.cut());
            case HERBS -> herbs(d,t);
            case GLOBES -> chart(d,t);
            case DRAUGHTS -> charts(d);
            case RUGS -> carpets(d,l.cut());
            case SPICES -> jars(d,l.cut());
            case BAKERS -> pies(d,t);
            case SILKS -> silks(d,l.cut());
            case NETS -> floats(d,t);
            case TACKLE -> hooks(d,t);
            case SALMON -> catchOfTheDay(d);
            case STEVEDORES -> ship(d,l.cut());
        }
    }

    static void hoop(FairPaint d,double x,double y,double z,double r,double w,int paint){
        d.push(x,y,z).tip(PI/2);
        turn(d,12,paint,-w*.54,r-w,-w*.54,r,w*.54,r,w*.54,r-w,-w*.54,r-w);
        d.pop();
    }

    static void hammer(FairPaint d,int tool){
        d.box(0,.48,0,.085,.958,.084,ASH);
        d.box(0,.156,0,.104,.223,.099,OXIDE);
        d.box(0,.042,0,.132,.076,.13,COPPER);
        d.box(0,.824,0,.243,.206,.18,STEEL);
        d.box(0,.932,0,.126,.066,.126,GOLD);
        switch(tool){
            case 0->{
                for(int s:ENDS){
                    d.push(s*.193,.794,0).lean(-s*.27);
                    d.box(0,0,0,.196,.123,.131,SILVER);
                    d.box(s*.158,-.032,0,.186,.082,.094,0xeaffff);
                    d.box(s*.24,-.082,0,.054,.081,.06,SILVER);
                    d.pop();
                }
            }
            case 1->{
                d.box(-.131,.828,0,.184,.151,.151,SILVER);
                d.box(.178,.814,0,.165,.221,.094,SILVER);
                d.box(.303,.807,0,.113,.307,.071,0xf5ffff);
            }
            default->{
                d.box(0,.824,0,.519,.199,.209,0x657583);
                for(int s:ENDS)d.box(s*.248,.824,0,.088,.224,.242,SILVER);
                d.box(0,.821,.123,.121,.126,.063,GOLD);
            }
        }
    }
    private static void tools(FairPaint d){
        d.box(.066,.064,-.283,2.67,.124,.381,DARK);
        for(int s:ENDS)d.box(s*1.17,.735,-.264,.129,1.429,.167,OAK);
        d.box(0,1.019,-.265,2.454,.14,.194,ASH);
        for(int i=0;i<3;i++){
            d.push((i-1)*.742,.121,-.033).tip(-.083).lean(.06*(i-1)).scale(1.21);
            hammer(d,(i+2)%3);
            d.pop();
        }
        d.box(0,.389,.112,2.463,.088,.084,OXIDE);
        for(int i=-1;i<=1;i++){
            d.push(i*.32,.129,.325).yaw(-.31);
            d.box(0,0,0,.21,.162,.332,i<0?COPPER:SILVER);
            d.box(0,.083,0,.167,.042,.281,i<0?GOLD:0xe8fffd);
            d.pop();
        }
    }

    static void pail(FairPaint d,boolean water){
        turn(d,10,ASH,0,.251,.046,.285,.56,.342,.598,.334,.598,.288);
        turn(d,10,OAK,.598,.288,.238,.24,.207,0);
        for(int k=0;k<10;k++){
            d.push(0,0,0).yaw(k*PI/5);
            d.line(0,.029,.287,0,.573,.344,.017,OXIDE);
            d.pop();
        }
        rim(d,.129,.306,.074,.011,STEEL,10);
        rim(d,.49,.349,.068,.011,STEEL,10);
        if(water){
            turn(d,10,0x419dbb,.489,.288,.489,0);
            d.box(-.047,.498,.147,.197,.013,.036,0xa9f8ed);
        }
        for(int s:ENDS){
            d.box(.348*s,.498,0,.077,.083,.083,COPPER);
            d.line(.349*s,.501,0,.184*s,.984,0,.023,BLACK);
        }
        d.box(0,.984,0,.388,.095,.093,OAK);
    }

    private static void tubs(FairPaint d){
        d.push(-.282,.039,.107).scale(1.26);
        pail(d,false);d.pop();
        d.push(.747,0,-.024).scale(1.6);
        turn(d,12,OAK,0,.208,.284,.235,.649,.198,.653,0);
        for(int j=0;j<12;j++){
            d.push(0,0,0).yaw(j*PI/6);
            int slat=j%3==0?RUSSET:j%3==1?ASH:0xbf7741;
            for(int s:ENDS){
                d.push(0,.327,.26).tip(-s*.13);
                d.box(0,s*.149,0,.118,.298,.049,slat);
                d.pop();
            }
            d.pop();
        }
        rim(d,.057,.267,.064,.014,STEEL,12);
        rim(d,.153,.294,.057,.014,STEEL,12);
        rim(d,.493,.294,.057,.014,STEEL,12);
        rim(d,.594,.267,.064,.014,STEEL,12);
        turn(d,12,ASH,.623,.236,.655,.224,.659,0);
        d.pop();
        d.push(-.944,0,-.161).yaw(-.28).lean(.161);hammer(d,2);d.pop();
    }

    static void pot(FairPaint d,int c,boolean lid){
        turn(d,12,c,0,.219,.034,.307,.258,.389,.476,.339,.54,.259,.57,.261);
        rim(d,.106,.361,.057,.017,GOLD,12);
        rim(d,.56,.291,.062,.014,GOLD,12);
        for(int s:ENDS)hoop(d,s*.379,.384,0,.152,.042,OXIDE);
        if(lid){
            turn(d,12,OXIDE,.586,.311,.665,.201,.686,.141,.686,0);
            turn(d,10,GOLD,.685,.048,.746,.085,.787,.058,.794,0);
        }else turn(d,12,DARK,.574,.261,.424,.299,.338,0);
    }
    private static void pots(FairPaint d){
        d.push(-.894,0,-.074);pot(d,RUSSET,false);d.pop();
        d.push(.126,.034,.013).scale(1.13);pot(d,COPPER,true);d.pop();
        d.push(1.077,0,.124).scale(.797);pot(d,0x49b999,true);d.pop();
        d.push(-.79,.337,-.053).lean(.372);
        d.box(0,.408,0,.086,.845,.066,ASH);
        d.box(0,.82,0,.147,.213,.094,WAX);
        d.pop();
    }

    static void key(FairPaint d,boolean bent){
        hoop(d,0,-.169,0,.185,.051,GOLD);
        d.box(0,-.552,0,.076,.514,.071,GOLD);
        d.box(.101,-.77,0,.172,.076,.073,GOLD);
        d.box(.144,-.716,0,.076,.127,.081,CANDLE);
        if(bent)d.box(.216,-.688,0,.159,.067,.068,COPPER);
        d.box(.068,-.631,0,.109,.054,.061,COPPER);
        d.box(0,-.369,0,.161,.051,.104,CANDLE);
    }
    private static void keys(FairPaint d,double t){
        for(int k:ENDS)d.box(k*1.11,.738,-.314,.123,1.478,.155,DARK);
        d.box(0,1.426,-.3,2.531,.117,.168,OAK);
        for(int i=-2;i<=2;i++){
            double x=i*.436;
            d.box(x,1.413,-.17,.067,.067,.259,STEEL);
            d.push(x,1.434,-.085).lean(.067*sin(t*.081+i*.658)).scale(i==0?1.15:.792+.07*i);
            key(d,i==0);
            d.pop();
        }
        for(int i:ENDS){
            d.push(i*.662,0,.227).yaw(-i*.43);
            hoop(d,0,.383,0,.183,.063,SILVER);
            d.box(0,.171,0,.399,.357,.269,COPPER);
            d.box(0,.174,.14,.339,.244,.041,GOLD);
            d.box(0,.21,.169,.089,.091,.029,BLACK);
            d.box(0,.133,.17,.042,.103,.027,BLACK);
            d.pop();
        }
    }

    static void book(FairPaint d,int color){
        d.box(0,.093,0,.542,.135,.386,WAX);
        for(int s:ENDS){
            d.box(0,.092+.082*s,0,.581,.032,.426,color);
            d.box(s*.187,.092,.211,.038,.164,.032,GOLD);
        }
        d.box(0,.092,.197,.583,.167,.034,color);
        d.box(0,.096,.223,.208,.064,.017,OXIDE);
        d.box(0,.094,.236,.172,.036,.012,CANDLE);
        d.box(.143,.097,-.223,.057,.018,.124,RED);
    }
    static void volume(FairPaint d,int color,double opening){
        for(int s:ENDS){
            d.push(0,0,0).lean(s*opening);
            d.box(.222*s,0,0,.449,.053,.577,color);
            d.box(.222*s,.083,0,.404,.129,.517,WAX);
            for(int k=0;k<5;k++)d.box(.225*s,.154,k*.062-.112,.247-k%2*.037,.009,.017,k==0?RED:OAK);
            d.pop();
        }
    }
    private static void library(FairPaint d,int cut){
        for(int s:ENDS){
            int count=s>0?5:3;
            for(int i=0;i<count;i++){
                d.push(.986*s,i*.221,-.041).yaw(s*(i%3-1)*.23).scale(1.247);
                book(d,DYES[(s*2+cut+i+4)%DYES.length]);d.pop();
            }
        }
        d.push(0,.023,-.083).scale(1.38);
        book(d,DEEP);d.pop();
        d.box(0,.316,-.081,.416,.103,.447,OXIDE);
        d.push(0,.406,0).tip(.318).scale(1.21);
        volume(d,RED,.106);d.pop();
    }

    static void sprig(FairPaint d,double h,int bloom){
        d.box(0,h*.451,0,.047,h*.921,.037,0x476018);
        for(int i=0;i<5;i++){
            d.push(0,h*(.119+i*.172),0).yaw(i*2.42).tip(-.42-i*.113);
            d.box(0,0,.115,.119,.039,.22,(i&1)==0?0x458b3f:0x6bad35);
            d.box(0,.015,.204,.067,.041,.114,0xa4d448);
            d.pop();
        }
        d.box(0,h*.916,0,.14,.157,.139,bloom);
        d.box(.018,h-.007,.022,.086,.119,.104,brighten(bloom,104));
    }
    private static void herbs(FairPaint d,double t){
        for(int i=-1;i<=1;i++){
            double h=(i==0?1.14:i==1?.79:.938);
            d.push(i*.961,i==0?.036:.001,i<0?.159:-.047).scale(h);
            pot(d,i==1?TEAL:OXIDE,false);
            d.push(0,.401,0).lean(.045*sin(t*.057+i));
            for(int k=-2;k<=2;k++){
                d.push(k*.067,.014,(k%2)*.075).yaw(k*.124).lean(-k*.26);
                sprig(d,1-k*k*.074,i<0?0xc98dea:i==0?0xffad24:0xf93952);
                d.pop();
            }
            d.pop();d.pop();
        }
    }

    private static void chart(FairPaint d,double t){
        turn(d,12,OXIDE,.024,.389,.094,.392,.151,.287,.219,.142,.373,.072,.453,.122);
        rim(d,.117,.359,.057,.023,GOLD,12);
        d.push(0,.954,0).lean(.256);
        hoop(d,0,0,0,.612,.057,GOLD);
        d.box(0,0,0,.052,1.451,.061,GOLD);
        for(int s:ENDS)d.box(0,s*.717,0,.108,.131,.114,CANDLE);
        d.push(0,0,0).yaw(.019*t);
        turn(d,14,BLUE,-.422,0,-.32,.283,-.152,.401,0,.426,.152,.401,.32,.283,.422,0);
        for(int i=0;i<4;i++){
            d.push(0,0,0).yaw(i*PI/4);
            hoop(d,0,0,0,.469,.026,COPPER);
            d.pop();
        }
        rim(d,0,.48,.037,.023,GOLD,16);
        d.push(0,0,0).tip(.435);
        rim(d,0,.548,.061,.01,CANDLE,16);
        d.pop();
        d.pop();d.pop();
        for(int s:ENDS){
            d.push(s*.935,0,.024).yaw(s*.27);
            book(d,s>0?TEAL:RED);
            d.push(.021,.331,0).lean(PI/2);
            turn(d,8,COPPER,-.332,.093,-.25,.093,-.216,.068,.064,.085,.068,.113,.264,.119,.27,.128,.367,.128);
            turn(d,8,TEAL,.368,.116,.37,0);
            rim(d,.301,.139,.052,.011,GOLD,8);
            rim(d,-.158,.09,.044,.011,GOLD,8);
            d.pop();d.pop();
        }
    }

    static void paper(FairPaint d){
        turn(d,8,WAX,0,.101,.018,.115,.642,.111,.688,.099,.69,0);
        rim(d,.309,.121,.117,.009,RED,8);
        d.box(0,.32,.122,.083,.092,.034,GOLD);
    }
    private static void charts(FairPaint d){
        d.push(.168,.047,.032).yaw(.064);
        d.box(0,.031,0,1.121,.056,.812,WAX);
        for(int s:ENDS){
            d.push(.508*s,.101,0).tip(PI/2);
            turn(d,8,WAX,-.407,0,-.407,.078,.407,.078,.407,0);
            d.pop();
        }
        for(int i=-2;i<=2;i++)d.box(i*.143,.062,.125*sin(i*1.2),.163,.015,.27,TEAL);
        d.pop();
        for(int i=0;i<2;i++){
            d.push(-1.113+i*.255,.115,-.163).yaw(.27).tip(PI/2);
            paper(d);d.pop();
        }
        d.push(1.068,.001,-.142);pot(d,TEAL,false);
        for(int i=-1;i<=1;i++){
            d.push(i*.121,.417,0).lean(-i*.401).scale(1.287);
            paper(d);d.pop();
        }
        d.pop();
        d.push(-.887,.012,-.312).lean(.166);
        d.box(0,.121,0,.217,.221,.21,DEEP);
        d.box(0,.229,0,.163,.104,.164,GOLD);
        d.box(0,.513,0,.024,.685,.032,BLACK);
        for(int j=0;j<7;j++)d.box(0,.485+j*.072,.023,.244-.028*j,.065,.053,0xf9f6ee);
        d.pop();
    }

    static void rug(FairPaint d,int c,boolean rich){
        d.box(0,-1.099,0,1.484,2.219,.052,c);
        for(int s:ENDS){
            d.box(s*.672,-1.097,.028,.069,2.196,.026,GOLD);
            d.box(s*.596,-1.107,.032,.033,2.145,.023,RED);
            d.box(0,-1.08+s*.981,.038,1.241,.056,.021,WAX);
        }
        for(int i=-1;i<=1;i++){
            d.push(0,-1.079+i*.618,.046).lean(PI/4);
            d.box(0,0,0,.411,.411,.026,GOLD);
            d.box(0,0,.02,.322,.322,.028,i==0?DARK:RED);
            d.box(0,0,.043,.159,.159,.037,WAX);
            d.pop();
        }
        if(!rich)return;
        for(int i=-5;i<=5;i++){
            d.box(i*.126,-2.26,.024,.059,.155-i%2*.026,.046,WAX);
            for(int s:ENDS)d.box(s*.494,-1.076+i*.171,.056,.079,.087,.032,GOLD);
        }
    }

    static void bolt(FairPaint d,int c){
        turn(d,10,c,0,0,0,.175,.92,.175,.923,0);
        turn(d,8,WAX,.923,.126,.937,.121,.938,.034,.938,0);
        turn(d,6,DARK,.939,.063,.966,.068,.966,0);
        for(int s:ENDS){
            rim(d,.46+s*.271,.186,.096,.009,tone(c,158),10);
            rim(d,.46+s*.311,.186,.031,.009,GOLD,10);
        }
        d.box(.11,.463,.117,.09,.492,.061,brighten(c,42));
    }
    private static void carpets(FairPaint d,int cut){
        for(int i=-1;i<=1;i++){
            int c=DYES[cut+i+1];
            d.push(i*.84,.044,-.239).yaw(-.136*i);
            for(int j=0;j<3;j++){
                d.box(0,.091+j*.164,0,.721,.156,.495,j==1?RED:c);
                d.box(0,.074+j*.164,.249,.701,.031,.025,WAX);
                d.box(-.218,.091+j*.164,.254,.061,.158,.046,GOLD);
            }
            d.pop();
            d.push(i*.829+.311,.242,.269).lean(PI/2).scale(.754);
            bolt(d,c);
            d.pop();
        }
        d.push(-.451,.693,-.243).lean(-PI/2);
        bolt(d,TEAL);d.pop();
    }

    static void basket(FairPaint d){
        turn(d,10,ASH,0,.249,.025,.308,.316,.391,.329,.367,.269,.258,.243,0);
        for(int i=0;i<10;i++){
            d.push(0,0,0).yaw(i*PI/5);
            d.line(0,.008,.306,0,.303,.391,.022,OXIDE);
            d.pop();
        }
        for(int i=0;i<4;i++)rim(d,.068+i*.077,.328+i*.022,.043,.009,i%2==0?COPPER:OAK,10);
        rim(d,.331,.411,.069,.022,GOLD,10);
    }
    static void apples(FairPaint d,int color){
        for(int i=0;i<7;i++){
            d.push(0,.379,0).yaw(i*PI*2/7);
            d.box(0,0,.215,.172,.194,.182,(i&1)==1?color:tone(color,198));
            d.box(0,.116,.19,.093,.068,.061,0x517623);
            d.pop();
        }
        d.box(0,.466,0,.228,.206,.216,brighten(color,29));
    }
    private static void jars(FairPaint d,int cut){
        for(int i=-1;i<=1;i++){
            int c=SPICE[(i+1+cut)%4];
            d.push(i*.939,.026,-.06);
            basket(d);
            turn(d,11,c,.314,.383,.448,.26,.596,.096,.633,0);
            for(int k=0;k<9;k++)d.box(.228*sin(k*14),.466,.263*cos(k*14),.076,.07,.074,brighten(c,57));
            d.push(0,.391,0).lean(.394*i+.018);
            d.box(0,.412,0,.081,.342,.061,ASH);
            d.box(0,.579,0,.142,.087,.084,WAX);
            d.pop();
            d.pop();
        }
    }

    static void pie(FairPaint d){
        turn(d,12,BLUE,0,.233,.064,.299,.083,.298,.083,0);
        turn(d,12,0xa84423,.082,.239,.158,.269,.182,.247,.182,0);
        rim(d,.196,.266,.074,.019,0xe69939,12);
        for(int s:ENDS)for(int i=-1;i<=1;i++){
            d.push(0,.198+s*.01,0).yaw(s*.809);
            d.box(i*.125,0,0,.044,.039,i==0?.434:.376,WAX);
            d.pop();
        }
    }
    private static void pies(FairPaint d,double t){
        for(int j=-1;j<=1;j++){
            d.push(.886*j,j==0?.036:.001,j==0?.068:-.132).scale(j==0?1.41:1.19);
            pie(d);
            for(int i=0;i<3;i++){
                double heat=t*.023+j*.413+i/3.;
                double u=heat-floor(heat);
                d.box(.105*sin(i*2.1+u*4),.267+.431*u,-.082*i,(1-u)*.053,.028+(1-u)*.069,.026,WAX);
            }
            d.pop();
        }
    }
    private static void silks(FairPaint d,int cut){
        for(int i=-2;i<=2;i++){
            d.push(.405*i,i==0?.043:.016,-.255).lean(-i*.125).scale(1.016+.066*(i%2));
            bolt(d,DYES[cut+2-i>5?1:cut+2-i]);d.pop();
        }
        for(int i:ENDS){
            d.push(i*.043,.228,.208).lean(-i*PI/2);
            bolt(d,i==1?RED:TEAL);d.pop();
        }
    }

    static void buoy(FairPaint d,int c){
        turn(d,9,c,0,.021,.086,.043,.196,.142,.261,.156,.289,.159);
        turn(d,9,WAX,.286,.159,.369,.139,.446,.062,.499,.042,.509,0);
        rim(d,.263,.169,.033,.007,OXIDE,9);
        d.box(0,.024,0,.052,.127,.068,BLACK);
    }
    static void net(FairPaint d,int n,int rows,double step,double wind){
        for(int k=0;k<=rows;k++)for(int i=0;i<=n;i++){
            double x=i*step-((k&1)==1?step*.5:0);
            if(x<0)continue;
            double y=depth(k,x,n*step,step);
            if(k==0 || k==rows){
                if(i<n)d.line(x,y,k*wind,x+step,depth(k,x+step,n*step,step),k*wind,.036,ASH);
            }
            if(k==rows)continue;
            for(int s:ENDS){
                double a=x+s*.5*step;
                if(a<0 || a>n*step)continue;
                d.line(x,y,k*wind,a,depth(k+1,a,n*step,step),(k+1)*wind,.015,s>0?WAX:ASH);
            }
        }
    }
    private static double depth(int k,double x,double n,double step){
        return -k*.74*step-.13*n*sin(x*PI/n);
    }
    private static void floats(FairPaint d,double t){
        for(int i:ENDS)d.box(i*1.207,.838,-.335,.092,1.677,.116,OAK);
        d.push(-1.2,1.543,-.336);
        net(d,8,5,.30,.022+.011*sin(t*.044));d.pop();
        for(int j=-2;j<=2;j++){
            d.push(j*.412,.109+.055*sin(j*2),.172).lean(j*.195).scale(1.28);
            buoy(d,(j&1)==0?RED:BLUE);d.pop();
        }
        d.box(0,.116,.324,2.37,.173,.147,OAK);
        d.box(0,.207,.336,2.379,.039,.157,ASH);
    }
    private static void hooks(FairPaint d,double t){
        d.push(-.813,0,-.12);pail(d,true);d.pop();
        d.push(-.94,.054,-.19).lean(-.76);
        d.box(0,.884,0,.072,1.768,.062,ASH);
        d.box(0,.366,0,.121,.6,.108,OAK);
        d.box(0,2.028,0,.038,.629,.05,SILVER);
        d.box(-.114,.702,0,.212,.146,.117,STEEL);
        d.box(-.153,.704,.067,.135,.124,.042,GOLD);
        d.line(-.153,.742,0,0,2.311,0,.013,WAX);
        d.push(0,2.311,0).lean(.76+.084*sin(t*.082));
        d.line(0,0,0,0,-1.23,0,.013,WAX);
        d.push(0,-1.124,0).scale(.693);buoy(d,RED);d.pop();
        hoop(d,.031,-1.204,0,.078,.014,SILVER);
        d.pop();d.pop();
        for(int i=0;i<3;i++){
            d.push(1.09,.11+i*.151,.107).tip(PI/2);
            hoop(d,0,0,0,.34,.115,ASH);
            d.pop();
        }
    }
    /** Head towards +Y, a dark line and a pale belly on both sides. */
    static void salmon(FairPaint d,int c){
        d.box(0,.544,0,.328,.704,.203,c);
        d.box(-.158,.518,0,.084,.524,.172,WAX);
        d.box(.163,.551,0,.066,.613,.139,tone(c,145));
        d.box(0,.923,0,.217,.131,.154,c);
        d.box(-.038,.998,0,.204,.042,.09,DARK);
        d.box(0,.181,0,.229,.176,.139,c);
        for(int s:ENDS){
            d.push(.071*s,.144,0).lean(.486*s);
            d.box(0,-.096,0,.139,.216,.09,c);
            d.pop();
            d.box(-.057,.811,s*.108,.085,.089,.033,WAX);
            d.box(-.059,.819,s*.134,.049,.057,.027,BLACK);
            d.box(.041,.541,s*.137,.084,.157,.076,tone(c,174));
            for(int i=0;i<3;i++)d.box(-.071,.303+.117*i,s*.107,.087,.04,.019,brighten(c,123));
        }
    }
    private static void catchOfTheDay(FairPaint d){
        d.box(0,.091,0,2.753,.193,.862,OAK);
        d.box(0,.19,0,2.647,.113,.783,0xaae1e5);
        for(int i=-1;i<=1;i++){
            d.push(i*.83-.124,.399,-.369).yaw(.416).tip(PI/2).scale(.789);
            salmon(d,i==0?0xf25634:0xc33746);
            d.pop();
        }
    }
    private static void ship(FairPaint d,int cut){
        for(int s:ENDS){
            d.box(.454*s,.099,0,.158,.194,.636,DARK);
            d.box(.447*s,.194,0,.094,.073,.688,COPPER);
        }
        d.box(0,.31,0,1.481,.264,.468,OXIDE);
        for(int s:ENDS){
            d.push(s*.82,.386,0).lean(.49*s);
            d.box(0,0,0,.436,.237,.374,OAK);d.pop();
        }
        d.box(0,.437,0,1.948,.147,.509,OAK);
        d.box(0,.524,0,2.112,.066,.571,WAX);
        for(int k=-3;k<=3;k++)d.box(.235*k,.407,.267,.074,.062,.043,GOLD);
        d.box(-.101,1.143,0,.058,1.239,.063,DARK);
        d.box(.467,.911,0,.047,.817,.055,DARK);
        d.box(-.323,1.703,0,.407,.137,.059,RED);
        for(int n=0;n<2;n++){
            double x=n==0?-.191:.562;
            double h=n==0?.982:.627,w=n==0?.684:.459;
            for(int i=0;i<7;i++){
                double a=w*(1-i*.102),f=.148*sin(i*.462);
                d.box(x+(n==0?-1:1)*a*.5,.642+i*h/7,f,a,h/6,.053,i==2?DYES[(cut+3)%6]:WAX);
            }
        }
        d.line(-.101,1.604,0,.966,.532,0,.018,GOLD);
        d.line(-.101,1.603,0,-1.052,.521,0,.016,OAK);
    }
}
