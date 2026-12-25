package dev.wildercord.client.cartographer;

import dev.wildercord.Wildercord;
import dev.wildercord.client.GuardianPanels;

import static dev.wildercord.client.GuardianPanels.Finish.*;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;

import static dev.wildercord.world.cartographer.CartographerRules.*;

public final class GlassCartographerModel extends EntityModel<GlassCartographerRenderState> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(Wildercord.id("glass_cartographer"), "main");
	private final ModelPart torso, head, ring, wingLeft, wingRight, rightArm, transit, leftArm, plumbWeight, lens;

	public GlassCartographerModel(ModelPart root) {
		super(root);
		torso = root.getChild("torso");
		head = torso.getChild("head");
		ring = head.getChild("ring");
		wingLeft = torso.getChild("wing_left");
		wingRight = torso.getChild("wing_right");
		rightArm = torso.getChild("right_arm");
		transit = rightArm.getChild("transit");
		leftArm = torso.getChild("left_arm");
		plumbWeight = leftArm.getChild("plumb_weight");
		lens = torso.getChild("lens");
	}

	public static LayerDefinition createBodyLayer() {
		var mesh = new MeshDefinition();
		var root = new GuardianPanels(mesh.getRoot());
		var base = root.joint("pedestal_base",0,24,0);
		// Three brass shoes of an old survey tripod converge on a levitating meridian.
		base.rim(STONE,-1.5F,11,3,3,8);
		base.rim(BRASS,-3.5F,10,1,2,8);
		base.rim(IRON,-7,4,2,2,8);
		for (int i=0; i<3; i++) {
			float a = (float)(2*Math.PI*i/3);
			float x = (float)Math.sin(a), z = (float)Math.cos(a);
			base.panel(BODY,x*7,-4.4F,z*7,3,9,3,.84F,a,0);
			base.panel(BRASS,x*11,-3,z*11,5,3,4,0,a,0);
			base.panel(LIGHT,x*11,-5,z*11,2,1,2,0,a,0);
		}
		var torso = root.joint("torso",0,14,0);
		torso.box(IRON,0,-10,0,9,20,7);
		torso.box(BRASS,0,-2,0,12,3,9);
		torso.box(GLASS,0,1,0,6,3,6);
		torso.box(BODY,0,-17,0,13,12,9);
		torso.box(ENAMEL,0,-22,0,18,4,10);
		torso.box(BRASS,0,-24,0,11,2,9);
		for (int s : new int[]{-1,1}) {
			torso.roll(BRASS,s*4,-5,-5,2,11,2,s*-.36F);
			torso.roll(LIGHT,s*3,-5,-6.2F,1,6,1,s*-.36F);
			torso.roll(BODY,s*4,-11,4.5F,5,20,3,-s*.15F);
			torso.roll(BRASS,s*5,-10,6.3F,1,16,1,-s*.15F);
		}
		var head = torso.joint("head",0,-24,0);
		head.box(IRON,0,-5,0,9,9,9);
		head.box(BRASS,0,-9.5F,0,11,2,10);
		head.box(ENAMEL,0,-2.5F,-4.2F,7,3,2);
		head.box(LIGHT,0,-5.6F,-4.8F,8,1.5F,1);
		head.roll(WHITE,0,-5.6F,-5.6F,2,2,1,.7854F);
		for (int s : new int[]{-1,1}) {
			head.roll(BRASS,s*3.3F,-7,-5,6,1.4F,2,-s*.24F);
			head.roll(GLASS,s*5.4F,-4,-1,2,10,7,s*.13F);
			head.roll(BRASS,s*5.8F,-3,-5,1,9,1,s*.13F);
		}
		var ring = head.joint("ring",0,0,0);
		ring.rim(BRASS,-12,7,1,1,12);
		for (int i=0; i<4; i++) {
			float a = i*1.5707964F;
			float x = (float)Math.sin(a)*7,z = (float)Math.cos(a)*7;
			ring.panel(LIGHT,x,-12,z,2,2,2,0,a,.7854F);
			ring.panel(BRASS,x,-14.6F,z,1,4,1,0,a,0);
		}
		// Two fold-out fans of individually framed prism glass. The old wing bones
		// still fold for the plumb strike and spread for the grid.
		for (int s : new int[]{-1,1}) {
			var wing = torso.joint(s>0 ? "wing_left" : "wing_right",s*7,-22,0);
			wing.box(BRASS,s*2,1,3,6,6,5);
			for (int i=0; i<4; i++) {
				float x = s*(5.3F+i*3.2F), y = 4-i*2.55F, angle = s*(.13F+i*.095F);
				int h = 22-2*i;
				wing.roll(GLASS,x,y,4+i,3.5F,h,2,angle);
				wing.roll(BRASS,x,y,2.7F+i,1,h+2,1,angle);
				wing.roll(LIGHT,x+s*(1.6F+i*.38F),y-h*.43F,2+i,1.6F,4,1,angle);
			}
		}
		var arm = torso.joint("right_arm",-10,-21,0);
		arm.box(IRON,-1,6,0,4,16,4);
		arm.box(ENAMEL,-1,1,0,7,6,7);
		arm.box(BRASS,-1,10,-1,6,4,6);
		var transit = arm.joint("transit",-1,10,-2);
		transit.box(BRASS,-2,-3,-4,2,28,2);
		transit.box(IRON,-2,15,-4,2,9,2);
		transit.box(LIGHT,-2,19,-4,1,4,1);
		transit.roll(ENAMEL,-2,-17,-4,7,7,3,.7854F);
		transit.roll(LIGHT,-2,-17,-6,4,4,1,.7854F);
		transit.roll(WHITE,-2,-17,-6.8F,2,2,1,.7854F);
		var left = torso.joint("left_arm",10,-21,0);
		left.box(IRON,1,5,0,4,14,4);
		left.box(ENAMEL,1,1,0,7,6,7);
		left.box(BRASS,1,11,-2,5,4,6);
		var plumb = left.joint("plumb_weight",1,13,-3);
		plumb.box(BRASS,0,2.5F,0,1,6,1);
		plumb.roll(GLASS,0,7,0,5,5,4,.7854F);
		plumb.roll(LIGHT,0,7,-2.5F,2,2,1,.7854F);
		var lens = torso.joint("lens",0,-14,-2);
		lens.box(IRON,0,0,-3.6F,10,10,3);
		lens.wheel(BRASS,0,-5.6F,5.6F,1.5F,12);
		lens.roll(GLASS,0,0,-5.6F,6,6,1,.7854F);
		lens.roll(LIGHT,0,0,-6.4F,2,9,1,.5F);
		lens.roll(WHITE,0,0,-7.3F,2,2,1,.7854F);
		return LayerDefinition.create(mesh, 256, 128);
	}

	@Override public void setupAnim(GlassCartographerRenderState s) {
		super.setupAnim(s);
		float t = s.ageInTicks, amp = s.second ? 1.35F : 1, rad = (float) Math.PI / 180F;
		boolean dying = s.deathTime > 0;
		// Idle: it floats, and each part trails the one above it with its own period.
		torso.y += Mth.sin(t * .06F) * .45F * amp;
		torso.yRot = Mth.sin(t * .031F) * .05F; torso.zRot = Mth.sin(t * .047F + .5F) * .025F;
		head.yRot += s.yRot * rad * .35F + Mth.sin(t * .04F - .8F) * .06F;
		head.xRot += s.xRot * rad * .25F + Mth.sin(t * .05F - .5F) * .03F;
		ring.xRot = Mth.sin(t * .05F) * .14F * amp; ring.yRot = t * (s.second ? .05F : .03F) + Mth.sin(t * .11F) * .1F; ring.zRot = Mth.cos(t * .05F - .6F) * .08F * amp;
		lens.zRot = Mth.sin(t * .08F) * .09F; lens.xRot = Mth.sin(t * .065F + 1) * .05F; lens.y += Mth.sin(t * .07F + .5F) * .4F;
		wingLeft.yRot = -.15F + Mth.sin(t * .05F + .4F) * .05F; wingRight.yRot = .15F - Mth.sin(t * .05F + .4F) * .05F;
		wingLeft.zRot = Mth.sin(t * .06F - .6F) * .05F; wingRight.zRot = -Mth.sin(t * .06F - .3F) * .05F;
		rightArm.xRot = Mth.sin(t * .05F + .9F) * .05F; rightArm.zRot = .06F + Mth.sin(t * .07F) * .03F;
		leftArm.xRot = Mth.sin(t * .05F + 1.4F) * .05F; leftArm.zRot = -.06F - Mth.sin(t * .07F + .7F) * .03F;
		transit.xRot = Mth.sin(t * .06F - .4F) * .05F; transit.zRot = Mth.sin(t * .045F) * .03F;
		plumbWeight.xRot = Mth.sin(t * .075F + .5F) * .1F; plumbWeight.zRot = Mth.sin(t * .06F) * .06F;
		if (s.second) { ring.y -= .6F; torso.xRot = -.03F; }

		if (s.move != IDLE && !dying) {
			float T = Math.max(1, tell(s.move)), R = Math.max(8, recovery(s.move)), el = Math.max(0, s.elapsed), dt = el - T;
			float wind = smooth(el / T), sk = burst(dt), rec = dt > 4 ? smooth((dt - 4) / (R - 4)) : 0, w = 1 - rec;
			float tw = wind * (1 - Mth.clamp(sk, 0, 1)) * w, st = sk * w, jolt = jolt(dt) * w;
			float quiver = el < T ? Mth.sin(el * 2.4F) * smooth((el - (T - 10)) / 10) * amp : 0;
			float stag = dt > 1 ? (float) Math.exp(-dt * .1F) * Mth.sin(dt * .55F) * w : 0;
			float slump = dt > 2 ? smooth((dt - 2) / 6) * w : 0;
			torso.zRot += quiver * .03F; ring.zRot += quiver * .1F;
			if (s.move == SWEEP) {
				// Survey staff cocked back over the shoulder, torso wound up and the head turned away; then the staff is whipped across, torso and head following a tick behind.
				rightArm.xRot += -1.15F * tw - .2F * st; rightArm.yRot += -.95F * tw + .9F * st + stag * .2F;
				transit.xRot += .85F * tw - .35F * st + stag * .5F;
				torso.yRot += -.3F * tw + .3F * burst(dt - 1) * w; torso.xRot += -.1F * tw - .12F * st + .1F * slump; torso.y += tw;
				head.yRot += .25F * tw - .35F * burst(dt - 2) * w; head.xRot += .15F * slump;
				ring.xRot += .5F * tw; ring.zRot += -.4F * tw + .3F * st;
				lens.z -= 1.2F * tw; leftArm.xRot += .5F * tw - .6F * st; leftArm.zRot += -.2F * tw;
				wingLeft.yRot += -.2F * tw + .3F * burst(dt - 2) * w; wingRight.yRot += .2F * tw - .3F * burst(dt - 2) * w;
				wingLeft.zRot += .2F * slump; wingRight.zRot -= .2F * slump;
			} else if (s.move == PLUMB) {
				// Back arched and the plumb weight hoisted overhead, swinging; wings lifted and the face turned to the sky; then the arm is slammed down, the weight dropped on its line and the whole body folds after it.
				leftArm.xRot += -1.75F * tw + .5F * st; leftArm.zRot += -.32F * tw;
				plumbWeight.y += 4 * tw + 9 * st; plumbWeight.xRot += Mth.sin(el * .35F) * .2F * tw + Mth.sin(dt * .5F) * .5F * (float) Math.exp(-Math.max(0, dt) * .1F) * (dt > 0 ? 1 : 0) * w;
				torso.xRot += -.2F * tw + .38F * st; torso.y += 2 * jolt;
				head.xRot += -.3F * tw + .45F * burst(dt - 1) * w;
				wingLeft.zRot += -.35F * tw + .25F * slump; wingRight.zRot += .35F * tw - .25F * slump;
				ring.xRot += -.4F * tw; lens.z -= tw;
				rightArm.xRot += .35F * tw; rightArm.zRot += .25F * tw - .25F * st;
			} else if (s.move == GRID) {
				// Wings flung wide, arms spread and the lens hoisted up and forward while the figure rises and trembles; then the wings clap, the arms cross down and it drops.
				wingLeft.zRot += -.62F * tw + .25F * slump; wingRight.zRot += .62F * tw - .25F * slump;
				wingLeft.yRot += -.7F * st; wingRight.yRot += .7F * st;
				rightArm.zRot += .9F * tw - 1F * st; leftArm.zRot += -.9F * tw + 1F * st;
				rightArm.xRot += -.3F * tw; leftArm.xRot += -.3F * tw;
				lens.y -= 3.2F * tw; lens.z -= 1.8F * tw + 2F * st; lens.zRot += Mth.sin(el * .8F) * .2F * tw;
				torso.y += -2 * tw + 3 * jolt; torso.xRot += -.1F * tw + .15F * st;
				head.xRot += -.2F * tw; ring.xRot += .3F * tw + .2F * jolt;
				ring.yRot += Mth.sin(el * 1.7F) * .2F * quiver;
			}
		}
		if (s.hurt > 0 && !dying) {
			// A blow: it rocks back, the ring and lens judder and the wings flare.
			float h = s.hurt;
			torso.xRot += -.25F * h; torso.zRot += Mth.sin(h * 14) * .06F * h; torso.y += .8F * h; head.xRot += -.2F * h;
			ring.zRot += Mth.sin(h * 16) * .35F * h; lens.zRot += Mth.sin(h * 12) * .4F * h;
			wingLeft.zRot += -.4F * h; wingRight.zRot += .4F * h; rightArm.xRot += .3F * h; leftArm.xRot += .3F * h;
		}
		if (dying) {
			// Dying: it reels and the ring spins wild; then the arms fall, the wings sag and the staff drops; then it crumples forward onto its plinth, the ring tipping loose.
			float d = s.deathTime, s1 = smooth(d / 6), s2 = smooth((d - 5) / 9), s3 = smooth((d - 10) / 10);
			torso.xRot += -.3F * s1 + 1.0F * s2; torso.zRot += Mth.sin(d * 1.7F) * .05F * s1 * (1 - s2) + .15F * s3;
			head.xRot += .7F * s2; head.zRot += .25F * s3; ring.yRot += d * d * .02F * (1 - s3); ring.zRot += Mth.sin(d * 2F) * .3F * s1 + .8F * s3; ring.xRot += .4F * s3; ring.y += 3 * s3;
			rightArm.xRot += .9F * s2; leftArm.xRot += .9F * s2; rightArm.zRot += .3F * s2; leftArm.zRot -= .3F * s2;
			transit.xRot += -.5F * s2; plumbWeight.y += 3 * s2; plumbWeight.xRot += Mth.sin(d * 1.1F) * .3F * (1 - s3);
			wingLeft.zRot += -.3F * s1 + .75F * s2; wingRight.zRot += .3F * s1 - .75F * s2; lens.y += 4 * s2; lens.zRot += .5F * s3;
			torso.y += Math.min(8, 8 * s3 + 3 * s2) + Mth.sin(d * 1.1F) * .4F * s3;
		}
	}

	private static float smooth(float x) {
		x = Mth.clamp(x, 0, 1);
		return x * x * (3 - 2 * x);
	}
	/** 0 until the strike, then a two-tick snap that overshoots by a fifth and settles. */
	private static float burst(float dt) {
		if (dt <= 0) return 0;
		float k = Mth.clamp(dt / 2, 0, 1);
		return 1 - (1 - k) * (1 - k) + .2F * (float) Math.exp(-dt * .18F) * Mth.sin(dt * .75F);
	}
	/** An impact that lands in a tick and rings down. */
	private static float jolt(float dt) { return dt > 0 ? Mth.clamp(dt, 0, 1) * (float) Math.exp(-dt * .2F) * Mth.cos(dt * .55F) : 0; }
}
