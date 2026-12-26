package dev.wildercord.world.sites.farm;

import dev.wildercord.world.dungeons.BuildingGallery;
import net.minecraft.world.level.block.Block;

import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

public final class FarmViewsTest extends BuildingGallery {
    @Override protected int spacing(){return 144;}
    @Override protected int fieldOfView(){return 52;}
    @Override protected int delay(boolean first){return first?30:12;}

    private void block(int x,int y,int z,Block b){
        check(at(x,y,z).is(b),"wanted "+b+" at "+x+","+y+","+z+", found "+at(x,y,z));
    }

    private void open(int x,int y,int z){
        for(int i=0;i<2;i++){
            var state=at(x,y+i,z);
            check(state.getCollisionShape(level,net.minecraft.core.BlockPos.containing(pos(x,y+i,z))).isEmpty(),
                "blocked entrance "+x+","+y+","+z+" by "+state);
        }
    }

    @Override protected void record(){
        mount("windmill",new WindmillPiece(0,0,SOUTH),0);
        server(()->{
            block(11,1,10,SPRUCE_DOOR);
            block(10,7,12,CHEST);
            block(18,1,10,DISPENSER);
            open(11,1,8);
        });
        view("face",5,7,-26,11,12,13);
        view("shoulder",32,29,-16,11,10,13);
        view("return",-12,25,40,11,10,13);
        view("well",14,3,6,18,1,10);
        mount("apiary",new ApiaryPiece(0,0,WEST),0);
        server(()->{
            block(6,3,17,CHEST);
            block(9,5,17,BEEHIVE);
            for(int x:new int[]{3,6,12,15}){
                block(x,2,8,BEEHIVE);
                block(x,3,13,BEEHIVE);
            }
            open(9,2,8);
        });
        view("face",6,6,-23,9,9,11);
        view("shoulder",30,28,-18,9,9,11);
        view("return",-14,24,38,9,9,11);
        view("sheds",10,4,6,9,5,16);
        mount("herbalist",new HerbalistPiece(0,0,EAST),0);
        server(()->{
            block(8,1,5,OAK_DOOR);
            block(4,1,7,CHEST);
            block(11,6,7,CHEST);
            open(8,1,3);
        });
        view("face",5,3,-15,8,6,8);
        view("shoulder",22,19,-11,8,6,8);
        view("return",-7,16,26,8,6,8);
        view("glass",-16,7,-7,2,5,8);
        mount("granary",new GranaryPiece(0,0,NORTH),0);
        server(()->{
            block(16,1,13,CHEST);
            block(16,1,1,CHEST);
            block(14,2,3,BELL);
            open(10,1,6);
        });
        view("face",7,7,-28,10,10,12);
        view("shoulder",34,32,-22,10,10,12);
        view("return",-17,28,43,10,10,12);
        view("interior",10,2,6,10,5,18);
        mount("shepherd",new ShepherdPiece(0,0,SOUTH),0);
        server(()->{
            block(7,1,13,SPRUCE_DOOR);
            block(11,1,18,CHEST);
            block(3,1,14,LOOM);
            open(7,1,11);
        });
        view("face",9,3,-11,12,6,12);
        view("shoulder",26,19,-7,12,6,12);
        view("return",-3,16,30,12,6,12);
        view("door",9,3,4,7,5,14);
        mount("orchard",new OrchardPiece(0,0,WEST),0);
        server(()->{
            block(12,0,14,CHEST);
            block(12,1,14,ROOTED_DIRT);
            block(20,1,18,SPRUCE_DOOR);
            block(18,3,22,PISTON);
            open(12,1,9);
        });
        view("face",9,6,-18,12,9,12);
        view("shoulder",30,26,-13,12,9,12);
        view("return",-8,23,35,12,9,12);
        view("garden",12,2.45,9,11,4,14);
        mount("scarecrow",new ScarecrowPiece(0,0,EAST),0);
        server(()->{
            block(20,1,20,CHEST);
            open(17,1,14);
            open(18,1,5);
        });
        view("face",8,8,-26,11,11,10);
        view("shoulder",33,31,-20,11,11,10);
        view("return",-13,27,38,11,11,10);
        view("coat",17,9,-7,11,15,10);
        mount("mushroomring",new MushroomRingPiece(0,0,NORTH),4);
        server(()->{
            block(10,1,16,CHEST);
            for(int y=1;y<=13;y++)block(10,y,11,LADDER);
            open(10,5,0);
        });
        view("face",7,9,-21,10,12,10);
        view("shoulder",29,29,-16,10,12,10);
        view("return",-11,26,34,10,12,10);
        view("stalk",14,3,15,10,8,10);
    }
}
