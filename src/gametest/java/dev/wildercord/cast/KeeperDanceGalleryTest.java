package dev.wildercord.cast;

import dev.wildercord.gametest.ScoreGallery;
import net.minecraft.world.entity.EntitySpawnReason;
import java.util.List;

/** Server contact against a challenger who steps inside every warning, then one
 * who clears it. Keep hovering bodies above the actual floor on purpose. */
public final class KeeperDanceGalleryTest extends ScoreGallery {
    private String keeper;

    @Override protected void record() {
        for(String s:List.of("tide_scribe","star_eater","storm_conductor","root_guardian")) {
            keeper=s;
            for(int id=1;id<=10;id++) {
                var form=KeeperDance.of(s,id);
                if(form!=null) runAction(id,form);
            }
        }
        check(expected==36 && hits==expected && dodges==expected,"Keeper coverage "+hits+"/"+dodges+" expected "+expected);
        System.out.println("Keeper confirmed "+hits+" contacts and "+dodges+" escapes");
    }

    @Override protected void enter() {
        challenger(origin.add(0,0,4.5));
        DungeonBoss boss=switch(keeper) {
            case "tide_scribe" -> DungeonEntities.TIDE_SCRIBE.create(level,EntitySpawnReason.COMMAND);
            case "star_eater" -> DungeonEntities.STAR_EATER.create(level,EntitySpawnReason.COMMAND);
            case "storm_conductor" -> DungeonEntities.STORM_CONDUCTOR.create(level,EntitySpawnReason.COMMAND);
            default -> DungeonEntities.ROOT_GUARDIAN.create(level,EntitySpawnReason.COMMAND);
        };
        actor=boss;
        double lift=boss instanceof TideScribe?1.83:boss instanceof StarEater?2.86:0;
        boss.snapTo(origin.x,origin.y+lift,origin.z,0,0);
        boss.setYHeadRot(0);
        boss.setYBodyRot(0);
        boss.setPersistenceRequired();
        level.addFreshEntity(boss);
        boss.setTarget(target);
        boss.home=center;
        boss.moveTarget=target;
        boss.beginMove(level,slot,target);
        double distance=keeper.equals("storm_conductor")?16.8:13.2;
        camera(-6.8,distance*.42,distance,0,1.44,2.44);
    }

    @Override protected net.minecraft.world.phys.Vec3 feet() {
        return new net.minecraft.world.phys.Vec3(actor.getX(), origin.y, actor.getZ());
    }

    @Override protected int move() { return ((DungeonBoss)actor).currentMove(); }

    @Override protected void leave() {
        check(((DungeonBoss)actor).dance==null,"Stale contact "+action.clip());
        if(keeper.equals("root_guardian") && slot==RootGuardianRules.LASH && !damage)
            check(move()==RootGuardianRules.SNAGGED,"Missed lash must snag");
        if(keeper.equals("storm_conductor") && slot==StormConductorRules.DISCHARGE)
            check(move()==StormConductorRules.SPENT,"Discharge opening");
        System.out.println("KEEPER "+action.clip()+" hit="+damage+" hp="+target.getHealth()+" age="+age());
    }
}
