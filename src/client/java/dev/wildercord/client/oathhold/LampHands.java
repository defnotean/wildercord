package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;

import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.FighterRig;
import dev.wildercord.aura.world.RibbonLesson;
import dev.wildercord.aura.world.SharedPlate;
import dev.wildercord.world.sites.oathhold.StreetCook;
import dev.wildercord.world.sites.oathhold.RelayHand;
import dev.wildercord.world.sites.oathhold.GateHours;
import dev.wildercord.world.sites.oathhold.BridgeTurn;
import dev.wildercord.world.sites.oathhold.NaveTurn;
import dev.wildercord.world.sites.oathhold.BellFoundry;
import dev.wildercord.world.sites.oathhold.Outrider;
import dev.wildercord.world.sites.oathhold.SunTroupe;
import dev.wildercord.world.sites.oathhold.LanternFamily;
import dev.wildercord.world.sites.oathhold.PennyPlayer;
import dev.wildercord.world.sites.oathhold.YardHand;
import dev.wildercord.world.sites.oathhold.FogHand;
import dev.wildercord.world.sites.oathhold.FieldHand;
import dev.wildercord.world.sites.oathhold.Visitors;
import dev.wildercord.world.sites.oathhold.WillowFolk;
import dev.wildercord.world.sites.oathhold.FeatherFolk;
import dev.wildercord.world.sites.oathhold.BenchHand;
import dev.wildercord.world.sites.oathhold.SillFolk;
import dev.wildercord.aura.world.FencerFit;
import dev.wildercord.world.sites.oathhold.Teahouse;
import dev.wildercord.world.sites.oathhold.FirstReader;
import dev.wildercord.world.sites.oathhold.RescueCrew;
import dev.wildercord.world.sites.oathhold.CurioHands;
import dev.wildercord.world.sites.oathhold.TiltFolk;
import dev.wildercord.world.sites.oathhold.Fishmonger;
import dev.wildercord.world.sites.oathhold.ShoreFolk;
import dev.wildercord.world.sites.oathhold.BarrowBook;
import dev.wildercord.lore.Postbag;
import dev.wildercord.world.sites.oathhold.SunBearer;
import dev.wildercord.world.sites.oathhold.RoadSalute;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.client.compat.RenderCompat;
import dev.wildercord.client.trials.BedrockGeoRig;
import dev.wildercord.world.sites.oathhold.CityDress;
import dev.wildercord.world.sites.oathhold.LoftFolk;
import dev.wildercord.world.sites.oathhold.Procession;
import dev.wildercord.world.sites.oathhold.RiverHand;
import dev.wildercord.world.sites.oathhold.FlyTurn;
import dev.wildercord.world.sites.oathhold.PostFolk;
import dev.wildercord.world.sites.oathhold.WingMaker;
import dev.wildercord.world.sites.oathhold.RamHand;
import dev.wildercord.world.sites.oathhold.CourtGuest;
import dev.wildercord.world.sites.oathhold.HearingTurn;
import dev.wildercord.world.sites.oathhold.RailWatch;
import dev.wildercord.world.sites.oathhold.RingRunner;
import dev.wildercord.world.sites.oathhold.MarketHand;
import dev.wildercord.world.sites.oathhold.LastBasket;
import dev.wildercord.world.sites.oathhold.Roundsman;
import dev.wildercord.world.sites.oathhold.ButtonFolk;
import dev.wildercord.world.sites.oathhold.WardFolk;
import dev.wildercord.world.sites.oathhold.BenchWork;
import dev.wildercord.world.sites.oathhold.GuildHand;
import dev.wildercord.world.sites.oathhold.ProofPulse;
import dev.wildercord.world.sites.oathhold.WashDay;
import dev.wildercord.world.sites.oathhold.BellCrew;
import dev.wildercord.world.sites.oathhold.DockHand;
import dev.wildercord.world.sites.oathhold.SecondWick;
import dev.wildercord.world.sites.oathhold.GardenStreet;
import static dev.wildercord.world.sites.oathhold.LoftFolk.Trade.*;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Map;
import java.util.HashMap;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** The outside artisans use two hands independently. Inside the
 * choir, the book, lamp and flowers turn with the wrists. */
public record LampHands(Procession f,double t,double stride,double speed,float lift,float yaw,float size,
                        double work,double breath,double bow,RibbonPose ribbons,boolean resting,int settlement,boolean portrait,StreetFace expression,SpeakingPose acting){
    public LampHands(Procession f,double t,double stride,double speed,float lift,float yaw,float size,
                     double work,double breath,double bow,RibbonPose ribbons,boolean resting,int settlement,boolean portrait){
        this(f,t,stride,speed,lift,yaw,size,work,breath,bow,ribbons,resting,settlement,portrait,null,null);
    }
    LampHands wearing(StreetFace frame){
        return new LampHands(f,t,stride,speed,lift,yaw,size,work,breath,bow,ribbons,resting,settlement,portrait,frame,acting);
    }
    LampHands perform(SpeakingPose scene,int palette){
        return new LampHands(f,t,stride,speed,lift,yaw,size,work,breath,bow,ribbons,resting,
            settlement,portrait,scene.face(palette),scene);
    }
    private static final RenderStateDataKey<LampHands> KEY=RenderStateDataKey.create(()->"wildercord:lamp");
    private static final Identifier ATLAS=Wildercord.id("textures/entity/aura/haze.png");
    public static LampHands read(LivingEntityRenderState v){return v.getData(KEY);}
    public static LampHands portrait(Procession f,double t,float yaw,float size){
        double breath=cos(.144*t+f.id());
        return new LampHands(f,t,0,0,(float)(-1.03+.157*breath),yaw,size,0,breath,0,null,false,0,true);
    }
    // Ward rounds and personal visits already turn the server body
    // a little per tick. The vanilla idle body controller can hold an
    // old bearing for a whole line while the head faces the visitor.
    static float heading(Procession role,float p,float from,float to,float oldBody,float body){
        return role instanceof WardFolk ? Mth.rotLerp(p,from,to) : Mth.rotLerp(p,oldBody,body);
    }

    public static float facing(OathholdCitizen actor,float partial){
        return heading(actor.procession(),partial,actor.yRotO,actor.getYRot(),actor.yBodyRotO,actor.yBodyRot);
    }
    public static void capture(OathholdCitizen actor,LivingEntityRenderState v,float p){
        var f=actor.procession();
        if(f==null || actor.isPassenger() || actor.isSleeping())return;
        var coat=f instanceof ButtonFolk musician?musician.coat():
            f instanceof PennyPlayer player?player.coat():actor.archetype();
        float scale=CityDress.height(coat,actor.style())*v.scale;
        float turn=facing(actor,p);
        double t=actor.level().getGameTime()+(double)p;
        int verdict=f instanceof MarketHand clerk?LastBasket.read(net.minecraft.client.Minecraft.getInstance().player).decision(clerk.lot()):0;
        if(f instanceof RiverHand)verdict=FlyTurn.pose(actor,t);
        if(f instanceof GuildHand)verdict=ProofPulse.read(actor,t);
        if(f instanceof GateHours g && g.atDrum())verdict=BridgeTurn.frame(actor,t);
        if(f instanceof LoftFolk row && row.nave())verdict=NaveTurn.pose(actor,t);
        if(f instanceof CourtGuest g && (g.usher() || g.hearing()!=null))verdict=HearingTurn.pose(actor,t);
        if(f instanceof YardHand g){
            var viewer=net.minecraft.client.Minecraft.getInstance().player;
            verdict=(actor.parcel()?1:0) | (viewer!=null && BarrowBook.state(BarrowBook.book(viewer),g.block())==2?2:0);
        }
        if(f instanceof PennyPlayer g && g.role()==PennyPlayer.Role.CART){
            var viewer=net.minecraft.client.Minecraft.getInstance().player;
            if(viewer!=null)verdict=g.street().ending(Postbag.record(viewer));
        }
        if(f instanceof WardFolk && v.distanceToCameraSq<16*16)verdict=IdaCake.frame(actor,t);
        if(f instanceof SillFolk g)verdict=actor.line()!=0?SilkLine.cue(actor.line(),t):g.together(actor,t)?1:0;
        if(f instanceof BenchHand g)verdict=g.together(actor,t)?1:0;
        if(f instanceof Teahouse g && g.id()>=11)verdict=g.together(actor,t)?1:0;
        if(f instanceof FeatherFolk g && (g.seated() || g.id()==1)){
            var card=FirstReader.card(net.minecraft.client.Minecraft.getInstance().player);
            verdict=g.seated()?card.favourite(g.row()):card.ending().ordinal();
        }
        if(f instanceof SunBearer g && actor.lighting()){
            long stamp=actor.chorusTime();
            double age=RoadSalute.age(stamp,t);
            if(age>=0){
                verdict=1+(int)(stamp&1);
                t=RoadSalute.pose(g,age,verdict==2);
            }
        }
        if(f instanceof DockHand dock && SecondWick.actor(dock) && v.distanceToCameraSq<35*35)
            verdict=WickHands.frame(SecondWick.grip(actor),t);
        var view=at(f,t,turn,scale,actor.lighting(),v.walkAnimationPos,v.walkAnimationSpeed,actor.offDuty(),verdict);
        if(f instanceof SillFolk maker && v.distanceToCameraSq<24*24){
            var role=StreetVoices.pose(actor,turn);
            if(role!=null)view=view.perform(role,maker.palette(actor.skinTone(),actor.style()));
        }else if(f instanceof DockHand dock && SecondWick.actor(dock) && v.distanceToCameraSq<24*24){
            var role=StreetVoices.pose(actor,turn,dock.id());
            if(role!=null)view=view.perform(role,CityDress.palette(actor.skinTone(),actor.style()));
        }
        if(f instanceof GateHours gate && verdict!=0 && v.distanceToCameraSq<24*24){
            var role=StreetVoices.pose(actor,turn,gate.id());
            if(role!=null)view=view.perform(role,CityDress.palette(actor.skinTone(),actor.style()));
        }
        if(f instanceof LoftFolk row && row.nave() && NaveTurn.action(verdict)!=0 && v.distanceToCameraSq<24*24){
            var role=StreetVoices.pose(actor,turn,row.id());
            if(role!=null)view=view.perform(role,CityDress.palette(actor.skinTone(),actor.style()));
        }
        if(f instanceof GuildHand worker && ProofHands.live(view) && v.distanceToCameraSq<24*24){
            var role=StreetVoices.pose(actor,turn,worker.id());
            if(role!=null)view=view.perform(role,CityDress.palette(actor.skinTone(),actor.style()));
        }
        if(f instanceof RiverHand bank && FlyHands.live(view) && v.distanceToCameraSq<24*24){
            var role=StreetVoices.pose(actor,turn,bank.id());
            if(role!=null)view=view.perform(role,CityDress.palette(actor.skinTone(),actor.style()));
        }
        if(f instanceof CourtGuest g && HearingHands.live(view) && v.distanceToCameraSq<24*24){
            var role=StreetVoices.pose(actor,turn,g.id());
            if(role!=null)view=view.perform(role,CityDress.palette(actor.skinTone(),actor.style()));
        }
        v.setData(KEY,view);
    }
    public static void lesson(SectMember student,LivingEntityRenderState v,float partial,float size){
        long markAtFire=student.guestAtFire();
        if(markAtFire!=0 && !student.isSleeping() && !student.isPassenger()){
            long elapsed=student.level().getGameTime()-(markAtFire>>>2)+1;
            if(elapsed>=0 && elapsed<169){
                var b=student.blockPosition();
                var mark=new PlannedSpawn(b.getX(),b.getY(),b.getZ(),OathholdCitizenRules.Archetype.TOWNSFOLK,0,v.bodyRot);
                var friend=new FirelightHands(student.seat(),(markAtFire&1)!=0,(markAtFire&2)!=0,mark);
                v.setData(KEY,at(friend,elapsed+partial,v.bodyRot,size,true,0,0));
                return;
            }
        }
        long paper=student.lantern();
        if(paper!=0 && !student.isSleeping() && !student.isPassenger()){
            long elapsed=student.level().getGameTime()-(abs(paper)-1);
            if(elapsed>=0 && elapsed<153){
                var at=student.blockPosition();
                var mark=new PlannedSpawn(at.getX(),at.getY(),at.getZ(),OathholdCitizenRules.Archetype.TOWNSFOLK,0,v.bodyRot);
                var friend=new LanternMakers.Friend(student.seat(),paper<0,mark);
                v.setData(KEY,at(friend,elapsed+partial,v.bodyRot,size,true,0,0));
                return;
            }
        }
        long issue=student.pages();
        if(issue!=0 && !student.isSleeping() && !student.isPassenger()){
            long elapsed=student.level().getGameTime()-(abs(issue)-1);
            if(elapsed>=0 && elapsed<156){
                var at=student.blockPosition();
                var mark=new PlannedSpawn(at.getX(),at.getY(),at.getZ(),OathholdCitizenRules.Archetype.TOWNSFOLK,0,v.bodyRot);
                var reader=new PageHands.Reader(student.seat(),issue>0,mark);
                v.setData(KEY,at(reader,elapsed+partial,v.bodyRot,size,true,0,0));
                return;
            }
        }
        long meal=student.plate();
        if(meal!=0 && !student.isSleeping() && !student.isPassenger()){
            long now=student.level().getGameTime();
            var dish=SharedPlate.dish(meal,now);
            if(dish!=null){
                var at=student.blockPosition();
                var mark=new PlannedSpawn(at.getX(),at.getY(),at.getZ(),OathholdCitizenRules.Archetype.TOWNSFOLK,0,v.bodyRot);
                var eater=new CookHands.Diner(student.seat(),dish,SharedPlate.other(meal),mark);
                v.setData(KEY,at(eater,now-SharedPlate.begin(meal)+partial,v.bodyRot,size,true,0,0));
                return;
            }
        }
        double t0=CrustHands.clock(student.crust(),student.level().getGameTime(),partial);
        if(Double.isFinite(t0) && !student.isSleeping() && !student.isPassenger()){
            var b=student.blockPosition();
            var mark=new PlannedSpawn(b.getX(),b.getY(),b.getZ(),OathholdCitizenRules.Archetype.TOWNSFOLK,0,v.bodyRot);
            var friend=new CrustHands(student.seat(),mark);
            float look=Mth.rotLerp((float)span(t0,-8,-3,38,55),v.bodyRot,student.breadYaw());
            v.setData(KEY,at(friend,t0,look,size,true,0,0));
            return;
        }
        var start=RibbonLesson.pose(student);
        if(start==null || student.isSleeping() || student.isPassenger())return;
        double t=student.level().getGameTime()+partial;
        var f=ButtonFolk.get(49+start.style());
        if(f==null || t<start.first()-RibbonLesson.LEAD-3 || t>start.beat(4)+3)return;
        var dance=new RibbonPose(f,t,true,start,student.seat());
        v.setData(KEY,new LampHands(f,t,dance.beat,0,dance.lift,v.bodyRot,size,0,dance.swing,dance.bow,dance,false,0,false));
    }
    static LampHands at(Procession f,double t,float yaw,float size,boolean near,double stride,double speed){
        return at(f,t,yaw,size,near,stride,speed,false);
    }
    static LampHands at(Procession f,double t,float yaw,float size,boolean near,double stride,double speed,boolean rest){
        return at(f,t,yaw,size,near,stride,speed,rest,0);
    }
    static LampHands at(Procession f,double t,float yaw,float size,boolean near,double stride,double speed,boolean rest,int verdict){
        double phase=f.local(t);
        double duty=near?f.step(t).work():0;
        double bow=!near?0:f.gesture()==READER?span(phase,.12,.239,.32,.436):
            f.gesture()==CHOIR?span(phase,.61,.744,.83,.926):f.gesture()==TAPER?.28*duty:0;
        if(f instanceof CourtGuest guest){
            if(HearingTurn.action(verdict)!=0){
                duty=HearingHands.work(guest,verdict);
                bow=HearingHands.bow(guest,verdict);
            }else if(guest.hearing()!=null)bow=near?.41*span(phase,.559,.619,.642,.71):0;
            else bow=duty*(guest.usher()?.22:.58)*(.5+.5*cos(t*.123+guest.id()));
        }
        if(f instanceof RailWatch watch)bow=watch.speaking(t)?-.131:
            duty*(watch.id()==4 || watch.id()==10 || watch.id()==17?.41:.144)*(.54+.46*cos(t*.267+watch.id()));
        if(f instanceof RingRunner runner)bow=runner.call(t)?-.086:
            duty*(runner.gesture()==CUTTER?.43:.161)*(.69+.31*cos(t*.331+runner.id()));
        if(f instanceof ButtonFolk f2)bow=f2.musician()?.036*sin(t*PI/9):f2.speaking(t)?-.094:duty*(.109+.061*sin(t*.297+f.id()));
        if(f instanceof GuildHand worker && ProofPulse.move(verdict)!=0){
            duty=ProofHands.work(verdict);
            bow=ProofHands.bow(worker,verdict);
        }else if(f instanceof BenchWork maker)bow=GuildTools.bow(maker,t,duty);
        if(f instanceof WardFolk neighbour)bow=neighbour.talking(t)?-.081:
            duty*(neighbour.job()==WardFolk.Job.TEA?-.11:neighbour.job()==WardFolk.Job.MOP?.234:.071);
        if(f instanceof Roundsman carrier){
            if(rest)duty=0;
            bow=ShoulderLoads.bow(carrier,t,duty,rest);
        }
        if(f instanceof SunBearer g)bow=Standards.bow(g,t,duty);
        if(f instanceof WillowFolk g)bow=WillowPlayers.bow(g,t,duty);
        if(f instanceof SillFolk g)bow=AtTheWindow.bow(g,t,duty,verdict);
        if(f instanceof BenchHand g)bow=BenchHands.bow(g,t,duty,verdict);
        if(f instanceof Teahouse g)bow=KitchenHands.bow(g,t,duty,verdict);
        if(f instanceof FeatherFolk g)bow=PaperHands.bow(g,t,duty);
        if(f instanceof Visitors g)bow=Bellhops.bow(g,t,duty);
        if(f instanceof RescueCrew g)bow=KennelHands.bow(g,t,duty);
        if(f instanceof CurioHands g)bow=GloveHands.bow(g,t,duty);
        if(f instanceof FieldHand g)bow=Brushwork.bow(g,t,duty);
        if(f instanceof TiltFolk g)bow=ShieldHands.bow(g,t,duty);
        if(f instanceof Fishmonger g)bow=FishBasket.bow(g,t,duty);
        if(f instanceof ShoreFolk g)bow=ShoreKit.bow(g,t,duty);
        if(f instanceof FogHand g)bow=Knotwork.bow(g,t,duty);
        if(f instanceof YardHand g)bow=YardTools.bow(g,t,duty);
        if(f instanceof PennyPlayer g)bow=PennyHands.bow(g,t);
        if(f instanceof LanternFamily g)bow=LanternMakers.bow(g,t)*duty;
        if(f instanceof LanternMakers.Friend g)bow=g.bow(t);
        if(f instanceof SunTroupe g)bow=FeatherPlayers.bow(g,t,duty);
        if(f instanceof Outrider g)bow=TravellingKit.bow(g,t,duty);
        if(f instanceof BellFoundry g)bow=FoundryHands.bow(g,t,duty);
        if(f instanceof GateHours g){
            if(verdict!=0 && near)duty=1;
            bow=TowerHands.bow(g,t,duty,verdict);
        }
        if(f instanceof RiverHand row && FlyTurn.motion(verdict)!=0){
            if(near)duty=1;
            bow=FlyHands.bow(row,verdict);
        }
        if(f instanceof LoftFolk row && row.nave() && NaveTurn.action(verdict)!=0){
            if(near)duty=1;
            bow=NaveHands.bow(verdict);
        }
        if(f instanceof RelayHand g)bow=RelayClerk.bow(g,t,duty);
        if(f instanceof StreetCook g)bow=CookHands.bow(g,t,duty);
        if(f instanceof PageHands.Reader g)bow=g.bow(t);
        if(f instanceof FirelightHands g)bow=g.bow(t);
        if(f instanceof CrustHands g)bow=g.bow(t);
        if(f instanceof CookHands.Diner)bow=.092+.219*duty;
        if(f instanceof MarketHand g)bow=BasketHands.bow(g,t,duty);
        double pace=min(1,speed*1.994);
        double breath=cos(.144*t+f.id());
        double step=stride*.971+f.id();
        if(f instanceof SunBearer g && verdict==2){
            // Four footfalls follow the eased turn, even with zero ground velocity.
            double turn=RoadSalute.turn(g.stop(t));
            if(turn>0 && turn<1){
                step=4*PI*turn+(g.lantern()?0:PI);
                pace=max(pace,.72*min(1,min(turn,1-turn)*11));
            }
        }
        float lift=(float)(-1.03+.633*pace*abs(sin(step))+.157*breath-4.109*bow);
        if(f instanceof SillFolk g){
            lift=Math.min(-.184F,lift);
            lift+=(-4.754F-lift)*AtTheWindow.sit(g,duty,pace);
        }
        if(f instanceof Teahouse g && g.seated() && duty>0)
            lift=(float)(10.11/size-11.7+.112*breath);
        if(f instanceof FeatherFolk g && g.seated() && duty>0)
            lift=(float)(10.076/size-11.7+.145*breath);
        if(f instanceof SunTroupe g)lift=FeatherPlayers.lift(g,t,duty,lift);
        if(f instanceof ButtonFolk g && g.dancer()>=0){
            var dance=new RibbonPose(g,t,near,null,-1);
            return new LampHands(f,t,dance.beat,pace,dance.lift,yaw,size,duty,dance.swing,dance.bow,dance,false,0,false);
        }
        return new LampHands(f,t,step,pace,lift,yaw,size,duty,breath,bow,null,rest,verdict,false);
    }
    Vector3f hand(int s){
        double flip=f.id()%3==1?-1:1;
        double beat=sin(t*.266+f.id());
        double v=work*beat;
        double x=3.6,y=16.3+lift+.41*breath,z=-6.49;
        boolean lead=s==flip;
        if(FlyHands.live(this) || HearingHands.live(this) ||
            f instanceof LoftFolk desk && desk.nave() && NaveTurn.action(settlement)!=0 ||
            f instanceof SillFolk || f instanceof BenchHand || f instanceof Teahouse || f instanceof FeatherFolk || f instanceof WillowFolk || f instanceof Visitors || f instanceof RescueCrew || f instanceof CurioHands || f instanceof FieldHand || f instanceof TiltFolk || f instanceof Fishmonger || f instanceof ShoreFolk || f instanceof FogHand || f instanceof YardHand || f instanceof PennyPlayer || f instanceof LanternFamily || f instanceof LanternMakers.Friend ||
            f instanceof Roundsman || f instanceof BenchWork || f instanceof MarketHand || f instanceof SunBearer ||
            f instanceof SunTroupe || f instanceof Outrider || f instanceof BellFoundry || f instanceof GateHours || f instanceof RelayHand || f instanceof StreetCook || f instanceof CrustHands || f instanceof CookHands.Diner || f instanceof PageHands.Reader || f instanceof FirelightHands){
            var target=portrait()?new Vector3f((float)(s*(lead?6.408:5.765)),
                    (float)(lift+(lead?17.266+.831*breath:14.539+.339*breath)),lead?-6.352F:-3.385F):
                f instanceof GuildHand worker && ProofHands.live(this)?ProofHands.hand(this,worker,s,lead):
                f instanceof RiverHand row?FlyHands.hand(this,row,s,lead):
                f instanceof CourtGuest g?HearingHands.hand(this,g,s,lead):
                f instanceof LoftFolk desk?NaveHands.hand(this,desk,s):
                f instanceof SunBearer g?Standards.hand(this,g,s,lead):
                f instanceof MarketHand g?BasketHands.hand(this,g,s,lead):
                f instanceof WillowFolk g?WillowPlayers.hand(this,g,s):
                f instanceof SillFolk g?AtTheWindow.hand(this,g,s):
                f instanceof BenchHand g?BenchHands.hand(this,g,s):
                f instanceof Teahouse g?KitchenHands.hand(this,g,s):
                f instanceof FeatherFolk g?PaperHands.hand(this,g,s):
                f instanceof Visitors g?Bellhops.hand(this,g,s):
                f instanceof RescueCrew g?KennelHands.hand(this,g,s):
                f instanceof CurioHands g?GloveHands.hand(this,g,s):
                f instanceof FieldHand g?Brushwork.hand(this,g,s):
                f instanceof TiltFolk g?ShieldHands.hand(this,g,s):
                f instanceof Fishmonger g?FishBasket.hand(this,g,s):
                f instanceof ShoreFolk g?ShoreKit.hand(this,g,s):
                f instanceof FogHand g?Knotwork.hand(this,g,s):
                f instanceof YardHand g?YardTools.hand(this,g,s):
                f instanceof PennyPlayer g?PennyHands.hand(this,g,s):
                f instanceof LanternFamily g?LanternMakers.hand(this,g,s,lead):
                f instanceof LanternMakers.Friend g?LanternMakers.hand(this,g,s):
                f instanceof SunTroupe g?FeatherPlayers.hand(this,g,s,lead):
                f instanceof Outrider g?TravellingKit.hand(this,g,s,lead):
                f instanceof BellFoundry g?FoundryHands.hand(this,g,s,lead):
                f instanceof GateHours g?TowerHands.hand(this,g,s,lead):
                f instanceof RelayHand g?RelayClerk.hand(this,g,s,lead):
                f instanceof StreetCook g?CookHands.hand(this,g,s,lead):
                f instanceof PageHands.Reader g?PageHands.hand(this,g,s,lead):
                f instanceof FirelightHands g?g.hand(this,s,lead):
                f instanceof CrustHands g?g.reach(this,s,lead):
                f instanceof CookHands.Diner g?CookHands.eat(this,g,s,lead):
                f instanceof Roundsman r?ShoulderLoads.hand(this,r,s,lead):
                GuildTools.hand((BenchWork)f,t,s,lead,work,lift,breath);
            if(acting!=null && work<.2 && f instanceof SillFolk && !SilkLine.busy(this))target=acting.aim(target,lift,s);
            boolean fitted=f instanceof SillFolk;
            var joint=f instanceof SillFolk local?FencerFit.shoulder(spine(),lift,s,AtTheWindow.shoulder(local)):
                spine().transform(new Vector3f(6.25F*s,9.85F,.12F)).add(0,11.4F+lift,0);
            // Apply the two-bone reach limit before both the tool and
            // the arm use it. Both must follow exactly the same wrist.
            float len=target.distance(joint);
            float maximum=fitted?9.877F:8.69F;
            if(len>maximum || len<1.48F){
                if(len<.001F)return joint.add(0,-1.52F,0);
                target.sub(joint).mul(Math.clamp(len,1.48F,maximum)/len).add(joint);
            }
            return target;
        }
        if(f instanceof WardFolk patient){
            var base=WardHands.hand(patient,t,s,lead,work,lift,breath);
            return settlement==0?base:IdaCake.hand(settlement,s,base,lift,breath);
        }
        switch(f.gesture()){
            case CHOIR -> {x=5.1;y+=2.627+1.147*breath;z+=.63;}
            case READER -> {x=4.683;y+=1.54+work*1.36;z+=.41*work;}
            case BEARER -> {x=2.763;y+=5.26*work+.531*breath;z-=.766;}
            case NECTAR -> {x=lead?2.4:4.228;y+=lead?-.39:1.873+.727*v;z+=lead?.28:-.807;}
            case HOST -> {x=lead?6.44+1.018*v:1.67;y+=lead?4.512*work:-2.97;z+=lead?-.94:1.58;}
            case LEDGER -> {x=lead?1.391+.938*v:3.06;y+=lead?1.831-.436*v:-.37;z-=lead?.571:1.143;}
            case SPOOL,LACER -> {x+=work*(.95+1.484*beat);y+=s*flip*(.698+work*(.89+beat));}
            case CUTTER -> {x=lead?3.416:2.812;y+=lead?work*(2.429+3.316*beat):-.74;}
            case PATCH -> {x=lead?4.011:3.668;y+=lead?work*(.925+1.74*v):.931;z+=lead?2.411*v:0;}
            case TAPER -> {x=3.51;y+=lead?4.1+2.678*v:-2.634;}
            case FOLDER -> {x=4.324+v*.906;y+=lead?1.864*work:0;z+=lead?v*.876:0;}
        }
        if(f instanceof RiverHand watch)switch(watch.job()){
            case CATCH->{x=lead?2.61:3.768;y+=lead?1.049+1.874*work+1.065*v:-.88;z+=lead?-.37:1.166;}
            case GLASS->{x=lead?2.29:1.375;y+=work*(lead?9.05:8.138)+1.427;z+=lead?2.209:-1.971*work;}
            case SALT->{x=4.603;y+=-2.441+2.767*work;z-=1.463;}
            case BAIT->{x=lead?5.388:2.136;y+=lead?1.74*v:1.071;z-=lead?-.39:.27;}
            case LAUNCH->{x=4.046;y+=1.665*work+.407*breath;z-=1.271;}
            case RIBBON->{x=lead?5.093:3.765;y+=lead?3.1+4.377*work:-2.565;z+=lead?-.836:2.981;}
            case MALLET->{x=lead?4.567:2.281;y+=lead?2.52+work*(1.937+3.866*beat):-.897;}
            default->{}
        }
        if(f instanceof BellCrew a)switch(a.task()){
            case LIFE->{x=3.945+.38*work;y+=work*(1.311+1.168*beat);z=-7.73-2.02*work;}
            case DIVER->{x=2.71;y+=lead?.83*work:1.216*work;z=-7.337;}
            case TOOLS->{x=lead?4.85:2.317;y+=lead?.72+work*(1.718+3.266*beat):-.073;z-=lead?-.38:1.281;}
            case LENS->{x=lead?2.661+1.372*v:2.241;y+=lead?.831+1.65*work:0;z-=lead?work*1.182:.451;}
            case TENDER->{x=3.774;y+=work*(lead?3.039*beat:-2.677*beat);z-=lead?.516:1.163;}
            case REEF->{x=lead?4.561+1.82*v:2.163;y+=lead?-.85+work*(2.21+2.689*beat):.06;z-=lead?1.63*work:.717;}
            case COOK->{x=lead?4.88:2.217;y+=lead?2.433*work:1.029;z-=lead?.831:.957;}
            default->{}
        }
        if(f instanceof ButtonFolk g){
            double play=work*sin(t*PI/9+f.id());
            switch(g.job()){
                case SCALE->{x=lead?1.78:2.63;y+=lead?2.404+.61*v:.28;z=-7.569;}
                case CUP,KETTLE->{x=lead?2.571:4.191;y+=lead?2.36+work*(1.557+1.466*beat):-.843;z=-7.609;}
                case HARVEST->{x=4.084;y=15.77+lift+1.488*work;z=-7.63;}
                case SEED,BLOOM->{x=lead?2.39+v:3.26;y+=lead?2.37+1.892*work:.45;z=-7.261;}
                case RIM->{x=lead?4.07:3.361;y+=lead?1.1+2.99*v:.231;z=-7.353;}
                case FLOUR->{x=4.331;y=15.916+lift+2.114*work;z=-7.813;}
                case BELL->{x=lead?5.131:2.343;y+=lead?3.963*work+2.43*v:-.759;z=-7.394;}
                case SASH,COAT->{x=3.501+(1.35+1.39*beat)*work;y=16.07+lift+flip*s*(1.263+.957*play);z=-7.02;}
                case FEATHER,HAT->{x=lead?3.651:3.06;y+=lead?3.214+1.271*play:.946;z=-7.63;}
                case CUSTOMER->{x=lead?5.79+1.621*play:2.542;y+=lead?4.911*work:.743;z=lead?-5.721:-7.595;}
                case FIDDLE->{
                    double draw=4.89+2.326*play;
                    x=lead?.77+.689*draw:6.643+.29*work*cos(t*.77);
                    y=lift+(lead?21.77-.72475*draw:21.56);
                    z=lead?-6.416:-4.989;
                }
                case DRUM->{
                    double up=AppleHands.rebound(s,t,work);
                    x=4.543+.271*up;y=lift+18.056+2.914*up;z=-5.647-.646*up;
                }
                case DANCE->throw new IllegalStateException("Missing ribbon pose");
            }
        }
        if(f instanceof RingRunner runner){
            double reach=runner.call(t)?work:0;
            double tap=(work-reach)*cos(t*.322+f.id());
            switch(runner.sign()){
                case BELL -> {x=lead?3.819:2.331;y+=lead?1.75+3.513*tap+reach*4.76:-1.42;z=-6.67;}
                case SHOE -> {x=lead?2.465:3.731;y+=lead?1.913+1.14*tap:-.76;z=-7.52;}
                case BLADE -> {x=lead?4.762+tap:2.691;y+=lead?1.573+3.744*tap:-.632;z=-7.267;}
                case POT -> {x=4.662;y=15.27+lift+work*1.616+1.88*reach;z=-7.326;}
                case BOW -> {x=lead?3.318+1.19*tap:3.162;y=16.92+lift+(lead?1.929+tap*1.827:-1.478);z=-7.596;}
                case APPLE -> {x=lead?2.48:3.413;y+=lead?1.091+2.183*tap:1.723;z=-7.72;}
                case CUP -> {x=4.193+tap*.818;y=16.824+lift+reach*1.752+tap*s*.45;z=-7.63;}
            }
            z-=reach*1.85;
        }
        if(f instanceof RailWatch w){
            double beat2=sin(t*.381+w.boat());
            switch(w.gesture()){
                case CUTTER->{x=lead?4.46:2.07;y+=lead?2.14+2.61*v+.81*work:-1.86;z=lead?-7.09:-7.47;}
                case TAPER->{x=lead?4.12:2.58;y+=lead?3.73+4.61*work:-1.48;z-=lead?.84:0;}
                case HOST,BEARER->{x=4.26;y=15.19+lift+3.85*work+.49*breath;z=-7.52;}
                case PATCH,SPOOL,LACER->{x=(lead?2.36:3.25)+work*(.72+1.524*beat2);
                    y=15.61+lift+(lead?1.39+work*(1.624+1.87*v):-.53);z=-7.497+v*.814;}
                case FOLDER->{x=4.432+1.86*work;y+=lead?.74*v:-.74*v;z=-7.37;}
                default->{}
            }
        }
        if(f instanceof CourtGuest a)switch(a.task()){
            case CLOTH -> {
                x=3.422+2.06*work;
                y=17.835+lift+3.192*work+.396*breath+s*.451*v;
                z=-7.098-1.699*work;
            }
            case TOKEN -> {x=4.185;y=15.111+lift+.23*breath+2.738*work;z=-7.119-1.54*work;}
            case STAFF -> {
                x=lead?5.735:1.928;
                y=15.923+lift+(lead?3.41+2.341*work:-3.27)+.341*breath;
                z=lead?-5.641:-6.48;
            }
            case SCROLL -> {x=4.61+.667*work;y+=2.451*work+.427*v;z-=.93;}
            case SPOOL -> {x=4.1+work*(1.239+1.11*beat);y+=s*flip*(.535+work*(1.552+.49*beat));}
            case INK -> {x=lead?2.29+.86*v:2.67;y+=lead?2.074+.697*v:-.231;z-=lead?.81:.51;}
            case WAX -> {x=lead?3.6:4.65;y+=lead?1.771*work:1.244+1.16*v;z-=.951;}
            case SEAL -> {x=lead?1.522:2.572;y+=lead?3.521*work*(1+beat):-.977;z-=lead?1.021:.711;}
        }
        if(f instanceof RamHand ram){
            if(ram.id()<=2){
                x=3.785;
                y=15.24+lift+.584*work+.429*breath;
                z=-7.21+work*2.59*sin(.162*t);
            }else if(ram.id()<=4 || ram.id()%2==0 && ram.id()>8){
                x=4.64;y=14.39+lift+.311*breath+1.17*work;z=-7.006;
            }else if(ram.id()==6){
                x=4.18+s*work*1.53*beat;
                y=15.58+lift+s*(.911+1.66*v);z=-7.187+s*.991*work;
            }else if(ram.id()==5 || ram.id()==7){
                x=lead?3.847+v:4.883;
                y=16.662+lift+(lead?4.59*work+2.744*v:-1.632);
                z=lead?-8.61-.712*work:-5.67;
            }else if(ram.order()>=0){
                x=lead?4.164+v:3.062;
                y=15.67+lift+(lead?1.814+3.271*v:-.462);
                z=lead?-6.141-.376*v:-7.19;
            }
        }
        if(f instanceof DockHand a && WickHands.active(this))return WickHands.hand(this,a,s);
        if(f instanceof DockHand a)switch(a.job()){
            case HAUL->{x=5.098;y=14.49+lift+2.313*work+.32*breath;z=-7.923;}
            case WINCH->{x=4.316;y+=lead?2.314*work+4.273*v:-1.107;z-=lead?1.19*work:0;}
            case DIVER->{x=3.494;y+=lead?1.72*work:1.976*work;z-=.679;}
            case FRUIT->{x=lead?2.782:3.86;y+=lead?4.417*v+1.194*work:-2.035;z-=1.1;}
            case SOUND->{x=3.1;y+=lead?2.987*work+2.184*v:-1.846;z-=lead?1.463+.515*beat:-.893;}
            case LOAN->{x=lead?1.442+1.466*v:3.749;y+=lead?1.37*work:.437*work;z-=.481;}
            case LENS->{x=lead?4.476:4.116;y+=lead?4.742*work+v:-1.011;z+=lead?.224:-1.723;}
            case SHRIMP->{x=lead?1.42:2.764;y+=lead?2.641*work+1.983*v:-2.917;z-=lead?2.291:1.316;}
        }
        if(f instanceof WashDay a)switch(a.lane().craft()){
            case SAIL -> {x=lead?3.843:2.041;y+=lead?2.101*v:.719;z-=lead?.913:1.232;}
            case ROSE -> {x=lead?2.231:.916;y+=lead?work*4.137+2.274*v:1.31;z-=lead?1.044:.677;}
            case SCREEN -> {x=lead?3.501:4.039;y+=lead?2.238*work:0;z+=lead?3.336*v:-.681;}
            case RYE -> {x=4.881;y+=work*.999+1.042*breath;z-=.448;}
            case SOAP -> {x=lead?1.27+.525*v:3.003;y+=lead?.443+.187*v:.269;z+=lead?2.49*v:-.477;}
            case CITRUS -> {x=lead?1.66:2.506;y+=lead?3.98+.996*v:-.511;z+=lead?.61:-.337;}
            case LAMP -> {x=3.522+s*flip*1.069;y+=lead?4.617+2.49*work:.391;z-=1.441;}
            case RUG -> {x=lead?4.113:3.407;y+=lead?3.972*work+4.313*v:-.918;z+=lead?2.354*v:-1.312;}
        }
        if(f instanceof WingMaker a)switch(a.job()){
            case TENDER->{x=lead?5.974:2.448;y+=lead?2.944*work+.066:-2.3;z-=lead?1.675:.793;}
            case NOTE->{x=3.149;y+=4.177*work+1.303;z+=1.736*work;}
            case GLASS->{x=lead?2.607:1.349;y+=work*3.592+(lead?1.022+.883*v:.561);z-=lead?.431:1.062;}
            case TOOL,BLADE->{x=lead?4.47:2.276;y+=lead?1.047+work*(3.462+4.245*beat):-1.588;z-=lead?.97:1.083;}
            case FILE->{x=lead?3.661:1.837;y+=lead?.572:-.517;z+=lead?3.015*v:-1.303;}
            case GRAIN->{x=4.715;y+=.489*work-1.837;z-=.533;}
            case COIL->{x=3.988+1.284*work;y+=s*flip*2.576*v;z+=1.853*s*flip*work*cos(.266*t+f.id());}
            default->{}
        }
        if(f instanceof PostFolk clerk){
            double meet=clerk.sorting(t)*work;
            if(lead){
                x+=meet*(2.19-x);
                z+=meet*(-9.176-z);
                y+=meet*(19.374+lift+.437*v-y);
            }
            if(clerk.job()==PostFolk.Job.BIRD){
                x=lead?4.426:2.922;
                y+=lead?1.821+1.476*work:-1.982;
            }
            if(clerk.job()==PostFolk.Job.FLAG){
                x=5.753+2.854*work;
                y+=s*work*(2.842+3.387*sin(t*.142))+.523;
            }
        }
        return new Vector3f((float)(s*x),(float)(y+s*speed*.43*cos(stride)),(float)z);
    }
    Quaternionf spine(){
        if(f instanceof WillowFolk g && !portrait())return WillowPlayers.spine(this,g);
        if(f instanceof SillFolk g && !portrait()){
            if(SilkLine.busy(this))return SilkLine.pose(this).torso();
            var axis=AtTheWindow.spine(this,g);
            return acting==null?axis:acting.spine(axis);
        }
        if(f instanceof RiverHand row && FlyHands.live(this))return FlyHands.spine(this,row);
        if(f instanceof GuildHand worker && ProofHands.live(this))return ProofHands.spine(this,worker);
        if(f instanceof CourtGuest g && HearingHands.live(this))return HearingHands.spine(this,g);
        if(f instanceof DockHand a && WickHands.active(this))return WickHands.spine(this,a);
        if(f instanceof BenchHand g && !portrait())return BenchHands.spine(this,g);
        if(f instanceof Teahouse g && !portrait())return KitchenHands.spine(this,g);
        if(f instanceof FeatherFolk g && !portrait())return PaperHands.spine(this,g);
        if(f instanceof Visitors g && !portrait())return Bellhops.spine(this,g);
        if(f instanceof RescueCrew g && !portrait())return KennelHands.spine(this,g);
        if(f instanceof CurioHands g && !portrait())return GloveHands.spine(this,g);
        if(f instanceof FieldHand g && !portrait())return Brushwork.spine(this,g);
        if(f instanceof TiltFolk g && !portrait())return ShieldHands.spine(this,g);
        if(f instanceof Fishmonger g && !portrait())return FishBasket.spine(this,g);
        if(f instanceof ShoreFolk g && !portrait())return ShoreKit.spine(this,g);
        if(f instanceof FogHand g && !portrait())return Knotwork.spine(this,g);
        if(f instanceof YardHand g && !portrait())return YardTools.spine(this,g);
        if(f instanceof PennyPlayer g && !portrait())return PennyHands.spine(this,g);
        if(f instanceof LanternFamily g && !portrait())return LanternMakers.spine(this,g);
        if(f instanceof SunTroupe g && !portrait())return FeatherPlayers.spine(this,g);
        boolean player=f instanceof ButtonFolk a && a.musician();
        return new Quaternionf().rotationYXZ((float)(.125*speed*sin(stride)+.081*sin(t*.125)*work),
            (float)(-.065-.327*bow+(player?.049:f.gesture()==CHOIR?.141:-.16)*work),(float)(-.043*speed*cos(stride)));
    }
    Quaternionf gaze(){
        if(f instanceof DockHand a && WickHands.active(this))return WickHands.gaze(this,a);
        if(acting!=null)return acting.head(new Quaternionf().rotationYXZ(
            (float)(.197*sin(.062*t+f.id())*(1-work)),(float)(-.043-.43*bow+.052*breath),
            (float)(.09*cos(t*.083+f.id()))));
        if(portrait())return new Quaternionf().rotationYXZ(
            (float)(.074*sin(t*.088+f.id())),(float)(.046*breath+.044*sin(.24*t)),(float)(.073*cos(t*.054)));
        boolean choir=f.gesture()==CHOIR;
        boolean player=f instanceof ButtonFolk a && a.musician();
        double raised=player?.071:choir || f.gesture()==BEARER || f.gesture()==HOST?.231:-.275;
        if(f instanceof SunBearer g)raised=-.093+.388*g.toss(t)-.084*g.dip(t);
        if(f instanceof WillowFolk g)raised=WillowPlayers.gaze(this,g);
        if(f instanceof SillFolk g)raised=AtTheWindow.gaze(this,g);
        if(f instanceof BenchHand g)raised=BenchHands.gaze(this,g);
        if(f instanceof Teahouse g)raised=KitchenHands.gaze(this,g);
        if(f instanceof FeatherFolk g)raised=PaperHands.gaze(this,g);
        if(f instanceof Visitors g)raised=Bellhops.gaze(this,g);
        if(f instanceof RescueCrew g)raised=KennelHands.gaze(this,g);
        if(f instanceof CurioHands g)raised=GloveHands.gaze(this,g);
        if(f instanceof FieldHand g)raised=Brushwork.gaze(this,g);
        if(f instanceof TiltFolk g)raised=ShieldHands.gaze(this,g);
        if(f instanceof Fishmonger g)raised=FishBasket.gaze(this,g);
        if(f instanceof ShoreFolk g)raised=ShoreKit.gaze(this,g);
        if(f instanceof FogHand g)raised=Knotwork.gaze(this,g);
        if(f instanceof YardHand g)raised=YardTools.gaze(this,g);
        if(f instanceof PennyPlayer g)raised=PennyHands.gaze(this,g);
        if(f instanceof LanternFamily g)raised=(-.184+.532*g.send(t)+.136*g.call(t))*work;
        if(f instanceof LanternMakers.Friend g)raised=g.look(t);
        if(f instanceof SunTroupe g)raised=FeatherPlayers.gaze(g,t);
        if(f instanceof Outrider g)raised=(g.road()?.094:-.22)+.282*g.call(t)-.077*g.gesture(t);
        if(f instanceof BellFoundry g)raised=-.191+.379*g.call(t)+.171*g.meet(t)-.251*g.tap(t);
        if(FlyHands.live(this))raised=FlyHands.gaze(settlement);
        if(ProofHands.live(this))raised=ProofHands.gaze(settlement);
        if(HearingHands.live(this))raised=HearingHands.gaze(settlement);
        if(f instanceof GateHours g)raised=TowerHands.gaze(g,t,settlement);
        if(f instanceof LoftFolk row && row.nave() && NaveTurn.action(settlement)!=0)
            raised=switch(NaveTurn.action(settlement)){
                case NaveTurn.WRITE->-.26;
                case NaveTurn.GIVE,NaveTurn.TAKE->-.125;
                default->.04;
            };
        if(f instanceof RelayHand g)raised=g.clerk()?.061+.149*g.offer(t)+.133*g.call(t):
            -.17+.321*g.offer(t)+.162*g.call(t);
        if(f instanceof StreetCook g && !g.calls(t))raised=-.291;
        if(f instanceof CrustHands g)raised=g.gaze(t);
        if(f instanceof CookHands.Diner)raised=-.22;
        if(f instanceof PageHands.Reader g)raised=g.gaze(t);
        if(f instanceof FirelightHands g)raised=g.gaze(t);
        var head=new Quaternionf().rotationYXZ(
            (float)(player?.214*sin(t*.054+f.id()):.197*sin(.062*t+f.id())*(1-work)),(float)(-.043+raised*work-.43*bow+.052*breath),
            (float)(.09*cos(t*.083+f.id())));
        return f instanceof GuildHand g && !ProofHands.live(this)?GuildTools.glance(g,this,head):head;
    }
    Map<String,Quaternionf> joints(){
        if(ribbons!=null)return ribbons.joints();
        var m=new HashMap<String,Quaternionf>(17);
        boolean choir=f.gesture()==CHOIR;
        var spine=spine();
        m.put("body",spine);
        m.put("head",new Quaternionf(spine).conjugate().mul(gaze()));
        boolean longSkirt=f instanceof GuildHand a && "city_townsfolk_chime_1".equals(CityDress.workshop(a));
        var hem=new Quaternionf().rotationY((float)(.163*speed*sin(stride)));
        if(longSkirt)hem.rotateX((float)(.109+.257*speed*(.47+.53*abs(sin(stride)))));
        m.put("hem",hem);
        if(f instanceof GuildHand g && "city_townsfolk_striker_2".equals(CityDress.workshop(g)))
            m.put("swing_apron",new Quaternionf());
        m.put("cape",new Quaternionf().rotationX((float)(-.184-.37*speed+.083*cos(stride))));
        double mouth=f instanceof CourtGuest?
            acting!=null && HearingTurn.action(settlement)==HearingTurn.SPEAK?acting.mouth().open()*.263:0:choir?(.123+.069*cos(t*.617))*(1-bow):f.gesture()==HOST?.102*work*(1+breath):0;
        if(f instanceof Roundsman r && !resting && work>.64 && r.call(t))mouth=.153+.094*cos(t*.838);
        if(f instanceof SunBearer g)mouth=g.call(t)*work*(.167+.114*sin(t*.785));
        if(f instanceof LanternMakers.Friend)mouth=FairPaint.span(t,34,37,98,104)*(.15+.077*cos(t*.68)+.061*sin(t*.218));
        if(f instanceof WillowFolk g)mouth=g.call(t)*(.184+.131*sin(t*.746+f.id()));
        if(FlyHands.live(this))mouth=acting!=null && FlyTurn.motion(settlement)==FlyTurn.SAY?acting.mouth().open()*.263:0;
        if(f instanceof SillFolk)mouth=0;
        if(f instanceof BenchHand g && settlement>0)mouth=g.call(t)*(.21+.151*sin(t*.79+g.id()));
        if(f instanceof Teahouse g)mouth=g.call(t)*(.16+.16*sin(t*.725+g.id()));
        if(f instanceof FeatherFolk g)mouth=g.call(t)*(.184+.131*sin(t*.746+f.id()));
        if(f instanceof Visitors g)mouth=g.call(t)*(.174+.137*sin(t*.819+f.id()));
        if(f instanceof RescueCrew g)mouth=g.call(t)*(.174+.137*sin(t*.819+f.id()));
        if(f instanceof CurioHands g)mouth=g.call(t)*(.174+.137*sin(t*.819+f.id()));
        if(f instanceof FieldHand g)mouth=g.call(t)*(.174+.137*sin(t*.819+f.id()));
        if(f instanceof TiltFolk g)mouth=g.call(t)*(.174+.137*sin(t*.819+f.id()));
        if(f instanceof Fishmonger g)mouth=g.call(t)*(.174+.137*sin(t*.819+f.id()));
        if(f instanceof ShoreFolk g)mouth=g.call(t)*(.174+.137*sin(t*.819+f.id()));
        if(f instanceof FogHand g)mouth=g.call(t)*work*(.178+.136*sin(t*.89+f.id()));
        if(f instanceof YardHand g)mouth=g.call(t)*work*(.162+.125*sin(t*.91+f.id()));
        if(f instanceof PennyPlayer g)mouth=g.call(t)*work*(.143+.125*sin(t*.94+f.id()));
        if(f instanceof LanternFamily g)mouth=g.call(t)*work*(.161+.147*sin(t*.84+f.id()));
        if(f instanceof SunTroupe g)mouth=g.call(t)*work*(.161+.147*sin(t*.84+f.id()));
        if(f instanceof Outrider g)mouth=g.call(t)*work*(.174+.145*sin(t*.691+f.id()));
        if(f instanceof BellFoundry g)mouth=g.call(t)*work*(.177+.137*sin(t*.733));
        if(f instanceof GateHours g)mouth=settlement==0?g.call(t)*work*(.158+.119*sin(t*.741)):
            acting!=null && BridgeTurn.speaking(settlement)?acting.mouth().open()*.263:0;
        if(f instanceof RelayHand g)mouth=g.call(t)*work*(.144+.126*sin(t*.709));
        if(f instanceof StreetCook g)mouth=g.offer(t)*work*(.159+.125*sin(t*.656));
        if(f instanceof FirelightHands g)mouth=g.mouth(t);
        if(f instanceof PageHands.Reader g)mouth=g.talk(t)*(.14+.096*cos(t*.737)+.063*sin(t*.426));
        if(f instanceof CrustHands g)mouth=g.chew(t)*(.139+.117*cos(t*1.125));
        if(f instanceof CookHands.Diner g)mouth=CookHands.chew(g.local(t))*(.134+.109*cos(t*.897));
        if(f instanceof MarketHand g)mouth=g.call(t)*work*(.171+.093*sin(t*.633+g.id()));
        if(f instanceof RingRunner r && r.call(t))mouth=.21+.114*sin(t*.56);
        if(f instanceof RailWatch w && w.speaking(t))mouth=.14+.115*cos(t*.74);
        if(f instanceof GuildHand)mouth=acting!=null && (ProofPulse.move(settlement)==ProofPulse.SAY ||
            ProofPulse.move(settlement)==ProofPulse.OFFER)?acting.mouth().open()*.263:0;
        else if(f instanceof BenchWork g)mouth=g.speaking(t)?.139+.097*cos(t*.61+g.id()):0;
        if(f instanceof WardFolk w && w.talking(t))mouth=.096+.091*cos(t*.47+w.id());
        if(f instanceof ButtonFolk g && g.speaking(t))mouth=.148+.102*cos(t*.61);
        if(f instanceof LoftFolk row && row.nave())
            mouth=acting!=null && NaveTurn.action(settlement)==NaveTurn.TELL?acting.mouth().open()*.263:0;
        if(portrait())mouth=.121+.073*sin(t*.674);
        m.put("mouth",new Quaternionf().rotationX((float)mouth));
        for(int s:SIDE){
            if(f instanceof SillFolk g){
                FencerFit.reach(m,spine,lift,s,hand(s),AtTheWindow.shoulder(g));
                AtTheWindow.step(m,this,g,s);
                continue;
            }
            FighterRig.reach(m,spine,lift,s,hand(s));
            if(f instanceof Teahouse g && g.seated() && work>0 && !portrait()){
                double tap=g.id()==8 && s==1?g.action(t):0;
                FighterRig.plant(m,lift,s,s*(g.id()==3?3.479F:2.898F),
                    (float)(2.463+1.51*tap),(float)(-5.505+.687*s+.139*breath),(float)(3+9*tap));
                continue;
            }
            if(f instanceof FeatherFolk g && g.seated() && work>0 && !portrait()){
                // Avis tucks one boot back. Emil stretches both legs after
                // a long watch. Dena taps her four steps, rests, repeats.
                double beat=g.local(t)*6;
                double tap=g.id()==15 && s>0 && beat<4?pow(sin(PI*beat),4):0;
                double reach=g.id()==11?4.63+.693*s:g.id()==13?5.43-.528*s:4.808+.323*s;
                FighterRig.plant(m,lift,s,s*(g.id()==13?3.48F:2.74F),
                    (float)(1.706+1.49*tap),(float)(-reach+.098*breath),(float)(11*tap));
                continue;
            }
            if(f instanceof SunTroupe g && FeatherPlayers.foot(m,this,g,s))continue;
            double b=stride+(s>0?0:PI);
            double up=max(0,sin(b))*speed;
            if(longSkirt){
                FighterRig.plant(m,lift,s,(float)(s*1.706),(float)(1.61+up*1.862),
                    (float)(s*(.217+2.184*bow)+3.423*speed*cos(b)),(float)(up*15));
                continue;
            }
            FighterRig.plant(m,lift,s,(float)(s*(2.194+.739*bow)),
                (float)(1.64+up*3.64),(float)(s*(.384+3.118*bow)+4.509*speed*cos(b)),(float)(up*21));
        }
        return m;
    }
    public void submit(PoseStack stack,SubmitNodeCollector collector,BedrockGeoRig mesh,Identifier skin,
            int palette,int light,int overlay,double distance){
        var links=joints();
        boolean close=f instanceof SillFolk && distance<35*35;
        var body=close && expression==null?wearing(StreetFace.working((SillFolk)f,palette,t)):this;
        boolean fingers=close && !portrait && work>0 && !SilkLine.busy(this);
        boolean quay=f instanceof DockHand && WickHands.active(this) && distance<35*35;
        if(quay && expression==null)body=wearing(StreetFace.quay((DockHand)f,palette,t));
        boolean court=HearingHands.live(this) && distance<24*24;
        if(court && expression==null)body=wearing(HearingHands.expression(this,palette));
        boolean fly=FlyHands.live(this) && distance<24*24;
        if(fly && expression==null)body=wearing(FlyHands.face(this,palette));
        boolean proof=ProofHands.live(this) && distance<24*24;
        if(proof && expression==null)body=wearing(ProofHands.face(this,palette));
        // Match the authored head about its collar. Also check the actual
        // skin, so a saved worker in an older cut retains its original face.
        String tailored=proof?CityDress.workshop((GuildHand)f):null;
        double fit=tailored!=null && skin.getPath().endsWith("/"+tailored+".png")?.539:1;
        var dressed=body;
        boolean byLamp=court || fly || proof || NaveHands.live(this) && distance<24*24;
        String kit=quay || byLamp?"talking_worker":close?(fingers?"expression_hands":"expression"):
            f instanceof WardFolk nurse && nurse.job()!=WardFolk.Job.GUIDE?"bedside":"unarmed";
        stack.pushPose();
        if(f instanceof Teahouse g && g.seated() && work>0 && !portrait())stack.translate(0,0,.693);
        if(f instanceof FeatherFolk g && g.seated() && work>0 && !portrait())stack.translate(-.538,0,0);
        RenderCompat.rotateDegrees(stack,Axis.YP,180-yaw);
        if(f instanceof SillFolk g)stack.scale(g.breadth(),1,1.041F);
        stack.pushPose();
        stack.scale(size/16,size/16,size/16);
        stack.translate(0,lift,0);
        collector.order(0).submitCustomGeometry(stack,RenderTypes.entityCutout(skin),
            (pose,ink)->mesh.articulated(links,kit,palette,pose,ink,light,overlay,-1));
        stack.popPose();
        collector.order(1).submitCustomGeometry(stack,RenderTypes.entityCutoutCull(ATLAS),(pose,ink)->{
            var d=new FairPaint(pose,ink,true);
            d.lit(light);
            int detail=distance<21*21?2:distance<43*43?1:0;
            if(byLamp)NaveHands.perform(d,dressed,palette,detail,fit);
            dressed.draw(d,detail,light,mesh.civicShoulder());
        });
        stack.popPose();
    }


    void draw(FairPaint d,int detail,int light){draw(d,detail,light,0);}
    void draw(FairPaint d,int detail,int light,float sleeve){
        d.push(0,0,0).scale(size/16);
        if(ribbons!=null){
            ribbons.draw(d,detail);
            d.pop();
            return;
        }
        var left=hand(-1);var right=hand(1);
        var middle=f instanceof LoftFolk row && row.nave() && NaveTurn.action(settlement)==NaveTurn.WRITE?
            NaveHands.support(this,left):left.lerp(right,.5F,new Vector3f());
        int s=f.id()%3==1?-1:1;
        var hi=s>0?right:left;var lo=s>0?left:right;
        if(f instanceof RiverHand bank){
            if(FlyHands.live(this)){
                FlyHands.draw(d,this,bank,hi,lo,detail);
                d.pop();
                return;
            }
            if(FlyTurn.style(settlement)!=0 && detail>0)FlyHands.pin(d,this,bank,lo,detail);
        }
        if(f instanceof SunBearer g){
            Standards.draw(d,this,g,hi,lo,s,detail,light);
            d.pop();
            return;
        }
        if(f instanceof WillowFolk g){
            WillowPlayers.draw(d,this,g,left,right,detail);
            d.pop();
            return;
        }
        if(f instanceof SillFolk g){
            d.faceLight(true);
            AtTheWindow.draw(d,this,g,left,right,detail);
            d.faceLight(false);
            d.pop();
            return;
        }
        if(f instanceof BenchHand g){
            BenchHands.draw(d,this,g,left,right,detail);
            d.pop();
            return;
        }
        if(f instanceof Teahouse g){
            KitchenHands.draw(d,this,g,left,right,detail);
            d.pop();
            return;
        }
        if(f instanceof FeatherFolk g){
            PaperHands.draw(d,this,g,left,right,detail);
            d.pop();
            return;
        }
        if(f instanceof Visitors g){
            Bellhops.draw(d,this,g,left,right,detail);
            d.pop();
            return;
        }
        if(f instanceof RescueCrew g){
            KennelHands.draw(d,this,g,left,right,detail);
            d.pop();
            return;
        }
        if(f instanceof CurioHands g){
            GloveHands.draw(d,this,g,left,right,detail);
            d.pop();
            return;
        }
        if(f instanceof FieldHand g){
            Brushwork.draw(d,this,g,left,right,detail);
            d.pop();
            return;
        }
        if(f instanceof TiltFolk g){
            ShieldHands.draw(d,this,g,left,right,detail);
            d.pop();
            return;
        }
        if(f instanceof Fishmonger g){
            FishBasket.draw(d,this,g,left,right,detail);
            d.pop();
            return;
        }
        if(f instanceof ShoreFolk g){
            ShoreKit.draw(d,this,g,left,right,detail);
            d.pop();
            return;
        }
        if(f instanceof FogHand g){
            Knotwork.draw(d,this,g,left,right,detail,light);
            d.pop();
            return;
        }
        if(f instanceof YardHand g){
            YardTools.draw(d,this,g,left,right,detail,light);
            d.pop();
            return;
        }
        if(f instanceof PennyPlayer g){
            PennyHands.draw(d,this,g,left,right,detail,light);
            d.pop();
            return;
        }
        if(f instanceof LanternFamily g){
            LanternMakers.draw(d,this,g,hi,lo,s,detail);
            d.pop();
            return;
        }
        if(f instanceof LanternMakers.Friend g){
            LanternMakers.release(d,this,g,hi,lo,detail);
            d.pop();
            return;
        }
        if(f instanceof SunTroupe g){
            FeatherPlayers.draw(d,this,g,hi,lo,s,detail);
            d.pop();
            return;
        }
        if(f instanceof Outrider g){
            TravellingKit.draw(d,this,g,hi,lo,s,detail);
            d.pop();
            return;
        }
        if(f instanceof BellFoundry g){
            FoundryHands.draw(d,this,g,hi,lo,s,detail);
            d.pop();
            return;
        }
        if(f instanceof GateHours g){
            TowerHands.draw(d,this,g,hi,lo,s,detail);
            d.pop();
            return;
        }
        if(f instanceof RelayHand g){
            RelayClerk.draw(d,this,g,hi,lo,s,detail);
            d.pop();
            return;
        }
        if(f instanceof StreetCook g){
            CookHands.draw(d,this,g,hi,lo,s,detail);
            d.pop();
            return;
        }
        if(f instanceof FirelightHands g){
            g.draw(d,this,hi,lo,s);
            d.pop();
            return;
        }
        if(f instanceof PageHands.Reader g){
            PageHands.book(d,this,g,detail);
            d.pop();
            return;
        }
        if(f instanceof CrustHands g){
            g.draw(d,this,hi,lo,detail);
            d.pop();
            return;
        }
        if(f instanceof CookHands.Diner g){
            CookHands.taste(d,this,g,hi,lo,s,detail);
            d.pop();
            return;
        }
        if(f instanceof MarketHand g){
            BasketHands.draw(d,this,g,hi,lo,middle,s,detail);
            d.pop();
            return;
        }
        if(f instanceof Roundsman carrier){
            ShoulderLoads.draw(d,this,carrier,hi,lo,middle,s,detail,light);
            d.pop();
            return;
        }
        if(f instanceof ButtonFolk g){
            AppleHands.draw(d,g,hi,lo,middle,t,s,detail,work,lift,speed);
            d.pop();
            return;
        }
        if(f instanceof BenchWork maker){
            if(maker instanceof GuildHand worker && ProofHands.live(this))ProofHands.draw(d,this,worker,hi,lo,middle,s,detail);
            else GuildTools.draw(d,maker,hi,lo,middle,t,s,detail,work,lift);
            if(maker instanceof GuildHand && ProofPulse.badge(settlement)>0 && detail>0)ProofHands.tab(d,this,s);
            d.pop();
            return;
        }
        if(f instanceof WardFolk patient){
            WardHands.draw(d,patient,hi,lo,middle,t,s,detail,work,lift,settlement);
            d.pop();
            return;
        }
        if(f instanceof RingRunner runner){
            RunnerTools.draw(d,runner,hi,lo,middle,t,s,detail,lift,speed);
            d.pop();
            return;
        }
        if(f instanceof RailWatch resident){
            WatchHands.draw(d,resident,hi,lo,middle,t,s,detail,work,lift);
            d.pop();
            return;
        }
        if(f instanceof CourtGuest visitor){
            CourtTools.draw(d,visitor,hi,lo,middle,t,s,detail,work,lift,this,sleeve);
            d.pop();
            return;
        }
        var street=f instanceof LoftFolk lamp?lamp.street():
            f instanceof RamHand?GardenStreet.MINT:
            f instanceof BellCrew keeper?(keeper.side()<0?GardenStreet.MINT:GardenStreet.POOL):
            f instanceof DockHand sailor?(sailor.post().lz()<0?GardenStreet.MINT:GardenStreet.POOL):
            f instanceof WashDay dyer?dyer.lane().district():
            f instanceof WingMaker maker?maker.job().colour:
            f instanceof PostFolk post?post.road().colour():RiverTools.thread((RiverHand)f);
        int petal=f instanceof RamHand ram?RamBread.colour(ram):f instanceof BellCrew keeper?BellTools.color(keeper):f instanceof DockHand sailor?sailor.vessel().paint:street.petal;
        int trim=f instanceof DockHand sailor?sailor.vessel().edge:street.heart,ink=tone(petal,116);
        double v=work*sin(.266*t+f.id());
        boolean wearing=f instanceof RiverHand watch && RiverTools.show(d,watch,hi,lo,middle,t,s,detail,petal,ink,work,v);
        if(f instanceof PostFolk post)
            wearing=PostTools.wear(d,post,hi,lo,middle,t,s,detail,work,breath,lift);
        if(f instanceof RamHand ram)
            wearing=RamBread.dress(d,ram,hi,lo,middle,t,s,detail,work,lift);
        if(f instanceof BellCrew keeper)
            wearing=BellTools.wear(d,keeper,hi,lo,middle,t,s,detail,work,lift);
        if(f instanceof DockHand hand)
            wearing=PierWork.show(d,hand,hi,lo,middle,t,s,detail,work,lift,this);
        if(f instanceof WashDay dyer)
            wearing=WorkSmocks.show(d,dyer,hi,lo,middle,t,s,detail,work,breath,lift);
        if(f instanceof WingMaker maker)
            wearing=WingTools.wear(d,maker,hi,lo,middle,t,s,detail,work,breath,lift);
        if(f instanceof LoftFolk row && row.nave() && settlement!=0)
            NaveHands.leaf(d,this,middle,petal,trim,detail);
        if(!wearing)switch(f.gesture()){
            case READER,CHOIR -> {
                d.push(middle.x,middle.y,middle.z).lean(atan2(right.y-left.y,right.x-left.x)).tip(.728+.044*breath);
                open(d,ink,detail);
                if(f instanceof LoftFolk row && row.nave() && settlement!=0)
                    NaveHands.margin(d,this,petal,trim,detail);
                d.pop();
            }
            case FOLDER,SPOOL,LACER -> {
                for(int k:SIDE){
                    var at=hand(k);
                    d.push(at.x,at.y,at.z);
                    d.box(0,0,0,1.34,4.61,1.37,GOLD);
                    d.box(0,0,0,1.581,3.39,1.491,petal);
                    d.pop();
                }
                if(f.gesture()==FOLDER){
                    d.push(middle.x,middle.y,middle.z).lean(atan2(right.y-left.y,right.x-left.x));
                    for(int k:SIDE){
                        d.push(0,0,0).yaw(k*(.184+.371*v));
                        d.box(k*2.32,0,0,4.721,6.35,.31,CANDLE);
                        d.box(k*3.9,0,-.2,.427,6.18,.21,petal);
                        d.box(k,0,-.196,1.6,2.1,.286,trim);
                        d.pop();
                    }
                    d.pop();
                }else{
                    int n=f.gesture()==LACER?5:2;
                    for(int k=0;k<n;k++){
                        double m=(k-(n-1)*.5)*.884;
                        rod(d,k%2==0?petal:GOLD,.262,left.x,left.y+m,left.z,
                            middle.x,middle.y-.621+m,middle.z-.27);
                        rod(d,k%2==0?petal:GOLD,.262,middle.x,middle.y-.621+m,middle.z-.27,
                            right.x,right.y+(n>2?-m:m),right.z);
                    }
                }
            }
            case BEARER -> {
                // A hinged, glowing processional lamp and its two grips.
                rod(d,GOLD,.876,left.x,left.y,left.z,right.x,right.y,right.z);
                d.push(middle.x,middle.y,middle.z).tip(.157*cos(stride)*speed);
                for(int k:SIDE)rod(d,GOLD,.437,2.677*k,0,0,2.561*k,-3,0);
                turn(d,8,ink,-3,3.53,-2.304,3.5,-1.88,1.69);
                glow(d);
                turn(d,8,CANDLE,-8,1.61,-5.9,3.142,-3,2.393);
                d.lit(light);
                for(int i=0;i<(detail>0?8:4);i++){
                    d.push(0,0,0).yaw(i*PI/(detail>0?4:2));
                    rod(d,i%2==0?petal:GOLD,.459,0,-8,1.924,0,-5.875,3.18);
                    rod(d,i%2==0?petal:GOLD,.46,0,-5.875,3.18,0,-3,2.986);
                    if(detail>0)d.box(0,-5.8,3.113,1.227,1.238,.42,trim);
                    d.pop();
                }
                turn(d,7,GOLD,-9,.37,-8,2.338,-7.43,2.399);
                d.box(0,-10,0,.521,3.028,.521,petal);
                d.pop();
            }
            case TAPER -> {
                d.push(lo.x,lo.y,lo.z);
                turn(d,8,ink,-1.631,1.73,-.421,3.007,2,3.031);
                turn(d,8,GOLD,1.3,3.12,2.1,3.123,2.29,2.57);
                turn(d,8,petal,2.14,.2,2.117,2.671);
                d.pop();
                d.push(hi.x,hi.y,hi.z);
                rod(d,petal,1.209,0,-4.311,0,0,1.85,0);
                d.box(0,-4.441,0,.322,1.782,.323,CANDLE);
                d.pop();
            }
            case NECTAR -> {
                for(int k:SIDE){
                    var pos=hand(k);
                    d.push(pos.x,pos.y,pos.z).lean(-k*.27+v*.233).tip(-.244).scale(5.215);
                    CanalFlower.stalk(d,t,.76,0);
                    d.push(0,.76,0).tip(-.887);
                    CanalFlower.head(d,street,k==s,t,0);
                    d.pop();d.pop();
                }
            }
            case LEDGER -> {
                d.push(lo.x,lo.y,lo.z).tip(1.111);
                open(d,ink,detail);d.pop();
                rod(d,GOLD,.549,hi.x,hi.y,hi.z,lo.x,lo.y+.816,lo.z);
                d.push(hi.x,hi.y,hi.z).lean(-s*.37);
                oval(d,trim,0,2.62,0,.861,3.8,.412,5);
                d.pop();
            }
            case CUTTER,PATCH -> {
                d.push(lo.x,lo.y,lo.z).lean(.15);
                d.box(0,0,0,4.21,5.07,.686,ink);
                d.box(0,0,-.28,3.99,4.44,.67,f.gesture()==CUTTER?petal:GOLD);
                d.pop();
                d.push(hi.x,hi.y,hi.z).lean(-s*.479+v*.367);
                d.box(0,.12,0,.642,6.93,.699,0x773a2f);
                if(f.gesture()==PATCH){
                    d.box(0,3,0,4.391,1.942,2.17,ink);
                    d.box(0,3,0,1.216,2.039,2.29,GOLD);
                }else{
                    d.box(0,3,0,1.233,3.234,1.247,GOLD);
                    d.box(0,-4,0,.958,1.734,1.087,0xb2e4ed);
                }
                d.pop();
            }
            case HOST -> {
                d.push(lo.x,lo.y,lo.z).lean(.215*s);
                d.box(0,0,0,4.17,6.015,.93,ink);
                d.box(0,0,-.514,3.724,5.54,.219,petal);
                d.box(0,0,-.742,4.1,.682,.313,GOLD);
                d.pop();
            }
        }
        // A matching collar fastens the liveries of one street.
        d.push(0,21.18+lift,-2.386).tip(-.087*bow);
        d.box(0,0,0,6.832,1.17,1.144,ink);
        d.box(0,-.151,-.636,2.465,1.657,.822,GOLD);
        d.box(0,-.146,-1.117,1.607,1.23,.618,petal);
        d.pop();
        d.pop();
    }
    private static void open(FairPaint d,int c,int detail){
        d.box(0,0,0,.91,6.824,1.144,GOLD);
        for(int s:SIDE){
            d.push(0,0,0).yaw(-s*.41);
            d.box(s*2.732,0,0,5.54,6.876,.684,c);
            d.box(s*2.651,0,.548,4.892,6.294,.815,0xffebbd);
            d.box(s*2.647,0,-.498,3.74,4.895,.267,GOLD);
            d.box(s*2.626,0,-.681,3.226,4.088,.286,c);
            if(detail>0){
                for(int i=-2;i<=2;i++)
                    d.box(s*2.53,i,.994,i<1?3.931:2.877,.198,.237,i==2?0xc93e52:DARK);
                d.push(s*2.63,0,-.862).lean(.751);
                d.box(0,0,0,1.584,1.584,.343,GOLD);
                d.pop();
            }
            d.pop();
        }
    }
}
