package dev.wildercord.cast;

import dev.wildercord.content.WildercordSounds;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/** Short positional cues in enclosed arenas. One event consumes one voice
 * regardless of listener count. Keep a nearby warning audible through a
 * partition. Combat on a different floor should stay in the background. */
public final class EncounterHearing {
    private EncounterHearing() {}

    enum Path {
        DIRECT(1,1), PANEL(.74F,.985F), WALL(.53F,.96F), SOFT(.36F,.94F),
        FLOOR(.20F,.94F), SEPARATE(.13F,.93F);
        final float gain,rate;
        Path(float gain,float rate){this.gain=gain;this.rate=rate;}
    }

    private static BlockHitResult trace(BlockGetter room,Vec3 a,Vec3 b) {
        return room.clip(new ClipContext(a,b,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,
            CollisionContext.empty()));
    }

    private static boolean soft(BlockState block) {
        return block.is(BlockTags.WOOL) || block.is(BlockTags.WOOL_SLABS)
            || block.is(BlockTags.WOOL_STAIRS) || block.is(BlockTags.LEAVES);
    }

    static Path path(BlockGetter room,Vec3 ear,Vec3 source) {
        var first=trace(room,ear,source);
        if(first.getType()==HitResult.Type.MISS)return Path.DIRECT;
        var last=trace(room,source,ear);
        if(last.getType()==HitResult.Type.MISS)last=first;
        var a=first.getBlockPos();
        var b=last.getBlockPos();
        var axis=first.getDirection().getAxis();
        var other=last.getDirection().getAxis();
        if(!a.equals(b) && (axis!=other || a.get(axis)!=b.get(axis)))return Path.SEPARATE;
        if((axis==Direction.Axis.Y || other==Direction.Axis.Y) && Math.abs(ear.y-source.y)>.65)
            return Path.FLOOR;
        var block=room.getBlockState(a);
        if(soft(block) || soft(room.getBlockState(b)))return Path.SOFT;
        var shape=block.getCollisionShape(room,a);
        return !shape.isEmpty() && shape.max(axis)-shape.min(axis)<.32?Path.PANEL:Path.WALL;
    }

    private static boolean loaded(ServerLevel level,Vec3 ear,Vec3 at) {
        int x0=SectionPos.blockToSectionCoord(Math.min(ear.x,at.x));
        int x1=SectionPos.blockToSectionCoord(Math.max(ear.x,at.x));
        int z0=SectionPos.blockToSectionCoord(Math.min(ear.z,at.z));
        int z1=SectionPos.blockToSectionCoord(Math.max(ear.z,at.z));
        var chunks=level.getChunkSource();
        for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++)
            if(!chunks.hasChunk(x,z))return false;
        return true;
    }

    /** Use the attacker's clock rather than consume random draws that
     * affect future attacks. Every listener hears the same selected take. */
    public static void play(ServerLevel level,Mob owner,Vec3 at,String name,float volume,float pitch) {
        if(owner.isSilent() || Fx.muted() || !Double.isFinite(at.lengthSqr()))return;
        var sound=WildercordSounds.kit(name);
        if(sound==null || !Fx.voiceFree(level,sound))return;
        var event=BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound);
        double radius=Math.min(32,sound.getRange(volume));
        long seed=owner.getUUID().getLeastSignificantBits()^level.getGameTime()^name.hashCode();
        var box=new AABB(at,at).inflate(radius);
        for(var listener:level.getEntitiesOfClass(ServerPlayer.class,box,p->true)){
            if(listener.connection==null)continue;
            var ear=listener.getEyePosition();
            if(ear.distanceToSqr(at)>radius*radius)continue;
            // Never let a trace request an unloaded arena edge.
            var route=loaded(level,ear,at)?path(level,ear,at):Path.DIRECT;
            listener.connection.send(new ClientboundSoundPacket(event,SoundSource.HOSTILE,
                at.x,at.y,at.z,volume*route.gain,pitch*route.rate,seed));
        }
    }
}
