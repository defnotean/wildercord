package dev.wildercord.aura.world;

import dev.wildercord.aura.world.RoadForm.Cut;
import dev.wildercord.aura.world.TrainingNotes.Mark;
import dev.wildercord.aura.world.TrainingNotes.Outcome;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** A controlled point on a partner's jacket. The invitation belongs to
 * one visitor and one pupil. A catch or clean step earns an opening,
 * never a hit. The visitor still has to step in and mark it with Use. */
final class ReturnLesson {
    static final int WAIT=2, WINDOW=23;
    private final ArrayList<Mark> passes=new ArrayList<>(3);
    private int points;
    private Mark previous;
    private boolean advance;
    private long offer;
    private Vec3 feet;
    private double reach;

    /** Three actual calls and a bit for each marked return, kept in the
     * visitor's existing bounded friendship. No unfinished turn persists. */
    record Report(List<Mark> passes,int points){
        Report{passes=List.copyOf(passes);}
        Mark last(){return passes.getLast();}
        boolean closed(){return (points&4)!=0;}
        String key(){
            StringBuilder s=new StringBuilder("return");
            for(Mark m:passes)s.append('/').append(m.cut().name()).append('/').append(m.result().name());
            return s.append('/').append(points).toString();
        }
        static Report parse(String key){
            if(!key.startsWith("return/") || key.length()>96)return null;
            var parts=key.split("/",-1);
            if(parts.length!=8 || parts[7].length()!=1)return null;
            int flags=parts[7].charAt(0)-'0';
            if(flags<0 || flags>7)return null;
            var list=new ArrayList<Mark>(3);
            for(int i=0;i<3;i++){
                var m=Mark.parse("yard/"+parts[1+2*i]+"/"+parts[2+2*i]);
                if(m==null || (flags&(1<<i))!=0 && !opened(m))return null;
                list.add(m);
            }
            return new Report(list,flags);
        }
        String recall(){
            if(points==0)return opened(last())?
                "You had room after "+name(last().cut())+". Next time, use that first step to come back in.":
                "We left off at "+name(last().cut())+". "+help(last());
            int n=Integer.numberOfTrailingZeros(points);
            var first=passes.get(n);
            String way=first.result()==Outcome.PARRY?"turned":"stepped clear of";
            String start=n>0 && passes.get(n-1).cut()==first.cut()?
                "When I repeated "+name(first.cut())+", you "+way+" it":
                "You "+way+" "+name(first.cut());
            return start+" and marked my jacket."+(closed()?" I'll change the opening.":
                " We still have "+name(last().cut())+" to work on.");
        }
    }

    ReturnLesson(Mark mark,Report report){
        previous=mark;
        advance=report!=null && report.closed() && report.last().equals(mark);
    }

    private static String name(Cut move){
        return switch(move){
            case SCYTHE->"my low sweep";
            case ANSWER->"the cut back";
            case PIERCE->"the straight thrust";
            case HEW->"my downward cut";
            case ASCEND->"the rising edge";
            case SWITCH->"the shoulder feint";
            case HEAD->"the overhead cut";
            case BAIT->"that delayed thrust";
            case BELL->"the high guard";
            case RUSH->"my rushing cut";
            case RIPOSTE->"my counter";
            case SNARE->"the hooked cut";
            case WAVE->throw new IllegalArgumentException("ranged lesson");
        };
    }

    /** Pick up an image from the pupil's own story. These are private
     * to the visitor, never broadcast to the rest of the platform. */
    static String credit(SectCast who){
        return switch(who){
            case NOVICE->"My first good throw was luck. Do it with me again tomorrow?";
            case COPYIST->"If I drew the line you took, it would look like a brushstroke.";
            case ORCHARD->"I could have hung an apple on that point.";
            case SPRINTER->"You took that turn like you knew the pass.";
            case VOTARY->"I'm putting a stone down for this one.";
            case RUNNER->"You'd have beaten me to the bridge.";
            case SLEEPER->"That woke me up. One more?";
            case DANCER->"I nearly gave you my aunt's wedding bow.";
            case HERBALIST->"I heard your heel land. That's the sound I want.";
            case WANDERER->"Same place tomorrow? I think I'll stay.";
            case ANGLER->"You could thread a net with a point that steady.";
            case READER->"My brother would have made me read that one twice.";
            case INTERMEDIATE->"Two steps on one board. Did you hear it sing?";
            case INNER->"You knew when to stop. My sleeve thanks you.";
            case RINGER->"I can still feel that last beat in my palm.";
            case SENTINEL->"I'd have shut the gate a moment too late.";
            default->"You stopped in time. Good.";
        };
    }

    static String help(Mark m){
        return switch(m.result()){
            case SET,SHORT->"Come half a step closer. My point has to reach your starting place.";
            case CHECK->"Face my point with your sword drawn. Meet the steel before I reach your sleeve.";
            case OUT->"Stay near me. A small step is enough.";
            default->m.advice();
        };
    }
    static boolean opened(Mark mark){
        return mark.result()==Outcome.PARRY || mark.result()==Outcome.DODGE;
    }
    /** After a slip test breadth. After a catch test patience. Pick
     * from this school's four taught cuts, with the pupil's own order
     * breaking ties. A miss buys another go against the same cut. */
    Cut opening(RoadForm.Figure teacher,int seat){
        if(!advance)return previous.cut();
        boolean slip=previous.result()==Outcome.DODGE;
        Cut answer=null;
        for(int i=0;i<4;i++){
            var cut=teacher.decide(seat+i+previous.cut().ordinal(),false,false,false);
            if(cut==previous.cut())continue;
            if(answer==null)answer=cut;
            boolean broad=switch(cut){
                case ANSWER,SCYTHE,SWITCH,ASCEND,RUSH->true;
                default->false;
            };
            if(slip==broad)return cut;
        }
        return answer;
    }
    int level(int normal){return advance?normal:Math.max(1,normal-1);}
    void start(){feet=null;}
    boolean answered(){return !passes.isEmpty() && advance;}
    int count(){return Integer.bitCount(points);}
    Report report(){return passes.size()==3?new Report(passes,points):null;}

    String review(Mark mark,long now,Vec3 visitor,Vec3 pupil){
        previous=mark;
        advance=false;
        passes.add(mark);
        if(!opened(mark)){
            feet=null;
            return help(mark);
        }
        offer=now;
        feet=visitor;
        reach=visitor.subtract(pupil).horizontalDistance();
        return "Step in. Use your sword on my jacket.";
    }

    /** Require a deliberate step after the defence. Stay in the same
     * forward half and use the actual aim ray against the jacket. No
     * attack packet, inferred swing, bonus attack reach or durability. */
    Vec3 mark(long now,Vec3 pupil,AABB body,Vec3 foot,Vec3 eye,Vec3 aim,float scale,Predicate<Vec3> clear){
        if(feet==null || advance || now-offer<WAIT || now-offer>WINDOW || !(scale>0)
                || !Float.isFinite(scale) || !(aim.lengthSqr()>.01))return null;
        var across=foot.subtract(pupil);
        double d=across.horizontalDistance();
        if(d<.72 || d>reach-.16*scale || d>2.16*scale || across.multiply(1,0,1).dot(feet.subtract(pupil))<=0
                || foot.subtract(feet).horizontalDistanceSqr()>2.25 || Math.abs(foot.y-feet.y)>.58)return null;
        double h=body.getYsize();
        var coat=new AABB(body.minX,body.minY+h*.19,body.minZ,body.maxX,body.minY+h*.89,body.maxZ);
        var point=coat.clip(eye,eye.add(aim.normalize().scale(1.82*scale))).orElse(null);
        if(point==null || !clear.test(point))return null;
        points|=1<<(passes.size()-1);
        advance=true;
        return point;
    }

    static boolean armed(ServerPlayer p){
        return p.getMainHandItem().is(ItemTags.SWORDS) && !p.isPassenger() && !p.getAbilities().flying
            && !p.isFallFlying() && !p.isSleeping();
    }
    private static boolean clear(SectMember m,Vec3 a,Vec3 b){
        return m.level().clip(new ClipContext(a,b,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,m))
            .getType()==HitResult.Type.MISS;
    }
    static boolean threat(SectMember m,BladeSweep.Touch opening){
        return opening!=null && clear(m,m.position().add(0,m.getBbHeight()*.6,0),opening.socket())
            && clear(m,opening.socket(),opening.point());
    }
    void use(SectMember m,ServerPlayer p,long now){
        if(!armed(p) || !p.onGround() || p.isUsingItem() || p.isSpectator() || !p.isAlive()
                || !m.isAlive() || p.level()!=m.level() || !m.hasLineOfSight(p)
                || m.getLookAngle().dot(p.position().subtract(m.position()))<=0)return;
        var point=mark(now,m.position(),m.getBoundingBox(),p.position(),p.getEyePosition(),p.getLookAngle(),
            p.getScale(),q->clear(m,p.getEyePosition(),q) && !PracticeLane.occupied(p.level(),m,p));
        if(point==null)return;
        FenceSound.at(p.level(),point,FenceSound.Cut.CHECK,false,.33,1.19);
        p.sendOverlayMessage(Component.literal("Marked  ·  "+count()+" / "+passes.size()));
        m.tell(Component.literal(passes.size()==3?"I felt that. Points down.":"You found it. I'll change the cut."),now+31);
    }
}
