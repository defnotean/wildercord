package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** The walks are the edge between neighboring courts. Leave the
 * center on each side free from planters where the falls stairs land. */
final class Portico {
    private Portico(){}

    static void paths(Stonework p){
        // The lip of the crosswalk shares its height with the last
        // north gate tread. Leave the fifteen stair blocks in place.
        line(p,-180,-206,180,-206,MINT,true);
        line(p,-181,-201,-34,-201,OrderKeep.MAROON);
        line(p,-178,-189,-95,-189,TEAL);
        line(p,36,-184,122,-184,TEAL);
        line(p,41,-156,118,-156,TEAL);
        line(p,77,-166,77,-151,TEAL);
        line(p,115,-205,115,-54,TEAL);
        line(p,42,-194,42,-99,SKY);
        line(p,-178,-207,-178,-55,OrderKeep.MAROON);
        line(p,181,-207,181,-56,SKY);
        line(p,-179,-95,-97,-95,OrderKeep.MAROON);
        line(p,-179,-52,-143,-52,OrderKeep.MAROON);
        line(p,161,-52,181,-52,SKY);
        for(int x:new int[]{-178,181}){
            int west=Math.min(x,x<0?-183:183),east=Math.max(x,x<0?-183:183);
            for(int z:new int[]{-198,-58})line(p,west,z,east,z,GOLD);
        }

        for(int x:new int[]{-151,-128,-110}){
            line(p,x,-197,x,-184,MINT);
        }
        // Break the hard edge of the round reading room with flower beds.
        for(int x:new int[]{51,62,95,106}){
            for(int i=-3;i<=3;i++){
                int z=-153;
                p.put(x+i,0,z,GRASS_BLOCK);
                p.put(x+i,1,z,i%2==0?BLUE_ORCHID:AZURE_BLUET);
                p.leaf(x+i,1,z-1,FLOWERING_AZALEA_LEAVES);
            }
            lamp(p,x+4,-153);
        }
        for(int x:new int[]{124,136,164,176}){
            WallGardens.tree(p,x,-202,x%3);
            for(int i=-3;i<=3;i++)p.stair(x+i,1,-199,BIRCH_STAIRS,NORTH);
        }
        for(int z=-195;z<=-63;z+=12){
            if(Math.abs(z+114)>9){
                lamp(p,119,z);
                for(int i=1;i<=7;i++){
                    p.put(119,0,z+i,GRASS_BLOCK);
                    if(i%3==0)p.put(119,1,z+i,AZURE_BLUET);
                    else p.leaf(119,1,z+i,AZALEA_LEAVES);
                }
            }
            if(z>-195 && Math.abs(z+95)>6){
                // The dining yard opens into the west arcade. Frame
                // the crossing instead of putting a hedge through it.
                if(z==-75){
                    lamp(p,-174,-77);
                    lamp(p,-174,-71);
                }else lamp(p,-174,z);
                for(int i=z==-75?5:1;i<8;i++){
                    p.put(-174,0,z+i,GRASS_BLOCK);
                    if(i==4)p.put(-174,1,z+i,POPPY);
                    else p.leaf(-174,1,z+i,FLOWERING_AZALEA_LEAVES);
                }
            }
        }
        for(int z:new int[]{-183,-160,-136,-112,-85,-68}){
            archway(p,-178,z,OrderKeep.MAROON);
            archway(p,115,z,TEAL);
        }
        for(int s:SIDES){
            lamp(p,77+5*s,-156);
            lamp(p,115+4*s,-98);
            for(int i=0;i<3;i++){
                lamp(p,s*(40+13*i),-211);
                lamp(p,s*(133+17*i),-211);
            }
        }
    }

    private static void line(Stonework p,int a,int b,int x,int z,Block ink){
        line(p,a,b,x,z,ink,false);
    }

    private static void line(Stonework p,int a,int b,int x,int z,Block ink,boolean overFlight){
        for(int u=a;u<=x;u++)for(int v=b;v<=z;v++)for(int i=-3;i<=3;i++){
            if(overFlight && i==-3 && Math.abs(u)<=7)continue;
            int j=Math.abs(i);
            int k=Math.floorMod(u+v,8);
            Block tile=j==3?k==0?GOLD:ink:j==2?PALE:
                i==0 && k==0?LIT:k%3==0?CALCITE:BOND;
            p.put(a==x?u+i:u,0,b==z?v+i:v,tile);
        }
    }

    private static void lamp(Stonework p,int x,int z){
        p.put(x,0,z,LOW);
        p.post(x,1,z,2,CHISELED_QUARTZ_BLOCK);
        p.put(x,3,z,GOLD);
        p.put(x,4,z,LANTERN);
    }

    private static void archway(Stonework p,int x,int z,Block color){
        for(int i=-1;i<=1;i++){
            mould(p,x,1,z+i,3,5,3,i==0?color:WHITE);
            for(int s:SIDES){
                p.put(x+3*s,1,z+i,LOW);
                p.put(x+3*s,5,z+i,GOLD);
                p.put(x+3*s,6,z+i,color);
                p.leaf(x+3*s,7,z+i,FLOWERING_AZALEA_LEAVES);
            }
        }
        p.lamp(x,8,z,3,false);
        for(int i=-2;i<=2;i++)p.leaf(x+i,7+profile(i,3,3),z,FLOWERING_AZALEA_LEAVES);
        p.put(x,11,z,GOLD);
        p.put(x,12,z,END_ROD);
    }
}
