package dev.wildercord.client.oathhold;

import com.mojang.math.Axis;
import dev.wildercord.Wildercord;
import dev.wildercord.client.compat.RenderCompat;
import dev.wildercord.world.sites.oathhold.FeastLantern;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;

/** A light on a crook, two dishes and a place on the road. There are
 * no blocks to break or collect when it folds away. */
final class Firelight {
    private Firelight(){}
    private static final Identifier MAT=Wildercord.id("textures/entity/aura/haze.png");
    private static final int BLUE=0x2034aa,SILK=0x3065ff,INK=0x0d123f,
        WINE=0x76172b,RUBY=0xdd1729,PEARL=0xfff9d5,TEAL=0x2ae4ce;
    private static final int[] FOOD={0xefb556,0xf97432,0x874623,0xebb5e4,0x85ca3f,0x83daf2,0xe27920};
    private static final int[] SIDES={-1,1};

    static void submit(LevelRenderContext context,Minecraft mc){
        var cam=context.levelState().cameraRenderState;
        double time=mc.level.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        for(var host:mc.level.players()){
            var table=FeastLantern.visit(host);
            if(table==null || host.isInvisibleTo(mc.player))continue;
            var at=table.fire();
            double t=time-table.time();
            if(t<0 || t>=FeastLantern.FADE || !at.closerToCenterThan(cam.pos,45)
                    || !cam.cullFrustum.isVisible(new AABB(at).inflate(2,3,2)))continue;
            var stack=context.poseStack();
            stack.pushPose();
            stack.translate(at.getX()+.5-cam.pos.x,at.getY()-cam.pos.y,at.getZ()+.5-cam.pos.z);
            RenderCompat.rotateDegrees(stack,Axis.YP,-table.quarter()*90F);
            double f=span(t,0,12,FeastLantern.FADE-18,FeastLantern.FADE);
            float size=(float)max(.001,f);
            stack.scale(size,size,size);
            var friend=table.guest();
            var bite=Guests.invite(context,friend.friend,-.16,.029,-.813,9,t,true);
            int food=FOOD[friend.outing.ordinal()%FOOD.length];
            context.submitNodeCollector().order(0).submitCustomGeometry(stack,RenderTypes.entityCutout(MAT),(p,b)->
                supper(new FairPaint(p,b),t,food,bite));
            stack.popPose();
        }
    }

    private static void supper(FairPaint d,double t,int food,org.joml.Vector3f bite){
        if(bite!=null){
            double r=.107*span(t,105,111,142,153);
            oval(d,food,bite.x,bite.y,bite.z,r,r*.674,r*.863,9);
        }
        d.box(0,.013,0,2.811,.026,2.783,WINE);
        d.box(-.004,.031,.019,2.743,.017,2.611,DARK);
        d.box(-.004,.044,.019,2.529,.011,2.447,BLUE);
        for(int s:SIDES){
            d.box(s*1.294,.046,0,.041,.011,2.63,GOLD);
            for(int i=-7;i<=7;i++){
                double x=i*.169;
                d.box(x,.048,s*1.219,.092,.013,.057,CANDLE);
                d.box(x,.031,s*1.408,.069,.021,.151,i%2==0?GOLD:RUBY);
            }
        }
        // Low folding table. The gold pear tree inlay continues across
        // the leaves. Both settings change when the meal is served.
        for(int s:SIDES){
            for(int j:SIDES)rod(d,DARK,.068,s*.829,.061,.298-j*.361,s*.829,.549,.298+j*.334);
        }
        d.box(0,.559,.27,2.03,.109,1.024,OXIDE);
        d.box(0,.617,.27,2.071,.045,1.048,GOLD);
        d.box(0,.648,.27,2.087,.071,1.051,DARK);
        d.box(.023,.689,.281,.56,.028,1.08,RUBY);
        for(int s:SIDES){
            d.box(.023+s*.236,.71,.283,.027,.016,1.051,GOLD);
            d.push(.563*s,.689,.292+.062*s);
            turn(d,14,PEARL,0,0,.018,.189,.074,.286,.093,.294,.057,0);
            boolean eaten=t>=FeastLantern.EAT;
            for(int j=0;j<(eaten?1:4);j++){
                double a=1.571*j+1.71*s;
                d.push(.108*cos(a),.138,.103*sin(a)).lean(.18*s);
                oval(d,j==3?0x80d051:food,0,0,0,.119,.071,.097,7);
                d.pop();
            }
            d.pop();
            d.push(.819*s,.683,.284-.29*s);
            turn(d,12,TEAL,0,0,.025,.081,.177,.12,.173,.084,.063,.082);
            turn(d,12,OXIDE,eaten?.063:.15,.103,eaten?.069:.151,0);
            d.pop();
            for(int i=0;i<5;i++){
                double a=(t*.017+.2*i+.13*s)%1;
                d.box(.819*s+.02*sin(15*a+i),.867+a*.449,.284-.29*s,.021,.029,.024,tone(PEARL,(int)(253-a*124)));
            }
        }
        d.push(0,.704,.313);
        turn(d,16,GOLD,0,0,.081,.163,.211,.133,.268,.081);
        turn(d,12,BLUE,.075,.173,.191,.18,.269,.081,.282,0);
        oval(d,TEAL,0,.29,0,.053,.045,.048,8);
        bend(d,CANDLE,.052,-.111,.148,0,-.21,.181,0,-.272,.284,0);
        d.pop();
        d.box(1.321,1.294,-.66,.081,2.56,.081,OXIDE);
        bend(d,GOLD,.059,1.322,2.402,-.66,1.267,2.583,-.63,.981,2.581,-.631,.89,2.517,-.63);
        d.push(.899,1.836,-.63).lean(.047*sin(t*.082)).yaw(.166*sin(.043*t)).scale(.832);
        lantern(d,t,true);
        d.pop();
        // Wicker basket with a napkin folded over its rim.
        d.push(-1.016,.06,-.63);
        turn(d,13,OXIDE,0,0,.02,.293,.491,.361,.484,0);
        for(int i=0;i<6;i++)rim(d,.064+i*.071,.32+i*.009,.053,.008,i%2==0?COPPER:GOLD,14);
        for(int i=0;i<9;i++){
            double a=i*PI/9,b=a+PI/9;
            rod(d,COPPER,.038,.34*cos(a),.47+.437*sin(a),0,.34*cos(b),.47+.437*sin(b),0);
        }
        for(int s:SIDES){
            oval(d,food,.146*s,.539,.061,.146,.109,.157,9);
            d.box(-.071,.506,.211,.291,.027,.377,PEARL);
            d.box(-.071,.403,.388,.292,.223,.034,PEARL);
            d.box(.061*s-.091,.401,.409,.026,.207,.008,RUBY);
        }
        d.pop();
    }

    static void lantern(FairPaint d,double t,boolean near){
        int n=near?12:8;
        turn(d,n,WINE,-.464,0,-.381,.183,-.293,.269,-.246,.303,-.153,.283);
        turn(d,n,0xff4f17,-.267,.271,-.162,.354,.126,.391,.282,.292,.362,.181);
        for(int j=0;j<3;j++)rim(d,j==2?.26:j==1?-.257:-.408,j==2?.31:j==1?.295:.171,.04,.009,GOLD,n);
        turn(d,n,INK,.251,.452,.297,.461,.406,.296,.512,.107,.56,0);
        turn(d,n,BLUE,.297,.464,.401,.316,.468,.196);
        rim(d,.278,.467,.036,.014,GOLD,n);
        for(int j=0;j<8;j++){
            d.push(0,0,0).yaw((j+.5)*PI/4);
            bend(d,GOLD,.021,0,-.241,.288,0,-.162,.369,0,.116,.398,0,.247,.326);
            d.box(0,.36,.392,.066,.098,.031,TEAL);
            d.pop();
        }
        // The swan profile is cut out of the gold leaf, including the
        // empty space between the beaks that forms the heart.
        for(int s:SIDES){
            d.push(0,0,0);
            oval(d,PEARL,s*.105,-.114,.367,.093,.066,.032,7);
            d.push(s*.157,-.052,.373).lean(s*.476);
            oval(d,CANDLE,0,0,0,.042,.128,.026,7);
            d.pop();
            bend(d,PEARL,.039,s*.076,-.078,.381,s*.043,-.031,.397,s*.091,.034,.403,s*.117,.091,.401,s*.098,.146,.391,s*.056,.161,.383,s*.019,.127,.392);
            d.pop();
            tassel(d,RUBY,s*.092,-.381,0,.392+.036*s,s*.143+sin(.12*t+s)*.124);
        }
        if(!near)return;
        for(int j=0;j<14;j++){
            double a=2*PI*j/14,b=a+PI/7;
            rod(d,GOLD,.032,.152*cos(a),.649+.152*sin(a),0,.152*cos(b),.649+.152*sin(b),0);
        }
        d.push(-.182,.461,.089).lean(-.264);
        oval(d,BLUE,-.117,.074,.043,.168,.107,.071,8);
        oval(d,SILK,0,.018,.067,.081,.078,.092,7);
        bend(d,SILK,.061,-.072,.012,.052,-.415,-.041,.239,-.525,-.341,.168,-.719,-.414,.132);
        d.pop();
    }
}
