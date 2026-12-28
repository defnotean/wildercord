package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.world.level.block.Block;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Between the red warehouse and the north face of the white hall.
 * Counters and seats occupy opposite kerbs. Neither touches the glass,
 * the warehouse stores or the landing on the hall steps. */
public final class EightLadles {
    private EightLadles(){}
    public static final int START=505,END=530,BAR=-33,BENCH=-29,ROAD=-31,COOK=513;
    static final Block SEAL=CHISELED_COPPER.waxed().oxidized(),
        PIN=CHISELED_COPPER.waxed().exposed(),BEAM=STRIPPED_DARK_OAK_LOG;
    static final CivicPlan KITCHEN=new CivicPlan(EightLadles::build,true);
    public static int line(int i){return switch(i){
        case 0->505;
        case 1->517;
        case 2->522;
        case 3->529;
        default->throw new IndexOutOfBoundsException(i);
    };}
    // Old plank wall on the outside of the fish market. Recess the
    // fixings into the wood instead of blocking the access path.
    public static final int VISTA=539;
    static final CivicPlan FRAME=new CivicPlan(p->{
        for(int z:new int[]{-37,-27}){
            p.put(VISTA,3,z,SEAL);
            p.put(VISTA,6,z,LIT);
        }
    },true);
    static void place(OathholdCanvas c){
        if(c.intersects(VISTA,-37,VISTA,-27))FRAME.place(c);
        if(!c.intersects(START,-34,END,BENCH))return;
        KITCHEN.place(c);
        c.lecternBook(517,2,-34,SOUTH,"Eight Ladles","June Quill",List.of(
            "On the first night we were open the steam froze against the wall. Nobody could see the sign. We sent a boy to call out at the bridge.",
            "He came back with a crew of eight, seven coins and an octopus in a bucket. That was how we got our name.",
            "We took him down to the canal after supper. For six mornings he came back with a teaspoon. On the seventh he brought a ladle.",
            "The crew made us a better sign. One arm each. On a wet night I can tell who made which arm by the way it moves."));
    }
    private static void build(Stonework p){
        for(int x=START;x<=END;x++){
            boolean bolt=(x-START)%5==0;
            for(int z=-34;z<=BENCH;z++){
                int w=Math.abs(z-ROAD);
                p.put(x,1,z,w>1?TUFF_BRICKS:w==0?(bolt?LIT:DEEPSLATE_BRICKS):
                    bolt?PIN:POLISHED_DEEPSLATE);
            }
        }
        // The back of the bar is one block wide. Both cooks can walk
        // out at the east end. Leave the public barrel at 518 accessible.
        for(int x=506;x<=512;x++){
            p.put(x,2,BAR,x==509?PIN:x==507?LIT:SPRUCE_PLANKS);
            p.put(x,5,-34,x==509?LIT:(x&1)==0?WOOL.cyan():WOOL.blue());
        }
        for(int x:new int[]{506,512}){
            p.post(x,3,BAR,4,DARK_OAK_FENCE);
            p.put(x,5,BAR,BEAM);
        }
        p.put(506,2,-34,SMOKER);
        p.put(506,3,-34,COPPER);
        p.put(506,4,-34,CUT_COPPER.waxed().exposed());
        p.post(506,6,-34,8,COPPER);
        p.put(506,9,-34,SEAL);
        for(int x=519;x<=522;x++){
            p.put(x,2,BAR,x==520?SEAL:x==522?LIT:SPRUCE_PLANKS);
            p.put(x,5,-34,x==520?LIT:WOOL.red());
            if(x==522)p.put(x,5,BAR,BEAM);
        }
        p.post(522,3,BAR,4,DARK_OAK_FENCE);
        p.put(525,2,-34,BARREL);
        p.put(526,2,-34,SPRUCE_PLANKS);
        p.put(527,2,-34,SEAL);
        p.put(528,2,-34,LIT);
        p.put(529,2,-34,BARREL);
        p.put(527,3,-34,BARREL);
        for(int x:new int[]{508,509,510,516,517,518,519})
            p.put(x,2,BENCH,DARK_OAK_SLAB);
        for(int x:new int[]{506,512,521,530}){
            p.put(x,2,BENCH,x==506?PIN:TEAL);
            p.leaf(x,3,BENCH,FLOWERING_AZALEA_LEAVES);
        }
        // The only metal over the public right of way is on the hooks.
        for(int i=0;i<4;i++){
            int x=line(i);
            for(int z:new int[]{-34,BENCH}){
                p.put(x,7,z,COPPER_ROSE);
                p.put(x,8,z,SEAL);
                p.put(x,9,z,LIT);
            }
        }
        for(int z:new int[]{-34,BENCH}){
            p.put(COOK,7,z,BEAM);
            p.put(COOK,8,z,PIN);
            p.put(COOK,9,z,SEAL);
            p.put(COOK,10,z,LIT);
        }
    }
}
