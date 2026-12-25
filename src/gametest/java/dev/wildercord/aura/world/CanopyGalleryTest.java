package dev.wildercord.aura.world;

import dev.wildercord.gametest.TimedGallery;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.aura.world.SerpentRules.*;

/** The dry and wet dances, the three openings, the closing loop,
 * and a dive into real water followed by a committed burst. */
public final class CanopyGalleryTest extends TimedGallery {
    private boolean wet;
    private int boiled;
    private Vec3 surfacing;
    private boolean landing;

    @Override protected void record() {
        for(int phase=0;phase<2;phase++){
            wet=phase!=0;
            for(int id:PICKS){
                var plan=Canopy.of(id,wet);
                if(plan!=null)runAction(id,plan);
            }
        }
        wet=false;
        tryMove(STRIKE,"snake",STRIKE_TELL,STRIKE_TELL,STRIKE_TELL+2);
        tryMove(CONSTRICT,"coil",CONSTRICT_TELL,CONSTRICT_TELL+SQUEEZE_EVERY,29);
        tryMove(LUNGE,"rush",LUNGE_TELL,LUNGE_TELL,26);
        tryMove(TAIL_SLAM,"hammer",TAIL_TELL,TAIL_TELL,47);
        tryMove(TAIL_SWEEP,"fern",SWEEP_TELL,SWEEP_TELL,29);
        tryMove(ROOT_LINE,"sapling",ROOT_TELL,ROOT_TELL+1,33);
        tryMove(ROOT_LINE,"distant",ROOT_TELL,ROOT_TELL+10,33);
        tryMove(HOOD_SPRAY,"pollen",SPRAY_TELL,SPRAY_TELL,36);
        tryMove(RING_COIL,"lace",RING_SET+RING_LAP,RING_SET+RING_LAP+1,55);
        wet=true;
        tryMove(ROOT_LINE,"grove",ROOT_TELL,ROOT_TELL+1,33);
        tryMove(HOOD_SPRAY,"honey",SPRAY_TELL,SPRAY_TELL,36);
        wet=false;
        tryMove(DIVE,"tremor",ROUSE_TELL,ROUSE_TELL+1,44);
        server(this::flood);
        client.waitTicks(20);
        tryMove(DIVE,"boil",80,81,112);
        total(38);
    }

    private void flood() {
        for(int x=-17;x<=17;x++)for(int z=-17;z<=17;z++) {
            double r=Math.hypot(x,z);
            if(r<7 || r>17)continue;
            for(int y=-6;y<=-1;y++){
                var block=r<8 || r>=16 || y==-6?Blocks.DEEPSLATE_TILES:y==-1?Blocks.AIR:Blocks.WATER;
                level.setBlock(center.offset(x,y,z),block.defaultBlockState(),2);
            }
        }
    }

    @Override protected void enter() {
        boiled=0;surfacing=null;landing=false;
        boolean swim="boil".equals(event);
        double range=switch(slot){
            case STRIKE,CONSTRICT,TAIL_SLAM -> 3.2;
            case LUNGE -> 7.5;
            case TAIL_SWEEP -> 5;
            case ROOT_LINE -> event.equals("distant")?14.45:8;
            case DIVE -> swim?0:6.5;
            default -> 5.5;
        };
        challenger(origin.add(0,0,range));
        var guardian=Guardians.SERPENT.create(level,EntitySpawnReason.COMMAND);
        actor=guardian;
        guardian.bind(swim?center:center.offset(0,0,-4),0);
        actor.snapTo(origin.x,origin.y,origin.z+(swim?3.8:0),0,0);
        actor.setYHeadRot(0);actor.setYBodyRot(0);
        level.addFreshEntity(actor);
        actor.setTarget(target);
        guardian.emerged(wet);
        if(slot==DIVE)guardian.diveIn(level,!swim);
        else guardian.begin(level,slot,target,false);
        if(slot==DIVE)camera(-12.9,9.3,13,0,1.35,.15);
        else if(slot==TAIL_SLAM)camera(-11,4.9,13,0,3.8,.57);
        else if(slot==TAIL_SWEEP || slot==RING_COIL)camera(-8,11,14.9,.25,1.2,2.32);
        else if(slot==ROOT_LINE)camera(-8.9,4.25,18.4,0,1.82,4.19);
        else camera(-9.3,4.66,14.4,0,2.15,2.12);
    }

    @Override protected boolean eyeLevel(){return wet || action==null;}
    @Override protected int move(){return ((RootcoilSerpent)actor).move();}

    @Override protected void photograph(){
        if(!event.equals("boil")){super.photograph();return;}
        until(()->boiled>=5,132);
        shot("surface_boils");
        until(()->move()==BURST,41);
        shot("flood_burst");
    }

    @Override protected void step(int t) {
        switch(event) {
            case "snake","coil","hammer","rush","sapling","distant","pollen","honey" -> {
                if(!damage && t==10)moveTarget(origin.add(-8.5,0,1));
            }
            case "grove" -> {
                if(t==10) {
                    double a=Math.toRadians(ROOT_FAN);
                    moveTarget(damage?origin.add(8*Math.sin(a),0,8*Math.cos(a)):origin.add(8,0,-3));
                }
            }
            case "fern" -> {
                if(!damage && t==SWEEP_TELL)moveTarget(origin.add(0,1.22,5));
            }
            case "lace" -> {
                if(!damage && t==18)moveTarget(origin.add(9,0,7));
            }
            case "tremor" -> {
                if(!damage && t==ROUSE_TELL)moveTarget(origin.add(0,0,13.4));
            }
            case "boil" -> {
                if(move()==SUBMERGED){
                    if(surfacing!=null && actor.position().distanceToSqr(surfacing)<.0001)boiled++;
                    surfacing=actor.position();
                    if(boiled==4 && !damage) {
                        var dir=actor.position().subtract(origin).multiply(1,0,1).normalize();
                        moveTarget(origin.add(dir.z*6,0,-dir.x*6));
                    }
                }
                if(move()==BURST)landing=true;
            }
            default -> throw new AssertionError(event);
        }
    }

    @Override protected void leave(){
        if(slot==LUNGE && !damage)check(move()==SPRAWLED,"No opening after the missed rush");
        if(slot==ROOT_LINE && !damage)check(move()==BURIED,"No opening after the roots");
        if(slot==CONSTRICT && damage)check(move()==SQUEEZE,"Missing hold");
        if("boil".equals(event))check(boiled>=14 && landing,"Water wake lost");
        super.leave();
    }
}
