package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import net.minecraft.world.phys.AABB;
import static net.minecraft.world.level.block.Blocks.*;

/** Walk the sea wall side streets starting on the long quay. Both
 * doors, both flights and all the books must work at the chunk seams. */
public class WindStreetTest extends FleetWalk {
    protected final void street(OathholdCanvas c){
        OathholdFortifications.build(c);
        basin(c);
    }

    protected final void house(int s){
        int z=257*s;
        place(s<0?"rescue":"loft",838,z-54,976,z+54,this::street);
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
    }

    private void walk(int s){
        int z=257*s;
        var path=new CityFootpath(level,169,865,z-48,947,z+48).from(942,1,215*s);
        for(int x=922;x<=946;x++)path.steps(x,0,z);
        for(int i=0;i<8;i++){
            for(int x=939;x<=940;x++){
                path.steps(x,1+i,z+12+i);
                if(s>0)path.steps(x,9+i,z-10-i);
            }
        }
        for(int i=8;i<=23;i+=3){
            for(int x=931;x<=932;x++)check(at(x,9,z+i).is(net.minecraft.tags.BlockTags.BEDS),"bunk "+x+" "+i);
            path.near(932,8,z+i);
        }
        for(int u:new int[]{-8,7}){
            book(930,1,z+u,2);
            path.near(930,0,z+u);
        }
        int far=0,count=0;
        for(var a:OathholdPopulation.sampleAllPlannedCitizens()){
            if(Math.abs(a.lz()-z)>26 || a.lx()<925 || a.lx()>945)continue;
            far=Math.max(far,path.steps(a.lx(),a.ly()-1,a.lz()));
            count++;
        }
        if(s<0){
            book(938,9,z+7,1);
            path.near(938,8,z+7);
            path.steps(929,0,z-11);
            path.near(928,0,z-8);
            path.steps(936,8,z-7);
            check(at(928,2,z-8).is(LODESTONE) && at(932,12,z-16).is(SEA_LANTERN)
                && at(934,28,z-19).is(SEA_LANTERN),"rescue house");
        }else{
            book(932,17,z-10,1);
            path.near(932,16,z-10);
            path.near(938,16,z-11);
            path.steps(928,16,z-13);
            check(at(938,17,z-11).is(LODESTONE) && at(929,22,z-15).is(SEA_LANTERN)
                && at(929,8,z-15).is(SEA_LANTERN),"loft");
        }
        var hands=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(923,0,z-27),pos(946,20,z+27)));
        // The newer wall pavement adds a sweep station alongside each watch house.
        check(count==(s<0?13:17) && hands.size()>=count,"posts "+count+" hands "+hands.size());
        System.out.println("WIND "+z+" "+count+" workers, 6 bunks and 3 books. Furthest post "+far);
    }

    @Override protected void record(){
        house(-1);
        server(()->walk(-1));
        view("walls",910,41,-220,931,14,-266);
        loaded(932,12,-273);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,64);
        view("steps",914,3,-256,935,8,-258);
        view("lane",922,3,-245,928,6,-268);
        view("bay",922,5.4,-268,932,6,-273);
        view("bell",922,23,-272,934,26,-276);
        view("clock",919,30,-289,935,25,-276);
        view("corner",923,4.09,-289,931,9.228,-268);
        view("water",922,3.193,-286,931,6,-271);
        view("vessel",925,3.731,-273,932,6,-273);
        view("gunwale",929,6.75,-280,932,6,-273);
        view("chalk",933,3.3,-266,932,5.1,-273);
        view("rope",925.2,2.948,-263.539,928,2.66,-265);
        view("doors",922,3,-242,932,6,-242);
        view("berths",935,11,-252,933,11,-234);
        view("balcony",934,11,-262,932,5,-273);
        time(17438);
        view("red",922,3,-248,929,6,-261);
        view("watch",922,4,-267,932,6,-273);
        time(2676);
        house(1);
        server(()->walk(1));
        view("walls",911,30,214,934,13,242);
        loaded(929,22,242);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,64);
        view("steps",919.484,3,258,932,8,245);
        view("street",918.6,3.18,229,931,6,243);
        view("paper",918.1,4.3,245,932,5,242);
        view("table",928,3.135,239,932,2.65,242);
        view("work",928,3.72,248,932,3,239);
        view("loom",931,12,247,934,11,238);
        view("gallery",926,11.7,248,927,11.8,240);
        view("hands",927.89,19.365,248,928,19,238);
        view("fish",908,36.55,236,923,33,244);
        view("ribbon",908,37.55,254,922,33,243);
        view("pair",909,33.4,245,922,33,244);
        view("flight",909,41,237,923,33,246);
        view("wind",896.3,47,224,924,31,246);
        view("quay",917.15,4.18,220,925,16,244);
        view("up",918.2,3.17,254,922,24,241);
        view("tower",917.9,7,234,929,15,240);
        view("deck",928,19.421,246,923,30,241);
        view("turn",919,4,265,928,6,248);
        time(14528);
        view("lanterns",917,5.164,258,932,8,250);
        view("river",917.3,17,235,927,17,244);
        view("quiet",922,3,248,930,4,242);
    }
}
