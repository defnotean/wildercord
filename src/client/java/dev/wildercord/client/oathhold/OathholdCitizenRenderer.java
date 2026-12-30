package dev.wildercord.client.oathhold;

import dev.wildercord.Wildercord;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.world.sites.oathhold.BenchWork;
import dev.wildercord.world.sites.oathhold.ProofPulse;
import dev.wildercord.world.sites.oathhold.BenchVoices;
import dev.wildercord.world.sites.oathhold.AuctionVoice;
import dev.wildercord.world.sites.oathhold.LastBasket;
import dev.wildercord.world.sites.oathhold.RoadSalute;
import dev.wildercord.world.sites.oathhold.SunVoice;
import dev.wildercord.world.sites.oathhold.SecondHelping;
import dev.wildercord.world.sites.oathhold.RunnersCall;
import dev.wildercord.world.sites.oathhold.LaneTrip;
import dev.wildercord.world.sites.oathhold.WindowTalk;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

/** Renders {@link OathholdCitizen} across all 16 medieval capital archetypes. */
public class OathholdCitizenRenderer
		extends MobRenderer<OathholdCitizen, OathholdCitizenRenderState, OathholdCitizenModel> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(Wildercord.id("oathhold_citizen"), "main");

	private static final Identifier[] TEXTURES;

	static {
		OathholdCitizenRules.Archetype[] all = OathholdCitizenRules.Archetype.values();
		TEXTURES = new Identifier[all.length];
		for (int i = 0; i < all.length; i++) {
			TEXTURES[i] = Wildercord.id("textures/entity/oathhold_citizen_" + all[i].id + ".png");
		}
	}

	public OathholdCitizenRenderer(EntityRendererProvider.Context context) {
		super(context, new OathholdCitizenModel(context.bakeLayer(LAYER)), 0.45F);
	}

	@Override
	public OathholdCitizenRenderState createRenderState() {
		return new OathholdCitizenRenderState();
	}

	@Override
	public Identifier getTextureLocation(OathholdCitizenRenderState state) {
		return TEXTURES[Math.floorMod(state.archetype, TEXTURES.length)];
	}

	@Override
	public void extractRenderState(OathholdCitizen entity, OathholdCitizenRenderState state, float partial) {
		super.extractRenderState(entity, state, partial);
		state.archetype = entity.archetype().ordinal();
		state.skinTone = entity.skinTone();
		state.waveTick = entity.waveTick();
        remark(entity,state,partial);
        // An aimed-at mob gets a name on the same line as street speech.
        // Keep its name available between lines.
        if(hasRemark(state))state.nameTag=null;
    }

    public static boolean hasRemark(OathholdCitizenRenderState state){
        var line=state.getData(REMARK);
        return line!=null && line.opacity()>=.09F;
    }

    private static boolean occupied(OathholdCitizen person,double now){
        return StreetVoices.current(person.getId())!=null ||
            person.guildHand()!=null && ProofPulse.engaged(person.chorusTime(),now);
    }

    private void remark(OathholdCitizen entity,OathholdCitizenRenderState state,float partial){

        if(entity.outing()!=0 || entity.isSleeping() || state.isInvisible || state.distanceToCameraSq>121 || Minecraft.getInstance().gui.hud.isHidden())return;
        double now=entity.level().getGameTime()+(double)partial;
        if(occupied(entity,now))return;
        var customer=entity.atSill();
        if(customer!=null){
            double t=entity.level().getGameTime()+(double)partial;
            float w=(float)customer.call(t);
            if(w<=.06 || !inEarshot(entity) || !customer.together(entity,t))return;
            float alpha=w*Math.clamp((9-(float)Math.sqrt(state.distanceToCameraSq))*.526F,0,1);
            state.setData(REMARK,new Voice(Component.literal(dev.wildercord.world.sites.oathhold.OverTheSill.call(customer,t)),
                (customer.buyer()?2.41F:2.344F)+(1-w)*.087F,alpha));
            return;
        }
        var workshop=entity.atBench();
        if(workshop!=null){
            double t=entity.level().getGameTime()+(double)partial;
            float w=(float)workshop.call(t);
            if(w<=.06 || !inEarshot(entity) || !workshop.together(entity,t))return;
            float alpha=w*Math.clamp((10-(float)Math.sqrt(state.distanceToCameraSq))*.526F,0,1);
            state.setData(REMARK,new Voice(Component.literal(dev.wildercord.world.sites.oathhold.WorkbenchTalk.call(workshop,t)),
                2.45F+(1-w)*.112F,alpha));
            return;
        }
        var actorInPlay=entity.underCarp();
        if(actorInPlay!=null){
            double t=entity.level().getGameTime()+(double)partial;
            float w=(float)actorInPlay.call(t);
            if(w<=.06 || !entity.lighting() || !inEarshot(entity))return;
            if(entity.level().getEntitiesOfClass(OathholdCitizen.class,entity.getBoundingBox().inflate(8),
                e->e.underCarp()!=null && e.underCarp().id()==actorInPlay.mate() && e.lighting() && e.isAlive() &&
                !e.isInvisible() && e.hasLineOfSight(entity)).isEmpty())return;
            float alpha=w*Math.clamp((10-(float)Math.sqrt(state.distanceToCameraSq))*.526F,0,1);
            state.setData(REMARK,new Voice(Component.literal(dev.wildercord.world.sites.oathhold.WillowVoices.call(actorInPlay,t)),
                2.57F+(1-w)*.112F,alpha));
            return;
        }
        var serverAtLunch=entity.atSteamer();
        if(serverAtLunch!=null){
            double t=entity.level().getGameTime()+(double)partial;
            float w=(float)serverAtLunch.call(t);
            if(w<=.06 || !entity.lighting() || !inEarshot(entity))return;
            if(entity.level().getEntitiesOfClass(OathholdCitizen.class,entity.getBoundingBox().inflate(8),
                e->e.atSteamer()!=null && e.atSteamer().id()==serverAtLunch.mate() && e.lighting() && e.isAlive() &&
                !e.isInvisible() && e.hasLineOfSight(entity)).isEmpty())return;
            float alpha=w*Math.clamp((10-(float)Math.sqrt(state.distanceToCameraSq))*.526F,0,1);
            state.setData(REMARK,new Voice(Component.literal(dev.wildercord.world.sites.oathhold.LunchVoices.call(serverAtLunch,t)),
                2.57F+(1-w)*.112F,alpha));
            return;
        }
        var bookseller=entity.atFairDesk();
        if(bookseller!=null){
            double t=entity.level().getGameTime()+(double)partial;
            float w=(float)bookseller.call(t);
            if(w<=.06 || !entity.lighting() || !inEarshot(entity))return;
            if(entity.level().getEntitiesOfClass(OathholdCitizen.class,entity.getBoundingBox().inflate(8),
                e->e.atFairDesk()!=null && e.atFairDesk().id()==bookseller.mate() && e.lighting() && e.isAlive() &&
                !e.isInvisible() && e.hasLineOfSight(entity)).isEmpty())return;
            float alpha=w*Math.clamp((10-(float)Math.sqrt(state.distanceToCameraSq))*.526F,0,1);
            state.setData(REMARK,new Voice(Component.literal(dev.wildercord.world.sites.oathhold.LeafVoices.call(bookseller,t)),
                2.57F+(1-w)*.112F,alpha));
            return;
        }
        var guest=entity.atExhibit();
        if(guest!=null){
            double t=entity.level().getGameTime()+(double)partial;
            float w=(float)guest.call(t);
            if(w<=.06 || !entity.lighting() || !inEarshot(entity))return;
            if(entity.level().getEntitiesOfClass(OathholdCitizen.class,entity.getBoundingBox().inflate(8),
                e->e.atExhibit()!=null && e.atExhibit().id()==guest.mate() && e.lighting() && e.isAlive() &&
                !e.isInvisible() && e.hasLineOfSight(entity)).isEmpty())return;
            float alpha=w*Math.clamp((10-(float)Math.sqrt(state.distanceToCameraSq))*.526F,0,1);
            state.setData(REMARK,new Voice(Component.literal(dev.wildercord.world.sites.oathhold.LuggageVoice.call(guest,t)),
                2.57F+(1-w)*.112F,alpha));
            return;
        }
        var trainer=entity.firstBell();
        if(trainer!=null){
            double t=entity.level().getGameTime()+(double)partial;
            float w=(float)trainer.call(t);
            if(w<=.06 || !entity.lighting() || !inEarshot(entity))return;
            float alpha=w*Math.clamp((10-(float)Math.sqrt(state.distanceToCameraSq))*.526F,0,1);
            state.setData(REMARK,new Voice(Component.literal(dev.wildercord.world.sites.oathhold.RunnerVoice.call(trainer,t)),
                2.57F+(1-w)*.112F,alpha));
            return;
        }
        var curio=entity.curio();
        if(curio!=null){
            double t=entity.level().getGameTime()+(double)partial;
            float w=(float)curio.call(t);
            if(w<=.06 || !inEarshot(entity))return;
            if(entity.level().getEntitiesOfClass(OathholdCitizen.class,entity.getBoundingBox().inflate(5),
                e->e.curio()!=null && e.curio().id()==curio.mate() && e.lighting() && e.isAlive() &&
                !e.isInvisible() && e.hasLineOfSight(entity)).isEmpty())return;
            float alpha=w*Math.clamp((10-(float)Math.sqrt(state.distanceToCameraSq))*.526F,0,1);
            state.setData(REMARK,new Voice(Component.literal(dev.wildercord.world.sites.oathhold.CurioVoice.call(curio)),
                2.57F+(1-w)*.112F,alpha));
            return;
        }
        var fieldHand=entity.fieldHand();
        if(fieldHand!=null){
            double t=entity.level().getGameTime()+(double)partial;
            float w=(float)fieldHand.call(t);
            if(w<=.06 || !entity.lighting() || !inEarshot(entity))return;
            int reply=fieldHand.partner();
            if(reply<0)return;
            if(entity.level().getEntitiesOfClass(OathholdCitizen.class,entity.getBoundingBox().inflate(5),
                e->e.fieldHand()!=null && e.fieldHand().id()==reply && e.lighting() && e.isAlive() &&
                !e.isInvisible() && e.hasLineOfSight(entity)).isEmpty())return;
            float alpha=w*Math.clamp((10-(float)Math.sqrt(state.distanceToCameraSq))*.526F,0,1);
            state.setData(REMARK,new Voice(Component.literal(dev.wildercord.world.sites.oathhold.Understory.call(fieldHand)),
                2.42F+(1-w)*.137F,alpha));
            return;
        }
        var tilt=entity.tilt();
        if(tilt!=null){
            double t=entity.level().getGameTime()+(double)partial;
            float w=(float)tilt.call(t);
            if(w<=.06 || !entity.lighting() || !inEarshot(entity))return;
            int reply=tilt.id()+((tilt.id()-1)%4<2?2:-2);
            if(entity.level().getEntitiesOfClass(OathholdCitizen.class,entity.getBoundingBox().inflate(5),
                e->e.tilt()!=null && e.tilt().id()==reply && e.lighting() && e.isAlive() &&
                !e.isInvisible() && e.hasLineOfSight(entity)).isEmpty())return;
            float alpha=w*Math.clamp((10-(float)Math.sqrt(state.distanceToCameraSq))*.526F,0,1);
            state.setData(REMARK,new Voice(Component.literal(dev.wildercord.world.sites.oathhold.TiltVoice.call(tilt)),
                2.42F+(1-w)*.137F,alpha));
            return;
        }
        var pond=entity.pond();
        if(pond!=null){
            double t=entity.level().getGameTime()+(double)partial;
            float w=(float)pond.call(t);
            if(w<=.06 || !entity.lighting() || !inEarshot(entity))return;
            int reply=pond.id()+switch(pond.job()){
                case COOK,SONG,ANGLER,BIRD->4;
                default->-4;
            };
            if(entity.level().getEntitiesOfClass(OathholdCitizen.class,entity.getBoundingBox().inflate(5),
                e->e.pond()!=null && e.pond().id()==reply && e.lighting() && e.isAlive() &&
                !e.isInvisible() && e.hasLineOfSight(entity)).isEmpty())return;
            float alpha=w*Math.clamp((10-(float)Math.sqrt(state.distanceToCameraSq))*.526F,0,1);
            state.setData(REMARK,new Voice(Component.literal(dev.wildercord.world.sites.oathhold.FishmongerVoice.call(pond)),
                2.478F+(1-w)*.123F,alpha));
            return;
        }
        var glass=entity.glass();
        if(glass!=null){
            double t=entity.level().getGameTime()+(double)partial;
            float w=(float)glass.call(t);
            if(w<=.06 || !entity.lighting() || !inEarshot(entity))return;
            if(glass.bay()<6 && entity.level().getEntitiesOfClass(OathholdCitizen.class,entity.getBoundingBox().inflate(2.5),
                e->e.glass()!=null && e.glass().id()==glass.id()+((glass.bay()&1)==0?1:-1) && e.lighting() && e.isAlive() &&
                !e.isInvisible() && e.hasLineOfSight(entity)).isEmpty())return;
            float alpha=w*Math.clamp((10-(float)Math.sqrt(state.distanceToCameraSq))*.526F,0,1);
            state.setData(REMARK,new Voice(Component.literal(dev.wildercord.world.sites.oathhold.CutterVoice.call(glass)),
                2.502F+(1-w)*.105F,alpha));
            return;
        }
        var rig=entity.rig();
        if(rig!=null){
            double t=entity.level().getGameTime()+(double)partial;
            float w=(float)rig.call(t);
            if(w<=.06 || !entity.lighting() || !inEarshot(entity))return;
            float alpha=w*Math.clamp((10-(float)Math.sqrt(state.distanceToCameraSq))*.526F,0,1);
            state.setData(REMARK,new Voice(Component.literal(dev.wildercord.world.sites.oathhold.RiggerVoice.call(rig)),
                2.524F+(1-w)*.085F,alpha));
            return;
        }
        var yard=entity.yard();
        if(yard!=null){
            double t=entity.level().getGameTime()+(double)partial;
            float w=(float)yard.call(t);
            if(w<=.06 || !inEarshot(entity))return;
            var partner=yard.maker()?yard.runner():yard.partner();
            var box=entity.getBoundingBox().inflate(2.89,1,2.89);
            if(entity.level().getEntitiesOfClass(OathholdCitizen.class,box,
                    c->c.yard()==partner && c.lighting() && c.isAlive() && !c.isInvisible() &&
                       c.distanceToSqr(entity)<8 && c.hasLineOfSight(entity)).isEmpty())return;
            float alpha=w*Math.clamp((10-(float)Math.sqrt(state.distanceToCameraSq))*.526F,0,1);
            state.setData(REMARK,new Voice(Component.literal(dev.wildercord.world.sites.oathhold.YardVoice.call(yard)),
                2.584F+(1-w)*.11F,alpha));
            return;
        }
        var puppets=entity.puppets();
        if(puppets!=null){
            double t=entity.level().getGameTime()+(double)partial;
            float w=(float)puppets.call(t);
            if(w<=.06 || !inEarshot(entity))return;
            var box=entity.getBoundingBox().inflate(7.45,1,7.45);
            if(entity.level().getEntitiesOfClass(OathholdCitizen.class,box,
                    c->c!=entity && c.puppets()!=null && c.puppets().street()==puppets.street() && c.lighting() &&
                    c.isAlive() && !c.isInvisible() && c.distanceToSqr(entity)<55 && c.hasLineOfSight(entity)).isEmpty())return;
            float alpha=w*Math.clamp((10-(float)Math.sqrt(state.distanceToCameraSq))*.526F,0,1);
            float y=2.486F;
            state.setData(REMARK,new Voice(Component.literal(dev.wildercord.world.sites.oathhold.PennyVoice.call(puppets)),
                y+(1-w)*.11F,alpha));
            return;
        }
        var artisan=entity.artisan();
        if(artisan!=null){
            double t=entity.level().getGameTime()+(double)partial;
            float w=(float)artisan.call(t);
            if(w<=.06 || !inEarshot(entity))return;
            var box=entity.getBoundingBox().inflate(7.45,1,7.45);
            if(entity.level().getEntitiesOfClass(OathholdCitizen.class,box,
                    c->c!=entity && c.artisan()!=null && c.artisan().red()==artisan.red() && c.lighting() &&
                    c.isAlive() && !c.isInvisible() && c.distanceToSqr(entity)<55 && c.hasLineOfSight(entity)).isEmpty())return;
            float alpha=w*Math.clamp((10-(float)Math.sqrt(state.distanceToCameraSq))*.526F,0,1);
            float y=2.486F;
            state.setData(REMARK,new Voice(Component.literal(dev.wildercord.world.sites.oathhold.CraneVoice.call(artisan)),
                y+(1-w)*.11F,alpha));
            return;
        }
        var troupe=entity.performer();
        if(troupe!=null){
            double t=entity.level().getGameTime()+(double)partial;
            float w=(float)troupe.call(t);
            if(w<=.06 || !inEarshot(entity))return;
            var box=entity.getBoundingBox().inflate(7.45,1,7.45);
            if(entity.level().getEntitiesOfClass(OathholdCitizen.class,box,
                    c->c!=entity && c.performer()!=null && c.performer().west()==troupe.west() && c.lighting() &&
                    c.isAlive() && !c.isInvisible() && c.distanceToSqr(entity)<55 && c.hasLineOfSight(entity)).isEmpty())return;
            float alpha=w*Math.clamp((10-(float)Math.sqrt(state.distanceToCameraSq))*.526F,0,1);
            float y=troupe.inside()?(float)(3.14+dev.wildercord.world.sites.oathhold.SunTroupe.jump(t)):2.486F;
            state.setData(REMARK,new Voice(Component.literal(dev.wildercord.world.sites.oathhold.FeatherVoice.call(troupe)),
                y+(1-w)*.11F,alpha));
            return;
        }
        var rider=entity.rider();
        if(rider!=null){
            double t=entity.level().getGameTime()+(double)partial;
            float w=(float)rider.call(t);
            if(w<=.06 || !inEarshot(entity))return;
            var bounds=entity.getBoundingBox().inflate(5.9,1,5.9);
            if(entity.level().getEntitiesOfClass(OathholdCitizen.class,bounds,
                    c->c!=entity && c.rider()!=null && c.rider().team()==rider.team() && c.lighting() &&
                    c.isAlive() && !c.isInvisible() && c.distanceToSqr(entity)<34 && c.hasLineOfSight(entity)).isEmpty())return;
            float alpha=w*Math.clamp((10-(float)Math.sqrt(state.distanceToCameraSq))*.526F,0,1);
            state.setData(REMARK,new Voice(Component.literal(dev.wildercord.world.sites.oathhold.OutriderVoice.call(rider)),
                2.474F+(1-w)*.116F,alpha));
            return;
        }
        var foundry=entity.founder();
        if(foundry!=null){
            double t=entity.level().getGameTime()+(double)partial;
            float w=(float)foundry.call(t);
            if(w<=.06 || !inEarshot(entity))return;
            var partner=foundry.other();
            var bounds=entity.getBoundingBox().inflate(3.4,1,3.4);
            if(entity.level().getEntitiesOfClass(OathholdCitizen.class,bounds,
                    c->c.founder()==partner && c.lighting() && c.isAlive() && !c.isInvisible() &&
                    entity.distanceToSqr(c)<=3.42*3.42 && Math.abs(c.getY()-entity.getY())<.6).isEmpty())return;
            float alpha=w*Math.clamp((10-(float)Math.sqrt(state.distanceToCameraSq))*.528F,0,1);
            String line=dev.wildercord.world.sites.oathhold.FounderVoice.call(foundry,t);
            boolean vault=foundry.job().under();
            state.setData(REMARK,new Voice(Component.literal(line),
                (vault?2.142F:2.536F)+(1-w)*(vault?.038F:.151F),alpha,vault));
            return;
        }
        var tower=entity.watch();
        if(tower!=null){
            if(dev.wildercord.world.sites.oathhold.BridgeTurn.active(entity))return;
            float w=(float)tower.call(entity.level().getGameTime()+(double)partial);
            if(w<=.06 || !inEarshot(entity))return;
            float alpha=w*Math.clamp((9-(float)Math.sqrt(state.distanceToCameraSq))*.502F,0,1);
            if(alpha>.06){
                String line=dev.wildercord.world.sites.oathhold.WatchVoice.call(tower);
                state.setData(REMARK,new Voice(Component.literal(line),2.502F+(1-w)*.134F,alpha));
            }
            return;
        }
        var relay=entity.relay();
        if(relay!=null){
            var mc=Minecraft.getInstance();
            if(mc.gui.screen()!=null || !entity.lighting())return;
            float w=(float)relay.call(entity.level().getGameTime()+(double)partial);
            float alpha=w*Math.clamp((11-(float)Math.sqrt(state.distanceToCameraSq))*.55F,0,1);
            if(alpha>.06){
                String line=dev.wildercord.world.sites.oathhold.RelayVoice.call(relay,
                    dev.wildercord.world.sites.oathhold.FirstPost.read(mc.player));
                state.setData(REMARK,new Voice(Component.literal(line),2.696F+(1-w)*.211F,alpha));
            }
            return;
        }
        var bearer=entity.standard();
        if(bearer!=null){
            var mc=Minecraft.getInstance();
            if(mc.gui.screen()!=null || !entity.lighting())return;
            double t=entity.level().getGameTime()+(double)partial;
            long stamp=entity.chorusTime();
            double age=RoadSalute.age(stamp,t);
            if(age>=0)t=RoadSalute.pose(bearer,age,(stamp&1)!=0);
            float w=(float)bearer.call(t);
            float alpha=w*Math.clamp((11-(float)Math.sqrt(state.distanceToCameraSq))*.58F,0,1);
            if(alpha>.06){
                String line=SunVoice.call(bearer,SecondHelping.read(mc.player));
                state.setData(REMARK,new Voice(Component.literal(line),3.39F+(1-w)*.224F,alpha));
            }
            return;
        }
        var cook=entity.kitchen();
        if(cook!=null){
            var mc=Minecraft.getInstance();
            if(mc.gui.screen()!=null || !entity.lighting())return;
            float w=(float)cook.offer(entity.level().getGameTime()+(double)partial);
            float alpha=w*Math.clamp((9-(float)Math.sqrt(state.distanceToCameraSq))*.577F,0,1);
            if(alpha>.06){
                String line=dev.wildercord.world.sites.oathhold.KitchenVoice.call(cook,
                    dev.wildercord.world.sites.oathhold.SecondHelping.read(mc.player));
                state.setData(REMARK,new Voice(Component.literal(line),2.582F+(1-w)*.146F,alpha));
            }
            return;
        }
        var market=entity.atMarket();
        if(market!=null){
            var mc=Minecraft.getInstance();
            if(mc.gui.screen()!=null || !entity.lighting())return;
            float w=(float)market.call(entity.level().getGameTime()+(double)partial);
            float alpha=w*Math.clamp((9-(float)Math.sqrt(state.distanceToCameraSq))*.577F,0,1);
            if(alpha>.06){
                var line=AuctionVoice.cry(market,LastBasket.read(mc.player));
                state.setData(REMARK,new Voice(Component.literal(line),2.791F+(1-w)*.146F,alpha));
            }
            return;
        }
        var carrier=entity.delivery();
        if(carrier!=null && !entity.offDuty() && entity.lighting() && Minecraft.getInstance().gui.screen()==null){
            double t=entity.level().getGameTime()+(double)partial;
            if(carrier.call(t)){
                double at=carrier.local(t)*carrier.period()%(carrier.period()/2)-carrier.pace();
                float w=(float)Math.clamp(Math.min(at-9,carrier.stop()-8-at)/7,0,1);
                float alpha=w*Math.clamp((10-(float)Math.sqrt(state.distanceToCameraSq))*.48F,0,1);
                state.setData(REMARK,new Voice(Component.literal(RunnersCall.shout(carrier,t)),2.96F+(1-w)*.096F,alpha));
            }
            return;
        }
        if(entity.lighting() && entity.procession() instanceof BenchWork f){
            if(Minecraft.getInstance().gui.screen()!=null)return;
            var words=BenchVoices.line(f,entity.level().getGameTime()+(double)partial);
            if(words==null)return;
            int r=words.radius();
            var near=entity.getBoundingBox().inflate(r,1,r);
            if(entity.level().getEntitiesOfClass(OathholdCitizen.class,near,p->p!=entity && p.lighting()
                    && p.isAlive() && !p.isInvisible() && entity.distanceToSqr(p)<=r*r
                    && BenchVoices.partners(f,p.procession()) && !occupied(p,now)).isEmpty())return;
            float w=words.alpha();
            float alpha=w*Math.clamp((11-(float)Math.sqrt(state.distanceToCameraSq))*.48F,0,1);
            state.setData(REMARK,new Voice(Component.literal(words.words()),2.52F+(1-w)*.109F,alpha));
            return;
        }
        long cue=entity.walkAbout();
        if(LaneTrip.act(cue)!=LaneTrip.Act.CHAT)return;
        int tick=(int)(entity.level().getGameTime()-LaneTrip.begin(cue));
        String line=WindowTalk.words(cue,tick);
        if(line.isBlank())return;
        float phase=(tick%LaneTrip.CHANGE)+partial;
        float w=Math.clamp(Math.min(phase,LaneTrip.CHANGE-phase)/6,0,1);
        float alpha=w*Math.clamp((11-(float)Math.sqrt(state.distanceToCameraSq))*.48F,0,1);
        state.setData(REMARK,new Voice(Component.literal(line),2.52F+(1-w)*.109F,alpha));
    }
    // Glass, stair rails and the edge of a balustrade need not block
    // a conversation. Test the actual sight line once a speaker starts.
    public static boolean inEarshot(OathholdCitizen speaker){
        var mc=Minecraft.getInstance();
        var listener=mc.player;
        if(listener==null || mc.gui.screen()!=null || mc.gui.hud.isHidden() ||
            speaker.isInvisible() || !speaker.lighting() || Math.abs(listener.getEyeY()-speaker.getEyeY())>4 ||
            listener.distanceToSqr(speaker)>121)return false;
        return listener.hasLineOfSight(speaker,net.minecraft.world.level.ClipContext.Block.VISUAL,
            net.minecraft.world.level.ClipContext.Fluid.NONE,speaker.getEyeY());
    }
    private record Voice(Component words,float lift,float opacity,boolean vault){
        Voice(Component words,float lift,float opacity){this(words,lift,opacity,false);}
    }
    private static final RenderStateDataKey<Voice> REMARK=RenderStateDataKey.create(()->"wildercord:neighbours");

    /** Normal depth-tested lettering. No chat log and no names through
     * walls. The pointer is drawn just over the person who has the turn. */
    @Override public void submit(OathholdCitizenRenderState view,PoseStack pose,SubmitNodeCollector out,CameraRenderState camera){
        super.submit(view,pose,out,camera);
        var remark=view.getData(REMARK);
        if(remark==null || remark.opacity()<.09F)return;
        dev.wildercord.client.render.SpokenLine.submit(view,pose,out,camera,remark.words(),remark.lift(),
            remark.opacity(),157,0x221629,remark.vault());
    }

}
