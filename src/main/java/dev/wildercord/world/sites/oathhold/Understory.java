package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;

/** Six first-hand accounts of each picture. The aftermath changes
 * for the person who brought back the missing movement. */
public record Understory(OathholdCitizen actor) implements FolkTalk.Speaker {
    private static final int TALK=1,WHERE=2,ACCEPT=3,BIND=4,CALL=5,FIRE=6;
    private static final String[] FIRST={
        "Water took the last three pages of my father's stag. Can you see the little hitch when he tries to turn?",
        "If you see Nora with a dark smudge on her chin, tell her I owe her a mirror.",
        "In the woods I look for one ear. Try to see the whole stag and you'll keep finding trees.",
        "Do you ever put your foot down the wrong way just to make the snow squeak?",
        "I cut everything backwards. Takes me a minute to read the signs on the road home.",
        "Here. Hold this up to the light. Which side of the leaf would you put on a stag's neck?",
        "My mother called this hare Willow. Any strip of bark will do for the ears, she said.",
        "White paint catches every speck of soot. Even the ones you bring in on your eyelashes.",
        "Most of the work is standing still. I get through a lot of socks.",
        "Small feet, big feet, small feet. See where she turned?",
        "See that neat, straight line across the snow? That's me slipping with the knife.",
        "I keep the berries for the snow in a blue jar. Please don't eat them.",
        "You can pick the print up. Press right on the tips. They won't hurt.",
        "I was going to paint kings. I suppose there’s still time.",
        "I've got a small lodger in the feed sack. He's eaten the label.",
        "Every time that fellow over there curls up, I have to count the legs again.",
        "Lift your hand a little. The shadow makes him look twice as big.",
        "The trouble with painting autumn is it lasts about three good afternoons.",
        "I used to leave the lamp on for my brother. One evening something else came to the window.",
        "Can you hear the paper? A living one wouldn't make that sound.",
        "Do you know how little a wing weighs? Less than what's left on my brush.",
        "For once I got assigned to a watch I was happy to stay up for.",
        "A moth's wing has a seam all the way round it. Just like the cuff of your coat.",
        "I've got a good purple here. Put your hand round the jar and tell me what you see.",
        "When I was little I thought a fox could light a stove. My aunt let me try it with the picture.",
        "Count the teeth in that grin. I can get eleven in on a good day.",
        "A singed cuff is an honour at this end of the road.",
        "That little red dune moves a few steps every year. I keep my tent just ahead of it.",
        "It takes both of us to print the tail. One to pull, one to keep it out of the ink.",
        "I mix my reds in a chipped bowl. It makes just the right whistle in the wind.",
        "I've been waiting ten years to see that little garden walk again.",
        "The blue orchid is mine. The mushrooms were there before I arrived.",
        "The trick is keeping your voice steady when his head comes out.",
        "I went to look for a hill. The map said it was right here.",
        "There are thirty little scales on that foot. I know because I've replaced them all.",
        "Would you call that green or gold? Rani and I have a pie riding on it."
    };
    private static final String[] THEN={
        "Father used to turn the pages for the children in the snowed-in wards. They all bowed back. I remember the room going quiet.",
        "I trained as a sign painter. Nora gave me a pot of green and asked for the colour you see when you close your eyes after lightning.",
        "I sat still so long waiting for a stag that a little mouse climbed into my shoe. We've both got a story now.",
        "I went ahead of the wagon. A stag held the path till the last of us got over the ice. None of us heard it go.",
        "I learnt my letters copying the printer's cuts. My sister still has to hold my first letter up to a window.",
        "Father dried pine needles in a book. After he went I found a little map of every tree he liked.",
        "Mother drew a hare in the corner of each letter. Stack them and flick the edges. She runs all the way from the pass to the sea.",
        "My sister sends clean paper from the abbey. I cut the dirty edges off my prints and send her little flags for her cakes.",
        "We carried a hare home in my scarf once. By the time we unwrapped it there were three more.",
        "I lost Willow at the river. Took all morning to work out she'd hopped straight back in her own tracks.",
        "Jun wanted me to start over. Then Fawn said the line looked like the first crack in the river. We kept it.",
        "I put a drop of berry juice in the shadows. Stand back a little and the snow starts to look cold.",
        "An old man came back every week to see him get up. He'd been learning to walk again too. Then the water got in.",
        "Edda paid me with two pears for the first one. The second time I brought six and she ate both of hers on the spot.",
        "I made him his own bed. Still finds his way into my pack every morning before we leave.",
        "On my first round I brought back a prickly chestnut. Hattie made it a pair of legs and put it on my pillow.",
        "I used to mend combs. The quills are familiar. I had to ask Chen where the ears went.",
        "When my little boy went off to the forge I pressed him six leaves. He sent a copper one back.",
        "By the time he came home the sill was covered in little blue wings. He came in through the kitchen to leave them be.",
        "I use both sides of the paper. One side for the blue, one for the pink. You only see the whole thing by lamplight.",
        "My gran made a net so fine the wind would lift it. We let them fly and used it to keep the flies off the jam.",
        "I know which neighbours can't sleep. When the lamp comes on I tilt the mirror up and give them a show.",
        "I used a thread from my best coat for the first pair of wings. It was a good coat. It's a much better moth.",
        "Crushed petals go dull in daylight. At night the colour comes back. I'd stay here all summer if I could.",
        "Aunt Sal had a little red fox made of tin. She'd sit it on the stove every night and wait for me to notice it was warm.",
        "I tried twelve. Zora said it looked like her uncle after a wedding. I scraped the last one out.",
        "Out past the dunes a fox took the fish and left me a little round stone. It still lives in the hem of this sleeve.",
        "A traveller came to me with an old map. My red dune was on the other side of the river. I hope to see it get there.",
        "I promised Liu the tail would be dry before the gate shut. We had to sleep under the press together.",
        "I used to run the whole way home to tell my family about the sunset. Now I bring a little of it back in a pot.",
        "My daughter brought me the first drawing. I told her tortoises don't have gardens. Then she took me to the marsh.",
        "We painted a new leaf each year on the day Bay's daughter came to visit. She's taller than he is now.",
        "I once waited so long I fell asleep on the shell. I woke up on the other bank. My boots were still here.",
        "There was a patch of bright blue flowers in the distance. Three days later the hill had caught up with me.",
        "The first set wore out in a summer. The little ones kept asking to see him take one more step.",
        "We once spent a whole afternoon arguing about a single leaf. By supper it had turned brown. We split the pie."
    };
    private static final String[] BACK={
        "There. The antlers come forward first. Father used to let me turn that page. I think you should have the next turn.",
        "All the way across in three bounds. I'm sending this one to Mother. I'll put you in the corner so she knows who helped.",
        "He can uncurl now. I think I'll take this up to the infirmary. There's a fellow I want to show.",
        "Watch the second wing catch the light. Finn's neighbours are in for a very late night.",
        "Right over the dunes! I'll have to get my aunt to make one more tin fox. This time with a hinge in the middle.",
        "All that way for one step. Come stand over here where you can see the flowers nod when the foot comes down."
    };
    private static final String[] CHORUS={
        "Is he watching?","Three more leaves!","Don't blink.","On the way!",
        "Ready, Aziz?","One more pass!","Let her land.","Follow the tracks.",
        "Is he up?","Count them!","Just the nose.","Four feet!",
        "Mind the flame!","Turn the mirror!","Wick's down.","Look upstairs!",
        "How's my sleeve?","A little redder?","Still smoking.","Try the sunset.",
        "Any sign?","Which way?","A blue petal!","Down to the river."
    };
    public static String call(FieldHand f){return f.partner()<0?"":CHORUS[4*f.camp().slot()+f.job().ordinal()];}
    @Override public String key(){return "prints/"+actor.fieldHand().id();}
    @Override public Component place(){
        var f=actor.fieldHand();
        return Component.literal(f.camp().house+"   ·   "+f.job().title);
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean done){actor.listenAtWindow(p,first,done);}
    @Override public Page page(int n,VisitorBook b){return scene(actor.fieldHand(),n,CampBook.NEW);}
    @Override public Page page(ServerPlayer p,int n,VisitorBook b){
        var f=actor.fieldHand();
        if(n==ACCEPT && SixPrints.take(p,actor))
            return next("Six pictures in here. Crouch and watch their living cousins outside the walls. Bring the movements back to each naturalist.",1);
        if(n==BIND && SixPrints.bind(p,actor))return next(BACK[f.camp().slot()],3);
        if(n==CALL && SixPrints.favourite(p,actor))
            return next("There. The "+f.camp().kind.toLowerCase(java.util.Locale.ROOT)+" will lead at your next fire. It brings "+f.camp().gift+".",3);
        return scene(f,n,SixPrints.read(p));
    }
    static Page scene(FieldHand f,int n,CampBook b){
        var c=f.camp();
        if(n==TALK)return next(THEN[f.id()-1],1);
        if(n==WHERE)return next("Crouch and keep the animal in sight. "+c.study(),1);
        if(n==FIRE)return next("Touch a lit campfire with an empty hand while crouching. You and nearby friends can eat again after five minutes.",1);
        var choices=new ArrayList<FolkTalk.Choice>();
        choices.add(ask("Tell me the rest.",TALK));
        choices.add(ask("How do I find one?",WHERE));
        var page=b.get(c);
        boolean keeper=f.job()==FieldHand.Job.KEEPER;
        String words=FIRST[f.id()-1];
        if(!b.started())choices.add(ask("Can I take a sketchbook?",ACCEPT));
        else if(b.done(c)){
            choices.add(ask("Lead at my next campfire.",CALL));
            choices.add(ask("How do we make camp?",FIRE));
            if(keeper && page!=null)words=b.dinner()>0 && b.choice()==c?
                "Did the others come to your fire? I keep thinking of the spot you found in the "+page.place()+".":BACK[c.slot()];
        }else if(page!=null){
            if(keeper){
                words="You caught it moving in the "+page.place()+". Can I have a closer look?";
                choices.add(ask("Put the movement in the book.",BIND));
            }else words="Take it to "+FieldHand.guide(c).name()+". Look beside the map table at the foot of the big picture.";
        }
        return new Page(Component.literal(words),choices,b.done(c)?3:page!=null?2:b.started()?1:0);
    }
}
