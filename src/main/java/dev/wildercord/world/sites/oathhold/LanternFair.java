package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

import static dev.wildercord.world.sites.oathhold.FairLanterns.*;
import static dev.wildercord.world.sites.oathhold.FairPitch.Use.*;

import java.util.HashMap;
import java.util.Map;

/** The last street behind the inner houses, with two evening shows on
 * the south side. A gate in the portico faces each tower. */
final class LanternFair {
    private LanternFair(){}
    private static final Map<FairPitch,CivicPlan> STREETS=streets();
    private static final CivicPlan SW=new CivicPlan(p->mooring(p,-1),true);
    private static final CivicPlan SE=new CivicPlan(p->mooring(p,1),true);

    private static Map<FairPitch,CivicPlan> streets(){
        var all=new HashMap<FairPitch,CivicPlan>();
        for(var q:FairPitch.ROWS)all.put(q,new CivicPlan(p->draw(p.facade(0,0,0,q.face()),q),true));
        return Map.copyOf(all);
    }

    static CivicPlan plan(FairPitch q){return STREETS.get(q);}
    static CivicPlan corner(int side){return side>0?SE:SW;}

    static void place(OathholdCanvas c){
        if(!c.intersects(-211,0,211,211))return;
        if(c.clipMaxLz()<193 && c.clipMinLx()>-193 && c.clipMaxLx()<193)return;
        for(var q:FairPitch.ROWS){
            int x=q.x(0,0),z=q.z(0,0);
            var plan=plan(q);
            int[] a=plan.bounds();
            if(!c.intersects(x+a[0],z+a[1],x+a[2],z+a[3]))continue;
            plan.place(c,x,0,z);
            Fairbook.put(c,q);
        }
        for(int s:SIDES){
            corner(s).place(c,202*s,0,202);
            Fairbook.corner(c,s);
        }
    }

    private static void draw(Stonework p,FairPitch q){
        for(int u=-15;u<=16;u++)for(int v=1;v<=19;v++){
            int start=14;
            if(Math.abs(u)<12 && !q.stage())start+=q.slant()*(Math.abs(u)<8?2:1);
            int gap=Math.abs(v-start);
            int k=OathholdOrigin.hash(q.along()+u,37,v);
            Block b=gap<2?k<15?POLISHED_GRANITE:k<25?PACKED_MUD:BRICKS:
                gap==2?POLISHED_GRANITE:gap==3?MID:k<32?CALCITE:k<81?PALE:SMOOTH_STONE;
            if(gap==3 && u%7==0)b=LIT;
            if(gap==2 && (u==0 || u==16))b=GOLD;
            if(v==1)b=LOW;
            p.put(u,0,v,b);
        }
        if(q.stage())VelvetStage.build(p,q);
        else SilkWindow.build(p,q);
        if(q.use()!=ARCH){
            strand(p,-14,12,q.dye()%2==0);
            if(!q.stage())strand(p,11,12+Math.floorMod(q.dye(),3),q.dye()%2!=0);
        }
        // Keep a passage on either side at corners.
        for(int x=-14;x<=14;x++){
            if(x==0 || Math.abs(x)==11 || Math.abs(x)==14 || Math.abs(x)==9)continue;
            if(q.stage() && Math.abs(x)<=8){
                if(x%4!=0)p.stair(x,1,17,SPRUCE_STAIRS,SOUTH);
                continue;
            }
            if(x%4==0)continue;
            if(Math.floorMod(x+q.dye(),6)==2){
                p.put(x,1,18,CHISELED_TUFF_BRICKS);
                p.put(x,2,18,LANTERN);
            }else if(q.slant()==1 || Math.floorMod(x,6)<3){
                p.put(x,0,18,GRASS_BLOCK);
                p.leaf(x,1,18,Math.floorMod(x,3)==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
                if(Math.floorMod(x,3)==1){
                    p.put(x,0,17,GRASS_BLOCK);
                    p.put(x,1,17,x<0?POPPY:ORANGE_TULIP);
                }
            }
        }
    }
}
