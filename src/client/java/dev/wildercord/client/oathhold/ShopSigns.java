package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.SupperWare.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.ShopWindow;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import dev.wildercord.world.sites.oathhold.Playbill;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** Swinging signs seen along the road, stock at eye level when
 * turning toward a counter. Check the physical supports in the world.
 * No marker entities or update packets for any of the 124 windows. */
final class ShopSigns {
    private ShopSigns(){}
    static void submit(LevelRenderContext c,Minecraft mc,BlockPos home,Identifier mat){
        var eye=c.levelState().cameraRenderState;
        double x=eye.pos.x-home.getX(),z=eye.pos.z-home.getZ();
        if(abs(x-45)<33 && abs(z-81)<33)LoachModel.submit(c,mc,home,mat);
        if(abs(x-525)<58 && abs(z)<249)FishSigns.submit(c,mc,home,mat);
        double dist=max(abs(x),abs(z));
        if(dist<211 || dist>994 || min(abs(x),abs(z))>107)return;
        var world=mc.level;
        var chunks=world.getChunkSource();
        boolean night=Playbill.night(world.getOverworldClockTime());
        double t=world.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        for(var f:ShopWindow.ALL){
            double x0=home.getX()+f.x(0,16)+.5,z0=home.getZ()+f.z(0,16)+.5;
            double y=home.getY();
            double r=eye.pos.distanceToSqr(x0,y+7,z0);
            if(r>82*82 || !eye.cullFrustum.isVisible(new AABB(x0-13,y+1,z0-13,x0+13,y+14,z0+13)))continue;
            var hook=home.offset(f.x(-8,18),12,f.z(-8,18));
            boolean sign=chunks.hasChunk(hook.getX()>>4,hook.getZ()>>4)
                && world.getBlockState(hook).is(Blocks.OCHRE_FROGLIGHT)
                && world.getBlockState(hook.above()).is(Blocks.GOLD_BLOCK);
            var table=home.offset(f.x(5,16),2,f.z(5,16));
            boolean stall=sign && r<37*37 && chunks.hasChunk(table.getX()>>4,table.getZ()>>4)
                && world.getBlockState(table).is(Blocks.STRIPPED_SPRUCE_LOG);
            if(!sign)continue;
            var stack=c.poseStack();
            stack.pushPose();
            stack.translate(x0-eye.pos.x,y-eye.pos.y,z0-eye.pos.z);
            c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                d.push(0,0,0).yaw(-toRadians(f.yaw()));
                draw(d,f,t+f.middle()*3,r<26*26?2:r<50*50?1:0,stall,night);
                d.pop();
            });
            stack.popPose();
        }
    }
    static void draw(FairPaint d,ShopWindow f,double t,int detail,boolean stall,boolean night){
        int cloth=Handcart.cloth(f.shop());
        double wind=t*.049+f.shop();
        d.stallLight(night);
        if(stall)counter(d,f,cloth,t,detail);
        // The figure swings along the length of the bracket, with
        // the hinge at its top. Keep the middle of the lane open.
        d.push(-8,12,2).yaw(PI*.5);
        d.box(0,.006,0,1.217,.187,1.17,OXIDE);
        d.box(0,-.083,0,.461,.244,.626,GOLD);
        d.lean(.062*cos(wind)+.029*sin(t*.086));
        d.box(0,-.43,0,.114,.911,.191,RIM);
        if(detail>0)for(int i=0;i<2;i++){
            d.push(0,-.237-i*.351,0).yaw(i*PI/2);
            halo(d,.219,.093,8);
            d.pop();
        }
        d.push(0,-2.957,0);
        if(detail>0){
            switch(f.design()){
                case 0->fans(d,cloth,t,detail);
                case 1->iron(d,cloth,t);
                case 2->glass(d,cloth,t,detail);
                default->bough(d,cloth,t);
            }
        }else{
            for(int s:SIDE){
                bend(d,cloth,.207,0,2.06,0,s*1.906,1.124,0,s*2.014,-1.121,0,0,-2.06,0);
            }
        }
        glow(d);
        d.push(0,0,0).yaw(PI*.089*sin(wind*.739));
        HangingGoods.symbol(d,f.shop(),t,detail);
        d.pop();
        if(detail>0){
            tassel(d,cloth,0,-1.938,0,.941,.23*sin(wind-1.482));
            d.box(0,2.127,0,.489,.396,.411,GOLD);
        }
        d.pop();
        d.pop();
    }

    private static void counter(FairPaint d,ShopWindow f,int ink,double t,int detail){
        // A sloped felt board behind the real, non-extractable sample.
        d.push(5,3,0);
        d.box(0,.067,0,1.622,.148,.936,RIM);
        d.box(0,.137,0,1.419,.113,.832,BRASS);
        d.push(0,.431,-.178).tip(-.61);
        d.box(0,0,0,1.229,.981,.119,ink);
        for(int s:SIDE){
            d.box(.594*s,0,.07,.055,1.038,.093,HONEY);
            d.box(0,.467*s,.07,1.211,.062,.091,GOLD);
        }
        d.pop();
        for(int s:SIDE){
            d.push(s*1.12,0,0).yaw(-s*.318).scale(.943);
            Goods.sample(d,f.shop(),ink,t,s<0?0:1,detail==2);
            d.pop();
        }
        d.pop();
        for(int j=0;j<4;j++){
            d.push(4+j,2.936,.507).tip(-.064);
            d.box(0,-.252,0,1.001,.509,.049,ink);
            d.box(0,-.456,.014,1,.059,.061,HONEY);
            for(int s:SIDE){
                plume(d,ink,GOLD,s*.246,-.451,0,s*.246,-.872,.083,.556,0,false);
                if(detail==2)glint(d,s*.246,-.291,.048,.092,LIGHT);
            }
            d.pop();
        }
        // A pair of high pendant lamps just inside the cloth. Their
        // tassels hang above the buyer, clear of the doorway.
        for(int s:SIDE){
            double x=s*4;
            int end=f.sill()-10;
            double bottom=f.pattern()==2 || f.pattern()==5?5.04:6.04;
            d.push(x,bottom,end).scale(.052);
            ChorusHands.lamp(d,detail,ink,LightCoordsUtil.pack(12,13),t*.059+s);
            d.pop();
        }
    }
    private static void fans(FairPaint d,int ink,double t,int detail){
        for(int s:SIDE){
            stem(d,ink,1,6,0,2.113,0,.217,s*1.247,1.819,0,.131,
                s*1.937,.894,0,.091,s*1.937,-1.18,0,.104,s*1.123,-1.738,0,.157,0,-1.993,0,.063);
            d.push(s*1.859,.744,0).lean(.054*sin(t*.059+s));
            for(int j=0;j<4;j++){
                double h=1.861-j*.643;
                plume(d,j==2?SILK:ink,GOLD,0,-.111,0,s*(.458+.151*j),-h,.097*j,.461,s*.63,detail==2);
            }
            oval(d,HONEY,0,0,0,.297,.29,.193,6);
            if(detail==2)tassel(d,ink,0,-1.244,0,1.493,s*.163+.211*sin(t*.084-1.221));
            d.pop();
        }
    }
    private static void iron(FairPaint d,int ink,double t){
        for(int s:SIDE){
            bend(d,STEEL,.274,0,2,0,1.922*s,1.571,0,1.871*s,-.786,0,0,-2.112,0);
            bend(d,GOLD,.107,0,1.823,.091,1.741*s,1.461,.091,1.712*s,-.643,.091,0,-1.927,.091);
            for(int j=0;j<4;j++)d.box(1.917*s,1.411-.663*j,0,.339,.221,.343,j%2==0?GOLD:COPPER);
            shard(d,ink,GOLD,1.921*s,.119,0,2.669*s,2.356,0,.796,.376,false);
            for(int j=0;j<3;j++){
                double u=(t*.0177+j*.487)%1;
                glint(d,s*(1.9+u*.69),-.791+u*2.536,.334,.176*sin(u*PI),BRASS);
            }
        }
    }
    private static void glass(FairPaint d,int ink,double t,int detail){
        halo(d,1.874,.176,20);
        d.push(0,0,0).lean(.073*sin(t*.059));
        for(int j=0;j<10;j++){
            d.lean(.2*PI);
            shard(d,j%2==0?ink:HONEY,GOLD,0,1.721,0,.083,j%2==0?2.451:2.181,0,.467,.213,false);
            if(detail==2)glint(d,0,1.913,.119,.141,LIGHT);
        }
        d.pop();
    }
    private static void bough(FairPaint d,int ink,double t){
        for(int s:SIDE){
            stem(d,RIM,1,7,0,2.129,0,.151,s*1.223,1.687,0,.129,s*1.844,.786,0,.121,
                s*1.732,-.744,0,.107,s*1.079,-1.667,0,.125,0,-2.013,0,.18);
            for(int j=0;j<5;j++){
                double y=.56*j-1.178;
                double x=1.847-.061*pow(j-2,2);
                plume(d,j%2==0?ink:LIME,HONEY,x*s,y-.364,0,(x+.574)*s,
                    y+.486+.103*cos(t*.083+j),.149,.469,s*.417,false);
                oval(d,j%2==0?HONEY:CORAL,x*s,y,.094,.189,.183,.172,5);
            }
        }
    }
}
