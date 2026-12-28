package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.SupperWare.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.StreetChorus;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import dev.wildercord.world.sites.oathhold.Playbill;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;

/** Two slender festoons mark the approaches. Test both supports
 * against real city blocks before hanging anything across the road. */
final class SongSilk {
    private SongSilk(){}
    static void submit(LevelRenderContext c,Minecraft mc,BlockPos home,Identifier mat){
        var eye=c.levelState().cameraRenderState;
        double x=eye.pos.x-home.getX(),z=eye.pos.z-home.getZ();
        if(min(abs(x),abs(z))>96)return;
        var world=mc.level;
        var chunks=world.getChunkSource();
        boolean night=Playbill.night(world.getOverworldClockTime());
        double t=world.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        for(var f:StreetChorus.ALL){
            if(f.part()!=StreetChorus.Part.CROWN || f.centre()==704)continue;
            if(abs(x-f.x(0,0))>96 || abs(z-f.z(0,0))>96)continue;
            for(int v:SIDE){
                int k=v*10;
                // At the outer gate the standard and the chorus used to
                // overlap. Keep the span at the town end of the square.
                if(k==10 && f.centre()==930){
                    var b=home.offset(f.x(14,14),7,f.z(14,14));
                    if(world.hasChunkAt(b) && world.getBlockState(b).is(Blocks.OCHRE_FROGLIGHT))continue;
                }
                double cx=home.getX()+f.x(0,k)+.5,cy=home.getY()+10.5,cz=home.getZ()+f.z(0,k)+.5;
                double dist=eye.pos.distanceToSqr(cx,cy-1,cz);
                if(dist>83*83 || !eye.cullFrustum.isVisible(new AABB(cx-11,cy-7,cz-11,cx+11,cy+1,cz+11)))continue;
                var l=home.offset(f.x(-10,k),10,f.z(-10,k));
                var r=home.offset(f.x(10,k),10,f.z(10,k));
                if(!chunks.hasChunk(l.getX()>>4,l.getZ()>>4) || !chunks.hasChunk(r.getX()>>4,r.getZ()>>4)
                        || !world.getBlockState(l).is(Blocks.SEA_LANTERN)
                        || !world.getBlockState(r).is(Blocks.SEA_LANTERN))continue;
                var stack=c.poseStack();
                stack.pushPose();
                stack.translate(cx-eye.pos.x,cy-eye.pos.y,cz-eye.pos.z);
                c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
                    var d=new FairPaint(pose,ink,true);
                    d.push(0,0,0).yaw(-toRadians(f.facing()));
                    garland(d,f,t+v*14,dist<27*27?2:dist<52*52?1:0,night);
                    d.pop();
                });
                stack.popPose();
            }
        }
    }
    private static double height(double x){
        return -1.947*(1-x*x*.01);
    }
    private static double drape(double x){
        double u=x/5;
        double h=u-floor(u);
        return height(x)-.272-1.169*4*h*(1-h);
    }
    private static void panel(FairPaint d,Vector3f a,Vector3f b,Vector3f c,Vector3f e,int ink){
        d.panel(a,b,c,e,ink);
        d.panel(b,a,e,c,tone(ink,218));
    }
    static void garland(FairPaint d,StreetChorus f,double t,int detail,boolean night){
        int light=night?LightCoordsUtil.pack(12,3):LightCoordsUtil.pack(11,15);
        d.lit(light);
        int cloth=ChorusBadge.field(f),trim=ChorusBadge.fringe(f);
        int n=detail==0?24:56;
        Vector3f a=null,b=null,c=null,e=null;
        for(int i=0;i<=n;i++){
            double x=20.*i/n-10;
            double h=height(x);
            double l=drape(x);
            double wind=.149*sin(x*1.79-t*.123)+.136*sin(t*.073+x*.43);
            var p=d.pos(x,h,0);
            var q=d.pos(x,h+.214*(l-h),wind*.241);
            var r=d.pos(x,l,wind);
            var s=d.pos(x,l-.084,wind);
            if(i>0){
                int fold=(int)(46.*sin(t*.041+x*4.1));
                int main=(i-1)*4/n;
                int color=main%2==0?cloth:tone(cloth,189);
                panel(d,a,p,q,b,trim);
                panel(d,b,q,r,c,fold>0?brighten(color,fold):tone(color,256+fold));
                panel(d,c,r,s,e,HONEY);
                d.thread(a,p,.069,RIM);
                if(detail>0)d.thread(b,q,.029,LIGHT);
            }
            a=p;b=q;c=r;e=s;
        }
        for(int i=-7;i<=7;i++){
            double x=1.25*i;
            double v=t*.075+x*.49;
            d.push(x,drape(x)-.023,.163*sin(v)).lean(.073*sin(v)).tip(.181*cos(v-.56));
            if(i%2==0){
                double scale=(i%4==0?.096:.077)*(i==0?1.32:1);
                d.scale(scale);
                ChorusHands.lamp(d,detail,i%4==0?cloth:trim,light,v);
            }else{
                plume(d,i%3==0?trim:cloth,GOLD,0,0,0,.048,-.972,.086,.52,-.23,detail!=0);
                if(detail>0)tassel(d,GOLD,.021,-.918,.09,.341,sin(v)*.292);
            }
            d.pop();
        }
    }
}
