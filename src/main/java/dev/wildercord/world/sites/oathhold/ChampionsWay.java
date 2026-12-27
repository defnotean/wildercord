package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static dev.wildercord.world.sites.oathhold.GamesRoad.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** The streets outside the two gates. Eighteen blocks between the old
 * footings. Leave the central lane and the north/south approach open. */
final class ChampionsWay {
    private ChampionsWay(){}
    private static final Block RED=WOOL.red(),LINEN=WOOL.white(),NAVY=WOOL.blue(),OAK=STRIPPED_DARK_OAK_LOG,
        WARM=STRIPPED_SPRUCE_LOG,TAR=POLISHED_BLACKSTONE,STRIPE=DYED_TERRACOTTA.red();
    private static final CivicPlan SUN_WAY=design(SUN),MOON_WAY=design(MOON);
    private static CivicPlan design(GamesRoad r){
        return new CivicPlan(p->build(p.facade(ORIGIN,0,r.z(0),r.day()?EAST:WEST),r),true);
    }
    static CivicPlan plan(GamesRoad r){return r.day()?SUN_WAY:MOON_WAY;}
    static void place(OathholdCanvas c){
        for(var r:GamesRoad.values()){
            if(!c.intersects(-622,r.z(0)-11,-529,r.z(0)+11))continue;
            plan(r).place(c);
            c.lecternBook(r.x(4),1,r.z(-7),r.day()?EAST:WEST,r.day()?"The Sun Gate":"The Moon Gate",
                r.day()?"Nessa, second to Blue":"Halden, keeper of sand",List.of(
                r.day()?"A bell can end a bout. That night it saved the lives of sixteen sailors. Red took a cut at her own colours. The boy on the stage is wearing part of what was left.":
                    "They told me to find the girl who rang early. I sat at the bell all day and by the third shift I was telling everyone it was me. That was my first lie.",
                "Watch the blades on the low stage. Touch the gold bell post with a bare hand when steel actually meets steel. Look for sparks. A feint can be very convincing.",
                r.day()?"Call a touch under both arches. Look for the other stage past the south gate. Make for the blue banners.":
                    "Call a touch under both arches. Pass north across the sand for the other stage. Look for the red banners."));
        }
    }

    private static void build(Stonework p,GamesRoad r){
        boolean day=r.day();
        Block flag=day?RED:NAVY;
        for(int v=r.first();v<=r.last();v++){
            int x=r.x(v);
            int joint=abs(floorMod(v+3,6)-3);
            for(int u=-10;u<=11;u++){
                int j=abs(u);
                Block b=switch(j){
                    case 0,1,2->joint+j==2?BRASS:joint==0 && j==0?GOLD:day?(joint+j)%2==0?STRIPE:RED_NETHER_BRICKS:
                            (joint+j)%2==0?INDIGO:BLUE;
                    case 3->joint==0?GOLD:joint==1?BRASS:SMOOTH_SANDSTONE;
                    case 4->joint==0?POLISHED_GRANITE:BOND;
                    case 5->joint==0?BRASS:day?STRIPE:INDIGO;
                    case 6->joint==0?PALE:SMOOTH_SANDSTONE;
                    default->(j+v)%3==0?WARM:SPRUCE_PLANKS;
                };
                int door=abs(x+612);
                if(door<=4 && j>=4)b=door==4?BOND:door==3?BRASS:door==2?PALE:day?STRIPE:INDIGO;
                p.put(u,0,v,b);
            }
        }
        arch(p,day);
        for(int x:STANDARDS)for(int s:SIDES)lampPost(p,5*s,r.v(x),x!=-589 && x!=-578);
        for(var stall:r.row())shop(p.facade(8*stall.bank(),0,stall.v(),stall.bank()==1?WEST:EAST),stall.trade(),day);
        platform(p,flag);
        weigh(p,flag);
        for(int u:SIDES){
            int v=35*r.side;
            var a=p.facade(8*u,0,v,u>0?WEST:EAST);
            a.box(-2,1,-1,2,1,0,BOND);
            for(int i=-2;i<=2;i++){
                a.leaf(i,2,-1,i%2==0?AZALEA_LEAVES:FLOWERING_AZALEA_LEAVES);
                a.put(i,2,0,abs(i)==2?LANTERN:i==0?POTTED_OXEYE_DAISY:day?POTTED_POPPY:POTTED_CORNFLOWER);
            }
            a.post(-3,1,0,3,WARM);
            a.put(-3,4,0,LANTERN);
        }
    }

    private static void arch(Stonework p,boolean day){
        for(int s:SIDES){
            var foot=p.facade(7*s,0,0,SOUTH);
            for(int i=1;i<=14;i++){
                int w=i<4 || i>=12?2:1;
                Block k=switch(i){
                    case 1->TAR;
                    case 2,12->BOND;
                    case 3,14->BRASS;
                    case 13->SMOOTH_SANDSTONE;
                    default->QUARTZ_PILLAR;
                };
                foot.box(-w,i,-w,w,i,w,k);
                if(w==2)for(int j:SIDES)for(int d:SIDES){
                    foot.put(2*j,i,2*d,i==3 || i==14?GOLD:PALE);
                }
            }
            for(int t:SIDES){
                for(int j:SIDES){
                    foot.put(j,4,t,GOLD);
                    foot.put(j,11,t,BRASS);
                    foot.put(j,12,t*2,CHISELED_QUARTZ_BLOCK);
                    foot.put(j,13,t*2,LIT);
                }
                foot.post(0,5,2*t,10,day?STRIPE:INDIGO);
                foot.put(0,4,2*t,BRASS);
                foot.put(0,9,2*t,GOLD);
                foot.put(0,8,2*t,day?RED:NAVY);
                foot.lamp(0,11,3*t,2,false);
                foot.put(0,12,3*t,BRASS);
            }
        }
        for(int u=-7;u<=7;u++){
            int top=19-(int)round(4*(1.-sqrt(max(0,1-u*u/49.))));
            for(int v=-1;v<=1;v++){
                p.put(u,top-2,v,BOND);
                p.put(u,top-1,v,u%3==0?CHISELED_QUARTZ_BLOCK:WHITE);
                p.put(u,top,v,BRASS);
                if(abs(u)>=6)p.post(u,13,v,top-3,PALE);
                if(abs(u)>=4)p.put(u,top-3,v,WHITE);
            }
        }
        p.put(0,18,0,SEA_LANTERN);
    }

    private static void lampPost(Stonework p,int u,int v,boolean tall){
        p.put(u,1,v,TAR);
        p.put(u,2,v,BRASS);
        p.post(u,3,v,5,DARK_OAK_FENCE);
        p.put(u,6,v,BRASS);
        p.put(u,7,v,LIT);
        p.put(u,8,v,CHISELED_POLISHED_BLACKSTONE);
        if(tall){
            p.post(u,9,v,14,DARK_OAK_FENCE);
            p.put(u,14,v,GOLD);
            p.put(u,15,v,LANTERN);
        }else p.put(u,9,v,LANTERN);
    }

    private static void platform(Stonework p,Block flag){
        var a=p.facade(-7,0,STAGE,EAST);
        a.box(-6,1,-3,6,1,3,WARM);
        a.box(-5,1,-2,5,1,2,STRIPPED_BIRCH_LOG);
        a.frame(-6,1,-3,6,3,flag);
        for(int i:SIDES){
            a.along(4*i,1,-2,2,WHITE);
            for(int z:SIDES){
                a.put(6*i,1,z*3,GOLD);
                a.post(6*i,2,z*3,z>0?3:6,DARK_OAK_FENCE);
                a.put(6*i,z>0?4:7,z*3,BRASS);
                a.put(6*i,z>0?5:8,z*3,LANTERN);
            }
            a.stair(7*i,1,0,SPRUCE_STAIRS,i<0?EAST:WEST);
            a.stair(7*i,1,-1,SPRUCE_STAIRS,i<0?EAST:WEST);
        }
        a.across(-5,2,-3,5,DARK_OAK_FENCE);
        a.put(0,1,0,SEA_LANTERN);
        a.put(0,1,3,CHISELED_QUARTZ_BLOCK);
        a.put(0,1,4,GILDED_BLACKSTONE);
        a.put(0,2,4,GOLD);
        a.put(0,3,4,BELL);
    }

    private static void shop(Stonework a,Trade k,boolean sun){
        boolean food=k==Trade.PIE || k==Trade.FISH || k==Trade.TEA;
        boolean hot=food && k!=Trade.TEA;
        boolean warm=((k.ordinal()>>1)&1)==0;
        Block dye=warm?RED:NAVY;
        Block shade=warm?RED_NETHER_BRICKS:INDIGO;
        a.box(-3,0,-2,3,0,2,STRIPPED_BIRCH_LOG);
        a.box(-3,1,-2,3,4,-2,SPRUCE_PLANKS);
        a.across(-3,5,-2,3,WARM);
        a.across(-2,2,-2,2,shade);
        a.across(-2,3,-2,2,shade);
        for(int s:SIDES){
            for(int t:SIDES){
                a.post(s*3,1,t*2,t<0?7:5,OAK);
                a.put(s*3,2,t*2,BRASS);
                a.put(s*3,t<0?6:4,t*2,GOLD);
            }
            a.put(s*3,1,0,BARREL);
            a.put(s*3,1,1,SPRUCE_PLANKS);
            a.put(s*2,1,-1,hot?SMOKER:s==1?BOOKSHELF:BARREL);
            a.lamp(2*s,5,1,1,false);
        }
        // A tiled tail and a broad cloth apron over the pavement.
        for(int i=-4;i<=4;i++){
            for(int j=-2;j<=3;j++){
                boolean dark=abs(i)==4;
                int y=7-(j+2)/2;
                a.put(i,y,j,dark?shade:i%2==0?dye:LINEN);
                if(j==3){
                    if(i%2==0)a.put(i,y-1,j,dark?BRASS:dye);
                    else a.ledge(i,y-1,j,SMOOTH_SANDSTONE_SLAB);
                }
                if(j==-2 && i%4==0)a.put(i,y+1,j,BRASS);
            }
        }
        a.across(-2,1,2,2,shade);
        a.along(-3,5,-1,2,OAK);
        a.along(3,5,-1,2,OAK);
        a.put(-2,1,2,food?BARREL:k==Trade.LAUREL?CARTOGRAPHY_TABLE:k==Trade.SILK?LOOM:SMITHING_TABLE);
        a.put(2,1,2,food?SMOKER:WARM);
        a.put(0,1,2,k==Trade.DRUM?NOTE_BLOCK:BARREL);
        a.put(2,2,2,LANTERN);
        a.put(0,1,-1,switch(k){
            case PIE,TEA,FISH->SMOKER;
            case STEEL->BLAST_FURNACE;
            case SILK->LOOM;
            case DRUM->JUKEBOX;
            case LAUREL->BOOKSHELF;
            case PLATE->CHISELED_BOOKSHELF;
        });
        if(hot){
            a.post(2,2,-1,9,LOW);
            a.put(2,8,-1,BRASS);
            a.put(2,10,-1,IRON_BARS);
        }
        switch(k){
            case PIE->a.put(-2,2,2,CAKE);
            case FISH->a.put(-2,2,2,POTTED_BLUE_ORCHID);
            case TEA->a.put(-2,2,2,FLOWER_POT);
            case STEEL->a.put(-2,2,2,ANVIL);
            case DRUM->a.put(-2,2,2,GILDED_BLACKSTONE);
            case LAUREL->a.put(-2,2,2,POTTED_FERN);
            case PLATE->a.put(-2,2,2,GRINDSTONE);
            case SILK->a.put(-2,2,2,sun?WOOL.blue():WOOL.red());
        }
    }

    private static void weigh(Stonework p,Block flag){
        // The judges' tent. The clerk can get to the lectern under
        // the arch without climbing across either claimant's bench.
        var a=p.facade(-7,0,-16,EAST);
        a.box(-6,0,-3,6,0,2,flag);
        a.box(-6,1,-3,6,3,-3,WARM);
        a.across(-6,4,-3,6,OAK);
        for(int i=-6;i<=6;i+=3){
            a.post(i,1,-3,6,OAK);
            a.put(i,4,-3,BRASS);
            a.put(i,5,-3,LIT);
            if(i!=0)a.stair(i,1,-2,DARK_OAK_STAIRS,NORTH);
        }
        for(int s:SIDES){
            for(int i:new int[]{3,6}){
                a.post(s*i,1,2,7,OAK);
                a.put(s*i,2,2,BRASS);
                a.put(s*i,6,2,GOLD);
                a.put(s*i,5,3,LANTERN);
                a.put(s*i,4,3,CHISELED_QUARTZ_BLOCK);
                a.corbel(s*i,3,3,DARK_OAK_STAIRS,NORTH);
            }
            a.put(s*5,1,-2,BARREL);
            a.put(s*5,2,-2,LANTERN);
            a.put(s*2,1,1,BARREL);
            a.put(s*2,2,1,s<0?FLOWER_POT:LANTERN);
        }
        a.across(-1,1,1,1,CARTOGRAPHY_TABLE);
        a.across(-5,7,2,5,WARM);
        for(int i=-7;i<=7;i++){
            for(int j=-3;j<=3;j++){
                int m=max(abs(j),max(0,abs(i)-4));
                a.put(i,10-m,j,(i+j)%2==0?flag:LINEN);
                if(m==3)a.ledge(i,6,j,SMOOTH_SANDSTONE_SLAB);
                if(m==0)a.put(i,11,j,BRASS);
            }
        }
        for(int s:SIDES){
            a.post(s*4,11,0,14,DARK_OAK_FENCE);
            a.put(s*4,15,0,GOLD);
            for(int i=1;i<=3;i++){
                a.put(s*(4-i),14,0,flag);
                if(i<3)a.put(s*(4-i),13,0,flag);
            }
        }
    }
}
