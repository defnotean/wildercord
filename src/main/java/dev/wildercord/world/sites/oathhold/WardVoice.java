package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import dev.wildercord.folk.NumberNine;
import dev.wildercord.folk.MossSleeve;
import dev.wildercord.folk.PaxSteps;
import dev.wildercord.folk.TamiLatch;
import dev.wildercord.folk.IdaRain;
import dev.wildercord.folk.EsraSignal;
import dev.wildercord.folk.SaucerTable;
import dev.wildercord.folk.JoryGraft;
import dev.wildercord.folk.RelicPress;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.lore.Postbag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.Ward.*;

/** A conversation is also a route out of town. The bedside gives
 * directions to the encounter even if the reader owns no post yet. */
public record WardVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    public static boolean mayAsk(OathholdCitizen actor,ServerPlayer p){
        var ward=actor.ward();
        return ward!=null && Quilt.canSit(p,actor,ward);
    }
    @Override public String key(){return "quilt/"+actor.ward().id();}
    @Override public Component place(){
        var f=actor.ward();
        return Component.literal(printedName(f.place())+"   ·   "+f.job().title);
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean done){actor.listenAtWindow(p,first,done);}
    @Override public Page page(int route,VisitorBook v){return words(actor.ward(),Quilt.NONE,0,0);}
    @Override public Page page(ServerPlayer p,int route,VisitorBook v){
        var f=actor.ward();
        if(!Quilt.canSit(p,actor,f))return new Page(Component.literal("Come sit by me when the room is quiet."),0);
        var b=Quilt.visit(p,f,route);
        long proof=Postbag.record(p);
        if(route==5 || route==7 || route==8){
            int place=route==5?suggest(chart(b,proof)):route==7?LOOM:f.place();
            LanternRegister.point(p,new MarinerChart.Pin(MarinerRoute.WARDS,place));
        }
        var page=words(f,b,proof,route);
        if(f.story()!=null && (f.story().gift()==Keepsake.GAUNTLET || f.story().gift()==Keepsake.MASK
                || f.story().gift()==Keepsake.SHIELD))return RelicPress.bedside(actor,p,route,page);
        if(f.story()!=null && f.story().gift()==Keepsake.ANTLERS)return JoryGraft.bedside(actor,p,route,page);
        if(f.story()!=null && (f.story().gift()==Keepsake.PORCELAIN || f.story().gift()==Keepsake.MITT
                || f.story().gift()==Keepsake.FAN || f.story().gift()==Keepsake.CRESCENT))
            return SaucerTable.bedside(actor,p,route,page);
        if(f.story()!=null && f.story().gift()==Keepsake.HORN)return EsraSignal.bedside(actor,p,route,page);
        if(f.story()!=null && f.story().gift()==Keepsake.LEDGER)return IdaRain.bedside(actor,p,route,page);
        if(f.story()!=null && f.story().gift()==Keepsake.KEY)return TamiLatch.bedside(actor,p,route,page);
        if(f.story()!=null && f.story().gift()==Keepsake.BOOT)return PaxSteps.bedside(actor,p,route,page);
        if(f.story()!=null && f.story().gift()==Keepsake.PAW)return MossSleeve.bedside(actor,p,route,page);
        return f.story()!=null && f.story().gift()==Keepsake.WHORL?
            NumberNine.bedside(actor,p,route,page):page;
    }
    private static final Choice ROAD=ask("Where should I take my news?",5);
    private static final Choice FIRE=ask("How does the quilt work?",4);
    private static final Choice SEAMS=ask("Can we look at my stitching?",6);
    private static final Choice BACK=ask("Stay a little.",0);
    private static final Choice FOX=ask("Mark the fire by the fox.",7);
    private static Page say(String s,Choice... choices){return new Page(Component.literal(s),1,choices);}

    private static Component post(Keepsake g,String field){return Component.translatable("post.wildercord."+g.id+"."+field);}

    static Page words(WardFolk f,Quilt b,long proof,int route){
        var a=f.story();
        if(route==4)return say(
            "Earn a keepsake and take its story to the person on the fox page. Sew one patch. Use your satchel on a lit campfire and sit close. Your last stitch picks Warmth or Wind.",
            FOX,ask("What does each side do?",10),SEAMS,BACK);
        if(route==10)return say(
            "Warmth feeds you. Wind quickens your step and softens a fall. Both tend wounds. Party friends crouch by the fire. Each square buys two seconds and a whole room buys six more.",
            FOX,ROAD,BACK);
        if(route==6)return say(b.size()==0?
            "Your cloth is bare. Each person has a different square in mind. You can always go back, turn one over and put it first.":
            b.title()+"   ·   "+b.side()+"   ·   "+b.seconds()+"s\n"+b.size()+" of 45 squares, "+b.houses()+
            " of 11 rooms. Bring a favourite back to the front by asking its maker to sew it again.",
            ROAD,FOX,FIRE,BACK);
        if(route==5 || route==7 || route==8){
            long page=chart(b,proof);
            int place=route==5?suggest(page):route==7?LOOM:f.place();
            var pin=stop(place,page);
            return say(pin.name()+"   ·   "+pin.hint(),FIRE,BACK);
        }
        if(a==null){
            if(route==9){
                var w=f.house();
                long todo=w.patches()&~b.sewn();
                if(todo==0)return say("All four made it into your quilt. Come back after breakfast to show us which one you wear on top.",ROAD,SEAMS,BACK);
                long waiting=proof&todo;
                int slot=Long.numberOfTrailingZeros(waiting==0?todo:waiting);
                var g=Keepsake.at(slot);
                var friend=FourPillows.find(g);
                return new Page(Component.literal(friend.name()+(waiting==0?" is waiting for ":" has been asking about "))
                    .append(post(g,"name")).append(". ").append(waiting==0?post(g,"source"):
                        Component.literal("You've seen it. Tell them in person when they're awake.")),1,
                    ask("Keep this room on my map.",8),ROAD,BACK);
            }
            var local=f.gate()?FOX:ask("Who in here needs news?",9);
            return say(OPEN[f.id()-46],local,ROAD,FIRE,SEAMS);
        }
        var g=a.gift();
        boolean ready=g.earned(proof);
        if(route==2 || route==3){
            if(!b.done(g))return say("We need the tale before we can cut the cloth.",BACK);
            return new Page(Component.literal(a.answer(b.turned(g))+"\n"+b.title()+"   ·   "+b.side()+"   ·   "+b.size()+"/45"),2,
                FIRE,FOX,ask("Turn the cloth over.",1),ROAD);
        }
        if(route==1){
            if(!ready)return new Page(Component.literal(a.after()+"\n").append(post(g,"name")),1,
                ask("Where can I look?",11),ask("Put this place on my map.",8),BACK);
            return new Page(Component.literal(a.after()+"\nWhich shall I put on top?"),2,
                ask(a.first()+"   ·   Warmth",2),ask(a.second()+"   ·   Wind",3),FIRE,BACK);
        }
        if(route==11)return new Page(post(g,"name").copy().append("   ·   ").append(post(g,"source"))
            .append(f.resident()?" "+f.rest():" Find me here by the still."),1,
            ask("Remember where we met.",8),ROAD,BACK);
        String hello=b.done(g)?a.answer(b.turned(g))+" You can still change your mind.":a.before();
        var next=!ready?ask("Tell me the rest.",1):b.done(g)?ask("Sew that patch again.",1):
            new Choice(Component.literal("Show ").append(post(g,"name")),1);
        return say(hello,next,ready?SEAMS:ask("Where can I help?",11),FIRE,ROAD);
    }

    private static final String[] OPEN={
        "My sister Sol wears her boots in bed at Hazel. I rub the insides with mint. The girl says it keeps the ghosts off.",
        "They carry my cup out by the handle. One day I'll tell them the handle came off in my hand on the crossing.",
        "I planted all that thyme for the bees. Now every cook in the palace has a little pair of scissors.",
        "I used to walk the far wall. At each sick house you could hear the same four notes on a different instrument.",
        "We send stew to the walls in closed crocks. Some come back full of poems. I'd be just as glad of the lids.",
        "Hett says I cut the buttonholes too wide. I cut one for a mitten and one for a bare hand. People go out in winter too.",
        "My sister writes with the fat end of a reed. When I wash the boards I can still read every word she sent last spring.",
        "Lift the corner with the fox. That empty square in the middle is for the fire. A single piece of cloth is enough to start.",
        "Give me an inch and I'll give you two back. My mother insisted you should be able to grow into a good coat.",
        "Kito and I send letters under the same door. His are so clean he must get the porter to write them again.",
        "Fenna taught me to turn a seam under without looking. I'd give the whole loom to see her do it one more time.",
        "See the bright ear on the fox? You can find this fire from the south walk by keeping it just left of the tower.",
        "I've copied nine lists of the missing. Tomorrow I get to write the names on the list of people who've come home.",
        "Found a recipe for fish pie in this pattern book. There were instructions for a hem all the way round the dish.",
        "People are forever looking for pins here. My apron rattles like rain every time I sweep the floor.",
        "Nima says she has no use for a second cup. I leave one turned over beside the first, in case she has a visitor.",
        "Jory has been saving pear seeds in the little tin by his bed. I promised to set them along the wall.",
        "Bess can whistle through a split lip. The walls of Snowdrop are rather thin. Have mercy when you choose a tune.",
        "Nell helped me fold a boat for my little boy. He took it to sea in a basin the very same evening.",
        "Oren and I agree about very little except the hour of dinner. I bring the plates up early, just for spite.",
        "Ida asks me for a sheet of paper every evening. By dawn it's covered in the names of people who owe her a dance.",
        "I used to keep vigil here alone. Now Enid takes my hand as soon as the sun begins to dip.",
        "Mira sells me a cure for the hiccups every morning. It costs exactly an extra five minutes of my time.",
        "Niko used a boot for a doorstop until it filled with snow. We grow parsley in it now.",
        "Mara reads prayers aloud and leaves out all the names. She says she'd rather everybody got a chance.",
        "Esra wakes before me. When it's time for my first round there's always a fresh peach on the step.",
        "Meli says a broth should be clear enough to see your dreams in it. My mother put in barley and took her chances.",
        "Ada can tell you the hour from the smell of the bakehouse. She is rarely wrong by more than a biscuit.",
        "Pax has asked me to bring my boots in for a fitting. They are the only things holding my socks together.",
        "Sia scorched the window latch last week. An accident, she says. We've never had a warmer room.",
        "Rafi whistled the winter right out of the chimney last night. I was halfway down the steps before I heard the laugh.",
        "Kian keeps his place in the book with a pebble. It's a fair climb back up to the beginning if he loses it.",
        "Rin turned the lanterns down so I could see the stars. I found the one my father used to point out from the ferry.",
        "Lin got a letter from home with no date on it. We're going to write back on the other half and save a sheet.",
        "Calen filed a little moon in the handle of my spoon. I could pick it out of a drawer in the dark.",
        "Neve gave me a fistful of sand from the far shore. I'll have you know it's very good for cleaning brass.",
        "Tao has a way with broken things. Even the chipped blue saucer holds water now.",
        "I grow the sharp little leaves. Rei measures them. We disagree on what counts as a handful.",
        "Sweets pays me in pears when I agree to use the short ruler. The pears are quite small now too.",
        "I gave Peter just enough willow to make a sore hand useful again. He's been writing to his son since first light.",
        "I tell him all about the city except the part where I miss him. Ila says he can tell from the length of the letters.",
        "A wall needs a crack or two. Where else would you put a strawberry?",
        "Cay asked me to leave the weeds. I told him I'd leave any he could give a name to. We're up to a hundred.",
        "My first fox looked like a hen. I gave it a splendid tail and it has been a fox ever since.",
        "Torin makes these long-tailed creatures. I keep a whole spool of rust red out of his reach for the winter.",
        "We took down a sail to make this cloth. When the wind comes through the arch I can still hear it filling.",
        "One patch keeps the chill away. A full house of four holds the heat a bit longer. I measured it by the kettle.",
        "I keep a bowl for any dog that takes the road with you. Even the big one with the wet nose.",
        "There's a name on each of the little squares. When I read them round the fire I always start with the one you chose last."
    };
}
