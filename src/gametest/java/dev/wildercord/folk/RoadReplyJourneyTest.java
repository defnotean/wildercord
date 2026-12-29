package dev.wildercord.folk;

import dev.wildercord.world.sites.oathhold.LanternRegister;
import dev.wildercord.world.sites.oathhold.LampBook;
import dev.wildercord.world.sites.oathhold.SealedStory;
import dev.wildercord.town.WayfarerKeeper;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import static dev.wildercord.folk.RoadCompany.*;
import static dev.wildercord.folk.RoadHand.MILLER;
import static dev.wildercord.folk.RoadLetter.*;
import static dev.wildercord.folk.RoadTrip.*;
import static dev.wildercord.world.sites.oathhold.LanternStory.*;

public final class RoadReplyJourneyTest extends RoadReplyGallery {
    private int saved;
    private RoadLetter receipt;
    private RoadLetter first(){return RoadReplies.bag(guest()).find(DAWN);}

    @Override protected void record(){
        prepare();
        server(()->{
            seals(DAWN.bit()|WEDDING.bit(),true);
            saved=LanternRegister.letters(guest());
            check(!RoadReplies.mayShow(companion,guest()),"a stranger knew my story");
        });
        acquaintance();
        speak(companion);
        pick(3);
        pick(0);
        picture("kit");
        pick(1);
        server(()->check(first()!=null && first().other() && first().step()==Step.PLANNED,"wrong branch"));
        pick(0);
        pick(0);
        pick(1);
        close();
        server(()->check(trip(companion)!=null && trip(companion).quiet(),"quiet walk"));
        follow(Leg.HERE,null);
        client.waitTicks(54);
        server(()->check(first().step()==Step.SHARED && first().memory().orElseThrow().event()==Moment.DAWNLIGHT,
                "friend missed the quiet morning"));
        picture("dawn");
        leave();
        speak(companion);
        pick(3);pick(0);
        picture("sign");
        pick(0);
        close();
        server(()->{
            check(first().step()==Step.SEALED,"draft");
            var p=guest();
            var old=first();
            check(RoadReplies.post(companion,p,old).equals("changed"),"self post");
            face(keeper);
            var special=new ItemStack(Items.PAPER);
            special.set(DataComponents.CUSTOM_NAME,Component.literal("Private diary"));
            p.getInventory().setItem(7,special);
            check(RoadReplies.post(keeper,p,old).equals("paper") && !special.isEmpty(),"named paper spent");
            p.getInventory().setItem(5,new ItemStack(Items.PAPER,2));
        });
        speak(keeper);
        pick(3);pick(0);
        picture("second_post");
        pick(0);
        close();
        server(()->{
            var p=guest();
            receipt=first();
            check(receipt.step()==Step.POSTED && receipt.sent().orElseThrow().clerk().equals(Life.identity(keeper)),
                    "missed handoff "+receipt);
            check(RoadReplies.post(keeper,p,receipt).equals("changed") && p.getInventory().getItem(5).getCount()==1
                    && p.getInventory().getItem(7).has(DataComponents.CUSTOM_NAME),"duplicate cost");
            check(RoadReplies.receive(keeper,p,receipt).equals("changed"),"early mail");
            check(Life.history(keeper).last(Life.identity(p),LifeHistory.Event.CONFIDENCE)==null,
                    "the clerk read the sealed page");
        });
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var next=save.open()){
            world=next;
            client.waitTicks(35);
            next.getServer().runOnServer(s->{
                level=s.overworld();
                companion=(Villager)level.getEntity(original);
                keeper=(WayfarerKeeper)level.getEntity(clerk);
                check(companion!=null && keeper!=null && first().equals(receipt),"missing postmark after restart");
                face(companion);
            });
            next.getServer().runCommand("time add 24000");
            client.waitTicks(14);
            server(()->check(RoadReplies.receive(companion,guest(),receipt).equals("changed"),"only one dawn"));
            next.getServer().runCommand("time add 24000");
            client.waitTicks(104);
            server(()->{
                face(companion);
                var bag=guest().getInventory();
                for(int i=0;i<36;i++)if(bag.getItem(i).isEmpty())bag.setItem(i,new ItemStack(Items.GRAVEL));
                check(RoadReplies.receive(companion,guest(),receipt).equals("full")
                        && receipt.equals(first()) && bag.countItem(Items.WRITTEN_BOOK)==0,"private book dropped");
                for(int i=0;i<36;i++)if(bag.getItem(i).is(Items.GRAVEL))bag.setItem(i,ItemStack.EMPTY);
            });
            speak(companion);
            pick(3);pick(0);pick(0);
            picture("reply");
            server(()->{
                var p=guest();
                check(first().step()==Step.RECEIVED && RoadReplies.receive(companion,p,receipt).equals("changed"),
                        "a second claim");
                var bag=p.getInventory();
                check(bag.countItem(Items.WRITTEN_BOOK)==1,"missing or duplicate reply");
                for(int i=0;i<36;i++)if(bag.getItem(i).is(Items.WRITTEN_BOOK)){
                    var book=bag.getItem(i).get(DataComponents.WRITTEN_BOOK_CONTENT);
                    check(book!=null && book.author().equals(DAWN.writer) && book.pages().size()==2
                            && book.pages().get(0).raw().equals(RoadReplies.chapter(receipt,"answer")),
                            "wrong author or ending");
                }
            });
            pick(0);pick(0);pick(0);
            picture("reading");
            close();
            server(()->{
                check(first().step()==Step.TOLD,"unshared response");
                check(!RoadReplies.mayShow(keeper,guest()),"private reply shown to courier");
                check(LanternRegister.letters(guest())==saved && LampBook.number(saved)==2
                        && SealedStory.read(guest(),DAWN).other(),"Register was rewritten");
            });
            privatePicnic();
        }
    }

    private void privatePicnic(){
        speak(companion);
        pick(3);pick(1);pick(0);
        close();
        server(()->{
            var note=RoadReplies.bag(guest()).find(WEDDING);
            check(note!=null && note.privateWord(),"confidence");
            var bag=guest().getInventory();
            bag.setItem(3,new ItemStack(Items.APPLE));
            bag.setItem(4,new ItemStack(Items.BREAD));
            face(companion);
            check(start(companion,MILLER,guest(),Activity.PICNIC,false).equals("agreed"),"picnic start");
        });
        follow(Leg.HERE,null);
        server(()->check(confirm(companion,MILLER,guest(),Activity.PICNIC).equals("lay"),"spread cloth"));
        client.waitTicks(46);
        picture("cloth");
        follow(null,null);
        server(()->{
            var p=guest();
            var paid=RoadReplies.bag(p).find(WEDDING);
            check(paid.step()==Step.SHARED && paid.memory().get().event()==Moment.PICNIC,"actual picnic");
            check(RoadReplies.finish(companion,p,paid,false).equals("changed"),"broken confidence");
            check(RoadReplies.finish(companion,p,paid,true).equals("ours"),"private ending");
            check(!RoadReplies.mayShow(keeper,p) && p.getInventory().countItem(Items.WRITTEN_BOOK)==1,
                    "unwanted second letter");
            check(LanternRegister.letters(p)==saved && RoadBook.of(p).equals(RoadBook.EMPTY),"story drift");
            System.out.println("ROAD REPLY Kit branch B through two posts, full bag, save and two dawns, Vera private picnic");
        });
    }
}
