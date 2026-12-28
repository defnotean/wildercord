package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import dev.wildercord.compat.McEntities;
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
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.ButtonFolk.*;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The red coat still has an empty buttonhole. A second bargain
 * between the tiler and the tailor puts the next button to work. */
public final class LentButton {
    private LentButton(){}
    public static final int X=-180,Z=8;
    public static final int SPAN=52,FLIGHT=43,APPLES=7;
    public static final int COAT_GIFT=1,HAT_GIFT=2;

    public record Book(long heard,long answered,int best,int gift){
        static final Book EMPTY=new Book(0,0,0,0);
        static final Codec<Book> CODEC=RecordCodecBuilder.create(i->i.group(
            Codec.LONG.fieldOf("heard").forGetter(Book::heard),
            Codec.LONG.fieldOf("answered").forGetter(Book::answered),
            Codec.intRange(0,APPLES).fieldOf("best").forGetter(Book::best),
            Codec.intRange(0,2).fieldOf("gift").forGetter(Book::gift)
        ).apply(i,Book::new));
        private static long mask(int id){return 1L<<(id-1);}
        public boolean met(int id){return get(id)!=null && (heard&mask(id))!=0;}
        public boolean replied(int id){return get(id)!=null && (answered&mask(id))!=0;}
        Book meet(ButtonFolk a){
            return met(a.id())?this:new Book(heard|mask(a.id()),answered,best,gift);
        }
        Book answer(ButtonFolk a){
            if(!met(a.id()) || !met(a.partner().id()) || replied(a.id()))return this;
            return new Book(heard,answered|mask(a.id()),best,gift);
        }
        public int pairs(){return Long.bitCount(answered&(answered>>>1)&0x5555555555555555L);}
        public int lenders(){return Long.bitCount(answered&(answered>>>1)&0x15555L);}
        public boolean full(){return best>=5 || lenders()>=3;}
        Book catchCount(int count){
            return count<=best || count>APPLES?this:new Book(heard,answered,count,gift);
        }
        boolean knows(){return met(PRESS)&&met(HAT)&&met(COAT);}
        boolean ready(){return knows() && full();}
        Book settle(ButtonFolk a,int side){
            if(!ready() || side<1 || side>2)return this;
            boolean offer=gift==0?a.id()==HOST:a.id()==(side==COAT_GIFT?COAT:HAT);
            return !offer || side==gift?this:new Book(heard,answered,best,side);
        }
    }

    /** One launch and one catch window per fruit. Every possible
     * sequence visits both ends twice, then comes back to the centre. */
    public record Toss(BlockPos heart,long start,int seed,int hits){
        public int age(long now){return (int)clamp(now-start,-1000L,1000L);}
        public int score(){return Integer.bitCount(hits);}
        public int lane(int i){
            int a=floorMod(seed,3),b=floorMod(seed/3,2)==0?1:-1;
            int j=switch(i){
                case 0->a;
                case 1->a+b;
                case 2->a-b;
                case 3->a;
                case 4->a-b;
                case 5->a+b;
                default->1;
            };
            return 3*(floorMod(j,3)-1);
        }
        public Vec3 basket(int i){return Vec3.atBottomCenterOf(heart.above()).add(lane(i),0,0);}
        public boolean caught(int i){return (hits&1<<i)!=0;}
        Toss catchAt(long now,Vec3 pos){
            int t=age(now),i=t/SPAN;
            if(t<0 || i>=APPLES || t%SPAN<FLIGHT-3 || t%SPAN>FLIGHT+4 || caught(i))return this;
            var at=basket(i);
            if(abs(pos.y-at.y)>.3 || abs(pos.x-at.x)>1.27 || abs(pos.z-at.z)>1.87)return this;
            return new Toss(heart,start,seed,hits|1<<i);
        }
    }
    private static final class Data {
        static final AttachmentType<Book> BOOK=AttachmentRegistry.create(Wildercord.id("button_book"),
            b->b.persistent(Book.CODEC).copyOnDeath().syncWith(StreamCodec.composite(
                ByteBufCodecs.VAR_LONG,Book::heard,ByteBufCodecs.VAR_LONG,Book::answered,
                ByteBufCodecs.VAR_INT,Book::best,ByteBufCodecs.VAR_INT,Book::gift,Book::new),AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Toss> TOSS=AttachmentRegistry.create(Wildercord.id("press_game"),
            b->b.syncWith(StreamCodec.composite(BlockPos.STREAM_CODEC,Toss::heart,ByteBufCodecs.VAR_LONG,Toss::start,
                ByteBufCodecs.VAR_INT,Toss::seed,ByteBufCodecs.VAR_INT,Toss::hits,Toss::new),AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    static void init(){
        Data.init();
        FruitFly.init();
        EighthTurn.init();
        ServerTickEvents.END_SERVER_TICK.register(s->{
            for(var p:s.getPlayerList().getPlayers()){
                var turn=toss(p);
                if(turn!=null)play(p,turn);
            }
        });
    }
    public static Book book(Player p){return p.getAttachedOrElse(Data.BOOK,Book.EMPTY);}
    public static Toss toss(Player p){return p.getAttached(Data.TOSS);}
    static Book talk(ServerPlayer p,OathholdCitizen c,int route){
        var f=c.buttonMaker();
        var before=book(p);
        if(f==null || !SeventhPane.valid(p) || !c.willing(p) || p.distanceToSqr(c)>49)return before;
        var at=OathholdLaw.chart(p.level(),c.workplace()).orElse(null);
        if(at==null || !c.workplace().equals(new BlockPos(at.originX()+f.post().lx(),at.baseY()+1,at.originZ()+f.post().lz())))return before;
        var after=before.meet(f);
        if(route==1)after=after.answer(f);
        if(route==5 || route==6)after=after.settle(f,route-4);
        if(before.equals(after))return before;
        p.setAttached(Data.BOOK,after);
        if(after.pairs()>before.pairs()){
            p.giveExperiencePoints(12);
            McEntities.placeItemBackInInventory(p,new ItemStack(Items.APPLE));
            p.sendSystemMessage(Component.literal("Word passed both ways   ·   "+after.pairs()+" of 28   ·   12 XP and an apple")
                .withStyle(ChatFormatting.GOLD));
        }
        if(before.gift==0 && after.gift!=0){
            p.giveExperiencePoints(180);
            McEntities.placeItemBackInInventory(p,new ItemStack(Items.OAK_BUTTON));
            McEntities.placeItemBackInInventory(p,new ItemStack(Items.APPLE,6));
            p.sendSystemMessage(Component.literal("The Sixth Button   ·   180 XP   ·   "+use(after.gift)).withStyle(ChatFormatting.GOLD));
        }
        return after;
    }
    static String use(int gift){
        return "Oak button in your off hand. Crouch and use an apple. Aim at a hurt pet, a school friend or a crouching traveller. "+
            (gift==COAT_GIFT?"Red coat heals 3 hearts within 9 blocks.":"Blue hat heals 2 hearts within 18 blocks.");
    }

    private static boolean onFoot(ServerPlayer p){
        return SeventhPane.valid(p) && !p.getAbilities().flying && !p.isFallFlying() && !p.isPassenger() && !p.isSleeping();
    }
    private static boolean press(ServerPlayer p,BlockPos heart){
        var l=p.level();
        var vat=heart.offset(0,1,5);
        return l.hasChunkAt(heart) && l.hasChunkAt(vat) && l.getBlockState(heart).is(CHISELED_COPPER.waxed().weathered()) &&
            l.getBlockState(vat).is(CAULDRON) && l.getBlockState(vat.south().above(3)).is(CHISELED_COPPER.waxed().unaffected());
    }
    static InteractionResult touch(ServerPlayer p,BlockPos at){
        if(!p.getMainHandItem().isEmpty() || !at.closerToCenterThan(p.position(),4.37))return InteractionResult.PASS;
        var city=OathholdLaw.chart(p.level(),at).orElse(null);
        if(city==null || at.getX()!=city.originX()+X || at.getZ()!=city.originZ()+Z || at.getY()!=city.baseY())return InteractionResult.PASS;
        if(!onFoot(p) || !press(p,at))return InteractionResult.FAIL;
        if(toss(p)!=null)return InteractionResult.SUCCESS;
        p.setAttached(Data.TOSS,new Toss(at.immutable(),p.level().getGameTime()+28,p.getRandom().nextInt(6),0));
        p.sendOverlayMessage(Component.literal("Five of seven   ·   Stand in each falling apple's shadow"));
        return InteractionResult.SUCCESS;
    }
    private static void play(ServerPlayer p,Toss a){
        var l=p.level();
        long now=l.getGameTime();
        int tick=a.age(now);
        if(!onFoot(p) || !a.heart.closerToCenterThan(p.position(),8.14) || tick< -30 || !press(p,a.heart)){
            p.removeAttached(Data.TOSS);
            p.sendOverlayMessage(Component.literal("Back to the press whenever you're ready."));
            return;
        }
        if(tick<0)return;
        if(tick>=SPAN*APPLES){
            p.removeAttached(Data.TOSS);
            var before=book(p);
            var after=before.catchCount(a.score());
            if(after!=before)p.setAttached(Data.BOOK,after);
            int xp=(after.best>=5 && before.best<5?80:0)+(after.best==7 && before.best<7?70:0);
            if(xp>0){
                p.giveExperiencePoints(xp);
                McEntities.placeItemBackInInventory(p,new ItemStack(Items.APPLE,a.score()));
            }
            say(p,a.score()+" of 7   ·   Best "+after.best+(xp>0?"   ·   "+xp+" XP":"")+
                (after.full()?"   ·   Talk to Rill Tupp":"   ·   Try again or take messages for three pairs here"));
            return;
        }
        int i=tick/SPAN,s=tick%SPAN;
        var next=a.catchAt(now,p.position());
        if(next!=a){
            p.setAttached(Data.TOSS,next);
            l.playSound(null,p,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,.8F,.771F+.115F*next.score());
            say(p,"Caught   ·   "+next.score()+" of 7");
        }else if(s==FLIGHT+5 && !a.caught(i)){
            l.playSound(null,p,SoundEvents.WOOD_HIT,SoundSource.PLAYERS,.551F,.65F);
            say(p,"Bruised   ·   "+a.score()+" of 7");
        }else if(s==2){
            String side=a.lane(i)==0?"Middle":a.lane(i)<0?"West":"East";
            say(p,(i+1)+"   ·   "+side+"   ·   "+a.score()+" caught");
        }
    }
    private static void say(ServerPlayer p,String text){p.sendOverlayMessage(Component.literal(text));}
}
