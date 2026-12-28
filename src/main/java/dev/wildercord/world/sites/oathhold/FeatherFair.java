package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The open book market outside the east arcade. Seven paving stones
 * stay clear along the blue road. The west curb and the arcade doors
 * have their own paths behind the stands. */
public final class FeatherFair {
    private FeatherFair(){}
    public static final int ROAD=487, AXLE=481, CART=-256, FIRST=-283, LAST=-242;
    static final Block INK=DYED_TERRACOTTA.blue(), WASH=POLISHED_DIORITE, SAFFRON=WOOL.yellow(),
        IRIS=WOOL.purple(), AUBERGINE=WOOL.magenta(), OAK=STRIPPED_DARK_OAK_LOG,
        GREEN=CHISELED_COPPER.waxed().oxidized(), HINGE=CHISELED_COPPER.waxed().exposed();
    static final CivicPlan ROW=new CivicPlan(FeatherFair::fair,true);

    public static int stall(int i){return i==0?-276:i==1?-265:-246;}
    public static int chain(int i){return i==0?-281:i==1?-270:i==2?-250:-242;}
    static void place(OathholdCanvas c){
        if(!c.intersects(480,FIRST,494,LAST))return;
        ROW.place(c);
        c.lecternBook(481,1,-251,SOUTH,"The Book with No Cover","Ives Page",List.of(
            "My mother was the sort of woman who read the same page of a book for twenty years. I used to laugh at her.",
            "When she lost her sight I went to read it to her. It was a list of names, most of them crossed out.",
            "Every time the fair came round she found the right book for one of them. The only name left was mine.",
            "Now I bring her the fair. I've given it wheels and a little blue head. She likes to sit and listen until the tail opens."));
        c.lecternBook(493,1,-257,WEST,"Rules of the Reading Room","Pip Indigo",List.of(
            "You are allowed to laugh. If you do, please read the funny bit to the person next to you.",
            "Do not feed the peacock. He has already eaten two romance novels and a very good map.",
            "If you need to save your place, ask for a ribbon. Ears are for listening. Pages do not need them."));
    }
    private static void fair(Stonework p){
        for(int z=FIRST;z<=LAST;z++){
            for(int x=480;x<=494;x++){
                int width=Math.abs(x-ROAD);
                p.put(x,0,z,width<4?INK:width==4?((z+1)%5==0?HINGE:BRASS):
                    width==5?SMOOTH_QUARTZ:WASH);
            }
            if((z+1)%5==0)p.put(ROAD,0,z,LIT);
        }
        // Structural body of the travelling bookshop. Each hinged
        // leaf and axle has a block behind it, even from the rear.
        for(int z=CART-4;z<=CART+4;z++){
            int l=Math.abs(z-CART);
            p.across(480,1,z,482,l==2?OAK:SPRUCE_PLANKS);
            p.across(480,4,z,482,l==4?GREEN:l==2?LIT:WARPED_PLANKS);
            for(int x=480;x<=482;x++)for(int y=2;y<=3;y++)
                p.put(x,y,z,x==481?(l==4?BOOKSHELF:LIT):l==4 || l==0?WARPED_PLANKS:BOOKSHELF);
            if(l==0){
                p.put(482,2,z,GREEN);
                p.put(481,4,z,HINGE);
            }
        }
        for(int i=0;i<3;i++){
            int z=stall(i);
            Block cloth=i==0?AUBERGINE:i==1?SAFFRON:IRIS;
            for(int s=-2;s<=2;s++){
                int a=Math.abs(s);
                p.put(494,1,z+s,OAK);
                p.post(494,2,z+s,3,a==2?OAK:BOOKSHELF);
                p.put(494,4,z+s,cloth);
                p.put(493,4,z+s,a==0?LIT:a==1?WOOL.white():cloth);
                p.put(492,1,z+s,a==0?HINGE:SPRUCE_PLANKS);
                if(a==2)p.post(492,2,z+s,3,DARK_OAK_FENCE);
            }
            for(int s:new int[]{-3,3}){
                // Keep both ends of the aisle open behind the seller.
                p.put(494,1,z+s,SMOOTH_QUARTZ);
                p.leaf(494,2,z+s,FLOWERING_AZALEA_LEAVES);
            }
        }
        // Reading benches under the chains. Walk around either end.
        for(int z:new int[]{-276,-265,-246}){
            for(int j=-1;j<=1;j++){
                p.put(480,1,z+j,OAK);
                p.put(481,1,z+j,SPRUCE_SLAB);
                p.put(480,2,z+j,j==0?GREEN:BOOKSHELF);
            }
            for(int j:new int[]{-2,2}){
                p.put(480,1,z+j,CHISELED_QUARTZ_BLOCK);
                p.leaf(480,2,z+j,FLOWERING_AZALEA_LEAVES);
            }
        }
        for(int i=0;i<4;i++){
            int z=chain(i);
            for(int s:new int[]{-1,1}){
                int x=ROAD+7*s;
                p.post(x,1,z,10,OAK);
                p.put(x,1,z,STONE_BRICKS);
                p.put(x,2,z,HINGE);
                p.put(x,6,z,BRASS);
                p.put(x,9,z,GREEN);
                p.put(x,10,z,BRASS);
                p.put(x,11,z,LANTERN);
                p.put(x-s,6,z,OAK);
                p.put(x-2*s,6,z,BRASS);
                p.lamp(x-2*s,5,z,1,false);
            }
        }
        // The walk into the white hall stays open across the middle.
        for(int z:new int[]{-260,-252}){
            for(int x=493;x<=494;x++){
                p.put(x,1,z,SMOOTH_QUARTZ);
                p.leaf(x,2,z,FLOWERING_AZALEA_LEAVES);
            }
        }
    }
}
