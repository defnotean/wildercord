package dev.wildercord.world.sites.oathhold;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.wildlife.Glimmerwing;
import dev.wildercord.wildlife.WetlandRules;
import dev.wildercord.wildlife.Wildlife;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.SeedBook.*;
import static java.lang.Math.*;
import static net.minecraft.commands.Commands.literal;

/** A House of Wings. The city keeps the gold and glass. Each pilgrim
 * sees their own moth come down to the scent of the worn flower. */
public final class LoftWatch {
    private LoftWatch(){}
    public static final int HOLD=40;
    private record Vigil(int seat,BlockPos light,Vec3 feet,long start,int flower,boolean handsFree){}
    private static class Data {
        static final AttachmentType<Integer> VERSE=AttachmentRegistry.create(Wildercord.id("loft_verse"),
            b->b.persistent(Codec.INT).copyOnDeath().syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Long> LAST=AttachmentRegistry.create(Wildercord.id("loft_last_night"),
            b->b.persistent(Codec.LONG).copyOnDeath());
        static final AttachmentType<Vigil> VIGIL=AttachmentRegistry.create(Wildercord.id("loft_vigil"));
        static final AttachmentType<Long> FLIGHT=AttachmentRegistry.create(Wildercord.id("loft_flight"),
            b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    static void init(){
        Data.init();
        NavePage.init();
        NaveSpeech.init();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers()){
                NaveSpeech.tick(p);
                var a=p.getAttached(Data.VIGIL);
                if(a!=null)attend(p,a);
                else if(p.isShiftKeyDown() || p.tickCount%79==0)listen(p);
            }
        });
    }
    public static int verse(Player p){return p.getAttachedOrElse(Data.VERSE,0);}
    public static long flight(Player p){return p.getAttachedOrElse(Data.FLIGHT,0L);}
    private static final int[] WINDOWS={-104,-129,-159};
    public static int altar(int j){return WINDOWS[j];}
    public static int next(int verse,int flowers){
        return switch(verse){case 0,1,2->verse;case 3->flowers==8?2:-1;default->-1;};
    }
    public static int seconds(int blooms){return blooms==8?240:blooms>=4?120:60;}
    static boolean fragrant(long page,int stem){
        var a=GardenShade.street(stem);
        return a!=null && bloom(state(page,a)) && wet(state(page,a))==GardenShade.rain(stem);
    }
    static boolean onLight(Vec3 feet,BlockPos at){
        double dx=feet.x-at.getX()-.5,dz=feet.z-at.getZ()-.5;
        return abs(feet.y-at.getY()-1)<.035 && dx*dx+dz*dz<=1.33*1.33;
    }
    private static boolean safe(ServerPlayer p){
        return p.level().dimension()==Level.OVERWORLD && GardenShade.eligible(p) && !p.isPassenger();
    }
    private static boolean lit(ServerPlayer p,BlockPos pos){
        var l=p.level();
        return l.hasChunkAt(pos) && l.getBlockState(pos).is(Blocks.PEARLESCENT_FROGLIGHT)
            && l.getBlockState(pos.north()).is(Blocks.GOLD_BLOCK) && l.getBlockState(pos.south()).is(Blocks.GOLD_BLOCK)
            && l.getBlockState(pos.east()).is(Blocks.GOLD_BLOCK) && l.getBlockState(pos.west()).is(Blocks.GOLD_BLOCK);
    }
    private static int window(ServerPlayer p,BlockPos pos){
        if(p.level().dimension()!=Level.OVERWORLD)return -1;
        var ch=OathholdLaw.chart(p.level(),pos).orElse(null);
        if(ch==null || pos.getX()!=ch.originX()+150 || pos.getY()!=ch.baseY()+16)return -1;
        for(int j=0;j<3;j++)if(pos.getZ()==ch.originZ()+altar(j) && lit(p,pos))return j;
        return -1;
    }
    static InteractionResult touch(ServerPlayer p,BlockPos at){
        if(!p.getMainHandItem().isEmpty() || !p.isWithinBlockInteractionRange(at,0) || window(p,at)<0)
            return InteractionResult.PASS;
        if(!begin(p,true))status(p);
        return InteractionResult.SUCCESS_SERVER;
    }
    private static void listen(ServerPlayer p){
        var scene=Playbill.watching(p);
        if(scene==null || p.isSpectator())return;
        var h=scene.origin();
        if(abs(p.getX()-h.getX()-150.5)>1.35 || abs(p.getY()-h.getY()-17)>.04)return;
        for(int j=0;j<3;j++){
            var pos=h.offset(150,16,altar(j));
            if(!onLight(p.position(),pos))continue;
            if(p.isShiftKeyDown() && begin(p,false))return;
            if(p.tickCount%79==0 && window(p,pos)!=-1){
                int n=next(verse(p),count(page(p)));
                if(n<0)return;
                String s=!fragrant(page(p),GardenShade.stem(p))?"Bring a living flower   ·   /adventurer garden":
                    n==j?"Kneel and hold still   ·   or touch the pearl with an empty hand":
                    n>j?"Find the next light towards the organ":"Go back towards the doors   ·   /adventurer loft";
                p.sendOverlayMessage(Component.literal(s));
            }
            return;
        }
    }
    private static boolean begin(ServerPlayer p,boolean free){
        var scene=Playbill.watching(p);
        if(scene==null || !p.onGround() || !safe(p))return false;
        if(verse(p)==3 && (flight(p)&511)==3 && p.level().getGameTime()-(flight(p)>>>9)<135)return false;
        int j=next(verse(p),count(page(p)));
        int stem=GardenShade.stem(p);
        if(j<0 || !fragrant(page(p),stem))return false;
        var at=scene.origin().offset(150,16,altar(j));
        if(!onLight(p.position(),at) || window(p,at)!=j)return false;
        if(p.hasAttached(Data.VIGIL))return true;
        long t=p.level().getGameTime();
        p.setAttached(Data.VIGIL,new Vigil(j,at,p.position(),t,stem,free));
        p.setAttached(Data.FLIGHT,((t+1)<<9)|(verse(p)+1));
        p.sendOverlayMessage(Component.literal("Stay still. Something is unfolding above you."));
        ring(p,at,.637F);
        return true;
    }
    private static void ring(ServerPlayer p,BlockPos at,float tone){
        p.level().playSound(null,at,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,.809F,tone);
    }
    private static void attend(ServerPlayer p,Vigil a){
        int j=a.seat;
        long age=p.level().getGameTime()-a.start;
        int v=verse(p);
        if(!safe(p) || !p.onGround() || (!a.handsFree && !p.isShiftKeyDown()) || age<0 || age>HOLD
            || p.position().distanceToSqr(a.feet)>.0225 || !onLight(p.position(),a.light)
            || GardenShade.stem(p)!=a.flower || !fragrant(page(p),a.flower)
            || next(v,count(page(p)))!=j || !lit(p,a.light)){
            p.removeAttached(Data.VIGIL);
            // A short retreat from the height the moth actually reached.
            p.setAttached(Data.FLIGHT,((p.level().getGameTime()+1)<<9)|(max(1,min(HOLD,age))<<3)|(v+1));
            p.sendOverlayMessage(Component.literal("The wing closes. Wait here and try again."));
            return;
        }
        if(age==HOLD/2)ring(p,a.light,1.054F);
        if(age!=HOLD)return;
        p.removeAttached(Data.VIGIL);
        p.setAttached(Data.VERSE,v+1);
        ring(p,a.light,1.593F);
        if(v==0)say(p,"On one wing you see a window breaking. Below it a little hand catches a packet of seeds. Follow her to the blue light.");
        if(v==1)say(p,"A girl kneels in a boat. In her wet sleeve a white seed has put out two leaves. Follow her to the lilac light.");
        if(v==2){
            say(p,"She gives you back your flower. There's a moth on it, looking for the old way home. Take it to the river.");
            p.giveExperiencePoints(120);
            status(p);
        }
        if(v==3){
            say(p,"The organ gives a small cough. Eight moths open their wings, one colour for each garden. Each one knows which street to take.");
            p.giveExperiencePoints(160);
            status(p);
        }
    }

    private static boolean ready(ServerPlayer p){
        return p.getAttachedOrElse(Data.LAST,Long.MIN_VALUE)<TournamentPrizes.day(p);
    }
    private static int status(ServerPlayer p){
        int v=verse(p),flowers=count(page(p)),seat=next(v,flowers);
        var scene=Playbill.watching(p);
        String title="A House of Wings   ·   "+min(3,v)+" / 3 lights   ·   "+flowers+" / 8 gardens";
        if(v>=3){
            int secs=seconds(flowers);
            say(p,title+"\nAt night use /adventurer loft call in the open. Lead the moth within three blocks of a damp Moonreed bud under open sky. Up to "+secs+" seconds of company and night sight."+
                (ready(p)?"":" The next moth comes tomorrow night."));
            if(seat==-1)return 1;
            title="Eight gardens   ·   One more thing waits in the pipes.";
        }
        String where="The upper cathedral in Oathhold. Enter from the south and face the organ.";
        if(scene!=null){
            var q=scene.origin().offset(150,17,altar(seat));
            where+=" Stand at "+q.toShortString()+".";
        }
        String hint=fragrant(page(p),GardenShade.stem(p))?"Hold crouch or touch the pearl. Stay still for two seconds.":
            "Raise a flower in a Returning Garden and pin it on.   ·   /adventurer garden";
        say(p,title+"\n"+where+" "+hint);
        return 1;
    }
    static LiteralArgumentBuilder<CommandSourceStack> command(){
        return literal("loft").executes(c->status(c.getSource().getPlayerOrException()))
            .then(literal("call").executes(c->call(c.getSource().getPlayerOrException())));
    }
    private static int call(ServerPlayer p){
        var l=p.level();
        int stem=GardenShade.stem(p);
        if(verse(p)<3 || !fragrant(page(p),stem)){
            if(verse(p)<3)status(p);
            else say(p,"Pin on a flower for the journey.   ·   /adventurer garden");
            return 0;
        }
        if(!safe(p) || !WetlandRules.night(l.getOverworldClockTime()) || !ready(p)){
            say(p,ready(p)?"Find a safe place in the Overworld at night, on foot.":"Tonight's moth has already left the loft.");
            return 0;
        }
        var g=Wildlife.GLIMMERWING.create(l,EntitySpawnReason.TRIGGERED);
        if(g==null)return 0;
        int seconds=seconds(count(page(p)));
        var street=GardenShade.street(stem);
        Vec3 point=p.getEyePosition().add(0,.31,0);
        g.setPos(point);
        if(!l.getWorldBorder().isWithinBounds(g.blockPosition()) || !l.canSeeSky(g.blockPosition())
            || !l.noCollision(g) || !l.getFluidState(g.blockPosition()).isEmpty()){
            say(p,"Find a little open sky for the moth to unfold its wings.");
            return 0;
        }
        g.setVariant(street.ordinal()%Glimmerwing.COLORS.length);
        g.setCustomName(Component.literal(street.strain(GardenShade.rain(stem))));
        g.accompany(p,seconds*20);
        // Reserve before the spawn callback. Refused spawns cost no night.
        long last=p.getAttachedOrElse(Data.LAST,Long.MIN_VALUE);
        p.setAttached(Data.LAST,TournamentPrizes.day(p));
        if(!l.addFreshEntity(g) || !g.isAlive() || l.getEntity(g.getUUID())!=g){
            p.setAttached(Data.LAST,last);
            if(!g.isRemoved())g.discard();
            return 0;
        }
        int left=(int)(23000-floorMod(l.getOverworldClockTime(),24000));
        p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,min(left,seconds*20),0,false,true));
        ring(p,p.blockPosition(),1.911F);
        say(p,"A moth from "+street.name+" has followed you. Walk beside a damp Moonreed bud.");
        return 1;
    }
}
