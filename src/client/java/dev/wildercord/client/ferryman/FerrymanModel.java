package dev.wildercord.client.ferryman;

import dev.wildercord.client.GuardianPanels;
import static dev.wildercord.client.GuardianPanels.Finish.*;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import static dev.wildercord.world.ferryman.FerrymanRules.*;

/** Reed pontoons carry a woven mantle, uneven reed crown, hanging light, oar and iron anchor. */
public final class FerrymanModel extends EntityModel<FerrymanRenderState> {
	private final ModelPart hull, mantle, left, right, crown, lantern, oar, anchor;
	private final ModelPart[] reeds = new ModelPart[9];
	public FerrymanModel(ModelPart root) {
		super(root); hull = root.getChild("hull"); mantle = hull.getChild("mantle");
		left = mantle.getChild("left"); right = mantle.getChild("right"); crown = mantle.getChild("crown");
		lantern = mantle.getChild("lantern"); oar = hull.getChild("oar"); anchor = hull.getChild("anchor");
		for (int i=0;i<9;i++) reeds[i] = crown.getChild("reed"+i);
	}
	public static LayerDefinition createLayer() {
		var mesh = new MeshDefinition(); var root = mesh.getRoot();
		var hull = root.addOrReplaceChild("hull", CubeListBuilder.create().texOffs(0,0).addBox(-18,-4,-17,36,4,34), PartPose.offset(0,23,0));
		for (int side : new int[] {-1,1}) {
			hull.addOrReplaceChild("pontoon" + side, CubeListBuilder.create().texOffs(0,128).addBox(-4,-3,-21,8,6,42), PartPose.offset(side*17,0,0));
			for (int z : new int[] {-13,0,13}) hull.addOrReplaceChild("rope"+side+"_"+z,
				CubeListBuilder.create().texOffs(128,256).addBox(-4.4F,-3.4F,-1,8.8F,6.8F,2), PartPose.offset(side*17,0,z));
		}
		var mantle = hull.addOrReplaceChild("mantle", CubeListBuilder.create().texOffs(0,256).addBox(-6,-23,-5,12,23,10), PartPose.offset(0,-4,0));
		mantle.addOrReplaceChild("left", CubeListBuilder.create().texOffs(44,256).addBox(0,0,-1,9,19,2), PartPose.offset(0,-20,-5.5F));
		mantle.addOrReplaceChild("right", CubeListBuilder.create().texOffs(44,256).addBox(-9,0,-1,9,19,2), PartPose.offset(0,-20,-5.5F));
		var crown = mantle.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(0,128).addBox(-7,-3,-6,14,3,12), PartPose.offset(0,-23,0));
		for (int i=0;i<9;i++) {
			double a = i*Math.PI*2/9; float height=7+(i*5%7);
			crown.addOrReplaceChild("reed"+i, CubeListBuilder.create().texOffs(80,128).addBox(-.7F,-height,-.7F,1.4F,height,1.4F),
				PartPose.offsetAndRotation((float)Math.sin(a)*6,-2,(float)Math.cos(a)*5,(float)Math.cos(a)*.13F,0,-(float)Math.sin(a)*.13F));
		}
		mantle.addOrReplaceChild("lantern", CubeListBuilder.create().texOffs(256,0).addBox(-3,3,-3,6,8,6)
			.texOffs(128,256).addBox(-.5F,0,-.5F,1,3,1).addBox(-4,2,-4,8,1,8).addBox(-4,11,-4,8,1,8), PartPose.offset(0,-18,-8));
		hull.addOrReplaceChild("oar", CubeListBuilder.create().texOffs(0,0).addBox(-1,-1,-67,2,2,75)
			.texOffs(0,128).addBox(-4,-1.5F,-85,8,3,18), PartPose.offset(12,-15,-2));
		var anchor = hull.addOrReplaceChild("anchor", CubeListBuilder.create().texOffs(128,256).addBox(-.7F,0,-.7F,1.4F,12,1.4F)
			.addBox(-1,12,-1,2,9,2).addBox(-5,14,-1,10,2,2).addBox(-6,20,-1,12,2,2), PartPose.offset(-12,-18,-5));
		for(int side:new int[]{-1,1}) anchor.addOrReplaceChild("fluke"+side, CubeListBuilder.create().texOffs(128,256).addBox(-1,-5,-1.5F,2,6,3), PartPose.offsetAndRotation(side*5,20,0,0,0,side*.5F));
		// Reed spray with river lights at the tips
		var regalia = new dev.wildercord.client.BossRegalia(crown, 512, 512);
		for (int side : new int[]{-1, 1}) regalia.facet(side * 6, -5, -2, 1, 8, 1, .34F, side * .48F, false);
		for (int side : new int[]{-1, 1}) regalia.facet(side * 4, -6, -3, 1, 8, 1, .22F, side * .23F, false);
		for (int side : new int[]{-1, 1}) regalia.facet(side * 8, -9, -1, 1, 3, 1, .34F, side * .48F, true);
		for (int side : new int[]{-1, 1}) regalia.pendant(side * 7, -2, -4, 3);
		// The prow is old timber lashed over pontoons. Twin boat lights and a
		// reed canopy frame the floating mask while keeping the oar sweep clear.
		var boat = new GuardianPanels(hull,512);
		boat.box(IRON,0,-3,-17,34,4,2.8F);
		boat.box(BRASS,0,-5,-17,34,.85F,3.1F);
		boat.roll(ENAMEL,0,-4.8F,-18.5F,6,6,1.3F,.785F);
		boat.roll(BRASS,0,-4.8F,-19.4F,4,4,.72F,.785F);
		boat.roll(LIGHT,0,-4.8F,-19.9F,2,2,.55F,.785F);
		var cloak = new GuardianPanels(mantle,512);
		var hood = new GuardianPanels(crown,512);
		hood.box(IRON,0,1.5F,-5.75F,11,8,2.45F);
		hood.box(BRASS,0,-1,-6.8F,16,1.65F,2.4F);
		hood.box(BODY,0,-2.6F,-6.3F,19,1.55F,3.2F);
		hood.roll(BRASS,0,-4.1F,-7.1F,4,4,1.2F,.785F);
		hood.roll(LIGHT,0,-4.1F,-8,2.6F,2.6F,.8F,.785F);
		for (int s : new int[]{-1,1}) {
		    boat.panel(ENAMEL,s*17,-2.8F,-20.4F,7.8F,5,10,-.56F,0,0);
		    boat.panel(BRASS,s*17,-5.7F,-24.6F,6.7F,3,2,-.5F,0,0);
		    boat.box(IRON,s*16,-6,3,2,3,26);
		    for (int j=-1;j<=1;j++) {
		        boat.box(ENAMEL,s*16,-7.8F,11*j,2.5F,5,2.5F);
		        boat.box(BRASS,s*16,-9.9F,11*j,3,1.2F,3);
		    }
		    boat.box(IRON,s*16,-10.4F,-16,1.5F,12,1.5F);
		    boat.box(BRASS,s*16,-11.8F,-16,5,1,5);
		    boat.box(LIGHT,s*16,-14,-16,3.4F,4,3.4F);
		    boat.box(ENAMEL,s*16,-16,-16,6,1.5F,6);
		    boat.box(BRASS,s*16,-17.3F,-16,3,1.5F,3);
		    boat.box(ENAMEL,s*14,-16,13,1.8F,24,1.8F);
		    for (int j=0;j<4;j++) {
		        boat.roll(j%2==0?BODY:ENAMEL,s*(13-j*3.5F),-28-j*2,13,5.4F,2.6F,2,s*.52F);
		        boat.roll(j%2==0?GLASS:BODY,s*(13-j*3.5F),-28.65F-j*2,13,5.5F,1,10,s*.52F);
		        boat.box(BRASS,s*14,-9-j*5.2F,13,2.4F,1,2.4F);
		    }
		    cloak.roll(IRON,s*8,-15,-3.8F,5,15,5,s*.31F);
		    cloak.roll(ENAMEL,s*10,-12,-4.3F,4.2F,5,5,s*.32F);
		    var leaf = new GuardianPanels(mantle.getChild(s>0?"left":"right"),512);
		    leaf.box(BRASS,s*8.85F,9.5F,-.91F,.8F,19,.85F);
		    for (int i=0;i<3;i++) {
		        leaf.roll(i==1?GLASS:BODY,s*(8-i*1.85F),5+i*3,-1.7F,5.3F,1.65F,1,s*.66F);
		        leaf.box(ENAMEL,s*(8-i*2),18.4F,-.2F,1.7F,3+i,2);
		    }
		    hood.roll(LIGHT,s*2.34F,1.6F,-7.24F,2.7F,1,.8F,-s*.23F);
		    hood.roll(ENAMEL,s*4.25F,2.7F,-7,1.4F,6.2F,1,s*.36F);
		    for (int j=0;j<3;j++) {
		        hood.roll(GLASS,s*(3+j*3),-6+j*.6F,-5,1.2F,9-j,2,s*(.2F+j*.28F));
		        hood.roll(BRASS,s*(3.8F+j*3.96F),-10+j*1.49F,-5,1.7F,3.75F,2,s*(.2F+j*.28F));
		    }
		}
		var lamp = new GuardianPanels(mantle.getChild("lantern"),512);
		lamp.box(IRON,0,2,-.1F,9,1.2F,9);
		lamp.roll(WHITE,0,7,-3.2F,3.5F,3.5F,1,.785F);
		lamp.roll(BRASS,0,12,0,2.5F,2.5F,2.5F,.785F);
		for (int s : new int[]{-1,1}) lamp.box(BRASS,s*3,7,-3,.85F,8,.85F);
		var paddle = new GuardianPanels(hull.getChild("oar"),512);
		for (int z : new int[]{-65,-56,-48,-12,-8,4}) paddle.box(BRASS,0,0,z,2.6F,2.6F,1.3F);
		paddle.box(ENAMEL,0,0,-76,8.4F,3.2F,18.2F);
		paddle.box(BRASS,0,0,-82,8.7F,3.6F,1.6F);
		paddle.box(BODY,0,0,-75,4.2F,3.45F,12);
		paddle.box(BRASS,0,0,-75,1.6F,3.65F,12);
		paddle.box(BRASS,0,0,-85,8.72F,3.7F,1.2F);
		var iron = new GuardianPanels(anchor,512);
		for (int j=0;j<5;j++) iron.roll(IRON,0,1+j*2.4F,0,2.4F,2.4F,1.5F,.785F);
		iron.box(IRON,0,17,0,3.25F,10,3.25F);
		iron.box(BRASS,0,14,0,11,1.5F,3.75F);
		iron.roll(LIGHT,0,16,-1.92F,2.2F,2.2F,.8F,.785F);
		return LayerDefinition.create(mesh, 768, 512);
	}
	@Override public void setupAnim(FerrymanRenderState s) {
		super.setupAnim(s);
		float t=s.ageInTicks, amp=s.second?1.4F:1, dying=s.deathTime>0?1:0;
		// Idle: the raft heaves on the water, and everything above it lags the hull by its own phase.
		float roll=Mth.sin(t*.06F)*.024F*amp;
		hull.zRot=roll; hull.xRot=Mth.sin(t*.045F)*.014F*amp; hull.y+=Mth.sin(t*.05F)*.5F*amp;
		mantle.zRot=-roll*.6F+Mth.sin(t*.06F-.7F)*.012F; mantle.xRot=Mth.sin(t*.045F-.8F)*.012F+(s.second?-.035F:0); mantle.yRot=Mth.sin(t*.031F)*.03F;
		crown.zRot=Mth.sin(t*.04F-1.1F)*.03F*amp; crown.xRot=Mth.sin(t*.037F+.6F)*.02F; if(s.second) crown.y-=.5F;
		for(int i=0;i<9;i++){
			float a=i*Mth.TWO_PI/9;
			reeds[i].xRot+=Mth.sin(t*.08F+i*.9F)*.05F*amp+Mth.sin(t*.045F-.9F)*.02F*Mth.cos(a);
			reeds[i].zRot+=Mth.sin(t*.07F+i*1.3F)*.05F*amp-Mth.sin(t*.06F-.9F)*.024F*.8F;
		}
		lantern.zRot=Mth.sin(t*.09F-.5F)*.08F*amp-roll; lantern.xRot=Mth.sin(t*.07F+1)*.05F;
		oar.yRot=-.38F+Mth.sin(t*.04F)*.03F; oar.xRot=-.10F+Mth.sin(t*.055F+1)*.025F;
		anchor.zRot=Mth.sin(t*.07F-.6F)*.035F; anchor.xRot=Mth.sin(t*.05F+.4F)*.03F;
		left.yRot=-.2F+Mth.sin(t*.05F+.3F)*.05F; right.yRot=.2F-Mth.sin(t*.05F+.3F)*.05F;
		left.xRot=Mth.sin(t*.07F)*.04F; right.xRot=Mth.sin(t*.07F+.8F)*.04F;

		if(s.move!=IDLE && dying==0) {
			float T=Math.max(1,tell(s.move)), R=Math.max(8,recovery(s.move)), el=Math.max(0,s.elapsed), dt=el-T;
			float wind=smooth(el/T), sk=burst(dt), rec=dt>4?smooth((dt-4)/(R-4)):0, w=1-rec;
			float tw=wind*(1-Mth.clamp(sk,0,1))*w, st=sk*w, jolt=jolt(dt)*w;
			// The last beat of the tell: the whole raft trembles at the top of the pose.
			float quiver=el<T?Mth.sin(el*2.4F)*smooth((el-(T-10))/10)*amp:0;
			float stag=dt>1?(float)Math.exp(-dt*.1F)*Mth.sin(dt*.55F)*w:0;
			float slump=dt>2?smooth((dt-2)/6)*w:0;
			hull.zRot+=quiver*.02F+stag*.04F; hull.yRot+=quiver*.01F;
			if(s.move==SWEEP) {
				// Oar drawn right back over the shoulder, body wound the other way and crouched; then whipped round, the cloak and lantern lagging after.
				oar.yRot+=-1.05F*tw+1.7F*st+stag*.15F; oar.xRot+=-.12F*tw+.1F*st;
				mantle.yRot+=.35F*tw-.45F*st; mantle.xRot+=-.1F*tw+.12F*st+.1F*slump;
				hull.yRot+=-.07F*tw+.12F*st; hull.y+=1.2F*tw; hull.zRot+=.05F*tw-.06F*st;
				left.yRot+=-.4F*tw+.5F*burst(dt-2)*w; right.yRot+=.4F*tw-.5F*burst(dt-2)*w;
				lantern.zRot+=.3F*tw-.55F*burst(dt-3)*w; lantern.xRot-=.2F*burst(dt-3)*w;
				for(int i=0;i<9;i++) reeds[i].zRot+=-.3F*burst(dt-2-i*.4F)*w+.1F*tw;
				crown.yRot+=.2F*tw-.3F*burst(dt-2)*w;
			} else if(s.move==ANCHOR) {
				// Anchor hauled high on its chain, the ferryman leaning back and the flaps lifting; then dropped like a stone and the raft slams down.
				anchor.zRot-=1.5F*tw+quiver*.08F; anchor.y+=-12*tw+3F*st; anchor.xRot+=.3F*tw-.5F*st+stag*.4F;
				oar.xRot-=.22F*tw; mantle.xRot+=-.18F*tw+.2F*jolt+.16F*slump+Mth.sin(dt*.5F)*.03F*slump;
				hull.y+=1.5F*wind*w+4F*jolt; hull.xRot+=.05F*jolt;
				left.yRot+=-.35F*tw; right.yRot+=.35F*tw;
				crown.xRot+=.35F*jolt+.15F*slump;
				for(int i=0;i<9;i++){ float a=i*Mth.TWO_PI/9; reeds[i].xRot+=Mth.cos(a)*.35F*jolt; reeds[i].zRot+=-Mth.sin(a)*.35F*jolt; }
				lantern.xRot+=.5F*jolt;
			} else if(s.move==WAKE) {
				// Flaps flung wide, lantern thrust out, the raft rocking harder and harder; then the cloak slaps shut and the wave is let go.
				hull.zRot+=Mth.sin(el*.5F)*.08F*wind*w; hull.xRot+=Mth.sin(el*.37F)*.03F*wind*w+.1F*st;
				left.yRot+=-1.1F*tw+.5F*st; right.yRot+=1.1F*tw-.5F*st;
				lantern.z+=-4*tw+2F*st; lantern.y+=-3*tw; lantern.xRot+=-.2F*burst(dt-2)*w;
				oar.xRot+=-.45F*tw+.35F*st; mantle.xRot+=.1F*st-.06F*tw;
				for(int i=0;i<9;i++){ float a=i*Mth.TWO_PI/9; reeds[i].xRot+=Mth.cos(a)*.3F*wind*w; reeds[i].zRot+=-Mth.sin(a)*.3F*wind*w; }
				hull.zRot+=Mth.sin(dt*.45F)*.07F*(float)Math.exp(-Math.max(0,dt)*.08F)*(dt>0?1:0)*w;
			}
		}
		if(s.hurt>0 && dying==0) {
			// A blow: the mantle snaps back, the raft dips, the lantern kicks and every reed flares.
			float h=s.hurt;
			mantle.xRot+=-.3F*h; hull.y+=1.2F*h; hull.xRot+=.05F*h; lantern.zRot+=Mth.sin(h*14)*.3F*h;
			anchor.zRot+=Mth.sin(h*12)*.2F*h; left.yRot-=.4F*h; right.yRot+=.4F*h;
			for(int i=0;i<9;i++) reeds[i].xRot+=(i%2==0?1:-1)*.2F*h;
		}
		if(dying>0) {
			// Dying: it rears back and shudders, the mantle folds forward and the reeds droop, then the raft lists and sinks.
			float d=s.deathTime, s1=smooth(d/6), s2=smooth((d-5)/9), s3=smooth((d-10)/10);
			mantle.xRot+=-.35F*s1+1.3F*s2; mantle.zRot+=.25F*s2; crown.xRot+=.6F*s2; crown.zRot+=.3F*s2;
			hull.zRot+=Mth.sin(d*1.6F)*.04F*s1*(1-s2)+.45F*s3; hull.xRot+=.12F*s3; hull.y+=12*s3;
			lantern.zRot+=Mth.sin(d*1.2F)*.4F*s1*(1-s2)-.6F*s2; lantern.y+=4*s3;
			left.yRot+=-.5F*s1+.7F*s2; right.yRot+=.5F*s1-.7F*s2;
			oar.yRot+=.6F*s2; oar.xRot+=.3F*s2;
			anchor.y+=12*s2; anchor.zRot+=.5F*s2; anchor.xRot+=.4F*s2;
			for(int i=0;i<9;i++){ float a=i*Mth.TWO_PI/9; reeds[i].xRot+=Mth.cos(a)*(.4F*s1+.7F*s2); reeds[i].zRot+=-Mth.sin(a)*(.4F*s1+.7F*s2); }
			hull.y+=Mth.sin(d*.9F)*.5F*s3;
		}
	}
	private static float smooth(float x) { x=Mth.clamp(x,0,1); return x*x*(3-2*x); }
	/** 0 until the strike, then a two-tick snap that overshoots by a fifth and settles. */
	private static float burst(float dt) {
		if(dt<=0) return 0;
		float k=Mth.clamp(dt/2,0,1);
		return 1-(1-k)*(1-k)+.2F*(float)Math.exp(-dt*.18F)*Mth.sin(dt*.75F);
	}
	/** An impact that lands in a tick and rings down. */
	private static float jolt(float dt) { return dt>0?Mth.clamp(dt,0,1)*(float)Math.exp(-dt*.2F)*Mth.cos(dt*.55F):0; }
}
