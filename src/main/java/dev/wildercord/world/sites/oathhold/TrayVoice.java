package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import java.util.ArrayList;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;
import static dev.wildercord.world.sites.oathhold.BreadRun.*;

/** One favour at a time. A bowl can be handed on right from the
 * previous reply, returned unopened or kept while exploring. */
public record TrayVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    @Override public String key(){return "tray/"+actor.runner().number();}
    @Override public Component place(){
        var r=actor.runner();
        return Component.literal(r.district()+"   ·   The covered bowl "+r.number()+"/25");
    }
    @Override public long context(){return LandingInvite.context(actor);}
    @Override public void listen(ServerPlayer p,boolean first,boolean done){
        LandingTurn.greet(actor,p,done);
        actor.listenAtWindow(p,first,done);
    }
    @Override public Page page(int n,VisitorBook b){
        return menu(actor.runner(),n,0,0,b.find(key())>0);
    }
    @Override public Page page(ServerPlayer p,int n,VisitorBook b){
        if(!near(actor,p))return new Page(Component.literal("Wait for me at the next landing."),0);
        var q=menu(actor.runner(),n,note(p),FamilySupper.page(p),b.find(key())>0);
        answer(actor,p,n);
        return LandingInvite.offer(actor,p,n,q);
    }
    private static String direction(int from){
        var r=BowlRoad.link(neighbor(from));
        return "Look for "+r.name()+" on the "+r.district()+" stretch. /adventurer supper boats";
    }
    static Page menu(BowlRoad r,int n,int note,int ink,boolean met){
        int i=r.number(),from=sender(note),count=count(note);
        var story=TrayStory.forPost(i);
        boolean mine=from==i,deliver=from>0 && neighbor(from)==i;
        boolean carry=from==0 && !helped(note,i);
        boolean loaves=count>=4 && (FamilySupper.basket(ink)&~FamilySupper.bread(ink))!=0;
        if(n==1)return new Page(Component.literal(story.detail()),1,ask("How do the trays work?",6));
        if(n==7)return new Page(Component.literal(story.intro()),1,ask("Tell me more.",1));
        if(n==2 && carry)return next(story.request()+"  "+direction(i),1);
        if(n==3 && deliver){
            var say=Component.literal(TrayStory.forPost(from).answer());
            var choices=new ArrayList<FolkTalk.Choice>();
            if(!helped(note,i))choices.add(ask("I'll carry yours too.",2));
            choices.add(ask("What's your story?",7));
            if(count+1>=4 && (FamilySupper.basket(ink)&~FamilySupper.bread(ink))!=0)
                choices.add(ask("Bread for the table?",5));
            return new Page(say,choices,2);
        }
        if(n==4 && mine)return next("Still warm. I'll put the lid back on and see to it myself.",1);
        if(n==5 && loaves)return next("I've saved you a piece from each end of the loaf. Enjoy the crusts while they're hot.",1);
        if(n==6)return next(from!=0?direction(from):
            "There's a spare portion for the next runner. Help four of us and we'll pack bread with anything you cook at the Gilded Lantern. /adventurer supper boats",1);
        var choices=new ArrayList<FolkTalk.Choice>();
        if(deliver)choices.add(ask("A bowl from "+BowlRoad.link(from).name()+".",3));
        else if(carry)choices.add(ask("I'll take the spare bowl.",2));
        else if(mine)choices.add(ask("I need to give this back.",4));
        else if(from!=0)choices.add(ask("Who did I promise this to?",6));
        choices.add(ask(met?"Tell me that story again.":"Tell me more.",1));
        if(loaves)choices.add(ask("Bread for the table?",5));
        else if(from==0 || deliver || mine)choices.add(ask("How do the trays work?",6));
        String hello=mine?story.request()+"  "+direction(from):story.intro();
        return new Page(Component.literal(hello),choices,1);
    }
}
