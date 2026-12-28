package dev.wildercord.world.sites;

import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;

/** Return to the long walks at ordinary traveller height. Include
 * the spaces between landmarks and the view from either direction. */
public final class HeartWalkTest extends CrewWalkTest {
    @Override protected int fieldOfView(){return 69;}
    @Override protected int distance(){return 11;}
    @Override protected int delay(boolean first){return first?82:22;}
    private void walk(String name,int x,int z,int tx,int tz){
        server(()->{
            for(int y=1;y<=2;y++){
                var b=at(x,y,z);
                check(b.getCollisionShape(level,net.minecraft.core.BlockPos.containing(pos(x,y,z))).isEmpty(),
                    "obstructed walk "+name+" at "+x+","+z+" by "+b);
            }
        });
        view(name,x,2.62,z,tx,4.97,tz);
    }
    @Override protected void record(){
        time(5390);
        street("heart",-224,-80,143,223);
        walk("west",-171,9,-138,6);
        walk("arcade",-146,7,-176,7);
        walk("beyond",-188,-9,-157,-10);
        walk("return",-157,-11,-186,-9);
        walk("aqueduct",-211,-32,-209,-7);
        walk("press",-189,5,-155,10);
        view("apple",-179.32,2.73,5.21,-180,5.08,13);
        view("pavilion",-145,3.27,5.24,-154,3.13,13);
        view("waterbar",-170,2.91,8.03,-161,3.27,2);
        view("crossroads",-161,26,-5,-165,0,9);
        view("palace",0,3.21,-7,0,14,-44);
        view("parade",3,3.14,-10,-41,5,-11);
        walk("quay",26,150,55,149);
        walk("courts",87,141,72,120);
        walk("inn",88,146,50,151);
        walk("sun",0,151,36,150);
        walk("gallery",0,151,-35,150);
        walk("cloth",-29,150,-64,150);
        walk("hats",-29,150,-9,155);
        walk("fruit",37,151,12,148);
        view("seam",-30.8,2.61,153.87,-31,5.99,143);
        view("bluehat",31.43,2.72,153.03,31,5.91,143);
        view("whorl",89.52,2.91,147,86,6.8,134);
        view("length",-56,2.62,152,-91,5.01,152);
        view("southbank",2,25,150,26,0,150);
        walk("water",-29,150,-3,128);
        walk("south",0,208,0,172);
        view("approach",6,31,206,4,0,144);
        time(13981);
        walk("late",26,150,-3,167);
        walk("lamps",-171,9,-138,6);
        view("evening",80,3.26,147,88,6,135);
    }
    @Override protected void afterClose(TestWorldSave save){}
}
