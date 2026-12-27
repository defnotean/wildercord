package dev.wildercord.world.sites.oathhold;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.compat.McEntities;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.SeventhPane.valid;
import static dev.wildercord.world.sites.oathhold.LostSoundings.*;
import static net.minecraft.commands.Commands.literal;
import static net.minecraft.world.level.levelgen.structure.BuiltinStructures.*;

/** A personal salvage log. The paper and the three cuts can be found
 * in either order. Everyone can dive together, even after a settlement.
 * Only a verified structure start can give the ray a destination. */
public final class SoundingBook {
    private SoundingBook(){}
    private static final int AIR=3*60*20;
    private static final class Data {
        static final AttachmentType<Integer> LOG=AttachmentRegistry.create(Wildercord.id("salvage_book"),
            b->b.persistent(Codec.intRange(0,1023)).copyOnDeath()
                .syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Search> LOOK=AttachmentRegistry.create(Wildercord.id("ray_search"),b->{});
        static final AttachmentType<Long> AGAIN=AttachmentRegistry.create(Wildercord.id("ray_rest"),
            b->b.persistent(Codec.LONG).copyOnDeath());
        static final AttachmentType<BlockPos> COURSE=AttachmentRegistry.create(Wildercord.id("ray_course"),
            b->b.syncWith(BlockPos.STREAM_CODEC,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Long> BELL=AttachmentRegistry.create(Wildercord.id("salvage_strike"),
            b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }

    public static int log(Player p){return p.getAttachedOrElse(Data.LOG,0);}
    public static BlockPos bearing(Player p){return p.getAttached(Data.COURSE);}
    public static long bell(Player p){return p.getAttachedOrElse(Data.BELL,-4000L);}
    public static boolean searching(Player p){return p.getAttached(Data.LOOK)!=null;}
    public static boolean free(int n){return (n&768)==768;}
    public static boolean settled(int n,int s){return (n&filed(s))!=0;}
    public static int count(int n,int s){return Integer.bitCount(n&group(s));}

    static int ashore(int n,int s){
        return n|shore(s)|(count(n,s)==3?filed(s):0);
    }
    static int recover(int n,Find f){
        return (n&shore(f.side()))!=0?n|f.mask():n;
    }
    public static Find nearest(int n,int s,BlockPos pos){
        Find next=null;
        double best=Double.MAX_VALUE;
        for(var f:FINDS)if(f.side()==s && (n&f.mask())==0){
            double d=pos.distSqr(f.at());
            if(d<best){best=d;next=f;}
        }
        return next;
    }
    public static BlockPos pier(int s,BlockPos local){
        return key(s,Math.abs(local.getZ())>=TideLanding.MID);
    }
    public static String answer(int s){
        return s<0?"Nell warms the scraps over her lamp. On the back, a passenger list in lemon juice. Linn is the last name. Her mother kept writing until the water reached her hand.":
            "Cail puts the three links on the bench. ‘I saw the sleeve of a red coat in the scuppers. I took the saw to my own chain. I'd do it again.’";
    }
    static InteractionResult touch(ServerPlayer p,BlockPos pos,BlockState state){
        if(!p.getMainHandItem().isEmpty() || p.level().dimension()!=Level.OVERWORLD ||
            !pos.closerToCenterThan(p.position(),6))return InteractionResult.PASS;
        var h=WingForge.city(p);
        if(h==null)return InteractionResult.PASS;
        var q=pos.subtract(h);
        int side=bank(q);
        int before=log(p);
        if(side!=0 && state.is(control(side))){
            if(!valid(p) || !p.level().getBlockState(pos.below()).is(Blocks.GOLD_BLOCK) ||
                !p.level().getBlockState(pos.offset(-2,-2,0)).is(Blocks.SEA_LANTERN))return InteractionResult.FAIL;
            int after=ashore(before,side);
            if(after!=before)p.setAttached(Data.LOG,after);
            if(!settled(before,side) && settled(after,side)){
                boolean last=free(after);
                int xp=last?220:90;
                p.giveExperiencePoints(xp);
                McEntities.placeItemBackInInventory(p,new ItemStack(Items.NAUTILUS_SHELL,4));
                say(p,answer(side));
                say(p,"The Cut Chain   ·   4 nautilus shells   ·   "+xp+" XP");
                if(last){
                    say(p,"Linn rolls up her sleeve. The red wool fits. A ray comes up between you. ‘She can take you farther than I ever went.’");
                    say(p,"/adventurer dive wreck, ruins or monument. For a Heart of the Sea try the little boat on the middle pier.");
                    say(p,Lifeline.qualified(Lifeline.record(p))?
                        "Linn ties the sleeve to your line. Swimmers now get 45 seconds of air.":
                        "Follow the south quay east to Kingfisher House. Ask Wren to teach you the Lifeline.");
                }else say(p,side<0?"Find the diving bell by the red crane south of the pier.":"Find the glass tower north of the pier.");
                p.level().playSound(null,pos,SoundEvents.PLAYER_LEVELUP,SoundSource.PLAYERS,.54F,1.21F);
            }else{
                p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING,AIR,0,false,false,true));
                p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,AIR,0,false,false,true));
                if(settled(after,side)){
                    say(p,"The bell fills with air. Three minutes to explore.");
                    guide(p);
                }else{
                    say(p,"Three minutes of air and clear sight. Follow the bright trail below. Touch three pearls with your hand empty.");
                    direction(p,after,side,h);
                }
                p.level().playSound(null,pos,SoundEvents.BELL_BLOCK,SoundSource.BLOCKS,.45F,side<0?1.38F:.86F);
            }
            p.setAttached(Data.BELL,(p.level().getGameTime()<<2)|(side>0?2L:0L)|(Math.abs(q.getZ())>60?1L:0L));
            p.level().sendParticles(ParticleTypes.END_ROD,pos.getX()+.5,pos.getY()+1.31,pos.getZ()+.5,13,.27,.14,.27,.047);
            return InteractionResult.SUCCESS_SERVER;
        }
        if(!state.is(Blocks.PEARLESCENT_FROGLIGHT))return InteractionResult.PASS;
        for(var f:FINDS)if(q.equals(f.at())){
            if(!valid(p) || !p.level().getBlockState(pos.below()).is(Blocks.GOLD_BLOCK))return InteractionResult.FAIL;
            int s=f.side();
            if((before&shore(s))==0){
                say(p,"Take a breath at the diving bell on the steps above. "+pier(s,q).offset(h).toShortString());
                return InteractionResult.SUCCESS_SERVER;
            }
            int n=recover(before,f);
            if(n!=before){
                p.setAttached(Data.LOG,n);
                p.level().playSound(null,pos,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.BLOCKS,.82F,.88F+count(n,s)*.193F);
                p.level().sendParticles(ParticleTypes.BUBBLE,pos.getX()+.5,pos.getY()+1.31,pos.getZ()+.5,22,.297,.211,.27,.13);
            }
            say(p,f.title()+"   ·   "+f.memory());
            if(!settled(n,s))direction(p,n,s,h);
            return InteractionResult.SUCCESS_SERVER;
        }
        return InteractionResult.PASS;
    }

    private static void direction(ServerPlayer p,int n,int s,BlockPos town){
        var q=p.blockPosition().subtract(town);
        var f=nearest(n,s,q);
        String prefix=(s<0?"Nell's page":"Cail's chain")+"   ·   "+count(n,s)+"/3   ·   ";
        if((n&shore(s))==0 || f==null){
            say(p,prefix+(f==null?"Report to either bell":"Diving bell")+"   ·   "+pier(s,q).offset(town).toShortString());
        }else say(p,prefix+f.title()+"   ·   "+f.at().offset(town).toShortString());
    }
    static int guide(ServerPlayer p){
        int n=log(p);
        if(free(n)){
            say(p,"Ask your ray for a course with /adventurer dive wreck, ruins or monument. Use /adventurer dive clear to let her swim away.");
            if(bearing(p)!=null)show(p,bearing(p));
        }else{
            say(p,"The Cut Chain   ·   Empty hand on the tile beneath a diving bell at Oathhold's east wall.");
            var city=WingForge.city(p);
            if(city!=null){
                for(int s:new int[]{-1,1})if(!settled(n,s))direction(p,n,s,city);
            }else say(p,"Follow the market pier east to the two wooden gates. North to the glass tower, south to the crane.");
        }
        return 1;
    }
    private enum Chart {
        WRECK("wreck","shipwreck",List.of(SHIPWRECK)),
        RUINS("ruins","ocean ruin",List.of(OCEAN_RUIN_COLD,OCEAN_RUIN_WARM)),
        MONUMENT("monument","monument",List.of(OCEAN_MONUMENT));
        final String word,label;
        final List<ResourceKey<Structure>> keys;
        Chart(String word,String label,List<ResourceKey<Structure>> keys){
            this.word=word;this.label=label;this.keys=keys;
        }
    }
    private record Search(Chart chart,List<SiteSearch> courses){
        SiteSearch next(){
            SiteSearch first=null;
            for(var a:courses)if(!a.finished() && (first==null || a.nextDistance()<first.nextDistance()))first=a;
            return first;
        }
    }
    private static void show(ServerPlayer p,BlockPos target){
        say(p,"The spotted ray   ·   "+target.getX()+", "+target.getZ()+"   ·   "+
            OwlFlight.bearing(p.blockPosition(),target,"Search the water nearby"));
    }
    private static int ask(ServerPlayer p,Chart request){
        if(!valid(p) || !free(log(p))){
            say(p,"Bring the page and the three links home first. Call the ray in the Overworld when the watch is clear.");
            return 0;
        }
        if(searching(p)){say(p,"She's still sounding. Use /adventurer dive clear to stop.");return 0;}
        long now=p.level().getGameTime();
        long age=now-p.getAttachedOrElse(Data.AGAIN,-320L);
        if(age>=0 && age<240){
            say(p,"Give her another "+((259-age)/20)+" seconds.");return 0;
        }
        var courses=request.keys.stream().map(k->SiteSearch.begin(p.level(),p.blockPosition(),k))
            .filter(q->q!=null && !q.finished()).toList();
        if(courses.isEmpty()){missing(p,request);return 0;}
        p.setAttached(Data.AGAIN,now);
        p.setAttached(Data.LOOK,new Search(request,courses));
        p.removeAttached(Data.COURSE);
        say(p,"The spotted ray dives for a "+request.label+". Use /adventurer dive clear to call her off.");
        return 1;
    }
    private static void missing(ServerPlayer p,Chart chart){
        say(p,"No "+chart.label+" found here. Try again closer to open water.");
    }
    private static void step(ServerPlayer p,Search s){
        if(!valid(p)){p.removeAttached(Data.LOOK);return;}
        var course=s.next();
        var hit=course==null?null:course.next(p.level());
        if(hit!=null){
            p.removeAttached(Data.LOOK);
            p.setAttached(Data.COURSE,hit);
            show(p,hit);
        }else if(s.next()==null){
            p.removeAttached(Data.LOOK);
            missing(p,s.chart);
        }else if(p.tickCount%20==0){
            p.sendOverlayMessage(Component.literal("The spotted ray   ·   Sounding for a "+s.chart.label));
        }
    }

    static void init(){
        Data.init();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            var visitors=server.getPlayerList().getPlayers();
            // Alternate between interested players. No background world
            // access and at most one structure candidate on a server tick.
            for(int i=0;i<visitors.size();i++){
                var p=visitors.get(Math.floorMod(i+server.getTickCount(),visitors.size()));
                var a=p.getAttached(Data.LOOK);
                if(a!=null){step(p,a);break;}
            }
        });
    }
    static LiteralArgumentBuilder<CommandSourceStack> command(){
        var b=literal("dive").executes(c->guide(c.getSource().getPlayerOrException()))
            .then(literal("clear").executes(c->{
                var p=c.getSource().getPlayerOrException();
                p.removeAttached(Data.LOOK);
                p.removeAttached(Data.COURSE);
                say(p,"The ray slips back under the water.");
                return 1;
            }));
        for(var q:Chart.values())b.then(literal(q.word).executes(c->ask(c.getSource().getPlayerOrException(),q)));
        return b;
    }
}
