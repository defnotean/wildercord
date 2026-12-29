package dev.wildercord.cast.events;

import dev.wildercord.aura.world.OathForm;
import dev.wildercord.aura.world.OathSteel;
import dev.wildercord.cast.CastLock;
import dev.wildercord.cast.MoveDeck;
import dev.wildercord.cast.Runebound;
import dev.wildercord.cast.Targets;
import dev.wildercord.combat.EncounterExchange;
import dev.wildercord.combat.StrikeField;
import dev.wildercord.player.WildercordAttachments;
import dev.wildercord.player.WildercordAttachments.LeaderPose;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Own the attack clock of a tagged event leader, leaving its target selector
 * and the event itself in charge of allegiance and lifetime. There is no
 * separate melee goal, surprise second cast or mutable global map of mobs.
 */
public final class EventDuel extends Goal {
    private final Mob self;
    private final EventLeader role;
    private final MoveDeck deck=new MoveDeck(4);
    private final Set<UUID> struck=new HashSet<>();
    private int move;
    private long began,ready,lastFrame=-1;
    private float yaw,pitch;
    private @Nullable EncounterExchange field;
    private @Nullable LivingEntity opponent;
    private boolean released;

    private static final class Axe {
        private static final List<String> EDGE=List.of("axe_edge");
        static final OathSteel RIG=new OathSteel(EventLeader.CAPTAIN.model,Map.of(1,EDGE,2,EDGE,3,EDGE));
    }

    static void install(Mob mob){
        EventLeader role=EventLeader.of(mob);
        if(role==null || of(mob)!=null)return;
        var selector=mob.getGoalSelector();
        selector.removeAllGoals(g->!(g instanceof FloatGoal));
        selector.addGoal(1,new EventDuel(mob,role));
    }

    public static @Nullable EventDuel of(Mob mob){
        if(!mob.hasAttached(WildercordAttachments.LEADER_POSE))return null;
        for(var wrapper:mob.getGoalSelector().getAvailableGoals())
            if(wrapper.getGoal() instanceof EventDuel leader)return leader;
        return null;
    }

    private EventDuel(Mob owner,EventLeader role){
        self=owner;
        this.role=role;
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
        ready=now()+21;
        publish();
    }

    @Override public boolean canUse(){return self.isAlive();}
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public void stop(){if(move!=0)rest(20);}

    private long now(){return self.level().getGameTime();}
    private int age(){return (int)Math.clamp(now()-began,0L,10000L);}
    int move(){return move;}

    private void publish(){
        self.setAttached(WildercordAttachments.LEADER_POSE,new LeaderPose(role.ordinal(),move,began,yaw));
        var marks=self.getAttached(WildercordAttachments.RUNE_MARKS);
        if(marks!=null)self.setAttached(WildercordAttachments.RUNE_MARKS,
            marks.casting(move==0?0:began+role.move(move).end()));
    }

    public boolean casting(){
        return role!=EventLeader.CAPTAIN && move!=0 && !released && age()<=role.move(move).end();
    }

    public boolean interrupt(int delay){
        if(role==EventLeader.CAPTAIN)return false;
        ready=Math.max(ready,now()+Math.max(1,delay));
        if(!casting())return false;
        rest(delay);
        return true;
    }

    private void rest(int ticks){
        if(move!=0 && !released && role.move(move).rune()) Runebound.breakIntent(self,Runebound.spellOf(self));
        ready=Math.max(ready,now()+ticks);
        field=null;
        struck.clear();
        move=0;
        began=now();
        opponent=null;
        self.setAggressive(false);
        publish();
    }

    private boolean enemy(@Nullable LivingEntity foe){
        return foe!=null && foe.level()==self.level() && !foe.isRemoved()
            && !foe.isSpectator() && Targets.canHarm(self,foe);
    }

    private boolean silenced(){
        return role!=EventLeader.CAPTAIN && CastLock.locked(self);
    }

    private void face(){
        self.setYRot(yaw);
        self.setYBodyRot(yaw);
        self.setYHeadRot(yaw);
        self.setXRot(pitch);
    }

    private void sound(ServerLevel level,boolean warning){
        var cue=switch(role){
            case RIFTCALLER -> warning?SoundEvents.ENDERMAN_STARE:SoundEvents.ENDERMAN_TELEPORT;
            case CAPTAIN -> warning?SoundEvents.VINDICATOR_AMBIENT:
                role.move(move).steel()?SoundEvents.PLAYER_ATTACK_SWEEP:SoundEvents.CHAIN_BREAK;
            case HERALD -> warning?SoundEvents.AMETHYST_BLOCK_RESONATE:SoundEvents.BELL_BLOCK;
            case SHADOW -> warning?SoundEvents.AMETHYST_BLOCK_CHIME:SoundEvents.GLASS_BREAK;
        };
        level.playSound(null,self.blockPosition(),cue,SoundSource.HOSTILE,warning?.68F:1.16F,warning?.87F:1.06F);
    }

    /** A captured spell is used early in each duel and kept in rotation.
     * Downweight long ranged displays when the captain can reach with steel. */
    private int choose(double range){
        int n=role.count();
        int[] ids=new int[n];
        double[] weights=new double[n];
        for(int i=0;i<n;i++){
            int id=ids[i]=i+1;
            var option=role.move(id);
            if(range<option.near() || range>option.far())continue;
            if(option.rune()){
                if(Runebound.spellOf(self).isEmpty())continue;
                if(deck.last()<0)return id;
                weights[i]=1.68;
            }else weights[i]=option.steel()?3.6:1;
        }
        return deck.pick(ids,weights,self.getRandom().nextDouble());
    }

    @Override public void tick(){
        if(!(self.level() instanceof ServerLevel level) || !self.isAlive() || now()==lastFrame)return;
        lastFrame=now();
        if(move!=0){
            perform(level);
            return;
        }
        LivingEntity target=self.getTarget();
        if(!enemy(target)){
            self.getNavigation().stop();
            return;
        }
        double distance=self.distanceTo(target);
        self.getLookControl().setLookAt(target,38,32);
        boolean clear=self.hasLineOfSight(target);
        if(!clear || distance>(role==EventLeader.CAPTAIN?2.04:7.1)){
            if(self.getNavigation().isDone() || self.tickCount%8==0)
                self.getNavigation().moveTo(target,role==EventLeader.SHADOW?1.29:1.06);
        }else self.getNavigation().stop();
        if(!clear || now()<ready || silenced())return;
        int next=choose(distance);
        if(next>0)begin(level,next,target);
    }

    void begin(ServerLevel level,int id,LivingEntity foe){
        var action=role.move(id);
        self.getNavigation().stop();
        self.setAggressive(true);
        Runebound.aimAt(self,foe);
        opponent=foe;
        move=id;
        began=now();
        yaw=self.getYRot();
        pitch=self.getXRot();
        released=false;
        struck.clear();
        deck.played(id);
        publish();
        // A Cord owns both its preparation and release. A role cue
        // here used to double the Herald’s amethyst on the same tick.
        if(!action.rune()) sound(level,true);
        if(action.field()!=null){
            field=new EncounterExchange(action.field(),level,self,foe,self.position(),12,role.color);
        }else if(action.rune()){
            var spell=Runebound.spellOf(self);
            if(spell.isEmpty()){rest(16);return;}
            Runebound.telegraph(level,self,spell,foe,action.warning());
            role.omen.field(level,self.position(),.27,1.28,StrikeField.Height.FLOOR,role.color,action.warning(),false);
        }else {
            role.omen.field(level,self.position(),0,.91,StrikeField.Height.FLOOR,role.color,action.warning(),false);
            var heading=OathForm.direction(yaw);
            double free=heading.clear(self,action.stride());
            if(Math.abs(free)>.51)
                role.omen.field(level,self.position().add(heading.forward().scale(free)),0,.84,
                    StrikeField.Height.FLOOR,role.color,action.warning(),false);
        }
    }

    private void perform(ServerLevel level){
        int t=age();
        var action=role.move(move);
        if(t>=action.duration() || !enemy(opponent)){rest(10);return;}
        if(silenced() && interrupt(16))return;
        self.getNavigation().stop();
        face();
        if(t==0 || t>action.end())return;
        if(action.steel()){
            if(t>action.warning())strike(level,action,t);
        }else if(action.rune()){
            Runebound.maintainIntent(level,self,t,action.warning());
            if(t==action.warning() && self.hasLineOfSight(opponent)){
                var spell=Runebound.spellOf(self);
                if(!spell.isEmpty()){
                    released=true;
                    Runebound.cast(level,self,spell,Runebound.power(level)*(self.entityTags().contains("wildercord.adept")?1.15:1));
                }
            }
            if(t==action.warning() && !released) Runebound.breakIntent(self,Runebound.spellOf(self));
        }else if(field!=null){
            var hit=field.advance(level,self,opponent,t);
            if(hit!=null){
                if(t==action.end())released=true;
                sound(level,false);
                var center=hit.cue().origin();
                var bounds=new AABB(center,center).inflate(16,4,16);
                for(var foe:level.getEntitiesOfClass(LivingEntity.class,bounds,this::enemy)){
                    if(!hit.hits(foe) || !self.hasLineOfSight(foe))continue;
                    var source=role==EventLeader.CAPTAIN?level.damageSources().mobAttack(self)
                        :level.damageSources().indirectMagic(self,self);
                    float power=role==EventLeader.CAPTAIN?physical()*.72F
                        :(float)(Runebound.power(level)*(role==EventLeader.HERALD?5.7:6.2));
                    if(foe.hurtServer(level,source,hit.damage(power)))hit.impact(self,foe);
                }
            }
        }
        if(t==action.end())released=true;
    }

    private float physical(){
        return (float)Math.clamp(self.getAttributeValue(Attributes.ATTACK_DAMAGE),6,17);
    }

    private void strike(ServerLevel level,EventLeader.Move action,int t){
        var face=OathForm.direction(yaw);
        Vec3 start=self.position();
        double stride=action.distance(t)-action.distance(t-1);
        double free=face.clear(self,stride);
        if(Math.abs(free)>.00001)self.move(MoverType.SELF,face.forward().scale(free));
        if(t==action.warning()+action.active()/2)sound(level,false);
        var targets=level.getEntitiesOfClass(LivingEntity.class,self.getBoundingBox().inflate(4.2),this::enemy);
        if(targets.isEmpty())return;
        Vec3 offset=self.position().subtract(start);
        var axe=Axe.RIG.sweep(move,"axe_edge",yaw,action.time(t-1),action.time(t),offset);
        for(var foe:targets){
            if(struck.contains(foe.getUUID()) || !axe.hits(start,foe.getBoundingBox()) || !self.hasLineOfSight(foe))continue;
            struck.add(foe.getUUID());
            float amount=physical()*(move==1?.98F:move==2?1.24F:.84F);
            if(foe.hurtServer(level,level.damageSources().mobAttack(self),amount)){
                role.omen.field(level,foe.position(),0,.82,StrikeField.Height.FLOOR,role.color,7,true);
                var away=foe.position().subtract(self.position()).multiply(1,0,1).normalize();
                foe.push(away.x*(move==3?-.49:.43),move==2?.36:.14,away.z*(move==3?-.49:.43));
                dev.wildercord.compat.McEntities.syncVelocity(foe);
            }
        }
    }
}
