package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import dev.wildercord.world.sites.oathhold.LaneTrip.Act;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import java.util.*;
import static java.lang.Math.*;
import static dev.wildercord.world.sites.oathhold.LaneTrip.*;

/** Follow normal goals in occupied districts. Only the camera moves by
 * command. Both sides of a transaction must turn up under their own power. */
public final class NeighbourWalkTest extends FleetWalk {
    @Override protected int delay(boolean first){return first?83:8;}
    @Override protected int distance(){return 7;}
    private record Shot(String title,double x,double y,double z,int sign,boolean talking){}
    private record Log(UUID id,LaneTrip trip){}
    private final Set<UUID> seen=new HashSet<>(),sat=new HashSet<>(),met=new HashSet<>(),back=new HashSet<>();
    private final Set<Long> conversations=new HashSet<>();
    private final Set<String> taken=new HashSet<>();
    private final Map<UUID,Set<Act>> actions=new HashMap<>();
    private final Set<Act> coverage=EnumSet.noneOf(Act.class);
    private final List<OathholdCitizen> crowd=new ArrayList<>();
    private Log saved;

    private Shot sample(long tick,int x,int z,int ward){
        Shot frame=null;
        crowd.replaceAll(m->level.getEntity(m.getUUID()) instanceof OathholdCitizen actual?actual:m);
        for(var m:crowd){
            if(m.isRemoved())continue;
            var id=m.getUUID();
            var route=m.errand();
            var lane=route.lane(tick);
            long data=m.walkAbout();
            var action=act(data);
            var home=m.workplace();
            var desk=route.marker(home,tick);
            var me=m.position();
            double dist=me.distanceToSqr(net.minecraft.world.phys.Vec3.atBottomCenterOf(home));
            if(dist>36)seen.add(id);
            if(seen.contains(id) && dist<1.08 && action==Act.REST)back.add(id);
            coverage.add(action);
            actions.computeIfAbsent(id,k->EnumSet.noneOf(Act.class)).add(action);
            int age=(int)(tick-begin(data));

            if(action.seated()){
                var stool=route.spot(home,lane,1,-3);
                check(abs(me.y-stool.getY()-.5)<.23 && abs(me.x-stool.getX()-.5)<.64 &&
                    abs(me.z-stool.getZ()-.5)<.6,"seat "+me+" "+stool);
                if(sat.add(id))System.out.println("NEIGHBOUR "+m.getName().getString()+" sat on "+stool+" "+action);
            }
            if(action==Act.CHAT){
                if(age>4 && age<CHANGE*TURNS+37){
                    var match=crowd.stream().filter(mate->mate!=m && act(mate.walkAbout())==Act.CHAT
                        && begin(mate.walkAbout())==begin(data) && mate.errand().lane(tick).equals(lane)).findFirst();
                    check(match.isPresent(),"missing other speaker "+m.getName().getString());
                    var guest=match.get();
                    check(m.distanceToSqr(guest)<8.7 && m.distanceToSqr(desk.getX()+.5,desk.getY(),desk.getZ()+.5)<5,"lost the desk");
                    check(seller(guest.walkAbout())!=seller(data),"two buyers");
                    met.add(id);
                    if(conversations.add((begin(data)<<32)^desk.asLong())){
                        System.out.println("NEIGHBOUR "+m.getName().getString()+" met "+guest.getName().getString()+" at "+lane.trade());
                    }
                }
            }
            if(frame!=null || action==Act.REST || age<12 || action==Act.RISE || abs(me.x-x)>4.48 || abs(me.z-z)>69)continue;
            boolean talks=action==Act.CHAT && age<CHANGE*TURNS;
            String name=action.name().toLowerCase(Locale.ROOT);
            if(talks){
                if(age%CHANGE>36)continue;
                name+=age/CHANGE;
            }else if(action==Act.CHAT){
                if(age<CHANGE*TURNS+6 || age>CHANGE*TURNS+19)continue;
                name="handoff";
            }else if(action.seated()){
                name+=age<39?"_rest":age<60?"_look":"_up";
            }
            if(!taken.add(ward+"-"+name))continue;
            boolean pair=action==Act.CHAT;
            frame=new Shot(name,me.x-.5,me.y-169,pair?lane.z():me.z-.5,lane.side(),talks);
        }
        return frame;
    }

    private void shoot(Shot p){
        boolean trade=p.title.equals("handoff");
        double range=p.talking?4.34:trade?3.217:3.154,aim=p.talking?1.46:trade?1.113:.984;
        if(p.talking)client.runOnClient(mc->{
            mc.gui.hud.getChat().clearMessages(false);
            if(mc.gui.hud.isHidden())mc.gui.hud.toggle();
        });
        view(p.title,p.x+p.sign*range,p.y+1.397,p.z-p.sign*(p.talking?.53:trade?.127:1.477),p.x,p.y+aim,p.z);
        if(p.talking)client.runOnClient(mc->{if(!mc.gui.hud.isHidden())mc.gui.hud.toggle();});
    }

    private void district(int ward,int x,int z,int ahead){
        time(2531);
        int z0=z-36+min(0,ahead*48),z1=z+36+max(0,ahead*48);
        place("neighbors"+ward,x-50,z0,x+50,z1,c->{
            OathholdOuterWards.build(c);
            OathholdPopulation.build(c);
        });
        server(()->{
            OathholdLaw.registerCityNow(level,0,169,0);
        });
        view("far",x,11,z-ahead*26,x,9,z+ahead*34);
        // Moving the camera into the fixture can rehydrate its chunks.
        // Keep only the houses that have both home posts in this sample.
        server(()->{
            crowd.clear();
            var q=new AABB(x-50,165,z0-19,x+51,190,z1+19);
            for(var m:level.getEntitiesOfClass(OathholdCitizen.class,q)){
                var job=m.errand();
                if(job!=null && abs(job.shops().getFirst().x()-x)==5 &&
                    (Lane.center(job.z())==z || Lane.center(job.z())==z+ahead*48))crowd.add(m);
            }
            check((crowd.size()==6||crowd.size()==8),"residents "+crowd.size());
            System.out.println("NEIGHBOUR "+ward+" at "+x+","+z+" people "+crowd.size());
            saved=new Log(crowd.getFirst().getUUID(),crowd.getFirst().errand());
        });
        var host=world.getServer();
        long start=host.computeOnServer(s->level.getGameTime());
        long t=0;
        int next=84,index=0;
        while(t<1552){
            long now=host.computeOnServer(s->level.getGameTime());
            t=now-start;
            Shot shot=host.computeOnServer(s->sample(level.getGameTime(),x,z,ward));
            if(shot!=null)shoot(shot);
            else client.waitTicks(5);
            if(t>=next){
                if(index==6)time(12317);
                view("walk"+index,x+.41,2.629,z-ahead*21,x,4.9,z+ahead*4);
                view("back"+index,x-.34,3,z+ahead*26,x,4.2,z-ahead*6);
                next+=182;index++;
            }
        }
        server(()->{
            for(var m:crowd){
                var id=m.getUUID();
                var trip=m.errand();
                System.out.println("NEIGHBOUR route "+trip.x()+" "+trip.z()+" "+m.archetype()+" "+actions.get(id)+
                    " returned "+back.contains(id)+" now "+m.blockPosition()+" age "+m.tickCount+" active "+(!m.isRemoved()));
            }
            System.out.println("NEIGHBOUR cumulative "+seen.size()+" out "+met.size()+" speakers "+sat.size()+" sat "+back.size()+" returned "+coverage);
        });
    }

    @Override protected void record(){
        district(0,-816,-264,-1);
        district(1,480,-312,-1);
        district(2,-816,504,1);
        district(3,336,696,1);
        check(seen.size()>=22 && met.size()>=12 && sat.size()>=6 && back.size()>=13,"journeys");
        check(coverage.containsAll(EnumSet.of(Act.READ,Act.LOAF,Act.WATER,Act.LIGHT,Act.SIP,Act.BREAK,
             Act.CHAT,Act.PARCEL,Act.COUNTER,Act.BROWSE)),"missing work "+coverage);
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var reopened=save.open()){
            client.waitTicks(42);
            reopened.getServer().runOnServer(server->{
                var m=server.overworld().getEntity(saved.id);
                check(m instanceof OathholdCitizen c && saved.trip.equals(c.errand()),"home on reopening "+saved);
                System.out.println("NEIGHBOUR home and role survived");
            });
        }
    }
}
