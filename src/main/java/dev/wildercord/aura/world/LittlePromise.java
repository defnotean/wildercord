package dev.wildercord.aura.world;

import dev.wildercord.world.sites.oathhold.CampBook;
import dev.wildercord.world.sites.oathhold.WildCamp;
import java.util.Locale;

/** A small, personal reason to look for the wagons. The preference is
 * stable for this particular person at their own school. What happened
 * that evening belongs to the visitor who brought them to the fire. */
final class LittlePromise {
    private LittlePromise(){}
    static WildCamp favourite(SectCast who,int campus){
        return WildCamp.ALL.get(Math.floorMod(who.ordinal()*5+Integer.rotateRight(campus,5)+campus,6));
    }
    static String animal(WildCamp c){return c.kind.toLowerCase(Locale.ROOT);}
    static String reason(SectCast who){
        return switch(who){
            case NOVICE->"The first night I slept here I drew it on my palm. I kept my fist shut till morning.";
            case COPYIST->"There’s one in the margin of every page I copy. Look inside the O of Oathhold.";
            case ORCHARD->"Grandad saw one out by the well. He’d make me kneel in the grass and show me exactly where.";
            case SPRINTER->"It’s the way it starts to move. I keep trying to find the instant before you see it go.";
            case VOTARY->"When the lamps go out I can still see its shape on the shrine wall.";
            case RUNNER->"I used to carry a picture in my shoe. By the third crossing it was all blue.";
            case SLEEPER->"My sister stitched one on my pillow. I’ve worn the thread away where its face was.";
            case DANCER->"My very first dance was about one. The whole village had to guess. Nobody got it.";
            case HERBALIST->"We found one in a woodcut, pressed in with the thyme. It still smelled of summer.";
            case WANDERER->"I followed one off the path. That’s how I found the first stone on the way up here.";
            case ANGLER->"I saw its reflection once. When I turned round there was only a little ring on the river.";
            case READER->"There’s a tale that ends just as it turns up. The last page is missing. That still bothers me.";
            case INTERMEDIATE->"I painted one on my old wooden guard. I’ve been meaning to do the same on the steel.";
            case INNER->"I have a ridiculous little carving of one. It was in my sleeve the day I passed.";
            case RINGER->"At home there’s one cast into the bell. I used to put my thumb on it and feel it sing.";
            case SENTINEL->"There’s a chalk drawing on the underside of the gate. I touch it before I start my watch.";
            case INSTRUCTOR->"I tried to teach the little ones its movement. They laughed so hard we had to sit down.";
            case ELDER->"My oldest friend sent me a drawing. He knew I’d know where he was from that alone.";
            case ARCHIVIST->"I found three accounts of how it moves. Three completely different accounts.";
            case SWEEPER->"There was a picture on the bottom of my bowl. I’d finish every grain to see it.";
            case GARDENER->"The children made one out of sticks and leaves. I water it with the rest.";
        };
    }
    static String here(SectCast who){
        return switch(who){
            case NOVICE->"Look. I’m doing it again. I’ve still got my fist shut.";
            case COPYIST->"Sit a little closer. I think we’d both fit in the O.";
            case ORCHARD->"Down here, on your knees. This is how he showed me.";
            case SPRINTER->"There! I felt myself start before it did.";
            case VOTARY->"Watch the wall behind you. See the other little one?";
            case RUNNER->"Make me a copy? I’ve got a dry place for it this time.";
            case SLEEPER->"My sister got the eyes just right.";
            case DANCER->"Oh. I’ve been turning the wrong way all these years.";
            case HERBALIST->"Funny. I can smell the thyme again.";
            case WANDERER->"I very nearly followed it. Old habits.";
            case ANGLER->"You were looking at it. I was looking at you.";
            case READER->"I think I know what’s on that missing page.";
            case INTERMEDIATE->"Lend me a coal. I want to get it down while I remember.";
            case INNER->"Here. Hold my carving up beside it. Awful, isn’t it?";
            case RINGER->"Feel that sound? Just under your thumb.";
            case SENTINEL->"Stay a little longer. I don’t want to take the next watch alone.";
            case INSTRUCTOR->"It’s in the feet. I’ve been teaching them the hands.";
            case ELDER->"I think I know what to write back to him.";
            case ARCHIVIST->"All three of them were wrong. Hold this end of the paper.";
            case SWEEPER->"I wonder if the kitchen still has that old bowl.";
            case GARDENER->"The children are going to need more willow.";
        };
    }
    static boolean tonight(Friendship.Memory b,long day){
        return day==b.lastDay() && (b.today()&(1<<Friendship.Part.WISH.ordinal()))!=0;
    }
    static String answer(SectCast who){
        return switch(who){
            case NOVICE->"Now when I open my hand, I can see us both beside it.";
            case COPYIST->"I’ve put a second face inside that O. Yours.";
            case ORCHARD->"I’m going to write to Grandad. I know exactly what he meant.";
            case SPRINTER->"I took half a step off my start this morning. I’ll race you to the gate.";
            case VOTARY->"Tonight I’ll light a second lamp for you.";
            case RUNNER->"I put the new drawing in my hat. Let’s see how far it goes.";
            case SLEEPER->"I told my sister the eyes were right. She’s promised to sew them back in.";
            case DANCER->"I’ve changed the last turn. They’ll get it this time.";
            case HERBALIST->"I pressed a little thyme in the page where we saw it. You’ll know which one.";
            case WANDERER->"When I go back down, I’ll leave a little mark on that first stone for you.";
            case ANGLER->"You should’ve seen your face in the firelight. I’m glad I looked up.";
            case READER->"I’ve written the last page. Want to know how it ends? We get home.";
            case INTERMEDIATE->"I got the paint out. It’s on my good guard now.";
            case INNER->"I took my carving out of my sleeve. It sits in the window where the others can see.";
            case RINGER->"When the bell goes tonight, the first little tap is for us.";
            case SENTINEL->"I’ve added your name to the chalk. You’re on watch with me now.";
            case INSTRUCTOR->"I tried again with the children. They remembered the feet this time.";
            case ELDER->"I’ve started a letter. I’ll tell him who brought me to the fire.";
            case ARCHIVIST->"I’ve filed a fourth account. Two witnesses. Sign here, if you would.";
            case SWEEPER->"I found the bowl. I think I’ll bring it next time.";
            case GARDENER->"I gave the children some willow. Next spring their little creature might sprout.";
        };
    }
    static String moment(WildCamp c){
        return switch(c){
            case STAG->"Did you see it bow? The light came down with it.";
            case HARE->"One ear heard me laugh. Look at the other one.";
            case HEDGE->"It’s coming out again. Keep very still.";
            case MOTH->"I can see the fire through its wings.";
            case FOX->"That last spark was the tip of its tail.";
            case MOSS->"The flowers are nodding to us.";
        };
    }
    static String ask(SectCast who,int campus,CampBook b,boolean kept){
        if(kept)return answer(who);
        var c=favourite(who,campus);
        String name=animal(c);
        if(!b.started())return "I’d like to see a "+name+". The wagons at the gates in Oathhold lend out sketchbooks. Could you find one?";
        if(b.done(c))return "You’ve seen a "+name+"? Let’s go for a walk. Invite it to lead, then crouch and touch a lit campfire with your empty hand.";
        if(b.get(c)!=null)return "You got a "+name+"! Show the naturalist at "+c.house+" by the "+c.gate()+" gate. Will you bring it back here?";
        return "I’d love to see a "+name+". "+c.study();
    }
}
