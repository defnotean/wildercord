package dev.wildercord.world.dungeons;

import dev.wildercord.world.dungeons.BuildingGallery;
import net.minecraft.world.level.block.Block;
import dev.wildercord.world.ArchivePiece;
import dev.wildercord.content.WildercordBlocks;
import dev.wildercord.content.dungeons.DungeonBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.StairBlock;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

public final class FolioViewsTest extends BuildingGallery {
    @Override protected int spacing(){return 191;}
    @Override protected int fieldOfView(){return 52;}
    @Override protected int delay(boolean first){return first?54:18;}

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
        mount("archive",new ArchivePiece(0,0,0,SOUTH),25);
        server(()->{
            archive();
        });
        view("face",18,34,-45,20,42,11);
        view("approach",23,27,-16,20,36,8);
        view("shoulder",56,55,-32,20,41,10);
        view("return",4,67,54,20,42,11);
        view("binding",26,45,-12,19,49,8);
        view("stair",20,27.65,4,20,22,11);
        view("shelves",20,4.75,31,20,7,46);
        view("table",23,6,41,20,4,44);
        view("reading",24,38.62,12,16,39,14);
        view("door",20,27.65,-4,20,30,13);
        view("ember",20,5,49,20,6,60);
        view("arena",20,5,67,20,8,79);
        view("lantern",24,7,74,20,15,77);
        view("well",34,4.65,76,38,4,77);
        mount("rootboundmaze",new RootboundMazePiece(0,0,0,WEST),0);
        server(()->{
            maze();
        });
        view("face",13,18,-48,15,22,10);
        view("shoulder",55,47,-28,15,21,14);
        view("return",-23,52,74,15,17,23);
        view("mask",22,12,-17,15,22,4);
        view("door",17,2.62,-8,15,5,2);
        view("fork",15,2.62,2,15,3,12);
        view("roots",5,2.62,12,9,3,14);
        view("quarry",21,2.62,17,24,3,19);
        view("seal",14,2.62,26,15,3,32);
        view("echo",16,7,61,15,9,38);
        view("vault",15,2.62,33,15,4,40);
    }

    @Override protected void terrain(net.minecraft.world.level.levelgen.structure.BoundingBox b,int g,Block floor){
        super.terrain(b,g,floor);
        for(int x=b.minX();x<=b.maxX();x++)for(int z=b.minZ();z<=b.maxZ();z++)
            for(int y=b.minY()-1;y<g;y++)level.setBlock(new BlockPos(x,y,z),STONE.defaultBlockState(),18);
    }

    private void archive(){
        for(int z=6;z<=29;z++)for(int x=19;x<=21;x++){
            block(x,31-z,z,DEEPSLATE_BRICK_STAIRS);
            open(x,32-z,z);
        }
        for(int s:new int[]{-1,1})for(int z=0;z<=10;z++)for(int j=5;j<=7;j++){
            int x=20+j*s;
            check(at(x,z+26,z).getBlock() instanceof StairBlock,"missing stair at "+x+","+z);
            open(x,z+27,z);
            block(x,36,11,POLISHED_DEEPSLATE);
            open(x,37,11);
            open(x,37,12);
        }
        block(29,3,46,CHEST);
        block(20,3,44,LECTERN);
        for(int x:new int[]{14,26})for(int z:new int[]{50,58})block(x,4,z,CAMPFIRE);
        block(20,3,77,WildercordBlocks.ARCHIVE_LECTERN);
        block(38,3,77,WildercordBlocks.WELLSTONE);
        block(38,3,74,CHEST);
        block(38,3,80,CHEST);
        for(int a=-2;a<=2;a++)for(int y=3;y<=6;y++){
            for(int z:new int[]{48,60})block(20+a,y,z,WildercordBlocks.RUNE_SEAL);
            block(33,y,77+a,WildercordBlocks.RUNE_SEAL);
        }
    }

    private boolean path(int x,int z){
        if(!at(x,0,z).isSolid())return false;
        var state=at(x,1,z);
        var floor=state.getCollisionShape(level,BlockPos.containing(pos(x,1,z)));
        if(!floor.isEmpty() && floor.max(net.minecraft.core.Direction.Axis.Y)>.0625)return false;
        for(int y=2;y<=3;y++)if(!at(x,y,z).getCollisionShape(level,BlockPos.containing(pos(x,y,z))).isEmpty())return false;
        return true;
    }

    private void walk(int side){
        var q=new java.util.ArrayDeque<int[]>();
        int[][] distance=new int[31][43];
        q.add(new int[]{15,1});
        distance[15][1]=1;
        while(!q.isEmpty()){
            var e=q.removeFirst();
            for(var d:net.minecraft.core.Direction.Plane.HORIZONTAL){
                int x=e[0]+d.getStepX(),z=e[1]+d.getStepZ();
                if(x<3||x>27||z<1||z>30||distance[x][z]>0)continue;
                if((z<=10 || z>=25) && Math.abs(x-15)>6)continue;
                if(z>=11 && z<=24 && (x-15)*side<3)continue;
                if(!path(x,z))continue;
                distance[x][z]=1+distance[e[0]][e[1]];
                q.add(new int[]{x,z});
            }
        }
        int supply=distance[15+10*side][20],door=distance[15][30];
        System.out.println("MAZE side="+side+" cache="+supply+" threshold="+door);
        check(supply>0 && door>0 && door>34,"sealed off branch "+side);
    }

    private void maze(){
        for(int x=13;x<=17;x++){
            for(int y=1;y<=4;y++)block(x,y,32,WildercordBlocks.RUNE_SEAL);
            for(int y=5;y<=9;y++)check(at(x,y,32).isSolid(),"over the seal "+x+","+y);
        }
        block(15,1,37,DungeonBlocks.ALTAR);
        for(int side:new int[]{-1,1}){
            block(15+11*side,1,20,CHEST);
            block(15+3*side,1,39,CHEST);
            walk(side);
        }
        for(int z=33;z<=36;z++)check(path(15,z),"lost altar approach "+z);
    }
}
