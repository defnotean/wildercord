package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** Visit the causeways in working chunks. Inspect every footfall over
 * a complete circuit and measure the movement of the real residents.
 * Keep the pair at each gate for the longer Sun Road visit. */
abstract class WalkWithStandards extends CrewWalkTest {
    @Override protected int distance(){return 8;}
    @Override protected int fieldOfView(){return 57;}
    @Override protected int delay(boolean first){return first?42:8;}
    protected final HashMap<Integer,UUID> roll=new HashMap<>();
    protected OathholdCitizen citizen(SunBearer f){
        return (OathholdCitizen)level.getEntity(roll.get(f.id()));
    }
    private void feet(SunBearer f){
        var p=f.post();
        var centre=pos(p.lx(),p.ly(),p.lz());
        var list=level.getEntitiesOfClass(OathholdCitizen.class,
            new AABB(centre,centre).inflate(p.tether()+1,1,p.tether()+1),c->c.standard()==f);
        check(list.size()==1,f.name()+" x"+list.size());
        var actor=list.getFirst();
        var id=roll.putIfAbsent(f.id(),actor.getUUID());
        check(id==null || id.equals(actor.getUUID()),"different person at "+p);
        check(actor.workplace().equals(BlockPos.containing(centre)),"moved address "+p);
        check(actor.getName().getString().contains(f.name()),"wrong name "+f.name());
        var checked=new HashSet<BlockPos>();
        for(int i=0;i<f.period();i++){
            var step=f.step(i);
            for(int a:new int[]{-1,1})for(int b:new int[]{-1,1}){
                var tile=BlockPos.containing(centre.add(step.dx()+a*.32,0,step.dz()+b*.32));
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
        check(checked.size()>=f.reach()*2+1,"short crossing "+p);
    }
    protected void checkPair(SunBearer f){
        var other=f.partner();
        server(()->{feet(f);feet(other);});
        var from=new Vec3[2];
        // Catch them in a walking interval. Do not force a particular
        // tick, position, or AI, even after a conversation.
        world.getServer().waitFor(s->{
            double v=f.stop(level.getGameTime());
            return v>=-f.walk()+15 && v< -66 && citizen(f).lighting() && citizen(other).lighting();
        },f.period()*2);
        server(()->{
            from[0]=citizen(f).position();
            from[1]=citizen(other).position();
        });
        client.waitTicks(38);
        server(()->{
            for(int i=0;i<2;i++){
                var g=i==0?f:other;
                var a=citizen(g);
                double dist=a.position().distanceTo(from[i]);
                check(dist>1.2 && abs(a.getY()-169-g.post().ly())<.17,
                    "stalled "+g.name()+" "+dist+" at "+a.position());
                System.out.println("SUN ROAD "+g.dish()+" "+g.name()+" "+g.id()+" "+a.getUUID()+" moved "+dist);
            }
        });
    }
}

public final class SunCircuitTest extends WalkWithStandards {
    @Override protected void afterClose(net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave save){}
    private void section(int first,int last){
        var a=SunBearer.get(first);
        var b=SunBearer.get(last);
        int x=a.across()?a.post().lx():0,z=a.across()?0:a.post().lz();
        int i=a.across()?b.post().lx():0,j=a.across()?0:b.post().lz();
        street("banner"+first,x-41,z-41,i+41,j+41,true);
        for(int id=first;id<=last;id+=2){
            var f=SunBearer.get(id);
            int cx=f.across()?f.post().lx():0,cz=f.across()?0:f.post().lz();
            view("road"+id,cx+(f.across()?19:0),3.37,cz+(f.across()?0:19),cx,3.047,cz);
            loaded(cx,0,cz);
            checkPair(f);
            var track=world.getServer().computeOnServer(s->citizen(f).position());
            double p=track.x-.5,q=track.z-.5;
            view("lamp"+id,p+(f.across()?3.071:4.038),2.731,q+(f.across()?4.038:3.071),p,2.497,q);
            view("reverse"+id,cx-(f.across()?19:0),2.643,cz-(f.across()?0:19),cx,3.167,cz);
        }
    }
    @Override protected void record(){
        time(2356);
        section(5,7);
        section(9,9);
        section(11,13);
        section(15,15);
        section(17,17);
        section(19,19);
        time(14090);
        section(21,21);
        section(23,23);
        section(25,25);
        section(27,27);
        section(29,31);
        check(roll.size()==28 && new HashSet<>(roll.values()).size()==28,"twenty-eight individual marchers");
    }
}
