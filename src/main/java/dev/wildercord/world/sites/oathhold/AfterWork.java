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
    final CounterQueue queue=new CounterQueue();
    private @Nullable Task leftEarly;
    private CivicRoads.@Nullable Home home;
    private @Nullable NightRound lamp;
    private CityHours.@Nullable Rhythm clock;
    private BlockPos base;
    private boolean needsAddress;
    private Task plan=DUTY;
    private int road,wait,working;
    private long checkAt,dated=Long.MIN_VALUE,lastTick;
    private RoutePause pause=RoutePause.CLEAR;
    private int meals,spent,hunger=19,fatigue=13;
    private boolean resting,interrupted,landing;
    private int mealTokens=3;
    private long conversation;
    private @Nullable BedRest rest;
    private @Nullable UUID visited;
    private @Nullable Doorstep step;
    private @Nullable Bedside waiting;
    @Nullable Bedside bedside(){return waiting;}
    @Nullable MarketWalk market;
    @Nullable LastHeel supper;
    @Nullable CounterAsk question;
    @Nullable LandingMeal table;
    long seatedSince;
    private long marketDate=Long.MIN_VALUE;
    private long checkSeat;
    private MarketHours.@Nullable Later later;
    boolean tookReadingBreak(){return (spent&ReadingBreak.OUT)!=0;}
    boolean marketMoney(){return mealTokens>1;}
    boolean buy(boolean loaf){
        if(!marketMoney())return false;
        if(loaf && !actor.getInventory().addItem(new ItemStack(Items.BREAD)).isEmpty())return false;
        mealTokens--;
        return true;
    }
    void takeBreath(){fatigue=max(0,fatigue-7);}
    boolean consumeLoaf(){
        var store=actor.getInventory();
        if(step!=null && step.spare() && TwoLoaves.loaves(store)<2)return false;
        int slot=TwoLoaves.slot(store,false);
        return slot>=0 && !store.removeItem(slot,1).isEmpty();
    }
    void portion(int size){
        meals|=4;
        hunger=max(0,hunger-size);
        fatigue=max(0,fatigue-size/5);
        actor.level().playSound(null,actor.blockPosition(),SoundEvents.GENERIC_EAT.value(),
            SoundSource.NEUTRAL,.21F,.88F+clock.pace()/842F);
    }
    private @Nullable MasqueTalk scene;
    MasqueTalk stage(){
        if(scene==null)scene=new MasqueTalk(actor);
        return scene;
    }
    private @Nullable PostNews heard;
    private boolean leaving;
    @Nullable CounterRelief relief;
    PostNews news(){
        if(heard==null)heard=new PostNews();
        return heard;
    }
    void relieve(@Nullable CounterRelief shift){
        relief=shift;checkAt=0;
        queue.clear();
    }
    void handBack(boolean helper){
        if(helper)leftEarly=VISIT;
        relieve(null);
    }
    boolean bedReady(){return intact(false);}
    boolean needsLunch(){return (meals&2)==0 && (mealTokens>0 || TwoLoaves.loaves(actor.getInventory())>0);}
    void backAfterLunch(){spent|=2;}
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
        lamp=h.role.equals("watchman")?NightRound.forPost(h):null;
        base=h.origin(actor.workplace());
        needsAddress=false;
    }
    CivicRoads.@Nullable Home home(){return home;}
    CityHours.@Nullable Rhythm hours(){return clock;}
    int hunger(){return hunger;}
    int fatigue(){return fatigue;}
    int road(){return market==null?road:6;}
    RoutePause pause(){return pause;}
    Task goal(){return plan;}
    boolean hasPlans(){return home!=null;}
    String roundWords(){
        return lamp==null?"I'll finish here and come back.":lamp.words(road==NightRound.ROAD && wait>=7,actor.level().isRaining());
    }
    private void schedule(){
        if(clock!=null || home==null)return;
        clock=CityHours.make(home,actor.getUUID(),Life.trait(actor,PATIENCE),Life.trait(actor,DISCIPLINE),
            Life.trait(actor,SOCIABILITY),actor.engaged(),actor.archetype().essential);
        if(actor.ticket!=null)clock=clock.lateCurtain();
    }
    void load(ValueInput in,boolean resident){
        if(!resident)return;
        if(actor.company!=null)stage().load(in);
        int address=in.getIntOr("LanternStreet",0);
        if(address>0 && address<=CivicRoads.MASK){
            var h=CivicRoads.find(CivicRoads.x(address),CivicRoads.y(address),CivicRoads.z(address),actor.archetype());
            if(h!=null)assign(h);
        }else needsAddress=true;
        int path=in.getIntOr("Outward",0);
        road=path==NightRound.ROAD && lamp!=null?path:path<1 || path>5?0:path;
        marketDate=in.getLongOr("MarketDate",Long.MIN_VALUE);
        if(road==0 && home!=null && in.getBooleanOr("BackFromMarket",false))
            market=MarketWalk.returning(this,base);
        supper=in.read("BreadUpstairs",LastHeel.CODEC).filter(plan->plan.valid(home)).orElse(null);
        dated=in.getLongOr("LocalDate",Long.MIN_VALUE);
        leftEarly=Task.finished(in.getStringOr("FinishedBreak",""));
        meals=in.getIntOr("MealsToday",0)&7;
        spent=in.getIntOr("OnAccount",0)&15;
        mealTokens=clamp(in.getIntOr("SupperMoney",3),0,7);
        lastTick=in.getLongOr("LastAwake",0L);
        hunger=clamp(in.getIntOr("Appetite",19),0,100);
        fatigue=clamp(in.getIntOr("LongDay",13),0,100);
        rest=actor.isSleeping()?BedRest.load(in,lastTick):null;
        conversation=in.getLongOr("LastCall",0L);
        if(in.getBooleanOr("PersonalTies",false))call().load(in);
        in.read("AtTheCounter",PostNews.RECORDS).ifPresent(records->{
            for(var n:records.reversed())if(n.mapped())news().hear(n);
        });
    }
    void save(ValueOutput out){
        if(scene!=null && actor.company!=null)scene.save(out);
        if(home==null)return;
        out.putInt("LanternStreet",home.post);
        if(step!=null){
            out.putBoolean("PersonalTies",true);
            step.save(out);
        }
        if(road>0)out.putInt("Outward",road);
        if(marketDate!=Long.MIN_VALUE)out.putLong("MarketDate",marketDate);
        if(market!=null)out.putBoolean("BackFromMarket",true);
        // Keep the completed slot through a reload. Otherwise a reader who
        // has just come home walks straight back out for the same break.
        if(leftEarly!=null)out.putString("FinishedBreak",leftEarly.name());
        if(supper!=null)out.store("BreadUpstairs",LastHeel.CODEC,supper);
        if(heard!=null){
            var records=heard.records(actor.level().getGameTime(),actor.level().getOverworldClockTime());
            if(!records.isEmpty())out.store("AtTheCounter",PostNews.RECORDS,records);
        }
        if(dated!=Long.MIN_VALUE)out.putLong("LocalDate",dated);
        out.putInt("MealsToday",meals);out.putInt("OnAccount",spent);
        out.putInt("SupperMoney",mealTokens);
        out.putLong("LastAwake",lastTick);
        out.putInt("Appetite",hunger);out.putInt("LongDay",fatigue);
        if(rest!=null && actor.isSleeping())rest.save(out);
        out.putLong("LastCall",conversation);
    }
    private boolean intact(boolean occupied){
        var actual=Bedside.bedding(actor,CivicRoads.at(base,home.pillow),home.head);
        return actual==(occupied?Bedside.State.TAKEN:Bedside.State.CLEAR);
    }
    void visitClock(ServerLevel l){
        if(actor.company!=null)stage().tick(l);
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
        if((later!=null || market!=null && !market.headingHome()) &&
                (actor.isOnFire() || actor.hurtTime!=0 || actor.calledOut())){
            later=null;
            if(market!=null && !market.headingHome())market.turnHome();
        }
        if(question!=null)question.tick(l,this);
        else if(table!=null)table.tick(l,this);
        else if(relief!=null)relief.tick(l,actor);
        else if(step!=null)step.tick(l);
        if((actor.tickCount&3)==0)feet.close(now);
        if(actor.isSleeping() && (actor.tickCount%BedRest.PULSE==0 || actor.tickCount==1)){
            boolean valid=!actor.calledOut() && CivicRoads.at(base,home.pillow).equals(actor.getSleepingPos().orElse(null))
                && intact(true);
            boolean staying=valid && (clock.sleeping(sky) || relief!=null && relief.resting(actor));
            if(valid){
                if(rest==null)rest=new BedRest(sky,now);
                fatigue=rest.settle(fatigue,clock,sky,now,staying);
            }else rest=null;
            if(!staying){
                actor.stopSleeping();
                feet.loseWay();
                resting=false;
                checkAt=0;
            }
        }
        if((actor.tickCount+actor.getId())%83!=0 && actor.tickCount!=1)return;
        startDay(clock.date(sky));
        if(supper!=null && table==null){
            if(sky<supper.bought() || sky>supper.until()+2L*CityHours.DAY)supper=null;
            else if(supper.pending() && sky>supper.until())supper=supper.finish(LastHeel.MISSED);
            else if(supper.state()==LastHeel.LOOK && plan==DUTY && PostNews.atPost(actor) &&
                    (actor.tickCount+actor.getId())%332==0)supper.invite(this);
        }
        if(now>=lastTick+165 || now<lastTick){
            long elapsed=now-lastTick;
            int units=lastTick==0?1:(int)clamp(elapsed/165,0,11);
            hunger=clamp(hunger+units,0,100);
            if(!actor.isSleeping()){
                if(!resting)fatigue=clamp(fatigue+(rest==null?units:rest.awake(units,now)),0,100);
                rest=null;
            }
            lastTick=now;
        }
        if(road()==0 && plan==DUTY && !actor.isSleeping() && actor.freeForWork() && (spent&4)==0 && ++working>=6){
            mealTokens=min(7,mealTokens+3);spent|=4;
        }
    }

    private void startDay(long date){
        if(dated>=date)return;
        if(dated!=Long.MIN_VALUE && date>dated+1){
            // Resolve uneventful days without creating items, a
            // witnessed conversation or a new friendship offscreen.
            hunger=clamp(hunger,22,58);fatigue=clamp(fatigue,12,53);
            mealTokens=max(mealTokens,2);
        }
        dated=date;meals=spent=working=0;leftEarly=null;checkSeat=0;
        visited=null;
    }

    private boolean appointment(long sky){
        var loft=actor.lamplighter();
        if(loft!=null && (NavePath.reserved(loft,sky) || loft.nave() && NavePage.visit(actor)!=null))return true;
        var hand=actor.boatwatch();
        if(hand!=null && (FlyBook.active(actor)!=null || FlyPass.watching(actor)!=null ||
            FlyBend.reserved(hand,sky,FlyBook.page(actor))))return true;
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
        if(now<checkAt || table!=null || BreadPass.passing(actor.doorstep()))return;
        checkAt=now+17+(actor.getId()&7);
        long sky=actor.level().getOverworldClockTime();
        boolean rain=actor.level().isRaining();
        boolean hurt=actor.getHealth()<actor.getMaxHealth()*.48F;
        // A clock skip or chunk reload can put a person at the counter
        // before the next staggered appetite update.
        if(clock.commute().personal())startDay(clock.date(sky));
        Task next=clock.plan(sky,rain,hurt,hunger,fatigue,meals);
        if(clock.commute().personal()){
            // A colleague gave up part of a day off. Someone who has
            // handed the counter back after eating can serve again.
            if(next==DINNER && (spent&2)!=0 && (meals&2)!=0)next=DUTY;
            if(dated==clock.date(sky) && !(next==SUPPER && supper!=null && supper.tonight(sky)))
                next=CounterQueue.next(next,meals,(spent&1)!=0);
            if(next==leftEarly && dated==clock.date(sky))next=RECOVER;
            else leftEarly=null;
        }
        boolean onBank=false;
        landing=false;
        if(relief==null && market==null && RailRubbing.address(home.post) && LowBank.isCrew(actor)
            && actor.ordinary() && !hurt && !appointment(sky)){
            if(call().desk(next)){
                onBank=true;
                next=DUTY;
            }else if(call().shore(next,sky)){
                onBank=true;
                landing=home.post==RailRubbing.LANDING;
                next=landing?DUTY:VISIT;
            }
        }
        if(relief!=null)next=relief.task(actor);
        else if(step!=null){
            if(next==VISIT && step.avoid(sky))next=STROLL;
            next=step.adjust(next,sky);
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
            if(lamp!=null)next=lamp.duty(clock,sky,next);
        }
        if(next!=plan){
            queue.clear();plan=next;wait=0;
            if(next==RECOVER)checkSeat=now+ReadingBreak.after(clock.salt(sky),Life.trait(actor,PATIENCE));
        }
        // An ordinary break may already follow a market trip. A second
        // short walk must never spend or reopen the day's market slot.
        if(next==RECOVER && road==0 && !onBank && market==null && relief==null && later==null
                && clock.commute().personal() && (spent&ReadingBreak.OUT)==0 && now>=checkSeat
                && !rain && !hurt && !appointment(sky) && actor.level() instanceof ServerLevel){
            int salt=clock.salt(sky);
            checkSeat=now+451+floorMod(salt,293);
            int room=ReadingBreak.room(clock,sky,hunger,fatigue,meals,spent,leftEarly);
            if(room>0 && MarketWalk.available(this)){
                var chair=ReadingBreak.find(this,base,room,salt);
                if(chair!=null){
                    market=MarketWalk.start(this,base,chair,room);
                    if(market!=null)spent|=ReadingBreak.OUT;
                }
            }
        }
        if(later!=null && (later.remaining(now,sky,next)==0 || marketDate!=clock.date(sky)
                || relief!=null || rain || hurt || appointment(sky)))later=null;
        if(!onBank && market==null && road==0 && relief==null && clock.commute().personal() &&
                (marketDate<clock.date(sky) || later!=null) && !appointment(sky)){
            boolean first=later==null;
            int time=first?MarketHours.room(clock,sky,next,actor.archetype().merchant):later.chance(now,sky,next);
            if(time>0 && MarketWalk.available(this)){
                marketDate=clock.date(sky);
                var offer=MarketStop.choose(this,base,time);
                // Only an occupied or opening stall, or an interrupted
                // walk, merits another look. Never repeat a purchase.
                later=first && next==DUTY && (offer.busy() || offer.stop()!=null)
                    ?MarketHours.Later.after(now,sky,time,clock.salt(sky)):null;
                if(offer.stop()!=null)market=MarketWalk.start(this,base,offer.stop(),time);
            }
        }
    }
    @Override public boolean requiresUpdateEveryTick(){return true;}
    boolean waitingAtRail(){
        if(!landing || road!=0 || plan!=DUTY)return false;
        var post=actor.workplace();
        return RailRubbing.room(actor.getX()-post.getX()-.5,actor.getY()-post.getY(),actor.getZ()-post.getZ()-.5);
    }
    private boolean wanted(){
        if(home==null || actor.isSleeping() || !actor.freeForWork() || !actor.isAlive())return false;
        schedule();
        long now=actor.level().getGameTime();
        plan(now);
        if(market!=null || step!=null && step.stroll.busy())return true;
        if(road==0 && (plan==DUTY || appointment(actor.level().getOverworldClockTime())))
            return landing && plan==DUTY && !appointment(actor.level().getOverworldClockTime());
        return true;
    }
    @Override public boolean canUse(){return wanted();}
    @Override public boolean canContinueToUse(){return wanted();}
    @Override public void start(){
        actor.getNavigation().stop();feet.loseWay();interrupted=false;
    }
    @Override public void stop(){
        queue.clear();
        if(market!=null)market.suspend();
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
            case SUPPER->supper!=null && supper.tonight(actor.level().getOverworldClockTime())?1:3;
            case BREAKFAST,DINNER,SHOP->3;
            case MAKE,READ,STROLL,BEAT->4;
            case VISIT,RELIEF->5;
            case LANTERN->lamp!=null?NightRound.ROAD:0;
            default->0;
        };
    }
    private CivicRoads.Walk path(){
        return switch(road){
            case 1->home.sleep;
            case 2->home.wash;
            case 3->home.dinner;
            case 4->home.leisure;
            case NightRound.ROAD->lamp.path;
            default->home.visit;
        };
    }
    private void takeRoad(int next){
        leaving=road==0 && next!=0 && relief==null && PostNews.atPost(actor);
        queue.clear();road=next;wait=0;feet.loseWay();
    }
    private void signal(Task show){actor.showTask(show);}
    private void breakOff(long now,boolean back,boolean unloaded){
        queue.clear();
        if(relief!=null)relief.cancel(actor);
        pause=pause.blocked(road,back,unloaded,now);
        // Keep the assigned route. A lower-priority home tether cannot
        // pull someone straight through a queue or away from the steps.
        actor.getNavigation().stop();
        feet.loseWay();
        wait=0;
        signal(WATCH);
    }
    @Override public void tick(){
        long now=actor.level().getGameTime();
        if(interrupted || actor.isSleeping() || actor.isTrading() || table!=null || BreadPass.passing(actor.doorstep())){
            queue.clear();return;
        }
        if(step!=null && step.stroll.busy() && actor.level() instanceof ServerLevel l){
            queue.clear();
            if(step.stroll.walking() && road==0)takeRoad(4);
            if(step.stroll.move(l))return;
        }
        boolean urgent=appointment(actor.level().getOverworldClockTime());
        if(market!=null && actor.level() instanceof ServerLevel level){
            queue.clear();resting=false;
            if(!market.move(level,urgent,now)){
                if(market.completed() && !market.betweenErrands()){
                    later=null;
                    if(plan==SHOP || plan==STROLL)leftEarly=plan;
                    else if(plan==READ || plan==MAKE)leftEarly=STROLL;
                }else if(later!=null)later=later.backAtWork(now,level.getOverworldClockTime());
                market=null;checkAt=0;
            }
            return;
        }
        int next=urgent?0:trip();
        // Complete the return to the host's side of the rail. The
        // broad "at work" tolerance also includes the guest's place.
        // Reuse the walked path and its normal blocked-route handling.
        if(!urgent && road==0 && landing && plan==DUTY && !waitingAtRail()
            && !pause.waitHere(4,0,now))takeRoad(4);
        if(waiting!=null){
            if(road==1 && next==1 && plan==SLEEP && relief==null){
                var show=waiting.waitForRoom(this,home,base,clock.speed(),now);
                if(show!=null){
                    resting=waiting.settled();
                    signal(show);
                    return;
                }
            }
            waiting=null;wait=0;feet.loseWay();
        }
        if(pause.waitHere(road,next,now)){
            queue.clear();
            actor.getNavigation().stop();
            resting=road==0;
            signal(resting?RECOVER:WATCH);
            return;
        }
        if(road==0 && next!=0){
            pause=pause.depart(next,now);
            takeRoad(next);
        }
        if(road!=0 && next!=0 && road!=next && pause.lane()!=road &&
                clock.commute().joins(road,plan,path(),base,actor.getX(),actor.getY(),actor.getZ()))takeRoad(next);
        if(road!=0){
            boolean back=road!=next || pause.turnBack(road);
            var route=path();
            double pace=clock.speed()*(fatigue>=75?.87:1)*(actor.level().isRaining()?1.082:1);
            if(!back && road==1 && supper!=null && actor.level() instanceof ServerLevel l &&
                    LandingMeal.pause(l,this,now))return;
            if(!back && road!=1 && clock.commute().personal() && (plan==WASH || plan==SHOP || plan.food())
                    && feet.index()>=route.last()-5){
                if(actor.hurtTime>0 || actor.isOnFire() || !actor.freeForWork()){
                    queue.clear();return;
                }
                switch(queue.step(this,CivicRoads.at(base,route.end()),now,pace,wait)){
                    case WALK->{}
                    case YIELD->{signal(WATCH);return;}
                    case LEAVE->{
                        leftEarly=plan;checkAt=0;signal(LEAVE);
                        if(relief!=null)relief.leaveKitchen(actor,false);
                        return;
                    }
                }
            }else queue.clear();
            var progress=feet.go(base,route,back,pace);
            switch(progress){
                case BLOCKED,UNLOADED->{
                    breakOff(now,back,progress==AlongTheStreet.Progress.UNLOADED);
                    return;
                }
                case WALKING->{
                    if(leaving && !back && actor.position().distanceToSqr(Vec3.atBottomCenterOf(actor.workplace()))>=2.25){
                        leaving=false;
                        PostNews.announce(actor,PostNews.LEFT,null);
                    }
                    signal(road==NightRound.ROAD?LANTERN:road==1 && !back?GO_HOME:LEAVE);
                    resting=false;wait=0;
                    return;
                }
                case ARRIVED->{
                    if(back){
                        pause=pause.home(now);
                        takeRoad(0);
                        if(relief==null)PostNews.announce(actor,PostNews.BACK,null);
                        if(plan==DUTY || urgent)signal(DUTY);
                        return;
                    }
                    pause=RoutePause.CLEAR;
                }
            }
        }
        if(urgent || plan==DUTY){signal(DUTY);return;}
        actor.getNavigation().stop();
        if(++wait<7)return;
        switch(plan){
            case SLEEP->{
                if(wait>19 && wait%23==0 && actor.onGround() &&
                        actor.position().distanceToSqr(Vec3.atBottomCenterOf(CivicRoads.at(base,home.sleep.end())))<.47){
                    var pillow=CivicRoads.at(base,home.pillow);
                    var state=Bedside.inspect(actor,pillow,home.head);
                    if(state==Bedside.State.CLEAR && actor.startSleeping(pillow)){
                        rest=new BedRest(actor.level().getOverworldClockTime(),now);
                        signal(SLEEP);resting=true;return;
                    }
                    if(relief==null){
                        waiting=new Bedside(actor,home,base,state,now);
                        signal(WATCH);wait=0;
                        return;
                    }
                }
                signal(DRESS);resting=true;
            }
            case WASH->{
                if(wait==42){
                    hunger=max(0,hunger-4);
                    if(clock.commute().personal()){spent|=1;checkAt=0;}
                }
                signal(wait<91?WASH:DRESS);
            }
            case SUPPER->{
                if(road==1){signal(RECOVER);resting=true;}
                else eat(now);
            }
            case BREAKFAST,DINNER->eat(now);
            case VISIT,RELIEF->visit(now);
            case LANTERN->{
                signal(LANTERN);
                if(lamp!=null)lamp.inspect(feet,wait,clock.seed());
            }
            case RECOVER,SHELTER,DRESS->{
                resting=true;signal(plan);
                if(wait%151==0)fatigue=max(0,fatigue-5);
            }
            default->{
                signal(plan);
                if(wait%207==65 && (plan==INSPECT || plan==MAKE || plan==SHOP))actor.triggerWorkSwing();
                if(wait>=78 && plan==SHOP && clock.commute().personal()){leftEarly=plan;checkAt=0;}
            }
        }
    }
    private void eat(long now){
        int bit=CounterQueue.portion(plan);
        if(relief!=null && plan==DINNER && (wait==18 || wait==86) &&
                (!queue.serving() || !LunchCover.open(this))){
            relief.leaveKitchen(actor,false);
            return;
        }
        if((meals&bit)!=0 || wait>182){
            signal(RECOVER);resting=true;return;
        }
        var store=actor.getInventory();
        int reserved=(step!=null && step.spare()?1:0)+
            (supper!=null && supper.reserved() && plan!=SUPPER?1:0);
        if(wait==18 && mealTokens>0){
            // A paid meal from the household account. Don't remove
            // anything from player chests, or duplicate a full stack.
            int shortage=reserved+1-TwoLoaves.loaves(store);
            for(int n=0;n<shortage && mealTokens>0;n++){
                if(!store.addItem(new ItemStack(Items.BREAD)).isEmpty())break;
                mealTokens--;
            }
        }
        signal(store.countItem(Items.BREAD)==0?SHOP:plan);
        if(wait==86 && (reserved==0 || TwoLoaves.loaves(store)>reserved || hunger>=88 || mealTokens<=0 &&
                supper!=null && supper.reserved() && (reserved==1 || TwoLoaves.loaves(store)>1)))
                for(int i=0;i<store.getContainerSize();i++){
            var item=store.getItem(i);
            if(item.is(Items.BREAD) && ItemStack.isSameItemSameComponents(item,new ItemStack(Items.BREAD))){
                if(store.removeItem(i,1).isEmpty())break;
                if(reserved>0 && TwoLoaves.loaves(store)<reserved && supper!=null && supper.reserved())
                    supper=supper.finish(LastHeel.MISSED);
                meals|=bit;hunger=max(0,hunger-43);
                fatigue=max(0,fatigue-8);
                if(actor.getHealth()<actor.getMaxHealth())actor.heal(1);
                actor.level().playSound(null,actor.blockPosition(),SoundEvents.GENERIC_EAT.value(),
                    SoundSource.NEUTRAL,.21F,.88F+clock.pace()/842F);
                break;
            }
        }
        if(wait==86 && clock.commute().personal()){
            if((meals&bit)==0)leftEarly=plan;
            if(relief!=null && plan==DINNER)relief.leaveKitchen(actor,(meals&bit)!=0);
            checkAt=0;
        }
    }
    private void visit(long now){
        if(relief!=null){signal(relief.atCounter());return;}
        if(wait==7)visited=null;
        if(wait==7 || wait%38==0){
            var pal=home.friend();
            var to=pal==null?null:CivicRoads.at(base,pal.post);
            if(to!=null){
                for(var other:actor.level().getEntitiesOfClass(OathholdCitizen.class,actor.getBoundingBox().inflate(3.27),
                        c->c!=actor && c.workplace().equals(to) && c.freeForWork() && !c.isSleeping() && c.day().relief==null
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
                        if(!(RailRubbing.address(home.post) && LowBank.pair(actor,other) && RailRubbing.hour(actor.level().getOverworldClockTime()))
                        && CounterRelief.offer(actor,other)){signal(TALK);return;}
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
