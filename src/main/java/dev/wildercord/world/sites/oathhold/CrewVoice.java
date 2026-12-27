package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.FamilySupper.*;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;

public record CrewVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    @Override public String key(){return "table/"+actor.crewSeat().id();}
    @Override public Component place(){
        var r=actor.crewSeat();
        return Component.literal(switch(r.job()){
            case PUPPETEER->r.ship()+"   ·   Clockwork theatre";
            case BAKER->"Timber's oven   ·   Canal west";
            case PORTER->"The Gilded Lantern   ·   Kitchen";
            case QUAY->"Sea crossing   ·   Ice house";
            default->r.ship()+"   ·   "+GalleyStory.of(r.boat()).pot();
        });
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean done){
        if(done)actor.finishMeal(p);
        actor.listenAtWindow(p,first,done);
    }
    @Override public Page page(int n,VisitorBook book){
        return menu(actor.crewSeat(),0,n,book.find(key())>0,false);
    }
    @Override public Page page(ServerPlayer p,int n,VisitorBook book){
        if(!atPost(p,actor))return new Page(Component.literal("Wait for me by the counter."),0);
        int ink=FamilySupper.page(p);
        boolean ate=ate(p);
        var page=menu(actor.crewSeat(),ink,n,book.find(key())>0,ate);
        reply(p,actor,n);
        // A later question about the ship or a meal must not replace
        // the answer we gave to the guest at this table.
        int mark=answerMark(actor.crewSeat(),FamilySupper.page(p),page.remember());
        return mark==page.remember()?page:new Page(page.words(),page.menu(),mark);
    }

    static int answerMark(CrewSeat r,int ink,int chapter){
        if(r.job()==CrewSeat.Job.GUEST && (served(ink)&1<<r.boat())!=0)
            return second(ink,r.boat())?3:2;
        return chapter;
    }

    private static final String HELP="Ask a cook outside the Gilded Lantern. Empty hand on the coloured pans, then the gold. Carry up to six. /adventurer supper boats";
    private static String partner(CrewSeat r){return CrewSeat.get(7+r.boat()).name();}
    private static String chef(CrewSeat r){return CrewSeat.get(1+r.boat()).name();}
    private static String which(CrewSeat r){
        return (r.side()<0?"West":"East")+" table, "+switch(r.boat()%3){
            case 0->"one bar.";case 1->"two bars.";default->"three bars.";
        };
    }

    static Page menu(CrewSeat r,int ink,int n,boolean met,boolean used){
        if(r.job()==CrewSeat.Job.PUPPETEER)return StageStory.page(r,ink,n,met);
        int i=r.boat(),bit=1<<i;
        var q=GalleyStory.of(i);
        boolean second=second(ink,i),done=(served(ink)&bit)!=0,ready=(basket(ink)&bit)!=0;
        boolean all=served(ink)==ALL;
        if(n==9)return GlassVoice.next(HELP,1);
        if(n==10)return GlassVoice.next("West stairs to the Hall of the Oathbound, then left into the roses. "+
            partner(r)+" is eating with "+CrewSeat.get(i+17).name()+". "+which(r),1);
        if(n==11){
            var log=ShipRegister.values()[i];
            String side=log.z<0?"north":"south";
            String berth=Math.abs(log.z)>100?"last":log.x>700?"middle":"first";
            return GlassVoice.next("Follow the east road out to the ships. The "+r.ship()+" is at the "+berth+" berth on the "+
                side+" side. Go aboard and read the log on deck.",1);
        }
        if(all && (r.job()==CrewSeat.Job.COOK || r.job()==CrewSeat.Job.GUEST)){
            if(n==7 && !used)return GlassVoice.next("Stay close to the stove. I've put a bowl aside for you. Ten minutes of extra hearts and half a minute to heal.",1);
            if(n==8 && !used)return GlassVoice.next("Six golden carrots. One from each boat. If your pack is heavy, look down by your feet.",1);
            if(n==12 || n==7 || n==8){
                if(used)return GlassVoice.next("We've washed your bowl. I'll set your place again at dawn.",1);
                return new Page(Component.literal("Six empty pots, and you've still got to eat. Will you sit with us?"),1,
                    ask("Stay for a hot meal.",7),ask("Six golden carrots for the road.",8),ask("Another time.",0));
            }
        }
        if(r.job()==CrewSeat.Job.COOK){
            if(n==1)return GlassVoice.next(q.history(),1);
            if(n==3 && !ready && !done && (open(ink)<0 || open(ink)==i))
                return new Page(Component.literal(q.pot()+" for "+partner(r)+". Empty hand on the "+
                    recipe(i)+" Either side will do. /adventurer supper boats"),1,ask("Where do I take it?",10),ask("Back.",0));
            if(done)return new Page(Component.literal("Word from "+partner(r)+". "+(second?q.after():q.echo())),1,
                all?ask("Is there a place for me?",12):ask("Who's still hungry?",9),ask("Tell me about the flood.",1),ask("Where's the ship?",11));
            if(ready)return new Page(Component.literal("I can smell my "+q.pot()+" from here. "+partner(r)+" is waiting up by the roses."),1,
                ask("Which table?",10),ask("What happened to the crew?",1));
            if(open(ink)>=0 && open(ink)!=i)return new Page(Component.literal("One pot at a time. "+target(ink)+
                " Come back when you've put that meal in your basket."),1,ask("What are you making?",1));
            return new Page(Component.literal(met?"Back for the "+q.pot()+"? "+partner(r)+" hasn't eaten yet.":q.cook()),0,
                ask(open(ink)==i?"Remind me of the recipe.":"I'll take an order.",3),
                ask("How did you meet the crew?",1),ask("How does this work?",9));
        }
        if(r.job()==CrewSeat.Job.GUEST){
            if(n==1)return GlassVoice.next(q.greeting(),1);
            if(done)return new Page(Component.literal(second?q.sea():q.home()),1,
                all?ask("Is there a place for me?",12):ask("Where's the ship?",11),ask("How did we meet?",1));
            if(n==2 && ready)return new Page(Component.literal(q.dilemma()),1,ask(q.left(),5),ask(q.right(),6),ask("Let me think.",0));
            if((n==5 || n==6) && ready){
                String loaf=(bread(ink)&bit)!=0?" Timber's loaf! Pass half to my mate.":"";
                return new Page(Component.literal((n==6?q.share():q.stay())+loaf),n==6?3:2,
                    ask(all || (served(ink)|bit)==ALL?"Is there a place for me?":"Where's the ship?",(served(ink)|bit)==ALL?12:11),ask("Back.",0));
            }
            if(ready)return new Page(Component.literal(q.greeting()),0,
                ask("I brought "+q.pot()+" from "+chef(r)+".",2),ask("Where's your ship?",11));
            return new Page(Component.literal(q.greeting()+" Look for "+chef(r)+" at the Lantern. "+which(r)),0,
                ask("How can I help?",9),ask("Where's your ship?",11));
        }
        if(r.job()==CrewSeat.Job.MATE){
            if(n==1)return GlassVoice.next(done?(second?q.after():q.echo()):q.mate(),1);
            return new Page(Component.literal(done?(second?q.after():q.echo()):met?
                "I keep a place for "+partner(r)+". The two of us shared an oar.":q.mate()),0,
                ask(done?"What's happening aboard?":"Who sits opposite you?",done?11:10),ask("Where's the kitchen?",9));
        }
        if(r.job()==CrewSeat.Job.BAKER){
            boolean spare=(basket(ink)&~bread(ink))!=0;
            if(n==4 && spare)return GlassVoice.next("One heel for each bowl. I've tied them under the cloth. Mind the steam when you lift it.",1);
            if(n==1)return GlassVoice.next(i==0?"A sailor carried that sack all the way here, snoring all the way. Turns out he had a passenger. Snow was five.":
                "I was asleep in the flour sack. Timber says I woke up with the imprint of the mill stamp on my forehead.",1);
            String voice=i==0?"Quick. What did you bring me to mop this up with?":"I used to sleep in the big flour sack over there.";
            return new Page(Component.literal(spare?voice+" I can spare a loaf for every bowl.":met?
                "I'll be here when you need more bread. Bring me a fresh order from the Lantern.":voice),0,
                spare?ask("Pack bread for the whole basket.",4):ask("Where's the kitchen?",9),ask("What's with the sack?",1));
        }
        return hand(r,n,met);
    }

    private static Page hand(CrewSeat r,int n,boolean met){
        boolean quay=r.job()==CrewSeat.Job.QUAY;
        String detail=switch(r.id()){
            case 13->"I carry spares. Someone always asks for the one plate I left on the shelf.";
            case 14->"The yellow napkin is for my father. He can't see the white ones against the cloth.";
            case 15->"The kitchen lad calls me Scallop. I shouldn't have told him I can hear the sea in a soup bowl.";
            case 16->"Bramble was always going to be a tailor. I came home and found all the buns sewn up.";
            case 25->"Left hand for hot food, right for cold. That's how I got the scar on my elbow.";
            case 26->"My brother's boat carried ice here in summer. I used to tell people he went north to steal the moon.";
            case 27->"That tree is mine. I planted the pips on the first morning the street was dry.";
            default->"The sea gate used to be a ferry. The rope's still there if you know which stone to lift.";
        };
        String memory=switch(r.id()){
            case 13->"They were eating off shields on the Fire Salt. I'm collecting the dents. Each one fits a different spoon.";
            case 14->"He thinks I'm too old to sit with him now. I tell him the napkin saves the seat beside him for me.";
            case 15->"Put the bowl down by the canal. Sit very still. That's the lock emptying. It's enough like home for me.";
            case 16->"Every bun had a little ribbon. We've been making them that way since. With sugar thread this time.";
            case 25->"The kettle started sliding. I caught it with both hands full. My elbow got the worst of it.";
            case 26->"We put a candle behind the last block. You could see the whole street upside down in the middle of it.";
            case 27->"First year we got one lemon. Twenty of us had a slice. Sour as anything. I kept one pip for my son.";
            default->"You can still hear the ferry knocking against it when the tram takes the corner. At least, that's what I hear.";
        };
        if(n==1)return GlassVoice.next(memory,1);
        if(n==13)return GlassVoice.next(quay?"Go west from here and cross the inner wall. Turn south for the kitchen beside the inn. /adventurer supper boats":
            "North along the canal and over the bridge, to the little oven just below the parade. Ask Timber to put a loaf in each bowl.",1);
        return new Page(Component.literal(met?memory:detail),0,ask(met?"Tell me again.":"What happened?",1),
            ask(quay?"Where are you taking that?":"Where can I pick up bread?",13),ask("Can I help?",9));
    }
}
