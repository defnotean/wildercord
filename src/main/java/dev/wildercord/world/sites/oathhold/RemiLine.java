package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.Speech;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/** Keep a text path even when a language or voice is missing. */
enum RemiLine {
    HEEL("Mind my heel. That's the one that gets me in trouble."),
    FAULT("I missed a step once. The fellow behind me blamed a dog."),
    PAID("Cost me a whole sausage to put that right."),
    NOSE("Oh, hello down there. Do you think your dog would like to meet me?"),
    OFFER("Can I try a bow? I owe the dogs of this town a decent one."),
    HAND("Palm down. Hold still. Let those four feet decide."),
    WAIT("I'll stay right here. We can be friends from here."),
    PASS("Of course. Give the pair of you some room."),
    COLD("Oh! Cold nose. Well, that's a proper introduction."),
    FAR("See that? Watching my shoes. I'll take smaller steps."),
    AGAIN("I know those ears! It's me. The one with the bad foot."),
    BACK("Last time, it took a bow. This time I got a welcome."),
    QUIET("I remember. Little steps. How am I doing?"),
    LATE("We've lost each other. Try me again when it's quiet."),
    STILL("I said I'd give you room. I haven't forgotten."),
    LESSON("I made it all the way round without a stumble. Thank you, teacher."),
    AFTER("I've been practicing that bow at home. My knees have filed a complaint.");
    final String words;
    RemiLine(String words){this.words=words;}
    String key(){return "remi/"+name().toLowerCase(java.util.Locale.ROOT);}
    static @Nullable String recording(Page p){
        String s=p.words().getString();
        for(var line:values())if(line.words.equals(s)){
            var take=Speech.get(line.key());
            return take!=null && take.words().equals(s)?line.key():null;
        }
        return null;
    }
    Page say(FolkTalk.Choice... options){
        return new Page(Component.literal(words),1,options);
    }
    Page insert(Page ordinary,FolkTalk.Choice first){
        var menu=new ArrayList<>(ordinary.menu());
        menu.addFirst(first);
        return new Page(Component.literal(words),List.copyOf(menu),ordinary.remember());
    }
}
