package dev.wildercord.world.sites.masters;

import static net.minecraft.core.Direction.*;

public final class GroveCourtGalleryTest extends SchoolGallery {
    @Override protected void checkHall(){
        for(int start:new int[]{7,17})for(int z=4;z<=17;z++){
            int y=Math.min(13,z-3);
            check(!inside(start+1,y,z).isAir(),"missing stair "+z);
            for(int i=1;i<=2;i++)check(!inside(start+1,y+i,z).isSolidRender(),"blocked stair "+z);
        }
    }

    @Override protected void record(){
        for(boolean venom:new boolean[]{false,true}){
            visit(new RootTemplePiece(0,0,0,venom?WEST:SOUTH,venom),10,1,15,13,-2,18,venom?-14:-11);
            approach();
            view("terrace",75,69,-84,0,35,0);
            view("steel",-21,69,-64,1,77,1);
            view("street",-18,3,-86,0,37,0);
            view("spire",76,88,65,0,54,3);
            view("court",0,2.62,-17,0,10,0);
            view("pit",0,2.62,-2,0,-1,7);
            view("crown",0,16,0,0,17,6);
            view("mask",8,73,-84,0,89,-9);
            view("landmark",1,31,-116,0,52,0);
            time(12900);
            view("evening",-30,23,-101,0,41,0);
            time(14000);
            view("night",0,9,-100,0,42,0);
            time(2600);
        }
    }
}
