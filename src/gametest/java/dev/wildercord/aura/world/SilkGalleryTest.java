package dev.wildercord.aura.world;

import dev.wildercord.gametest.TimedGallery;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import java.util.List;
import net.minecraft.world.level.block.Blocks;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.DyeColor;
import net.minecraft.core.Direction;
import static dev.wildercord.aura.world.HollowMatronRules.*;

public final class SilkGalleryTest extends TimedGallery {
    private boolean roused;
    private boolean caught,fallen;

    @Override protected void record() {
        for(int phase=0;phase<2;phase++){
            roused=phase!=0;
            for(int i=0;i<=ROUSE;i++) {
                var dance=WebDance.of(i,roused);
                if(dance!=null)runAction(i,dance);
            }
        }
        tryMove(SPIT,"fan",12,12,32);
        roused=false;
        tryMove(SPIT,"aim",12,12,31);
        tryMove(SPIT,"cover",12,12,31);
        tryMove(POUNCE,"pounce",24,24,26);
        tryMove(DRUM,"drum",19,20,37);
        tryMove(REEL,"reel",15,47,54);
        tryMove(REEL,"stone",15,47,54);
        tryMove(REEL,"screen",47,47,54);
        tryMove(REEL,"snap",47,47,54);
        tryMove(SNARE,"snare",40,40,41);
        tryMove(ROUSE,"moult",30,30,34);
        tryMove(HASTE,"plunge",86,97,101);
        tryMove(HASTE,"pillar",59,97,101);
        total(28);
    }
    @Override protected void enter() {
        caught=false;fallen=false;
        challenger(origin.add(0,0,slot==REEL || slot==SPIT || slot==POUNCE?8:4));
        var spider=Guardians.HOLLOW_MATRON.create(level,EntitySpawnReason.COMMAND);
        actor=spider;
        var field=BoundingBox.fromCorners(center.offset(-19,-2,-19),center.offset(19,17,19));
        spider.bind(center.above(10),center.getY(),center.getY()+15,0,field);
        spider.setRoused(roused);
        spider.setNoGravity(false);
        actor.snapTo(origin.x,origin.y,origin.z,0,0);
        actor.setYHeadRot(0);actor.setYBodyRot(0);
        level.addFreshEntity(actor);
        actor.setTarget(target);
        if(slot==HASTE){
            pillar(true);
            spider.nestle(List.of(center.offset(4,0,0)),List.of());
            check(spider.haste(level),"Could not mount silk");
            camera(-13,5.1,10,0,3.7,2);
        }else{
            if(!damage && action==null && (event.equals("cover") || event.equals("stone")))wall(true);
            spider.begin(level,slot,target,false);
            camera(-8.4,3.6,13,0,1.64,slot==POUNCE?5:2.9);
        }
    }
    @Override protected boolean eyeLevel(){return action!=null && roused || slot==REEL && event.equals("reel");}
    @Override protected int move(){return ((HollowMatron)actor).move();}

    @Override protected void step(int t) {
        if(move()==HAUL)caught=true;
        if(move()==TUMBLE)fallen=true;
        if(damage)return;
        switch(event) {
            case "aim","fan" -> {if(t==5)moveTarget(origin.add(7,0,8));}
            case "cover","stone" -> {}
            case "reel" -> {if(t==6)moveTarget(origin.add(7,0,8));}
            case "pounce" -> {if(t==6)moveTarget(origin.add(5,0,8));}
            case "drum" -> {if(t==10)moveTarget(origin.add(11,0,10));}
            case "screen" -> {if(t==21)wall(true);}
            case "snap" -> {
                if(t==21 || t==34){
                    check(move()==HAUL,"Thread missed before the cut");
                    actor.hurtServer(level,level.damageSources().playerAttack(target),3);
                }
            }
            case "snare" -> {if(t==24)moveTarget(origin.add(0,0,14));}
            case "moult" -> {if(t==14)moveTarget(origin.add(0,0,9));}
            case "plunge" -> {if(t==69)moveTarget(origin.add(0,0,10));}
            case "pillar" -> {
                if(t==34 || t==39 || t==44) {
                    var pos=center.offset(4,1,0);
                    check(move()==LURK,"Did not reach the rafters");
                    moveTarget(origin.add(2,0,1));
                    AttackBlockCallback.EVENT.invoker().interact(target,level,InteractionHand.MAIN_HAND,pos,Direction.WEST);
                }
            }
            default -> throw new AssertionError(event);
        }
    }
    private void wall(boolean up) {
        for(int x=-3;x<=3;x++)for(int y=0;y<5;y++)
            level.setBlockAndUpdate(center.offset(x,y,4),(up?Blocks.DEEPSLATE_BRICKS:Blocks.AIR).defaultBlockState());
    }
    private void pillar(boolean up) {
        for(int y=0;y<12;y++)level.setBlockAndUpdate(center.offset(4,y,0),
            (up?Blocks.WOOL.pick(DyeColor.WHITE):Blocks.AIR).defaultBlockState());
    }

    @Override protected void leave() {
        if(action!=null && slot==BITE && !damage)check(move()==STUCK,"Fangs should stick on a miss");
        if(slot==REEL) {
            boolean breakFree=event.equals("snap") || event.equals("screen");
            check(caught==(damage || breakFree),"Thread state "+event);
        }
        if(!damage && action==null && List.of("cover","stone","screen").contains(event))wall(false);
        if(slot==HASTE) {
            if(!damage && event.equals("pillar"))check(fallen && move()==RECOVER && actor.getHealth()<actor.getMaxHealth(),
                "Three blows must drop and stun her");
            pillar(false);
        }
        super.leave();
    }
}
