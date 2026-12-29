package dev.wildercord.client.oathhold;

import dev.wildercord.aura.world.SectMember;
import dev.wildercord.content.WildercordSounds;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Near-field Foley from synchronized work and practice. No population
 * timer, no generic crowd. Sampling is entirely local to the listener.
 * Jobs with a real server result, e.g. a fish taking the bait, make
 * their own sound on that event and are intentionally absent here. */
public final class HearTheStreet {
    private HearTheStreet(){}
    private static final int CAP=18;
    private static ClientLevel room;
    private static final List<LivingEntity> near=new ArrayList<>(CAP);
    private static final Map<Integer,Long> due=new HashMap<>();
    private static final Map<String,Long> last=new HashMap<>();
    private static long scan,opportunity,clock,release;
    private static int sequence;
    private static final String HOUSE="house_";
    private static final String[] FORGE={"tongs","ring","heavy","billet","rasp","hone","bellows","sheet","quench","flue"};
    private static final String[] DINNER={"cups","lid","stir","chop","pour","wipe"};
    private static final String[] SCRIBE={"write","turn","write","tear","turn","write"};

    public static void register(){
        ClientTickEvents.END_CLIENT_TICK.register(HearTheStreet::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler,mc)->clear());
    }
    private static void clear(){
        room=null;near.clear();due.clear();last.clear();
        scan=opportunity=clock=release=0;sequence=0;
    }

    private static void tick(Minecraft mc){
        if(mc.level!=room){clear();room=mc.level;}
        var eye=mc.getCameraEntity();
        if(room==null || mc.player==null || eye==null || mc.isPaused() || !mc.player.isAlive())return;
        long now=room.getGameTime();
        if(clock==now)return;
        if(clock>now){clear();room=mc.level;}
        clock=now;
        if(now>=scan){
            scan=now+11;
            var sources=room.getEntitiesOfClass(LivingEntity.class,eye.getBoundingBox().inflate(18,6,18),
                e->e instanceof SectMember || e instanceof OathholdCitizen);
            sources.sort(Comparator.comparingDouble(who->who.distanceToSqr(eye)));
            near.clear();
            near.addAll(sources.subList(0,Math.min(sources.size(),CAP)));
            due.values().removeIf(t->t+140<now);
            last.values().removeIf(t->t+400<now);
        }
        if(now<release || near.isEmpty())return;
        int start=Math.floorMod(sequence++,near.size());
        for(int k=0;k<near.size();k++){
            LivingEntity actor=near.get((start+k)%near.size());
            if(actor.level()!=room || actor.isRemoved() || actor.isSilent() || !actor.isAlive()
                || actor.isSleeping() || actor.isInvisibleTo(mc.player) || actor.distanceToSqr(eye)>18*18
                || actor.hurtTime>0 || due.getOrDefault(actor.getId(),0L)>now)continue;
            int seed=actor.getUUID().hashCode() & 0x7fffffff;
            String sound=actor instanceof SectMember m?school(m,now):town((OathholdCitizen)actor,now,seed);
            if(sound==null)continue;
            due.put(actor.getId(),now+24+Math.floorMod(seed+now,31));
            if(emit(eye,actor.position().add(0,actor.getBbHeight()*.53,0),sound.startsWith("yard_")?sound:HOUSE+sound,
                    .45F, .907F+.013F*(seed%12),now)){
                release=now+9;
                return;
            }
        }
        if(opportunity<=now){
            opportunity=now+22;
            world(eye,now);
        }
    }

    private static String school(SectMember m,long now){
        if(m.matchStart()!=0 || m.isPassenger())return null;
        long t=now-m.changed();
        if(t<0)return null;
        // Drills and bouts are sounded at the weapon on the server.
        // Only ordinary work belongs in the local listening budget.
        if(moving(m))return null;
        return switch(m.duty()){
            case SWEEP->t%33==12?"broom":null;
            case COPY->t%83==28?"write":null;
            case STUDY->t%147==57?"turn":null;
            case LEISURE->t%146==33?"silk":null;
            case HIDE->t==9?"cloth":null;
            case APOLOGIZE->t==12?"cloth":null;
            case STALK->t%84==11?"leaf":null;
            case GARDEN->t%92==11?"leaf":null;
            default->null;
        };
    }

    private static boolean moving(Entity e){
        return e.position().distanceToSqr(e.xo,e.yo,e.zo)>.0008;
    }
    private static String town(OathholdCitizen a,long now,int seed){
        if(a.atOars())return (now+seed)%46==0?"oar":null;
        if(a.isPassenger() || a.guardCue()!=0 || a.offDuty() || a.line()!=0)return null;
        // These workers sway at their bench. A small displacement here
        // is part of the stroke, not a commute through the shop.
        if(a.isTrading() || now-dev.wildercord.folk.LocalFolk.greeting(a)<88)return null;
        var f=a.atSill();
        if(f!=null)return a.lighting()?CounterSound.at(f,now):null;
        long t=now-(a.outing()>>>6);
        int i=Math.floorMod(now/73+seed,120);
        boolean active=moving(a);
        if(active){
            if(a.onRound() && (now+seed)%86==0)return "cart";
            if((now+seed)%51==0 && room.getBlockState(a.getOnPos()).is(BlockTags.WOODEN_STAIRS))return "stairs";
            return null;
        }
        if(t>=0){
            String home=switch(a.activity()){
                case WASH->t==7?"pour":null;
                case DRESS->t==8?"cloth":null;
                case BREAKFAST,DINNER,SUPPER->t==24?"cups":t==72?"wipe":null;
                case READ->t%143==18?"turn":null;
                case MAKE->t%97==53?"token":null;
                case SHOP->t==44?"purse":null;
                case INSPECT->t==49?"yard_grip":null;
                default->null;
            };
            if(home!=null)return home;
        }
        var job=a.procession();
        if(job!=null){
            if(!a.lighting() || (now+seed)%47!=3 || job.step(now).work()<.55)return null;
            if(a.stevedore()!=null)return switch(a.stevedore().job()){
                case HAUL->"rig";
                case WINCH->i%2==0?"block":"windlass";
                case SOUND->"line";
                case LOAN->"write";
                case DIVER->"wake";
                default->null;
            };
            if(a.founder()!=null)return switch(a.founder().job()){
                case FOUNDER->FORGE[i%FORGE.length];
                case TUNER->"chit";
                case NOTE,VELLUM->SCRIBE[i%SCRIBE.length];
                case TONGS->"tongs";
                default->null;
            };
            if(a.atSteamer()!=null || a.kitchen()!=null)return DINNER[i%DINNER.length];
            if(a.atMarket()!=null)return i%2==0?"count":"purse";
            if(a.atFairDesk()!=null)return "turn";
            if(a.washer()!=null)return i%2==0?"pour":"cloth";
            if(a.rig()!=null)return "rig";
            if(a.lamplighter()!=null)return switch(job.gesture()){
                case CUTTER->"snip";
                case NECTAR->"pour";
                case READER->"turn";
                case SPOOL,LACER->"bolt";
                case FOLDER,LEDGER->SCRIBE[i%SCRIBE.length];
                case HOST->"cups";
                case PATCH->"rasp";
                default->null;
            };
            return null;
        }
        if(a.activity()!=dev.wildercord.world.sites.oathhold.CityHours.Task.DUTY || a.portrait()!=null)return null;
        // Match the job clock used by FolkPortrait.resident(). A wave on
        // greeting is a social gesture and must not sound like a hammer.
        if(!CounterSound.working(a.archetype(),a.tickCount,a.getId(),a.waveTick()))return null;
        return switch(a.archetype()){
            case BLACKSMITH->i%3==2?"heavy":"billet";
            case BAKER_COOK->"cloth";
            case SCHOLAR_SCRIBE,GUILD_RECEPTIONIST->"write";
            case GUILD_MASTER->"turn";
            case ALCHEMIST_HERBALIST->"pestle";
            case CLOTHIER_TAILOR->i%2==0?"snip":"bolt";
            case JEWELER_BANKER->"count";
            case CARPENTER_MASON->a.waveTick()>0?"knock":"click";
            case STREET_SWEEPER->"broom";
            default->null;
        };
    }

    /** A breeze needs something to catch. Check a few nearby blocks
     * already present in the client world. No server chunk requests. */
    private static void world(Entity eye,long now){
        var p=eye.blockPosition();
        int n=Math.floorMod(now/22,near.size());
        var a=near.get(n);
        if(a.isRemoved() || a.isSleeping() || a.level()!=room)return;
        boolean sea=a instanceof OathholdCitizen c && (c.atOars() || c.stevedore()!=null ||
            c.boatwatch()!=null || c.rig()!=null);
        if(sea && (now/22)%3==0 && room.canSeeSky(a.blockPosition().above(2))){
            boolean dark=room.getOverworldClockTime()%24000>12400;
            String sound=switch(Math.floorMod(now/66,7)){
                case 1->dark?"rig":"gull";
                case 3->"hull";
                case 5->"block";
                default->"wake";
            };
            emit(eye,a.position().add(0,sound.equals("gull")?4:.3,0),HOUSE+sound,.28F,.96F,now);
            return;
        }
        for(int q=0;q<18;q++){
            var src=p.offset(room.getRandom().nextInt(17)-8,room.getRandom().nextInt(9)-2,room.getRandom().nextInt(17)-8);
            var state=room.getBlockState(src);
            String sound=null;
            if(state.is(BlockTags.BANNERS))sound=room.isRaining()?"cloth":"silk";
            else if(state.is(BlockTags.LEAVES) && room.canSeeSky(src.above()))
                sound=room.isRainingAt(src.above())?"drop":"leaf";
            else if(state.getFluidState().is(FluidTags.WATER) && room.getBlockState(src.above()).isAir())
                sound=room.isRainingAt(src.above())?"drop":"wake";
            if(sound!=null){
                emit(eye,Vec3.atCenterOf(src).add(0,.46,0),HOUSE+sound,.21F,.93F,now);
                break;
            }
        }
    }

    public static String acoustic(Entity eye,Vec3 source,String name){
        var level=eye.level();
        Vec3 ear=eye.getEyePosition();
        var hit=level.clip(new ClipContext(ear,source,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,eye));
        boolean wall=hit.getType()!=HitResult.Type.MISS && hit.getLocation().distanceToSqr(source)>.13;
        if(wall && (Math.abs(ear.y-source.y)>2.95 || ear.distanceToSqr(source)>81))return "";
        if(!name.startsWith(HOUSE))return wall?"":name;
        String key=name.substring(HOUSE.length());
        if(wall)return WildercordSounds.kit("house_behind_"+key)==null?"":"house_behind_"+key;
        if(WildercordSounds.kit("house_hall_"+key)!=null && !level.canSeeSky(BlockPos.containing(source))
                && !level.canSeeSky(eye.blockPosition().above()))return "house_hall_"+key;
        return name;
    }

    private static boolean emit(Entity eye,Vec3 at,String name,float gain,float pitch,long now){
        if(last.getOrDefault(name,Long.MIN_VALUE/2)+CounterSound.cooldown(name)>now)return false;
        String use=acoustic(eye,at,name);
        if(use.isEmpty())return false;
        var cue=WildercordSounds.kit(use);
        if(cue==null)return false;
        if(use.startsWith("house_behind_"))gain*=.47F;
        if(name.equals("house_file"))gain*=.75F;
        if(StreetVoices.listening())gain*=.48F;
        room.playLocalSound(at.x,at.y,at.z,cue,SoundSource.AMBIENT,gain,pitch,false);
        last.put(name,now);
        return true;
    }
}
