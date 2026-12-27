package dev.wildercord.world.sites;

import dev.wildercord.aura.world.AuraWorld;
import dev.wildercord.world.sites.oathhold.*;
import java.util.*;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.Petition.*;

/** The production hall and its normal generation clips. Repeat each
 * conversation by its own option number. No story flags supplied. */
public class HighCourtTest extends CrewWalkTest {
    @Override protected int fieldOfView(){return 66;}
    @Override protected int distance(){return 9;}
    private final Map<Integer,Vec3> home=new HashMap<>();
    private final Set<Integer> moving=new HashSet<>();
    private static final AABB HALL=new AABB(-17,180,-178,17,194,-56);
    protected void buildHall(){
        server(()->user().setGameMode(GameType.SPECTATOR));
        street("audience",-64,-208,63,-17);
        time(2412);
        view("charter",0,20.6,-104,0,29,-156);
        loaded(0,17,-110);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,185);
    }
    private void census(){
        var people=level.getEntitiesOfClass(OathholdCitizen.class,HALL,c->c.atCourt()!=null);
        var seen=new HashSet<Integer>();
        for(var actor:people){
            var guest=actor.atCourt();
            check(seen.add(guest.id()) && actor.procession()==guest,"duplicate "+guest.name());
            check(actor.getName().getString().equals(guest.name()),"name "+guest.name());
            check(actor.isAlive() && actor.getHealth()==actor.getMaxHealth() && Math.abs(actor.getY()-186)<.08,
                "danger "+guest.name()+" "+actor.position());
            var initial=home.putIfAbsent(guest.id(),actor.position());
            if(initial!=null && initial.distanceToSqr(actor.position())>.27)moving.add(guest.id());
        }
        check(seen.size()==30,"court "+seen);
    }
    private void walk(){
        server(()->{
            census();
            for(var q:Petition.ALL)check(at(AudienceHall.desk(q),17,q.z).is(Blocks.GILDED_BLACKSTONE),"desk "+q);
            for(int z=-53;z>=-109;z--)for(int x=-4;x<=4;x++)for(int y=17;y<=19;y++)
                check(at(x,y,z).isAir(),"aisle "+x+" "+y+" "+z);
        });
        view("tables",0,18.68,-113,1,20.71,-161);
        for(int n=0;n<AudienceHall.TABLES;n++){
            int i=n;
            int x=AudienceHall.tableX(n),z=AudienceHall.tableZ(n),s=Integer.signum(x);
            server(()->{
                check(at(x,17,z).is(Blocks.GILDED_BLACKSTONE),"desk "+i);
                for(int k:new int[]{-2,2})for(int y=18;y<=21;y++)
                    check(at(x,y,z+k).is(Blocks.DARK_OAK_FENCE),"frame "+i);
            });
            view("desk_"+n,s*1.5,21.15,z+4.3,x,20.02,z);
            if(n==0){
                view("counter",s*3.81,19.45,z,x,19.91,z);
                view("book",s*6.23,19.28,z+2.81*s,x,18.43,z+1.43*s);
                view("letters",s*6.53,19.04,z+2.36*s,x,18.5,z+2.94*s);
            }
        }
        view("couriers",1,19,-127,-9,18.55,-120);
        view("wax",5,18.67,-115,10,18.57,-112);
        view("scribe",-7,18.58,-126.6,-10,18.19,-124);
        server(this::census);
        view("hearing",1,19.8,-145,0,23,-99);
        view("clerk",-5,18.84,-134.41,-9,18.45,-136);
        view("aisle",0,18.65,-156,0,25,-190);
        view("marshal",2,25,-178,0,32,-194);
        view("return",0,18.71,-110,0,20.25,-77);
        server(this::census);
        view("approach",0,18.65,-46,0,25,-89);
        view("stairs",1.7,20.6,-53.1,0,20.8,-81);
        view("flags",0,18.59,-56,0,20.11,-82);
        view("panorama",2,29,-45,0,19,-74);
        view("panels",-2,18.7,-59.8,-9,19.62,-63.21);
        view("kiln",-5.1,18.74,-63,-10,19.261,-63);
        view("pass",3.59,19.31,-61.96,10,19.65,-63);
        view("quarry",-2.44,19.42,-72.75,-10,19.23,-75);
        view("falls",3.37,18.72,-73.65,10,19.17,-75);
        view("door",0,18.81,-82.54,0,21.7,-98);
        view("welcome",2,18.87,-89,5,18.3,-92);
        server(this::census);
        view("inside",0,19.13,-92,0,22,-112);
        view("roots",-5,18.95,-97.85,-12,19.37,-99);
        view("dial",5,18.7,-98.08,12,19.35,-99);
        view("sky",-5,19.6,-107,-12,19.17,-107);
        view("choir",6,18.67,-107,12,19.48,-107);
        for(int i=0;i<4 && moving.size()<30;i++){client.waitTicks(61);server(this::census);}
        check(moving.size()==30,"only these moved "+moving);
        System.out.println("HEARINGS all 30 walked safely past eight desks and twelve table ends");
    }
    protected void talk(int id,String tag){
        meet(CourtGuest.get(id).name(),tag,c->c.atCourt()==CourtGuest.get(id));
    }
    protected void listen(Petition p,boolean drill){
        String t=p.road.slot+"_";
        talk(p.number(false),t+"first");
        pick(0);picture(t+"ask");leave();
        server(()->{
            var b=CourtRoll.of(user());
            check(b.heard(p,false) && !b.both(p) && !b.offered(p),"too early "+p);
        });
        talk(p.number(true),t+"second");
        pick(0);picture(t+"answer");
        pick(0);picture(t+"compare");
        pick(drill?0:1);picture(t+"first_choice");
        server(()->check(CourtRoll.of(user()).offered(p) && CourtRoll.of(user()).drill(p)!=drill,"first choice "+p));
        pick(0);pick(drill?1:0);picture(t+"reconsider");leave();
        client.waitFor(mc->CourtRoll.of(mc.player).offered(p) && CourtRoll.of(mc.player).drill(p)==drill,84);
        server(()->check(!CourtRoll.of(user()).delivered(p) && CourtRoll.of(user()).count()==0,"not signed yet"));
    }

    @Override protected void record(){
        buildHall();
        walk();
        talk(17,"usher");pick(0);picture("guide");leave();
        listen(KILN,true);
        view("promise",-3.8,19,-63,-10,19.21,-63);
        listen(FALLS,false);
        view("blue",3.1,18.73,-75,10,19.5,-75);
        view("tables_again",0,18.83,-107,0,21,-129);
        talk(19,"before");pick(0);picture("directions");leave();
        server(()->check(user().getInventory().countItem(AuraWorld.AURA_SHARD)==0,"advance payment"));
        time(14311);
        view("after_dark",0,19.7,-57,0,20.45,-85);
        view("light",-4.6,18.82,-63,-10,19.08,-63);
        view("midnight",0,19.2,-94,0,22,-127);
        view("waxlight",2.21,20.08,-137.74,9,19.94,-142);
        view("night",0,20,-114,0,26,-173);
        server(this::census);
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && CourtRoll.of(mc.player).offered(FALLS),310);
            client.waitTicks(61);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                census();
                var b=CourtRoll.of(user());
                check(b.drill(KILN) && b.both(KILN) && b.both(FALLS) && !b.drill(FALLS) && b.count()==0,"reload");
            });
        }
    }
}
