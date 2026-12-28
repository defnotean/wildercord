package dev.wildercord.world.sites.oathhold;

import net.minecraft.resources.Identifier;
import java.util.HashSet;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;

class FieldHandTest {
    @BeforeAll static void launch(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void heardTheWholePartyAndFoundBothOldTrees(){
        var persons=OathholdPopulation.sampleAllPlannedCitizens();
        var spots=new HashSet<BlockPos>();
        var names=new HashSet<String>();
        for(var c:WildCamp.ALL){
            var p=Boulevards.plan(c.road);
            var b=c.point(0,1,4);
            assertTrue(p.at(b.getX(),1,b.getZ()).is(WildBooth.SEAL),c.name());
            assertEquals(930,Math.max(Math.abs(b.getX()),Math.abs(b.getZ())));
            if(c.raised())for(int i=-4;i<=4;i++)for(int j=-2;j<=1;j++){
                var base=c.point(i,2,j);
                var a=p.at(base.getX(),2,base.getZ());
                assertTrue(a!=null && !a.isAir() && !a.is(Blocks.WATER),c+" dais "+i+" "+j);
                for(int y=3;y<=4;y++){
                    var air=p.at(base.getX(),y,base.getZ());
                    assertTrue(air==null || air.isAir(),c+" above "+i+" "+j);
                }
            }
            for(int s:new int[]{-1,1}){
                var trunk=c.point(s*9,3,2);
                assertTrue(p.at(trunk.getX(),3,trunk.getZ()).is(c==WildCamp.HARE || c==WildCamp.STAG?Blocks.CHERRY_LOG:Blocks.OAK_LOG));
            }
            for(int x=-13;x<=13;x++){
                b=c.point(x,2,7);
                var a=p.at(b.getX(),2,b.getZ());
                assertTrue(a==null || a.isAir(),c+" "+x+" "+a);
            }
        }
        for(var f:FieldHand.ALL){
            var c=f.camp();
            var p=f.post();
            var road=Boulevards.plan(c.road);
            assertTrue(spots.add(new BlockPos(p.lx(),p.ly(),p.lz())));
            assertTrue(persons.contains(p));
            assertTrue(names.add(f.name()));
            assertSame(f,FieldHand.get(c.person(f.job().ordinal())));
            assertSame(f,FieldHand.at(p.lx(),p.ly(),p.lz(),p.archetype()));
            assertSame(f,FieldHand.read(f.id(),p.archetype()));
            assertEquals(f.name(),OathholdCitizenRules.identityFor(p.lx(),p.ly(),p.lz(),p.archetype()).givenName());
            boolean hears=false;
            for(int t=0;t<c.period;t++){
                var a=f.step(t);var b=f.step(t+1);
                assertTrue(hypot(a.dx(),a.dz())<p.tether()-.8);
                assertTrue(hypot(b.dx()-a.dx(),b.dz()-a.dz())<.091);
                for(int i:new int[]{-1,1})for(int j:new int[]{-1,1}){
                    int x=(int)round(p.lx()+a.dx()+.339*i),z=(int)round(p.lz()+a.dz()+.339*j);
                    var base=road.at(x,1,z);
                    assertTrue(base!=null && !base.isAir() && !base.is(Blocks.WATER),f.name()+" floor "+x+" "+z);
                    for(int y=2;y<=3;y++){
                        var air=road.at(x,y,z);
                        assertTrue(air==null || air.isAir(),f.name()+" walk "+x+" "+z+" "+air);
                    }
                }
                for(var g:FieldHand.ALL)if(f!=g && c==g.camp()){
                    var r=g.step(t);
                    double gap=hypot(p.lx()+a.dx()-g.post().lx()-r.dx(),p.lz()+a.dz()-g.post().lz()-r.dz());
                    assertTrue(gap>.83,f.name()+" vs "+g.name()+" at "+t+" gap "+gap);
                    if(g.id()==f.partner() && f.call(t)>.3 && gap<4.5)hears=true;
                }
            }
            assertTrue(hears || f.partner()<0,f.name()+" too far");
        }
        assertEquals(36,names.size());
    }

    @Test void theArtistCanFollowEveryTurnOfThePage(){
        for(var c:WildCamp.ALL)for(boolean full:new boolean[]{false,true}){
            double peak=0;
            for(int i=0;i<4*c.period;i++){
                double t=i*.25;
                var a=c.act(t,full);
                var b=c.act(t+.25,full);
                assertTrue(abs(a.x())<4.1 && abs(a.z())<2.1 && a.y()>=2);
                assertTrue(hypot(a.x()-b.x(),a.z()-b.z())<.092,c+" at "+t);
                assertTrue(abs(a.y()-b.y())<.115,c+" vertical "+t);
                var other=c.follow(t);
                var next=c.follow(t+.25);
                assertTrue(other.small() && !a.small());
                assertTrue(abs(other.x())<4 && other.z()<1.38 && other.z()>.677);
                assertTrue(other.y()>=2 && abs(other.y()-next.y())<.136,c+" follower hop");
                assertTrue(hypot(next.x()-other.x(),next.z()-other.z())<.095,c+" follower step");
                peak=max(peak,a.trick());
            }
            assertEquals(full?1:.17,peak,.00001);
        }
    }
}
