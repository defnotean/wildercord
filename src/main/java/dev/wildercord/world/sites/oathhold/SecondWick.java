package dev.wildercord.world.sites.oathhold;

import dev.wildercord.Wildercord;
import dev.wildercord.folk.Aside;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory;
import dev.wildercord.folk.Temperament;
import dev.wildercord.folk.Utterance;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.content.WildercordSounds.house;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.BehindTheCurtain.face;
import static dev.wildercord.world.sites.oathhold.BehindTheCurtain.walk;
import static dev.wildercord.world.sites.oathhold.CityHours.DAY;
import static dev.wildercord.world.sites.oathhold.WickDay.*;
import static java.lang.Math.*;

/** Alix and Leonid work an existing stretch of the north pier. They
 * leave their jobs only for short meetings. Their saved agreement is
 * specific to those two people and their own harbour. */
public final class SecondWick {
    private SecondWick(){}
    static final int DIVER=2, TRIMMER=3;
    static final String WICK="north_pier/wick", POCKET="north_pier/pocket", LAMP="north_pier/lamp";
    public static final int PULL=1, GIVE=2, TAKE=3, RAISE=4, SEW=5, SPEAK=6, REACH=7;
    public static final int RECEIVED=8, RIP=16, STITCHED=32;
    private static final int PASS_TICKS=42, CONTACT=21;
    private static final class Data {
        static final AttachmentType<List<WickDay>> LIGHTS=AttachmentRegistry.create(
            Wildercord.id("second_wick"),b->b.persistent(WickDay.CODEC.listOf()));
        // Only the start of an action is sent. Clients can join in the middle.
        static final AttachmentType<Long> GRIP=AttachmentRegistry.create(
            Wildercord.id("lamp_hands"),b->b.syncWith(ByteBufCodecs.VAR_LONG,AttachmentSyncPredicate.all()));
        static final AttachmentType<UUID> PRIVATE=AttachmentRegistry.create(
            Wildercord.id("wick_listener"),b->{});
        static final AttachmentType<Long> APPROACH=AttachmentRegistry.create(
            Wildercord.id("pier_invitation"),b->{});
        static void init(){}
    }
    static void init(){Data.init();}
    public static boolean actor(OathholdCitizen a){
        var dock=a.stevedore();
        return dock!=null && actor(dock);
    }
    public static boolean actor(DockHand dock){
        return dock.id()==DIVER && dock.job()==DockHand.Job.DIVER ||
            dock.id()==TRIMMER && dock.job()==DockHand.Job.LENS;
    }
    /** Identity travels in the existing dock role data. A translated name
     * or a namesake in the street cannot borrow these two performances. */
    public static boolean voice(OathholdCitizen a,String key){
        var dock=a.stevedore();
        return dock!=null && actor(dock) && key.startsWith(dock.id()==DIVER?"leonid/":"alix/");
    }
    public static long grip(OathholdCitizen a){return a.getAttachedOrElse(Data.GRIP,0L);}
    public static int action(long cue){return (int)(cue&7L);}
    public static int age(long cue,long now){return (int)clamp(now-(cue>>>6),-40L,400L);}
    private static void pose(OathholdCitizen a,int part,long now){
        a.setAttached(Data.GRIP,(now<<6)|part|(grip(a)&(RIP|STITCHED)));
    }
    private static void lining(OathholdCitizen a,WickDay d){
        int change=d.hand()==MENDED?STITCHED:d.cut() && d.hand()>=READY?RIP:0;
        long cue=grip(a);
        if((cue&(RIP|STITCHED))!=change)a.setAttached(Data.GRIP,(cue&~(RIP|STITCHED))|change);
    }
    static void stop(OathholdCitizen a){
        long cue=grip(a);
        if(action(cue)==RAISE || (cue&RECEIVED)==0 && (action(cue)==GIVE || action(cue)==TAKE)){
            a.setAttached(Data.GRIP,cue&(RIP|STITCHED));
        }
    }
    static BlockPos city(OathholdCitizen a){
        var p=a.stevedore().post();
        return a.workplace().offset(-p.lx(),-p.ly(),-p.lz());
    }
    static @Nullable WickDay find(ServerLevel level,BlockPos city){
        for(var d:level.getAttachedOrElse(Data.LIGHTS,List.of()))if(d.city().equals(city))return d;
        return null;
    }
    static @Nullable WickDay read(OathholdCitizen a){
        if(!actor(a) || !(a.level() instanceof ServerLevel level))return null;
        var d=find(level,city(a));
        if(d==null || !a.getUUID().equals(a.stevedore().id()==DIVER?d.leonid():d.alix()))return null;
        return resolve(level,d);
    }
    private static WickDay resolve(ServerLevel level,WickDay d){
        var settled=d.settle(level.getOverworldClockTime());
        return d==settled?d:write(level,settled);
    }
    static WickDay write(ServerLevel level,WickDay d){
        var all=new ArrayList<>(level.getAttachedOrElse(Data.LIGHTS,List.of()));
        all.removeIf(row->row.city().equals(d.city()));
        all.add(d);
        level.setAttached(Data.LIGHTS,List.copyOf(all));
        return d;
    }
    static @Nullable OathholdCitizen partner(ServerLevel level,WickDay d,boolean diver){
        if(level.getEntity(diver?d.leonid():d.alix()) instanceof OathholdCitizen actor
            && actor.isAlive() && actor.stevedore()==DockHand.get(diver?DIVER:TRIMMER)
            && city(actor).equals(d.city()))return actor;
        return null;
    }
    private static @Nullable OathholdCitizen first(OathholdCitizen diver,ServerLevel level,BlockPos city){
        var p=DockHand.get(TRIMMER).post();
        var post=city.offset(p.lx(),p.ly(),p.lz());
        for(var a:level.getEntitiesOfClass(OathholdCitizen.class,new AABB(post).inflate(6,1,2),
            e->e.stevedore()==DockHand.get(TRIMMER) && e.workplace().equals(post) && ready(e))){
            if(a.distanceToSqr(diver)<9*9 && a.hasLineOfSight(diver))return a;
        }
        return null;
    }
    static boolean ready(@Nullable OathholdCitizen a){
        return a!=null && a.freeForWork() && Knock.peaceful(a) && !a.isInvisible() && !a.isRemoved()
            && a.activity()==CityHours.Task.DUTY && abs(a.getY()-a.workplace().getY())<.65;
    }
    static boolean together(OathholdCitizen a,@Nullable OathholdCitizen b){
        return ready(b) && a.distanceToSqr(b)<=16 && a.hasLineOfSight(b);
    }
    private static boolean close(ServerPlayer p,OathholdCitizen a,double range){
        return p.isAlive() && !p.isSpectator() && !p.isInvisible() && p.level()==a.level()
            && p.distanceToSqr(a)<=range*range && p.hasLineOfSight(a);
    }
    private static boolean here(OathholdCitizen a,BlockPos pos){
        return a.position().distanceToSqr(Vec3.atBottomCenterOf(pos))<=.09;
    }
    private static boolean at(OathholdCitizen a,BlockPos pos,Vec3 look){
        a.atLamp(false);
        if(!walk(a,pos,.427,.035))return false;
        face(a,look);
        return true;
    }
    /** Use the two existing hanging lamps on the edge of the blue awning.
     * A missing pavement or a damaged shop must not be repaired by this story. */
    static BlockPos post(WickDay d,int x){return d.city().offset(x,2,-123);}
    static BlockPos lamp(WickDay d,int x){return post(d,x).offset(0,4,-1);}

    /** A light also has a cool-down. It must never turn Alix away
     * from the bracket while the raised pole is still in her hands. */
    static boolean facingPartner(WickDay d,long cue,long now){
        if(now>=d.next())return false;
        return switch(action(cue)){
            case GIVE,TAKE->d.hand()==PASSED && (cue&RECEIVED)!=0 && age(cue,now)<PASS_TICKS;
            case REACH,SEW->d.hand()==MENDED && age(cue,now)<81;
            case SPEAK->d.choice()==OPEN && d.turn()==LAST && d.result()==PENDING;
            default->false;
        };
    }
    static boolean step(OathholdCitizen a,DockHand dock){
        if(!actor(dock) || !(a.level() instanceof ServerLevel level) || !ready(a))return false;
        boolean diver=dock.id()==DIVER;
        long now=level.getGameTime(),sky=level.getOverworldClockTime();
        int hour=floorMod(sky,DAY);
        var center=city(a);
        var d=find(level,center);
        if(d==null || d.turn()<4 && sky>=d.tomorrow()){
            if(!diver || hour<1200 || hour>8100 || a.tickCount%19!=0)return false;
            var b=first(a,level,center);
            if(b==null || d!=null && (!d.alix().equals(b.getUUID()) || !d.leonid().equals(a.getUUID())))return false;
            var trust=Life.toward(a,b.getUUID());
            boolean careful=Life.trait(a,Temperament.Trait.PATIENCE)+trust.trust()-trust.resentment()>48;
            d=write(level,WickDay.start(center,b.getUUID(),a.getUUID(),sky,now,careful));
        }
        if(!a.getUUID().equals(diver?d.leonid():d.alix()))return false;
        d=resolve(level,d);
        if(diver)lining(a,d);
        if(d.hearing(sky))return talk(level,d,a,diver,now);
        if(d.next()>now && facingPartner(d,grip(a),now)){
            var other=partner(level,d,!diver);
            if(other!=null && a.distanceToSqr(other)<16){
                a.atLamp(false);
                face(a,other.getEyePosition());
                return true;
            }
        }
        if(d.result()==PENDING){
            if(d.choice()==WickDay.PROMISE && diver && sky>=d.tomorrow() && sky<d.deadline() && hour>970){
                at(a,post(d,575),Vec3.atCenterOf(post(d,575)).add(0,1,2));
                return true;
            }
            return false;
        }
        if(d.hand()<PASSED || d.hand()==MENDING){
            if(sky<d.tomorrow() || hour<1300 || hour>11500)return false;
            return meet(level,d,a,diver,now);
        }
        if(d.light()<3 && sky>=d.tomorrow() && hour>=10100 && hour<13200){
            if(!diver && approach(level,d,a,now,hour))return true;
            if(hour>=11200)return signal(level,d,a,diver,sky,now);
        }
        return false;
    }
    private static final String[] OPENING={
        "alix/wick","leonid/pier","alix/shoe","leonid/shell","alix/tonight","leonid/one",
        "alix/watch","leonid/other","alix/home","leonid/hem","alix/pocket","leonid/saved"
    };
    private static boolean talk(ServerLevel level,WickDay d,OathholdCitizen a,boolean diver,long now){
        var b=partner(level,d,!diver);
        if(b==null || b.distanceToSqr(a)>16*16 || b.isSleeping() || b.hurtTime>0)return false;
        var place=post(d,diver?575:577);
        if(!at(a,place,b.getEyePosition()))return true;
        long cue=grip(a);
        if(action(cue)!=SPEAK || age(cue,now)>109)pose(a,SPEAK,now);
        if(!diver || d.next()>now)return true;
        if(!here(b,post(d,577)) || !together(a,b) || Utterance.speaking(a) || Utterance.speaking(b))return true;
        int line=d.turn();
        if(line==4 || line==8){
            Life.remember(a,b,CONFIDENCE,line==4?WICK:LAMP);
            Life.remember(b,a,CONFIDENCE,line==4?WICK:LAMP);
        }
        String key=OPENING[line];
        boolean listen=key.startsWith("alix/");
        var who=listen?b:a;
        int length=say(who,listen?a:b,key,line==8?Utterance.QUIET:Utterance.STREET);
        write(level,d.at(line+1,now+length+(line==3 || line==8?19:7)));
        return true;
    }
    private static boolean meet(ServerLevel level,WickDay d,OathholdCitizen a,boolean diver,long now){
        var b=partner(level,d,!diver);
        boolean repair=d.hand()==MENDING;
        // The coat stays with its wearer. The afternoon task can wait
        // if either worker is needed elsewhere, injured or behind a wall.
        if(!ready(b) || b.distanceToSqr(a)>15*15){stop(a);return false;}
        var place=post(d,diver?576:577);
        if(!at(a,place,b.getEyePosition())){stop(a);return true;}
        if(!diver || now<d.next())return true;
        if(!here(b,post(d,577)) || !BreadPass.inReach(a.position().subtract(b.position())) ||
            !a.hasLineOfSight(b) || Utterance.speaking(a) || Utterance.speaking(b)){
            stop(a);stop(b);
            return true;
        }
        if(repair){
            if(!WickStock.use(a.getInventory()))return false;
            var sewn=write(level,d.handling(MENDED,now+81));
            Life.remember(a,b,REPAIR,POCKET);
            Life.remember(b,a,SHARED,POCKET);
            if(sewn.apology())Life.remember(a,sewn.visitor(),REPAIR,POCKET,b,1);
            lining(a,sewn);
            pose(b,SEW,now);
            pose(a,REACH,now);
            say(b,a,"alix/sew",Utterance.QUIET);
            return true;
        }
        if(d.hand()==EMPTY){
            if(!WickStock.prepare(d,a.getInventory()))return false;
            int pause=52;
            if(d.result()!=CLEAN){
                pose(a,PULL,now);
                pause=say(a,b,d.cut()?"leonid/cut":"leonid/braid",Utterance.STREET);
                if(d.result()==MISSED)Life.remember(a,d.visitor(),FORGOT,WICK,null,0);
            }
            write(level,d.handling(READY,now+pause+7));
            return true;
        }
        if(d.hand()==READY){
            if(WickStock.slot(b.getInventory(),true)<0 || WickStock.slot(a.getInventory(),false)<0)return false;
            int pause=say(a,b,"leonid/give",Utterance.STREET);
            write(level,d.handling(OFFERED,now+pause+5));
            return true;
        }
        // Only an uninterrupted meeting may move a stack. Restart the
        // short reach after interruption, without consuming another seam.
        long cue=grip(a),other=grip(b);
        if(action(cue)!=GIVE || action(other)!=TAKE || cue>>>6!=other>>>6 || age(cue,now)>=PASS_TICKS){
            pose(a,GIVE,now);pose(b,TAKE,now);
            return true;
        }
        int t=age(cue,now);
        if(t<CONTACT)return true;
        if(t>CONTACT+2 || !WickStock.transfer(a.getInventory(),b.getInventory()))return false;
        a.setAttached(Data.GRIP,cue|RECEIVED);
        b.setAttached(Data.GRIP,other|RECEIVED);
        write(level,d.handling(PASSED,now+PASS_TICKS-CONTACT));
        level.playSound(null,a.blockPosition(),house("pocket",SoundEvents.WOOL_HIT),SoundSource.NEUTRAL,.53F,.92F);
        if(d.choice()==BLAME){
            Life.remember(a,b,RIVAL,POCKET);
            Life.remember(b,a,APOLOGY,POCKET);
        }else{
            Life.remember(b,a,d.cut()?COVERED:REPAIR,WICK);
            Life.remember(a,b,d.cut()?SHARED:LifeHistory.Event.KEPT,WICK);
        }
        if(d.result()==CLEAN)say(b,a,"alix/thread",Utterance.QUIET);
        if(d.owns(d.visitor()) && d.choice()!=BLAME){
            // Alix learns of the helper from the person who carried the
            // thread. Only Leonid knows about an unkept private promise.
            if(d.result()==CLEAN)Life.remember(b,d.visitor(),HELP,WICK,a,1);
            if(d.choice()==UNPICK)Life.remember(b,d.visitor(),SHARED,POCKET,a,0);
        }
        return true;
    }
    private static boolean approach(ServerLevel level,WickDay d,OathholdCitizen a,long now,int hour){
        if(d.light()!=0 || d.hand()!=PASSED && d.hand()!=MENDED || !d.friends(d.visitor()))return false;
        if(d.invitation()!=SILENT && d.invitation()!=WickDay.INVITED)return false;
        if(!(level.getEntity(d.visitor()) instanceof ServerPlayer p))return false;
        long wait=a.getAttachedOrElse(Data.APPROACH,0L);
        if(d.invitation()==SILENT){
            if(hour>=10900 || now<d.next() || a.tickCount%13!=0 || !close(p,a,10) ||
                abs(p.getY()-a.getY())>.7 || p.distanceToSqr(Vec3.atBottomCenterOf(post(d,575)))>9*9 ||
                !Knock.begin(p,a))return false;
            a.setAttached(Data.APPROACH,wait=now+327);
            d=write(level,d.invite(WickDay.INVITED));
            Life.remember(a,p,LifeHistory.Event.INVITED,LAMP);
            Life.remember(p,a,LifeHistory.Event.INVITED,LAMP);
            say(a,p,"alix/come",Utterance.CALL);
        }
        if(now>=wait || hour>=11100 || !close(p,a,12) || !Knock.peaceful(p)
            || !Knock.free(p,a) || Knock.space(p).frequency()==Knock.NEVER){
            Knock.finish(p,a);
            a.removeAttached(Data.APPROACH);
            return false;
        }
        if(p.distanceToSqr(a)>2.8*2.8 && abs(p.getY()-a.getY())<.67){
            if(a.tickCount%7==0)a.getNavigation().moveTo(p,.4);
            a.getLookControl().setLookAt(p,36,24);
            a.atLamp(false);
            return true;
        }
        face(a,p.getEyePosition());
        a.atLamp(false);
        return true;
    }
    private static boolean signal(ServerLevel level,WickDay d,OathholdCitizen a,boolean diver,long sky,long now){
        if(diver && !d.happy())return false;
        int hour=floorMod(sky,DAY);
        if(d.light()==2 && now>=d.next()){
            if(diver)return false;
            var sealed=d.finish(now);
            write(level,sealed);
            if(sealed.invitation()==JOINED){
                Life.remember(a,d.visitor(),SHARED,LAMP,null,0);
                if(level.getEntity(d.visitor()) instanceof ServerPlayer p)Life.remember(p,a,SHARED,LAMP);
            }else if(sealed.invitation()==ABSENT)Life.remember(a,d.visitor(),FORGOT,LAMP,null,0);
            var friend=partner(level,d,true);
            if(d.happy() && together(a,friend))say(friend,a,"leonid/answer",Utterance.QUIET);
            return false;
        }
        if(!diver && d.light()==1 && now<d.next() && action(grip(a))==RAISE && age(grip(a),now)<59){
            at(a,post(d,575),Vec3.atCenterOf(lamp(d,575)));
            return true;
        }
        var place=post(d,d.light()==0?575:579);
        var lamp=lamp(d,d.light()==0?575:579);
        if(diver){
            at(a,post(d,577).offset(0,0,1),Vec3.atCenterOf(lamp));
            return true;
        }
        if(!level.hasChunkAt(lamp) || !level.getBlockState(lamp).is(Blocks.LANTERN))return false;
        if(!at(a,place,Vec3.atCenterOf(lamp)) || hour<DUSK || now<d.next() || Utterance.speaking(a))return true;
        if(sky<d.litAt() || d.light()>=2)return true;
        // One length makes both tips. Movement between the two actual
        // lamp brackets is required before the second signal.
        var raised=grip(a);
        if(action(raised)!=RAISE || age(raised,now)>47){
            pose(a,RAISE,now);
            return true;
        }
        if(age(raised,now)<23)return true;
        if(d.light()==0 && !WickStock.use(a.getInventory()))return false;
        boolean present=level.getEntity(d.visitor()) instanceof ServerPlayer p && close(p,a,9);
        int time=say(a,partner(level,d,true),d.light()==0?"alix/one":"alix/two",Utterance.STREET);
        write(level,d.flash(sky,now+time+20,present));
        level.playSound(null,lamp,house("latch",SoundEvents.LANTERN_HIT),SoundSource.NEUTRAL,.55F,d.light()==0?.89F:1.19F);
        level.sendParticles(ParticleTypes.SMALL_FLAME,lamp.getX()+.5,lamp.getY()+.24,lamp.getZ()+.5,9,.14,.11,.13,.029);
        level.sendParticles(ParticleTypes.END_ROD,lamp.getX()+.5,lamp.getY()+.4,lamp.getZ()+.5,15,.19,.24,.17,.047);
        return true;
    }
    static int say(OathholdCitizen a,@Nullable LivingEntity to,String key,int volume){
        if(volume==Utterance.PRIVATE && to instanceof ServerPlayer p)a.setAttached(Data.PRIVATE,p.getUUID());
        else a.removeAttached(Data.PRIVATE);
        int sound=Utterance.begin(a,to,null,key,volume);
        if(sound>0)return sound;
        // The same text remains available without a matching local take.
        String words=WickConversation.text("voice."+key.replace('/','.')).getString();
        var level=(ServerLevel)a.level();
        for(var p:level.players()){
            if(volume==Utterance.PRIVATE && p!=to || !close(p,a,volume==Utterance.QUIET?6:11))continue;
            Aside.to(p,a,a.stevedore().name(),words,p==to);
        }
        return clamp(20+words.length(),55,156);
    }
    static void closePage(OathholdCitizen a,ServerPlayer p){
        if(!p.getUUID().equals(a.getAttached(Data.PRIVATE)))return;
        a.removeAttached(Data.PRIVATE);
        Utterance.stop(a);
    }
    static void release(OathholdCitizen a,ServerPlayer p){
        a.removeAttached(Data.APPROACH);
        Knock.finish(p,a);
    }
}
