package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.GamesRoad;
import static dev.wildercord.world.sites.oathhold.GamesRoad.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TwoColours.*;

/** A counter is three clear blocks wide between the lantern and
 * work station. Leave the middle open at eye height to talk over. */
final class SupperStalls {
    private SupperStalls(){}
    private static final int WHEAT=0xeb9539,SUGAR=0xffdc79,LOAF=0x943925,IRON=0x8995b4,
        MIRROR=0xe8faff,BRIGHT=0x5cbdbe,MINT=0xb1dc56,DILL=0x4a964f,PLUM=0x8a345c;
    private static final int[] BOTH={-1,1};

    static void shop(FairPaint d,boolean day,Trade what,double t,boolean close,boolean night){
        int cloth=((what.ordinal()>>1)&1)==0?RED:BLUE;
        int contrast=cloth==RED?BLUE:RED;
        d.box(0,1.968,2.045,3.136,.078,1.036,PINE);
        d.box(0,1.519,2.557,3.069,.947,.072,contrast);
        d.box(0,1.096,2.611,3.071,.086,.044,GOLD);
        d.box(0,1.936,2.613,3.102,.088,.041,COPPER);
        for(int j=-2;j<=2;j++){
            d.box(j*1.654,4.69,3.582,1.58,.644,.112,cloth);
            d.box(j*1.654,4.354,3.573,1.694,.091,.109,GOLD);
            d.box(j*1.654,4.646,3.667,.301,.581,.072,contrast);
            d.box(j*1.654,4.73,3.746,.189,.213,.081,CANDLE);
            if(close)tassel(d,cloth,j*1.654,4.399,3.691,.669,.153*sin(t*.131+j));
        }
        if(close)laurel(d,0,1.539,2.645,.563);
        for(int i:BOTH){
            d.box(i*1.317,1.511,2.625,.054,.849,.038,GOLD);
            d.box(i*1.143,1.535,2.625,.105,.827,.039,SILK);
            d.box(i*3,3.812,2.506,1.081,.212,.092,GOLD);
            d.box(i*3,1.687,2.519,1.046,.127,.094,COPPER);
        }
        d.push(0,2.011,2);
        switch(what){
            case DRUM->{
                drum(d,.951,0,.05,.897,cloth,close);
                drum(d,-1.051,0,.03,.964,contrast,close);
                drum(d,-.076,0,-.03,.717,RED,close);
                rod(d,WHEAT,.048,-.39,.507,.236,.52,.606,-.161);
                rod(d,WHEAT,.051,.522,.584,.204,-.54,.516,-.178);
            }
            case PIE->pies(d,t,close);
            case TEA->teas(d,t,close);
            case FISH->grill(d,t,close,night);
            case PLATE->helmet(d,cloth,close);
            case SILK->bolts(d,close);
            case LAUREL->wreath(d,close);
            case STEEL->weapons(d,t,cloth,close);
        }
        d.pop();
    }

    private static void drum(FairPaint d,double x,double y,double z,double r,int cloth,boolean fine){
        d.push(x,y,z).scale(r);
        turn(d,12,cloth,0,.412,.287,.454,.691,.399);
        turn(d,12,SILK,.656,.412,.727,.396,.737,0);
        rim(d,.111,.452,.107,.023,GOLD,12);
        rim(d,.624,.45,.094,.017,COPPER,12);
        if(fine)for(int i=0;i<12;i++){
            double a=PI/6.;
            d.push(0,0,0).yaw(i*a);
            d.line(0,.142,.444,sin(a)*.459,.669,cos(a)*.459,.024,SUGAR);
            d.line(0,.665,.451,sin(a)*.464,.14,cos(a)*.464,.02,SUGAR);
            d.pop();
        }
        d.pop();
    }

    private static void steam(FairPaint d,double x,double y,double z,double t,double h){
        for(int i=0;i<6;i++){
            double u=t*.019+i/6.;u-=floor(u);
            double a=.025+.072*sin(u*PI);
            d.push(x+.129*sin(u*PI*2.59+t*.023)+.08*u,y+h*u,z+.07*sin(i+t*.029)).lean(5*u);
            d.box(0,0,0,a,a*1.057,a,0xfff9ec);
            d.pop();
        }
    }

    private static void pies(FairPaint d,double t,boolean fine){
        for(int j=-1;j<=1;j++){
            d.push(j*.951,0,.017);
            for(int i=0;i<(j==0?1:2);i++){
                d.push(0,i*.26,0);
                turn(d,10,LOAF,0,.33,.073,.402,.163,.413);
                turn(d,10,WHEAT,.139,.439,.215,.391,.229,.314,.255,0);
                if(fine){
                    for(int k=-2;k<3;k++){
                        double r=.573-.043*k*k;
                        d.box(.132*k,.254,0,.043,.054,r,SUGAR);
                        d.box(0,.255,.132*k,r,.053,.052,SUGAR);
                    }
                    for(int k:BOTH)d.box(k*.135,.218,.234,.098,.076,.147,RED);
                }
                d.pop();
            }
            d.pop();
        }
        steam(d,.04,.284,-.062,t,1.156);
    }

    private static void teas(FairPaint d,double t,boolean fine){
        d.push(-1.139,0,0);
        turn(d,14,BRIGHT,.011,.274,.12,.357,.414,.421,.584,.27,.605,.21);
        rim(d,.231,.426,.079,.011,GOLD,14);
        turn(d,10,COPPER,.607,.278,.69,0);
        d.box(0,.712,0,.138,.132,.136,GOLD);
        bend(d,BRIGHT,.151,.274,.207,0,.554,.366,0,.674,.639,0,.741,.692,0);
        bend(d,PINE,.064,-.321,.497,0,-.426,.902,0,0,1.164,0,.394,.919,0,.331,.519,0);
        d.pop();
        for(int i=0;i<4;i++){
            d.push(-.249+.34*i,0,.243);
            turn(d,8,SILK,0,.094,.211,.144,.244,.148,.235,.133);
            turn(d,8,OXIDE,.213,.132,.219,0);
            rim(d,.114,.145,.033,.013,BLUE,8);
            d.pop();
        }
        steam(d,-.382,.646,0,t,.944);
        for(int j=0;j<2;j++){
            d.push(1.232,0,.195-.476*j);
            turn(d,9,OXIDE,0,.147,.339,.213);
            if(fine)for(int i=0;i<6;i++){
                d.push(0,0,0).yaw(PI*i/3).lean(.578);
                d.box(.235,.409,0,.121,.387,.121,i%2==0?DILL:MINT);
                d.pop();
            }
            d.pop();
        }
        if(fine)for(int i=-1;i<=1;i++)d.box(i*.284,.111,-.195,.246,.189,.246,PLUM);
    }

    private static void grill(FairPaint d,double t,boolean fine,boolean night){
        d.box(0,.077,0,2.85,.139,.817,STEEL);
        if(night)d.lit(net.minecraft.util.LightCoordsUtil.FULL_BRIGHT);
        for(int i=-4;i<=4;i++){
            d.box(.311*i,.167,0,.213,.05,.621,sin(t*.316+i)>.31?0xffc332:0xe13a12);
            d.box(.311*i,.217,0,.056,.056,.861,PINE);
        }
        d.stallLight(night);
        for(int j=-1;j<=1;j++){
            d.push(j*.954,.37,.037).yaw(-.36);
            d.box(0,0,0,.623,.176,.361,0xff934a);
            d.box(.11,.017,-.182,.469,.13,.054,IRON);
            for(int i=0;i<3;i++)d.box(i*.149-.18,.09,0,.048,.058,.348,OXIDE);
            for(int s:BOTH){
                d.box(-.38,0,s*.112,.181,.099,.171,0xe35732);
                d.box(.239,.023,s*.182,.067,.089,.049,PINE);
            }
            d.pop();
        }
        steam(d,-.593,.442,0,t,1.073);
        steam(d,.401,.466,0,t+13,1.302);
        steam(d,1.104,.441,.063,t+34,.881);
        if(fine)for(int i=0;i<3;i++){
            d.push(-1.847+i*.461,1.914,-.076).lean(.159*sin(t*.092+i));
            d.line(0,0,0,0,1.19,0,.018,SUGAR);
            d.box(0,-.109,0,.197,.242,.136,RED);
            d.box(0,-.682,0,.297,.943,.239,i%2==0?WHEAT:LOAF);
            d.box(-.018,-.566,.121,.113,.511,.039,0xffbe72);
            d.box(0,-1.069,0,.353,.119,.294,OXIDE);
            d.pop();
        }
    }
    private static void helmet(FairPaint d,int cloth,boolean fine){
        for(int s:BOTH){
            d.push(1.053*s,0,0).yaw(-s*.37).scale(.817);
            turn(d,10,IRON,0,.49,.46,.486,.868,.445,1.07,.276,1.141,0);
            rim(d,.704,.546,.118,.034,MIRROR,12);
            rim(d,.139,.514,.135,.026,STEEL,12);
            for(int j:BOTH){
                d.box(.194*j,.61,.449,.347,.13,.098,STEEL);
                d.box(.341*j,.552,.404,.044,.327,.104,CANDLE);
                d.box(.448*j,.698,.201,.219,.223,.236,COPPER);
                if(fine)for(int k=1;k<=3;k++)d.box(.098*k*j,.321,.461-.014*k,.046,.152,.084,PINE);
            }
            d.box(0,.526,.519,.111,.45,.089,GOLD);
            bend(d,cloth,.149,0,1.084,0,0,1.412,-.074,0,1.509,-.469,0,1.14,-.753);
            d.box(0,1.361,-.244,.193,.289,.364,brighten(cloth,36));
            d.pop();
        }
        d.push(0,.413,.11).scale(.59);
        shield(d,cloth);
        d.pop();
    }

    private static void shield(FairPaint d,int red){
        d.push(0,0,0).tip(PI*.5);
        turn(d,16,red,0,.648,.13,.773,.181,.66,.302,0);
        rim(d,.104,.819,.194,.052,GOLD,16);
        turn(d,9,GOLD,.253,.192,.339,.176,.423,0);
        d.pop();
        for(int j=0;j<8;j++){
            d.push(0,0,0).lean(j*PI/4);
            d.box(0,.485,.259,.044,.499,.109,CANDLE);
            d.box(0,.76,.217,.113,.111,.081,MIRROR);
            d.pop();
        }
    }

    private static void weapons(FairPaint d,double t,int cloth,boolean fine){
        d.box(-.693,.071,0,1.526,.118,.484,PINE);
        d.box(-.693,.216,-.082,1.431,.284,.169,OXIDE);
        for(int j=-1;j<=1;j++){
            d.push(-.72+j*.371,.099,.113).lean(-.075-j*.091);
            double len=1.086+.211*j;
            d.box(0,.216,0,.087,.413,.086,j==1?BLUE:OXIDE);
            d.box(0,.035,0,.137,.118,.125,GOLD);
            d.box(0,.414,0,.362,.069,.121,COPPER);
            d.box(0,.476,0,.23,.075,.125,GOLD);
            d.box(0,.49+len*.5,0,.136,len,.086,IRON);
            d.box(.054,.486+len*.5,.012,.044,len,.084,MIRROR);
            d.box(-.041,.478+len*.475,.042,.03,len*.903,.037,STEEL);
            d.box(0,.522+len,0,.084,.124,.072,MIRROR);
            d.box(0,.617+len,0,.043,.081,.044,IRON);
            d.pop();
        }
        d.push(.854,.57,.074).tip(-.157).scale(.79);
        shield(d,cloth);
        d.pop();
        if(fine){
            d.push(-2.692,-.261,1.046).tip(-.183).lean(-.34);
            shield(d,RED);
            d.pop();
        }
    }

    private static void bolts(FairPaint d,boolean fine){
        int[] colors={BLUE,RED,MINT,BRIGHT,PLUM,SILK};
        for(int j=-1;j<=1;j++)for(int i=0;i<2;i++){
            d.push(.94*j+.06*i,.13+.23*i,0).yaw(.072*sin(j*7+i));
            d.box(0,0,0,.863,.228,.698,colors[2+2*j+i]);
            d.box(-.13,0,.015,.113,.242,.698,GOLD);
            d.box(.299,0,.356,.167,.043,.051,SILK);
            d.pop();
        }
        if(fine)for(int i=0;i<6;i++){
            d.push(.529*i-1.26,.502,-.073);
            turn(d,8,COPPER,0,.156,.374,.147);
            turn(d,8,colors[i],.023,.165,.322,.176,.344,.027);
            d.line(0,.336,0,.047,.316,.244,.013,colors[i]);
            d.pop();
        }
    }
    private static void wreath(FairPaint d,boolean fine){
        for(int j=-1;j<=1;j++){
            d.push(j*.991,0,.062);
            d.box(0,.051,0,.723,.116,.472,OXIDE);
            d.box(0,.292,-.063,.087,.488,.064,COPPER);
            int green=j==0?GOLD:DILL;
            for(int k=0;k<=14;k++){
                d.push(0,.614,0).lean((k-7)*.331);
                d.box(0,-.382,0,.161,.042,.049,OXIDE);
                d.push(0,-.386,.024).lean(k<7?-.861:.861);
                d.box(0,0,0,.178,.091,.083,k%2==0?green:brighten(green,58));
                if(fine && k%3==1)d.box(.022,-.015,.069,.084,.091,.096,j==0?RED:SILK);
                d.pop();d.pop();
            }
            d.pop();
        }
    }
}
