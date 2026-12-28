package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** A continuous route for the wing makers, from paper and silk at the
 * stairs to the lamp frames behind the choir. Clipped after both
 * neighbouring halls so the inlaid work doesn't vanish at the door. */
final class MothLoft {
    private MothLoft(){}
    record Enamel(Block dark,Block thread,Block silk,Block petal){}
    static final Enamel[] WORK={
        new Enamel(CONCRETE.purple(),CONCRETE.magenta(),STAINED_GLASS.purple(),POTTED_ALLIUM),
        new Enamel(RED_NETHER_BRICKS,CONCRETE.orange(),FIREGLASS,POTTED_ORANGE_TULIP),
        new Enamel(NETHER_BRICKS,CONCRETE.red(),RUBY,POTTED_POPPY),
        new Enamel(DARK_PRISMARINE,TEAL,STAINED_GLASS.cyan(),POTTED_AZURE_BLUET),
        new Enamel(INDIGO,CONCRETE.lightBlue(),WATERGLASS,POTTED_BLUE_ORCHID),
        new Enamel(BLUE,SKY,AZURE,POTTED_CORNFLOWER),
        new Enamel(TEAL,PRISMARINE,STAINED_GLASS.lightBlue(),POTTED_LILY_OF_THE_VALLEY),
        new Enamel(CONCRETE.green(),CONCRETE.lime(),STAINED_GLASS.lime(),POTTED_FERN)
    };
    static final CivicPlan PLAN=new CivicPlan(MothLoft::build,true);
    private static void build(Stonework p){
        paperWalk(p);
        candleWalk(p);
        hangingGlass(p);
        laceWalk(p);
        nave(p);
    }

    private static void silkRoad(Stonework p,int lo,int hi,int wide,Enamel e){
        for(int u=lo;u<=hi;u++){
            int k=abs(floorMod(u+5,10)-5);
            for(int d=-wide;d<=wide;d++){
                int v=abs(d),r=v+k;
                Block c=v==wide?k==0?GOLD:k==4?BRASS:e.dark:
                    r==0?LIT:r==1?GOLD:r==2?e.thread:r==3?WHITE:k==5 && v==1?BRASS:
                    v==0 && k==4?e.dark:((u+v)&1)==0?PALE:BOND;
                p.put(u,0,d,c);
            }
        }
    }

    private static void paperWalk(Stonework p){
        // Stitch the broad, plain pavement between the two stair landings.
        for(int i=0;i<3;i++){
            int lo=new int[]{12,88,157}[i],hi=new int[]{72,143,179}[i];
            silkRoad(p.facade(0,0,-52,SOUTH),lo,hi,1,WORK[i]);
        }
        for(int j=0;j<4;j++){
            int x=new int[]{18,53,102,122}[j];
            Enamel e=WORK[j];
            var desk=p.facade(x,0,-56,SOUTH);
            bench(desk,e,j);
            // Raised indigo cord with paper pendants. Gaps stay open to the rose court and the two main stairs.
            for(int s:SIDES){
                int u=x+4*s;
                p.post(u,1,-56,6,STRIPPED_DARK_OAK_LOG);
                p.put(u,1,-56,LOW);
                p.put(u,5,-56,GOLD);
                p.put(u,7,-56,e.thread);
                p.rib(u,7,-56,u,9,-54,MINT);
                p.along(u,9,-54,-50,MINT);
                p.lamp(u,8,-50,3,false);
            }
            p.across(x-4,8,-56,x+4,GOLD);
            for(int u=-4;u<=4;u++){
                int v=8+abs(u)/3;
                p.along(x+u,v,-56,-54,e.thread);
                p.along(x+u,v+1,-56,-54,e.silk);
                p.put(x+u,v,-53,abs(u)%2==0?e.dark:GOLD);
                if(u%2==0)p.put(x+u,v-1,-53,e.thread);
                p.put(x+u,7-abs(u)%2,-50,u==0?LIT:abs(u)==3?e.thread:GOLD);
            }
            p.across(x-4,9,-51,x+4,CHERRY_WOOD);
            p.across(x-3,8,-50,x+3,MINT);
            for(int u=-3;u<=3;u++){
                if(u%2!=0)p.put(x+u,7,-50,COPPER_ROSE);
                if(u%2==0)continue;
                p.post(x+u,7,-51,8,IRON_CHAIN);
                p.put(x+u,6,-51,e.silk);
                p.put(x+u,5,-51,u==1?PEARLESCENT_FROGLIGHT:e.thread);
                p.put(x+u,4,-51,e.silk);
            }
        }
        for(int i=0;i<5;i++){
            int x=new int[]{39,63,97,120,130}[i];
            var a=p.facade(x,0,-50,NORTH);
            for(int j=-2;j<=2;j++){
                a.put(j,1,0,j%2==0?STRIPPED_BAMBOO_BLOCK:CHERRY_PLANKS);
                if(j==0)a.put(j,2,0,LANTERN);
                else if(j%2==0)a.put(j,2,0,WORK[i+2].petal);
                else a.leaf(j,2,0,FLOWERING_AZALEA_LEAVES);
            }
        }
        // Twin pergolas over the two rows of flower beds. A clear centre
        // keeps the clock, main window and gate in a single view.
        for(int s:SIDES){
            int cx=150+16*s;
            var f=p.facade(cx,0,-66,SOUTH);
            for(int u:SIDES){
                for(int v:SIDES){
                    f.post(6*u,1,v*9,8,QUARTZ_PILLAR);
                    f.put(6*u,2,v*9,CHISELED_QUARTZ_BLOCK);
                    f.put(6*u,7,v*9,GOLD);
                    f.rib(6*u,8,v*9,3*u,10,v*9,CHERRY_WOOD);
                    f.rib(3*u,10,v*9,0,11,v*9,CHERRY_WOOD);
                }
                for(int j=-11;j<=11;j++){
                    f.put(u*6,8,j,CHERRY_WOOD);
                    for(int m=0;m<3;m++)f.leaf((u*(m+5)),9+floorMod(m+j,2),j,
                        (j+m)%4==0?FLOWERING_AZALEA_LEAVES:CHERRY_LEAVES);
                    if(j%5==0)f.lamp(6*u,7,j,3,false);
                }
            }
            for(int v:SIDES){
                f.across(-5,8,v*9,5,COPPER_ROSE);
                f.across(-3,9,v*9,3,STAINED_GLASS.pink());
                f.across(-1,10,v*9,1,GOLD);
                f.lamp(0,7,v*9,3,false);
            }
        }
    }

    // A narrow hearth over which the copperworkers stretch each piece of silk.
    private static void bench(Stonework p,Enamel e,int craft){
        for(int i=-3;i<=3;i++){
            p.put(i,1,0,abs(i)==3?CHISELED_TUFF_BRICKS:STRIPPED_CHERRY_LOG);
            if(i%2!=0)p.put(i,2,0,i<0?e.petal:i==1?LANTERN:POTTED_FLOWERING_AZALEA);
            if(abs(i)==2){
                p.put(i,2,0,e.thread);
                p.put(i,3,0,abs(craft)%2==0?BIRCH_SLAB:e.silk);
            }
            p.put(i,0,1,i%2==0?e.dark:e.thread);
        }
        p.put(0,2,0,craft%2==1?LIT:CHISELED_QUARTZ_BLOCK);
        p.put(0,3,0,e.petal);
    }

    // The cloister sits above the city wall. Replace blank panels with
    // little jewel windows. The last bay frames the stair landing.
    private static void candleWalk(Stonework p){
        var path=p.facade(181,0,0,WEST);
        silkRoad(path,-201,-68,2,WORK[3]);
        int[] places={-74,-93,-110,-128,-146,-164,-182,-198};
        for(int j=0;j<8;j++){
            var e=WORK[j];
            int z=places[j];
            var bay=p.facade(181,0,z,WEST);
            boolean stair=z==-198;
            for(int i=-5;i<=5;i++){
                int w=abs(i);
                // Original wall at local -3. A leaded leaf at eye level,
                // with the roofs of the lower wards visible behind it.
                if(stair){
                    // Face the full eleven treads. The leaded leaf rises
                    // above the landing and the arch rests on the rails.
                    bay.post(i,1,-3,4,AIR);
                    bay.put(i,5,-3,w%2==0?GOLD:TEAL);
                    bay.put(i,6,-3,w==0?LIT:w==5?e.dark:e.silk);
                    bay.put(i,7,-3,w==0?e.thread:w%2==1?GOLD:TEAL);
                }else if(w<4){
                    bay.put(i,1,-3,w==0?e.thread:e.dark);
                    bay.put(i,2,-3,w%2==0?e.silk:PEARL);
                    bay.put(i,3,-3,w==0?LIT:w==1?GOLD:e.silk);
                    bay.put(i,4,-3,w==0?e.dark:w==1?e.thread:GOLD);
                }
                if(!stair)bay.put(i,5,-3,w%2==0?TEAL:GOLD);
                if(!stair && w>=4){
                    bay.post(i,1,-3,5,w==5?MINT:WHITE);
                    bay.put(i,2,-3,e.dark);
                }
                if(w<=3){
                    bay.put(i,1,3,w==0?e.thread:LOW);
                    bay.put(i,2,3,w==0?LIT:w==3?e.petal:w==1?e.silk:MOSS_BLOCK);
                    if(w==2)bay.put(i,3,3,e.petal);
                }
            }
            for(int s:SIDES){
                if(stair){
                    bay.post(s*6,1,-3,7,TEAL);
                    bay.put(s*6,4,-3,GOLD);
                    bay.put(s*6,7,-3,LIT);
                }
                bay.post(s*4,5,-3,8,e.dark);
                bay.post(s*4,1,3,7,BOND);
                bay.put(s*4,2,3,GOLD);
                bay.put(s*4,5,3,e.thread);
                bay.rib(s*4,6,3,s*4,9,0,TEAL);
                bay.rib(s*4,6,-3,s*4,9,0,TEAL);
                bay.put(s*4,10,0,GOLD);
                bay.lamp(s*4,8,0,3,j%2==0);
            }
            for(int u=-3;u<=3;u++)for(int v=-3;v<=3;v++){
                int rise=10-abs(v);
                bay.put(u,rise,v,u%3==0?GOLD:v==0?PEARL:abs(u)==abs(v)?e.thread:e.silk);
                if(abs(u)==2 && abs(v)==3){
                    bay.leaf(u,6,v,AZALEA_LEAVES);
                    bay.leaf(u,5,v,FLOWERING_AZALEA_LEAVES);
                }
            }
            bay.post(0,8,0,9,IRON_CHAIN);
            bay.put(0,7,0,e.thread);
            bay.put(0,6,0,LIT);
            bay.put(0,5,0,e.silk);
        }
    }

    private static void hangingGlass(Stonework p){
        silkRoad(p.facade(0,0,-210,SOUTH),43,179,1,WORK[6]);
        // Conservatories above the north rail with a gap for the lookout.
        int[] xs={50,77,99,128,148,170};
        for(int i=0;i<xs.length;i++){
            int x=xs[i];
            var e=WORK[i+2];
            var f=p.facade(x,0,-213,SOUTH);
            for(int u=-6;u<=6;u++){
                f.put(u,0,0,MINT);
                f.put(u,1,0,abs(u)%4==0?e.dark:WHITE);
                if(abs(u)==6){
                    f.post(u,1,0,9,TEAL);
                    f.put(u,3,0,LIT);
                    f.put(u,8,0,GOLD);
                    f.rib(u,7,0,u,9,2,COPPER);
                    f.along(u,9,2,5,COPPER);
                    f.lamp(u,8,5,3,false);
                    continue;
                }
                if(abs(u)%4==0)f.put(u,2,0,e.petal);
                else if(abs(u)==3)f.put(u,2,0,LANTERN);
                else f.leaf(u,2,0,AZALEA_LEAVES);
                int arch=9+(6-abs(u))/2;
                for(int v=-1;v<=2;v++){
                    f.put(u,arch,v,v==-1 || v==2?abs(u)%3==0?GOLD:TEAL:abs(u)%3==0?e.thread:e.silk);
                    f.put(u,arch-1,v,abs(u)==5 || u%2==0?MINT:PEARL);
                }
                f.put(u,9,5,abs(u)%2==0?e.dark:GOLD);
                if(u%4==0)f.lamp(u,8,5,3,i%2!=0);
                else if(abs(u)!=5){
                    f.leaf(u,8,5,AZALEA_LEAVES);
                    f.leaf(u,7,5,FLOWERING_AZALEA_LEAVES);
                }
            }
            // A flower on the leading edge of each greenhouse.
            for(int u=-3;u<=3;u++){
                f.post(u,5,0,9,e.silk);
                f.put(u,5,0,e.dark);
                f.put(u,6,0,abs(u)<2?GOLD:e.thread);
                f.put(u,7,0,u==0?LIT:abs(u)==2?e.thread:PEARL);
                f.put(u,8,0,abs(u)<2?GOLD:e.thread);
            }
            f.across(-5,4,0,5,CHERRY_WOOD);
            for(int s:SIDES)f.post(s*5,2,0,8,CHERRY_WOOD);
        }
    }

    private static void laceWalk(Stonework p){
        // The two north-south workshops use different profiles. Dyed
        // threads loop from the west frames. East frames hold a cut wing.
        for(int j=0;j<8;j++){
            var e=WORK[j];
            int z=-93-14*j;
            var f=p.facade(39,0,z,EAST);
            for(int s:SIDES){
                f.post(4*s,1,0,6,STRIPPED_SPRUCE_LOG);
                f.put(4*s,2,0,GOLD);
                f.put(4*s,7,0,MINT);
                f.rib(4*s,7,0,2*s,8,2,TEAL);
                f.rib(2*s,8,2,0,8,3,COPPER_ROSE);
            }
            f.across(-4,6,0,4,GOLD);
            for(int u=-3;u<=3;u++){
                f.post(u,1,0,2+abs(u)%2,u%2==0?e.thread:e.dark);
                f.post(u,3+abs(u)%2,0,5,abs(u)%3==0?PEARL:e.silk);
                f.put(u,5,0,u%2==0?GOLD:WHITE);
            }
            f.lamp(0,7,3,3,true);
            int cz=new int[]{-62,-76,-94,-121,-145,-169,-193,-202}[j];
            var b=p.facade(111,0,cz,EAST);
            bench(b,e,j);
            for(int s:SIDES){
                b.post(4*s,1,0,6,BOND);
                b.put(4*s,4,0,GOLD);
                b.rib(4*s,6,0,0,8,0,TEAL);
            }
            for(int u=-2;u<=2;u++){
                b.put(u,5,0,u==0?LIT:abs(u)==1?e.thread:e.dark);
                b.put(u,6,0,u==0?BRASS:abs(u)==1?e.silk:e.thread);
            }
            b.rib(0,8,0,0,8,2,GOLD);
            b.lamp(0,7,2,3,false);
        }
    }

    private static void nave(Stonework p){
        // Candles, rosettes and bronze lamps come down to eye level.
        // No pillar, sill or seat in the five-block aisle.
        for(int j=0;j<8;j++){
            int z=-99-j*10;
            var e=WORK[j];
            for(int s:SIDES){
                int x=150+s*3;
                p.put(x,1,z+2,e.dark);
                p.put(x,2,z+2,GOLD);
                p.put(x,3,z+2,LANTERN);
                p.put(x,1,z-3,e.thread);
                p.put(x,2,z-3,e.petal);
                for(int i=4;i<12;i++){
                    p.put(150+s*i,0,z,e.dark);
                    p.put(150+s*i,0,z-1,i%3==1?e.thread:BRASS);
                }
                // Tall pendant with the eyes of the moth sewn in gold.
                int a=150+9*s;
                p.rib(150+s*13,21,z,a,21,z,COPPER);
                p.post(a,19,z,20,IRON_CHAIN);
                p.across(a-2,18,z,a+2,GOLD);
                p.panel(a-2,17,z,new Block[]{e.dark,e.thread,e.silk,GOLD,LIT,WHITE},
                    "03330",
                    "01210",
                    "22522",
                    "13131",
                    "14341",
                    "01310",
                    "10301",
                    "25052",
                    "01310",
                    "0 3 0");
                p.lamp(a,7,z,2,j%2==0);
                // Niches on the outer aisles, facing in, between shafts.
                var window=p.facade(150+s*20,0,z,s>0?WEST:EAST);
                for(int i=-2;i<=2;i++){
                    window.put(i,1,0,e.dark);
                    window.put(i,2,0,i==0?LIT:abs(i)==2?e.petal:e.silk);
                    window.put(i,0,1,GOLD);
                }
            }
        }
        for(int j=0;j<3;j++){
            int z=LoftWatch.altar(j);
            var e=WORK[j==0?1:j==1?6:0];
            for(int x=-2;x<=2;x++)for(int v=-3;v<=3;v++){
                int d=abs(x)+abs(v);
                if(d>3)continue;
                p.put(x+150,0,z+v,d==0?PEARLESCENT_FROGLIGHT:d==1?GOLD:d==2?e.thread:e.dark);
            }
        }
        for(int s:SIDES){
            // Floral standards just inside the doors and before the organ.
            for(int z:new int[]{-93,-174}){
                int u=150+6*s;
                p.post(u,1,z,4,CHISELED_QUARTZ_BLOCK);
                p.put(u,4,z,GOLD);
                for(int i=-3;i<=3;i++){
                    int y=6+abs(i);
                    p.rib(u,4,z,u+i,y,z,MINT);
                    p.put(u+i,y,z,i==0?LIT:abs(i)==2?RUBY:HONEY);
                    p.put(u+i,y+1,z,abs(i)%2==1?PEARLESCENT_FROGLIGHT:WATERGLASS);
                }
                p.put(u,3,z+1,TEAL);
                p.put(u,4,z+1,POTTED_FLOWERING_AZALEA);
            }
        }
    }
}
