package dev.wildercord.world.sites.oathhold;

import java.util.List;
import java.util.Locale;

final class FlyBank {
    private FlyBank(){}
    enum Line {
        CALL,LOOK,MISSED,EMPTY,FISH;
        String words(int bend){return CALLS.get(bend).get(ordinal());}
        String key(int bend){return "flybank/"+bend+"_"+name().toLowerCase(Locale.ROOT);}
    }
    private static final List<List<String>> CALLS=List.of(
        // Bea Pin
        List.of("Stand by me. The gulls know my pockets.",
            "Good. Now see what the little fish do.",
            "It took the bait. I owe you a crumb.",
            "Just the hook. Keep your pockets shut.",
            "One fish! Have the gulls seen it?"),
        // Aven Holme
        List.of("Leave the flag alone. Aim for the water beside it.",
            "There. Even the toast's gone quiet.",
            "You heard that too? It got away.",
            "Nothing on the hook. Have some toast.",
            "Quick, the loaf's going soggy. You've got one!"),
        // Timon Brass
        List.of("Cast here. My apron can take another stripe.",
            "Easy does it. There's no need to pull yet.",
            "It got the better of us. Happens.",
            "Nothing this time. We'll have pie.",
            "That's a proper fish. I'll fetch a plate."),
        // Milla Rind
        List.of("Face the canal. Let's hear what happens.",
            "That little splash. You'll hear another.",
            "I jumped too. It took the bait.",
            "Quiet as a loaf before it cracks.",
            "A fish! That'll wake the rest of them.")
    );
}
