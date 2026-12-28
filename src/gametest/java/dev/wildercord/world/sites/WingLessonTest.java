package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Keep one Survival inventory through all four trades. The camera
 * changes districts. Real use and crouch inputs go to real counters. */
public final class WingLessonTest extends CrewWalkTest {
    private static final BlockPos LOFT=Tailwind.TABLE.above(169);
    private int paid;
    private Tailwind built;
    @Override protected int distance(){return 6;}
    @Override protected int delay(boolean first){return first?52:10;}
    @Override protected int fieldOfView(){return 82;}

    private void stand(BlockPos key,double front){
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().setSelectedSlot(8);
            check(p.getMainHandItem().isEmpty(),"lesson needs an empty hand");
            p.teleportTo(level,key.getX()+.5,key.getY(),key.getZ()+.5+front,Set.of(),front>0?180:0,11,false);
            p.setDeltaMovement(Vec3.ZERO);
            p.resetFallDistance();
        });
        client.waitTicks(13);
        aim(key);
    }
    private void aim(BlockPos key){
        client.runOnClient(mc->WalkingVisitor.turn(mc,Vec3.atBottomCenterOf(key).add(0,.978,0)));
        client.waitFor(mc->mc.hitResult instanceof BlockHitResult r && r.getBlockPos().equals(key),48);
    }
    private void use(){
        client.getInput().pressKey(o->o.keyUse);
        client.waitTicks(6);
    }
    private WingLesson.Turn state(){
        return client.computeOnClient(mc->WingLesson.current(mc.player));
    }
    private void ready(int step){
        client.waitFor(mc->{
            var turn=WingLesson.current(mc.player);
            return turn!=null && turn.step()==step;
        },75);
    }
    private void guide(BlockPos destination){
        client.waitFor(mc->{
            var bird=LanternRegister.guide(mc.player);
            return bird!=null && bird.at().equals(destination);
        },72);
    }
    private WingLesson.Model model(int pieces,boolean rigged){
        client.waitFor(mc->{
            var m=WingLesson.exhibit(mc.player);
            return m!=null && m.voices()==19 && m.fittings()==pieces && m.fitted()==rigged;
        },48);
        return client.computeOnClient(mc->WingLesson.exhibit(mc.player));
    }
    private void stories(){
        street("kingfisher",580,-288,699,-201);
        loaded(634,0,-255);
        time(3100);
        view("pier",634,22,-275,634,13,-245);
        server(()->paid=user().totalExperience);
        for(int i:new int[]{1,2,5}){
            var f=GateCrew.get(i);
            if(i==1){
                meet(f.name(),"build_one",a->a.gateCrew()==f);
                pick(4);
                picture("four_parts");
                pick(0);
                guide(new BlockPos(f.post().lx(),169+f.post().ly(),f.post().lz()));
                leave();
            }
            meet(f.name(),"learn_"+i,a->a.gateCrew()==f);
            pick(0);
            leave();
            paid+=18;
        }
        stand(LOFT,3.072);
        model(0,false);
        picture("empty_frame");
        use();
        server(()->{
            check(FisherVoice.heard(user())==19 && !Tailwind.read(user()).built(),"three children alone");
            check(user().totalExperience==paid,"before learning");
            user().setGameMode(GameType.SPECTATOR);
        });
    }
    private void counters(GuildSquare a){
        int x=a.x(),z=a.z();
        street("wing"+a.number(),x-24,z-24,x+23,z+23);
        loaded(x,1,z+20);
        view("counter"+a.quarter(),x+.5,4.414,z+22.83,x,3.1,z+15);
        for(int seat:new int[]{1,0}){
            var f=GuildHand.assigned(a,seat);
            // The bird stays out of camera transfers. Meet returns
            // to Survival with a real footing beside the speaker.
            meet(f.name(),"work_"+a.number()+"_"+seat,c->c.guildHand()==f);
            if(built==null)guide(new BlockPos(f.post().lx(),169+f.post().ly(),f.post().lz()));
            pick(0);
            if(seat==1)pick(a.quarter()&1);
            else{
                pick(0);
                picture(built==null?"lesson_"+a.quarter():"second_letter");
                paid+=28;
            }
            leave();
        }
        server(()->check(GuildLetters.read(user()).sealed(a) && user().totalExperience==paid,"unpaid lesson "+a));
    }
    private void learn(GuildSquare a,int s){
        int q=a.quarter();
        var heart=new BlockPos(a.x(),171,a.z()+17*s);
        stand(heart,s*2.216);
        if(built==null)guide(new BlockPos(a.x(),171,a.z()+17));
        use();
        ready(0);
        check(state().shop()==a && state().side()==s,"right bench "+a);
        if(q==1)client.waitTicks(7);
        picture(built==null?"demonstration_"+q:"second_workshop");
        if(q==1){
            client.getInput().holdKey(o->o.keyShift);
            try{client.waitTicks(5);aim(heart);use();}
            finally{client.getInput().releaseKey(o->o.keyShift);}
            client.waitFor(mc->WingLesson.current(mc.player).slips()==1,40);
            client.waitTicks(8);
        }
        int size=state().size();
        for(int j=0;j<size;j++){
            ready(j);
            var turn=state();
            var key=heart.offset(3*s*turn.key(j),0,0);
            if(turn.under())client.getInput().holdKey(o->o.keyShift);
            try{
                client.waitTicks(6);
                aim(key);
                final int stroke=j;
                if(q==2){
                    world.getServer().waitFor(srv->user().isShiftKeyDown()==turn.under(),20);
                    check(client.computeOnClient(mc->mc.player.isShiftKeyDown())==turn.under(),"crouch on "+stroke);
                }
                if(j==1 || j+1==size)picture((built==null?"hand_":"second_hand_")+q+"_"+j);
                client.waitFor(mc->{
                    int t=turn.age(mc.level.getGameTime());
                    return turn.open(t) && turn.open(t+4);
                },260);
                use();
            }finally{
                if(turn.under())client.getInput().releaseKey(o->o.keyShift);
            }
            server(()->{
                var next=WingLesson.current(user());
                check(next==null?turn.step()+1==size:next.step()==turn.step()+1,
                    "miss "+turn+" -> "+next+" age "+turn.age(level.getGameTime())+" key "+key);
            });
        }
        client.waitFor(mc->WingLesson.current(mc.player)==null,43);
        if(built==null)paid+=45;
        server(()->{
            check(Tailwind.read(user()).source(q)==a && user().totalExperience==paid,"finish "+a);
            user().setGameMode(GameType.SPECTATOR);
            System.out.println("TWELFTH BOAT   "+a.name()+" "+size+" strokes, "+paid+" XP");
        });
    }
    @Override protected void record(){
        stories();
        for(int n:new int[]{43,30,106,126}){
            var a=GuildSquare.get(n);
            counters(a);
            learn(a,a.quarter()%2==0?-1:1);
        }
        view("home",634.5,12.56,-237,634.5,10.673,-244);
        loaded(634,10,-243);
        stand(LOFT,3.072);
        guide(LOFT);
        model(15,false);
        picture("ready_frame");
        use();
        paid+=225;
        var design=model(15,true);
        client.waitTicks(25);
        picture("the_launch");
        server(()->{
            built=Tailwind.read(user());
            check(built.built() && user().totalExperience==paid,"the boat "+built+" and "+user().totalExperience+" XP");
            check(user().getInventory().countItem(Items.FEATHER)==1,"feather");
            user().getInventory().setSelectedSlot(7);
        });
        aim(LOFT);
        use();
        server(()->{
            check(user().getInventory().countItem(Items.FEATHER)==1 && user().totalExperience==paid,"no repeat");
            check(user().getMainHandItem().isEmpty(),"empty hand still selected");
            System.out.println("TWELFTH BOAT   rigged "+built+"   3 stories, 4 shops, one feather and "+paid+" XP");
        });
        var glass=GuildSquare.get(29);
        server(()->user().setGameMode(GameType.SPECTATOR));
        counters(glass);
        learn(glass,1);
        server(()->{
            var pending=Tailwind.read(user());
            check(pending.fitted()==built.fitted() && pending.parts()!=built.parts(),"old boat until refit");
        });
        view("return",634.5,13.12,-237,634.5,10.673,-244);
        loaded(634,10,-243);
        stand(LOFT,3.072);
        guide(LOFT);
        var pending=model(15,false);
        check(design.ink()!=pending.ink(),"preview different fittings");
        use();
        var changed=model(15,true);
        check(changed.ink()==pending.ink() && changed.flight()>design.flight(),"lift with the new hinge");
        client.waitTicks(30);
        picture("refitted");
        server(()->{
            var fresh=Tailwind.read(user());
            check(fresh.fitted()==fresh.parts() && fresh.fitted()!=built.fitted(),"glass hinge fitted");
            check(user().getInventory().countItem(Items.FEATHER)==1 && user().totalExperience==paid,"no repeat launch reward");
            built=fresh;
        });
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && mc.level!=null,379);
            client.waitTicks(47);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                check(Tailwind.read(user()).equals(built) && user().totalExperience==paid,"saved fittings");
                check(user().getInventory().countItem(Items.FEATHER)==1 && GuildLetters.read(user()).seals()==5,"saved work");
                check(WingLesson.current(user())==null,"no lingering lesson");
            });
            int slot=client.computeOnClient(mc->{
                for(int i=0;i<9;i++)if(mc.player.getInventory().getItem(i).is(Items.FEATHER))return i;
                return -1;
            });
            check(slot>=0,"feather in hotbar");
            client.getInput().pressKey(com.mojang.blaze3d.platform.InputConstants.KEY_1+slot);
            client.waitTicks(6);
            again.getServer().runOnServer(s->{
                check(user().getMainHandItem().is(Items.FEATHER),"selected the earned feather");
                user().teleportTo(level,634.5,229,-257.5,Set.of(),-2,4,false);
                user().resetFallDistance();
                user().setDeltaMovement(Vec3.ZERO);
            });
            client.waitFor(mc->mc.player.getY()>211 && mc.player.fallDistance>.8,61);
            client.getInput().pressKey(o->o.keyUse);
            client.waitFor(mc->mc.player.getVehicle() instanceof RescueWing boat && boat.spread()>.93,37);
            var camera=client.computeOnClient(mc->mc.options.getCameraType());
            try{
                client.runOnClient(mc->mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK));
                client.waitTicks(7);
                picture("first_flight");
            }finally{client.runOnClient(mc->mc.options.setCameraType(camera));}
            again.getServer().runOnServer(s->{
                check(user().getVehicle() instanceof RescueWing wing && wing.driver()==user().getId(),"earned the helm");
                check(user().getInventory().countItem(Items.FEATHER)==1 && RescueWing.rest(user())>0,"feather kept, wings drying");
                user().stopRiding();
                check(user().hasEffect(net.minecraft.world.effect.MobEffects.SLOW_FALLING),"dismount");
            });
        }
    }
}
