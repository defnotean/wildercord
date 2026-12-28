package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;


import dev.wildercord.world.sites.oathhold.BellFoundry;
import dev.wildercord.world.sites.oathhold.BellHouse;
import dev.wildercord.world.sites.oathhold.Playbill;
import dev.wildercord.world.sites.oathhold.FifthBell;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** See the same sign at street level, inside the arch, and on the
 * counter that receives the blow. Check the actual cut stone at each
 * installation so a city from an older save never has floating bells. */
final class FoundryView {
    private FoundryView(){}
    private enum Site { ARCH, FORGE, YARD, SEAT }

    static void submit(LevelRenderContext ctx,Minecraft mc,BlockPos origin,Identifier mat){
        var eye=ctx.levelState().cameraRenderState.pos;
        double x=eye.x-origin.getX(),z=eye.z-origin.getZ();
        if(abs(abs(x)-197)>101 || z>36 || z< -311 || abs(eye.y-origin.getY())>74)return;
        for(var b:BellHouse.ALL){
            if(abs(x-b.x(0))>104 || abs(z-b.z)>123)continue;
            var centre=origin.offset(b.local(0,1,0));
            for(int s:SIDE)one(ctx,mc,mat,b,Site.ARCH,centre.offset(0,0,b.side*s*7),s);
            one(ctx,mc,mat,b,Site.FORGE,centre.offset(-4*b.side,0,0),1);
            if(b.bank()<0)one(ctx,mc,mat,b,Site.YARD,origin.offset(206*b.side,1,-214),1);
        }
        if(x> -95)return;
        int i=0;
        for(int at:BellHouse.WALK){
            var b=BellHouse.ALL.get(i++%4);
            if(abs(z-at)<74)one(ctx,mc,mat,b,Site.SEAT,origin.offset(-183,17,at),1);
        }
    }
    private static void one(LevelRenderContext ctx,Minecraft mc,Identifier mat,BellHouse b,Site site,BlockPos base,int s){
        var camera=ctx.levelState().cameraRenderState;
        var eye=camera.pos;
        double x=base.getX()+.5,y=base.getY(),z=base.getZ()+.5;
        double dist=eye.distanceToSqr(x,y+3,z);
        double radius=switch(site){case ARCH->92;case YARD->78;case FORGE->43;case SEAT->65;};
        if(dist>radius*radius)return;
        double h=site==Site.ARCH?14:site==Site.YARD?11:6;
        int w=switch(site){case ARCH->12;case YARD->6;case FORGE->5;case SEAT->4;};
        if(!camera.cullFrustum.isVisible(new AABB(x-w,y,z-w,x+w,y+h,z+w)))return;
        var world=mc.level;
        var second=switch(site){
            case ARCH->base.offset(-8*b.side,4,-s*b.side);
            case YARD->base.above(4);
            case SEAT->base.above(5);
            case FORGE->base.offset(-2*b.side,4,0);
        };
        if(!world.hasChunkAt(base) || !world.hasChunkAt(second) ||
            !world.getBlockState(second).is(Blocks.GOLD_BLOCK))return;
        boolean socket=switch(site){
            case ARCH->world.getBlockState(base.above(6)).is(Blocks.GOLD_BLOCK);
            case FORGE->world.getBlockState(base).is(Blocks.LODESTONE);
            case YARD->world.getBlockState(base).is(Blocks.CHISELED_QUARTZ_BLOCK);
            case SEAT->world.getBlockState(base.above()).is(Blocks.CHISELED_QUARTZ_BLOCK);
        };
        if(!socket)return;
        double t=world.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        boolean night=Playbill.night(world.getOverworldClockTime());
        int lod=dist<19*19?2:dist<39*39?1:0;
        int score=site==Site.FORGE?FifthBell.score(mc.player):0;
        long blow=site==Site.FORGE?FifthBell.hammer(mc.player):-1L;
        var stack=ctx.poseStack();
        stack.pushPose();
        stack.translate(x-eye.x,y-eye.y,z-eye.z);
        ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(mat),(pose,out)->{
            var d=new FairPaint(pose,out);
            d.stallLight(night);
            double angle=site==Site.SEAT?PI/2:site!=Site.YARD && b.side<0?PI:0;
            d.push(0,0,0).yaw(angle);
            switch(site){
                case ARCH->entry(d,b,s,lod,t);
                case FORGE->{
                    bench(d,b,lod,t);
                    if(lod>0)BellStriker.wax(d,b,t,score,blow);
                }
                case YARD->court(d,b,lod,t);
                case SEAT->walk(d,b,lod,t);
            }
            d.pop();
        });
        stack.popPose();
    }
    static void entry(FairPaint d,BellHouse b,int s,int lod,double t){
        // Seen from either street, place the relief just proud of the
        // lower window. The window above it remains unoccluded.
        d.push(-8,6.046,-.273*s).yaw(s<0?PI:0);
        d.box(0,0,-.107,2.968,5.815,.347,0x281e34);
        for(int k:SIDE){
            d.box(k*1.428,0,.114,.128,5.93,.142,GOLD);
            d.box(k*.728,0,.089,1.192,5.774,.169,k>0?b.dye:tone(b.dye,185));
            for(int j:SIDE)beam(d,b.silk,.116,.129,0,j*3.024,.215,k*1.45,j*1.541,.215);
        }
        d.push(0,.011,.212).scale(1.469);
        SoundBow.rose(d,b,t,lod);
        d.pop();d.pop();
        d.push(0,5.976,.194*s).yaw(s<0?PI:0);
        d.box(0,-.074,0,2.898,.268,.421,OXIDE);
        for(int k:SIDE){
            beam(d,GOLD,.132,.136,1.348*k,-.083,0,2.451*k,-1.449,.411);
            d.push(k*2.465,-1.461,.487).scale(1.38);
            SoundBow.light(d,b,lod,.089*sin(t*.051+k));
            d.pop();
        }
        d.push(0,-.048,0).scale(1.187);
        SoundBow.cast(d,b,min(1,lod),t,0);
        d.pop();
        d.push(0,1.029,.571).scale(.661);
        SoundBow.rose(d,b,t,0);
        d.pop();
        for(int k:SIDE){
            d.push(3.967*k,-1.564,.588);
            d.box(0,-1.394,0,.779,3.057,.186,b.dye);
            d.box(0,0,.097,1.076,.131,.136,GOLD);
            plume(d,b.silk,HONEY,0,-1.326,.187,0,-3.719,.318,.944,.107,lod>0);
            if(lod>0){
                d.push(0,-.646,.178).scale(.409);
                BellBadge.face(d,b,0);
                d.pop();
            }
            d.pop();
        }
        d.pop();
    }
    static void bench(FairPaint d,BellHouse b,int lod,double t){
        var f=BellFoundry.get(b.ordinal()*4+1);
        double v=f.beat(t),age=v<350?v-216:v-395;
        double stroke=age<0?0:exp(-age*.052)*sin(age*.447);
        d.push(-2,3.982,0).yaw(.5*PI).scale(.867);
        SoundBow.cast(d,b,lod,t,stroke);
        d.pop();
        d.push(0,1.009,0).yaw(PI*.5);
        d.box(0,.012,0,2.946,.048,.962,OXIDE);
        for(int s:SIDE){
            d.box(0,.041,.432*s,2.948,.061,.06,GOLD);
            d.box(s*1.338,.021,0,.173,.075,1,BRASS);
            if(lod>0){
                d.push(.953*s,.04,-.061).scale(.236);
                turn(d,9,DARK,0,.843,.528,.921,.602,.838,.482,.018);
                rim(d,.512,.935,.117,.053,GOLD,9);
                for(int k=0;k<4;k++){
                    d.push(.19*k-.285,.173,0).tip(-.271*k+.37);
                    d.box(0,.934,0,.139,2.18,.159,k%2==0?HONEY:STEEL);
                    d.box(0,1.951,0,.281,.346,.288,BRASS);
                    d.pop();
                }
                d.pop();
            }
        }
        d.box(0,.088,0,1.117,.11,.816,STEEL);
        d.push(0,.147,0);
        turn(d,10,COPPER,0,.374,.079,.364,.191,.271,.481,.207,.564,.079,.615,.081,.618,.01);
        rim(d,.073,.392,.069,.043,GOLD,10);
        rim(d,.436,.251,.068,.032,b.dye,10);
        if(lod>0){
            d.push(0,.271,.266).tip(.202).scale(.164);
            BellBadge.face(d,b,0);
            d.pop();
        }
        d.pop();d.pop();
        if(lod==0)return;
        for(int s:SIDE){
            d.push(-3.44,1.006,s*2).yaw(PI*.5);
            d.box(0,.459,0,.847,.833,.126,STEEL);
            d.box(0,.394,.072,.722,.546,.042,VERMILION);
            glow(d);
            for(int k=0;k<5;k++){
                double h=.18+.126*sin(t*.127+k*3);
                d.box((k-2)*.136,.155+h*.5,.115,.113,h+.12,.026,k%2==0?HONEY:FIRE);
            }
            for(int k=0;k<4;k++)d.box((k-1.5)*.196,.32,.174,.038,.655,.057,STEEL);
            d.pop();
        }
    }
    static void court(FairPaint d,BellHouse b,int lod,double t){
        // Four graduated cups under each gable.
        int note=0;
        for(int k:new int[]{-2,-1,1,2}){
            double y=3.96-.267*abs(k);
            d.box(k,4-.14*abs(k),0,.057,.309*abs(k),.064,BRASS);
            d.push(k,y,0).scale(.371+.058*note);
            double v=(t+56+note*48)%192;
            SoundBow.cast(d,b,0,t,exp(-v*.074)*sin(v*.572));
            d.pop();
            note++;
        }
        for(int k:SIDE){
            d.push(3.914*k,4.97,1.137).scale(1.298);
            SoundBow.light(d,b,lod,.089*sin(.031*t+k));
            d.pop();
            d.box(2.751*k,1.016,.031,2.246,.088,.966,b.dye);
            d.box(2.758*k,.62,.578,2.191,.851,.079,b.dye);
            d.box(2.742*k,.222,.61,2.264,.086,.104,GOLD);
            if(lod>0)for(int i=0;i<8;i++){
                double x=1.834+.248*i;
                d.box(x*k,.154,.645,.062,.226,.073,b.silk);
                d.box(x*k,1.224,0,.186,.244+.088*sin(i),.356,i%2==0?SILK:HONEY);
            }
        }
        d.push(0,6.218,1.628).scale(1.302);
        SoundBow.rose(d,b,t,lod);
        d.pop();
        d.box(0,1.013,0,3.387,.083,1.037,GOLD);
        for(int j=0;j<14;j++){
            double x=(j-6.5)*.227;
            double rise=span((t+j*13)%91,2,8,12,19);
            d.push(x,1.087,-.307).tip(.116*rise-.041);
            d.box(0,0,.339,.201,.084,.841,j%2==0?SNOWCAP:SILK);
            if(j%7!=2 && j%7!=6 && j!=13)d.box(.101,.054,.179,.088,.083,.411,STEEL);
            d.pop();
        }
        if(lod>0){
            d.push(0,.505,.567).scale(.369);
            SoundBow.rose(d,b,t,0);
            d.pop();
        }
    }
    static void walk(FairPaint d,BellHouse b,int lod,double t){
        d.box(0,4.271,2.548,6.773,.431,.104,b.dye);
        for(int j=-4;j<=4;j++){
            d.push(j*.714,4.118,2.617).tip(.123+.065*cos(t*.055+j*.587));
            double h=.581+.174*cos(.787*j);
            d.box(0,-h*.5,0,.712,h,.04,j%2==0?b.dye:tone(b.dye,177));
            d.box(0,-h,.007,.712,.039,.062,b.silk);
            if(lod>0)plume(d,GOLD,LIGHT,0,-h,.036,0,-.094,.056,.194,0,false);
            d.pop();
        }
        d.push(0,4.376,2.779).scale(.41);
        SoundBow.rose(d,b,t,lod);
        d.pop();
        for(int i:SIDE){
            d.push(i*2.091,3.951,.95).scale(.899);
            SoundBow.light(d,b,lod,.097*sin(t*.031+i));
            d.pop();
            d.box(i*1.737,1.068,.99,1.274,.128,.842,b.dye);
            d.box(i*1.737,1.116,1.371,1.286,.087,.087,b.silk);
            if(lod==0)continue;
            d.push(i*1.915,1.41,.74).tip(-.189).lean(.074*i);
            d.box(0,0,0,.63,.539,.122,brighten(b.dye,64));
            for(int k=0;k<4;k++){
                d.box(-.223+.146*k,0,.065,.044,.472,.027,k%2==0?b.silk:SILK);
            }
            d.pop();
        }
        d.push(0,1.013,1.035).tip(-.22);
        d.box(0,.98,0,1.633,1.91,.129,OXIDE);
        d.box(0,.978,.071,1.49,1.791,.073,SILK);
        d.box(0,.147,.147,1.829,.117,.374,GOLD);
        d.push(0,1.053,.149).scale(.689);
        BellBadge.face(d,b,lod);
        d.pop();d.pop();
    }
}
