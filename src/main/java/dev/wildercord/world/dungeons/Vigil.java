package dev.wildercord.world.dungeons;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.dungeons.Joinery.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Four places to lay down a blade. The socket and the keeper's gates own the rewards. */
final class Vigil {
    private Vigil(){}

    private static final Block NIGHT=POLISHED_BLACKSTONE;
    private static final Block HILT=CHISELED_POLISHED_BLACKSTONE;
    private static final Block FULLER=POLISHED_DEEPSLATE;
    private static final Block EDGE=POLISHED_ANDESITE;
    private static final Block FROST=POLISHED_DIORITE;
    private static final Block BRASS=HONEYCOMB_BLOCK;
    private static final Block ROSE=CUT_COPPER.waxed().unaffected();
    private static final Block GLOW=OCHRE_FROGLIGHT;
    private static final Block GLASS=STAINED_GLASS.purple();
    private static final Block CLOTH=WOOL.purple();
    private static final Block HUE=DYED_TERRACOTTA.purple();
    private static final Block BONE=BONE_BLOCK;
    private static final Block ROCK=MOSSY_STONE_BRICKS;
    private static final Block ASH=CRACKED_STONE_BRICKS;
    private static final Block HELM=STONE_BRICKS;
    private static final Block RUST=DYED_TERRACOTTA.orange();

    static void monolith(Stonework p,int kind){
        // The steel in relief is behind the real draw. The last three
        // blocks around the socket remain clear for hands and spectators.
        int z=14;
        for(int a=-4;a<=4;a++)for(int b=-1;b<=2;b++){
            int r=a*a+2*b*b;
            if(r>16)continue;
            int x=9+a;
            p.pile(x,-1,z+b,COBBLESTONE);
            p.post(x,0,z+b,r<4?3:r<9?2:1,r<4?HILT:(r%4==0?ROCK:ASH));
            if(r>=8 && a%2!=0)p.put(x,2,z+b,MOSS_CARPET);
        }
        // Sweep the great blade backwards into the wind. A sharp edge,
        // deep violet groove and run of casting pins make the hand guard
        // legible from the approach.
        for(int y=2;y<=17;y++){
            int x=7+(y+1)/5;
            p.across(x-1,y,z,x+1,NIGHT);
            p.across(x-1,y,z-1,x+1,NIGHT);
            p.put(x,y,z-1,y%4==0?AMETHYST_BLOCK:HUE);
            p.put(x,y,z+1,y%4==0?AMETHYST_BLOCK:FULLER);
            p.put(x-1,y,z-1,y%5==4?FROST:EDGE);
            p.put(x+1,y,z-1,y%3==0?HILT:FULLER);
            if(y%5==0)p.put(x,y,z-1,PEARLESCENT_FROGLIGHT);
            p.put(x+1,y,z,EDGE);
            if(y%3==0)p.put(x-1,y,z,ROCK);
        }
        for(int s:new int[]{-1,1}){
            for(int d=1;d<=5;d++){
                int x=10+d*s,h=17-(s*d+5)/5;
                p.post(x,h,z,h+1,NIGHT);
                p.put(x,h,z-1,d%2==0?ROSE:BRASS);
                p.put(x,h+1,z,BRASS);
                if(d>=4)p.put(x,h-1,z,ROSE);
                if(d==5)p.put(x,h-2,z,GLOW);
            }
            p.post(10+s,16,z-1,18,BRASS);
            p.put(10+s,17,z-2,ROSE);
        }
        p.post(10,15,z-1,19,ROSE);
        p.put(10,17,z-1,PEARLESCENT_FROGLIGHT);
        p.put(10,17,z-2,GLASS);
        p.put(10,16,z-2,BRASS);
        p.put(10,18,z-2,BRASS);
        for(int h=18;h<=24;h++){
            int x=10+(h-18)/4;
            p.put(x,h,z,h%3==0?HILT:NIGHT);
            p.put(x,h,z-1,h%2==0?BEAM:NIGHT);
        }
        p.put(10,22,z,BRASS);
        octagon(p,11,25,z,1,BRASS,NIGHT);
        p.put(11,25,z-1,AMETHYST_BLOCK);
        p.put(11,26,z,GLOW);
        p.put(11,27,z,LIGHTNING_ROD.waxed().exposed());
        Block fabric=kind==0?CLOTH:kind==1?WOOL.blue():WOOL.magenta();
        for(int i=1;i<=7;i++){
            int x=11+i,h=24-i/3,w=z+(i>=3 && i<6?1:0);
            p.put(x,h,w,fabric);
            if(i==3 || i==6)p.put(x,h,z+(w==z?1:0),fabric);
            int low=23-i+(i>4?1:0);
            p.post(x,low,z+1,Math.max(low,22-i/2),i%3!=0?fabric:HUE);
            if(i==3 || i==4)p.put(x,low+1,z,BRASS);
            if(i<6){
                p.post(x,low+1,w,h-1,fabric);
                p.put(x,low+2,w,i==2 || i==3?BRASS:HUE);
            }
            p.put(x,low,z+2,WOOL_SLAB.purple());
            if(i>1)p.put(x,h+1,w,fabric);
        }
        for(int s:new int[]{-1,1}){
            int x=9+6*s;
            p.post(x,4,9,6,ROCK);
            p.put(x,5,9,CHISELED_STONE_BRICKS);
            p.put(x,7,9,MOSSY_STONE_BRICK_SLAB);
            p.lamp(x-s,5,9,1,true);
            p.put(x-s,6,9,HELM);
            p.pile(x,-1,12,COBBLESTONE);
            p.post(x,0,12,s==1?6:4,ASH);
            if(s==1)p.along(x,7,9,12,HELM);
            p.put(x,3,12,CHISELED_STONE_BRICKS);
            p.put(x-s,1,12,FLOWERING_AZALEA);
            flowers(p,x,8,1);
            p.put(9+s*2,3,2,HILT);
            p.put(9+s*2,4,2,ROSE);
            p.put(9+s*2,2,2,GLOW);
            p.put(9+s*2,1,2,ROCK);
            for(int h=0;h<=4;h++)p.put(9+4*s,0,7+h,h%2==0?ROCK:EDGE);
        }
        for(int i=0;i<2;i++){
            int x=i==0?4:14;
            p.post(x,0,14,3,ROCK);
            p.put(x,4,14,EDGE);
            p.put(x,5,14,MOSS_BLOCK);
            p.leaf(x,5,13,AZALEA_LEAVES);
            p.put(x,6,14,ALLIUM);
            p.put(x,1,6,MOSS_BLOCK);
            p.put(x,2,6,FLOWERING_AZALEA);
            flowers(p,x,5,1);
            flowers(p,x,11,1);
            flowers(p,x,15,1);
            for(int k=1;k<6;k++){
                int u=i==0?k:18-k;
                int v=15-k%3;
                p.pile(u,-1,v,MOSSY_COBBLESTONE);
                p.put(u,0,v,MOSS_BLOCK);
                if(k%2==0)p.put(u,1,v,LILY_OF_THE_VALLEY);
                if(k==2)p.post(u,1,v-2,4,ROCK);
            }
        }
        p.put(9,4,2,AMETHYST_BLOCK);
        p.across(8,5,3,10,EDGE);
        p.put(9,6,3,HILT);
    }

    private static void flowers(Stonework p,int x,int z,int y){
        for(int a=-1;a<=1;a++){
            p.pile(x+a,y-2,z,DIRT);
            p.put(x+a,y-1,z,GRASS_BLOCK);
            p.put(x+a,y,z,a==0?POPPY:a==-1?OXEYE_DAISY:ALLIUM);
        }
    }

    static void standard(Stonework p,int kind){
        // One knee on the common plinth. The other foot and the heel of
        // the staff rest either side of the track, clear of the supply box.
        for(int x=9;x<=22;x++)for(int z=19;z<=26;z++){
            int dx=x-15,dz=z-22;
            if(dx*dx+dz*dz>47)continue;
            p.pile(x,-1,z,COBBLESTONE);
            p.put(x,0,z,ROCK);
            p.put(x,1,z,(x+z)%5==1?MOSS_BLOCK:ASH);
            if(x<13 || x>17)p.put(x,2,z,(x+z)%4==0?MOSSY_STONE_BRICK_SLAB:STONE_BRICK_SLAB);
        }
        p.box(12,2,19,15,5,25,HELM);
        p.box(12,3,18,14,5,20,EDGE);
        p.box(12,3,20,15,7,23,HELM);
        p.box(17,2,20,20,8,22,HELM);
        p.box(17,2,19,20,3,19,FULLER);
        p.box(17,6,19,20,9,23,EDGE);
        p.box(13,6,21,19,9,25,FULLER);
        for(int y=8;y<=16;y++){
            int z=23-(y-8)/3,span=y>=12?4:3;
            p.box(16-span,y,z-2,16+span,y,z+2,y==9?FULLER:(y==11?ASH:HELM));
            p.across(16-span,y,z-2,16+span,y==10?HILT:y>=15?FULLER:EDGE);
            p.put(16,y,z-3,y%3==0?ROCK:FULLER);
        }
        for(int side:new int[]{-1,1}){
            int x=16+side*5;
            for(int h=0;h<=4;h++){
                p.box(x-1,13+h,19,x+1,13+h,23,h%2==0?EDGE:HELM);
                p.across(x-1,13+h,18,x+1,h%2==0?HELM:FULLER);
            }
            p.put(x,18,21,ROCK);
            p.put(x,18,22,AZALEA_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT,true));
            p.put(x+side,14,18,ROCK);
        }
        // A bowed sallet with a single continuous, dark visor.
        p.box(13,16,17,17,20,22,HELM);
        p.box(13,17,16,17,20,19,EDGE);
        p.box(14,21,17,16,21,21,ASH);
        p.across(13,18,16,17,NIGHT);
        p.across(13,19,16,17,FULLER);
        p.post(15,16,15,20,EDGE);
        p.across(14,16,16,16,FULLER);
        p.post(15,20,16,21,HELM);
        p.put(15,22,18,ROCK);
        p.put(15,22,19,MOSS_BLOCK);
        for(int x:new int[]{14,16})p.put(x,17,16,DEEPSLATE_BRICK_WALL);
        p.put(13,18,17,ROCK);
        // The right hand droops over the raised knee, the left closes on the staff.
        p.box(20,10,18,22,14,20,HELM);
        p.box(19,9,17,21,11,19,EDGE);
        p.rib(20,10,18,17,10,17,FULLER);
        p.rib(20,10,19,17,10,18,HELM);
        p.across(17,9,17,19,EDGE);
        p.post(17,8,17,9,HELM);
        p.box(9,12,18,11,14,20,HELM);
        p.box(8,12,17,10,14,19,EDGE);
        p.post(8,12,17,18,HELM);
        p.post(9,12,17,18,FULLER);
        p.box(7,17,15,9,19,17,ASH);
        p.across(7,18,15,9,EDGE);

        // Rain-black cloak. Buds grow in the folds that reach the ground.
        for(int h=0;h<=12;h++){
            int z=23+h/2;
            int width=3+h/4;
            for(int a=-width;a<=width;a++){
                int y=15-h,w=z+Math.floorMod(a,2);
                p.post(16+a,y-1,w,y+1,a%3==1?ROCK:FULLER);
                if(h>=8 && (h+a)%4==0)p.leaf(16+a,y+2,w,AZALEA_LEAVES);
                if(h==12){
                    p.pile(16+a,y-2,w,ROCK);
                    p.put(16+a,1,w,ROCK);
                }
            }
        }
        p.pile(8,-1,16,COBBLESTONE);
        p.post(8,0,16,2,ROCK);
        p.post(8,3,16,29,BEAM);
        for(int h=4;h<=29;h+=4)p.put(8,h,16,FULLER);
        p.put(8,29,16,BRASS);
        p.put(8,30,16,GLOW);
        p.put(8,31,16,LIGHTNING_ROD.waxed().exposed());
        rail(p,0,27,16,8,STRIPPED_DARK_OAK_LOG);
        Block banner=kind==0?WOOL.red():kind==1?WOOL.green():WOOL.blue();
        for(int x=1;x<=7;x++){
            int z=x<=3?15:16;
            int bottom=x==4?13:x==2 || x==6?16:18;
            p.post(x,bottom,z,26,x==1 || x==7?MAROON:banner);
            if(x<=3)p.put(x,26,16,banner);
            if(x>=2 && x<=6)p.put(x,22,z,BRASS);
            if(x==4)p.post(x,19,z,25,BRASS);
            if(x==3 || x==5)p.put(x,21,z,BRASS);
        }
        p.put(4,22,16,GLOW);
        for(int s:new int[]{-1,1}){
            int x=15+s*11;
            p.pile(x,-1,21,COBBLESTONE);
            p.post(x,0,21,s<0?10:13,ROCK);
            p.put(x,5,21,EDGE);
            p.put(x,6,21,CHISELED_STONE_BRICKS);
            if(s>0){
                p.along(x,13,21,25,ROCK);
                p.corbel(x,12,22,STONE_BRICK_STAIRS,SOUTH);
                p.post(x,11,25,13,ASH);
                p.put(x,14,22,MOSS_BLOCK);
            }
            flowers(p,15+5*s,15,1);
            flowers(p,15+9*s,19,1);
        }
    }

    static void fox(Stonework p){
        // Recurring, warm lights at the verge lead to a visibly smaller
        // pair of eyes beneath the eaves. The unguarded mimic position
        // at (8,2) and the two coffer positions have the same approach.
        for(int s:new int[]{-1,1}){
            int x=5+s*4;
            for(int z:new int[]{5,9}){
                p.pile(x,-1,z,COBBLESTONE);
                p.post(x,0,z,1,HELM);
                p.post(x,2,z,7,STRIPPED_MANGROVE_LOG);
                p.put(x,2,z,BEAM);
                p.put(x,6,z,BRASS);
                p.along(x,7,4,10,BEAM);
            }
            int u=5+s*5;
            for(int z:new int[]{3,7}){
                p.pile(u,-1,z,DIRT);
                p.put(u,0,z,GRASS_BLOCK);
                p.post(u,1,z,z==3?6:9,MOSS_BLOCK);
                p.put(u,2,z,STRIPPED_DARK_OAK_LOG);
                p.leaf(u,z==3?7:10,z,FLOWERING_AZALEA_LEAVES);
                p.leaf(u,z==3?6:8,z-1,AZALEA_LEAVES);
                p.put(u,z==3?5:7,z-1,SHROOMLIGHT);
                p.put(u,z==3?4:6,z-1,CUT_COPPER_SLAB.waxed().exposed());
            }
            p.box(5+s*3,1,6,5+s*3,4,9,RED.solid());
            p.post(5+s*3,3,8,5,GLOW);
            p.post(5+s*3,3,7,5,STAINED_GLASS.orange());
            p.put(5+s*3,6,5,ROSE);
            p.post(5+s*2,1,5,5,STRIPPED_MANGROVE_LOG);
            p.put(5+s*2,2,5,BEAM);
            p.put(5+s*2,5,5,BRASS);
            p.put(5+s*2,5,4,GLOW);
            p.post(5+s*2,1,1,3,RED.solid());
            p.put(5+s*2,4,1,BRASS);
            p.put(5+s*2,5,1,BEAM);
            p.put(5+s*2,6,1,DEEPSLATE_TILE_SLAB);
            // Little white guardians at either side of the offering track.
            p.post(5+s*3,0,3,1,EDGE);
            p.put(5+s*3,2,3,QUARTZ_BLOCK);
            p.put(5+s*3,3,3,WOOL.red());
            p.put(5+s*3,4,3,MILK);
            p.stair(5+s*3,5,3,QUARTZ_STAIRS,s>0?EAST:WEST);
            p.put(5+s*3,4,2,POLISHED_BLACKSTONE_BUTTON.defaultBlockState()
                .setValue(net.minecraft.world.level.block.ButtonBlock.FACING,SOUTH));
            p.put(x,2,3,MILK);
            p.put(x,3,3,QUARTZ_SLAB);
        }
        p.across(4,4,1,6,RED.solid());
        p.across(4,5,1,6,DEEPSLATE_TILE_SLAB);
        p.across(4,6,1,6,AIR);
        p.put(5,4,1,GLOW);
        p.across(2,6,5,8,RED.solid());
        p.across(3,5,5,7,BEAM);
        p.box(3,4,9,7,8,9,RED.solid());
        p.across(3,6,9,7,BEAM);
        p.put(5,5,9,GLOW);
        for(int i=0;i<=5;i++){
            int r=5-i,h=i<2?7:6+i;
            for(int s:new int[]{-1,1}){
                int x=5+r*s;
                p.box(x,h-1,4,x,h,10,DEEPSLATE_TILES);
                p.put(x,h-1,4,RED.solid());
                if(r>0)p.stair(x,h,4,DEEPSLATE_TILE_STAIRS,s<0?EAST:WEST);
                if(i<2)p.corbel(x,h-1,3,DEEPSLATE_TILE_STAIRS,NORTH);
                if(r==5)p.put(x,h,3,BRASS);
            }
            if(r>1)p.across(6-r,h-1,5,4+r,STRIPPED_MANGROVE_LOG);
        }
        p.along(5,12,4,10,FULLER);
        p.put(5,13,4,BRASS);
        p.put(5,14,4,LIGHTNING_ROD.waxed().unaffected());
        for(int s:new int[]{-1,1}){
            int x=5+s*3;
            for(int j=0;j<=3;j++){
                int u=5+s*(j+1),h=12+j;
                p.box(u,8,5,u,h,7,RED.solid());
                p.post(u,9,5,h-1,RUST);
                p.put(u,h,5,RUST);
                p.put(u,h,6,BEAM);
                if(j>0 && j<3)p.post(u,10,5,h-1,j==1?WOOL.pink():MILK);
            }
            p.post(x+s,15,6,16,RED.solid());
            p.put(x+s,17,6,BRASS);
            p.put(x+s,18,6,LIGHTNING_ROD.waxed().exposed());
            p.post(x,9,4,10,BEAM);
            p.put(x,10,4,GLOW);
            p.put(x-s,10,4,NIGHT);
            p.put(x-s,11,4,BEAM);
        }
    }

    static void crossed(Stonework p){
        // Surface. Two half-arches bend around the marker. The descending
        // cut remains five wide and the reliquary below remains warded.
        for(int s:new int[]{-1,1}){
            int x=20+6*s;
            p.box(x-1,12,1,x+1,19,3,FULLER);
            p.frame(x-1,13,1,x+1,3,HILT);
            p.frame(x-1,17,1,x+1,3,EDGE);
            p.post(x,15,1,18,CHISELED_STONE_BRICKS);
            p.put(x,16,0,PEARLESCENT_FROGLIGHT);
            p.post(x+2*s,13,3,18,ROCK);
            p.post(x,20,2,23,DEEPSLATE_TILES);
            p.put(x,22,1,AMETHYST_BLOCK);
            p.put(x,24,2,PEARLESCENT_FROGLIGHT);
            p.put(x,25,2,DEEPSLATE_BRICK_WALL);
            p.rib(20+s*7,18,1,20+s,22,1,FULLER);
            p.rib(20+s*6,18,2,20+s,21,2,HELM);
            p.rib(20+s*4,18,1,20+s,20,1,AMETHYST_BLOCK);
            p.put(20+s*3,17,0,BRASS);
            p.post(20+s*2,15,0,17,HILT);

            for(int d=6;d<=15;d++){
                int u=20+s*d,h=25-(d-7)*(d-7)/7;
                if(d==6 || d==11 || d==15){
                    p.pile(u,11,13,STONE_BRICKS);
                    p.post(u,12,13,h,DEEPSLATE_BRICKS);
                    p.put(u,h,13,CHISELED_DEEPSLATE);
                    p.put(u,h+1,13,DEEPSLATE_BRICK_WALL);
                    p.put(u,h+2,13,SOUL_LANTERN);
                }
                if(d<14){
                    p.put(u,h-1,13,FULLER);
                    p.put(u,h-2,13,HELM);
                    p.post(u,h-3-(d-6)%3,12,h-1,d==8?HUE:CLOTH);
                    if(d==8)p.put(u,h-3,12,BRASS);
                }
            }
            p.rib(20+6*s,23,13,20+4*s,25,15,FULLER);
            p.put(20+5*s,24,13,AMETHYST_BLOCK);
            p.rib(20+s*2,18,16,20+s*5,23,16,NIGHT);
            p.rib(20+s*2,18,15,20+s*5,23,15,EDGE);
            p.put(20+s*2,22,15,BRASS);

            // Two knife-edge figures flank the crypt. All decoration on
            // the fighting side of the room stays beyond the duel lanes.
            mourner(p,20+11*s,44);
            for(int z=26;z<=44;z++){
                int w=20+s*15;
                p.put(w,6,z,FULLER);
                p.put(w,8,z,DEEPSLATE_TILES);
                if(z%4==0){
                    p.put(w,7,z,PEARLESCENT_FROGLIGHT);
                    p.put(w-s,7,z,GLASS);
                    p.put(w-s*2,8,z,AMETHYST_BLOCK);
                    p.corbel(w-s*2,7,z,PURPUR_STAIRS,s>0?EAST:WEST);
                }
                if(z%8==2){
                    p.post(w-s*2,3,z,7,HUE);
                    p.post(w-s*3,4,z,7,CLOTH);
                    p.put(w-s*2,6,z-1,BRASS);
                }
            }
            int tip=20+5*s,grip=20-s*5;
            p.rib(grip,8,44,tip,3,44,MILK);
            p.rib(grip,8,45,tip,3,45,PEARLESCENT_FROGLIGHT);
            p.rib(grip-s,9,44,grip,8,44,NIGHT);
            p.rib(grip-2*s,7,44,grip+s,9,44,EDGE);
            p.put(grip,8,43,AMETHYST_BLOCK);
            p.put(grip-2*s,9,44,CHISELED_POLISHED_BLACKSTONE);
            p.put(tip,2,44,AMETHYST_BLOCK);
            p.put(tip,1,44,HILT);
            p.put(tip+s,1,44,PEARLESCENT_FROGLIGHT);
            p.put(tip+s,2,44,STAINED_GLASS.magenta());
            for(int z=28;z<=44;z+=4){
                p.put(20+s*8,0,z,PEARLESCENT_FROGLIGHT);
                p.put(20+s*7,0,z,FULLER);
            }
        }
        // The viewer first sees the hilt on the skyline, then walks
        // down the length of the blade toward the first intent gate.
        for(int d=-4;d<=4;d++){
            int x=20+d,high=19-(d*d)/4;
            p.post(x,5,15,high,FULLER);
            p.post(x,high,15,high+1,HELM);
            if(Math.abs(d)>=3)p.post(x,5,14,high,HILT);
        }
        for(int y=5;y<=22;y++){
            int w=y<7?0:1;
            p.across(20-w,y,15,20+w,EDGE);
            p.put(20,y,15,y%3==0?PEARLESCENT_FROGLIGHT:AMETHYST_BLOCK);
        }
        for(int s:new int[]{-1,1}){
            p.post(20+2*s,10,15,16,HUE);
            p.post(20+s*3,12,14,15,CLOTH);
            for(int d=0;d<5;d++){
                int x=20+d*s;
                int y=22-Math.max(0,d-2);
                p.post(x,y,15,y+1,BRASS);
                p.put(x,y+1,16,HILT);
                if(d==4)p.put(x,y-1,15,PEARLESCENT_FROGLIGHT);
            }
            for(int z=3;z<=13;z++){
                int f=14-z;
                p.put(20+2*s,f,z,FULLER);
                p.put(20+s*3,f+1,z,HILT);
                if(z%3==0){
                    p.post(20+s*3,f+2,z,f+4,EDGE);
                    p.put(20+s*3,f+3,z,PEARLESCENT_FROGLIGHT);
                    p.put(20+s*3,f+5,z,AMETHYST_BLOCK);
                    p.put(20+s*2,f,z,PEARLESCENT_FROGLIGHT);
                }
            }
        }
        p.post(20,22,16,25,NIGHT);
        p.post(20,23,15,24,HILT);
        p.put(20,22,15,PEARLESCENT_FROGLIGHT);
        p.post(20,18,1,21,HILT);
        p.put(20,19,0,PEARLESCENT_FROGLIGHT);
        p.put(20,21,0,BRASS);
        p.put(20,25,15,PEARLESCENT_FROGLIGHT);
        p.post(20,26,16,29,HILT);
        p.put(20,28,16,AMETHYST_BLOCK);
        p.put(20,30,16,SOUL_LANTERN);
        for(int x=-6;x<=6;x++)for(int z=-6;z<=6;z++){
            double r=Math.hypot(x,z);
            if(r<2 || r>5.5)continue;
            Block b=x==0 || z==0?HUE:r>=4.5?EDGE:Math.abs(x)==Math.abs(z)?AMETHYST_BLOCK:null;
            if(b!=null)p.put(20+x,0,36+z,b);
        }
        p.put(20,6,43,PEARLESCENT_FROGLIGHT);
        p.put(20,6,42,GLASS);
    }

    private static void mourner(Stonework p,int x,int z){
        for(int h=1;h<8;h++)octagon(p,x,h,z,h<=2?2:1,h<=2?HILT:h<=6?HELM:EDGE,FULLER);
        p.box(x-1,7,z-1,x+1,8,z+1,ASH);
        p.post(x,6,z-1,7,NIGHT);
        p.put(x,7,z,PEARLESCENT_FROGLIGHT);
        p.put(x,6,z-1,GLASS);
        p.put(x,9,z,EDGE);
        for(int i:new int[]{-1,1}){
            p.post(x+i,4,z-1,6,CHISELED_STONE_BRICKS);
            p.put(x+i,5,z-2,EDGE);
            p.put(x+i,3,z-2,AMETHYST_BLOCK);
        }
        p.post(x,2,z-2,4,FROST);
        p.put(x,5,z-2,BRASS);
        p.put(x,6,z-2,HILT);
    }
}
