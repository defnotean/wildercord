package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;


import dev.wildercord.world.sites.oathhold.RunningSilk;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/** A piece of the dance travels on the wearer's shoulder, wakes up
 * at a hard hit and dives in front of its partner for one turn.
 * There is no interaction box, target or extra ticket in the world. */
final class ShoulderDragon {
    private ShoulderDragon(){}
    static void submit(LevelRenderContext c,Minecraft mc,Identifier mat){
        var eye=c.levelState().cameraRenderState;
        float f=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        double t=mc.level.getGameTime()+f;
        for(var who:mc.level.players()){
            int side=RunningSilk.pet(who);
            if(side==0 || who.isSpectator() || who.isInvisible() || !who.isAlive() || who.isSleeping())continue;
            boolean own=who==mc.getCameraEntity(),pilot=own && eye.isFirstPerson;
            var pos=who.getPosition(f);
            double dist=pos.distanceToSqr(eye.pos);
            if(dist>49*49 || !pilot && !eye.cullFrustum.isVisible(who.getBoundingBox().inflate(2)))continue;
            // A stationary player can turn the head without turning the body.
            // In that view the nearer shoulder would hide the little dragon.
            double yaw=toRadians(own?-Mth.rotLerp(f,who.yRotO,who.getYRot()):
                -Mth.rotLerp(f,who.yBodyRotO,who.yBodyRot));
            double age=t-RunningSilk.last(who);
            double jump=span(age,0,9,39,58);
            double speed=clamp(who.getDeltaMovement().horizontalDistance()*3,0,1);
            // Leave both the crosshair and the hand free. The owner
            // sees the guard in the world when looking over a shoulder.
            double z=-.416-.57*speed;
            double x=side*(.872+.106*sin(t*.084)+.377*jump);
            if(!pilot){
                double angle=PI*2*step(age,0,55);
                double r=x*cos(angle)+z*sin(angle);
                z=z*cos(angle)-x*sin(angle);
                x=r;
            }else x+=side*.312;
            double h=who.getEyeHeight()-.183+.141*sin(.129*t)+.478*jump;
            var off=new Vec3(x,h,z).yRot((float)yaw).add(pos).subtract(eye.pos);
            var stack=c.poseStack();
            stack.pushPose();
            stack.translate(off.x,off.y,off.z);
            c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(mat),(pose,ink)->{
                var d=new FairPaint(pose,ink,true);
                d.push(0,0,0).yaw(yaw+PI*.5).scale(.116+.031*jump);
                pet(d,t,side,jump,dist<19*19);
                d.pop();
            });
            stack.popPose();
        }
    }

    static void pet(FairPaint d,double t,int side,double jump,boolean near){
        var coat=MasqueHead.of(side);
        var bones=new Vector3f[7];
        double phase=t*.173;
        for(int j=1;j<bones.length;j++){
            float y=(float)(.586*(sin(phase-1.013*j)-sin(phase-1.013))-.29*j+.091);
            float z=(float)(.742*sin(phase*.714-j*.83)+side*.164*j);
            bones[j]=new Vector3f((j-1)*1.574F,y,z);
        }
        var m=new MasqueTrain(coat,bones);
        m.body(d,1,6,t,false,true);
        d.push(0,bones[1].y,bones[1].z).yaw(side*.295+.271*sin(.684*phase))
            .lean(.18*cos(phase)-.216*jump);
        coat.face(d,t,near && jump>0);
        d.pop();
        if(jump>.02){
            d.push(0,0,0).yaw(PI*.5).scale(jump).lean(t*.217);
            halo(d,3.25,.162,20);
            for(int i=0;i<8;i++){
                d.lean(PI/4);
                stone(d,i%2==0?coat.blaze():LIGHT,0,3.22,0,.54,.913);
            }
            d.pop();
        }
    }
}
