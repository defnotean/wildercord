package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.VisitorBook;
import dev.wildercord.folk.Speech;
import org.jspecify.annotations.Nullable;
import java.util.ArrayList;
import net.minecraft.network.chat.Component;

import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static dev.wildercord.world.sites.oathhold.GlassVoice.next;

/** One traveller can carry a joke from Tess and Wil, and a message in each
 * direction between the two sisters. Refusing the errand keeps it private.
 * The old introductions and the thirteenth pocket remain available. */
final class RivetNote {
    private RivetNote(){}
    static final Mummer ADA=Mummer.of(-1,8), LINN=Mummer.of(0,4);
    static final int JOKE=10, ACCEPT=11, PASS=12, TELL=13, RETURN=14;
    private static final int INTRODUCED=2, LETTER=3, REFUSED=4, ANSWER=5;
    static String address(Mummer f){return "masque/"+f.code();}
    static boolean oldJoke(VisitorBook h){
        int left=h.find("echo/5"),right=h.find("echo/17");
        return left==2 && right==1 || right==2 && left==1 || left==2 && right==2;
    }
    // Match only this actor's recorded readings, including the alternative
    // for another visitor. A changed or missing line stays safely text-only.
    private static final String[] DIO_LINES={
        "scale","niece","hush","hear","right","left","rattle","close","pause","breathing","yoursteps","hersteps"
    }, ADA_LINES={
        "blue","fifth","north","turn","stones","clogs","question","pass","answer","stool","laugh","secret","hear"
    }, LINN_LINES={"high","winter","sharp","message","dragon","once"};
    static @Nullable String recording(Mummer actor,Page page){
        String prefix;
        String[] lines;
        if(actor==ADA){prefix="ada/";lines=ADA_LINES;}
        else if(actor==LINN){prefix="linn/";lines=LINN_LINES;}
        else if(actor==Mummer.of(-1,7)){prefix="dio/";lines=DIO_LINES;}
        else return null;
        String words=page.words().getString();
        for(String suffix:lines){
            String key=prefix+suffix;
            var take=Speech.get(key);
            if(take!=null && take.words().equals(words))return key;
        }
        return null;
    }
    static Page visit(Mummer role,int route,VisitorBook h,Page ordinary){
        if(role!=ADA && role!=LINN)return ordinary;
        int a=h.find(address(ADA)),b=h.find(address(LINN));
        int mine=role==ADA?a:b;
        if(route!=0 && route<JOKE){
            if(ordinary.remember()<=0 || mine<=ordinary.remember())return ordinary;
            return new Page(ordinary.words(),ordinary.menu(),mine);
        }
        boolean give=role==LINN && a==LETTER && b<INTRODUCED;
        boolean receive=role==ADA && a==LETTER && b==INTRODUCED;
        boolean askAda=role==ADA && (a==INTRODUCED || a<INTRODUCED && oldJoke(h));
        if(route==JOKE && askAda)return new Page(Component.literal(
            "I bet Wil's still making faces. When I was ill he tapped on my windowsill till I could breathe in time. Will you take something to Linn? Just words."),INTRODUCED,
            ask("What should I tell her?",ACCEPT),ask("I'd rather keep this between us.",PASS));
        if(route==ACCEPT && a==INTRODUCED && role==ADA)return next(
            "Tell her I can hold the whole verse now. She can take a breath on the last note. Fifth singer on the abbey steps.",LETTER);
        if(route==PASS && a==INTRODUCED && role==ADA)return next(
            "Fair enough. We can keep the joke. You should see the one he does with his ears.",REFUSED);
        if(route==TELL && give)return next(
            "The whole verse? I've been sneaking a breath halfway through for a year. Tell her I'll take the low part. She'll know why.",INTRODUCED);
        if(route==RETURN && receive)return next(
            "The low part! When we were little she used to stand on a stool for that. Said it gave the note further to fall.",ANSWER);
        if(route>=JOKE)return next("We can talk when this verse is over.",0);
        var choices=new ArrayList<>(ordinary.menu());
        if(askAda)choices.add(ask(a==INTRODUCED?"About that message for Linn…":"I saw Wil and Tess at the fifth hour.",JOKE));
        if(give)choices.add(ask("Ada can hold the whole verse. You can breathe on the last note.",TELL));
        if(receive)choices.add(ask("Linn says she'll take the low part.",RETURN));
        String later=null;
        if(role==ADA){
            if(a==LETTER && !receive)later="Fifth singer at the abbey. Don't worry if she starts laughing before you've finished.";
            else if(a==REFUSED)later="Our secret. If Wil asks, you know nothing about the ears.";
            else if(a==ANSWER)later="I heard the low part this morning. I could almost see that little stool.";
        }else if(b==INTRODUCED)later=a==ANSWER?"Did she tell you about the stool? It only gave way once.":
            "Take my answer back to Ada. The low part. She's under the red dragon, eighth pole.";
        return new Page(later==null?ordinary.words():Component.literal(later),java.util.List.copyOf(choices),ordinary.remember());
    }
}
