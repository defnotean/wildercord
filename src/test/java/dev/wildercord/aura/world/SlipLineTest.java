package dev.wildercord.aura.world;

import dev.wildercord.world.sites.oathhold.GamesRoad;
import dev.wildercord.world.sites.oathhold.SandCard;
import dev.wildercord.world.sites.oathhold.TrialPair;
import java.util.Arrays;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** A near miss has two witnesses. Steel would have struck the old
 * place, and clears both students throughout the actual step. */
class SlipLineTest {
    private static final Vec3 MARK=new Vec3(-29_922_421.5,104,28_711_152.5);
    private static int[] lessons(){
        int answer=ExchangeRead.OPEN|ExchangeRead.EARLY;
        return new int[]{1,3,5,6,8,
            answer|ExchangeRead.Turn.PRESS.ordinal()<<25,
            answer|ExchangeRead.Turn.LET_PASS.ordinal()<<25,
            answer|ExchangeRead.Turn.FALSE_RETURN.ordinal()<<25};
    }

    private static AABB partner(FencingPass.Motion m,boolean lead,int code,float ground){
        var at=new Vector3f(-m.x(!lead),ground,-m.z(!lead)-24)
            .rotateY((180-SectSparring.bearing(code))*FighterRig.RAD).div(16);
        return new AABB(-.3,0,-.3,.3,1.92,.3).move(MARK.add(at.x,at.y,at.z));
    }

    @Test void aStepRatherThanAWildSwingCreatesTheOpening(){
        int count=0;
        float[] mat=new float[100];
        Arrays.fill(mat,1);
        var carpet=new FencingGround(mat);
        for(int school=0;school<16;school++)for(int lesson:lessons())for(int turn=0;turn<4;turn++){
            int first=12+(turn&2);
            int code=lesson|(turn&1)<<4|turn<<23|(turn<2?14:92)<<7|(turn%2==1?96:12)<<14;
            var pass=new FencingPass(school,first,code);
            var ground=turn==0 || turn==3?carpet:FencingGround.FLAT;
            float rise=ground==carpet?1:0;
            var key=pass.beats().stream().filter(b->b.cue()==FencingPass.Cue.MISS).findFirst().orElseThrow();
            var swing=pass.sample(key.tick()-.5F);
            int t=swing.from().tick();
            var set=pass.sample(t);
            float cue=set.intentTime();
            assertTrue(cue>t && cue<key.tick());
            assertEquals(cue,swing.intentTime(),.0001);
            boolean hitOld=false;
            for(boolean lead:new boolean[]{true,false}){
                int seat=pass.leader()^(lead?0:1);
                var steel=SwordMesh.practice(school,turn==3?3:(seat&1)+2);
                float h=SectCast.at(seat).height;
                var still=partner(set,lead,code,rise);
                var previous=still;
                for(int tick=t+1;tick<=key.tick();tick++){
                    var m=pass.sample(tick);
                    var now=partner(m,lead,code,rise);
                    var end=PracticeLane.frame(m,lead,code,h,steel,ground);
                    var swath=PracticeLane.path(pass,tick,lead,code,h,steel,ground,end);
                    assertNull(swath.touch(MARK,previous,now),"hit a moving partner "+school+" / "+lesson+" / "+seat);
                    if(lead==swing.initiator() && !hitOld)hitOld=swath.touch(MARK,still,still)!=null;
                    previous=now;
                }
            }
            assertTrue(hitOld,"wild swing "+school+" / "+lesson+" / "+turn);
            count++;
        }
        assertEquals(512,count);
    }


    private static int exhibition(FencingPass pass,int first,SectCast red,SectCast blue,
                                  SwordMesh swordWest,SwordMesh swordEast){
        int slips=0;
        for(var beat:pass.beats())if(beat.cue()==FencingPass.Cue.MISS){
            var lift=pass.sample(beat.tick()-.01F);
            boolean lead=lift.initiator(),west=lead==(pass.leader()==0);
            int code=first|((west?3:1)<<23);
            var blade=west?swordWest:swordEast;
            float h=(west?red:blue).height,other=(west?blue:red).height;
            var set=pass.sample(lift.from().tick());
            // The citizen's standing bounds are 1.95 high. Require
            // the cut to reach below a short pupil's crown as well.
            var old=partner(set,lead,code,0).expandTowards(0,.03,0);
            var still=new AABB(old.minX,old.minY,old.minZ,old.maxX,
                Math.min(old.maxY,old.minY+30.5F*other/16),old.maxZ);
            boolean threatened=false;
            for(int tick=lift.from().tick()+1;tick<=beat.tick();tick++){
                var move=pass.sample(tick);
                var now=partner(move,lead,code,0).expandTowards(0,.03,0);
                var pose=PracticeLane.frame(move,lead,code,h,blade,FencingGround.FLAT);
                var sweep=PracticeLane.path(pass,tick,lead,code,h,blade,FencingGround.FLAT,pose);
                assertNull(sweep.touch(MARK,old,now),"exhibition contact "+red+" vs "+blue+" / "+pass.style());
                if(!threatened)threatened=sweep.hits(MARK,still);
                old=now;
            }
            assertTrue(threatened,"out of measure "+red+" vs "+blue+" / "+pass.style());
            slips++;
        }
        return slips;
    }

    @Test void streetAndSandPairsKeepTheirOwnHeightAndGrade(){
        int street=0,sand=0;
        for(var road:GamesRoad.values())for(int round=0;round<12;round++){
            var pair=TrialPair.of(road,round);
            street+=exhibition(pair.pass(),pair.code(),TrialPair.pupil(road,0),TrialPair.pupil(road,1),
                SwordMesh.practice(TrialPair.house(road,0),2),SwordMesh.practice(TrialPair.house(road,1),2));
        }
        for(int call=0;call<64;call++)for(int score:new int[]{0,1,5})for(int lead:new int[]{-1,1}){
            var duel=SandCard.draw(call,score,239,lead,0,0,0);
            var a=duel.red();
            var b=duel.blue();
            sand+=exhibition(duel.pass(),duel.code(),a.rig,b.rig,
                SwordMesh.practice(a.ordinal(),a.grade()),SwordMesh.practice(b.ordinal(),b.grade()));
        }
        assertTrue(street>0 && sand>=128);
    }

    private static Vector3f foot(FencingPass.Motion m,boolean lead,float height,float lift,FencerFit.Pose fit,int side){
        String suffix=side>0?"right":"left";
        var j=fit.angles();
        return new Vector3f(0,-5.73F,0).rotate(j.get("shin_"+suffix)).add(0,-7.35F,0)
            .rotate(j.get("leg_"+suffix)).add(1.79F*side,14.54F-1.46F+lift,0)
            .add(fit.shifts().getOrDefault("leg_"+suffix,new Vector3f()))
            .mul(height).add(m.x(lead),0,m.z(lead));
    }

    @Test void handAndBothFittedSolesStayAttachedAsTheTwoRatesSeparate(){
        for(int lesson:lessons())for(int first:new int[]{12,14})for(int flags:new int[]{16,0}){
            var pass=new FencingPass(12,first,lesson|flags|20<<7|97<<14);
            var key=pass.beats().stream().filter(b->b.cue()==FencingPass.Cue.MISS).findFirst().orElseThrow();
            var swing=pass.sample(key.tick()-.01F);
            int tick=swing.from().tick();
            var mid=pass.sample((tick+key.tick())*.5F);
            assertTrue(mid.travel(!swing.initiator())>mid.travel(swing.initiator()));
            var keys=pass.beats();
            int index=keys.indexOf(key);
            for(int segment=index-1;segment<=index+1;segment++)for(boolean lead:new boolean[]{true,false}){
                int seat=pass.leader()^(lead?0:1);
                float h=SectCast.at(seat).height;
                var steel=SwordMesh.practice(12,(seat&1)+2);
                var start=pass.sample(keys.get(segment-1).tick());
                var end=pass.sample(keys.get(segment).tick());
                var before=FighterRig.pose(start,lead,h,steel,true);
                var after=FighterRig.pose(end,lead,h,steel,true);
                var firstFit=FencerFit.school(before.joints());
                var lastFit=FencerFit.school(after.joints());
                float lift=before.lift();
                for(float t=start.time();t<end.time();t+=.125F){
                    var m=pass.sample(t);
                    var pose=FighterRig.pose(m,lead,h,steel,true);
                    assertEquals(lift,pose.lift(),.74,"abrupt transfer "+lesson+" / "+seat+" / "+t);
                    lift=pose.lift();
                    var fit=FencerFit.school(pose.joints());
                    var angles=fit.angles();
                    var spine=angles.get("body");
                    var arm=new Quaternionf(spine).mul(angles.get("arm_right"));
                    var grip=new Vector3f(4.03F,9.26F,.12F).add(fit.shifts().getOrDefault("arm_right",new Vector3f()))
                        .rotate(spine).add(0,14.18F+pose.lift(),0)
                        .add(new Vector3f(0,-5.03F,-.12F).rotate(arm))
                        .add(new Vector3f(0,-4.85F,-.24F).rotate(arm.mul(angles.get("fore_right"))));
                    assertEquals(0,grip.distance(pose.weapon().getTranslation(new Vector3f())),.015);
                    assertTrue(steel.lowest(pose.weapon())>=-.02F);
                    boolean landed=m.stride(lead)>.5F;
                    float error=Float.POSITIVE_INFINITY;
                    for(int s:new int[]{-1,1}){
                        var anchor=landed?foot(end,lead,h,after.lift(),lastFit,s):foot(start,lead,h,before.lift(),firstFit,s);
                        var sole=foot(m,lead,h,pose.lift(),fit,s);
                        if(Math.abs(sole.y)<.004)error=Math.min(error,sole.distance(anchor));
                    }
                    assertEquals(0,error,.004,"drift "+lesson+" / "+seat+" / "+t);
                }
                assertEquals(lift,after.lift(),.74,"end transfer");
            }
        }
    }
}
