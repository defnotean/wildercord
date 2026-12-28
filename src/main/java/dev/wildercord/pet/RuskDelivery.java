package dev.wildercord.pet;

import dev.wildercord.aura.world.SectCast;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.world.sites.oathhold.RopeDogs;
import java.util.Comparator;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

/** A promise, never a second copy of the loaf. The running dog reserves
 * no inventory and no pupil. Keep holding this exact stack until contact. */
public final class RuskDelivery {
    static final int REACH=15, LIMIT=220, GIVE=9;
    final UUID target;
    private final InteractionHand hand;
    private final ItemStack loaf;
    private final Handoff pause;

    static final class Handoff {
        private final long start;
        private int close;
        Handoff(long start){this.start=start;}
        boolean live(long now){return now>=start && now-start<LIMIT;}
        boolean ready(){return close>=GIVE;}
        boolean watch(boolean near){
            close=near?close+1:0;
            return ready();
        }
    }

    private RuskDelivery(SectMember pupil,InteractionHand hand,ItemStack stack,long now){
        target=pupil.getUUID();
        this.hand=hand;
        loaf=stack;
        pause=new Handoff(now);
    }
    static boolean plain(ItemStack stack){
        return stack.is(Items.BREAD) && ItemStack.isSameItemSameComponents(stack,new ItemStack(Items.BREAD));
    }
    static boolean same(ItemStack promised,ItemStack held){
        return promised==held && plain(held);
    }
    private static boolean available(ServerPlayer p,SectMember m){
        return !m.isInvisibleTo(p) && m.distanceToSqr(p)<=REACH*REACH && m.wantsBread(p);
    }
    static @Nullable RuskDelivery offer(RuskHound dog,ServerPlayer p,InteractionHand hand){
        if(!RopeDogs.book(p).earned()){
            RuskBell.tell(p,"Show him the run first. Ask for a lesson at First Bell House in Oathhold. /adventurer dogs");
            return null;
        }
        var held=p.getItemInHand(hand);
        if(!plain(held)){
            RuskBell.tell(p,"Save that loaf. He knows how to carry plain bread.");
            return null;
        }
        var group=p.level().getEntitiesOfClass(SectMember.class,p.getBoundingBox().inflate(REACH,5,REACH),
            m->available(p,m) && m.distanceToSqr(dog)<=REACH*REACH);
        group.sort(Comparator.comparingDouble(dog::distanceToSqr));
        for(var m:group){
            if(!contact(dog,m)){
                var path=dog.getNavigation().createPath(m,1);
                if(path==null || !path.canReach())continue;
            }
            RuskBell.tell(p,"Rusk is taking lunch to "+m.getName().getString()+". Keep the bread in hand. Ring to call him back.");
            return new RuskDelivery(m,hand,held,p.level().getGameTime());
        }
        RuskBell.tell(p,"No one to feed here. Try within fifteen blocks of a hungry school friend who's free to eat.");
        return null;
    }
    // Spend only the remaining room between the outstretched wrists
    // and the muzzle. Apply a fraction of existing horizontal motion,
    // never a snap or a step backwards into unknown terrain.
    static double glide(double range,double speed){
        return speed<1e-6?0:Math.clamp((range-1.518)*.613/speed,0,.844);
    }
    static boolean contact(RuskHound dog,SectMember m){
        return dog.distanceToSqr(m)<=1.69*1.69 && Math.abs(dog.getY()-m.getY())<1.21 && dog.hasLineOfSight(m);
    }
    @Nullable SectMember find(ServerPlayer p){
        return pause.live(p.level().getGameTime()) && !p.isUsingItem() && !p.isUnderWater() && same(loaf,p.getItemInHand(hand)) &&
            p.level().getEntity(target) instanceof SectMember m && available(p,m)?m:null;
    }
    boolean approach(boolean near){return pause.watch(near);}
    boolean deliver(RuskHound dog,SectMember m,ServerPlayer p){
        if(!pause.ready() || !dog.belongsTo(p) || !RopeDogs.book(p).earned() || m!=find(p) ||
                !contact(dog,m) || !m.fromRusk(p,dog))return false;
        if(!p.isCreative())loaf.shrink(1);
        RopeDogs.supper(p);
        return true;
    }

    public static String answer(SectCast pupil,boolean first){
        if(!first)return "You remember who likes the heel, don't you?";
        return switch(pupil){
            case NOVICE->"I was saving you a seat. Right here.";
            case COPYIST->"Four little dents. That's his signature.";
            case ORCHARD->"Sit under the pear tree with me?";
            case SPRINTER->"He beat me here. I demand a rematch.";
            case VOTARY->"I'll put down a bowl of water for you.";
            case RUNNER->"Why don't we do the next run together?";
            case SLEEPER->"A warm loaf and a warm foot. Perfect.";
            case DANCER->"Look at that tail keeping time.";
            case HERBALIST->"Smells of thyme. Or is that your ears?";
            case WANDERER->"My old dog used to carry my shoes.";
            case ANGLER->"I owe you the first fish tomorrow.";
            case READER->"You've got a whole chapter to yourself now.";
            case INTERMEDIATE->"I nearly missed lunch again. Thank you.";
            case INNER->"He waited for me to open my hand.";
            case RINGER->"He heard the supper bell a mile off!";
            case SENTINEL->"The first visitor to pass without a word.";
            case INSTRUCTOR->"Beautiful footwork. Whose pupil is he?";
            case ELDER->"I can manage the crust. Stay a moment.";
            case ARCHIVIST->"One loaf received, by paw, still warm.";
            case SWEEPER->"He even takes care of the crumbs.";
            case GARDENER->"He knew where to find me in the rain.";
        };
    }
}
