package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.GuildLane;
import dev.wildercord.world.sites.oathhold.GuildOrders;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.world.sites.oathhold.GuildLane.*;
import static java.lang.Math.*;

/** All distances are measured from the fixture and each pair of pins
 * must be present. Keep intact benches if the lantern bridge comes down. */
final class StreetCrests {
    private StreetCrests(){}
    static void submit(LevelRenderContext ctx,Minecraft mc,BlockPos h,Identifier mat){
        var camera=ctx.levelState().cameraRenderState;
        var eye=camera.pos;
        double x=abs(eye.x-h.getX()),z=abs(eye.z-h.getZ()),y=h.getY();
        if(min(x,z)>122 || max(x,z)<251 || max(x,z)>944 || abs(eye.y-y)>79)return;
        var world=mc.level;
        var book=GuildOrders.book(mc.player);
        var hook=Blocks.CHISELED_COPPER.waxed().oxidized();
        var brass=Blocks.CHISELED_COPPER.waxed().unaffected();
        var pin=Blocks.CHISELED_COPPER.waxed().exposed();
        double tick=world.getGameTime()+(double)mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        for(var l:ALL){
            double cx=h.getX()+l.east(26,0),cz=h.getZ()+l.south(26,0);
            if(eye.distanceToSqr(cx,y+7,cz)>89*89)continue;
            double yaw=atan2(-l.ax(),-l.az());
            // Four over-road rigs, four workbenches, four end displays,
            // then nine short lengths of inlaid pavement.
            for(int i=0;i<21;i++){
                boolean high=i<4,counter=i>=4 && i<8,border=i>=8 && i<12;
                int a=high?upright(i):counter?bench(i-4):border?(i<10?13:39):FIRST+4*(i-12);
                int b=high?-3:i<12?3*side(i):0;
                int up=high?(i==0 || i==3?7:l.light()):i<12?1:0;
                double wx=h.getX()+l.east(a,high?0:b),wz=h.getZ()+l.south(a,high?0:b);
                boolean hero=high && a==l.crest();
                double r=eye.distanceToSqr(wx,y+(high?7:i<12?2:1),wz);
                int distance=hero?72:high?45:counter?34:border?30:26;
                if(r>distance*distance)continue;
                double w=high?3.63:counter?1.788:border?1.51:2.54;
                double span=high?3.51:counter?2.661:border?1.51:3.54;
                double dx=l.ax()==0?w:span,dz=l.ax()==0?span:w;
                if(!camera.cullFrustum.isVisible(new AABB(wx-dx,y+(high?3.1:.96),wz-dz,
                        wx+dx,y+(high?12.5:i<12?6.19:1.12),wz+dz)))continue;
                var bolt=h.offset(l.x(a,b),up,l.z(a,b));
                var end=high?h.offset(l.x(a,3),up,l.z(a,3)):
                    counter?h.offset(l.x(a-1,b),1,l.z(a-1,b)):
                    border?bolt.above():h.offset(l.x(a,2),0,l.z(a,2));
                if(!world.hasChunkAt(bolt) || !world.hasChunkAt(end))continue;
                var near=world.getBlockState(bolt);
                var far=world.getBlockState(end);
                if(high?(!near.is(hook) || !far.is(hook) || !world.getBlockState(bolt.above()).is(Blocks.OCHRE_FROGLIGHT)):
                    counter?(!near.is(hook) || !far.is(brass)):
                    border?(!near.is(pin) || !far.is(l.road()==1?Blocks.POLISHED_BLACKSTONE:Blocks.FLOWERING_AZALEA_LEAVES)):
                    (!near.is(Blocks.OCHRE_FROGLIGHT) || !far.is(pin)))continue;
                int count=1;
                if(i>=12){
                    if(!world.getBlockState(h.offset(l.x(a,-2),0,l.z(a,-2))).is(pin))continue;
                    while(count<4 && a+count<=LAST){
                        var next=h.offset(l.x(a+count,0),0,l.z(a+count,0));
                        if(!world.hasChunkAt(next) || !world.getBlockState(next).isSolid())break;
                        count++;
                    }
                }
                var stack=ctx.poseStack();
                stack.pushPose();stack.translate(wx-eye.x,y-eye.y,wz-eye.z);
                int index=i,k=r<13*13?2:r<24*24?1:0,length=count;
                // A hot bar stays on the anvil, but it cannot throw
                // sparks if the smith has been called away.
                boolean smith=counter && l.road()==1 && l.trade(i-4)==0;
                boolean active=!smith || !world.getEntitiesOfClass(OathholdCitizen.class,new AABB(bolt).inflate(1.72),
                    e->e.isAlive() && !e.isInvisible() && e.lighting() && e.atBench()!=null &&
                        e.atBench().lane()==l && e.atBench().seat()==index-4).isEmpty();
                double beat=l.clock(tick);
                double t=active?beat:beat-GuildLane.work(index-4,beat)+240;
                ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,out)->{
                    var d=new FairPaint(pose,out,true);
                    d.preserveFaces();
                    d.push(0,0,0).yaw(yaw);
                    show(d,l,index,t,k,length);
                    if(hero && book.marks(l)!=0)LanternPets.vow(d,book.marks(l),book.choice(l),t,k);
                    d.pop();
                });
                stack.popPose();
            }
        }
    }

    static void show(FairPaint d,GuildLane l,int i,double t,int k,int length){
        if(i<4){
            if(upright(i)==l.crest())CrownWorkshop.hang(d,l,t,k);
            else SilkMarket.rig(d,l,i,t,k);
            SilkMarket.posts(d,l,i,k);
        }else if(i<12){
            d.push(0,0,0).yaw(-side(i)*PI*.5);
            if(i<8)ShopBench.bench(d,l,i-4,t,k);
            else SilkMarket.edge(d,l,i-8,t,k);
            d.pop();
        }else SilkMarket.paving(d,l,i-12,k,length);
    }
}
