package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.world.level.block.Block;

import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.GuildLane.*;

/** Poles bearing the crests, lamps and scaffolds for the stall roofs.
 * The two work paths run the entire length of the passage at b = +/-2.
 * No new masonry touches the shop steps or crosses the public road. */
final class TradeWalk {
    private TradeWalk(){}
    static final Block HOOK=CHISELED_COPPER.waxed().oxidized(),
        KEY=CHISELED_COPPER.waxed().exposed(),PLATE=CHISELED_COPPER.waxed().unaffected();
    static final List<CivicPlan> PLANS=ALL.stream().map(l->new CivicPlan(p->build(p,l),true)).toList();

    static void place(OathholdCanvas c){
        for(var plan:PLANS)plan.place(c);
    }
    static Block cloth(GuildLane l,int i){
        boolean pale=(l.trade(i)&2)!=0;
        return switch(l.road()){
            case 0->pale?WOOL.pink():WOOL.red();
            case 1->pale?WOOL.brown():WOOL.red();
            case 2->pale?WOOL.purple():WOOL.cyan();
            default->pale?WOOL.lightBlue():WOOL.cyan();
        };
    }
    private static void build(Stonework p,GuildLane l){
        int r=l.road();
        var wood=switch(r){
            case 0 -> QUARTZ_PILLAR;
            case 1 -> POLISHED_BLACKSTONE;
            case 2 -> STRIPPED_SPRUCE_LOG;
            default -> STRIPPED_DARK_OAK_LOG;
        };
        var floor=switch(r){
            case 0 -> BRICKS;
            case 1 -> DEEPSLATE_TILES;
            case 2 -> MUD_BRICKS;
            default -> TUFF_BRICKS;
        };
        var edge=r==1?POLISHED_BLACKSTONE_BRICKS:r==3?TEAL:POLISHED_DIORITE;
        for(int a=FIRST;a<=LAST;a++){
            int m=(a-FIRST)%4;
            for(int b=-3;b<=3;b++){
                if(Math.abs(b)==3){
                    p.put(l.x(a,b),0,l.z(a,b),LOW);
                    continue;
                }
                boolean rim=Math.abs(b)==2;
                var stone=b==0 && m==0?LIT:
                    rim?(m==0?KEY:edge):
                    m==0?DEEPSLATE_BRICKS:b==0?floor:(m==2?floor:POLISHED_TUFF);
                p.put(l.x(a,b),0,l.z(a,b),stone);
            }
        }
        for(int post=0;post<4;post++){
            int a=upright(post);
            int h=post==1 || post==2?l.light():7;
            for(int b:new int[]{-3,3}){
                int x=l.x(a,b),z=l.z(a,b);
                p.put(x,1,z,LOW);
                p.put(x,2,z,r==2?MINT:COPPER_ROSE);
                p.post(x,3,z,h-2,wood);
                p.put(x,4,z,LIT);
                p.put(x,5,z,r==3?TEAL:r==0?SKY:COPPER);
                p.put(x,h-1,z,PLATE);
                p.put(x,h,z,HOOK);
                p.put(x,h+1,z,LIT);
                p.put(x,h+2,z,wood);
                slab(p,x,h+3,z,r==1?DEEPSLATE_TILE_SLAB:SMOOTH_QUARTZ_SLAB);
            }
        }
        for(int i=0;i<4;i++){
            int side=side(i),b=side*3;
            for(int j=-2;j<=2;j++){
                int a=bench(i)+j,x=l.x(a,b),z=l.z(a,b);
                boolean end=Math.abs(j)==2;
                if(end){
                    p.put(x,1,z,r==1?NIGHT:r==0?BOND:SPRUCE_PLANKS);
                    p.post(x,2,z,4,r==0?BIRCH_FENCE:DARK_OAK_FENCE);
                }else{
                    p.put(x,1,z,j==0?HOOK:j<0?PLATE:LIT);
                }
                var awning=(j&1)==0?cloth(l,i):r==1?WOOL.black():WOOL.white();
                p.put(x,5,z,awning);
                p.put(l.x(a,side*2),5,l.z(a,side*2),awning);
                p.put(l.x(a,side*2),4,l.z(a,side*2),awning);
            }
            int a=i<2?13:39;
            int x=l.x(a,b),z=l.z(a,b);
            p.put(x,1,z,KEY);
            if(r==1)p.put(x,2,z,POLISHED_BLACKSTONE);
            else p.leaf(x,2,z,FLOWERING_AZALEA_LEAVES);
        }
    }
}
