package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;
import static dev.wildercord.world.sites.oathhold.SoundingBook.*;

/** An individual memory, a neighbour to meet and a changing account of
 * what happened at the gate. Ask for help from either side of the pier. */
public record DiverVoice(OathholdCitizen actor) implements FolkTalk.Speaker {
    @Override public String key(){return "divers/"+actor.bellCrew().id();}
    @Override public Component place(){
        var f=actor.bellCrew();
        return Component.literal((f.rescue()?"Kingfisher House":f.side()<0?"Glass House":"Chain House")+"   ·   "+f.task().title);
    }
    @Override public void listen(ServerPlayer p,boolean first,boolean done){actor.listenAtWindow(p,first,done);}
    @Override public Page page(int route,VisitorBook book){return words(actor.bellCrew(),0,route);}
    @Override public Page page(ServerPlayer p,int route,VisitorBook book){
        if(actor.bellCrew().rescue()){
            if(route==2)Lifeline.guide(p);
            return words(actor.bellCrew(),Lifeline.record(p),route);
        }
        if(route==2)guide(p);
        return words(actor.bellCrew(),log(p),route);
    }
    private static final String[] FRIENDS={
        "Linn takes the first watch from me. Look for the girl leaning over the steps, trying to count the white spots on the ray.",
        "My aunt Nell left her log up in the north gate. She spends her mornings in the glass tower now.",
        "Linn tried to give her cake again. I took the raisins out for her this time. The ray still wants fish.",
        "Dara's at the far end. Her eyes are fine. It's her idea of a joke.",
        "Mei keeps one of the best lenses in her pocket. She wants to fit it into a pair of glasses for Father.",
        "Ask Suri above the kitchen for a chart. Put my lens to it and you can count the windows in the palace.",
        "My sister Rin sews sailcloth round the edge of the map. When I have to I can wrap it round me and swim.",
        "When Colm goes down in the south bell, I send his breakfast over with Sella. I give her a second spoon.",
        "That's my sister Ansa in the blue room. She taught me to sew paper without tearing it.",
        "Sil is the one who signs the ray's name. She uses the tip of a feather dipped in milk.",
        "Linn will tell you she isn't cold. I've got a whole cupboard full of blankets for when she says that.",
        "Tovi swears he can see my village from the glass house. It's on the other side of the island.",
        "Nils won't put his boots in the same place twice. He came out of the water one day and both of them had gone.",
        "Eda puts her hand out like this when she takes the light. Just like her father at the end of a crossing.",
        "Linn is my sister's girl. I knew the lamp she was carrying before I knew her face.",
        "Go and ask Colm how the song ends. He taught me the first bit and now I can't get through a shift without it.",
        "Hilma gives the ray a share. I take her to the clerk's window myself. All the way round by water.",
        "That's my sister at the wheel. Don't tell her I can read the labels on the tins from here.",
        "Find Yon on the other bank. He keeps asking the gulls to come down and sing for him.",
        "Look for Sella outside the kitchen. If you tell her I sang the high part she'll say you were too deep to hear properly.",
        "Tali thinks the little ones will bring us treasure. If she finds my ring I will buy her dinner for a year.",
        "The boy is Pip. He's upstairs. I made him a little hammer he'll have to grow into.",
        "Don't tell Venn, but I carved the first thing I ever saw through his window. My ship coming back.",
        "Tomas works on the outer landing. Don't let him lend you a tool. He likes to come along to see how you use it.",
        "Cail had to sign a receipt for each coin. Sella kept him awake by reading the names out to him.",
        "Luz can get through a whole meal with a needle in one hand. I know because I have to fish it out of the cloth.",
        "Ask Bryn for a dumpling. Look under the little blue bowl. It's all right. That's where he keeps mine.",
        "Listen for Colm at the steps. I know when it's him, even under the water. He always starts a little too high.",
        "Go look for Wes by the furnace. My father keeps the first link he made on a string inside his shirt.",
        "Uncle Pio does the eggs at the glassworks. He used to feed me out of a cup when the tide was high.",
        "Orrick gave me that shell. Said he was looking for a much smaller ring with a little bit of gold on it.",
        "Cail stands between the great beams of the crane. All these years and I haven't told him how long it took.",
        "Toll kept the brake open. They took a week of his pay. I leave a little on his step when I have it.",
        "Tali caught one of the fish in a cup once. It jumped straight out and into her pocket.",
        "Nadja knows where to find the ray. Follow the fish in her wake. They think she's one of them.",
        "Lin puts a boat on every link. Look closely at that mark. There's a tiny little person on the deck.",
        "Otti came in wrapped up in a flour sack once. Left a perfect print on the wood.",
        "Ask Wren about the hat. It was yellow at the start of the day.",
        "Pen still asks me for one every winter. He has a very large dog.",
        "Moss took me out to show me what a hand looks like at a hundred yards. It's very small.",
        "Bram used to mend chimneys. Look at his boots. The soot never came out.",
        "Find Rue upstairs. She wrote the new rules that morning.",
        "Dell found me under a jetty. I came out still holding the end of the rope.",
        "Pax looks after the big blue feathers. Wait until you hear him do the little ones.",
        "Nell at the glass house kept the page. Ask her about the name at the end.",
        "Jes made me a pair of lead shoes. I was back on the bottom before I finished putting them on.",
        "I take a shift with Rue. Her hand is very neat until the building starts to move.",
        "Benji brought me his own cup. On it he's drawn a tiny picture of the kettle.",
        "Ask Kes at the diving steps. Her daughter kept her whole coat in the end.",
        "Look for his brother Tomas by the red crane. He'll show you the saw.",
        "Old Pen keeps the kitchen. Don't bring up the hat until he's put the soup down.",
        "Issa taught me the call. Easy enough if you hold your nose.",
        "Ask Tam about the red wool. She can thread a needle on a moving boat.",
        "Try the end pier with Wren. She knows all the little places the tide runs backwards."
    };

    private static Page rescue(BellCrew f,int n,int route){
        boolean ready=Lifeline.qualified(n);
        if(route==3)return next(FRIENDS[f.id()-1],1);
        if(route==2)return next(ready?
            "Cast into open water. Crouch and reel. Everybody swimming close to your float can breathe for a while. Try it on yourself. Give the cord ninety seconds to dry.":
            "Borrow a rod at the orange tile near the middle pier. Stand on a gold stripe and cast into the floating belt out west. When it shines, reel it in. One at each pier.",1);
        if(route==1){
            String then=ready?"Linn gave the line away. We thought she was trying to be brave. She says she just wanted him to take the other end.":
                "One crew member always stands on the roof. A child made it through the gate once under the guard's nose. We want to see the next one in time.";
            return new Page(Component.literal(then),1,ask(ready?"Can I do that?":"How do I try?",2),
                ask("Who was there?",3),ask("Something else.",0));
        }
        return new Page(Component.literal(f.story()),1,ask("Who else works here?",3),
            ask("The red sleeve?",1),ask(ready?"Share air?":"Teach me the line.",2));
    }
    static Page words(BellCrew f,int n,int route){
        if(f.rescue())return rescue(f,n,route);
        int s=f.side();
        boolean north=s<0,paid=settled(n,s),both=free(n);
        if(route==1){
            String word=paid?answer(s):north?
                "Nell wrote down the colours in the north tower. Her page went missing. There's a little ink left on the bottom of the harbour.":
                "They said the sea snapped our chain. Cail lost three links that morning. Bring them home and he'll tell you the rest.";
            return new Page(Component.literal(word),1,ask(both?"Where can the ray take me?":"Where do I go?",2),
                ask("Who else knows?",3),ask("Something else.",0));
        }
        if(route==2){
            if(both)return next("Ask for a wreck, ruins or a monument. She'll swim ahead of you in open water. Try /adventurer dive wreck. Ask for /adventurer dive clear when you're done.",1);
            if(paid)return next(north?"Cross the long pier to the red crane. Cail works there.":"Cross the long pier to the glass tower. Ask for Nell.",1);
            if(count(n,s)==3)return next("That's all three. Take them to either bell on this shore. Touch the tile under the bell again.",1);
            return next("Empty hand on the "+(north?"blue":"red")+" tile beneath a bell on our lower steps. Follow the lamps under the water. Put a hand on each pearl. /adventurer dive for directions.",1);
        }
        if(route==3)return next(FRIENDS[f.id()-1],1);
        return new Page(Component.literal(f.story()),1,ask("Who should I meet?",3),
            ask(paid?"What happened?":north?"The missing page?":"Who broke the chain?",1),
            ask(both?"Can I call the ray?":count(n,s)==3?"Where do I take these?":"Show me the way.",2));
    }
}
