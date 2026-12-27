package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.RiverNames.*;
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
        return menu(n,b,reply(p,who(),n));
    }
    @Override public Page page(int n,VisitorBook history){return menu(n,history,0);}
    private Page window(int bits){
        var f=who();
        boolean ada=f.gate()==Season.LEAF && f.seat()==15;
        if((bits&NAME)!=0)return next(ada?
            ((bits&LIGHTS)!=0?"Watchlight. A name you can see from any far shore.":"All Aboard. You'll have air enough for two.")+
                " The little swan goes wherever you do. Face open water and call /adventurer boats sail.":
            "Twenty-eight. I knew there was one missing. Some night when the gate is lit you should bring the swan back here.",1);
        if(!won(bits,f.gate())){
            String score=tried(bits,f.gate())?"Your best was "+best(bits,f.gate())+". ":"";
            return next(score+"The starter keeps a sail from the flood. Beat "+BoatClub.at(f.gate(),1).name()+
                " to take it home. Six lights. Try for all eight and there's a golden oar in it.",1);
        }
        int count=survivors(bits);
        if(wins(bits)<4)return next(windows(f.gate())+" windows here. "+count+
            " between the sails you've won. Bring all four to Ada Hole on the right bank under the golden carp.",1);
        if(!ada)return next("Ada's waiting by the carp. Four sails, twenty-seven little windows. Ask her whose name is missing.",1);
        if((bits&COUNTED)==0)return new Page(Component.literal(
            "Seven. Six. Nine. Five. We saved twenty-seven people. You'd think I could stop counting now. There's one square of paper left."),1,
            ask("Who brought you home, Ada?",5),ask("Let me count them again.",0));
        return new Page(Component.literal(
            "My sister. She swam after me with a lantern in her teeth. Twenty-eight. The last name is mine. Help me name the boat. We'll paint it on the sail for good."),1,
            ask("Watchlight. See in the dark.",6),ask("All Aboard. Breathe underwater.",7),ask("Let me think.",0));
    }
    private Page menu(int n,VisitorBook history,int bits){
        var f=who();
        boolean met=history.find(key())>0;
        if(n==1)return next(f.story(),1);
        if(n==2)return next("Face the arch on the striped mat. Touch the gold square with an empty hand. Walk sideways to steer your paper boat through the lights. Six of eight will do. Stay on the boards until it comes back.",0);
        if(n==3)return new Page(Component.literal(f.gate().first),1,ask("What happened then?",4),ask("Something else.",0));
        if(n==4)return next(f.gate().last,1);
        if(n>=5)return window(bits);
        String words=met?f.again():f.hello();
        if(f.rival() && tried(bits,f.gate())){
            words=switch(best(bits,f.gate())){
                case 8 -> "Eight! I pulled in my oars to watch you bring the last one home. Shall we go again?";
                case 6,7 -> "You got me on the way back. One day I'll win my gate back. Give me a rematch?";
                case 5 -> "Five apiece. We should settle that.";
                default -> "Follow me in the first few yards. Watch the lamps when I turn. You'll get past me next time.";
            };
        }
        return new Page(Component.literal(words),0,
            ask(met?"Tell me again.":f.question(),1),
            ask("How do I race?",2),ask("The night of the flood.",3),ask(wins(bits)==4?"I have all four sails.":"Who sent the little boats?",8));
    }
}
