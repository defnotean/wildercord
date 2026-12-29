package dev.wildercord.client.monster;

import dev.wildercord.client.render.BeastRig;
import dev.wildercord.client.render.EncounterRenderer;
import dev.wildercord.client.trials.BedrockGeoRig;
import dev.wildercord.monster.FaultSands;
import dev.wildercord.monster.SandmawWyrm;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import static dev.wildercord.monster.SandmawRules.*;

/** The whole stack arches toward the bite. Tunnelling and the buried
 * part of a breach show through the surface disturbance alone. */
public final class SandmawWyrmRenderer extends EncounterRenderer<SandmawWyrm> {
    public SandmawWyrmRenderer(EntityRendererProvider.Context context) {
        super(context,"sandmaw_wyrm",.91F,1.38F);
    }

    /** The three fans pivot at one buried throat. Only turn in the
     * eight quiet ticks between volleys. Shift the forward stack back
     * around the fixed nozzle as the creature changes its bearing. */
    record Aim(float yaw, BeastRig.Action action) {}

    static Aim grit(org.joml.Vector3fc lock,boolean hot,float elapsed) {
        int count=hot?3:1;
        float elapsedGout=Mth.clamp(elapsed,0,(count-1)*SPIT_GOUT);
        float phase=elapsedGout/SPIT_GOUT;
        int volley=(int)phase;
        float turn=Mth.clamp(phase*2-2*volley-1,0,1);
        turn=turn*turn*(3-2*turn);
        float yaw=lock.y()-(hot?(volley-1+turn)*(float)SPIT_FAN:0);
        float fade=Mth.clamp((elapsed-(count-1)*SPIT_GOUT-8)/12,0,1);
        float weight=1-fade*fade*(3-2*fade);
        float shift=weight*Mth.clamp((elapsed+4)/3,0,1)*1.12F*16/.91F;
        float sweep=(float)Math.toRadians(lock.x()-yaw);
        var offset=new BedrockGeoRig.Shift("foot",shift*Mth.sin(sweep),0,shift*(1-Mth.cos(sweep)));
        return new Aim(yaw,new BeastRig.Action("grit",.25F+lock.z()/360F,weight,offset));
    }

    static BeastRig.Action gulp(float age,int tell) {
        // The server changes to GULPED or CHOKING on the landing
        // tick. Hold the bite over the mark going into that handoff.
        float impact=BedrockGeoRig.strikeTime(age,tell+GULP_PLUNGE-1);
        return new BeastRig.Action("plunge",impact,Mth.clamp(age/3,0,1));
    }

    @Override protected float getShadowRadius(View s) {
        return super.getShadowRadius(s)*s.opacity;
    }

    @Override protected void animate(SandmawWyrm e,View s,float partial) {
        float t=e.since(partial);
        int m=e.move(), tell=e.tell();
        boolean hot=e.roused();
        s.glow=(hot?.91F:.61F)+Mth.sin(s.ageInTicks*.21F)*.09F;
        s.gaze=.57F+.36F*Mth.cos(s.ageInTicks*.26F);
        if(m==BURROW || m==RUMBLE || m==BREACH && t<tell) {
            s.opacity=0;
            return;
        }
        if(m==IDLE)return;
        var form=FaultSands.of(m,hot);
        if(form!=null) {
            s.action=BeastRig.beat(form,t);
            return;
        }

        float at=BedrockGeoRig.strikeTime(t,tell);
        float weight=Math.min(1,t/3);
        float pulse=Mth.sin(t*.42F);
        switch(m) {
            case DIVE -> {
                float dive=Mth.clamp(t/(DIVE_TICKS*.63F),0,1);
                at=.62F+.46F*dive;
                s.offset=-4.5F*dive*dive;
                if(dive>=1)s.opacity=0;
            }
            case ERUPT -> {
                float rise=Mth.clamp(t/6,0,1);
                s.offset=-4.22F*(1-rise)*(1-rise);
                at=.67F+rise*.33F+Math.max(0,t-6)*.051F;
                weight=1;
            }
            case GULP -> {
                s.action=gulp(t,tell);
                return;
            }
            case GULPED,CHOKING,STUCK,BEACHED -> {
                at=.94F+.08F*pulse;
                if(m==CHOKING || m==GULPED) {
                    at=Math.min(at,.4F+.18F*t);
                    weight=1;
                    if(m==CHOKING)s.roll=5*pulse;
                }
            }
            case THRASH -> {
                at=.83F+.19F*pulse;
                s.roll=17*Mth.cos(t*.56F);
            }
            case SINKHOLE -> {
                float snap=tell+(hot?ROUSED_SINK_PULL:SINK_PULL);
                if(t<tell)at=t*.65F/Math.max(1,tell);
                else if(t<snap-SINK_MARK)at=.68F+.11F*pulse;
                else if(t<snap)at=1-.32F*(snap-t)/SINK_MARK;
                else at=1+(t-snap)*.042F;
                s.roll=pulse*7;
            }
            case SPIT -> {
                if(t>=tell-4) {
                    var flow=grit(e.gritBearing(),hot,t-tell);
                    s.yaw=Mth.rotLerp(Mth.clamp((t-tell+4)/3,0,1),s.yaw,flow.yaw);
                    s.action=flow.action;
                    return;
                }
            }
            case GEYSER -> {
                int pace=hot?ROUSED_GEYSER_EVERY:GEYSER_EVERY;
                int count=hot?ROUSED_GEYSER_COUNT:GEYSER_COUNT;
                float end=tell+pace*(count-1);
                if(t>=tell)at=t>=end?1+(t-end)*.05F:1-.22F*Mth.sin((t-tell)%pace/pace*Mth.PI);
            }
            case BREACH -> {
                float flight=Mth.clamp((t-tell)/BREACH_FLIGHT,0,1);
                at=.49F+flight*.51F;
                s.pitch=flight*22-10;
                s.offset=-2.5F*(1-Mth.clamp(flight*6,0,1));
            }
            default -> {}
        }
        s.action=new BeastRig.Action("m"+m,at,weight);
    }
}
