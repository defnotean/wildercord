package dev.wildercord.world.sites.masters;

import dev.wildercord.aura.world.SectCast;
import dev.wildercord.aura.world.SectDay;
import dev.wildercord.aura.world.SectDuty;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.EnumMap;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.aura.world.SectCast.*;

/** Actual in-world conversation and reconciliation. Let the pair find
 * each other under their own power. Reopen and check both sides. */
public final class FriendsAtSchoolTest extends BuildingGallery {
    private final EnumMap<SectCast,SectMember> people=new EnumMap<>(SectCast.class);
    private int closeness,trust;
    private SectDay.Pair pair;
    private AABB campus;

    @Override protected int distance(){return 13;}
    @Override protected int fieldOfView(){return 49;}
    @Override protected int delay(boolean initial){return initial?55:11;}
    @Override protected void verify(){
        campus=new AABB(pos(-115,-3,-32),pos(115,21,32));
        collect();
        pair=SectDay.pair(SectDay.incident(0,people.get(NOVICE).campus()));
        closeness=score(NOVICE,RUNNER);
        trust=score(pair.pupil(),pair.witness());
    }
    private void collect(){
        people.clear();
        for(var m:level.getEntitiesOfClass(SectMember.class,campus))people.put(m.person(),m);
        check(people.size()==21,"failed population");
    }

    private int score(SectCast a,SectCast b){return people.get(a).friends().affinity(b);}
    private boolean speaking(SectCast who){return people.get(who).speechEnd()>level.getGameTime();}

    private void waitFor(String step,int limit,BooleanSupplier goal){
        boolean[] done={false};
        for(int i=0;i<limit && !done[0];i+=10){
            client.waitTicks(10);
            server(()->done[0]=goal.getAsBoolean());
        }
        if(!done[0])server(()->{
            for(var m:people.values())if(m.person()==NOVICE || m.person()==RUNNER || m.duty()!=m.plan().duty()
                    || m.person()==pair.pupil() || m.person()==pair.witness())
                System.out.println("FIND "+m.person()+" "+m.position()+" -> "+m.destination()+" "+m.duty()+"/"+m.plan()
                    +" ended "+m.speechEnd()+" now "+level.getGameTime()+" meetings "+m.friends().talks());
            check(false,step);
        });
    }

    @Override protected void record(){
        client.runOnClient(mc->mc.options.broadcastOptions());
        server(()->level.getServer().getPlayerList().setViewDistance(distance()));
        var upper=new SchoolCourtPiece(BlockPos.ZERO,Direction.SOUTH,"dawn",-12);
        mount("friends",SchoolCourtPiece.campus(upper,-6),-6);
        view("dorms",-31,17,-38,0,5,-2);
        client.runOnClient(mc->{if(mc.gui.hud.isHidden())mc.gui.hud.toggle();});
        time(10350);
        waitFor("reprimand",1300,()->speaking(pair.witness()));
        observe("scolding",pair.x(),pair.z(),pair.dx(),pair.dz());
        waitFor("answer",200,()->speaking(pair.pupil()));
        observe("sorry",pair.x(),pair.z(),pair.dx(),pair.dz());
        client.waitTicks(25);
        server(()->{
            check(score(pair.pupil(),pair.witness())==trust-3,"dispute did not change anything");
            check(score(pair.witness(),pair.pupil())==trust-3,"one-sided dispute");
        });
        time(11170);
        waitFor("apology accepted",560,()->score(pair.pupil(),pair.witness())==trust+2
            && score(pair.witness(),pair.pupil())==trust+2);
        time(14920);
        waitFor("meet after class",1380,()->speaking(NOVICE));
        for(int i=0;i<4;i++){
            var turn=i%2==0?NOVICE:RUNNER;
            var other=i%2==0?RUNNER:NOVICE;
            waitFor(turn.name(),170,()->speaking(turn) && people.get(turn).duty()==SectDuty.SOCIAL);
            view("conversation"+i,-15.19,2.87,12.88,-15,2.36,18);
            server(()->{
                var m=people.get(turn);
                check(!speaking(other) && people.get(other).duty()==SectDuty.LISTEN,"talking over one another");
                check(m.hasLineOfSight(people.get(other)) && m.distanceToSqr(people.get(other))<=14,"in another room");
                System.out.println("OVERHEARD "+turn+" "+m.words().getString());
            });
            int id=people.get(turn).getId();
            client.runOnClient(mc->{
                var actor=(SectMember)mc.level.getEntity(id);
                check(actor!=null && actor.speechEnd()>mc.level.getGameTime(),"no client line");
                check(!actor.words().getString().contains("sect.wildercord"),"missing translation");
            });
        }
        waitFor("talk completed",220,()->people.get(NOVICE).friends().meetings(RUNNER)==1);
        client.waitTicks(77);
        server(()->{
            check(score(NOVICE,RUNNER)>closeness,"affinity did not grow");
            closeness=score(NOVICE,RUNNER);
            check(score(RUNNER,NOVICE)==closeness,"unequal result");
            check(people.get(RUNNER).friends().meetings(NOVICE)==1,"repeated meeting");
            System.out.println("FRIENDS "+closeness+" other meetings "+
                people.values().stream().mapToInt(m->m.friends().talks()).sum());
        });
    }

    private void observe(String label,int x,int z,int dx,int dz){
        view(label,x-dz*5.2,3.03,z-dx*5.2,x+dx,2.38,z+dz);
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var session=save.open()){
            world=session;
            client.waitTicks(62);
            session.getServer().runOnServer(s->{
                level=s.overworld();
                collect();
                check(score(NOVICE,RUNNER)==closeness && score(RUNNER,NOVICE)==closeness,"reset after reload");
                check(people.get(NOVICE).friends().meetings(RUNNER)==1,"forgot meeting");
                check(score(pair.pupil(),pair.witness())==trust+2,"forgot apology");
                System.out.println("FRIENDS RESTORED "+closeness);
            });
        }
    }
}
