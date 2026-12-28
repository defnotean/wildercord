package dev.wildercord.world.sites.oathhold;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.wildercord.Wildercord;
import dev.wildercord.compat.McEntities;
import java.util.ArrayList;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

/** A real delivery in the lane and a favour to that block's barrow
 * open its four accounts. Only the short-lived model on the table is
 * public. No block changes, entities, tickets or chest inventory. */
public record PocketMarket(int signed,int lot,long next){
    static final PocketMarket CLOSED=new PocketMarket(0,-1,0);
    static final int SPAN=1200;
    static final Codec<PocketMarket> CODEC=RecordCodecBuilder.create(i->i.group(
        Codec.INT.fieldOf("signed").forGetter(PocketMarket::signed),
        Codec.INT.fieldOf("lot").forGetter(PocketMarket::lot),
        Codec.LONG.fieldOf("ready").forGetter(PocketMarket::next)
    ).apply(i,PocketMarket::new));
    private static final class Data {
        static final AttachmentType<PocketMarket> ACCOUNTS=AttachmentRegistry.create(Wildercord.id("pocket_market"),
            b->b.persistent(CODEC).copyOnDeath().syncWith(ByteBufCodecs.fromCodec(CODEC),AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Stall> SHOW=AttachmentRegistry.create(Wildercord.id("paper_market"),
            b->b.syncWith(StreamCodec.composite(ByteBufCodecs.VAR_LONG,Stall::table,
                ByteBufCodecs.VAR_LONG,Stall::start,ByteBufCodecs.VAR_INT,Stall::design,Stall::new),
                AttachmentSyncPredicate.all()));
        static void init(){}
    }
    static void init(){Data.init();}
    public static PocketMarket read(Player p){return p==null?CLOSED:p.getAttachedOrElse(Data.ACCOUNTS,CLOSED);}
    public record Stall(long table,long start,int design){
        public BlockPos at(){return BlockPos.of(table);}
        public int shop(){return design&15;}
        public int trim(){return design>>4&3;}
        public int colour(){return design>>6&1;}
        public int rank(){return design>>7&3;}
        public int face(){return design>>9&3;}
        public boolean open(long time){return time>=start && time-start<SPAN;}
    }
    public PocketMarket{
        signed&=Integer.MAX_VALUE;
        if(lot<0 || lot>=124 || (signed&1<<(lot/4))==0)lot=-1;
        next=Math.max(0,next);
    }
    public boolean stamped(int block){return block>=0 && block<31 && (signed&1<<block)!=0;}
    public int count(){return Integer.bitCount(signed);}
    public YardHand maker(){return lot<0?null:YardHand.get(2*lot+1);}
    PocketMarket accept(YardHand f,int choice,boolean ready){
        if(!f.maker() || !BarrowBook.delivered(choice) || (!ready && !stamped(f.block())))return this;
        return new PocketMarket(signed|1<<f.block(),f.lot(),next);
    }
    int tally(int road){
        int n=0;
        for(int i=0;i<31;i++)if(stamped(i) && BarrowFolk.get(3*i+1).ward()==road)n++;
        return n;
    }
    int rank(int road){
        int n=tally(road);
        return n==0?0:n==1?1:n<(road==3?4:9)?2:3;
    }
    /** A single supply per person, shared between every reachable
     * table including other players' models. Sleep can't shorten it. */
    public long waitTicks(long now){return Math.clamp(next-now,0L,24000L);}
    PocketMarket served(long now){
        return waitTicks(now)>0?this:new PocketMarket(signed,lot,now+24000);
    }
    YardHand byTrade(int index){
        if(index<0 || index>=16)return null;
        if(lot>=0 && maker().shop()==index)return maker();
        for(var f:YardHand.ALL)if(f.maker() && stamped(f.block()) && f.shop()==index)return f;
        return null;
    }
    static int amount(int shop,int rank){
        return switch(shop){
            case 1,12 -> 1+rank;
            case 3,15 -> 2+rank;
            case 9,10 -> rank;
            default -> 1;
        };
    }
    private static final Frontage.Shop[] TRADES=Frontage.Shop.values();
    static Frontage.Shop sample(int shop){return TRADES[shop];}
    public static ItemStack stock(int shop,int rank){
        return new ItemStack(CounterSample.item(sample(shop)),amount(shop,rank));
    }
    private static String stockName(int shop,int rank){
        var a=stock(shop,rank);
        return (a.getCount()>1?a.getCount()+" × ":"")+a.getHoverName().getString();
    }
    static String sign(ServerPlayer p,OathholdCitizen actor){
        var f=actor.yard();
        if(f==null || !f.maker() || !SeventhPane.valid(p) || actor.level()!=p.level()
            || !actor.isAlive() || !actor.willing(p) || p.distanceToSqr(actor)>36 || !p.hasLineOfSight(actor))
            return "Come over to my bench.";
        var home=OathholdLaw.chart(p.level(),actor.workplace()).orElse(null);
        if(home==null || !ParcelWork.base(actor,f).equals(new BlockPos(home.originX(),home.baseY(),home.originZ()))
                || !actor.workplace().closerToCenterThan(actor.position(),3) || !ParcelWork.bench(actor,f))
            return "Something's missing. The table belongs under the eaves.";
        var before=read(p);
        int choice=BarrowBook.state(BarrowBook.book(p),f.block());
        if(!BarrowBook.delivered(choice))return YardVoice.cart(f,choice);
        var after=before.accept(f,choice,actor.parcel());
        if(after==before)return "I need the sample from next door. Watch "+f.runner().first()+" take the tray through the back gate. Let them both finish their round.";
        p.setAttached(Data.ACCOUNTS,after);
        if(!before.stamped(f.block())){
            int pay=after.count()==31?300:42;
            p.giveExperiencePoints(pay);
            p.level().playSound(null,actor.blockPosition(),SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.NEUTRAL,.7F,1.41F);
            say(p,"The Pocket Market   ·   "+after.count()+"/31 seals   ·   "+pay+" XP   ·   /adventurer market");
        }
        return "Four shops will send you a parcel. I've marked "+stockName(f.shop(),after.rank(f.ward()))+
            ". Crouch and use paper on a clear crafting table. Stay low and touch it with an empty hand.";
    }
    Stall display(BlockPos pos,long now,int face,int recipient){
        var f=maker();
        if(f==null || !BarrowBook.delivered(recipient))return null;
        int design=f.shop() | (f.lot()&3)<<4 | (recipient-1)<<6 | rank(f.ward())<<7 | (face&3)<<9;
        return new Stall(pos.asLong(),now,design);
    }
    public static Stall model(Player owner,long now){
        var s=owner.getAttached(Data.SHOW);
        return s!=null && s.open(now) && owner.isAlive() && owner.level().dimension()==Level.OVERWORLD &&
            s.at().closerToCenterThan(owner.position(),24)?s:null;
    }
    static InteractionResult touch(ServerPlayer p,BlockPos pos){
        if(!p.isShiftKeyDown() || !pos.closerToCenterThan(p.position(),5.5) || !SeventhPane.valid(p))return InteractionResult.PASS;
        var hand=p.getMainHandItem();
        boolean paper=hand.is(Items.PAPER);
        if(!hand.isEmpty() && !paper)return InteractionResult.PASS;
        var w=p.level();
        if(!w.getBlockState(pos).is(Blocks.CRAFTING_TABLE))return InteractionResult.PASS;
        long now=w.getGameTime();
        var book=read(p);
        if(!w.getBlockState(pos.above()).isAir()){
            if(!paper || book.maker()==null)return InteractionResult.PASS;
            say(p,"Clear the space just above the table.");
            return InteractionResult.SUCCESS;
        }
        for(var owner:w.players()){
            var s=model(owner,now);
            if(s==null || !pos.equals(s.at()) || !SeventhPane.valid(owner))continue;
            if(!paper){
                var next=book.served(now);
                if(book!=next){
                    p.setAttached(Data.ACCOUNTS,next);
                    McEntities.placeItemBackInInventory(p,stock(s.shop(),s.rank()));
                    w.playSound(null,pos,SoundEvents.ITEM_PICKUP,SoundSource.PLAYERS,.67F,.83F);
                    say(p,stockName(s.shop(),s.rank())+"   ·   From "+owner.getName().getString()+"'s market. Another order in 20 minutes.");
                }else say(p,"You've had your parcel. Come back in "+((book.waitTicks(now)+1199)/1200)+" min.");
            }else say(p,offer(s));
            return InteractionResult.SUCCESS;
        }
        if(!paper || book.maker()==null)return InteractionResult.PASS;
        var stand=book.display(pos,now,Math.round((p.getYRot()+180)/90),BarrowBook.state(BarrowBook.book(p),book.lot/4));
        if(stand==null)return InteractionResult.PASS;
        p.setAttached(Data.SHOW,stand);
        w.playSound(null,pos,SoundEvents.BOOK_PAGE_TURN,SoundSource.PLAYERS,.68F,.89F);
        say(p,offer(stand));
        return InteractionResult.SUCCESS;
    }
    private static String offer(Stall s){
        return stockName(s.shop(),s.rank())+"   ·   For everyone here. Crouch and touch with an empty hand. One minute.";
    }
    static String bench(ServerPlayer p,YardHand f){
        var h=OathholdLaw.chart(p.level(),p.blockPosition()).orElse(null);
        if(h==null)return f.cart().street();
        var a=f.master().post();
        return new BlockPos(h.originX()+a.lx(),h.baseY()+a.ly(),h.originZ()+a.lz()).toShortString();
    }
    static YardHand source(BarrowFolk cart){
        for(int i=1;i<=7;i+=2){
            var f=YardHand.get(cart.block()*8+i);
            if(f.shop()==cart.cargo())return f;
        }
        throw new IllegalStateException("No source for "+cart);
    }
    static void lead(ServerPlayer p,BarrowFolk cart){
        var f=source(cart);
        say(p,"Follow the line of washing to "+f.name()+" behind the shops   ·   "+bench(p,f)+"   ·   /adventurer market");
    }
    private static int manage(ServerPlayer p,int trade){
        var book=read(p);
        if(trade==0){
            p.removeAttached(Data.SHOW);
            say(p,"The Pocket Market is packed up.");
            return 1;
        }
        if(trade>0){
            var f=book.byTrade(trade-1);
            if(f==null){
                say(p,"Ask a maker on "+GateRoad.values()[(trade-1)/4].road+" to sign for a parcel.");
                return 0;
            }
            book=new PocketMarket(book.signed,f.lot(),book.next);
            p.setAttached(Data.ACCOUNTS,book);
            p.removeAttached(Data.SHOW);
        }
        var picked=book.maker();
        String stock=picked==null?"No order":stockName(picked.shop(),book.rank(picked.ward()));
        long delay=book.waitTicks(p.level().getGameTime());
        say(p,"The Pocket Market   ·   "+book.count()+"/31 seals   ·   "+stock+"   ·   "+(delay==0?"Ready":((delay+1199)/1200)+" min"));
        if(picked!=null){
            say(p,"Crouch at a crafting table. Open with paper, collect with an empty hand. /adventurer market pack");
            if(trade<0)for(int road=0;road<4;road++){
                var menu=new ArrayList<String>();
                int rank=book.rank(road);
                if(rank==0)continue;
                for(int n=road*4;n<road*4+4;n++)menu.add((n+1)+" "+stockName(n,rank));
                say(p,"/adventurer market   ·   "+String.join("   ·   ",menu));
            }
        }
        if(trade<0){
            long page=BarrowBook.book(p);
            YardHand nearest=null;
            double dist=Double.POSITIVE_INFINITY;
            var home=OathholdLaw.chart(p.level(),p.blockPosition()).orElse(null);
            for(var r:BarrowFolk.ALL)if(r.seller() && !book.stamped(r.block())
                    && BarrowBook.delivered(BarrowBook.state(page,r.block()))){
                var f=source(r);var a=f.post();
                double d=home==null?r.centre():p.distanceToSqr(home.originX()+a.lx(),home.baseY()+a.ly(),home.originZ()+a.lz());
                if(d<dist){nearest=f;dist=d;}
            }
            if(nearest!=null)say(p,"Behind "+nearest.cart().name()+"'s shops   ·   "+nearest.name()+"   ·   "+bench(p,nearest));
            else if(book.count()<31)say(p,"Help another street cart to meet the next maker. /adventurer carts");
        }
        return 1;
    }
    static LiteralArgumentBuilder<CommandSourceStack> command(){
        return literal("market").executes(c->manage(c.getSource().getPlayerOrException(),-1))
            .then(literal("pack").executes(c->manage(c.getSource().getPlayerOrException(),0)))
            .then(argument("number",IntegerArgumentType.integer(1,16)).executes(c->
                manage(c.getSource().getPlayerOrException(),IntegerArgumentType.getInteger(c,"number"))));
    }
}
