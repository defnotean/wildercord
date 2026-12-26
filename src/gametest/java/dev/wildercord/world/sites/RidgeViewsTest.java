package dev.wildercord.world.sites;

import dev.wildercord.world.dungeons.BuildingGallery;
import net.minecraft.world.level.block.Block;
import dev.wildercord.world.sites.belowkeeper.*;
import dev.wildercord.world.sites.emberwood.*;
import dev.wildercord.world.sites.highland.*;
import dev.wildercord.world.cartographer.CartographerContent;
import dev.wildercord.world.kilnwidow.KilnWidowContent;
import dev.wildercord.world.hollowbell.HollowBellContent;
import dev.wildercord.wildlife.FungalGarden;
import dev.wildercord.wildlife.EmberContent;
import dev.wildercord.wildlife.HighlandContent;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.core.BlockPos;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;

public final class RidgeViewsTest extends BuildingGallery {
    @Override protected int spacing(){return 144;}
    @Override protected int fieldOfView(){return 52;}
    @Override protected int delay(boolean first){return first?48:15;}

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
        mount("listeningstation",new ListeningStationPiece(0,0,0,SOUTH),2);
        server(()->{
            station();
        });
        view("face",10,6,19,10,10,9);
        view("shoulder",3,7,15,12,10,7);
        view("return",7,6,2,13,7,11);
        view("crop",9,4.6,13,4,4,9);
        view("beds",12,5,11,17,4,9);
        mount("bellsanctum",new BellSanctumPiece(0,0,0,WEST),2);
        server(()->{
            plinth(HollowBellContent.BELFRY);
            block(17,7,7,CUT_COPPER.waxed().unaffected());
        });
        view("face",17,4.8,22,17,10,7);
        view("shoulder",13,6,22,18,9,7);
        view("return",21,10,12,17,4,22);
        view("statue",12,5,17,9,9,7);
        view("shelf",17,4.6,9,17,4,4);
        mount("charcoalyard",new CharcoalYardPiece(0,0,0,EAST),2);
        server(()->{
            cottage(false);
        });
        view("face",6,8,43,10,11.8,10);
        view("shoulder",31,24,33,10,10,10);
        view("return",-6,15,-11,10,10,10);
        view("works",11,6,25,18,9,13);
        view("saw",8,6,27,10,9,15);
        mount("kilncourt",new KilnCourtPiece(0,0,0,NORTH),2);
        server(()->{
            plinth(KilnWidowContent.HEARTSTONE);
        });
        view("face",17,8,51,17,14,11);
        view("shoulder",46,31,42,17,13,14);
        view("return",-14,18,-16,17,14,13);
        view("ring",19,4.62,26,17,13,8);
        view("stoke",17,4.65,11,17,4,4);
        mount("cairnlodge",new CairnLodgePiece(0,0,0,SOUTH),2);
        server(()->{
            cottage(true);
        });
        view("face",6,9,45,10,12,10);
        view("shoulder",30,21,38,10,12,10);
        view("return",-5,19,-12,10,10,10);
        view("hearth",9,4.5,13,10,4,7);
        view("horns",9,7,30,10,10,16);
        mount("surveyring",new SurveyRingPiece(0,0,0,WEST),2);
        server(()->{
            plinth(CartographerContent.ASTROLABE);
        });
        view("face",28,14,68,17,17,14);
        view("shoulder",41,39,63,17,16,16);
        view("return",-18,35,-17,17,14,16);
        view("eclipse",2,28,56,17,17,16);
        view("axis",12,21,22,16,3,15);
        view("sight",17,5,29,17,17,6);

        for(int s:new int[]{14,42}){
            mount("shaft"+s,new BellSanctumPiece(0,0,0,s==14?NORTH:SOUTH,s+BellSanctumRules.ABOVE),2);
            server(()->{
                plinth(HollowBellContent.BELFRY);
                for(int h=3;h<=s;h++){
                    block(17,h,24,LADDER);
                    check(at(17,h,24).canSurvive(level,point(17,h,24)),"ladder backing at "+h);
                    open(17,h,25);
                }
                block(17,s+1,24,LADDER);
                open(17,s+1,27);
                for(int x:new int[]{16,18})for(int z=24;z<=26;z++){
                    check(at(x,s,z).isSolid(),"missing shaft landing");
                    open(x,s+1,z);
                }
            });
            view("beam",14,s+3,34,17,s+3,25);
            view("climb",17,7,26,17,16,24);
        }
        mount("oldbell",new BellSanctumPiece(0,0,0,EAST,12),2);
        server(()->{
            plinth(HollowBellContent.BELFRY);
            check(at(17,12,6).isAir(),"old roof raised past saved bounds");
        });
    }

    private BlockPos point(int x,int y,int z){return BlockPos.containing(pos(x,y,z));}

    private void plinth(Block key){
        var loc=point(17,3,4);
        block(17,2,17,LODESTONE);
        block(17,3,4,key);block(15,3,4,LECTERN);block(19,3,4,CHEST);
        var guardian=level.getBlockEntity(loc);
        check(guardian!=null,"encounter anchor missing");
        for(int i=5;i<=22;i++)open(17,3,i);
        for(int x=5;x<=29;x++)open(x,3,17);
        if(key!=HollowBellContent.BELFRY)for(int i=23;i<=32;i++)open(17,3,i);
        for(int h=3;h<=8;h++)for(int x=14;x<=20;x++)for(int z=14;z<=20;z++){
            if(h==3 && at(x,h,z).is(CANDLE))continue;
            check(at(x,h,z).isAir(),"crowded plinth "+x+","+h+","+z);
        }
        if(key==CartographerContent.ASTROLABE)check(level.canSeeSky(point(17,4,17)),"sight obstructed");
        place(piece);
        check(level.getBlockEntity(loc)==guardian,"anchor replaced on replay");
    }

    private void shutter(int y){
        block(16,y,5,REDSTONE_LAMP);
        block(16,y,6,LEVER);
        var loc=point(16,y,6);
        var state=level.getBlockState(loc);
        check(state.canSurvive(level,loc),"detached lever");
        level.setBlock(loc,state.setValue(LeverBlock.POWERED,true),18);
        place(piece);
        check(level.getBlockState(loc).getValue(LeverBlock.POWERED),"shutter reset on replay");
    }

    private void cottage(boolean high){
        block(9,3,14,high?SPRUCE_DOOR:DARK_OAK_DOOR);
        block(12,3,12,CHEST);block(12,3,9,LECTERN);
        block(7,3,11,high?CARTOGRAPHY_TABLE:SMITHING_TABLE);
        for(int v=10;v<=17;v++)if(v!=14)open(9,3,v);
        for(int z=6;z<=11;z++){
            int x=z==7 || z==9?3:4;
            block(x,3,z,high?HighlandContent.REED:EmberContent.FERN);
            check(level.canSeeSky(point(x,4,z)),"crop under roof at "+x+","+z);
        }
        if(high)for(int x:new int[]{3,5})check(at(x,3,-1).isAir(),"wall outside lodge");
        shutter(6);
    }

    private void station(){
        block(15,3,9,LECTERN);block(16,3,13,CHEST);
        block(4,5,9,FungalGarden.NURSERY);block(4,3,9,FungalGarden.GLOWCAP);
        block(17,3,11,CARTOGRAPHY_TABLE);
        for(int z=0;z<=20;z++)open(10,3,z);
        shutter(5);
    }
}
