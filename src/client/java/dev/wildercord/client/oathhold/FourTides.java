package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;

import dev.wildercord.world.sites.oathhold.Playbill;
import dev.wildercord.world.sites.oathhold.Season;
import static dev.wildercord.world.sites.oathhold.Season.*;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** Four locks, each keyed to a real navigable cut. */
final class FourTides {
    private FourTides(){}
    static void submit(LevelRenderContext c,Minecraft mc,BlockPos home,Identifier paint){
        var eye=c.levelState().cameraRenderState.pos;
        if(abs(abs(home.getZ()-eye.z)-639)>191 || abs(home.getX()-eye.x)>258)return;
        for(var gate:PORTS)port(c,mc,home,paint,gate);
    }

    private static void port(LevelRenderContext c,Minecraft mc,BlockPos home,Identifier paint,Season gate){
        var camera=c.levelState().cameraRenderState;
        var eye=camera.pos;
        var level=mc.level;
        var centre=gate.at(home,0,0,0);
        double x=centre.getX()+.5,y=centre.getY(),z=centre.getZ()+.5;
        double dist=eye.distanceToSqr(x,y+11,z+gate.face*8);
        if(dist>161*161 || !camera.cullFrustum.isVisible(new AABB(x-19,y-1,z-30,x+19,y+29,z+30)))return;
        var marker=centre.above(CROWN);
        if(!level.hasChunkAt(marker) || !level.getBlockState(marker).is(Blocks.SEA_LANTERN))return;
        boolean night=Playbill.night(level.getOverworldClockTime());
        float f=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        double t=level.getGameTime()+f;
        boolean fine=dist<53*53;
        var race=fine?PaddleLights.watch(mc,home,gate,f):null;
        int card=dev.wildercord.world.sites.oathhold.RiverNames.card(mc.player);
        var stack=c.poseStack();
        stack.pushPose();
        stack.translate(x-eye.x,y-eye.y,z-eye.z);
        c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(paint),(pose,buffer)->{
            var d=new FairPaint(pose,buffer,true);
            if(gate.face<0)d.yaw(PI);
            draw(d,gate,t,fine,night,fine?race.cheer(t):0);
            if(fine)race.draw(d,gate,t,night,card);
        });
        stack.popPose();
    }

    static void draw(FairPaint d,Season g,double t,boolean fine,boolean night,double cheer){
        d.stallLight(night);
        RiverGarden.draw(d,g,t,fine,night);
        trim(d,g,t,fine,night);
        switch(g){
            case SNOW -> SilverHart.draw(d,t,fine,night,cheer);
            case BUD -> LetterCrane.draw(d,t,fine,night,cheer);
            case SUN -> DrumLion.draw(d,t,fine,night,cheer);
            case LEAF -> ApronCarp.draw(d,t,fine,night,cheer);
        }
    }

    private static void arch(FairPaint d,Season g,double t,boolean fine,boolean night){
        int ink=switch(g){case SNOW->BLUE;case BUD->CLARET;case SUN->VERMILION;case LEAF->PEACOCK;};
        int colour=switch(g){case SNOW->SKY;case BUD->CORAL;case SUN->FIRE;case LEAF->JADE;};
        d.push(0,4.054,1.756);
        for(int i=-11;i<=11;i++){
            double q=PI*i/23.;
            d.push(0,0,0).lean(q);
            double h=i%5==0?1.973:1.67;
            d.box(0,4.674,.09,.741,h,.667,tone(ink,i%2==0?233:256));
            d.box(0,5.452,.463,.819,.217,.297,GOLD);
            d.box(0,5.557,.608,.833,.064,.065,LIGHT);
            d.box(0,3.874,.497,.668,.273,.314,BRASS);
            d.box(0,3.941,.628,.659,.072,.105,LIGHT);
            if(fine){
                d.box(0,4.176,.442,.712,.051,.089,GOLD);
                d.box(0,5.154,.442,.858,.056,.093,HONEY);
            }
            if(i%4==0)stone(d,colour,0,4.716,.55,.721,1.149);
            else if(fine){
                d.push(0,4.642,.507).lean(PI*.25);
                d.box(0,0,0,.313,.313,.094,HONEY);
                d.box(0,0,.055,.168,.168,.095,ink);
                d.pop();
            }
            d.pop();
        }
        d.pop();
        for(int s:SIDE){
            int u=s*4;
            d.box(u,2.824,1.718,.71,4.41,.918,ink);
            d.box(u,2.731,2.283,.186,4.054,.246,HONEY);
            for(int k=0;k<2;k++){
                d.box(u,1.355+3.217*k,1.733,1.13,.397,1.269,BRASS);
                d.box(u,1.478+3.217*k,1.864,1.136,.141,1.177,LIGHT);
            }
            if(fine){
                d.push(5.98*s,7.713,2.825);
                RiverGarden.lantern(d,.983,colour,true,night);
                d.pop();
            }
        }
        d.push(0,8.812,2.675).lean(.053*sin(t*.083));
        if(g==BUD)LetterCrane.flower(d,1.23,fine);
        else if(g==SNOW)SilverHart.flake(d,1.157);
        else sun(d,1.184,g==LEAF?8:12);
        tassel(d,colour,0,-.823,.13,1.722,.087*sin(t*.078));
        d.pop();
    }

    private static void trim(FairPaint d,Season g,double t,boolean fine,boolean night){
        arch(d,g,t,fine,night);
        d.push(0,0,0).yaw(PI);
        arch(d,g,t,false,night);
        d.pop();
        if(!fine)return;
        for(int s:SIDE){
            d.push(s*8,5.77,26).yaw(PI);
            bend(d,BRASS,.191,0,0,0,0,1.41,0,2.32*s,1.41,0);
            d.push(1.752*s,1.362,0).lean(.071*sin(t*.067+s));
            RiverGarden.lantern(d,.965,g.rgb,true,night);
            d.pop();
            d.pop();
            for(int k=0;k<2;k++){
                // Bunting over the side pavement, never across the race.
                double a=k==0?1:14,z=k==0?14:26;
                for(int i=0;i<9;i++){
                    double q=i/8.,x=s*(7-.97*sin(PI*q)),y=7.27-2.164*sin(PI*q),v=a+q*(z-a);
                    if(i>0){
                        double p=q-.125;
                        rod(d,COPPER,.055,s*(7-.97*sin(PI*p)),7.27-2.164*sin(PI*p),a+p*(z-a),x,y,v);
                    }
                    d.push(x,y,v).yaw(-s*1.19+.438*sin(t*.049+i)).lean(.128*sin(t*.133+i*2.254));
                    plume(d,i%2==0?g.rgb:SILK,HONEY,0,0,0,.171,-1.081,.083,.716,.16,false);
                    d.pop();
                }
            }
        }
    }
}
