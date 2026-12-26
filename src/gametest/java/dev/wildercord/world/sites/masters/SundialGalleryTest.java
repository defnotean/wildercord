package dev.wildercord.world.sites.masters;

import static net.minecraft.core.Direction.*;

public final class SundialGalleryTest extends SchoolGallery {
    @Override protected void record(){
        for(boolean hourglass:new boolean[]{false,true}){
            visit(new SundialCourtPiece(0,0,0,hourglass?WEST:SOUTH,hourglass),6,1,6,9,1,18,hourglass?-14:-11);
            approach();
            view("terrace",75,69,-84,0,35,0);
            view("steel",-21,69,-64,1,77,1);
            view("street",-18,3,-86,0,37,0);
            view("spire",76,88,65,0,54,3);
            view("court",0,2.62,-17,0,10,0);
            view("clock",1,11,-12,0,7,0);
            view("seal",2,2.62,2,0,4,6);
            view("guard",-30,45,-61,-39,65,0);
            time(12900);
            view("evening",-30,23,-101,0,41,0);
            time(14000);
            view("night",0,9,-100,0,42,0);
            time(2600);
        }
    }
}
