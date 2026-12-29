package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;
import static dev.wildercord.world.sites.oathhold.SeedBook.*;

/** Each craft remembers a different part of the night the gardens
 * moved upstairs. The street in the story is the one they can mark. */
public record LoftVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    @Override public String key(){return "loft/"+actor.lamplighter().id();}
    @Override public Component place(){
        var f=actor.lamplighter();
        return Component.literal(f.street().name+"   ·   "+f.work());
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean done){
        if(actor.lamplighter().nave())NaveInvite.listen(actor,p,first,done);
        else actor.listenAtWindow(p,first,done);
    }
    @Override public long context(){return actor.lamplighter().nave()?NaveInvite.context(actor):0;}
    @Override public Page page(int n,VisitorBook b){return tell(actor.lamplighter(),n,0,false,"");}
    @Override public Page page(ServerPlayer p,int n,VisitorBook b){
        var f=actor.lamplighter();
        if(f==null || !actor.willing(p) || p.level()!=actor.level() || !SeventhPane.valid(p)
            || p.distanceToSqr(actor)>36 || !p.hasLineOfSight(actor))return next("Over here, beside the lamps.",1);
        var a=f.street();
        int k=state(SeedBook.page(p),a);
        int seen=roads(p);
        if(n==2)Herbarium.trace(p,a);
        if(n==4 && bloom(k))GardenShade.wear(p,a);
        return NaveInvite.offer(actor,p,n,tell(f,n,k,b.find(key())>0,knows(seen,a)?contact(p,a):""));
    }
    static String memory(LoftFolk.Trade t){
        return switch(t){
            case FOLDER->"We put the seeds in little envelopes. By the time we reached the steps every envelope was soaked clean through.";
            case SPOOL->"We sewed the packets into our sleeves. I went up with an armful of seeds and came down with a sleeve of tiny white roots.";
            case CUTTER->"The great window had blown in. A hundred pairs of little wings came in after it. We left a gap for them in the new glass.";
            case TAPER->"I took the night candles up to the loft. There were moths so thick on the wicks I had to feel my way back in the dark.";
            case NECTAR->"I took them flowers. The smallest one opened both wings. There was a picture of my garden on its back.";
            case LEDGER->"The book says we lost eight gardens. Every few years I get it out and put a fresh leaf between those pages.";
            case LACER->"Ever tried to wrap a broken wing? We had silk fine enough, but it was too heavy. Moonreed floss did the trick.";
            case PATCH->"There's a little door behind the organ. I cut it in the wood so the whole loft could get down to the flowers.";
            case HOST->"What are all those people doing on the floor, I asked. Then a moth came down and landed on my nose.";
            case CHOIR->"Somebody put a seed in an organ pipe. When the organist pressed the key a little white moth came out.";
            case READER->"There's a rent book for the loft. It says one grain of pollen per head, paid each spring to the gardens below.";
            case BEARER->"When the streets dried we brought them down by lamplight. The littlest one turned round and flew right back up here.";
        };
    }
    static Page tell(LoftFolk f,int n,int k,boolean again,String contact){
        var a=f.street();
        String gift=a.strain(wet(k));
        if(n==1)return new Page(Component.literal(memory(f.trade())),1,ask("How do I see one?",6),ask("Your own story?",5),ask("Back",0));
        if(n==2)return next("Watch the butterfly. My neighbours are "+a.place+". Find the tap, then the flowerpot on gold. Leave a hand free.",1);
        if(n==3){
            var guide=contact.isEmpty()?"Ask a pupil at "+a.road.title+" for a story or find a keepsake from that road.":
                "You know about "+contact+" already. Tell them that when you get there.";
            return next("We brought the seeds back to "+a.name+". "+guide,1);
        }
        if(n==4 && bloom(k))return next("There you are. Even here I can smell the "+gift+". Take good care of it.",2);
        if(n==5)return next(f.story(),2);
        if(n==6)return next("Wear a bloom you raised. Go in by the south doors. Kneel quite still on the three pearls in order, facing the organ. Or touch them with a bare hand. Try /adventurer loft.",2);
        String hello=again?bloom(k)?"I could pick out your "+gift+" in a dark room. How is everybody in "+a.name+"?":
            "Back again? We've still got a place for you in the procession.":f.story();
        return new Page(Component.literal(hello),1,ask("Why the moths?",1),
            bloom(k)?ask("Pin my flower on.",4):ask("What does your street need?",3),
            ask("Show me the garden.",2));
    }
}
