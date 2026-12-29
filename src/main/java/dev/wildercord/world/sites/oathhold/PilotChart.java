package dev.wildercord.world.sites.oathhold;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import static net.minecraft.world.level.block.Blocks.*;

/** The Admiralty's chart faces east. The old ship blocks and their
 * new felt footprints mark the same berths, scaled into the basin. */
public enum PilotChart {
    CROWN(ShipRegister.SUN_CROWN,-2, 2,RoyalMasonry.BLUE,CARPET.blue()),
    KITE(ShipRegister.SCARLET_KITE,-2,-2,WOOL.red(),CARPET.red()),
    HART(ShipRegister.PEARL_HART,1,-2,RoyalMasonry.WHITE,CARPET.white()),
    BELL(ShipRegister.GREEN_BELL,1, 2,WOOL.green(),CARPET.green()),
    SCHOOL(ShipRegister.TWILIGHT_SCHOOL,3,-3,WOOL.purple(),CARPET.purple()),
    SALT(ShipRegister.FIRE_SALT,3, 3,WOOL.orange(),CARPET.orange());

    public static final List<PilotChart> FLEET=List.of(values());
    final ShipRegister ship;
    public final int east,south;
    public final Block original,felt;

    PilotChart(ShipRegister ship,int east,int south,Block original,Block felt){
        this.ship=ship;
        this.east=east;
        this.south=south;
        this.original=original;
        this.felt=felt;
    }

    public String title(){return ship.name;}
    public int heading(){return ship.turn;}
    public int length(){return ship.length;}
    public int beam(){return ship.beam;}

    /** The middle plank at the outer end of the actual bridge. */
    public BlockPos gangway(BlockPos city){
        return city.offset(ship.x(6),2,ship.z(ship.berth()*ship.bridge()));
    }

    public String direction(BlockPos city){
        var to=gangway(city);
        var pier=!ship.outer()?"Middle pier":ship.z<0?"North shore":"South shore";
        return pier+"   X "+to.getX()+"   Z "+to.getZ();
    }

    /** Eye and unit ray relative to the model plinth. The nearest
     * intersected hull wins even when several lie along one bearing. */
    public static PilotChart sight(Vec3 eye,Vec3 ray){
        double nearest=12;
        PilotChart chosen=null;
        for(var boat:FLEET){
            double dx=boat.east-eye.x,dy=.55-eye.y,dz=boat.south-eye.z;
            double f=ray.x*dx+ray.y*dy+ray.z*dz;
            if(f<.94 || f>=nearest)continue;
            double u=dx-ray.x*f,v=dy-ray.y*f,w=dz-ray.z*f;
            if(u*u+v*v+w*w<.52*.52){
                chosen=boat;
                nearest=f;
            }
        }
        return chosen;
    }
}
