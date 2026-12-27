package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import static dev.wildercord.world.sites.oathhold.SwanLine.*;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.HashMap;
import java.util.HashSet;

/** The road, the car, the greeting at Ropewalk and the south
 * crossing. The world takes a real tick before every exposure. */
public final class SwanFilmTest extends SwanWalkTest {
    @Override protected int fieldOfView(){return 72;}
    @Override protected boolean longView(){return true;}
    private final HashMap<BlockPos,Vec3> starts=new HashMap<>();
    private final HashSet<BlockPos> posts=new HashSet<>();
    private double farthest;
    private int visible;
    private void watch(){
        var all=level.getEntitiesOfClass(OathholdCitizen.class,
            new AABB(pos(477,0,-230),pos(502,28,230)),OathholdCitizen::byTram);
        for(var person:all){
            var post=person.workplace();
            posts.add(post);
            var begin=starts.computeIfAbsent(post,x->person.position());
            farthest=max(farthest,begin.distanceTo(person.position()));
        }
        visible=max(visible,all.size());
    }

    private static double sweep(double v,double a,double b){
        double t=clamp((v-a)/(b-a),0,1);
        return t*t*(3-2*t);
    }

    private void ride(){
        view("readers",489,2.846,-115,483,3,-135);
        waitAt(1,0,10);
        int car=world.getServer().computeOnServer(s->SwanLine.car(level.getGameTime(),1));
        roll("canary",316,(j,t)->{
            var m=sample(t-1,0,car);
            if(j%4==0)watch();
            double k=sweep(j,0,84),lift=sweep(j,9,122),turn=sweep(j,100,179),ease=sweep(j,188,279);
            double y=2.688+14.466*lift+.813*turn-4.931*ease;
            double x=490.509+1.1*sin(k*PI)+.71*turn+.081*ease;
            double z=m.z()+31.58-18.011*k-11.84*turn-15.134*ease;
            double look=12.331+5.389*lift-.814*ease;
            angle(t,x,y,z,488.312-2.113*k,look,m.z()+1.057+1.712*turn-3.473*ease);
        });
        System.out.println("SWANS north "+posts.size()+" staff, visible together "+visible+" movement "+farthest);
    }
    private void walk(){
        view("taller",490,3.066,157,491,10,110);
        loaded(490,28,132);
        waitAt(4,3,17);
        int car=world.getServer().computeOnServer(s->SwanLine.car(level.getGameTime(),4));
        roll("copper",232,(j,t)->{
            if(j%4==0)watch();
            if(j<106){
                double k=sweep(j,-30,130);
                angle(t,490.446-.977*k,2.705+.373*k,112.977+17.155*k,
                    488.639+1.053*k,10.63+5.921*k,145.362);
            }else{
                var m=sample(t-1,0,car);
                double k=sweep(j,105,232);
                angle(t,490.741,10.668+7.332*k,m.z()+14.588-9.701*k,486,
                    16.884+.983*k,m.z()+1.506*k);
            }
        });
        System.out.println("SWANS both "+posts.size()+" posts visible together "+visible+" movement "+farthest);
        check(farthest>4 && posts.size()>=56,"empty platforms");
    }

    @Override protected void record(){
        prepare();
        ride();
        time(11873);
        walk();
    }
    @Override protected void afterClose(TestWorldSave save){}
}
