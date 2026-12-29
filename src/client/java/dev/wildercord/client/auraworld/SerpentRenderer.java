package dev.wildercord.client.auraworld;

import dev.wildercord.Wildercord;
import dev.wildercord.client.render.BeastRig;
import dev.wildercord.client.compat.RenderCompat;
import dev.wildercord.client.trials.BedrockGeoRig;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import dev.wildercord.aura.world.RootcoilSerpent;
import dev.wildercord.aura.world.SerpentRules;
import dev.wildercord.aura.world.Canopy;
import dev.wildercord.aura.world.SerpentSpine;
import dev.wildercord.client.compat.CullableEntityRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Draws the Rootcoil Serpent as one long scaled tube along its spine, with a hinged hood on the front joint. Coiled, uncoiling
 * and recoiling it follows {@link SerpentSpine}'s scripted paths round its trunk; awake, the reared neck is posed from its
 * facing and the rest of the body trails after it, lying along the ground (or floating on the water) and sliding off the
 * tree when nothing holds it up.
 */
public final class SerpentRenderer extends CullableEntityRenderer<RootcoilSerpent,SerpentRenderState> {
    private static final Identifier SKIN=Wildercord.id("textures/entity/overhaul/forest_scales.png");
    private final BeastRig head=new BeastRig("rootcoil_serpent");
    private final Foliage leaves=new Foliage("leaf"), blooms=new Foliage("bloom");
	/** Texture size, the ring's sides, and how much wider than tall the body is. */
    static final float TEX_W=128,TEX_H=64;
	private static final int SIDES=8, NECK_END=SerpentSpine.neckJoints();
	private static final double[] COS=new double[SIDES+1],SIN=new double[SIDES+1];
	static{for(int k=0;k<=SIDES;k++){COS[k]=Math.cos(Math.PI*2*k/SIDES);SIN[k]=Math.sin(Math.PI*2*k/SIDES);}}
	/** The tube's ring points and normals, x y z per point, reused frame to frame on the render thread. */
	private static float[] rings=new float[0],normals=new float[0];
	private static final double WIDE=1.15,TALL=0.9;
	/** How many ticks of a recoil it takes to settle from where the body lay into the climb. */
	private static final float SETTLE=12.5F;
	/** How fast an unsupported joint drops, in blocks a tick. */
	private static final double FALL=0.5;
	/** How fast the body eases toward each pose, per tick: four fifths of the way in one, so a bite still snaps. */
	private static final double EASE=1.6;

	/** Each serpent's trailing body, in world positions; kept between frames since the trail has memory. */
	private final Map<RootcoilSerpent,Trail> trails=new WeakHashMap<>();
	private static final class Trail{double[][] joints,neck;double time=Double.NaN,pitch=Double.NaN,jaw,hood;}

	public SerpentRenderer(EntityRendererProvider.Context context){super(context);shadowRadius=2.2F;}

	@Override public SerpentRenderState createRenderState(){return new SerpentRenderState();}
	@Override protected AABB cullingBounds(RootcoilSerpent serpent,float partial){
		return serpent.getBoundingBox().minmax(AABB.ofSize(serpent.trunk().add(0,4,0),8,10,8)).inflate(SerpentSpine.LENGTH*.6);
	}

	@Override public void extractRenderState(RootcoilSerpent serpent,SerpentRenderState state,float partial){
		super.extractRenderState(serpent,state,partial);
		Level level=serpent.level();
		int move=serpent.move();float elapsed=serpent.elapsed(partial);double time=level.getGameTime()+partial;
		Vec3 foot=serpent.trunk();double[] trunk={foot.x,foot.y,foot.z};float rest=serpent.rest();
		double[][] world;
		Trail trail=trails.get(serpent);
		if(SerpentRules.scripted(move)){
			double[][] local=move==SerpentRules.DORMANT?SerpentSpine.coiled():SerpentSpine.uncoil(SerpentRules.uncoil(move,elapsed),landing(serpent));
			world=place(local,rest,trunk);
			if(move==SerpentRules.RECOIL && trail!=null && trail.joints!=null && elapsed<SETTLE)
				world=SerpentSpine.blend(trail.joints,world,Mth.clamp(elapsed/SETTLE,0,1));
			else if(move==SerpentRules.DORMANT)trails.remove(serpent);
			else if(move==SerpentRules.UNCOIL){
				if(trail==null)trails.put(serpent,trail=new Trail());
				trail.joints=copy(world);trail.time=Double.NaN;
			}
		}else{
			if(trail==null)trails.put(serpent,trail=new Trail());
			if(trail.joints==null)trail.joints=place(SerpentSpine.uncoil(1,landing(serpent)),rest,trunk);
			world=fight(serpent,trail,partial,time);
		}
		double ox=state.x,oy=state.y,oz=state.z;
		state.joints=new float[world.length*3];state.lights=new int[world.length];
		var at=new BlockPos.MutableBlockPos();
		for(int i=0;i<world.length;i++){
			state.joints[i*3]=(float)(world[i][0]-ox);state.joints[i*3+1]=(float)(world[i][1]-oy);state.joints[i*3+2]=(float)(world[i][2]-oz);
			state.lights[i]=LightCoordsUtil.getLightCoords(level,at.set(world[i][0],world[i][1]+.3,world[i][2]));
		}
		if(SerpentRules.scripted(move)){
			double x=world[0][0]-world[1][0],y=world[0][1]-world[1][1],z=world[0][2]-world[1][2],l=Math.max(1e-6,Math.sqrt(x*x+y*y+z*z));
			state.headX=(float)(x/l);state.headY=(float)(y/l);state.headZ=(float)(z/l);
		}else{
			float yaw=(float)Math.toRadians(serpent.getYHeadRot()),pitch=(float)Math.toRadians(trail.pitch);
			state.headX=-Mth.sin(yaw)*Mth.cos(pitch);state.headY=-Mth.sin(pitch);state.headZ=Mth.cos(yaw)*Mth.cos(pitch);
		}
		// The jaw parts as it wakes and hisses at the end of its uncoil, and hangs a little open while it hunts.
		state.jaw=move==SerpentRules.UNCOIL?Mth.clamp((elapsed-30)/8,0,1)*Mth.clamp((SerpentRules.UNCOIL_TICKS+4-elapsed)/6,0,1)
			:SerpentRules.scripted(move)?0:(float)trail.jaw;
		state.hood=SerpentRules.scripted(move)?0:(float)trail.hood;
		state.hurt=serpent.hurtTime>0 || serpent.deathTime>0;
		state.move=move;
	}

	/** The landing, in the trunk frame. */
	private static double[] landing(RootcoilSerpent serpent){
		var at=Vec3.atBottomCenterOf(serpent.landing()).subtract(serpent.trunk());
		return SerpentSpine.fromWorld(new double[]{at.x,at.y,at.z},serpent.rest());
	}

	private static double[][] place(double[][] local,float yaw,double[] origin){
		double[][] out=new double[local.length][];
		for(int i=0;i<local.length;i++){double[] w=SerpentSpine.toWorld(local[i],yaw);out[i]=new double[]{w[0]+origin[0],w[1]+origin[1],w[2]+origin[2]};}
		return out;
	}

	private static double[][] copy(double[][] joints){
		double[][] out=new double[joints.length][];
		for(int i=0;i<joints.length;i++)out[i]=joints[i].clone();
		return out;
	}

	/**
	 * The awake body: the neck eased toward the pose of whatever it is doing, weaving as it moves, and the rest trailing after it;
	 * wound round whoever it squeezes, or gathered up and slammed down in front of it.
	 */
	private static double[][] fight(RootcoilSerpent serpent,Trail trail,float partial,double time){
		Level level=serpent.level();
		float yaw=Mth.rotLerp(partial,serpent.yBodyRotO,serpent.yBodyRot);
		double ex=Mth.lerp(partial,serpent.xo,serpent.getX()),ey=Mth.lerp(partial,serpent.yo,serpent.getY()),ez=Mth.lerp(partial,serpent.zo,serpent.getZ());
		double dt=Double.isNaN(trail.time)?0:Mth.clamp(time-trail.time,0,2);trail.time=time;
		int move=serpent.move(),tell=serpent.tell();float el=serpent.elapsed(partial);
		var pose=SerpentSpine.pose(move,el,tell,serpent.side());
		double ease=1-Math.exp(-EASE*dt);
		if(trail.neck==null)trail.neck=copy(pose.neck());
		else for(int k=0;k<trail.neck.length;k++)trail.neck[k]=SerpentSpine.blend(new double[][]{trail.neck[k]},new double[][]{pose.neck()[k]},ease)[0];
		double look=Double.isNaN(pose.pitch())?serpent.getXRot(partial):pose.pitch();
		trail.pitch=Double.isNaN(trail.pitch)?look:trail.pitch+(look-trail.pitch)*ease;
		trail.jaw+=(pose.jaw()-trail.jaw)*Math.min(1,ease*1.5);
		// Its hood spreads as it rears to spray, and as it towers to rouse.
		boolean spread=move==SerpentRules.ORCHID || move==SerpentRules.ARBOR || move==SerpentRules.RAINFOIL ||
			move==SerpentRules.HOOD_SPRAY || move==SerpentRules.DIVE && tell==SerpentRules.ROUSE_TELL && el<tell+4;
		trail.hood+=((spread?1:0)-trail.hood)*Math.min(1,ease*1.2);
		double[][] neck=SerpentSpine.neck(trail.neck);
		double weave=Math.sin(serpent.walkAnimation.position(partial)*.6)*.45*Math.min(1,serpent.walkAnimation.speed(partial)*3);
		double[][] joints=trail.joints;
		// The neck bends round from its base toward where the head looks, so the head never turns off the end of it.
		float turn=Mth.wrapDegrees(Mth.rotLerp(partial,serpent.yHeadRotO,serpent.yHeadRot)-yaw);
		double[] base=neck[neck.length-1],root=SerpentSpine.toWorld(base,yaw);
		for(int i=0;i<neck.length;i++){
			double[] p=neck[i].clone();p[0]+=weave*i/(neck.length-1);
			double[] w=SerpentSpine.toWorld(new double[]{p[0]-base[0],p[1]-base[1],p[2]-base[2]},yaw+turn*(1-i/(float)(neck.length-1)));
			joints[i]=new double[]{w[0]+root[0]+ex,w[1]+root[1]+ey,w[2]+root[2]+ez};
		}
		for(int i=neck.length;i<joints.length;i++){
			double[] lead=joints[i-1],cur=joints[i];
			double dx=cur[0]-lead[0],dy=cur[1]-lead[1],dz=cur[2]-lead[2],l=Math.sqrt(dx*dx+dy*dy+dz*dz);
			if(l<1e-6){dx=0;dy=0;dz=-1;l=1;}
			double x=lead[0]+dx/l*SerpentSpine.SEG,y=lead[1]+dy/l*SerpentSpine.SEG,z=lead[2]+dz/l*SerpentSpine.SEG;
			double floor=ground(level,x,y,z),lie=SerpentSpine.radius(i)*TALL;
			if(Double.isNaN(floor))y-=FALL*dt;
			else y=y<floor+lie?floor+lie:Math.max(floor+lie,y-FALL*dt);
			joints[i]=new double[]{x,y,z};
		}
		if(Canopy.of(move,tell)!=null)shape(joints,neck.length-1,SerpentSpine.canopy(move,el,tell),yaw,ex,ey,ez,ease);
		else if(move==SerpentRules.SQUEEZE)shape(joints,neck.length-1,SerpentSpine.wrap(),yaw,ex,ey,ez,ease);
		else if(move==SerpentRules.TAIL_SLAM)shape(joints,neck.length-1,SerpentSpine.slam(el,tell),yaw,ex,ey,ez,ease);
		// The sweep eases into its coil through the tell, then the tail goes round with no lag behind the blow.
		else if(move==SerpentRules.TAIL_SWEEP)shape(joints,neck.length-1,SerpentSpine.sweep(el,tell,serpent.side()),yaw,ex,ey,ez,el>=tell?1:ease);
		return joints;
	}

	/** Eases the joints from {@code start} on toward a shape in the body frame, whose first point is the joint at {@code start}. */
	private static void shape(double[][] joints,int start,double[][] local,float yaw,double ex,double ey,double ez,double ease){
		for(int j=1;j<local.length && start+j<joints.length;j++){
			double[] w=SerpentSpine.toWorld(local[j],yaw),cur=joints[start+j];
			// Nothing of it goes below the island it lies on.
			double y=Math.max(ey+SerpentSpine.radius(start+j)*TALL,w[1]+ey);
			joints[start+j]=new double[]{cur[0]+(w[0]+ex-cur[0])*ease,cur[1]+(y-cur[1])*ease,cur[2]+(w[2]+ez-cur[2])*ease};
		}
	}

	/** The top of whatever holds a joint up, from a block above it to three below: ground, or the water's surface. */
	private static double ground(Level level,double x,double y,double z){
		var at=new BlockPos.MutableBlockPos();
		for(int by=Mth.floor(y+1);by>=Mth.floor(y-3);by--){
			at.set(Mth.floor(x),by,Mth.floor(z));
			var fluid=level.getFluidState(at);
			if(fluid.is(FluidTags.WATER))return by+fluid.getHeight(level,at);
			var shape=level.getBlockState(at).getCollisionShape(level,at);
			if(!shape.isEmpty())return by+shape.max(Direction.Axis.Y);
		}
		return Double.NaN;
	}

	@Override public void submit(SerpentRenderState state,PoseStack poseStack,SubmitNodeCollector collector,CameraRenderState camera){
		super.submit(state,poseStack,collector,camera);
		if(state.isInvisible || state.joints.length<6)return;
		int overlay=OverlayTexture.pack(OverlayTexture.u(0),OverlayTexture.v(state.hurt));
        float[][] sides=frames(state.joints,state.joints.length/3);
        if(!SerpentRules.scripted(state.move))liftNeck(state,sides);
        collector.order(0).submitCustomGeometry(poseStack,RenderTypes.entityCutout(SKIN),
            (pose,buffer)->body(state,sides,pose,buffer,overlay));
        leaves.submit(state,sides,poseStack,collector,overlay,false);
        blooms.submit(state,sides,poseStack,collector,overlay,true);

        poseStack.pushPose();
        poseStack.translate(state.joints[0],state.joints[1],state.joints[2]);
        float yaw=(float)Math.atan2(-state.headX,-state.headZ);
        float pitch=(float)Math.asin(Mth.clamp(state.headY,-1,1));
        RenderCompat.rotate(poseStack,new Quaternionf().rotationYXZ(yaw,pitch,0));
        String clip=switch(state.move) {
            case SerpentRules.DORMANT, SerpentRules.RECOIL -> "sleep";
            case SerpentRules.STRIKE, SerpentRules.TAIL_SWEEP, SerpentRules.FORK -> "lash";
            case SerpentRules.LUNGE, SerpentRules.TAIL_SLAM -> "pin";
            case SerpentRules.CONSTRICT, SerpentRules.SQUEEZE, SerpentRules.BOA -> "grasp";
            case SerpentRules.HOOD_SPRAY, SerpentRules.RAINFOIL -> "spray";
            case SerpentRules.ARBOR, SerpentRules.ORCHID, SerpentRules.ROOT_LINE, SerpentRules.RING_COIL, SerpentRules.UNCOIL, SerpentRules.BURST -> "crown";
            case SerpentRules.SUBMERGED, SerpentRules.DIVE -> state.hood>.46F?"spray":"plough";
            case SerpentRules.RECOVER, SerpentRules.SPRAWLED, SerpentRules.BURIED -> "wilt";
            default -> "watch";
        };
        boolean asleep=state.move==SerpentRules.DORMANT;
        float amount=asleep?.88F:state.move==SerpentRules.WATCH?.47F:.87F+state.hood*.13F;
        var jaws=new BeastRig.Action(clip,state.jaw,amount);
        head.submit(poseStack,collector,state.lights[0],180,1.11F,state.hurt,!asleep,
            state.ageInTicks,jaws,asleep?.27F:.68F,asleep?.21F:1);
        poseStack.popPose();
    }

    /** A raised cobra shows its belly straight ahead. Parallel transport
     * from the tail alone gives a random roll when the body is wrapped
     * around a tree. Ease the neck frame toward the hood on the way up. */
    static void liftNeck(SerpentRenderState state,float[][] sides) {
        float[] joints=state.joints;
        int stop=Math.min(sides.length-1,NECK_END);
        for(int i=0;i<stop;i++){
            int a=Math.max(0,i-1)*3,b=i*3+3;
            float[] t=norm(joints[a]-joints[b],joints[a+1]-joints[b+1],joints[a+2]-joints[b+2]);
            if(t==null || t[1]<.16F)continue;
            var s=sides[i];
            float ux=s[1]*t[2]-s[2]*t[1],uy=s[2]*t[0]-s[0]*t[2],uz=s[0]*t[1]-s[1]*t[0];
            float across=-state.headZ*s[0]+state.headX*s[2];
            float along=-state.headZ*ux+state.headX*uz;
            float weight=Math.min(1,(stop-i)/3F)*Math.min(1,(t[1]-.16F)*1.94F);
            float angle=(float)Math.atan2(along,across)*weight;
            float sn=Mth.sin(angle),cs=Mth.cos(angle);
            sides[i]=new float[]{cs*s[0]+sn*ux,cs*s[1]+sn*uy,cs*s[2]+sn*uz};
        }
    }

    /** Keep each whorl rigid and carry the frame along the spine. Submit
     * all scales together, including the belly on a vertical neck. The
     * tube below them is continuous through the coils and tail wrap. */
    private static final class Foliage {
        // The first hibiscus sits outside the drawn neck. The others
        // turn toward either bank of the snake, clear of its belly.
        private static float blossom(int joint) {
            return switch(joint) {
                case 4 -> -.99F;
                case 10 -> .76F;
                case 15 -> -.62F;
                case 21 -> .33F;
                case 27 -> -.91F;
                case 31 -> .74F;
                default -> 0;
            };
        }
        private final Identifier geo,animation,texture;
        private BedrockGeoRig mesh;

        Foliage(String name) {
            String stem="entity/overhaul/rootcoil_"+name;
            geo=Wildercord.id("models/"+stem+".geo.json");
            animation=Wildercord.id("animations/"+stem+".animation.json");
            texture=Wildercord.id("textures/"+stem+".png");
        }

        void submit(SerpentRenderState state,float[][] across,PoseStack stack,
                    SubmitNodeCollector collector,int overlay,boolean bloom) {
            if(mesh==null)mesh=BedrockGeoRig.load(geo,animation);
            var rig=mesh;
            collector.order(0).submitCustomGeometry(stack,RenderTypes.entityCutout(texture),(pose,out)->{
                var local=new PoseStack();
                var basis=new Matrix3f();
                var facing=new Quaternionf();
                var joints=state.joints;
                int n=across.length;
                for(int i=2;i<n-1;i++){
                    float angle=bloom?blossom(i):((i&1)==0?.062F:-.062F);
                    if(bloom && angle==0)continue;
                    int a=i*3-3,b=i*3+3;
                    float[] t=norm(joints[a]-joints[b],joints[a+1]-joints[b+1],joints[a+2]-joints[b+2]);
                    if(t==null)continue;
                    float[] s=across[i];
                    basis.set(s[0],s[1],s[2],
                        s[1]*t[2]-s[2]*t[1],s[2]*t[0]-s[0]*t[2],s[0]*t[1]-s[1]*t[0],
                        -t[0],-t[1],-t[2]);
                    facing.setFromNormalized(basis);
                    facing.rotateZ(angle);
                    local.last().set(pose);
                    local.translate(joints[i*3],joints[i*3+1],joints[i*3+2]);
                    RenderCompat.rotate(local,facing);
                    float size=(float)SerpentSpine.radius(i)/14;
                    float depth=bloom?size:Math.max(.028F,Math.min(.073F,size*1.2F));
                    local.scale(size,size,depth);
                    rig.poseAndSubmit("",0,null,0,0,local,out,state.lights[i],overlay,0xffffffff);
                }
            });
        }
    }

	/** The tube: a flattened ring round each joint, joined to the next. Columns of the band run round the ring, dorsal at a quarter. */
    static void body(SerpentRenderState state,float[][] sides,PoseStack.Pose pose,VertexConsumer buffer,int overlay){
		int n=state.joints.length/3;
		int size=n*(SIDES+1)*3;
		if(rings.length<size){rings=new float[size];normals=new float[size];}
		for(int i=0;i<n;i++){
			int a=Math.max(0,i-1),b=Math.min(n-1,i+1);
			float[] t=norm(state.joints[a*3]-state.joints[b*3],state.joints[a*3+1]-state.joints[b*3+1],state.joints[a*3+2]-state.joints[b*3+2]);
			if(t==null)t=new float[]{0,0,1};
			float[] s=sides[i];
			float[] u={s[1]*t[2]-s[2]*t[1],s[2]*t[0]-s[0]*t[2],s[0]*t[1]-s[1]*t[0]};
			double r=SerpentSpine.radius(i);
			for(int k=0;k<=SIDES;k++){
				double c=COS[k],sn=SIN[k];
				float ox=(float)(s[0]*c*r*WIDE+u[0]*sn*r*TALL),oy=(float)(s[1]*c*r*WIDE+u[1]*sn*r*TALL),oz=(float)(s[2]*c*r*WIDE+u[2]*sn*r*TALL);
				int at=(i*(SIDES+1)+k)*3;
				rings[at]=state.joints[i*3]+ox;rings[at+1]=state.joints[i*3+1]+oy;rings[at+2]=state.joints[i*3+2]+oz;
				float nx=(float)(s[0]*c+u[0]*sn),ny=(float)(s[1]*c+u[1]*sn),nz=(float)(s[2]*c+u[2]*sn),l=(float)Math.sqrt(nx*nx+ny*ny+nz*nz);
				if(l<1e-6F){normals[at]=u[0];normals[at+1]=u[1];normals[at+2]=u[2];}else{normals[at]=nx/l;normals[at+1]=ny/l;normals[at+2]=nz/l;}
			}
		}
		for(int i=0;i<n-1;i++){
			float v0=(i%4)*16/TEX_H,v1=v0+16/TEX_H;
            for(int k=0;k<SIDES;k++){
                float u0=k*16/TEX_W,u1=(k+1)*16/TEX_W;
                // The tangent faces the head, so the next joint is at
                // -t. Increase angle first: (s x t) x (-t) = s.
                vertex(buffer,pose,(i*(SIDES+1)+k)*3,u0,v0,overlay,state.lights[i]);
                vertex(buffer,pose,(i*(SIDES+1)+k+1)*3,u1,v0,overlay,state.lights[i]);
                vertex(buffer,pose,((i+1)*(SIDES+1)+k+1)*3,u1,v1,overlay,state.lights[i+1]);
                vertex(buffer,pose,((i+1)*(SIDES+1)+k)*3,u0,v1,overlay,state.lights[i+1]);
			}
		}
	}

    /** Transport the side from the tail through steep bends. Re-seat
     * the body on a shallow slope so a twist round the tree cannot
     * leave the entire coil resting on its leaves. The raised neck
     * keeps its own head-relative frame, even at a vertical tangent. */
    static float[][] frames(float[] joints,int n){
        float[][] sides=new float[n][];
        float[] carried=null;
        for(int i=n-1;i>=0;i--){
            int a=Math.max(0,i-1)*3,b=Math.min(n-1,i+1)*3;
            float[] t=norm(joints[a]-joints[b],joints[a+1]-joints[b+1],joints[a+2]-joints[b+2]);
            if(t==null)t=new float[]{0,0,1};
            float[] s=null;
            if(carried!=null){
                float d=carried[0]*t[0]+carried[1]*t[1]+carried[2]*t[2];
                s=norm(carried[0]-d*t[0],carried[1]-d*t[1],carried[2]-d*t[2]);
            }
            float slope=Math.abs(t[1]);
            if(s==null || i>=NECK_END && slope<=.33F){
                s=norm(-t[2],0,t[0]);
                if(s==null)s=new float[]{1,0,0};
            }else if(i>=NECK_END && slope<.79F){
                float w=(.79F-slope)/.46F;
                w=w*w*(3-2*w);
                float ux=s[1]*t[2]-s[2]*t[1],uy=s[2]*t[0]-s[0]*t[2],uz=s[0]*t[1]-s[1]*t[0];
                // Signed roll about t. Arc interpolation keeps the
                // cross section full even when the normals oppose.
                double angle=Math.atan2(uz*t[0]-ux*t[2],uy)*w;
                float sn=(float)Math.sin(angle),cs=(float)Math.cos(angle);
                s=new float[]{cs*s[0]+sn*ux,cs*s[1]+sn*uy,cs*s[2]+sn*uz};
            }
            sides[i]=carried=s;
        }
        return sides;
    }

	private static void vertex(VertexConsumer buffer,PoseStack.Pose pose,int at,float u,float v,int overlay,int light){
		buffer.addVertex(pose,rings[at],rings[at+1],rings[at+2]).setColor(0xFFFFFFFF).setUv(u,v).setOverlay(overlay).setLight(light).setNormal(pose,normals[at],normals[at+1],normals[at+2]);
	}

	static float[] norm(float x,float y,float z){
		float l=(float)Math.sqrt(x*x+y*y+z*z);return l<1e-6F?null:new float[]{x/l,y/l,z/l};
	}
}
