package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static java.lang.Math.*;

/** The interval between the back walls along the canal and the
 * ordinary wards. Leave seven clear blocks along the carriageway,
 * including the drinking and seed stations. Every bridge lines up
 * with a cross path, even when rebuilt through a chunk corner. */
final class ReturningGardens {
    private ReturningGardens(){}
    record Dye(Block wood,Block leaf,Block shade,Block fruit,Block flower,Block wall,
               Block trim,Block tile,Block glass,Block silk,Block stair,Block plank){}
    static Dye dye(GardenStreet a){
        return switch(a){
            case LILAC->new Dye(STRIPPED_CHERRY_LOG,CHERRY_LEAVES,FLOWERING_AZALEA_LEAVES,
                STAINED_GLASS.pink(),ALLIUM,SMOOTH_QUARTZ,PURPUR_PILLAR,DYED_TERRACOTTA.magenta(),
                STAINED_GLASS.magenta(),WOOL.purple(),PURPUR_STAIRS,CHERRY_PLANKS);
            case APRICOT->new Dye(ACACIA_LOG,AZALEA_LEAVES,CHERRY_LEAVES,SHROOMLIGHT,
                ORANGE_TULIP,SMOOTH_SANDSTONE,CUT_RED_SANDSTONE,COPPER,HONEY,
                WOOL.orange(),RED_SANDSTONE_STAIRS,ACACIA_PLANKS);
            case CINDER->new Dye(DARK_OAK_LOG,CHERRY_LEAVES,DARK_OAK_LEAVES,SHROOMLIGHT,
                RED_TULIP,TUFF_BRICKS,POLISHED_BLACKSTONE,RED_NETHER_BRICKS,FIREGLASS,
                WOOL.red(),BLACKSTONE_STAIRS,DARK_OAK_PLANKS);
            case STONE->new Dye(STRIPPED_DARK_OAK_LOG,SPRUCE_LEAVES,AZALEA_LEAVES,
                VERDANT_FROGLIGHT,WHITE_TULIP,PALE,LOW,PRISMARINE_BRICKS,STAINED_GLASS.cyan(),
                WOOL.cyan(),DARK_PRISMARINE_STAIRS,SPRUCE_PLANKS);
            case ASTER->new Dye(STRIPPED_BIRCH_LOG,FLOWERING_AZALEA_LEAVES,PALE_OAK_LEAVES,
                PEARLESCENT_FROGLIGHT,CORNFLOWER,BOND,INDIGO,BLUE,STAINED_GLASS.purple(),
                WOOL.lightBlue(),QUARTZ_STAIRS,BIRCH_PLANKS);
            case KESTREL->new Dye(SPRUCE_LOG,CHERRY_LEAVES,SPRUCE_LEAVES,
                SHROOMLIGHT,POPPY,CALCITE,DYED_TERRACOTTA.red(),DARK,STAINED_GLASS.lightBlue(),
                WOOL.red(),DEEPSLATE_TILE_STAIRS,SPRUCE_PLANKS);
            case POOL->new Dye(STRIPPED_MANGROVE_LOG,OAK_LEAVES,CHERRY_LEAVES,
                SEA_LANTERN,BLUE_ORCHID,SMOOTH_QUARTZ,DARK_PRISMARINE,PRISMARINE,WATERGLASS,
                WOOL.cyan(),PRISMARINE_BRICK_STAIRS,MANGROVE_PLANKS);
            case MINT->new Dye(JUNGLE_LOG,JUNGLE_LEAVES,FLOWERING_AZALEA_LEAVES,
                VERDANT_FROGLIGHT,LILY_OF_THE_VALLEY,MUD_BRICKS,TEAL,RoyalMasonry.MINT,STAINED_GLASS.lime(),
                WOOL.lime(),MUD_BRICK_STAIRS,BAMBOO_PLANKS);
        };
    }
    private static class Plans {
        static final java.util.List<CivicPlan> ALL=SeedBed.ALL.stream().map(
            f->new CivicPlan(w->make(w.facade(0,0,0,f.outward()),f),true)).toList();
    }
    static CivicPlan plan(SeedBed f){return Plans.ALL.get(f.id());}
    static void place(OathholdCanvas c){
        if(!c.intersects(-593,-593,593,593) || c.clipMinLx()>-575 && c.clipMaxLx()<575
            && c.clipMinLz()>-575 && c.clipMaxLz()<575)return;
        for(var f:SeedBed.ALL){
            if(c.intersects(f.cx()-24,f.cz()-24,f.cx()+24,f.cz()+24))plan(f).place(c,f.cx(),0,f.cz());
        }
    }
    private static void make(Stonework p,SeedBed f){
        Dye q=dye(f.street());
        int type=f.cut();
        int relay=f.id()*43;
        for(int u=f.start();u<=f.end();u++)for(int v=-9;v<=9;v++){
            int x=abs(u),z=abs(v);
            int j=floorMod(OathholdOrigin.hash(u,relay,v),34);
            int edge=min(x,24-x);
            Block b=j==0?TUFF:j<4?ANDESITE:j<16?STONE_BRICKS:POLISHED_ANDESITE;
            if(z<=3){
                b=j<3?PALE:j<5?STONE_BRICKS:q.wall;
                if(z==3)b=x%6==0?BRASS:q.trim;
                if(z==2 && x%12==0)b=BRASS;
                if(z==1 && x%12==1)b=q.plank;
            }
            if(edge<=2){
                b=z>3?j<5?ASHLAR:PALE:BOND;
                if(edge==0 && z%3==0)b=BRASS;
                if(edge==2)b=q.trim;
                if(z<=2 && edge+z==2)b=q.tile;
                if(edge==0 && z==0)b=LIT;
            }
            p.put(u,0,v,b);
        }
        forecourt(p,q,f);
        for(int s:SIDES){
            var k=p.facade(0,0,0,s<0?NORTH:SOUTH);
            // One side faces the canal, one the city. A small growing
            // room opposite a walk-in garden in each half of the block.
            int left=s<0?(type+4)%7:type;
            var garden=k.facade(-12,0,6,SOUTH);
            switch(left){
                case 0,4->PottingShed.trellis(garden,q,relay+s);
                case 1,6->PottingShed.arbour(garden,q,relay+s,left==1);
                case 2->PottingShed.glassHouse(garden,q,relay+s);
                case 3->PottingShed.grotto(garden,q,relay+s);
                default->PottingShed.dryingRack(garden,q,relay+s);
            }
            // Access to both lamps and merchant paths beside the lot.
            var well=k.facade(12,0,6,SOUTH);
            PottingShed.work(well,q,relay+s,s>0);
        }
    }

    private static void forecourt(Stonework p,Dye q,SeedBed f){
        boolean large=f.row()==0 || f.row()==f.street().length()-1;
        boolean arch=large || (f.row()%3)==1;
        int h=large?11:arch?8:5;
        for(int s:SIDES)for(int t:SIDES){
            int x=s*3,z=t*5;
            p.post(x,1,z,h,q.wood);
            p.put(x,1,z,q.trim);
            p.put(x,2,z,q.wall);
            p.put(x,h-2,z,BRASS);
            p.put(x,h-1,z,LIT);
            p.put(x,h,z,q.tile);
            if(!arch){
                p.post(x,1,t*6,1,MOSS_BLOCK);
                p.put(x,2,t*6,q.flower);
                p.put(x,h+1,z,q.silk);
                p.leaf(x+s,h,z,q.leaf);
                continue;
            }
            p.corbel(x,h-3,t*4,q.stair,t>0?SOUTH:NORTH);
            p.corbel(x,h-2,t*3,q.stair,t>0?SOUTH:NORTH);
            p.corbel(s*2,h-1,z,q.stair,s>0?EAST:WEST);
            p.lamp(x,h-1,t*6,3,false);
        }
        if(!arch)return;
        for(int s:SIDES){
            int x=3*s;
            p.along(x,h,-7,7,q.tile);
            p.across(-4,h,5*s,4,q.tile);
            p.along(x,h-1,-4,4,q.wood);
            for(int i=-4;i<=4;i++){
                int z=abs(i),y=h+1+(4-z)/2;
                if(large){
                    p.put(x,y-1,i,q.wood);
                    p.put(x,y,i,q.plank);
                    p.put(x+s,y,i,q.tile);
                    if(i==0)p.put(x+s,y+1,i,BRASS);
                }else{
                    if(z%2==0)p.leaf(x,h,i,q.leaf);
                    else p.put(x,h,i,q.wood);
                    p.leaf(x,h+1,i,z%2==0?q.shade:q.leaf);
                    if(z%2==1)p.leaf(x+s,h,i,q.shade);
                }
                if(z==0 || z==3)p.lamp(x,h-2,i,z==0?1:2,false);
            }
        }
        if(large){
            for(int u=-2;u<=2;u++)for(int v=-4;v<=4;v++){
                int y=h+1+(4-abs(v))/2;
                p.put(u,y,v,v==0?q.trim:abs(u)==2?q.plank:q.glass);
            }
            p.across(-4,h+4,0,4,q.trim);
            for(int s:SIDES){
                p.put(4*s,h+4,0,GOLD);
                p.put(4*s,h+5,0,END_ROD);
                for(int t:SIDES){
                    p.put(4*s,h+1,5*t,BRASS);
                    p.put(4*s,h+1,6*t,q.tile);
                    p.put(4*s,h+2,6*t,q.fruit);
                }
            }
            if(f.street().side%2==0)ring(p.facade(4,0,0,EAST),0,h+1,1,2,BRASS);
            else mast(p,0,h+4,0,5,true);
        }
    }
}
