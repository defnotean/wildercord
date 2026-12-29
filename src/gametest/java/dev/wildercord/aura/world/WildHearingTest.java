package dev.wildercord.aura.world;

import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.combat.StrikeCue;
import dev.wildercord.gametest.CombatGallery;
import dev.wildercord.world.sites.SoundCheck;
import dev.wildercord.world.sites.StreetSoundRoll;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;

import static dev.wildercord.aura.world.WildSound.*;

/** Each named suite gets its own normal-clock observer. The target
 * is a server player fixture. The creature, arena, damage, subtitles
 * and allocated sound channels are the ordinary game paths. */
public class WildHearingTest extends CombatGallery {
    protected WildSound family(){return STAG;}

    private record Expected(int age,String key,Vec3 source) {}
    private final List<Expected> expected=new ArrayList<>();
    private final HashSet<String> relevant=new HashSet<>(List.of("yard_check","yard_plates",
        "aura_hollow_matron_splat","minecraft:entity.silverfish.ambient","minecraft:entity.player.attack.sweep",
        "minecraft:item.firecharge.use","minecraft:item.mace.smash_ground_heavy",
        "minecraft:block.gravel.break","minecraft:block.rooted_dirt.break","minecraft:entity.warden.sonic_charge",
        "minecraft:block.deepslate.break","minecraft:entity.soul_escape","minecraft:block.grindstone.use"));
    private EncounterPattern form;
    private StrikeCue field;
    private int move,index,hits,misses,image;
    private boolean damage,follow;
    private Vec3 startAt;
    private float health;
    private long start;
    private volatile boolean done;
    private volatile String scene;

    @Override protected void record(){
        if(family()==LANTERN)world.getServer().runCommand("time set midnight");
        if(family()==GRAVE)relevant.add("aura_tomb_awake");
        for(var row:family().moves.values())for(var cue:row)relevant.add(cue.key());
        try(var watch=new SoundCheck(client);var film=new StreetSoundRoll(client)){
            for(int id:family().moves.keySet().stream().sorted().toList()){
                boolean back=family()==WYRM && id==FrostWyrmlingRules.TAIL ||
                    family()==STAG && id==AshenStagRules.BUCK ||
                    family()==GRAVE && id==SwordTombRules.HEEL ||
                    family()==LANTERN && id==LanternBearerRules.BACKSWEEP;
                server(()->camera(-6.2,1.75,back?-3.7:4,0,1.55,back?-.75:1.85));
                client.waitTicks(7);
                for(boolean phase:List.of(false,true)){
                    if(family().form(id,phase)==null)continue;
                    if(family()==GRAVE && phase && id!=SwordTombRules.SWEEP && id!=SwordTombRules.THRUST)continue;
                    listen(watch,film,id,phase,true);
                    listen(watch,film,id,phase,false);
                }
            }
            int count=switch(family()){case STAG->14; case WYRM->20; case MATRON->15;
                case GRAVE->14; case LANTERN->22;};
            check(hits==count && misses==count,"incomplete "+hits+" "+misses);
            System.out.println("WILD HEARD "+family()+" "+hits+" hits "+misses+" escapes");
        }
    }

    private Gravekeeper tomb(){
        var keeper=SwordTombs.KEEPER.create(level,EntitySpawnReason.COMMAND);
        keeper.bind(center,center);
        return keeper;
    }

    // Enter phase two through the real rite. The target waits beyond
    // the spokes. Leave the actor alive for the faster exchanges.
    private void rouse(){
        done=true;
        challenger(origin.add(7,0,7));
        var keeper=tomb();
        actor=keeper;
        actor.snapTo(origin.x,origin.y,origin.z,0,0);
        check(level.addFreshEntity(actor),"spawn");
        actor.setTarget(target);
        keeper.begin(level,SwordTombRules.RITE,target);
    }

    private void enter(int id,boolean phase,boolean receive){
        expected.clear();
        index=0;
        start=level.getGameTime();
        move=id;
        damage=receive;
        done=false;
        form=family().form(id,phase);
        scene=form.clip()+" "+phase+" "+receive;
        startAt=origin;
        boolean roused=family()==GRAVE && phase;
        follow=roused && id==SwordTombRules.SWEEP;
        if(roused)moveTarget(origin.add(0,0,4));
        else challenger(origin.add(0,0,4));
        health=target.getHealth();
        var bounds=BoundingBox.fromCorners(center.offset(-19,-2,-19),center.offset(19,17,19));
        switch(family()){
            case GRAVE->{if(!roused)actor=tomb();}
            case LANTERN->{
                var keeper=Guardians.LANTERN_BEARER.create(level,EntitySpawnReason.COMMAND);
                keeper.bind(center,0,bounds,center.above(7),List.of());
                keeper.setRoused(phase);
                actor=keeper;
            }
            case STAG->{
                var stag=Guardians.ASHEN_STAG.create(level,EntitySpawnReason.COMMAND);
                stag.bind(center,0,bounds);
                stag.setKindled(phase);
                actor=stag;
            }
            case WYRM->{
                var wyrm=Guardians.FROST_WYRMLING.create(level,EntitySpawnReason.COMMAND);
                wyrm.bind(center,0,bounds);
                wyrm.setFierce(phase);
                actor=wyrm;
            }
            case MATRON->{
                var spider=Guardians.HOLLOW_MATRON.create(level,EntitySpawnReason.COMMAND);
                spider.bind(center.above(10),center.getY(),center.getY()+15,0,bounds);
                spider.setRoused(phase);
                spider.setNoGravity(false);
                actor=spider;
            }
        }
        actor.snapTo(origin.x,origin.y,origin.z,0,0);
        actor.setYHeadRot(0);
        actor.setYBodyRot(0);
        if(!roused)check(level.addFreshEntity(actor),"spawn");
        actor.setTarget(target);
        switch(actor){
            case Gravekeeper keeper->keeper.begin(level,id,target);
            case LanternBearer keeper->keeper.begin(level,id,target,false);
            case AshenStag stag->stag.begin(level,id,target,false);
            case FrostWyrmling wyrm->wyrm.begin(level,id,target,false);
            case HollowMatron spider->spider.begin(level,id,target,false);
            default->throw new AssertionError("unexpected guardian");
        }
        if(roused)check(((Gravekeeper)actor).tell()==SwordTombRules.ROUSED_WINDUP,"normal windup after rite");
        expect(-1,0);
        place();
    }

    private void expect(int i,int t){
        var cue=family().cue(move,i);
        var source=family().source(move,cue,actor.position(),actor.yBodyRot,actor.tickCount,form,t,field);
        expected.add(new Expected(t,cue.key(),source));
    }

    private void place(){
        var beat=form.beats().get(index);
        var at=switch(beat.anchor()){
            case FOOT->actor.position();
            case MARK->origin.add(0,0,4);
            case START->startAt;
            default->throw new AssertionError("new targeting path "+beat.anchor());
        };
        field=new StrikeCue(at,new Vec3(0,0,1),beat.field());
        var to=station(origin,actor.position(),target.position(),observer.getEyePosition(),field,damage);
        check(to!=null,scene+" no available position "+index);
        moveTarget(to);
        check(field.hits(target)==damage,scene+" wrong placement "+index);
    }

    static Vec3 station(Vec3 origin,Vec3 body,Vec3 target,Vec3 ear,StrikeCue field,boolean receive){
        Vec3 best=null;
        double score=Double.POSITIVE_INFINITY;
        for(int x=-24;x<=24;x++)for(int z=-24;z<=24;z++){
            var p=origin.add(x*.5,0,z*.5);
            double distance=p.add(0,.9,0).distanceToSqr(ear);
            double cost=distance*.52+p.distanceToSqr(target);
            if(distance>88 || cost>=score || p.distanceToSqr(body)<5.6)continue;
            var d=p.subtract(field.origin());
            boolean valid=true;
            for(double dx:new double[]{-.14,.14})for(double dz:new double[]{-.14,.14})
                if(field.field().hits(-d.x+dx,d.z+dz,0,false)!=receive)valid=false;
            if(valid){best=p;score=cost;}
        }
        return best;
    }

    private void listen(SoundCheck watch,StreetSoundRoll film,int id,boolean phase,boolean receive){
        if(family()==GRAVE && phase){
            server(this::rouse);
            until(()->actor instanceof Gravekeeper keeper && keeper.roused(),65);
            client.waitTicks(2);
        }
        watch.clear();
        server(()->enter(id,phase,receive));
        for(int i=0;i<160 && !done;i++){
            client.waitTicks(1);
            client.runOnClient(mc->{
                watch.poll(mc);
                if(film.enabled())film.render(mc,String.format(Locale.ROOT,"%s_hearing_%04d",family().model,image++),scene);
            });
            film.throttle();
        }
        until(()->done,4);
        server(this::clear);
        client.waitTicks(2);
        var requests=watch.requested().stream().filter(relevant::contains).toList();
        var heard=watch.active().stream().filter(c->relevant.contains(c.key())).toList();
        check(requests.equals(expected.stream().map(Expected::key).toList()),
            scene+" duplicate or missing "+requests+" expected "+expected);
        check(heard.size()==expected.size(),scene+" missing channel "+heard+" expected "+expected);
        for(int i=0;i<expected.size();i++){
            var a=expected.get(i);
            var b=heard.get(i);
            check(a.key.equals(b.key()) && a.source.distanceTo(b.source())<.224,scene+" "+a+" heard "+b);
            System.out.println("WILD MATCH "+scene+" "+a+" "+b);
        }
    }

    @Override protected void verifyTick(){
        if(done)return;
        int t=(int)(level.getGameTime()-start);
        scene=form.clip()+" "+(damage?"hit":"away")+" "+t;
        if(index<form.beats().size()){
            int contact=form.contact(index);
            if(t==contact-family().cue(move,index).before())expect(index,t);
            if(t==contact){
                check((target.getHealth()<health)==damage,scene+" damage "+health+" -> "+target.getHealth());
                if(damage){
                    check(target.getLastDamageSource().getEntity()==actor,scene+" wrong victim");
                    boolean silk=family()==MATRON && (move==HollowMatronRules.BRISTLE ||
                        move==HollowMatronRules.BITE && index==1);
                    expected.add(new Expected(t,silk?"aura_hollow_matron_splat":"yard_check",
                        target.getBoundingBox().getCenter()));
                    hits++;
                    target.clearFire();
                }else misses++;
                health=target.getHealth();
                if(++index<form.beats().size())place();
                else if(follow)moveTarget(actor.position().add(0,0,5.25));
                return;
            }
        }
        check(target.getHealth()==health,scene+" damage outside contact");
        if(follow){
            if(t<form.duration())return;
            var keeper=(Gravekeeper)actor;
            check(keeper.move()==SwordTombRules.THRUST && keeper.tell()==SwordTombRules.CHAIN_WINDUP,
                scene+" missing chained thrust");
            follow=false;
            start=level.getGameTime();
            startAt=actor.position();
            move=keeper.move();
            index=0;
            form=WildDance.tomb(move,keeper.tell());
            expect(-1,0);
            place();
            return;
        }
        if(family()==GRAVE && move==SwordTombRules.RITE){
            if(t<form.duration())return;
            check(((Gravekeeper)actor).roused(),"ritual did not finish");
            expected.add(new Expected(t,"aura_tomb_awake",actor.getEyePosition()));
        }
        if(t>=form.contact(form.beats().size()-1)+2){
            done=true;
            clear();
        }
    }
}
