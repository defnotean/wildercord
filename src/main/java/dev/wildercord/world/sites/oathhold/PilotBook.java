package dev.wildercord.world.sites.oathhold;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.compat.McEntities;
import dev.wildercord.lore.Postbag;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.SeventhPane.valid;
import static java.lang.Math.*;
import static net.minecraft.commands.Commands.literal;

/** Each locker opens the owner's actual Ender Chest. Only a successful
 * opening in the field spends a call. No inventory copy or item escrow. */
public final class PilotBook {
    private PilotBook(){}
    private record Search(Manifest ship,SiteSearch course){}
    private record Mark(Manifest ship,BlockPos at){}
    private static final class Data {
        static final AttachmentType<Integer> NOTES=AttachmentRegistry.create(Wildercord.id("harbour_manifest"),
            b->b.persistent(Codec.intRange(0,32767)).copyOnDeath()
                .syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Long> DROP=AttachmentRegistry.create(Wildercord.id("lighten_ship"),
            b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Long> TAB=AttachmentRegistry.create(Wildercord.id("pilots_tab"),
            b->b.persistent(Codec.LONG).copyOnDeath());
        static final AttachmentType<BlockPos> PORT=AttachmentRegistry.create(Wildercord.id("last_wharf"),
            b->b.persistent(BlockPos.CODEC).copyOnDeath());
        static final AttachmentType<Long> REST=AttachmentRegistry.create(Wildercord.id("pilots_rest"),
            b->b.persistent(Codec.LONG).copyOnDeath());
        static final AttachmentType<Search> LOOK=AttachmentRegistry.create(Wildercord.id("pilot_survey"),b->{});
        static final AttachmentType<Mark> PIN=AttachmentRegistry.create(Wildercord.id("pilot_mark"),b->{});
        static void init(){}
    }
    static void init(){
        Data.init();
        SecondWick.init();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            var players=server.getPlayerList().getPlayers();
            boolean worked=false;
            for(int i=0;i<players.size();i++){
                var p=players.get(floorMod(i+server.getTickCount(),players.size()));
                if(!worked && p.getAttached(Data.LOOK)!=null){
                    step(p,p.getAttached(Data.LOOK));
                    worked=true;
                }
                if((server.getTickCount()+p.getId())%20==0)point(p);
            }
        });
    }
    public static int notes(Player p){return p.getAttachedOrElse(Data.NOTES,0);}
    public static int complete(int n){return Integer.bitCount(n>>>8&127);}
    public static int loaded(int n){return Integer.bitCount(n&127);}
    public static long last(Player p){return p.getAttachedOrElse(Data.DROP,-1L);}
    public static double passed(Manifest a,long code,double now){
        return code<0 || (code&7)!=a.ordinal()?Double.POSITIVE_INFINITY:now-(code>>3);
    }
    public static BlockPos mark(ServerPlayer p){var m=p.getAttached(Data.PIN);return m==null?null:m.at;}
    public static boolean looking(ServerPlayer p){return p.getAttached(Data.LOOK)!=null;}
    public static int turns(int n,long tab,long day){
        int earned=complete(n);
        if(earned==7)return Integer.MAX_VALUE;
        return max(0,earned-(tab>>3==day?(int)(tab&7):0));
    }
    static long debit(long tab,long day){
        return day<<3 | (tab>>3==day?(tab&7)+1:1);
    }
    public static int left(ServerPlayer p){
        return turns(notes(p),p.getAttachedOrElse(Data.TAB,0L),TournamentPrizes.day(p));
    }
    private static String credit(int left){
        return left==Integer.MAX_VALUE?"Unlimited locker calls":left==0?"Next call at dawn":
            left==1?"One locker call left":left+" locker calls left";
    }
    static int locker(ServerPlayer p,boolean ashore){
        int n=notes(p);
        if(complete(n)==0){say(p,"Settle a voyage on the east piers to earn your first locker key.");return 0;}
        if(!valid(p) || p.isSleeping() || p.containerMenu!=p.inventoryMenu){
            say(p,"Call the locker from the Overworld with both hands free of other work.");return 0;
        }
        int strike=max(p.getLastHurtMobTimestamp(),p.getLastHurtByMobTimestamp());
        if(p.hurtTime>0 || strike>0 && p.tickCount-strike<180 || p.isOnFire() || p.isFallFlying()){
            say(p,"Find your feet and take a moment away from the fighting.");return 0;
        }
        int left=left(p);
        if(!ashore && left<=0){
            say(p,"Ask again at dawn, or use any winch you've settled for free.");return 0;
        }
        var inv=p.getEnderChestInventory();
        var menu=new SimpleMenuProvider((id,inventory,visitor)->ChestMenu.threeRows(id,inventory,inv),
            Component.literal("Pilot's locker   ·   Ender Chest"));
        if(p.openMenu(menu).isEmpty())return 0;
        if(!ashore && complete(n)<7)
            p.setAttached(Data.TAB,debit(p.getAttachedOrElse(Data.TAB,0L),TournamentPrizes.day(p)));
        p.level().playSound(null,p.blockPosition(),SoundEvents.ENDER_CHEST_OPEN,SoundSource.PLAYERS,.68F,.83F);
        return 1;
    }
    static int next(int n,Manifest ship,long proof,long t,long wake){
        if(ship.paid(n))return n;
        if(!ship.sent(n))return ship.onTime(t)?n|ship.flag():n;
        return passed(ship,wake,t)>=38 && ship.proof.earned(proof)?n|ship.flag()<<8:n;
    }
    public record Fee(net.minecraft.world.item.Item item,int count){
        ItemStack stack(){return new ItemStack(item,count);}
    }
    public static Fee fee(Manifest a){
        return switch(a){
            case CROWN->new Fee(Items.GOLDEN_APPLE,5);
            case KITE->new Fee(Items.ECHO_SHARD,8);
            case SCHOOL->new Fee(Items.SHULKER_SHELL,2);
            case SALT->new Fee(Items.TOTEM_OF_UNDYING,1);
            case HART->new Fee(Items.DIAMOND,6);
            case BELLHOUSE->new Fee(Items.ENCHANTED_GOLDEN_APPLE,1);
            case TENDER->new Fee(Items.HEART_OF_THE_SEA,1);
        };
    }
    static InteractionResult winch(ServerPlayer p,BlockPos pos){
        if(!p.getMainHandItem().isEmpty() || p.level().dimension()!=Level.OVERWORLD ||
            !pos.closerToCenterThan(p.position(),6))return InteractionResult.PASS;
        var h=WingForge.city(p);
        if(h==null)return InteractionResult.PASS;
        var q=pos.subtract(h);
        for(var ship:Manifest.ALL)if(q.equals(ship.key())){
            if(!valid(p) || !p.level().getBlockState(pos.below()).is(Blocks.GOLD_BLOCK) ||
                !p.level().getBlockState(pos.offset(0,6,-ship.side)).is(Blocks.OCHRE_FROGLIGHT))
                return InteractionResult.FAIL;
            int old=notes(p);
            if(ship.paid(old)){locker(p,true);return InteractionResult.SUCCESS_SERVER;}
            long t=p.level().getGameTime();
            int n=next(old,ship,Postbag.record(p),t,last(p));
            if(old==n){
                if(!ship.sent(n))say(p,"Watch the boat cross under the load. Tap the green winch when its light turns gold.");
                else if(passed(ship,last(p),t)<38)say(p,"Give the boat time to clear the hook.");
                else directions(p,ship);
                return InteractionResult.SUCCESS_SERVER;
            }
            p.setAttached(Data.NOTES,n);
            p.setAttached(Data.PORT,h);
            if(!ship.paid(n)){
                p.setAttached(Data.DROP,t<<3|ship.ordinal());
                p.giveExperiencePoints(35);
                p.level().playSound(null,p.blockPosition(),SoundEvents.ANVIL_USE,SoundSource.BLOCKS,.44F,1.38F);
                say(p,ship.ship+"   ·   "+ship.bound);
                directions(p,ship);
            }else{
                var stack=fee(ship).stack();
                say(p,ship.after);
                say(p,stack.getCount()+" × "+stack.getHoverName().getString()+"   ·   "+credit(left(p))+
                    ". Use /adventurer cargo locker in the field. Free here.");
                McEntities.placeItemBackInInventory(p,stack);
                p.giveExperiencePoints(complete(n)==7?420:140);
                p.level().playSound(null,p.blockPosition(),SoundEvents.PLAYER_LEVELUP,SoundSource.PLAYERS,.71F,.82F);
                p.level().sendParticles(ParticleTypes.END_ROD,pos.getX()+.5,pos.getY()+1.258,pos.getZ()+.5,19,.297,.211,.27,.167);
                var pin=p.getAttached(Data.PIN);
                if(pin!=null && pin.ship==ship)p.removeAttached(Data.PIN);
            }
            return InteractionResult.SUCCESS_SERVER;
        }
        return InteractionResult.PASS;
    }

    static int directions(ServerPlayer p,Manifest ship){
        int n=notes(p);
        if(ship.sent(n) && !ship.paid(n) && !ship.proof.earned(Postbag.record(p))){
            say(p,"Ask the pilot for a course to "+ship.boss+" with /adventurer cargo "+ship.slug()+".");
            return 1;
        }
        var h=WingForge.city(p);
        if(h==null)h=p.getAttached(Data.PORT);
        if(h==null){say(p,"Start on the three east piers of Oathhold.");return 0;}
        var key=h.offset(ship.key());
        String tip=ship.paid(n)?"Open your locker here for free.":
            ship.sent(n)?"Touch the green winch again to collect your pay.":"Press the green tile at the gold flash with an empty hand.";
        say(p,ship.ship+"   ·   "+ship.water()+" pier, "+key.toShortString()+"   ·   "+tip);
        return 1;
    }
    private static int chart(ServerPlayer p,Manifest ship){
        if(!valid(p))return 0;
        if(!ship.sent(notes(p)))return directions(p,ship);
        if(looking(p)){say(p,"A pilot is still sounding the channel. Use /adventurer cargo clear to stop.");return 0;}
        var m=p.getAttached(Data.PIN);
        if(m!=null && m.ship==ship){
            say(p,ship.boss+"   ·   "+m.at.getX()+", "+m.at.getZ()+". Use /adventurer cargo clear to fold the chart.");
            return 1;
        }
        long t=p.level().getGameTime();
        long age=t-p.getAttachedOrElse(Data.REST,-401L);
        if(age>=0 && age<240){say(p,"Give the pilot another "+((259-age)/20)+" seconds.");return 0;}
        var course=SiteSearch.begin(p.level(),p.blockPosition(),ship.lair);
        if(course==null || course.finished()){missing(p,ship);return 0;}
        p.setAttached(Data.REST,t);
        p.setAttached(Data.LOOK,new Search(ship,course));
        p.removeAttached(Data.PIN);
        say(p,"Sounding the way to "+ship.boss+". Use /adventurer cargo clear to fold the chart.");
        return 1;
    }
    private static void missing(ServerPlayer p,Manifest ship){
        say(p,"No confirmed route to "+ship.boss+" from here. Try again farther afield.");
    }
    private static void step(ServerPlayer p,Search a){
        if(!valid(p)){p.removeAttached(Data.LOOK);return;}
        var target=a.course.next(p.level());
        if(target!=null){
            p.removeAttached(Data.LOOK);
            p.setAttached(Data.PIN,new Mark(a.ship,target));
            say(p,a.ship.boss+"   ·   "+target.getX()+", "+target.getZ()+". /adventurer cargo clear folds the chart.");
            point(p);
        }else if(a.course.finished()){
            p.removeAttached(Data.LOOK);
            missing(p,a.ship);
        }else if(p.tickCount%20==0)p.sendOverlayMessage(Component.literal(a.ship.ship+"   ·   Sounding "+a.course.percent()+"%"));
    }
    private static void point(ServerPlayer p){
        var m=p.getAttached(Data.PIN);
        if(m==null || p.level().dimension()!=Level.OVERWORLD || p.isSpectator() || LetterRun.flying(p)
            || GlassHome.travelling(p) || p.isSleeping())return;
        p.sendOverlayMessage(Component.literal(m.ship.boss+"   ·   "+
            OwlFlight.bearing(p.blockPosition(),m.at,"Search the area")));
    }
    private static int fold(ServerPlayer p){
        p.removeAttached(Data.LOOK);p.removeAttached(Data.PIN);
        p.sendOverlayMessage(Component.literal("Chart folded."));
        return 1;
    }
    private static int book(ServerPlayer p){
        int n=notes(p);
        say(p,"East piers   ·   "+loaded(n)+" loaded   ·   "+complete(n)+" paid"+
            (complete(n)>0?"   ·   "+credit(left(p))+"   /adventurer cargo locker":""));
        var h=WingForge.city(p);
        var pos=h==null?null:p.blockPosition().subtract(h);
        Manifest next=null;
        double best=Double.MAX_VALUE;
        for(var a:Manifest.ALL){
            boolean ready=a.proof.earned(Postbag.record(p));
            String state=a.paid(n)?"paid":!a.sent(n)?"load":ready?"collect":"at sea";
            say(p,a.ship+"   ·   "+a.boss+"   ·   "+state+"   /adventurer cargo "+a.slug());
            if(a.paid(n))continue;
            double score=(a.sent(n)?ready?0:2:1)*1e8+(pos==null?a.ordinal():pos.distSqr(a.key()));
            if(score<best){next=a;best=score;}
        }
        if(next!=null)directions(p,next);
        return 1;
    }
    static LiteralArgumentBuilder<CommandSourceStack> command(){
        var b=literal("cargo").executes(c->book(c.getSource().getPlayerOrException()))
            .then(literal("clear").executes(c->fold(c.getSource().getPlayerOrException())))
            .then(literal("locker").executes(c->locker(c.getSource().getPlayerOrException(),false)));
        for(var a:Manifest.ALL)b.then(literal(a.slug()).executes(c->chart(c.getSource().getPlayerOrException(),a)));
        return b;
    }
}
