package dev.wildercord.world.sites.masters;

import dev.wildercord.aura.world.SectCast;
import dev.wildercord.aura.world.SectDay;
import dev.wildercord.aura.world.SectDuty;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.EnumMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

/** A school day is driven by the world clock. The camera never moves a
 * resident or supplies an animation. Wait for walking and both actors. */
public final class SectDailyLifeTest extends BuildingGallery {
    private final EnumMap<SectCast,SectMember> roll=new EnumMap<>(SectCast.class);
    private final List<String> errors=new ArrayList<>();
    private int campus;

    @Override protected int distance(){return 12;}
    @Override protected int fieldOfView(){return 47;}
    @Override protected int delay(boolean initial){return initial?80:18;}

    @Override protected void verify(){
        for(var m:level.getEntitiesOfClass(SectMember.class,new AABB(pos(-78,-2,-32),pos(78,11,32)))){
            check(m.resident(),"missing house");
            roll.put(m.person(),m);
            campus=m.campus();
        }
        check(roll.size()==SectCast.ROLL.size(),"class "+roll.size());
    }

    @Override protected void record(){
        var upper=new SchoolCourtPiece(BlockPos.ZERO,Direction.SOUTH,"gale",-12);
        mount("lives",SchoolCourtPiece.campus(upper,-6),-6);
        time(920);
        view("sunrise",0,4,-16,0,4,12);
        arrive(900);
        server(()->report("DAWN"));
        view("pond",32,2.24,-26,29,2,-23);
        view("kitchen",67.6,2.59,-9.04,67,2.05,-12);
        view("sweeping",-8,2.48,-14,-12,2,-11);
        view("bell",9.56,2.23,23.26,13,2,23.5);
        view("basket",41,2.7,-8,38,2,-10);
        view("fan",-32,2.45,14,-35,2,17);
        view("courier",-41,2.7,-9,-38,2,-11);
        view("shrine",-21,2.1,21,-22,1.8,25);
        for(int d=0;d<8;d++){
            int start=24000*d;
            var event=SectDay.incident(start,campus);
            var pair=SectDay.pair(event);
            String label=event.name().toLowerCase(Locale.ROOT);
            time(start+9300);
            awaitPair(pair,960);
            server(()->verifyBeat(event,SectDay.Beat.MISCHIEF));
            scene(label,pair,0);
            time(start+10300);
            awaitPair(pair,160);
            server(()->verifyBeat(event,SectDay.Beat.CAUGHT));
            scene(label+"_caught",pair,1);
            time(start+11500);
            awaitPair(pair,260);
            server(()->verifyBeat(event,SectDay.Beat.REPAIR));
            scene(label+"_repair",pair,2);
        }
        time(8*24000+12400);
        arrive(1070);
        server(()->report("SUPPER"));
        view("supper",52,3,-12,65,2,-11);
        view("bowl",57.45,2.85,-8.81,55,2,-6);
        time(8*24000+15300);
        arrive(1170);
        server(()->report("EVENING"));
        view("chat",-14,2.66,13,-15,2,18);
        view("later",26,2.63,-27,29,2,-23);
        view("study",58,2.72,8,60,2,12);
        view("nap",27,2.22,21,30,1.78,24);
        view("elders",-10,2.56,18,-9,2,23);
        check(errors.isEmpty(),String.join(", ",errors));
    }

    private void scene(String label,SectDay.Pair p,int beat){
        double x=beat==2?p.taskX():p.x();
        double z=beat==2?p.taskZ():p.z();
        if(p.pupil()==SectCast.ANGLER && beat==2){
            view(label,23.7,2.75,-26.17,21,1.92,-23);
            return;
        }
        if(p.pupil()==SectCast.SLEEPER && beat==0){
            view(label,-20.83,2.69,20.34,-20.34,1.72,25);
            return;
        }
        if(p.pupil()==SectCast.COPYIST){
            view(label,60,2.47,beat==0?6.55:8,beat==0?60:59.6,1.93,12);
            return;
        }
        double mid=beat==0?1.9:1;
        double d=beat==0?5.8:4.42;
        view(label,x-p.dz()*d+p.dx()*.16,2.7,z-p.dx()*d+p.dz()*.16,x+p.dx()*mid,1.94,z+p.dz()*mid);
    }

    private boolean ready(SectCast actor){
        var m=roll.get(actor);
        return m.duty()==m.plan().duty() && m.positionFor(m.plan()).closerToCenterThan(m.position(),1.4);
    }

    private void arrive(int limit){
        boolean[] settled={false};
        for(int i=0;i<limit && !settled[0];i+=35){
            client.waitTicks(35);
            server(()->settled[0]=roll.values().stream().allMatch(m->m.duty()==m.plan().duty()));
        }
    }

    private void awaitPair(SectDay.Pair p,int limit){
        boolean[] found={false};
        for(int i=0;i<limit && !found[0];i+=22){
            client.waitTicks(22);
            server(()->found[0]=ready(p.pupil()) && ready(p.witness()));
        }
    }

    private void verifyBeat(SectDay.Incident event,SectDay.Beat beat){
        var pair=SectDay.pair(event);
        for(var who:List.of(pair.pupil(),pair.witness())){
            var m=roll.get(who);
            if(!ready(who) || m.plan().event()!=event || m.plan().beat()!=beat || m.getTarget()!=null){
                errors.add(event+" "+beat+" "+who+" "+m.position()+" "+m.destination()+" "+m.duty()+"/"+m.plan());
            }
        }
        System.out.println("EPISODE "+event+" "+beat+" "+roll.get(pair.pupil()).duty()+" "+roll.get(pair.witness()).duty());
    }

    private void report(String phase){
        var duties=new java.util.HashSet<SectDuty>();
        int done=0;
        for(var m:roll.values()){
            duties.add(m.duty());
            if(m.duty()==m.plan().duty())done++;
            else System.out.println("TRANSIT "+m.seat()+" "+m.blockPosition()+" -> "+m.destination()+" "+m.duty()+"/"+m.plan().duty());
        }
        System.out.println("RESIDENCE "+phase+" "+done+"/"+roll.size()+" "+duties);
        if(done!=roll.size())errors.add(phase+" arrivals "+done);
        if(duties.size()<4)errors.add("lockstep "+phase);
    }
}
