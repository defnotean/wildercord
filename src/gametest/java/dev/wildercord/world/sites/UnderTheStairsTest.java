package dev.wildercord.world.sites;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.oathhold.*;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.BellHouse.*;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Walk the original flights and the new cross passages in the same
 * city, with all construction passes enabled. Follow naturally spawned
 * people, ask both witnesses and open the same save a second time. */
public final class UnderTheStairsTest extends CrewWalkTest {
    private final HashMap<Integer,UUID> identities=new HashMap<>();
    @Override protected int delay(boolean first){return first?53:9;}
    @Override protected int distance(){return 9;}
    @Override protected int fieldOfView(){return 65;}

    private void road(int s){
        int x=s*287;
        street(s<0?"wages":"lace",x-28,-94,x+28,94,true);
        time(2848);
        view("walk",x,2.53,-52,x,2.427,-64);
        view("side",x+1.724*s,3.664,47,x,1.993,61);
        view("centre",x,2.63,.871,x,2.67,-21);
        track(s,true);
    }
    private void route(int s){
        int x=197*s;
        var route=new CityFootpath(level,169,x-25,-219,x+25,-45).from(x,0,-198);
        for(var b:BellHouse.ALL)if(b.side==s){
            for(int z=-8;z<=8;z++)for(int u=-2;u<=2;u++)route.steps(b.x(u),0,b.z(z));
            route.steps(b.x(-5),0,b.z);
            check(level.getBlockState(BlockPos.containing(pos(b.x(-3),3,b.z))).isAir(),"talk beneath "+b);
            route.steps(b.x(-16),16,b.z);
            check(level.getBlockState(BlockPos.containing(pos(b.x(-4),1,b.z))).is(LODESTONE),"anvil "+b);
            check(level.getBlockState(BlockPos.containing(pos(b.x(-6),5,b.z))).is(GOLD_BLOCK),"beam "+b);
        }
        for(int i=199;i<=213;i++)for(int t=-216;t<=-215;t++)route.steps(i*s,0,t);
        route.steps(206*s,0,-212);
        if(s<0)for(int row:BellHouse.WALK)route.steps(-180,16,row);
    }
    private OathholdCitizen worker(BellFoundry f){
        var id=identities.get(f.id());
        return id==null?null:(OathholdCitizen)level.getEntity(id);
    }
    private List<BellFoundry> local(int s,boolean road){
        return BellFoundry.ALL.stream().filter(f->f.job().road()==road && f.post().lx()*s>0).toList();
    }
    private void neighbours(int s,boolean road){
        int x=(road?287:197)*s,z=road?0:-129;
        var group=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(x-28,0,z-93),pos(x+28,24,z+93)),
            a->a.founder()!=null);
        var jobs=new HashSet<BellFoundry>();
        for(var a:group){
            var f=a.founder();
            check(jobs.add(f),"double "+f.name());
            var id=identities.putIfAbsent(f.id(),a.getUUID());
            check(id==null || id.equals(a.getUUID()),"changed identity "+f);
            var p=f.post();
            check(a.workplace().equals(BlockPos.containing(pos(p.lx(),p.ly(),p.lz()))),"workplace "+f);
            check(a.getName().getString().contains(f.name()),"name "+a.getName().getString());
        }
        for(var f:local(s,road))check(jobs.contains(f),"missing "+f);
    }
    private void track(int s,boolean road){
        var people=local(s,road);
        int z=road?0:-129,x=(road?287:197)*s;
        view("follow",x,road?4.17:26,z,x,3.527,z-25);
        loaded(x,0,z-71);loaded(x,0,z+71);
        server(()->{
            neighbours(s,road);
            if(!road)route(s);
            var path=new CityFootpath(level,169,x-28,z-93,x+28,z+93).from(x,0,road?0:-198);
            var toes=new HashSet<BlockPos>();
            for(var f:people){
                var p=f.post();
                for(int t=0;t<f.period();t++){
                    var q=f.step(t);
                    for(double a:new double[]{-.341,.341})for(double b:new double[]{-.341,.341}){
                        var at=BlockPos.containing(.5+p.lx()+a+q.dx(),p.ly()-1,.5+p.lz()+b+q.dz());
                        if(toes.add(at))path.steps(at.getX(),at.getY(),at.getZ());
                    }
                }
            }
            System.out.println("ARCADE "+s+" road "+road+" feet "+toes.size());
        });
        var last=new Vec3[47];
        var length=new double[47];
        var heard=new HashSet<Integer>();
        long start=world.getServer().computeOnServer(server->level.getGameTime());
        world.getServer().waitFor(server->{
            long now=level.getGameTime();
            for(var f:people){
                var c=worker(f);
                check(c!=null,"unloaded "+f);
                int id=f.id();
                var at=c.position();
                if(last[id]!=null)length[id]+=last[id].distanceTo(at);
                last[id]=at;
                var other=worker(f.other());
                if(c.lighting() && other.lighting() && f.call(now)>.71 && c.distanceToSqr(other)<3.42*3.42)
                    heard.add(id);
            }
            return now-start>411 && people.stream().allMatch(f->length[f.id()]>=3.07 && heard.contains(f.id())) ||
                now-start>948;
        },995);
        server(()->{
            for(var f:people){
                var a=worker(f);
                check(length[f.id()]>3.02 && heard.contains(f.id()),
                    "quiet "+f+" walked "+length[f.id()]+" met "+heard.contains(f.id())+" at "+a.position());
            }
            System.out.println("ARCADE "+s+" road "+road+" speakers "+heard.size());
        });
    }
    private void visit(BellHouse b){
        int x=b.x(0),z=b.z,s=b.side;
        time(2420);
        view(b.name()+"_entry",x-2.518*s,2.678,z-13.863,x-2.234*s,5.292,z-.38);
        view(b.name()+"_vault",x+.433*s,2.479,z+6.984,x-2.085*s,3.377,z);
        view(b.name()+"_bronze",x-.631*s,2.456,z+1.276*s,x-5.149*s,2.887,z-.757*s);
        view(b.name()+"_high",x+16*s,18.414,z-11.3,x-5*s,4.511,z);
        if(b.bank()<0){
            view("yard",205.553*s,2.51,-208.13,205.847*s,4.273,-214.482);
            view("keys",203.347*s,2.92,-212.214,205.357*s,2.798,-215.331);
        }
        time(16700);
        view(b.name()+"_lamps",x+2.084*s,2.712,z-12.34,x-2.24*s,4.65,z-2.02);
    }
    private void interview(int id,int choice,int saved,String tag){
        var f=BellFoundry.get(id);
        meet(f.name(),tag,c->c.founder()==f);
        pick(choice);picture(tag+"_reply");
        server(()->check(recorded(f)==saved,"decision "+f.name()+" "+recorded(f)));
        leave();
    }
    private int recorded(BellFoundry f){return FolkTalk.book(user()).find("bronze/"+f.pair());}
    private void cast(){
        time(3406);
        var f=BellFoundry.get(1);
        world.getServer().waitFor(server->{
            double b=f.beat(level.getGameTime());
            return b>=183 && b<=186 && worker(f).lighting() && worker(f.other()).lighting();
        },1140);
        boolean hidden=client.computeOnClient(mc->mc.gui.hud.isHidden());
        if(hidden)client.runOnClient(mc->{mc.gui.hud.getChat().clearMessages(false);mc.gui.hud.toggle();});
        try{
            roll("brass",233,(i,t)->{
                double u=i/232.;
                angle(t,-193.424+.744*u,2.694+.212*u,-200.733+.123*sin(PI*u),
                    -192.894-.221*u,2.564+.066*u,-197.991);
                if(i==68 || i==124 || i==178){
                    var a=worker(f);var b=worker(f.other());
                    check(a.lighting() && b.lighting() && a.distanceToSqr(b)<5.37,"late meeting "+i);
                    var speaker=i==124?f.other():f;
                    check(speaker.call(t)>.9,"missed "+speaker+" at "+f.beat(t));
                }
            });
        }finally{if(hidden)client.runOnClient(mc->mc.gui.hud.toggle());}
        interview(1,1,0,"brass_directions");
        interview(1,0,1,"tamsin");
        interview(2,0,3,"gregor");
        interview(1,0,4,"brass_name");
        var other=BellFoundry.get(2);
        meet(other.name(),"brass_remember",c->c.founder()==other);
        leave();
    }
    private void stair(int s){
        int x=197*s;
        street(s<0?"wren":"heron",x-38,-241,x+38,-17,true);
        track(s,false);
        if(s<0){
            time(4208);
            view("walk",-178.076,18.628,-156.824,-179.771,19.368,-145.376);
            view("portrait",-178.067,18.572,-146.446,-182.453,19.273,-148.191);
            time(18929);
            view("gold",-179.078,18.718,-166.482,-180.412,19.318,-148.671);
        }
        visit(s<0?MOTH:LILY);
        visit(s<0?WREN:HERON);
        if(s<0)cast();
    }
    @Override protected void record(){
        road(-1);road(1);
        stair(1);stair(-1);
        server(()->check(identities.size()==46 && new HashSet<>(identities.values()).size()==46,"street census"));
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var next=save.open()){
            client.waitFor(mc->mc.level!=null && mc.player!=null,420);
            next.getServer().runOnServer(s->level=s.overworld());
            var f=BellFoundry.get(1);
            next.getServer().waitFor(s->worker(f)!=null && worker(f.other())!=null,290);
            next.getServer().runOnServer(s->{
                check(worker(f).founder()==f && worker(f.other()).founder()==f.other(),"after reload");
                check(recorded(f)==4 && recorded(f.other())==4 && recorded(BellFoundry.get(3))==0,
                    "who remembers the Wren");
            });
        }
    }
}
