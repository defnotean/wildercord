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
            System.out.println("SCHOOL YARD "+actor.person()+" "+actor.sparring().rounds()+
                " lessons "+actor.sparring().wins()+" wins "+actor.sparring().contacts()+" contacts");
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
        return true;
    }
}
