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
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/** Native observer plus survival server fixture. Score all releases,
 * retargets, escapes and admitted hits, then interrupt the opening
 * wind-up with a lethal counter. SoundCheck reads allocated channels. */
public abstract class ShrineHearing extends CombatGallery {
    protected abstract ShrineSound family();
    protected abstract void summon(int id,boolean phase);

    private record Expected(int age,String key,Vec3 source) {}
    private final List<Expected> expected=new ArrayList<>();
    private final HashSet<String> relevant=new HashSet<>(List.of("yard_check","yard_plates"));
    private EncounterPattern form;
    private StrikeCue field;
    private int index,hits,misses,image,retargets;
    private boolean damage,interrupt;
    private float health;
    private long start;
    private volatile boolean done;
    private volatile String scene;

    @Override protected final void record(){
        for(var row:family().rows.values())for(var note:row)relevant.add(family().key(note));
        relevant.add(family().death);
        relevant.add(family().hurt);
        for(var sound:List.of(SoundEvents.BELL_RESONATE,SoundEvents.AMETHYST_BLOCK_CHIME,SoundEvents.BELL_BLOCK,
            SoundEvents.BLASTFURNACE_FIRE_CRACKLE,SoundEvents.DECORATED_POT_SHATTER,
            SoundEvents.FIRECHARGE_USE,SoundEvents.LAVA_POP))
            relevant.add(BuiltInRegistries.SOUND_EVENT.getKey(sound).toString());
        server(()->camera(-5.4,1.55,4.4,0,1.5,2));
        client.waitTicks(7);
        try(var watch=new SoundCheck(client);var film=new StreetSoundRoll(client)){
            for(int id=1;id<=6;id++)for(boolean phase:List.of(false,true)){
                listen(watch,film,id,phase,true,false);
                listen(watch,film,id,phase,false,false);
            }
            listen(watch,film,1,false,false,true);
            int changes=family()==ShrineSound.BELL?4:6;
            check(hits==34 && misses==34 && retargets==changes,
                "incomplete "+hits+" "+misses+" "+retargets);
            System.out.println("SHRINE HEARD "+family()+" "+hits+" hits "+misses+" escapes "+retargets+" retargets");
        }
    }

    private void enter(int id,boolean phase,boolean receive,boolean stop){
        expected.clear();
        index=0;
        start=level.getGameTime();
        damage=receive;
        interrupt=stop;
        done=false;
        form=family().form(id,phase);
        scene=form.clip()+" "+phase+" "+receive;
        challenger(origin.add(0,0,5.5));
        health=target.getHealth();
        summon(id,phase);
        check(actor.isAlive() && !actor.isNoAi(),"inactive guardian");
        expect(-1,0);
        if(stop)moveTarget(origin.add(0,0,2.7));
        else place();
    }

    private void expect(int i,int t){
        var note=family().note(form,i);
        var source=family().source(note,actor.position(),0,actor.tickCount,form,i,field);
        expected.add(new Expected(t,family().key(note),source));
    }

    private void place(){
        var beat=form.beats().get(index);
        var at=switch(beat.anchor()){
            case START->origin;
            case MARK->origin.add(0,0,5.5);
            case RETARGET->target.position();
            default->throw new AssertionError("new targeting path "+beat.anchor());
        };
        var aim=new Vec3(0,0,1);
        if(beat.anchor()==EncounterPattern.Anchor.RETARGET){
            aim=at.subtract(origin).multiply(1,0,1).normalize();
            check(at.distanceToSqr(origin.add(0,0,5.5))>.1,scene+" stationary retarget "+index);
            retargets++;
        }
        field=new StrikeCue(at,aim,beat.field());
        var to=station(origin,target.position(),observer.getEyePosition(),field,damage);
        check(to!=null,scene+" no available position "+index);
        moveTarget(to);
        check(field.hits(target)==damage,scene+" wrong placement "+index);
    }

    static Vec3 station(Vec3 origin,Vec3 target,Vec3 ear,StrikeCue field,boolean receive){
        var aim=field.forward();
        Vec3 best=null;
        double score=Double.POSITIVE_INFINITY;
        for(int x=-25;x<=25;x++)for(int z=-25;z<=25;z++){
            var p=origin.add(x*.5,0,z*.5);
            double distance=p.add(0,.9,0).distanceToSqr(ear);
            double cost=distance*.52+p.distanceToSqr(target);
            if(distance>88 || cost>=score || p.distanceToSqr(origin)<6.25)continue;
            var d=p.subtract(field.origin());
            double across=d.z*aim.x-d.x*aim.z,along=d.dot(aim);
            boolean valid=true;
            for(double dx:new double[]{-.14,.14})for(double dz:new double[]{-.14,.14})
                if(field.field().hits(across+dx,along+dz,0,false)!=receive)valid=false;
            if(valid){best=p;score=cost;}
        }
        return best;
    }

    private void listen(SoundCheck watch,StreetSoundRoll film,int id,boolean phase,boolean receive,boolean stop){
        watch.clear();
        server(()->enter(id,phase,receive,stop));
        for(int i=0;i<155 && !done;i++){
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
            System.out.println("SHRINE MATCH "+scene+" "+a+" "+b);
        }
    }

    @Override protected final void verifyTick(){
        if(done)return;
        int t=(int)(level.getGameTime()-start);
        scene=form.clip()+" "+(interrupt?"counter":damage?"hit":"away")+" "+t;
        if(interrupt){
            if(t==6){
                var src=target.damageSources().playerAttack(target);
                check(actor.hurtServer(level,src,19) && actor.isAlive(),"wound refused");
                expected.add(new Expected(t,family().hurt,actor.getBoundingBox().getCenter()));
                check(!actor.hurtServer(level,src,19),"duplicate wound");
            }
            if(t==22){
                var pos=actor.getBoundingBox().getCenter();
                check(actor.hurtServer(level,target.damageSources().playerAttack(target),8192)
                    && !actor.isAlive(),"finisher refused");
                expected.add(new Expected(t,family().death,pos));
            }
            check(target.getHealth()==health,scene+" released after death");
            if(t>=form.contact(0)+4)done=true;
            return;
        }
        check(actor.position().distanceToSqr(origin)<.0001,scene+" left plinth");
        if(index<form.beats().size() && t==form.contact(index)){
            expect(index,t);
            check((target.getHealth()<health)==damage,scene+" damage "+health+" -> "+target.getHealth());
            if(damage){
                check(target.getLastDamageSource().getEntity()==actor,scene+" attribution");
                expected.add(new Expected(t,"yard_check",target.getBoundingBox().getCenter()));
                hits++;
                target.clearFire();
            }else misses++;
            health=target.getHealth();
            if(++index<form.beats().size())place();
            return;
        }
        check(target.getHealth()==health,scene+" damage outside contact");
        if(t>=form.contact(form.beats().size()-1)+4)done=true;
    }
}
