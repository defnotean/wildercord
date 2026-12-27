package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.VisitorBook;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;

/** The front row knows the family. From the higher benches the
 * visitor can find a particular competitor or ask how to help. */
public record TerraceVoice(OathholdCitizen person) implements FolkTalk.Speaker {
    private static final String[][] WORDS={
        { // Lin Sparrow
            "I kept the scrap with the eyelet. If you look through the hole, she's still small enough to carry under one arm.",
            "When we hauled her up she was wrapped in half the market roof. Red canvas. Even now I count the heads on my boat twice.",
            "I've been through the flood rolls four times. One name I still can't find is the woman who let go of the awning so the little one could float.",
            "See the little eye on her cuff? Last bit of the old market brass. I offered her a ruby for it. She laughed so hard she dropped her tea.",
            "The new market roof has a hook low down on every post. I made sure a child could get the awning down in a hurry.",
            "My first knife went straight through that sailcloth. Now she's put a dozen layers on her wrist. I'd like my knife back to try again."
        },
        { // Ho Vane
            "Nobody in the loft will race her now. The last one to try is still winding rope around a sprained thumb.",
            "A boy asked for two twists of barley rope this morning. Meant bread, it turns out. This lot have me dreaming I'm still in the sail loft.",
            "I offered her a place in my coach. She ran beside us instead. Every time the horses slowed she knocked on the glass.",
            "If you're here about a sore thumb, join the queue. There's one more fool up there who thinks he can beat her across the loft.",
            "Ever try fitting a coat on somebody who won't stand still? Three chalk marks on the floor. I measure her on the way past.",
            "We used to wait at the canal for her to come over the bridge. One day she came down the rigging behind us and stole my hat."
        },
        { // Gu Nine
            "Listen when he lifts his boot. I soldered a little nine into the heel. Took me all night to get the two of them level.",
            "First time he lifted that foot he put it right through our dining table. We eat off two little tables now.",
            "I've got his old boots in the bottom of my boat. They keep the bait bucket in place when I take a swell on the beam.",
            "His brother took nine sums to get the bill right. I was ready to give him a lesson until he showed me the two extra heels on the back.",
            "You can't ask me for small change just now. His brother bought up every brass coin I had for a pattern.",
            "Out of luck today. The lad with the whistle has worn a hole in this bench drumming his boots. I'm on my third plug."
        },
        { // Su Pearl
            "I taught her to skate. One winter I took my eyes off her for the length of a sneeze. She was on the far bank.",
            "I swept the pond at first light. Just one line from bank to bank. She'd done the return trip in her own tracks.",
            "Poor Halden. He's been balancing a cup on his head to get a smile out of her. I'm down to my last saucer.",
            "Somebody put a carpet on the approach so I wouldn't slip. She folded it up, thanked me for the blanket and went skating.",
            "She asked if I could rub the smell of river ice into a pair of gloves. Closest I could come was crushed mint.",
            "I keep a strip of white ribbon in my pocket. She'll need it to tie back her hair when she stops trying to scare Halden."
        },
        { // Ji Bell
            "She still comes over every morning with wax for the tower rope. I never told her who cut it on the night of the flood.",
            "Blue thread on my left cuff and red on my right. I made a shirt each for the two girls who rang the flood bell. They swapped sleeves.",
            "I'm the girl who took the rope. I can still pick out her knock on the door through two walls and a thunderstorm.",
            "Every boat in our row carries a little bell now. If you can't see the landing you can still hear the boat in front.",
            "I wrote the official account. The two girls insist on giving each other the credit. I've had to leave a blank for both names.",
            "A bell with a crack in it always sounds a little sad. I filled this one with silver. Listen for the second note."
        },
        { // Wu Pip
            "We had to put a cushion under the pear branch. A kitchen chair holds up one end and my best broom holds up the other.",
            "The branch leaned so far into the street that I had to make a hinge for the fence. People walk through the orchard now.",
            "I'll sweep this block again tomorrow. Those pear pips in the cracks have just started to sprout.",
            "I used the last six pears for a pie. He cut it into sixteen slices and took one to every corner herself.",
            "My gardener offered a purse for a cutting. Her father gave him three for free and made him dig his own holes.",
            "I tested the water under the kitchen. Salt as tears on one side of the wall, sweet on the other. Roots know which way to go."
        },
        { // Qin Quiet
            "My sister bought the blue lining out of our curtain money. Try telling visitors the window was meant to be bare from the waist down.",
            "He wanted a dye that disappears in daylight. A week of work. In the end we used the back of a very shiny blue.",
            "That sleeve has a false seam. Every time he brings it in for mending I have to ask him which rip to leave.",
            "The man down there with the notebook asked to borrow my pencil. Six pages of shoulders and he still hasn't drawn the hand.",
            "The blue makes sense if you've watched a shoal turn. By the time you see the flash every fish has already gone.",
            "Page one of my notes says 'Watch the right wrist.' Page two says 'His right, you idiot.'"
        },
        { // Xue Lantern
            "When you see her lantern go round, look for the answer. There are two lights now. The little one's got herself a friend.",
            "I hung the lamps outside both windows. We had to move one a hand higher when the little girl grew.",
            "Her first lamp weighed more than her sword. I hammered the ribs thin enough to bend around a finger.",
            "Hard to sweep the little circles of wax off the flags. I've started laying a scrap of paper down before she lights up.",
            "A low circle means supper. Two low circles means bring a friend. I'm hoping for two. There's a plum bun with my name on it.",
            "We used to pay a boy to run messages between the houses. Now he sits on the sill and learns the signs."
        },
        { // Yu Second
            "Ask her to lend you a pen. Your entire life will pass before your eyes while you wait for her to put it down.",
            "We paid a clerk to tell us where the harbour money went. All she did was leave a chair empty and wait. By noon three men had brought it back.",
            "There's a tiny pinch of starch in her ink. That's why you can still read the debts on the pages we fished out of the harbour.",
            "I always put an extra pocket inside her cuff. You can hear the pen nibs tapping each other when she salutes.",
            "Once I sat opposite her for a whole hour. We had a lovely talk. Thinking back, she only said good morning.",
            "She copied our debts onto the back of a fish bill. Then she turned it over and showed me how much the harbour owed us."
        },
        { // Ran Fox
            "My son cut a dozen patches from the leather cover of my last atlas. I can only hope the boy wins before we reach the maps.",
            "Ran left me a silver ring as a deposit on his next patch. It's bent flat on one side. He really does land on his hands.",
            "See that notch in the rail? I built the boat his teacher learnt on. A tall person has to eat their lunch sideways.",
            "I tried beating out a pair of iron knees for him. They worked a treat until he tried to stand up.",
            "He wears holes clean through the trousers. All I get in the dustpan is a few stray red threads and the odd copper button.",
            "One knee on the floor and one hand behind your back. Exactly how I get the last loaf out of our oven."
        },
        { // Hai Minnow
            "My name is third from the end on his oar. When he took my weight, his hands were just as cold as mine.",
            "His oar was wedged in the bakery window when the water went down. I tried to dry it out in the oven. That's my scorch mark.",
            "The council wanted the oar for the hall. The six of us had a vote on the matter. I'm glad he kept it.",
            "Cold like that makes a hand turn rigid. We had to soak his in a basin before he could let go of the wood.",
            "Every year I wind a new strip of linen round the handle. Every year he asks me to leave room for one more name.",
            "I used to hate seeing my name on that oar. Now I take my son to see it and show him where I held on."
        },
        { // Xu Tongs
            "Don't tell him I brought a bag for the new sword. I want to see if he offers to carry it up the west stair for me.",
            "I took down every word his master spoke at the weighing. I have room on the page for another fifty years of lessons.",
            "Look under the guard. That little copper washer used to be my wedding ring. He wanted some good luck between the steel and his hand.",
            "First thing he made himself was the grip. He kept a twist in the grain right under the thumb so he could tell the edge in the dark.",
            "I told him 'Again.' You'd think a smith could ask for a second sword without a boy trying to melt down the first.",
            "I pick up the scale round his anvil. If you knew how much iron goes into the gutter you'd understand the price of a blade."
        },
        { // Du Ash
            "There's flour on his shoulders. For all those stories about the desert, he still comes in at dawn to help with the bread.",
            "On flour days I sweep towards the door twice. Once for the mill and once so he can read his steps on the way back in.",
            "He's been slipping in to turn the loaves since he could reach the peel. I know because the dark ends all face the same way.",
            "We put a reward out for the warehouse thief. The foreman returned it in a little paper bag full of flour and a pair of socks.",
            "You can tell old flour from fresh by the way it hangs in the light. He can tell by the way it lifts round an ankle.",
            "I promised him a sand-coloured coat. Had to go down and fetch a fistful. The sand in the ring is a very different colour from ours."
        },
        { // Luo Reed
            "I gave her a bag of nuts and one string of advice. When the floor shakes, get out from under the benches.",
            "I learnt that trick listening for a boat in the fog. You hear a rowlock twice before you hear the bow come through the water.",
            "I've been drawing the echoes on this plan of the ring. She took one look, turned it upside down and said 'Better.'",
            "Most people ask if a coin is good by biting it. She can tell which mint sent it by the way it hits the table.",
            "A loose peg under this bench gave the whole game away. She knew the judges were coming before they'd got through the gate.",
            "My hammer sounds like a whole forge from under those seats. I used to think she was hiding down there to get away from the noise."
        },
        { // Zhou Finch
            "I put the paint pot out for him. He spent years sweeping this ring. It was time we learnt his name.",
            "I set the socket on his old broom. He had me weight the shaft like a sword. I went home and tried a few passes myself.",
            "We take turns doing his stretch of sand while he fights. When he's done he comes round after us to straighten the lines.",
            "His first wage was a loaf and a bowl of soup. This morning he brought the same back for the new boy.",
            "Bet the keeper my best gloves the boy would come in through the front gate. I hope he noticed. It's getting cold.",
            "The yellow paint was mine. I left him a little brush too. He'd been trying to write his name with a broom."
        },
        { // Ye Bitter
            "It's the pitch that smells like pine. The tea smells of burnt plum. I really wish she'd label the cups.",
            "You can use the pitch to seal a boot in a pinch. Mine still sticks to the stair whenever the day gets hot.",
            "She tried that grip on my hook line. Took the two of us to pull it off the rail and a kettle of hot water to get us apart.",
            "I recorded the recipe. On page four there's a ring where the cup sat. You can still smell plum if you warm the book.",
            "I set a blue bead in the rim of the tea cup. One morning somebody took it out to see if it was real. Nobody drank that day.",
            "Don't lean on the rail. She was trying the new pitch. I came away with a strip of fresh varnish on the back of my coat."
        }
    };
    private static final String[] BACKSTAGE={
        "One woman missing from the rolls? I know where she is. Mother climbed onto the roof to get the next awning down. Nobody could coax her off it until morning.",
        "I ran beside the coach because there was a child in there passing me apple slices through the window. Richest day of my life.",
        "That plug in the bench is my brother's work too. One day I'd love to see what a whole pair of quiet shoes would cost us.",
        "Halden's been trying to make me laugh for weeks. I did it once, on the pond, and had to go all the way back to the bank to get my breath.",
        "Leave both names off the account. They can write 'Two sleeves' instead. We'll know which ones.",
        "Have them tell you what was in the ground under that tree. My grandfather sank a whole pot of fresh water with a pinhole in the bottom.",
        "Two pages, did you say? He got the right wrist in the end then. I was hoping for another bout before he worked it out.",
        "The messenger boy makes a triangle with the lamp when he wants a bun. We made one back and he brought us the entire tray.",
        "I've got a copy of that fish bill in my pocket. It's the first time I ever saw a man turn a piece of paper over and start to cry.",
        "It's the map of the desert I'm worried about. I've got that one pinned to my knee today and my uncle would like it back in one piece.",
        "She brought her son, did she? Last time I saw him he was asleep under my coat. He's probably old enough to row now.",
        "He said that to you? He actually wanted two? Give me a moment. I've been trying to think of how to tell him I sold the first.",
        "The foreman kept those socks. The holes have my toes marked out like little islands on a chart of the harbour.",
        "That peg was the loudest thing in the place until people learnt my name. I still tap the bench beside me before I sit.",
        "One day I'll write all their names up there with mine. Might have to borrow that broom after all.",
        "The bead was real. The tea was awful. I took the bead out myself and spent the rest of the day learning how to brew a decent cup."
    };
    static String answer(SandFighter who){return BACKSTAGE[who.ordinal()];}
    static int count(VisitorBook book,SandFighter who){
        int voices=0;
        int first=(who.side()*8+who.ordinal()/2)*6;
        for(int i=0;i<6;i++)if(book.find("gallery."+(first+i))>0)voices++;
        return voices;
    }
    private SandFighter who(){return person.stand().favourite();}
    @Override public String key(){return "gallery."+person.stand().id();}
    @Override public Component place(){return Component.literal(who().banner()+" gallery   ·   "+who().colour());}
    @Override public void listen(ServerPlayer p,boolean first,boolean done){person.listenAtWindow(p,first,done);}
    private static Choice ask(String text,int route){return new Choice(Component.literal(text),route);}
    private static Page say(String text,int visit,Choice... choices){return new Page(Component.literal(text),visit,choices);}
    static String remark(SandStand g){
        return WORDS[g.favourite().ordinal()][g.id()%6];
    }
    @Override public Page page(int n,VisitorBook book){
        return say(remark(person.stand()),1,ask("Where is "+who().name+"?",1),
            ask("How do I help?",2),ask("Who are you watching?",3));
    }
    @Override public Page page(ServerPlayer p,int n,VisitorBook book){
        if(!person.willing(p) || OathholdLaw.isWanted(p) || OathholdJustice.isPersecuted(p))return say("Another time.",0);
        var f=who();
        if(n==1){
            var level=p.level();
            var post=person.stand().post();
            var mid=person.workplace().offset(SandFighter.X-post.lx(),-post.ly(),-post.lz());
            var team=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(mid).inflate(35,5,35),v->v.isAlive() && v.fighter()==f);
            String places=f.side()==0?"west, under the red flags":"east, under the blue flags";
            if(team.isEmpty())return say("I lost sight of them. Try the "+places+".",0);
            var friend=team.getFirst();
            level.sendParticles(p,ParticleTypes.END_ROD,true,false,friend.getX(),friend.getY()+2.7,friend.getZ(),17,.21,.36,.2,.02);
            String here=friend.getBlockX()+", "+friend.getBlockZ();
            return say(f.name+" is down there at "+here+". Between bouts try the "+places+". Go down the white stair.",0);
        }
        if(n==2)return say("Speak to "+f.name+" with an empty hand. Ask to be their second. "+
            (f.attack?"Tell them to take the initiative.":"Let the other fighter open. Watch for the reply.")+
            " Stay to see them win. You'll get their flag.",0);
        if(n==3){
            var corner=SandCorner.read(p);
            int voices=count(book,f);
            String help=corner.taken(f)?"The winner's colours suit you. Thanks for calling the point.":
                voices==6?"We've all told you our stories. Go and ask "+f.name+" for their side.":
                "You've met "+voices+" of the six of us. There are two on each tier under our colours. Listen to us all and then go ask for their side.";
            return say(f.name+". "+f.banner()+" School. "+help,1,ask("Where are they?",1));
        }
        return page(0,book);
    }
}
