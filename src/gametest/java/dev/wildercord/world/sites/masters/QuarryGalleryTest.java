package dev.wildercord.world.sites.masters;

import static net.minecraft.core.Direction.*;

public final class QuarryGalleryTest extends SchoolGallery {
    @Override protected void record(){
        for(boolean iron:new boolean[]{false,true}){
            visit(new QuarryHallPiece(0,0,0,iron?WEST:SOUTH,iron),6,1,3,9,-2,7,iron?-14:-11);
            approach();
            view("terrace",75,69,-84,0,35,0);
            view("steel",-21,69,-64,1,77,1);
            view("street",-18,3,-86,0,37,0);
            view("spire",76,88,65,0,54,3);
            view("court",0,2.62,-17,0,10,0);
            view("pit",0,2.62,-5,0,-1,1);
            view("machine",16,66,-62,0,79,-5);
            view("landing",-18,14,-26,-24,14,-36);
            view("witness",0,31,-107,0,46,-5);
            time(12900);
            view("evening",-30,23,-101,0,41,0);
            time(14000);
            view("night",0,9,-100,0,42,0);
            time(2600);
        }
    }
}
