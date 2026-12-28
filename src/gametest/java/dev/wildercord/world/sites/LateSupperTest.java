package dev.wildercord.world.sites;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.oathhold.*;
import java.util.HashMap;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

/** Let the runner meet the lantern mender, then interrupt the next
 * hand-off in a real conversation and watch the pair find each other
 * again. Carry a story to every partner and reopen the save. */
public class LateSupperTest extends EightLadlesTest {
    private final HashMap<Integer,UUID> people=new HashMap<>();
    private void checkLane(){
        int seated=0;
        for(var f:Teahouse.ALL){
            var p=f.post();
            var pos=new BlockPos(p.lx(),169+p.ly(),p.lz());
            var found=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos).inflate(8,4,8),a->a.atSteamer()==f);
            check(found.size()==1,f.name()+" count "+found.size());
            var actor=found.getFirst();
            check(people.computeIfAbsent(f.id(),x->actor.getUUID()).equals(actor.getUUID()),"replaced "+f.name());
            check(actor.getName().getString().contains(f.name()) && pos.equals(actor.workplace()),"post "+f.name());
            if(f.seated())seated++;
            for(int t=0;t<368;t++){
                var q=f.step(t);
                double x=p.lx()+.5+q.dx(),z=p.lz()+.5+q.dz();
                var box=new AABB(x-.307,171.02,z-.307,x+.307,172.974,z+.307);
                check(level.noCollision(box) && !level.noCollision(box.move(0,-.179,0)),
                    f.name()+" route "+t+" at "+x+" "+z);
            }
        }
        for(int t=0;t<BootCat.PERIOD;t++){
            var q=BootCat.at(t);
            var box=new AABB(q.x()-.238,171.01,q.z()-.238,q.x()+.238,172.131,q.z()+.238);
            check(level.noCollision(box) && !level.noCollision(box.move(0,-.166,0)),"cat path "+t);
        }
        check(people.size()==12 && seated==4,"all patrons");
        System.out.println("LADLES twelve residents, four seats, 4416 clear steps");
    }
    protected void page(int id,String label,int choice){
        var f=Teahouse.get(id);
        meet(f.name(),label,a->a.atSteamer()==f);
        pick(choice);picture(label+"_answer");leave();
    }
    private OathholdCitizen at(int id){return (OathholdCitizen)level.getEntity(people.get(id));}
    private void exchange(double min,double max){
        var who=Teahouse.get(11);
        world.getServer().waitFor(h->{
            double phase=who.local(level.getGameTime());
            return phase>=min && phase<max && who.together(at(11),level.getGameTime());
        },514);
    }
    @Override protected void record(){
        ready();
        server(this::checkLane);
        time(13033);
        world.getServer().waitFor(h->BootCat.age(level.getGameTime())<9,BootCat.PERIOD+65);
        view("open_street",505.154,3.641,-31.32,512.689,5.061,-31.41);
        view("even",506.738,3.66,-30.471,513.239,5.724,-31.371);
        view("late",505.872,3.621,-30.108,513.241,5.61,-31.221);
        view("mackerel",505.69,2.826,-31.14,507.149,2.388,-30.245);
        view("wash",506.056,2.632,-31.481,507.089,2.412,-30.153);
        view("patrons",511.778,3.458,-31.925,508.476,3.245,-29.437);
        view("cook",509.119,3.738,-30.87,508.773,3.457,-33.512);
        view("fold",512.654,3.453,-31.292,510.511,3.256,-33.509);
        view("plate",509.618,3.66,-31.376,509.658,3.212,-29.502);
        view("kettle",518.593,3.718,-31.123,520.601,3.518,-33.516);
        view("frets",515.538,3.488,-31.463,517.036,3.32,-29.417);
        view("meal",520.109,3.44,-31.831,518.799,3.214,-29.616);
        view("ice",523.19,3.626,-31.281,526.592,3.13,-33.272);
        exchange(.397,.421);
        view("pass",511.862,3.631,-30.778,514.19,3.331,-30.864);
        exchange(.493,.513);
        view("sip",512.142,3.552,-30.778,514.22,3.372,-30.924);
        exchange(.586,.609);
        view("back",511.936,3.519,-30.915,514.133,3.317,-30.937);
        for(int i=1;i<=11;i+=2){
            page(i,"desk"+i,1);
            if(i<11)page(i+1,"desk"+(i+1),2);
        }
        exchange(.39,.428);
        var m=Teahouse.get(12);
        meet(m.name(),"mender",a->a.atSteamer()==m);
        server(()->{
            var t=level.getGameTime();
            check(!at(12).lighting(),"visitor stops the mender");
            check(!m.together(at(12),t) && !Teahouse.get(11).together(at(11),t),"no imaginary partner");
        });
        pick(2);picture("visit");leave();
        exchange(.487,.559);
        server(()->{
            check(at(12).lighting() && at(11).lighting(),"back to work");
            conversations();
        });
        time(14636);
        view("night_people",505.36,3.608,-30.397,513.057,5.341,-31.359);
    }
    private void conversations(){
        var memory=FolkTalk.book(user());
        for(int i=1;i<=12;i++)check(memory.find("ladle/"+i)==(i%2==1?2:4),"note "+i);
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && Playbill.watching(mc.player)!=null,432);
            var host=again.getServer();
            host.runOnServer(s->level=s.overworld());
            host.waitFor(s->level.getEntity(people.get(1))!=null && level.getEntity(people.get(12))!=null,436);
            host.runOnServer(s->{
                checkLane();conversations();
                System.out.println("LADLES same twelve meetings after reopening, six stories passed on");
            });
        }
    }
}
