package dev.wildercord.aura.world;

import dev.wildercord.aura.AuraFx;
import dev.wildercord.gametest.CombatGallery;
import dev.wildercord.world.sites.SoundCheck;
import dev.wildercord.world.sites.StreetSoundRoll;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** One native spectator and a simulated server challenger. Observe real
 * school entries, choose escapes from the announced steel, and compare
 * server contact to the client's active positional channels. */
public final class MasterHearingTest extends CombatGallery {
    private enum Scene {
        HIT("yard_check"), FAR(""), BRUSH("yard_pass_light"), FALL("yard_pass_heavy"),
        POINT("yard_pass_point"), STONE("yard_scrape_stone",Blocks.STONE),
        WOOD("yard_scrape_wood",Blocks.OAK_PLANKS), METAL("yard_scrape_metal",Blocks.IRON_BLOCK),
        SOIL("yard_scrape_soil",Blocks.DIRT);
        final String answer;
        final Block material;
        Scene(String answer) { this(answer,null); }
        Scene(String answer,Block material) { this.answer=answer; this.material=material; }
    }
    private record Note(String key,Vec3 mark) {}
    private final List<Note> expected=new ArrayList<>();
    private SwordMaster master;
    private volatile BlockPos wall;
    private int visibleTicks;
    private Vec3[] approach;
    private Vec3 response,landing;
    private Scene scene;
    private String name;
    private int school,impact,image;
    private volatile long began;
    private volatile boolean done;

    @Override protected void record() {
        server(() -> camera(-2.4,.55,5.2,0,1.15,2.9));
        client.waitTicks(7);
        shot("master_hearing");
        try(var rig=new MasterLens(client);var watch=new SoundCheck(client);var film=new StreetSoundRoll(client)) {
            for(int i=0;i<MastersRules.SCHOOLS;i++) listen(watch,film,i,Scene.HIT);
            listen(watch,film,MastersRules.GALE,Scene.BRUSH);
            listen(watch,film,MastersRules.EMBER,Scene.FALL);
            listen(watch,film,MastersRules.RIME,Scene.POINT);
            for(var trial:List.of(Scene.FAR,Scene.STONE,Scene.WOOD,Scene.METAL,Scene.SOIL))
                listen(watch,film,MastersRules.GALE,trial);
            System.out.println("Master channels: 16 natural entries, three actual passes, four surfaces, one clean miss");
        }
    }

    private void listen(SoundCheck watch,StreetSoundRoll film,int index,Scene trial) {
        watch.clear();
        visibleTicks=0;
        server(() -> {
            scene=trial;
            school=index;
            name=MastersRules.schoolId(school)+"_"+trial.name().toLowerCase(Locale.ROOT);
            expected.clear();
            wall=null;
            response=null;
            began=-1;
            done=false;
            challenger(origin.add(0,0,4));
            master=AuraWorld.SWORD_MASTER.create(level,EntitySpawnReason.COMMAND);
            check(master!=null,name+" missing master");
            actor=master;
            if(MethodsBMasters.owns(school)) master.setPackSchool(school);
            else master.setDiscipline(school);
            master.snapTo(origin.x,origin.y,origin.z,0,0);
            level.addFreshEntity(master);
            master.mobInteract(target,InteractionHand.MAIN_HAND);
            master.mobInteract(target,InteractionHand.MAIN_HAND);
            check(SwordMaster.ready(target)==1,name+" trial refused");
            master.setTarget(target);
        });
        for(int i=0;!done && i<125;i++) frame(watch,film);
        until(() -> done,5);
        if(trial.material!=null){
            check(visibleTicks>=3,name+" late client surface "+visibleTicks);
            System.out.println("MASTER FIXTURE "+name+" client block present for "+visibleTicks+" pre-impact ticks");
        }
        // Include the reaction and the particles in the film. The
        // second strike of the fastest opening follows seven ticks later.
        frame(watch,film);
        frame(watch,film);
        compare(watch);
        if(film.enabled())for(int i=0;i<2;i++)frame(watch,film);
        server(() -> {
            clear();
            if(wall!=null) level.removeBlock(wall,false);
        });
        client.waitTicks(5);
    }

    private void frame(SoundCheck watch,StreetSoundRoll film) {
        client.waitTicks(1);
        client.runOnClient(mc -> {
            watch.poll(mc);
            var cell=wall;
            if(cell!=null && !done && mc.level!=null && mc.level.getBlockState(cell).is(scene.material))
                visibleTicks++;
            if(film.enabled() && began>=0)
                film.render(mc,String.format(Locale.ROOT,"master_hearing_%04d",image++),name);
        });
        film.throttle();
    }

    @Override protected void verifyTick() {
        if(done) return;
        if(began<0) {
            if(!master.state(AuraFighter.WINDUP)) return;
            check(master.started() && master.canHarmParticipant(target),name+" not accepted");
            var combo=SchoolForms.byId(SchoolForms.FIRST+SchoolForms.PER_SCHOOL*school).combo();
            check(master.technique()==combo.id() && master.edgeTick()==combo.impact(0),
                name+" wrong opening "+master.technique());
            began=level.getGameTime()-(long)master.attackElapsed(0);
            impact=master.edgeTick();
            landing=master.edgeFoot();
            float yaw=master.edgeYaw();
            var method=MastersRules.schoolId(school);
            var edge=BladeMotion.of(master,impact)
                .sweep(yaw,master.getScale(),master.getMainArm()==HumanoidArm.LEFT);
            var path=MasterSound.path(SwordMesh.SCHOOL.get(method),edge,landing);
            var peak=MasterSound.fastest(path);
            check(peak!=null,name+" no moving steel");
            expected.add(new Note(SchoolReading.of(school).cue(),master.position().add(0,1.06,0)));
            expected.add(new Note(AuraFx.family(method).swing(),peak.at()));
            if(scene.answer.startsWith("yard_pass_")) stepAside(path,edge);
            else if(scene!=Scene.HIT) {
                moveTarget(landing.add(Vec3.directionFromRotation(0,yaw).scale(6)));
                if(scene.material!=null) {
                    // The stance and aim are already locked. Place the
                    // selected flank now to give the client time to mesh it.
                    chooseWall(path);
                    check(level.setBlockAndUpdate(wall,scene.material.defaultBlockState()),name+" fixture");
                }
            }
        }
        long elapsed=level.getGameTime()-began;
        if(elapsed<impact) {
            check(master.edgeTick()==impact && master.edgeFoot().distanceToSqr(landing)<.001,name+" intent changed");
            check(target.getHealth()==HEALTH,name+" premature hit");
            return;
        }
        check(elapsed==impact && master.position().distanceToSqr(landing)<.0025,name+" lost plant");
        if(wall!=null) verifySurface();
        var touch=WeaponPath.contact(master,target);
        if(scene==Scene.HIT) {
            check(target.getHealth()<HEALTH && touch!=null,name+" missed stationary challenger");
            response=touch.point();
        } else check(target.getHealth()==HEALTH && touch==null,name+" false contact");
        if(!scene.answer.isEmpty()) expected.add(new Note(scene.answer,response));
        System.out.println("MASTER "+name+" hp="+target.getHealth()+" contact="+touch+" response="+response);
        done=true;
    }

    /** The whole steel, not only the point, must clear the player's body.
     * Leave at least ten centimetres between the nearest tip and the box. */
    private void stepAside(Vec3[] path,BladeSweep edge) {
        for(int i=1;i<path.length;i++) {
            Vec3 p=path[i-1].lerp(path[i],.5);
            if(p.y-origin.y>2 || p.y-origin.y<-.1) continue;
            var radial=p.subtract(landing).multiply(1,0,1).normalize();
            for(double d:new double[]{.50,.46,.56,.4}) for(int off:new int[]{0,45,-45,90,-90,135,-135,180}) {
                var aim=p.add(radial.yRot((float)Math.toRadians(off)).scale(d));
                var at=new Vec3(aim.x,origin.y,aim.z);
                if(at.subtract(landing).horizontalDistance()<1.6) continue;
                var body=target.getBoundingBox().move(at.subtract(target.position()));
                var pass=MasterSound.near(path,body);
                if(pass==null || body.distanceToSqr(pass.at())<.01 || edge.hits(landing,body.inflate(.02))
                    || observer.getEyePosition().distanceTo(pass.at())>5.5) continue;
                response=pass.at();
                moveTarget(at);
                return;
            }
        }
        throw new AssertionError(name+" no close escape");
    }

    /** Use an actual entry through a block face, clear of the eye line
     * and the master's approach. Only that block changes between runs. */
    private void chooseWall(Vec3[] path) {
        for(int i=1;i<path.length;i++) {
            var cell=BlockPos.containing(path[i]);
            var block=new AABB(cell);
            if(block.contains(path[0]) || block.distanceToSqr(landing.add(0,1,0))<.81
                || block.inflate(.25).clip(landing.add(0,master.getEyeHeight(),0),target.getEyePosition()).isPresent()) continue;
            var hit=block.clip(path[i-1],path[i]);
            if(hit.isEmpty()) continue;
            wall=cell;
            approach=path;
            response=hit.get();
            return;
        }
        throw new AssertionError(name+" no flank crossed");
    }

    /** Check the first real collision along the announced edge. Another
     * wall or an earlier floor strike must not satisfy a material trial. */
    private void verifySurface() {
        for(int i=1;i<approach.length;i++) {
            var hit=level.clip(new ClipContext(approach[i-1],approach[i],ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,master));
            if(hit.getType()==HitResult.Type.MISS) continue;
            var state=level.getBlockState(hit.getBlockPos());
            System.out.println("MASTER SURFACE "+name+" "+state+" at "+hit.getLocation()+" "+hit.getBlockPos());
            check(!hit.isInside() && wall.equals(hit.getBlockPos()) && state.is(scene.material),
                name+" other first surface "+state+" "+hit.getBlockPos()+" expected "+wall);
            check(hit.getLocation().distanceTo(response)<.001,name+" different crossing "+hit.getLocation());
            return;
        }
        throw new AssertionError(name+" no crossed surface");
    }

    private static boolean relevant(String key) {
        return key.equals("yard_draw") || key.equals("yard_check") || key.equals("yard_plates")
            || key.equals("yard_shield") || key.equals("yard_lever") || key.startsWith("yard_pass_")
            || key.startsWith("yard_scrape_") || key.equals("yard_swing") || key.equals("yard_thrust")
            || key.equals("yard_cut") || key.equals("yard_rise") || key.startsWith("aura_") && key.endsWith("_swing");
    }

    private void compare(SoundCheck watch) {
        String warning=expected.getFirst().key();
        var sent=watch.requested().stream().filter(id -> relevant(id) || id.equals(warning)).toList();
        var heard=watch.active().stream().filter(c -> relevant(c.key()) || c.key().equals(warning)).toList();
        var wanted=expected.stream().map(Note::key).toList();
        check(sent.equals(wanted),name+" requested "+sent+" expected "+wanted);
        check(heard.stream().map(SoundCheck.Cue::key).toList().equals(wanted),name+" active "+heard);
        check(heard.getFirst().tick()<heard.get(1).tick(),name+" warning and release collapsed");
        for(int i=0;i<heard.size();i++) {
            var cue=heard.get(i);
            var note=expected.get(i);
            check(cue.source().distanceTo(note.mark())<.25,name+" wrong location "+cue+" vs "+note);
            if(i>1) check(Math.abs(cue.tick()-heard.get(1).tick())<=1,name+" delayed response "+heard);
            if(cue.key().startsWith("yard_pass_")) {
                // Cancel the observer's common hostile-volume control.
                double gain=cue.volume()*.55/heard.getFirst().volume();
                double minimum=switch(scene){case BRUSH->.49; case FALL->.39; case POINT->.43;
                    default->throw new AssertionError(name+" unexpected close pass");};
                check(gain>=minimum && gain<=.581,name+" close-pass gain "+gain);
            }
        }
    }
}
