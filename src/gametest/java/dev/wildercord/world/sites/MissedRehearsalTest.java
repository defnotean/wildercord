package dev.wildercord.world.sites;

import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.world.sites.oathhold.SillFolk;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.world.level.GameType;
import static dev.wildercord.world.sites.oathhold.StreetPerformance.*;

/** Accept another day. Esme has to reach the arranged meeting point.
 * Only a real wait leaves a debt. A later apology can secure a new date. */
public final class MissedRehearsalTest extends AStitchedSleeveTest {
    private void visit(String tag){
        meet("Esme Tal",tag,a->a.atSill()==SillFolk.get(12));
        pick(0);
    }
    @Override protected void record(){
        super.record();
        view("neighbours",-142.328,2.62,160.202,-139.098,2.37,159.388);
        server(()->user().setGameMode(GameType.SURVIVAL));
        time(80512);
        world.getServer().waitFor(s->step(level)==2,433);
        client.waitTicks(84);
        visit("tomorrow");pick(1);picture("arranged");leave();
        server(()->check(step(level)==3,"meeting "+details(level)));
        view("keep_watch",-151.76,2.81,160.287,-141.5,2.65,159.5);
        time(104922);
        world.getServer().waitFor(s->keptWaiting(level),435);
        client.waitTicks(71);
        picture("on_her_own");
        server(()->check(Life.history(cast(level,12)).last(user().getUUID(),LifeHistory.Event.FORGOT)==null,"still waiting"));
        time(107430);
        world.getServer().waitFor(s->step(level)==12,214);
        server(()->{
            check(Life.history(cast(level,12)).last(user().getUUID(),LifeHistory.Event.FORGOT)!=null,"empty window");
            System.out.println("MISSING after wait "+details(level));
        });
        visit("next_time");picture("we_waited");pick(0);picture("try_again");leave();
        server(()->check(step(level)==3,"not rescheduled "+details(level)));
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var restored=save.open()){
            var s=restored.getServer();
            s.runOnServer(v->level=v.overworld());
            s.waitFor(v->cast(level,12)!=null,528);
            s.runOnServer(v->{
                var host=cast(level,12);
                check(step(level)==3 && people[2].equals(host.getUUID()),"lost date "+details(level));
                for(var e:new LifeHistory.Event[]{LifeHistory.Event.APOLOGY,LifeHistory.Event.FORGOT,LifeHistory.Event.PROMISE})
                    check(Life.history(host).last(user().getUUID(),e)!=null,"no memory "+e);
                System.out.println("MISSING new appointment "+details(level));
            });
        }
    }
}
