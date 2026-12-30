package dev.wildercord.folk;

import dev.wildercord.Wildercord;
import dev.wildercord.bedrock.BedrockConversation;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.aura.world.SectVoice;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

/** Two people can listen to the same story independently. Only the
 * offered buttons are valid, and each offer belongs to one nearby
 * speaker. The client sends no dialogue, chapter or relationship data. */
public final class FolkTalk {
    public static final int INTRO=0, CLOSE=-1, TIMEOUT=1800;
    private static final String REVISED="talk.wildercord.revised";
    private FolkTalk(){}

    public record Say(int id,long offer,boolean first,Component place,Component words,List<Component> answers,int meters)
            implements CustomPacketPayload {
        public static final Type<Say> TYPE=new Type<>(Wildercord.id("conversation"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Say> CODEC=StreamCodec.composite(
            ByteBufCodecs.VAR_INT,Say::id,ByteBufCodecs.LONG,Say::offer,ByteBufCodecs.BOOL,Say::first,
            ComponentSerialization.TRUSTED_STREAM_CODEC,Say::place,
            ComponentSerialization.TRUSTED_STREAM_CODEC,Say::words,
            ComponentSerialization.TRUSTED_STREAM_CODEC.apply(ByteBufCodecs.list(6)),Say::answers,ByteBufCodecs.VAR_INT,Say::meters,Say::new);
        @Override public Type<Say> type(){return TYPE;}
        /** A fresh greeting and an expired choice have no player line to
         * transcribe. Check the message key before localizing for visitors. */
        public boolean acknowledgesReply(){
            return !first && !(words.getContents() instanceof TranslatableContents t && REVISED.equals(t.getKey()));
        }
    }

    public record Reply(long offer,int choice) implements CustomPacketPayload {
        public static final Type<Reply> TYPE=new Type<>(Wildercord.id("conversation_reply"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Reply> CODEC=StreamCodec.composite(
            ByteBufCodecs.LONG,Reply::offer,ByteBufCodecs.VAR_INT,Reply::choice,Reply::new).cast();
        @Override public Type<Reply> type(){return TYPE;}
    }

    public record Choice(Component text,int next){}
    public record Page(Component words,List<Choice> menu,int remember){
        public Page(Component words,int remember,Choice... menu){
            this(words,List.copyOf(Arrays.asList(menu)),remember);
        }
        static Page catchUp(){
            return new Page(Component.translatableWithFallback(REVISED,"Things have changed since you asked."),0,
                new Choice(Component.translatableWithFallback("talk.wildercord.catch_up","Catch me up."),INTRO));
        }
    }

    public interface Speaker {
        String key();
        Component place();
        Page page(int number,VisitorBook history);
        default Page page(ServerPlayer listener,int number,VisitorBook history){return page(number,history);}
        default int meters(ServerPlayer player){return 0;}
        /** Server-only snapshot for choices that depend on a live turn. */
        default long context(){return 0;}
        default boolean admits(ServerPlayer player){return true;}
        void listen(ServerPlayer player,boolean hello,boolean finished);
        /** Called only for the final page, after the listener and offer have been checked. */
        default void afterPageOffer(ServerPlayer player,Page page){}
    }

    enum Response { ANSWER, REFRESH, WITHDRAW }
    record Audience(long offer,int id,UUID uuid,ResourceKey<Level> world,long expiry,String address,long context,List<Integer> routes){
        Response response(String speaker,long revision){
            if(!address.equals(speaker))return Response.WITHDRAW;
            return context==revision?Response.ANSWER:Response.REFRESH;
        }
        boolean accepts(long ticket,int index){
            return offer==ticket && index>=CLOSE && index<routes.size();
        }
        @Nullable LivingEntity actor(ServerPlayer visitor){
            var where=visitor.level().getServer().getLevel(world);
            return where!=null && where.getEntity(id) instanceof LivingEntity who && uuid.equals(who.getUUID())?who:null;
        }
    }
    enum Release { OWN, MISSING, REPLACED }
    /** Reverse lookup only on speakers with a live audience. No retained
     * player or entity references, persistent data or global actor scan. */
    static final class Listeners {
        private final HashMap<UUID,Audience> turns=new HashMap<>();
        void join(UUID id,Audience turn){turns.put(id,turn);}
        boolean current(UUID id,Audience turn){return turns.get(id)==turn;}
        Release leave(UUID id,Audience turn){
            var next=turns.get(id);
            if(next==null)return Release.MISSING;
            if(next!=turn)return Release.REPLACED;
            turns.remove(id);
            return Release.OWN;
        }
        boolean empty(){return turns.isEmpty();}
    }
    private static final AttachmentType<Listeners> LISTENERS=AttachmentRegistry.create(
        Wildercord.id("current_listeners"),builder->{});
    private static final AttachmentType<Audience> SESSION=AttachmentRegistry.create(
        Wildercord.id("listening"),builder->{});
    private static final AttachmentType<VisitorBook> BOOK=AttachmentRegistry.create(
        Wildercord.id("acquaintances"),builder->builder.persistent(VisitorBook.CODEC).copyOnDeath());

    public static void init(){
        dev.wildercord.aura.world.Friendship.init();
        Utterance.init();
        Life.init();
        PayloadTypeRegistry.clientboundPlay().register(Say.TYPE,Say.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ConversationEnd.TYPE,ConversationEnd.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(Reply.TYPE,Reply.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Reply.TYPE,(msg,context)->answer(context.player(),msg));
        ServerLivingEntityEvents.AFTER_DAMAGE.register((actor,source,base,taken,blocked)->{
            if(!blocked && taken>0)interrupt(actor);
        });
        ServerLivingEntityEvents.AFTER_DEATH.register((actor,source)->interrupt(actor));
        dev.wildercord.net.ServerDisconnects.register((handler,server)->interrupt(handler.player));
        ServerTickEvents.END_SERVER_TICK.register(server->{
            if((server.getTickCount()&15)!=0)return;
            for(var p:server.getPlayerList().getPlayers()){
                var turn=p.getAttached(SESSION);
                if(turn==null)continue;
                var actor=turn.actor(p);
                // Walking around a corner need not end the visit. Sight is
                // still required at the instant an answer is accepted.
                if(actor==null || !present(p,actor,turn))dismiss(p,turn);
            }
        });
    }

    public static VisitorBook book(ServerPlayer player){
        return player.getAttachedOrElse(BOOK,VisitorBook.EMPTY);
    }

    private static boolean present(ServerPlayer p,LivingEntity actor,Audience turn){
        return p.level().getGameTime()<=turn.expiry() && p.containerMenu==p.inventoryMenu
            && p.isAlive() && !p.isSpectator() && p.level()==actor.level()
            && !actor.isRemoved() && actor.isAlive() && actor.distanceToSqr(p)<=36;
    }
    public static boolean inConversation(ServerPlayer player){
        Audience a=player.getAttached(SESSION);
        var actor=a==null?null:a.actor(player);
        return actor!=null && listening(player,actor) && player.hasLineOfSight(actor);
    }

    public static boolean listening(ServerPlayer visitor,LivingEntity speaker){
        Audience a=visitor.getAttached(SESSION);
        if(a==null || !a.uuid.equals(speaker.getUUID()) || a.id!=speaker.getId() || !present(visitor,speaker,a))return false;
        var group=speaker.getAttached(LISTENERS);
        return group!=null && group.current(visitor.getUUID(),a);
    }

    private static void dismiss(ServerPlayer p,Audience turn){
        if(p.getAttached(SESSION)!=turn)return;
        answer(p,new Reply(turn.offer(),CLOSE));
        ConversationEnd.send(p,turn);
    }
    private static void interrupt(LivingEntity actor){
        if(actor instanceof ServerPlayer visitor){
            var turn=visitor.getAttached(SESSION);
            if(turn!=null)dismiss(visitor,turn);
        }
        if(!(actor.level() instanceof ServerLevel level) || !actor.hasAttached(LISTENERS))return;
        // Detach the old audience before any leave hook can start a
        // different visit. Late replies can no longer select a route.
        var group=actor.removeAttached(LISTENERS);
        if(group!=null)group.turns.forEach((id,turn)->{
            var guest=level.getServer().getPlayerList().getPlayer(id);
            if(guest!=null)dismiss(guest,turn);
        });
    }

    private static @Nullable Speaker speaker(LivingEntity entity){
        if(entity instanceof dev.wildercord.world.sites.oathhold.OathholdCitizen citizen){
            if(citizen.stand()!=null)return new dev.wildercord.world.sites.oathhold.TerraceVoice(citizen);
            if(citizen.fighter()!=null)return new dev.wildercord.world.sites.oathhold.SandVoice(citizen);
            if(citizen.gateCrew()!=null)return new dev.wildercord.world.sites.oathhold.FisherVoice(citizen);
            if(citizen.underCarp()!=null)return new dev.wildercord.world.sites.oathhold.WillowVoices(citizen);
            if(citizen.atSill()!=null)return new dev.wildercord.world.sites.oathhold.OverTheSill(citizen);
            if(citizen.atBench()!=null)return new dev.wildercord.world.sites.oathhold.WorkbenchTalk(citizen);
            if(citizen.atSteamer()!=null)return new dev.wildercord.world.sites.oathhold.LunchVoices(citizen);
            if(citizen.atFairDesk()!=null)return new dev.wildercord.world.sites.oathhold.LeafVoices(citizen);
            if(citizen.atExhibit()!=null)return new dev.wildercord.world.sites.oathhold.LuggageVoice(citizen);
            if(citizen.firstBell()!=null)return new dev.wildercord.world.sites.oathhold.RunnerVoice(citizen);
            if(citizen.curio()!=null)return new dev.wildercord.world.sites.oathhold.CurioVoice(citizen);
            if(citizen.fieldHand()!=null)return new dev.wildercord.world.sites.oathhold.Understory(citizen);
        if(citizen.tilt()!=null)return new dev.wildercord.world.sites.oathhold.TiltVoice(citizen);
            if(citizen.pond()!=null)return new dev.wildercord.world.sites.oathhold.FishmongerVoice(citizen);
            if(citizen.glass()!=null)return new dev.wildercord.world.sites.oathhold.CutterVoice(citizen);
        if(citizen.rig()!=null)return new dev.wildercord.world.sites.oathhold.RiggerVoice(citizen);
        if(citizen.yard()!=null)return new dev.wildercord.world.sites.oathhold.YardVoice(citizen);
            if(citizen.puppets()!=null)return new dev.wildercord.world.sites.oathhold.PennyVoice(citizen);
            if(citizen.artisan()!=null)return new dev.wildercord.world.sites.oathhold.CraneVoice(citizen);
            if(citizen.performer()!=null)return new dev.wildercord.world.sites.oathhold.FeatherVoice(citizen);
        if(citizen.rider()!=null)return new dev.wildercord.world.sites.oathhold.OutriderVoice(citizen);
            if(citizen.founder()!=null)return new dev.wildercord.world.sites.oathhold.FounderVoice(citizen);
            if(citizen.watch()!=null)return new dev.wildercord.world.sites.oathhold.WatchVoice(citizen);
            if(citizen.relay()!=null)return new dev.wildercord.world.sites.oathhold.RelayVoice(citizen);
            if(citizen.standard()!=null)return new dev.wildercord.world.sites.oathhold.SunVoice(citizen);
            if(citizen.kitchen()!=null)return new dev.wildercord.world.sites.oathhold.KitchenVoice(citizen);
            if(citizen.atMarket()!=null)return new dev.wildercord.world.sites.oathhold.AuctionVoice(citizen);
            if(citizen.delivery()!=null)return new dev.wildercord.world.sites.oathhold.RunnersCall(citizen);
            if(citizen.guildHand()!=null)return new dev.wildercord.world.sites.oathhold.SquareVoice(citizen);
            if(citizen.ward()!=null)return new dev.wildercord.world.sites.oathhold.WardVoice(citizen);
            if(citizen.buttonMaker()!=null)return new dev.wildercord.world.sites.oathhold.ButtonVoice(citizen);
            if(citizen.ringRunner()!=null)return new dev.wildercord.world.sites.oathhold.RingVoice(citizen);
            if(citizen.rail()!=null)return new dev.wildercord.world.sites.oathhold.RailVoice(citizen);
            if(citizen.atCourt()!=null)return new dev.wildercord.world.sites.oathhold.CourtVoice(citizen);
            if(citizen.baker()!=null)return new dev.wildercord.world.sites.oathhold.RamVoice(citizen);
            if(citizen.bellCrew()!=null)return new dev.wildercord.world.sites.oathhold.DiverVoice(citizen);
            if(citizen.stevedore()!=null)return new dev.wildercord.world.sites.oathhold.WharfVoice(citizen);
            if(citizen.washer()!=null)return new dev.wildercord.world.sites.oathhold.WashVoice(citizen);
            if(citizen.wingMaker()!=null)return new dev.wildercord.world.sites.oathhold.MakerVoice(citizen);
            if(citizen.courierPost()!=null)return new dev.wildercord.world.sites.oathhold.CourierVoice(citizen);
            if(citizen.boatwatch()!=null)return new dev.wildercord.world.sites.oathhold.MooringVoice(citizen);
            if(citizen.lamplighter()!=null)return new dev.wildercord.world.sites.oathhold.LoftVoice(citizen);
            if(citizen.gardener()!=null)return new dev.wildercord.world.sites.oathhold.GardenVoice(citizen);
            if(citizen.chorus()!=null)return new dev.wildercord.world.sites.oathhold.ChorusVoice(citizen);
            if(citizen.barrow()!=null)return new dev.wildercord.world.sites.oathhold.BarrowVoice(citizen);
            if(citizen.runner()!=null)return new dev.wildercord.world.sites.oathhold.TrayVoice(citizen);
            if(citizen.crewSeat()!=null)return new dev.wildercord.world.sites.oathhold.CrewVoice(citizen);
            if(citizen.listener()!=null)return new dev.wildercord.world.sites.oathhold.EchoVoice(citizen);
            if(citizen.mask()!=null)return new dev.wildercord.world.sites.oathhold.MasqueVoice(citizen);
            if(citizen.atBoats())return new dev.wildercord.world.sites.oathhold.CanalVoice(citizen);
            if(citizen.glassworker())return new dev.wildercord.world.sites.oathhold.GlassVoice(citizen);
            if(citizen.byTram())return new dev.wildercord.world.sites.oathhold.SwanVoice(citizen);
            if(citizen.atGames())return new dev.wildercord.world.sites.oathhold.GamesVoice(citizen);
            if(citizen.eyewitness())return new dev.wildercord.world.sites.oathhold.DawnVoice(citizen);
            if(citizen.errand()!=null)return new dev.wildercord.world.sites.oathhold.WindowVoice(citizen);
            return citizen.personalVoice();
        }
        if(entity instanceof SectMember pupil)return new SectVoice(pupil);
        if(entity instanceof net.minecraft.world.entity.npc.villager.Villager priest
                && priest.entityTags().contains(dev.wildercord.content.SacredPigQuest.PRIEST_TAG))return new Pella(priest);
        return RoadVoice.find(entity);
    }

    /** A scent search can locate a speaker. It cannot answer for the
     * visitor, reveal a page or mark the speaker as already visited. */
    public static boolean unheard(ServerPlayer visitor,LivingEntity who){
        if(who==visitor || who.isRemoved() || !who.isAlive() || who.level()!=visitor.level() || who.isInvisibleTo(visitor))return false;
        var voice=speaker(who);
        // Keep scent searches on the authored stops of the route.
        return voice!=null && !(voice instanceof dev.wildercord.world.sites.oathhold.AboutTown)
            && book(visitor).find(voice.key())==0;
    }

    private static boolean near(ServerPlayer player,LivingEntity entity){
        return player.level()==entity.level() && player.isAlive() && !player.isSpectator()
            && !entity.isRemoved() && entity.isAlive() && entity.distanceToSqr(player)<=36
            && player.hasLineOfSight(entity);
    }

    public static boolean greet(ServerPlayer player,LivingEntity entity){
        var narrator=speaker(entity);
        if(narrator==null || !near(player,entity) || !narrator.admits(player))return false;
        var previous=player.getAttached(SESSION);
        if(previous!=null){
            dismiss(player,previous);
            // A leave hook may already have opened a fresh turn.
            if(player.hasAttached(SESSION))return true;
            narrator=speaker(entity);
            if(narrator==null || !near(player,entity) || !narrator.admits(player))return false;
        }
        show(player,entity,narrator,INTRO,true);
        return true;
    }

    private static void show(ServerPlayer player,LivingEntity entity,Speaker narrator,int route,boolean first){
        VisitorBook book=book(player);
        Page page=narrator.page(player,route,book);
        if(player.hasAttached(SESSION))return;
        String address=narrator.key();
        if(page.remember()>0)player.setAttached(BOOK,book.with(address,page.remember()));
        offer(player,entity,narrator,page,address,first);
    }

    private static void offer(ServerPlayer player,LivingEntity entity,Speaker narrator,Page page,String address,boolean first){
        long offer=player.getRandom().nextLong();
        var menu=page.menu();
        var turn=new Audience(offer,entity.getId(),entity.getUUID(),entity.level().dimension(),
            player.level().getGameTime()+TIMEOUT,address,narrator.context(),menu.stream().map(Choice::next).toList());
        player.setAttached(SESSION,turn);
        entity.getAttachedOrCreate(LISTENERS,Listeners::new).join(player.getUUID(),turn);
        narrator.listen(player,first,false);
        if(player.getAttached(SESSION)!=turn)return;
        var packet=new Say(entity.getId(),offer,first,narrator.place(),page.words(),
            menu.stream().map(Choice::text).toList(),narrator.meters(player));
        if(ServerPlayNetworking.canSend(player,Say.TYPE))ServerPlayNetworking.send(player,packet);
        else BedrockConversation.show(player,entity,packet,FolkTalk::answer);
        if(player.getAttached(SESSION)==turn)narrator.afterPageOffer(player,page);
    }

    private static void answer(ServerPlayer player,Reply reply){
        Audience visit=player.getAttached(SESSION);
        if(visit==null || !visit.accepts(reply.offer(),reply.choice()))return;
        resolve(player,reply,visit);
        // Rejection (e.g. the door just shut) produces no next page.
        // Do not echo a voluntary close or cancel an accepted route.
        if(reply.choice()!=CLOSE && !player.hasAttached(SESSION))ConversationEnd.send(player,visit);
    }

    private static void resolve(ServerPlayer player,Reply reply,Audience visit){
        // Consume before the bridge callback or the speaker's leave
        // hook. Neither can close the same offer a second time.
        player.removeAttached(SESSION);
        BedrockConversation.dismiss(player);
        var entity=visit.actor(player);
        if(entity==null)return;
        var group=entity.getAttached(LISTENERS);
        var release=group==null?Release.MISSING:group.leave(player.getUUID(),visit);
        // A disconnected player object can outlive a replacement with
        // the same UUID. Its old leave hook would release the new seat.
        if(release==Release.REPLACED)return;
        if(release==Release.OWN && group.empty())entity.removeAttached(LISTENERS);
        var narrator=speaker(entity);
        if(narrator==null)return;
        if(reply.choice()==CLOSE || release!=Release.OWN || !present(player,entity,visit)
            || !player.hasLineOfSight(entity) || !narrator.admits(player)){
            narrator.listen(player,false,true);
            return;
        }
        // The same body can now be working a different desk. Never
        // send its visitor's answer to that desk. With the same speaker
        // but a changed story, wait for a deliberate request to catch up.
        // Even an automatic INTRO could spend a favour or start a scene.
        switch(visit.response(narrator.key(),narrator.context())){
            case ANSWER -> show(player,entity,narrator,visit.routes().get(reply.choice()),false);
            case REFRESH -> offer(player,entity,narrator,Page.catchUp(),visit.address(),false);
            case WITHDRAW -> {
                narrator.listen(player,false,true);
                if(!player.hasAttached(SESSION))player.sendSystemMessage(Component.translatableWithFallback(
                    "talk.wildercord.moved_on","The conversation has moved on. Speak to them again to catch up."));
            }
        }
    }
}
