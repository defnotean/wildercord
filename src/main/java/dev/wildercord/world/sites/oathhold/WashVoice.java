package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;
import static dev.wildercord.world.sites.oathhold.NineLives.*;

/** A kitchen scrap goes in your journal. Even a visitor with a full
 * pack can take supper from the inner bank to the outer window. */
public record WashVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    @Override public String key(){return "wash/"+actor.washer().id();}
    @Override public Component place(){
        var q=actor.washer().lane();
        return Component.literal(q.district().name+"   ·   "+q.craft().trade);
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean done){actor.listenAtWindow(p,first,done);}
    @Override public Page page(int route,VisitorBook b){return words(actor.washer(),0,route);}
    @Override public Page page(ServerPlayer p,int route,VisitorBook b){
        var f=actor.washer();
        var a=CatInTheBasket.at(f.lane().district().ordinal());
        if(route==2 || route==3){
            if(route==2 && SeventhPane.valid(p))parcel(p,a);
            NineLives.hint(p,a);
        }
        var page=words(f,trust(p),route);
        return f.lane().cat()?CatErrands.home(p,actor,a,route,page):page;
    }
    private static final String[][] WORK={
        {"I just beat enough sand out of that rug to put a beach upstairs.",
         "Mind the cream one. That took three winters and the wedding is tomorrow.",
         "There's a map woven into this carpet. Every time I shake it the river changes course.",
         "I weave a little red door in the corner of every rug. My daughter checks."},
        {"You can string roses all the way to the river if you don't mind the bees following.",
         "Take the one with the crooked stem. It'll sit over your ear on its own.",
         "The first flowers are for the ferry. My mother used to lean over the rail to smell them.",
         "I was meant to make a wreath. The bride wanted a crown big enough for two."},
        {"My sister counts the rolls. I weigh the bread. Somehow there's always one for us.",
         "If you see a captain with a floury nose, tell him the crust has to cool first.",
         "We score these loaves with the shape of each house. No two families get the same cut.",
         "Listen. When the crust stops singing it's safe to put the loaves in the basket."},
        {"My left sleeve smells of lavender. My right sleeve was an experiment.",
         "The pale soap is for silk. The green one's for whatever's under the shipwright's nails.",
         "Half a bar went down the drain this morning. We've got bubbles at the lock.",
         "My brother makes the little wooden moulds. This week everything looks like a duck."},
        {"If you stand there long enough I can print a shadow on this page.",
         "I can read anything backwards. Handy at a press, terrible at a school.",
         "There are three mistakes in this picture of the belfry. The fourth one's a secret.",
         "I'm printing the names of all the rowers who brought people home that night."},
        {"You mend a net one hole at a time. Sometimes the hole's bigger than the net.",
         "Feel that knot. My grandmother tied it. We've replaced every other bit.",
         "Those little shells are floats for a child's first net. We start them in the shallows.",
         "I had a fish swim right back into my hands once. It was after my ring."},
        {"Every jar has a date underneath. My best one is older than I am.",
         "Wash day is good for preserves. All that steam and nobody notices another pot.",
         "The yellow pieces are peel. We keep them for the crew who come in after dark.",
         "I save the best fruit for winter. The worst I save for my own breakfast."},
        {"I make the lanterns by the door wider at the bottom. It's the steps you need to see.",
         "We light a lamp for every empty boat and put it out when both oars come home.",
         "The wet paper keeps tearing. Hold that corner a moment, will you?",
         "I learned to paint moths on the shade. The real ones come and sit beside them."}
    };
    static String work(WashDay f){
        var q=f.lane();
        return WORK[q.craft().ordinal()][(q.index()/8+q.district().ordinal()+(q.bank()<0?2:0))%4];
    }
    static String neighbour(WashDay f){
        var a=f.lane();
        int n=a.index()+(a.index()+1==2*a.district().length()-1?-1:1);
        var other=WashDay.ALL.get(a.id()+2*(n-a.index()));
        String who=other.name();
        return switch(other.lane().craft()){
            case RUG -> who+" beats the carpets next door. We used to fall out about it. Now I set my clock by it.";
            case ROSE -> who+" sent flowers round when I broke my wrist. There was a spoon tied into the stems so I could eat left-handed.";
            case RYE -> "The best thing about living next to "+who+" is getting the heels of all the loaves. The worst is waking up at four.";
            case SOAP -> "A bit of soap goes a long way. Ask "+who+" about the morning we both slid straight into the canal.";
            case SCREEN -> who+" prints the notices next door. I read them upside down through the window before the ink is dry.";
            case SAIL -> "When the bridge was closed, "+who+" rigged a net between the houses. That's how the washing lines started.";
            case CITRUS -> "Once a week "+who+" puts a jar in my basket. Sometimes there are two spoons. That's how I know to set another place.";
            case LAMP -> "We owe our evening trade to "+who+". On the day we moved in, a lantern came down on a string with a note saying welcome.";
        };
    }
    static Page words(WashDay f,int marks,int route){
        var lane=f.lane();
        var cat=CatInTheBasket.at(lane.district().ordinal());
        boolean fed=knows(marks,cat),have=meal(marks,cat);
        String title=cat.name;
        if(route==1)return new Page(Component.literal(fed?cat.after:cat.before),1,
            ask(fed?"Does "+title+" travel?":have?"Where's the basket?":"Can I take supper?",fed?5:have?3:2),
            ask("Something else.",0));
        if(route==2 || route==3){
            if(fed)return next(cat.after,1);
            String where=lane.cat()?"Right here under our line.":"Look for "+WashDay.ALL.get(lane.home().id()).name()+
                " on the outer bank. I've marked the address.";
            return next((route==2?"Here's a scrap of fish for "+title+". ":"")+where+
                " Wait for the basket to come down. Touch the yellow tile beneath the bowl with your bare hand.",1);
        }
        if(route==4)return next(neighbour(f),1);
        if(route==5)return next("Call with /adventurer cats "+cat.key()+
            ". Sleep a whole night with "+title+" nearby and see what's left in the morning. Use /adventurer cats home to part ways.",1);
        return new Page(Component.literal(fed && lane.cat()?cat.after:work(f)),1,
            ask(fed?"How is "+title+"?":lane.cat()?"Whose cat is that?":"Tell me about "+title+".",1),
            ask(fed?"Can we travel together?":have?"Where's the bowl?":"Supper for "+title+"?",fed?5:have?3:2),
            ask("Who lives next door?",4));
    }
}
