package dev.wildercord.client.oathhold;

import dev.wildercord.Wildercord;
import dev.wildercord.client.SpeakingPace;
import dev.wildercord.client.ReadingArea;
import dev.wildercord.content.WildercordSounds;
import dev.wildercord.client.HouseMix;
import dev.wildercord.folk.Speech;
import dev.wildercord.folk.Utterance;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;
import static java.lang.Math.*;

/** Client presentation of a finite set of server turns. A speaker has
 * one sound, one visible mouth and one subtitle clock. Playback continues
 * while walking or using an item. Muting keeps the visual performance. */
public final class StreetVoices {
    private static final Map<Integer,Turn> voices=new HashMap<>();
    private static final int NEARBY=4;
    private StreetVoices(){}
    public static void register(){
        ClientPlayNetworking.registerGlobalReceiver(dev.wildercord.folk.Aside.TYPE,(p,c)->InPassing.receive(c.client(),p));
        ClientPlayNetworking.registerGlobalReceiver(Utterance.TYPE,(p,c)->receive(c.client(),p));
        ClientTickEvents.END_CLIENT_TICK.register(StreetVoices::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((h,mc)->clear());
        HudElementRegistry.attachElementAfter(VanillaHudElements.SUBTITLES,Wildercord.id("neighbourhood_words"),StreetVoices::caption);
    }
    static boolean listening(){return !voices.isEmpty();}
    public static String remark(){return InPassing.current();}
    private static void clear(){captionTop=captionActor=spokenActor=-1;HouseMix.leave();InPassing.clear();voices.values().forEach(Turn::cancel);voices.clear();}
    private static void receive(Minecraft mc,Utterance cue){
        if(mc.level==null || mc.player==null)return;
        var old=voices.get(cue.id());
        if(old!=null && !cue.supersedes(old.cue))return;
        if(cue.volume()==Utterance.STOP){
            if(old!=null && cue.start()==old.cue.start()){old.cancel();voices.remove(cue.id());}
            return;
        }
        Speech.Line line=Speech.get(cue.key());
        if(line==null || cue.range()<=0 || !cue.viable(mc.level.getGameTime(),line.ticks())
            || !(mc.level.getEntity(cue.id()) instanceof LivingEntity who)
            || !cue.matches(who.getUUID(),who.getId()) || !who.isAlive() || !Utterance.fits(who,line)
            || !cue.permits(mc.player.getId(),mc.player.isSpectator()))return;
        if(old!=null)old.cancel();
        else if(voices.size()>=NEARBY){
            Turn far=null;
            double last=0;
            int viewer=mc.player.getId();
            for(Turn turn:voices.values()){
                double d=turn.actor.distanceToSqr(mc.player);
                if(far==null || leads(far.cue,last,turn.cue,d,viewer,captionActor)){far=turn;last=d;}
            }
            if(far==null || !leads(cue,who.distanceToSqr(mc.player),far.cue,last,viewer,captionActor))return;
            far.cancel();voices.remove(far.cue.id());
        }
        voices.put(cue.id(),new Turn(cue,line,who));
    }
    private static void tick(Minecraft mc){
        InPassing.tick(mc);
        if(mc.level==null || mc.player==null){clear();return;}
        if(voices.isEmpty()){HouseMix.hear(0);return;}
        voices.values().removeIf(turn->{
            if(turn.advance(mc))return false;
            turn.cancel();
            return true;
        });
        if(mc.isPaused())return;
        float strongest=0;
        float voiceLevel=mc.options.getSoundSourceVolume(SoundSource.VOICE);
        if(voiceLevel>0 && mc.options.getFinalSoundSourceVolume(SoundSource.VOICE)>0){
            for(var turn:voices.values()){
                if(turn.muffled || !turn.channel || turn.sound==null ||
                    !mc.getSoundManager().isActive(turn.sound))continue;
                strongest=Math.max(strongest,HouseMix.nearby(mc.player.distanceToSqr(turn.actor),
                    voiceLevel*turn.sound.getVolume()));
            }
        }
        HouseMix.hear(strongest);
    }
    private static final class Voice extends AbstractTickableSoundInstance {
        final Turn turn;
        Voice(Turn turn,SoundEvent sound){
            super(sound,SoundSource.VOICE,SoundInstance.createUnseededRandom());
            this.turn=turn;
            this.pitch=1;
            this.looping=false;
            this.delay=0;
            follow();
        }
        @Override public WeighedSoundEvents getOrResolve(SoundManager manager){
            var chosen=super.getOrResolve(manager);
            if(turn.lag>0)sound=SpeechTail.stream(sound);
            var mc=Minecraft.getInstance();
            if(chosen!=null && mc.options.showSubtitles().get() && turn.captioned(mc)){
                // Tickable sounds report this instance again when a
                // listener enters range. Use one label in both callbacks.
                soundEvent=VoiceDirection.forCaption(getIdentifier(),chosen,turn.line,Utterance.label(turn.actor,turn.line));
                return soundEvent;
            }
            return chosen;
        }
        @Override public CompletableFuture<AudioStream> getAudioStream(SoundBufferLibrary library,Identifier path,boolean loop){
            var stream=library.getStream(path,false);
            if(turn.lag==0)return stream;
            return stream.thenApplyAsync(raw->SpeechTail.decode(raw,turn.line.duration(),
                ()->turn.dead?Integer.MAX_VALUE:turn.ms(),at->turn.resumedAt=at),net.minecraft.util.Util.backgroundExecutor());
        }
        void follow(){
            var speaker=turn.actor;
            x=speaker.getX();y=speaker.getEyeY()-.109;z=speaker.getZ();
            volume=switch(turn.cue.volume()){
                case Utterance.QUIET,Utterance.PRIVATE->.793F;
                case Utterance.CALL->1.14F;
                default->.982F;
            };
            var me=Minecraft.getInstance().player;
            volume*=HouseMix.speech(turn.cue.volume()==Utterance.PRIVATE
                || me!=null && turn.cue.reacts(me.getId()));
            if(turn.muffled)volume*=turn.through;
        }
        void hush(){stop();}
        @Override public void tick(){
            if(!turn.actor.isAlive() || turn.dead || turn.ms()>=turn.line.duration())stop();
            else follow();
        }
    }
    /** Wall time starts with the audio submission. This handles fractional
     * ticks, frame drops and a slow server, without opening the mouth
     * several frames before a queued line. Never re-start a late syllable. */
    static final class Turn {
        final LivingEntity actor;
        final Utterance cue;
        final Speech.Line line;
        final InPassing.Reading reading=new InPassing.Reading();
        Voice sound;
        volatile boolean dead;
        boolean muffled;
        float through=.288F;
        volatile long zero=-1,paused;
        volatile int resumedAt=-1;
        boolean channel;
        int lag;
        Turn(Utterance cue,Speech.Line line,LivingEntity actor){
            this.cue=cue;this.line=line;this.actor=actor;
        }
        int ms(){
            long hold=paused,base=zero;
            return base<0?-1:lag+(int)(((hold!=0?hold:System.nanoTime())-base)/1_000_000L);
        }
        boolean live(){return !dead && line.active(ms());}
        boolean captioned(Minecraft mc){
            if(mc.player==null || mc.gui.overlay()!=null || !live())return false;
            if(mc.gui.screen() instanceof dev.wildercord.client.ConversationScreen book)
                return book.reading(actor,line.words());
            if(mc.gui.screen()!=null || mc.gui.hud.isHidden())return false;
            // Keep the full text for competing speakers. A separate
            // remark or a crowded combat HUD can occupy the same space.
            if(voices.size()!=1 || !InPassing.current().isEmpty())return false;
            int w=mc.getWindow().getGuiScaledWidth(),h=mc.getWindow().getGuiScaledHeight();
            var room=ReadingArea.captions(mc,w,h,InPassing.margin(mc)).forVoice(w);
            return InPassing.fit(room,h,mc.font.width(line.words()),SpeakingPace.textScale(),true).width()>=76;
        }
        void cancel(){
            dead=true;
            if(sound!=null){
                sound.hush();Minecraft.getInstance().getSoundManager().stop(sound);sound=null;
            }
        }
        boolean advance(Minecraft mc){
            if(!cue.permits(mc.player.getId(),mc.player.isSpectator())
                || actor.level()!=mc.level || actor.isRemoved() || actor.isSleeping() || !actor.isAlive()
                || actor.isInvisibleTo(mc.player) || mc.player.distanceToSqr(actor)>cue.range()*cue.range()+3)return false;
            long now=System.nanoTime();
            if(mc.isPaused()){
                if(paused==0 && zero>=0)paused=now;
                return true;
            }
            if(paused!=0){zero+=now-paused;paused=0;}
            if(zero<0 || mc.player.tickCount%4==0){
                var path=RoomSound.between(mc.player,actor.getEyePosition().add(0,-.109,0));
                if(path==RoomSound.Path.SEALED)return false;
                muffled=path!=RoomSound.Path.OPEN || !mc.player.hasLineOfSight(actor);
                through=switch(path){
                    case PANEL->.393F;
                    case WOOL->.15F;
                    default->.288F;
                };
            }
            if(muffled && (cue.volume()==Utterance.PRIVATE || cue.volume()==Utterance.QUIET
                || mc.player.distanceToSqr(actor)>12))return false;
            if(zero<0){
                long late=mc.level.getGameTime()-cue.start();
                if(late<0)return late>=-20;
                if(late>=line.ticks())return false;
                if(late>2)lag=(int)late*50;
                zero=now;
                var event=WildercordSounds.kit(line.event());
                if(event!=null && !actor.isSilent()){
                    sound=new Voice(this,event);
                    channel=mc.getSoundManager().play(sound)==SoundEngine.PlayResult.STARTED;
                    if(lag==0)zero=System.nanoTime();
                }
            }
            return live();
        }
    }
    static @Nullable Turn current(int id){
        var own=voices.get(id);
        if(own!=null && own.live())return own;
        for(var turn:voices.values())if(turn.cue.reacts(id) && turn.live())return turn;
        return null;
    }
    static @Nullable SpeakingPose pose(OathholdCitizen actor,float yaw){
        return pose(actor,yaw,actor.atSill().id());
    }
    static @Nullable SpeakingPose pose(LivingEntity actor,float yaw,int seed){
        var turn=current(actor.getId());
        if(turn==null)return null;
        boolean speaking=turn.actor==actor;
        var focus=speaking?actor.level().getEntity(turn.cue.listener()):turn.actor;
        double h=0,v=0;
        if(focus!=null && focus!=actor){
            var d=focus.getEyePosition().subtract(actor.getEyePosition());
            h=clamp(net.minecraft.util.Mth.wrapDegrees((float)toDegrees(atan2(-d.x,d.z))-yaw),-48,48);
            v=clamp(toDegrees(atan2(d.y,d.horizontalDistance())),-32,33);
        }
        return SpeakingPose.frame(turn.line,turn.ms(),speaking,h,v,seed);
    }

    public record State(String key,int ms,int id,boolean submitted,boolean playing,boolean channel,int resumedAt){}
    public static @Nullable State status(int id){
        var v=voices.get(id);
        if(v==null || !v.live())return null;
        return new State(v.line.key(),v.ms(),id,v.sound!=null,
            v.sound!=null && Minecraft.getInstance().getSoundManager().isActive(v.sound),v.channel,v.resumedAt);
    }
    private static int captionTop=-1,captionActor=-1,spokenActor=-1;
    /** The voice that actually won HUD space on the last painted frame.
     * Text asides have their own lifetime and remain available via remark(). */
    public static @Nullable State spokenCaption(){
        return spokenActor>0?status(spokenActor):null;
    }
    // WalkingTalk is immediately after this layer. Reserve only the
    // pixels this frame actually used, leaving urgent speech in place.
    public static ReadingArea walkingArea(Minecraft mc,int width,int height){
        var area=ReadingArea.available(mc,width,height,InPassing.margin(mc));
        return captionTop<0?area:new ReadingArea(area.width(),min(area.bottom(),captionTop-3),area.above(),area.below());
    }
    public static int walkingEdge(Minecraft mc,int height){
        return walkingArea(mc,mc.getWindow().getGuiScaledWidth(),height).bottom();
    }
    public static boolean captioning(int actor){return actor==captionActor;}
    /** A direct call must be legible even in a packed market. Keep a
     * current turn through small changes in range to prevent flicker
     * when two speakers walk side by side. */
    private static int rank(Utterance cue,int viewer){
        if(cue.volume()==Utterance.PRIVATE)return cue.listener()==viewer?2:-1;
        return cue.volume()==Utterance.CALL && cue.listener()==viewer?1:0;
    }
    private static double weight(Utterance cue,double rangeSq,int viewer,int shown){
        return rangeSq*(cue.listener()==viewer?.21:1)*(cue.id()==shown?.70:1);
    }
    static boolean leads(Utterance cue,double distance,@Nullable Utterance other,double best,int viewer,int shown){
        int priority=rank(cue,viewer);
        if(priority<0)return false;
        if(other==null)return true;
        int current=rank(other,viewer);
        if(priority!=current)return priority>current;
        if(priority==2 && cue.start()!=other.start())return cue.start()>other.start();
        int byRange=Double.compare(weight(cue,distance,viewer,shown),weight(other,best,viewer,shown));
        return byRange<0 || byRange==0 && cue.id()<other.id();
    }
    private static void caption(GuiGraphicsExtractor g,DeltaTracker delta){
        int shown=captionActor;
        captionTop=captionActor=spokenActor=-1;
        if(voices.isEmpty() && InPassing.current().isEmpty())return;
        Minecraft mc=Minecraft.getInstance();
        if(mc.player==null || mc.gui.screen()!=null || mc.gui.overlay()!=null || mc.gui.hud.isHidden())return;
        Turn near=null;
        double best=Double.MAX_VALUE;
        int viewer=mc.player.getId();
        for(var turn:voices.values()){
            if(!turn.live())continue;
            double d=turn.actor.distanceToSqr(mc.player);
            if(leads(turn.cue,d,near==null?null:near.cue,best,viewer,shown)){best=d;near=turn;}
        }
        if(near==null || rank(near.cue,viewer)==0){
            captionTop=InPassing.paint(mc,g,near!=null);
            if(captionTop>=0){captionActor=InPassing.actor();return;}
        }
        if(near==null)return;
        var font=mc.font;
        var text=Component.literal(Utterance.label(near.actor,near.line)+"  ").withColor(0xFAD193)
            .append(Component.literal(near.line.words()).withColor(0xFFF3D7));
        var area=InPassing.area(mc,g,font.width(text),true);
        if(area.width()<76)return;
        var lines=font.split(text,area.wrap());
        int first=area.first(lines.size(),near.ms(),near.line.duration());
        int end=min(lines.size(),first+area.rows());
        captionTop=area.paint(mc,g,lines.subList(first,end),near.muffled?0xFF998989:0xFF78D6B7,0);
        spokenActor=captionActor=near.actor.getId();
        // Only the caption actually shown to this listener. Other
        // audible voices, blocked rooms and late pages are not copied.
        if(near.reading.completed(area.wrap(),first,end,lines.size()))
            SpeakingPace.heard(near.cue,mc.player.getId(),near.line,Utterance.label(near.actor,near.line));
    }
}
