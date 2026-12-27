package dev.wildercord.world.sites;

import static dev.wildercord.world.sites.oathhold.FairDay.*;
import static net.minecraft.world.level.block.Blocks.LODESTONE;

public class DrapersWalkTest extends FairWalk {
    @Override protected int fieldOfView(){return 68;}

    private void mill(){
        square(LOOM);
        shot("arch",5,32,46,0,22,3);
        shot("high",-24,37,39,0,23,2);
        shot("weft",0,21,35,0,21,4);
        shot("cloth",4,16,19,-1,21,8);
        shot("bill",4,33,21,1,32,5);
        shot("shop",1,3.61,23,0,14,7);
        shot("gates",-3,5.6,19,1,9,7);
        shot("desk",0,3.61,8,-4,3,6);
        shot("below",-1,3.61,1,-4,4,-5);
        shot("handles",2,13.61,1,-1,13,-3);
        shot("other",-19,31,-46,0,20,-1);
        time(16400);
        shot("lights",4,30,45,0,24,5);
        server(()->{
            var path=walk();
            for(int i:new int[]{-10,10})path.steps(x+i,11,z+3);
            for(int i=-1;i<=1;i++)path.steps(x+3*i,11,z-1);
        });
    }
    private void elephant(){
        square(SPICE);
        shot("back",29,30,-38,1,20,0);
        shot("garden",2,17.7,11,0,19,-5);
        shot("balance",1,4,9,0,5,0);
        shot("spices",-3,3.61,3,-8,3,-2);
        shot("street",0,3.61,24,0,13,10);
        shot("market",-9,9,24,-2,6,12);
        shot("red",-13,23,42,0,20,0);
        shot("front",0,25,43,0,22,0);
        shot("yard",-21,31,42,0,21,0);
        shot("tusks",-20,32,24,-9,30,2);
        shot("ear",-26,29,2,-11,31,2);
        shot("saddle",12,42,19,2,39,3);
        time(15800);
        shot("gold",-10,26,39,-2,23,0);
        server(()->{
            var path=walk();
            path.steps(x,1,z+4);
            path.steps(x,14,z);
            for(int s:new int[]{-1,1})path.steps(x+12*s,14,z-5);
        });
    }
    private void cake(){
        square(CAKE);
        shot("layers",14,21,37,0,17,0);
        shot("side",-19,26,37,0,17,1);
        shot("pair",0,24,38,0,19,0);
        shot("wings",-9,39,21,0,33,0);
        shot("kiss",0,32,18,0,32,0);
        shot("selling",0,3.61,24,0,12,5);
        shot("cream",5,10,22,0,10,11);
        shot("slice",1,3.61,10,0,3,5);
        shot("table",4,11.61,4,0,11,1);
        shot("icing",0,19.61,3,-4,19,0);
        shot("pear",-1,27.61,5,-3,28,0);
        time(17200);
        shot("candles",-14,24,35,0,20,0);
        server(()->{
            var path=walk();
            path.steps(x+9,9,z-3);
            path.steps(x-6,17,z+3);
            path.steps(x+3,25,z-4);
            path.steps(x-3,25,z+1);
            check(at(x-3,27,z).is(LODESTONE),"swan");
        });
    }
    private void orchard(){
        square(ORCHARD);
        shot("branches",14,37,56,0,30,-1);
        shot("winding",-47,39,12,0,29,0);
        shot("root",1,3.61,24,0,11,9);
        shot("store",1,3.61,9,-4,4,5);
        shot("dance",0,14.61,10,0,15,1);
        shot("peel",11,14.61,3,15,15,2);
        shot("wish",-13,26.61,-9,-5,27,-6);
        shot("swirl",-5,26.61,-12,6,36,-12);
        shot("climb",11,38.61,-10,11,47,2);
        shot("watch",6,50.61,10,-1,43,17);
        time(13070);
        shot("dusk",-15,36,55,0,29,0);
        shot("lamp",17,22,43,0,24,2);
        shot("canopy",-14,23,29,-3,19,1);
        time(16800);
        shot("fire",9,36,55,0,29,0);
        shot("party",0,14.61,10,0,16,1);
        server(()->{
            var path=walk();
            path.steps(x,12,z+4);
            path.steps(x+15,12,z+2);
            path.steps(x-14,24,z-11);
            path.steps(x+13,36,z-13);
            int n=path.steps(x+6,48,z+10);
            check(at(x,13,z+1).is(LODESTONE),"orchard");
            System.out.println("NIGHT ORCHARD "+n+" steps from the curb to the last tea house");
        });
    }

    @Override protected void record(){
        mill();
        elephant();
        cake();
        orchard();
    }
}
