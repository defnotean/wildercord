package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.FairDay.*;
import static dev.wildercord.world.sites.oathhold.RainLog.*;
import static dev.wildercord.world.sites.oathhold.FirstRain.*;
import static dev.wildercord.world.sites.oathhold.FigIsland.*;

/** Play the four markets, both berths and the island in their real
 * relative positions. A player turns to steer. No change to the clock,
 * course position or journal to hit a window or simulate a trip. */
public class FirstRainJourneyTest extends FigWalkTest {
    protected static final BlockPos CITY=new BlockPos(0,169,0);
    protected static final InteractionHand HAND=InteractionHand.MAIN_HAND;
    protected int story,xp;
    protected boolean home(){return true;}
    protected boolean testing(){return true;}
    @Override protected int distance(){return 8;}
    @Override protected int delay(boolean initial){return initial?65:9;}
    @Override protected int fieldOfView(){return 73;}
    protected void has(int flag){
        server(()->check((pages(user())&flag)==flag,"need "+flag+" in "+pages(user())));
        client.waitFor(mc->(pages(mc.player)&flag)==flag,42);
    }
    protected void follow(String who,String name,int option){
        if(!who.equals("Tam Vale"))shot(name+"_steps",-2.496,3.642,10.31,-4,3.378,6);
        meet(who,name);
        pick(2);picture(name+"_ask");
        pick(option);picture(name+"_path");leave();
    }
    protected void charts(){
        square(SHELL);
        server(()->{
            var p=user();
            p.getInventory().clearContent();
            touch(x+9,14,z+2,Direction.SOUTH);
            check(pages(p)==0,"out of order");
        });
        follow("Min","north",0);
        has(MAP);
        shot("wind",10.29,17.73,5.718,9,14.607,2);
        shot("chart",9.327,18.231,2.921,9,14.721,2);
        world.getServer().waitFor(s->!fairWind(0,level.getGameTime()-9)&&!fairWind(0,level.getGameTime()+8),191);
        server(()->{
            touch(x+9,14,z+2,Direction.SOUTH);
            check((pages(user())&NORTH)==0,"wrong heading accepted");
        });
        world.getServer().waitFor(s->fairWind(0,level.getGameTime())&&fairWind(0,level.getGameTime()+12),195);
        server(()->touch(x+9,14,z+2,Direction.SOUTH));
        has(NORTH);
        shot("steady",8.334,16.642,5.399,9,14.872,2);
        square(REEF);
        follow("Osa","ring",0);
        has(FEED);
        shot("glass",.107,26.931,5.112,0,24.815,0);
        shot("belly",0,25.731,3.63,0,29.618,.1);
        server(()->{
            touch(x,24,z,Direction.SOUTH);
            check((pages(user())&GLASS)==0,"too early");
        });
        for(int s:new int[]{home()?-3:3,home()?3:-3,0}){
            world.getServer().waitFor(server->lit(pages(user()),s,level.getGameTime()) &&
                lit(pages(user()),s,level.getGameTime()+7),226);
            server(()->touch(x+s,24,z,Direction.SOUTH));
            has(s<0?WEST:s>0?EAST:GLASS);
            shot("ring"+(s+3),.082,26.499,5.328,.1,24.869,0);
        }
        has(GLASS|WEST|EAST);
        square(BELL);
        follow("Bram","lunch",0);
        has(DIVER);
        shot("empty",.583,11.627,-.418,0,10.884,-8);
        server(()->{
            touch(x,9,z-8,Direction.SOUTH);
            check((pages(user())&CLOUD)==0,"empty");
            valve(-1,false,5,0);valve(-1,true,2,3);
        });
        shot("reading",.537,11.371,-.621,.12,10.85,-7.91);
        server(()->{
            valve(1,false,2,0);valve(-1,true,0,2);
            valve(-1,false,5,2);valve(-1,true,4,3);
            touch(x,home()?9:10,z-8,Direction.SOUTH);
        });
        has(CLOUD);
        shot("cloud",-.019,11.616,-1.921,0,10.812,-8.1);
    }
    private void valve(int side,boolean pour,int a,int b){
        user().setShiftKeyDown(pour);
        try{touch(x+4*side,home()?9:10,z-8,Direction.SOUTH);}
        finally{user().setShiftKeyDown(false);}
        check(blue(pages(user()))==a && red(pages(user()))==b,"needed "+a+","+b+" in "+pages(user()));
    }
    protected void landing(){garden();}
    protected void prep(){
        landing();
        square(KOI);
        follow("Rei","pilot",0);
        has(MASTER);
        shot("wheel",6.57,22.389,-1.687,10,21.378,-3);
        client.waitTicks(24);
    }
    protected Rainfish mount(){
        var p=user();
        check(p.getVehicle() instanceof Rainfish,"no ferry "+p.position()+" "+pages(p));
        return (Rainfish)p.getVehicle();
    }
    protected void board(boolean back){
        var at=back?CITY.offset(MOOR_X-3,DECK+1,MOOR_Z):CITY.offset(KOI.x+10,20,KOI.z-3);
        var face=back?Direction.EAST:Direction.WEST;
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.setItemInHand(HAND,ItemStack.EMPTY);
            p.teleportTo(level,at.getX()+.5+face.getStepX()*1.962,at.getY(),at.getZ()+.5,Set.of(),back?90:-90,12,false);
            var hub=back || home()?at:at.above().east();
            var hit=new BlockHitResult(Vec3.atCenterOf(hub),face,hub,false);
            check(UseBlockCallback.EVENT.invoker().interact(p,level,HAND,hit)==InteractionResult.SUCCESS,"wheel");
            var fish=mount();
            check(fish.passage() && fish.inbound()==back && fish.keeper()==(back && home())
                && fish.slip()==(back && !home()),"passenger");
            System.out.println("CROSSING back="+back+" at "+fish.position()+" with Tam="+fish.keeper());
        });
        client.waitFor(mc->mc.player.getVehicle() instanceof Rainfish && Playbill.watching(mc.player)!=null,84);
        client.runOnClient(mc->mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
    }
    protected void aim(boolean back){
        client.runOnClient(mc->{
            if(!(mc.player.getVehicle() instanceof Rainfish fish))return;
            int tick=fish.progress();
            int j=0;
            while(j<RainCourse.GATES && RainCourse.gate(j)<=tick+2)j++;
            Vec3 goal=!back && j<RainCourse.GATES?RainCourse.gate(CITY,j):
                RainCourse.course(CITY,Math.clamp(tick+(back?-52:52),0,RainCourse.LENGTH),0);
            var ray=goal.subtract(fish.position());
            if(ray.horizontalDistance()<.1)return;
            mc.player.setYRot((float)Math.toDegrees(Math.atan2(-ray.x,ray.z)));
            mc.player.setXRot((float)Math.toDegrees(Math.atan2(2.14-ray.y,ray.horizontalDistance())));
        });
    }
    protected void pass(boolean back){
        var tag=back?"home":"up";
        int shown=0;
        for(int i=0;i<478;i++){
            int age=client.computeOnClient(mc->mc.player.getVehicle() instanceof Rainfish fish?
                back?RainCourse.LENGTH-fish.progress():fish.progress():-1);
            if(age<0)break;
            aim(back);
            if(shown<6 && age>26+shown*72){
                picture(tag+shown++);
            }
            client.waitTicks(2);
        }
        client.waitFor(mc->mc.player.getVehicle()==null,83);
        client.runOnClient(mc->mc.options.setCameraType(CameraType.FIRST_PERSON));
        server(()->{
            var p=user();
            check(p.position().distanceTo(RainCourse.course(CITY,back?0:RainCourse.LENGTH,0))<4.4,"docked "+p.position());
            check(!p.isPassenger() && p.hasEffect(MobEffects.SLOW_FALLING),"feather");
            System.out.println("CROSSING berthed at "+p.position()+" xp "+p.totalExperience+" pages "+pages(p));
            p.setGameMode(GameType.SPECTATOR);
        });
        client.waitTicks(13);
    }
    protected void visitKeeper(){
        x=X;z=Z;
        frame("arrival",5,3.16,29,0,10,0);
        loaded(MOOR_X,DECK,MOOR_Z);
        frame("visit",4,2.731,11.67,4,2.722,9);
        witness("Tam Vale","brim",2);
        has(HAT);
        server(()->touch(TREE_X,DECK+1,TREE_Z,Direction.NORTH));
        has(BLOOM);
        client.waitFor(mc->shower(mc.player)>0,30);
        showerFilm();
        frame("drop",-11.74,3.29,4.61,-12,2.42,3);
        frame("weather",-6.276,11.21,30.39,-12,10,0);
        frame("winter",-5.42,17.618,45.93,-10,9,0);
        frame("warm",1.261,6.836,15,-12,8,0);
        frame("blossoms",-9.841,3.721,6.199,-14,5,1);
        frame("reply",4,2.61,11.943,4,2.63,9);
        follow("Tam Vale","decision",home()?0:1);
        has(ASKED);
        server(()->check(((pages(user())&HOME)!=0)==home(),"guest choice"));
        frame("tide",5,2.61,32,8,2.21,34);
    }
    protected void showerFilm(){}
    protected void returnGift(){
        x=KOI.x;z=KOI.z;
        shot("home",.596,3.463,11.126,-4,3.127,6);
        loaded(x-7,2,z+15);
        if(!home())shot("sapling",6.353,22.069,1.716,4,21.845,0);
        server(()->xp=user().totalExperience);
        follow("Rei","monsoon",0);
        has(CAN);
        server(()->{
            story=pages(user());
            var p=user();
            check(p.getInventory().countItem(PocketMonsoon.CAN)==1 && p.totalExperience==xp+400,"one gift");
            p.getInventory().add(new ItemStack(Items.BUCKET,2));
        });
        follow("Rei","present",0);
        server(()->{
            var p=user();
            check(p.getInventory().countItem(PocketMonsoon.CAN)==1 && p.getInventory().countItem(Items.BUCKET)==2,"duplicate");
            p.getInventory().clearContent();
            p.getInventory().add(new ItemStack(Items.BUCKET,2));
        });
        follow("Rei","replace",0);
        server(()->{
            var p=user();
            check(p.getInventory().countItem(PocketMonsoon.CAN)==1 && p.getInventory().countItem(Items.BUCKET)==1,"replacement");
            check(p.totalExperience==xp+400,"single payment");
        });
    }
    protected void adventure(){
        charts();
        prep();
        board(false);pass(false);
        has(LANDED);
        server(()->check(user().totalExperience==200,"missed gusts "+pages(user())));
        visitKeeper();
        board(true);pass(true);
        has(RETURN);
        returnGift();
    }
    @Override protected void record(){
        var old=client.computeOnClient(mc->mc.options.getCameraType());
        try{adventure();}
        finally{client.runOnClient(mc->{mc.setCameraEntity(mc.player);mc.options.setCameraType(old);});}
    }
    @Override protected void afterClose(TestWorldSave save){
        if(!testing())return;
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && pages(mc.player)==story && shower(mc.player)<0,136);
            again.getServer().runOnServer(h->{
                level=h.overworld();
                var p=user();
                check(pages(p)==story && ((story&HOME)!=0)==home(),"decision saved");
                check(p.getInventory().countItem(PocketMonsoon.CAN)==1,"can saved");
                check(!p.isPassenger() && shower(p)<0,"flight and shower expire");
                System.out.println("FIRST RAIN guest "+home()+" log "+story+" field "+p.getInventory().countItem(PocketMonsoon.CAN));
            });
        }
    }
}
