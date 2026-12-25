package dev.wildercord.aura.world;

import dev.wildercord.aura.AuraFxRules;
import dev.wildercord.aura.MasterFormMovement;
import dev.wildercord.cast.Light;
import dev.wildercord.combat.StrikeCue;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** One admission of a school form. Alternating beats can refer back to the
 * original target without following a player who has already dodged. */
final class SchoolExchange {
    final SchoolForms.Form form;
    private final Vec3 start, bearing, mark;
    private StrikeCue cue;
    private Vec3 step, flank;
    private final SchoolCadence tempo;
    private int index;

    SchoolExchange(SchoolForms.Form form, SwordMaster master, LivingEntity target) {
        this.form=form;
        tempo=SchoolCadence.of(MastersRules.schoolId(form.school()));
        start=master.position();
        bearing=master.flatLook();
        mark=new Vec3(target.getX(),start.y,target.getZ());
    }

    SchoolForms.Beat beat() { return form.beats().get(index); }

    void warn(SwordMaster master, ServerLevel level, LivingEntity target, int next) {
        index=next;
        var beat=beat();
        var anchor=beat.anchor();
        boolean first=anchor==SchoolForms.Anchor.BASE || anchor==SchoolForms.Anchor.MARK;
        if (!first) master.faceTarget(target);
        var origin=switch(anchor) {
            case BASE -> start;
            case MARK -> mark;
            case FOOT -> master.position();
            case AIM -> new Vec3(target.getX(),master.getY(),target.getZ());
        };
        Vec3 aim=first?bearing:master.flatLook();
        cue=new StrikeCue(origin,aim,beat.field());
        step=cue.point(beat.across(),beat.advance(),0).subtract(origin);
        flank=new Vec3(-aim.z,0,aim.x).scale(beat.backhand()?-1:1);
        int color=master.auraColor();
        cue.warn(level,color,beat.tell());
        sign(level,master,color,beat);

        if (anchor==SchoolForms.Anchor.AIM || anchor==SchoolForms.Anchor.MARK)
            Light.ray(level,origin.add(0,.12,0),origin.add(0,1.2,0),color,.035,beat.tell());
    }

    private void sign(ServerLevel level,SwordMaster master,int color,SchoolForms.Beat beat) {
        // Signs on the fighter are separate from the ground boundaries.
        // Each is short, contained, and leaves the counter space clear.
        var hilt=master.position().add(0,1.27,0);
        var axis=cue.forward();
        var right=new Vec3(-axis.z,0,axis.x);
        var up=new Vec3(0,1,0);
        var crest=hilt.add(0,1.21,0);
        int life=beat.tell();
        switch(form.school()) {
            case MastersRules.EMBER -> {
                for(int sign=-1;sign<=1;sign++) {
                    var p=hilt.add(right.scale(.69*sign));
                    Light.ray(level,p,p.add(right.scale(.21*sign)).add(0,sign==0?1.39:.89,0),color,.083,life);
                }
            }
            case MastersRules.GALE -> {
                for(int s : new int[]{-1,1})
                    Light.slash(level,hilt.add(0,s*.32,0),up,axis.scale(s),color,.96,2.98,.09,life-2,life);
            }
            case MastersRules.STONE -> {
                for(int s : new int[]{-1,1}) {
                    var p=master.position().add(right.scale(.86*s));
                    Light.ray(level,p,p.add(0,1.22,0),color,.133,life);
                }
            }
            case ElementalMasters.RIME -> {
                for(int i=0;i<3;i++) {
                    double a=i*Math.PI/3;
                    var d=right.scale(Math.cos(a)*.42).add(0,Math.sin(a)*.42,0);
                    Light.ray(level,crest.subtract(d),crest.add(d),color,.07,life);
                }
            }
            case ElementalMasters.THUNDER -> {
                var p=crest.add(right.scale(.41));
                Light.ray(level,p.add(0,.47,0),crest.add(0,-.09,0),color,.11,life);
                Light.ray(level,crest.add(0,-.09,0),p,color,.087,life);
                Light.ray(level,p,crest.add(0,-.62,0),color,.1,life);
            }
            case ElementalMasters.VERDANT -> {
                for(int s : new int[]{-1,1}) {
                    var tip=crest.add(right.scale(.72*s)).add(0,-.39,0);
                    Light.slash(level,tip,axis,right.scale(s),color,.42,2.64,.074,life-2,life);
                }
            }
            case ElementalMasters.HOLLOW -> {
                Light.ring(level,crest,axis,color,.68,.21,.112,life);
                Light.orb(level,crest,color|Light.DARK,.27,life);
            }
            case MastersPackB.STARLIT -> {
                for(int s : new int[]{-1,1}) {
                    var p=crest.add(right.scale(.68*s)).add(0,-.26,0);
                    Light.orb(level,p,color,.126,life);
                    Light.ray(level,p,crest,color,.054,life);
                }
                Light.orb(level,crest,color,.22,life);
            }
            case MastersPackB.HOURGLASS -> {
                for(int s : new int[]{-1,1}) {
                    var p=crest.add(0,.37*s,0);
                    var side=right.scale(.29);
                    Light.ray(level,p.add(side),p.subtract(side),color,.072,life);
                    Light.ray(level,p.add(side),crest.add(0,-.37*s,0).subtract(side),color,.056,life);
                }
            }
            case MastersPackB.CRIMSON -> {
                for(int s : new int[]{-1,1})
                    Light.slash(level,hilt,axis,right.scale(s),color,1.12,1.87,.135,life-1,life);
            }
            case MethodsAMasters.TIDE -> {
                for(int i=0;i<3;i++) Light.ring(level,master.position().add(0,.21+i*.27,0),up,
                    color,1.25-i*.27,.24,.061,life-i);
            }
            case MethodsAMasters.IRON -> {
                var p=crest.add(0,.16,0);
                Light.ray(level,crest.add(0,-.57,0),p,color,.096,life);
                Light.ray(level,p.add(right.scale(.38)),p.subtract(right.scale(.38)),color,.21,life);
            }
            case MethodsAMasters.DUNE -> {
                Light.slash(level,crest,axis,up.scale(-1),color,.47,3.83,.122,life-2,life);
                Light.orb(level,crest.add(right.scale(.22)),color,.11,life);
            }
            case MethodsBMasters.ECHO -> {
                for(int i=0;i<3;i++) Light.ring(level,crest.add(axis.scale(.2*i)),axis,color,
                    .57-.17*i,.06+.08*i,.062,life);
            }
            case MethodsBMasters.DAWN -> {
                Light.orb(level,crest,color,.33,life);
                Light.ray(level,crest.add(right.scale(.88)),crest.subtract(right.scale(.88)),color,.049,life);
            }
            case MethodsBMasters.VENOM -> {
                for(int s : new int[]{-1,1}) {
                    var p=crest.add(right.scale(.39*s));
                    Light.ray(level,p,p.add(right.scale(-.21*s)).add(0,-.65,0),color,.092,life);
                }
            }
        }
    }

    /** Integrate one slice of the committed path. A missed or blocked
     * step never teleports the master forward on the next server tick. */
    Vec3 step(int remaining) {
        double t=beat().tell();
        double from=1-(remaining+1)/t, to=1-remaining/t;
        return step.scale(tempo.progress(to)-tempo.progress(from))
            .add(flank.scale(tempo.arc(to)-tempo.arc(from)));
    }

    boolean hits(LivingEntity player) { return cue.hits(player); }

    void release(ServerLevel level, SwordMaster master) {
        int color=master.auraColor();
        cue.release(level,color);
        // Echo and Hourglass point back at the original strike. Starlit
        // calls the point down from above. Tide lifts a lip of foam.
        switch (form.school()) {
            case MastersPackB.STARLIT -> {
                var at=cue.origin();
                Light.ray(level,at.add(0,7,0),at.add(0,.12,0),color,.21,5);
                Light.orb(level,at.add(0,.5,0),color,.68,5);
            }
            case MastersPackB.HOURGLASS, MethodsBMasters.ECHO -> {
                Light.ray(level,master.position().add(0,1,0),cue.origin().add(0,.14,0),color,.09,5);
                Light.groundRing(level,cue.origin(),color,1.6,.21,.08,5);
            }
            case MethodsAMasters.TIDE -> Light.ring(level,cue.origin().add(0,.83,0),
                cue.forward(),color,.49,2.08,.085,7);
            case ElementalMasters.THUNDER -> Light.ray(level,master.position().add(0,1.5,0),
                cue.point(0,3,.34),color,.16,4);
            case MethodsBMasters.DAWN -> Light.orb(level,master.position().add(0,2.36,0),color,.86,6);
            default -> { }
        }
    }

    AuraFxRules.Stroke trail() {
        return switch (beat().motion()) {
            case KITE, STOKE, BLOOM, ZENITH, SALUTE, DAYBREAK -> AuraFxRules.Stroke.RISING;
            case PILE_DRIVER, FIREBRAND, COMET, HAMMER, ROD -> AuraFxRules.Stroke.FALLING;
            case STING, NEEDLE, RAM, BUTTRESS, CHIME -> AuraFxRules.Stroke.THRUST;
            case WRAITH, QUICKDRAW, UNWIND, REEL -> AuraFxRules.Stroke.DRAW;
            case SANDSKATE, SOW, COIL -> AuraFxRules.Stroke.LOW;
            case PINWHEEL, SHATTER, BREAKER, RESONATE, MIRAGE -> AuraFxRules.Stroke.SWEEP;
            default -> AuraFxRules.Stroke.CUT;
        };
    }

    /** Apply movement or a short condition only on a damaging hit. No
     * control effect reaches spectators, parried hits or a departed player. */
    void afterHit(SwordMaster master,ServerPlayer player) {
        if (!player.isAlive() || !master.canHarmParticipant(player)) return;
        var away=player.position().subtract(master.position()).multiply(1,0,1).normalize();
        switch (beat().motion()) {
            case REEL -> impulse(player,away.scale(-.51));
            case BREAKER -> impulse(player,away.scale(.41).add(0,.16,0));
            case RAM, BUTTRESS -> impulse(player,away.scale(.58).add(0,.12,0));
            case KITE, PINWHEEL -> impulse(player,away.scale(.26).add(0,.34,0));
            case BLOOM, SHATTER, UNWIND -> player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,19,0,false,true),master);
            case STING -> player.addEffect(new MobEffectInstance(MobEffects.POISON,28,0,false,true),master);
            case ZENITH, SALUTE -> player.addEffect(new MobEffectInstance(MobEffects.GLOWING,60,0,false,true),master);
            default -> { }
        }
    }

    private static void impulse(ServerPlayer player,Vec3 by) {
        MasterFormMovement.begin(player,2);
        player.setDeltaMovement(player.getKnownMovement().add(by));
        player.needsSync=true;
        player.connection.send(new ClientboundSetEntityMotionPacket(player));
    }
}
