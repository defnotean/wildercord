package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import static dev.wildercord.world.sites.oathhold.PaperFleet.current;
import static dev.wildercord.world.sites.oathhold.RiverNames.*;
import static dev.wildercord.world.sites.oathhold.Season.*;
import static java.lang.Math.*;

/** Scripted camera pass along the mat. For movement key coverage
 * at all four clubs use ClubRunTest and SixLightsTest. */
public final class ScullFilmTest extends ClubRunTest {
    @Override protected int fieldOfView(){return 69;}

    private double sweep(double t,double a,double b){
        double k=clamp((t-a)/(b-a),0,1);
        return k*k*(3-2*k);
    }

    private void race(Season g){
        var r=start(g);
        int since=world.getServer().computeOnServer(s->r.age(level.getGameTime()));
        int frames=r.finish()+42-since;
        roll("sculls",frames,(j,t)->{
            double k=t-r.start();
            double u=0;
            for(int i=0;i<8;i++){
                int a=i==0?16:r.cross(i-1)+4;
                u+=(r.u(i)-(i==0?0:r.u(i-1)))*sweep(k,a,a+27);
            }
            double end=sweep(k,r.finish()-4,r.finish()+36);
            double y=2+2.66*sweep(k,44,228)-2.74*sweep(k,290,437)+7.338*end;
            angle(t,g.x+u*g.face,1+reader().getEyeHeight(),g.z+26.5*g.face,
                g.x+u*g.face*.856,y,g.z+g.face*r.distance(k)*.847);
        });
        server(()->check(best(card(user()),g)==8,"sculls"));
        System.out.println("FOLDED filmed "+frames+" frames, eight lights, scripted camera");
    }

    private void sweep(Season g,String title,int n,boolean low){
        switchBank(g);
        roll(title,n,(j,t)->{
            double u=sweep(j,-17,n+13);
            double h=low?1.329+.291*cos(u*PI):3.371+9.431*u;
            double x=low?.078-1.763*u:5.535-7.142*u;
            double z=low?18.361-3.541*u:29.113-9.453*u;
            angle(t,g.x+x*g.face,h,g.z+z*g.face,
                g.x+(low?-2.353:0)*g.face,low?.737:10.291+4.224*u,g.z+(low?15.841:0)*g.face);
        });
    }
    @Override protected void record(){
        row(-1);
        sweep(Season.SNOW,"winter",68,false);
        switchBank(BUD);
        race(BUD);
        server(()->user().setGameMode(net.minecraft.world.level.GameType.SPECTATOR));
        row(1);
        sweep(SUN,"summer",63,false);
        time(13841);
        sweep(LEAF,"autumn",66,false);
        sweep(LEAF,"moored",70,true);
    }
    @Override protected void afterClose(TestWorldSave save){}
}
