package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LayeredCauldronBlock;

import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** Two unbroken paths through each new yard. Leave the main road,
 * choir, existing paving, and all access to the watch rooms in place. */
final class GateStreet {
    private GateStreet(){}
    private static final List<CivicPlan> PLANS=PostHouse.ALL.stream()
        .map(a->new CivicPlan(w->draw(w.facade(0,0,0,a.road.face),a),true)).toList();
    static CivicPlan plan(PostHouse a){return PLANS.get(a.ordinal());}
    static void place(OathholdCanvas c){
        for(var a:PostHouse.ALL){
            int x=a.x(0,0),z=a.z(0,0);
            if(!c.intersects(x-24,z-24,x+24,z+24))continue;
            plan(a).place(c,x,a.deck(),z);
            var animal=c.spawnMob(a.x(-18,0),a.deck()+1,a.z(-18,0),EntityTypes.HORSE,a.road.yaw()-120,true);
            if(animal!=null){
                animal.setCustomName(Component.literal(a.horse));
                animal.addTag(StableDrink.mark(a));
            }
        }
    }

    private static void draw(Stonework p,PostHouse a){
        var trim=GateFloor.colour(a.road);
        tent(p,14,3,trim,true);
        tent(p,-12,2,a==PostHouse.SUN?BLUE:a==PostHouse.BELL?TEAL:INDIGO,false);
        letters(p);
        stable(p);
        if(a==PostHouse.SUN){
            // A line of red tesserae runs through the otherwise grey
            // approach. Stop one block back from each raised threshold.
            for(int v=-9;v<=8;v++){
                for(int s:SIDES){
                    p.put(6*s,0,v,v%4==0?GOLD:trim);
                    p.put(7*s,0,v,v%4==0?trim:BOND);
                    if(v%4==0)p.put(5*s,0,v,LIT);
                }
                if(abs(v)>4)p.put(0,0,v,v%4==0?GOLD:trim);
            }
            for(int x=-4;x<=4;x++)for(int v=-4;v<=4;v++){
                int q=x*x+v*v;
                if(q<=18)p.put(x,0,v,q==0?LIT:x==0 || v==0?GOLD:q>=13?BRASS:abs(x)==abs(v)?BLUE:SKY);
            }
        }
    }

    private static void tent(Stonework p,int x,int span,Block dye,boolean ink){
        for(int s:SIDES){
            for(int v:new int[]{-2,2}){
                int u=x+s*span;
                p.post(u,1,v,5,STRIPPED_SPRUCE_LOG);
                p.put(u,1,v,POLISHED_BLACKSTONE_BRICKS);
                p.put(u,4,v,BRASS);
                p.put(u,5,v,DARK_OAK_WOOD);
            }
            p.along(x+s*span,5,-2,2,DARK_OAK_WOOD);
            p.across(x-span,5,2*s,x+span,DARK_OAK_WOOD);
            p.lamp(x+s*(span-1),4,-2,0,false);
            for(int i=-span;i<=span;i++){
                p.put(x+i,6,s,(abs(i)%2==0)==ink?dye:WHITE);
            }
        }
        p.across(x-span,6,0,x+span,STRIPPED_DARK_OAK_WOOD);
        p.put(x,6,0,LIT);
        p.lamp(x,5,0,0,false);
    }

    private static void letters(Stonework p){
        for(int i=12;i<=16;i++){
            p.put(i,1,-2,i==14?CARTOGRAPHY_TABLE:STRIPPED_DARK_OAK_WOOD);
            p.put(i,1,2,SPRUCE_PLANKS);
            p.put(i,2,2,i==14?BEEHIVE:BOOKSHELF);
            p.put(i,3,2,STRIPPED_SPRUCE_WOOD);
        }
        p.put(16,1,1,BARREL);
        p.put(16,2,1,POTTED_FERN);
        p.put(12,1,1,CRAFTING_TABLE);
        p.put(11,1,-1,BARREL);
        p.put(11,1,0,STRIPPED_SPRUCE_LOG);
        p.put(11,1,1,SPRUCE_PLANKS);
        p.post(19,1,1,2,BARREL);
        p.put(20,1,1,COMPOSTER);
        p.leaf(20,2,1,FLOWERING_AZALEA_LEAVES);
        p.put(20,3,1,LANTERN);
        p.put(19,1,0,STRIPPED_DARK_OAK_WOOD);
        p.put(20,1,-1,STRIPPED_SPRUCE_LOG);
        p.put(19,1,-1,STRIPPED_SPRUCE_LOG);
        p.put(19,1,-2,SPRUCE_SLAB);
        p.put(18,1,-1,SPRUCE_SLAB);
        p.put(9,1,1,CHISELED_QUARTZ_BLOCK);
        p.put(9,2,1,COMPOSTER);
        p.leaf(9,3,1,AZALEA_LEAVES);
        p.leaf(9,4,1,FLOWERING_AZALEA_LEAVES);
        p.put(9,5,1,LANTERN);
    }

    private static void stable(Stonework p){
        for(int s:SIDES){
            p.across(-20,1,s*2,-15,OAK_FENCE);
            p.along(s<0?-20:-15,1,-2,2,OAK_FENCE);
            for(int u:new int[]{-15,-20}){
                p.post(u,1,s*2,2,STRIPPED_OAK_LOG);
                p.put(u,3,s*2,LANTERN);
            }
        }
        p.put(-15,1,0,WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL,3));
        // A single open drinking notch is narrower than a horse.
        // The solid cheeks either side prevent it stepping over.
        for(int s:SIDES){
            p.put(-15,1,s,STRIPPED_SPRUCE_WOOD);
            p.put(-15,2,s,SPRUCE_SLAB);
        }
        p.put(-9,1,1,BARREL);
        p.put(-9,1,0,COMPOSTER);
        p.put(-11,1,-2,STRIPPED_SPRUCE_LOG);
        p.put(-12,1,-2,WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL,3));
        p.put(-13,1,-2,STRIPPED_SPRUCE_LOG);
        p.put(-11,1,2,BARREL);
        p.put(-12,1,2,CRAFTING_TABLE);
        p.put(-13,1,2,HAY_BLOCK);
        p.put(-13,2,2,HAY_BLOCK);
        p.put(-12,2,2,FLOWER_POT);
        p.put(-21,1,1,HAY_BLOCK);
        p.put(-21,2,1,HAY_BLOCK);
        p.put(-21,1,0,HAY_BLOCK);
    }
}
