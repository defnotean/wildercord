package dev.wildercord.world.sites.ocean;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static dev.wildercord.world.dungeons.Joinery.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The tidefolk's whaler and its last port. */
final class Fleet {
    private Fleet(){}

    static final Block ADZE=CUT_COPPER.waxed().unaffected();
    static final Block BELL=DARK_PRISMARINE;
    static final Block SEA=STAINED_GLASS.cyan();

    /** Doors keep two cells dry even when open. No waterlogged detail
     * or post-generation neighbour update is needed to seal them. */
    static void hatch(Stonework p,int x,int y,int z,net.minecraft.core.Direction outward){
        var state=DARK_OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING,outward);
        p.put(x,y,z,state.setValue(DoorBlock.HALF,DoubleBlockHalf.LOWER));
        p.put(x,y+1,z,state.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
    }

    /** One contiguous water column through every pressure ring and the
     * deck itself. The old single-block dock plug trapped the swimmer. */
    static void tower(Stonework p,int dock,boolean horse){
        for(int y=4;y<=dock;y++){
            boolean band=(y-3)%5==0;
            for(int x=5;x<=9;x++)for(int z=5;z<=9;z++){
                if(y==dock && z!=7)continue;
                boolean corner=(x==5 || x==9) && (z==5 || z==9);
                Block block=corner?(band?ADZE:BELL):band?SEA_LANTERN:SEA;
                if(x==7 && z==7)block=PRISMARINE_BRICKS;
                if((x==6 || x==8) && z==7)continue;
                if((x==6 || x==8) && z==5 && y<=5)block=AIR;
                p.put(x,y,z,block);
            }
        }
        for(int x:new int[]{6,8}){
            hatch(p,x,4,6,SOUTH);
            p.put(x,3,7,x==6?SOUL_SAND:MAGMA_BLOCK);
            var lift=BUBBLE_COLUMN.defaultBlockState().setValue(BubbleColumnBlock.DRAG_DOWN,x==8);
            p.box(x,4,7,x,dock,7,lift);
            p.put(x,dock,6,x==6?VERDIGRIS:ADZE);
            p.put(x,dock,8,x==6?VERDIGRIS:ADZE);
            p.post(x,dock+1,7,dock+3,AIR);
        }
        // Octagonal lower crown. A path around all four corners leads
        // past the coiled frond to the decks and lookout brazier.
        for(int y=7;y<=13;y+=3){
            p.frame(1,y,1,13,13,y==13?BELL:VERDIGRIS);
            for(int s:new int[]{-1,1})for(int i:new int[]{-1,1}){
                int x=7+6*s,z=7+4*i;
                p.put(x,y,z,SEA_LANTERN);
                p.put(z,y,x,SEA_LANTERN);
            }
        }
        for(int i:new int[]{-1,1})for(int j:new int[]{-1,1}){
            int x=7+5*i,z=7+5*j;
            p.post(x,4,z,14,STRIPPED_WARPED_STEM);
            p.put(x,9,z,ADZE);
            p.put(x,14,z,SEA_LANTERN);
            p.rib(x,14,z,7+2*i,17,7+2*j,VERDIGRIS);
            p.post(7+i*3,15,7+j*3,dock-1,STRIPPED_DARK_OAK_LOG);
            p.put(7+i*3,dock,7+j*3,ADZE);
        }
        for(int y=16;y<dock;y+=5){
            p.frame(4,y,4,10,10,VERDIGRIS);
            p.put(7,y,4,SEA_LANTERN);
            p.put(7,y,10,SEA_LANTERN);
        }
        // Two intertwined stems rise from the bell with leaves splayed
        // away from the glass lift. Segment count follows the sea depth.
        for(int i=0;i<=1;i++){
            int ax=0,az=0,ay=0;
            for(int h=0;h<=dock-17;h++){
                double a=(i+.042*h)*Math.PI;
                double theta=2*a-i*Math.PI;
                int x=7+(int)Math.rint(4.75*Math.cos(theta));
                int z=7+(int)Math.rint(4.75*Math.sin(theta));
                int y=14+h;
                if(h>0)p.rib(ax,ay,az,x,y,z,MOSS_BLOCK);
                if(h%3==0 && y<dock-3){
                    int u=7+(int)Math.rint(6.9*Math.cos(theta+.49));
                    int w=7+(int)Math.rint(6.9*Math.sin(theta+.49));
                    p.rib(x,y,z,u,y+2,w,VERDIGRIS);
                    p.put(u,y+3,w,h%2==0?MOSS_BLOCK:VERDANT_FROGLIGHT);
                }
                ax=x;az=z;ay=y;
            }
        }
        for(int x:new int[]{4,10})for(int z:new int[]{4,10}){
            p.post(x,dock+1,z,dock+4,STRIPPED_SPRUCE_LOG);
            p.put(x,dock+2,z,ADZE);
            p.put(x,dock+4,z,VERDIGRIS);
            p.put(x,dock+3,z-1,LANTERN);
        }
        octagon(p,7,dock+5,7,4,BELL,SPRUCE_PLANKS);
        p.frame(4,dock+4,4,10,10,DARK_OAK_PLANKS);
        p.across(4,dock+4,2,10,STRIPPED_DARK_OAK_LOG);
        for(int x:new int[]{4,10})p.along(x,dock+4,2,4,STRIPPED_DARK_OAK_LOG);
        p.lamp(7,dock+3,2,0,false);
        p.put(6,dock+4,7,VERDANT_FROGLIGHT);
        p.put(8,dock+4,7,SHROOMLIGHT);
        if(!horse){
            p.post(7,dock+6,7,dock+7,SEA_LANTERN);
            p.put(7,dock+8,7,LIGHTNING_ROD.waxed().oxidized());
            return;
        }
        var q=p.at(7,dock,7,NORTH);
        // A lantern under the jaw of a crowned sea horse.
        for(int y=6;y<=10;y++){
            octagon(q,0,y,0,2,STAINED_GLASS.lime(),VERDANT_FROGLIGHT);
            for(int i:new int[]{-1,1})for(int j:new int[]{-1,1})q.put(i,y,j,ADZE);
        }
        octagon(q,0,11,0,3,ADZE,DARK_PRISMARINE);
        for(int x=-4;x<=4;x++){
            int h=16-(x*x)/5;
            q.box(x,12,-1,x,h,1,VERDIGRIS);
            q.put(x,h,0,ADZE);
            q.put(x,h+1,0,PRISMARINE_BRICK_SLAB);
            if(x%2==0)q.put(x,h+1,0,DARK_PRISMARINE);
        }
        for(int s:new int[]{-1,1}){
            q.rib(-3,13,s,-6,10,s,VERDIGRIS);
            q.put(-6,10,s,BELL);
            q.put(-5,10,s,SEA_LANTERN);
            q.put(-3,13,s*2,ADZE);
            q.put(-3,14,s*2,SEA_LANTERN);
            q.put(-2,14,s*2,BELL);
            q.rib(2,15,s,4,12,s,BELL);
            q.rib(4,12,s,3,9,s,DARK_PRISMARINE);
            q.rib(3,9,s,4,7,s,VERDIGRIS);
            q.rib(4,7,s,5,7,s,ADZE);
        }
        q.rib(-3,13,0,-6,10,0,VERDIGRIS);
        q.post(-7,10,0,11,BELL);
        q.put(-6,9,0,ADZE);
        q.put(-5,9,0,VERDIGRIS);
        q.post(1,15,0,17,STRIPPED_WARPED_STEM);
        q.put(1,18,0,LIGHTNING_ROD.waxed().unaffected());
        q.across(2,17,0,4,WOOL.cyan());
        q.across(2,16,0,3,WOOL.white());
        q.across(4,16,1,6,WOOL.cyan());
        for(int s:new int[]{-1,1}){
            q.put(-4,13,s*2,ADZE);
            q.put(-4,14,s*2,BELL);
            q.put(-3,15,s*2,BELL);
            q.put(-3,14,s*2,OCHRE_FROGLIGHT);
            q.put(-3,14,s*3,STAINED_GLASS.yellow());
            q.put(-2,13,s*2,ADZE);
            q.put(-1,12,s*2,ADZE);
            q.rib(0,12,2*s,3,11,s,DARK_PRISMARINE);
            q.rib(1,15,s,3,13,s*2,PRISMARINE_BRICKS);
            q.put(3,12,s*2,ADZE);
            q.put(5,11,s,ADZE);
            q.put(5,8,s,VERDIGRIS);
            q.put(5,9,s,DARK_PRISMARINE);
            q.put(4,9,s,SEA_LANTERN);
            q.put(2,8,s*2,ADZE);
            q.put(-2,8,s*2,ADZE);
            q.put(-4,11,s,DARK_PRISMARINE);
        }
        q.put(-7,12,0,ADZE);
        q.put(-7,12,-1,DARK_PRISMARINE_SLAB);
        q.rib(-1,15,0,-2,17,0,DARK_PRISMARINE);
        q.put(-2,18,0,ADZE);
        q.put(4,16,0,WOOL.cyan());
        q.across(4,15,1,5,WOOL.white());
    }

    static void galleon(Stonework p){
        // The cargo companionway crosses both surviving decks. The
        // central hatch is operable. A second breach is open to divers.
        p.box(25,7,6,26,7,8,WATER);
        p.box(21,7,6,22,7,8,WATER);
        p.box(21,10,6,22,10,8,WATER);
        for(int s:new int[]{-1,1}){
            int z=7+s*7;
            for(int x=12;x<=39;x++){
                if(s<0 && x>=18 && x<=21)continue;
                p.put(x,7,z,BELL);
                int h=x>=34?14:11;
                p.put(x,h,z,x%4==0?ADZE:STRIPPED_SPRUCE_LOG);
                if(x%5==0){
                    p.put(x,h-1,z,ADZE);
                    p.put(x,h-2,z,STRIPPED_SPRUCE_LOG);
                    p.put(x,h-3,z,VERDIGRIS);
                }
            }
            // Gun ports cut all the way out to the water.
            for(int x:new int[]{14,20,26,31}){
                p.put(x,8,7+5*s,WATER);
                p.put(x,8,7+6*s,WATER);
                p.put(x,8,z,WATER);
                p.put(x,7,z,ADZE);
                p.put(x,9,z,RUSSET);
                p.put(x+1,8,z,STRIPPED_DARK_OAK_LOG);
                if(s>0 || x!=20)p.put(x-1,8,z,STRIPPED_DARK_OAK_LOG);
            }
            for(int x=2;x<=12;x++){
                int run=x<6?2+(x-2)/2:x<12?4+(x-6)/3:6;
                int u=7+s*(run+1);
                int chin=Math.max(4,9-x);
                p.post(x,chin,u,10,x<9?VERDIGRIS:DARK_PRISMARINE);
                p.put(x,chin,u,MILK);
                p.put(x,chin+1,u,x%2==0?BONE_BLOCK:POLISHED_DIORITE);
                p.put(x,11,u,ADZE);
                if(x>3 && x<=7){
                    p.put(x,12,u,BELL);
                    p.put(x,13,u,VERDIGRIS);
                }
                if(x==5){
                    p.put(x,10,u,SEA_LANTERN);
                    p.put(x+1,10,u+s,BELL);
                    p.put(x,11,u,HONEYCOMB_BLOCK);
                }
            }
            p.rib(6,8,7+s*5,10,5,7+s*7,VERDIGRIS);
            p.rib(9,5,7+s*7,12,5,7+s*7,BELL);
            p.rib(1,12,7+s,5,13,7+s*3,VERDIGRIS);
            p.rib(1,11,7+s,4,7,7+s*3,MILK);
            p.rib(6,13,7+s*3,11,18,7+s*4,IRON_BARS);
            // A high aftcastle, gallery and paired storm lamps.
            p.box(37,14,7+s*4,43,17,7+s*4,BEAM);
            for(int x:new int[]{38,40,42}){
                p.post(x,15,7+s*4,16,STAINED_GLASS.yellow());
                p.put(x,16,7+s*3,OCHRE_FROGLIGHT);
            }
            p.along(44,14,3,11,ADZE);
            p.across(34,14,7+s*5,44,ADZE);
            p.across(36,17,7+s*5,43,VERDIGRIS);
            p.post(43,15,7+s*5,17,STRIPPED_DARK_OAK_LOG);
            p.put(43,18,7+s*5,SEA_LANTERN);
            p.put(43,19,7+s*5,DARK_PRISMARINE_SLAB);
            p.rib(36,14,7+5*s,33,11,7+6*s,VERDIGRIS);
            p.put(44,15,7+3*s,OCHRE_FROGLIGHT);
            p.put(44,16,7+3*s,CUT_COPPER_SLAB.waxed().exposed());
            p.rib(5,3,7+s*5,8,6,7+s*6,PRISMARINE_BRICKS);
            p.put(5,4,7+s*5,HORN_CORAL_BLOCK);
            p.put(7,5,7+s*6,FIRE_CORAL_BLOCK);
        }
        p.box(0,10,6,1,11,8,BELL);
        p.put(0,11,7,ADZE);
        p.put(0,10,7,SEA_LANTERN);
        p.box(37,17,3,43,17,11,DARK_OAK_PLANKS);
        p.frame(37,17,3,43,11,ADZE);
        p.box(38,18,4,42,18,10,BELL);
        p.post(40,19,7,22,STRIPPED_DARK_OAK_LOG);
        for(int h=19;h<=21;h++)octagon(p,40,h,7,1,h==19?ADZE:STAINED_GLASS.yellow(),OCHRE_FROGLIGHT);
        octagon(p,40,22,7,2,VERDIGRIS,BELL);
        p.put(40,23,7,ADZE);
        p.put(40,24,7,LIGHTNING_ROD.waxed().exposed());

        belowDecks(p);
        squareSail(p,12,11,23,5,false);
        squareSail(p,23,11,27,6,true);
        squareSail(p,35,14,25,5,false);
        p.rib(0,13,7,11,21,7,IRON_BARS);
        p.rib(12,22,7,23,26,7,IRON_BARS);
        p.rib(23,26,7,35,24,7,IRON_BARS);
        for(int i=0;i<=5;i++){
            int x=3+i;
            p.post(x,14,6,14+i,i%2==0?WOOL.white():WOOL.red());
            p.put(x,14+i,6,STRIPPED_SPRUCE_LOG);
        }
    }


    private static void belowDecks(Stonework p){
        // Ballast, bound bales and broken ribs. Leave a three-block
        // swimming lane under both companionways, right to the coffer.
        for(int side:new int[]{-1,1}){
            int d=7+side*4;
            for(int i=0;i<=6;i++){
                int x=10+i*4;
                p.post(x,4,d,6,STRIPPED_SPRUCE_LOG);
                p.put(x,4,d,ADZE);
                p.put(x,6,d-side,BEAM);
                p.put(x,6,d-side*2,(i+side)%2==0?OCHRE_FROGLIGHT:SPRUCE_SLAB);
                p.put(x,9,d,BEAM);
                if(x<=31 && x>=14)p.put(x,9,d,ADZE);
            }
            for(int x:new int[]{11,18,23,29,35}){
                for(int i=0;i<3;i++){
                    int h=4+Math.floorMod(x+side+i,2);
                    int z=d-side;
                    p.post(x+i,4,z,h,SPRUCE_PLANKS);
                    p.put(x+i,h,z,i==1?DARK_OAK_TRAPDOOR:STRIPPED_OAK_LOG);
                }
            }
            p.put(17,4,d-side*2,BRAIN_CORAL_BLOCK);
            p.put(17,5,d-side*2,BRAIN_CORAL);
            p.put(27,4,d-side*2,HORN_CORAL_BLOCK);
            p.put(27,5,d-side*2,SEA_PICKLE);
            for(int x=19;x<=20;x++)p.put(x,4,d-2*side,DRIED_KELP_BLOCK);
            p.post(30,4,7+side,5,BELL);
            p.put(30,5,7+side,RUSSET);
            p.put(30,6,7+side,SEA_LANTERN);
            // Captain's quarters. A pair of benches flanks the chart
            // table. One amber light is still lit above the berth.
            p.box(35,10,7+side*2,42,10,7+side*2,STRIPPED_DARK_OAK_LOG);
            for(int x=35;x<=42;x++)for(int j=-1;j<=1;j++){
                int z=7+side*(2+j);
                p.put(x,10,z,j==0?STRIPPED_SPRUCE_LOG:DARK_OAK_PLANKS);
            }
            int z=7+side*3;
            for(int x:new int[]{35,39,42}){
                p.post(x,11,z+side,12,BEAM);
                p.put(x,12,z+side,ADZE);
            }
            p.put(37,11,z,SPRUCE_PLANKS);
            p.stair(36,11,z,DARK_OAK_STAIRS,WEST);
            p.stair(38,11,z,DARK_OAK_STAIRS,EAST);
            p.put(37,12,z,SEA_PICKLE);
            p.put(42,12,z,OCHRE_FROGLIGHT);
            p.put(41,12,z,STAINED_GLASS.yellow());
            p.put(42,11,z-side,BOOKSHELF);
            p.put(40,12,z+side,SEA_LANTERN);
            p.put(38,11,7+side,SPRUCE_TRAPDOOR);
            p.put(40,10,7+side,BELL);
            p.put(36,10,7+side,ADZE);
            p.put(42,12,7+side,WOOL.red());
        }
        p.put(34,10,7,ADZE);
        p.across(35,10,7,42,SPRUCE_PLANKS);
        p.put(38,10,7,RUSSET);
        p.put(40,10,7,VERDIGRIS);
        p.across(26,3,7,30,BELL);
        p.put(28,3,7,HONEYCOMB_BLOCK);
    }

    /** The topsail drapes across the lower yard. The clew is torn and
     * luffing on a different side of each mast. */
    private static void squareSail(Stonework p,int mast,int foot,int peak,int span,boolean striped){
        p.post(mast,foot,7,peak,STRIPPED_SPRUCE_LOG);
        p.box(mast-1,peak-2,6,mast+1,peak-2,8,DARK_OAK_PLANKS);
        p.frame(mast-1,peak-1,6,mast+1,8,SPRUCE_FENCE);
        p.put(mast,peak,7,OCHRE_FROGLIGHT);
        int top=peak-3;
        for(int v=-span;v<=span;v++){
            int lean=(v*(mast==12?1:-1)+span+1)/2;
            int z=7+v;
            p.put(mast-lean,top,z,STRIPPED_DARK_OAK_LOG);
            p.put(mast-lean+1,top,z,RUSSET);
            int length=top-foot-2-Math.floorMod(v*7+mast,3);
            for(int i=1;i<=length;i++){
                if(v==1 && i>2 && i<6 || v==-2 && i>3 && mast!=23 || v==2 && i==4)continue;
                int belly=(int)Math.rint(Math.sin(Math.PI*i/(length+1))*2.8);
                int x=mast-lean-belly;
                int h=top-i;
                Block cloth=striped && Math.abs(v)%4<2?WOOL.white():(i<3 || Math.abs(v)==3) && !striped?WOOL.red():
                    i==length && v%3==0?WOOL.white():Math.abs(v)==span?WOOL.yellow():MAROON;
                p.put(x,h,z,cloth);
                if(i==1 || i==length || Math.abs(v)!=span)p.put(x+1,h,z,cloth);
                if(i==length && Math.floorMod(mast+v,4)==1)p.put(x,h-1,z,WOOL.red());
            }
        }
        for(int s:new int[]{-1,1}){
            p.rib(mast,peak-2,7+s,mast+2,foot+1,7+s*(span-1),IRON_BARS);
            p.put(mast,foot+1,7+s*2,ADZE);
        }
    }
}
