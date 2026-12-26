package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

/** The last hearing takes place above the road, in full view of
 * the market. The tribunal can no longer close the doors on a child. */
final class FirstLight {
    private FirstLight(){}
    private static final Block RED=WOOL.red(),WINE=DYED_TERRACOTTA.red(),WOOD=STRIPPED_DARK_OAK_LOG;
    static final CivicPlan PLAN=new CivicPlan(FirstLight::square,true);
    static void place(OathholdCanvas c){
        if(!c.intersects(-47,663,47,698))return;
        PLAN.place(c);
        for(int s:SIDES){
            c.lecternBook(s*12,7,667,SOUTH,s<0?"Claim for Lost Hours":"A Request in Pencil",s<0?"The Exchange":"Nessa Plover",s<0?List.of(
                "The ward clock was right. If you live here you know it loses a minute a month. The clockmaker climbs up and gives the hand the tiniest nudge.",
                "The second dawn was six hours ahead. We named Nessa Plover as our debtor. None of us asked what she'd been doing all that time.",
                "I have had a word with her this morning. I have been a magistrate for thirty years and this is the first time I have had to look over a railing to do it."):List.of(
                "I would like to be paid in advance. There are two things I would like. One is to take the first lesson at the baths with my brother.",
                "The second is for the men setting up the supper to put the boards over the gaps in the stage. Last time I stood up here I could see all the way to the ground.",
                "If there is enough left I would also like a little bit of cheese wrapped in paper. The dog has been sitting here since five."));
        }
        c.lecternBook(31,1,670,SOUTH,"His Share","The bread seller",List.of(
            "I sent the six hours of money back twice. This time I bought flour, butter, salt and two cartloads of firewood. It was much harder to send back three hundred loaves.",
            "If you find the child who rang us awake, send her up to the balcony. The steps start at either end. If you see a man with a grey coat tell him his wife is at the silk house, west of the clock."));
        c.lecternBook(-31,1,670,SOUTH,"The Last Pair","Lou",List.of(
            "Everyone knows how to dance it. Two steps apart, two steps together. The last pair turns and ducks under the arch.",
            "I had been making a pair of gloves for my Len all winter. When he got off the boat he was already wearing them. I followed the washing out of our kitchen and found three women taking turns to finish the thumbs."));
    }

    private static void square(Stonework p){
        hall(p);
        sun(p);
        dais(p);
        for(int s:SIDES){
            supper(p,s);
            outside(p,s);
        }
        for(int z=680;z<=698;z++)for(int x=-5;x<=5;x++){
            int u=abs(x),v=abs(z-689);
            Block b=u==5?DARK:(u+v)%3==0?PALE:BOND;
            if(u==4)b=v%4==0?LIT:BRASS;
            if(v<=4 && u<=4){
                if((u==0 || v==0) && u+v>1)b=BRASS;
                if(u==v && u>1 && u<4)b=GOLD;
                if(u+v==2)b=GOLD;
                if(u+v<2)b=u+v==0?LIT:HONEYCOMB_BLOCK;
                if(u+v==3)b=COPPER_ROSE;
            }
            p.put(x,0,z,b);
        }
    }

    private static void hall(Stonework p){
        p.box(-15,5,665,15,5,671,WOOD);
        p.box(-15,6,665,15,6,671,SPRUCE_PLANKS);
        p.box(-6,6,667,6,6,670,RED);
        p.across(-15,6,671,15,BRASS);
        p.across(-15,6,665,15,BRASS);
        for(int z:new int[]{665,671}){
            p.across(-15,7,z,15,DARK_OAK_FENCE);
            for(int x=-15;x<=15;x++){
                if(x%5==0){
                    p.put(x,7,z,WOOD);
                    p.put(x,8,z,LANTERN);
                }
                if(z==671){
                    p.put(x,5,z,abs(x)%4==0?GOLD:BRASS);
                    p.leaf(x,6,672,(x+12)%3==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
                    if(abs(x)%5==2)p.leaf(x,5,672,FLOWERING_AZALEA_LEAVES);
                }
            }
        }
        // No post breaks either the seven wide main road or the east-west crossing.
        for(int s:SIDES){
            int low=s<0?-15:5;
            p.box(low,1,665,low+10,4,671,WINE);
            for(int z:new int[]{665,671})for(int i:new int[]{5,10,15}){
                p.post(i*s,1,z,4,WOOD);
                p.put(i*s,4,z,BRASS);
                p.put(i*s,1,z,PALE);
                if(i!=15)p.lamp((i+2)*s,4,z==665?664:672,1,false);
                if(i==5)p.corbel(4*s,4,z,DARK_OAK_STAIRS,s>0?EAST:WEST);
            }
            for(int x:new int[]{7,12}){
                p.put(x*s,5,664,WOOD);
                p.put(x*s,5,672,WOOD);
            }
            p.lamp(s*3,4,668,1,false);
            p.along(s*4,5,665,671,BRASS);
            for(int step=1;step<=6;step++){
                int x=s*(22-step);
                for(int z=666;z<=670;z++){
                    p.post(x,1,z,step-1,ASHLAR);
                    p.stair(x,step,z,z==668?BRICK_STAIRS:POLISHED_DIORITE_STAIRS,s<0?EAST:WEST);
                }
                for(int z:new int[]{665,671}){
                    p.post(x,1,z,step,MID);
                    p.put(x,step,z,step%2==0?BRASS:WOOD);
                    p.put(x,step+1,z,DARK_OAK_FENCE);
                    if(step==1 || step==5)p.put(x,step+2,z,LANTERN);
                }
            }
            p.post(10*s,7,665,16,WOOD);
            p.post(14*s,7,665,16,WOOD);
            for(int i:new int[]{10,14}){
                p.put(i*s,16,665,GOLD);
                p.put(i*s,17,665,LANTERN);
            }
            banner(p,s*12,14,666,2,7,RED);
            for(int k:new int[]{-1,1}){
                p.put(s*12+k,7,667,SPRUCE_PLANKS);
                p.put(s*12+k,8,667,k==-1?POTTED_AZURE_BLUET:POTTED_LILY_OF_THE_VALLEY);
            }
            p.along(9*s,7,666,667,BOOKSHELF);
            p.put(9*s,8,667,LANTERN);
            p.put(7*s,7,666,CHISELED_BOOKSHELF);
        }
        p.put(0,5,668,SEA_LANTERN);
    }

    private static void dais(Stonework p){
        // A low red landing puts the speaker above the garland.
        // Approach from the back or either side without jumping.
        p.box(-3,7,669,3,7,671,RED);
        p.across(-3,7,671,3,WINE);
        for(int x=-3;x<=3;x++){
            p.stair(x,7,668,BRICK_STAIRS,SOUTH);
            p.put(x,8,671,abs(x)<3?CARPET.red():DARK_OAK_SLAB);
        }
        for(int s:SIDES){
            for(int z=669;z<=671;z++)p.stair(s*4,7,z,BRICK_STAIRS,s<0?EAST:WEST);
            p.put(s*3,8,671,CHISELED_QUARTZ_BLOCK);
            p.put(s*3,9,671,LANTERN);
            p.put(s*4,8,671,DARK_OAK_FENCE);
            for(int k:new int[]{7,12}){
                int x=k*s;
                p.post(x,1,671,3,WOOD);
                p.put(x,2,671,CHISELED_QUARTZ_BLOCK);
                p.put(x,1,672,BRICKS);
                p.put(x,2,672,POTTED_AZALEA);
                p.post(x,1,665,3,CHISELED_QUARTZ_BLOCK);
            }
            for(int j=6;j<15;j++){
                p.put(s*j,1,671,MID);
                p.put(s*j,4,671,j%5==0?BRASS:WOOD);
            }
            p.put(5*s,1,672,PALE);
            p.put(5*s,2,672,POTTED_FLOWERING_AZALEA);
            // Let the two long red standards fall in front of the rays.
            for(int i=-1;i<=1;i++){
                int u=12*s+i;
                p.post(u,9,666,14,RED);
                p.put(u,9,666,BRASS);
            }
            p.post(12*s,10,666,13,GOLD);
            p.across(12*s-1,12,666,12*s+1,GOLD);
            p.put(12*s,12,666,LIT);
        }
        p.put(0,7,670,GOLD);
    }

    private static void sun(Stonework p){
        for(int x=-8;x<=8;x++){
            int h=(int)round(sqrt(64-x*x));
            p.post(x,7,665,9+h,GOLD);
            p.post(x,8,666,9+h,BRASS);
            if(h>0)p.post(x,9,666,8+h,LIT);
            if(abs(x)<8)p.post(x,9,667,8+h,abs(x)%2==0?HONEY:FIREGLASS);
            p.put(x,8,666,WOOD);
        }
        for(int j=0;j<=14;j++){
            double a=j*PI/14;
            int r=j%2==0?15:13;
            ray(p,0,9,665,a,7,r,BRASS);
            ray(p,0,9,666,a,8,r-1,GOLD);
            ray(p,0,9,667,a,2,7,j%2==0?GOLD:BRASS);
            int x=(int)round(cos(a)*r),y=9+(int)round(sin(a)*r);
            p.put(x,y,665,LIT);
            if(j%2==0){
                p.put(x,y,666,GOLD);
                ray(p,0,9,665,a+.043,9,r-1,HONEY);
                ray(p,0,9,665,a-.043,9,r-1,HONEY);
            }
        }
        for(int x=-4;x<=4;x++)for(int y=0;y<=4;y++)if(x*x+y*y<=16)
            p.put(x,9+y,667,x*x+y*y>9?GOLD:LIT);
        p.across(-8,8,667,8,BRASS);
        for(int s:SIDES)p.put(8*s,9,667,BRASS);
    }

    private static void supper(Stonework p,int s){
        for(int z=680;z<=696;z++){
            boolean frame=(z-680)%8==0;
            int dz=abs(4-((z-680)%8));
            for(int i=6;i<=15;i++){
                int h=13-abs(i-10)-(dz<3?1:0);
                Block silk=frame?BRASS:i==10?RED:(i%2==0?WINE:RED);
                p.put(i*s,h,z,silk);
                if(frame)p.put(i*s,h-1,z,WOOD);
                if(i==6 || i==15){
                    p.put(i*s,h-1,z,RED);
                    p.put(i*s,h-2,z,dz==0 || dz==4?GOLD:BRASS);
                    if(dz==0 || dz==4)p.put(i*s,h-3,z,dz==0?LIT:RED);
                }
            }
            if(frame){
                for(int i:new int[]{7,14}){
                    p.post(i*s,2,z,9,WOOD);
                    p.put(i*s,2,z,ASHLAR);
                    p.put(i*s,3,z,BRASS);
                    p.put(i*s,8,z,BRASS);
                    p.put(i*s,10,z,GOLD);
                    p.put(i*s,11,z,LANTERN);
                }
                p.across(s<0?-14:7,8,z,s<0?-7:14,WOOD);
                for(int i:new int[]{8,13})p.corbel(i*s,7,z,SPRUCE_STAIRS,(i==8)==(s==1)?WEST:EAST);
                p.lamp(10*s,7,z,2,false);
            }
            if(z>680 && z<696){
                p.put(10*s,2,z,z%4==0?WINE:RED);
                if(z%4!=0)p.stair(11*s,2,z,DARK_OAK_STAIRS,s==1?EAST:WEST);
                if(dz==2)p.put(9*s,2,z,SPRUCE_SLAB);
                if(z==688)p.put(10*s,3,z,LANTERN);
            }
        }
        for(int z:new int[]{682,687,692}){
            p.put(s*14,2,z,BARREL);
            p.put(s*14,3,z,z==687?LANTERN:z==682?POTTED_ALLIUM:POTTED_CORNFLOWER);
        }
        for(int z:new int[]{684,692}){
            p.across(s<0?-14:7,8,z,s<0?-7:14,STRIPPED_SPRUCE_LOG);
            for(int x:new int[]{7,14})p.lamp(x*s,7,z,2,false);
            p.lamp(10*s,7,z,1,false);
        }
    }

    private static void outside(Stonework p,int s){
        // Flat stretches on either side of the two crossroads stay open
        // for the procession between the south gate and the silk house.
        int center=s*33;
        for(int x=-8;x<=8;x++)for(int z=665;z<=671;z++){
            int u=x+center,v=z-668;
            int y=8-abs(v);
            p.put(u,y,z,x%4==0?BRASS:s==1?RED:BLUE);
            if(abs(v)==3)p.put(u,y-1,z,(x&1)==0?WINE:WHITE);
            if(abs(x)==7 && abs(v)==2){
                p.post(u,1,z,5,WOOD);
                p.put(u,5,z,BRASS);
                p.put(u,1,z,PALE);
            }
            if(abs(x)==7 && abs(v)<2)p.put(u,5,z,WOOD);
        }
        for(int i=-6;i<=6;i++){
            int x=center+i;
            if(i%3==0){
                p.put(x,5,669,WOOD);
                p.put(x,6,669,SPRUCE_PLANKS);
                p.lamp(x,4,669,1,false);
            }
            if(abs(i)>=5){
                p.put(x,1,666,BARREL);
                p.put(x,2,666,i%2==0?LANTERN:s==1?CAKE:LOOM);
            }else if(abs(i)>=2){
                p.put(x,1,666,s>0?BRICKS:BOOKSHELF);
                p.put(x,2,666,s>0?SMOKER:CARPET.blue());
                if(s>0){
                    p.put(x,3,666,BRICKS);
                    if(abs(i)==3){
                        p.post(x,4,666,10,BRICKS);
                        p.put(x,9,666,COPPER_ROSE);
                        p.put(x,11,666,FLOWER_POT);
                    }
                }
            }
            if(abs(i)>=3){
                p.put(x,1,669,SPRUCE_PLANKS);
                p.put(x,2,669,i%2==0?(s>0?CAKE:CARPET.red()):s>0?CARPET.yellow():CARPET.blue());
            }
        }
        int stand=s*28;
        for(int x=stand-5;x<=stand+5;x++)for(int z=682;z<=692;z++){
            int i=x-stand,j=z-687,d=abs(i)+abs(j);
            if(d>7)continue;
            p.put(x,1,z,d==7?BRASS:d>5?PALE:MOSS_BLOCK);
            if(d==6 && (i+j)%3==0){
                p.put(x,2,z,QUARTZ_PILLAR);
                p.put(x,3,z,LANTERN);
            }
            if(d>1 && d<5 && i*j!=0)p.put(x,2,z,s>0?POPPY:CORNFLOWER);
        }
        p.post(stand,2,687,10,STRIPPED_SPRUCE_LOG);
        for(int k=0;k<3;k++){
            int r=4-k;
            for(int i=-r;i<=r;i++)for(int j=-r;j<=r;j++){
                if(i*i+j*j>r*r+1)continue;
                int v=floorMod(i*3+j*11+k*5,7);
                p.leaf(stand+i,8+k,687+j,v<2?FLOWERING_AZALEA_LEAVES:CHERRY_LEAVES);
                if(k==0 && abs(i)+abs(j)==4 && i*j!=0 && v<4)p.lamp(stand+i,7,687+j,2,false);
            }
        }
        for(int t:SIDES){
            for(int i=-2;i<=2;i++){
                p.stair(stand+4*t,2,687+i,SPRUCE_STAIRS,t>0?EAST:WEST);
            }
            p.put(stand+t,2,687,BEEHIVE);
            p.put(stand+t,3,687,POTTED_FERN);
        }
    }
}
