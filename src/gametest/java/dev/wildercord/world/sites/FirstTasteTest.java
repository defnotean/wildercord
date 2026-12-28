package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import net.minecraft.world.phys.AABB;
import static java.lang.Math.*;

/** Keep the sign and meal hand-off in motion. Each exposure is one
 * tick in the same world as the working cooks. */
public final class FirstTasteTest extends EightLadlesTest {
    private int given,returned;
    @Override protected int fieldOfView(){return 65;}
    @Override protected void record(){
        ready();
        time(12962);
        client.waitFor(mc->BootCat.age(mc.level.getGameTime())<9,BootCat.PERIOD+97);
        roll("shell",241,(j,t)->{
            double u=.5-.5*cos(PI*j/240);
            double v=.5-.5*cos(PI*u*u);
            angle(t,502.614+6.596*u,3.653+3.122*v,-30.377-.62*v,
                513.198,5.32+2.726*v,-31.273+.214*v);
        });
        var poe=Teahouse.get(11);
        var fen=Teahouse.get(12);
        client.waitFor(mc->{
            double u=poe.local(mc.level.getGameTime());
            return u>.274 && u<.288;
        },437);
        roll("spoon",177,(j,t)->{
            double u=.5-.5*cos(PI*j/176);
            double n=sin(PI*j/176);
            angle(t,510.74+1.098*n,3.761-.212*n,-30.164-1.461*u,
                514.127,3.268+.052*n,-30.939);
            if(poe.bowl(t,true)==poe.bowl(t-1,true))return;
            var people=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(512,170,-33,516,175,-28));
            var a=people.stream().filter(m->m.atSteamer()==poe).findFirst().orElseThrow();
            var b=people.stream().filter(m->m.atSteamer()==fen).findFirst().orElseThrow();
            check(poe.together(a,t) && fen.together(b,t),"hands out of reach "+a.position()+" "+b.position());
            if(fen.bowl(t,true))given++;else returned++;
            System.out.println("LADLES cup "+j+" mender "+fen.bowl(t,true)+" gap "+a.distanceTo(b));
        });
        check(given==1 && returned==1,"one taste and one return");
        client.waitFor(mc->{
            long now=mc.level.getGameTime()%354;
            return now>44 && now<52;
        },401);
        roll("wool",245,(j,t)->{
            double u=.5-.5*cos(PI*j/244);
            double n=sin(PI*j/244);
            angle(t,531.292+3.113*n,4.118+.164*n,-31.951-.926*(1-2*u),
                539,4.48-.208*n,-32.011);
        });
    }
}
