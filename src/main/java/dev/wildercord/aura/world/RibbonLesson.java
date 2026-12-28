package dev.wildercord.aura.world;

import dev.wildercord.Wildercord;
import dev.wildercord.world.sites.oathhold.EighthTurn;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** Four responses to a friend using the turns the visitor picked up at
 * the inn. The guest's original position is the middle of the step.
 * Crouching or rising on cue lets them stay on narrow paths. */
public final class RibbonLesson {
    public static final int LEAD=31,BEAT=54,FINISH=LEAD+4*BEAT;
    public enum Step {
        LEFT("Step left"),RIGHT("Step right"),BOW("Crouch"),SPRING("Jump");
        public final String instruction;
        Step(String words){instruction=words;}
        boolean accepts(double along,double rise,boolean down,boolean airborne){
            return switch(this){
                case LEFT->!down && !airborne && along<-.383;
                case RIGHT->!down && !airborne && along>.383;
                case BOW->down && !airborne;
                case SPRING->airborne && rise>.382;
            };
        }
    }
    private static final String[] SCORES={"LRJB","RBLJ","JLRB","BLRJ","JLBR","BRJL","LJBR","RJBL"};
    public record Start(long first,int style){
        public int round(long now){return (int)clamp(floorDiv(now-first,BEAT),-1,4);}
        public Step cue(int i){
            return switch(SCORES[style].charAt(floorMod(i,4))){
                case 'L'->Step.LEFT;
                case 'R'->Step.RIGHT;
                case 'J'->Step.SPRING;
                default->Step.BOW;
            };
        }
        public long beat(int i){return first+(long)i*BEAT;}
    }
    private static final class Data {
        static final AttachmentType<Start> DANCE=AttachmentRegistry.create(Wildercord.id("shared_turn"),
            b->b.syncWith(StreamCodec.composite(ByteBufCodecs.VAR_LONG,Start::first,ByteBufCodecs.VAR_INT,Start::style,
                Start::new),AttachmentSyncPredicate.all()));
        static void init(){}
    }
    static void init(){Data.init();}
    public static Start pose(SectMember m){return m.getAttached(Data.DANCE);}
    private int hits;
    private final int style;
    private Start start;
    private Vec3 centre,right;
    private float yaw;
    RibbonLesson(int style){this.style=style;}
    private void begin(SectMember m,ServerPlayer guest,long now){
        centre=guest.position();
        var direction=m.position().subtract(centre);
        yaw=(float)toDegrees(atan2(direction.x,-direction.z));
        right=new Vec3(-direction.z,0,direction.x).normalize();
        start=new Start(now+LEAD,style);
        m.setAttached(Data.DANCE,start);
        m.tell(Component.literal(first(m.person())),now+LEAD);
        guest.sendOverlayMessage(Component.literal(EighthTurn.title(style)+"   ·   Stay facing me."));
    }
    int points(){return Integer.bitCount(hits);}
    private boolean finished;
    boolean complete(){return finished;}
    boolean active(SectMember m,ServerPlayer guest,long now){
        if(start==null)begin(m,guest,now);
        if(guest.isPassenger() || guest.isSleeping() || guest.getAbilities().flying || guest.isFallFlying()
            || guest.distanceToSqr(m)>64 || guest.position().distanceToSqr(centre)>12.96 || !guest.hasLineOfSight(m))return false;
        m.getNavigation().stop();
        m.face(yaw);
        m.attend(SectDuty.LISTEN);
        int n=start.round(now);
        if(n<0)return true;
        if(n>=4){
            finished=now==start.beat(4);
            return false;
        }
        var step=start.cue(n);
        long tick=now-start.beat(n);
        if(tick<5){
            m.tell(Component.literal(step.instruction),start.beat(n)+42);
            if(tick==0)guest.sendOverlayMessage(Component.literal((n+1)+" of 4   ·   "+step.instruction));
        }
        if((hits&(1<<n))!=0 || tick<9 || tick>46)return true;
        var across=guest.position().subtract(centre);
        if(!step.accepts(across.dot(right),across.y,guest.isShiftKeyDown(),!guest.onGround()))return true;
        hits|=1<<n;
        m.playSound(SoundEvents.AMETHYST_BLOCK_CHIME,.583F,1.12F);
        guest.sendOverlayMessage(Component.literal("Together   ·   "+points()+" of 4"));
        return true;
    }

    void finish(SectMember m,ServerPlayer guest,long now,boolean complete){
        m.removeAttached(Data.DANCE);
        if(guest.isRemoved() || !guest.isAlive() || guest.level()!=m.level())return;
        if(!complete || start==null || now<start.beat(4) || now>start.beat(4)+5 || points()<3){
            guest.sendOverlayMessage(Component.literal("Try again when there's room. Three of four in step."));
            return;
        }
        boolean shared=Friendship.record(guest,m,Friendship.Part.TURN,points()==4?8:6,0);
        if(shared){
            m.life().improve(65,now);
            m.friends().adjust(m.person().friend(),1);
            m.updateFitness();
        }
        var end=Component.literal(ending(m.person(),shared));
        m.tell(end,now+79);
        guest.sendSystemMessage(m.getName().copy().append("   ").append(end));
        guest.sendOverlayMessage(Component.literal(points()+" in step   ·   "+Friendship.of(guest,m).affinity()+" bond"));
    }
    static String first(SectCast f){
        return switch(f){
            case NOVICE,COPYIST,SLEEPER->"I might have two left feet.";
            case WANDERER,ANGLER,SPRINTER,RUNNER->"Let’s see who keeps up.";
            case ELDER,ARCHIVIST,READER->"It’s been years. Here goes.";
            case DANCER,RINGER->"From the top!";
            case ORCHARD,GARDENER,HERBALIST->"Careful of the flowers.";
            case INTERMEDIATE,INNER,SENTINEL,INSTRUCTOR->"Eyes here. Feet light.";
            case SWEEPER,VOTARY->"I thought you'd never ask.";
        };
    }
    static String ending(SectCast f,boolean shared){
        if(!shared)return "Another turn before supper? I nearly have it.";
        return switch(f){
            case NOVICE->"I counted all the way through without looking down!";
            case COPYIST->"I can draw the whole thing with two strokes of a brush.";
            case ORCHARD->"We did something like that in the packing shed.";
            case SPRINTER->"There’s a little rest in the middle. I like that.";
            case VOTARY->"I’ll take the long way back. My feet want another turn.";
            case RUNNER->"The post can wait just a moment longer.";
            case SLEEPER->"You can wake me for that one.";
            case DANCER->"I’d like to show you the way my mother did the last turn.";
            case HERBALIST->"If you hear me counting at the still, this is why.";
            case WANDERER->"A whole street in four steps. I can hear the inn.";
            case ANGLER->"I had no idea I could jump that high.";
            case READER->"I was wrong. The drawing in the book has the feet backwards.";
            case INTERMEDIATE->"For a moment we had the same shadow.";
            case INNER->"I’m stealing your second step for the next match.";
            case RINGER->"I’ll let the evening bell ring half a beat longer for you.";
            case SENTINEL->"Stand a moment. I think the wall guard saw us.";
            case INSTRUCTOR->"It’s good to be the pupil again.";
            case ELDER->"My husband used to lead. I’d forgotten this part.";
            case ARCHIVIST->"I still have a ticket from the year I went to the inn.";
            case SWEEPER->"See those marks? I’ll sweep around them today.";
            case GARDENER->"Just where my beans would go. I’ll have to leave you a path.";
        };
    }
}
