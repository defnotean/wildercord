package dev.wildercord.world.sites.oathhold;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.wildercord.Wildercord;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.FifthShadow.*;
import static dev.wildercord.world.sites.oathhold.SilkRiver.Z;
import static dev.wildercord.world.sites.oathhold.SilkRiver.WEST;
import static dev.wildercord.world.sites.oathhold.SilkRiver.LOCK;
import static dev.wildercord.world.sites.oathhold.SilkRiver.PITCH;
import static java.lang.Math.*;
import static net.minecraft.commands.Commands.literal;

/** The Fifth Shadow. Anyone can look, the part belongs to the listener.
 * No shared switch and no stored position on an interrupted crossing. */
public final class Understudy {
    private Understudy(){}
    private record Rehearsal(BlockPos home,Take last){}
    private static final class Data {
        static final AttachmentType<FifthShadow> ROLE=AttachmentRegistry.create(Wildercord.id("fifth_shadow"),
            b->b.persistent(SAVE).copyOnDeath().syncWith(WIRE,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Rehearsal> STEP=AttachmentRegistry.create(Wildercord.id("shadow_step"),
            b->{});
        static void init(){}
    }
    public static FifthShadow role(Player p){return p==null?STREET:p.getAttachedOrElse(Data.ROLE,STREET);}
    static void init(){
        Data.init();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers()){
                var role=role(p);
                if(role.stage())rehearse(p,role);
                if(role.earned() && p.tickCount%10==0 && lit(p))shine(p);
            }
        });
    }
    private static void save(ServerPlayer p,FifthShadow old,FifthShadow next){
        if(next==old)return;
        p.setAttached(Data.ROLE,next);
        int xp=next.award(old);
        if(xp>0){
            p.giveExperiencePoints(xp);
            say(p,"The Fifth Shadow   ·   "+xp+" XP");
        }
        FerryKnot.hear(p,SoundEvents.NOTE_BLOCK_BELL.value(),.58F,
            next.earned()?1.93F:next.returns()?1.624F:.81F+.199F*next.screen());
    }
    static boolean speak(ServerPlayer p,OathholdCitizen actor){
        var f=actor.underCarp();
        if(f==null || actor.level()!=p.level() || !actor.isAlive() || p.distanceToSqr(actor)>36
                || !p.hasLineOfSight(actor) || !SeventhPane.valid(p))return false;
        var h=WingForge.city(p);
        var post=f.post();
        if(h==null || !actor.workplace().equals(h.offset(post.lx(),post.ly(),post.lz())))return false;
        var part=role(p);
        if(part==STREET){
            save(p,part,BOW);
            say(p,BOW.hint()+"   /adventurer shadow");
        }else if(part.returns() && f.id()<=2){
            save(p,part,part.claim());
            var paper=new ItemStack(Items.PAPER);
            dev.wildercord.compat.McEntities.placeItemBackInInventory(p,paper);
            say(p,role(p).hint());
        }
        return true;
    }
    private static void rehearse(ServerPlayer p,FifthShadow part){
        var old=p.getAttached(Data.STEP);
        long now=p.level().getGameTime();
        if(old==null && (now%4!=0 || !p.onGround() || !p.getMainHandItem().isEmpty()))return;
        if(old!=null && old.last().tick()>=now)old=null;
        var h=WingForge.city(p);
        if(h==null || !eligible(p) || !check(p,h,part,old,now)){
            if(p.getAttached(Data.STEP)!=null)p.removeAttached(Data.STEP);
        }
    }
    private static boolean eligible(ServerPlayer p){
        return !p.getAbilities().flying && !p.isPassenger() && !p.isSleeping() && !p.isInWater()
            && !p.isUsingItem() && p.getMainHandItem().isEmpty() && p.getLookAngle().z<-.32
            && SeventhPane.valid(p);
    }
    private static boolean check(ServerPlayer p,BlockPos h,FifthShadow part,Rehearsal old,long t){
        var mark=h.offset(WEST+part.screen()*PITCH,0,Z);
        double x=p.getX()-mark.getX()-.5,z=p.getZ()-mark.getZ()-1;
        if(abs(x)>4 || abs(z)>1 || abs(p.getY()-mark.getY()-1)>1.5)return false;
        if(!RopeDogs.stamp(p,mark.offset(-3,1,-2),LOCK) || !RopeDogs.stamp(p,mark.above(8),LOCK)
            || !RopeDogs.stamp(p,mark,Blocks.POLISHED_BLACKSTONE))return false;
        var last=old==null || !h.equals(old.home())?null:old.last();
        var step=act(part,last,t,new Frame(x,z,p.getY()-mark.getY()-1,p.onGround(),p.isShiftKeyDown()));
        if(step==null)return false;
        var look=new Vec3(mark.getX()+.5+x*.68,mark.getY()+2.91,mark.getZ()-.931);
        if(p.level().clip(new ClipContext(p.getEyePosition(),look,ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,p)).getType()!=HitResult.Type.MISS)return false;
        if(step.next()!=part){
            save(p,part,step.next());
            String words=switch(step.next()){
                case MOON->"Noll   ·   Plenty of room. Mind your head.";
                case CROSS->"June   ·   Now I can see the bank!";
                case FINALE->"Ily   ·   Listen. Those are his feet on the boards.";
                case HAT->"Ida   ·   He's taken his hat off to you.";
                default->"Ida   ·   I've never seen him do that on dry land.";
            };
            say(p,words);
            say(p,step.next().hint());
            return false;
        }
        if(step.start()==t || (t-step.start())%63==0){
            p.sendOverlayMessage(Component.literal(switch(part){
                case BOW->"Bow   ·   Hold crouch";
                case MOON->"Catch the moon   ·   Jump";
                case CROSS->"Keep facing the boat   ·   Walk right";
                default->"Bow to return the hat   ·   Jump to dance";
            }).withColor(0xffd986));
            if(step.start()==t)FerryKnot.hear(p,SoundEvents.NOTE_BLOCK_BELL.value(),.34F,.73F);
        }
        p.setAttached(Data.STEP,new Rehearsal(h,step));
        return true;
    }
    public static boolean lit(Player p){
        var paper=p.getOffhandItem();
        return p.isAlive() && !p.isSpectator() && !p.isSleeping() && paper.is(Items.PAPER)
            && ItemStack.isSameItemSameComponents(paper,new ItemStack(Items.PAPER))
            && role(p).earned() && p.level().getMaxLocalRawBrightness(p.blockPosition())<=9;
    }
    private static void shine(ServerPlayer p){
        var old=p.getEffect(MobEffects.NIGHT_VISION);
        if(old==null || old.isAmbient() && !old.isVisible() && !old.showIcon() &&
                old.getAmplifier()==0 && !old.isInfiniteDuration() && old.getDuration()<=250)
            p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,320,0,true,false,false));
    }
    static LiteralArgumentBuilder<CommandSourceStack> command(){
        return literal("shadow").executes(c->{
            var p=c.getSource().getPlayerOrException();
            var part=role(p);
            say(p,"The Fifth Shadow   ·   "+part.hint());
            if(!part.earned()){
                var h=WingForge.city(p);
                if(h!=null)say(p,"Silk River   ·   "+h.offset(WEST+part.screen()*PITCH,1,Z).toShortString()
                    +(part.stage()?"   ·   Hand empty, face north.":""));
            }
            return 1;
        });
    }
}
