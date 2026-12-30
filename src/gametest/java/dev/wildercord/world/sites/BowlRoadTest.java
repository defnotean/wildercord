package dev.wildercord.world.sites;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.oathhold.*;
import java.util.HashMap;
import java.util.TreeSet;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.world.sites.oathhold.CrewSeat.*;
import static dev.wildercord.world.sites.oathhold.BreadRun.*;

/** All 411 blocks are continuous, including the crowned bridge and
 * both flights up to the Hall. Observe actual handoffs. Use the
 * conversation keys to pass a separate bowl through the same line. */
public final class BowlRoadTest extends CrewWalkTest {
    private final TreeSet<Integer> passed=new TreeSet<>();
    private final TreeSet<Integer> moved=new TreeSet<>();
    private final HashMap<Integer,Double> min=new HashMap<>(),max=new HashMap<>();
    private final HashMap<Integer,String> detail=new HashMap<>();
    private int xp;
    private boolean passing,photographed;
    private int clear;
    private double nearest=Double.POSITIVE_INFINITY;
    private void besideBakery(OathholdCitizen bearer){
        if(Math.abs(bearer.getX()+114.5)>1.65)return;
        var post=net.minecraft.core.BlockPos.containing(pos(-115,1,-11));
        for(var a:level.getEntitiesOfClass(OathholdCitizen.class,new AABB(post).inflate(1.86),
                c->c.workplace().equals(post))){
            if(a.distanceToSqr(net.minecraft.world.phys.Vec3.atBottomCenterOf(post))>.09)continue;
            // Check body clearance when both are present. A day off
            // must never keep an empty post occupied for this test.
            double dx=Math.abs(a.getX()-bearer.getX()),dz=Math.abs(a.getZ()-bearer.getZ());
            nearest=Math.min(nearest,Math.max(dx,dz));
            check(!a.getBoundingBox().intersects(bearer.getBoundingBox()),"pushing "+a.getName().getString());
            if(dx<.57 && dz>.7){clear++;passing=true;}
        }
    }
    private boolean complete(int first,int last){
        for(int i=first;i<=last;i++)if(!moved.contains(i) || i<last && !passed.contains(i))return false;
        return true;
    }
    private String state(OathholdCitizen c){
        if(c==null)return "not loaded";
        return c.runner().name()+" "+c.position()+" working="+c.onBowlRoad()+" pass="+c.lastExchange();
    }
    @Override protected int distance(){return 11;}
    private void visit(int first,int last){
        long start=world.getServer().computeOnServer(s->level.getGameTime());
        // Count a lap by the bearers' server clock. When a late arrival
        // misses the first change, watch the next one without moving
        // the runners or advancing time. A scheduled beat is not a pass.
        long observed=start;
        var delayed=new HashMap<Integer,Long>();
        for(int j=0;j<140 && observed-start<4L*BowlRoad.HALF+116;j++){
            if(observed-start>=2L*BowlRoad.HALF+104 && complete(first,last))break;
            int tick=Math.floorMod(observed,BowlRoad.HALF);
            client.waitTicks(tick<42?4:12);
            server(()->{
                var runners=new HashMap<Integer,OathholdCitizen>();
                var bounds=new AABB(pos(-171,-4,-94),pos(96,24,118));
                for(var c:level.getEntitiesOfClass(OathholdCitizen.class,bounds,x->x.runner()!=null)){
                    int n=c.runner().number();
                    check(runners.put(n,c)==null,"duplicate "+n);
                    check(c.getName().getString().contains(c.runner().name()),"identity "+n);
                }
                for(int i=first;i<=last;i++){
                    var a=runners.get(i);
                    if(a==null)continue;
                    var r=a.runner();
                    if(i==19)besideBakery(a);
                    double along=(a.getX()-.5-r.from().x())*r.dx()+(a.getZ()-.5-r.from().z())*r.dz();
                    min.merge(i,along,Math::min);
                    max.merge(i,along,Math::max);
                    if(max.get(i)-min.get(i)>r.length()-2.1)moved.add(i);
                    var b=runners.get(i+1);
                    // Pairs on either side also pass at the same tick.
                    // At this stop a must be giving to b, not receiving
                    // from a-1 while b passes to b+1.
                    long at=a.lastExchange();
                    if(b!=null && at>=start && level.getGameTime()-at<24
                            && !r.beat(at).up() && at==b.lastExchange()){
                        if(passed.add(i))System.out.println("BOWL handoff "+i+" "+r.name()+" to "+
                            b.runner().name()+" at "+a.lastExchange()+" distance "+a.distanceTo(b));
                        check(a.distanceTo(b)<1.812,"not a handoff "+i);
                    }
                    var t=level.getGameTime();
                    var beat=r.beat(t);
                    long change=t-(long)beat.local()+BowlRoad.MEET;
                    if(i<last && !beat.up() && change>=start && t>=change+2
                            && beat.local()<BowlRoad.END && (at!=change || b==null || b.lastExchange()!=change)
                            && delayed.getOrDefault(i,-1L)!=change){
                        delayed.put(i,change);
                        System.out.println("BOWL missed change "+i+" at "+change+" check "+t+
                            " from "+state(a)+" to "+state(b)+" sight="+(b!=null && a.hasLineOfSight(b)));
                    }
                    if(beat.local()<44)detail.put(i,"x "+Math.round(a.getX()*10)/10.+
                        " y "+Math.round((a.getY()-169)*10)/10.+" z "+Math.round(a.getZ()*10)/10.+
                        " lane "+min.get(i)+" "+max.get(i)+" working "+a.onBowlRoad()+
                        " last "+a.lastExchange()+" target "+r.beat(t));
                }
            });
            if(passing && !photographed){picture("bakery");photographed=true;}
            observed=world.getServer().computeOnServer(s->level.getGameTime());
        }
        System.out.println("BOWL ticks "+(observed-start)+" delayed "+delayed);
        System.out.println("BOWL "+first+"-"+last+" covered "+moved+" passes "+passed);
        for(int i=first;i<=last;i++)if(!moved.contains(i)||i<last && !passed.contains(i))
            System.out.println("BOWL check "+i+" "+detail.get(i));
    }

    private void speak(int id,String tag){
        var r=BowlRoad.link(id);
        meet(r.name(),tag,c->c.runner()!=null && c.runner().number()==id);
    }
    private void confirm(int from,int done){
        server(()->{
            int n=note(user());
            check(sender(n)==from && count(n)==done,"with visitor "+sender(n)+"/"+count(n));
            check(user().totalExperience==xp+done*18,"credit "+user().totalExperience);
        });
    }
    private void cook(){
        meet("Ansa","kitchen",c->c.crewSeat()!=null && c.crewSeat().id()==1);
        pick(0);
        leave();
        server(()->{
            for(int i=0;i<4;i++){
                int key=FamilySupper.pan(0,i);
                touch(KITCHEN_X-6,1,KITCHEN_Z+(key==3?9:row(key)),Direction.EAST);
            }
            check(FamilySupper.basket(FamilySupper.page(user()))==1,"one portion");
        });
    }

    @Override protected void record(){
        street("bowl",-185,-96,108,137);
        view("east",26,3.25,57,-8,7,54);
        loaded(0,4,54);
        server(()->{
            user().getInventory().clearContent();
            xp=user().totalExperience;
            var path=new CityFootpath(level,169,-184,-95,105,129).from(86,0,99);
            for(var r:BowlRoad.ROW){
                var p=r.post();
                path.steps(p.lx(),p.ly()-1,p.lz());
            }
            System.out.println("BOWL on foot to the Hall "+path.steps(-165,16,-74));
        });
        visit(1,15);
        view("turn",34,2.66,51,31,2.21,54);
        view("bridge",-3.2,6.83,55.6,0,6.13,54);
        view("boats",-24,2.8,34,-26,2.62,18);
        view("west",-96,3.8,-15,-130,4,-11);
        loaded(-130,16,-56);
        view("flour",-112.12,2.98,-14.48,-114.5,2.12,-10);
        visit(13,25);
        System.out.println("BOWL beside baker "+clear+" clear, smallest axis separation "+nearest);
        view("stairs",-132,3.1,-26,-130,11,-43);
        view("plateau",-127,11.23,-40,-130,10.4,-39);
        view("above",-128,19.2,-51,-130,19,-73);
        view("table",-147,18.9,-70,-147,18.56,-73);
        var missing=new TreeSet<Integer>();
        for(int i=1;i<25;i++)if(!passed.contains(i))missing.add(i);
        check(missing.isEmpty() && moved.size()==25,"missing handoffs "+missing+", traversed "+moved);

        view("order",86,3,95,85,4,108);
        loaded(86,9,98);
        cook();
        confirm(0,0);
        view("start",36,3,53,18,3,54);
        speak(6,"heba");
        pick(1);
        picture("her_story");
        leave();
        confirm(0,0);
        speak(6,"ask");
        pick(0);
        picture("take");
        leave();
        confirm(6,0);
        speak(5,"wrong");
        pick(0);
        leave();
        confirm(6,0);
        speak(6,"cancel");
        pick(0);
        leave();
        confirm(0,0);
        speak(6,"spare");
        pick(0);
        leave();
        for(int i=7;i<=10;i++){
            speak(i,"to"+i);
            pick(0);
            picture("reply"+i);
            confirm(0,i-6);
            pick(i==10?2:0);
            if(i==10)picture("bread");
            leave();
            confirm(i==10?0:i,i-6);
        }
        server(()->check(FamilySupper.bread(FamilySupper.page(user()))==1,"bread after four"));
        view("nightfall",-140,19.1,-72,-162,19,-73);
        loaded(-160,16,-73);
        speak(25,"last");
        pick(0);
        picture("back");
        leave();
        confirm(25,4);
        client.runOnClient(mc->mc.player.connection.sendCommand("adventurer supper boats"));
        client.waitTicks(8);
        System.out.println("BOWL four visits, 72 XP, wrong tray, cancellation, a loaf and a late shift for the watch");
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.level!=null && mc.player!=null,240);
            client.waitTicks(87);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                int n=note(user());
                check(sender(n)==25 && count(n)==4 && neighbor(sender(n))==24,"return delivery");
                check(FamilySupper.bread(FamilySupper.page(user()))==1,"loaf on reload");
                check(FolkTalk.book(user()).find("tray/25")>0 && user().totalExperience==xp+72,"experience on reload");
                var box=new AABB(pos(-169,15,-76),pos(-139,20,-67));
                check(level.getEntitiesOfClass(OathholdCitizen.class,box,
                    a->a.runner()!=null && a.runner().number()==25 && a.onBowlRoad()).size()==1,"last on duty");
            });
        }
    }
}
