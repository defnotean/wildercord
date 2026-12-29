package dev.wildercord.world.sites.oathhold;

/** Small things a kitten can teach a traveller. The explanation belongs
 * to the person under that kitten's own washing line, never a witness
 * who magically knows what happened on a different bank. */
record CatHabits(String invite,String action,String tell,String answer,String offer,String dawn){
    private static final CatHabits THREAD=new CatHabits(
        "Ring a bell three times. Leave a little air between the beats.",
        "Bobbin catches your sleeve on the third stroke. One seam at a time, she works her way up to the buckle.",
        "Bobbin counted the strokes and checked my seams.",
        "That third beat is when we turn the robes inside out. See the white threads showing? She knows which seams will go next.",
        "Let her tug at worn armour.",
        "Bobbin gives your cuff three careful pulls.");
    private static final CatHabits LABEL=new CatHabits(
        "Finish a bottle of honey. Let him inspect the glass.",
        "Pith noses the glass upside down and worries at the very edge of the label.",
        "Pith wanted the label off my honey bottle.",
        "Of course he did. The twins draw a little bee on the back of each one. He's learned what a full comb smells like too.",
        "Watch for full hives with me.",
        "Pith keeps turning a scrap of paper over.");
    private static final CatHabits REST=new CatHabits(
        "Walk twenty blocks, then stop on dry ground for three seconds.",
        "Spark puts her chin on the strap. For a few breaths you stand together.",
        "Spark made me stop halfway down the road.",
        "The smith thought she'd tired herself out. Then he noticed she never did it on the way to work. How long since you ate?",
        "Remind me to eat on the road.",
        "Spark takes an extra minute to stand up.");
    private static final CatHabits BOARD=new CatHabits(
        "Step on a wooden pressure plate. Step off and wait for its click nearby.",
        "Plum's ear stays pointed at the board until the second click. Then she checks behind you.",
        "Plum waited for the board to spring back.",
        "We all hear the first click. She waits to see if there's a second pair of feet. I'd trust that ear on a dark road.",
        "Listen for pursuers behind me.",
        "Plum listens to the boards beneath the bed.");
    private static final CatHabits PAGE=new CatHabits(
        "Turn a page at a lectern. Read it for two seconds.",
        "Margin plants a paw under the last line and holds it there.",
        "Margin kept a page open for me.",
        "Ask him where you stopped next time. The scholar forgot to do that for a year. A whole year, folding a corner under his paw.",
        "Help me find my last page.",
        "Margin flattens a crease with both paws.");
    private static final CatHabits SHADOW=new CatHabits(
        "Drop one feather in daylight and watch it land under open sky.",
        "Knot braces, springs at the passing shadow and checks both paws. The feather is still yours.",
        "Knot pounced on my feather's shadow.",
        "That's how he found the tower keeper's key. We were all looking up at the kite. He was watching the grass.",
        "Point out things I drop behind me.",
        "Knot tries to pin a moving patch of light.");
    private static final CatHabits MOORING=new CatHabits(
        "Ride a boat on water for eighteen blocks, then step onto the bank.",
        "Skip watches the water over your shoulder. Only when your feet are dry does she turn to study the landing.",
        "Skip took a good long look at our landing.",
        "The captain showed her how. First you look back at the shore. The way out never looks like the way home.",
        "Remind me where we landed.",
        "Skip comes up from the foot of the bed with a sailor's swagger.");
    private static final CatHabits SEED=new CatHabits(
        "Plant wheat seeds in tilled soil with her watching.",
        "Sorrel kneads a patch of empty air above the little furrow. No seedlings squashed this time.",
        "Sorrel left the seeds where I put them.",
        "A miracle. I can only tell when the wheat is ready by biting a grain. She gives it a look and gets the last word every time.",
        "Show me when crops are ripe.",
        "Sorrel's paws are busy until the last moment.");
    static CatHabits of(CatInTheBasket cat){
        return switch(cat){
            case BOBBIN->THREAD;
            case PITH->LABEL;
            case SPARK->REST;
            case PLUM->BOARD;
            case MARGIN->PAGE;
            case KNOT->SHADOW;
            case SKIP->MOORING;
            case SORREL->SEED;
        };
    }
}
