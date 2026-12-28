package dev.wildercord.world.sites;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.oathhold.*;
import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Let the four porters at a junction make their rounds on the normal
 * clock. Take a delivery. Visit the actual apprentice. No actor is
 * teleported, no one gets a parcel or a tick of leave from the test. */
public final class BreadRunTest extends CrewWalkTest {
    private final HashMap<Integer,UUID> actors=new HashMap<>();
    private final HashMap<Integer,Vec3> beside=new HashMap<>();
    private final HashSet<Integer> moving=new HashSet<>(),cries=new HashSet<>();
    private final HashSet<Roundsman.Load> loads=new HashSet<>();
    private int paid,finished;
    private WalkersBook last;
    @Override protected int fieldOfView(){return 53;}
    @Override protected int distance(){return 6;}
    @Override protected int delay(boolean initial){return initial?47:5;}
    private OathholdCitizen get(Roundsman f){
        var p=level.getEntity(actors.get(f.id()));
        check(p instanceof OathholdCitizen a && a.delivery()==f && a.getName().getString().equals(f.name()),"lost "+f);
        return (OathholdCitizen)p;
    }
    private record Focus(int seat,int mode,Vec3 pos,double heading){}
    private void frame(Roundsman f,Focus eye,String name){
        var p=eye.pos;
        double x=p.x-.5,z=p.z-.5;
        double front=f.vertical()?Math.cos(eye.heading):-Math.sin(eye.heading);
        if(Math.abs(front)<.6)front=front<0?-1:1;
        double along=front*(eye.mode==1?4.52:3.64);
        double across=-f.side()*(eye.mode==1?1.839:1.46);
        if(eye.mode==2){
            // At the call they face the houses. The camera rests on
            // the raised apron, looking down the street at an angle.
            across=1.753*f.side();
            along=2.946*(front<0?-1:1);
        }
        boolean hidden=client.computeOnClient(mc->mc.gui.hud.isHidden());
        if(eye.mode==2 && hidden)client.runOnClient(mc->{mc.gui.hud.getChat().clearMessages(false);mc.gui.hud.toggle();});
        try{
            view(name,x+(f.vertical()?across:along),eye.mode==2?3.356:2.316,z+(f.vertical()?along:across),
                x,eye.mode==2?2.58:2.247,z);
        }finally{
            if(eye.mode==2 && hidden)client.runOnClient(mc->mc.gui.hud.toggle());
        }
    }
    private void district(int x,int z,int quarter){
        street("rounds"+quarter,x-48,z-48,x+47,z+47);
        loaded(x,0,z);
        view("cross",x-1.19,2.628,z-3.313,x+2.314,3.538,z+21);
        var four=new Roundsman[]{Roundsman.street(x-24,z),Roundsman.street(x+24,z),
            Roundsman.street(x,z-24),Roundsman.street(x,z+24)};
        server(()->{
            var crowd=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(x-47,168,z-47,x+48,197,z+48));
            var road=new CityFootpath(level,169,x-47,z-47,x+47,z+47).from(x,0,z);
            for(var f:four){
                var a=crowd.stream().filter(c->c.delivery()==f).findFirst().orElseThrow(()->new AssertionError("miss "+f));
                check(f.load().quarter()==quarter && loads.add(f.load()),"voice "+f);
                var p=f.post();
                check(actors.put(f.id(),a.getUUID())==null && a.workplace().equals(new BlockPos(p.lx(),170,p.lz())),"post "+p);
                beside.put(f.id(),a.position());
                for(int i=-19;i<=19;i++)for(int j=-1;j<=1;j++){
                    road.steps(f.x()+(f.vertical()?j:i),0,f.z()+(f.vertical()?i:j));
                }
                var target=GuildHand.assigned(f.nearest(),1).post();
                road.steps(target.lx(),1,target.lz());
            }
            if(quarter==0)paid=user().totalExperience;
        });
        int goal=(quarter+1)*4;
        for(int i=0;i<274 && (moving.size()<goal || cries.size()<goal);i++){
            var eye=world.getServer().computeOnServer(s->{
                long t=level.getGameTime();
                Focus candidate=null;
                for(int n=0;n<4;n++){
                    var f=four[n];
                    var a=get(f);
                    double v=f.vertical()?a.getX()-f.x()-.5:a.getZ()-f.z()-.5;
                    check(Math.abs(a.getY()-170)<.16 && v*f.side()>.41 && v*f.side()<1.264,"kerb "+a.position()+" "+f);
                    if(!a.lighting())continue;
                    if(f.call(t) && f.call(t+13) && !cries.contains(f.id()))
                        return new Focus(n,2,a.position(),Math.toRadians(a.getYRot()));
                    if(!moving.contains(f.id()) && a.position().subtract(beside.get(f.id())).horizontalDistance()>3.9 &&
                        f.step(t).work()<.001 && a.position().subtract(Vec3.atBottomCenterOf(a.workplace())).horizontalDistance()>1.83){
                        var u=f.step(t+4);
                        var k=f.step(t);
                        if(Math.hypot(k.dx()-u.dx(),k.dz()-u.dz())>.27)
                            candidate=new Focus(n,1,a.position(),Math.toRadians(a.getYRot()));
                    }
                }
                return candidate;
            });
            if(eye!=null){
                var f=four[eye.seat];
                if(eye.mode==2)cries.add(f.id());else moving.add(f.id());
                frame(f,eye,(eye.mode==2?"call":"pass")+f.load().ordinal());
            }else client.waitTicks(4);
        }
        check(moving.size()==goal && cries.size()==goal,"arrivals in "+quarter+" "+moving+" calls "+cries);
        view("top",x-22,41,z-27,x,2,z);
        for(var f:four)take(f);
        if(quarter==3){
            var near=world.getServer().computeOnServer(s->level.getEntitiesOfClass(OathholdCitizen.class,
                new AABB(x-48,168,z-48,x+48,178,z+48),a->a.delivery()!=null && !actors.containsKey(a.delivery().id()))
                .stream().map(OathholdCitizen::delivery).findFirst().orElse(null));
            check(near!=null,"one last delivery");
            view("away",near.x(),4.039,near.z(),near.x()+7,2.614,near.z()+3);
            meet(near.name(),"extra_stop",a->a.delivery()==near);
            pick(0);leave();
            server(()->{
                last=WalkersBook.read(user());
                check(last.carrier()==near && last.trades()==16 && last.helped().size()==16,"pending "+last);
                check(user().getInventory().countItem(Items.GOLDEN_APPLE)==2 &&
                    user().getInventory().countItem(Items.GOLDEN_CARROT)==6,"supper for two");
                System.out.println("FREE HOUR "+last+" XP "+paid+" moved "+moving.size()+" calls "+cries.size());
            });
        }
    }
    private void take(Roundsman f){
        int n=f.load().ordinal();
        view("way"+n,f.x()-.41,2.831,f.z(),f.x()+7,3,f.z()+5);
        meet(f.name(),"load_"+n,p->p.delivery()==f);
        pick(0);
        picture("help_"+n);
        leave();
        server(()->check(get(f).offDuty() && WalkersBook.read(user()).carrier()==f,"break "+f));
        if(n%4==0){
            var eye=world.getServer().computeOnServer(s->new Focus(0,3,get(f).position(),Math.toRadians(get(f).getYRot())));
            frame(f,eye,"break"+n);
        }
        var g=GuildHand.assigned(f.nearest(),1);
        view("lane"+n,g.post().lx()+3,3.381,g.post().lz()-4,g.post().lx(),3.18,g.post().lz());
        meet(g.name(),"delivery_"+n,p->p.guildHand()==g);
        pick(4);
        picture("accept_"+n);
        leave();
        paid+=++finished==16?184:32;
        server(()->{
            var b=WalkersBook.read(user());
            check(b.knows(f) && b.carrier()==null && b.trades()==finished && b.helped().size()==finished &&
                paid==user().totalExperience,"handoff "+f+" "+b+" XP "+user().totalExperience);
            check(FolkTalk.book(user()).find("errand/"+f.id())==2,"carrier's memory "+f);
        });
        if(n%4==0){
            view("back"+n,f.x(),3.2,f.z(),f.x()+4,3,f.z()+8);
            meet(f.name(),"gratitude_"+n,p->p.delivery()==f);
            leave();
            server(()->check(FolkTalk.book(user()).find("errand/"+f.id())==3 && user().totalExperience==paid,"follow-up "+f));
        }
    }
    @Override protected void record(){
        time(3100);
        district(-864,-432,0);
        district(144,-528,1);
        server(()->{
            var f=Roundsman.street(144,-552);
            check(f.nearest()==GuildSquare.at(120,-552) && WalkersBook.read(user()).knows(f),
                "The Far Shore received the porter's lamps");
        });
        district(-240,384,2);
        time(13200);
        district(432,432,3);
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && mc.level!=null,388);
            client.waitTicks(46);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                check(last.equals(WalkersBook.read(user())) && paid==user().totalExperience,"lost receipt");
                var f=last.carrier();
                check(level.getEntitiesOfClass(OathholdCitizen.class,user().getBoundingBox().inflate(51),
                    a->a.delivery()==f && a.offDuty()).size()==1,"did not keep the hour");
            });
        }
    }
}
