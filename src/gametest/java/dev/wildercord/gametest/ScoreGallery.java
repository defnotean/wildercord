package dev.wildercord.gametest;

import dev.wildercord.combat.EncounterPattern;
import dev.wildercord.combat.StrikeCue;
import net.minecraft.world.phys.Vec3;
import java.util.List;

/** Exercises every strike twice. A real mob with AI enabled is committed
 * to a selected action at the first tick. Only the challenger is moved. */
public abstract class ScoreGallery extends CombatGallery {
    protected int slot;
    protected EncounterPattern action;
    protected boolean damage, done;
    protected int hits, dodges, expected;
    private int index;
    private long began;
    private Vec3 mark, forward;
    private float hp;
    protected abstract void enter();
    protected abstract int move();

    protected final void runAction(int id,EncounterPattern pattern) {
        expected+=pattern==null?1:pattern.beats().size();
        for(boolean hit:List.of(true,false)) {
            server(() -> {
                slot=id;
                action=pattern;
                damage=hit;
                done=false;
                index=0;
                hp=HEALTH;
                began=level.getGameTime();
                enter();
                check(actor.isAlive() && !actor.isNoAi(),"Missing active actor "+slot);
                mark=target.position();
                forward=mark.subtract(actor.position()).multiply(1,0,1).normalize();
                check(move()==slot,"Expected "+slot+" got "+move());
                if(action!=null) choosePosition();
            });
            if(hit && action!=null) {
                for(int i=0;i<pattern.beats().size();i++) {
                    int contact=pattern.contact(i);
                    until(() -> age()>=contact-4,105);
                    shot("tell_"+pattern.clip()+"_"+i);
                    until(() -> age()>=contact,55);
                    shot("hit_"+pattern.clip()+"_"+i);
                }
            } else if(hit) photograph();
            else survey();
            until(() -> done,180);
            server(() -> {
                leave();
                clear();
            });
        }
    }

    protected void leave() {}
    protected void photograph() {}
    protected void survey() {}
    protected void reactive() { throw new AssertionError("Unexpected reactive move "+slot); }
    protected final int age() { return (int)(level.getGameTime()-began); }
    protected final void confirmed(boolean actual,String key) {
        check(actual==damage,key+" hit="+actual+" expected="+damage+" actor="+actor.position()+" target="+target.position());
        if(actual) hits++; else dodges++;
    }

    @Override protected final void verifyTick() {
        if(done) return;
        check(actor.isAlive() && target.isAlive(),"Lost actor "+slot);
        if(action==null) {
            reactive();
            return;
        }
        String key=action.clip();
        if(age()>=action.duration()) {
            check(move()!=slot && index==action.beats().size(),key+" never recovered");
            done=true;
            return;
        }
        check(move()==slot,key+" interrupted at "+age()+" by "+move());
        if(index==action.beats().size() || age()!=action.contact(index)) {
            check(target.getHealth()==hp,key+" unannounced damage at "+age()+" hp "+target.getHealth()+" vs "+hp);
            return;
        }
        boolean actual=target.getHealth()<hp;
        confirmed(actual,key+" contact "+index+" at "+age()+" hp "+hp+" -> "+target.getHealth());
        if(actual) {
            check(target.getLastDamageSource()!=null && target.getLastDamageSource().getEntity()==actor,key+" attribution");
            target.clearFire();
        }
        hp=target.getHealth();
        if(++index<action.beats().size()) choosePosition();
    }

    protected Vec3 feet() { return actor.position(); }

    private void choosePosition() {
        var beat=action.beats().get(index);
        var centerOfField=switch(beat.anchor()) {
            case START -> origin;
            case MARK -> mark;
            case ARENA -> origin;
            case FOOT -> feet();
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
            if(candidate.distanceToSqr(origin)>15*15 || candidate.distanceToSqr(actor.position())<2.36*2.36) continue;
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
