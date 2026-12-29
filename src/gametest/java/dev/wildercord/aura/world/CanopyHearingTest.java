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
import net.minecraft.world.phys.Vec3;

import static dev.wildercord.aura.world.CoilSound.*;
import static dev.wildercord.aura.world.SerpentRules.*;

/** One real observer hears both the passing head and the contact. The
 * server challenger receives every strike or escapes the entire phrase. */
public class CanopyHearingTest extends CombatGallery {
    private record Event(int tick,String key,Vec3 at){}
    private final List<Event> expected=new ArrayList<>();
    private final HashSet<String> relevant=new HashSet<>(List.of(
        "matter_slide","aura_serpent_constrict","yard_check","yard_plates"));
    private EncounterPattern form;
    private StrikeCue field;
    private int move,index,held,hits,misses,presses,image;
    private boolean damage;
    private float health;
    private long start;
    private volatile boolean done;
    private volatile String scene;

    @Override protected void record(){
        for(var row:CROWN.values())for(var cue:row)relevant.add(cue.key());
        try(var watch=new SoundCheck(client);var film=new StreetSoundRoll(client)){
            for(int id=ARBOR;id<=ORCHID;id++){
                boolean behind=id==BOA;
                server(()->camera(-5.7,2.06,behind?-.5:3.25,0,2.3,behind?-.3:1.8));
                client.waitTicks(7);
                for(boolean wet:List.of(false,true))for(boolean receive:List.of(true,false))
                    listen(watch,film,id,wet,receive);
            }
            server(()->camera(-3.5,2.75,5.5,0,1.7,5.5));
            client.waitTicks(7);
            for(boolean receive:List.of(true,false))listen(watch,film,RING_COIL,false,receive);
        }
        check(hits==25 && misses==25 && presses==SQUEEZE_TICKS/SQUEEZE_EVERY,
            "incomplete canopy "+hits+" "+misses+" "+presses);
        System.out.println("CROWN HEARD "+hits+" hits "+misses+" escapes "+presses+" squeezes");
    }

    private void enter(int id,boolean wet,boolean receive){
        expected.clear();
        index=held=0;
        start=level.getGameTime();
        move=id;
        damage=receive;
        done=false;
        form=Canopy.of(id,wet);
        scene=(form==null?"coil":form.clip())+" "+receive;
        challenger(origin.add(0,0,5.5));
        health=target.getHealth();
        var snake=Guardians.SERPENT.create(level,EntitySpawnReason.COMMAND);
        actor=snake;
        snake.bind(center.offset(0,0,-4),0);
        actor.snapTo(origin.x,origin.y,origin.z,0,0);
        actor.setYHeadRot(0);
        actor.setYBodyRot(0);
        check(level.addFreshEntity(actor),"spawn");
        actor.setTarget(target);
        snake.emerged(wet);
        snake.begin(level,id,target,false);
        if(form==null){
            expect(0,"aura_serpent_uncoil",actor.position().add(0,.86,0));
        }else{
            place();
            expect(-1,0);
        }
    }

    private void expect(int t,String key,Vec3 at){expected.add(new Event(t,key,at));}
    private void expect(int i,int t){
        var cue=CROWN.get(move).get(i+1);
        var at=source(cue,actor.position(),actor.yBodyRot,move,t,form.contact(0),field);
        expect(t,cue.key(),at);
    }

    private void place(){
        var beat=form.beats().get(index);
        var at=switch(beat.anchor()){
            case MARK->origin.add(0,0,5.5);
            case START->origin;
            case RETARGET->target.position();
            default->throw new AssertionError("unhandled anchor "+beat.anchor());
        };
        boolean turned=beat.anchor()==EncounterPattern.Anchor.RETARGET;
        if(turned)check(at.distanceTo(origin.add(0,0,5.5))>1,"retarget still on original mark");
        field=new StrikeCue(at,turned?at.subtract(origin):new Vec3(0,0,1),beat.field());
        var to=WildHearingTest.station(origin,actor.position(),target.position(),observer.getEyePosition(),field,damage);
        check(to!=null,scene+" no station "+index);
        moveTarget(to);
        check(field.hits(target)==damage,scene+" wrong placement "+index);
    }

    private void listen(SoundCheck watch,StreetSoundRoll film,int id,boolean wet,boolean receive){
        watch.clear();
        server(()->enter(id,wet,receive));
        for(int i=0;i<150 && !done;i++){
            client.waitTicks(1);
            client.runOnClient(mc->{
                watch.poll(mc);
                if(film.enabled())film.render(mc,String.format(Locale.ROOT,"canopy_hearing_%04d",image++),scene);
            });
            film.throttle();
        }
        until(()->done,4);
        client.waitTicks(2);
        var requests=watch.requested().stream().filter(relevant::contains).toList();
        var heard=watch.active().stream().filter(c->relevant.contains(c.key())).toList();
        check(requests.equals(expected.stream().map(Event::key).toList()),
            scene+" duplicate or missing "+requests+" expected "+expected);
        check(heard.size()==expected.size(),scene+" missing channel "+heard+" expected "+expected);
        for(int i=0;i<expected.size();i++){
            var a=expected.get(i);
            var b=heard.get(i);
            check(a.key.equals(b.key()) && a.at.distanceTo(b.source())<.224,scene+" "+a+" heard "+b);
            System.out.println("CROWN MATCH "+scene+" "+a+" "+b);
        }
    }

    private void checkDamage(int t,boolean hit,boolean reaction){
        check((target.getHealth()<health)==hit,scene+" damage "+health+" -> "+target.getHealth());
        if(hit){
            check(target.getLastDamageSource().getEntity()==actor,scene+" wrong attacker");
            if(reaction)expect(t,"yard_check",target.getBoundingBox().getCenter());
        }
        health=target.getHealth();
    }

    private void ring(int t){
        var snake=(RootcoilSerpent)actor;
        var at=actor.position();
        int lap=t-RING_SET;
        if(lap==1)expect(t,"matter_slide",at.add(0,.18,0));
        if(lap==RING_LAP/4)expect(t,"aura_serpent_hiss",
            head(at,actor.yBodyRot,RING_COIL,t,snake.tell(),snake.side()));
        if(lap==3*RING_LAP/4)expect(t,"matter_leaves",at.add(0,.22,0));
        if(lap==RING_LAP+1)expect(t,"matter_snap",at.add(0,.26,0));
        if(!damage && t==18)moveTarget(origin.add(-7.5,0,6));
        if(snake.move()==SQUEEZE && held==0){
            check(damage,"caught after leaving the circle");
            held=t;
            expect(t,"aura_serpent_constrict",target.getBoundingBox().getCenter());
        }
        int age=held==0?0:t-held;
        if(age==25 || age==55)expect(t,"aura_serpent_constrict",target.getBoundingBox().getCenter());
        boolean pressure=age>0 && age%SQUEEZE_EVERY==0;
        checkDamage(t,pressure,age%(SQUEEZE_EVERY*2)==0);
        if(pressure)presses++;
        if(lap>=RING_LAP+RING_CLOSE){
            check(!damage || held>0,"missing hold");
            if(!damage || age>=SQUEEZE_TICKS){done=true;clear();}
        }
    }

    @Override protected void verifyTick(){
        if(done)return;
        int t=(int)(level.getGameTime()-start);
        scene=(form==null?"coil":form.clip())+" "+(damage?"hit":"away")+" "+t;
        if(form==null){ring(t);return;}
        if(index<form.beats().size()){
            int contact=form.contact(index);
            if(t==contact-CROWN.get(move).get(index+1).lead())expect(index,t);
            if(t==contact){
                checkDamage(t,damage,true);
                if(damage)hits++;else misses++;
                if(++index<form.beats().size())place();
                return;
            }
        }
        check(target.getHealth()==health,scene+" damage outside contact");
        if(t>=form.contact(form.beats().size()-1)+2){done=true;clear();}
    }
}
