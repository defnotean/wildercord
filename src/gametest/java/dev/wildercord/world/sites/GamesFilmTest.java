package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashMap;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.GamesRoad.*;
import static java.lang.Math.*;

/** One exposure to each tick. No teleports or impulses to the crowd. */
public final class GamesFilmTest extends GamesWalkTest {
    private final HashMap<Integer,Vec3> from=new HashMap<>();
    private double furthest;
    private int calls,swings,fighters;
    private int round=-1;
    private void measure(GamesRoad road){
        var all=people(road);
        for(var a:all){
            int index=TrialPair.officer(a.game()),slot=GamesRoad.position(index);
            if(slot>=21){
                Vec3 start=from.computeIfAbsent(index,k->a.position());
                furthest=max(furthest,a.position().distanceTo(start));
                continue;
            }
            if(slot!=0 || TrialPair.start(a.game())==0)continue;
            var p=TrialPair.of(road,TrialPair.round(a.game()));
            if(TrialPair.round(a.game())!=round){fighters++;round=TrialPair.round(a.game());}
            int dt=(int)(level.getGameTime()-TrialPair.start(a.game()));
            var beat=p.pass().cue(dt);
            if(beat==null)continue;
            switch(beat.cue()){
                case CROSS->calls++;
                case MISS,CHECK,YIELD->swings++;
                default->{}
            }
        }
    }
    private void reel(GamesRoad r){
        int s=r.side;
        calls=swings=fighters=0;round=-1;furthest=0;
        from.clear();
        server(()->{
            var p=user();
            p.teleportTo(level,ORIGIN-s*41+.5,171,r.z(0)+.5,java.util.Set.of(),90*s,0,false);
        });
        approach(r);
        world.getServer().waitFor(server->TrialPair.start(find(r,0).game())>0,300);
        roll(r.day()?"red":"blue",425,(j,t)->{
            if(j>=163){
                measure(r);
                double t0=(j-163)/262.;
                double shift=sin(PI*(t0-.5));
                double arc=cos(PI*(t0-.5));
                double xc=r.x(16)+.5;
                double zc=r.z(-7);
                // Sit between the mat and the rail. No spectator,
                // pillar or bell between the lens and the blades.
                angle(t,xc+s*(.726-2.267*shift),3.291+.864*(1-arc),zc+s*(2.968+.303*arc),
                    xc,3.046+.08*arc,zc);
                return;
            }
            measure(r);
            double u=min(1,j/154.);
            double walk=u*u*(3-2*u);
            double track=clamp((j-159)/205.,0.,1.);
            double watch=clamp((j-42)/112.,0.,1.);watch=watch*watch*(3-2*watch);
            double x=ORIGIN-s*(42-19.734*walk-9.516*track);
            double z=r.z(0)+s*(-.269+.222*sin(walk*PI)-4.179*track+.937*sin(track*PI));
            double y=2.811+1.377*walk+.69*sin(PI*track)+.286*track;
            angle(t,x,y,z,ORIGIN+(-s*16+.459)*watch,
                12.591-9.482*watch+.172*sin(track*PI),r.z(0)-6.991*s*watch);
        });
        System.out.println("GAMES "+r+" rounds "+fighters+" sparks "+calls+" decisions "+swings+" longest walk "+furthest);
        check(calls>=3 && swings>=1 && fighters>=2 && furthest>3.115,"motion "+r);
    }
    @Override protected void record(){
        prepare();
        reel(SUN);
        time(11597);
        reel(MOON);
    }
    @Override protected void afterClose(TestWorldSave save){}
}
