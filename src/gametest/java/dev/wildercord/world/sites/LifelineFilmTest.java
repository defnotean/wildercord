package dev.wildercord.world.sites;

import dev.wildercord.client.oathhold.RescueLaunch;
import dev.wildercord.world.sites.oathhold.*;
import static java.lang.Math.*;

/** Follow the moving launch and the mechanism on the lookout at
 * one exposure per server tick. Meet two of the watch on deck. */
public final class LifelineFilmTest extends ANewDay {
    @Override protected int distance(){return 11;}
    @Override protected int fieldOfView(){return 58;}

    private void call(int i){
        var f=BellCrew.get(i);
        meet(f.name(),"hello"+i,m->m.bellCrew()==f);
        pick(1);
        picture("sleeve"+i);
        pick(0);
        picture("help"+i);
        leave();
    }
    @Override protected void record(){
        place("lifeline",800,0,975,239,c->{
            OathholdTerrain.prepareChunk(c);
            OathholdFortifications.build(c);
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdPopulation.build(c);
        });
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        time(3600);
        view("quay",878,13.371,159,926.9,12,170);
        loaded(928,20,171);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,230);
        roll("rescue00",88,(j,t)->{
            double f=j/87.;
            angle(t,872.39+11.22*f,21.221-12.299*f,127.772+18.128*f,934.3,16.73-3.48*f,171.391);
        });
        view("automaton",893,24,163,925,28,171);
        roll("rescue01",111,(j,t)->{
            double f=j/110.;
            angle(t,897.438-1.416*sin(PI*f),23.161+8.267*f,157.92+24.378*f,926.116,28.569,171.271);
        });
        view("red",907,7.53,180,922,3,171);
        view("row",891.362,6.66,151,904,.922,158);
        world.getServer().waitFor(s->floorMod(level.getGameTime()-52,RescueLaunch.PERIOD)<6,650);
        roll("rescue02",134,(j,t)->{
            var p=RescueLaunch.course(t);
            double f=j/133.;
            angle(t,p.x()-9.194-1.375*cos(PI*f),6.616-4.121*f,p.z()+8.647-11.872*f,
                p.x()+.5,1.279,p.z()+.5);
        });
        view("cork",919.32,2.981,168.43,912.51,.282,171.5);
        roll("rescue03",68,(j,t)->{
            var belt=Lifeline.cork(1,t);
            double f=j/67.;
            angle(t,916.96-3.744*f,3.318-2.183*f,166.622-2.016*f,belt.x,.493,belt.z);
        });
        view("walk",923,3.84,196,930,3.517,185);
        call(51);
        view("kit",925,3.275,170,933,3.319,168);
        call(44);
        view("kitchen",929,3.919,157,938,3.843,153);
        time(13453);
        view("dusk",888,7.381,207,932,11,170);
        roll("rescue04",99,(j,t)->{
            double f=j/98.;
            angle(t,888-11.369*f,6.841+16.844*f,207-6.718*f,927.951,12.321+3.814*f,171.662-10.798*f);
        });
    }
}
