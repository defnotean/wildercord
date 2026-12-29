package dev.wildercord.aura.world;

import dev.wildercord.aura.AuraFx;
import dev.wildercord.cast.Fx;
import dev.wildercord.content.WildercordSounds;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import static dev.wildercord.aura.world.FenceSound.Cut;
import static dev.wildercord.aura.world.MastersRules.Move;

/** Spatial responses to the masters' second phrases. Only the executor
 * that accepted a beat can play it. No delayed jobs outlive a cancellation. */
final class SignatureSound {
    private SignatureSound() {}

    /** Some packs carry the physical material separately. Missing cuts
     * retain the local school recording, never a second simultaneous voice. */
    enum Accent {
        FAULT("yard_fault","aura_stone_impact"), CONDUCTOR("yard_conductor","aura_thunder_impact"),
        UNDERTOW("yard_undertow","aura_tide_impact"), BLOOM("yard_bloom","aura_verdant_impact"),
        REWIND("yard_rewind","aura_art_stopped_moment");
        final String event,fallback;
        Accent(String event,String fallback) { this.event=event; this.fallback=fallback; }
        String key() { return WildercordSounds.kit(event)==null?fallback:event; }
    }

    static boolean special(Move move) {
        return switch(move) {
            case SWEEP,THRUST,BREAK_CAST,CRESCENT -> false;
            // Named techniques outside the four school forms use their
            // own method's lead. A school form already has its own cue.
            default -> true;
        };
    }

    static Vec3 ice(Vec3 origin,double[] mark) {
        double cell=RimeLatticeRules.CELL;
        return origin.add((RimeLatticeRules.cell(mark[0])+.5)*cell,0,
            (RimeLatticeRules.cell(mark[1])+.5)*cell);
    }

    /** Use the admitted side of the fire ring, never the safe hollow
     * inside it or a sector removed by cover. */
    static @Nullable Vec3 kiln(Vec3 origin,float yaw,boolean[] sectors) {
        var forward=Vec3.directionFromRotation(0,yaw);
        int first=EmberKilnRules.sector(forward.x,forward.z);
        double d=(EmberKilnRules.INNER+EmberKilnRules.OUTER)*.5;
        if(first<0 || sectors.length!=EmberKilnRules.SECTORS) return null;
        for(int step=0;step<sectors.length;step++) {
            int offset=(step+1)/2*(step%2==0?-1:1);
            int i=Math.floorMod(first+offset,sectors.length);
            if(!sectors[i]) continue;
            double angle=(EmberKilnRules.angle(i)+EmberKilnRules.angle(i+1))*.5;
            return origin.add(Math.cos(angle)*d,.14,Math.sin(angle)*d);
        }
        return null;
    }

    static Vec3 wave(Move kind,int beat,Vec3 origin,Vec3 aim,Vec3 spot) {
        return switch(kind) {
            case TIDE_UNDERTOW_RING -> beat==0?origin.add(aim.scale(
                (MethodsASignatureRules.WAVE_OUTER+MethodsASignatureRules.WAVE_INNER)*.5)):origin;
            case IRON_ANVIL_VERDICT -> beat==0?spot:origin;
            // The second wind strikes the sides. The old lane is safe.
            case DUNE_SHIFTING_SANDS -> beat==0?origin.add(aim.scale(MethodsASignatureRules.LANE_REACH*.5)):
                origin.add(new Vec3(-aim.z,0,aim.x).scale(MethodsASignatureRules.STORM_RADIUS*.56));
            default -> origin;
        };
    }

    /** An ice lattice or split wake can mark several listeners' positions
     * at once. Send one nearest real source to each ear. A shared centre
     * would put the sound in the empty space between separate marks. */
    static @Nullable Vec3 nearest(List<Vec3> sources,Vec3 ear) {
        Vec3 best=null;
        double d=Double.POSITIVE_INFINITY;
        for(var source:sources) {
            double next=source.distanceToSqr(ear);
            if(next<d) { d=next; best=source; }
        }
        return best;
    }

    static void marks(ServerLevel level,SwordMaster owner,List<Vec3> marks,boolean hit,int index) {
        if(owner.isSilent() || Fx.muted() || marks.isEmpty()) return;
        String key=hit?AuraFx.family(owner.method().id()).impact():SchoolReading.of(owner.school()).cue();
        var event=WildercordSounds.kit(key);
        if(event==null) return;
        float gain=hit?.72F:.39F;
        float pitch=(hit?.91F:1.04F)+.064F*index;
        if(marks.size()==1) {
            play(level,owner,marks.getFirst(),key,gain,pitch);
            return;
        }
        long seed=level.getGameTime()^((long)owner.getId()<<32);
        var holder=BuiltInRegistries.SOUND_EVENT.wrapAsHolder(event);
        double range=event.getRange(gain);
        for(var ear:level.players()) {
            // A roster is bounded by MastersRules.MAX_PARTICIPANTS.
            var at=nearest(marks,ear.getEyePosition());
            if(at!=null && at.distanceToSqr(ear.getEyePosition())<range*range)
                ear.connection.send(new ClientboundSoundPacket(holder,SoundSource.HOSTILE,
                    at.x,at.y,at.z,gain,pitch,seed));
        }
    }

    static void ready(ServerLevel level,SwordMaster owner,Vec3 at) {
        play(level,owner,at,SchoolReading.of(owner.school()).cue(),.52F,1.02F);
    }

    static void field(ServerLevel level,SwordMaster owner,Vec3 at,int index,@Nullable Accent accent) {
        String key=accent!=null?accent.key():AuraFx.family(owner.method().id()).impact();
        play(level,owner,at,key,.78F,.93F+.058F*index);
    }

    static void replay(ServerLevel level,SwordMaster owner,Vec3 at) {
        play(level,owner,at,Accent.REWIND.key(),.59F,1);
    }

    private static void play(ServerLevel level,SwordMaster owner,Vec3 at,String key,float gain,float pitch) {
        if(owner.isSilent() || Fx.muted()) return;
        var event=WildercordSounds.kit(key);
        if(event!=null) level.playSound(null,at.x,at.y,at.z,event,SoundSource.HOSTILE,gain,pitch);
    }

    /** One snapshot of the same committed sword formerly recalculated
     * by replyTouches for each challenger. It supplies both touch points
     * and sound, including a true escape on a thrust or a return stroke. */
    static final class Reply {
        private final ServerLevel level;
        private final SwordMaster owner;
        private final @Nullable BladeSweep sweep;
        private final MasterSound sound;
        private final double weight;
        private boolean contact;

        Reply(ServerLevel level,SwordMaster owner,Cut cut,int index,double weight) {
            this.level=level;
            this.owner=owner;
            this.weight=weight;
            sweep=owner.steel();
            sound=MasterSound.release(level,owner,sweep,cut,index,weight);
        }

        boolean touches(ServerPlayer player) {
            if(sweep==null || WeaponPath.meet(owner,sweep,owner.position(),player)==null) return false;
            contact=true;
            return true;
        }

        void hit(ServerPlayer player) { sound.hit(level,owner,player,weight); }

        void finish() {
            if(!contact && owner.getTarget() instanceof ServerPlayer player) sound.finish(level,owner,player);
        }
    }
}
