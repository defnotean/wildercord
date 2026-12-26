package dev.wildercord.world.sites.water;

import dev.wildercord.world.dungeons.BuildingGallery;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

public final class ShoreViewsTest extends BuildingGallery {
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

    private boolean submerged;
    @Override protected int grade(){
        int sea=level.getChunkSource().getGenerator().getSeaLevel();
        return submerged?Math.max(level.getMinY()+4,sea-27):super.grade();
    }

    @Override protected void terrain(BoundingBox box,int grade,Block floor){
        if(floor!=WATER && !submerged){
            super.terrain(box,grade,floor);
            return;
        }
        int base=grade-(submerged?0:4);
        int line=grade+(submerged?25:0);
        for(int a=box.minX()-26;a<=box.maxX()+26;a++)for(int b=box.minZ()-26;b<=box.maxZ()+26;b++){
            int reach=Math.min(Math.min(a-box.minX(),box.maxX()-a),Math.min(b-box.minZ(),box.maxZ()-b));
            int bed=base+(reach< -24?line-base:(a+b+1120)%11==0?1:0);
            level.setBlock(new BlockPos(a,base,b),SANDSTONE.defaultBlockState(),2);
            for(int y=base+1;y<=line;y++){
                level.setBlock(new BlockPos(a,y,b),(y>bed?WATER:SANDSTONE).defaultBlockState(),2);
            }
        }
    }

    @Override protected void record(){
        mount("netweavervillage",new NetweaverVillagePiece(0,0,0,SOUTH),6,WATER);
        server(()->{
            block(5,10,5,LOOM);
            block(6,10,7,CHEST);
            open(8,10,6);
            open(18,10,8);
            open(12,10,18);
            open(13,10,15);
            open(12,10,4);
            block(11,29,2,LANTERN);
        });
        view("face",10,13,-25,13,16,11);
        view("shoulder",35,36,-19,13,16,11);
        view("return",-11,32,39,13,16,11);
        view("net",12,11.4,7,13,12,15);
        mount("pierboathouse",new PierBoathousePiece(0,0,0,WEST),10,WATER);
        server(()->{
            block(1,13,24,LECTERN);
            block(9,13,26,CHEST);
            open(5,13,20);
            for(int z=22;z<=27;z++)block(5,10,z,WATER);
            block(1,32,9,LANTERN);
        });
        view("face",-11,16,-18,5,20,17);
        view("shoulder",33,32,-5,5,17,14);
        view("return",-26,31,36,5,19,15);
        view("slip",5,12,30,5,13,22);
        mount("reedkeeperlanding",new ReedkeeperLandingPiece(0,0,0,EAST),6,WATER);
        server(()->{
            block(5,8,14,LECTERN);
            block(10,8,10,CHEST);
            block(4,8,11,LOOM);
            open(7,8,8);
            open(8,8,3);
            for(int z:new int[]{11,13})for(int x:new int[]{13,15})block(x,8,z,dev.wildercord.wildlife.WetlandGarden.REED);
        });
        view("face",6,13,-22,9,16,9);
        view("shoulder",28,33,-17,9,16,9);
        view("return",-12,30,33,9,16,9);
        view("reed",15,11,7,14,8,12);
        mount("watermill",new WatermillPiece(0,0,0,NORTH),8,WATER);
        server(()->{
            block(11,9,5,CHEST);
            block(4,9,3,GRINDSTONE);
            open(7,9,1);
            for(int y=9;y<=13;y++)block(3,y,5,LADDER);
            open(3,14,5);
            block(7,12,13,dev.wildercord.world.dungeons.Joinery.RUSSET);
        });
        view("face",3,13,-21,7,16,5);
        view("shoulder",26,24,25,7,15,7);
        view("return",4,13,34,7,15,8);
        view("grain",4,15.5,6,10,15,3);
        mount("icecamp",new IceCampPiece(0,0,0,SOUTH),6,PACKED_ICE);
        server(()->{
            block(8,7,14,CHEST);
            block(8,7,8,SOUL_CAMPFIRE);
            for(int x:new int[]{3,13})block(x,6,4,WATER);
            open(5,7,4);
            open(11,7,4);
            open(8,7,10);
        });
        view("face",5,12,-19,8,15,8);
        view("shoulder",24,30,-15,8,15,8);
        view("return",-10,27,29,8,15,8);
        view("camp",8,9.5,4,8,9,13);
        mount("lastcrossing",new LastCrossingPiece(0,0,0,WEST),12,WATER);
        server(()->{
            block(17,14,4,dev.wildercord.world.ferryman.FerrymanContent.BELL);
            block(20,14,4,LECTERN);
            block(20,14,6,CHEST);
            for(int z=0;z<35;z++){
                open(z,14,17);
                if(z!=4)open(17,14,z);
            }
            for(int x:new int[]{8,25})for(int z:new int[]{8,25})block(x,12,z,SEA_LANTERN);
        });
        view("face",14,22,-32,17,25,15);
        view("shoulder",46,51,-24,17,25,15);
        view("return",-14,46,52,17,25,15);
        time(18000);
        view("moon",47,39,-22,17,25,15);
        view("moor",17,15.5,8,17,27,27);
        time(2000);
        mount("lighthouse",new LighthousePiece(0,0,0,EAST),6);
        server(()->{
            block(8,3,6,CHEST);
            block(6,29,6,REDSTONE_LAMP);
            block(6,29,7,LEVER);
            open(6,7,3);
            open(6,29,3);
            for(int i=7;i<=28;i++)block(6,i,8,LADDER);
        });
        view("face",3,20,-39,6,23,6);
        view("shoulder",33,48,-32,6,23,6);
        view("return",-24,43,41,6,23,6);
        view("lens",6,30.55,3,6,29,7);
        server(()->{
            var lever=net.minecraft.core.BlockPos.containing(pos(6,29,7));
            var state=level.getBlockState(lever);
            state.useWithoutItem(level,level.getServer().getPlayerList().getPlayers().getFirst(),
                new net.minecraft.world.phys.BlockHitResult(pos(6,29,7),UP,lever,false));
        });
        client.waitTicks(4);
        server(()->check(at(6,29,6).getValue(net.minecraft.world.level.block.RedstoneLampBlock.LIT),"lever lit the lens"));
        time(18000);
        view("lit",24,31,-7,6,28,6);
        time(2000);
        mount("stiltsmokehouse",new StiltSmokehousePiece(0,0,0,NORTH),8,WATER);
        server(()->{
            block(10,10,5,CHEST);
            block(4,10,9,SMOKER);
            block(7,10,13,SMOKER);
            open(7,10,4);
            open(7,10,11);
            block(5,25,13,CAMPFIRE);
            block(9,23,13,CAMPFIRE);
        });
        view("face",4,12,-19,7,15,8);
        view("shoulder",23,30,-15,7,15,8);
        view("return",-11,27,29,7,15,8);
        view("smoke",7,11.4,9,7,11,13);
        mount("sunkenshrine",new SunkenShrinePiece(0,0,0,SOUTH),2,SANDSTONE);
        server(()->{
            block(8,5,4,CONDUIT);
            block(4,6,14,LECTERN);
            block(12,6,14,CHEST);
            block(8,5,10,WATER);
            open(8,3,7);
            open(8,6,10);
        });
        view("face",5,6,-12,8,9,9);
        view("shoulder",21,21,-9,8,9,9);
        view("return",-6,18,25,8,9,9);
        view("tablet",9,8,10,5,7,14);
        mount("tidepoolgrotto",new TidepoolGrottoPiece(0,0,0,WEST),5);
        server(()->{
            block(9,6,17,LECTERN);
            block(18,8,16,CHEST);
            block(13,1,16,SEA_LANTERN);
            for(int i=0;i<7;i++)open(13,6,i);
            for(int i=16;i<30;i++)open(13,i,13);
        });
        view("face",10,13,-27,13,16,11);
        view("shoulder",36,37,-21,13,16,11);
        view("return",-12,33,41,13,16,11);
        view("pool",12,9,10,13,5,16);
        submerged=true;
        mount("deepchapel",new SunkenShrinePiece(0,0,0,NORTH),2,SANDSTONE);
        client.waitTicks(35);
        server(()->{
            block(8,5,4,CONDUIT);
            block(12,6,14,CHEST);
            block(8,5,10,WATER);
            block(8,3,7,WATER);
            block(8,6,11,CARPET.cyan());
            for(int x=4;x<=12;x++)for(int z=9;z<=14;z++)for(int y=6;y<=9;y++)
                check(at(x,y,z).getFluidState().isEmpty(),"flooded "+x+","+y+","+z);
            check(at(8,7,11).isAir(),"dry room");
            if(grade()+22<level.getChunkSource().getGenerator().getSeaLevel())block(8,22,9,LIGHTNING_ROD.waxed().unaffected());
        });
        view("dive",6,11,-9,8,10,9);
        view("tunnel",8,3.6,4,8,3.6,9);
        view("inside",7,7.6,13,10,6,10);
    }
}
