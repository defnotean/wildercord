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
    private Vec3 step;
    private int index;

    SchoolExchange(SchoolForms.Form form, SwordMaster master, LivingEntity target) {
        this.form=form;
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
        step=cue.point(beat.across(),beat.advance(),0).subtract(origin).scale(1.0/beat.tell());
        int color=master.auraColor();
        cue.warn(level,color,beat.tell());
        if (anchor==SchoolForms.Anchor.AIM || anchor==SchoolForms.Anchor.MARK)
            Light.ray(level,origin.add(0,.12,0),origin.add(0,1.2,0),color,.035,beat.tell());
    }

    Vec3 step() { return step; }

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
