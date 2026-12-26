package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LadderBlock;
import static java.lang.Math.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;

/** One road passes under the hall. The gangways of the Hart and the
 * Green Bell cross beneath it. Local x points south to the Green Bell,
 * positive z looks back across the harbour towards the Admiralty. */
final class SignalHouse {
    private SignalHouse(){}
    static final int X=766;
    private static final Block PIER=STRIPPED_DARK_OAK_LOG,WOOD=STRIPPED_SPRUCE_LOG;
    static final CivicPlan PLAN=new CivicPlan(SignalHouse::build,true);
    static void place(OathholdCanvas c){
        if(!c.intersects(X-16,-18,X+16,18))return;
        // Columns are normally placed north to south. Put both
        // backing posts in first, so a block update from the floor
        // above cannot detach the south ladder as it is being built.
        for(int side:SIDES)for(int y=2;y<=11;y++)
            c.set(X-3,y,side*11,PLAN.at(-3,y,side*11));
        PLAN.place(c,X,0,0);
        c.lecternBook(756,2,-3,EAST,"Just Before Dawn","Kit of the East Light",List.of(
            "Stand west of the signal house facing the rising sun. The two striped arms mark a boat in danger. Watch them lift in turn, then rest together. One turn is long enough to count.",
            "The three brass keys on this rail follow the same order as your eye. First the far key, away from the city, for the left arm. The middle key calls both. The near key calls the right.",
            "Tap each stone with your hand empty. Repeat the four signals, starting after the long rest. The last lift calls the seventh boat home. There is always time to watch another round."));
        c.lecternBook(764,11,1,WEST,"A Small Man Aloft","Second Signalman",List.of(
            "The ink in our register froze in the wind. Kit stood up on a box to reach the handles. I could see the lamp key rattling on its bit of string.",
            "Look down the road to the seawall. To the left of the last stretch is a little house for seven lamps. On the night in question there were just six of them alight."));
    }

    private static void build(Stonework root){
        var p=root.facade(0,0,0,WEST);
        for(int s:SIDES){
            // Widen the bridge at each landing. Keep a five-wide way
            // between the two old rows of pilings, even under the hall.
            int left=s<0?-13:5,right=s<0?-5:13;
            for(int i=5;i<=13;i++)for(int z=-6;z<=6;z++){
                int x=s*i;
                if(i==13 && abs(z)==6)continue;
                p.put(x,0,z,PIER);
                p.put(x,1,z,i==13 || abs(z)==6?GOLD:abs(z)==2 || i==10?WOOD:SPRUCE_PLANKS);
                p.box(x,2,z,x,4,z,AIR);
                if(abs(z)==6 || i==13 && abs(z)>=3)p.put(x,2,z,DARK_OAK_FENCE);
            }
            for(int t:SIDES){
                p.along(13*s,2,min(t*3,t*5),max(t*3,t*5),DARK_OAK_FENCE);
                p.post(12*s,-8,6*t,3,PIER);
                p.put(12*s,4,6*t,LANTERN);
                p.post(s*13,-8,3*t,2,PIER);
                p.put(13*s,3,3*t,LANTERN);
                for(int i:new int[]{6,11}){
                    int x=s*i;
                    p.post(x,-8,t*4,16,PIER);
                    for(int y:new int[]{1,2,7,10,15})p.put(x,y,t*4,y==2?LOW:BRASS);
                    p.post(x,-8,t*3,9,WOOD);
                    p.along(x,8,-5,5,PIER);
                    p.along(x,9,-6,6,PIER);
                    p.put(x,9,t*6,BRASS);
                    p.put(x,10,t*6,GOLD);
                }
                p.rib(6*s,5,t*4,3*s,8,t*4,WOOD);
                p.rib(11*s,6,t*4,13*s,8,t*4,WOOD);
                p.rib(6*s,5,t*3,6*s,8,0,PIER);
                p.put(s*8,2,4*t,BARREL);
                p.put(s*9,2,4*t,CRAFTING_TABLE);
                p.put(s*8,3,4*t,LANTERN);
            }
            p.box(left,10,-6,right,10,6,SPRUCE_PLANKS);
            p.along(13*s,11,-6,6,DARK_OAK_FENCE);
            p.post(s*11,9,0,16,PIER);
            for(int j=-2;j<=2;j++){
                if(j==0)continue;
                p.post(s*11,11,j,15,abs(j)==1?HONEY:WOOD);
                p.put(s*12,12,j,abs(j)==1?OAK_TRAPDOOR:PIER);
            }
        }
        p.box(-6,9,-4,6,9,4,WOOD);
        p.box(-6,10,-6,6,10,6,OAK_PLANKS);
        for(int z=-4;z<=4;z+=4)p.across(-12,9,z,12,PIER);
        for(var face:new Direction[]{SOUTH,NORTH})front(p.facade(0,0,0,face));
        // Reading room and the signal record.
        for(int s:SIDES){
            p.lamp(0,8,2*s,2,false);
            p.lamp(9*s,8,0,2,false);
            p.box(s<0?-4:1,11,s*3,s<0?-1:4,11,s*3,SPRUCE_PLANKS);
            for(int i=2;i<=4;i++)p.stair(s*i,11,s*2,SPRUCE_STAIRS,s>0?SOUTH:NORTH);
            for(int i=6;i<=8;i++)p.post(s*i,11,3,13,BOOKSHELF);
            p.put(s*7,12,-3,LANTERN);
            p.put(s*7,11,-3,BARREL);
            p.lamp(5*s,15,1,2,false);
        }
        // A ladder over each of the two maintenance bays.
        for(int s:SIDES){
            p.box(s*10,2,3,s*10,12,3,AIR);
            for(int y=2;y<=11;y++)p.put(s*10,y,3,LADDER.defaultBlockState()
                .setValue(LadderBlock.FACING,s>0?WEST:EAST));
        }
        crown(p);
        // The stone keys, from left to right when standing on the
        // roadway facing the row of keys. First one nearest the hall.
        for(int i=0;i<3;i++){
            int u=5+i;
            p.put(-4,1,u,BRASS);
            p.put(-4,2,u,CHISELED_QUARTZ_BLOCK);
            p.put(-5,2,u,PIER);
            p.put(-5,3,u,i==1?GOLD:BRASS);
        }
    }

    private static void front(Stonework a){
        a.across(-13,9,5,13,PIER);
        a.across(-13,10,6,13,PALE);
        a.across(-13,11,6,13,DARK_OAK_FENCE);
        a.box(-11,11,4,11,15,4,BRICKS);
        a.across(-11,15,5,11,WOOD);
        mould(a,0,2,4,6,3,4,PIER);
        for(int i=-5;i<=5;i++){
            int dy=i==0?1:abs(i)<4?0:-1;
            a.put(i,8+dy,5,i==0?GOLD:BRASS);
        }
        a.put(0,8,5,LIT);
        a.lamp(0,7,5,1,false);
        for(int sign:SIDES){
            for(int n:new int[]{3,7,9,11,13}){
                int x=n*sign;
                a.put(x,9,6,WOOD);
                a.put(x,10,6,n==7?GOLD:BOND);
                a.put(x,11,6,n==13?LANTERN:WHITE);
            }
            int w=sign*9;
            for(int z=3;z<=4;z++){
                a.post(11*sign,11,z,16,PIER);
                a.post(7*sign,11,z,16,PIER);
            }
            for(int i=-1;i<=1;i++){
                a.post(w+i,12,4,14,i==0?LIT:HONEY);
                a.put(w+i,11,5,BOND);
            }
            a.put(w,13,4,FIREGLASS);
            a.put(w,15,5,BRASS);
            a.put(w,14,5,WOOD);
            a.post(w-2,11,5,14,WOOD);
            a.post(w+2,11,5,14,WOOD);
            for(int i=1;i<=2;i++){
                int x=sign*(3*i);
                a.post(x,11,4,16,PIER);
                a.post(x,12,4,14,GOLD);
            }
            a.post(8*sign,7,5,9,PIER);
            a.put(8*sign,8,6,GOLD);
            a.lamp(11*sign,8,5,3,false);
        }
        a.box(-5,12,4,5,16,4,INDIGO);
        for(int i=-5;i<=5;i++){
            a.post(i,16,4,20-abs(i),BLUE);
            int y=21-abs(i);
            a.put(i,y,5,BOND);
            a.put(i,y+1,5,BRASS);
            a.put(i,y+1,4,GOLD);
            a.put(i,12,5,PALE);
            if(i%3==0)a.put(i,13,4,SKY);
        }
        a.across(-4,13,5,4,BLUE);
        for(int s:SIDES){
            a.box(s*5,11,4,s*5,13,5,AIR);
            a.put(s*5,14,5,WOOD);
        }
    }
    private static void crown(Stonework p){
        p.box(-11,16,-4,11,16,4,OAK_PLANKS);
        for(int z=-5;z<=5;z++){
            int h=16+(5-abs(z))*3/5;
            p.across(-12,h,z,12,GOLD);
            p.across(-12,h-1,z,12,z%2==0?BRASS:COPPER_ROSE);
            if(z!=0)for(int i=-12;i<=12;i++)if(abs(i)>5 && abs(i)%3!=0)
                p.stair(i,h,z,CUT_COPPER_STAIRS.waxed().unaffected(),z>0?NORTH:SOUTH);
        }
        for(int i=-5;i<=5;i++){
            int y=21-abs(i);
            p.along(i,y,-5,5,BRASS);
            p.along(i,y+1,-4,4,GOLD);
        }
        p.put(0,23,0,SEA_LANTERN);
        for(int s:SIDES){
            int x=10*s;
            p.box(x-2,19,-3,x+2,19,3,PIER);
            p.frame(x-2,20,-3,x+2,3,DARK_OAK_FENCE);
            for(int z:new int[]{-1,1}){
                p.post(x,20,z,22,WOOD);
                p.put(x,23,z,GOLD);
                p.put(x+s,21,z,BRASS);
                p.put(x+2*s,20,z,PIER);
            }
            p.along(x,22,-2,2,PIER);
            p.put(x,23,0,BRASS);
        }
    }
}
