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
import static dev.wildercord.world.sites.oathhold.TwinWindows.*;

/** Neither sister knows the whole route. Their neighbours know what
 * happened between the windows. A visitor can come back with news. */
public record CraneVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    private static final int STORY=1,LETTER=2,HELP=3,MORE=4;
    record Voice(String call,String intro,String ask,String why,String later){}
    static Voice voice(LanternFamily f){
        return switch(f.role()){
            case FOLD -> new Voice("Bryn, can you see me?","Hold this corner. If I let go now we'll be fishing a week's work out of the canal.",
                "Why only one wing?",
                "When I left for school Bryn tore our best bird in half. Horrible row. That winter she put her half in the window with a light behind it. Four miles away, I could see my way home.",
                "I keep thinking of that first night. There were fifty lights along the towpath by the time I got home. I only had one sister.");
            case WIRE -> new Voice("Ease that hoop a finger.","Mind the coil. It knows exactly how far your eye is from my elbow.",
                "Did you make the frame?",
                "Willa came looking for a circle big enough to step through. I bent the rim off my wedding cart. Had to go to the church on foot. Still married.",
                "We have a wheel again. My husband hung it over the bed and wrote our anniversary round the rim.");
            case INK -> new Voice("Mind the wet names!","If you want a name on a wing, say it to me once. Slowly.",
                "You write by ear?",
                "I was the one who wrote Bryn as Brim. She kept the lamp. Now every winter I get a little hat with a paper bird sewn to it.",
                "Willa says the next one has ear flaps. I think they're taking measurements while I sleep.");
            case PULP -> new Voice("One more dip, Fel.","See the little green threads? That's the meadow by the east lock.",
                "You put grass in it?",
                "The old boatman used to bring his own grass. Said if he ever got lost at sea he wanted his girl to be able to send the bank out after him.",
                "His daughter sent a sack of reeds. His new boat's called the Meadow.");
            case PASTE -> new Voice("Who took my spoon?","Don't lick that. I've got two pots of rice. One sticks to your ribs and one holds a crane together.",
                "How do you tell?",
                "I used to taste them. We lost the blue bird that way. Now I leave a sprig of fennel in the good one. Someone's pinched it.",
                "Found the fennel in the beak. Turns out the little ones had been feeding it.");
            case FAN -> new Voice("A little wind, please!","Can I paint your hand? Just the palm. I've run out of leaves.",
                "What are they for?",
                "The school sent a fan with the handprint of every person at supper. I found my son's right away. He'd drawn a little face on the thumb.",
                "I sent mine back. Two faces, telling his off for eating ink.");
            case DAUB -> new Voice("Enough room for one more!","I can fit your whole family along the spar if nobody insists on a title.",
                "Who insisted?",
                "The iron captain. Thirteen honours, a manor and three rivers. His mother came by while it was drying. Made me paint over the lot with 'Bun'.",
                "He came back last night and asked for the little ears she used to draw above the B.");
            case WASH -> new Voice("Clear water coming!","I take the ink off the practice sheets. One more wash and they'll go through my fingers.",
                "Find anything good?",
                "Six drafts of the same apology, each a little shorter. The last one said 'Can I come over?' I left it on the line, facing east.",
                "There was a reply this morning. Somebody pinned a house key to the line.");
            case WICK -> new Voice("Yes! Both windows!","There used to be one light here. Now I have to climb up on a stool to count them.",
                "Do you have the other wing?",
                "I do. Willa says I tore it. She was the one who said we could make two birds. I just got there first. Bring the folds from her court. We'll try both lamps together.",
                "She gave me the other half this morning. I've sewn it on backwards. I want to be able to read the names when it flies away.");
            case FLAME -> new Voice("Keep the flue open!","Look through this bit of glass. That little house with the green door? That's where I was born.",
                "Across the canal?",
                "Under it. They moved the door before they dug the cut. My brother fitted it to our new place. Same height marks and everything.",
                "I've made a green lamp for the doorstep. If you come up the towpath you'll see it before you see the house.");
            case OIL -> new Voice("Three spoons to a lamp.","It's walnut oil. That's why every squirrel in the ward follows me about.",
                "Even up the bell stairs?",
                "One got into my pack at the gate and went all the way to the abbey. Set up in the organ. Only came out for the low notes.",
                "The organist sends me an empty jar every week. It's got two tiny tooth marks on the lid.");
            case SHADE -> new Voice("Let the corners breathe.","I've cut a little door in every shade. Different door for every street.",
                "Does this one open?",
                "Try the nail. See? There's a kitchen table inside. Two bowls, a great big pie and a chair facing the window. That's where I sit when I'm waiting for my boy.",
                "There's a third bowl today. He brought somebody home.");
            case RIB -> new Voice("Two clean lengths here!","Listen when you split the cane. If it whistles, keep that one for me.",
                "Making a flute?",
                "A whistle in the bird's tail. My wife can tell our cranes by the tune even when the fog's right up to the sill.",
                "She whistled back last night. The whole court looked up.");
            case MATCH -> new Voice("Cupped hands, please.","You know the trick to lighting a lamp in a headwind? Get somebody else to stand in front of you.",
                "That's the trick?",
                "That's how I met Walt. He stood there in the rain for an hour. I had a working lantern in five minutes. We wanted to finish the story.",
                "We still haven't finished it. Every time it rains he invents another chapter.");
            case MOTH -> new Voice("Leave the low one dark.","Mind the last hook. Somebody's asleep in the shade.",
                "A moth?",
                "A whole row of them. They hatched in my winter scarf. Now they all go into the same lamp to sleep. I turned the wick out for them.",
                "One made it all the way to the school. Came back with blue chalk on its feet.");
            case ASH -> new Voice("Look out below!","What looks like a bird, weighs as much as a cartwheel and is full of soot?",
                "Your chimney brush?",
                "Me. I got a little close when the first bird took off. Went clean over the east fountain. Bryn caught my boot. Still got it, actually.",
                "I got my boot back. It had a tiny paper pilot in it.");
        };
    }
    public static String call(LanternFamily f){return voice(f).call;}
    static String key(LanternFamily f){return "two_windows/"+f.id();}
    @Override public String key(){return key(actor.artisan());}
    @Override public Component place(){return Component.literal("Two Windows   ·   "+actor.artisan().role().office);}
    @Override public void listen(ServerPlayer p,boolean start,boolean done){actor.listenAtWindow(p,start,done);}
    @Override public Page page(int n,VisitorBook book){return words(actor.artisan(),n,book,0,null);}
    @Override public Page page(ServerPlayer p,int n,VisitorBook book){
        var f=actor.artisan();
        if(n==STORY && f.head() && p.distanceToSqr(actor)<42.25)
            return next(story(p,f,voice(f).why),book.find(key(f))==0?1:0);
        var page=words(f,n,book,score(p),selected(p));
        if(f.head() && lit(score(p))){
            var box=LampLetters.of(p);
            if(n>=LampLetters.FIRST)return box.turn(n);
            if(n==0 && !box.letters().isEmpty()){
                var options=new ArrayList<>(page.menu());
                options.addFirst(ask("Did a light come back?",LampLetters.FIRST));
                return new Page(page.words(),List.copyOf(options),0);
            }
        }
        return page;
    }
    static Page words(LanternFamily f,int n,VisitorBook book,int flags,CourtRoll.Host to){
        var q=voice(f);
        boolean met=book.find(key(f))>0;
        if(n==STORY)return next(q.why,met?0:1);
        if(n==HELP)return next(hint(flags),0);
        if(n==MORE && met && lit(flags))return next(q.later,book.find(key(f))<2?2:0);
        if(n==LETTER && lit(flags))return next(to==null?
            "Go to school. Talk to a disciple at eight affinity and you can send them a light. Then we'll fly you to their door.":
            "The address is "+address(to)+". "+(heard(flags,to.school())?"Your friend's lamp is burning here. ":"")+
            "Touch the west stone to change names. Crouch there to change colours. Crouch at the east stone to fly.",0);
        var options=new ArrayList<FolkTalk.Choice>();
        if(met && lit(flags))options.add(ask("What happened next?",MORE));
        options.add(ask(met?"Tell me again.":q.ask,STORY));
        options.add(ask("What do I do?",HELP));
        if(lit(flags))options.add(ask("Who can I visit?",LETTER));
        return new Page(Component.literal(q.intro),List.copyOf(options),0);
    }
}
