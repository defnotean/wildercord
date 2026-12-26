package dev.wildercord.world.sites;

public final class OuterFleetTest extends FleetWalk {
    private void routes(){
        channel(879);
        for(int s:new int[]{-1,1}){
            var route=new CityFootpath(level,169,742,-225,946,225).from(744,1,215*s);
            route.steps(942,1,215*s);
            check(at(s<0?842:854,3,209*s).is(net.minecraft.world.level.block.Blocks.LANTERN),"quay lights "+s);
            if(s<0)vessel(route,844,-150,-1,12,8,16,13);
            else vessel(route,844,150,1,9,5,8,8);
        }
    }

    private void chart(String n,double x,double y,double z,double a,double b,double c){
        ship("chart_"+n,844,-150,-1,x,y,z,a,b,c);
    }
    private void fire(String n,double x,double y,double z,double a,double b,double c){
        ship("fire_"+n,844,150,1,x,y,z,a,b,c);
    }

    @Override protected void record(){
        place("outer",739,-224,949,224,this::basin);
        server(this::routes);
        fire("proud",65,17,-68,1,22,0);
        loaded(842,16,150);
        fire("teeth",73,15,-28,42,22,0);
        fire("wake",4,13,-81,0,19,0);
        fire("shield",-16,6,27,-5,5,8);
        fire("oars",42,5,-30,9,5,-9);
        fire("stern",-66,13,23,-30,12,0);
        fire("sun",72,14,31,0,23,0);
        view("salt_sign",850,3.817,218,850,9.03,199);
        view("salt_line",863,5.2,212,850,6.663,199);
        fire("onboard",-18,10,-4,16,10,0);
        fire("cook",13,8,-2,31,10,-1);
        fire("boat",5,57,36,0,13,0);
        view("mole",869,7,32,881,6,-13);
        view("water",879,2,17,879,2,-20);
        chart("look",58,21,-70,0,24,0);
        loaded(846,16,-150);
        chart("sky",10,28,-89,0,26,0);
        chart("tide",74,21,27,3,27,0);
        chart("moon",61,29,4,4,30,0);
        chart("compass",42,29,-24,31,30,0);
        chart("sunset",-57,17,-42,-19,24,1);
        chart("dome",-46,28,18,-28,24,0);
        chart("lens",-22,19,2,-30,20,0);
        chart("deck",11,12,-5,32,19,2);
        chart("stern",-19,18,5,-30,20,0);
        chart("route",7,7,32,6,12,3);
        chart("above",-37,65,-56,0,21,0);
        view("twilight_sign",838,3.729,-218,838,9.34,-199);
        view("from_lens",840,3.531,-176,838,8.45,-199);
        time(18000);
        view("ring",838,6.147,-215,838,11.65,-199);
        chart("night",77,20,17,0,28,0);
        chart("lanterns",-26,10,-35,-14,11,0);
        fire("night",53,22,-62,2,16,0);
        fire("coals",14,10,5,30,10,0);
    }
}
