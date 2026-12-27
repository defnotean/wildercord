package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import static dev.wildercord.world.sites.oathhold.FairDay.*;

/** Let each neighbour set the pace. Observe from street level without forcing a pose. */
public class PilotFilmTest extends FairWalk {
    @Override protected int fieldOfView(){return 63;}
    private void visit(FairDay fair,DawnWitness who){
        square(fair);
        shot("front",-4.385,3.26,8.786,-4,3.04,6);
        client.waitFor(mc->{
            for(var entity:mc.level.entitiesForRendering()){
                if(entity instanceof OathholdCitizen p && p.portrait()==who){
                    float seconds=(p.tickCount+Math.floorMod(p.getId()*71,239))/20F%(who.seconds()+2.9F);
                    return p.position().distanceToSqr(pos(x-4,2,z+6))<.55 && (seconds<.068F || seconds>who.seconds()+2.852F);
                }
            }
            return false;
        },350);
        int frames=(int)Math.ceil(who.seconds()*20);
        roll(who.name().toLowerCase(java.util.Locale.ROOT),frames,(i,tick)->{
            double q=(double)i/frames;
            double side=(who==DawnWitness.REI?-1:1)*(.74-1.14*q);
            angle(tick,x-4+side,3.26-.13*q,z+8.375-.17*Math.sin(Math.PI*q),x-4,3.047,z+6);
        });
    }
    @Override protected void record(){
        visit(SHELL,DawnWitness.MIN);
        visit(REEF,DawnWitness.OSA);
        visit(BELL,DawnWitness.BRAM);
        visit(KOI,DawnWitness.REI);
    }
}
