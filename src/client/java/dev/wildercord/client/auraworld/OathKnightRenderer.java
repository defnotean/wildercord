package dev.wildercord.client.auraworld;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.aura.world.OathForm;
import dev.wildercord.aura.world.KnightPass;
import dev.wildercord.aura.world.OrderDrill;
import dev.wildercord.world.sites.oathhold.KnightBeat;
import dev.wildercord.client.render.BeastRig;
import dev.wildercord.client.render.EncounterRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;

/** Both the living suit and its momentary intent use the authored rig. */
public final class OathKnightRenderer<T extends Mob & OathForm.Knight> extends EncounterRenderer<T> {
    private static final class KnightView extends View {
        float preview,phase;
        double along;
        int tint;
        String steel;
    }
    public OathKnightRenderer(EntityRendererProvider.Context context,OathForm.House house) {
        super(context,house.model,1,house==OathForm.House.BASTION?.88F:.61F);
    }
    @Override public View createRenderState(){return new KnightView();}
    @Override protected AABB cullingBounds(T e,float partial){
        return super.cullingBounds(e,partial).inflate(6,3,6);
    }
    @Override protected void animate(T knight,View v,float partial) {
        KnightView s=(KnightView)v;
        s.preview=-1;
        s.glow=knight.empowered()?.82F:.46F;
        s.gaze=.99F;
        if(knight.move()<=0){
            if(knight.isSleeping()){
                var bed=knight.getBedOrientation();
                if(bed!=null)s.yaw=bed.toYRot();
                knight.getSleepingPos().ifPresent(at->{
                    var state=knight.level().getBlockState(at);
                    if(state.getBlock() instanceof net.minecraft.world.level.block.AbstractBedBlock b)
                        b.getSleepHeight(state,knight.level(),at).ifPresent(h->{
                            s.x=at.getX()+.5;s.y=at.getY()+h+.125;s.z=at.getZ()+.5;
                        });
                });
                s.action=new BeastRig.Action("bunk",s.ageInTicks/20,1);
                s.scale=.807F;s.walking=false;s.gaze=s.glow=0;
                return;
            }
            long shift=KnightBeat.pose(knight);
            if(shift!=0 && !s.walking){
                float t=(knight.level().getGameTime()-(shift>>>4)-1+partial)/20F;
                s.action=new BeastRig.Action(KnightBeat.action(shift),Math.max(0,t),1);
                if((shift&15)==3 || (shift&15)==4)s.glow=.16F;
                return;
            }
            var session=OrderDrill.current(knight);
            if(session!=null && knight.isAlive()){
                var pass=KnightPass.of(knight.house());
                float age=knight.level().getGameTime()-session.start()-1+partial;
                var mark=pass.mark(knight.house(),age);
                var origin=mark.in(session.court());
                double x=origin.x-s.x,z=origin.z-s.z;
                if(x*x+z*z<4 && age<pass.duration()+4){
                    // Set the snapshot before the renderer samples the ground
                    // so the shadow travels with the suit on fast entries.
                    s.x=origin.x;
                    s.z=origin.z;
                    s.yaw=mark.yaw();
                    s.walking=false;
                    s.action=new BeastRig.Action("yard",Mth.clamp(age,0,pass.duration())/20F,1);
                    s.glow+=.49F*pass.flash(age);
                }
            }
            return;
        }
        OathForm form=knight.form();
        float age=Math.max(0,knight.elapsed(partial));
        int tell=knight.tell();
        s.yaw=knight.getYRot();
        if(form.stagger()){
            s.action=new BeastRig.Action("m"+knight.move(),Math.min(1.57F,age/9),Mth.clamp(age/2,0,1));
            s.glow=.19F;
            return;
        }
        if(form.brace()){
            float response=knight.answer(partial);
            if(!form.counter() || response<0) {
                s.action=new BeastRig.Action("guard",Math.min(1.45F,age/(1+tell)),Mth.clamp(age/3,0,1));
                s.glow=.89F;
                return;
            }
            age=response;
            tell=OathForm.ANSWER_TELL;
        }
        s.action=new BeastRig.Action("m"+knight.move(),form.time(age,tell),Mth.clamp(age/3,0,1));
        if(!form.damage())return;
        int i=form.stroke(age,tell);
        float go=form.start(tell,i),until=go-age;
        if(until<=-form.span() && i+1<form.strokes()){
            go=form.start(tell,++i);
            until=go-age;
        }
        s.glow+=.44F*Mth.clamp(1-Math.abs(until)/9,0,1);
        if(until<=0 || form.bone(i)==null)return;
        float t=Mth.clamp(1-until/(i==0?tell:form.gap()),0,1);
        if(t<=.065F)return;
        s.phase=t;
        float future=go+form.span()*Mth.clamp(.11F+(t-.14F)*.82F,.11F,.81F);
        s.preview=form.time(future,tell);
        s.along=OathForm.direction(s.yaw).clear(knight,form.distance(future,tell)-form.distance(age,tell));
        s.tint=form.house().tint;
        s.steel=form.bone(i);
    }

    @Override public void submit(View v,PoseStack stack,SubmitNodeCollector collector,CameraRenderState camera){
        KnightView s=(KnightView)v;
        super.submit(v,stack,collector,camera);
        if(s.isInvisible || s.deathTime>0 || s.preview<0)return;
        double yaw=s.yaw*Math.PI/180;
        stack.pushPose();
        stack.translate(-Math.sin(yaw)*s.along,.03,Math.cos(yaw)*s.along);
        int a=(int)(55*Mth.clamp((s.phase-.065F)*5,0,1)*Mth.clamp((1-s.phase)*6,0,1));
        s.model.echo(stack,collector,s.yaw,s.scale,s.action.clip(),s.preview,(a<<24)|s.tint,
            s.steel,((a*3)<<24)|(s.tint|0x4d453c));
        stack.popPose();
    }
}
