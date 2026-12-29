package dev.wildercord.aura.world;

import dev.wildercord.aura.Aura;
import dev.wildercord.aura.AuraFx;
import dev.wildercord.content.WildercordSounds;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import static dev.wildercord.aura.world.FenceSound.Cut;

/** One server source for the passing weapon and at most one extra response
 * to a material or a close escape. This observation lasts for one pass.
 * It neither calls the damage path nor changes a fighter's motion. */
final class MasterSound {
    enum Detail {
        PASS_LIGHT(Cut.TURN), PASS_HEAVY(Cut.TURN), PASS_POINT(Cut.TURN),
        SCRAPE_STONE(Cut.TAP), SCRAPE_WOOD(Cut.CHECK), SCRAPE_METAL(Cut.GLANCE),
        SCRAPE_SOIL(Cut.PIVOT), LEVER(Cut.PRESSURE);
        final String key="yard_"+name().toLowerCase(Locale.ROOT);
        final Cut fallback;
        Detail(Cut fallback) { this.fallback=fallback; }
    }

    record Rush(Vec3 at,Vec3 direction,double speed,double time) {}
    private static final double NEAR=.26;
    private static final Map<SwordMesh,Integer> POINTS=points();
    private final Vec3[] path;
    private final Cut cut;
    private final float pitch;
    private boolean answered;

    private MasterSound(Vec3[] path,Cut cut,float pitch) {
        this.path=path;
        this.cut=cut;
        this.pitch=pitch;
    }

    /** Choose a vertex on the indexed cutting surface. In particular the
     * forked Echo blade has no steel down the gap between its prongs. */
    private static Map<SwordMesh,Integer> points() {
        var result=new HashMap<SwordMesh,Integer>();
        for(var blade:SwordMesh.SCHOOL.values()) {
            var vertices=blade.vertices();
            int tip=-1;
            for(int index:blade.weapon()) if(tip<0 || vertices[index+2]<vertices[tip+2]) tip=index;
            if(tip>=0) result.put(blade,tip);
        }
        return Map.copyOf(result);
    }

    static Vec3[] path(SwordMesh blade,BladeSweep sweep,Vec3 foot) {
        var point=POINTS.get(blade);
        if(point==null) return new Vec3[0];
        var trace=new Vec3[sweep.frameCount()];
        for(int i=0;i<trace.length;i++) trace[i]=sweep.vertex(foot,i,point);
        return trace;
    }

    /** Use the fastest interval of the rendered cut for its air sound.
     * The tangent also determines the direction of the visible gust. */
    static @Nullable Rush fastest(Vec3[] trace) {
        int index=-1;
        double peak=1.e-6;
        for(int i=1;i<trace.length;i++) {
            double d=trace[i].distanceToSqr(trace[i-1]);
            if(d>peak) { peak=d; index=i; }
        }
        return index<0?null:between(trace[index-1],trace[index],trace.length-1,index);
    }

    private static Rush between(Vec3 a,Vec3 b,int steps,int i) {
        return new Rush(a.lerp(b,.5),b.subtract(a).normalize(),a.distanceTo(b)*steps,(i-.5)/steps);
    }

    /** A passing tip must be fast, outside the body and genuinely close.
     * The whole segment is rejected on a crossing, including a point which
     * passes all the way through the target inside a single sub-frame. */
    static @Nullable Rush near(Vec3[] trace,AABB box) {
        return near(trace,box,box);
    }

    static @Nullable Rush near(Vec3[] trace,AABB before,AABB now) {
        Rush best=null;
        var hull=before.minmax(now).inflate(NEAR);
        double distance=NEAR*NEAR;
        int steps=trace.length-1;
        for(int i=1;i<trace.length;i++) {
            var a=trace[i-1];
            var b=trace[i];
            if(!hull.contains(a) && !hull.contains(b) && hull.clip(a,b).isEmpty()) continue;
            // Distance from a moving point to linearly moving box faces is
            // convex on one segment. Solve in relative motion, including
            // the top of the box dropping independently during a crouch.
            double lo=0,hi=1;
            for(int k=0;k<16;k++) {
                double t=(lo+hi)/2;
                double u=(i-1+t)/steps;
                var p=a.lerp(b,t);
                double derivative=
                    slope(p.x,(b.x-a.x)*steps,before.minX,before.maxX,now.minX,now.maxX,u)
                    +slope(p.y,(b.y-a.y)*steps,before.minY,before.maxY,now.minY,now.maxY,u)
                    +slope(p.z,(b.z-a.z)*steps,before.minZ,before.maxZ,now.minZ,now.maxZ,u);
                if(derivative==0) { hi=lo=t; break; }
                if(derivative>0) hi=t;
                else lo=t;
            }
            double t=(lo+hi)/2;
            double u=(i-1+t)/steps;
            var p=a.lerp(b,t);
            double d=boxAt(before,now,u).distanceToSqr(p);
            if(d<1.e-7) return null;
            double speed=a.distanceTo(b)*steps;
            if(speed>=.65 && d<distance) {
                distance=d;
                best=new Rush(p,b.subtract(a).normalize(),speed,u);
            }
        }
        return best;
    }

    private static double slope(double p,double speed,double l,double r,double endL,double endR,double u) {
        double low=l+(endL-l)*u;
        if(p<low) return (p-low)*(speed-(endL-l));
        double high=r+(endR-r)*u;
        return p>high?(p-high)*(speed-(endR-r)):0;
    }

    private static AABB boxAt(AABB a,AABB b,double u) {
        if(a==b) return b;
        return new AABB(a.minX+(b.minX-a.minX)*u,a.minY+(b.minY-a.minY)*u,a.minZ+(b.minZ-a.minZ)*u,
            a.maxX+(b.maxX-a.maxX)*u,a.maxY+(b.maxY-a.maxY)*u,a.maxZ+(b.maxZ-a.maxZ)*u);
    }

    static Detail pass(Cut cut) {
        return switch(cut) {
            case THRUST -> Detail.PASS_POINT;
            case CUT -> Detail.PASS_HEAVY;
            default -> Detail.PASS_LIGHT;
        };
    }

    /** These short takes carry less energy than the school stroke.
     * Lift the quiet end without increasing the existing peak or range.
     * Faster blades still carry farther within the same local mix. */
    static double passGain(Detail pass,double speed) {
        double base=Math.min(.58,.25+speed*.032);
        double fraction=switch(pass) {
            case PASS_LIGHT->.72;
            case PASS_POINT->.54;
            case PASS_HEAVY->.41;
            default->0;
        };
        return base+(.58-base)*fraction;
    }

    static Cut cut(MasterTechniques.Strike stroke) {
        return stroke.heavy()?Cut.CUT:stroke.shape()==MasterTechniques.Shape.LANE?Cut.THRUST:
            stroke.mirrored()?Cut.RISE:Cut.SWING;
    }

    /** LANE describes target selection, not a thrust. Several opening
     * lanes are wide horizontal cuts. Use their actual travel, including
     * the narrow, forward-pointing Rime entry and Ember's falling blow. */
    static Cut edge(Cut hint,Rush release,Vec3[] path,float yaw,float pitch) {
        var delta=path[path.length-1].subtract(path[0]);
        if(hint==Cut.CUT || release.direction().y<-.52 && release.speed()>2.2
            || release.speed()>4.8 && pitch<.97) return Cut.CUT;
        if(hint==Cut.THRUST && delta.lengthSqr()<1.5
            && delta.dot(Vec3.directionFromRotation(0,yaw))>.18) return Cut.THRUST;
        return release.direction().y>.34 || hint==Cut.RISE?Cut.RISE:Cut.SWING;
    }

    static void open(ServerLevel level,SwordMaster owner,MastersRules.Move move,boolean form) {
        if(owner.isSilent()) return;
        var pace=SchoolCadence.of(owner.method().id());
        var at=owner.position().add(0,1.06,0);
        if(form) sound(level,at,SchoolReading.of(owner.school()).cue(),Cut.DRAW,.55,1);
        else if(SignatureSound.special(move))
            sound(level,at,AuraFx.family(owner.method().id()).art(),Cut.LOOSE,.57,1);
        else FenceSound.at(level,at,move==MastersRules.Move.BREAK_CAST?Cut.TURN:Cut.LOOSE,true,.65,pace.pitch);
    }

    static void plant(ServerLevel level,SwordMaster owner,SwordApproach route) {
        double stride=route.landing().distanceTo(route.foot());
        if(stride<.33 || owner.isSilent() || !owner.onGround() || owner.isInWater()) return;
        var state=owner.getBlockStateOn();
        if(state.isAir()) return;
        var surface=state.getSoundType();
        var at=owner.position();
        float gain=(float)Math.min(.5,.19+stride*.095);
        if(surface==SoundType.STONE) FenceSound.at(level,at,Cut.PLANT,true,gain,route.pace().pitch);
        else level.playSound(null,at.x,at.y,at.z,surface.getStepSound(),SoundSource.HOSTILE,gain,
            Math.clamp(route.pace().pitch,.78F,1.2F));
    }

    static void crescent(ServerLevel level,SwordMaster owner,Vec3 at) {
        if(!owner.isSilent()) sound(level,at,AuraFx.family(owner.method().id()).swing(),Cut.SWING,.83,1);
    }

    /** Each exchange opens with the school's own steel. The second,
     * fourth etc. cuts retain the physical thrust, cut or reverse sound. */
    static MasterSound release(ServerLevel level,SwordMaster owner,@Nullable BladeSweep sweep,
                               Cut cut,int index,double strength) {
        var method=owner.method().id();
        var blade=SwordMesh.SCHOOL.get(method);
        var points=owner.isSilent() || sweep==null || blade==null?new Vec3[0]:path(blade,sweep,owner.position());
        var motion=fastest(points);
        float pitch=SchoolCadence.of(method).pitch;
        if(motion!=null) {
            cut=edge(cut,motion,points,owner.edgeYaw(),pitch);
            double speed=Math.clamp(motion.speed()/7,.15,1.3);
            double gain=Math.min(.9,.34+strength*.24+speed*.16);
            double rate=.94+.1*speed-.13*(strength-.7);
            if(index%2==0) sound(level,motion.at(),AuraFx.family(method).swing(),cut,gain,rate);
            else FenceSound.at(level,motion.at(),cut,true,gain,pitch*rate);
        }
        return new MasterSound(points,cut,pitch);
    }

    void hit(ServerLevel level,SwordMaster owner,ServerPlayer player,double force) {
        if(answered || owner.isSilent()) return;
        var touch=WeaponPath.contact(owner,player);
        if(touch==null) return;
        answered=true;
        FenceSound.hit(level,player,touch.point(),force);
    }

    static void shield(ServerLevel level,SwordMaster owner,ServerPlayer player,int rest) {
        if(owner.isSilent()) return;
        var contact=WeaponPath.contact(owner,player);
        if(contact==null) return;
        var shield=player.getUseItem().get(DataComponents.BLOCKS_ATTACKS);
        if(rest>0) detail(level,contact.point(),Detail.LEVER,.79,.96);
        else if(shield==null || shield.blockSound().isEmpty())
            FenceSound.at(level,contact.point(),Cut.SHIELD,true,.54,SchoolCadence.of(owner.method().id()).pitch);
    }

    static void parry(ServerLevel level,SwordMaster owner,DamageSource source,Vec3 at) {
        if(owner.isSilent()) return;
        if(source.is(Aura.DAMAGE) || source.getDirectEntity() instanceof Projectile)
            sound(level,at,"aura_perfect_guard",Cut.GLANCE,.83,1);
        else FenceSound.at(level,at,Cut.STOP,true,.84,SchoolCadence.of(owner.method().id()).pitch);
    }

    /** Only an actual empty pass reaches this branch. A shield, armour,
     * immunity or a cancelled stroke must never sound like an escape. */
    void finish(ServerLevel level,SwordMaster owner,LivingEntity target) {
        if(answered || owner.isSilent() || path.length<2 || !owner.canHarmParticipant(target)
            || WeaponPath.contact(owner,target)!=null) return;
        if(scrape(level,owner)) return;
        if(!owner.hasLineOfSight(target)) return;
        var before=WeaponPath.previousBounds(target);
        var now=target.getBoundingBox();
        var air=near(path,before,now);
        if(air==null || !clear(level,owner,air.at(),boxAt(before,now,air.time()).getCenter())) return;
        var event=pass(cut);
        detail(level,air.at(),event,passGain(event,air.speed()),.8+.2*pitch);
        var turn=air.direction();
        level.sendParticles(ParticleTypes.CLOUD,air.at().x,air.at().y,air.at().z,
            0,turn.x,turn.y,turn.z,.086);
    }

    private static boolean clear(ServerLevel level,SwordMaster owner,Vec3 from,Vec3 to) {
        return level.clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,owner))
            .getType()==HitResult.Type.MISS;
    }

    /** Trace one actual point through the block collision shapes in order.
     * No additional hitboxes, block changes or guessed impact radius. */
    private boolean scrape(ServerLevel level,SwordMaster owner) {
        for(int i=1;i<path.length;i++) {
            var a=path[i-1];
            var b=path[i];
            if(a.distanceToSqr(b)<1.e-5) continue;
            var cell=BlockPos.containing(a);
            var end=BlockPos.containing(b);
            if(!level.hasChunkAt(cell) || !level.hasChunkAt(end)) return true;
            if(cell.equals(end) && level.getBlockState(cell).isAir()) continue;
            var hit=level.clip(new ClipContext(a,b,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,owner));
            if(hit.getType()==HitResult.Type.MISS) continue;
            if(hit.isInside()) return true;
            var state=level.getBlockState(hit.getBlockPos());
            var surface=material(state);
            if(surface==null) return true;
            var point=hit.getLocation();
            var ray=between(a,b,path.length-1,i);
            double angle=Math.abs(ray.direction().dot(Vec3.atLowerCornerOf(hit.getDirection().getUnitVec3i())));
            detail(level,point,surface,Math.min(.69,.2+angle*.17+ray.speed()*.04),.89+.17*angle);
            if(surface==Detail.SCRAPE_METAL)
                level.sendParticles(ParticleTypes.CRIT,point.x,point.y,point.z,3,.04,.02,.04,.065);
            else level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,state),
                point.x,point.y,point.z,3,.06,.04,.06,.035);
            return true;
        }
        return false;
    }

    static @Nullable Detail material(BlockState state) {
        var type=state.getSoundType();
        // Iron has its own sound family. Check the struck block before
        // tool tags, which group iron furnishings with stone and ores.
        if(type==SoundType.IRON || type==SoundType.METAL || type==SoundType.CHAIN || type==SoundType.ANVIL
            || type==SoundType.NETHERITE_BLOCK || type==SoundType.HEAVY_CORE || type==SoundType.LANTERN
            || type==SoundType.COPPER || type==SoundType.COPPER_GRATE || type==SoundType.COPPER_BULB
            || type==SoundType.COPPER_GOLEM_STATUE) return Detail.SCRAPE_METAL;
        if(type==SoundType.WOOD || type==SoundType.NETHER_WOOD || type==SoundType.CHERRY_WOOD
            || type==SoundType.BAMBOO_WOOD) return Detail.SCRAPE_WOOD;
        if(state.is(BlockTags.MINEABLE_WITH_SHOVEL)) return Detail.SCRAPE_SOIL;
        if(state.is(BlockTags.MINEABLE_WITH_PICKAXE)) return Detail.SCRAPE_STONE;
        return null;
    }

    private static void detail(ServerLevel level,Vec3 at,Detail cue,double gain,double pitch) {
        sound(level,at,cue.key,cue.fallback,gain,pitch);
    }

    private static void sound(ServerLevel level,Vec3 at,String key,Cut fallback,double gain,double pitch) {
        var event=WildercordSounds.kit(key);
        if(event==null) FenceSound.at(level,at,fallback,true,gain,pitch);
        else level.playSound(null,at.x,at.y,at.z,event,SoundSource.HOSTILE,(float)gain,(float)pitch);
    }
}
