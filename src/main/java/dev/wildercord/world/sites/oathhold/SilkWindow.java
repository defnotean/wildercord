package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

import static dev.wildercord.world.sites.oathhold.FairLanterns.*;
import static dev.wildercord.world.sites.oathhold.FairPitch.Use.*;

/** A different silhouette, tools and counter for each craft. */
final class SilkWindow {
    private SilkWindow(){}
    private static Block color(int i){
        return switch(Math.floorMod(i,9)){
            case 0 -> WOOL.red();
            case 1 -> WOOL.orange();
            case 2 -> WOOL.green();
            case 3 -> WOOL.cyan();
            case 4 -> WOOL.blue();
            case 5 -> WOOL.pink();
            case 6 -> WOOL.yellow();
            case 7 -> WOOL.magenta();
            default -> WOOL.lightBlue();
        };
    }

    static void build(Stonework p,FairPitch q){
        Block dye=color(q.dye());
        if(q.use()==ARCH){
            portico(p,q,dye);
        }else if(q.use()==ORANGE){
            citrus(p,q);
        }else{
            for(int s:SIDES){
                var a=p.facade(7*s,0,5,SOUTH);
                Block cloth=s<0?dye:color(q.dye()+3);
                switch(q.use()){
                    case KITES -> {
                        tent(a,cloth,false);
                        for(int i:new int[]{-3,0,3}){
                            a.post(i,1,-3,6,BAMBOO_PLANKS);
                            if(i!=0)a.put(i,5,-2,color(q.dye()+i));
                        }
                        a.put(-3,1,3,CARTOGRAPHY_TABLE);
                        a.put(0,1,3,FLETCHING_TABLE);
                        a.put(3,1,3,LOOM);
                        a.put(3,2,3,POTTED_BAMBOO);
                    }
                    case POTTERY, GLASS -> kiln(a,q.use()==FairPitch.Use.GLASS,s,cloth);
                    case SAFFRON, SUGAR -> {
                        tent(a,cloth,s>0);
                        a.put(-1,1,-2,SMOKER);
                        a.put(0,1,-2,SMOKER);
                        a.put(1,1,-2,CRAFTING_TABLE);
                        for(int x=-3;x<=3;x++){
                            if(Math.abs(x)==3)a.put(x,2,3,q.use()==SUGAR?CAKE:x>0?POTTED_POPPY:POTTED_AZURE_BLUET);
                            if(x!=0)a.put(x,1,-3,x%2==0?PUMPKIN:HAY_BLOCK);
                        }
                        a.put(3,2,-3,LANTERN);
                    }
                    case TEAHOUSE -> garden(a,s,cloth);
                    case RIBBON -> silk(a,s,cloth);
                    default -> throw new AssertionError(q);
                }
            }
            if(q.dye()%2==0)flags(p,-13,13,10,10,dye);
            else{
                p.post(0,1,3,8,WOOD);
                p.across(-2,8,3,2,WOOD);
                for(int s:SIDES)p.lamp(2*s,7,3,3,false);
                p.put(0,9,3,LANTERN);
                banner(p,0,8,4,1,5,dye);
            }
        }
        p.put(0,0,9,GOLD);
        // Two brass studs bracket the sill of the sign painter's work.
        p.put(-12,1,10,GILDED_BLACKSTONE);
        p.put(-12,2,10,LANTERN);
        p.put(12,1,10,CHISELED_QUARTZ_BLOCK);
        p.put(12,2,10,LANTERN);
    }

    private static void table(Stonework p,Block shade){
        p.across(-4,1,3,4,SPRUCE_PLANKS);
        for(int sign:SIDES){
            p.put(4*sign,1,3,WOOD);
            p.put(4*sign,2,3,LANTERN);
            p.put(3*sign,1,-2,BARREL);
        }
        p.across(-2,1,3,2,shade);
    }

    private static void tent(Stonework p,Block shade,boolean reverse){
        table(p,shade);
        for(int s:SIDES)for(int v:new int[]{-3,3}){
            p.post(s*5,1,v,6,SPRUCE_FENCE);
            p.put(s*5,1,v,WOOD);
            p.put(s*5,6,v,GOLD);
        }
        for(int v=-4;v<=4;v++){
            int y=reverse?9-Math.abs(v)/2:10-(v+4)/2;
            for(int x=-6;x<=6;x++){
                Block b=Math.floorMod(x,4)<2?shade:SILK;
                p.put(x,y,v,b);
                if(v%2==0 || Math.abs(x)==6)p.put(x,y-1,v,b);
            }
        }
        p.across(-5,6,-3,5,WOOD);
        p.across(-5,6,3,5,WOOD);
        for(int x:new int[]{-3,3})p.lamp(x,5,3,1,false);
        if(!reverse){
            p.across(-5,7,-3,5,WOOD);
            for(int i:SIDES)p.post(i*5,8,-3,9,WOOD);
        }
    }

    private static void kiln(Stonework p,boolean glass,int sign,Block cloth){
        table(p,cloth);
        for(int s:SIDES){
            p.post(s*5,1,-3,10,EDGE);
            p.post(s*5,1,3,7,WOOD);
            p.put(s*5,2,3,LOW);
            p.along(s*5,7,-3,3,WOOD);
            p.put(s*5,8,3,GOLD);
        }
        for(int v=-4;v<=4;v++){
            int y=10-(v+4)/3;
            for(int i=-6;i<=6;i++){
                Block tile=v>0?i%4==0?SILK:cloth:glass?DARK:BRICKS;
                p.put(i,y,v,tile);
                if((v+4)%3==0 || v==4)p.put(i,y-1,v,tile);
            }
        }
        p.across(-5,7,3,5,WOOD);
        for(int x:new int[]{-3,3})p.lamp(x,6,3,2,false);
        for(int v=-3;v<0;v++){
            p.box(-2,1,v,2,4,v,BRICKS);
            p.across(-1,5,v,1,BRICKS);
        }
        p.box(-1,1,-1,1,2,-1,NIGHT);
        p.put(0,1,-1,SHROOMLIGHT);
        p.put(0,2,-1,FIREGLASS);
        p.box(-1,6,-3,1,12,-1,BRICKS);
        p.box(-1,12,-3,1,12,-1,NIGHT);
        p.put(0,13,-2,CAMPFIRE);
        p.put(-2,1,0,BLAST_FURNACE);
        p.put(2,1,0,glass?BLAST_FURNACE:STONECUTTER);
        p.put(3,1,1,STRIPPED_OAK_LOG);
        p.put(3,2,1,glass?GRINDSTONE:FLOWER_POT);
        for(int side:SIDES){
            p.post(4*side,1,0,6,WOOD);
            p.post(3*side,1,-3,4,BRICKS);
            p.put(3*side,5,-3,glass?side==sign?WATERGLASS:RUBY:DECORATED_POT);
            p.along(4*side,4,0,2,SPRUCE_SLAB);
            p.along(4*side,5,-3,0,SPRUCE_SLAB);
            p.put(4*side,5,1,glass?HONEY:DECORATED_POT);
            p.put(4*side,5,2,LANTERN);
        }
    }

    private static void garden(Stonework p,int s,Block cloth){
        p.box(-5,0,-3,5,0,3,BIRCH_PLANKS);
        for(int i:SIDES)for(int j:SIDES){
            p.post(4*i,1,3*j,7,EDGE);
            p.put(4*i,1,3*j,LOW);
            p.put(4*i,6,3*j,GOLD);
            p.put(4*i,7,3*j,WOOD);
        }
        for(int i:SIDES){
            p.across(-5,7,i*3,5,WOOD);
            p.along(4*i,7,-4,4,WOOD);
            p.lamp(2*i,6,3,2,false);
        }
        p.box(-6,8,-4,6,8,4,DARK);
        for(int i=0;i<4;i++){
            base(p,0,9+i,0,6-i,4-i,1,cloth);
            p.across(i-5,9+i,i-4,5-i,BOND);
            p.across(i-5,9+i,4-i,5-i,BOND);
        }
        p.box(-3,3,-3,3,6,-3,cloth);
        p.across(-3,4,-2,3,SPRUCE_SLAB);
        p.across(-3,6,-2,3,CHERRY_FENCE);
        for(int i=-3;i<=3;i++){
            if(i%2==0)p.put(i,5,-2,DECORATED_POT);
            else p.put(i,5,-2,i<0?POTTED_BAMBOO:POTTED_FERN);
        }
        p.across(-3,13,0,3,TEAL);
        for(int j:SIDES)p.put(3*j,14,0,GOLD);
        p.across(-3,1,-2,3,BARREL);
        p.put(s*2,2,-2,WATER_CAULDRON);
        p.put(-s*2,2,-2,POTTED_ALLIUM);
        p.across(-2,1,3,2,CHERRY_PLANKS);
        p.put(-2,2,3,LANTERN);
        p.put(2,2,3,CAKE);
        for(int i=-2;i<=2;i++)p.stair(i,1,5,BIRCH_STAIRS,SOUTH);
        for(int j:SIDES)p.put(j*2,1,4,CARPET.yellow());
    }

    private static void silk(Stonework p,int s,Block cloth){
        tent(p,cloth,true);
        p.across(-4,1,-2,4,LOOM);
        for(int x=-4;x<=4;x++){
            p.post(x,2,-2,3+Math.floorMod(x+s,3),color(x+s));
        }
        for(int i:SIDES){
            p.put(i*3,2,3,color(i-s));
            p.put(i*3,3,3,FLOWER_POT);
        }
    }

    private static void citrus(Stonework p,FairPitch q){
        for(int s:SIDES){
            grove(p,s*10,5,9,q.dye()+s);
            var a=p.facade(6*s,0,5,SOUTH);
            a.across(-2,1,3,2,WOOD);
            a.put(s*2,2,3,LANTERN);
            a.put(-s*2,1,1,COMPOSTER);
            a.put(-s*2,1,0,BARREL);
            a.put(-s*2,2,0,FLOWER_POT);
        }
        p.box(-2,1,3,2,1,5,RED_SANDSTONE);
        p.box(-1,1,4,1,1,4,WATER);
        p.post(0,2,4,4,TEAL);
        p.put(0,5,4,SEA_LANTERN);
        p.put(0,6,4,CUT_COPPER_SLAB.waxed().exposed());
        flags(p,-13,13,9,12,WOOL.orange());
    }

    private static void portico(Stonework p,FairPitch q,Block color){
        for(int v:new int[]{9,18}){
            for(int s:SIDES){
                int u=12*s;
                p.post(u,1,v,21,LOW);
                p.post(u,4,v,15,QUARTZ_PILLAR);
                p.put(u,3,v,GOLD);
                p.put(u,15,v,GOLD);
            }
            p.across(-12,16,v,12,BOND);
            for(int i=-11;i<=11;i++){
                int height=10+profile(i,12,5);
                p.post(i,height,v,16,PALE);
                p.put(i,height,v,WHITE);
                if(i%4==0)p.post(i,17,v,18,GOLD);
            }
        }
        for(int s:SIDES){
            var a=p.facade(12*s,0,13,s<0?WEST:EAST);
            for(int z=-1;z<=1;z++)mould(a,0,1,z,4,6,4,z==0?TEAL:BOND);
            a.across(-5,11,0,5,PALE);
            a.lamp(0,10,0,4,false);
            for(int u=-4;u<=5;u++)a.post(u,12,0,17,MID);
            banner(a,0,15,1,2,7,color);
            a.across(-4,16,1,4,WOOD);
            a.put(0,17,1,LIT);
            a.across(-4,18,0,5,TEAL);
        }
        p.box(-13,16,9,13,16,18,TEAL);
        for(int v:new int[]{9,18}){
            for(int i=-12;i<=12;i++){
                p.put(i,17,v,i%4==0?CHISELED_QUARTZ_BLOCK:PALE);
                if(i%4==0)p.put(i,18,v,LANTERN);
            }
            p.put(0,16,v,GOLD);
        }
        for(int x:new int[]{-6,0,6})p.lamp(x,15,13,4,false);
        for(int s:SIDES){
            var a=p.facade(6*s,0,4,SOUTH);
            a.box(-4,1,-1,4,1,0,SPRUCE_PLANKS);
            a.put(0,2,0,POTTED_AZALEA);
            a.put(s*3,2,0,LANTERN);
            for(int x=-3;x<=3;x++)a.stair(x,1,3,SPRUCE_STAIRS,SOUTH);
        }
    }
}
