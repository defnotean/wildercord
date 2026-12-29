package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Temperament;
import java.util.UUID;
import static dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;

/** A pair of connected exchanges per trade. The resident owns the
 * question, their friend supplies the objection or the joke. */
record DayBook(String ambition,String question,String answer,String turn,String end,
               String trouble,String reply,String detail,String close){
    static DayBook of(Archetype job){
        return switch(job){
            case GUILD_RECEPTIONIST->new DayBook(
                "I want a slate at ankle height. A child ought to be able to read a notice about a lost dog.",
                "Where would you look if you lost a dog?",
                "Under the butcher's counter. Why?",
                "For a notice, I mean. The little ones can't see over my desk.",
                "Oh. Put a bell on the bottom rail and let them ring it.",
                "How do you get ink out of a cuff?",
                "Wet it before it dries. Is that a thumbprint?",
                "Mine. I stamped my own wrist paid in full.",
                "Go on, then. Collect yourself before closing.");
            case GUILD_MASTER->new DayBook(
                "I want one contract on that board a person with a bad knee could take. Mine aches when the weather turns.",
                "Can you carry a sack of flour up a stair?",
                "I can. Are you hiring?",
                "I'm trying to write a job for someone who can't.",
                "Ask who keeps the accounts. Nobody ever pays them to sit.",
                "Am I very frightening from the other side of the desk?",
                "It's the key. You lean on it like an executioner's axe.",
                "It's to remind me the place ought to stay open.",
                "Try hanging your hat on it.");
            case BLACKSMITH->new DayBook(
                "I'm trying to fit a guard that won't snag a wool sleeve. Start there, then worry about the engraving.",
                "Hold your sleeve out. See the loose strand?",
                "If you set me alight again, you're mending it.",
                "Cold iron this time. A guard should slide right past.",
                "There. Pulled the thread at the join. Feel that little burr?",
                "What do you do when the hammer still rings in your ears?",
                "Put it down.",
                "I did, half an hour ago.",
                "Then you can hear how quiet it is between the rings. Stay a bit.");
            case ALCHEMIST_HERBALIST->new DayBook(
                "I'd like a bed of herbs close enough for people to touch and smell. I learnt more that way than I did from a book.",
                "Mind if I borrow your nose?",
                "You can have it back when the pepper wears off.",
                "That's the trouble. The mint grew up through the pepper.",
                "Keep a patch. I can breathe again.",
                "I've been practising saying 'This will taste quite bad.'",
                "That's an improvement. What did you say before?",
                "'A little bitter.'",
                "I remember. I nearly bit through the spoon.");
            case BAKER_COOK->new DayBook(
                "One day I'll make a crust that cracks like a frozen puddle. Listen to the bottom of the next batch.",
                "Do you like the corner where two loaves touch?",
                "It tears off in one long strip. Why?",
                "I'm wondering if I should set the whole batch closer.",
                "Leave me one hard end. I've a bowl of broth to chase round.",
                "I'm losing the fight with the sparrows.",
                "What have they got now?",
                "The crumbs, the window, most of my morning.",
                "And a very fine singing teacher.");
            case CLOTHIER_TAILOR->new DayBook(
                "I want to make a coat a growing child can let out alone. A row of hidden loops down the back, perhaps.",
                "How long would you leave a child's sleeve?",
                "Past the elbow, I hope.",
                "A hand's breadth folded in. I'm tired of cutting good cloth off.",
                "Put a little red thread where to unpick it. I could manage that.",
                "If I turn this pocket round, will you try it?",
                "My hand always finds the hole first.",
                "That's why. You wear through one side and spare the other.",
                "You've been watching me fish out my last coin, haven't you?");
            case FISHMONGER_SAILOR->new DayBook(
                "I want to learn the harbour by the little sounds. The chain on the slip rattles twice just before the wash comes up.",
                "Ever hear a chain knock before the water moves?",
                "I thought it was the ferryman calling.",
                "Two knocks and the step gets wet. It's the mooring ring.",
                "Then I owe that man an apology. I've been waving every time.",
                "How long will a fish smell stay on my hands?",
                "Let me see. Both hands?",
                "Only the one I use to count change.",
                "That's the coins, love. They've been through every stall in the street.");
            case SCHOLAR_SCRIBE->new DayBook(
                "I'm collecting words that have gone out of use. If nobody's said one in a year I write down who taught it to me.",
                "What did you call the crumbs in the fold of a book?",
                "Lunch. Is this one of your serious questions?",
                "I need the old word for a place you've stopped reading.",
                "Oh. A dog-ear. Please don't write down lunch.",
                "I found a little drawing of a boot in a margin.",
                "Does it point at anything?",
                "Seven pages about road tolls.",
                "Maybe someone was hinting you ought to go for a walk.");
            case JEWELER_BANKER->new DayBook(
                "Someday I want to weigh a coin by ear. A clipped edge gives a very short note.",
                "Do those two coins sound the same to you?",
                "One is flatter. Are you testing me?",
                "My ears. A customer thinks I weighed a piece short.",
                "Here, let it ring against wood. Stone always lies.",
                "Is it rude to count out a debt twice?",
                "Depends who's doing the counting.",
                "I do it even when I'm paying.",
                "Then it's a kindness. I wish you'd stand next to me on rent day.");
            case ARENA_PROMOTER->new DayBook(
                "I want the crowd to fall completely quiet before the first salute. Give a fighter one breath of their own.",
                "If I put the trumpet down, would you hear a salute?",
                "I'd hear you taking your first breath since sunrise.",
                "One quiet moment before they draw. That's all I'm after.",
                "Stand with your hand up. We'll be waiting to see what you do.",
                "Will you listen to the end of my call?",
                "From here? I hear it from my bed.",
                "Does my voice go thin at the top?",
                "Only after you promise the greatest contest of our lives. Try a smaller promise.");
            case CARPENTER_MASON->new DayBook(
                "I'm drawing a chair with runners wide enough to slide across cobbles. My first one stopped dead at the first gap.",
                "Would you trust a chair on runners?",
                "Only if you promise not to push.",
                "The legs stick between stones. A runner bridges the gap.",
                "Give it a brake, too. Have you seen the slope down to the water?",
                "The last stair is always the loud one.",
                "Try a wedge underneath.",
                "I rather like knowing when someone's come home.",
                "A little wedge, then. For guests who come home late.");
            case PRIEST_CLERIC->new DayBook(
                "I'd like a bench where someone could sit in silence without having to explain why. I could do with one myself.",
                "Would you sit with someone and say nothing?",
                "Do you mean right now?",
                "If you would. Just for a breath.",
                "Of course. I'll stay till you get up.",
                "When does a bell stop ringing for you?",
                "When the next one starts.",
                "Sometimes I hear the low note right through supper.",
                "I hear it in the bottom of an empty cup. Fill yours.");
            case CITY_WATCHMAN->new DayBook(
                "I'm trying to remember the names above every door I pass. A stranger might shout for help just once.",
                "If you called for help, what would you shout first?",
                "Your name. You'd look up.",
                "I'd better learn yours just as well.",
                "Start with the people on the night shift. We hardly ever see them.",
                "Can you tell which boot squeaks?",
                "The right one. Why?",
                "I can't take two steps on a quiet round without waking a dog.",
                "Walk on the left foot twice. Oh, don't look at me like that.");
            case STREET_SWEEPER->new DayBook(
                "I'd like a rack of little hooks for lost keys. They turn up in the sweepings and I never find the right pocket.",
                "How many keys have you lost this year?",
                "One. Little square end. Have you seen it?",
                "I'm thinking of hanging the ones I find on a board.",
                "Leave the locks off it. Half the street would try every door.",
                "Guess what the wind brought back this morning.",
                "The very same leaves you swept away?",
                "One of them still had my bootprint.",
                "Well, it knew the way home.");
            case TOWNSFOLK->new DayBook(
                "I'd like to know enough of my neighbours to put a face to every light I see from my window.",
                "Do you ever think about the last light left on in a street?",
                "I think somebody forgot to blow it out.",
                "I like to think they're waiting up for somebody.",
                "Perhaps they are. I leave mine on when the fog comes in.",
                "How do you tell when a pear is ripe without squeezing it?",
                "Smell the stem. That one?",
                "I was hoping to save the best till supper.",
                "Then keep it away from me. I can smell it from here.");
            case NOBLE_PATRON->new DayBook(
                "I'm learning how to introduce people without mentioning their titles. I seem to have neglected their names.",
                "How should I introduce you at supper?",
                "Preferably before the food is cold.",
                "I thought I'd leave everybody's title at the door.",
                "Will yours fit through it?",
                "Can I ask you something rather embarrassing?",
                "I'll do my best not to smile.",
                "Which end of a broom do you store upwards?",
                "The bristles. Here, let me show you why.");
        };
    }
    String line(int topic,int part){
        return switch(part){
            case 0->topic==0?question:trouble;
            case 1->topic==0?answer:reply;
            case 2->topic==0?turn:detail;
            case 3->topic==0?end:close;
            default->throw new IllegalArgumentException("turn "+part);
        };
    }
    static String temperament(UUID self,Temperament now){
        var drive=TraitChoice.value(self,now);
        return switch(drive){
            case COURAGE->"The first time is the worst of it. I'll try with someone watching my back.";
            case CURIOSITY->"I keep a list of things I can't explain. It's longer every week.";
            case COMPASSION->"If I can take a turn for somebody who needs sleep, I will.";
            case AMBITION->"I hate showing the early attempts. I want the first thing you see to be the good one.";
            case PATIENCE->"I can wait. It gives me time to see what everyone else missed.";
            case SOCIABILITY->"I do my best thinking on somebody else's doorstep.";
            case PRIDE->"I can bear being wrong. Being pitied for it is harder.";
            case LOYALTY->"When I tell someone I'll come back, I mean it.";
            case HONESTY->"I get a hot feeling in my ears when I leave out half a story.";
            case TEMPER->"Give me a moment to count to ten before you ask for a decision.";
            case PLAYFULNESS->"I like to make someone laugh just before they lose their nerve.";
            case DISCIPLINE->"It's easier for me if I get up before the first bell.";
            case CAUTION->"I like to see how I'll get home before I set out.";
            case INTELLIGENCE->"I take a thing apart in my head before I touch it.";
            case SENSITIVITY->"I can hear a crack in someone's voice over a whole room of chatter.";
            case INDEPENDENCE->"I want a chance to get it wrong on my own first.";
        };
    }
    private static final class TraitChoice {
        static final Temperament.Trait[] ALL=Temperament.Trait.values();
        static Temperament.Trait value(UUID who,Temperament now){
            var best=ALL[0];
            for(var t:ALL)if(now.value(who,t)>now.value(who,best))best=t;
            return best;
        }
    }
}
