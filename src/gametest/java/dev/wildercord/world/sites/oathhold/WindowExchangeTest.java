package dev.wildercord.world.sites.oathhold;

import dev.wildercord.client.ConversationScreen;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.world.sites.MarketCartsTest;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.LaneTrip.*;
import static dev.wildercord.world.sites.oathhold.WindowOrder.*;
import static dev.wildercord.world.sites.oathhold.WindowScene.*;

/** Follow the two actual posts sharing one existing anvil window. Only
 * the visitor and the day move by command. Let both residents find one
 * another, finish the conversation, go home and walk back unaided. */
public class WindowExchangeTest extends MarketCartsTest {
    private static final int X=-724,Z=-395;
    private final BlockPos desk=new BlockPos(X,171,Z);
    private OathholdCitizen maker,customer;
    private UUID owner;
    private WindowOrder saved;
    protected int choice(){return WindowCall.SECOND;}
    @Override protected int distance(){return 6;}
    @Override protected int delay(boolean first){return first?60:8;}
    @Override protected int fieldOfView(){return 69;}
    private String frame(String event){return "window_"+choice()+"_"+event;}
    private WindowOrder work(){return WindowOrder.at(customer,desk);}
    private WindowScene scene(){return WindowScene.of(maker.walkAbout());}
    private long age(){return level.getGameTime()-begin(maker.walkAbout());}
    private String trace(){
        return "t="+level.getGameTime()+" day="+level.getOverworldClockTime()+" "+scene()+"+"+age()+
            " "+maker.neighbourName()+" "+maker.position()+" "+act(maker.walkAbout())+
            " "+customer.neighbourName()+" "+customer.position()+" "+act(customer.walkAbout())+" "+work();
    }
    private void until(String event,int ticks,BooleanSupplier condition){
        for(int t=0;t<=ticks;t+=2){
            if(world.getServer().computeOnServer(s->condition.getAsBoolean()))return;
            if(t%480==0)server(()->System.out.println("WINDOW "+event+" "+trace()));
            client.waitTicks(2);
        }
        server(()->check(false,event+" "+trace()));
    }
    private void items(){
        // Item components are bound in the running game.
        UUID one=UUID.randomUUID(),two=UUID.randomUUID(),witness=user().getUUID();
        for(var craft:Lane.Use.values()){
            var receipt=new WindowOrder(one,two,"One","Two",desk,craft.ordinal(),true,witness,false,17,0,WAITING);
            var wrong=new WindowOrder(one,two,"One","Two",desk.north(),craft.ordinal(),true,witness,false,17,0,WAITING);
            var trader=new SimpleContainer(3);
            var neighbour=new SimpleContainer(1);
            trader.setItem(0,wrong.sample());
            trader.setItem(1,receipt.plan().sample());
            check(!receipt.pass(trader,neighbour),"took the wrong sample at "+craft);
            trader.setItem(2,receipt.sample());
            neighbour.setItem(0,new ItemStack(Items.FEATHER));
            check(!receipt.pass(trader,neighbour) && receipt.find(trader)==2,"overfilled "+craft);
            neighbour.removeItem(0,1);
            check(!receipt.pass(trader,trader) && receipt.pass(trader,neighbour)
                && !receipt.pass(trader,neighbour),"invalid transfer "+craft);
            check(receipt.find(trader)==-1 && receipt.find(neighbour)==0 && wrong.find(trader)==0
                && wrong.find(neighbour)==-1 && ItemStack.isSameItemSameComponents(receipt.plan().sample(),
                trader.getItem(1)),"sample lost "+craft);
        }
    }
    private void findPair(){
        maker=null;customer=null;
        int found=0;
        for(var m:level.getEntitiesOfClass(OathholdCitizen.class,new AABB(desk).inflate(41,6,41))){
            var trip=m.errand();
            if(trip==null || trip.shops().size()!=1 || !desk.equals(trip.marker(m.workplace(),level.getGameTime())))continue;
            check(trip.shops().getFirst().trade()==Lane.Use.ANVILS,"wrong counter");
            if(trip.keeper())maker=m;else customer=m;
            found++;
        }
        check(found==2 && maker!=null && customer!=null,"window roster "+found);
        check(level.getBlockState(desk).is(Blocks.CHISELED_TUFF_BRICKS),"missing counter");
        check(maker.hasCustomName() && customer.hasCustomName(),"nameless pair");
    }
    private void open(OathholdCitizen actor,String frame){
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().setSelectedSlot(8);
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.FEATHER));
            // Approach from the lane, out of the way of either person
            // and the parcel moving between them. Match the actual floor.
            for(double dx:new double[]{1.86,1.49,2.23,1.15,2.61})for(double dz:new double[]{-.36,0,.41})
            for(double dy:new double[]{0,-.5,-1,.5}){
                var at=actor.position().add(dx,dy,dz);
                var box=p.getBoundingBox().move(at.subtract(p.position()));
                if(!level.noCollision(p,box) || level.noCollision(p,box.move(0,-.15,0)))continue;
                float yaw=(float)Math.toDegrees(Math.atan2(dx,-dz));
                p.teleportTo(level,at.x,at.y,at.z,Set.of(),yaw,(float)Math.toDegrees(Math.atan2(dy+.25,dx)),false);
                if(!p.hasLineOfSight(customer) || !p.hasLineOfSight(maker))continue;
                actor.mobInteract(p,InteractionHand.MAIN_HAND);
                check(FolkTalk.listening(p,actor),"feather did not open "+trace());
                return;
            }
            throw new AssertionError("no footing on the lane "+trace());
        });
        client.waitForScreen(ConversationScreen.class);client.waitTicks(5);picture(frame(frame));
    }
    private void show(){
        client.runOnClient(mc->{
            if(mc.gui.hud.isHidden())mc.gui.hud.toggle();
            mc.gui.hud.getChat().clearMessages(false);
        });
    }
    private void street(){
        server(()->{
            var p=user();
            p.setGameMode(GameType.SPECTATOR);
            p.teleportTo(level,X+4.54,170.12,Z+.48,Set.of(),90,4,false);
        });
        client.waitTicks(7);
    }
    private void join(){
        until("a real pair",3*CYCLE+400,()->scene()==QUESTION && age()>=78 && age()<174);
        server(()->{
            var a=maker.walkAbout();var b=customer.walkAbout();
            int elapsed=(int)age();
            check(WindowCall.of(maker)!=null && WindowCall.of(maker)==WindowCall.of(customer)
                && begin(a)==begin(b) && seller(a) && !seller(b),"missing partner "+trace());
            check(WindowTalk.words(a,elapsed).isEmpty()!=WindowTalk.words(b,elapsed).isEmpty(),"wrong speaker");
            check(work()==null,"premature order");
        });
        check(client.computeOnClient(mc->mc.gui.screen()==null),"grabbed the pedestrian");
        picture(frame("overheard"));
        if(choice()!=0){
            open(choice()==WindowCall.FIRST?customer:maker,"join");
            pick(0);picture(frame("permission"));
            pick(2);picture(frame("answer"));
            server(()->check(work()==null,"took a decision before consent"));
            pick(choice()==WindowCall.SECOND?1:choice()==WindowCall.PUSH?3:0);
            picture(frame("decision"));leave();street();
        }
        until("a decision",345,()->work()!=null);
        server(()->{
            saved=work();
            check(saved.stage()==WAITING && saved.equals(WindowOrder.at(maker,desk)),"unequal orders");
            check(saved.find(maker.getInventory())>=0 && saved.find(customer.getInventory())<0,"sample before "+trace());
            check(saved.helper().equals(choice()==0?LifeHistory.NONE:owner),"invented visitor");
            check(saved.pushed()==(choice()==WindowCall.PUSH),"wrong pressure");
            if(choice()==WindowCall.FIRST || choice()==WindowCall.SECOND)
                check(saved.change()==(choice()==WindowCall.SECOND),"changed player's decision");
            check(Life.history(maker).last(customer.getUUID(),PROMISE)!=null,"promise missing");
            check(SupperBook.of(user()).equals(SupperBook.EMPTY),"changed supper");
            System.out.println("WINDOW committed "+trace());
        });
    }
    @Override protected void record(){
        time(15800);
        place(frame("street"),-771,-448,-685,-359,c->{
            OathholdOuterWards.build(c);
            OathholdPopulation.build(c);
        });
        server(()->OathholdLaw.registerCityNow(level,0,169,0));
        view("street",X+4.2,3.36,Z,X+1,3.2,Z);
        show();
        server(()->{
            owner=user().getUUID();
            user().getInventory().clearContent();
            items();findPair();
            check(work()==null,"new world inherited work");
        });
        time(3340);
        join();
        // Close while the item is still in the maker's ordinary inventory.
    }
    private void deliver(){
        if(saved.pushed()){
            time(27340);
            server(()->check(work().next(day(level.getOverworldClockTime()))==PASSING,"pressure ignored"));
        }
        time((int)(saved.due()*24000+3340));
        until("present the sample",3*CYCLE+150,()->scene().delivery() && age()>=150 && age()<245);
        picture(frame("ready"));
        until("start transfer",170,()->scene().delivery() && age()>=CONTACT-15);
        server(()->check(work().stage()==WAITING && work().find(maker.getInventory())>=0,"early handoff "+trace()));
        picture(frame("give"));
        until("contact",60,()->work().stage()==GIVEN);
        server(()->{
            var stamp=Life.history(maker).last(customer.getUUID(),KEPT);
            check(stamp!=null && stamp.when()==begin(maker.walkAbout())+CONTACT,"wrong transfer tick "+trace());
            check(work().find(maker.getInventory())<0 && work().find(customer.getInventory())>=0,"parcel vanished");
            check(work().equals(WindowOrder.at(maker,desk)) && !work().redeemable(customer.getUUID(),owner),
                "out of step "+trace());
            saved=work();
            System.out.println("WINDOW transfer "+trace());
        });
        picture(frame("received"));
    }
    private void returnVisit(){
        time((int)(saved.week()*24000+3340));
        until("returning neighbours",3*CYCLE+300,()->(scene()==WEEK || scene()==RESULT) && age()>=76);
        picture(frame("week"));
        until("the whole story",275,()->work().stage()==RETURNED);
        server(()->{
            check(work().find(customer.getInventory())>=0 && Life.history(customer).last(maker.getUUID(),RETURN)!=null,
                "no memory of the last visit");
            check(work().redeemable(customer.getUUID(),owner)==(choice()!=0 && !saved.pushed()),"wrong recipient");
        });
        if(choice()!=0 && !saved.pushed()){
            open(customer,"friend");
            pick(3);picture(frame("recalled"));
            var story=saved.plan().later();
            String[] words={story.one(),story.two(),story.three(),story.four()};
            client.runOnClient(mc->{
                var recent=dev.wildercord.client.SpeakingPace.recent();
                check(recent.size()>=5,"missing turns in the neighbours' story");
                for(int i=0;i<4;i++){
                    String who=i%2==0?saved.visitorName():saved.makerName();
                    check(recent.get(recent.size()-5+i).getString().equals(who+"   "+words[i]),
                        "remembered the wrong speaker for "+words[i]);
                }
            });
            pick(0);picture(frame("sample"));
            server(()->{
                check(work().stage()==COLLECTED && work().find(user().getInventory())>=0
                    && work().find(customer.getInventory())<0,"no gift "+trace());
                check(!work().give(customer,user(),day(level.getOverworldClockTime())),"duplicate gift");
                check(Life.history(customer).last(owner,KEPT)!=null && Life.history(user()).last(customer.getUUID(),GIFT)!=null,
                    "forgot who helped");
            });
            leave();
        }
        server(()->System.out.println("WINDOW week "+trace()));
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            world=again;client.waitTicks(61);
            again.getServer().runOnServer(server->{
                level=server.overworld();
                findPair();
                check(owner.equals(user().getUUID()) && saved.equals(work()) && saved.equals(WindowOrder.at(maker,desk)),
                    "appointment after load "+trace());
                check(saved.find(maker.getInventory())>=0 && saved.find(customer.getInventory())<0,
                    "inventory after load "+trace());
            });
            show();street();deliver();returnVisit();
        }
    }
}
