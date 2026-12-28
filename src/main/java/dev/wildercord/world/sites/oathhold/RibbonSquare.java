package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static dev.wildercord.world.sites.oathhold.OrchardWalk.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

/** The southern end of the canal gathers the stitchers, the
 * hatters and the people taking a turn round the ribbon tree. */
final class RibbonSquare {
    private RibbonSquare(){}
    static final Block PINK=WOOL.pink(), SUN=WOOL.yellow(), GREEN=WOOL.lime();
    static final Block PURPLE=WOOL.purple(), SEA=WOOL.cyan();
    static final CivicPlan PLAN=new CivicPlan(RibbonSquare::build,true);

    private static void build(Stonework p){
        // Split the carriageway around the existing row of braziers.
        for(int x=-121;x<=98;x++){
            int a=abs(x);
            int start=x< -43?147:a<=25?150:x>38 && x<73?148:146;
            for(int z=start;z<=(a<=25?151:158);z++){
                int u=floorMod(x+9,12)-6;
                int k=z-153;
                if(x< -43 && z>=149 && z<=151)continue;
                if(a<=26 && z!=150 && z!=151)continue;
                Block stone=z==150 || z==151?PALE:z<150?MID:z<157?ASHLAR:MID;
                if(z==148 || z==152 || z==157)stone=u==0?GOLD:BOND;
                if(z==149 || z==156)stone=abs(u)==1?LIT:x<0?PLUM:TEAL;
                if(z==154 && u%2==0)stone=MID;
                if(abs(u)+abs(k-1)==1)stone=x<0?COPPER_ROSE:MINT;
                if(abs(u)+abs(k-1)==0)stone=BRASS;
                p.put(x,0,z,stone);
            }
        }
        for(int s:SIDES){
            var front=p.facade(31*s,0,140,SOUTH);
            for(int i=-5;i<=5;i++)for(int z=-2;z<=7;z++)
                front.put(i,0,z,abs(i)==5||z==7?BOND:(i+z)%2==0?MID:ASHLAR);
            arcade(front,s<0);
            tea(p.facade(s*36,0,156,NORTH),s<0);
        }
        // Hang the ribbons high enough for the cart traffic to pass.
        for(int x:new int[]{-113,-84,-52})loom(p.facade(x,0,156,NORTH),x==-84);
        tea(p.facade(67,0,156,NORTH),true);
        loom(p.facade(88,0,156,NORTH),false);
        tree(p.facade(86,0,134,SOUTH));
        flowers(p.facade(77,0,143,SOUTH),true);
        flowers(p.facade(95,0,143,SOUTH),false);
        hoop(p.facade(-28,0,150,EAST),true);
        hoop(p.facade(28,0,150,WEST),false);
    }

    private static void arcade(Stonework p,boolean red){
        Block dye=red?PLUM:SEA;
        Block bright=red?SCARLET:WOOL.lightBlue();
        for(int s:SIDES){
            for(int z:new int[]{-2,2}){
                p.post(s*5,1,z,7,OAK);
                p.put(s*5,1,z,LOW);
                p.put(s*5,2,z,dye);
                p.put(s*5,5,z,GOLD);
            }
            p.along(s*5,7,-2,2,OAK);
            p.along(s*4,1,-1,1,PINE);
            p.put(s*4,2,-1,red?LOOM:BARREL);
            p.put(s*4,2,1,s<0?POTTED_RED_TULIP:LANTERN);
            p.across(s<0?-5:2,1,2,s<0?-2:5,PINE);
            p.put(3*s,2,2,red?PINK:BRASS);
            p.put(2*s,2,2,red?SCARLET:PALE);
            p.put(s*5,3,3,bright);
            p.corbel(s*4,5,2,SPRUCE_STAIRS,s<0?WEST:EAST);
            p.corbel(s*4,5,-2,SPRUCE_STAIRS,s<0?WEST:EAST);
            p.lamp(s*3,5,2,2,false);
        }
        for(int z:new int[]{-2,2}){
            p.across(-5,6,z,5,OAK);
            for(int u=-2;u<=2;u++)p.put(u,5,z,u%2==0?bright:WOOL.white());
        }
        for(int x=-6;x<=6;x++)for(int z=-3;z<=3;z++){
            int hi=9-max(abs(z),abs(x)-3);
            Block cover=abs(x)==6 || abs(z)==3?dye:
                (abs(x)+abs(z))%3==0?WOOL.white():bright;
            p.put(x,hi,z,cover);
            if(abs(z)==3)p.ledge(x,hi-1,z,abs(x)%4==0?SPRUCE_SLAB:OAK_SLAB);
        }
        // A red coat with five gold buttons, opposite the blue
        // hat whose brim a roof tiler exchanged for the sixth.
        if(red){
            p.panel(-4,12,3,new Block[]{OAK,SCARLET,PLUM,GOLD,BOND},
                "  14441  "," 1143411 ","112131211","122131221","42 131 24","   131   ","  11211  ");
        }else{
            p.panel(-5,12,3,new Block[]{OAK,BLUE,SEA,LIT,BOND,BRASS},
                "       44  ","    1144   ","   11221   ","   22221   ","   53355   "," 111111111 ","00000000000");
        }
        for(int x:new int[]{-3,3}){
            p.post(x,8,2,10,PINE);
            p.put(x,9,3,bright);
            p.put(x,11,2,LANTERN);
        }
        p.across(-3,9,2,3,OAK);
        p.box(-2,1,-1,2,1,-1,STRIPPED_OAK_LOG);
        p.put(-1,2,-1,red?LOOM:CRAFTING_TABLE);
        p.put(2,2,-1,LANTERN);
    }

    private static void tea(Stonework p,boolean shade){
        Block dye=shade?TEAL:PLUM;
        Block stripe=shade?WOOL.cyan():WOOL.pink();
        p.post(0,1,0,5,OAK);
        p.put(0,2,0,COPPER);
        p.put(0,6,0,GOLD);
        p.put(0,7,0,LANTERN);
        for(int x=-3;x<=3;x++)for(int z=-2;z<=2;z++){
            int r=max(abs(x),abs(z));
            if(r==0 || abs(x)+abs(z)>4)continue;
            p.put(x,r<2?5:4,z,abs(x)==abs(z)||z==0||x==0?dye:r==1?stripe:WOOL.white());
        }
        for(int s:SIDES){
            p.put(s,1,0,BARREL);
            p.put(s,2,0,s<0?FLOWER_POT:LANTERN);
            p.stair(3*s,1,0,SPRUCE_STAIRS,s<0?WEST:EAST);
            p.ledge(3*s,3,0,SPRUCE_SLAB);
        }
    }

    private static void loom(Stonework p,boolean red){
        Block flag=red?PINK:WOOL.blue();
        p.across(-3,1,0,3,OAK);
        for(int s:SIDES){
            p.post(3*s,2,0,5,PINE);
            p.put(3*s,3,0,GOLD);
            p.put(3*s,6,0,LANTERN);
            p.put(2*s,1,1,BARREL);
            p.put(2*s,2,1,s<0?POTTED_FERN:FLOWER_POT);
            p.put(4*s,1,0,COMPOSTER);
        }
        p.put(0,1,1,LOOM);
        p.across(-3,5,0,3,OAK);
        for(int u=-2;u<=2;u++){
            p.put(u,4,0,u%2==0?flag:WOOL.white());
            p.put(u,3,0,abs(u)==1?flag:BOND);
            if(u%2==0)p.put(u,2,0,u==0?BRASS:flag);
        }
    }

    private static void tree(Stonework p){
        for(int x=-8;x<=8;x++)for(int z=-8;z<=8;z++){
            int d=(int)round(hypot(x,z));
            if(d>8)continue;
            boolean spoke=max(abs(x),abs(z))==abs(x)+abs(z) || abs(x)==abs(z);
            Block b=d==8?BOND:d==7?MINT:d==6?PALE:spoke?STRIPPED_OAK_LOG:
                d<=2?PLUM:(x+z)%2==0?BIRCH_PLANKS:OAK_PLANKS;
            if(spoke && d>=6)b=d==7?GOLD:d==8?LIT:BRASS;
            p.put(x,0,z,b);
        }
        p.post(0,1,0,14,OAK);
        for(int y=1;y<=12;y+=3)p.put(0,y,0,COPPER_ROSE);
        p.put(0,13,0,GOLD);
        p.put(0,14,0,LIT);
        p.put(0,15,0,TEAL);
        for(int s:SIDES){
            p.post(s,1,0,2,LOW);
            p.post(0,1,s,2,LOW);
            p.put(s,3,0,LANTERN);
            p.put(0,3,s,LANTERN);
            p.leaf(s,13,0,FLOWERING_AZALEA_LEAVES);
            p.leaf(0,13,s,AZALEA_LEAVES);
        }
        Block[] streamers={SUN,SCARLET,PINK,PURPLE,WOOL.lightBlue(),SEA,GREEN,PEACH};
        for(int k=0;k<8;k++){
            double a=PI*.25*k;
            int x=(int)round(sin(a)*7),z=(int)round(cos(a)*7);
            p.post(x,1,z,6,PINE);
            p.put(x,1,z,LOW);
            p.put(x,4,z,GOLD);
            p.put(x,7,z,LANTERN);
            int lastX=0,lastZ=0,bottom=12;
            for(int i=1;i<=7;i++){
                int u=(int)round(sin(a)*i),v=(int)round(cos(a)*i);
                int height=6+(8-i)*(8-i)/8;
                p.rib(lastX,bottom,lastZ,u,height,v,streamers[k]);
                lastX=u;lastZ=v;bottom=height;
            }
            p.put(x,6,z,streamers[k]);
        }
    }

    private static void flowers(Stonework p,boolean red){
        p.across(-2,1,0,2,BOND);
        p.put(0,1,0,MINT);
        p.put(0,2,0,red?POTTED_POPPY:POTTED_BLUE_ORCHID);
        for(int s:SIDES){
            p.put(s*2,2,0,LANTERN);
            p.leaf(s,2,0,FLOWERING_AZALEA_LEAVES);
            p.stair(2*s,1,1,POLISHED_DIORITE_STAIRS,NORTH);
        }
    }

    private static void hoop(Stonework p,boolean west){
        Block b=west?PLUM:TEAL;
        for(int s:SIDES){
            int x=s*4;
            p.post(x,1,0,8,PINE);
            p.put(x,1,0,CHISELED_STONE_BRICKS);
            p.put(x,2,0,b);
            p.put(x,5,0,GOLD);
            p.put(x,8,0,b);
            p.put(x,9,0,LANTERN);
            p.corbel(3*s,5,0,SPRUCE_STAIRS,s<0?WEST:EAST);
            p.put(3*s,6,0,OAK);
            p.lamp(3*s,6,1,2,false);
            p.put(3*s,7,1,OAK);
            p.put(s*2,7,0,GOLD);
            p.put(s,7,0,BRASS);
            p.put(s,8,0,b);
            p.put(s,6,0,b);
        }
        p.across(-4,7,0,4,OAK);
        p.put(0,7,0,LIT);
        p.put(0,6,0,GOLD);
        p.put(0,8,0,GOLD);
        p.put(0,9,0,MINT);
    }
}
