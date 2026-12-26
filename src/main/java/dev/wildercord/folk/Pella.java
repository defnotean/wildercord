package dev.wildercord.folk;

import dev.wildercord.content.Buttercup;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.villager.Villager;

import static dev.wildercord.content.SacredPigQuest.*;

/** Sister Pella keeps the old rite, but makes its cost and its
 * alternative explicit. Every treatment refers to the displayed step. */
record Pella(Villager keeper) implements FolkTalk.Speaker {
    private static final int HOME=0, STORY=1, OLD=2, RETURN=3, REMEMBER=4, RECEIVE=5;
    private static final int ACCEPT=100;
    @Override public String key(){return "pen."+keeper.getUUID();}
    @Override public Component place(){return text("place");}
    @Override public void listen(ServerPlayer p,boolean first,boolean done){
        if(!done){
            LocalFolk.greet(keeper,first);
            keeper.getLookControl().setLookAt(p,25,25);
        }
    }
    private static Choice ask(String key,int page){return new Choice(text("ask."+key),page);}
    private static Choice back(){return ask("back",HOME);}

    @Override public Page page(int n,VisitorBook book){
        return new Page(text("cold"),0);
    }

    @Override public Page page(ServerPlayer p,int n,VisitorBook book){
        var pig=patient(keeper);
        var step=stage(keeper,pig);
        if(n==STORY)return new Page(text("story"),1,ask("bell",REMEMBER),back());
        if(n==REMEMBER)return new Page(text("bell"),2,back());
        if(n==RETURN)return new Page(text(book.find(key())>=2?"twice":"work"),0,back());
        if(step==Buttercup.WELL){
            if(n==RECEIVE && claim(p,keeper))return new Page(text("healed"),0,ask("today",RETURN));
            if(unpaid(p,keeper))return new Page(text("waiting"),0,ask("receive",RECEIVE),ask("today",RETURN));
            return new Page(text("done"),0,ask("today",RETURN),ask("story",STORY));
        }
        if(pig==null)return new Page(text("absent"),0,ask("story",STORY));
        if(n==OLD){
            return new Page(text("line2").append(" ").append(text("line3").withStyle(ChatFormatting.RED))
                    .append(" ").append(text("safe")),0,
                back(),new Choice(text("ask.vow").withStyle(ChatFormatting.RED),ACCEPT+step.offer()));
        }
        if(n>=ACCEPT){
            if(!vow(p,keeper,n-ACCEPT))return new Page(text("cancel"),0,back());
            return new Page(text("confirm").withStyle(ChatFormatting.YELLOW).append(" ")
                    .append(text("line3").withStyle(ChatFormatting.RED)),0);
        }
        if(n>=Buttercup.FIRST_REMEDY){
            if(!step.matches(n))return new Page(text("another"),0,back());
            if(!tend(p,keeper,n))return new Page(text("need").append(" ").append(text(step.key)),0,back());
            if(step.next()==Buttercup.WELL)return new Page(text("healed"),0,ask("today",RETURN),ask("story",STORY));
            return new Page(text("progress."+step.key).append(" ").append(text(step.next().key)),0,
                ask(step.next().key,step.next().offer()),back());
        }
        var line=text(step.key);
        if(book.find(key())>=2)line=text("count").append(" ").append(line);
        return new Page(line,0,ask(step.key,step.offer()),ask("story",STORY),ask("old",OLD));
    }
}
