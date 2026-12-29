package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.LifeHistory;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.MarketHours.Stop;
import static dev.wildercord.world.sites.oathhold.MarketHours.Stop.*;
import static dev.wildercord.world.sites.oathhold.MarketTalk.Words;

/** A memory can bring its owner back to a familiar place. Only the
 * person who was there gets the private continuation. A seller or
 * performer must be the one actually met, even if names coincide. */
record ReturnVisit(Stop kind,UUID host,BlockPos place,boolean first,boolean finished,
                   OpenPage.@Nullable Reading reading){
    ReturnVisit(Stop kind,UUID host,BlockPos place,boolean first,boolean finished){
        this(kind,host,place,first,finished,null);
    }
    private static @Nullable Stop opening(String s){
        if(s.startsWith("feet of ") || s.startsWith("turn of "))return STAGE;
        return switch(s){
            case "quiet cup","clove in the sleeve"->TEA;
            case "a spare heel","two heels"->BREAD;
            case "paper fold","window light"->WINDOW;
            case "a lull","a brief hello"->COMPANY;
            case "carry your shoes","sketched bridge"->BENCH;
            default->null;
        };
    }
    private static boolean first(String s){
        return s.startsWith("feet of ") || switch(s){
            case "quiet cup","a spare heel","paper fold","a lull","carry your shoes"->true;
            default->false;
        };
    }
    private static @Nullable Stop sequel(String s){
        return switch(s){
            case "scuffed toes","ribbon in the sky"->STAGE;
            case "warm hands","the clove test"->TEA;
            case "company for supper","a quiet evening"->BREAD;
            case "wrapping lesson","sun on paper"->WINDOW;
            case "room for two","a wave at work"->COMPANY;
            case "paired footprints","the signboard bridge"->BENCH;
            default->null;
        };
    }
    static @Nullable ReturnVisit recall(LifeHistory history,long before,@Nullable UUID guest,
                                        @Nullable MarketStop current){
        var memories=history.memories();
        for(int i=memories.size()-1;i>=0;i--){
            var m=memories.get(i);
            if(m.what()!=SHARED || guest!=null && !m.other().equals(guest) || m.when()>=before ||
                    before-m.when()>7L*CityHours.DAY)continue;
            String s=m.subject();
            // Give an unfinished book the same pull as a shared bench.
            // Only the new physical reading can supply its next page.
            if(current==null && OpenPage.unfinished(s))
                return new ReturnVisit(BENCH,LifeHistory.NONE,m.where(),false,false);
            if(current==null && OpenPage.later(s)!=null)
                return new ReturnVisit(BENCH,LifeHistory.NONE,m.where(),false,true);
            var kind=opening(s);
            boolean done=kind==null;
            if(done)kind=sequel(s);
            if(kind==null || current!=null && current.kind()!=kind)continue;
            UUID host=LifeHistory.NONE;
            if(kind==BENCH){
                if(current!=null && !current.place().seat().equals(m.where()))continue;
            }else{
                // A name is not an identity. The visit records the
                // counter or performer at this block before any advice.
                for(int j=i-1;j>=0;j--){
                    var call=memories.get(j);
                    if(call.when()>m.when() || m.when()-call.when()>1210)continue;
                    if(call.what()==MET && call.where().equals(m.where()) &&
                            call.subject().equals(MarketTalk.subject(kind))){
                        host=call.other();break;
                    }
                }
                if(host.equals(LifeHistory.NONE) || current!=null && !current.target().equals(host))continue;
            }
            return new ReturnVisit(kind,host,m.where(),first(s),done);
        }
        return null;
    }
    int bonus(Stop stop,UUID target){
        return !finished && stop==kind && (kind==BENCH || host.equals(target))?19:0;
    }
    String greeting(){
        if(reading!=null)return reading.greeting();
        return switch(kind){
            case STAGE->"You came back! Stand here. I can see the whole turn from this side.";
            case TEA->"Hello again. I got here just as the pot came off.";
            case WINDOW->"You know what made me stop, don't you? Look at the corner of that parcel.";
            case COMPANY->"There you are. I was just calling on our neighbour again.";
            case BREAD->"Look at the crust on this one. I was hoping I'd see you here.";
            case BENCH->finished?"Hello. Move a little closer. We can read from the same page.":
                "I'm glad you're here. I found something else in our book.";
        };
    }
    String question(){
        if(reading!=null)return reading.page().question();
        if(finished)return switch(kind){
            case BENCH->"Read another page?";
            case STAGE->"Another turn?";
            case WINDOW->"Something new on display?";
            case TEA->"One more cup together?";
            case COMPANY->"How's your neighbour?";
            case BREAD->"Where's supper tonight?";
        };
        return switch(kind){
            case BENCH->first?"Did they carry the shoes?":"Any more drawings?";
            case STAGE->first?"Still watching the heels?":"Found the turn?";
            case WINDOW->first?"Tried folding it yet?":"Is it the light?";
            case TEA->first?"Another quiet cup?":"Any more cloves?";
            case COMPANY->first?"Did you catch a lull?":"Did you wave?";
            case BREAD->first?"Ask around again?":"Another quiet supper?";
        };
    }
    Words words(){
        if(reading!=null)return reading.words();
        return switch(kind){
            case BENCH->new Words(finished?
                "You know how this book goes. Half the story is outside the lines. Pick a page for us.":
                (first?"You were right about the promise. ":"That broken bridge you spotted turns up again. ")+
                    "Look. Two pages stuck together where the water dried.",
                "Hold them to the light.","Check the other margin.",
                "Two sets of bare footprints, side by side. They made it across!",
                "There's a little bridge made out of signboards. See the name of the inn upside down?");
            case STAGE->new Words(finished?
                "I like watching it with you. Nobody else sees the little things. Quick, which bit?":
                (first?"I've been practising that heel turn. ":"I tried to keep looking up. ")+
                    "Yesterday I walked straight into a barrel.",
                "Keep both feet planted.","Look up together.",
                "Very funny. See my toes? That's what a barrel does to a good pair of boots.",
                "There! For half a breath I feel as if my own feet might lift off the ground.");
            case TEA->new Words(finished?
                "Have a minute? It's the good pot today. I could stay till my hands thaw.":
                first?"I waited for the leaves to settle, like you said. Found a whole clove at the bottom.":
                    "I kept my sleeves rolled up this time. Go on, guess what's in the bottom of the cup.",
                "Just warm your hands.","Another clove?",
                "Good idea. Let's leave it there and listen to the street for a bit.",
                "You'd think so. A little twist of orange peel. Smell that?");
            case WINDOW->new Words(finished?
                "A new parcel every time we pass. Where would you put the last crease?":
                first?"I tried that fold. I can do all the corners except the one under the string.":
                    "I came back to see it in a different light. One corner still catches it.",
                "Watch the thumb.","Look along the fold.",
                "Oh, I see! Fold it over a finger, then pull the finger out. I've been fighting the string.",
                "That bright line moves when you do. Isn't it lovely?");
            case COMPANY->new Words(finished?
                "Good to see you both in one place. Have we time to stop a little?":
                first?"I waited for a quiet moment, like you said. It's harder than it looks.":
                    "I thought of what you said about a little wave. Here we are and my hand's in my pocket.",
                "Stay for a bit.","A wave will do.",
                "Let's stand a little way back. There's room for both of us.",
                "There. One hand out of my pocket. That was the hard part.");
            case BREAD->new Words(finished?
                "Look at the size of this one. What would you do with the second heel?":
                first?"You suggested I ask upstairs. I've got another loaf today. I'm thinking about it.":
                    "You understood about wanting a quiet supper. I can't quite decide tonight.",
                "See who's up for company.","Have the evening to yourself.",
                "I'll ask if I catch someone from my landing. I can already hear the argument over the crust.",
                "Then I can put my feet up. And eat the heel first for once.");
        };
    }
    String memory(int choice){
        if(reading!=null)return reading.page().memory(choice);
        return switch(kind){
            case STAGE->choice==1?"scuffed toes":"ribbon in the sky";
            case TEA->choice==1?"warm hands":"the clove test";
            case WINDOW->choice==1?"wrapping lesson":"sun on paper";
            case COMPANY->choice==1?"room for two":"a wave at work";
            case BREAD->choice==1?"company for supper":"a quiet evening";
            case BENCH->choice==1?"paired footprints":"the signboard bridge";
        };
    }
    static @Nullable String later(String s){
        return switch(s){
            case "scuffed toes"->"Watch your feet. I still have a scuff on each boot from trying that turn.";
            case "ribbon in the sky"->"I got that floating feeling again. You were right to tell me to look up.";
            case "warm hands"->"I could do with another few minutes like those, warming my hands on a cup with you.";
            case "the clove test"->"I thought of you when I smelled orange peel. Still guessing cloves?";
            case "wrapping lesson"->"You taught me a good trick with that fold. Keep a finger under the string.";
            case "sun on paper"->"There goes that little line of sunlight again. Remember the parcel in the window?";
            case "room for two"->"I liked having you along when I called on my neighbour.";
            case "a wave at work"->"Sometimes a wave is plenty. You helped me see that.";
            case "company for supper"->"You always think of the people who might be eating on their own.";
            case "a quiet evening"->"You knew when I needed an evening to myself. I appreciate that.";
            case "paired footprints"->"I keep thinking about those two sets of footprints we found between the pages.";
            case "the signboard bridge"->"Every upside-down sign makes me think of that little bridge we found in the margin.";
            default->OpenPage.later(s);
        };
    }
}
