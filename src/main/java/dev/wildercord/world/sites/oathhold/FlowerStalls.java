package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** Light canvas facing the tow street, tall espaliered trees against
 * the masonry, and small benches among the flowers by the lower bowls. */
final class FlowerStalls {
    private FlowerStalls(){}
    static void row(Stonework p,int s,boolean east){
        Block cloth=s>0?(east?WOOL.yellow():WOOL.red()):(east?WOOL.lightBlue():WOOL.green());
        for(int u=23;u<=61;u++){
            int x=u*s;
            p.post(x,1,4,20,east?MID:LOW);
            p.put(x,0,6,TEAL);
            p.put(x,0,15,(u%5)==0?LIT:east?MINT:COPPER);
            p.put(x,0,21,LOW);
            p.put(x,0,22,u%7==0?GOLD:PALE);
            if(u>=34 && u<=55)continue;
            for(int v=16;v<21;v++){
                int k=OathholdOrigin.hash(x,s,v);
                p.put(x,0,v,GRASS_BLOCK);
                if(v==19 || v==20)p.leaf(x,1,v,k<32?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
                else p.put(x,1,v,k<33?ALLIUM:k<65?WHITE_TULIP:k<90?BLUE_ORCHID:AZURE_BLUET);
            }
        }
        for(int u:new int[]{29,53,79}){
            WallGardens.tree(p,s*u,17,east?0:2);
            for(int i=-2;i<=2;i++)p.stair(s*u+i,1,21,CHERRY_STAIRS,NORTH);
            p.put(s*u,1,21,CHERRY_PLANKS);
            p.put(s*u,2,21,LANTERN);
        }
        for(int u:new int[]{25,32,56,61}){
            for(int v:new int[]{14,21}){
                p.post(s*u,1,v,2,CHISELED_QUARTZ_BLOCK);
                p.put(s*u,3,v,GOLD);
                p.put(s*u,4,v,LANTERN);
            }
        }
        for(int i:new int[]{27,58}){
            WallGardens.tree(p,s*i,9,east?1:0);
            for(int j=-3;j<=3;j++)p.stair(s*i+j,1,6,BIRCH_STAIRS,NORTH);
        }
        // A clear route passes between the back of the canopy and the
        // cistern to reach the reading room behind the two waterfalls.
        for(int x=22;x<=31;x++){
            if(x==27)continue;
            p.put(s*x,0,7,BOND);
        }
        for(int u:new int[]{28,40,52}){
            int x=u*s;
            mould(p,x,9,6,6,5,5,BOND);
            p.across(x-6,20,6,x+6,PALE);
            p.across(x-6,21,6,x+6,east?TEAL:BRASS);
            p.post(x,12,6,18,QUARTZ_PILLAR);
            p.put(x,15,6,LIT);
            p.put(x,16,6,GOLD);
            for(int j:SIDES){
                p.post(x+j*4,10,5,15,MINT);
                p.post(x+j*2,12,5,17,GOLD);
            }
            p.put(x,19,7,GOLD);
            p.lamp(x,18,7,3,false);
        }
        booth(p.facade(s*38,0,10,SOUTH),s<0?0:1,cloth,east);
        booth(p.facade(s*49,0,10,SOUTH),2,cloth,east);
        p.across(57*s-1,0,18,57*s+1,BOND);
        p.across(57*s-1,1,18,57*s+1,AIR);
        p.across(57*s-1,1,19,57*s+1,AIR);
        p.across(57*s-1,1,20,57*s+1,AIR);
        for(int j=-2;j<=2;j++)p.stair(s*41+j,1,20,BIRCH_STAIRS,SOUTH);
        p.across(s*41-2,1,18,s*41+2,BIRCH_PLANKS);
        p.put(s*41,2,18,CAKE);
        p.put(s*41+1,2,18,FLOWER_POT);
        p.put(s*41-2,2,18,LANTERN);
    }

    private static void booth(Stonework p,int kind,Block color,boolean east){
        for(int s:SIDES)for(int v:new int[]{-3,1}){
            p.post(s*5,1,v,6,STRIPPED_OAK_LOG);
            p.put(s*5,1,v,LOW);
            p.put(s*5,6,v,GOLD);
        }
        for(int z=-4;z<=3;z++){
            int y=9-(z+4)/2;
            for(int u=-5;u<=5;u++){
                Block b=(u+6)%3==1?WOOL.white():color;
                p.put(u,y,z,b);
                if(z%2==0 || z==3)p.put(u,y-1,z,b);
            }
        }
        p.across(-5,7,1,5,STRIPPED_OAK_LOG);
        p.across(-5,7,-3,5,STRIPPED_OAK_LOG);
        for(int s:SIDES)p.lamp(s*3,6,1,2,false);
        p.across(-4,1,0,4,SPRUCE_PLANKS);
        p.across(-4,1,-3,4,BARREL);
        for(int u=-4;u<=4;u++){
            var b=switch(kind){
                case 0 -> u==2?FURNACE:u%3==0?CAKE:u%3==1?MELON:CARVED_PUMPKIN;
                case 1 -> switch(u%3){
                    case 0 -> POTTED_BLUE_ORCHID;
                    case 1 -> POTTED_LILY_OF_THE_VALLEY;
                    default -> POTTED_ALLIUM;
                };
                default -> east?(u%2==0?LOOM:WOOL.blue()):(u%3==0?ANVIL:SMITHING_TABLE);
            };
            p.put(u,2,-3,b);
            if(u%2!=0 || u==0)p.put(u,2,0,u%2==0?LANTERN:b);
        }
        if(kind==2)p.put(2,1,0,AIR);
    }

    static void shade(Stonework p,boolean east){
        for(int i=-83;i<=83;i++){
            boolean tower=Math.abs(i+(east?16:-16))<=13 || Math.abs(i)>79;
            int end=tower?28:33;
            p.along(i,0,28,end,PALE);
            if(tower || Math.abs(i)<=8)continue;
            for(int v=31;v<=end;v++){
                p.put(i,0,v,GRASS_BLOCK);
                int k=OathholdOrigin.hash(i,53,v);
                if(v!=31 || k<17)p.leaf(i,1,v,k<45?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
                else p.put(i,1,v,k<40?AZURE_BLUET:k<70?ALLIUM:WHITE_TULIP);
            }
            if(i%5==0)p.leaf(i,2,32,FLOWERING_AZALEA_LEAVES);
        }
        for(int s:SIDES){
            for(int j:new int[]{39,57,73}){
                int x=s*j;
                for(int r:SIDES){
                    for(int v:new int[]{29,33}){
                        p.post(x+5*r,1,v,6,STRIPPED_DARK_OAK_LOG);
                        p.put(x+5*r,1,v,LOW);
                        p.put(x+5*r,5,v,GOLD);
                    }
                    p.along(x+5*r,6,29,33,DARK_OAK_PLANKS);
                    p.put(x+5*r,2,28,CHISELED_QUARTZ_BLOCK);
                    p.put(x+5*r,1,28,LOW);
                    p.put(x+5*r,3,28,LANTERN);
                    for(int i=2;i<=4;i++)p.stair(x+i*r,1,30,SPRUCE_STAIRS,SOUTH);
                    p.lamp(x+r*3,5,29,2,false);
                }
                p.across(x-6,6,29,x+6,SPRUCE_PLANKS);
                p.across(x-6,6,33,x+6,SPRUCE_PLANKS);
                p.across(x-1,1,30,x+1,SPRUCE_PLANKS);
                p.put(x,2,30,POTTED_ALLIUM);
                for(int i=-6;i<=6;i++){
                    int k=OathholdOrigin.hash(i,82,x);
                    if(i%2==0)p.along(x+i,7,29,33,SPRUCE_PLANKS);
                    for(int v=29;v<=33;v++)if((v+i)%2==0 || k<72 || v==29 || v==33)
                        p.leaf(x+i,7,v,k<35?CHERRY_LEAVES:FLOWERING_AZALEA_LEAVES);
                    for(int j1=0;j1<=k%3;j1++)p.leaf(x+i,7-j1,28,k<35?CHERRY_LEAVES:AZALEA_LEAVES);
                    if(k<32)p.put(x+i,6-k%3,28,HANGING_ROOTS);
                }
            }
        }
        for(int s:SIDES){
            for(int i=2;i<=6;i++)p.stair(i*s,1,31,CHERRY_STAIRS,SOUTH);
            p.post(7*s,1,31,2,BOND);
            p.put(7*s,3,31,LANTERN);
        }
        p.across(-1,1,31,1,CHERRY_PLANKS);
        p.put(0,2,31,CAKE);
    }
}
