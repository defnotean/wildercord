package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;

/** Both voices share one line of a visitor's book. A caller can hear
 * either side first. A decision requires actually hearing both sides. */
public record FounderVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    static final int SIDE=1,WHERE=2,LEFT=3,RIGHT=4,WORK=5;
    static String key(BellFoundry f){return "bronze/"+f.pair();}
    @Override public String key(){return key(actor.founder());}
    @Override public Component place(){
        var f=actor.founder();
        return Component.literal(f.district()+"   ·   "+f.job().office);
    }
    @Override public void listen(ServerPlayer p,boolean start,boolean done){actor.listenAtWindow(p,start,done);}
    @Override public Page page(int n,VisitorBook record){return words(actor.founder(),n,record);}
    @Override public Page page(ServerPlayer p,int n,VisitorBook history){
        var f=actor.founder();
        if(!f.job().under() && !f.job().court())return words(f,n,history);
        var m=BellMould.ALL.get(f.house().ordinal());
        if(n==6){
            int score=FifthBell.score(p);
            FindTheBell.guide(p,m,false);
            if(m.active(score)){
                String line=m.detail(score);
                String reply=line.isEmpty()?"The wheel shows the bit we couldn't see from down here.":line;
                return next(reply+" If you're ever in a tight place, ring for us. You can "+m.promise+" with that voice.",0);
            }
            if(m.ready(score,dev.wildercord.lore.Postbag.record(p)))
                return next("It's in your pocket already. Take it upstairs to the watch. At the drum you can see who was still waiting on the other bank.",0);
            return next(m.started(score)?"Take that impression to the "+m.site+". We need the sound the "+m.boss+" makes.":m.story,0);
        }
        var page=words(f,n,history);
        if(n!=0)return page;
        var options=new java.util.ArrayList<>(page.menu());
        options.add(ask(m.active(FifthBell.score(p))?"Did you hear the bell?":"Whose bell is this?",6));
        return new Page(page.words(),java.util.List.copyOf(options),page.remember());
    }
    public static String call(BellFoundry f,double time){
        var a=FoundryStories.of(f);
        return !f.first()?a.reply():f.beat(time)<316?a.call():a.last();
    }
    private static String directions(BellFoundry f){
        var other=f.other();
        String where=switch(other.job()){
            case FOUNDER -> "behind the stone block under the stair. Look for the swinging bell.";
            case WAX -> "in and out of the north end of the passage with a piece of wax.";
            case WICK -> "checking the light across the passage from the bell.";
            case BASKET -> "carrying bread along the middle of this passage.";
            case TUNER -> "working behind the counter by the city wall.";
            case NOTE -> "on the brass path between the counter and the stair.";
            case BUD -> "beside the flowers in this stretch of the walk.";
            case VELLUM -> "painting on the parapet side of the walk, near the seat.";
            case TONGS,SPOOL -> "on the far side of this road, a little to the north.";
            default -> "on the other side of the road, a little to the south.";
        };
        return other.name()+" is "+where+" We meet here every half a minute or so.";
    }
    private static String road(BellFoundry f){
        if(f.job().gallery())return "Follow the flowers to the end of this walk. Go down the big white steps. There's a passage underneath them. A good place to wait out the rain.";
        if(f.job().road())return "Go in by the Lion or Flying Fish, then find the high steps at the palace. The bell makers cut a doorway straight through the stone beneath them.";
        if(f.job().court())return "Follow the brass south. You'll pass under the stair before you see the falls. Ask the founder there how the lock keepers heard the alarm.";
        return switch(f.house()){
            case WREN -> "At the north end of this passage there's a line of brass. Follow it to the yard. Eve and Finley know the count that brought the lock keepers up.";
            case MOTH -> "Walk north past the falls to the other passage. Put your hand on the stone under the Wren. You can feel the notch in the bronze.";
            case LILY -> "Across the palace, under the other southern stair, they make paper lamps. Find Adela after dark and ask about the snow indoors.";
            case HERON -> "Follow the brass north to the glass yard. Pearl is drawing a map you can follow with your eyes shut. Ask her which sound comes first.";
        };
    }
    static Page words(BellFoundry f,int n,VisitorBook history){
        var a=FoundryStories.of(f);
        String name=f.other().shortName();
        int face=f.first()?1:2;
        int old=history.find(key(f));
        String line=f.first()?a.first():a.second();
        if(n==WHERE)return next(directions(f),0);
        if(n==WORK)return next(road(f),0);
        if(n==SIDE)return next(line,old>=4?0:old|face);
        if(old==3 && (n==LEFT || n==RIGHT))return next(n==LEFT?a.accepted():a.declined(),n==LEFT?4:5);
        var hear=ask(old>=4 || (old&face)>0?"Tell me your part again.":"Tell me your side.",SIDE);
        var where=ask("Where can I find "+name+"?",WHERE);
        var work=ask("What's worth seeing nearby?",WORK);
        if(old==3)return new Page(Component.literal(a.question()),0,
            ask(a.left(),LEFT),ask(a.right(),RIGHT),hear,where,work);
        String opening=old==4?a.accepted():old==5?a.declined():old==0?a.question():
            old==face?"We're still trying to settle it. Have you asked "+name+"?":
            name+" got to you first, then? "+a.question();
        return new Page(Component.literal(opening),0,hear,where,work);
    }
}
