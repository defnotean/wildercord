package dev.wildercord.aura.world;

import dev.wildercord.aura.AuraFxRules;
import dev.wildercord.aura.MasterFormMovement;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Separate schools commit to a first mark or to a fresh one at
 * the start of each beat. The same steel handles all their contacts. */
final class SchoolExchange {
    final SchoolForms.Form form;
    final MasterLesson.Exchange review;
    private final Vec3 mark;
    private final SchoolCadence tempo;
    private final Vec3 bearing;
    private int index;

    SchoolExchange(SchoolForms.Form form,SwordMaster master,LivingEntity target) {
        this.form=form;
        review=new MasterLesson.Exchange(target.getUUID(),form);
        tempo=SchoolCadence.of(MastersRules.schoolId(form.school()));
        bearing=master.flatLook();
        mark=master.readTurn(target,form.beats().getFirst(),bearing,form.range(),master.readOpening(target,form.combo()));
    }

    SchoolForms.Beat beat() { return form.beats().get(index); }

    SwordApproach line(SwordMaster master,LivingEntity target,int next) {
        index=next;
        var beat=beat();
        var focus=switch(beat.anchor()) {
            case BASE,MARK -> mark;
            case FOOT,AIM -> next==0?mark:master.readTurn(target,beat,bearing,form.range(),
                master.readMark(target,beat.tell(),false));
        };
        return SwordApproach.plan(master.position(),focus,bearing,tempo,beat.tell(),
            beat.across(),beat.advance(),form.range(),beat.backhand());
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
