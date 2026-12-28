package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.ButtonFolk;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import static java.lang.Math.*;

/** All three takes follow the performers' normal work clock. No
 * position, facing, action or animation is assigned to a citizen. */
public final class EighthReelTest extends CrewWalkTest {
    @Override protected int distance(){return 10;}
    @Override protected int fieldOfView(){return 62;}
    private void from(long t,double a,double r,double h,double target,double offset,double y){
        angle(t,86+r*sin(a),h,134+r*cos(a),86+offset*sin(target),y,134+offset*cos(target));
    }
    private void musicians(){
        var fiddler=ButtonFolk.get(ButtonFolk.HOST);
        world.getServer().waitFor(s->{
            double at=fiddler.local(level.getGameTime());
            if(at<.922 || at>.948)return false;
            s.tickRateManager().setFrozen(true);
            return true;
        },308);
        roll("eighth_duet",69,(f,t)->{
            double a=f/68.;
            angle(t,83.83+3.72*a,2.141+.622*sin(PI*a),142.261-.137*sin(PI*a),85.68+.642*a,2.134,145);
        });
    }
    @Override protected void record(){
        time(4830);
        street("tree",2,51,190,218);
        server(()->{
            user().setGameMode(GameType.SPECTATOR);
            from(level.getGameTime(),PI/8,10.43,4.18,0,0,3.88);
        });
        loaded(86,0,134);
        client.waitTicks(72);
        server(()->check(level.getEntitiesOfClass(OathholdCitizen.class,new AABB(73,169,121,99,177,146),
            m->m.buttonMaker()!=null && m.buttonMaker().dancer()>=0).size()==8,"the full company"));
        roll("eighth_sun",123,(i,t)->{
            double a=i/122.,ease=a*a*(3-2*a);
            double face=PI/8-.104+.194*ease;
            from(t,face,10.643-3.312*ease,4.612-2.37*ease,face,2.03+1.64*ease,4.06-1.953*ease);
        });
        time(12670);
        musicians();
        time(13953);
        server(()->from(level.getGameTime(),PI*7/8,7.43,2.66,PI*7/8,3.04,2.21));
        client.waitTicks(12);
        roll("eighth_moon",216,(i,t)->{
            if(i<94){
                double u=i/93.;
                double a=PI*7/8+.122-.207*u;
                from(t,a,7.545+.441*sin(u*PI),2.23+1.232*u,a,3.08,2.303+.22*u);
            }else{
                double u=(i-94.)/121,ease=u*u*(3-2*u);
                double a=PI/8*5-.135+.24*u;
                from(t,a,6.981+3.32*ease,4.725-.982*sin(u*PI),a,2.86-1.623*ease,1.991+2.383*ease);
            }
        });
    }
    @Override protected void afterClose(TestWorldSave save){}
}
