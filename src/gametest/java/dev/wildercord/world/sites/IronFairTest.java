package dev.wildercord.world.sites;

import static dev.wildercord.world.sites.oathhold.FairDay.*;
import static net.minecraft.world.level.block.Blocks.*;

public class IronFairTest extends FairWalk {
    @Override protected int fieldOfView(){return 66;}
    private void wheel(){
        square(WHEEL);
        shot("frame",.6,26,42,0,21,0);
        shot("ride",-24,18,29,0,19,0);
        shot("time",0,3.9,23,0,16,0);
        shot("counter",7,3.58,10,13,4,13);
        shot("board",0,3.61,13,1,3.78,1);
        shot("car",7.751,6,2.6,1,4,0);
        shot("view",12.24,39,9.96,2,38,0);
        shot("mechanism",-4,24,16,0,23,6);
        time(18000);
        shot("hour",-6,31,42,0,20,0);
        server(()->{
            var path=walk();
            path.steps(x,1,z);
            path.steps(x,1,z+6);
            path.near(x+2,1,z+7);
            check(at(x+2,2,z+7).is(LODESTONE),"boarding point");
        });
    }
    private void kiln(){
        square(KILNS);
        shot("stacks",4,38,41,0,19,0);
        shot("sisters",30,25,28,0,16,0);
        shot("low",3,4,22,1,13,0);
        shot("fire",1,4.581,10,0,4,4);
        shot("up",0,10.88,9,8,11,9);
        shot("lift",6,5,17,0,6,12);
        shot("work",7,4,22,11,5,14);
        time(17700);
        shot("burn",2,9,25,6,9,2);
        server(()->{
            var path=walk();
            for(int s:new int[]{-1,1}){
                path.steps(x+4*s,9,z-10);
                path.steps(x+9*s,9,z);
            }
            path.steps(x,9,z+8);
            path.steps(x,1,z+7);
        });
    }
    private void tea(){
        square(KETTLE);
        shot("pour",-9,27,41,0,19,0);
        shot("pot",-21,31,28,0,19,0);
        shot("moth",1,8,23,0,16,9);
        shot("gather",13,4.197,21,11,5,13);
        shot("steps",-15,4.487,10,-15,8,2);
        shot("hearth",0,4.61,7,0,3,1);
        shot("cups",-8,12.37,1,2,12,-3);
        shot("roof",4,14,2,-2,24,0);
        time(17500);
        shot("late",-8,22,43,0,17,0);
        server(()->{
            var path=walk();
            path.steps(x,1,z+4);
            for(int side:new int[]{-1,1}){
                path.steps(x+side*15,9,z);
                path.steps(x+side*5,9,z);
            }
        });
    }
    private void pigeons(){
        square(ROOKERY);
        shot("spire",7,40,51,0,30,0);
        shot("carrier",-24,27,31,-2,21,0);
        shot("lane",3,6,22,0,17,0);
        shot("bell",1,28,18,0,29,0);
        shot("houses",-7,21,19,-11,19,11);
        shot("post",-1,3.618,1,-6,3,-2);
        shot("sort",5,13,1,0,13,-4);
        time(16800);
        shot("lights",1,23,43,0,24,0);
        server(()->{
            var path=walk();
            path.steps(x,1,z);
            path.steps(x,11,z);
        });
    }
    @Override protected void record(){
        wheel();
        kiln();
        tea();
        pigeons();
    }
}
