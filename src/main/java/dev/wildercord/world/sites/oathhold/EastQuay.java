package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import dev.wildercord.aura.world.AuraWorld;
import java.util.List;

/** The flagged street runs through the Admiralty ground floor. The
 * broad middle walk continues at the level of all three cargo piers.
 * North, guests see the brick merchants and the customs house. South
 * are the Marlin, the soup terrace and the stores for the dry dock. */
final class EastQuay {
    private EastQuay(){}
    private static final Block POST=DARK_OAK_LOG, EDGE=DARK_OAK_PLANKS;
    static final int[] ROW={32,62,92,148,180};
    static final CivicPlan PLAN=new CivicPlan(EastQuay::build,true);

    static void place(OathholdCanvas c){
        if(!c.intersects(498,-226,558,226))return;
        PLAN.place(c);
        Admiralty.books(c);
        LeapingMarlin.stay(c);
        FishRow.goods(c);
        FishStall.place(c);
        c.spawnMob(551,2,-12,AuraWorld.OATHBOUND_BASTION,90.0F,true);
        c.spawnMob(551,2,12,AuraWorld.OATHBOUND_HALBERDIER,90.0F,true);
        c.lecternBook(552,2,6,NORTH,"Come Ashore","Pier Master",List.of(
            "Straight on for the lion and the red junk. Cross the first stone arch to reach the hart and the barley boat. The high signal is at the second arch.",
            "Turn left here for the chart school, right for the dragon. Follow the stone walk round the shore. The two short piers end in water."));
    }

    private static void build(Stonework p){
        for(int z=-221;z<=221;z++){
            p.across(502,1,z,555,z%12==0?MID:ASHLAR);
            p.across(505,1,z,532,z%10==0?ASHLAR:BOND);
            p.across(535,1,z,551,z%6==0?PALE:SMOOTH_STONE);
            p.stair(501,1,z,STONE_BRICK_STAIRS,EAST);
            if(Math.abs(z)==221)for(int x=502;x<=535;x++)p.stair(x,1,z,STONE_BRICK_STAIRS,z>0?NORTH:SOUTH);
            for(int x:new int[]{534,538,546,552}){
                p.put(x,1,z,z%12==4?LIT:x==534?TEAL:x==552?LOW:POLISHED_ANDESITE);
            }
            boolean dock=Math.abs(z)<=6 || Math.abs(Math.abs(z)-120)<=6;
            if(dock){
                p.across(535,1,z,555,z%6==0?MINT:PALE);
                for(int i:new int[]{537,546,553})p.put(i,1,z,z%6==0?GOLD:BOND);
            }else if(Math.abs(z)<210){
                p.post(555,-7,z,1,LOW);
                p.put(555,1,z,STRIPPED_DARK_OAK_LOG);
                p.put(555,2,z,DARK_OAK_FENCE);
                if(z%8==0)p.post(555,0,z,2,POST);
                if(z%16==0)p.put(555,3,z,LANTERN);
            }
        }
        for(int s:SIDES){
            for(int j:new int[]{9,26,46,76,105,111,129,162,195,207}){
                var q=p.facade(553,1,j*s,EAST);
                standard(q,j==9 || j==111 || j==129);
            }
            for(int j:new int[]{34,54,65,100,135,154,175,199}){
                var q=p.facade(554,1,j*s,WEST);
                if(j%2==0)bench(q);
                else fishBox(q,j==65);
            }
            for(int j:new int[]{15,104,133,201}){
                var q=p.facade(541,1,j*s,SOUTH);
                pylon(q);
            }
            for(int i=0;i<ROW.length;i++){
                int z=ROW[i]*s;
                var q=p.facade(541,1,z,EAST);
                cover(q,i,s);
            }
        }
        Admiralty.build(p.facade(518,0,0,EAST));
        LeapingMarlin.build(p.facade(518,0,52,EAST));
        LeapingMarlin.soup(p.facade(518,0,82,EAST));
        FishRow.build(p);
    }

    private static void standard(Stonework q,boolean high){
        int y=high?15:9;
        q.box(-1,1,-1,1,1,1,LOW);
        q.post(0,2,0,y,POST);
        q.put(0,3,0,BRASS);
        q.put(0,y+1,0,GOLD);
        q.put(0,y+2,0,LANTERN);
        q.along(0,9,-4,2,STRIPPED_DARK_OAK_LOG);
        q.rib(0,6,0,0,9,-3,SPRUCE_PLANKS);
        q.lamp(0,8,-4,3,false);
        q.lamp(0,8,2,2,false);
        if(high){
            q.along(0,y,1,3,POST);
            banner(q,0,y-1,3,2,8,BLUE);
        }
    }

    private static void bench(Stonework p){
        for(int i=-2;i<=2;i++){
            p.stair(i,1,0,SPRUCE_STAIRS,NORTH);
            if(Math.abs(i)==2)p.put(i,1,0,SPRUCE_FENCE);
        }
    }

    private static void fishBox(Stonework q,boolean ore){
        q.box(-1,1,0,1,1,2,DARK_OAK_PLANKS);
        q.box(-1,2,1,0,2,2,ore?RAW_IRON_BLOCK:PACKED_ICE);
        q.put(0,2,0,LANTERN);
        q.put(-1,2,0,BARREL);
        q.put(1,2,1,BARREL);
        q.put(1,2,2,COMPOSTER);
        q.put(-1,3,2,ore?RAW_GOLD_BLOCK:BLUE_ICE);
    }

    private static void pylon(Stonework p){
        p.box(-1,1,-1,1,1,1,LOW);
        p.post(0,2,0,5,QUARTZ_PILLAR);
        p.put(0,6,0,GOLD);
        p.put(0,7,0,LIT);
        p.put(0,8,0,DARK_OAK_SLAB);
        for(int s:SIDES){
            p.put(s,2,0,FLOWER_POT);
            p.put(0,2,s,POTTED_FERN);
        }
    }

    private static void cover(Stonework q,int i,int s){
        int index=Math.floorMod(i+s,3);
        var cloth=index==0?WOOL.blue():index==1?WOOL.cyan():WOOL.orange();
        q.box(-6,1,-2,6,1,-2,EDGE);
        q.box(-6,2,-2,6,5,-2,OAK_PLANKS);
        for(int k=-6;k<=6;k++){
            int color=Math.floorMod(k,4);
            Block stripe=color<2?cloth:WOOL.white();
            for(int j=-3;j<=4;j++){
                int y=(i==0?10:8)-(j+3)/2;
                q.put(k,y,j,stripe);
                if((j+3)%2==1)q.put(k,y-1,j,stripe);
            }
            if(Math.abs(k)==6){
                q.post(k,1,-2,9,POST);
                q.post(k,1,3,5,POST);
                q.put(k,10,-2,BRASS);
                q.put(k,11,-2,LANTERN);
                q.along(k,5,-2,3,POST);
            }
            if(k%3==0)q.lamp(k,5,1,2,false);
        }
        q.across(-6,8,-2,6,POST);
        q.across(-6,6,-2,6,POST);
        q.across(-6,4,-1,6,EDGE);
        q.across(-5,1,2,5,SPRUCE_PLANKS);
        for(int k=-5;k<=5;k++){
            Block goods=switch(i){
                case 0->k%4==0?LIT:k%3==0?PRISMARINE:PACKED_ICE;
                case 1->k%2==0?HAY_BLOCK:k%3==0?MELON:PUMPKIN;
                case 2->k%3==0?BARREL:k%4==0?COMPOSTER:SPONGE;
                case 3->k%3==0?MINT:k%2==0?COPPER:RAW_COPPER_BLOCK;
                default->k%3==0?BOOKSHELF:k%2==0?LOOM:BARREL;
            };
            q.put(k,2,2,goods);
            if(Math.abs(k)==5)q.put(k,3,2,LANTERN);
            if(k%3!=0)q.put(k,3,-1,i==0?PACKED_ICE:i==3?COPPER:BARREL);
            q.put(k,2,-1,SPRUCE_PLANKS);
        }
        for(int k:new int[]{-5,5}){
            q.put(k,1,3,COMPOSTER);
            q.leaf(k,2,3,FLOWERING_AZALEA_LEAVES);
        }
        q.put(0,1,-1,BARREL);
        if(i==0){
            q.across(-6,5,3,6,STRIPPED_SPRUCE_LOG);
            for(int x:SIDES){
                q.post(x*6,5,3,7,POST);
                q.post(x*6,9,-2,11,POST);
                q.put(x*6,12,-2,BRASS);
                q.put(x*6,13,-2,LANTERN);
                q.rib(x*6,5,3,x*6,8,-2,POST);
            }
            q.across(-6,9,-2,6,POST);
            for(int x=-3;x<=3;x+=3)q.post(x,6,1,7,IRON_CHAIN);
            for(int k=-3;k<=3;k+=2){
                q.put(k,2,2,PACKED_ICE);
                q.put(k,4,3,IRON_CHAIN);
            }
        }
        for(int d:SIDES){
            int x=d*6;
            q.post(x,1,4,2,BARREL);
            q.put(x,3,4,i%2==0?POTTED_BLUE_ORCHID:POTTED_ALLIUM);
            q.put(x,1,5,COMPOSTER);
            q.leaf(x,2,5,AZALEA_LEAVES);
            q.put(x,3,5,d<0?CORNFLOWER:ALLIUM);
            q.along(x,5,3,5,POST);
            q.put(x,4,5,net.minecraft.world.level.block.Blocks.LANTERN.defaultBlockState()
                .setValue(net.minecraft.world.level.block.LanternBlock.HANGING,true));
            for(int j=1;j<=3;j++){
                q.put(x+d,1,j,j==2?BARREL:SPRUCE_PLANKS);
                if(j!=3)q.put(x+d,2,j,i%2==0?SPONGE:CARVED_PUMPKIN);
            }
            q.leaf(x,5,4,FLOWERING_AZALEA_LEAVES);
            q.leaf(x+d,5,4,AZALEA_LEAVES);
            q.leaf(x+d,4,4,AZALEA_LEAVES);
        }
    }
}
