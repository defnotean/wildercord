package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** Test all the swept space, then observe the actual people doing
 * two jobs on one clock. No teleports or pose overrides on actors. */
public final class EightAddressesTest extends CrewWalkTest {
    private final HashMap<RelayHand,UUID> roll=new HashMap<>();
    private final HashMap<PostHouse,UUID> mounts=new HashMap<>();
    @Override protected int delay(boolean first){return first?52:9;}
    @Override protected int distance(){return 8;}
    private OathholdCitizen citizen(RelayHand f){return (OathholdCitizen)level.getEntity(roll.get(f));}
    private void feet(RelayHand f){
        var h=f.house();
        var p=f.post();
        var centre=pos(p.lx(),p.ly(),p.lz());
        var list=level.getEntitiesOfClass(OathholdCitizen.class,AABB.ofSize(centre,11,4,11),c->c.relay()==f);
        check(list.size()==1,f.name()+" x"+list.size());
        var a=list.getFirst();
        var id=roll.putIfAbsent(f,a.getUUID());
        check(id==null || id.equals(a.getUUID()),"hand changed "+p);
        check(a.workplace().equals(BlockPos.containing(centre)),"moving address "+p);
        check(a.getName().getString().contains(f.name()),"wrong name "+f.name());
        var checked=new HashSet<BlockPos>();
        for(int i=0;i<RelayHand.PERIOD;i++){
            var step=f.step(i);
            for(int side:new int[]{-1,1})for(int end:new int[]{-1,1}){
                var tile=BlockPos.containing(centre.add(step.dx()+side*.324,0,step.dz()+end*.324));
                if(!checked.add(tile))continue;
                var floor=level.getBlockState(tile.below());
                check(floor.isCollisionShapeFullBlock(level,tile.below()) && floor.getFluidState().isEmpty(),
                    "footing "+tile+" "+floor);
                for(int j=0;j<3;j++){
                    var at=tile.above(j);
                    var block=level.getBlockState(at);
                    check(block.getCollisionShape(level,at).isEmpty() && block.getFluidState().isEmpty(),
                        "passage "+at+" "+block);
                }
            }
        }
        check(checked.size()>=4,"short walk "+p);
        if(f.clerk()){
            var pen=AABB.ofSize(pos(h.x(-18,0),h.deck()+1,h.z(-18,0)),7,4,6);
            var horses=level.getEntitiesOfClass(Mob.class,pen,m->m.getType()==EntityTypes.HORSE && m.hasCustomName()
                && h.horse.equals(m.getCustomName().getString()));
            check(horses.size()==1,h.horse+" missing");
            var horse=horses.getFirst();
            var old=mounts.putIfAbsent(h,horse.getUUID());
            check(old==null || old.equals(horse.getUUID()),"horse changed");
        }
    }
    private void checkDrink(PostHouse h){
        var a=(net.minecraft.world.entity.animal.equine.Horse)level.getEntity(mounts.get(h));
        var water=pos(h.x(-15,0),h.deck()+1,h.z(-15,0));
        check(a!=null && a.isEating() && a.distanceToSqr(water)<3.62,
            "missed the drink "+h+" "+(a==null?"absent":a.position()+" "+a.isEating()));
        System.out.println("AT WATER "+h.horse+" drank at "+a.position());
    }
    private void checkWork(RelayHand f){
        var other=f.other();
        server(()->{feet(f);feet(other);});
        var from=new Vec3[2];
        world.getServer().waitFor(s->{
            double t=f.beat(level.getGameTime());
            return t>=142 && t<159 && citizen(f).lighting() && citizen(other).lighting();
        },RelayHand.PERIOD*2);
        server(()->{
            from[0]=citizen(f).position();
            from[1]=citizen(other).position();
        });
        world.getServer().waitFor(s->{
            double t=f.beat(level.getGameTime());
            return t>=202 && t<=234;
        },150);
        server(()->{
            for(int i=0;i<2;i++){
                var g=i==0?f:other;
                var a=citizen(g);
                double dist=a.position().distanceTo(from[i]);
                check(dist>1.646 && abs(a.getY()-169-g.post().ly())<.16,
                    "stalled "+g.name()+" "+dist+" at "+a.position());
                System.out.println("WORK YARD "+g.name()+" walked "+dist+" towards "+(i==0?"the racks":g.house().horse));
            }
        });
    }
    private void turn(RelayHand f,int frame){
        world.getServer().waitFor(s->{
            double t=f.beat(level.getGameTime());
            return t>=frame && t<frame+3 && citizen(f).lighting() && citizen(f.other()).lighting();
        },RelayHand.PERIOD*2);
    }
    private void visit(PostHouse h){
        int x=h.x(0,0),z=h.z(0,0),y=h.deck();
        street("workers_"+h.ordinal(),x-57,z-57,x+57,z+57,true);
        var f=RelayHand.get(1+2*h.ordinal());
        view("yard",h.x(1,-18),y+4.57,h.z(1,-18),x,y+4.848,z);
        loaded(h.x(14,0),y+6,h.z(14,0));
        checkWork(f);
        world.getServer().waitFor(s->{
            double t=f.beat(level.getGameTime());
            return t>=252 && t<=264;
        },RelayHand.PERIOD+30);
        server(()->checkDrink(h));
        view("carriage",h.x(-20,-8),y+4.391,h.z(-20,-8),h.x(-15,0),y+2.921,h.z(-15,0));
        view("books",h.x(14,-7),y+3.523,h.z(14,-7),h.x(14,0),y+2.672,h.z(14,0));
        if(h==PostHouse.SUN){
            turn(f,317);
            roll("sealing",121,(i,t)->{
                double u=i/120.;
                angle(t,15.23-1.26*u,3.993-.475*u,204.442+.277*sin(PI*u),14,2.407+.165*u,206.684);
                if(i==23 || i==48)check(citizen(f).lighting(),"lost clerk");
            });
            turn(f,319);
            roll("watering",281,(i,t)->{
                // A cut through the open side of the shed follows
                // Ilia past the post, then looks down into the trough.
                double a=clamp((i-115)/88.,0.,1.),s=a*a*(3-2*a);
                double c=clamp((i-228)/52.,0.,1.),w=c*c*(3-2*c);
                if(i<121){
                    double b=i/121.;
                    angle(t,-11.274-.934*b,3.354+.461*b,202.47+1.083*b,
                        -12.094-.054*b,2.418+.041*b,206.366+.155*b);
                }else{
                    angle(t,-14.937-.375*s-.091*w,3.567+.976*s+.362*w,
                        206.968-.138*s-.092*w,-12.437-2.616*s-.364*w,
                        2.446-.258*s-.162*w,206.964+1.214*s);
                }
                if(i==224)check(citizen(f.other()).lighting(),"lost groom");
                if(i==264)checkDrink(h);
            });
        }
        view("jugs",h.x(-12,-7),y+3.41,h.z(-12,-7),h.x(-12,0),y+2.644,h.z(-12,0));
        time(17864);
        view("late",h.x(12,-13),y+4.333,h.z(12,-13),h.x(14,0),y+4.913,h.z(14,0));
        time(3010);
    }
    @Override protected void record(){
        for(var h:PostHouse.ALL)visit(h);
        check(new HashSet<>(mounts.values()).size()==4 && new HashSet<>(roll.values()).size()==8,"four teams");
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var next=save.open()){
            client.waitFor(mc->mc.player!=null && Playbill.watching(mc.player)!=null,490);
            var f=RelayHand.get(7);
            next.getServer().runOnServer(s->{level=s.overworld();});
            next.getServer().waitFor(s->citizen(f)!=null && citizen(f.other())!=null,397);
            next.getServer().runOnServer(s->{feet(f);feet(f.other());});
        }
    }
}
