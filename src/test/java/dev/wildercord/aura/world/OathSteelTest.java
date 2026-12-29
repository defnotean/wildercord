package dev.wildercord.aura.world;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static dev.wildercord.aura.world.OathForm.House.*;
import static org.junit.jupiter.api.Assertions.*;

class OathSteelTest {
    private static final int TELL=20;

    private static boolean connects(OathForm form,int i,double x,double feet,double z,float yaw) {
        var rig=OathSteel.forHouse(form.house());
        int t=form.start(TELL,i);
        var box=new AABB(x-.3,feet,z-.3,x+.3,feet+1.8,z+.3);
        double radians=Math.toRadians(yaw);
        Vec3 direction=new Vec3(-Math.sin(radians),0,Math.cos(radians));
        for(int j=0;j<form.span();j++){
            double d=form.distance(t+j,TELL);
            var delta=direction.scale(form.distance(t+j+1,TELL)-d);
            if(rig.sweep(form,TELL,i,t+j+1,yaw,delta).hits(direction.scale(d),box))return true;
        }
        return false;
    }

    @Test void everyDamagingWeaponBoneCanHitASurvivalTarget() {
        int strokes=0;
        for(var house:OathForm.House.values())for(int m=1;m<=(house==BASTION?19:18);m++){
            var f=new OathForm(house,m);
            for(int i=0;i<f.strokes();i++){
                if(f.bone(i)==null)continue;
                boolean touched=false;
                for(double z=1;z<=10.5 && !touched;z+=.5)touched=connects(f,i,0,0,z,0);
                assertTrue(touched,f+" stroke "+i);
                assertFalse(connects(f,i,0,7,1,0),f+" above the arc");
                int start=f.start(TELL,i);
                assertEquals(.8F+i*.7F,f.time(start,TELL),.0001F);
                assertEquals(1.2F+i*.7F,f.time(start+f.span(),TELL),.0001F);
                strokes++;
            }
        }
        assertEquals(63,strokes);
    }

    @Test void compactBlowsAreBoundToEquipmentAndHaveAnOutside(){
        for(var h:OathForm.House.values())for(int m:new int[]{OathForm.CHECK,OathForm.GIVE_GROUND}){
            var f=new OathForm(h,m);
            assertEquals(switch(h){case BASTION,MARSHAL->"board";case CHAMPION->"pommel";case FALCON->"sword";},f.bone(0));
            int tell=f.warning(0,false);
            assertTrue(tell>=12 && f.duration(tell)>f.through(tell));
            for(double d:new double[]{0,.24,.48,.72,.85}){
                assertTrue(connects(f,0,0,0,d,0),f+" at "+d);
                assertTrue(connects(f,0,-d,0,0,90),f+" across "+d);
            }
            assertFalse(connects(f,0,0,0,2.5,0),f.toString());
            assertFalse(connects(f,0,0,0,-2.25,0),f.toString());
            assertFalse(connects(f,0,0,3.8,.5,0),f.toString());
        }
    }

    @Test void forwardBladeDoesNotDamageTheWholeLane() {
        var f=new OathForm(CHAMPION,OathboundBladeChampionRules.GUILLOTINE_SLAM);
        assertTrue(connects(f,0,0,0,4.7,0));
        assertFalse(connects(f,0,1.7,0,3.6,0));
        assertFalse(connects(f,0,0,0,-2,0));
        assertFalse(connects(f,0,0,0,6,0));
        assertTrue(connects(f,0,-4.7,0,0,90));
        assertTrue(connects(f,0,3.21,0,3.21,-45));
        var rig=OathSteel.forHouse(CHAMPION);
        assertThrows(IllegalArgumentException.class,()->rig.sweep(f,TELL,0,TELL,0,Vec3.ZERO));
        assertThrows(IllegalArgumentException.class,()->rig.sweep(f,TELL,0,f.through(TELL)+1,0,Vec3.ZERO));
    }

    @Test void aTurningHalberdCanConnectWithTheHaftOrTheHead() {
        var f=new OathForm(FALCON,OathboundHalberdierRules.TEMPEST_WHIRL);
        assertTrue(connects(f,0,0,0,-3.3,0));
        assertTrue(connects(f,0,0,0,1.38,0));
        assertFalse(connects(f,0,0,0,-4.91,0));
        var jab=new OathForm(FALCON,8);
        assertTrue(connects(jab,0,0,0,1.25,0));
        for(int i=0;i<jab.strokes();i++)assertFalse(connects(jab,i,1.27,0,1.25,0));
        assertTrue(connects(f,0,0,0,-1.25,0));
        assertFalse(connects(f,0,0,2,-1.25,0));
        assertTrue(connects(f,0,0,0,3.5,0));
        assertTrue(connects(f,0,0,0,1.25,0));
        assertFalse(connects(f,0,0,2,1.25,0));
        assertTrue(connects(new OathForm(FALCON,7),0,0,0,2.35,0));
        assertTrue(connects(new OathForm(BASTION,4),0,0,0,2.5,0));
        assertTrue(connects(new OathForm(CHAMPION,3),0,0,0,4,0));
        assertTrue(connects(new OathForm(MARSHAL,2),0,0,0,3.5,0));
    }
}
