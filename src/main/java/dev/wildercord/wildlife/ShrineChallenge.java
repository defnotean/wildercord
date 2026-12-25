package dev.wildercord.wildlife;

import dev.wildercord.cast.MoveDeck;
import dev.wildercord.cast.Targets;
import dev.wildercord.combat.EncounterExchange;
import dev.wildercord.wildlife.ShrineCatRules.Variant;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Server-side state for one trial. Start and contact both require a
 * living opponent on this floor. A yield, empty floor or reload drops
 * the exchange, its lock and any pending follow-through. */
final class ShrineChallenge {
    private final ShrineCat guardian;
    private final MoveDeck deck=new MoveDeck(3);
    private @Nullable EncounterExchange active;
    private int rest=27;
    private float bearing;

    ShrineChallenge(ShrineCat cat){guardian=cat;}

    void cancel() {
        if(active!=null) {
            active=null;
            guardian.choreograph(0);
        }
        rest=27;
        deck.clear();
    }

    void tick(ServerLevel level,Player player,@Nullable BlockPos home) {
        if(active!=null){
            int age=(int)guardian.kataAge(0);
            if(age>=active.pattern().duration() || age<0){
                active=null;
                guardian.choreograph(0);
                rest=switch(guardian.variant()) {
                    case YUKI -> 15;
                    case ODIE -> 21;
                    case FREYA -> 17;
                    case KURO -> 11;
                };
                return;
            }
            plant();
            var hit=active.advance(level,guardian,player,age);
            if(hit!=null)strike(level,hit);
            return;
        }

        double d=guardian.position().subtract(player.position()).horizontalDistance();
        var who=guardian.variant();
        double reach=switch(who){
            case YUKI -> 5.8;
            case ODIE -> 7.65;
            case FREYA -> 6.7;
            case KURO -> 5.4;
        };
        guardian.getLookControl().setLookAt(player,42,28);
        if(d>reach && guardian.tickCount%6==0){
            double speed=who==Variant.KURO?1.25:who==Variant.ODIE?.71:.97;
            var center=home==null?guardian.position():Vec3.atBottomCenterOf(home);
            var offset=player.position().subtract(center).multiply(1,0,1);
            if(offset.lengthSqr()<=13*13)guardian.getNavigation().moveTo(player,speed);
            else {
                var ledge=center.add(offset.normalize().scale(12));
                guardian.getNavigation().moveTo(ledge.x,ledge.y,ledge.z,speed);
            }
        }
        if(d<=reach)guardian.getNavigation().stop();
        if(rest>0) { rest--;return; }
        if(!guardian.hasLineOfSight(player))return;
        int move=ShrineKata.choose(who,deck,d,guardian.getHealth()<=guardian.getMaxHealth()*.5,
            guardian.getRandom().nextDouble());
        if(move>0)begin(level,player,home,move);
    }

    void begin(ServerLevel level,Player player,@Nullable BlockPos home,int move){
        var form=ShrineKata.of(guardian.variant(),move);
        if(form==null || active!=null || guardian.getRole()!=ShrineCatRules.ROLE_GUARDIAN)return;
        deck.played(ShrineKata.base(move));
        Vec3 delta=player.position().subtract(guardian.position());
        bearing=delta.horizontalDistanceSqr()<1e-6?guardian.getYRot()
            :(float)Math.toDegrees(Math.atan2(-delta.x,delta.z));
        guardian.setLoafing(false);
        guardian.setOrderedToSit(false);
        guardian.setInSittingPose(false);
        plant();
        guardian.choreograph(move);
        var at=home==null?guardian.position():Vec3.atBottomCenterOf(home);
        int tint=switch(guardian.variant()){
            case YUKI -> 0xb1f795;
            case ODIE -> 0xffc343;
            case FREYA -> 0xffbddd;
            case KURO -> 0xbb81ff;
        };
        active=new EncounterExchange(form,level,guardian,player,at,13.5,tint);
        level.playSound(null,guardian.blockPosition(),switch(guardian.variant()) {
            case YUKI -> SoundEvents.OCELOT_AMBIENT;
            case ODIE -> SoundEvents.CAT_PURR_BABY.value();
            case FREYA -> SoundEvents.BELL_BLOCK;
            case KURO -> SoundEvents.ENDERMAN_TELEPORT;
        },SoundSource.HOSTILE,.94F,ShrineKata.late(move)?1.26F:.89F);
    }

    private void plant(){
        guardian.getNavigation().stop();
        guardian.setDeltaMovement(guardian.getDeltaMovement().multiply(0,1,0));
        guardian.setYRot(bearing);
        guardian.setYHeadRot(bearing);
        guardian.setYBodyRot(bearing);
    }

    private void strike(ServerLevel level,EncounterExchange.Contact hit){
        var who=guardian.variant();
        boolean last=hit.index()+1==active.pattern().beats().size();
        var p=hit.cue().origin();
        level.playSound(null,p.x,p.y,p.z,switch(who) {
            case YUKI -> SoundEvents.PLAYER_ATTACK_SWEEP;
            case ODIE -> SoundEvents.FIRECHARGE_USE;
            case FREYA -> SoundEvents.AMETHYST_CLUSTER_BREAK;
            case KURO -> SoundEvents.CAT_HISS_BABY.value();
        },SoundSource.HOSTILE,1.24F,.78F+.21F*hit.index());
        if(who==Variant.FREYA && last) {
            guardian.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,60,0,true,false));
            guardian.addEffect(new MobEffectInstance(MobEffects.SPEED,60,0,true,false));
        }
        for(Player player:level.players()) {
            if(!player.isAlive() || player.isSpectator() || player.isCreative()
                || Math.abs(player.getY()-guardian.getY())>=5.5 || player.distanceToSqr(guardian)>24*24
                || !Targets.canHarm(guardian,player) || !hit.hits(player) || !guardian.hasLineOfSight(player)) continue;
            var source=who==Variant.FREYA?guardian.damageSources().indirectMagic(guardian,guardian)
                :guardian.damageSources().mobAttack(guardian);
            if(!player.hurtServer(level,source,hit.damage(ShrineCatRules.chillTrialDamage(who,true))))continue;
            hit.impact(guardian,player);
            if(!last)continue;
            switch(who){
                case YUKI -> player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,38,0,false,true),guardian);
                case ODIE -> player.igniteForSeconds(2);
                case FREYA -> player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,30,0,false,true),guardian);
                case KURO -> player.addEffect(new MobEffectInstance(MobEffects.DARKNESS,32,0,false,true),guardian);
            }
        }
    }
}
