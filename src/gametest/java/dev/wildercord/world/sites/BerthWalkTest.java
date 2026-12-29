package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdContent;
import dev.wildercord.world.sites.oathhold.OathholdPopulation;
import net.minecraft.world.phys.AABB;

import static net.minecraft.world.level.block.Blocks.*;

/** Both the rope town and the houses beyond the market are walkable
 * from the pier. Check every made bed and each planned workstation. */
public final class BerthWalkTest extends FleetWalk {
    private static final int[][] HOMES={
        {591,-241,2},{612,-241,1},{591,-274,2},{612,-274,2},{793,-241,2},{815,-241,1},{838,-242,2},{887,-241,2},
        {910,-241,1},{793,-274,1},{815,-274,2},{838,-274,2},{862,-274,1},{887,-274,2},{910,-274,2},
        {495,241,2},{518,241,1},{560,241,2},{582,241,1},{495,274,2},{518,274,2},{541,274,1},{563,274,2},
        {590,274,1},{612,274,2},{651,275,2},{674,275,1},{697,275,2},{720,275,2},{743,275,1},{766,275,2}
    };

    private void walk(boolean north){
        int last=north?924:785,sign=north?-1:1;
        var path=new CityFootpath(level,169,483,north?-288:210,last,north?-210:288).from(676,1,215*sign);
        int beds=0;
        for(var h:HOMES)if((h[1]<0)==north){
            path.steps(h[0],8,h[1]-10*sign);
            for(int i=-10;i<=10;i++)path.steps(h[0],0,h[1]+i);
            for(int j=1;j<=h[2];j++)for(int d:new int[]{-2,2}){
                int x=h[0]+d,z=h[1]+5*sign,y=j*8+1;
                check(at(x,y,z).is(net.minecraft.tags.BlockTags.BEDS)
                    && at(x,y,z+sign).is(net.minecraft.tags.BlockTags.BEDS),"bed "+x+" "+y+" "+z);
                path.near(x,y-1,z);
                beds++;
            }
        }
        check(beds==(north?50:52),"bunks "+beds);
        int[][] books=north?new int[][]{{839,1,-245},{864,1,-239},{715,1,-247},{725,12,-274},{699,12,-234}}:
            new int[][]{{540,1,235},{695,1,279}};
        for(var b:books){
            book(b[0],b[1],b[2],2);
            path.near(b[0],b[1]-1,b[2]);
        }
        if(north){
            for(int z=-285;z<=-223;z++)for(int x:new int[]{670,712,754})path.steps(x,0,z);
            for(int x=645;x<=779;x++)path.steps(x,0,-254);
            for(int s:new int[]{-1,1})for(int e:new int[]{-1,1})for(int y=1;y<=11;y++)for(int u=-1;u<=1;u++)
                path.steps(712+e*(59-y),y,-254+s*20+u);
            int fish=level.getEntitiesOfClass(net.minecraft.world.entity.Display.ItemDisplay.class,
                new AABB(pos(645,1,-284),pos(779,8,-221))).size();
            check(fish==16,"fresh catch "+fish);
        }
        for(var h:HOMES)if((h[1]<0)==north){
            var loose=level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                new AABB(pos(h[0]-10,0,h[1]-14),pos(h[0]+10,28,h[1]+14)),
                e->e.getItem().getItem() instanceof net.minecraft.world.item.BlockItem b &&
                    b.getBlock() instanceof net.minecraft.world.level.block.FlowerBlock);
            check(loose.isEmpty(),"broken flower box at "+h[0]+" "+h[1]);
        }
        int n=0,steps=0;
        for(var a:OathholdPopulation.sampleAllPlannedCitizens()){
            if(a.lx()<483 || a.lx()>last || a.lz()*sign<222 || a.lz()*sign>288)continue;
            steps=Math.max(steps,path.steps(a.lx(),a.ly()-1,a.lz()));
            n++;
        }
        check(n==(north?178:105),"posts "+n);
        var volume=new AABB(pos(481,0,north?-290:218),pos(last+2,26,north?-218:290));
        var workers=level.getEntitiesOfClass(OathholdCitizen.class,volume);
        check(workers.size()>=n,"staff "+workers.size());
        if(north){
            check(workers.stream().filter(a->a.atMarket()!=null).count()==66,"twelve stalls");
            check(workers.stream().filter(a->a.gateCrew()!=null).count()==12,"crew at the west entrance");
        }
        System.out.println("BERTH "+(north?"north":"south")+" jobs "+n+", stairs and walks up to "+steps+", beds "+beds);
    }

    @Override protected void record(){
        place("herring",482,-290,926,-177,this::basin);
        server(()->walk(true));
        view("first",711,37,-161,710,17,-250);
        loaded(712,0,-254);
        view("market",625,19,-198,703,21,-254);
        view("span",701,10,-203,678,11,-248);
        view("doors",712,4,-218,712,8,-249);
        view("cross",708,4,-237,712,9,-278);
        view("gate",628,7,-254,653,16,-254);
        view("auction",652,5,-254,721,14,-255);
        view("metal",674,5,-252,707,11,-252);
        view("marlin",690,8,-254,713,13,-254);
        view("table",699,4,-257,698,5,-266);
        view("gulls",756,4,-248,675,10,-250);
        view("upper",721,14,-238,743,17,-235);
        view("fromabove",700,15,-244,716,10,-260);
        view("window",706,18,-253,717,31,-253);
        view("end",783,8,-255,764,18,-254);
        view("net",836,9,-204,862,14,-247);
        view("village",887,29,-172,853,14,-246);
        view("rope",867,4,-236,861,19,-242);
        view("red",835,5,-220,837,13,-247);
        view("home",838,4,-234,834,3,-244);
        view("blue",842,10,-239,835,11,-245);
        view("sleep",839,18,-241,836,18,-249);
        view("lane",880,4,-254,824,9,-256);
        view("back",916,23,-261,829,14,-263);
        view("link",624,5,-215,591,8,-238);
        time(18000);
        view("rain",841,4,-216,859,14,-248);
        view("night",740,6,-254,708,13,-254);
        time(1800);
        place("riggers",482,177,793,290,this::basin);
        server(()->walk(false));
        view("front",555,11,186,545,14,250);
        view("wheel",542,5,220,539,11,241);
        view("corner",580,4,216,548,11,249);
        view("houses",538,6,257,573,11,259);
        view("rear",654,4,261,717,11,269);
        view("across",648,40,161,691,16,253);
        view("above",698,61,222,674,9,263);
        view("quarter",581,57,163,590,10,252);
        time(18000);
        view("tar",607,7,198,556,12,247);
        view("lit",752,28,162,695,18,238);
    }
}
