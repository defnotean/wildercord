package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

import static dev.wildercord.world.sites.oathhold.TournamentGround.CRIMSON;
import static dev.wildercord.world.sites.oathhold.TournamentGround.SHADOW;

/** All four gates have a second life when the games are over. Winners
 * bring their banners, the cook sells the last pies and the people of
 * the shipyards patch the silk for next year. */
final class TournamentYard {
    private TournamentYard(){}

    static void vendors(Stonework p,Direction d){
        for(int side:SIDES){
            // Inside the stands, a low gallery with small workshops,
            // a practice rack and a line of silver prize cups.
            var shop=p.facade(23*side,0,41,NORTH);
            boolean cook=(d==SOUTH || d==EAST)==(side==1);
            shop.box(-4,0,-2,4,0,3,STRIPPED_SPRUCE_LOG);
            for(int k:SIDES){
                shop.post(3*k,1,-1,8,DARK_OAK_LOG);
                shop.put(3*k,3,-1,GOLD);
                shop.post(3*k,1,2,4,STRIPPED_DARK_OAK_LOG);
                shop.lamp(2*k,4,2,1,false);
                shop.stair(3*k,4,3,SPRUCE_STAIRS,NORTH);
                shop.put(k*3,1,0,BARREL);
                if(cook)shop.put(k*3,2,0,k==1?MELON:HAY_BLOCK);
            }
            shop.box(-3,1,-2,3,5,-2,SPRUCE_PLANKS);
            shop.across(-2,2,-1,2,CHISELED_BOOKSHELF);
            shop.across(-3,5,-1,3,DARK_OAK_LOG);
            shop.across(-2,1,2,1,SPRUCE_PLANKS);
            shop.put(-2,1,2,cook?SMOKER:SMITHING_TABLE);
            shop.put(0,2,2,cook?CAKE:ANVIL);
            for(int i=-3;i<=3;i++){
                shop.along(i,5,-1,3,i%2==0?WOOL.white():cook?CRIMSON:BLUE);
                shop.put(i,5,4,i%2!=0?BRASS:DARK_OAK_SLAB);
                if(Math.abs(i)>1 || cook)continue;
                shop.post(i*2,3,-1,4,i==0?END_ROD:IRON_BARS);
            }
            for(int j=0;j<=4;j++){
                var trophy=p.facade(14*side+j*side,0,39,NORTH);
                trophy.put(0,1,0,MID);
                trophy.put(0,2,0,j%2==0?GOLD:PALE);
                if(j%2==0){
                    trophy.put(0,3,0,END_ROD);
                    trophy.put(0,4,0,j==2?GOLD:IRON_BLOCK);
                }
            }
            // Outer stalls face the fighters' road.
            var stall=p.facade(24*side,0,68,SOUTH);
            base(stall,0,0,0,6,6,1,PALE);
            for(int i:SIDES)for(int j:SIDES){
                stall.post(i*4,1,j*3,6,DARK_OAK_LOG);
                stall.put(i*4,6,j*3,BRASS);
                stall.put(i*4,7,j*3,LIT);
                stall.lamp(i*3,5,j*3,2,false);
                stall.put(i*4,1,j*2,SPRUCE_PLANKS);
                stall.put(i*4,2,j*2,BARREL);
            }
            for(int i=-5;i<=5;i++){
                int peak=9-Math.abs(i)/2;
                Block fabric=i%2==0?WOOL.white():cook?CRIMSON:WOOL.blue();
                stall.box(i,peak-1,-4,i,peak,4,fabric);
                stall.put(i,peak-2,-4,i%2==0?BRASS:fabric);
                stall.put(i,peak-2,4,i%2==0?BRASS:fabric);
            }
            for(int j:SIDES){
                stall.across(-4,6,3*j,4,STRIPPED_SPRUCE_LOG);
                for(int i=-3;i<=3;i++){
                    if(i==3 || i== -3)continue;
                    stall.put(i,1,j*3,cook?SPRUCE_PLANKS:i%2==0?SMITHING_TABLE:DARK_OAK_PLANKS);
                    if(i%2==0)stall.put(i,2,j*3,cook?(i==0?CAKE:PUMPKIN):(i==0?GRINDSTONE:ANVIL));
                    else stall.put(i,2,j*3,cook?FLOWER_POT:LANTERN);
                }
            }
            stall.put(0,1,0,cook?SMOKER:BLAST_FURNACE);
            stall.put(0,2,0,cook?CAMPFIRE:IRON_BLOCK);
        }
    }

    static void camp(Stonework a){
        for(int x:SIDES)for(int z:SIDES){
            var front=z<0?SOUTH:NORTH;
            var p=a.facade(56*x,0,57*z,front);
            Block field=x<0?(z<0?CRIMSON:BLUE):(z<0?TEAL:WOOL.orange());
            pavilion(p,field,x==z);
            for(int i=0;i<3;i++){
                int u=36*x,v=(57+i*6)*z;
                a.post(u,1,v,10+i*2,DARK_OAK_LOG);
                mast(a,u,10+i*2,v,4,true);
                base(a,u,1,v,1,1,1,LOW);
                a.put(u,2,v,GOLD);
                if(i==2)flambeau(a,u+3*x,1,v);
            }
            for(int j=0;j<=5;j++){
                int u=(43+j)*x,v=47*z;
                a.put(u,1,v,j%5==0?STRIPPED_SPRUCE_LOG:HAY_BLOCK);
                if(j%5==0)a.post(u,2,v,4,DARK_OAK_FENCE);
                if(j==2 || j==3)a.put(u,2,v,TARGET);
            }
            for(int i=0;i<3;i++){
                int u=(56+i*6)*x,v=36*z;
                var rack=a.facade(u,0,v,x>0?WEST:EAST);
                rack.box(-2,0,-2,2,0,2,PALE);
                rack.post(0,1,0,3,SPRUCE_FENCE);
                rack.across(-1,3,0,1,STRIPPED_SPRUCE_LOG);
                rack.put(0,3,0,TARGET);
                rack.put(0,2,0,HAY_BLOCK);
                rack.put(0,4,0,CARVED_PUMPKIN);
                rack.ledge(0,5,0,SPRUCE_SLAB);
            }
            flambeau(a,66*x,1,50*z);
            flambeau(a,50*x,1,68*z);
        }
    }

    private static void pavilion(Stonework p,Block cloth,boolean healer){
        base(p,0,0,0,10,10,3,ASHLAR);
        base(p,0,0,0,8,8,3,BIRCH_PLANKS);
        base(p,0,0,0,6,6,2,cloth);
        mast(p,0,17,0,5,true);
        p.post(0,1,0,16,DARK_OAK_LOG);
        for(int side:SIDES){
            for(int k=1;k<=6;k++){
                int r=k<4?8:10-k;
                p.post(side*r,1,-k,6,k%2==0?WOOL.white():cloth);
                p.post(side*k,1,-r,6,k%2==0?WOOL.white():cloth);
            }
            p.post(side*8,1,0,6,cloth);
            p.post(0,1,-8,6,cloth);
            for(int s:SIDES){
                p.post(side*6,1,s*5,8,DARK_OAK_LOG);
                p.rib(side*7,7,s*6,side*9,1,s*8,SPRUCE_FENCE);
                p.put(side*9,1,s*8,STRIPPED_SPRUCE_LOG);
            }
            p.post(side*3,1,7,7,STRIPPED_BIRCH_LOG);
            p.lamp(side*3,7,8,3,false);
            p.box(4*side-1,1,-2,4*side+1,1,1,DARK_OAK_PLANKS);
            p.put(4*side,2,-2,healer?BREWING_STAND:ANVIL);
            p.put(4*side,2,1,healer?POTTED_AZURE_BLUET:GRINDSTONE);
            p.put(4*side,1,-4,BARREL);
            p.put(4*side,2,-4,LANTERN);
            p.stair(side*2,1,-6,SPRUCE_STAIRS,NORTH);
        }
        for(int i=-9;i<=9;i++)for(int j=-9;j<=9;j++){
            double r=Math.hypot(i,j);
            if(r>=9.9)continue;
            int top=7+(int)Math.round(9*Math.pow(1-r/10,1.8));
            double theta=Math.cos(6*Math.atan2(i,j));
            Block b=theta>.88?WOOL.white():theta<-.85?BRASS:cloth;
            p.post(i,top-1,j,top,b);
            if(r>8.8){
                p.put(i,5,j,theta<0?cloth:WOOL.white());
                if(theta<-.4)p.put(i,4,j,BRASS);
            }
        }
    }
}
