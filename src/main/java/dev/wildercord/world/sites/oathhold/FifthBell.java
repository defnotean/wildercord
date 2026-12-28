package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.compat.McEntities;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.lore.Postbag;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.SeventhPane.valid;
import static net.minecraft.world.level.block.Blocks.*;

/** Four independent journeys from the water stairs. A voice works
 * the moment it is cast. The fifth stroke belongs to the keeper.
 * The bearings, the hopper and the little play are local to a visitor. */
public final class FifthBell {
    private FifthBell(){}
    public static final int KEY=65536,LATCH=131072;
    public static final int ACT=148;
    private record Waiting(BlockPos home,BellMould house,long start){}
    private static final class Data {
        static final AttachmentType<Integer> BOOK=AttachmentRegistry.create(Wildercord.id("fifth_bell"),
            b->b.persistent(Codec.intRange(0,262143)).copyOnDeath()
                .syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Waiting> HOLD=AttachmentRegistry.create(Wildercord.id("bell_mould"),b->{});
        static final AttachmentType<Long> TURN=AttachmentRegistry.create(Wildercord.id("bells_play"),
            b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Long> HEAT=AttachmentRegistry.create(Wildercord.id("bell_casting"),
            b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    static void init(){
        Data.init();
        WatchCall.init();
        FindTheBell.init();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            var people=server.getPlayerList().getPlayers();
            boolean surveyed=false;
            for(int i=0;i<people.size();i++){
                var p=people.get(Math.floorMod(server.getTickCount()+i,people.size()));
                if(!surveyed && FindTheBell.looking(p)){
                    FindTheBell.step(p);
                    surveyed=true;
                }
                var q=p.getAttached(Data.HOLD);
                if(q!=null)waitForStrike(p,q);
                else if((server.getTickCount()+p.getId())%20==0)FindTheBell.point(p);
            }
        });
    }
    public static int score(Player p){return p.getAttachedOrElse(Data.BOOK,0);}
    public static int voices(int n){return Integer.bitCount(n>>>4&15);}
    public static boolean open(int n){return (n&(KEY|LATCH))!=0;}
    static int fit(int n,int type){
        return voices(n)!=4 || open(n) || (type!=KEY && type!=LATCH)?n:n|type;
    }
    public static long turn(Player p){return p.getAttachedOrElse(Data.TURN,-1L);}
    public static long hammer(Player p){return p.getAttachedOrElse(Data.HEAT,-1L);}
    public static double age(long tag,double t,int house){
        return tag<0 || (tag&3)!=house?Double.POSITIVE_INFINITY:t-(tag>>2);
    }
    public static BlockPos mark(ServerPlayer p){return FindTheBell.mark(p);}
    public static boolean looking(ServerPlayer p){return FindTheBell.looking(p);}
    public static boolean waiting(ServerPlayer p){return p.hasAttached(Data.HOLD);}
    static void cancel(ServerPlayer p){p.removeAttached(Data.HOLD);}
    private static void waitForStrike(ServerPlayer p,Waiting w){
        var b=w.house;
        long now=p.level().getGameTime();
        var die=w.home.offset(b.die());
        if(now-w.start<0 || now-w.start>398 || !p.isAlive() || p.level().dimension()!=Level.OVERWORLD ||
                p.isSpectator() || !die.closerToCenterThan(p.position(),5.5) || !p.getMainHandItem().isEmpty()){
            cancel(p);
            return;
        }
        if(b.hot(now)){
            cancel(p);
            if(valid(p) && w.home.equals(WingForge.city(p)) && sound(p,w.home,b))strike(p,w.home,b);
        }else if((now-w.start)%20==0)p.sendOverlayMessage(Component.literal(
            b.house.title+"   ·   Waiting for "+b.founder().shortName()+"   ·   "+(int)Math.ceil(b.due(now)/20)+"s"));
    }
    private static boolean sound(ServerPlayer p,BlockPos h,BellMould b){
        var l=p.level();
        var a=h.offset(b.die());var k=h.offset(b.lintel());
        return l.hasChunkAt(a) && l.hasChunkAt(k) && l.getBlockState(a).is(LODESTONE) && l.getBlockState(k).is(GOLD_BLOCK);
    }
    private static boolean wheel(ServerPlayer p,BlockPos h,GateLivery g){
        var at=h.offset(BellMould.axle(g));
        var l=p.level();
        return l.hasChunkAt(at) && l.getBlockState(at).is(POLISHED_ANDESITE);
    }
    static InteractionResult touch(ServerPlayer p,BlockPos pos,BlockState state){
        if(!p.getMainHandItem().isEmpty() || !pos.closerToCenterThan(p.position(),5.5))return InteractionResult.PASS;
        var h=WingForge.city(p);
        if(h==null && state.is(GOLD_BLOCK))h=OathholdLaw.viewOfGateway(p.level(),p.blockPosition()).orElse(null);
        if(h==null)return InteractionResult.PASS;
        var q=pos.subtract(h);
        if(q.getY()==29 && state.is(GOLD_BLOCK)){
            for(var g:GateLivery.ALL)if(q.equals(BellMould.face(g))){
                if(!valid(p) || !wheel(p,h,g))return InteractionResult.FAIL;
                play(p,h,pos);
                return InteractionResult.SUCCESS_SERVER;
            }
        }
        if(q.getY()==1 && state.is(LODESTONE)){
            for(var b:BellMould.ALL)if(q.equals(b.die())){
                if(!valid(p) || !sound(p,h,b))return InteractionResult.FAIL;
                long now=p.level().getGameTime();
                if(b.started(score(p))){
                    FindTheBell.guide(p,b,false);
                }else if(b.hot(now)){
                    cancel(p);
                    strike(p,h,b);
                }else if(p.isShiftKeyDown()){
                    p.setAttached(Data.HOLD,new Waiting(h,b,now));
                    say(p,"The wax will catch the next blow. Stay near with an empty hand for "+(int)Math.ceil(b.due(now)/20)+" seconds.");
                }else say(p,b.founder().shortName()+"   ·   "+b.story+
                    " Touch it when the rim shines gold, or crouch and touch it now to set the wax.");
                return InteractionResult.SUCCESS_SERVER;
            }
        }
        return InteractionResult.PASS;
    }
    private static void strike(ServerPlayer p,BlockPos h,BellMould b){
        if(b.started(score(p)))return;
        var l=p.level();
        var at=h.offset(b.die());
        p.setAttached(Data.BOOK,score(p)|b.cut());
        p.setAttached(Data.HEAT,l.getGameTime()<<2|b.slot);
        FindTheBell.visited(p,h,b);
        p.giveExperiencePoints(30);
        l.playSound(null,at,SoundEvents.ANVIL_USE,SoundSource.BLOCKS,.54F,.902F+b.slot*.113F);
        l.sendParticles(ParticleTypes.WAX_ON,at.getX()+.5,at.getY()+1.32,at.getZ()+.5,15,.235,.164,.254,.108);
        say(p,b.founder().shortName()+"   ·   "+b.story);
        if(b.proof.earned(Postbag.record(p)))say(p,"You already know that sound. You can take it straight to the watch.");
        else say(p,"Bring the sound back to "+b.promise+". Your keepsake stays yours.");
        FindTheBell.guide(p,b,false);
    }
    static BellMould next(int n,long ledger){
        for(var b:BellMould.ALL)if(b.ready(n,ledger))return b;
        return null;
    }
    private static void play(ServerPlayer p,BlockPos h,BlockPos pos){
        var l=p.level();
        int n=score(p);
        long t=l.getGameTime(),a=turn(p);
        if(a>=0 && t>=a>>2 && t-(a>>2)<ACT){
            p.sendOverlayMessage(Component.literal("Watch the boat."));
            return;
        }
        long record=Postbag.record(p);
        var b=next(n,record);
        if(b==null){
            if(voices(n)==0){FindTheBell.read(p);return;}
            int start=a<0?0:(int)(a+1)&3;
            for(int i=0;i<4;i++){
                var repeat=BellMould.ALL.get((start+i)&3);
                if(repeat.active(n)){b=repeat;break;}
            }
            if(b==null)return;
        }
        boolean fresh=!b.active(n);
        if(fresh){
            int ruling=FolkTalk.book(p).find(FounderVoice.key(b.founder()));
            n=b.cast(n,record,ruling);
            p.setAttached(Data.BOOK,n);
            FindTheBell.visited(p,h,b);
            if(voices(n)==1)McEntities.placeItemBackInInventory(p,new ItemStack(Items.BELL));
            p.giveExperiencePoints(135);
        }
        p.setAttached(Data.TURN,t<<2|b.slot);
        l.playSound(null,pos,SoundEvents.BELL_BLOCK,SoundSource.BLOCKS,.81F,.72F+.163F*b.slot);
        say(p,b.house.title+"   ·   "+b.answer+(b.mark(n)==0?"":" "+b.detail(n)));
        if(!fresh)return;
        say(p,b.benefit+". Crouch and use a bell in the air or /adventurer bells call. Friends and pets within twelve blocks hear it too.");
        if(voices(n)==4)FindTheBell.nessa(p);
        else if(next(n,record)!=null)say(p,"Another voice is waiting. After the play, empty your hand and touch the drum again.");
        else say(p,"The watch will remember you.   /adventurer bells");
    }
    static String after(int n){
        return (n&KEY)!=0?
            "I lent Kit my key yesterday. Came back sticky. There's a stall selling honeycomb at the bottom of the tower. I think I'll walk down and try some.":
            "A child came upstairs to try the new latch. Then all the way down, then up again. He'd thought it only opened from outside. So did I.";
    }
    static String finish(ServerPlayer p,int type){
        int n=score(p),result=fit(n,type);
        if(n==result)return open(n)?after(n):"There are still people out on the water.";
        p.setAttached(Data.BOOK,result);
        FindTheBell.clear(p);
        p.giveExperiencePoints(360);
        p.level().playSound(null,p.blockPosition(),SoundEvents.BELL_RESONATE,SoundSource.PLAYERS,.8F,1.34F);
        say(p,"The Fifth Bell   ·   Regeneration for seven seconds. The call now reaches eighteen blocks and can sound every two minutes.");
        return type==KEY?
            "Look, it turns from both sides. I'll put it on a red string. Give me a minute to go down and come back up. I want to know I can.":
            "You put the handle low enough. I used to stand on a bucket. Here, stand on the other side. I'll let you in.";
    }
}
