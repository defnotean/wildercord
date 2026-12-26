package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Traverse the stalls together with their real neighbors. No jumping
 * from one side of a block to another, even around the gate towers. */
public final class FairWalkTest extends FleetWalk {
    private void road(){
        OathholdLaw.registerCityNow(level,0,169,0);
        var route=new CityFootpath(level,169,-215,0,215,212).from(0,0,202);
        int seats=0;
        for(var p:OathholdPopulation.sampleAllPlannedCitizens()){
            int x=Math.abs(p.lx()),z=p.lz();
            if(z>211 || z<0 || x>211 || p.ly()!=1)continue;
            if(z>=193 && x>=32 || x>=193 && (p.lx()>0 || z>=32)){
                route.steps(p.lx(),0,z);
                seats++;
            }
        }
        check(seats==78,"places "+seats);
        for(var q:FairPitch.ROWS){
            int i=q.stage()?10:0;
            book(q.x(i,9),1,q.z(i,9),q.stage()?2:1);
            route.near(q.x(i,9),0,q.z(i,9));
            if(q.stage()){
                check(at(q.x(-10,9),2,q.z(-10,9)).is(BELL),"cue "+q);
                route.near(q.x(-10,9),0,q.z(-10,9));
            }
            for(int u=-15;u<=16;u++)for(int v=13;v<=15;v++){
                int x=q.x(u,v),z=q.z(u,v);
                route.steps(x,0,z);
                for(int h=3;h<=5;h++)check(at(x,h,z).isAir(),"low roof "+q+" "+x+" "+z+" "+h);
            }
        }
        for(int s:new int[]{-1,1}){
            book(s*206,1,198,2);
            route.near(s*206,0,198);
            route.near(s*202,0,204);
        }
        System.out.println("FAIR 78 posts, 23 books, both bells, 2016 walking spaces. Long routes "+
            route.steps(-198,0,47)+" and "+route.steps(198,0,6));
    }

    @Override protected void record(){
        place("fair",-232,0,231,237,WillowWalkTest::build);
        server(this::road);
        view("wide",34,46,174,116,7,206);
        loaded(80,2,205);
        view("road",34,3.1,198,112,6,198);
        view("arch",27,3,198,53,10,198);
        view("boat",80,4.4,193,80,8,208);
        view("silk",106,3,198,114,4,205);
        view("fruit",132,3,199,154,5,205);
        view("kiln",171,3,198,171,5,207);
        view("corner",193,4,200,207,6,208);
        view("walk",198,3,186,198,6,102);
        loaded(203,1,176);
        view("cafe",197,2.8,173,206,4,169);
        view("sweet",196,3.5,141,206,3,152);
        view("kite",195,3,71,206,6,81);
        view("cloth",197,3,56,206,4,50);
        view("east",197,3,3,198,6,78);
        view("inside",198,3.1,39,198,7,103);
        view("fromBench",197,2.67,114,199,7,33);
        time(11950);
        view("west",-198,5,41,-198,4,131);
        loaded(-203,1,48);
        view("glass",-198,3,56,-206,4,50);
        view("potter",-197,3.2,84,-204,4.5,76);
        view("spice",-198,3,105,-205,5,118);
        view("curve",-198,5,158,-198,6,191);
        time(17100);
        view("glaze",-175,3.1,196,-170,4.6,207);
        view("along",-154,2.62,198,-60,6,198);
        view("saucer",-168.4,2.86,198,-169,3.2,204);
        view("garden",-198,3.4,196,-203,4,205);
        loaded(-206,1,198);
        view("trail",-187,3,198,-71,6,198);
        view("kettle",-154,3,198,-142,5,207);
        view("wings",-122,3,198,-105,5,205);
        view("bell",-80,4,193,-80,7,208);
        view("gold",-60,3,198,-25,8,198);
        view("flying",198,3.1,174,198,9,208);
        view("peel",149,3.16,198,151,4,205);
        view("vessels",186,2.6,198,183,4.2,205);
        view("night",114,32,166,169,5,204);
    }
}
