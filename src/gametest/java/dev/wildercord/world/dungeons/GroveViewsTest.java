package dev.wildercord.world.dungeons;

import dev.wildercord.world.dungeons.BuildingGallery;
import net.minecraft.world.level.block.Block;
import dev.wildercord.aura.world.*;
import net.minecraft.core.BlockPos;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

public final class GroveViewsTest extends BuildingGallery {
    @Override protected int spacing(){return 144;}
    @Override protected int fieldOfView(){return 52;}
    @Override protected int delay(boolean first){return first?51:19;}

    private void block(int x,int y,int z,Block b){
        check(at(x,y,z).is(b),"wanted "+b+" at "+x+","+y+","+z+", found "+at(x,y,z));
    }

    private void open(int x,int y,int z){
        var shape=at(x,y,z).getCollisionShape(level,BlockPos.containing(pos(x,y,z)));
        // Mist and ash are a single carpet layer. Demand two clear
        // blocks above them as well, so the player's head still fits.
        int floor=!shape.isEmpty() && shape.max(net.minecraft.core.Direction.Axis.Y)<=1.0/16?1:0;
        for(int i=floor;i<floor+2;i++){
            var state=at(x,y+i,z);
            check(state.getCollisionShape(level,net.minecraft.core.BlockPos.containing(pos(x,y+i,z))).isEmpty(),
                "blocked entrance "+x+","+y+","+z+" by "+state);
        }
    }

    @Override protected void record(){
        mount("mojitogrove",new MojitoGrovePiece(0,0,0,SOUTH),8);
        server(()->{
            resident(Guardians.MOJITO,25,9,26);
            for(int z=0;z<=21;z++)open(25,9,z);
            block(28,9,4,CHEST);
            block(17,9,22,SLIME_BLOCK);
            block(22,9,6,CAULDRON);
        });
        view("face",24,11,-35,25,22,9);
        view("shoulder",58,31,-21,25,21,14);
        view("return",1,52,58,25,16,30);
        view("collar",21,11,-9,25,21,9);
        view("below",25,10.65,2,25,11,26);
        view("monument",34,12,37,25,11,32);
        view("sleep",27,11.1,17,25,11,26);
        mount("ashenglade",new AshenGladePiece(0,0,0,WEST),8);
        server(()->{
            resident(Guardians.ASHEN_STAG,24,9,22);
            for(int z=0;z<=19;z++)open(24,9,z);
            block(27,9,4,CHEST);
            block(24,9,26,CinderAntler.BLOCK);
            for(int[] t:AshenGladePiece.TRUNKS)check(!at(t[0],9,t[1]).isAir(),"fallen trunk");
        });
        view("face",24,18,-25,24,26,30);
        view("shoulder",65,40,-3,24,24,30);
        view("return",-15,48,64,24,23,28);
        view("day",25,11,12,24,22,30);
        view("stag",19,11,15,24,11,22);
        view("entry",22,11,-4,24,14,8);
        view("shed",18,10.7,24,24,10,25);
        time(13500);
        view("coals",25,17,-17,24,26,30);
        view("skull",27,16,14,24,20,28);
        time(4000);
        mount("barrowfield",new BarrowFieldPiece(0,0,0,EAST),6);
        server(()->{
            resident(Guardians.LANTERN_BEARER,22,6,28);
            for(int z=0;z<=20;z++)open(22,7,z);
            block(24,7,8,CHEST);
            block(22,11,28,SOUL_LANTERN);
            block(21,8,31,BearersLantern.BLOCK);
            for(int[] pt:BarrowFieldPiece.CANDLES)block(pt[0],pt[1],pt[2],CANDLE);
        });
        view("face",22,15,-43,22,24,9);
        view("shoulder",59,32,-26,22,23,9);
        view("return",0,55,65,22,13,25);
        view("gate",24,8.62,-9,22,13,10);
        view("cut",22,8.62,3,22,9,28);
        view("statue",25,11,32,22,24,9);
        view("pit",25,10,23,22,8,28);
        time(13300);
        view("dusk",22,16,-37,22,24,9);
        view("lamp",49,18,-15,39,18,4);
    }

    @Override protected void terrain(net.minecraft.world.level.levelgen.structure.BoundingBox b,int g,Block floor){
        super.terrain(b,g,floor);
        for(int x=b.minX();x<=b.maxX();x++)for(int z=b.minZ();z<=b.maxZ();z++)
            for(int y=b.minY()-1;y<g;y++)level.setBlock(new BlockPos(x,y,z),STONE.defaultBlockState(),18);
    }

    private void resident(net.minecraft.world.entity.EntityType<?> type,int x,int y,int z){
        var a=new net.minecraft.world.phys.AABB(BlockPos.containing(pos(x,y,z))).inflate(2.0);
        var den=level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class,a,e->e.getType()==type);
        check(den.size()==1,"expected one sleeping "+type+" but found "+den.size());
        System.out.println("DEN "+type+" "+den.getFirst().blockPosition());
    }
}
