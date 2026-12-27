package dev.wildercord.world.sites.oathhold;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import static java.lang.Math.*;

/** Each pane belongs to one existing story. Read the same progress and
 * directions as its residents. No second copy of a quest, no lost steps
 * when a player first opens the Register halfway through a journey. */
public enum LanternStory {
    DAWN("morning","Buy Back the Morning","Kit",
        "Seven little boats came home at dawn. The pay book says six. Kit knows the signal for a boat in trouble.",
        "Rusk follows the scent of the blanket. Go back to the black hound and ask Blue Jo about a friend on the road.",
        "I kept Len's name out of the song. I still had to write it somewhere. Look under the first bench on the pier.",
        "They rang all six hours for Len. I had to draw a little dog on the score to show the band where to let Rusk in."),
    KITE("kite","The First Laugh","Nim",
        "Miri drew something on the bottom of a rescue boat. A sailor is about to set foot on his old pier for the first time.",
        "A carp kite of your own. Take paper and string to Nim at the south loft for a replacement or a different sail.",
        "The first time it went up, everyone said it looked just like a fish. So I put a pair of boots on the next one.",
        "A blue fish got caught in the rigging at lunch. The whole crew took turns trying to make it laugh."),
    WHEEL("tickets","Two Tickets","Hedda",
        "A woman in a red coat keeps an empty seat on the Wheel of Hours. Someone in the pottery knows who it was for.",
        "Free rides between the post lamps you have visited. Look beside the red striped desks in the sixteen squares.",
        "We turned the handle so slowly he could read the names on the boats. All the way round he held my sleeve.",
        "You should have heard the bell. We went round a second time just to hear it from the other side."),
    WHALE("tide","The Whale That Carried a Street","Perrin",
        "An old book gets wet every night. Follow the footprints from the star dial to the great organ by the sea.",
        "Blow the conch under open sky. There is room for two. Ask Perrin to change the journey or replace a lost shell.",
        "There are two dents in my roof where she put her feet. I was told to fix them. I put a window there instead.",
        "I went down to where the old street ought to be. There are flowers on the sill. The fish have been tending them."),
    WEDDING("wedding","A Wedding for Seven Streets","Vera",
        "Vera left a space in the cloth for a street that disappeared. Find the last seven people who lived there.",
        "Set out the wedding lantern to eat with a friend. Crouch and use it to choose who comes. Ivo can dress a new lantern.",
        "I put the shoes out to air this morning. There was a spoon in one of them. I have no idea whose.",
        "We opened one letter a day. On the eighth morning we both got up early and wrote back."),
    RAIN("rain","First Rain","Rei",
        "Min drew her father's house from memory. The roof is still out there somewhere, much higher than the lighthouse.",
        "Water a field with the Pocket Monsoon or call your rainfish outdoors. Dive for speed and pull up to climb.",
        "I took another pot up to Tam. I took a hundred pots back. I have never carried an orchard in my pockets before.",
        "Tam asked for the window seat on the way home. I had to give him mine. Next time you come up I'll show you his hat."),
    LINE("line","Thirty Knots Short","Hett",
        "Hett found a piece missing from the line used to measure the harbour. The man who cut it was her father.",
        "Touch the hanging lamps for a lift. Use a compass to travel between visited bells. Six tram stamps buy breakfast every day.",
        "The chart is right now. A hand I know came in to check it. He bought me a pear and we sat with our feet over the edge.",
        "They wrote his whole name on the car. I watch it go past the window. He always said he wanted to see the city."),
    GLASS("glass","The Seventh Pane","Nell",
        "The dragon has lost a note. Play the diamonds at the forge, then bring the owl stories from eight roads beyond the walls.",
        "Each day the middle hammer can mend gear. The atlas can guide you to schools and bring you back to the city.",
        "At first I thought the house would feel empty with all the lamps upstairs. Then I looked out at the light on the road.",
        "The fire went out before I woke, but the house was lit. I left a stool by the hearth for your next visit."),
    OARS("boats","The Twenty-Eighth Name","Ada",
        "The list runs to twenty-seven. Ada remembers another pair of hands on the oar. Race the four locks for the missing name.",
        "Look at open water and use /adventurer boats sail. Your paper swan seats two. Eight at every lock earns a crown.",
        "I tried to write all the names on the boat. One each side, then two each side. I have ordered a longer boat.",
        "We set the last light on the water at dusk. By morning there was one in every window on the other bank."),
    SILK("masque","The Thirteenth Place","Iona",
        "Each coat has thirteen pockets. Each dragon has twelve dancers. The wages for the last place go under the abbey door.",
        "A shoulder dragon guards you on the road. Use /adventurer masque call to tuck it away or call it back.",
        "I found a petal between the organ keys. The gardener swears we have never grown marigolds at the abbey.",
        "I heard rain on the roof halfway through the lesson. One little cloud had followed the blue silk indoors.");

    public static final List<LanternStory> ALL=List.of(values());
    public final String key,title,writer,invitation,gift;
    private final String quiet,loud;
    LanternStory(String key,String title,String writer,String invitation,String gift,String quiet,String loud){
        this.key=key;this.title=title;this.writer=writer;this.invitation=invitation;
        this.gift=gift;this.quiet=quiet;this.loud=loud;
    }
    public String reply(boolean other){return other?loud:quiet;}
    public int bit(){return 1<<ordinal();}
    public boolean in(int flags){return (flags&bit())!=0;}

    int page(ServerPlayer p){
        return switch(this){
            case DAWN->Daybreak.pages(p);
            case KITE->FirstLaugh.pages(p);
            case WHEEL->PennyPost.pages(p);
            case WHALE->Sounding.pages(p);
            case WEDDING->BlueThread.pages(p);
            case RAIN->FirstRain.pages(p);
            case LINE->CrossingBook.ink(p);
            case GLASS->SeventhPane.ink(p);
            case OARS->RiverNames.card(p);
            case SILK->RunningSilk.page(p);
        };
    }
    boolean finished(int b){
        return switch(this){
            case DAWN->(b&Daybreak.PAID)!=0;
            case KITE->(b&FirstLaugh.GIFT)!=0;
            case WHEEL->(b&PennyPost.PAID)!=0;
            case WHALE->(b&Sounding.GIFT)!=0;
            case WEDDING->(b&SevenStreets.KEEPSAKE)!=0;
            case RAIN->(b&RainLog.CAN)!=0;
            case LINE->(b&CrossingBook.ANSWER)!=0;
            case GLASS->(b&SeventhPane.END)!=0;
            case OARS->(b&RiverNames.NAME)!=0;
            case SILK->SilkRoad.dragon(b)!=0;
        };
    }
    boolean other(int b){
        return switch(this){
            case DAWN->(b&Daybreak.OPEN)!=0;
            case KITE->(b&FirstLaugh.WAVE)!=0;
            case WHEEL->(b&PennyPost.LOUD)!=0;
            case WHALE->(b&Sounding.DIVING)!=0;
            case WEDDING->(b&SevenStreets.PRIVATE)!=0;
            case RAIN->(b&RainLog.HOME)!=0;
            case LINE->(b&CrossingBook.NAMED)!=0;
            case GLASS->(b&SeventhPane.HEARTH)!=0;
            case OARS->(b&RiverNames.LIGHTS)!=0;
            case SILK->SilkRoad.dragon(b)>0;
        };
    }
    StreetNote note(int b,int night,int x,int y,int z){
        return switch(this){
            case DAWN->Daybreak.noteFor(b);
            case KITE->FirstLaugh.noteFor(b);
            case WHEEL->PennyPost.noteFor(b);
            case WHALE->Sounding.noteFor(b,night);
            case WEDDING->BlueThread.noteFor(b);
            case RAIN->FirstRain.noteFor(b,abs(x-FigIsland.X)<61 && abs(z-FigIsland.Z)<58 && y>=FigIsland.DECK-11);
            case LINE->{
                var a=CrossingBook.clue(b);
                yield new StreetNote(a.x(),a.y(),a.z(),a.hint());
            }
            case GLASS->glass(b);
            case OARS->race(b,x,z);
            case SILK->silk(b,x);
        };
    }
    private static StreetNote glass(int b){
        if(SeventhPane.stage(b)<4){
            int k=SeventhPane.due(SeventhPane.stage(b));
            String button=k==0?"left":k==1?"middle":"right";
            return new StreetNote(SeventhPane.hammer(BlockPos.ZERO,k),
                "Stand facing the dragon and touch the "+button+" diamond with an empty hand.");
        }
        if((b&SeventhPane.HESTER)!=0)return new StreetNote(SeventhPane.hammer(BlockPos.ZERO,0),SeventhPane.hint(b));
        int count=SeventhPane.count(b);
        return new StreetNote(SeventhPane.table(BlockPos.ZERO),count==8?SeventhPane.hint(b):
            count+"/8 lamps. Touch the map at the owl's feet. Meet a student or earn a trophy on each road. Touch the map again.");
    }
    private static StreetNote race(int b,int x,int z){
        if(RiverNames.wins(b)==4)return new StreetNote(Season.LEAF.at(BlockPos.ZERO,5,1,18),
            (b&RiverNames.NAME)!=0?"Go back to Ada at the Golden Leap. Tell her how the swan is doing.":
                "Show Ada Hole all four sails on the right bank by the golden carp.");
        Season best=null;
        double dist=Double.MAX_VALUE;
        for(var g:Season.PORTS){
            if(RiverNames.won(b,g))continue;
            double d=hypot(g.x-x,g.z(Season.LINE)-z);
            if(d<dist){dist=d;best=g;}
        }
        return new StreetNote(best.at(BlockPos.ZERO,0,0,Season.LINE),best.name+". Stand on the stripes. Touch gold with an empty hand. Look up and steer sideways. Six lights win.");
    }
    private static StreetNote silk(int b,int x){
        if(SilkRoad.joined(b)){
            if(!SilkRoad.stage(b))return new StreetNote(-3,1,Mummer.ABBEY,"Ask Iona or another singer behind the abbey for the last place.");
            int key=SilkRoad.knot(b)?-SilkRoad.first(b):0;
            return new StreetNote(3*key,1,-671,SilkRoad.dragon(b)==0?
                "Empty hand on the organ. "+RunningSilk.lesson(b):RunningSilk.gift(b));
        }
        int s=x>0?1:-1;
        if(SilkRoad.steps(b,s)==5 || (!SilkRoad.invited(b,s) && SilkRoad.invited(b,-s) && SilkRoad.steps(b,-s)<5))s=-s;
        String name=s<0?"Marigold":"Raincoat";
        if(!SilkRoad.invited(b,s))return new StreetNote(s*20,1,628,
            "At the Exchange fountain ask a dancer to join "+name+". The moving lights will show your part.");
        int i=SilkRoad.steps(b,s);
        return new StreetNote(SilkRoad.mark(BlockPos.ZERO,s,i).above(),
            name+". Walk over light "+(i+1)+" of 5. Keep your feet on the ground.");
    }
}
