package dev.wildercord.client.oathhold;

import dev.wildercord.Wildercord;
import dev.wildercord.world.sites.oathhold.Nosebag;
import dev.wildercord.world.sites.oathhold.Playbill;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;

/** The coach rests on the timber deck. The four rotating rims turn around
 * the same four pins a visitor can touch. The food plates belong to the
 * individual stable card, visible from a few stalls down the line. */
public final class CupCoach {
    private CupCoach(){}
    private static final Identifier WHITE=Wildercord.id("textures/entity/aura/haze.png");
    private static final int ROYAL=0x294db9,WINE=0x8b1939,RED=0xea3246,SNOW=0xfff4d1,
        DEEP=0x151542,GREEN=0x199b67,BRONZE=0x9d5024,GLOW=0xffffbf,GRAPHITE=0x27233a,HONEY=0xfeaa37;
    private static final int[] SIDES={-1,1};
    private static final int[] PAINT={RED,GREEN,SNOW,ROYAL};

    public static void submit(LevelRenderContext context){
        var mc=Minecraft.getInstance();
        var level=mc.level;
        if(mc.player==null || level==null || level.dimension()!=Level.OVERWORLD)return;
        var play=Playbill.watching(mc.player);
        if(play==null)return;
        var camera=context.levelState().cameraRenderState;
        Vec3 eye=camera.pos;
        var center=play.origin().offset(-696,1,65);
        double x=center.getX()+.5,y=center.getY(),z=center.getZ()+.5;
        var north=play.origin().offset(-715,1,-83);
        var south=play.origin().offset(-717,1,62);
        boolean stables=eye.distanceToSqr(x+10,y+5,z-147)<11664 &&
            camera.cullFrustum.isVisible(new AABB(x-25,y,z-155,x+44,y+13,z-133))
            && level.hasChunkAt(north) && level.getBlockState(north).is(Blocks.GILDED_BLACKSTONE);
        boolean coach=eye.distanceToSqr(x+6,y+4,z+5)<11664 &&
            camera.cullFrustum.isVisible(new AABB(x-23,y,z-12,x+53,y+14,z+34))
            && level.hasChunkAt(south) && level.getBlockState(south).is(Blocks.GILDED_BLACKSTONE);
        if(!stables && !coach)return;
        double age=(level.getGameTime()%14400+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false));
        int book=Nosebag.book(mc.player);
        long turn=Nosebag.turn(mc.player);
        double elapsed=level.getGameTime()-(turn>>3)+age%1;
        boolean night=Playbill.night(level.getOverworldClockTime());
        var stack=context.poseStack();
        stack.pushPose();
        stack.translate(x-eye.x,y-eye.y,z-eye.z);
        context.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(WHITE),(pose,out)->{
            var d=new FairPaint(pose,out);
            d.stallLight(night);
            if(stables)stable(d,book,age);
            if(coach){
                carriage(d,book,(int)(turn&7)-1,elapsed,age);
                market(d,age);
            }
        });
        stack.popPose();
    }

    private static void wheel(FairPaint d,double angle,int paint,boolean set){
        d.push(0,0,0).lean(angle);
        d.push(0,0,0).tip(PI/2);
        turn(d,32,STEEL,-.22,1.33,-.19,1.49,.164,1.49,.228,1.383);
        turn(d,32,BRONZE,.228,1.385,.261,1.264,.151,1.201,-.164,1.201,-.22,1.33);
        rim(d,.227,1.411,.084,.055,GOLD,32);
        rim(d,.242,1.259,.074,.06,CANDLE,32);
        d.pop();
        for(int j=0;j<12;j++){
            d.push(0,0,0).lean(j*PI/6);
            d.box(0,.874,.05,.14,.934,.18,BRONZE);
            d.box(0,.863,.154,.077,.819,.123,GOLD);
            d.box(0,1.204,.161,.198,.179,.181,COPPER);
            d.box(0,1.345,.291,.081,.081,.066,set?GLOW:GOLD);
            d.pop();
        }
        d.push(0,0,0).tip(PI/2);
        turn(d,16,OXIDE,-.26,.443,.238,.465,.303,.418);
        turn(d,16,GOLD,.302,.419,.39,.35,.371,.317);
        turn(d,16,paint,.37,.319,.425,.266,.46,.15,.48,0);
        d.pop();
        d.push(0,0,.446).lean(PI/4);
        d.box(0,0,0,.224,.224,.126,set?GLOW:STEEL);
        d.pop();
        d.pop();
    }

    private static void cup(FairPaint d){
        turn(d,24,BRONZE,0,1.12,.15,1.19,.24,1,.47,.73);
        turn(d,24,GOLD,.47,.73,.52,.63,.678,.613,.92,.264,1.31,.223,1.48,.458,
            1.56,.396,1.74,.68,1.89,.986,2.21,1.31,2.71,1.462,3.11,1.427,3.29,1.58);
        turn(d,24,RUSSET,3.29,1.58,3.29,1.38,3.13,1.27,2.803,1.26,2.49,.912,2.22,.263,2.16,0);
        rim(d,.63,.61,.132,.087,CANDLE,24);
        rim(d,2.81,1.49,.191,.066,CANDLE,24);
        rim(d,3.304,1.638,.136,.092,CANDLE,24);
        for(int i=0;i<16;i++){
            d.push(0,0,0).yaw(i*PI/8);
            d.push(0,2.578,1.433).lean(PI/4);
            d.box(0,0,0,.199,.199,.081,i%2==0?RED:CANDLE);
            d.pop();
            d.box(0,3.008,1.458,.081,.19,.086,SNOW);
            d.pop();
        }
        for(int s:SIDES){
            d.push(s*1.534,2.473,0).lean(-.483*s).tip(PI/2);
            turn(d,20,GOLD,-.121,.726,.121,.729,.126,.576,-.117,.554,-.121,.726);
            rim(d,.093,.748,.083,.059,CANDLE,20);
            d.pop();
            d.box(s*1.86,3.268,0,.437,.128,.282,GOLD);
            d.box(s*1.98,3.36,0,.124,.199,.124,SNOW);
        }
    }

    private static void carriage(FairPaint d,int book,int last,double elapsed,double age){
        // Panels catch a highlight at the bevels. Stop the door mouldings
        // short of the recessed windows and of the four swinging handles.
        d.box(0,1.56,0,7.129,1.065,3.131,DARK);
        d.box(0,2.972,0,5.77,2.159,3.264,DEEP);
        d.box(0,2.301,0,6.546,.287,3.579,RUSSET);
        d.box(0,2.45,0,6.64,.123,3.608,GOLD);
        for(int i=0;i<=4;i++){
            d.box(0,4.124+i*.214,0,6.861-i*.45,.225,3.953-i*.249,i==0?GOLD:i==1?CANDLE:ROYAL);
        }
        d.box(0,5.064,0,5.249,.177,3.106,GOLD);
        d.box(0,5.225,0,4.106,.176,2.641,BRONZE);
        // A deep plinth encases the solid carrier below the trophy.
        d.box(0,6.037,0,1.53,1.94,1.54,ROYAL);
        d.box(0,6.67,0,1.85,.192,1.844,GOLD);
        d.push(0,6.806,0);
        cup(d);
        d.pop();
        for(int s:SIDES){
            d.push(0,0,0).yaw(s>0?0:PI);
            d.box(0,1.39,1.585,7.26,.247,.185,GOLD);
            d.box(0,1.103,1.68,2.931,.186,.543,RUSSET);
            d.box(0,.516,1.934,2.235,.171,.821,BRONZE);
            for(int k:SIDES){
                d.box(k, .76,1.866,.118,.637,.169,GOLD);
                d.box(k*2.807,3.319,1.663,.122,1.731,.228,CANDLE);
                d.box(k*1.892,3.327,1.649,1.613,1.574,.097,WINE);
                d.box(k*1.854,3.735,1.713,1.29,.445,.083,HONEY);
                for(int j=-1;j<=1;j++)d.box(k*1.854+.43*j,3.75,1.802,.062,.583,.078,GOLD);
                d.push(k*2.499,3.041,1.72).lean(-.46*k);
                d.box(0,0,0,.09,1.217,.086,GOLD);
                d.pop();
                d.push(k*3.161,3.491,1.57);
                d.box(0,0,0,.428,.882,.428,COPPER);
                d.box(0,0,0,.449,.677,.449,GLOW);
                d.box(0,.504,0,.561,.196,.561,GOLD);
                d.box(0,.68,0,.174,.31,.174,CANDLE);
                d.pop();
                d.push(k*3.1,4.79,1.49);
                d.box(0,0,0,.15,1.042,.15,BRONZE);
                d.box(0,.571,0,.35,.35,.35,GOLD);
                tail(d,k>0?ROYAL:RED,age*.15+s);
                d.pop();
            }
            d.box(0,2.86,1.687,1.991,2.343,.173,GOLD);
            d.box(0,2.953,1.792,1.781,2.126,.087,ROYAL);
            d.push(0,2.961,1.892);
            sun(d,.815,10);
            d.pop();
            d.push(0,5.956,.812);
            sun(d,.647,7);
            d.pop();
            d.push(0,0,0).yaw(PI/2);
            d.box(0,3.053,2.943,3.364,1.985,.138,WINE);
            d.push(0,3.08,3.03);
            laurel(d,.87);
            d.pop();
            d.pop();
            d.pop();
        }
        int pins=Nosebag.wheels(book);
        for(int i=0;i<4;i++){
            int k=(i&1)==0?-1:1,s=i==0 || i==3?-1:1;
            d.push(3*k,1.5,2.779*s).yaw(s==1?0:PI);
            double phase=(i==last || pins==4 && last>=0)?step(elapsed,0,36):0;
            wheel(d,2*PI*phase,PAINT[i],pins>i);
            d.pop();
        }
    }

    private static void tail(FairPaint d,int color,double t){
        var top=d.pos(0,.4,0);
        var edge=d.pos(0,-.12,0);
        for(int i=1;i<=9;i++){
            double s=i/9.,x=i*.139,y=.4-.14*s+.12*s*sin(t-s*3),z=.216*s*sin(t-s*7);
            var a=d.pos(x,y,z);
            var b=d.pos(x,y-.52*(1-s*s),z);
            d.panel(top,edge,b,a,color);
            d.panel(top,a,b,edge,tone(color,221));
            top=a;
            edge=b;
        }
    }
    private static void laurel(FairPaint d,double scale){
        d.push(0,0,0).scale(scale);
        for(int s:SIDES)for(int i=0;i<11;i++){
            double a=s*(i*.224+.08);
            d.push(0,0,0).lean(a);
            d.box(0,-.74,0,.223,.071,.067,GOLD);
            d.push(0,-.72,.041).lean(s*.694);
            d.box(.031*s,.137,.029,.116,.298,.076,i%2==0?CANDLE:GOLD);
            d.box(-.119*s,-.141,0,.136,.281,.073,i%2!=0?CANDLE:GOLD);
            d.pop();d.pop();
        }
        d.push(0,-.83,.087).lean(PI/4);
        d.box(0,0,0,.24,.24,.063,SNOW);
        d.pop();d.pop();
    }
    private static final String[] MARE={
        "      2   2  ",
        "    2222 22  ",
        "   233333322 ",
        "  2231313332 ",
        " 23333133112 ",
        "  3311133332 ",
        "  1113223322 ",
        " 11332222 12 ",
        " 33222  1112 ",
        " 2 2    1111 ",
        "        1222 ",
        "      1222   ",
        "    1222     "
    };
    private static void charger(FairPaint d,int coat){
        for(int y=0;y<MARE.length;y++){
            var row=MARE[y];
            for(int i=0;i<row.length();){
                char m=row.charAt(i);
                int j=i+1;
                while(j<row.length() && row.charAt(j)==m)j++;
                if(m!=' ')d.box((13-i-j)*.084,1.032-y*.167,m=='3'?.041:0,
                    (j-i)*.168,.173,.129,m=='1'?BRONZE:m=='2'?GOLD:coat);
                i=j;
            }
        }
        d.box(-.384,.502,.126,.161,.104,.067,GRAPHITE);
    }
    private static void stable(FairPaint d,int book,double age){
        for(int i=0;i<8;i++){
            int x=-16+7*i;
            d.push(x+.5,7.34,-145.434);
            d.box(0,0,0,4.61,3.89,.069,WINE);
            for(int s:SIDES){
                d.box(s*2.29,0,.042,.111,4,.07,CANDLE);
                d.box(0,1.901*s,.042,4.64,.104,.07,GOLD);
            }
            if(i%2==0){
                d.push(0,.155,.09).scale(1.341);
                charger(d,SNOW);
                d.pop();
            }else{
                laurel(d,1.587);
                d.push(0,.277,.132);
                sun(d,.79,6);
                d.pop();
            }
            d.pop();
            d.push(x-2,1,-147);
            turn(d,12,RUSSET,0,.307,.419,.47,.537,.464,.528,.361,.067,.224);
            rim(d,.443,.489,.104,.06,GOLD,12);
            if((book&1<<i)!=0){
                for(int j=0;j<5;j++){
                    double a=j*PI*.4;
                    d.push(.244*sin(a),.507+(j%2)*.04,.23*cos(a)).lean(.17*j);
                    d.box(0,0,0,.23,.192,.212,i==1 || i==6?RED:i==0 || i==3?SNOW:i==4?GOLD:HONEY);
                    d.pop();
                }
            }
            d.pop();
            if(i%2==0){
                d.push(x+4,14.29,-142.46);
                tail(d,i==4?ROYAL:RED,age*.13+i);
                d.pop();
            }
        }
    }

    private static void helm(FairPaint d,int plume){
        turn(d,12,STEEL,0,.361,.126,.344,.331,.419,.811,.481,1.017,.401,1.174,.249,1.22,0);
        rim(d,.113,.41,.129,.073,GOLD,12);
        rim(d,.839,.492,.14,.057,CANDLE,12);
        d.box(0,.51,.442,.73,.491,.11,BRONZE);
        for(int i=-2;i<=2;i++)d.box(.127*i,.458,.507,.078,.266,.084,GOLD);
        d.box(0,.921,.465,.124,.491,.063,GOLD);
        for(int i=0;i<=8;i++)d.box(0,1.3+.382*sin(i*.43),.21-i*.14,.132,.241,.249,i<5?plume:tone(plume,193));
    }

    private static void market(FairPaint d,double age){
        for(int i=0;i<3;i++){
            d.push(-16+14*i,1,19).yaw(PI);
            for(int k=-1;k<=1;k++){
                d.push(k*1.43,0,0).yaw(k*-.29);
                if(i==0)helm(d,PAINT[k+1]);
                else if(i==1){
                    turn(d,12,OXIDE,0,.382,.129,.508,.155,0);
                    for(int n=0;n<6;n++)d.box(.29*cos(n*PI/3),.269,.29*sin(n*PI/3),.241,.216,.22,k>=0?RED:GREEN);
                    d.box(0,.404,0,.27,.227,.29,k==1?RED:GREEN);
                }else {
                    d.push(0,0,0).scale(.282);
                    cup(d);
                    d.pop();
                }
                d.pop();
            }
            d.pop();
        }
        for(int s:SIDES){
            d.push(34+7*s,6.89,15.414).yaw(PI);
            charger(d,s<0?SNOW:0x1f172e);
            d.pop();
            d.push(34+7*s,10.97,15.61);
            tail(d,s<0?RED:ROYAL,age*.164);
            d.pop();
            d.push(-12.12,1.59,s*4-2).yaw(PI/2);
            wheel(d,s*.11,GOLD,false);
            d.pop();
        }
    }
}
