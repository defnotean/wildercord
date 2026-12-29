package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.LoomBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

/** Three floors of lodgings above the low inn yard. The corner
 * lantern and the brass band round the lower pillars mark the tide. */
final class LanternHouse {
    private LanternHouse(){}
    private static final Block BEAM=DARK_OAK_LOG,SILL=STRIPPED_SPRUCE_LOG;
    private static final Block WINE=DYED_TERRACOTTA.red();
    static final CivicPlan PLAN=new CivicPlan(LanternHouse::build);

    private static void build(Stonework p){
        for(int x=-19;x<=19;x++)for(int z=-17;z<=17;z++){
            boolean walk=Math.abs(x)<3 || Math.abs(z)<3;
            p.put(x,0,z,walk?Math.abs(x+z)%4==0?WINE:BRICKS:DARK_OAK_PLANKS);
            for(int y:new int[]{5,10,16}){
                boolean well=y<=10 && Math.abs(x)<6 && Math.abs(z)<5;
                if(well)continue;
                p.put(x,y,z,Math.abs(x)%6==0 || Math.abs(z)%5==0?BEAM:SPRUCE_PLANKS);
            }
        }
        for(int s:SIDES){
            var front=p.facade(0,0,s*17,s>0?SOUTH:NORTH);
            var side=p.facade(s*19,0,0,s>0?EAST:WEST);
            storey(front,19,6,true,s>0);
            storey(side,17,5,false,s<0);
            side.box(-17,17,0,17,17,1,BEAM);
            for(int z=-17;z<=17;z++){
                int h=34-Math.abs(z);
                side.post(z,17,0,h,Math.abs(z)%5==0?BEAM:CALCITE);
                side.post(z,h-2,1,h,BEAM);
                if(h>=22)side.put(z,21,1,BEAM);
                if(h>=28)side.put(z,27,1,BEAM);
            }
            for(int x:new int[]{-6,0,6})window(side,x,18,0,3);
            window(side,0,23,0,3);
            side.rib(-6,22,1,0,27,1,BEAM);
            side.rib(6,22,1,0,27,1,BEAM);
            side.post(0,28,1,34,BEAM);
            side.lamp(0,29,2,4,false);
            for(int i:new int[]{-1,1}){
                int u=19*i;
                p.box(u-1,0,s*17-1,u+1,5,s*17+1,ASHLAR);
                p.post(u,5,s*17,18,BEAM);
                p.post(u+i,5,s*17+s,18,BEAM);
                p.put(u+i,13,s*17+s,LIT);
            }
        }
        roof(p);
        balcony(p);
        crane(p);
        stairwell(p);
        commonRoom(p);
        bedrooms(p);
        garden(p);
    }

    private static void window(Stonework a,int x,int y,int z,int h){
        for(int u=-1;u<=1;u++){
            a.post(x+u,y,z,y+h-1,HONEY);
            a.put(x+u,y-1,z+1,SPRUCE_PLANKS);
            if(u!=0){
                Direction d=u<0?WEST:EAST;
                a.put(x+u*2,y,z+1,OathholdStreetscape.trapdoor(DARK_OAK_TRAPDOOR,d,true));
                a.put(x+u*2,y+1,z+1,OathholdStreetscape.trapdoor(DARK_OAK_TRAPDOOR,d,true));
            }
        }
        a.put(x,y+h-1,z,LIT);
        a.put(x,y-1,z+1,SILL);
        a.put(x,y,z+1,(x+y)%3==0?POTTED_CORNFLOWER:POTTED_AZURE_BLUET);
    }

    private static void storey(Stonework a,int half,int span,boolean main,boolean entrance){
        a.box(-half,1,0,half,4,0,ASHLAR);
        a.box(-half,5,0,half,16,0,CALCITE);
        for(int y:new int[]{5,10,16}){
            a.box(-half,y,0,half,y,1,BEAM);
            a.across(-half,y+1,0,half,SILL);
        }
        for(int j=-3;j<=3;j++){
            int x=j*span;
            if(j==0 && entrance){
                arch(a,0,1,0,2,2,2,1,PALE,BEAM);
            }else{
                for(int i=-1;i<=1;i++){
                    a.post(x+i,2,0,3,i==0?LIT:FIREGLASS);
                    a.stair(x+i,4,1,SPRUCE_STAIRS,NORTH);
                    a.corbel(x+i,1,1,DARK_OAK_STAIRS,NORTH);
                }
            }
            window(a,x,7,0,2);
            window(a,x,12,0,3);
            int u=x+span/2;
            if(u>=half-1)continue;
            a.post(u,0,0,4,ASHLAR);
            a.put(u,3,1,BRASS);
            a.put(u,4,1,PALE);
            a.post(u,5,1,16,BEAM);
            for(int y:new int[]{6,11}){
                a.rib(u,y,1,u+2,y+2,1,BEAM);
                a.rib(u,y,1,u-2,y+2,1,BEAM);
            }
            if(!main)continue;
            a.put(u,5,2,SPRUCE_PLANKS);
            a.lamp(u,4,2,1,false);
        }
    }

    private static void roof(Stonework p){
        for(int z=-19;z<=19;z++){
            int h=35-Math.abs(z);
            p.across(-20,h-1,z,20,BEAM);
            p.across(-21,h,z,21,z==0?GOLD:Math.abs(z)%7==1?SKY:BLUE);
            for(int k:new int[]{-21,-10,0,10,21}){
                p.put(k,h,z,NIGHT);
                p.put(k,h+1,z,Math.abs(k)==21?BRASS:DARK);
                if(z%6==0)p.put(k,h+2,z,GOLD);
            }
        }
        p.across(-21,37,0,21,DARK);
        for(int s:SIDES){
            var a=p.facade(0,0,0,s>0?SOUTH:NORTH);
            for(int x:new int[]{-12,0,12}){
                int h=x==0?26:24;
                for(int u=-4;u<=4;u++){
                    int ridge=h-Math.abs(u);
                    a.post(x+u,17,16,ridge,Math.abs(u)==4?BEAM:CALCITE);
                    if(Math.abs(u)<4)a.put(x+u,18,17,BEAM);
                    a.along(x+u,ridge,35-ridge,17,BLUE);
                    a.put(x+u,ridge,18,BEAM);
                    a.put(x+u,ridge+1,18,GOLD);
                }
                a.post(x-2,17,17,21,BEAM);
                a.post(x+2,17,17,21,BEAM);
                window(a,x,19,16,3);
                a.across(x-2,22,17,x+2,BEAM);
                a.post(x,23,17,h,BEAM);
                a.put(x,h+2,18,LIT);
            }
        }
        for(int x:new int[]{-9,14}){
            int z=x<0?-9:10;
            p.box(x-1,16,z-1,x+1,34,z+1,BRICKS);
            p.box(x-2,34,z-2,x+2,34,z+2,DARK);
            p.box(x-1,35,z-1,x+1,36,z+1,BRICKS);
            p.put(x,37,z,CAMPFIRE);
            for(var face:FACES)p.put(x+face.getStepX(),37,z+face.getStepZ(),BRICK_WALL);
        }
    }

    private static void balcony(Stonework p){
        p.box(-19,5,18,19,5,21,SPRUCE_PLANKS);
        p.box(-19,10,18,19,10,20,DARK_OAK_PLANKS);
        for(int y:new int[]{5,10}){
            int z=y==5?21:20;
            for(int x=-18;x<=18;x++){
                boolean pier=Math.floorMod(x,6)==3;
                p.put(x,y+1,z,pier?SILL:DARK_OAK_FENCE);
                if(pier){
                    p.post(x,y+1,z,y+5,BEAM);
                    p.put(x,y+3,z+1,LIT);
                    p.corbel(x,y+4,z+1,SPRUCE_STAIRS,NORTH);
                }else if(y==10){
                    p.leaf(x,y,z+1,x%2==0?AZALEA_LEAVES:FLOWERING_AZALEA_LEAVES);
                }
                // Three cloth awnings, with brass hems.
                if(y==5 && Math.abs(x)<=15 && !pier && Math.floorMod(x+3,12)<6){
                    Block cloth=x%2==0?WOOL.blue():WOOL.yellow();
                    p.along(x,9,18,20,cloth);
                    p.along(x,8,21,22,cloth);
                    p.put(x,7,22,x%2==0?DARK:BRASS);
                }
            }
            p.box(-1,y+1,17,1,y+3,18,AIR);
            for(int x:new int[]{-19,19})p.along(x,y+1,18,z,SPRUCE_FENCE);
        }
        for(int x=-15;x<=15;x+=6){
            p.post(x,1,21,4,ASHLAR);
            p.put(x,2,21,BRASS);
            p.stair(x,1,22,STONE_BRICK_STAIRS,NORTH);
            p.corbel(x+1,4,21,STONE_BRICK_STAIRS,WEST);
            p.corbel(x-1,4,21,STONE_BRICK_STAIRS,EAST);
            p.leaf(x+1,5,21,AZALEA_LEAVES);
            p.leaf(x-1,5,21,FLOWERING_AZALEA_LEAVES);
        }
        for(int x:new int[]{-12,0,12}){
            p.box(x-2,16,17,x+2,16,19,SPRUCE_PLANKS);
            for(int u=-2;u<=2;u++){
                p.put(x+u,17,19,SPRUCE_FENCE);
                p.leaf(x+u,16,20,u%2==0?AZALEA_LEAVES:FLOWERING_AZALEA_LEAVES);
                if(u%2==0)p.leaf(x+u,15,20,AZALEA_LEAVES);
            }
            p.put(x,18,19,LANTERN);
        }
    }

    private static void crane(Stonework p){
        // The lantern is hollow. A chain holds the burner inside the glass.
        int x=-27,z=11;
        p.post(-20,5,z,20,BEAM);
        p.across(x-1,19,z,-18,BEAM);
        p.across(x-1,20,z,-18,BRASS);
        p.rib(-20,14,z,-25,19,z,BEAM);
        p.post(x,11,z,18,IRON_CHAIN);
        p.put(x,18,z,GOLD);
        for(int y=7;y<=14;y++){
            boolean rim=y==7 || y==14;
            if(rim)base(p,x,y,z,3,3,2,DARK);
            else{
                p.frame(x-2,y,z-2,x+2,z+2,y==8 || y==13?GOLD:HONEY);
                for(int i:SIDES)for(int s:SIDES)p.put(x+i*2,y,z+s*2,BEAM);
                if(y<12)p.put(x,y,z,LIT);
            }
            for(var d:FACES)p.put(x+2*d.getStepX(),y,z+2*d.getStepZ(),rim?BRASS:GOLD);
        }
        for(var d:FACES){
            var a=p.facade(x,0,z,d);
            a.put(0,11,3,LIT);
            for(int s:SIDES)a.put(s,11,3,BRASS);
            a.stair(0,15,2,DARK_OAK_STAIRS,NORTH);
            a.put(0,6,2,GOLD);
        }
        base(p,x,15,z,1,1,0,BRASS);
        p.put(x,16,z,DARK);
        p.put(x,6,z,BRASS);
        p.put(x,5,z,LIT);
        p.put(x,4,z,GOLD);
    }

    private static void stairwell(Stonework p){
        // Three flights round an open well in the common room.
        for(int y:new int[]{5,10}){
            p.frame(-6,y+1,-5,6,5,SPRUCE_FENCE);
            for(int s:SIDES)for(int t:SIDES){
                p.post(s*6,1,t*5,15,BEAM);
                p.put(s*6,y,t*5,GOLD);
                p.put(s*5,y-1,t*5,LIT);
            }
        }
        for(int y:new int[]{0,5,10}){
            for(int j=0;j<(y==10?6:5);j++){
                int x=15-j;
                int z=y==0?-11:y==5?3:-7;
                int h=y+j+1;
                p.box(x,y+1,z-1,x,h-1,z+1,SPRUCE_PLANKS);
                p.box(x,h,z-1,x,y+9,z+1,AIR);
                for(int i=-1;i<=1;i++)p.stair(x,h,z+i,DARK_OAK_STAIRS,WEST);
                for(int i:SIDES){
                    p.put(x,h,z+i*2,SILL);
                    p.put(x,h+1,z+i*2,SPRUCE_FENCE);
                    if(j==0)p.put(x,h+2,z+i*2,LANTERN);
                }
            }
        }
        p.across(-6,15,0,6,BEAM);
        panier(p,0,14,0,7);
        for(var face:FACES){
            var a=p.facade(0,0,0,face);
            a.rib(0,11,0,0,8,3,IRON_CHAIN);
            a.post(0,7,3,8,GOLD);
            a.put(0,7,2,BEAM);
            a.put(0,9,3,LIT);
        }
    }

    private static void commonRoom(Stonework p){
        // Cook's fire, bread racks, work surfaces and board alcove.
        p.box(-11,1,-10,-7,5,-8,BRICKS);
        p.box(-10,1,-8,-8,2,-8,AIR);
        p.across(-11,3,-7,-7,BEAM);
        p.put(-9,1,-9,CAMPFIRE);
        p.put(-9,2,-9,LIT);
        for(int x=-10;x<=-8;x++)p.put(x,1,-8,IRON_BARS);
        for(int s:SIDES){
            p.post(-9+s*2,1,-7,2,LOW);
            p.put(-9+s*2,4,-7,LANTERN);
        }
        p.box(-14,1,-16,8,1,-15,DARK_OAK_PLANKS);
        p.box(-13,2,-16,-11,3,-16,BOOKSHELF);
        p.put(-12,4,-16,AIR);
        p.box(-6,2,-16,6,3,-16,BARREL);
        for(int i=0;i<4;i++){
            int x=-4+3*i;
            p.put(x,1,-15,i%2==0?SMOKER:FURNACE);
            p.put(x,2,-15,i%2==0?LANTERN:FLOWER_POT);
            p.put(x+1,1,-15,i==0?CAULDRON:CRAFTING_TABLE);
            p.put(x+1,2,-15,i==0?AIR:CAKE);
        }
        p.box(-15,1,8,-7,1,9,SPRUCE_PLANKS);
        for(int t=0;t<=8;t++){
            int x=-15+t;
            p.put(x,2,9,t%4==0?LANTERN:t%4==1?FLOWER_POT:CARPET.yellow());
            if(x>=-14 && x<=-9){
                p.stair(x,1,6,SPRUCE_STAIRS,NORTH);
                if(t%2==1)p.put(x,2,8,BIRCH_PRESSURE_PLATE);
            }
        }
        p.box(-16,1,14,-7,3,15,BARREL);
        for(int x=-16;x<=-7;x+=3)p.post(x,1,14,4,SILL);
        p.across(-16,4,14,-7,BEAM);
        p.put(-12,3,13,IRON_CHAIN);
        p.put(-12,2,13,BRASS);
        p.put(-12,1,13,GOLD);
        table(p,-5,0,11,2,CARPET.red(),CAKE,DARK_OAK_PLANKS);
        table(p.facade(7,0,-9,EAST),0,0,0,2,CARPET.blue(),FLOWER_POT,CARTOGRAPHY_TABLE);
        table(p,10,0,10,2,CARPET.yellow(),POTTED_BLUE_ORCHID,DARK_OAK_PLANKS);
        // The old north row ran through the foot of the stair. Move
        // that table beside the hearth to leave the flight intact.
        table(p,-15,0,-10,2,BIRCH_PRESSURE_PLATE,CAKE,DARK_OAK_PLANKS);
        table(p,11,0,-3,2,CARPET.green(),POTTED_FERN,CRAFTING_TABLE);
        table(p,-14,0,-4,2,CARPET.cyan(),FLOWER_POT,DARK_OAK_PLANKS);
        table(p,11,0,4,2,CARPET.red(),POTTED_ALLIUM,DARK_OAK_PLANKS);
        p.post(16,1,11,3,BARREL);
        p.put(16,4,11,LANTERN);
        p.put(9,1,13,JUKEBOX);
        p.put(10,1,13,NOTE_BLOCK);
        for(int u:new int[]{-14,-7,0,7,14})for(int z:new int[]{-12,11}){
            if(z<0 && u==14)continue;
            int lampZ=u==-14 && z<0?z-1:z;
            p.put(u,4,lampZ,LIT);
            p.put(u,3,lampZ,OathholdStreetscape.trapdoorShelf(SPRUCE_TRAPDOOR,SOUTH));
        }
    }

    // The aisle between a bench and its board is a real standing
    // place. The long sides have two independent entrances.
    private static void table(Stonework p,int cx,int y,int z,int half,Block runner,Block end,Block work){
        p.across(cx-half,y+1,z,cx+half,DARK_OAK_PLANKS);
        for(int i=-half;i<=half;i++){
            int x=cx+i;
            if(i==0){
                if(work==DARK_OAK_PLANKS)p.put(x,y+2,z,LANTERN);
                else p.put(x,y+1,z,work);
            }else if(i==-half)p.put(x,y+2,z,work==DARK_OAK_PLANKS?FLOWER_POT:LANTERN);
            else p.put(x,y+2,z,i==half?end:runner);
            if(Math.abs(i)<half)for(int s:SIDES)
                p.stair(x,y+1,z+2*s,SPRUCE_STAIRS,s>0?SOUTH:NORTH);
        }
    }

    // A Table for Six Crews. Each set of laundry still has its
    // own colour. A wet basket can go straight to the mending bench.
    private static void mending(Stonework p){
        p.post(-16,6,-12,9,BEAM);
        p.post(-10,6,-12,9,BEAM);
        p.across(-16,9,-12,-10,SILL);
        Block[] sheets={WALL_BANNER.white(),WALL_BANNER.blue(),WALL_BANNER.white(),
            WALL_BANNER.yellow(),WALL_BANNER.cyan(),WALL_BANNER.white()};
        for(int i=0;i<sheets.length;i++){
            p.put(i-16,9,-11,sheets[i].defaultBlockState().setValue(WallBannerBlock.FACING,SOUTH));
        }
        p.put(-15,6,-12,WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL,3));
        p.put(-14,6,-12,LOOM.defaultBlockState().setValue(LoomBlock.FACING,SOUTH));
        p.put(-13,6,-12,BARREL);
        p.put(-13,7,-12,WOOL.white());
        p.put(-12,6,-12,CRAFTING_TABLE);
        p.put(-11,6,-12,SPRUCE_PLANKS);
        p.put(-11,7,-12,LANTERN);
    }

    private static void writingDesk(Stonework p,int u,int y,int s){
        // The south gallery has a walk across all four window seats.
        // Turn these desks to the side wall and leave that walk open.
        boolean side=y==10 && s>0;
        var desk=side?p.facade(u,y,10,EAST):p.facade(u,y,s*11,s>0?SOUTH:NORTH);
        desk.across(-1,1,3,1,SPRUCE_PLANKS);
        desk.put(1,2,3,LANTERN);
        desk.put(-1,2,3,POTTED_BLUE_ORCHID);
        for(int i=0;i<2;i++)desk.stair(i,1,1,SPRUCE_STAIRS,NORTH);
    }

    private static void bedrooms(Stonework p){
        mending(p);
        // Short writing ledge for the traveller between the first
        // two flights. The near aisle and outside stair stay clear.
        p.along(7,6,2,4,DARK_OAK_PLANKS);
        p.put(7,7,2,POTTED_AZURE_BLUET);
        p.put(7,6,3,BOOKSHELF);
        p.put(7,7,4,LANTERN);
        for(int z=2;z<=4;z++)p.stair(9,6,z,SPRUCE_STAIRS,EAST);
        table(p,-11,5,-7,2,CARPET.yellow(),CAKE,DARK_OAK_PLANKS);
        table(p,1,5,-9,2,CARPET.blue(),FLOWER_POT,CARTOGRAPHY_TABLE);
        table(p,-12,5,2,2,CARPET.red(),POTTED_FERN,DARK_OAK_PLANKS);
        for(int x:new int[]{-13,-1,11}){
            p.box(x-2,6,12,x+4,6,13,DARK_OAK_PLANKS);
            p.put(x-2,7,12,BOOKSHELF);
            p.put(x+1,7,12,LANTERN);
            p.put(x+3,7,12,CRAFTING_TABLE);
            for(int k:new int[]{x-1,x+2}){
                p.post(k,6,8,9,BEAM);
                p.put(k,7,7,LIT);
            }
            p.box(x-1,9,7,x+2,9,9,WOOL.red());
        }
        p.put(15,6,-3,CRAFTING_TABLE);
        p.put(15,7,-3,LANTERN);
        for(int y:new int[]{10,16}){
            for(int s:SIDES){
                int back=14*s;
                for(int x:new int[]{-17,-9,-1,7,15}){
                    if(s<0 && x>=7)continue;
                    p.box(x,y+1,Math.min(back,6*s),x,y+4,Math.max(back,6*s),SPRUCE_PLANKS);
                    p.post(x,y+1,6*s,y+4,BEAM);
                    p.put(x,y+3,5*s,LIT);
                    if(x==15)continue;
                    int u=x+4;
                    writingDesk(p,u,y,s);
                    p.post(x+1,y+1,s*7,y+3,BOOKSHELF);
                    p.put(x+6,y+1,s*8,CRAFTING_TABLE);
                    p.put(x+6,y+2,s*8,LANTERN);
                    p.across(x+2,y+1,6*s,x+5,CARPET.blue());
                }
            }
        }
        p.put(15,11,-15,CRAFTING_TABLE);
        p.put(15,12,-15,LANTERN);
        p.put(16,11,-12,CARTOGRAPHY_TABLE);
        for(int u:new int[]{-15,-11,-7,7,11,15})p.put(u,14,0,LIT);
        table(p,-12,10,-1,2,CARPET.orange(),POTTED_ALLIUM,DARK_OAK_PLANKS);
        table(p,2,16,1,3,CARPET.cyan(),POTTED_BLUE_ORCHID,CARTOGRAPHY_TABLE);
    }

    private static void garden(Stonework p){
        p.box(-19,0,23,20,0,36,GRASS_BLOCK);
        for(int i=-2;i<=2;i++)p.along(i,0,21,36,i%2==0?SPRUCE_PLANKS:STRIPPED_OAK_WOOD);
        for(int s:SIDES){
            for(int x=3;x<=15;x++){
                p.leaf(x*s,1,36,x%3==0?AZALEA_LEAVES:FLOWERING_AZALEA_LEAVES);
                p.put(x*s,1,35,x%2==0?OXEYE_DAISY:RED_TULIP);
            }
            for(int z=24;z<=34;z++){
                p.leaf(s*17,1,z,AZALEA_LEAVES);
                if(z%5==0){
                    p.post(15*s,1,z,5,BEAM);
                    p.put(15*s,6,z,GOLD);
                    p.put(15*s,7,z,LANTERN);
                }
            }
            for(int i=0;i<2;i++){
                int z=25+7*i;
                p.post(3*s,1,z,5,BEAM);
                int start=s<0?-15:3;
                p.across(start,5,z,start+12,SILL);
                for(int j=0;j<=12;j+=3){
                    p.leaf(start+j,6,z,FLOWERING_AZALEA_LEAVES);
                    p.leaf(start+j,5,z+1,AZALEA_LEAVES);
                }
            }
            p.along(15*s,5,24,34,BEAM);
            p.along(3*s,5,24,34,SILL);
            for(int k=3;k<=15;k+=3)p.along(k*s,6,24,33,SPRUCE_FENCE);
            for(int z:new int[]{25,32})p.lamp(s<0?-9:8,4,z,1,false);
        }
        table(p,-9,0,26,3,CARPET.green(),POTTED_ALLIUM,DARK_OAK_PLANKS);
        table(p,-9,0,31,3,CARPET.yellow(),CAKE,DARK_OAK_PLANKS);
        // The two lanes through the east pergola carry real traffic.
        // Four shorter boards leave the central crossing at 28/29.
        for(int z:new int[]{25,30})for(int x:new int[]{8,13}){
            p.along(x,1,z,z+2,DARK_OAK_PLANKS);
            p.put(x,2,z+1,x==8?CARPET.yellow():CARPET.green());
            if(x==13)p.put(x,2,z,z==25?POTTED_FERN:CAKE);
            boolean leaveAisle=x==8?z==25:z==30;
            for(int i=leaveAisle?1:0;i<=2;i++)p.stair(x-2,1,z+i,SPRUCE_STAIRS,WEST);
            for(int i=x==13?1:0;i<=2;i++)p.stair(x+2,1,z+i,SPRUCE_STAIRS,EAST);
        }
    }
}
