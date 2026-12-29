package dev.wildercord.world.sites;

import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.world.sites.oathhold.SillFolk;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.world.level.GameType;
import static dev.wildercord.world.sites.oathhold.StreetPerformance.*;

/** The actor has the initiative. The player only listens. */
public class UnaskedTest extends AStitchedSleeveTest {
    protected boolean lie(){return false;}
    @Override protected void record(){
        openStreet();
        world.getServer().waitFor(s->turn(level)>=5,507);
        client.waitTicks(13);
        picture("overheard");
        server(()->check(Life.history(user()).last(people[1],LifeHistory.Event.CONFIDENCE)!=null,"didn't hear"));
        if(lie()){
            meet("Hua Pei","private",a->a.atSill()==SillFolk.get(11));
            pick(3);pick(1);pick(2);picture("basket");
            server(()->{
                check(Life.history(user()).last(people[1],LifeHistory.Event.LIED)!=null,"no lie");
                check(Life.history(cast(level,11)).last(user().getUUID(),LifeHistory.Event.LIED)==null,"knew too soon");
            });
            leave();
        }else{
            world.getServer().waitFor(s->turn(level)>=12,756);
            check(client.computeOnClient(mc->mc.gui.screen()==null),"forced into a choice");
            server(()->user().setGameMode(GameType.SPECTATOR));
        }
        time(25691);
        if(!lie()){
            view("morning",-139.912,2.64,159.62,-139.12,2.41,156.136);
            world.getServer().waitFor(s->state(level).cover()==1,499);
            picture("without_me");
        }
        view("travelling",-164.52,2.615,146.01,-161.825,2.16,144.622);
        time(76113);
        world.getServer().waitFor(s->outcome(level,lie()),206);
        client.waitTicks(66);
        server(()->{
            for(int i=1;i<=2;i++){
                var a=cast(level,10+i);
                var caught=Life.history(a).last(user().getUUID(),LifeHistory.Event.LIED);
                check((caught!=null)==lie(),"different knowledge "+caught);
                if(lie())check(Life.toward(a,user().getUUID()).resentment()>0,"blind trust");
            }
            check(Life.history(cast(level,10)).last(user().getUUID(),LifeHistory.Event.LIED)==null,"unearned rumour");
            System.out.println("COTTON on return "+state(level));
        });
        view("visit",-139.837,2.67,159.411,-139,2.437,156.003);
        meet("Hua Pei","returned",a->a.atSill()==SillFolk.get(11));
        pick(3);picture("after");
        if(lie()){
            pick(0);picture("give_it_time");
            server(()->check(Life.history(cast(level,11)).last(user().getUUID(),LifeHistory.Event.APOLOGY)!=null,"no apology"));
        }
        leave();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var restored=save.open()){
            var s=restored.getServer();
            s.runOnServer(v->level=v.overworld());
            s.waitFor(v->cast(level,11)!=null && cast(level,12)!=null,528);
            s.runOnServer(v->{
                check(outcome(level,lie()),"story rolled back");
                var hua=cast(level,11);
                check(people[1].equals(hua.getUUID()),"name changed");
                var sorry=Life.history(hua).last(user().getUUID(),LifeHistory.Event.APOLOGY);
                check((sorry!=null)==lie(),"apology on return");
                System.out.println("COTTON rest "+Life.toward(hua,user().getUUID())+" "+state(level));
            });
        }
    }
}
