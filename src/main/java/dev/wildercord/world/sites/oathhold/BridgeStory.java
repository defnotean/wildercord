package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Temperament.Trait;
import static dev.wildercord.folk.Temperament.Trait.*;

/** Pick up a real disagreement after the three existing calls. Each
 * speaker keeps their part of the old watch story. No choice in this
 * scene files a newspaper answer or completes a gate interview. */
record BridgeStory(String title,String rope,String brass,String captain,String doubt,boolean brassReplies,
                   Trait ropeValue,Trait brassValue,int balance,int rain,Trial cord,Trial metal,Trial both) {
    record Trial(String proposal,String rope,String brass,String captain){
        String reply(GateHours.Job job){
            return switch(job){
                case ROPE->rope;
                case BRASS->brass;
                case DRUM->captain;
                default->throw new IllegalArgumentException("Not a bridge officer");
            };
        }
    }
    Trial trial(int option){return switch(option){
        case BridgeBook.CORD->cord;
        case BridgeBook.METAL->metal;
        case BridgeBook.BOTH->both;
        default->throw new IllegalArgumentException("No test selected");
    };}
    String open(int turn){return switch(turn){
        case 0->rope;case 1->brass;case 2->captain;case 3->doubt;
        default->throw new IllegalArgumentException("No speaker");
    };}
    GateHours.Job speaker(int turn){
        return switch(turn){
            case 0->GateHours.Job.ROPE;
            case 1->GateHours.Job.BRASS;
            case 2->GateHours.Job.DRUM;
            case 3->brassReplies?GateHours.Job.BRASS:GateHours.Job.ROPE;
            default->throw new IllegalArgumentException("No speaker");
        };
    }
    static BridgeStory at(int arch){return ISSUES[arch];}
    private static Trial trial(String idea,String cord,String weight,String drum){return new Trial(idea,cord,weight,drum);}
    private static final BridgeStory[] ISSUES={
        // Ronan and Florian Fenn, Bram Harker. Neither brother has to
        // tell a stranger which of them was standing in the water.
        new BridgeStory("The high-water mark",
            "I want a knot beside the last bit of white.",
            "White vanishes in fog. A ring would sound.",
            "My relief needs to find it with cold fingers.",
            "Don't make us measure it again, Bram.",true,
            LOYALTY,CAUTION,12,-21,
            trial("Tie a knot at the furthest wet strand.",
                "Close your eyes. Run a thumb along it.","There. I felt it through the glove.",
                "Seven by touch. I can put that in the book."),
            trial("Let a brass ring strike the weight.",
                "That sound carries down to the water.","Two taps. That's the end of the line.",
                "I heard it through the drum. Keep it."),
            trial("Bind the ring into the last white strand.",
                "There's my knot. Go on, brother.","Heard it before my thumb found it.",
                "You agree on the mark. That'll do for me.")),
        // Darius Teal, Vance Harley, Jocelyn Rider.
        new BridgeStory("A tailboard for the grain carts",
            "I'll put a stop in the running knot this time.",
            "A catch would hold even if your stop slips.",
            "I need a driver to get it off in the rain.",
            "I'd like to get one whole sack home.",false,
            DISCIPLINE,CAUTION,-8,-19,
            trial("Give the tailboard a second stop.",
                "Pull. Now pull the little tail.","It's off. All right, that was quick.",
                "Stand beside me when the next cart comes."),
            trial("Put a catch behind the sliding knot.",
                "That little tooth takes the whole strain?","Watch. Now the rope can lie slack.",
                "Good. Keep the catch above the mud."),
            trial("Rig a pull cord from the catch to the driver.",
                "I can work it from up here.","And the grain stays where it's put.",
                "One hand for the load. One for the reins.")),
        // Gideon Cray, Matthias Todd, Cassian Rook.
        new BridgeStory("The smallest hand in the forge",
            "A loop down here would let him pull with me.",
            "He wants the last turn of the nut himself.",
            "He's tired of asking us to lift him up.",
            "I promised I'd leave that turn for him.",true,
            COMPASSION,INDEPENDENCE,7,0,
            trial("Try a loop low enough for two hands.",
                "Take the bottom. I'll take the strain.","That high? He'll manage that.",
                "Give him my ribbon for the loop."),
            trial("Mark the last turn on the dial.",
                "I can see the mark from the stool.","That's his stop. Leave the nut there.",
                "Nobody else touches it. I'll tell the watch."),
            trial("Tie a loop exactly one turn from the stop.",
                "There. Pull once.","It stops dead on the mark.",
                "He can do the last one. We can watch.")),
        // Aldric Shepherd, Helena Garland, Kira Hartwell.
        new BridgeStory("The seat beside the champion",
            "There's room for one small sling on the end.",
            "It'll tip the moment a grown-up gets in.",
            "He saves her a seat even when she's away.",
            "He's been standing through every match.",false,
            COMPASSION,DISCIPLINE,9,-7,
            trial("Give the boy a sling of his own.",
                "One little seat. His feet can touch.","I tried it with a sack of barley.",
                "I'll save the place beside it for her."),
            trial("Balance the big net for two people.",
                "It's level. Try sitting on the edge.","Still level. So are the pigeons.",
                "That's our first full house this season."),
            trial("Lace a small seat inside the balanced net.",
                "Two loops. One for each knee.","Look, it stays level with nobody else in it.",
                "Save the end for her. He can sit down now.")),
        // Theron Rush, Quinn Hay, Leoric North.
        new BridgeStory("A signal for the rescue chair",
            "We need a pull that means stop.",
            "They can't always pull. I can slow the wheel.",
            "How do we hear somebody over the bell?",
            "I still count every inch out loud.",true,
            COURAGE,CAUTION,-6,17,
            trial("Teach the chair a double pull.",
                "One. Two. Feel the change?","Stopped it with my eyes shut.",
                "Pass that count to both stair crews."),
            trial("Test the slow wheel against a chalk line.",
                "Just an inch. There.","See the line? We didn't go past it.",
                "I can read it from the landing."),
            trial("Run a separate stop cord to the slow wheel.",
                "All it takes is one finger.","It catches before the next inch.",
                "That chair's got a voice of its own.")),
        // Liza Rill, Alice Brooks, Joy Tern.
        new BridgeStory("The kitchen portrait",
            "I could use my line to draw another chin.",
            "Her chin's fine. Give her a little crown.",
            "It's my ceiling. Do I get a vote?",
            "You get to hold the ladder, Captain.",false,
            PLAYFULNESS,AMBITION,-12,1,
            trial("Trace the captain's profile with the line.",
                "Hold still. That's the angle.","She's laughing. Start again.",
                "Keep that one. It's what the cook sees."),
            trial("Trace a crown round the brass ring.",
                "The whole ring? She'll look like the sun.","A little one. Three good points.",
                "I want the cook to have one too."),
            trial("Bend the cord into a smile under the crown.",
                "One end up. Just a little.","Let her see it from the bottom step.",
                "I look very pleased with my supper.")),
        // Edith Kettle, Hilda Cask, Ivor Neale.
        new BridgeStory("The last line in the harbour book",
            "I could double the thread beside each return.",
            "How about a little sliding weight?",
            "Make it easy for him to find his own name.",
            "He likes to read alone once we're all in.",true,
            LOYALTY,CURIOSITY,4,9,
            trial("Double the raised thread at the last name.",
                "Run your nail along this bit.","Two ridges. I can find it in the dark.",
                "That's his place. Leave the page open."),
            trial("Slide a brass marker down the page.",
                "Careful. The stitching's still soft.","It's resting on the fold now.",
                "I can move it down as each boat comes in."),
            trial("Hang a sliding ring from a double thread.",
                "Two turns and a little slack.","There. One finger moves the ring.",
                "You could read this with a lamp gone out.")),
        // Kit Fleet, Enid Clay, Edric Dock.
        new BridgeStory("A hand at the ferry light",
            "Tie a red tail to the lower post.",
            "Too dark. I can get a glint off the ring.",
            "They need to know it's a friend at the glass.",
            "I'd like to keep the hand I'm waving.",false,
            COURAGE,CAUTION,-4,25,
            trial("Tie a bright tail to the signal cord.",
                "See how it follows my wrist?","Even from behind the light.",
                "Good. Let Tomas take a look before dark."),
            trial("Turn a polished ring through the light.",
                "Once round?","Half. The glass does the rest.",
                "I can see the flash from the steps."),
            trial("Braid the red tail through the shining ring.",
                "Lift. Turn. Both hands still here.","One red flash follows the other.",
                "I'll show the ferry crew at the next bell."))
    };
}
