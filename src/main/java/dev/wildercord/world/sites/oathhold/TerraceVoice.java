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
    private static final String[] WORDS={
        "I kept the scrap with the eyelet. If you look through the hole, she's still small enough to carry under one arm.",
        "Nobody in the loft will race her now. The last one to try is still winding rope around a sprained thumb.",
        "Listen when he lifts his boot. I soldered a little nine into the heel. Took me all night to get the two of them level.",
        "I taught her to skate. One winter I took my eyes off her for the length of a sneeze. She was on the far bank.",
        "She still comes over every morning with wax for the tower rope. I never told her who cut it on the night of the flood.",
        "We had to put a cushion under the pear branch. A kitchen chair holds up one end and my best broom holds up the other.",
        "I bought every yard of that lining. Had to explain to my husband why the curtains only come halfway down the window.",
        "When you see her lantern go round, look for the answer. There are two lights now. The little one's got herself a friend.",
        "Ask her to lend you a pen. Your entire life will pass before your eyes while you wait for her to put it down.",
        "The tailor in the next row is my son. I paid him to sew leather into the knees. He spent it on tickets.",
        "My name is third from the end on his oar. When he took my weight, his hands were just as cold as mine.",
        "Don't tell him I brought a bag for the new sword. I want to see if he offers to carry it up the west stair for me.",
        "There's flour on his shoulders. For all those stories about the desert, he still comes in at dawn to help with the bread.",
        "I gave her a bag of nuts and one string of advice. When the floor shakes, get out from under the benches.",
        "I put the paint pot out for him. He spent years sweeping this ring. It was time we learnt his name.",
        "It's the pitch that smells like pine. The tea smells of burnt plum. I really wish she'd label the cups."
    };
    private SandFighter who(){return person.stand().favourite();}
    @Override public String key(){return "gallery."+person.stand().id();}
    @Override public Component place(){return Component.literal(who().banner()+" gallery   ·   "+who().colour());}
    @Override public void listen(ServerPlayer p,boolean first,boolean done){person.listenAtWindow(p,first,done);}
    private static Choice ask(String text,int route){return new Choice(Component.literal(text),route);}
    private static Page say(String text,int visit,Choice... choices){return new Page(Component.literal(text),visit,choices);}
    static String remark(SandStand g){
        var f=g.favourite();
        return switch(g.id()%6){
            case 0->WORDS[f.ordinal()];
            case 1->"My neighbour has been saving that seat for "+f.name+" since first light. We had to explain where the fighters stand.";
            case 2->"The first time I saw "+f.name+" fence, I went straight home and tried it with a poker. See the missing eyebrow?";
            case 3->"Two touches to finish. I keep count with these buttons. I lost the good ones last time "+f.name+" took the sand.";
            case 4->"If "+f.name+" wins, the whole "+f.banner()+" party gets to come down the front stair singing. We've been practising.";
            default->"Look at the colour of my palms. It takes half a barrel of dye to get a proper "+f.banner()+" pennant. I hung ours out in the rain.";
        };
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
        if(n==3)return say(f.name+". "+f.banner()+" School. "+(SandCorner.read(p).taken(f)?
            "You're the one who got those colours. Let me shake your hand.":WORDS[f.ordinal()]),1,ask("Where are they?",1));
        return page(0,book);
    }
}
