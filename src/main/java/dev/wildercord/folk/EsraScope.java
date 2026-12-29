package dev.wildercord.folk;

import dev.wildercord.Wildercord;
import dev.wildercord.cast.Fx;
import dev.wildercord.lore.Postbag;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.folk.EsraLog.*;
import static dev.wildercord.folk.EsraSignal.*;

/** Stay on the subject, using the ordinary spyglass. A held button
 * can never give three separate flashes. The three-count is discarded
 * on leaving the water or starting a different activity. */
final class EsraScope {
    private EsraScope(){}
    enum Action { LAMP, QUIET, FLASH, DIP, AID }
    static final class Meter {
        private long sample=-99,edge=-99,first=-99,lowered=-99,armed=-99;
        private long nextTip=-99;
        private int pulses;
        private Action mode;
        private boolean latched;
        private BlockPos water;
        void cancel(){
            mode=null;
            pulses=0;
            water=null;
            latched=false;
            armed=-99;
        }
        void lower(long tick){
            if(mode==null)return;
            if(mode!=Action.FLASH || tick-edge>84){cancel();return;}
            if(latched){latched=false;lowered=tick;}
            sample=-99;
        }
        void tip(ServerPlayer p,String line){
            long t=now(p);
            if(nextTip<=t){p.sendOverlayMessage(words(line));nextTip=t+57;}
            cancel();
        }
        /** Tests deliberately use a simulated clock for the timing only. */
        boolean hold(Action next,long tick,int length){
            if(mode!=next || tick<sample || tick-sample>1){
                if(next!=Action.FLASH || mode!=next || tick-edge>84 || tick<edge){
                    cancel();
                    mode=next;
                }
                first=tick;
            }
            sample=tick;
            if(latched || tick-first+1<length)return false;
            latched=true;
            edge=tick;
            return true;
        }
        int flash(BlockPos at,long tick){
            if(water!=null && Math.max(Math.abs(at.getX()-water.getX()),Math.abs(at.getZ()-water.getZ()))>3)cancel();
            if(!hold(Action.FLASH,tick,8))return 0;
            if(water==null)water=at.immutable();
            if(pulses>0 && (lowered<=first-85 || lowered>first || first-lowered<1))return 0;
            return ++pulses;
        }
        boolean arm(boolean crouch,long tick){
            if(mode!=Action.AID || tick<sample || tick-sample>1){
                cancel();
                mode=Action.AID;
            }
            sample=tick;
            if(!crouch){
                armed=tick;
                latched=false;
                return false;
            }
            if(armed<0 || latched || tick-armed<10)return false;
            latched=true;
            return true;
        }
        boolean offered(){return armed>=0;}
        boolean advise(long t,int wait){
            if(t<nextTip)return false;
            nextTip=t+wait;
            return true;
        }
    }

    private static final class Session {
        static final AttachmentType<Meter> GLASS=AttachmentRegistry.create(Wildercord.id("shore_sight"),
            b->b.initializer(Meter::new));
        static void init(){}
    }
    static void init(){
        Session.init();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.overworld().players()){
                if(!p.isUsingItem() || p.getUsedItemHand()!=InteractionHand.MAIN_HAND || !p.getUseItem().is(Items.SPYGLASS)){
                    var live=p.getAttached(Session.GLASS);
                    if(live!=null)live.lower(now(p));
                    continue;
                }
                var note=log(p);
                if(note==null || !earned(p))continue;
                sample(p,note,p.getAttachedOrCreate(Session.GLASS));
            }
        });
    }
    static boolean dark(long clock){
        long hour=Math.floorMod(clock,24000);
        return hour>=11400 && hour<22500;
    }
    private static void light(ServerPlayer p,Vec3 point,boolean warm){
        Fx.sendParticles(p.level(),p,new DustParticleOptions(warm?0xffebaf:0x61ffc1,1.37F),true,false,
            point.x,point.y,point.z,9,.116,.183,.116,.024);
    }
    private static void credit(ServerPlayer p,EsraLog before,EsraLog next,Meter frame){
        frame.cancel();
        if(next==before || !before.equals(log(p)))return;
        save(p,next);
        p.sendSystemMessage(location(next));
        Fx.sound(p.level(),p.position(),SoundEvents.SPYGLASS_STOP_USING,.26F,.74F);
    }
    private static void sample(ServerPlayer p,EsraLog book,Meter frame){
        if(book.learned()){
            if(p.getOffhandItem().is(Postbag.CASE) && p.isEyeInFluid(FluidTags.WATER))EsraGlass.use(p,book,frame);
            else frame.cancel();
            return;
        }
        long t=now(p);
        if(book.step()==Step.ASK || book.step()==Step.RETURN || book.step()==Step.HOME || book.step()==Step.TOLD){
            if(frame.advise(t,85))p.sendOverlayMessage(location(book));
            return;
        }
        var watch=book.watch();
        if(!watch.lamp().closerToCenterThan(p.position(),81)){
            frame.cancel();return;
        }
        if(book.step()==Step.DIVE && p.isEyeInFluid(FluidTags.WATER)){
            if(p.getAirSupply()<70){frame.tip(p,"breathe");return;}
            var at=EsraTower.under(p,book);
            if(at==null){frame.tip(p,"higher");return;}
            if(frame.hold(Action.DIP,t,13)){
                Fx.sendParticles(p.level(),p,ParticleTypes.BUBBLE,false,false,
                    p.getX(),p.getEyeY()+.27,p.getZ(),8,.19,.09,.19,.01);
                credit(p,book,book.dive(at,day(p),t),frame);
            }
            return;
        }
        if(book.step()==Step.RISE){
            var above=EsraTower.afloat(p,watch);
            if(above==null || book.mark().water().distSqr(above)<=25){
                if(above!=null && !p.isPassenger())credit(p,book,book.surface(above,day(p),t),frame);
                else if(frame.advise(t,57))p.sendOverlayMessage(location(book));
                return;
            }
        }
        if(!EsraTower.lit(p.level(),watch.lamp())){frame.tip(p,"lever");return;}
        if(book.step()==Step.LIGHT){
            var lamp=EsraTower.byLamp(p,watch);
            if(lamp==null){frame.tip(p,"near");return;}
            if(frame.hold(Action.LAMP,t,12)){
                light(p,lamp,false);
                credit(p,book,book.lit(watch.lamp(),day(p),t),frame);
            }
            return;
        }
        if(!dark(p.level().getOverworldClockTime())){frame.tip(p,"twilight");return;}
        var sea=EsraTower.afloat(p,watch);
        if(sea==null){frame.tip(p,"float");return;}
        var point=EsraTower.offshore(p,watch);
        if(point==null){frame.tip(p,"view");return;}
        if(book.step()==Step.DIVE && book.mark().water().closerToCenterThan(Vec3.atCenterOf(sea),3)){
            if(frame.advise(t,57))p.sendOverlayMessage(location(book));
            return;
        }
        if(book.call()==Call.GREEN){
            if(!frame.hold(Action.QUIET,t,33))return;
            light(p,point,false);
        }else{
            int pulse=frame.flash(sea,t);
            if(pulse==0)return;
            light(p,point,true);
            if(pulse<3){
                p.sendOverlayMessage(words("pulse",pulse));
                return;
            }
        }
        credit(p,book,book.answer(sea,p.level().isRainingAt(sea.above()),day(p),t),frame);
    }
}
