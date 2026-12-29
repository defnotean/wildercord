package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.OathForm;
import dev.wildercord.aura.world.OrderDrill;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.Vec3;

import static dev.wildercord.folk.Temperament.Trait.*;
import static dev.wildercord.world.sites.oathhold.GarrisonRoll.Task.*;
import static java.lang.Math.*;

/** Knights generated at assigned stations keep their post through
 * combat and reloads. Step away for incidents, then return on foot.
 * Never repurpose a summoning, arena or Order-yard performance. */
public final class KnightBeat extends Goal {
    private record Posting(BlockPos origin,int number){
        static final Codec<Posting> CODEC=RecordCodecBuilder.create(i->i.group(
            BlockPos.CODEC.fieldOf("origin").forGetter(Posting::origin),
            Codec.intRange(0,48).fieldOf("number").forGetter(Posting::number)
        ).apply(i,Posting::new));
        GarrisonRoll.Post person(){return GarrisonRoll.ALL.get(number);}
    }
    private static final class Data {
        static final AttachmentType<Posting> HOME=AttachmentRegistry.create(Wildercord.id("city_garrison"),
            b->b.persistent(Posting.CODEC));
        static final AttachmentType<Long> MOTION=AttachmentRegistry.create(Wildercord.id("city_round"),
            b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.all()));
        static final AttachmentType<Long> HANDOVER=AttachmentRegistry.create(Wildercord.id("watch_docket"),
            b->b.persistent(Codec.LONG));
        static final AttachmentType<Long> ATE=AttachmentRegistry.create(Wildercord.id("watch_supper"),
            b->b.persistent(Codec.LONG));
        static void init(){}
    }
    static void init(){Data.init();SecondLantern.init();}
    public static boolean walkWith(Mob m,ServerPlayer p){
        var post=m.getAttached(Data.HOME);
        return post!=null && SecondLantern.use(m,p,post.person());
    }
    public static void assign(Mob m,BlockPos base,int x,int y,int z){
        if(!(m instanceof OathForm.Knight actor))return;
        var post=GarrisonRoll.find(x,y,z,actor.house());
        if(post==null)return;
        m.addTag(GuardDetail.CITY);
        m.setAttached(Data.HOME,new Posting(base.immutable(),post.number()));
        if(!m.hasCustomName())m.setCustomName(Component.literal(post.name()));
    }
    public static boolean posted(Mob actor){return actor.hasAttached(Data.HOME);}
    public static int number(Mob actor){
        var p=actor.getAttached(Data.HOME);return p==null?-1:p.number;
    }
    public static String name(Mob actor){
        var who=actor.getAttached(Data.HOME);
        return who==null?actor.getName().getString():who.person().name();
    }
    public static long pose(Mob actor){return actor.getAttachedOrElse(Data.MOTION,0L);}
    public static String action(long pose){
        return switch((int)(pose&15)){
            case 1->"relief";
            case 2->"inspect";
            case 3->"mess";
            case 4->"kneel";
            case 5->"rehearse";
            default->"";
        };
    }
    public static void wake(Mob m,ServerLevel level){
        if(!m.isSleeping())return;
        var p=m.getAttached(Data.HOME);
        if(p==null)return;
        var room=p.person().room();
        if(room==null || m.getTarget()!=null || !p.person().asleep(level.getOverworldClockTime())
                || !p.origin.offset(room.bed(p.person().slot())).equals(m.getSleepingPos().orElse(null))
                || !intact(level,p.origin,room,p.person().slot(),true))m.stopSleeping();
    }
    private static boolean intact(ServerLevel level,BlockPos origin,GarrisonRoll.Site room,int slot,boolean occupied){
        var head=origin.offset(room.bed(slot));
        var foot=head.relative(room.forward().getOpposite());
        if(!level.hasChunkAt(head) || !level.hasChunkAt(foot))return false;
        var pillow=level.getBlockState(head);
        var end=level.getBlockState(foot);
        return pillow.getBlock() instanceof BedBlock && end.is(pillow.getBlock())
            && pillow.getValue(BedBlock.PART)==BedPart.HEAD && end.getValue(BedBlock.PART)==BedPart.FOOT
            && pillow.getValue(BedBlock.FACING)==room.forward() && end.getValue(BedBlock.FACING)==room.forward()
            && pillow.getValue(BedBlock.OCCUPIED)==occupied;
    }
    private final PathfinderMob self;
    private final AlongTheStreet feet;
    private BlockPos base,destination;
    private GarrisonRoll.Post owner;
    private GarrisonRoll.Task last;
    private CivicRoads.Walk stair;
    private long check,leave,brief,report,failedAt,escort;
    private Mob colleague;
    private Vec3 guestMark,escortMark;
    private SecondLantern.Check visit;
    private int leg=-1;
    private int checkpoint,failed,reached,rate,polite;
    private boolean inside,homebound;
    private double nearest;
    public KnightBeat(PathfinderMob m){
        self=m;feet=new AlongTheStreet(m);
        setFlags(EnumSet.of(Flag.LOOK,Flag.MOVE));
    }
    private void find(ServerLevel level){
        var home=self.getAttached(Data.HOME);
        if(home==null || !(self instanceof OathForm.Knight k) || home.person().house()!=k.house())return;
        owner=home.person();
        base=home.origin;
        var room=owner.room();
        if(room!=null){
            var steps=new ArrayList<BlockPos>(16);
            // Turn before the first riser. Coming in obliquely can
            // catch the last few centimetres of a wide boot on it.
            steps.add(room.at(-4,0,-11));
            steps.add(room.at(-4,0,-10));
            steps.add(room.step());
            for(int h=0;h<8;h++)steps.add(room.at(-4,h+1,h-8));
            steps.add(room.at(-4,8,0));steps.add(room.at(-4,8,1));
            for(int u=-3;u<=room.pillow(owner.slot());u++)steps.add(room.at(u,8,1));
            stair=new CivicRoads.Walk(steps,3,10);
            inside=self.getY()-base.getY()>room.height()+.63 && self.distanceToSqr(Vec3.atBottomCenterOf(base.offset(room.aisle(owner.slot()))))<196;
        }
        rate=83+Life.trait(self,DISCIPLINE)/5+(owner.house()==OathForm.House.FALCON?24:0);
        polite=Life.trait(self,PATIENCE);
        checkpoint=0;
    }
    private boolean idle(){
        return self.isAlive() && !self.isPassenger() && self.getTarget()==null && !self.isNoAi()
            && ((OathForm.Knight)self).move()==0 && !TournamentRound.duelist(self)
            && !self.entityTags().contains(OathholdLaw.ARENA_DUELIST_TAG) && !OrderDrill.posted(self);
    }
    @Override public boolean canUse(){
        if(!(self.level() instanceof ServerLevel l) || !idle())return false;
        if(owner==null && posted(self))find(l);
        return owner!=null && !owner.training();
    }
    @Override public boolean canContinueToUse(){return idle() && owner!=null;}
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public void start(){
        destination=null;last=null;failed=reached=0;check=leave=0;
        self.getNavigation().stop();
    }
    @Override public void stop(){
        visit=null;
        feet.loseWay();
        self.getNavigation().stop();
        motion(0);
        colleague=null;
        if(self.isSleeping() && self.getTarget()!=null)self.stopSleeping();
    }
    private void motion(int id){
        if((pose(self)&15)==id)return;
        self.setAttached(Data.MOTION,id==0?0L:self.level().getGameTime()<<4|id);
    }
    private boolean go(BlockPos local,int tolerance,long now){
        var l=self.level();
        var to=base.offset(local);
        var point=Vec3.atBottomCenterOf(to);
        var diff=point.subtract(self.position());
        var nav=self.getNavigation();
        double r=diff.horizontalDistance();
        if(!to.equals(destination)){
            destination=to;check=0;failed=reached=0;nearest=Double.MAX_VALUE;
        }
        if(r<tolerance*.01 && abs(diff.y)<.43){
            if(reached==0){nav.stop();self.setXxa(0);self.setZza(0);}
            reached++;
            return true;
        }
        reached=0;
        motion(0);
        if(now<check)return false;
        if(!l.hasChunkAt(to) || abs(diff.y)>13 || r>89){
            // A partner may still be beyond the simulation frontier.
            // Approach a visible checkpoint, never request its chunk.
            check=now+45;failed++;
            return false;
        }
        if(r<=2.66 && abs(diff.y)<.51 && self.onGround()){
            var delta=diff.multiply(1,0,1).scale(min(.117,r)/max(.0001,r));
            for(int turn=0;turn<3;turn++){
                var step=switch(turn){
                    case 1->new Vec3(delta.x,0,0);
                    case 2->new Vec3(0,0,delta.z);
                    default->delta;
                };
                if(step.horizontalDistanceSqr()<.00012)continue;
                var projected=self.getBoundingBox().move(step);
                if(l.noCollision(self,projected) && !l.noCollision(self,projected.move(0,-.185,0))){
                    nav.stop();feet.look(step.x,step.z,.51F);
                    self.move(MoverType.SELF,step);
                    return false;
                }
            }
        }
        check=now+14+owner.number()%6;
        double d=diff.lengthSqr();
        if(d>nearest-.041)failed++;else{failed=0;nearest=d;}
        if(nav.isDone() || failed>0 || nav.getTargetPos()==null || !to.equals(nav.getTargetPos())){
            if(!nav.moveTo(point.x,point.y,point.z,.54+rate*.0019))failed++;
        }
        return false;
    }
    private boolean house(ServerLevel level,long now,boolean returning){
        var room=owner.room();
        if(room==null || stair==null)return false;
        motion(0);
        if(!inside){
            if(returning)return true;
            if(!go(room.at(-4,0,-11),68,now)){
                if(failed>6)fail(now);
                return false;
            }
            inside=true;feet.loseWay();
        }
        if(now<failedAt)return false;
        switch(feet.go(base,stair,returning,rate*.00089)){
            case BLOCKED,UNLOADED->{feet.loseWay();failedAt=now+48;return false;}
            case WALKING->{return false;}
            case ARRIVED->{
                if(returning){inside=false;feet.loseWay();destination=null;check=0;}
                return true;
            }
        }
        return false;
    }
    private void fail(long now){
        self.getNavigation().stop();
        failedAt=now+96;
        checkpoint=(checkpoint+1)&3;
        destination=null;
        motion(2);
    }
    private void face(BlockPos target){
        var goal=Vec3.atBottomCenterOf(base.offset(target));
        feet.look(goal.x-self.getX(),goal.z-self.getZ(),.19F);
    }
    private void say(ServerLevel level,String text){
        for(ServerPlayer p:level.getEntitiesOfClass(ServerPlayer.class,self.getBoundingBox().inflate(10,4,10)))
            if(p.distanceToSqr(self)<=100 && p.hasLineOfSight(self))dev.wildercord.folk.Aside.to(p,self,owner.name(),text,false);
    }
    private void talk(ServerLevel level,long sky,long now){
        int current=owner.caller(sky);
        boolean taking=owner.slot()==current;
        var next=owner.mate(current+(taking?-1:0));
        if(reached>1 && reached%14!=1)return;
        var partner=level.getEntitiesOfClass(Mob.class,self.getBoundingBox().inflate(5,3,5),
            a->a!=self && a instanceof OathForm.Knight && a.isAlive() && !a.isSleeping() && a.getTarget()==null
            && number(a)==next.number() && GuardDetail.subject(a)==null && a.hasLineOfSight(self))
            .stream().findFirst().orElse(null);
        if(partner==null)return;
        var d=partner.position().subtract(self.position());
        feet.look(d.x,d.z,.7F);
        self.getLookControl().setLookAt(partner,29,32);
        long shift=sky-owner.turn(sky);
        if(taking){
            if(partner.getAttachedOrElse(Data.HANDOVER,Long.MIN_VALUE)!=shift ||
                    self.getAttachedOrElse(Data.HANDOVER,Long.MIN_VALUE)==shift)return;
            if(brief==0){brief=now;return;}
            if(now-brief<73)return;
            say(level,polite>=57?"I've got it, "+first(next.name())+". Go warm your hands.":
                "Leave me the key. I'll take it from here.");
        }else{
            if(self.getAttachedOrElse(Data.HANDOVER,Long.MIN_VALUE)==shift)return;
            String warning=null;
            var memory=Life.history(self).memories();
            outer:for(int i=memory.size()-1;i>=0;i--){
                var m=memory.get(i);
                if(m.when()>now || now-m.when()>21600)continue;
                switch(m.what()){
                    case WON,HELP->warning="We had trouble on this stretch. It's clear now. Take the long way back.";
                    case PARDON->warning="Our visitor settled the fine. Tell the others to stand down.";
                    case REPORTED->{
                        var who=level.getServer().getPlayerList().getPlayer(m.other());
                        if(who==null || !OathholdLaw.isWanted(who))continue;
                        Life.remember(partner,m.other(),LifeHistory.Event.REPORTED,"handed_on",self,0);
                        warning="There's an open charge. I saw them here earlier. Ask before you act.";
                    }
                    default->{continue;}
                }
                break outer;
            }
            if(warning==null && level.isRaining())warning="The steps are slippery. Stay on the inside going down.";
            if(warning==null)warning=owner.room()==null?"All quiet at "+owner.district()+". It's yours.":owner.room().bell();
            say(level,first(next.name())+". "+warning);
        }
        motion(1);
        self.setAttached(Data.HANDOVER,shift);
        Life.remember(self,partner,LifeHistory.Event.MET,taking?"took_the_keys":"passed_the_keys");
        if(taking)level.playSound(null,self.blockPosition(),SoundEvents.CHAIN_HIT,SoundSource.NEUTRAL,.28F,1.26F);
    }
    private static String first(String name){return name.substring(0,name.indexOf(' '));}
    private static boolean meal(net.minecraft.world.item.ItemStack item){
        var food=item.get(net.minecraft.core.component.DataComponents.FOOD);
        return food!=null && food.nutrition()>=3 && (item.is(net.minecraft.world.item.Items.BREAD)
            || item.is(net.minecraft.world.item.Items.COOKED_COD) || item.is(net.minecraft.world.item.Items.BAKED_POTATO)
            || item.is(net.minecraft.world.item.Items.COOKED_SALMON));
    }
    private void breakBread(ServerLevel level,long sky){
        long day=sky-owner.age(sky);
        if(self.getAttachedOrElse(Data.ATE,Long.MIN_VALUE)>=day)return;
        var box=base.offset(owner.room().at(0,8,-3));
        if(!level.hasChunkAt(box) || !(level.getBlockEntity(box) instanceof net.minecraft.world.level.block.entity.BarrelBlockEntity barrel)
                || self.distanceToSqr(Vec3.atCenterOf(box))>13)return;
        for(int i=0;i<barrel.getContainerSize();i++){
            if(!meal(barrel.getItem(i)))continue;
            var bite=barrel.removeItem(i,1);
            if(bite.isEmpty())return;
            barrel.setChanged();
            self.setAttached(Data.ATE,day);
            if(self.getHealth()<self.getMaxHealth() && self.getLastHurtByMob()==null)self.heal(2);
            motion(3);
            level.playSound(null,self.blockPosition(),SoundEvents.GENERIC_EAT.value(),SoundSource.NEUTRAL,
                .27F,.78F+rate/600F);
            return;
        }
        if(reached==42)say(level,"No supper left. I'll ask for another loaf on my round.");
    }
    private BlockPos rendezvous(){
        var room=owner.room();
        if(room!=null)return room.brief(owner.slot());
        // Meet at a point on this beat, never cross the arena or
        // climb to the dais while a ceremony is underway.
        return switch(owner.company()){
            case 8->new BlockPos(764,2,owner.lane()*2);
            case 9->new BlockPos(owner.lane()*2,6,242);
            case 10->new BlockPos(551,2,owner.lane()*2);
            case 11->new BlockPos(owner.lane()*2,1,181);
            case 13,14->new BlockPos(owner.lane()*2,17,(owner.company()==13?-125:-153)+owner.slot()/2*2);
            default->owner.position();
        };
    }
    private BlockPos rounds(long time){
        var room=owner.room();
        int lane=owner.routeLane(time);
        // Adjacent pairs follow staggered lanes along the actual road.
        int leg=checkpoint&3;
        if(room!=null){
            return room.at((leg==1 || leg==2?2:1)*lane,0,post(leg));
        }
        int step=switch(leg){case 0->-8;case 1->1;case 2->8;default->-1;};
        return switch(owner.company()){
            case 8->owner.position().offset(step,0,-lane);
            case 9->new BlockPos(lane*2,6,242+step);
            case 10->new BlockPos(551+lane,2,step+lane*4);
            case 11->owner.position().offset(-lane,0,step);
            case 12->owner.slot()==2?owner.position().offset(step,0,0):owner.position().offset(0,0,step);
            case 13,14->owner.slot()==4?owner.position().offset(step/2,0,0):
                owner.position().offset(-lane,0,step/2);
            default->owner.position();
        };
    }
    // Two adjacent lanes, with the incoming guard leading. A witness
    // or a chase can draw one away. Regroup by sight at the next stop.
    private void together(ServerLevel l,long now,long sky){
        if(owner.room()==null)return;
        int lead=owner.caller(sky);
        if(leg!=lead){
            leg=lead;
            checkpoint=0;leave=escort=0;colleague=null;
        }
        if(now>=escort){
            escort=now+29;
            int partner=owner.opposite(sky).number();
            colleague=l.getEntitiesOfClass(Mob.class,self.getBoundingBox().inflate(17,2,17),
                a->a!=self && a instanceof OathForm.Knight && number(a)==partner
                    && a.getTarget()==null && !a.isSleeping() && GuardDetail.subject(a)==null && self.hasLineOfSight(a))
                    .stream().findFirst().orElse(null);
        }
        if(colleague==null || !colleague.isAlive() || colleague.getTarget()!=null || colleague.isSleeping())return;
        if(lead==owner.slot()){
            if(leave!=0 && now+8>=leave && reached<162 && self.distanceToSqr(colleague)>31){
                leave+=13;
                self.getLookControl().setLookAt(colleague,21,22);
            }
        }else{
            BlockPos goal=colleague.getNavigation().getTargetPos();
            if(goal==null || colleague.getNavigation().isDone())return;
            for(int j=0;j<4;j++){
                var step=owner.room().at(j==1 || j==2?-2:-1,0,post(j));
                if(checkpoint!=j && base.offset(step).equals(goal)){
                    checkpoint=j;
                    reached=0;leave=0;
                    break;
                }
            }
        }
    }
    private int post(int leg){
        int reach=owner.company()==7?15:owner.company()>=4?36:22;
        return switch(leg){case 0->-reach;case 1->-9;case 2->reach;default->7;};
    }
    private void inspect(ServerLevel level,long now){
        var partner=SecondLantern.stop(self,level,now);
        if(partner==1){leave=now+77;motion(2);return;}
        if(partner==3){checkpoint=(checkpoint+2)&3;leave=now;reached=2;}
        if(reached==1 || leave==0){
            leave=now+47+polite;
            motion(2);
        }
        if(visit==null && (reached==1 || reached%13==2))visit=SecondLantern.Check.nearby(self,level,now);
        if(visit!=null){
            if(visit.visit(self,level,now)){
                leave=now+34;motion(2);return;
            }
            visit=null;
        }
        if(now>=leave){
            reached=0;leave=0;checkpoint=(checkpoint+1)&3;
            destination=null;motion(0);return;
        }
        if((reached%19)==2){
            var witness=level.getEntitiesOfClass(OathholdCitizen.class,self.getBoundingBox().inflate(5.8,2,5.8),
                a->a.isAlive() && !a.isSleeping() && a.freeForWork() && self.hasLineOfSight(a))
                .stream().min(Comparator.comparingDouble(self::distanceToSqr)).orElse(null);
            if(witness!=null){
                self.getLookControl().setLookAt(witness,28,22);
                var incident=Life.history(witness).memories();
                for(int n=incident.size()-1;n>=0;n--){
                    var m=incident.get(n);
                    if(m.when()>now || now-m.when()>=5600 || now<report)continue;
                    if(m.what()!=LifeHistory.Event.RESCUE && m.what()!=LifeHistory.Event.HARM)continue;
                    witness.getLookControl().setLookAt(self,20,20);
                    Life.remember(self,m.other(),LifeHistory.Event.REPORTED,"street_witness",witness,0);
                    say(level,m.what()==LifeHistory.Event.RESCUE?
                        "Were you hurt before the watch arrived?":"Show me where it happened.");
                    motion(1);report=now+4600;
                    break;
                }
            }else face(owner.position());
        }
    }
    @Override public void tick(){
        if(!(self.level() instanceof ServerLevel l) || owner==null || self.isSleeping())return;
        long now=l.getGameTime(),sky=l.getOverworldClockTime();
        var use=owner.plan(sky,l.isRaining(),self.getHealth()<self.getMaxHealth()*.45F);
        if(use!=last){
            failedAt=brief=leave=escort=0;colleague=null;visit=null;
            destination=null;
            check=0;last=use;motion(0);
        }
        var guest=self.getAttached(SecondLantern.Data.WALKER);
        if(guest!=null){
            var p=l.getServer().getPlayerList().getPlayer(guest.guest());
            int steps=0;
            if(p!=null && now%6==Math.floorMod(self.getId(),6)){
                if(SecondLantern.stride(guestMark,p.position()) && SecondLantern.stride(escortMark,self.position()))steps=6;
                guestMark=p.position();escortMark=self.position();
            }
            if(SecondLantern.follow(self,l,now,use,steps)){
                self.getNavigation().stop();
                self.setXxa(0);self.setZza(0);
                if(guest.phase()==SecondLantern.OFFER)check=0;
                else leave=now+63;
                if(p!=null && now%11==self.getId()%11)self.getLookControl().setLookAt(p,23,21);
                return;
            }
        }else guestMark=escortMark=null;
        if(now<failedAt)return;
        var room=owner.room();
        boolean rest=use==REST || use==TURN_IN;
        boolean stay=rest || use==MEAL;
        // A pre-gallery save, missing bed, or another occupant never
        // grants permission to build a replacement under the knight.
        if(stay && room!=null && !inside && !intact(l,base,room,owner.slot(),false))
            stay=false;
        if(stay && room!=null){
            if(!homebound){
                if(!house(l,now,false))return;
                homebound=true;destination=null;
            }
            if(rest){
                if(!go(room.aisle(owner.slot()),31,now)){
                    if(failed>5){fail(now);homebound=false;}
                    return;
                }
                face(room.bed(owner.slot()));
                if(use==REST && reached%34==7 && intact(l,base,room,owner.slot(),false)
                        && self.startSleeping(base.offset(room.bed(owner.slot())))){
                    motion(0);feet.loseWay();return;
                }
                motion(4);
            }else{
                if(!go(room.kit(owner.slot()),52,now)){
                    if(failed>5)fail(now);
                    return;
                }
                face(room.at(0,8,-3));
                if(reached%187==42)breakBread(l,sky);
                if(reached%187==153)motion(4);
            }
            return;
        }
        if(inside){
            homebound=false;
            if(!house(l,now,true))return;
        }
        if(use==ROUND || use==INSPECT)together(l,now,sky);
        var next=switch(use){
            case WAKE,BRIEF->rendezvous();
            case ROUND,ESCORT,INSPECT->rounds(sky);
            default->owner.position();
        };
        if(!go(next,use==BRIEF || use==WAKE?69:101,now)){
            if(failed>=6)fail(now);
            return;
        }
        switch(use){
            case BRIEF->talk(l,sky,now);
            case ESCORT,INSPECT,ROUND->inspect(l,now);
            case MEAL,TURN_IN,REST->motion(4);
            case TRAIN->{if(reached%171==7)motion(5);else if(reached%171==105)motion(0);}
            default->{if(reached%19==1)face(rounds(sky));}
        }
    }
}
