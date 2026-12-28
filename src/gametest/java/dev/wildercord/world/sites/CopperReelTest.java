package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.CoachRoad;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import static java.lang.Math.*;

/** Follow the actual timetable. Step the simulation once per frame,
 * leaving the two teams and the traffic in the street in charge. */
public final class CopperReelTest extends CrewWalkTest {
    private static final CoachRoad ROAD=CoachRoad.ALL.getFirst();
    @Override protected int distance(){return 10;}
    @Override protected int fieldOfView(){return 60;}
    private void track(int i,int way,int frames,String name){
        var at=ROAD.platform(i,way);
        server(()->angle(level.getGameTime(),at.getX()+way*7,3,935,at.getX(),2,at.getZ()));
        loaded(at.getX(),0,at.getZ());
        int[] selected={-1};
        world.getServer().waitFor(s->{
            long now=level.getGameTime();
            int car=ROAD.present(now,i,way);
            if(car<0 || ROAD.phase(now,car)%CoachRoad.BEAT>=6)return false;
            selected[0]=car;
            s.tickRateManager().setFrozen(true);
            return true;
        },ROAD.gap()+50);
        roll(name,frames,(f,t)->{
            int phase=ROAD.phase(t,selected[0]);
            check(ROAD.way(phase)==way,"changed direction");
            var coach=ROAD.sample(ROAD.length(phase,1));
            double x=coach.x(),z=coach.z();
            if(way<0){
                double a=PI*f/(frames-1);
                angle(t,x-1.8-5.7*cos(a),3.1+1.85*sin(a),z+4.68+1.36*sin(a),x-1.72,2.34,z);
            }else if(f<94){
                double a=PI*f/94;
                angle(t,x+1.91+4.67*cos(a),3.41+.93*cos(a),z-5.38-.46*sin(a),x+1.78,2.32,z);
            }else if(f<167){
                double a=(f-94)/73.;
                angle(t,-140-3.52*a,4.2-1.43*a,935,-153,2.52,935.37);
            }else{
                double a=(f-167.)/(frames-167.);
                angle(t,x+8.83-1.91*a,2.32+3.07*a*a,z-2.35-3.77*a,x+2.67,2.49,z);
            }
        });
    }
    @Override protected void record(){
        time(4486);
        street("runcoach",-288,864,-33,983);
        track(14,1,252,"copper_out");
        time(13847);
        track(16,-1,119,"copper_back");
    }
    @Override protected void afterClose(TestWorldSave save){}
}
