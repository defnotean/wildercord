package dev.wildercord.aura.world;

import java.util.List;
import dev.wildercord.folk.FolkTalk;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** A residential member of a great school. Practice weapons are parts
 * of the model. There is no attack goal, damage volume or dropped sword. */
public final class SectMember extends PathfinderMob {
    private static final EntityDataAccessor<Integer> RANK=SynchedEntityData.defineId(SectMember.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> HOUSE=SynchedEntityData.defineId(SectMember.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SEAT=SynchedEntityData.defineId(SectMember.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(SectMember.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> CHANGED=SynchedEntityData.defineId(SectMember.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Integer> FITNESS=SynchedEntityData.defineId(SectMember.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> START=SynchedEntityData.defineId(SectMember.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Integer> MATCH=SynchedEntityData.defineId(SectMember.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<BlockPos> INLAY=SynchedEntityData.defineId(SectMember.class,EntityDataSerializers.BLOCK_POS);
    public long lessonHands(){return entityData.get(HANDS);}
    void lessonHands(long value){entityData.set(HANDS,value);}
    private final SectSparring sparring=new SectSparring();
    public SectSparring sparring(){return sparring;}
    public long matchStart(){return entityData.get(START);}
    public int matchCode(){return entityData.get(MATCH);}
    public BlockPos matchMark(){return entityData.get(INLAY);}
    void match(int code,long time,BlockPos origin){
        if(lessonHands()!=0)lessonHands(0);
        entityData.set(MATCH,code);
        entityData.set(INLAY,origin);
        entityData.set(START,time);
    }
    private final SectGather gathering=new SectGather();
    public SectGather gathering(){return gathering;}
    public void setGrounds(boolean enabled){gathering.grounds(enabled);}
    private static final EntityDataAccessor<Component> VOICE=SynchedEntityData.defineId(SectMember.class,EntityDataSerializers.COMPONENT);
    private static final EntityDataAccessor<Long> FADE=SynchedEntityData.defineId(SectMember.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Integer> WRIST=SynchedEntityData.defineId(SectMember.class,EntityDataSerializers.INT);
    public int wrist(){return entityData.get(WRIST);}
    void wrist(int condition){if(wrist()!=condition)entityData.set(WRIST,condition);}
    private final SpareLesson chippedStone=new SpareLesson();
    private final SectExchange exchange=new SectExchange();
    private SectFriends friends=new SectFriends(SectCast.NOVICE,0);
    public SectFriends friends(){return friends;}
    SectExchange exchange(){return exchange;}
    final SectOuting outing=new SectOuting();
    private final SectCompany company=new SectCompany();
    public SectCompany company(){return company;}
    @Nullable SchoolCircle circle;
    public boolean inCircle(){return circle!=null;}
    public int classBeat(){return circle==null?-1:circle.elapsed(level().getGameTime());}
    private static final EntityDataAccessor<Long> PAGES=SynchedEntityData.defineId(SectMember.class,EntityDataSerializers.LONG);
    /** Positive for the reader, negative for the listener. A zero
     * timestamp is reserved for a free pair of hands. */
    public long pages(){return entityData.get(PAGES);}
    void pages(long pose){entityData.set(PAGES,pose);}
    final SchoolNews news=new SchoolNews();
    private static final EntityDataAccessor<Long> GUEST=SynchedEntityData.defineId(SectMember.class,EntityDataSerializers.LONG);
    public long guestAtFire(){return entityData.get(GUEST);}
    void guestAtFire(long mark){entityData.set(GUEST,mark);}
    private static final EntityDataAccessor<Long> LANTERN=SynchedEntityData.defineId(SectMember.class,EntityDataSerializers.LONG);
    final SchoolLantern lamp=new SchoolLantern();
    public long lantern(){return entityData.get(LANTERN);}
    void lantern(long value){entityData.set(LANTERN,value);}
    public boolean readingNews(){return news.active();}
    boolean busy(){return outing.active() || lantern()!=0 || news.active() || plate()!=0 || visitor!=null || company.busy() || inCircle();}
    boolean holdingClass(ServerPlayer guest){return !outing.active() && visitor==guest && !company.busy() && !inCircle();}
    boolean onDuty(long clock){return hearth.working() || gathering.active(clock) || exchange.inConversation() || matchStart()!=0 || sparring.reviewing();}
    void attend(SectDuty action){act(action.ordinal());}
    void tell(Component words,long end){
        entityData.set(VOICE,words);
        entityData.set(FADE,end);
    }
    public long speechEnd(){return entityData.get(FADE);}
    public Component words(){return entityData.get(VOICE);}
    void quiet(){
        if(speechEnd()>0)entityData.set(FADE,0L);
    }
    void say(String phrase,SectMember to,long end){
        if(speechEnd()==end)return;
        entityData.set(VOICE,Component.translatable("sect.wildercord.live."+phrase,to.person().nameIn(campus)));
        entityData.set(FADE,end);
    }

    private final SectHearth hearth=new SectHearth();
    SectHearth kitchen(){return hearth;}
    private DiscipleLife life=new DiscipleLife(SectCast.NOVICE,0);

    public int food(){return entityData.get(FITNESS)&31;}
    public int energy(){return (entityData.get(FITNESS)>>>5)&127;}
    public int strength(){return (entityData.get(FITNESS)>>>12)&127;}
    public int power(){return (entityData.get(FITNESS)>>>19)&127;}
    public DiscipleLife life(){return life;}
    /** A small shared snack. Leave the favourite meal and its personal
     * conversation open. A stranger cannot spend another visitor's turn. */
    public boolean readyForSnack(ServerPlayer host){
        if(!resident() || !isAlive() || level()!=host.level() || Friendship.of(host,this).affinity()<8)return false;
        if(busy() && !(company.with(host) && company.walking()))return false;
        return duty()!=SectDuty.SLEEP && duty()!=SectDuty.SNOOZE && !life.ateRecently(level().getGameTime()) && !life.full();
    }
    private static final EntityDataAccessor<Long> PLATE=SynchedEntityData.defineId(SectMember.class,EntityDataSerializers.LONG);
    // A negative clock reaches for a loaf, a positive one is eating.
    // It is only a pose. The delivery still checks the owner, held stack,
    // contact, hunger and relationship at the instant the dog lets go.
    private static final EntityDataAccessor<Long> CRUST=SynchedEntityData.defineId(SectMember.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Float> BREAD_YAW=SynchedEntityData.defineId(SectMember.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Long> PRACTICE=SynchedEntityData.defineId(SectMember.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Long> HANDS=SynchedEntityData.defineId(SectMember.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Byte> CORRECTION=SynchedEntityData.defineId(SectMember.class,EntityDataSerializers.BYTE);
    // This transient flag keeps both blades in hand between a spoken turn
    // and its answer. It never restores a cancelled lesson on reload.
    private static final EntityDataAccessor<Boolean> BETWEEN_PASSES=
        SynchedEntityData.defineId(SectMember.class,EntityDataSerializers.BOOLEAN);
    public boolean betweenPasses(){return entityData.get(BETWEEN_PASSES);}
    void betweenPasses(boolean active){entityData.set(BETWEEN_PASSES,active);}
    CourtCoach coach=new CourtCoach();
    public int coaching(){return entityData.get(CORRECTION);}
    void coaching(int motion){if(coaching()!=motion)entityData.set(CORRECTION,(byte)motion);}
    private int practicePace(){
        return PracticeClock.tempo(dev.wildercord.folk.Life.trait(this,dev.wildercord.folk.Temperament.Trait.DISCIPLINE),
            dev.wildercord.folk.Life.trait(this,dev.wildercord.folk.Temperament.Trait.CAUTION));
    }
    int classStart(long start){
        long stamp=PracticeClock.inClass(start,DiscipleForm.of(person(),rank()),school(),practicePace(),strength(),power());
        coaching(0);
        entityData.set(PRACTICE,stamp);
        return (int)stamp&255;
    }
    /** A late observer gets the current throw directly from the server.
     * The next change of rate waits for the return to guard. */
    public DiscipleForm.Stroke practice(float partial){
        var form=DiscipleForm.of(person(),rank());
        long now=level().getGameTime();
        if(matchStart()!=0 || duty()!=SectDuty.DRILL && duty()!=SectDuty.TAKE)
            return form.sample(now,partial,strength(),power());
        long cycle=entityData.get(PRACTICE);
        if(level() instanceof ServerLevel && (!PracticeClock.valid(cycle)
                || !inCircle() && Math.floorMod(now-PracticeClock.start(cycle),(int)cycle&255)==0)){
            long next=PracticeClock.next(cycle,now,form,school(),practicePace(),strength(),power(),getUUID().hashCode());
            if(next!=cycle)entityData.set(PRACTICE,cycle=next);
        }
        return PracticeClock.valid(cycle)?PracticeClock.sample(cycle,now,partial,form,school()).coached(
            duty()==SectDuty.DRILL?coaching():0):
            form.sample(now,partial,strength(),power());
    }
    public float breadYaw(){return entityData.get(BREAD_YAW);}
    private long lastOffer;
    public long crust(){return entityData.get(CRUST);}
    public void reachForBread(dev.wildercord.pet.RuskHound dog){
        long now=level().getGameTime();
        if(crust()>=0 || lastOffer+1<now)entityData.set(CRUST,-now-1);
        lastOffer=now;
        getNavigation().stop();
        double x=dog.getX()-getX(),z=dog.getZ()-getZ();
        float target=(float)Math.toDegrees(Math.atan2(-x,z));
        // The mobile body's turn interpolator can lag a short contact.
        // Send the actual bearing, keeping it through the goodbye.
        if(Math.abs(net.minecraft.util.Mth.wrapDegrees(target-breadYaw()))>.75F)
            entityData.set(BREAD_YAW,target);
        face(net.minecraft.util.Mth.rotLerp(.41F,getYRot(),target));
        getLookControl().setLookAt(dog,57,39);
    }
    private boolean awaitingBread(long now){
        long stamp=crust();
        if(stamp==0)return false;
        if(stamp<0 && now>=lastOffer && now<=lastOffer+1 && !isSleeping() && !isPassenger()
                && visitor==null && !inCircle() && !onDuty(level().getOverworldClockTime())
                && (!company.busy() || company.walking())){
            getNavigation().stop();
            return true;
        }
        if(stamp<0 || now+1<stamp || now+1-stamp>=56 || duty()!=SectDuty.EAT)entityData.set(CRUST,0L);
        return false;
    }
    final SharedPlate lunch=new SharedPlate();
    public long plate(){return entityData.get(PLATE);}
    void plate(long pose){entityData.set(PLATE,pose);}
    private final CampGuest camp=new CampGuest();
    public dev.wildercord.world.sites.oathhold.WildCamp favouriteAnimal(){
        return LittlePromise.favourite(person(),campus());
    }
    public void watchFire(ServerPlayer host){
        camp.watch(this,host);
    }
    public boolean shareFire(ServerPlayer host,dev.wildercord.world.sites.oathhold.Quilt cloth){
        if(!resident() || !isAlive() || level()!=host.level() || Friendship.of(host,this).affinity()<8
                || isSleeping() || duty()==SectDuty.SLEEP || duty()==SectDuty.SNOOZE || duty()==SectDuty.EAT
                || onDuty(level().getOverworldClockTime()) || speechEnd()>level().getGameTime()
                || (busy() && !(company.with(host) && company.walking())))return false;
        long now=level().getGameTime();
        boolean first=Friendship.record(host,this,Friendship.Part.CAMP,2,0);
        boolean eating=false;
        if(first){
            if(cloth.wind())life.catchBreath(6+cloth.strength());
            else if(!life.ateRecently(now))eating=life.feed(2+cloth.strength(),now);
            updateFitness();
            var words=CampGuest.reply(person(),cloth);
            tell(words,now+98);
            host.sendSystemMessage(getName().copy().append("   ").append(words));
            camp.settle(host,now,eating);
        }
        return true;
    }

    public boolean catchApple(ServerPlayer host){
        if(!takeRoll(host))return false;
        boolean first=Friendship.record(host,this,Friendship.Part.CATCH,2,0);
        var line=Component.literal(dev.wildercord.world.sites.oathhold.FruitFly.answer(person(),first));
        tell(line,level().getGameTime()+76);
        host.sendSystemMessage(getName().copy().append("   ").append(line));
        return true;
    }
    public boolean wantsBread(ServerPlayer host){
        return food()<=15 && !isSleeping() && duty()!=SectDuty.EAT && speechEnd()<=level().getGameTime() &&
            !onDuty(level().getOverworldClockTime()) && visitor==null && readyForSnack(host);
    }
    public boolean fromRusk(ServerPlayer host,dev.wildercord.pet.RuskHound dog){
        if(!wantsBread(host) || !dog.belongsTo(host) || !takeRoll(host))return false;
        boolean first=Friendship.record(host,this,Friendship.Part.RUSK,2,0);
        attend(SectDuty.EAT);
        entityData.set(CRUST,level().getGameTime()+1);
        getNavigation().stop();
        getLookControl().setLookAt(dog,57,39);
        var words=Component.literal(dev.wildercord.pet.RuskDelivery.answer(person(),first));
        tell(words,level().getGameTime()+87);
        host.sendSystemMessage(getName().copy().append("   ").append(words));
        return true;
    }
    public boolean takeRoll(ServerPlayer host){
        long now=level().getGameTime();
        if(!readyForSnack(host) || !life.feed(5,now))return false;
        life.brighten(now);
        company.snack();
        updateFitness();
        return true;
    }
    public void updateFitness(){
        entityData.set(FITNESS,life.food()|(life.rest()<<5)|(life.strength()<<12)|(life.effective()<<19));
    }

    public static final int STILL=0,WORK=1,BOW=2,TALK=3,REST=4;
    private final BlockPos[] posts=new BlockPos[4];
    private List<BlockPos> aisles=List.of();
    private List<BlockPos> paths=List.of();
    private float yaw;
    private int campus;
    private long until;
    private long speaking;
    private @Nullable Player visitor;
    private SectDay.@Nullable Plan schedule;
    private @Nullable BlockPos destination;
    private float purposeYaw;
    private int nextPathTick;
    private boolean bothPresent;
    private int attempts;
    private BlockPos east=BlockPos.ZERO, north=BlockPos.ZERO, center=BlockPos.ZERO;

    // A transient pose detail rides with the existing duty. Prayer and a
    // walk to see the sky still count as rest to DiscipleLife and the
    // visitor book. Late observers immediately see the right stance.
    private static final int SKY_WATCH=1<<8;
    public boolean skyWatch(){return (entityData.get(ACTION)&SKY_WATCH)!=0;}
    public SectDuty duty(){return SectDuty.of(action());}
    public double stride(){
        return switch(person()){
            case SPRINTER, RUNNER -> .96;
            case SLEEPER, ELDER, ARCHIVIST -> .62;
            case VOTARY, SENTINEL, READER -> .68;
            case NOVICE, ANGLER, SWEEPER -> .84;
            default -> .765;
        };
    }
    public boolean resident(){return aisles.size()==8;}
    public long address(){return center.asLong();}
    public SectPantry.Dish lastDish(){return hearth.last();}
    public SectDay.Plan plan(){
        long time=level().getOverworldClockTime();
        var calendar=SectDay.now(person(),time,campus);
        if(!resident())return calendar;
        var trip=gathering.choose(this,calendar,time);
        if(trip!=calendar)return trip;
        var visit=outing.choose(calendar);
        if(visit!=calendar)return visit;
        var chores=hearth.choose(this,calendar,time);
        if(chores!=calendar)return chores;
        var lesson=SpareLesson.duty(this,calendar,time);
        return lesson==calendar?exchange.choose(this,chores):lesson;
    }
    void reconsider(){schedule=null;}
    public BlockPos destination(){return destination==null?blockPosition():destination;}

    int across(BlockPos delta){return east.getX()*delta.getX()+east.getZ()*delta.getZ();}
    int inward(BlockPos delta){return north.getX()*delta.getX()+north.getZ()*delta.getZ();}
    BlockPos local(int x,int z){return center.offset(east.multiply(x)).offset(north.multiply(z));}

    public BlockPos positionFor(SectDay.Plan task){
        return switch(task.place()){
            case MARK -> post(SectRole.Period.DRILL);
            case DESK -> post(SectRole.Period.READING);
            case TABLE -> post(SectRole.Period.SUPPER);
            case BED -> task.duty()==SectDuty.SLEEP?mat():post(SectRole.Period.VIGIL);
            case COURT -> local(task.x(),task.z());
        };
    }

    public SectMember(EntityType<? extends SectMember> type,Level level){
        super(type,level);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes(){
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,28).add(Attributes.FOLLOW_RANGE,64)
            .add(Attributes.MOVEMENT_SPEED,.34).add(Attributes.KNOCKBACK_RESISTANCE,1);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder){
        super.defineSynchedData(builder);
        builder.define(RANK,0);
        builder.define(HOUSE,0);
        builder.define(SEAT,0);
        builder.define(ACTION,STILL);
        builder.define(CHANGED,0L);
        builder.define(FITNESS,0);
        builder.define(VOICE,Component.empty());
        builder.define(WRIST,0);
        builder.define(FADE,0L);
        builder.define(START,0L);
        builder.define(PLATE,0L);
        builder.define(CRUST,0L);
        builder.define(BREAD_YAW,0F);
        builder.define(PRACTICE,0L);
        builder.define(PAGES,0L);
        builder.define(LANTERN,0L);
        builder.define(GUEST,0L);
        builder.define(MATCH,0);
        builder.define(INLAY,BlockPos.ZERO);
        builder.define(HANDS,0L);
        builder.define(CORRECTION,(byte)0);
        builder.define(BETWEEN_PASSES,false);
    }

    public SectRole rank(){return SectRole.get(entityData.get(RANK));}
    public int school(){return entityData.get(HOUSE);}
    public void recordSchool(int seed){campus=seed;}
    public int campus(){return campus;}
    public SectCast person(){return SectCast.at(seat());}
    public int seat(){return entityData.get(SEAT);}
    public int action(){return entityData.get(ACTION)&~SKY_WATCH;}
    public long changed(){return entityData.get(CHANGED);}
    public BlockPos post(SectRole.Period when){
        return posts[when.ordinal()]==null?blockPosition():posts[when.ordinal()];
    }

    public void assign(String house,SectRole role,int seat,String name,float facing,
                       BlockPos training,BlockPos study,BlockPos supper,BlockPos night){
        entityData.set(HOUSE,SectRole.school(house));
        entityData.set(RANK,role.ordinal());
        entityData.set(SEAT,seat);
        life=new DiscipleLife(person(),campus);
        friends=new SectFriends(person(),campus);
        updateFitness();
        yaw=facing;
        posts[0]=training.immutable();
        posts[1]=study.immutable();
        posts[2]=supper.immutable();
        posts[3]=night.immutable();
        snapTo(training.getX()+.5,training.getY(),training.getZ()+.5,yaw,0);
        face();
        setCustomName(Component.translatable("sect.wildercord.name",name,role.title()));
        act(WORK);
    }

    /** Walk long trips in legs. Querying the opposite wing from inside
     * a room would exceed mob navigation range. Never force-load it. */
    public void courtyard(List<BlockPos> route){
        aisles=List.copyOf(route);
        if(!resident())return;
        east=route.get(6).subtract(route.get(0));
        north=route.get(0).subtract(route.get(1));
        east=new BlockPos(Integer.signum(east.getX()),0,Integer.signum(east.getZ()));
        north=new BlockPos(Integer.signum(north.getX()),0,Integer.signum(north.getZ()));
        center=route.getFirst().offset(east.multiply(44)).offset(north.multiply(-12));
        var walk=new java.util.ArrayList<>(aisles);
        // Follow the northern colonnade between library and classroom.
        // Cutting repeatedly across the central paving wastes a full bell.
        walk.add(local(-22,14));
        walk.add(local(22,17));
        for(int s:new int[]{-1,1}){
            walk.add(local(49*s,1));
            walk.add(local(70*s,0));
            walk.add(local(85*s,0));
        }
        paths=List.copyOf(walk);
    }

    private BlockPos nextStop(BlockPos goal){
        if(resident()){
            var here=blockPosition().subtract(center);
            int x=across(here),z=inward(here);
            int tx=across(goal.subtract(center)),tz=inward(goal.subtract(center));
            if(x>20 && x<39 && z<=-20 && tx>42 && tz>=-20)return local(34,-16);
            // The seats behind the range have their own service door.
            // Walking all the way round the kitchen takes most of a bell.
            if(x>71 && tx>=66 && tx<=69 && tz<-3){
                if(z<-3)return local(74,0);
                return local(68,-4);
            }
        }
        if(resident() && seat()>=12){
            // A direct partial path ends below the pillow. Use the two
            // stair landings as separate targets, also on the way down.
            int wing=seat()<16?-1:1;
            var foot=local(52*wing,-12+8*wing);
            var top=local(62*wing,-12+8*wing).above(8);
            boolean upstairs=goal.getY()==top.getY();
            if(upstairs && getY()<top.getY()-.6 && foot.closerToCenterThan(position(),32)){
                if(getY()<=foot.getY()+.4 && !foot.closerToCenterThan(position(),1.45))return foot;
                return top;
            }
            if(!upstairs && getY()>foot.getY()+2 && top.closerToCenterThan(position(),26))
                return foot;
        }
        if(goal.closerToCenterThan(position(),38))return goal;
        BlockPos best=goal;
        double nearest=goal.distSqr(blockPosition());
        for(BlockPos via:paths){
            if(!via.closerToCenterThan(position(),39) || via.closerToCenterThan(position(),2))continue;
            double remaining=goal.distSqr(via);
            if(remaining<nearest){
                nearest=remaining;
                best=via;
            }
        }
        return best;
    }

    private void act(int next){
        if(entityData.get(ACTION)==next)return;
        entityData.set(ACTION,next);
        entityData.set(CHANGED,level().getGameTime());
    }

    private void face(){
        face(yaw);
    }

    void face(float facing){
        setYRot(facing);
        setYHeadRot(facing);
        setYBodyRot(facing);
        setXRot(0);
    }

    @Override protected void registerGoals(){goalSelector.addGoal(0,new FloatGoal(this));}
    @Override public boolean isPushable(){return false;}
    @Override public boolean removeWhenFarAway(double distance){return false;}
    @Override public boolean hurtServer(ServerLevel level,DamageSource source,float amount){
        return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurtServer(level,source,amount);
    }

    @Override protected void customServerAiStep(ServerLevel level){
        super.customServerAiStep(level);
        if(posts[0]==null)return;
        long now=level.getGameTime();
        if(resident() && (tickCount+seat()*7)%20==0){
            life.live(duty(),now,Math.floorDiv(level.getOverworldClockTime(),24000L));
            updateFitness();
        }
        if(outing.active())outing.tick(this,level,now);
        if(company.busy())company.hold(this,level,now);
        if(lamp.tick(this,now) || news.tick(this,now) || lunch.tick(this,now)){
            if(crust()!=0)entityData.set(CRUST,0L);
            return;
        }
        if(awaitingBread(now))return;
        if(now<until && visitor!=null && visitor.isAlive() && !visitor.isRemoved()
                && (!(visitor instanceof ServerPlayer guest) || now+54>=until || FolkTalk.listening(guest,this))
                && visitor.level()==level && distanceToSqr(visitor)<100){
            if(now>=speaking && action()==BOW)act(TALK);
            getLookControl().setLookAt(visitor,22,18);
            return;
        }
        visitor=null;
        if(circle!=null && circle.tick(this,level,now))return;
        if(camp.visit(this,now) || company.tick(this,level,now))return;
        if(resident()){
            gathering.update(this,level,level.getOverworldClockTime());
            if(chippedStone.tick(this,level,now))return;
            outing.invite(this,level,now);
            exchange.tick(level,this,level.getOverworldClockTime());
            if(!sparring.tick(this,level,now))day(level);
            return;
        }
        var period=SectRole.Period.at(level.getOverworldClockTime());
        BlockPos target=post(period);
        var nav=getNavigation();
        boolean change=!target.equals(destination);
        destination=target;
        if(!target.closerToCenterThan(position(),.8)){
            act(STILL);
            if(!change && (tickCount+seat()*7)%41!=0)return;
            if(!change && !nav.isDone())return;
            target=nextStop(target);
            if(!target.closerToCenterThan(position(),56) || !level.hasChunkAt(target))return;
            nav.moveTo(target.getX()+.5,target.getY(),target.getZ()+.5,.69);
            return;
        }
        if(!nav.isDone())nav.stop();
        if(period==SectRole.Period.DRILL){
            face();
            act(WORK);
        }else if(period==SectRole.Period.VIGIL){
            act(REST);
        }else{
            act(period==SectRole.Period.SUPPER && rank()==SectRole.SWEEPER?WORK:STILL);
            if((tickCount+seat())%35==0){
                Player guest=level.getNearestPlayer(this,4);
                if(guest!=null && !guest.isSpectator())getLookControl().setLookAt(guest,18,12);
            }
        }
    }

    /** The first twelve rooms are downstairs. Senior pupils sleep above
     * the west residence, staff above the east. Derive upper berths
     * from the existing aisles so old saves gain them as well. */
    public BlockPos mat(){
        if(seat()<12)return post(SectRole.Period.VIGIL);
        int index=seat()-12;
        return local(index<4?-55:index<8?55:60,-18+4*(index%4)).above(8);
    }

    /** A student's bed is two blocks behind the standing mat and is
     * used only if the matching head still exists and is unoccupied. */
    public BlockPos pillow(){
        return mat().offset(east.multiply(seat()<16?-2:2));
    }

    @Override public void tick(){
        super.tick();
        if(level().isClientSide() && lessonHands()!=0)LessonGuard.link(this);
        if(level() instanceof ServerLevel server){
            dev.wildercord.folk.Utterance.tick(this);
            boolean throwing=(duty()==SectDuty.DRILL || duty()==SectDuty.TAKE) && rank().sword() && matchStart()==0
                && isAlive() && hurtTime==0 && onGround() && !isPassenger() && !isSleeping()
                && server.getGameTime()-changed()>=5 && getDeltaMovement().horizontalDistanceSqr()<.0144;
            if(coach.waiting())coach.tick(this,server.getGameTime(),throwing && duty()==SectDuty.DRILL
                && resident() && !busy() && wrist()==0 && !life.tired() && !life.hungry() && !SpareLesson.reserved(this));
            if(throwing)PracticeSound.step(server,this);
        }
        if(!level().isClientSide() && isSleeping() && resident() &&
                (plan().duty()!=SectDuty.SLEEP || !level().getBlockState(pillow()).is(net.minecraft.tags.BlockTags.BEDS))){
            if(Math.floorMod(level().getOverworldClockTime(),24000)<6000)life.sleptThroughDawn();
            stopSleeping();
            updateFitness();
            reconsider();
        }
    }

    private @Nullable SectMember witness(ServerLevel level,SectDay.Plan conversation){
        var pair=SectDay.pair(conversation.event());
        var other=pair.pupil()==person()?pair.witness():pair.pupil();
        var participants=level.getEntitiesOfClass(SectMember.class,getBoundingBox().inflate(4.5),
            candidate->candidate.person()==other && candidate.campus()==campus && candidate.center.equals(center));
        for(var actor:participants){
            if(actor.isAlive() && actor.schedule!=null && actor.schedule.event()==conversation.event()
                    && actor.schedule.beat()==conversation.beat()
                    && actor.destination().closerToCenterThan(actor.position(),1.35)){
                return actor;
            }
        }
        return null;
    }

    private void day(ServerLevel level){
        if(isSleeping()){
            act(SectDuty.SLEEP.ordinal());
            return;
        }
        var nav=getNavigation();
        if(schedule==null || (tickCount+seat())%9==0){
            var next=plan();
            if(!next.equals(schedule)){
                schedule=next;
                destination=positionFor(next);
                var dir=east.multiply(next.lookX()).offset(north.multiply(next.lookZ()));
                purposeYaw=dir.equals(BlockPos.ZERO)?yaw:(float)Math.toDegrees(Math.atan2(-dir.getX(),dir.getZ()));
                nextPathTick=0;
                attempts=0;
                bothPresent=false;
                nav.stop();
            }
        }
        if(destination==null)return;
        // Navigation targets feet, not eye positions. Half-height floor
        // coverings and deceleration mustn't strand a pupil at a desk.
        boolean drill=schedule.duty()==SectDuty.DRILL;
        double dx=getX()-destination.getX()-.5,dz=getZ()-destination.getZ()-.5;
        if(Math.abs(getY()-destination.getY())>1 || dx*dx+dz*dz>(drill?.28:.65)){
            act((hearth.movingPot(schedule)?SectDuty.PROVISIONS:gathering.travel(schedule)).ordinal());
            if(tickCount<nextPathTick || !nav.isDone())return;
            nextPathTick=tickCount+Math.min(100,17+attempts*9);
            var stop=nextStop(destination);
            if(!stop.closerToCenterThan(position(),58) || !level.hasChunkAt(stop))return;
            // The default moveTo coordinates stop one node short. A
            // seat or a sparring mark must finish on the actual tile.
            var path=nav.createPath(stop,0);
            double pace=destination.closerToCenterThan(position(),28)?stride():stride()*1.24;
            if(path!=null && nav.moveTo(path,pace))attempts=0;
            else attempts=Math.min(10,attempts+1);
            return;
        }
        if(!nav.isDone())nav.stop();
        face(purposeYaw);
        var duty=schedule.duty();
        boolean caught=schedule.beat()==SectDay.Beat.CAUGHT;
        if(caught || schedule.beat()==SectDay.Beat.REPAIR){
            if((tickCount+seat())%9==0 || duty()==SectDuty.TRAVEL){
                var other=witness(level,schedule);
                bothPresent=other!=null;
                if(bothPresent)exchange.episode(this,schedule,level.getOverworldClockTime(),other);
            }
            if(caught && !bothPresent)duty=SectDuty.WAIT;
        }
        if(duty==SectDuty.SLEEP){
            BlockPos bed=pillow();
            var state=level.getBlockState(bed);
            if(state.is(net.minecraft.tags.BlockTags.BEDS)
                    && !state.getValue(net.minecraft.world.level.block.BedBlock.OCCUPIED)
                    && startSleeping(bed)){
                act(duty.ordinal());
                return;
            }
            duty=SectDuty.SNOOZE;
        }
        act(duty.ordinal() | (outing.lookout(schedule)?SKY_WATCH:0));
        var arrived=schedule;
        hearth.work(level,this,arrived,level.getOverworldClockTime());
        gathering.work(this,level,arrived,level.getOverworldClockTime());
        if(outing.active())outing.arrived(this,level,arrived);
        if(exchange.attending(this))return;
        if(duty==SectDuty.SOCIAL || duty==SectDuty.WATCH || duty==SectDuty.WAIT){
            if((tickCount+seat())%13==0){
                Player guest=level.getNearestPlayer(this,4);
                if(guest!=null && !guest.isSpectator())getLookControl().setLookAt(guest,25,12);
            }
        }
    }

    @Override public InteractionResult mobInteract(Player player,InteractionHand hand){
        if(hand!=InteractionHand.MAIN_HAND || player.isSpectator())return InteractionResult.PASS;
        if(player instanceof ServerPlayer helper && outing.use(this,helper))return InteractionResult.SUCCESS;
        if(player instanceof ServerPlayer bystander && !exchange.admits(this,bystander)){
            bystander.sendOverlayMessage(SchoolVisit.busy());
            return InteractionResult.SUCCESS;
        }
        var item=player.getItemInHand(hand);
        if(dev.wildercord.world.sites.oathhold.MorningEdition.issue(item)){
            if(player instanceof ServerPlayer server)SchoolNews.read(this,server,item);
            return InteractionResult.SUCCESS;
        }
        if(news.active() || lantern()!=0)return InteractionResult.SUCCESS;
        if(player instanceof ServerPlayer server && SchoolLantern.invite(this,server))return InteractionResult.SUCCESS;
        if(item.getItem() instanceof dev.wildercord.cooking.Meals.StreetMeal meal){
            if(player instanceof ServerPlayer server)SharedPlate.serve(this,server,item,meal);
            return InteractionResult.SUCCESS;
        }
        if(plate()!=0)return InteractionResult.SUCCESS;
        if(player instanceof ServerPlayer other && SpareLesson.cast(this) && talkingWithAnother(other)){
            other.sendOverlayMessage(Component.literal("They're still talking. Give them a moment."));
            return InteractionResult.SUCCESS;
        }
        if(player instanceof ServerPlayer server && !company.use(this,server) && !FolkTalk.greet(server,this))return InteractionResult.PASS;
        return InteractionResult.SUCCESS;
    }

    public String visitorKey(SectCast seat){
        String home=resident()?Long.toString(center.asLong()):getStringUUID();
        return "sect/"+school()+"/"+home+"/"+seat.rig();
    }

    boolean talkingWithAnother(ServerPlayer guest){
        return visitor instanceof ServerPlayer p && p!=guest && until>level().getGameTime()
            && FolkTalk.listening(p,this) && FolkTalk.inConversation(p);
    }
    public void speak(ServerPlayer player,boolean hello,boolean finished){
        if(!outing.permits(player))return;
        if(hello)chippedStone.leave(this);
        if(finished && !hello){
            if(visitor==player){
                until=0;
                if(exchange.finished(this,player))visitor=null;
            }
            return;
        }
        if(hello && circle!=null)circle.interrupt(this);
        if(isSleeping())stopSleeping();
        if(!exchange.visiting(this,player))exchange.leave(this);
        sparring.leave(this,level().getGameTime());
        visitor=player;
        guestAtFire(0);
        getNavigation().stop();
        long now=level().getGameTime();
        until=now+(finished?54:FolkTalk.TIMEOUT);
        speaking=now+29;
        act(hello?BOW:TALK);
    }

    @Override protected void addAdditionalSaveData(ValueOutput out){
        super.addAdditionalSaveData(out);
        life.write(out);
        hearth.write(out);
        gathering.write(out);
        friends.write(out,exchange.bookmark(this));
        coach.write(out);
        sparring.write(out);
        long clock=entityData.get(PRACTICE);
        if(PracticeClock.valid(clock))out.putLong("PracticeClock",clock);
        out.putString("House",MastersRules.schoolId(school()));
        out.putString("Rank",rank().id());
        out.putInt("Seat",seat());
        out.putInt("Campus",campus);
        out.putFloat("Facing",yaw);
        for(int i=0;i<aisles.size();i++)out.putLong("Aisle"+i,aisles.get(i).asLong());
        for(int i=0;i<posts.length;i++)if(posts[i]!=null)out.putLong("Post"+i,posts[i].asLong());
    }

    @Override protected void readAdditionalSaveData(ValueInput in){
        super.readAdditionalSaveData(in);
        entityData.set(HOUSE,SectRole.school(in.getStringOr("House","ember")));
        entityData.set(RANK,SectRole.read(in.getStringOr("Rank","novice")).ordinal());
        entityData.set(SEAT,in.getIntOr("Seat",0));
        campus=in.getIntOr("Campus",0);
        life=new DiscipleLife(person(),campus);
        life.read(in);
        hearth.read(in);
        gathering.read(in);
        friends=new SectFriends(person(),campus);
        friends.read(in);
        coach=new CourtCoach();
        coach.read(in,person());
        sparring.read(in);
        long clock=in.getLongOr("PracticeClock",0);
        entityData.set(PRACTICE,PracticeClock.valid(clock)?clock:0);
        updateFitness();
        yaw=in.getFloatOr("Facing",0);
        var path=new java.util.ArrayList<BlockPos>();
        for(int i=0;i<8;i++){
            long packed=in.getLongOr("Aisle"+i,Long.MAX_VALUE);
            if(packed!=Long.MAX_VALUE)path.add(BlockPos.of(packed));
        }
        courtyard(path);
        for(int i=0;i<posts.length;i++){
            long packed=in.getLongOr("Post"+i,Long.MAX_VALUE);
            posts[i]=packed==Long.MAX_VALUE?null:BlockPos.of(packed);
        }
    }
}
