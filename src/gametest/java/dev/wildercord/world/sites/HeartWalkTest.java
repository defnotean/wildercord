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
    private void doors(int side){
        var path=new CityFootpath(level,169,side*201-19,-52,side*201+19,-3).from(208*side,0,-44);
        for(int x=185;x<=218;x++)for(int z=-39;z<=-35;z++)path.steps(x*side,0,z);
        for(int z=-49;z<=-32;z++)for(int x=206;x<=210;x++)path.steps(x*side,0,z);
        for(int x=-4;x<=4;x++)path.steps(194*side+x,0,-42);
        for(int u=-2;u<=2;u++){
            path.steps(214*side+u,0,-43);
            path.steps(214*side+u,0,-45);
        }
        for(int z=-32;z<=-5;z++)for(int x=208;x<=210;x++)path.steps(x*side,0,z);
        if(side>0){
            check(at(199,1,-14).is(net.minecraft.world.level.block.Blocks.CAMPFIRE),"quilt fire");
            for(int u=-3;u<=3;u++)for(int v=-3;v<=3;v++)if(u!=0 || v!=0)path.steps(199+u,0,v-14);
            path.steps(199,0,-20);
        }else{
            path.steps(-190,0,-23);
            path.steps(-190,0,-18);
        }
        path.near(201*side,0,-40);
        book(201*side,1,-40,3);
        check(at(203*side,6,-38).is(net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT),"beacon on the wall road");
    }
    @Override protected void record(){
        time(5390);
        street("heart",-236,-94,236,223);
        for(int s:new int[]{-1,1}){
            String end=s<0?"west":"east";
            walk(end+"_stairs",185*s,-38,212*s,-41);
            loaded(208*s,0,-39);
            server(()->doors(s));
            walk(end+"_wall",217*s,-39,189*s,-38);
            walk(end+"_cross",208*s,-49,208*s,-12);
            view(end+"_apothecary",208*s,2.62,-33,196*s,6.74,-43);
            view(end+"_table",198*s,2.62,-37.51,194*s,3.218,-44.2);
            view(end+"_house",190.57*s,12.33,-28.413,194*s,11.785,-44);
            view(end+"_counter",194.3*s,2.74,-37.503,194*s,2.34,-43.51);
            view(end+"_wagon",211*s,2.65,-37,214*s,3.143,-43);
            view(end+"_beds",186*s,2.62,-36,191*s,2.65,-33);
            view(end+"_length",(s>0?201:186)*s,25,-26,200*s,5.6,-42);
            view(end+"_bottle",197.33*s,5.84,-32.82,194*s,12.57,-44);
            view(end+"_above",212*s,29,-23,200*s,1,-40);
        }
        view("coverlet",198.75,4.31,-3,199,6.84,-22);
        view("warp",208,2.66,-16,199,3,-16);
        walk("open",209,-5,208,-40);
        walk("green",-209,-5,-208,-40);
        view("honey",-190,3.31,-14,-190,2.83,-21);
        view("foxstreet",214,31,7,200,4,-22);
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
        view("fox_light",193.17,3.46,-6.19,198,6.603,-18);
        view("west_dusk",-214,2.67,-37.2,-194,8,-41);
        view("east_dusk",188,2.67,-37.25,212,7,-42);
        walk("late",26,150,-3,167);
        walk("lamps",-171,9,-138,6);
        view("evening",80,3.26,147,88,6,135);
    }
    @Override protected void afterClose(TestWorldSave save){}
}
