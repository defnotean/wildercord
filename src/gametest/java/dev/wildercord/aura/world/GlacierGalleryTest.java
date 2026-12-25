package dev.wildercord.aura.world;

import dev.wildercord.gametest.TimedGallery;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import static dev.wildercord.aura.world.FrostWyrmlingRules.*;

public final class GlacierGalleryTest extends TimedGallery {
    private boolean furious;
    @Override protected void record() {
        for(int phase=0;phase<2;phase++) {
            furious=phase!=0;
            for(int j=0;j<=SHELL;j++) {
                var plan=Glacier.of(j,furious);
                if(plan!=null) runAction(j,plan);
            }
        }
        furious=false;
        tryMove(BREATH,"pillars",16,24,40);
        tryMove(POUNCE,"spring",25,25,53);
        client.waitTicks(29);
        tryMove(DIVE,"dive",25,28,41);
        tryMove(SLIDE,"skid",16,18,29);
        client.waitTicks(40);
        tryMove(ICEFALL,"fall",24,26,35);
        client.waitTicks(34);
        tryMove(SHELL,"shell",40,40,59);
        client.waitTicks(24);
        tryMove(SHELL,"shards",45,45,59);
        total(27);
    }

    @Override protected void enter() {
        challenger(origin.add(0,0,4));
        var drake=Guardians.FROST_WYRMLING.create(level,EntitySpawnReason.COMMAND);
        actor=drake;
        drake.bind(center,0,BoundingBox.fromCorners(center.offset(-19,-2,-19),center.offset(19,14,19)));
        drake.setFierce(furious);
        actor.snapTo(origin.x,origin.y,origin.z,0,0);
        actor.setYHeadRot(0);actor.setYBodyRot(0);
        level.addFreshEntity(actor);
        actor.setTarget(target);
        drake.begin(level,slot,target,false);
        if(slot==DIVE)camera(-11,4,10,0,4,3);
        else if(slot==LANCES)camera(-3,11.2,16.7,0,1,.4);
        else if(slot==TAIL)camera(6,4,-13.8,0,1.8,-1.6);
        else camera(-9.5,4.8,13.4,0,1.97,2.45);
    }

    @Override protected boolean eyeLevel(){return furious || action==null;}
    @Override protected int move(){return ((FrostWyrmling)actor).move();}

    @Override protected void step(int t){
        if(!damage && event.equals("pillars") && t==5) {
            // Put the first pillar exactly between the jaws and the target.
            moveTarget(origin.add(-5,0,5.4));
        }
        if(slot==SHELL && t==11 && damage) {
            // At least four complete crystals (shaft and tip). Both
            // halves sample light above the floor, even as they lean.
            var crystals=level.getEntitiesOfClass(Display.BlockDisplay.class,actor.getBoundingBox().inflate(5),
                d->d.entityTags().contains("wildercord.fx") && d.tickCount<=11);
            check(crystals.size()>=8,"Incomplete ice shell at "+t);
            for(var d:crystals) {
                var anchor=d.blockPosition();
                check(anchor.getY()>=center.getY() && level.getMaxLocalRawBrightness(anchor)>9,
                    "Dark ice display at "+anchor);
            }
        }
        switch(event){
            case "spring" -> {
                if(!damage && (t==14 || t==42))moveTarget(origin.add(7,0,4));
                if(!damage && t==28)moveTarget(origin.add(-7,0,4));
            }
            case "dive" -> {if(!damage && t==20)moveTarget(origin.add(-6,0,4));}
            case "fall" -> {if(!damage && t==13)moveTarget(origin.add(-8,0,4));}
            case "skid" -> {if(!damage && t==4)moveTarget(origin.add(6,0,4));}
            case "shell","shards" -> {
                if(t==6)moveTarget(damage?origin.add(0,0,event.equals("shell")?2.91:6.12):origin.add(-12,0,-11));
            }
            case "pillars" -> {}
            default -> throw new AssertionError(event);
        }
    }
    @Override protected void leave(){
        if(slot==DIVE || slot==SLIDE){
            if(!damage)check(move()==SPRAWL,"Miss did not expose the belly");
        }
        super.leave();
    }
}
