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

import com.mojang.math.Axis;
import dev.wildercord.client.compat.RenderCompat;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.Blocks;
import static dev.wildercord.world.sites.oathhold.WingYard.*;

/** The birds and benches are keyed to actual blocks. The text is set
 * directly into plates and read from their front, like a shop sign. */
final class BirdsongWalk {
    private BirdsongWalk(){}
    private static final int[][] STALLS={{-29,44},{-29,76},{-132,97},{-132,64}};
    static void submit(LevelRenderContext c,Minecraft mc,BlockPos home,Identifier mat){
        var eye=c.levelState().cameraRenderState;
        double dx=eye.pos.x-home.getX(),dz=eye.pos.z-home.getZ();
        if(dx< -287 || dx>65 || dz< -55 || dz>224)return;
        var book=TwinBook.read(mc.player);
        boolean night=Playbill.night(mc.level.getOverworldClockTime());
        double t=mc.level.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        var stack=c.poseStack();
        for(var a:Bench.ALL){
            boolean song=a==Bench.SONG;
            var pos=home.offset(a.at);
            double x=pos.getX()+.5,y=home.getY(),z=pos.getZ()+.5;
            double ds=eye.pos.distanceToSqr(x,y+4,z);
            if(ds>95*95 || !eye.cullFrustum.isVisible(new AABB(x-13,y+.5,z-11,x+11,y+21,z+11))
                || !mc.level.hasChunkAt(pos) || !mc.level.getBlockState(pos).is(a.button)
                || !mc.level.getBlockState(pos.below()).is(Blocks.GOLD_BLOCK))continue;
            stack.pushPose();
            stack.translate(x-eye.pos.x,y-eye.pos.y,z-eye.pos.z);
            int detail=ds<16*16?2:ds<46*46?1:0;
            c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                d.stallLight(night);
                WingShop.bench(d,a,t,detail,book);
                d.push(0,0,0).yaw(song?PI*.5:0);
                d.push(0,1.064,.662);
                WingShop.plate(d,1.744,.426,BRASS,STEEL);
                d.pop();
                d.pop();
            });
            if(ds<24*24){
                String word=switch(a){
                    case SONG->"I   ·   Borrow a tune";
                    case HEAT->"II   ·   Heat the brass";
                    case HAMMER->book.next()==a && WingForge.low((long)t)?"III   ·   Strike now":"III   ·   Two blows";
                    case BATH->"IV   ·   Cool both wings";
                };
                label(c,mc,0,1.071,.798,song?90:0,word,1.494F,.0186F,book.next()==a?0xfffc3b:0xffe3bb);
            }
            stack.popPose();
        }
        for(int i=0;i<16;i++){
            int index=i;
            var at=plinth(i).offset(home);
            double x=at.getX()+.5,y=home.getY(),z=at.getZ()+.5;
            double ds=eye.pos.distanceToSqr(x,y+3,z);
            if(ds>73*73 || !eye.cullFrustum.isVisible(new AABB(x-1.5,y,z-1.7,x+1.5,y+11,z+2.2))
                || !mc.level.hasChunkAt(at) || !mc.level.getBlockState(at).is(Blocks.LODESTONE))continue;
            int detail=ds<13*13?2:ds<39*39?1:0;
            var f=book.town().equals(home)?book.friend(i):null;
            stack.pushPose();
            stack.translate(x-eye.pos.x,y-eye.pos.y,z-eye.pos.z);
            c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                d.stallLight(night);
                WingShop.badge(d,t,index,f!=null,detail);
            });
            if(ds<21*21 && eye.pos.z<z-.721){
                label(c,mc,0,1.611,.718,180,WingForge.title(i),.951F,.022F,0xffdf90);
                label(c,mc,0,1.373,.718,180,f==null?"Open perch":f.name(),.898F,.0152F,f==null?0xffdaa9:0xb0ffff);
            }
            stack.popPose();
        }
        for(int j=0;j<STALLS.length;j++){
            int k=j;
            var at=home.offset(STALLS[k][0],1,STALLS[k][1]);
            double x=at.getX()+.5,y=home.getY(),z=at.getZ()+.5;
            double ds=eye.pos.distanceToSqr(x,y+4,z);
            if(ds>55*55 || !eye.cullFrustum.isVisible(new AABB(x-4,y,z-6,x+4,y+10,z+6))
                || !mc.level.hasChunkAt(at) ||
                !mc.level.getBlockState(at).is(k%2==0?Blocks.CARTOGRAPHY_TABLE:Blocks.SMITHING_TABLE))continue;
            stack.pushPose();
            stack.translate(x-eye.pos.x,y-eye.pos.y,z-eye.pos.z);
            c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                d.stallLight(night);
                d.push(0,0,0).yaw(k<2?-PI*.5:PI*.5);
                goods(d,k,t,ds<27*27);
                d.pop();
            });
            if(ds<24*24){
                var job=switch(j){
                    case 0->"The glass eye";case 1->"Thread & feather";
                    case 2->"Rivet Lane";default->"Spring House";
                };
                label(c,mc,0,4.672,2.707,j<2?-90:90,job,3.18F,.04F,0xffebbb);
            }
            stack.popPose();
        }
    }

    private static void label(LevelRenderContext c,Minecraft mc,double x,double y,double z,
                              float yaw,String text,float width,float size,int color){
        var p=c.poseStack();
        var line=Component.literal(text).getVisualOrderText();
        float scale=min(size,width/max(1,mc.font.width(line)));
        p.pushPose();
        RenderCompat.rotateDegrees(p,Axis.YP,yaw);
        p.translate(x,y,z);
        p.scale(scale,-scale,scale);
        c.submitNodeCollector().order(2).submitText(p,-.5F*mc.font.width(line),-4,line,false,
            Font.DisplayMode.NORMAL,LightCoordsUtil.FULL_BRIGHT,0xff000000|color,0,0);
        p.popPose();
    }

    static void goods(FairPaint d,int k,double t,boolean close){
        int c=switch(k){case 0->JADE;case 1->CORAL;case 2->GOLD;default->FIRE;};
        d.push(0,4.671,2.579);
        WingShop.plate(d,3.733,.871,GOLD,tone(c,67));
        for(int s:SIDE){
            d.push(s*2.396,-.27,.037).lean(s*.173+.057*sin(t*.075));
            rod(d,OXIDE,.056,0,1,0,0,-1.14,0);
            oval(d,BRASS,0,-.163,0,.426,.473,.446,7);
            oval(d,c,0,-.191,.01,.457,.358,.46,7);
            if(close)for(int j=0;j<4;j++)
                d.box(0,-.88,.072*j,.058,.727,.05,j==0?GOLD:c);
            d.pop();
        }
        d.pop();
        for(int j=-1;j<=1;j++){
            d.push(j*1.063,2.059,0).yaw(.297*sin(j));
            turn(d,8,OXIDE,-.094,.36,.028,.464,.123,.348);
            switch(k){
                case 0->{
                    oval(d,PEACOCK,0,.41,0,.398,.417,.378,9);
                    oval(d,JADE,0,.438,.037,.388,.384,.428,8);
                    d.push(0,.434,0).yaw(.383*cos(t*.061+j));
                    oval(d,INDIGO,0,.006,.366,.209,.246,.153,8);
                    oval(d,SNOWCAP,-.071,.112,.464,.064,.079,.057,6);
                    d.pop();
                }
                case 1->{
                    d.push(0,.473,0).yaw(.32*cos(t*.04+j)).scale(.464);
                    BrassWing.bird(d,j==0?CORAL:PLUM,t+j*8,.051+.17*abs(sin(t*.054)),false,0);
                    d.pop();
                }
                case 2->{
                    d.push(0,.587,0).lean(.17*j);
                    d.box(0,.109,0,.073,.967,.099,COPPER);
                    d.box(0,.381,0,.654,.37,.246,STEEL);
                    d.box(.112,.381,.033,.156,.425,.328,BRASS);
                    d.pop();
                }
                case 3->{
                    d.push(0,.447,0);
                    WingShop.gear(d,.384,(j==0?1:-1)*t*.037,9,COPPER,CANDLE,close?1:0);
                    d.pop();
                }
            }
            d.pop();
        }
        if(!close)return;
        for(int side:SIDE){
            d.push(1.396*side,3.961,0);
            bend(d,GOLD,.044,0,1.349,0,0,0,0,0,-.371,.221);
            for(int i=-1;i<=1;i++){
                d.push(i*.133,0,0).lean(.061*sin(t*.187+side+i));
                plume(d,i==0?CANDLE:c,GOLD,0,0,0,.054*i,-.797+.141*i,.13,.173,.366*side,true);
                d.pop();
            }
            d.pop();
        }
    }
}
