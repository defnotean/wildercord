package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** The Eight Drapers' Court. Stall keepers face one another over the
 * crossed-sword arcade. The yard behind them is for itinerant sellers. */
final class GrandBazaar {
    private GrandBazaar(){}
    private static final Block WOOD=STRIPPED_DARK_OAK_LOG, RAIL=STRIPPED_SPRUCE_LOG;
    private static final Block[] CLOTH={WOOL.red(),WOOL.blue(),WOOL.green(),WOOL.cyan(),
        WOOL.purple(),WOOL.orange(),WOOL.yellow(),WOOL.magenta()};
    private static final Block[] TOOLS={SMOKER,LOOM,BREWING_STAND,BARREL,
        CARTOGRAPHY_TABLE,STONECUTTER,SMOKER,LOOM};
    private static final Block[] GIFTS={CAKE,WOOL.pink(),POTTED_BLUE_ORCHID,SEA_PICKLE,
        SMALL_AMETHYST_BUD,OAK_SLAB,MELON,WOOL.lightBlue()};
    static final CivicPlan PLAN=new CivicPlan(GrandBazaar::build);

    private static void build(Stonework p){
        for(int x=-122;x<=-38;x++)for(int z=89;z<=152;z++){
            int r=(int)Math.round(Math.hypot(x+84,z-114));
            int line=Math.abs(z-114);
            Block b=line<=3?MUD_BRICKS:line==4?LOW:line==5?PALE:(x+z)%6==0?MID:ASHLAR;
            if((x+4)%16==0 && line>5)b=PALE;
            if(r<=12)b=r==12?LOW:r==11?BRASS:r==8?MINT:PALE;
            if((x== -84 || z==114) && r==11)b=LIT;
            p.put(x,0,z,b);
        }
        int[] shops={-106,-88,-70,-54};
        for(int i=0;i<4;i++){
            canopy(p.facade(shops[i],0,100,SOUTH),i,true);
            canopy(p.facade(shops[i],0,128,NORTH),i+4,true);
        }
        for(int i=0;i<6;i++){
            canopy(p.facade(-112+12*i,0,143,NORTH),(i+5)%8,false);
        }
        for(int i=0;i<3;i++){
            canopy(p.facade(-119,0,95+(i==0?0:i==1?11:32),EAST),(i+3)%8,false);
            canopy(p.facade(-41,0,96+i*14,WEST),i==0?1:i==1?6:2,false);
        }
        arcade(p.facade(-84,0,114,SOUTH));
        for(int s:SIDES){
            // From ridge to ridge, cloth and bell lights follow a hanging chain.
            int z=114+s*14;
            for(int i=0;i<3;i++){
                int a=shops[i],b=shops[i+1],m=(a+b)/2;
                for(int x=a+1;x<b;x++){
                    int h=12+Math.min(2,(x-m)*(x-m)/22);
                    p.put(x,h,z,OathholdStreetscape.chainAxis(Direction.Axis.X));
                    int far=Math.abs(x-m)+1;
                    if(12+Math.min(2,far*far/22)>h){
                        p.put(x,h+1,z,BRASS);
                        p.put(x,h,z,GOLD);
                    }
                    int k=(x-a)/3;
                    if(x==m)p.lamp(x,h-1,z,1,false);
                    else if(k%2==1 && x<b-2)p.post(x,h-1-(x%3==0?1:0),z,h-1,
                        k==3?WOOL.white():CLOTH[s>0?i:i+4]);
                }
            }
        }
        for(int x:new int[]{-116,-97,-79,-62,-45})for(int z:new int[]{91,150}){
            if(z==91 && x== -45)continue;
            flambeau(p,x,0,z);
        }
    }

    private static void canopy(Stonework p,int kind,boolean shop){
        int w=shop?5:3,d=shop?3:2,beam=shop?6:5;
        Block cloth=CLOTH[kind];
        p.box(-w,0,-d,w,0,d,SPRUCE_PLANKS);
        p.across(-w+1,1,-d,w-1,RAIL);
        p.across(-w+1,1,2,w-1,WOOD);
        for(int s:SIDES){
            for(int t:SIDES){
                p.post(w*s,1,d*t,beam,WOOD);
                p.put(w*s,2,d*t,RAIL);
                p.put(w*s,beam-1,d*t,GOLD);
                p.corbel((w-1)*s,beam-1,d*t,DARK_OAK_STAIRS,s>0?EAST:WEST);
            }
            p.across(-w,beam,d*s,w,WOOD);
            p.along(s*w,beam,-d,d,WOOD);
            p.post(w*s,beam+1,0,beam+d,WOOD);
            p.put(w*s,beam+d+1,0,GOLD);
            p.lamp((w-1)*s,beam-1,d,1,false);
        }
        for(int x=-w-1;x<=w+1;x++){
            boolean band=(Math.abs(x)/2)%2==1;
            Block b=band?WOOL.white():cloth;
            for(int z=-d-1;z<=d+1;z++){
                int h=beam+d+1-Math.abs(z);
                p.put(x,h,z,b);
                if(Math.abs(z)==d+1)p.put(x,h-1,z,band?WOOL.white():x%2==0?b:BRASS);
            }
        }
        p.across(-w-1,beam+d+2,0,w+1,WOOD);
        p.put(-w,beam+d+3,0,GOLD);
        p.put(w,beam+d+3,0,GOLD);
        if(shop){
            p.post(0,beam+d+3,0,14,WOOD);
            p.put(0,15,0,LIT);
            p.across(1,14,0,3,cloth);
            p.across(1,13,0,2,cloth);
        }
        p.put(-w+1,1,2,BARREL);
        p.put(1,1,2,TOOLS[kind]);
        p.put(-1,2,2,cargo(GIFTS[kind]));
        p.put(w-1,2,-d,LANTERN);
        p.post(-w+1,2,-d,3,BARREL);
        p.put(0,2,-d,CRAFTING_TABLE);
        if(!shop)return;
        p.put(w-2,2,2,POTTED_FERN);
        p.across(-3,4,-d,3,SPRUCE_PLANKS);
        p.across(-3,2,-d-1,3,OAK_SLAB);
        p.put(3,5,-d,LANTERN);
        p.put(-3,5,-d,LANTERN);
        p.put(0,5,-d,LIT);
        p.put(4,1,-d+1,BARREL);
        p.put(4,2,-d+1,BARREL);
        p.put(3,1,-d+1,BARREL);
        switch(kind){
            case 0,6 -> {
                p.box(-3,2,-d,-1,3,-d,BRICKS);
                p.put(-2,2,-d,SMOKER);
                p.put(2,2,-d,CAKE);
                p.put(3,2,-d,HAY_BLOCK);
                p.put(-3,2,2,kind==0?PUMPKIN:CAKE);
                p.put(1,5,-d,FLOWER_POT);
            }
            case 1,7 -> {
                for(int u=-3;u<=3;u++){
                    p.post(u,2,-d,3,CLOTH[Math.floorMod(kind+u,8)]);
                    p.put(u,5,-d,CLOTH[Math.floorMod(kind+u+1,8)]);
                }
                p.put(2,2,-d+1,LOOM);
                p.put(-3,2,2,kind==1?WOOL.lightBlue():WOOL.black());
            }
            case 2 -> {
                Block[] herbs={POTTED_BROWN_MUSHROOM,POTTED_FERN,POTTED_AZURE_BLUET,
                    POTTED_CRIMSON_FUNGUS,POTTED_ALLIUM,POTTED_OAK_SAPLING};
                for(int u=0;u<6;u++)p.put(u-3,2,-d,herbs[u]);
                for(int u=-2;u<=2;u++)p.put(u,5,-d,herbs[3-u]);
                p.put(-3,2,2,BREWING_STAND);
            }
            case 3 -> {
                p.across(-3,2,-d,3,PACKED_ICE);
                for(int u=-2;u<=2;u+=2)p.put(u,3,-d,cargo(SEA_PICKLE));
                p.across(-3,1,2,0,PACKED_ICE);
                p.put(-3,2,2,cargo(DEAD_HORN_CORAL));
                p.put(-4,3,-d,WET_SPONGE);
            }
            case 4 -> {
                for(int u=-3;u<=3;u++)p.put(u,2,-d,STAINED_GLASS.purple());
                p.post(0,2,-d,3,AMETHYST_BLOCK);
                p.put(-2,2,-d,GOLD);
                p.put(2,2,-d,EMERALD_BLOCK);
                p.put(-3,2,2,AMETHYST_CLUSTER);
                p.put(1,5,-d,MEDIUM_AMETHYST_BUD);
            }
            case 5 -> {
                p.across(-3,2,-d,3,CRAFTING_TABLE);
                p.across(-3,3,-d,3,CHERRY_LOG);
                p.post(3,1,-d+1,2,STRIPPED_PALE_OAK_LOG);
                p.put(-3,2,2,GRINDSTONE);
                p.put(2,5,-d,CHISELED_TUFF);
            }
        }
    }

    private static void arcade(Stonework p){
        base(p,0,0,0,7,6,2,BOND);
        p.box(-5,1,-4,5,9,4,ASHLAR);
        p.box(-6,8,-5,6,8,5,LOW);
        base(p,0,9,0,7,6,2,PALE);
        base(p,0,10,0,6,5,1,WHITE);
        p.box(-6,1,-2,6,5,2,AIR);
        p.box(-6,6,-1,6,6,1,AIR);
        for(int s:SIDES){
            var a=p.facade(5*s,0,0,s>0?EAST:WEST);
            mould(a,0,1,1,3,3,3,BOND);
            a.put(0,7,1,LIT);
            a.put(0,8,1,GOLD);
            for(int t:SIDES){
                a.post(t*4,1,1,7,QUARTZ_PILLAR);
                a.put(t*4,2,1,GOLD);
                a.put(t*4,4,1,LIT);
                a.put(t*4,7,1,GOLD);
                a.put(t*4,10,1,CHISELED_QUARTZ_BLOCK);
                a.put(t*4,11,1,LANTERN);
            }
            var b=p.facade(0,0,4*s,s>0?SOUTH:NORTH);
            for(int t:SIDES){
                b.post(t*4,1,1,7,PALE);
                b.put(t*4,6,1,LIT);
                b.post(t*4,1,2,2,LOW);
                b.put(t*4,3,2,LANTERN);
                for(int u=0;u<=3;u++){
                    b.put(u*t,1,2,MUD_BRICKS);
                    b.leaf(u*t,2,2,FLOWERING_AZALEA_LEAVES);
                }
            }
            banner(b,0,8,1,2,7,BLUE);
        }
        for(int x=-4;x<=4;x+=4)p.put(x,7,0,LIT);
        p.box(-1,1,-3,1,4,-3,AIR);
        p.put(0,5,-3,LIT);
        // The swords are point down. Edges, fuller, guard and grip are
        // different volumes, so both sides read from the upper windows too.
        for(int s:SIDES){
            int z=s;
            for(int h=0;h<=19;h++){
                int x=Math.round(s*(h*.7f-6.5f)),y=11+h;
                p.across(x-1,y,z,x+1,WHITE);
                p.put(x-s,y,z,IRON_BLOCK);
                p.put(x,y,z+s,h%4==2?LIT:PALE);
                p.put(x,y,0,MID);
                if(h>2 && h<18)p.put(x+s,y,z,QUARTZ_PILLAR);
            }
            int x=s*7;
            p.rib(x,30,z,11*s,36,z,NIGHT);
            p.rib(x,30,z+s,11*s,36,z+s,DARK);
            for(int t:SIDES){
                p.rib(x-t*4,30+t*s*3,z+t, x+t*4,30-t*s*3,z+t,BRASS);
                p.rib(x-t*4,31+t*s*3,z, x+t*4,31-t*s*3,z,GOLD);
                p.put(x+t*4,31-t*s*3,z+s,LIT);
            }
            p.put(x,31,z+2*s,LIT);
            p.box(11*s-1,36,z-1,11*s+1,37,z+1,GOLD);
            p.put(11*s,37,z+2*s,LIT);
            p.put(11*s,38,z,GOLD);
            p.rib(5*s,11,0,10*s,13,0,BRASS);
            p.rib(10*s,13,0,14*s,21,0,GOLD);
            for(int j=0;j<5;j++){
                int u=9+j;
                p.rib(u*s,12+j*2,0,(u+3)*s,13+j*2,0,GOLD);
                p.rib(u*s,12+j*2,0,(u-1)*s,15+j*2,0,BRASS);
                p.put((u+3)*s,14+j*2,0,BRASS);
            }
        }
        ring(p,0,26,0,7,GOLD);
        ring(p,0,26,0,6,BRASS);
        for(int k=3;k<=13;k++)ray(p,0,26,0,k*Math.PI/16,7,k%2==0?10:9,k%2==0?GOLD:BRASS);
        p.post(0,32,0,38,GOLD);
        p.put(0,39,0,LIT);
    }
}
