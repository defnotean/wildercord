package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

/** The two ends of a glassworker's journey. The dragon looks north
 * towards the aqueduct, the owl west towards the Gilded Lantern.
 * All coordinates in the two local drawings increase toward the road. */
public final class GlassCourts {
    private GlassCourts(){}
    public static final int KILN_X=-109,KILN_Z=27,ATLAS_X=85,ATLAS_Z=80;
    public static final int CHIMNEY=21, DOME=15;
    private static final Block INK=POLISHED_BLACKSTONE_BRICKS, COAL=DEEPSLATE_TILES,
        OAK=STRIPPED_DARK_OAK_LOG, PEARLSTONE=SMOOTH_QUARTZ,
        LILAC=DYED_TERRACOTTA.purple(), VIOLET=WOOL.purple(), FIRE=SHROOMLIGHT;
    static final CivicPlan FIREHOUSE=new CivicPlan(p->kiln(p.facade(0,0,0,NORTH)),true);
    static final CivicPlan ATLAS=new CivicPlan(p->library(p.facade(0,0,0,WEST)),true);

    public static boolean kiln(int x,int z){return x>=KILN_X-15 && x<=KILN_X+15 && z>=2 && z<=41;}
    public static boolean atlas(int x,int z){return x>=62 && x<=110 && z>=65 && z<=92;}

    static void place(OathholdCanvas c){
        if(c.intersects(-124,2,-94,41)){
            FIREHOUSE.place(c,KILN_X,0,KILN_Z);
            c.lecternBook(KILN_X+9,1,KILN_Z-9,NORTH,"The seventh mould","Nell Brass",List.of(
                "When the lamps came down from the roofs we counted six panes. The dragon's jaws were still full. Mother used the last of the daylight to blow a seventh.",
                "Hold the spare up to the owl's eye. You can see all the roads out of town. I saw the one she took the day she left me the shop.",
                "Ask at the furnace. Touch the three hammers in the order they glow. Then carry the new glass east to the owl in front of the guild. /adventurer glass"));
        }
        if(c.intersects(62,65,110,92)){
            ATLAS.place(c,ATLAS_X,0,ATLAS_Z);
            c.lecternBook(ATLAS_X+3,3,ATLAS_Z,WEST,"When the owl blinks","Tallow Finch",List.of(
                "The copper owl kept losing the way to her own house. It took a lampwright to see that somebody had pointed all the lights out to sea.",
                "Use the map below the dome. Choose a road. Each light has its own glass. Ask a disciple about the school or bring back a keepsake from that road.",
                "Walk up to the map again to tell us where you went. You can find your current road with /adventurer glass."));
        }
    }
    private static void kiln(Stonework p){
        // The north approach leads past two small merchants to an
        // open working floor. The east and west passages stay level.
        for(int x=-14;x<=14;x++)for(int z=-13;z<=25;z++){
            int a=abs(x),b=abs(z-16);
            int k=(int)round(hypot(x,z-16));
            Block floor=k<=6?k==6?COPPER:k==5?LOW:DARK:
                a==13 || b==8 && a<=7?COPPER_ROSE:a==12 || b==9 && a<=7?INK:
                a==10 || a==11?PALE:floorMod(x+9*z,17)<5?ASHLAR:MID;
            if(abs(z)==11 && a<11)floor=BRASS;
            p.put(x,0,z,floor);
        }
        for(int y=1;y<=8;y++){
            int r=y==1?8:y<6?7:y==6?8:7;
            Block mat=y==1?COAL:y==2?LOW:y==5?COAL:y==6?COPPER_ROSE:y>=7?INK:DARK;
            base(p,0,y,-1,r,r,r/2,mat);
        }
        for(int i=0;i<4;i++){
            var q=p.facade(0,0,-1,FACES[i]);
            for(int k=-1;k<=1;k++){
                int x=k*3;
                q.box(x-1,2,7,x+1,5,7,INK);
                q.put(x,2,7,FIRE);
                q.put(x,3,7,LIT);
                q.put(x,4,7,STAINED_GLASS.orange());
                q.put(x,5,7,COPPER);
                q.corbel(x-1,4,8,POLISHED_BLACKSTONE_STAIRS,WEST);
                q.corbel(x+1,4,8,POLISHED_BLACKSTONE_STAIRS,EAST);
                q.put(x,4,8,IRON_BARS);
                q.put(x,2,8,IRON_BARS);
                q.put(x,3,8,IRON_BARS);
            }
            for(int s:SIDES){
                q.post(s*5,1,6,7,COAL);
                q.post(s*5,2,7,6,INK);
                for(int y:new int[]{2,6})q.put(s*5,y,7,GOLD);
                q.post(s*4,7,7,8,COPPER);
                q.post(s*2,6,7,8,COAL);
            }
            q.across(-4,8,7,4,INK);
            q.put(0,7,7,GOLD);
        }
        for(int j=0;j<3;j++){
            int x=4*(j-1);
            p.box(x-1,1,8,x+1,1,9,COAL);
            p.put(x,1,9,j==1?LODESTONE:CHISELED_TUFF_BRICKS);
            p.put(x,2,8,ANVIL);
            p.put(x+1,2,8,j==1?FIRE:SMITHING_TABLE);
            p.put(x-1,2,8,BLAST_FURNACE);
        }
        // The ladle and the flue are the physical anchors of the automaton.
        for(int y=8;y<=10;y++)base(p,0,y,5,2,2,1,y==10?FIRE:INK);
        for(int y=8;y<=CHIMNEY;y++){
            int r=y<12?3:y<17?2:1;
            base(p,-3,y,-2,r,r,1,y==11 || y==16 || y==20?COPPER:COAL);
            if(y>12 && y%4==0)octagon(p,-3,y,-2,r+1,1,INK);
        }
        p.put(-3,CHIMNEY,-2,SEA_LANTERN);
        for(int s:SIDES){
            for(int t:SIDES){
                int x=s*7,z=t*7-1;
                p.post(x,1,z,9,INK);
                for(int y:new int[]{2,7,9})p.put(x,y,z,COPPER);
                p.put(x,10,z,LANTERN);
            }
            int x=10*s;
            p.box(x-1,1,6,x+1,1,8,LOW);
            p.post(x,2,7,13,OAK);
            p.put(x,10,7,GOLD);
            p.put(x,14,7,COPPER);
            p.put(x,15,7,LANTERN);
            p.post(8*s,4,6,8,INK);
            p.post(8*s,6,6,7,BRASS);
            for(int z:new int[]{-10,21})cart(p.facade(s*11,0,z,s<0?EAST:WEST),z>0,true);
            p.put(8*s,1,-8,SMITHING_TABLE);
            p.put(9*s,1,-8,BARREL);
            p.put(9*s,2,-8,LANTERN);
            p.put(10*s,1,10,BARREL);
            p.put(10*s,2,10,STAINED_GLASS.orange());
        }
    }

    // A shaded, open reading room on two shallow flights. The
    // cardinal passages are five wide and connect across the dais.
    private static void library(Stonework p){
        for(int x=-14;x<=12;x++)for(int z=-24;z<=23;z++){
            int u=abs(x),v=abs(z),h=(int)round(hypot(x,z));
            Block b=h==11?BRASS:h==10 || h==12?INDIGO:h<10?PEARLSTONE:
                u==12 || v==22?LILAC:u==11 || v==21?BRASS:
                floorMod(x+z*43,23)<5?SMOOTH_SANDSTONE:PALE;
            if(u<4 || v<4)b=u==3 || v==3?BRASS:floorMod(x*31+z,13)<3?BOND:PEARLSTONE;
            p.put(x,0,z,b);
        }
        base(p,0,1,0,9,9,5,BOND);
        base(p,0,2,0,8,8,5,PEARLSTONE);
        octagon(p,0,2,0,8,1,BRASS);
        for(var direction:FACES){
            var a=p.facade(0,0,0,direction);
            for(int k=-2;k<=2;k++){
                a.stair(k,1,10,QUARTZ_STAIRS,NORTH);
                a.stair(k,2,9,QUARTZ_STAIRS,NORTH);
                a.put(k,2,8,WHITE);
            }
            for(int t:SIDES){
                int u=3*t;
                a.box(u-1,2,6,u+1,2,8,WHITE);
                a.post(u,2,7,10,QUARTZ_PILLAR);
                a.put(u,3,7,BOND);
                a.put(u,4,7,GOLD);
                a.put(u,9,7,BRASS);
                a.put(u,10,7,INDIGO);
                a.box(u-1,10,6,u+1,10,8,INDIGO);
                a.put(u,2,9,BOND);
                a.put(u,3,9,DECORATED_POT);
                a.leaf(u,4,9,FLOWERING_AZALEA_LEAVES);
                a.put(u,5,9,ALLIUM);
                a.rib(u,8,7,u+t*3,10,4,INDIGO);
                a.put(u+t,9,6,COPPER_ROSE);
            }
            a.across(-3,10,7,3,TEAL);
            a.put(0,10,7,GOLD);
            a.put(0,9,7,IRON_CHAIN);
            a.put(0,8,7,LIT);
        }
        for(int y=11;y<=DOME;y++){
            int r=switch(y){case 11->7;case 12->6;case 13->5;case 14->4;default->2;};
            octagon(p,0,y,0,r,1,y==11?DARK:TEAL);
            if(y==DOME)base(p,0,y,0,r,r,1,GOLD);
        }
        p.put(0,DOME,0,SEA_LANTERN);
        p.box(-2,3,0,2,3,1,OAK);
        for(int k:SIDES){
            p.put(2*k,4,0,BRASS);
            p.put(2*k,4,1,LANTERN);
            p.put(k,3,1,CARTOGRAPHY_TABLE);
            p.put(2*k,3,-1,BOOKSHELF);
            p.put(2*k,4,-1,POTTED_CORNFLOWER);
        }
        p.put(0,3,1,LODESTONE);
        p.across(-1,4,0,1,LAPIS_BLOCK);
        p.across(-1,5,0,1,CUT_COPPER.waxed().unaffected());
        p.put(0,9,0,LIT);
        p.post(0,10,0,14,IRON_CHAIN);
        for(int s:SIDES)for(int j:SIDES){
            var a=p.facade(s*8,0,j*17,s<0?EAST:WEST);
            cart(a,s==j,false);
            a.put(3,1,1,OAK);
            a.put(3,2,1,LANTERN);
            a.put(-3,1,1,BARREL);
        }
    }
    private static void cart(Stonework a,boolean stripes,boolean hot){
        Block shade=hot?WOOL.red():VIOLET;
        a.box(-2,1,-1,2,1,0,SPRUCE_PLANKS);
        for(int s:SIDES){
            a.post(2*s,1,-1,4,OAK);
            a.post(2*s,1,1,4,OAK);
            a.put(2*s,3,1,BRASS);
            a.put(2*s,2,1,COPPER);
        }
        for(int j=-2;j<=2;j++){
            Block b=stripes && j%2==0?WOOL.white():shade;
            a.put(j,4,1,b);
            a.post(j,4,0,5,b);
            a.put(j,4,-1,b);
        }
        a.put(-1,1,0,BARREL);
        a.put(1,1,0,hot?SMITHING_TABLE:CARTOGRAPHY_TABLE);
        a.put(1,2,-1,LANTERN);
        a.put(-1,2,-1,hot?FIRE:BOOKSHELF);
        a.put(-1,2,0,hot?STAINED_GLASS.orange():POTTED_BLUE_ORCHID);
    }
}
