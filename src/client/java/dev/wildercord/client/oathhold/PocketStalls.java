package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static java.lang.Math.*;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import dev.wildercord.world.sites.oathhold.Playbill;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

import dev.wildercord.world.sites.oathhold.PocketMarket;

/** One minute, one table. A little counter unfolds from the page.
 * The shutters open before the roof lifts and the counter turns.
 * Customers stand on either side. There is no display inventory. */
final class PocketStalls {
    private PocketStalls(){}
    private static final int WOOD=0x672336,PAPER=0xffebae,MARINE=0x183868,RED=0xb41134;
    static void submit(LevelRenderContext c,Minecraft mc,Identifier mat){
        var eye=c.levelState().cameraRenderState;
        var world=mc.level;
        long now=world.getGameTime();
        double tick=now+(double)mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        for(var p:world.players()){
            var f=PocketMarket.model(p,now);
            if(f==null)continue;
            var a=f.at();
            double r=eye.pos.distanceToSqr(a.getX()+.5,a.getY()+1.24,a.getZ()+.5);
            if(r>32*32 || !world.getChunkSource().hasChunk(a.getX()>>4,a.getZ()>>4)
                    || !world.getBlockState(a).is(Blocks.CRAFTING_TABLE) || !world.getBlockState(a.above()).isAir()
                    || !eye.cullFrustum.isVisible(new AABB(a).inflate(.21,1.27,.21)))continue;
            var stack=c.poseStack();
            stack.pushPose();
            stack.translate(a.getX()+.5-eye.pos.x,a.getY()+1.002-eye.pos.y,a.getZ()+.5-eye.pos.z);
            c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                d.stallLight(Playbill.night(world.getOverworldClockTime()));
                stand(d,f,tick-f.start(),r<10*10?2:r<20*20?1:0);
            });
            stack.popPose();
        }
    }
    private static double ease(double u){
        u=clamp(u,0.,1.);
        return u*u*(3-2*u);
    }
    static void stand(FairPaint d,PocketMarket.Stall f,double t,int k){
        double now=min(t,1200-t);
        double paper=ease(now/8),lift=ease((now-5)/13),roof=ease((now-13)/11);
        int ink=Handcart.cloth(f.shop()),flag=f.colour()==1?JADE:CORAL;
        int e=f.trim()%2==0?MARINE:RED;
        d.preserveFaces();
        d.push(0,.008,0).yaw(-f.face()*PI/2).scale(1,.871,1);
        d.box(0,.009,0,.513,.019,.786,PAPER);
        for(int s:SIDE){
            d.push(.246*s,.018,0).lean(PI*(1-paper)*.961*s);
            d.box(.119*s,.0045,0,.241,.019,.786,PAPER);
            d.box(.196*s,.017,0,.022,.007,.789,e);
            d.pop();
        }
        if(lift>.008){
            d.push(0,.032,0).scale(1,lift,1);
            d.box(0,.041,0,.854,.077,.713,WOOD);
            d.box(0,.077,0,.802,.023,.726,HONEY);
            d.box(0,.113,0,.772,.065,.704,e);
            d.box(0,.139,0,.798,.024,.724,ink);
            for(int s:SIDE){
                for(int side:SIDE){
                    d.box(.366*s,.426,side*.297,.039,.614,.04,WOOD);
                    d.box(.366*s,.233,side*.297,.051,.178,.052,BRASS);
                    d.box(.366*s,.661,side*.297,.06,.083,.062,HONEY);
                }
                d.box(0,.674,.302*s,.731,.03,.042,BRASS);
                for(int i=0;i<f.rank();i++){
                    d.push(.107*(i+.5-f.rank()*.5),.096,.372*s).lean(PI/4);
                    d.box(0,0,0,.059,.059,.023,i==1?flag:HONEY);
                    d.pop();
                }
            }
            // Four different roof constructions. Each trade cuts a
            // different number of folds and ties under its own sign.
            if(roof>.015){
                d.push(0,.708,0).scale(1,roof,1);
                canopy(d,f.shop(),ink,e,flag,t,k);
                d.pop();
            }
            turn(d,12,BRASS,.158,.262,.182,.28,.207,.259,.207,0);
            double angle=t*.048;
            d.push(0,.214,0).yaw(angle);
            d.push(0,0,0).scale(.435);
            Goods.sample(d,f.shop(),ink,t,2,k>0);
            d.pop();
            if(k>0)for(int j=0;j<6;j++){
                d.push(0,0,0).yaw(j*PI/3);
                d.box(.237,.006,0,.027,.017,.036,j%2==0?PAPER:flag);
                d.pop();
            }
            d.pop();
            d.pop();
        }
        d.pop();
    }
    private static void canopy(FairPaint d,int n,int ink,int e,int flag,double t,int k){
        int ward=n/4,pleats=3+(n%4);
        double w=.943/pleats;
        for(int s:SIDE){
            for(int i=0;i<pleats;i++){
                double x=-.4715+w*(i+.5);
                int dye=(i&1)==0?ink:ward==3?PAPER:e;
                double a=ward==0?.197:ward==1?.114:ward==2?.211:.176;
                double h=ward==2?.075*pow(2*x,2):ward==3?.03*sin(t*.147+i):0;
                beam(d,dye,w+.001,.036,x,a,0,x,h,.389*s);
                d.box(x,h-.024,.387*s,w,.037,.047,BRASS);
                double len=ward==0?.045+.028*(i%2):ward==3?.061:.018;
                d.box(x,h-.039-len*.5,.391*s,w*.917,len,.031,dye);
                if(ward==1){
                    d.box(x,.099,.129*s,w*.633,.097,.057,dye);
                    d.box(x,.152,.129*s,w*.691,.017,.062,HONEY);
                }
            }
            if(ward==2){
                d.box(.432*s,.133,0,.048,.239,.852,e);
                rod(d,HONEY,.038,.429*s,.186,.35,.429*s,.25,.435);
                rod(d,HONEY,.038,.429*s,.186,-.35,.429*s,.25,-.435);
            }
            if(k>0){
                // The two silk pendants swing on separate hinges.
                d.push(.409*s,-.011,.341*s).lean(.159*sin(t*.143+s));
                turn(d,7,flag,-.115,.018,-.064,.057,-.017,.043,0,.024);
                tassel(d,HONEY,0,-.115,0,.091,.035*sin(t*.187));
                d.pop();
            }
        }
        d.box(0,ward==1?.111:.206,0,.974,.032,.058,HONEY);
        double h=ward==1?.139:.23;
        d.push(0,h+.059,0).yaw(.26*sin(t*.094)).lean(PI*.25);
        d.box(0,0,0,.117,.117,.058,e);
        d.box(0,0,0,.084,.084,.064,flag);
        d.pop();
    }
}
