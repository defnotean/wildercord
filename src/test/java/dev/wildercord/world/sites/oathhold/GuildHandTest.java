package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.GuildHand.*;
import static java.lang.Math.*;
import static org.junit.jupiter.api.Assertions.*;

final class GuildHandTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
    @Test void sixDifferentNeighbours(){
        var names=new HashSet<String>();
        var styles=new HashSet<String>();
        var all=OathholdPopulation.sampleAllPlannedCitizens();
        var posts=new HashSet<>(all);
        int newPosts=0,clerks=0;
        assertEquals(942,ALL.size());
        for(var f:ALL){
            var p=f.post();
            assertSame(f,get(f.id()));
            assertSame(f,assigned(f.square(),f.duty()));
            assertSame(f,read(f.id(),p.archetype()));
            assertSame(f,at(p.lx(),2,p.lz(),p.archetype()));
            assertNull(at(p.lx(),3,p.lz(),p.archetype()));
            assertTrue(posts.contains(p),p::toString);
            assertTrue(names.add(f.name()),f::name);
            var face=OathholdCitizenRules.identityFor(p.lx(),p.ly(),p.lz(),p.archetype());
            int outfit=CityDress.outfit(face,p.lx(),p.ly(),p.lz());
            String style=CityDress.rig(p.archetype(),outfit)+"/"+CityDress.palette(face.skinTone(),outfit);
            assertTrue(styles.add(style),style);
            if(f.bench())newPosts++;
            if(f.clerk())clerks++;
        }
        assertEquals(314,newPosts);
        assertEquals(314,clerks);
        assertNull(get(943));
        assertNull(read(-1,null));
    }

    private static boolean clear(CivicPlan yard,int x,int z){
        var floor=yard.at(x,0,z);
        if(floor==null || floor.isAir())return false;
        for(int y=1;y<=2;y++){
            var b=yard.at(x,y,z);
            if(b!=null && !b.isAir())return false;
        }
        return true;
    }

    @Test void everyShiftHasWorkRoomAndAConversation(){
        for(var f:ALL){
            var a=f.square();
            var plan=CraftMarket.plan(a);
            var p=f.post();
            double reach=0;
            int busy=0,speech=0,chat=0;
            for(int i=0;i<f.period();i++){
                var q=f.step(i);
                double x=p.lx()-a.x()+q.dx(),z=p.lz()-a.z()+q.dz();
                double distance=hypot(q.dx(),q.dz());
                reach=max(reach,distance);
                if(distance>p.tether()-.45)fail(f+" outside the yard");
                for(int u=(int)floor(x+.19);u<=(int)floor(x+.81);u++)
                    for(int v=(int)floor(z+.19);v<=(int)floor(z+.81);v++)
                        if(!clear(plan,u,v))fail(f+" walking into "+u+","+v+" at "+i);
                if(q.work()>.95)busy++;
                if(f.speaking(i))speech++;
                for(int j=0;j<CREW;j++){
                    var partner=f.peer(j);
                    if(partner==f || partner.side()!=f.side())continue;
                    var target=partner.step(i);
                    double dx=partner.post().lx()-a.x()+target.dx()-x;
                    double dz=partner.post().lz()-a.z()+target.dz()-z;
                    double r=hypot(dx,dz);
                    if(r<.96)fail(f+" collided with "+partner);
                    if(r<3.8 && f.speaking(i) && !partner.speaking(i)){
                        double angle=toRadians(q.yaw());
                        if((-sin(angle)*dx+cos(angle)*dz)/r>.72)chat++;
                    }
                }
            }
            assertTrue(reach>6.25 && busy>55 && speech>22 && chat>8,
                f+" reach "+reach+", work "+busy+", speech "+speech+", facing "+chat);
        }
    }
}
