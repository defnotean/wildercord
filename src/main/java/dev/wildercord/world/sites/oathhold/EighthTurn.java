package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.folk.FolkTalk;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.ButtonFolk.*;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;

/** An invitation closes before the music starts. Left and right
 * circles pass eight times, always halfway between the wooden uprights.
 * The visible shoes and the server use exactly the same eight points. */
public final class EighthTurn {
    private EighthTurn(){}
    public static final int BEAT=54,GRACE=10;
    public record Circle(BlockPos centre,int step,long first,int hits){
        public long due(int n){return first+n*BEAT;}
        public int score(){return Integer.bitCount(hits);}
        public boolean hit(int i){return (hits&1<<i)!=0;}
        public ButtonFolk partner(){return get(49+step);}
        public int now(long t){return (int)clamp(floorDiv(t-first+BEAT-GRACE-1,BEAT),0,8);}
        public double angle(int i){return partner().bearing(due(i));}
        public Vec3 shoe(int i){
            double a=angle(i);
            return Vec3.atBottomCenterOf(centre.above()).add(sin(a)*5.991,0,cos(a)*5.991);
        }
        Circle dance(long tick,Vec3 p){
            int n=now(tick);
            if(n>7 || hit(n) || abs(tick-due(n))>GRACE)return this;
            var d=p.subtract(shoe(n));
            if(abs(d.y)>.31 || d.horizontalDistanceSqr()>1.173*1.173)return this;
            return new Circle(centre,step,first,hits|1<<n);
        }
    }
    static Circle next(BlockPos tree,int step,long t){
        return new Circle(tree.immutable(),step,(floorDiv(t+64-27+BEAT-1,BEAT)*BEAT)+27,0);
    }
    private record Offer(UUID who,long until){}
    private static final class Data {
        static final AttachmentType<Offer> ASK=AttachmentRegistry.create(Wildercord.id("tree_partner"),a->{});
        static final AttachmentType<Circle> TURN=AttachmentRegistry.create(Wildercord.id("eighth_turn"),
            a->a.syncWith(StreamCodec.composite(BlockPos.STREAM_CODEC,Circle::centre,ByteBufCodecs.VAR_INT,Circle::step,
                ByteBufCodecs.VAR_LONG,Circle::first,ByteBufCodecs.VAR_INT,Circle::hits,Circle::new),AttachmentSyncPredicate.targetOnly()));
        // Low byte records all the partners. The next three bits
        // identify the last turn learned. Only this survives a restart.
        static final AttachmentType<Integer> COLOURS=AttachmentRegistry.create(Wildercord.id("dance_card"),
            a->a.persistent(Codec.intRange(0,2047)).copyOnDeath().syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    public static Circle circle(Player p){return p.getAttached(Data.TURN);}
    public static int card(Player p){return p.getAttachedOrElse(Data.COLOURS,0);}
    public static boolean knows(int card,int step){return step>=0 && step<8 && (card&(1<<step))!=0;}
    public static int known(int card){return Integer.bitCount(card&255);}
    public static int selected(int card){return knows(card,card>>8)?card>>8:-1;}
    static int learn(int card,Circle turn){
        if(turn.score()<6)return card;
        return (card&255)|(1<<turn.step)|(turn.step<<8);
    }
    public static String title(int step){
        return switch(step){
            case 0->"Sun under Silk";
            case 1->"The Weather Vane";
            case 2->"A Pink Knot";
            case 3->"The Broom";
            case 4->"One Boot";
            case 5->"The Soup Bowl";
            case 6->"A Lamp Goes Out";
            case 7->"One More Turn";
            default->"The Eighth Turn";
        };
    }
    static String invitation(int step){
        return switch(step){
            case 0->"If you see the yellow one coming, duck. I get one turn beneath the whole sky.";
            case 1->"Watch the roof if you're dizzy. I learnt to turn by looking at that gull.";
            case 2->"There's a pink knot at the end of the long one. Follow it all the way round.";
            case 3->"Long strokes. Pretend the whole floor needs sweeping in one turn.";
            case 4->"Hop on the good foot. If you haven't got one, borrow mine.";
            case 5->"Arms wide and a low bow. Try not to spill a drop.";
            case 6->"Take a step where it's dark. I'll bring the lamp to you.";
            case 7->"You start to bow and then you think, just one more. That's the step.";
            default->throw new IllegalArgumentException();
        };
    }

    static String taught(int step){
        return switch(step){
            case 0->"Dun! Could you see us from the inn?";
            case 1->"My sister taught me. Now it's your turn.";
            case 2->"Keep the knot. You'll know who it's from.";
            case 3->"I'll ask Nim for a longer broom.";
            case 4->"Two steps on one foot. See?";
            case 5->"Not a drop on your coat. Lovely.";
            case 6->"My mother wants you back tomorrow.";
            case 7->"They can turn the lamps out now.";
            default->throw new IllegalArgumentException();
        };
    }

    private static boolean planted(ServerPlayer p,BlockPos foot){
        var l=p.level();
        return l.hasChunkAt(foot) && l.getBlockState(foot.above()).is(RoyalMasonry.COPPER_ROSE)
            && l.getBlockState(foot.above(13)).is(GOLD_BLOCK) && l.getBlockState(foot.above(14)).is(RoyalMasonry.LIT);
    }

    private static BlockPos tree(ServerPlayer p,OathholdCitizen c){
        var actor=c.buttonMaker();
        if(actor==null || actor.dancer()<0 || !c.willing(p) || !SeventhPane.valid(p)
            || !c.isAlive() || p.distanceToSqr(c)>36 || !p.hasLineOfSight(c) || p.isPassenger())return null;
        var chart=OathholdLaw.chart(p.level(),c.workplace()).orElse(null);
        if(chart==null || !c.workplace().equals(new BlockPos(chart.originX()+actor.post().lx(),
            chart.baseY()+1,chart.originZ()+actor.post().lz())))return null;
        var centre=new BlockPos(chart.originX()+TREE_X,chart.baseY(),chart.originZ()+TREE_Z);
        return planted(p,centre)?centre:null;
    }

    static boolean invite(ServerPlayer p,OathholdCitizen c){
        if(tree(p,c)==null || circle(p)!=null || LentButton.toss(p)!=null)return false;
        p.setAttached(Data.ASK,new Offer(c.getUUID(),p.level().getGameTime()+FolkTalk.TIMEOUT));
        return true;
    }
    static void accept(ServerPlayer p,OathholdCitizen actor){
        var q=p.getAttached(Data.ASK);
        if(q==null || !q.who.equals(actor.getUUID()))return;
        p.removeAttached(Data.ASK);
        var tree=tree(p,actor);
        long now=p.level().getGameTime();
        if(q.until<now || tree==null || circle(p)!=null)return;
        var f=actor.buttonMaker();
        p.setAttached(Data.TURN,next(tree,f.dancer(),now));
        p.sendOverlayMessage(Component.literal("Look for "+f.name()+"'s slippers between the posts."));
    }
    static void init(){
        Data.init();
        ServerTickEvents.END_SERVER_TICK.register(s->{
            for(var p:s.getPlayerList().getPlayers()){
                var turn=circle(p);
                if(turn!=null)play(p,turn);
            }
        });
    }
    private static void play(ServerPlayer p,Circle a){
        long now=p.level().getGameTime();
        if(!SeventhPane.valid(p) || p.isPassenger() || p.isFallFlying() || p.getAbilities().flying || p.isSleeping()
            || !a.centre.closerToCenterThan(p.position(),11.65) || now<a.first-120 || !planted(p,a.centre)){
            p.removeAttached(Data.TURN);
            p.sendOverlayMessage(Component.literal("Come and take another turn when you like."));
            return;
        }
        var f=a.partner();
        if(now>a.due(7)+GRACE){
            p.removeAttached(Data.TURN);
            if(a.score()<6){
                p.sendSystemMessage(Component.literal(f.name()+"   ·   "+a.score()+" of 8. Follow my shoes all the way round. Six passes will do it."));
                return;
            }
            int before=card(p),after=learn(before,a);
            p.setAttached(Data.COLOURS,after);
            boolean first=!knows(before,a.step);
            if(first)p.giveExperiencePoints(known(after)==8?124:44);
            p.sendSystemMessage(Component.literal(f.name()+"   ·   "+taught(a.step)).withColor(f.colour()));
            p.sendSystemMessage(Component.literal(title(a.step)+"   ·   "+a.score()+" passes   ·   "+known(after)+" turns learnt"+
                (first?"   ·   "+(known(after)==8?124:44)+" XP":"")).withStyle(ChatFormatting.GOLD));
            p.sendSystemMessage(Component.literal("Ask a school friend with eight bond about their circle to try this step together."));
            return;
        }
        int n=a.now(now);
        var b=p.onGround()?a.dance(now,p.position()):a;
        if(b!=a){
            p.setAttached(Data.TURN,b);
            p.level().playSound(null,p,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,.689F,1F);
            p.sendOverlayMessage(Component.literal(f.name()+"   ·   "+b.score()+" in step").withColor(f.colour()));
        }else if(n<8 && now==a.due(n)-30)
            p.sendOverlayMessage(Component.literal(title(a.step)+"   ·   "+(n+1)+" of 8   ·   "+a.score()+" in step"));
    }
}
