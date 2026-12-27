package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import java.util.List;
import dev.wildercord.world.dungeons.Stonework;
import dev.wildercord.world.sites.oathhold.ReturningGardens.Dye;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** Both banks, including the unclaimed space between two neighbouring
 * reaches. Positive v faces away from the river, u crosses the alley.
 * Keep a five-wide road under each row of upstairs washing. */
public record WashLane(int id,GardenStreet district,int index,int bank,Craft craft,int hand,int motif){
    public enum Craft {
        RUG("Carpet beater"), ROSE("Flower stringer"), RYE("Bread seller"), SOAP("Soap maker"),
        SCREEN("Block printer"), SAIL("Net mender"), CITRUS("Preserve maker"), LAMP("Shade maker");
        public final String trade;
        Craft(String trade){this.trade=trade;}
    }
    public static final List<WashLane> ALL=map();
    private static List<WashLane> map(){
        var list=new ArrayList<WashLane>();
        var work=Craft.values();
        for(var a:GardenStreet.ALL)for(int j=0;j<2*a.length()-1;j++)for(int b:SIDES){
            int h=OathholdOrigin.hash(a.ordinal()*27+b,671,j*24);
            int k=floorMod(5*(j-house(a))+(b<0?3:0)+(switch(a){
                case LILAC->Craft.RUG;
                case APRICOT->Craft.CITRUS;
                case CINDER->Craft.LAMP;
                case STONE->Craft.SOAP;
                case ASTER->Craft.SCREEN;
                case KESTREL->Craft.RYE;
                case POOL->Craft.SAIL;
                case MINT->Craft.ROSE;
            }).ordinal(),8);
            list.add(new WashLane(list.size(),a,j,b,work[k],(h%2)*2-1,h/2));
        }
        return List.copyOf(list);
    }
    public int turn(){return (district.side+(bank<0?2:0))%4;}
    public Direction facing(){return FACES[turn()];}
    public int station(){return district.sign*(district.first()+24*index);}
    public int x(){
        return switch(district.side){
            case 0->station();case 1->-630-bank*27;case 2->-station();default->630+bank*27;
        };
    }
    public int z(){
        return switch(district.side){
            case 0->630+bank*27;case 1->station();case 2->-630-bank*27;default->-station();
        };
    }
    public BlockPos local(int u,int y,int v){
        var f=facing();
        return new BlockPos(x()+u*f.getStepZ()+v*f.getStepX(),y,z()+v*f.getStepZ()-u*f.getStepX());
    }
    public boolean cat(){return bank==1 && index==house(district);}
    private static int house(GardenStreet district){
        return switch(district){
            case LILAC->5;case APRICOT->12;case STONE->9;case CINDER->3;
            case ASTER->14;case KESTREL->7;case POOL->5;case MINT->8;
        };
    }
    public static final List<WashLane> HOMES=ALL.stream().filter(WashLane::cat).toList();
    public WashLane home(){return HOMES.get(district.ordinal());}
    public BlockPos bowl(){return local(hand*3,1,4);}
    public BlockPos marker(){return local(-3,6,4);}
    public int primary(){return (index%3==2?district.heart:district.petal);}
    public int contrast(){return index%3==2?district.petal:district.heart;}

    private static class Plans {
        static final List<CivicPlan> ROWS=ALL.stream().map(a->new CivicPlan(
            p->a.fronts(p.facade(0,0,0,a.facing()),ReturningGardens.dye(a.district)),true)).toList();
    }
    CivicPlan plan(){return Plans.ROWS.get(id);}
    static void place(OathholdCanvas c){
        if(!c.intersects(-667,-667,667,667) || c.clipMinLx()>-594 && c.clipMaxLx()<594 &&
                c.clipMinLz()>-594 && c.clipMaxLz()<594)return;
        for(var a:ALL){
            int x=a.x(),z=a.z();
            if(c.intersects(x-9,z-9,x+9,z+9))a.plan().place(c,x,0,z);
        }
    }

    private void fronts(Stonework p,Dye d){
        int k=motif%4;
        // Three knots of colour carry right through the alley. Heavy
        // cargo crosses on durable stone bands, never over a carpet.
        for(int v=-9;v<=9;v++)for(int u=-4;u<=4;u++){
            int x=abs(u),y=abs(v),q=abs(floorMod(v+3,6)-3);
            int m=switch(k){
                case 0->x+q;case 1->max(x,q);case 2->abs(q-x);default->abs(floorMod(v+hand*u+3,6)-3);
            };
            Block tile=x>=3?(x==4?d.trim():v%4==0?BRASS:d.plank()):
                y==9?x==0?LIT:MID:m==0?d.tile():m==1?d.wall():m==2 && y<8?PALE:(v+2*u+motif)%5==0?BOND:MID;
            p.put(u,0,v,tile);
        }
        for(int h:SIDES){
            boolean stall=h==hand;
            int a=h*4,b=h*3;
            for(int v:new int[]{-6,6}){
                p.post(a,1,v,5,d.wood());
                p.put(a,1,v,d.trim());
                p.put(a,5,v,BRASS);
                if((v>0)==stall){
                    p.put(b,1,v,CHISELED_TUFF_BRICKS);
                    p.leaf(b,2,v,d.leaf());
                    p.put(b,3,v,LANTERN);
                }else{
                    p.corbel(b,1,v,d.stair(),h>0?EAST:WEST);
                    p.put(b,2,v,POTTED_AZALEA);
                }
                int sign=v>0?1:-1;
                p.put(a,6,v,d.trim());
                p.put(a,7,v,BRASS);
                p.put(a,8,v,SEA_LANTERN);
                p.leaf(a,8,v+sign,d.shade());
                p.leaf(a,7,v+sign,d.leaf());
                p.leaf(a,9,v,d.shade());
                p.leaf(b,9,v,d.leaf());
                if((motif+h)%3==0)p.leaf(b,8,v+sign,d.shade());
            }
            // A flower shelf below the first-floor windows. Keep the
            // original side glazing behind and its wooden mullions.
            for(int v=-5;v<=5;v++){
                p.put(a,5,v,d.plank());
                if(abs(v)<3 || abs(v)==5){
                    p.put(a,6,v,abs(v)%2==0?d.trim():d.plank());
                    p.leaf(a,7,v,(v+motif)%3==0?d.shade():d.leaf());
                    if((v+k)%3==0)p.leaf(b,7,v,d.shade());
                }
            }
            // Two pairs of projecting spars carry the running line.
            for(int v:new int[]{-4,4}){
                p.put(a,6,v,STRIPPED_SPRUCE_WOOD);
                p.put(b,6,v,COPPER);
                p.put(b,7,v,BRASS);
                p.corbel(b,5,v,SPRUCE_STAIRS,h==1?EAST:WEST);
                if(v<0)p.lamp(b,4,v,1,k==3);
            }
            // Leave a worktop next to each stop, one for incoming
            // parcels and one for the return bundle.
            p.put(b,1,4,stall && cat()?GLAZED_TERRACOTTA.yellow():BARREL);
            p.put(b,0,4,stall && cat()?GOLD_BLOCK:d.trim());
            p.put(b,1,-4,stall?workbench():d.plank());
            p.put(b,2,-4,stall?goods(d):LANTERN);
            p.put(b,1,-3,d.plank());
            p.put(b,1,-2,stall?d.wall():d.trim());
            p.put(b,1,2,stall?d.trim():d.wall());
            p.put(b,1,3,d.plank());
            p.put(a,1,4,d.plank());
            p.put(a,2,4,d.glass());
            p.put(a,3,4,LIT);
            p.put(a,1,-4,d.plank());
            p.put(a,2,-4,BOOKSHELF);
            p.put(a,3,-4,stall?goods(d):d.glass());
            // The bench by the old canal market becomes the bench
            // behind the counter, visible from the five clear lanes.
            for(int v=-1;v<=1;v++){
                p.stair(b,1,v,stall?d.stair():SPRUCE_STAIRS,h>0?EAST:WEST);
            }
            if(stall){
                for(int v=-3;v<=3;v++){
                    p.put(a,4,v,v%2==0?d.silk():WOOL.white());
                    p.put(b,4,v,v%2==0?d.silk():d.wall());
                    if(abs(v)==3)p.put(b,3,v,d.trim());
                }
            }else{
                for(int v=-3;v<=3;v++)if(abs(v)>0){
                    p.leaf(a,4,v,abs(v)==1?d.shade():d.leaf());
                    if(abs(v)==1 || k==1)p.leaf(b,4,v,d.shade());
                }
                p.lamp(b,4,0,1,false);
            }
        }
        lintel(p,d);
    }

    /** Facing out, the upper storey marks the trade with a different
     * construction. Keep the sill of the drying line visible below. */
    private void lintel(Stonework p,Dye d){
        int h=hand;
        for(int s:SIDES){
            var a=p.facade(4*s,0,7,SOUTH);
            a.put(0,6,0,STRIPPED_DARK_OAK_WOOD);
            a.put(-s,6,0,d.trim());
            a.put(-s,7,0,GOLD);
            if(s==h)a.corbel(0,5,0,SPRUCE_STAIRS,NORTH);
            else{
                a.put(-s,5,0,d.glass());
                a.put(-s,4,0,LIT);
                a.put(-s,3,0,d.trim());
            }
        }
        switch(craft){
            case ROSE, CITRUS -> {
                // Branches above the market baskets. Apricots bear
                // oranges all the way to the end of the arch.
                boolean fruit=craft==Craft.CITRUS;
                for(int u=-4;u<=4;u++){
                    int peak=abs(u)<2?9:abs(u)<3?8:7;
                    p.put(u,peak,7,d.wood());
                    p.leaf(u,peak+1,7,fruit?AZALEA_LEAVES:d.shade());
                    p.leaf(u,peak,8,fruit?OAK_LEAVES:d.leaf());
                    if((u+motif)%2==0){
                        p.leaf(u,peak+1,8,d.shade());
                        if(fruit)p.put(u,peak-1,8,SHROOMLIGHT);
                        else p.leaf(u,peak-1,8,FLOWERING_AZALEA_LEAVES);
                    }
                    if(abs(u)==2)p.lamp(u,peak-1,7,1,false);
                }
            }
            case SCREEN -> {
                // A folded line of white paper, one red seal.
                for(int u=-4;u<=4;u++){
                    int y=7+(u+4)%2;
                    p.put(u,y,7,DARK_OAK_LOG);
                    p.post(u,y-1,8,y,SMOOTH_QUARTZ);
                    p.put(u,y,8,u==0?LIT:d.tile());
                    if(u==0)p.put(u,y-1,8,RED_NETHER_BRICKS);
                }
                p.put(0,9,7,GOLD);
            }
            case SAIL -> {
                for(int s:SIDES){
                    p.rib(4*s,6,7,0,10,7,STRIPPED_SPRUCE_LOG);
                    p.rib(4*s,7,7,0,11,7,d.wood());
                    p.rib(4*s,8,7,s,11,7,STRIPPED_BIRCH_WOOD);
                    p.put(3*s,9,7,d.trim());
                    p.lamp(2*s,7,7,2,false);
                    p.post(s,8,7,9,s==h?WOOL.white():d.silk());
                }
                p.put(0,11,7,GOLD);
                p.put(0,12,7,END_ROD);
            }
            case RUG -> {
                for(int s:SIDES){
                    int z=7;
                    p.across(-4,9,z,4,d.wood());
                    for(int x=2;x<=4;x++){
                        p.post(x*s,7,z,8,d.silk());
                        p.put(x*s,6,z,COPPER_ROSE);
                        p.put(x*s,7,z,x==3?GOLD:d.trim());
                    }
                    p.put(3*s,8,z,d.trim());
                    p.put(3*s,10,z,LANTERN);
                }
            }
            case LAMP -> {
                for(int j=0;j<3;j++)for(int s:SIDES){
                    int x=s*(3-j),y=9+j;
                    p.post(x,7+j,7,y,d.wood());
                    p.put(x,y,8,MINT);
                    p.post(x,y-3,8,y-1,IRON_CHAIN);
                    p.put(x,y-3,8,s==h?d.fruit():LIT);
                }
                p.put(0,11,7,GOLD);
                p.put(0,10,7,PEARL);
            }
            case SOAP -> {
                for(int s:SIDES){
                    int x=s*4;
                    p.post(x,7,7,11,d.glass());
                    p.put(x,8,7,SEA_LANTERN);
                    p.put(x,12,7,d.trim());
                    p.put(x,13,7,END_ROD);
                    p.post(x-s,7,7,8,PEARL);
                    p.put(x-s,9,7,GOLD);
                    p.put(x-2*s,7,7,d.glass());
                }
            }
            case RYE -> {
                // Oast hood with a little pair of chimneys.
                for(int s:SIDES){
                    p.post(4*s,6,7,11,BRICKS);
                    p.put(4*s,12,7,BRICK_WALL);
                    p.put(4*s,13,7,BRICKS);
                    p.rib(s*3,7,7,0,9,7,STRIPPED_DARK_OAK_LOG);
                    p.rib(s*3,8,7,0,10,7,COPPER_ROSE);
                    p.rib(s*3,8,8,0,10,8,COPPER);
                }
                p.lamp(0,8,7,2,false);
            }
        }
    }
    private Block workbench(){
        return switch(craft){
            case RUG,SAIL->LOOM;case SCREEN->CARTOGRAPHY_TABLE;case LAMP->SMITHING_TABLE;
            case ROSE,CITRUS->BARREL;case SOAP->CHISELED_QUARTZ_BLOCK;case RYE->HAY_BLOCK;
        };
    }
    private Block goods(Dye d){
        return switch(craft){
            case RUG->d.silk();case ROSE->POTTED_FLOWERING_AZALEA;
            case RYE->HAY_BLOCK;case SOAP->CALCITE;case SCREEN->BOOKSHELF;
            case SAIL->d.tile();case CITRUS->PUMPKIN;case LAMP->d.fruit();
        };
    }
}
