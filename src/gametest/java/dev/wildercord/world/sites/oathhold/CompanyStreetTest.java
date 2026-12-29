package dev.wildercord.world.sites.oathhold;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import java.util.ArrayDeque;
import java.util.Set;
import static dev.wildercord.world.sites.oathhold.ShortRoad.Stage.*;

/** Same neighbour as the delivery test, without preloading a bond.
 * The visitor returns on a new work day. The approach, reply, stroll
 * to the library, stop and walk back run on the resident's own clock. */
public final class CompanyStreetTest extends DoorstepPlayTest {
    private Vec3 initial;
    private int walkDay;
    @Override protected int west(){return 594;}
    private ShortRoad visit(){return tenant.day().door().stroll;}
    private String report(){
        return "STROLL "+visit().stage()+" clock "+level.getOverworldClockTime()+" "+tenant.day().goal()+
            " "+tenant.day().road()+" citizen "+tenant.position()+" visitor "+user().position()+" guest "+
            Knock.free(user(),tenant)+" "+Knock.space(user());
    }
    private void nextShift(){
        var day=tenant.day();
        var schedule=day.hours();
        var rr=day.home().leisure;
        check(rr.place==CivicRoads.Place.LIBRARY && rr.last()>20,"unexpected corner "+rr.place+" "+rr.last());
        for(int n=2;n<=8;n++){
            int dawn=(int)((schedule.date(level.getOverworldClockTime())+n)*CityHours.DAY+schedule.dawn());
            int t=dawn+schedule.work()+75;
            if(!schedule.free(t) && schedule.plan(t,false,false,31,22)==CityHours.Task.DUTY &&
                InPassing.room(schedule,t,rr.last(),31,22)){
                walkDay=t;
                System.out.println("STROLL choice "+rr.place+" at "+t+" "+rr.last());
                return;
            }
        }
        throw new AssertionError(report());
    }
    private void street(){
        var u=user();
        initial=tenant.position();
        var base=tenant.day().home().origin(tenant.workplace());
        var trail=tenant.day().home().leisure;
        for(int j=7;j>=4;j--){
            BlockPos pos=CivicRoads.at(base,trail.step(j));
            Vec3 at=Vec3.atBottomCenterOf(pos);
            var d=initial.subtract(at);
            if(d.horizontalDistance()<3.95 || d.horizontalDistance()>6.7 || Math.abs(d.y)>.58 ||
               !level.noCollision(u,u.getBoundingBox().move(at.subtract(u.position()))))continue;
            u.teleportTo(level,at.x,at.y,at.z,Set.<Relative>of(),(float)Math.toDegrees(Math.atan2(-d.x,d.z)),7,false);
            if(!tenant.hasLineOfSight(u))continue;
            u.setGameMode(GameType.SURVIVAL);
            System.out.println(report());
            return;
        }
        throw new AssertionError("no street "+report());
    }
    private void dismiss(){
        var keys=client.getInput();
        try{keys.pressKey(InputConstants.KEY_ESCAPE);client.waitTicks(2);}
        finally{keys.releaseKey(InputConstants.KEY_ESCAPE);}
        client.waitTicks(5);
        server(()->check(!FolkTalk.inConversation(user()),"page open "+report()));
    }
    private void follow(boolean returning){
        var path=new ArrayDeque<Vec3>();
        var keys=client.getInput();
        boolean stepping=false;
        int id=world.getServer().computeOnServer(s->tenant.getId());
        try{
            for(int n=0;n<596;n++){
                var stage=world.getServer().computeOnServer(s->visit().stage());
                if(returning?stage==null:stage==REST)return;
                if(n%65==0)server(()->System.out.println(report()));
                if(stage==null)break;
                var target=client.computeOnClient(mc->mc.level.getEntity(id).position());
                Vec3 at=client.computeOnClient(mc->mc.player.position());
                if(path.isEmpty() || path.getLast().distanceToSqr(target)>.381)path.addLast(target);
                while(path.size()>1 && path.getFirst().subtract(at).horizontalDistance()<.68)path.removeFirst();
                Vec3 d=path.getFirst().subtract(at);
                double range=at.distanceToSqr(target);
                if(range<6.76 && path.size()>3){path.clear();path.addLast(target);d=target.subtract(at);}
                boolean move=range>(stepping?3.74:7.84);
                var aim=move?d:target.subtract(at);
                client.runOnClient(mc->{
                    mc.player.setYRot((float)Math.toDegrees(Math.atan2(-aim.x,aim.z)));
                    mc.player.setXRot(7);
                });
                if(move!=stepping){
                    stepping=move;
                    if(stepping)keys.holdKey(o->o.keyUp);
                    else keys.releaseKey(o->o.keyUp);
                }
                if(n==49 || n==112)picture((returning?"home_":"out_")+n);
                client.waitTicks(2);
            }
        }finally{if(stepping)keys.releaseKey(o->o.keyUp);}
        server(()->check(false,"lost on road "+report()));
    }

    @Override protected void record(){
        super.record();
        server(this::nextShift);
        time(walkDay);
        client.waitTicks(391);
        server(()->{
            var h=tenant.day();
            check(tenant.distanceToSqr(Vec3.atBottomCenterOf(tenant.workplace()))<3 && !visit().busy(),"away "+report());
            check(h.goal()==CityHours.Task.DUTY,"still at break "+report());
            Knock.frequency(user(),Knock.NEVER);
            street();
        });
        client.waitTicks(96);
        server(()->{
            check(!visit().busy() && tenant.distanceToSqr(user())>9,"opt out "+report());
            Knock.frequency(user(),Knock.NEIGHBOURS);
        });
        for(int i=0;i<90;i++){
            if(world.getServer().computeOnServer(s->visit().stage()==ASK))break;
            if(i==19)picture("caller");
            client.waitTicks(4);
        }
        check(client.computeOnClient(mc->mc.gui.screen()==null),"forced invitation");
        picture("beside");
        server(()->{
            check(visit().stage()==ASK && tenant.position().distanceToSqr(initial)>1.56,"no approach "+report());
            check(tenant.distanceToSqr(user())<=6.25 && tenant.distanceToSqr(user())>1 &&
                tenant.hasLineOfSight(user()),"out of speaking distance "+report());
            System.out.println("STROLL reached guest "+report());
            check(Life.history(tenant).last(sponsor,LifeHistory.Event.INVITED)!=null,"wrong addressee "+report());
            check(!Knock.free(user(),baker),"second appointment "+report());
        });
        meet("Quinn","stroll",q->resident.equals(q.getUUID()),true);
        pick(0);picture("lead");
        dismiss();
        follow(false);
        client.waitTicks(24);
        picture("shelf");
        server(()->{
            check(visit().stage()==REST && tenant.distanceToSqr(user())<25 && tenant.position().distanceToSqr(initial)>400,"no stop "+report());
            check(Life.history(tenant).last(sponsor,LifeHistory.Event.TRIP).subject().equals("break at the reading room"),"wrong outing");
            check(Life.history(user()).last(resident,LifeHistory.Event.TRIP)!=null,"forgotten company");
            System.out.println(report());
        });
        meet("Quinn","in_the_stacks",q->resident.equals(q.getUUID()),true);
        pick(0);picture("windows");
        pick(1);dismiss();
        follow(true);
        client.waitTicks(26);
        server(()->{
            check(tenant.position().distanceToSqr(initial)<4 && tenant.day().road()==0 && !visit().busy() &&
                Knock.free(user(),baker),"did not get back "+report());
            check(Life.history(tenant).last(sponsor,LifeHistory.Event.CONFIDENCE)!=null,"conversation");
            System.out.println(report());
        });
        picture("back_at_work");
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var next=save.open()){
            client.waitTicks(58);
            next.getServer().runOnServer(server->{
                var host=(OathholdCitizen)server.overworld().getEntity(resident);
                var p=server.getPlayerList().getPlayers().getFirst();
                var h=Life.history(host);
                check(h.last(sponsor,LifeHistory.Event.HELP)!=null && h.last(courier,LifeHistory.Event.KEPT)!=null,"lost bread");
                check(h.last(sponsor,LifeHistory.Event.TRIP)!=null && h.last(sponsor,LifeHistory.Event.CONFIDENCE)!=null,"lost walk");
                check(!host.day().door().stroll.busy() && Knock.free(p,p),"appointment on reopen");
                System.out.println("STROLL remembered breakfast, walk, quiet spot. No duplicate appointment.");
            });
        }
    }
}
