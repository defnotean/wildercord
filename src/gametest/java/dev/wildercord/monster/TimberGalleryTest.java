package dev.wildercord.monster;

import dev.wildercord.gametest.TimedGallery;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.monster.TimbermaulRules.*;

/** Hit, evade and punish each commitment in a real survival arena. */
public final class TimberGalleryTest extends TimedGallery {
    private boolean angry, wall;
    private int across;

    @Override protected void record() {
        for(int phase=0;phase<2;phase++){
            angry=phase>0;
            for(int id:PICKS){
                var plan=Windthrow.of(id,angry);
                if(plan!=null)runAction(id,plan);
            }
        }
        angry=false;
        tryMove(RAKE,"claws",RAKE_TELL,RAKE_TELL,25);
        tryMove(RAKE,"trail",RAKE_TELL,RAKE_TELL,25);
        tryMove(SNAP,"snap",SNAP_TELL,SNAP_TELL,23);
        tryMove(CRUSH,"crush",CRUSH_TELL,CRUSH_TELL,27);
        tryMove(CRUSH,"topple",CRUSH_TELL,CRUSH_TELL,27);
        tryMove(POUNCE,"jump",POUNCE_TELL,POUNCE_TELL+POUNCE_FLIGHT-1,37);
        tryMove(POUNCE,"pine",POUNCE_TELL,POUNCE_TELL+POUNCE_FLIGHT-1,37);
        tryMove(CHARGE,"blitz",CHARGE_TELL,CHARGE_TELL,45);
        tryMove(CHARGE,"wall",CHARGE_TELL,CHARGE_TELL,45);
        tryMove(LOG,"log",LOG_TELL,LOG_TELL+9,63);
        tryMove(LOG,"stump",LOG_TELL,LOG_TELL+9,63);
        tryMove(DIG,"dig",DIG_TELL,DIG_TELL,26);
        angry=true;
        tryMove(HUG,"hold",HUG_TELL,HUG_TELL+HUG_FALL-1,23);
        tryMove(RAKE,"backhand",ROUSED_RAKE_TELL,ROUSED_RAKE_TELL+RAKE_SWEEP+2+RAKE_BACK_TELL,43);
        tryMove(SNAP,"again",ROUSED_SNAP_TELL,ROUSED_SNAP_TELL+SNAP_LUNGE+2+SNAP_AGAIN_TELL,38);
        total(40);
    }

    @Override protected void enter() {
        double range=switch(slot){
            case HUG -> HUG_AHEAD;
            case CRUSH,SNAP,RAKE -> 2.58;
            case LOG,POUNCE,CHARGE -> 7.62;
            case DIG -> -4;
            default -> 5.7;
        };
        challenger(origin.add(0,0,range));
        var bear=MonsterContent.TIMBERMAUL_BEAR.create(level,EntitySpawnReason.COMMAND);
        actor=bear;
        actor.snapTo(origin.x,origin.y,origin.z,0,0);
        actor.setYHeadRot(0);actor.setYBodyRot(0);actor.setOnGround(true);
        level.addFreshEntity(actor);
        actor.setTarget(target);
        bear.mood(angry);
        check(bear.begin(level,target,slot),"Could not start "+slot);
        if(slot==RAKE)camera(-5.7,4.3,7.24,0,1.58,1.23);
        else if(slot==DIG)camera(7.6,4.81,-10.14,0,1.02,-2.26);
        else if(slot==CHARGE || slot==POUNCE)camera(-9,3.9,12.72,0,1.9,4.2);
        else if(slot==HUG || slot==CRUSH)camera(-8.3,3.4,7.78,0,2.31,1.23);
        else camera(-7.4,4.4,13,0,1.6,2.5);
    }

    @Override protected boolean eyeLevel(){return angry || action==null;}
    @Override protected int move(){return ((TimbermaulBear)actor).move();}
    private void pine(int x,boolean place){
        across=x;wall=place;
        for(int y=0;y<7;y++)level.setBlockAndUpdate(center.offset(x,y,4),
            (place?Blocks.SPRUCE_LOG:Blocks.AIR).defaultBlockState());
    }
    @Override protected void step(int t){
        switch(event){
            case "claws","snap","crush","jump","blitz","dig","hold" -> {
                if(!damage && t==warning-5)moveTarget(origin.add(8,0,2));
            }
            case "trail" -> {
                if(!damage && t==10)moveTarget(origin.add(0,0,-5));
                if(!damage && t==RAKE_TELL+2){
                    int s=((TimbermaulBear)actor).side();
                    var tip=TimberRake.tip(origin,new Vec3(0,0,1),s,.5);
                    moveTarget(new Vec3(tip.x,origin.y,tip.z));
                }
            }
            case "topple" -> {
                if(!damage && t==10)
                    check(actor.hurtServer(level,level.damageSources().playerAttack(target),12),"Failed to interrupt crush");
            }
            case "pine" -> {if(!damage && t==POUNCE_TELL+1)pine(0,true);}
            case "wall" -> {if(!damage && t==4)pine(0,true);}
            case "log" -> {if(!damage && t==LOG_TELL+9)moveTarget(origin.add(0,1.24,7.62));}
            case "stump" -> {if(!damage && t==4)pine(2,true);}
            case "backhand" -> {
                if(t==8)moveTarget(origin.add(0,0,-4.5));
                if(t==ROUSED_RAKE_TELL+RAKE_SWEEP+2)moveTarget(origin.add(0,0,2.57));
                if(t==ROUSED_RAKE_TELL+RAKE_SWEEP+8 && !damage)moveTarget(origin.add(0,0,-5));
            }
            case "again" -> {
                if(t==9)moveTarget(origin.add(6,0,2));
                if(t==ROUSED_SNAP_TELL+SNAP_LUNGE+2)moveTarget(actor.position().add(0,0,2.28));
                if(t==ROUSED_SNAP_TELL+SNAP_LUNGE+7 && !damage)moveTarget(origin.add(-7,0,3));
            }
            default -> throw new AssertionError(event);
        }
    }

    @Override protected void leave() {
        if(wall){
            if(slot==POUNCE || slot==CHARGE){
                check(!actor.noPhysics && move()==DAZED,"Bear never dazed "+event);
                check(actor.getBoundingBox().maxZ<=origin.z+3.501,"Crossed trunk "+event);
            }
            pine(across,false);
        }
        if(!damage && "topple".equals(event))check(move()==TOPPLED,"Missing interrupt");
        if(!damage && ("jump".equals(event) || slot==HUG))check(move()==SPRAWLED,"Missing sprawl");
        if(damage && slot==HUG)check(move()==PINNED,"Missing maul");
        super.leave();
    }
}
