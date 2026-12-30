package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


import java.util.List;

/** The unfinished seventh launch. A double staircase reaches the staging,
 * another drops through the open hatch to the shipwright's bench on the keel. */
final class Drydock {
    private Drydock(){}
    private static final Block CUT=STRIPPED_OAK_WOOD, BEAM=DARK_OAK_WOOD, WOOD=STRIPPED_SPRUCE_WOOD;
    static final CivicPlan PLAN=new CivicPlan(Drydock::build,true);

    static void place(OathholdCanvas c){
        if(!c.intersects(590,222,786,259))return;
        PLAN.place(c);
        ShipyardWheel.place(c);
        for(int x:new int[]{624,752})
            c.lecternBook(x-4,1,230,NORTH,"A Two Bell Lift",x==624?"West Crew":"East Crew",List.of(
                "The handle sits between two small lamps. Set it up and watch the sling rise. Down brings it home. Move it any time and the wheel will follow.",
                x==624?"Give me a moment before you lower it. My youngest likes to watch from the far steps. He thinks I turn the wheel with my teeth."
                    :"First to work lifts the copper. Last to leave brings it down. I keep finding it up in the morning. Who else comes here at night?"));
        c.lecternBook(667,18,227,NORTH,"One Seat Over","Petra, frame fitter",List.of(
            "Six little boats. Six is the number in the book on the quay. None of them had room for my father.",
            "So the woman in the second boat got out and swam beside him the whole way back. He still has her coat. The thread in the hem is the colour of the old sun."));
        c.lecternBook(709,8,240,WEST,"Under the Thwarts","The seven families",List.of(
            "On the night the dawn bell rang, the cordwainer waded in with a line tied to his waist. That is why we have the cord on the crest.",
            "We build a seventh boat together. Count the benches. Each takes five. We have set a sixth place on the last one for anyone who goes back."));
        c.lecternBook(768,1,241,WEST,"The Debt","A letter held with a nail",List.of(
            "You are never to pay for this boat. I hear you have taken up a collection again. Feed the yard with it.",
            "When we next go out for someone, I want your hand on a bowl of something hot when we get back. That is all.\n— Father"));
    }

    private static void build(Stonework p){
        for(int x=593;x<=783;x++){
            p.along(x,0,223,259,x%12<6?ANDESITE:POLISHED_ANDESITE);
            for(int z:new int[]{226,232,240,248,254}){
                p.put(x,0,z,x%7==0?BRASS:LOW);
                if(x%7==0)p.put(x,0,z+1,LIT);
            }
            if(x%32<8){
                p.put(x,0,222,ASHLAR);
                p.stair(x,1,222,STONE_BRICK_STAIRS,NORTH);
            }
        }
        for(int x:new int[]{624,752})DockCrane.build(p,x,ShipyardWheel.direction(x));
        hull(p.facade(688,0,240,SOUTH));
        scaffold(p.facade(688,0,240,SOUTH));
        for(int x:new int[]{596,766}){
            shed(p.facade(x+6,0,242,NORTH),x==596);
            // The south berth fronts face the timber sheds. Leave three
            // blocks of public pavement outside the baker's sign.
            for(int j=0;j<3;j++)pile(p,x+1,1,stackZ(j),j!=1);
        }
        for(int x:new int[]{641,661,693,715,735}){
            pile(p,x-4,1,255,x%3==0);
            p.put(x+4,1,254,BARREL);
            p.put(x+5,1,254,BARREL);
            p.put(x+5,2,254,LANTERN);
        }
    }

    static int stackZ(int row){return 251+row*3;}

    private static void pile(Stonework p,int x,int y,int z,boolean light){
        p.box(x,y,z,x+9,y+1,z+1,light?STRIPPED_BIRCH_WOOD:WOOD);
        p.across(x+1,y+2,z,x+8,light?CUT:BEAM);
        for(int u:new int[]{x+2,x+7}){
            p.box(u,y,z,u,y+1,z+1,DARK);
            p.put(u,y+2,z,DARK);
        }
    }

    private static void shed(Stonework p,boolean west){
        p.box(-7,0,-6,7,0,6,SPRUCE_PLANKS);
        for(int s:SIDES){
            p.box(7*s,1,-6,7*s,4,6,LOW);
            p.box(7*s,5,-6,7*s,9,6,west?DYED_TERRACOTTA.red():TEAL);
            for(int u:new int[]{-6,0,6}){
                p.post(7*s,1,u,10,BEAM);
                p.put(7*s,4,u,GOLD);
                if(u!=0)p.rib(7*s,6,u,s*3,10,u,WOOD);
            }
            for(int j:new int[]{-3,3}){
                p.box(7*s,5,j-1,7*s,8,j+1,WATERGLASS);
                p.post(7*s,5,j,8,LIT);
            }
            p.across(-7,10,6*s,7,BEAM);
            p.rib(-7,10,6*s,0,16,6*s,WOOD);
            p.rib(0,16,6*s,7,10,6*s,WOOD);
            p.box(-5,1,-6*s,-2,1,-6*s,BARREL);
            p.put(-4,2,-6*s,TORCH);
        }
        pitch(p,0,10,7,-7,9,9,west?TEAL:COPPER_ROSE,west?MINT:COPPER);
        p.along(0,12,-6,6,BEAM);
        p.post(0,10,6,16,BEAM);
        p.post(0,10,-6,16,BEAM);
        for(int z=-4;z<=4;z+=4)p.lamp(0,11,z,4,false);
        p.across(-6,1,-3,-4,CRAFTING_TABLE);
        p.put(-4,1,-2,west?STONECUTTER:SMITHING_TABLE);
        p.put(-5,2,-3,FLOWER_POT);
        p.box(4,1,-4,6,2,3,west?OAK_PLANKS:BEAM);
        for(int u:new int[]{-3,0,3})p.put(4,3,u,west?GRINDSTONE:ANVIL);
        p.put(-6,1,2,west?FLETCHING_TABLE:CARTOGRAPHY_TABLE);
        p.put(-5,1,3,BARREL);
        p.put(-5,2,3,LANTERN);
    }

    private static int width(int x){
        int flute=x>0?Math.max(0,x-24):Math.max(0,-x-32);
        return Math.max(0,10-(x>0?(flute*flute+27)/56:(flute*flute+24)/40));
    }

    private static void hull(Stonework p){
        p.box(-46,4,-1,46,6,1,BEAM);
        for(int x=-48;x<=50;x++){
            int r=width(x),stem=Math.abs(x);
            int raised=Math.max(0,(stem-32)/3);
            int rail=16+raised;
            boolean rib=(x+2)%4==0 || stem>44;
            int past=0;
            for(int j=0;j<=11+raised;j++){
                int y=5+j;
                double t=Math.min(1,j/11.);
                int w=(int)Math.round(r*Math.sqrt(t*(2-t)));
                int offset=Math.min(j,Math.max(0,stem-42));
                if(j<offset)continue;
                for(int s:SIDES){
                    boolean side=j<=2 || j>=11+raised || s>0 || x<-26 || x>18 || rib;
                    if(!side)continue;
                    Block mat=rib?CUT:j==0?BEAM:j==2?WOOD:j==5?BRASS:j==6?BEAM:
                        y==rail?BEAM:j==9?DARK_OAK_PLANKS:SPRUCE_PLANKS;
                    p.along(x,y,Math.min(s*past,s*w),Math.max(s*past,s*w),mat);
                    if(rib && w>4 && y<=rail){
                        p.put(x,y,(w+1)*s,y==9 || y==15?WOOD:CUT);
                        if(y==rail)p.put(x,y+1,(w+1)*s,BEAM);
                    }
                }
                past=w;
            }
            if(r>=4)p.along(x,7,-Math.min(5,r-2),Math.min(5,r-2),x%4==0?WOOD:OAK_PLANKS);
            if(x>=-31 && x<=30){
                p.along(x,17,-9,-5,x%4==0?WOOD:SPRUCE_PLANKS);
                p.along(x,17,5,9,x%4==0?WOOD:SPRUCE_PLANKS);
                if(x<=-8 || x>=3)p.along(x,17,-4,4,x%4==0?WOOD:SPRUCE_PLANKS);
            }
            if((x+2)%8==0 && stem<=40){
                p.box(x-1,1,-6,x+1,2,6,LOW);
                p.along(x,3,-7,7,WOOD);
                for(int s:SIDES){
                    int k=s*(r+2);
                    p.post(x,1,k,9,BEAM);
                    p.rib(x,2,k,x,5,s*3,WOOD);
                    p.rib(x,3,s*3,x,12,s*r,CUT);
                    p.put(x,9,k,GOLD);
                    p.put(x,10,k,LANTERN);
                }
            }
        }
        for(int s:SIDES){
            int x=s>0?46:-45;
            p.box(x-1,11,-1,x+1,23,1,BEAM);
            p.box(x-1,20,-1,x+1,20,1,GOLD);
            p.rib(39*s,5,0,50*s,24,0,WOOD);
            p.rib(42*s,9,0,51*s,24,0,CUT);
            p.put(x,24,0,LIT);
            mast(p,x,25,0,7,true);
            for(int i=-24;i<=24;i+=6){
                p.rib(i,8,4*s,i,15,9*s,WOOD);
                p.along(i,16,Math.min(6*s,s*9),Math.max(6*s,s*9),WOOD);
                if(i!=0 && i%12==0)p.lamp(i,16,3*s,3,false);
            }
            p.across(-28,18,9*s,28,DARK_OAK_FENCE);
            p.across(-8,18,4*s,3,SPRUCE_FENCE);
            for(int i:new int[]{-27,-12,19,26}){
                p.post(i,18,s*9,20,BEAM);
                p.put(i,21,s*9,LANTERN);
            }
        }
        for(int i=0;i<10;i++){
            int x=-7+i,y=17-i;
            for(int z=-2;z<=2;z++)p.stair(x,y,z,OAK_STAIRS,WEST);
            p.post(x,8,0,y-1,WOOD);
            for(int s:SIDES){
                p.put(x,y,3*s,BEAM);
                p.put(x,y+1,3*s,SPRUCE_FENCE);
            }
        }
        for(int x:new int[]{-31,30})p.along(x,18,-9,9,DARK_OAK_FENCE);
        for(int s:SIDES){
            p.box(-26,18,s*6-1,-22,19,s*6+1,BARREL);
            p.put(-23,20,s*6,LANTERN);
            for(int i:new int[]{8,12,16,20,24}){
                p.along(i,18,Math.min(2*s,7*s),Math.max(2*s,7*s),STRIPPED_BIRCH_WOOD);
                p.put(i,19,s*7,BRASS);
                p.stair(i+1,18,s*6,SPRUCE_STAIRS,WEST);
            }
            p.across(-28,8,3*s,-22,SMITHING_TABLE);
            p.put(-26,9,3*s,LANTERN);
            p.put(-23,9,3*s,GRINDSTONE);
            p.across(12,8,3*s,25,BARREL);
            p.put(17,9,3*s,CRAFTING_TABLE);
            p.put(24,9,3*s,LANTERN);
            p.put(26,18,s*5,STONECUTTER);
        }
        p.put(24,18,1,STRIPPED_BIRCH_WOOD);
        p.put(26,8,0,ANVIL);
        p.put(-24,18,0,CARTOGRAPHY_TABLE);
        p.put(-28,8,0,BARREL);
    }

    private static void scaffold(Stonework p){
        for(int x=-30;x<=30;x++){
            p.along(x,17,-15,-10,x%3==0?CUT:WOOD);
            p.put(x,18,-15,SPRUCE_FENCE);
            if(x%6==0){
                p.post(x,1,-15,19,BEAM);
                p.put(x,20,-15,LANTERN);
                p.along(x,16,-15,-10,BEAM);
                if(x!=30){
                    p.rib(x,1,-15,x+6,8,-15,CUT);
                    p.rib(x+6,8,-15,x,16,-15,WOOD);
                    p.across(x,8,-15,x+6,BEAM);
                }
            }
            if(Math.abs(x+17)<3 || Math.abs(x-1)<3 || Math.abs(x-14)<3)
                p.put(x,18,-9,AIR);
        }
        for(int s:SIDES){
            for(int y=1;y<=17;y++){
                int x=(47-y)*s;
                for(int z=-14;z<=-12;z++)p.stair(x,y,z,SPRUCE_STAIRS,s<0?EAST:WEST);
                for(int z:new int[]{-15,-11}){
                    p.put(x,y,z,BEAM);
                    p.put(x,y+1,z,OAK_FENCE);
                    if(y%4==1){
                        p.post(x,1,z,y,BEAM);
                        p.put(x,y+1,z,WOOD);
                        p.put(x,y+2,z,LANTERN);
                    }
                }
                if(y>1)p.along(x,y-1,-14,-12,BEAM);
            }
        }
    }
}
