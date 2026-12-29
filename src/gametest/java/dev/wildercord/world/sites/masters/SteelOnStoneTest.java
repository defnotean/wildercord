package dev.wildercord.world.sites.masters;

import dev.wildercord.aura.world.FencingPass;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.world.sites.StreetSoundRoll;
import java.util.Locale;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;

/** Run the normal school clock. Do not move, slow down, or choose the
 * pupils' actions. The normal suite separately steps through a bout. */
public final class SteelOnStoneTest extends SparringTest {
    private int frame,crosses;
    private long last=-1;
    private int limit;
    @Override protected int fieldOfView(){return 48;}

    private boolean ready(int slot){
        long start=club[slot].matchStart();
        return start>0 && level.getGameTime()-start<2;
    }
    private void take(int slot,StreetSoundRoll roll){
        for(int i=0;i<560 && !world.getServer().computeOnServer(s->ready(slot));i+=2)client.waitTicks(2);
        var actor=club[slot];
        long start=world.getServer().computeOnServer(s->actor.matchStart());
        int first=world.getServer().computeOnServer(s->actor.sparring().rounds());
        check(start>0,"late to class");
        for(int f=0;f<360;f++){
            if(!roll.enabled() && f%6==0)server(this::pairs);
            var tag=String.format(Locale.ROOT,"yard_%04d",frame++);
            if(roll.enabled()){
                client.runOnClient(mc->{
                    var a=(SectMember)mc.level.getEntity(actor.getId());
                    var b=(SectMember)mc.level.getEntity(club[slot+1].getId());
                    if(a==null || b==null || a.matchStart()!=start || b.matchStart()!=start)return;
                    var pass=a.sparring().observed(a);
                    int t=(int)(mc.level.getGameTime()-start);
                    if(pass==null || t<0 || t>pass.duration())return;
                    var beat=pass.cue(t);
                    if(beat!=null && beat.cue()==FencingPass.Cue.CROSS && mc.level.getGameTime()!=last){
                        crosses++;last=mc.level.getGameTime();
                    }
                    roll.render(mc,tag,"yard "+slot+" "+t+" "+pass.style()+" "+a.matchCode()+" "+
                        b.matchCode()+" "+(beat==null?"moving":beat.cue()));
                    limit++;
                });
                roll.throttle();
            }else if(f%12==0)client.takeScreenshot(TestScreenshotOptions.of(tag).disableCounterPrefix());
            client.waitTicks(1);
            if(f%7==0 && world.getServer().computeOnServer(s->actor.matchStart()!=start))break;
        }
        server(()->{
            pairs();
            check(actor.sparring().rounds()==first+1,"interrupted");
            var other=club[slot+1];
            check(actor.sparring().lastTurn()>0 && actor.sparring().lastTurn()==other.sparring().lastTurn(),"different reads");
            var life=dev.wildercord.folk.Life.history(actor);
            var id=dev.wildercord.folk.Life.identity(other);
            check(life.last(id,dev.wildercord.folk.LifeHistory.Event.WON)!=null ||
                life.last(id,dev.wildercord.folk.LifeHistory.Event.DEFEAT)!=null,"lesson not remembered");
            System.out.println("YARD READ "+actor.sparring().lastTurn()+" winner "+actor.sparring().lastWinner());
            System.out.println("SCHOOL YARD "+actor.person()+" "+actor.sparring().rounds()+
                " lessons "+actor.sparring().wins()+" wins "+actor.sparring().contacts()+" contacts");
        });
    }

    private void crossTheFloor(){
        for(int i=0;i<570 && !world.getServer().computeOnServer(s->ready(2));i+=2)client.waitTicks(2);
        var a=club[2];var b=club[3];
        client.waitTicks(23);
        int score=world.getServer().computeOnServer(s->a.sparring().rounds());
        var walker=world.getServer().computeOnServer(s->{
            check(a.matchStart()!=0 && b.matchStart()!=0,"no one to interrupt");
            var v=net.minecraft.world.entity.EntityTypes.VILLAGER.create(level,net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            check(v!=null,"visitor");
            var p=a.position().lerp(b.position(),.5);
            v.snapTo(p.x,p.y,p.z,89,0);
            v.setNoAi(true);
            check(level.addFreshEntity(v),"walker");
            return v;
        });
        client.waitTicks(12);
        client.takeScreenshot(TestScreenshotOptions.of("no_blade").disableCounterPrefix());
        server(()->{
            check(a.matchStart()==0 && b.matchStart()==0,"kept swinging");
            check(a.sparring().rounds()==score && b.sparring().rounds()==score,"false practice");
            check(walker.isAlive() && walker.getHealth()==walker.getMaxHealth(),"hurt walker");
            System.out.println("YARD STOP both "+score+" visitor "+walker.getHealth());
            walker.discard();
        });
        for(int i=0;i<160 && !world.getServer().computeOnServer(s->ready(2));i+=2)client.waitTicks(2);
        server(()->{
            check(a.matchStart()>0 && a.matchStart()==b.matchStart(),"could not resume");
            dev.wildercord.aura.world.PracticeRail.verify(level,a,b);
        });
    }
    @Override protected boolean followAtSpeed(){
        try(var reel=new StreetSoundRoll(client)){
            view("steps",14.27,3.78,3.75,20,3.54,5.45);
            take(0,reel);
            view("angle",31.62,3.48,8.44,27,3.15,5.5);
            take(2,reel);
            if(reel.enabled())check(limit>80 && crosses>=2,"did not observe the crossings "+crosses+" "+limit);
        }
        crossTheFloor();
        return true;
    }
}
