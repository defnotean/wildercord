package dev.wildercord.world.sites.oathhold;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.VisitorBook;
import dev.wildercord.world.sites.oathhold.MarinerRoute.Stop;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.SeventhPane.valid;
import static dev.wildercord.world.sites.oathhold.FiveCalls.*;
import static dev.wildercord.world.sites.oathhold.PupTrot.*;
import static java.lang.Math.*;
import static net.minecraft.commands.Commands.literal;

/** The same dogs perform for the street and teach the visitor.
 * An attempt belongs to one player, one city and one loaded run.
 * Only the keeper's ledger and the rescue cooldown survive a logout. */
public final class RopeDogs {
    private RopeDogs(){}
    static final int STILL=40,REST=3600;
    private static final class Data {
        static final AttachmentType<FiveCalls> STORY=AttachmentRegistry.create(Wildercord.id("rope_dogs"),
            b->b.persistent(FiveCalls.SAVE).copyOnDeath().syncWith(FiveCalls.WIRE,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Run> RUN=AttachmentRegistry.create(Wildercord.id("rope_run"),b->{});
        static final AttachmentType<Kneel> HAND=AttachmentRegistry.create(Wildercord.id("open_palm"),b->{});
        static final AttachmentType<Long> READY=AttachmentRegistry.create(Wildercord.id("first_bell_rest"),
            b->b.persistent(Codec.LONG).copyOnDeath());
        static void init(){}
    }
    static void init(){
        Data.init();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers()){
                var b=book(p);
                if(b.earned())rescue(p);
                else if(b.has(ASK) && !b.has(ROLL))lesson(p,b);
            }
        });
    }
    public static FiveCalls book(Player p){return p==null?NEW:p.getAttachedOrElse(Data.STORY,NEW);}
    static FiveCalls memory(FiveCalls b,VisitorBook v){
        int a=v.find("turnkey/1"),k=v.find("turnkey/7");
        if(a==3 || k==3)return b.mark(LINK);
        if(a!=0)b=b.mark(DESK);
        if(k!=0)b=b.mark(PAGE);
        return b;
    }
    static FiveCalls chart(ServerPlayer p){return memory(book(p),FolkTalk.book(p));}
    static void save(ServerPlayer p,FiveCalls next){
        var old=book(p);
        if(next.equals(old))return;
        p.setAttached(Data.STORY,next);
        int xp=next.award(old);
        if(xp>0){
            p.giveExperiencePoints(xp);
            say(p,"The Rope Dogs   ·   "+xp+" XP");
        }
    }
    public static void supper(ServerPlayer p){
        if(book(p).earned())save(p,book(p).mark(FED));
    }

    private static boolean near(ServerPlayer p,OathholdCitizen actor,OathholdPopulation.PlannedSpawn post){
        if(!actor.isAlive() || actor.level()!=p.level() || p.distanceToSqr(actor)>36 ||
                !p.hasLineOfSight(actor) || !valid(p))return false;
        var h=WingForge.city(p);
        return h!=null && actor.workplace().equals(h.offset(post.lx(),post.ly(),post.lz()));
    }
    static void remember(ServerPlayer p,OathholdCitizen actor,int page,VisitorBook v){
        var f=actor.atExhibit();
        if(f==null || f.id()!=1 && f.id()!=7 || !near(p,actor,f.post()))return;
        boolean key=f.id()==1;
        if(page!=1 && page!=2 && (page!=3 || v.find(key?"turnkey/7":"turnkey/1")==0))return;
        var b=memory(book(p),v);
        save(p,b.mark(page==3?LINK:key?DESK:PAGE));
    }
    static boolean carve(ServerPlayer p,OathholdCitizen actor,int choice){
        var f=actor.atExhibit();
        if(f==null || f.id()!=4 || choice!=BOY && choice!=HOUND || !near(p,actor,f.post()))return false;
        var b=chart(p);
        if(!b.ready())return false;
        save(p,b.mark(choice));
        FerryKnot.hear(p,SoundEvents.AXE_STRIP.value(),.64F,1.22F);
        return true;
    }
    static boolean keeper(ServerPlayer p,OathholdCitizen actor){
        var f=actor.firstBell();
        if(f==null || f.id()!=1 && f.id()!=3 || !near(p,actor,f.post()))return false;
        var b=chart(p);
        if(!b.has(ASK)){
            save(p,b.mark(ASK));
            FerryKnot.hear(p,SoundEvents.BELL_BLOCK,.54F,1.76F);
        }else if(b.carving()!=0 && !b.earned()){
            save(p,b.mark(HOME));
            FerryKnot.hear(p,SoundEvents.BELL_BLOCK,.59F,1.37F);
            say(p,book(p).nextHint());
        }
        return true;
    }
    static boolean stamp(ServerPlayer p,BlockPos at,Block kind){
        return p.level().hasChunkAt(at) && p.level().getBlockState(at).is(kind);
    }
    private static boolean house(ServerPlayer p,BlockPos h,boolean roll){
        if(roll)return stamp(p,h.offset(577,8,-281),BreadHoist.FLAG) &&
            stamp(p,h.offset(580,1,-269),BreadHoist.FLAG) && stamp(p,h.offset(580,1,-279),BreadHoist.FLAG);
        return stamp(p,h.offset(23,0,-27),FirstBellHouse.BELL) &&
            stamp(p,h.offset(19,1,-27),FirstBellHouse.TAG) && stamp(p,h.offset(19,5,-27),FirstBellHouse.BELL);
    }
    static InteractionResult touch(ServerPlayer p,BlockPos at){
        if(!p.getMainHandItem().isEmpty() || !at.closerToCenterThan(p.position(),5) || !valid(p))return InteractionResult.PASS;
        var h=WingForge.city(p);
        if(h==null || !at.equals(h.offset(23,0,-27)) || !house(p,h,false))return InteractionResult.PASS;
        var b=chart(p).mark(ASK);
        save(p,b);
        say(p,b.nextHint());
        return InteractionResult.SUCCESS_SERVER;
    }

    static boolean byPaw(PupTrot dog,long t,Vec3 here){
        var q=dog.at(t);
        double dx=here.x-q.x(),dz=here.z-q.z();
        return abs(here.y)<.24 && q.carry()>=.83 && dx*dx+dz*dz<2.41*2.41;
    }
    record Run(BlockPos home,long beat,long first,Vec3 from,Vec3 last,int close,int missed){
        boolean clear(boolean roll){
            return roll?close>=36 && missed==0 && last.z>=-270.16 && last.z-from.z>=6.08:close>=7;
        }
    }
    static Run advance(Run previous,BlockPos h,long t,boolean roll,Vec3 here,boolean hand,boolean visible){
        var dog=roll?TEACAKE:SLOOP;
        if(abs(here.y)>.26 || !roll && (!hand || abs(here.x-23)>1.28 || abs(here.z+27)>1.12))return null;
        boolean close=visible && byPaw(dog,t,here);
        if(previous==null || !previous.home.equals(h) || previous.beat!=t-1 ||
                dog.age(t)<dog.age(previous.beat) || previous.last.distanceToSqr(here)>1)return
            !close || roll && here.z> -276.8?null:new Run(h,t,t,here,here,1,0);
        if(!close && (!roll || previous.missed>=7 || dog.age(t)>131))return null;
        return new Run(h,t,previous.first,previous.from,here,previous.close+(close?1:0),close?0:previous.missed+1);
    }
    private static void tell(ServerPlayer p,String message,boolean good){
        p.sendOverlayMessage(Component.literal(message).withColor(good?0xffdc65:0xbaffff));
    }
    private static boolean ground(ServerPlayer p){
        return p.isAlive() && !p.isSpectator() && !p.isPassenger() && !p.getAbilities().flying &&
            p.onGround() && !p.isInWater() && !p.isSleeping();
    }
    private static boolean hand(ServerPlayer p){
        return p.isShiftKeyDown() && p.getMainHandItem().isEmpty() && !p.isUsingItem();
    }
    private static void lesson(ServerPlayer p,FiveCalls b){
        var old=p.getAttached(Data.RUN);
        boolean roll=b.has(LINE);
        var dog=roll?TEACAKE:SLOOP;
        long t=p.level().getGameTime()-1;
        if(old==null && (roll?!p.onGround():!hand(p)) && floorMod(t,12)!=0)return;
        var h=WingForge.city(p);
        if(h==null || !ground(p) || !h.offset(dog.x,1,dog.z).closerToCenterThan(p.position(),8)
            || !valid(p) || !house(p,h,roll)){
            if(old!=null)p.removeAttached(Data.RUN);
            return;
        }
        var foot=Vec3.atBottomCenterOf(h.above());
        var here=p.position().subtract(foot);
        var q=dog.at(t);
        boolean visible=byPaw(dog,t,here) && p.level().clip(new ClipContext(p.getEyePosition(),
            foot.add(q.x(),.71,q.z()),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).getType()==HitResult.Type.MISS;
        var run=advance(old,h,t,roll,here,hand(p),visible);
        if(run==null){
            if(old!=null){
                p.removeAttached(Data.RUN);
                if(old.close>=4)tell(p,roll?"She'll come back. Start beside Ruby.":"Wait for the red line.",false);
            }else if(t%48==0 && (!roll || here.z< -276.6)){
                tell(p,roll?"Teacake   ·   Take the roll south together.":"Sloop   ·   Crouch on the copper with an empty hand.",false);
            }
            return;
        }
        if(!run.clear(roll)){
            p.setAttached(Data.RUN,run);
            if(old==null)FerryKnot.hear(p,SoundEvents.WOLF_PANT_BABY.value(),.43F,1.08F);
            if(roll && run.close%12==1 && run.missed==0)tell(p,here.z>q.z()+1.12?
                "Wait for her.":q.speed()<.19 && here.z< -277?"Wait for the turn...":"By her side   ·   South to Griff",true);
            return;
        }
        p.removeAttached(Data.RUN);
        var next=chart(p).mark(roll?ROLL:LINE);
        save(p,next);
        FerryKnot.hear(p,SoundEvents.WOLF_AMBIENT_BABY.value(),.7F,roll?1.29F:1.09F);
        p.level().sendParticles(ParticleTypes.HEART,foot.x+q.x(),foot.y+1.15,foot.z+q.z(),4,.201,.14,.206,.021);
        say(p,roll?"Griff   ·   Look at you two. It's still warm!":"Joel   ·   That's the hand that got me off the step.");
        say(p,next.nextHint()+"   /adventurer map dogs");
    }

    // Back on the road, the gesture learned at the bell buys one
    // chance to get out. Personal time persists, a partial hold does not.
    record Kneel(long start,Vec3 at){}
    static Kneel kneel(Kneel old,long now,long ready,Vec3 at,float health,boolean still){
        if(now<ready || !still || health<=0 || health>6)return null;
        if(old==null || old.start>now || old.at.distanceToSqr(at)>.16*.16)return new Kneel(now,at);
        return old;
    }
    public static long ready(Player p){return p.getAttachedOrElse(Data.READY,0L);}
    private static void rescue(ServerPlayer p){
        var old=p.getAttached(Data.HAND);
        if(old==null && p.getHealth()>6)return;
        long now=p.level().getGameTime();
        var k=kneel(old,now,ready(p),p.position(),p.getHealth(),ground(p) && hand(p) && !p.isInLava());
        if(k==null){
            if(old!=null)p.removeAttached(Data.HAND);
            return;
        }
        if(k!=old)p.setAttached(Data.HAND,k);
        int age=(int)(now-k.start);
        if(age==6 || age==17 || age==28 || age==36){
            int n=age<17?1:age<28?2:age<36?3:4;
            FerryKnot.hear(p,SoundEvents.NOTE_BLOCK_BELL.value(),.378F,.596F+n*.167F);
            tell(p,"Open hand   ·   "+"✦ ".repeat(n)+"· ".repeat(4-n),true);
        }
        if(age>=6 && age<STILL && age%2==0){
            double a=age*.284;
            for(int i=0;i<2;i++){
                double w=i==0?.63:-.63;
                p.level().sendParticles(new DustParticleOptions(i==0?0xc82728:0xffcd54,.97F),
                    p.getX()+w*cos(a),p.getY()+.08+.021*age,p.getZ()+w*sin(a),1,.015,.015,.015,.004);
            }
        }
        if(age<STILL)return;
        p.removeAttached(Data.HAND);
        p.setAttached(Data.READY,now+REST);
        p.heal(6);
        p.addEffect(new MobEffectInstance(MobEffects.SPEED,160,1,false,false,true));
        p.level().sendParticles(ParticleTypes.HEART,p.getX(),p.getY()+1.02,p.getZ(),6,.36,.29,.36,.03);
        FerryKnot.hear(p,SoundEvents.WOLF_AMBIENT_BABY.value(),.63F,1.11F);
        tell(p,"Joel's voice   ·   Both hands! Run!",true);
    }

    private static Stop post(OathholdPopulation.PlannedSpawn a,String name,String hint,boolean done){
        return new Stop(new BlockPos(a.lx(),a.ly(),a.lz()),name,hint,done);
    }
    static Stop stop(int i,int ink){
        var b=read(ink);
        return switch(i){
            case 0->post(RescueCrew.get(1).post(),"Mara Fen",b.earned()?
                "The first bell means a line is on the way. Crouch still on dry ground, empty hand, three hearts or less. Hold for two seconds.":b.has(ASK)?
                "Out on the copper, Sloop is going round again. Watch Cass let the rope go.":NEW.nextHint(),b.has(ASK));
            case 1->new Stop(new BlockPos(23,1,-27),"Sloop",b.has(LINE)?
                "Joel was waiting here when the dog brought him a rope. This time he caught it.":NEW.mark(ASK).nextHint(),b.has(LINE));
            case 2->new Stop(new BlockPos(577,1,-279),"Teacake",b.has(ROLL)?
                "A girl slept inside a rolled carpet at the Turnkey. Ask Novey at the door and Kitty under the paper castle.":read(ASK|LINE).nextHint(),b.has(ROLL));
            case 3->post(Visitors.get(1).post(),"Novey Reed",b.has(LINK)?
                "The girl who signed the guest book with a handprint has a better view for Novey now.":b.has(PAGE)?
                "Tell Novey you know the girl who slept in the carpet.":"Ask the woman under the brass key why she keeps so many spares.",b.has(DESK));
            case 4->post(Visitors.get(7).post(),"Kitty Blot",b.has(LINK)?
                "Kitty saw Kit bring Rusk ashore. The boy carried the dog. That winter the dog brought the rope to Joel.":b.has(DESK)?
                "Tell Kitty that Novey kept her key. Look for the town folding into a book.":"Ask the author at the Paper Stair if the little girl was real.",b.has(LINK));
            case 5->post(Visitors.get(4).post(),"Nel Wake",b.carving()!=0?
                "Look under the sail for the carving you chose. Joel and Mara are waiting at First Bell.":b.ready()?b.nextHint():
                "There is room for one more picture on the boat. Learn both dog runs and bring Novey and Kitty together first.",b.carving()!=0);
            case 6->post(RescueCrew.get(3).post(),"Joel Yarn",b.earned()?
                "Offer Rusk plain bread near a hungry school friend. Keep holding it until he reaches them. Find Rusk with /adventurer morning.":
                "Tell Joel what the carver put under the sail. He'll show you how he caught the line.",b.earned());
            default->throw new IndexOutOfBoundsException(i);
        };
    }
    static LiteralArgumentBuilder<CommandSourceStack> command(){
        return literal("dogs").executes(c->{
            var p=c.getSource().getPlayerOrException();
            var b=chart(p);
            say(p,"The Rope Dogs   ·   "+b.count()+" / 8   ·   "+b.nextHint());
            if(b.earned()){
                long s=max(0,(ready(p)-p.level().getGameTime()+19)/20);
                say(p,"Open hand   ·   "+(s>0?s+"s left":"Ready")+"   ·   Three hearts and eight seconds of speed, once in three minutes.");
                say(p,"Keep plain bread in hand. Offer it to Rusk near a hungry school friend. /adventurer morning");
            }else{
                var a=stop(b.next(),b.ink());
                var h=WingForge.city(p);
                say(p,a.name()+"   ·   "+(h==null?"":h.offset(a.local()).toShortString()+"   ·   ")+"/adventurer map dogs");
            }
            return 1;
        });
    }
}
