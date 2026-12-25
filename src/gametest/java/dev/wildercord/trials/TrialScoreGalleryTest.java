package dev.wildercord.trials;

import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.combat.StrikeCue;
import dev.wildercord.gametest.CombatGallery;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Stage a fight at each point in a guardian's rotation and run it twice.
 * Only the completed-action counter is seeded. The production AI chooses
 * and starts the action and the normal server resolves every contact. */
public final class TrialScoreGalleryTest extends CombatGallery {
    private TrialScore score;
    private EncounterPattern action;
    private int slot,index,hits,dodges,expected;
    private boolean damage,started,done;
    private long began;
    private Vec3 start,forward,mark;
    private float hp;

    @Override protected void record() {
        for(var guardian:TrialScore.values()) for(int move:List.of(2,5,6,7,8)) {
            var pattern=guardian.pattern(move);
            expected+=pattern.beats().size();
            for(boolean hit:List.of(true,false)) {
                server(() -> create(guardian,move,pattern,hit));
                String key="trial_"+pattern.clip();
                until(() -> started,70);
                if(hit) {
                    until(() -> age()>=pattern.contact(0)*.55,48);
                    shot(key+"_load");
                    for(int i=0;i<pattern.beats().size();i++) {
                        int contact=pattern.contact(i);
                        until(() -> age()>=contact,64);
                        shot(key+"_hit_"+i);
                    }
                }
                until(() -> done,140);
                server(this::clear);
            }
        }
        check(hits==expected && dodges==expected,"Contact coverage "+hits+"/"+dodges+" expected "+expected);
        System.out.println("Trial fields confirmed "+hits+" contacts and "+dodges+" dodges");
    }

    private void create(TrialScore guardian,int move,EncounterPattern pattern,boolean hit) {
        score=guardian;
        slot=move;
        action=pattern;
        damage=hit;
        started=done=false;
        index=0;
        hp=HEALTH;
        challenger(origin.add(0,0,3));
        actor=switch(guardian) {
            case KHARVOK -> CoopTrialContent.KHARVOK.create(level,EntitySpawnReason.COMMAND);
            case NYXARA -> CoopTrialContent.NYXARA.create(level,EntitySpawnReason.COMMAND);
            case VAELKHOR -> CoopTrialContent.VAELKHOR.create(level,EntitySpawnReason.COMMAND);
        };
        check(actor!=null,score.name());
        ((TrialBoss)actor).configureTrial(center,center.offset(0,0,-17),center.offset(0,0,17),1,false);
        int previous=0;
        while(previous<20 && score.move(previous,false)!=move) previous++;
        check(previous<20,"Unreachable "+pattern.clip());
        try {
            var count=actor.getClass().getDeclaredField("completedAttacks");
            count.setAccessible(true);
            count.setInt(actor,previous);
        } catch(ReflectiveOperationException ex) { throw new AssertionError(ex); }
        actor.snapTo(origin.x,origin.y,origin.z,0,0);
        actor.setYHeadRot(0);
        actor.setYBodyRot(0);
        level.addFreshEntity(actor);
        boolean wide=pattern.beats().stream().anyMatch(b -> b.anchor()==EncounterPattern.Anchor.ARENA);
        camera(wide?-11:-7.5,wide?10:4.15,wide?15:12.6,0,wide?.25:1.6,wide?0:2.3);
    }

    private int move() {
        return switch(actor) {
            case VaelkhorBoss boss -> boss.move();
            case NyxaraBoss boss -> boss.move();
            case KharvokBoss boss -> boss.move();
            default -> throw new AssertionError();
        };
    }

    private long age() { return level.getGameTime()-began; }

    @Override protected void verifyTick() {
        if(done) return;
        String key=action.clip();
        check(actor.isAlive() && target.isAlive(),key+" lost an actor");
        if(!started) {
            if(move()<2) return;
            check(move()==slot,key+" AI chose "+move());
            started=true;
            began=level.getGameTime();
            start=actor.position();
            mark=target.position();
            forward=mark.subtract(start).multiply(1,0,1).normalize();
            choosePosition();
        }
        if(age()>=action.duration()) {
            check(move()==0 && index==action.beats().size(),key+" never recovered");
            done=true;
            return;
        }
        check(move()==slot,key+" interrupted at "+age());
        if(index==action.beats().size() || age()!=action.contact(index)) {
            check(target.getHealth()==hp,key+" unannounced damage at "+age());
            return;
        }
        boolean actual=target.getHealth()<hp;
        check(damage==actual,key+" contact "+index+" at "+target.position()+" expected hit "+damage+" hp "+hp+" -> "+target.getHealth());
        if(actual) {
            check(target.getLastDamageSource()!=null && target.getLastDamageSource().getEntity()==actor,key+" attribution");
            hits++;
        } else dodges++;
        hp=target.getHealth();
        if(++index<action.beats().size()) choosePosition();
    }

    private void choosePosition() {
        var beat=action.beats().get(index);
        var centerOfField=switch(beat.anchor()) {
            case START -> start;
            case MARK -> mark;
            case ARENA -> origin;
            case FOOT -> actor.position();
            case RETARGET -> target.position();
        };
        Vec3 aim=forward;
        if(beat.anchor()==EncounterPattern.Anchor.RETARGET)
            aim=target.position().subtract(actor.position()).multiply(1,0,1).normalize();
        var cue=new StrikeCue(centerOfField,aim,beat.field());
        Vec3 destination=null;
        double best=Double.MAX_VALUE;
        for(int x=-28;x<=28;x++) for(int z=-28;z<=28;z++) {
            var candidate=origin.add(x*.5,0,z*.5);
            if(candidate.distanceToSqr(origin)>15*15) continue;
            double near=candidate.distanceToSqr(target.position());
            if(near>=best) continue;
            var d=candidate.subtract(centerOfField);
            double across=d.z*aim.x-d.x*aim.z,along=d.dot(aim);
            boolean ok=true;
            for(double dx=-.12;dx<.2;dx+=.24) for(double dz=-.12;dz<.2;dz+=.24)
                if(cue.field().hits(across+dx,along+dz,0,false)!=damage) ok=false;
            if(!ok) continue;
            destination=candidate;
            best=near;
        }
        check(destination!=null,action.clip()+" unreachable hit="+damage+" beat "+index);
        moveTarget(destination);
        check(cue.hits(target)==damage,action.clip()+" placement");
    }
}
