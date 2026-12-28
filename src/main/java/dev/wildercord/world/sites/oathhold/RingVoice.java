package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.LongRound.*;

/** Only the server builds the list of reachable destinations. */
public record RingVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    @Override public String key(){return "ring/"+actor.ringRunner().id();}
    @Override public Component place(){
        var f=actor.ringRunner();
        return Component.literal(f.sign().mark+"   ·   "+f.road()+"   ·   "+f.sign().work);
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean done){actor.listenAtWindow(p,first,done);}
    @Override public Page page(int route,VisitorBook memory){return words(actor.ringRunner(),Ledger.EMPTY,null,route);}
    @Override public Page page(ServerPlayer p,int route,VisitorBook memory){
        var f=actor.ringRunner();
        if(route==3 || route==4){
            if(!take(p,actor,route==3?1:-1))return new Page(Component.literal("Ask again on foot here in the city."),1,ask("Back.",0));
        }else if(route==6 && current(p)!=null)cancel(p);
        return words(f,book(p),current(p),route);
    }
    private static String pending(Ledger page){
        var missing=new java.util.StringJoiner(", ");
        for(var sign:RingRunner.Sign.values())if((page.flags()&sign.flag())==0)missing.add(sign.mark);
        return missing.length()==0?"You've carried something to all seven houses.":"Finish at "+missing+".";
    }
    static Page words(RingRunner f,Ledger page,Course run,int route){
        if(route==1){
            if(run!=null && run.next()!=null)return new Page(Component.literal(run.news()),1,
                ask("Return the parcel.",5),ask("Back.",0));
            var choices=new ArrayList<FolkTalk.Choice>();
            for(int way:new int[]{1,-1}){
                var end=f.ahead(way*3);
                if(end==null)continue;
                String done=page.delivered(end)?"  ✓":"";
                choices.add(ask(f.direction(way)+" to "+end.sign().mark+done,way==1?3:4));
            }
            choices.add(ask("Back.",0));
            return new Page(Component.literal("Carry a parcel on foot. Start under my sign and pass through three more. You can take your time. The last sign goes in your book."),choices,1);
        }
        if(route==2){
            String best=page.best()==0?"":("   ·   Best "+time(page.best()));
            return new Page(Component.literal(page.count()+" of 7"+best+". "+pending(page)),1,
                ask("Teach me your step.",7),ask("About the coaches.",9),ask("Back.",0));
        }
        if((route==3 || route==4) && run!=null && run.next()!=null)
            return new Page(Component.literal(run.news()),2,ask("Say that again.",1),ask("Back.",0));
        if(route==5)return new Page(Component.literal("Any runner can take the parcel back. The old times and the names in your book are safe. Shall I?"),1,
            ask("Take it back.",6),ask("I'll keep going.",0));
        if(route==6)return new Page(Component.literal("I'll see that it gets there. Come by whenever you want another go."),1,
            ask("Another parcel.",1),ask("Back.",0));
        if(route==7)return new Page(Component.literal(Wayfarer.note(page.count())),1,ask("My book.",2),ask("Back.",0));
        if(route==9)return new Page(Component.literal("Five steps from my sign, touch a lodestone on the road with an empty hand. The little horse shows the direction. Stay there. Two seats. Crouch to get off."),1,
            ask("The fare?",10),ask("Back.",0));
        if(route==10)return new Page(Component.literal("Free. A ride won't count towards your time. To sign for a parcel, get out and cross the bright stripe on foot."),1,
            ask("My parcel.",1),ask("Back.",0));
        if(route==8)return new Page(Component.literal(f.story().opening()),2,ask("What happened next?",0));
        return new Page(Component.literal(page.delivered(f)?f.story().reply():f.story().opening()),1,
            ask(run==null?"Carry a parcel.":"My parcel.",1),ask("My seven signs.",2),
            page.delivered(f)?ask("Start at the beginning.",8):ask("Teach me your step.",7));
    }
}
