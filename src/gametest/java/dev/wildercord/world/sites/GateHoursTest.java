package dev.wildercord.world.sites;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.oathhold.*;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.GateHours.Job.*;
import static java.lang.Math.*;

/** Follow real shifts across the two towers. Only the visitor changes
 * position for the camera. Check the book and the crew after reopening. */
public final class GateHoursTest extends CrewWalkTest {
    private final EnumMap<GateHours.Job,UUID> roll=new EnumMap<>(GateHours.Job.class);
    private GateHours person(GateHours.Job job){return GateHours.get(job.ordinal()+1);}
    private OathholdCitizen worker(GateHours.Job job){return (OathholdCitizen)level.getEntity(roll.get(job));}
    @Override protected int delay(boolean first){return first?59:11;}
    @Override protected int distance(){return 8;}
    @Override protected int fieldOfView(){return 65;}

    private void roster(){
        var crowd=level.getEntitiesOfClass(OathholdCitizen.class,
            new AABB(pos(-30,1,212),pos(30,37,236)),c->c.watch()!=null);
        check(crowd.size()==11,"expected eleven at Sovereign Sun, got "+crowd.size());
        var seen=new HashSet<UUID>();
        for(var a:crowd){
            var f=a.watch();
            check(f==person(f.job()),"wrong watch "+f.name());
            var post=f.post();
            check(a.workplace().equals(BlockPos.containing(pos(post.lx(),post.ly(),post.lz()))),"home "+f);
            check(a.getName().getString().contains(f.name()),"name "+f);
            var id=roll.putIfAbsent(f.job(),a.getUUID());
            check(id==null || id.equals(a.getUUID()),"changed job "+f.name());
            check(seen.add(a.getUUID()),"double "+f.name());
        }
        check(roll.size()==11,"incomplete watch");
    }
    private boolean arrived(GateHours.Job role){
        var a=worker(role);
        return a!=null && !a.isSleeping() && a.lighting() &&
            abs(a.getY()-a.workplace().getY())<.15;
    }
    private void crossing(){
        var rope=person(ROPE);
        var roles=GateHours.Job.values();
        double[] length=new double[roles.length];
        var last=new Vec3[roles.length];
        long start=world.getServer().computeOnServer(s->level.getGameTime());
        world.getServer().waitFor(s->{
            long now=level.getGameTime();
            for(var j:roles){
                var a=worker(j);
                int i=j.ordinal();
                var p=a.position();
                if(last[i]!=null)length[i]+=last[i].distanceTo(p);
                last[i]=p;
            }
            double b=rope.beat(now);
            return now-start>448 && b>=330 && b<=334 && arrived(BRASS) && arrived(ROPE) && arrived(DRUM);
        },rope.period()*2+92);
        server(()->{
            for(var j:roles){
                double d=length[j.ordinal()];
                var a=worker(j);
                System.out.println("WATCH "+person(j).name()+" "+d+" at "+a.position());
                check(d>(j.crossing()?19:1.98),"stalled "+j+" "+a.position());
            }
        });
        boolean hidden=client.computeOnClient(mc->mc.gui.hud.isHidden());
        if(hidden)client.runOnClient(mc->{mc.gui.hud.getChat().clearMessages(false);mc.gui.hud.toggle();});
        try{
            roll("winding",213,(i,t)->{
                double p=i/212.;
                angle(t,-.213+.451*p,27.48+.366*p,226.443-.141*sin(PI*p),
                    -.163*sin(PI*2*p),27.853-.141*p,223.792);
                if(i==61 || i==119 || i==182){
                    check(arrived(BRASS) && arrived(ROPE) && arrived(DRUM),"watch absent "+i);
                    double gap=worker(BRASS).distanceTo(worker(ROPE));
                    check(abs(gap-2.28)<.07,"gate meeting "+gap);
                    var speaker=i==61?ROPE:i==119?BRASS:DRUM;
                    check(person(speaker).call(t)>.9,"missed call "+speaker+" at "+rope.beat(t));
                }
            });
        }finally{if(hidden)client.runOnClient(mc->mc.gui.hud.toggle());}
    }
    @Override protected void exposure(String title,int i,long t){
        if(i!=61 && i!=119 && i!=182)return;
        var job=i==61?ROPE:i==119?BRASS:DRUM;
        client.runOnClient(mc->{
            var actor=(OathholdCitizen)mc.level.getEntity(roll.get(job));
            check(actor!=null && actor.watch()==person(job),"lost "+job);
            check(dev.wildercord.client.oathhold.OathholdCitizenRenderer.inEarshot(actor),
                "quiet "+job+" "+mc.player.getEyePosition()+" to "+actor.getEyePosition()+
                " on duty "+actor.lighting()+" hud hidden "+mc.gui.hud.isHidden()+" screen "+mc.gui.screen());
        });
    }
    private int heard(GateHours.Job job){return FolkTalk.book(user()).find("tower/"+person(job).id());}
    private void ask(GateHours.Job role,String title,int choice,int expect){
        var f=person(role);
        meet(f.name(),title,c->c.watch()==f);
        pick(choice);
        picture(title+"_reply");
        server(()->{
            check(FolkTalk.listening(user(),worker(role)),"interrupted "+role);
            check(heard(role)==expect,"watch book "+title+" got "+heard(role));
        });
        leave();
        world.getServer().waitFor(s->!FolkTalk.listening(user(),worker(role)) && arrived(role),203);
    }
    private boolean resting(GateHours.Job job){
        var a=worker(job);
        var bed=person(job).pillow(a.workplace());
        return a.isSleeping() && bed.equals(a.getSleepingPos().orElse(null)) &&
            level.getBlockState(bed).getValue(BedBlock.OCCUPIED);
    }
    private void change(int hour,GateHours.Job sleep,GateHours.Job up,String picture){
        time(hour);
        world.getServer().waitFor(s->{
            if(level.getGameTime()%72==0)
                System.out.println("SHIFT "+hour+" "+worker(sleep).position()+" "+worker(up).position());
            for(var slot:new GateHours.Job[]{sleep,up}){
                var a=worker(slot);
                if(!a.isSleeping())check(a.getY()<a.workplace().getY()+.91,"on table "+slot+" "+a.position());
            }
            return resting(sleep) && arrived(up);
        },484);
        client.waitFor(mc->mc.level.getEntity(roll.get(sleep)) instanceof OathholdCitizen a &&
            a.isSleeping() && a.getBedOrientation()==person(sleep).head(),91);
        int side=sleep==COOK?-1:1;
        view(picture,22.781*side,11.944,224.24,25.29*side,10.681,225.878);
        server(()->check(resting(sleep),"pillow "+sleep));
    }
    @Override protected void record(){
        street("watch",-51,174,51,274,true);
        time(1100);
        view("arch",.45,27.664,226.793,0,27.348,224);
        loaded(-19,25,224);
        client.waitFor(mc->Playbill.gateView(mc.player)!=null,180);
        server(this::roster);
        crossing();
        world.getServer().waitFor(s->person(COOK).visit(level.getGameTime())>.95 && arrived(COOK),508);
        view("supper",-15.34,11.63,222.93,-19,11.412,224);
        ask(COOK,"trout_directions",1,0);
        ask(COOK,"trout_mira",0,1);
        ask(SWORD,"trout_clara",0,1);
        ask(COOK,"trout_spoon",3,2);
        change(6400,COOK,LINEN,"noon");
        change(17900,LINEN,COOK,"night");
        view("cook",-16.582,11.673,222.281,-18.81,11.351,224.541);
        time(22500);
        world.getServer().waitFor(s->arrived(COOK) && arrived(LINEN),458);
        view("washing",14.76,11.98,226.19,18.82,11.421,224);
        server(this::roster);
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var next=save.open()){
            client.waitFor(mc->mc.player!=null && Playbill.gateView(mc.player)!=null,490);
            next.getServer().runOnServer(s->{level=s.overworld();});
            next.getServer().waitFor(s->roll.values().stream().allMatch(id->level.getEntity(id)!=null),419);
            next.getServer().runOnServer(s->{
                roster();
                check(heard(COOK)==2 && heard(SWORD)==1 && heard(DRUM)==0,"the sisters' story after reload");
            });
        }
    }
}
