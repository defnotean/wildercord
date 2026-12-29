package dev.wildercord.trials;

import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.TrialLandmark;
import dev.wildercord.client.trials.BedrockGeoRig;
import dev.wildercord.content.WildercordSounds;
import dev.wildercord.world.sites.SoundCheck;
import dev.wildercord.world.sites.StreetSoundRoll;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** A real phase change followed by a player-inflicted wound and defeat.
 * Resolve the equivalent bones on the client independently from the server
 * sampler. Verify one audible channel for each admitted voice event. */
public final class TrialVoiceTest extends TrialStage {
    private record Take(String key,Vec3 base,Vec3 at,float yaw,int ticks,int move,float elapsed) {}
    private final List<Take> takes=new ArrayList<>();
    private TrialScore score;
    private int frame,image;
    private volatile boolean done;

    @Override protected void record() {
        server(() -> camera(-4.1,.96,5.3,0,1.8,1.2));
        client.waitTicks(7);
        shot("trial_voice");
        try(var watch=new SoundCheck(client);var film=new StreetSoundRoll(client)) {
            for(var boss:TrialScore.values()) {
                var name=boss.name().toLowerCase(Locale.ROOT);
                client.runOnClient(mc -> {
                    for(var role:List.of("breath","rise","hurt","death")) {
                        var id=TrialSound.voiceKey(boss,role);
                        check(WildercordSounds.kit(id)!=null,"Voice missing "+id);
                        var event=mc.getSoundManager().getSoundEvent(Wildercord.id(id));
                        check(event!=null && event.getWeight()>0 && event.getSubtitle()!=null,"Unresolved "+id);
                        check(!event.getSubtitle().getString().startsWith("subtitles."),"No caption "+id);
                    }
                });
                watch.clear();
                server(() -> {
                    score=boss;
                    frame=0;
                    done=false;
                    takes.clear();
                    guardian(score,6,false);
                });
                for(int i=0;!done && i<125;i++) {
                    client.waitTicks(1);
                    client.runOnClient(mc -> {
                        watch.poll(mc);
                        if(film.enabled())
                            film.render(mc,String.format(Locale.ROOT,"trial_voice_%04d",image++),name);
                    });
                    film.throttle();
                }
                until(() -> done,5);
                client.waitTicks(2);
                var requests=watch.requested();
                var heard=watch.active();
                client.runOnClient(mc -> compare(name,requests,heard));
                server(this::clear);
            }
        }
    }

    private void remember(String role) {
        takes.add(new Take(TrialSound.voiceKey(score,role),actor.position(),TrialLandmark.body(actor),
            actor.yBodyRot,actor.tickCount,move(),((TrialBoss)actor).elapsed(0)));
    }

    @Override protected void verifyTick() {
        if(done) return;
        switch(++frame) {
            case 1 -> {
                remember("breath");
                actor.playAmbientSound();
            }
            case 5 -> actor.setHealth(actor.getMaxHealth()*.45F);
            case 6 -> remember("rise");
            case 22 -> {
                check(move()>=3,score+" expected an active cast");
                // No breath is allowed over the guardian's active warning.
                actor.playAmbientSound();
                remember("hurt");
                check(actor.hurtServer(level,level.damageSources().playerAttack(target),6),score+" wound rejected");
            }
            case 39 -> {
                remember("death");
                check(actor.hurtServer(level,level.damageSources().playerAttack(target),actor.getMaxHealth()*4)
                    && !actor.isAlive(),score+" still alive");
            }
            case 94 -> done=true;
        }
    }

    private void compare(String name,List<String> requests,List<SoundCheck.Cue> heard) {
        var rig=BedrockGeoRig.load(Wildercord.id("models/entity/trials/"+name+".geo.json"),
            Wildercord.id("animations/entity/trials/"+name+".animation.json"));
        check(takes.size()==4,name+" incomplete voice scenes");
        long previous=Long.MIN_VALUE;
        for(var take:takes) {
            var match=heard.stream().filter(c -> c.key().equals(take.key())).toList();
            check(!match.isEmpty(),take.key()+" no active channel "+requests);
            var channel=match.getFirst();
            check(channel.tick()>previous,take.key()+" out of order "+heard);
            if(!take.key().endsWith("_breath"))
                check(Collections.frequency(requests,take.key())==1 && match.size()==1,"Duplicate "+take.key());
            else check(match.getLast().tick()<=channel.tick()+12,"Breathing over a cast "+match);
            previous=channel.tick();
            check(channel.source().distanceTo(take.at())<.24,"Displaced "+channel+" expected "+take.at());
            var rendered=rendered(name,rig,take);
            check(rendered.distanceTo(take.at())<.04,take.key()+" rig "+rendered+" vs "+take.at());
            System.out.println("TRIAL VOICE "+take+" client "+rendered+" channel "+channel);
        }
    }

    private Vec3 rendered(String name,BedrockGeoRig rig,Take take) {
        String prefix="animation."+name+".";
        String base=prefix+(take.move()==1?"stride":"idle");
        String clip=null;
        float time=0,weight=0;
        var pattern=score.pattern(take.move());
        if(pattern!=null) {
            clip=prefix+pattern.clip();
            time=pattern.clipTime(take.elapsed());
            weight=pattern.weight(take.elapsed());
        } else if(take.move()==4 && score==TrialScore.NYXARA) {
            clip=prefix+"total_eclipse";
            time=BedrockGeoRig.strikeTime(take.elapsed(),NyxaraRules.ECLIPSE_TELL_TICKS);
            weight=Math.min(1,take.elapsed()/3);
        } else check(take.move()<2,name+" changed rotation, verify pose "+take.move());
        var basis=new Matrix4f().rotateY((float)Math.toRadians(180-take.yaw())).scale(1F/16);
        float age=take.ticks()/20F;
        var p=switch(score) {
            case KHARVOK -> basis.mul(rig.socket("chimney",base,age,clip,time,weight))
                .transformPosition(0,13.9F,0,new Vector3f());
            case NYXARA -> {
                var left=new Matrix4f(basis).mul(rig.socket("upper_left",base,age,clip,time,weight))
                    .transformPosition(-12,.8F,-.3F,new Vector3f());
                var right=basis.mul(rig.socket("upper_right",base,age,clip,time,weight))
                    .transformPosition(12,.8F,-.3F,new Vector3f());
                yield left.lerp(right,.5F);
            }
            case VAELKHOR -> basis.mul(rig.socket("clapper",base,age,clip,time,weight))
                .transformPosition(0,-4.42F,0,new Vector3f());
        };
        return take.base().add(p.x,p.y,p.z);
    }
}
