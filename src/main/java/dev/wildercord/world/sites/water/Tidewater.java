package dev.wildercord.world.sites.water;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.dungeons.Joinery.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Builders of the Second Count. The lost boats are remembered in the rafters. */
final class Tidewater {
    private Tidewater(){}

    private static final Block NAVY=WOOL.blue(), CORAL=WOOL.red();
    private static final Tile BLUE=new Tile(WARPED_PLANKS,WARPED_STAIRS,WARPED_SLAB);

    static void nets(Stonework p){
        // All three nets fly from the same mooring, but only the oldest
        // family gets to put up the long kite on the windward side.
        int index=0;
        for(int[] house:NetweaverVillagePiece.HUTS){
            int x=house[0],z=house[1];
            var h=p.at(x,0,z,NORTH);
            Tile trim=switch(index){case 1->HONEY;case 2->VERDANT;default->RED;};
            saddle(h,0,14,-4,4,4,index==1?BLUE:TILE,trim,MILK);
            for(int s:new int[]{-1,1}){
                h.across(-2,13,s*3,2,STRIPPED_MANGROVE_LOG);
                h.put(0,15,s*3,SHROOMLIGHT);
                h.put(0,15,s*4,STAINED_GLASS.orange());
                h.stair(0,14,s*4,trim.step(),s<0?NORTH:SOUTH);
                h.stair(0,16,s*4,trim.step(),s<0?SOUTH:NORTH);
                h.post(0,19,s*4,20,DARK_OAK_FENCE);
                h.put(0,21,s*4,LIGHTNING_ROD.waxed().exposed());
                for(int d:new int[]{-1,1}){
                    h.put(s*4,14,d*4,trim.solid());
                    h.put(s*4,15,d*4,trim.crown());
                    h.corbel(s*4,13,d*3,trim.step(),s<0?EAST:WEST);
                    h.put(s*3,9,d*3,STRIPPED_MANGROVE_LOG);
                    h.put(s*3,8,d*3,BAMBOO_MOSAIC);
                    h.post(s*2,14,d*3,15,STRIPPED_MANGROVE_LOG);
                    h.put(s*2,10,d*2,CHISELED_TUFF_BRICKS);
                    h.leaf(s*3,10,d*2,MANGROVE_LEAVES);
                }
                for(int i=-1;i<=1;i++)h.put(i,10,s*3,SPRUCE_FENCE);
            }
            if(index==2)h.put(0,10,-3,AIR);
            index++;
        }
        line(p,2,16,2,11,CORAL,WOOL.white());
        line(p,14,16,2,24,NAVY,OCHRE);
        p.post(24,7,2,12,STRIPPED_MANGROVE_LOG);
        p.post(2,7,2,12,STRIPPED_MANGROVE_LOG);
        p.pile(2,6,2,MANGROVE_LOG);
        p.pile(24,6,2,MANGROVE_LOG);
        p.post(11,14,2,24,BAMBOO_BLOCK);
        p.post(14,14,2,16,BAMBOO_BLOCK);
        p.post(20,18,8,22,BAMBOO_BLOCK);
        fish(p,11,27,2,CORAL,WOOL.orange(),true);
        fish(p,20,24,8,NAVY,WOOL.lightBlue(),false);
        p.post(11,25,2,28,SPRUCE_FENCE);
        p.put(11,29,2,LANTERN);
        p.post(20,23,8,24,SPRUCE_FENCE);
        for(int x:new int[]{11,15})for(int z:new int[]{11,15}){
            p.post(x,15,z,16,STRIPPED_MANGROVE_LOG);
            p.put(x,17,z,LANTERN);
        }
        p.frame(11,15,11,15,15,BAMBOO_MOSAIC);
        for(int x=10;x<=16;x++){
            int d=Math.abs(x-13);
            p.along(x,18-d,10,16,x%2==0?NAVY:WOOL.white());
        }
        for(int x:new int[]{3,9,17,23}){
            int z=x<10?2:4;
            p.post(x,7,z,9,STRIPPED_MANGROVE_LOG);
            p.pile(x,6,z,MANGROVE_LOG);
            p.put(x,10,z,CAMPFIRE.defaultBlockState().setValue(net.minecraft.world.level.block.CampfireBlock.LIT,false));
            if(x==3 || x==17){
                p.across(x,8,z,x+6,DARK_OAK_FENCE);
                for(int i=1;i<6;i++)p.put(x+i,i==3?7:8,z,COBWEB);
            }
        }
    }

    private static void fish(Stonework p,int x,int top,int z,Block cloth,Block fin,boolean longTail){
        var ink=new Block[]{MILK,cloth,fin,COAL_BLOCK};
        String[] rows=longTail?new String[]{
            "   22   11"," 01110112 ","03021011  "," 01112111 ","    2   11"
        }:new String[]{"  12 1","03011 "," 011 1"};
        p.panel(x+1,top,z,ink,rows);
        if(longTail){
            p.put(x+5,top-2,z-1,fin);
            p.put(x+5,top-2,z+1,fin);
            p.put(x+1,top-1,z,IRON_BARS);
            p.put(x+1,top-3,z,IRON_BARS);
        }
    }

    static void launch(Stonework p){
        // A hull turned upside down over the slipway. Curved oak strakes
        // run lengthwise. Pale ribs and the lifted keel turn up at the bow.
        int[] rise={7,7,6,6,4,1};
        for(int z=18;z<=27;z++){
            int pitch=z==18?2:z==19||z==27?1:0;
            boolean rib=z==18||z==21||z==24||z==27;
            for(int i=-5;i<=5;i++){
                int r=Math.abs(i),y=16+rise[r]+pitch;
                if(z==20||z==27)p.post(5+i,17,z,y-1,STRIPPED_DARK_OAK_LOG);
                int lower=r<5?16+rise[r+1]+pitch:16;
                p.post(5+i,lower,z,y-1,rib?MILK:DARK_OAK_PLANKS);
                p.put(5+i,y,z,rib?MILK:STRIPPED_SPRUCE_LOG);
                if(i!=0 && r!=2)p.stair(5+i,y+1,z,rib?POLISHED_DIORITE_STAIRS:SPRUCE_STAIRS,i<0?EAST:WEST);
            }
        }
        keel(p,5,24,19,27,STRIPPED_DARK_OAK_LOG);
        p.post(5,25,18,27,STRIPPED_DARK_OAK_LOG);
        p.rib(5,25,18,5,28,16,STRIPPED_DARK_OAK_LOG);
        p.rib(5,28,16,5,27,15,OCHRE);
        for(int z:new int[]{18,27}){
            p.panel(2,23,z,new Block[]{OCHRE,SHROOMLIGHT},
                "  010  ","  0 0  ","   1   "," 00000 ","0  0  0"," 0 0 0 ","  010  ");
        }
        for(int x:new int[]{1,9}){
            p.post(x,16,19,17,STRIPPED_SPRUCE_LOG);
            p.lamp(x,15,19,1,false);
        }
        // The sail is reefed out over the sea rather than over the deck.
        p.pile(1,10,9,SPRUCE_LOG);
        p.post(1,11,9,31,STRIPPED_SPRUCE_LOG);
        p.put(1,32,9,LANTERN);
        keel(p,1,29,3,16,STRIPPED_DARK_OAK_LOG);
        for(int z=4;z<=15;z++){
            int t=Math.abs(10-z);
            int low=20+t/2;
            for(int y=low;y<=28;y++){
                int x=y>26||y<22?1:0;
                p.put(x,y,z,t==6||z==15?MILK:y==low?OCHRE:y==28?MAROON:CORAL);
            }
        }
        p.at(0,0,12,EAST).panel(0,26,0,new Block[]{MILK,OCHRE},
            "  1  "," 000 ","  0  ","0 0 0"," 010 ");
        p.lamp(1,28,3,3,false);
        p.lamp(1,28,16,3,false);
        for(int z:new int[]{4,9,15}){
            p.across(1,12,z,2,HONEY.solid());
            p.across(8,12,z,9,SPRUCE_PLANKS);
            p.pile(9,11,z,SPRUCE_LOG);
            p.put(9,13,z,STRIPPED_SPRUCE_LOG);
            p.put(9,14,z,OCHRE);
            p.put(9,15,z,LANTERN);
            if(z!=9){
                p.pile(1,11,z,SPRUCE_LOG);
                p.put(1,13,z,STRIPPED_SPRUCE_LOG);
                p.put(1,14,z,LANTERN);
            }
        }
    }

    static void kingfisher(Stonework p){
        saddle(p,7,12,7,16,5,VERDANT,TAR,STRIPPED_SPRUCE_LOG);
        for(int z:new int[]{8,15}){
            p.post(7,13,z,14,STAINED_GLASS.yellow());
            p.put(7,13,z==8?9:14,SHROOMLIGHT);
            for(int x:new int[]{5,9})p.post(x,12,z,14,BEAM);
        }
        // A living arbour bridges the landing. The garden remains open to sky.
        for(int x:new int[]{3,15}){
            p.post(x,11,3,14,MANGROVE_LOG);
            p.rib(x,12,3,x+(x==3?3:-3),14,3,MANGROVE_WOOD);
            p.along(x,14,3,7,MANGROVE_WOOD);
            for(int h=7;h<14;h++)p.leaf(x==3?0:18,h,5,h==13?FLOWERING_AZALEA_LEAVES:MANGROVE_LEAVES);
            p.pile(x==3?0:18,6,5,MANGROVE_ROOTS);
            for(int z:new int[]{5,7,11,14}){
                int a=x==3?1:17;
                p.pile(a,6,z,MANGROVE_LOG);
                p.post(a,7,z,8+(z%4),BAMBOO_BLOCK);
                p.put(a,9+z%4,z,STRIPPED_BAMBOO_BLOCK);
                p.leaf(a,10+z%4,z,MANGROVE_LEAVES);
            }
        }
        rail(p,3,14,3,15,STRIPPED_MANGROVE_LOG);
        for(int x=2;x<=16;x++){
            p.leaf(x,15,3,x%4==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
            if(x%3==0)p.leaf(x,14,2,MANGROVE_LEAVES);
            if(x%3==0)p.put(x,13,2,HANGING_ROOTS);
            if(x%3==1)p.lamp(x,13,3,x%2+1,false);
        }
        for(int z=7;z<=16;z++)for(int s:new int[]{-1,1}){
            int x=7+5*s;
            p.leaf(x,13,z,(z+s)%3==0?FLOWERING_AZALEA_LEAVES:MANGROVE_LEAVES);
            if(z%3!=0)p.leaf(x+s,12,z,MANGROVE_LEAVES);
            if(z%3==1)p.put(x+s,11,z,HANGING_ROOTS);
        }
        // A carved bird, full volume through the sternum. At each side
        // overlapping flight feathers cover the orange belly.
        for(int s:new int[]{-1,1}){
            p.rib(7,17,11+s,9,19,11+s,RUSSET);
            p.across(6,17,11+s,8,RUSSET);
        }
        p.box(7,19,10,12,22,12,WOOL.orange());
        p.box(9,18,10,12,19,12,RUSSET);
        p.box(6,21,10,9,24,12,WOOL.cyan());
        p.box(7,25,10,9,25,12,DARK_PRISMARINE);
        p.across(6,25,11,10,DARK_PRISMARINE);
        p.across(7,26,11,9,VERDIGRIS);
        p.box(6,20,10,7,21,12,MILK);
        p.across(0,22,11,6,POLISHED_BLACKSTONE);
        p.across(3,23,11,6,DEEPSLATE_TILE_SLAB);
        p.across(4,21,11,5,BLACKSTONE_SLAB);
        for(int s:new int[]{-1,1}){
            int z=11+s*2;
            p.panel(6,24,z,new Block[]{MILK,WOOL.cyan(),COAL_BLOCK,VERDIGRIS,WOOL.orange(),DARK_PRISMARINE},
                " 111  ","02003 "," 1441 ","  440 ");
            p.panel(9,23,z,new Block[]{VERDIGRIS,WOOL.cyan(),DARK_PRISMARINE,WARPED_PLANKS,MILK},
                "00111     ","1003301   "," 2220331  ","  1100211 ","    220031","       221");
            p.across(11,22,z+s,13,VERDIGRIS);
            p.across(12,21,z+s,15,DARK_PRISMARINE);
            p.across(14,20,z+s,16,WARPED_SLAB);
        }
        p.box(11,20,10,14,21,12,DARK_PRISMARINE);
        p.box(13,19,10,16,20,12,WARPED_PLANKS);
        p.box(15,18,10,18,18,12,VERDIGRIS);
    }

    static void watermill(Stonework p,int hub){
        Tile rust=new Tile(RUSSET,CUT_COPPER_STAIRS.waxed().exposed(),CUT_COPPER_SLAB.waxed().exposed());
        p.box(2,14,1,12,14,8,SPRUCE_PLANKS);
        for(int i=14;i<=17;i++)p.frame(2,i,1,12,8,i==17?BEAM:MILK);
        for(int z:new int[]{1,8}){
            for(int x:new int[]{2,5,9,12})p.post(x,14,z,17,BEAM);
            for(int x:new int[]{4,7,10})p.post(x,15,z,16,STAINED_GLASS.yellow());
            for(int x:new int[]{3,8,11})p.stair(x,16,z,DARK_OAK_STAIRS,x>7?WEST:EAST);
        }
        for(int x:new int[]{2,12}){
            for(int z:new int[]{3,6})p.post(x,14,z,17,BEAM);
            p.box(x,15,4,x,16,5,STAINED_GLASS.orange());
            keel(p,x,17,1,8,BEAM);
        }
        saddle(p,7,18,0,9,6,rust,TAR,MILK);
        for(int z:new int[]{1,8}){
            rail(p,3,19,z,11,BEAM);
            p.post(7,19,z,22,STRIPPED_SPRUCE_LOG);
            for(int x:new int[]{6,8}){
                p.post(x,20,z,21,STAINED_GLASS.orange());
                p.put(x,20,z==1?2:7,SHROOMLIGHT);
            }
        }
        for(int x:new int[]{3,7,11}){
            p.corbel(x,13,0,SPRUCE_STAIRS,NORTH);
            p.put(x,14,0,COMPOSTER);
            p.leaf(x,15,0,FLOWERING_AZALEA_LEAVES);
            p.lamp(x,17,0,1,false);
        }
        // Ladder from the flour store. The loft is set up to dry grain.
        p.box(3,9,5,3,13,5,LADDER.defaultBlockState().setValue(net.minecraft.world.level.block.LadderBlock.FACING,EAST));
        p.put(3,14,5,AIR);
        p.box(10,14,2,11,14,4,HAY_BLOCK);
        p.put(10,15,3,HAY_BLOCK);
        p.put(11,14,6,BARREL);
        p.put(4,14,2,COMPOSTER);
        p.lamp(7,20,4,3,false);
        rail(p,4,21,4,10,BEAM);
        p.post(13,17,6,25,STONE_BRICKS);
        p.put(13,23,6,CHISELED_STONE_BRICKS);
        p.put(13,26,6,CAMPFIRE);
        for(int x=1;x<=13;x++)for(int dy=-6;dy<=5;dy++){
            int dx=x-7,r=dx*dx+dy*dy;
            if(r<20||r>32)continue;
            Block wood=Math.abs(dx)==Math.abs(dy)||dx==0||dy==0?RUSSET:STRIPPED_DARK_OAK_LOG;
            for(int z:new int[]{10,12})p.put(x,hub+dy,z,wood);
            if((x+dy)%2==0)p.put(x,hub+dy,11,STRIPPED_ACACIA_LOG);
        }
        for(int s:new int[]{-1,1}){
            for(int n:new int[]{1,2,3}){
                p.put(7+s*n,hub,12,STRIPPED_SPRUCE_LOG);
                p.put(7,hub+s*n,12,STRIPPED_SPRUCE_LOG);
                p.put(7+s*n,hub+n,12,SPRUCE_PLANKS);
                p.put(7+s*n,hub-n,12,SPRUCE_PLANKS);
            }
        }
        // A full spoke at each quarter. The race drops from the east
        // end to leave the wheel and hub in view on the opposite bank.
        for(int x=7;x<=14;x++){
            p.put(x,hub+6,10,STRIPPED_SPRUCE_LOG);
            p.put(x,hub+6,12,STRIPPED_SPRUCE_LOG);
        }
        p.put(6,hub+6,11,STRIPPED_SPRUCE_LOG);
        for(int s:new int[]{-1,1}){
            p.put(7+s*4,hub,12,STRIPPED_SPRUCE_LOG);
            p.put(7,hub+s*4,12,STRIPPED_SPRUCE_LOG);
        }
        p.put(7,hub,13,RUSSET);
        p.put(7,hub,14,CHISELED_TUFF_BRICKS);
    }

    static void ice(Stonework p){
        // The two horns are asymmetric. Their tips lean over the long
        // sled track between the huts without closing either fishing hole.
        for(int s:new int[]{-1,1}){
            int x=8+s*7;
            p.box(x-1,6,8,x+1,9,11,PACKED_ICE);
            p.box(x-1,9,9,x+1,12,10,BLUE_ICE);
            for(int i=0;i<12;i++){
                int a=x-s*(i*i/19),v=12+i+(s==1?0:1);
                p.put(a,v,9,PACKED_ICE);
                if(i>0)p.across(Math.min(a,x-s*((i-1)*(i-1)/19)),v-1,9,Math.max(a,x-s*((i-1)*(i-1)/19)),PACKED_ICE);
                if(i<9)p.put(a,v,10,BLUE_ICE);
                if(i<7)p.put(a-s,v,9,ICE);
                if(i<6)p.put(a+s,v,9,SNOW_BLOCK);
            }
            p.lamp(x-3*s,19,9,3,true);
            for(int z=2;z<=7;z++)for(int i=0;i<3;i++){
                int y=10+i;
                int u=s<0?1:10;
                Block tile=z==2||z==7?WOOL_STAIRS.white():z==4?WOOL_STAIRS.orange():WOOL_STAIRS.blue();
                p.stair(u+i,y,z,tile,EAST);
                p.stair(u+5-i,y,z,tile,WEST);
            }
        }
        for(int h=0;h<=8;h++){
            int r=3-h/3;
            Block hide=h==2||h==6?OCHRE:h<3?NAVY:WOOL.white();
            for(int i=-r;i<=r;i++){
                int u=Math.abs(i);
                if(u==r && r>1)continue;
                if(h>2 || i!=0)p.put(8+i,7+h,13-r,u==r-1?NAVY:hide);
                p.put(8+i,7+h,13+r,hide);
                p.put(8-r,7+h,13+i,hide);
                p.put(8+r,7+h,13+i,hide);
            }
            for(int s:new int[]{-1,1})for(int t:new int[]{-1,1}){
                int k=r==1?1:r-1;
                p.put(8+k*s,7+h,13+k*t,STRIPPED_SPRUCE_LOG);
            }
        }
        p.put(8,16,13,BAMBOO_BLOCK);
        p.lamp(8,15,13,4,true);
        for(int x:new int[]{6,10})p.rib(8,15,13,x,18,13,SPRUCE_FENCE);
        p.put(7,7,11,SOUL_LANTERN);
        p.put(9,7,11,SOUL_LANTERN);
    }

    static void ribs(Stonework p){
        // Seen from the river, the keel of one great beast runs from
        // pier to pier. A light swings from each of its hanging ribs.
        for(int z=2;z<=32;z++){
            int r=Math.abs(17-z);
            int h=37-r*r/39;
            p.box(16,h-1,z,18,h,z,z%3==0?QUARTZ_BRICKS:MILK);
            p.put(17,h+1,z,z%3==2?BONE_BLOCK:SMOOTH_QUARTZ_SLAB);
            if(z%5!=2)continue;
            int span=z==17?16:14;
            for(int s:new int[]{-1,1}){
                int foot=17+s*span;
                int low=z==17?23:14;
                if(z!=17){
                    // Feet on the outer deck, keeping the mooring and
                    // both five-wide bridges entirely free for the fight.
                    p.box(foot-1,14,z-1,foot+1,16,z+1,PRISMARINE_BRICKS);
                    p.post(foot,16,z,20,BONE_BLOCK);
                    p.put(foot,17,z-s,SEA_LANTERN);
                }
                int radius=Math.abs(foot-17);
                for(int i=0;i<=25;i++){
                    double t=(Math.PI*.5)*i/25;
                    int x=17+s*(int)Math.round(radius*Math.cos(t));
                    int y=low+(int)Math.round((h-low)*Math.sin(t));
                    p.box(x,y,z,x,y+1,z,i<6?DIORITE:BONE_BLOCK);
                    if(i<=17)p.put(x-s,y,z,MILK);
                    if(i>7 && i<21)p.put(x,y,z+1,MILK);
                    if(i==13){
                        p.lamp(x-s,y-1,z,4,true);
                        p.leaf(x,y+1,z+1,MANGROVE_LEAVES);
                    }
                }
                p.rib(17+4*s,h-1,z,17+9*s,h+2,z-2,MILK);
                p.put(17+10*s,h+2,z-2,QUARTZ_SLAB);
            }
        }
        saddle(p,17,19,0,7,6,TILE,VERDANT,STRIPPED_SPRUCE_LOG);
        for(int z:new int[]{1,6}){
            p.put(17,22,z,SEA_LANTERN);
            for(int x:new int[]{14,20})p.post(x,18,z,21,BEAM);
        }
        for(int x:new int[]{12,22})for(int z:new int[]{1,6}){
            p.post(x,14,z,18,STRIPPED_DARK_OAK_LOG);
            p.lamp(x,17,z+1,1,true);
            p.put(x,18,z+1,DARK_OAK_PLANKS);
        }
    }

    static void light(Stonework p){
        for(var dir:net.minecraft.core.Direction.Plane.HORIZONTAL){
            var q=p.at(6,0,6,dir);
            // Toe stones under the gallery. Four independent landings
            // frame the windows but keep the entire lamp walk clear.
            for(int s:new int[]{-1,1}){
                q.post(2*s,7,-4,11,STONE_BRICKS);
                q.post(3*s,7,-3,11,POLISHED_ANDESITE);
                q.stair(2*s,12,-4,STONE_BRICK_STAIRS,NORTH);
                q.stair(3*s,12,-3,POLISHED_DIORITE_STAIRS,NORTH);
                q.put(2*s,10,-4,CHISELED_STONE_BRICKS);
                q.put(2*s,25,-3,QUARTZ_BRICKS);
                q.corbel(2*s,26,-4,QUARTZ_STAIRS,NORTH);
                q.put(2*s,27,-4,SMOOTH_QUARTZ);
                q.put(2*s,28,-4,RUSSET);
                q.put(2*s,29,-4,POLISHED_BLACKSTONE_WALL);
                q.post(2*s,29,-2,32,RUSSET);
                q.post(s,29,-3,31,STAINED_GLASS.yellow());
            }
            q.across(-1,32,-3,1,STRIPPED_DARK_OAK_LOG);
        }
        for(int x:new int[]{2,10}){
            p.pile(x,6,1,COBBLESTONE);
            p.post(x,7,1,10,QUARTZ_BRICKS);
            p.put(x,11,1,CHISELED_QUARTZ_BLOCK);
            p.put(x,12,1,LANTERN);
            p.leaf(x,7,0,AZALEA_LEAVES);
            p.leaf(x+1,7,1,FLOWERING_AZALEA_LEAVES);
        }
        p.across(3,10,1,9,SMOOTH_QUARTZ);
        p.across(4,11,1,8,QUARTZ_BRICKS);
        p.put(6,11,0,OCHRE);
        p.box(4,9,1,4,10,2,QUARTZ_PILLAR);
        p.box(8,9,1,8,10,2,QUARTZ_PILLAR);
        for(int x:new int[]{4,8})p.post(x,7,1,9,QUARTZ_PILLAR);
        octagon(p,6,33,6,5,CUT_COPPER_SLAB.waxed().exposed(),DARK_PRISMARINE);
        for(int i=4;i>0;i--)octagon(p,6,38-i,6,i,CUT_COPPER_SLAB.waxed().oxidized(),VERDIGRIS);
        p.post(6,38,6,39,CHISELED_TUFF_BRICKS);
        p.put(6,40,6,RUSSET);
        p.put(6,41,6,LIGHTNING_ROD.waxed().unaffected());
    }

    static void kippers(Stonework p){
        for(int x:new int[]{3,11}){
            for(int z:new int[]{5,6,8,9})p.post(x,11,z,12,MANGROVE_PLANKS);
            for(int z:new int[]{5,9,12}){
                int out=x==3?1:13;
                p.pile(out,9,z,SPRUCE_LOG);
                p.post(out,10,z,13,STRIPPED_SPRUCE_LOG);
                p.put(out,11,z,STRIPPED_BAMBOO_BLOCK);
                p.put(out,14,z,BEAM);
            }
            for(int z=3;z<=12;z++){
                boolean left=x==3;
                p.stair(left?0:14,13,z,z%3==0?WOOL_STAIRS.white():WOOL_STAIRS.blue(),left?EAST:WEST);
                p.stair(left?1:13,14,z,z%3==0?WOOL_STAIRS.white():WOOL_STAIRS.blue(),left?EAST:WEST);
                if(z%3!=0){
                    p.put(left?1:13,13,z,IRON_CHAIN);
                    p.put(left?1:13,12,z,z%2==0?MAROON:WOOL.orange());
                    p.put(left?1:13,11,z,MANGROVE_FENCE);
                }
            }
        }
        for(int y=15;y<=16;y++)p.frame(3,y,4,11,10,MANGROVE_PLANKS);
        p.frame(3,17,4,11,10,BEAM);
        for(int x:new int[]{3,11})for(int z:new int[]{4,10}){
            p.post(x,14,z,17,STRIPPED_DARK_OAK_LOG);
            p.lamp(x,13,z-1,2,false);
        }
        saddle(p,7,17,3,11,5,TILE,PEARL,MANGROVE_PLANKS);
        p.panel(3,19,3,new Block[]{BIRCH_PLANKS,MILK,POLISHED_BLACKSTONE},
            " 0  00   "," 10011110"," 00111211"," 10011110"," 0  00   ");
        p.across(4,14,3,10,BIRCH_PLANKS);
        for(int x:new int[]{5,9})p.post(x,16,10,17,STAINED_GLASS.yellow());
        for(int x:new int[]{5,9}){
            int top=x==5?25:23;
            p.box(x,15,12,x+1,top-2,13,STONE_BRICKS);
            for(int y=17;y<top-2;y+=4)p.frame(x,y,12,x+1,13,POLISHED_ANDESITE);
            p.box(x,top-1,12,x+1,top-1,13,CHISELED_STONE_BRICKS);
            p.put(x,top-1,13,HAY_BLOCK);
            p.put(x,top,13,CAMPFIRE.defaultBlockState().setValue(net.minecraft.world.level.block.CampfireBlock.SIGNAL_FIRE,true));
            p.put(x+1,top,12,STONE_BRICK_SLAB);
        }
    }

    static void chapel(Stonework p,int top){
        // Nothing crosses the low channel to the dry room. The first
        // cut of the trident points a swimmer straight down to it.
        for(int s:new int[]{-1,1}){
            int x=8+6*s;
            p.box(x-1,3,8,x+1,4,14,PRISMARINE_BRICKS);
            for(int z:new int[]{7,14}){
                p.box(x-1,4,z,x+1,5,z+1,DARK_PRISMARINE);
                p.post(x,5,z,11,QUARTZ_PILLAR);
                p.post(x+s,6,z+1,9,PRISMARINE_BRICKS);
                p.put(x,9,z-1,SEA_LANTERN);
                p.put(x,10,z-1,CHISELED_QUARTZ_BLOCK);
                octagon(p,x,11,z,1,SMOOTH_QUARTZ,QUARTZ_BRICKS);
                p.put(x,12,z,SEA_LANTERN);
                p.post(x,13,z,14,VERDIGRIS);
                p.put(x,15,z,LIGHTNING_ROD.waxed().exposed());
            }
            p.along(x,10,7,14,SMOOTH_QUARTZ);
            p.along(x,11,8,13,PRISMARINE_BRICK_SLAB);
            p.along(x,6,7,14,PRISMARINE_BRICKS);
            p.box(x,7,9,x,9,13,STAINED_GLASS.cyan());
            for(int z=9;z<=13;z+=2)p.put(x,8,z,SEA_LANTERN);
            x=8+3*s;
            p.post(x,4,6,10,QUARTZ_PILLAR);
            p.put(x,4,6,CHISELED_QUARTZ_BLOCK);
            p.put(x,7,6,SEA_LANTERN);
            p.put(x,11,6,SMOOTH_QUARTZ);
            p.put(x-s,11,6,SMOOTH_QUARTZ);
            p.put(x-s,12,6,SMOOTH_QUARTZ);
            p.put(x-2*s,12,6,SMOOTH_QUARTZ);
            p.put(x-2*s,13,6,CHISELED_QUARTZ_BLOCK);
        }
        p.put(8,13,6,SEA_LANTERN);
        for(int i=0;i<4;i++){
            int r=4-i;
            p.box(8-r,11+i,7,8+r,11+i,14,PRISMARINE_BRICKS);
            p.along(8-r,11+i,7,14,VERDIGRIS);
            p.along(8+r,11+i,7,14,VERDIGRIS);
            if(i<3)p.put(8,11+i,7,STAINED_GLASS.cyan());
        }
        p.along(8,15,7,14,DARK_PRISMARINE);
        p.put(8,15,11,SEA_LANTERN);
        p.post(8,10,6,12,IRON_CHAIN);
        p.put(8,9,6,OCHRE);
        p.across(7,8,6,9,RUSSET);
        p.put(8,8,6,SHROOMLIGHT);
        p.put(8,7,6,OCHRE);
        if(top<18)return;
        p.post(8,16,9,top,OCHRE);
        int cross=Math.max(top-4,16);
        p.across(6,cross,9,10,OCHRE);
        for(int x:new int[]{6,10}){
            p.post(x,cross,9,top-2,OCHRE);
            p.put(x,top-1,9,LIGHTNING_ROD.waxed().unaffected());
        }
        p.put(8,top,9,LIGHTNING_ROD.waxed().unaffected());
    }

    static void shell(Stonework p){
        // A chambered ammonite. For each angle stop at the outer coil,
        // then step inward a turn at a time. The outer lip hangs close
        // to the entry. The air shaft at x13 z13 and pools stay open.
        Block tangerine=DYED_TERRACOTTA.orange();
        for(int x=2;x<=24;x++)for(int y=10;y<=29;y++){
            int dx=x-13,dy=y-20;
            double angle=Math.atan2(dy,dx)+Math.PI;
            double radial=Math.hypot(dx,dy);
            double pitch=5.4;
            double outer=6.75+angle*pitch/(Math.PI*2);
            if(radial>outer || (y<15 && x>=10 && x<=16))continue;
            double turn=outer-radial;
            double distance=turn%pitch;
            int chamber=(int)Math.floor(angle*1.575);
            double crown=Math.sin(distance*Math.PI/pitch);
            int front=6-(int)Math.round(2.8*crown)+(int)(radial/7);
            int back=10-(int)Math.max(0,radial-8);
            Block enamel=chamber%2==0?MILK:SMOOTH_SANDSTONE;
            if(distance<=1.45 || distance>4.86)enamel=tangerine;
            if(distance>1.45 && distance<2.5)enamel=RUSSET;
            if(radial<1.22)enamel=SHROOMLIGHT;
            p.along(x,y,front,Math.max(front,back),enamel);
            if(distance>2.5 && distance<4.86)p.put(x,y,front-1,SMOOTH_QUARTZ);
        }
        for(int s:new int[]{-1,1}){
            int x=13+4*s;
            p.pile(x,5,2,PRISMARINE);
            p.post(x,6,2,11,QUARTZ_PILLAR);
            p.put(x,11,2,CHISELED_QUARTZ_BLOCK);
            p.put(x,12,2,PRISMARINE_BRICKS);
            p.rib(x,12,2,x-s*2,14,3,QUARTZ_BRICKS);
            p.rib(x,12,2,x+s*3,11,4,SMOOTH_QUARTZ);
            p.put(x+s,12,3,SMOOTH_QUARTZ);
            p.lamp(x+s,11,3,3,true);
            p.corbel(x,11,1,QUARTZ_STAIRS,NORTH);
            p.put(x,11,3,SMOOTH_QUARTZ);
            for(int i=0;i<3;i++){
                int a=13+s*(9+i),z=6+i*3,h=13+(s>0?2:0)+i*2;
                p.pile(a,6,z,TUFF);
                p.post(a,7,z,h-2,i==2?MOSSY_COBBLESTONE:PRISMARINE);
                Block polyps=i==0?WOOL.red():i==1?WOOL.pink():PURPUR_BLOCK;
                p.post(a,h-1,z,h+2,polyps);
                p.rib(a,h,z,a-s*2,h+2,z-1,polyps);
                p.rib(a,h,z,a+s*2,h+1,z,polyps);
                p.put(a+s*2,h+2,z,polyps);
                p.put(a-s*2,h+3,z-1,polyps);
                p.leaf(a,h-2,z-1,FLOWERING_AZALEA_LEAVES);
            }
        }
        for(int x=10;x<=16;x++){
            p.put(x,14,3,SMOOTH_QUARTZ);
            p.put(x,15,3,QUARTZ_BRICKS);
        }
        p.lamp(13,13,3,2,false);
    }
}
