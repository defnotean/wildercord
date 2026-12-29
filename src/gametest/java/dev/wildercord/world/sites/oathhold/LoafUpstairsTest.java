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
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.phys.Vec3;

import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.folk.LifeHistory.NONE;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.BAKER_COOK;
import static dev.wildercord.world.sites.oathhold.TwoLoaves.loaves;

/** The owner buys the loaf on an ordinary shopping break. Both bakers
 * then have to walk home before either person can share it. No route,
 * item, agreement, schedule or memory is supplied by this test. */
public class LoafUpstairsTest extends CrewWalkTest {
    protected enum Supper { SHARE, TOGETHER, QUIET, NO_ANSWER, INTERRUPT }
    protected Supper supper(){return Supper.SHARE;}
    private boolean advised(){return supper()==Supper.SHARE || supper()==Supper.QUIET;}
    private boolean together(){return supper()==Supper.SHARE || supper()==Supper.TOGETHER;}
    private boolean accepted(){return together() || supper()==Supper.INTERRUPT;}
    private String frame(String label){
        return supper()==Supper.SHARE?label:supper().name().toLowerCase(java.util.Locale.ROOT)+"_"+label;
    }
    private static final UUID IVOR=new UUID(5601,10),GISELLE=new UUID(5602,48);
    private OathholdCitizen ivor,giselle;
    private UUID player;
    private final Walk left=new Walk(),right=new Walk();
    private int bread,purchases,bites,contact=-1;
    private boolean near,matched;
    private long asked=-1,answered=-1;
    private boolean questionHeard,replyHeard;
    @Override protected int distance(){return 8;}
    @Override protected int fieldOfView(){return 69;}
    @Override protected int delay(boolean first){return first?51:7;}

    private static final class Walk {
        private Vec3 last;
        double length,biggest;
        void see(OathholdCitizen p){
            var there=p.position();
            if(p.day().road()==1 && !p.isSleeping() && last!=null){
                double step=there.distanceTo(last);
                biggest=Math.max(biggest,step);
                length+=step;
            }
            last=p.isSleeping()?null:there;
        }
    }
    private OathholdCitizen baker(int z,UUID id){
        var post=BlockPos.containing(pos(-26,1,z));
        var p=OathholdContent.CITIZEN.create(level,EntitySpawnReason.STRUCTURE);
        p.setUUID(id);
        p.configure(BAKER_COOK,-26,1,z,post,5);
        p.snapTo(post.getX()+.5,post.getY(),post.getZ()+.5,0,0);
        p.finalizeSpawn(level,level.getCurrentDifficultyAt(post),EntitySpawnReason.STRUCTURE,null);
        check(level.addFreshEntity(p) && p.ordinary() && loaves(p.getInventory())==0,"baker "+post);
        var bed=p.day().home().bed(post);
        check(level.getBlockState(bed).getBlock() instanceof BedBlock,"bed "+bed);
        return p;
    }
    private String report(OathholdCitizen p){
        var day=p.day();
        var w=day.market;
        return p.neighbourName()+" "+p.position()+" "+day.goal()+" "+day.road()+" step "+day.feet.index()+
            " "+day.pause()+" bread "+loaves(p.getInventory())+" "+day.supper+
            (w==null?"":" "+w.venue()+" held "+w.held()+" returning "+w.headingHome());
    }
    private String report(){
        return level.getOverworldClockTime()+" "+report(ivor)+" and "+report(giselle)+
            " walked "+left.length+" and "+right.length+" purchases "+purchases+" bites "+bites+" contact "+contact;
    }
    private void observe(){
        left.see(ivor);right.see(giselle);
        if(ivor.day().question!=null && giselle.day().question==ivor.day().question){
            long a=ivor.doorstep(),b=giselle.doorstep();
            boolean pair=BreadPass.matched(a,b,ivor.getId(),giselle.getId()) &&
                ivor.hasLineOfSight(giselle) && giselle.hasLineOfSight(ivor);
            if(asked<0){
                asked=level.getGameTime();
                questionHeard=pair && BreadPass.turn(a)==BreadPass.Turn.SPEAK && giselle.day().supper==null &&
                    Life.history(ivor).last(Life.identity(giselle),PROMISE)==null;
            }
            if(answered<0 && agreed()){
                answered=level.getGameTime();
                replyHeard=pair && BreadPass.turn(b)==BreadPass.Turn.SPEAK &&
                    Life.history(ivor).last(Life.identity(giselle),PROMISE)!=null;
            }
        }
        int n=loaves(ivor.getInventory());
        if(n>bread)purchases+=n-bread;
        if(n<bread){
            bites+=bread-n;
            var a=ivor.doorstep();
            var b=giselle.doorstep();
            contact=BreadPass.age(a,level.getGameTime());
            matched=BreadPass.passing(a) && BreadPass.matched(a,b,ivor.getId(),giselle.getId());
            near=BreadPass.inReach(ivor.position().subtract(giselle.position())) &&
                ivor.hasLineOfSight(giselle) && giselle.hasLineOfSight(ivor);
            System.out.println("HEEL bite "+report()+" matched "+matched+" within reach "+near);
        }
        bread=n;
    }
    private void until(int ticks,String why,BooleanSupplier ready){
        for(int t=0;t<ticks;t+=4){
            if(world.getServer().computeOnServer(s->ready.getAsBoolean()))return;
            client.waitTicks(4);
        }
        server(()->check(ready.getAsBoolean(),why+" "+report()));
    }
    private String page(){
        return client.computeOnClient(mc->((ConversationScreen)mc.gui.screen()).getNarrationMessage().getString());
    }
    private boolean agreed(){
        return ivor.day().supper!=null && ivor.day().supper.matches(giselle.day().supper,IVOR,GISELLE);
    }
    private void memory(){
        var bought=ivor.day().supper;
        check(bought!=null && bought.adviser().equals(advised()?player:NONE),"wrong adviser "+bought);
        if(!together()){
            check(Life.history(ivor).last(player,KEPT)==null &&
                Life.history(ivor).last(GISELLE,KEPT)==null,"false shared memory");
            if(supper()==Supper.NO_ANSWER){
                check(bought.state()==LastHeel.LOOK && Life.history(ivor).last(GISELLE,PROMISE)==null &&
                    loaves(ivor.getInventory())==1,"unanswered promise "+bought);
            }else{
                check(bought.state()==LastHeel.ALONE && loaves(ivor.getInventory())==0,
                    "didn't eat alone "+bought);
            }
            return;
        }
        var invited=giselle.day().supper;
        check(invited!=null && bought.ticket()==invited.ticket() &&
            bought.state()==LastHeel.SHARED && invited.state()==LastHeel.SHARED &&
            invited.adviser().equals(NONE),"private outcome "+report());
        var witness=Life.history(ivor).last(player,KEPT);
        check(advised()?witness!=null && witness.witness().equals(Life.identity(giselle)) &&
            witness.subject().equals("the heel with Giselle"):witness==null,"wrong credit "+witness);
        check(Life.history(ivor).last(Life.identity(giselle),KEPT)!=null &&
            Life.history(giselle).last(Life.identity(ivor),FED)!=null,"lost promise "+report());
        check(loaves(ivor.getInventory())==0 && loaves(giselle.getInventory())==0,"extra bread "+report());
    }
    @Override protected void record(){
        place(frame("loaf_upstairs"),-125,589,-10,631,c->{
            OathholdTerrain.prepareChunk(c);
            OathholdFortifications.build(c);
            OathholdInnerCore.build(c);
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdSectorPiece.homes(c);
        });
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        time(8380);
        view("stalls",-29.4,2.62,616.6,-26.3,2.0,614);
        loaded(-26,0,614);
        server(()->{
            player=user().getUUID();
            if(!advised())user().setGameMode(GameType.SURVIVAL);
            giselle=baker(614,GISELLE);
            ivor=baker(609,IVOR);
            check(ivor.day().home().friend()==giselle.day().home() &&
                ivor.neighbourName().startsWith("Ivor") && giselle.neighbourName().startsWith("Giselle"),report());
        });
        var active=new AtomicReference<>(this);
        ServerTickEvents.END_SERVER_TICK.register(s->{
            var test=active.get();
            if(test!=null && test.level.getServer()==s)test.observe();
        });
        try{
            world.getServer().runCommand("gamerule advance_time true");
            until(470,"no purchase",()->ivor.day().market!=null && ivor.day().market.atStop() && bread==1);
            server(()->{
                var w=ivor.day().market;
                check(w.venue().kind()==MarketHours.Stop.BREAD && w.venue().target().equals(GISELLE) &&
                    ivor.hasLineOfSight(giselle) && ivor.day().supper!=null,"wrong counter "+report());
                System.out.println("HEEL paid "+report());
            });
            if(advised()){
                meet("Ivor",frame("market_loaf"),m->IVOR.equals(m.getUUID()),true);
                pick(0);
                check(page().contains("heel"),page());
                pick(supper()==Supper.QUIET?1:0);
                check(page().contains(supper()==Supper.QUIET?"quiet":"landing"),page());
                picture(frame("market_neighbour"));
                server(()->check(!ivor.day().market.join(user(),2),"advice replay"));
                leave();
            }
            if(supper()!=Supper.QUIET){
                until(123,"no question",()->asked>=0);
                if(advised())view("question",-29.41,2.62,616.3,-26.6,2.1,613.8);
                else{client.waitTicks(10);picture(frame("question"));}
                server(()->check(questionHeard && !agreed(),"signed before reply "+report()));
                if(supper()==Supper.NO_ANSWER){
                    meet("Giselle",frame("at_work"),m->GISELLE.equals(m.getUUID()),true);
                    client.waitTicks(CounterAsk.REPLY+9);
                    server(()->{
                        check(answered<0 && ivor.day().question==null && giselle.day().question==null &&
                            giselle.day().supper==null && bread==1 && purchases==1 && bites==0,report());
                        memory();
                        System.out.println("HEEL no answer "+report());
                    });
                    leave();
                    return;
                }
                until(108,"no reply",this::agreed);
                if(advised())view("offer",-29.41,2.62,616.3,-26.6,2.1,613.8);
                else{client.waitTicks(10);picture(frame("offer"));}
                server(()->check(replyHeard && answered-asked==CounterAsk.REPLY,
                    "reply clock "+asked+" "+answered+" "+report()));
            }
            until(660,"no return",()->ivor.day().market==null && PostNews.atPost(ivor));
            server(()->{
                user().setGameMode(GameType.SPECTATOR);
                check(ivor.day().supper.adviser().equals(advised()?player:NONE) && bread==1,report());
                check(agreed()==accepted() && (Life.history(ivor).last(Life.identity(giselle),PROMISE)!=null)==accepted() &&
                    (Life.history(giselle).last(Life.identity(ivor),INVITED)!=null)==accepted(),"wrong promise "+report());
                if(!accepted())check(asked<0 && giselle.day().supper==null,"ignored quiet choice "+report());
                System.out.println("HEEL "+supper()+" "+report());
            });
            // Skip only the uneventful remainder of the working shift.
            time(13533);
            until(363,"neither left",()->ivor.day().road()==1 && (!accepted() || giselle.day().road()==1));
            until(453,"still at work",()->ivor.day().feet.index()>33);
            view("across",-68.22,2.62,610.25,-63,2.04,609);
            until(698,"no stairs",()->ivor.day().feet.index()>96);
            view("stairs",-107.23,3.2,607.47,-110,2.72,606.64);
            if(accepted()){
                until(427,"no upper stairs",()->ivor.day().feet.index()>110);
                view("landing",-106.15,12.62,605.26,-104.5,12.17,603.4);
                server(()->user().setGameMode(GameType.SURVIVAL));
                until(614,"missed landing",()->ivor.day().table!=null);
                client.waitTicks(9);picture(frame("hello"));
                if(supper()==Supper.INTERRUPT){
                    meet("Giselle",frame("landing"),m->GISELLE.equals(m.getUUID()),true);
                    server(()->check(ivor.day().table==null && giselle.day().table==null &&
                        giselle.day().supper.state()==LastHeel.MISSED && bites==0 && bread==1,report()));
                    leave();
                }else{
                    until(127,"no answer upstairs",()->BreadPass.turn(giselle.doorstep())==BreadPass.Turn.SPEAK);
                    client.waitTicks(8);picture(frame("reply"));
                    server(()->user().setGameMode(GameType.SPECTATOR));
                    until(221,"no offer",()->BreadPass.passing(ivor.doorstep()));
                    view("share",-106.57,12.52,605.39,-104.5,12.04,603.36);
                }
            }else{
                until(613,"no supper alone",()->ivor.day().seatedSince!=0);
                view("quiet",-106.57,12.52,605.39,-103,12.04,603.36);
            }
            until(together()?47:159,"no bite",()->bites>0);
            server(()->{
                check(purchases==1 && bites==1,report());
                check(together()?matched && near && contact==BreadPass.CONTACT:!matched,report());
                memory();
            });
            view("crumbs",-106.44,12.62,605.75,-104.5,12.1,603.44);
            until(412,"missed beds",()->ivor.isSleeping() && (!accepted() || giselle.isSleeping()));
            server(()->{
                for(var p:new OathholdCitizen[]{ivor,giselle}){
                    if(p==giselle && !accepted())continue;
                    var bed=p.day().home().bed(p.workplace());
                    check(p.getSleepingPos().orElseThrow().equals(bed) &&
                        level.getBlockState(bed).getValue(BedBlock.OCCUPIED),"wrong room "+report());
                }
                check(left.length>119 && left.biggest<1.86 && (!accepted() || right.length>121 && right.biggest<1.86) &&
                    purchases==1 && bites==1,"missed walk "+report());
                System.out.println("HEEL home "+report()+" largest steps "+left.biggest+" "+right.biggest);
            });
        }finally{
            active.set(null);
            world.getServer().runCommand("gamerule advance_time false");
        }
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var opened=save.open()){
            world=opened;
            var s=world.getServer();
            s.waitFor(server->server.overworld().getEntity(IVOR)!=null &&
                (!accepted() || server.overworld().getEntity(GISELLE)!=null),384);
            s.runOnServer(server->{
                level=server.overworld();
                ivor=(OathholdCitizen)level.getEntity(IVOR);
                giselle=(OathholdCitizen)level.getEntity(GISELLE);
                memory();
            });
            if(!advised())return;
            client.waitTicks(24);
            int next=s.computeOnServer(server->{
                var h=ivor.day().hours();
                return (int)((h.date(level.getOverworldClockTime())+1)*CityHours.DAY+h.dawn()+43);
            });
            time(next);
            until(96,"never woke",()->!ivor.isSleeping());
            meet("Ivor",frame("morning_hello"),m->IVOR.equals(m.getUUID()),true);
            pick(0);
            check(together()?page().contains("Giselle") && page().contains("crumbs"):
                page().contains("myself"),page());
            picture(frame("morning_heel"));
            System.out.println("HEEL remembered "+page());
            leave();
            server(this::memory);
        }
    }
}
