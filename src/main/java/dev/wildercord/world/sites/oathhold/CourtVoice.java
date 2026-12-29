package dev.wildercord.world.sites.oathhold;

import dev.wildercord.api.AuraApi;
import dev.wildercord.aura.TechniqueRules;
import dev.wildercord.aura.Techniques;
import dev.wildercord.aura.world.AuraWorld;
import dev.wildercord.compat.McEntities;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;

/** A claim is heard at its own arch. Either neighbour can hold the
 * cloth. Only a clerk past the charter can file a named answer. */
public record CourtVoice(OathholdCitizen person) implements FolkTalk.Speaker {
    static final int WANT=1,COMPARE=2,KITCHEN=3,LESSON=4,WHERE=5,GUIDE=6,MEMORY=7,
        FILE=8,REWARD=20,SHARDS=21,PARTS=100;
    private static final Choice BACK=ask("Start again.",0);
    private CourtGuest actor(){return person.atCourt();}
    @Override public String key(){return "palace/hearing/"+actor().id();}
    @Override public Component place(){
        var g=actor();
        return Component.literal((g.hearing()==null?"High court":g.hearing().title)+" · "+g.trade());
    }
    @Override public void listen(ServerPlayer guest,boolean first,boolean done){
        if(actor().hearing()!=null || actor().usher())HearingInvite.listen(person,guest,first,done);
        else person.listenAtWindow(guest,first,done);
        if(first)CourtMap.hearing(guest);
    }
    @Override public long context(){return actor().hearing()==null?0:HearingInvite.context(person);}
    @Override public Page page(int route,VisitorBook memory){return words(actor(),CourtRoll.EMPTY,0);}
    @Override public Page page(ServerPlayer who,int route,VisitorBook memory){
        if(!person.willing(who) || OathholdLaw.isWanted(who) || OathholdJustice.isPersecuted(who))
            return say("In a little while. I can hear the watch on the stairs.");
        var actor=actor();
        var roll=CourtRoll.of(who);
        var after=step(roll,actor,route);
        if(after!=roll){
            after.save(who);
            if(after.count()>roll.count()){
                give(who,new ItemStack(AuraWorld.AURA_SHARD,2));
                who.giveExperiencePoints(90);
            }
        }
        if(actor.hearing()==null && !actor.usher() && (route==REWARD || route==SHARDS || route>=PARTS))
            return prize(who,after,route);
        var usual=words(actor,after,route);
        return actor.hearing()==null?usual:HearingInvite.menu(person,who,after,route,usual);
    }

    static CourtRoll step(CourtRoll before,CourtGuest g,int route){
        var p=g.hearing();
        if(p!=null)return switch(route){
            case WANT -> before.hear(p,g.drill());
            case KITCHEN,LESSON -> before.pledge(p,route==LESSON);
            default -> before;
        };
        if(!g.usher() && route>=FILE && route<FILE+8){
            for(var claim:Petition.ALL)if(claim.road.slot==route-FILE)return before.file(claim);
        }
        return before;
    }

    private static Page say(String line,Choice... menu){
        return new Page(Component.literal(line),1,menu);
    }
    static Page words(CourtGuest g,CourtRoll roll,int route){
        var p=g.hearing();
        if(p==null)return desk(g,roll,route);
        var own=p.claim(g.drill());
        var other=p.claim(!g.drill());
        if(route==MEMORY)return say(g.greeting(),BACK);
        if(route==WANT){
            if(!roll.both(p))return say(own.purpose()+"   Ask "+other.name()+" too.",BACK);
            return say(own.purpose(),ask("Compare the two plans.",COMPARE),BACK);
        }
        if(roll.delivered(p)){
            if(!roll.filed(p))return say(roll.host(p).name()+" signed for us. Past the charter, find a clerk at any long table. Get the seal on that answer.",BACK);
            if(route==WHERE)return say(p.claim(roll.drill(p)).request()+". "+roll.host(p).name()+" holds the cloth at "+p.road.title+".",BACK);
            return say(g.drill()==roll.drill(p)?own.outcome():own.alternative(),
                ask("What did we agree to?",WHERE),ask("When we first met…",MEMORY));
        }
        if(route==COMPARE && roll.both(p))return say(
            "One grant for "+p.road.title+". "+p.kitchen.name()+" will stock the kitchen. "+p.lesson.name()+
            " will teach. Change your mind here until your friend signs.",
            ask(p.kitchen.request(),KITCHEN),ask(p.lesson.request(),LESSON),BACK);
        if(roll.offered(p) && (route==KITCHEN || route==LESSON || route==WHERE)){
            return say(lead(roll,p),ask("Change the grant.",COMPARE),BACK);
        }
        var talk=new ArrayList<Choice>();
        talk.add(ask("What would you do?",WANT));
        if(roll.both(p))talk.add(ask("Compare the two plans.",COMPARE));
        if(roll.offered(p))talk.add(ask("Where do I take this?",WHERE));
        return new Page(Component.literal(g.greeting()),talk,1);
    }

    static String lead(CourtRoll roll,Petition p){
        return p.claim(roll.drill(p)).request()+". Find a friend at "+p.road.title+
            " ("+p.road.schools+"). At 8 bond, ask about the school and show them the cloth.";
    }
    static String directions(CourtRoll book){
        if(book.ready()!=null)return "A friend has signed. Carry their answer past the charter. Any clerk at the long tables can stamp it.";
        for(var p:Petition.ALL)if(book.offered(p) && !book.delivered(p))return lead(book,p);
        for(boolean started:new boolean[]{true,false})for(var p:Petition.ALL){
            if(book.filed(p) || (book.state(p)!=0)!=started)continue;
            boolean second=book.heard(p,false) && !book.both(p);
            String person=p.claim(second).name();
            String side=p.side<0?"left":"right";
            String place=p.outside()?"on the steps":"inside the door";
            String post=p.z==-63 || p.z==-99?"first":"second";
            return "Face the throne. The "+post+" arch on your "+side+" "+place+" belongs to "+person+" and "+
                p.claim(!second).name()+". "+(book.both(p)?"Choose a plan with either of them.":"Ask what they would do.");
        }
        return "All eight names are in the roll. You can visit each friend again between dawns. Look for your colours above the desks.";
    }
    private static Page desk(CourtGuest g,CourtRoll roll,int route){
        if(route==GUIDE)return say(directions(roll),BACK);
        if(route==WHERE)return say(
            "Eight roads brought two requests each. Ask both speakers, choose a plan and find a friend at their school. They sign. Any clerk beyond the charter can seal it.",
            ask("Where do I go?",GUIDE),BACK);
        if(route==MEMORY)return say(g.greeting(),BACK);
        var ready=roll.ready();
        var answers=new ArrayList<Choice>();
        if(!g.usher()){
            if(ready!=null)answers.add(ask("File "+roll.host(ready).name()+"’s reply.",FILE+ready.road.slot));
            if(roll.available()>0)answers.add(ask("My choice of scroll.",REWARD));
        }
        answers.add(ask("Where do I go?",GUIDE));
        answers.add(ask("About the grants.",WHERE));
        String message=g.greeting();
        if(route>=FILE && route<FILE+8 && !g.usher()){
            for(var p:Petition.ALL)if(p.road.slot==route-FILE && roll.filed(p)){
                message=roll.host(p).name()+" entered for "+p.road.title+". Two aura shards and 90 XP. Go back and ask them to gather the class.";
                if(roll.count()==8)message="Eight names, all in different hands. "+message;
                answers.add(ask("Tell me about your work.",MEMORY));
            }
        }else if(!g.usher() && ready!=null){
            message="I have room for the name from "+ready.road.title+". Once I seal the cloth, your friend can call the class together once between dawns.";
        }
        return new Page(Component.literal(message+"   "+roll.count()+" / 8 sealed."),answers,1);
    }
    private static void give(ServerPlayer p,ItemStack stack){
        if(!p.getInventory().add(stack))McEntities.drop(p,stack,false);
    }

    /** The server derives both the shelf and the purchase from its
     * offered buttons. The fourth and eighth seals each pay once. */
    private static Page prize(ServerPlayer p,CourtRoll roll,int route){
        if(roll.available()<1)return say("The fourth and eighth seals each pay for one scroll.",BACK);
        List<String> stock=TechniqueRules.scrollParts();
        if(route==SHARDS){
            roll.redeem().save(p);
            give(p,new ItemStack(AuraWorld.AURA_SHARD,6));
            return say("Six extra shards. Mind the corners of the bag.",BACK);
        }
        if(stock.isEmpty())return say("The cupboard is bare. I can pay in shards.",ask("Six shards.",SHARDS),BACK);
        int n=route>=PARTS?(route-PARTS)/2:0;
        if(n>=stock.size())return say("Let me check the shelves again.",BACK);
        var known=Techniques.known(p);
        if(route==REWARD)while(n<stock.size()-1 && known.contains(stock.get(n)))n++;
        var part=stock.get(n);
        if(route==PARTS+n*2+1){
            roll.redeem().save(p);
            give(p,AuraApi.techniqueScroll(part));
            return say("The scroll is yours. Read it when you have a quiet moment.",BACK);
        }
        var words=Component.literal("Scroll "+(n+1)+" / "+stock.size()+"   ·   ")
            .append(Component.translatable(TechniqueRules.nameKey(part)))
            .append(known.contains(part)?". You already know this part.":". You can learn this part.");
        return new Page(words,1,ask("Take this scroll.",PARTS+n*2+1),ask("Next.",PARTS+(n+1)%stock.size()*2),
            ask("Previous.",PARTS+Math.floorMod(n-1,stock.size())*2),ask("Six shards instead.",SHARDS),BACK);
    }
}
