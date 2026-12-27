package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.SupperWare.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.GardenShade;
import dev.wildercord.world.sites.oathhold.GardenStreet;
import dev.wildercord.world.sites.oathhold.SeedBed;
import dev.wildercord.world.sites.oathhold.SeedBook;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import dev.wildercord.world.sites.oathhold.Playbill;
import net.minecraft.util.Mth;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** A garden has a fixed geography and a private season. A traveller
 * can bring one cutting out into the world for everyone else to see. */
final class GardenView {
    private GardenView(){}
    static void submit(LevelRenderContext c,Minecraft mc,BlockPos home,Identifier mat){
        var eye=c.levelState().cameraRenderState;
        double x=eye.pos.x-home.getX(),z=eye.pos.z-home.getZ();
        double ring=max(abs(x),abs(z));
        if(ring<506 || ring>662)return;
        var world=mc.level;
        var chunks=world.getChunkSource();
        boolean night=Playbill.night(world.getOverworldClockTime());
        double now=world.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        long page=SeedBook.page(mc.player);
        long event=SeedBook.time(mc.player);
        for(var f:SeedBed.ALL){
            var pot=f.pot(home);
            var well=f.well(home);
            double x0=home.getX()+f.cx()+.5,z0=home.getZ()+f.cz()+.5,y=home.getY();
            double r=eye.pos.distanceToSqr(x0,y+5,z0);
            if(r>66*66 || !eye.cullFrustum.isVisible(new AABB(x0-19,y+1,z0-19,x0+19,y+14,z0+19)))continue;
            boolean table=chunks.hasChunk(pot.getX()>>4,pot.getZ()>>4)
                && world.getBlockState(pot).is(Blocks.GOLD_BLOCK)
                && world.getBlockState(pot.above()).is(Blocks.FLOWER_POT);
            boolean pump=chunks.hasChunk(well.getX()>>4,well.getZ()>>4)
                && world.getBlockState(well).is(Blocks.WATER_CAULDRON);
            if(!table && !pump)continue;
            var a=f.street();
            int state=SeedBook.state(page,a);
            double age=(event&15)==a.index()+1?now-(event>>>4):300;
            var stack=c.poseStack();
            stack.pushPose();
            stack.translate(x0-eye.pos.x,y-eye.pos.y,z0-eye.pos.z);
            c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                d.stallLight(night);
                d.push(0,0,0).yaw(-toRadians(f.yaw()));
                garden(d,f,table,pump,state,SeedBook.water(page,a),age,now,r<24*24?2:r<39*39?1:0,night);
                d.pop();
            });
            stack.popPose();
        }
    }
    static void garden(FairPaint d,SeedBed f,boolean table,boolean pump,int state,boolean water,double age,
                       double t,int detail,boolean night){
        var a=f.street();
        boolean open=SeedBook.bloom(state);
        boolean wet=SeedBook.wet(state);
        boolean roots=SeedBook.roots(state);
        int tint=CanalFlower.petal(a,wet);
        double wind=.052*cos(.061*t+.624*f.id());
        // A moving stream beneath the copper lip identifies the tap.
        if(pump && detail>0){
            d.push(-9,2,-4);
            for(int i=0;i<7;i++){
                double q=(i+t*.19)%7/7;
                d.box(.023*sin(t*.15+i),1-1.177*q,.061*cos(i),.105,.214,.089,
                    i%2==0?0x4badda:0x84eeff);
            }
            turn(d,9,0x408bea,-.287,.348,-.254,.389,-.241,0);
            if(state!=0 && !water && !roots){
                glow(d);
                d.push(0,.71+.087*cos(t*.094),.57).lean(.12*sin(t*.12));
                oval(d,0x39dcef,0,0,0,.152,.186,.143,6);
                turn(d,6,0x99feff,.068,.136,.348,0);
                d.pop();
                d.stallLight(night);
            }
            d.pop();
        }
        if(!table)return;
        if(!roots && detail>0){
            d.push(9,2.661,4).lean(wind);
            if(water){
                glow(d);
                oval(d,CANDLE,0,.237+.097*sin(t*.13),0,.108,.189,.118,6);
                d.stallLight(night);
            }
            // Two pressed flowers hang under the eave before sowing.
            for(int s:SIDE){
                d.push(1.374*s,1.39,.03).lean(wind*s).tip(-1.11).scale(.587);
                CanalFlower.head(d,a,s<0,t,0);
                d.pop();
                rod(d,GOLD,.055,1.374*s,1.397,0,1.374*s,4.34,0);
            }
            d.pop();
        }
        if(!roots)return;
        // Stem rises before the sepals open. At the end of the
        // street even the garlands over the crossing catch the colour.
        double born=step(age,.1,20);
        double bloom=open?step(age,14,49):0;
        d.push(9,2.319,4).lean(wind).scale(.062+.938*born);
        double h=.511+bloom*.887;
        CanalFlower.stalk(d,t,h,detail);
        d.push(0,h,0).tip(-.457+wind);
        if(!open || bloom<.265)oval(d,tint,0,.034,0,.121,.202,.123,6);
        if(open && bloom>.05){
            d.scale(.066+1.216*bloom).yaw(.182*sin(t*.061));
            glow(d);
            CanalFlower.head(d,a,wet,t,detail);
            d.stallLight(night);
        }
        d.pop();d.pop();
        if(!open || age<10)return;
        boolean arch=f.row()==0 || f.row()==a.length()-1 || f.row()%3==1;
        double eave=!arch?4.7:f.row()==0 || f.row()==a.length()-1?10.643:7.641;
        for(int s:SIDE)for(int k:SIDE){
            double scale=step(age,13+7*s,55+7*k);
            if(scale<.03)continue;
            d.push(3*s,eave,4.439*k).lean(wind*k).yaw(k<0?0:PI).tip(1.97).scale(.811*scale);
            CanalFlower.head(d,a,wet,t+8*k,0);
            d.pop();
        }
        if(detail>0){
            for(int j=0;j<(detail>1?26:12);j++){
                double phase=(t*.013+j*.618)%1;
                double x=4.72*sin(j*2.387)+1.424*sin(phase*2*PI+j);
                d.push(x,eave*(1-phase)+.14,3.78*cos(j*.341+phase*2.673)).lean(t*.065+j).tip(t*.107-j);
                d.box(0,0,0,.094,.036,.147,j%2==0?tint:brighten(tint,116));
                d.pop();
            }
        }
    }

    static void shade(LevelRenderContext c,Minecraft mc,Identifier mat){
        var eye=c.levelState().cameraRenderState;
        float f=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        double now=mc.level.getGameTime()+f;
        for(var p:mc.level.players()){
            long active=GardenShade.active(p);
            int stem=GardenShade.stem(p);
            if((stem==0 && active==0) || p.isInvisible() || p.isSpectator() || !p.isAlive() || p.isSleeping())continue;
            var pos=p.getPosition(f);
            double dist=eye.pos.distanceToSqr(pos);
            if(dist>40*40 || !eye.cullFrustum.isVisible(p.getBoundingBox().inflate(active==0?1:4)))continue;
            boolean pilot=mc.getCameraEntity()==p && eye.isFirstPerson;
            if((pilot || p.isPassenger()) && active==0)continue;
            double yaw=toRadians(-Mth.rotLerp(f,p.yBodyRotO,p.yBodyRot));
            var stack=c.poseStack();
            stack.pushPose();
            var v=pos.subtract(eye.pos);
            stack.translate(v.x,v.y,v.z);
            boolean cloak=p.isCrouching(),mount=p.isPassenger();
            c.submitNodeCollector().order(2).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                var a=GardenShade.street(stem);
                if(!pilot && !mount && a!=null){
                    d.push(0,0,0).yaw(yaw);
                    d.push(.449,(cloak?1.242:1.518)+.016*sin(now*.16),.037).lean(-.467).tip(.869).scale(.365);
                    CanalFlower.stalk(d,now,.40,0);
                    d.push(0,.39,0);
                    CanalFlower.head(d,a,GardenShade.rain(stem),now,0);
                    d.pop();d.pop();d.pop();
                }
                if(active!=0)canopy(d,active,now,pilot,dist<17*17);
            });
            stack.popPose();
        }
    }
    static void canopy(FairPaint d,long active,double t,boolean first,boolean fine){
        double age=t-GardenShade.started(active);
        int k=GardenShade.colour(active);
        var a=GardenShade.street(k);
        int end=GardenShade.beats(active)*20;
        if(age<=0 || age>end || a==null)return;
        boolean wet=GardenShade.rain(k);
        int tint=CanalFlower.petal(a,wet);
        double lift=span(age,0,19,end-18,end);
        if(lift<.01)return;
        double beat=(1-cos(age*.1*PI))*.5;
        double w=lift*(wet?1.43:1.719)+beat*.137;
        // Above the owner's eyeline. The flying petals briefly mark
        // the actual reach of the next heal without a target disc.
        d.push(0,3.52+.236*beat,0).scale(w).yaw(t*.027);
        for(int i=0;i<8;i++){
            d.push(0,0,0).yaw(i*PI/4).tip(.306+.068*beat);
            rod(d,0x2a9564,.077,0,0,0,0,0,1.319);
            d.push(0,0,1.17).tip(2.336).scale(.59);
            CanalFlower.head(d,a,wet,t+i*6,0);
            d.pop();d.pop();
        }
        d.push(0,.037,0).scale(1.229).tip(PI);
        CanalFlower.head(d,a,wet,t,fine?1:0);
        d.pop();d.pop();
        for(int i=0;i<(fine?48:24);i++){
            double phase=(i*.391+t*.021)%1;
            double r=i%3==0?wet?4:7:1.181+2.331*phase;
            double h=i%3==0?.004+.211*beat:(3.614-3.812*phase);
            d.push(0,0,0).yaw(2.39996*i+t*.037);
            d.push(0,h,r).scale(lift).tip(i+t*.131).lean(i*13+t*.169);
            d.box(0,0,0,.129,.039,.201,i%4==0?0xffe967:tint);
            d.pop();d.pop();
        }
    }
}
