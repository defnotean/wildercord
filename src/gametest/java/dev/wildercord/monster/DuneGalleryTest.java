package dev.wildercord.monster;

import dev.wildercord.gametest.TimedGallery;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.Blocks;

import static dev.wildercord.monster.SandmawRules.*;

/** Exercise both carapaces, then the burrow, mouth and ballistic attacks.
 * A contact must come from the real attacking entity. */
public final class DuneGalleryTest extends TimedGallery {
    private boolean hot, barrier;

    @Override protected void record() {
        for(int phase=0;phase<2;phase++) {
            hot=phase>0;
            for(int id:PICKS) {
                var plan=FaultSands.of(id,hot);
                if(plan!=null)runAction(id,plan);
            }
        }
        hot=false;
        tryMove(RUMBLE,"rise",20,20,21);
        tryMove(SPIT,"jet",19,19,36);
        tryMove(SPIT,"cover",19,19,36);
        tryMove(GULP,"gulp",24,32,34);
        tryMove(GULP,"splash",24,32,34);
        tryMove(GULP,"pillar",24,32,34);
        tryMove(GULP,"door",24,32,34);
        tryMove(GULP,"intercept",24,32,34);
        tryMove(BREACH,"vault",28,28,45);
        tryMove(BREACH,"blocked",28,28,45);
        tryMove(SINKHOLE,"sink",60,70,74);
        tryMove(GEYSER,"vent",26,26,60);
        client.waitTicks(17);
        tryMove(THRASH,"shake",18,18,35);
        tryMove(THRASH,"rim",32,32,35);
        hot=true;
        tryMove(SPIT,"torrent",19,19,68);
        total(40);
    }

    @Override protected void enter() {
        double range=switch(slot){
            case RUMBLE -> 2.65;
            case SPIT -> 8;
            case GULP -> 6.5;
            case BREACH, GEYSER -> 6;
            case SINKHOLE -> 1.95;
            case THRASH -> event.equals("shake")?2.5:5;
            default -> 5.5;
        };
        challenger(origin.add(0,0,range));
        var wyrm=MonsterContent.SANDMAW_WYRM.create(level,EntitySpawnReason.COMMAND);
        actor=wyrm;
        actor.snapTo(origin.x,origin.y,origin.z,0,0);
        actor.setYHeadRot(0);actor.setYBodyRot(0);
        level.addFreshEntity(actor);
        actor.setTarget(target);
        if(!damage && ("pillar".equals(event) || "cover".equals(event)))wall(true);
        wyrm.posture(hot);
        wyrm.begin(level,slot,target);
        if(slot==BREACH)camera(-14,6,7.9,0,2.8,5);
        else if(slot==GULP)camera(9.7,5.4,10,0,1.4,4.25);
        else if(slot==SINKHOLE || slot==THRASH)camera(-5.7,9.8,12.4,0,.6,.8);
        else camera(-8.4,4.8,12.6,0,1.8,2.65);
    }

    @Override protected boolean eyeLevel(){return hot || action==null;}
    @Override protected int move(){return ((SandmawWyrm)actor).move();}

    private void wall(boolean up){
        barrier=up;
        for(int x=-4;x<=4;x++)for(int y=0;y<7;y++)
            level.setBlockAndUpdate(center.offset(x,y,4),(up?Blocks.DEEPSLATE_BRICKS:Blocks.AIR).defaultBlockState());
    }

    @Override protected void step(int t) {
        switch(event) {
            case "rise","shake","rim" -> {if(!damage && t==5)moveTarget(origin.add(0,0,9));}
            case "jet","torrent" -> {if(!damage && t==5)moveTarget(origin.add(0,0,-8));}
            case "cover","pillar" -> {}
            case "door" -> {if(!damage && t==25)wall(true);}
            case "intercept" -> {if(!damage && t==26)wall(true);}
            case "gulp","splash" -> {
                if(!damage && t==6)moveTarget(origin.add(6,0,5));
                if(damage && event.equals("splash") && t==6)moveTarget(origin.add(0,0,8.66));
            }
            case "vault","blocked" -> {
                // Holding still clears the underside of its vault. Test the
                // landing instead by running to the far print during the tell.
                if(damage && t==3)moveTarget(origin.add(0,0,10));
                if(!damage && t==8 && event.equals("blocked"))wall(true);
            }
            case "sink" -> {if(!damage && t==61)moveTarget(origin.add(0,0,11));}
            case "vent" -> {
                if(!damage && t>=18 && t<=50 && (t-18)%8==0)
                    moveTarget(origin.add((t-18)%16==0?7:-7,0,6));
            }
            default -> throw new AssertionError(event);
        }
    }

    @Override protected void leave() {
        if(slot==GULP){
            boolean catchExpected=damage && !event.equals("splash");
            check(move()==(catchExpected?GULPED:CHOKING),"Bite result "+event+" "+move());
        }
        if(slot==BREACH && !damage)check(move()==BEACHED,"Breach failed to recover");
        if(barrier) {
            check(!actor.noPhysics && actor.getBoundingBox().maxZ<origin.z+3.501,"Crossed cover "+event+" "+actor.getBoundingBox()+" origin="+origin+" ghost="+actor.noPhysics);
            wall(false);
        }
        super.leave();
    }
}
