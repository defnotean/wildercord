package dev.wildercord.world.sites.masters;

import dev.wildercord.aura.world.SectMember;
import dev.wildercord.aura.world.SectDuty;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** The academy and the mountain in one view, including the actual lower
 * piece at the entrance of the mountain and its population. */
public final class SectCommunityTest extends BuildingGallery {
    private List<SectMember> residents;
    private final Direction facing=Direction.EAST;

    @Override protected int distance(){return 14;}
    @Override protected int fieldOfView(){return 67;}
    @Override protected int delay(boolean initial){return initial?176:33;}

    @Override protected void record(){
        var upper=new SchoolCourtPiece(BlockPos.ZERO,facing,"ember",-12);
        client.runOnClient(mc->mc.options.broadcastOptions());
        server(()->{
            var list=level.getServer().getPlayerList();
            list.setViewDistance(distance());
            list.setSimulationDistance(distance());
        });
        mount("campus",SchoolCourtPiece.campus(upper,-6),-6,Blocks.GRASS_BLOCK);
        view("courtyard",3,49,-33,0,28,16);
        view("gate",0,3,-51,0,9,-16);
        view("entry",-2,3,-29,0,13,16);
        view("avenue",0,2.62,-13,0,20,49);
        view("class",-34,9,-13,-25,2.52,5);
        view("train",-21,2.62,15,-23,2.02,7);
        view("lesson",-16,2.62,3,-23,2,7);
        view("pairs",24,3.62,-3,24,3.12,6);
        view("duel",16,3.62,6,21,3,5);
        view("western",2,8,-8,-55,9,6);
        view("eastern",-2,8,-8,55,9,6);
        view("perch",-45,5,0,-46,4,-14);
        view("dorm",-51,3,-12,-63,2,-14);
        view("refectory",51,3,-12,62,2,-13);
        view("library",52,3,12,64,3,12);
        view("mountain",2,39,-43,0,39,59);
        view("summit",10,60,-16,0,44,94);
        view("stair",0,2.62,28,0,37,87);
        server(()->{
            int active=0;
            for(var member:residents)if(member.action()==SectMember.WORK)active++;
            check(active>=10,"inactive drills "+active);
            check(residents.stream().map(SectMember::duty).distinct().count()>=3,"all on same errand");
            report("DRILLS");
        });
        time(6450);
        client.waitTicks(225);
        view("scripture",61,2.62,12,52,2,12);
        view("reading",-20,6,3,-43,3,6);
        view("window",-55,11,12,-43,10,10);
        view("balcony",-44,11,9,-23,3,0);
        view("bell",7.5,3.3,20,13,4,26);
        view("sky",111,82,-47,0,22,37);
        view("desks",-51,3,12,-65,3,12);
        // Four pupils now attend the seminar after a full trip outside
        // the wall. Require delivery and the return to class.
        gather(2390);
        server(()->report("READING"));
        time(12650);
        view("sunset",-25,14,-51,0,27,32);
        view("night",-38,4,-11,0,7,1);
        view("hall",35,4,-13,60,4,-12);
        gather(1350);
        server(()->report("SUPPER"));
        view("eating",52,3,-11,64,2,-12);
        time(21200);
        view("lanterns",0,6,-42,0,9,6);
        gather(1510);
        view("sleepers",-52,3,-14,-64,2,-13);
        view("pillow",-53,2.34,-17,-57,1.68,-18);
        view("pillow_side",-55.93,2.78,-16.34,-56.6,1.68,-18);
        view("top",-56.34,4.21,-17.75,-56.34,1.68,-18);
        view("study",-44.49,3,10,-44.49,3,-9);
        view("senior",-51.8,11,-13,-58,10,-11);
        view("staff",51.8,11,-13,58,10,-11);
        view("silence",-26,34,-7,0,16,14);
        server(()->{
            report("SLEEP");
            long sleepers=residents.stream().filter(SectMember::isSleeping).count();
            System.out.println("BEDS "+sleepers);
            check(sleepers==21,"empty beds "+sleepers);
            check(residents.stream().map(SectMember::pillow).distinct().count()==21,"shared bed");
            for(var m:residents){
                check(m.getSleepingPos().orElseThrow().equals(m.pillow()),"wrong bed "+m.person());
                check(m.life().nights()>0,"never slept "+m.person());
            }
        });
        // Start with the first class. Recess invitations start at 2810.
        time(2380);
        gather(1840);
        view("again",-34,6,-13,-25,2.52,5);
        server(()->{
            report("RETURN");
            check(residents.stream().noneMatch(SectMember::isSleeping),"slept through morning");
            check(residents.stream().filter(m->m.duty()==SectDuty.DRILL).count()>=12,"missed morning drill");
        });
        time(3240);
        gather(1840);
        server(()->report("RECESS"));
    }

    private void gather(int limit){
        boolean[] ready={false};
        for(int i=0;i<limit && !ready[0];i+=36){
            client.waitTicks(36);
            server(()->{
                long clock=level.getOverworldClockTime();
                ready[0]=residents.stream().allMatch(m->m.duty()==m.plan().duty() && !m.gathering().active(clock));
            });
        }
    }

    private void report(String phase){
        long n=residents.stream().filter(m->m.duty()==m.plan().duty()).count();
        System.out.println("RESIDENCE "+phase+" "+n+"/"+residents.size());
        for(var m:residents)if(m.duty()!=m.plan().duty())
            System.out.println("TRANSIT "+m.seat()+" "+m.blockPosition()+" -> "+m.destination()+" "+m.duty()+"/"+m.plan().duty());
        check(n==residents.size(),"missing "+phase+" members "+n);
    }

    @Override protected void verify(){
        var campus=(SchoolCourtPiece)piece;
        var center=campus.localPosition(0,12,96);
        var court=new SchoolCourtPiece(center,facing,"ember",-12);
        var hall=new ForgeDojoPiece(0,0,0,facing,false);
        SchoolLocation.placeHall(hall,center);
        place(court);
        place(hall);
        var lead=campus.localPosition(0,0,31);
        check(court.localPosition(0,-12,-65).equals(lead),"bad seam");
        for(int z=-21;z<=31;z++){
            check(!at(0,0,z).isAir(),"no ground "+z);
            for(int i=1;i<4;i++)check(at(0,i,z).isAir(),"blocked "+z);
        }
        for(var seat:SectRoster.CLASS){
            var at=seat.drill().at(campus);
            check(level.getBlockState(at).isAir(),"blocked class "+at);
        }
        var a=campus.localPosition(-82,0,-31);
        var b=campus.localPosition(82,7,31);
        residents=level.getEntitiesOfClass(SectMember.class,new AABB(
            Math.min(a.getX(),b.getX()),a.getY(),Math.min(a.getZ(),b.getZ()),
            Math.max(a.getX(),b.getX())+1,b.getY(),Math.max(a.getZ(),b.getZ())+1));
        check(residents.size()==SectRoster.CLASS.size(),"population "+residents.size());
        check(residents.stream().map(SectMember::seat).distinct().count()==residents.size(),"double seat");
        check(residents.stream().map(m->m.getName().getString()).distinct().count()==residents.size(),"double name");
        System.out.println("CAMPUS "+campus.getBoundingBox()+" people "+residents.size());
    }
}
