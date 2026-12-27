package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdContent;
import dev.wildercord.world.sites.oathhold.OathholdOuterLandmarks;
import dev.wildercord.world.sites.oathhold.OathholdOuterWards;
import dev.wildercord.world.sites.oathhold.OathholdPopulation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.AABB;

import static net.minecraft.world.level.block.Blocks.*;

public final class AbbeyWalkTest extends OathholdWalk {
    private void book(int x,int y,int z,int n){
        var b=level.getBlockEntity(BlockPos.containing(pos(x,y,z)));
        check(b instanceof LecternBlockEntity,"book in place "+x);
        var pages=((LecternBlockEntity)b).getBook().get(DataComponents.WRITTEN_BOOK_CONTENT);
        check(pages!=null && pages.pages().size()==n,"pages "+x);
    }

    private void checkBed(CityFootpath path,int x,int y,int z){
        int dir=Math.abs(x)==49?-Integer.signum(x):Integer.signum(x);
        var foot=at(x,y+1,z);
        check(foot.is(net.minecraft.tags.BlockTags.BEDS) && at(x+dir,y+1,z).is(foot.getBlock()),"bed "+x+" "+z);
        path.near(x,y,z);
    }

    private void bell(CityFootpath path,int x,int y,int z,int h){
        check(at(x,h,z).is(BELL),"bell "+x+" "+h+" "+z);
        path.near(x,y,z);
    }

    private void streets(){
        CityFootpath route=new CityFootpath(level,169,-80,-674,80,-534).from(2,0,-536);
        check(at(0,1,-538).is(OathholdContent.GUILD_REQUEST_BOARD),"board");
        route.near(0,0,-538);
        route.steps(0,0,-672);
        route.steps(0,0,-552);
        check(at(0,0,-582).is(WATER),"spring");
        check(at(0,1,-658).is(CHEST) && at(0,2,-658).isAir(),"altar chest");
        route.near(0,0,-658);
        book(-5,1,-658,3);
        route.near(-5,0,-658);
        book(-14,1,-542,2);
        route.near(-14,0,-542);
        for(int s:new int[]{-1,1}){
            for(int y=0;y<=36;y++)route.steps(s*41,y,y-663);
            for(int x=29;x<=41;x++)route.steps(x*s,36,-625);
            for(int y=0;y<=10;y++)route.steps(s*55+5,y,y-611);
            for(int z=-598;z<=-562;z+=6)for(int x:new int[]{49,61}){
                checkBed(route,x*s,10,z);
                if(s==1)checkBed(route,x,0,z+1);
            }
            book(55*s,1,-596,2);
            route.near(55*s,0,-596);
            book(28*s,37,-623,2);
            route.near(28*s,36,-623);
            bell(route,s*28,36,-629,37);
            bell(route,s*28,0,-625,1);
            for(int z:new int[]{-600,-582,-564})bell(route,40*s,0,z,2);
        }
        int far=0,people=0;
        for(var p:OathholdPopulation.sampleAllPlannedCitizens()){
            if(Math.abs(p.lx())>73 || Math.abs(p.lz()+604)>70)continue;
            far=Math.max(far,route.steps(p.lx(),p.ly()-1,p.lz()));
            if(Math.abs(p.lx())==72 && (Math.abs(p.lz())==649 || Math.abs(p.lz())==660)){
                int side=Integer.signum(p.lx());
                check(at(side*73,1,p.lz()).is(net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS),"lock window");
                route.steps(side*74,0,p.lz());
            }
            people++;
        }
        check(people==75+4+12,"planned abbey "+people);
        int n=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(-77,0,-678),pos(77,55,-530))).size();
        check(n>=people,"residents "+n+" / "+people);
        System.out.println("ABBEY 4 stair flights, 10 bells, 6 books, altar and 42 beds. "+
            n+" residents. Furthest post from garden "+far);
    }

    private void wing(String id,double x,double y,double z,double a,double b,double c){
        view(id,x,y,z-604,a,b,c-604);
    }

    @Override protected void record(){
        place("abbey",-109,-678,109,-530,c->{
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdPopulation.build(c);
        });
        server(this::streets);
        wing("bells",12,26,64,0,39,-18);
        loaded(28,102,-625);
        wing("arrival",5,7,79,0,14,50);
        wing("fromroad",0,4,67,0,6,45);
        wing("garth",-15,5,51,0,11,20);
        wing("approach",19,13,42,0,34,-12);
        wing("blue",0,23,15,0,36,-15);
        wing("cloister",-39,4,48,-39,5,13);
        wing("walk",36,4,12,27,6,22);
        wing("pavilion",-9,5,36,0,9,22);
        wing("mirror",4,4,26,0,1,22);
        wing("choir",0,4,7,0,18,-15);
        wing("altar",1,4,-19,0,14,-58);
        wing("rose",-4,13,-37,0,24,-61);
        wing("steps",7,3,-48,0,3,-54);
        wing("light",1,5,-57,-1,21,-24);
        wing("vaults",-4,17,-56,0,26,-22);
        wing("high",-6,32,-20,5,10,-50);
        wing("chapel",17,3,-38,0,6,-38);
        wing("dawn",34,5,-60,30,7,-35);
        wing("stairs",41,4,-62,41,21,-40);
        wing("belfry",42,39,-20,28,42,-21);
        wing("cast",32,39,-17,28,43,-21);
        wing("north",26,39,-26,33,33,-50);
        wing("supper",55,4,-49,57,6,-30);
        wing("kitchen",52,3,-35,49,4,-43);
        wing("clinic",55,4,1,57,3,16);
        wing("ward",54,4,28,64,4,26);
        wing("rooms",55,14,46,55,14,25);
        wing("beds",54,14,27,61,12,23);
        wing("script",-55,4,3,-59,3,18);
        wing("desks",-55,3,16,-62,3,20);
        wing("gables",94,21,54,52,16,26);
        wing("spires",87,74,92,0,30,0);
        wing("mount",0,60,101,0,34,-13);
        time(18000);
        wing("night",15,14,48,0,29,-10);
        wing("candles",0,6,-22,0,19,-60);
        wing("spring",14,7,26,0,7,22);
        wing("moon",73,82,81,0,22,-6);
    }
}
