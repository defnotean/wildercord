package dev.wildercord.world.sites;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/** Fixed pairs on each side of a district boundary, in the Overworld.
 * No stone plate, no fabricated void along the side of a landmark. */
public final class CityStreetTest implements FabricClientGameTest {
    @Override public void runTest(ClientGameTestContext client){
        OathholdMegacityTest.visit(client,(world,x,y,z)->{
            var trip=new Camera(client,world,x,y,z);
            trip.frame("01_solar",0,92,96,0,26,-115,17,86);
            trip.frame("02_wall",-27,3,24,-84,6,-19,12,74);
            trip.frame("03_high",44,47,-126,96,27,-178,11,74);
            trip.frame("04_training",-159,20,-64,-156,25,-137,10,76);
            trip.frame("05_west",-180,3,133,-200,9,47,11,76);
            trip.frame("06_terrace",80.2,1.32,122,86,10,83,10,74);
            trip.frame("07_border",92,2.11,196,179,10,194,11,76);
            trip.frame("08_inner",10,48,304,38,10,249,13,78);
            trip.frame("09_moat",140,5.4,241,43,14,256,12,74);
            trip.frame("10_street",3.5,2.5,446,0,9,360,16,76);
            trip.frame("11_walk",7,1.14,432,29,11,478,12,74);
            trip.frame("12_exchange",-56,24,701,0,30,571,13,74);
            trip.frame("13_approach",8,18,868,-7,16,958,11,73);
            trip.frame("14_square",650,56,12,517,23,34,14,74);
            trip.frame("15_dock",550,4,9,628,16,54,13,78);
            trip.frame("16_south",663,33,168,708,19,246,12,75);
            trip.frame("17_gate",860,15,76,962,12,122,12,74);
            trip.frame("18_north",772,45,-170,842,21,-244,13,72);
            trip.frame("19_crane",594,11,-86,531,10,-68,11,76);
            trip.frame("20_quay",578,11,16,519,19,5,11,72);
            trip.frame("21_tavern",558,9,44,519,13,55,11,72);
            trip.frame("22_road",418,63,11,340,6,14,13,82);
            trip.frame("23_port",318,3,4,485,15,1,13,74);
            trip.frame("24_over",123,92,70,49,25,-12,16,78);
        });
    }

    private record Camera(ClientGameTestContext client,TestSingleplayerContext world,int ox,int by,int oz) {
        void frame(String name,double x,double y,double z,double tx,double ty,double tz,int dist,int fov){
            OathholdMegacityTest.lookAt(client,world,ox+x,by+y,oz+z,ox+tx,by+ty,oz+tz,dist,fov);
            if(name.startsWith("01_"))client.waitTicks(130);
            OathholdMegacityTest.shot(client,"avenue_"+name);
            System.out.println("OATHHOLD STREET "+name+" "+x+","+y+","+z);
        }
    }
}
