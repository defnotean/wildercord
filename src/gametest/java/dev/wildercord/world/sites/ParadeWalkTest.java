package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdCanvas;
import dev.wildercord.world.sites.oathhold.OathholdFortifications;
import dev.wildercord.world.sites.oathhold.OathholdInnerCore;
import dev.wildercord.world.sites.oathhold.OathholdPopulation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.AABB;

import static net.minecraft.world.level.block.Blocks.*;

public final class ParadeWalkTest extends OathholdWalk {
    private void book(int x,int y,int z,int n){
        var b=level.getBlockEntity(BlockPos.containing(pos(x,y,z)));
        check(b instanceof LecternBlockEntity,"book in place "+x);
        var pages=((LecternBlockEntity)b).getBook().get(DataComponents.WRITTEN_BOOK_CONTENT);
        check(pages!=null && pages.pages().size()==n,"pages "+x);
    }


    private void streets(){
        var route=new CityFootpath(level,169,-209,-59,209,11).from(0,0,-9);
        for(int x=-196;x<=196;x++)route.steps(x,0,-9);
        for(int x:new int[]{193,205}){
            check(at(x,1,-10).is(LOOM) && at(x,2,-10).is(WOOL.magenta()),"sample loom at "+x);
            check(at(x,1,-9).isAir() && at(x,2,-9).isAir(),"cloth in the road "+x);
        }
        for(int x:new int[]{-132,0,80,150})route.steps(x,16,-53);
        for(int x:new int[]{-172,-60,-40,40,60,172}){
            route.steps(x,0,-26);
            route.near(x+4,5,-29);
        }
        int people=0;
        for(var p:OathholdPopulation.sampleAllPlannedCitizens()){
            if(Math.abs(p.lx())>196 || p.lz()<-36 || p.lz()>=0)continue;
            route.steps(p.lx(),p.ly()-1,p.lz());
            people++;
        }
        check(people==61,"parade residents and performers "+people);
        int n=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(-201,0,-39),pos(201,8,0))).size();
        check(n>=people,"residents "+n+" / "+people);
        book(-92,1,-32,2);
        book(105,3,-24,2);
        route.near(-92,0,-32);
        route.near(105,2,-24);
        route.steps(112,2,-24);
        for(int x:new int[]{-106,-78})route.steps(x,0,-21);
        System.out.println("GRAND PARADE 393 paving stones, four stair flights, "+n+" people, six shops, stage and peach house");
    }

    @Override protected void record(){
        place("parade",-209,-64,209,15,c->{
            OathholdFortifications.build(c);
            OathholdInnerCore.build(c);
            OathholdPopulation.build(c);
        });
        server(this::streets);
        view("hall",31,18,16,-6,16,-43);
        view("way",-15,5,-9,-94,7,-9);
        view("plumes",-32,10,-4,-56,8,-27);
        view("mercer",-40,3,-14,-42,4,-22);
        view("baker",-55,6,-6,-60,6,-21);
        view("green",-72,15,6,-92,10,-26);
        loaded(-92,23,-26);
        view("front",-93,6,-5,-92,9,-27);
        view("fruit",-95,6,-20,-107,6,-27);
        view("copper",-98,4,-22,-91,15,-27);
        view("orchard",-86,4,-21,-79,6,-26);
        view("pots",-109,4,-21,-101,3,-19);
        view("winter",-93,3,-29,-92,2,-32);
        view("under",-94,10,-22,-109,7,-27);
        view("outside",-121,12,-7,-105,8,-27);
        view("order",-133,3,-9,-131,13,-41);
        view("smith",-171,14,1,-172,10,-26);
        view("west",-195,6,-8,-141,6,-9);
        view("bunting",-151,20,2,-92,10,-24);
        view("masks",48,12,-9,88,7,-9);
        view("gold",54,6,-3,58,5,-22);
        view("library",80,6,-8,81,16,-47);
        view("audience",106,3,-11,111,6,-25);
        view("play",112,6,-4,112,9,-26);
        view("wings",120,5,-24,109,5,-26);
        view("script",103,5,-23,105,4,-25);
        view("sun",112,4,-20,112,8,-31);
        view("faces",105,25,-6,111,22,-21);
        view("theatre",137,23,10,109,12,-26);
        view("abbey",150,4,-9,150,9,-43);
        view("herbs",164,6,-8,171,6,-19);
        view("east",193,6,-9,164,7,-9);
        time(18000);
        view("curtain",113,6,-9,112,7,-26);
        view("borders",110,5,-21,100,8,-29);
        view("embers",76,5,-9,25,7,-9);
        view("lights",-38,5,-10,-153,7,-9);
        view("roof",-88,17,5,-92,13,-30);
        view("candle",-103,4,-21,-97,5,-25);
        server(()->{
            var cliff=new AABB(pos(-137,15,-68),pos(-124,21,-52));
            var fox=level.getEntitiesOfClass(OathholdCitizen.class,cliff,
                c->c.runner()!=null && c.runner().number()==23);
            check(fox.size()==1 && fox.getFirst().isAlive() && fox.getFirst().getZ()>-64
                && fox.getFirst().getY()>=185.9,"runner beyond upper terrace");
        });
    }
}
