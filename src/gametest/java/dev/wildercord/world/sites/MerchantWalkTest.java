package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.ButtonFolk;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdInnerCore;
import dev.wildercord.world.sites.oathhold.OathholdPopulation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.AABB;

import static net.minecraft.world.level.block.Blocks.*;

public final class MerchantWalkTest extends OathholdWalk {
    private void book(int x,int y,int z,int n){
        var b=level.getBlockEntity(BlockPos.containing(pos(x,y,z)));
        check(b instanceof LecternBlockEntity,"book in place "+x);
        var pages=((LecternBlockEntity)b).getBook().get(DataComponents.WRITTEN_BOOK_CONTENT);
        check(pages!=null && pages.pages().size()==n,"pages "+x);
    }

    private void verifyMarket(){
        var path=new CityFootpath(level,169,-122,43,-35,152).from(-84,0,114);
        int n=0,far=0;
        for(var who:OathholdPopulation.sampleAllPlannedCitizens()){
            int x=who.lx(),z=who.lz();
            if(x< -122||x> -36||z<44||z>152)continue;
            far=Math.max(far,path.steps(x,0,z));
            n++;
        }
        check(n==16+24+2,"market households, wing makers and Ribbon Square pair "+n);
        var near=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(-123,0,42),pos(-35,7,154)));
        for(var job:new ButtonFolk.Job[]{ButtonFolk.Job.SASH,ButtonFolk.Job.HARVEST}){
            int x=job==ButtonFolk.Job.SASH?-69:-67;
            var worker=ButtonFolk.ALL.stream().filter(f->f.job()==job && f.post().lx()==x && f.post().lz()==148)
                .findFirst().orElseThrow();
            check(near.stream().filter(p->p.buttonMaker()==worker && p.getName().getString().equals(worker.name()))
                .count()==1,"missing or duplicate "+worker.name());
        }
        int live=near.size();
        check(live>=n,"resident count "+live);
        for(int x=-116;x<=-52;x++)for(int z:new int[]{58,74}){
            for(int y=1;y<=3;y++)check(at(x,y,z).isAir(),"cart lane "+x+","+y+","+z);
            path.steps(x,0,z);
        }
        for(int x=-107;x<=-59;x+=12){
            check(at(x,2,66).is(CHEST) && at(x,3,66).isAir(),"chest "+x);
            path.near(x,0,66);
        }
        path.near(-96,0,70);
        path.near(-84,0,111);
        book(-96,1,70,3);
        book(-84,1,111,2);
        for(int x=-122;x<=-38;x++)path.steps(x,0,114);
        System.out.println("MARKET WALK "+live+" vendors and customers within "+far+" steps, 2 books, 5 chests, 2 cart lanes and arch");
    }

    @Override protected void record(){
        place("merchant",-137,32,-20,166,c->{
            OathholdInnerCore.build(c);
            OathholdPopulation.build(c);
        });
        server(this::verifyMarket);
        view("outside",-40,29,132,-83,20,75);
        loaded(-84,39,114);
        view("swords",-85,23,155,-84,20,114);
        view("banners",-117,6,118,-99,12,124);
        view("bank",-120,14,134,-75,9,96);
        view("rope",-102,3,114,-84,5,114);
        view("arch",-87,3,114,-83,2,110);
        view("pavement",-57,3,114,-85,3,114);
        view("ice",-52,3,108,-55,3,99);
        view("herbs",-71,3,106,-70,3,98);
        view("fruit",-104,3,106,-106,3,99);
        view("cutter",-90,3,121,-88,3,128);
        view("jewels",-105,3,123,-106,3,130);
        view("cloth",-58,4,119,-54,3,128);
        view("gate",-26,16,70,-56,16,66);
        view("hall",-116,23,125,-92,18,66);
        view("copper",-47,58,105,-85,18,64);
        view("bays",-53,4,91,-94,7,83);
        view("aisle",-57,4,74,-103,8,68);
        view("till",-81,3,71,-85,3,65);
        view("weigh",-91,3,74,-95,2,69);
        view("ovens",-103,3,57,-100,3,65);
        view("skylights",-82,6,65,-95,24,72);
        view("timbers",-79,18,63,-106,10,59);
        time(18000);
        view("wreath",-84,21,84,-84,22,114);
        view("supper",-95,5,114,-109,5,101);
        view("moon",-64,18,143,-84,19,112);
        view("lamps",-37,12,67,-84,17,64);
        view("last",-101,4,74,-80,5,68);
    }
}
