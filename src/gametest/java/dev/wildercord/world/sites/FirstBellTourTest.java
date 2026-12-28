package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.HashMap;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import static java.lang.Math.*;

/** Walk the two restored streets, listen to the people, and check
 * against the actual city underneath every foot and paw. */
public final class FirstBellTourTest extends CrewWalkTest {
    private final HashMap<Integer,UUID> staff=new HashMap<>();
    private static final BlockPos HOME=new BlockPos(0,169,0);
    @Override protected int fieldOfView(){return 61;}
    @Override protected int distance(){return 8;}
    @Override protected int delay(boolean first){return first?74:21;}
    private void paw(String name,double x,int y,double z){
        var foot=HOME.offset((int)round(x),y,(int)round(z));
        check(level.hasChunkAt(foot) && !level.getBlockState(foot.below()).getCollisionShape(level,foot.below()).isEmpty(),
            "floor under "+name+" at "+foot);
        check(level.getBlockState(foot).getCollisionShape(level,foot).isEmpty(),"blocked "+name+" at "+foot);
    }
    private void crew(boolean bread){
        for(var f:RescueCrew.ALL)if(f.bakery()==bread){
            var b=f.post();
            var pos=HOME.offset(b.lx(),b.ly(),b.lz());
            var group=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos).inflate(9,5,9),a->a.firstBell()==f);
            check(group.size()==1,"post "+f.name()+" count "+group.size());
            var c=group.getFirst();
            check(c.getName().getString().contains(f.name()) && pos.equals(c.workplace()),f.name());
            check(c.getUUID().equals(staff.computeIfAbsent(f.id(),k->c.getUUID())),f.name()+" replaced");
            for(int i=0;i<320;i+=3){
                var p=f.step(i);
                paw(f.name(),b.lx()+p.dx(),1,b.lz()+p.dz());
            }
        }
        for(var dog:PupTrot.values())if((dog==PupTrot.TEACAKE)==bread){
            for(int i=0;i<dog.period;i++){
                var p=dog.at(i);
                paw(dog.toString(),p.x(),dog==PupTrot.PECAN?2:1,p.z());
            }
        }
        System.out.println("ROPE DOGS staff "+staff+" on "+(bread?"bread run":"first bell"));
    }
    private void ask(int id,String tag,int choice){
        var f=RescueCrew.get(id);
        meet(f.name(),tag,a->a.firstBell()==f);
        pick(choice);picture(tag+"_reply");leave();
    }
    private void inside(boolean bread){
        loaded(bread?580:19,1,bread?-279:-27);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,286);
        server(()->crew(bread));
    }
    @Override protected void record(){
        street("knotshop",530,-325,623,-219,true);
        time(3414);
        view("wheat",576.267,2.625,-287.767,577.568,5.336,-276.256);
        inside(true);
        view("deck",573.829,2.767,-284.628,580.721,3.775,-276.628);
        view("jo",578.115,2.651,-280.449,581.636,2.253,-278.997);
        view("lamp",575.219,2.051,-273.838,577.817,2.921,-281.979);
        ask(4,"butter",0);ask(5,"ruby",1);ask(6,"crumb",0);
        time(13866);
        view("crust",576.163,2.668,-285.222,579.659,3.691,-272.623);
        view("baskets",573.97,2.21,-269.121,577.897,3.301,-275.436);
        street("firstbell",-38,-78,79,18,true);
        time(3011);
        view("sun",31.048,3.315,-26.912,17.312,6.952,-26.585);
        inside(false);
        view("south",28.899,2.633,-19.554,17.321,5.167,-27.349);
        view("rope",28.133,2.521,-25.333,23.316,2.334,-28.121);
        view("tag",22.387,2.633,-25.889,18.467,2.791,-26.754);
        view("mat",20.391,2.438,-30.986,18.022,2.556,-31.487);
        view("counter",16.259,2.674,-30.914,19.958,2.477,-26.522);
        ask(1,"fen",0);ask(2,"cass",2);ask(3,"yarn",3);
        time(14075);
        view("blue",29.258,3.096,-29.816,17.699,6.379,-26.274);
        view("work",22.548,2.754,-28.955,18.766,3.079,-26.794);
        server(()->check(staff.size()==6,"missing staff"));
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.level!=null && mc.player!=null && Playbill.watching(mc.player)!=null,434);
            var host=again.getServer();
            host.runOnServer(s->level=s.overworld());
            host.waitFor(s->level.getEntity(staff.get(1))!=null,390);
            host.runOnServer(s->crew(false));
        }
    }
}
