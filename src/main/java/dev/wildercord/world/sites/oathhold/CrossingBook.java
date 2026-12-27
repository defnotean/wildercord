package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.codec.ByteBufCodecs;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.SwanLine.*;

/** Thirty Knots Short. The two witnesses, a measured stretch of real
 * track and a surviving copy of the erased depth lead back to Hett.
 * Station ink follows its visitor. Adjacent bell trips stay in one city. */
public final class CrossingBook {
    private CrossingBook(){}
    public static final int ALL=63, ASKED=64, ROPE=128, LESSON=256, MEASURED=512, LEAD=1024,
        NAMED=2048, PRIVATE=4096, ANSWER=NAMED|PRIVATE;
    private static final class Data {
        static final AttachmentType<Integer> BOOK=AttachmentRegistry.create(Wildercord.id("thirty_knots"),
            b->b.persistent(Codec.INT).copyOnDeath().syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Long> FRUIT=AttachmentRegistry.create(Wildercord.id("fresh_citrus"),
            b->b.persistent(Codec.LONG).copyOnDeath());
        static final AttachmentType<Map<String,Integer>> LAMPS=AttachmentRegistry.create(Wildercord.id("four_bells"),
            b->b.persistent(Codec.unboundedMap(Codec.STRING,Codec.INT)).copyOnDeath());
        static final AttachmentType<Long> ARRIVAL=AttachmentRegistry.create(Wildercord.id("just_rang"),b->{});
        static void init(){}
    }
    static void init(){Data.init();}
    public static int ink(Player p){return p.getAttachedOrElse(Data.BOOK,0);}
    public static int bells(ServerPlayer p,BlockPos home){
        return p.getAttachedOrElse(Data.LAMPS,Map.of()).getOrDefault(home.toShortString(),0);
    }
    static int visit(int book,SwanFolk office,int to){
        if((book&ANSWER)!=0)return book;
        if(office.hett()){
            if(to==3)return book|ASKED;
            if((book&LEAD)!=0 && (to==5 || to==6))return book|(to==5?NAMED:PRIVATE);
        }
        if(to==3){
            if(office.work()==SwanFolk.Work.NETS)return book|ASKED|ROPE;
            if(office.work()==SwanFolk.Work.TEACHER && (book&ROPE)!=0)return book|LESSON;
        }
        return book;
    }
    static int speak(ServerPlayer p,SwanFolk office,int to){
        int bits=ink(p),next=visit(bits,office,to);
        if(next!=bits){
            p.setAttached(Data.BOOK,next);
            if((next&ANSWER)!=0){
                p.giveExperiencePoints(400);
                chime(p);
                say(p,"Thirty Knots Short   ·   400 XP. All four bell lifts are yours. Touch a hanging lamp. Use a compass between bells you've visited.");
            }
        }
        return next;
    }
    private static void chime(ServerPlayer p){
        p.level().playSound(null,p.blockPosition(),SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,.743F,1.16F);
    }
    static int punch(int bits,int from,int at){
        int a=index(from),b=index(at);
        int next=bits|1<<a|1<<b;
        if((bits&LESSON)!=0 && ((a==1 && b==2) || (a==2 && b==1)))next|=MEASURED;
        return next;
    }
    static void ride(ServerPlayer p,int from,int at){
        int bits=ink(p),next=punch(bits,from,at);
        p.setAttached(Data.BOOK,next);
        int stamps=Integer.bitCount((next^bits)&ALL);
        if(stamps>0){
            p.giveExperiencePoints(25*stamps);
            chime(p);
            say(p,"Swan Line   ·   "+Integer.bitCount(next&ALL)+"/6 stops   ·   "+(25*stamps)+" XP. "+
                ((next&ALL)==ALL?"A daily share of the harvest at any fruit cart.":"Change cars for new stamps. /adventurer line"));
        }
        if(((next^bits)&MEASURED)!=0)
            say(p,"Thirty knots short. A blue splice rests on your knee. Read the keeper's copy upstairs at the southeast Bell of Lead. /adventurer line");
        else say(p,stop(at).name+"   ·   "+stop(at).line);
    }
    public static boolean served(ServerPlayer p){
        return p.getAttachedOrElse(Data.FRUIT,Long.MIN_VALUE)==TournamentPrizes.day(p);
    }
    static String hamper(ServerPlayer p){
        if((ink(p)&ALL)!=ALL)return "Ride to all six stops and you can take the first fruit with you.";
        if(served(p))return "We've pressed the last lot. Come when I bring the next cart at dawn.";
        p.setAttached(Data.FRUIT,TournamentPrizes.day(p));
        p.getFoodData().eat(6,.708F);
        p.addEffect(new MobEffectInstance(MobEffects.SPEED,3600,1));
        return "Keep the peel in your pocket and the streets will slip under your feet. A full three minutes, even at a run.";
    }

    private static final String[] BELL={"Lead","Salt","Fire","Rain"};
    static int step(int mask,int here,boolean back){
        for(int j=1;j<=3;j++){
            int k=(here+(back?-j:j))&3;
            if((mask&(1<<k))!=0)return k;
        }
        return -1;
    }
    public static BlockPos stair(BlockPos home,int k,boolean top){
        return home.offset(k==1 || k==2?-600:600,top?37:1,k>1?-600:600);
    }
    static InteractionResult touch(ServerPlayer p,BlockPos pos){
        boolean compass=p.getMainHandItem().is(Items.COMPASS);
        if(!compass && !p.getMainHandItem().isEmpty() || !p.isAlive() || p.isSpectator()
                || !pos.closerToCenterThan(p.position(),5.4) || p.level().dimension()!=Level.OVERWORLD)
            return InteractionResult.PASS;
        var l=p.level();
        var city=OathholdLaw.chart(l,pos).orElse(null);
        if(city==null)return InteractionResult.PASS;
        var home=new BlockPos(city.originX(),city.baseY(),city.originZ());
        var local=pos.subtract(home);
        int x=local.getX(),z=local.getZ(),y=local.getY();
        if(Math.abs(x)!=600 || Math.abs(z)!=600)return InteractionResult.PASS;
        int k=x<0?(z<0?2:1):(z<0?3:0);
        boolean top=y==37;
        boolean shelf=(top || y==1) && l.getBlockState(pos).is(Blocks.LECTERN);
        boolean lamp=y==3 && l.getBlockState(pos).is(Blocks.LANTERN) || y==4 && l.getBlockState(pos).is(Blocks.IRON_CHAIN);
        if(!shelf && !lamp || !intact(p,home,k))return InteractionResult.PASS;

        int seen=bells(p,home),bits=ink(p);
        if((seen&1<<k)==0){
            var b=new HashMap<>(p.getAttachedOrElse(Data.LAMPS,Map.of()));
            seen|=1<<k;
            b.put(home.toShortString(),seen);
            p.setAttached(Data.LAMPS,Map.copyOf(b));
            say(p,"Bell of "+BELL[k]+"   ·   "+Integer.bitCount(seen)+"/4 towers. "+((bits&ANSWER)==0?
                "The keeper's copy is upstairs. Ask Hett at Ropewalk about the lifts.":"Touch the lamp to ascend. Crouch at the upper book to descend."));
        }
        if(top && k==0 && !compass && (bits&MEASURED)!=0 && (bits&LEAD)==0){
            p.setAttached(Data.BOOK,bits|LEAD);
            chime(p);
            say(p,"Six fathoms. The missing part of Willow's line. Bring the copy back to Hett under the west platform at Ropewalk. /adventurer line");
            return InteractionResult.PASS;
        }
        // Never steal an ordinary click on the books.
        if((bits&ANSWER)==0 || !lamp && !(top && p.isShiftKeyDown() && !compass))return InteractionResult.PASS;
        if(!EchoWhale.ready(p) || p.hurtTime>0 || l.getGameTime()<p.getAttachedOrElse(Data.ARRIVAL,-1L))
            return InteractionResult.FAIL;
        int dest=compass?step(seen,k,p.isShiftKeyDown()):k;
        if(dest<0){
            say(p,"Visit another bell first. Use your compass here to travel between visited bells.");
            return InteractionResult.SUCCESS;
        }
        var goal=stair(home,dest,!compass && !top);
        var end=goal.offset(dest==1 || dest==2?-1:1,0,0);
        var v=Vec3.atBottomCenterOf(end);
        var space=p.getBoundingBox().move(v.subtract(p.position()));
        if(!l.getWorldBorder().isWithinBounds(space))return InteractionResult.FAIL;
        l.getChunkAt(goal);
        l.getChunkAt(end);
        var floor=end.below();
        if(!intact(p,home,dest) || !l.getBlockState(floor).isFaceSturdy(l,floor,net.minecraft.core.Direction.UP)
                || !l.isEmptyBlock(end) || !l.isEmptyBlock(end.above()) || !l.noCollision(p,space)){
            say(p,"There's no room beside that book. The keeper's holding the bell.");
            return InteractionResult.FAIL;
        }
        if(!p.teleportTo(l,v.x,v.y,v.z,Set.of(),v.x>goal.getX()?90:-90,0,false))return InteractionResult.FAIL;
        p.setAttached(Data.ARRIVAL,l.getGameTime()+17);
        p.setDeltaMovement(Vec3.ZERO);
        p.resetFallDistance();
        l.playSound(null,end,SoundEvents.BELL_BLOCK,SoundSource.BLOCKS,.62F,.88F+.126F*dest);
        l.sendParticles(ParticleTypes.END_ROD,v.x,v.y+.5,v.z,26,.39,.91,.39,.092);
        say(p,"Bell of "+BELL[dest]+"   ·   "+(compass || top?
            "Touch the lamp to go up. Hold a compass to travel between bells. Crouch to reverse.":"Crouch and touch the book with an empty hand to go down."));
        return InteractionResult.SUCCESS;
    }
    private static boolean intact(ServerPlayer p,BlockPos home,int k){
        var foot=stair(home,k,false);
        var l=p.level();
        return l.getBlockState(foot.above(2)).is(Blocks.LANTERN) && l.getBlockState(foot).is(Blocks.LECTERN)
            && l.getBlockState(foot.above(3)).is(Blocks.IRON_CHAIN) && l.getBlockState(foot.above(36)).is(Blocks.LECTERN);
    }
    record Clue(int x,int y,int z,String hint){}
    static Clue clue(int n){
        if((n&ASKED)==0)return new Clue(482,1,-66,"Ask Hett under Ropewalk's west platform about the sounding line.");
        if((n&ROPE)==0)return new Clue(518,2,-89,"Find Willow Ketch at Soundings, the warehouse just north of Ropewalk.");
        if((n&LESSON)==0)return new Clue(855,9,-150,"Cross to Twilight School. Find Pell Farrow up on deck.");
        if((n&MEASURED)==0)return new Clue(483,15,-143,"Ride Blue Dyer to Ropewalk. Touch blue at the west platform. The opposite trip counts too.");
        if((n&LEAD)==0)return new Clue(600,37,600,"Climb the southeast Bell of Lead. Open What Came Back upstairs with an empty hand.");
        if((n&ANSWER)==0)return new Clue(482,1,-66,"Return to Hett. Decide what belongs on the line.");
        return new Clue(600,3,600,"Touch a tower lamp for a lift, or hold a compass to travel among the bells you've visited.");
    }
    static int trail(ServerPlayer p){
        int bits=ink(p);
        var a=clue(bits);
        var city=OathholdLaw.chart(p.level(),p.blockPosition()).orElse(null);
        var at=city==null?"":"  ("+(city.originX()+a.x)+", "+(city.baseY()+a.y)+", "+(city.originZ()+a.z)+")";
        say(p,"Thirty Knots Short   ·   "+a.hint+at);
        if((bits&ALL)==ALL)say(p,"Six stamps   ·   "+(served(p)?"New fruit at dawn.":"Ask at any fruit cart on the line for breakfast."));
        else{
            var missing=PLACES.stream().filter(s->(bits&(1<<s.ordinal()))==0).map(s->s.name).toList();
            say(p,"Swan Line   ·   Board or step off at "+String.join(", ",missing)+". Blue for one stop. Gold to the end.");
        }
        return 1;
    }
}
