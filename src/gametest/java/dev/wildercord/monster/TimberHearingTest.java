package dev.wildercord.monster;

import dev.wildercord.aura.world.TimberSound;
import dev.wildercord.gametest.CombatGallery;
import dev.wildercord.world.sites.SoundCheck;
import dev.wildercord.world.sites.StreetSoundRoll;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.monster.TimbermaulRules.*;

/** A nearby observer hears the impact of a claw on a target only if
 * the swinging paw took health. Movement and cover are real. The fixtures
 * only choose the opening move, and the moment the challenger steps. */
public final class TimberHearingTest extends CombatGallery {
    private enum Pass {
        NAIL(RAKE,2.58,25,true), SIDESTEP(RAKE,2.58,25,false),
        BITE(SNAP,2.58,23,true), EMPTY(SNAP,2.58,23,false),
        GROUND(CRUSH,2.58,25,true), TURN(CRUSH,2.58,25,false),
        LAND(POUNCE,7.62,36,true), PINE(POUNCE,7.62,36,false),
        RUN(CHARGE,7.62,39,true), WALL(CHARGE,7.62,38,false),
        LOG_ROLL(LOG,7.62,49,true), DUST(DIG,-4,25,true),
        MAUL(HUG,HUG_AHEAD,43,true), ESCAPE(HUG,HUG_AHEAD,25,false);
        final int move,stop;
        final double range;
        final boolean harm;
        Pass(int move,double range,int stop,boolean harm){
            this.move=move;this.range=range;this.stop=stop;this.harm=harm;
        }
    }
    private final List<Vec3> blows=new ArrayList<>();
    private long began;
    private TimbermaulBear bear;
    private float health;
    private volatile Pass pass;
    private volatile boolean done;
    private int picture;
    private Vec3 sweep;
    private static boolean relevant(String k){
        return k.startsWith("timbermaul_") || k.startsWith("matter_") || k.equals("yard_check")
            || k.equals("yard_plates") || k.startsWith("minecraft:entity.polar_bear.")
            || k.startsWith("minecraft:entity.ravager.") || k.startsWith("minecraft:entity.fox.")
            || k.startsWith("minecraft:entity.hoglin.") || k.equals("minecraft:block.wood.break");
    }
    private void pine(boolean standing){
        for(int y=0;y<7;y++)level.setBlockAndUpdate(center.offset(0,y,4),
            (standing?Blocks.SPRUCE_LOG:Blocks.AIR).defaultBlockState());
    }
    private void enter(Pass p){
        pass=p;done=false;
        began=level.getGameTime();
        blows.clear();sweep=null;
        challenger(origin.add(0,0,p.range));
        health=target.getHealth();
        bear=MonsterContent.TIMBERMAUL_BEAR.create(level,EntitySpawnReason.COMMAND);
        actor=bear;
        actor.snapTo(origin.x,origin.y,origin.z,0,0);
        actor.setYHeadRot(0);actor.setYBodyRot(0);actor.setOnGround(true);
        check(level.addFreshEntity(bear),"no bear");
        actor.setTarget(target);
        bear.mood(p.move==HUG);
        check(bear.begin(level,target,p.move),"no action "+p);
        if(p.move==RAKE)sweep=TimberRake.tip(origin,new Vec3(0,0,1),bear.side(),0);
    }

    @Override protected void verifyTick(){
        var p=pass;
        if(p==null || done)return;
        int t=(int)(level.getGameTime()-began);
        if(p==Pass.PINE && t==POUNCE_TELL+1 || p==Pass.WALL && t==4)pine(true);
        if(!p.harm && p!=Pass.PINE && p!=Pass.WALL && p!=Pass.TURN &&
             t==bear.tell()-5)moveTarget(origin.add(8,0,2));
        if(p==Pass.TURN && t==10)
            check(actor.hurtServer(level,level.damageSources().playerAttack(target),12),"could not topple");
        if(target.getHealth()<health){
            check(p.harm && target.getLastDamageSource()!=null && target.getLastDamageSource().getEntity()==bear,
                p+" unexpected damage at "+t);
            var at=target.getBoundingBox().getCenter();
            blows.add(at);
            System.out.println("BEAR IMPACT "+p+" age="+t+" hp="+(health-target.getHealth())+" at="+at);
        }
        health=target.getHealth();
        if(t>=p.stop){
            check(p.harm==!blows.isEmpty(),p+" damage");
            if(p==Pass.MAUL)check(blows.size()==2 && bear.move()==PINNED,"hug lost its second bite");
            if(p==Pass.PINE || p==Pass.WALL)check(!bear.noPhysics && bear.move()==DAZED,p+" passed through pine");
            if(p==Pass.TURN)check(bear.move()==TOPPLED,"not down");
            done=true;
        }
    }

    private void checkPass(Pass p,SoundCheck ear){
        var requested=ear.requested().stream().filter(TimberHearingTest::relevant).toList();
        var heard=ear.active().stream().filter(a->relevant(a.key())).toList();
        var keys=heard.stream().map(SoundCheck.Cue::key).toList();
        check(requested.equals(keys),p+" missing real channels "+requested+" vs "+heard);
        check(keys.stream().noneMatch(k->k.startsWith("minecraft:")),p+" old call "+keys);
        check(!keys.isEmpty() && keys.getFirst().equals(TimberSound.warn(p.move).key()),p+" warning "+keys);
        for(var cue:heard)check(cue.volume()>0 && cue.pitch()>0 && cue.range()>0,p+" silent "+cue);
        var hit=heard.stream().filter(a->a.key().equals("yard_check")).toList();
        check(hit.size()==blows.size(),p+" body impacts "+keys+" vs "+blows);
        for(int i=0;i<hit.size();i++)check(hit.get(i).source().distanceTo(blows.get(i))<.249,
            p+" body source "+hit.get(i)+" vs "+blows.get(i));
        String released=switch(p){
            case NAIL,SIDESTEP->"timbermaul_claw";
            case BITE,EMPTY,MAUL->"timbermaul_bite";
            case TURN->"timbermaul_hurt";
            case GROUND->"matter_slam";
            case LAND,RUN->"timbermaul_paw";
            case WALL,PINE->"matter_crush";
            case DUST->"matter_slide";
            case ESCAPE->"timbermaul_breath";
            case LOG_ROLL->"matter_snap";
        };
        check(keys.contains(released),p+" missing "+released+" "+keys);
        if(sweep!=null){
            var claw=heard.stream().filter(a->a.key().equals("timbermaul_claw")).toList();
            check(claw.size()==1 && claw.getFirst().source().distanceTo(sweep)<.224,p+" off the paw "+claw+" "+sweep);
        }
        if(p==Pass.PINE || p==Pass.WALL)check(!keys.contains("timbermaul_bite"),"bit through tree");
        if(p==Pass.TURN)check(!keys.contains("yard_check") && keys.stream().filter("matter_slam"::equals).count()==1,
            p+" reared attack survived interrupt");
        if(p==Pass.MAUL)check(keys.indexOf("timbermaul_bite")>keys.indexOf("yard_check"),"bite preceded pin");
        System.out.println("TIMBER MATCH "+p+" voices="+keys+" injuries="+blows.size());
    }

    @Override protected void record(){
        server(()->camera(-6.2,1.9,6.36,0,1.62,2.33));
        client.waitTicks(8);
        try(var check=new SoundCheck(client);var roll=new StreetSoundRoll(client)){
            for(var p:Pass.values()){
                if(p==Pass.DUST || p==Pass.MAUL){
                    server(()->camera(-4.35,1.9,p==Pass.DUST?-4.9:4.85,0,1.29,p==Pass.DUST?-2.23:1.75));
                    client.waitTicks(5);
                }
                check.clear();
                server(()->enter(p));
                for(int i=0;i<92 && !done;i++){
                    client.waitTicks(1);
                    client.runOnClient(mc->{
                        check.poll(mc);
                        if(roll.enabled())roll.render(mc,String.format(Locale.ROOT,"timber_%04d",picture++),p.name());
                    });
                    roll.throttle();
                }
                until(()->done,5);
                server(()->{clear();if(p==Pass.PINE || p==Pass.WALL)pine(false);});
                client.waitTicks(3);
                checkPass(p,check);
            }
        }
    }
}
