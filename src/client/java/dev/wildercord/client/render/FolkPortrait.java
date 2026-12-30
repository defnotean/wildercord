package dev.wildercord.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.wildercord.Wildercord;
import dev.wildercord.folk.LocalFolk;
import dev.wildercord.content.SacredPigQuest;
import dev.wildercord.content.Buttercup;
import dev.wildercord.folk.RoadHand;
import dev.wildercord.folk.RoadCompany;
import dev.wildercord.client.oathhold.RoadLunch;
import dev.wildercord.client.oathhold.OrchardAct;
import dev.wildercord.folk.HarborPerson;
import dev.wildercord.ocean.BrineMerchant;
import dev.wildercord.world.sites.oathhold.CityDress;
import dev.wildercord.world.sites.oathhold.LowBank;
import dev.wildercord.world.sites.oathhold.Procession;
import dev.wildercord.world.sites.oathhold.LaneTrip;
import dev.wildercord.world.sites.oathhold.Maying;
import dev.wildercord.world.sites.oathhold.Daybreak;
import dev.wildercord.client.oathhold.LaneHands;
import dev.wildercord.client.oathhold.PageReading;
import dev.wildercord.client.oathhold.MasquePose;
import dev.wildercord.client.oathhold.SixHands;
import dev.wildercord.client.oathhold.RelayHands;
import dev.wildercord.client.oathhold.BarrowHands;
import dev.wildercord.client.oathhold.ChorusHands;
import dev.wildercord.client.oathhold.WateringHands;
import dev.wildercord.client.oathhold.LampHands;
import dev.wildercord.world.sites.oathhold.QuayAngler;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.town.WayfarerKeeper;
import dev.wildercord.aura.world.MastersRules;
import dev.wildercord.aura.world.DiscipleForm;
import dev.wildercord.aura.world.SectCast;
import dev.wildercord.client.auraworld.PracticeSteel;
import dev.wildercord.client.auraworld.TravellerView;
import dev.wildercord.client.auraworld.SparringView;
import dev.wildercord.world.sites.oathhold.GamesRoad;
import dev.wildercord.world.sites.oathhold.TrialPair;
import dev.wildercord.world.sites.oathhold.SandFighter;
import dev.wildercord.world.sites.oathhold.GamesGuest;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.aura.world.SectRole;
import dev.wildercord.aura.world.SectDuty;
import dev.wildercord.client.compat.RenderCompat;
import dev.wildercord.client.trials.BedrockGeoRig;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/** A resident's profession, costume and performance are captured before
 * submission. No deferred draw holds a reference to a mob or a level. */
public final class FolkPortrait {
    private record Frame(String role,String dye,float scale,float yaw,float age,
                         String gesture,float t,float weight,float gaze,String kit,int palette,PracticeSteel.Hand hand) {}
    private static final RenderStateDataKey<SparringView> MATCH=RenderStateDataKey.create(()->"wildercord:sparring");
    private static final RenderStateDataKey<Integer> HOOK=RenderStateDataKey.create(()->"wildercord:bobber");
    private static final RenderStateDataKey<Frame> KEY=RenderStateDataKey.create(()->"wildercord:resident");
    private static final RenderStateDataKey<Procession> COSTUME=RenderStateDataKey.create(()->"wildercord:portrait_costume");
    private final Map<String,BedrockGeoRig> models=new HashMap<>();
    private final TravellerView partner=new TravellerView();
    private final Map<String,Identifier> skins=new HashMap<>();

    // Only the small window inside a conversation. World extraction
    // and the inventory preview can share a speaker in the same frame.
    private static final ThreadLocal<LivingEntity> WINDOW=new ThreadLocal<>();
    public static void portraitOf(LivingEntity actor,Runnable extract){
        var previous=WINDOW.get();
        try{
            WINDOW.set(actor);
            extract.run();
        }finally{
            if(previous==null)WINDOW.remove();
            else WINDOW.set(previous);
        }
    }

    public static void extract(LivingEntity entity,LivingEntityRenderState v,float partial){
        if(entity.isInvisible() || !entity.isAlive() || entity.isBaby())return;
        var worker=RoadHand.look(entity);
        if(entity.isSleeping() && worker==null && !(entity instanceof SectMember)
                && !(entity instanceof OathholdCitizen))return;
        Frame snap;
        if(entity instanceof SectMember m)snap=student(m,v,partial);
        else if(SacredPigQuest.look(entity)==SacredPigQuest.PRIEST){
            float since=entity.level().getGameTime()-LocalFolk.greeting(entity)+partial;
            OrchardAct.capture(entity,v);
            snap=resident(entity,v,"sister_pella",.934F,5.78F,since,false,0,0);
        }else if(entity instanceof net.minecraft.world.entity.animal.pig.Pig && SacredPigQuest.look(entity)>=0){
            if(entity.hasItemInSlot(net.minecraft.world.entity.EquipmentSlot.SADDLE))return;
            int step=SacredPigQuest.look(entity);
            String pose=switch(step){case 0->"cold";case 1->"awake";case 2->"standing";default->null;};
            snap=new Frame("buttercup","",.915F,v.bodyRot,v.ageInTicks,pose,v.ageInTicks/20,pose==null?0:1,
                step==Buttercup.WELL.ordinal()?.62F:0,null,0,null);
        }else if(worker!=null){
            RoadLunch.extract(entity,v);
            int swatch=RoadHand.dyes(entity.getUUID());
            float size=worker.height*(.969F+.019F*((swatch>>>8)&3));
            if(entity.isSleeping()){
                var bed=entity.getBedOrientation();
                snap=new Frame(worker.rig,"",size,bed==null?v.bodyRot:bed.toYRot(),v.ageInTicks,
                    "sleep",v.ageInTicks/20,1,0,"bedside",swatch,null);
            }else{
                float since=entity.level().getGameTime()-LocalFolk.greeting(entity)+partial;
                boolean talking=entity instanceof net.minecraft.world.entity.npc.villager.AbstractVillager merchant
                    && merchant.isTrading();
                long start=RoadCompany.making(entity);
                if(start<0)start=dev.wildercord.folk.WayLife.working(entity);
                if(start>=0 && !talking && v.walkAnimationSpeed<.102F && worker.duration>0){
                    float clock=Math.max(0,entity.level().getGameTime()-start+partial);
                    float mix=Math.min(1,clock/4F)*StreetStride.work(v.walkAnimationSpeed);
                    snap=new Frame(worker.rig,"",size,v.bodyRot,v.ageInTicks,"work",
                        clock/20F%worker.duration,mix,1-.72F*mix,"",swatch,null);
                }else snap=resident(entity,v,worker.rig,size,worker.duration,since,talking,swatch,0);
            }
        }
        else if(entity instanceof OathholdCitizen actor && actor.isSleeping()){
            var bed=actor.getBedOrientation();
            var sleeper=actor.ward();
            dev.wildercord.client.oathhold.Sickroom.pillow(v,sleeper);
            var job=actor.archetype();
            int style=actor.style();
            var stall=actor.atSill();
            snap=new Frame(stall==null?CityDress.rig(job,style,actor.guildHand()):stall.rig(style),"",CityDress.height(job,style),bed==null?v.bodyRot:bed.toYRot(),
                v.ageInTicks,"sleep",v.ageInTicks/20,1,0,sleeper!=null && sleeper.resident()?"covered":"bedside",
                stall==null?CityDress.palette(actor.skinTone(),style):stall.palette(actor.skinTone(),style),null);
        }
        else if(entity instanceof OathholdCitizen actor && actor.fighter()!=null){
            snap=exhibition(actor,v,partial);
        }
        else if(entity instanceof OathholdCitizen actor && actor.atGames() && GamesRoad.onStage(TrialPair.officer(actor.game()))){
            var signal=actor.game();
            int id=TrialPair.officer(signal),seat=GamesRoad.position(id);
            var road=GamesRoad.road(id);
            var pupil=TrialPair.pupil(road,seat);
            int school=TrialPair.house(road,seat);
            String dye=school==MastersRules.EMBER?"":"_"+MastersRules.schoolId(school);
            long start=TrialPair.start(signal);
            var viewer=net.minecraft.client.Minecraft.getInstance().player;
            var city=viewer==null?null:dev.wildercord.world.sites.oathhold.Playbill.watching(viewer);
            if(start>0 && city!=null){
                var pair=TrialPair.of(road,TrialPair.round(signal));
                float age=entity.level().getGameTime()-start-1+partial;
                var state=pair.pass().sample(age);
                var foot=TrialPair.mark(TrialPair.floor(city.origin(),road),seat);
                var fix=pair.place(foot,seat,state).subtract(v.x,v.y,v.z);
                if(fix.lengthSqr()<5 && age<=pair.pass().duration()+8)
                    v.setData(MATCH,new SparringView(pair.pass(),state,pair.pass().leader()==seat,fix,
                        pair.bearing(seat),pupil.height,school,2,.86F));
            }
            float since=entity.level().getGameTime()-LocalFolk.greeting(entity)+partial;
            snap=new Frame(pupil.rig(),dye,pupil.height,v.bodyRot,v.ageInTicks,
                since<39?"talk":null,Math.max(0,since/20F),since<39?1:0,.72F,"kit_steel",0,
                new PracticeSteel.Hand(school,DiscipleForm.of(pupil).sample(entity.level().getGameTime(),partial,86,82),false));
        }
        else if(entity instanceof OathholdCitizen guest && guest.atGames() &&
                GamesGuest.find(TrialPair.officer(guest.game()))!=null){
            var visitor=GamesGuest.find(TrialPair.officer(guest.game()));
            var pupil=visitor.role();
            int school=visitor.school();
            String dye=school==MastersRules.EMBER?"":"_"+MastersRules.schoolId(school);
            float since=entity.level().getGameTime()-LocalFolk.greeting(entity)+partial;
            long clap=guest.spectator();
            float reaction=entity.level().getGameTime()-(clap>>>2)+partial;
            boolean cheering=clap!=0 && reaction>=0 && reaction<32 && (clap&3)>=2;
            boolean greet=since<38;
            snap=new Frame(pupil.rig(),dye,pupil.height,v.bodyRot,v.ageInTicks,
                greet?"talk":cheering?"greet":null,(greet?since:reaction)/20F,
                greet?1:cheering?Mth.clamp(Math.min(reaction,32-reaction)*.25F,0,1):0,.73F,"unarmed",0,null);
        }
        else if(entity instanceof OathholdCitizen citizen){
            var singer=citizen.chorus();
            var job=singer==null?citizen.archetype():singer.costume().coat();
            if(citizen.buttonMaker()!=null)job=citizen.buttonMaker().coat();
            if(citizen.puppets()!=null)job=citizen.puppets().coat();
            int style=singer==null?citizen.style():singer.costume().wear(citizen.style());
            float since=entity.level().getGameTime()-LocalFolk.greeting(entity)+partial;
            var witness=citizen.portrait();
            snap=witness!=null
                ?resident(citizen,v,witness.rig(),witness.scale(),witness.seconds(),since,citizen.isTrading(),0,0)
                :resident(citizen,v,citizen.mask()!=null?MasquePose.costume(citizen.mask()):
                    citizen.atSill()!=null?citizen.atSill().rig(style):QuayOilskin.rig(citizen,job,style),
                CityDress.height(job,style),CityDress.seconds(job),
                since,citizen.isTrading(),citizen.atSill()!=null?citizen.atSill().palette(citizen.skinTone(),style)
                    :CityDress.palette(citizen.skinTone(),style),job==Archetype.CARPENTER_MASON?citizen.waveTick():0);
            if(WINDOW.get()==citizen){
                // Look at the listener. No mast, stall or outstretched
                // paddle in front of the face. Keep the actual outfit.
                v.walkAnimationSpeed=0;
                if(citizen.atSill()!=null || citizen.atBench()!=null || citizen.fieldHand()!=null || citizen.tilt()!=null || citizen.pond()!=null || citizen.glass()!=null || citizen.rig()!=null || citizen.yard()!=null || citizen.puppets()!=null || citizen.artisan()!=null || citizen.performer()!=null || citizen.rider()!=null || citizen.founder()!=null || citizen.watch()!=null || citizen.relay()!=null || citizen.standard()!=null || citizen.kitchen()!=null)v.setData(COSTUME,citizen.procession());
                v.setData(KEY,new Frame(snap.role,snap.dye,snap.scale,v.bodyRot,snap.age,
                    "talk",snap.age/20,1,.55F,"unarmed",snap.palette,null));
                return;
            }
            if(citizen.guardCue()!=0 && dev.wildercord.client.oathhold.WatchCallout.read(citizen,v,partial)){
                if(v.nameTagAttachment!=null)v.nameTagAttachment=v.nameTagAttachment.add(0,.42*snap.scale,0);
                v.setData(KEY,snap);return;
            }
            if((citizen.outing()!=0 || citizen.doorstep()!=0 || LowBank.atWork(citizen)) && !citizen.atOars() && !citizen.isPassenger()){
                var h=LaneHands.between(citizen,v,partial);
                var off=new Frame(snap.role,snap.dye,snap.scale,snap.yaw,snap.age,h==null?null:h.motion(),
                    h==null?0:h.sec(),h==null?0:h.mix(),h==null?.963F:.287F,"unarmed",snap.palette,null);
                if(v.nameTagAttachment!=null)v.nameTagAttachment=v.nameTagAttachment.add(0,.42*snap.scale,0);
                v.setData(KEY,off);
                return;
            }
            LampHands.capture(citizen,v,partial);
            WateringHands.capture(citizen,v,partial);
            ChorusHands.capture(citizen,v,partial);
            BarrowHands.capture(citizen,v,partial);
            RelayHands.capture(citizen,v,partial);
            SixHands.capture(citizen,v,partial);
            MasquePose.capture(citizen,v,partial);
            int side=citizen.dance();
            if(side!=0){
                float now=Maying.time(entity.level().getGameTime(),partial);
                float facing=Maying.step(side,now*20).yaw();
                // The dedication is personal. The two dancers turn on
                // their toes just before the final bow, without shifting
                // either collision body relative to another visitor.
                var reader=net.minecraft.client.Minecraft.getInstance().player;
                if(reader!=null && (Daybreak.pages(reader)&Daybreak.OPEN)!=0 && now>9.67F){
                    float t=Mth.clamp((now-9.67F)/1.808F,0,1);
                    facing+=side*360*t*t*(3-2*t);
                }
                snap=new Frame(snap.role,"",snap.scale,facing,snap.age,"round",now,1,0,"",0,null);
            }
            var trip=LaneHands.pose(citizen,v,partial);
            if(trip!=null){
                var task=trip.pose();
                String kit=task==LaneTrip.Act.SWEEP?"":task.seated()?"bedside":"unarmed";
                snap=new Frame(snap.role,"",snap.scale,snap.yaw,snap.age,trip.motion(),trip.sec(),
                    trip.mix(),task.seated()?.09F:.279F,kit,snap.palette,null);
            }
            if(citizen.atOars() && citizen.getVehicle() instanceof net.minecraft.world.entity.vehicle.boat.Boat b){
                // The paddle phase is in radians. Sample one whole reach
                // and drive per revolution, including interpolated frames.
                float stroke=b.getRowingTime(0,partial)/(Mth.PI*2F);
                snap=new Frame(snap.role,"",snap.scale*.91F,b.getYRot(partial),snap.age,"row",
                    stroke,1,0,"bedside",snap.palette,null);
            }
            long line=citizen.line();
            if(line!=0 && job==Archetype.FISHMONGER_SAILOR){
                float t=entity.level().getGameTime()-QuayAngler.start(line)+partial;
                if(t>=0 && t<QuayAngler.CAST){
                    float w=Mth.clamp(Math.min(t,QuayAngler.CAST-t)/6,0,1);
                    snap=new Frame(snap.role,"",snap.scale,QuayAngler.yaw(line),snap.age,
                        "cast",t/20,w,0,"kit_line",snap.palette,null);
                    v.setData(HOOK,QuayAngler.fish(line));
                }
            }
            if(citizen.stand()!=null){
                boolean talking=citizen.waveTick()>0 || since<67;
                snap=new Frame(snap.role,"",snap.scale,snap.yaw,snap.age,talking?"talk":null,
                    snap.age/20,talking?.884F:0,.9F,"unarmed",snap.palette,null);
            }
            long event=citizen.spectator();
            if(event!=0){
                float t=entity.level().getGameTime()-(event>>>2)+partial;
                if((event&3)!=0 && t>=0 && t<60){
                    String clip=switch((int)(event&3)){
                        case 1 -> "hush";
                        case 2 -> "gasp";
                        default -> "cheer";
                    };
                    float w=Mth.clamp(Math.min(t,60-t)*.2F,0,1);
                    snap=new Frame(snap.role,"",snap.scale,snap.yaw,snap.age,clip,t/20,w,.34F,"unarmed",snap.palette,null);
                }else if(t>60 || (event&3)==0){
                    snap=new Frame(snap.role,"",snap.scale,snap.yaw,snap.age,null,0,0,1,"unarmed",snap.palette,null);
                }
            }
            if(!citizen.atOars() && line==0 && event==0 && !citizen.isPassenger()){
                VisitorGaze.capture(citizen,v,partial);
                PageReading.capture(citizen,v);
            }
        }else{
            var local=LocalFolk.look(entity);
            var visitor=HarborPerson.look(entity);
            if(local==LocalFolk.NONE && visitor==null)return;
            boolean speaking=entity instanceof WayfarerKeeper host && host.isTrading()
                || entity instanceof BrineMerchant trader && trader.isTrading();
            float since=entity.level().getGameTime()-LocalFolk.greeting(entity)+partial;
            snap=visitor==null?
                resident(entity,v,local.id,local.height,local.seconds,since,speaking,0,0):
                resident(entity,v,visitor.rig(entity.getUUID()),visitor.height,visitor.seconds,since,speaking,0,0);
        }
        // The sleep metadata can reach the client before the last
        // relative step. That step is measured from the old standing
        // position. Draw at the occupied pillow even during this offset.
        if("sleep".equals(snap.gesture) && entity.isSleeping()){
            entity.getSleepingPos().ifPresent(pos->{
                var state=entity.level().getBlockState(pos);
                if(state.getBlock() instanceof net.minecraft.world.level.block.AbstractBedBlock bed)
                    bed.getSleepHeight(state,entity.level(),pos).ifPresent(h->{
                        v.x=pos.getX()+.5;
                        v.y=pos.getY()+h+.125;
                        v.z=pos.getZ()+.5;
                    });
            });
        }
        if(v.nameTagAttachment!=null)v.nameTagAttachment=v.nameTagAttachment.add(0,.42*snap.scale,0);
        v.setData(KEY,snap);
    }

    private static Frame resident(LivingEntity person,LivingEntityRenderState v,
                                  String rig,float scale,float duration,float greeting,boolean speaking,
                                  int palette,int swinging){
        float age=v.ageInTicks+Math.floorMod(person.getId()*71,239);
        float seconds=duration>0?(age/20)%(duration+2.9F):0;
        float weight=duration>0?Mth.clamp(Math.min(seconds,duration-seconds)*4,0,1):0;
        String action="work";
        if(greeting>=0 && greeting<31){
            action="greet";
            seconds=greeting/20;
            weight=Mth.clamp(Math.min(greeting,31-greeting)/4,0,1);
        }else if(speaking || greeting>=31 && greeting<88){
            action="talk";
            seconds=age/20;
            weight=speaking?1:Mth.clamp((88-greeting)/5,0,1);
        }
        if(swinging>0 && greeting>=88){
            action="repair";
            seconds=Math.max(0,16-swinging)/20F;
            weight=Mth.clamp(Math.min(seconds,.8F-seconds)*11,0,1);
        }
        if(StreetStride.articulated(rig))weight*=StreetStride.work(v.walkAnimationSpeed);
        else if(v.walkAnimationSpeed>.1F)weight=0;
        float gaze=1-.67F*weight;
        // Rei has to keep his eye to the glass throughout the sweep.
        if(rig.equals("dawn_rei") && action.equals("work") && duration>0){
            float turn=seconds/duration;
            gaze*=1-Mth.clamp(Math.min((turn-.266F)/.072F,(.791F-turn)/.067F),0,1);
        }
        return new Frame(rig,"",scale,v.bodyRot,age,action,seconds,weight,gaze,"",palette,null);
    }

    static String keepsake(SectCast pupil){
        return switch(pupil){
            case NOVICE,SPRINTER,RUNNER,WANDERER->"kit_waster";
            case INTERMEDIATE,INNER->"kit_court";
            case COPYIST->"kit_roll";
            case ORCHARD->"kit_basket";
            case VOTARY,SLEEPER->"unarmed";
            case DANCER->"kit_fan";
            case HERBALIST->"kit_mortar";
            case ANGLER->"kit_catch";
            case READER->"kit_ledger";
            case ARCHIVIST->"kit_brush";
            case SWEEPER->"kit_broom";
            case GARDENER->"kit_seedling";
            default->null;
        };
    }

    static boolean between(SectCast pupil,SectDuty duty,float elapsed){
        // Small pauses during the corresponding job. A meal, lesson,
        // conversation, delivery on the road or an emergency takes priority.
        if(duty==SectDuty.IDLE)return true;
        if(elapsed<120 || elapsed%379>=106)return false;
        return switch(pupil){
            case COPYIST,READER,ARCHIVIST->duty==SectDuty.COPY || duty==SectDuty.STUDY;
            case HERBALIST->duty==SectDuty.PREPARE || duty==SectDuty.COOK;
            case DANCER->duty==SectDuty.LEISURE;
            case ORCHARD->duty==SectDuty.DELIVER;
            case VOTARY->duty==SectDuty.VIGIL;
            case ANGLER->duty==SectDuty.CREEL;
            case SWEEPER->duty==SectDuty.SWEEP;
            default->false;
        };
    }

    private static Frame student(SectMember m,LivingEntityRenderState v,float partial){
        TravellerView.captureLesson(m,v,partial);
        dev.wildercord.client.oathhold.AtTheStone.capture(m,v);
        var sparring=SparringView.sample(m,v,partial);
        if(sparring!=null)v.setData(MATCH,sparring);
        var role=m.rank();
        String school=MastersRules.schoolId(m.school());
        String dye=m.school()==MastersRules.EMBER?"":"_"+school;
        var pupil=m.person();
        String rig=pupil.rank==role?pupil.rig():role.id();
        float scale=pupil.rank==role?pupil.height:role.scale;
        LampHands.lesson(m,v,partial,scale);
        long clock=m.level().getGameTime();
        float age=v.ageInTicks+m.seat()*15.3F;
        float t=Math.max(0,clock-m.changed()+partial);
        float w=Mth.clamp(t/5F,0,1);
        String act=null;
        float seconds=t/20;
        var duty=m.duty();
        String kit=duty.kit;
        float yaw=v.bodyRot;
        PracticeSteel.Hand hand=null;
        switch(m.action()){
            case SectMember.BOW -> {
                act="greet";
                w*=Mth.clamp((32-t)/5,0,1);
            }
            case SectMember.TALK -> act="talk";
            case SectMember.WORK -> {
                act=role.sword()?"form_"+school:"work";
                // A shared clock keeps both partners in step on late join.
                seconds=role.sword() || role==SectRole.INSTRUCTOR?
                    (Math.floorMod(clock,96)+partial)/20:age/20;
            }
            case SectMember.REST -> {act=m.skyWatch()?"watch":"vigil";seconds=age/20;}
            case SectMember.STILL -> kit="kit_steel";
            default -> {
                act=duty.clip;
                seconds=age/20;
                if(duty==SectDuty.SLEEP){
                    var bed=m.getBedOrientation();
                    if(bed!=null)yaw=bed.toYRot();
                    w=1;
                }
            }
        }
        // On a quiet mark, retain a person's own belongings. Any
        // assignment, active partner, injury scene or new duty wins.
        if(pupil.rank==role && sparring==null && m.matchStart()==0 && !m.skyWatch() && between(pupil,duty,t)
                && !m.isSleeping() && v.walkAnimationSpeed<.06F){
            String held=keepsake(pupil);
            if(held!=null){kit=held;act="at_ease";seconds=age/20;w=1;}
        }
        if(role.sword() && "kit_steel".equals(kit)){
            boolean cutting=duty==SectDuty.DRILL || duty==SectDuty.TAKE;
            var stroke=m.practice(partial);
            hand=new PracticeSteel.Hand(m.school(),stroke,cutting);
            if(cutting){
                act=stroke.clip(school);
                seconds=stroke.seconds(0);
                w*=stroke.weight();
            }
        }
        if(v.walkAnimationSpeed>.12F && switch(duty){
            case TRAVEL, FETCH, WATER, HUNT, PROVISIONS, CREEL, HAUL -> false;
            default -> true;
        } || act==null)w=0;
        if(duty==SectDuty.SOCIAL || duty==SectDuty.LISTEN || duty==SectDuty.PREPARE
                || duty==SectDuty.DRAW_WATER || duty==SectDuty.FISH || duty==SectDuty.COOK)
            seconds=t/20;
        if(duty==SectDuty.IDLE || duty==SectDuty.DRILL){
            if(role==SectRole.ARCHIVIST)kit="kit_brush";
            if(role==SectRole.ELDER)kit="kit_ember";
            if(role==SectRole.SWEEPER && (pupil!=SectCast.GARDENER || duty!=SectDuty.IDLE))kit="kit_broom";
        }
        var rest=dev.wildercord.client.auraworld.SchoolRest.sample(m,act,kit,t,partial,
            sparring==null && m.matchStart()==0 && !m.skyWatch() && !m.isSleeping() && v.walkAnimationSpeed<.06F);
        if(rest!=null){act=rest.clip();seconds=rest.seconds();w=rest.blend();}
        return new Frame(rig,dye,scale,yaw,age,act,seconds,w,
            m.skyWatch() || duty==SectDuty.IDLE || duty==SectDuty.BOW || duty==SectDuty.SPEAK?1:0,kit,0,hand);
    }

    private static Frame exhibition(OathholdCitizen actor,LivingEntityRenderState v,float partial){
        var f=actor.fighter();
        var role=f.rig;
        int school=f.ordinal();
        String dye=school==MastersRules.EMBER?"":"_"+f.school();
        long clock=actor.level().getGameTime();
        float since=clock-LocalFolk.greeting(actor)+partial;
        if(WINDOW.get()==actor){
            v.walkAnimationSpeed=0;
            return new Frame(role.rig(),dye,role.height,v.bodyRot,v.ageInTicks,
                "talk",v.ageInTicks/20,1,.56F,"unarmed",0,null);
        }
        var viewer=net.minecraft.client.Minecraft.getInstance().player;
        var city=viewer==null?null:dev.wildercord.world.sites.oathhold.Playbill.watching(viewer);
        var card=actor.exhibition();
        if(card!=null && city!=null){
            var ground=city.origin().offset(SandFighter.X,0,0);
            float t=clock-card.start()-1+partial;
            var m=card.pass().sample(t);
            var offset=card.place(ground,f.side(),m).subtract(v.x,v.y,v.z);
            if(offset.lengthSqr()<6.25 && t<=card.pass().duration()+7){
                v.setData(MATCH,new SparringView(card.pass(),m,card.pass().leader()==f.side(),offset,
                    card.bearing(f.side()),role.height,school,f.grade(),f.skill*.01F));
            }
        }
        var initial=DiscipleForm.of(role).sample(clock,partial,f.skill,f.skill);
        var stroke=new DiscipleForm.Stroke(initial.form(),f.grade(),f.skill*.01F,initial.duration(),initial.phase(),initial.beat());
        // On the rail each athlete rehearses a private cut at their
        // own pace. A drawn sword stays with the hand on the walk in.
        int beat=Math.floorMod(clock+school*97L,357+school*6);
        boolean talk=since<39;
        boolean drill=card==null && !talk && v.walkAnimationSpeed<.06F && beat<125 && city!=null
            && Math.abs(v.x-(city.origin().getX()+f.post.lx()+.5))<.82;
        float w=drill?Mth.clamp(Math.min(beat,125-beat)*.1F,0,1):0;
        var hand=new PracticeSteel.Hand(school,stroke,drill);
        return new Frame(role.rig(),dye,role.height,v.bodyRot,v.ageInTicks,
            talk?"talk":drill?"form_"+f.school():null,drill?stroke.seconds(0):Math.max(0,since/20),
            talk?1:w,drill?0:.61F,"kit_steel",0,hand);
    }

    /** The actual rig selected during extraction, for scene diagnostics. */
    public static String displayedRig(LivingEntityRenderState state){
        var frame=state.getData(KEY);
        return frame==null?"":frame.role();
    }
    public static boolean present(LivingEntityRenderState state){return state.getData(KEY)!=null;}

    private BedrockGeoRig model(String name,boolean distant){
        return models.computeIfAbsent(distant?name+"_far":name,k->BedrockGeoRig.load(
            Wildercord.id("models/entity/folk/"+name+".geo.json"),
            Wildercord.id("animations/entity/folk/"+name+".animation.json"),distant));
    }

    public void submit(LivingEntityRenderState v,PoseStack stack,SubmitNodeCollector collector){
        Frame s=v.getData(KEY);
        if(s==null)return;
        var mesh=model(s.role,v.distanceToCameraSq>24*24);
        var skin=skins.computeIfAbsent(s.role+s.dye,k->Wildercord.id("textures/entity/folk/"+k+".png"));
        var prefix="animation."+s.role+".";
        boolean away="amble".equals(s.gesture);
        // Do not replace an active stroke, farewell, cast or grip layer.
        boolean step=!away && s.weight<=0 && StreetStride.articulated(s.role);
        float blend=step?StreetStride.walk(v.walkAnimationSpeed):0;
        boolean entering=blend>0 && blend<1;
        boolean moving=step?blend>=1:v.walkAnimationSpeed>.1F;
        float phase=StreetStride.phase(s.role,v.walkAnimationPos,s.scale*v.scale);
        float age=moving?phase:s.age/20F;
        String base=prefix+(away?"amble":moving?"walk":"idle");
        String action=entering?prefix+"walk":s.gesture==null || away?null:prefix+s.gesture;
        float seconds=entering?phase:s.t;
        float weight=entering?blend:s.weight;
        float yaw=Mth.clamp(v.yRot,-46,46)*s.gaze;
        float pitch=Mth.clamp(v.xRot,-31,33)*s.gaze;
        int overlay=OverlayTexture.pack(OverlayTexture.u(0),OverlayTexture.v(v.hasRedOverlay));
        int light=v.lightCoords;
        if(dev.wildercord.client.oathhold.WatchCallout.submit(v,stack,collector,mesh,skin,s.palette,s.scale,light,overlay))
            return;
        if(TravellerView.present(v)){
            partner.drawRig(v,stack,collector,mesh,skin);
            return;
        }
        // The inventory assigns its camera-facing body angle after extraction.
        var costume=v.getData(COSTUME);
        var lamp=costume==null?LampHands.read(v):LampHands.portrait(costume,s.age,v.bodyRot,s.scale*v.scale);
        if(lamp!=null){
            lamp.submit(stack,collector,mesh,skin,s.palette,light,overlay,v.distanceToCameraSq);
            return;
        }
        var gardener=WateringHands.read(v);
        if(gardener!=null){
            gardener.submit(stack,collector,mesh,skin,s.palette,light,overlay,v.distanceToCameraSq);
            return;
        }
        var singer=ChorusHands.read(v);
        if(singer!=null){
            singer.submit(stack,collector,mesh,skin,s.palette,light,overlay,v.distanceToCameraSq);
            return;
        }
        var cart=BarrowHands.read(v);
        if(cart!=null){
            cart.submit(stack,collector,mesh,skin,s.palette,light,overlay,v.distanceToCameraSq);
            return;
        }
        var carrier=RelayHands.read(v);
        if(carrier!=null){
            carrier.submit(stack,collector,mesh,skin,s.palette,light,overlay,v.distanceToCameraSq);
            return;
        }
        var plate=SixHands.read(v);
        if(plate!=null){
            plate.submit(stack,collector,mesh,skin,s.palette,light,overlay,v.distanceToCameraSq);
            return;
        }
        var dancer=MasquePose.read(v);
        if(dancer!=null){
            dancer.submit(stack,collector,mesh,skin,s.palette,light,overlay,v.distanceToCameraSq);
            return;
        }
        var sparring=v.getData(MATCH);
        if(sparring!=null){
            sparring.submit(mesh,skin,stack,collector,v,light,overlay);
            return;
        }
        RoadLunch.draw(v,stack,collector);
        stack.pushPose();
        try{
            // InventoryScreen sets bodyRot after extracting entity data.
            // The bed and the boat both set their passenger's bearing.
            float bearing="sleep".equals(s.gesture) || "row".equals(s.gesture)
                || "cast".equals(s.gesture) || "round".equals(s.gesture)?s.yaw:v.bodyRot;
            var guest=v.getData(VisitorGaze.KEY);
            if(guest!=null)bearing=guest.bearing();
            RenderCompat.rotateDegrees(stack,Axis.YP,180-bearing);
            if("covered".equals(s.kit)){
                dev.wildercord.client.oathhold.Sickroom.submit(v,stack,collector);
                // The head rests on a stuffed pillow above the level of the mattress.
                stack.translate(0,v.scale*1.81F/16,0);
            }
            float unit=v.scale*s.scale/16;
            stack.scale(unit,unit,unit);
            if(RoadLunch.submit(v,stack,collector,mesh,skin,base,age,s.palette,light,overlay))return;
            if(OrchardAct.submit(v,stack,collector,mesh,skin,base,age,action,seconds,weight,yaw,pitch,light,overlay))return;
            if("cook".equals(s.role) && !"sleep".equals(s.gesture))TeaSteam.pan(stack,collector,mesh,base,age,
                action,seconds,weight,s.age,v.distanceToCameraSq,light);
            if("road_beekeeper".equals(s.role) && "work".equals(s.gesture) && s.weight>0)
                TeaSteam.smoker(stack,collector,mesh,base,age,action,seconds,weight,s.age,v.distanceToCameraSq,light);
            if("kit_mortar".equals(s.kit))TeaSteam.draw(stack,collector,mesh,base,age,action,
                seconds,weight,s.age,v.distanceToCameraSq,light);
            if("cast".equals(s.gesture) && v.distanceToCameraSq<36*36){
                var hit=v.getData(HOOK);
                if(hit!=null)FishingLine.draw(stack,collector,mesh,base,age,action,seconds,weight,hit,unit,light);
            }
            var carrying=LaneHands.carrying(v,mesh,base,age,action,seconds,weight,v.scale*s.scale);
            LaneHands.draw(carrying,v,stack,collector,mesh,base,age,action,seconds,weight,v.scale*s.scale);
            if(s.hand!=null)PracticeSteel.draw(s.hand,mesh,stack,collector,base,age,action,seconds,weight,
                s.age,v.distanceToCameraSq,light,overlay);
            if(!dev.wildercord.client.oathhold.AtTheStone.submit(v,stack,collector,mesh,skin,base,age,action,
                    seconds,weight,s.kit,s.palette,light,overlay)){
                if(carrying==null && s.role.startsWith("city_cleric") && "".equals(s.kit))
                    dev.wildercord.client.trials.AbbeySmoke.draw(stack,collector,mesh,base,age,action,seconds,weight,
                        yaw,pitch,s.age,v.walkAnimationSpeed,v.distanceToCameraSq,light);
                var neck=guest==null?null:mesh.posedSocket("head",carrying,base,age,action,seconds,weight);
                var attention=guest==null?null:guest.aim(neck,unit,yaw,pitch,mesh.civicEyes());
                var speech=guest==null?null:v.getData(PageReading.KEY);
                float page=speech!=null && guest.seated()?speech.page():0;
                float face=attention==null?yaw:Mth.lerp(page,attention.yaw(),yaw);
                float tilt=attention==null?pitch:Mth.lerp(page,attention.pitch(),pitch)
                    +(speech==null?0:speech.lift()*4.72F);
                float size=mesh.civicEyes()/3.23F;
                var expression=attention==null?null:speech==null?attention.eyes():speech.features(attention.eyes(),size);
                if(speech!=null)speech.draw(stack,collector,neck,face,tilt,size,light);
                collector.order(0).submitCustomGeometry(stack,RenderTypes.entityCutout(skin),
                    (pose,buffer)->mesh.carryingResident(carrying,base,age,action,seconds,weight,face,tilt,
                        s.kit,s.palette,pose,buffer,light,overlay,expression));
            }
        }finally{
            stack.popPose();
        }
    }
}
