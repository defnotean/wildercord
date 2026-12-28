package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.WildCamp;
import dev.wildercord.world.sites.oathhold.WildCamp.Act;
import dev.wildercord.world.sites.oathhold.SixPrints;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;

/** The impressions step out of the flames in printing order and take
 * seats. With several owners at one fire use one shared circle. The
 * local reader's favourite takes precedence for their own view. */
final class Brushfire {
    private Brushfire(){}
    static void submit(LevelRenderContext ctx,Minecraft mc,Identifier mat){
        var level=mc.level;
        var camera=ctx.levelState().cameraRenderState;
        var eye=camera.pos;
        double t=level.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        java.util.HashMap<BlockPos,SixPrints.Fire> fires=null;
        for(var player:level.players()){
            var f=SixPrints.fire(player);
            if(f==null || t<f.began() || t-f.began()>=SixPrints.VISIT || !f.at().closerToCenterThan(eye,42))continue;
            if(fires==null)fires=new java.util.HashMap<>();
            var old=fires.get(f.at());
            boolean host=old==null || player==mc.player;
            if(old!=null)f=new SixPrints.Fire(f.at(),f.company()|old.company(),host?f.choice():old.choice(),
                max(old.began(),f.began()));
            fires.put(f.at(),f);
        }
        if(fires==null)return;
        for(var f:fires.values()){
            var at=f.at();
            double x=at.getX()+.5,y=at.getY(),z=at.getZ()+.5;
            if(!camera.cullFrustum.isVisible(new AABB(x-4,y-1,z-4,x+4,y+6,z+4)) ||
                    !level.hasChunkAt(at) || !SixPrints.lit(level.getBlockState(at)))continue;
            var stack=ctx.poseStack();
            stack.pushPose();
            stack.translate(x-eye.x,y-eye.y,z-eye.z);
            int k=eye.distanceToSqr(x,y,z)<15*15?1:0;
            // A fire set into a hearth has less room than a forest clearing.
            boolean clear=true;
            var scan=new BlockPos.MutableBlockPos();
            for(int i=-2;i<=2 && clear;i++)for(int j=-2;j<=2;j++){
                if(i==0 && j==0)continue;
                scan.setWithOffset(at,i,0,j);
                if(!level.hasChunkAt(scan) || !level.getBlockState(scan).getCollisionShape(level,scan).isEmpty()){
                    clear=false;
                    break;
                }
                scan.move(0,1,0);
                if(!level.getBlockState(scan).getCollisionShape(level,scan).isEmpty()){
                    clear=false;
                    break;
                }
            }
            double scale=clear?1:.362;
            ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                d.preserveFaces();
                circle(d,f,t-f.began(),scale,k);
            });
            stack.popPose();
        }
    }
    static void circle(FairPaint d,SixPrints.Fire f,double t,double scale,int k){
        int n=Integer.bitCount(f.company()&63),i=0;
        for(var c:WildCamp.ALL){
            if((c.mark()&f.company())==0)continue;
            boolean lead=c.slot()==f.choice();
            double age=t-i*7;
            int seat=Math.floorMod(i-(Integer.bitCount(f.company()&((1<<f.choice())-1))),max(n,1));
            double arrive=step(age,0,49);
            double leave=step(t,548+i*4,604);
            double present=arrive*(1-leave);
            i++;
            if(present<.015)continue;
            double spin=2*PI*seat/n+.227-.989*(1-arrive)+leave*1.476;
            double settle=span(age,51,117,412,505);
            double call=span(age,116+seat*42,140+seat*42,152+seat*42,193+seat*42);
            double look=.17*sin(age*.098)-.83*call;
            double trot=1-settle;
            spin+=.41*span(age,52,113,404,519)+.217*sin(age*.063)*trot;
            double radius=(1.974+.132*sin(age*.083))*scale*present;
            double dy=.057+(1-scale)*1.713+(1-present)*1.173+sin(present*PI)*1.381;
            double size=(lead?.734:.489)*scale*sqrt(present);
            double r=spin+PI+look;
            double walk=age/(c==WildCamp.MOSS?56:32);
            double lift=c==WildCamp.MOTH?1.637+.312*sin(t*.181):c==WildCamp.HARE?.476*max(0,sin(walk*PI*2))*trot:0;
            var a=new Act(0,lift,0,0,walk,trot,settle*(1-call),call,false);
            d.push(radius*sin(spin),dy,radius*cos(spin)).yaw(r).scale(size);
            int glow=HearthAnimal.color(c);
            turn(d,12,LEAD,-.054,.716,-.038,.802,-.028,.801,-.017,0);
            rim(d,-.012,.788,.061,.023,lead?HONEY:glow,12);
            if(lead){
                rim(d,-.006,.704,.034,.021,glow,12);
                for(int j=0;j<6;j++){
                    double u=j*PI/3+t*.021;
                    glint(d,.969*sin(u),.241+.134*sin(3*u+t*.161),.969*cos(u),.078,HONEY);
                }
            }
            HearthAnimal.draw(d,c,age,a,k);
            d.pop();
        }
    }
}
