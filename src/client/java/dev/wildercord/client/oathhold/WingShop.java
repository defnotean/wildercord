package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.*;
import dev.wildercord.world.sites.masters.SectSilk;
import dev.wildercord.aura.world.MastersRules;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.world.sites.oathhold.WingYard.Bench;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static java.lang.Math.*;

/** Gear trains and enameled plates in the open yard.
 * Local origin at the centre of a control stone, grade at zero. */
final class WingShop {
    private WingShop(){}
    static void gear(FairPaint d,double radius,double angle,int teeth,int ink,int edge,int detail){
        d.push(0,0,0).lean(angle).scale(radius);
        int n=detail>0?22:9;
        d.push(0,0,0).tip(PI*.5);
        turn(d,n,ink,-.179,.739,-.179,.959,-.121,1,.095,1,.122,.956,.122,.759,-.179,.739);
        if(detail>0)rim(d,-.166,.911,.086,.028,edge,n);
        turn(d,n,edge,-.237,.121,-.218,.206,-.123,.265,.12,.241);
        d.pop();
        for(int j=0;j<teeth;j++){
            d.lean(PI*2/teeth);
            if(j%3==0){
                d.box(0,.486,0,.139,.629,.211,ink);
                if(detail>0)d.box(0,.486,.113,.063,.614,.068,edge);
            }
            d.box(0,.992,0,3.048/teeth,.187,.228,ink);
            if(detail>0)d.box(0,1.081,.039,2.794/teeth,.058,.246,edge);
        }
        d.pop();
    }
    static void badge(FairPaint d,double t,int i,boolean taken,int detail){
        var cloth=SectSilk.of(MastersRules.schoolId(i));
        int color=WingYard.gift(i).rgb;
        int edge=tone(color,139);
        standard(d,i,t,color,edge,taken,detail,cloth);
        d.push(0,3.966,.409).yaw(PI);
        // A copper catch on both ends of the enameled badge.
        d.push(0,0,.163).lean(PI*.25);
        d.box(0,0,0,1.728,1.728,.228,BRASS);
        d.box(0,0,.074,1.623,1.623,.139,taken?GOLD:edge);
        d.box(0,0,.164,1.522,1.522,.131,INDIGO);
        d.pop();
        if(detail==0){
            d.push(0,0,.391).lean(PI*.25);
            d.box(0,0,0,.632,.632,.122,color);
            d.pop();
        }else{
            for(int x=0;x<7;x++)for(int y=0;y<7;y++)if(cloth.stitch(x,y)){
                d.box((x-3)*.136,(3-y)*.136,.427,.135,.137,.128,taken?brighten(color,119):color);
            }
            for(int s:SIDE){
                oval(d,CANDLE,.93*s,0,.425,.082,.092,.077,5);
                rod(d,GOLD,.067,s*.324,.635,.394,s*.77,.194,.398);
                plume(d,color,GOLD,.51*s,-.596,.312,.984*s,-.116,.29,.177,-s*.376,true);
            }
        }
        for(int s:SIDE){
            d.push(s*1.021,.421,-.081).lean(-s*.23);
            d.box(0,.328,0,.074,1.116,.136,BRASS);
            if(detail>0)for(int j=0;j<3;j++)
                plume(d,j==1?color:GOLD,CANDLE,-.075*s,-.022+j*.142,.031,
                    (.122-j*.114)*s,.657+j*.161,.044,.189,s*.216,true);
            d.pop();
        }
        d.pop();
        d.push(0,1.513,-.59).yaw(PI);
        plate(d,1.152,.73,taken?GOLD:edge,taken?INDIGO:STEEL);
        d.pop();
        if(taken){
            d.push(0,2.416,-.03).yaw(PI+.246*sin(t*.077+i)).scale(.839);
            double f=.09+.527*pow(max(0,sin(t*.036+i*.273)),6);
            BrassWing.bird(d,color,t+i*9.917,f,false,detail);
            d.pop();
            if(detail>0){
                glow(d);
                for(int j=0;j<3;j++){
                    double angle=t*.057+j*PI*2/3.;
                    glint(d,.798*cos(angle),2.4+.37*cos(angle+i),-.279+.411*sin(angle),
                        .031+.031*sin(3*angle),CANDLE);
                }
            }
        }else{
            d.push(0,2.11,-.041);
            turn(d,9,OXIDE,-.116,.447,.036,.371,.115,.111);
            d.box(0,.123,0,.88,.08,.134,edge);
            d.pop();
        }
    }
    private static void standard(FairPaint d,int i,double t,int color,int edge,boolean taken,int detail,SectSilk cloth){
        boolean end=i==0 || i==7 || i==8 || i==15;
        int y=end?11:7;
        d.push(0,y,1);
        turn(d,8,OXIDE,-.083,.741,.058,.829,.163,.684);
        turn(d,8,BRASS,.154,.71,.626,.353,.692,.292,.827,.329);
        turn(d,7,tone(color,117),.766,.281,1.23,.081,1.444,0);
        if(detail>0){
            rim(d,.136,.733,.088,.039,GOLD,8);
            oval(d,CANDLE,0,.799,0,.296,.162,.296,6);
            for(int s:SIDE){
                rod(d,BRASS,.088,.412*s,-.568,0,.831*s,.516,0);
                plume(d,color,GOLD,.768*s,.429,0,1.227*s,1.011,0,.268,.421*s,true);
                rod(d,OXIDE,.043,.74*s,.229,0,1.094*s,-.316,0);
                d.push(1.094*s,-.306,0).lean(.13*sin(.07*t+i));
                d.box(0,-.413,0,.057,.826,.063,GOLD);
                oval(d,taken?CANDLE:color,0,-.927,0,.099,.189,.116,5);
                d.pop();
            }
        }
        d.pop();
        // The rear faces the old work tables. The seven rows of the
        // school embroidery are stitched through a moving silk fringe.
        d.push(0,5.792,1.674);
        rod(d,BRASS,.156,-1.169,0,0,1.169,0,0);
        for(int s:SIDE)oval(d,CANDLE,1.12*s,0,0,.127,.136,.137,5);
        for(int s:SIDE){
            double x=s*.932;
            bend(d,OXIDE,.057,.426*s,.376,-.768,x,0,-.225,x,-.347,.009);
        }
        double dz=.021;
        for(int row=0;row<10;row++){
            double q=row/9.;
            dz+=q*.039*(.86+sin(t*.087-row*.51+i));
            d.push(0,-.13-.233*row,dz).tip(-.112*q*sin(t*.087-row*.51+i));
            d.box(0,0,0,1.759,.242,.073,row==0 || row==8?GOLD:row==9?edge:INDIGO);
            for(int s:SIDE)d.box(.853*s,0,0,.085,.245,.087,row%2==0?color:edge);
            if(row>0 && row<8)for(int col=0;col<7;col++)if(cloth.stitch(col,row-1))
                d.box(.21*(col-3),0,.04,.214,.235,.04,color);
            if(row==9 && detail>0)for(int col=-3;col<=3;col++){
                double length=1.211-abs(col)*.212;
                d.push(.246*col,0,0).tip(-.174+.074*sin(t*.092+col*.21));
                d.box(0,-length*.53,0,.217,length,.065,col%2==0?edge:INDIGO);
                d.box(0,-length,0,.219,.122,.067,HONEY);
                d.pop();
            }
            d.pop();
        }
        d.pop();
        if(end && detail>0){
            d.push(0,8.66,1);
            for(int s:SIDE){
                d.push(0,0,.512*s).yaw(s>0?0:PI);
                gear(d,.68,.012*t*(i%2==0?1:-1),9,INDIGO,GOLD,0);
                d.pop();
                rod(d,BRASS,.097,.581*s,-1.591,.529,.581*s,1.49,.529);
            }
            d.pop();
        }
    }
    static void plate(FairPaint d,double w,double h,int edge,int c){
        d.box(0,0,0,w,h,.134,OXIDE);
        d.box(0,0,.023,w-.049,h-.069,.151,edge);
        d.box(0,0,.036,w-.107,h-.126,.157,c);
        for(int s:SIDE)for(int j:SIDE)
            d.box(s*(w*.5-.072),j*(h*.5-.083),.122,.067,.064,.036,CANDLE);
    }
    static void pressKey(FairPaint d,Bench a,double t,boolean active,boolean won){
        boolean ready=a!=Bench.HAMMER || WingForge.low((long)t);
        int c=a==Bench.SONG?SKY:a==Bench.HEAT?FIRE:a==Bench.BATH?JADE:0xc3def7;
        int light=ready && active?CANDLE:active?FIRE:tone(c,177);
        d.push(0,1.694,.516).scale(.815);
        if(active)glow(d);
        halo(d,.362,.079,13);
        d.push(0,0,.076).lean(PI*.25);
        d.box(0,0,0,.443,.443,.101,tone(c,97));
        d.box(0,0,.027,.351,.352,.117,light);
        d.box(0,0,.082,.173,.176,.125,won?JADE:INDIGO);
        d.pop();
        if(active && ready)glint(d,.128*cos(t*.111),.123*sin(t*.111),.211,.089+.047*cos(t*.34),SNOWCAP);
        d.pop();
    }

    static void hammer(FairPaint d,double t,int detail,boolean active,int progress){
        double phase=t-62*floor(t/62),angle=t*2*PI/62;
        double q=WingForge.press(t),h=2.29+(1-q)*2.68;
        // A cam takes up the weight. It clears the roller just as
        // the lower jaw starts to move. Keep the key in front.
        for(int s:SIDE){
            d.push(s*1.803,5.603,.586);
            gear(d,1.019,s*angle,15,OXIDE,CANDLE,detail);
            d.pop();
            d.push(s*.998,6.927,.63);
            gear(d,.532,-s*angle*5/3,9,BRASS,HONEY,detail);
            d.pop();
            rod(d,STEEL,.228,s*1.315,2.19,.412,s*1.315,6.831,.412);
            for(int i=0;i<5;i++){
                d.box(s*1.322,2.31+.217*i,.412,.325,.111,.324,BRASS);
            }
            rod(d,GOLD,.15,s*1.278,h+.63,.429,s*.341,h+.669,.433);
            double x=s*(1.841+.714*cos(angle)),y=5.606+.714*sin(angle);
            rod(d,BRASS,.168,x,y,.799,s*1.161,h+.784,.802);
            oval(d,CANDLE,x,y,.887,.13,.13,.068,7);
        }
        d.box(0,4.31+h*.5,-.21,.694,7.18-h,.866,STEEL);
        d.box(0,h+1.173,-.23,1.136,.589,1.038,OXIDE);
        d.box(0,h+1.398,-.23,1.224,.154,1.171,GOLD);
        d.box(0,h+.991,-.23,1.142,.134,1.145,BRASS);
        d.box(0,h+.783,-.157,2.622,.318,1.486,OXIDE);
        d.box(0,h+.381,-.111,2.131,.648,1.651,STEEL);
        d.box(0,h+.113,-.136,1.811,.174,1.502,BRASS);
        d.box(0,h+.39,.741,1.88,.418,.073,active && WingForge.low((long)t)?CANDLE:COPPER);
        for(int s:SIDE)for(int j=0;j<3;j++){
            d.push((j*.292+.244)*s,h+.423,.799).lean(s*.721);
            d.box(0,0,0,.173,.17,.099,LEAD);
            d.pop();
        }
        d.box(0,2.068,-.115,2.276,.137,1.309,STEEL);
        for(int s:SIDE){
            double x=s*.497;
            d.push(x,2.184,.022).yaw(-.361*s).tip(PI*.5);
            boolean done=progress>=(s<0?3:4);
            for(int j=0;j<4;j++)
                plume(d,done?GOLD:FIRE,CANDLE,-.23*s,-.523,0,s*(.38-.128*j),.037+j*.12,.029,.181,.124,true);
            d.pop();
        }
        if(phase>32 && phase<52){
            double f=(phase-32)/20;
            glow(d);
            for(int j=0;j<(detail==0?9:23);j++){
                double x=cos(j*39.81)*(1.358+(j%9)*.171),
                    y=.378+sin(j*53.494)*.64,z=.632+.647*cos(j*.771);
                double r=.041*(1-f)+.005;
                rod(d,j%3==0?FIRE:CANDLE,r,x*f,2.265+(1.947+y-2.398*f)*f,.412+z*f,
                    x*(f-.066),2.265+(1.947+y-2.398*(f-.066))*(f-.066),.412+z*(f-.066));
            }
        }
        pressKey(d,Bench.HAMMER,t,active,progress>=4);
    }

    static void air(FairPaint d,double t,int detail,boolean active,int n){
        for(int s:SIDE){
            double at=t*.089+s*PI*.5;
            double y=.963+.843*cos(at);
            // Leather folds compress into one another and push a
            // visible pulse of air through a tapered copper pipe.
            d.push(s*2.334,2.156,.237);
            d.push(0,0,0);
            for(int j=0;j<6;j++){
                double pitch=.123+y/7;
                double r=.808-y*.077;
                d.box(0,pitch*(j+.5),0,r*1.924,pitch*.94,.633,j%2==1?OXIDE:DARK);
                d.box(0,pitch*j,0,r*2.021,.086,.722,j==0?HONEY:COPPER);
            }
            d.box(0,.787+y*.861,0,1.943,.165,.819,RUSSET);
            rod(d,BRASS,.154,0,.867+y*.861,0,s*1.269,2.211,0);
            bend(d,COPPER,.213,-.464*s,.463,0,-1.364*s,.463,0,-1.691*s,.003,0);
            d.pop();
            d.push(0,2.976,0);
            gear(d,.827,-at,12,COPPER,GOLD,detail);
            d.pop();d.pop();
            d.push(s*3.9,5.779,.541).lean(-s*.239);
            for(int j=0;j<5;j++){
                double phase=j*.946+.184*t;
                plume(d,j%2==1?GOLD:FIRE,CANDLE,.093*j,0,0,s*(.223+.114*j),.911+.269*cos(phase),0,.268,s*.344,true);
            }
            d.pop();
        }
        glow(d);
        for(int j=0;j<12;j++){
            double u=t*.027+j*.271;
            u-=floor(u);
            double a=j*2.916+t*.057;
            d.push(.377*sin(a)*u,2.279+.913*u,.037+.24*cos(a)).lean(.793);
            double w=(1-u)*.157;
            d.box(0,0,0,w,w*2,.071,j%2==0?CANDLE:FIRE);
            d.pop();
        }
        d.push(0,3.623,.026).yaw(.338*cos(t*.058)).scale(1.243);
        BrassWing.bird(d,active?CANDLE:FIRE,t,.134+.242*cos(t*.079)*cos(t*.079),false,detail);
        d.pop();
        pressKey(d,Bench.HEAT,t,active,n>1);
    }

    static void bath(FairPaint d,double t,int detail,boolean active,int progress,long blow){
        for(int s:SIDE){
            d.push(s*3.366,3.599,-.991).yaw(-s*PI*.5);
            d.box(0,0,0,.562,.471,1.296,PEACOCK);
            d.box(0,.193,.017,.731,.17,1.373,GOLD);
            for(int j=-1;j<=1;j++){
                double l=.121*j;
                double z=.684,y=.181;
                for(int k=1;k<=9;k++){
                    double f=k/9.,r=.684+.634*f+.038*sin(t*.174+k*2.628)*f,
                        h=.181-1.938*f*f;
                    rod(d,(k+j+(int)(t*.33))%4==0?SNOWCAP:j==0?JADE:SKY,.127,l,y,z,l,h,r);
                    z=r;y=h;
                }
            }
            d.pop();
        }
        double age=t-blow;
        boolean fledged=progress==5 && age>=0 && age<173;
        for(int s:SIDE){
            double lift=fledged?span(age,11,35,118,164):0;
            double sink=fledged?span(age,1,5,9,25):0;
            double rot=fledged?2*PI*step(age,17,145):0;
            double x=1.011+sin(t*.067)*.177+lift*1.08;
            double up=lift*(1.312+2.59*sin(rot*.5));
            d.push(s*x*cos(rot),2.412+up-.359*sink+.068*cos(t*.172+s),-.892+s*x*sin(rot))
                .yaw(-rot-.344*s+lift*s*PI*.5).scale(.789+.197*lift);
            BrassWing.bird(d,s>0?JADE:CORAL,t+4*s,.063+lift*.923,false,detail);
            d.pop();
        }
        if(detail>0)for(int i=0;i<13;i++){
            double v=t*.029+i*.739;
            v-=floor(v);
            double x=cos(12.153*i)*2.672,z=sin(i*3.64)*.319;
            glint(d,x,2.011+.129*sin(t*.111+i)+.231*v,z-1,.036*sin(PI*v),i%2==0?SILK:JADE);
        }
        pressKey(d,Bench.BATH,t,active,progress>=5);
    }
    // At rooftop distance the outer birds are read by the fork in
    // their tail and the pause high in the wingbeat.
    private static void flight(FairPaint d,int c,double t){
        oval(d,tone(c,128),0,0,0,.157,.148,.553,5);
        oval(d,c,0,.097,.335,.173,.168,.216,5);
        oval(d,SILK,0,-.083,.183,.146,.081,.201,5);
        d.box(0,.053,.568,.132,.083,.169,GOLD);
        double a=t*.398,drive=sin(a)*.661;
        for(int s:SIDE){
            d.box(.117*s,.121,.469,.053,.073,.058,INDIGO);
            beam(d,BRASS,.128,.057,0,0,-.391,.243*s,.094,-.968);
            d.push(s*.113,.023,.031).lean(s*drive);
            d.box(s*.298,0,-.054,.649,.078,.317,c);
            d.push(s*.551,0,0).lean(s*(.624*sin(a-.77)-drive)).yaw(s*.571);
            for(int k=0;k<4;k++){
                d.push(0,0,-.093*k).yaw(s*k*.237);
                d.box(.336*s,0,0,.725-.101*k,.043,.149,k%2==0?BRASS:c);
                d.box((.696-.056*k)*s,0,0,.149,.051,.13,CANDLE);
                d.pop();
            }
            d.pop();d.pop();
        }
    }
    static void music(FairPaint d,double t,int detail,boolean active,int progress){
        d.push(-3,3.01,0);
        turn(d,12,OXIDE,0,1.329,.147,1.471,.329,1.402);
        turn(d,12,BRASS,.329,1.402,.416,1.571,.504,1.571,.581,1.286);
        d.push(0,.566,0).yaw(PI*.5+t*.026);
        for(int i=0;i<12;i++){
            d.yaw(PI/6);
            int c=i%3==0?CANDLE:JADE;
            d.box(0,.271,1.314,.403,.533,.13,PEACOCK);
            d.box(0,.273,1.39,.137,.21+.193*cos(t*.241+i*6.618),.119,c);
        }
        turn(d,12,GOLD,.557,1.49,.634,1.437,.715,.496);
        for(int s:SIDE){
            rod(d,GOLD,.053,s*.641,.713,0,s*.641,.992,0);
            d.push(.646*s,1.074,0).yaw(PI*.5*s).scale(.916);
            BrassWing.bird(d,s<0?PLUM:JADE,t+s*3,.118+.491*pow(max(0,cos(t*.114)),3),true,detail);
            d.pop();
        }
        d.pop();d.pop();
        d.push(0,0,0).yaw(PI*.5);
        pressKey(d,Bench.SONG,t,active,progress>0);
        d.pop();
        // A pendulum escapement hangs below the crown. The flock
        // describes a double spiral inside and above the curved eaves.
        for(int k=0;k<2;k++){
            d.push(-3,8.516+.351*k,0).yaw(t*.025+k*PI*.481).tip(.31*cos(t*.057+k*PI)+PI*.5);
            halo(d,2.311-.574*k,.156,detail>0?27:12);
            d.pop();
        }
        d.push(-3,8.541,0).yaw(PI*.5+.55*cos(t*.024)).scale(2.256);
        BrassWing.bird(d,JADE,t,.493+.383*cos(t*.035),true,detail);
        d.pop();
        for(int i=0;i<(detail==0?3:7);i++){
            double a=i*2.394+t*.024,r=7.661+.58*sin(i+t*.044);
            double y=8.837+2.83*cos(a*.732+i)+1.239*sin(t*.047+i);
            d.push(-3+r*cos(a),y,r*sin(a)).yaw(-a).lean(.38*cos(a*2)+.23)
                .tip(.12*cos(i+t*.061)).scale(.822+i*.062);
            flight(d,i%2==0?GOLD:JADE,t+i*9);
            d.pop();
        }
        for(int s:SIDE)for(int j:SIDE){
            d.push(-3+s*4.913,7.726,j*2.079);
            for(int k=0;k<(detail==0?3:7);k++){
                double dx=1.917*sin(k*.321);
                rod(d,k%2==0?BRASS:CANDLE,.048,-s*.159*k,-k*.161,0,
                    -s*dx,-1.943-1.237*sin(k*.361),j*.369*k);
            }
            d.pop();
        }
    }
    static void bench(FairPaint d,Bench b,double t,int detail,TwinBook book){
        boolean due=book.next()==b;
        switch(b){
            case SONG->music(d,t,detail,due,book.step());
            case HEAT->air(d,t,detail,due,book.step());
            case HAMMER->hammer(d,t,detail,due,book.step());
            case BATH->bath(d,t,detail,due,book.step(),book.blow());
        }
        if(due){
            d.push(0,0,0).yaw(b==Bench.SONG?PI*.5:0);
            for(int i=0;i<5;i++){
                double q=i*PI*.4+t*.066;
                glow(d);
                glint(d,.72*cos(q),1.513+.772*sin(q),.807,.056+.027*cos(t*.143+q),CANDLE);
            }
            d.pop();
        }
    }
}
