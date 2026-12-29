package dev.wildercord.aura.world;

import dev.wildercord.cast.Effects;
import dev.wildercord.combat.Omen;
import static dev.wildercord.combat.StrikeField.Height.FULL;
import dev.wildercord.cast.Motes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** One immutable, Master-owned wake. There are no detached tasks, terrain fire, player fields or ownership transfers. */
final class EmberAfterburn {
	private final SwordMaster master;
	private final ServerLevel level;
	private final Vec3 origin, aim, side;
	private record Lane(double offset, Vec3 start, double reach) {}
	private final List<Lane> lanes;
	private final long warnedAt;
	private final Set<UUID> struck = new HashSet<>();
	private boolean finished, warned;
	private long drawnAt = Long.MIN_VALUE;

	EmberAfterburn(SwordMaster master, Vec3 origin, Vec3 aim, int participants, long now) {
		this.master = master;
		this.level = (ServerLevel) master.level();
		this.origin = origin;
		this.aim = aim.multiply(1, 0, 1).normalize();
		this.side = new Vec3(-this.aim.z, 0, this.aim.x);
		this.lanes = EmberWakeRules.lanes(participants).stream().map(offset -> {
			Vec3 start = origin.add(side.scale(offset)).add(this.aim.scale(EmberWakeRules.START));
			double reach = clear(level, master, origin.add(0, .9, 0), start.add(0, .9, 0))
				? EmberWakeRules.START + start.distanceTo(clipped(start, EmberWakeRules.RANGE)) : 0;
			return new Lane(offset, start, reach);
		}).filter(lane -> lane.reach() > EmberWakeRules.START).toList();
		this.warnedAt = now;
	}

	/** Returns false once cancelled, expired or consumed; calling twice cannot repeat a hit. */
	boolean tick(long now) {
		if (finished) return false;
		if (!master.canMaintainAfterburn() || master.level() != level || now > warnedAt + EmberWakeRules.AFTERBURN_TELL
			|| aim.lengthSqr() < .99 || now < warnedAt) {
			finished = true;
			return false;
		}
		if (!warned && now != warnedAt) {
			finished = true;
			return false;
		}
		if (!EmberWakeRules.ignites(now, warnedAt)) {
			if (now != drawnAt && (now - warnedAt) % EmberWakeRules.WARNING_REFRESH == 0) {
				draw(false, now);
				drawnAt = now;
				warned = true;
			}
			return true;
		}
		// Consume before effects: parries, death and callbacks may re-enter encounter code.
		finished = true;
		draw(true, now);
		for (ServerPlayer player : level.players()) {
			if (!master.canHarmParticipant(player)) continue;
			Vec3 delta = player.position().subtract(origin);
			for (Lane lane : lanes) {
				double forward = delta.dot(aim);
				if (!EmberWakeRules.hits(forward, delta.dot(side) - lane.offset(), delta.y)
					|| forward > EmberWakeRules.START + lane.start().distanceTo(clipped(lane.start(), lane.reach()))) continue;
				Vec3 start = lane.start();
				if (!clear(level, master, origin.add(0, .9, 0), start.add(0, .9, 0))
					|| !clear(level, master, start.add(0, .9, 0), player.getBoundingBox().getCenter())) continue;
				if (struck.add(player.getUUID())) Effects.withSource(master, () -> master.projected(player, EmberWakeRules.AFTERBURN_DAMAGE));
				break;
			}
		}
		return false;
	}

	private void draw(boolean impact, long now) {
		int color = master.auraColor();
		int life = impact ? 5 : (int) Math.min(EmberWakeRules.WARNING_REFRESH + 1, warnedAt + EmberWakeRules.AFTERBURN_TELL - now);
		var sound=impact || now==warnedAt?new java.util.ArrayList<Vec3>(lanes.size()):null;
		for (Lane lane : lanes) {
			Vec3 start = lane.start();
			if (!clear(level, master, origin.add(0, .9, 0), start.add(0, .9, 0))) continue;
			Vec3 end = clipped(start, lane.reach());
			if(sound!=null && start.distanceToSqr(end)>1.e-5) sound.add(start.lerp(end,.5).add(0,.15,0));
			Omen.CINDER.path(level,start,end,EmberWakeRules.HALF_WIDTH,FULL,color,life,impact);
			if(impact) for(double at=0;at<=start.distanceTo(end);at+=1.5)
				Motes.burst(level,start.add(aim.scale(at)).add(0,.52,0),3,color,.06,8,.05);
		}
		if(sound!=null) SignatureSound.marks(level,master,sound,impact,0);
	}

	/** Cover can shorten a warned lane, but removing it cannot expose a longer, previously unmarked hit area. */
	private Vec3 clipped(Vec3 start, double reach) {
		Vec3 end = start.add(aim.scale(reach - EmberWakeRules.START));
		var block = level.clip(new ClipContext(start.add(0, .9, 0), end.add(0, .9, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, master));
		return block.getType() == HitResult.Type.MISS ? end : block.getLocation().add(0, -.9, 0);
	}

	static boolean clear(ServerLevel level, SwordMaster master, Vec3 from, Vec3 to) {
		return level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, master)).getType() == HitResult.Type.MISS;
	}
}
