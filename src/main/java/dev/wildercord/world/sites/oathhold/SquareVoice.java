package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;

/** Speak to an apprentice at the north bench, hear the result from
 * the owner to the south. Questions travel between the branches of a
 * trade. Each trade only has one signed answer in a player's book. */
public record SquareVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    @Override public String key(){return "square/"+actor.guildHand().id();}
    @Override public Component place(){
        var f=actor.guildHand();
        return Component.literal(f.square().name()+"   ·   "+f.job());
    }
    @Override public long context(){return ProofInvite.context(actor);}
    @Override public void listen(ServerPlayer p,boolean first,boolean done){ProofInvite.listen(actor,p,first,done);}
    @Override public Page page(int route,VisitorBook book){
        return words(actor.guildHand(),GuildLetters.EMPTY,route,false);
    }
    @Override public Page page(ServerPlayer p,int route,VisitorBook book){
        if(!GuildLetters.working(p,actor))return new Page(Component.literal("Let's speak again when we can both get back to work."),0);
        var card=words(actor.guildHand(),GuildLetters.hear(p,actor,route),route,book.find(key())!=0);
        return ProofInvite.page(actor,p,route,RunnersCall.receive(p,actor,card,route));
    }
    private static String way(GuildHand f){
        return switch(f.duty()){
            case 0 -> "Take the wide path round to the north bench. "+f.peer(1).name()+" has a question for you.";
            case 1 -> "See "+f.peer(0).name()+" at the south bench. Go round the big display. If you pass another "+f.peer(0).job().toLowerCase(java.util.Locale.ROOT)+", they'll know too.";
            case 2 -> "I'm on the request board. Speak to me standing up for work or crouch for a chat. "+f.peer(3).name()+" has the wares.";
            case 3 -> "Stand up to see what I'm selling. Crouch here if you'd like a word. "+f.peer(2).name()+" looks after the board.";
            case 4 -> "I'm on the early shift with "+f.peer(5).name()+". We take our break by the north bench. Come over when you see us talking.";
            default -> "We walk out from the display to the north bench. If you find anything on the way, give it to "+f.peer(4).name()+".";
        };
    }
    private static String report(GuildHand f,GuildLetters b,TradeStory line){
        var place=b.origin(f.square());
        var author=GuildHand.assigned(place,1);
        if(b.sealed(place))return line.answer(b.second(place));
        return author.name()+" at "+place.name()+" took down your answer. “"+line.label(b.second(place))+
            "” Ask the owner at the south bench how things went.";
    }
    static Page words(GuildHand f,GuildLetters b,int route,boolean met){
        var a=f.square();
        var line=TradeStory.at(a);
        boolean answered=b.answered(a);
        int memory=b.sealed(a)?3:answered?2:1;
        if(route==9 && f.duty()==0 && b.sealed(a))return next("I can teach you to make the "+Tailwind.piece(a)+". Touch the white tile in the middle of either counter with an empty hand. "+WingLesson.lesson(a.quarter()),memory);
        if(route==5)return next(way(f),memory);
        if(route==6)return next("One question travels round each trade. Give an apprentice your answer at the north bench. Ask an owner for news at the south one. You've heard back from "+b.seals()+" of 32 trades.",memory);
        if(route==7)return next(line.problem(),memory);
        if(route==8)return next(f.peer(0).name()+" runs the bench on the south side. "+f.peer(2).name()+" keeps the request board.",memory);
        if(route==1 && !answered){
            if(f.duty()==1)return new Page(Component.literal(line.problem()),1,
                ask(line.first(),2),ask(line.second(),3),ask("I need time.",0));
            return new Page(Component.literal(f.peer(1).name()+" has our letter at the north bench. You can leave an answer there."),1,
                ask("Read it to me.",7),ask("How do letters work?",6),ask("Thanks.",0));
        }
        if((route==2 || route==3) && answered)
            return new Page(Component.literal("I'll write that down. “"+line.label(b.second(a))+"” "+way(f)),memory,
                ask("The other letters?",6),ask("One more thing.",0));
        if(route==4 && answered){
            if(f.duty()==0 && b.sealed(a))return new Page(Component.literal(report(f,b,line)),memory,
                ask("Teach me a craft.",9),ask("One more thing.",0));
            return next(report(f,b,line),memory);
        }
        String greeting=line.greeting(f);
        if(f.duty()==1 && answered)
            greeting=b.origin(a)==a?
                "You helped with our letter. I still have the slip here. “"+line.label(b.second(a))+"”":
                "I've got news from "+b.origin(a).name()+". You know "+GuildHand.assigned(b.origin(a),1).name()+", don't you?";
        else if(met && f.duty()==0 && answered && !b.sealed(a))
            greeting="There's a reply for you from "+b.origin(a).name()+". I kept it safe under my apron.";
        String topic=!answered?f.duty()==1?"My advice?":"Who needs a hand?":
            b.sealed(a)?"What happened?":f.duty()==0?"Read the reply.":"My answer?";
        return new Page(Component.literal(greeting),memory,ask(topic,answered?4:1),
            ask("Your shift?",5),ask(f.duty()==0 && b.sealed(a)?"Teach me a craft.":"Other trades?",f.duty()==0 && b.sealed(a)?9:6),ask(!answered && f.duty()==1?"Who runs this place?":"Read the letter.",!answered && f.duty()==1?8:7));
    }
}
