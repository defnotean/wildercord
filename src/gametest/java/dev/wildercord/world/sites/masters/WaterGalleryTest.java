package dev.wildercord.world.sites.masters;

import static net.minecraft.core.Direction.*;

public final class WaterGalleryTest extends SchoolGallery {
    @Override protected void checkHall(){
        for(int[] s:WaterfallShrinePiece.ledges()){
            int x=s[0],y=s[2],z=s[1];
            check(!inside(x,y,z).isAir(),"missing ledge");
            for(int h=1;h<=2;h++)check(!inside(x,y+h,z).isSolidRender(),"headroom "+x+"/"+y+"/"+z);
        }
    }

    @Override protected void record(){
        for(boolean tide:new boolean[]{false,true}){
            visit(new WaterfallShrinePiece(0,0,0,tide?WEST:SOUTH,tide),6,1,2,3,14,13,tide?-14:-11);
            approach();
            view("terrace",75,69,-84,0,35,0);
            view("steel",-21,69,-64,1,77,1);
            view("street",-18,3,-86,0,37,0);
            view("spire",76,88,65,0,54,3);
            view("court",0,2.62,-17,0,10,0);
            view("shrine",0,2.62,-8,0,5,4);
            view("koi",-20,25,-63,-37,28,-21);
            view("landing",2,13,-10,-2,11,5);
            time(12900);
            view("evening",-30,23,-101,0,41,0);
            time(14000);
            view("night",0,9,-100,0,42,0);
            time(2600);
        }
    }
}
