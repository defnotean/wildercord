package dev.wildercord.world.sites.mine;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.dungeons.Joinery.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Colliers' works. Mark the route out and repeat the doorway clues at the surface. */
final class Pithead {
    private Pithead(){}

    private static final Block BRONZE=HONEYCOMB_BLOCK;
    private static final Block IRON=POLISHED_ANDESITE;
    private static final Block FACE=TUFF_BRICKS;
    private static final Block TOP=CHISELED_TUFF_BRICKS;
    private static final Block SHADE=POLISHED_BLACKSTONE_BRICKS;

    static void vault(Stonework p,int top,boolean monument){
        if(!monument)return;
        // Fire on the left, earth on the right, as seen from outside.
        // A full-height open chimney remains behind the stone mask.
        var q=p.at(8,top,0,NORTH);
        for(int y=6;y<=21;y++){
            int radius=y<=15?6:y<=18?5:y<=20?4:2;
            for(int z=3;z<=9;z++){
                int run=radius-(z==9?2:z==8?1:0);
                for(int x=-run;x<=run;x++){
                    if(Math.abs(x)<=1 && z>=4 && z<=6)continue;
                    q.put(x,y,z,Math.abs(x)==run && y%5==2?POLISHED_DEEPSLATE:DEEPSLATE_TILES);
                }
            }
        }
        for(int s:new int[]{-1,1}){
            int x=5*s;
            q.box(x-1,0,2,x+1,9,8,SHADE);
            q.box(x-1,9,2,x+1,12,7,DEEPSLATE_TILES);
            q.box(7*s,0,3,7*s,9,7,CHISELED_DEEPSLATE);
            for(int i=3;i<=8;i++){
                for(int a=4;a<=7;a++)q.pile(a*s,-1,i,COBBLED_DEEPSLATE);
                q.stair(8*s,4,i,DEEPSLATE_TILE_STAIRS,s<0?EAST:WEST);
                q.post(8*s,0,i,3,COBBLED_DEEPSLATE);
                q.pile(8*s,-1,i,COBBLED_DEEPSLATE);
            }
            for(int a=4;a<=6;a++)for(int i=0;i<=2;i++)q.pile(a*s,-1,i,COBBLED_DEEPSLATE);
            q.box(x-1,0,0,x+1,2,2,CHISELED_DEEPSLATE);
            q.box(x-1,3,0,x+1,9,2,DEEPSLATE_BRICKS);
            q.post(x,3,0,10,RUSSET);
            q.box(x-1,10,0,x+1,10,2,TOP);
            q.put(x,10,0,BRONZE);
            q.put(x,11,1,s<0?CAMPFIRE:SOUL_CAMPFIRE);
            for(int a=2;a<=3;a++){
                q.post(s*a,1,2,7,CHISELED_DEEPSLATE);
                q.post(s*a,3,1,7,POLISHED_DEEPSLATE);
                q.put(s*a,4,1,RUSSET);
            }
            q.put(2*s,1,1,TOP);
            q.put(2*s,2,1,s<0?LANTERN:SOUL_LANTERN);
            q.post(6*s,12,3,16,POLISHED_BLACKSTONE);
            q.put(6*s,17,3,TOP);
            q.rib(6*s,16,3,4*s,20,4,POLISHED_BLACKSTONE);
            q.rib(7*s,13,4,7*s,18,5,DEEPSLATE_BRICKS);
            q.rib(7*s,17,5,8*s,21,6,CHISELED_DEEPSLATE);
            q.put(8*s,22,6,RUSSET);
            q.put(8*s,23,6,LIGHTNING_ROD.waxed().exposed());
        }
        q.panel(-6,20,2,new Block[]{DEEPSLATE_TILES,POLISHED_BASALT,FACE,IRON,TOP,POLISHED_TUFF,RUSSET,BLACKSTONE},
            "    06160    ",
            "   0161610   ",
            "  066666660  ",
            " 06111311160 ",
            "  223323322  ",
            " 52777377725 ",
            " 45222322254 ",
            " 45253335254 ",
            " 45233333254 ",
            "  233333332  ",
            "  231111132  ",
            "  532333235  ",
            "   5233325   ",
            "   523 325   ",
            "    3   3    ",
            "    3   3    ");
        for(int s:new int[]{-1,1}){
            int x=3*s;
            q.put(x,15,2,POLISHED_BLACKSTONE);
            q.put(x,15,1,s<0?SHROOMLIGHT:SEA_LANTERN);
            q.put(s*2,15,1,s<0?STAINED_GLASS.orange():STAINED_GLASS.lightBlue());
            q.put(s*2,15,2,s<0?SHROOMLIGHT:SEA_LANTERN);
            q.rib(s,16,1,s*4,17,1,POLISHED_ANDESITE);
            q.rib(0,13,1,s*3,11,1,POLISHED_DIORITE);
            q.rib(s*3,11,1,s*4,9,1,POLISHED_DIORITE);
            q.post(s*3,6,1,10,IRON);
            q.post(s*2,7,1,8,POLISHED_DIORITE);
            q.post(s*3,6,0,8,POLISHED_TUFF);
            q.put(s*3,5,0,RUSSET);
            q.put(s*3,4,0,BRONZE);
            q.post(5*s,5,0,8,s<0?MAGMA_BLOCK:MUD_BRICKS);
            q.post(2*s,1,0,3,CHISELED_DEEPSLATE);
            q.put(2*s,4,0,BRONZE);
            q.rib(2*s,4,0,0,6,0,CUT_COPPER.waxed().unaffected());
            q.post(s,1,2,3,RUSSET);
            q.put(s,3,2,s<0?SHROOMLIGHT:SEA_LANTERN);
            q.put(s*4,18,1,BRONZE);
            q.rib(s*4,18,2,s,19,2,CUT_COPPER.waxed().unaffected());
            q.post(s*4,12,2,14,TOP);
            q.post(s,18,1,19,RUSSET);
        }
        q.post(0,14,1,16,IRON);
        q.put(0,3,3,OCHRE_FROGLIGHT);
        q.put(0,4,1,CHISELED_COPPER.waxed().unaffected());
        q.put(0,5,1,SHROOMLIGHT);
        q.put(0,13,0,TOP);
        q.put(0,14,0,IRON);
        q.put(0,17,1,BRONZE);
        q.post(0,18,1,21,RUSSET);
        q.post(0,21,2,22,CHISELED_DEEPSLATE);
        q.put(0,23,2,BRONZE);
        q.put(0,24,2,LIGHTNING_ROD.waxed().unaffected());
        for(int s:new int[]{-1,1}){
            int x=8+s*4;
            for(int z:new int[]{8,10}){
                p.put(x,0,z,s<0?RUSSET:VERDIGRIS);
                p.put(x,6,z,s<0?SHROOMLIGHT:SEA_LANTERN);
            }
            for(int z=16;z<=25;z++){
                p.put(8+s*3,0,z,z%2==0?RUSSET:CHISELED_DEEPSLATE);
                p.put(8+s*2,5,z,DEEPSLATE_TILE_SLAB);
            }
            for(int z:new int[]{17,22}){
                p.put(8+s*3,4,z,RUSSET);
                p.put(8+s*3,3,z,SHROOMLIGHT);
                p.rib(8+s*3,4,z,8+s,6,z,CHISELED_DEEPSLATE);
            }
        }
        p.panel(6,5,26,new Block[]{CHISELED_DEEPSLATE,SHROOMLIGHT,SEA_LANTERN,RUSSET,VERDIGRIS},
            " 303 ","33122","31412","33442"," 404 ");
    }

    private static void crystal(Stonework p,int x,int y,int z,int height,int lean,int run){
        for(int t=0;t<height;t++){
            int u=x+Math.round(lean*t/(float)height),w=z+Math.round(run*t/(float)height);
            p.put(u,y+t,w,t%4==1?SEA_LANTERN:AMETHYST_BLOCK);
            if(t>height-3)continue;
            p.put(u+1,y+t,w,STAINED_GLASS.purple());
            p.put(u-1,y+t,w,t%3==2?STAINED_GLASS.pink():AMETHYST_BLOCK);
            p.put(u,y+t,w-1,STAINED_GLASS.magenta());
            p.put(u,y+t,w+1,t%2==1?AMETHYST_BLOCK:STAINED_GLASS.purple());
            if(height<14 || t>=height-5)continue;
            p.put(u+1,y+t,w-1,AMETHYST_BLOCK);
            p.put(u-1,y+t,w+1,STAINED_GLASS.purple());
        }
        p.put(x+lean,y+height,z+run,STAINED_GLASS.pink());
    }

    static void lab(Stonework p){
        int y=CrystalLabPiece.SURFACE;
        var l=p.at(10,y,10,NORTH);
        for(int s:new int[]{-1,1}){
            int x=s*7;
            octagon(l,x,1,-6,2,SHADE,SMOOTH_BASALT);
            octagon(l,x,2,-6,2,TOP,SMOOTH_BASALT);
            octagon(l,x,3,-6,1,MILK,MILK);
            crystal(l,x,4,-6,16,s,1);
            crystal(l,x,5,-6,8,3*s,0);
            crystal(l,x,7,-5,7,-2*s,0);
            l.box(x-1,9,-6,x+1,9,-4,RUSSET);
            l.put(x,9,-7,BRONZE);
            l.lamp(x,8,-7,3,true);
            l.rib(x,11,-6,5*s,16,-3,DEEPSLATE_BRICKS);
            l.rib(5*s,16,-3,3*s,17,0,DEEPSLATE_BRICKS);
            l.post(x,10,-6,20,POLISHED_BASALT);
            l.post(x,20,-6,21,RUSSET);
            l.put(x,22,-6,LIGHTNING_ROD.waxed().exposed());
            for(int i=0;i<6;i++){
                int u=(6-i)*s;
                l.stair(u,6+i,-5,DEEPSLATE_TILE_STAIRS,s<0?EAST:WEST);
                l.put(u,5+i,-5,i%2==0?RUSSET:POLISHED_BLACKSTONE);
            }
            l.post(s*2,1,-5,5,POLISHED_BASALT);
            l.put(s*2,5,-5,BRONZE);
            l.post(s*3,1,-5,3,STAINED_GLASS.purple());
            p.rib(10+5*s,8,8,10+4*s,13,8,AMETHYST_BLOCK);
            p.rib(10+5*s,8,12,10+4*s,13,12,AMETHYST_BLOCK);
            for(int z:new int[]{7,13}){
                p.put(10+3*s,6,z,SEA_LANTERN);
                p.put(10+3*s,5,z,AMETHYST_BLOCK);
            }
        }
        crystal(l,-7,1,6,15,2,1);
        octagon(l,0,13,0,3,SHADE,RUSSET);
        octagon(l,0,14,0,2,BRONZE,DEEPSLATE_BRICKS);
        l.post(0,14,0,21,RUSSET);
        // The latitude ring is pitched down to the right, and the
        // meridian is inclined towards the observer at its crown.
        for(int i=0;i<=104;i++){
            double a=i*2*Math.PI/104;
            double f=Math.cos(a),g=Math.sin(a);
            int u=(int)Math.round(7*f),v=(int)Math.round(5*g);
            l.put(u,21+(int)Math.round(-2*f),v,RUSSET);
            l.put((int)Math.round(6*f),21+(int)Math.round(6*g),(int)Math.round(2*f),BRONZE);
            l.put((int)Math.round(3*g),21+(int)Math.round(6*g),(int)Math.round(5*f),RUSSET);
        }
        crystal(l,0,18,0,6,0,0);
        l.post(0,25,0,27,RUSSET);
        l.put(0,28,0,BRONZE);
        l.put(0,29,0,LIGHTNING_ROD.waxed().unaffected());
    }

    static void memorial(Stonework p){
        // Keep the upper bell in the lantern base and the smaller bell
        // inside the lower shrine. The balcony lamp stays under the drop.
        for(int s:new int[]{-1,1}){
            int x=5+4*s;
            for(int z=3;z<=5;z++){
                p.pile(x,0,z,MOSSY_COBBLESTONE);
                p.post(x,1,z,7,MOSSY_STONE_BRICKS);
                p.rib(x,6,z,x-s,11,z,FACE);
                p.rib(x-s,11,z,x-2*s,13,z,IRON);
                p.rib(x-2*s,13,z,x,15,z,POLISHED_DIORITE);
                p.post(x,15,z,17,z==4?TOP:IRON);
                p.put(x-s,18,z,POLISHED_DIORITE_SLAB);
                p.leaf(x,7,z-1,z==3?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
                p.leaf(x+s,6,z,AZALEA_LEAVES);
                p.put(x+s,5,z,HANGING_ROOTS);
            }
            p.put(x,13,4,RUSSET);
        }
        octagon(p,5,13,4,3,RUSSET,TOP);
        octagon(p,5,14,4,2,BRONZE,SHROOMLIGHT);
        for(int y=15;y<=20;y++){
            octagon(p,5,y,4,2,STAINED_GLASS.orange(),SHROOMLIGHT);
            for(int s:new int[]{-1,1})for(int t:new int[]{-1,1}){
                p.put(5+s*2,y,4+t*2,STRIPPED_DARK_OAK_LOG);
                if(y%3==0){
                    p.put(5+s, y,4+t*2,STAINED_GLASS.yellow());
                    p.put(5+t*2,y,4+s,STAINED_GLASS.yellow());
                }
            }
        }
        octagon(p,5,21,4,3,BRONZE,RUSSET);
        octagon(p,5,22,4,2,DEEPSLATE_TILE_SLAB,CHISELED_DEEPSLATE);
        p.put(5,23,4,BRONZE);
        for(int s:new int[]{-1,1}){
            p.post(5+3*s,21,4,24,RUSSET);
            p.rib(5+3*s,24,4,5+s,26,4,BRONZE);
        }
        p.put(5,26,4,RUSSET);
    }

    private static void sheave(Stonework p,int x,int y,int z,int r,Block rim,Block spoke){
        for(int a=-r;a<=r;a++)for(int b=-r;b<=r;b++){
            double d=Math.hypot(a,b);
            if(Math.abs(d-r)<.55)p.put(x+a,y+b,z,rim);
            else if(d<r && (a==0||b==0||Math.abs(a)==Math.abs(b)))p.put(x+a,y+b,z,spoke);
        }
        p.put(x,y,z,RUSSET);
        p.put(x,y,z-1,BRONZE);
    }

    static void delve(Stonework p){
        // The cage has come off its guide on the east side. A second
        // wheel is still standing behind the first, frozen into the snow.
        var q=p.at(8,14,0,NORTH);
        for(int s:new int[]{-1,1}){
            for(int z:new int[]{3,7}){
                int x=3*s;
                q.pile(6*s,0,z,COBBLESTONE);
                q.rib(6*s,1,z,x,11,z,BEAM);
                q.rib(x,5,z,5*s,7,z,STRIPPED_SPRUCE_LOG);
                q.post(x,12,z,17,STRIPPED_DARK_OAK_LOG);
                q.put(x,11,z,RUSSET);
            }
            q.box(3*s,3,1,3*s,6,2,STONE_BRICKS);
            q.put(3*s,6,0,CHISELED_STONE_BRICKS);
            q.rib(5*s,5,2,2*s,8,2,ANDESITE);
            q.rib(5*s,6,2,2*s,9,2,SNOW_BLOCK);
            q.rib(2*s,8,2,0,9,2,STONE_BRICKS);
            q.rib(2*s,9,2,0,10,2,SNOW_BLOCK);
            q.put(3*s,7,1,PACKED_ICE);
            q.put(4*s,7,1,BLUE_ICE);
            keel(q,3*s,14,2,8,STRIPPED_DARK_OAK_LOG);
        }
        for(int z:new int[]{3,7}){
            rail(q,-3,15,z,3,BEAM);
            q.rib(-3,16,z,-1,20,z,STRIPPED_SPRUCE_LOG);
            q.rib(3,16,z,1,20,z,STRIPPED_SPRUCE_LOG);
        }
        keel(q,0,19,1,8,STRIPPED_DARK_OAK_LOG);
        for(int z:new int[]{1,8}){
            sheave(q,0,19,z,4,STRIPPED_DARK_OAK_LOG,STRIPPED_SPRUCE_LOG);
            q.across(-2,23,z,2,SPRUCE_PLANKS);
            q.across(-2,24,z,1,SNOW);
        }
        q.rib(1,15,6,7,18,6,BEAM);
        q.rib(1,16,6,7,19,6,SNOW_BLOCK);
        q.rib(3,8,6,6,17,6,STRIPPED_SPRUCE_LOG);
        q.post(7,13,6,17,IRON_CHAIN);
        q.rib(6,11,6,7,13,6,DARK_OAK_FENCE);
        q.rib(8,11,6,7,13,6,DARK_OAK_FENCE);
        q.box(6,9,5,8,9,7,SPRUCE_PLANKS);
        q.frame(6,10,5,8,7,DARK_OAK_FENCE);
        q.put(7,10,6,GRAVEL);
        q.lamp(7,8,6,1,false);
        for(int x:new int[]{4,12}){
            p.post(x,4,18,7,STRIPPED_DARK_OAK_LOG);
            p.put(x,7,18,MOSSY_STONE_BRICKS);
            p.lamp(x,8,17,1,false);
            p.put(x,9,17,STRIPPED_SPRUCE_LOG);
        }
    }

    static void pit(Stonework p){
        // The picks meet above the rail portal. From the tunnel, look
        // back for the warm light over the yard and the hoist bucket.
        for(int x=0;x<=14;x++){
            int r=7-Math.abs(x-7);
            int y=14+(int)Math.round(Math.sqrt(r)*3);
            p.post(x,11,12,y,FACE);
            p.box(x,11,13,x,y-1,15,STONE);
            p.put(x,y,12,MOSS_BLOCK);
            p.leaf(x,y+1,12,x%3==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
            if(r<4){
                p.leaf(x,y,11,OAK_LEAVES);
                p.put(x,y-1,11,HANGING_ROOTS);
            }
            for(int z=16;z<=24;z++){
                int top=y-(z-14);
                if(top<11)break;
                p.post(x,11,z,top,STONE);
                p.put(x,top,z,MOSS_BLOCK);
            }
        }
        for(int x:new int[]{3,11}){
            p.post(x,5,10,12,BEAM);
            p.put(x,11,10,RUSSET);
            p.put(x,5,10,TOP);
            p.lamp(x,10,9,2,false);
            p.put(x,11,9,STRIPPED_SPRUCE_LOG);
            p.post(x,12,10,16,SPRUCE_FENCE);
            p.put(x,16,10,LANTERN);
        }
        rail(p,3,12,10,11,STRIPPED_DARK_OAK_LOG);
        rail(p,3,12,11,11,STRIPPED_SPRUCE_LOG);
        for(int s:new int[]{-1,1}){
            int x=7+4*s;
            int z=s<0?9:10;
            p.rib(7-3*s,12,z,x,19,z,BAMBOO_MOSAIC);
            p.rib(x-2*s,20,z,x,19,z,IRON);
            p.rib(x,19,z,x+s*2,17,z,IRON);
            p.put(x+2*s,16,z,CHISELED_STONE_BRICKS);
            p.put(x,19,z-1,RUSSET);
            p.put(x-2*s,20,z,SMOOTH_STONE);
        }
        sheave(p,4,21,2,3,STRIPPED_DARK_OAK_LOG,STRIPPED_SPRUCE_LOG);
        keel(p,4,21,2,6,BEAM);
        pennant(p,4,22,5,WOOL.red(),WOOL.orange());
        for(int x:new int[]{2,6}){
            p.post(x,6,3,17,STRIPPED_DARK_OAK_LOG);
            p.put(x,9,3,BRONZE);
            p.put(x,13,3,RUSSET);
            p.rib(x,13,3,x==2?6:2,17,3,STRIPPED_SPRUCE_LOG);
        }
        for(int z=13;z<=29;z+=4){
            for(int x:new int[]{4,10}){
                p.post(x,5,z,7,CHISELED_STONE_BRICKS);
                p.put(x,z%8==5?6:7,z,SHROOMLIGHT);
            }
            p.put(7,4,z,RUSSET);
            p.across(6,9,z,8,STRIPPED_SPRUCE_LOG);
        }
    }

    static void claim(Stonework p){
        for(int s:new int[]{-1,1}){
            int x=12+s*7;
            for(int z:new int[]{2,10}){
                p.post(x,5,z,10,STRIPPED_DARK_OAK_LOG);
                p.put(x,11,z,LANTERN);
                for(int a:new int[]{-3,3}){
                    p.post(x+a,2,z,6,STRIPPED_SPRUCE_LOG);
                    p.put(x+a,7,z,RUSSET);
                    p.put(x+a,1,z,CHISELED_RED_SANDSTONE);
                    p.corbel(x+a,5,z-1,SPRUCE_STAIRS,NORTH);
                    p.lamp(x+a,4,z-1,1,false);
                }
            }
            for(int dx=-4;dx<=4;dx++)for(int z=1;z<=11;z++){
                int drop=Math.abs(dx);
                int h=10-Math.min(3,drop)-(z>2&&z<10?1:0);
                Block cloth=(z%4==1)?WOOL.white():s==1?WOOL.cyan():WOOL.orange();
                if(drop>=3)cloth=z%2==0?WOOL.yellow():cloth;
                p.put(x+dx,h,z,cloth);
                if(dx==0)p.put(x,h+1,z,DARK_OAK_FENCE);
                if(drop==4 && z%2==0)p.put(x+dx,h-1,z,cloth);
            }
            for(int dx=-3;dx<=3;dx++){
                int d=Math.abs(dx);
                for(int z=3;z<=9;z++){
                    p.put(x+dx,4-d,z,(z%3==0||d==0)?WOOL.white():s==1?WOOL.cyan():WOOL.orange());
                }
            }
            p.post(12+s*2,4,1,7,BEAM);
        }
        line(p,10,8,1,14,WOOL.orange(),WOOL.white());
        for(int x:new int[]{18,21})for(int z:new int[]{15,18}){
            p.post(x,11,z,19,STRIPPED_DARK_OAK_LOG);
            for(int y:new int[]{10,13,17,19})p.put(x,y,z,y==13?BRONZE:RUSSET);
            p.rib(x,12,z,x==18?21:18,17,z,STRIPPED_SPRUCE_LOG);
        }
        for(int y:new int[]{12,18,20}){
            p.box(17,y,14,22,y,19,SPRUCE_PLANKS);
            p.frame(17,y,14,22,19,STRIPPED_DARK_OAK_LOG);
            if(y==12)p.put(20,y,16,STRIPPED_SPRUCE_LOG);
        }
        sheave(p,19,14,13,3,STRIPPED_SPRUCE_LOG,BAMBOO_MOSAIC);
        p.along(19,14,14,16,RUSSET);
        rail(p,15,19,14,22,BEAM);
        p.post(15,10,14,18,IRON_CHAIN);
        p.box(14,8,13,16,8,15,DARK_OAK_PLANKS);
        p.frame(14,9,13,16,15,SPRUCE_FENCE);
        p.put(15,9,14,GRAVEL);
        pennant(p,18,20,17,WOOL.red(),WOOL.yellow());
        for(int x:new int[]{10,14})for(int z:new int[]{14,18,21}){
            p.put(x,2,z,STRIPPED_SPRUCE_LOG);
            p.put(x,3,z,RUSSET);
            p.put(x,4,z,LANTERN);
        }
        for(int z=13;z<=21;z++){
            p.put(11,1,z,z%3==1?STRIPPED_ACACIA_LOG:SPRUCE_PLANKS);
            p.put(13,1,z,z%3==1?STRIPPED_ACACIA_LOG:SPRUCE_PLANKS);
        }
        p.put(12,0,15,RED_SANDSTONE);
        p.put(12,0,19,TUFF_BRICKS);
        p.put(12,0,13,SHROOMLIGHT);
    }

    private static void stack(Stonework p,int x,int z,int h){
        for(int y=13;y<h;y++){
            boolean band=(h-y)%6==0 || y==h-1;
            p.frame(x-1,y,z-1,x+1,z+1,band?RUSSET:y%3==0?CHISELED_DEEPSLATE:DEEPSLATE_TILES);
        }
        p.frame(x-1,h,z-1,x+1,z+1,DEEPSLATE_TILE_SLAB);
        p.put(x,h-3,z,POLISHED_DEEPSLATE);
        p.put(x,h-2,z,CAMPFIRE);
        p.post(x,h-1,z,h,AIR);
    }

    static void guild(Stonework p){
        for(int s:new int[]{-1,1}){
            int x=11+s*7;
            stack(p,x,21,s==1?32:29);
            stack(p,x,5,s==1?26:31);
            p.box(x-1,11,4,x+1,12,6,DEEPSLATE_BRICKS);
            p.post(x,1,0,14,CHISELED_DEEPSLATE);
            for(int y:new int[]{2,9,13})p.put(x,y,0,BRONZE);
            p.post(x+s*2,2,0,11,POLISHED_DEEPSLATE);
            p.post(x+s,3,1,9,SHROOMLIGHT);
            p.post(x+s,3,0,9,STAINED_GLASS.orange());
            p.post(x-s,4,0,9,MAROON);
            p.put(x-s,5,0,BRONZE);
            p.put(x-s,9,0,RUSSET);
            p.rib(11+s*10,11,0,11,21,0,RUSSET);
            p.rib(11+s*10,12,0,11,22,0,DEEPSLATE_TILES);
            p.rib(11+s*10,11,26,11,21,26,RUSSET);
            x=11+s*6;
            for(int z:new int[]{4,10,16}){
                p.put(x,4,z,RUSSET);
                p.put(x,8,z,RUSSET);
                p.rib(x,7,z,11+s*3,10,z,CHISELED_DEEPSLATE);
                p.rib(x,7,z,11+s*9,10,z,CHISELED_DEEPSLATE);
                p.put(x-s,7,z,SHROOMLIGHT);
                p.put(x-s,6,z,STAINED_GLASS.orange());
            }
        }
        // A burnished sledgehammer, tilted across a large wheel.
        // The dark gap beneath the haft is the open road door.
        for(int x=4;x<=18;x++)for(int y=9;y<=19;y++){
            double d=Math.hypot(x-11,y-14);
            if(d<4.55)p.put(x,y,1,BLACKSTONE);
            if(d>=4.55 && d<5.75)p.put(x,y,1,CUT_COPPER.waxed().unaffected());
            if(d>=4.55 && d<5.75 && (y==14||x==11||Math.abs(x-11)==Math.abs(y-14)))p.put(x,y,0,BRONZE);
        }
        p.panel(5,20,0,new Block[]{CONCRETE.lightGray(),MILK,RUSSET,BRONZE,SHROOMLIGHT,OCHRE,IRON},
            "     11      ",
            "    1001     ",
            "   166001    ",
            "    066001   ",
            "     066001  ",
            "    35 6601  ",
            "   35   61   ",
            "  35  4      ",
            " 35      4   ",
            "35     4    3",
            "3        3 4 ");
        for(int s:new int[]{-1,1}){
            p.post(11+5*s,4,0,8,WOOL.red());
            p.post(11+6*s,4,0,8,WOOL.red());
            p.put(11+6*s,7,0,HONEYCOMB_BLOCK);
            p.post(11+8*s,4,0,8,SHROOMLIGHT);
            for(int h:new int[]{5,7})p.put(11+8*s,h,0,IRON_BARS);
        }
        p.post(11,22,0,23,CHISELED_DEEPSLATE);
        p.put(11,24,0,LIGHTNING_ROD.waxed().exposed());
        for(int x:new int[]{7,15}){
            p.post(x,1,0,7,DEEPSLATE_TILES);
            p.put(x,8,0,RUSSET);
            p.put(x,9,0,CAMPFIRE);
        }
        p.frame(8,0,7,14,13,RUSSET);
        for(int x:new int[]{8,14})for(int z:new int[]{7,13})p.put(x,0,z,SHROOMLIGHT);
        for(int z:new int[]{4,10,16}){
            p.across(6,10,z,16,STRIPPED_DARK_OAK_LOG);
            p.put(11,9,z,CHISELED_DEEPSLATE);
            p.lamp(11,8,z,2,false);
        }
    }

    static void basalt(Stonework p){
        // A crucible hanging from three tied arches. The orange core
        // is solid light, so no fresh flow can reach the usable floor.
        for(int z:new int[]{2,9,17}){
            int h=z==2?22:z==9?24:21;
            for(int s:new int[]{-1,1}){
                int x=9+s*8;
                p.post(x,3,z,11,POLISHED_BASALT);
                p.post(x,12,z,h-6,RED_NETHER_BRICKS);
                p.put(x,11,z,RUSSET);
                p.put(x,10,z,CHISELED_POLISHED_BLACKSTONE);
                for(int i=0;i<=8;i++){
                    int high=h-(int)Math.round(i*i/10.);
                    int u=9+s*i;
                    p.box(u,high-1,z-1,u,high,z,RED_NETHER_BRICKS);
                    p.put(u,high+1,z,CRIMSON_SLAB);
                    if(i%3==1)p.put(u,high,z-1,RUSSET);
                    if(i>0)p.put(u,high-1,z+1,POLISHED_BLACKSTONE_BRICK_SLAB);
                }
                p.post(9+s*5,12,z,h-4,IRON_CHAIN);
                p.put(9+s*5,12,z,CHISELED_POLISHED_BLACKSTONE);
                p.put(9+s*5,11,z,SHROOMLIGHT);
            }
            p.put(9,h,z-1,BRONZE);
            p.put(9,h-1,z-1,SHROOMLIGHT);
        }
        for(int s:new int[]{-1,1}){
            int x=9+s*2;
            p.post(x,17,1,20,IRON_CHAIN);
            p.post(x,15,1,16,RUSSET);
            p.put(9+s,14,1,SHADE);
            for(int z:new int[]{5,9,13}){
                x=9+s*5;
                p.post(x,6,z,8,IRON_CHAIN);
                p.put(x,5,z,RUSSET);
                p.put(x,4,z,MAGMA_BLOCK);
                p.rib(x-s,6,z,9+2*s,8,z,RED_NETHER_BRICKS);
                p.put(9+s*3,0,z,CHISELED_POLISHED_BLACKSTONE);
            }
            for(int z=2;z<=18;z++){
                p.put(9+s*7,10,z,z%3==0?SHROOMLIGHT:RED_NETHER_BRICKS);
                if(z%4==0)p.put(9+s*7,11,z,CRIMSON_SLAB);
            }
        }
        p.box(8,14,1,10,16,2,SHROOMLIGHT);
        p.across(7,16,0,11,CRIMSON_PLANKS);
        p.across(8,15,0,10,SHROOMLIGHT);
        p.put(9,16,0,OCHRE_FROGLIGHT);
        p.put(8,14,0,CHISELED_POLISHED_BLACKSTONE);
        p.put(10,14,0,CHISELED_POLISHED_BLACKSTONE);
        p.put(9,14,0,RUSSET);
        p.put(9,13,0,SHROOMLIGHT);
        p.put(9,12,0,STAINED_GLASS.orange());
        for(int s:new int[]{-1,1}){
            p.post(9+s*5,2,0,8,MAGMA_BLOCK);
            p.post(9+s*4,2,0,8,RED_NETHER_BRICKS);
            p.post(9+s*4,4,0,6,SHROOMLIGHT);
            p.rib(9+s*5,8,0,9,11,0,RED_NETHER_BRICKS);
            p.rib(9+s*5,9,0,9,12,0,RUSSET);
        }
        for(int x:new int[]{3,15}){
            p.post(x,1,0,10,POLISHED_BLACKSTONE_BRICKS);
            p.post(x,4,0,7,RED_NETHER_BRICKS);
            p.put(x,8,0,RUSSET);
            p.put(x,9,0,SHROOMLIGHT);
            p.put(x,11,0,SOUL_CAMPFIRE);
        }
    }
}
