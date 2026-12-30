package dev.wildercord.client.auraworld;

import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.AuraFighter;
import dev.wildercord.aura.world.MasterAnimationRules;
import dev.wildercord.aura.world.MasterTechniques;
import dev.wildercord.aura.world.SwordMaster;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.client.fx.AuraBlade;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

/**
 * Captures a complete immutable master frame from the synced server clock, including recovery. Where the Sword Master rig
 * is loaded (see {@link MasterMotion#enabled()}), the master is drawn from it instead: its skin, the glow of its eyes and
 * emblem, the aura along its blade and the afterimage of a vanish, all from {@link MasterMotion}'s pose. The pre-fight salute runs on the same
 * joints. Sitting and kneeling keep the native fallback.
 */
public final class MasterRenderer extends AuraFighterRenderer<SwordMaster, MasterModel> {
	/** The schools with their own master dress; anything else keeps the duelist's skin. */
	private static final java.util.Set<String> MASTER_SKINS = java.util.Set.of("ember", "gale", "stone",
		"rime", "thunder", "verdant", "hollow", // ---- masters-a pack
		"starlit", "hourglass", "crimson", // ---- masters-b pack
		"tide", "iron", "dune", // ---- methods-a pack
		"echo", "dawn", "venom"); // ---- methods-b pack

	private static final java.util.Map<String, Identifier> SKINS = new java.util.concurrent.ConcurrentHashMap<>();
	private static final java.util.Map<String, Identifier> RIG_SKINS = new java.util.concurrent.ConcurrentHashMap<>();
	private static final Identifier RIG_GLOW = Wildercord.id("textures/entity/master_rig/glow.png");
	private static final Identifier RIG_BLADE = Wildercord.id("textures/entity/master_rig/blade_glow.png");

	private final MasterAttire attire;

	public MasterRenderer(EntityRendererProvider.Context context) {
		super(context, new MasterModel(context.bakeLayer(AuraWorldClient.DUELIST)),
			state -> SKINS.computeIfAbsent(state.method, method -> Wildercord.id((MASTER_SKINS.contains(method) ? "textures/entity/master/" : "textures/entity/duelist/") + method + ".png")),
			Wildercord.id("textures/entity/duelist/glow.png"),
			state -> AuraFighterRenderer.tint((.7F + .3F * state.windup) * AuraFighterRenderer.alive(state), state.color), 1);
		attire = new MasterAttire(this,MASTER_SKINS);
		addLayer(attire);
	}

	@Override
	public void extractRenderState(SwordMaster master, AuraFighterRenderState state, float partial) {
		super.extractRenderState(master, state, partial);
		SwordIntent.extract(master,state,partial);
		state.setData(MasterModel.FRAME, null);
		dev.wildercord.client.combat.ArticulatedCombat.extractMaster(master, state, partial);
		// This rig owns the entire swipe, including cancellation. A vanilla swing may not survive
		// the server clearing an attack during its active tick.
		dev.wildercord.client.compat.RenderCompat.clearSwingForCustomRig(state);
		if (!state.isUpsideDown) MasterMotion.extract(master, state, partial);
		else state.setData(MasterMotion.RIG, null);
		if (!master.isAlive() || master.isRemoved() || state.deathTime > 0 || state.isUpsideDown) return;
		var pose = master.state(AuraFighter.STAGGER) ? MasterAnimationRules.NONE
			: master.attackAnimation() == MasterAnimationRules.TECHNIQUE ? MasterTechniques.sample(master.technique(), master.attackElapsed(partial))
			: MasterAnimationRules.sample(master.attackAnimation(), master.attackElapsed(partial), master.attackTellTicks(),
				master.attackActiveTicks(), master.attackRecoveryTicks());
		if (pose.weight() > 0 && master.attackAnimation() == MasterAnimationRules.CRESCENT) {
			pose = MasterAnimationRules.aimed(pose, master.attackAnimation(), master.attackAimPitch());
			state.xRot = net.minecraft.util.Mth.lerp(pose.weight(), state.xRot, master.attackAimPitch());
		}
		if (pose.weight() <= 0) pose = MasterAnimationRules.defence(state.guard, state.dash, state.stagger);
		if (pose.weight() > 0) {
			state.setData(MasterModel.FRAME, new MasterModel.Frame(pose, master.getMainArm() == HumanoidArm.LEFT,
				master.level().getGameTime() - (long) Math.floor(master.attackElapsed(partial)), master.attackAnimation()));
		}
	}

	@Override
	protected @Nullable RenderType getRenderType(AuraFighterRenderState state, boolean visible, boolean translucent, boolean glowing) {
		return state.getData(MasterMotion.RIG) != null ? null : super.getRenderType(state, visible, translucent, glowing);
	}

	@Override
	protected boolean shouldRenderLayers(AuraFighterRenderState state) {
		return state.getData(MasterMotion.RIG) == null && super.shouldRenderLayers(state);
	}

	@Override
	public void submit(AuraFighterRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		super.submit(state, poseStack, collector, camera);
		MasterMotion.Frame frame = state.getData(MasterMotion.RIG);
		MasterRig rig = MasterRig.get();
		if (rig == null || state.isInvisible) return;
		int overlay = LivingEntityRenderer.getOverlayCoords(state, getWhiteOverlayProgress(state));
		int light = state.lightCoords;
		boolean[] blade = blade(rig);
		var forged = MasterBlade.ARSENAL.get(state.method);
		MasterRig.Filter armour = bone -> forged == null || !blade[bone];
		boolean dressed = MASTER_SKINS.contains(state.method);
		boolean helmet = MasterAttire.closedHelm(state.method);
		var suit=dressed && forged!=null ? MasterDress.of(rig,state.method) : null;
		var intent=state.getData(SwordIntent.KEY);
		if(intent!=null && forged!=null) intent.draw(state,poseStack,collector,forged,rig,armour,
			Wildercord.id("textures/entity/master_rig/"+state.method+".png"),dressed,helmet,camera.pos,attire,suit);
		if(frame==null) return;
		float mirror = frame.left() ? 1 : -1;

		poseStack.pushPose();
		if(intent!=null) intent.plantBody(poseStack,state);
		poseStack.scale(state.scale, state.scale, state.scale);
		setupRotations(state, poseStack, state.bodyRot, state.scale);
		poseStack.scale(mirror / 16, 1 / 16F, 1 / 16F);
		Matrix4f[] placed = rig.matrices(frame.pose());
		if (forged != null && state.drawn > 0.5F) placed[rig.sword] = forged.contact(placed[rig.sword]);
		boolean distant=camera.pos.distanceToSqr(state.x,state.y,state.z)>24*24;
		boolean blink=!distant && MasterDress.closing(state.method,state.ageInTicks,state.windup);
		float[][] resting=suit==null ? null : distant ? suit.distant : blink ? suit.blink : suit.figure;
        float[][] clothes=suit==null ? null : suit.dress(placed,resting,frame.visit(),frame.draw());
		float[][] jewels=suit==null ? null : blink ? suit.dim : suit.jewels;
		Identifier skin = suit!=null ? suit.skin : RIG_SKINS.computeIfAbsent(state.method, method -> Wildercord.id("textures/entity/master_rig/" + (MASTER_SKINS.contains(method) ? method : "base") + ".png"));
		boolean whole = frame.alpha() >= 0.999F;
		int body = (Math.round(frame.alpha() * 255) << 24) | 0xFFFFFF;
		collector.order(0).submitCustomGeometry(poseStack, whole ? RenderTypes.entityCutout(skin) : RenderTypes.entityTranslucent(skin),
			(pose, buffer) -> rig.emit(placed, armour, mirror < 0, pose, buffer, body, overlay, light, dressed, helmet, clothes));
		if (forged != null) forged.submit(poseStack,collector,placed[rig.sword],0,body,light,overlay);
		if(suit==null) attire.combat(state.method,rig,placed,poseStack,collector,light,overlay,body,0);
		float glow = (.7F + .3F * state.windup) * AuraFighterRenderer.alive(state) * frame.alpha();
		int eyes = AuraFighterRenderer.tint(glow, suit==null ? state.color : 0xFFFFFF);
		if ((eyes >>> 24) >= 4) collector.order(1).submitCustomGeometry(poseStack, RenderTypes.eyes(suit==null ? RIG_GLOW : suit.light),
			(pose, buffer) -> rig.emit(placed, bone -> !blade[bone], mirror < 0, pose, buffer, eyes, overlay, light, dressed, helmet, jewels));
		AuraBlade.Glow aura = state.getData(AuraBlade.GLOW);
		if (aura != null && state.drawn > 0.5F && (frame.draw()==null || frame.draw().phase()>.55F)) {
			int edge = AuraFighterRenderer.tint(Math.min(1, aura.strength()) * frame.alpha(), aura.color());
			if (forged != null) forged.submit(poseStack,collector,placed[rig.sword],1,edge,light,overlay);
			else if ((edge >>> 24) >= 4) collector.order(1).submitCustomGeometry(poseStack, RenderTypes.eyes(RIG_BLADE),
				(pose, buffer) -> rig.emit(placed, bone -> blade[bone], mirror < 0, pose, buffer, edge, overlay, light));
		}
		if (forged != null && frame.trace() != null && state.drawn > .5F)
			MasterFlourish.submit(state,poseStack,collector,placed[rig.sword],forged,frame.trace(),frame.alpha());
		poseStack.popPose();

		MasterMotion.Ghost ghost = frame.ghost();
		if (ghost != null && ghost.alpha() > 0.02F) {
			// The afterimage stays where the master stood, facing the way it faced, in its aura's colour.
			poseStack.pushPose();
			poseStack.translate(ghost.x() - state.x, ghost.y() - state.y, ghost.z() - state.z);
			poseStack.scale(state.scale, state.scale, state.scale);
			setupRotations(state, poseStack, ghost.bodyRot(), state.scale);
			poseStack.scale(mirror / 16, 1 / 16F, 1 / 16F);
			Matrix4f[] image = rig.matrices(ghost.pose());
			if (forged != null && state.drawn > 0.5F) image[rig.sword] = forged.contact(image[rig.sword]);
			float[][] ghostClothes=suit==null ? null : suit.dress(image,resting);
            int tint = AuraFighterRenderer.tint(ghost.alpha(), state.color);
			collector.order(2).submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(skin),
				(pose, buffer) -> rig.emit(image, armour, mirror < 0, pose, buffer, tint, overlay, light, dressed, helmet, ghostClothes));
			if (forged != null) forged.submit(poseStack,collector,image[rig.sword],2,tint,light,overlay);
			if(suit==null) attire.combat(state.method,rig,image,poseStack,collector,light,overlay,tint,2);
			poseStack.popPose();
		}
	}

	private static boolean @Nullable [] bladeBones;

	/** The sword bone and everything under it: what the blade's aura runs along. */
	private static boolean[] blade(MasterRig rig) {
		if (bladeBones == null || bladeBones.length != rig.bones.length) {
			boolean[] out = new boolean[rig.bones.length];
			for (int i = 0; i < out.length; i++) out[i] = i == rig.sword || rig.bones[i].parent() >= 0 && out[rig.bones[i].parent()];
			bladeBones = out;
		}
		return bladeBones;
	}
}
