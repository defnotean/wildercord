package dev.wildercord.client.oathhold;

import dev.wildercord.aura.world.SectMember;
import dev.wildercord.content.WildercordSounds;
import dev.wildercord.folk.RoadCompany;
import dev.wildercord.folk.RoadHand;
import dev.wildercord.world.sites.oathhold.CityHours;
import dev.wildercord.world.sites.oathhold.CopperSwing;
import dev.wildercord.world.sites.oathhold.LowBank;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.Teahouse;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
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
                e->e instanceof SectMember || e instanceof OathholdCitizen || RoadHand.look(e)!=null);
            sources.sort(Comparator.comparingDouble(who->who.distanceToSqr(eye)));
            near.clear();
            near.addAll(sources.subList(0,Math.min(sources.size(),CAP)));
            due.values().removeIf(t->t+140<now);
            last.entrySet().removeIf(e->e.getValue()+CounterSound.cooldown(e.getKey())<=now);
        }
        // A paired beat belongs to a specific pole on the shared game
        // clock. A stall's long cooldown must not suppress the second hit.
        for(var actor:near)if(actor instanceof OathholdCitizen who && CopperSwing.player(who.mask())){
            int beat=CopperSwing.contact(who.poleState(),now);
            if(beat==0 || who.level()!=room || who.isRemoved() || !who.isAlive() || who.isSleeping()
                    || who.isPassenger() || who.isSilent() || who.isInvisibleTo(mc.player)
                    || who.distanceToSqr(eye)>100 || who.hurtTime>0)continue;
            var point=MasquePose.measure(who,1).striker();
            var at=who.position().add(point.x,point.y,point.z);
            int side=beat==1?-1:1;
            if(emit(eye,at,side<0?"house_copper_low":"house_copper_high",
                    HarbourCoins.gain(who.poleState(),side,now),HarbourCoins.pitch(side),now)){
                release=now+7;
                return;
            }
        }
        if(now<release)return;
        int start=near.isEmpty()?0:Math.floorMod(sequence++,near.size());
        int attempts=0;
        for(int k=0;k<near.size();k++){
            LivingEntity actor=near.get((start+k)%near.size());
            if(actor.level()!=room || actor.isRemoved() || actor.isSilent() || !actor.isAlive()
                || actor.isSleeping() || actor.isInvisibleTo(mc.player) || actor.distanceToSqr(eye)>18*18
                || actor.hurtTime>0 || due.getOrDefault(actor.getId(),0L)>now
                || StreetVoices.current(actor.getId())!=null)continue;
            int seed=actor.getUUID().hashCode() & 0x7fffffff;
            String sound=actor instanceof SectMember m?school(m,now):
                actor instanceof OathholdCitizen a?town(a,now,seed):road(actor,now);
            if(sound==null)continue;
            boolean paper=sound.equals("graphite") || sound.equals("crease");
            due.put(actor.getId(),paper?now+22:now+24+Math.floorMod(seed+now,31));
            Vec3 at=actor.position().add(0,actor.getBbHeight()*.53,0);
            float gain=.45F,pitch=.892F+.013F*(seed%12)+.005F*Math.floorMod(now,7);
            if(paper){
                at=at.add(actor.getForward().scale(.31)).add(0,.07,0);
                gain=sound.equals("graphite")?.322F:.256F;
            }
            if(sound.equals("toll") && actor instanceof OathholdCitizen founder){
                at=WorkshopSound.bell(founder,now);
                if(at==null)continue;
                var maker=founder.founder();
                pitch=1.091F-.073F*maker.house().ordinal();
                if(maker.beat(now)==395)gain=.31F;
            }
            if(emit(eye,at,sound.startsWith("yard_")?sound:HOUSE+sound,gain,pitch,now)){
                release=now+9;
                return;
            }
            if(++attempts==3)break;
        }
        if(opportunity<=now){
            int wind=WeatherSound.stir(now,eye.blockPosition().asLong());
            var cue=WeatherSound.sample(room,eye,near,wind);
            boolean heard=cue!=null && emit(eye,cue.at(),HOUSE+cue.name(),cue.gain(),cue.pitch(),now);
            opportunity=now+WeatherSound.gap(wind,heard);
            if(heard)release=now+5;
        }
    }

    private static String road(LivingEntity actor,long now){
        var role=RoadHand.look(actor);
        if(role==null || actor.isPassenger() || actor.isBaby() || moving(actor)
                || actor instanceof AbstractVillager merchant && merchant.isTrading()
                || RoadCompany.lunch(actor)!=null || RoadCompany.supper(actor)>=0)return null;
        long making=RoadCompany.making(actor);
        if(making<0 && now-dev.wildercord.folk.LocalFolk.greeting(actor)<88)return null;
        return CounterSound.road(role,making,now,actor.tickCount,actor.getId());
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
        if(a.atOars() || a.isPassenger() || a.guardCue()!=0 || a.isTrading())return null;
        // The special drawing replaces both tools and the looping job cue.
        if(LowBank.atWork(a))return BerthSound.paper(LowBank.paper(a),now);
        if(a.offDuty() || a.line()!=0)return null;
        // These workers sway at their bench. A small displacement here
        // is part of the stroke, not a commute through the shop.
        if(now-dev.wildercord.folk.LocalFolk.greeting(a)<88)return null;
        var f=a.atSill();
        if(f!=null)return a.lighting()?CounterSound.at(f,now):null;
        long t=now-(a.outing()>>>6);
        int i=Math.floorMod(now/73+seed,120);
        var job=a.procession();
        // A work sway is part of the tool animation. Test the actual
        // target clock before using displacement to recognize a walk.
        if(job!=null && a.lighting() && !a.onRound() && a.activity()==CityHours.Task.DUTY){
            String cue=WorkshopSound.at(job,now);
            if(cue!=null && job instanceof Teahouse pair && pair.part()==Teahouse.Part.TASTE
                    && !pair.together(a,now))return null;
            return cue;
        }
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
        if(job!=null || a.activity()!=CityHours.Task.DUTY || a.portrait()!=null)return null;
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

    public static String acoustic(Entity eye,Vec3 source,String name){
        return acoustic(eye,source,name,RoomSound.between(eye,source));
    }

    private static String acoustic(Entity eye,Vec3 source,String name,RoomSound.Path path){
        if(path==RoomSound.Path.SEALED)return "";
        if(!name.startsWith(HOUSE))return path==RoomSound.Path.OPEN?name:"";
        String key=name.substring(HOUSE.length());
        if(path!=RoomSound.Path.OPEN)return WildercordSounds.kit("house_behind_"+key)==null?"":"house_behind_"+key;
        if(WildercordSounds.kit("house_hall_"+key)!=null && RoomSound.hall(eye.level(),eye.getEyePosition(),source))return "house_hall_"+key;
        return name;
    }

    private static boolean emit(Entity eye,Vec3 at,String name,float gain,float pitch,long now){
        if(last.getOrDefault(name,Long.MIN_VALUE/2)+CounterSound.cooldown(name)>now)return false;
        var path=RoomSound.between(eye,at,name.equals("house_leaf") || name.equals("house_drop"));
        String use=acoustic(eye,at,name,path);
        if(use.isEmpty())return false;
        var cue=WildercordSounds.kit(use);
        if(cue==null)return false;
        gain*=path.gain;
        if(name.equals("house_file"))gain*=.75F;
        if(StreetVoices.listening())gain*=.48F;
        room.playLocalSound(at.x,at.y,at.z,cue,SoundSource.AMBIENT,gain,pitch,false);
        last.put(name,now);
        return true;
    }
}
