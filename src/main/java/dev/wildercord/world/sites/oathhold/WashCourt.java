package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The east linen yard. In the wing's frame, the path to the stillroom
 * runs along v=0. The covered walk is parallel to it, behind the looms.
 * Keep both approaches to the spare fleece at (-25, 3) open. */
public final class WashCourt {
    private WashCourt(){}
    public static final int LINE=-37;
    private static final Block FIR=STRIPPED_SPRUCE_LOG,OAK=STRIPPED_DARK_OAK_LOG;

    /** Older saves and unfinished chunk boundaries have the open flower
     * bed. Test the precise pair of pegs without requesting any chunks. */
    public static boolean strung(Level level,BlockPos wing){
        var a=wing.offset(78,4,LINE);
        var b=a.south(9);
        return level.hasChunkAt(a) && level.hasChunkAt(b)
            && level.getBlockState(a).is(STRIPPED_BIRCH_LOG)
            && level.getBlockState(b).is(STRIPPED_BIRCH_LOG);
    }

    static void draw(Stonework p){
        paving(p);
        gallery(p);
        linen(p);
        fountain(p.facade(-31,0,-9,SOUTH));
    }

    private static void paving(Stonework p){
        for(int u=-38;u<=-23;u++){
            for(int v=2;v<=8;v++){
                if(u>=-37 && u<=-31 && (v==3 || v==4))continue;
                if(u==-25 && v==3)continue;
                Block tile=v==5?BOND:v==2 || v==8?MID:CALCITE;
                if(v==6 && (u&1)==0)tile=TEAL;
                if(v==5 && (u+25)%6==0)tile=LIT;
                p.put(u,0,v,tile);
            }
        }
        for(int z:new int[]{2,4,6})p.put(-25,0,z,BRASS);
        // Inlaid blue threads lead into the workshop from either side
        // of the white promenade without narrowing the public path.
        for(int z:new int[]{-1,0,1,7,8,9})p.put(-25,0,z,z==0?SEA_LANTERN:SKY);
    }

    private static void gallery(Stonework p){
        for(int x:new int[]{-38,-28,-23}){
            p.across(x,6,1,9,FIR);
            for(int v:new int[]{2,8}){
                p.post(x,1,v,6,OAK);
                p.put(x,1,v,LOW);
                p.put(x,2,v,PALE);
                p.put(x,5,v,BRASS);
                p.corbel(x,5,v==2?3:7,DARK_OAK_STAIRS,v==2?NORTH:SOUTH);
                for(int s:SIDES)p.corbel(x+s,5,v,DARK_OAK_STAIRS,s<0?EAST:WEST);
                p.lamp(x,5,v==2?1:9,2,false);
            }
            for(int s:SIDES){
                p.rib(x,7,5+3*s,x,10,5,OAK);
                p.put(x,8,5+2*s,FIR);
            }
        }
        for(int v:new int[]{2,8})p.across(-39,6,v,-22,OAK);
        // The ridge is glazed. The six darker braces carry the lead
        // channels and break the daylight into stripes on the linen.
        for(int x=-39;x<=-22;x++){
            boolean truss=x==-39 || x==-38 || x==-29 || x==-28 || x==-23 || x==-22;
            for(int v=1;v<=9;v++){
                int r=Math.abs(5-v),h=11-r;
                boolean glass=r<3 && !truss;
                p.put(x,h-1,v,glass?PEARL:r==4?OAK:PALE);
                if(r==0)p.put(x,h,v,truss?GOLD:MINT);
                else if(glass)p.put(x,h,v,WATERGLASS);
                else if(r>=3)p.stair(x,h,v,DARK_PRISMARINE_STAIRS,v<5?SOUTH:NORTH);
                else p.put(x,h,v,TEAL);
            }
        }
        for(int x:new int[]{-38,-23}){
            p.across(x,7,3,7,WHITE);
            p.across(x,8,4,6,MINT);
            p.put(x,8,5,LIT);
            p.put(x,9,5,BOND);
            p.put(x,12,5,GOLD);
            p.put(x,13,5,LANTERN);
        }
        for(int x:new int[]{-35,-26})for(int v:new int[]{2,x==-35?9:8}){
            p.across(x-1,5,v,x+1,SPRUCE_PLANKS);
            p.lamp(x,4,v,1,false);
        }
        // Crossed red threads on the hanging hem, just above the
        // handoff. The lowest stitches are clear of faces and packs.
        Block[] ink={WOOL.white(),WOOL.red(),GOLD,TEAL};
        for(int v:new int[]{1,9}){
            p.panel(-28,6,v,ink,"32223","01010","00100","01010");
            p.across(-28,7,v,-24,FIR);
        }
    }

    private static void linen(Stonework p){
        for(int x:new int[]{LINE,LINE+9}){
            p.post(x,1,7,5,SPRUCE_FENCE);
            p.put(x,1,7,OAK);
            p.put(x,4,7,STRIPPED_BIRCH_LOG);
            p.put(x,5,7,FIR);
            p.put(x,6,7,FIR);
            p.across(x-1,6,7,x+1,FIR);
        }
        // A sheltered seat looks across the wash. Keep the three
        // landing tiles clear, even with a full basket on the loom.
        for(int x=-27;x<=-25;x++){
            p.stair(x,1,7,CHERRY_STAIRS,SOUTH);
            p.put(x,1,8,OAK);
            p.put(x,2,8,x==-26?WOOL.lightBlue():WOOL.white());
        }
        p.put(-24,1,7,CHISELED_BOOKSHELF);
        p.put(-24,2,7,POTTED_BLUE_ORCHID);
        p.put(-29,1,6,BARREL);
        p.put(-29,2,6,WOOL.lightBlue());
        p.put(-29,3,6,WOOL.white());
        p.put(-30,1,6,CRAFTING_TABLE);
        p.put(-30,2,6,LANTERN);
    }

    private static void fountain(Stonework a){
        // A triptych behind the existing spout. All new stone stands
        // on the rim or its backing. Nothing projects into the water.
        a.box(-5,1,-1,5,4,-1,PALE);
        a.across(-5,2,-1,5,TEAL);
        a.box(-5,5,-1,5,6,-1,QUARTZ_BRICKS);
        a.across(-5,7,-1,5,OAK);
        a.across(-5,8,-1,5,MINT);
        for(int s:SIDES){
            int x=5*s;
            a.post(x,1,0,7,QUARTZ_PILLAR);
            a.put(x,2,0,LOW);
            a.put(x,6,0,BRASS);
            a.put(x,7,0,OAK);
            a.put(x,8,0,TEAL);
            a.put(x,9,0,LANTERN);
            a.post(4*s,4,0,6,QUARTZ_PILLAR);
            a.corbel(3*s,6,0,QUARTZ_STAIRS,s<0?WEST:EAST);
            a.across(s<0?-4:1,7,0,s<0?-1:4,OAK);
            a.across(s<0?-4:1,8,0,s<0?-1:4,MINT);
            a.put(3*s,5,0,AZURE);
            a.put(3*s,5,-1,SEA_LANTERN);
            a.put(2*s,6,0,WATERGLASS);
            a.put(2*s,6,-1,SEA_LANTERN);
            a.put(4*s,5,1,LANTERN);
            a.corbel(4*s,4,1,QUARTZ_STAIRS,NORTH);
        }
        for(int x=-2;x<=2;x++){
            int top=11-Math.abs(x);
            a.post(x,8,-1,top,TEAL);
            a.post(x,6,0,top-1,WHITE);
            a.put(x,top,0,MINT);
            if(x!=0)a.stair(x,top,1,DARK_PRISMARINE_STAIRS,x<0?EAST:WEST);
        }
        a.put(0,9,0,GOLD);
        a.put(0,9,1,WATERGLASS);
        a.put(0,8,0,SEA_LANTERN);
        a.put(0,8,1,AZURE);
        a.put(0,10,1,TEAL);
        a.put(0,11,0,GOLD);
        a.put(0,12,0,LANTERN);
        a.put(0,6,1,CHISELED_QUARTZ_BLOCK);
        a.corbel(0,5,1,QUARTZ_STAIRS,NORTH);
    }
}
