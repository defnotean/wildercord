package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;

/** A gift to take to the school, a memory to bring back to the city. */
public record KitchenVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    static final int STORY=1,FIRST=2,SECOND=3,HELP=4,RETURN=5,ASK=6,MORE=7,NEWS=8;
    private StreetCook f(){return actor.kitchen();}
    @Override public String key(){return "cook/"+f().id();}
    @Override public Component place(){return Component.literal(f().dish().title+"   ·   "+f().square().name());}
    @Override public void listen(ServerPlayer p,boolean first,boolean done){actor.listenAtWindow(p,first,done);}
    @Override public Page page(int n,VisitorBook h){return words(f(),SecondHelping.EMPTY,n,false);}
    @Override public Page page(ServerPlayer p,int n,VisitorBook h){
        boolean changed=SecondHelping.act(p,actor,n);
        return words(f(),SecondHelping.read(p),n,changed);
    }
    public static String call(StreetCook f,SecondHelping b){
        var d=f.dish();
        return b.returned(d)?"Three for one!":b.answer(d)?"News from "+d.hall()+"?":KitchenTales.of(d).call();
    }
    static Page words(StreetCook cook,SecondHelping b,int n,boolean changed){
        var d=cook.dish();
        var tale=KitchenTales.of(d);
        int mark=b.returned(d)?3:b.packed(d)?2:1;
        if(n==STORY && !b.packed(d))return new Page(Component.literal(tale.memory()),mark,
            ask(tale.first().request(),FIRST),ask(tale.second().request(),SECOND),ask("Maybe later.",0));
        if((n==FIRST || n==SECOND) && changed){
            return new Page(Component.literal("Two for the road! Keep one if you like. Take the other to a friend at "+
                d.hall()+". Ask them to send word back."),2,ask("Who can I ask?",HELP),ask("Thank you.",0));
        }
        if(n==HELP)return next("Get to know a resident at "+d.hall()+". Use the food in your main hand when they're free and hungry. You'll get an answer for me. Another friend nearby can join in.",mark);
        if(n==ASK && b.packed(d))return new Page(Component.literal("I can pack "+(b.returned(d)?"three portions":"a portion")+
            " for one "+tale.supply()+". I'll use plain ingredients only."),
            mark,ask("Trade one "+tale.supply()+".",MORE),ask("Keep it.",0));
        if(n==MORE)return next(changed?"Wrapped and ready. Mind the steam.":"Bring me one plain "+tale.supply()+" in your pack.",mark);
        if(n==NEWS && b.answer(d))return next(b.pupil(d)+" said, “"+tale.turn(b.second(d)).reply()+"”",mark);
        if(n==RETURN && changed)return next(tale.home()+" Three portions for you. From now on, every "+d.hall()+" counter here packs three for one.",3);
        var menu=new ArrayList<FolkTalk.Choice>();
        String line;
        if(!b.packed(d)){
            line=tale.call()+" I have a favour to ask of someone going to "+d.hall()+". Can you take a taste to a friend there? I'll give you two portions.";
            menu.add(ask("What's the story?",STORY));
        }else if(!b.answer(d)){
            line=tale.memory();
            menu.add(ask("How do I get an answer?",HELP));
        }else{
            line=b.returned(d)?"I remember "+b.pupil(d)+". You can have three portions for one "+tale.supply()+" now.":
                "I hear you have news from "+d.hall()+". Does "+b.pupil(d)+" remember?";
            if(!b.returned(d))menu.add(ask("Pass on the reply.",RETURN));
            menu.add(ask("Read the reply.",NEWS));
        }
        if(b.packed(d))menu.add(ask("Pack more.",ASK));
        if(!b.packed(d))menu.add(ask("How do I share it?",HELP));
        return new Page(Component.literal(line),menu,mark);
    }
}
