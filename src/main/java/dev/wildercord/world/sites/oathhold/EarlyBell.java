package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/** One record per reader, including journeys between cities. */
public final class EarlyBell {
    private EarlyBell(){}
    private static final class Data {
        static final AttachmentType<Integer> BOOK=AttachmentRegistry.create(
            Wildercord.id("oathhold_hours"),b->b.persistent(Codec.INT).copyOnDeath());
        static void init(){}
    }
    static final int DIAL=1,BLUE=2,RED=4;
    static void init(){Data.init();}
    public static int pages(ServerPlayer p){return p.getAttachedOrElse(Data.BOOK,0);}

    static boolean learn(ServerPlayer p,int flag){
        int old=pages(p);
        if((old&flag)!=0)return false;
        p.setAttached(Data.BOOK,old|flag);
        return true;
    }

    static void solve(ServerPlayer p){
        if(learn(p,DIAL)){
            p.sendSystemMessage(Component.literal("Tev   ·   The shutters follow the harbor lamp. The sun would have cast the shadows the other way. I swore to the court it was dawn.").withStyle(ChatFormatting.GOLD));
            p.sendSystemMessage(Component.literal("Behind the east waterfall I left two pages with the hours sewn back in order. Check /adventurer for your notes.").withStyle(ChatFormatting.AQUA));
            p.giveExperiencePoints(72);
        }
        p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,14400,0,false,false));
        p.sendOverlayMessage(Component.literal("Eight lights   ·   Twelve minutes of night vision").withStyle(ChatFormatting.AQUA));
    }

    static int next(int record,boolean east){
        if(east && (record&DIAL)!=0)return record|BLUE;
        if(!east && (record&(DIAL|BLUE))==(DIAL|BLUE))return record|RED;
        return record;
    }

    static InteractionResult copy(ServerPlayer p,BlockPos pos){
        if(!p.isAlive() || p.isSpectator() || !pos.closerToCenterThan(p.position(),6))return InteractionResult.PASS;
        var level=p.level();
        var city=OathholdLaw.findContainingCity(level,pos).orElse(null);
        if(city==null || pos.getY()!=city.baseY()+2)return InteractionResult.PASS;
        boolean east=pos.getX()>city.originX();
        var q=east?WaterStair.LIMESTONE:WaterStair.BASALT;
        if(pos.getX()!=city.originX()+q.x(5) || pos.getZ()!=city.originZ()+q.z(-3)
            || !level.getBlockState(pos).is(east?Blocks.LAPIS_BLOCK:Blocks.REDSTONE_BLOCK)
            || !level.getBlockState(pos.below()).is(Blocks.CHISELED_QUARTZ_BLOCK)
            || !level.getBlockState(pos.below().relative(q.face.getClockWise())).is(Blocks.LECTERN))
            return InteractionResult.PASS;
        int old=pages(p),n=next(old,east);
        if(old==n){
            p.sendOverlayMessage(Component.literal(hint(n)).withStyle(ChatFormatting.AQUA));
            return InteractionResult.SUCCESS;
        }
        p.setAttached(Data.BOOK,n);
        if(east){
            p.sendSystemMessage(Component.literal("Tev’s register   ·   A whole watch missing from my account. One short signal. Then a second. The cistern man at the west falls will know what it meant.").withStyle(ChatFormatting.GOLD));
            p.addEffect(new MobEffectInstance(MobEffects.SPEED,8400,0,false,false));
            p.giveExperiencePoints(36);
        }else{
            p.sendSystemMessage(Component.literal("Ivo   ·   We closed the sluices. I heard the little girl ringing and I knew we'd shut her brother out. I told them I was asleep.").withStyle(ChatFormatting.GOLD));
            p.sendSystemMessage(Component.literal("A boy with a brass key washed up beside Cradlecloth. You have ten minutes of air. Follow the inner moat round to the northeast mill.").withStyle(ChatFormatting.AQUA));
            p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING,12000,0,false,false));
            p.giveExperiencePoints(72);
        }
        level.sendParticles(east?ParticleTypes.END_ROD:ParticleTypes.CRIT,
            pos.getX()+.5,pos.getY()+1.22,pos.getZ()+.5,24,.32,.27,.32,.05);
        level.playSound(null,pos,SoundEvents.BOOK_PAGE_TURN,SoundSource.BLOCKS,1F,.91F);
        return InteractionResult.SUCCESS;
    }

    static String hint(int pages){
        if((pages&DIAL)==0)return "Light the eight lenses behind the library. Start at the north glass.";
        if((pages&BLUE)==0)return "Find Tev’s pages behind the eastern falls of the high court.";
        if((pages&RED)==0)return "Take Tev’s hours to the red stone behind the western falls.";
        return "Ask after the boy with the brass key at Cradlecloth, the northeast mill.";
    }

    static String status(ServerPlayer p){
        int flags=pages(p);
        if((flags&DIAL)==0)return "";
        return "\nThe Early Bell   ·   The harbor lamp woke the bell tower six hours early."+
            "\n"+hint(flags)+" Light the eight lenses again for night vision.";
    }
}
