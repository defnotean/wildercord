package dev.wildercord.world.sites.masters;

import static net.minecraft.core.Direction.*;

public final class SkyCourtGalleryTest extends SchoolGallery {
    @Override protected void record(){
        for(boolean thunder:new boolean[]{false,true}){
            visit(new WindGatePiece(0,0,0,thunder?WEST:SOUTH,thunder),7,1,4,7,16,7,thunder?-14:-11);
            approach();
            view("terrace",75,69,-84,0,35,0);
            view("steel",-21,69,-64,1,77,1);
            view("street",-18,3,-86,0,37,0);
            view("spire",76,88,65,0,54,3);
            view("court",0,2.62,-17,0,10,0);
            view("climb",4,19,17,0,13,1);
            view("balcony",0,17.62,0,0,22,-35);
            time(12900);
            view("evening",-30,23,-101,0,41,0);
            time(14000);
            view("night",0,9,-100,0,42,0);
            time(2600);
        }
    }
}
