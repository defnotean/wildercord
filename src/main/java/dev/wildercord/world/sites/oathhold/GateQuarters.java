package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BedPart;

import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** Five inhabited levels in either drum of the gatehouse. Face the
 * doorway from the back wall. On the third floor the exit is on the
 * opposite side, where the patrol steps onto the curtain wall. */
public record GateQuarters(GateLivery gate,int side,int floor) {
    public static final List<GateQuarters> ALL=GateLivery.ALL.stream()
        .flatMap(g->java.util.stream.IntStream.range(0,10)
            .mapToObj(i->new GateQuarters(g,i<5?-1:1,i%5))).toList();
    public GateQuarters{
        if(abs(side)!=1 || floor<0 || floor>4)throw new IllegalArgumentException("tower");
    }
    private int facing(){return floor==2?-side:side;}
    public int height(){return 2+floor*8;}
    public BlockPos local(int x,int y,int z){
        int u=19*side-facing()*z,v=facing()*x;
        return new BlockPos(gate.x(u,v),height()+y,gate.z(u,v));
    }
    public double angle(){return gate.angle()-facing()*PI/2;}
    public boolean archive(){return side<0;}
    public String title(){
        return switch(floor){
            case 0 -> archive()?"The register":"The ready room";
            case 1 -> archive()?"The night kitchen":"The sleeping watch";
            case 2 -> archive()?"Fletchers' landing":"The armourer";
            case 3 -> archive()?"The ropes":"The weights";
            default -> archive()?"The night sky":"The long glass";
        };
    }
    private Block blanket(){
        return switch(gate.face()){
            case WEST -> BED.orange();
            case NORTH -> BED.purple();
            case EAST -> BED.cyan();
            default -> gate.outer()?BED.blue():BED.red();
        };
    }
    public Block backing(){
        return switch(floor){
            case 0 -> archive()?CHISELED_BOOKSHELF:SMITHING_TABLE;
            case 1 -> archive()?SMOKER:BARREL;
            case 2 -> archive()?FLETCHING_TABLE:BLAST_FURNACE;
            case 3 -> archive()?LOOM:STONECUTTER;
            default -> archive()?CARTOGRAPHY_TABLE:CRAFTING_TABLE;
        };
    }
    static void fit(Stonework tower,int side,GateRoad way,boolean outer){
        var gate=new GateLivery(way.face,outer);
        for(int floor=0;floor<5;floor++){
            var room=new GateQuarters(gate,side,floor);
            var wall=tower.facade(0,room.height(),0,room.facing()<0?EAST:WEST);
            room.dress(wall);
        }
    }
    private void dress(Stonework w){
        // A solid back and a pair of side lights identify the level
        // even when both stairs open into the same room.
        for(int s:SIDES){
            w.along(3*s,5,-6,6,DARK_OAK_WOOD);
            w.across(-5,5,6*s,5,DARK_OAK_WOOD);
            if(s<0 && floor!=4){
                w.across(-2,5,-6,2,AIR);
                w.across(-3,6,-6,3,DARK_OAK_WOOD);
            }
            w.lamp(3*s,4,0,1,false);
            for(int d:SIDES){
                w.post(s*3,0,d*6,4,STRIPPED_DARK_OAK_WOOD);
                w.put(s*3,3,d*6,BRASS);
            }
            w.post(3*s,0,-7,5,DARK_OAK_WOOD);
            w.put(3*s,1,-7,LIT);
            w.put(3*s,4,-7,BRASS);
            w.corbel(2*s,floor==4?5:6,-7,SPRUCE_STAIRS,s>0?EAST:WEST);
        }
        for(int i=-2;i<=2;i++){
            w.put(i,0,-8,i==0?backing():DARK_OAK_PLANKS);
            w.put(i,6,-8,STRIPPED_DARK_OAK_WOOD);
        }
        // Back the instruments all the way up to the joist. A gap
        // between the wall and the face would let a visitor fall behind.
        w.box(-2,1,-8,2,5,-8,floor==4?INDIGO:DARK_OAK_PLANKS);
        w.put(0,5,-8,CHISELED_QUARTZ_BLOCK);
        if(floor>0){
            // The stairwell turns in the opposite direction under the glass.
            int s=floor==4?-1:1;
            for(int x:new int[]{3,6}){
                if((floor==3 && x==3) || (floor==4 && x==6))continue;
                w.along(s*x,0,-2,2,DARK_OAK_FENCE);
                w.put(s*x,0,s*2,STRIPPED_DARK_OAK_WOOD);
                w.put(s*x,1,s*2,LANTERN);
            }
            w.put(s*4,0,2*s,DARK_OAK_FENCE);
            w.put(s*5,0,2*s,DARK_OAK_FENCE);
        }
        switch(floor){
            case 0 -> office(w);
            case 1 -> supper(w);
            case 2 -> armoury(w);
            case 3 -> weights(w);
            default -> stars(w);
        }
    }

    private void office(Stonework w){
        // The lane through the lectern and the low chest is level.
        int desk=archive()?2:3;
        for(int z=-6;z<=4;z++){
            w.put(0,-1,z,WOOL.red());
            w.put(-4,-1,z,WOOL.red());
            if(z<-3 || z>3)continue;
            w.put(desk,0,z,z==0?(archive()?CARTOGRAPHY_TABLE:SMITHING_TABLE):DARK_OAK_PLANKS);
            if(z<0 && archive())w.stair(3,0,z,SPRUCE_STAIRS,EAST);
        }
        for(int z=-4;z<=4;z++){
            int x=abs(z)==4?-6:-7;
            w.put(x,0,z,z==2?BARREL:STRIPPED_SPRUCE_WOOD);
            if(abs(z)==3)continue;
            w.post(x,1,z,4,archive()?BOOKSHELF:STRIPPED_DARK_OAK_WOOD);
            w.ledge(x,5,z,DARK_OAK_SLAB);
            if(abs(z)==4){
                w.put(x,4,z,BOOKSHELF);
                w.put(x,1,z,STRIPPED_SPRUCE_WOOD);
            }
        }
        for(int i=-2;i<=2;i++){
            w.put(i,0,-7,i==1?BARREL:STRIPPED_DARK_OAK_WOOD);
            w.put(i,1,-7,archive()?BOOKSHELF:SPRUCE_PLANKS);
        }
        w.put(desk,1,-3,POTTED_FERN);
        w.put(desk,1,3,LANTERN);
        w.put(0,1,-8,LIT);
        w.put(-4,0,-5,COMPOSTER);
        w.leaf(-4,1,-5,AZALEA_LEAVES);
        w.put(-4,0,5,BARREL);
        w.put(-5,0,4,CRAFTING_TABLE);
        w.put(-5,1,4,LANTERN);
        w.put(-2,0,6,STRIPPED_SPRUCE_WOOD);
        w.put(2,0,6,BARREL);
    }

    private void supper(Stonework w){
        for(int s:SIDES){
            int z=-7;
            w.put(s,0,z,BARREL);
            w.put(s,1,z,LANTERN);
            for(int j=0;j<2;j++)w.put(s*2,0,-6-j,blanket().defaultBlockState()
                .setValue(BedBlock.FACING,NORTH).setValue(BedBlock.PART,j==1?BedPart.HEAD:BedPart.FOOT));
            w.post(3*s,2,z,4,STRIPPED_DARK_OAK_LOG);
            w.ledge(s*2,3,-6,SPRUCE_SLAB);
            w.ledge(s*2,3,-7,SPRUCE_SLAB);
            w.put(s*2,0,6,BARREL);
            w.post(3*s,0,7,3,SPRUCE_PLANKS);
            w.lamp(s*2,4,7,2,false);
            w.stair(s*2,0,-1,SPRUCE_STAIRS,s<0?WEST:EAST);
            w.stair(s*2,0,-2,SPRUCE_STAIRS,s<0?WEST:EAST);
        }
        w.put(0,0,-7,archive()?SMOKER:BOOKSHELF);
        w.put(0,1,-7,archive()?FURNACE:CHISELED_BOOKSHELF);
        w.post(0,2,-7,5,archive()?POLISHED_BLACKSTONE_BRICKS:STRIPPED_SPRUCE_WOOD);
        w.box(-1,0,-2,1,0,-1,SPRUCE_PLANKS);
        w.across(-1,0,7,1,DARK_OAK_PLANKS);
        w.put(-1,1,7,archive()?CAULDRON:BOOKSHELF);
        w.put(1,1,7,archive()?PUMPKIN:POTTED_AZURE_BLUET);
        w.put(0,0,7,archive()?SMOKER:CRAFTING_TABLE);
    }

    private void armoury(Stonework w){
        for(int d:SIDES){
            w.post(d*2,0,-7,4,DARK_OAK_LOG);
            w.put(d*2,1,-6,IRON_BARS);
            w.put(d*2,0,-6,BARREL);
            w.put(d*2,2,-6,LANTERN);
            w.along(d*2,0,-3,1,STRIPPED_SPRUCE_WOOD);
            w.put(d*2,0,-1,d<0?SMITHING_TABLE:FLETCHING_TABLE);
            w.put(d*2,1,-3,d<0?ANVIL:GRINDSTONE);
        }
        w.across(-1,0,-7,1,DEEPSLATE_BRICKS);
        w.put(0,1,-7,LIT);
        w.put(0,0,-6,archive()?FLETCHING_TABLE:BLAST_FURNACE);
        w.put(1,0,-6,archive()?CRAFTING_TABLE:ANVIL);
        w.put(-1,0,-6,BARREL);
    }

    private void weights(Stonework w){
        w.across(-2,0,-7,2,STRIPPED_SPRUCE_LOG);
        for(int i:SIDES){
            w.post(i*2,0,-6,4,STRIPPED_DARK_OAK_LOG);
            w.put(i*2,3,-6,GOLD);
            w.along(i*3,0,-2,2,SPRUCE_PLANKS);
            w.put(i*3,0,0,i>0?BARREL:CRAFTING_TABLE);
            w.put(i*3,1,-2,LANTERN);
            w.put(i*3,1,2,archive()?WOOL.white():POLISHED_BLACKSTONE);
        }
        w.across(-2,4,-6,2,STRIPPED_DARK_OAK_WOOD);
        w.put(0,0,-6,archive()?LOOM:STONECUTTER);
    }

    private void stars(Stonework w){
        for(int i:SIDES){
            w.along(6*i,0,-3,3,DARK_OAK_PLANKS);
            w.put(i*6,0,0,archive()?BOOKSHELF:BARREL);
            w.post(5*i,0,-4,3,STRIPPED_SPRUCE_WOOD);
            w.ledge(i*5,4,-4,SPRUCE_SLAB);
            w.put(i*6,1,2,LANTERN);
            w.put(i*3,0,5,CARTOGRAPHY_TABLE);
        }
        w.across(-2,0,-7,2,DARK_OAK_PLANKS);
        w.put(0,0,-7,archive()?CARTOGRAPHY_TABLE:SMITHING_TABLE);
        w.put(0,0,-2,STRIPPED_DARK_OAK_WOOD);
        w.put(0,1,-2,GOLD_BLOCK);
    }
}
