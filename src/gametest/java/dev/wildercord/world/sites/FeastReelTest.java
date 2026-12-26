package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import static java.lang.Math.*;

/** Four continuous takes of the supper and the dancing couple.
 * Every exposure advances the same server and its residents one tick. */
public class FeastReelTest extends StreetFilm {
    @Override protected void record(){
        place("feastfilm",-78,535,78,722,c->{
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdPopulation.build(c);
        });
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        time(14530);
        view("warm",0,3,694,0,7,669);
        loaded(0,5,668);
        roll("arrival",113,(i,t)->{
            double q=i/112.;
            angle(t,.02,3.15-.71*q,698-7*q,0,7.4-4.5*q,669);
        });
        client.waitFor(mc->floorMod(mc.level.getGameTime(),Maying.REEL)>=Maying.REEL-7,275);
        roll("waltz",Maying.REEL,(i,t)->{
            double q=i/(Maying.REEL-1.);
            angle(t,-1.24+2.58*q,2.224-.31*sin(PI*q),690.75-1.47*sin(PI*q),0,1.953,685);
        });
        roll("courses",106,(i,t)->{
            double q=i/105.,z=681.62+5.07*q;
            angle(t,7.035,4.523-.38*q,z,10.23,3.164,z+1.055);
        });
        roll("judges",102,(i,t)->{
            double q=i/101.;
            angle(t,.26,9.48-.303*q,681-7.16*q,0,8.858+1.132*q,670);
        });
    }
}
