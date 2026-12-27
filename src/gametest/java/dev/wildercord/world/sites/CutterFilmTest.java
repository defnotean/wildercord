package dev.wildercord.world.sites;

import dev.wildercord.client.oathhold.LanternCutter;
import dev.wildercord.world.sites.oathhold.*;
import static java.lang.Math.*;

/** Hold the whole stretch of water for the takes. Clock the cranes,
 * boat covers and ray passes from real game ticks. */
public final class CutterFilmTest extends ANewDay {
    @Override protected int distance(){return 11;}
    @Override protected int fieldOfView(){return 57;}
    private void waitUntil(int period,int start){
        world.getServer().waitFor(server->Math.floorMod(level.getGameTime()-start,period)<6,period+50);
    }
    private void cutter(int s){
        view(s<0?"moon":"sun",879,5.611,s*51,910,8.16,s*55);
        loaded(922,2,s*36);
        // A broadside, then a turn towards the glass shop.
        if(s>0)waitUntil(563,207);
        else waitUntil(649,331);
        roll(s<0?"cutter04":"cutter01",104,(j,t)->{
            var p=LanternCutter.course(s,t);
            double f=j/103.,reach=18.327-3.236*sin(f*PI);
            angle(t,p.x()-reach,6.947-3.761*f,p.z()+s*(6.717-8.331*f),
                p.x(),7.384-1.324*f,p.z());
        });
    }
    private void speak(int i){
        var f=BellCrew.get(i);
        meet(f.name(),"hand"+i,m->m.bellCrew()==f);
        pick(0);picture("friend"+i);pick(0);picture("story"+i);leave();
    }
    @Override protected void record(){
        place("cutters",800,-176,975,175,c->{
            OathholdTerrain.prepareChunk(c);
            OathholdFortifications.build(c);
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdPopulation.build(c);
        });
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        time(3418);
        view("crossing",858,12,92,935,10,66);
        loaded(922,2,84);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,230);
        view("roofs",888,30,143,938,14,77);
        view("window",904,9,110,932,6,82);
        roll("cutter00",91,(i,t)->{
            double f=i/90.;
            angle(t,861+14.5*f,15.017-4.893*f,116-21.53*f,928.13,10.293,80.931-9.515*f);
        });
        cutter(1);
        view("boom",895,9.39,93,915,9,84);
        waitUntil(456,39);
        roll("cutter02",147,(i,t)->{
            double f=i/146.,a=(t%456)/456.;
            double k=max(0,min(1,(a-.061)/.336)),height=14.35-15.467*k*k*(3-2*k);
            angle(t,900.849-1.946*f,12.83*(1-f)+.964,90.84+f*4.3,911,height+1.632*f,84);
        });
        view("water",890,1.146,103,925,2,94);
        waitUntil(306,276);
        roll("cutter03",99,(i,t)->{
            double a=t*(2*PI/306.)+.514;
            double x=904+16.712*cos(a),z=99+6.374*sin(a);
            double f=i/98.;
            angle(t,x-7.314-3.817*f,1.011+2.716*f,z+9.639-3.716*f,
                x,1.142+1.247*sin(f*PI),z);
        });
        view("chains",926,3.777,40,938,3.759,37);
        view("tools",932.411,3.339,40.477,937,3.437,41);
        view("soup",933,4,58,936,4,61);
        speak(20);
        view("bridge",938,5.137,-3,939,4.976,-33);
        time(10624);
        view("lenses",902.61,6.137,-43.3,938,7.75,-38);
        cutter(-1);
        view("turn",915,18.77,-86,941,18.43,-84);
        roll("cutter05",97,(i,t)->{
            double f=i/96.;
            angle(t,919+6.561*f,15.641+4.419*f,-90.748+13.991*f,939,18.673,-84);
        });
        view("people",933,3.632,-36,937,3.394,-34);
        view("barracks",934.627,10.629,-60,938,10.331,-63);
        speak(2);
        view("front",930,4,-78,939,4,-84);
        speak(15);
        time(13281);
        view("late",864,9.264,-66,935,13.849,-60);
        view("bell",918.471,3.717,-85.789,922,3.718,-84);
        roll("cutter06",102,(i,t)->{
            double f=i/101.;
            angle(t,886-7.987*f,5.474+13.097*f,-69.291-13.824*f,939,12.144,-67.521);
        });
    }
}
