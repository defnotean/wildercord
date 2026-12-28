package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;
import static dev.wildercord.world.sites.oathhold.MarketHand.Role.*;

/** The owner calls the lot. Two neighbours bid. A visitor can
 * take a side or go upstairs to learn a third way. */
public record AuctionVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    static final int STORY=1,CLUE=2,BOOK=3,MEAL=4,GUIDE=5,CHOOSE=10,CONFIRM=20;
    private MarketHand f(){return actor.atMarket();}
    @Override public String key(){return "basket/"+f().id();}
    @Override public Component place(){
        String job=switch(f().role()){
            case CLERK -> "Tally book"; case WEST -> "Red paddle"; case EAST -> "Blue paddle";
            case SELLER -> "Auctioneer";case SCALES -> "Scales";case USHER -> "Hall keeper";};
        return Component.literal(HerringLots.at(f().lot()).name()+"   ·   "+job);
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean done){actor.listenAtWindow(p,first,done);}
    @Override public Page page(int n,VisitorBook h){return words(f(),LastBasket.EMPTY,n,0,false);}
    @Override public Page page(ServerPlayer p,int n,VisitorBook h){
        var before=LastBasket.read(p);
        var after=LastBasket.answer(p,f(),n);
        return words(f(),after,n,p.level().getGameTime(),before!=after);
    }

    /** Speech above a stall is local to the viewer who made the choice. */
    public static String cry(MarketHand f,LastBasket b){
        var lot=HerringLots.at(f.lot());
        int side=b.decision(f.lot());
        if(side!=0){
            if(f.buyer())return side==3?"See you there!":f.bid()==side?"Here, I'll take it!":"Try me next time.";
            return switch(f.role()){
                case SELLER -> "Next boat in!";
                case CLERK -> "Entered in the book!";
                case SCALES -> "Mind the rope!";
                default -> "Through to the quay!";
            };
        }
        return switch(f.role()){
            case WEST,EAST -> lot.person(f.bid()).call();
            case SELLER -> lot.call();
            case CLERK -> "Lot "+(f.lot()+1)+"!";
            case SCALES -> "Any more?";
            case USHER -> f.side()<0?"Upstairs for the book!":"Stairs at either end!";
        };
    }
    static String decision(MarketHand f,int side){
        return switch(side){
            case 1 -> f.peer(WEST).name(); case 2 -> f.peer(EAST).name();
            default -> HerringLots.at(f.lot()).together();
        };
    }
    private static String directions(MarketHand f){
        return "Look for "+f.peer(WEST).name()+" with the red paddle and "+f.peer(EAST).name()+" with the blue. Hear both, then see "+
            f.peer(SCALES).name()+" at the scales. The clerk upstairs knows another way.";
    }
    private static String route(MarketHand f,LastBasket b){
        if(b.count()==12)return "The red fish came in on a borrowed boat. Read A Knife Left Over on the north gallery, above the pumpkins. The baker still packs food for the second seat of a flying boat.";
        int next=LastBasket.suggest(b.ink());
        var mark=MarketHand.by(next,SCALES);
        int dx=mark.centre()-f.centre();
        return "Try "+HerringLots.at(next).name()+". "+(mark.side()<0?"North":"South")+" side, "+
            (dx==0?"this row":Math.abs(dx)+" paces "+(dx>0?"east":"west"))+". Ask "+mark.name()+
            " at the scales. Follow the basket on the chart.   /adventurer register map basket";
    }
    static Page words(MarketHand f,LastBasket b,int n,long now,boolean changed){
        int i=f.lot(),side=b.decision(i),memory=side!=0?3:b.pageHeard(f)?2:1;
        var lot=HerringLots.at(i);
        if(n==CLUE)return next(directions(f),memory);
        if(n==BOOK)return next("The clerk is "+f.peer(CLERK).name()+". Stairs behind the stalls at either end. Follow the "+
            (f.side()<0?"north":"south")+" gallery to the writing desk just above this lot. A mark in the book gives you a third choice.",memory);
        if(n==GUIDE)return next(route(f,b),memory);
        if(n==STORY && f.buyer())return next(lot.person(f.bid()).ask(),memory);
        if(n==STORY && f.role()==CLERK)return next(lot.plan(),memory);
        if(n==STORY && f.role()==USHER)return next("Nobody sells a whole catch without setting one fish aside. Last time we forgot, a baker rowed out to sea with a pot of soup. Read the north book above the pumpkins.",memory);
        if(n==STORY)return next(b.count()+" of 12 settled. Every three earn bread and fish. Ask for them at any scales once a day. Settle twelve and the flying boat feeds the other rider, even a rescued pet.",memory);
        if(n==MEAL && f.role()==SCALES){
            if(changed)return next("Fresh bread and hot fish for "+b.servings()+". I've wrapped them in yesterday's prices. Come by again tomorrow.",memory);
            if(b.servings()==0)return next("We've set a place for you. Settle three baskets and the first meal is yours.",memory);
            return next("I remember feeding you! About "+((b.waitTicks(now)+1199)/1200)+" more minutes until the kitchen opens for you again.",memory);
        }
        if(f.role()==SCALES && n>CHOOSE && n<=CHOOSE+3 && b.close(f,n-CHOOSE)!=b){
            int want=n-CHOOSE;
            String who=decision(f,want);
            return new Page(Component.literal((want==3?lot.plan():who+" gets the whole lot.")+
                " Your share is "+lot.forSide(want).label()+". Once I ring, it's final."),memory,
                ask("Ring for "+who+".",CONFIRM+want),ask("Let me think.",0));
        }
        var menu=new ArrayList<FolkTalk.Choice>();
        String line;
        if(f.buyer()){
            var bid=lot.person(f.bid());
            line=side!=0?lot.outcome(f.bid(),side):bid.call()+" "+(b.heard(i,f.bid())?
                b.both(i)?"You've heard us both. What will you tell "+f.peer(SCALES).name()+"?":
                "Have you spoken to "+f.peer(f.role()==WEST?EAST:WEST).name()+" yet?":
                "I've waited all morning. Can I tell you why?");
            menu.add(ask(b.heard(i,f.bid())?"Tell me again.":"Why do you need it?",STORY));
            if(side==0)menu.add(ask("Who else is bidding?",CLUE));
        }else if(f.role()==CLERK){
            line=side==0?"Two claims. I wrote down a way they might agree. Would you like to hear it?":
                decision(f,side)+" is in the book. You can still read my notes.";
            menu.add(ask("Read the margin.",STORY));
            if(side==0)menu.add(ask("Where are the bidders?",CLUE));
        }else if(f.role()==SCALES){
            if(side!=0)line=(n>CONFIRM && changed?"There goes the bell. ":"")+"I wrote down "+decision(f,side)+". "+
                (b.count()==12?"That's the whole rack. The baker's packed your boat.":"Ask them both how it turned out. "+b.count()+" of 12 settled.");
            else if(!b.both(i)){
                line=lot.call()+" I need both stories before I take your word. "+(b.heard(i,3)?
                    "You still need "+f.peer(b.heard(i,1)?EAST:WEST).name()+".":"Look for the two paddles.");
                menu.add(ask("Who should I ask?",CLUE));
                menu.add(ask("Is there another way?",BOOK));
            }else{
                line="Who gets the basket? You can check the terms before I ring the bell.";
                menu.add(ask("Red · "+decision(f,1),CHOOSE+1));
                menu.add(ask("Blue · "+decision(f,2),CHOOSE+2));
                menu.add(b.heard(i,4)?ask(lot.together(),CHOOSE+3):ask("Is there another way?",BOOK));
            }
            if(b.servings()>0)menu.add(ask("Collect my supper.",MEAL));
            if(menu.size()<4)menu.add(ask("What do I earn?",STORY));
        }else{
            line=f.role()==SELLER?lot.call()+" "+(side==0?"Two people want it. Will you stand in for the other boats today?":"We rang for "+decision(f,side)+"."):
                "Six counters to a side. Hear both bidders and ask the weigher to ring the bell. All twelve marks go with you, wherever you travel.";
            menu.add(ask("Where do I start?",CLUE));
            menu.add(ask(f.role()==SELLER?"Do I get a share?":"Why a bread knife?",STORY));
            if(side==0)menu.add(ask("Where's the clerk?",BOOK));
        }
        if(menu.size()<5)menu.add(ask(b.count()==12?"Who sailed that day?":"Show me the next lot.",GUIDE));
        return new Page(Component.literal(line),menu,memory);
    }
}
