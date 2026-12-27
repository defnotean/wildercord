package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;

/** The crew describe the rules from the bank where you meet them. */
public record CanalVoice(OathholdCitizen resident) implements FolkTalk.Speaker {
    private BoatClub who(){return resident.club;}
    @Override public String key(){return "canal/"+who().id();}
    @Override public Component place(){return Component.literal(who().gate().name+"   ·   "+who().trade());}
    @Override public void listen(ServerPlayer p,boolean first,boolean done){resident.listenAtWindow(p,first,done);}
    @Override public Page page(ServerPlayer p,int n,VisitorBook b){
        if(!resident.willing(p) || !SeventhPane.valid(p))
            return new Page(Component.literal("Give us a moment. The watch has a boat on the water."),0);
        return page(n,b);
    }
    @Override public Page page(int n,VisitorBook history){
        var f=who();
        boolean met=history.find(key())>0;
        if(n==1)return next(f.story(),1);
        if(n==2)return next("Face the arch on the striped mat. Touch the gold square with an empty hand. Walk sideways to steer your paper boat through the lights. Six of eight will do. Stay on the boards until it comes back.",0);
        if(n==3)return next(f.gate().first,1);
        if(n==4)return next(f.gate().last,1);
        return new Page(Component.literal(met?f.again():f.hello()),0,
            ask(met?"Tell me again.":f.question(),1),
            ask("How do I race?",2),ask("The night of the flood.",3),ask("What happened at the lock?",4));
    }
}
