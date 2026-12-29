package dev.wildercord.client.oathhold;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BellBlockEntity;
import net.minecraft.world.phys.AABB;

import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The three strands from the rope maker's book and the hanging nets
 * above the weigh bell. The anchor points also exist in older yards. */
final class HarbourRigging {
    private HarbourRigging(){}
    private static final int IVORY=0xfff2cd, SEA=0x4fc4c9, RUST=0xf35b33;
    private static final int[] STRAND={IVORY,RUST,SEA}, SIDES={-1,1};

    static void submit(LevelRenderContext ctx,Minecraft mc,BlockPos home,Identifier mat,double t,boolean night){
        var cam=ctx.levelState().cameraRenderState;
        var eye=cam.pos;
        boolean tower=eye.z<home.getZ();
        var origin=home.offset(tower?862:540,0,tower?-241:241);
        double x=origin.getX()+.5,y=origin.getY(),z=origin.getZ()+.5;
        double range=eye.distanceToSqr(x,y+6,z);
        if(range>55*55 || !cam.cullFrustum.isVisible(new AABB(x-9,y+1,z-5,x+9,y+13,z+5)))return;
        var level=mc.level;
        if(!level.hasChunkAt(origin))return;
        double pulse=0;
        if(tower){
            var bell=origin.offset(0,4,4);
            if(!level.hasChunkAt(bell) || !(level.getBlockEntity(bell) instanceof BellBlockEntity b))return;
            for(int s:SIDES)for(int v:SIDES){
                var hook=origin.offset(8*s,7,v*4);
                if(!level.hasChunkAt(hook) || !level.getBlockState(hook).is(STRIPPED_SPRUCE_WOOD))return;
            }
            if(b.shaking){
                double beat=b.ticks+t-floor(t);
                pulse=sin(beat*.84)*exp(-beat*.097);
            }
        }else{
            if(!level.getBlockState(origin.offset(0,11,-2)).is(GOLD_BLOCK))return;
            for(int s:SIDES){
                var loom=origin.offset(3*s,1,-4);
                if(!level.hasChunkAt(loom) || !level.getBlockState(loom).is(LOOM) ||
                        !level.getBlockState(loom.above()).isAir())return;
            }
        }
        var stack=ctx.poseStack();
        stack.pushPose();
        stack.translate(x-eye.x,y-eye.y,z-eye.z);
        double ring=pulse;
        boolean fine=range<26*26;
        ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(mat),(pose,out)->{
            var d=new FairPaint(pose,out);
            d.stallLight(night);
            if(tower)nets(d,t,ring,fine);
            else wheel(d,fine);
        });
        stack.popPose();
    }

    // Three separate bobbins feed the fairlead over the gold hub.
    // At the far side of the wheel they wind down onto one larger drum.
    private static void wheel(FairPaint d,boolean fine){
        d.faceLight(true);
        d.push(0,11.5,-2.485).tip(-PI/2);
        turn(d,fine?16:8,COPPER,-.04,.43,.173,.392,.237,.405,.264,.314,.303,0);
        rim(d,.211,.389,.068,.049,GOLD,fine?16:8);
        d.pop();
        for(int i=0;i<3;i++){
            double x=-3+(i-1)*.313,u=(i-1)*.252;
            d.push(x,2,-4);
            spool(d,.137,STRAND[i],fine);
            d.pop();
            d.line(x,2.802,-4,u,11.382,-2.727,.051,STRAND[i]);
            double a=u,b=11.384,c=-2.728;
            int segments=fine?48:18;
            for(int n=1;n<=segments;n++){
                double f=(double)n/segments,r=(i/3.+4*f)*PI*2;
                double px=3*f+.093*cos(r),py=11.31-8.55*f,pz=-2.737-1.263*f+.092*sin(r);
                d.line(a,b,c,px,py,pz,.064,STRAND[i]);
                a=px;b=py;c=pz;
            }
        }
        d.push(3,2,-4);
        spool(d,.422,IVORY,fine);
        d.pop();
    }

    private static void spool(FairPaint d,double r,int shade,boolean fine){
        int steps=fine?10:6;
        turn(d,steps,OXIDE,-.01,r,.083,r,.092,r*.45,.7,r*.45,.74,r,.819,r,.819,0);
        turn(d,steps,shade,.088,r*.82,.31,r*.91,.686,r*.795);
        if(fine)for(int j=0;j<4;j++)rim(d,.17+j*.139,r*(j==1?.938:.886),.05,.015,
            shade==IVORY && r>.2?STRAND[j%3]:FairPaint.brighten(shade,58),steps);
        rim(d,.767,r+.005,.041,.017,GOLD,steps);
    }

    // The top corners stay pinned to the two timber outriggers. The
    // weighted hems catch the breeze and tremble when someone rings.
    private static void nets(FairPaint d,double t,double ring,boolean fine){
        int wide=fine?12:8,deep=fine?6:4;
        var knots=new org.joml.Vector3f[wide+1];
        for(int side:SIDES){
            int colour=side<0?RUST:SEA;
            for(int row=0;row<=deep;row++){
                double v=(double)row/deep;
                org.joml.Vector3f last=null,prior=null;
                for(int k=0;k<=wide;k++){
                    double u=(double)k/wide;
                    double z=8*u-4;
                    double x=side*(8+v*(ring*.28+.12*sin(t*.055+u*4.6+side)));
                    double y=7.164-v*(side>0?2.56:2.08)-3.445*u*(1-u);
                    var here=d.pos(x,y,z);
                    if(k>0 && row>0){
                        d.thread(prior,here,.028,IVORY);
                        d.thread(knots[k],last,.029,side<0?0xc89565:0x76a9a3);
                    }
                    if(k>0 && (row==0 || row==deep))d.thread(here,last,.064,side<0?GOLD:COPPER);
                    if(row>0 && (k==0 || k==wide))d.thread(here,knots[k],.063,GOLD);
                    if(row==deep && (k&1)==0){
                        d.box(x,y-.056,z,.188,.298,.326,colour);
                        if(fine)d.box(x,y-.065,z,.199,.073,.357,IVORY);
                    }
                    last=here;
                    prior=knots[k];
                    knots[k]=here;
                }
            }
        }
    }
}
