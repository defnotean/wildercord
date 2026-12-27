package dev.wildercord.world.sites;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.oathhold.*;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.GamesRoad.*;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Both public approaches. Nothing here supplies the fencers with
 * targets or sets their counters. The client waits for live meetings. */
public class GamesWalkTest extends ANewDay {
    @Override protected int fieldOfView(){return 69;}
    @Override protected int distance(){return 10;}
    @Override protected int delay(boolean first){return first?117:24;}
    protected void prepare(){
        place("games",-657,-136,-488,136,c->{
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdPopulation.build(c);
        });
        server(()->{
            OathholdLaw.registerCityNow(level,0,169,0);
            user().getInventory().clearContent();
        });
        time(3421);
    }
    protected void approach(GamesRoad r){
        int s=r.side;
        view(r.name()+"_road",ORIGIN-42.51*s,2.611,r.z(0)+.526*s,ORIGIN+1,12.11,r.z(0));
        loaded(ORIGIN,18,r.z(0));
        client.waitFor(mc->Playbill.watching(mc.player)!=null,153);
        view(r.name()+"_sun",ORIGIN-37.6*s,3.579,r.z(0)+s*1.25,ORIGIN,12.259,r.z(0));
        view(r.name()+"_sky",ORIGIN-25.17*s,16.114,r.z(0)+s*1.05,ORIGIN,18.565,r.z(0));
        view(r.name()+"_flags",ORIGIN-29.746*s,2.483,r.z(0)-.376*s,ORIGIN,7.53,r.z(-2));
        view(r.name()+"_queue",r.x(11)+4*s,2.613,r.z(1),r.x(19),2.591,r.z(-7));
    }
    protected List<OathholdCitizen> people(GamesRoad r){
        return level.getEntitiesOfClass(OathholdCitizen.class,
            new AABB(pos(-631,0,r.z(0)-14),pos(-521,12,r.z(0)+14)),a->a.atGames() &&
            GamesRoad.road(TrialPair.officer(a.game()))==r);
    }
    protected OathholdCitizen find(GamesRoad r,int seat){
        return people(r).stream().filter(m->position(TrialPair.officer(m.game()))==seat)
            .findFirst().orElseThrow(()->new AssertionError("Games missing "+r+" "+seat));
    }
    private void tour(GamesRoad r){
        var people=people(r);
        var seats=new HashSet<Integer>();
        for(var c:people)seats.add(position(TrialPair.officer(c.game())));
        System.out.println("GAMES "+r+" visitors "+people.size()+" places "+seats);
        check(people.size()==31 && seats.size()==31,"population "+r);
        check(at(r.x(16),1,r.z(-7)).is(SEA_LANTERN),"stage");
        check(at(r.x(16),3,r.z(-3)).is(BELL),"bell");
        check(at(r.x(0),18,r.z(0)).is(SEA_LANTERN),"arch");
        for(int v=r.first();v<=r.last();v++){
            for(int u=-2;u<=2;u++){
                var floor=new BlockPos(r.x(v),169,r.z(u));
                check(level.getBlockState(floor).isCollisionShapeFullBlock(level,floor),"road "+floor);
                for(int y=1;y<=4;y++)check(level.noCollision(new AABB(floor.above(y)).deflate(.006)),"passage "+floor+" "+y);
            }
        }
        for(int i=0;i<2;i++)check(find(r,i).getName().getString().contains(TrialPair.name(r,i)),"name "+r+" "+i);
    }
    private void stopAt(GamesRoad r,int seat,String tag){
        server(()->{
            var who=find(r,seat);
            var p=user();
            if(p.distanceToSqr(who)<34*34)return;
            p.teleportTo(level,who.getX(),173,r.z(0)+.5,java.util.Set.of(),0,0,false);
        });
        client.waitTicks(6);
        meet(r+" "+seat,tag,c->c.atGames() && GamesRoad.road(TrialPair.officer(c.game()))==r &&
            position(TrialPair.officer(c.game()))==seat);
    }
    private void ring(GamesRoad r){
        touch(r.x(STAGE),2,r.z(-3),r==SUN?Direction.NORTH:Direction.SOUTH);
    }
    private boolean watched,moved;
    private void call(GamesRoad r,boolean success,int marks,int reward){
        long from=world.getServer().computeOnServer(s->level.getGameTime());
        double[] distance={0};
        Vec3[] prev={null};
        boolean[] noticed={false};
        world.getServer().waitFor(s->{
            var a=find(r,0);
            var b=find(r,1);
            var sig=a.game();
            long now=level.getGameTime();
            if(prev[0]!=null)distance[0]+=prev[0].distanceTo(a.position());
            prev[0]=a.position();
            if(!noticed[0])noticed[0]=people(r).stream().anyMatch(c->c.spectator()!=0);
            long start=TrialPair.start(sig);
            if(start==0 || start!=TrialPair.start(b.game()) || now-from<28)return false;
            int k=(int)(now-start);
            var pass=TrialPair.of(r,TrialPair.round(sig));
            if(k<3 || k>pass.pass().duration()-4 || pass.call(k)!=success)return false;
            System.out.println("GAMES "+r+" call "+success+" after "+(now-from)+" ticks in round "+
                TrialPair.round(sig)+" at "+k+" travel "+distance[0]+" crowd "+noticed[0]);
            ring(r);
            check(RingCall.calls(user())==marks && user().totalExperience==reward,
                "call "+r+" flags "+RingCall.calls(user())+" XP "+user().totalExperience);
            return true;
        },460);
        watched|=noticed[0];
        moved|=distance[0]>.69;
    }
    private void twoColours(GamesRoad r,int total){
        watched=false;moved=false;
        server(()->tour(r));
        call(r,false,total==1?0:1,total==1?0:50);
        call(r,true,total,total==1?50:200);
        call(r,true,total,total==1?50:200);
        check(watched && moved,"unresponsive demonstration "+r);
    }

    private String cuff;
    private void story(){
        stopAt(SUN,19,"cuff");
        pick(0);picture("cut_free");leave();
        approach(MOON);
        twoColours(MOON,3);
        stopAt(MOON,8,"star");
        pick(0);picture("backwards");leave();
        stopAt(MOON,11,"clerk");
        pick(2);picture("ringing");
        pick(0);picture("letter");leave();
        server(()->{
            cuff=new GamesVoice(find(MOON,11)).key();
            check(FolkTalk.book(user()).find(cuff)==3,"clerk decides");
        });
        stopAt(MOON,11,"new_rope");leave();
    }
    private void lunch(){
        server(()->user().getFoodData().setFoodLevel(7));
        stopAt(MOON,2,"hot_plate");
        pick(2);picture("cod");leave();
        server(()->{
            check(user().getFoodData().getFoodLevel()==14 && RingCall.ate(user()),"team meal");
            user().getFoodData().setFoodLevel(7);
        });
        stopAt(MOON,3,"tea");
        pick(2);picture("second_meal");leave();
        server(()->check(user().getFoodData().getFoodLevel()==7,"two teams one lunch"));
    }
    private void counter(GamesRoad r,int i){
        var box=r.row().get(i);
        int k=box.bank();
        view(r.name()+"_"+box.trade(),r.x(box.v())+1.311*r.side,2.93,r.z(0)+r.side*1.847*k,
            r.x(box.v()),2.601,r.z(7*k));
    }

    @Override protected void record(){
        prepare();
        approach(SUN);
        twoColours(SUN,1);
        world.getServer().waitFor(s->TrialPair.start(find(SUN,0).game())>0,270);
        stopAt(SUN,0,"yun");
        server(()->check(TrialPair.start(find(SUN,0).game())==0 &&
            TrialPair.start(find(SUN,1).game())==0,"swords lowered for visitor"));
        pick(0);picture("redcap");leave();
        world.getServer().waitFor(s->TrialPair.start(find(SUN,0).game())>0,280);
        stopAt(SUN,28,"guest");
        pick(0);picture("stars");leave();
        stopAt(SUN,14,"fan");pick(0);leave();
        for(int i=0;i<8;i++)counter(SUN,i);
        story();
        lunch();
        time(13917);
        view("blue_night",-618,2.53,84.318,-584,12,84);
        view("blue_mat",-604,3.4,82.849,-599.5,3.376,77);
        view("gold_night",-535,3.624,-84.399,-583,14,-84);
        System.out.println("GAMES no touch, touch, repeat on each gate, single lunch, cuff and resumed practice");
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && mc.level!=null,120);
            again.getServer().runOnServer(server->{
                level=server.overworld();
                check(RingCall.calls(user())==3 && RingCall.ate(user()),"two colours saved");
                check(FolkTalk.book(user()).find(cuff)==3,"thread saved");
            });
            again.getServer().waitFor(s->people(SUN).size()==31 &&
                TrialPair.start(find(SUN,0).game())!=0,320);
            System.out.println("GAMES post and team lunch saved, pair rejoined");
        }
    }
}
