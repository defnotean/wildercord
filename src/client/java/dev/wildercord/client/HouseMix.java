package dev.wildercord.client;

import dev.wildercord.Wildercord;
import dev.wildercord.content.WildercordSounds;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.resources.sounds.SoundInstance;

/** Local multipliers on top of Minecraft's category controls. A private
 * line or caption is still timed when its sound is inaudible. */
public final class HouseMix {
    private HouseMix() {}
    public enum Channel {
        SPEECH, CHATTER, COMBAT, MAGIC, CREATURES, STREET, MUSIC, ITEMS;
        String key() { return name().toLowerCase(Locale.ROOT); }
    }

    private static final Channel[] CHANNELS = Channel.values();

    static final class Levels {
        private final int[] values = new int[CHANNELS.length];
        boolean soft;
        Levels() { Arrays.fill(values,100); }
        int get(Channel channel) { return values[channel.ordinal()]; }
        void set(Channel channel,int level) { values[channel.ordinal()] = Math.clamp(level,0,100); }
        float gain(Channel channel) {
            float volume=get(channel)*.01F;
            if (soft) volume *= switch (channel) {
                case SPEECH -> 1;
                case CHATTER, ITEMS, MUSIC -> .69F;
                case CREATURES, STREET -> .56F;
                case COMBAT, MAGIC -> .48F;
            };
            return volume;
        }
        Properties write() {
            var p=new Properties();
            for (var c:CHANNELS) p.setProperty(c.key(),Integer.toString(get(c)));
            p.setProperty("soft",Boolean.toString(soft));
            return p;
        }
        static Levels read(Properties p) {
            var result=new Levels();
            for (var c:CHANNELS) {
                try { result.set(c,Integer.parseInt(p.getProperty(c.key(),"100"))); }
                catch (NumberFormatException invalid) { result.set(c,100); }
            }
            result.soft=Boolean.parseBoolean(p.getProperty("soft"));
            return result;
        }
    }

    /** The weather loop issues short spatial sounds. Crossfade the new
     * drops over several ticks and bridge breaths between speakers.
     * The loudest audible local voice sets the level once per tick. */
    static final class Rain {
        private int hold;
        private volatile float reduction;
        void clear() { hold=0; reduction=0; }

        static float weight(double blocksSquared,float voice) {
            double proximity=Math.clamp((49-blocksSquared)/33,0,1);
            return (float)proximity*Math.clamp(voice/.65F,0,1);
        }
        void tick(float strongest) {
            float target=.47F*Math.clamp(strongest,0,1);
            if (target>0 && target>=reduction) {
                reduction=Math.min(target,reduction+.13F);
                hold=10;
            } else if (hold>0) hold--;
            else reduction=Math.max(target,reduction-.032F);
        }
        float apply(String path,float volume) {
            return switch (path) {
                case "weather.rain", "weather.rain.above" -> volume*(1-reduction);
                default -> volume;
            };
        }
    }
    private static final Rain rain=new Rain();
    public static float nearby(double blocksSquared,float voice) { return Rain.weight(blocksSquared,voice); }
    public static void hear(float strongest) { rain.tick(strongest); }
    public static void leave() { rain.clear(); }

    static Levels current = new Levels();
    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("wildercord-sound.properties"); }
    static void load() {
        if (!Files.isRegularFile(file())) return;
        try (var in=Files.newInputStream(file())) {
            var p=new Properties();
            p.load(in);
            current=Levels.read(p);
        } catch (IOException | IllegalArgumentException e) {
            Wildercord.LOGGER.warn("Could not read local sound settings",e);
        }
    }
    static void save() {
        try (var out=Files.newOutputStream(file())) {
            current.write().store(out,"Wildercord. Each value is a percentage of the normal Minecraft mix.");
        } catch (IOException e) {
            Wildercord.LOGGER.warn("Could not write local sound settings",e);
        }
    }

    public static float speech(boolean direct) {
        return current.gain(direct ? Channel.SPEECH : Channel.CHATTER);
    }
    public static float gain(SoundInstance sound,float vanilla) {
        var id=sound.getIdentifier();
        if (vanilla<=0) return vanilla;
        if ("minecraft".equals(id.getNamespace()) && sound.getSource()==net.minecraft.sounds.SoundSource.WEATHER)
            return rain.apply(id.getPath(),vanilla);
        if (!"wildercord".equals(id.getNamespace())) return vanilla;
        String path=id.getPath();
        String part=WildercordSounds.part(path);
        // The same voice can be overheard or addressed to me. Its moving
        // instance applies the correct gain, and needs no second fader.
        if (part.equals("voice")) return vanilla;
        return vanilla*current.gain(channel(path,part));
    }

    static Channel channel(String key,String part) {
        if (key.startsWith("house_hall_")) key="house_"+key.substring("house_hall_".length());
        else if (key.startsWith("house_behind_")) key="house_"+key.substring("house_behind_".length());
        return switch (part) {
            case "music" -> Channel.MUSIC;
            case "yard","duelist","aura" -> Channel.COMBAT;
            case "house" -> switch (key) {
                case "house_unlatch","house_latch","house_coin","house_count","house_purse",
                        "house_pocket","house_tear","house_token","house_turn","house_chit" -> Channel.ITEMS;
                default -> Channel.STREET;
            };
            case "monster","belowkeeper","bittern","ember","fungal","highland",
                    "mossveil","rainshield","rootmolt","sporeback","tideward","wetland","wildlife","animals" -> Channel.CREATURES;
            case "camp" -> Channel.STREET;
            case "" -> {
                if (key.startsWith("wisp_") || key.startsWith("star_eater_") || key.startsWith("warden_")
                        || key.startsWith("tide_scribe_")) yield Channel.CREATURES;
                if (key.startsWith("wheel_") || key.startsWith("rune_") || key.startsWith("altar_")
                        || key.equals("discovery")) yield Channel.ITEMS;
                if (key.startsWith("boss_") || key.startsWith("shield_") || key.equals("shard_parry")) yield Channel.COMBAT;
                if (key.startsWith("storm_") || key.startsWith("rift_") || key.startsWith("tide_")) yield Channel.STREET;
                yield Channel.MAGIC;
            }
            default -> Channel.MAGIC;
        };
    }
}
