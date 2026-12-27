package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

final class FairGround {
    private FairGround(){}
    static final Block OAK=STRIPPED_DARK_OAK_LOG,POST=STRIPPED_SPRUCE_LOG,BARK=DARK_OAK_PLANKS;
    static final Block TARTAN=WOOL.red(),LINEN=WOOL.white(),PASTRY=WOOL.yellow(),RED=MANGROVE_PLANKS;
    static final Block IRON=POLISHED_BLACKSTONE,PLATE=POLISHED_BLACKSTONE_BRICKS;

    static void pave(Stonework p,FairDay fair){
        for(int x=-21;x<=21;x++)for(int z=-21;z<=21;z++){
            int a=abs(x),b=abs(z);
            if(max(a,b)==21 && min(a,b)>16)continue;
            int r=(int)round(hypot(x,z));
            var floor=switch(fair){
                case WHEEL->r==17 || r==7?BRICKS:r==16 || r==8?PALE:
                    r>=9 && r<=15 && abs(sin(6*atan2(z,x)))<.175?POLISHED_GRANITE:MID;
                case KILNS->min(a,b)<3?POLISHED_DEEPSLATE:(a+b)%9==0?CHISELED_TUFF_BRICKS:TUFF_BRICKS;
                case KETTLE->a+b==21 || max(a,b)==14?BRICKS:(a+b)%3==0?GRANITE:POLISHED_GRANITE;
                case ORRERY->(r==8 || r==19)?GOLD:abs(sin(8*atan2(z,x)))<.213?WHITE:r<8?BLUE:PALE;
                case STACKS->max(a,b)==19 || min(a,b)==11?MINT:a%5==0 || b%4==0?WHITE:PALE;
                case LILY->r==7 || r==17?MINT:min(a,b)==0?COPPER_ROSE:(x-z)%4==0?CALCITE:PALE;
                case ORGAN->r==16 || r==8?BRASS:a==b?TEAL:min(a,b)<4?WHITE:PALE;
                case LOOM->a==10 || b==11 || b==17?GOLD:a%4==b%4?TEAL:a<11?MINT:PALE;
                case SPICE->(a+b)%7==0?COPPER:a%7==0 || b%7==0?PALE:SMOOTH_SANDSTONE;
                case CAKE->r==17 || (a+b)%11==0?CHERRY_PLANKS:r==18 || (x+z)%6==0?WHITE:CALCITE;
                case ORCHARD->min(a,b)==7 || r==12 || r==15?BRASS:a==b?COPPER:max(a,b)<13?POLISHED_ANDESITE:ASHLAR;
                case SHELL->r==16 || r==8?BRASS:abs(sin(4*atan2(z,x)))<.162?MINT:(x+z)%7==0?WHITE:SMOOTH_SANDSTONE;
                case REEF->r==15 || b==13?WHITE:min(a,b)<3?BOND:(b+a)%8<2?MINT:PALE;
                case BELL->(a+b)%8==0?COPPER:r==17?BRASS:r>17?POLISHED_ANDESITE:TUFF_BRICKS;
                case KOI->r==15 || a==11 || b==11?RED:(x+2*z)%7==0?CHERRY_PLANKS:a<8?WHITE:PALE;
                case ROOKERY->min(a,b)==4 || (r==13 || r==18)?PALE:a==b?POLISHED_ANDESITE:ASHLAR;
            };
            if(max(a,b)==20)floor=CHISELED_STONE_BRICKS;
            if((a==0 && b==20) || (b==0 && a==20))floor=LIT;
            p.put(x,0,z,floor);
        }
    }

    /** Reading lights under two strips of white glass in the deep shops. */
    static void lights(Stonework p){
        for(int s:SIDES){
            p.put(s*4,0,6,LIT);
            p.put(s*4,0,7,SEA_LANTERN);
            p.put(s*4,0,-6,LIT);
        }
    }

    /** All town books use this little desk, a roof, a reading light
     * and a spot to read even when the awnings are crowded. */
    static void reader(Stonework p){
        p.box(-8,0,14,-6,0,16,SPRUCE_PLANKS);
        for(int x:new int[]{-8,-6}){
            p.post(x,1,14,4,OAK);
            p.put(x,3,14,BRASS);
            p.across(-8,4,14,-6,RED);
            p.put(x,1,15,BARK);
            p.put(x,2,15,x==-8?LANTERN:FLOWER_POT);
        }
        for(int z=14;z<=15;z++)
            for(int x=-9;x<=-5;x++)p.put(x,4,z,x%2==0?TARTAN:LINEN);
        p.put(-7,1,14,BOOKSHELF);
        p.put(-7,2,14,BOOKSHELF);
        p.put(-7,3,14,LIT);
    }

    static void pennant(Stonework p,int x,int y,int z,int s,Block cloth){
        p.post(x,y,z,y+7,DARK_OAK_FENCE);
        p.put(x,y+8,z,GOLD);
        for(int i=1;i<=5;i++){
            int a=x+s*i;
            int dx=i<3?0:1;
            if(i!=4)p.put(a,y+4,z+dx,cloth);
            p.put(a,y+5,z+dx,cloth);
            p.put(a,y+6,z+dx,i==2?PASTRY:cloth);
        }
        p.put(x+s*6,y+6,z+1,cloth);
        p.put(x+s*6,y+4,z+1,cloth);
        p.put(x+s*3,y+5,z,cloth);
    }

    static void basket(Stonework p,int x,int z,boolean red){
        p.put(x,1,z,COMPOSTER);
        p.put(x,2,z,MOSS_BLOCK);
        p.put(x,3,z,red?POPPY:WHITE_TULIP);
    }

    static void table(Stonework p,int x,int z,boolean striped){
        var a=p.facade(x,0,z,SOUTH);
        a.put(0,1,0,BARREL);
        a.box(-1,2,-1,1,2,1,OAK_SLAB);
        for(int s:SIDES){
            a.stair(s*2,1,0,SPRUCE_STAIRS,s<0?WEST:EAST);
            a.stair(0,1,s*2,SPRUCE_STAIRS,s<0?NORTH:SOUTH);
        }
        for(int i=-1;i<=1;i++)a.ledge(i,2,0,SPRUCE_SLAB);
        a.put(-1,3,0,FLOWER_POT);
        a.put(1,3,0,LANTERN);
        if(!striped)return;
        a.post(0,3,0,6,OAK_FENCE);
        for(int i=-2;i<=2;i++)for(int j=-2;j<=2;j++){
            if(abs(i)+abs(j)>3)continue;
            a.put(i,abs(i)+abs(j)<=1?7:6,j,i%2==0?LINEN:TARTAN);
        }
        a.put(0,8,0,GOLD);
    }
}
