package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import static java.lang.Math.*;
import static dev.wildercord.world.sites.oathhold.LaneTrip.*;

/** The residents run their own timetable. Catch an actual encounter;
 * make one exposure for every simulation tick including the hand-off. */
public final class LaneReelTest extends FleetWalk {
    @Override protected int delay(boolean first){return first?79:10;}
    @Override protected int distance(){return 7;}
    @Override protected int fieldOfView(){return 58;}
    private long previous;
    private long next(){
        var s=world.getServer();
        s.runOnServer(server->{
            previous=level.getGameTime();
            check(server.tickRateManager().stepGameIfPaused(1),"step");
        });
        s.waitFor(server->level.getGameTime()>previous,15);
        client.waitTicks(1);
        client.waitFor(mc->!mc.level.tickRateManager().runsNormally()
            && !mc.level.tickRateManager().isSteppingForward(),16);
        long stamp=s.computeOnServer(server->level.getGameTime());
        check(stamp==previous+1,"skipped tick");
        return stamp;
    }

    private record Scene(UUID actor,UUID visitor,Lane window,long since,Act pose){}
    private Scene watch(int x,int z,Act want){
        var q=new AABB(x-6,166,z-40,x+6,185,z+41);
        var people=level.getEntitiesOfClass(OathholdCitizen.class,q);
        long now=level.getGameTime();
        for(var a:people){
            var data=a.walkAbout();
            var route=a.errand();
            if(act(data)!=want || route==null || now-begin(data)>(want==Act.CHAT?4:18))continue;
            var lane=route.lane(now);
            if(abs(lane.x()-x)!=5)continue;
            UUID other=null;
            if(want==Act.CHAT){
                if(!seller(data))continue;
                for(var b:people)if(b!=a && act(b.walkAbout())==want && !seller(b.walkAbout())
                    && begin(b.walkAbout())==begin(data) && b.distanceToSqr(a)<9)other=b.getUUID();
                if(other==null)continue;
            }else if(route.phase(now)+128>=BACK-18)continue;
            level.getServer().tickRateManager().setFrozen(true);
            System.out.println("LITTLE STREET "+lane.trade()+" "+a.getName().getString()+" "+want+" at "+now);
            return new Scene(a.getUUID(),other,lane,begin(data),want);
        }
        return null;
    }
    private void angle(Scene shot,long stamp,int frame){
        var m=level.getEntity(shot.actor);
        var w=shot.window;
        int s=w.side();
        check(m instanceof OathholdCitizen a && act(a.walkAbout())==shot.pose,"left frame "+frame);
        Vec3 aim,eye;
        if(shot.pose==Act.CHAT){
            var n=level.getEntity(shot.visitor);
            check(n instanceof OathholdCitizen guest && act(guest.walkAbout())==Act.CHAT,"visitor left "+frame);
            long t=stamp-shot.since;
            var mid=m.position().add(n.position()).scale(.5);
            if(t<CHANGE*TURNS){
                double sweep=sin((frame/254.-.5)*2.17);
                aim=mid.add(0,1.427,0);
                eye=mid.add((3.797+.24*cos(frame*.022))*s,1.452,-s*sweep*.759);
            }else{
                aim=mid.add(0,1.102,0);
                eye=mid.add(2.758*s,1.364,-.231*s);
            }
        }else{
            var a=m.position();
            aim=a.add(0,.882,0);
            eye=a.add((2.852-frame*.005)*s,1.158,(1.623-frame*.006)*-s);
        }
        var v=aim.subtract(eye);
        var p=level.getServer().getPlayerList().getPlayers().getFirst();
        float yaw=(float)toDegrees(atan2(-v.x,v.z));
        float pitch=(float)-toDegrees(atan2(v.y,v.horizontalDistance()));
        p.teleportTo(level,eye.x,eye.y-p.getEyeHeight(),eye.z,Set.of(),yaw,pitch,false);
        p.connection.send(new ClientboundSetTimePacket(stamp,java.util.Map.of()));
    }
    private void shoot(String series,int x,int z,Act what,int frames){
        var host=world.getServer();
        Scene found=null;
        try{
            for(int i=0;i<950 && found==null;i++){
                client.waitTicks(2);
                found=host.computeOnServer(s->watch(x,z,what));
            }
            check(found!=null,"no "+what);
            Scene take=found;
            client.waitTicks(6);
            for(int i=0;i<frames;i++){
                int j=i;
                long stamp=next();
                server(()->angle(take,stamp,j));
                client.waitFor(mc->mc.level.getGameTime()==stamp,30);
                boolean speaking=what==Act.CHAT && stamp-take.since<CHANGE*TURNS;
                client.runOnClient(mc->{
                    if(j==0){
                        mc.gui.hud.getChat().clearMessages(false);
                        mc.gui.toastManager().clear();
                    }
                    if(mc.gui.hud.isHidden()==speaking)mc.gui.hud.toggle();
                });
                client.waitTicks(j==0?5:1);
                client.takeScreenshot(TestScreenshotOptions.of(series+"_"+String.format(Locale.ROOT,"%03d",j))
                    .disableCounterPrefix());
            }
        }finally{
            server(()->level.getServer().tickRateManager().setFrozen(false));
            client.runOnClient(mc->{if(!mc.gui.hud.isHidden())mc.gui.hud.toggle();});
        }
        System.out.println("LITTLE STREET "+series+" completed "+frames);
    }
    private void start(int x,int z){
        time(2478);
        place("dawn"+x,x-49,z-59,x+49,z+59,c->{
            OathholdOuterWards.build(c);
            OathholdPopulation.build(c);
        });
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        view("open",x+.18,3,z-19,x,5,z+2);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,80);
    }
    @Override protected void record(){
        start(-816,-288);
        shoot("atshop",-816,-288,Act.CHAT,296);
        shoot("tavern",-816,-288,Act.SIP,106);
        start(480,-336);
        shoot("pages",480,-336,Act.READ,106);
        start(-816,528);
        shoot("supper",-816,528,Act.BREAK,106);
    }
}
