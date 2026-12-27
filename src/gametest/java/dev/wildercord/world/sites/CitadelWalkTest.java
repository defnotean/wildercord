package dev.wildercord.world.sites;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.BedBlock;

import static net.minecraft.world.level.block.Blocks.*;

/** Walk all three stairs, read the account of the high tide in five
 * places and inspect both sides of the upper ring in the library. */
public final class CitadelWalkTest extends OathholdWalk {
    private void reading(int x,int y,int z,String term,int count){
        var block=level.getBlockEntity(BlockPos.containing(pos(x,y,z)));
        check(block instanceof LecternBlockEntity,"lectern "+x+","+z);
        var book=((LecternBlockEntity)block).getBook().get(DataComponents.WRITTEN_BOOK_CONTENT);
        check(book!=null && book.pages().size()==count,"missing pages "+x+","+z);
        check(book.pages().stream().anyMatch(page->page.raw().getString().contains(term)),"missing "+term);
    }

    private void route(int x,int end){
        int h=0;
        for(int z=-28;z>=end;z--){
            if(at(x,h+1,z).getBlock() instanceof net.minecraft.world.level.block.StairBlock)h++;
            check(h<=16 && !at(x,h,z).isAir() && at(x,h+1,z).isAir() && at(x,h+2,z).isAir(),
                "route "+x+","+z+" height "+h);
            if(z< -51)check(h==16,"no paving "+x+","+z);
        }
    }

    private void verifyUpper(){
        for(int[] post:new int[][]{{-35,-57},{35,-57},{-119,-125}}){
            int x=post[0],z=post[1];
            check(!at(x,16,z).isAir() && at(x,17,z).isAir() && at(x,18,z).isAir(),
                "blocked esplanade post at "+x+","+z);
        }
        route(-132,-123);
        route(80,-111);
        route(150,-176);
        for(int x=-160;x<=-120;x+=8)for(int y:new int[]{17,26})for(int z=-172;z>=-173;z--){
            check(at(x,y,z).getBlock() instanceof BedBlock && at(x,y+1,z).isAir(),"bunk "+x+","+y+","+z);
        }
        for(int z=0;z<4;z++)for(int s:new int[]{-1,1}){
            check(at(-85+z*8+s,18,-184).is(TARGET),"straw butt");
        }
        for(int x:new int[]{-160,-104})check(at(x,17,-120).is(CHEST),"armoury");
        for(int x:new int[]{72,88})check(at(x,17,-124).is(CHEST),"archive");
        check(at(154,19,-181).is(CHEST),"choir");
        check(at(80,19,-124).is(ENCHANTING_TABLE),"table");
        check(at(150,132,-140).is(OCHRE_FROGLIGHT),"light over the belfry");
        check(at(141,17,-142).is(DARK_OAK_STAIRS),"choir stall");
        for(int x:new int[]{-1,1})for(int i=0;i<10;i++){
            check(at(80+18*x,17+i,-119-i).is(QUARTZ_STAIRS),"lower gallery");
            check(at(80+22*x,27+i,-129+i).is(QUARTZ_STAIRS),"upper gallery");
        }
        reading(-132,17,-124,"tilting rails",4);
        reading(80,17,-112,"second sun",4);
        reading(62,37,-115,"lantern windows",1);
        reading(98,37,-115,"east",1);
        reading(145,18,-178,"six hours",3);
        System.out.println("CITADEL 3 approaches, 12 beds, 5 chests, 8 targets, 4 flights, 13 pages at 5 lecterns");
    }

    @Override protected void record(){
        place("citadel",-191,-215,191,2,this::highCity);
        server(this::verifyUpper);
        view("west",-109,45,-12,-130,47,-107);
        loaded(-132,17,-124);
        view("standards",-132,34,-44,-132,46,-99);
        view("order",-122,21,-84,-135,36,-102);
        view("training",-56,37,-81,-77,18,-117);
        view("tilt",-79,19,-130,-73,20,-185);
        view("pillars",-132,27,-159,-132,36,-101);
        view("keep",-132,21,-111,-132,29,-162);
        view("loft",-153,29,-130,-119,30,-162);
        view("quarters",-124,19,-162,-143,19,-172);
        view("circle",-74,81,-103,-74,16,-101);
        view("roof",-86,86,-32,-137,42,-131);
        view("east",115,54,-6,110,56,-114);
        loaded(80,19,-124);
        view("dome",103,43,-11,79,55,-109);
        view("porch",78,26,-52,80,43,-113);
        view("hoops",78,22,-60,94,34,-72);
        view("cherry",78,20,-58,62,21,-74);
        view("great_book",80,21,-107,80,26,-126);
        view("meridians",79,20,-117,80,45,-128);
        view("stacks",86,21,-121,105,27,-145);
        view("ground",92,20,-127,82,24,-120);
        view("study",97,39,-114,99,39,-122);
        view("atlas",80,40,-139,80,44,-124);
        view("belfry",134,60,0,150,70,-106);
        loaded(150,115,-140);
        view("west_front",150,38,-31,150,55,-88);
        view("portal",150,19,-67,150,38,-88);
        view("rose",150,51,-57,150,48,-88);
        view("vaults",150,20,-96,150,36,-164);
        view("loose_leaf",154,20,-125,138,26,-144);
        view("organ",150,21,-164,150,30,-187);
        view("reliquary",146,23,-177,149,42,-97);
        view("bells",118,109,-108,150,96,-139);
        time(18000);
        view("psalm",150,22,-149,150,33,-88);
        view("moon",81,24,-32,84,47,-107);
        view("ember",-132,25,-54,-132,44,-105);
    }
}
