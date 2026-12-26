package dev.wildercord.world.sites.masters;

import static net.minecraft.core.Direction.*;

public final class StarGalleryTest extends SchoolGallery {
    @Override protected void record(){
        for(boolean dawn:new boolean[]{false,true}){
            visit(new StarTerracePiece(0,0,0,dawn?WEST:SOUTH,dawn),6,4,5,8,4,15,dawn?-14:-11);
            approach();
            view("terrace",75,69,-84,0,35,0);
            view("steel",-21,69,-64,1,77,1);
            view("street",-18,3,-86,0,37,0);
            view("spire",76,88,65,0,54,3);
            view("court",0,2.62,-17,0,10,0);
            view("chart",-4,5.62,-4,0,24,3);
            view("atlas",4,13,-10,0,4,0);
            view("seal",-3,5.62,-2,0,6,4);
            view("library",-2,29.6,13,0,29,1);
            view("stair",9,2,14,9,11,26);
            view("horizon",0,38,-110,0,51,2);
            time(12900);
            view("evening",-30,23,-101,0,41,0);
            time(14000);
            view("night",0,9,-100,0,42,0);
            time(2600);
        }
    }
}
