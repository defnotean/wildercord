package dev.wildercord.client.fx;

import dev.wildercord.combat.Omen;
import dev.wildercord.combat.OmenScatter;
import dev.wildercord.combat.StrikeField;
import dev.wildercord.content.LightOption;
import dev.wildercord.presentation.SafeColourRules;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;

/**
 * A short-lived disturbance in the terrain. Only the placement pass
 * queries the world. Lifted pieces reuse the material under their own
 * footprint, even on stairs. Ripples in water live in three dimensions.
 */
final class OmenParticle extends SingleQuadParticle implements SigilGroup.Extent {
    private enum Print {
        SCORCH, CRACK, SLAG, RIFT, ROSETTE, WINDOW, WEB, CURRENT, POOL,
        FLAME, MOTH, CRESCENT, FANG, SPIKE, FIN, SPARK, BUBBLE, FOAM,
        LEAF, THORN, FEATHER, PAGE, CHAIN, SHARD, CURRENT_TAIL;
        final String path="omen/"+name().toLowerCase(Locale.ROOT);
    }
    private record Spot(float x,float y,float z,float size,float angle,float wave,
                        float seed,boolean rim,@Nullable TextureAtlasSprite rock) {}
    private final EnumMap<Print,TextureAtlasSprite> atlas=new EnumMap<>(Print.class);
    private final Omen material;
    private final Print floor,figure;
    private final List<Spot> spots;
    private final Vec3 centre;
    private final double radius;
    private final float axisY;
    private final boolean water,low,high,impact,quiet;
    private final int color,hot,shadow,accent;
    private final Quaternionf q=new Quaternionf();
    private final Quaternionf base=new Quaternionf();
    private final org.joml.Vector3f tangent=new org.joml.Vector3f();
    private float cx,cy,cz;

    OmenParticle(ClientLevel level,double x,double y,double z,LightOption option) {
        super(level,x,y,z,SpellCircleParticle.particleSprite("omen/scorch"));
        gravity=0;
        hasPhysics=false;
        lifetime=Math.clamp(option.lifetime(),1,160);
        water=option.volume();
        low=!water && option.pitch()==StrikeField.Height.FLOOR.ordinal();
        high=!water && option.pitch()==StrikeField.Height.HIGH.ordinal();
        material=Omen.material(option);
        impact=option.roll()>.5F;
        quiet=MagicQuality.others==MagicQuality.Level.MINIMAL;
        color=safe(option.color()&0xffffff);
        accent=safe(switch(material) {
            case SLAG, MAGMA, KILN, CINDER, VENT, BLOOD -> 0xff400e;
            case PINCER, RIVET, ANVIL, CHAIN -> 0xffca58;
            case SILK, METEOR, ECLIPSE, MOON, MOTH -> 0x765aff;
            case BELL, TITHE, GILT, SPIRE, VERDICT -> 0xff891b;
            case LURE -> 0xff8462;
            case MAELSTROM, TIDE, SURGE -> 0x1b84df;
            case QUILL, INK, FOLIO -> 0x3fe0bc;
            case JAWS -> 0xff3760;
            case BLOOM, PETAL, BRIAR -> 0x66de62;
            case BONE, SHADE -> 0x8276f1;
            default -> color;
        });
        hot=0xffffff-(((0xfefefe-(color&0xfefefe))>>1)&0x7f7f7f);
        shadow=GlowLayers.darkColor(accent);
        floor=switch(material) {
            case VENT, KILN, CINDER, MAGMA, SLAG -> Print.SLAG;
            case ECLIPSE, MOTH, SILK, RIFT -> Print.WEB;
            case SPIRE, GILT, BELL, VERDICT, TITHE, BLOOM, OATH, SUN, FOLIO -> Print.ROSETTE;
            case MOON, METEOR, INK, SPORE, PETAL, TIME, HOUND -> Print.POOL;
            case GALE, TIDE, SAND, STORM, ASH -> Print.CURRENT;
            case SHADE, QUILL, VENOM, STAR, BLOOD -> Print.RIFT;
            default -> Print.CRACK;
        };
        figure=switch(material) {
            case VENT, MAGMA, CINDER, KILN -> Print.FLAME;
            case PINCER, JAWS, BONE, VENOM -> Print.FANG;
            case RIVET, ANVIL, CHAIN -> Print.CHAIN;
            case ECLIPSE, MOON, TIME, GALE -> Print.CRESCENT;
            case MOTH, SILK, PETAL -> Print.MOTH;
            case GILT, TITHE, VERDICT, OATH -> Print.WINDOW;
            case BELL, SUN, BLOOM -> Print.ROSETTE;
            case SPIRE, ICE, CRYSTAL -> Print.SPIKE;
            case STAR, METEOR, STATIC, STORM -> Print.SPARK;
            case QUILL -> Print.FEATHER;
            case FOLIO, INK -> Print.PAGE;
            case TIDE, BREACH, SURGE, MAELSTROM -> Print.FOAM;
            case LURE -> Print.BUBBLE;
            case NET -> Print.WEB;
            case FIN -> Print.FIN;
            case BRIAR -> Print.THORN;
            case HOUND, SPORE, SAND -> Print.LEAF;
            default -> Print.SHARD;
        };
        var origin=new Vec3(x,y,z);
        var axis=option.stretch() && Omen.valid(option)?new Vec3(option.a(),option.b(),option.c()):Vec3.ZERO;
        axisY=(float)axis.y;
        centre=origin.add(axis.scale(.5));
        radius=Omen.valid(option)?option.width()+axis.length()*.5+5:0;
        int cap=quiet?66:MagicQuality.others==MagicQuality.Level.BALANCED?164:226;
        var sites=OmenScatter.sites(option,cap);
        var sampled=new ArrayList<Spot>(sites.size());
        var mc=Minecraft.getInstance();
        boolean solid=switch(material) {
            case MAGMA, RIVET, SLAG, PINCER, VENT, FAULT, KILN, CINDER, ANVIL, CHAIN, ASH, BONE -> true;
            default -> false;
        };
        int i=0;
        for(var sample:sites) {
            var pos=sample.position();
            float seed=cycle(++i*.61803399F+.38197F);
            float y0=(float)pos.y;
            TextureAtlasSprite ground=null;
            if(!water && mc.player!=null) {
                Vec3 top=origin.add(pos).add(0,1.37,0);
                var contact=level.clip(new ClipContext(top,top.add(0,-3.25,0),
                    ClipContext.Block.COLLIDER,ClipContext.Fluid.ANY,mc.player));
                if(contact.getType()!=HitResult.Type.MISS) {
                    y0=(float)(contact.getLocation().y-y);
                    if(solid && !quiet && seed<.37) {
                        var state=level.getBlockState(contact.getBlockPos());
                        if(!state.isAir() && state.getFluidState().isEmpty()) {
                            ground=mc.getModelManager().getBlockStateModelSet().getParticleMaterial(state).sprite();
                        }
                    }
                }
            }
            sampled.add(new Spot((float)pos.x,y0,(float)pos.z,sample.half(),sample.angle(),sample.phase(),
                seed,sample.edge(),ground));
        }
        spots=List.copyOf(sampled);
        // A crest can change its sprite mid-flight, e.g. foam becomes
        // dorsal fins when a breach opens. Resolve every motif, including
        // secondary ones. Hold no sprite references across world reloads.
        for(Print print:Print.values())
            atlas.put(print,SpellCircleParticle.particleSprite(print.path));
    }

    private static int safe(int tint) {
        return MagicQuality.safeTelegraphs?SafeColourRules.safe(tint):tint;
    }

    @Override public void tick() {
        if(++age>=lifetime) remove();
    }

    private static float cycle(float n) { return n-(float)Math.floor(n); }
    private static float smooth(float t) {
        t=Mth.clamp(t,0,1);
        return t*t*(3-2*t);
    }

    @Override public void extract(QuadParticleRenderState out,Camera camera,float partial) {
        var eye=camera.position();
        cx=(float)(x-eye.x);
        cy=(float)(y-eye.y);
        cz=(float)(z-eye.z);
        float elapsed=age+partial;
        float f=Mth.clamp(elapsed/lifetime,0,1);
        // All of the footprint is there at once. Brightness, lift and
        // falling distance announce how much longer the player has.
        float load=impact?1:smooth(f);
        float fade=impact?(1-f)*(1-.39F*f):.71F+.29F*load;
        if(MagicQuality.reducedFlash) fade*=impact?.38F:.75F;
        for(var p:spots) {
            float depth=cx+p.x,across=cz+p.z;
            float alpha=fade*smooth((float)Math.sqrt(depth*depth+across*across+(cy+p.y)*(cy+p.y))*.87F);
            if(alpha<.01F) continue;
            float turn=p.angle+6.28F*p.seed;
            float flow=cycle(p.seed+elapsed*.048F);
            if(water) water(out,p,elapsed,turn,flow,load,alpha);
            else ground(out,p,f,elapsed,turn,flow,load,alpha);
        }
    }

    private void ground(QuadParticleRenderState out,Spot p,float f,float time,float turn,float flow,float load,float alpha) {
        float fx=cx+p.x,fz=cz+p.z;
        float bottom=cy+p.y+.028F+.009F*p.seed;
        float half=p.size;
        float power=impact?1-f:.42F+.58F*load;
        float travelling=1-Mth.clamp(Math.abs(f-p.wave)*3.1F,0,1);
        float warmth=alpha*(p.rim?.81F:.54F);
        // Seen edge-on, the two halves of a raised veil overlap. Thin
        // it and show the individual hanging crescents between folds.
        if(high) warmth*=.64F;
        if(floor==Print.ROSETTE) warmth*=.81F;
        float a=p.angle+.69F*Mth.sin(turn*3);
        if(material==Omen.TIDE || material==Omen.GALE || material==Omen.SAND || material==Omen.MOON)
            a+=time*.065F;
        if(material==Omen.TIME) a-=Math.floor(time/3)*.52F;
        float u=high?bottom+1.67F:bottom+.013F;
        // Charred soil, moon shadow, sunken ink, or displaced dust.
        flat(out,Print.SCORCH,GlowLayers.DARK,fx,bottom,fz,turn,half*1.11F,shadow,
            alpha*(high?.13F:.33F+.21F*load));
        flat(out,Print.SCORCH,GlowLayers.GLOW,fx,u,fz,turn,half*1.17F,accent,
            warmth*(.21F+.16F*load+.13F*travelling));
        flat(out,floor,GlowLayers.GLOW,fx,u+.014F,fz,a,half*(.89F+.18F*power),
            p.seed<.51F?accent:color,warmth*(.66F+.32F*load+.24F*travelling));
        if(high) {
            // A raised canopy leaves a clearly open channel underneath.
            flat(out,floor,GlowLayers.GLOW,fx,u+.019F,fz,a,half,color,warmth*.53F,true);
        }
        if(figure==Print.WINDOW && p.seed>(p.rim?.48F:.23F)) return;
        if(high && !p.rim && p.seed>.32F) return;
        if(!p.rim && p.seed>(quiet?.23F:.68F) && p.rock==null) return;

        float phase=Mth.sin(turn+time*.13F),s=Mth.sin(turn),c=Mth.cos(turn);
        float blast=impact?(.16F+1.06F*f):0;
        float size=Mth.clamp(half,.37F,1.37F);
        float drift=(.07F+load*.08F+blast)*size;
        float rise=low?.32F:high?.26F:.82F;
        float reach=rise*power*(.5F+.46F*p.seed);
        float h=reach*.65F+rise*blast;
        float width=size*(.28F+.13F*power);
        float tilt=phase*.32F;
        int paint=p.seed<.55F?color:hot;
        Print detail=figure;
        switch(material) {
            case MAGMA, VENT, KILN, CINDER -> {
                // Plumes and vents, each one igniting in sequence.
                width*=.75F+.42F*travelling;
                if(material==Omen.VENT) width*=1.42F;
                width*=.78F+.22F*phase;
                h=width*.71F+blast*rise;
                paint=p.rim?color:accent;
                tilt=s*.25F;
            }
            case SLAG, RIVET, PINCER, ANVIL, CHAIN, FAULT -> {
                h=reach*(.46F+.3F*travelling)+blast*rise;
                width*=.85F;
                tilt=material==Omen.PINCER?c*.72F:turn+time*.07F;
                if(material==Omen.RIVET || material==Omen.CHAIN) {
                    tilt=c*.17F;
                    if(p.rim && !low) h+=.42F*load;
                }
            }
            case SILK, MOTH, ECLIPSE, MOON, PETAL -> {
                float beat=Mth.sin(time*.68F+turn);
                drift+=.15F*phase;
                width*=.67F+.12F*beat;
                h=reach*(1.28F+.59F*phase)+blast;
                if(material==Omen.SILK && p.seed<.32F) detail=Print.CRESCENT;
                if(material==Omen.MOTH || material==Omen.SILK || material==Omen.PETAL) tilt=.39F*beat;
                else tilt=turn+time*.08F;
                if(p.rim && !quiet && !high && p.seed<.56F) {
                    // Small moths escaping the shadow at the edge of a pool.
                    float branch=turn+time*.1F;
                    face(out,Print.MOTH,GlowLayers.GLOW,fx+Mth.sin(branch)*.18F,u+h+reach*.68F,
                        fz+Mth.cos(branch)*.18F,beat*.46F,width*.61F,hot,warmth*.9F);
                }
            }
            case METEOR, STAR, VERDICT, QUILL, STATIC -> {
                // A high spark drops into its own shadow. The distance
                // remaining, rather than a flash, is the countdown.
                float height=impact?rise*blast:(1-f*f)*rise*(2.19F+1.48F*p.seed);
                h=height+width*.42F;
                drift*=.4F;
                if(material==Omen.QUILL) tilt=s*.28F-.47F;
                if(material==Omen.STATIC) {
                    h=(1-load)*1.44F+.1F+.83F*p.seed;
                    tilt=s*.13F;
                }
                if(p.rim && !quiet && !impact)
                    for(int k=1;k<4;k++) face(out,Print.SPARK,GlowLayers.GLOW,
                        fx+c*drift,u+h+k*.27F*rise,fz+s*drift,tilt,width*(.67F-.13F*k),color,warmth*(1-k*.22F));
            }
            case BELL, SPIRE, GILT, TITHE, OATH, SUN -> {
                float strength=p.rim?1:.64F;
                if(material==Omen.BELL) width*=.67F+.57F*travelling;
                else {
                    width*=1.32F*strength;
                    tilt=0;
                }
                h=width*(.35F+.68F*load)+blast;
                if(material==Omen.TITHE) h+=rise*(1-load)*1.33F;
                if(material==Omen.SPIRE && p.rim && !low) width*=1.2F;
                drift*=.28F;
            }
            case BLOOM, BRIAR, ICE, CRYSTAL, BONE -> {
                width*=.6F+.84F*power;
                h=width*.59F+blast*.6F;
                tilt=c*.36F;
            }
            case FOLIO, INK, TIME -> {
                h+=rise*flow*.78F;
                tilt=material==Omen.TIME?turn-(int)(time/3)*.48F:phase*.72F;
                drift+=.26F*phase;
                width*=.82F;
            }
            case TIDE, SAND, STORM, GALE, ASH -> {
                h+=rise*(.57F*travelling+.35F*phase);
                drift+=.29F*c;
                tilt+=time*.11F;
            }
            default -> {
                h+=flow*rise*.44F;
                tilt+=s*.63F;
                width*=.72F;
            }
        }
        if(low || high) {
            width=Math.min(.221F,width);
            h=Mth.clamp(h,width*.7F,low?.38F:.31F);
        }
        float x=fx+c*drift,y=u+h,z=fz+s*drift;
        if(p.rock!=null && !high) {
            float amount=.051F+.092F*power+.051F*p.seed;
            float lift=.08F+rise*(.13F+load*.42F)*(.53F+p.seed)+blast*rise;
            debris(out,p.rock,x,u+lift,z,amount,turn+time*.11F,alpha);
        }
        if(p.rim || !quiet) {
            face(out,detail,GlowLayers.GLOW,x,y,z,tilt,width,paint,warmth*(p.rim?.94F:.73F));
            if(!quiet && p.seed<.47F && !high) {
                float d=rise*(.5F+flow)*(power+.44F);
                if(low) d*=.55F;
                face(out,Print.SPARK,GlowLayers.GLOW,fx-s*drift,u+d,fz+c*drift,turn,
                    .071F+size*.13F,hot,warmth*(1-flow*.66F));
            }
        }
    }

    private void water(QuadParticleRenderState out,Spot p,float time,float turn,float flow,float load,float alpha) {
        float c=Mth.cos(turn+time*.08F),s=Mth.sin(turn+time*.08F);
        float drift=(.055F+.11F*load)*p.size;
        float fx=cx+p.x,fy=cy+p.y,fz=cz+p.z;
        float phase=cycle(time*.036F-p.wave+.87F);
        float wave=.45F+.55F*Mth.cos(phase*Mth.TWO_PI);
        float scale=p.size*(.42F+.25F*load+.25F*p.seed);
        float w=alpha*(p.rim?.86F:.62F);
        int paint=p.seed<.5F?hot:color;
        float angle=p.angle;
        float tilt=0;
        float up=0;
        Print crest=figure;
        switch(material) {
            case JAWS -> {
                // Two rows of closing teeth. Orient the lower jaw upward.
                float sign=p.y-axisY*p.wave>0?1:-1;
                tilt=sign>0?0:Mth.PI;
                tilt+=.21F*s;
                up=sign*(1-load)*.36F;
                if(!p.rim) crest=Print.BUBBLE;
                else scale*=1.25F;
            }
            case MAELSTROM -> {
                up=.16F*s;
                tilt=angle-time*.12F;
                drift*=2;
            }
            case NET -> {
                if(!p.rim && p.seed>.56F) return;
                w*=.68F;
                up=.14F*Mth.sin(time*.26F+angle);
                tilt=angle+time*.09F;
                scale*=.88F;
            }
            case LURE -> {
                up=(1-load)*.31F;
                tilt=time*.05F;
                if(p.seed<.27F || p.rim) crest=Print.SPARK;
            }
            case FIN -> {
                tilt=p.angle-time*.13F;
                scale*=.83F+.43F*wave;
                if(!p.rim) crest=Print.FOAM;
            }
            case BREACH -> {
                up=flow*.74F;
                tilt=.41F*c;
                if(p.rim) crest=Print.FIN;
            }
            default -> {
                up=.12F*s;
                tilt=p.angle+time*.16F;
                if(!p.rim) crest=Print.BUBBLE;
            }
        }
        // Do not project a bright flash through a diver's camera.
        float x=fx+c*drift,y=fy+up,z=fz+s*drift;
        if(material==Omen.MAELSTROM) {
            // Carry the whitewater around the actual sphere. In a hollow
            // wave the current never spirals into the safe centre.
            float a=time*(.024F+.019F*load)*(1-.26F*p.wave);
            float px=p.x*Mth.cos(a)-p.z*Mth.sin(a);
            float pz=p.z*Mth.cos(a)+p.x*Mth.sin(a);
            x=cx+px;
            z=cz+pz;
            fx=x;
            fz=z;
            paint=p.rim?safe(0x7ceaff):hot;
            scale*=.65F;
            float len=Mth.sqrt(px*px+pz*pz);
            if(len>.1F) {
                Facing.along(tangent.set(-pz/len,0,px/len),x,y,z,q);
                quad(out,atlas.get(Print.CURRENT_TAIL),GlowLayers.GLOW,x,y,z,Math.min(2.2F,p.size*1.68F),
                    color,w*(.72F+.31F*wave));
            }
        }
        face(out,Print.SCORCH,GlowLayers.DARK,fx,fy,fz,angle,scale*1.23F,shadow,w*.21F);
        face(out,Print.SCORCH,GlowLayers.GLOW,x,y,z,angle,scale*1.73F,accent,w*(.17F+.18F*wave));
        face(out,crest,GlowLayers.GLOW,x,y,z,tilt,scale*(impact?1.26F:.88F),paint,w*(.72F+.22F*wave));
        if(!quiet && (p.seed<.5F || impact)) {
            face(out,Print.BUBBLE,GlowLayers.GLOW,fx-s*.18F,fy+.81F*flow,fz+c*.17F,turn,
                (.051F+.12F*p.seed)*(impact?1.6F:1),hot,alpha*(1-flow));
            if(p.rim) face(out,Print.FOAM,GlowLayers.GLOW,fx,fy-.24F,fz,turn,
                scale*.49F,hot,alpha*(.44F+.36F*load));
        }
    }

    private void debris(QuadParticleRenderState out,TextureAtlasSprite block,float x,float y,float z,float size,
                        float angle,float alpha) {
        base.rotationXYZ(angle,angle*.31F,angle*.72F);
        for(int i=0;i<6;i++) {
            q.set(base);
            if(i<4) q.rotateY(i*Mth.HALF_PI);
            else q.rotateX(i==4?Mth.HALF_PI:-Mth.HALF_PI);
            float dx=2*(q.x*q.z+q.y*q.w)*size;
            float dy=2*(q.y*q.z-q.x*q.w)*size;
            float dz=(1-2*(q.x*q.x+q.y*q.y))*size;
            quad(out,block,Layer.TRANSLUCENT_TERRAIN,x+dx,y+dy,z+dz,size,
                dy>size*.31F?0xffefce:dy<0?0xa89893:0xe9ae84,alpha*.92F);
        }
    }

    private void face(QuadParticleRenderState out,Print art,Layer layer,float x,float y,float z,float tilt,
                      float half,int rgb,float alpha) {
        if(half<=0 || alpha<.013F || x*x+y*y+z*z<.08F) return;
        Facing.toward(x,y,z,q).rotateZ(tilt);
        quad(out,atlas.get(art),layer,x,y,z,half,rgb,alpha);
    }

    private void flat(QuadParticleRenderState out,Print art,Layer layer,float x,float y,float z,float a,float half,
                      int rgb,float alpha) {
        flat(out,art,layer,x,y,z,a,half,rgb,alpha,false);
    }

    private void flat(QuadParticleRenderState out,Print art,Layer layer,float x,float y,float z,float a,float half,
                      int rgb,float alpha,boolean underneath) {
        q.rotationX(underneath?Mth.HALF_PI:-Mth.HALF_PI).rotateZ(a);
        quad(out,atlas.get(art),layer,x,y,z,half,rgb,alpha);
    }

    private void quad(QuadParticleRenderState out,TextureAtlasSprite tex,Layer layer,float x,float y,float z,float half,
                      int rgb,float alpha) {
        float dist=x*x+y*y+z*z;
        if(dist<2.25F) alpha*=smooth((Mth.sqrt(dist)-.28F)/(.58F+half*.4F));
        int opacity=Math.clamp(Math.round(alpha*255),0,255);
        if(opacity<3 || half<.005F) return;
        out.add(layer,x,y,z,q.x,q.y,q.z,q.w,half,tex.getU0(),tex.getU1(),tex.getV0(),tex.getV1(),
            (opacity<<24)|(rgb&0xffffff),LightCoordsUtil.FULL_BRIGHT);
    }

    @Override public int getLightCoords(float partial) { return LightCoordsUtil.FULL_BRIGHT; }
    @Override protected Layer getLayer() { return GlowLayers.GLOW; }
    @Override public ParticleRenderType getGroup() { return SigilGroup.TYPE; }
    @Override public double centreX() { return centre.x; }
    @Override public double centreY() { return centre.y; }
    @Override public double centreZ() { return centre.z; }
    @Override public double reach() { return radius; }
}
