package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;


import dev.wildercord.world.sites.oathhold.Mummer;
import dev.wildercord.world.sites.oathhold.Playbill;
import dev.wildercord.world.sites.oathhold.RunningSilk;
import dev.wildercord.world.sites.oathhold.SilkRoad;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.world.sites.oathhold.SilkRoad.*;

/** The clerestory, two dragons, festival ropes and ten footlights. */
final class MasqueStreetView {
    private MasqueStreetView(){}
    static void submit(LevelRenderContext c,Minecraft mc,BlockPos h,Identifier mat){
        var cam=c.levelState().cameraRenderState;
        var eye=cam.pos;
        if(abs(eye.x-h.getX())>198 || abs(abs(eye.z-h.getZ())-650)>169)return;
        boolean north=eye.z<h.getZ();
        var center=h.offset(0,0,north?-670:Mummer.MARKET);
        var level=mc.level;
        double x=center.getX()+.5,y=center.getY(),z=center.getZ()+.5;
        long day=level.getOverworldClockTime();
        boolean night=Playbill.night(day);
        float f=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        double t=level.getGameTime()+f;
        int bits=RunningSilk.page(mc.player);
        for(int s:north?CENTRE:SIDE){
            var mark=north?center.above(4):SilkRoad.mark(h,s,2);
            if(!level.hasChunkAt(mark) || !level.getBlockState(mark).is(Blocks.SEA_LANTERN))continue;
            double a=x+42*s,w=north?36:31;
            double length=eye.distanceToSqr(a,y+6,z);
            if(length>152*152 || !cam.cullFrustum.isVisible(new AABB(a-w,y,z-(north?27:12),a+w,y+22,z+12)))continue;
            boolean fine=length<49*49;
            var notes=north?MessengerLoft.gather(mc,h,t):null;
            boolean loft=north && level.hasChunkAt(h.offset(7,11,-694)) &&
                level.getBlockState(h.offset(7,11,-694)).is(Blocks.OCHRE_FROGLIGHT);
            var group=north?null:MasqueTrain.take(mc,h,s,f);
            var stack=c.poseStack();
            stack.pushPose();
            stack.translate(x-eye.x,y-eye.y,z-eye.z);
            c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                d.stallLight(night);
                if(north){
                    d.push(0,0,0).yaw(PI);
                    ClockChoir.play(d,t,day,bits,fine,night);
                    d.pop();
                    if(loft)MessengerLoft.draw(d,t,notes,fine,night);
                }else{
                    street(d,s,t,bits,fine,night);
                    group.march(d,t,fine);
                }
            });
            stack.popPose();
        }
    }
    private static final int[] CENTRE={0};
    private static final int[] GATE={22,39,56,66};
    static void street(FairPaint d,int s,double t,int bits,boolean fine,boolean night){
        var ink=MasqueHead.of(s);
        for(int k=0;k<GATE.length;k++){
            double x=GATE[k]*s;
            for(int b:SIDE){
                d.push(x,14,8*b).yaw(b*.346+t*.019);
                oval(d,ink.blaze(),0,.254,0,.41,.521,.41,7);
                halo(d,.627,.083,12);
                d.pop();
            }
            for(int j=0;j<14;j++){
                double a=j/14.,b=(j+1)/14.,m=sin(PI*(a+b)/2);
                double y0=12.474-1.61*sin(a*PI),y1=12.474-1.61*sin(PI*b);
                double z0=16*a-8,z1=16*b-8;
                rod(d,RIM,.052,x,y0,z0,x,y1,z1);
                double flap=.346*sin(t*.091+j*.864+x)*m;
                d.push(x+.048,(y0+y1)*.5,(z0+z1)*.5).yaw(PI/2-.179+flap).tip(.184+flap);
                int shade=switch((j+k)%4){case 0->ink.brow();case 1->ink.fringe();case 2->ink.cheek();default->ink.dress();};
                var l=d.pos(-.541,.036,0);var r=d.pos(.541,.036,0);
                var p=d.pos(-.421,-.613,.051);var q=d.pos(.421,-.613,.051);
                var point=d.pos(.114,-1.286+.221*cos(j),.26+flap);
                d.panel(l,p,q,r,shade);
                d.panel(p,point,q,p,shade);
                d.panel(r,q,p,l,shade);
                d.panel(q,point,p,q,shade);
                if(fine){
                    d.thread(l,p,.023,HONEY);d.thread(p,point,.022,HONEY);
                    d.thread(r,q,.023,HONEY);d.thread(q,point,.022,HONEY);
                    d.push(0,-.496,.036).lean(PI/4);
                    d.box(0,0,0,.29,.29,.081,shade==ink.brow()?ink.dress():HONEY);
                    d.pop();
                }
                d.pop();
            }
        }
        for(int j=0;j<LENGTH;j++){
            int u=s*u(j),v=v(s,j);
            boolean seen=steps(bits,s)>j,active=invited(bits,s) && steps(bits,s)==j;
            d.push(u,1.024,v);
            int tone=seen?JADE:active?HONEY:ink.dress();
            if(active){
                glow(d);
                double a=t*.107+j;
                d.push(0,2.51+.146*sin(a),0).yaw(.077*t);
                for(int n=0;n<2;n++){
                    d.yaw(PI/2);
                    stone(d,ink.cheek(),0,0,0,.744,.933);
                    halo(d,.597,.078,15);
                }
                d.pop();
                for(int i=0;i<5;i++){
                    double h=(t*.031+i*.2)%1;
                    d.push(.639*cos(a+h*PI),h*2.133,.639*sin(a+h*PI)).lean(a);
                    d.box(0,0,0,.096,.202,.092,i%2==0?JADE:HONEY);
                    d.pop();
                }
            }
            d.push(0,0,0).tip(-PI/2).lean(t*(active?.074:.008)+j);
            halo(d,active?1.286:.766,.069,16);
            for(int i=0;i<6;i++){
                d.lean(PI/3);
                plume(d,tone,HONEY,0,.052,0,0,.624,.014,.312,.266,false);
            }
            d.pop();
            d.pop();
            d.stallLight(night);
        }
    }
}
