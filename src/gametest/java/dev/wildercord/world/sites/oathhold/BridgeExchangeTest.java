package dev.wildercord.world.sites.oathhold;

import dev.wildercord.client.ConversationScreen;
import dev.wildercord.client.oathhold.StreetVoices;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.Speech;
import dev.wildercord.world.sites.CrewWalkTest;
import java.util.EnumMap;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.BridgeBook.*;
import static dev.wildercord.world.sites.oathhold.GateHours.Job.*;

/** The actual inner Sovereign Sun bridge. Only the visitor moves by
 * command. Approach mid-sentence, then let the same three people come
 * back across the bridge and demonstrate what they agreed to do. */
public class BridgeExchangeTest extends CrewWalkTest {
    private final EnumMap<GateHours.Job,UUID> workers=new EnumMap<>(GateHours.Job.class);
    private BridgeBook saved;
    private UUID visitor;
    protected boolean timeout(){return false;}
    protected boolean unaided(){return false;}
    private boolean paid(){return !timeout() && !unaided();}
    @Override protected int delay(boolean first){return first?63:9;}
    @Override protected int fieldOfView(){return 69;}
    @Override protected int distance(){return 7;}
    private String scene(String label){return "bridge_"+(paid()?"pair":timeout()?"lapsed":"alone")+"_"+label;}
    private OathholdCitizen worker(GateHours.Job role){return (OathholdCitizen)level.getEntity(workers.get(role));}
    private BridgeTalk meeting(){return BridgeBook.meet(worker(DRUM));}
    private BridgeBook order(){return BridgeBook.read(worker(DRUM));}
    private void findCrew(){
        int count=0;
        for(var a:level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(-30,1,212),pos(30,37,236)))){
            var f=a.watch();
            if(f==null || !f.atDrum())continue;
            check(f==GateHours.get(f.job().ordinal()+1) && a.getName().getString().contains(f.name()),"wrong crew "+f);
            var last=workers.putIfAbsent(f.job(),a.getUUID());
            check(last==null || last.equals(a.getUUID()),"changed worker "+f.name());
            count++;
        }
        check(count==3 && workers.size()==3,"expected three on the bridge "+workers);
    }
    private String trace(){
        var m=meeting();
        var out=new StringBuilder("t="+level.getGameTime()+" "+order()+" turn="+(m==null?0:m.turn()));
        for(var j:workers.keySet()){
            var a=worker(j);
            out.append(" ").append(a.watch().name()).append(" ").append(a.position()).append("/").append(a.lighting());
        }
        return out.toString();
    }
    private void until(String label,int ticks,BooleanSupplier ok){
        for(int i=0;i<=ticks;i+=3){
            if(world.getServer().computeOnServer(s->ok.getAsBoolean()))return;
            if(i%420==0)server(()->System.out.println("BRIDGE "+label+" "+trace()));
            client.waitTicks(3);
        }
        server(()->check(false,label+" "+trace()));
    }
    private void show(){
        client.runOnClient(mc->{
            if(mc.gui.hud.isHidden())mc.gui.hud.toggle();
            mc.gui.hud.getChat().clearMessages(false);
        });
    }
    private void stock(){
        var bag=user().getInventory();
        bag.clearContent();
        bag.setSelectedSlot(8);
        var keepsake=new ItemStack(Items.STRING);
        keepsake.set(DataComponents.CUSTOM_NAME,Component.literal("Grandad's bowstring"));
        bag.setItem(4,keepsake);
        bag.setItem(5,new ItemStack(Items.STRING,2));
        check(BridgeBook.material(bag)==5,"did not spare the keepsake");
    }
    private void balance(int plain){
        var bag=user().getInventory();
        check(bag.getItem(4).getCount()==1 && bag.getItem(4).has(DataComponents.CUSTOM_NAME)
            && bag.getItem(5).getCount()==plain && bag.countItem(Items.STRING)==plain+1,"changed string count");
    }
    private void join(){
        var p=user();
        p.setGameMode(GameType.SURVIVAL);
        p.getInventory().setSelectedSlot(8);
        for(double dz:new double[]{1.78,2.07,1.51,1.2,-1.11})
        for(double dx:new double[]{.34,0,.75,-.47,1.12,-.92}){
            var at=pos(dx,26,224+dz);
            var box=p.getBoundingBox().move(at.subtract(p.position()));
            if(!level.noCollision(p,box) || level.noCollision(p,box.move(0,-.15,0)))continue;
            float yaw=(float)Math.toDegrees(Math.atan2(dx-.38,-dz-.4));
            p.teleportTo(level,at.x,at.y,at.z,Set.of(),yaw,7,false);
            if(p.distanceToSqr(worker(BRASS))<9 && workers.keySet().stream().allMatch(j->
                p.distanceToSqr(worker(j))<=36 && p.hasLineOfSight(worker(j)) && worker(j).hasLineOfSight(p)))return;
        }
        throw new AssertionError("no place to listen "+trace());
    }
    private void checkTurn(GateHours.Job speaker,int mark){
        var m=meeting();
        check(m!=null && m.testing==(mark!=OPEN) && Math.abs(worker(ROPE).distanceTo(worker(BRASS))-2.28)<.16,
            "workers did not return to their marks "+trace());
        for(var j:workers.keySet()){
            var a=worker(j);
            int view=BridgeTurn.frame(a,level.getGameTime());
            check(BridgeBook.meet(a)==m && a.lighting() && BridgeTurn.active(a)
                && BridgeTurn.mark(view)==mark && BridgeTurn.test(view)==m.testing
                && BridgeTurn.speaking(view)==(speaker==j),"bad turn "+j+" "+trace());
        }
    }
    private void hearLate(){
        until("Florian's reply",1910,()->meeting()!=null && !meeting().testing && meeting().turn()==2);
        server(()->{
            check(user().distanceToSqr(worker(BRASS))>13*13,"already within earshot");
            checkTurn(BRASS,OPEN);
            join();
        });
        var id=workers.get(BRASS);
        var reply=BridgeStory.at(0).brass();
        var key="bridge/0_0_1";
        client.waitFor(mc->{
            if(!(mc.level.getEntity(id) instanceof OathholdCitizen a) || !BridgeTurn.active(a)
                || !BridgeTurn.speaking(BridgeTurn.frame(a,mc.level.getGameTime())))return false;
            var heard=StreetVoices.status(a.getId());
            return heard!=null && key.equals(heard.key()) || StreetVoices.remark().equals(reply);
        },43);
        check(client.computeOnClient(mc->mc.gui.screen()==null),"forced the visitor into dialogue");
        picture(scene("late"));
        until("Bram's turn",181,()->meeting()!=null && meeting().turn()==3);
        server(()->checkTurn(DRUM,OPEN));
        picture(scene("captain"));
    }
    private void propose(){
        if(unaided())return;
        String[] expected=new String[4];
        server(()->{
            var a=worker(BRASS);
            int turn=meeting().turn()-1;
            expected[0]=worker(BridgeStory.at(0).speaker(turn)).watch().name();
            expected[1]=a.watch().name();
            expected[2]=worker(ROPE).watch().name();
            expected[3]=worker(DRUM).watch().name();
            a.mobInteract(user(),InteractionHand.MAIN_HAND);
            check(FolkTalk.listening(user(),a),"unable to ask "+trace());
        });
        client.waitForScreen(ConversationScreen.class);client.waitTicks(5);
        client.runOnClient(mc->{
            var menu=(ConversationScreen)mc.gui.screen();
            check(menu.speakingName().getString().equals(expected[0]) && menu.getTitle().getString().contains(expected[1]),
                "the current voice or the person taking replies was lost");
            System.out.println("BRIDGE hearing "+expected[0]+", responding through "+expected[1]);
        });
        picture(scene("join"));pick(0);picture(scene("weigh"));
        client.runOnClient(mc->{
            var notes=dev.wildercord.client.SpeakingPace.recent();
            check(notes.size()>=2 && notes.get(notes.size()-2).getString().startsWith(expected[2]+"   ")
                && notes.getLast().getString().startsWith(expected[3]+"   "),"opinions under the wrong name");
        });
        pick(2);picture(scene("quote"));
        server(()->{
            check(order().plan()==OPEN,"an estimate became an order");
            balance(2);
        });
        if(timeout()){
            long estimate=world.getServer().computeOnServer(s->meeting().context());
            until("turn elapsed",358,()->meeting()==null || meeting().context()!=estimate);
            // The old Confirm button has no authority after the turn
            // expires. Let the server refresh the stale page.
            pick(0);picture(scene("late_reply"));
            client.runOnClient(mc->{
                var notes=dev.wildercord.client.SpeakingPace.recent();
                check(notes.stream().noneMatch(t->t.getString().contains("Give one plain string. Test both.")),
                    "expired confirmation entered the player's history");
                check(notes.getLast().getString().contains("Things have changed since you asked."),
                    "no chance to ask what changed after the estimate expired");
            });
            server(()->{
                balance(2);
                check(order().helper().equals(LifeHistory.NONE) && order().plan()!=BOTH,"accepted an expired offer");
            });
        }else{
            server(()->{
                var bag=user().getInventory();
                bag.removeItem(5,2);
                check(BridgeBook.material(bag)<0,"quoted a named keepsake");
            });
            pick(0);picture(scene("keep"));
            server(()->{
                balance(0);
                check(order().plan()==OPEN,"accepted the unavailable string");
                user().getInventory().setItem(5,new ItemStack(Items.STRING,2));
            });
            pick(0);pick(2);pick(0);picture(scene("promise"));
            server(()->{
                balance(1);
                check(order().plan()==BOTH && order().helper().equals(visitor) && order().pending(),
                    "paid suggestion "+trace());
            });
        }
        leave();
    }
    @Override protected void record(){
        street(scene("arch"),-51,174,51,274,true);
        time(1100);
        view(scene("outside"),.43,27.622,238.2,0,27.36,224);
        loaded(-19,25,224);
        show();
        server(()->{
            findCrew();visitor=user().getUUID();stock();
            check(order()==null || order().plan()==OPEN,"unexpected earlier work "+trace());
        });
        hearLate();propose();
        until("agreement",533,()->order()!=null && order().pending() && meeting()==null);
        server(()->{
            saved=order();
            check(saved.helper().equals(paid()?visitor:LifeHistory.NONE) && (saved.plan()==BOTH)==paid(),
                "wrong agreement "+trace());
            var captain=worker(DRUM);
            check(Life.history(captain).last(workers.get(BRASS),PROMISE)!=null
                && Life.history(captain).last(workers.get(ROPE),PROMISE)!=null,"unmade promise");
            for(var j:workers.keySet())check(FolkTalk.book(user()).find(WatchVoice.key(worker(j).watch()))==0,
                "used up the gate book "+j);
            balance(paid()?1:2);
            user().setGameMode(GameType.SPECTATOR);
            System.out.println("BRIDGE order "+trace());
        });
    }
    private void trade(){
        until("first trial",1889,()->meeting()!=null && meeting().testing && meeting().turn()==1);
        server(()->{
            checkTurn(ROPE,saved.plan());join();
            var p=user();
            var a=worker(BRASS);
            check(p.getMainHandItem().isEmpty(),"wrong hotbar slot");
            p.setShiftKeyDown(true);
            try{a.mobInteract(p,InteractionHand.MAIN_HAND);}
            finally{p.setShiftKeyDown(false);}
            check(p.containerMenu instanceof MerchantMenu && a.isTrading(),"rigger's service "+trace());
            var normal=a.localOffers(OathholdQuests.rank(p));var stock=a.getOffers();
            check(!normal.isEmpty() && normal.size()==stock.size(),"changed stock");
            for(int i=0;i<normal.size();i++)
                check(ItemStack.matches(normal.get(i).getResult(),stock.get(i).getResult()),"changed item "+i);
        });
        client.waitFor(mc->mc.player.containerMenu instanceof MerchantMenu,151);
        client.waitTicks(9);picture(scene("trade"));
        server(()->{
            check(meeting()==null && saved.equals(order()),"trade lost the paid order "+trace());
            for(var j:workers.keySet())check(!BridgeTurn.active(worker(j)),"still showing the trial "+j);
            balance(1);user().closeContainer();user().setGameMode(GameType.SPECTATOR);
        });
        client.waitTicks(10);
    }
    private void demonstration(){
        if(paid())trade();
        for(var j:new GateHours.Job[]{ROPE,BRASS,DRUM}){
            int n=j==ROPE?1:j==BRASS?2:3;
            until("trial "+j,n==1?1910:184,()->meeting()!=null && meeting().testing && meeting().turn()==n);
            server(()->checkTurn(j,saved.plan()));
            var id=workers.get(j);
            String key="bridge/0_"+saved.plan()+"_"+(n-1);
            String words=BridgeStory.at(0).trial(saved.plan()).reply(j);
            client.waitFor(mc->{
                if(!(mc.level.getEntity(id) instanceof OathholdCitizen a))return false;
                int state=BridgeTurn.frame(a,mc.level.getGameTime());
                if(!BridgeTurn.speaking(state) || !BridgeTurn.test(state) || BridgeTurn.mark(state)!=saved.plan()
                    || BridgeTurn.gesture(state)<.77)return false;
                if(Speech.get(key)==null)return StreetVoices.remark().equals(words);
                var v=StreetVoices.status(a.getId());
                return v!=null && key.equals(v.key()) && v.playing();
            },118);
            picture(scene("measure_"+j));
        }
        until("logging the test",191,()->order()!=null && order().tested() && meeting()==null);
        server(()->{
            var done=order();
            check(done.plan()==saved.plan() && done.helper().equals(saved.helper()) && done.round()>saved.round()
                && done.same(0,workers.get(ROPE),workers.get(BRASS),workers.get(DRUM)),"different order "+trace());
            var history=Life.history(worker(DRUM));
            check(history.last(workers.get(ROPE),KEPT)!=null && history.last(workers.get(BRASS),KEPT)!=null,
                "captain forgot the crew");
            check((history.last(visitor,KEPT)!=null)==paid(),"wrong visitor");
            var other=Life.history(worker(ROPE));
            check(other.last(workers.get(BRASS),done.plan()==CORD?SHARED:TRAINED)!=null,"forgot the other worker");
            balance(paid()?1:2);
            System.out.println("BRIDGE tested "+trace());
        });
    }
    private void interview(){
        var f=GateHours.get(DRUM.ordinal()+1);
        meet(f.name(),scene("book"),a->a.watch()==f);
        if(paid()){pick(4);picture(scene("report"));pick(0);}
        pick(3);picture(scene("bell"));pick(0);
        pick(0);picture(scene("interview"));
        server(()->{
            check(FolkTalk.book(user()).find(WatchVoice.key(f))==1,"missing old interview");
            check(order().tested() && order().plan()==saved.plan(),"changed result");
        });
        leave();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            world=again;
            client.waitFor(mc->mc.level!=null && mc.player!=null,262);
            client.waitTicks(59);
            again.getServer().runOnServer(s->{
                level=s.overworld();
                findCrew();
                check(visitor.equals(user().getUUID()) && saved.equals(order()),"order did not reload "+trace());
                user().teleportTo(level,.96,195.14,226.535,Set.of(),179,7,false);
            });
            show();demonstration();interview();
        }
    }
}
