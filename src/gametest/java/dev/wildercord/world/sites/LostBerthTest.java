package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import net.minecraft.world.effect.MobEffects;
import static dev.wildercord.world.sites.oathhold.RainLog.*;
import static dev.wildercord.world.sites.oathhold.FirstRain.*;

/** Set out on a map whose destination predates the garden. Nothing
 * exists under the far mooring. The rider must make it home without
 * a forced dismount and without any credit for a missed landing. */
public final class LostBerthTest extends FirstRainJourneyTest {
    @Override protected boolean testing(){return false;}
    @Override protected void landing(){}
    @Override protected void adventure(){
        charts();
        prep();
        server(()->{story=pages(user());xp=user().totalExperience;});
        board(false);
        client.waitFor(mc->mc.player.getVehicle() instanceof Rainfish f && f.inbound(),770);
        server(()->{
            var fish=mount();
            check(!fish.courseOpen() && fish.progress()>RainCourse.LENGTH-38,"turned too soon "+fish.progress());
            check(pages(user())==story,"points on a missing landing");
        });
        picture("turn");
        client.waitFor(mc->mc.player.getVehicle()==null,707);
        server(()->{
            var p=user();
            check(p.position().distanceTo(RainCourse.course(CITY,0,0))<4.52,"missed deck "+p.position());
            check(p.hasEffect(MobEffects.SLOW_FALLING) && p.isAlive(),"unsafe landing");
            check(pages(p)==story && (story&LANDED)==0 && p.totalExperience==xp,"spoiled the log");
            System.out.println("LOST BERTH turned back to "+p.position()+" and left the log at "+story);
        });
    }
}
