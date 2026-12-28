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

class MoonThiefTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void roomForFourStallsTwoChoirsAndTheWholeOldStair(){
        var road=Boulevards.plan(GateRoad.EAST);
        var people=OathholdPopulation.sampleAllPlannedCitizens();
        var names=new HashSet<String>();
        var stories=new HashSet<String>();
        for(int s:new int[]{-1,1}){
            var b=MoonScale.cup(s);
            assertTrue(road.at(b.getX(),1,b.getZ()).is(MirrorPool.CUP));
            assertTrue(road.at(268,1,s*45).is(RoyalMasonry.GOLD));
            assertTrue(road.at(268,1,s*41).is(Blocks.WATER));
            for(int x=255;x<=281;x++)for(int z=44;z<=46;z++){
                var state=road.at(x,2,z*s);
                assertTrue(state==null || state.isAir(),"stairs "+state);
            }
        }
        assertEquals(16,Fishmonger.ALL.size());
        for(var f:Fishmonger.ALL){
            var p=f.post();
            assertTrue(people.contains(p));
            assertTrue(names.add(f.name()));
            assertEquals(f.name(),OathholdCitizenRules.identityFor(p.lx(),p.ly(),p.lz(),p.archetype()).givenName());
            assertSame(f,Fishmonger.at(p.lx(),p.ly(),p.lz(),p.archetype()));
            assertSame(f,Fishmonger.read(f.id(),p.archetype()));
            for(int page=0;page<=1;page++){
                var text=FishmongerVoice.scene(f,page,MoonThief.read(null),false).words().getString();
                assertTrue(stories.add(text),text);
                assertTrue(text.length()<=155,text);
            }
            for(int t=0;t<400;t++){
                var a=f.step(t);var b=f.step(t+1);
                assertTrue(hypot(a.dx(),a.dz())<p.tether()-.5);
                assertTrue(hypot(b.dx()-a.dx(),b.dz()-a.dz())<.104);
                for(int i:new int[]{-1,1})for(int j:new int[]{-1,1}){
                    int x=(int)round(p.lx()+a.dx()+.32*i),z=(int)round(p.lz()+a.dz()+.32*j);
                    var base=road.at(x,1,z);
                    assertTrue(base!=null && !base.isAir() && !base.is(Blocks.WATER),f.name()+" floor "+x+" "+z);
                    for(int y=2;y<=3;y++){
                        var air=road.at(x,y,z);
                        assertTrue(air==null || air.isAir(),f.name()+" walk "+x+" "+z+" "+air);
                    }
                }
                for(var g:Fishmonger.ALL)if(f!=g && f.side()==g.side()){
                    var r=g.step(t);
                    double gap=hypot(p.lx()+a.dx()-g.post().lx()-r.dx(),p.lz()+a.dz()-g.post().lz()-r.dz());
                    assertTrue(gap>.815,f.name()+" vs "+g.name()+" at "+t+" distance "+gap);
                }
            }
        }
    }
    @Test void theSilverFishCanBeFollowedAcrossThePoolAndThroughALeap(){
        for(int s:new int[]{-1,1}){
            var eye=new Vec3(268.5,3.27,s*45+.5);
            var miss=new MoonThief.Watch(s,BlockPos.ZERO);
            var chase=new MoonThief.Watch(s,BlockPos.ZERO);
            int jumps=0;
            for(int t=0;t<720;t++){
                for(int i=0;i<MoonScale.size(s);i++){
                    var a=MoonScale.fish(s,i,t);
                    assertTrue(abs(a.x)<3.36 && abs(a.z)<1.32);
                    assertTrue(a.distanceTo(MoonScale.fish(s,i,t+1))<.255);
                    assertTrue(a.y>=1.70 && a.y<=3.61);
                    if(a.y>2.8){
                        assertEquals(0,i);
                        jumps++;
                    }
                }
                var target=MoonScale.point(s,MoonScale.fish(s,0,t-3));
                var direction=target.subtract(eye).normalize();
                assertTrue(MoonScale.aim(s,eye,direction,t));
                assertEquals(t>=MoonThief.LOCK-1,chase.hold(MoonScale.aim(s,eye,direction,t)));
                assertFalse(miss.hold(MoonScale.aim(s,eye,direction.scale(-1),t)));
            }
            assertTrue(jumps>=40);
        }
    }
    @Test void lookingAwayBleedsProgressAndChangingEndsDoesNotTeachTheSongTwice(){
        var w=new MoonThief.Watch(1,BlockPos.ZERO);
        for(int i=0;i<21;i++)assertFalse(w.hold(true));
        for(int i=0;i<30;i++)assertFalse(w.hold(false));
        assertEquals(0,w.streak);
        for(int s:new int[]{-1,1}){
            var fresh=MoonThief.read(null);
            var a=fresh.learn(s);
            assertSame(a,a.learn(s));
            assertSame(a,a.choose(-s));
            assertEquals(0,a.bonus());
            assertSame(a,a.visit(Identifier.parse("ocean")));
            var b=a.learn(-s);
            assertEquals(3,b.bonus());
            assertTrue(b.both());
            assertEquals(-s,b.side());
            assertSame(b,b.sing(s));
            for(String biome:new String[]{"ocean","river","swamp","forest"}){
                var id=Identifier.parse(biome);
                var saved=b.rest(true);
                assertSame(saved,saved.visit(id));
                assertEquals(0,saved.bonus());
                b=b.visit(id);
                assertSame(b,b.visit(id));
                assertEquals(3+b.waters().size(),b.bonus());
            }
            assertSame(b,b.visit(Identifier.parse("beach")));
            var c=b.sing(s);
            assertSame(c,c.sing(s));
            assertTrue(c.part(s));
            assertFalse(c.part(-s));
            assertFalse(c.duet());
            assertTrue(c.sing(-s).duet());
            assertEquals(8,c.sing(-s).bonus());
            assertEquals(c.sing(-s),b.sing(-s).sing(s));
            assertTrue(c.ready() && c.sung());
            assertEquals(c,c.rest(true).rest(false));
            assertEquals(8,c.choose(s).bonus());
            assertEquals(s,c.choose(s).side());
            assertEquals(4,c.choose(s).waters().size());
        }
    }
}
