package dev.wildercord.world.sites.oathhold;

import java.util.List;
import java.util.Locale;
import static java.lang.Math.*;
import static dev.wildercord.world.sites.oathhold.PostFolk.ease;

/** Names run in the same order as the eight walks. A cat keeps the
 * window on its own bank, whether or not anyone has made a friend. */
public enum CatInTheBasket {
    BOBBIN("Bobbin",0xc38157,0x72432e,0xfde1bd,0xaacf67,
        "They told me to tie a bell to the kitten that was unravelling the choir robes. She learned to stop after every third pull. The conductor thought it was the beat.",
        "I owe her an apology. The tenor has been catching his buckle on the hem. She's been trying to pull it free.",
        "a loop of purple thread unwinds across the pillow."),
    PITH("Pith",0xf59635,0xac4517,0xffe3ae,0x4fe4be,
        "The jam jars are all upside down. Pith can take a lid off with his teeth, but he can't turn a jar over. So far.",
        "He taught the twins to turn the jars for him. They get a spoonful each. He just wants the paper underneath.",
        "there's a little wax seal beside your head."),
    SPARK("Spark",0x414453,0x232031,0xff9246,0xffdb59,
        "Spark used to follow the smith home, stepping in his footprints. When his leg went bad she started making him stop at every bench.",
        "He's back on his feet. Still sits down when she tells him to. I went out today and found the two of them asleep in the sun.",
        "a worn copper coin is tucked under the blanket."),
    PLUM("Plum",0xa18d99,0x645369,0xfde3dc,0xa4fcff,
        "We thought she was stealing plums. Then we found the pile of stones she'd made round a loose floorboard, each one lined up like a tooth.",
        "The little stones rattle when anyone steps on that board. Plum sleeps in the cellar now. Nothing gets past her.",
        "a purple sprig catches in the blanket."),
    MARGIN("Margin",0xf4ead7,0x534b66,0xfff9ef,0x5bbdf5,
        "A scholar asked me to keep him off her desk. Two days later she sent for him. Without a paw to hold her place she kept reading the same page.",
        "She added him to the title page. Margin, assistant to the translator. I saw the print myself.",
        "you find a folded scrap of clean paper."),
    KNOT("Knot",0xe0b079,0x6d4633,0xffefd4,0x64dc81,
        "The tower keeper flew a kite in memory of his brother. Knot climbed the line. I was halfway to the roof before I saw he'd already come back down.",
        "We fly a second kite low for him now. He pounces on the shadow. Hasn't once looked up at the string.",
        "a feather turns in the first breath of wind."),
    SKIP("Skip",0x8394a5,0x273748,0xf9f8ea,0x7affce,
        "Skip came off a ship in a basket of clean linen. The ship sailed without her. Now she checks the river from up there every time a mast goes by.",
        "The ship put in yesterday. She let the captain scratch her chin, then climbed straight back into our basket. I think she's chosen.",
        "a scrap of fishing line has a perfect sailor's knot."),
    SORREL("Sorrel",0x693e32,0xe68436,0xffdeb3,0xe7d540,
        "For a week there was a hollow in every new tray of herbs. We made her a bed just the same size. It's growing the best mint in the street.",
        "I set a seed tray beside the stove and left it empty. Guess who's in there. All we needed was the warm spot.",
        "something small and sweet is glowing under the bed.");

    public static final List<CatInTheBasket> ALL=List.of(values());
    public final String name,before,after,present;
    public final int coat,patch,bib,eye;
    CatInTheBasket(String name,int main,int dark,int light,int eyes,String before,String after,String present){
        this.name=name;coat=main;patch=dark;bib=light;eye=eyes;
        this.before=before;this.after=after;this.present=present;
    }
    public WashLane lane(){return WashLane.HOMES.get(ordinal());}
    public String key(){return name.toLowerCase(Locale.ROOT);}
    public int bit(){return 1<<ordinal();}
    public static CatInTheBasket at(int n){return n>=0 && n<8?ALL.get(n):null;}
    public int phase(long t){return floorMod(t+ordinal()*137L,352);}
    public boolean low(long t){int m=phase(t);return m>=147 && m<=262;}
    public record Ride(double along,double lift,double swing,double rest){}
    public Ride ride(double t){
        double x=phase((long)floor(t))+t-floor(t);
        double u=ease(x,12,92)-ease(x,306,350);
        double v=ease(x,88,147)-ease(x,262,309);
        double k=sin(PI*u);
        return new Ride(lane().hand()*(4.24*u-2.12),4.601-.34*k-2.416*v,
            (.018+.14*k+.053*sin(PI*v))*sin(.124*x+ordinal()),v);
    }
}
