package dev.wildercord.aura.world;

import dev.wildercord.world.sites.oathhold.TournamentRound;
import dev.wildercord.compat.McEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Power and status effects. OathCourse verifies geometry before applying either. */
public final class OathboundCombat {
	private OathboundCombat() {}

	/** Only an active assailant is eligible in the street. Preserve the choice of opponent for a formal bout. */
	public static List<LivingEntity> targetsIn(ServerLevel level, LivingEntity self, Vec3 center, double radius) {
		AABB box = new AABB(center, center).inflate(radius, 3.0, radius);
		LivingEntity current = self instanceof Mob mob ? mob.getTarget() : null;
        boolean patrol=self instanceof Mob m && dev.wildercord.world.sites.oathhold.GuardDetail.inService(m);
		return level.getEntitiesOfClass(LivingEntity.class, box, e ->
				e.isAlive() && e != self && !isOathbound(e)
						&& (!patrol || e==current && !dev.wildercord.world.sites.oathhold.OathholdLaw.isProtectedPerson(e)
                            && !(e instanceof Player))
                        && TournamentRound.opponent(self, e) && !TournamentRound.duelist(e)
                        && (!(e instanceof Player human) || !human.isCreative() && !human.isSpectator())
						&& (e instanceof Player p && !p.isCreative() && !p.isSpectator()
						|| e instanceof IronGolem
						|| (current != null && e == current)));
	}

	private static boolean isOathbound(LivingEntity e) {
		return e instanceof OathboundBastion
				|| e instanceof OathboundBladeChampion
				|| e instanceof OathboundHalberdier
				|| e instanceof OathboundBannerMarshal;
	}

	/** Coarse selection geometry retained for range estimates only. */
	public static boolean inVolume(OathboundTechnique t, float yaw, double dx, double dz) {
		double dist = Math.hypot(dx, dz);
		double rad = Math.toRadians(yaw);
		double fx = -Math.sin(rad);
		double fz = Math.cos(rad);
		double along = dx * fx + dz * fz;
		double across = Math.abs(dx * (-fz) + dz * fx);
		double angle = dist < 1.0e-5 ? 0.0 : Math.toDegrees(Math.acos(Mth.clamp((dx * fx + dz * fz) / dist, -1.0, 1.0)));
		return switch (t.shape()) {
			case CONE, MULTI_HIT -> dist <= t.reach() && angle <= t.half();
			case WIDE_ARC -> dist <= t.reach() && angle <= t.half();
			case LINE -> along >= 0.0 && along <= t.reach() && across <= t.half();
			case RADIUS -> dist <= t.reach();
			case RING -> dist <= t.reach() && dist >= t.inner();
			case CROSS -> dist <= t.inner()
					|| (Math.abs(along) <= t.reach() && across <= t.half())
					|| (Math.abs(across) <= t.reach() && Math.abs(along) <= t.half());
			case TWIN_LINE -> Math.abs(along) <= t.reach() && across <= t.half();
			case PULL_RADIUS -> dist <= t.reach();
			case PULL_LINE -> along >= 0.0 && along <= t.reach() && across <= t.half();
			case ORBITAL -> dist <= t.reach() && dist >= t.inner();
		};
	}


    /** Once per target and beat. Only called following an exact swept hit
     * or inside a spell the floor already announced. */
    static <T extends Mob & OathForm.Knight> void impact(ServerLevel level,T self,LivingEntity foe,
                                                      OathForm form,Vec3 origin){
        int m=form.move();
        boolean second=self.empowered();
        var technique=switch(form.house()){
            case BASTION -> OathboundBastionRules.technique(m);
            case CHAMPION -> OathboundBladeChampionRules.technique(m);
            case FALCON -> OathboundHalberdierRules.technique(m);
            case MARSHAL -> OathboundBannerMarshalRules.technique(m);
        };
        double distance=origin.subtract(foe.position()).horizontalDistance();
        double pierce=switch(form.house()){
            case BASTION -> OathboundBastionRules.PIERCE;
            case CHAMPION -> OathboundBladeChampionRules.PIERCE;
            case FALCON -> OathboundHalberdierRules.PIERCE;
            case MARSHAL -> OathboundBannerMarshalRules.PIERCE;
        };
        if(form.closeWork()){
            // A short hit makes room. Keep parry, shield, alliance,
            // armour and hurt cooldown admission in GuardianBite.
            double force=switch(form.house()){
                case BASTION -> 11.0;
                case CHAMPION -> 9.0;
                case FALCON -> 8.0;
                case MARSHAL -> 8.5;
            };
            land(level,self,foe,force*(second?1.15:1),pierce,
                form.house()==OathForm.House.BASTION?1.04:.66,origin,.085);
            return;
        }
        if(technique!=null){
            double damage=technique.damage()*(second?1.15:1.0);
            // The two new second cuts share the original power budget.
            if(form.strokes()>technique.hits())damage*=.68;
            double rise=technique.effect()==OathboundTechnique.Effect.LAUNCH?0:technique.lift();
            if(!land(level,self,foe,damage,pierce,technique.knockback(),origin,rise))return;
            applyEffect(self,foe,technique);
            if(technique.shape()==OathboundTechnique.Shape.PULL_LINE ||
               technique.shape()==OathboundTechnique.Shape.PULL_RADIUS)
                pull(level,self,foe,technique.speed()>0?technique.speed():.9);
            return;
        }
        switch(form.house()){
            case BASTION -> {
                double mult=second?OathboundBastionRules.EMPOWERED_DAMAGE_MULT:1;
                switch(m){
                    case OathboundBastionRules.SHIELD_RAM ->
                        land(level,self,foe,mult*OathboundBastionRules.RAM_DAMAGE,pierce,OathboundBastionRules.RAM_KNOCKBACK,origin,.35);
                    case OathboundBastionRules.ANVIL_SLAM ->
                        land(level,self,foe,OathboundBastionRules.anvilShockwaveDamage(distance,second),pierce,1.15,origin,OathboundBastionRules.ANVIL_LIFT);
                    case OathboundBastionRules.SHIELD_BASH -> {
                        if(land(level,self,foe,mult*OathboundBastionRules.BASH_DAMAGE,pierce,OathboundBastionRules.BASH_KNOCKBACK,origin,.25))
                            foe.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,OathboundBastionRules.BASH_SLOW_TICKS,1),self);
                    }
                    case OathboundBastionRules.MACE_CLEAVE ->
                        land(level,self,foe,mult*OathboundBastionRules.CLEAVE_DAMAGE,pierce,OathboundBastionRules.CLEAVE_KNOCKBACK,origin,.18);
                }
            }
            case CHAMPION -> {
                double mult=second?OathboundBladeChampionRules.EMPOWERED_DAMAGE_MULT:1;
                switch(m){
                    case OathboundBladeChampionRules.WRATHFUL_RIPOSTE ->
                        land(level,self,foe,mult*OathboundBladeChampionRules.RIPOSTE_COUNTER_DAMAGE,pierce,
                            OathboundBladeChampionRules.RIPOSTE_COUNTER_KNOCKBACK,origin,.14);
                    case OathboundBladeChampionRules.CRESCENT_CLEAVE ->
                        land(level,self,foe,mult*OathboundBladeChampionRules.CRESCENT_DAMAGE,pierce,OathboundBladeChampionRules.CRESCENT_KNOCKBACK,origin,.12);
                    case OathboundBladeChampionRules.POMMEL_BREAK -> {
                        OathboundBladeChampion.shatterShield(level,foe);
                        if(land(level,self,foe,mult*OathboundBladeChampionRules.POMMEL_DAMAGE,pierce,OathboundBladeChampionRules.POMMEL_KNOCKBACK,origin,.16))
                            foe.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,OathboundBladeChampionRules.POMMEL_SLOW_TICKS,1),self);
                    }
                    case OathboundBladeChampionRules.GUILLOTINE_SLAM -> {
                        double base=distance<=OathboundBladeChampionRules.GUILLOTINE_CLOSE_RADIUS ?
                            OathboundBladeChampionRules.GUILLOTINE_CLOSE_DAMAGE:OathboundBladeChampionRules.GUILLOTINE_LINE_DAMAGE;
                        land(level,self,foe,mult*base,pierce,OathboundBladeChampionRules.GUILLOTINE_KNOCKBACK,origin,.31);
                    }
                }
            }
            case FALCON -> {
                double mult=second?OathboundHalberdierRules.EMPOWERED_DAMAGE_MULT:1;
                switch(m) {
                    case OathboundHalberdierRules.TEMPEST_WHIRL ->
                        land(level,self,foe,mult*OathboundHalberdierRules.WHIRL_DAMAGE,pierce,OathboundHalberdierRules.WHIRL_KNOCKBACK,origin,.24);
                    case OathboundHalberdierRules.SHADOWSTEP_THRUST ->
                        land(level,self,foe,mult*OathboundHalberdierRules.THRUST_DAMAGE,pierce,OathboundHalberdierRules.THRUST_KNOCKBACK,origin,.18);
                    case OathboundHalberdierRules.HOOK_AND_REAP -> {
                        if(land(level,self,foe,mult*OathboundHalberdierRules.HOOK_DAMAGE,pierce,0,origin,.24)){
                            pull(level,self,foe,OathboundHalberdierRules.HOOK_PULL_SPEED);
                            foe.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,OathboundHalberdierRules.HOOK_SLOW_TICKS,1),self);
                        }
                    }
                    case OathboundHalberdierRules.SKY_VAULT_CRASH ->
                        land(level,self,foe,OathboundHalberdierRules.crashDamage(distance,second),pierce,OathboundHalberdierRules.CRASH_KNOCKBACK,origin,.37);
                }
            }
            case MARSHAL -> {
                double mult=second?OathboundBannerMarshalRules.EMPOWERED_DAMAGE_MULT:1;
                switch(m){
                    case OathboundBannerMarshalRules.SOLAR_AEGIS_GUARD ->
                        land(level,self,foe,mult*OathboundBannerMarshalRules.COUNTER_DAMAGE,pierce,OathboundBannerMarshalRules.COUNTER_KNOCKBACK,origin,.18);
                    case OathboundBannerMarshalRules.RADIANT_SUNBLADE_CLEAVE ->
                        land(level,self,foe,mult*OathboundBannerMarshalRules.CLEAVE_DAMAGE,pierce,OathboundBannerMarshalRules.CLEAVE_KNOCKBACK,origin,.16);
                    case OathboundBannerMarshalRules.SOVEREIGN_JUDGMENT ->
                        land(level,self,foe,OathboundBannerMarshalRules.judgmentDamage(distance,second),pierce,OathboundBannerMarshalRules.JUDGMENT_KNOCKBACK,origin,.26);
                }
            }
        }
    }

	/** The shared damage path, matching the knights' signature attacks. */
	public static boolean land(ServerLevel level, LivingEntity self, LivingEntity foe, double damage, double pierce,
			double knockback, Vec3 from, double lift) {
		if (!GuardianBite.land(level, self, foe, (float) damage, pierce)) {
			return false;
		}
		if (knockback > 0.0) {
			foe.knockback(knockback, from.x - foe.getX(), from.z - foe.getZ(),
					level.damageSources().mobAttack(self), 0.0F);
		}
		if (lift > 0.0) {
			foe.setDeltaMovement(foe.getDeltaMovement().add(0.0, lift, 0.0));
		}
		McEntities.syncVelocity(foe);
		return true;
	}

	public static void applyEffect(LivingEntity self, LivingEntity foe, OathboundTechnique t) {
		if (t.effect() == OathboundTechnique.Effect.NONE) {
			return;
		}
		switch (t.effect()) {
			case SLOW -> foe.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, t.effectTicks(), 1, false, true), self);
			case WEAKNESS -> foe.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, t.effectTicks(), 0, false, true), self);
			case BLIND -> foe.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, t.effectTicks(), 0, false, true), self);
			case WITHER -> foe.addEffect(new MobEffectInstance(MobEffects.WITHER, t.effectTicks(), 0, false, true), self);
			case FEAR -> {
				foe.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, t.effectTicks(), 0, false, true), self);
				foe.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, t.effectTicks(), 0, false, true), self);
			}
			case LAUNCH -> foe.setDeltaMovement(foe.getDeltaMovement().add(0.0, t.lift(), 0.0));
			default -> {}
		}
		McEntities.syncVelocity(foe);
	}

	public static void pull(ServerLevel level, LivingEntity self, LivingEntity foe, double speed) {
		Vec3 toward = self.position().subtract(foe.position());
		if (toward.lengthSqr() < 1.0e-6) {
			return;
		}
		Vec3 vel = toward.normalize().scale(speed);
		foe.setDeltaMovement(vel.x, Math.max(0.12, foe.getDeltaMovement().y), vel.z);
		McEntities.syncVelocity(foe);
	}

}
