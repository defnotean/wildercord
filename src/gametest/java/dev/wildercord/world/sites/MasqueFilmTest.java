package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.Mummer;

import static java.lang.Math.*;

/** Street level and a cut to the clock. The camera moves. The dancers
 * and puppets keep their time and movement from the server. */
public final class MasqueFilmTest extends MasqueWalkTest {
    @Override protected int fieldOfView(){return 63;}
    private double through(int j,int frames){
        double u=j/(frames-1.);
        return u*u*(3-2*u);
    }

    @Override protected void record(){
        row(1);
        time(2640);
        square(-1);
        roll("marigold",154,(j,t)->{
            var m=Mummer.of(-1,1);
            var a=m.step(t);
            double p=through(j,154);
            angle(t,-68.372+4.212*p,2.726+3.395*p,631.243+3.528*p,
                -57.272+.56*a.x()-2.431*p,3.567+.391*m.lift(t)+.681*p,628+.574*a.z());
        });
        view("support",-42.2,2.876,634.55,-52.58,4.213,628);
        roll("runners",112,(j,t)->{
            double p=through(j,112);
            angle(t,-42-9.64*p,2.491-.265*sin(p*PI),634.573,
                -49.1-8.526*p,3.261+1.242*p,628);
        });

        time(11710);
        square(1);
        view("rain",36,10,622.77,46,4,628);
        roll("raincoat",150,(j,t)->{
            double p=through(j,150);
            angle(t,33.22+16.89*p,10.127-5.871*p,622.198+.367*p,
                43.258+15.148*p,4.794+.551*p,628);
        });
        view("front",68,4,623,58,6,628);
        roll("pearl",126,(j,t)->{
            var m=Mummer.of(1,1);
            var a=m.step(t);
            double p=through(j,126);
            angle(t,68.546,4.796+1.726*p,622.425+10.779*p,
                59+.562*a.x(),3.527+.447*m.lift(t),628+.59*a.z());
        });

        row(-1);
        time(13471);
        square(0);
        view("hymn",-10,2.641,-679,-3,3.317,-673);
        roll("singers",103,(j,t)->{
            double p=through(j,103);
            angle(t,-10+6.46*p,2.376+.692*p,-679.277,
                -5+5.452*p,2.597+1.197*p,-673);
        });
        view("cloud",.2,4.2,-682,0,6,-670);
        roll("midnight",158,(j,t)->{
            double p=through(j,158);
            angle(t,.226-1.62*p,4.48+2.675*p,-682.211-11.26*p,
                0,7.937+.801*p,-670);
        });
    }
}
