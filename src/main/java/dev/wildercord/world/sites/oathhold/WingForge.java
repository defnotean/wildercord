package dev.wildercord.world.sites.oathhold;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.wildercord.aura.world.MastersRules;
import dev.wildercord.lore.Postbag;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.WingYard.*;
import static net.minecraft.commands.Commands.literal;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** Two in Brass. The moving head and the sweet spot share a clock.
 * Begin a swing on the rise, so a held button, two hands and lag
 * cannot make two wings from the same stroke. A miss wastes nothing. */
public final class WingForge {
    private WingForge(){}
    static void init(){TwinBook.init();LetterFlight.init();}
    public static long beat(long t){return floorDiv(t,62);}
    public static boolean low(long t){long u=floorMod(t,62);return u>=31 && u<=56;}
    public static double press(double t){
        double u=t-62*floor(t/62);
        return 1-PostFolk.ease(u,1,22)+PostFolk.ease(u,25,35);
    }
    public static int stand(BlockPos a){
        if(a.getY()!=1 || a.getZ()!=FLIGHT)return -1;
        for(int i=0;i<16;i++)if(a.getX()==plinthX(i))return i;
        return -1;
    }
    static boolean key(BlockState state){
        return state.is(LAPIS_BLOCK) || state.is(RoyalMasonry.COPPER) || state.is(IRON_BLOCK)
            || state.is(SEA_LANTERN) || state.is(LODESTONE);
    }
    static BlockPos city(ServerPlayer p){
        var h=OathholdLaw.chart(p.level(),p.blockPosition()).orElse(null);
        return h==null?null:new BlockPos(h.originX(),h.baseY(),h.originZ());
    }
    public static String title(int school){
        var s=MastersRules.schoolId(school);
        return Character.toUpperCase(s.charAt(0))+s.substring(1);
    }
    static String hint(TwinBook book){
        return switch(book.step()){
            case 0->"Borrow a sound from the blue music box on Birdsong Walk.";
            case 1->"Carry that tune west through the market. Work the copper bellows.";
            case 2->"Touch the iron when the press falls. Wait for the gold light.";
            case 3->"One wing. Wait for a fresh blow and touch the iron again.";
            case 4->"Two wings. Cool the pair at the shining stone on the bath.";
            default->book.friends().isEmpty()?"Take the pair to a disciple who knows you. Ask about their school, then the swallow.":
                "Touch your friend's stand with an empty hand to visit. Ask them about their swallow to come home.";
        };
    }
    static int guide(ServerPlayer p){
        var b=TwinBook.read(p);
        var h=b.step()>0?b.town():city(p);
        String lead="Two in Brass   ·   ";
        var key=b.next();
        if(h==null){
            say(p,lead+"Look for a glass roof east of the Grand Market in Oathhold.");
            return 1;
        }
        if(key!=null){
            say(p,lead+hint(b)+"   ·   "+h.offset(key.at).toShortString()+"   ·   Empty hand");
            return 1;
        }
        say(p,lead+hint(b));
        for(var f:b.friends()){
            boolean boss=gift(f.school()).earned(Postbag.record(p));
            String line=f.name()+"   ·   "+title(f.school())+"   ·   Stand at "+plinth(f.school()).offset(h).toShortString();
            if(f.due(TournamentPrizes.day(p)))line+="   ·   A letter for you";
            say(p,line+"   ·   /adventurer wings visit "+f.house()+(boss?"   ·   Open sky":""));
        }
        if(CourierVoice.count(CourierVoice.ink(p))==8)
            say(p,"The postal desks can send you to any linked friend. Stand by a press and choose a visit.");
        return 1;
    }
    static LiteralArgumentBuilder<CommandSourceStack> command(){
        var travel=literal("visit");
        for(int i=0;i<16;i++){
            int k=i;
            travel.then(literal(MastersRules.schoolId(k))
                .executes(c->LetterFlight.visit(c.getSource().getPlayerOrException(),k)));
        }
        return literal("wings").executes(c->guide(c.getSource().getPlayerOrException()))
            .then(travel).then(literal("cancel").executes(c->LetterFlight.stop(c.getSource().getPlayerOrException())));
    }
    static InteractionResult touch(ServerPlayer p,BlockPos pos,BlockState s){
        if(!p.getMainHandItem().isEmpty() || !pos.closerToCenterThan(p.position(),5.4) ||
            p.level().dimension()!=Level.OVERWORLD)return InteractionResult.PASS;
        var h=city(p);
        if(h==null)return InteractionResult.PASS;
        var local=pos.subtract(h);
        int school=stand(local);
        if(school>=0 && s.is(LODESTONE) && p.level().getBlockState(pos.below()).is(RoyalMasonry.COPPER)){
            if(!SeventhPane.valid(p))return InteractionResult.FAIL;
            if(!h.equals(TwinBook.read(p).town()) || !LetterFlight.atStand(p,h,school)){
                guide(p);
            }else LetterFlight.visit(p,school);
            return InteractionResult.SUCCESS_SERVER;
        }
        for(var a:Bench.ALL)if(a.at.equals(local) && s.is(a.button) && p.level().getBlockState(pos.below()).is(GOLD_BLOCK)){
            if(!SeventhPane.valid(p))return InteractionResult.FAIL;
            var b=TwinBook.read(p);
            long t=p.level().getGameTime();
            var next=b.work(a,h,t);
            if(next==b){
                if(b.next()==Bench.HAMMER && a==Bench.HAMMER && b.town().equals(h)){
                    say(p,low(t)?"Let the press rise before the second wing.":"A little early. Wait for the iron to glow.");
                    p.level().playSound(null,pos,SoundEvents.NOTE_BLOCK_HAT.value(),SoundSource.PLAYERS,.43F,.69F);
                }else guide(p);
                return InteractionResult.SUCCESS_SERVER;
            }
            next.write(p);
            var sound=switch(a){
                case SONG->SoundEvents.NOTE_BLOCK_CHIME.value();
                case HEAT->SoundEvents.FIRECHARGE_USE;
                case HAMMER->SoundEvents.ANVIL_USE;
                case BATH->SoundEvents.FIRE_EXTINGUISH;
            };
            p.level().playSound(null,pos,sound,SoundSource.PLAYERS,.81F,next.step()==4?1.326F:.953F);
            p.level().sendParticles(a==Bench.BATH?ParticleTypes.CLOUD:a==Bench.SONG?ParticleTypes.END_ROD:ParticleTypes.LAVA,
                pos.getX()+.5,pos.getY()+1.113,pos.getZ()+.5,a==Bench.BATH?43:12,.301,.212,.227,.074);
            if(next.made()){
                p.giveExperiencePoints(100);
                say(p,"Two in Brass   ·   The smaller bird sings the sound you borrowed. The other answers.");
            }
            guide(p);
            return InteractionResult.SUCCESS_SERVER;
        }
        return InteractionResult.PASS;
    }
}
