package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;

public record WorkbenchTalk(OathholdCitizen actor) implements FolkTalk.Speaker {
    private record Craft(String hello,String again,String question,String answer){}
    private record Exchange(String ask,String reply,String next,String again){}
    private static final Craft[] TOOLS={
        new Craft("Stand where I can see how the hem falls. There, that's better.","Did the lining hold?",
            "Why the long stitches?","They're long enough to pull out with one hand. The lady inside the gown might still have other ideas."),
        new Craft("Mind the lamp. If I lose another pearl in that grate I'll have to marry the chimney sweep.","Hold still. Is that my chain?",
            "How do you catch a pearl?","Put velvet round the edge of the bench. When I was new I worked over a bowl of soup. Once was enough."),
        new Craft("Put a foot up here. I can tell where you've been from the way you wear down a heel.","Still taking the long way?",
            "Whose foot is that?","My father's. Wood keeps the shape better than leather. I make one pair in his size every winter for the gatehouse."),
        new Craft("Duck a little. Some of these pins are long enough to run a man through.","That looks like a hat coming in.",
            "Can a hat change a face?","Try a low brim when you want to keep a secret. Now turn it up and tell me you don't want to share it."),
        new Craft("Wait for the sparks to die. I've got a little work between heats.","I know those footsteps.",
            "When is it ready?","Watch the thin edge lose its shadow. You can see the heat leave from the ends, like two curtains closing."),
        new Craft("Hold your hand as if you were carrying a cup. That's how I find the grip.","Still got all your fingers?",
            "Where should it balance?","Depends what you want it to do. A blade you hold on watch has to feel light after three hours of rain."),
        new Craft("If you can climb the steps in it and pick up a coin on the way, I've done my work.","Try the other shoulder today.",
            "What makes a good joint?","The two plates slide past each other like scales. A knee is easy. Try doing it eight times on a glove."),
        new Craft("Clean side towards me, please. I like to know which way the paint is going.","I remember your colours.",
            "Why paint the back?","Who spends the most time looking at a shield? I've put more family faces on the inside than lions on the front."),
        new Craft("Come round where the gold catches. That's a line of little fish if you look closely.","I saved your place.",
            "How fine is the brush?","Three hairs from the tip of a cat's tail. I collect them from the window seat while she's out finding her breakfast."),
        new Craft("There's a drop of river water in that glass. Give it a moment to settle.","The glass is clean today.",
            "Why the long neck?","So a drop that wants to get away has a cold place to come home to. My teacher called it the long road back."),
        new Craft("Step into the shade of the awning. You can see the small moon go round the big one.","Have we made another turn?",
            "What drives it?","A bag of shot under the counter. My old cat used to ride it all the way down and shout for me to wind it back up."),
        new Craft("There are three ways to make a mark in this town. I can witness two of them.","Welcome back. Dry hands?",
            "What's the third mark?","A promise spoken in front of two neighbours. The ink is free but the witnesses usually want lunch."),
        new Craft("Run your hand along that curve. Your eyes will forgive a bump long before your palm will.","I kept the good shavings.",
            "How do you bend it?","An hour in a box of steam and then all hands to the mould. The trick is to ask for the hands before you open the box."),
        new Craft("Keep a thumb on the end, will you? I've spent half my life retrieving the other end of something.","Easy with the knots.",
            "Which knot is hardest?","The one you have to get out in the dark. I make my apprentices sit under the counter and untie their own shoes."),
        new Craft("Put a stone on that corner. The wind has firm views on how much ocean belongs on this chart.","There's a new shoal today.",
            "Who names the rocks?","The first person to hit one, usually. You can tell from the number of rocks named after saints and mothers."),
        new Craft("Both hands on the wheel if you please. There's a lot of sea on the other end.","Still a steady hand.",
            "Why one pale spoke?","You can feel the grain under a glove. On a black night that bit of ash tells you when the rudder's straight."),
        new Craft("Let me set this down. If I shake it, forty pins fall out and nobody gets to go home barefoot.","I've got both hems tucked up now.",
            "Why all the pockets?","Each pocket is a different house. I know which lady I'm going to by how the keys knock when I walk."),
        new Craft("If you're going to stop me, do it on the way back. It's lighter then.","Here for another round?",
            "How hot is that box?","Warm enough for a pie. I found out the day the cook put my dinner in with a bundle of cold rivets."),
        new Craft("My hands are full of entirely private correspondence. The ink on my sleeve is my own.","Your name's easy to spell.",
            "Who writes to you?","A little girl learning her letters. I've had a whole year of the alphabet, one lovely crooked sheet at a time."),
        new Craft("I can stop for a moment. The tide takes a little breath before it turns.","You're in time for the tide.",
            "How do you stay dry?","Walk close to the wall on the way out. On the way back I take my shoes off and give up.")
    };
    private static final Exchange[] PASS={
        new Exchange("Red or rose?","Against the skin.","Two yards more?","Make it three."),
        new Exchange("Good clasp?","Try it twice.","Found the pearl?","Check the hinge."),
        new Exchange("One left foot.","Got its twin.","Wide enough?","Give it a thumb."),
        new Exchange("Trim the brim?","Leave the curl.","Loose feather.","Pass the pin."),
        new Exchange("Lost the heat?","One more blow.","New bar here.","Tongs first."),
        new Exchange("Hilt first?","Flat on the cloth.","Does it sit?","Like a swallow."),
        new Exchange("Pinching here?","Lift the strap.","Both shoulders?","Just the left."),
        new Exchange("One more coat?","After the rain.","Real gold?","Only the whiskers."),
        new Exchange("Leaf or powder?","Leaf, face down.","Torn corner.","I'll add a vine."),
        new Exchange("Blue or clear?","Clear this time.","Still cloudy?","Hold it up."),
        new Exchange("Is that the pole?","Other end.","One tooth short.","Look in the lid."),
        new Exchange("All signed?","One mark left.","Sand or wax?","Sand it first."),
        new Exchange("Port side?","Follow the grain.","Dry yet?","Give it a turn."),
        new Exchange("New cord in.","Keep it wet.","Cut that loop?","It's the draw."),
        new Exchange("Soundings in?","Read from deep.","Here or here?","A little north."),
        new Exchange("Hard over?","Just a quarter.","Which spoke?","The pale one.")
    };
    static String key(BenchHand f){return "bench/"+f.id();}
    @Override public String key(){return key(actor.atBench());}
    @Override public Component place(){
        var f=actor.atBench();
        return Component.literal(GuildOrders.street(f.lane())+"   ·   "+f.job().title);
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean done){actor.listenAtWindow(p,first,done);}
    @Override public Page page(int n,VisitorBook b){return scene(actor.atBench(),n,b,GuildBook.EMPTY);}
    @Override public Page page(ServerPlayer p,int n,VisitorBook b){
        var f=actor.atBench();
        var before=GuildOrders.book(p);
        var now=decide(f,n,before);
        GuildOrders.write(p,before,now,f.lane());
        return scene(f,n,b,now);
    }
    static GuildBook decide(BenchHand f,int n,GuildBook b){
        if(n==1)return b.hear(f);
        if(n==6 || n==7)return b.sign(f,n-5);
        if(f.runner() && n>=10 && n<=14)return b.carry(n-10);
        return b;
    }
    public static String call(BenchHand f,double t){
        var work=f.runner()?f.colleague(t):f;
        var pair=PASS[work.job().ordinal()];
        double tick=f.lane().clock(t)+work.seat()%2*117+(work.seat()/2)*192;
        boolean later=(((long)Math.floor(tick/384)+f.lane().id())&1)!=0;
        return f.runner()?(later?pair.next:pair.ask):(later?pair.again:pair.reply);
    }
    private static String name(BenchHand f,int i){return f.neighbour(i).name().split(" ")[0];}
    static String lead(BenchHand f,GuildBook b){
        var l=f.lane();
        if(b.ready(l)){
            if(f.runner())return "You've heard enough. Give me the word and I'll pass it on.";
            return "Speak to "+name(f,4)+" or "+name(f,5)+". Either runner can take the order.";
        }
        if(b.choice(l)!=0 && b.voices(l)==4)return "All four voices. Thanks for hearing us out.";
        for(int i=1;i<=4;i++){
            int other=(f.seat()+i)%4;
            if(!b.heard(f.neighbour(other)))return (b.choice(l)!=0?"There's more. ":b.voices(l)==0?
                "Ask at two benches. ":"One more voice. ")+"Try "+name(f,other)+(other<2?" by the avenue.":" at the far end.");
        }
        return "";
    }
    private static Page lanterns(BenchHand f,int n,int old,GuildBook b){
        var menu=new ArrayList<FolkTalk.Choice>();
        if(n==8){
            var own=GuildLight.at(f.lane().road()+1);
            for(var light:GuildLight.values()){
                int level=b.rank(light.ordinal());
                String word=level==0?"Meet ":b.light()==light.slot()?"With me   ·   ":"";
                menu.add(ask(word+light.name+" the "+light.shape,20+light.ordinal()));
            }
            if(b.light()!=0)menu.add(ask("Let mine rest.",10));
            menu.add(ask("Something else.",0));
            String word=b.done(-1)==0?"Sign an order here and "+own.name+" will go with you.":
                "They share a wick. After one helps you, give them all a minute and a half.";
            return new Page(Component.literal(word+" A compass will bring your light out, or crouch with empty hands. Follow it to a neighbour."),menu,old);
        }
        if(n>=20 && n<=23){
            var light=GuildLight.at(n-19);
            int level=b.rank(light.ordinal());
            String road=GateRoad.values()[light.ordinal()].road;
            String guide=switch(level){
                case 0->"Finish an order on "+road+".";
                case 1->"Sign three orders on "+road+" for a brighter flame.";
                case 2->"It grows again at six orders on "+road+".";
                case 3->"Hear four voices and sign every order on "+road+" for a crown.";
                default->"Every bench on "+road+" gave a little gold for that crown.";
            };
            if(level!=0 && b.light()!=light.slot())menu.add(ask("Come with me, "+light.name+".",10+light.slot()));
            menu.add(ask("Other lanterns.",8));
            menu.add(ask("Back to work.",0));
            return new Page(Component.literal(light.story+"  "+guide),menu,old);
        }
        var light=GuildLight.at(b.light());
        String news=light==null?"I'll keep the wick trimmed until you get back.":
            light.name+" is yours for the road. "+light.help+" for "+light.seconds(b.rank(light.ordinal()))+" seconds.";
        return new Page(Component.literal(news),old,ask("Other lanterns.",8),ask("Something else.",0));
    }
    static Page scene(BenchHand f,int n,VisitorBook log,GuildBook b){
        var l=f.lane();
        var o=OpenOrders.get(l);
        var c=TOOLS[f.job().ordinal()];
        int old=log.find(key(f)),choice=b.choice(l);
        if(n==1)return new Page(Component.literal(o.saw(f)+"  "+lead(f,b)),old|1,
            ask(f.runner() && b.ready(l)?"I have an answer.":"About the order.",3),ask("Something else.",0));
        if(n==2)return next(c.answer,old|2);
        if(n>=8 && f.runner())return lanterns(f,n,old,b);
        if(n>=3 && choice!=0){
            if(!f.runner())return next(o.ending(choice),old|4);
            var light=GuildLight.at(l.road()+1);
            return new Page(Component.literal(o.ending(choice)),old|4,ask("Tell me about "+light.name+".",20+l.road()),ask("Something else.",0));
        }
        if(n>=3 && f.runner() && b.ready(l)){
            if(n==4 || n==5){
                String word=n==4?o.first():o.second();
                return new Page(Component.literal(word+"  Once I take the order, that's what we'll do. Shall I tell the others?"),
                    old,ask("Yes. Give them my word.",n+2),ask("Let me think.",3));
            }
            return new Page(Component.literal(o.title()+"   ·   "+o.problem()),old,
                ask(o.first(),4),ask(o.second(),5),ask("Tell me what you saw.",1),ask("Another time.",0));
        }
        if(n==3)return new Page(Component.literal(o.problem()+"  "+lead(f,b)),old,
            ask("What do you know?",1),ask("Something else.",0));
        var menu=new ArrayList<FolkTalk.Choice>();
        menu.add(ask((old&1)!=0?"Tell me again.":"What happened here?",1));
        menu.add(ask(c.question,2));
        menu.add(ask(choice!=0?"How did it turn out?":f.runner() && b.ready(l)?"Take my order.":o.title(),3));
        if(f.runner())menu.add(ask("The guild lanterns.",8));
        boolean met=old!=0 || b.heard(f);
        String greeting=met?c.again:c.hello;
        String news=choice!=0?o.title()+"   ·   We've passed your word along.":o.problem();
        return new Page(Component.literal(greeting+"  "+news),menu,old);
    }
}
