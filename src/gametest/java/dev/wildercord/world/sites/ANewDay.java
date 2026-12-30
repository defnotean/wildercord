package dev.wildercord.world.sites;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.oathhold.*;
import java.util.*;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static net.minecraft.world.level.block.Blocks.*;
import static dev.wildercord.world.sites.oathhold.Daybreak.*;

/** Use the public road and normal interaction callbacks of each
 * district. Travel between districts is by camera transfer. */
abstract class ANewDay extends StreetFilm {
    @Override protected int delay(boolean first){return first?78:17;}
    @Override protected int distance(){return 9;}
    @Override protected int fieldOfView(){return 58;}
    protected ServerPlayer user(){return level.getServer().getPlayerList().getPlayers().getFirst();}
    protected int recordOfDay(){return Daybreak.pages(user());}
    protected void touch(int x,int y,int z,Direction front){
        var p=user();
        p.setGameMode(GameType.SURVIVAL);
        var at=new BlockPos(x,169+y,z);
        double dx=front.getStepX(),dz=front.getStepZ();
        float yaw=(float)Math.toDegrees(Math.atan2(dx,-dz));
        p.teleportTo(level,x+.5+dx*1.978,at.getY(),z+.5+dz*1.978,Set.of(),yaw,21,false);
        var hit=new BlockHitResult(Vec3.atCenterOf(at),front,at,false);
        var result=UseBlockCallback.EVENT.invoker().interact(p,level,InteractionHand.MAIN_HAND,hit);
        check(result==InteractionResult.SUCCESS,x+" "+y+" "+z+" "+result);
        p.setGameMode(GameType.SPECTATOR);
    }
    protected void meet(String name,String tag){
        meet(name,tag,a->a.eyewitness() && a.getName().getString().contains(name));
    }
    protected void meet(String name,String tag,java.util.function.Predicate<OathholdCitizen> who){
        meet(name,tag,who,false);
    }
    protected void meet(String name,String tag,java.util.function.Predicate<OathholdCitizen> who,boolean crouch){
        int[] id={-1};
        server(()->{
            var m=level.getEntitiesOfClass(OathholdCitizen.class,around()).stream()
                .filter(who).findFirst().orElseThrow(
                    ()->new AssertionError("Witness missing "+name));
            id[0]=m.getId();
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().setSelectedSlot(8);
            // Gifts can reach the ninth hotbar slot on a longer walk.
            // Put the held stack in the pack before greeting the next resident.
            var bag=p.getInventory();
            if(!bag.getItem(8).isEmpty()){
                int slot=9;
                while(slot<36 && !bag.getItem(slot).isEmpty())slot++;
                check(slot<36,"pack full before "+name);
                bag.setItem(slot,bag.removeItem(8,bag.getItem(8).getCount()));
            }
            // A clerk may be stepping off a chair or halfway through
            // a jump. Find a floor for the visitor independently of the
            // clerk's fractional height. Check the actual support as well.
            double grid=Math.rint(2*m.getY())*.5;
            for(double floor:new double[]{grid,grid-1,grid-.5,grid+.5,grid+1,grid-1.5,grid-2,m.getY()})
            for(double radius:new double[]{1.836,1.259,2.42,1.001,2.774})
            for(int dir:new int[]{0,4,8,12,2,6,10,14,1,3,5,7,9,11,13,15}){
                double angle=dir*Math.PI/8;
                double dy=floor-m.getY();
                var there=m.position().add(Math.sin(angle)*radius,dy,-Math.cos(angle)*radius);
                var box=p.getBoundingBox().move(there.subtract(p.position()));
                if(!level.noCollision(p,box) || level.noCollision(p,box.move(0,-.15,0)))continue;
                // Living bodies are pushable, not solid blocks. A greeting
                // must not place the visitor inside the other speaker.
                if(!level.getEntities(p,box.inflate(.09,0,.09),e->e instanceof net.minecraft.world.entity.LivingEntity
                        && e.isAlive() && !e.isSpectator()).isEmpty())continue;
                if(level.getBlockState(BlockPos.containing(there.add(0,-.14,0))).isAir())continue;
                float yaw=(float)Math.toDegrees(angle);
                float pitch=(float)Math.toDegrees(Math.atan2(dy+.369,radius));
                p.teleportTo(level,there.x,there.y,there.z,Set.<Relative>of(),yaw,pitch,false);
                if(!p.hasLineOfSight(m))continue;
                if(crouch)p.setShiftKeyDown(true);
                try{m.mobInteract(p,InteractionHand.MAIN_HAND);}
                finally{if(crouch)p.setShiftKeyDown(false);}
                check(FolkTalk.listening(p,m),"ready "+name);
                return;
            }
            throw new AssertionError("space next to "+name+" at "+m.blockPosition());
        });
        client.waitForScreen(ConversationScreen.class);
        waitForSpeech(8);
        check(client.computeOnClient(mc->mc.level.getEntity(id[0]) instanceof OathholdCitizen citizen
            && who.test(citizen)),"portrait "+name);
        picture(tag);
    }
    protected void witness(String name,String tag,int answer){
        meet(name,tag);
        if(answer>=0){
            pick(answer);
            picture(tag+"_story");
        }
        leave();
        picture(tag+"_close");
    }
    protected void leave(){
        key(InputConstants.KEY_ESCAPE);
        server(()->user().setGameMode(GameType.SPECTATOR));
    }
    private AABB around(){
        return user().getBoundingBox().inflate(52,26,52);
    }

    protected void pick(int index){
        key(InputConstants.KEY_1+index);
        check(client.computeOnClient(mc->mc.gui.screen() instanceof ConversationScreen),"reply "+index);
    }

    /** Scenes recording an answer can keep the camera rolling while the
     * input and the speaker's first syllables make the round trip. */
    protected void waitForSpeech(int ticks){client.waitTicks(ticks);}
    private void key(int code){
        try{client.getInput().pressKey(code);waitForSpeech(2);}
        finally{client.getInput().releaseKey(code);}
        waitForSpeech(4);
    }

    protected void picture(String name){
        client.runOnClient(mc->{mc.gui.toastManager().clear();mc.gui.hud.getChat().clearMessages(false);});
        waitForSpeech(3);
        client.takeScreenshot(TestScreenshotOptions.of("firstlight_"+name).disableCounterPrefix());
    }



    protected void harbour(boolean visit){
        place("dawn",740,-24,941,24,this::basin);
        server(()->{
            OathholdLaw.registerCityNow(level,0,169,0);
            var p=user();
            p.getInventory().clearContent();
            p.getInventory().setSelectedSlot(8);
        });
        view("signal",755,5,0,766,10,0);
        if(visit)witness("Kit Plover","kit",1);
        server(()->{
            touch(759,2,-4,Direction.SOUTH);
            touch(761,2,-4,Direction.SOUTH);
            touch(759,2,-4,Direction.SOUTH);
            touch(760,2,-4,Direction.SOUTH);
            touch(920,2,-5,Direction.SOUTH);
            touch(923,2,4,Direction.NORTH);
            check(recordOfDay()==(CALL|WAKE|PATCH),"harbour");
        });
        view("home",921,3,1,920,5,-6);
        if(visit)witness("Blue Jo","jo",0);
    }

    protected void exchange(){
        place("feast",-104,531,104,723,c->{
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdPopulation.build(c);
        });
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
    }

    protected void cloister(){
        place("garth",-111,-628,111,-528,c->{
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdPopulation.build(c);
        });
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
    }
    protected void sew(){
        var p=user();
        touch(82,1,-605,Direction.WEST);
        check((recordOfDay()&FLEECE)!=0,"reserved");
        touch(82,1,-605,Direction.WEST);
        var wool=WOOL.white().asItem();
        check(p.getInventory().countItem(wool)==1,"one spare");
        p.setItemInHand(InteractionHand.MAIN_HAND,p.getInventory().removeItem(p.getInventory().findSlotMatchingItem(new ItemStack(wool)),1));
        touch(87,1,-576,Direction.WEST);
        check((recordOfDay()&MEND)!=0 && p.getInventory().countItem(wool)==0,"mend");
        check(p.getInventory().countItem(Items.GOLDEN_CARROT)==7,"sewing");
    }
    protected void type(int x){touch(-87,1,-583-x,Direction.EAST);}
}
