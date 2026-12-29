package dev.wildercord.aura.world;

import dev.wildercord.gametest.CombatGallery;
import dev.wildercord.world.sites.SoundCheck;
import dev.wildercord.world.sites.StreetSoundRoll;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import static dev.wildercord.aura.world.SerpentRules.*;

/** Script the challenger's decisions. After admission the boss runs on its
 * own clock through commitment, contact and recovery. Observe active channels
 * alongside the real damage result and the actual end of every animation. */
public class SerpentHearingTest extends CombatGallery {
    private static final Set<String> STOCK=Set.of("minecraft:entity.player.attack.sweep",
        "minecraft:entity.sniffer.digging","minecraft:block.rooted_dirt.hit",
        "minecraft:block.rooted_dirt.break","minecraft:block.honey_block.slide",
        "minecraft:block.beehive.drip","minecraft:entity.llama.spit",
        "minecraft:entity.ravager.roar","minecraft:entity.generic.explode");
    private static boolean relevant(String key){
        return key.startsWith("aura_serpent_") || key.startsWith("matter_") ||
               key.startsWith("yard_") || STOCK.contains(key);
    }
    private record Cue(int tick,String key,Vec3 source){}
    private final List<Cue> expected=new ArrayList<>();
    private RootcoilSerpent snake;
    private int id,tell,stop,image,boil,contacts;
    private boolean receive,wet;
    private float health;
    private long start;
    private Vec3 last;
    private volatile boolean done;
    private volatile String scene;

    private void expect(int tick,String key,Vec3 at){expected.add(new Cue(tick,key,at));}
    private Vec3 face(){return CoilSound.face(snake);}
    private Vec3 tip(int t){return CoilSound.sweep(origin,0,t,tell,snake.side());}

    @Override protected void record(){
        try(var watch=new SoundCheck(client);var film=new StreetSoundRoll(client)){
            for(int move:List.of(DORMANT,STRIKE,LUNGE,TAIL_SLAM,TAIL_SWEEP,CONSTRICT,ROOT_LINE,HOOD_SPRAY,DIVE)){
                server(()->{
                    if(move==TAIL_SWEEP)camera(-1.8,2.7,-.3,0,1,0);
                    else if(move==ROOT_LINE)camera(-3.2,2.8,6.6,0,1.57,4.3);
                    else if(move==DIVE)camera(-1.6,1.5,1,0,1.65,.2);
                    else camera(-5.45,2.5,3.85,0,2.11,2.9);
                });
                client.waitTicks(7);
                if(move==DORMANT)listen(watch,film,move,false,true);
                else for(boolean landed:List.of(false,true)){
                    listen(watch,film,move,false,landed);
                    if(move==ROOT_LINE)listen(watch,film,move,true,landed);
                }
            }
            server(()->{flood();camera(0,.35,0,0,1.2,4);});
            client.waitTicks(10);
            listen(watch,film,DIVE,true,true);
        }
    }

    /** Match the real water ring used in CanopyGalleryTest. */
    private void flood(){
        for(int x=-17;x<=17;x++)for(int z=-17;z<=17;z++){
            double r=Math.hypot(x,z);
            if(r<7 || r>17)continue;
            for(int y=-6;y<=-1;y++){
                var block=r<8 || r>=16 || y==-6?Blocks.DEEPSLATE_TILES:y==-1?Blocks.AIR:Blocks.WATER;
                level.setBlock(center.offset(x,y,z),block.defaultBlockState(),2);
            }
        }
    }

    private void enter(int move,boolean extra,boolean landed){
        id=move;
        receive=landed;
        wet=extra;
        done=false;
        expected.clear();
        contacts=boil=0;
        last=null;
        start=level.getGameTime();
        boolean swim=id==DIVE && wet;
        scene=key(id)+" "+wet+" "+receive;
        double range=switch(move){
            case LUNGE->7.5;
            case ROOT_LINE->8;
            case DIVE->swim?0:6.5;
            case TAIL_SWEEP,HOOD_SPRAY->5;
            default->3.2;
        };
        challenger(origin.add(0,0,range));
        health=target.getHealth();
        snake=Guardians.SERPENT.create(level,EntitySpawnReason.COMMAND);
        actor=snake;
        snake.bind(swim || id==DORMANT?center:center.offset(0,0,-4),0);
        snake.addTag(dev.wildercord.wildlife.WhiteRabbitRules.BOSS_RUSH_TAG);
        snake.snapTo(origin.x,origin.y,origin.z+(swim?3.8:0),0,0);
        snake.setYHeadRot(0);
        snake.setYBodyRot(0);
        check(level.addFreshEntity(actor),"spawn");
        actor.setTarget(target);
        if(id==DORMANT){
            snake.hurtServer(level,level.damageSources().playerAttack(target),1);
            check(snake.move()==UNCOIL,"guardian disabled or asleep");
            expect(0,"aura_serpent_wake",face());
            stop=UNCOIL_TICKS+2;
            return;
        }
        snake.emerged(id==ROOT_LINE && wet);
        if(id==DIVE)snake.diveIn(level,!swim);
        else snake.begin(level,id,target,false);
        tell=snake.tell();
        stop=switch(id){
            case STRIKE->{expect(0,"matter_inhale",face());yield tell+2;}
            case LUNGE->{expect(0,"matter_slide",origin.add(0,.2,0));yield tell+LUNGE_TICKS;}
            case TAIL_SLAM->{expect(0,"aura_serpent_challenge",face());yield tell;}
            case TAIL_SWEEP->{expect(0,"matter_leaves",tip(0));yield tell+SWEEP_TICKS;}
            case CONSTRICT->{expect(0,"aura_serpent_uncoil",origin.add(0,.86,0));yield tell+1;}
            case ROOT_LINE->{expect(0,"matter_vine",face());yield tell+ROOT_STUCK;}
            case HOOD_SPRAY->{expect(0,"matter_pool",face());yield tell+SPRAY_TICKS;}
            case DIVE->{expect(0,swim?"aura_serpent_dive":"aura_serpent_challenge",face());yield swim?155:tell+12;}
            default->throw new AssertionError("unhandled move");
        };
    }

    private void listen(SoundCheck watch,StreetSoundRoll film,int move,boolean extra,boolean landed){
        watch.clear();
        server(()->enter(move,extra,landed));
        for(int i=0;i<170 && !done;i++){
            client.waitTicks(1);
            client.runOnClient(mc->{
                watch.poll(mc);
                if(film.enabled())film.render(mc,String.format(Locale.ROOT,"serpent_hearing_%04d",image++),scene);
            });
            film.throttle();
        }
        until(()->done,4);
        client.waitTicks(2);
        var requests=watch.requested().stream().filter(SerpentHearingTest::relevant).toList();
        var heard=watch.active().stream().filter(c->relevant(c.key())).toList();
        check(requests.equals(expected.stream().map(Cue::key).toList()),
            scene+" duplicate or missing "+requests+" expected "+expected);
        check(heard.size()==expected.size(),scene+" missing channel "+heard+" expected "+expected);
        for(int i=0;i<expected.size();i++){
            var a=expected.get(i);
            var b=heard.get(i);
            check(a.key.equals(b.key()) && a.source.distanceTo(b.source())<.224,scene+" "+a+" heard "+b);
            System.out.println("SERPENT MATCH "+scene+" "+a+" "+b);
        }
    }

    private void roots(int t){
        int age=t-tell;
        if(age==-ROOT_LOCK){
            expect(t,"matter_trunk",origin.add(0,.22,0));
            if(wet && receive)moveTarget(origin.add(8*Math.sin(Math.toRadians(ROOT_FAN)),0,
                8*Math.cos(Math.toRadians(ROOT_FAN))));
        }
        if(age==0)expect(t,"aura_serpent_debris",origin.add(0,.22,2.6));
        if(age==3 || age==6 && wet || age==9){
            double angle=wet?Math.toRadians((6-age)/3*ROOT_FAN):0;
            double radius=SerpentRules.roots(age);
            expect(t,age==3?"matter_wood":age==6?"matter_trunk":"matter_seed",
                origin.add(radius*Math.sin(angle),.24,radius*Math.cos(angle)));
        }
        if(age==ROOT_STUCK-7)expect(t,"matter_scree",origin.add(0,.23,2.6));
        if(age==ROOT_STUCK)expect(t,"aura_serpent_debris",origin.add(0,.25,2.6));
    }

    private void water(int t){
        if(!wet){
            if(t==6)expect(t,"matter_wood",origin.add(0,.25,0));
            if(t==tell-8)expect(t,"matter_roll",origin.add(0,.27,0));
            if(t==tell)expect(t,"yard_fault",origin.add(0,.2,0));
            if(t==tell+4)expect(t,"matter_trunk",origin.add(4*ROUSE_SPEED,.17,0));
            if(t==tell+12)expect(t,"matter_seed",origin.add(-12*ROUSE_SPEED,.17,0));
            return;
        }
        if(t==DIVE_TICKS-2)expect(t,"matter_slosh",origin.add(0,-1,RING));
        if(snake.move()==SUBMERGED){
            var at=snake.position();
            var surface=new Vec3(at.x,origin.y-1,at.z);
            if(boil==0 && last!=null && at.distanceToSqr(last)<1.e-6){
                boil=t;
                expect(t,"matter_pool",surface);
                stop=t+BURST_TELL-1+BURST_TICKS;
            }
            if(boil!=0 && t==boil+BURST_TELL-10)expect(t,"aura_serpent_burst",surface);
            last=at;
        }
        if(boil!=0 && t==boil+BURST_TELL-1)check(snake.move()==BURST,"mistimed breach");
    }

    @Override protected void verifyTick(){
        if(done)return;
        int t=(int)(level.getGameTime()-start);
        if(t==0)return;
        scene=key(id)+" "+wet+" "+receive+" "+t;
        if(!receive){
            if(id==TAIL_SWEEP && t==tell)moveTarget(origin.add(0,1.22,5));
            else if(id==DIVE && t==tell)moveTarget(origin.add(0,0,13.4));
            else if(id!=TAIL_SWEEP && id!=DIVE && t==tell-1)moveTarget(origin.add(-7.5,0,.8));
        }
        switch(id){
            case DORMANT->{
                if(t==UNCOIL_TICKS/2)expect(t,"aura_serpent_uncoil",face());
                if(t==UNCOIL_TICKS)expect(t,"aura_serpent_challenge",face());
                if(t==stop){
                    var source=face();
                    snake.kill(level);
                    check(!snake.isAlive(),"death fixture still alive");
                    expect(t,"aura_serpent_death",source);
                }
            }
            case STRIKE->{
                if(t==tell-STRIKE_LOCK)expect(t,"aura_serpent_hiss",face());
                if(t==tell)expect(t,"aura_serpent_strike",face());
            }
            case LUNGE->{
                if(t==tell-LUNGE_LOCK)expect(t,"aura_serpent_hiss",face());
                if(t==tell)expect(t,"aura_serpent_lunge",face());
                if(!receive && t==tell+LUNGE_TICKS-1){
                    check(snake.move()==SPRAWLED,"missed rush without recovery");
                    expect(t,"matter_slam",snake.position().add(0,.23,0));
                }
            }
            case TAIL_SLAM->{
                if(t==tell-8)expect(t,"aura_serpent_slam",CoilSound.hammer(origin,0,t,tell));
                if(t==tell)expect(t,"yard_fault",origin.add(0,.16,SLAM_AHEAD));
            }
            case TAIL_SWEEP->{
                if(t==6)expect(t,"matter_scree",tip(t));
                if(t==tell)expect(t,"matter_gust",tip(t));
                if(t==tell+5)expect(t,"matter_snap",tip(t));
            }
            case CONSTRICT->{
                if(t==tell){
                    check((snake.move()==SQUEEZE)==receive,"grab disagrees with lock");
                    if(receive)expect(t,"aura_serpent_constrict",target.getBoundingBox().getCenter());
                }
            }
            case ROOT_LINE->roots(t);
            case HOOD_SPRAY->{
                if(t==tell-10)expect(t,"aura_serpent_hiss",face());
                if(t==tell)expect(t,"matter_spray",face());
                if(t==tell+SPRAY_TICKS/2)expect(t,"matter_seed",face());
                if(t==tell+SPRAY_TICKS)expect(t,"matter_slosh",
                    CoilSound.head(snake.position(),snake.yBodyRot,HOOD_SPRAY,t,tell,snake.side()));
            }
            case DIVE->water(t);
            default->throw new AssertionError("unhandled move");
        }
        if(health>target.getHealth()){
            check(receive && target.getLastDamageSource().getEntity()==snake,"wrong contact "+scene);
            health=target.getHealth();
            expect(t,"yard_check",target.getBoundingBox().getCenter());
            contacts++;
        }
        if(t<stop)return;
        if(id==DIVE && wet){
            check(boil>0 && snake.move()==RECOVER,"unfinished breach");
            expect(t,"aura_serpent_strike",CoilSound.head(snake.position(),snake.yBodyRot,
                BURST,BURST_TICKS,0,snake.side()));
        }
        check(contacts==(receive && id!=DORMANT && id!=CONSTRICT?1:0),"contacts "+contacts+" "+scene);
        done=true;
        clear();
    }
}
