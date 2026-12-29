package dev.wildercord.bedrock;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.wildercord.Wildercord;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.Speech;
import dev.wildercord.folk.Utterance;
import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.IntConsumer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

/**
 * A transport for the current visitor's existing FolkTalk offer. No route IDs, story
 * state or authorisation are carried by commands or forms. Only an explicit greeting
 * opens a form. Overheard lines use the existing private subtitle fallback.
 */
public final class BedrockConversation {
    private BedrockConversation(){}

    // Neither of these follows a visitor through death or a new connection.
    private static final class Session {
        static final AttachmentType<Pending> PAGE=AttachmentRegistry.create(Wildercord.id("visitor_choices"),b->{});
        static final AttachmentType<Playback> VOICE=AttachmentRegistry.create(Wildercord.id("visitor_audio"),b->{});
        static final AttachmentType<Boolean> TEXT=AttachmentRegistry.create(Wildercord.id("visitor_text"),b->{});
        static final AttachmentType<Playback> CAPTION=AttachmentRegistry.create(Wildercord.id("visitor_caption"),b->{});
        static void init(){}
    }
    // Packet translation may run off-thread. Only read an immutable connection
    // preference there, never a player's attachments or level data.
    private static final java.util.Set<ServerGamePacketListenerImpl> PLAIN=java.util.concurrent.ConcurrentHashMap.newKeySet();
    static void init(){
        Session.init();
        dev.wildercord.net.ServerDisconnects.register((handler,server)->{
            PLAIN.remove(handler);
            dismiss(handler.player);
        });
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPED.register(s->PLAIN.clear());
    }

    public static void dismiss(ServerPlayer p){
        var page=p.getAttached(Session.PAGE);
        if(page!=null)finish(p,page,0);
    }

    record Turn(UUID owner,UUID speaker,int entity,long offer,int count,long expires,int injured) {
        String ticket(){return Long.toUnsignedString(offer,36);}
        String command(int number){return "/wc reply "+ticket()+" "+number;}
        boolean accepts(UUID visitor,String token,int number){
            return owner.equals(visitor) && ticket().equals(token) && number>=0 && number<=count;
        }
        boolean current(UUID actor,int id,long now,int hurt,boolean inConversation){
            return speaker.equals(actor) && entity==id && now<=expires && injured==hurt && inConversation;
        }
        // Form buttons run from 0 to count (Leave). Commands use 1..count and 0 to leave.
        int button(int index){return index<0 || index>count?-1:index==count?0:index+1;}
    }
    private record Prompt(String title,String location,String words,String stats,List<String> choices){}
    private record Pending(Turn turn,Prompt view,BiConsumer<ServerPlayer,FolkTalk.Reply> answer){}

    static String meters(int value){
        if(value==0)return "";
        return "Food "+(value&127)+"  Energy "+(value>>7&127)+"  Strength "+(value>>14&127)+"  Affinity "+(value>>21&127);
    }

    private static String plain(Component value){
        // Dedicated servers cannot rely on a modded client language table.
        return ChatFormatting.stripFormatting(BedrockTextTranslator.translate(value).getString()).strip();
    }

    public static void show(ServerPlayer visitor,LivingEntity actor,FolkTalk.Say page,
                            BiConsumer<ServerPlayer,FolkTalk.Reply> answer){
        var turn=new Turn(visitor.getUUID(),actor.getUUID(),page.id(),page.offer(),page.answers().size(),
            visitor.level().getGameTime()+FolkTalk.TIMEOUT,visitor.getLastHurtByMobTimestamp());
        var prompt=new Prompt(plain(actor.getName()),plain(page.place()),plain(page.words()),meters(page.meters()),
            page.answers().stream().map(BedrockConversation::plain).toList());
        display(visitor,new Pending(turn,prompt,answer));
    }

    private static void display(ServerPlayer visitor,Pending current){
        visitor.setAttached(Session.PAGE,current);
        if(!visitor.hasAttached(Session.TEXT) && BedrockPlayers.isBedrock(visitor)){
            MinecraftServer server=visitor.level().getServer();
            UUID who=visitor.getUUID();
            // A response may originate on a proxy thread or after a reconnect. Never
            // retain the ServerPlayer or act on a replacement connection's page.
            IntConsumer result=button->server.execute(()->{
                var player=server.getPlayerList().getPlayer(who);
                if(player==null || player.getAttached(Session.PAGE)!=current)return;
                int number=current.turn.button(button);
                if(number<0){
                    if(live(player,current))text(player,current);
                    else finish(player,current,0);
                    return;
                }
                finish(player,current,number);
            });
            try{
                if(Forms.open(who,current.view,result))return;
            }catch(LinkageError | RuntimeException ignored){
                // Geyser may run on a proxy without exposing Cumulus on this server.
            }
        }
        text(visitor,current);
    }

    // Some Cumulus versions report INVALID followed by CLOSED for a single
    // malformed response. Keep the text fallback live in that case.
    static IntConsumer firstReply(IntConsumer receive){
        var sent=new java.util.concurrent.atomic.AtomicBoolean();
        return button->{if(sent.compareAndSet(false,true))receive.accept(button);};
    }

    /** Keep all references to the optional APIs off the regular class loading path. */
    private static final class Forms {
        static boolean open(UUID who,Prompt page,IntConsumer receive){
            var result=firstReply(receive);
            var builder=org.geysermc.cumulus.form.SimpleForm.builder()
                .title(page.title).content(page.location+"\n\n"+page.words+(page.stats.isEmpty()?"":"\n\n"+page.stats));
            for(String choice:page.choices)builder.button(choice);
            var form=builder.button("Leave")
                .validResultHandler(r->result.accept(r.clickedButtonId()))
                .closedResultHandler(()->result.accept(page.choices.size()))
                .invalidResultHandler(()->result.accept(-1)).build();
            if(BedrockBridge.isFloodgateLoaded()){
                try{
                    var api=org.geysermc.floodgate.api.FloodgateApi.getInstance();
                    if(api!=null && api.sendForm(who,form))return true;
                }catch(LinkageError | RuntimeException ignored){}
            }
            if(BedrockBridge.isGeyserLoaded()){
                var api=org.geysermc.geyser.api.GeyserApi.api();
                var player=api==null?null:api.connectionByUuid(who);
                return player!=null && player.sendForm(form);
            }
            return false;
        }
    }

    private static void text(ServerPlayer p,Pending offer){
        Prompt page=offer.view;
        var message=Component.literal(page.title+"  ·  "+page.location).withStyle(ChatFormatting.GOLD);
        var voice=p.getAttached(Session.CAPTION);
        if(voice==null || !voice.sameCaption(offer.turn.speaker,page.words,p.level().getGameTime()))
            message.append(Component.literal("\n"+page.words).withStyle(ChatFormatting.WHITE));
        if(!page.stats.isEmpty())message.append(Component.literal("\n"+page.stats).withStyle(ChatFormatting.GRAY));
        message.append(Component.literal("\n/wc reply "+offer.turn.ticket()+" <number>").withStyle(ChatFormatting.DARK_AQUA));
        for(int i=1;i<=page.choices.size();i++)message.append(option(offer.turn,i,page.choices.get(i-1)));
        p.sendSystemMessage(message.append(option(offer.turn,0,"Leave")));
    }

    private static Component option(Turn turn,int number,String label){
        return Component.literal("\n"+number+". "+label).withStyle(s->s
            .withColor(number==0?ChatFormatting.GRAY:ChatFormatting.AQUA)
            .withClickEvent(new ClickEvent.RunCommand(turn.command(number))));
    }

    static int presentation(ServerPlayer visitor,boolean textOnly){
        if(textOnly)visitor.setAttached(Session.TEXT,Boolean.TRUE);
        else visitor.removeAttached(Session.TEXT);
        visitor.sendSystemMessage(Component.literal(textOnly?"Replies will appear in private chat.":
            "Replies will use buttons when available.").withStyle(ChatFormatting.AQUA));
        return visitor.hasAttached(Session.PAGE)?resume(visitor):1;
    }

    static boolean plain(ServerPlayer p){return p.connection!=null && PLAIN.contains(p.connection);}
    static int cues(ServerPlayer p,boolean plain){
        if(!BedrockPlayers.isBedrock(p) || p.connection==null || p.hasDisconnected()){
            p.sendSystemMessage(Component.literal("These sound options are available on Bedrock."));
            return 0;
        }
        if(plain){
            PLAIN.add(p.connection);
            var voice=p.getAttached(Session.VOICE);
            if(voice!=null)hush(p,voice.cue);
        }else PLAIN.remove(p.connection);
        p.sendSystemMessage(Component.literal(plain?"Vanilla guard and sparring sounds. Speech uses captions.":
            "Pack sounds and recorded lines enabled.").withStyle(ChatFormatting.AQUA));
        return 1;
    }

    enum Material {
        PLATE, LINK, LEATHER, GRIP, RING, BIND, BOARD, STEP, PLANT, AIR, HIT, BUMP, BREAK, STONE, GRAIN, GRIT, RIM, SLAB, SPARK, CURRENT, ROOT, RETURN;
        SoundEvent sound(){
            return switch(this){
                case PLATE->SoundEvents.ARMOR_EQUIP_IRON.value();
                case LINK->SoundEvents.ARMOR_EQUIP_CHAIN.value();
                case LEATHER->SoundEvents.ARMOR_EQUIP_LEATHER.value();
                case GRIP->SoundEvents.CHAIN_PLACE;
                case RING->SoundEvents.CHAIN_HIT;
                case BIND->SoundEvents.GRINDSTONE_USE;
                case BOARD->SoundEvents.SHIELD_BLOCK.value();
                case STEP->SoundEvents.CHAIN_STEP;
                case PLANT->SoundEvents.IRON_GOLEM_STEP;
                case AIR->SoundEvents.PLAYER_ATTACK_SWEEP;
                case HIT->SoundEvents.PLAYER_ATTACK_STRONG;
                case BUMP->SoundEvents.PLAYER_ATTACK_KNOCKBACK;
                case BREAK->SoundEvents.CHAIN_BREAK;
                case STONE->SoundEvents.STONE_HIT;
                case GRAIN->SoundEvents.WOOD_HIT;
                case GRIT->SoundEvents.GRAVEL_HIT;
                case SLAB->SoundEvents.STONE_BREAK;
                case SPARK->SoundEvents.LIGHTNING_BOLT_IMPACT;
                case CURRENT->SoundEvents.BOAT_PADDLE_WATER;
                case ROOT->SoundEvents.ROOTED_DIRT_BREAK;
                case RETURN->SoundEvents.TRIDENT_RETURN;
                case RIM->SoundEvents.ARMOR_EQUIP_LEATHER.value();
            };
        }
    }

    static Material substitute(String path){
        return switch(path){
            case "duelist_knight_windup","duelist_challenge","yard_plates","yard_draw"->Material.PLATE;
            case "duelist_knight_ambient","yard_loose","yard_pressure"->Material.LINK;
            case "duelist_bow","duelist_yield","yard_seat"->Material.LEATHER;
            case "duelist_sheathe","yard_grip"->Material.GRIP;
            case "duelist_clash","yard_tap","yard_glance"->Material.RING;
            case "yard_bind","yard_scrape_metal"->Material.BIND;
            case "yard_scrape_wood"->Material.GRAIN;
            case "yard_scrape_stone"->Material.STONE;
            case "yard_scrape_soil"->Material.GRIT;
            case "yard_fault"->Material.SLAB;
            case "yard_conductor"->Material.SPARK;
            case "yard_undertow"->Material.CURRENT;
            case "yard_bloom"->Material.ROOT;
            case "yard_rewind"->Material.RETURN;
            case "yard_lever"->Material.RIM;
            case "shield_block","yard_shield","yard_stop"->Material.BOARD;
            case "duelist_knight_step","yard_pivot","yard_turn"->Material.STEP;
            case "yard_plant"->Material.PLANT;
            case "yard_swing","yard_thrust","yard_cut","yard_rise",
                 "yard_pass_light","yard_pass_heavy","yard_pass_point"->Material.AIR;
            case "duelist_knight_hurt","aura_awaken_steel"->Material.HIT;
            case "yard_check"->Material.BUMP;
            case "duelist_knight_death"->Material.BREAK;
            default->null;
        };
    }

    public static Holder<SoundEvent> sound(ServerPlayer p,Holder<SoundEvent> original){
        if(original!=null && plain(p)){
            Identifier id=original.value().location();
            if("wildercord".equals(id.getNamespace())){
                Material cue=substitute(id.getPath());
                if(cue!=null)return net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.wrapAsHolder(cue.sound());
            }
        }
        return BedrockMappings.translateSound(original);
    }

    static LiteralArgumentBuilder<CommandSourceStack> replyCommand(){
        return literal("reply").then(argument("turn",StringArgumentType.word()).suggests((ctx,b)->{
            if(ctx.getSource().getEntity() instanceof ServerPlayer p){
                var page=p.getAttached(Session.PAGE);
                if(page!=null && live(p,page))b.suggest(page.turn.ticket());
            }
            return b.buildFuture();
        }).then(argument("number",IntegerArgumentType.integer(0,6)).executes(ctx->reply(
            ctx.getSource().getPlayerOrException(),StringArgumentType.getString(ctx,"turn"),
            IntegerArgumentType.getInteger(ctx,"number")))));
    }

    static int reply(ServerPlayer p,String ticket,int index){
        var page=p.getAttached(Session.PAGE);
        if(page==null || !page.turn.accepts(p.getUUID(),ticket,index))return stale(p);
        return finish(p,page,index);
    }

    static int resume(ServerPlayer p){
        var page=p.getAttached(Session.PAGE);
        if(page==null)return stale(p);
        if(!live(p,page)){finish(p,page,0);return stale(p);}
        // Invalidate this form's callbacks without choosing a route or replaying a scene.
        display(p,new Pending(page.turn,page.view,page.answer));
        return 1;
    }

    private static int stale(ServerPlayer p){
        p.sendSystemMessage(Component.literal("That turn has passed. Try /wc talk or speak to them again.")
            .withStyle(ChatFormatting.GRAY));
        return 0;
    }

    private static boolean live(ServerPlayer p,Pending page){
        if(p.hasDisconnected() || p.containerMenu!=p.inventoryMenu || !p.getUUID().equals(page.turn.owner))return false;
        var actor=p.level().getEntity(page.turn.entity);
        return actor!=null && page.turn.current(actor.getUUID(),actor.getId(),p.level().getGameTime(),
            p.getLastHurtByMobTimestamp(),FolkTalk.inConversation(p));
    }

    private static int finish(ServerPlayer visitor,Pending page,int number){
        if(visitor.getAttached(Session.PAGE)!=page)return 0;
        boolean current=number==0 || live(visitor,page);
        visitor.removeAttached(Session.PAGE);
        // Consume once before the server can synchronously send a new offer. FolkTalk
        // rechecks the actor, permission, turn context and route on the main thread.
        page.answer.accept(visitor,new FolkTalk.Reply(page.turn.offer,current?number-1:FolkTalk.CLOSE));
        return current?1:stale(visitor);
    }

    static void tick(MinecraftServer server){
        for(var p:server.getPlayerList().getPlayers()){
            if(p.connection==null)continue;
            if(p.hasAttached(Session.CAPTION))p.removeAttached(Session.CAPTION);
            var page=p.getAttached(Session.PAGE);
            if(page!=null && (p.tickCount&3)==0 && !live(p,page))finish(p,page,0);
            var voice=p.getAttached(Session.VOICE);
            if(voice!=null)update(p,voice);
        }
    }

    // One foreground line per recipient. Never broadcast an NPC's private answer
    // into the level. Cues arriving after their start are caption-only, since
    // vanilla sound packets cannot seek into the middle of a recording.
    record Playback(UUID recipient,Utterance cue,Speech.Line line,boolean started){
        long end(){return cue.start()+line.ticks();}
        Identifier sound(){
            return Identifier.withDefaultNamespace(BedrockMappings.toBedrockSoundKey("wildercord",line.event()));
        }
        boolean sameCaption(UUID actor,String words,long now){
            return cue.volume()==Utterance.PRIVATE && actor.equals(cue.actor()) &&
                cue.start()==now+3 && words.equals(line.words());
        }
        boolean available(long now){
            return line.duration()>0 && line.key().equals(cue.key()) && cue.volume()>=Utterance.QUIET
                && cue.volume()<Utterance.STOP && now<=cue.start() && cue.start()-now<=3;
        }
        boolean mayReplace(Playback prior,long now){
            return available(now) && (prior==null || now>=prior.end() ||
                cue.supersedes(prior.cue) || cue.volume()>prior.cue.volume());
        }
        boolean admits(UUID player,int id,double distanceSquared,boolean visible){
            if(cue.volume()==Utterance.PRIVATE && cue.listener()!=id)return false;
            return recipient.equals(player) && cue.audience(player,recipient,distanceSquared,visible);
        }
        float gain(){
            return switch(cue.volume()){
                case Utterance.QUIET->.5F;
                case Utterance.STREET->.91F;
                case Utterance.CALL->1.2F;
                default->.8F;
            };
        }
    }

    public static void hear(ServerPlayer p,LivingEntity actor,Utterance cue,Speech.Line line){
        if(p.connection==null || Speech.get(cue.key())!=line ||
            !cue.matches(actor.getUUID(),actor.getId()) || actor.level()!=p.level())return;
        var voice=new Playback(p.getUUID(),cue,line,false);
        if(cue.volume()==Utterance.PRIVATE && cue.listener()==p.getId())p.setAttached(Session.CAPTION,voice);
        if(!BedrockPlayers.isBedrock(p) || plain(p))return;
        var prior=p.getAttached(Session.VOICE);
        if(!voice.mayReplace(prior,p.level().getGameTime()) || !audible(p,actor,voice))return;
        if(prior!=null)hush(p,prior.cue);
        p.setAttached(Session.VOICE,voice);
    }

    private static boolean audible(ServerPlayer p,LivingEntity actor,Playback voice){
        return p.isAlive() && !p.hasDisconnected() && actor.isAlive() && !actor.isRemoved() && !actor.isInvisibleTo(p)
            && voice.admits(p.getUUID(),p.getId(),p.distanceToSqr(actor),p.hasLineOfSight(actor));
    }

    private static void update(ServerPlayer p,Playback voice){
        long now=p.level().getGameTime();
        if(now>=voice.end()){p.removeAttached(Session.VOICE);return;}
        if(now<voice.cue.start() || voice.started && (p.tickCount&3)!=0)return;
        if(!(p.level().getEntity(voice.cue.id()) instanceof LivingEntity actor)
            || !actor.getUUID().equals(voice.cue.actor()) || !audible(p,actor,voice)){
            hush(p,voice.cue);
            return;
        }
        if(voice.started)return;
        if(now!=voice.cue.start()){p.removeAttached(Session.VOICE);return;}
        // Use the exact dot-key from the exported pack for both play and stop.
        // This also keeps Java registry IDs off the wire.
        var sound=Holder.direct(SoundEvent.createVariableRangeEvent(voice.sound()));
        p.connection.send(new ClientboundSoundPacket(sound,SoundSource.VOICE,actor.getX(),actor.getEyeY(),
            actor.getZ(),voice.gain(),1F,voice.cue.start()));
        p.setAttached(Session.VOICE,new Playback(voice.recipient,voice.cue,voice.line,true));
    }

    public static void hush(ServerPlayer p,Utterance cue){
        var voice=p.getAttached(Session.VOICE);
        if(voice==null || !voice.cue.equals(cue))return;
        p.removeAttached(Session.VOICE);
        if(voice.started && p.connection!=null && !p.hasDisconnected())
            p.connection.send(new ClientboundStopSoundPacket(voice.sound(),SoundSource.VOICE));
    }
}
