package dev.wildercord.world.sites;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.oathhold.*;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static net.minecraft.world.level.block.Blocks.*;
import java.util.HashMap;

public final class EchoWalkTest extends MasqueWalkTest {
    private final HashMap<Integer,Vec3> first=new HashMap<>();
    private void look(boolean before){
        var box=new AABB(pos(-34,0,-693),pos(34,6,-681));
        var folk=level.getEntitiesOfClass(OathholdCitizen.class,box,n->n.listener()!=null);
        check(folk.size()==24,"listener count "+folk.size());
        int active=0,moved=0;
        for(var who:folk){
            var r=who.listener();
            check(who.getName().getString().contains(r.name()),"identity "+r.name());
            if(before)first.put(r.id(),who.position());
            else if(who.position().distanceTo(first.get(r.id()))>.29)moved++;
            if((who.spectator()&3)>0 && level.getGameTime()-(who.spectator()>>>2)<60)active++;
            check(who.position().distanceTo(Vec3.atBottomCenterOf(who.workplace()))<1.99,"gap "+r.name());
        }
        if(!before){
            System.out.println("ECHO 24 voices, "+moved+" changed stance, "+active+" reacting");
            check(active>=4 && moved>=8,"audience movement");
        }
    }
    private void crossing(){
        var path=new CityFootpath(level,169,-46,-697,46,-666).from(0,0,-688);
        for(var r:Listener.ALL)path.steps(r.post().lx(),1,r.post().lz());
        for(int s:new int[]{-1,1}){
            path.near(33*s,1,-682);
            check(at(33*s,2,-682).is(LECTERN),"route to book");
            check(at(7*s,11,-694).is(OCHRE_FROGLIGHT),"light");
            path.near(39*s,1,-686);
        }
        for(int z=-694;z<=-672;z++)path.steps(0,0,z);
    }
    private void tell(int index,int reply){
        var r=Listener.ALL.get(index);
        meet(r.name(),"note"+index,c->c.getName().getString().contains(r.name()));
        pick(0);
        if(reply==2){
            client.waitTicks(43);
            server(()->check(level.getEntitiesOfClass(OathholdCitizen.class,
                new AABB(pos(-34,0,-693),pos(34,6,-681)),n->n.flight()!=0).isEmpty(),
                "flight before closing the message"));
        }
        picture("answer"+index);
        server(()->check(FolkTalk.book(user()).find("echo/"+r.id())==reply,"stamp "+index));
        leave();
    }
    @Override protected void record(){
        row(-1);
        square(0);
        server(()->{crossing();look(true);});
        client.waitTicks(81);
        server(()->look(false));
        view("stalls",19.5,3.72,-683,-8,6,-687);
        view("people",18,4.524,-681,8,3.642,-689);
        view("front",-3.16,2.697,-685,-14,3.849,-685);
        view("hour",6.221,2.793,-678,22,4.395,-691);
        view("canopy",39.889,3.654,-683,26,6.651,-692);
        view("cross",-28.5,4.271,-689,-5,7.331,-670);
        view("birds",16,23.86,-665,0,3,-689);
        view("seam",0,6.797,-702,0,5.622,-670);
        time(13850);
        tell(0,1);
        tell(12,2);
        client.waitFor(mc->!mc.level.getEntitiesOfClass(OathholdCitizen.class,
            mc.player.getBoundingBox().inflate(33,7,14),e->e.flight()!=0).isEmpty(),41);
        view("launch",13.594,5.022,-678,7,5.576,-684);
        view("bird",7,7.736,-673,4,8.664,-681);
        view("sweep",-1,8.771,-673,0,9.707,-681);
        view("stars",-3,6.862,-699,0,9.843,-680);
        view("flight",-9.628,6.113,-678,-6,7.038,-683);
        view("arrival",-13,4.619,-689,-8,5.921,-684);
        view("faces",-13.191,3.61,-680,-9,3.539,-685);
        view("dusk",5,3.615,-680,23,7.292,-694);
        view("choir",18.514,3.783,-688,-2,7.373,-670);
        view("moon",0,6.627,-697,0,8.249,-670);
        tell(0,1);
        System.out.println("ECHO delivered to Nellie, returned to Leven");
    }
    @Override protected void afterClose(TestWorldSave world){
        try(var resumed=world.open()){
            client.waitFor(mc->mc.player!=null && mc.level!=null,220);
            client.waitTicks(73);
            resumed.getServer().runOnServer(s->{
                level=s.overworld();
                check(FolkTalk.book(user()).find("echo/1")==1 && FolkTalk.book(user()).find("echo/13")==2,
                    "remembered both sides");
                var box=new AABB(pos(-34,0,-693),pos(34,6,-681));
                var people=level.getEntitiesOfClass(OathholdCitizen.class,box,n->n.listener()!=null);
                check(people.size()==24 && people.stream().allMatch(n->n.flight()==0),"listeners on return");
            });
            System.out.println("ECHO 24 listeners reloaded, messages saved, bird at rest");
        }
    }
}
