package dev.wildercord.aura.world;

import dev.wildercord.gametest.TimedGallery;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import java.util.List;
import net.minecraft.world.level.block.Blocks;
import static dev.wildercord.aura.world.LanternBearerRules.*;

public final class BarrowGalleryTest extends TimedGallery {
    private boolean roused;
    @Override protected void record() {
        world.getServer().runCommand("time set midnight");
        client.waitTicks(8);
        for(int phase=0;phase<2;phase++){
            roused=phase!=0;
            for(int i=0;i<=RITE;i++) {
                var song=Barrow.of(i,roused);
                if(song!=null)runAction(i,song);
            }
        }
        roused=false;
        tryMove(HOOK,"crook",14,14,17);
        tryMove(WISPS,"wisps",28,24,52);
        tryMove(GRAVES,"hands",38,38,41);
        tryMove(SHOVEL,"mounds",28,28,30);
        tryMove(RITE,"rite",40,40,59);
        tryMove(RITE,"fire",46,45,59);
        roused=true;
        tryMove(HOOK,"return",24,24,27);
        tryMove(LIGHTS_OUT,"first",52,52,55);
        tryMove(LIGHTS_OUT,"second",94,94,97);
        tryMove(LIGHTS_OUT,"third",136,136,139);
        total(32);
    }

    @Override protected void enter(){
        challenger(origin.add(0,0,slot==WISPS?6:4));
        var keeper=Guardians.LANTERN_BEARER.create(level,EntitySpawnReason.COMMAND);
        actor=keeper;
        var field=BoundingBox.fromCorners(center.offset(-19,-2,-19),center.offset(19,14,19));
        keeper.bind(center,0,field,center.above(7),List.of());
        keeper.setRoused(roused);
        actor.snapTo(origin.x,origin.y,origin.z,0,0);
        actor.setYHeadRot(0);actor.setYBodyRot(0);
        level.addFreshEntity(actor);
        actor.setTarget(target);
        if(slot==WISPS && !damage)wall(true);
        keeper.begin(level,slot,target,false);
        if(slot==BACKSWEEP)camera(8.3,3.6,-12,0,1.8,-1.5);
        else if(slot==LIGHTS_OUT)camera(-8,2.5,-3,0,1.94,4);
        else camera(-7.7,4.1,12,0,1.68,2.38);
    }

    @Override protected boolean eyeLevel(){return roused && slot!=LIGHTS_OUT || slot==GRAVES;}
    @Override protected int move(){return ((LanternBearer)actor).move();}

    @Override protected void step(int t){
        switch(event){
            case "crook" -> {if(!damage && t==4)moveTarget(origin.add(4,0,4));}
            case "return" -> {
                if(t==4)moveTarget(origin.add(5,0,4));
                if(t==17 && !damage)moveTarget(origin.add(-3,0,4));
            }
            case "wisps" -> {}
            case "hands" -> {if(!damage && t==22)moveTarget(origin.add(4,0,4));}
            case "mounds" -> {if(!damage && t==18)moveTarget(origin.add(7,0,4));}
            case "rite","fire" -> {
                if(!damage && t==9)moveTarget(origin.add(-12,0,-13));
                if(damage && t==9 && slot==RITE && event.equals("fire"))moveTarget(origin.add(0,0,8.6));
            }
            case "first","second","third" -> {
                if(t==first-14)camera(-7,2,0,target.getX()-origin.x,1.5,4);
                // Each new apparition must stop tracking. Walk off the first
                // two ambushes to test the third with an undamaged challenger.
                for(int strike=52;strike<first || !damage && strike==first;strike+=42){
                    if(t==strike-10)moveTarget(origin.add(strike==94?-6:6,0,4));
                }
            }
            default -> throw new AssertionError(event);
        }
    }

    private void wall(boolean up){
        for(int x=-5;x<=5;x++)for(int y=0;y<7;y++)
            level.setBlockAndUpdate(center.offset(x,y,3),(up?Blocks.DEEPSLATE_BRICKS:Blocks.AIR).defaultBlockState());
    }

    @Override protected void leave(){
        if(slot==WISPS && !damage)wall(false);
        if(slot==HOOK && !damage)check(move()==SNAGGED,"A missed crook must snag");
        super.leave();
    }
}
