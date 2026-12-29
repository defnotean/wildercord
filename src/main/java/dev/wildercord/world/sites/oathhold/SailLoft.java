package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.LoomBlock;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import java.util.List;

/** Three open sail lofts. A walkway runs behind the stretched storm
 * sail, between two floors of looms. Access from either street. */
final class SailLoft {
    private static final Block PINE=STRIPPED_SPRUCE_WOOD, POST=DARK_OAK_WOOD, BEAM=STRIPPED_DARK_OAK_WOOD;
    private static final int X=852, Z=255;
    private SailLoft(){}
    static final CivicPlan PLAN=new CivicPlan(SailLoft::build,true);

    static void place(OathholdCanvas c){
        if(!c.intersects(786,222,918,289))return;
        PLAN.place(c);
        c.lecternBook(X,1,Z-21,NORTH,"Salt in the Weft","Nan Blue Hands",List.of(
            "No loom here will take a whole sail. A bolt is a fortnight's work for two. Damp the cloth. Sew in twos. First we sew against each other, then we sit side by side and do the whole thing again.",
            "My wife can tell you what ship is coming in by the shape of the foot, even in fog. I listen for a bell or two and make a guess. I have only been right once."));
        c.lecternBook(X+42,12,Z,NORTH,"A Coat of Many Blues","Ivo, third loft",List.of(
            "We got a fine blue cloth from the shrine. Then everyone brought a piece. A nightdress, a square of curtain, one leg of a pair of trousers. I cut the bald patches out and now we've enough to cover the south wall.",
            "Go down to the yard. Tell the family their seventh boat has a sail. They will know which one by the gold thread I sewed round the hem."));
        c.lecternBook(X-41,1,Z+14,NORTH,"Night School","Sol the left hand",List.of(
            "You don't need to read. Come upstairs after the bell. I can teach you the ways to gather a torn sail in the teeth of the wind.",
            "If you're frightened of heights, we'll start on this side by the stove. I taught my father to sew on land. He never did go to sea."));
    }

    private static void build(Stonework p){
        for(int x=788;x<=916;x++){
            p.along(x,0,222,287,x%8==0?MID:ASHLAR);
            for(int z:new int[]{225,249,265,285})p.put(x,0,z,x%8==0?LIT:BRASS);
            if(Math.abs(x-X)%21<5)p.stair(x,1,222,STONE_BRICK_STAIRS,NORTH);
        }
        var q=p.facade(X,0,Z,NORTH);
        for(int u=-62;u<=62;u++){
            q.along(u,0,-25,25,u%5==0?BEAM:SPRUCE_PLANKS);
            if(Math.abs(u)>=21)q.along(u,11,-25,22,u%5==0?BEAM:OAK_PLANKS);
            if(Math.abs(u)<=21)q.along(u,11,-25,-15,SPRUCE_PLANKS);
        }
        for(int x:new int[]{-42,0,42}){
            var a=q.facade(x,0,0,SOUTH);
            int h=x==0?33:27;
            pitch(a,0,h,27,-27,21,16,TEAL,MINT);
            // Long windows cut between the roof trusses. The inclined
            // sail and the spools on the gallery below need direct light.
            for(int u=-18;u<=18;u++){
                int k=Math.abs(u);
                if(k%8==0 || k<=2)continue;
                int high=h+Math.round((21-k)*16/21f);
                int low=h+Math.round((20-k)*16/21f)-1;
                for(int v=-22;v<=22;v++)if(Math.abs(v)%12>=2 && Math.abs(v)%12<=10)
                    a.post(u,low,v,high+1,k%4==0?PEARL:GLASS);
            }
            for(int f:SIDES){
                var b=a.facade(0,0,f*24,f==1?SOUTH:NORTH);
                gable(b,h,x==0);
            }
            for(int z=-24;z<=24;z+=12){
                a.across(-21,h-1,z,21,BEAM);
                for(int s:SIDES){
                    a.rib(21*s,h-1,z,0,h+14,z,PINE);
                    a.rib(15*s,h-1,z,3*s,h+10,z,BEAM);
                }
                a.post(0,h,z,h+14,POST);
                if(x!=0){
                    for(int u:new int[]{-10,0,10})
                        a.lamp(u,h-2,z,u==0?5:3,false);
                }else if(z!=12 && z!=0)panier(a,0,h-2,z,6);
            }
            mast(a,0,h+17,18,7,x==0);
            if(x!=0)sideLoft(a,x>0?1:-1);
        }
        for(int x:new int[]{-62,-21,21,62}){
            int h=Math.abs(x)==21?33:27;
            for(int z=-24;z<=24;z+=12){
                base(q,x,1,z,3,3,1,LOW);
                q.box(x-1,2,z-1,x+1,h-1,z+1,POST);
                for(int y:new int[]{4,10,11,h-2}){
                    base(q,x,y,z,2,2,1,y==4?MID:BEAM);
                    for(int d:SIDES)q.put(x+d*2,y,z,GOLD);
                }
                for(int d:SIDES){
                    if(Math.abs(z+12*d)<=24){
                        q.rib(x,5,z,x,11,z+d*6,PINE);
                        q.rib(x,h-7,z,x,h-1,z+d*6,PINE);
                    }
                    if(Math.abs(x+d*8)<62){
                        q.rib(x,h-9,z,x+d*8,h-1,z,BEAM);
                        q.rib(x,6,z,x+d*5,11,z,PINE);
                    }
                }
                if(z!=24)for(int y:new int[]{11,h-1})q.along(x,y,z,z+12,BEAM);
                for(int d:SIDES){
                    q.put(x,3,z+2*d,BRASS);
                    q.put(x,4,z+2*d,LIT);
                }
            }
            for(int s:SIDES){
                var a=q.facade(x,0,26*s,s>0?SOUTH:NORTH);
                ensign(a,h-6,x*s>0);
            }
        }
        for(int s:SIDES)outerWall(q.facade(62*s,0,0,s>0?EAST:WEST));
        stormSail(q);
        for(int z:new int[]{-3,17}){
            q.across(-21,32,z,21,BEAM);
            for(int x:new int[]{-14,-7,0,7,14}){
                int y=21-Math.abs(x/7)*4;
                q.post(x,y+2,z,31,IRON_CHAIN);
                q.put(x,y+2,z,BRASS);
                q.put(x,y+1,z,LIT);
                q.put(x,y,z,GOLD);
                for(int d:SIDES){
                    q.put(x+d,y+1,z,IRON_BARS);
                    q.put(x,y+1,z+d,IRON_BARS);
                }
            }
        }
        for(int s:SIDES)for(int x=7;x<=9;x++){
            q.stair(s*x,12,-20,OAK_STAIRS,SOUTH);
            q.put(s*x,12,-22,x==8?CARTOGRAPHY_TABLE:BEAM);
            if(x!=8)q.put(s*x,13,-22,x==9?LANTERN:CARPET.lightBlue());
        }
        q.across(-20,12,-15,20,DARK_OAK_FENCE);
        for(int i=-12;i<=12;i+=6){
            q.put(i,12,-15,PINE);
            q.put(i,13,-15,LANTERN);
            q.put(i,1,-20,LOOM);
            q.put(i,1,-21,BARREL);
            q.put(i,2,-21,CANDLE);
        }
    }

    private static void gable(Stonework a,int h,boolean main){
        a.across(-20,h-2,1,20,POST);
        for(int x=-20;x<=20;x++){
            int top=h+Math.round((21-Math.abs(x))*16/21f);
            a.post(x,h,0,top,x%4==0?PINE:GLASS);
            for(int y=h;y<top;y+=4)a.put(x,y,0,BEAM);
            a.post(x,top-1,1,top,POST);
            if(Math.abs(x)%4==0){
                a.post(x,h,1,top-1,BEAM);
                a.put(x,h-1,1,GOLD);
                a.put(x,top,2,BRASS);
            }
        }
        for(int s:SIDES)for(int i=0;i<4;i++)
            a.rib((i*4)*s,h,1,(4+i*4)*s,h+4,1,PINE);
        a.post(0,h-1,2,h+15,POST);
        a.across(-2,h+4,2,2,POST);
        for(int k=-6;k<=6;k+=6){
            a.along(k,h-2,1,3,BEAM);
            a.lamp(k,h-3,3,main?3:2,false);
        }
        if(main){
            ring(a,0,h+5,3,5,BRASS);
            for(int d=0;d<8;d++)ray(a,0,h+5,3,d*Math.PI/4,0,4,GOLD);
            a.put(0,h+5,3,LIT);
        }
    }

    private static void ensign(Stonework a,int top,boolean light){
        a.along(0,top+1,-3,1,BEAM);
        a.across(-4,top+1,1,4,BEAM);
        for(int x=-3;x<=3;x++){
            a.post(x,top-12+Math.abs(x),1,top,Math.abs(x)==3?BRASS:light?WOOL.white():WOOL.cyan());
            a.put(x,top-12+Math.abs(x),1,GOLD);
        }
        for(int d=0;d<8;d++)ray(a,0,top-5,2,d*Math.PI/4,0,3,GOLD);
        a.put(0,top-5,2,LIT);
        for(int s:SIDES)a.lamp(4*s,top,1,5,false);
    }

    private static void outerWall(Stonework p){
        p.box(-23,1,0,23,4,0,LOW);
        p.box(-23,5,0,23,25,0,BEAM);
        for(int x:new int[]{-18,-6,6,18}){
            for(int y:new int[]{5,15}){
                p.box(x-4,y,0,x+4,y+6,0,PEARL);
                p.across(x-4,y+3,0,x+4,PINE);
                for(int i:new int[]{-4,0,4}){
                    p.post(x+i,y,0,y+6,POST);
                    p.put(x+i,y+3,0,LIT);
                }
            }
            p.across(x-5,12,1,x+5,PINE);
            p.rib(x-5,23,1,x,26,1,PINE);
            p.rib(x,26,1,x+5,23,1,PINE);
        }
    }

    private static void sideLoft(Stonework p,int s){
        // Stair landings share the same deck on both sides of the sail.
        for(int u=-19;u<=19;u++){
            p.put(u,12,22,DARK_OAK_FENCE);
            p.put(u,12,-25,DARK_OAK_FENCE);
            if(u%6==0){
                p.put(u,12,22,BEAM);
                p.put(u,13,22,LANTERN);
                p.rib(u,5,24,u,10,22,PINE);
                p.post(u,1,24,7,POST);
                p.put(u,8,24,LANTERN);
            }
        }
        for(int z=-14;z<22;z++)p.put(-s*21,12,z,DARK_OAK_FENCE);
        for(int j=1;j<=11;j++){
            int z=23-j;
            for(int i=3;i<=7;i++){
                int x=-s*i;
                p.post(x,1,z,j-1,PINE);
                p.stair(x,j,z,SPRUCE_STAIRS,NORTH);
                p.box(x,j+1,z,x,j+5,z,AIR);
            }
            for(int i:new int[]{2,8}){
                p.put(-s*i,j,z,BEAM);
                p.put(-s*i,j+1,z,SPRUCE_FENCE);
                if(j%5==1){
                    p.post(-s*i,1,z,j,POST);
                    p.put(-s*i,j+1,z,PINE);
                    p.put(-s*i,j+2,z,LANTERN);
                }
                p.put(-s*i,12,z,DARK_OAK_FENCE);
            }
        }
        for(int floor:new int[]{0,11}){
            var q=p.facade(0,floor,0,SOUTH);
            for(int x:new int[]{-14,12}){
                for(int z:new int[]{-18,-6,6,16}){
                    var a=q.facade(x,0,z,x<0?EAST:WEST);
                    if(z!=16)work(a,floor>0,s*x>0);
                    else yarn(a,s<0);
                }
            }
            for(int d:SIDES){
                int z=d*8;
                q.box(-5,1,z,5,1,z,SPRUCE_PLANKS);
                for(int x=-4;x<=4;x+=2){
                    q.put(x,1,z,LOOM);
                    q.put(x,2,z,x==0?LANTERN:s>0?CARPET.white():CARPET.lightBlue());
                }
                operators(q,s,d,floor>0);
            }
            lesson(q,s>0,floor>0);
        }
        counter(p,s);
        rail(p,s>0);
        for(int z:new int[]{-18,-2,14}){
            p.along(18*s,25,z,z+6,BEAM);
            for(int i=0;i<7;i++){
                int bottom=13+Math.abs(i-3)/2;
                p.post(18*s,bottom,z+i,24,i==0 || i==6?BRASS:i%2==0?WOOL.lightGray():WOOL.white());
            }
            for(int y:new int[]{17,23}){
                p.put(17*s,y-1,z+3,PINE);
                p.put(17*s,y,z+3,LANTERN);
            }
        }
        for(int x:new int[]{-15,0,15})for(int z:new int[]{-17,2,18}){
            p.put(x,10,z,BEAM);
            p.lamp(x,9,z,3,false);
        }
        for(int i=0;i<3;i++)yarn(p.facade(s*(i*6+2),0,28,SOUTH),i==1);
        p.post(1,1,-15,3,BRICKS);
        p.put(1,1,-14,BRICKS);
        p.put(1,2,-14,SMOKER);
        p.put(1,4,-15,CAMPFIRE);
        p.put(1,5,-15,CUT_COPPER.waxed().unaffected());
        p.post(1,6,-15,10,BRICKS);
    }

    // Leave the gaps in the middle of the loom rows for the crossings
    // from the stairs. Upstairs a second pair can sew from the far side.
    private static void operators(Stonework p,int side,int d,boolean upper){
        boolean outer=d<0 && (side<0?upper:!upper);
        for(int j=0;j<2;j++){
            p.stair(-3+j,1,6*d,OAK_STAIRS,d<0?SOUTH:NORTH);
            p.stair((side<0 && !upper?4:2)+j,1,(outer?10:6)*d,
                OAK_STAIRS,(d<0)==outer?NORTH:SOUTH);
            if(upper){
                int u=side>0 && d>0?2:-3;
                p.stair(u+j,1,10*d,OAK_STAIRS,d<0?NORTH:SOUTH);
            }
        }
    }

    // Sol starts on the ground floor, within sight of the stove. The
    // same pair of looms upstairs lets partners trade places at a lesson.
    private static void lesson(Stonework p,boolean school,boolean upstairs){
        p.across(-6,1,-18,-3,BEAM);
        for(int x=-6;x<=-3;x++){
            p.stair(x,1,-16,OAK_STAIRS,SOUTH);
            p.stair(x,1,-20,OAK_STAIRS,NORTH);
        }
        for(int x:new int[]{-6,-3}){
            p.put(x,1,-18,LOOM.defaultBlockState().setValue(LoomBlock.FACING,x==-6?NORTH:SOUTH));
            p.put(x,2,-18,school?CARPET.white():CARPET.lightBlue());
        }
        p.put(-5,2,-18,LANTERN);
        p.put(-4,2,-18,school?CARPET.orange():CARPET.blue());
        p.put(-7,1,-18,WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL,3));
        p.put(-2,1,-18,upstairs?CARTOGRAPHY_TABLE:CRAFTING_TABLE);
    }

    private static void counter(Stonework p,int s){
        for(int i=4;i<=6;i++){
            int x=-s*i;
            p.stair(x,1,29,OAK_STAIRS,SOUTH);
            p.put(x,1,27,i==4?LOOM:i==6?BARREL:PINE);
            p.put(x,2,27,i==6?LANTERN:s>0?CARPET.orange():CARPET.lightBlue());
        }
    }

    /** Behind the lesson tables, hang from the actual rear truss. Leave
     * the through gallery and the lamps outside the cloth. */
    private static void rail(Stonework p,boolean school){
        for(int x:new int[]{-14,-5,5,14}){
            p.along(x,26,-24,-22,POST);
            p.put(x,25,-22,IRON_CHAIN);
        }
        p.across(-15,24,-22,15,PINE);
        for(int s:SIDES)p.put(15*s,23,-22,LANTERN.defaultBlockState().setValue(
            net.minecraft.world.level.block.LanternBlock.HANGING,true));
        if(!school){
            seventhSail(p);
            return;
        }
        // Sol's samples, from a split edge to a gold cross-stitch.
        for(int i=-1;i<=1;i++){
            int u=i*9;
            for(int k=-3;k<=3;k++){
                int lo=16+Math.abs(k)/2;
                p.post(u+k,lo,-22,23,Math.abs(k)==3?BRASS:k<0?WOOL.lightBlue():WOOL.white());
                p.put(u+k,lo,-22,PINE);
            }
            for(int y=18;y<=22;y++){
                int v=u+(y%2);
                if(i<0)p.put(v,y,-22,AIR);
                else if(i==0)p.put(v,y,-22,y%2==0?WOOL.blue():PEARLESCENT_FROGLIGHT);
                else{
                    p.put(v,y,-22,GOLD);
                    p.put(2*u+1-v,y,-22,WOOL.blue());
                }
            }
        }
    }

    // One gathered sail from seven lengths. Overlap the lower folds by
    // a block so neither a side view nor the view from the yard has gaps.
    private static void seventhSail(Stonework p){
        for(int x=-13;x<=13;x++){
            int panel=(x+13)/4,hem=16+Math.abs(x)/6;
            for(int y=hem;y<=23;y++){
                int seam=Math.floorMod(x+13,4);
                int z=y<=hem+1 || y<20 && (panel&1)==0?-23:-22;
                Block blue=switch((panel+(y<19?1:0))%3){
                    case 0->WOOL.blue();
                    case 1->WOOL.lightBlue();
                    default->WOOL.cyan();
                };
                Block fabric=y==hem || Math.abs(x)==13?BRASS:
                    seam==0 && y%2==0?WOOL.white():blue;
                p.along(x,y,z,y==19 || y<=hem+1 || seam==0 || seam==3?-22:z,fabric);
            }
            // Pull each stitch towards the yard so it clears the deck
            // and handrail, even below the lowest fold.
            if((x+12)%4==0){
                p.put(x,hem,-23,GOLD);
                p.put(x,hem+1,-23,PEARLESCENT_FROGLIGHT);
            }
        }
    }

    private static void work(Stonework p,boolean upper,boolean dark){
        p.across(-3,1,0,3,DARK_OAK_PLANKS);
        p.put(-1,1,0,upper?LOOM:CRAFTING_TABLE);
        p.put(3,2,0,LANTERN);
        p.put(0,2,0,upper?CARPET.white():FLOWER_POT);
        p.stair(0,1,-2,OAK_STAIRS,NORTH);
        p.stair(1,1,-2,OAK_STAIRS,NORTH);
        p.put(1,1,0,LOOM);
        p.put(-3,1,-2,BARREL);
        for(int x:new int[]{-2,1}){
            p.put(x,1,-3,BARREL);
            p.put(x,2,-3,dark?WOOL.cyan():WOOL.orange());
            p.put(x,3,-3,WOOL.white());
        }
    }

    private static void yarn(Stonework p,boolean blue){
        for(int i=-2;i<=2;i++){
            p.put(i,1,0,COMPOSTER);
            p.put(i,2,0,i%2==0?WOOL.white():blue?WOOL.blue():WOOL.red());
            p.put(i,3,0,i==0?LANTERN:i%2==0?CARPET.white():CARPET.lightGray());
        }
        p.put(-2,1,1,BARREL);
        p.put(2,1,-1,LOOM);
    }

    private static void stormSail(Stonework p){
        for(int x=-17;x<=17;x++){
            int sag=(289-x*x)/130;
            for(int h=0;h<=21;h++){
                int y=7+h-sag,z=12-h/2;
                int last=12-(h>0?h-1:0)/2;
                boolean edge=Math.abs(x)==17 || h==0 || h==21;
                Block cloth=edge?(Math.abs(x)==17?BEAM:BRASS):
                    Math.abs(x)%12<=2?WOOL.white():Math.abs(x)%12<=8?WOOL.lightGray():WOOL.white();
                if(!edge && Math.abs(x)%6==0 && (h==1 || h==10 || h==19))cloth=PEARLESCENT_FROGLIGHT;
                p.along(x,y,z,last,cloth);
                if(h==0 || h==21)p.put(x,y,z+1,edge && x%5==0?GOLD:BEAM);
                if(h>0 && h<21 && Math.abs(x)%6==3)
                    p.put(x,y,z-1,WOOL.white());
            }
        }
        for(int s:SIDES){
            p.rib(17*s,28,2,s*21,32,0,BEAM);
            p.rib(17*s,7,12,s*21,1,20,PINE);
            p.rib(17*s,7,12,s*15,1,18,PINE);
            p.post(s*17,1,12,6,POST);
            p.put(s*17,6,13,GOLD);
            for(int x:new int[]{4,10,15}){
                p.put(s*x,1,18,LOOM);
                p.put(s*x,1,19,BARREL);
                p.put(s*x,2,19,LANTERN);
                p.across(s*x-1,1,16,s*x+1,SPRUCE_PLANKS);
                if(x==10)for(int i=-1;i<=1;i++)p.stair(s*x+i,1,14,OAK_STAIRS,NORTH);
                p.put(s*x,2,16,WOOL.white());
            }
            for(int z:new int[]{-9,-3,3}){
                p.box(7*s-2,1,z-1,7*s+2,1,z+1,OAK_PLANKS);
                p.across(7*s-2,2,z,7*s+2,WOOL.white());
                p.put(7*s,2,z-1,LANTERN);
                p.stair(7*s,1,z+3,OAK_STAIRS,SOUTH);
                p.stair(6*s,1,z+3,OAK_STAIRS,SOUTH);
            }
        }
    }
}
