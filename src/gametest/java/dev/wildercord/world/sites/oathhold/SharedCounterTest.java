package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Temperament;
import dev.wildercord.world.sites.CrewWalkTest;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.Temperament.Trait.*;
import static dev.wildercord.world.sites.oathhold.CityHours.Task.*;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import static dev.wildercord.world.sites.oathhold.TwoLoaves.loaves;

/** Pairs of real mapped addresses. Pick overlapping calendars, then let
 * the walking goals control every step. The visitor can interrupt the
 * person waiting at the kitchen counter. Both still need to buy and eat. */
public final class SharedCounterTest extends CrewWalkTest {
    private static final int LUNCH=6410, DAWN=23760;
    private final OathholdCitizen[] pair=new OathholdCitizen[2];
    private final int[] stock=new int[2],bought=new int[2],ate=new int[2],rinsed=new int[2],prior=new int[2];
    private boolean water,overlap,offSite;
    private int waiting,closed,seen;
    private Vec3 counter;
    @Override protected int distance(){return 6;}
    @Override protected int fieldOfView(){return 64;}
    @Override protected int delay(boolean initial){return initial?51:7;}

    private UUID calendar(CivicRoads.Home home,int i){
        int start=water?DAWN:LUNCH;
        for(int n=1;n<=10000;n++){
            var id=new UUID(home.post,n);
            var h=CityHours.make(home,id,Temperament.innate(id,PATIENCE),Temperament.innate(id,DISCIPLINE),
                Temperament.innate(id,SOCIABILITY),false,false);
            if(h.night())continue;
            if(water && (i==0?h.pace()<158:h.pace()>141))continue;
            var task=water?WASH:DINNER;
            if(h.plan(start,false,false,19,13)==task &&
                    h.plan(start+(water?337:553),false,false,23,17)==task)return id;
        }
        throw new AssertionError("No overlapped turn for "+home.role);
    }

    private void add(int i,int x,int z,Archetype role){
        var h=CivicRoads.find(x,1,z,role);
        check(h!=null && !h.lease(),"missed address");
        var start=BlockPos.containing(pos(x,1,z));
        var stop=water?h.wash:h.dinner;
        var end=CivicRoads.at(h.origin(start),stop.end());
        check(Vec3.atBottomCenterOf(end).equals(counter),"different counter");
        var m=OathholdContent.CITIZEN.create(level,EntitySpawnReason.STRUCTURE);
        m.setUUID(calendar(h,i));
        m.configure(role,x,1,z,start,5);
        m.snapTo(start.getX()+.5,start.getY(),start.getZ()+.5,0,0);
        m.finalizeSpawn(level,level.getCurrentDifficultyAt(start),EntitySpawnReason.STRUCTURE,null);
        check(m.ordinary(),"protected shift "+x+" "+z+" "+m.neighbourName());
        check(level.addFreshEntity(m),"could not add "+m.neighbourName()+" "+m.getUUID());
        check(loaves(m.getInventory())==0,"brought a lunch");
        pair[i]=m;
        prior[i]=m.day().hunger();
        System.out.println("QUEUE "+m.neighbourName()+" "+m.getUUID()+" walking "+stop.last()+" to "+end);
    }

    private String describe(OathholdCitizen m){
        return m.neighbourName()+" "+m.position()+" "+m.activity()+" goal "+m.day().goal()+
            " road "+m.day().road()+" hunger "+m.day().hunger()+" bread "+loaves(m.getInventory())+
            " wait "+m.day().queue.waiting()+" holding "+m.day().queue.serving();
    }
    private void observe(){
        int people=0,holders=0;
        for(int i=0;i<2;i++){
            var m=pair[i];
            var line=m.day().queue;
            double d=m.position().distanceToSqr(counter);
            if(line.serving())holders++;
            if(line.waiting())waiting++;
            if(d<.37)people++;
            int now=loaves(m.getInventory());
            if(now!=stock[i]){
                if(now>stock[i])bought[i]++;
                else ate[i]++;
                if(d>.35 || !line.serving())offSite=true;
                System.out.println("QUEUE bread "+level.getGameTime()+" "+describe(m));
                stock[i]=now;
            }
            var appetite=m.day().hunger();
            if(water && m.activity()==WASH && prior[i]-appetite>=3){
                if(d>.35 || !line.serving())offSite=true;
                rinsed[i]++;
                System.out.println("QUEUE rinse "+level.getGameTime()+" "+describe(m));
            }
            prior[i]=appetite;
        }
        if(holders>1 || people>1)overlap=true;
        if(people==1)seen++;
        if(holders==0)closed++;
    }
    private void until(String label,int limit,BooleanSupplier ok){
        for(int t=0;t<limit;t+=3){
            if(world.getServer().computeOnServer(s->ok.getAsBoolean()))return;
            client.waitTicks(3);
        }
        server(()->check(ok.getAsBoolean(),label+" "+describe(pair[0])+" / "+describe(pair[1])));
    }
    private void interrupt(){
        until("no one waiting",149,()->pair[0].day().queue.waiting() || pair[1].day().queue.waiting());
        var who=world.getServer().computeOnServer(s->pair[0].day().queue.waiting()?pair[0]:pair[1]);
        var id=who.getUUID();
        view("line",260.67,2.86,-221.32,257.8,1.99,-224.51);
        meet("second customer","in_line",c->c.getUUID().equals(id),true);
        server(()->{
            var line=who.day().queue;
            check(FolkTalk.listening(user(),who) && !line.waiting() && !line.serving(),"held a place during a conversation");
            check(loaves(who.getInventory())==0,"served during a conversation");
        });
        leave();
        until("both paid and ate",398,()->ate[0]>0 && ate[1]>0);
        until("workers did not clear the counter",180,()->pair[0].day().road()==0 && pair[1].day().road()==0);
        server(()->{
            for(int i=0;i<2;i++){
                check(bought[i]==1 && ate[i]==1 && stock[i]==0,"duplicate or skipped lunch "+describe(pair[i]));
                check(!pair[i].day().queue.serving(),"late reservation");
            }
        });
    }

    private void round(boolean wash){
        water=wash;waiting=closed=seen=0;overlap=offSite=false;
        int x=wash?-89:256,z=wash?-686:-225;
        time(wash?DAWN:LUNCH);
        place(wash?"pump":"kitchen",x-20,z-22,x+20,z+22,c->{
            OathholdTerrain.prepareChunk(c);
            OathholdFortifications.build(c);
            OathholdInnerCore.build(c);
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdSectorPiece.homes(c);
        });
        view("street",x+(wash?-3.57:3.4),3.2,z+2.85,x,1.96,z);
        loaded(x,0,z);
        server(()->{
            OathholdLaw.registerCityNow(level,0,169,0);
            counter=pos(x,1,z);
            if(wash){
                add(0,-82,-685,Archetype.BLACKSMITH);
                add(1,-91,-691,Archetype.TOWNSFOLK);
            }else{
                add(0,253,-227,Archetype.ALCHEMIST_HERBALIST);
                add(1,271,-226,Archetype.TOWNSFOLK);
            }
            var a=wash?pair[0].day().home().wash:pair[0].day().home().dinner;
            var b=wash?pair[1].day().home().wash:pair[1].day().home().dinner;
            check(a.step(a.last()-1)!=b.step(b.last()-1),"sharing an approach instead of the counter");
        });
        var active=new AtomicReference<>(this);
        ServerTickEvents.END_SERVER_TICK.register(server->{
            var t=active.get();
            if(t!=null && t.level.getServer()==server)t.observe();
        });
        try{
            world.getServer().runCommand("gamerule advance_time true");
            if(wash){
                until("pump queue",190,()->waiting>0);
                view("second",-92.54,2.84,-687.15,-88.62,1.93,-685.71);
                until("incomplete wash",148,()->rinsed[0]>0 && rinsed[1]>0);
                client.waitTicks(17);
                server(()->check(rinsed[0]==1 && rinsed[1]==1,"duplicate wash"));
            }else interrupt();
            server(()->{
                check(!overlap && !offSite && waiting>0 && seen>60 && closed>0,"failed handover "+describe(pair[0])+" / "+describe(pair[1]));
                System.out.println("QUEUE "+counter+" waiting "+waiting+" served "+seen+" clear "+closed);
            });
        }finally{
            active.set(null);
            world.getServer().runCommand("gamerule advance_time false");
        }
    }
    @Override protected void record(){round(false);round(true);}
    @Override protected void afterClose(TestWorldSave save){}
}
