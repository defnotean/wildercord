package dev.wildercord.world.sites;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.oathhold.*;
import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Herring Hall, the two neighbours, and the original paved ways
 * right down to the wharf. The full world has a separate crossing
 * on Post Road. Here hear every witness, including the ones upstairs. */
public final class KingfisherGateTest extends CrewWalkTest {
    private final HashMap<Integer,UUID> crew=new HashMap<>();
    private final HashMap<Integer,Vec3> starts=new HashMap<>();
    private final HashSet<Integer> moving=new HashSet<>();
    private int paid,heard;
    @Override protected int distance(){return 7;}
    @Override protected int delay(boolean first){return first?57:15;}
    @Override protected int fieldOfView(){return 68;}
    private OathholdCitizen find(int id){
        var a=level.getEntity(crew.get(id));
        check(a instanceof OathholdCitizen c && c.gateCrew()==GateCrew.get(id) &&
            c.getName().getString().equals(c.gateCrew().name()),"crew "+id+" found "+a);
        return (OathholdCitizen)a;
    }
    private void routes(){
        var walk=new CityFootpath(level,169,582,-277,690,-211).from(616,0,-255);
        int hall=walk.steps(658,0,-254),loft=walk.steps(634,9,-239),port=walk.steps(644,1,-214);
        for(int x=632;x<=638;x++)walk.steps(x,1,-222);
        for(int s:new int[]{-1,1})for(int t=6;t<=8;t++){
            int x=634+t*s;
            for(int i=0;i<=8;i++)walk.steps(x,1+i,-226-i);
        }
        for(var book:new BlockPos[]{new BlockPos(630,170,-239),new BlockPos(638,179,-241)}){
            check(level.getBlockEntity(book) instanceof LecternBlockEntity lectern && lectern.hasBook(),"book "+book);
            walk.near(book.getX(),book.getY()-170,book.getZ());
        }
        for(var a:level.getEntitiesOfClass(OathholdCitizen.class,new AABB(623,168,-261,645,192,-222),c->c.gateCrew()!=null)){
            var f=a.gateCrew();
            var p=f.post();
            check(crew.put(f.id(),a.getUUID())==null,"duplicate "+f);
            check(a.workplace().equals(new BlockPos(p.lx(),p.ly()+169,p.lz())),"wrong job "+f);
            walk.steps(p.lx(),p.ly()-1,p.lz());
            starts.put(f.id(),a.position());
        }
        check(crew.size()==12,"roll "+crew.keySet());
        paid=user().totalExperience;
        System.out.println("KINGFISHER routes "+hall+" market, "+loft+" loft, "+port+" quay, two accounts and "+crew.size()+" posts");
    }
    private void checkMovement(){
        server(()->{
            for(var f:GateCrew.ALL){
                var a=find(f.id());
                check(Math.abs(a.getY()-169-f.post().ly())<.091,"fallen "+a.blockPosition()+" "+f);
                if(a.position().subtract(starts.get(f.id())).horizontalDistance()>.48)moving.add(f.id());
            }
        });
    }
    private void speak(int i,boolean repeat){
        var f=GateCrew.get(i);
        meet(f.name(),"bowl_"+(repeat?"again":i),a->a.gateCrew()==f);
        pick(0);
        if(!repeat){
            heard|=1<<(i-1);
            paid+=heard==4095?108:18;
            picture("child_"+i);
            pick(i==6 || heard==4095?1:0);
            if(i%3==0)picture("after_"+i);
        }
        leave();
        server(()->{
            check(FisherVoice.heard(user())==heard && user().totalExperience==paid,"receipt "+i);
            check(FolkTalk.book(user()).find("bowls/"+i)==2,"personal memory "+i);
        });
    }
    @Override protected void record(){
        street("kingfisher",580,-288,699,-201);
        loaded(634,0,-255);
        time(3100);
        view("pier",634,22,-275,634,13,-245);
        server(this::routes);
        view("over",609,51,-277,637,5,-243);
        view("boat",636,3.34,-252,630,4.79,-260);
        view("hall",628,2.706,-255,661,4,-254);
        view("steps",634,3.21,-220,634,6.34,-239);
        checkMovement();
        view("stall",633,2.494,-240,627,1.963,-240);
        view("silk",635,2.297,-247,641,2.135,-247);
        for(int i:new int[]{11,12,1,2,3,4,10,9}){
            speak(i,false);
            checkMovement();
        }
        view("open",634,12.189,-236,634,10.841,-244);
        view("table",636,12.341,-240,633,10.379,-245);
        view("sea",634,11.665,-239,635,9,-208);
        for(int i:new int[]{7,8,5,6}){
            speak(i,false);
            checkMovement();
        }
        speak(6,true);
        time(17900);
        view("lamps",633,3.728,-257,634,4,-238);
        view("night",615,35,-271,633,12,-244);
        for(int i=0;i<33 && moving.size()!=12;i++){client.waitTicks(13);checkMovement();}
        server(()->{
            check(moving.size()==12 && heard==4095,"movement "+moving);
            check(user().getInventory().countItem(Items.RABBIT_STEW)==2,"takeaway");
            System.out.println("KINGFISHER heard "+heard+" XP "+paid+" moved "+moving.size());
        });
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && mc.level!=null,379);
            client.waitTicks(57);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                check(FisherVoice.heard(user())==4095 && user().totalExperience==paid,"saved experiences");
                for(int i=1;i<=12;i++)find(i);
            });
        }
    }
}
