package dev.wildercord.world.sites.oathhold;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.wildercord.Wildercord;
import dev.wildercord.compat.McEntities;
import dev.wildercord.cooking.Fold;
import dev.wildercord.cooking.Pleats;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.EightLadles.*;
import static dev.wildercord.world.sites.oathhold.FoldBook.*;
import static net.minecraft.commands.Commands.literal;

/** The customer's side of the actual steamer counter. The book belongs
 * to the visitor. Two friends can make different dishes side by side. */
public final class TouchKitchen {
    private TouchKitchen(){}
    private static final class Data {
        static final AttachmentType<FoldBook> ORDER=AttachmentRegistry.create(Wildercord.id("eight_ladles"),
            b->b.persistent(SAVE).copyOnDeath().syncWith(WIRE,AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    static void init(){Data.init();}
    public static FoldBook order(Player p){return p==null?BLANK:p.getAttachedOrElse(Data.ORDER,BLANK);}
    static ItemStack plain(ServerPlayer p,Item item){
        var sample=new ItemStack(item);
        for(int i=0;i<36;i++){
            var stack=p.getInventory().getItem(i);
            if(!stack.isEmpty() && ItemStack.isSameItemSameComponents(stack,sample))return stack;
        }
        return ItemStack.EMPTY;
    }
    static void save(ServerPlayer p,FoldBook old,FoldBook n){
        if(n.equals(old))return;
        p.setAttached(Data.ORDER,n);
        int xp=n.gain(old);
        if(xp>0){
            p.giveExperiencePoints(xp);
            say(p,"Eight Ladles   ·   "+Integer.bitCount(n.served())+" of 3 tasted   ·   +"+xp+" XP");
        }
    }
    private static String name(int id){return Teahouse.get(id).name();}
    static String instructions(FoldBook b,long now){
        if(b.choice()==0){
            if(b.served()==7 && b.mark()==0)return "Show June all three folds. Choose your mark.";
            if(b.known()==0)return "Ask Tilda, Fen or Hal for a fold. Their first batch is on the house.";
            return "Ask June to set out a wrapper or learn another fold.";
        }
        if(b.readyAt()>0){
            if(b.done(now))return "Ready! Take "+b.portions()+" from the low basket on your left.";
            return "Steaming   ·   "+((b.readyAt()-now+19)/20)+" s   ·   Open the low basket on the left.";
        }
        if(b.basket())return "Use the high basket on the right to steam them.";
        var f=b.dish();
        return f.title+"   ·   Press "+f.direction(b.presses())+"   ·   "+(1+b.presses())+" / "+f.length()+
            (b.needsFood()?"   ·   Costs 1 wheat and 1 "+f.material:"   ·   Empty hand");
    }
    static boolean counter(BlockState state){
        return state.is(PIN) || state.is(Blocks.SPRUCE_PLANKS) || state.is(Blocks.OCHRE_FROGLIGHT);
    }
    static boolean inKitchen(ServerPlayer p,OathholdCitizen a,Teahouse f){
        if(a==null || !a.isAlive() || a.atSteamer()!=f || a.level()!=p.level() ||
            !SeventhPane.valid(p) || p.distanceToSqr(a)>36 || !p.hasLineOfSight(a))return false;
        var h=WingForge.city(p);
        var q=f.post();
        return h!=null && a.workplace().equals(h.offset(q.lx(),q.ly(),q.lz()));
    }
    static InteractionResult touch(ServerPlayer p,BlockPos pos){
        var b=order(p);
        if(b.choice()==0 || !p.getMainHandItem().isEmpty() || !SeventhPane.valid(p)
            || !pos.closerToCenterThan(p.position(),5))return InteractionResult.PASS;
        var h=WingForge.city(p);
        if(h==null)return InteractionResult.PASS;
        int x=pos.getX()-h.getX();
        if(x<507 || x>511 || !pos.equals(h.offset(x,2,BAR)))return InteractionResult.PASS;
        var world=p.level();
        var eye=p.getEyePosition();
        var hit=world.clip(new ClipContext(eye,net.minecraft.world.phys.Vec3.atCenterOf(pos).add(0,.479,0),
            ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,p));
        if(hit.getType()!=HitResult.Type.BLOCK || !hit.getBlockPos().equals(pos) || eye.y<pos.getY()+1 ||
            eye.z<=pos.getZ()+1 || !world.getBlockState(pos).is(KITCHEN.at(x,2,BAR).getBlock()) ||
            !world.getBlockState(h.offset(509,2,BAR)).is(PIN) ||
            !world.getBlockState(h.offset(506,5,-34)).is(Blocks.WOOL.cyan()))return InteractionResult.PASS;
        var f=b.dish();
        long now=world.getGameTime();
        var wheat=b.needsFood()?plain(p,Items.WHEAT):ItemStack.EMPTY;
        var meal=b.needsFood()?plain(p,f.filling()):ItemStack.EMPTY;
        boolean stocked=!wheat.isEmpty() && !meal.isEmpty();
        var after=b.press(x,now,stocked);
        if(after==b){
            boolean shortOfFood=b.needsFood() && !stocked && x==b.next();
            p.sendOverlayMessage(Component.literal(shortOfFood?
                "Bring 1 wheat and 1 "+f.material+" in your pack. Named items stay yours.":instructions(b,now)));
            return InteractionResult.SUCCESS;
        }
        if(b.needsFood()){
            wheat.shrink(1);meal.shrink(1);
        }
        save(p,b,after);
        if(after.choice()==0){
            McEntities.placeItemBackInInventory(p,new ItemStack(Pleats.ALL.get(f),b.portions()));
            say(p,f.title+"   ·   "+b.portions()+" packed. "+
                (after.sent(f)?"Mind the steam.":"Keep one for "+name(f.guest)+". Talk to them with an empty hand."));
        }else p.sendOverlayMessage(Component.literal(instructions(after,now)));
        FerryKnot.hear(p,SoundEvents.NOTE_BLOCK_BELL.value(),.41F,
            after.choice()==0?1.632F:after.readyAt()>0?.61F:.72F+(x-508)*.109F+after.presses()*.093F);
        return InteractionResult.SUCCESS;
    }
    static LiteralArgumentBuilder<CommandSourceStack> command(){
        return literal("folds").executes(c->{
            var p=c.getSource().getPlayerOrException();
            var b=order(p);
            var h=WingForge.city(p);
            say(p,"Eight Ladles   ·   "+(b.mark()==0?"A fold you can read":b.mark()==1?"Twin seams":"Three dimples")+
                (h==null?"":"   ·   "+h.offset(509,2,BAR).toShortString()));
            say(p,instructions(b,p.level().getGameTime()));
            for(var f:Fold.ALL){
                int who=!b.knows(f)?f.teacher:b.made(f) && !b.sent(f)?f.guest:1;
                var q=Teahouse.get(who).post();
                String step=b.sent(f)?"Served to "+name(f.guest):!b.knows(f)?"Learn from "+name(who):
                    b.made(f)?"Bring one to "+name(who):"Shape one for "+name(f.guest)+" at June's counter.";
                say(p,f.title+"   ·   "+step+(b.sent(f) || h==null?"":"   "+h.offset(q.lx(),q.ly(),q.lz()).toShortString()));
            }
            return 1;
        });
    }
}
