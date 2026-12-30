package dev.wildercord.client.auraworld;

import dev.wildercord.aura.world.SwordMesh;
import java.util.HashSet;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MasterFinishTest {
    @Test void continuousMetalOnTheRealGripAndCuttingMesh() throws Exception {
        var file="/assets/wildercord/textures/entity/master_rig/honed.png";
        var atlas=ImageIO.read(getClass().getResource(file));
        assertEquals(512,atlas.getWidth());
        assertEquals(4096,atlas.getHeight());
        var rows=new HashSet<Integer>();
        for(var entry:MasterBlade.ARSENAL.entrySet()){
            var blade=entry.getValue();
            var mesh=SwordMesh.SCHOOL.get(entry.getKey());
            assertSame(mesh,blade.mesh());
            assertTrue(file.endsWith(blade.atlas().getPath()));
            int row=mesh.row();
            assertTrue(rows.add(row));
            var train=MasterBlade.bake(SwordMesh.practice(row,2));
            assertTrue(train.atlas().getPath().endsWith("armory.png"));
            for(float[] pass:new float[][]{blade.weapon(),blade.edge()}){
                assertTrue(pass.length>0);
                for(int q=0;q<pass.length;q+=23){
                    int mat=(int)(pass[q+3]*SwordMesh.MATERIALS);
                    for(int v=q;v<q+20;v+=5){
                        int x=(int)(pass[v+3]*512);
                        int y=(int)(pass[v+4]*4096);
                        assertEquals(row,y/256);
                        assertEquals(mat,x/32);
                        assertEquals(pass[v+1],(row*256+192.5F-pass[v+4]*4096)*.25F,.0001F);
                        assertEquals(255,atlas.getRGB(x,y)>>>24);
                    }
                }
            }
        }
        assertEquals(16,rows.size());
    }
}
