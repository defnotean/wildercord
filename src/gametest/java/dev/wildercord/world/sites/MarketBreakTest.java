package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import net.minecraft.world.phys.AABB;
import java.util.List;

import static dev.wildercord.world.sites.oathhold.FairDay.*;
import static dev.wildercord.world.sites.oathhold.LaneTrip.*;

/** Advance shop hours, never the shopkeepers. Both halves of the
 * conversation have to run on real actors who have walked up from
 * opposite counters. Then interrupt one conversation as a player. */
public class MarketBreakTest extends FairWalk {
    private List<OathholdCitizen> pair(int side){
        return level.getEntitiesOfClass(OathholdCitizen.class,
            new AABB(pos(x-13,0,z-14),pos(x+13,6,z+14)),c->{
                var q=c.workplace();
                return Math.abs(q.getX()-x)==4 && q.getZ()==z+6*side && q.getY()==171;
            });
    }
    private String details(int side){
        return pair(side).stream().map(c->c.getName().getString()+" "+c.position()+" "+
            act(c.walkAbout())+" @ "+c.workplace()).toList().toString();
    }
    private boolean atDesk(int side){
        var two=pair(side);
        return two.size()==2 && two.stream().allMatch(c->c.walkAbout()==0 &&
            c.position().distanceToSqr(net.minecraft.world.phys.Vec3.atBottomCenterOf(c.workplace()))<.39);
    }
    private boolean speaking(int side){
        var two=pair(side);
        if(two.size()!=2 || two.get(0).distanceToSqr(two.get(1))>8.65)return false;
        long a=two.get(0).walkAbout(),b=two.get(1).walkAbout();
        return act(a)==Act.CHAT && act(b)==Act.CHAT && storyId(a)==3 && storyId(b)==3
            && begin(a)==begin(b) && seller(a)!=seller(b);
    }
    private void waitFor(int side,boolean talk){
        for(int i=0;i<58;i++){
            if(world.getServer().computeOnServer(s->talk?speaking(side):atDesk(side)))return;
            client.waitTicks(5);
        }
        server(()->check(false,"Pair "+side+" conversation="+talk+" "+details(side)));
    }
    private void observe(FairDay fair,int side,boolean interrupt){
        int hour=(side>0?4900:7650)+OathholdOrigin.hash(x,171,z)*5;
        time(hour);
        waitFor(side,true);
        System.out.println("BREAK "+fair+" "+world.getServer().computeOnServer(s->details(side)));
        client.runOnClient(mc->{
            if(mc.gui.hud.isHidden())mc.gui.hud.toggle();
            mc.gui.hud.getChat().clearMessages(false);
        });
        double step=fair==ORCHARD && side<0?11:fair==STACKS?9:fair==KETTLE?7:8;
        boolean inside=(fair==SHELL || fair==BELL) && side>0;
        shot(side>0?"south":"north",.22,3.73,(step+(inside?-3.46:4.22))*side,0,3.412,step*side);
        client.waitTicks(49);
        picture(fair.name().toLowerCase(java.util.Locale.ROOT)+(side>0?"_reply":"_watch"));
        client.runOnClient(mc->{if(!mc.gui.hud.isHidden())mc.gui.hud.toggle();});
        if(interrupt){
            meet("Min","late_customer");
            server(()->check(pair(side).stream().noneMatch(c->act(c.walkAbout())==Act.CHAT),"kept talking"));
            leave();
        }
        time(2350);
        waitFor(side,false);
    }
    @Override protected void record(){
        for(var fair:new FairDay[]{SHELL,BELL,KETTLE,STACKS,ORCHARD}){
            square(fair);
            waitFor(1,false);
            observe(fair,1,fair==SHELL);
            if(fair==ORCHARD || fair==BELL)observe(fair,-1,false);
        }
    }
}
