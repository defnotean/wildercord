package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import dev.wildercord.folk.VisitorBook;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BedBlock;
import static dev.wildercord.world.sites.oathhold.GateHours.Job.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;

final class TowerWatchTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void fortyOriginalStationsAndSixMorePeopleAtEachArch(){
        var census=OathholdPopulation.sampleAllPlannedCitizens();
        var names=new HashSet<String>();
        var homes=new HashSet<BlockPos>();
        var preserved=new HashSet<>(GateRoad.ALL);
        var late=new HashSet<BlockPos>();
        assertEquals(88,GateHours.ALL.size());
        int extra=0;
        for(var f:GateHours.ALL){
            var p=f.post();
            assertTrue(homes.add(new BlockPos(p.lx(),p.ly(),p.lz())));
            assertTrue(census.contains(p));
            if(f.extra())extra++;
            else assertTrue(preserved.remove(p));
            assertTrue(names.add(f.name()),f.name());
            assertEquals(f.name(),OathholdCitizenRules.identityFor(p.lx(),p.ly(),p.lz(),p.archetype()).givenName());
            assertSame(f,GateHours.at(p.lx(),p.ly(),p.lz(),p.archetype()));
            assertSame(f,GateHours.read(f.id(),p.archetype()));
            assertNull(GateHours.read(f.id(),OathholdCitizenRules.Archetype.GUILD_MASTER));
            assertSame(f,GateHours.get(f.id()));
            if(f.job().bunk()){
                var head=f.pillow(new BlockPos(p.lx(),p.ly(),p.lz()));
                assertTrue(late.add(head));
                var g=f.gate();
                var plan=CityGates.plan(GateRoad.valueOf(g.face().name()),g.outer());
                var bed=plan.at(head.getX()-g.x(0,0),head.getY(),head.getZ()-g.z(0,0));
                assertTrue(bed.getBlock() instanceof BedBlock);
                assertEquals(f.head(),bed.getValue(BedBlock.FACING));
                assertEquals(f.job()==COOK,f.asleep(6200));
                assertEquals(f.job()==LINEN,f.asleep(17900));
                assertFalse(f.asleep(0));
                for(int z=-7;z<=5;z++){
                    var point=f.room().local(-3,0,z);
                    assertEquals(z<0,f.behindTable(point.getX()-p.lx(),point.getZ()-p.lz()));
                }
                for(int t=0;t<f.period();t++){
                    var q=f.step(t);
                    assertFalse(f.behindTable(q.dx(),q.dz()),f.toString());
                }
            }else assertFalse(f.asleep(17900) || f.asleep(4000));
        }
        assertTrue(preserved.isEmpty());
        assertEquals(16,late.size());
        assertEquals(48,extra);
    }

    @Test void useTheClearAisleOnTheWayToBedAndAfterWakingAtEitherSide(){
        for(var f:GateHours.ALL)if(f.job().bunk()){
            var g=f.gate();
            var plan=CityGates.plan(GateRoad.valueOf(g.face().name()),g.outer());
            var p=f.post();
            var toes=new HashSet<BlockPos>();
            var foot=f.pillow(new BlockPos(p.lx(),p.ly(),p.lz())).relative(f.head().getOpposite(),2);
            for(int i=0;i<7;i++){
                boolean toBed=i<3;
                var mark=f.step(i*105-f.offset());
                double x=toBed?mark.dx():foot.getX()-p.lx()+g.face().getStepX()*(i-4);
                double z=toBed?mark.dz():foot.getZ()-p.lz()+g.face().getStepZ()*(i-4);
                if(!toBed && (abs(x)>3.4 && g.face().getStepX()!=0 || abs(z)>3.4 && g.face().getStepZ()!=0))continue;
                for(int k=0;k<=160;k++){
                    assertTrue(k<160,"stalled "+f);
                    for(double a:new double[]{-.341,.341})for(double b:new double[]{-.341,.341}){
                        var q=BlockPos.containing(p.lx()+.5+x+a-g.x(0,0),p.ly(),p.lz()+.5+z+b-g.z(0,0));
                        if(!toes.add(q))continue;
                        var ground=plan.at(q.getX(),q.getY()-1,q.getZ());
                        assertTrue(ground!=null && !ground.isAir(),()->"shaft "+q);
                        for(int h=0;h<2;h++){
                            var block=plan.at(q.getX(),q.getY()+h,q.getZ());
                            assertTrue(block==null || block.isAir(),()->"aisle "+f+" "+q+" "+block);
                        }
                    }
                    var aim=f.aisle(x,z,toBed);
                    if(toBed && hypot(x+p.lx()-foot.getX(),z+p.lz()-foot.getZ())<.27)break;
                    if(!toBed && aim==null){
                        assertFalse(f.behindTable(x,z));
                        break;
                    }
                    assertNotNull(aim);
                    double dx=aim.dx()-x,dz=aim.dz()-z;
                    double pace=min(1,.123/hypot(dx,dz));
                    x+=dx*pace;z+=dz*pace;
                }
            }
        }
    }

    @Test void askingAfterACrewMemberOnlyRevealsTheirEndingAfterBothConversations(){
        Set<String> lines=new HashSet<>(),questions=new HashSet<>(),calls=new HashSet<>(),ends=new HashSet<>();
        for(var f:GateHours.ALL){
            var a=WatchVoices.of(f);
            var other=f.partner(a.friend());
            assertNotEquals(f,other);
            assertEquals(f.arch(),other.arch());
            assertTrue(questions.add(a.here()));
            assertTrue(calls.add(WatchVoice.call(f)));
            assertTrue(lines.add(a.answer()));
            var b=VisitorBook.EMPTY;
            var intro=WatchVoice.words(f,0,b,FirstPost.EMPTY);
            assertEquals(a.here(),intro.words().getString());
            assertEquals(a.question(),intro.menu().getFirst().text().getString());
            assertEquals(0,intro.remember());
            var guide=WatchVoice.words(f,2,b,FirstPost.EMPTY);
            assertEquals(0,guide.remember());
            assertTrue(guide.words().getString().contains(other.name()));
            assertEquals(a.answer(),WatchVoice.words(f,1,b,FirstPost.EMPTY).words().getString());
            var one=b.with(WatchVoice.key(f),1);
            assertEquals(0,WatchVoice.words(f,3,one,FirstPost.EMPTY).remember());
            var pair=one.with(WatchVoice.key(other),1);
            assertEquals(5,WatchVoice.words(f,0,pair,FirstPost.EMPTY).menu().size());
            var end=WatchVoice.words(f,3,pair,FirstPost.EMPTY);
            assertEquals(a.ending(),end.words().getString());
            assertTrue(ends.add(a.ending()),f.name());
            assertTrue(a.ending().length()<240);
            assertEquals(2,end.remember());
            var reread=pair.with(WatchVoice.key(f),2);
            assertEquals(2,WatchVoice.words(f,1,reread,FirstPost.EMPTY).remember());
        }
        assertEquals(88,ends.size());
    }

    @Test void followBothHeelsBetweenStationsIncludingTheFullCrossing(){
        for(var f:GateHours.ALL){
            var p=f.post();
            var g=f.gate();
            var plan=CityGates.plan(GateRoad.valueOf(g.face().name()),g.outer());
            var floor=new HashSet<BlockPos>();
            var previous=f.step(-1);
            for(int t=0;t<f.period();t++){
                var mark=f.step(t);
                assertTrue(hypot(mark.dx(),mark.dz())+.377<p.tether(),f.toString());
                assertTrue(hypot(mark.dx()-previous.dx(),mark.dz()-previous.dz())<.2);
                previous=mark;
                for(double toe:new double[]{-.341,.341})for(double step:new double[]{-.341,.341}){
                    var at=BlockPos.containing(p.lx()+.5+mark.dx()+toe-g.x(0,0),p.ly(),p.lz()+.5+mark.dz()+step-g.z(0,0));
                    if(!floor.add(at))continue;
                    var base=plan.at(at.getX(),at.getY()-1,at.getZ());
                    assertTrue(base!=null && !base.isAir(),()->"floor "+f+" at "+at);
                    for(int y=0;y<=1;y++){
                        var b=plan.at(at.getX(),at.getY()+y,at.getZ());
                        assertTrue(b==null || b.isAir(),()->f+" at "+at+" found "+b);
                    }
                }
            }
            assertTrue(floor.size()>=(f.job().crossing()?22:3),f.toString());
        }
    }
    @Test void twoSidesMeetWithoutCrowdingTheCaptainOrTalkingOverEachOther(){
        for(var f:GateHours.ALL)if(f.job()==ROPE){
            var right=f.partner(BRASS);
            var captain=f.partner(DRUM);
            assertEquals(f.offset(),right.offset());
            int calls=0,close=0;
            for(int t=0;t<f.period();t++){
                double lines=f.call(t)+right.call(t)+captain.call(t);
                assertTrue(lines>=0 && lines<=1);
                if(lines>0)calls++;
                var a=f.step(t);var b=right.step(t);
                var c=captain.step(t);
                var heading=f.gate().face();
                double across=4+c.dx()*heading.getStepZ()-c.dz()*heading.getStepX();
                assertTrue(across>2.15 && across<6);
                if(lines>0){
                    assertTrue(across<2.3);
                    assertTrue(hypot(across+1.14,2)<4);
                }
                double gap=hypot(f.post().lx()+a.dx()-right.post().lx()-b.dx(),
                    f.post().lz()+a.dz()-right.post().lz()-b.dz());
                if(gap<2.4)close++;
                if(lines>0)assertEquals(2.28,gap,.01);
            }
            assertTrue(calls>130 && close>165);
        }
    }
}
