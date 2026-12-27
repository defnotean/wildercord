package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;

/** Carry a question across the road and watch the reply fly back.
 * Which neighbour spoke first belongs to the visitor. The bird can
 * be seen by everyone, even when another player has a different story. */
public record EchoVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    static String key(Listener r){return "echo/"+r.id();}
    @Override public String key(){return key(actor.listener());}
    @Override public Component place(){
        var r=actor.listener();
        return Component.literal((r.side()<0?"West":"East")+" gallery   ·   Hour "+(r.hour()+1));
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean done){actor.listenAtWindow(p,first,done);}
    @Override public Page page(ServerPlayer p,int n,VisitorBook b){
        if(!actor.willing(p) || !SeventhPane.valid(p))
            return new Page(Component.literal("I can't hear you from here."),0);
        var r=actor.listener();
        if(n==2 && b.find(key(r.other()))>0){
            long t=actor.level().getGameTime();
            if(actor.flight()==0 || t-(actor.flight()>>>5)>=198){
                actor.carry(t+13);
                actor.level().playSound(null,actor.blockPosition(),SoundEvents.BOOK_PAGE_TURN,
                    SoundSource.NEUTRAL,.82F,1.29F);
            }
        }
        return menu(r,n,b);
    }
    @Override public Page page(int n,VisitorBook b){return menu(actor.listener(),n,b);}

    static Page menu(Listener r,int n,VisitorBook b){
        var q=r.other();
        var words=Echoes.of(r);
        int local=b.find(key(r)),far=b.find(key(q));
        boolean told=far==2 || local==2;
        if(n==2 && far>0)return next(words.reply()+"  Look up. My answer's on its way.",2);
        if(n==1){
            String there=(r.side()<0?"East":"West")+" side, "+(r.hour()<6?"front":"back")+
                " row. Seat "+(r.hour()%6+1)+" from the aisle.";
            return next(words.give()+"  "+there,Math.max(1,local));
        }
        if(n==3)return next("The one I'm here to see is "+Mummer.of(0,r.hour()).title()+
            ". Look for the singer at hour "+(r.hour()+1)+". Count from the west end of the organ.",0);
        var start=Component.literal(told?words.again():local==1?words.give():words.hello());
        if(told && far==2 && local==1)return new Page(start,0,ask("Who are you listening for?",3));
        if(far>0)return new Page(start,0,
            ask(told?"One more flight?":"A message from "+q.name()+".",2),ask("Who are you listening for?",3));
        return new Page(start,0,ask(local==0?"Can I take a message?":"Where do I take it?",1),
            ask("Who are you listening for?",3));
    }
}
