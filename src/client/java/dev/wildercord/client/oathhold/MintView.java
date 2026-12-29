package dev.wildercord.client.oathhold;

import dev.wildercord.Wildercord;
import dev.wildercord.world.sites.oathhold.Playbill;
import dev.wildercord.world.sites.oathhold.Daybreak;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.LaneStock.*;


/** Six brass hours, from a visitor's own record. The stamp turns and
 * falls before the markers roll across to the other side of the book. */
public final class MintView {
    private MintView(){}
    private static final int[] SIDES={-1,1};
    private static final int IVORY=0xffefd6,GREEN=0x188866,CLOVER=0x8cd72a;
    private static final Identifier TEXTURE=Wildercord.id("textures/entity/aura/haze.png");

    public static void submit(LevelRenderContext context){
        var mc=Minecraft.getInstance();
        var level=mc.level;
        if(level==null || mc.player==null || level.dimension()!=Level.OVERWORLD)return;
        var bill=Playbill.watching(mc.player);
        if(bill==null)return;
        var camera=context.levelState().cameraRenderState;
        var eye=camera.pos;
        ExchangeView.submit(context,level,bill.origin(),TEXTURE);
        var root=bill.origin().offset(0,0,578);
        if(abs(eye.z-root.getZ())>69 || abs(abs(eye.x-root.getX())-85)>56)return;
        long time=level.getGameTime();
        var part=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        double t=time%36000+part;
        boolean evening=Playbill.night(level.getOverworldClockTime());
        int pages=Daybreak.pages(mc.player);
        double struck=time-Daybreak.struck(mc.player)+part;
        if(struck<0)struck=8192;
        for(int s:SIDES){
            boolean mint=s>0;
            var mark=root.offset(mint?87:-88,13,0);
            if(!level.hasChunkAt(mark) || !level.getBlockState(mark).is(Blocks.SEA_LANTERN)
                || !camera.cullFrustum.isVisible(new AABB(mark).inflate(11,15,19)))continue;
            double x=mark.getX()+.5-eye.x,y=root.getY()-eye.y,z=mark.getZ()+.5-eye.z;
            double elapsed=struck;
            boolean present=mint && level.getBlockState(mark.below(12)).is(Blocks.GILDED_BLACKSTONE);
            var stack=context.poseStack();
            stack.pushPose();
            stack.translate(x,y,z);
            context.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(TEXTURE),(pose,ink)->{
                var d=new FairPaint(pose,ink);
                d.stallLight(evening);
                d.push(0,0,0).yaw(-PI*s/2);
                if(mint){
                    if(present)press(d,pages,elapsed,t,hypot(x,z)<17);
                }else weave(d,pages,t,hypot(x,z)<23);
                d.pop();
            });
            stack.popPose();
        }
    }

    private static void press(FairPaint d,int pages,double elapsed,double t,boolean near){
        double drop=span(elapsed,2,18,25,47);
        d.push(0,2.5,0);
        d.push(0,0,0).yaw(PI/8);
        turn(d,8,DARK,0,.453,.091,.425,.092,0);
        rim(d,.117,.414,.067,.022,GOLD,8);
        turn(d,8,WAX,.126,.418,.15,.405,.15,0);
        d.pop();
        for(int s:SIDES){
            d.box(1.934*s,.009,0,2.792,.026,.94,s==1?RED:GREEN);
            for(int j=0;j<6;j++){
                d.box((.857+.43*j)*s,.026,0,.344,.054,.654,s==1?OXIDE:0x145144);
                d.box((.857+.43*j)*s,.06,-.275,.254,.023,.036,s==1?ASH:GOLD);
                d.box((.857+.43*j)*s,.061,.273,.261,.024,.036,s==1?ASH:GOLD);
            }
            for(int v:SIDES){
                d.box(1.935*s,.036,v*.404,2.791,.086,.059,COPPER);
                d.box(1.935*s,.081,v*.398,2.82,.035,.058,CANDLE);
            }
            d.push(s*2.053,4.771,0).tip(PI/2);
            rim(d,0,.927,.291,.044,OXIDE,18);
            rim(d,.158,.869,.151,.036,GOLD,18);
            turn(d,10,COPPER,-.211,.247,.204,.247,.213,.191,.225,0);
            for(int k=0;k<12;k++){
                d.push(0,0,0).yaw(PI*k/6+s*(t*.012+drop*2.1));
                d.box(0,0,.959,.256,.215,.253,ASH);
                if(k%2==0)d.box(0,0,.478,.114,.173,.732,GOLD);
                d.pop();
            }
            d.pop();
        }
        for(int j=0;j<6;j++){
            double move=(pages&Daybreak.STAMP)!=0?step(elapsed,46+j*7,64+j*7):0;
            double jump=sin(PI*move);
            double x=(.857+.43*j)*(1-2*move);
            d.push(x,.141+jump*(.526+.114*j),.113*jump).tip(.14+jump*PI).lean(2*PI*move);
            turn(d,10,GOLD,-.047,.169,.066,.169,.077,.131,.077,0);
            rim(d,.038,.191,.052,.011,COPPER,10);
            if(near){
                d.box(0,.079,0,.195,.017,.046,WAX);
                d.box(0,.079,0,.036,.018,.197,WAX);
                d.box(0,.087,0,.079,.021,.078,IVORY);
            }
            d.pop();
        }
        d.push(0,1.637-drop*1.459,0);
        turn(d,12,STEEL,.386,.282,6.182,.282);
        for(int j=0;j<23;j++){
            d.push(0,j*.244+.626,0).tip(.116).yaw(drop*3.11);
            rim(d,0,.393,.159,.024,ASH,9);
            d.pop();
        }
        d.push(0,0,0).yaw(drop*PI*.5+.392);
        turn(d,8,COPPER,0,.464,.114,.581,.383,.583,.513,.324);
        rim(d,.116,.597,.102,.022,GOLD,8);
        rim(d,.482,.432,.079,.031,GOLD,8);
        d.pop();
        d.pop();
        if(near && drop<.59 && (pages&Daybreak.STAMP)==0){
            for(int s:SIDES){
                d.push(0,.691+.13*sin(t*.075),.015*s).yaw(s>0?0:PI);
                d.line(0,-.204,0,0,.197,0,.055,GOLD);
                d.line(0,-.201,0,-.146,-.064,0,.046,IVORY);
                d.line(0,-.201,0,.147,-.064,0,.046,IVORY);
                d.pop();
            }
        }
        d.pop();
    }

    private static void weave(FairPaint d,int pages,double t,boolean near){
        for(int i:new int[]{-13,-11,11,13}){
            double phase=(1+sin(t*.128+i*2.151))*.5;
            d.push(i,2,0);
            for(int s:SIDES){
                d.box(.439*s,.811,0,.143,1.773,.316,OXIDE);
                d.box(.438*s,1.514,0,.182,.153,.353,GOLD);
            }
            d.box(0,1.61,0,1.059,.172,.212,ASH);
            d.box(0,.161,0,.937,.184,.182,COPPER);
            int cloth=i<0?RED:GREEN;
            d.box(0,.518,.094,.777,.672,.054,cloth);
            for(int j=0;j<11;j++){
                double x=-.35+j*.07;
                double delta=(j%2==0?1:-1)*.098*(phase*2-1);
                d.line(x,.851,.086,x,1.242,delta,.015,j%3!=0?WAX:GOLD);
                d.line(x,1.242,delta,x,1.603,0,.015,IVORY);
                if(j%2==0)d.box(x,.502,.123,.04,.49,.019,j%4==0?GOLD:OXIDE);
            }
            d.push((phase-.5)*.83,.955,.072).lean(.179*cos(t*.128));
            d.box(0,0,0,.439,.093,.091,OAK);
            d.box(0,0,0,.206,.135,.129,IVORY);
            d.pop();
            if(near){
                d.box(0,.759,.134,.734,.059,.022,GOLD);
                d.box(0,.679,.134,.738,.029,.022,IVORY);
                d.box(0,.274,.134,.747,.064,.022,IVORY);
            }
            d.pop();
        }
        d.push(-5.429,2.084,2);
        if((pages&Daybreak.CONSENT)!=0){
            d.box(0,.021,0,.667,.033,.657,WAX);
            d.push(0,.039,0).scale(.761);
            d.line(-.21,.072,-.32,-.27,.072,.24,.026,GREEN);
            d.line(-.27,.072,.24,.039,.072,.254,.026,GREEN);
            d.line(.093,.072,-.33,.336,.072,.228,.031,GREEN);
            d.line(.332,.072,.228,.443,.072,-.333,.03,GREEN);
            d.pop();
        }
        for(int j=0;j<4;j++){
            d.push(.687+j*.267,0,-.267);
            int cloth=j==1?GREEN:j==2?IVORY:j==0?RED:GOLD;
            d.box(0,.189,0,.171,.377,.176,cloth);
            for(int s:SIDES)d.box(0,.187+.186*s,0,.212,.045,.219,COPPER);
            d.pop();
        }
        d.pop();
        // Bell flowers and green bows on the hanging curtains.
        for(int s:SIDES){
            d.push(s*6,8.862,3.63).tip(.056*cos(t*.059+s));
            for(int i=0;i<6;i++){
                d.push(0,-.192*i,0).lean(.167*sin(t*.057+i*.217));
                d.box(0,0,0,.159,.241,.109,GREEN);
                d.box(.071,0,.022,.071,.239,.115,CLOVER);
                d.pop();
            }
            d.push(0,-1.218,0);
            sun(d,.405,8);
            d.pop();
            d.pop();
        }
    }
}
