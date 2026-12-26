package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

/** Two long houses in the thin streets between the fishing quarter
 * and the sea wall. The frontages face west. Both straddle a short cut
 * into the patrol lane. All ground floors are at street level. */
public final class WindStreet {
    public static final int X=935,N=-257,S=257;
    static final Block POST=STRIPPED_DARK_OAK_WOOD,PINE=STRIPPED_SPRUCE_WOOD,INK=DARK_OAK_WOOD;
    static final int[] COTS={8,11,14,17,20,23};

    private WindStreet(){}
    static final CivicPlan LAUNCH=new CivicPlan(p->RescueStation.build(p.facade(X,0,N,WEST)),true);
    static final CivicPlan FLY=new CivicPlan(p->KiteLoft.build(p.facade(X,0,S,WEST)),true);

    static void place(OathholdCanvas c){
        if(!c.intersects(923,-286,946,286))return;
        if(c.intersects(923,N-29,946,N+29)){
            LAUNCH.place(c);
            for(int i:COTS)c.bed(X-3,9,N+i,DyeColor.RED,WEST);
            c.lecternBook(X-5,1,N-8,WEST,"The Spare Key","Tob of Fire Salt",List.of(
                "When we hauled the boy in, he was still biting the key. He'd swum the last stretch to catch us because the big doors here were locked.",
                "It turned out the key was for his sister's room. He wanted us to let her know he'd be late. She's been putting a folded towel on the step at home ever since."));
            c.lecternBook(X-5,1,N+7,WEST,"Under the Thwart","Ren, station hand",List.of(
                "Cut the straps if you must. Keep the seat. The first time we lifted the boat our girl was tucked up asleep underneath it.",
                "She counted every face when she woke. Then she got a bit of chalk and drew them all on the inside. It's been varnished over six times."));
            c.lecternBook(X+3,9,N+7,SOUTH,"Rooms for the Wet","Aunt Bess",List.of(
                "If there are too many of you we'll put the mattresses down in the big room. If you come alone, one of us will stay."));
        }
        if(c.intersects(923,S-29,946,S+29)){
            FLY.place(c);
            for(int i:COTS)c.bed(X-3,9,S+i,DyeColor.CYAN,WEST);
            c.lecternBook(X-5,1,S-8,WEST,"A Wish with Teeth","Yun of the loft",List.of(
                "The first one looked like a piece of laundry on a string. Father said it was fine and then when I turned my back he painted an enormous eye on it.",
                "A girl from the station north of here gave me the colours. If you gave her a bit of chalk she'd remember anybody. I forget a face almost as soon as I've seen it."));
            c.lecternBook(X-5,1,S+7,WEST,"The Blue Spool","Nim",List.of(
                "My brother had an awful night on the water. People said we should give up fishing. So I made him the first boat you could sail from the roof.",
                "The clever part is the mouth. Hold a bright open ring up to the wind and straight away you can see which way to let the line out."));
            c.lecternBook(X-3,17,S-10,SOUTH,"Both Hands","Yun",List.of(
                "Let go with one hand and feel the other one rise into the air. It works best on a day when you've been carrying something heavy."));
        }
    }

    static void foot(Stonework p,boolean house){
        for(int x=-26;x<=26;x++)for(int z=-8;z<=9;z++){
            boolean lane=abs(x)<=3 || z>=7 || z==-8;
            Block tile=lane?((x+z)%4==0?PALE:MID):((x+z)%7==0?OAK_PLANKS:SPRUCE_PLANKS);
            if(abs(x)==3)tile=z%4==0?LIT:house?BRICKS:TEAL;
            p.put(x,0,z,tile);
        }
        for(int s:SIDES){
            for(int z:new int[]{-6,5}){
                p.box(min(s*4,s*5),1,z-1,max(s*4,s*5),1,z+1,LOW);
                p.post(s*4,2,z,8,house?QUARTZ_PILLAR:POST);
                p.put(s*4,2,z,BRASS);
                p.put(s*4,6,z,house?BRICKS:TEAL);
                p.rib(s*4,6,z,2*s,8,z,house?BOND:PINE);
            }
            p.along(s*4,7,-6,5,house?WHITE:INK);
            p.post(s*4,1,6,7,house?BOND:POST);
            p.put(s*4,5,6,LIT);
            p.across(-4,7,5,4,house?BRICKS:INK);
            p.across(-4,7,-6,4,house?BRICKS:INK);
        }
        p.box(-5,8,-7,5,8,6,POST);
        p.along(0,8,-6,5,BIRCH_PLANKS);
        for(int z:new int[]{-4,2})p.lamp(0,7,z,2,false);
        p.put(0,7,5,SEA_LANTERN);
    }

    static void inside(Stonework p,boolean house){
        // Beds at the windows, a washstand at the end and an open
        // stair at the back of the hall. The middle row leads outside.
        p.box(5,8,-7,25,8,6,SPRUCE_PLANKS);
        for(int i=0;i<8;i++)for(int z=-5;z<=-4;z++){
            int x=12+i;
            p.box(x,i+1,z,x,13,z,AIR);
            p.post(x,1,z,i,POST);
            p.stair(x,i+1,z,DARK_OAK_STAIRS,EAST);
        }
        for(int i=0;i<7;i++){
            p.post(12+i,1,-3,i+1,POST);
            p.put(12+i,i+2,-3,DARK_OAK_FENCE);
        }
        p.across(15,9,-3,18,DARK_OAK_FENCE);
        p.across(15,9,-6,18,DARK_OAK_FENCE);
        for(int x:COTS){
            p.put(x,8,1,house?WOOL.red():WOOL.blue());
            p.put(x-1,9,4,SPRUCE_PLANKS);
            p.put(x-1,10,4,x%2==0?LANTERN:POTTED_CORNFLOWER);
            p.put(x,9,5,STRIPPED_OAK_WOOD);
            p.put(x,10,5,house?BIRCH_SLAB:SPRUCE_SLAB);
        }
        p.put(23,9,-3,CAULDRON);
        p.put(23,9,-2,BARREL);
        p.put(23,10,-2,LANTERN);
        p.box(7,9,-6,10,12,-6,BOOKSHELF);
        p.box(22,1,-6,24,1,-1,BARREL);
        p.put(23,2,-3,LANTERN);
        p.put(24,2,-5,house?HAY_BLOCK:WOOL.red());
        for(int x:new int[]{8,13,18,23})p.put(x,0,0,house?BRICKS:TEAL);
        for(int x:new int[]{9,17,22}){
            p.put(x,8,0,LIT);
            p.put(x,15,0,LIT);
        }
        for(int x:new int[]{9,19}){
            p.box(x-1,1,2,x+1,1,3,house?STRIPPED_OAK_WOOD:LOOM);
            p.put(x+1,2,3,LANTERN);
            p.put(x-1,2,3,house?POTTED_FERN:WOOL.orange());
        }
        p.put(12,1,-1,CRAFTING_TABLE);
        p.put(8,1,-4,BARREL);
        p.put(8,2,-4,LANTERN);
        p.put(7,1,-4,SMOKER);
    }

    static void curb(Stonework p,int u,Block color){
        for(int i=-3;i<=3;i++){
            if(abs(i)==3){
                p.put(u+i,1,9,color);
                p.leaf(u+i,2,9,AZALEA_LEAVES);
                p.leaf(u+i,3,9,FLOWERING_AZALEA_LEAVES);
            }else if(abs(i)==2){
                p.put(u+i,1,9,STRIPPED_OAK_LOG);
                p.put(u+i,2,9,i>0?LANTERN:POTTED_POPPY);
            }else p.stair(u+i,1,9,DARK_OAK_STAIRS,NORTH);
        }
    }
}
