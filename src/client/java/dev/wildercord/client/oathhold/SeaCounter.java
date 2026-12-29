package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.GuildLane;
import static dev.wildercord.client.oathhold.CrownWorkshop.*;
import static dev.wildercord.client.oathhold.ShopBench.*;

/** The shipwrights let children test their model in a water butt.
 * The navigator next door shows the same course on a paper chart. */
final class SeaCounter {
    private SeaCounter(){}
    static void stall(FairPaint d,int trade,int tint,double t,int k){
        switch(trade){
            case 0 -> ship(d,tint,t,k);
            case 1 -> nets(d,k);
            case 2 -> chart(d,t,k);
            default -> helm(d,t,k);
        }
    }
    private static void ship(FairPaint d,int tint,double t,int k){
        for(int s:PAIR)d.box(-.411+.604*s,.071,0,.136,.144,.489,WOOD);
        d.push(-.363,.121,0).lean(.038*sin(t*.034)).scale(.959);
        d.box(0,.067,0,1.602,.156,.583,WOOD);
        d.box(0,.224,0,1.866,.191,.746,PINE);
        d.box(.03,.349,0,2.017,.082,.783,GOLD);
        d.box(.736,.437,0,.592,.194,.761,tint);
        d.box(.782,.558,0,.653,.071,.796,GOLD);
        for(int j=0;j<7;j++){
            d.box(-.744+.243*j,.217,.379,.127,.116,.044,GOLD);
            d.box(-.744+.243*j,.217,.408,.081,.078,.031,INK);
        }
        for(int s:PAIR){
            d.box(.899*s,.234,.217,.049,.391,.349,HEM);
            rod(d,TRIM,.036,s*1.074,.589,0,s*.457,1.352,.019);
        }
        for(int i=0;i<2;i++){
            double h=1.579-i*.181,x=-.486+.869*i;
            d.box(x,(h+.316)*.5,0,.061,h-.307,.061,TRIM);
            for(int j=0;j<2;j++){
                double y=h-.188-.384*j;
                double w=.584+.166*j;
                d.box(x,y,0,w+.173,.043,.046,TRIM);
                for(int q=0;q<4;q++){
                    double f=q/3.;
                    double z=.058+.111*sin(f*PI)+.012*sin(t*.077+f);
                    d.box(x,y-.061-q*.107,z,w*(1+.136*f),.124,.087,q==3?0xe1a15c:q==2?0xffdb91:SILK);
                    if(k>0)for(int s:PAIR)
                        d.box(x+s*w*(.236+.06*f),y-.061-q*.107,z+.053,.019,.116,.014,HEM);
                }
            }
            d.box(x+.11,h-.041,.016,.231,.084,.043,CLARET);
            plume(d,HIBISCUS,RED,x+.09,h-.023,.041,x+.369,h+.064*cos(t*.129+i),.053,.108,0,false);
            if(k>0)for(int s:PAIR)rod(d,HEM,.019,x,.387,.323*s,x,h,.011);
        }
        d.pop();
        d.push(1.124,0,.13);
        d.box(0,.129,0,.537,.251,.431,WOOD);
        d.push(0,.531,0).yaw(.166);
        halo(d,.271,.054,11);
        bend(d,GOLD,.032,-.232,-.136,.041,.116,.281,.024,.226,-.142,.028,-.232,-.136,.041);
        jewel(d,0,0,.057,.063,.06,BLUE,ROYAL);
        d.pop();d.pop();
    }
    private static final int RED=0xd43b1e;
    private static void nets(FairPaint d,int k){
        for(int j=0;j<2;j++){
            d.push(-.531+.816*j,.736-.094*j,-.136).scale(1-.231*j);
            oval(d,j==0?0x0d9aff:AZURE,0,0,0,.584,.583,.529,k>0?12:8);
            if(k>0){
                for(int s:PAIR){
                    d.push(0,0,0).lean(.671*s);
                    for(int i=-1;i<=1;i++){
                        d.push(0,.326*i,0).scale(1,1,.941);
                        rim(d,0,i==0?.603:.511,.038,.013,HEM,10);
                        d.pop();
                    }
                    d.pop();
                }
                glint(d,-.206,.273,.432,.138,LEMON);
            }
            d.box(0,.586,0,.186,.181,.169,HEM);
            d.push(0,.769,.08);
            halo(d,.138,.034,8);
            d.pop();d.pop();
        }
        for(int s:PAIR){
            d.push(.83*s,0,.226).yaw(-.193*s).scale(.989,.93,.766);
            turn(d,10,TRIM,0,.476,.416,.531,.457,.481,.307,.438);
            rim(d,.434,.567,.076,.028,HEM,10);
            rim(d,.116,.526,.056,.016,OXIDE,10);
            for(int j=0;j<3;j++){
                int c=s>0?CORAL:IRON;
                d.push(-.164*j+.059,.432+j*.087,.297-.233*j).lean(.211+j*.099).scale(.874);
                stem(d,c,1.097,6,-.318,0,0,.006,-.169,.018,0,.146,.123,.042,0,.117,.281,.097,0,.089,.333,.056,0,.006);
                d.box(.191,.113,.101,.061,.071,.035,INK);
                rod(d,PAPER,.039,-.224,-.041,.102,.134,-.018,.127);
                plume(d,brighten(c,62),c,-.216,.02,0,-.437,.217,0,.181,.11,false);
                plume(d,c,0,-.259,.006,0,-.458,-.106,0,.197,.074,false);
                d.pop();
            }
            d.pop();
        }
    }
    private static void chart(FairPaint d,double t,int k){
        d.push(-.211,.741,-.051).tip(-.379).lean(.087);
        d.box(0,0,0,1.997,1.391,.061,PAPER);
        for(int s:PAIR){
            d.push(.993*s,0,.018);
            turn(d,8,SILK,-.762,.068,-.762,.138,.771,.142,.771,.083,.64,.083);
            d.pop();
            d.box(0,.618*s,.034,1.803,.025,.024,HEM);
        }
        for(int i=0;i<4;i++){
            d.push(-.669+i*.398,.266*cos(7.893*i+.59),.069).lean(-.607+.39*i).scale(i==2?1.208:1-.101*i);
            d.box(0,0,0,.356,.336,.037,0x58b8ad);
            d.box(.057,.038,.046,.384,.266,.034,0xc8b55e);
            d.box(.07,.017,.069,.268,.293,.022,0x7c9855);
            d.box(-.064,.132,.082,.163,.157,.027,0x809f61);
            plume(d,PINE,JADE,-.034,-.042,.107,.094,.176,.106,.133,0,false);
            d.pop();
        }
        if(k>0)for(int j=-11;j<=11;j+=2)
            d.box(j*.069,.196*sin(j*.454),.171,.041,.043,.031,TRIM);
        glint(d,.641,-.356,.186,.264,WOOD);
        d.pop();
        d.push(1.217,.018,.109);
        d.box(0,.228,0,.517,.451,.532,TRIM);
        d.push(-.069,.513,.124).yaw(1.087).tip(.846);
        CollegeTable.scope(d,k);
        d.pop();d.pop();
        d.push(-1.111,.176,.347).tip(.774);
        turn(d,10,OXIDE,0,.246,.227,.303,.238,0);
        turn(d,10,SILK,.251,.267,.251,0);
        rim(d,.234,.312,.056,.018,GOLD,10);
        d.push(0,.262,0).yaw(.571+.496*sin(t*.063));
        d.box(.098,0,0,.206,.027,.071,RED);
        d.box(-.097,0,0,.207,.028,.068,INK);
        d.pop();d.pop();
    }
    private static final int JADE=0x259a76;
    private static void helm(FairPaint d,double t,int k){
        d.push(-.759,0,-.071);
        d.box(0,.397,0,.132,.791,.121,TRIM);
        d.box(0,.081,0,.959,.137,.567,WOOD);
        d.push(0,.791,.169).lean(.274*sin(.069*t)).scale(1.411);
        BrineHorse.wheel(d,.487*t,k);
        d.pop();d.pop();
        d.push(.863,.717,-.108).lean(.191);
        d.box(0,0,0,.121,1.179,.123,IRON);
        d.box(0,.311,.01,.679,.093,.076,SILVER);
        silk(d,IRON,.941,k,-.579,-.028,0,.026,-.461,-.381,0,.099,
            0,-.658,0,.126,.487,-.373,0,.093,.571,-.046,0,0);
        for(int s:PAIR)plume(d,SILVER,GOLD,.413*s,-.327,0,.57*s,.047,0,.277,.111,false);
        d.push(0,.654,0);halo(d,.167,.047,9);d.pop();
        d.pop();
        for(int i=0;i<4;i++){
            d.push(.096*i,.044+i*.112,.376).scale(1,.96,.659);
            rim(d,0,.51,.136,.049,0xd79b4f,11);
            rim(d,.021,.524,.053,.021,SILK,11);
            d.pop();
        }
    }
}
