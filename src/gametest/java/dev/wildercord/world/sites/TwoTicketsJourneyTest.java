package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import dev.wildercord.client.oathhold.PostMap;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.Direction;
import net.minecraft.world.level.GameType;
import static dev.wildercord.world.sites.oathhold.PennyPost.*;
import static dev.wildercord.world.sites.oathhold.FairDay.*;

public class TwoTicketsJourneyTest extends GreatWheelTest {
    protected boolean bell(){return true;}
    private int finalBits;

    private void expect(int bit){
        server(()->check((pages(user())&bit)==bit,"missing "+bit+" got "+pages(user())));
    }
    private void stop(){
        server(()->user().stopRiding());
        safelyOff();
        server(()->user().setGameMode(GameType.SPECTATOR));
    }

    private void fare(){
        square(WHEEL);
        server(()->user().getInventory().clearContent());
        queue();
        client.waitTicks(390);
        stop();
        expect(VIEW);
        witness("Hedda","ticket",2);
        expect(TICKET);
    }

    private void lessons(){
        square(KILNS);
        server(()->{
            touch(x+5,3,z+12,Direction.WEST);
            check(tapped(pages(user()))==0,"too soon");
        });
        witness("Eri","listen",2);
        expect(LESSON);
        server(()->{
            var k=cracked(user().getUUID());
            int a=bell()?k:(k+2)%5,b=bell()?(k+3)%5:k;
            for(int i=0;i<2;i++)touch(x+5,3,z+11+a,Direction.WEST);
            check(tapped(pages(user()))==1 && (pages(user())&CRACK)==0,"only one note");
            touch(x+5,3,z+11+b,Direction.WEST);
            check(tapped(pages(user()))==2,"heard both");
        });
        expect(CRACK);
        shot("test",3.37,4.789,15.38,5,4.28,13);
        square(KETTLE);
        shot("tea_counter",0,3.82,6,-3,3.4,5);
        witness("Ommi","wake",2);
        expect(TEA);
        server(()->{
            int k=table(user().getUUID());
            for(int i=1;i<=4;i++){
                int a=(k+i)%4;
                touch(x+((a&1)==0?-4:4),10,z+(a<2?-4:4),a<2?Direction.SOUTH:Direction.NORTH);
                check(((pages(user())&NAME)!=0)==(i==4),"table "+a);
            }
        });
        square(ROOKERY);
        shot("postman",1,4.12,6,-4,3.53,6);
        witness("Ari","before_bath",2);
        server(()->{
            check((pages(user())&RING)==0,"bath required");
            touch(x+4,2,z+10,Direction.SOUTH);
        });
        expect(BATH);
        shot("bathe",3.447,3.747,11.51,3.627,3.32,10);
        shot("drink",3.221,3.774,11.768,3.621,3.484,10);
        witness("Ari","ring",2);
        expect(RING);
    }

    private void lastCar(){
        // Revisit the generated wheel without duplicating its residents.
        x=WHEEL.x;z=WHEEL.z;
        shot("keeper",2,9,13,1,4,2);
        loaded(x+2,2,z+7);
        client.waitTicks(43);
        meet("Hedda","hour");
        pick(2);
        picture("choice");
        pick(bell()?0:1);
        picture("promise");
        leave();
        expect(INVITED);
        server(()->check(((pages(user())&LOUD)!=0)==bell(),"choice"));
        queue();
        client.waitTicks(69);
        client.waitFor(mc->mc.player.getVehicle() instanceof HourCoach seat && seat.guest()==(bell()?2:1),60);
        stop();
        server(()->check((pages(user())&HOUR)==0,"did not reach the top"));
        queue();
        client.waitTicks(21);
        client.runOnClient(mc->{mc.player.setYRot(-90);mc.player.setXRot(-5);});
        picture("ari_sits");
        server(()->{
            var near=new net.minecraft.world.phys.AABB(pos(x-21,0,z-21),pos(x+21,8,z+21));
            var waving=level.getEntitiesOfClass(OathholdCitizen.class,near,m->(m.spectator()&3)==3);
            check(bell()==!waving.isEmpty(),"waving from the platform "+waving.size());
            System.out.println("TICKETS "+waving.size()+" waving at Ari");
        });
        client.waitTicks(127);
        picture("ari_beard");
        client.waitTicks(162);
        picture("ari_looks");
        client.waitTicks(39);
        picture("ari_above");
        client.waitTicks(64);
        picture("ari_reply");
        expect(HOUR);
        client.waitTicks(151);
        picture("ari_writes");
        client.waitTicks(77);
        picture("ari_ticket");
        safelyOff();
        int[] exp={0};
        server(()->{
            exp[0]=user().totalExperience;
            user().setGameMode(GameType.SPECTATOR);
        });
        witness("Hedda","together",2);
        expect(PAID);
        witness("Hedda","together_again",2);
        server(()->{
            finalBits=pages(user());
            check(user().totalExperience==exp[0]+325,"reward once "+user().totalExperience);
            System.out.println("TICKETS "+(bell()?"bell":"quiet")+" XP 325, taps "+tapped(finalBits)+", ending "+finalBits);
        });
    }
    private void courtesy(){
        var city=new net.minecraft.core.BlockPos(0,169,0);
        server(()->{
            check((LetterRun.stamps(user(),city)&3)==3,"stamp at the kiln and at the wheel");
            user().setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,net.minecraft.world.item.ItemStack.EMPTY);
            user().setGameMode(GameType.SURVIVAL);
            var v=net.minecraft.world.phys.Vec3.atBottomCenterOf(LetterRun.door(city,WHEEL));
            user().teleportTo(level,v.x,v.y,v.z,java.util.Set.of(),180,5,false);
            var lamp=LetterRun.lamp(city,WHEEL);
            var hit=new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(lamp),Direction.SOUTH,lamp,false);
            var result=net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.invoker().interact(user(),level,
                net.minecraft.world.InteractionHand.MAIN_HAND,hit);
            check(result==net.minecraft.world.InteractionResult.SUCCESS,"lamp");
        });
        client.waitForScreen(PostMap.class);
        for(int key:new int[]{InputConstants.KEY_RIGHT,InputConstants.KEY_RETURN}){
            try{client.getInput().pressKey(key);client.waitTicks(2);}
            finally{client.getInput().releaseKey(key);}
            client.waitTicks(4);
            if(key==InputConstants.KEY_RIGHT){
                check(client.computeOnClient(mc->mc.gui.screen() instanceof PostMap m && m.selection()==1 && m.payable()),"free ride");
                picture("ari_pass");
            }
        }
        client.waitTicks(67);
        server(()->{
            var goal=net.minecraft.world.phys.Vec3.atBottomCenterOf(LetterRun.door(city,KILNS));
            check(user().position().distanceTo(goal)<.36,"Ari's fare "+user().position());
        });
    }

    @Override protected void record(){
        fare();
        lessons();
        lastCar();
        courtesy();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && pages(mc.player)==finalBits,123);
            again.getServer().runOnServer(h->{
                level=h.overworld();
                check(pages(user())==finalBits && (finalBits&PAID)!=0 && !user().isPassenger(),"saved visitor");
            });
        }
    }
}
