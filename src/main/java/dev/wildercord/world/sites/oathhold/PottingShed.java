package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static java.lang.Math.*;
import dev.wildercord.world.sites.oathhold.ReturningGardens.Dye;

/** Each room has a sixteen-block frontage. Local negative Z is the
 * open path. A covered table and the water pump use the same datum
 * as the planters, with space to stand in front of the tap. */
final class PottingShed {
    private PottingShed(){}

    private static void bush(Stonework p,Dye d,int x,int z,int n){
        p.put(x,1,z,MOSS_BLOCK);
        switch(floorMod(n,8)){
            case 0,6->p.put(x,2,z,d.flower());
            case 1->p.put(x,2,z,WHITE_TULIP);
            case 2->p.put(x,2,z,FLOWERING_AZALEA);
            case 3->p.put(x,2,z,FERN);
            case 4->{
                p.leaf(x,2,z,d.shade());
                p.leaf(x,3,z,d.leaf());
            }
            default->p.leaf(x,2,z,d.leaf());
        }
    }
    private static void tree(Stonework p,Dye d,int x,int z,int h,int seed){
        int t=(seed&1)==0?1:-1;
        for(int j=-1;j<=1;j++)for(int k=-1;k<=1;k++)bush(p,d,x+j,z+k,seed+j*6+k);
        p.post(x,1,z,h-1,d.wood());
        p.rib(x,h-4,z,x+t*2,h-2,z+1,d.wood());
        p.rib(x,h-3,z,x-2*t,h,z-1,d.wood());
        for(int i=-3;i<=3;i++)for(int j=-3;j<=2;j++){
            int edge=i*i+j*j;
            int n=floorMod(seed+i*31-j*7+i*j,13);
            if(edge>9+n/4)continue;
            int top=h+2-edge/4+n%2;
            int bottom=h-2+edge/7;
            for(int k=bottom;k<=top;k++){
                if(i==0 && j==0 && k<h)continue;
                if(k<=h && abs(i)==2 && j==signum(i*t))continue;
                if(k==bottom && n<=2)p.put(x+i,k,z+j,d.fruit());
                else p.leaf(x+i,k,z+j,n%3==0 || k==top && n>4?d.shade():d.leaf());
            }
            if(edge>=5 && (n==3 || n==8)){
                for(int k=1;k<=(n==8?3:2) && bottom-k>=4;k++)
                    p.leaf(x+i,bottom-k,z+j,k==1?d.shade():d.leaf());
            }
        }
        p.lamp(x+2*t,h-3,z+1,2,false);
    }

    static void work(Stonework p,Dye d,int seed,boolean planting){
        int n=floorMod(seed,5);
        tree(p,d,5,1,8+n%4,seed);
        for(int x=-7;x<=-6;x++)for(int z=-2;z<=2;z++)bush(p,d,x,z,x+z+seed);
        p.across(-5,1,2,1,d.plank());
        p.across(-5,2,2,-1,STRIPPED_SPRUCE_LOG);
        for(int x:new int[]{-5,-1}){
            p.post(x,1,1,6,d.wood());
            p.put(x,1,1,d.trim());
            p.put(x,5,1,BRASS);
            p.along(x,6,-2,2,d.wood());
            p.corbel(x,5,0,d.stair(),SOUTH);
            p.lamp(x,5,-2,1,false);
        }
        p.across(-5,6,1,-1,d.tile());
        for(int i=-5;i<=-1;i++){
            int y=7+(2-abs(i+3))/2;
            p.along(i,y,-2,2,i==-3?d.trim():n%2==1?d.glass():d.tile());
            p.put(i,y,-2,i%2==0?d.silk():d.wall());
            if(y==8)p.along(i,7,-2,2,d.wood());
        }
        p.put(-4,3,2,planting?POTTED_FERN:POTTED_BLUE_ORCHID);
        p.put(-2,3,2,LANTERN);
        for(int x:new int[]{-4,-2}){
            p.put(x,1,-2,d.wall());
            p.put(x,2,-2,x==-4?FLOWER_POT:POTTED_RED_TULIP);
        }
        p.put(-3,0,-2,LIT);
        p.put(-3,1,-2,planting?GOLD:WATER_CAULDRON);
        if(planting){
            p.put(-3,2,-2,FLOWER_POT);
            p.put(-3,3,2,COMPOSTER);
        }else{
            p.post(-3,1,-1,3,COPPER);
            p.put(-3,3,-2,MINT);
            p.put(-3,3,2,BARREL);
        }
        for(int k=0;k<3;k++){
            p.put(k,1,-2,n==1?BRICKS:d.plank());
            p.put(k,2,-2,k==0?LANTERN:k==1?POTTED_FERN:planting?COMPOSTER:BARREL);
        }
        for(int x=1;x<=7;x++)bush(p,d,x,3,seed+x);
        p.stair(4,1,-2,SPRUCE_STAIRS,SOUTH);
        p.stair(5,1,-2,SPRUCE_STAIRS,SOUTH);
        p.put(6,1,-2,d.trim());
        p.put(6,2,-2,LANTERN);
    }

    static void trellis(Stonework p,Dye d,int seed){
        for(int x=-7;x<=7;x++){
            bush(p,d,x,2,seed+x);
            if(abs(x)>1)bush(p,d,x,-2,seed+x*3);
        }
        for(int k:new int[]{-6,-2,2,6}){
            for(int z:new int[]{-1,2}){
                p.post(k,1,z,6,d.wood());
                p.put(k,1,z,d.trim());
                p.put(k,5,z,BRASS);
                for(int s:SIDES)p.corbel(k+s,5,z,d.stair(),s==1?WEST:EAST);
            }
            p.along(k,6,-2,3,d.plank());
        }
        for(int z:new int[]{-1,2})p.across(-7,6,z,7,d.wood());
        for(int i=-7;i<=7;i++)for(int z=-2;z<=3;z++){
            int k=floorMod(i*7-z*13+seed,17);
            if(k==0 || z==0 && i%2==0)continue;
            p.leaf(i,7,z,k>4?d.leaf():d.shade());
            if(k>12)p.leaf(i,8,z,d.shade());
            if(z==-2 && k%4!=1){
                p.leaf(i,6,z,d.shade());
                if(k%2==0)p.leaf(i,5,z,d.leaf());
                if(k%3==0)p.put(i,4,z,d.fruit());
            }
        }
        for(int i:new int[]{-4,0,4})p.lamp(i,5,2,2,false);
        for(int s:SIDES){
            p.across(s*4-1,1,1,s*4+1,d.plank());
            p.put(s*4,2,1,s==1?CAKE:POTTED_ALLIUM);
        }
    }

    static void arbour(Stonework p,Dye d,int seed,boolean pond){
        for(int s:SIDES)tree(p,d,s*5,1,8+(s==1?1:3),seed+s);
        for(int k=-3;k<=3;k++){
            bush(p,d,k,2,seed+k);
            if(pond){
                p.put(k,0,-1,SEA_LANTERN);
                p.put(k,1,-1,d.glass());
                if(abs(k)==3)p.put(k,2,-1,POTTED_BLUE_ORCHID);
                p.put(k,1,0,k==0?d.fruit():d.tile());
            }else{
                p.stair(k,1,0,SPRUCE_STAIRS,SOUTH);
                if(abs(k)<2)p.put(k,1,-2,d.plank());
            }
        }
        for(int s:SIDES){
            p.post(s*6,1,-2,3,d.trim());
            p.put(s*6,4,-2,LANTERN);
        }
        if(pond){
            p.post(0,2,0,3,d.wall());
            for(int s:SIDES){
                p.stair(s,3,0,d.stair(),s==1?WEST:EAST);
                p.put(s,2,0,d.glass());
            }
            p.put(0,4,0,d.fruit());
            p.put(0,5,0,END_ROD);
        }else{
            p.put(0,2,-2,CAKE);
            p.put(1,2,-2,FLOWER_POT);
        }
    }


    static void glassHouse(Stonework p,Dye d,int seed){
        // A sunken ridge joins the two glazed roofs. Inside is a long
        // cutting table behind a pair of beds open to the pavement.
        for(int i=-6;i<=6;i++){
            int a=abs(i),h=7+min(a,6-a);
            p.put(i,0,-1,d.tile());
            p.put(i,0,0,d.plank());
            p.put(i,0,1,d.plank());
            p.put(i,1,2,d.wall());
            p.post(i,2,2,6,a%3==0?d.wood():d.glass());
            p.post(i,7,2,h-1,d.glass());
            if(i%2==0)p.put(i,2,1,a==0?LANTERN:a==6?POTTED_FERN:POTTED_ALLIUM);
            p.put(i,1,1,d.plank());
            if(a>=2){
                p.put(i,1,-2,d.trim());
                p.post(i,2,-2,6,a%3==0?d.wood():d.glass());
                if(a!=3 && a!=6)p.put(i,3,-2,d.wall());
                bush(p,d,i,3,seed+i);
            }else{
                p.put(i,6,-2,d.trim());
            }
            p.post(i,7,-2,h-1,d.glass());
            p.along(i,h,-2,3,a%3==0?d.trim():d.glass());
            if(a==3){
                p.put(i,h,-2,BRASS);
                p.put(i,h+1,-2,d.fruit());
                p.put(i,h+2,-2,END_ROD);
                p.lamp(i,h-1,-1,4,false);
            }else{
                p.put(i,h,-2,d.tile());
            }
        }
        for(int s:SIDES){
            for(int z=-1;z<=1;z++)p.post(s*6,2,z,6,d.glass());
            for(int z=-2;z<=3;z++)bush(p,d,s*7,z,seed+z);
            p.post(s*2,1,-2,6,d.wood());
            p.put(s*2,5,-2,LIT);
            p.corbel(s,5,-2,d.stair(),s==1?EAST:WEST);
        }
    }

    static void grotto(Stonework p,Dye d,int seed){
        for(int x=-7;x<=7;x++){
            int a=abs(x);
            for(int z=1;z<=3;z++){
                int h=4+max(0,4-a)+(z==2?2:z-2)+floorMod(seed+x*8+z*7,3);
                p.post(x,1,z,h,z==1?d.wall():d.trim());
                p.leaf(x,h+1,z,a%2==0?d.leaf():d.shade());
                if(z==2 && a<5)p.leaf(x,h+2,z,d.leaf());
            }
            if(a>4){
                for(int j=0;j>=-2;j--)bush(p,d,x,j,seed+j+x);
            }else{
                p.put(x,0,-1,LIT);
                p.put(x,1,-1,WATERGLASS);
                p.put(x,1,-2,d.trim());
                p.put(x,1,0,WATERGLASS);
                if(a%2==0){
                    int k=7-a;
                    p.post(x,2,0,k-1,d.glass());
                    p.put(x,k,0,d.tile());
                    p.put(x,k+1,0,d.fruit());
                    p.put(x,k+2,0,END_ROD);
                }else{
                    p.put(x,2,0,d.tile());
                    p.stair(x,3,0,d.stair(),SOUTH);
                }
            }
        }
        p.post(0,1,-2,2,d.wall());
        p.put(0,3,-2,POTTED_WHITE_TULIP);
        for(int s:SIDES){
            p.post(s*4,1,-2,3,d.wall());
            p.put(s*4,4,-2,LANTERN);
            p.leaf(s*6,5,0,d.leaf());
        }
    }

    static void dryingRack(Stonework p,Dye d,int seed){
        tree(p,d,-5,1,10,seed);
        for(int x=-1;x<=7;x++){
            for(int z=2;z<=3;z++)bush(p,d,x,z,seed+x-z);
            if(x<1 || x>5)bush(p,d,x,-2,seed-x);
            p.put(x,1,1,d.plank());
            int h=7-max(0,2-abs(x-3));
            if(x>-1 && x<7){
                p.put(x,h,-1,d.wood());
                p.put(x,h+1,-1,d.silk());
                if(x%2!=0){
                    p.leaf(x,h-1,-1,x==3?d.shade():d.leaf());
                    p.put(x,h-2,-1,d.fruit());
                }
                if(h<7 && x!=3)p.put(x,h+1,-1,d.wood());
            }
        }
        for(int x:new int[]{-1,7}){
            p.post(x,1,-1,8,d.wood());
            p.put(x,7,-1,BRASS);
            p.put(x,9,-1,LANTERN);
        }
        for(int s:SIDES){
            p.put(3+s*2,2,1,COMPOSTER);
            p.put(3+s,2,1,s<0?POTTED_FERN:POTTED_LILY_OF_THE_VALLEY);
            p.put(3+s,1,-2,BARREL);
            p.put(3+s,2,-2,s<0?POTTED_WITHER_ROSE:POTTED_AZURE_BLUET);
        }
        p.put(3,2,1,LANTERN);
    }
}
