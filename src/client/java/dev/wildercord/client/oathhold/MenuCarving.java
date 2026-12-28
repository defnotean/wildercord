package dev.wildercord.client.oathhold;

import dev.wildercord.cooking.SchoolDish;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Cloisonne.SIDE;
import static java.lang.Math.*;

/** The dishes are solid miniatures. Use the very same mould for
 * the hanging shop sign, the warm counter and both diners' hands.
 * Floor y=0, face towards +z, serving about two blocks across. */
final class MenuCarving {
    private MenuCarving(){}
    static final int CREAM=0xfff2cc,LIME=0xb2df1b,PEA=0x65a41b,MINT=0x0fc694,
        PLUM=0x52135f,RASPBERRY=0xe51040,INDIGO=0x29215d,INK=0x251932;
    private static final int[] GLAZE={
        0xed3016,0xe39543,0xffc516,0xf11249,0x4337cc,0xee7a16,0xb056ce,0x98c12a,
        0xffac1b,0x249349,0xdcb035,0x56c9f6,0xff7020,0x6694f7,0x734281,0xd25364};
    private static final int[] CUP={
        0x841728,0x3a4374,0x142675,0x8a0e3c,0x181447,0x088b8a,0x6e257e,0x622175,
        0xcf4628,0x194f37,0x046465,0x0c6893,0x029d9e,0x354887,0x2e223b,0x66343d};
    static int glaze(SchoolDish meal){return GLAZE[meal.ordinal()];}
    static int cup(SchoolDish meal){return CUP[meal.ordinal()];}
    static void plate(FairPaint d,int c,int n){
        turn(d,n,c,0,0,0,.61,.18,.99,.195,0);
        band(d,.143,.935,.192,1,GOLD,n);
    }
    static void cherry(FairPaint d,double x,double y,double z,int n){
        oval(d,RASPBERRY,x,y,z,.183,.172,.176,n);
        d.box(x-.068,y+.076,z+.143,.077,.081,.047,CREAM);
        plume(d,PEA,LIME,x,y+.14,z,x+.396,y+.27,z-.09,.152,0,n>7);
    }
    private static void skewers(FairPaint d,int n,boolean fine){
        for(int sign:SIDE){
            d.push(.298*sign,.79,0).lean(-.43-.11*sign);
            d.box(0,0,0,.082,1.857,.08,0xffb450);
            for(int i=-1;i<=1;i++){
                d.push(0,.503*i,0).yaw(1.93*i+.15*sign);
                d.box(0,0,0,.398,.383,.383,i==0?0xd02a0a:0x9e1517);
                turn(d,n,0xf85314,-.139,.204,-.049,.262,.144,.216);
                band(d,-.038,.273,.061,.258,GOLD,n);
                if(fine)d.box(-.06,.074,.257,.135,.052,.019,CANDLE);
                if(i!=1)d.box(0,.247,0,.466,.113,.403,LIME);
                d.pop();
            }
            d.pop();
        }
    }
    private static void waffle(FairPaint d,int n){
        plate(d,0x56639c,n);
        d.push(0,.671,0).tip(.868);
        turn(d,n,0xce611e,-.184,0,-.184,.724,.062,.73,.096,0);
        rim(d,.109,.747,.154,.05,0xffad26,n);
        for(int s:SIDE)for(int i=-1;i<=1;i++){
            double w=i==0?1.43:1.278;
            d.box(s<0?0:i*.337,.135,s<0?i*.337:0,s<0?w:.08,.125,s<0?.081:w,0xffad2c);
        }
        d.yaw(.327);
        d.box(0,.259,0,.412,.145,.421,0xffec50);
        d.box(-.043,.34,.067,.253,.022,.201,CREAM);
        d.pop();
    }
    private static void twist(FairPaint d,int n,boolean fine){
        d.push(0,.678,0).lean(-.862);
        d.box(0,-.078,0,.072,2.227,.073,GOLD);
        turn(d,n,0xae4221,-.883,0,-.853,.21,.898,.219,.912,0);
        for(int i=0;i<7;i++){
            d.push(0,i*.253-.741,0).lean(-.24);
            turn(d,n,0xffa610,-.129,.245,-.05,.322,.068,.31,.123,.217);
            if(fine || i%2==0)band(d,-.027,.337,.037,.332,CANDLE,n);
            d.pop();
        }
        d.pop();
    }
    private static void apple(FairPaint d,int n,boolean fine){
        d.push(-.093,0,0).lean(-.089);
        turn(d,n,0xa1072b,.014,0,.05,.354,.277,.582,.564,.713);
        turn(d,n,0xf7172b,.564,.713,.853,.689,1.061,.491,1.109,.339,1.022,0);
        stem(d,SNOWCAP,.39,5,-.513,.575,.527,.022,-.413,.787,.584,.072,-.254,.978,.553,.035);
        if(fine){
            glint(d,-.383,.844,.588,.144,CREAM);
            bend(d,RASPBERRY,.044,-.472,.271,.423,-.174,.088,.417,.21,.113,.392,.413,.246,.463);
        }
        d.box(0,1.24,0,.104,.645,.1,0xe79038);
        for(int s:SIDE){
            stem(d,CLARET,.76,5,0,1.221,0,.056,s*.432,1.493,0,.139,s*.613,1.347,0,.089,s*.48,1.231,.133,.104,0,1.227,.132,.05);
            plume(d,RASPBERRY,CLARET,.021,1.236,.1,.869,1.036+s*.096,-.179,.2,-1,true);
        }
        oval(d,RASPBERRY,0,1.235,.138,.133,.13,.112,6);
        d.pop();
    }

    static void serve(FairPaint d,SchoolDish meal,int detail){
        boolean fine=detail>0;
        int n=detail>1?14:fine?10:6;
        switch(meal){
            case EMBER -> skewers(d,fine?7:5,fine);
            case IRON -> waffle(d,n);
            case THUNDER -> twist(d,fine?8:5,fine);
            case CRIMSON -> apple(d,n,fine);
            case STARLIT -> {
                turn(d,n,INDIGO,0,0,.021,.713,.346,.881,.626,.849);
                turn(d,n,0x41266f,.626,.849,.879,.638,.955,.319,.966,0);
                for(int i=0;i<n;i++){
                    d.push(0,0,0).yaw(2*PI*i/n);
                    d.box(0,.331,.849,.063,.382,.051,0x767cc3);
                    if(fine && i%2==1)glint(d,0,.599,.885,.097,CREAM);
                    d.pop();
                }
                d.push(0,.749,.696).tip(-.586);
                for(int i=0;i<5;i++){
                    plume(d,GOLD,CANDLE,0,-.092,0,0,.54,.015,.465,0,fine);
                    d.lean(2*PI/5);
                }
                oval(d,CANDLE,0,0,.077,.173,.169,.071,6);
                d.pop();
            }
            case HOURGLASS -> {
                plate(d,0x0db5a9,n);
                turn(d,n,0xf48a24,.186,.658,.328,.692,.556,.564,.71,.147,.819,.132,.91,.497,1.193,.711);
                band(d,.267,.71,.526,.62,GOLD,n);
                turn(d,n,CANDLE,.992,.598,1.177,.732,1.19,0);
                turn(d,n,COPPER,1.201,.608,1.206,0);
                // One drop of honey hangs all the way to the lower bulb.
                stem(d,GOLD,1,5,-.451,1.22,.14,.068,-.658,1.116,.198,.058,-.674,.61,.19,.048,-.673,.578,.19,0);
                cherry(d,.133,1.368,0,6);
            }
            case ECHO -> {
                d.push(0,.598,0).tip(.5*PI);
                turn(d,n,0xaa4eae,-.429,0,-.429,.631,.427,.633,.451,0);
                turn(d,n,0xffebb9,.446,.545,.469,0);
                int m=fine?22:13;
                for(int i=0;i<m;i++){
                    double t=3.25*PI*i/m,r=.052+.44*i/m;
                    d.push(r*sin(t),.47,r*cos(t)).yaw(t);
                    d.box(0,0,0,r*10.8/m+.053,.052,.139,0x9a4bb5);
                    d.pop();
                }
                d.pop();
                for(int i=0;i<4;i++){
                    d.push(i*.213-.311,1.131,0).lean(-.301);
                    oval(d,CREAM,0,.068,0,.152,.118,.316,6);
                    d.pop();
                }
                bend(d,PEA,.049,-.326,1.295,0,.164,1.426,0,.44,1.571,0);
                for(int i=0;i<5;i++)plume(d,0x995cac,0xf4a6fe,.118*i-.17,1.356+.039*i,0,
                    -.123+.123*i,1.51+.057*i,.016,.156,-.11,false);
            }
            case VENOM -> {
                plate(d,PLUM,n);
                turn(d,n,0x7a308a,.176,.347,.348,.364,.488,.593,.973,.738,.913,.679,.882,0);
                band(d,.891,.734,.963,.759,GOLD,n);
                band(d,.936,.678,.944,0,LIME,n);
                stem(d,0xf9aa2a,1,6,.551,.511,0,.058,.839,.584,0,.096,.976,.823,0,.09,.927,.949,0,.088,.69,.916,0,.054);
                for(int s:SIDE){
                    plume(d,PEA,LIME,.058,.852,0,s*.43,1.179,0,.248,.199*s,fine);
                    plume(d,LIME,PEA,.151,.909,.091,.178*s,1.41,.077,.177,.33,fine);
                }
                if(fine)for(int i=0;i<6;i++){
                    d.push(0,.878,0).yaw(PI*i/3);
                    plume(d,GOLD,CREAM,0,0,.726,0,-.17,.651,.103,0,false);
                    d.pop();
                }
            }
            case DAWN -> {
                d.push(0,.461,0).tip(.719);
                turn(d,n,0xe9711d,-.321,0,-.32,.531,.088,.849,.115,0);
                for(int i=0;i<8;i++){
                    d.yaw(PI/4);
                    oval(d,0xffbd2b,0,.135,.633,.298,.205,.296,6);
                }
                oval(d,0xfff2b9,0,.207,0,.711,.173,.699,n);
                oval(d,0xffa31c,0,.439,0,.366,.227,.366,n);
                if(fine)for(int i=0;i<9;i++){
                    d.yaw(.6913);
                    d.box(0,.353,.531,.058,.046,.094,i%2==0?PEA:0xd77612);
                }
                d.pop();
            }
            case VERDANT -> {
                turn(d,4,0x436307,.02,0,.023,1.056,.188,.991,1.344,.087);
                d.push(.022,.828,.244).lean(.74).tip(1.11);
                turn(d,7,0xffb560,-.286,.482,.339,.456,.365,0);
                turn(d,7,0x612326,.342,.386,.385,0);
                d.box(.04,.393,0,.141,.047,.412,GOLD);
                d.pop();
                for(int s:SIDE){
                    plume(d,PEA,LIME,s*.913,.047,.062,-s*.226,.626,.629,.691,-s*.21,fine);
                    plume(d,0x52730c,LIME,s*.98,.143,0,0,1.483,-.2,.537,-s*.37,fine);
                    plume(d,CLARET,0xe30c21,0,.458,.793,.277*s,.037,.892,.121,.014,false);
                    rod(d,0xe2162d,.08,s*.688,.448,.016,0,.447,.797);
                }
                d.box(0,.457,.819,.173,.131,.162,RASPBERRY);
            }
            case DUNE -> {
                plate(d,0x017575,n);
                for(int s:SIDE){
                    d.push(.383*s,s<0?.147:.351,s<0?.121:-.184).yaw(.393*s).lean(.102);
                    for(int i=0;i<7;i++)d.box(0,.051+i*.083,0,.774,.089,.872,
                        i==3?PEA:i==2||i==4?0x894420:i%2==0?0xf29321:CANDLE);
                    oval(d,0x53790b,0,.635,0,.332,.139,.33,6);
                    if(fine)for(int i=0;i<7;i++){
                        d.yaw(2.4);
                        d.box(0,.746,.041+i*.03,.089,.104,.108,i%2==0?PEA:LIME);
                    }
                    d.pop();
                }
            }
            case GALE -> {
                turn(d,n,0x027393,.02,0,.034,.62,.472,.753,.512,0);
                for(int i=0;i<n;i++){
                    d.push(0,0,0).yaw(PI*2*i/n).tip(.242);
                    d.box(0,.415,.625,.071,.448,.09,0x29d2f2);
                    d.pop();
                }
                oval(d,0x91baff,0,.643,0,.863,.287,.718,n);
                stem(d,0xe9f4ff,1.65,n,-.82,.584,.051,.035,-.57,.708,.209,.216,.237,.865,.152,.379,.452,1.06,.06,.265,.201,1.366,0,.205,-.219,1.379,0,.163,-.534,1.159,0,0);
                if(fine)for(int sign:SIDE)glint(d,sign*.431,.756,.706,.137,0x95eaff);
            }
            case TIDE -> {
                // The two halves of the cake meet along the spine.
                d.push(-.175,.694,0).lean(.11);
                oval(d,0xf9781b,0,0,0,.795,.569,.29,n);
                for(int s:SIDE){
                    double z=.29*s;
                    oval(d,0xffa534,-.418,.059,z*.492,.34,.391,.14,7);
                    d.box(-.61,.103,z,.134,.151,.067,0x442025);
                    d.box(-.64,.13,z*1.12,.069,.063,.038,CREAM);
                    rod(d,0xa34114,.062,-.788,-.121,z*.52,-.562,-.155,z);
                    bend(d,0xa7440f,.065,-.223,.39,z*.684,-.142,.019,z,-.243,-.391,z*.677);
                    if(fine)for(int i=0;i<3;i++)for(int j=-1;j<=1;j++){
                        double x=.034+i*.169+.064*abs(j),y=j*.19,w=z*(.969-.088*abs(j)-i*.053);
                        bend(d,GOLD,.055,x,y-.085,w,x+.085,y,w,x,y+.074,w);
                    }
                    plume(d,MINT,GOLD,-.091,.337*s,.018,.446,.732*s,0,.28,.333*s,fine);
                    plume(d,0x06ccbd,GOLD,.469,-.019,0,1.241,.56*s,0,.451,.227,fine);
                }
                d.pop();
            }
            case RIME -> {
                turn(d,n,0x819ee2,0,0,.045,.49,.117,.256,.179,.12,.423,.144,.637,.699,.834,.923,.877,0);
                band(d,.74,.849,.802,.919,CREAM,n);
                turn(d,n,0x4adfff,.817,.788,.988,.749,1.151,.62,1.245,.307);
                turn(d,n,0xf2faff,1.027,.745,1.265,.489,1.39,.137,1.392,0);
                if(fine)for(int i=0;i<8;i++){
                    d.push(0,0,0).yaw(PI*i/4);
                    plume(d,SNOWCAP,INDIGO,0,.845,.913,0,.533,.534,.125,0,false);
                    d.pop();
                }
                cherry(d,-.023,1.455,-.045,7);
            }
            case HOLLOW -> {
                for(int s:SIDE)plume(d,0x345507,LIME,-.906,.141,.813*s,.939,.086,-.604*s,1.117,.112,fine);
                oval(d,0x44303f,0,.626,0,.899,.596,.756,n);
                oval(d,INK,.152,.482,.42,.588,.401,.471,8);
                oval(d,0x952eb1,.17,.477,.644,.452,.26,.296,n);
                d.box(.013,.589,.918,.185,.1,.041,0xe49ad6);
                if(fine)for(int i=-3;i<=3;i++){
                    d.push(i*.179,1.086-.017*i*i,.431).lean(-.16*i);
                    d.box(0,0,0,.059,.121,.089,i%2==0?0xfdae63:CREAM);
                    d.pop();
                }
            }
            case STONE -> {
                turn(d,8,0x443043,0,0,.028,.871,.153,.976,.156,0);
                d.push(0,.121,0).scale(1,1,.756).yaw(PI*.25);
                turn(d,4,CREAM,.027,1.028,.317,1.096,1.183,.306,1.249,.171,1.251,0);
                d.pop();
                d.box(0,.393,.548,.645,.526,.173,0x244209);
                d.box(-.167,.544,.642,.184,.086,.025,0x70910d);
                if(fine)for(int i=0;i<17;i++){
                    double h=.318+(i%5)*.155,w=.813-.575*(h-.334);
                    d.box(.889*w*sin(i*2.64),h+.118,w*.758,.069,.069,.045,i%3==1?INK:0xdb923a);
                }
                cherry(d,0,1.438,0,7);
            }
        }
    }
}
