package dev.wildercord.world.dungeons;

import dev.wildercord.world.dungeons.BuildingGallery;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.material.Fluids;
import dev.wildercord.content.dungeons.DungeonBlocks;
import dev.wildercord.content.WildercordBlocks;
import dev.wildercord.aura.world.Guardians;
import dev.wildercord.aura.world.BellShard;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

public final class TollViewsTest extends BuildingGallery {
    @Override protected int spacing(){return 210;}
    @Override protected int fieldOfView(){return 52;}
    @Override protected int delay(boolean first){return first?72:22;}

    private void block(int x,int y,int z,Block b){
        check(at(x,y,z).is(b),"wanted "+b+" at "+x+","+y+","+z+", found "+at(x,y,z));
    }

    private void open(int x,int y,int z){
        var shape=at(x,y,z).getCollisionShape(level,BlockPos.containing(pos(x,y,z)));
        int start=!shape.isEmpty()&&shape.max(Axis.Y)<=1.0/16?1:0;
        for(int i=start;i<start+2;i++){
            var state=at(x,y+i,z);
            check(state.getCollisionShape(level,net.minecraft.core.BlockPos.containing(pos(x,y+i,z))).isEmpty(),
                "blocked entrance "+x+","+y+","+z+" by "+state);
        }
    }

    @Override protected void record(){
        // Exterior cutaways. Hold fluid simulation still so individual
        // waterlogged ropes and beams don't generate waterfalls in air.
        server(()->level.getServer().tickRateManager().setFrozen(true));

        server(()->level.getServer().getPlayerList().setViewDistance(11));
        mount("drownedscriptorium",new DrownedScriptoriumPiece(0,0,0,SOUTH),2,SAND);
        server(()->{library();cutaway();});
        view("face",17,22,-47,20,27,21);
        view("shoulder",75,54,-25,20,25,23);
        view("return",-27,67,94,20,23,44);
        view("fan",14,41,-16,20,38,22);
        view("pearl",25,9,-15,20,15,2);
        view("terrace",54,16,11,31,16,19);
        view("roof",7,35,80,20,18,63);
        mount("bellchapel",new BellChapelPiece(0,0,0,WEST),2,SAND);
        server(()->{chapel();cutaway();});
        view("face",13,24,-60,15,30,9);
        view("shoulder",58,45,-30,15,29,17);
        view("return",-31,63,90,15,26,38);
        view("ring",10,24,-12,15,38,11);
        view("rose",15,17,-13,15,19,5);
        view("aisle",52,22,35,25,21,35);
        view("clapper",14,26,9,15,35,11);
        server(()->level.getServer().tickRateManager().setFrozen(false));

        depth=37;
        mount("submergedlibrary",new DrownedScriptoriumPiece(0,0,0,EAST),2,SAND);
        disturb();
        server(this::library);
        view("shell",23,48,-11,20,42,27);
        view("tunnel",20,4,3,20,5,12);
        view("breath",21,5,8,20,8,9);
        view("surface",18,11,15,20,10,18);
        view("gate",20,10.62,17,20,11,24);
        view("stacks",18,11,25,20,14,37);
        view("shelf",11,10.62,27,11,11,37);
        view("return",21,11,23,20,12,15);
        view("runes",21,11,19,20,11,24);
        view("pit",19,11,49,20,8,63);
        view("dome",23,8,60,20,22,63);
        view("vault",32,11,63,36,11,63);
        depth=26;
        mount("submergedchapel",new BellChapelPiece(0,0,0,NORTH),2,SAND);
        disturb();
        server(this::chapel);
        view("bell",17,33,-36,15,42,12);
        view("rose",15,16,-4,15,19,5);
        view("mouth",15,4,-3,15,4,10);
        view("pool",14,10,11,16,8,13);
        view("way",16,9.62,14,15,11,19);
        view("vault",14,10,23,15,14,36);
        view("vigil",13,10,43,15,10,52);
        view("stained",14,11,56,15,12,63);
        view("lower",14,19,11,15,20,13);
        server(this::chapel);
        System.out.println("DEPTH TEST dry air readings="+inspected);
    }

    /** Isolated silhouette study after checking the original blocks.
     * Every wet camera is a separate placement with the water intact. */
    private void cutaway(){
        check(depth==0,"attempted to drain a working test");
        var area=piece.getBoundingBox();
        for(var pos:BlockPos.betweenClosed(new BlockPos(area.minX(),area.minY(),area.minZ()),new BlockPos(area.maxX(),area.maxY(),area.maxZ()))){
            var state=level.getBlockState(pos);
            if(state.is(WATER))level.setBlock(pos,AIR.defaultBlockState(),18);
            else if(state.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED))
                level.setBlock(pos,state.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED,false),18);
        }
    }

    private int depth;
    private int inspected;
    @Override protected void terrain(BoundingBox bounds,int grade,Block floor){
        for(int x=bounds.minX()-26;x<=bounds.maxX()+26;x++)for(int z=bounds.minZ()-26;z<=bounds.maxZ()+26;z++){
            level.setBlock(new BlockPos(x,grade-1,z),SMOOTH_SANDSTONE.defaultBlockState(),18);
            level.setBlock(new BlockPos(x,grade,z),floor.defaultBlockState(),18);
        }
        for(int x=bounds.minX();x<=bounds.maxX();x++)for(int z=bounds.minZ();z<=bounds.maxZ();z++)
            for(int y=2;y<=4;y++)level.setBlock(new BlockPos(x,grade-y,z),STONE.defaultBlockState(),18);
        if(depth==0)return;
        int x0=bounds.minX()-5,x1=bounds.maxX()+5,z0=bounds.minZ()-5,z1=bounds.maxZ()+5;
        for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++){
            Block fill=x==x0 || x==x1 || z==z0 || z==z1?GLASS:WATER;
            for(int y=1;y<=depth;y++)level.setBlock(new BlockPos(x,grade+y,z),fill.defaultBlockState(),18);
        }
    }

    private void dry(int x,int y,int z){
        var b=at(x,y,z);
        check(b.getFluidState().isEmpty(),"leak at "+x+","+y+","+z+" "+b);
        if(b.isAir())inspected++;
    }

    private void disturb(){
        server(()->{
            var b=piece.getBoundingBox();
            for(int x=b.minX()-1;x<=b.maxX()+1;x++)for(int z=b.minZ()-1;z<=b.maxZ()+1;z++){
                for(int y=1;y<=depth;y++){
                    var p=new BlockPos(x,grade()+y,z);
                    if(level.getBlockState(p).is(WATER))level.scheduleTick(p,Fluids.WATER,1);
                }
            }
        });
        client.waitTicks(45);
    }


    private void library(){
        for(int x=19;x<=21;x++){
            for(int z=1;z<=18;z++)for(int y=3;y<=5;y++)block(x,y,z,WATER);
            for(int z:new int[]{9,13})for(int y=7;y<=8;y++)block(x,y,z,AIR);
            for(int z=16;z<=18;z++)for(int y=7;y<=8;y++)block(x,y,z,WATER);
        }
        for(int i=-2;i<=2;i++)for(int y=9;y<=12;y++){
            for(int z:new int[]{24,42})block(20+i,y,z,WildercordBlocks.RUNE_SEAL);
            block(36,y,63+i,WildercordBlocks.RUNE_SEAL);
        }
        block(30,9,40,CHEST);
        for(int z:new int[]{59,67})block(39,9,z,CHEST);
        block(20,6,63,DungeonBlocks.ALTAR);
        for(int z=18;z<=50;z++)if(z!=24&&z!=42)open(20,9,z);
        if(depth==0)return;
        var gate=BlockPos.containing(pos(20,10,23));
        int glow=level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK,gate);
        System.out.println("MOON POOL brightness "+glow);
        check(glow>=11,"unlit puzzle "+glow);
        for(int z=15;z<=23;z++)for(int x=13;x<=27;x++)for(int y=9;y<=14;y++)dry(x,y,z);
        for(int z=25;z<=41;z++)for(int x=9;x<=31;x++)for(int y=9;y<=16;y++)dry(x,y,z);
        for(int z=43;z<=49;z++)for(int x=18;x<=22;x++)for(int y=9;y<=12;y++)dry(x,y,z);
        for(int z=58;z<=68;z++)for(int x=37;x<=40;x++)for(int y=9;y<=13;y++)dry(x,y,z);
        for(int a=-15;a<=15;a++)for(int b=-15;b<=15;b++){
            double radius=Math.hypot(a,b);
            if(radius>15)continue;
            for(int y=radius<=12?6:9;y<=14;y++)dry(20+a,y,63+b);
        }
        System.out.println("LIBRARY air readings="+inspected);
    }

    private void chapel(){
        for(int x=14;x<=16;x++){
            for(int z=0;z<=14;z++)for(int y=3;y<=5;y++)block(x,y,z,WATER);
            for(int z=12;z<=14;z++)for(int y=6;y<=7;y++)block(x,y,z,WATER);
        }
        block(20,8,17,CHEST);
        block(20,8,16,BARREL);
        block(15,20,13,BELL);
        block(15,10,63,BellShard.BLOCK);
        for(int z=14;z<=51;z++)open(15,8,z);
        var area=new net.minecraft.world.phys.AABB(BlockPos.containing(pos(15,8,52))).inflate(3);
        var keeper=level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class,area,e->e.getType()==Guardians.BELL_WARDEN);
        check(keeper.size()==1,"Bell-Warden absent from broken frame");
        if(depth==0)return;
        for(int z=10;z<=17;z++)for(int x=10;x<=20;x++)for(int y=8;y<=13;y++)dry(x,y,z);
        for(int z=19;z<=54;z++)for(int x=4;x<=26;x++)for(int y=8;y<=15;y++)dry(x,y,z);
        for(int z=55;z<=65;z++)for(int x=5;x<=25;x++)if(Math.hypot(x-15,z-54)<=11)
            for(int y=8;y<=15;y++)dry(x,y,z);
        System.out.println("CHAPEL air readings cumulative="+inspected);
    }
}
