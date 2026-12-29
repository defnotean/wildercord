package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GiftList.*;

/** The tradespeople have different answers. Talking to the neighbours
 * costs nothing. Only the regular can decide whether an idea fits. */
public record OverTheSill(OathholdCitizen actor) implements FolkTalk.Speaker {
    @Override public String key(){return "window/"+actor.atSill().id();}
    @Override public Component place(){
        var f=actor.atSill();
        return Component.literal(Household.get(f).title()+"   ·   "+f.job().title);
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean done){actor.listenAtWindow(p,first,done);}
    @Override public Page page(int n,VisitorBook b){return scene(actor.atSill(),n,GiftList.EMPTY);}
    @Override public Page page(ServerPlayer p,int n,VisitorBook b){
        var f=actor.atSill();
        if(n>=StillWater.CHAT)return StillWater.answer(actor,p,n);
        if(n>=SilkStreet.ASK)return SilkStreet.answer(actor,p,n);
        var before=SmallKindnesses.list(p);
        var after=decide(f,n,before);
        SmallKindnesses.write(p,before,after,f);
        var page=scene(f,n,after);
        return n==0?StillWater.add(actor,p,SilkStreet.add(actor,p,page)):page;
    }
    static GiftList decide(SillFolk f,int n,GiftList b){
        return switch(n){
            case 1->b.ask(f);
            case 2->b.take(f);
            case 3->b.suggest(f);
            default->b;
        };
    }
    public static String call(SillFolk f,double t){
        var h=Household.get(f);
        if(f.buyer()){
            String first=f.friend(f.visiting(t)).first();
            return switch(f.job()){
                case DANCER->"Show me again, "+first+"!";
                case LUNCH->"Got a moment, "+first+"?";
                case PORTER->"Ah, "+first+"!";
                case ROWER->"Ahoy, "+first+"!";
                case BLOOMS->"What do you think, "+first+"?";
                default->"One question, "+first+".";
            };
        }
        return h.offer(f.seat()).call();
    }
    private static String directions(SillFolk f,int side){
        var trader=f.friend(side);
        return trader.name()+"   ·   "+trader.job().title+"   ·   "+(side==0?"west":"east")+" window";
    }
    private static String both(SillFolk f){
        return directions(f,0)+"\n"+directions(f,1);
    }
    private static Page help(SillFolk f){
        return new Page(Component.literal("Ask me with an empty hand. Crouch to trade at a counter. A good idea earns you a better price at both windows. Find a new neighbour with /adventurer gifts."),
            1,ask("Back.",0));
    }
    static Page scene(SillFolk f,int n,GiftList b){
        int pair=f.pair(),state=b.page(pair),idea=b.idea(pair);
        var h=Household.get(f);
        var local=f.friend(2);
        if(n==6)return help(f);
        if(n==7)return new Page(Component.literal(both(f)+"\n"+local.name()+" walks between the two."),1,ask("Thanks.",0));
        if(n==4)return new Page(Component.literal(h.need()),1,ask("Where are the shops?",7),ask("Back.",0));
        if(state==DONE){
            if(n==5)return new Page(Component.literal(h.home()),2,ask("What did we choose?",8),ask("Back.",0));
            if(n==8)return new Page(Component.literal(h.offer(h.answer()).name()+"   ·   "+h.offer(h.answer()).words()),
                2,ask("How did it go?",5),ask("Back.",0));
            String answer=f.buyer()?(n==3?"That's the one! I'll tell them it was your idea.":"You're back! I've got news about your gift."):
                local.first()+" came by with the news. See that wheel turning? That's for you. Crouch to shop for a signed keepsake here or next door. One emerald off, down to one.";
            return new Page(Component.literal(answer),2,
                ask(f.buyer()?"How did it go?":"What did you hear?",5),
                ask("What did we choose?",8),ask("About the windows.",6));
        }
        if(f.buyer()){
            if(n==1 || n==3 && state==RETRY){
                String word=state==RETRY?h.hint()+"  Try "+directions(f,h.answer())+".":
                    "Would you ask around for ideas? Bring me one you like. I'll be between the shops.\n"+both(f);
                return new Page(Component.literal(word),1,ask("Who is it for?",4),ask("Back.",0));
            }
            var menu=new ArrayList<FolkTalk.Choice>();
            if(idea>=0)menu.add(ask("Try "+h.offer(idea).name()+".",3));
            menu.add(ask(state==0?"I'll help you choose.":state==RETRY?"What was missing?":"Where are the shops?",state==0 || state==RETRY?1:7));
            menu.add(ask("About the windows.",6));
            return new Page(Component.literal(h.need()),menu,1);
        }
        var advice=h.offer(f.seat());
        if(n==2 && idea==f.seat())return new Page(Component.literal(advice.name()+" it is. Tell "+local.first()+
            " what you have in mind. You'll find each other out here between the two windows."),1,
            ask("Let me think.",0),ask("Which windows?",7));
        var menu=new ArrayList<FolkTalk.Choice>();
        if(state!=0 && idea!=f.seat() && (state!=RETRY || f.seat()==h.answer()))
            menu.add(ask("Suggest "+advice.name()+".",2));
        menu.add(ask("What does "+local.first()+" need?",4));
        menu.add(ask(state==0?"Where's "+local.first()+"?":"Where's the other shop?",7));
        menu.add(ask("About the windows.",6));
        String way=state==0?"Ask "+local.first()+" out in the street before you choose. ":
            state==RETRY && h.answer()!=f.seat()?"Try my neighbour instead. ":
            idea==f.seat()?"You've got my idea. Find "+local.first()+" outside. ":"";
        return new Page(Component.literal(way+advice.name()+"   ·   "+advice.words()),menu,1);
    }
}
