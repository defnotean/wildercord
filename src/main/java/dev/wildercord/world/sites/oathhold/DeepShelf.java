package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.FairGround.*;


/** Three habitable volumes. The north and south edges expose layers
 * of paper while the west fronts are convex, gold-stamped bindings. */
final class DeepShelf {
    private DeepShelf(){}
    static void build(Stonework p){
        for(int n=0;n<3;n++){
            int x=n==1?1:n==0?-1:0;
            int y=n*9;
            cover(p.facade(x,y,0,SOUTH),n);
            reading(p.facade(0,y,0,SOUTH),n);
        }
        specimen(p);
        for(int n=0;n<3;n++)flight(p.facade(0,n*9,0,n==1?NORTH:SOUTH));
        // Keep the raised middle volume twelve paces from the desk.
        for(int s:SIDES){
            for(int x:new int[]{-14,13}){
                p.box(x-2,1,16*s,x+2,1,16*s,BOND);
                p.box(x-2,2,16*s,x+2,2,16*s,MOSS_BLOCK);
                for(int j=-2;j<=2;j++)p.leaf(x+j,3,16*s,(j&1)==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
            }
            for(int x:new int[]{-4,4}){
                p.post(x,1,17*s,3,QUARTZ_PILLAR);
                p.put(x,3,17*s,BRASS);
                p.put(x,4,17*s,LIT);
            }
        }
    }

    private static void cover(Stonework p,int n){
        Block cloth=n==1?TEAL:BLUE,edge=n==1?MINT:INDIGO;
        // Endpapers overlap by one layer. All main stair cut-outs are
        // made afterwards, through both boards.
        p.box(-16,0,-12,16,0,12,cloth);
        p.box(-15,0,-11,15,0,11,SPRUCE_PLANKS);
        p.frame(-11,0,-9,11,9,POST);
        p.box(-16,8,-12,16,8,12,edge);
        p.box(-16,9,-12,16,9,12,cloth);
        p.frame(-16,8,-12,16,12,edge);
        p.frame(-16,0,-12,16,12,cloth);
        for(int j=1;j<=7;j++){
            Block page=j==1 || j==7?END_STONE_BRICKS:j%2==0?BOND:WHITE;
            for(int s:SIDES)p.across(-14,j,11*s,15,page);
            p.along(15,j,-11,11,page);
            int offset=(int)round(2.81*sin(j*PI/8));
            int x=-15-offset;
            p.box(x,j,-11,-14,j,11,cloth);
            for(int s:SIDES){
                p.across(x,j,s*11,-13,edge);
                for(int z:new int[]{3,8,10}){
                    p.put(x-1,j,z*s,z==8 && j%2==1?GOLD:BRASS);
                    p.put(x,j,z*s,GOLD);
                }
                if(j==2 || j==6)p.put(x-1,j,5*s,GOLD);
                if(j==3 || j==5)p.put(x-1,j,6*s,BRASS);
                if(j==4)p.put(x-1,j,7*s,LIT);
            }
        }
        for(int sign:SIDES){
            var a=p.facade(0,0,0,sign==1?SOUTH:NORTH);
            for(int x:new int[]{-9,-4,5,10}){
                lancet(a,x,2,11,2,3,2,WATERGLASS,x>0?PEARL:HONEY);
                mould(a,x,1,12,2,3,2,PALE);
                a.across(x-2,1,12,x+2,BRASS);
                a.put(x,7,12,BRASS);
                if(x>0){
                    for(int i=-1;i<=1;i++){
                        a.put(x+i,1,13,MOSS_BLOCK);
                        a.leaf(x+i,2,13,i==0?AZALEA_LEAVES:FLOWERING_AZALEA_LEAVES);
                    }
                }
            }
            if(n==0)arch(a,0,1,11,2,3,2,1,WHITE,BRASS);
            else lancet(a,0,2,11,2,2,2,HONEY,WATERGLASS);
            a.post(13,1,12,8,cloth);
            a.post(13,1,13,7,BRASS);
            a.put(13,3,13,LIT);
            a.put(13,6,13,GOLD);
            for(int j=1;j<=3;j++)a.put(-13,j,12,BRASS);
        }
        var east=p.facade(0,0,0,EAST);
        for(int i:new int[]{-6,0,6})lancet(east,i,2,15,2,2,2,HONEY,WATERGLASS);
        var back=p.facade(0,0,0,WEST);
        if(n==0)arch(back,0,1,18,2,3,2,5,BRASS,GOLD);
        else{
            ring(back,0,4,18,3,BRASS);
            for(int i=0;i<6;i++)ray(back,0,4,19,i*PI/3,0,2.1,GOLD);
            back.put(0,4,19,LIT);
        }
        // A strip of gilt gauze falls from a bookmark, further down
        // the page on each successive volume.
        for(int s:SIDES){
            int x=s<0?9-n*2:8-n*3;
            p.box(x-1,8,11*s-1,x+1,8,11*s+1,BRASS);
            p.box(x-1,6-n,13*s,x+1,8,13*s,cloth);
            p.post(x-1,5-n,13*s,8,BRASS);
            p.post(x+1,5-n,13*s,8,BRASS);
            p.put(x,6-n,13*s,GOLD);
        }
    }

    private static void reading(Stonework p,int n){
        for(int s:SIDES){
            for(int x:new int[]{-9,-6,3}){
                p.box(x,1,s*5-2,x,5,s*5+2,BOOKSHELF);
                p.post(x,1,s*3,6,OAK);
                p.along(x,6,s*5-2,s*5+2,POST);
                p.put(x,5,s*3,GOLD);
                p.put(x,4,s*3,LIT);
                p.put(x,1,s*8,BARREL);
                p.put(x,2,s*8,LANTERN);
            }
            p.box(-2,1,s*5-1,0,1,s*5+1,STRIPPED_OAK_LOG);
            p.put(-1,2,s*5,LECTERN);
            p.put(0,2,s*5,LANTERN);
            p.put(-2,2,s*5,FLOWER_POT);
            p.stair(1,1,s*5,SPRUCE_STAIRS,EAST);
            if(n!=0)p.stair(-3,1,s*5,SPRUCE_STAIRS,WEST);
            p.lamp(0,7,s*5,2,false);
            for(int x:new int[]{-10,10}){
                p.post(x,1,s*9,7,QUARTZ_PILLAR);
                p.put(x,6,s*9,GOLD);
            }
        }
        p.lamp(0,7,0,2,false);
        p.put(0,0,0,n==0?BLUE:n==1?TEAL:GOLD);
        p.frame(-10,0,-1,10,1,BRASS);
        p.across(-10,0,0,10,n==1?MINT:SKY);
    }

    private static void flight(Stonework a){
        // The staircase alternates between the west and east margins.
        for(int j=0;j<9;j++){
            int z=5-j;
            a.box(11,1,z,13,j,z,POST);
            a.box(11,j+1,z,13,j+4,z,AIR);
            for(int x=11;x<=13;x++)a.stair(x,j+1,z,SPRUCE_STAIRS,NORTH);
            a.post(10,1,z,j+1,BARK);
            a.put(10,j+2,z,DARK_OAK_FENCE);
            if(j%4==0)a.put(10,j+3,z,LANTERN);
        }
        a.box(11,10,-5,13,13,-4,AIR);
        a.post(10,10,-4,10,DARK_OAK_FENCE);
    }

    private static void specimen(Stonework p){
        p.box(-15,27,-11,15,27,11,BIRCH_PLANKS);
        p.frame(-15,28,-11,15,11,DIORITE_WALL);
        p.frame(-14,27,-10,14,10,BRASS);
        // The north and south catalogues stand at the two long points of
        // an eight-point rose. Keep the aisles between the desks open.
        for(int x=-10;x<=10;x++)for(int z=-9;z<=9;z++){
            int a=abs(x),b=abs(z);
            if(a>=9 || b>=9)continue;
            int m=max(a,b),n=min(a,b);
            int r=(int)round(hypot(a,b));
            boolean tip=m+3*n<=8,spur=m+3*(m-n)<=5;
            Block bkg=m==8 && n>0?BRASS:r==7 || a==b?TEAL:BLUE;
            if(m==8 && n==8)bkg=LIT;
            if(tip || spur)bkg=a>b || a==b?GOLD:WHITE;
            if(r<=2)bkg=r==2?MINT:BRASS;
            p.put(x,27,z,bkg);
        }
        p.put(0,27,0,SEA_LANTERN);
        for(int s:SIDES){
            p.post(0,28,s*9,29,CHISELED_BOOKSHELF);
            p.put(0,30,s*9,LANTERN);
            for(int t:SIDES){
                int x=t*7,z=s*4;
                p.box(x-1,28,z,x+1,28,z,POST);
                p.put(x+t,29,z,LANTERN);
                p.put(x,29,z,LECTERN);
                p.put(x-t,29,z,DECORATED_POT);
                for(int j:SIDES)p.stair(x,28,z+2*j,DARK_OAK_STAIRS,j>0?SOUTH:NORTH);
                // Low reference cases behind the working cabinets leave
                // the raised clue visible from both ends of the rose.
                for(int i=1;i<=4;i++){
                    int u=i*t;
                    p.post(u,28,10*s,i==3?30:29,i==3?OAK:BOOKSHELF);
                    if(i==3)p.put(u,31,10*s,LANTERN);
                    else p.put(u,30,10*s,SPRUCE_SLAB);
                }
                p.put(4*t,28,9*s,MOSS_BLOCK);
                p.put(4*t,29,9*s,WHITE_TULIP);
            }
            for(int x:new int[]{-11,-6,6,11}){
                p.put(x,28,9*s,MOSS_BLOCK);
                p.leaf(x,29,9*s,FLOWERING_AZALEA_LEAVES);
                p.put(x+1,28,9*s,BIRCH_PLANKS);
                p.put(x+1,29,9*s,LANTERN);
            }
        }
        for(int s:SIDES)for(int t:SIDES){
            int x=14*s,z=8*t;
            base(p,x,28,z,1,1,0,BOND);
            p.post(x,29,z,45,BLUE);
            for(int y:new int[]{29,31,41,44})p.put(x,y,z,BRASS);
            base(p,x,43,z,1,1,1,GOLD);
            p.put(x,45,z,SEA_LANTERN);
            p.put(x,46,z,GOLD_BLOCK);
        }
    }
}
