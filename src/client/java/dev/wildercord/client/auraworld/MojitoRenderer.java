package dev.wildercord.client.auraworld;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.MojitoRules;
import dev.wildercord.aura.world.Mojito;
import dev.wildercord.client.compat.CullableMobRenderer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** Mojito (see {@link MojitoModel}), his head nearly three times a player's height, with his eyes, the runes down his blade and the magic at his sides lit whatever the light. */
public final class MojitoRenderer extends CullableMobRenderer<Mojito,MojitoRenderState,MojitoModel> {
	public static final ModelLayerLocation LAYER=new ModelLayerLocation(Wildercord.id("mojito"),"main");
	private static final Identifier SKIN=Wildercord.id("textures/entity/mojito/skin.png");
	private static final Identifier GLOW=Wildercord.id("textures/entity/mojito/glow.png");
	static final float SCALE=2.2F;
	/** How long one move takes to blend into the next, in ticks. */
	private static final float BLEND_TICKS=4;
	public MojitoRenderer(EntityRendererProvider.Context c){super(c,new MojitoModel(c.bakeLayer(LAYER)),2.0F);addLayer(new Eyes(this));addLayer(new Rehearsal(this));}
	@Override public MojitoRenderState createRenderState(){return new MojitoRenderState();}
	@Override public Identifier getTextureLocation(MojitoRenderState s){return SKIN;}
	/** Thrown, his sword can be well off from him, and he should not vanish from view when it is in sight and he isn't, nor it. */
	@Override protected AABB cullingBounds(Mojito e,float partial){
		var box=superCullingBounds(e,partial);
		return e.thrown()?box.minmax(AABB.ofSize(e.swordAt(partial),6,3,6)):box;
	}
	@Override public void extractRenderState(Mojito e,MojitoRenderState s,float partial){
		super.extractRenderState(e,s,partial);s.move=e.move();s.tell=e.tell();s.side=e.side();s.elapsed=e.elapsed(partial);s.rise=MojitoRules.rise(s.move,s.elapsed);
		// Blending out of the move before over a few ticks; out of his sleep or back into it the rise does that itself.
		float now=e.tickCount+partial;
		// A new move, or the same one begun again (each slash), blends out of the last.
		if(e.shownMove!=s.move || s.elapsed<e.shownElapsed-1){
			if(e.shownMove>=0){e.prevMove=e.shownMove;e.prevTell=e.shownTell;e.prevElapsed=e.shownElapsed;e.switchedAt=now;}
			e.shownMove=s.move;
		}
		e.shownTell=s.tell;e.shownElapsed=s.elapsed;
		boolean still=s.move==MojitoRules.DORMANT||s.move==MojitoRules.RISE||s.move==MojitoRules.BED||e.prevMove==MojitoRules.DORMANT||e.prevMove==MojitoRules.RISE||e.prevMove==MojitoRules.BED;
		s.prevMove=e.prevMove;s.prevTell=e.prevTell;s.prevElapsed=e.prevElapsed;s.blend=still?1:Mth.clamp((now-e.switchedAt)/BLEND_TICKS,0,1);
		s.hurt=e.hurtTime>0?Math.max(0,(e.hurtTime-partial)/10F):0;
		// The thrown sword, taken back from the world into the model's own space (turned, scaled and flipped as the model is).
		s.thrown=e.thrown();
		if(s.thrown){
			var w=e.swordAt(partial).subtract(s.x,s.y,s.z);
			double a=Math.toRadians(180-s.bodyRot),c=Math.cos(a),n=Math.sin(a);
			double lx=w.x*c-w.z*n,lz=w.x*n+w.z*c;
			s.swordX=(float)(-lx/SCALE*16);s.swordY=(float)((-w.y/SCALE+1.501)*16);s.swordZ=(float)(lz/SCALE*16);
		}
	}
	/** His legs buckle and he rolls onto his side in his own death, rather than flipping over. */
	@Override protected float getFlipDegrees(){return 0;}
	@Override protected void scale(MojitoRenderState s,PoseStack pose){pose.scale(SCALE,SCALE,SCALE);}

	/** Use the same rig with a separate render state. Never move the
	 * live dog's animation into its future or mark him as having thrown
	 * the sword. The free paw and the blade lead the windup together. */
	private static final class Rehearsal extends RenderLayer<MojitoRenderState,MojitoModel> {
		private final RenderType image=RenderTypes.entityTranslucent(SKIN);
		private final RenderType mint=RenderTypes.eyes(GLOW);

		Rehearsal(RenderLayerParent<MojitoRenderState,MojitoModel> parent){super(parent);}

		@Override public void submit(PoseStack pose,SubmitNodeCollector collector,int light,MojitoRenderState s,float yRot,float xRot){
			if(s.isInvisible || s.deathTime>0 || s.thrown || s.tell<=0 || s.elapsed<=0 || s.elapsed>=s.tell)return;
			float t=s.elapsed/s.tell;
			float forecast=switch(s.move){
				case MojitoRules.SWEEP -> (.12F+.76F*t)*MojitoRules.SWEEP_TICKS;
				case MojitoRules.CHOP -> -1.4F+2.42F*t;
				case MojitoRules.CHASE -> 1.33F+2.13F*t;
				default -> -100;
			};
			if(forecast< -10)return;
			var next=new MojitoRenderState();
			next.move=s.move;
			next.tell=s.tell;
			next.side=s.side;
			next.elapsed=s.tell+forecast;
			next.ageInTicks=s.ageInTicks+next.elapsed-s.elapsed;
			next.rise=MojitoRules.rise(next.move,next.elapsed);
			next.walkAnimationPos=s.walkAnimationPos;
			next.walkAnimationSpeed=s.walkAnimationSpeed;
			float strength=Mth.clamp(Math.min(t*5,(1-t)*5),0,1);
			if(dev.wildercord.client.fx.MagicQuality.reducedFlash)strength*=.68F;
			int rgb=dev.wildercord.client.fx.MagicQuality.safeTelegraphs
				?dev.wildercord.presentation.SafeColourRules.safe(0x80ffd0)&0xffffff:0x80ffd0;
			pose.pushPose();
			if(s.move==MojitoRules.CHASE)dev.wildercord.client.compat.RenderCompat.rotateDegrees(pose,
				com.mojang.math.Axis.YP,s.side*forecast*360*MojitoRules.CHASE_TURNS/MojitoRules.CHASE_TICKS);
			int full=net.minecraft.util.LightCoordsUtil.FULL_BRIGHT;
			dev.wildercord.client.compat.RenderCompat.submitModel(collector.order(2),getParentModel(),next,pose,
				image,full,OverlayTexture.NO_OVERLAY,((int)(86*strength)<<24)|rgb,0);
			dev.wildercord.client.compat.RenderCompat.submitModel(collector.order(3),getParentModel(),next,pose,
				mint,full,OverlayTexture.NO_OVERLAY,((int)(168*strength)<<24)|rgb,0);
			pose.popPose();
		}
	}

	/** His mint light: a faint glimmer on the blade while he sleeps, bright once he is up, fading out as he dies. */
	private static final class Eyes extends RenderLayer<MojitoRenderState,MojitoModel> {
		private final RenderType type=RenderTypes.eyes(GLOW);
		Eyes(RenderLayerParent<MojitoRenderState,MojitoModel> parent){super(parent);}
		@Override public void submit(PoseStack pose,SubmitNodeCollector collector,int light,MojitoRenderState s,float yRot,float xRot){
			if(s.isInvisible)return;
			float alpha=.25F+.1F*Mth.sin(s.ageInTicks*.08F)+.65F*s.rise;
			if(s.deathTime>0)alpha*=Math.max(0,1-s.deathTime/20F);
			int a=Mth.clamp((int)(alpha*255),0,255);if(a<4)return;
			dev.wildercord.client.compat.RenderCompat.submitModel(collector.order(1), getParentModel(), s, pose, type, light, OverlayTexture.NO_OVERLAY, (a<<24)|0xFFFFFF, s.outlineColor);
		}
	}
}
