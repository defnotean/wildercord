package dev.wildercord.world.sites.oathhold;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;

/** Ordinary boats. The maker's name goes on the prow, and players can
 * row, dismount or lend them to one another without a travel menu. */
final class WillowSlip {
    private WillowSlip(){}
    static final int U=-6,V=23;
    static void place(OathholdCanvas c,WillowBank q){
        int x=q.x(U,V),z=q.z(U,V);
        if(!c.inClip(x,-1,z))return;
        var type=switch(q.side()){
            case SOUTH -> EntityTypes.BIRCH_BOAT;
            case WEST -> EntityTypes.SPRUCE_BOAT;
            case NORTH -> EntityTypes.CHERRY_BOAT;
            case EAST -> EntityTypes.MANGROVE_BOAT;
        };
        var boat=type.create(c.level().getLevel(),EntitySpawnReason.STRUCTURE);
        if(boat==null)return;
        boat.setCustomName(Component.literal(OarBook.name(q)));
        boat.snapTo(c.wx(x)+.5,c.wy(0)-.17,c.wz(z)+.5,q.side().yaw()+180,0);
        c.level().addFreshEntity(boat);
    }
}
