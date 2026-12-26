package dev.wildercord.world.sites.masters;

import static net.minecraft.core.Direction.*;

public final class ResonanceGalleryTest extends SchoolGallery {
    @Override protected void checkHall(){
        for(int i=1;i<=90;i++)
            check(inside(8,i,2).is(net.minecraft.world.level.block.Blocks.LADDER),"Shaft at depth "+(90-i));
        check(inside(8,91,2).isAir() && inside(8,92,2).isAir(), "Covered shaft");
        check(inside(8,1,3).isAir() && inside(8,2,3).isAir(), "Exit to the shrine");
        for(int x=7;x<=9;x++)for(int y=1;y<=3;y++)
            check(!inside(x,y,11).isAir(),"Gap in the vault");
    }

    @Override protected void record(){
        for(boolean echo:new boolean[]{false,true}){
            visit(new ResonanceChamberPiece(0,0,0,echo?WEST:SOUTH,echo,90+ResonanceChamberPiece.ABOVE),6,1,4,8,1,14,echo?-14:-11);
            approach();
            view("terrace",75,69,-84,0,35,0);
            view("steel",-21,69,-64,1,77,1);
            view("street",-18,3,-86,0,37,0);
            view("spire",76,88,65,0,54,3);
            view("court",0,2.62,-17,0,10,0);
            view("descent",0,2.62,-4,0,1,0);
            view("well",0,2.1,0,0,-29,.1);
            view("seal",0,-87.38,2.5,0,-86.75,9);
            view("shrine",2,-85.0,7,-2,-87,1);
            view("horizon",0,38,-110,0,51,2);
            time(12900);
            view("evening",-30,23,-101,0,41,0);
            time(14000);
            view("night",0,9,-100,0,42,0);
            time(2600);
        }
    }
}
