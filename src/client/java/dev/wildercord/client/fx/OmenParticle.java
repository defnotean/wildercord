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
        LEAF, THORN, FEATHER, PAGE, CHAIN, SHARD, CURRENT_TAIL,
        BREAKER, SHALLOWS, VINE, COPPICE, LODE, FORK, INKBLOT, WISPS, HALO,
        REACH, PALE, LANTERN, RIME, FLOE,
        CHLADNI, PEAL, QUARTZ, BISQUE, BOIL, DRAUGHT,
        DRIFT, AGATE, FLINT, GRIND, VIPER, BRACT, HIBISCUS,
        PAW, CLAW, SPRUCE, SPLINTER, SHELF, CALDERA, CLINKER, BUD, ROAR,
        SHIDE, WHISKER, FAN_SUN, COAL, SUZU, SAKURA, NIGHT_EYE, SABLE,
        MORTAR, MERLON, FRAY, PLUME_RIBBON, TALON, PINION, DAYBREAK, LAURELS,
        WOUND, IRIS, NOTCH, DOUBLOON, CLOISTER, TABLET, SILVERING, SPLINTER_GLASS,
        SWARD, BURNT_TUFT, TURN_SOD, PADS, BERRY, SWORDLEAF, TURF, BUCKLE, SPRAY, ECHO, SPRINT, SPEARPOINT;
        final String path="omen/"+name().toLowerCase(Locale.ROOT);
    }
    private enum Surface {
        NATURAL, SURF, THICKET, LIVE, ORBIT, INKWELL, DRAFT, FROZEN, HAUNTED, SPINNERET, ACOUSTIC, FIRED, BADLANDS, CANOPY, OLD_GROWTH, CRUST, SHRINE, COURT, PROCESSION, GROVE;
        static Surface forOmen(Omen material) {
            return switch(material) {
                case TIDE, SURGE, MAELSTROM, BREACH, FIN -> SURF;
                case BRIAR, BLOOM, SPORE, PETAL -> THICKET;
                case STORM, STATIC -> LIVE;
                case CRYSTAL, RIFT, ECLIPSE, METEOR, STAR -> ORBIT;
                case QUILL, INK, FOLIO -> INKWELL;
                case ICE -> FROZEN;
                case GOSSAMER -> SPINNERET;
                case RESONANCE, CHIME -> ACOUSTIC;
                case FLUE, GLAZE, SHERD -> FIRED;
                case DUNE, OBSIDIAN, MAW -> BADLANDS;
                case JUNGLE, VIPER -> CANOPY;
                case TAIGA, CLAW, WILLOW -> OLD_GROWTH;
                case CALDERA, HOARFROST -> CRUST;
                case PAPER, HEARTH, SUZU, NIGHTFALL -> SHRINE;
                case KEEP, PENNON, SQUALL, AURORA -> COURT;
                case FISSURE, PLUNDER, VOTIVE, REFLECTION -> PROCESSION;
                case MOWN, ROOTCUT, TAILSPIN, PAWFALL, RETRIEVE, CLOD, COLLAR, BAY, SCENT, FLANK -> GROVE;
                case GRAVE, LANTERN, APPARITION -> HAUNTED;
                case GALE, SAND, ASH -> DRAFT;
                default -> NATURAL;
            };
        }
    }
    private final Surface surface;
    private final int expires;
    private final boolean strip;
    private final float heading;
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
        age=Omen.windAge(option);
        expires=Omen.expires(option);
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
            case GRAVE, APPARITION -> 0x306c98;
            case LANTERN -> 0x55efc2;
            case ICE -> 0x4788d6;
            case GOSSAMER -> 0x9d63f9;
            case RESONANCE -> 0x2ddda8;
            case CHIME -> 0xcf93f7;
            case GLAZE, FLUE -> 0xfc411c;
            case SHERD -> 0x7779ff;
            case DUNE -> 0xe9973e;
            case OBSIDIAN -> 0xab4e86;
            case MAW -> 0xc54031;
            case JUNGLE -> 0x458126;
            case VIPER -> 0xfc8d3c;
            case WILLOW -> 0x7cab54;
            case TAIGA -> 0x969537;
            case CLAW -> (color&255)>(color>>16&255)?0x438bdf:0xcb4a2b;
            case CALDERA -> 0xff5714;
            case HOARFROST -> 0x5297dc;
            case PAPER -> 0x56ab68;
            case HEARTH -> 0xf65c19;
            case SUZU -> 0xff77a1;
            case NIGHTFALL -> 0x6228a6;
            case KEEP -> 0xc4844b;
            case PENNON -> 0x9b1831;
            case SQUALL -> 0x417fe1;
            case AURORA -> 0x279e70;
            case FISSURE -> 0x91168b;
            case PLUNDER -> 0x984127;
            case VOTIVE -> 0x0c8779;
            case REFLECTION -> 0x5255b5;
            case MOWN, TAILSPIN, PAWFALL, SCENT -> 0x1cc584;
            case ROOTCUT, CLOD -> 0xb57339;
            case RETRIEVE, COLLAR -> 0xe49736;
            case BAY, FLANK -> 0x3dbacf;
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
        surface=Surface.forOmen(material);
        strip=option.stretch();
        heading=strip?(float)Math.atan2(axis.z,axis.x):0;
        centre=origin.add(axis.scale(.5));
        radius=Omen.valid(option)?option.width()+axis.length()*.5+5:0;
        int cap=quiet?66:MagicQuality.others==MagicQuality.Level.BALANCED?164:226;
        if(option.roll()<0)cap=Math.min(cap,quiet?42:136);
        if(surface==Surface.GROVE)cap=Math.min(cap,quiet?32:material==Omen.TAILSPIN?65:81);
        if(material==Omen.SCENT && lifetime>30)cap=quiet?9:18;
        var sites=OmenScatter.sites(option,cap);
        var sampled=new ArrayList<Spot>(sites.size());
        var mc=Minecraft.getInstance();
        boolean solid=switch(material) {
            case MAGMA, RIVET, SLAG, PINCER, VENT, FAULT, KILN, CINDER, ANVIL, CHAIN, ASH, BONE, GRAVE, ICE,
                RESONANCE, CHIME, SHERD, FLUE, GLAZE, DUNE, MAW, OBSIDIAN, CALDERA, WILLOW, TAIGA, CLAW, HOARFROST, KEEP, SQUALL, FISSURE, PLUNDER,
                ROOTCUT, CLOD, TAILSPIN, PAWFALL -> true;
            default -> false;
        };
        int i=0;
        // Moving spells renew the samples as their aim changes. Keep
        // the same tufts and stones alive across the whole windup.
        float offset=option.roll()<0?cycle(material.ordinal()*.391F):cycle((float)((x*.4129+z*.6247)%1));
        for(var sample:sites) {
            var pos=sample.position();
            float seed=cycle(++i*.61803399F+.38197F+offset);
            float y0=(float)pos.y;
            TextureAtlasSprite ground=null;
            if(!water && mc.player!=null) {
                Vec3 top=origin.add(pos).add(0,1.37,0);
                var contact=level.clip(new ClipContext(top,top.add(0,-3.25,0),
                    ClipContext.Block.COLLIDER,ClipContext.Fluid.ANY,mc.player));
                if(contact.getType()!=HitResult.Type.MISS) {
                    y0=(float)(contact.getLocation().y-y);
                    boolean lift=solid || surface==Surface.THICKET || surface==Surface.ORBIT ||
                        surface==Surface.LIVE || surface==Surface.DRAFT;
                    if(lift && !quiet && !high && seed<(surface==Surface.LIVE || surface==Surface.ACOUSTIC || surface==Surface.FIRED?.16F:.33F)) {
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
        if(++age>=expires) remove();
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
            // Fade a hanging veil by its actual distance to the eye,
            // independent of the shadow on its floor several blocks below.
            if(high)alpha*=smooth((Mth.sqrt(depth*depth+across*across)-.76F)*.42F);
            if(alpha<.01F) continue;
            float turn=p.angle+6.28F*p.seed;
            float flow=cycle(p.seed+elapsed*.048F);
            if(water) water(out,p,elapsed,turn,flow,load,alpha);
            else if(surface!=Surface.NATURAL) disturbance(out,p,f,elapsed,load,alpha);
            else ground(out,p,f,elapsed,turn,flow,load,alpha);
        }
    }

    /**
     * Local ground motion. Only the light beneath a boot is continuous.
     * A few patches grow, peel up, or foam over at the leading edge.
     * The short-lived particles that refresh a mobile hazard retain
     * their height between updates instead of restarting the wind-up.
     */
    private void disturbance(QuadParticleRenderState out,Spot p,float f,float time,float load,float alpha) {
        float x=cx+p.x,z=cz+p.z;
        float y=cy+p.y+.033F+.014F*p.seed;
        float top=y+(high?1.7F:.017F);
        float t=lifetime<=6 && !impact?.82F:load;
        float direction=strip?heading:p.angle;
        float angle=direction+(.5F-p.seed)*1.36F;
        float c=Mth.cos(direction),s=Mth.sin(direction);
        float oscillation=Mth.sin(1.75F*p.x+2.24F*p.z-time*.24F);
        float crest=1-Mth.clamp(Math.abs(p.wave-f)*3.2F,0,1);
        float blast=impact?f:0;
        float lift=high?.34F:low?.46F:1.28F;
        float w=Math.min(p.size,1.45F);
        float light=(p.rim?.7F:.42F)*alpha;
        float variation=.74F+.26F*oscillation;
        float under=surface==Surface.ORBIT || surface==Surface.INKWELL?.77F:.47F;
        float tint=light*(.38F+.48F*t+.32F*crest);
        int gleam=p.seed<.61F?color:hot;
        // Dark wet contact shadow, coloured bounce from the charged ground.
        if(surface==Surface.GROVE) {
            light*=.84F;
            under=.28F;
        }
        flat(out,Print.SCORCH,GlowLayers.DARK,x,y,z,angle,p.size*1.19F,shadow,
            alpha*(high?.23F:under*(.76F+.24F*t)));
        flat(out,Print.SCORCH,GlowLayers.GLOW,x,top,z,angle,p.size*(high?.65F:1.27F),accent,
            light*(.25F+.29F*t+.27F*crest));
        if(high) flat(out,Print.SCORCH,GlowLayers.GLOW,x,top,z,angle,p.size*.64F,color,
            light*(.13F+.19F*t),true);
        // A broken stain is enough to join neighboring sites. Opaque
        // detail is concentrated at separated crests instead of tiled.
        boolean sprout=p.seed<(quiet?.23F:p.rim?.57F:.34F);
        if(!high && p.rock!=null) {
            float weight=(.28F+.62F*t+.37F*crest)*lift;
            float amount=(.065F+.121F*t+.03F*oscillation)*Math.min(1.3F,w*1.58F);
            if(surface==Surface.FIRED || surface==Surface.ACOUSTIC)amount*=.66F;
            float h=amount*.56F+weight*(surface==Surface.ORBIT?.62F:.17F)+blast*lift;
            float spin=angle+time*(surface==Surface.ORBIT?.071F:.023F);
            float offset=blast*w*.74F;
            debris(out,p.rock,x+c*offset,y+h,z+s*offset,amount,spin,alpha);
        }

        switch(surface) {
            case BADLANDS -> {
                boolean hook=material==Omen.MAW, shard=material==Omen.OBSIDIAN;
                int amber=safe(0xffad45);
                float swell=.5F+.5F*Mth.sin(p.wave*16-time*.29F);
                float drift=(1-t)*(.23F+.29F*swell)*w;
                float wind=strip?-heading:-direction;
                Print bed=hook?Print.CRACK:shard?Print.AGATE:Print.DRIFT;
                float u=x+c*drift,v=z+s*drift;
                flat(out,bed,GlowLayers.DARK,u,top+.009F,v,wind,w*1.17F,
                    shadow,light*.88F);
                flat(out,bed,GlowLayers.GLOW,u,top+.019F,v,wind,w*1.12F,shard?accent:gleam,
                    light*(.53F+.66F*t+.31F*swell));
                if(high)flat(out,bed,GlowLayers.GLOW,u,top+.022F,v,wind,w*.8F,hot,light*.9F,true);
                if(!sprout && (!p.rim || p.seed>.64F))break;
                float power=(.16F+.62F*t+.26F*crest+.72F*blast);
                float h=lift*power*(hook?.51F:shard?.64F:.28F);
                float pull=w*(.44F-.36F*t-.56F*blast);
                float px=x+c*pull,pz=z+s*pull;
                float tilt=(p.angle<0?1:-1)*(hook?.77F-.94F*t:shard?.38F*variation:.88F+oscillation);
                float size=Math.min(high||low?.246F:.49F,w*(.26F+.34F*power));
                if(hook || shard){
                    Print tooth=hook?Print.GRIND:Print.FLINT;
                    face(out,tooth,Layer.TRANSLUCENT,px,top+h,pz,tilt,size*1.18F,
                        shard?safe(0x291731):safe(0x984d32),alpha);
                    face(out,tooth,GlowLayers.GLOW,px,top+h,pz,tilt,size,
                        shard?safe(0xb67fd0):safe(0xffe1a1),alpha*(.64F+.36F*power));
                }else{
                    face(out,Print.DRIFT,Layer.TRANSLUCENT,px,top+h,pz,tilt*.16F,
                        size*1.53F,gleam,alpha*(.7F+.2F*crest));
                    face(out,Print.WISPS,GlowLayers.GLOW,px,top+h*.37F,pz,
                        tilt*.26F,size*1.32F,amber,light*(.67F+.33F*t));
                }
                if(!quiet) {
                    float d=cycle(p.seed+time*.091F);
                    face(out,Print.SPARK,GlowLayers.GLOW,px-c*d*w,top+h+lift*d*.25F,pz-s*d*w,
                        time*.2F+p.seed,.048F+.055F*d,hot,alpha);
                }
            }
            case GROVE -> {
                // The cut grass bends towards the blade. A throw leaves
                // silver seed heads, a landing presses the turf down, and
                // the bark runs away from him in moving folds of grass.
                float faceDir=Mth.HALF_PI-direction;
                float size=Math.min(.86F,w);
                int pale=safe(0xcdffec);
                int collar=safe(0xffbd4e);
                int sod=safe(0x417351);
                float flick=cycle(p.seed*3.1F+time*.069F);
                boolean paw=material==Omen.PAWFALL || material==Omen.SCENT;
                boolean earthy=material==Omen.ROOTCUT || material==Omen.CLOD;
                Print ground=switch(material){
                    case PAWFALL,SCENT -> Print.PADS;
                    case ROOTCUT,CLOD -> Print.TURF;
                    case MOWN,TAILSPIN -> Print.SWARD;
                    case BAY -> Print.ECHO;
                    case RETRIEVE -> Print.SWORDLEAF;
                    case COLLAR -> Print.POOL;
                    default -> Print.SPRINT;
                };
                float rotation=material==Omen.TAILSPIN?faceDir+time*.085F:
                    paw && !strip?faceDir+.11F*oscillation:strip?faceDir:angle;
                boolean blade=material==Omen.RETRIEVE;
                boolean grass=material==Omen.MOWN || material==Omen.TAILSPIN;
                float scale=size*(paw?.69F:earthy?.77F:grass?.74F:blade?.66F:.9F);
                flat(out,ground,GlowLayers.DARK,x,top+.012F,z,rotation,scale*1.03F,shadow,alpha*.58F);
                flat(out,ground,GlowLayers.GLOW,x,top+.026F,z,rotation,scale,
                    earthy && p.seed<.42F?collar:color,alpha*(.28F+.4F*t)*(p.rim?1:.77F));
                if(high)flat(out,ground,GlowLayers.GLOW,x,top+.032F,z,rotation,scale,pale,light,true);
                if(!sprout || p.seed>(quiet?.16F:blade?.14F:grass?.24F:p.rim?.42F:.28F))break;
                float hue=light*(.63F+.29F*t);
                float offset=blast*size*.92F;
                float h=top+lift*(.07F+.27F*t+.22F*crest+.24F*blast);
                float s0=Math.min(size*(blade?.54F:.49F),lift*.46F);
                switch(material){
                    case TAILSPIN, MOWN -> {
                        boolean circle=material==Omen.TAILSPIN;
                        float bend=(circle?.84F:.48F)*oscillation+(circle?.31F:.59F)*t;
                        float d=(circle?.64F:.38F)*size*(flick-.31F);
                        float px=x-s*d+c*offset,pz=z+c*d+s*offset;
                        float y0=top+s0*.54F+.1F*flick;
                        face(out,Print.BURNT_TUFT,Layer.TRANSLUCENT,x,y0,z,bend,s0,sod,alpha);
                        face(out,Print.BURNT_TUFT,GlowLayers.GLOW,x,y0,z,bend,s0,gleam,hue);
                        if(!quiet && flick>.3F)face(out,Print.SWARD,GlowLayers.GLOW,px,y0+.21F*flick,pz,
                            -bend+.51F,s0*(.31F+.64F*flick),pale,alpha*(1-flick));
                    }
                    case CLOD, ROOTCUT -> {
                        float push=material==Omen.CLOD?.18F+.25F*oscillation:.33F*t;
                        float y0=h+lift*blast*.62F;
                        float lean=push+time*.051F+p.angle*.16F;
                        face(out,Print.TURN_SOD,Layer.TRANSLUCENT,x+c*push,y0,z+s*push,
                            lean,s0*1.1F,safe(0x956341),alpha);
                        face(out,Print.TURN_SOD,GlowLayers.GLOW,x+c*push,y0,z+s*push,
                            lean,s0*1.1F,p.seed>.6F?color:collar,hue);
                        if(!quiet)face(out,Print.BURNT_TUFT,Layer.TRANSLUCENT,x,top+s0*.72F,z,
                            -.21F*oscillation,s0,safe(0x83c96a),alpha);
                    }
                    case PAWFALL, SCENT -> {
                        boolean run=material==Omen.SCENT;
                        float thrust=run?flick*t:1-t;
                        float drift=(run?-.47F:.36F)*thrust+offset;
                        float y0=top+s0*.76F+thrust*thrust*.36F;
                        float px=x+c*drift,pz=z+s*drift;
                        float roll=oscillation*.16F+(run?.57F:0);
                        face(out,run?Print.SPRINT:Print.BERRY,Layer.TRANSLUCENT,
                            px,y0,pz,roll,s0,run?color:sod,alpha);
                        face(out,run?Print.SPRINT:Print.BERRY,GlowLayers.GLOW,
                            px,y0,pz,roll,s0,pale,hue);
                        if(!quiet && !run)face(out,Print.PADS,GlowLayers.GLOW,x,top+.18F+lift*(1-t),z,
                            .26F*oscillation,s0*.79F,gleam,alpha*(1-t));
                    }
                    case COLLAR -> {
                        float height=top+lift*(.12F+1.34F*flick*(1-flick)+t*.61F);
                        float sway=oscillation*.5F;
                        if(p.seed<.21F){
                            face(out,Print.BUCKLE,Layer.TRANSLUCENT,x,h,z,sway,s0,collar,alpha);
                            face(out,Print.BUCKLE,GlowLayers.GLOW,x,h,z,sway,s0,collar,light);
                        }
                        face(out,Print.SPRAY,GlowLayers.GLOW,x+c*flick*.32F,height,z+s*flick*.32F,
                            sway,s0*(.68F-.39F*flick),pale,alpha);
                    }
                    case BAY -> {
                        float wind=cycle(flick+p.wave);
                        float y0=top+(.37F*lift+.24F)*Mth.sin(wind*Mth.PI);
                        float at=.44F*wind;
                        face(out,Print.ECHO,GlowLayers.GLOW,x+c*at,y0,z+s*at,
                            oscillation*.11F,s0*(.77F+.53F*wind),pale,alpha);
                        face(out,Print.BURNT_TUFT,Layer.TRANSLUCENT,x,top+s0*.7F,z,
                            -.71F*wind,s0,safe(0x86dc9c),alpha);
                    }
                    case RETRIEVE, FLANK -> {
                        boolean launch=material==Omen.FLANK;
                        float rise=launch?flick*1.21F:t*.39F;
                        float pitch=launch?oscillation*.27F:(-1.1F+.22F*oscillation);
                        var sprig=launch?Print.SPEARPOINT:Print.SWORDLEAF;
                        face(out,sprig,Layer.TRANSLUCENT,x,h+rise,z,pitch,s0,pale,alpha);
                        face(out,sprig,GlowLayers.GLOW,x,h+rise,z,pitch,s0,color,hue);
                        if(!quiet)face(out,Print.SPARK,GlowLayers.GLOW,x,h+rise+s0,z,-time*.08F,
                            s0*.39F,collar,alpha*(1-flick));
                    }
                    default -> {}
                }
            }
            case PROCESSION -> {
                boolean torn=material==Omen.FISSURE, gold=material==Omen.PLUNDER, holy=material==Omen.VOTIVE;
                Print stamp=torn?Print.WOUND:gold?Print.NOTCH:holy?Print.CLOISTER:Print.SILVERING;
                float r=Math.min(.94F,w*.89F);
                float a=torn?angle+.07F*oscillation:gold?angle+.25F:holy?direction+time*.018F:angle;
                float d=cycle(time*.047F+p.seed*2.36F);
                flat(out,stamp,GlowLayers.DARK,x,top+.016F,z,a,r*1.08F,shadow,alpha);
                flat(out,stamp,GlowLayers.GLOW,x,top+.028F,z,a,r,gleam,alpha*(.54F+.37F*t));
                if(high)flat(out,stamp,GlowLayers.GLOW,x,top+.03F,z,a,r,gleam,alpha*.64F,true);
                if(!sprout)break;
                float size=Math.min(lift*.46F,r*.63F);
                if(torn){
                    // The fissure opens from below. A pupil above each rip
                    // looks across the field before the pieces snap shut.
                    float h=top+lift*(.14F+.52F*t+.09F*oscillation+blast);
                    float open=1-Math.min(1,Math.abs(t-.89F));
                    float gaze=oscillation*.08F*r;
                    face(out,Print.WISPS,Layer.TRANSLUCENT,x,(h+top)*.5F,z,oscillation*.18F,
                        size*1.6F,safe(0x280e42),alpha);
                    face(out,Print.IRIS,Layer.TRANSLUCENT,x+gaze,h,z,.17F*oscillation,
                        size*(.54F+.68F*open),safe(0x311329),alpha);
                    face(out,Print.IRIS,GlowLayers.GLOW,x+gaze,h,z,.17F*oscillation,
                        size*(.28F+.7F*open),gleam,alpha);
                }else if(gold){
                    // A short ballistic bounce, with the next coin already leaving the mud.
                    float toss=4*d*(1-d);
                    float x0=x+s*(d-.5F)*r,z0=z-c*(d-.5F)*r;
                    float h=top+lift*(.07F+toss*(.21F+.51F*t)+.7F*blast);
                    float spin=d*6.28F;
                    face(out,Print.DOUBLOON,Layer.TRANSLUCENT,x0,h,z0,spin,
                        size*.82F,safe(0x7b341d),alpha);
                    face(out,Print.DOUBLOON,GlowLayers.GLOW,x0,h,z0,spin,size*.71F,
                        gleam,alpha*(.75F+.22F*Mth.sin(2*spin)));
                    if(!quiet && d>.55F)face(out,Print.SPARK,GlowLayers.GLOW,x0+.04F,h+.08F,z0,
                        spin,.085F,hot,alpha);
                }else if(holy){
                    // Prayer plaques stand upright in succession on a
                    // measured beat, each with a gilded bar at its foot.
                    float step=Mth.clamp(2*t-.89F*p.wave,0,1);
                    float h=top+lift*(.12F+.56F*step+.26F*crest+.51F*blast);
                    face(out,Print.TABLET,Layer.TRANSLUCENT,x,h,z,.04F*oscillation,size*1.14F,safe(0xb26e36),alpha);
                    face(out,Print.TABLET,GlowLayers.GLOW,x,h,z,.04F*oscillation,size,hot,alpha*(.39F+.58F*step));
                    if(!quiet)flat(out,Print.HALO,GlowLayers.GLOW,x,top+.06F,z,a,r*.55F,gleam,alpha*step);
                }else{
                    float arc=angle+time*.081F;
                    // Keep the target visible across a marked floor, even at eye level.
                    size*=high?.74F:.61F;
                    float dx=r*.37F*Mth.sin(arc),dz=r*.37F*Mth.cos(arc);
                    float h=top+lift*(.09F+.48F*t+.07F*oscillation+.48F*blast);
                    float tilt=.87F*oscillation+blast*4;
                    face(out,Print.SPLINTER_GLASS,Layer.TRANSLUCENT,x+dx,h,z+dz,
                        tilt,size*1.23F,safe(0x333369),alpha*.81F);
                    face(out,Print.SPLINTER_GLASS,GlowLayers.GLOW,x+dx,h,z+dz,
                        tilt,size,gleam,alpha*(.69F+.31F*crest));
                    if(!quiet)face(out,Print.SPLINTER_GLASS,GlowLayers.GLOW,x-dx,top+(h-top)*.53F,z-dz,
                        -tilt,size*.48F,hot,alpha*.84F);
                }
            }
            case COURT -> {
                float breeze=Mth.sin(time*.27F+p.seed*5);
                float liftOff=cycle(p.seed+time*.051F);
                float extent=lift*(.23F+.58F*t+.32F*crest+blast);
                float k=Math.min(lift*.47F,w*(.38F+.23F*variation));
                boolean keep=material==Omen.KEEP, silk=material==Omen.PENNON, wind=material==Omen.SQUALL;
                Print floorMark=keep?Print.MORTAR:silk?Print.FRAY:wind?Print.TALON:Print.DAYBREAK;
                float theta=keep?angle:silk?direction+breeze*.2F:wind?angle+.23F*time:angle-.037F*time;
                flat(out,floorMark,GlowLayers.DARK,x,top+.016F,z,theta,w*.91F,shadow,alpha);
                flat(out,floorMark,GlowLayers.GLOW,x,top+.026F,z,theta,w*.84F,gleam,alpha*(.59F+.34F*t));
                if(high)flat(out,floorMark,GlowLayers.GLOW,x,top+.027F,z,theta,w*.83F,gleam,alpha*.71F,true);
                if(!sprout)break;
                if(keep) {
                    float size=k*(.49F+.35F*t+.47F*crest);
                    float h=top+size*.58F+blast*lift;
                    face(out,Print.MERLON,Layer.TRANSLUCENT,x,h,z,.05F*breeze,size*1.57F,safe(0x48282b),alpha);
                    face(out,Print.MERLON,GlowLayers.GLOW,x,h+.06F,z,.05F*breeze,size*1.28F,color,alpha*(.43F+.43F*t));
                    if(!quiet && p.rock!=null)debris(out,p.rock,x,top+size*.22F,z,size*.46F,angle,alpha);
                } else if(silk) {
                    float drift=(liftOff-.51F)*w;
                    float height=top+extent*(.22F+.87F*liftOff);
                    face(out,Print.PLUME_RIBBON,Layer.TRANSLUCENT,x+c*drift,height,z+s*drift,breeze,
                        k*1.3F,safe(0x931833),alpha);
                    face(out,Print.PLUME_RIBBON,GlowLayers.GLOW,x+c*drift,height,z+s*drift,breeze,
                        k*1.06F,gleam,alpha*(.44F+.45F*t));
                    if(!quiet)face(out,Print.SPARK,GlowLayers.GLOW,x-s*.13F,top+lift*liftOff,z+c*.13F,
                        breeze,.051F,hot,alpha*(1-liftOff));
                } else if(wind) {
                    float spin=direction+time*.21F;
                    float dx=w*Mth.cos(spin)*.63F,dz=w*Mth.sin(spin)*.63F;
                    face(out,Print.PINION,Layer.TRANSLUCENT,x+dx,top+extent*liftOff,z+dz,
                        spin,k*1.22F,safe(0x293669),alpha);
                    face(out,Print.PINION,GlowLayers.GLOW,x+dx,top+extent*liftOff,z+dz,
                        spin,k*.93F,hot,alpha);
                    if(!quiet)face(out,Print.FORK,GlowLayers.GLOW,x,top+extent*.22F,z,
                        theta,k*.73F,color,alpha*crest);
                } else {
                    float h=top+extent*(.32F+.49F*liftOff);
                    face(out,Print.LAURELS,Layer.TRANSLUCENT,x,h,z,breeze*.42F,
                        k*1.39F,safe(0x10574a),alpha);
                    face(out,Print.LAURELS,GlowLayers.GLOW,x,h+.03F,z,breeze*.42F,
                        k,gleam,alpha*(.46F+.43F*t));
                    if(!quiet)face(out,Print.SPARK,GlowLayers.GLOW,x,top+extent*.94F,z,0,.11F,hot,alpha*crest);
                }
            }
            case SHRINE -> {
                boolean paper=material==Omen.PAPER,sun=material==Omen.HEARTH,rose=material==Omen.SUZU;
                Print stamp=paper?Print.WHISKER:sun?Print.FAN_SUN:rose?Print.SAKURA:Print.SABLE;
                float wind=cycle(time*.036F+p.seed);
                float chirp=Mth.sin(time*.47F+p.seed*6);
                float a=paper?(strip?-heading:angle):sun?.25F*chirp:rose?angle+time*.077F:-angle-time*.048F;
                float size=Math.min(w,p.rim?.66F:.91F)*(.75F+crest*.37F);
                float pulse=.61F+.26F*t+.2F*oscillation;
                float h=lift*(.17F+.51F*t+.32F*crest+.38F*blast);
                float dx=paper?wind*w:rose?chirp*.28F:sun?0:(1-t)*w;
                float px=x+dx*c,pz=z+dx*s;
                flat(out,stamp,GlowLayers.DARK,x,top+.012F,z,a,size*1.15F,shadow,alpha*.8F);
                flat(out,stamp,GlowLayers.GLOW,x,top+.021F,z,a,size,gleam,alpha*pulse);
                if(high)flat(out,stamp,GlowLayers.GLOW,x,top+.023F,z,a,size,hot,light,true);
                if(!sprout)break;
                float span=Math.min(low||high?.19F:.43F,size*(.52F+.2F*variation));
                if(paper){
                    float angleOfPaper=chirp*.86F;
                    float lifted=top+h*(.34F+.83F*wind);
                    face(out,Print.SHIDE,Layer.TRANSLUCENT,px,lifted,pz,angleOfPaper,
                        span*1.23F,safe(0x317c6d),alpha);
                    face(out,Print.SHIDE,GlowLayers.GLOW,px,lifted,pz,angleOfPaper,span,
                        hot,alpha*(1-.43F*wind));
                    if(!quiet)face(out,Print.LEAF,GlowLayers.GLOW,x,top+h*.29F,z,a,.13F,accent,alpha);
                }else if(sun){
                    face(out,Print.COAL,Layer.TRANSLUCENT,x,top+span*.36F,z,chirp*.17F,
                        span*1.31F,safe(0x923821),alpha);
                    face(out,Print.COAL,GlowLayers.GLOW,x,top+span*.48F,z,chirp*.18F,span,gleam,alpha*pulse);
                    if(!quiet)face(out,Print.SPARK,GlowLayers.GLOW,x+chirp*.18F,top+h*wind,z,
                        a,.105F,hot,alpha*(1-wind));
                }else if(rose){
                    float at=top+h*(.81F+.19F*chirp);
                    if(p.rim) {
                        face(out,Print.SUZU,Layer.TRANSLUCENT,px,at,pz,chirp*.69F,
                            span*1.21F,safe(0x975078),alpha);
                        face(out,Print.SUZU,GlowLayers.GLOW,px,at,pz,chirp*.69F,
                            span,hot,alpha*pulse);
                    }
                    if(!quiet || !p.rim)face(out,Print.SAKURA,GlowLayers.GLOW,x,top+h*wind,z,a,
                        span*.53F,color,alpha*(1-wind));
                }else{
                    float wrap=.21F+t*.68F;
                    face(out,Print.WISPS,Layer.TRANSLUCENT,px,top+h*.33F,pz,-a,
                        span*1.53F,safe(0x31144c),alpha*wrap);
                    face(out,Print.NIGHT_EYE,GlowLayers.GLOW,px,top+h*.54F,pz,-chirp*.19F,
                        span,safe(0xffc237),alpha*(t+.31F));
                }
            }
            case OLD_GROWTH -> {
                boolean claw=material==Omen.CLAW, grove=material==Omen.WILLOW;
                boolean frost=claw && (color&255)>(color>>16&255);
                float lean=Mth.sin(p.seed*8-time*.078F);
                float node=(.18F+.55F*t+.26F*crest+.46F*blast)*variation;
                int bark=safe(grove?0x668652:frost?0x446eca:0x95592e);
                int moss=safe(grove?0x97c048:p.seed<.42F?0xbd8026:0x98a835);
                var patch=claw?(p.rim?Print.CLAW:Print.PAW):grove?Print.COPPICE:Print.SPRUCE;
                float a=strip?-heading-1.57F:angle;
                float size=Math.min(1,w*(p.rim?.85F:1.16F));
                // Needles sink into a print. The animal lifts turf back
                // up with its claws. Avoid a white wash under the paws.
                flat(out,patch,GlowLayers.DARK,x,top+.01F,z,a,size*1.14F,shadow,alpha*.86F);
                flat(out,patch,GlowLayers.GLOW,x,top+.022F,z,a,size,
                    claw?gleam:moss,light*(.79F+.59F*t));
                if(high)flat(out,patch,GlowLayers.GLOW,x,top+.022F,z,a,size,accent,light*.69F,true);
                if(!(sprout || p.rim && p.seed<.44F))break;
                float height=lift*node*(grove?1.03F:.58F);
                float push=(1-node*.92F)*size*(claw?.55F:.32F);
                float u=x+c*push,v=z+s*push;
                float twig=Math.min(low||high?.21F:.57F,w*(.27F+.44F*node));
                if(grove){
                    face(out,Print.COPPICE,Layer.TRANSLUCENT,u,top+height*.51F,v,lean*.24F,
                        twig*1.36F,bark,alpha);
                    face(out,Print.BUD,GlowLayers.GLOW,u,top+height,v,lean*.3F,
                        twig*.78F,hot,light*(.8F+.72F*t));
                }else if(claw) {
                    float curl=1.21F-.82F*t;
                    face(out,frost?Print.FLOE:Print.SPLINTER,Layer.TRANSLUCENT,u,top+height*.46F,v,-a,twig,bark,alpha);
                    face(out,Print.CLAW,GlowLayers.GLOW,u,top+height,v,curl+lean*.47F,
                        twig*.86F,gleam,alpha*(.58F+.38F*node));
                }else {
                    var tip=p.seed<.28F?Print.SHELF:Print.SPRUCE;
                    face(out,tip,Layer.TRANSLUCENT,u,top+height*.53F,v,lean*.29F,
                        twig*1.28F,p.seed<.28F?safe(0xf26534):moss,alpha);
                }
                if(!quiet){
                    float d=cycle(p.seed+time*.043F);
                    face(out,grove?Print.BUD:frost?Print.RIME:Print.LEAF,GlowLayers.GLOW,u+lean*.22F,top+height+d*lift*.58F,v,
                        angle+time*.047F,.064F+d*.068F,hot,alpha*(1-d));
                }
            }
            case CRUST -> {
                boolean fire=material==Omen.CALDERA;
                var bed=fire?Print.CALDERA:Print.ROAR;
                var crown=fire?Print.CLINKER:Print.FLOE;
                float scale=w*(.75F+.22F*variation);
                float outwards=(.88F-.97F*t)*scale;
                float u=x+outwards*c,v=z+outwards*s;
                float q=fire?t*t:Math.min(1,t+p.seed*.27F);
                flat(out,bed,GlowLayers.DARK,u,top+.008F,v,angle,scale*1.14F,shadow,alpha*.69F);
                flat(out,bed,GlowLayers.GLOW,u,top+.017F,v,angle,scale,gleam,
                    light*(.67F+.53F*q+.53F*crest));
                if(high)flat(out,bed,GlowLayers.GLOW,u,top+.018F,v,angle,scale,accent,light*.76F,true);
                if(!sprout && !(p.rim && p.seed<.54F))break;
                float h=lift*(.14F+.57F*q+.31F*crest+.3F*blast);
                float size=Math.min(low||high?.24F:.52F,w*(.36F+.29F*q)*variation);
                float twist=angle*.36F*(fire?1:-1)+time*.036F;
                face(out,crown,Layer.TRANSLUCENT,u,top+h*.67F,v,twist,size*1.16F,
                    safe(fire?0x511f19:0x3285ce),alpha);
                face(out,crown,GlowLayers.GLOW,u,top+h*.67F,v,twist,size,
                    fire?accent:hot,light*(.72F+.51F*q));
                float rise=cycle(p.seed+time*.053F);
                if(!quiet)face(out,fire?Print.SPARK:Print.RIME,GlowLayers.GLOW,
                    u+c*rise*.29F,top+h+rise*lift*.73F,v+s*rise*.29F,angle+time*.1F,
                    fire?.081F:.144F,hot,(1-rise)*alpha);
            }
            case CANOPY -> {
                boolean bite=material==Omen.VIPER;
                float cross=1-.43F*Mth.cos(p.seed*9+t*2.56F);
                float offset=(.53F-.46F*t-.53F*blast)*w;
                float px=x+offset*c,pz=z+offset*s;
                float size=Math.min(.71F,w*.79F)*cross;
                int leaf=safe(p.seed<.36F?0x83be5c:bite?0xedd568:0x65cc86);
                flat(out,Print.BRACT,GlowLayers.DARK,px,top+.01F,pz,angle,size*1.12F,shadow,alpha*.61F);
                flat(out,Print.BRACT,GlowLayers.GLOW,px,top+.022F,pz,angle,size,leaf,light*(.51F+.33F*t));
                if(high)flat(out,Print.BRACT,GlowLayers.GLOW,px,top+.022F,pz,angle,size,accent,light*.71F,true);
                if(!sprout && !p.rim)break;
                float h=lift*(.16F+.41F*crest+.31F*t+.26F*blast)*variation;
                float rise=top+h;
                float tilt=.46F*oscillation;
                if(bite) {
                    rise=top+lift*(1.38F-t*.83F);
                    tilt*=1.7F;
                }
                float b=Math.min(high||low?.25F:.45F,size*(.3F+.27F*t));
                var blade=bite?Print.VIPER:Print.BRACT;
                face(out,blade,GlowLayers.DARK,px,rise,pz,tilt,b*1.12F,shadow,alpha*.66F);
                face(out,blade,GlowLayers.GLOW,px,rise,pz,tilt,b,bite?hot:color,alpha*.88F);
                if(p.seed<.2F){
                    face(out,Print.HIBISCUS,Layer.TRANSLUCENT,px,rise+.093F,pz,angle+time*.042F,
                        b*.92F,safe(0xff6267),alpha);
                    if(!quiet)face(out,Print.SPARK,GlowLayers.GLOW,px,rise+.12F,pz,angle,b*.39F,
                        safe(0xffb247),alpha);
                }
            }
            case ACOUSTIC -> {
                // Sand sweeps into the still nodes of a vibrating floor.
                // At the higher register quartz floats free of the grout.
                boolean glass=material==Omen.CHIME;
                float turn=strip?-direction:p.angle;
                float echo=(.5F+.5F*Mth.cos(12.56F*p.wave-time*(glass?.89F:.53F)));
                float ring=.71F+.27F*echo+.08F*t+.21F*blast;
                int brass=safe(0xffbf63);
                flat(out,Print.CHLADNI,GlowLayers.GLOW,x,top+.014F,z,turn,w*ring,
                    glass?accent:color,light*(.57F+.34F*t+.41F*echo));
                if(high)flat(out,Print.CHLADNI,GlowLayers.GLOW,x,top+.018F,z,turn,w*ring,
                    hot,light*.64F,true);
                if(!sprout && (!p.rim || p.seed>.62F))break;
                float jump=(.15F+.48F*echo+.37F*crest)*(.35F+.65F*t);
                float h=(.08F+jump*(glass?.87F:.45F)+blast*.74F)*lift;
                float d=w*(.17F+.19F*jump);
                float u=x+c*d,v=z+s*d;
                float sz=Math.min(w*(.24F+.14F*t+.11F*echo),high?.22F:low?.239F:.43F);
                float tilt=glass?(.62F*oscillation):(.12F*Mth.sin(time*.31F+p.angle));
                Print crystal=glass?Print.QUARTZ:Print.PEAL;
                face(out,crystal,GlowLayers.DARK,u,top+h,v,tilt,sz*1.23F,shadow,alpha*.71F);
                face(out,crystal,GlowLayers.GLOW,u,top+h,v,tilt,sz,glass?accent:gleam,
                    alpha*(.67F+.33F*jump));
                if(!quiet) {
                    face(out,Print.SPARK,GlowLayers.GLOW,u,top+h+sz*.41F,v,tilt,
                        (.08F+.07F*t)*variation,glass?brass:hot,alpha);
                    flat(out,Print.HALO,GlowLayers.GLOW,u,top+.017F,v,turn,sz*(1.3F+jump),
                        brass,alpha*(.46F+.23F*echo));
                }
            }
            case FIRED -> {
                // Heat darkens the paving, then lifts chips of patterned
                // porcelain or pulls a twist of smoke down into the flue.
                boolean broken=material==Omen.SHERD, vapor=material==Omen.FLUE;
                float flow=cycle(p.seed+time*.046F);
                float heat=(.3F+.5F*t+.2F*crest);
                int blue=safe(0x5258b9), clay=safe(0xff661d);
                flat(out,vapor?Print.WISPS:broken?Print.CRACK:Print.BOIL,
                    GlowLayers.GLOW,x,top+.016F,z,angle,w*(.88F+.28F*t),vapor?clay:gleam,
                    light*(.65F+.6F*heat));
                if(high)flat(out,Print.WISPS,GlowLayers.GLOW,x,top+.026F,z,
                    -angle,w*1.16F,hot,light*.72F,true);
                if(!sprout && (!p.rim || p.seed>.5F))break;
                float rise=lift*(.22F+.56F*heat+.28F*blast);
                float sz=Math.min(w*(.34F+.12F*heat),high?.29F:low?.21F:.49F);
                float spin=p.angle+time*(p.seed<.47F?.106F:-.117F);
                if(broken) {
                    float arc=rise*(.24F+.72F*crest+.34F*t);
                    float push=w*(.35F-.26F*t+.96F*blast);
                    float u=x+c*push,v=z+s*push;
                    face(out,Print.BISQUE,Layer.TRANSLUCENT,u,top+arc,v,spin,sz*1.21F,
                        blue,alpha*.91F);
                    face(out,Print.BISQUE,GlowLayers.GLOW,u,top+arc,v,spin,sz,
                        p.seed<.28F?hot:safe(0xffe0af),alpha*.88F);
                } else if(vapor) {
                    float py=top+rise*(.17F+.67F*(1-flow));
                    float d=sz*(1-flow)*1.3F;
                    float u=x+Mth.cos(spin)*d,v=z+Mth.sin(spin)*d;
                    float curl=sz*(1.53F-flow*.47F);
                    face(out,Print.DRAUGHT,GlowLayers.DARK,u,py,v,spin,curl*1.23F,
                        safe(0x533636),alpha*.49F);
                    face(out,Print.DRAUGHT,GlowLayers.GLOW,u,py,v,spin,curl,
                        gleam,alpha*(.37F+.57F*flow));
                } else {
                    float py=top+rise*(.14F+.61F*flow+.31F*crest);
                    float steam=sz*(1.19F-.61F*flow);
                    face(out,Print.BOIL,GlowLayers.GLOW,x,py,z,angle,steam,hot,
                        alpha*(.82F-.44F*flow));
                    flat(out,Print.SLAG,GlowLayers.GLOW,x,top+.02F,z,angle,w*heat,
                        clay,alpha*.78F);
                }
                if(!quiet)face(out,Print.SPARK,GlowLayers.GLOW,x,top+rise*(.4F+.52F*flow),z,
                    spin,.09F*variation,hot,alpha);
            }
            case SPINNERET -> {
                // Long taut webbing catches the light only where the floor
                // actually receives silk. Finer knots lift with her feet.
                float turn=strip?-direction:angle;
                float stretch=.82F+.26F*t+.2F*crest;
                flat(out,Print.WEB,GlowLayers.GLOW,x,top+.013F,z,turn,w*stretch,
                    gleam,light*(.92F+.48F*t));
                if(high)flat(out,Print.WEB,GlowLayers.GLOW,x,top+.024F,z,turn,w*stretch,
                    hot,light*.84F,true);
                if(!sprout && !p.rim)break;
                float h=lift*(.09F+.17F*t+.41F*crest+.29F*blast)*variation;
                float tilt=.57F*oscillation;
                float width=Math.min(low||high?.225F:.53F,w*(.21F+.31F*t));
                float pull=w*(.33F-.29F*t);
                face(out,Print.WEB,GlowLayers.GLOW,x+c*pull,top+h,z+s*pull,
                    turn+tilt,width,hot,alpha*.86F);
                if(sprout && !quiet) {
                    face(out,Print.SPARK,GlowLayers.GLOW,x,top+h*.7F,z,turn,.069F+.061F*variation,hot,alpha);
                    face(out,Print.BUBBLE,Layer.TRANSLUCENT,x,top+h+.07F,z,tilt,.071F+.12F*t,
                        color,alpha*.89F);
                }
            }
            case FROZEN -> {
                // Facets knit together below the feet. Longer shards lean
                // away from the centre and splinter as they release.
                float spin=angle+p.seed*2;
                flat(out,Print.FLOE,Layer.TRANSLUCENT,x,top,z,spin,w*(1.03F+.23F*t),
                    safe(0x357cae),alpha*(high?.28F:.67F));
                flat(out,Print.FLOE,GlowLayers.GLOW,x,top+.017F,z,spin,w*(.82F+.26F*t),
                    color,light*(.67F+.52F*t+.54F*crest),high && p.seed>.41F);
                if(sprout || p.seed>.73F) {
                    flat(out,Print.RIME,GlowLayers.GLOW,x,top+.03F,z,spin,w*(.43F+.43F*t),
                        hot,light*(.84F+.56F*t));
                }
                if(!sprout && !p.rim)break;
                float highPoint=.13F+.22F*variation+.37F*t+.33F*crest;
                float size=Math.min(high||low?.2F:.68F,w*(.22F+.41F*t));
                float rise=lift*(.14F+.17F*t*highPoint+.49F*blast);
                face(out,Print.SPIKE,Layer.TRANSLUCENT,x,top+rise,z,c*.49F,size,
                    safe(0x6eb4e1),alpha*.81F);
                face(out,Print.SPIKE,GlowLayers.GLOW,x,top+rise,z,c*.49F,size*.93F,gleam,tint);
                if(!quiet && !high && !low && p.seed<.21F){
                    float snow=cycle(p.seed*4+time*.038F);
                    face(out,Print.RIME,GlowLayers.GLOW,x+c*.2F,top+.51F+1.37F*(1-snow),z+s*.2F,
                        2*snow,.125F+.088F*p.seed,hot,light*Mth.sin(snow*Mth.PI));
                }
            }
            case HAUNTED -> {
                // Faces watch the player. Curl the fingertips out of actual
                // floor fragments and snap them shut on release.
                boolean hands=material==Omen.GRAVE, hood=material==Omen.APPARITION;
                float breathe=Mth.sin(p.seed*7+time*.16F);
                flat(out,hands?Print.CRACK:Print.POOL,GlowLayers.GLOW,x,top+.008F,z,angle,
                    w*(.85F+.27F*t),p.seed<.47F?color:accent,tint*1.47F);
                if(p.seed>.72F)flat(out,Print.WISPS,GlowLayers.GLOW,x,top+.127F,z,
                    angle+time*.084F,w*1.15F,gleam,light*.86F);
                if(!sprout && !(p.rim && p.seed<.76F))break;
                float extent=Math.min(high||low?.255F:.88F,w*(.37F+.32F*t+.21F*crest));
                float shape=hands?.32F+.48F*t:hood?.93F+.21F*breathe:.49F+.26F*breathe+.37F*t;
                float h=extent*shape+lift*(.07F+.13F*t+blast*.64F);
                float turn=hands?.42F*c+.56F*blast:hood?breathe*.15F:oscillation*.31F;
                float sway=hands?blast*.41F:w*breathe*(.13F+.19F*t);
                float px=x-s*sway,pz=z+c*sway;
                var form=hands?Print.REACH:hood?Print.PALE:Print.LANTERN;
                if(!quiet)face(out,form,GlowLayers.DARK,px,top+h,pz,turn,extent*1.17F,shadow,alpha*.95F);
                face(out,form,GlowLayers.GLOW,px,top+h,pz,turn,extent,gleam,alpha*(.74F+.24F*t));
                if(!quiet && p.seed<.27F){
                    float pulse=cycle(p.seed*3+time*.062F);
                    face(out,Print.SPARK,GlowLayers.GLOW,px+.21F*c,top+h+extent*pulse,pz+.21F*s,
                        angle,.07F+.05F*t,hot,alpha*(1-pulse));
                }
            }
            case SURF -> {
                // A continuous body of displaced water. The crest travels
                // across each row in one direction and folds back as foam.
                float a=material==Omen.MAELSTROM?direction+Mth.HALF_PI:direction;
                float shift=w*(.08F*oscillation+.19F*blast);
                float px=x+Mth.cos(a)*shift,pz=z+Mth.sin(a)*shift;
                float wave=lift*(.054F+.084F*variation+.23F*crest+.16F*blast);
                flat(out,Print.INKBLOT,Layer.TRANSLUCENT,x,top+.01F,z,angle,w*1.14F,
                    safe(0x125177),alpha*(high?.19F:.53F));
                flat(out,Print.SHALLOWS,GlowLayers.GLOW,px,top+.015F+wave*.43F,pz,
                    -a+Mth.HALF_PI,w*1.16F,p.rim?gleam:color,light*(.64F+.47F*variation));
                if(!sprout && (p.seed>.71F || !p.rim)) return;
                float h=(.12F+.27F*t+.18F*crest+.15F*blast)*lift*(.71F+.51F*variation);
                float size=Math.min(w*(.62F+.33F*t),h*1.36F);
                float py=top+size*.82F+wave*.22F;
                // The crest has a dark back and a luminous lip, and stays
                // rooted in the surface as the camera turns past it.
                screen(out,Print.BREAKER,px,py,pz,a,size,accent,alpha*.85F);
                if(!quiet && p.seed<.36F) {
                    face(out,Print.FOAM,GlowLayers.GLOW,px,py+size*.13F,pz,oscillation*.38F,
                        size*.52F,hot,light*(.76F+.31F*t));
                    face(out,Print.BUBBLE,GlowLayers.GLOW,px-s*.14F,py+size*(.41F+variation),pz+c*.14F,
                        0,size*.19F,hot,alpha*.84F);
                }
            }
            case THICKET -> {
                boolean flowers=material==Omen.SPORE || material==Omen.BLOOM;
                float rush=smooth(1.51F*t+.43F*crest-.64F*p.seed);
                if(p.seed<.61F)
                    flat(out,Print.CRACK,GlowLayers.GLOW,x,top+.02F,z,-angle,p.size*.91F,
                        flowers?color:accent,tint*.87F);
                if(!sprout) return;
                float w0=(.16F+.54F*rush+.39F*blast)*Math.min(lift,w*1.54F);
                float size=flowers?w0*.63F:w0;
                float lean=angle+1.1F+oscillation*.23F;
                // Two interlocking vertical planes grow out of the same
                // fracture. Real turf chips ride up the root beside them.
                screen(out,flowers?Print.COPPICE:Print.VINE,x,top+size*.88F,z,lean,size,
                    flowers?safe(0x74b44d):safe(0xb68748),alpha);
                if(!quiet) screen(out,Print.COPPICE,x,top+size*.73F,z,lean+1.43F,size*.92F,accent,alpha*.93F);
                float px=x+.18F*c*size,py=top+size*1.49F,pz=z+.18F*s*size;
                face(out,flowers?Print.ROSETTE:Print.THORN,GlowLayers.GLOW,px,py,pz,
                    lean*.19F,size*.41F,flowers?hot:accent,light*.94F);
                if(!quiet && p.seed<.35F) {
                    float a=time*.12F+angle;
                    face(out,Print.LEAF,Layer.TRANSLUCENT,px+Mth.cos(a)*.29F,py+lift*(.43F*variation+blast),
                        pz+Mth.sin(a)*.29F,a,size*.23F,gleam,alpha*.9F);
                }
            }
            case LIVE -> {
                // Tiny sparks race along the joints of each charged tile.
                float snap=MagicQuality.reducedFlash?.6F:Mth.clamp(.62F+.44F*Mth.sin(time*.71F+angle),.25F,1);
                flat(out,Print.CRACK,GlowLayers.GLOW,x,top+.016F,z,-angle,p.size*.97F,gleam,tint*(.56F+.55F*snap));
                if(!sprout) return;
                float h=lift*(.22F+.59F*t+.42F*crest+.62F*blast)*variation;
                float size=Math.min(h*.63F,w*.91F);
                if(p.seed<.37F) {
                    float py=top+size*.96F;
                    face(out,Print.FORK,GlowLayers.GLOW,x,py,z,.2F*oscillation,size,hot,
                        alpha*(.48F+.51F*snap));
                    face(out,Print.SCORCH,GlowLayers.GLOW,x,py,z,0,size*.81F,accent,alpha*.24F);
                }
                float rise=cycle(p.seed+time*.066F);
                face(out,Print.SPARK,GlowLayers.GLOW,x+c*.18F,top+.08F+h*rise,z+s*.18F,angle,
                    w*(.09F+.18F*(1-rise)),hot,alpha);
            }
            case ORBIT -> {
                boolean sinking=material==Omen.ECLIPSE || material==Omen.RIFT;
                boolean stone=material==Omen.CRYSTAL;
                float a=angle+(sinking?-1:1)*time*(.033F+.035F*load);
                if(p.rim || p.seed<.43F)
                    flat(out,sinking?Print.HALO:Print.RIFT,GlowLayers.GLOW,x,top+.014F,z,a,p.size*.89F,
                        p.rim?color:accent,tint*.86F);
                if(!sprout) return;
                float h=lift*(.26F+.4F*variation+blast);
                if(!stone && !sinking && !impact) h+=lift*(1-f*f)*(1.25F+2.28F*p.seed);
                float size=Math.min(w,.79F)*(.25F+.29F*t)*(.68F+.45F*variation);
                if(stone) {
                    size*=1.47F;
                    h=.91F*size+blast*lift;
                    screen(out,Print.LODE,x,top+h,z,angle,size,accent,alpha);
                    if(!quiet) screen(out,Print.LODE,x,top+h*.73F,z,angle+1.44F,size*.76F,color,alpha);
                } else if(sinking) {
                    float pull=.12F+.19F*t;
                    face(out,Print.CRESCENT,GlowLayers.GLOW,x-c*pull,top+h*.68F,z-s*pull,a,
                        size*.63F,color,light);
                } else {
                    face(out,Print.LODE,Layer.TRANSLUCENT,x,top+h,z,Mth.PI+.23F*oscillation,
                        size,hot,alpha*.95F);
                    if(!quiet) face(out,Print.SCORCH,GlowLayers.GLOW,x,top+h+.04F,z,0,
                        size*1.4F,accent,alpha*.48F);
                }
                face(out,Print.SPARK,GlowLayers.GLOW,x,top+h,z,a,size*.58F,hot,alpha*.99F);
            }
            case INKWELL -> {
                // A heavy dark spill with a thin moving edge and droplets
                // that stretch up into quills, or a loose sheet of paper.
                float a=-angle+t*.32F;
                if(!high) flat(out,Print.INKBLOT,Layer.TRANSLUCENT,x,top+.012F,z,a,
                    w*(.74F+.38F*t),safe(0x141236),alpha*.9F);
                if(p.rim || p.seed<.33F)
                    flat(out,Print.SHALLOWS,GlowLayers.GLOW,x,top+.025F,z,a+.09F*oscillation,
                        w*.88F,accent,tint);
                if(!sprout) return;
                float flow=cycle(p.seed+time*.047F);
                float h=lift*(.17F+.51F*flow+.42F*blast);
                float size=Math.min(.33F,w*(.26F+.12F*t));
                float dx=c*.16F*oscillation,dz=s*.16F*oscillation;
                if(material==Omen.INK) {
                    float r=size*(.41F+.32F*variation);
                    face(out,Print.INKBLOT,Layer.TRANSLUCENT,x+dx,top+h,z+dz,angle,r,safe(0x211442),alpha);
                    face(out,Print.BUBBLE,GlowLayers.GLOW,x+dx,top+h,z+dz,angle,r,accent,light);
                } else {
                    boolean feather=material==Omen.QUILL;
                    if(feather && !impact) h=lift*((1-t)*1.44F+.18F+.37F*variation);
                    float tilt=feather?-.49F+oscillation*.13F:oscillation*.81F;
                    face(out,figure,Layer.TRANSLUCENT,x+dx,top+h,z+dz,tilt,size,safe(0xffdf98),alpha);
                    face(out,figure,GlowLayers.GLOW,x+dx,top+h,z+dz,tilt,size,gleam,light*.59F);
                }
            }
            case DRAFT -> {
                float phase=cycle(p.seed+time*.072F);
                float d=(phase-.5F)*w;
                float h=lift*(.22F+.47F*t+.16F*oscillation+blast);
                float k=alpha*(1-Mth.abs(phase-.5F)*1.49F);
                flat(out,Print.WISPS,GlowLayers.GLOW,x+c*d,top+.02F,z+s*d,-angle,
                    w*.98F,gleam,k*(.49F+.42F*t));
                if(!sprout) return;
                float width=w*(.54F+.28F*t);
                Facing.along(tangent.set(c,0,s),x+c*d,top+h,z+s*d,q);
                quad(out,atlas.get(Print.WISPS),GlowLayers.GLOW,x+c*d,top+h,z+s*d,width,hot,k*.94F);
                face(out,Print.LEAF,Layer.TRANSLUCENT,x+s*d,top+h*1.1F,z+c*d,angle+time*.21F,
                    w*.17F,material==Omen.GALE?safe(0xafdf73):color,k);
            }
            default -> {}
        }
    }

    /** Upright surfaces follow their local flow and show a back face
     * when viewed from the other side. No rotation around the view axis. */
    private void screen(QuadParticleRenderState out,Print art,float x,float y,float z,float angle,
                        float half,int rgb,float alpha) {
        float side=x*Mth.cos(angle)+z*Mth.sin(angle);
        q.rotationY((side>0?-Mth.HALF_PI:Mth.HALF_PI)-angle);
        quad(out,atlas.get(art),Layer.TRANSLUCENT,x,y,z,half,rgb,alpha);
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
        if(material==Omen.MOON)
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
            case SILK, MOTH, MOON -> {
                float beat=Mth.sin(time*.68F+turn);
                drift+=.15F*phase;
                width*=.67F+.12F*beat;
                h=reach*(1.28F+.59F*phase)+blast;
                if(material==Omen.SILK && p.seed<.32F) detail=Print.CRESCENT;
                if(material==Omen.MOTH || material==Omen.SILK) tilt=.39F*beat;
                else tilt=turn+time*.08F;
                if(p.rim && !quiet && !high && p.seed<.56F) {
                    // Small moths escaping the shadow at the edge of a pool.
                    float branch=turn+time*.1F;
                    face(out,Print.MOTH,GlowLayers.GLOW,fx+Mth.sin(branch)*.18F,u+h+reach*.68F,
                        fz+Mth.cos(branch)*.18F,beat*.46F,width*.61F,hot,warmth*.9F);
                }
            }
            case VERDICT -> {
                // A high spark drops into its own shadow. The distance
                // remaining, rather than a flash, is the countdown.
                float height=impact?rise*blast:(1-f*f)*rise*(2.19F+1.48F*p.seed);
                h=height+width*.42F;
                drift*=.4F;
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
            case BONE -> {
                width*=.6F+.84F*power;
                h=width*.59F+blast*.6F;
                tilt=c*.36F;
            }
            case TIME -> {
                h+=rise*flow*.78F;
                tilt=turn-(int)(time/3)*.48F;
                drift+=.26F*phase;
                width*=.82F;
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
            case DUNE, JUNGLE, VIPER -> {
                boolean hotSand=material==Omen.DUNE;
                if(!p.rim && p.seed>.31F)return;
                float flicker=.31F+.69F*wave;
                float mote=hotSand?.058F:.149F;
                float amount=w*(.61F+.34F*load)*flicker;
                if(hotSand && p.seed>.52F)return;
                if(hotSand && p.rim && p.seed<.32F){
                    // Sunlit curls catch at the bottom of the jet. Leave
                    // the middle transparent when looking into the wind.
                    float size=.13F+.11F*wave;
                    face(out,Print.WISPS,GlowLayers.GLOW,fx+c*drift,fy-.23F,fz+s*drift,
                        turn*.13F,size,safe(0xffce7e),amount*.85F);
                }
                face(out,hotSand?Print.SPARK:material==Omen.JUNGLE?Print.BRACT:Print.VIPER,
                    GlowLayers.GLOW,fx+c*drift,fy,fz+s*drift,turn,mote*(1+wave*.53F),paint,amount);
                if(!quiet && p.seed<.13F)
                    face(out,hotSand?Print.DRIFT:Print.HIBISCUS,Layer.TRANSLUCENT,
                        fx,fy+.05F,fz,angle,scale*.64F,accent,amount*.8F);
                return;
            }
            case GOSSAMER -> {
                // Looking straight down a thread used to stack a hundred
                // opaque webs in front of her fangs. Keep dew and knots at
                // the rim, with a clear core and a sheen racing outwards.
                float eye=smooth((Mth.sqrt(fx*fx+fy*fy+fz*fz)-.59F)*.37F);
                float knot=strip?(.52F+.48F*wave):1;
                float size=strip?Math.clamp(scale*.64F,.079F,.207F):scale;
                float lit=w*(.12F+.88F*eye)*knot;
                if(p.rim || !strip){
                    if(!quiet && p.seed<.32F)
                        face(out,Print.WEB,GlowLayers.DARK,fx,fy,fz,angle,size*1.16F,shadow,lit*.49F);
                    face(out,Print.WEB,GlowLayers.GLOW,fx,fy,fz,angle,size,paint,lit*(.51F+.42F*load));
                }
                if(p.seed<.33F) {
                    float shine=(strip?.043F:.078F)*(.74F+.45F*wave);
                    face(out,Print.BUBBLE,Layer.TRANSLUCENT,fx,fy,fz,angle,shine*1.46F,color,lit);
                    face(out,Print.SPARK,GlowLayers.GLOW,fx,fy,fz,angle,shine,hot,lit);
                }
                return;
            }
            case LANTERN, APPARITION, CHAIN -> {
                boolean chain=material==Omen.CHAIN;
                var shape=chain?Print.CHAIN:material==Omen.LANTERN?Print.LANTERN:Print.PALE;
                float px=fx+c*drift, py=fy+(chain?0:.12F*wave), pz=fz+s*drift;
                float roll=chain?angle:.28F*c;
                face(out,shape,GlowLayers.DARK,px,py,pz,roll,scale*1.3F,shadow,w);
                face(out,shape,GlowLayers.GLOW,px,py,pz,roll,scale,paint,w);
                if(!chain && !quiet && p.seed<.24F)
                    face(out,Print.SPARK,GlowLayers.GLOW,px,py+flow*.6F,pz,turn,.08F,hot,w*(1-flow));
                return;
            }
            case STATIC, STORM, STAR, ECLIPSE, CRYSTAL, METEOR, BRIAR, RIFT -> {
                // Returning shards and the burning pupil occupy a volume.
                // Their wakes inherit the same material as the surface.
                boolean electric=material==Omen.STATIC || material==Omen.STORM;
                crest=electric?Print.FORK:material==Omen.BRIAR?Print.VINE:
                    material==Omen.ECLIPSE?Print.CRESCENT:Print.LODE;
                tilt=angle+time*(electric?.024F:.093F);
                if(!p.rim && p.seed>.45F) return;
                face(out,Print.SCORCH,GlowLayers.GLOW,fx,fy,fz,angle,scale*1.4F,accent,w*.23F);
                face(out,crest,GlowLayers.GLOW,fx+c*drift,fy,fz+s*drift,tilt,
                    scale*(impact?.96F:.77F),paint,w*(.48F+.38F*wave));
                if(!quiet && p.seed<.27F) face(out,Print.SPARK,GlowLayers.GLOW,fx,fy,fz,turn,scale*.44F,hot,w*.91F);
                return;
            }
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
