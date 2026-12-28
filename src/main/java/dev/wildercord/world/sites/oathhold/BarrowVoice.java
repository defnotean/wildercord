package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import java.util.ArrayList;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;
import static dev.wildercord.world.sites.oathhold.BarrowBook.*;

/** The first reply is always a question or an invitation. Give the
 * visitor a distinct confirmation before a permanent choice. */
public record BarrowVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    @Override public String key(){return "barrow/"+actor.barrow().id();}
    @Override public Component place(){return Component.literal(actor.barrow().street()+"   ·   Last on the Cart");}
    @Override public void listen(ServerPlayer p,boolean first,boolean done){actor.listenAtWindow(p,first,done);}
    @Override public Page page(int n,VisitorBook b){return menu(actor.barrow(),n,0,false);}
    @Override public Page page(ServerPlayer p,int n,VisitorBook b){
        if(!nearby(actor,p))return new Page(Component.literal("Wait for me where the awnings begin."),0);
        var r=actor.barrow();
        var show=menu(r,n,book(p),available(p,r.ward()));
        choose(p,actor,n);
        return show;
    }
    static Page menu(BarrowFolk r,int n,long page,boolean gift){
        var story=r.tale();
        int old=state(page,r.block());
        String a=story.name(1),b=story.name(2),item=story.item();
        if(r.seller()){
            if(n==1 && old==0)return next("Take "+item+". Look for "+a+" and "+b+" on this block. Ask them what they'd do with it. You can pick one, or bring it back.",1);
            if(n==2 && old==3)return next("Safe and sound. I'll hang on to it for you.",1);
            if(n==4 && gift)return next(reward(r.ward())+" for three minutes. Come back after dawn and ask for me or any cart on "+r.street()+".",2);
            if(n==5)return next("Hold a crouch when you speak to me to see the stock. One gift on this road earns "+reward(r.ward())+" once a day at any of our carts. /adventurer carts",1);
            if(n==6)return next(story.offer(),1);
            var choices=new ArrayList<FolkTalk.Choice>();
            if(old==0)choices.add(ask("I'll take it along.",1));
            if(old==3)choices.add(ask("Give it back for now.",2));
            if(gift)choices.add(ask("A little "+reward(r.ward())+"?",4));
            if(delivered(old))choices.add(ask("How did you get it?",6));
            choices.add(ask("What do you have for sale?",5));
            String line=old==3?"Try either end of the block for "+a+" and "+b+". Still got "+item+"?":
                !delivered(old)?story.offer():story.name(old)+" had "+item+". Go and see how they're both getting on.";
            return new Page(Component.literal(line),choices,delivered(old)?2:1);
        }
        var bid=story.visitor(r.part());
        if(delivered(old)){
            if(n==6)return next(bid.wish(),2);
            if(n==9)return next("Look for "+PocketMarket.source(r).name()+" under the eaves behind the shops. Ask for a seal. /adventurer market",2);
            return new Page(Component.literal(old==r.part()?bid.kept():bid.shared()),2,
                ask("What were you hoping to do?",6),ask("Who made it?",9));
        }
        if(old==3){
            if(n==3)return next(bid.kept(),2);
            if(n==8)return next("Ask "+story.name(3-r.part())+". You’ll find us at opposite ends of the street while we wait for the cart.",1);
            if(n==7)return new Page(Component.literal("Really? There's only one. If I keep it, "+story.name(3-r.part())+" will have to find another way."),
                1,ask("It's yours to keep.",3),ask("I'll think about it.",0));
            return new Page(Component.literal(bid.wish()),1,ask("Would you like "+item+"?",7),ask("Who else needs it?",8));
        }
        if(n==8)return next("Try "+story.keeper()+" on this block. Look for the wheels and the little brass lamp.",1);
        return new Page(Component.literal(bid.wish()),1,ask("Where can I find "+item+"?",8));
    }
}
