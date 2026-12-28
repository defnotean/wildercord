package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.SectCast;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.cooking.SchoolDish;
import dev.wildercord.folk.FolkTalk.Page;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;

/** Two strings of folded letters. The last red and the last blue from
 * each school keep their writer even when the address book changes. */
public record LampLetters(List<Fold> letters) {
    static final int FIRST=20,ANSWER=52;
    public record Fold(int school,int seat,int campus,boolean blue) {
        static final Codec<Fold> CODEC=RecordCodecBuilder.create(i->i.group(
            Codec.intRange(0,15).fieldOf("school").forGetter(Fold::school),
            Codec.intRange(0,20).fieldOf("seat").forGetter(Fold::seat),
            Codec.INT.fieldOf("campus").forGetter(Fold::campus),
            Codec.BOOL.fieldOf("memory").forGetter(Fold::blue)).apply(i,Fold::new));
        public String name(){return SectCast.at(seat).nameIn(campus);}
        public String letter(){return wish(SectCast.at(seat),blue);}
        String title(){return name()+"   ·   "+SchoolDish.of(school).hall()+(blue?"   ·   Memory":"   ·   Wish");}
        String answer(){return reply(SectCast.at(seat),blue);}
    }
    public LampLetters{letters=List.copyOf(letters);}
    static final LampLetters EMPTY=new LampLetters(List.of());
    static final Codec<LampLetters> CODEC=Fold.CODEC.listOf(0,32).xmap(LampLetters::new,LampLetters::letters);
    private static final class Data {
        static final AttachmentType<LampLetters> MAIL=AttachmentRegistry.create(Wildercord.id("paper_letters"),
            b->b.persistent(CODEC).copyOnDeath().syncWith(ByteBufCodecs.fromCodec(CODEC),AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    static void init(){Data.init();}
    public static LampLetters of(Player p){return p.getAttachedOrElse(Data.MAIL,EMPTY);}
    /** Most recent colour for each of the sixteen lamps. */
    public int memories(){
        int n=0;
        for(int i=letters.size()-1;i>=0;i--){
            var f=letters.get(i);
            if(f.blue)n|=1<<f.school;
            else n&=~(1<<f.school);
        }
        return n;
    }
    LampLetters add(Fold f){
        if(!letters.isEmpty() && letters.getFirst().equals(f))return this;
        var list=new ArrayList<>(letters);
        list.removeIf(a->a.school==f.school && a.blue==f.blue);
        list.addFirst(f);
        return new LampLetters(list);
    }
    static void keep(ServerPlayer p,SectMember m){
        var list=of(p);
        var after=list.add(new Fold(m.school(),m.seat(),m.campus(),m.lantern()<0));
        if(list!=after)p.setAttached(Data.MAIL,after);
    }
    static int read(ServerPlayer p){
        var letters=of(p).letters;
        if(letters.isEmpty())return TwinWindows.read(p);
        var f=letters.getFirst();
        Daybreak.say(p,f.title()+"   "+f.letter());
        Daybreak.say(p,"Willa and Bryn keep the other lights by the two fountains.");
        return 1;
    }
    Page turn(int n){
        boolean answer=n>=ANSWER;
        int i=n-(answer?ANSWER:FIRST);
        if(i<0 || i>=letters.size())return GlassVoice.next("That light isn't here yet.",0);
        var f=letters.get(i);
        var options=new ArrayList<dev.wildercord.folk.FolkTalk.Choice>();
        options.add(answer?ask("Read that again.",FIRST+i):ask("What did you tell them?",ANSWER+i));
        if(letters.size()>1)options.add(ask("Another light.",FIRST+(i+1)%letters.size()));
        if(letters.size()>2)options.add(ask("Go back a light.",FIRST+Math.floorMod(i-1,letters.size())));
        options.add(ask("Something else.",0));
        return new Page(Component.literal(f.title()+"   "+(answer?f.answer():f.letter())),List.copyOf(options),0);
    }
    /** Red bears a wish, blue a small memory to send the sisters. */
    public static String wish(SectCast who,boolean blue){
        return switch(who){
            case NOVICE -> blue?"I slept in my boots on the first night. Just in case I had to run home.":
                "I'd like to go a whole day without apologising to my sword.";
            case COPYIST -> blue?"I copied the rules on the back of my hand. Then it rained.":
                "I want to write one page that someone keeps in a pocket till the corners go soft.";
            case ORCHARD -> blue?"When we came here the apple tree and I were the same height.":
                "Send a frost warning. The first blossoms are open and I'm out of blankets.";
            case SPRINTER -> blue?"We had to run the wall in pairs. I learnt to hear when the other person was tired.":
                "I'd like someone to beat me to the gate. Just once. You free tomorrow?";
            case VOTARY -> blue?"I rang the little bell by accident. Six people turned up in slippers.":
                "I want the courage to tell them I don't know the second verse.";
            case RUNNER -> blue?"The first letter I carried here was for me. Mother wanted to know how long it took.":
                "I wish there was a letter waiting every time I opened the bag.";
            case SLEEPER -> blue?"In winter the sun reaches my pillow just after the first lesson.":
                "One morning when everyone can sleep as long as they need. Even the cooks.";
            case DANCER -> blue?"I had bells on my ankles before I could walk. You could always find me.":
                "I want to learn that step the lion does right before it leaps.";
            case HERBALIST -> blue?"Someone here presses flowers in the injury ledger. I leave a space for them now.":
                "A summer when everything in the medicine garden gets to flower.";
            case WANDERER -> blue?"I still count the turns between here and the pass when I can't sleep.":
                "Next year I'd like to leave by a gate I've never used.";
            case ANGLER -> blue?"The biggest fish in the pond knows my shadow. We eat our lunches together.":
                "I'd like the pond to be deep enough for that bird to see the whole sky.";
            case READER -> blue?"I used to put a different ending in every copy. One came back with a better one.":
                "A room with a window seat wide enough for two people and a book.";
            case INTERMEDIATE -> blue?"My first pupil gave me a bruise shaped like a pear. I was proud for a fortnight.":
                "Let me teach one thing exactly as well as it was taught to me.";
            case INNER -> blue?"There are two sets of footprints on the inside of the gate. We stood guard in wet paint.":
                "I'd like a reason to draw this sword that ends with everybody laughing.";
            case RINGER -> blue?"I heard the bells across the water once. There was a pause where ours would fit.":
                "One clear night. I want to try answering High Bell from here.";
            case SENTINEL -> blue?"I knew you were coming. The birds by the lower stair get up in a certain order.":
                "A quiet watch and someone with a kettle at the end of it.";
            case INSTRUCTOR -> blue?"My teacher broke a practice post and blamed the wind. I tell the same lie now.":
                "One student who asks why before they do exactly what I say.";
            case ELDER -> blue?"I've seen those two lights before. I helped put the first one in the sill.":
                "When my hands get too stiff to fold the wings, will you come back and do it for me?";
            case ARCHIVIST -> blue?"I found a crane pressed between two maps. It remembered every fold.":
                "A map with room in the margin for the people who showed us the way.";
            case SWEEPER -> blue?"The first snow looked clean enough to leave alone. We had the day off.":
                "A wind that blows the leaves into a pile for once.";
            case GARDENER -> blue?"I planted bulbs under the broken paving. Now nobody wants to fix it.":
                "I want the next person who waits at the gate to have a little shade.";
        };
    }

    static String reply(SectCast who,boolean blue){
        return switch(who){
            case NOVICE -> blue?"So did I. My sister stuffed wool in the toes so my boots would last another year.":
                "My first teacher made me give mine a name. We still have words now and then.";
            case COPYIST -> blue?"We use lampblack and a drop of oil. It'll survive a rainstorm. And three baths.":
                "There's a shopping list in my coat from our father. Two eggs. Flour. The fold has almost worn through.";
            case ORCHARD -> blue?"How tall is the tree now? I can picture the child. I'd like to see the apples.":
                "Strip the winter lining from the curtains. I'll sew it back in myself, come autumn.";
            case SPRINTER -> blue?"Keep the slower pace. One winter it'll be your breath they're listening for.":
                "Ask the girl with the fish pole. I've seen her outrun the west gate as it closes.";
            case VOTARY -> blue?"Six? The school has gone quiet. I woke the whole dormitory with one sneeze.":
                "I wrote the words inside this fold. Check the last line. We sang it differently at home.";
            case RUNNER -> blue?"Remind me to write to your mother. That's a very good idea.":
                "I've put one inside the other. No opening the second till tomorrow.";
            case SLEEPER -> blue?"Trade places with the early riser. That sliver of sun is worth three good blankets.":
                "We tried it one morning. Father made soup for breakfast. Nobody was sorry.";
            case DANCER -> blue?"My sister wore one. We could tell when she was up to something because the house went quiet.":
                "Watch Ivy's back foot. It goes still for the length of a breath.";
            case HERBALIST -> blue?"There used to be a violet on the page with my name. Please check if it's still blue.":
                "Leave a little bed untended. There's a flower in ours I've never seen in the books.";
            case WANDERER -> blue?"I count the roof beams. There's one in the middle I can never quite see.":
                "Try the gate with the green tiles. Bring an empty basket on market days.";
            case ANGLER -> blue?"Mine knows the sound of my shoes. I have to walk barefoot to surprise him.":
                "Try it at dusk. Even a cup of water can hold a star.";
            case READER -> blue?"I'm enclosing three pages. Please be kind to the youngest brother in this version.":
                "Put your feet up on the sill. There's always room for one more that way.";
            case INTERMEDIATE -> blue?"A pear! My first was a little purple map of the salt road.":
                "You already have. Your pupil wrote to us on the back of the same sheet.";
            case INNER -> blue?"They've paved that bit three times. Somebody keeps putting the prints back.":
                "We have a birthday cake here that needs cutting. A very large one.";
            case RINGER -> blue?"We heard you. Next time leave us one more beat. The rope's a little stiff in the damp.":
                "Listen after the market closes. There's a moment when both bridges go still.";
            case SENTINEL -> blue?"Do they still start with the two little brown ones under the eave?":
                "There's tea in the bottom fold. Don't let the kettle boil twice.";
            case INSTRUCTOR -> blue?"We patched the post. Your teacher paid for it in pears.":
                "Try teaching my sister. She'll ask you before you've finished the first word.";
            case ELDER -> blue?"I know. We found your initials in the wood when we painted the sill.":
                "Keep a space for us. You can tell us where to make the first crease.";
            case ARCHIVIST -> blue?"I've drawn round the wings. If you lose the folds we can start again.":
                "Start with the names and put the roads in last. That's how we found each other.";
            case SWEEPER -> blue?"The first snow at home lasted half an hour. We still took the day.":
                "Ask the kite boy for a little of his wind. Tell him I said a LITTLE.";
            case GARDENER -> blue?"We left a loose stone for you by the east window. Come in spring.":
                "Try a plum tree. The blossoms come before the leaves. That's when the waiting is hardest.";
        };
    }
}
