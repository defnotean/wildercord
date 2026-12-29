package dev.wildercord.world.sites.oathhold;

import static dev.wildercord.content.WildercordSounds.house;

import dev.wildercord.Wildercord;
import dev.wildercord.folk.Aside;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.folk.FolkTalk.Choice;
import dev.wildercord.folk.FolkTalk.Page;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.LifeHistory.Event;
import dev.wildercord.folk.Temperament.Trait;
import dev.wildercord.folk.Utterance;
import java.util.ArrayList;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.world.sites.oathhold.BehindTheCurtain.*;
import static dev.wildercord.world.sites.oathhold.SpareRod.*;
import static dev.wildercord.world.sites.oathhold.GlassVoice.ask;
import static java.lang.Math.*;

/** The dancer keeps the basket and the spare. A player owns their
 * own tackle, choice of company and fish. Neither controls the other. */
final class StillWater {
    private StillWater(){}
    private static final class Data {
        static final AttachmentType<SpareRod> TRIP=AttachmentRegistry.create(
            Wildercord.id("dyewater"),b->b.persistent(SpareRod.CODEC));
        static final AttachmentType<Direction> DIRECTION=AttachmentRegistry.create(
            Wildercord.id("dyewater_direction"),b->{});
        static void init(){}
    }
    static void init(){Data.init();}
    static @Nullable SpareRod trip(OathholdCitizen a){return a.getAttached(Data.TRIP);}
    private static SpareRod remember(OathholdCitizen a,SpareRod e){
        if(e!=trip(a))a.setAttached(Data.TRIP,e);
        return e;
    }
    private static final String PLACE="dyewater";
    private static boolean dancer(OathholdCitizen a){return a.atSill()==SillFolk.get(CottonDay.DANCER);}
    private static boolean close(OathholdCitizen a,@Nullable ServerPlayer p,int range){
        return p!=null && p.isAlive() && !p.isSpectator() && p.level()==a.level() &&
            p.distanceToSqr(a)<range*range && !p.isInvisible() && a.hasLineOfSight(p);
    }
    private static int score(ServerPlayer p){return p.getStats().getValue(Stats.CUSTOM.get(Stats.FISH_CAUGHT));}
    private static void say(OathholdCitizen a,ServerPlayer p,String key){
        Utterance.begin(a,p,null,"esme/"+key,a.distanceToSqr(p)>34?Utterance.CALL:Utterance.PRIVATE);
    }
    // Keep at most one pending instruction. It belongs to this friend,
    // this stop on the walk, and only the next few seconds.
    record Direction(UUID guest,int phase,long when,String words){
        boolean applies(@Nullable SpareRod e,long now,long sky){
            return e!=null && e.invited(guest) && e.phase()==phase && now>=when && now-when<180
                && e.clock(sky,now).phase()==phase;
        }
    }
    private static void call(OathholdCitizen a,ServerPlayer p,int phase,String how){
        a.setAttached(Data.DIRECTION,new Direction(p.getUUID(),phase,a.level().getGameTime(),how));
    }
    private static void deliver(OathholdCitizen a,ServerLevel level,@Nullable SpareRod e,long now,long sky){
        var q=a.getAttached(Data.DIRECTION);
        if(q==null)return;
        if(q.applies(e,now,sky) && level.getEntity(q.guest()) instanceof ServerPlayer p
                && Knock.peaceful(a) && Knock.peaceful(p) && Knock.free(p,a) && !FolkTalk.listening(p,a)){
            // An instruction should not talk over the spoken invitation
            // or replace a player's rod, meal or conversation controls.
            if(Utterance.speaking(a) || Utterance.listening(p) || FolkTalk.inConversation(p)
                    || p.containerMenu!=p.inventoryMenu || p.isUsingItem())return;
            if(close(a,p,16) && !OathholdLaw.isWanted(p) && !OathholdJustice.isPersecuted(p))
                Aside.to(p,a,a.atSill().name(),q.words(),true);
        }
        a.removeAttached(Data.DIRECTION);
    }
    private static void note(OathholdCitizen a,ServerPlayer p,Event what,String why){
        Life.remember(a,p,what,why);
        Life.remember(p,a,what,why);
    }

    private static @Nullable SpareRod lookFor(OathholdCitizen a,ServerLevel level,@Nullable SpareRod before,long now,long sky){
        if(!evening(sky) || a.tickCount%21!=0 || level.isThundering() || Utterance.speaking(a))return null;
        if(before!=null && (before.phase()==MISSED || before.phase()==REFUSED ||
            now-before.changed()<1466 || sky<day(before.last())+48000))return null;
        var d=SilkStreet.today(a);
        if(d==null || sky<d.day()*24000+48000 || d.timeOff(sky))return null;
        if(!(level.getEntity(d.visitor()) instanceof ServerPlayer p) || !close(a,p,17))return null;
        var tie=Life.toward(a,p.getUUID());
        boolean mended=Life.history(a).last(p.getUUID(),Event.REPAIR)!=null;
        if(!tie.open() || !(d.friend(p.getUUID()) || mended))return null;
        if(!Dyewater.open(level,d.street()) || !Knock.begin(p,a))return null;
        a.triggerWorkSwing();
        say(a,p,before!=null && before.mark(JOKE)?"return":"found");
        return seek(p.getUUID(),sky,now,before==null?FishBasket.NEW:before.basket()).waitFor(now,72);
    }
    static boolean step(OathholdCitizen a,SillFolk f){
        if(f.id()!=CottonDay.DANCER || !(a.level() instanceof ServerLevel level))return false;
        long now=level.getGameTime(),sky=level.getOverworldClockTime();
        SpareRod e=trip(a);
        deliver(a,level,e,now,sky);
        if(e==null || e.over()){
            var next=lookFor(a,level,e,now,sky);
            if(next==null)return false;
            e=remember(a,next);
        }
        var p=level.getEntity(e.guest()) instanceof ServerPlayer friend && !friend.isSpectator()?friend:null;
        var b=e.clock(sky,now);
        if(b!=e){
            endCast(a);
            if(b.phase()==MISSED)Life.remember(a,b.guest(),Event.FORGOT,PLACE,null,0);
            if((b.over() || b.phase()==HOME) && p!=null)Knock.finish(p,a);
            e=remember(a,b);
        }
        if(e.over() || e.phase()==LATER || sky<e.earliest() && e.waiting())return false;
        var city=ThreadBook.city(a);
        a.atLamp(false);
        boolean here=close(a,p,10);
        if(here)e=remember(a,e.within(now));
        if(e.phase()==HOME)return home(a,p,e,city,now,here);
        // A person keeping an appointment cannot see a remote fight
        // or a spectator. Only react to trouble in their own company.
        if(a.hurtTime>0 || level.isThundering() || here &&
                (!Knock.peaceful(p) || OathholdLaw.isWanted(p) || OathholdJustice.isPersecuted(p))){
            endCast(a);
            if(p!=null)Knock.finish(p,a);
            remember(a,e.stage(e.onRoad()?HOME:PARTED,now));
            return true;
        }
        if(e.phase()==WAIT){
            var meeting=city.offset(-141,1,159);
            if(!walk(a,meeting,.538,.796))return true;
            if(!e.mark(HERE))e=remember(a,e.note(HERE));
            if(here){
                face(a,p.getEyePosition());
                if(!e.mark(CALLED) && Knock.free(p,a) && Knock.space(p).frequency()!=Knock.NEVER){
                    say(a,p,"found");
                    call(a,p,WAIT,"You made it. Talk to me here.");
                    remember(a,e.note(CALLED));
                }
            }
            return true;
        }
        if(p==null || p.distanceToSqr(a)>18*18 || p.isInvisible() || !Knock.free(p,a)){
            a.getNavigation().stop();endCast(a);return true;
        }
        if(e.phase()==FIND || e.phase()==OFFER){
            if(!close(a,p,18) || Knock.space(p).frequency()==Knock.NEVER){
                a.getNavigation().stop();
                if(Knock.space(p).frequency()==Knock.NEVER){
                    Knock.finish(p,a);
                    remember(a,e.stage(PARTED,now));
                }
                return true;
            }
            if(e.phase()==FIND && a.distanceToSqr(p)>6.93){
                if(a.tickCount%11==0 || a.getNavigation().isDone() && a.tickCount%6==0)
                    a.getNavigation().moveTo(p,.501+Life.trait(a,Trait.SOCIABILITY)*.0031);
                a.getLookControl().setLookAt(p,26,20);
                return true;
            }
            face(a,p.getEyePosition());
            if(e.phase()==FIND && now>=e.next() && a.distanceToSqr(p)<=7.9){
                note(a,p,Event.INVITED,PLACE);
                if(e.basket().spare())say(a,p,"fish");
                call(a,p,OFFER,invitation(e.basket()));
                remember(a,e.stage(OFFER,now));
            }
            return true;
        }
        if(!here && e.phase()!=FISH && e.phase()!=FIRE){
            a.getNavigation().stop();
            if(a.hasLineOfSight(p))face(a,p.getEyePosition());
            return true;
        }
        if(e.phase()==READY || e.phase()==OUT){
            outward(a,p,level,city,e,now);return true;
        }
        if(e.phase()==FISH){bank(a,p,level,city,e,now);return true;}
        if(e.phase()==FIRE || e.phase()==EAT){lunch(a,p,level,city,e,now);return true;}
        return false;
    }
    private static BlockPos street(BlockPos city,int k){
        return switch(k){
            case 0->city.offset(-137,1,159);
            case 1->city.offset(-129,1,159);
            case 2->city.offset(-126,1,157);
            default->Dyewater.bank(city);
        };
    }
    private static void outward(OathholdCitizen a,ServerPlayer p,ServerLevel level,BlockPos city,SpareRod e,long now){
        if(!Dyewater.open(level,city)){
            call(a,p,HOME,"The bank’s washed out. Let's go back.");
            remember(a,e.stage(HOME,now));return;
        }
        if(e.phase()==READY){
            face(a,p.getEyePosition());
            if(now<e.next())return;
            e=remember(a,e.stage(OUT,now));
        }
        double gap=a.distanceTo(p);
        if(now-e.changed()>436){
            call(a,p,HOME,"Can't get round this. I'll see you at the theatre.");
            remember(a,e.stage(HOME,now));return;
        }
        var target=street(city,e.leg());
        boolean leads=p.distanceToSqr(Vec3.atBottomCenterOf(target))<a.distanceToSqr(Vec3.atBottomCenterOf(target));
        if(!leads && gap>(e.leg()==1?5.16:5.84)){
            face(a,p.getEyePosition());return;
        }
        if(e.leg()==1 && !e.mark(WALK) && !Utterance.speaking(a)){
            say(a,p,"walk");e=remember(a,e.note(WALK));
        }
        if(!walk(a,target,leads?.717:gap<3?.57:.437,e.leg()==3?.525:.84))return;
        if(e.leg()<3){remember(a,e.turn(now));return;}
        face(a,Vec3.atCenterOf(Dyewater.hook(city)));
        note(a,p,Event.TRIP,PLACE);
        call(a,p,FISH,"The left side’s mine. Cast from the planks on the right.");
        remember(a,e.fish(score(p),now).note(TOGETHER));
    }

    private static void endCast(OathholdCitizen a){
        if(a.line()!=0)a.line(0);
    }
    /** The same clock and hit feed the bank splash, line and landed
     * fish. A lost line before LAND leaves no item. The landing is a
     * single server transition even if someone asks a question. */
    private static void bank(OathholdCitizen a,ServerPlayer p,ServerLevel level,BlockPos city,SpareRod e,long now){
        if(!Dyewater.open(level,city)){
            endCast(a);
            remember(a,e.stage(HOME,now));return;
        }
        if(!walk(a,Dyewater.bank(city),.41,a.line()==0?.581:.924)){
            endCast(a);
            if(now-e.changed()>859)remember(a,e.stage(HOME,now));
            return;
        }
        BlockPos water=Dyewater.hook(city);
        face(a,Vec3.atCenterOf(water));
        if(close(a,p,6) && score(p)>e.baseline() && !e.mark(THEIR_FISH)){
            if(!e.quiet())say(a,p,"bite2");
            note(a,p,Event.CATCH,"your_line");
            e=remember(a,e.note(THEIR_FISH));
        }
        if(a.line()==0){
            if(e.basket().raw()+e.basket().hot()>=6 || e.casts()>=4){
                if(!e.mark(OFFERED)){
                    if(!e.quiet())call(a,p,FISH,supper(e.basket()));
                    remember(a,e.note(OFFERED));
                }
                return;
            }
            if(now<e.next())return;
            // A patient caster recovers more of the strikes. Losing one
            // is a possibility on every outing, not a scripted second cast.
            var random=a.getRandom();
            int loss=clamp(33-Life.trait(a,Trait.PATIENCE)/5-(level.isRaining()?5:0),9,33);
            int fish=random.nextInt(100)<loss?0:random.nextInt(5)<3?1:2;
            a.line(QuayAngler.pack(now,0,fish));
            return;
        }
        long code=a.line();
        int t=(int)(now-QuayAngler.start(code)),fish=QuayAngler.fish(code);
        if(t==QuayAngler.THROW)level.playSound(null,a.blockPosition(),house("line",SoundEvents.FISHING_BOBBER_THROW),SoundSource.NEUTRAL,.42F,1.01F);
        if(t==QuayAngler.WET || t==QuayAngler.BITE && fish!=0){
            level.sendParticles(ParticleTypes.SPLASH,water.getX()+.5,water.getY()+1.,water.getZ()+.5,
                t==QuayAngler.WET?6:16,.216,.08,.262,.074);
            level.playSound(null,water,house(t==QuayAngler.WET?"float":"catch",SoundEvents.FISHING_BOBBER_SPLASH),SoundSource.NEUTRAL,.39F,1.105F);
        }
        if(t==QuayAngler.BITE-29 && fish!=0 && !e.quiet() && !e.mark(THROWN) && close(a,p,6) && !Utterance.speaking(a)){
            say(a,p,"bite");e=remember(a,e.note(THROWN));
        }
        if(t>=QuayAngler.LAND && e.next()<=QuayAngler.start(code)){
            if(fish!=0){
                level.playSound(null,a.blockPosition(),house("drop",SoundEvents.FISHING_BOBBER_RETRIEVE),SoundSource.NEUTRAL,.51F,1.157F);
                Life.remember(a,p,Event.CATCH,fish==1?"cod":"salmon");
            }else if(close(a,p,6)){
                note(a,p,Event.LOST_FISH,"loose_line");
                if(!e.quiet() && !e.mark(JOKE) && !Utterance.speaking(a)){
                    say(a,p,"boot");e=remember(a,e.note(JOKE));
                }
            }
            if(e.quiet() && !e.mark(LISTENED) && close(a,p,6) && !Utterance.speaking(a)){
                note(a,p,Event.SHARED,"quiet_cast");
                e=e.note(LISTENED);
            }
            e=remember(a,e.reel(fish,now,61+a.getRandom().nextInt(44)));
            if(fish!=0 && e.basket().raw()>=2 && !e.mark(OFFERED) && close(a,p,6)){
                if(!e.quiet())call(a,p,FISH,supper(e.basket()));
                remember(a,e.note(OFFERED));
            }
        }
        if(t>=QuayAngler.CAST)endCast(a);
    }

    // The original movement goal keeps the rod or pan while hands
    // are occupied. Opening dialogue must not start a walk to the shop
    // or run the fishing clock a second time on the same tick.
    static boolean handsBusy(OathholdCitizen a,java.util.UUID visitor){
        var e=trip(a);
        return e!=null && e.beside(visitor);
    }

    /** Do not place or destroy blocks in a player's town. The hearth
     * has to be there. Start with a flint spark, then work at the
     * glowing grate, and cover the coals after handing out supper. */
    private static boolean hearth(ServerLevel l,BlockPos city){
        var stove=Dyewater.stove(city);
        if(!l.hasChunkAt(stove))return false;
        var b=l.getBlockState(stove);
        return b.is(Blocks.CAMPFIRE) && !b.getValue(BlockStateProperties.WATERLOGGED)
            && l.getBlockState(stove.above()).isAir() && l.getBlockState(stove.south()).is(Blocks.BARREL);
    }
    static final long TENDING=1L<<59, DINING=1L<<60;
    private static void lunch(OathholdCitizen a,ServerPlayer p,ServerLevel level,BlockPos city,SpareRod e,long now){
        var place=Dyewater.stove(city);
        if(!hearth(level,city) && e.phase()==FIRE){
            call(a,p,HOME,"The stove is out. The fish are still in my basket.");
            endCast(a);remember(a,e.stage(HOME,now));return;
        }
        var spot=e.phase()==FIRE?place.east():place.offset(1,0,1);
        if(!walk(a,spot,.471,.476)){
            if(a.line()!=0)endCast(a);
            if(now-e.changed()>388)remember(a,e.stage(HOME,now));
            return;
        }
        if(e.phase()==FIRE){
            face(a,Vec3.atCenterOf(place));
            if(a.line()==0){
                level.playSound(null,place,SoundEvents.FLINTANDSTEEL_USE,SoundSource.NEUTRAL,.45F,.788F);
                a.line(TENDING | now);
                e=remember(a,e.waitFor(now,149));
            }
            if(now%5==0){
                level.sendParticles(ParticleTypes.FLAME,place.getX()+.5,place.getY()+.43,place.getZ()+.5,
                    4,.183,.067,.151,.008);
                level.sendParticles(ParticleTypes.SMOKE,place.getX()+.5,place.getY()+.56,place.getZ()+.5,1,.073,.08,.077,.021);
            }
            if(now%39==0)level.playSound(null,place,SoundEvents.CAMPFIRE_CRACKLE,SoundSource.NEUTRAL,.6F,1.16F);
            if(now>=e.next()){
                endCast(a);
                level.playSound(null,place,SoundEvents.FIRE_EXTINGUISH,SoundSource.NEUTRAL,.29F,1.181F);
                call(a,p,EAT,"Mind the bones. Take your share.");
                remember(a,e.stage(EAT,now).pack(e.basket().toast()).note(COOKED));
            }
            return;
        }
        face(a,p.getEyePosition());
        if(a.line()==0 && !e.mark(MEAL) && (e.basket().hot()>=2 || e.basket().bread()>0))a.line(DINING|now);
        if((a.line()&DINING)!=0){
            long elapsed=now-(a.line()&~DINING);
            if(elapsed%8==5)level.playSound(null,a.blockPosition(),SoundEvents.GENERIC_EAT.value(),SoundSource.NEUTRAL,.25F,1.17F);
            if(elapsed>49){
                var bag=e.basket().take(true);
                if(bag!=e.basket()){
                    Life.remember(a,p,Event.FED,"plank_supper");
                    e=remember(a,e.pack(bag).note(MEAL));
                }
                endCast(a);
            }
        }
        if(now-e.changed()>701){
            if(close(a,p,6))say(a,p,"home");
            endCast(a);remember(a,e.stage(HOME,now).waitFor(now,83));
        }
    }

    private static boolean home(OathholdCitizen a,@Nullable ServerPlayer p,SpareRod e,BlockPos city,long now,boolean here){
        if(e.next()>now){
            if(here)face(a,p.getEyePosition());
            return true;
        }
        int k=e.leg();
        double speed=.567;
        if(here && p!=null && a.distanceToSqr(p)>21 && now-e.changed()<146){
            face(a,p.getEyePosition());return true;
        }
        if(!walk(a,k>=3?a.workplace():street(city,2-k),speed,.84))return true;
        if(k<3){
            remember(a,e.turn(now));return true;
        }
        if(here && p!=null && e.mark(TOGETHER)){
            face(a,p.getEyePosition());
            note(a,p,Event.RETURN,e.mark(SHARED) && e.mark(COOKED)?"fish_supper":"pool_walk");
            call(a,p,FINISHED,e.mark(COOKED)?"You take the long way. I'll carry the pan.":"Back in time for the curtain.");
        }
        if(p!=null)Knock.finish(p,a);
        remember(a,e.stage(e.mark(TOGETHER)?FINISHED:PARTED,now));
        return true;
    }

    static final int CHAT=60, ACCEPT=61, ANOTHER=62, NO=63, PEACE=64, SPARE=65,
        LEAVE=66, STORY=67, SHARE=68, FRY=69, BREAD=70, PLATE=71, KEEP=72, OWN=73, BOTH=74, CANCEL=75,
        QUIET=76, AGAIN=77;
    static boolean rodTalk(OathholdCitizen a,ServerPlayer p){
        if(!dancer(a) || !p.getMainHandItem().is(Items.FISHING_ROD))return false;
        var e=trip(a);
        return e!=null && e.own(p.getUUID(),a.level().getOverworldClockTime()) &&
            e.phase()>=READY && e.phase()<=EAT;
    }
    static Page add(OathholdCitizen a,ServerPlayer p,Page page){
        if(!dancer(a))return page;
        var e=trip(a);
        if(e==null || !e.invited(p.getUUID()) || e.phase()==FIND || e.phase()==PARTED)return page;
        String title=switch(e.phase()){
            case OFFER,WAIT->"You were looking for me?";
            case LATER->"Where shall we meet?";
            case MISSED->"I'm sorry about yesterday.";
            case REFUSED->"About the walk…";
            case READY,OUT->"Which way to the pool?";
            case FINISHED->e.mark(JOKE)?"Still got both boots?":"Remember our evening?";
            case FIRE,EAT->"How's supper?";
            default->"Can we talk a moment?";
        };
        var menu=new ArrayList<>(page.menu());
        menu.add(0,ask(title,CHAT));
        String subject=where(e);
        return new Page(subject.isEmpty()?page.words():Component.literal(subject),menu,page.remember());
    }
    static String where(SpareRod e){
        return switch(e.phase()){
            case OFFER->"I can get away for an hour. Have you seen the little pool by the dye works?";
            case WAIT->e.mark(HERE)?"You came! I was beginning to count the buttons in that window.":"Catch me at the window. Let me get my things.";
            case LATER->"I've set the basket by the door. Valo nearly tripped over it twice.";
            case READY,OUT->e.basket().spare()?"Here, feel how light this one is.":"Mind your tip under the awnings.";
            case FISH->e.mark(THEIR_FISH)?"You saw that tiny dip before I did. I nearly told you to wait!":
                e.mark(CATCH)?"See the rings by the arch? There’s another one.":"Let the current take the line. Just keep your thumb there.";
            case FIRE->"Stand this side of me. The oil spits.";
            case EAT->e.mark(TAKEN)?"Save room for the last few crumbs.":"There. That edge is crisp. Go on.";
            case HOME->"Wait for me at the copper lamp. I need to empty the pan.";
            case MISSED->"The lamps came on. I was still looking up every time I heard feet.";
            default->"";
        };
    }
    private static Page reply(String line,Choice... menu){return new Page(Component.literal(line),0,menu);}
    private static Choice again(){return ask("One more thing.",CHAT);}
    private static Choice street(){return ask("Back to the windows.",0);}
    private static Choice finish(){return ask("Walk me home?",LEAVE);}
    private static boolean pack(ServerPlayer p,net.minecraft.world.item.Item food){
        if(p.getInventory().getFreeSlot()<0)return false;
        var gift=new ItemStack(food);
        return p.getInventory().add(gift) && gift.isEmpty();
    }
    private static boolean remove(ServerPlayer p,net.minecraft.world.item.Item food){
        var bag=p.getInventory();
        for(int i=0;i<36;i++){
            var s=bag.getItem(i);
            if(s.is(food) && !s.isEmpty() && s.getComponentsPatch().isEmpty()){
                if(bag.removeItem(i,1).isEmpty())return false;
                bag.setChanged();return true;
            }
        }
        return false;
    }
    static String invitation(FishBasket b){
        return b.spare()?"A walk before sunset? Talk with an empty hand.":
            "I've just the one rod now. There's room beside me if you like. Come over with an empty hand.";
    }
    static String supper(FishBasket b){
        if(b.raw()>=2)return "Enough for two. Fancy supper? Talk to me with your rod.";
        if(b.raw()==1)return "One fish today. Would you like it cooked?";
        if(b.hot()>0)return "There's still some cooked fish in my basket. Shall we get back?";
        return "Four casts and four bare hooks. Did you bring a cod or a salmon?";
    }
    static String recall(SpareRod e){
        if(e.mark(LISTENED))return e.mark(COOKED)?
            "That hush at the pool. Then the first drop of oil hit the pan and I nearly jumped out of my shoes.":
            "I could hear the thread slipping through the rings on my rod. I liked sitting there with you.";
        if(e.mark(COOKED))return "I gave the pan back to Valo. He took one sniff and opened every window.";
        if(e.mark(SHARED))return "I had crumbs in my cuff all through rehearsal. Thank you for sharing that loaf.";
        if(e.mark(THEIR_FISH))return "You went so still when it bit. I thought you'd nodded off.";
        return e.mark(CATCH)?"I still have a scale stuck to the inside of my cuff.":"The bobbing, the waiting, the long way back.";
    }
    private static Choice company(SpareRod e){
        return e.mark(HUSH)?ask("Let's talk again.",AGAIN):ask("Can we fish quietly?",QUIET);
    }
    private static Page welcome(SpareRod e){
        return reply("Hua's back at her loom. I've an hour before rehearsal. The minnows at Dyewater are stealing every crumb I drop.",
            ask("Let's fish together.",ACCEPT),ask("Tomorrow at this time?",ANOTHER),ask("I'll pass this evening.",NO),
            ask("Please give me some space.",PEACE),street());
    }
    private static Page find(SpareRod e){
        var choices=new ArrayList<Choice>();
        if(e.basket().spare())choices.add(ask("May I have the spare rod?",SPARE));
        choices.add(ask("Did Hua finish the sleeve?",STORY));
        choices.add(ask("Let's turn back.",LEAVE));
        choices.add(company(e));
        choices.add(street());
        return new Page(Component.literal("We'll go east along the windows and turn left at the copper lamp. Look for the two red arches. I'll wait at the corner."),choices,0);
    }
    static Page answer(OathholdCitizen a,ServerPlayer p,int n){
        var e=trip(a);
        if(!dancer(a) || e==null || !e.invited(p.getUUID()) || !a.willing(p) || !close(a,p,6)
            || !Knock.peaceful(a) || !Knock.peaceful(p) || OathholdLaw.isWanted(p))return reply("Another time.",street());
        long now=a.level().getGameTime(),sky=a.level().getOverworldClockTime();
        var next=e.clock(sky,now);
        if(next.phase()!=e.phase())return reply("Let me check the time. Catch me again in a minute.",street());
        if(e.phase()==LATER && n==CHAT)return reply("I'll wait outside Hua's shop from mid-afternoon until the lamps come on tomorrow.",
            ask("I can't make it.",CANCEL),street());
        if(n==CANCEL && e.phase()==LATER){
            remember(a,e.stage(REFUSED,now));Knock.finish(p,a);
            return reply("Glad you told me. I'll take my mending after all.",street());
        }
        if(n==CHAT && e.phase()==FINISHED){
            if(e.mark(JOKE))say(a,p,"return");
            return reply(recall(e),ask("We'll do it again.",ANOTHER),street());
        }
        if(e.phase()==MISSED && n==CHAT){
            say(a,p,"miss");return reply("I kept looking for you between the stalls.",
                ask("Sorry. Can we try tomorrow?",ANOTHER),ask("I can't promise.",NO),street());
        }
        if(e.phase()==REFUSED && n==CHAT)return reply("I won't bring it up again. If you change your mind, tell me.",
            ask("Can we try tomorrow?",ANOTHER),street());
        if(n==ANOTHER && (e.phase()==OFFER || e.phase()==WAIT || e.phase()==MISSED || e.phase()==REFUSED || e.phase()==FINISHED)){
            if(e.phase()==MISSED)Life.remember(a,p,Event.APOLOGY,PLACE);
            if(!Dyewater.open((ServerLevel)a.level(),ThreadBook.city(a)))return reply("The jetty's out of use. Let's leave it.",street());
            remember(a,e.arrange(sky,now));
            note(a,p,Event.PROMISE,PLACE);
            Knock.finish(p,a);say(a,p,"later");
            return reply("Outside the east window, tomorrow afternoon. I'll wait until the street lamps come on.",street());
        }
        if((n==PEACE || n==NO) && (e.phase()==OFFER || e.phase()==WAIT || e.phase()==MISSED)){
            say(a,p,"alone");note(a,p,Event.REFUSED,PLACE);
            Knock.finish(p,a);
            remember(a,e.stage(n==PEACE?REFUSED:PARTED,now));
            return reply(n==PEACE?"I'll wait for you to ask.":"Give my best to Hua.",street());
        }
        if(!e.own(p.getUUID(),sky))return reply("Come and see me by the east window.",street());
        if(e.phase()==OFFER || e.phase()==WAIT && e.mark(HERE)){
            if(n==CHAT)return welcome(e);
            if(n!=ACCEPT || !Dyewater.open((ServerLevel)a.level(),ThreadBook.city(a)) || !Knock.reserve(p,a,6380))
                return reply("It'll keep. We can arrange another day.",again());
            if(e.phase()==WAIT)note(a,p,Event.KEPT,PLACE);
            return find(remember(a,e.accept(sky,now)));
        }

        if(e.phase()<READY || e.phase()>HOME)return reply("I need a minute to get there.",street());
        if(n==LEAVE && e.phase()!=HOME){
            say(a,p,"home");endCast(a);
            remember(a,e.stage(HOME,now).waitFor(now,71));
            return reply("South to the lamps. You can come with me or linger by the water.",street());
        }
        if(n==SPARE && e.basket().spare() && e.phase()<=FISH){
            if(!pack(p,Items.FISHING_ROD))return reply("Make a little room. I'll hold it for now.",again());
            remember(a,e.pack(e.basket().giveRod()));note(a,p,Event.GIFT,"spare_rod");
            return reply("This one's yours. I wrapped the handle with the offcuts from my sleeve.",again());
        }
        if((n==QUIET || n==AGAIN) && e.phase()<=FISH){
            remember(a,e.hush(n==QUIET));
            return reply(n==QUIET?"Of course. Tap my sleeve when you're ready for a word.":
                e.mark(LISTENED)?"Did you hear the line hum? Just like the first string of a fiddle.":
                "I was trying to think of the name of that little red fly. Do you know it?",again(),street());
        }
        if(n==STORY){
            var d=SilkStreet.today(a);
            String opening=d!=null && d.cover()!=0?"I stood in for her. The spool drawer stuck and I sold a man the handle.":
                "Finished just before my entrance. She wanted to pin it on with me still in it.";
            return reply(opening+" There's a tiny silver fish sewn under my cuff. Ask me again when we're old and I'll show you.",
                ask("Did you learn to fish here?",BOTH),again());
        }
        if(n==BOTH)return reply("We'd run down here after rehearsal. I caught a ribbon on my first cast. It was still tied to my hair.",
            e.phase()<=FISH?company(e):again(),street());
        if(e.phase()==READY || e.phase()==OUT)return find(e);
        if(e.phase()==HOME)return reply("I like walking when the shops are closing. You can hear everyone counting.",street());
        var b=e.basket();
        if(n==BREAD && b.bread()==0 && !e.mark(MEAL) && !e.mark(SHARED)){
            if(!remove(p,Items.BREAD))return reply("Keep the good bread. A plain loaf will do.",again());
            remember(a,e.pack(b.loaf()).note(SHARED));say(a,p,"bread");note(a,p,Event.SHARED,"heel_of_bread");
            return reply("The crust's my favourite. Especially when it's a bit burnt.",again());
        }
        if(e.phase()==FISH && n==SHARE){
            if(!b.spare())return reply("You took the last one. Try a little more line.",again());
            return reply("For the two of us? I've the little rod and a pocketful of stories.",
                ask("May I have the spare rod?",SPARE),ask("About the sleeve…",STORY),again(),finish());
        }
        if(e.phase()==FISH && n==OWN && b.raw()+b.hot()<6){
            int added=remove(p,Items.COD)?1:remove(p,Items.SALMON)?2:0;
            if(added==0)return reply("Plain raw cod or salmon. We'll leave anything special alone.",again());
            remember(a,e.pack(b.add(added,false)));
            Life.remember(a,p.getUUID(),Event.HELP,"our_catch",null,1);
            return reply("Into the basket. I'll cook it with mine.",again());
        }
        if(n==FRY && e.phase()==FISH && b.raw()>0){
            if(!hearth((ServerLevel)a.level(),ThreadBook.city(a)))return reply("We need a dry hearth first.",again());
            endCast(a);
            remember(a,e.stage(FIRE,now));
            return reply("Watch the little coals under the pan. You'll see them go white. Talk to me again when you hear the hiss.",street());
        }
        if(n==KEEP && e.mark(CATCH) && e.phase()==FISH && b.raw()>0 && !e.mark(TAKEN)){
            if(!pack(p,b.cod()>0?Items.COD:Items.SALMON))return reply("I'll keep it here till you've got room.",again());
            remember(a,e.pack(b.fresh()).note(TAKEN));
            return reply("Wrap it twice. The smell gets in your clothes.",again());
        }
        if(n==PLATE && e.phase()==EAT && b.hot()>0 && !e.mark(TAKEN)){
            if(!pack(p,b.roast()>0?Items.COOKED_COD:Items.COOKED_SALMON))return reply("I don't want to drop it. Clear a space.",again());
            remember(a,e.pack(b.take(false)).note(SHARED|TAKEN));
            note(a,p,Event.SHARED,"fish_supper");
            return reply("Yours. Eat it while it's hot.",finish(),again());
        }
        if(e.phase()==FIRE)return reply("Listen. That's the skin curling up.",again(),finish());
        if(e.phase()==EAT){
            var menu=new ArrayList<Choice>();
            if(b.hot()>0 && !e.mark(TAKEN))menu.add(ask("I'll take a piece.",PLATE));
            if(!e.mark(MEAL) && !e.mark(SHARED) && b.bread()==0)menu.add(ask("Share a plain loaf.",BREAD));
            menu.add(ask("Tell me about your sleeve.",STORY));
            menu.add(finish());menu.add(street());
            return new Page(Component.literal(e.mark(MEAL)?"I always eat the corners first. Then the middle's all mine.":
                "We can stay a while. There's still some light on the water."),menu,0);
        }
        return catches(e,b);
    }
    static Page catches(SpareRod e,FishBasket b){
        var options=new ArrayList<Choice>();
        if(b.raw()>0)options.add(ask("Cook our fish.",FRY));
        if(b.raw()+b.hot()<6)options.add(ask("Add a plain cod or salmon.",OWN));
        if(!e.mark(SHARED) && b.bread()==0)options.add(ask("Share a plain loaf.",BREAD));
        if(e.mark(CATCH) && b.raw()>0 && !e.mark(TAKEN))options.add(ask("May I take one home raw?",KEEP));
        if(options.size()==4 && b.spare())options.add(ask("Your spare rod and the sleeve…",SHARE));
        else {
            options.add(ask("About the sleeve…",STORY));
            if(b.spare())options.add(ask("May I have the spare rod?",SPARE));
        }
        if(options.size()<5)options.add(company(e));
        options.add(finish());
        return new Page(Component.literal((e.mark(THEIR_FISH)?"Good hands! You let it run. ":"Sit by me a minute. ")+
            "In the basket now, "+b.cod()+" cod and "+b.salmon()+" salmon."),options,0);
    }
}
