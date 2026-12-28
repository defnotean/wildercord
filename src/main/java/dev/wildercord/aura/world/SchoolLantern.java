package dev.wildercord.aura.world;

import dev.wildercord.world.sites.oathhold.CranePassage;
import dev.wildercord.world.sites.oathhold.TwinWindows;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;

/** A paper lantern folded together on campus. The player can still
 * have a normal conversation, even during a visit from High Bell.
 * Only the addressee can open this light. */
final class SchoolLantern {
    private ServerPlayer visitor;
    private long start;
    private boolean spoke,released;
    static boolean invite(SectMember m,ServerPlayer p){
        if(!p.isShiftKeyDown() || !p.getMainHandItem().isEmpty() || !TwinWindows.invited(p,m))return false;
        if(m.lamp.visitor!=null)return true;
        if(!p.isAlive() || p.level()!=m.level() || p.isSpectator() || p.distanceToSqr(m)>32 ||
            !m.hasLineOfSight(p) || !p.hasLineOfSight(m) || CranePassage.flying(p))return true;
        if(!SchoolNews.free(m)){
            p.sendOverlayMessage(Component.literal("Let them finish first. Bring the light back when they're free."));
        }else if(Friendship.of(p,m).affinity()<8){
            p.sendOverlayMessage(Component.literal("Spend some time together first. A familiar face can light a lamp at 8 affinity."));
        }else{
            var a=m.lamp;
            a.visitor=p;
            a.spoke=a.released=false;
            a.start=m.level().getGameTime();
            m.lantern((a.start+1)*(TwinWindows.blue(TwinWindows.score(p))?-1:1));
            m.getNavigation().stop();
            m.attend(SectDuty.STUDY);
            m.playSound(SoundEvents.BOOK_PAGE_TURN,.7F,1.24F);
        }
        return true;
    }
    private void fold(SectMember m){
        visitor=null;
        m.lantern(0);
        m.quiet();
        m.attend(SectDuty.IDLE);
        m.reconsider();
    }
    boolean tick(SectMember m,long now){
        if(visitor==null)return false;
        long t=now-start;
        if(t<0 || t>=153 || visitor.level()!=m.level() || visitor.isRemoved() || visitor.isSpectator() ||
            !visitor.isAlive() || visitor.distanceToSqr(m)>49 || !m.hasLineOfSight(visitor) || m.isInWater() ||
            m.isPassenger() || m.isSleeping() || !TwinWindows.invited(visitor,m) || CranePassage.flying(visitor)){
            fold(m);
            return false;
        }
        m.getNavigation().stop();
        m.getLookControl().setLookAt(visitor,24,19);
        m.attend(t<36?SectDuty.STUDY:t<101?SectDuty.SOCIAL:SectDuty.LISTEN);
        if(!spoke && t>=34){
            spoke=true;
            var text=Component.literal(wish(m.person(),m.lantern()<0));
            m.tell(text,start+120);
            visitor.sendSystemMessage(m.getName().copy().append("   ").append(text));
        }
        if(!released && t>=92){
            released=true;
            m.playSound(SoundEvents.AMETHYST_BLOCK_CHIME,.71F,.99F);
            Friendship.record(visitor,m,Friendship.Part.LANTERN,4,0);
            TwinWindows.reply(visitor,m);
        }
        return true;
    }
    /** Red bears a wish, blue a small memory to send the sisters. */
    static String wish(SectCast who,boolean blue){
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
}
