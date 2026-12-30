package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;
import java.util.List;

/** The coach is up on its trestles. Each wheel has an accessible
 * squared hub, even for a visitor without the animated coachwork. */
final class BluePavilions {
    private BluePavilions(){}
    private static final Block WOOD=STRIPPED_SPRUCE_LOG,SHADE=RED_NETHER_BRICKS,BEAM=STRIPPED_DARK_OAK_LOG,PLANK=SPRUCE_PLANKS;
    private static final Block SILK=WOOL.blue(),LINEN=WOOL.white(),RED=WOOL.red();
    static final CivicPlan PLAN=new CivicPlan(BluePavilions::build,true);

    static void place(OathholdCanvas c){
        if(!c.intersects(-721,47,-642,96))return;
        PLAN.place(c);
        c.lecternBook(-704,1,60,NORTH,"The Coat of Wheels","Tulip, apprentice",List.of(
            "The first day on a wheel bench you learn the four coats. Strike the gold hubs with an empty hand. Stand outside each wheel. Start at the red carpet.",
            "Cross the coach to the opposite corner. Then follow the same side to the other wheel. Cross again to finish. The hubs remember how far you got.",
            "On race days I can do them in my sleep. The night we took the wheels off to float the coach I lost the last pin. My sister held the body up with her shoulder."));
        c.lecternBook(-710,1,73,EAST,"The Cup","Jun, at the wheel bench",List.of(
            "I thought they'd take my cup back. I gave them a bucket with two handles. Gold is soft and they had to beat it back into shape.",
            "We bailed our way down Champion Street. To this day the cup is an inch deeper on my side."));
        c.lecternBook(-687,1,80,NORTH,"An Owner's Invitation","Ida, for both stables",List.of(
            "When you have earned all five laurels on the sand, filled eight nosebags and set the four wheels, choose a horse under the two silks east of the coach. Touch the gold bell with a bare hand to hear the terms.",
            "Crouch and ring once more for your choice. We pay once. Whichever stays will carry the next winner's standard."));
        c.lecternBook(-666,1,78,NORTH,"An Honest Race","Lee, fletcher",List.of(
            "The white mare under red is Rushlight. She beats everything I can put up against her on a road. My boy rides her with his good arm.",
            "The black gelding under blue is Ink. Squat as a wine cask. I have seen him clear a hedge with two sacks of flour. He was the first of us over the wall at the old mill."));
    }

    private static void build(Stonework p){
        for(int x=-719;x<=-643;x++)for(int z=75;z<=94;z++){
            int n=Math.floorMod(x*3-z*11+5*x*z,19);
            p.put(x,0,z,z==76 || z==81?BOND:n<=1?TUFF_BRICKS:n<5?ASHLAR:MID);
        }
        for(int i=0;i<3;i++){
            int x=-712+14*i;
            var a=p.facade(x,0,87,NORTH);
            tent(a,i);
        }
        bend(p.facade(-713,0,63,EAST));
        coach(p.facade(-696,0,65,SOUTH));
        post(p.facade(-669,0,85,NORTH),true);
        post(p.facade(-655,0,85,NORTH),false);
        for(int side:SIDES){
            int x=-662+7*side;
            p.put(x,1,80,GILDED_BLACKSTONE);
            p.put(x,2,80,BELL);
            p.put(x,0,80,side<0?RED:SILK);
        }

        // Rows of cut blue flowers below the two southern coats of arms.
        for(int x:new int[]{-713,-699,-684,-670,-656}){
            int z=x< -680?77:92;
            p.box(x-2,1,z,x+2,1,z,QUARTZ_BRICKS);
            for(int u=-2;u<=2;u++)p.put(x+u,2,z,Math.abs(u)==2?LANTERN:u==0?POTTED_CORNFLOWER:POTTED_AZURE_BLUET);
        }
        rests(p);
        p.put(-717,1,62,GILDED_BLACKSTONE);
    }
    private static void lookout(Stonework p){
        // The coach is on trestles. From here the apprentice can
        // see both hubs without standing in the way of a wheel.
        p.box(-685,0,62,-682,0,68,PLANK);
        p.along(-685,0,62,68,BRASS);
        p.along(-682,0,62,68,BEAM);
        for(int s:SIDES){
            int z=65+s*3;
            p.post(-682,1,z,5,BEAM);
            p.put(-682,2,z,GOLD);
            p.across(-685,5,z,-682,WOOD);
            p.lamp(-685,4,z,1,false);
            p.rib(-682,4,z,-683,5,z,WOOD);
            for(int i=1;i<=3;i++)p.stair(-683,1,65+s*i,DARK_OAK_STAIRS,EAST);
        }
        p.along(-682,5,62,68,BEAM);
        p.along(-685,5,62,68,BEAM);
        for(int z=61;z<=69;z++){
            int h=8-Math.abs(65-z)/2;
            p.box(-686,h,z,-681,h,z,z%2==0?SILK:LINEN);
            if(z%2==0)p.across(-686,h-1,z,-681,BRASS);
        }
        p.along(-683,6,61,69,WOOD);
        p.put(-683,1,65,CARTOGRAPHY_TABLE);
        p.put(-683,2,65,POTTED_BLUE_ORCHID);
        p.put(-682,1,65,BARREL);
        p.put(-682,2,65,LANTERN);
    }

    private static void rests(Stonework p){
        // Left and right of Tulip's bench, clear of both wheel racks.
        for(int i=0;i<3;i++){
            p.stair(-716+i,1,57,DARK_OAK_STAIRS,NORTH);
            p.stair(-715+i,1,68,DARK_OAK_STAIRS,SOUTH);
        }
        // Flowers at the backs of the customers' seats.
        for(int x:new int[]{-713,-705,-686,-674}){
            p.across(x,0,78,x+2,PLANK);
            for(int i=0;i<3;i++)p.stair(x+i,1,78,DARK_OAK_STAIRS,NORTH);
        }
        for(int x=-660;x<=-659;x++)p.stair(x,1,78,DARK_OAK_STAIRS,NORTH);
        for(int s:SIDES){
            int z=64+s*6;
            p.box(-705,0,z-1,-704,0,z+1,PLANK);
            for(int x=-705;x<=-704;x++)p.stair(x,1,z,DARK_OAK_STAIRS,s<0?NORTH:SOUTH);
        }
        lookout(p);
    }

    private static void tent(Stonework p,int kind){
        base(p,0,0,0,6,6,2,PLANK);
        p.box(-5,1,-4,5,4,-4,BEAM);
        for(int x:new int[]{-5,5}){
            for(int z:new int[]{-4,4}){
                p.post(x,1,z,7,BEAM);
                p.put(x,5,z,GOLD);
                p.put(x,7,z,LIT);
            }
            p.post(x,1,0,7,BEAM);
            p.along(x,7,-4,4,BEAM);
            p.along(x,1,-3,3,PLANK);
            p.along(x,3,-3,3,DARK_OAK_FENCE);
            p.post(x,6,5,7,GOLD);
            p.post(x,8,5,10,BRASS);
            p.put(x,11,5,END_ROD);
        }
        p.post(0,1,-2,13,BEAM);
        p.across(-5,7,-4,5,BEAM);
        p.across(-5,7,4,5,BEAM);
        for(int u=-6;u<=6;u++)for(int z=-5;z<=5;z++){
            int h=13-Math.max(Math.abs(u),Math.abs(z)+1);
            boolean edge=Math.abs(u)==6 || Math.abs(z)==5;
            Block b=(u+15)%3==1?LINEN:kind==1?SKY:SILK;
            p.post(u,h,z,h+1,b);
            if(edge){
                p.put(u,h-1,z,BRASS);
                if(u%2==0)p.put(u,h-2,z,GOLD);
            }
        }
        mast(p,0,14,0,5,true);
        for(int s:SIDES){
            p.lamp(3*s,6,4,2,false);
            p.post(4*s,1,-3,3,BARREL);
            p.put(3*s,1,-3,kind==1?SMOKER:kind==2?CARTOGRAPHY_TABLE:SMITHING_TABLE);
        }
        // Service down the centre, two parties on either side. One
        // row looks out over the goods, the other faces the first.
        for(int x=1;x<=(kind==1?2:3);x++)p.stair(x,1,0,DARK_OAK_STAIRS,NORTH);
        for(int z=-1;z<=0;z++)p.stair(-1,1,z,DARK_OAK_STAIRS,WEST);
        p.across(-3,1,3,3,PLANK);
        p.put(-3,2,3,kind==0?ANVIL:kind==1?CAKE:kind==2?POTTED_CORNFLOWER:GRINDSTONE);
        p.put(3,2,3,LANTERN);
    }

    private static void post(Stonework p,boolean red){
        base(p,0,0,0,6,6,2,BRASS);
        base(p,0,0,0,5,5,2,red?RED:SILK);
        p.frame(-5,1,-4,5,3,DARK_OAK_FENCE);
        for(int u=-2;u<=2;u++)p.put(u,1,3,AIR);
        for(int s:SIDES){
            int x=5*s;
            p.post(x,1,-4,12,BEAM);
            p.post(x,1,3,11,BEAM);
            p.post(x,6,3,8,GOLD);
            p.post(x,12,3,13,LIT);
            p.along(x,9,-4,3,BEAM);
            mast(p,x,14,3,5,true);
            p.lamp(4*s,8,3,4,false);
        }
        p.across(-5,9,3,5,BEAM);
        for(int u=-5;u<=5;u++){
            int h=10+(5-Math.abs(u))/2;
            p.box(u,h,-5,u,h+1,4,u%3!=0?(red?RED:SILK):LINEN);
            p.put(u,h-1,4,GOLD);
        }
        p.box(-5,2,-4,5,9,-4,red?SHADE:INDIGO);
        for(int x:new int[]{-4,4})p.put(x,1,-3,HAY_BLOCK);
        p.box(-2,6,4,2,9,4,red?RED:SILK);
        p.put(0,5,4,GOLD);
    }

    private static void bend(Stonework p){
        base(p,0,0,0,10,6,1,PLANK);
        p.box(-8,1,-4,8,7,-4,BEAM);
        for(int s:SIDES){
            p.box(8*s,1,-3,8*s,6,2,WOOD);
            p.box(8*s,3,-2,8*s,5,1,PEARL);
            p.box(4*s-2,3,-4,4*s+2,5,-4,HONEY);
            p.post(8*s,1,3,7,BEAM);
            p.post(8*s,1,3,2,LOW);
            p.post(8*s,7,-4,9,BEAM);
            p.lamp(6*s,6,3,3,false);
            p.along(7*s,1,-2,2,BARREL);
            p.across(4*s-2,1,3,4*s+2,WOOD);
            p.put(4*s-1,2,3,s<0?STONECUTTER:ANVIL);
            p.put(4*s,1,-3,CRAFTING_TABLE);
            p.put(6*s,2,3,LANTERN);
        }
        p.across(-8,7,3,8,BEAM);
        p.box(-2,1,-2,2,1,0,WOOD);
        p.put(0,2,-1,GRINDSTONE);
        for(int z=-6;z<=5;z++){
            int h=13-Math.abs(z);
            p.box(-9,h,z,9,h+1,z,INDIGO);
            for(int s:SIDES){
                p.post(9*s,5,z,h-1,z>=-4 && z<=2?WOOD:AIR);
                p.post(s*9,h,z,h+1,GOLD);
            }
        }
        p.across(-9,14,0,9,GOLD);
    }

    private static void coach(Stonework p){
        base(p,0,0,0,9,8,3,BRASS);
        base(p,0,0,0,8,7,3,BOND);
        base(p,0,0,0,7,6,3,SKY);
        base(p,0,0,0,6,5,2,SILK);
        for(int s:SIDES)for(int k:SIDES){
            int x=s*3,z=k*2;
            p.post(7*s,1,k*6,6,BEAM);
            p.put(7*s,7,k*6,LIT);
            p.put(7*s,8,k*6,END_ROD);
            p.put(7*s,5,k*6,GOLD);
            p.box(x-1,0,z+2*k-1,x+1,0,z+2*k+1,
                s<0?k<0?RED:LINEN:k<0?SKY:WOOL.green());
            p.put(x,1,z,GILDED_BLACKSTONE);
            p.put(x,2,z,GOLD);
        }
        p.box(-3,1,-1,3,1,1,DARK_OAK_PLANKS);
        p.box(-3,2,-1,3,2,1,BEAM);
        p.box(-2,3,-1,2,4,1,BLUE);
        p.box(-1,5,0,1,5,0,GOLD);
        p.put(0,6,0,GOLD);
        p.put(0,7,0,LIT);
    }
}
