package dev.wildercord.world.sites;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

/** Ground-level approaches, along the biggest remaining open stretches
 * of dry land. Keep the seed and lens. Where the new
 * street has a canopy, island or basin, step onto the next landing. */
public final class OpenRoadTest implements FabricClientGameTest {
    @Override public void runTest(ClientGameTestContext client){
        OathholdMegacityTest.visit(client,(world,ox,by,oz)->{
            class Camera{
                void at(String name,double x,double y,double z,double tx,double ty,double tz){
                    OathholdMegacityTest.lookAt(client,world,ox+x,by+y,oz+z,ox+tx,by+ty,oz+tz,9,77);
                    OathholdMegacityTest.shot(client,"curb_"+name);
                }
            }
            var road=new Camera();
            road.at("01_sand",-625.5,1.14,7.5,-610,3,-22);
            road.at("02_upper",-548.5,31.25,121.5,-596,0,67);
            road.at("03_south",-620.5,1.14,87.5,-563,5,80);
            road.at("04_trades",-532.5,1.14,81.5,-612,6,85);
            road.at("05_north",-558,1.14,-84,-609,5,-76);
            road.at("06_paving",-609.4,1.14,-81.5,-610,8,-55);
            road.at("07_courtyard",-112,1.14,13.5,-103,6,47);
            road.at("08_canal",82,3.21,80.5,100,7,86);
            road.at("09_hall",494,1.14,-208.5,497,7,-126);
            road.at("10_straight",487,1.14,-71,492,5,-131);
            road.at("11_ferry",489.5,1.14,-123.5,546,7,-120);
            road.at("12_roof",498,45,-65,490,5,-158);
            road.at("13_cross",492,1.14,136,482,4,78);
            road.at("14_other",490,1.14,69.5,490,7,137);
            road.at("15_banner",84.5,1.14,665,84.5,10.5,639);
            road.at("16_arcade",-79,1.36,633,5,6,627);
            road.at("17_square",19.5,2.1,-683,-8,6,-687);
            road.at("18_water",-83.5,1.14,-665,-83.5,10.5,-639);
            road.at("19_clock",0.5,1.14,-684.5,0.5,7.345,-669.5);
            road.at("20_silk",-67.51,1.14,631.627,-51,5.997,628);
            road.at("21_pearl",68.771,1.24,624.424,59,5.824,628);
            road.at("22_garden",-105.42,1.14,7.73,-112,6.115,20);
            road.at("23_reader",85.5,1.14,63.47,85.5,9.811,80);
            road.at("24_corner",484.5,1.14,-86.5,490,6,-70);
        });
    }
}
