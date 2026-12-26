package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import dev.wildercord.world.sites.oathhold.OathholdBuildings.Theme;
import dev.wildercord.world.sites.oathhold.WardStreets.Address;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.level.block.Block;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

/** All landings sit two blocks behind the centre of the shop, opposite
 * the stair. Reach the next loft without having to go back outside. */
record GalleryLink(int x,int z,Theme theme,boolean covered) {
    private static final Map<Frame,CivicPlan> FRAMES=new ConcurrentHashMap<>();
    private record Frame(Theme theme,boolean covered){}

    static GalleryLink forBlock(WardPlan lot,Address[] pair){
        if(pair.length==0)return null;
        int k=OathholdOrigin.hash(lot.cx(),103,lot.cz());
        if(k>=(WardStreets.theme(lot)==Theme.SCHOLARS_NE?67:41))return null;
        Address left=pair.length>2 && (k&1)==1?pair[2]:pair[0];
        Theme theme=left.house().theme();
        return new GalleryLink(lot.cx(),left.z()-2*left.house().turn(),theme,
            theme==Theme.SCHOLARS_NE || k%3==1);
    }
    CivicPlan plan(){
        return FRAMES.computeIfAbsent(new Frame(theme,covered),q->new CivicPlan(p->join(p,q),true));
    }
    void place(OathholdCanvas c){plan().place(c,x,1,z);}

    private static void join(Stonework p,Frame f){
        boolean white=f.theme==Theme.SCHOLARS_NE;
        Block wall=white?BOND:STRIPPED_DARK_OAK_LOG;
        Block base=switch(f.theme){
            case SCHOLARS_NE->MINT;case MARITIME_SE->DARK_PRISMARINE;
            case IRONWORKS_NW->DEEPSLATE_BRICKS;default->MANGROVE_PLANKS;};
        Block color=switch(f.theme){
            case SCHOLARS_NE->TEAL;case MARITIME_SE->WARPED_PLANKS;
            case IRONWORKS_NW->BRICKS;default->DYED_TERRACOTTA.red();};
        p.box(-4,5,-2,4,5,2,white?PALE:SPRUCE_PLANKS);
        // Cut only the connecting doorways. Keep the two stair landings.
        for(int s:SIDES){
            p.along(5*s,5,-1,1,wall);
            p.post(5*s,6,0,8,AIR);
            p.post(6*s,6,0,8,AIR);
            p.post(4*s,6,0,9,AIR);
            for(int k:SIDES){
                p.post(5*s,6,k,9,wall);
                p.put(5*s,6,k,GOLD);
                p.put(5*s,9,k,LIT);
            }
            p.put(5*s,9,0,wall);
        }
        // Clear a washing line on the same hooks in a lodge court.
        p.box(-4,6,-1,4,10,1,AIR);
        for(int s:SIDES){
            int z=2*s;
            p.across(-4,5,z,4,base);
            p.across(-4,6,z,4,white?BIRCH_FENCE:DARK_OAK_FENCE);
            for(int x=-4;x<=4;x+=4){
                p.post(x,5,z,7,wall);
                p.put(x,6,z,GOLD);
                if(!f.covered)p.put(x,8,z,LANTERN);
            }
            for(int k:SIDES){
                p.across(-4,4,k,4,wall);
                p.corbel(k*4,3,s,DARK_OAK_STAIRS,k>0?net.minecraft.core.Direction.EAST:net.minecraft.core.Direction.WEST);
                p.put(k*3,4,z,GOLD);
                p.put(k*4,4,z,wall);
                p.put(k*3,6,z,color);
            }
            if(f.covered){
                p.box(-4,7,z,4,9,z,HONEY);
                for(int x=-4;x<=4;x+=2){
                    p.post(x,6,z,10,wall);
                    p.put(x,6,z,base);
                    p.put(x,9,z,BRASS);
                }
            }else{
                p.along(0,9,-2,2,base);
                p.post(0,7,z,9,wall);
                p.lamp(0,8,0,0,false);
            }
        }
        if(f.covered){
            for(int z=-2;z<=2;z++){
                int top=12-Math.abs(z);
                p.box(-4,top-1,z,4,top,z,z==0?base:color);
                for(int x:new int[]{-4,0,4})p.put(x,top+1,z,GOLD);
            }
            p.lamp(0,10,0,1,false);
        }
    }
}
