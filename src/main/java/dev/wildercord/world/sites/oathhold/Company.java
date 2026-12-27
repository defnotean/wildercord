package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import static dev.wildercord.world.sites.oathhold.Company.Outing.*;

/** Places people wanted to see. Order is part of the travel album.
 * The last line belongs to their own counter, back in town. */
public enum Company {
    VERA(DAY,"ribbon rolls",
        "We used to get up before dawn. I never saw where we'd been till we'd left.",
        "There's a place where the sunlight goes right through the cloth. Say when you see it. That's the colour I'll use for the baby's room.",
        "I matched the yellow we found. Let me show you the little curtains."),
    PERRIN(DEEP,"fried apples",
        "I once tried to play a mine. A tap on the wall and you get the whole length of the shaft.",
        "Can you hear the water falling? A short drop, then a long one. I know exactly where to put the stairs in the dark.",
        "I keep tapping at the organ case. Vera says the cave sounded better."),
    BALA(HIGH,"candied orange",
        "I'd like to see the pass again. Empress used to stop for a drink right at the top.",
        "That last year I took the long way round so she could watch the snow move. I could spare an afternoon. It was all we had left together.",
        "I took a pinch of dust from up there for my little tin."),
    JUNE(TREES,"pear tarts",
        "I used to cut myself a letter in the bark for each recipe I got right.",
        "Listen to that. It's the sound the apples made against the tin roof. Dad put a pan up there one autumn. Every time it rang we went up for a pie.",
        "I put a tin dish on the roof. I wish you could have seen the pigeons."),
    IVO(STARS,"persimmon slices",
        "Some nights you can see a star through the paper before you even light the wick.",
        "My father gave me one wish a year. I always put it off till the last moment. I'd like you to have this one. Go on. I won't look.",
        "I kept the little stalk from the night we tried wishing."),
    KIT(WATER,"salt biscuits",
        "My sister thinks a boat ought to have a window in the floor. I'm coming round to it.",
        "Hold your fingers like this. There's a little fish that'll come right up to your hand if it thinks you can't see it. I used to do this with Nessa.",
        "Nessa tried our trick. A fish came up and kissed her little finger."),
    JO(HIGH,"buttered herring",
        "There's a cloud I've been following for seventeen years. Looks just like my first ship.",
        "There. The gap between the sails. My son used to climb up and put a foot on each side of it. He sails for himself now.",
        "He wrote. He's seen the ship in the sky too."),
    SEN(FLOWERS,"rosehip jelly",
        "The beds would be much easier to tell apart if the quilts all had a different flower.",
        "This would go on the one by the window. He could tell me how many were open before I even got the shutters back. I miss him in the mornings.",
        "I did the quilt by the window. Two little bees as well."),
    CAL(DEEP,"seed bread",
        "You can keep a record on a cave wall forever. Unless a second person comes along with a chisel.",
        "My first lesson was to write the names of the dead. No space on the page for who was going to miss them. Look at all the room here.",
        "I've opened a second book. Plenty of space at the bottom for a message."),
    NESSA(HIGH,"cherry ice",
        "When I was little I wanted a job where you could see the weather arriving.",
        "There was a second tower in my drawing. With a bridge so Kit could come over without stopping for breath. It went straight across this bit of sky.",
        "Kit's been drawing a bridge. How did he know?"),
    PIP(TREES,"juniper custard",
        "All the best dancers I know have had to duck under low branches.",
        "Stay still. I'll go round the trunk and come back on the other side. See? For a moment I can pretend you're somebody I've never met.",
        "Fer and I are dancing round a little pear tree in a pot now."),
    FER(DAY,"cold plums",
        "At school we had to keep one shoe on the very tip of our shadow.",
        "In summer mine used to get away from me about noon. Pip used to let me stand in hers. We could fit both our feet in the brim of her hat.",
        "I got Pip a hat. Big enough for three of us this time."),
    LOU(STARS,"currant buns",
        "I can embroider a name by touch. Stars I still have to work from life.",
        "Hold this end. Do you see the three at the end of the chain? Len taught me to steer by them. I'm putting them on his sleeve so he can find his way back.",
        "You can see the stars on his cuff even from the other side of the street."),
    REN(WATER,"smoked trout",
        "I've been trying to think of a way to build a little boat you can fold up.",
        "I made her one out of a receipt. Put the date on the bow. It sank at once. She made me write down every part of the voyage.",
        "Our little paper ship has a name. Miri calls it the First Try."),
    MIRI(STARS,"sugar chalk",
        "You can draw on most things. I haven't quite got the hang of the sky.",
        "What if you drew all the way between those stars and the wind rubbed out just the middle? You'd get a nose. Quite a good one.",
        "I did the sky on the ceiling. Ren woke up and sneezed."),
    YUN(FLOWERS,"violet tea",
        "I'd like a colour you could recognise just by breathing in.",
        "Here. Shut your eyes. My father used to grow these between his rows of onions. I could find the garden gate all the way from the road.",
        "I keep a little pot of those flowers on the counter. People lean right in."),
    NIM(HIGH,"ginger crisps",
        "I promised myself I'd hold the string above the rooftops just once.",
        "Look how far the wind has to go before it gets to us. I've spent my whole life thinking it started at the corner of the paper loft.",
        "I made a second reel for you. You were right about the wind."),
    TOB(DAY,"pepper crab",
        "The best part of a night watch is having breakfast out in the sun.",
        "I wasn't sure I'd ever be able to enjoy this again. The gulls. The light on the plate. That awful smell my coat gets when it's warm.",
        "Had breakfast outside today. I was there till nearly two."),
    HEDDA(TREES,"chestnut cake",
        "I've been looking for a branch with a good seat and a view downwards.",
        "My brother fell out of a tree with his arms full of pears. Dropped the lot catching his hat. My first design for the wheel had a net underneath.",
        "We've put a place for hats in every car. I thought of it under that tree."),
    ERI(DEEP,"baked pears",
        "When the kiln was lit I'd go below the shop. I could see the cracks glowing in the ceiling.",
        "This would make the most beautiful black glaze. My sisters always use white on the inside. I'd like to make a cup where you could lose the moon.",
        "I tried that dark glaze. You have to put a finger in to find the tea."),
    OMMI(FLOWERS,"jasmine tea",
        "I want to try a new tea on you. I just need to remember what colour it was.",
        "It was this one. My gran used to give me a cup before bed and tell me the bees were asleep in it. I drank ever so quietly.",
        "Two people have asked for the one with the sleeping bees."),
    ARI(HIGH,"sunflower bread",
        "Sometimes a letter has just a hill and the name of a person.",
        "You learn to look for the vegetable patch. First you find the house with the same view. Then you try the one next door. People always draw their neighbour's garden.",
        "Had a letter for the hill. The garden trick worked again."),
    SOREL(STARS,"star biscuits",
        "Without the lens you can see the gaps. I sometimes get the feeling they're getting smaller.",
        "I spent all those nights adding up the hours. I could have told him I was frightened of the dark. He'd have stayed up with me.",
        "Two boys asked to help tonight. I said yes right away."),
    TAL(WATER,"sea salt caramels",
        "My brother could skip a stone off a sheet of wet paper. I used to have to buy the paper.",
        "I counted eight ripples once. Then he showed me the second stone he'd hidden in his sleeve. I was so relieved. I'd only ever managed five.",
        "I got six skips yesterday. No sleeves."),
    ASTER(DAY,"nectar sweets",
        "Everything in the glasshouse leans the same way by noon.",
        "Stand with your arms out. If we stay still long enough one of us is going to grow a leaf. Oh. You've got a tiny green thing on your shoulder already.",
        "That little green thing? It came in with me and ate my lunch."),
    MIN(TREES,"sesame figs",
        "My father's island is so small that two trees make a forest.",
        "Stand here with your eyes closed. Every time the wind changes the leaves sound like the sea on a different beach. That one was home.",
        "I added a forest to your little harbour. Three trees. A vast wilderness."),
    OSA(WATER,"salt baked bream",
        "I came out to see whether the water looks any different the right way up.",
        "If I tilt my head like this the trees grow down into it. We'll have to try a garden up there. Button could sleep in the branches.",
        "Got the first tree in. He dug it up and went to sleep in the hole."),
    BRAM(FLOWERS,"honeycomb toffee",
        "It's my sister's birthday. I said I'd bring her as many flowers as I could carry.",
        "It seems a shame to cut them. Could you give me a hand getting this helmet off? I'll make a little sketch on the inside. She can put it on and see the lot.",
        "She hasn't taken it off since. I have to go down in a bucket."),
    REI(HIGH,"cherry dumplings",
        "Can we have supper somewhere high for a change? Somewhere that doesn't move.",
        "We went over a field at dusk once. A thousand people looked straight up. I hadn't seen a field of sunflowers before. For a second I thought they'd all come out to see me.",
        "I stuck a sunflower over the wheel. It always faces me."),
    TAM(FLOWERS,"figs in clover honey",
        "Mind if I dry a few of those flowers between the pages of your book?",
        "When we came out to the island we marked a page for each new thing we saw. She put a bluebell in for the sound the little wind pump made in the dark.",
        "I found a good spot for the flowers. Next to the sound of your boots on my bridge.");

    public enum Outing {
        DAY("out in daylight","haste",MobEffects.HASTE),
        HIGH("under open sky at Y 120 or higher","slow falling",MobEffects.SLOW_FALLING),
        DEEP("below Y 0","night vision",MobEffects.NIGHT_VISION),
        STARS("under open sky at night","luck",MobEffects.LUCK),
        TREES("by leaves","speed",MobEffects.SPEED),
        FLOWERS("near flowers","resistance",MobEffects.RESISTANCE),
        WATER("by water","water breathing",MobEffects.WATER_BREATHING);
        final String place,boon;
        final Holder<MobEffect> gift;
        Outing(String place,String boon,Holder<MobEffect> gift){this.place=place;this.boon=boon;this.gift=gift;}
        boolean there(ServerLevel level,BlockPos pos){
            if(this==DEEP)return pos.getY()<0;
            if(this==HIGH)return pos.getY()>=120 && level.canSeeSky(pos);
            if(this==DAY || this==STARS)
                return level.canSeeSky(pos) && Playbill.night(level.getOverworldClockTime())==(this==STARS);
            for(var p:BlockPos.betweenClosed(pos.offset(-4,-2,-4),pos.offset(4,5,4))){
                if(!level.hasChunkAt(p))continue;
                var block=level.getBlockState(p);
                if(this==WATER && block.getFluidState().is(FluidTags.WATER)
                    || this==TREES && block.is(BlockTags.LEAVES)
                    || this==FLOWERS && block.is(BlockTags.FLOWERS))return true;
            }
            return false;
        }
    }
    public final DawnWitness friend;
    public final Outing outing;
    final String meal,begin,memory,home;
    private static final Company[] ALL=values();
    Company(Outing outing,String meal,String begin,String memory,String home){
        this.friend=DawnWitness.valueOf(name());
        this.outing=outing;this.meal=meal;this.begin=begin;this.memory=memory;this.home=home;
    }
    static int count(){return ALL.length;}
    static Company find(int index){return index<0 || index>=ALL.length?VERA:ALL[index];}
    static Company of(DawnWitness person){
        for(var c:ALL)if(c.friend==person)return c;
        return null;
    }
    String label(){return friend.name+"   ·   "+meal+", "+outing.boon+"   ·   "+outing.place;}
    int bit(){return 1<<ordinal();}
}
