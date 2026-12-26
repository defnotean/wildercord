package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import net.minecraft.world.item.DyeColor;
import static dev.wildercord.world.sites.oathhold.ShipRegister.*;

/** One clipped plan per vessel. Water below a hull, paper and crew
 * are separate. On board the bottom cargo deck is at y=1. */
final class ImperialFleet {
    private ImperialFleet(){}
    private static final CivicPlan[] PLANS=java.util.Arrays.stream(ShipRegister.values())
        .map(f->new CivicPlan(w->build(w.facade(0,0,0,f.turn==1?SOUTH:NORTH),f),true))
        .toArray(CivicPlan[]::new);

    static CivicPlan plan(ShipRegister f){return PLANS[f.ordinal()];}

    static void place(OathholdCanvas c){
        for(var f:ShipRegister.values()){
            if(!c.intersects(f.x-65,f.z-62,f.x+65,f.z+62))continue;
            plan(f).place(c,f.x,0,f.z);
            c.chest(f.x-14,2,f.z,EAST,OathholdSites.LOOT_MARKET,f.x*5L+f.z);
            Direction toBow=f.turn>0?EAST:WEST;
            c.lecternBook(f.x(-12),f.deck+1,f.z(2),toBow,f.name+" • Log","On watch",f.log);
            c.lecternBook(f.x(16),2,f.z(-2),toBow.getOpposite(),f.name+" • Orders","Harbor Master",
                java.util.List.of(f.order));
            for(int j=0;j<4;j++){
                DyeColor shade=switch(f){
                    case SUN_CROWN -> DyeColor.BLUE;
                    case PEARL_HART -> DyeColor.WHITE;
                    case GREEN_BELL -> DyeColor.GREEN;
                    case SCARLET_KITE -> DyeColor.RED;
                    case TWILIGHT_SCHOOL -> DyeColor.PURPLE;
                    case FIRE_SALT -> DyeColor.ORANGE;
                };
                for(int s:SIDES)c.bed(f.x(-16+4*j),2,f.z(s*4),shade,f.turn*s<0?NORTH:SOUTH);
            }
        }
    }

    private static void build(Stonework p,ShipRegister f){
        Shipwright.hull(p,f);
        Shipwright.house(p,f);
        switch(f){
            case SUN_CROWN -> Flagship.crown(p,f);
            case SCARLET_KITE -> RedSails.kite(p,f);
            case PEARL_HART -> SwiftHart.hart(p,f);
            case GREEN_BELL -> GrainShip.cog(p,f);
            case TWILIGHT_SCHOOL -> StarCaravel.twilight(p,f);
            case FIRE_SALT -> FireSalt.longship(p,f);
        }
        Shipwright.ladders(p,f);
        Shipwright.bridge(p,f);
    }
}
