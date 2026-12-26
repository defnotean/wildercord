package dev.wildercord.folk;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.client.lore.LoreJournalScreen;
import dev.wildercord.lore.Postbag;
import dev.wildercord.town.Town;
import dev.wildercord.town.WayfarerKeeper;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;

public final class RoadLettersTest extends BuildingGallery {
    private final List<Mob> people=new ArrayList<>();
    private RoadBook saved;
    private ServerPlayer user(){return level.getServer().getPlayerList().getPlayers().getFirst();}

    private void worker(int i,RoadHand job){
        var at=pos(-6+4*i,0,0);
        Mob e;
        if(job==null){
            var cook=Town.KEEPER.create(level,EntitySpawnReason.STRUCTURE);
            cook.setRole(WayfarerKeeper.Role.COOK);
            cook.snapTo(at.x,at.y,at.z,0,0);
            check(level.addFreshEntity(cook),"cook");
            e=cook;
        }else{
            var block=BlockPos.containing(at);
            job.place(level,new BoundingBox(block),block);
            e=level.getEntitiesOfClass(Villager.class,new AABB(block)).getFirst();
        }
        e.setNoAi(true);
        check(RoadVoice.find(e).work()==RoadBook.at(0,i),"route "+i);
        people.add(e);
    }

    @Override protected void record(){
        square("sack",16);
        client.waitTicks(29);
        server(()->{
            worker(0,RoadHand.MILLER);
            worker(1,null);
            worker(2,RoadHand.BEEKEEPER);
            worker(3,RoadHand.HERBALIST);
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().clearContent();
            check(RoadBook.of(p).equals(RoadBook.EMPTY),"fresh itinerary");
        });
        client.runOnClient(mc->{mc.options.guiScale().set(3);mc.resizeGui();});
        use(0,ItemStack.EMPTY);
        server(()->check(user().containerMenu instanceof MerchantMenu,"miller still offers ordinary trades"));
        key(InputConstants.KEY_ESCAPE);
        talk(0);
        picture("miller");
        pick(0);
        for(int i=0;i<4;i++){
            int leg=i;
            if(i==0)picture("ask");
            pick(i%2);
            server(()->{
                var state=RoadBook.of(user());
                var sender=RoadBook.at(0,leg);
                check(state.pending(sender) && state.second(sender)==(leg%2==1),"pending "+leg);
                check(state.giveTo(sender)==state,"wrong destination");
            });
            if(i==0)picture("address");
            key(InputConstants.KEY_ESCAPE);
            if(i==0)journal(false);
            talk((i+1)%4);
            pick(0);
            server(()->{
                var p=user();
                check(RoadBook.of(p).count(0)==leg+1,"delivery "+leg);
                check(p.getInventory().countItem(Items.EMERALD)==2*(leg+1),"duplicate payout "+leg);
            });
            picture("reply"+i);
            pick(0);
        }
        server(()->{
            var p=user();
            saved=RoadBook.of(p);
            check(saved.complete(0) && saved.reply()==10,"complete");
            check(!RoadBook.ready(p,0) && !RoadBook.provision(p,1),"locked supplies");
            check(p.getInventory().countItem(Items.GOLDEN_CARROT)==6,"first basket");
        });
        picture("basket");
        key(InputConstants.KEY_ESCAPE);
        talk(2);
        pick(2);
        server(()->check(user().getInventory().countItem(Items.GOLDEN_CARROT)==6,"two shops one day"));
        key(InputConstants.KEY_ESCAPE);
        journal(true);
    }

    private void journal(boolean done){
        key(InputConstants.KEY_H);
        client.waitForScreen(LoreJournalScreen.class);
        client.runOnClient(mc->((LoreJournalScreen)mc.gui.screen()).showTab("roads"));
        client.waitTicks(6);
        var text=client.computeOnClient(mc->String.join(" ",((LoreJournalScreen)mc.gui.screen()).text("roads")));
        picture(done?"record":"itinerary");
        check(!text.contains("road.wildercord.") && text.contains("The Flour Sack"),"translation "+text);
        check(text.contains("interest")==done,"reply hidden until delivered");
        check(done?text.contains("4 / 4"):text.contains("Pay an old tab"),"journal "+text);
        key(InputConstants.KEY_ESCAPE);
    }

    private void use(int i,ItemStack held){
        server(()->{
            var e=people.get(i);
            var p=user();
            p.setItemInHand(InteractionHand.MAIN_HAND,held);
            p.teleportTo(level,e.getX(),e.getY(),e.getZ()+2.1,Set.<Relative>of(),180,10,false);
        });
        client.waitTicks(10);
        client.getInput().pressKey(o->o.keyUse);
        client.waitTicks(8);
    }

    private void talk(int i){
        use(i,new ItemStack(i%2==0?Items.FEATHER:Postbag.CASE));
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
        client.takeScreenshot(TestScreenshotOptions.of("sack_"+name).disableCounterPrefix());
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var next=save.open()){
            world=next;
            client.waitTicks(40);
            next.getServer().runOnServer(s->{
                level=s.overworld();
                var p=user();
                check(RoadBook.of(p).equals(saved) && !RoadBook.provision(p,0),"save day");
                for(int i=0;i<4;i++)people.set(i,(Mob)level.getEntity(people.get(i).getUUID()));
            });
            client.waitFor(mc->RoadBook.of(mc.player).equals(saved),100);
            next.getServer().runCommand("time add 24000");
            client.waitTicks(9);
            server(()->check(RoadBook.ready(user(),0),"dawn"));
            talk(1);
            pick(2);
            server(()->{
                check(user().getInventory().countItem(Items.GOLDEN_CARROT)==12,"second basket");
                check(!RoadBook.ready(user(),0) && !RoadBook.provision(user(),0),"duplicate");
            });
            key(InputConstants.KEY_ESCAPE);
            System.out.println("ROAD MAIL real trades, feather and satchel, two decisions each way, dawn and restart");
        }
    }
}
