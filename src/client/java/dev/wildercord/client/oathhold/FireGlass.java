package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.FairPitch;
import static dev.wildercord.world.sites.oathhold.FairPitch.Use.*;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Marionettes.*;

/** Slipped pots with four panels of fired enamel, and pulled glass
 * bulbs with a cane core. Measured from the top of each counter. */
final class FireGlass {
    private FireGlass(){}
    private static final int JADE=0x19ada4,CHINA=0xffeed1,INK=0x16398b,RUST=0xaa3123,LINE=0x3a75c5;
    private static final int[] BULB={0xf2861d,0x16a2c6,0xc5344b,0x8a3587,0x1b63ba,0x008d78};
    private static final int[] COLORS={INK,LINE,RUST,JADE};

    private static void band(FairPaint d,double y,double height,double width,int color){
        double r=width*.86;
        d.box(0,y,0,width*.649,height,width,color);
        d.box(0,y,0,width,height,width*.646,color);
        d.box(0,y,0,r,height,r,color);
    }

    static void china(FairPaint d,int blue,int line,boolean lid,boolean print){
        band(d,.089,.167,.97,blue);
        band(d,.212,.115,1.133,CHINA);
        band(d,.328,.134,1.292,line);
        band(d,.421,.083,1.46,CHINA);
        band(d,.545,.164,1.631,blue);
        band(d,.979,.716,1.772,CHINA);
        band(d,1.396,.131,1.727,blue);
        band(d,1.501,.101,1.556,CHINA);
        band(d,1.606,.123,1.39,line);
        band(d,1.693,.068,1.272,CHINA);
        band(d,1.81,.172,1.009,CHINA);
        band(d,1.959,.138,1.157,blue);
        if(lid){
            band(d,2.122,.193,.832,line);
            d.box(0,2.244,0,.266,.202,.266,HONEY);
        }else band(d,2.021,.041,.853,0x432c43);
        if(!print)return;
        for(int i=0;i<4;i++){
            d.push(0,0,0).yaw(i*PI*.5);
            for(int s:BOTH){
                d.box(.388*s,1.038,.893,.237,.097,.026,blue);
                d.box(.264*s,.863,.906,.144,.125,.027,line);
                d.box(.153*s,1.201,.907,.154,.124,.037,line);
                d.box(.466*s,1.214,.898,.118,.123,.025,line);
                d.box(.481*s,.758,.907,.105,.113,.047,blue);
                d.box(.197*s,1.026,.9,.141,.251,.022,blue);
            }
            d.box(0,.978,.91,.147,.379,.048,blue);
            d.box(0,.738,.905,.124,.105,.037,blue);
            d.box(0,1.004,.94,.106,.124,.055,CHINA);
            d.pop();
        }
    }

    static void tea(FairPaint d,int sign){
        d.push(-.523,0,0).scale(.458);
        china(d,sign>0?INK:RUST,LINE,true,true);
        for(int s:BOTH){
            d.box(1.042*s,1.236,0,.499,.135,.226,CHINA);
            if(s==1){
                d.box(1.31,.937,0,.145,.665,.233,CHINA);
                d.box(1.071,.596,0,.584,.143,.228,CHINA);
            }else{
                d.box(-1.232,1.482,0,.313,.551,.321,CHINA);
                d.box(-1.391,1.766,0,.534,.181,.362,INK);
            }
        }
        d.pop();
        for(int i=0;i<=1;i++){
            d.push(.398+.529*i,0,.233-.21*i);
            band(d,.04,.065,.513,INK);
            band(d,.152,.191,.417,CHINA);
            band(d,.282,.09,.487,LINE);
            band(d,.33,.04,.374,0x9c512c);
            d.pop();
        }
    }

    static void pottery(FairPaint d,int side,double t,boolean close){
        for(int i=-2;i<=2;i++){
            double x=1.386*i;
            int color=COLORS[floorMod(i+side,4)];
            d.push(x,0,0).yaw(.152*i).scale(abs(i)==2?.703:i==0?.337:.423);
            china(d,color,i*side<0?RUST:LINE,i%2==0,close);
            d.pop();
        }
        for(int s:BOTH){
            d.line(3.817*s,5,0,3.817*s,1.968,0,.038,0x522c2a);
        }
        d.box(0,2.013,.015,7.771,.179,.711,0x954b31);
        d.box(0,1.964,.374,7.717,.067,.073,HONEY);
        for(int i=-2;i<=2;i++){
            d.push(1.131*i,2.104,0).scale(i==0?.548:.474);
            china(d,i==0?RUST:INK,i%2==0?RUST:LINE,true,close);
            d.pop();
        }
        d.push(-1.813*side,3.986,.057).yaw(.177*sin(t*PI/120)).lean(.062*sin(t*PI/90));
        d.box(0,.531,0,.059,1.202,.051,0x724138);
        d.box(0,0,0,.873,.694,.094,CHINA);
        Theatre.star(d,0,0,.07,.261,INK);
        d.pop();
    }

    private static void bauble(FairPaint d,int blue,boolean bottle){
        int deep=tone(blue,154),shine=brighten(blue,98);
        band(d,.057,.113,.654,deep);
        band(d,.176,.129,.866,blue);
        band(d,.319,.167,1.049,shine);
        band(d,.598,.401,1.151,blue);
        band(d,.913,.224,1.015,deep);
        band(d,1.079,.127,.811,blue);
        band(d,1.189,.101,.536,shine);
        if(bottle){
            band(d,1.431,.39,.347,blue);
            band(d,1.671,.115,.476,deep);
            d.box(0,1.785,0,.273,.137,.253,0xac6535);
            d.box(-.077,1.407,.187,.067,.286,.036,MILK);
            d.box(0,1.182,0,.472,.082,.482,GOLD);
        }else{
            band(d,1.26,.163,.322,HONEY);
            band(d,1.416,.175,.122,GOLD);
            for(int i=0;i<4;i++){
                d.push(0,.781,0).yaw(i*PI*.5);
                d.box(0,0,.58,.748,.074,.03,HONEY);
                d.box(0,-.165,.606,.218,.266,.083,GOLD);
                d.box(0,-.165,.654,.121,.162,.052,LIGHT);
                d.pop();
            }
        }
        for(int i=0;i<4;i++){
            d.push(0,0,0).yaw(i*PI*.5);
            d.box(-.242,.62,.587,.146,.293,.026,0xffffe7);
            d.box(-.159,.863,.511,.179,.132,.039,shine);
            d.box(.211,.343,.53,.164,.101,.072,brighten(blue,174));
            d.box(.264,.445,.585,.149,.126,.032,shine);
            d.pop();
        }
    }

    static void glass(FairPaint d,int side,double t){
        for(int i=-3;i<=3;i++){
            int shade=BULB[floorMod(i+side,6)];
            d.push(i*.99,0,i%2==0?-.053:.075).yaw(i*.276).scale(.333+.143*floorMod(i*side+1,3));
            bauble(d,shade,true);
            d.pop();
        }
        // Three sizes of hollow glass, hanging from the front beam.
        for(int i=-2;i<=2;i++){
            double size=i%2==0?.977:.771;
            double length=i%2==0?1.234:2.222;
            d.push(i*1.43,4.956,.842).lean(.057*sin(t*PI/80+i)).yaw(.311*sin(t*PI/160+i*2));
            d.line(0,-.073,-.65,0,.14,0,.042,GOLD);
            d.line(0,.117,0,0,-length,0,.024,HONEY);
            d.push(0,-length-size*1.487,0).scale(size);
            bauble(d,BULB[floorMod(i*side+2,6)],false);
            d.pop();d.pop();
        }
        // The blowpipe rests on a pair of forks beside the furnace.
        d.push(1.381*side,.385,-2.421).lean(side*-.36);
        d.box(0,0,0,3.957,.079,.081,0x3a292e);
        d.box(.012,.058,0,3.994,.044,.084,0x9d8b72);
        d.box(-.411*side,-.17,0,.17,.344,.346,0x8c5931);
        d.box(-1.873*side,0,0,.655,.795,.657,0xff8e27);
        d.box(-1.991*side,.056,0,.537,.514,.68,LIGHT);
        d.pop();
    }
}
