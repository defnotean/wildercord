package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;

/** Makers tell you what they work on. Any of them can put a visitor
 * back on the right step in the workshop. */
public record MakerVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    @Override public String key(){return "brass/"+actor.wingMaker().id();}
    @Override public Component place(){
        var f=actor.wingMaker();
        return Component.literal(f.place()+"   ·   "+f.job().title);
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean done){actor.listenAtWindow(p,first,done);}
    @Override public Page page(int route,VisitorBook b){return words(actor.wingMaker(),TwinBook.EMPTY,route,false);}
    @Override public Page page(ServerPlayer p,int route,VisitorBook b){
        if(route==1)WingForge.guide(p);
        return words(actor.wingMaker(),TwinBook.read(p),route,CourierVoice.count(CourierVoice.ink(p))==8);
    }
    static Page words(WingMaker a,TwinBook b,int route,boolean all){
        if(route==1)return next(WingForge.hint(b)+"   /adventurer wings",1);
        if(route==2)return next("After the flood a little girl asked her mother for the sound of the lock on their old door. Sela put that sound in a box and the box grew wings.",1);
        if(route==3)return next("Visit a school and get to know someone. Ask about their school and show them the swallow. You can fly to them from the stands at the forge and ask them to bring you back.",1);
        if(route==4)return next(all?"Eight letters! Now you can fly to your friends from any of the postal presses. Stand at the crossing and use /adventurer wings to pick a school.":
            "There are eight streets outside the ring canal. Take a letter down each one and every desk in the city will let you launch from there. Try /adventurer rounds.",1);
        if(route==5)return next("Earn a keepsake from a sword master. If you have a friend at that school, call the bird from open ground once a day to visit them.",1);
        return new Page(Component.literal(a.story()),1,
            ask(b.made()?"Where are my birds?":"Can I make a pair?",1),
            ask("Why two birds?",2),ask("Who can keep one?",3),ask("Outside the yard?",4),ask("What about a master?",5));
    }
}
