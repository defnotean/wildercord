package dev.wildercord.world.dungeons;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;

import static dev.wildercord.world.dungeons.JapaneseArchitecture.BlockPlacer;

/**
 * Small drawing vocabulary in piece coordinates. All placements go back
 * through the owning piece for rotation, weathering and chunk clipping.
 * NORTH is inward (+z), EAST is right (+x). Endpoints are inclusive.
 */
public final class Stonework {
    private final BlockPlacer place;
    private final BlockPlacer pile;

    public Stonework(BlockPlacer place,BlockPlacer pile){
        this.place=place;
        this.pile=pile;
    }

    /** Place a plan about an anchor, with +z pointing inward in the new
     * frame. Turn both the coordinates and the actual stairs, posts and
     * fittings before the outer piece applies its own world transform. */
    public Stonework at(int x,int y,int z,Direction inward){
        Rotation rotation=switch(inward){
            case NORTH -> Rotation.NONE;
            case SOUTH -> Rotation.CLOCKWISE_180;
            case EAST -> Rotation.CLOCKWISE_90;
            case WEST -> Rotation.COUNTERCLOCKWISE_90;
            default -> throw new IllegalArgumentException("vertical frontage");
        };
        return new Stonework(turn(place,x,y,z,rotation),turn(pile,x,y,z,rotation));
    }

    /** Unreflected coordinates for absolute world plans such as Oathhold.
     * A positive z offset is south when the facade faces south. */
    public Stonework facade(int x,int y,int z,Direction front){
        Rotation rotation=switch(front){
            case SOUTH -> Rotation.NONE;
            case NORTH -> Rotation.CLOCKWISE_180;
            case WEST -> Rotation.CLOCKWISE_90;
            case EAST -> Rotation.COUNTERCLOCKWISE_90;
            default -> throw new IllegalArgumentException("vertical frontage");
        };
        int dx=rotation.rotate(Direction.EAST).getStepX();
        int dz=rotation.rotate(Direction.EAST).getStepZ();
        BlockPlacer floor=(u,v,w,b)->place.set(x+dx*u-dz*w,y+v,z+dz*u+dx*w,b.rotate(rotation));
        BlockPlacer base=(u,v,w,b)->pile.set(x+dx*u-dz*w,y+v,z+dz*u+dx*w,b.rotate(rotation));
        return new Stonework(floor,base);
    }

    private static BlockPlacer turn(BlockPlacer sink,int x,int y,int z,Rotation rotation){
        int dx=rotation.rotate(Direction.EAST).getStepX();
        int dz=-rotation.rotate(Direction.EAST).getStepZ();
        return (u,v,w,b)->sink.set(x+dx*u-dz*w,y+v,z+dz*u+dx*w,b.rotate(rotation));
    }

    public void put(int x,int y,int z,Block block){
        place.set(x,y,z,block.defaultBlockState());
    }

    public void put(int x,int y,int z,BlockState block){place.set(x,y,z,block);}

    /** Sink through air or water to the terrain. Never cut a cavern through a hillside. */
    public void pile(int x,int y,int z,Block block){pile.set(x,y,z,block.defaultBlockState());}

    public void box(int x0,int y0,int z0,int x1,int y1,int z1,Block block){
        box(x0,y0,z0,x1,y1,z1,block.defaultBlockState());
    }

    public void box(int x0,int y0,int z0,int x1,int y1,int z1,BlockState block){
        for(int z=z0;z<=z1;z++)for(int x=x0;x<=x1;x++)for(int y=y0;y<=y1;y++)
            place.set(x,y,z,block);
    }

    public void post(int x,int y0,int z,int y1,Block block){box(x,y0,z,x,y1,z,block);}
    public void across(int x0,int y,int z,int x1,Block block){box(x0,y,z,x1,y,z,block);}
    public void along(int x,int y,int z0,int z1,Block block){box(x,y,z0,x,y,z1,block);}

    public void frame(int x0,int y,int z0,int x1,int z1,Block block){
        across(x0,y,z0,x1,block);
        across(x0,y,z1,x1,block);
        along(x0,y,z0+1,z1-1,block);
        along(x1,y,z0+1,z1-1,block);
    }

    public void leaf(int x,int y,int z,Block block){
        put(x,y,z,block.defaultBlockState().setValue(LeavesBlock.PERSISTENT,true));
    }

    public void stair(int x,int y,int z,Block block,Direction facing){
        put(x,y,z,DungeonPiece.stair(block,facing,false));
    }

    public void corbel(int x,int y,int z,Block block,Direction facing){
        put(x,y,z,DungeonPiece.stair(block,facing,true));
    }

    public void ledge(int x,int y,int z,Block slab){
        put(x,y,z,DungeonPiece.topSlab(slab));
    }

    public void lamp(int x,int y,int z,int drop,boolean soul){
        post(x,y-drop+1,z,y,Blocks.IRON_CHAIN);
        put(x,y-drop,z,(soul?Blocks.SOUL_LANTERN:Blocks.LANTERN).defaultBlockState().setValue(LanternBlock.HANGING,true));
    }

    /** A solid stair-stepped span with its rising side supported, including
     * the elbow of every step. Works in the three principal planes. */
    public void rib(int x,int y,int z,int x1,int y1,int z1,Block block){
        int dx=x1-x,dy=y1-y,dz=z1-z;
        int n=Math.max(1,Math.max(Math.abs(dx),Math.max(Math.abs(dy),Math.abs(dz))));
        int px=x,py=y,pz=z;
        put(x,y,z,block);
        for(int i=1;i<=n;i++){
            int a=x+Math.round((float)(i*dx)/n);
            int b=y+Math.round((float)(i*dy)/n);
            int c=z+Math.round((float)(i*dz)/n);
            if(a!=px)put(a,py,pz,block);
            if(c!=pz)put(a,py,c,block);
            if(b!=py)put(a,b,c,block);
            px=a;py=b;pz=c;
        }
    }

    /** Face-on block mosaic from its top left. Spaces leave the wall intact. */
    public void panel(int x,int top,int z,Block[] ink,String... rows){
        for(int j=0;j<rows.length;j++)for(int i=0;i<rows[j].length();i++){
            char mark=rows[j].charAt(i);
            if(mark!=' ')put(x+i,top-j,z,ink[mark-'0']);
        }
    }
}
