package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.PupTrot.*;

/** Two runs using the client keys. Wait at the wrong end first.
 * Nothing edits a clock, a score, the dogs or a conversation. */
public class RopeDogsTest extends CrewWalkTest {
    private int xp;
    private long ready;
    protected int carving(){return FiveCalls.HOUND;}
    protected boolean early(){return false;}
    @Override protected int distance(){return 8;}
    @Override protected int fieldOfView(){return 67;}
    @Override protected int delay(boolean first){return first?62:14;}
    private FiveCalls book(){return RopeDogs.book(user());}
    private void watch(int x,int y,int z){
        loaded(x,y,z);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,295);
    }
    private void ask(int id,String tag){
        var f=RescueCrew.get(id);
        meet(f.name(),tag,a->a.firstBell()==f);
        pick(4);
        picture(tag+"_answer");
    }
    private void stand(double x,double z,float yaw,float pitch){
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().setSelectedSlot(8);
            check(p.getMainHandItem().isEmpty(),"holding something");
            p.teleportTo(level,x+.5,170.003,z+.5,Set.of(),yaw,pitch,false);
            p.resetFallDistance();p.setDeltaMovement(Vec3.ZERO);
        });
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(8));
        client.waitTicks(9);
        client.waitFor(mc->mc.player.getMainHandItem().isEmpty() && mc.player.onGround() &&
            mc.player.position().distanceToSqr(x+.5,170,z+.5)<.05,152);
    }
    private void watch(PupTrot dog,int at){
        world.getServer().waitFor(s->{
            var now=dog.age(level.getGameTime());
            return now>=at && now<=at+2;
        },dog.period+50);
    }
    private void flower(){
        street("steps",-38,-78,79,18,true);
        time(3147);
        view("line",31.291,3.147,-22.879,18,4.281,-27);
        watch(19,1,-27);
        server(()->xp=user().totalExperience);
        var keys=client.getInput();
        if(early()){
            stand(23,-27,180,90);
            var mark=new BlockPos(23,169,-27);
            client.waitFor(mc->mc.hitResult instanceof BlockHitResult b && mark.equals(b.getBlockPos()),137);
            keys.pressKey(o->o.keyUse);
            try{client.waitFor(mc->RopeDogs.book(mc.player).next()==1,91);}
            finally{keys.releaseKey(o->o.keyUse);}
        }else{
            ask(1,"sign_on");leave();
        }
        stand(22,-27,202,24);
        watch(SLOOP,74);
        client.waitTicks(42);
        server(()->check(book().next()==1 && user().totalExperience==xp,"standing cannot catch the loop"));
        watch(SLOOP,80);
        keys.holdKey(o->o.keyShift);
        try{
            client.waitFor(mc->RopeDogs.book(mc.player).next()==2,73);
            picture("caught");
        }finally{keys.releaseKey(o->o.keyShift);}
        server(()->{
            var p=user();
            check(p.totalExperience-xp==50 && book().next()==2,"line "+book());
            System.out.println("ROPE Sloop caught at "+p.position()+" beat "+SLOOP.age(level.getGameTime()));
            p.setGameMode(GameType.SPECTATOR);
        });
    }
    private void bakery(){
        street("bakery",530,-325,623,-219,true);
        time(3576);
        view("basket",574.312,2.648,-282.949,577.463,3.49,-275.44);
        watch(580,1,-279);
        stand(576,-269,180,16);
        watch(TEACAKE,57);client.waitTicks(90);
        server(()->check(book().next()==2 && user().totalExperience-xp==50,"a spectator got the roll"));
        stand(576,-279,0,19);
        watch(TEACAKE,54);
        var keys=client.getInput();
        keys.holdKey(o->o.keyUp);
        try{
            client.waitFor(mc->mc.player.getZ()>-269.39,84);
        }finally{keys.releaseKey(o->o.keyUp);}
        client.waitTicks(11);
        picture("roll");
        server(()->{
            var p=user();
            System.out.println("ROPE Teacake arrived at "+p.position()+" beat "+TEACAKE.age(level.getGameTime())+" book "+book());
            check(p.totalExperience-xp==140 && book().next()==(early()?5:3),"south run "+book());
            p.setGameMode(GameType.SPECTATOR);
        });
    }
    private void guest(boolean key,boolean known){
        time(3837);
        if(key){
            street("key",-350,211,-208,341,true);
            view("desk",-283.665,2.637,270.676,-275.141,3.49,269.667);
            watch(-280,6,270);
        }else{
            street("paper",-97,-512,36,-384,true);
            view("page",-25.419,4.267,-445.869,-34.761,6.43,-450.491);
            watch(-34,5,-453);
        }
        var f=Visitors.get(key?1:7);
        meet(f.name(),key?"desk":"paper",a->a.atExhibit()==f);
        pick(known?2:0);
        picture(key?"key_story":"paper_story");
        leave();
        server(()->check(book().next()==(early()?0:known?5:4),"first meeting "+book()));
    }
    private void pictureOnBoat(){
        street("fish",279,-100,411,33,true);
        time(2993);
        view("fin",355.295,4.17,-36.688,346,6.144,-29);
        watch(344,3,-29);
        var nel=Visitors.get(4);
        meet(nel.name(),"nel",a->a.atExhibit()==nel);
        pick(2);
        picture("two_pictures");
        pick(2);
        server(()->check(book().next()==5 && book().carving()==0 && user().totalExperience-xp==140,"no thanks"));
        pick(2);
        pick(carving()==FiveCalls.BOY?0:1);
        picture("promise");leave();
        client.waitFor(mc->RopeDogs.book(mc.player).carving()==carving(),93);
        server(()->check(book().next()==6 && user().totalExperience-xp==230,"carving"));
        view("picture",353.18,3.872,-28.228,348.565,4.546,-29.064);
        view("rivet",351.972,4.791,-29.926,348.732,4.97,-29);
        view("wave",339.468,3.613,-30.164,343.5,4.168,-29);
        meet(nel.name(),"return",a->a.atExhibit()==nel);
        pick(2);picture("again");leave();
        server(()->check(book().carving()==carving() && user().totalExperience-xp==230,"paid twice"));
    }
    private void home(){
        time(3509);
        view("home",29.148,2.731,-22.812,19,3.261,-27);
        watch(19,1,-27);
        int id=early()?1:3;
        ask(id,"remember");
        pick(0);picture("open_hand");leave();
        client.waitFor(mc->RopeDogs.book(mc.player).earned(),91);
        ask(3,"joel_again");leave();
        server(()->check(user().totalExperience-xp==370 && book().count()==8 && !book().shared(),"second bell"));
        stand(22,-27,90,4);
        server(()->{
            var p=user();
            p.getFoodData().setFoodLevel(11);
            p.setHealth(6);
        });
        var keys=client.getInput();
        keys.holdKey(o->o.keyShift);
        try{client.waitTicks(17);}finally{keys.releaseKey(o->o.keyShift);}
        client.waitTicks(6);
        server(()->check(user().getHealth()==6 && RopeDogs.ready(user())==0,"short crouch"));
        keys.holdKey(o->o.keyShift);
        try{
            client.waitTicks(23);picture("hold");
            client.waitFor(mc->mc.player.getHealth()>11,64);
        }finally{keys.releaseKey(o->o.keyShift);}
        server(()->{
            var p=user();
            ready=RopeDogs.ready(p);
            check(p.hasEffect(MobEffects.SPEED) && p.getHealth()==12 && ready>level.getGameTime()+3460,"rescue");
            p.setHealth(6);
        });
        client.waitTicks(8);
        keys.holdKey(o->o.keyShift);
        try{client.waitTicks(49);}finally{keys.releaseKey(o->o.keyShift);}
        server(()->{
            var p=user();
            check(p.getHealth()==6 && ready==RopeDogs.ready(p),"double rescue");
            p.setHealth(20);p.setGameMode(GameType.SPECTATOR);
            System.out.println("ROPE eight marks, hand once, carving "+book().carving()+", XP "+(p.totalExperience-xp));
        });
    }
    protected void onRoad(){}
    protected void reloaded(net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext opened){}
    @Override protected void record(){
        if(early()){guest(false,false);guest(true,true);}
        flower();
        bakery();
        if(!early()){guest(true,false);guest(false,true);}
        pictureOnBoat();
        home();
        onRoad();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var open=save.open()){
            client.waitFor(mc->mc.player!=null && RopeDogs.book(mc.player).earned(),467);
            var host=open.getServer();
            host.runOnServer(s->{
                level=s.overworld();
                check(book().carving()==carving() && book().count()==8 &&
                    RopeDogs.ready(user())==ready && ready>level.getGameTime(),"lost the second bell");
                System.out.println("ROPE retained picture "+book().carving()+" and rest "+(ready-level.getGameTime()));
            });
            reloaded(open);
        }
    }
}
