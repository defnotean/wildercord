package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import java.util.EnumSet;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import static dev.wildercord.folk.Temperament.Trait.*;
import static dev.wildercord.world.sites.oathhold.CityHours.Task;
import static dev.wildercord.world.sites.oathhold.CityHours.Task.*;
import static java.lang.Math.*;

/**
 * The post stays the citizen's world anchor. Scheduled outings and sleep
 * own movement only while an existing appointment, emergency or visitor
 * isn't using it. Never place or repair a bed in an existing world.
 */
final class AfterWork extends Goal {
    final OathholdCitizen actor;
    final AlongTheStreet feet;
    private CivicRoads.@Nullable Home home;
    private CityHours.@Nullable Rhythm clock;
    private BlockPos base;
    private boolean needsAddress;
    private Task plan=DUTY;
    private int road,wait,failed,working;
    private long checkAt,blockedUntil,dated=Long.MIN_VALUE,lastTick;
    private int meals,spent,hunger=19,fatigue=13;
    private boolean resting,interrupted;
    private int mealTokens=3;
    private long lastRest,conversation;
    private @Nullable UUID visited;
    private @Nullable Doorstep step;
    @Nullable Doorstep door(){return step;}
    Doorstep call(){
        if(step==null)step=new Doorstep(actor);
        return step;
    }
    boolean canPay(){return mealTokens>1 || TwoLoaves.loaves(actor.getInventory())>=2;}

    AfterWork(OathholdCitizen a){
        actor=a;feet=new AlongTheStreet(a);
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
    }
    void assign(CivicRoads.@Nullable Home h){
        if(h==null || h.lease())return;
        home=h;
        base=h.origin(actor.workplace());
        needsAddress=false;
    }
    CivicRoads.@Nullable Home home(){return home;}
    CityHours.@Nullable Rhythm hours(){return clock;}
    int hunger(){return hunger;}
    int fatigue(){return fatigue;}
    int road(){return road;}
    Task goal(){return plan;}
    boolean hasPlans(){return home!=null;}
    private void schedule(){
        if(clock!=null || home==null)return;
        clock=CityHours.make(home,actor.getUUID(),Life.trait(actor,PATIENCE),Life.trait(actor,DISCIPLINE),
            Life.trait(actor,SOCIABILITY),actor.engaged(),actor.archetype().essential);
        if(actor.ticket!=null)clock=clock.lateCurtain();
    }
    void load(ValueInput in,boolean resident){
        if(!resident)return;
        int address=in.getIntOr("LanternStreet",0);
        if(address>0 && address<=CivicRoads.MASK){
            var h=CivicRoads.find(CivicRoads.x(address),CivicRoads.y(address),CivicRoads.z(address),actor.archetype());
            if(h!=null)assign(h);
        }else needsAddress=true;
        road=clamp(in.getIntOr("Outward",0),0,5);
        dated=in.getLongOr("LocalDate",Long.MIN_VALUE);
        meals=in.getIntOr("MealsToday",0)&7;
        spent=in.getIntOr("OnAccount",0)&7;
        mealTokens=clamp(in.getIntOr("SupperMoney",3),0,7);
        lastTick=in.getLongOr("LastAwake",0L);
        hunger=clamp(in.getIntOr("Appetite",19),0,100);
        fatigue=clamp(in.getIntOr("LongDay",13),0,100);
        lastRest=in.getLongOr("LastHourHome",0L);
        conversation=in.getLongOr("LastCall",0L);
        if(in.getBooleanOr("PersonalTies",false))call().load(in);
    }
    void save(ValueOutput out){
        if(home==null)return;
        out.putInt("LanternStreet",home.post);
        if(step!=null){
            out.putBoolean("PersonalTies",true);
            step.save(out);
        }
        if(road>0)out.putInt("Outward",road);
        if(dated!=Long.MIN_VALUE)out.putLong("LocalDate",dated);
        out.putInt("MealsToday",meals);out.putInt("OnAccount",spent);
        out.putInt("SupperMoney",mealTokens);
        out.putLong("LastAwake",lastTick);
        out.putInt("Appetite",hunger);out.putInt("LongDay",fatigue);
        out.putLong("LastHourHome",lastRest);out.putLong("LastCall",conversation);
    }
    private boolean intact(boolean occupied){
        var p=CivicRoads.at(base,home.pillow);
        var foot=p.relative(home.head.getOpposite());
        var l=actor.level();
        if(!l.hasChunkAt(p) || !l.hasChunkAt(foot))return false;
        var state=l.getBlockState(p);
        var other=l.getBlockState(foot);
        return state.getBlock() instanceof BedBlock && other.is(state.getBlock()) &&
            state.getValue(BedBlock.PART)==BedPart.HEAD && other.getValue(BedBlock.PART)==BedPart.FOOT &&
            state.getValue(BedBlock.FACING)==home.head && other.getValue(BedBlock.FACING)==home.head &&
            state.getValue(BedBlock.OCCUPIED)==occupied;
    }
    void visitClock(ServerLevel l){
        if(needsAddress && actor.tickCount%47==1){
            var p=actor.workplace();
            var origin=OathholdLaw.chart(l,p).orElse(null);
            if(origin!=null){
                needsAddress=false;
                assign(CivicRoads.find(p.getX()-origin.originX(),p.getY()-origin.baseY(),
                    p.getZ()-origin.originZ(),actor.archetype()));
            }
        }
        if(home==null)return;
        schedule();
        long sky=l.getOverworldClockTime(),now=l.getGameTime();
        if(step!=null)step.tick(l);
        if((actor.tickCount&3)==0)feet.close(now);
        if(actor.isSleeping() && (actor.tickCount%11==0 || actor.tickCount==1)){
            if(!clock.sleeping(sky) || !CivicRoads.at(base,home.pillow).equals(actor.getSleepingPos().orElse(null))
                    || !intact(true) || actor.calledOut()){
                actor.stopSleeping();
                feet.loseWay();
                resting=false;
                checkAt=0;
            }else{
                fatigue=max(0,fatigue-1);
                lastRest=sky;
            }
        }
        if((actor.tickCount+actor.getId())%83!=0 && actor.tickCount!=1)return;
        long date=clock.date(sky);
        if(dated==Long.MIN_VALUE || dated<date){
            if(dated!=Long.MIN_VALUE && date>dated+1){
                // Resolve uneventful days without creating items, a
                // witnessed conversation or a new friendship offscreen.
                hunger=clamp(hunger,22,58);fatigue=clamp(fatigue,12,53);
                mealTokens=max(mealTokens,2);
            }
            dated=date;meals=spent=working=0;
            visited=null;
        }
        if(now>=lastTick+165 || now<lastTick){
            long elapsed=now-lastTick;
            int units=lastTick==0?1:(int)clamp(elapsed/165,0,11);
            hunger=clamp(hunger+units,0,100);
            if(!actor.isSleeping() && !resting)fatigue=clamp(fatigue+units,0,100);
            lastTick=now;
        }
        if(road==0 && plan==DUTY && !actor.isSleeping() && actor.freeForWork() && (spent&4)==0 && ++working>=6){
            mealTokens=min(7,mealTokens+3);spent|=4;
        }
    }

    private boolean appointment(long sky){
        if(actor.atSill()!=null && BehindTheCurtain.company(actor.atSill())){
            var trip=StillWater.trip(actor);
            if(trip!=null && !trip.over() && (trip.phase()!=SpareRod.LATER || sky>=trip.earliest()))return true;
            if(actor.level() instanceof ServerLevel l){
                var d=ThreadBook.find(l,ThreadBook.city(actor));
                if(d!=null && (d.onStage(l.getGameTime()) || d.timeOff(sky) && floorMod(sky,24000)<15400))return true;
            }
        }
        return actor.line()!=0 || actor.atOars();
    }
    private void plan(long now){
        if(now<checkAt || BreadPass.passing(actor.doorstep()))return;
        checkAt=now+17+(actor.getId()&7);
        long sky=actor.level().getOverworldClockTime();
        boolean rain=actor.level().isRaining();
        boolean hurt=actor.getHealth()<actor.getMaxHealth()*.48F;
        Task next=clock.plan(sky,rain,hurt,hunger,fatigue,meals);
        if(step!=null){
            if(next==VISIT && step.avoid(sky))next=STROLL;
            next=step.adjust(next,sky);
        }
        if(next==SLEEP && road!=1){
            var bed=CivicRoads.at(base,home.pillow);
            if(actor.level().hasChunkAt(bed) && !intact(false) && !actor.isSleeping())next=RECOVER;
        }
        if(next==STROLL){
            next=switch(home.leisure.place){
                case LIBRARY->READ;
                case WORKSHOP->MAKE;
                default->STROLL;
            };
        }
        if(next==BEAT){
            int checkpoint=floorMod((int)floorDiv(sky+clock.seed()%1177,1140),6);
            next=switch(checkpoint){
                case 0,4->WATCH;
                case 1->INSPECT;
                case 3->RELIEF;
                default->BEAT;
            };
        }
        if(next!=plan){
            plan=next;wait=0;
            if(plan==DUTY)failed=0;
        }
    }
    @Override public boolean requiresUpdateEveryTick(){return true;}
    private boolean wanted(){
        if(home==null || actor.isSleeping() || !actor.freeForWork() || !actor.isAlive())return false;
        schedule();
        long now=actor.level().getGameTime();
        if(now<blockedUntil)return false;
        plan(now);
        if(step!=null && step.stroll.busy())return true;
        if(road==0 && (plan==DUTY || appointment(actor.level().getOverworldClockTime())))return false;
        return true;
    }
    @Override public boolean canUse(){return wanted();}
    @Override public boolean canContinueToUse(){return wanted();}
    @Override public void start(){
        actor.getNavigation().stop();feet.loseWay();interrupted=false;
    }
    @Override public void stop(){
        actor.getNavigation().stop();
        feet.loseWay();
        resting=false;
        if(!actor.isSleeping())actor.showTask(DUTY);
        interrupted=true;
    }
    private int trip(){
        return switch(plan){
            case SLEEP->1;
            // Keep the last steps beside the bed while dressing.
            // A blocked night or an interrupted trip cannot send
            // someone across town just to change clothes.
            case DRESS->road==1 && clock.commute().personal() &&
                actor.position().distanceToSqr(Vec3.atBottomCenterOf(CivicRoads.at(base,home.sleep.end())))<16?1:0;
            case WASH,INSPECT->2;
            case BREAKFAST,DINNER,SUPPER,SHOP->3;
            case MAKE,READ,STROLL,BEAT->4;
            case VISIT,RELIEF->5;
            default->0;
        };
    }
    private CivicRoads.Walk path(){
        return switch(road){
            case 1->home.sleep;
            case 2->home.wash;
            case 3->home.dinner;
            case 4->home.leisure;
            default->home.visit;
        };
    }
    private void takeRoad(int next){
        road=next;wait=0;feet.loseWay();
    }
    private void signal(Task show){actor.showTask(show);}
    private void breakOff(long now,boolean unloaded){
        blockedUntil=now+(unloaded?184:min(480,67+46*failed++));
        if(road!=0 && actor.position().distanceToSqr(Vec3.atBottomCenterOf(actor.workplace()))<3.14)takeRoad(0);
        interrupted=true;
    }
    @Override public void tick(){
        long now=actor.level().getGameTime();
        if(interrupted || actor.isSleeping() || actor.isTrading() || now<blockedUntil || BreadPass.passing(actor.doorstep()))return;
        if(step!=null && step.stroll.busy() && actor.level() instanceof ServerLevel l){
            if(step.stroll.walking() && road==0)takeRoad(4);
            if(step.stroll.move(l))return;
        }
        boolean urgent=appointment(actor.level().getOverworldClockTime());
        int next=urgent?0:trip();
        if(road==0 && next!=0 && failed<3)takeRoad(next);
        if(road!=0 && next!=0 && road!=next && failed==0 &&
                clock.commute().joins(road,plan,path(),base,actor.getX(),actor.getY(),actor.getZ()))takeRoad(next);
        if(road!=0){
            boolean back=road!=next || failed>=3;
            var route=path();
            double pace=clock.speed()*(fatigue>=75?.87:1)*(actor.level().isRaining()?1.082:1);
            var progress=feet.go(base,route,back,pace);
            switch(progress){
                case BLOCKED,UNLOADED->{
                    breakOff(now,progress==AlongTheStreet.Progress.UNLOADED);
                    return;
                }
                case WALKING->{
                    signal(back?LEAVE:plan==SLEEP?GO_HOME:LEAVE);
                    resting=false;wait=0;
                    return;
                }
                case ARRIVED->{
                    if(back){
                        takeRoad(0);
                        if(plan==DUTY || urgent)signal(DUTY);
                        return;
                    }
                    failed=0;
                }
            }
        }
        if(urgent || plan==DUTY){signal(DUTY);return;}
        if(road==0 && next!=0){signal(RECOVER);resting=true;return;}
        actor.getNavigation().stop();
        if(++wait<7)return;
        switch(plan){
            case SLEEP->{
                if(wait>19 && wait%23==0 && intact(false) && actor.onGround() &&
                        actor.position().distanceToSqr(Vec3.atBottomCenterOf(CivicRoads.at(base,home.sleep.end())))<.47){
                    if(actor.startSleeping(CivicRoads.at(base,home.pillow))){signal(SLEEP);resting=true;return;}
                }
                signal(DRESS);resting=true;
            }
            case WASH->{
                if(wait==42)hunger=max(0,hunger-4);
                signal(wait<91?WASH:DRESS);
            }
            case BREAKFAST,SUPPER,DINNER->eat(now);
            case VISIT,RELIEF->visit(now);
            case RECOVER,SHELTER,DRESS->{
                resting=true;signal(plan);
                if(wait%151==0)fatigue=max(0,fatigue-5);
            }
            default->{
                signal(plan);
                if(wait%207==65 && (plan==INSPECT || plan==MAKE || plan==SHOP))actor.triggerWorkSwing();
            }
        }
    }
    private void eat(long now){
        int bit=plan==BREAKFAST?1:plan==DINNER?2:4;
        if((meals&bit)!=0 || wait>182){
            signal(RECOVER);resting=true;return;
        }
        var store=actor.getInventory();
        boolean reserved=step!=null && step.spare();
        if(wait==18 && mealTokens>0){
            // A paid meal from the household account. Don't remove
            // anything from player chests, or duplicate a full stack.
            int shortage=(reserved?2:1)-TwoLoaves.loaves(store);
            for(int n=0;n<shortage && mealTokens>0;n++){
                if(!store.addItem(new ItemStack(Items.BREAD)).isEmpty())break;
                mealTokens--;
            }
        }
        signal(store.countItem(Items.BREAD)==0?SHOP:plan);
        if(wait==86 && (!reserved || TwoLoaves.loaves(store)>1 || hunger>=88))for(int i=0;i<store.getContainerSize();i++){
            var item=store.getItem(i);
            if(item.is(Items.BREAD) && ItemStack.isSameItemSameComponents(item,new ItemStack(Items.BREAD))){
                if(store.removeItem(i,1).isEmpty())break;
                meals|=bit;hunger=max(0,hunger-43);
                fatigue=max(0,fatigue-8);
                if(actor.getHealth()<actor.getMaxHealth())actor.heal(1);
                actor.level().playSound(null,actor.blockPosition(),SoundEvents.GENERIC_EAT.value(),
                    SoundSource.NEUTRAL,.21F,.88F+clock.pace()/842F);
                break;
            }
        }
    }
    private void visit(long now){
        if(wait==7)visited=null;
        if(wait==7 || wait%38==0){
            var pal=home.friend();
            var to=pal==null?null:CivicRoads.at(base,pal.post);
            if(to!=null){
                for(var other:actor.level().getEntitiesOfClass(OathholdCitizen.class,actor.getBoundingBox().inflate(3.27),
                        c->c!=actor && c.workplace().equals(to) && c.freeForWork() && !c.isSleeping()
                            && actor.hasLineOfSight(c))){
                    var q=other.position().subtract(actor.position());
                    feet.look(q.x,q.z,.85F);
                    other.getLookControl().setLookAt(actor,45,23);
                    if(visited==null){
                        visited=other.getUUID();
                        if(now-conversation>4303 || conversation==0 || conversation>now){
                            String where=plan==RELIEF?"relief":"doorstep";
                            Life.remember(actor,other,LifeHistory.Event.MET,where);
                            Life.remember(other,actor,LifeHistory.Event.MET,where);
                            conversation=now;
                            actor.triggerWorkSwing();
                        }
                    }
                    if(actor.ordinary() && other.ordinary() && plan==VISIT){
                        other.day().call();
                        call().arrive(other);
                    }
                    signal(TALK);
                    return;
                }
            }
            signal(WATCH);
        }
    }
}
