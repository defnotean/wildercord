package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.Playbill;

/** Matched pedestrian views at five intersections with long sightlines.
 * The palace, harbour and upper terraces have different walking levels. */
public final class ThroughStreetsTest extends CrewWalkTest {
    @Override protected int fieldOfView(){return 72;}
    @Override protected int distance(){return 7;}
    @Override protected int delay(boolean first){return first?70:18;}
    private void corner(String name,int x,int z){
        street(name,x-51,z-51,x+50,z+50,true);
        time(2728);
        view("top",x+4.6,27,z-9,x,0,z);
        loaded(x,0,z);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,262);
    }
    @Override protected void record(){
        corner("dough",577,-278);
        view("north",577.28,2.62,-267.13,577,3.17,-279);
        view("south",578.66,2.62,-286,577,3.01,-273);
        view("counter",575.142,2.646,-283.898,580.36,4.52,-274.985);
        view("wheat",577.376,2.749,-285.177,577.5,5.008,-274.5);
        view("east",573.94,2.62,-281.85,583,4.311,-274);
        time(14139);
        view("night",575.12,2.62,-270.16,577.78,4.28,-282.74);

        corner("lodge",-284,275);
        view("north",-282.18,2.62,284.31,-283,3.115,272);
        view("south",-285.15,2.62,266.16,-283,3.78,278);
        view("west",-279,2.62,271.15,-291,3.28,277);
        time(13779);
        view("night",-285.51,2.62,269.22,-280,4.08,283);

        corner("steps",21,-25);
        view("wall",30.531,3.371,-26.278,17.424,6.925,-27.063);
        view("square",28.118,2.642,-17.691,18.153,4.959,-27.068);
        view("west",30,2.62,-30.784,13,3.928,-26);
        view("south",16.038,2.62,-33.69,24,3.16,-20);
        view("north",23.286,2.62,-18.18,17,3.22,-32);
        time(14373);
        view("bell",30.126,3.621,-30.196,17.5,6.766,-27.16);
        view("night",14.316,2.62,-20.54,29,4.178,-31.6);

        corner("dock",345,-34);
        view("south",344.661,3.62,-40.37,346,3.557,-30);
        view("west",351.91,3.62,-36.38,341,4,-32);
        view("east",338.245,2.62,-34.235,351,4.862,-34);
        time(14417);
        view("night",342.91,3.62,-37.66,347.14,3.996,-30);

        corner("shelf",-31,-442);
        view("north",-31.828,3.62,-438.12,-30,4.603,-450);
        view("east",-39.421,3.62,-445.68,-26.93,4.664,-443);
        view("south",-34.144,3.62,-448.11,-31.74,3.922,-436);
        time(13552);
        view("night",-25.014,3.62,-446.197,-35.854,4.1,-442);
    }
    @Override protected void afterClose(net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.level!=null && mc.player!=null && Playbill.watching(mc.player)!=null,434);
            again.getServer().waitFor(s->{
                var desk=new net.minecraft.core.BlockPos(-32,171,-442);
                return s.overworld().hasChunkAt(desk) && !s.overworld().getEntitiesOfClass(
                    dev.wildercord.world.sites.oathhold.OathholdCitizen.class,
                    new net.minecraft.world.phys.AABB(desk).inflate(10,4,10),a->a.workplace().equals(desk)).isEmpty();
            },333);
        }
    }
}
