package dev.wildercord.monster;

import dev.wildercord.gametest.TimedGallery;
import dev.wildercord.monster.GiantRules.Kind;
import net.minecraft.world.level.block.Blocks;
import static dev.wildercord.monster.GiantRules.Bramble.*;

/** Drives the registered AI and the same commits it uses in a survival fight.
 * Each giant has a fresh world and its own native receipt. */
abstract class GiantGallery extends TimedGallery {
    protected final Kind kind;
    private boolean angry, wall;
    protected GiantGallery(Kind kind) { this.kind=kind; }

    @Override protected final void record() {
        int[] picks=kind==Kind.MATRIARCH?GiantRules.Matriarch.PICKS:PICKS;
        for(int phase=0;phase<2;phase++) {
            angry=phase==1;
            for(int i : picks) {
                var move=GiantArts.of(kind,i,angry);
                if(move!=null)runAction(i,move);
            }
        }
        angry=false;
        reactions();
    }

    protected void reactions() {
        tryMove(STOMP,"stamp",STOMP_TELL,STOMP_TELL,36);
        tryMove(STOMP,"quake",STOMP_TELL,STOMP_TELL+2,36);
        tryMove(SWEEP,"sweep",SWEEP_TELL,SWEEP_TELL,31);
        tryMove(SWEEP,"wall",SWEEP_TELL,SWEEP_TELL,30);
        tryMove(HURL,"hurl",HURL_TELL,HURL_TELL+HURL_FLIGHT,46);
        tryMove(ROOTS,"roots",ROOTS_TELL,ROOTS_TELL,63);
        tryMove(ROOTS,"sidestep",ROOTS_TELL,ROOTS_TELL,63);
        tryMove(GRAB,"catch",GRAB_TELL,GRAB_TELL+10,43);
        tryMove(GRAB,"release",GRAB_TELL,GRAB_TELL+10,40);
        tryMove(HAMMER,"hammer",HAMMER_TELL,HAMMER_TELL,34);
        tryMove(HAMMER,"blocked",HAMMER_TELL,HAMMER_TELL,34);
        if(kind==Kind.COLOSSUS)tryMove(KINDLE,"kindle",KINDLE_TELL,KINDLE_TELL,36);
        else tryMove(BRAMBLES,"garden",BRAMBLES_TELL,BRAMBLES_TELL+BRAMBLE_FUSE,45);
        total(37);
    }

    protected double range(){
        return switch(event) {
            case "stamp","catch","release" -> 4.16;
            case "quake","roots","sidestep" -> 10.44;
            case "hurl","garden" -> 11.3;
            case "hammer","blocked","wall" -> 8.36;
            default -> 5.94;
        };
    }

    @Override protected void enter() {
        double d=action==null?range():6.08;
        challenger(origin.add(0,0,d));
        target.setOnGround(true);
        var giant=(WildMonster)Giants.make(level,kind,origin,1,true);
        check(giant!=null && giant.giantFight()!=null,"Unregistered giant "+kind);
        actor=giant;
        actor.setYRot(0);actor.setYHeadRot(0);actor.setYBodyRot(0);actor.setOnGround(true);
        actor.setTarget(target);
        var fight=giant.giantFight();
        if(angry){giant.giantRouse();fight.roused=true;}
        fight.commit(level,slot,target);
        if(kind==Kind.MATRIARCH)camera(-8.8,3.55,12.78,0,1.23,2.84);
        else camera(-10,5.4,15.76,0,2.71,3.1);
        if(action==null && d>10)camera(-14,5.61,15.24,0,2.47,6);
    }

    protected final void wall(boolean place) {
        wall=place;
        for(int x=-2;x<=2;x++)for(int y=0;y<9;y++)
            level.setBlockAndUpdate(center.offset(x,y,4),(place?Blocks.STONE:Blocks.AIR).defaultBlockState());
    }

    @Override protected boolean eyeLevel(){return angry || action==null;}
    @Override protected int move(){return ((WildMonster)actor).giantMove();}
    @Override protected void step(int t) {
        if(damage)return;
        switch(event) {
            case "wall","blocked" -> {if(t==warning-3)wall(true);}
            case "release" -> {
                if(t==GRAB_TELL+6) {
                    check(move()==CLUTCH,"Expected an active grab");
                    check(actor.hurtServer(level,level.damageSources().playerAttack(target),
                        actor.getMaxHealth()*.14F),"Could not strike the clutching hand");
                    check(move()==STUMBLE,"Grip never broke");
                }
            }
            case "quake" -> {
                if(t==warning+1){moveTarget(origin.add(0,1.2,10.44));target.setOnGround(false);}
            }
            case "garden" -> {if(t==warning+7)moveTarget(origin.add(6,0,10));}
            case "roots","sidestep" -> {
                int since=t-warning+(event.equals("roots")?2:-1);
                if(since>0 && since<=18)moveTarget(origin.add(-since*.27,0,10.44));
            }
            case "stamp" -> {if(t==warning-4)moveTarget(origin.add(12,0,11));}
            case "sweep" -> {if(t==warning-5)moveTarget(origin.add(0,0,-5));}
            case "catch" -> {if(t==warning-3)moveTarget(origin.add(-8,0,1));}
            case "hammer","hurl" -> {if(t==warning-5)moveTarget(origin.add(6,0,10));}
            case "kindle" -> {if(t==warning-4)moveTarget(origin.add(11,0,10));}
        }
    }

    @Override protected void leave() {
        if(wall)wall(false);
        super.leave();
    }
}
