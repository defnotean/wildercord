package dev.wildercord.world.sites;

import static dev.wildercord.world.sites.oathhold.FairDay.*;
import static net.minecraft.world.level.block.Blocks.*;

public class ScholarsWalkTest extends FairWalk {
    @Override protected int fieldOfView(){return 69;}

    private void sky(){
        square(ORRERY);
        shot("face",0,32,36,0,32,0);
        shot("portal",-4,23,29,0,16,0);
        shot("gallery",-22,43,50,0,30,0);
        shot("tower",29,44,49,0,31,0);
        shot("rise",0,37,54,0,30,0);
        shot("steps",0,4.61,24,1,14,4);
        shot("light",1,3.61,9,0,4,0);
        shot("dial",2,12.61,9,0,15,0);
        shot("brass",-4,12.9,4,0,14,0);
        shot("arm",3,39,24,0,44,0);
        shot("sun",3,47,18,0,44,0);
        shot("orbit",-13,53,25,0,44,0);
        time(17700);
        shot("night",7,36,52,0,29,0);
        shot("stars",8,42,27,0,44,0);
        server(()->{
            var path=walk();
            path.steps(x,10,z+11);
            path.near(x,10,z);
            check(at(x,12,z).is(LODESTONE),"telescope");
        });
    }

    private void book(){
        square(STACKS);
        shot("books",-34,34,41,0,20,0);
        shot("bones",25,35,39,0,23,0);
        shot("title",-31,24,21,-4,17,0);
        shot("volumes",-26,32,35,0,23,0);
        shot("spine",-35,20,4,-18,15,0);
        shot("head",25,43,12,9,39,0);
        shot("ribs",3,38,17,1,39,0);
        shot("street",-1,3.61,22,0,11,3);
        shot("foot",8,4,6,0,4,1);
        shot("hall",-2,12.61,6,-3,13,-4);
        shot("study",7,21.61,-6,3,22,0);
        shot("desk",3,30,5,0,30,9);
        shot("tables",10,35.2,-5,-1,27,2);
        shot("rose",-9,31.6,-7,3,28,3);
        shot("below",-4,30.61,7,3,40,1);
        time(17380);
        shot("midnight",-24,32,40,0,22,0);
        server(()->{
            var path=walk();
            path.steps(x+12,10,z-4);
            path.steps(x-12,19,z+4);
            path.steps(x+12,28,z-4);
            path.steps(x,28,z);
        });
    }

    private void garden(){
        square(LILY);
        shot("lily",0,24,34,0,22,0);
        shot("front",-2,30,37,0,23,0);
        shot("curve",-15,36,29,1,22,0);
        shot("bloom",-24,32,37,0,21,0);
        shot("wings",29,36,32,0,21,0);
        shot("flower",-17,40,21,0,35,0);
        shot("pollen",3,47,17,0,33,0);
        shot("gate",-2,4.61,23,0,11,0);
        shot("bed",2,4,8,0,7,0);
        shot("climb",8,5.61,10,8,14,-3);
        shot("glass",-6,18.68,-5,0,10,2);
        shot("bell",1,18.68,-4,0,19,-7);
        shot("dome",2,18.68,-5,1,27,2);
        time(18000);
        shot("lamps",6,25,40,0,19,0);
        shot("water",-5,5,5,1,9,-4);
        server(()->{
            var path=walk();
            for(int s:new int[]{-1,1})path.steps(x+s*8,17,z-5);
            path.steps(x,17,z-5);
            check(at(x,18,z-7).is(LODESTONE),"watering bell");
        });
    }

    private void music(){
        square(ORGAN);
        shot("pit",-2,21,33,0,21,-4);
        shot("stage",0,26,44,0,18,-3);
        shot("pipes",-24,28,38,0,19,-4);
        shot("tower",27,33,42,0,22,-3);
        shot("lyre",-4,34,13,0,32,-11);
        shot("mouth",-8,19,2,-5,19,-10);
        shot("approach",0,3.61,22,0,13,-4);
        shot("ground",2,3.61,10,0,6,0);
        shot("bridge",-3,10.61,-8,-11,12,0);
        shot("keys",-8,6,16,-3,1,9);
        shot("hall",0,10.61,-6,0,9,12);
        time(17990);
        shot("vespers",6,24,42,0,19,-4);
        shot("show",-9,6,20,0,12,-7);
        server(()->{
            var path=walk();
            for(int s:new int[]{-1,1})path.steps(x+3*s,8,z-10);
            for(int k=-12;k<=12;k++)path.steps(x+k,1,z+9);
            check(at(x,4,z).is(LODESTONE),"organ");
        });
    }

    @Override protected void record(){
        sky();
        book();
        garden();
        music();
    }
}
