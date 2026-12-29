package dev.wildercord.aura.world;

import dev.wildercord.aura.world.Friendship.Outing;
import dev.wildercord.aura.world.SectDay.Plan;
import dev.wildercord.compat.McEntities;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory.Event;
import dev.wildercord.world.sites.oathhold.Knock;
import java.util.Locale;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.aura.world.SectDuty.*;

/** One local helper, one existing job. A visitor never becomes a second
 * source of ingredients, a second pathfinder or a reason to tick a chunk.
 * Only completed work and meals survive a restart. A reserved batch, catch
 * or delivery still belongs to the usual kitchen or gathering schedule. */
final class SectOuting {
    enum Job {
        TRACK(Outing.FIELD,SectErrand.GAME,"Spot rabbits"),
        POND(Outing.FIELD,SectErrand.FISHING,"Net a salmon"),
        SPRING(Outing.FIELD,SectErrand.WATERCOURSE,"Lift the pails"),
        FIELD(Outing.FIELD,SectErrand.HARVEST,"Tie the sheaves"),
        SWEEP_UP(Outing.BROOM,SectErrand.NONE,"Bag the leaves"),
        POT(Outing.COOK,SectErrand.NONE,"Cook together"),
        BOWL(Outing.TABLE,SectErrand.NONE,"Share a bowl"),
        DUSK(Outing.SKY,SectErrand.NONE,"Watch sunset"),
        NIGHT(Outing.SKY,SectErrand.NONE,"Watch stars");

        final Outing part;
        final SectErrand errand;
        final String title;
        Job(Outing part,SectErrand errand,String title){
            this.part=part;
            this.errand=errand;
            this.title=title;
        }
        String id(){return "school."+name().toLowerCase(Locale.ROOT);}
        boolean sky(){return part==Outing.SKY;}
        boolean field(){return part==Outing.FIELD;}
        static Job gather(SectErrand errand){
            return switch(errand){
                case GAME->TRACK;
                case FISHING->POND;
                case WATERCOURSE->SPRING;
                case HARVEST->FIELD;
                case NONE->null;
            };
        }
    }

    static final int HELP_TICKS=12;
    private ServerPlayer guest;
    private Job job;
    private Plan destination;
    private UUID quarry;
    private boolean quiet,started,helped,loaded;
    private int hands,elapsed,unseen;
    private long lease,expires,day,lastHint,askAgain;
    private Vec3 prior,other;
    private double walked;
    private float companionYaw,pitch;

    boolean active(){return guest!=null;}
    boolean permits(ServerPlayer p){return !active() || p==guest;}
    private boolean close(SectMember m,double radius){
        return guest.level()==m.level() && guest.distanceToSqr(m)<=radius*radius && guest.hasLineOfSight(m);
    }

    /** Both characters have to travel. Teleports, a spectator waiting at
     * the bin and watching the pass from another floor give no distance. */
    static double step(double host,double visitor,double separation){
        if(host>.9 || visitor>1.25 || separation>9*9)return 0;
        return Math.min(.42,Math.min(host,visitor));
    }
    static boolean window(Job task,long time){
        return task==Job.DUSK?SectDay.sunset(time):task==Job.NIGHT && SectDay.stars(time);
    }
    static boolean enoughTime(Job task,long time){
        int t=Math.floorMod(time,24000);
        return window(task,time) && t<(task==Job.DUSK?12620:17200);
    }
    private static boolean well(SectMember m){
        return m.resident() && Knock.peaceful(m) && m.getHealth()>=m.getMaxHealth()*.68
            && !m.life().tired() && m.matchStart()==0 && !m.inCircle()
            && m.pages()==0 && m.lantern()==0 && m.plate()==0 && m.guestAtFire()==0
            && !m.company().busy() && !SpareLesson.resting(m) && !SpareLesson.reserved(m);
    }
    static Job work(SectMember m){
        long clock=m.level().getOverworldClockTime();
        var g=m.gathering();
        if(g.active(clock))return g.carrying()?null:Job.gather(g.errand());
        var plan=m.plan();
        if(plan.event()!=SectDay.Incident.NONE)return null;
        if(m.kitchen().canHelp(plan))return Job.POT;
        if(plan.duty()==SWEEP)return Job.SWEEP_UP;
        return m.kitchen().canSplit(plan)?Job.BOWL:null;
    }
    private static boolean table(SectMember m,ServerPlayer p,long now){
        return p.getFoodData().needsFood() && !m.life().full() && !m.life().ateRecently(now)
            && SectPantry.of(p.level()).at(m.address()).portions()>0;
    }
    static String reason(SectMember m,ServerPlayer p,Job task){
        if(m.outing.active() || m.talkingWithAnother(p) || !Knock.free(p,m))
            return "Let's finish with our company first.";
        if(!Knock.peaceful(p) || p.isRemoved() || m.level()!=p.level() || m.distanceToSqr(p)>36 || !p.hasLineOfSight(m))
            return "Come back when it's safe to stop.";
        if(SpareLesson.resting(m) || SpareLesson.reserved(m))
            return "I've promised to see someone at the practice stones. Ask me when that's settled.";
        if(!well(m))return "I can't leave just now. Try me after I've rested.";
        long clock=m.level().getOverworldClockTime();
        var calendar=SectDay.now(m.person(),clock,m.campus());
        if(calendar.event()!=SectDay.Incident.NONE)return "There's something I have to put right first.";
        var memory=Friendship.of(p,m);
        if(!memory.available(task.part,Friendship.day(m)))return "We've had our turn today. Let's leave some room for the others.";
        var tie=Life.toward(m,Life.identity(p));
        if(tie.resentment()>=13 || tie.fear()>=12)return "I need a little space. Please give me that.";
        if(task.sky()){
            if(memory.affinity()<8 && !tie.warm())return "I keep that time for people I know. Stay for a story first?";
            if(!enoughTime(task,clock) || !SectDay.canWatch(calendar) || m.life().hungry()
                    || m.kitchen().working() || m.gathering().active(clock))
                return "I can't leave my post before the bell. Try another clear evening.";
            if(m.level().isRaining())return "We'd only see the underside of a cloud. Let's try another evening.";
        }else{
            if(task!=work(m))return "The bell's gone. Let's check today's rota again.";
            if(task==Job.BOWL && !table(m,p,m.level().getGameTime()))return "Let's share a bowl when we're both hungry and there's some to spare.";
            if(task==Job.POT && !m.kitchen().working() && SectPantry.of(p.level()).at(m.address()).recipe()==SectPantry.Dish.NONE)
                return "There's no need for another pot yet. We can check the larder again next shift.";
        }
        return "";
    }

    private static Plan lookOut(SectMember m){
        var west=new BlockPos(-1,0,0);
        // Walk to an unoccupied open tile. The kitchen, practice files,
        // bell rope and all eight appointments keep their own marks.
        int[][] options={{28,-23},{-22,25},{6,24},{-7,19},{-14,-10},{8,-11}};
        int start=Math.floorMod(m.campus()+m.seat(),options.length);
        for(int i=0;i<options.length;i++){
            var choice=options[(i+start)%options.length];
            var pos=m.local(choice[0],choice[1]);
            if(!m.level().hasChunkAt(pos) || pos.closerToCenterThan(m.position(),9)
                    || !m.level().canSeeSky(pos.above()) || !m.level().getBlockState(pos).getCollisionShape(m.level(),pos).isEmpty()
                    || !m.level().getBlockState(pos.above()).getCollisionShape(m.level(),pos.above()).isEmpty()
                    || m.level().getBlockState(pos.below()).getCollisionShape(m.level(),pos.below()).isEmpty())continue;
            if(!m.level().getEntitiesOfClass(SectMember.class,new net.minecraft.world.phys.AABB(pos).inflate(1.6)).isEmpty())continue;
            return SectDay.doAt(VIGIL,choice[0],choice[1],m.across(west),m.inward(west));
        }
        return null;
    }

    String begin(SectMember m,ServerPlayer p,Job task,boolean silent){
        String why=reason(m,p,task);
        if(!why.isEmpty())return why;
        Plan place=task.sky()?lookOut(m):null;
        if(task.sky() && place==null)return "Every open spot I know is taken. Let's wait for a quieter evening.";
        if(!Knock.reserve(p,m,240))return "You've someone waiting. Go on, I'll see you later.";
        guest=p;
        job=task;
        quiet=silent;
        destination=place;
        elapsed=hands=unseen=0;
        pitch=0;
        walked=0;
        helped=loaded=started=false;
        quarry=null;
        long now=p.level().getGameTime();
        day=Friendship.day(m);
        lease=now+240;
        expires=now+FolkTalk.TIMEOUT+20;
        lastHint=now;
        m.reconsider();
        return "";
    }

    boolean lookout(Plan plan){
        return active() && started && job.sky() && plan!=null && plan==destination;
    }

    Plan choose(Plan plan){
        if(!active() || !started || plan.event()!=SectDay.Incident.NONE || plan.duty()==SLEEP)return plan;
        if(job.sky())return SectDay.canWatch(plan)?destination:plan;
        return job==Job.BOWL?SectDay.at(EAT,SectDay.Place.TABLE,1,0):plan;
    }

    private void tell(SectMember m,String words){
        if(quiet || !close(m,8))return;
        m.tell(Component.literal(words),m.level().getGameTime()+Math.clamp(24+words.length(),67,112));
    }
    private void hint(String words){
        guest.sendOverlayMessage(Component.literal(words).withColor(0xFFE5A3));
        lastHint=guest.level().getGameTime();
    }
    private void end(SectMember m,String words){
        if(!guest.isRemoved() && guest.level()==m.level() && guest.isAlive()){
            if(!words.isEmpty())hint(words);
            if(m.level().getGameTime()<lease)Knock.finish(guest,m);
        }
        guest=null;
        job=null;
        destination=null;
        quarry=null;
        prior=other=null;
        m.reconsider();
    }
    boolean use(SectMember m,ServerPlayer p){
        if(!active())return false;
        if(p!=guest)p.sendOverlayMessage(Component.literal("They're working together. Give them a moment."));
        else if(!close(m,5))return true;
        else if(p.isShiftKeyDown())hint(SectOutingTalk.cue(job));
        else end(m,"You part ways.");
        return true;
    }

    /** Invitations are audible from beside the path. Leaving one
     * unanswered never moves the pupil off their real shift. */
    void invite(SectMember m,ServerLevel level,long now){
        if(active() || now<askAgain || (m.tickCount+17*m.seat())%109!=0 || m.busy() || m.speechEnd()>now
                || m.exchange().inConversation() || m.matchStart()!=0 || m.isSleeping()
                || !(m.gathering().active(level.getOverworldClockTime()) || m.kitchen().working()
                    || m.duty()==SWEEP || SectDay.stars(level.getOverworldClockTime())))return;
        if(!(level.getNearestPlayer(m,7) instanceof ServerPlayer p) || Friendship.of(p,m).affinity()<8)return;
        Job task=work(m);
        if(task==null && SectDay.stars(level.getOverworldClockTime()))task=Job.NIGHT;
        if(task==null || !reason(m,p,task).isEmpty() || !Knock.begin(p,m))return;
        askAgain=now+9800;
        var words=Component.literal(SectOutingTalk.invitation(task));
        m.tell(words,now+100);
        p.sendOverlayMessage(Component.literal("Talk → Help → Join in"));
        // No one is being followed. Keep the player's quiet period
        // without tying up the companion slot for an unaccepted offer.
        Knock.finish(p,m);
    }

    void tick(SectMember m,ServerLevel world,long now){
        if(!active())return;
        if(now>=expires || now>=lease || guest.isRemoved() || guest.level()!=world || !Knock.peaceful(guest)
                || !Knock.peaceful(m) || !Knock.free(guest,m) || m.distanceToSqr(guest)>18*18
                || day!=Friendship.day(m)){
            end(m,"You part ways.");
            return;
        }
        if(now+80>=lease){
            if(!Knock.reserve(guest,m,240)){
                end(m,"Your companion is waiting.");
                return;
            }
            lease=now+240;
        }
        if(FolkTalk.inConversation(guest)){
            if(started || !FolkTalk.listening(guest,m))end(m,"The work can wait.");
            return;
        }
        long clock=world.getOverworldClockTime();
        if(!started || now%10==0){
            var plan=SectDay.now(m.person(),clock,m.campus());
            if(!well(m) || plan.event()!=SectDay.Incident.NONE || plan.duty()==SLEEP
                    || job.field() && (!m.gathering().active(clock) || m.gathering().errand()!=job.errand)
                    || job==Job.POT && !m.kitchen().working() && work(m)!=job
                    || job==Job.SWEEP_UP && plan.duty()!=SWEEP
                    || job.sky() && (!window(job,clock) || !SectDay.canWatch(plan) || m.life().hungry() || world.isRaining())){
                end(m,"The bell calls your friend back.");
                return;
            }
        }
        if(!started){
            expires=now+(job.field()?3400:job==Job.POT?1850:1240);
            prior=m.position();
            other=guest.position();
            started=true;
            m.reconsider();
            hint(SectOutingTalk.cue(job));
        }
        double apart=m.distanceToSqr(guest);
        double together=step(m.position().distanceTo(prior),guest.position().distanceTo(other),apart);
        prior=m.position();
        other=guest.position();
        if(now%5==0)unseen=apart>11*11 || !guest.hasLineOfSight(m)?unseen+5:0;
        if(unseen>=115){
            end(m,"You lost sight of each other.");
            return;
        }
        if(unseen==0)walked+=together;
        if(now-lastHint>=160 && !quiet){
            if(unseen>=25)hint("Keep your companion in sight.");
            else if(!helped && !job.sky())hint(SectOutingTalk.cue(job));
        }
    }

    /** Called only on the server at the actual working face of the
     * station. One short, empty-handed crouch lends one pair of hands. */
    private boolean ready(SectMember m){
        if(!guest.isShiftKeyDown() || !guest.getMainHandItem().isEmpty() || guest.isUsingItem()
                || !guest.onGround() || !close(m,3.8)){
            hands=0;
            return false;
        }
        if(++hands<HELP_TICKS)return false;
        McEntities.swing(guest,InteractionHand.MAIN_HAND,true);
        hands=0;
        return true;
    }
    int lend(SectMember m,Job duty,int saving){
        if(job!=duty || !started || helped || !ready(m))return 0;
        helped=true;
        tell(m,SectOutingTalk.support(job));
        return saving;
    }

    /** A spotter can point out a different eligible animal. Only the
     * school's tagged rabbits in the active wood can be considered. */
    Mob signal(SectMember m,java.util.List<Mob> herd){
        if(job!=Job.TRACK || !started || !guest.isShiftKeyDown() || !guest.getMainHandItem().isEmpty()
                || guest.isUsingItem() || !guest.onGround() || !close(m,8))return null;
        var eyes=guest.getEyePosition();
        var gaze=guest.getLookAngle();
        Mob best=null;
        double facing=.60;
        for(var animal:herd){
            var toward=animal.getBoundingBox().getCenter().subtract(eyes);
            if(toward.lengthSqr()>19*19)continue;
            double dot=gaze.dot(toward.normalize());
            if(dot>facing && guest.hasLineOfSight(animal)){
                facing=dot;
                best=animal;
            }
        }
        if(best!=null && !best.getUUID().equals(quarry)){
            if(quarry==null)tell(m,SectOutingTalk.support(job));
            McEntities.swing(guest,InteractionHand.MAIN_HAND,true);
            quarry=best.getUUID();
        }
        return best;
    }
    void packed(SectMember m,Mob caught){
        if(!active() || !job.field() || loaded)return;
        if(job==Job.TRACK)helped=caught!=null && caught.getUUID().equals(quarry);
        loaded=true;
        if(helped)hint("Walk back with me to the kitchen.");
    }
    private boolean remember(SectMember m,Event event,String subject){
        var priorBond=Friendship.of(guest,m);
        var after=priorBond.spend(job.part,day);
        if(after==priorBond)return false;
        Friendship.write(guest,after);
        Life.remember(m,guest,event,subject);
        Life.remember(guest,m,event==Event.HELP?Event.SHARED:event,subject);
        m.life().together(job.part,m.level().getGameTime());
        m.updateFitness();
        return true;
    }
    void delivered(SectMember m,SectErrand task,boolean stocked){
        if(!active() || job.errand!=task)return;
        if(!stocked || !helped || !loaded || walked<4 || !close(m,5)){
            end(m,!stocked?"The larder was full. Your friend kept the surplus.":"Your friend finished this delivery alone.");
            return;
        }
        if(remember(m,Event.HELP,job.id()))tell(m,SectOutingTalk.returned(job));
        end(m,"");
    }

    void cooked(SectMember m,SectPantry.Dish dish){
        if(job!=Job.POT)return;
        if(!helped || !close(m,5) || !remember(m,Event.HELP,job.id()+"."+dish.id())){
            end(m,"The cook rings the bell. The pot is ready.");
            return;
        }
        long now=m.level().getGameTime();
        if(table(m,guest,now) && Friendship.of(guest,m).available(Outing.TABLE,day)){
            tell(m,"Come to my seat. We'll split the first bowl of "+SectOutingTalk.food(dish)+".");
            job=Job.BOWL;
            elapsed=hands=0;
            helped=false;
            expires=now+980;
            m.reconsider();
        }else{
            tell(m,"That's "+SectOutingTalk.food(dish)+" for the whole class. Thank you for the extra hands.");
            end(m,"");
        }
    }

    /** The ordinary day pose restores the station bearing each tick.
     * Turn from the previous live bearing, even if the visitor passes
     * directly behind us. Leave a few beats to face the station again. */
    private void turn(SectMember m,boolean toGuest){
        float base=m.getYRot();
        if(elapsed<=1)companionYaw=base;
        float aim=toGuest && guest.position().subtract(m.position()).horizontalDistanceSqr()>.12
            ?(float)Math.toDegrees(Math.atan2(m.getX()-guest.getX(),guest.getZ()-m.getZ())):base;
        companionYaw=net.minecraft.util.Mth.rotLerp(.18F,companionYaw,aim);
        m.face(companionYaw);
    }

    /** Keep the horizon lower than the stars. Return from a glance in
     * measured steps, even when the other player moves to a higher stair. */
    static float followSky(Job job,float pitch,int beat,int seat,boolean glance,double eyes,double apart){
        float drift=(float)Math.sin(.047*beat+seat)*2.8F;
        float target=glance?(float)-Math.toDegrees(Math.atan2(eyes,Math.max(.1,apart)))
            :(job==Job.NIGHT?-27:-8)+drift;
        float delta=(Math.clamp(target,-31F,24F)-pitch)*.24F;
        return pitch+Math.clamp(delta,-3.3F,3.3F);
    }

    private void look(SectMember m,boolean glance){
        turn(m,glance);
        Vec3 delta=guest.getEyePosition().subtract(m.getEyePosition());
        pitch=followSky(job,pitch,elapsed,m.seat(),glance,delta.y,delta.horizontalDistance());
        // LookControl normally approaches its target from zero pitch.
        // Give it the actual (already eased) sightline on every tick.
        double x=glance?delta.x:-7,z=glance?delta.z:0;
        if(x*x+z*z<.01){x=-.1;z=0;}
        double y=-Math.tan(Math.toRadians(pitch))*Math.hypot(x,z);
        m.getLookControl().setLookAt(m.getX()+x,m.getEyeY()+y,m.getZ()+z,19,40);
    }

    /** The feet have reached the scheduled tile. Walking and head
     * direction come from the normal plan and the school's own axes. */
    void arrived(SectMember m,ServerLevel world,Plan plan){
        if(!active() || !started)return;
        if(job==Job.SWEEP_UP && plan.duty()==SWEEP){
            if(!close(m,4))return;
            if(!helped && lend(m,job,1)==0)return;
            if(++elapsed%16==1){
                var broom=m.position().add(m.getLookAngle().scale(.78));
                world.sendParticles(ParticleTypes.COMPOSTER,broom.x,broom.y+.07,broom.z,3,.24,.02,.24,.009);
                if(elapsed>1)McEntities.swing(guest,InteractionHand.MAIN_HAND,true);
            }
            if(elapsed>=72){
                if(remember(m,Event.HELP,job.id()))tell(m,SectOutingTalk.returned(job));
                end(m,"");
            }
        }else if(job==Job.BOWL && plan.duty()==EAT && plan.place()==SectDay.Place.TABLE){
            if(!close(m,4))return;
            long now=world.getGameTime();
            if(elapsed==0){
                if(!table(m,guest,now) || !Friendship.of(guest,m).available(Outing.TABLE,day)){
                    end(m,"Save the next bowl for someone hungry.");
                    return;
                }
                if(!ready(m))return;
                var dish=SectPantry.of(world).split(m.address(),m.life(),now);
                if(dish==SectPantry.Dish.NONE){
                    end(m,"The pot is empty.");
                    return;
                }
                m.kitchen().shared(dish);
                guest.getFoodData().eat(dish.food/2,.55F);
                helped=true;
                remember(m,Event.SHARED,job.id()+"."+dish.id());
                tell(m,SectOutingTalk.taste(dish));
            }
            if(++elapsed%24==1)SectHearth.noise(world,m.blockPosition(),net.minecraft.sounds.SoundEvents.GENERIC_EAT.value(),.24F);
            turn(m,elapsed<61);
            if(elapsed<61)m.getLookControl().setLookAt(guest,18,15);
            if(elapsed>=76)end(m,"");
        }else if(lookout(plan)){
            if(!world.canSeeSky(m.blockPosition().above())){
                end(m,"The roof blocks the view.");
                return;
            }
            boolean together=close(m,4.2) && world.canSeeSky(guest.blockPosition().above());
            if(together)elapsed++;
            look(m,together && !quiet && elapsed>=76 && elapsed<123);
            if(!together)return;
            if(elapsed==18)tell(m,job==Job.DUSK?"Look west. See how the light climbs the walls?":"Give your eyes a moment to settle.");
            if(elapsed==102)tell(m,SectOutingTalk.wish(m.person()));
            if(elapsed>=211){
                if(walked>=3.5 && remember(m,Event.TRIP,job.id())){
                    if(!quiet)tell(m,"I'll walk back now. Save me this spot next time.");
                    end(m,"");
                }else end(m,"The moment passes.");
            }
        }
    }
}
