package dev.wildercord.world.sites.oathhold;

import net.minecraft.world.level.block.Block;
import static net.minecraft.world.level.block.Blocks.*;

/** Cut the left-hand aperture in an existing shop. The window and sign
 * use separate pairs of physical anchors. Nothing extends into the
 * three-tile public street below the awnings. */
final class StreetWindows {
    private StreetWindows(){}
    private static void set(OathholdCanvas c,OpenHouses h,int u,int y,int v,Block b){
        c.set(h.x(u),y,h.z(v),b.defaultBlockState());
    }
    static void open(OathholdCanvas c,OpenHouses h){
        if(!c.intersects(h.cx()-5,Math.min(h.z(0),h.z(2)),h.cx()+5,Math.max(h.z(0),h.z(2))))return;
        // Replace the old hanging wool blocks with the projecting cloth.
        for(int u=-4;u<=4;u++){
            set(c,h,u,4,2,AIR);
            if(Math.abs(u)>=2)set(c,h,u,3,2,AIR);
        }
        for(int u=-4;u<=-2;u++){
            set(c,h,u,1,0,u==-3?CHISELED_COPPER.waxed().exposed():STRIPPED_DARK_OAK_LOG);
            set(c,h,u,2,0,AIR);
            set(c,h,u,3,0,AIR);
            set(c,h,u,4,0,u==-3?OCHRE_FROGLIGHT:STRIPPED_SPRUCE_LOG);
            for(int y=1;y<=3;y++)set(c,h,u,y,1,AIR);
            set(c,h,u,4,1,u==-3?CHISELED_COPPER.waxed().oxidized():DARK_OAK_LOG);
            set(c,h,u,5,1,u==-3?OCHRE_FROGLIGHT:DARK_OAK_LOG);
        }
        // Keep a real light in the eaves even without a client renderer.
        set(c,h,-5,4,1,STRIPPED_DARK_OAK_LOG);
        c.set(h.x(-5),3,h.z(1),LANTERN.defaultBlockState()
            .setValue(net.minecraft.world.level.block.LanternBlock.HANGING,true));
        set(c,h,3,4,1,AIR);
        set(c,h,4,5,1,OCHRE_FROGLIGHT);
        set(c,h,3,5,1,CHISELED_COPPER.waxed().weathered());
        set(c,h,2,5,1,STRIPPED_DARK_OAK_LOG);
        set(c,h,1,5,1,STRIPPED_DARK_OAK_LOG);
        set(c,h,0,5,1,CHISELED_COPPER.waxed().unaffected());
        set(c,h,-1,5,1,STRIPPED_DARK_OAK_LOG);
    }
}
