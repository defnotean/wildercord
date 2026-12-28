package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.MarketHand.Role.*;
import static java.lang.Math.*;

/** Full working market. Let the real AI perform every step.
 * Only the eye moves between shots. */
public final class MorningMarketTest extends CrewWalkTest {
    @Override protected int fieldOfView(){return 71;}
    @Override protected int distance(){return 10;}
    @Override protected int delay(boolean first){return first?43:7;}
    private final HashMap<Integer,Vec3> start=new HashMap<>();
    private final HashMap<Integer,UUID> people=new HashMap<>();
    private final HashSet<Integer> moved=new HashSet<>(),spoke=new HashSet<>();
    private void watch(){
        var box=new AABB(pos(644,0,-286),pos(780,17,-222));
        var staff=level.getEntitiesOfClass(OathholdCitizen.class,box,a->a.atMarket()!=null);
        check(staff.size()==66,"hall "+staff.size());
        for(var a:staff){
            var f=a.atMarket();
            int id=f.id();
            var old=start.putIfAbsent(id,a.position());
            var person=people.putIfAbsent(id,a.getUUID());
            check(person==null || person.equals(a.getUUID()),"second resident in "+f);
            check(f.name().equals(a.getName().getString()),"name "+f+" "+a.getName().getString());
            if(old!=null && old.distanceTo(a.position())>(f.buyer()?2:.52))moved.add(id);
            if(f.call(level.getGameTime())>.52 && a.lighting())spoke.add(id);
        }
    }
    private void call(){
        var f=MarketHand.by(0,SELLER);
        world.getServer().waitFor(s->f.local(level.getGameTime())*f.period()<15,516);
        var visitors=new HashSet<MarketHand.Role>();
        roll("bids",349,(j,t)->{
            for(var part:new MarketHand.Role[]{SELLER,WEST,EAST,SCALES}){
                var hand=f.peer(part);
                if(hand.call(t)>.78 && level.getEntity(people.get(hand.id())) instanceof OathholdCitizen a && a.lighting())
                    visitors.add(part);
            }
            if(j<106){
                double a=j/106.;
                angle(t,644+9*a,2.771+.557*a,-254.77-.413*a,657.39,3.272,-260);
            }else if(j<165){
                double a=(j-106)/59.;
                angle(t,658.211-1.58*a,2.464+.337*a,-264.021,657,2.323,-266.332);
            }else if(j<290){
                double a=(j-165)/125.;
                angle(t,652.221+9.704*a,2.966+.718*sin(PI*a),-257.051+2.416*sin(PI*a),657,2.789,-259.758);
            }else{
                double a=(j-290)/59.;
                angle(t,656.43+.86*a,2.749+.393*a,-257.041-.526*a,657,2.584,-260.923);
            }
        });
        check(visitors.size()==4,"on duty "+visitors);
    }
    @Override protected void record(){
        street("bidders",586,-326,804,-175,true);
        time(3390);
        view("atrium",710,5,-244,710,7,-255);
        loaded(712,0,-254);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,97);
        client.waitTicks(98);
        server(this::watch);
        view("mist",703,2.67,-254,758,3.874,-254);
        for(int j=0;j<12;j++){
            var f=MarketHand.by(j,SCALES);
            int x=f.centre(),s=f.side();
            view("lot_"+(j+1),x-s*1.209,3.37,-254-s*2.912,x+.279,4.621,-254+s*7.534);
        }
        view("gallery",669,13.606,-271.297,684,13.816,-270.183);
        view("portrait",675,2.832,-254,691,3.24,-260);
        view("marlin",689,4.27,-253.319,712,9.341,-254);
        view("crowd",714,7,-242.14,731,2.658,-254);
        view("aisle",713.12,2.69,-252.482,661,3.683,-255);
        // Match PostRoadTest.walk at the west entrance.
        view("entrance",636,2.62,-255,684,4.21,-251);
        view("floor",645.36,2.62,-255,677,4,-253);
        view("near",650.822,2.741,-255.674,657,3.451,-261);
        view("seller",658.321,2.621,-264,657,2.324,-266.34);
        view("sign",649.171,3.292,-256.83,653.173,4.915,-258.327);
        view("cloth",653.128,2.931,-257.032,653.3,2.718,-260);
        boolean hidden=client.computeOnClient(mc->mc.gui.hud.isHidden());
        if(hidden)client.runOnClient(mc->{mc.gui.hud.getChat().clearMessages(false);mc.gui.hud.toggle();});
        try{
            world.getServer().waitFor(s->MarketHand.by(0,WEST).call(level.getGameTime())>.76,503);
            view("raise",652.721,2.752,-257.51,656.772,2.856,-259.388);
            world.getServer().waitFor(s->MarketHand.by(0,EAST).call(level.getGameTime())>.76,141);
            view("answer",660.562,2.946,-257.796,657.516,2.791,-259.422);
        }finally{if(hidden)client.runOnClient(mc->mc.gui.hud.toggle());}
        client.runOnClient(mc->mc.options.fov().set(54));
        call();
        view("above",712,17,-255,660,3,-254);
        time(17422);
        view("late",648,3.287,-255,713,5.107,-255);
        view("lanterns",653,2.753,-250.91,657,4.7,-261.552);
        view("supper",731.33,2.67,-254,741.812,3,-247);
        view("east",775,2.7,-253.33,741.369,4,-255);
        view("rest",712,4,-253,688,3,-258);
        for(int i=0;i<40;i++){
            server(this::watch);
            client.waitTicks(14);
        }
        server(()->{
            System.out.println("MORNING MARKET "+moved.size()+" walking "+spoke.size()+" calling");
            for(var f:MarketHand.ALL){
                var a=(OathholdCitizen)level.getEntity(people.get(f.id()));
                check(moved.contains(f.id()) && spoke.contains(f.id()),"at "+a.position()+" need "+f+
                    " walking "+moved.contains(f.id())+" call "+spoke.contains(f.id()));
            }
        });
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && mc.level!=null,381);
            client.waitTicks(81);
            again.getServer().runOnServer(s->{level=s.overworld();watch();});
        }
    }
}
