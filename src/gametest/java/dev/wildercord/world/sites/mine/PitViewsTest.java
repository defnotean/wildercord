package dev.wildercord.world.sites.mine;

import dev.wildercord.world.dungeons.BuildingGallery;
import net.minecraft.world.level.block.Block;

import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

public final class PitViewsTest extends BuildingGallery {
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
        mount("crystallab",new CrystalLabPiece(0,0,0,SOUTH),33);
        server(()->{
            block(10,33,10,SPRUCE_TRAPDOOR);
            open(10,34,7);
            open(17,34,14);
            block(7,7,12,LECTERN);
            block(8,7,7,CARTOGRAPHY_TABLE);
            block(13,7,8,BREWING_STAND);
            block(13,7,10,CHEST);
            block(10,7,14,CHEST);
            for(int y=7;y<33;y++)block(10,y,10,LADDER);
            for(int y=34;y<=42;y++)block(17,y,17,LADDER);
        });
        view("face",7,43,-30,10,46,10);
        view("shoulder",34,68,-24,10,46,10);
        view("return",-17,64,41,10,46,10);
        view("geode",14,10,6,8,8,12);
        mount("deepvault",new DeepVaultPiece(0,0,0,70,WEST),44);
        server(()->{
            block(8,44,5,SPRUCE_TRAPDOOR);
            open(8,45,3);
            open(8,45,2);
            for(int i=1;i<44;i++)block(8,i,5,LADDER);
            for(int i=7;i<=9;i++)for(int y=1;y<=3;y++)block(i,y,13,dev.wildercord.content.WildercordBlocks.RUNE_SEAL);
            block(6,2,13,MAGMA_BLOCK);
            block(10,2,13,MUD_BRICKS);
            block(13,1,8,CHEST);
            block(6,1,25,CHEST);
            block(10,1,25,CHEST);
            var context=net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext.fromLevel(level);
            var tag=piece.createTag(context);
            var current=new DeepVaultPiece(tag);
            check(current.surface()==44,"current shaft");
            check(current.wardedBoxes().equals(((DeepVaultPiece)piece).wardedBoxes()),"ward restored");
            var vent=new DeepVaultPiece(0,0,0,52,WEST).createTag(context);
            vent.remove("Headroom");
            var old=new DeepVaultPiece(vent);
            check(old.surface()==44,"old shaft");
            check(new DeepVaultPiece(old.createTag(context)).surface()==44,"saved old shaft");
        });
        view("face",5,52,-29,8,55,5);
        view("shoulder",29,74,-24,8,55,5);
        view("return",-15,70,32,8,55,5);
        view("seal",8,3.2,7,8,3,13);
        view("heart",8,3,16,8,3,25);
        mount("forgehall",new ForgeHallPiece(0,0,0,EAST),0);
        server(()->{
            open(11,1,1);
            block(11,1,10,ANVIL);
            block(11,1,12,CHEST);
            block(11,1,16,WATER_CAULDRON);
            block(2,1,6,CHEST);
            block(20,1,6,CHEST);
            block(3,1,10,SMITHING_TABLE);
        });
        view("face",10,11,-32,13,14,13);
        view("shoulder",40,39,-25,13,14,13);
        view("return",-17,34,48,13,14,13);
        view("hall",11,4,2,11,4,13);
        mount("basaltfoundry",new BasaltFoundryPiece(0,0,0,NORTH),0);
        server(()->{
            open(9,1,1);
            block(9,1,7,CAULDRON);
            block(10,1,18,CHEST);
            block(2,1,16,CHEST);
            for(int x:new int[]{4,14})for(int z=5;z<=13;z++)block(x,0,z,LAVA);
            block(9,1,14,ANVIL);
        });
        view("face",6,8,-27,9,11,7);
        view("shoulder",30,30,-22,9,11,7);
        view("return",-14,26,34,9,11,7);
        view("pour",9,3,2,9,3,11);
        mount("collapseddelve",new CollapsedDelvePiece(0,0,0,SOUTH),14);
        server(()->{
            open(8,14,1);
            for(int i=0;i<=9;i++){
                block(8,13-i,2+i,STONE_BRICK_STAIRS);
                open(8,14-i,2+i);
            }
            block(3,4,16,CHEST);
            block(11,4,24,CHEST);
            block(8,4,20,GRAVEL);
            open(8,4,23);
        });
        view("face",5,21,-29,8,24,6);
        view("shoulder",29,44,-23,8,24,6);
        view("return",-15,40,33,8,24,6);
        view("miner",7,5.6,22,10,5,24);
        mount("hillsidemine",new HillsideMinePiece(0,0,0,WEST),4);
        server(()->{
            block(4,1,5,CAULDRON);
            for(int z=0;z<=30;z++){
                block(7,5,z,RAIL);
                open(7,5,z);
            }
            block(12,5,7,BARREL);
            block(12,5,5,CHEST);
            block(10,5,30,CHEST);
        });
        view("face",4,11,-27,7,14,8);
        view("shoulder",28,34,-21,7,14,8);
        view("return",-16,30,35,7,14,8);
        view("adit",7,6.6,14,7,6.6,28);
        mount("minersrest",new MinersRestPiece(0,0,0,EAST),0);
        server(()->{
            block(5,5,3,BELL);
            block(5,12,4,BELL);
            block(3,2,3,CHEST);
            block(5,-3,15,LANTERN);
            for(int z=1;z<=14;z++)open(5,2,z);
        });
        view("face",2,9,-31,5,12,4);
        view("shoulder",26,32,-25,5,12,4);
        view("return",-18,28,31,5,12,4);
        view("offering",5,3.8,1,4,3,5);
        mount("prospectorcamp",new ProspectorCampPiece(0,0,0,NORTH),0);
        server(()->{
            block(5,1,8,CHEST);
            block(20,9,17,CHEST);
            for(int y=1;y<=8;y++)block(19,y,16,LADDER);
            open(19,9,16);
            block(12,1,6,CAMPFIRE);
            for(int z=13;z<=21;z++)block(12,1,z,WATER);
            block(8,1,14,WATER_CAULDRON);
        });
        view("face",9,8,-26,12,11,11);
        view("shoulder",35,32,-20,12,11,11);
        view("return",-13,28,40,12,11,11);
        view("sluice",12,4,11,12,2,20);
    }
}
