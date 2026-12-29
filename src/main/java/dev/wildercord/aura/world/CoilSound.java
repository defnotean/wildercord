package dev.wildercord.aura.world;

import dev.wildercord.cast.EncounterHearing;
import dev.wildercord.combat.EncounterExchange;
import dev.wildercord.combat.StrikeCue;
import dev.wildercord.combat.StrikeField;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import static dev.wildercord.aura.world.SerpentRules.*;

/** The cobra's head is over four blocks from the root in several poses.
 * Canopy attacks hold a bearing while the head crosses it. Sample the
 * authored neck and coil only when a new sound starts. */
final class CoilSound {
    private CoilSound(){}
    enum Part { HEAD, TAIL, FIELD }
    record Cue(Part part,String key,float pitch,int lead) {}
    private static Cue head(String key,float pitch){return new Cue(Part.HEAD,key,pitch,0);}
    private static Cue field(String key,float pitch){return new Cue(Part.FIELD,key,pitch,0);}

    // Warning followed by the two dry contacts and the extra wet contact.
    // The two long attacks lead by the measured travel to the take's
    // strongest transient. A separate collision always requires damage.
    static final Map<Integer,List<Cue>> CROWN=Map.of(
        ARBOR,List.of(head("aura_serpent_challenge",.91F),
            field("aura_serpent_debris",1.07F),head("matter_snap",.85F),field("matter_pool",.78F)),
        FORK,List.of(head("aura_serpent_hiss",1.24F),
            head("aura_serpent_strike",1.15F),head("matter_snap",1.18F),
            new Cue(Part.HEAD,"aura_serpent_lunge",1.12F,5)),
        RAINFOIL,List.of(head("matter_leaves",1.12F),
            field("matter_pool",1.15F),field("aura_serpent_debris",.87F),field("matter_spray",1.19F)),
        BOA,List.of(head("aura_serpent_uncoil",1.03F),
            new Cue(Part.TAIL,"aura_serpent_slam",1.1F,8),
            head("aura_serpent_strike",.89F),field("matter_slosh",1.12F)),
        ORCHID,List.of(head("matter_vine",1.17F),
            field("matter_seed",1.09F),field("matter_slam",.87F),head("matter_spray",.98F)));

    static Vec3 head(Vec3 body,float yaw,int move,int age,int tell,int side){
        var p=SerpentSpine.pose(move,age,tell,side).neck()[0];
        var w=SerpentSpine.toWorld(p,yaw);
        return body.add(w[0],w[1],w[2]);
    }

    /** The back of the raised loop is nearer than the tail tip. As the
     * loop lengthens it passes across successive vertebrae. */
    private static Vec3 tail(Vec3 body,float yaw,int age,int tell){
        var coil=SerpentSpine.canopy(BOA,age,tell);
        double[] p=coil[0];
        for(double[] joint:coil)if(joint[2]<p[2])p=joint;
        var w=SerpentSpine.toWorld(p,yaw);
        return body.add(w[0],w[1],w[2]);
    }

    static Vec3 source(Cue cue,Vec3 body,float yaw,int move,int age,int tell,StrikeCue mark){
        if(cue.part==Part.HEAD)return head(body,yaw,move,age,tell,1);
        if(cue.part==Part.TAIL)return tail(body,yaw,age,tell);
        if(mark==null)return body.add(0,.17,0);
        var area=mark.field().areas().getFirst();
        if(area instanceof StrikeField.Band b){
            double r=b.inner()==0?0:b.inner()+.28*(b.outer()-b.inner());
            return mark.point(b.x(),b.z()+r,.17);
        }
        if(area instanceof StrikeField.Lane l)
            return mark.point(.73*l.x()+.27*l.endX(),.73*l.z()+.27*l.endZ(),.17);
        return mark.origin().add(0,.17,0);
    }

    static void play(ServerLevel level,RootcoilSerpent snake,Vec3 at,String key,float gain,float pitch){
        float voice=1+((snake.getUUID().hashCode()&15)-7.5F)*.004F;
        EncounterHearing.play(level,snake,at,key,gain,pitch*voice);
    }

    static void open(ServerLevel level,RootcoilSerpent snake){
        var row=CROWN.get(snake.move());
        if(row==null)return;
        var cue=row.getFirst();
        var at=source(cue,snake.position(),snake.yBodyRot,snake.move(),0,snake.tell(),null);
        play(level,snake,at,cue.key,1.52F,cue.pitch);
    }

    static void crown(ServerLevel level,RootcoilSerpent snake,EncounterExchange bough,
                      EncounterExchange.Contact contact,long elapsed){
        var row=CROWN.get(snake.move());
        if(row==null)return;
        var form=bough.pattern();
        int i=contact!=null?contact.index():form.current(elapsed);
        if(i+1>=row.size())return;
        var cue=row.get(i+1);
        if((contact==null)!=(cue.lead>0) || elapsed!=form.contact(i)-cue.lead)return;
        var at=source(cue,snake.position(),snake.yBodyRot,snake.move(),(int)elapsed,snake.tell(),
            contact==null?null:contact.cue());
        play(level,snake,at,cue.key,1.34F,cue.pitch);
    }

    /** One breath in the lap, with ground noise either side. The head
     * follows the new tangent after the body has moved that tick. */
    static void lap(ServerLevel level,RootcoilSerpent snake,long tick){
        if(tick==1)play(level,snake,snake.position().add(0,.18,0),"matter_slide",.74F,1.19F);
        if(tick==RING_LAP/4)
            play(level,snake,head(snake.position(),snake.yBodyRot,RING_COIL,(int)tick,snake.tell(),snake.side()),
                "aura_serpent_hiss",1.06F,1.42F);
        if(tick==3*RING_LAP/4)
            play(level,snake,snake.position().add(0,.22,0),"matter_leaves",.85F,.97F);
    }

    private static Vec3 local(Vec3 body,float yaw,double[] pivot){
        var p=SerpentSpine.toWorld(pivot,yaw);
        return body.add(p[0],p[1],p[2]);
    }

    static Vec3 face(RootcoilSerpent snake){
        int move=snake.move();
        if(move==DORMANT)return local(snake.trunk(),snake.rest(),SerpentSpine.coiled()[0]);
        var age=snake.elapsed(0);
        if(scripted(move)){
            var d=Vec3.atBottomCenterOf(snake.landing()).subtract(snake.trunk());
            var finish=SerpentSpine.fromWorld(new double[]{d.x,d.y,d.z},snake.rest());
            return local(snake.trunk(),snake.rest(),SerpentSpine.uncoil(uncoil(move,age),finish)[0]);
        }
        return head(snake.position(),snake.yBodyRot,move,(int)age,snake.tell(),snake.side());
    }

    static Vec3 sweep(Vec3 body,float yaw,int age,int tell,int side){
        return local(body,yaw,SerpentSpine.sweepTip(age,tell,side));
    }

    static Vec3 hammer(Vec3 body,float yaw,int age,int tell){
        var joints=SerpentSpine.slam(age,tell);
        var high=joints[0];
        for(var p:joints)if(p[1]>high[1])high=p;
        return local(body,yaw,high);
    }

    // These methods receive the original pitch rolls, including on silent
    // beats. Audio should never change an encounter's future random choices.
    static void rattle(ServerLevel level,RootcoilSerpent snake,int age,float roll){
        if(age!=6)return;
        var tip=sweep(snake.position(),snake.yBodyRot,age,snake.tell(),snake.side());
        play(level,snake,tip,"matter_scree",1.2F,1.08F+.17F*roll);
    }

    static void wheel(ServerLevel level,RootcoilSerpent snake,int tick){
        if(tick!=1 && tick!=6)return;
        var tip=sweep(snake.position(),snake.yBodyRot,snake.tell()+tick-1,snake.tell(),snake.side());
        if(tick==1)play(level,snake,tip,"matter_gust",1.38F,1.17F);
        else play(level,snake,tip,"matter_snap",1.31F,.89F);
    }

    /** Start near one root and cross the fan as it grows. At most one
     * source at a time, even when all three branches are visible. */
    static String rootCue(int age,float offset,boolean fork){
        if(!fork)return age==3?"matter_wood":age==9?"matter_seed":null;
        if(age==3 && offset< -1)return "matter_wood";
        if(age==6 && Math.abs(offset)<1)return "matter_trunk";
        if(age==9 && offset>1)return "matter_seed";
        return null;
    }

    static void root(ServerLevel level,RootcoilSerpent snake,Vec3 tip,int age,float offset,boolean fork,float roll){
        var cue=rootCue(age,offset,fork);
        if(cue!=null)play(level,snake,tip.add(0,.24,0),cue,1.04F,.91F+.27F*roll);
    }

    static void spit(ServerLevel level,RootcoilSerpent snake,int tick,float roll){
        String key=switch(tick){
            case 0->"matter_spray";
            case SPRAY_TICKS/2->"matter_seed";
            case SPRAY_TICKS->"matter_slosh";
            default->null;
        };
        if(key!=null)play(level,snake,face(snake),key,1.13F,.91F+.23F*roll);
    }

    static void received(ServerLevel level,RootcoilSerpent snake,LivingEntity victim){
        var key=victim.getArmorValue()>=8?"yard_plates":"yard_check";
        play(level,snake,victim.getBoundingBox().getCenter(),key,.53F,.93F);
    }
}
