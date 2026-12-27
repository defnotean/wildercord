package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk.Page;
import net.minecraft.network.chat.Component;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;

/** The players on the west steps wait for a sailor to tell them which
 * ending to play. A visitor can see both the change and its cause. */
record StageStory(String intro,String memory,String open,String first,String second) {
    String line(int ending){return ending==0?open:ending==1?first:second;}
    static StageStory tale(int i){
        return switch(i){
            case 0->new StageStory(
                "Watch this roof. It takes a sharp knife and three turns of the handle to get all the hens out.",
                "Ansa took us out first. When she turned round to fetch the hens I thought she was going back for the house.",
                "Someone on the roof is knocking. The latch is on the wrong side.",
                "Three hens on top of a pie. If anybody wants the middle one they'll have to catch her first.",
                "Ten years in borrowed slippers and the admiral's boots come sailing back to his door.");
            case 1->new StageStory(
                "The glass is real. I blew it in three goes. My wife was the last child on the islands to spot that little yellow lamp.",
                "I held the ladder at the inn. She waved from so far away I was quite sure she was a star.",
                "The islanders want to see the glass from home. The inn wants its light back.",
                "Up to the very top of the inn. The keeper raises the lamp and waits for an answer.",
                "Off to the islands with the lamp. A hundred paper stars come tumbling out of the chimney.");
            case 2->new StageStory(
                "I’ve got to paint half the city on this one scrap of linen. Will you have a look at the grain?",
                "That high window is mine. I hung a white sheet out for the boats. The family next door sent out their best tablecloth.",
                "The cartographer has enough red thread for one last mark.",
                "Follow the red stitch as the water climbs. That last high bend goes right across the shutters.",
                "The little yellow curtains are drawn back. There’s a place to get in off the water.");
            case 3->new StageStory(
                "I was the girl on the steps with a spoon. Hear how this bit of tin rattles? It still has my first dent in it.",
                "My brother poked his eye through the hole in the door. The whole crew saw him blink at once. I had to hit the door again.",
                "A bell missing from a ship. A spoon missing from a kitchen. Somebody has to answer.",
                "Twice for the crew and once for her brother. The girl on the steps has learnt the bell.",
                "Two knocks and a rattle. Every window in the city opens when the dented pan answers.");
            case 4->new StageStory(
                "Those two lamps used to trick our whole class. I made the little one out of a button. Will you try the glass?",
                "Pip covered the lens and a light went out in the water. For a moment I was convinced he’d swallowed the moon.",
                "The pupils have gone up to count stars and found two lights under the tower.",
                "A bowl of water for the small ones. When they tap the rim the lower moon starts to wobble.",
                "The telescope swings east. Someone in the keeper’s house has put a star in the glass.");
            case 5->new StageStory(
                "That lad with the key between his teeth is me. Mind you don’t turn the model over. I never learned to swim backwards.",
                "It was a very ordinary front door. My sister had painted a little gold star where the latch was so I could find it in the dark.",
                "A swimmer comes alongside with a brass key. The crew lift him in by the collar.",
                "His sister turns the key and opens the front door. Even the old cat’s come back.",
                "Lift that brick. Two more people have a dry bed tonight. Someone has left two loaves.");
            default->throw new IllegalArgumentException("No stage "+i);
        };
    }

    static Page page(CrewSeat r,int ink,int n,boolean met){
        int i=r.boat(),act=ClockworkHouse.ending(ink,i);
        var q=tale(i);
        if(n==1)return next(q.memory,1);
        if(n==2)return next("Touch the gold at the front to turn the handle. "+q.line(act),1);
        if(n==3 && act==0)return next("Ask "+CrewSeat.get(i+1).name()+" at the Gilded Lantern for an order. Bring it to "+
            CrewSeat.get(i+7).name()+" in the rose garden. I need to hear how it ends. /adventurer supper boats",1);
        if(n==12 && act!=0)return next("I made two. Keep this little "+r.ship()+" with you. Serve all six and the crew can bring you air once a day. /adventurer supper boats stow",1);
        return new Page(Component.literal(met && act!=0?q.line(act):q.intro),1,
            act!=0?ask("May I sail the little "+r.ship()+"?",12):ask("Where's the rest of the play?",3),
            ask("You were there?",1),ask("How does it work?",2));
    }
}
