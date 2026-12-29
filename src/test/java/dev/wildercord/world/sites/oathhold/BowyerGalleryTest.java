package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class BowyerGalleryTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static BlockState at(WallCourt q,int u,int y,int v){
        return Garrison.plan(q).at(q.x(u,v)-q.x(0,0),y,q.z(u,v)-q.z(0,0));
    }

    private static BlockPos block(WallCourt q,int u,int y,int v){
        return new BlockPos(q.x(u,v),y,q.z(u,v));
    }

    @Test void noGroundObstaclesInTheBaysOrOnEitherApproach(){
        int bays=0;
        var roofs=new HashSet<Integer>();
        for(var q:WallCourt.COURTS)if(q.use()==WallCourt.Use.BOWYER){
            bays++;
            for(int u=-9;u<=9;u++){
                assertTrue(at(q,u,0,16).is(DYED_TERRACOTTA.red()));
                for(int v=12;v<=28;v++){
                    assertTrue(at(q,u,0,v).isSolidRender());
                    for(int y=1;y<=(v<21?3:5);y++){
                        var b=at(q,u,y,v);
                        assertTrue(b==null || b.isAir(),()->q+" obstructed by "+b);
                    }
                }
            }
            for(int s:new int[]{-1,1}){
                assertTrue(at(q,s*10,1,18).is(FLETCHING_TABLE));
                assertTrue(at(q,s*10,2,18).is(GRINDSTONE));
                assertTrue(at(q,s*10,1,19).is(BARREL));
                for(int v:new int[]{16,19})assertTrue(at(q,s*11,1,v).is(SPRUCE_FENCE));
            }
            int wick=q.turn()==1?0:6;
            assertTrue(at(q,wick,15,17).is(LANTERN));
            roofs.add(wick);
        }
        assertEquals(15,bays);
        assertEquals(2,roofs.size());
    }

    @Test void highAndLowTargetsReadFromBothSidesOfTheLineAndTheRoad(){
        int targets=0;
        for(var q:WallCourt.COURTS)if(q.use()==WallCourt.Use.BOWYER){
            for(int x:new int[]{-8,-3,3,8}){
                assertTrue(at(q,x,0,17).is(CHISELED_STONE_BRICKS));
                for(int y:new int[]{3,6}){
                    targets++;
                    int z=y==3?11:9;
                    assertTrue(at(q,x,y,z).is(TARGET));
                    for(int s:new int[]{-1,1}){
                        var shoulder=at(q,x+s,y,z);
                        assertTrue(shoulder.is(REDSTONE_LAMP));
                        assertFalse(shoulder.getValue(RedstoneLampBlock.LIT));
                    }
                    var mark=Vec3.atCenterOf(block(q,x,y,z));
                    for(int depth:new int[]{16,17,19,25,28})for(double eye:new double[]{2.62,3.35}){
                        var from=Vec3.atBottomCenterOf(block(q,x,0,depth)).add(0,eye,0);
                        for(int v=z+1;v<=depth;v++)for(int h=2;h<=6;h++){
                            var state=at(q,x,h,v);
                            if(state==null || state.isAir())continue;
                            var pos=block(q,x,h,v);
                            assertNull(state.getShape(EmptyBlockGetter.INSTANCE,pos).clip(from,mark,pos),
                                ()->q+" sightline "+from+" to "+mark+" crosses "+pos+" "+state);
                        }
                    }
                }
            }
        }
        assertEquals(120,targets);
    }
}
