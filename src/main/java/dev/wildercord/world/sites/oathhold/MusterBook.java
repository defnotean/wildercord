package dev.wildercord.world.sites.oathhold;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.Outfit.*;
import static net.minecraft.commands.Commands.literal;

/** A name, knots on a crew cord and supplies in the field bag. A player
 * can work with all three crews. Credit comes from the existing board
 * settlement, never from opening the conversation or accepting a job. */
public final class MusterBook {
    private MusterBook(){}
    private static final class Data {
        static final AttachmentType<Integer> BOOK=AttachmentRegistry.create(Wildercord.id("muster_book"),
            b->b.persistent(Codec.INT).copyOnDeath());
        static final AttachmentType<Long> LAST=AttachmentRegistry.create(Wildercord.id("last_muster"),
            b->b.persistent(Codec.LONG).copyOnDeath());
        static void init(){}
    }
    static void init(){Data.init();CompanyWalk.init();ReedPassage.init();}
    public static int read(ServerPlayer p){return p.getAttachedOrElse(Data.BOOK,0);}
    private static int row(Outfit g){return g.ordinal()*7;}
    private static int field(int n,Outfit g,int shift,int mask,int next){
        int k=row(g)+shift;
        return (n&~(mask<<k))|((next&mask)<<k);
    }
    public static Outrider partner(int n,Outfit g){return g.member((n>>>row(g)&7)-1);}
    public static int knots(int n,Outfit g){return n>>>(row(g)+3)&3;}
    public static int charges(int n,Outfit g){return n>>>(row(g)+5)&3;}
    static int name(int n,Outrider f){return field(n,f.team(),0,7,f.slot()+1);}
    static int earn(int n,Outfit g,String trade){
        if(!g.knows(trade) || partner(n,g)==null)return n;
        int k=Math.min(3,knots(n,g)+1);
        // The ferry is a service. No expendable ticket and no lost return.
        int m=field(n,g,3,3,k);
        return g==WAKE?m:field(m,g,5,3,k);
    }
    static int spend(int n,Outfit g){return field(n,g,5,3,Math.max(0,charges(n,g)-1));}

    static String sign(ServerPlayer p,Outrider f){
        if(!SeventhPane.valid(p))return "Come back when the watch has let you go.";
        int n=read(p);
        if(partner(n,f.team())!=f){
            p.setAttached(Data.BOOK,name(n,f));
            CompanyWalk.release(p,f.team());
        }
        return "There. My name beside yours. "+UnderCanvas.work(f.team());
    }
    static void settle(ServerPlayer p,OathholdQuests.ActiveJob job){
        int n=read(p);
        for(var g:ALL){
            var friend=partner(n,g);
            if(friend==null || !g.knows(job.category()))continue;
            CompanyWalk.finish(p,g);
            int after=earn(n,g,job.category());
            if(n==after)return;
            p.setAttached(Data.BOOK,after);
            say(p,friend.name()+"   ·   "+g.name+"   ·   "+knots(after,g)+" of 3 knots. "+benefit(g,after));
            return;
        }
    }
    static String benefit(Outfit g,int n){
        int left=charges(n,g);
        return switch(g){
            case WAKE -> "Take the Lily impression. Use /adventurer bells lily and touch the copper under the little boat behind the guild.";
            case DANDELION -> "Guard against a blow and run faster for twelve seconds. "+left+(left==1?" call":" calls")+".   /adventurer crews rally";
            case ROSE -> "Clear poison and recover together. "+left+(left==1?" dressing":" dressings")+".   /adventurer crews aid";
        };
    }
    static String status(int n,Outfit g){
        var f=partner(n,g);
        if(f==null)return g.name+"   ·   Hear a crew member's story and put your names together.";
        return f.name()+"   ·   "+knots(n,g)+" of 3 knots. "+(knots(n,g)==0?UnderCanvas.work(g):benefit(g,n));
    }
    private static void protect(ServerPlayer p,LivingEntity a,Outfit g){
        if(g==ROSE){
            a.removeEffect(MobEffects.POISON);
            a.addEffect(new MobEffectInstance(MobEffects.REGENERATION,160,0,false,false));
        }else{
            a.addEffect(new MobEffectInstance(MobEffects.RESISTANCE,240,0,false,false));
            a.addEffect(new MobEffectInstance(MobEffects.SPEED,240,0,false,false));
        }
        p.level().sendParticles(g==ROSE?ParticleTypes.HEART:ParticleTypes.WAX_ON,
            a.getX(),a.getY()+1.047,a.getZ(),7,.357,.276,.357,.039);
    }
    static int call(ServerPlayer p,Outfit g){
        if(g==WAKE || !WatchCall.eligible(p))return 0;
        int n=read(p);
        var f=partner(n,g);
        if(f==null || charges(n,g)==0){
            say(p,g.name+"   ·   "+(f==null?"Ask us for a place behind the guild.":UnderCanvas.work(g)));
            return 0;
        }
        long t=p.level().getGameTime(),age=t-p.getAttachedOrElse(Data.LAST,-600L);
        if(age>=0 && age<400){
            say(p,"Let the crew catch their breath for "+((419-age)/20)+" seconds.");
            return 0;
        }
        int after=spend(n,g);
        p.setAttached(Data.BOOK,after);
        p.setAttached(Data.LAST,t);
        protect(p,p,g);
        var others=p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(9),
            q->WatchCall.attends(p,q,9));
        for(var q:others)protect(p,q,g);
        p.level().playSound(null,p.blockPosition(),g==ROSE?SoundEvents.BOTTLE_EMPTY:SoundEvents.ANVIL_USE,
            SoundSource.PLAYERS,.497F,g==ROSE?1.342F:1.027F);
        say(p,f.first()+"   ·   "+(g==ROSE?"Leave the knot on the outside.":"Shields high. Run on my word! ")+
            "   "+charges(after,g)+" left.");
        return 1;
    }
    static InteractionResult desk(ServerPlayer p,BlockPos pos){
        if(!p.getMainHandItem().isEmpty() || !pos.closerToCenterThan(p.position(),5.4))return InteractionResult.PASS;
        var city=WingForge.city(p);
        if(city==null)return InteractionResult.PASS;
        for(var g:ALL)if(city.offset(g.desk()).equals(pos)){
            if(!SeventhPane.valid(p))return InteractionResult.FAIL;
            if(g==WAKE && knots(read(p),g)>0)ReedPassage.board(p,city);
            else say(p,status(read(p),g));
            return InteractionResult.SUCCESS_SERVER;
        }
        return InteractionResult.PASS;
    }
    private static int list(ServerPlayer p){
        var home=WingForge.city(p);
        say(p,"Muster Yard   ·   Behind the adventurers' hall. Walk north along its west wall and turn right."+
            (home==null?"":"   ·   "+home.offset(136,1,34).toShortString()));
        for(var g:ALL)say(p,status(read(p),g));
        CompanyWalk.where(p);
        ReedPassage.status(p);
        return 1;
    }
    static LiteralArgumentBuilder<CommandSourceStack> command(){
        return literal("crews").executes(c->list(c.getSource().getPlayerOrException()))
            .then(literal("aid").executes(c->call(c.getSource().getPlayerOrException(),ROSE)))
            .then(literal("rally").executes(c->call(c.getSource().getPlayerOrException(),DANDELION)))
            .then(literal("leave").executes(c->CompanyWalk.leave(c.getSource().getPlayerOrException())))
            .then(literal("return").executes(c->ReedPassage.returnTrip(c.getSource().getPlayerOrException())));
    }
}
