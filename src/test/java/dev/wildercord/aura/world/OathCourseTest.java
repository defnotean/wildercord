package dev.wildercord.aura.world;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OathCourseTest {
    @Test void shieldReboundsBetweenDistinctFlanks(){
        var form=new OathForm(OathForm.House.BASTION,15);
        double[][] line={{-1.6,4.32},{-.2,5.8},{1.8,3.45}};
        for(int i=0;i<3;i++){
            var path=OathGround.spell(form,i);
            assertTrue(path.hits(line[i][0],line[i][1],0,false));
            assertFalse(path.hits(-line[i][0],line[i][1],0,i==1));
        }
    }

    @Test void everyStrikeIsEitherAnActualWeaponOrAWarnedSpell(){
        int magic=0,arms=0;
        for(var house:OathForm.House.values()){
            for(int m=1;m<=(house==OathForm.House.BASTION?19:18);m++){
                var f=new OathForm(house,m);
                int tell=switch(house){
                    case BASTION -> OathboundBastionRules.tellTicks(m,false);
                    case CHAMPION -> OathboundBladeChampionRules.tellTicks(m,false);
                    case FALCON -> OathboundHalberdierRules.tellTicks(m,false);
                    case MARSHAL -> OathboundBannerMarshalRules.tellTicks(m,false);
                };
                if(!f.damage()){
                    assertNull(f.bone(0));
                    assertThrows(IllegalArgumentException.class,()->OathGround.spell(f,0));
                    continue;
                }
                if(f.counter())tell=OathForm.ANSWER_TELL;
                else assertTrue(tell>=14,f.toString());
                assertTrue(f.duration(tell)>f.through(tell));
                assertEquals(f.travel(),f.distance(f.through(tell),tell),1e-5);
                for(int j=0;j<f.strokes();j++){
                    final int index=j;
                    assertEquals(j,f.stroke(f.contact(tell,j),tell));
                    if(f.bone(j)==null){
                        assertNotEquals(OathForm.House.CHAMPION,house);
                        assertFalse(OathGround.spell(f,j).areas().isEmpty());
                        magic++;
                    }else {
                        assertThrows(IllegalArgumentException.class,()->OathGround.spell(f,index));
                        arms++;
                    }
                }
            }
        }
        assertEquals(22,magic);
        assertEquals(63,arms);
    }
}
