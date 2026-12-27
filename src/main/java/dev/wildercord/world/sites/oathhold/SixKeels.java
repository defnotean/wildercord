package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.CrewSeat.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static java.lang.Math.abs;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The two old ship ramps. At the inn the meal is prepared under an
 * orchard of copper pots. At the barracks the boats have been turned
 * over, with dining benches running down the keels. */
final class SixKeels {
    private SixKeels(){}
    static final Block MAROON=DYED_TERRACOTTA.red(), TURMERIC=DYED_TERRACOTTA.orange();
    static final Block[] PANS={CONCRETE.orange(),CONCRETE.red(),CONCRETE.lime()};
    static final CivicPlan KITCHEN=new CivicPlan(p->yard(p,false),true);
    static final CivicPlan TABLES=new CivicPlan(p->yard(p,true),true);
    static final CivicPlan BREAD=new CivicPlan(SixKeels::bread,true);

    static void low(OathholdCanvas c){
        LanternStages.place(c,false);
        if(c.intersects(77,96,95,126)){
            KITCHEN.place(c,KITCHEN_X,0,KITCHEN_Z);
            c.lecternBook(80,1,122,SOUTH,"Supper for Six","Ansa Apron",List.of(
                "Once the boats were in the inn we couldn't get the kitchen door open. So we brought the kitchen out here.",
                "Every ship gets a cook. Ask one who they're cooking for. Touch the three coloured pans in the order they tell you, then the gold under either kettle.",
                "The basket can take all six. Ask Timber for a loaf west of the canal, just south of the parade.",
                "Take the western stairs up to the Hall of the Oathbound. The crews eat in the rose garden to the left of the hall. /adventurer supper boats"));
        }
        if(c.intersects(-33,15,-27,27)){
            BREAD.place(c,OVEN_X,0,OVEN_Z);
            c.lecternBook(-32,1,25,EAST,"The flour sack","Timber Linn",List.of(
                "The cook was going to empty out the last sack of flour when somebody heard it snore.",
                "We still give a loaf to everyone who carries a meal up to the boats. Ask me when you have something in your basket."));
        }
    }

    static void high(OathholdCanvas c){
        LanternStages.place(c,true);
        if(!c.intersects(-174,-89,-156,-59))return;
        TABLES.place(c,HALL_X,16,HALL_Z);
        c.lecternBook(-159,17,-63,SOUTH,"The other end of the oar","Old Mallow",List.of(
            "We brought the boats up here when the flood went down. The last stretch is stairs. I've never been so glad to see a knight.",
            "If you sit with us, leave room on the other side of the table. Someone held the other end of your oar.",
            "The cooks are outside the Gilded Lantern, by the canal in the lower town. /adventurer supper boats"));
    }

    private static void yard(Stonework p,boolean hall){
        Block cloth=hall?MAROON:TEAL, border=hall?INDIGO:TURMERIC;
        // Leave the centre, both ends and the entire cross street open.
        for(int x=-9;x<=9;x++)for(int z=-15;z<=15;z++){
            int u=abs(x),v=abs(z),edge=Math.min(9-u,15-v);
            if(u+v>21)continue;
            Block b=edge<=0?MID:edge==1?PALE:ASHLAR;
            if(u<=3 || v<=2){
                b=PALE;
                int wave=abs(Math.floorMod(z+4,8)-4);
                if(u<=2)b=cloth;
                if(u==2 || wave+u==2)b=BRASS;
                if(u==1 && wave==1)b=WHITE;
                if(u==0 && wave==0)b=LIT;
                if(v==1 && u>=4)b=border;
            }else if(u<8 && v<=12){
                b=((u+v)&1)==0?BOND:SMOOTH_SANDSTONE;
                if(u==6)b=border;
            }
            p.put(x,0,z,b);
        }
        for(int end:SIDES){
            int z=13*end;
            for(int s:SIDES){
                int x=s*7;
                p.box(x-1,1,z-1,x+1,1,z+1,LOW);
                p.put(x,1,z,GOLD);
                p.post(x,2,z,6,hall?STRIPPED_DARK_OAK_LOG:COPPER);
                p.put(x,3,z,cloth);
                p.put(x,5,z,BRASS);
                p.put(x,7,z,LIT);
                p.put(x,8,z,WHITE);
                p.put(x,9,z,END_ROD);
                for(int j:new int[]{-1,1}){
                    p.put(x+j,2,z,PALE);
                    p.put(x+j,3,z,LANTERN);
                }
                p.post(x-s,5,z,6,cloth);
                p.put(x-2*s,6,z,BRASS);
                p.put(x-2*s,7,z,cloth);
                p.put(x-3*s,7,z,BRASS);
                p.put(x-3*s,8,z,cloth);
            }
            p.across(-3,8,z,3,cloth);
            p.across(-2,9,z,2,border);
            p.put(0,9,z,SEA_LANTERN);
            p.put(0,10,z,GOLD);
        }
        for(int s:SIDES){
            int x=s*6;
            for(int z=-12;z<=11;z++){
                if(abs(z)<3)continue;
                boolean cap=z==-12 || z==-3 || z==3 || z==11;
                if(cap){
                    p.put(x,1,z,BRASS);
                    if(z!=11)p.put(x,2,z,LANTERN);
                }else{
                    p.put(x,1,z,hall?STRIPPED_SPRUCE_LOG:POLISHED_BLACKSTONE);
                }
                if(hall){
                    // Thin planking lends a curve to the hull. The mates
                    // have a walk behind it and can get out at the bow.
                    int turn=Math.min(abs(z)-3,(z<0?12:11)-abs(z));
                    p.stair(7*s,1,z,turn==0?DARK_OAK_STAIRS:SPRUCE_STAIRS,s<0?EAST:WEST);
                    p.put(x,1,z,cap?BRASS:turn==1?COPPER_ROSE:MANGROVE_PLANKS);
                }
                int y=hall?5:4;
                p.across(x-1,y+1,z,x+1,(abs(z)/2)%2==0?cloth:BOND);
                p.put(x+2*s,y+1,z,border);
                p.put(x-2*s,y+1,z,abs(z)%3==0?GOLD:cloth);
                if(z==-12 || z==11 || abs(z)==3){
                    p.post(x+2*s,1,z,y,DARK_OAK_FENCE);
                    p.put(x+2*s,y,z,LIT);
                    p.put(x+2*s,y+2,z,BRASS);
                }
            }
            if(!hall){
                for(int i=0;i<3;i++)p.put(x,1,row(i),PANS[i]);
                p.put(x,1,9,GOLD_BLOCK);
            }
            for(int i=0;i<3;i++){
                int z=row(i);
                p.put(x,hall?6:5,z,OCHRE_FROGLIGHT);
                if(hall){
                    p.put(x,1,z,BOND);
                    p.put(x,7,z,RED_NETHER_BRICKS);
                }
            }
        }
    }

    private static void bread(Stonework p){
        for(int z=-6;z<=6;z++){
            for(int x=-3;x<=3;x++)p.put(x,0,z,abs(x)==3 || abs(z)==6?BRASS:
                x==0 || abs(z)%4==0?BOND:abs(x)==1?PALE:BRICKS);
        }
        for(int x=-3;x<=-2;x++)p.along(x,1,-4,4,BRICKS);
        p.post(-3,2,0,6,BRICKS);
        for(int s:SIDES){
            p.post(-3,2,s*4,5,STRIPPED_SPRUCE_LOG);
            p.put(-1,5,s*4,BRASS);
            p.put(-1,4,s*4,LIT);
            p.put(-3,2,s,BRASS);
        }
        p.put(-2,2,0,SHROOMLIGHT);
        for(int z=-4;z<=4;z++){
            p.across(-3,6,z,0,z%2==0?PALE:TURMERIC);
            p.put(1,5,z,z%2==0?BRASS:MAROON);
        }
        p.put(-2,6,0,SEA_LANTERN);
    }
}
