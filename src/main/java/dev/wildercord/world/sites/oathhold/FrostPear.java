package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RotatedPillarBlock;
import static net.minecraft.world.level.block.Blocks.*;

/** Orris's split pear behind the two blue beds. Only the trunk
 * meets the ground. The arms of the tree carry three cut pegs.
 * Positions are in the east wing's frame, facing the abbey. */
public final class FrostPear {
    private FrostPear(){}

    public static final int ROOT=30,ROW=8;
    public record Bough(int u,int height){
        public BlockPos hook(BlockPos wing){
            return wing.offset(85-ROW+1,height,u);
        }
    }
    public static final List<Bough> BOUGHS=List.of(new Bough(27,6),new Bough(ROOT,5),new Bough(33,6));

    static void grow(Stonework p){
        crown(p,26,8,7,3);
        crown(p,28,9,6,2);
        crown(p,34,9,7,3);
        crown(p,32,10,6,2);

        p.put(ROOT,0,ROW,ROOTED_DIRT);
        p.post(ROOT,1,ROW,5,OAK_LOG);
        p.rib(ROOT,4,ROW,27,6,ROW,OAK_LOG);
        p.rib(ROOT,4,ROW,33,7,ROW,OAK_LOG);
        p.rib(27,6,ROW,25,8,7,OAK_LOG);
        p.rib(33,7,ROW,35,9,7,OAK_LOG);
        p.rib(28,5,ROW,28,8,6,OAK_LOG);
        p.rib(32,6,ROW,32,9,6,OAK_LOG);
        for(var b:BOUGHS)p.put(b.u,b.height,ROW-1,STRIPPED_OAK_LOG.defaultBlockState()
            .setValue(RotatedPillarBlock.AXIS,Direction.Axis.Z));
    }

    private static void crown(Stonework p,int u,int y,int v,int radius){
        for(int x=-radius;x<=radius;x++)for(int z=-radius;z<=radius;z++){
            if(v+z>9)continue;
            for(int h=-2;h<=2;h++){
                if(x*x+z*z+2*h*h>radius*radius)continue;
                int n=Math.floorMod(u*9+x*7+z*13+h*3,11);
                p.leaf(u+x,y+h,v+z,n<2?FLOWERING_AZALEA_LEAVES:
                    h<0?DARK_OAK_LEAVES:n<6?AZALEA_LEAVES:OAK_LEAVES);
            }
        }
    }

    /** A pre-grove courtyard, a partial chunk and a removed bough
     * should all show only the jars with a real place to hang. */
    public static int hooks(Level level,BlockPos wing){
        var trunk=wing.offset(85-ROW,2,ROOT);
        if(!level.hasChunkAt(trunk) || !level.getBlockState(trunk).is(OAK_LOG))return 0;
        int bits=0;
        for(int i=0;i<BOUGHS.size();i++){
            var at=BOUGHS.get(i).hook(wing);
            var limb=at.west();
            if(!level.hasChunkAt(at) || !level.hasChunkAt(limb))continue;
            var wood=level.getBlockState(at);
            if(wood.is(STRIPPED_OAK_LOG) && wood.getValue(RotatedPillarBlock.AXIS)==Direction.Axis.X
                    && level.getBlockState(limb).is(OAK_LOG))bits|=1<<i;
        }
        return bits;
    }
}
