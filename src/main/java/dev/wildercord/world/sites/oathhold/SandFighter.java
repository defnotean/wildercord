package dev.wildercord.world.sites.oathhold;

import dev.wildercord.aura.world.MastersRules;
import dev.wildercord.aura.world.SectCast;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import java.util.List;
import net.minecraft.core.BlockPos;
import static dev.wildercord.aura.world.SectCast.*;

/** The sixteen blades of the Unfinished Round. Each pair wears two
 * different schools. Their colours are the corners they fight from. */
public enum SandFighter {
    EMBER(INNER,"Lin Sparrow",91,true,
        "I sewed my red sleeve shut this morning. Mother says a girl who takes the first point shouldn't lose it looking for her hand.",
        "Why the red sleeve?",
        "It's one of the old awnings. I came out of the water in it. Mother had to decide whether to keep the cloth or the baby. She kept both.",
        "Mother shouted herself hoarse. Come by the west door after. We're cutting up the last of the red for her new coat."),
    GALE(SPRINTER,"Ho Vane",85,false,
        "Mind the chalk. I measure a pass by the space it leaves between me and their sword.",
        "How close is close?",
        "I used to run messages through a sail loft. A man can stop a sword. Try stopping a bolt of wet canvas when the wind takes it.",
        "See the clean patch on my cuff? That's how close. You can keep the chalk."),
    STONE(SENTINEL,"Gu Nine",92,false,
        "Give me a moment. My little brother wants to see the heel of my boot from the top row.",
        "Why the heel?",
        "He made both of these. There's a brass nine in each one. I used to hold him up to see the sand. Now he's taller than I am.",
        "He saw it. You can hear his whistle above the others if you listen for the bad note."),
    RIME(READER,"Su Pearl",83,true,
        "Halden wants me to smile when I salute. It took me six winters to keep my jaw still.",
        "Does the cold help?",
        "Ice tells you the instant your weight goes forward. Once I could cross the pond without a sound, I tried it on my teacher.",
        "Did you see his cup? All the way to his lips before he saw my point. I think I can smile now."),
    THUNDER(RINGER,"Ji Bell",89,true,
        "Three beats from the bell. Take my hand. Can you feel how early my heart starts?",
        "Afraid of the bell?",
        "I was the spare at the tower. I froze when I saw the water. The girl with the blue cuff took the rope out of my hand.",
        "This time I moved before the sound. I'd like to help her ring it again. On an ordinary day."),
    VERDANT(ORCHARD,"Wu Pip",82,false,
        "Those brown stains are pear juice. My father brought enough for both colours. Even if I lose.",
        "You grew them here?",
        "First harvest since the salt came in. Thirty trees died. The one under the kitchen window stood. Every pear in that basket grew on one branch.",
        "We saved you the one that grew through the fence. Half on their side, half on ours."),
    HOLLOW(WANDERER,"Qin Quiet",90,false,
        "The man in the third row's been taking notes. If he writes down the part where I go missing, I'd love to read it.",
        "Where do you go?",
        "To the outside of their wrist. The rest is my coat. My aunt put so much blue silk in the lining that even I follow the wrong shoulder.",
        "Two whole pages about my aunt's sleeve. She's going to frame them."),
    STARLIT(DANCER,"Xue Lantern",87,true,
        "I want the little one under the north arch to see the end of the cut. Will you tell me if my lantern goes out?",
        "Who's under the arch?",
        "My sister. She hears very little. We grew up talking with a lamp between our windows. A high circle means I'm coming home.",
        "She answered with a low circle. Supper's ready. There's room for one more if you hurry."),
    HOURGLASS(COPYIST,"Yu Second",86,false,
        "My opponent's in a terrible hurry. I'm going to give them the first step for free.",
        "Who taught you that?",
        "A woman who copied debts for the harbour. She'd hold her pen over a lie until you couldn't bear the silence. Then you'd tell her everything.",
        "The opening was right there in the pause. It feels very strange to be the one holding the pen."),
    CRIMSON(SLEEPER,"Ran Fox",84,true,
        "I can win this one on my knees. Please don't tell the tailor I said that.",
        "Another pair of trousers?",
        "Three this month. My first teacher fought in a boat so low she could put her palm flat on the water. I'm still getting down there.",
        "Just the one hole. The tailor came down from the stands with a patch already cut."),
    TIDE(ANGLER,"Hai Minnow",89,false,
        "I brought my old oar for luck. The judges made me leave it by the gate.",
        "Is that a name on it?",
        "Seven names. Six people we pulled out of the flood, and the boy who held on to the blade all the way home. That one is mine.",
        "Eight names now. I cut yours in the handle while I was waiting for you."),
    IRON(INTERMEDIATE,"Xu Tongs",93,true,
        "My first point's for the smith at the west stair. The second's for whoever talks me through this.",
        "He made that blade?",
        "He made my first one. The new one's mine. He spent a whole evening checking the tang and all he said was 'Again.'",
        "He wants another. I thought he meant start over. He meant he wants one for himself."),
    DUNE(VOTARY,"Du Ash",83,true,
        "Watch the sand at the edge of my foot. If you see a little wave, I'm already past them.",
        "Did you learn out west?",
        "East harbour, flour warehouse. I spent a summer trying to get past the foreman without a footprint. He taught me after he caught me.",
        "The old man says he saw a print. Just one. He's asking who put me up to it."),
    ECHO(RUNNER,"Luo Reed",88,false,
        "Clap once. Hear the short reply from the judges' box? That's where I'll take their second cut.",
        "Can you hear a feint?",
        "A real cut has a heel behind it. A false one has a little scrape. I learned that sitting under the benches with a bag of nuts.",
        "The benches sound different when they're stamping for you. I nearly forgot to bow."),
    DAWN(NOVICE,"Zhou Finch",81,false,
        "They wrote my name on the board in chalk. I have until it rains to make them use paint.",
        "First time on the sand?",
        "First time through the front gate. I used to sweep this circle at sunrise and pretend the broom weighed the same as a sword.",
        "You can still see my chalk name under the gold. Leave it there. I want the next sweeper to find it."),
    VENOM(HERBALIST,"Ye Bitter",90,true,
        "Don't drink from that cup. It's for getting the pitch off my fingers. I put yours on the blue cloth.",
        "What do you use the pitch for?",
        "My grip. Just enough for a thrust without a clenched fist. Too much and the hand won't open when it's time to yield.",
        "Both hands clean. I was afraid I'd have to ask you to peel my fingers off the hilt.");

    public static final int X=-612;
    public static final List<SandFighter> ALL=List.of(values());
    public final SectCast rig;
    public final String name,hello,question,answer,thanks;
    public final int skill;
    public final boolean attack;
    public final PlannedSpawn post;
    SandFighter(SectCast rig,String name,int skill,boolean attack,String hello,String question,String answer,String thanks){
        this.rig=rig;
        this.name=name;
        this.skill=skill;
        this.attack=attack;
        this.hello=hello;
        this.question=question;
        this.answer=answer;
        this.thanks=thanks;
        int row=(ordinal()>>>1);
        int z=row<4?row*3-13:4+(row-4)*3;
        int x=(side()*2-1)*29;
        post=new PlannedSpawn(X+x,1,z,Archetype.TOWNSFOLK,38,side()==0?-90:90);
    }
    public int side(){return ordinal()&1;}
    public String school(){return MastersRules.schoolId(ordinal());}
    public String colour(){return side()==0?"Red":"Blue";}
    public String banner(){
        var s=school();
        return Character.toUpperCase(s.charAt(0))+s.substring(1);
    }
    public int grade(){return skill>=88?3:2;}
    public BlockPos floor(BlockPos post){return post.offset(X-this.post.lx(),-1,-this.post.lz());}
    public static SandFighter at(int x,int y,int z,Archetype role){
        if(y!=1 || Math.abs(x-X)>31 || Math.abs(z)>13 || role!=Archetype.TOWNSFOLK)return null;
        for(var who:ALL)if(who.post.lx()==x && who.post.lz()==z)return who;
        return null;
    }
    public static SandFighter named(int id){return id>=0 && id<ALL.size()?ALL.get(id):null;}
}
