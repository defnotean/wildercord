package dev.wildercord.aura.world;

import dev.wildercord.client.render.FolkPortrait;
import dev.wildercord.world.dungeons.BuildingGallery;
import java.util.List;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.Blocks;

import static dev.wildercord.aura.world.SectCast.*;
import static dev.wildercord.aura.world.SectDuty.*;

/**
 * Full length views of the Ember court, from the novice to the gardener.
 * This separate studio keeps the existing class, conversation and timetable
 * tests intact. Only one person occupies the mark. A profile cannot hide
 * another student, and a hand-held tool is never substituted by the camera.
 */
public final class SchoolProfilePlayTest extends BuildingGallery {
    // Values measured from the full moving silhouette in blocks, including
    // the sweep of the long hems, sword tassels and the brim of the straw hat.
    // Bearing is in degrees. The depth of the near foot matters at this FOV.
    private record Study(SectCast person, double bearing, double range, double eye, double aim,
                         double side, SectDuty job, double workRange, double workAim, SectDuty load) {}

    private static final List<Study> COURT=List.of(
        new Study(READER,        6,4.39,.99,.93,4.75,COPY,       4.77,.94,STUDY),
        new Study(INTERMEDIATE, -9,5.02,1.19,1.06,5.69,HUNT,     6.32,1.16,HAUL),
        new Study(INNER,       -10,5.32,.85,1.12,5.75,DRAW_WATER,6.35,1.10,WATER),
        new Study(RINGER,      -13,5.18,1.05,1.04,5.61,BELL,     5.55,1.08,DELIVER),
        new Study(SENTINEL,    -12,5.61,1.06,1.15,6.06,WATCH,    6.01,1.17,FETCH),
        new Study(INSTRUCTOR,   -7,5.52,.90,1.16,6.13,STUDY,     6.28,1.22,EAT),
        new Study(ELDER,        -9,5.38,.97,1.11,6.26,DRILL,     7.32,1.41,EAT),
        new Study(ARCHIVIST,   -10,5.04,.89,1.06,5.63,COPY,      5.59,1.09,EAT),
        new Study(SWEEPER,      -8,4.79,.90,.98,5.39,SWEEP,      5.28,.98,DELIVER),
        new Study(GARDENER,    -13,4.52,.90,.94,4.99,GARDEN,     5.13,.89,DELIVER)
    );
    // Pupil cameras are matched in pairs. The only change between work
    // and the return journey is which shoulder faces the lens. Include
    // the lifted fishing rod. The line below the water is out of view.
    private record Pupil(SectCast person, SectDuty job, SectDuty load, double range, double eye, double aim) {}
    private static final List<Pupil> PUPILS=List.of(
        new Pupil(NOVICE,   SWEEP,     FETCH,     5.15,1.10,.98),
        new Pupil(COPYIST,  COPY,      STUDY,     4.91,1.08,.98),
        new Pupil(ORCHARD,  GARDEN,    DELIVER,   4.87,1.05,.95),
        new Pupil(SPRINTER, HUNT,      HAUL,      6.12,1.18,1.05),
        new Pupil(VOTARY,   DRAW_WATER,WATER,     5.73,1.16,.96),
        new Pupil(RUNNER,   DELIVER,   PROVISIONS,5.18,1.13,.98),
        new Pupil(SLEEPER,  GARDEN,    FETCH,     5.31,1.15,1.01),
        new Pupil(DANCER,   LEISURE,   WATER,     4.92,1.06,.94),
        new Pupil(HERBALIST,COOK,      SERVE,     4.98,1.09,.98),
        new Pupil(WANDERER, SWEEP,     HAUL,      5.31,1.12,1.01),
        new Pupil(ANGLER,   FISH,      CREEL,     7.71,1.24,1.19)
    );
    private int id;

    @Override protected int fieldOfView(){return 30;}
    @Override protected int delay(boolean first){return first?42:9;}
    @Override protected int distance(){return 5;}

    private void place(SectCast who){
        var mark=BlockPos.containing(pos(0,0,0));
        var member=AuraWorld.SECT_MEMBER.create(level,EntitySpawnReason.STRUCTURE);
        check(member!=null,"missing "+who);
        member.setNoAi(true);
        member.assign("ember",who.rank,who.ordinal(),who.nameIn(14331),0,mark,mark,mark,mark);
        member.attend(IDLE);
        check(level.addFreshEntity(member),"spawn "+who);
        id=member.getId();
    }

    private void duty(SectCast who,SectDuty duty){
        server(()->{
            var member=(SectMember)level.getEntity(id);
            check(member!=null && member.person()==who,"wrong sitter "+who);
            // Fit the material to the tool. The angler's line reaches
            // out over both tiles. Cover them again before the return.
            for(int z=1;z<=2;z++){
                var surface=BlockPos.containing(pos(0,-1,z));
                level.setBlock(surface.below(),Blocks.STONE.defaultBlockState(),2);
                var block=duty==FISH || z==1 && duty==DRAW_WATER?Blocks.WATER:
                        z==1 && duty==GARDEN?Blocks.DIRT:Blocks.POLISHED_ANDESITE;
                level.setBlock(surface,block.defaultBlockState(),2);
            }
            member.attend(duty);
        });
        client.waitFor(mc->mc.level.getEntity(id) instanceof SectMember m
                && m.person()==who && m.duty()==duty,96);
    }

    private void shoot(SectCast who,String label,SectDuty duty,double angle,double range,double y,double aim){
        double theta=Math.toRadians(angle);
        view(who.rig()+"_"+label,Math.sin(theta)*range,y,Math.cos(theta)*range,0,aim,0);
        client.runOnClient(mc->{
            var m=(SectMember)mc.level.getEntity(id);
            check(m!=null && m.duty()==duty && m.person()==who,"stale pose "+label);
            check(m.school()==MastersRules.EMBER && m.rank()==who.rank,"wardrobe "+label);
            check(m.position().distanceToSqr(pos(0,0,0))<.001,"off the mark "+label);
            long elapsed=m.level().getGameTime()-m.changed();
            check(elapsed>=5,"unfinished duty transition "+label);
            // Capture the actual task before a break can show the idle keepsake.
            if(duty!=IDLE)check(elapsed<120,"work break during "+label);
            var state=new LivingEntityRenderState();
            state.x=m.getX();
            state.y=m.getY();
            state.z=m.getZ();
            state.ageInTicks=m.tickCount;
            FolkPortrait.extract(m,state,0);
            check(who.rig().equals(FolkPortrait.displayedRig(state)),"unexpected rig "+label);
            System.out.println("SCHOOL PROFILE "+who+" "+label+" "+duty+
                    " elapsed="+elapsed+" height="+who.height+" body="+m.getBoundingBox());
        });
    }

    @Override protected void record(){
        twoRows("school_profile",16);
        time(6400);
        // The unobstructed studio floor and background extend around to
        // the side angle. Keep a visible grid for checking both soles.
        server(()->{
            for(int i=-14;i<=14;i++)for(int y=0;y<10;y++){
                level.setBlock(BlockPos.containing(pos(i,y,-8)),Blocks.SMOOTH_QUARTZ.defaultBlockState(),2);
                level.setBlock(BlockPos.containing(pos(-9,y,i)),Blocks.SMOOTH_QUARTZ.defaultBlockState(),2);
            }
        });
        for(var row:COURT){
            server(()->place(row.person));
            duty(row.person,IDLE);
            shoot(row.person,"still",IDLE,row.bearing,row.range,row.eye,row.aim);
            shoot(row.person,"side",IDLE,72,row.side,row.aim+.09,row.aim-.035);
            duty(row.person,row.job);
            shoot(row.person,row.job.name().toLowerCase(java.util.Locale.ROOT),row.job,
                    20,row.workRange,row.workAim+.16,row.workAim);
            duty(row.person,row.load);
            shoot(row.person,"carry",row.load,-19,Math.max(row.side+.22,row.range*1.19),row.aim+.19,row.aim+.028);
            server(()->level.getEntity(id).discard());
        }
        for(var row:PUPILS){
            var who=row.person;
            String number=String.format(java.util.Locale.ROOT,"%02d_",who.ordinal()+1);
            server(()->place(who));
            duty(who,row.job);
            shoot(who,number+"work",row.job,20,row.range,row.eye,row.aim);
            duty(who,row.load);
            shoot(who,number+"carry",row.load,-20,row.range,row.eye,row.aim);
            server(()->level.getEntity(id).discard());
        }
        System.out.println("SCHOOL PROFILE ten court studies and eleven pupil pairs");
    }
}
