package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.GuildLane;
import static dev.wildercord.client.oathhold.CrownWorkshop.*;
import static dev.wildercord.client.oathhold.ShopBench.*;

/** The armourers open their racks to the passing squires. */
final class HarnessRack {
    private HarnessRack(){}
    private static final int RED=0xff2239,ROUGE=0x8d1129,BLACK=0x211f31;
    static void stall(FairPaint d,int trade,int velvet,double t,int k){
        switch(trade){
            case 0 -> forge(d,t,k);
            case 1 -> swords(d,k);
            case 2 -> suit(d,velvet,t,k);
            default -> shields(d,k);
        }
    }
    /** The centre of the cutting edge is 0.39 blocks over the counter
     * and set forwards, within the arc of the arm. */
    private static void forge(FairPaint d,double t,int k){
        double impact=GuildLane.blow(t);
        d.push(-.134,0,.177).scale(1,.685,1);
        d.box(0,.082,0,1.132,.156,.676,SLATE);
        d.box(0,.212,0,.747,.313,.546,IRON);
        d.box(0,.392,0,1.289,.196,.611,SLATE);
        d.box(0,.488,0,1.33,.055,.614,SILVER);
        for(int s:PAIR){
            stem(d,IRON,1.436,5,s*.306,.345,-.051,.137,s*.641,.323,-.053,.163,s*.947,.459,-.049,.049);
            d.box(.413*s,.094,.36,.072,.073,.066,COPPER);
        }
        int hot=impact>=11 && impact<16?0xffff91:0xff9826;
        stem(d,0xff5823,2.2,6,-.725,.561,.134,.029,-.446,.568,.158,.067,
            .251,.571,.14,.073,.706,.605,.129,.046,1.061,.653,.133,0);
        rod(d,hot,.063,-.541,.584,.274,.602,.623,.244);
        if(impact>=11 && k>0)for(int j=0;j<(k>1?17:7);j++){
            double f=(impact-11)*.143;
            double x=sin(j*1.772)*f*(.52+.431*abs(cos(j)));
            double y=f*(1.951+.477*sin(j*2.072))-1.59*f*f;
            double z=.213-f*.171*cos(j*.891);
            d.push(x,y+.602,z).lean(-x);
            d.box(0,0,0,.032,.112-.093*f,.025,j%2==0?0xff9614:LEMON);
            d.pop();
        }
        d.pop();
        d.push(1.106,0,-.127);
        turn(d,8,DARK,0,.257,.491,.346,.491,0);
        rim(d,.462,.376,.099,.026,IRON,8);
        for(int i=0;i<6;i++){
            d.yaw(1.048);
            d.box(0,.49,.151,.181,.149,.156,i%2==0?RED:GOLD);
        }
        for(int s:PAIR)rod(d,IRON,.046,.181*s,.509,-.092,-.137*s,1.267,-.049);
        d.pop();
        for(int j=0;j<5;j++)d.box(-1.28+.137*(j%2),.102+.116*(j/2),.188-.116*(j%2),.194,.184,.213,j%2==0?BLACK:IRON);
    }
    private static void swords(FairPaint d,int k){
        for(int s:PAIR){
            d.box(s*1.343,.587,-.111,.123,1.174,.176,WOOD);
            d.box(s*1.343,1.202,-.111,.171,.177,.176,TRIM);
        }
        d.box(0,.089,-.082,2.833,.169,.293,TRIM);
        d.box(0,1.092,-.094,2.753,.108,.133,TRIM);
        d.box(0,.582,-.192,2.62,.832,.096,ROUGE);
        for(int i=-1;i<=1;i++){
            int jewel=i==0?RED:i<0?BLUE:VIOLET;
            d.push(.825*i,1.133,.064).scale(i==0?1:.883);
            if(i==1){
                silk(d,SILVER,.521,k,0,0,0,.114,.159,-.282,0,.165,
                    -.187,-.618,0,.134,.011,-.882,0,.103,0,-1.211,0,0);
                if(k>0)bend(d,LEMON,.021,0,-.041,.08,.067,-.281,.073,-.092,-.601,.068,.01,-1.112,.031);
            }else{
                stem(d,SILVER,.449,6,0,.036,0,.13,0,-.205,0,i<0?.112:.172,
                    0,-.896,0,.102,0,-1.122,0,0);
                if(k>0){
                    rod(d,CHROME,.039,0,-.192,.073,0,-.904,.062);
                    rod(d,BLUE,.017,-.023,-.192,.084,-.023,-.772,.061);
                }
            }
            d.box(0,.261,0,.119,.453,.122,i==0?ROUGE:BLACK);
            for(int s:PAIR){
                stem(d,GOLD,.786,5,0,.023,.029,.082,s*.204,.037,.031,.069,
                    s*.313,-.037,.026,.049,s*.404,-.184,.056,0);
            }
            if(k>0)for(int j=0;j<3;j++)
                d.box(0,.204+.093*j,0,.127,.022,.126,TRIM);
            jewel(d,0,.453,0,.086,.087,BRIGHT,GOLD);
            jewel(d,0,.044,.103,.117,.128,jewel,CLARET);
            d.pop();
        }
    }
    private static final int CHROME=0xebf7ff;
    private static void suit(FairPaint d,int velvet,double t,int k){
        d.box(0,.057,-.208,2.418,.114,.241,WOOD);
        for(int s:PAIR){
            d.box(1.146*s,.39,-.164,.091,.73,.098,TRIM);
            oval(d,GOLD,1.142*s,.833,-.164,.119,.119,.119,6);
            plume(d,velvet,RED,s*.579,.57,-.133,s*1.291,.707,-.181,.716,.361,k>1);
        }
        d.push(-.121,0,.044).yaw(.144+.133*sin(t*.029)).scale(.963);
        d.push(0,0,0).scale(1,1,.741);
        turn(d,8,SLATE,.028,.396,.336,.612,.714,.589,.89,.247);
        rim(d,.126,.473,.077,.029,GOLD,8);
        rim(d,.778,.49,.058,.018,GOLD,8);
        d.pop();
        for(int s:PAIR){
            d.push(0,0,0).scale(s,1,1);
            rod(d,GOLD,.041,0,.486,.484,.513,.699,.176);
            rod(d,IRON,.037,0,.491,.487,0,.119,.32);
            bend(d,GOLD,.027,.044,.107,.348,.389,.218,.299,.461,.431,.33,.41,.526,.34);
            d.push(.587,.711,.009).lean(-.619);
            turn(d,7,IRON,-.458,.236,-.249,.241,-.227,.302,0,.312,.169,.233,.291,.064,.291,0);
            rim(d,-.216,.316,.064,.019,GOLD,8);
            rim(d,-.433,.244,.046,.017,TRIM,8);
            d.pop();
            d.pop();
        }
        d.push(0,.839,.071);
        turn(d,9,SLATE,0,.213,.114,.349,.457,.341,.633,.266,.767,0);
        rim(d,.463,.363,.057,.017,GOLD,10);
        d.box(0,.373,.293,.489,.146,.108,BLACK);
        d.box(0,.39,.345,.39,.033,.026,0xffb352);
        for(int i=-3;i<=3;i++){
            double f=1-.166*abs(i);
            rod(d,IRON,.044,.064*i,.312,.371-.012*abs(i),.061*i,.038-f*.036,.32-.01*abs(i));
        }
        bend(d,GOLD,.027,-.258,.109,.29,0,0,.358,.258,.109,.29);
        jewel(d,0,.496,.374,.052,.082,SILVER,SLATE);
        silk(d,velvet,.978,k,0,.627,-.022,.11,0,.938,-.031,.115,.382,.989,-.111,.174,
            .537,.642,-.159,.143,.767,.427,-.158,.087,.833,.552,-.147,0);
        rim(d,.761,.117,.057,.026,GOLD,8);
        d.pop();d.pop();
    }
    private static void shields(FairPaint d,int k){
        for(int j=0;j<3;j++){
            d.push(-.947+j*.976,.847-.121*j,-.086+j*.118).yaw(.231-j*.223).tip(-.061);
            d.box(0,-.117,-.181,.094,1.14-.157*j,.113,TRIM);
            if(j==0){
                for(int i=0;i<2;i++){
                    d.push(0,0,.058*i).scale(1-.122*i);
                    stem(d,i==0?GOLD:ROUGE,.198,6,0,-.827,0,0,0,-.437,0,.412,0,.067,0,.637,
                        0,.572,0,.642,0,.79,0,.006);
                    d.pop();
                }
                d.push(0,.047,.219);
                for(int h=0;h<11;h++){
                    d.push(0,0,0).lean(h*2*PI/11);
                    plume(d,h%2==0?GOLD:HEM,GOLD,0,0,0,.045,h==5?.514:.41,.032,.272,.08,false);
                    d.pop();
                }
                oval(d,BRIGHT,0,.017,.041,.229,.249,.097,7);
                for(int s:PAIR){
                    d.box(.106*s,.079,.137,.074,.053,.026,DARK);
                    d.box(.091*s,-.093,.144,.137,.098,.066,HEM);
                }
                d.box(0,-.043,.166,.081,.055,.056,DARK);
                d.pop();
            }else{
                double r=j==1?.66:.511;
                d.push(0,0,0).tip(PI/2);
                turn(d,12,j==1?ROYAL:IRON,-.061,0,-.061,r,.104,r,.104,0);
                rim(d,.061,r+.046,.154,.051,GOLD,12);
                d.pop();
                if(j==1){
                    d.push(0,0,.146);sun(d,r*.826,k>0?11:6);d.pop();
                }
                else{
                    d.box(0,0,.119,.671,.071,.066,GOLD);
                    d.box(0,0,.121,.071,.783,.064,GOLD);
                    jewel(d,0,0,.174,.122,.149,CANDLE,BRIGHT);
                }
            }
            d.pop();
        }
    }
}
