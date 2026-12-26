package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.properties.BedPart;

import static dev.wildercord.world.sites.masters.GreatCourt.*;
import static dev.wildercord.world.sites.masters.TempleTiers.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Rooms open onto two timber galleries. All four wings have a public
 * ground floor, a walkable second floor and a stair connecting them. */
final class StudyHalls {
    private final SectSilk s;
    private final String school;
    private final Stonework p;

    private StudyHalls(Stonework p,SectSilk silk,String house){
        this.s=silk;
        this.school=house;
        this.p=p;
    }

    static void draw(Stonework p,SectSilk silk,String house){
        var halls=new StudyHalls(p,silk,house);
        for(int side:SIDES){
            halls.facade(side);
            for(int z:new int[]{-12,12}){
                var local=p.at(60*side,0,z,side>0?EAST:WEST);
                halls.lodge(local,side,z);
            }
        }
    }

    private void lodge(Stonework q,int side,int z){
        for(int deck:new int[]{0,8}){
            Stonework room=q.at(0,deck,0,NORTH);
            room.box(-10,0,-10,10,0,11,BIRCH_PLANKS);
            room.frame(-10,0,-10,10,11,SPRUCE_PLANKS);
            room.frame(-9,0,-9,9,10,STRIPPED_BIRCH_LOG);
            for(int a:SIDES){
                window(room.at(a*10,0,0,a==1?WEST:EAST),10,deck==0,side,z);
                window(room.at(0,0,a*10,a==1?SOUTH:NORTH),10,a==-1,side,z);
            }
            for(int x:new int[]{-9,-5,0,5,9}){
                room.along(x,7,-10,10,WOOD);
                if(Math.abs(x)==5)for(int j:new int[]{-6,0,6}){
                    room.put(x,7,j,s.light());
                    room.lamp(x,6,j,1,false);
                }
            }
            room.across(-9,7,-8,9,s.lacquer());
            room.across(-9,7,8,9,s.lacquer());
            room.box(-2,1,-11,2,4,-9,AIR);
            for(int x:new int[]{-3,3}){
                room.post(x,1,-10,6,s.lacquer());
                room.put(x,5,-11,s.thread());
                room.lamp(x,4,-11,1,false);
            }
        }
        // Warm light in the lattice, ledges and a library balcony.
        q.box(-10,16,-10,10,16,10,DARK_OAK_PLANKS);
        q.frame(-11,15,-11,11,11,WOOD);
        roof(q,0,18,0,12,14,6,s.tile(),s.lacquer(),s.thread());
        gable(q,0,18,-14,7,6,4,s.lacquer(),s.tile(),s.thread());
        for(int i=0;i<8;i++){
            int offset=i-6;
            for(int x=-9;x<=-8;x++){
                if(i>0)q.post(x,1,offset,i,DARK_OAK_PLANKS);
                q.stair(x,i+1,offset,SPRUCE_STAIRS,NORTH);
                q.post(x,i+2,offset,i+5,AIR);
            }
            if(i>0)q.put(-7,i+1,offset,SPRUCE_FENCE);
        }
        q.box(-9,8,-3,-8,8,1,AIR);
        q.box(-9,8,1,-8,8,1,SPRUCE_PLANKS);
        q.along(-7,9,-3,0,SPRUCE_FENCE);
        // First floor activities and staff work rooms above.
        if(side<0 && z<0)beds(q);
        if(side<0 && z>0)classroom(q);
        if(side>0 && z<0)supper(q);
        if(side>0 && z>0)scrolls(q);
        var top=q.at(0,8,0,NORTH);
        if(z>0)highRoom(top,side);
        else beds(top);
        if(side>0 && z>0)scriptureTower(q);
        if(side<0 && z<0)loft(q);
    }

    private void window(Stonework w,int radius,boolean door,int side,int z){
        for(int x=-radius;x<=radius;x++){
            if(door && Math.abs(x)<=1){
                w.post(x,5,0,7,WOOD);
                continue;
            }
            boolean post=Math.abs(x)==2 || x%5==0;
            w.post(x,1,0,7,post?s.lacquer():CALCITE);
            if(post){
                w.put(x,1,0,CHISELED_QUARTZ_BLOCK);
                w.put(x,5,-1,WOOD);
                w.put(x,6,-1,s.thread());
                w.corbel(x,7,-1,SPRUCE_STAIRS,NORTH);
            }else{
                w.post(x,3,0,5,x%2==0?s.glass():DARK_OAK_FENCE);
                w.put(x,2,-1,DARK_OAK_SLAB);
                w.put(x,6,0,SPRUCE_PLANKS);
            }
        }
        w.across(-radius,7,0,radius,WOOD);
    }

    private void beds(Stonework q){
        for(int x=-6;x<=6;x+=4)for(int z=-5;z<=5;z+=5){
            var bed=BED.pick(s.color()).defaultBlockState().setValue(BedBlock.FACING,NORTH);
            q.put(x,1,z+1,bed.setValue(BedBlock.PART,BedPart.FOOT));
            q.put(x,1,z+2,bed.setValue(BedBlock.PART,BedPart.HEAD));
            q.put(x+1,1,z+2,SPRUCE_PLANKS);
            q.put(x+1,2,z+2,LANTERN);
            q.post(x-1,1,z+2,4,STRIPPED_SPRUCE_LOG);
            q.across(x-1,4,z+2,x+1,s.silk());
            q.post(x+1,3,z+2,4,SPRUCE_FENCE);
            q.put(x+1,1,z+1,DARK_OAK_SLAB);
        }
        for(int x=-6;x<=6;x+=3){
            q.put(x,1,9,BARREL);
            q.put(x+1,1,9,BOOKSHELF);
        }
    }

    private void classroom(Stonework q){
        for(int x=-6;x<=6;x+=4)for(int z=-5;z<=5;z+=5){
            q.across(x-1,1,z+1,x+1,SPRUCE_SLAB);
            q.put(x-1,1,z+1,CHISELED_BOOKSHELF);
            q.put(x+1,1,z+1,LECTERN);
            q.put(x,1,z-1,s.rug());
        }
        q.box(-6,1,9,6,6,9,BOOKSHELF);
        q.box(-4,3,8,4,6,8,STRIPPED_SPRUCE_LOG);
        for(int x=-3;x<=3;x++){
            q.post(x,3,7,5,x%2==0?DARK_OAK_TRAPDOOR:BONE_BLOCK);
            q.put(x,6,7,s.lacquer());
        }
        for(int a:SIDES){
            q.put(3*a,1,7,LECTERN);
            q.across(3*a-1,1,6,3*a+1,DARK_OAK_SLAB);
            q.put(3*a,2,6,LANTERN);
        }
    }

    private void supper(Stonework q){
        for(int x=-6;x<=6;x+=4)for(int z=-5;z<=5;z+=5){
            for(int sign:SIDES)q.put(x+sign,1,z+1,SPRUCE_PLANKS);
            q.ledge(x,1,z+1,SPRUCE_SLAB);
            q.put(x,2,z+1,OAK_PRESSURE_PLATE);
            q.put(x-1,2,z+1,FLOWER_POT);
            q.put(x+1,2,z+1,z==0?LANTERN:POTTED_BROWN_MUSHROOM);
            q.put(x,1,z-1,SPRUCE_SLAB);
        }
        q.across(-7,1,9,7,SMOOTH_STONE);
        for(int i=-6;i<=6;i+=3){
            q.put(i,1,9,SMOKER);
            q.put(i,2,9,CAULDRON);
            q.post(i,4,9,7,STONE_BRICKS);
            q.put(i-1,2,9,RED_MUSHROOM_BLOCK);
            q.put(i+1,2,9,DRIED_KELP_BLOCK);
        }
        q.post(9,1,6,3,BARREL);
        q.post(9,1,7,2,HAY_BLOCK);
        q.put(9,1,8,COMPOSTER);
        // Service entrance off the path from the mill.
        q.box(-10,1,7,-9,4,8,AIR);
        q.along(-10,5,6,9,STRIPPED_SPRUCE_LOG);
        q.along(-10,0,7,8,SPRUCE_PLANKS);
        q.put(-10,5,8,s.light());
    }

    private void scrolls(Stonework q){
        for(int u:new int[]{-6,-3,3,6}){
            q.box(u,1,-7,u,5,-3,BOOKSHELF);
            q.box(u,1,3,u,5,7,BOOKSHELF);
            for(int z:new int[]{-7,-3,3,7}){
                q.post(u,1,z,5,STRIPPED_SPRUCE_LOG);
                q.put(u,3,z,CHISELED_BOOKSHELF);
            }
            q.along(u,6,-7,7,DARK_OAK_SLAB);
            q.lamp(u,5,0,1,false);
        }
        q.box(-7,1,9,7,6,9,BOOKSHELF);
        q.put(0,1,5,LECTERN);
        for(int a:SIDES){
            q.along(a,1,-5,6,s.rug());
            q.post(a*2,1,5,2,SPRUCE_PLANKS);
            q.put(a*2,3,5,LANTERN);
        }
    }

    private void highRoom(Stonework q,int side){
        for(int a:SIDES){
            q.post(a*4,1,5,7,s.lacquer());
            q.put(a*4,2,5,s.thread());
            q.along(a*4,1,-6,3,DARK_OAK_SLAB);
            for(int z=-5;z<=2;z+=3){
                q.put(a*3,1,z,s.rug());
                q.put(a*5,1,z,s.rug());
            }
            q.box(a*3-1,1,8,a*3+1,4,9,side<0?BOOKSHELF:CHISELED_BOOKSHELF);
            q.put(a*2,1,3,LECTERN);
        }
        q.box(-1,1,6,1,1,8,DARK_OAK_PLANKS);
        q.put(0,2,7,LECTERN);
        q.along(0,1,-7,5,s.rug());
    }

    private void scriptureTower(Stonework q){
        // A diminishing tower over the library. Its mast is a school tool.
        boolean bells=switch(school){case "echo","thunder","gale","iron"->true; default->false;};
        int count=switch(school){
            case "starlit","hourglass","dawn","hollow" -> 4;
            case "gale","tide","verdant","echo" -> 3;
            default -> 2;
        };
        int cy=21;
        for(int i=0;i<count;i++){
            int radius=8-i;
            tier(q,0,cy,0,radius,radius,7,4,4,s.lacquer(),s.glass(),s.thread(),s.tile());
            for(int j:SIDES)q.box(-radius+1,cy+2,j*(radius-1),radius-1,cy+5,j*(radius-1),s.light());
            cy+=9;
        }
        q.post(0,cy,0,cy+9,WOOD);
        q.post(0,cy+6,0,cy+11,s.thread());
        q.put(0,cy+12,0,s.light());
        for(int i:new int[]{0,3,6})q.frame(-1,cy+i+2,-1,1,1,s.thread());
        if(bells)for(int a:SIDES){
            q.post(8*a,cy-5,-5,cy-1,IRON_CHAIN);
            q.put(8*a,cy-6,-5,s.light());
            q.put(8*a,cy-7,-5,s.thread());
        }
    }

    private void loft(Stonework q){
        // The dormitory has a long lantern loft facing the public road.
        tier(q,0,21,0,7,9,6,4,4,WOOD,s.glass(),s.lacquer(),s.tile());
        q.box(-6,22,-8,6,25,8,s.light());
        if(school.equals("crimson") || school.equals("stone") || school.equals("rime"))
            tier(q,0,29,0,5,6,6,4,5,s.lacquer(),s.glass(),s.thread(),s.tile());
    }

    private void facade(int side){
        var row=p.at(46*side,0,0,side>0?EAST:WEST);
        row.box(-25,0,-4,25,0,3,SPRUCE_PLANKS);
        row.box(-25,8,-3,25,8,4,DARK_OAK_PLANKS);
        row.across(-24,9,-3,24,DARK_OAK_FENCE);
        row.across(-24,7,-4,24,s.lacquer());
        row.across(-24,15,-4,24,s.lacquer());
        for(int i=-24;i<=24;i+=6){
            row.post(i,1,-3,16,s.lacquer());
            row.post(i,1,1,16,WOOD);
            for(int j:new int[]{1,9}){
                row.put(i,j,-3,CHISELED_QUARTZ_BLOCK);
                row.put(i,j+4,-3,s.thread());
                row.put(i,j+5,-4,s.thread());
                row.corbel(i,j+5,-5,SPRUCE_STAIRS,NORTH);
                row.along(i,j+6,-5,3,WOOD);
                row.lamp(i,j+4,-5,1,false);
            }
        }
        for(int x:new int[]{-21,-3,21})s.hanging(row,x,16,-6,10);
        for(int x=-25;x<=25;x++){
            row.put(x,8,-4,s.thread());
            row.stair(x,8,-5,DEEPSLATE_TILE_STAIRS,NORTH);
            row.put(x,9,-4,DEEPSLATE_TILE_SLAB);
        }
        roof(row,0,18,0,28,6,5,s.tile(),WOOD,s.thread());
        gable(row,0,18,-7,10,7,5,s.lacquer(),s.tile(),s.thread());
    }
}
