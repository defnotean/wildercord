package dev.wildercord.world.sites.oathhold;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.RoyalMasonry.*;


/** The aqueduct turns at the west gate. A glass-sided sluice takes
 * water to a settling tank and down to the smiths' quench trough. */
final class WestWater {
    private WestWater(){}
    private static final Block STONE=STONE_BRICKS, HOOP=POLISHED_BLACKSTONE_BRICKS;
    static final CivicPlan PLAN=new CivicPlan(WestWater::build);

    private static void build(Stonework p){
        for(int x=-201;x< -131;x+=14)span(p.facade(x+7,0,20,SOUTH),7,7);
        for(int z:new int[]{-18,0,15}){
            span(p.facade(-201,0,z,EAST),z==0?10:z==15?5:8,z==0?9:7);
        }
        span(p.facade(-173,0,30,EAST),10,7);
        for(int x:new int[]{-201,-173,-131})turret(p,x,0,20,4,24,13,true);
        turret(p,-201,0,-26,4,23,10,true);
        // Cover all junctions before cutting the continuous water line.
        p.box(-203,17,-28,-199,19,22,BOND);
        p.box(-203,17,18,-129,19,22,BOND);
        p.box(-175,17,18,-171,19,41,BOND);
        p.box(-181,17,28,-171,19,32,LOW);
        for(int x=-201;x<=-131;x+=7)for(int s:SIDES)p.put(x,19,20+s*2,LIT);
        for(int z=-26;z<=18;z+=6)for(int s:SIDES)p.put(-201+2*s,19,z,LIT);
        for(int z=22;z<=40;z+=3)for(int s:SIDES)p.put(-173+2*s,19,z,WATERGLASS);
        for(int z:new int[]{28,32})p.across(-180,19,z,-175,WATERGLASS);
        p.box(-202,19,-27,-200,19,21,WATER);
        p.box(-202,19,19,-130,19,21,WATER);
        p.box(-174,19,19,-172,19,40,WATER);
        p.box(-180,19,29,-174,19,31,WATER);
        p.box(-175,2,38,-171,17,40,MID);
        p.box(-176,1,37,-170,1,42,LOW);
        p.box(-175,1,38,-171,1,41,WATER);
        // Side windows show the whole drop, including the last elbow.
        for(int h=2;h<=18;h++){
            p.put(-173,h,39,WATER);
            for(Direction face:FACES)p.put(-173+face.getStepX(),h,39+face.getStepZ(),
                h%5==2?COPPER_ROSE:WATERGLASS);
            for(int s:SIDES)p.put(-173+s*2,h,39,h%5==2?GOLD:WATERGLASS);
        }
        // Cut through the south springer after laying the aqueduct.
        // The glass and all four seals around the drop remain intact.
        p.box(-175,2,41,-171,18,46,AIR);
        p.box(-176,0,42,-170,1,45,LOW);
        p.box(-175,1,42,-171,1,44,WATER);
        for(int h=2;h<=18;h++){
            p.put(-173,h,38,h%5==0?SEA_LANTERN:PALE);
            p.put(-173,h,40,GLASS);
            for(int s:SIDES){
                p.put(-173+s,h,40,h%5==0?GOLD:TEAL);
                p.put(-173+s*2,h,40,h%5==0?LIT:PALE);
                p.put(-173+s*3,h,41,h%5==0?COPPER:LOW);
            }
        }
        p.across(-175,18,41,-171,COPPER_ROSE);
        p.put(-173,18,41,LIT);
        for(int z=39;z<=44;z++)p.put(-173,0,z,SEA_LANTERN);
        for(int s:SIDES)for(int z:new int[]{37,45})p.put(-173+3*s,2,z,LANTERN);
        drive(p.facade(-180,0,30,EAST));
        for(int x:new int[]{-194,-152,-138}){
            for(int s:SIDES){
                p.post(x+3*s,1,22,5,STRIPPED_SPRUCE_LOG);
                p.put(x+3*s,4,22,GOLD);
                p.put(x+3*s,6,22,LANTERN);
            }
            p.across(x-3,1,21,x+3,STRIPPED_SPRUCE_LOG);
            p.across(x-3,4,21,x+3,DARK_OAK_LOG);
            p.put(x-2,2,21,BARREL);
            p.put(x,2,21,x== -194?LOOM:x== -152?CRAFTING_TABLE:BREWING_STAND);
            p.put(x+2,2,21,POTTED_ORANGE_TULIP);
            p.lamp(x,5,20,1,false);
            for(int u=-4;u<=4;u++)for(int v=-2;v<=3;v++)
                p.put(x+u,6-Math.abs(v)/2,20+v,u%2==0?WOOL.white():x== -194?WOOL.yellow():WOOL.cyan());
        }
    }

    private static void span(Stonework p,int r,int spring){
        int rise=15-spring;
        p.box(-r,14,-3,r,17,3,STONE);
        for(int s:SIDES){
            int x=s*r;
            p.box(x-1,0,-3,x+1,16,3,LOW);
            p.box(x-2,0,-4,x+2,1,4,MID);
            p.box(x-2,spring-1,-4,x+2,spring,4,BOND);
            p.post(x,1,-4,16,PALE);
            p.post(x,1,4,16,PALE);
            for(int t:SIDES){
                p.put(x,2,4*t,GOLD);
                p.put(x,spring-1,t*4,GOLD);
                p.put(x,15,t*4,LIT);
                p.put(x,17,t*4,DARK);
            }
        }
        for(int d=-r+2;d<=r-2;d++){
            int h=spring+profile(d,r-1,rise);
            p.box(d,h,-3,d,15,3,STONE);
        }
        for(int z=-3;z<=3;z++)mould(p,0,1,z,r-1,spring-1,rise,LOW);
        for(int s:SIDES){
            mould(p,0,1,s*4,r-1,spring-1,rise,PALE);
            p.across(-r,16,s*4,r,LOW);
            p.across(-r,17,s*4,r,PALE);
            p.across(-r,18,s*3,r,ASHLAR);
            p.across(-r,19,s*3,r,MINT);
            for(int d=1-r;d<r;d+=2)p.put(d,20,s*3,STONE_BRICK_WALL);
            p.put(0,15,s*4,GOLD);
            p.put(0,16,s*4,LIT);
            p.lamp(0,14,s*4,3,false);
        }
    }

    private static void drive(Stonework p){
        // Rim and paddles span five blocks. The axle rests on two
        // buttresses outside the moving part of the wheel.
        for(int s:SIDES){
            p.box(-1,1,4*s,1,9,4*s,LOW);
            p.rib(-4,1,4*s,0,9,4*s,STRIPPED_DARK_OAK_LOG);
            p.rib(4,1,4*s,0,9,4*s,STRIPPED_DARK_OAK_LOG);
            p.put(0,9,4*s,GOLD);
            p.put(0,10,4*s,LIT);
            int z=s*2;
            ring(p,0,9,z,8,HOOP);
            ring(p,0,9,z,7,STRIPPED_DARK_OAK_LOG);
            ring(p,0,9,z,2,COPPER_ROSE);
            for(int i=0;i<8;i++){
                double theta=i*Math.PI/4;
                ray(p,0,9,z,theta,1,7,STRIPPED_SPRUCE_LOG);
                ray(p,0,9,z,theta,6,6,GOLD);
            }
        }
        for(int k=0;k<16;k++){
            double a=k*Math.PI/8;
            int u=(int)Math.round(8*Math.cos(a)),y=9+(int)Math.round(8*Math.sin(a));
            p.along(u,y,-2,2,k%2==1?SPRUCE_PLANKS:COPPER_ROSE);
        }
        p.along(0,9,-5,5,HOOP);
        p.put(0,9,-5,GOLD);
        p.put(0,9,5,GOLD);
    }
}
