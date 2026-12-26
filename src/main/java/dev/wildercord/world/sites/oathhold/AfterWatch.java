package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** Tea room for the old watch, facing the practice yard. */
final class AfterWatch {
    private AfterWatch(){}

    static void build(Stonework p){
        for(int x=-65;x<=65;x++){
            for(int z=-9;z<=9;z++){
                int u=Math.abs(x),v=Math.abs(z);
                int k=OathholdOrigin.hash(x,5,z);
                Block b=v==8 || u==64?LOW:v==7 || u==63?MINT:
                    v==0 && u%8==0?GOLD:v<2?BOND:k<36?SMOOTH_STONE:PALE;
                if(u>16 && u<61 && v>=4 && v<=6 && u%22>3){
                    b=GRASS_BLOCK;
                    if(v==6)p.leaf(x,1,z,AZALEA_LEAVES);
                    else p.put(x,1,z,k<15?POPPY:k<50?RED_TULIP:k<71?WHITE_TULIP:FLOWERING_AZALEA);
                }
                p.put(x,0,z,b);
            }
        }
        for(int s:SIDES){
            for(int i:new int[]{19,29,39,50,59}){
                WallGardens.tree(p,s*i,-5,i%2==0?1:0);
                if(i>19 && i<59){
                    WallGardens.tree(p,s*i,5,i%3==0?0:1);
                    for(int j=-2;j<=2;j++)p.stair(s*i+j,1,2,CHERRY_STAIRS,SOUTH);
                }
            }
            for(int i:new int[]{21,42,62}){
                var a=p.facade(s*i,0,0,s>0?EAST:WEST);
                for(int z=-1;z<=1;z++){
                    mould(a,0,1,z,3,4,3,z==0?LOW:BOND);
                    for(int u:SIDES){
                        a.put(3*u,2,z,MID);
                        a.put(3*u,5,z,GOLD);
                        a.leaf(3*u,6,z,FLOWERING_AZALEA_LEAVES);
                    }
                }
                a.lamp(0,7,0,2,false);
                for(int u=-2;u<=2;u++)a.leaf(u,6+profile(u,3,3),0,CHERRY_LEAVES);
                a.put(0,10,0,GOLD);
                a.put(0,11,0,END_ROD);
            }
            StoneVigil.statuette(p,s*56,0,5,NORTH);
            StoneVigil.statuette(p,s*17,0,5,NORTH);
        }
        tea(p);
    }

    private static void tea(Stonework p){
        var cedar=STRIPPED_DARK_OAK_LOG;
        p.box(-14,0,-6,14,0,6,BIRCH_PLANKS);
        for(int s:SIDES){
            for(int x=-14;x<=14;x+=7){
                p.post(x,1,6*s,8,cedar);
                p.put(x,1,6*s,CHISELED_DEEPSLATE);
                p.put(x,6,6*s,GOLD);
                p.put(x,7,6*s,OrderKeep.MAROON);
                p.along(x,8,-7,7,cedar);
                for(int j:SIDES)p.corbel(x+j,6,6*s,DARK_OAK_STAIRS,j>0?WEST:EAST);
            }
            p.across(-14,7,s*6,14,cedar);
            for(int x:new int[]{-10,-4,4,10})p.lamp(x,6,6*s,2,false);
            for(int z=-2;z<=2;z++)p.stair(11*s,1,z,SPRUCE_STAIRS,s<0?WEST:EAST);
            for(int z=-4;z<=4;z++)p.put(s*8,1,z,CARPET.red());
        }
        for(int z=-8;z<=8;z++){
            int y=13-Math.min(4,Math.abs(z)/2);
            if(Math.abs(z)==8)y++;
            p.box(-16,y-1,z,16,y,z,DARK);
            p.across(-16,y,z,16,z%4==0?TEAL:MINT);
            for(int x:new int[]{-16,-14,0,14,16}){
                p.put(x,y,z,x==0 || Math.abs(x)==14?TEAL:COPPER_ROSE);
                if(Math.abs(z)==8)p.put(x,y+1,z,GOLD);
                if(Math.abs(x)==14)p.post(x,9,z,y-2,cedar);
            }
        }
        for(int s:SIDES){
            p.put(s*16,14,0,GOLD);
            p.put(s*16,15,0,END_ROD);
            p.across(-15,9,7*s,15,cedar);
            p.across(-15,9,8*s,15,cedar);
            p.box(5*s-1,1,-5,5*s+1,1,-4,DARK_OAK_PLANKS);
            p.put(5*s,2,-5,WATER_CAULDRON);
            p.put(5*s,2,-4,FLOWER_POT);
            p.put(6*s,2,-4,POTTED_AZALEA);
            p.put(4*s,2,-5,CAKE);
            p.put(4*s,2,-4,LANTERN);
            for(int i=-3;i<=3;i++){
                p.stair(i,1,3*s,SPRUCE_STAIRS,s<0?NORTH:SOUTH);
                p.put(i,1,s,DARK_OAK_PLANKS);
                p.put(i,2,s,i%2==0?FLOWER_POT:CAKE);
            }
        }
        p.across(-3,1,0,3,DARK_OAK_PLANKS);
        for(int i:new int[]{-3,0,3})p.put(i,2,0,i==0?POTTED_POPPY:LANTERN);
        p.stair(4,1,0,CHERRY_STAIRS,EAST);
        p.put(3,2,0,FLOWER_POT);
        p.post(0,9,0,12,cedar);
        panier(p,0,7,0,3);
    }
}
