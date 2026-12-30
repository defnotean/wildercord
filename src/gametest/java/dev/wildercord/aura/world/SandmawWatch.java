package dev.wildercord.aura.world;

import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.combat.StrikeCue;
import dev.wildercord.gametest.CombatGallery;
import dev.wildercord.monster.MonsterContent;
import dev.wildercord.monster.SandmawWyrm;
import dev.wildercord.world.sites.SoundCheck;
import dev.wildercord.world.sites.StreetSoundRoll;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.phys.Vec3;

import static dev.wildercord.monster.SandmawRules.*;

/** Real client observer and server-side survival challenger. The fixtures
 * may choose an opening move, never force damage or invoke sound directly. */
public abstract class SandmawWatch extends CombatGallery {
    private record Expected(int tick,String key,Vec3 source) {}
    private final List<Expected> expected=new ArrayList<>();
    private static final Set<String> OLD=Set.of(
        "minecraft:block.sand.fall","minecraft:block.sand.step","minecraft:block.sand.break",
        "minecraft:block.gravel.hit","minecraft:block.bubble_column.upwards_ambient",
        "minecraft:entity.husk.hurt","minecraft:entity.llama.spit","minecraft:entity.player.burp",
        "minecraft:entity.armadillo.unroll_start","minecraft:entity.sniffer.digging",
        "minecraft:entity.phantom.swoop","minecraft:entity.breeze.shoot","minecraft:entity.warden.dig",
        "minecraft:entity.generic.eat","minecraft:block.amethyst_cluster.break");
    protected int move;
    protected boolean hot;
    protected SandmawWyrm wyrm;
    protected float health;
    protected long began;
    protected volatile boolean done;
    protected volatile String scene;
    private int image;
    private SoundCheck watch;
    private StreetSoundRoll film;

    protected abstract void series();
    protected abstract void enter();
    protected void leave(){}

    @Override protected final void record(){
        server(()->camera(-4.25,1.43,4.37,0,1.81,2.61));
        client.waitTicks(7);
        try(var check=new SoundCheck(client);var roll=new StreetSoundRoll(client)){
            watch=check;
            film=roll;
            series();
        }
    }

    private static boolean relevant(String key){
        return key.startsWith("sandmaw_") || key.startsWith("matter_")
            || key.equals("yard_check") || key.equals("yard_plates") || OLD.contains(key)
            || key.startsWith("minecraft:entity.ravager.") || key.startsWith("minecraft:entity.camel.");
    }

    protected final int age(){return (int)(level.getGameTime()-began);}

    protected final void spawn(double range){
        challenger(origin.add(0,0,range));
        health=target.getHealth();
        wyrm=MonsterContent.SANDMAW_WYRM.create(level,EntitySpawnReason.COMMAND);
        actor=wyrm;
        // Encounter rolls are independent of the move. Exercise the bound
        // variant explicitly so a random second voice cannot hide a duplicate.
        wyrm.addTag("wildercord.rolled");
        actor.snapTo(origin.x,origin.y,origin.z,0,0);
        actor.setYHeadRot(0);
        actor.setYBodyRot(0);
        check(level.addFreshEntity(wyrm),"No Sandmaw");
        actor.setTarget(target);
    }

    protected final void expect(String key,Vec3 source){
        expected.add(new Expected(age(),key,source));
    }

    protected final void score(EncounterPattern form,int index,StrikeCue cue){
        var note=SandmawSound.note(form,index);
        var pos=SandmawSound.source(note,actor.position(),0,actor.tickCount,form,index,cue);
        expect(note.sound(),pos);
    }

    protected final void stand(StrikeCue field,boolean receive){
        var to=ShrineHearing.station(origin,target.position(),observer.getEyePosition(),field,receive);
        check(to!=null,scene+" no position");
        moveTarget(to);
        check(field.hits(target)==receive,scene+" placement");
    }

    protected final void receipt(){
        check(target.getLastDamageSource()!=null && target.getLastDamageSource().getEntity()==actor,
            scene+" damage attribution");
        expect("yard_check",target.getBoundingBox().getCenter());
    }

    protected final void play(int which,boolean roused,String label){
        watch.clear();
        server(()->{
            move=which;
            hot=roused;
            done=false;
            expected.clear();
            began=level.getGameTime();
            scene=label;
            enter();
            check(wyrm.move()==move && !wyrm.isNoAi(),label+" opening");
        });
        for(int i=0;i<155 && !done;i++){
            client.waitTicks(1);
            client.runOnClient(mc->{
                watch.poll(mc);
                if(film.enabled())film.render(mc,String.format(Locale.ROOT,"%s_%04d",
                    getClass().getSimpleName().toLowerCase(Locale.ROOT),image++),scene);
            });
            film.throttle();
        }
        until(()->done,4);
        server(()->{leave();clear();});
        client.waitTicks(2);
        var requests=watch.requested().stream().filter(SandmawWatch::relevant).toList();
        var active=watch.active().stream().filter(c->relevant(c.key())).toList();
        check(requests.equals(expected.stream().map(Expected::key).toList()),
            label+" duplicate/missing "+requests+" expected "+expected);
        // Swirling grains are real, randomly placed particles up to
        // nine blocks from the jaw. Some lie outside their audible radius.
        var fixed=expected.stream().filter(e->e.source!=null).toList();
        var heard=active.stream().filter(c->!c.key().equals("matter_sand")).toList();
        check(fixed.size()==heard.size(),label+" channels "+heard+" expected "+fixed);
        for(int i=0;i<fixed.size();i++){
            var a=fixed.get(i);
            var b=heard.get(i);
            check(a.key.equals(b.key()) && a.source.distanceTo(b.source())<.224,label+" "+a+" heard "+b);
            System.out.println("DUNE MATCH "+label+" "+a+" "+b);
        }
        for(var c:active)if(c.key().equals("matter_sand")){
            var offset=c.source().subtract(origin);
            double r=offset.horizontalDistance();
            check(move==SINKHOLE && r>1.28 && r<SINK_RADIUS+.22 && Math.abs(offset.y-.16)<.13,
                "off swirling bank "+c);
        }
    }
}
