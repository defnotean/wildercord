package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.Codec;
import dev.wildercord.Wildercord;
import dev.wildercord.compat.McEntities;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import static dev.wildercord.world.sites.oathhold.Daybreak.say;
import static dev.wildercord.world.sites.oathhold.SeventhPane.valid;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.cast.Targets;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import static net.minecraft.commands.Commands.literal;
import static java.lang.Math.*;

/** Three guards against the chestnut. Three changes of foot against
 * the grey. Each shield has six names under the rim. The apprentice
 * who stood in for the practice dummy asks for the seventh. */
public final class LionShield {
    private LionShield(){}
    private static final int BITS=63,BORROWED=64,STAMP=128,MANTLE=256,SLEEP=512,VOICE=1024;
    public static final int OPEN=0,SET=1,MISS=2,WON=3;
    public static final int REST=240;
    public record Challenge(int lane,BlockPos town,long at,int state){}
    private static final class Data{
        static final AttachmentType<Integer> LOG=AttachmentRegistry.create(Wildercord.id("seven_names"),
            b->b.persistent(Codec.intRange(0,2047)).copyOnDeath()
                .syncWith(ByteBufCodecs.VAR_INT,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Long> BELL=AttachmentRegistry.create(Wildercord.id("shield_breath"),
            b->b.persistent(Codec.LONG).copyOnDeath().syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.targetOnly()));
        static final AttachmentType<Challenge> MATCH=AttachmentRegistry.create(Wildercord.id("tilt_pass"),
            b->b.syncWith(StreamCodec.composite(
                ByteBufCodecs.VAR_INT,Challenge::lane,BlockPos.STREAM_CODEC,Challenge::town,
                ByteBufCodecs.VAR_LONG,Challenge::at,ByteBufCodecs.VAR_INT,Challenge::state,Challenge::new),
                AttachmentSyncPredicate.targetOnly()));
        static void init(){}
    }
    static void init(){
        Data.init();
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(var p:server.getPlayerList().getPlayers()){
                Challenge m=match(p);
                if(m!=null)step(p,m);
            }
        });
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity,source,base,taken,blocked)->{
            if(blocked && entity instanceof ServerPlayer p && source.getEntity() instanceof Enemy &&
                !Targets.isAlly(p,source.getEntity()))guard(p);
        });
    }
    public static Challenge match(Player p){return p==null?null:p.getAttached(Data.MATCH);}
    public static long ready(Player p){return p==null?0:p.getAttachedOrElse(Data.BELL,0L);}
    public static int book(Player p){return p==null?0:p.getAttachedOrElse(Data.LOG,0);}
    static boolean loan(int a){return (a&BORROWED)!=0;}
    public static boolean done(int a,int lane){return lane>=0 && lane<6 && (a&1<<lane)!=0;}
    public static int count(int a){return Integer.bitCount(a&BITS);}
    public static boolean forged(int a){return (a&STAMP)!=0;}
    public static boolean kin(int a){return (a&MANTLE)!=0;}
    public static boolean active(int a){return forged(a) && (a&SLEEP)==0;}
    static int record(int a,int n){return n<0 || n>=6?a:a|1<<n;}
    public static boolean asked(int a){return (a&VOICE)!=0;}
    static int request(int a){return count(a)<6?a:a|VOICE;}
    static int forge(int a,boolean friends){return !asked(a) || count(a)<6?a:((a|STAMP)&~(MANTLE|SLEEP))|(friends?MANTLE:0);}
    static final String[] NAMES={"Dolly Mere","Ren Birch","Iris Dale","Sunny Pears","Min Gold","Cecil Sprig"};
    static int next(int a){for(int i=0;i<6;i++)if(!done(a,i))return i;return 6;}
    static String action(int i){
        return switch(i){
            case 0->"Stand steady and block. Face the approaching rider.";
            case 1->"Wait for the rider to lower the lance, then block.";
            case 2->"Ignore the first dip. Raise your shield when the lion opens its eyes.";
            case 3->"At the bell, step one block to either side.";
            case 4->"At the bell, move left onto gold.";
            default->"The first dip is a feint. Wait for the bell and step right onto gold.";
        };
    }
    private static String guard(int n){
        return !active(n)?"The shield is quiet. Use /adventurer tilt show.":
            kin(n)?"The mantle   ·   A block heals you one heart and your nearby company two.":
                "The heart   ·   A block heals you two hearts and your nearby company one.";
    }
    static String advice(int n){
        int i=next(n);
        if(forged(n))return guard(n);
        if(i==6 && !asked(n))return "Six under the rim. Ask Kit Pike, the drummer by the blue rail, who stood for the last pass.";
        if(i==6)return "All six names. Ask Corin or Asha at the smiths' end to stamp the last one under the rim.";
        return (i<3?"North":"South")+" rail   ·   "+NAMES[i]+"   ·   Stand on the black lion and touch it with an empty hand. "+action(i);
    }
    private static boolean speak(ServerPlayer p,OathholdCitizen actor,TiltFolk.Office office){
        var f=actor.tilt();
        if(f==null || f.office()!=office || !valid(p) || !actor.isAlive() || !actor.willing(p) ||
           actor.level()!=p.level() || !p.hasLineOfSight(actor) || actor.distanceToSqr(p)>36)return false;
        var b=f.post();var h=WingForge.city(p);
        return h!=null && actor.workplace().equals(h.offset(b.lx(),b.ly(),b.lz())) &&
            actor.workplace().closerToCenterThan(actor.position(),5);
    }
    static boolean drum(ServerPlayer p,OathholdCitizen actor){
        if(!speak(p,actor,TiltFolk.Office.DRUM) || actor.tilt().id()!=16 || count(book(p))<6)return false;
        if(!asked(book(p))){
            p.setAttached(Data.LOG,request(book(p)));
            say(p,advice(book(p)));
        }
        return true;
    }
    static boolean ask(ServerPlayer p,OathholdCitizen actor){
        if(!speak(p,actor,TiltFolk.Office.SMITH) || loan(book(p)))return false;
        p.setAttached(Data.LOG,book(p)|BORROWED);
        McEntities.placeItemBackInInventory(p,new ItemStack(Items.SHIELD));
        return true;
    }
    static boolean stamp(ServerPlayer p,OathholdCitizen actor){
        int n=book(p);
        if(!speak(p,actor,TiltFolk.Office.SMITH) || count(n)<6 || !asked(n))return false;
        int a=forge(n,actor.tilt().side()>0);
        if(a!=n)p.setAttached(Data.LOG,a);
        if(!forged(n)){
            p.giveExperiencePoints(210);
            say(p,"The seventh name   ·   210 XP   ·   The smith stamps Kit’s name beside the others.");
        }
        bell(p,1.71F);
        say(p,guard(a));
        say(p,"Block a monster's attack. Twelve seconds between calls. Speak to the other smith to change the balance.");
        return true;
    }
    private static void bell(ServerPlayer p,float pitch){
        p.level().playSound(null,p.blockPosition(),SoundEvents.ANVIL_LAND,SoundSource.BLOCKS,.314F,pitch);
    }
    private static boolean mark(ServerPlayer p,BlockPos h,int n){
        var b=LanceClock.start(n).offset(h);
        return b.closerToCenterThan(p.position(),5) && p.level().getBlockState(b).is(SevenLists.BOSS) &&
            p.level().getBlockState(b.offset(0,0,-LanceClock.side(n))).is(RoyalMasonry.GOLD);
    }
    static InteractionResult touch(ServerPlayer p,BlockPos b){
        if(!p.getMainHandItem().isEmpty() || !valid(p))return InteractionResult.PASS;
        var h=WingForge.city(p);
        if(h==null)return InteractionResult.PASS;
        int n=LanceClock.at(b.subtract(h));
        if(n<0 || !mark(p,h,n))return InteractionResult.PASS;
        if(!b.above().equals(p.blockPosition())){
            say(p,"Stand on the black lion, then touch it with an empty hand.");
            return InteractionResult.SUCCESS_SERVER;
        }
        if(n<3 && !p.getOffhandItem().is(Items.SHIELD) && p.getInventory().countItem(Items.SHIELD)==0){
            say(p,"You need a shield. The smith on the west end of either track has one for you.");
            return InteractionResult.SUCCESS_SERVER;
        }
        long now=p.level().getGameTime(),t=LanceClock.next(n,now);
        if(match(p)!=null && match(p).state<=SET && match(p).lane==n){
            say(p,action(n));return InteractionResult.SUCCESS_SERVER;
        }
        p.setAttached(Data.MATCH,new Challenge(n,h,t,OPEN));
        say(p,NAMES[n]+"   ·   Face the rider and hold your ground until the bell. "+action(n));
        bell(p,.694F);
        return InteractionResult.SUCCESS_SERVER;
    }
    private static void overlay(ServerPlayer p,String text,boolean good){
        p.sendOverlayMessage(Component.literal(text).withColor(good?0xffea82:0xb4ecff));
    }
    private static void finish(ServerPlayer p,Challenge m,boolean pass,String fail){
        p.setAttached(Data.MATCH,new Challenge(m.lane,m.town,m.at,pass?WON:MISS));
        if(!pass){
            overlay(p,fail,false);
            say(p,fail+" Touch the lion again to retry.");
            return;
        }
        int n=book(p),a=record(n,m.lane);
        if(n!=a){
            p.giveExperiencePoints(40);
            p.setAttached(Data.LOG,a);
            say(p,NAMES[m.lane]+"   ·   40 XP   ·   "+count(a)+" of six");
            say(p,advice(a));
        }
        overlay(p,NAMES[m.lane]+"   ·   "+(m.lane<3?"Caught on the boss!":"Clear by a sleeve!"),true);
        p.level().playSound(null,p.blockPosition(),SoundEvents.SHIELD_BLOCK.value(),SoundSource.PLAYERS,1,.74F);
    }
    static boolean parry(int n,boolean blocking,int ticks,double dot){
        return blocking && dot>.34 && ticks>0 && (n==0 || ticks<=(n==1?34:LanceClock.LOCK+1));
    }
    static boolean clean(int n,double along,double back,boolean contact){
        return !contact && abs(back)<.97 && abs(along)<3.02 && abs(along)>=.83 &&
            (LanceClock.direction(n)==0 || signum(along)==LanceClock.direction(n));
    }
    private static void step(ServerPlayer p,Challenge m){
        long now=p.level().getGameTime(),dt=now-m.at;
        int n=m.lane,s=LanceClock.side(n);
        if(dt>27 || dt< -254 || !valid(p) || !mark(p,m.town,n)){
            p.removeAttached(Data.MATCH);return;
        }
        if(m.state>SET)return;
        var base=Vec3.atLowerCornerOf(m.town);
        var pos=p.position().subtract(base);
        var center=Vec3.atBottomCenterOf(LanceClock.start(n).above());
        double along=(pos.x-center.x)*s,back=(pos.z-center.z)*s;
        if(dt<=-LanceClock.LOCK && (abs(along)>.693 || abs(back)>.685 || abs(pos.y-2)>.278)){
            finish(p,m,false,"Wait for the bell on the black lion.");return;
        }
        if(dt< -LanceClock.LOCK){
            if(dt%8==0)overlay(p,NAMES[n]+"   ·   "+(dt< -48?"Hold your place.":action(n)),false);
            return;
        }
        if(dt== -LanceClock.LOCK){
            p.setAttached(Data.MATCH,new Challenge(n,m.town,m.at,SET));
            bell(p,1.29F);
            overlay(p,s<0?"Raise your shield!":n==3?"Step aside!":n==4?"Move left!":"Move right!",true);
            return;
        }
        if(dt< -1)return;
        if(m.state!=SET || !p.onGround() || abs(pos.y-2)>.244){
            finish(p,m,false,"Keep both feet on the sand.");return;
        }
        boolean hit=LanceClock.contact(n,now,m.at,p.getBoundingBox().move(base.scale(-1)));
        if(s<0){
            if(!hit && dt<1)return;
            var rider=LanceClock.ride(s,now);
            Vec3 line=LanceClock.place(s,rider.local(0,0,0)).subtract(pos).multiply(1,0,1).normalize();
            boolean block=parry(n,p.isBlocking(),p.getTicksUsingItem(),p.getLookAngle().dot(line));
            finish(p,m,hit && block,!hit?"Meet the lance on the black lion.":p.isBlocking()?
                "Face the rider and lift at the bell.":"Raise your shield sooner.");
        }else if(hit)finish(p,m,false,"The tip brushed your sleeve.");
        else if(dt>=1)finish(p,m,clean(n,along,back,false),"Take a single step onto the marked side.");
    }
    private static boolean company(ServerPlayer p,LivingEntity e){
        if(e==p || !e.isAlive() || e.isSpectator() || e.distanceToSqr(p)>36 || !p.hasLineOfSight(e))return false;
        if(e instanceof SectMember f)return f.company().walking() && f.company().with(p);
        return Targets.isAlly(p,e);
    }
    private static void mend(ServerPlayer p,LivingEntity e,int points){
        if(e.getHealth()>=e.getMaxHealth())return;
        e.heal(points);
        p.level().sendParticles(ParticleTypes.HAPPY_VILLAGER,e.getX(),e.getY()+e.getBbHeight()*.71,e.getZ(),7,.34,.31,.34,.02);
    }
    private static void guard(ServerPlayer p){
        int a=book(p);
        if(!active(a) || !p.isAlive() || p.isSpectator() || p.level().dimension()!=Level.OVERWORLD)return;
        long t=p.level().getGameTime();
        if(t<ready(p))return;
        var friends=p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(6),
            e->e.getHealth()<e.getMaxHealth() && company(p,e));
        if(p.getHealth()>=p.getMaxHealth() && friends.isEmpty())return;
        p.setAttached(Data.BELL,t+REST);
        mend(p,p,kin(a)?2:4);
        for(var e:friends)mend(p,e,kin(a)?4:2);
        bell(p,1.94F);
        overlay(p,"Seven under the rim   ·   "+(kin(a)?"The mantle":"The heart"),true);
    }
    private static int guide(ServerPlayer p,int which){
        int a=book(p);
        if(which!=0 && forged(a)){
            a=which<0?a|SLEEP:a&~SLEEP;
            p.setAttached(Data.LOG,a);
        }
        say(p,"Seven under the rim   ·   "+count(a)+"/6   ·   "+advice(a));
        if(forged(a)){
            say(p,"Overworld   ·   Block a monster. Twelve seconds between calls. /adventurer tilt hide or show.");
        }else say(p,"Blue side   ·   Step aside. Red side   ·   Block. Ask either smith for a shield. Use your off hand.");
        var h=WingForge.city(p);
        if(h!=null){
            if(next(a)<6)say(p,"Next lion   ·   "+LanceClock.start(next(a)).offset(h).toShortString());
            if(count(a)==6 && !asked(a))say(p,"Kit   ·   "+h.offset(-260,2,45).toShortString());
            for(int s:new int[]{-1,1})say(p,(s<0?"Corin":"Asha")+"   ·   "+h.offset(-281,2,s*41).toShortString());
        }
        return 1;
    }
    static LiteralArgumentBuilder<CommandSourceStack> command(){
        return literal("tilt").executes(c->guide(c.getSource().getPlayerOrException(),0))
            .then(literal("show").executes(c->guide(c.getSource().getPlayerOrException(),1)))
            .then(literal("hide").executes(c->guide(c.getSource().getPlayerOrException(),-1)));
    }
}
