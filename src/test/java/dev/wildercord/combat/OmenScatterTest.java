package dev.wildercord.combat;

import dev.wildercord.content.LightOption;
import dev.wildercord.ocean.AbyssalHunt;
import java.util.HashSet;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OmenScatterTest {
    private static LightOption option(int kind,float r,float a,float b,float c) {
        return new LightOption(kind,0xffffff,a,b,c,r,Omen.ICE.ordinal(),1,0,18);
    }

    @Test
    void aMalformedParticleCannotRequestUnboundedTerrainProbes() {
        for(float bad:new float[]{-1,0,Float.NaN,Float.NEGATIVE_INFINITY,Float.POSITIVE_INFINITY,65535}) {
            assertTrue(OmenScatter.sites(option(LightOption.FIELD,bad,0,0,0),1024).isEmpty());
            if(bad!=0) assertTrue(OmenScatter.sites(option(LightOption.SHELL,1,bad,0,0),1).isEmpty());
        }
        assertTrue(OmenScatter.sites(option(LightOption.TUBE,1,0,0,0),88).isEmpty());
        assertTrue(OmenScatter.sites(option(LightOption.SCAR,1,4,0,97),50).isEmpty());
        assertTrue(OmenScatter.sites(option(LightOption.FIELD,6,6,0,0),50).isEmpty());
        assertTrue(OmenScatter.sites(option(LightOption.FIELD,64,0,0,0),Integer.MAX_VALUE).size()<=256);
    }

    @Test
    void disksAndHollowRegionsKeepTheirSafeCentresClear() {
        for(int cap:new int[]{12,16,66,164,256}) for(float r:new float[]{.07F,.4F,1.1F,5.81F,18,56})
            for(float ratio:new float[]{0,.1F,.5F,.97F}) for(int kind:List.of(LightOption.FIELD,LightOption.SHELL)) {
                var option=option(kind,r,r*ratio,0,0);
                var spots=OmenScatter.sites(option,cap);
                assertFalse(spots.isEmpty());
                assertEquals(spots,OmenScatter.sites(option,cap));
                assertTrue(spots.size()<=cap);
                assertTrue(spots.stream().anyMatch(OmenScatter.Site::edge));
                for(var site:spots) {
                    double d=site.position().length();
                    assertTrue(d>option.a() && d<r);
                    assertTrue(site.half()>0 && site.half()<=2.61);
                    if(!option.volume()) assertEquals(0,site.position().y);
                }
            }
    }

    @Test
    void angledAndVerticalThreatsFillBothSidesButNeverCrossEndCaps() {
        for(int cap:new int[]{12,16,66,164,256}) for(float radius:new float[]{.4F,1.1F,5.81F,16})
            for(var delta:List.of(new Vec3(-3,0,8),new Vec3(6,2,-3),new Vec3(0,26,0),new Vec3(0,0,1)))
                for(int kind:List.of(LightOption.SCAR,LightOption.TUBE)) {
                    var option=option(kind,radius,(float)delta.x,(float)delta.y,(float)delta.z);
                    var spots=OmenScatter.sites(option,cap);
                    assertTrue(spots.size()>=4 && spots.size()<=cap);
                    var right=delta.cross(new Vec3(0,1,0));
                    if(right.lengthSqr()<.01) right=new Vec3(1,0,0);
                    boolean leftEdge=false,rightEdge=false;
                    for(var site:spots) {
                        var point=site.position();
                        double t=point.dot(delta)/delta.lengthSqr();
                        assertTrue(t>=0 && t<=1);
                        assertTrue(point.distanceTo(delta.scale(t))<=radius);
                        leftEdge|=point.dot(right)<0;
                        rightEdge|=point.dot(right)>0;
                    }
                    assertTrue(leftEdge && rightEdge);
                }
    }

    @Test
    void aFanNeverWarnsBehindTheClawOrInsideItsDeadZone() {
        var arc=new LightOption(LightOption.FIELD,0,1.3F,(float)Math.PI,-.71F,8.2F,Omen.KILN.ordinal(),0,0,23);
        var wedge=OmenScatter.sites(arc,165);
        assertTrue(wedge.size()>30);
        for(var site:wedge) {
            var p=site.position();
            assertTrue(p.length()>1.3 && p.length()<8.2);
            assertTrue(p.x<0 && Math.abs(p.z/p.x)<Math.tan(.71));
        }
    }

    @Test
    void protectCoverAndTheShelterInsideSand() {
        var kiln=new LightOption(LightOption.FIELD,0,2.75F,1,32768,5.5F,Omen.KILN.ordinal(),0,0,40);
        var fire=OmenScatter.sites(kiln,180);
        assertTrue(fire.stream().anyMatch(p->p.position().z<0));
        assertTrue(fire.stream().anyMatch(p->p.position().z>0));
        for(var ember:fire) {
            var p=ember.position();
            assertTrue(Math.abs(Math.atan2(p.z,p.x))<=Math.PI/16);
        }
        var storm=new LightOption(LightOption.FIELD,0,0,(float)Math.PI/2,1.1F,5.5F,Omen.SAND.ordinal(),1,0,19);
        var sand=OmenScatter.sites(storm,160);
        assertTrue(sand.stream().anyMatch(p->p.position().z<0 && Math.abs(p.position().x)<1));
        for(var mark:sand) assertTrue(Math.abs(mark.position().x)>1.1 || mark.position().z<0);
    }

    @Test
    void bothRowsOfTeethStayInTheRealWaterColumn() {
        for(var aim:List.of(new Vec3(0,0,11),new Vec3(3,-8,2),new Vec3(0,18,0))) {
            var bite=new LightOption(LightOption.TUBE,0,(float)aim.x,(float)aim.y,(float)aim.z,
                2.15F,Omen.JAWS.ordinal(),1,0,15);
            for(int cap:List.of(12,16,66,164)) {
                var actual=new dev.wildercord.ocean.DepthField.Tube(Vec3.ZERO,aim,bite.width());
                var teeth=OmenScatter.sites(bite,cap);
                assertTrue(teeth.size()<=cap);
                assertTrue(teeth.stream().anyMatch(OmenScatter.Site::edge));
                for(var tooth:teeth) assertTrue(actual.hits(tooth.position()));
            }
        }
    }

    @Test
    void everyHuntChangesTheWaterInADifferentWay() {
        var seen=new HashSet<Omen>();
        for(var move:AbyssalHunt.values()) assertTrue(seen.add(Omen.water(move.clip)));
        assertEquals(7,seen.size());
        for(var m:Omen.values()) assertEquals(m,Omen.material(new LightOption(
            LightOption.FIELD,0x123456,0,0,0,2,m.ordinal(),2,0,11)));
    }
}
