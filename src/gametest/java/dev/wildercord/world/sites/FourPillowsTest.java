package dev.wildercord.world.sites;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.lore.*;
import dev.wildercord.world.sites.oathhold.*;
import java.util.HashMap;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.Ward.*;

/** All 45 stories by the on-screen replies. Award the proofs in
 * isolation here. The encounters have their own suites. Never give
 * the fixture any stitches, sleep positions or XP. */
public final class FourPillowsTest extends CrewWalkTest {
    private static final BlockPos CENTRE=new BlockPos(0,169,0);
    private final HashMap<Integer,UUID> contacts=new HashMap<>();
    private final HashMap<Integer,Vec3> starts=new HashMap<>();
    private final java.util.Set<Integer> movers=new java.util.HashSet<>();
    private int expected,paid;
    private long wind;
    private Quilt record;
    private void roster(int address){
        server(()->{
            var p=user().getBoundingBox().inflate(45,8,45);
            int n=0;
            for(var a:level.getEntitiesOfClass(OathholdCitizen.class,p,actor->actor.ward()!=null)){
                var f=a.ward();
                if(f.place()!=address)continue;
                var c=f.post();
                check(a.workplace().equals(CENTRE.offset(c.lx(),c.ly(),c.lz())),"post "+f);
                check(a.getName().getString().equals(f.name()),"name "+a.getName()+" "+f);
                check(contacts.put(f.id(),a.getUUID())==null,"twice "+f.name());
                starts.put(f.id(),a.position());
                n++;
            }
            check(n==(address<2?14:6),printedName(address)+" found "+n+" "+contacts.keySet());
        });
    }
    private boolean movement(int place){
        return world.getServer().computeOnServer(s->{
            boolean complete=true;
            for(var f:WardFolk.ALL)if(f.place()==place && !movers.contains(f.id())){
                var a=who(f.id());
                if(a.position().subtract(starts.get(f.id())).horizontalDistance()>.25)movers.add(f.id());
                else complete=false;
            }
            return complete;
        });
    }
    private void pace(int place){
        for(int i=0;i<18;i++){
            if(movement(place))return;
            client.waitTicks(17);
        }
        server(()->{
            var stuck=new java.util.ArrayList<String>();
            for(var f:WardFolk.ALL)if(f.place()==place && !movers.contains(f.id()))
                stuck.add(f.name()+" "+starts.get(f.id())+" now "+who(f.id()).position());
            check(stuck.isEmpty(),"still "+stuck);
        });
    }
    private OathholdCitizen who(int id){
        var a=level.getEntity(contacts.get(id));
        check(a instanceof OathholdCitizen c && c.ward()==WardFolk.get(id),"lost "+id);
        return (OathholdCitizen)a;
    }
    private void arrival(int i,String name){
        var f=WardFolk.get(i);
        meet(f.name(),"stitch_"+name,m->m.ward()==f);
    }
    private void newPost(Keepsake g){
        server(()->{
            user().setGameMode(GameType.SURVIVAL);
            check(Postbag.grant(user(),g),"grant "+g);
            user().setGameMode(GameType.SPECTATOR);
        });
    }
    private void knot(int i,boolean back){
        var f=WardFolk.get(i);
        var k=f.story().gift();
        arrival(i,"meet_"+i);
        pick(0);
        if(i%4==1)picture("stitch_silk_"+i);
        server(()->{
            var b=Quilt.read(user());
            check(b.knows(k) && !b.done(k),"only listen "+b);
        });
        pick(back?1:0);
        if(i%4==0 || i==1 || i==45)picture("stitch_answer_"+i);
        expected++;
        paid+=f.resident() && f.seat()==3?160:46;
        if(back)wind|=k.bit;
        client.waitFor(mc->Quilt.read(mc.player).size()==expected,24);
        server(()->{
            var p=user();
            var b=Quilt.read(p);
            check(b.done(k) && b.turned(k)==back && b.lead()==k.slot && b.reverse()==wind,"wrong picture "+b);
            check(FolkTalk.book(p).find("quilt/"+i)==2,"unheard "+i);
            check(p.totalExperience==paid,"reward for "+k+" found "+p.totalExperience+" expected "+paid);
        });
        leave();
    }
    private void still(){
        street("still",-233,-66,-156,14);
        time(5700);
        view("west",-202.34,2.64,-30,-194,4.14,-41);
        loaded(-192,0,-42);
        roster(STILL);
        view("counter",-192.74,2.55,-37.65,-194,2.43,-42);
        view("bo",-197.8,2.54,-39.7,-196,2.14,-42);
        movement(STILL);
        view("herbs",-192.68,2.74,-23.81,-190,2.14,-22);
        view("mortar",-190,2.43,-18.1,-190,2.21,-22);
        view("lane",-205.4,2.81,-34.04,-211,3.14,-41);
        server(()->paid=user().totalExperience);
        arrival(45,"hett");
        pick(0);
        pick(0);
        picture("stitch_muddy");
        leave();
        server(()->{
            var b=Quilt.read(user());
            check(b.knows(Keepsake.COLLAR) && b.size()==0 && b.visits()==1,"free patch "+b);
            check(paid==user().totalExperience,"free payment");
        });
        movement(STILL);
        newPost(Keepsake.COLLAR);
        knot(45,false);
        arrival(45,"again");
        pick(0);
        pick(1);
        picture("stitch_buckle");
        leave();
        wind|=Keepsake.COLLAR.bit;
        server(()->{
            var p=user();
            var b=Quilt.read(p);
            check(b.size()==1 && b.reverse()==wind && p.totalExperience==paid,"second payment "+b);
            check(p.getInventory().countItem(Items.CAMPFIRE)==1 && p.getInventory().countItem(Postbag.CASE)==1,"camp kit");
        });
        pace(STILL);
    }
    private void loom(){
        street("needle",159,-66,237,14);
        view("lane",201.78,2.7,-31.49,194,3.74,-42);
        loaded(192,0,-42);
        roster(LOOM);
        view("cloth",190.23,2.64,-38.65,192,2.19,-42);
        view("paper",196.54,2.32,-37.17,193.58,2.16,-40);
        view("broom",207.3,2.55,-33.7,211,1.95,-35);
        movement(LOOM);
        view("fire",204.28,2.81,-8.4,199,3.41,-20);
        view("fox",199.31,2.7,-16.71,197.4,3.1,-21.36);
        view("read",199.48,2.54,-9.73,202,2,-12);
        movement(LOOM);
        arrival(53,"ruth");
        pick(2);
        picture("stitch_instructions");
        pick(1);
        picture("stitch_wind");
        leave();
        pace(LOOM);
        server(()->check(Quilt.read(user()).visits()==3,"two doors"));
    }
    private void roomView(Ward w,String name,int x,int z,double height,int tx,int tz,double at){
        var a=w.at(x,z);
        var b=w.at(tx,tz);
        view(name,a.getX(),height,a.getZ(),b.getX(),at,b.getZ());
    }
    private void beds(Ward w,boolean night){
        server(()->{
            for(int id=w.first+1;id<=w.first+4;id++){
                var a=who(id);
                var f=a.ward();
                var bed=f.pillow(a.workplace());
                var state=level.getBlockState(bed);
                boolean asleep=f.asleep(level.getOverworldClockTime());
                check(asleep==night && a.isSleeping()==asleep && state.getBlock() instanceof BedBlock
                    && state.getValue(BedBlock.OCCUPIED)==asleep
                    && (!night || bed.equals(a.getSleepingPos().orElse(null))),
                    "bed "+f.name()+" "+a.position()+" time "+level.getOverworldClockTime()+" at "+bed+" "+state+" sleeping "+a.isSleeping());
                check(a.getHealth()==a.getMaxHealth(),"hurt "+id);
            }
        });
    }
    private void round(Ward w){
        var c=w.at(0,16);
        int x=c.getX(),z=c.getZ();
        street("pillows_"+w.first,x-26,z-26,x+26,z+26);
        time(5800);
        roomView(w,"door",0,29,2.68,0,12,7.15);
        roomView(w,"aisle",0,15,2.64,0,9,3.29);
        loaded(x,0,z);
        roster(w.stop());
        server(()->{
            var walk=new CityFootpath(level,169,x-24,z-24,x+24,z+24).from(x,0,z);
            for(int side:new int[]{-2,2})for(int j=14;j<=17;j++){
                var bracket=w.at(side,j);
                check(!at(bracket.getX(),6,bracket.getZ()).isAir(),"lantern rail "+w+" "+side+" "+j);
            }
            var card=w.at(2,15);
            book(card.getX(),1,card.getZ(),3);
            walk.near(card.getX(),0,card.getZ());
            for(int i=0;i<4;i++){
                var at=w.at(Ward.bed(i),11);
                walk.steps(at.getX(),0,at.getZ());
            }
        });
        roomView(w,"tea",-1,13,2.53,-6,10,2.15);
        roomView(w,"read",1,13,2.56,6,10,2.21);
        beds(w,false);
        movement(w.stop());
        for(int i=0;i<4;i++)newPost(w.token(i));
        if(w==Ward.ROOT || w==Ward.RAIN){
            arrival(61+w.first/2,"roll_"+w.first);
            pick(0);
            picture("stitch_patient_"+w.first);
            pick(0);
            picture("stitch_turn_"+w.first);
            leave();
        }
        for(int i=0;i<4;i++){
            knot(w.first+i+1,(i+w.ordinal())%2==0);
            movement(w.stop());
        }
        pace(w.stop());
        server(()->check(Quilt.read(user()).houses()==w.ordinal()+1,"room "+w.title));
        time(20500);
        client.waitTicks(115);
        beds(w,true);
        roomView(w,"pillow",-2,11,3.24,-6,8,1.77);
        roomView(w,"embroidered",-6,12,3.86,-5,8,1.47);
        roomView(w,"sleep",7,13,3.38,3,8,1.34);
        time(6100);
        client.waitTicks(42);
        beds(w,false);
        System.out.println("QUILT "+w.title+"   "+expected+" after breakfast");
    }
    @Override protected void record(){
        still();
        loom();
        for(var w:Ward.ALL)round(w);
        arrival(82,"morning_star");
        pick(3);
        picture("stitch_last");
        leave();
        server(()->{
            record=Quilt.read(user());
            check(contacts.size()==94 && movers.size()==94 && expected==45 && record.size()==45 && record.houses()==11,"count "+record);
            check(record.seconds()==186 && record.strength()==5 && record.sewn()==Quilt.MASK,"camp "+record);
            check(record.reverse()==wind && user().totalExperience==paid,"reward "+paid);
            System.out.println("QUILT "+record+" XP "+paid+" people "+contacts.size());
        });
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && Quilt.read(mc.player).size()==45,345);
            client.waitTicks(45);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                check(Quilt.read(user()).equals(record) && user().totalExperience==paid,"reload "+Quilt.read(user()));
                for(int i=41;i<=44;i++)check(!who(i).isSleeping(),"wake "+i);
            });
        }
    }
}
