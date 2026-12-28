package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.WatchLights.*;

public record RailVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    @Override public String key(){return "rail/"+actor.rail().id();}
    @Override public Component place(){
        var person=actor.rail();
        return Component.literal((person.berth()?person.ship():"West barracks")+"   ·   "+person.duty());
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean done){actor.listenAtWindow(p,first,done);}
    @Override public Page page(int route,VisitorBook memory){return words(actor.rail(),0,route,0);}
    @Override public Page page(ServerPlayer p,int route,VisitorBook memory){
        var person=actor.rail();
        if(SeventhPane.valid(p) && !actor.isSleeping()){
            int n=record(p);
            if(route==1 && person.berth())update(p,write(n,person.id()),person.boat());
            if(route==6)update(p,toggle(n),-1);
        }
        if(route==7 && person.boat()==4){
            var b=LentButton.book(p);
            if(b.gift()!=0)return new Page(Component.literal(person.loft()?
                "Good, you brought the copy. Take it up to the schools. We used to pass a bruised apple round the sick room, each of us pretending to be the one who'd picked it.":
                "I kept the old buttonhole open. Alis says she has room to put a flower through it now."),2,
                ask("Who has the other watch?",4),ask("Back.",0));
            return new Page(Component.literal(ButtonVoice.lead(b)),2,ask("Back.",0));
        }
        return words(person,record(p),route,p.level().getOverworldClockTime());
    }
    private static String log(int i){
        var b=CanalCrew.values()[i];
        return b.name+" has the "+new String[]{"yellow","blue","green","orange","pink","red"}[i]+
            " sail. Follow the "+(b.side<0?"west":"east")+" bank of the palace canal from the stairs. Look on deck "+
            (i<2?"near the first crossing.":i<4?"halfway down.":"by the fountain end.");
    }
    private static String next(int n,long clock){
        if(lit(n)==ALL)return "All six came home. The white light points the way when you take the oars. It can't see rocks. Watch the water.";
        for(int i=0;i<6;i++){
            if((lit(n)&1<<i)!=0)continue;
            if(!met(n,i+1) && !met(n,i+7)){
                var f=RailWatch.get(i+1);
                if(f.asleep(clock))f=RailWatch.get(i+7);
                return "Ask "+f.name()+" about the "+f.ship()+". "+(f.loft()?"Upstairs":"Downstairs")+
                    ", north wall, bunk "+(i+1)+" from the west. "+(read(n,i)?"You've already found the log.":"Then open the book aboard.");
            }
        }
        return "Time for the logs. "+log(Integer.numberOfTrailingZeros(~lit(n)&ALL));
    }
    static Page words(RailWatch f,int n,int route,long clock){
        int count=Integer.bitCount(lit(n));
        if(route==1)return new Page(Component.literal(f.answer()),2,
            f.berth()?ask("Show me the boat.",3):ask("Who needs me?",2),
            f.berth()?ask("Who has the other watch?",4):ask("How do the lights work?",5),
            f.boat()==4?ask("The sixth button.",7):ask("Stay a little.",0));
        if(route==2)return new Page(Component.literal(count+" of 6 lights. "+next(n,clock)),1,
            ask("How do the lights work?",5),ask("Back.",0));
        if(route==3 && f.berth())return new Page(Component.literal((read(n,f.boat())?
            "Yours is lit. ":"Find the log. ")+log(f.boat())),1,ask("Who's next?",2),ask("Back.",0));
        if(route==4 && f.berth()){
            var other=RailWatch.get(f.id()+(f.loft()?-6:6));
            String text=met(n,other.id())?together(f.boat()):other.name()+" has the same colour "+
                (f.loft()?"downstairs":"upstairs")+". "+(other.asleep(clock)?
                "Asleep just now. Try at dusk or dawn.":"On duty now. Tell them I sent you.");
            return new Page(Component.literal(text),2,ask("And the boat?",3),ask("Back.",0));
        }
        if(route==6)return new Page(Component.literal(hidden(n)?"Lamps packed away. Ask anyone here to set them afloat again.":
            "The lights are yours again. Take a boat into water."),1,ask("Back.",0));
        if(route==5){
            String s="Listen here. Open the matching log. Either order. At the oars hold a clock for the last city, a compass for home at three lights, a recovery compass for your last death at six.";
            if(count==0)return new Page(Component.literal(s),1,ask("Back.",0));
            return new Page(Component.literal(s),1,ask(hidden(n)?"Launch the lights.":"Stow the lights.",6),ask("Back.",0));
        }
        String words=f.memory();
        if(f.berth() && met(n,f.id()) && met(n,f.id()+(f.loft()?-6:6)))words=together(f.boat());
        return new Page(Component.literal(words),1,
            ask(f.berth() && met(n,f.id())?"Tell me again.":"Go on.",1),
            ask("Which light is missing?",2),ask("About the lights.",5));
    }
    private static String together(int i){
        return switch(i){
            case 0->"Sola and Fia still get up early once a year. One holds the lamp. The other waits until it turns and strikes the bell.";
            case 1->"We left the next line blank. Under it Tomo sewed a little pocket. Whatever they find in the river tomorrow can go there.";
            case 2->"Mika showed Nami her hand. Nami fetched her best linen. They cut it to strips and wound every rope on the landing.";
            case 3->"Pavel got his notch. Then he made Gerrit stand against the rail. Turns out the old man has lost half an inch.";
            case 4->"Ina let Alis pick the thread. Now there's a perfect little buttonhole in the coat, with nothing in it.";
            default->"They let the family on the hill draw the pot this year. The children put little faces in it. Half the watch recognised themselves.";
        };
    }
}
