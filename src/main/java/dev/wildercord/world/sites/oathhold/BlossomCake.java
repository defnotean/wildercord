package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.FairGround.*;

import static dev.wildercord.world.sites.oathhold.Drapers.*;

/** Three open tiers with shrinking floor plans. Deliver flour on
 * the east stair, proof the buns upstairs, then cross to the west
 * stair for the white icing room. One last flight to the swans. */
final class BlossomCake {
    private BlossomCake(){}
    static final int R=15;

    static void build(Stonework p){
        for(int n=0;n<3;n++){
            int r=R-n*4;
            var a=p.facade(0,n*8,0,SOUTH);
            tier(a,n,r);
            for(int side:SIDES){
                int z=side*(r-3);
                for(int j:new int[]{-1,1}){
                    a.put(j*3,1,z,CHISELED_QUARTZ_BLOCK);
                    a.put(j*3,2,z,j==1?LANTERN:FLOWER_POT);
                }
            }
        }
        bake(p);
        knead(p.facade(0,8,0,SOUTH));
        ice(p.facade(0,16,0,SOUTH));
        for(int s:SIDES){
            orange(p,14*s,1,11);
            orange(p,11*s,1,-14);
            booth(p,16*s,-7,s==1?EAST:WEST,WOOL.pink(),CAKE,HONEYCOMB_BLOCK,CAKE,HAY_BLOCK,PUMPKIN);
            table(p,s*13,16,true);
            table(p,s*5,-17,false);
            basket(p,s*16,15,false);
            basket(p,s*10,12,true);
        }
        p.put(0,8,0,SEA_LANTERN);
        steps(p,9,5);
        steps(p.facade(0,8,0,NORTH),6,5);
        steps(p.facade(0,16,0,SOUTH),3,4);
        p.put(-3,25,0,CHISELED_QUARTZ_BLOCK);
        p.put(-3,26,0,LODESTONE);
    }

    private static void steps(Stonework a,int x,int start){
        // Carrying a tray needs three clear blocks, including the
        // shoulders on the two landings.
        a.box(x-1,6,start-9,x+1,11,start-5,AIR);
        a.box(x-1,8,start-9,x+1,8,start-8,ROSE);
        a.box(x-1,1,start,x+1,4,start+1,AIR);
        flight(a,x,1,start,8,CHERRY_STAIRS,ROSE,CHERRY_FENCE);
        for(int s:SIDES)a.along(x+s*2,9,start-6,start-4,CHERRY_FENCE);
    }

    private static void tier(Stonework p,int n,int radius){
        int cnt=16-4*n;
        for(int x=-radius-1;x<=radius+1;x++)for(int z=-radius-1;z<=radius+1;z++){
            double r=hypot(x,z);
            int b=(int)round(r);
            if(b>radius+1)continue;
            double f=atan2(z,x)*cnt/(PI*2);
            int bay=(int)round(f);
            double dist=abs(f-bay);
            if(n==0 && b<=radius){
                Block color=(abs(x)+abs(z))%7==0?ROSE:(x+z)%3==0?BOND:WHITE;
                if(b==6 || b==11 || (b>1 && x*z==0))color=BRASS;
                p.put(x,0,z,color);
            }
            if(b<=radius){
                p.put(x,7,z,b==radius?ROSE:WHITE);
                p.put(x,8,z,b==radius?WHITE:b==radius-1?GOLD:CHERRY_PLANKS);
                if(b==2 && abs(x)==abs(z))p.put(x,7,z,LIT);
            }
            if(b==radius){
                boolean door=(bay%(cnt/4)==0) && n==0;
                int apex=dist<.155?6:dist<.306?5:4;
                p.post(x,1,z,6,dist>.346?QUARTZ_PILLAR:WHITE);
                if(dist<=.346){
                    p.post(x,door?1:2,z,apex,door?AIR:dist<.096?HONEY:PEARL);
                    p.put(x,apex+1,z,dist<.096?LIT:BRASS);
                }
                if(dist>.346){
                    p.put(x,1,z,ROSE);
                    p.put(x,5,z,BRASS);
                }
                if(dist>.36)p.put(x,9,z,DIORITE_WALL);
            }
            if(b==radius+1){
                p.put(x,7,z,abs(bay)%2==0?CALCITE:WHITE);
                if(dist>.274)p.put(x,6,z,ROSE);
                if(dist>.39){
                    p.put(x,8,z,MOSS_BLOCK);
                    p.put(x,9,z,abs(bay)%2==0?PINK_TULIP:WHITE_TULIP);
                }
            }
        }
        for(int i=0;i<cnt;i++){
            double a=i*2*PI/cnt;
            int x=(int)round(cos(a)*(radius-1)),z=(int)round(sin(a)*(radius-1));
            if(i%(cnt/4)!=0)p.lamp(x,6,z,1,false);
            if(i%(cnt/4)==0){
                var front=p.facade(0,0,0,FACES[i/(cnt/4)]);
                if(n==0){
                    mould(front,0,1,15,3,3,3,WHITE);
                    front.lamp(0,7,16,2,false);
                }
            }
        }
    }

    private static void bake(Stonework p){
        for(int s:SIDES){
            var a=p.facade(0,0,0,s>0?SOUTH:NORTH);
            a.across(-5,1,5,5,ROSE);
            for(int i=-5;i<=5;i++){
                a.put(i,1,5,i%3==0?BARREL:ROSE);
                if(i%3==0)a.put(i,2,5,CAKE);
                if(abs(i)==5)a.put(i,2,5,LANTERN);
            }
            a.put(4,1,2,CRAFTING_TABLE);
            a.put(4,2,2,FLOWER_POT);
            for(int u:new int[]{-5,5}){
                a.put(u,1,9,CHERRY_PLANKS);
                a.put(u,2,9,CAKE);
                a.stair(u-1,1,9,CHERRY_STAIRS,WEST);
                a.stair(u+1,1,9,CHERRY_STAIRS,EAST);
                a.lamp(u,6,9,2,false);
            }
        }
        p.put(0,1,5,AIR);
        p.put(0,2,5,AIR);
        p.put(0,1,-5,AIR);
        p.put(0,2,-5,AIR);
        for(int s:SIDES){
            var a=p.facade(-10,0,5*s,EAST);
            a.box(-2,1,-1,2,4,0,BRICKS);
            a.box(-1,2,0,1,3,0,FURNACE);
            a.across(-2,4,1,2,BRASS);
            a.put(0,4,1,LIT);
            a.post(0,5,0,7,BRICKS);
        }
    }

    private static void knead(Stonework p){
        for(int s:SIDES){
            p.box(4,1,s*4-1,5,1,s*4+1,STRIPPED_BIRCH_LOG);
            p.put(5,2,s*4,CAULDRON);
            p.put(4,2,s*4,CAKE);
            p.put(5,2,s*4+1,LANTERN);
            p.box(-2,1,s*7,1,1,s*7,BARREL);
            p.box(0,2,s*7,1,2,s*7,HAY_BLOCK);
            p.put(-2,2,s*7,LANTERN);
        }
        p.across(-2,1,0,2,ROSE);
        p.put(0,2,0,CAKE);
        p.put(-2,2,0,PUMPKIN);
        p.put(2,2,0,CAULDRON);
    }

    private static void ice(Stonework p){
        for(int j=0;j<3;j++){
            int z=j*3-3;
            p.across(-5,1,z,-2,WHITE);
            p.put(-4,1,z,ROSE);
            p.put(-4,2,z,CAKE);
            p.put(-3,2,z,j==0?HONEYCOMB_BLOCK:j==1?LINEN:WOOL.pink());
            p.put(-2,2,z,LANTERN);
        }
    }
}
