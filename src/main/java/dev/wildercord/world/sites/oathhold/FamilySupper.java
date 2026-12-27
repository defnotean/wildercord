package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;

import static dev.wildercord.world.sites.oathhold.CrewSeat.*;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static net.minecraft.world.level.block.Blocks.*;

/** A basket is part of a person's save. Picking up a second order
 * never discards finished meals. Everyone can cook at the same hearth,
 * and another visitor can tell a different version of the same story. */
public final class FamilySupper {
    private FamilySupper(){}
    private static final class Data {
        static final AttachmentType<Integer> MEALS=AttachmentRegistry.create(Wildercord.id("long_table"),
            b->b.persistent(Codec.INT).copyOnDeath().syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Long> WELCOME=AttachmentRegistry.create(Wildercord.id("extra_setting"),
            b->b.persistent(Codec.LONG).copyOnDeath());
        static void init(){}
    }
    static void init(){Data.init();BreadRun.init();LittleFleet.init();}
    public static int page(Player p){return p.getAttachedOrElse(Data.MEALS,0);}

    // Six bits each for a finished meal, guest served, second answer
    // and bread. Three for the open order (zero means none), two for
    // the number of ingredients already in the pot.
    public static final int ALL=63;
    private static final int LEDGER=(1<<24)-1;
    private static final String[] PANS={"orange pumpkin","red beet","green leek","gold kettle"};
    private static final String[] ORDER={"012","102","201","021","120","210"};
    public static int served(int ink){return (ink>>>6)&ALL;}
    public static int basket(int ink){return (ink&ALL)&~served(ink);}
    public static int bread(int ink){return (ink>>>18)&ALL;}
    public static boolean second(int ink,int i){return (ink&(1<<(i+12)))!=0;}
    public static int open(int ink){
        int i=((ink>>>24)&7)-1;
        return i<0 || i>=6 || (ink&(1<<i))!=0?-1:i;
    }
    public static int steps(int ink){return open(ink)<0?0:ink>>>27&3;}
    public static int pan(int boat,int step){
        return boat<0 || boat>=6 || step<0 || step>3?-1:step==3?3:ORDER[boat].charAt(step)-'0';
    }
    public static int next(int ink){return pan(open(ink),steps(ink));}
    public static String recipe(int i){
        return PANS[pan(i,0)]+", "+PANS[pan(i,1)]+", "+PANS[pan(i,2)]+", then the gold kettle.";
    }
    static int order(int ink,int i){
        if(i<0 || i>=6 || (ink&1<<i)!=0 || open(ink)>=0)return ink;
        return (ink&LEDGER)|((i+1)<<24);
    }
    static int stir(int ink,int pan){
        int i=open(ink);
        if(i<0 || next(ink)!=pan)return ink;
        if(pan==3)return (ink&LEDGER)|(1<<i);
        return ink+(1<<27);
    }
    static int pack(int ink){return ink|(basket(ink)<<18);}
    static void addLoaves(ServerPlayer p){
        int now=page(p),after=pack(now);
        if(now!=after)p.setAttached(Data.MEALS,after);
    }
    static int give(int ink,int i,boolean second){
        if(i<0 || i>=6 || (basket(ink)&(1<<i))==0)return ink;
        return ink|(1<<(i+6))|(second?1<<(i+12):0);
    }

    private static String ship(int i){return CrewSeat.get(i+1).ship();}
    static String target(int ink){
        int i=open(ink);
        return i<0?"Ask any cook for another order.":ship(i)+"   ·   "+(steps(ink)+1)+"/4   ·   Touch the "+PANS[next(ink)]+".";
    }
    static boolean control(BlockState st){
        return st.is(GOLD_BLOCK) || st.is(CONCRETE.orange()) || st.is(CONCRETE.red()) || st.is(CONCRETE.lime());
    }
    private static BlockPos city(ServerPlayer p,BlockPos pos){
        var here=OathholdLaw.chart(p.level(),pos).orElse(null);
        return here==null?null:new BlockPos(here.originX(),here.baseY(),here.originZ());
    }
    public static BlockPos pot(BlockPos h,int side,int key){
        return h.offset(KITCHEN_X+side*6,1,KITCHEN_Z+(key==3?9:row(key)));
    }
    private static boolean tile(ServerLevel l,BlockPos m,net.minecraft.world.level.block.Block b){
        return l.getChunkSource().hasChunk(m.getX()>>4,m.getZ()>>4) && l.getBlockState(m).is(b);
    }
    static InteractionResult use(ServerPlayer p,BlockPos pos){
        if(!p.getMainHandItem().isEmpty() || !pos.closerToCenterThan(p.position(),5.5) || !SeventhPane.valid(p))
            return InteractionResult.PASS;
        var h=city(p,pos);
        if(h==null)return InteractionResult.PASS;
        if(pos.getX()-h.getX()<=-125 && p.level().getBlockState(pos).is(GOLD_BLOCK)){
            var winding=LittleFleet.wind(p,pos,h);
            if(winding!=InteractionResult.PASS)return winding;
        }
        int s=Integer.signum(pos.getX()-h.getX()-KITCHEN_X),key=-1;
        if(s==0)return InteractionResult.PASS;
        var level=p.level();
        for(int k=0;k<4;k++){
            if(pot(h,s,k).equals(pos) && tile(level,pos,k==3?GOLD_BLOCK:SixKeels.PANS[k]))key=k;
        }
        if(key<0 || !tile(level,h.offset(KITCHEN_X,9,KITCHEN_Z+(key<2?-13:13)),SEA_LANTERN))
            return InteractionResult.PASS;
        int before=page(p),after=stir(before,key);
        if(after!=before){
            p.setAttached(Data.MEALS,after);
            level.sendParticles(key==3?ParticleTypes.HAPPY_VILLAGER:ParticleTypes.CAMPFIRE_COSY_SMOKE,
                pos.getX()+.5,pos.getY()+1.39,pos.getZ()+.5,5,.136,.053,.111,.008);
            level.playSound(null,pos,key==3?SoundEvents.AMETHYST_BLOCK_CHIME:SoundEvents.BUBBLE_COLUMN_BUBBLE_POP,
                SoundSource.PLAYERS,.88F,.767F+.211F*key);
        }
        if(key==3 && after!=before){
            int i=open(before);
            say(p,ship(i)+"   ·   For "+CrewSeat.get(i+7).name()+". "+Integer.bitCount(basket(after))+
                " in the basket. "+((after&ALL)==ALL?"Find Timber by the canal or carry the meals to the Hall.":
                "You can take more orders or go up to the Hall.")+" /adventurer supper boats");
        }else if(open(before)<0){
            say(p,(before&ALL)==ALL?"The Hall of the Oathbound has a place for you. /adventurer supper boats":
                "The Long Table   ·   Ask one of the cooks for an order first.");
        }else{
            p.sendOverlayMessage(Component.literal((after==before?"Keep the pan. ":"")+target(after)));
        }
        return InteractionResult.SUCCESS;
    }
    static boolean atPost(ServerPlayer p,OathholdCitizen person){
        if(!person.willing(p) || !SeventhPane.valid(p) || p.level()!=person.level() ||
            !person.isAlive() || p.distanceToSqr(person)>36 || !p.hasLineOfSight(person))return false;
        var pos=person.workplace();
        var h=city(p,pos);
        var r=person.crewSeat();
        if(h==null || r==null || !pos.closerToCenterThan(person.position(),13))return false;
        var a=r.post();
        if(!h.offset(a.lx(),a.ly(),a.lz()).equals(pos))return false;
        return switch(r.job()){
            case PORTER,COOK -> tile(p.level(),h.offset(KITCHEN_X,9,KITCHEN_Z+(a.lz()<KITCHEN_Z?-13:13)),SEA_LANTERN);
            case GUEST,MATE -> tile(p.level(),h.offset(HALL_X,25,HALL_Z+(a.lz()<HALL_Z?-13:13)),SEA_LANTERN);
            case BAKER -> tile(p.level(),h.offset(OVEN_X-2,6,OVEN_Z),SEA_LANTERN);
            case PUPPETEER -> LittleFleet.intact(p,h,r.boat());
            case QUAY -> true;
        };
    }
    static boolean ate(ServerPlayer p){return p.getAttachedOrElse(Data.WELCOME,Long.MIN_VALUE)>=TournamentPrizes.day(p);}

    static int answer(int ink,CrewSeat r,int n){
        return switch(r.job()){
            case COOK->n==3?order(ink,r.boat()):ink;
            case BAKER->n==4?pack(ink):ink;
            case GUEST->n==5 || n==6?give(ink,r.boat(),n==6):ink;
            default->ink;
        };
    }

    /** Called only after checking the offer token, the conversation's
     * distance and both ends of the physical post. */
    static void reply(ServerPlayer p,OathholdCitizen actor,int n){
        var r=actor.crewSeat();
        if(r.job()==Job.PUPPETEER){
            if(n==12 && ClockworkHouse.ending(page(p),r.boat())!=0)LittleFleet.choose(p,r.boat());
            return;
        }
        int before=page(p),after=answer(before,r,n);
        if(before!=after){
            p.setAttached(Data.MEALS,after);
            if(n==3)say(p,target(after)+"  /adventurer supper boats");
            if(served(before)!=served(after)){
                boolean extra=(bread(after)&1<<r.boat())!=0;
                int xp=36+(extra?12:0)+(served(after)==ALL?120:0);
                p.giveExperiencePoints(xp);
                actor.promiseToast(p);
                say(p,ship(r.boat())+"   ·   "+Integer.bitCount(served(after))+"/6   ·   "+xp+" XP"+
                    (extra?" with bread.":".")+(served(after)==ALL?" Your place is set. Ask a cook or a guest about tomorrow.":""));
            }
        }
        if((n!=7 && n!=8) || served(after)!=ALL || ate(p) ||
            (r.job()!=Job.GUEST && r.job()!=Job.COOK))return;
        p.setAttached(Data.WELCOME,TournamentPrizes.day(p));
        if(n==7){
            p.getFoodData().eat(20,.94F);
            p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,12000,1));
            p.addEffect(new MobEffectInstance(MobEffects.REGENERATION,600,0));
        }else{
            var lunch=new ItemStack(Items.GOLDEN_CARROT,6);
            if(!p.getInventory().add(lunch))p.spawnAtLocation(p.level(),lunch);
        }
        p.level().playSound(null,actor.blockPosition(),SoundEvents.PLAYER_BURP,SoundSource.PLAYERS,.44F,1.192F);
    }

    private static String address(BlockPos h,int x,int y,int z){
        return h==null?"":"  ·  "+h.offset(x,y,z).toShortString();
    }
    static int guide(ServerPlayer p){
        var h=city(p,p.blockPosition());
        int ink=page(p),count=Integer.bitCount(served(ink)),bag=basket(ink);
        say(p,"The Long Table   ·   "+count+"/6 served   ·   "+Integer.bitCount(bag)+" in the basket");
        if(open(ink)>=0){
            int key=next(ink);
            say(p,target(ink)+" Either side of the aisle, empty hand."+(h==null?"":"  ·  "+pot(h,CrewSeat.get(open(ink)+1).side(),key).toShortString()));
        }else if((ink&ALL)!=ALL){
            var r=CrewSeat.get(1+Integer.numberOfTrailingZeros(~ink&ALL));
            say(p,"Outside the Gilded Lantern   ·   Talk to "+r.name()+" or any free cook."+
                address(h,r.post().lx(),1,r.post().lz()));
        }
        if((bag&~bread(ink))!=0)say(p,"Optional   ·   Ask Timber for bread, west of the canal."+address(h,OVEN_X,1,OVEN_Z));
        if(bag!=0){
            var guest=CrewSeat.get(7+Integer.numberOfTrailingZeros(bag));
            say(p,"West stairs to the Hall of the Oathbound   ·   Find "+guest.name()+" in the rose garden."+
                address(h,guest.post().lx(),17,guest.post().lz()));
        }
        if(count==6)say(p,(ate(p)?"At dawn, come back":"A seat at either table")+"   ·   Ask any guest or cook for a hot meal or six golden carrots."+
            address(h,KITCHEN_X,1,KITCHEN_Z));
        BreadRun.trail(p);
        LittleFleet.trail(p);
        return 1;
    }
}
