package dev.wildercord.client.auraworld;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;

/**
 * The Rootcoil Serpent's head, built in its own frame on the front joint: +F along the snout, +U up, +S to one side. A skull,
 * a snout, heavy brows, horns swept back, fangs, a jaw hinged under the skull that drops as it hisses, and a hood behind the
 * skull that spreads out to either side as it rears to spray. Each box takes the
 * vanilla cube layout from its corner of the skin (laid out by {@code tools/serpent_art.py}); sizes are in sixteenths.
 */
final class SerpentHead {
	/** Blocks to a sixteenth of the head: nearly twice a block model's, so its skull is wider than a player's shoulders. */
	static final float SCALE=1.8F/16;
	private final float[] o,f,u,s;
	private final float jaw,hood;
	private final float[][] corners = new float[8][3];

	SerpentHead(SerpentRenderState state){
		o=new float[]{state.joints[0],state.joints[1],state.joints[2]};
		float[] fw=SerpentRenderer.norm(state.headX,state.headY,state.headZ);f=fw==null?new float[]{0,0,1}:fw;
		float[] side=SerpentRenderer.norm(f[2],0,-f[0]);s=side==null?new float[]{1,0,0}:side;
		u=new float[]{f[1]*s[2]-f[2]*s[1],f[2]*s[0]-f[0]*s[2],f[0]*s[1]-f[1]*s[0]};
		jaw=state.jaw;hood=state.hood;
	}

	void skin(PoseStack.Pose pose,VertexConsumer buffer,int overlay,int light){
		box(pose,buffer,overlay,light,0,1,9,12,8,14,64,0,0);                   // skull
		box(pose,buffer,overlay,light,0,0,20,8,5,8,64,22,0);                   // snout
		for(int side=-1;side<=1;side+=2){
			box(pose,buffer,overlay,light,side*5,5.5F,12,4,2,6,96,32,0);        // brow
			box(pose,buffer,overlay,light,side*5,5.5F,2,2,2,8,96,22,.35F);      // horn, swept back and up
			box(pose,buffer,overlay,light,side*2.5F,-4,23,1,3,1,120,0,0);       // fang
		}
		// Staggered crown quills fold back against the spine during the chase.
        for(int side=-1;side<=1;side+=2) {
            box(pose,buffer,overlay,light,side*4,7+hood,5,2,2,8,96,22,.7F+.3F*hood);
            box(pose,buffer,overlay,light,side*7,4,6,2,2,8,96,22,.38F+.4F*hood);
            box(pose,buffer,overlay,light,side*3.6F,-3,19,1,3,1,120,0,0);
        }
        // The hood, folded away behind the skull until it spreads.
		if(hood>.02F)for(int side=-1;side<=1;side+=2)
			box(pose,buffer,overlay,light,side*(5.5F+4*hood),2,3,1+8*hood,4+8*hood,1.5F,64,0,0);
		// Broad brow plates and folded hood fans. The same local basis follows
		// the moving spine, even when the nose is looking almost straight down.
		box(pose,buffer,overlay,light,0,5.75F,10.4F,8,2.57F,10.84F,128,32,.06F);
		box(pose,buffer,overlay,light,0,7.44F,11,4.71F,1.66F,7.36F,256,32,.11F);
		box(pose,buffer,overlay,light,0,7.85F,11,2.76F,2.01F,4.47F,128,96,.11F);
		box(pose,buffer,overlay,light,0,2.27F,19.46F,4.65F,2.67F,9.21F,128,64,.24F);
		box(pose,buffer,overlay,light,0,0,24,7.85F,3.11F,1.66F,128,32,0);
		for(int side=-1;side<=1;side+=2){
			box(pose,buffer,overlay,light,side*4.62F,3.3F,15.8F,3.45F,2.44F,2.33F,256,0,.11F);
			box(pose,buffer,overlay,light,side*4.72F,5.41F,13.84F,4.68F,2.42F,7.94F,256,32,.23F);
			box(pose,buffer,overlay,light,side*4.68F,6.8F,12.73F,2.2F,1.32F,6.14F,128,32,.23F);
			box(pose,buffer,overlay,light,side*2.38F,.42F,24.91F,1.26F,.93F,.57F,256,0,0);
			box(pose,buffer,overlay,light,side*3.62F,-2.91F,22.63F,1.57F,4.73F,1.48F,256,64,-.22F);
			box(pose,buffer,overlay,light,side*3.62F,-5.66F,22.11F,.91F,2.19F,.95F,256,64,-.22F);
			for(int i=0;i<4;i++){
				float x=side*(6.24F+i*1.3F+hood*(1.47F+i*1.22F));
				float y=3.54F-i*1.86F+hood*(4.14F-i*.88F);
				float pitch=.97F-.28F*i+hood*.16F;
				box(pose,buffer,overlay,light,x,y,5-i*1.66F,3.12F+hood,2.94F,12-i,128,i%2==0?32:64,pitch);
				box(pose,buffer,overlay,light,x,y+1.34F,5.44F-i*1.66F,1.37F,1.54F,12-i,256,32,pitch);
				box(pose,buffer,overlay,light,x,y-3,9-i*1.66F,2.65F,1.23F,3.64F,256,64,pitch);
			}
			// Inside of the jaw shares its existing hinge and opening angle.
			box(pose,buffer,overlay,light,side*4.26F,-4.19F,13,2.14F,3.64F,17.75F,128,32,jaw*.75F,0,-3,3);
			box(pose,buffer,overlay,light,side*4.42F,-6.08F,12,1.94F,.94F,16.25F,256,32,jaw*.75F,0,-3,3);
		}
		// The jaw, hinged under the back of the skull.
		box(pose,buffer,overlay,light,0,-4.5F,12,10,3,20,64,40,jaw*.75F,0,-3,3);
	}

	void eyes(PoseStack.Pose pose,VertexConsumer buffer,int overlay){
		int lit=LightCoordsUtil.FULL_BRIGHT;
		box(pose,buffer,overlay,lit,0,7.85F,11,2.79F,2.04F,4.51F,128,96,.11F);
		for(int side=-1;side<=1;side+=2){
			box(pose,buffer,overlay,lit,side*6.05F,3,13,1,2,3,120,8,0);
			box(pose,buffer,overlay,lit,side*4.65F,3.34F,17.1F,2.11F,.97F,.52F,256,96,.14F);
		}
	}

	private void box(PoseStack.Pose pose,VertexConsumer buffer,int overlay,int light,float x,float y,float z,float w,float h,float d,int tu,int tv,float tilt){
		box(pose,buffer,overlay,light,x,y,z,w,h,d,tu,tv,tilt,x,y,z);
	}

	/** A box centred at (x, y, z), pitched by {@code tilt} radians (positive tips its front down) about the hinge (hx, hy, hz). */
	private void box(PoseStack.Pose pose,VertexConsumer buffer,int overlay,int light,float x,float y,float z,float w,float h,float d,int tu,int tv,float tilt,float hx,float hy,float hz){
		float cs=Mth.cos(tilt),sn=Mth.sin(tilt);
		// Corners: bit 1 = +S, bit 2 = +U, bit 4 = +F.
		float[][] c=corners;
		for(int i=0;i<8;i++){
			float lx=x+((i&1)==0?-w:w)/2,ly=y+((i&2)==0?-h:h)/2,lz=z+((i&4)==0?-d:d)/2;
			float ry=ly-hy,rz=lz-hz;
			at(c[i],lx*SCALE,(hy+ry*cs-rz*sn)*SCALE,(hz+ry*sn+rz*cs)*SCALE);
		}
		float[] up=dir(0,cs,sn),fw=dir(0,-sn,cs),side=dir(1,0,0);
		quad(pose,buffer,overlay,light,c[2],c[3],c[7],c[6],up,tu+d,tv,w,d);              // top
		quad(pose,buffer,overlay,light,c[4],c[5],c[1],c[0],neg(up),tu+d+w,tv,w,d);        // bottom
		quad(pose,buffer,overlay,light,c[7],c[3],c[1],c[5],side,tu,tv+d,d,h);             // +S
		quad(pose,buffer,overlay,light,c[6],c[7],c[5],c[4],fw,tu+d,tv+d,w,h);             // front
		quad(pose,buffer,overlay,light,c[2],c[6],c[4],c[0],neg(side),tu+d+w,tv+d,d,h);   // -S
		quad(pose,buffer,overlay,light,c[3],c[2],c[0],c[1],neg(fw),tu+2*d+w,tv+d,w,h);   // back
	}

	private void at(float[] point,float x,float y,float z){
		for (int i=0;i<3;i++) point[i]=o[i]+s[i]*x+u[i]*y+f[i]*z;
	}

	private float[] dir(float x,float y,float z){return new float[]{s[0]*x+u[0]*y+f[0]*z,s[1]*x+u[1]*y+f[1]*z,s[2]*x+u[2]*y+f[2]*z};}

	private static float[] neg(float[] v){return new float[]{-v[0],-v[1],-v[2]};}

	/** Corners top-left, top-right, bottom-right, bottom-left of a texture rectangle. */
	private static void quad(PoseStack.Pose pose,VertexConsumer buffer,int overlay,int light,float[] a,float[] b,float[] c,float[] d,float[] n,float tu,float tv,float tw,float th){
		float u0=tu/SerpentRenderer.TEX_W,u1=(tu+tw)/SerpentRenderer.TEX_W,v0=tv/SerpentRenderer.TEX_H,v1=(tv+th)/SerpentRenderer.TEX_H;
		vertex(pose,buffer,a,n,u0,v0,overlay,light);
		vertex(pose,buffer,d,n,u0,v1,overlay,light);
		vertex(pose,buffer,c,n,u1,v1,overlay,light);
		vertex(pose,buffer,b,n,u1,v0,overlay,light);
	}

	private static void vertex(PoseStack.Pose pose,VertexConsumer buffer,float[] p,float[] n,float u,float v,int overlay,int light){
		buffer.addVertex(pose,p[0],p[1],p[2]).setColor(0xFFFFFFFF).setUv(u,v).setOverlay(overlay).setLight(light).setNormal(pose,n[0],n[1],n[2]);
	}
}
