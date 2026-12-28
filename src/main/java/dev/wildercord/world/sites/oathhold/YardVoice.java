package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;

public record YardVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    private static final int TALE=1,SWAP=2,NEWS=3,SIGN=4,LEAD=5;
    public static String call(YardHand f){return YardTales.call(f);}
    @Override public String key(){return "yard/"+actor.yard().id();}
    @Override public Component place(){
        var f=actor.yard();
        return Component.literal(f.cart().street()+"   ·   "+f.title());
    }
    @Override public void listen(ServerPlayer p,boolean start,boolean done){actor.listenAtWindow(p,start,done);}
    @Override public Page page(int n,VisitorBook b){return words(actor.yard(),n,0,false,false,false);}
    @Override public Page page(ServerPlayer p,int n,VisitorBook b){
        var f=actor.yard();
        if(n==SIGN && f.maker())return next(PocketMarket.sign(p,actor),0);
        int side=BarrowBook.state(BarrowBook.book(p),f.block());
        return words(f,n,side,PocketMarket.read(p).stamped(f.block()),actor.parcel(),b.find(key())>0);
    }
    static String cart(YardHand f,int side){
        var r=f.cart();
        if(side==3)return "You've got "+r.tale().item()+". Ask "+r.person(1).name()+" and "+r.person(2).name()+" about it. Pick one and come back for a seal.";
        return "Look for "+r.name()+" with the little brass bell between the shops. Ask about "+r.tale().item()+". Come back when it has a home.";
    }
    static Page words(YardHand f,int n,int side,boolean known,boolean tray,boolean met){
        var r=f.cart();
        boolean gift=BarrowBook.delivered(side);
        if(n==TALE)return next(YardTales.part(f),met?0:1);
        if(n==SWAP){
            String other=f.partner().runner().first();
            return next((f.maker()?f.runner().first()+" takes ":"I take ")+YardTales.sample(f.shop())+
                " to "+other+" at the bend. We get "+YardTales.sample(f.partner().shop())+
                " in return. We can fit both trades on one little table.",met?0:1);
        }
        if(n==NEWS && gift)return next(YardTales.order(f.block(),side),2);
        if(n==LEAD || n==NEWS)return next(!gift?cart(f,side):"Find "+f.master().name()+
            " under our awning. One seal opens all four shops here. Put paper on a crafting table and we can reach you anywhere in the Overworld.",1);
        var choices=new ArrayList<FolkTalk.Choice>();
        if(gift)choices.add(ask("How's "+r.person(side).name()+"?",NEWS));
        choices.add(ask(f.maker()?"Who taught you?":"Any mishaps?",TALE));
        choices.add(ask("What's on the trays?",SWAP));
        if(f.maker() && gift)choices.add(ask(known?"Send me your stock.":"Sign for my parcel.",SIGN));
        else choices.add(ask(gift?"Who signs for parcels?":"How can I help?",LEAD));
        String line;
        if(f.maker())line=known?"Need a fresh order? One piece of paper lasts for ever.":tray?
            "The next yard sent over "+YardTales.sample(f.partner().shop())+". We're ready for orders.":
            "My apprentice will be back with a sample. When we have both halves, we can send a market down the fold of a piece of paper.";
        else line=(tray?"Look what "+f.partner().first()+" sent. ":"I never take the short cut. ")+
            (met?f.master().first()+" saves me the good scraps.":"I'm learning from "+f.master().name()+".");
        return new Page(Component.literal(line),choices,known?2:gift?1:0);
    }
}
