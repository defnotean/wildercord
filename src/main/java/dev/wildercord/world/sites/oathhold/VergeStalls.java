package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.Garrison.BEAM;
import static dev.wildercord.world.sites.oathhold.Garrison.TIMBER;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Signs face both directions of the cart road. Each one names the
 * yard on its wall side and the workbench on its town side. The last
 * two columns of the plot remain open all the way past the stall. */
final class VergeStalls {
    private VergeStalls(){}
    static void draw(Stonework p,WallCourt q){
        var shade=Garrison.color(q.turn());
        var silk=switch(q.use()){
            case STAIRS -> WOOL.purple();
            case MESS -> WOOL.orange();
            case INFIRMARY -> WOOL.lightBlue();
            case STABLE -> WOOL.brown();
            case ORCHARD -> WOOL.lime();
            case BOWYER -> WOOL.green();
            case ARMORER -> WOOL.black();
        };
        wayside(p,q,silk);
        sign(p.facade(-21,0,25,WEST),q,shade,silk);
        shop(p,q,shade,silk);
    }

    private static void wayside(Stonework p,WallCourt q,Block silk){
        // Raised planters sit back from the wheel ruts. A course is
        // still five blocks clear even beside the largest tree.
        int index=q.use().ordinal()+q.turn();
        Block tile=index%3==0?COPPER_ROSE:index%3==1?COPPER:MINT;
        for(int u=-24;u<=23;u++){
            int n=Math.floorMod(u+21,12);
            if(n==0 || n==1){
                p.put(u,0,22,tile);p.put(u,0,28,tile);
            }
            if(n==3 || n==10){
                p.put(u,0,21,LOW);p.put(u,0,29,LOW);
            }
            if(u==-21 || u==3){
                for(int i:new int[]{-2,-1,1,2})for(int s:SIDES)
                    p.put(u+i,0,25+s*(3-Math.abs(i)),Math.abs(i)==1?tile:BRASS);
                p.put(u,0,25,CHISELED_STONE_BRICKS);
                p.put(u-1,0,25,PALE);p.put(u+1,0,25,PALE);
            }else if((u+24)%6==0)p.put(u,0,25,PALE);
        }
        // Twin fares. At a terminus the outside stone points back
        // across the road. Keep the whole track flush for walkers.
        for(int i:new int[]{22,28}){
            p.put(-16,0,i,LODESTONE);
            p.put(-17,0,i,BRASS);
            p.put(-15,0,i,BRASS);
        }
        int x=index%2==0?17:-15;
        for(int i=-2;i<=2;i++){
            p.put(x+i,0,20,LOW);
            p.put(x+i,1,20,Math.abs(i)==2?CHISELED_STONE_BRICKS:BOND);
        }
        for(int s:SIDES){
            if(s<0)p.put(x+2*s,2,20,LANTERN);
            else p.put(x+2*s,2,20,POTTED_AZURE_BLUET);
            p.leaf(x+s,2,20,s<0?OAK_LEAVES:FLOWERING_AZALEA_LEAVES);
        }
        Block leaf=index%3==0?CHERRY_LEAVES:index%3==1?OAK_LEAVES:FLOWERING_AZALEA_LEAVES;
        int h=7+index%3;
        p.post(x,1,20,h,OAK_LOG);
        p.put(x,3,20,BEAM);
        for(int s:SIDES){
            p.rib(x,h-3,20,x+s*2,h-1,20,OAK_LOG);
            p.put(x+s*2,h-1,20,SHROOMLIGHT);
        }
        for(int z=-1;z<=2;z++)for(int i=-3;i<=3;i++){
            int edge=Math.abs(i)+Math.abs(z);
            if(edge>4 || edge==4 && (i+index)%3==0)continue;
            p.leaf(x+i,h,20+z,leaf);
            if(edge<=3)p.leaf(x+i,h+1,20+z,leaf);
            if(edge<=1)p.leaf(x+i,h+2,20+z,leaf);
            if(i*z!=0 && edge<4)p.leaf(x+i,h-1,20+z,leaf);
        }

        int b=x<0?16:-15;
        switch(index%3){
            case 0 -> {
                p.across(b-1,1,20,b+1,SPRUCE_PLANKS);
                p.put(b-2,1,20,BARREL);p.put(b+2,1,20,BARREL);
                p.put(b-2,2,20,LANTERN);
                p.put(b+2,2,20,q.use()==WallCourt.Use.ARMORER?ANVIL:COMPOSTER);
                p.put(b,2,20,silk);
            }
            case 1 -> {
                for(int i=-2;i<=2;i++)p.stair(b+i,1,20,SPRUCE_STAIRS,NORTH);
                p.put(b-2,1,20,CHISELED_STONE_BRICKS);
                p.put(b-2,2,20,LANTERN);
                p.put(b+2,1,20,BARREL);
                p.put(b+2,2,20,POTTED_FERN);
            }
            default -> {
                p.post(b-2,1,20,6,TIMBER);p.put(b-2,2,20,GOLD);
                p.across(b-2,6,20,b+1,TIMBER);
                p.across(b-1,5,20,b,silk);
                p.across(b-1,4,20,b,silk);
                p.lamp(b+1,5,20,2,false);
                p.put(b,1,20,BARREL);
                p.put(b+1,1,20,BARREL);
                p.put(b,2,20,silk);
            }
        }
    }

    private static void sign(Stonework a,WallCourt q,Block shade,Block silk){
        int rise=switch(q.use()){
            case ORCHARD,STABLE -> 14;
            case STAIRS,INFIRMARY -> 17;
            case BOWYER,ARMORER -> 18;
            default -> 15;
        };
        boolean fair=q.use()==WallCourt.Use.ORCHARD || q.use()==WallCourt.Use.MESS;
        Block top=fair?SPRUCE_PLANKS:q.use()==WallCourt.Use.ARMORER?NIGHT:DARK;
        for(int s:SIDES){
            int x=s*6;
            a.post(x,1,0,rise+1,fair?BEAM:TIMBER);
            a.post(x,1,0,2,LOW);
            a.put(x,1,0,CHISELED_STONE_BRICKS);
            a.put(x,3,0,GOLD);
            a.put(x,rise-1,0,BRASS);
            a.put(x,rise+1,0,CHISELED_POLISHED_BLACKSTONE);
            a.put(x,rise+2,0,GOLD);
            a.put(x,rise+3,0,LANTERN);
            a.post(x-s,rise-3,0,rise-1,SPRUCE_FENCE);
            a.corbel(x-s,rise-4,0,SPRUCE_STAIRS,s>0?EAST:WEST);
            for(int j:SIDES){
                a.put(x,4,j,SPRUCE_FENCE);
                a.put(x,5,j,LANTERN);
                a.post(x,rise-6,j,rise-1,shade);
                a.put(x,rise-2,j,WOOL.white());
                a.put(x,rise-6,j,BRASS);
                a.put(x,rise-7,j,IRON_CHAIN);
                a.put(x,rise-8,j,IRON_BARS);
                a.corbel(x,rise-2,j*2,SPRUCE_STAIRS,j>0?NORTH:SOUTH);
                a.put(x,rise-1,j*2,TIMBER);
                a.put(x,rise,j*2,top);
                a.lamp(x,rise-3,j*2,2,q.use()==WallCourt.Use.INFIRMARY);
            }
        }
        a.across(-7,rise,0,7,TIMBER);
        if(fair){
            for(int i=-5;i<=5;i++){
                int y=rise-2+Math.abs(i)/3;
                a.post(i,y,0,rise-1,i%2==0?silk:WOOL.white());
                if((i&1)==1)a.put(i,y-1,0,shade);
                if(i%2==0)a.put(i,rise+1,0,SPRUCE_FENCE);
            }
        }else{
            for(int j:SIDES){
                a.across(-7,rise,j,7,top);
                a.across(-5,rise-1,j,5,silk);
                a.across(-6,rise+1,j,6,top);
                for(int i:new int[]{-5,-3,3,5}){
                    a.put(i,rise-1,j,BRASS);
                    a.corbel(i,rise-2,j,SPRUCE_STAIRS,j>0?NORTH:SOUTH);
                }
            }
            a.across(-5,rise+1,0,5,q.turn()==0?TEAL:q.turn()==1?COPPER:MINT);
            int height=q.use()==WallCourt.Use.STAIRS?3:q.use()==WallCourt.Use.ARMORER?2:1;
            for(int i=0;i<height;i++){
                int w=4-i*2;
                a.across(-w,rise+2+i,0,w,top);
                a.put(0,rise+2+i,0,i==height-1?GOLD:LIT);
            }
        }
        a.post(0,rise-3,0,rise-1,IRON_CHAIN);
        int y=rise-3;
        // Amber, brass and enamel on both faces. The open centres
        // frame the next station from the saddle.
        Block[] ink={GOLD,BRASS,LIT,WHITE,TEAL,COPPER,CONCRETE.red(),NIGHT,CONCRETE.lime(),MINT};
        if(q.use()==WallCourt.Use.STABLE){
            a.across(-3,y+1,0,3,BEAM);
            for(int s:SIDES)a.put(3*s,y,0,IRON_CHAIN);
        }
        switch(q.use()){
            case STAIRS -> a.panel(-4,y,0,ink,
                "   101   ",
                "  10201  ",
                "  02201  ",
                "  02201  ",
                " 1020011 ",
                "102222201",
                "   050   ",
                "    1    ");
            case STABLE -> a.panel(-4,y,0,ink,
                " 00   00 ",
                " 72   27 ",
                " 73   37 ",
                " 70   07 ",
                " 7733377 ",
                "  77277  ");
            case ARMORER -> a.panel(-4,y,0,ink,
                "    0    ",
                "    5    ",
                "    7    ",
                " 0011100 ",
                " 1 323 1 ",
                "   323   ",
                "   323   ",
                "   323   ",
                "    2    ");
            case MESS -> a.panel(-4,y,0,ink,
                "    0    ",
                "   033   ",
                "   303   ",
                "   033   ",
                " 5222225 ",
                "  65556  ",
                "   666   ");
            case BOWYER -> a.panel(-4,y,0,ink,
                "   00    ",
                "   710   ",
                "   7110  ",
                "44 7  13 ",
                " 42222223",
                "44 7  13 ",
                "   7110  ",
                "   710   ",
                "   00    ");
            case ORCHARD -> a.panel(-4,y,0,ink,
                "  884    ",
                "   4408  ",
                "  06660  ",
                "  62665  ",
                "  66665  ",
                "   655   ");
            case INFIRMARY -> a.panel(-4,y,0,ink,
                "    4    ",
                "    4    ",
                "3   2   3",
                "334222433",
                " 3342433 ",
                "  34443  ",
                "   404   ",
                "    2    ");
        }
        a.across(-3,0,0,3,q.turn()==0?MINT:q.turn()==1?COPPER:TEAL);
        a.put(0,0,0,CHISELED_QUARTZ_BLOCK);
        for(int s:SIDES)a.put(s*3,0,0,LIT);
    }

    private static void shop(Stonework p,WallCourt q,Block shade,Block silk){
        int style=q.use().ordinal()%3;
        for(int u:new int[]{-22,-19}){
            p.along(u,0,32,40,TIMBER);
            for(int v:new int[]{32,38}){
                p.post(u,1,v,5,SPRUCE_FENCE);
                p.put(u,1,v,TIMBER);
                p.put(u,5,v,GOLD);
                p.put(u,2,v,v==38?LIT:BRASS);
            }
        }
        p.across(-22,1,38,-19,SPRUCE_PLANKS);
        p.along(-22,1,32,38,BARREL);
        p.along(-19,1,32,38,SPRUCE_PLANKS);
        for(int u=-22;u<=-19;u++)for(int v=32;v<=38;v++){
            if(u==-22 || u==-19 || v==38)p.put(u,0,v,LOW);
            else p.put(u,0,v,q.turn()==0?BIRCH_PLANKS:OAK_PLANKS);
        }
        for(int v:new int[]{32,38})p.across(-21,5,v,-20,TIMBER);
        for(int u=-23;u<=-18;u++){
            int edge=Math.min(u+23,-18-u);
            for(int v=31;v<=39;v++){
                // Orchard trees reach just to the outside eave.
                if(u==-18 && v>=36 || v==31 && u==-21)continue;
                int end=Math.abs(v-35);
                int h=style==0?6+edge:style==1?6+(4-end)/2:6+(edge==2?2:edge);
                Block b=v%3==0?WOOL.white():((v+q.turn())&1)==0?shade:silk;
                if(style==1)b=u<=-22 || u>=-19?silk:WOOL.white();
                if(style==2)b=end==4?shade:edge==2?TEAL:edge==1?MINT:TIMBER;
                p.put(u,h,v,b);
                if(end==4 || edge==0 || h>6)p.put(u,h-1,v,b);
            }
        }
        for(int u:new int[]{-22,-19})p.along(u,5,33,37,TIMBER);
        p.across(-21,6,34,-20,BEAM);
        p.put(-20,5,34,TIMBER);
        p.lamp(-20,4,34,1,false);
        p.put(-21,1,38,CRAFTING_TABLE);
        p.put(-20,1,38,BARREL);
        p.put(-21,2,38,LANTERN);
        switch(q.use()){
            case STAIRS -> {
                p.put(-21,1,38,CARTOGRAPHY_TABLE);
                p.put(-19,2,36,LECTERN);
                p.along(-22,2,33,36,BOOKSHELF);
                p.put(-22,3,34,POTTED_FERN);
            }
            case STABLE -> {
                p.put(-20,1,38,WATER_CAULDRON);
                p.along(-22,2,34,36,HAY_BLOCK);
                p.put(-22,3,35,HAY_BLOCK);
                p.put(-19,2,35,LOOM);
            }
            case BOWYER -> {
                p.put(-21,1,38,FLETCHING_TABLE);
                p.along(-22,2,34,36,TARGET);
                p.put(-19,2,34,BARREL);
                p.put(-19,2,36,BAMBOO_BLOCK);
            }
            case ARMORER -> {
                p.put(-21,1,38,SMITHING_TABLE);
                p.put(-19,2,34,GRINDSTONE);
                p.put(-19,2,36,ANVIL);
                p.along(-22,2,33,36,IRON_BARS);
                p.put(-22,2,34,IRON_BLOCK);
                p.put(-22,3,34,LANTERN);
            }
            case MESS -> {
                p.put(-21,1,38,SMOKER);
                p.put(-19,2,36,CAKE);
                p.put(-19,2,34,CAKE);
                p.along(-22,2,34,36,MELON);
                p.put(-22,3,35,PUMPKIN);
            }
            case ORCHARD -> {
                p.put(-20,1,38,COMPOSTER);
                p.along(-22,2,34,36,BEEHIVE);
                for(int v=33;v<38;v++){
                    p.leaf(-22,3,v,FLOWERING_AZALEA_LEAVES);
                    p.put(-19,2,v,v%2==0?POTTED_DANDELION:POTTED_POPPY);
                }
            }
            case INFIRMARY -> {
                p.put(-19,2,33,BREWING_STAND);
                p.put(-19,2,36,BREWING_STAND);
                p.put(-20,1,38,WATER_CAULDRON);
                p.along(-22,2,34,36,WOOL.white());
                p.put(-22,3,34,POTTED_AZURE_BLUET);
            }
        }
    }
}
