package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.world.level.GameType;
import static java.lang.Math.*;
import static dev.wildercord.world.sites.oathhold.WingYard.Bench.*;

/** Six single-tick views. The shutter follows the real server and the
 * press is used on the same clock. No spawning a cast for the film. */
public final class WingFilmTest extends MakingWingsTest {
    @Override protected int fieldOfView(){return 56;}
    private void play(WingYard.Bench a,int n){
        approach(a);
        server(()->{
            hit(a,n);
            user().setGameMode(GameType.SPECTATOR);
        });
    }
    @Override protected void record(){
        road();
        time(728);
        view("first",-34.77,2.887,36,-39,5,62);
        roll("brass0",150,(i,t)->{
            double f=i/149.;
            angle(t,-34.837-.311*sin(PI*f),2.837+.601*f,36+21.113*f,-39.324-f*2,4.74,62-f*3.864);
        });
        view("jewel",-38.493,7.771,58,-43,8.441,58);
        roll("brass1",120,(i,t)->{
            double a=(i/119.-.5)*.841;
            angle(t,-43+4.526*cos(a),7.146+1.796*i/119.,58+3.715*sin(a),-43,8.571,58);
        });
        play(SONG,1);
        time(5173);
        view("approach",-126,4.984,115,-164,3.51,115);
        loaded(-171,1,110);
        roll("brass2",170,(i,t)->{
            double f=i/169.;
            angle(t,-128.695-35.589*f,3.848+.837*sin(f*PI),114.823-.427*sin(f*PI),-157-21.534*f,3.722,113.913);
        });
        view("bellows",-179,3.676,116,-181,3.998,112);
        roll("brass3",114,(i,t)->{
            double f=i/113.;
            angle(t,-184.62+6.477*f,3.266+.867*f,117.214+.463*sin(f*PI),-181,3.649,112);
        });
        play(HEAT,2);
        time(11974);
        view("die",-169.194,3.64,116,-171,4.24,110);
        roll("brass4",146,(i,t)->{
            double f=i/145.;
            angle(t,-168.79-3.912*f,4.776-.74*f,116.925-.87*f,-171,4.283,110);
        });
        approach(HAMMER);
        press(38);
        world.getServer().waitFor(s->floorMod(level.getGameTime(),62)<16,85);
        press(42);
        time(13352);
        play(BATH,5);
        roll("brass5",157,(i,t)->{
            double f=i/156.,rise=sin(PI*f);
            angle(t,-145.882-3.514*f,3.838+2.88*rise,114.228+1.44*rise,-148,2.896+2.564*rise,109.33);
        });
        server(()->check(TwinBook.read(user()).made(),"flight"));
    }
    @Override protected void afterClose(TestWorldSave save){}
}
