package dev.wildercord.ocean;

import dev.wildercord.gametest.CombatGallery;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** A water tank. Drive the normal phase-two planner through all seven
 * actions, first in the danger volumes and then outside them. */
public class TrenchGalleryTest extends CombatGallery {
    private AbyssalHunt action;
    private AbyssalHunt.Track track;
    private boolean want;
    private int hits,dodges;
    protected boolean started;
    protected volatile boolean done;
    protected int frame,beat;
    protected DepthField preview;
    private float hp;
    private Vec3 selected;

    @Override protected void prepareArena() {
        // Fill an enclosed volume from the bottom. Keep fluid updates
        // local to this disposable, isolated game-test world.
        var water=Blocks.WATER.defaultBlockState();
        var rim=Blocks.DEEPSLATE_TILES.defaultBlockState();
        for(int x=-20;x<=20;x++) for(int z=-20;z<=20;z++) for(int y=-11;y<14;y++) {
            boolean edge=Math.abs(x)==20 || Math.abs(z)==20 || y==-11;
            level.setBlock(center.offset(x,y,z),edge?rim:water,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
        }
        observer.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,8000,0,false,false));
    }

    @Override protected void record() {
        int expected=0;
        for(var dive:AbyssalHunt.values()) {
            expected+=dive.count();
            for(boolean hit:new boolean[]{true,false}) {
                server(() -> spawn(dive,hit));
                until(() -> started,80);
                if(hit) {
                    until(() -> frame>=dive.impact(0)*.62,50);
                    shot("trench_"+dive.clip+"_load");
                    for(int i=0;i<dive.count();i++) {
                        int at=dive.impact(i);
                        until(() -> frame>=at,70);
                        shot("trench_"+dive.clip+"_hit_"+i);
                    }
                }
                until(() -> done,125);
                server(this::clear);
            }
        }
        check(hits==expected && dodges==expected,"Wrong count "+hits+" / "+dodges);
        System.out.println("Thalassor confirmed "+hits+" underwater hits and "+dodges+" escapes");
    }

    protected final void spawn(AbyssalHunt hunt,boolean hit) {
        hp=HEALTH;
        frame=beat=0;
        done=started=false;
        action=hunt;
        want=hit;
        challenger(origin.add(0,.4,6));
        target.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING,400,0,false,false));
        var boss=OceanEntities.THALASSOR.create(level,EntitySpawnReason.COMMAND);
        check(boss!=null,"Missing Thalassor");
        actor=boss;
        boss.setArenaCenter(center);
        boss.snapTo(origin.x,origin.y,origin.z,0,0);
        boss.setYHeadRot(0);
        boss.setYBodyRot(0);
        boss.setHealth(boss.getMaxHealth()*.5F);
        int previous=0;
        while(previous<12 && AbyssalHunt.choose(2,previous,6)!=hunt) previous++;
        check(previous<12,"Phase two missing "+hunt);
        try {
            var fields=new String[]{"lastPhase","completed","actionCooldown"};
            int[] values={2,previous,1};
            for(int i=0;i<fields.length;i++) {
                var f=ThalassorBoss.class.getDeclaredField(fields[i]);
                f.setAccessible(true);
                f.setInt(boss,values[i]);
            }
        } catch(ReflectiveOperationException ex) { throw new AssertionError(ex); }
        boss.setTarget(target);
        level.addFreshEntity(boss);
        watchPoint(hunt);
    }

    protected final void watchPoint(AbyssalHunt hunt) {
        boolean deep=hunt==AbyssalHunt.BITE || hunt==AbyssalHunt.BREACH;
        if(deep) camera(-10,2.64,8,0,1.1,4);
        else camera(-6.8,2.4,9,0,1.1,1.81);
    }

    @Override protected void verifyTick() {
        if(done) return;
        var boss=(ThalassorBoss)actor;
        String key=action.clip;
        check(boss.isAlive() && target.isAlive(),key+" lost an actor");
        if(!started) {
            if(boss.getAttackMode()==0) return;
            started=true;
            track=AbyssalHunt.Track.aim(boss.position().add(0,1.29,0),target.getBoundingBox().getCenter());
            locate();
        } else frame++;
        if(frame==action.duration()) {
            check(boss.getAttackMode()==0 && beat==action.count(),key+" failed to recover");
            done=true;
            return;
        }
        check(boss.getAttackMode()==action.id && boss.getAttackTicks()==frame,key+" saw "+
            boss.getAttackMode()+" / "+boss.getAttackTicks()+" expected "+frame);
        check(boss.isInWater(),key+" left the water");
        if(beat<action.count() && action.impact(beat)==frame) {
            boolean actual=target.getHealth()<hp;
            check(actual==want,key+" at "+frame+" expected damage "+want+" at "+target.position()+" hp "+hp+" -> "+target.getHealth());
            if(actual) {
                check(target.getLastDamageSource().getEntity()==actor,key+" source");
                hits++;
            } else dodges++;
            hp=target.getHealth();
            if(++beat<action.count()) locate();
        } else check(target.getHealth()==hp,key+" early or repeated damage at "+frame);
        moveTarget(selected);
    }

    private void locate() {
        var latest=target.getBoundingBox().getCenter();
        var shape=action.field(track,latest,beat);
        preview=shape;
        double nearest=Double.POSITIVE_INFINITY;
        selected=null;
        // Prefer vertical escapes when possible.
        for(int z=2;z<15;z++) for(int y=-6;y<=6;y++) for(int x=-7;x<=7;x++) {
            Vec3 pt=origin.add(x,y+1.29,z);
            double distance=pt.distanceToSqr(latest)+.5*Math.abs(x)+.35*Math.abs(z-6);
            if(distance>=nearest || pt.distanceToSqr(track.mouth())<5.5) continue;
            boolean ok=true;
            for(Vec3 d:new Vec3[]{new Vec3(.24,0,0),new Vec3(0,.27,0),new Vec3(0,0,.24)}) {
                if(shape.hits(pt.add(d))!=want || shape.hits(pt.subtract(d))!=want) ok=false;
            }
            if(ok) {
                nearest=distance;
                selected=pt.add(0,-target.getBbHeight()/2,0);
            }
        }
        check(selected!=null,action+" missing diver placement "+beat+" hit="+want);
        moveTarget(selected);
    }
}
