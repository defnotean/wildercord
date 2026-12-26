package dev.wildercord.world.dungeons;

import dev.wildercord.world.dungeons.BuildingGallery;
import net.minecraft.world.level.block.Block;
import dev.wildercord.content.dungeons.DungeonBlocks;
import dev.wildercord.content.WildercordBlocks;
import net.minecraft.core.BlockPos;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

public final class ParallaxViewsTest extends BuildingGallery {
    @Override protected int spacing(){return 220;}
    @Override protected int fieldOfView(){return 52;}
    @Override protected int delay(boolean first){return first?80:28;}

    @Override protected int distance(){return 11;}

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
        server(()->level.getServer().getPlayerList().setViewDistance(11));
        mount("embersanctum",new EmberSanctumPiece(0,0,0,SOUTH),1,NETHERRACK);
        server(()->{
            smith();
        });
        view("face",21,7,-29,20,12,4);
        view("jaws",24,4,-12,20,13,4);
        view("shoulder",45,22,-17,20,12,5);
        view("return",50,46,59,20,12,41);
        view("bank",40,9,11,35,9,23);
        view("seal",20,3.62,1,20,4,10);
        view("chain",16,5,11,20,7,26);
        view("bridge",26,3.62,21,16,4,24);
        view("anvil",22,4,37,20,5,44);
        view("arena",20,4,51,20,6,62);
        view("gear",25,5,54,20,17,62);
        view("vault",35,4,61,39,4,62);
        time(13500);
        view("evening",20,9,-27,20,12,4);
        time(2300);
        mount("astralobservatory",new AstralObservatoryPiece(0,0,0,WEST),12,END_STONE);
        server(()->{
            stars();
        });
        view("face",14,32,-47,20,40,16);
        view("shoulder",61,48,-31,20,40,21);
        view("front",21,15,-31,20,28,9);
        view("sun",20,49,-18,20,50,23);
        view("return",-41,74,96,20,31,44);
        view("satellite",63,29,36,34,23,39);
        view("gilding",53,21,70,36,19,60);
        view("seal",20,14.62,0,20,17,10);
        view("ring",24,15,12,20,20,25);
        view("map",19,20,50,20,13,60);
        view("slit",15,15,58,20,19,69);
        view("clasp",28,15,60,33,16,60);
        view("vault",35,15,59,38,15,62);
        time(15500);
        view("night",41,26,-53,20,41,16);
    }

    @Override protected void terrain(net.minecraft.world.level.levelgen.structure.BoundingBox b,int g,Block floor){
        if(floor==END_STONE){
            for(int x=b.minX();x<=b.maxX();x++)for(int z=b.minZ();z<=b.maxZ();z++){
                if(Math.hypot(x-b.getCenter().getX(),z-b.getCenter().getZ())>16)continue;
                for(int y=g-5;y<=g;y++)level.setBlock(new BlockPos(x,y,z),floor.defaultBlockState(),18);
            }
        }else{
            super.terrain(b,g,floor);
            for(int x=b.minX();x<=b.maxX();x++)for(int z=b.minZ();z<=b.maxZ();z++)
                level.setBlock(new BlockPos(x,g-2,z),floor.defaultBlockState(),18);
        }
    }

    private void seals(int height,int second,int side,int altar){
        for(int h=height;h<=height+3;h++)for(int d=-2;d<=2;d++){
            for(int z:new int[]{10,second})block(20+d,h,z,WildercordBlocks.RUNE_SEAL);
            block(side,h,altar+d,WildercordBlocks.RUNE_SEAL);
        }
        block(20,height,altar,DungeonBlocks.ALTAR);
        for(int z=0;z<=9;z++)for(int x=18;x<=22;x++)open(x,height,z);
    }

    private void smith(){
        seals(2,36,34,62);
        // Each trench narrows to a single block beside the two
        // original pylons. Their outside foundations carry the towers.
        for(int s:new int[]{-1,1})for(int z=1;z<=8;z++){
            block(20+s*4,1,z,LAVA);
            if(z<7)block(20+s*5,1,z,LAVA);
            else check(at(20+s*5,1,z).isSolid(),"missing pylon foot");
        }
        for(int z:new int[]{17,23,29})for(int x=19;x<=21;x++){
            check(at(x,1,z).isSolid(),"bridge missing");
            open(x,2,z);
        }
        block(32,2,34,CHEST);
        for(int z:new int[]{58,66})block(39,2,z,CHEST);
        block(26,2,41,SMITHING_TABLE);
        block(24,2,41,ANVIL);
        for(int z=38;z<=44;z+=2)block(14,2,z,BLAST_FURNACE);
        for(int z=37;z<=55;z++)open(20,2,z);
    }

    private void stars(){
        seals(13,34,33,60);
        block(30,13,32,CHEST);
        for(int z:new int[]{56,64})block(38,13,z,CHEST);
        block(20,22,73,TINTED_GLASS);
        block(20,50,24,PEARLESCENT_FROGLIGHT);
        block(20,72,24,END_ROD);
        for(int z=35;z<=56;z++)open(20,13,z);
        for(int x=19;x<=21;x++)for(int z=69;z<=73;z++)open(x,24,z);
        for(int[] star:new int[][]{{-9,-3},{-6,-6},{-3,-4},{-4,0},{8,-4},{-2,5},{2,3}})
            block(20+star[0],12,60+star[1],PEARLESCENT_FROGLIGHT);
    }
}
