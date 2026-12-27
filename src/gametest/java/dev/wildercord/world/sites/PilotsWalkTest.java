package dev.wildercord.world.sites;

import static dev.wildercord.world.sites.oathhold.FairDay.*;
import static net.minecraft.world.level.block.Blocks.LODESTONE;

public class PilotsWalkTest extends FairWalk {
    @Override protected int fieldOfView(){return 69;}
    private void shell(){
        square(SHELL);
        shot("crescent",4,27,44,0,22,2);
        shot("whorl",-15,29,42,0,24,2);
        shot("spire",25,36,38,0,24,1);
        shot("street",1,3.61,24,0,13,7);
        shot("min",-4,3.61,8,-4,3.15,6);
        shot("stair",10,3.61,21,8,17,2);
        shot("deck",9,14.61,7,9,16,0);
        shot("compass",10,18,20,9,28,6);
        shot("ribs",-8,27,25,-6,28,5);
        shot("table",-4,14.61,2,-8,14,-3);
        shot("west",-24,28,-37,0,24,1);
        time(14060);
        shot("evening",7,26,41,0,22,3);
        server(()->{
            var path=walk();
            path.steps(x+9,13,z+4);
            path.steps(x-5,13,z+3);
            path.steps(x+1,13,z-6);
            check(at(x+9,14,z+2).is(LODESTONE),"compass rose");
        });
    }
    private void reef(){
        square(REEF);
        shot("under",0,5,15,0,17,1);
        shot("water",1,15,2,0,18,0);
        shot("ray",2,12,2,3,18,0);
        shot("floor",-1,8,1,0,17,0);
        shot("street",1,3.61,24,0,13,4);
        shot("osa",-4,3.61,8,-4,3.15,6);
        shot("arch",2,26,44,0,20,0);
        shot("coral",-14,19,32,0,17,2);
        shot("tower",23,29,46,0,22,0);
        shot("fish",1,21,12,0,18,0);
        shot("slopes",-10,13.61,7,-15,18,2);
        shot("mid",1,24.61,4,1,23,0);
        shot("floorlight",-4,25.61,3,1,21,2);
        shot("underarch",-1,5,23,1,17,3);
        shot("gold",-1,24.61,3,0,31,0);
        shot("dome",23,39,-31,0,25,0);
        time(16012);
        shot("evening",-4,18,43,0,20,0);
        shot("salmon",1,14,17,1,18,0);
        server(()->{
            var path=walk();
            for(int s:new int[]{-1,1}){
                path.steps(x+11*s,12,z+7);
                path.steps(x+11*s,23,z-6);
                path.steps(x+8*s,23,z+3);
            }
            path.steps(x,23,z+2);
            check(at(x,24,z).is(LODESTONE),"ray viewer");
        });
    }
    private void bell(){
        square(BELL);
        shot("yard",10,25,44,0,21,0);
        shot("brass",0,26,45,0,21,0);
        shot("lock",-21,19,42,0,19,0);
        shot("front",-1,16,36,0,18,1);
        shot("street",1,3.61,23,0,13,2);
        shot("pool",1,5.61,16,0,6,6);
        shot("wharf",5,9,22,0,7,3);
        shot("bram",-4,3.61,8,-4,3.15,6);
        shot("east",11,8.61,9,11,10,-3);
        shot("gates",13,8.61,-3,0,12,-3);
        shot("handles",1,8.61,-3,0,10,-8);
        shot("touch",-1,8.61,-6,0,10,-8);
        shot("window",0,8.61,-2,0,16,8);
        shot("eye",0,17,18,0,17,5);
        shot("chains",12,32,18,1,29,1);
        time(13635);
        shot("night",6,18,39,0,21,0);
        server(()->{
            var path=walk();
            for(int s:new int[]{-1,1}){
                path.steps(x+11*s,7,z-3);
                path.steps(x+4*s,7,z-7);
            }
            path.steps(x,7,z-5);
            path.steps(x,4,z+15);
            check(at(x,9,z-8).is(LODESTONE),"valve");
        });
    }

    private void airship(){
        square(KOI);
        shot("kites",15,37,48,0,29,0);
        shot("landing",-18,35,48,0,29,-2);
        shot("lift",1,28,51,0,28,1);
        shot("bow",28,33,38,0,30,0);
        shot("paint",7,43,32,0,42,-2);
        shot("other",-2,38,-43,1,35,-3);
        shot("face",24,43,16,14,42,-3);
        shot("silk",-24,39,29,-8,42,-1);
        shot("corner",28,26,19,8,20,0);
        shot("street",-4,3.61,22,0,13,4);
        shot("rei",-4,3.61,8,-4,3.15,6);
        shot("slip",-10,10.61,10,5,19,10);
        shot("wharf",7,20.61,10,5,21,1);
        shot("hold",8,20.61,-3,-9,20,-3);
        shot("rudder",6,20.61,-3,10,21,-3);
        shot("cabin",-4,20.61,-3,-9,20,-3);
        shot("cherries",.814,20.61,-2,.534,23,-6);
        shot("trunk",-6.061,21.461,-3.146,-7,20.846,-5);
        shot("maps",-7,21.658,-3,-9,21,-3);
        shot("light",-6,22.1,1,-6,21,-4);
        shot("screw",17,20,12,14,20,3);
        time(13620);
        shot("dusk",12,33,49,0,28,-2);
        time(16200);
        shot("shine",6,29,45,0,28,-2);
        server(()->{
            var path=walk();
            path.steps(x-12,9,z+10);
            path.steps(x+7,19,z+7);
            path.steps(x,19,z-3);
            path.steps(x-7,19,z-3);
            int steps=path.steps(x+9,19,z-3);
            check(at(x+10,20,z-3).is(LODESTONE),"wheel");
            System.out.println("KOI "+steps+" steps from the street to the wheel");
        });
    }

    @Override protected void record(){
        shell();
        reef();
        bell();
        airship();
    }
}
