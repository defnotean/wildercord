package dev.wildercord.world.sites.oathhold;

import dev.wildercord.aura.world.SectCast;
import dev.wildercord.cooking.SchoolDish;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;
import static dev.wildercord.world.sites.oathhold.RelayLetters.*;

/** Ordinary written books can be kept, shared and read on a lectern.
 * The first run preserves its original pages. Subsequent printings
 * can include the names of readers who wrote back from the schools. */
public final class MorningEdition {
    private MorningEdition(){}
    private static final String TITLE="First Post",BY="The four gates of Oathhold";
    static int number(FirstPost b){
        int n=1;
        for(var h:PostHouse.ALL)if(b.proof(h)==2)n+=1<<h.ordinal();
        return n;
    }
    private static Component title(String head,String copy){
        return Component.literal(head).withStyle(ChatFormatting.DARK_RED,ChatFormatting.BOLD)
            .append(Component.literal("\n\n"+copy).setStyle(net.minecraft.network.chat.Style.EMPTY
                .withColor(ChatFormatting.BLACK).withBold(false)));
    }
    private static Component cover(FirstPost b){
        return title("FIRST POST","Oathhold   /   No. "+number(b)+"\n\nThe night the river came up Clock Road\n\nEight witnesses at the gates. Four accounts on the front. Four in the margins.");
    }
    static List<Component> pages(FirstPost b){
        if(b.count()!=4)throw new IllegalArgumentException("Unfinished edition");
        var pages=new ArrayList<Component>();
        pages.add(cover(b));
        for(var h:PostHouse.ALL){
            var f=hand(h,b.proof(h)==1);
            var a=of(f);
            pages.add(title(a.headline(),a.account()+"\n\n"+f.name()));
            pages.add(title("In the margin",of(f.other()).aside()+"\n\n"+of(f.other()).margin()+"\n\n"+f.other().name()));
        }
        pages.add(title("To the schools","Hold this issue out to a friend who has a moment to spare. The first reader at each school can write back.\n\nBring a plain book to any gate press for a fresh copy."));
        for(var d:SchoolDish.ALL){
            int i=d.school;
            if(b.who(i)==0)continue;
            var who=SectCast.at((int)b.who(i)-1);
            pages.add(title(d.hall()+" school",remark(b,d)+"\n\n"+comment(who)+"\n\n"+b.reader(i)));
        }
        if(b.notes()==16)pages.add(title("Stop press","A girl has come in with a round parcel. She asked for this issue, all sixteen replies and four extra copies.\n\nWe have put the orange in the window.\n\nAda"));
        return List.copyOf(pages);
    }
    static WrittenBookContent copy(FirstPost b){
        return new WrittenBookContent(Filterable.passThrough(TITLE),BY,0,
            pages(b).stream().map(Filterable::passThrough).toList(),true);
    }
    public static ItemStack bind(FirstPost b){
        var book=copy(b);
        var result=new ItemStack(Items.WRITTEN_BOOK);
        result.set(DataComponents.WRITTEN_BOOK_CONTENT,book);
        return result;
    }
    private static boolean issue(WrittenBookContent book){
        return book!=null && BY.equals(book.author()) && TITLE.equals(book.title().raw()) &&
            book.pages().size()>=10 && book.pages().size()<=27;
    }
    public static boolean issue(ItemStack stack){
        return stack.is(Items.WRITTEN_BOOK) && issue(stack.get(DataComponents.WRITTEN_BOOK_CONTENT));
    }
    public static boolean own(FirstPost b,ItemStack stack){
        return stack.is(Items.WRITTEN_BOOK) && sameRun(b,stack.get(DataComponents.WRITTEN_BOOK_CONTENT));
    }
    static boolean sameRun(FirstPost b,WrittenBookContent book){
        if(b.count()!=4 || !issue(book))return false;
        var pages=book.pages();
        if(!cover(b).getString().equals(pages.getFirst().raw().getString()))return false;
        for(var h:PostHouse.ALL){
            var lead=lead(h,b.proof(h));
            if(!pages.get(h.ordinal()*2+1).raw().getString().startsWith(lead.headline()+"\n"))return false;
        }
        return true;
    }

    public static String remark(FirstPost b,SchoolDish d){
        var h=PostHouse.ALL.get(d.ordinal()/4);
        boolean red=b.proof(h)==1;
        return switch(d){
            case EMBER -> red?"Cold hands can draw a warning when they can't pull a bell.":"My mare would let you mount her, if you asked politely.";
            case IRON -> red?"Next bell we cast gets four windows round the rim.":"A heavy horse on wet stone. Look at the trust in that child.";
            case THUNDER -> red?"A peel of orange. A peal of bells. I know what I'll call this form.":"The silence before she knelt must have felt very long.";
            case CRIMSON -> red?"I kept my first letter. The juice would have ruined it.":"That girl rode through a flood holding her fare in both hands.";
            case STARLIT -> red?"Red silk is still visible when the street lamps go out.":"On your map that door was a ship for exactly one street.";
            case HOURGLASS -> red?"How many hours in a hem? A heartbeat to cut one.":"Knocking wasted a second. It gave the little ones a say.";
            case ECHO -> red?"All the way along the silk, a hand could feel the next hand.":"Whoever knocked first gave the children their house back.";
            case VENOM -> red?"Silk holds water. She must have wrung the ropes as she went.":"Take a door off its hinges and the river gets a ferry.";
            case DAWN -> red?"Eleven lamps in a crowd would be hard to count from here.":"When the sun comes out that mud will be a cast of her stride.";
            case VERDANT -> red?"We write seeds' names on glass too. Things you hope to see again.":"The mud held the trail longer under the trees. I'd start there.";
            case DUNE -> red?"Sand takes a name off glass in a day. Best keep the print.":"My first lesson was to read the heel before I looked at the toe.";
            case GALE -> red?"Someone must have stood to windward of every little flame.":"I'd tie a ribbon to that boot. You can see it even in a crowd.";
            case TIDE -> red?"A minute of rising water is worth a year on any other road.":"Twelve pairs in the river wind. I would have taken a second wick.";
            case RIME -> red?"I can feel that wet rope freezing against my palms.":"Dry feet are the difference between a walk and a rescue.";
            case HOLLOW -> red?"The missing stroke. Everyone on the bridge heard it.":"That last little light would have looked enormous from the square.";
            case STONE -> red?"I want to see the beam that held the weight of that hour.":"On a stone floor a dry sock is worth its weight in wool twice over.";
        };
    }
    public static String comment(SectCast f){
        return switch(f){
            case NOVICE -> "Read it again when the others get here.";
            case COPYIST -> "Leave me room in the next margin.";
            case ORCHARD -> "I can send fruit with the reply.";
            case SPRINTER -> "I'll take the first leg back.";
            case VOTARY -> "I'll keep a light in our window.";
            case RUNNER -> "Does the post need another pair of legs?";
            case SLEEPER -> "Tomorrow I'm getting up for the post.";
            case DANCER -> "Could we act this out in the square?";
            case HERBALIST -> "I hope they kept everyone's hands warm.";
            case WANDERER -> "I mean to walk that road myself.";
            case ANGLER -> "I know a bend like that one.";
            case READER -> "I read the small print first.";
            case INTERMEDIATE -> "Tell them we teach this to the beginners.";
            case INNER -> "Save a copy for the night watch.";
            case RINGER -> "Let me take a turn on that rope.";
            case SENTINEL -> "I'll have a word with the gate watch.";
            case INSTRUCTOR -> "I owe my class a different lesson.";
            case ELDER -> "I remember that winter.";
            case ARCHIVIST -> "Keep their first words somewhere dry.";
            case SWEEPER -> "I wonder who cleared up the next day.";
            case GARDENER -> "You could plant a tree for each one.";
        };
    }
}
