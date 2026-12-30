package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.Speech;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import static dev.wildercord.world.sites.oathhold.TheLittleMoon.KAVI;
import static dev.wildercord.world.sites.oathhold.TheLittleMoon.ELVA;
import static dev.wildercord.world.sites.oathhold.DancersBow.REMI;

/** The page still works without a performance pack. Never substitute a
 * similar line by a different speaker when two replies share a phrase. */
enum MoonLine {
    CUFF(KAVI,"kavi/cuff","Look what's caught in my cuff. Did you lose a gold scale?"),
    EDGE(KAVI,"kavi/edge","There, on the edge. How did you know?"),
    ROW(KAVI,"kavi/row","I thought you two were always fighting."),
    SAFE(KAVI,"kavi/safe","Here. Close your hand. I've got the pole."),
    FIND(KAVI,"kavi/find","Go on, then. Where did you put it?"),
    TEST(KAVI,"kavi/test","Give it a turn. Let's see if it holds."),
    SHINE(KAVI,"kavi/shine","I can see it all the way from here."),
    BOOKS(KAVI,"kavi/books","He saved his loudest boots for the days I had to do the books."),
    DANCE(KAVI,"kavi/dance","Said it was the only way to get a dance out of me. He was right."),
    WAIT(KAVI,"kavi/wait","It's hers. You should ask her what she wants."),
    BIRD(KAVI,"kavi/bird","See the little bird behind that ear? My wife did every stitch."),
    BANDAGE(KAVI,"kavi/bandage","The night the water rose, she cut the sleeves off her wedding coat to wrap my hands."),
    WHITE(KAVI,"kavi/white","We saved the good part for the dance. That bit of white there."),
    TOW(KAVI,"kavi/tow","Touch it and my wife will have your fingers."),
    LOOSE(KAVI,"kavi/loose","Oh. Keep still. I'll unpick the end."),
    MOON(ELVA,"elva/moon","Is there a little cut in it? Like half a moon?"),
    LAST(ELVA,"elva/last","Dad marked his last one. I thought we'd lost it."),
    HOW(ELVA,"elva/how","How would you know?"),
    BREAKFAST(ELVA,"elva/breakfast","He'd say that at breakfast. One more turn."),
    LET(ELVA,"elva/let","You can look. Just let me hold it."),
    WHERE(ELVA,"elva/where","I could pin it on my sleeve. I want to take him dancing with me. What do you think?"),
    BRAID(ELVA,"elva/braid","Up in my hair? He used to do my braids for me."),
    WRIST(ELVA,"elva/wrist","Here by my wrist. I'll see it every time I lift the pole."),
    POOL(ELVA,"elva/pool","Blue wool? Just one piece, then. Tomorrow before noon. I'll wait for you."),
    DUE(ELVA,"elva/due","One piece of blue wool, before noon. It's for the little moon."),
    DYE(ELVA,"elva/dye","That's the blue! Give me time to pull a few threads. You'll see."),
    WIND(ELVA,"elva/wind","Your ribbon keeps tickling my ear. See how it flies?"),
    READY(ELVA,"elva/ready","I know just how I'll do it. Come and see me on my next turn."),
    AWAY(ELVA,"elva/away","I waited until noon. I wish you'd told me you couldn't come."),
    PEACE(ELVA,"elva/peace","Thank you for saying that. Stay a minute. Look what I did instead."),
    TURN(ELVA,"elva/turn","One more turn?"),
    SLEEVE(ELVA,"elva/sleeve","Watch my sleeve. See the little flash when I lift my hand?"),
    HAIR(ELVA,"elva/hair","In my braid. It rings against my ear when I turn."),
    BLUE(ELVA,"elva/blue","On a blue ribbon. Like a moon in a night sky."),
    GOLD(ELVA,"elva/gold","The scales catch in my hair. I can get all the way home before I notice."),
    WALL(ELVA,"elva/wall","There's a row of them by the stove. One for every year Dad danced, and three for me."),
    FOUR(ELVA,"elva/four","Count them next time. I got a fourth last week."),
    MINE(ELVA,"elva/mine","I've got something in mind. Give me a little time."),
    ONLY(ELVA,"elva/only","Keep that. Just plain blue wool, please."),
    ROUND(REMI,"remi/round","Wait a moment. Is the moon the wrong way round?"),
    STEADY(REMI,"remi/steady","I cut it. Your dad held my hand steady."),
    MORE(REMI,"remi/more","We were. I wanted to sit down. He wanted one more turn."),
    FATHER(REMI,"remi/father","Would you look at that. He's dancing again."),
    SEAT(REMI,"remi/seat","One. And then I'm sitting down."),
    LESSON(REMI,"remi/private","I could never get the hang of that turn. He'd stay until I did."),
    SUPPER(REMI,"remi/supper","Once, he stayed so late we missed supper.");
    final Mummer role;
    final String voice,words;
    MoonLine(Mummer role,String voice,String words){
        this.role=role;this.voice=voice;this.words=words;
    }
    @Nullable String sound(){
        var line=Speech.get(voice);
        return line!=null && line.words().equals(words)?voice:null;
    }
    static @Nullable String recording(Mummer role,Page page){
        var words=page.words().getString();
        for(var say:values())if(say.role==role && say.words.equals(words))return say.sound();
        return null;
    }
    Page say(FolkTalk.Choice... choices){return new Page(Component.literal(words),1,choices);}
    Page over(Page initial){
        return new Page(Component.literal(words),initial.menu(),initial.remember());
    }
}
