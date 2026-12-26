package dev.wildercord.world.sites.ocean;

import dev.wildercord.world.dungeons.BuildingGallery;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.material.Fluids;
import dev.wildercord.ocean.OceanBlocks;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

public final class OceanViewsTest extends BuildingGallery {
    @Override protected int spacing(){return 192;}
    @Override protected int fieldOfView(){return 52;}
    @Override protected int delay(boolean first){return first?52:17;}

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
        // Exterior cutaways. Hold fluid simulation still so individual
        // waterlogged ropes and beams don't generate waterfalls in air.
        server(()->level.getServer().tickRateManager().setFrozen(true));
        mount("sunkengalleon",new SunkenGalleonPiece(0,0,0,SOUTH),3);
        server(()->{
            block(28,4,7,CHEST);block(15,4,5,BARREL);block(16,4,9,BARREL);
            block(41,11,9,CHEST);block(40,11,5,LECTERN);open(34,11,7);
            for(int x:new int[]{14,20,26,31})for(int s:new int[]{1,-1}){
                block(x,8,7+s*4,DISPENSER);
                for(int i=5;i<=7;i++)block(x,8,7+s*i,WATER);
            }
            for(int i=0;i<3;i++)for(int z:new int[]{5,9})block(31+i,11+i,z,SPRUCE_STAIRS);
            for(int x=21;x<=22;x++)for(int y=4;y<=10;y++)block(x,y,7,WATER);
            block(12,23,7,OCHRE_FROGLIGHT);block(23,27,7,OCHRE_FROGLIGHT);block(35,25,7,OCHRE_FROGLIGHT);
            cutaway();
        });
        view("face",10,18,-30,23,13,7);
        view("shoulder",-17,32,-20,22,13,7);
        view("return",59,25,36,24,14,7);
        view("guns",29,9,7,14,8,5);
        view("prow",-7,14,-16,18,12,7);
        view("beam",22,11,-23,22,13,7);
        mount("abyssalcitadel",new AbyssalCitadelPiece(0,0,0,WEST),3);
        server(()->{
            court();
            cutaway();
        });
        view("face",60,14,32,28,13,32);
        view("shoulder",83,49,-23,31,9,32);
        view("return",-15,53,75,27,10,32);
        view("vault",26,8,32,12,7,32);
        mount("kelpspirewatchtower",new KelpSpireWatchtowerPiece(0,0,0,EAST,38),3);
        server(()->{
            tower();
            cutaway();
        });
        view("face",4,20,-47,7,23,7);
        view("shoulder",40,53,-38,7,23,7);
        view("return",-29,47,49,7,23,7);
        view("crest",1,42,-12,7,41,7);
        mount("hydrothermalforge",new HydrothermalForgePiece(0,0,0,NORTH),3);
        server(()->{
            forge();
            cutaway();
        });
        view("face",17,7,45,13,10,13);
        view("shoulder",-11,32,36,13,9,13);
        view("return",35,20,-15,13,10,13);
        view("mouth",11,5,25,13,5,18);
        mount("coraldomesanctuary",new CoralDomeSanctuaryPiece(0,0,0,SOUTH),3);
        server(()->{
            pearl();
            cutaway();
        });
        view("face",21,6,-26,24,8,24);
        view("shoulder",55,36,-18,24,8,24);
        view("return",-10,31,63,24,8,24);
        view("shell",39,18,13,24,10,24);

        world.getServer().runCommand("effect give @a minecraft:night_vision 360 0 true");
        depth=27;
        mount("wetjaw",new AbyssalCitadelPiece(0,0,0,EAST),3);
        server(this::court);
        server(()->level.getServer().tickRateManager().setFrozen(false));
        view("teeth",56,11,33,30,13,32);
        view("gate",43,7,32,29,10,32);
        view("altar",41,10,42,47,6,32);

        depth=26;
        mount("wetship",new SunkenGalleonPiece(0,0,0,WEST),3);
        view("sail",3,16,-3,16,17,6);
        view("guns",26,9,7,14,9,9);
        view("cabin",34,12.35,7,40,11.4,7);
        view("hold",21,6,7,28,4,7);
        server(()->{
            for(int y=4;y<=11;y++)block(22,y,7,WATER);
            block(28,4,7,CHEST);block(41,11,9,CHEST);
            open(28,5,7);block(41,12,9,WATER);
            block(38,11,7,CARTOGRAPHY_TABLE);block(38,10,7,dev.wildercord.world.dungeons.Joinery.RUSSET);
            for(int x=21;x<=27;x++)open(x,4,7);
        });

        depth=18;
        mount("wetforge",new HydrothermalForgePiece(0,0,0,SOUTH),3);
        disturb();
        server(this::forge);
        view("ladder",14,5.6,16,11,6,13);
        view("anvil",15,13,13,12,12,14);
        view("gate",13,6,26,13,6,18);

        depth=16;
        mount("wetcoral",new CoralDomeSanctuaryPiece(0,0,0,WEST),3);
        disturb();
        server(this::pearl);
        view("house",24,6,14,24,5,8);
        view("plaza",27,5,21,24,6,24);
        view("walk",24,5.6,18,24,5,10);

        depth=24;
        mount("wetbell",new KelpSpireWatchtowerPiece(0,0,0,NORTH,38),3);
        disturb();
        server(this::tower);
        view("deck",6,36,-3,7,30,7);
        view("lock",7,6,3,7,6,7);
        ride(true);
        ride(false);
        System.out.println("DRY AIR READINGS "+inspected);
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

    private void court(){
        block(47,5,32,OceanBlocks.SOVEREIGN_ALTAR);
        block(13,7,32,CHEST);block(12,6,30,CHEST);
        for(int i=0;i<8;i++){
            double a=(i+.5)*Math.PI/4;
            int x=47+(int)Math.round(Math.cos(a)*16.5),z=32+(int)Math.round(Math.sin(a)*16.5);
            for(int y=5;y<=9;y++)block(x,y,z,SEA_LANTERN);
        }
        open(36,5,21);open(58,5,43);
        for(int x=17;x<=40;x++)for(int z=31;z<=33;z++){
            open(x,6,z);
            if(depth>0)block(x,6,z,WATER);
        }
    }

    private void tower(){
        check(piece.getBoundingBox().getYSpan()==48,"lookout height");
        for(int x:new int[]{6,8}){
            block(x,3,7,x==6?SOUL_SAND:MAGMA_BLOCK);
            block(x,4,6,DARK_OAK_DOOR);open(x,4,5);
            for(int y=4;y<=29;y++){
                block(x,y,7,BUBBLE_COLUMN);
                check(at(x,y,7).getValue(BubbleColumnBlock.DRAG_DOWN)==(x==8),"lift direction");
            }
            open(x,30,7);
        }
        block(4,4,4,CHEST);block(10,4,4,CHEST);block(4,4,6,BARREL);
        block(2,30,2,BARREL);block(12,30,2,CHEST);
        if(depth>0)for(int x=3;x<=11;x++)for(int z=3;z<=11;z++)for(int y=4;y<=13;y++){
            if(z!=7 || (x!=6 && x!=8))dry(x,y,z);
        }
    }

    private void forge(){
        block(13,4,18,DARK_OAK_DOOR);open(13,4,17);
        for(int z=19;z<=23;z++)open(13,4,z);
        for(int y=4;y<=10;y++){
            block(11,y,13,LADDER);
            var at=BlockPos.containing(pos(11,y,13));
            check(level.getBlockState(at).canSurvive(level,at),"ladder backing");
        }
        open(11,11,13);
        block(13,11,15,OceanBlocks.TRENCH_ANVIL);
        block(11,11,12,CHEST);block(16,4,12,CHEST);
        block(11,4,10,BLAST_FURNACE);block(15,4,10,BLAST_FURNACE);block(15,11,12,SMITHING_TABLE);
        if(depth>0)for(int x=-4;x<=4;x++)for(int z=-4;z<=4;z++){
            for(int y=4;y<=10;y++)dry(x+13,y,z+13);
            for(int h=1;h<=5;h++)if(x*x+z*z+h*h*.81<4.4*4.4)dry(x+13,10+h,z+13);
        }
    }

    private void pearl(){
        block(24,6,24,CONDUIT);block(26,4,6,CHEST);block(22,4,6,BARREL);
        block(40,4,21,CHEST);block(26,4,42,BARREL);block(11,4,21,CHEST);
        for(var d:net.minecraft.core.Direction.Plane.HORIZONTAL){
            int dx=d.getStepX(),dz=d.getStepZ();
            block(24+dx*5,4,24+dz*5,DARK_OAK_DOOR);
            for(int i=6;i<13;i++){
                int a=24+dx*i,b=24+dz*i;
                open(a,4,b);
                if(depth>0){dry(a,4,b);dry(a,5,b);}
            }
            if(depth>0)for(int x=-6;x<=6;x++)for(int z=-6;z<=6;z++)for(int h=1;h<=6;h++){
                if(x*x+z*z+h*h*.81<6.2*6.2)dry(24+dx*15+x,3+h,24+dz*15+z);
            }
        }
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

    private void ride(boolean up){
        server(()->{
            var p=level.getServer().getPlayerList().getPlayers().getFirst();
            p.setGameMode(GameType.SURVIVAL);
            var b=up?pos(6,4.2,7):pos(8,29.4,7);
            p.teleportTo(level,b.x,b.y,b.z,java.util.Set.<Relative>of(),0,0,false);
        });
        client.waitTicks(up?94:110);
        server(()->{
            var p=level.getServer().getPlayerList().getPlayers().getFirst();
            double h=p.getY()-pos(0,0,0).y;
            System.out.println("BUBBLE LIFT up="+up+" height="+h);
            check(p.isAlive() && (up?h>=28:h<=4.5),"bubble ride "+up+" ended at "+h);
            p.setGameMode(GameType.SPECTATOR);
        });
    }
}
