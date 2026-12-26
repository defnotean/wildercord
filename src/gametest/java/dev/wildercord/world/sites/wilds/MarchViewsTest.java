package dev.wildercord.world.sites.wilds;

import dev.wildercord.world.dungeons.BuildingGallery;
import net.minecraft.world.level.block.Block;

import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

public final class MarchViewsTest extends BuildingGallery {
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
        mount("dawnpavilion",new DawnPavilionPiece(0,0,SOUTH),0);
        server(()->{
            var d=((DawnPavilionPiece)piece).towardSunrise();
            int i=9+8*d[0],j=9+8*d[1];
            block(i,1,j,CHEST);
            block(i,4,j,REDSTONE_LAMP);
            block(i,5,j,DAYLIGHT_DETECTOR);
            for(int h=6;h<29;h++)block(i,h,j,AIR);
            block(9+6*d[0],2,9+6*d[1],dev.wildercord.content.WildercordBlocks.RUNE_SEAL);
            block(5,1,4,CHEST);
            open(9,1,5);
        });
        view("face",-28,9,10,9,12,9);
        view("shoulder",-12,27,-21,9,12,9);
        view("return",35,17,34,9,12,9);
        view("watch",8,2,8,14,2,9);
        mount("irongatehouse",new IronGatehousePiece(0,0,WEST),0);
        server(()->{
            block(2,2,0,STONE_BUTTON);
            block(3,1,1,IRON_DOOR);
            for(int i=1;i<=16;i++)block(1,i,5,LADDER);
            open(1,17,5);
            block(8,1,7,CHEST);
            block(22,1,5,CHEST);
            open(12,1,8);
            open(9,11,5);
            open(15,11,5);
            block(12,2,2,IRON_BARS);
            block(18,2,5,dev.wildercord.content.WildercordBlocks.RUNE_SEAL);
        });
        view("face",9,11,-37,12,14,6);
        view("shoulder",38,38,-30,12,14,6);
        view("return",-17,33,40,12,14,6);
        view("archers",10,13,7,15,12,4);
        mount("rimemonastery",new RimeMonasteryPiece(0,0,EAST),0);
        server(()->{
            open(6,1,13);
            block(6,1,20,LECTERN);
            for(int i=0;i<=5;i++){
            block(9,-i,14+i,STONE_BRICK_STAIRS);
            open(10,1-i,14+i);
            }
            block(6,-5,17,dev.wildercord.content.WildercordBlocks.RUNE_SEAL);
            block(4,-5,17,CHEST);
            open(17,1,15);
            block(18,14,17,BELL);
            block(2,1,3,CHEST);
            for(int i=1;i<=12;i++)block(16,i,19,LADDER);
        });
        view("face",8,11,-31,11,14,13);
        view("shoulder",38,39,-24,11,14,13);
        view("return",-18,34,47,11,14,13);
        view("nave",7,2.6,14,7,5,21);
        mount("sacredpigvillage",new SacredPigVillagePiece(0,0,NORTH),0);
        server(()->{
            open(6,1,9);
            open(17,1,8);
            open(7,1,17);
            open(11,1,17);
            block(7,1,14,OAK_FENCE_GATE);
            block(9,1,19,WATER_CAULDRON);
            block(5,1,5,CHEST);
            block(18,1,6,BARREL);
            block(12,1,10,CAMPFIRE);
            block(16,1,19,CARROTS);
        });
        view("face",14,8,47,12,10,10);
        view("shoulder",-11,29,39,12,10,10);
        view("return",36,18,-15,12,10,10);
        view("pen",7,2.8,11,8,1.5,17);
        mount("venomziggurat",new VenomZigguratPiece(0,0,SOUTH),0);
        server(()->{
            for(int i=0;i<=10;i++){
            block(11,i+1,i,STONE_BRICK_STAIRS);
            open(11,i+2,i);
            }
            block(14,12,13,CHEST);
            block(11,12,13,CAULDRON);
            block(11,1,8,CHEST);
            block(11,2,13,dev.wildercord.content.WildercordBlocks.RUNE_SEAL);
            block(3,0,-2,WATER);
            for(int z:VenomZigguratPiece.TRAPS){
            block(9,2,z,DISPENSER);
            block(13,2,z,DISPENSER);
            block(11,1,z,TRIPWIRE);
            }
        });
        view("face",8,13,-38,11,16,10);
        view("shoulder",40,43,-30,11,16,10);
        view("return",-21,38,47,11,16,10);
        view("wire",11,2.5,22,11,2,13);
        mount("voidlantern",new VoidLanternPiece(0,0,WEST),0);
        server(()->{
            open(7,1,4);
            block(9,1,6,CHEST);
            block(7,23,6,CHEST);
            block(7,13,8,dev.wildercord.content.WildercordBlocks.RUNE_SEAL);
            for(int y=1;y<=11;y++)block(9,y,7,LADDER);
            for(int y=12;y<=22;y++)block(7,y,9,LADDER);
        });
        view("face",4,21,-52,7,24,7);
        view("shoulder",43,57,-43,7,24,7);
        view("return",-33,51,53,7,24,7);
        view("lantern",15,41,-9,7,41,7);
        mount("dunetemple",new DuneTemplePiece(0,0,EAST),0);
        server(()->{
            block(10,1,3,SAND);
            open(10,2,3);
            block(15,1,14,CHEST);
            for(int i=-5;i<=-1;i++)block(5,i,10,LADDER);
            for(int x=9;x<=11;x++)for(int z=9;z<=11;z++)for(int y=-1;y<=0;y++)block(x,y,z,SAND);
            block(10,-4,13,dev.wildercord.content.WildercordBlocks.RUNE_SEAL);
            block(10,-5,15,CHEST);
            block(15,-5,15,SUSPICIOUS_SAND);
        });
        view("face",7,10,-32,10,13,8);
        view("shoulder",34,35,-26,10,13,8);
        view("return",-17,31,39,10,13,8);
        view("plug",9,4,5,10,0,10);
        mount("echopost",new EchoPostPiece(0,0,NORTH),0);
        server(()->{
            open(8,1,3);
            block(4,1,4,SCULK_SENSOR);
            block(12,1,8,CALIBRATED_SCULK_SENSOR);
            block(4,1,8,CHEST);
            block(8,1,12,CHEST);
            block(8,1,10,dev.wildercord.content.WildercordBlocks.RUNE_SEAL);
            block(8,1,7,LECTERN);
            var context=net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext.fromLevel(level);
            var tag=piece.createTag(context);
            check(new EchoPostPiece(tag).highCavern(),"cavern crown saved");
            tag.remove("HighCavern");
            check(!new EchoPostPiece(tag).highCavern(),"legacy height");
        });
        view("face",5,9,-28,8,12,7);
        view("shoulder",29,32,-22,8,12,7);
        view("return",-15,28,34,8,12,7);
        view("records",8,2.6,4,8,1.7,10);
        mount("emberoutpost",new EmberOutpostPiece(0,0,SOUTH),0);
        server(()->{
            open(9,1,0);
            open(5,1,6);
            open(13,1,6);
            open(9,1,8);
            block(3,1,15,CHEST);
            block(9,1,13,CHEST);
            block(9,2,10,dev.wildercord.content.WildercordBlocks.RUNE_SEAL);
            block(9,17,12,CAMPFIRE);
            var context=net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext.fromLevel(level);
            var tag=piece.createTag(context);
            check(new EmberOutpostPiece(tag).highCavern(),"cavern crown saved");
            tag.remove("HighCavern");
            check(!new EmberOutpostPiece(tag).highCavern(),"legacy height");
        });
        view("face",6,12,-35,9,15,8);
        view("shoulder",35,39,-28,9,15,8);
        view("return",-20,34,42,9,15,8);
        view("heart",9,3.2,1,9,2.6,10);
    }
}
