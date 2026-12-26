package dev.wildercord.world.sites;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.lore.Postbag;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.oathhold.*;
import java.util.*;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;

public final class SupperWalkTest extends FleetWalk {
    private final List<OathholdCitizen> people=new ArrayList<>();
    private SupperBook saved;
    private ServerPlayer user(){return level.getServer().getPlayerList().getPlayers().getFirst();}
    private SupperBook book(){return SupperBook.of(user());}
    private Lane.Use job(int index){return SupperBook.work(people.get(index).errand());}
    private void find(){
        var crowd=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(-851,168,-324,-780,179,-245));
        var jobs=EnumSet.noneOf(Lane.Use.class);
        for(var m:crowd){
            if(m.errand()==null || !m.errand().keeper() || !m.archetype().merchant)continue;
            if(!jobs.add(SupperBook.work(m.errand())))continue;
            people.add(m);
        }
        check(people.size()>=2,"hosts "+jobs);
        var p=user();
        p.setGameMode(GameType.SURVIVAL);
        p.getInventory().clearContent();
        p.getInventory().setSelectedSlot(0);
        for(var trade:Lane.Use.values()){
            var story=TableStory.of(trade);
            for(var end:List.of(story.first(),story.second()))
                check(!end.gift().isEmpty() && end.gift().getMaxStackSize()>=end.count(),"gift "+trade);
        }
    }

    private void visit(int i,ItemStack held){
        // Approach a resident where they are. Pick an adjacent, passable
        // space for the player and use the normal entity interaction.
        server(()->{
            var m=(OathholdCitizen)level.getEntity(people.get(i).getUUID());
            people.set(i,m);
            var p=user();
            p.setItemInHand(InteractionHand.MAIN_HAND,held);
            for(var d:net.minecraft.core.Direction.Plane.HORIZONTAL){
                var there=m.position().add(d.getStepX()*1.71,0,d.getStepZ()*1.71);
                if(!level.noCollision(p,p.getBoundingBox().move(there.subtract(p.position()))))continue;
                if(level.getBlockState(BlockPos.containing(there.add(0,-.14,0))).isAir())continue;
                float yaw=(float)Math.toDegrees(Math.atan2(d.getStepX(),-d.getStepZ()));
                p.teleportTo(level,there.x,there.y,there.z,Set.<Relative>of(),yaw,12,false);
                if(!p.hasLineOfSight(m))continue;
                return;
            }
            throw new AssertionError("space next to "+m.blockPosition());
        });
        client.waitTicks(5);
        client.getInput().pressKey(o->o.keyUse);
        client.waitTicks(9);
    }
    private void talk(int i){
        visit(i,new ItemStack(i%2==0?Items.FEATHER:Postbag.CASE));
        client.waitForScreen(ConversationScreen.class);
        client.waitTicks(5);
    }
    private void pick(int index){
        key(InputConstants.KEY_1+index);
        check(client.computeOnClient(mc->mc.gui.screen() instanceof ConversationScreen),"reply "+index);
    }

    private void key(int code){
        try{client.getInput().pressKey(code);client.waitTicks(2);}
        finally{client.getInput().releaseKey(code);}
        client.waitTicks(4);
    }

    private void picture(String name){
        client.runOnClient(mc->{mc.gui.toastManager().clear();mc.gui.hud.getChat().clearMessages(false);});
        client.waitTicks(3);
        client.takeScreenshot(TestScreenshotOptions.of("supper_"+name).disableCounterPrefix());
    }


    private void finish(int i){
        var person=people.get(i);
        server(()->{
            var p=user();
            var invite=book().promise().orElseThrow();
            var need=new ItemStack(LaneTrade.at(invite.tale().need()).goods());
            need.set(DataComponents.CUSTOM_NAME,Component.literal("Father's"));
            p.getInventory().setItem(7,need);
        });
        talk(i);
        pick(0);
        picture("kept"+i);
        server(()->{
            check(book().promise().isPresent(),"used heirloom");
            var need=LaneTrade.at(book().promise().get().tale().need()).goods();
            user().getInventory().setItem(8,new ItemStack(need));
        });
        pick(0);
        pick(0);
        picture("returns"+i);
        server(()->{
            var p=user();
            check(book().knows(person.getUUID()) && book().host(job(i)).second()==(i==1),"who at table");
            check(p.getInventory().getItem(7).has(DataComponents.CUSTOM_NAME),"kept heirloom");
            var end=TableStory.of(job(i)).ending(i==1);
            check(p.getInventory().countItem(end.present())>=end.count(),"missing gift");
            p.getFoodData().setFoodLevel(8);
        });
        pick(0);
        picture("table"+i);
        server(()->{
            var p=user();
            check(p.getFoodData().getFoodLevel()>8,"dinner");
            p.getFoodData().setFoodLevel(8);
            saved=book();
            System.out.println("SUPPER "+book().host(job(i)).delivery()+" length "+book().guests().size());
        });
        pick(0);
        pick(0);
        server(()->check(user().getFoodData().getFoodLevel()==8 && saved.equals(book()),"duplicate meal"));
        key(InputConstants.KEY_ESCAPE);
    }

    @Override protected void record(){
        time(15569);
        place("supper",-868,-345,-764,-230,c->{
            OathholdOuterWards.build(c);
            OathholdPopulation.build(c);
        });
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        view("establish",-816,3,-312,-816,6,-288);
        client.runOnClient(mc->{mc.options.guiScale().set(3);mc.resizeGui();});
        server(this::find);
        visit(0,ItemStack.EMPTY);
        server(()->check(user().containerMenu instanceof MerchantMenu,"normal trade"));
        key(InputConstants.KEY_ESCAPE);
        talk(0);
        picture("arrive");
        pick(1);
        picture("past");
        pick(0);
        picture("again");
        pick(1);
        pick(0);
        picture("ask");
        pick(0);
        picture("address");
        server(()->check(book().promise().orElseThrow().person().equals(people.getFirst().getUUID()),"invited"));
        key(InputConstants.KEY_ESCAPE);
        finish(0);
        talk(0);
        picture("return");
        key(InputConstants.KEY_ESCAPE);
        talk(1);
        pick(0);
        pick(1);
        pick(0);
        pick(0);
        server(()->check(book().promise().isEmpty(),"cancel"));
        pick(0);
        pick(0);
        pick(1);
        key(InputConstants.KEY_ESCAPE);
        server(()->{
            saved=book();
            check(saved.guests().size()==1 && saved.promise().orElseThrow().second(),"pinned");
        });
        client.runOnClient(mc->mc.player.connection.sendCommand("adventurer supper"));
        client.waitTicks(8);
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var loaded=save.open()){
            world=loaded;
            client.waitTicks(43);
            loaded.getServer().runOnServer(s->{
                level=s.overworld();
                check(book().equals(saved),"invitation saved");
                check(FolkTalk.book(user()).find(new WindowVoice(people.getFirst()).key())==2,"past");
            });
            loaded.getServer().runCommand("time add 24000");
            client.waitTicks(8);
            finish(1);
            System.out.println("SUPPER hosts, pending answer, directions and next day meal survived");
        }
    }
}
