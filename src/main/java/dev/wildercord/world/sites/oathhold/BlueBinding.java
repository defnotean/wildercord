package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;
import static dev.wildercord.world.sites.oathhold.ReaderCard.Ending;

/** The first page of each book is enough to choose. The reader supplies
 * the next one. The three together make the middle of Ives's book. */
public final class BlueBinding {
    private BlueBinding(){}
    public static final String TITLE="A Button off the Sun";
    private static final String BY="Ives Page";
    record Sample(String title,String page){}
    record Volume(String request,Sample a,Sample b,int match,String no,String yes,String again,String thanks){
        Sample sample(int n){return switch(n){
            case 1->a;
            case 2->b;
            default->throw new IndexOutOfBoundsException(n);
        };}
    }
    private static final Volume[] STOCK={
        new Volume("Something about growing old together.",
            new Sample("The Last Waltz","He had until the music stopped to get there. The fiddlers saw him coming up the hill. They played that last bar for an hour."),
            new Sample("Two Crusts","On their fiftieth winter he found a second set of teeth in the flour bin. She had gone on ahead to buy them a soft loaf."),
            2,"I know how they get to the wedding. Who puts the kettle on when the knees go? I'd like to meet those two again in fifty years.",
            "She's gone for a soft loaf! I could make them one. Leave the book here. I'll read Hana that bit when she comes round again.",
            "We got to the page where he learns to bake. Hana says the recipe's wrong. We've got one in the oven now, just to see.",
            "One for the baker. I'll do the next impression on paper you can wipe down."),
        new Volume("A map for someone caught in fog.",
            new Sample("Soundings","Three bells below. A chain rattles to port. In fog the whole bridge can pass over your head, and all you see is rain falling off the far edge."),
            new Sample("Twelve Roofs","Pick the red tile out of the eleven blue ones. At noon the shadow of its chimney points to the channel through the reef."),
            1,"A fine view if I had it. In that soup you could hold your own hand up and wonder where it went. Give me something I can hear.",
            "Wait. That third bell is cracked. I taught my daughter to steer by it. How on earth do you put a crack into a printed bell?",
            "Runa hummed the next turn before I read it. I'll have to get her to tell me where we go after the bridge.",
            "He heard the crack? Good. I cut a nick in every third dot. I almost left it out."),
        new Volume("Four steps. A breath. Four more.",
            new Sample("Runaway Rain","Catch at the gutter and follow the river and run where the street goes under the sea. Quick now. All in a breath."),
            new Sample("The Lamplighter","Shut the blue door.\n\nLift the small flame.\n\nFour steps bring me\n\nback to your name."),
            2,"You want me to run a whole watch in one breath? Come and try it in my boots. Four steps between lamps. I need room for a breath.",
            "Shut the blue door. Lift the small flame. Oh, that fits. I can stop here, let a dog through and still come in on the right word.",
            "I sang it down the lane last night. On the way back a very small voice upstairs took the other half.",
            "Dena sang it? She's the first. I'll leave the top line empty in case somebody wants to write down what she did.")
    };
    static Volume volume(int row){return STOCK[row];}
    static String last(Ending e){
        return switch(e){
            case BUTTON->"I said the moon was a button off the sun's coat. Mum put her thumb over the moon. 'Hold still,' she said. 'I'll sew it back on.'";
            case WHEELS->"We took the wheels off the bookshop. I told her we'd come home. She counted to seventeen and said, 'Put them back. I want a turn driving.'";
            case OPEN->throw new IllegalArgumentException("The book has no ending yet");
        };
    }
    private static Component page(String head,String words){
        return Component.literal(head+"\n\n").withColor(0x8f2d43)
            .append(Component.literal(words).withColor(0x31213d));
    }
    static List<Component> pages(Ending e,String name){
        var pages=new ArrayList<Component>();
        pages.add(page(TITLE,"For my mother, Merrin Page.\n\nThree readers lent me the middle.\n\n"+name+" gave me the last line."));
        pages.add(page("I","As a boy I read the ends of books first. My mother gave me a book with the last page cut out. I carried it about for thirty years."));
        for(int i=0;i<3;i++){
            var v=STOCK[i];
            var sample=v.sample(v.match);
            pages.add(page(sample.title,sample.page));
            pages.add(page(FeatherFolk.get(11+i*2).name(),v.again));
        }
        pages.add(page("The last name","The only one on her list who still needed a book was me. I went to give her this one. Halfway through she asked me to start again."));
        pages.add(page("With the windows open",last(e)));
        pages.add(page("In her hand","The list was on the back of the page she'd cut out. She's crossed me off now.\n\nOn the other side I've started my own.\n\nMerrin Page"));
        return List.copyOf(pages);
    }
    static WrittenBookContent copy(Ending e,String name){
        return new WrittenBookContent(Filterable.passThrough(TITLE),BY,0,
            pages(e,name).stream().map(Filterable::passThrough).toList(),true);
    }
    public static ItemStack bind(Ending e,String name){
        var result=new ItemStack(Items.WRITTEN_BOOK);
        result.set(DataComponents.WRITTEN_BOOK_CONTENT,copy(e,name));
        return result;
    }
}
