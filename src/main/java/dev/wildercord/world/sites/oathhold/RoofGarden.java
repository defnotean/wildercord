package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.world.level.block.Block;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

/** The side window has an upstairs address too. One stall per landing.
 * Keep the stair, its return lane, the view towards the monument and a
 * 3 by 3 picnic space clear. A counter on the right at the foot of a
 * building can be on the left at the top when the street turns. */
public record RoofGarden(int x,int z,int turn,int side,int depth,Lane lane){
    private static final Block OAK=STRIPPED_OAK_LOG, WALNUT=STRIPPED_DARK_OAK_LOG;
    private static final Map<Integer,RoofGarden> SITES=roofs();
    private static final Map<RoofGarden,CivicPlan> PLANS=new java.util.concurrent.ConcurrentHashMap<>();
    private static int key(int x,int z){return x*2048+z;}
    private static Map<Integer,RoofGarden> roofs(){
        Map<Integer,RoofGarden> all=new LinkedHashMap<>();
        for(var fair:FairDay.values())for(var b:BalconyRow.around(fair)){
            var ward=WardPlan.at(Lane.center(b.x())-20,Lane.center(b.z())-20);
            for(var a:WardStreets.addresses(ward))if(a.x()==b.x() && a.z()==b.z()){
                int s=a.house().turn();
                int side=b.z()>=fair.z?s:-s;
                var r=new RoofGarden(b.x(),b.z(),s,side,a.house().d(),Lane.address(ward,a));
                all.put(key(r.x,r.z),r);
            }
        }
        return java.util.Collections.unmodifiableMap(all);
    }
    public static java.util.Collection<RoofGarden> all(){return SITES.values();}
    public static RoofGarden at(int x,int z){return SITES.get(key(x,z));}
    public static RoofGarden counter(int x,int z){
        for(var r:all())if(r.u()==x && r.v()==z)return r;
        return null;
    }
    public int u(){return x+4*turn;}
    public int v(){return z+3*side*turn;}
    public int base(){return 12;}
    CivicPlan plan(){return PLANS.computeIfAbsent(this,r->new CivicPlan(p->
        r.draw(p.facade(0,0,0,r.turn>0?SOUTH:NORTH)),true));}
    static void fit(OathholdCanvas c,WardStreets.Address a){
        if(!c.intersects(a.x()-7,a.z()-6,a.x()+7,a.z()+6))return;
        var roof=at(a.x(),a.z());
        if(roof!=null)roof.plan().place(c,a.x(),a.house().top()+1,a.z());
    }
    private void draw(Stonework p){
        var use=lane.trade();
        int kind=use.ordinal()%4;
        int cut=lane.cut();
        int w=use.ward();
        Block leg=w==1?QUARTZ_PILLAR:w==3?STRIPPED_WARPED_STEM:WALNUT;
        Block wood=w==2?MANGROVE_PLANKS:w==1?BIRCH_PLANKS:w==3?WARPED_PLANKS:SPRUCE_PLANKS;
        Block light=switch(use){
            case ANVILS,BAKERS,NETS -> WOOL.red();
            case COOPERS,SPICES,SALMON -> WOOL.orange();
            case LOCKS,DRAUGHTS,RUGS -> WOOL.purple();
            case HERBS,COPPERSMITHS,STEVEDORES -> WOOL.green();
            case SILKS,BOOKBINDERS -> WOOL.pink();
            default -> WOOL.cyan();
        };
        // The carpet is part of the floor. No loose rug lip on the stair.
        for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++){
            int a=abs(x),b=abs(z);
            int k=switch(kind){
                case 0->a+b;case 1->max(a,b);case 2->(a+b+w)%4;default->abs(a-b);
            };
            if(k==1 || k==3)p.put(x,0,z,k==1?light:(a+b)%2==0?BRASS:WHITE);
        }
        p.put(0,0,0,LIT);
        // The shaded workshop faces into the small court.
        var a=p.facade(4,0,side*3,WEST);
        for(int j:SIDES){
            a.post(j,1,-2,kind==1?3:4,leg);
            a.put(j,1,0,wood);
            a.put(j,1,-1,wood);
            a.put(j,2,-2,cut%2==0?GOLD:COPPER);
            a.put(j,2,0,j==1?LANTERN:w==2?POTTED_RED_TULIP:FLOWER_POT);
            if(kind==3 || w==1)a.post(j,1,1,3,w==1?DIORITE_WALL:DARK_OAK_FENCE);
        }
        a.put(0,1,-2,leg);
        a.put(0,1,-1,BRASS);
        a.put(0,1,0,CHISELED_TUFF_BRICKS);
        a.put(0,2,-2,LIT);
        if(kind==0 || kind==3){
            for(int j=-1;j<=1;j++){
                Block stripe=j==0?WOOL.white():light;
                a.along(j,4,-2,1,stripe);
                if(kind==3)a.along(j,5,-2,1,j==0?wood:stripe);
            }
            a.across(-1,5,1,1,wood);
        }else if(kind==1){
            a.across(-1,4,-2,1,wood);
            for(int j:SIDES)a.post(j,3,-2,4,wood);
            for(int j=-1;j<=1;j++)a.put(j,5,-2,j==0?light:leg);
        }else{
            a.across(-1,4,-2,1,wood);
            a.across(-1,5,-2,1,MINT);
            a.put(0,6,-2,GOLD);
            a.put(0,7,-2,LANTERN);
        }
        // Every trade gets a different piece of equipment or crop.
        switch(use){
            case ANVILS -> {
                a.put(-1,1,-1,ANVIL);
                a.put(1,1,-1,BLAST_FURNACE);
                a.post(1,2,-1,5,BRICKS);
                a.put(1,6,-1,BRICK_WALL);
            }
            case COOPERS -> {
                for(int j=-1;j<=1;j++)a.put(j,1,-2,BARREL);
                a.put(1,2,-1,BARREL);
                a.put(-1,2,0,CAULDRON);
            }
            case COPPERSMITHS -> {
                a.put(-1,2,-1,CAULDRON);
                a.put(1,1,-1,COPPER_ROSE);
                a.put(0,3,-2,TEAL);
            }
            case LOCKS -> {
                a.post(-1,2,-1,3,IRON_BARS);
                a.put(1,2,-1,SMITHING_TABLE);
                a.put(1,3,-1,IRON_BARS);
            }
            case BOOKBINDERS -> {
                a.box(-1,1,-2,1,3,-2,BOOKSHELF);
                a.put(1,1,-1,CHISELED_BOOKSHELF);
            }
            case HERBS -> {
                for(int j=-1;j<=1;j++){
                    a.post(j,2,-2,3,MOSS_BLOCK);
                    a.put(j,4,-2,j==0?POTTED_FERN:POTTED_CACTUS);
                }
                a.put(-1,2,-1,POTTED_BLUE_ORCHID);
            }
            case GLOBES -> {
                a.put(1,2,-1,CHISELED_QUARTZ_BLOCK);
                a.post(-1,2,-1,3,BRASS);
                a.put(-1,3,-1,AZURE);
                a.put(-1,4,-1,GOLD);
            }
            case DRAUGHTS -> {
                a.box(-1,1,-2,1,3,-2,QUARTZ_BRICKS);
                a.put(0,2,-2,GILDED_BLACKSTONE);
                a.put(1,1,-1,CARTOGRAPHY_TABLE);
            }
            case RUGS,SILKS -> {
                for(int j=-1;j<=1;j++)for(int y=1;y<=3;y++)
                    a.put(j,y,-2,(j+y)%3==0?light:j==0?BRASS:WOOL.white());
                a.put(-1,1,-1,LOOM);
                if(use==Lane.Use.SILKS)a.put(1,2,-1,WOOL.magenta());
            }
            case SPICES -> {
                a.put(-1,1,-2,BARREL);
                a.put(-1,2,-2,HONEYCOMB_BLOCK);
                a.put(1,1,-2,COMPOSTER);
                a.put(0,3,-2,SHROOMLIGHT);
                a.put(1,2,0,POTTED_CRIMSON_FUNGUS);
            }
            case BAKERS -> {
                a.box(-1,1,-2,1,3,-2,BRICKS);
                a.put(0,2,-2,SMOKER);
                a.put(1,2,0,CAKE);
                a.put(-1,2,0,CAKE);
                a.put(0,4,-2,BRICK_WALL);
            }
            case NETS,TACKLE -> {
                a.across(-1,3,-2,1,OAK);
                a.put(-1,2,-1,BARREL);
                a.put(1,2,-1,BARREL);
                if(use==Lane.Use.NETS)a.across(-1,3,-2,1,IRON_BARS);
                else a.put(0,2,-2,CHISELED_TUFF);
            }
            case SALMON -> {
                a.put(1,1,-2,SMOKER);
                a.post(1,2,-2,5,DARK);
                a.put(-1,1,-2,PACKED_ICE);
                a.put(-1,2,-2,WATERGLASS);
            }
            case STEVEDORES -> {
                a.box(-1,1,-2,1,1,-2,BARREL);
                a.put(0,2,-2,HAY_BLOCK);
                a.put(-1,1,-1,CRAFTING_TABLE);
            }
        }
        second(p,leg,wood,light,kind,cut,w);
    }

    private void second(Stonework p,Block leg,Block wood,Block light,int kind,int cut,int ward){
        Block seat=ward==0?SPRUCE_STAIRS:ward==1?BIRCH_STAIRS:ward==2?MANGROVE_STAIRS:WARPED_STAIRS;
        var color=switch(cut){
            case 0->PINK_TULIP;
            case 1->LILY_OF_THE_VALLEY;
            case 2->BLUE_ORCHID;
            default->ORANGE_TULIP;
        };
        int style=(kind+cut)%4;
        // The second corner faces the sun. Leave an unbroken lane for
        // the last stair on the west, and three steps around the center.
        int z=-side*3;
        if(style==0){
            for(int i=2;i<=5;i++){
                p.put(i,1,z,MOSS_BLOCK);
                p.put(i,2,z,i==3?ALLIUM:i%2==1?WHITE_TULIP:color);
            }
            p.put(6,1,z,wood);
            p.put(6,2,z,LANTERN);
            for(int i=3;i<=4;i++)p.stair(i,1,z-side,seat,side<0?SOUTH:NORTH);
        }else if(style==1){
            p.put(4,1,z,leg);
            p.put(4,2,z,ward==0?LANTERN:ward==1?POTTED_CORNFLOWER:ward==2?CAKE:POTTED_FERN);
            p.stair(3,1,z,seat,WEST);
            p.stair(5,1,z,seat,EAST);
            p.put(6,1,z,BARREL);
            p.put(6,2,z,FLOWER_POT);
        }else if(style==2){
            p.post(5,1,z,2,leg);
            p.put(5,3,z,persistentLeaves(ward==1?CHERRY_LEAVES:OAK_LEAVES));
            p.put(5,4,z,persistentLeaves(AZALEA_LEAVES));
            for(int i:SIDES){
                p.put(5+i,3,z,persistentLeaves(ward==1?CHERRY_LEAVES:FLOWERING_AZALEA_LEAVES));
                p.put(5,3,z+i,persistentLeaves(AZALEA_LEAVES));
                p.put(5+i,1,z,MOSS_BLOCK);
                p.put(5+i,2,z,color);
            }
            p.stair(3,1,z,seat,EAST);
        }else{
            p.box(4,1,z-1,5,1,z+1,wood);
            p.put(5,2,z,light);
            p.put(4,2,z,LANTERN);
            p.put(5,2,z+side,POTTED_DANDELION);
            p.stair(3,1,z,seat,WEST);
            p.stair(3,1,z+side,seat,WEST);
        }
        // A different treatment for the edge overlooking the square.
        // Low enough for the eye of a standing player.
        p.put(-3,1,0,wood);
        p.put(-3,2,0,style==1?POTTED_BLUE_ORCHID:style==3?LANTERN:style==0?POTTED_ORANGE_TULIP:CAKE);
        for(int s:SIDES){
            p.stair(-3,1,s,seat,s>0?SOUTH:NORTH);
            p.put(-7,1,s,MOSS_BLOCK);
            p.put(-7,2,s,s>0?WHITE_TULIP:color);
            for(int j=2;j<=5;j++)for(int t:SIDES){
                int u=j*t;
                p.put(u,1,s*depth,MOSS_BLOCK);
                p.put(u,2,s*depth,(j+cut)%4==0?WHITE_TULIP:j==4?POPPY:color);
                if((j+kind+t)%3==0){
                    p.put(u,0,s*(depth+1),persistentLeaves(ward==1 || ward==2?FLOWERING_AZALEA_LEAVES:OAK_LEAVES));
                    p.put(u,-1,s*(depth+1),persistentLeaves(AZALEA_LEAVES));
                }
            }
            if((cut+s+1)%3!=0){
                p.put(-3,1,s*depth,leg);
                p.put(-3,2,s*depth,cut==1?POTTED_BLUE_ORCHID:LANTERN);
            }
            int u=depth-1;
            if(justRight(s,kind)){
                p.stair(-2,1,s*u,seat,s>0?SOUTH:NORTH);
                p.stair(-1,1,s*u,seat,s>0?SOUTH:NORTH);
            }else{
                p.put(-2,1,s*u,wood);
                p.put(-2,2,s*u,style==0?LANTERN:style==2?POTTED_POPPY:POTTED_FERN);
            }
            if(cut%2!=0){
                p.put(-7,1,s*2,light);
                p.put(-7,1,s*3,wood);
                p.put(-7,2,s*3,LANTERN);
            }
        }
    }
    private boolean justRight(int s,int kind){return (kind%2==0)==(s==side);}
    private static net.minecraft.world.level.block.state.BlockState persistentLeaves(Block leaf){
        return leaf.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT,true);
    }
}
