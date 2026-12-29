package dev.wildercord.world.sites.oathhold;

import static dev.wildercord.world.sites.oathhold.MarketHours.Stop.*;
import org.jspecify.annotations.Nullable;

/** An ordinary break can be enjoyed without taking on a job.
 * Keep the thing the two of you actually noticed for later visits. */
final class MarketTalk {
    private MarketTalk(){}
    static String subject(MarketStop stop){
        return subject(stop.kind());
    }
    static String subject(MarketHours.Stop kind){
        return switch(kind){
            case STAGE->"the turn at the square";
            case TEA->"a cup at the window";
            case BREAD->"bread from the counter";
            case WINDOW->"the window display";
            case COMPANY->"a neighbour's break";
            case BENCH->"reading on the bench";
        };
    }
    static String today(MarketWalk walk){
        var stop=walk.venue();
        if(walk.headingHome() || stop==null)return "I had a few minutes to myself. Time to get back.";
        if(walk.page()!=null)return walk.page().opening();
        if(!walk.atStop())return switch(stop.kind()){
            case STAGE->"I'm hoping to catch "+stop.name()+" before they finish.";
            case TEA->"I need something hot. I'm going to see whether "+stop.name()+" is serving.";
            case BREAD->"I've enough put by for a loaf. I hope "+stop.name()+" has one left.";
            case WINDOW->"I saw something in "+stop.name()+"'s window. I'm going back for a closer look.";
            case COMPANY->"I meant to call on "+stop.name()+" earlier. We keep missing each other.";
            case BENCH->"I want ten quiet minutes to read. I think there's a place over there.";
        };
        return switch(stop.kind()){
            case STAGE->"See "+stop.name()+"? Even when I know it's coming I miss the turn.";
            case TEA->"I came for the tea. Now I'm waiting for the feeling to come back into my fingers.";
            case BREAD->stop.name()+" saved me the one with the cracked crust. You can smell it through the cloth.";
            case WINDOW->"I wonder how "+stop.name()+" makes the cheap things look so inviting.";
            case COMPANY->"I caught "+stop.name()+" at work. I don't get to do this nearly enough.";
            case BENCH->"I've read this page three times. It changes depending on who I think wrote it.";
        };
    }
    static String question(MarketStop stop){
        return switch(stop.kind()){
            case STAGE->"Watch the turn together?";
            case BREAD->"Taking that home for supper?";
            case TEA->"Mind some company?";
            case BENCH->"What's on the page?";
            case WINDOW->"What caught your eye?";
            case COMPANY->"Old friends?";
        };
    }
    record Words(String line,String first,String second,String one,String two) {}
    static Words words(MarketStop stop){
        return switch(stop.kind()){
            case STAGE->new Words("Show me where to look. I can follow the first two steps. Then I lose it.",
                "Watch their feet.","Look up.",
                "Oh! The heel moves before the shoulder. Wait for it. Let's see that again.",
                "There it is. I was watching so hard for a step I missed the whole sweep.");
            case BREAD->new Words("I like the heel best. The trouble with eating alone is that you get both of them.",
                "Ask a neighbour to share.","Have a quiet supper.",
                "I will if I see someone from my landing. It'll be good to hear another voice up there.",
                "Yes. Just me and my two heels. I could do with a little quiet.");
            case TEA->new Words("Stay a little. What do you do with the last mouthful?",
                "Let the leaves settle.","Swallow it. Make a face.",
                "I can wait. Listen to how quiet the street gets between carts.",
                "Ha! Last time I did that I found a clove in my sleeve.");
            case WINDOW->new Words("The plain wrapping. The way the light catches the fold. Reckon it's on purpose?",
                "Somebody took great care.","I think it's the light.",
                "I thought so too. I want to try that fold when I get home.",
                "Then give it a minute. The shadows are moving.");
            case COMPANY->new Words("I want to call more often. I never know when I'm in the way.",
                "Let them set the pace.","A brief hello counts too.",
                "I can wait for a lull. Sometimes it's just nice to have somebody nearby.",
                "I needed to hear that. A wave on the way home, then.");
            case BENCH->new Words("Someone wrote 'Come back by the water' in the margin. A warning or a promise?",
                "A promise. Read on.","A warning. Read it again.",
                "The next line says 'I'll carry your shoes.' A promise, I think.",
                "Oh. There's a little sketch of a broken bridge under the fold.");
        };
    }
    static String memory(MarketStop stop,int choice){
        return switch(stop.kind()){
            case STAGE->(choice==1?"feet of ":"turn of ")+stop.name();
            case TEA->choice==1?"quiet cup":"clove in the sleeve";
            case BREAD->choice==1?"a spare heel":"two heels";
            case WINDOW->choice==1?"paper fold":"window light";
            case COMPANY->choice==1?"a lull":"a brief hello";
            case BENCH->choice==1?"carry your shoes":"sketched bridge";
        };
    }
    static @Nullable String later(String what){
        if(what.startsWith("feet of "))return "I still watch "+what.substring(8)+"'s heels. You were right. That's where the turn starts.";
        if(what.startsWith("turn of "))return "Every time "+what.substring(8)+" turns, I remember you telling me to look up.";
        return switch(what){
            case "quiet cup"->"I could do with another quiet cup like the one we sat over.";
            case "clove in the sleeve"->"I shake my cuffs out before I drink tea now. You'd laugh.";
            case "a spare heel"->"You were the one who suggested I ask somebody upstairs, weren't you?";
            case "two heels"->"Good thing a loaf has two heels, eh?";
            case "paper fold"->"I think I've worked out how that paper was folded.";
            case "window light"->"Do you remember that window? I'd like to see it again at dusk.";
            case "a lull"->"I still think about what you said. Give people time to come to you.";
            case "a brief hello"->"Look who it is. A brief hello counts too, remember?";
            case "carry your shoes"->"I keep thinking about that note in the margin. I'd carry somebody's shoes in a heartbeat.";
            case "sketched bridge"->"I can't stop thinking about that little drawing of a broken bridge.";
            default->ReturnVisit.later(what);
        };
    }
}
