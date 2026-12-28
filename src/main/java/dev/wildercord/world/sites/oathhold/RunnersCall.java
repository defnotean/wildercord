package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;
import static java.lang.Math.*;

/** The carrier, a real apprentice on this bank, then the same carrier
 * on another trip. A later player can still help after the break. */
public record RunnersCall(OathholdCitizen actor) implements FolkTalk.Speaker {
    static final int OFFER=2,RETURN=4,DROP=91;
    private record Line(String call,String item,String origin,String receiver,String after){}
    private static final List<Line> CARDS=List.of(
        new Line("Tea for the late shift!","the blue kettle",
            "I used to make tea for my father on watch. He said the heavy little cup never tipped in a gale. I still take that cup out with me.",
            "That dent in the lid is just the right size for a thumb. We take turns topping up the pot.",
            "I had a hot cup myself. First time in weeks."),
        new Line("Teeth for the waterwheel!","a cloth roll of cogs",
            "My sister keeps a box of teeth from the old mill. One of them's made of apple wood. It lasted longer than the iron ones.",
            "Good, the small one fits. Listen. We can have the windows open again.",
            "I found another apple tree in flower. I've marked it for spring."),
        new Line("Hear that little bell?","a pair of tuning forks",
            "No two bells on this street agree. Set a fork against your teeth and you can feel which one to tune next.",
            "I tried the short fork on our shutters. The whole room sang back. Even the cups.",
            "I rang them all at once. My chest is still humming."),
        new Line("Fresh coals! Clear a path!","a box of banked coals",
            "My grandmother walked all this way with one bright coal in a bed of grey. There's a little of her fire in every house on this street.",
            "Oh, it's still red in the middle. Thank you. We keep a bit of the last fire to start the next.",
            "I went and warmed my hands at somebody else's fire for a change."),
        new Line("Bells of summer!","a tray of blue flowers",
            "First day out, I got my streets mixed up. A funeral got my wedding flowers. They sent back a very nice letter.",
            "For the window seat. The woman who sits there went blind last winter. These have the strongest scent.",
            "I took a few to the old wall. There's a crack up there just wide enough for roots."),
        new Line("The last page is here!","a wrapped book",
            "My brother loved to guess the end. He'd get it wrong and write his own in the margin. That's what made me want to read.",
            "Page eight folds out into a map. Come here. Somebody's drawn a little boat in every puddle.",
            "I read a whole page without looking over my shoulder."),
        new Line("Clear the sill, please!","a travelling dovecote",
            "One of these pigeons came back to me with a button tied to her leg. Then two more. The tailor's son likes to keep in touch.",
            "There you are! She's been here before. She knows to go straight to the highest shelf.",
            "I called on the tailor's son. I knew he'd grown, because the buttons got bigger."),
        new Line("Light for the night desk!","a string of tiny lamps",
            "A night lamp ought to show the edge of a step without waking a baby. We've got three new babies on this route.",
            "One in the doorway. Two on the stairs. The last one goes by the cradle.",
            "I listened to the three houses. Everybody asleep at the same time. Imagine that."),
        new Line("Mind the warm crusts!","a basket of rolls",
            "My first loaf went as flat as a plate. My father cut a hole in it and wore it as a collar till I stopped crying.",
            "Here, try the end. I save it for the one who brings the bread. That's you today.",
            "I sat on the corner with a roll and found out which window smells of jam."),
        new Line("Mind the kite tails!","a folded kite",
            "You can fly one from a high window. I taught a girl with a broken leg. The look on her face when it cleared the roof!",
            "I can see the first one from here. We'll tie ribbons on this tail and say hello.",
            "I had time to fly one. First time I've looked up and seen a kite of my own."),
        new Line("Sweet ones from the south!","a net of oranges",
            "When we came north we lived over a stable. We hung peel from the rafters to sweeten the air. The horses loved it.",
            "Enough for all of us. Save the peel for me, please. We're making a cake for the stable boy.",
            "One of the old greys still knows the sound of a bag of oranges."),
        new Line("Red silk by the yard!","a basket of bobbins",
            "See the little line of red along my sleeve? Every year my daughters let it out a bit. I don't know which of us is growing.",
            "The short lengths are just right for cuffs. The little one's getting tall again.",
            "I let my girls measure my arms. Apparently I need new sleeves."),
        new Line("First catch! Cold as ice!","a creel of silver fish",
            "My uncle could name every fish in the harbour. I mean he gave them names. It made supper difficult.",
            "Quick, into the salt. I know a man who can do the whole job in the time it takes to sing a verse.",
            "I sat down to lunch and heard a little boy calling a fish Uncle Blue."),
        new Line("New floats for old!","a rope of cork floats",
            "My mother marked her net with a red float. When it broke loose I saw one little dot bob all the way to the open sea.",
            "There's a green one in here. That's the colour of our boat. My mother will be pleased.",
            "I went to the canal and counted all the red ones coming in."),
        new Line("Rain on the way!","a folded oilskin",
            "I cut the first of these out of an old fishing sail. All through the storm I could smell the smokehouse.",
            "I'll save the long one for the door. Last time it rained the ink ran right off the orders.",
            "It rained just long enough for me to watch everybody else put a coat on."),
        new Line("Shells like little moons!","a pouch of shell buttons",
            "I make the last one a little bigger. It helps my father do up his coat with cold hands. He thinks it's the fashion.",
            "The big one's for the neck. Put two in the spare tin. We always lose one on the way home.",
            "I took my father out on the steps. He counted three coats with a button like his."));
    private static Line story(Roundsman r){return CARDS.get(r.load().ordinal());}
    public static String shout(Roundsman f,double time){
        long pass=(long)floor((time+f.phase())/(f.period()*.5));
        return switch(floorMod(pass+f.id(),5)){
            case 0 -> "Give me a hand?";
            case 1 -> "Fresh from the yard!";
            case 2 -> "Mind the step!";
            default -> story(f).call;
        };
    }
    @Override public String key(){return "errand/"+actor.delivery().id();}
    @Override public Component place(){return Component.literal(actor.delivery().load().title+"   ·   A free hour");}
    @Override public void listen(ServerPlayer p,boolean first,boolean done){actor.listenAtWindow(p,first,done);}
    @Override public Page page(int n,VisitorBook history){return words(actor.delivery(),WalkersBook.EMPTY,n,false,false);}
    @Override public Page page(ServerPlayer p,int n,VisitorBook history){
        if(!WalkersBook.onStreet(p,actor))return new Page(Component.literal("Give me a moment to find my stop."),0);
        var book=WalkersBook.meet(p,actor,n);
        return words(actor.delivery(),book,n,actor.offDuty(),history.find(key())!=0);
    }
    private static String directions(Roundsman r){
        var a=r.nearest();
        return "Take "+story(r).item+" to "+GuildHand.assigned(a,1).name()+", the apprentice at "+a.name()+
            ". North bench. Crouch with an empty hand for directions.";
    }
    static Page words(Roundsman f,WalkersBook b,int n,boolean rest,boolean met){
        var a=f.nearest();
        var to=GuildHand.assigned(a,1);
        var card=story(f);
        boolean old=b.knows(f);
        int page=old?3:f==b.carrier()?2:1;
        if(n==1)return next(card.origin,page);
        if(n==3)return next("Cover one delivery and the carrier gets a break. Each new trade sends you home with supper for two. Every fourth puts something golden in the bag. You've helped "+b.trades()+" of 16 trades.",page);
        if(n==RETURN && b.carrier()==null)return next("I'll pass it along. You'll find us on the kerbs, if you ever want another go.",page);
        if((n==OFFER || n==5) && b.carrier()!=null)return next(directions(b.carrier()),page);
        if(n==6)return next(to.name()+" works the north bench at "+a.name()+". From my stop, go "+
            WalkersBook.way(to.post().lx()-f.post().lx(),to.post().lz()-f.post().lz())+". They collect letters from other branches.",page);
        if(n==7)return next(card.after,page);
        String hello=old?card.after:f==b.carrier()?directions(f):rest?"Somebody took the next delivery. I've got a whole hour to myself.":
            met?"There you are again. I'm on the run to "+a.name()+" today.":switch(f.dye()){
                case 0 -> "I can smell the kitchen at "+a.name()+" from here. I've got "+card.item+" for the apprentice.";
                case 1 -> "Will you look at the time? I promised "+to.name()+" I'd bring "+card.item+" round to "+a.name()+".";
                case 2 -> "Look out for "+to.name()+" if you're going past "+a.name()+". I owe them "+card.item+".";
                case 3 -> "Ever tried getting "+card.item+" up those steps? I do it twice a day for "+to.name()+".";
                case 4 -> "The apprentice at "+a.name()+" asked for "+card.item+". The usual order, just before I put my feet up.";
                case 5 -> "Do you know "+to.name()+"? They keep me on my toes. Today it's "+card.item+".";
                case 6 -> "That's my stop over there. I could do with a rest before I take "+card.item+" round to "+a.name()+".";
                default -> card.call+" I've kept "+card.item+" for "+to.name()+" at "+a.name()+".";
            };
        var choices=new ArrayList<FolkTalk.Choice>();
        if(b.carrier()!=null){
            choices.add(ask("Where was I going?",5));
            choices.add(ask("Pass my parcel back.",RETURN));
        }else if(!rest && !old)choices.add(ask("I'll take that for you.",OFFER));
        choices.add(ask("Tell me about your work.",1));
        choices.add(ask("The nearest workshop?",6));
        choices.add(ask("How can I help?",3));
        return new Page(Component.literal(hello),choices,page);
    }
    static Page receive(ServerPlayer p,OathholdCitizen actor,Page normal,int n){
        if(n==DROP){
            var sender=WalkersBook.handOver(p,actor);
            if(sender!=null)return next(story(sender).receiver,normal.remember());
        }
        if(n!=0 || !WalkersBook.read(p).due(actor.guildHand()))return normal;
        var menu=new ArrayList<>(normal.menu());
        menu.add(ask("Deliver the parcel.",DROP));
        return new Page(normal.words(),menu,normal.remember());
    }
}
