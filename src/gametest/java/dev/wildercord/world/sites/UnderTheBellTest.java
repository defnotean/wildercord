package dev.wildercord.world.sites;

import dev.wildercord.Wildercord;
import dev.wildercord.cast.Charging;
import dev.wildercord.cast.feel.RuneSound;
import dev.wildercord.content.WildercordItems;
import dev.wildercord.content.WildercordSounds;
import dev.wildercord.player.Spellbooks;
import dev.wildercord.player.WildercordAttachments;
import dev.wildercord.spell.Runes;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.sounds.SoundEventListener;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;

/** Resolve the whole acoustic table, then listen to the actual packet and playback
 * paths on a survival client. Looking up a buffer is not counted as playing it. */
public final class UnderTheBellTest extends BuildingGallery {
    private final List<String> heard = new CopyOnWriteArrayList<>();
    private StreetSoundRoll film;
    private Mob target;
    private int frame;
    private String example;

    private ServerPlayer player() { return level.getServer().getPlayerList().getPlayers().getFirst(); }

    private void resolve() {
        client.runOnClient(mc -> {
            int count=0;
            var names=new HashSet<String>();
            for (var r : Runes.all()) {
                if (!r.id().startsWith("wildercord:")) continue;
                var part=RuneSound.of(r.id());
                check(part!=null && part.family()==r.family(), r.id());
                for (var step : RuneSound.Stage.values()) {
                    String name=part.at(step);
                    if (!names.add(name)) continue;
                    check(WildercordSounds.kit(name)!=null, "unregistered " + name);
                    var entry=mc.getSoundManager().getSoundEvent(Wildercord.id(name));
                    check(entry!=null && entry.getWeight()>0 && entry.getSubtitle()!=null, name);
                    check(!entry.getSubtitle().getString().startsWith("subtitles."),"no translation "+name);
                }
                count++;
            }
            check(count==RuneSound.count() && count>=758,"rune coverage");
            System.out.println("MATERIAL resolved "+count+" events "+names.size());
        });
    }

    private void waitAndRecord(int ticks) {
        for (int i=0;i<ticks;i++) {
            String name=String.format(Locale.ROOT,"casting_%04d",frame++);
            if (film.enabled()) {
                client.runOnClient(mc -> film.render(mc,name,example));
                film.throttle();
            } else if (i==Math.min(5,ticks-1))
                client.takeScreenshot(TestScreenshotOptions.of(name).disableCounterPrefix());
            client.waitTicks(1);
        }
    }

    private void cast(String pattern, String expected, boolean cancel) {
        var ids=java.util.Arrays.stream(pattern.split(" ")).map(k->"wildercord:"+k).toList();
        example=pattern.replace(' ','_')+(cancel?"_interrupt":"");
        heard.clear();
        server(()->{
            ServerPlayer p=player();
            if (target!=null) target.discard();
            target=(Mob)EntityTypes.HUSK.create(level,EntitySpawnReason.COMMAND);
            target.setNoAi(true);
            target.snapTo(.5,169,-3.5,0,0);
            level.addFreshEntity(target);
            var book=Spellbooks.get(p).withStarterGiven();
            for (String id:ids) book=book.learn(id);
            Spellbooks.set(p,book.withSpell(0,ids));
            Spellbooks.setReadyAt(p,0,0);
            Spellbooks.setMana(p,100);
        });
        waitAndRecord(6);
        server(()->{
            Charging.request(player(),0,true);
            check(player().hasAttached(WildercordAttachments.CHARGE),"no charge "+example);
        });
        waitAndRecord(20);
        server(()->{
            var p=player();
            float before=Spellbooks.mana(p);
            if (cancel) {
                check(Charging.interrupt(p),"lost charge");
                check(Spellbooks.mana(p)==before,"interruption paid");
            } else {
                Charging.request(p,0,false);
                check(Spellbooks.mana(p)<before,"no payment "+example);
            }
            check(!p.hasAttached(WildercordAttachments.CHARGE),"still held");
        });
        waitAndRecord(cancel?28:pattern.contains("delay")?83:58);
        var list=new ArrayList<>(heard);
        System.out.println("MATERIAL heard "+example+" "+list);
        if (film.enabled()) {
            for (var s:expected.split(" ")) check(list.contains("matter_"+s),example+" missing "+s+" "+list);
            if (cancel) check(!list.contains("matter_flare"),"fire escaped cancellation");
            for (String stray:List.of("tap_release","release","note_shape","note_mod","note_effect",
                    "charge_loop","incant_whisper","tell_tick","circle_open"))
                check(!list.contains(stray),"duplicate "+stray+" in "+example);
            if (pattern.contains("split"))
                check(java.util.Collections.frequency(list,"matter_ash")<=1,"stacked ashes");
        }
    }

    @Override protected void record() {
        square("materials",16);
        time(11800);
        view("line",0,1.62,5,0,1.28,-3.5);
        resolve();
        server(()->{
            ServerPlayer p=player();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().clearContent();
            Spellbooks.setCord(p,new ItemStack(WildercordItems.ECHO_CORD));
        });
        client.waitTicks(15);
        SoundEventListener listener=(sound,event,distance)->{
            var id=sound.getIdentifier();
            if (!id.getNamespace().equals("wildercord")) return;
            heard.add(id.getPath());
            System.out.println("MATERIAL play "+frame+" "+id+" "+sound.getVolume()+" "+sound.getPitch());
        };
        client.runOnClient(mc->mc.getSoundManager().addListener(listener));
        try (var camera=new StreetSoundRoll(client)) {
            film=camera;
            cast("bolt fire","light wick",true);
            cast("bolt fire","light flare spit",false);
            cast("bolt frost","rime crunch shard",false);
            cast("bolt lightning","static short fork",false);
            cast("bolt tidecall","lift slosh surge",false);
            cast("bolt tremor","sand strike fracture",false);
            cast("bolt push","inhale gust slam",false);
            cast("bolt venom","leaves seed gasp",false);
            cast("bolt wither","breath inhale gasp",false);
            cast("bolt harm","shimmer glint shatter",false);
            cast("bolt bleed","heart breath sip",false);
            cast("self accelerate","notch spring",false);
            cast("bolt split fire frost","spit flare",false);
            cast("bolt plasma","static short fork",false);
            cast("bolt shock delay bolt frost","short notch crunch",false);
            server(()->check(target.getHealth()<target.getMaxHealth(),"no injury from live bolt"));
        } finally { client.runOnClient(mc->mc.getSoundManager().removeListener(listener)); }
    }
}
