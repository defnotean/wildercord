package dev.wildercord.pet;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.Temperament.Trait;
import java.util.Comparator;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static java.lang.Math.*;

/** The dock dog leads in short stretches and turns to check you have
 * followed. Care, the last rescue and the current owner live on the player.
 * Rusk himself is deliberately ephemeral. */
public final class RuskHound extends PathfinderMob implements Life.Journal {
    private static final EntityDataAccessor<Integer> ACT=SynchedEntityData.defineId(RuskHound.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BEADS=SynchedEntityData.defineId(RuskHound.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> WHEN=SynchedEntityData.defineId(RuskHound.class,EntityDataSerializers.LONG);
    public static final int WALK=0, FOLLOW_NOSE=1, WAIT=2, PAW=3, MEAL=4, SWIM=5, ALERT=6, SHAKE=7, CARRY=8, PRESENT=9, GREET=10;
    private enum Track {
        HOME("Home"),FRIEND("A new voice"),GRAVE("Your last trail");
        final String name;
        Track(String name){this.name=name;}
    }
    private @Nullable ServerPlayer keeper;
    private @Nullable Track trail;
    private @Nullable RuskDelivery delivery;
    private @Nullable UUID friend;
    private @Nullable Vec3 end;
    private int still,hold,soaked,quiet,rest;
    private long lastTouch=-50;
    private boolean waiting;

    public RuskHound(EntityType<? extends RuskHound> type,Level level){
        super(type,level);
        setPersistenceRequired();
        setCanPickUpLoot(false);
        setPermanentlyInvulnerable(true);
        setPathfindingMalus(PathType.WATER,0);
        getNavigation().setCanFloat(true);
        goalSelector.addGoal(0,new FloatGoal(this));
    }

    public static AttributeSupplier.Builder attributes(){
        return createMobAttributes().add(Attributes.MAX_HEALTH,20).add(Attributes.MOVEMENT_SPEED,.30)
            .add(Attributes.FOLLOW_RANGE,26);
    }

    @Override public boolean canBreatheUnderwater(){return true;}
    @Override public boolean canUsePortal(boolean passenger){return false;}
    @Override public boolean isAffectedByPotions(){return false;}
    @Override public boolean isPushable(){return false;}
    @Override public boolean isPushedByFluid(){return false;}
    @Override public boolean canBeLeashed(){return false;}
    @Override public boolean isAttackable(){return false;}
    @Override public boolean canBeHitByProjectile(){return false;}
    @Override protected boolean canRide(Entity vehicle){return false;}
    @Override protected void doPush(Entity entity){}
    @Override public boolean shouldDropExperience(){return false;}
    @Override protected boolean shouldDropLoot(ServerLevel level){return false;}

    // Sit down over eight ticks and plant the forefeet before rising.
    // Only the pose follows this curve. The server owns every action.
    private float fold,previousFold,nose,previousNose,offer,previousOffer;
    public float greetingAmount(float part){return Mth.lerp(part,previousOffer,offer);}
    public float seatedAmount(float part){return Mth.lerp(part,previousFold,fold);}
    public float huntingAmount(float part){return Mth.lerp(part,previousNose,nose);}
    @Override public void tick(){
        super.tick();
        if(!level().isClientSide())return;
        previousFold=fold;
        previousNose=nose;
        previousOffer=offer;
        offer=Mth.approach(offer,act()==GREET?1:0,.161F);
        boolean sitting=act()==WAIT || act()==PAW;
        fold=Mth.approach(fold,sitting?1:0,sitting?.125F:.188F);
        nose=Mth.approach(nose,act()==FOLLOW_NOSE?1:0,.132F);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b){
        super.defineSynchedData(b);
        b.define(ACT,WALK);
        b.define(WHEN,0L);
        b.define(BEADS,0);
    }

    public int act(){return entityData.get(ACT);}
    public int trust(){return entityData.get(BEADS);}
    public float elapsed(float partial){return (float)(level().getGameTime()-entityData.get(WHEN))+partial;}
    public boolean leading(){return trail!=null;}
    public boolean delivering(){return delivery!=null;}
    public boolean canGreet(){
        return !leading() && !delivering() && rest<=0 && hold<=0 && !isInWater()
            && (act()==WALK || act()==WAIT || act()==GREET);
    }
    public boolean belongsTo(ServerPlayer user){return keeper==user && RuskBond.live(user)==this;}
    private void signal(int id){
        if(act()==id)return;
        entityData.set(ACT,id);
        entityData.set(WHEN,level().getGameTime());
    }
    private void perform(int id,int duration){
        getNavigation().stop();
        hold=duration;
        entityData.set(ACT,id);
        entityData.set(WHEN,level().getGameTime());
    }

    private @Nullable UUID self;
    private long nextGreeting;
    @Override public UUID individual(){return self==null?getUUID():self;}
    @Override public LifeHistory story(){return keeper==null?LifeHistory.EMPTY:RuskBond.stories(keeper);}
    @Override public void story(LifeHistory next){
        if(keeper!=null && belongsTo(keeper))RuskBond.remember(keeper,next);
    }
    void befriend(ServerPlayer player){
        keeper=player;
        self=RuskBond.friendOf(player.getUUID());
        nextGreeting=level().getGameTime()+99;
        entityData.set(BEADS,RuskBond.of(player).trust());
        perform(ALERT,13);
    }

    private void clear(ServerPlayer p){
        trail=null;
        delivery=null;
        friend=null;
        end=null;
        waiting=false;
        RuskBond.cancelSearch(p);
        getNavigation().stop();
        hold=0;
        still=0;
    }
    private void seek(ServerPlayer p,Track kind,Vec3 point){
        trail=kind;
        waiting=false;
        end=point;
        quiet=0;
        perform(FOLLOW_NOSE,17);
        playSound(SoundEvents.WOLF_AMBIENT_BABY.value(),.39F,1.084F);
        RuskBell.tell(p,"Rusk   ·   "+kind.name+"   ·   "+Scent.hint(p.position(),point)+". Ring to call him back.");
    }

    void trackGrave(ServerPlayer p){
        clear(p);
        var last=p.getLastDeathLocation().orElse(null);
        if(last==null)RuskBell.tell(p,"The compass is still. Rusk nudges your hand.");
        else if(last.dimension()!=level().dimension())RuskBell.tell(p,"That trail is in another world. Show him the recovery compass when you get there.");
        else if(Scent.close(p.position(),Vec3.atBottomCenterOf(last.pos())))
            RuskBell.tell(p,"Rusk turns in a circle. You're standing where the trail ended.");
        else{
            RuskBond.findAfterDeath(p);
            seek(p,Track.GRAVE,Vec3.atBottomCenterOf(last.pos()));
        }
    }
    private void trackDoor(ServerPlayer p){
        clear(p);
        var home=p.getRespawnConfig();
        if(home==null)RuskBell.tell(p,"Sleep in a bed and show him your compass again.");
        else if(home.respawnData().dimension()!=level().dimension())
            RuskBell.tell(p,"Your bed is in another world. Rusk flattens one ear against the compass.");
        else if(Scent.close(p.position(),Vec3.atBottomCenterOf(home.respawnData().pos())))
            RuskBell.tell(p,"There's a black hair on the pillow. He knows this place.");
        else seek(p,Track.HOME,Vec3.atBottomCenterOf(home.respawnData().pos()));
    }
    private void trackStory(ServerPlayer p){
        clear(p);
        int reach=28+trust()*4;
        var voice=p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(reach,14,reach),
            a->a!=this && a.distanceToSqr(p)>9 && a.distanceToSqr(p)<=reach*reach && FolkTalk.unheard(p,a))
            .stream().min(Comparator.comparingDouble(a->a.distanceToSqr(p))).orElse(null);
        if(voice==null){
            RuskBell.tell(p,"Rusk hasn't found a new voice nearby. Try the next street, or show him a compass for home.");
            perform(WAIT,43);
        }else{
            friend=voice.getUUID();
            seek(p,Track.FRIEND,voice.position());
        }
    }
    void ring(ServerPlayer p){
        if(!belongsTo(p))return;
        if(trail==null && delivery==null)trackStory(p);
        else{
            clear(p);
            RuskBell.tell(p,"Rusk falls back into step beside you.");
        }
    }

    private static boolean fish(ItemStack hand){
        return hand.is(Items.COD) || hand.is(Items.SALMON) || hand.is(Items.COOKED_COD) || hand.is(Items.COOKED_SALMON);
    }
    private void feed(ServerPlayer p,ItemStack meal){
        if(!ItemStack.isSameItemSameComponents(meal,new ItemStack(meal.getItem()))){
            RuskBell.tell(p,"That's a special fish. Try a plain piece of cod or salmon.");
            return;
        }
        var before=RuskBond.of(p);
        var after=before.dine(floorDiv(level().getOverworldClockTime(),24000L));
        if(before==after){
            RuskBell.tell(p,"He puts his chin on your knee. One fish was enough for today.");
            return;
        }
        String dish=meal.is(Items.SALMON) || meal.is(Items.COOKED_SALMON)?"salmon":"cod";
        if(!p.isCreative())meal.shrink(1);
        Life.remember(this,p,LifeHistory.Event.FED,dish);
        Life.remember(p,this,LifeHistory.Event.SHARED,"rusk_"+dish);
        after.keep(p);
        entityData.set(BEADS,after.trust());
        perform(MEAL,47);
        p.level().sendParticles(ParticleTypes.HEART,getX(),getY()+1.09,getZ(),4,.184,.13,.179,.023);
        playSound(SoundEvents.GENERIC_EAT.value(),.421F,1.416F);
        String comment=switch(before.trust()){
            case 0->"He waits until you've let go. The whole fish goes down in two bites.";
            case 1->"You know the spot now. Just under his left ear, where the fur grows backwards.";
            case 2->"He brings you his old blue ribbon. He'll hear you struggling in the water eight blocks away.";
            case 3->"He eats half and nudges the other half towards you. You nudge it back.";
            case 4->"Your sleeve smells like fish. He leans against you all the way through breakfast.";
            case 5->"He gives you his good paw, then the other one. No limp today.";
            case 6->"He turns his tag over for you. Someone has scratched two names on the back. He can reach you eleven blocks out.";
            default->"He knows the sound of your pack opening. He already has his paw on your knee.";
        };
        RuskBell.tell(p,"Rusk   ·   "+after.trust()+"/7   ·   "+comment);
    }

    @Override public InteractionResult mobInteract(Player player,InteractionHand where){
        var hand=player.getItemInHand(where);
        if(hand.is(RuskBell.BELL))return InteractionResult.PASS;
        if(!hand.isEmpty() && !fish(hand) && !hand.is(Items.BREAD) && !hand.is(Items.COMPASS)
            && !hand.is(Items.RECOVERY_COMPASS) && !hand.is(Items.FEATHER))return InteractionResult.PASS;
        if(!(player instanceof ServerPlayer p))return InteractionResult.SUCCESS;
        if(!belongsTo(p) || !p.isAlive() || p.isSpectator() || distanceToSqr(p)>25 || !p.hasLineOfSight(this))
            return InteractionResult.PASS;
        long now=level().getGameTime();
        if(now-lastTouch<11 && now>=lastTouch)return InteractionResult.SUCCESS;
        lastTouch=now;
        if(hand.is(Items.BREAD)){
            if(delivery!=null)return InteractionResult.SUCCESS;
            var route=RuskDelivery.offer(this,p,where);
            if(route!=null){
                clear(p);
                delivery=route;
                signal(CARRY);
                playSound(SoundEvents.WOLF_PANT_BABY.value(),.464F,1.45F);
            }
            return InteractionResult.SUCCESS;
        }
        if(delivery!=null)clear(p);
        if(fish(hand))feed(p,hand);
        else if(hand.is(Items.COMPASS))trackDoor(p);
        else if(hand.is(Items.RECOVERY_COMPASS))trackGrave(p);
        else if(hand.is(Items.FEATHER))trackStory(p);
        else if(p.isShiftKeyDown())RuskBell.sendHome(p);
        else{
            perform(PAW,73);
            var b=RuskBond.of(p);
            playSound(SoundEvents.WOLF_PANT_BABY.value(),.496F,1.072F);
            p.level().sendParticles(ParticleTypes.HEART,getX(),getY()+1.09,getZ(),2,.164,.11,.15,.026);
            String comment=b.supper()>=floorDiv(level().getOverworldClockTime(),24000L)?
                "Breakfast again at dawn.":"He'd like a piece of cod or salmon.";
            String ready=now>=b.safeAfter()?"He can get you air within "+b.reach()+" blocks.":
                "Catching his breath for "+((b.safeAfter()-now+19)/20)+"s.";
            RuskBell.tell(p,"Rusk   ·   "+b.trust()+"/7   ·   "+comment+" "+ready+" A feather for a new friend, a compass for home, a recovery compass for your last trail.");
        }
        return InteractionResult.SUCCESS;
    }

    private void rescue(ServerLevel level,ServerPlayer p){
        if(!p.isUnderWater() || p.getAirSupply()>45 || p.isCreative() ||
                p.hasEffect(MobEffects.WATER_BREATHING))return;
        var before=RuskBond.of(p);
        var after=before.save(level.getGameTime(),p.getAirSupply(),true,distanceToSqr(p));
        if(before==after)return;
        after.keep(p);
        Life.remember(this,p,LifeHistory.Event.RESCUE,"found_air");
        Life.remember(p,this,LifeHistory.Event.RESCUE,"blue_ribbon");
        p.setAirSupply(p.getMaxAirSupply());
        p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING,20*after.seconds(),0,false,true,true));
        var a=getEyePosition();
        var b=p.getEyePosition();
        for(int i=0;i<=14;i++){
            var bubble=a.lerp(b,i/14.);
            level.sendParticles(ParticleTypes.BUBBLE,bubble.x,bubble.y,bubble.z,2,.094,.123,.102,.023);
        }
        level.playSound(null,p.blockPosition(),SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE,net.minecraft.sounds.SoundSource.NEUTRAL,.714F,1F);
        RuskBell.tell(p,"A cold nose against your wrist. Rusk has found you!   ·   "+after.seconds()+"s of air.");
        rest=67;
        perform(ALERT,12);
    }

    private void headFor(ServerLevel level,Vec3 goal,double speed){
        if(isInWater()){
            var v=goal.subtract(position());
            if(v.horizontalDistanceSqr()>.26){
                double d=v.horizontalDistance();
                setYRot(Mth.rotLerp(.236F,getYRot(),(float)toDegrees(atan2(-v.x,v.z))));
                setDeltaMovement(getDeltaMovement().add(v.x*.053/d,0,v.z*.053/d));
                if(horizontalCollision)getJumpControl().jump();
            }
            return;
        }
        if(tickCount%10!=0)return;
        var point=BlockPos.containing(goal);
        for(int y:new int[]{0,1,-1,2,-2}){
            var check=point.offset(0,y,0);
            if(!RuskBell.safe(level,check))continue;
            if(getNavigation().moveTo(goal.x,check.getY(),goal.z,speed))return;
        }
    }

    private void follow(ServerLevel level,ServerPlayer p,double range){
        getLookControl().setLookAt(p,27,31);
        if(range>6.25){
            still=0;
            signal(WALK);
            headFor(level,p.position(),range>52?1.246:1.033);
        }else{
            still=min(100,still+1);
            if(range<3 || still>22)getNavigation().stop();
            if(still>35 && trail==null && rest==0 && range<5.8 && !isInWater() && onGround()
                    && level.getGameTime()>=nextGreeting && hasLineOfSight(p)){
                nextGreeting=level.getGameTime()+436+Life.trait(this,Trait.PATIENCE)*6;
                if(checkIn(p,level.getGameTime()))return;
            }
            signal(still>53?WAIT:WALK);
        }
    }

    // Give a hint through movement before the one-line thought. Never
    // interrupt a scent, a delivery, swimming or an actual call for air.
    private boolean checkIn(ServerPlayer p,long now){
        var entry=story().last(p.getUUID(),LifeHistory.Event.RESCUE);
        boolean saved=entry!=null && now>=entry.when() && now-entry.when()<4800;
        String note;
        int posture;
        if(p.isSleeping()){
            signal(WAIT);return true;
        }else if(p.getHealth()<p.getMaxHealth()*.45F){
            note="His nose finds the cut before you do.";
            posture=FOLLOW_NOSE;
        }else if(saved && (p.isInWater() || p.fishing!=null || p.isHolding(Items.FISHING_ROD))){
            note="He noses your sleeve away from the water. It's the same cuff he pulled on last time.";
            posture=ALERT;
        }else if(p.fishing!=null && Life.trait(this,Trait.CURIOSITY)+4*trust()>55){
            note="One ear follows the float. The other is waiting for the fish.";
            posture=FOLLOW_NOSE;
        }else if(trust()>=RuskBond.FRIEND && Life.trait(this,Trait.PLAYFULNESS)+6*trust()>65){
            note="A paw settles on your boot. He's found the loose lace again.";
            posture=PAW;
        }else return false;
        perform(posture,27);
        if(now-lastTouch>230 && !p.isSleeping() && p.getLastHurtByMob()==null){
            var previous=story().last(p.getUUID(),LifeHistory.Event.MET);
            String what=saved?"river_cuff":posture==PAW?"loose_lace":"nose";
            if(previous==null || previous.when()+4800<now){
                Life.remember(this,p,LifeHistory.Event.MET,what);
                dev.wildercord.folk.Aside.to(p,this,"Rusk",note,false);
            }
        }
        return true;
    }

    private boolean lead(ServerLevel level,ServerPlayer p,double range){
        if(trail==null || end==null)return false;
        if(trail==Track.FRIEND){
            if(friend==null || !(level.getEntity(friend) instanceof LivingEntity who) || !who.isAlive()
                    || who.isInvisibleTo(p) || who.distanceToSqr(p)>72*72){
                clear(p);
                RuskBell.tell(p,"The scent stops here. Try the bell again.");
                return false;
            }
            end=who.position();
        }
        if(Scent.close(p.position(),end)){
            String message=switch(trail){
                case FRIEND->"Rusk looks up at a new face. Take a moment to speak to them.";
                case HOME->"A few hairs on your pillow. Home.";
                case GRAVE->"Rusk touches the ground where he lost your trail.";
            };
            Life.remember(this,p,LifeHistory.Event.TRIP,switch(trail){
                case FRIEND->"rusk_friend";
                case HOME->"rusk_home";
                case GRAVE->"rusk_last_trail";
            });
            clear(p);
            playSound(SoundEvents.WOLF_AMBIENT_BABY.value(),.471F,1.217F);
            RuskBell.tell(p,message);
            perform(PAW,46);
            return true;
        }
        if(--quiet<=0){
            p.sendOverlayMessage(Component.literal(trail.name+"   ·   "+Scent.hint(p.position(),end)).withStyle(ChatFormatting.GOLD));
            quiet=36;
        }
        // Let the walker catch up. Stop short of standing on the speaker.
        if(range>(waiting?12.25:34) || distanceToSqr(end)<2.34 || (range>9 && end.distanceToSqr(p.position())<range)){
            getNavigation().stop();
            waiting=true;
            getLookControl().setLookAt(p,23,33);
            still=min(100,still+1);
            if(still==19)playSound(SoundEvents.WOLF_PANT_BABY.value(),.383F,1.045F);
            signal(still>37?WAIT:ALERT);
            return true;
        }
        waiting=false;
        still=0;
        signal(FOLLOW_NOSE);
        var next=Scent.lead(p.position(),end,trust());
        getLookControl().setLookAt(next.x,next.y+.4,next.z,18,18);
        if(distanceToSqr(next)>.91)headFor(level,next,.898);
        else getNavigation().stop();
        return true;
    }

    private boolean carry(ServerPlayer p,RuskDelivery route){
        var pupil=route.find(p);
        if(pupil==null || isInWater() || rest>0 || distanceToSqr(p)>18*18){
            delivery=null;
            getNavigation().stop();
            RuskBell.tell(p,"Rusk turns back. You've still got the bread.");
            signal(WALK);
            return false;
        }
        boolean near=RuskDelivery.contact(this,pupil);
        getLookControl().setLookAt(pupil,29,28);
        if(route.approach(near)){
            delivery=null;
            if(!route.deliver(this,pupil,p)){
                signal(WALK);
                return false;
            }
            Life.remember(this,pupil.getUUID(),LifeHistory.Event.HELP,"carried_bread",p,1);
            Life.remember(pupil,individual(),LifeHistory.Event.FED,"rusk_bread",p,1);
            p.level().sendParticles(ParticleTypes.HEART,pupil.getX(),pupil.getEyeY()+.22,pupil.getZ(),4,.19,.12,.22,.03);
            playSound(SoundEvents.WOLF_AMBIENT_BABY.value(),.36F,1.32F);
            perform(PAW,32);
            return true;
        }
        if(near){
            pupil.reachForBread(this);
            getNavigation().stop();
            getMoveControl().setWantedPosition(getX(),getY(),getZ(),0);
            if(onGround()){
                var v=getDeltaMovement();
                double gap=pupil.position().subtract(position()).horizontalDistance();
                double glide=RuskDelivery.glide(gap,v.horizontalDistance());
                setDeltaMovement(v.multiply(glide,1,glide));
            }
            signal(PRESENT);
        }else{
            if(getNavigation().isDone() || tickCount%9==0)getNavigation().moveTo(pupil,1.06);
            signal(CARRY);
        }
        return true;
    }

    @Override protected void customServerAiStep(ServerLevel level){
        var p=keeper;
        if(p==null || !belongsTo(p) || p.level()!=level || !p.isAlive() || p.isRemoved() || p.isSpectator()){
            discard();
            return;
        }
        rescue(level,p);
        if(delivery!=null && carry(p,delivery))return;
        double range=distanceToSqr(p);
        if(hold>0 && range<50 && !isInWater()){
            hold--;
            getLookControl().setLookAt(p,17,24);
            return;
        }
        hold=0;
        if(!isInWater() && onGround()){
            boolean shake=soaked>36;
            soaked=0;
            if(shake && range<31){
                playSound(SoundEvents.WOLF_SHAKE,.412F,1.282F);
                level.sendParticles(ParticleTypes.SPLASH,getX(),getY()+.46,getZ(),27,.32,.17,.32,.094);
                perform(SHAKE,23);
                return;
            }
        }
        if(rest>0)rest--;
        if(canGreet() && dev.wildercord.folk.OfferedHand.greeting(this,level)){
            still=0;
            signal(GREET);
            return;
        }
        if(p.isUnderWater() || rest>0 || range>13*13 || !lead(level,p,range))follow(level,p,range);
        if(isInWater()){
            soaked=min(60,soaked+1);
            signal(SWIM);
        }
    }
}
