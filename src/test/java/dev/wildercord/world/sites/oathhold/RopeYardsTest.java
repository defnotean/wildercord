package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.RailLesson.*;
import static org.junit.jupiter.api.Assertions.*;

class RopeYardsTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void headroomForTheFullWeaponAndBothPublicWays(){
        for(int s:new int[]{-1,1}){
            var plan=RopeYards.hallAt(s);
            int[] b=plan.bounds();
            assertTrue(b[0]>=X-7 && b[2]<=X+7 && b[1]>=s*Z-16 && b[3]<=s*Z+16);
            assertTrue(plan.at(X,0,s*Z).is(RopeYards.PRINT));
            assertTrue(plan.at(X,0,s*(Z+1)).is(RoyalMasonry.GOLD));
            for(int x=-1;x<=1;x++)for(int z=-12;z<=11;z++)
                for(int y=1;y<=3;y++)assertNull(plan.at(X+x,y,s*(Z+z)));
            for(int x=-7;x<=7;x++)for(int z=-1;z<=1;z++)
                for(int y=1;y<=3;y++)assertNull(plan.at(X+x,y,s*(Z+z)));
            for(var f:RailLesson.values())if(f.side==s){
                var steel=f.sword.positions();
                for(int age=0;age<=LENGTH*4;age++){
                    var mat=f.weapon(age/4F);
                    for(int i=0;i<steel.length;i+=3){
                        var v=mat.transformPosition(new org.joml.Vector3f(steel[i],steel[i+1],steel[i+2]));
                        int x=X+Math.round(v.x),y=(int)Math.floor(v.y)+1,z=s*Z+Math.round(v.z);
                        if(plan.at(x,y,z)!=null)fail(f+" at "+age/4F+" crossed "+x+","+y+","+z);
                    }
                }
            }
        }
    }

    @Test void keepTheWindowsAndTheCanalRoad(){
        var p=RopeYards.WINDOWS;
        for(int z=66;z<90;z++)for(int x=29;x<=33;x++)for(int y=1;y<=2;y++)assertNull(p.at(x,y,z));
        for(int z:new int[]{72,78,84}){
            for(int x=-1;x<=1;x++)for(int y=1;y<=3;y++)assertNull(p.at(34,y,z+x));
        }
    }
}