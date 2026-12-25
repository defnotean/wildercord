package dev.wildercord.client.auraworld;

import dev.wildercord.aura.world.MojitoRules;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;

/**
 * Mojito: a giant black standard poodle, his coat in tight curls, a white bib down his chest and a white beard under his chin, a gold
 * chain collar, a poofed topknot, long floppy ears, a curly pom on an upturned tail and a pink tongue hanging out the side of his
 * mouth; and in his mouth, held crosswise, a greatsword, its blade out past his right side. He sleeps curled with the sword lying
 * before his paws; waking, he lifts his head, dips it to take the sword up, gets to his feet and shakes his coat out, and barks. Every
 * leg bends at the knee, each move blends into the next, a blow jolts him, and dying his legs buckle and he rolls onto his side.
 * Thrown for him to fetch, the sword leaves his mouth and whirls about where it flies.
 */
public final class MojitoModel extends EntityModel<MojitoRenderState> {
	/** Where each leg hangs from the body, front to back, and the angles (from straight down) a hind thigh and shin stand at. */
	private static final float FRONT=-6.5F,HIND=6.5F,HIND_U=-.3F,HIND_L=.6F;
	/** How long the thigh is to the knee, and the shin and paw below it. */
	private static final float THIGH=6,FOOT=8;
	/** How far through getting up he takes the sword up, and starts shaking his coat out. */
	private static final float GRAB=MojitoRules.GRAB_AT/(float)MojitoRules.RISE_TICKS,SHAKE=MojitoRules.SHAKE_AT/(float)MojitoRules.RISE_TICKS;
	private final ModelPart body,neck,head,jaw,tongue,earL,earR,tail,sword,fallen,orbL,orbR,topknot,pom,beard,collar;
	private final ModelPart[] legs=new ModelPart[4],shins=new ModelPart[4];
	private final ModelPart[] posed;
	private final PoseBlend blender;
	/** The pose being built: each leg's thigh angle in the world and shin angle from the thigh, the body, the neck, the head and so on. */
	private final float[] u=new float[4],l=new float[4],uz=new float[4];
	private float pitch,roll,yaw,neckX,neckY,headX,headZ,jawX,tongueX,earX,earZ,tailX,tailY,lying;
	public MojitoModel(ModelPart root){
		super(root);body=root.getChild("body");neck=body.getChild("neck");head=neck.getChild("head");jaw=head.getChild("jaw");tongue=jaw.getChild("tongue");
		earL=head.getChild("earL");earR=head.getChild("earR");tail=body.getChild("tail");sword=head.getChild("sword");fallen=root.getChild("fallen");
		orbL=body.getChild("orbL");orbR=body.getChild("orbR");
		topknot=head.getChild("topknot");pom=tail.getChild("pom");beard=jaw.getChild("beard");collar=neck.getChild("collar");
		String[] names={"legFL","legFR","legHL","legHR"};
		for(int i=0;i<4;i++){legs[i]=body.getChild(names[i]);shins[i]=legs[i].getChild("shin");}
		posed=new ModelPart[]{body,neck,head,jaw,tongue,earL,earR,tail,legs[0],legs[1],legs[2],legs[3],shins[0],shins[1],shins[2],shins[3]};blender=new PoseBlend(posed);
	}
	private static CubeListBuilder box(int tu,int tv,float x,float y,float z,float w,float h,float d){return CubeListBuilder.create().texOffs(tu,tv).addBox(x,y,z,w,h,d);}
	/** The greatsword, its grip across the mouth, the guard at his right cheek and the blade running out past his right side. */
	private static CubeListBuilder blade(){
		return CubeListBuilder.create().texOffs(72,45).addBox(-3,-.5F,-.5F,6,1,1).texOffs(88,45).addBox(-4,-2,-1,1,4,2).texOffs(96,45).addBox(3,-1,-1,2,2,2)
			.texOffs(0,60).addBox(-28,-1.5F,-.5F,24,3,1).texOffs(52,60).addBox(-31,-1,-.5F,3,2,1);
	}
	public static LayerDefinition createLayer(){
		var mesh=new MeshDefinition();var root=mesh.getRoot();
		var body=root.addOrReplaceChild("body",box(0,0,-4.5F,-4.5F,-9,9,9,18),PartPose.offset(0,7,0));
		body.addOrReplaceChild("bib",box(60,0,-3.5F,-3,-10,7,8,2),PartPose.ZERO);
		var neck=body.addOrReplaceChild("neck",box(84,0,-3,-9,-3,6,10,6),PartPose.offset(0,-2.5F,-7));
		neck.addOrReplaceChild("collar",box(84,16,-3.5F,-1.5F,-3.5F,7,2,7),PartPose.ZERO);
		var head=neck.addOrReplaceChild("head",box(0,30,-4,-6,-5,8,7,8),PartPose.offset(0,-8,0));
		head.addOrReplaceChild("topknot",box(32,30,-3.5F,-9.5F,-4,7,4,7),PartPose.ZERO);
		head.addOrReplaceChild("snout",box(60,30,-2,-3,-10,4,4,5),PartPose.ZERO);
		var jaw=head.addOrReplaceChild("jaw",box(78,30,-1.75F,0,-4.5F,3.5F,1.5F,4.5F),PartPose.offset(0,1,-5));
		jaw.addOrReplaceChild("beard",box(78,37,-1.5F,1.5F,-4.5F,3,2,3),PartPose.ZERO);
		jaw.addOrReplaceChild("tongue",box(108,30,-1,0,-.5F,2,3,1),PartPose.offsetAndRotation(1.6F,.5F,-2.5F,0,0,-.15F));
		head.addOrReplaceChild("earL",box(94,30,-1,0,-2,2,8,4),PartPose.offset(4.2F,-5,-.5F));
		head.addOrReplaceChild("earR",box(94,30,-1,0,-2,2,8,4),PartPose.offset(-4.2F,-5,-.5F));
		head.addOrReplaceChild("sword",blade(),PartPose.offset(0,-.5F,-7.5F));
		// The same sword lying flat in the grass before his paws while he sleeps.
		root.addOrReplaceChild("fallen",blade(),PartPose.offsetAndRotation(10,23.5F,-22,Mth.HALF_PI,.12F,0));
		for(int i=0;i<4;i++){
			float x=(i%2==0?1:-1)*2.8F,z=i>=2?HIND:FRONT;
			var leg=body.addOrReplaceChild(new String[]{"legFL","legFR","legHL","legHR"}[i],box(0,45,-2,-1,-2,4,7,4),PartPose.offset(x,3,z));
			var shin=leg.addOrReplaceChild("shin",box(16,45,-1.5F,0,-1.5F,3,6,3),PartPose.offset(0,THIGH,0));
			shin.addOrReplaceChild("paw",box(28,45,-2,6,-2.5F,4,2,4),PartPose.ZERO);
		}
		var tail=body.addOrReplaceChild("tail",box(44,45,-1.5F,-6,-1.5F,3,6,3),PartPose.offset(0,-3.5F,8.5F));
		tail.addOrReplaceChild("pom",box(56,45,-2,-4,-2,4,4,4),PartPose.offset(0,-6,0));
		// The magic he gathers at his sides to fire off.
		body.addOrReplaceChild("orbL",box(64,60,-2,-2,-2,4,4,4),PartPose.offset(16,-7,-3));
		body.addOrReplaceChild("orbR",box(64,60,-2,-2,-2,4,4,4),PartPose.offset(-16,-7,-3));
		return LayerDefinition.create(mesh,128,128);
	}

	@Override public void setupAnim(MojitoRenderState s){
		super.setupAnim(s);
		pose(s,s.move,hold(s.move,s.elapsed,s.tell),s.tell,s.side);
		float lie=lying;
		// Blending out of the move before, so one blow flows into the next instead of snapping.
		if(s.blend<1){
			blender.store();
			root().resetPose();
			pose(s,s.prevMove,hold(s.prevMove,s.prevElapsed,s.prevTell),s.prevTell,s.side);
			float k=s.blend*s.blend*(3-2*s.blend);
			blender.mix(k);
			lie=Mth.lerp(k,lying,lie);
		}
		secondary(s);
		hurt(s);
		die(s);
		ground();
		// Rolled onto his side, flopped out or dead, he lies on his flank.
		float down=Math.max(lie,s.deathTime>0?smooth(s.deathTime,6,18):0);
		if(down>0)body.y=Mth.lerp(down,body.y,24-4.5F);
		// The flank lands with a small bounce, then lies still.
		if(s.deathTime>17)body.y-=2.0F*(float)(Math.exp(-.5F*(s.deathTime-17))*Math.abs(Mth.sin((s.deathTime-17)*.9F)));
		props(s);
		bladeContact(s);
	}

	private final org.joml.Matrix4f jawSpace=new org.joml.Matrix4f();

	/** The greatsword extends 31 model pixels along local -X. Solve the
	 * rotation about the bite that puts the tip on the ground. Its pivot
	 * remains in the mouth, including during the two tugs on a stuck blade. */
	private void bladeContact(MojitoRenderState s){
		if(s.deathTime>0||s.thrown)return;
		float k=s.elapsed-s.tell;
		boolean chop=s.move==MojitoRules.CHOP;
		boolean sweep=s.move==MojitoRules.SWEEP;
		boolean grab=s.rise>GRAB-.13F&&s.rise<GRAB+.13F;
		if(!chop&&!sweep&&!grab)return;
		jawSpace.identity();
		into(body);
		into(neck);
		into(head);
		jawSpace.translate(sword.x,sword.y,sword.z);
		if(grab){
			float grasp=beat(s.rise,GRAB-.13F,GRAB,GRAB+.13F);
			if(s.rise<GRAB){
				fallen.x=Mth.lerp(grasp,fallen.x,jawSpace.m30());
				fallen.y=Mth.lerp(grasp,fallen.y,jawSpace.m31());
				fallen.z=Mth.lerp(grasp,fallen.z,jawSpace.m32());
				fallen.yRot=Mth.lerp(grasp,fallen.yRot,0);
			}else sword.xRot=Mth.HALF_PI*grasp;
			return;
		}
		float weight=chop?smooth(k,-3,.5F):smooth(s.elapsed,0,Math.max(1,s.tell-1));
		float floor=chop?24.25F:21.35F;
		float down=(jawSpace.m31()-floor)/31+jawSpace.m21()*Mth.sin(sword.yRot);
		double length=Math.hypot(jawSpace.m01(),jawSpace.m11())*Mth.cos(sword.yRot);
		if(length<.01)return;
		float angle=(float)(Math.asin(Math.clamp(down/length,-1,1))-Math.atan2(jawSpace.m01(),jawSpace.m11()));
		sword.zRot=Mth.lerp(weight,sword.zRot,Mth.clamp(angle,-1.29F,1.29F));
	}

	private void into(ModelPart part){
		jawSpace.translate(part.x,part.y,part.z).rotateZYX(part.zRot,part.yRot,part.xRot)
			.scale(part.xScale,part.yScale,part.zScale);
	}

	/** The hit-stop: the chop holds a beat on the ground with the blade stuck before the tugging starts. */
	private static float hold(int move,float el,int tell){
		if(move!=MojitoRules.CHOP)return el;
		float at=Math.max(1,tell)+2;
		return el<at?el:el<at+1.5F?at:el-1.5F;
	}

	private void secondary(MojitoRenderState s){
		float t=s.ageInTicks,r=s.rise;
		float stride=s.walkAnimationPos*1.31F;
		float breath=Mth.sin(t*(r>.7F?.133F:.073F));
		float wag=Mth.sin(t*.37F);
		float since=s.elapsed-s.tell;
		if(s.move==MojitoRules.BOLTS&&since>=0)since%=MojitoRules.BOLT_EVERY;
		else if(s.move==MojitoRules.HOWL&&since>=0)since%=MojitoRules.HOWL_EVERY;
		float kick=since>=0&&s.tell>0?(float)(Math.exp(-.32F*since)*Mth.sin(1.1F*since)):0;
		float speed=Math.min(1,s.walkAnimationSpeed)*r;
		float alert=beat(loop(t/79),.55F,.59F,.67F);
		float left=Mth.sin(stride-1.17F)*speed;
		float right=Mth.sin(stride-1.45F)*speed;
		body.yScale=1+breath*(.013F+.021F*(1-r));
		topknot.xRot=.16F*left-.47F*kick+.07F*breath;
		topknot.zRot=-.31F*head.zRot-.19F*neck.yRot+.09F*right;
		earL.zRot-=.41F*alert+.12F*left+.23F*kick;
		earR.zRot+=.08F*right+.31F*kick;
		earR.xRot-=.27F*beat(loop((t+13)/119),.47F,.52F,.65F);
		pom.xRot=.43F*right+.17F*Mth.sin(t*.18F-1)+.54F*kick;
		pom.zRot=-.57F*tail.yRot+.38F*r*Mth.sin(t*.37F-1.17F);
		collar.zRot=-.17F*neck.yRot-.11F*body.zRot;
		beard.xRot=.26F*Math.max(0,head.xRot)+.16F*right-.22F*kick;
		sword.yRot=-.09F*neck.yRot+.04F*wag*speed;
		sword.zRot=.02F*breath+.068F*left+.105F*kick;
		tongue.zRot-=.17F*neck.yRot+.19F*head.zRot;
	}

	/** 0 to 1 over {@code ticks}, from {@code from}, eased out. */
	private static float ramp(float t,float from,float ticks){float k=Mth.clamp((t-from)/ticks,0,1);return 1-(1-k)*(1-k);}
	/** 0 to 1 as {@code t} runs {@code from} to {@code to}, eased in and out. */
	private static float smooth(float t,float from,float to){float k=Mth.clamp((t-from)/(to-from),0,1);return k*k*(3-2*k);}

	// Movement in local leg space. Each paw has a contact portion with constant
	// backward travel and a faster, lifted return. Thigh and shin lengths come
	// from the original model, so the knee folds instead of stretching the leg.
	private void foot(int i,float z,float y,float weight){
		float q=Mth.clamp((y*y+z*z-THIGH*THIGH-FOOT*FOOT)/(2*THIGH*FOOT),-.998F,.99999F);
		float knee=(float)Math.acos(q);
		float thigh=(float)(Math.atan2(z,y)-Math.atan2(FOOT*Mth.sin(knee),THIGH+FOOT*q));
		u[i]=Mth.lerp(weight,u[i],thigh);
		l[i]=Mth.lerp(weight,l[i],knee);
	}

	private static float loop(float v){return v-(float)Math.floor(v);}
	private static float beat(float t,float start,float peak,float finish){
		return smooth(t,start,peak)*(1-smooth(t,peak,finish));
	}

	private void stride(float cycle,float speed,boolean run){
		float load=run?.34F:.56F;
		float reach=run?9:5.4F;
		for(int i=0;i<4;i++){
			// The trot uses opposite pairs. At a gallop he leads with one paw
			// and passes his hind paws under his chest before pushing off.
			float phase=run?switch(i){case 0->0;case 1->.13F;case 2->.52F;default->.65F;}
				:(i==0||i==3?0:.5F);
			float step=loop(cycle-phase);
			float arc=Mth.clamp((step-load)/(1-load),0,1);
			float z=step<load?Mth.lerp(step/load,-reach,reach):reach*(1-2*smooth(arc,0,1));
			float lift=Mth.sin(Mth.PI*arc);
			float y=(float)Math.sqrt(13.85F*13.85F-z*z);
			foot(i,z,y-lift*(run?5.1F:i<2?3.45F:2.6F),speed);
		}
		float a=Mth.TWO_PI*cycle;
		pitch+=speed*(run?.175F*Mth.sin(a-.35F):.035F*Mth.sin(2*a));
		roll+=speed*(run?.045F:.075F)*Mth.sin(a+.65F);
		neckX+=speed*(run?.18F+.17F*Mth.sin(a-.95F):.083F*Mth.sin(2*a-.7F));
		headX-=speed*(run?.14F*Mth.sin(a-1.12F):.035F*Mth.sin(2*a-1));
		earX+=speed*((run?-.87F:-.15F)+Mth.sin((run?1:2)*a-1.4F)*.29F);
		tailX-=speed*(run?.73F:.26F);
		tailY+=speed*.36F*Mth.sin(a-1.8F);
	}

	private void pose(MojitoRenderState s,int move,float el,int tell,int side){
		float r=s.rise,t=s.ageInTicks,awake=smooth(r,.55F,1);
		java.util.Arrays.fill(uz,0);
		yaw=headZ=jawX=earZ=lying=0;
		curl(r,t);
		float calm=1-Math.min(1,s.walkAnimationSpeed);
		float breath=Mth.sin(t*(.078F+.066F*r));
		pitch+=breath*.021F*calm;
		neckX+=Mth.sin(t*.092F+.9F)*.042F*calm;
		neckY+=Mth.clamp(s.yRot,-58,58)*Mth.DEG_TO_RAD*.55F*awake;
		headX+=Mth.clamp(s.xRot,-52,52)*Mth.DEG_TO_RAD*.55F*awake;
		tongueX=Mth.sin(t*.48F)*.11F*awake;
		tailY+=Mth.sin(t*.37F)*.26F*awake;
		if(move==MojitoRules.WATCH||move==MojitoRules.BED)
			stride(s.walkAnimationPos*.105F,(1-calm)*awake,false);
		attack(move,el,tell,side,t);
		apply();
	}

	// One ear wakes before the dog does. The chin finds the hilt at GRAB,
	// followed by a long stretch and two separate steps onto the forepaws.
	private void curl(float r,float t){
		float peek=beat(r,.015F,.18F,GRAB);
		float grip=smooth(r,GRAB-.06F,GRAB+.105F);
		float hips=smooth(r,.32F,.51F),stand=smooth(r,.485F,SHAKE);
		float stretch=beat(r,.37F,.49F,.63F);
		for(int i=0;i<2;i++){
			float k=smooth(r,.46F+i*.045F,.59F+i*.041F);
			u[i]=Mth.lerp(k,-1.49F,0);
			l[i]=Mth.lerp(k,.16F,0)+beat(k,.08F,.5F,1)*.9F;
			u[i+2]=Mth.lerp(hips,-1.25F,HIND_U);
			l[i+2]=Mth.lerp(hips,2.7F,HIND_L);
		}
		pitch=.31F*stretch;
		roll=.15F*(1-hips)-.12F*beat(r,.45F,.55F,.62F);
		neckX=1.36F-.81F*peek-.99F*grip-.21F*stretch;
		neckY=.34F*(1-grip)-.47F*peek;
		headX=.32F*(1-grip)-.45F*peek-.23F*stretch;
		float bite=beat(r,.26F,GRAB,GRAB+.11F);
		neckX+=1.19F*bite;
		headX+=.39F*bite;
		neckY*=1-bite;
		roll*=1-bite;
		headZ=.32F*peek;
		jawX=.24F*beat(r,.23F,.35F,GRAB);
		earX=-.35F*peek;
		tailX=Mth.lerp(stand,-1.58F,-.45F)+.55F*stretch;
		tailY=1.12F*(1-hips)+.64F*Mth.sin(31*r)*stretch;
		float ripple=beat(r,SHAKE,.735F,.875F);
		float phase=64*(r-SHAKE);
		headZ+=.5F*Mth.sin(phase)*ripple;
		neckY+=.52F*Mth.sin(phase-.55F)*ripple;
		roll+=.22F*Mth.sin(phase-1.4F)*ripple;
		earZ+=.87F*Math.abs(Mth.sin(phase-.9F))*ripple;
		tailY+=.85F*Mth.sin(phase-2.6F)*ripple;
		float bark=beat(r,.85F,.915F,.958F)+.7F*beat(r,.942F,.971F,1);
		neckX-=.37F*bark;
		headX-=.23F*bark;
		jawX+=.28F*bark;
	}

	/** A low play bow, a twisting sweep, and the landing all need a
	 * different weight distribution over the front paws. */
	private void crouch(float front,float back,float bias){
		for(int i=0;i<2;i++){
			float sign=i==0?1:-1;
			foot(i,-3.4F+sign*bias,9.4F+sign*bias*.45F,front);
			foot(i+2,1.7F+sign*bias*.55F,9.05F,back);
			uz[i]=-sign*.19F*front;
			uz[i+2]=-sign*.17F*back;
		}
		pitch+=.25F*(front-back);
	}

	private void attack(int move,float el,int tellTicks,int side,float t){
		float tell=Math.max(1,tellTicks),k=el-tell;
		float wind=smooth(el,0,tell*.76F);
		switch(move){
			case MojitoRules.DORMANT, MojitoRules.BED -> {
				float dream=beat(loop(t/89),.6F,.65F,.87F);
				headZ+=.08F*dream;
				u[0]+=.22F*dream* Mth.sin(t*1.05F);
				earZ+=.39F*dream;
				tailY+=.2F*dream*Mth.sin(t*.66F);
			}
			case MojitoRules.WATCH -> {
				float look=loop(t/124F);
				float cock=beat(look,.18F,.29F,.48F)-beat(look,.63F,.68F,.8F);
				headZ+=.27F*cock;
				neckX+=.075F*Mth.sin(t*.24F)-.14F*Math.abs(cock);
				earX-=.23F*Math.abs(cock);
				tailY+=Mth.sin(t*.65F)*(.3F+.21F*Math.abs(cock));
			}
			case MojitoRules.SWEEP -> {
				// The body coils first. On release the tip covers the same
				// six ticks as the swept sector on the server.
				float arc=(float)MojitoRules.blade(side,k)*Mth.DEG_TO_RAD;
				float coil=arc*wind;
				float pass=beat(k,-1,3,MojitoRules.SWEEP_TICKS+1);
				crouch(wind,.48F*wind,1.96F*coil);
				yaw+=coil*.29F;
				neckY+=.68F*coil;
				neckX+=.52F*wind+.19F*pass;
				headX-=.18F*wind;
				headZ-=.15F*coil;
				roll-=.11F*coil;
				earX-=.6F*pass;
				earZ+=.23F*wind;
				tailY-=.61F*coil;
				// A step past the planted paw opens his shoulders on the exit.
				foot(side>0?1:0,-5.8F,9.1F,pass);
			}
			case MojitoRules.CHOP -> {
				float gather=beat(el,0,tell*.29F,tell*.63F);
				float down=smooth(k,-2.9F,.7F);
				float rear=smooth(el,tell*.22F,tell*.76F)*(1-down);
				float pull=beat(k,2,5,7)+beat(k,7,10,14);
				crouch(gather+.84F*down,.73F*gather+.51F*rear,pull);
				pitch+=-1.01F*rear-.13F*pull;
				foot(0,-5.7F,5.3F,rear);
				foot(1,-3.4F,6.9F,rear);
				neckX+=-.45F*rear+1.56F*down-.23F*pull;
				headX+=-.32F*rear+.53F*down+.16F*pull;
				headZ+=.51F*rear+.06F*pull;
				yaw-=.24F*rear;
				neckY+=.22F*rear-.17F*pull;
				earX-=.57F*rear;
				earZ+=.42F*beat(k,-2,1,6);
				tailX-=.94F*rear;
			}
			case MojitoRules.CHASE -> {
				float chase=smooth(k,-1,3);
				stride(k*.143F,chase,false);
				neckY+=side*wind*(1.35F-.25F*chase);
				headZ+=side*.32F*wind;
				yaw+=side*.34F*wind;
				roll-=side*.26F*chase;
				neckX+=wind*(.28F+.15F*Mth.sin(k*.65F));
				tailY+=wind*(-1.05F*side+.52F*Mth.sin(t*1.47F));
				earZ+=.83F*chase;
				earX-=.61F*chase;
				uz[side>0?0:1]-=side*.27F*chase;
			}
			case MojitoRules.DIZZY -> {
				float a=el*.46F,sway=Mth.sin(a),steady=1-smooth(el,18,MojitoRules.DIZZY_TICKS);
				crouch(.62F,.36F,sway*3.8F*steady);
				roll+=sway*.24F*steady;
				yaw+=Mth.sin(a-.79F)*.32F*steady;
				neckY+=Mth.sin(a-1.6F)*.71F*steady;
				neckX+=.5F+.28F*Mth.sin(a-1.1F)*steady;
				headZ+=Mth.sin(a-2.2F)*.61F*steady;
				tailX-=.85F;
				jawX+=.32F;
				tongueX=.65F+.22F*sway;
				foot(0,-3,7.5F,beat(el,4,8,11));
				foot(1,-2,7,beat(el,11,16,19));
			}
			case MojitoRules.POUNCE -> {
				float p=Mth.clamp(k/MojitoRules.POUNCE_TICKS,0,1);
				float bow=wind*(1-smooth(k,-1,2));
				float launch=beat(k,-.5F,2,7);
				float glide=beat(p,0,.42F,1);
				float recoil=beat(p,.55F,.88F,1.14F);
				float land=smooth(p,.8F,1);
				crouch(bow+.88F*land,.89F*bow+.45F*land,0);
				float wiggle=Mth.sin(t*1.44F)*bow;
				yaw+=.12F*wiggle;
				tailY+=.71F*wiggle;
				pitch+=.17F*bow-.37F*launch+.25F*recoil;
				neckX+=.18F*bow-.15F*launch+.39F*land;
				headX-=.34F*bow;
				for(int i=0;i<2;i++){
					float flight=Math.max(glide,launch);
					u[i]=Mth.lerp(flight,u[i],-1.52F+.21F*i);
					l[i]=Mth.lerp(flight,l[i],.23F);
					foot(i,-6.5F+i,10.2F-i,recoil);
					u[i+2]=Mth.lerp(flight,u[i+2],1.23F-.24F*i);
					l[i+2]=Mth.lerp(flight,l[i+2],.14F);
					foot(i+2,-4.2F,8.8F,recoil);
				}
				earX-=1.18F*glide;
				tailX-=.82F*glide;
			}
			case MojitoRules.FETCH -> {
				float turn=smooth(k,-3,1),release=wind*(1-smooth(k,1,6));
				crouch(.72F*release,.25F*release,1.8F);
				float sling=(1-2*turn)*release;
				neckY-=sling*.99F;
				headZ+=sling*.39F;
				yaw-=sling*.33F;
				roll-=.18F*sling;
				neckX-=.15F*release;
				tailY+=.6F*sling;
				if(side==3){
					headZ+=.54F;
					neckX-=.36F;
					foot(0,-2.1F,6.4F,1);
					jawX+=.24F;
					tailY+=Mth.sin(t*1.03F)*.49F;
				}else if(side!=0){
					float run=smooth(k,0,5);
					stride(k*.113F,run,true);
					jawX+=.34F*run;
					tongueX+=.66F*run;
					neckX+=side==2?.41F*run:.12F*run;
				}
			}
			case MojitoRules.PRANCE -> {
				float p=loop(el/13);
				float left=beat(p,0,.25F,.5F),right=beat(p,.5F,.75F,1);
				foot(0,-6,5,left);
				foot(1,-6,5,right);
				foot(2,1.5F,11,right);
				foot(3,1.5F,11,left);
				pitch-=.18F;
				neckX-=.31F;
				roll+=.12F*(right-left);
				headZ-=.23F*(right-left);
				tailY+=Mth.sin(t*1.22F)*.8F;
				earZ+=.38F*(left+right);
			}
			case MojitoRules.DIG -> {
				float dig=smooth(k,-5,1),scoop=loop(k/(2*MojitoRules.DIG_EVERY));
				crouch(.75F*wind,.24F*wind,0);
				// Alternate paws so the flick finishes as each clod goes out.
				for(int i=0;i<2;i++){
					float p=loop(scoop+.5F*i);
					float curl=beat(p,.02F,.25F,.62F);
					float rip=smooth(p,.61F,.96F);
					foot(i,5.1F-13*smooth(p,.04F,.56F)+13*rip,10.2F-5*curl,.4F*wind+.6F*dig);
					uz[i]=(.14F+.23F*curl)*(i==0?-1:1);
				}
				neckX+=wind*(.54F+.14F*Mth.cos(scoop*4*Mth.PI));
				neckY+=wind*.31F*Mth.sin(scoop*Mth.TWO_PI);
				roll+=.16F*dig*Mth.sin(scoop*Mth.TWO_PI);
				earX+=.31F*wind;
				tailY+=.68F*Mth.sin(t*.92F)*wind;
			}
			case MojitoRules.SHAKE -> {
				float charge=wind*(1-smooth(k,-1,1));
				float wave=beat(k,-1,1.9F,9.5F),phase=k*2.12F;
				crouch(.68F*wind,.54F*wind,0);
				neckX+=.23F*charge;
				headZ+=(.075F*charge+.74F*wave)*Mth.sin(phase);
				neckY+=wave*.75F*Mth.sin(phase-.53F);
				roll+=wave*.29F*Mth.sin(phase-1.46F);
				yaw+=wave*.27F*Mth.sin(phase-2);
				earZ+=wave*1.2F*Math.abs(Mth.sin(phase-.83F));
				tailY+=wave*1.16F*Mth.sin(phase-2.91F);
			}
			case MojitoRules.HOWL -> {
				float pulse=k<0||k>=MojitoRules.HOWL_RINGS*MojitoRules.HOWL_EVERY?0:
					1-smooth(k%MojitoRules.HOWL_EVERY,0,9);
				crouch(0,wind,0);
				foot(2,-1.3F,4,wind);
				foot(3,-1.3F,4,wind);
				pitch-=.24F*wind+.07F*pulse;
				neckX-=.57F*wind+.19F*pulse;
				headX-=.77F*wind+.29F*pulse;
				earX-=.45F*wind;
				jawX+=.15F*wind+.39F*pulse;
				tailX-=.81F*wind;
				tailY+=.6F*wind;
			}
			case MojitoRules.BOLTS -> {
				float kick=k<0||k>=MojitoRules.BOLT_VOLLEYS*MojitoRules.BOLT_EVERY?0:
					1-smooth(k%MojitoRules.BOLT_EVERY,0,5);
				float s=(int)(k/MojitoRules.BOLT_EVERY)%2==0?1:-1;
				crouch(.46F*wind,.7F*wind,s*kick*2);
				neckX-=.34F*wind+.31F*kick;
				neckY+=s*.19F*kick;
				headZ+=s*.28F*kick;
				pitch-=.14F*kick;
				earZ+=.45F*wind+.28F*kick;
				tailX+=.49F*wind;
			}
			case MojitoRules.HOP -> {
				float p=Mth.clamp(el/MojitoRules.HOP_TICKS,0,1);
				float leap=beat(p,0,.42F,1);
				for(int i=0;i<4;i++){
					float wide=side*(i%2==0?1:-1);
					foot(i,(i<2?-4:1)+wide*2,6.8F+wide,leap);
					uz[i]=side*.42F*leap;
				}
				pitch+=(side==0?-.4F:.12F)*Mth.sin(p*Mth.TWO_PI);
				yaw-=side*.41F*leap;
				roll+=side*.32F*leap;
				headZ-=side*.38F*leap;
				earX-=.69F*leap;
				tailY-=side*.82F*leap;
			}
			case MojitoRules.RECOVER -> {
				float spent=smooth(el,0,4),pant=Mth.sin(el*1.16F);
				crouch(.55F*spent,.37F*spent,1);
				neckX+=spent*(.58F+.08F*pant);
				headX-=.22F*spent;
				jawX+=.34F*spent;
				tongueX+=spent*(.55F+.3F*pant);
				earX+=.29F*spent;
				tailX-=.55F*spent;
			}
			case MojitoRules.ZOOMIES -> {
				float bow=wind*(1-smooth(k,-1,2));
				foot(0,-12.6F,3.4F,bow);
				foot(1,-11.4F,4.6F,bow);
				pitch+=.54F*bow;
				neckX-=.27F*bow;
				yaw+=.16F*Mth.sin(t*1.44F)*bow;
				tailY+=.84F*Mth.sin(t*1.63F)*bow;
				earZ+=.52F*bow;
				// The two marked dash windows fall at 25 and 55 ticks into
				// the run. The paws slide forwards during the bark.
				float d=k<25||k>=25+2*MojitoRules.DASH_EVERY?-1:(k-25)%MojitoRules.DASH_EVERY;
				float brake=beat(d,-.8F,1.6F,MojitoRules.DASH_SKID+.5F);
				float run=smooth(k,0,3)*(1-brake);
				float dash=beat(d,MojitoRules.DASH_SKID-1,MojitoRules.DASH_SKID+1,
						MojitoRules.DASH_SKID+MojitoRules.DASH_TICKS);
				stride(k*.135F,run,true);
				roll-=.22F*run*(1-dash);
				headZ+=.17F*run;
				for(int i=0;i<2;i++){
					foot(i,-8.9F,9,brake);
					foot(i+2,2,5,brake);
				}
				pitch-=.39F*brake;
				headX+=.27F*brake;
				tailX-=.45F*brake;
				neckX+=.17F*dash;
				earX-=.32F*dash;
				jawX+=.26F*(brake+run);
				tongueX+=.79F*run;
			}
			case MojitoRules.FLOP -> {
				float drop=smooth(el,0,7),pant=Mth.sin(el*.89F);
				float bounce=beat(el,6,9,13);
				lying=drop;
				roll=1.55F*drop-.27F*bounce;
				for(int i=0;i<4;i++){
					u[i]=Mth.lerp(drop,u[i],i<2?-.6F+.29F*i:.34F+.16F*i);
					l[i]=Mth.lerp(drop,l[i],.26F)+bounce*.8F;
					uz[i]=-.24F*drop+(i==1?.52F*bounce:0);
				}
				neckX+=drop*(.31F+pant*.06F);
				neckY-=drop*.41F;
				headZ-=drop*.21F;
				jawX+=.28F*drop;
				tongueX+=drop*(.57F+.25F*pant);
				tailX-=drop*1.02F;
				tailY+=drop*(beat(loop(el/17),.05F,.18F,.45F)*.87F+.14F);
			}
			default->{}
		}
	}

	/** Sets the parts from the pose built: each leg's world angle turned into one from the body, and the head held against the neck. */
	private void apply(){
		body.xRot=pitch;body.zRot=roll;body.yRot=yaw;
		neck.xRot=neckX;neck.yRot=neckY;
		head.xRot=-neckX-pitch+headX;head.zRot=headZ;
		jaw.xRot=jawX;tongue.xRot=tongueX;
		earL.xRot=earR.xRot=earX;earL.zRot=-.1F-earZ;earR.zRot=.1F+earZ;
		tail.xRot=tailX;tail.yRot=tailY;
		for(int i=0;i<4;i++){legs[i].xRot=u[i]-pitch;legs[i].zRot=uz[i];shins[i].xRot=l[i];}
	}

	/**
	 * Project the belly, knees and paw boxes onto world down. Rolling into a
	 * turn changes which outside foot bears the load. During a leap the server
	 * provides the actual elevation and this only resolves the folded legs.
	 */
	private void ground(){
		float pitchSin=Mth.sin(body.xRot),pitchCos=Mth.cos(body.xRot);
		float rollSin=Mth.sin(body.zRot),rollCos=Mth.cos(body.zRot);
		float ax=rollSin*Mth.cos(body.yRot);
		float ay=(rollCos*pitchCos+rollSin*Mth.sin(body.yRot)*pitchSin)*body.yScale;
		float az=-rollCos*pitchSin+rollSin*Mth.sin(body.yRot)*pitchCos;
		float low=4.5F*(Math.abs(ax)+Math.abs(ay))+9*Math.abs(az);
		for(int i=0;i<4;i++){
			var leg=legs[i];
			float sr=Mth.sin(leg.zRot),cr=Mth.cos(leg.zRot);
			float ankleX=ax*cr+ay*sr,vertical=ay*cr-ax*sr;
			float hip=ax*leg.x+ay*leg.y+az*leg.z;
			float knee=hip+THIGH*(vertical*Mth.cos(leg.xRot)+az*Mth.sin(leg.xRot));
			float a=leg.xRot+shins[i].xRot;
			float across=az*Mth.cos(a)-vertical*Mth.sin(a);
			float down=vertical*Mth.cos(a)+az*Mth.sin(a);
			float toe=knee+Math.max(FOOT*down,6*down)+Math.abs(ankleX)*2+Math.max(-2.5F*across,1.5F*across);
			low=Math.max(low,Math.max(knee+1.52F,toe));
		}
		body.y=24-low;
	}

	/** A blow he takes: he flinches, head tossed up and ears flung back, his body jolted. */
	private void hurt(MojitoRenderState s){
		if(s.hurt<=0||s.deathTime>0)return;
		float k=s.hurt*s.hurt;
		neck.xRot-=.25F*k;head.xRot-=.1F*k;body.zRot+=Mth.sin(s.hurt*18)*.04F*k;earL.xRot-=.5F*k;earR.xRot-=.5F*k;
		body.xRot-=.07F*k;tail.xRot+=.5F*k;topknot.xRot+=.3F*k;pom.xRot+=.4F*k;jaw.xRot+=.2F*k;
		for(int i=0;i<4;i++){legs[i].zRot+=(i%2==0?-1:1)*.1F*k;shins[i].xRot+=.18F*k;}
		body.y+=1.2F*k;
	}

	/** Dying: his legs buckle under him and he sinks onto his belly, then rolls onto his side, legs gone slack, the sword still held. */
	private void die(MojitoRenderState s){
		if(s.deathTime<=0)return;
		float buckle=smooth(s.deathTime,0,7),fall=smooth(s.deathTime,6,18);
		body.xRot=Mth.lerp(buckle,body.xRot,.05F);body.yRot*=1-buckle;
		body.zRot=Mth.lerp(fall,Mth.lerp(buckle,body.zRot,0),1.45F);
		for(int i=0;i<4;i++){
			legs[i].xRot=Mth.lerp(fall,Mth.lerp(buckle,legs[i].xRot,-1.2F),-.3F+.15F*i);
			shins[i].xRot=Mth.lerp(fall,Mth.lerp(buckle,shins[i].xRot,2.4F),.4F);
			legs[i].zRot=Mth.lerp(fall,legs[i].zRot,-.25F);
		}
		neck.xRot=Mth.lerp(buckle,neck.xRot,.9F);neck.yRot=Mth.lerp(fall,neck.yRot*(1-buckle),.25F);
		head.xRot=Mth.lerp(fall,Mth.lerp(buckle,head.xRot,-.6F),-.2F);
		tail.xRot=Mth.lerp(buckle,tail.xRot,-1.5F);tongue.xRot=Mth.lerp(fall,tongue.xRot,.5F);
		topknot.zRot=Mth.lerp(fall,topknot.zRot,.4F);pom.xRot=Mth.lerp(buckle,pom.xRot,.9F);
		earL.zRot=Mth.lerp(fall,earL.zRot,-1.2F);earR.zRot=Mth.lerp(fall,earR.zRot,1.2F);
	}

	/**
	 * What shows besides the dog: the sword in his mouth from the moment he takes it up (lying in the grass until then) and out of it
	 * while thrown, whirling flat through the air where it flies or lying where it fell; his tongue once his head is up; and through
	 * the bolts the magic swelling at each side, pulsing with each volley and gone after the last.
	 */
	private void props(MojitoRenderState s){
		boolean held=s.rise>=GRAB;
		sword.visible=held&&!s.thrown;fallen.visible=!held||s.thrown;
		if(s.thrown){
			// The blade's middle (13 out along it from the grip) put where the sword is, turned about it.
			float a=s.side==2?.6F:s.ageInTicks*.9F;
			fallen.x=s.swordX+13*Mth.cos(a);fallen.y=s.swordY;fallen.z=s.swordZ-13*Mth.sin(a);
			fallen.xRot=Mth.HALF_PI;fallen.yRot=a;fallen.zRot=0;
		}
		tongue.visible=s.rise>.2F;
		float size=0;
		if(s.move==MojitoRules.BOLTS&&s.deathTime<=0){
			float tell=Math.max(1,s.tell),el=s.elapsed,end=tell+MojitoRules.BOLT_VOLLEYS*MojitoRules.BOLT_EVERY;
			float since=el>tell?(el-tell)%MojitoRules.BOLT_EVERY:99;
			size=ramp(el,0,tell)*(1-smooth(el,end-2,end+4))*(1+.35F*Math.max(0,1-since/3));
		}
		for(ModelPart orb:new ModelPart[]{orbL,orbR}){
			orb.visible=size>.03F;
			orb.xScale=orb.yScale=orb.zScale=size;
			orb.yRot=s.ageInTicks*.25F;orb.xRot=s.ageInTicks*.17F;
			float side=orb==orbL?1:-1;
			float a=s.elapsed*.33F+side*.7F;
			orb.x=side*(13+Mth.cos(a)*2+3*size);
			orb.y=-4-size*3.5F+Mth.sin(a)*2.5F;
			orb.z=-4-7*Math.max(0,size-1);
		}
	}
}
