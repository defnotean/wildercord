package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;
import net.minecraft.world.item.DyeColor;

/** Two streets on piles inside the sea gates. The western edge is open
 * to swimmers, with haul-out steps at both ends of each dive. Everything
 * from the mole to the station is walkable without a jump. */
final class TideLanding {
    private TideLanding(){}
    static final int X=938,MID=60,END=24,KEY=16;
    static final Block WOOD=STRIPPED_DARK_OAK_WOOD,DECK=SPRUCE_PLANKS,
        STRUT=STRIPPED_SPRUCE_WOOD,BALUSTER=DARK_OAK_FENCE,BEAM=DARK_OAK_PLANKS;
    static final CivicPlan PLAN=new CivicPlan(TideLanding::build,true);

    static void place(OathholdCanvas c){
        if(!c.intersects(865,-106,950,106))return;
        PLAN.place(c);
        for(int s:SIDES){
            int z=s*MID;
            if(!c.intersects(920,z-40,949,z+40))continue;
            for(int u:new int[]{-5,-2,1,4})
                c.bed(X-1,9,z+u,s<0?DyeColor.CYAN:DyeColor.RED,WEST);
            c.lecternBook(X-4,2,z-5,WEST,s<0?"The Back of the Page":"Boots on the Ceiling",
                s<0?"Linn, lens shop":"Sella, chain house",List.of(s<0?
                "Aunt Nell showed me the blank page on her desk. She'd written down the colour of every light in the gate, and now all the ink had gone.":
                "They put a mirror under the water so we could watch the divers at work. Upside down everybody looks very stately.",
                s<0?"We tried the bottom half in a basin. Up came the names of a hundred people. Then my own name, in my mother's hand.":
                "Yesterday there was a man in the mirror with my husband's boots on. He's meant to have been at home looking after the baby."));
            c.lecternBook(X+3,9,z+6,NORTH,s<0?"The Dark Room":"Raising the Bell",
                s<0?"Eda":"Colm",List.of(s<0?
                "Every child in this street knows how to write with lemon. You can drop a scrap into the fire to be rid of it. Hold it just above the flame and someone will want to keep it.":
                "Mine was the first voice he heard on the surface. The last before he went under was his own, nearly a minute before. I made him sing all the way down the next time."));
            c.lecternBook(X-13,2,s*87,WEST,s<0?"Let Her See You":"Three Links",s<0?"Warden of the light":"Cail",List.of(
                s<0?"I put a little lamp down every time we found another piece of that page. Then the ray started bringing me things. Soon enough I had to go down after her.":
                "None of those three links broke. I still have the wire we used to cut the chain. Someone is going to have to ask me why.",
                "Empty your hand. Take a breath at the bell on the gold block. Follow the lights below the water and touch the three pearls. Bring what you find back to either bell on this shore."));
        }
    }

    private static void build(Stonework p){
        for(int s:SIDES){
            approach(p,s);
            var q=p.facade(X,0,MID*s,WEST);
            platform(q,s);
            Bunkhouse.inside(q,s);
            var shop=q.facade(-23*s,0,0,SOUTH);
            var head=q.facade(24*s,0,0,SOUTH);
            if(s<0){
                LensHouse.shop(shop);
                LensHouse.turntable(head);
            }else{
                ChainHouse.forge(shop);
                ChainHouse.derrick(head);
            }
            // Separate departures on the same shore let a swimmer
            // bring the last find straight up to the nearest family.
            for(int b:SIDES)steps(q.facade(24*b,0,0,SOUTH),s,b);
            LostSoundings.floor(p,s);
        }
    }

    private static void approach(Stonework p,int s){
        p.across(938,2,6*s,941,AIR);
        for(int i=7;i<20;i++){
            int z=i*s;
            p.across(936,0,z,943,WOOD);
            p.across(936,1,z,943,i%5==0?STRIPPED_OAK_WOOD:DECK);
            for(int x:new int[]{936,943}){
                p.put(x,1,z,BRASS);
                if(i%5!=4){p.put(x,2,z,BALUSTER);continue;}
                p.post(x,-7,z,2,WOOD);
                p.put(x,3,z,i==14?LIT:LANTERN);
            }
        }
        for(int x:new int[]{936,943}){
            p.post(x,2,s*14,7,WOOD);
            p.put(x,6,s*14,GOLD);
            p.rib(x,5,s*14,x+(x==936?2:-2),7,s*14,STRUT);
            p.put(x,8,s*14,s<0?TEAL:BRICKS);
        }
        for(int k=-1;k<=1;k++){
            int z=s*(14+k);
            p.across(935,8,z,944,k==0?GOLD:s<0?MINT:COPPER);
            for(int x:new int[]{935,944})p.put(x,9,z,BRASS);
        }
        p.lamp(939,7,s*14,2,false);
    }

    private static void platform(Stonework p,int s){
        Block color=s<0?TEAL:BRICKS;
        for(int u=-40;u<=40;u++){
            for(int v=-10;v<=10;v++){
                boolean rib=u%8==0 || v%5==0;
                if(rib)p.put(u,0,v,WOOD);
                Block b=rib?STRUT:abs(v)==6?BIRCH_PLANKS:DECK;
                if(v==7 || v==-9)b=u%8==0?LIT:OAK_PLANKS;
                if(v==9 || abs(u)==39)b=u%5==0?GOLD:color;
                p.put(u,1,v,b);
            }
            if(u%8==0){
                for(int v=-10;v<=10;v+=5){
                    p.post(u,-7,v,0,WOOD);
                    p.rib(u,-3,v,u-2,0,v,STRUT);
                    p.rib(u,-3,v,u+2,0,v,STRUT);
                    if(v==10){
                        p.put(u,-1,v,LOW);
                        p.put(u,0,v,BRASS);
                    }
                }
            }
            if(abs(abs(u)-24)>9){
                p.put(u,2,10,BALUSTER);
                if(u%8==0){
                    p.put(u,2,10,WOOD);
                    p.put(u,3,10,LANTERN);
                }
            }
        }
        for(int u:SIDES){
            p.along(u*40,2,1,10,BALUSTER);
            p.along(u*40,2,-10,-4,BALUSTER);
            if(u==s)p.along(u*40,2,-3,0,BALUSTER);
            for(int v:new int[]{-10,1,10}){
                p.put(u*40,2,v,WOOD);
                p.put(u*40,3,v,LANTERN);
            }
        }
        // Three ramps lead up from the foot of the wall.
        for(int i:new int[]{-34,0,34}){
            for(int u=-2;u<=2;u++)p.stair(i+u,1,-11,STONE_BRICK_STAIRS,SOUTH);
        }
    }

    /** One opening to the water on each side of the lower landing.
     * Keep three dry planks between the keeper and the golden plinth. */
    private static void steps(Stonework p,int s,int b){
        boolean start=s==b;
        for(int u=-9;u<=9;u++)for(int v=10;v<=18;v++){
            int edge=abs(u);
            if(edge+v>24)continue;
            p.put(u,0,v,WOOD);
            p.put(u,1,v,v==18?BRASS:u==0?OAK_PLANKS:edge==9?STRUT:DECK);
            if(edge==9){
                p.put(u,2,v,BALUSTER);
                if(v==15){
                    p.post(u,-7,v,3,WOOD);
                    p.put(u,4,v,LANTERN);
                }
            }
        }
        for(int i:SIDES){
            for(int u:new int[]{6,8}){
                int v=u==8?13:17;
                p.post(i*u,-7,v,2,WOOD);
                p.put(i*u,3,v,GOLD);
                p.put(i*u,4,v,LANTERN);
                p.rib(i*u,-3,v,i*(u-2),0,v,STRUT);
            }
            for(int k=2;k<=5;k++){
                int u=k*i;
                p.stair(u,1,18,SPRUCE_STAIRS,NORTH);
                p.stair(u,0,19,SPRUCE_STAIRS,NORTH);
                p.put(u,-1,19,WOOD);
                p.post(u,-6,19,-2,k==3?WOOD:WATER);
            }
            p.post(i,-7,17,1,WOOD);
            p.put(i,1,17,GOLD);
            if(i!=s || !start){
                p.put(i*4,2,11,BARREL);
                p.put(i*5,2,11,BARREL);
                p.put(i*4,3,11,i==s?LANTERN:s<0?WATERGLASS:GRINDSTONE);
            }
        }
        p.put(0,1,KEY,GOLD);
        p.put(0,2,KEY,LostSoundings.control(s));
        p.put(0,1,KEY+1,LIT);
        p.put(0,1,KEY-1,s<0?TEAL:COPPER);
        p.put(0,0,18,SEA_LANTERN);
    }
}
