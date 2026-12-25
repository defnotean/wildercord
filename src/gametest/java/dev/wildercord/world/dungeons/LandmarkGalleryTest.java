package dev.wildercord.world.dungeons;

import dev.wildercord.content.RuneSealBlock;
import dev.wildercord.content.dungeons.DungeonBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;

import static net.minecraft.core.Direction.*;

public final class LandmarkGalleryTest extends BuildingGallery {
    @Override protected void record(){
        mount("greenhouse",new LivingGreenhousePiece(0,0,0,SOUTH),-9,Blocks.MOSS_BLOCK);
        view("front",32,12,-34,14,9,13);
        server(()->check(!level.canSeeSky(BlockPos.containing(pos(7,2.7,10))),"bogged shade"));
        view("back",-17,26,60,14,8,17);
        view("approach",10,3,-24,14,9,3);
        view("arbour",13,2.55,6,6,3.4,10);
        view("garden",14,3.2,3,14,7,23);
        time(13100);
        view("dusk",41,5,-24,14,7,12);
        time(2200);

        mount("sky",new MovingSkyRuinPiece(0,0,0,EAST),-16);
        view("front",-9,16,-21,12,6,14);
        server(()->check(!level.canSeeSky(BlockPos.containing(pos(14,8.7,23))),"stray shade"));
        view("keel",28,-8,-15,12,3,14);
        view("crossing",12,9,2,12,10,24);
        view("reverse",36,30,43,12,7,13);

        mount("bathhouse",new LanternBathhousePiece(0,0,0,NORTH),4);
        view("front",50,19,-32,19,13,17);
        view("rear",48,34,66,19,15,27);
        view("porch",16,6.5,-10,19,10,7);
        view("onsen",19,7.1,9.5,19,6.7,21);
        time(13100);
        view("dusk",-3,11.3,-28,19,12,15);
        time(2500);

        mount("sanctuary",new CatSanctuaryPiece(0,0,0,WEST),4);
        view("front",59,30,-44,28,28,32);
        view("balconies",92,30,20,28,26,40);
        view("spire",79,64,102,28,33,44);
        view("bridge",28,8.6,9,28,11,25);
        for(int i=0;i<4;i++){
            int f=4+9*i;
            view("hall"+(i+1),29.75,f+3.4,21.5+i*2,28,f+3.4,39);
        }
        time(13300);
        view("dusk",14,16,-44,28,29,32);
    }

    @Override protected void verify(){
        if(piece instanceof LivingGreenhousePiece){
            check(at(14,1,13).is(DungeonBlocks.GARDEN),"harvest mechanism");
            check(at(14,1,32).is(Blocks.CHEST),"vault");
            for(int x:new int[]{1,27})for(int z:new int[]{1,10,18,26,35})
                for(int y=-8;y<0;y++)check(!at(x,y,z).isAir(),"hanging pier "+x+"/"+y+"/"+z);
            check(at(14,11,0).is(Blocks.OCHRE_FROGLIGHT),"window");
        }else if(piece instanceof MovingSkyRuinPiece){
            check(at(12,7,7).is(DungeonBlocks.SKY),"switch");
            check(at(12,-7,14).is(Blocks.SEA_LANTERN),"underside");
            for(int z:new int[]{10,13,16}){
                boolean stone=false;
                for(int x=11;x<=13;x++)if(at(x,6,z).is(Blocks.IRON_BLOCK)){
                    check(at(x,7,z).isAir() && at(x,8,z).isAir(),"blocked landing");
                    stone=true;
                }
                check(stone,"lost platform at "+z);
            }
        }else if(piece instanceof LanternBathhousePiece){
            check(at(18,6,34).getBlock() instanceof RuneSealBlock,"vault seal");
            check(at(17,5,40).is(Blocks.CHEST) && at(21,5,40).is(Blocks.CHEST),"treasury");
            check(at(9,29,26).is(Blocks.CAMPFIRE) && at(29,26,24).is(Blocks.CAMPFIRE),"chimneys");
        }else{
            check(at(28,32,60).is(Blocks.CHEST),"sanctuary vault");
            for(int z:new int[]{22,64})for(int side:new int[]{-1,1})
                check(at(28+side*7,46,z).is(Blocks.OCHRE_FROGLIGHT),"eyes");
            for(int y=5;y<=8;y++)check(at(28,y,18).isAir(),"blocked entrance");
        }
    }
}
