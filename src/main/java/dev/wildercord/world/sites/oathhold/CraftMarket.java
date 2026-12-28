package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** Two public work benches face the road. Visitors can walk in from
 * any curb and between them without crossing a craftsman's station.
 * All heights are relative to the raised stone island. */
final class CraftMarket {
    private CraftMarket(){}
    static final Block BEAM=STRIPPED_DARK_OAK_LOG, PLANK=STRIPPED_SPRUCE_WOOD;
    private static final Map<GuildSquare,CivicPlan> PLANS=new ConcurrentHashMap<>();
    static CivicPlan plan(GuildSquare square){
        return PLANS.computeIfAbsent(square,g->new CivicPlan(p->build(p,g),true));
    }
    record Dye(Block deep,Block light,Block roof,Block edge,Block leaf,Block pot){}
    private static final Dye[] TINT={
        new Dye(WOOL.red(),WOOL.orange(),DEEPSLATE_BRICKS,COPPER,AZALEA_LEAVES,POTTED_POPPY),
        new Dye(WOOL.blue(),WOOL.lightBlue(),TEAL,WHITE,CHERRY_LEAVES,POTTED_BLUE_ORCHID),
        new Dye(WOOL.magenta(),WOOL.pink(),BRICKS,BOND,FLOWERING_AZALEA_LEAVES,POTTED_PINK_TULIP),
        new Dye(WOOL.cyan(),WOOL.yellow(),DARK_PRISMARINE,MINT,OAK_LEAVES,POTTED_FERN),
        new Dye(WOOL.purple(),WOOL.magenta(),NIGHT,COPPER_ROSE,CHERRY_LEAVES,POTTED_ALLIUM),
        new Dye(WOOL.brown(),WOOL.yellow(),MUD_BRICKS,BRASS,OAK_LEAVES,POTTED_DANDELION),
        new Dye(WOOL.green(),WOOL.lime(),MINT,TEAL,FLOWERING_AZALEA_LEAVES,POTTED_LILY_OF_THE_VALLEY),
        new Dye(WOOL.red(),WOOL.white(),POLISHED_BLACKSTONE_BRICKS,BRASS,AZALEA_LEAVES,POTTED_WHITE_TULIP)
    };

    static void build(Stonework p,GuildSquare square){
        int n=square.trim(),job=square.trade().ordinal();
        var dye=TINT[(n*3+job)%TINT.length];
        var area=WardStreets.theme(WardPlan.at(square.x()-20,square.z()-20));
        paving(p,square,dye);
        for(int s:SIDES)for(int t:SIDES){
            var booth=p.facade(s*14,0,t*13,t>0?NORTH:SOUTH);
            int kind=(n+(s>0?1:0)+(t>0?2:0))%4;
            switch(kind){
                case 0 -> DistrictSquare.kiosk(booth,area,(job&1)==0);
                case 1 -> garden(booth,dye,n);
                case 2 -> food(booth,dye,n);
                case 3 -> cloth(booth,dye,square.quarter(),n);
            }
        }
        for(int corner=0;corner<4;corner++)SideKitchen.build(p,square,corner);
        for(int s:SIDES){
            var front=p.facade(0,0,0,s>0?SOUTH:NORTH);
            counter(front,dye,square,n,s);
            var side=p.facade(16*s,0,0,s>0?EAST:WEST);
            if((s<0)==((n&1)==0))well(side,dye);
            else bench(side,dye);
        }
        switch(square.trade()){
            case DROP -> DistrictSquare.stamp(p,n%3);
            case ORBIT -> DistrictSquare.sky(p,n%3);
            case SILK -> DistrictSquare.silks(p,n%3);
            case KEEL -> DistrictSquare.model(p,n%3);
            default -> {
                switch(square.quarter()){
                    case 0 -> ForgeYards.build(p,square,dye);
                    case 1 -> ScholarYards.build(p,square,dye);
                    case 2 -> SilkYards.build(p,square,dye);
                    case 3 -> TideYards.build(p,square,dye);
                }
            }
        }
    }

    private static void paving(Stonework p,GuildSquare court,Dye d){
        int n=court.trim();
        for(int u=-20;u<=20;u++)for(int v=-20;v<=20;v++){
            int x=abs(u),z=abs(v),r=max(x,z),b=min(x,z);
            int arc=switch(n%4){
                case 0 -> x+z;
                case 1 -> r+(b+1)/2;
                case 2 -> (int)round(hypot(x,z));
                default -> r;
            };
            var mat=arc==13 || arc==16?d.edge:arc==14 || arc==15?PALE:
                b==3?LOW:b<=2?MUD_BRICKS:arc<=12?MID:ASHLAR;
            if(r==20)mat=b<3?d.edge:LOW;
            if(b<=8 && (x==6 && z>=9 || z==6 && x>=10))mat=BOND;
            if(b<4 && r==11)mat=BRASS;
            if(b==3 && r%5==0 || b==6 && r==20)mat=LIT;
            if(x==0 && z<13 || z==0 && x<12)mat=r%3==0?d.edge:CHISELED_STONE_BRICKS;
            p.put(u,0,v,mat);
        }
    }

    private static void counter(Stonework a,Dye d,GuildSquare square,int n,int s){
        boolean covered=(s<0)==((n&1)==0);
        for(int t:SIDES){
            a.post(t*7,1,17,8,BEAM);
            a.post(t*7,1,17,2,LOW);
            a.put(t*7,6,17,d.edge);
            a.put(t*7,9,17,GOLD);
            a.put(t*7,10,17,LANTERN);
            a.rib(t*7,5,17,t*5,7,17,PLANK);
            a.box(t*7-1,1,19,t*7+1,1,19,PLANK);
            a.put(t*7,2,19,d.pot);
            a.put(t*6,2,19,LANTERN);
            a.put(t*6,1,16,BARREL);
            a.put(t*6,2,16,t>0?d.pot:SOUL_LANTERN);
            a.across(t*5-1,0,17,t*5+1,BOND);
        }
        if(covered){
            a.across(-6,7,17,6,BEAM);
            for(int x=-7;x<=7;x++){
                int y=8+(7-abs(x))/3;
                Block cloth=abs(x)%3==1?WOOL.white():abs(x)%3==2?d.deep:d.light;
                a.along(x,y,16,19,cloth);
                if(x%3==0)a.along(x,y-1,16,19,PLANK);
                a.post(x,y-1,19,y,cloth);
                if(abs(x)%3==1)a.put(x,y-2,19,GOLD);
            }
            for(int t:SIDES)a.lamp(t*4,6,17,2,false);
        }else{
            for(int x=-6;x<=6;x++){
                int y=6+abs(x)*abs(x)/13;
                a.post(x,y,17,6+(abs(x)+1)*(abs(x)+1)/13,DARK_OAK_FENCE);
                if(x%2==0){
                    a.put(x,y-1,17,x%4==0?d.deep:d.light);
                    a.put(x,y-2,17,x%4==0?LIT:d.edge);
                }
            }
        }
        // Copper, quartz and sea stone are visible from both sides.
        for(int i=-1;i<=1;i++){
            int x=3*i;
            a.put(x,0,17,LIT);
            a.put(x,1,17,i<0?COPPER:i==0?CHISELED_QUARTZ_BLOCK:TEAL);
            a.put(x,0,18,i<0?COPPER:i==0?BOND:TEAL);
            a.put(x,0,16,i<0?COPPER:i==0?BOND:TEAL);
        }
        for(int j=1;j<=2;j++)for(int t:SIDES)a.put(j*t,1,17,PLANK);
        a.put(-5,1,17,workbench(square));
    }

    static Block workbench(GuildSquare s){
        return switch(s.trade()){
            case DROP,WYRM,ENGINE -> BLAST_FURNACE;
            case WATCH,HELM,KEYS -> SMITHING_TABLE;
            case DIRIGIBLE,SILK,CARPET,FAN,NET -> LOOM;
            case LANTERN,TONIC,BLOOM -> CAULDRON;
            case SUMS,OWL,QUILL,ORBIT -> BOOKSHELF;
            case LENS,MOON,LIGHT,WAVE -> CARTOGRAPHY_TABLE;
            case CITRON,NOODLES,SWEETS,LOBSTER -> SMOKER;
            case TIGER,HARP,KEEL,HELM_WHEEL -> CRAFTING_TABLE;
            case WHALE,MILL -> BARREL;
        };
    }

    private static void garden(Stonework p,Dye d,int n){
        p.box(-4,0,-5,4,0,4,GRASS_BLOCK);
        for(int s:SIDES){
            p.along(4*s,1,-5,4,BOND);
            p.across(-4,1,-5,4,BOND);
            for(int i=-4;i<=3;i++)p.leaf(4*s,2,i,d.leaf);
            p.put(s*4,2,4,LANTERN);
            for(int i=0;i<3;i++)p.stair(s*(1+i),1,3,SPRUCE_STAIRS,NORTH);
        }
        int h=6+n%3;
        p.post(0,1,-1,h,OAK_LOG);
        for(int s:SIDES)p.rib(0,h-3,-1,s*2,h,-2+s,OAK_LOG);
        for(int x=-4;x<=4;x++)for(int z=-4;z<=4;z++){
            int r=x*x+z*z;
            if(r>19)continue;
            int y=h+(abs(x*2-z+n)%3==1?0:-1);
            for(;y<=h+3-r/5;y++)
                p.leaf(x,y,z-1,(x+z+y)%7==0?FLOWERING_AZALEA_LEAVES:d.leaf);
            if(r==9 && z>=0)p.put(x,h-2,z-1,LIT);
        }
        p.put(0,1,3,PLANK);
        p.put(0,2,3,d.pot);
    }

    private static void food(Stonework p,Dye d,int n){
        p.box(-4,0,-4,4,0,4,BIRCH_PLANKS);
        p.box(-2,1,-3,2,4,-1,BRICKS);
        p.box(-1,2,-1,1,3,-1,LOW);
        p.put(0,2,-1,SMOKER);
        p.put(0,3,-1,LIT);
        p.box(-1,5,-3,1,6,-2,MUD_BRICKS);
        p.post(0,7,-3,10+n%3,BRICKS);
        p.put(0,11+n%3,-3,CAMPFIRE);
        p.across(-3,1,2,3,PLANK);
        p.put(0,2,2,CAKE);
        for(int s:SIDES){
            p.post(s*3,1,2,5,BEAM);
            p.post(s*3,1,-1,6,BEAM);
            p.put(s*3,2,2,d.edge);
            p.put(s*2,2,2,s>0?POTTED_RED_MUSHROOM:LANTERN);
            p.put(s*4,1,-2,BARREL);
            p.put(s*4,2,-2,s>0?PUMPKIN:MELON);
            for(int i=0;i<=2;i++)p.stair(s*(i+1),1,4,SPRUCE_STAIRS,SOUTH);
        }
        for(int x=-4;x<=4;x++){
            Block cloth=x%3==0?WOOL.white():x%2==0?d.deep:d.light;
            p.along(x,6,-1,1,cloth);
            p.along(x,5,2,3,cloth);
            if(x%2==0)p.put(x,4,3,cloth);
        }
        p.across(-3,5,1,3,PLANK);
        p.lamp(0,4,1,1,false);
    }

    private static void cloth(Stonework p,Dye d,int q,int n){
        p.box(-4,0,-4,4,0,4,SPRUCE_PLANKS);
        for(int t:SIDES)for(int s:SIDES){
            p.post(t*3,1,s*3,6,BEAM);
            p.put(t*3,2,s*3,d.edge);
            p.put(t*3,7,s*3,GOLD);
            p.across(-3,6,t*3,3,BEAM);
            p.along(t*3,6,-3,3,BEAM);
        }
        p.across(-3,1,3,3,PLANK);
        p.put(-2,2,3,d.pot);
        p.put(2,2,3,LANTERN);
        for(int i=-2;i<=2;i++){
            int y=3+floorMod(n+i,3);
            p.post(i,1,-3,y,switch(q){
                case 0 -> i%2==0?RAW_COPPER_BLOCK:RAW_IRON_BLOCK;
                case 1 -> BOOKSHELF;
                case 2 -> i%2==0?d.deep:d.light;
                default -> BARREL;
            });
            p.put(i,y+1,-3,i%2==0?d.edge:LIT);
        }
        for(int x=-4;x<=4;x++)for(int z=-4;z<=4;z++){
            int k=4-max(abs(x),abs(z));
            p.put(x,6+k,z,abs(x)==abs(z)?d.edge:(x+z)%2==0?d.deep:d.light);
            if(k==0 && (x+z)%2==0)p.put(x,5,z,d.light);
        }
        p.put(0,11,0,GOLD);
        p.post(0,12,0,13,DARK_OAK_FENCE);
        p.across(1,13,0,3,d.deep);
        p.across(1,12,0,2,d.light);
        p.put(0,2,3,q==1?LECTERN:q==3?WET_SPONGE:q==2?d.deep:GRINDSTONE);
    }

    private static void well(Stonework p,Dye d){
        base(p,0,1,0,3,2,1,d.edge);
        base(p,0,1,0,2,1,1,WATER);
        p.put(0,0,0,SEA_LANTERN);
        for(int s:SIDES){
            p.post(s*3,2,0,5,BEAM);
            p.rib(s*3,4,0,s,6,0,PLANK);
            p.put(s*3,2,1,LANTERN);
        }
        p.across(-3,6,0,3,PLANK);
        p.lamp(0,5,0,2,true);
        for(int z=-2;z<=2;z++)p.across(-4,8-abs(z),z,4,z==0?d.edge:d.roof);
    }

    private static void bench(Stonework p,Dye d){
        for(int s:SIDES){
            for(int x=1;x<=4;x++)p.stair(x*s,1,0,DARK_OAK_STAIRS,SOUTH);
            p.put(5*s,1,0,PLANK);
            p.put(5*s,2,0,LANTERN);
            p.post(4*s,1,2,5,BEAM);
        }
        p.across(-4,5,2,4,BEAM);
        for(int x=-4;x<=4;x++){
            p.leaf(x,6,2,d.leaf);
            p.leaf(x,6,1,d.leaf);
            if(x%3==0)p.leaf(x,5,3,FLOWERING_AZALEA_LEAVES);
        }
        p.put(0,1,0,PLANK);
        p.put(0,2,0,d.pot);
    }
}
