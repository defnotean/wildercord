package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdPopulation;
import net.minecraft.world.phys.AABB;
import static net.minecraft.world.level.block.Blocks.*;

/** All ten small craft, books and crew. Run against the wharfs, cranes,
 * two markets and homes together to check the sightlines towards shore. */
public final class FishingWalkTest extends FleetWalk {
    private static final int[][] CRAFT={
        {587,-181,20},{635,-167,26},{683,-186,17},{731,-174,23},{779,-182,19},
        {577,170,22},{637,181,18},{685,164,24},{721,188,21},{781,174,25}
    };

    private void walk(int s){
        int lo=s<0?-222:145,hi=s<0?-145:222;
        var path=new CityFootpath(level,169,560,lo,799,hi).from(676,1,215*s);
        int books=0,posts=0,steps=0;
        for(var d:CRAFT){
            int x=d[0],z=d[1],h=d[2];
            if(Integer.signum(z)!=s)continue;
            check(at(x,h+1,z-s*3).is(OCHRE_FROGLIGHT),"mast "+x);
            book(x+4*s,2,z+10*s,1);
            path.near(x+4*s,1,z+10*s);
            path.steps(x+s,1,z-5*s);
            path.steps(x+5*s,1,209*s);
            if(Math.abs(z)<=180){
                check(at(x+5*s,6,201*s).is(DARK_OAK_WOOD),"catch line");
                for(int u:new int[]{5,6})path.steps(x+u*s,1,201*s);
            }
            check(!level.getEntitiesOfClass(OathholdCitizen.class,
                new AABB(pos(x-10,0,z-15),pos(x+10,12,z+15))).isEmpty(),"workers "+x);
            books++;
        }
        for(var a:OathholdPopulation.sampleAllPlannedCitizens()){
            if(a.lx()<562 || a.lx()>799 || a.lz()*s<150 || a.lz()*s>205)continue;
            steps=Math.max(steps,path.steps(a.lx(),a.ly()-1,a.lz()));
            posts++;
        }
        check(books==5 && posts==10,"berths "+books+" posts "+posts);
        System.out.println("CATCH side "+s+" ledgers "+books+" posts "+posts+" far "+steps);
    }

    @Override protected void record(){
        place("fishers",541,-288,810,-109,this::basin);
        server(()->walk(-1));
        view("north",652,37,-141,688,14,-200);
        loaded(635,27,-164);
        view("shore",699,18,-145,717,16,-220);
        view("jars",614,7,-134,638,13,-173);
        view("fish",737,6,-139,716,11,-187);
        view("crew",688,5,-165,680,5,-188);
        view("furled",692,6,-167,678,10,-189);
        view("tow",611,15,-200,732,9,-187);
        view("awning",727,4,-197,721,5,-184);
        view("sale",725,4,-189,728,3,-181);
        view("lanes",705,8,-211,651,9,-192);
        view("landing",630,4,-211,630,5,-201);
        view("home",593,8,-159,581,11,-189);
        time(18000);
        view("lights",703,18,-142,698,11,-204);
        time(3400);
        place("tenders",541,109,810,288,this::basin);
        server(()->walk(1));
        view("south",650,34,140,676,14,208);
        loaded(685,25,161);
        view("works",697,36,118,663,20,242);
        view("ruby",763,9,134,782,13,183);
        view("home",629,8,143,612,13,201);
        view("yards",699,5,188,679,12,159);
        view("boat",731,7,169,719,10,183);
        view("ledger",723,4,203,726,3,197);
        view("kelp",689,6,175,682,2,164);
        view("landing",690,4,211,690,5,201);
        time(18000);
        view("ink",735,22,121,701,10,202);
    }
}
