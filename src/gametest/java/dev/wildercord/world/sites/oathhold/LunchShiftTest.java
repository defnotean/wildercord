package dev.wildercord.world.sites.oathhold;

import dev.wildercord.client.ConversationScreen;
import dev.wildercord.folk.Life;
import dev.wildercord.world.sites.CrewWalkTest;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.CityHours.Task.*;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import static dev.wildercord.world.sites.oathhold.TwoLoaves.loaves;

/** Healthy workers on three independent clocks. A sweeper and two
 * clothiers share a real smoker. The free visitor offers to mind the
 * counter, the two customers queue and the visitor gets a later lunch.
 * After setup only the camera moves by command. */
public final class LunchShiftTest extends CrewWalkTest {
    private final OathholdCitizen[] crew=new OathholdCitizen[3];
    private final int[] bread=new int[3],bought=new int[3],eaten=new int[3],prior=new int[3];
    private Vec3 counter;
    private int waiting,covered;
    private boolean duplicate,wrongPlace,absent;
    @Override protected int distance(){return 6;}
    @Override protected int fieldOfView(){return 63;}
    @Override protected int delay(boolean first){return first?46:7;}

    private void spawn(int i,int x,int z,int shift,Archetype role){
        var post=BlockPos.containing(pos(x,1,z));
        var home=CivicRoads.find(x,1,z,role);
        check(home!=null && !home.lease(),"unmapped post");
        var target=BlockPos.containing(counter);
        // The visitor's regular approach is on the other side of
        // the same working smoker. The other two queue on the east.
        check(CivicRoads.at(home.origin(post),home.dinner.end()).equals(i==1?target.west(2):target),"different cook");
        var m=OathholdContent.CITIZEN.create(level,EntitySpawnReason.STRUCTURE);
        m.setUUID(new UUID(home.post,shift));
        m.configure(role,x,1,z,post,5);
        m.snapTo(post.getX()+.5,post.getY(),post.getZ()+.5,0,0);
        m.finalizeSpawn(level,level.getCurrentDifficultyAt(post),EntitySpawnReason.STRUCTURE,null);
        check(m.ordinary(),"protected shift "+x+" "+z+" "+m.neighbourName());
        check(level.addFreshEntity(m),"could not add "+m.neighbourName());
        check(loaves(m.getInventory())==0 && m.getHealth()==m.getMaxHealth(),"arrived hungry and well");
        crew[i]=m;prior[i]=m.day().hunger();
        System.out.println("LUNCH "+PostNews.fullName(m)+" "+m.getUUID()+" "+home.dinner.last()+" steps to "+counter);
    }
    private String report(OathholdCitizen m){
        var day=m.day();
        return m.neighbourName()+" "+m.position()+" "+m.activity()+" goal "+day.goal()+" road "+day.road()+
            " step "+day.feet.index()+" hungry "+day.hunger()+" cover "+(day.relief!=null)+" queue "+day.queue.waiting();
    }
    private void until(String label,int limit,BooleanSupplier ready){
        for(int t=0;t<limit;t+=4){
            if(world.getServer().computeOnServer(s->ready.getAsBoolean()))return;
            client.waitTicks(4);
        }
        server(()->check(ready.getAsBoolean(),label+" "+report(crew[0])+" / "+report(crew[1])+" / "+report(crew[2])));
    }
    private void observe(){
        int holders=0,at=0;
        for(int i=0;i<crew.length;i++){
            var person=crew[i];
            var day=person.day();
            if(day.queue.serving())holders++;
            if(day.queue.waiting())waiting++;
            double r=(i==1?counter.add(-2,0,0):counter).distanceToSqr(person.position());
            if(r<.35)at++;
            int count=loaves(person.getInventory());
            if(count!=bread[i]){
                if(r>=.35 || !LunchCover.open(day))wrongPlace=true;
                if(count>bread[i]){
                    bought[i]++;
                    if(!day.queue.serving())wrongPlace=true;
                }else{
                    eaten[i]++;
                    if(day.hunger()>=prior[i])wrongPlace=true;
                }
                bread[i]=count;
                System.out.println("LUNCH bread "+count+" t "+level.getOverworldClockTime()+" "+report(person));
            }
            prior[i]=day.hunger();
        }
        if(at>1 || holders>1)duplicate=true;
        var owner=crew[0];var visitor=crew[1];
        if(owner.day().road()==3){
            var turn=visitor.day().relief;
            if(turn==null || !turn.minding(visitor) || visitor.day().road()!=5 ||
                    visitor.position().distanceToSqr(Vec3.atBottomCenterOf(owner.workplace()))>3)absent=true;
            else covered++;
        }
    }
    @Override protected void record(){
        place("lunch_shift",66,-621,105,-574,c->{
            OathholdTerrain.prepareChunk(c);
            OathholdFortifications.build(c);
            OathholdInnerCore.build(c);
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdSectorPiece.homes(c);
        });
        time(4860);
        view("counter",84.36,2.62,-600.87,87.45,2.15,-602.2);
        loaded(87,0,-603);
        server(()->{
            OathholdLaw.registerCityNow(level,0,169,0);
            counter=pos(89,1,-589);
            var here=BlockPos.containing(counter);
            check(level.getBlockState(here.west()).is(Blocks.SMOKER) && LunchCover.kitchen(level,here)
                && LunchCover.kitchen(level,here.west(2)),"both faces of a real smoker");
            check(!LunchCover.kitchen(level,here.above(2)),"kitchen on another floor");
            user().setGameMode(GameType.SURVIVAL);
            spawn(0,87,-603,108,Archetype.CLOTHIER_TAILOR);
            spawn(1,79,-593,1023,Archetype.CLOTHIER_TAILOR);
            spawn(2,90,-604,1973,Archetype.STREET_SWEEPER);
            check(LunchCover.reachable(crew[0].day()),"route to the smoker");
        });
        var trial=new AtomicReference<>(this);
        ServerTickEvents.END_SERVER_TICK.register(server->{
            var t=trial.get();
            if(t!=null && t.level.getServer()==server)t.observe();
        });
        try{
            world.getServer().runCommand("gamerule advance_time true");
            until("no offer",173,()->crew[0].day().relief!=null);
            picture("lunch_shift_offer");
            until("no lunch outing",242,()->crew[0].day().road()==3 && crew[0].distanceToSqr(crew[1])>12);
            var id=crew[1].getUUID();
            meet("Ulric","lunch_shift_open",m->m.getUUID().equals(id),true);
            var words=client.computeOnClient(mc->((ConversationScreen)mc.gui.screen()).getNarrationMessage().getString());
            check(words.contains("Kaelen") && words.contains("over lunch"),words);
            leave();
            until("no queue",239,()->waiting>0);
            view("queue",91.83,2.83,-586.33,89.43,1.98,-589.02);
            until("meal missing",274,()->eaten[0]==1 && eaten[2]==1);
            until("no handback",394,()->PostNews.atPost(crew[0]) && crew[0].day().relief==null &&
                crew[0].day().goal()==DUTY && PostNews.atPost(crew[1]));
            view("returned",85.12,2.86,-599.27,87.36,2,-602.4);
            server(()->{
                check(!absent && covered>280 && !duplicate && !wrongPlace,"unsupported service");
                check(eaten[1]==0 && crew[1].day().relief==null,"the visitor got a free lunch");
                var kept=Life.history(crew[0]).last(crew[1].getUUID(),COVERED);
                check(kept!=null && kept.subject().equals("the lunch shift"),"no handover");
                System.out.println("LUNCH handback "+level.getOverworldClockTime()+" wait "+waiting+" covered "+covered);
            });
            until("visitor missed lunch",1540,()->bought[1]==1);
            view("second_shift",85.23,2.79,-586.35,87.5,1.98,-589);
            until("late meal",308,()->eaten[1]==1 && PostNews.atPost(crew[1]));
            server(()->{
                check(!wrongPlace && !duplicate,"late service");
                for(int i=0;i<3;i++)check(bought[i]==1 && eaten[i]==1 && bread[i]==0 &&
                    !crew[i].day().queue.serving(),"meal count "+report(crew[i]));
                System.out.println("LUNCH three purchases, three meals, both clothiers back "+level.getOverworldClockTime());
            });
        }finally{
            trial.set(null);
            world.getServer().runCommand("gamerule advance_time false");
        }
    }
    @Override protected void afterClose(TestWorldSave save){}
}
