package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.*;
import static dev.wildercord.world.sites.oathhold.HotRolls.*;

public record RamVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    @Override public String key(){return "hot_rolls/"+actor.baker().id();}
    @Override public Component place(){
        return Component.literal("The Red Ram   ·   "+actor.baker().job());
    }
    @Override public void listen(ServerPlayer guest,boolean first,boolean done){actor.listenAtWindow(guest,first,done);}
    @Override public Page page(int n,VisitorBook history){return words(actor.baker(),0,n);}
    @Override public Page page(ServerPlayer p,int route,VisitorBook book){
        var f=actor.baker();
        if(route==4 && !give(p,f))route=2;
        return words(f,tray(p),route);
    }

    static Page words(RamHand f,int n,int route){
        int i=f.order();
        if(route==4 && f.id()==5)return new Page(Component.literal(
            "Sixteen. My mother counted twice. Take four loaves for the road. Want to know how we made the bread last?"),2,ask("Teach me.",2));
        if(route==4)return new Page(Component.literal(f.reply()+"   "+eaten(n)+" of 16."),2,ask("Who is left?",2),ask("Stay a while.",0));
        if(route==1)return next(f.reply(),1);
        if(route==5)return next(f.memory(),1);
        if(route==2)return next(hint(n),1);
        if(route==3)return next(i<0?
            "Haran wagered one hot roll that a page couldn't turn his shield. Perrin did it. Now four orders have put their names down for breakfast. The ovens are under the great horns.":
            "Four for our table. You can give them to either of us. "+RamHand.get(f.id()%2==1?f.id()+1:f.id()-1).name()+" has a few ideas. Ask first.",1);
        if(i>=0 && stage(n)==4 && !served(n,i))
            return new Page(Component.literal(f.memory()),1,ask("Give four rolls.",4),ask("Tell me more.",1),ask("Your other half?",3));
        if(f.id()==5 && paid(n) && !taught(n))return new Page(Component.literal(
            "Are they all eating? I can see the blue coats from here. They've even got the little ones up on the counter."),
            1,ask("All sixteen, as promised.",4),ask("What happened?",3));
        String words=served(n,i)?chosen(n,i)==f.id()?f.reply():"I saw you give them to "+RamHand.get(chosen(n,i)).name()+". "+f.reply():
                taught(n)?f.reply():f.memory();
        return new Page(Component.literal(words),1,ask(taught(n)?"Sharing bread.":"The hot rolls?",2),
            ask(words.equals(f.memory())?"Tell me more.":"Before breakfast.",words.equals(f.memory())?1:5),ask("How did it start?",3));
    }
}
