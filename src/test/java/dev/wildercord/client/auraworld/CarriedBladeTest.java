package dev.wildercord.client.auraworld;

import dev.wildercord.Wildercord;
import dev.wildercord.aura.world.SwordMesh;
import java.util.HashSet;
import net.minecraft.resources.Identifier;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CarriedBladeTest {
    @Test void onlyMatchingInHandPartsOptIn(){
        for(var name:SwordMesh.SCHOOL.keySet()){
            String prefix="item/master_blade/"+name;
            assertEquals(name,CarriedBlade.school(Wildercord.id(prefix+"_in_hand")));
            assertEquals("",CarriedBlade.school(Wildercord.id(prefix)));
            assertEquals("",CarriedBlade.school(Identifier.withDefaultNamespace(prefix+"_in_hand")));
        }
        assertEquals("",CarriedBlade.school(Wildercord.id("item/master_blade/other_in_hand")));
    }
    @Test void carriedSwordsPreserveEveryPointOfTheSolid(){
        for(var mesh:SwordMesh.SCHOOL.values()){
            var model=CarriedBlade.cast(mesh);
            var source=mesh.positions();
            var distinct=new HashSet<org.joml.Vector3fc>();
            float heel=0;
            for(int i=2;i<source.length;i+=3)heel=Math.max(heel,source[i]);
            float mid=(mesh.reach()-heel)/2;
            float reverse=16*(mesh.reach()+heel)/27.6F;
            for(int i=0;i<model.length;i++){
                assertTrue(distinct.add(model[i]));
                var p=new Vector3f(model[i]).sub(.5F,.5F,.5F).mul(reverse).rotateZ((float)Math.PI/4);
                assertEquals(source[i*3],p.z,.0001F);
                assertEquals(source[i*3+1],-p.x,.0001F);
                assertEquals(source[i*3+2],-p.y-mid,.0001F);
                float v=CarriedBlade.v(source[i*3+2]);
                assertTrue(v>0 && v<1);
                assertEquals(192.5F+source[i*3+2]*4F,v*256,.0001F);
            }
            for(int f=0;f<mesh.faceCount();f++){
                int m=mesh.material(f);
                assertTrue(m>=0 && m<11);
                assertEquals(m,(int)(CarriedBlade.u(m,true)*256/22));
                assertEquals(m,(int)(CarriedBlade.u(m,false)*256/22));
                assertTrue(CarriedBlade.u(m,true)>CarriedBlade.u(m,false));
            }
        }
    }
}
