package dev.wildercord.world.sites.oathhold;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The house builder shares framing between addresses with the same
 * section. Trade fittings, bedding and loot are chosen independently.
 * All subplans are local to an address and immutable after compilation. */
public final class OathholdBuildings {
    private OathholdBuildings(){}

    public enum Theme { CITADEL, IRONWORKS_NW, SCHOLARS_NE, MERCHANTS_SW, MARITIME_SE }

    enum Trade {
        BREAD, TAILOR, ROOTS, SMITH, SAWYER, MAPS, FISH, COINS, CURIO;

        static Trade forOffice(Archetype office){
            return switch(office){
                case BAKER_COOK -> BREAD;
                case CLOTHIER_TAILOR -> TAILOR;
                case ALCHEMIST_HERBALIST -> ROOTS;
                case BLACKSMITH -> SMITH;
                case CARPENTER_MASON -> SAWYER;
                case SCHOLAR_SCRIBE -> MAPS;
                case FISHMONGER_SAILOR -> FISH;
                case JEWELER_BANKER -> COINS;
                default -> CURIO;
            };
        }
        static Trade neighborhood(Theme theme,int seed){
            int k=Math.floorMod(seed,4);
            return switch(theme){
                case IRONWORKS_NW -> switch(k){case 0->COINS;case 1->BREAD;case 2->SMITH;default->SAWYER;};
                case SCHOLARS_NE -> switch(k){case 0->MAPS;case 1->TAILOR;case 2->ROOTS;default->CURIO;};
                case MERCHANTS_SW -> switch(k){case 0->BREAD;case 1->COINS;case 2->TAILOR;default->ROOTS;};
                case MARITIME_SE -> switch(k){case 0->FISH;case 1->SAWYER;case 2->TAILOR;default->MAPS;};
                case CITADEL -> values()[Math.floorMod(seed,values().length)];
            };
        }
    }

    enum Roof { GABLE, BOW, CROSS, STEPPED }
    record House(int r,int d,int floors,Theme theme,Roof roof,Direction front,boolean attic,boolean lookout){
        House(int r,int d,int floors,Theme theme,Roof roof,Direction front,boolean attic){
            this(r,d,floors,theme,roof,front,attic,false);
        }
        boolean climb(){return attic || lookout;}
        House(int r,int d,int floors,Theme theme,Roof roof,Direction front){
            this(r,d,floors,theme,roof,front,false);
        }
        int step(){return -r+2;}
        int pillowX(){return Math.min(4,r-3);}
        int pillowZ(){return -Math.min(3,d-2);}
        int width(){return r>=7?2:1;}
        boolean loft(){return r>=8 && d>=7;}
        int turn(){return front==NORTH?-1:1;}
        int dx(int u,int v){return u*front.getStepZ()+v*front.getStepX();}
        int dz(int u,int v){return v*front.getStepZ()-u*front.getStepX();}
        int top(){return 5*floors;}
        CivicPlan plan(){return HOMES.computeIfAbsent(this,k->new CivicPlan(b->
            TownFrame.build(b.facade(0,0,0,k.front()),k),k.climb()));}
    }

    record Shop(int r,int d,Trade trade,Direction front){
        CivicPlan plan(){return SHOPS.computeIfAbsent(this,k->new CivicPlan(b->
            StreetTrade.build(b.facade(0,0,0,k.front()),k)));}
    }

    private static final Map<House,CivicPlan> HOMES=new ConcurrentHashMap<>();
    private static final Map<Shop,CivicPlan> SHOPS=new ConcurrentHashMap<>();
    private static final DyeColor[] COVERS={DyeColor.RED,DyeColor.BLUE,DyeColor.YELLOW,
        DyeColor.PURPLE,DyeColor.CYAN,DyeColor.GREEN,DyeColor.ORANGE};

    static void place(OathholdCanvas c,int cx,int y,int cz,House home,Trade trade,int seed){
        int reach=Math.max(home.r+2,home.d+3);
        if(!c.intersects(cx-reach,cz-reach,cx+reach,cz+reach))return;
        home.plan().place(c,cx,y,cz);
        new Shop(home.r,home.d,trade,home.front).plan().place(c,cx,y,cz);
        int px=home.pillowX(),pz=home.pillowZ();
        for(int i=1;i<home.floors;i++){
            c.bed(cx+home.dx(px,pz),y+5*i+1,cz+home.dz(px,pz),
                COVERS[Math.floorMod(seed+i,COVERS.length)],home.front.getCounterClockWise());
        }
        if(home.loft() || home.r>=7 && (seed&3)==0){
            int a=home.r-2,b=2-home.d;
            c.chest(cx+home.dx(a,b),y+1,cz+home.dz(a,b),home.front,
                home.theme==Theme.SCHOLARS_NE?OathholdSites.LOOT_ARCANUM:OathholdSites.LOOT_MARKET,seed*17L);
        }
    }

    public static void build(OathholdCanvas c,int x0,int z0,int x1,int z1,int stories,
            Block roofStair,Block roofSlab,boolean copperAccent,Theme theme,boolean spawnResident,int seed){
        build(c,0,x0,z0,x1,z1,stories,roofStair,roofSlab,copperAccent,theme,spawnResident,seed);
    }

    public static void build(OathholdCanvas c,int baseY,int x0,int z0,int x1,int z1,int stories,
            Block roofStair,Block roofSlab,boolean copperAccent,Theme theme,boolean spawnResident,int seed){
        if(!c.intersects(x0-3,z0-3,x1+3,z1+3))return;
        Roof roof=copperAccent?Roof.BOW:roofStair==DEEPSLATE_TILE_STAIRS?Roof.STEPPED:
            (seed&1)==0?Roof.GABLE:Roof.CROSS;
        var home=new House((x1-x0)/2,(z1-z0)/2,stories,theme,roof,SOUTH);
        place(c,x0+home.r,baseY,z0+home.d,home,seed==777?Trade.CURIO:Trade.neighborhood(theme,seed),seed);
    }
}
