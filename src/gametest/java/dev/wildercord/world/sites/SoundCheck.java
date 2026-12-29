package dev.wildercord.world.sites;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEventListener;
import net.minecraft.world.phys.Vec3;

/** A listener fires before channel allocation. Keep attempted events for
 * duplicate checks, then confirm each actual non-muted, in-range channel on
 * the client thread. A real waveform capture remains a separate check. */
public final class SoundCheck implements AutoCloseable {
    public record Cue(String key, String file, long tick, Vec3 source, float volume, float pitch, double range) {}
    private record Pending(Cue cue, SoundInstance instance) {}
    private final ClientGameTestContext client;
    private final List<Pending> pending = new ArrayList<>();
    private final List<Cue> requested = new ArrayList<>(), active = new ArrayList<>();
    private final SoundEventListener listener = (sound, event, reach) -> {
        var mc = Minecraft.getInstance();
        var id = sound.getIdentifier();
        String key = id.getNamespace().equals("wildercord") ? id.getPath() : id.toString();
        Vec3 at = new Vec3(sound.getX(), sound.getY(), sound.getZ());
        double range = sound.isRelative() ? 0 : mc.getSoundManager().getListenerTransform().position().distanceTo(at);
        var cue = new Cue(key, sound.getSound().getPath().toString(), mc.level.getGameTime(), at,
            sound.getVolume() * mc.options.getFinalSoundSourceVolume(sound.getSource()), sound.getPitch(), range);
        requested.add(cue);
        if (range < reach && cue.volume() > 0 && cue.pitch() > 0) pending.add(new Pending(cue, sound));
    };

    public SoundCheck(ClientGameTestContext client) {
        this.client = client;
        client.runOnClient(mc -> mc.getSoundManager().addListener(listener));
    }

    public void poll(Minecraft mc) {
        for (var p : pending) {
            if (!mc.getSoundManager().isActive(p.instance())) continue;
            active.add(p.cue());
            if (!p.cue().key().contains(":")) System.out.println("CHANNEL " + p.cue());
        }
        pending.clear();
    }

    public List<Cue> active() {
        return client.computeOnClient(mc -> {
            poll(mc);
            return List.copyOf(active);
        });
    }

    public List<String> requested() {
        return client.computeOnClient(mc -> requested.stream().map(Cue::key).toList());
    }

    public void clear() {
        client.runOnClient(mc -> {
            requested.clear();
            pending.clear();
            active.clear();
        });
    }

    @Override public void close() {
        client.runOnClient(mc -> mc.getSoundManager().removeListener(listener));
    }
}
