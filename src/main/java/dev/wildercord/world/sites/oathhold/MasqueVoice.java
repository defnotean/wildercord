package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Utterance;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.SilkRoad.*;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;

public record MasqueVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    private Mummer role(){return actor.company;}
    @Override public String key(){return RivetNote.address(role());}
    @Override public Component place(){
        var f=role();
        String part=switch(f.place()){
            case 0->"Pearl";
            case 1->"Head";
            case 11->"Tail";
            default->"Pole "+f.place();
        };
        return Component.literal(f.choir()?"Abbey Steps   ·   Hour "+(1+f.place()):
            (f.side()<0?"Marigold":"Raincoat")+"   ·   "+part);
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean done){
        if(done)Utterance.privateLine(actor,p,null);
        actor.listenAtWindow(p,first,done);
    }
    @Override public long context(){return actor.day().stage().context();}
    @Override public Page page(ServerPlayer p,int n,VisitorBook h){
        if(!actor.willing(p) || !SeventhPane.valid(p))
            return new Page(Component.literal("Walk with me for a moment. I must get back in step."),0);
        var talk=actor.day().stage();
        if(TheLittleMoon.cast(role()) && (n>=TheLittleMoon.SEE || n<=1 && role()!=DancersBow.REMI)){
            var answer=n==0?talk.moon().visit(p,menu(0,h,RunningSilk.page(p)),h.find(key())>0)
                :talk.moon().answer(p,n);
            Utterance.privateLine(actor,p,MoonLine.recording(role(),answer));
            return answer;
        }
        if(role()==DancersBow.REMI && (n==0 || n>=DogAtTheDance.WHY)){
            var answer=n==0?talk.dog().visit(p,menu(n,h,RunningSilk.page(p))):talk.dog().reply(p,n);
            if(n==0)answer=talk.moon().visit(p,answer,h.find(key())>0);
            Utterance.privateLine(actor,p,RemiLine.recording(answer));
            return answer;
        }
        var basic=n>=MasqueTalk.ASK?talk.answer(p,n):
            menu(n,h,n==3?RunningSilk.offer(p,role()):RunningSilk.page(p));
        var result=n>=MasqueTalk.ASK?basic:RivetNote.visit(role(),n,h,n==0?talk.invite(basic):basic);
        Utterance.privateLine(actor,p,RivetNote.recording(role(),result));
        return result;
    }
    @Override public Page page(int n,VisitorBook h){return RivetNote.visit(role(),n,h,menu(n,h,0));}
    private Page menu(int n,VisitorBook h,int bits){
        var f=role();
        var line=MasqueLetters.row(f);
        boolean known=h.find(key())>0;
        if(n==1)return next(line.reply(),1);
        if(n==2)return next(f.choir()?
            "The woman who sewed the silk saved all our wages for the thirteenth person in the dance. That could be you. Take a turn under each dragon at the Exchange fountain, then come back.":
            "Someone sewed a thirteenth pocket into every coat. All the money we find in those pockets goes under the abbey door. Ask a singer what it's for.",1);
        if(n==3){
            if(dragon(bits)!=0)return next(RunningSilk.gift(bits)+" It'll rest two minutes afterward. /adventurer masque call will bring it out or tuck it away.",1);
            if(f.choir())return !stage(bits)?next("Bring a strip of each colour. Ask to dance with each company at the Exchange fountain. Look for the pearls on the road.",1):
                new Page(Component.literal("Take the empty place. These three stops are low down, on the abbey wall. Use your bare hand. "+RunningSilk.lesson(bits)),1,
                    ask("What does each dragon do?",4),ask("I'm ready.",0));
            if(joined(bits))return next("Take both ends to a singer on the steps behind the north abbey. Ask them for your place.",1);
            if(steps(bits,f.side())==LENGTH)return next("You've earned this end of the silk. Join the other company across the fountain for its twin.",1);
            return next("Here. Start by the fountain. Cross the road from light to light until you get to the end by the water. Take your time. We'll remember your place. /adventurer masque",1);
        }
        if(n==4)return next("At half health, a monster's hit can wake a dragon. Red gives you two gold hearts and fire resistance. Blue gives you healing and speed. You'll keep the one you touch first, after you finish all three.",1);
        return new Page(Component.literal(known?line.later():line.hello()),0,
            ask(f==TheLittleMoon.KAVI?"What’s the story behind the cloth?":line.ask(),1),
            ask("The thirteenth pocket?",2),
            ask(dragon(bits)!=0?"Tell me about my dragon.":f.choir()?"Is there a place for me?":
                invited(bits,f.side())?"Which way next?":"Let me join the dance.",3));
    }
}
