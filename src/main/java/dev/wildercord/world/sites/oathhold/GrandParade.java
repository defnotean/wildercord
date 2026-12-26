package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import dev.wildercord.world.sites.oathhold.OathholdBuildings.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

import java.util.List;

/** The walk from the aqueduct to the east gate, below the four flights.
 * Six shops with lofts along the approach, a glasshouse, a public theatre,
 * a roped garden and an open road for the watch. */
final class GrandParade {
    private GrandParade(){}
    private static final Block OAK=STRIPPED_DARK_OAK_LOG, WOOD=STRIPPED_SPRUCE_LOG;
    private static final int[] STORES={-172,-60,-40,40,60,172};
    private static final Trade[] BUSINESS={Trade.SMITH,Trade.BREAD,Trade.TAILOR,Trade.MAPS,Trade.COINS,Trade.ROOTS};
    static final CivicPlan PLAN=new CivicPlan(GrandParade::build);

    static void place(OathholdCanvas c){
        PLAN.place(c);
        for(int i=0;i<STORES.length;i++){
            var h=new House(7,7,i==1 || i==4?2:3,Theme.CITADEL,Roof.values()[(i+2)%4],SOUTH);
            OathholdBuildings.place(c,STORES[i],0,-26,h,BUSINESS[i],133+i);
        }
        c.lecternBook(-92,1,-32,SOUTH,"The Winter Orchard","Orchard Keeper",List.of(
            "Each year I bring in the peach trees before the gates ice over. By midwinter you can follow the smell of the flowers up the stairs.",
            "That night they carried my trees out into the snow. People slept in warm earth where the roots had been. In the spring one tree flowered on the steps."
        ));
        c.lecternBook(105,3,-24,SOUTH,"The Ringer's Part","Prompt Book",List.of(
            "Four players for the high tide. One holds a rope. One turns a mirror. Two sit with their backs to the audience, beating rain on empty flour barrels.",
            "Do we need a fifth to play the judge? The ticket seller thinks the audience can do it. Leave the lamps on for the last scene."
        ));
    }

    private static void build(Stonework p){
        for(int x=-196;x<=196;x++){
            int u=Math.abs(x);
            if(u<16)continue;
            for(int z=-14;z<=-4;z++){
                int k=Math.abs(z+9);
                Block b=switch(k){
                    case 5 -> LOW;
                    case 4 -> x%5==0?GOLD:BOND;
                    case 3 -> MID;
                    case 0 -> x%12==0?LIT:x%4==0?BRASS:PALE;
                    default -> ASHLAR;
                };
                p.put(x,0,z,b);
            }
            if(u>=30 && u<=190)for(int z=-34;z<-14;z++){
                if(z<=-30 && (Math.abs(x+132)<=7 || Math.abs(x-80)<=7 || Math.abs(x-150)<=7))continue;
                p.put(x,0,z,Math.floorMod(x+z,9)==0?PALE:MID);
            }
        }
        for(int s:SIDES){
            for(int k:new int[]{30,184})gate(p.facade(s*k,0,-9,s>0?WEST:EAST));
            for(int x=40;x<=176;x+=16){
                if(x==40 || x==56 || x==120 || x==136 || x==152 || x==168){
                    littleGarden(p,s*x,-2,x/16%2==0);
                }else stairCorner(p,s*x,-2,x/16%2==0);
            }
            for(int k:new int[]{40,60,172}){
                p.across(k*s-5,0,-15,k*s+5,s<0?BRICKS:TEAL);
                seat(p,s*k-4,-14);
            }
            // Shade avenues beyond the ends of the terraces.
            for(int x:new int[]{184,195}){
                if(x==195 && s<0)continue;
                SmallGardens.tree(p,x*s,-27,Theme.CITADEL,x%3);
            }
        }
        for(int x:new int[]{-132,80,150}){
            var rim=x==-132?BRICKS:x==80?TEAL:BLUE;
            for(int v=-29;v<=-15;v++){
                for(int u=-5;u<=5;u++)p.put(x+u,0,v,Math.abs(u)==5?GOLD:Math.abs(u)==4?rim:BOND);
            }
            for(int s:SIDES){
                int k=x+8*s;
                p.post(k,1,-19,6,BOND);
                p.put(k,3,-19,rim);
                p.put(k,6,-19,GOLD);
                flambeau(p,k,7,-19);
                p.put(k,2,-18,LIT);
            }
            for(int u=-6;u<=6;u++)for(int v=-6;v<=6;v++){
                int r=Math.abs(u)+Math.abs(v);
                if(r<=6)p.put(x+u,0,-9+v,r==6?MID:r==5?BRASS:r<2?LIT:u==0||v==0?BOND:rim);
            }
        }
        for(int x:new int[]{-153,-118,90,136}){
            p.box(x-2,0,-29,x+2,0,-17,GRASS_BLOCK);
            for(int s:SIDES){
                for(int j=-4;j<=4;j++){
                    p.leaf(x+2*s,1,-23+j,j%2==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
                    p.put(x+s,1,-23+j,j%2==0?POPPY:WHITE_TULIP);
                }
            }
            SmallGardens.tree(p,x,-24,Theme.CITADEL,2);
            for(int k=-2;k<=2;k++)p.stair(x+k,1,-17,SPRUCE_STAIRS,NORTH);
        }
        GlassOrchard.draw(p.facade(-92,0,-26,SOUTH));
        PlayersCourt.draw(p.facade(112,0,-26,SOUTH));
    }

    private static void littleGarden(Stonework p,int x,int z,boolean pink){
        p.box(x-4,0,z-1,x+4,0,z+1,GRASS_BLOCK);
        for(int j=-4;j<=4;j++){
            for(int s:SIDES)p.put(x+j,1,z+s,j%2==0?POPPY:CORNFLOWER);
            p.leaf(x+j,1,z,j%3==0?AZALEA_LEAVES:FLOWERING_AZALEA_LEAVES);
        }
        int h=pink?10:12;
        p.post(x,1,z,h,CHERRY_LOG);
        for(int j=-4;j<=4;j++)for(int i=-2;i<=2;i++){
            int r=j*j+2*i*i;
            if(r>18)continue;
            for(int y=h-(r>9?2:1);y<h+(r>9?1:3);y++)
                p.leaf(x+j,y,z+i,pink?CHERRY_LEAVES:FLOWERING_AZALEA_LEAVES);
        }
        for(int s:SIDES){
            p.rib(x,4,z,x+3*s,h-1,z,CHERRY_LOG);
            p.lamp(x+2*s,h-3,z-1,2,false);
            p.put(x+2*s,h-2,z-1,CHERRY_LOG);
        }
    }

    private static void seat(Stonework p,int x,int z){
        for(int k=-1;k<=1;k++)p.stair(x+k,1,z,SPRUCE_STAIRS,NORTH);
        for(int k:SIDES){
            p.put(x+2*k,1,z,OAK);
            p.put(x+2*k,2,z,k>0?LANTERN:POTTED_CORNFLOWER);
        }
    }

    private static void stairCorner(Stonework p,int x,int z,boolean red){
        seat(p,x,z);
        for(int s:SIDES){
            p.post(x+4*s,1,z,7,OAK);
            p.put(x+4*s,2,z,MINT);
            p.put(x+4*s,6,z,GOLD);
        }
        p.across(x-5,7,z,x+5,WOOD);
        p.across(x-4,8,z,x+4,red?MANGROVE_PLANKS:DARK_PRISMARINE);
        for(int s:SIDES)p.lamp(x+2*s,6,z,2,false);
    }

    private static void gate(Stonework a){
        for(int s:SIDES){
            int x=6*s;
            a.post(x,1,0,17,QUARTZ_PILLAR);
            a.post(x,2,-1,16,BOND);
            a.post(x,2,1,16,BOND);
            a.put(x,1,0,LOW);
            a.put(x,16,0,GOLD);
            a.put(x,18,0,SEA_LANTERN);
            needle(a,x,19,0,2,6,TEAL,BRASS);
        }
        mould(a,0,1,0,6,8,5,BOND);
        for(int t:SIDES){
            mould(a,0,1,t,6,8,5,PALE);
            a.put(0,14,t,GOLD);
            a.put(0,15,t,LIT);
            for(int s:SIDES){
                a.rib(6*s,16,t,2*s,14,t,BRASS);
                a.put(5*s,7,t,BOND);
                a.put(5*s,8,t,LANTERN);
                a.put(6*s,10,t,BLUE);
            }
        }
        panier(a,0,13,0,5);
    }
}
