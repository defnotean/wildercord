package dev.wildercord.world.sites.oathhold;

import dev.wildercord.client.ConversationScreen;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Life;
import dev.wildercord.world.sites.CrewWalkTest;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.BedBlock;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype.FISHMONGER_SAILOR;

/**
 * One injured merchant, one visitor on a free morning. No appointment,
 * route, arrival, stock or memories are injected. Their actual shift
 * and upstairs bedroom are in this harbour clip. Check the player's
 * conversation, normal trading, return and a saved witness account.
 */
public final class MindingTheCounterTest extends CrewWalkTest {
    private OathholdCitizen owner,helper;
    private UUID caller;
    private float before;
    @Override protected int distance(){return 6;}
    @Override protected int fieldOfView(){return 65;}
    @Override protected int delay(boolean first){return first?46:7;}

    private OathholdCitizen merchant(int x,int z,int shift){
        var home=CivicRoads.find(x,1,z,FISHMONGER_SAILOR);
        var counter=BlockPos.containing(pos(x,1,z));
        var m=OathholdContent.CITIZEN.create(level,EntitySpawnReason.STRUCTURE);
        m.setUUID(new UUID(home.post,shift));
        m.configure(FISHMONGER_SAILOR,x,1,z,counter,5);
        m.snapTo(counter.getX()+.5,counter.getY(),counter.getZ()+.5,0,0);
        m.finalizeSpawn(level,level.getCurrentDifficultyAt(counter),EntitySpawnReason.STRUCTURE,null);
        check(m.ordinary() && level.addFreshEntity(m),"invalid merchant "+m.neighbourName());
        System.out.println("COUNTER "+PostNews.fullName(m)+" "+m.getUUID()+" post "+counter);
        return m;
    }
    private String describe(OathholdCitizen m){
        var day=m.day();
        return m.neighbourName()+" "+m.position()+" "+m.activity()+" goal "+day.goal()+" road "+day.road()+
            " step "+day.feet.index()+" stalled "+day.feet.stuck()+" relief "+(day.relief!=null);
    }
    private void until(String label,int limit,BooleanSupplier ready){
        for(int t=0;t<limit;t+=4){
            if(world.getServer().computeOnServer(s->ready.getAsBoolean()))return;
            client.waitTicks(4);
        }
        server(()->check(ready.getAsBoolean(),label+" "+describe(helper)+" / "+describe(owner)));
    }
    private void ask(boolean away){
        var id=helper.getUUID();
        meet("Gideon",away?"counter_open":"back_on_duty",m->id.equals(m.getUUID()),true);
        pick(0); // How's your day?
        pick(2); // Who works near here?
        pick(0); // The person whose counter was entrusted to Gideon.
        var line=client.computeOnClient(mc->((ConversationScreen)mc.gui.screen()).getNarrationMessage().getString());
        check(line.contains("Darius") && line.contains(away?"minding the counter":"took the counter back"),line);
        check(!line.contains("660") && !line.contains("bed"),"private details shared");
        System.out.println("COUNTER "+line);
        picture(away?"counter_cover":"counter_handed_back");
        if(away){
            pick(0);
            check(client.computeOnClient(mc->((ConversationScreen)mc.gui.screen()).getNarrationMessage()
                .getString().contains("I'll say you called")),"message not accepted");
            picture("counter_left_word");
            server(()->check(LeftWord.waiting(Life.history(owner),caller,level.getGameTime())==null,
                "owner learned the message from another street"));
        }
        leave();
    }
    private void trade(){
        server(()->{
            var p=user();
            check(!FolkTalk.listening(p,helper) && helper.day().relief!=null,"missing attendant");
            p.setGameMode(GameType.SURVIVAL);
            helper.mobInteract(p,InteractionHand.MAIN_HAND);
            check(p.containerMenu instanceof MerchantMenu && helper.isTrading() && !owner.isTrading() &&
                !helper.getOffers().isEmpty(),"ordinary stock unavailable");
        });
        client.waitTicks(8);
        picture("counter_trade");
        server(()->{
            check(helper.day().relief!=null && helper.day().relief.minding(helper),"trade ended the cover");
            user().closeContainer();
            user().setGameMode(GameType.SPECTATOR);
        });
    }
    private void remembered(OathholdCitizen a,OathholdCitizen b){
        check(Life.history(a).last(b.getUUID(),COVERED)!=null && Life.history(b).last(a.getUUID(),RETURN)!=null,
            "missing directed memories");
        var notes=b.day().news().records(a.level().getGameTime(),a.level().getOverworldClockTime());
        check(notes.stream().anyMatch(n->n.event()==PostNews.RETURNED && n.id().equals(a.getUUID())),"missing witnessed return");
        check(a.day().relief==null && b.day().relief==null,"lingering claim");
        var word=LeftWord.waiting(Life.history(a),caller,a.level().getGameTime());
        check(word!=null && word.witness().equals(b.getUUID()),"actual caller and source");
    }

    @Override protected void record(){
        place("relief",-436,621,-396,676,c->{
            OathholdTerrain.prepareChunk(c);
            OathholdFortifications.build(c);
            OathholdInnerCore.build(c);
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdSectorPiece.homes(c);
        });
        time(1760);
        view("street",-413.52,2.62,644.17,-416.5,2.15,641);
        loaded(-416,0,641);
        server(()->{
            OathholdLaw.registerCityNow(level,0,169,0);
            user().setGameMode(GameType.SURVIVAL);
            caller=user().getUUID();
            owner=merchant(-416,641,2);
            helper=merchant(-420,645,14);
            check(owner.day().bedReady(),"real upstairs bedroom");
            owner.setHealth(owner.getMaxHealth()*.45F);
            before=owner.getHealth();
        });
        try{
            world.getServer().runCommand("gamerule advance_time true");
            until("no offer",194,()->owner.day().relief!=null && helper.day().relief==owner.day().relief);
            picture("counter_offer");
            client.waitTicks(87);
            picture("counter_agreement");
            until("no handover",206,()->helper.day().relief!=null && helper.day().relief.minding(helper) &&
                owner.distanceToSqr(helper)>14);
            server(()->check(Life.history(owner).last(helper.getUUID(),COVERED)==null,"credit before returning"));
            ask(true);
            trade();
            until("no nap",470,()->owner.isSleeping());
            server(()->{
                var pillow=owner.day().home().bed(owner.workplace());
                check(owner.getSleepingPos().orElseThrow().equals(pillow) && level.getBlockState(pillow).getValue(BedBlock.OCCUPIED),
                    "lying in own bed");
                check(helper.day().relief.minding(helper) && helper.day().road()==5,"unattended counter");
                check(LeftWord.waiting(Life.history(owner),caller,level.getGameTime())==null,"word teleported");
                System.out.println("COUNTER nap "+level.getGameTime()+" "+describe(owner)+" / "+describe(helper));
            });
            view("upstairs",-424.1,7.62,658.02,-424.8,6.67,660);
            client.waitTicks(63);
            server(()->check(owner.isSleeping() && owner.getHealth()==before,"early recovery"));
            until("no return",610,()->PostNews.atPost(owner) && Life.history(owner).last(helper.getUUID(),COVERED)!=null);
            view("return",-413.52,2.62,644.17,-416.5,2.15,641);
            until("visitor stayed away",288,()->PostNews.atPost(helper));
            server(()->{
                check(owner.getHealth()>before,"no effect from actual rest");
                remembered(owner,helper);
                System.out.println("COUNTER return "+level.getGameTime()+" "+describe(owner)+" / "+describe(helper));
            });
            ask(false);
        }finally{
            world.getServer().runCommand("gamerule advance_time false");
        }
    }
    @Override protected void afterClose(TestWorldSave save){
        var a=owner.getUUID();
        var b=helper.getUUID();
        try(var opened=save.open()){
            world=opened;
            var s=opened.getServer();
            s.waitFor(server->server.overworld().getEntity(a)!=null && server.overworld().getEntity(b)!=null,370);
            s.runOnServer(server->{
                level=server.overworld();
                owner=(OathholdCitizen)level.getEntity(a);
                helper=(OathholdCitizen)level.getEntity(b);
                remembered(owner,helper);
                System.out.println("COUNTER saved witness, both memories, no live claim");
            });
            client.waitTicks(21);
            until("reply still private",800,()->owner.freeForWork() && !owner.day().call().talking() && owner.willing(user()));
            meet("Darius","counter_called_back",m->m.getUUID().equals(a),true);
            var words=client.computeOnClient(mc->((ConversationScreen)mc.gui.screen()).getNarrationMessage().getString());
            check(words.contains("Gideon said you came looking for me"),words);
            pick(0);
            picture("counter_checked_in");
            server(()->{
                var h=Life.history(owner);
                check(LeftWord.waiting(h,caller,level.getGameTime())==null,"answered twice");
                check(h.last(caller,SHARED)!=null && h.last(caller,SHARED).subject().equals(LeftWord.CHECKED),"lost reply");
                System.out.println("COUNTER second visit "+words);
            });
            leave();
        }
    }
}
