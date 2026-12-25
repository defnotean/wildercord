package dev.wildercord.aura.world;

import dev.wildercord.gametest.TimedGallery;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import static dev.wildercord.aura.world.BellWardenRules.*;

public final class BelfryGalleryTest extends TimedGallery {
    private boolean split;
    @Override protected void record() {
        for(int i=0;i<2;i++){
            split=i!=0;
            for(int j=0;j<=CRACK;j++) {
                var plan=Belfry.of(j,split);
                if(plan!=null) runAction(j,plan);
            }
        }
        split=false;
        tryMove(SLAM,"fists",14,14,16);
        tryMove(SLAM,"spouts",28,28,30);
        tryMove(CHARGE,"charge",16,17,26);
        tryMove(TOLL,"toll",14,20,39);
        tryMove(COVER,"drop",18,18,47);
        tryMove(UNDERTOW,"drag",42,42,44);
        tryMove(CRACK,"split",36,36,59);
        total(29);
    }

    @Override protected void enter() {
        challenger(origin.add(0,0,4));
        var warden=Guardians.BELL_WARDEN.create(level,EntitySpawnReason.COMMAND);
        actor=warden;
        warden.bind(center,0,BoundingBox.fromCorners(center.offset(-19,-2,-19),center.offset(19,14,19)));
        warden.setCracked(split);
        actor.snapTo(origin.x,origin.y,origin.z,0,0);
        actor.setYHeadRot(0);actor.setYBodyRot(0);
        level.addFreshEntity(actor);
        actor.setTarget(target);
        warden.begin(level,slot,target,false);
        camera(-8.3,4.9,14.35,0,2.05,2.6);
    }
    @Override protected boolean eyeLevel(){return split || action==null;}
    @Override protected int move(){return ((DrownedBellWarden)actor).move();}

    @Override protected void step(int t){
        switch(event){
            case "fists","drag" -> { if(t==2)moveTarget(origin.add(0,0,damage?2.77:7)); }
            case "spouts" -> { if(t==19 && !damage)moveTarget(origin.add(0,0,11)); }
            case "charge","drop" -> { if(t==3 && !damage)moveTarget(origin.add(6,0,4)); }
            case "toll","split" -> { if(t==4 && !damage)moveTarget(origin.add(13,0,-12)); }
            default -> throw new AssertionError(event);
        }
    }
    @Override protected void leave(){
        if(slot==HAMMER)check(move()==STUCK,"The clapper did not stick");
        super.leave();
    }
}
