package dev.wildercord.cast;

import dev.wildercord.gametest.ScoreGallery;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

/** Both dungeon bosses in the real singleplayer server. Seed the move
 * choice. Let their own AI run the attack, hazards and recovery. */
public final class DungeonDanceGalleryTest extends ScoreGallery {
    private boolean kiln;
    private int tell,contact;
    private String name;

    @Override protected void record() {
        for(boolean first:List.of(true,false)) {
            kiln=first;
            for(int id=1;id<=8;id++) {
                tell=kiln?CinderWardenRules.tell(id,false):ArchivistRules.tell(id,false);
                runAction(id,kiln?DungeonDance.warden(id,tell):DungeonDance.library(id,tell));
            }
        }
        check(hits==expected && dodges==expected,"Dungeon coverage "+hits+"/"+dodges+" expected "+expected);
        System.out.println("Dungeon confirmed "+hits+" contacts and "+dodges+" escapes");
    }

    @Override protected void enter() {
        boolean hook=kiln && slot==CinderWardenRules.HAUL;
        boolean flare=kiln && slot==CinderWardenRules.FLARE;
        challenger(origin.add(0,0,hook?3:flare?7:4.32));
        actor=kiln?DungeonEntities.CINDER_WARDEN.create(level,EntitySpawnReason.COMMAND)
            :WildercordEntities.ARCHIVIST.create(level,EntitySpawnReason.COMMAND);
        actor.snapTo(origin.x,origin.y,origin.z,0,0);
        actor.setYHeadRot(0);
        actor.setYBodyRot(0);
        actor.setPersistenceRequired();
        if(flare && !damage) wall(true);
        level.addFreshEntity(actor);
        actor.setTarget(target);
        if(actor instanceof CinderWarden boss) {
            boss.home=center;
            boss.moveTarget=target;
            boss.beginMove(level,slot,target);
        } else ((Archivist)actor).beginMove(level,slot,target,false,level.getGameTime());
        if(action==null) plan();
        boolean reverse=kiln && slot==CinderWardenRules.VENT;
        camera(-7.4,4.53,reverse?-12.7:12.8,0,1.13,reverse?-2.1:2.39);
    }

    private void wall(boolean place) {
        for(int i=-1;i<=1;i++) for(int y=0;y<=3;y++)
            level.setBlockAndUpdate(center.offset(i,y,4),(place?Blocks.STONE:Blocks.AIR).defaultBlockState());
    }

    @Override protected void leave() {
        System.out.println("ALTAR "+(action==null?name:action.clip())+" hit="+damage+" hp="+target.getHealth()+" age="+age());
        if(kiln && slot==CinderWardenRules.FLARE && !damage) wall(false);
    }

    @Override protected int move() {
        return actor instanceof CinderWarden w?w.currentMove():((Archivist)actor).currentMove();
    }

    private void plan() {
        name=kiln?switch(slot) {
            case CinderWardenRules.HAUL -> "haul";
            case CinderWardenRules.SLAG -> "slag";
            case CinderWardenRules.BELLOWS -> "bellows";
            default -> "flare";
        }:switch(slot) {
            case ArchivistRules.TOMES -> "tomes";
            case ArchivistRules.BIND -> "bind";
            case ArchivistRules.BOOKMARK -> "bookmark";
            default -> "hush";
        };
        contact=tell+1+switch(name) {
            case "haul" -> CinderWardenRules.HAUL_CAST;
            case "slag" -> CinderWardenRules.SLAG_FALL;
            case "flare" -> CinderWardenRules.FLARE_GATHER;
            case "tomes" -> ArchivistRules.TOMES_FALL;
            case "hush" -> 2;
            default -> 0;
        };
    }

    @Override protected void photograph() {
        until(() -> age()>=contact-5,64);
        shot("tell_"+name);
        until(() -> age()>=contact,30);
        shot("hit_"+name);
    }

    @Override protected void reactive() {
        if(age()==2) {
            if(name.equals("bellows")) moveTarget(origin.add(damage?2.26:-5,0,4));
            if(!damage && List.of("haul","bind","bookmark").contains(name)) moveTarget(origin.add(5,0,4));
        }
        if(!damage && age()==tell+3 && List.of("slag","tomes").contains(name))
            moveTarget(origin.add(9,0,9));
        if(damage && name.equals("hush") && age()==tell+2) moveTarget(origin.add(1.22,0,4.32));
        if(age()<contact) {
            check(target.getHealth()==HEALTH,name+" early at "+age());
            return;
        }
        confirmed(target.getHealth()<HEALTH,name+" at "+age());
        done=true;
    }
}
