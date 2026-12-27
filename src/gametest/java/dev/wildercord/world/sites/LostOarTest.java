package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import static dev.wildercord.world.sites.oathhold.PaperFleet.current;
import static dev.wildercord.world.sites.oathhold.RiverNames.*;
import static dev.wildercord.world.sites.oathhold.Season.SNOW;

public final class LostOarTest extends ClubRunTest {
    private void folded(){
        client.waitFor(mc->current(mc.player)==null,38);
        server(()->check(current(user())==null && card(user())==0 && user().totalExperience==0,"withdrawal"));
    }

    @Override protected void record(){
        row(-1);
        switchBank(SNOW);
        start(SNOW);
        client.getInput().holdKeyFor(o->o.keyLeft,20);
        folded();
        start(SNOW);
        server(()->user().hurtServer(level,level.damageSources().generic(),1));
        folded();
        client.waitTicks(26);
        var host=world.getServer();
        var race=start(SNOW);
        client.runOnClient(mc->{if(mc.gui.hud.isHidden())mc.gui.hud.toggle();});
        client.waitTicks(20);
        picture("boats_call");
        host.waitFor(s->level.getGameTime()>race.start()+race.cross(1)+19,223);
        picture("boats_turn");
        host.waitFor(s->level.getGameTime()>race.start()+race.cross(5)+17,289);
        picture("boats_return");
        host.waitFor(s->level.getGameTime()>race.start()+race.finish()+1,235);
        picture("boats_no");
        server(()->{
            int bits=card(user()),count=0;
            for(int i=0;i<8;i++)if(race.target(i)==0)count++;
            check(tried(bits,SNOW) && best(bits,SNOW)==count && wins(bits)==0 && user().totalExperience==0,"run aground");
        });
        host.waitFor(s->current(user())==null,88);
        client.runOnClient(mc->{if(!mc.gui.hud.isHidden())mc.gui.hud.toggle();});
        sail(SNOW);
        check(host.computeOnServer(s->user().totalExperience==150 && wins(card(user()))==1),"rematch prize");
        System.out.println("FOLDED withdrawal on foot and on hit, stationary loss, no credit, live rematch win");
    }

    @Override protected void afterClose(TestWorldSave save){}
}
