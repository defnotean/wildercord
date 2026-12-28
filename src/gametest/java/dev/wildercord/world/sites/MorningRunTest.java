package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import static java.lang.Math.*;

/** Hold a continuous shot from one exchange to the next. The dogs
 * run on their own clocks. Only the viewer changes position. */
public final class MorningRunTest extends CrewWalkTest {
    @Override protected int fieldOfView(){return 69;}
    @Override protected int distance(){return 8;}
    @Override protected int delay(boolean first){return first?70:21;}

    private static double span(double t,double a,double b,double c,double z){
        double q=clamp(min((t-a)/(b-a),(z-t)/(z-c)),0,1);
        return .5-.5*cos(PI*q);
    }
    private void waitFor(PupTrot dog){
        client.waitFor(mc->Playbill.watching(mc.player)!=null,302);
        world.getServer().waitFor(s->dog.age(level.getGameTime())<4,dog.period+30);
    }
    @Override protected void record(){
        street("baker",522,-344,631,-200,true);
        time(2977);
        view("wheat",576.781,2.802,-286.134,577.753,4.917,-279.251);
        loaded(580,1,-279);
        waitFor(PupTrot.TEACAKE);
        roll("teacake",269,(i,t)->{
            var p=PupTrot.TEACAKE.at(t-1);
            double v=i/269.;
            double a=v*PI*2;
            double pass=span(i,27,86,121,197);
            double tip=span(i,135,168,202,257);
            double x=573.678-.397*sin(a+.853)+.719*tip;
            double z=p.z()+2.11*cos(a+.277)-.486*tip;
            angle(t,x,2.298-.693*pass+.289*tip,z,p.x()+.387,1.934-.294*pass+.228*tip,p.z()-.636*cos(a));
        });
        street("keepers",-35,-76,75,23,true);
        time(2854);
        view("gable",30.057,4.312,-26.218,17.326,6.537,-26.846);
        loaded(19,1,-27);
        waitFor(PupTrot.SLOOP);
        roll("sloop",320,(i,t)->{
            var p=PupTrot.SLOOP.at(t-1);
            double a=i/320.*2*PI;
            double lift=span(i,41,87,107,161);
            double low=span(i,186,219,253,295);
            double x=28.468+.362*sin(a)+2.123*lift+.652*low;
            double z=p.z()+1.558*cos(a)+lift*(-26.515-p.z())-2.453*low;
            angle(t,x,2.077+2.516*lift-.331*low,z,p.x()-.718-4.954*lift,1.917+4.67*lift-.214*low,
                p.z()-.237*cos(a)+lift*(-27-p.z()));
        });
        time(13468);
        view("mat",20.618,2.489,-31.076,17.563,2.394,-31.715);
        loaded(18,1,-32);
        waitFor(PupTrot.PECAN);
        roll("pecan",162,(i,t)->{
            double h=sin(PI*i/161.);
            double a=h*h;
            angle(t,19.839-.642*a,2.518+.189*a,-31.092+.116*a,17.54,2.313+.188*a,-31.881);
        });
    }
    @Override protected void afterClose(net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.level!=null && mc.player!=null && Playbill.watching(mc.player)!=null,434);
            again.getServer().waitFor(s->s.overworld().getEntitiesOfClass(OathholdCitizen.class,
                new net.minecraft.world.phys.AABB(12,168,-36,32,176,-18),
                a->a.firstBell()!=null && !a.firstBell().bakery()).size()==3,333);
        }
    }
}
