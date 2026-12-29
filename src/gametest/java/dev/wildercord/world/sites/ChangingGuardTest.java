package dev.wildercord.world.sites;

import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import dev.wildercord.world.sites.oathhold.KnightBeat;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** On Clock Road. A single staged incident interrupts the real route.
 * No guard is repositioned, assigned a target or given a report. */
public final class ChangingGuardTest extends FourTradesTest {
    @Override protected int distance(){return 6;}
    @Override protected int delay(boolean init){return init?39:5;}
    @Override protected int fieldOfView(){return 66;}
    private final Mob[] watch=new Mob[3];
    private final UUID[] ids=new UUID[3];
    private int supplies;
    private boolean slept,ate,relief,answered,next,returned;
    private Vec3 onWatch;
    private Mob attacker;
    private int expectedStop;
    private boolean reported,rechecked,cleared;
    private double north;
    private int remaining(){
        var pos=new BlockPos(0,178,377);
        check(level.getBlockEntity(pos) instanceof BarrelBlockEntity,"stores "+level.getBlockState(pos));
        var b=(BarrelBlockEntity)level.getBlockEntity(pos);
        return b.getItem(0).getCount()+b.getItem(1).getCount();
    }
    private void muster(){
        var area=new AABB(pos(-18,-2,321),pos(18,21,424));
        var roster=level.getEntitiesOfClass(Mob.class,area,KnightBeat::posted);
        var slots=List.of(4,5,16);
        for(int i=0;i<3;i++){
            int id=slots.get(i);
            var members=roster.stream().filter(a->KnightBeat.number(a)==id).toList();
            check(members.size()==1,"post "+id+" in "+roster.stream().map(KnightBeat::name).toList());
            watch[i]=members.getFirst();
            ids[i]=watch[i].getUUID();
        }
        supplies=remaining();
        check(supplies==21,"bread and cod "+supplies);
    }
    private boolean log(int a,int b,String action){
        return Life.history(watch[a]).memories().stream().anyMatch(m->m.other().equals(ids[b]) && m.subject().equals(action));
    }
    private void incident(){
        world.getServer().runCommand("difficulty normal");
        server(()->{
            var keva=watch[0];
            north=keva.getZ();
            attacker=EntityTypes.HUSK.create(level,EntitySpawnReason.COMMAND);
            attacker.snapTo(1.5,170,north,90,0);
            attacker.setPersistenceRequired();
            attacker.setTarget(keva);
            check(level.addFreshEntity(attacker),"Clock Road attacker");
        });
        view("interruption",2.76,2.91,north-4,0,2.14,north);
        for(int i=0;i<32 && !reported;i++){
            client.waitTicks(2);
            server(()->{
                var m=Life.history(watch[0]).last(attacker.getUUID(),LifeHistory.Event.REPORTED);
                if(m==null || !m.subject().equals("street_attack"))return;
                // Expected route is measured from the witnessed position,
                // before any shove or retreat can move the attacker.
                var stops=List.of(new BlockPos(1,170,396),new BlockPos(2,170,383),
                    new BlockPos(2,170,352),new BlockPos(1,170,367));
                expectedStop=stops.stream().min(java.util.Comparator.comparingDouble(h->h.distSqr(m.where())))
                    .orElseThrow().getZ();
                System.out.println("THIRD CHIME witness "+m.where()+" closest stop "+expectedStop);
                reported=true;
            });
        }
        check(reported,"Keva did not witness the attack");
        for(int i=0;i<20;i++){
            client.waitTicks(5);
            server(()->cleared=!attacker.isAlive());
            if(cleared)break;
        }
        server(()->{
            if(attacker.isAlive())attacker.discard();
            check(!log(1,0,"checked_the_beat"),"off-duty guard read a distant incident");
        });
        client.waitTicks(21);
    }
    private void tally(String phase){
        server(()->{
            StringBuilder s=new StringBuilder("THIRD CHIME ").append(phase).append(" ").append(level.getOverworldClockTime());
            for(int i=0;i<3;i++){
                var m=watch[i];
                check(m.isAlive() && m.getUUID().equals(ids[i]),"same watch");
                s.append("  ").append(KnightBeat.name(m)).append(" ").append(String.format(java.util.Locale.ROOT,"%.2f %.2f %.2f",m.getX(),m.getY(),m.getZ()));
                s.append(" ").append(m.isSleeping()?"bunk":KnightBeat.action(KnightBeat.pose(m)));
                if(m.getTarget()!=null)s.append(" target ").append(m.getTarget().getName().getString());
            }
            slept|=watch[1].isSleeping() && watch[1].getSleepingPos().orElseThrow().equals(new BlockPos(-1,178,371));
            ate|=remaining()==supplies-1 && watch[2].getY()>177.5;
            relief|=log(0,1,"passed_the_keys");
            answered|=log(1,0,"took_the_keys");
            if(!rechecked && log(1,0,"checked_the_beat")){
                var seen=Life.history(watch[1]).last(ids[0],LifeHistory.Event.RETURN);
                check(seen!=null && answered && relief,"inspection before briefing");
                check(Math.abs(seen.where().getZ()-expectedStop)<=2 && Math.abs(seen.where().getX())<=4,
                    "wrong checkpoint "+seen.where()+" expected "+expectedStop);
                System.out.println("THIRD CHIME returned to "+seen.where()+" on Keva's report");
                rechecked=true;
            }
            next|=watch[2].isSleeping() && watch[2].getSleepingPos().orElseThrow().equals(new BlockPos(1,178,371));
            returned|=onWatch!=null && onWatch.distanceTo(watch[1].position())>9 && watch[1].getY()<171;
            System.out.println(s+" food "+remaining()+" first "+slept+" relief "+relief+"/"+answered+" second "+next);
        });
    }
    private void observe(String phase,int slices){
        for(int i=0;i<slices;i++){client.waitTicks(42);tally(phase+i);}
    }
    private boolean covering,walked;
    private Vec3 lastStep,meeting;
    private void missingRelief(){
        // Olvan cannot come down for the next bell. Des should wait
        // on the landing, then walk another round without inventing
        // a conversation, new recruit, or replacement set of keys.
        server(()->{
            watch[2].setNoAi(true);
            lastStep=watch[1].position();
        });
        time(16890);
        for(int n=0;n<112 && !walked;n++){
            client.waitTicks(8);
            server(()->{
                var des=watch[1];
                check(ids[1].equals(des.getUUID()) && des.isAlive() && !des.isSleeping(),"lost the outgoing officer");
                check(lastStep.distanceTo(des.position())<4.9,"jumped straight to a post");
                lastStep=des.position();
                check(!log(1,2,"passed_the_keys") && !log(2,1,"took_the_keys"),"briefed an absent partner");
                if(!covering && KnightBeat.covering(des)){
                    meeting=des.position();covering=true;
                    check(Math.abs(meeting.z-373)<2 && Math.abs(meeting.x)<3,"skipped the landing "+meeting);
                }
                walked=covering && meeting.distanceTo(des.position())>=8 && des.getY()<171;
            });
        }
        check(covering && walked,"Des did not take another turn in Olvan's absence");
        view("single_round",3.32,2.68,lastStep.z+3,0,2.1,lastStep.z);
        server(()->{
            System.out.println("THIRD CHIME held the crossing, walked "+meeting+" -> "+lastStep+" without a relief");
            watch[2].setNoAi(false);
        });
    }
    @Override protected void record(){
        time(2410);
        street("watches",-49,305,48,431,true);
        view("third_chime",3.12,3.61,394.6,0,7.8,374);
        server(this::muster);
        observe("in",2);
        view("steps",-2.01,4.76,385.6,-4,4.14,378.7);
        observe("stairs",5);
        view("landing",1.91,11.54,374.5,-3.5,10.22,374.2);
        observe("end",5);
        view("cots",2.2,11.42,375.23,-1,9.69,371.3);
        view("bread",-2.87,10.54,374.42,1,10.17,376.32);
        observe("rest",4);
        view("des",-.38,11.81,373.78,-1,10,371.83);
        incident();
        time(8350);
        observe("reveille",3);
        view("coming_down",-2.02,4.53,385.7,-4,4.5,378.58);
        observe("out",6);
        time(8920);
        observe("change",4);
        view("key",.43,2.61,377.65,0,2.42,373);
        observe("word",5);
        view("book",3.56,2.58,369.57,0,2.28,373);
        observe("exchange",3);
        server(()->onWatch=watch[1].position());
        time(10000);
        observe("away",6);
        view("relief",3.2,2.71,381,0,2.31,372.8);
        observe("turn",8);
        view("second",-3.37,11.26,374.6,1,9.49,371);
        view("olvan",.44,11.88,373.92,1,9.94,371.84);
        time(13700);
        observe("patrol",7);
        check(slept && ate,"Des asleep "+slept+" Olvan ate "+ate);
        check(relief && answered,"both halves of handover "+relief+" "+answered);
        check(next && returned,"Olvan asleep "+next+" Des on rounds "+returned);
        check(rechecked,"incoming shift did not revisit the place reported by Keva");
        missingRelief();
    }
}
