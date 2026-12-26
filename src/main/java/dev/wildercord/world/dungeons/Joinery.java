package dev.wildercord.world.dungeons;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;

import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Carpenters' sections. The numbers describe actual courses. On the
 * gable the first one is the overhang. On a lantern it is the cornice. */
public final class Joinery {
    private Joinery(){}
    public static final Block BEAM=STRIPPED_DARK_OAK_LOG;
    public static final Block MILK=CALCITE;
    public static final Block OCHRE=DYED_TERRACOTTA.yellow();
    public static final Block MAROON=DYED_TERRACOTTA.red();
    public static final Block VERDIGRIS=CUT_COPPER.waxed().oxidized();
    public static final Block RUSSET=CUT_COPPER.waxed().exposed();

    public record Tile(Block solid,Block step,Block crown){}
    public static final Tile FIR=new Tile(SPRUCE_PLANKS,SPRUCE_STAIRS,SPRUCE_SLAB);
    public static final Tile TAR=new Tile(DARK_OAK_PLANKS,DARK_OAK_STAIRS,DARK_OAK_SLAB);
    public static final Tile TILE=new Tile(DEEPSLATE_TILES,DEEPSLATE_TILE_STAIRS,DEEPSLATE_TILE_SLAB);
    public static final Tile RED=new Tile(MANGROVE_PLANKS,MANGROVE_STAIRS,MANGROVE_SLAB);
    public static final Tile RHUBARB=new Tile(CRIMSON_PLANKS,CRIMSON_STAIRS,CRIMSON_SLAB);
    public static final Tile HONEY=new Tile(BAMBOO_MOSAIC,BAMBOO_MOSAIC_STAIRS,BAMBOO_MOSAIC_SLAB);
    public static final Tile VERDANT=new Tile(VERDIGRIS,CUT_COPPER_STAIRS.waxed().oxidized(),CUT_COPPER_SLAB.waxed().oxidized());
    public static final Tile PEARL=new Tile(DIORITE,POLISHED_DIORITE_STAIRS,POLISHED_DIORITE_SLAB);

    public static void rail(Stonework p,int left,int h,int z,int right,Block trunk){
        p.box(left,h,z,right,h,z,trunk.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
    }

    public static void keel(Stonework p,int x,int h,int near,int far,Block trunk){
        p.box(x,h,near,x,h,far,trunk.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z));
    }

    /** Ridge runs north. An odd span keeps one unbroken ridge. The infill
     * sits a block back from the frame at either end, leaving a rafter tail. */
    public static void saddle(Stonework p,int x,int y,int near,int far,int run,Tile field,Tile trim,Block infill){
        for(int i=0;i<run;i++){
            int u=run-i;
            if(infill!=null && u>0){
                for(int z:new int[]{near+1,far-1}){
                    p.across(x-u+1,y+i-1,z,x+u-1,infill);
                    p.put(x,y+i-1,z,BEAM);
                }
            }
            for(int z=near;z<=far;z++){
                boolean edge=z==near || z==far;
                Tile t=edge?trim:field;
                for(int s:new int[]{-1,1}){
                    int a=x+s*u;
                    p.stair(a,y+i,z,t.step,s<0?EAST:WEST);
                    if(i>0)p.put(a,y+i-1,z,t.solid);
                    if(edge || (z-near)%4==1)p.corbel(a,y+i-1,z,trim.step,s<0?WEST:EAST);
                }
            }
        }
        p.along(x,y+run-1,near,far,trim.solid);
        p.along(x,y+run,near,far,trim.crown);
        p.put(x,y+run,near,trim.solid);
        p.put(x,y+run,far,trim.solid);
    }

    /** Octagonal course with a one-block seam to the course beneath.
     * A null centre lets light into towers and leaves a usable loft. */
    public static void octagon(Stonework p,int cx,int y,int cz,int r,Block edge,Block centre){
        for(int dx=-r;dx<=r;dx++)for(int dz=-r;dz<=r;dz++){
            int m=Math.max(Math.abs(dx),Math.abs(dz)),d=Math.abs(dx)+Math.abs(dz);
            if(d>r+r/2)continue;
            if(d==r+r/2 || m==r)p.put(cx+dx,y,cz+dz,edge);
            else if(centre!=null)p.put(cx+dx,y,cz+dz,centre);
        }
    }

    public static void cupola(Stonework p,int x,int y,int z,Tile tile,Block sill,Block glow){
        octagon(p,x,y,z,2,sill,sill);
        for(int h=1;h<=2;h++){
            p.put(x,y+h,z,glow);
            for(int s:new int[]{-1,1}){
                p.put(x+s,y+h,z,STAINED_GLASS.yellow());
                p.put(x,y+h,z+s,STAINED_GLASS.yellow());
                p.put(x+s,y+h,z+1,BEAM);
                p.put(x+s,y+h,z-1,BEAM);
            }
        }
        octagon(p,x,y+3,z,2,tile.crown,tile.solid);
        octagon(p,x,y+4,z,1,tile.step,tile.solid);
        for(Direction d:Direction.Plane.HORIZONTAL){
            p.stair(x+d.getStepX(),y+4,z-d.getStepZ(),tile.step,d.getOpposite());
        }
        p.put(x,y+5,z,sill);
        p.put(x,y+6,z,LIGHTNING_ROD.waxed().unaffected());
    }

    /** Bunting sewn along fence rails. A visible chain carries each cloth. */
    public static void line(Stonework p,int a,int h,int z,int b,Block bright,Block pale){
        for(int x:new int[]{a,b}){
            p.post(x,h-3,z,h,SPRUCE_FENCE);
            p.put(x,h+1,z,LANTERN);
        }
        var wire=IRON_CHAIN.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS,Direction.Axis.X);
        p.box(a+1,h,z,b-1,h,z,wire);
        for(int x=a+1;x<b;x+=2){
            p.put(x,h-1,z,(x-a)%4==1?bright:pale);
            if(Math.abs(x*2-b-a)<=2)p.put(x,h-2,z,bright);
        }
    }

    public static void pennant(Stonework p,int x,int y,int z,Block cloth,Block stitch){
        p.post(x,y,z,y+4,DARK_OAK_FENCE);
        p.put(x,y+5,z,LIGHTNING_ROD.waxed().exposed());
        p.box(x+1,y+2,z,x+2,y+4,z,cloth);
        p.put(x+2,y+3,z,stitch);
        p.post(x+3,y+2,z+1,y+4,cloth);
        p.put(x+3,y+4,z,cloth);
        p.across(x+4,y+3,z+1,x+5,cloth);
        p.put(x+4,y+1,z+1,cloth);
        p.put(x+4,y+2,z+1,stitch);
    }
}
