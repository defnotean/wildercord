package dev.wildercord.world.sites;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.oathhold.*;
import java.util.HashMap;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.world.sites.oathhold.GuildLane.*;

/** Meet six people in each of the four wards, stop a real exchange
 * and settle a different order in each one. Return for the other two
 * witnesses. Both the choice and the extra credit survive a restart. */
public class BenchShiftTest extends FourTradesTest {
    private final HashMap<Integer,UUID> faces=new HashMap<>();
    private int xp;
    private static BenchHand tenant(GuildLane l,int i){return BenchHand.get(l.id()*6+i+1);}
    private OathholdCitizen find(BenchHand f){return (OathholdCitizen)level.getEntity(faces.get(f.id()));}
    private void census(GuildLane l){
        for(int i=0;i<6;i++){
            var f=tenant(l,i);
            var p=f.post();
            var pos=new BlockPos(p.lx(),170,p.lz());
            var found=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos).inflate(10,4,10),a->a.atBench()==f);
            check(found.size()==1,f.name()+" count "+found.size());
            var a=found.getFirst();
            check(faces.computeIfAbsent(f.id(),n->a.getUUID()).equals(a.getUUID()),"lost "+f.name());
            check(a.getName().getString().contains(f.name()) && pos.equals(a.workplace()),"home "+f.name());
            for(int j=0;j<384;j++){
                var step=f.step(j);
                double x=p.lx()+.5+step.dx(),z=p.lz()+.5+step.dz();
                var box=new AABB(x-.311,170.011,z-.311,x+.311,171.98,z+.311);
                check(level.noCollision(box) && !level.noCollision(box.move(0,-.139,0)),
                    f.name()+" step "+j+" at "+x+" "+z);
            }
        }
        System.out.println("BENCH "+GuildOrders.street(l)+" 6 names and 2304 supported steps");
    }
    private void waitFor(BenchHand f,int min,int max){
        world.getServer().waitFor(s->{
            long t=level.getGameTime();
            double q=f.phase(t);
            return q>=min && q<max && f.together(find(f),t) && f.colleague(t).together(find(f.colleague(t)),t);
        },607);
    }

    private void parcel(GuildLane l,String tag){
        var f=tenant(l,0);
        shot(l,"pass",17.748,2.671,.271,17.843,2.353,-2);
        boolean hidden=client.computeOnClient(mc->mc.gui.hud.isHidden());
        if(hidden)client.runOnClient(mc->mc.gui.hud.toggle());
        try{
            waitFor(f,261,266);
            picture(tag+"_ask");
            server(()->{
                long t=level.getGameTime();
                check(f.together(find(f),t),"reached "+t);
                check(find(f).distanceTo(find(f.colleague(t)))<1.51,"hands too far apart");
            });
            world.getServer().waitFor(s->{
                long t=level.getGameTime();
                return f.phase(t)>=281 && f.phase(t)<286 && f.together(find(f),t) &&
                    f.holding(t,true) && !f.colleague(t).holding(t,true);
            },475);
            picture(tag+"_open");
            waitFor(f,290,297);
            picture(tag+"_reply");
        }finally{
            if(hidden)client.runOnClient(mc->mc.gui.hud.toggle());
        }
        shot(l,"people",13.181,2.646,.021,21.53,4.324,-.14);
    }
    private void listen(BenchHand f,String tag,int... menu){
        meet(f.name(),tag,a->a.atBench()==f);
        server(()->{
            long t=level.getGameTime();
            var a=find(f);
            check(FolkTalk.listening(user(),a) && !a.lighting(),"pause for "+f.name());
            check(!f.together(a,t),"listening "+f.name());
            // A runner can be talking to the shop at the other end.
            // Test both directions of this visit, never the other pair.
            var other=f.colleague(t);
            if(other.colleague(t)==f)
                check(!other.together(find(other),t),"no false reply to "+f.name());
            if(f.runner()){
                for(int i=f.seat()-4;i<4;i+=2){
                    var shop=f.neighbour(i);
                    check(!shop.together(find(shop),t),"no hand-off from "+shop.name());
                }
            }
        });
        for(int i=0;i<menu.length;i++){
            pick(menu[i]);
            picture(tag+"_"+i);
        }
        leave();
    }
    private void block(int road,String tag){
        var l=ALL.get(road*14);
        prepare(l,tag);
        shot(l,"early",11.21,2.64,.23,21,5.196,0);
        server(()->{census(l);if(road==0)xp=user().totalExperience;});
        var f=tenant(l,0);
        double start=world.getServer().computeOnServer(s->find(tenant(l,4)).getX()*l.ax()+find(tenant(l,4)).getZ()*l.az());
        world.getServer().waitFor(s->{
            var a=find(tenant(l,4));
            return Math.abs(a.getX()*l.ax()+a.getZ()*l.az()-start)>5.5;
        },399);
        for(int i=0;i<4;i++){
            double a=bench(i),b=side(i);
            shot(l,"craft"+i,a+(i<2?-1.408:1.408),2.56,1.226*b,a,2.316,2.344*b);
            shot(l,"work"+i,a+(i<2?-1.794:1.794),2.806,2.164*b,a,2.206,2.264*b);
        }
        time(12658);
        parcel(l,tag);
        // Break up a real visit. Finish the conversation before the
        // next courier is due and verify the service resumes.
        waitFor(f,260,272);
        listen(tenant(l,4),tag+"_runner",0);
        listen(f,tag+"_one",0);
        listen(tenant(l,1),tag+"_two",0);
        int answer=road%2;
        server(()->check(GuildOrders.book(user()).ready(l),"two voices "+l));
        listen(tenant(l,5),tag+"_decision",2,1-answer,1,answer,0);
        client.waitFor(mc->GuildOrders.book(mc.player).choice(l)==answer+1,176);
        server(()->check(user().totalExperience==xp+75*road+65,"settled "+user().totalExperience));
        listen(tenant(l,4),tag+"_other",2);
        listen(tenant(l,2),tag+"_three",0);
        listen(tenant(l,3),tag+"_four",0);
        server(()->verifyBook(road+1));
        waitFor(f,264,295);
        shot(l,"lamps",14.212,2.593,.049,21,4.433,.178);
        time(14231);
        shot(l,"late",12.985,2.636,-.095,20.971,5.229,0);
    }
    private void verifyBook(int n){
        var b=GuildOrders.book(user());
        check(b.done(-1)==n && b.light()==1 && user().totalExperience==xp+75*n,"orders "+n+" "+b);
        for(int i=0;i<n;i++){
            var l=ALL.get(i*14);
            check(b.voices(l)==4 && b.choice(l)==1+i%2,"decision "+l);
            for(int seat=0;seat<6;seat++)
                check(FolkTalk.book(user()).find("bench/"+tenant(l,seat).id())!=0,"note "+i+" "+seat);
        }
        System.out.println("BENCH "+n+" signed, "+(user().totalExperience-xp)+" XP, "+faces.size()+" residents");
    }
    @Override protected void record(){
        block(0,"rose");
        block(1,"fox");
        block(2,"ink");
        block(3,"gull");
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && GuildOrders.book(mc.player).done(-1)==4,513);
            var h=again.getServer();
            h.runOnServer(s->level=s.overworld());
            var l=ALL.get(42);
            h.waitFor(s->find(tenant(l,0))!=null && find(tenant(l,5))!=null,486);
            h.runOnServer(s->{
                verifyBook(4);census(l);
                System.out.println("BENCH reopened four orders and six quay neighbours");
            });
        }
    }
}
