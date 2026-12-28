package dev.wildercord.world.sites.oathhold;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;

import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static net.minecraft.commands.Commands.literal;

import static dev.wildercord.world.sites.oathhold.SeventhPane.valid;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.mixin.FishingHookAccessor;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A song has two endings. Carry one on the line and collect four
 * different waters, then go back to the cook for the missing verse. */
public final class MoonThief {
    private MoonThief(){}
    private static final int FINCH=1,PEACH=2,FAVOUR=4,IVY=8,HOME=16,HETTIE=32;
    private static final int TOUR=4;
    static final int LOCK=22;
    private static final Chart NEW=new Chart(0,List.of());
    public record Chart(int flags,List<Identifier> waters){
        public Chart{waters=List.copyOf(waters);}
        public boolean heard(int s){return (flags&(s<0?FINCH:PEACH))!=0;}
        public boolean both(){return (flags&3)==3;}
        public boolean ready(){return both() && waters.size()==TOUR;}
        public boolean sung(){return (flags&(IVY|HETTIE))!=0;}
        public boolean part(int side){return (flags&(side<0?IVY:HETTIE))!=0;}
        public boolean duet(){return part(1) && part(-1);}
        public boolean active(){return both() && (flags&HOME)==0;}
        public int side(){return (flags&FAVOUR)==0?-1:1;}
        public int bonus(){return active()?3+waters.size()+(sung()?1:0):0;}
        Chart learn(int s){
            if(heard(s))return this;
            int n=flags|(s<0?FINCH:PEACH);
            return new Chart((n&3)==3 && s>0?n|FAVOUR:n,waters);
        }
        Chart choose(int s){
            if(!both())return this;
            return new Chart((flags&~(HOME|FAVOUR))|(s>0?FAVOUR:0),waters);
        }
        Chart rest(boolean away){
            return !both()?this:new Chart(away?flags|HOME:flags&~HOME,waters);
        }
        Chart visit(Identifier water){
            if(!active() || ready() || waters.contains(water))return this;
            var sea=new ArrayList<>(waters);
            sea.add(water);
            return new Chart(flags,sea);
        }
        Chart sing(int s){return ready() && !part(s)?new Chart(flags|(s<0?IVY:HETTIE),waters):this;}
    }
    private static final class Data{
        static final Codec<Chart> SAVE=RecordCodecBuilder.create(i->i.group(
            Codec.intRange(0,63).fieldOf("song").forGetter(Chart::flags),
            Identifier.CODEC.listOf(0,TOUR).fieldOf("waters").forGetter(Chart::waters)
        ).apply(i,Chart::new));
        static final AttachmentType<Chart> LOG=AttachmentRegistry.create(Wildercord.id("moon_carp"),
            b->b.persistent(SAVE).copyOnDeath().syncWith(StreamCodec.composite(
                ByteBufCodecs.VAR_INT,Chart::flags,Identifier.STREAM_CODEC.apply(ByteBufCodecs.list(TOUR)),Chart::waters,Chart::new),
                AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Watch> GLINT=AttachmentRegistry.create(Wildercord.id("silver_tail"),b->{});
        static void init(){}
    }
    static void init(){
        Data.init();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers()){
                Watch w=p.getAttached(Data.GLINT);
                if(w!=null)watch(p,w);
                if(p.fishing!=null)angler(p,p.fishing);
            }
        });
    }
    public static Chart read(Player p){return p==null?NEW:p.getAttachedOrElse(Data.LOG,NEW);}
    static String name(int s){return s<0?"The Finch":"The Peach";}
    static final class Watch{
        final int side;
        final BlockPos town;
        int streak,slip;
        Watch(int side,BlockPos town){this.side=side;this.town=town;}
        boolean hold(boolean follows){
            if(follows){
                slip=0;
                streak++;
            }else if(++slip>4)streak=Math.max(0,streak-2);
            return streak>=LOCK;
        }
    }
    private static boolean intact(ServerPlayer p,BlockPos h,int s){
        BlockPos b=MoonScale.cup(s).offset(h);
        var level=p.level();
        return b.closerToCenterThan(p.position(),5) && level.getBlockState(b).is(MirrorPool.CUP)
            && level.getBlockState(b.offset(0,0,s)).is(RoyalMasonry.GOLD)
            && level.getBlockState(b.offset(0,0,-3*s)).is(net.minecraft.world.level.block.Blocks.WATER);
    }
    private static String help(int s){
        return "Empty hand on the copper cup in the rim. Stay by the gold, crouch and follow the silver tail with your eyes. "+
            (s<0?"She leaps highest.":"She has two long white streamers.");
    }
    static InteractionResult touch(ServerPlayer p,BlockPos pos){
        if(!p.getMainHandItem().isEmpty() || !valid(p))return InteractionResult.PASS;
        BlockPos h=WingForge.city(p);
        if(h==null)return InteractionResult.PASS;
        int s=pos.getZ()<h.getZ()?-1:1;
        if(!MoonScale.cup(s).offset(h).equals(pos) || !intact(p,h,s))return InteractionResult.PASS;
        Chart a=read(p);
        if(a.both()){
            Chart b=a.choose(s);
            if(!b.equals(a))p.setAttached(Data.LOG,b);
            say(p,name(s)+" stole the moon. "+(s<0?"He fed the flame to his children.":"She hung it from her lowest branch."));
            say(p,advice(b));
        }else if(a.heard(s)){
            say(p,"I know that tune. Find "+name(-s)+" across the fountain.");
        }else{
            p.setAttached(Data.GLINT,new Watch(s,h));
            say(p,help(s));
        }
        bell(p,.87F);
        return InteractionResult.SUCCESS_SERVER;
    }
    private static void bell(ServerPlayer p,float pitch){
        p.level().playSound(null,p.blockPosition(),SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,.59F,pitch);
    }
    private static void watch(ServerPlayer p,Watch w){
        if(!valid(p) || !intact(p,w.town,w.side)){
            p.removeAttached(Data.GLINT);
            return;
        }
        Vec3 eye=p.getEyePosition().subtract(Vec3.atLowerCornerOf(w.town));
        int s=w.side;
        double d=s*eye.z-MoonScale.Z;
        boolean poised=p.isShiftKeyDown() && d>=3 && Math.abs(eye.x-MoonScale.X-.5)<3.5 && p.onGround();
        boolean look=poised && MoonScale.aim(s,eye,p.getLookAngle(),p.level().getGameTime());
        int last=w.streak;
        if(!w.hold(look)){
            if(look && w.streak>last && w.streak%7==0)bell(p,1.03F+w.streak*.027F);
            if(p.tickCount%4==0){
                int dots=w.streak/2;
                String words=!poised?"Crouch on the gold by the cup":w.streak==0?"Watch the silver tail":
                    "Silver tail    "+"◆".repeat(dots)+"◇".repeat(LOCK/2-dots);
                p.sendOverlayMessage(Component.literal(words).withColor(look?0x96fff4:0xffdc95));
            }
            return;
        }
        p.removeAttached(Data.GLINT);
        var a=read(p);
        if(a.heard(s))return;
        var b=a.learn(s);
        p.setAttached(Data.LOG,b);
        p.giveExperiencePoints(b.both()?145:75);
        bell(p,1.88F);
        say(p,name(s)+(s<0?" dropped a spark into the pool.":" lost a leaf. It grew a tail."));
        if(b.both()){
            say(p,"145 XP   ·   A little moon follows your fishing line. Touch either cup to change the ending.");
            say(p,advice(b));
        }else say(p,"75 XP   ·   Go round the fountain. Try the cup under "+name(-s)+".");
    }
    /** A real open-water bite. A dry cast, a hooked mob, a succession
     * of casts into the school pond or the same biome cannot fill the book. */
    private static void angler(ServerPlayer p,FishingHook hook){
        Chart a=read(p);
        if(!a.active() || a.ready() || !p.isAlive() || p.isSpectator() || p.level().dimension()!=Level.OVERWORLD ||
           !hook.isAlive() || hook.getPlayerOwner()!=p || hook.getHookedIn()!=null || !hook.isOpenWaterFishing() ||
           ((FishingHookAccessor)(Object)hook).wildercord$nibble()<=0)return;
        var key=p.level().getBiome(hook.blockPosition()).unwrapKey();
        if(key.isEmpty())return;
        var place=key.get().identifier();
        Chart b=a.visit(place);
        if(a==b)return;
        p.setAttached(Data.LOG,b);
        say(p,"A scale from "+place.getPath().replace('_',' ')+"   ·   "+b.waters.size()+" of four waters");
        if(b.ready())say(p,"The little moon knows the tune. Hum it to Ivy or Hettie at the east fountain.");
    }
    public static int bonus(FishingHook hook){
        return hook.getPlayerOwner() instanceof ServerPlayer p && hook.level().dimension()==Level.OVERWORLD?
            read(p).bonus():0;
    }
    static String advice(Chart a){
        if(!a.both())return "Find the two cups at the east fountain. "+help(a.heard(-1)?1:-1);
        if(!a.active())return "The little moon is home. Call it back with /adventurer koi show.";
        String boost="   ·   +"+a.bonus()+" points toward a tangled rune in open Overworld water, before the cap and loot settings.";
        if(a.sung() && !a.duet())return "Take the tune across the fountain to "+(a.part(-1)?"Hettie.":"Ivy.")+boost;
        if(a.duet())return name(a.side())+" stole the moon"+boost;
        return (a.ready()?"Sing to either cook at the east fountain.":"Get a bite in four Overworld biomes. "+a.waters.size()+"/4")+boost;
    }
    static boolean sing(ServerPlayer p,OathholdCitizen actor){
        var f=actor.pond();
        var a=read(p);
        if(f==null || f.job()!=Fishmonger.Job.COOK || !a.ready() || !valid(p) || !actor.isAlive() ||
            !actor.willing(p) || p.level()!=actor.level() || actor.distanceToSqr(p)>36 || !p.hasLineOfSight(actor))return false;
        BlockPos h=WingForge.city(p);
        var post=f.post();
        if(h==null || !actor.workplace().equals(h.offset(post.lx(),post.ly(),post.lz())) ||
            !actor.workplace().closerToCenterThan(actor.position(),6))return false;
        Chart b=a.sing(f.side());
        if(a!=b)p.setAttached(Data.LOG,b);
        if(a!=b && b.duet()){
            bell(p,1.37F);
            say(p,"Two cooks in a cup   ·   There’s a little sister by the float. See if you can spot her next time you cast.");
        }
        if(!a.sung()){
            bell(p,1.76F);
            p.giveExperiencePoints(180);
            say(p,"The last verse   ·   180 XP   ·   Your carp wears a gold crown. Eight points toward a tangled rune.");
        }
        return true;
    }
    private static int show(ServerPlayer p,int action){
        Chart a=read(p);
        if(action!=0){
            Chart b=a.rest(action<0);
            if(!b.equals(a))p.setAttached(Data.LOG,b);
            a=b;
        }
        say(p,"The Moon Thief   ·   "+advice(a));
        if(a.both()){
            if(!a.waters.isEmpty())say(p,"Waters   ·   "+String.join(", ",a.waters.stream().map(id->id.getPath().replace('_',' ')).toList()));
            if(a.active())say(p,"/adventurer koi hide lets your companion rest. The rune bonus sleeps too.");
        }
        BlockPos h=WingForge.city(p);
        if(h!=null)for(int s:new int[]{-1,1})say(p,name(s)+"   ·   "+MoonScale.cup(s).offset(h).toShortString());
        return 1;
    }
    static LiteralArgumentBuilder<CommandSourceStack> command(){
        return literal("koi").executes(c->show(c.getSource().getPlayerOrException(),0))
            .then(literal("show").executes(c->show(c.getSource().getPlayerOrException(),1)))
            .then(literal("hide").executes(c->show(c.getSource().getPlayerOrException(),-1)));
    }
}
