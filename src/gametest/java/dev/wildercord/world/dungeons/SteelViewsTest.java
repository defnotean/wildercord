package dev.wildercord.world.dungeons;

import dev.wildercord.world.dungeons.BuildingGallery;
import net.minecraft.world.level.block.Block;
import dev.wildercord.aura.world.*;
import dev.wildercord.content.dungeons.DungeonBlocks;
import dev.wildercord.content.WildercordBlocks;
import net.minecraft.core.BlockPos;
import dev.wildercord.monster.CofferMimic;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

public final class SteelViewsTest extends BuildingGallery {
    @Override protected int spacing(){return 193;}
    @Override protected int fieldOfView(){return 52;}
    @Override protected int delay(boolean first){return first?49:16;}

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
        mount("sleepingblade",new SleepingBladePiece(0,0,0,SOUTH),0);
        server(()->{
            socket(0);
        });
        view("face",6,9,-24,9,12,10);
        view("shoulder",30,31,-19,9,12,10);
        view("return",-14,27,37,9,12,10);
        view("draw",11,2.65,5,9,2,9);
        mount("sleepingblade",new SleepingBladePiece(0,0,0,SOUTH),0);
        server(()->{
            socket(1);
        });
        view("variant1",3,9,-24,9,12,10);
        mount("sleepingblade",new SleepingBladePiece(0,0,0,SOUTH),0);
        server(()->{
            socket(2);
        });
        view("variant2",3,9,-24,9,12,10);
        mount("oldbattlefield",new OldBattlefieldPiece(0,0,0,SOUTH),0);
        server(()->{
            memorial(0);
        });
        view("face",12,10,-26,15,13,17);
        view("shoulder",41,37,-19,15,13,17);
        view("return",-14,32,51,15,13,17);
        view("memory",15,3,9,15,3,16);
        mount("oldbattlefield",new OldBattlefieldPiece(0,0,0,SOUTH),0);
        server(()->{
            memorial(1);
        });
        view("variant1",9,10,-26,15,13,17);
        mount("oldbattlefield",new OldBattlefieldPiece(0,0,0,SOUTH),0);
        server(()->{
            memorial(2);
        });
        view("variant2",9,10,-26,15,13,17);
        mount("waysideshrine",new WaysideShrinePiece(0,0,0,SOUTH),0);
        server(()->{
            fox(0);
        });
        view("face",2,5,-15,5,8,5);
        view("shoulder",17,19,-12,5,8,5);
        view("return",-8,17,21,5,8,5);
        view("gifts",5,2.6,3,5,2,7);
        mount("waysideshrine",new WaysideShrinePiece(0,0,0,SOUTH),0);
        server(()->{
            fox(1);
        });
        view("variant1",-1,5,-15,5,8,5);
        mount("waysideshrine",new WaysideShrinePiece(0,0,0,SOUTH),0);
        server(()->{
            fox(2);
        });
        view("variant2",-1,5,-15,5,8,5);
        mount("swordtomb",new SwordTombPiece(0,0,0,WEST),12);
        server(()->{
            tomb();
        });
        view("face",19,15,-22,20,19,8);
        view("shoulder",43,35,-22,20,18,10);
        view("descend",20,13.5,3.6,20,10,14);
        view("return",20,2.6,30,20,4,44);
        view("knights",14,3.1,33,21,4,44);
        mount("clockworkcrypt",new ClockworkCryptPiece(0,0,0,EAST),8);
        server(()->{
            crypt();
        });
        view("face",10,17,-36,13,20,9);
        view("approach",15,13,-17,13,17,8);
        view("shoulder",40,45,-29,13,20,9);
        view("return",-17,40,44,13,20,9);
        view("counterweight",8,12.2,21,13,17,14);
        view("vault",13,2.65,24,13,4,32);
        mount("stormspire",new StormSpirePiece(0,0,0,NORTH),0);
        server(()->{
            spire();
        });
        view("face",8,23,-53,11,26,11);
        view("shoulder",50,62,-43,11,26,11);
        view("return",-32,55,61,11,26,11);
        view("seal",7,24,9,11,24,15);
        view("collector",30,41,-9,11,32,11);
        view("roof",16,29.6,8,11,33,11);
        view("ascent",14,23.6,8,17,25,11);
        server(this::spire);
    }

    @Override protected void terrain(net.minecraft.world.level.levelgen.structure.BoundingBox b,int g,Block floor){
        super.terrain(b,g,floor);
        for(int x=b.minX();x<=b.maxX();x++)for(int z=b.minZ();z<=b.maxZ();z++)
            for(int y=b.minY()-1;y<g;y++)level.setBlock(new BlockPos(x,y,z),STONE.defaultBlockState(),18);
    }

    private void variant(int v){
        check(((DungeonPiece)piece).variant()==v,"expected variant "+v+", saw "+((DungeonPiece)piece).variant());
    }

    private void socket(int v){
        variant(v);
        for(int z=0;z<=8;z++)open(9,1,z);
        block(9,1,9,SleepingBlades.STONE);
        var at=BlockPos.containing(pos(9,1,9));
        var blade=(SleepingBladeEntity)level.getBlockEntity(at);
        check(blade!=null && blade.authentic() && blade.claimedBy()==null,"missing unclaimed sword");
        if(v==0)return;
        var owner=java.util.UUID.randomUUID();
        blade.claim(owner);
        place(piece);
        check(level.getBlockEntity(at)==blade && owner.equals(blade.claimedBy())
            && level.getBlockState(at).getValue(SleepingBladeStone.PHASE)==4,"lost claim on replay");
    }

    private void memorial(int v){
        variant(v);
        block(15,1,15,Battlefields.MEMORIAL);
        check(at(15,1,15).getValue(BattlefieldMemorial.KIND)==v,"wrong battle");
        check(level.getBlockEntity(BlockPos.containing(pos(15,1,15))) instanceof BattlefieldMemoryEntity m
            && m.oldGround(),"not an authentic memory");
        block(18,1,18,CHEST);
        open(18,2,18);
    }

    private void fox(int v){
        variant(v);
        int x=v==0?4:v==1?6:8,z=v==2?2:7;
        open(x,1,z);
        check(level.getEntitiesOfClass(CofferMimic.class,new net.minecraft.world.phys.AABB(
            BlockPos.containing(pos(x,1,z))).inflate(.4)).size()==1,"missing coffer at "+x+","+z);
        if(v!=0)block(4,1,7,CHEST);
        if(v!=1)block(6,1,7,CHEST);
        for(int i=0;i<=7;i++)open(5,1,i);
        block(5,1,8,CHISELED_STONE_BRICKS);
    }

    private void tomb(){
        for(int z=2;z<=14;z++)open(20,15-z,z);
        for(int z:new int[]{15,24})for(int y=1;y<=3;y++)for(int x=19;x<=21;x++){
            block(x,y,z,SwordTombs.GATE);
            check(at(x,y,z).getValue(IntentGate.STAGE)==(z==15?2:3),"intent stage");
        }
        block(20,1,44,SwordTombs.RELIQUARY);
        block(7,1,23,CHEST);
        block(29,1,51,CHEST);
        for(int x=14;x<=26;x++)for(int z=28;z<=43;z++)open(x,1,z);
    }

    private void crypt(){
        for(int z=0;z<=8;z++)open(13,9-z,z);
        for(int z=9;z<=22;z++)open(13,1,z);
        block(13,1,23,DungeonBlocks.CLOCK);
        block(3,1,17,CHEST);
        block(23,1,17,CHEST);
        block(13,1,32,CHEST);
        if(((DungeonPiece)piece).variant()==2)block(8,4,28,REDSTONE_LAMP);
    }

    private void spire(){
        for(int f=0;f<=2;f++)for(int step=0;step<=6;step++){
            int x=f==1?7:4,z=f==1?10-step:4+step,y=1+step+7*f;
            block(x,y,z,POLISHED_ANDESITE_STAIRS);
            open(x,y+1,z);
        }
        for(int y=22;y<=27;y++){
            block(17,y,11,LADDER);
            check(at(17,y,11).canSurvive(level,BlockPos.containing(pos(17,y,11))),"unsupported ladder at "+y);
        }
        open(16,28,11);
        open(17,28,11);
        block(11,22,18,DungeonBlocks.ALTAR);
        block(18,8,10,CHEST);
        block(4,15,17,CHEST);
        block(6,22,19,CHEST);
        block(17,22,19,CHEST);
        for(int x=9;x<=13;x++)for(int y=22;y<=25;y++)block(x,y,15,WildercordBlocks.RUNE_SEAL);
    }
}
