package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class CanalDistrictTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static void clear(CivicPlan p,int x,int y,int z){
        for(int v=1;v<=3;v++){
            var b=p.at(x,y+v,z);
            assertTrue(b==null || b.isAir(),"closed at "+x+","+(y+v)+","+z+" by "+b);
        }
    }

    @Test void theFleetAndTheWalkingLane(){
        var a=SixLightCanal.bank();
        var b=BellFleet.PLAN;
        assertEquals(6,CanalCrew.values().length);
        var stories=new java.util.HashSet<String>();
        for(var craft:CanalCrew.values()){
            assertEquals(2,craft.log.size());
            assertTrue(stories.addAll(craft.log));
            int s=craft.side,z=craft.z;
            for(int u=5;u<=10;u++){
                assertNotNull(b.at(u*s,0,z));
                clear(b,u*s,0,z);
                clear(a,u*s,0,z);
            }
            clear(b,4*s,0,z+s*2);
        }
        assertEquals(12,stories.size());
        for(int z=0;z<149;z++)for(int x=-1;x<=1;x++)clear(b,x,-1,z);
        for(int z:new int[]{56,116}){
            var p=SixLightCanal.span(z);
            for(int x=-12;x<=12;x++){
                int u=Math.abs(x),h=u==12?1:u>7?2:u==7?3:4;
                clear(p,x,h,0);
                assertNotNull(p.at(x,h,0));
                if(u==6||u==7||u==11||u==12)assertTrue(p.at(x,h,0).is(QUARTZ_STAIRS));
            }
            for(int x=-1;x<=1;x++)for(int k=-4;k<=4;k++){
                for(int y=0;y<=1;y++)assertNull(p.at(x,y,k));
            }
        }
    }

    @Test void seatingAndSpouts(){
        var p=LanternSquare.PLAN;
        clear(p,-7,1,0);
        clear(p,-12,1,-10);
        assertTrue(p.at(-10,46,3).is(OCHRE_FROGLIGHT));
        assertTrue(p.at(6,22,9).is(OCHRE_FROGLIGHT));
        assertTrue(p.at(0,1,6).is(WATER));
        assertTrue(p.at(-12,1,0).is(QUARTZ_STAIRS));
        for(var face:net.minecraft.core.Direction.Plane.HORIZONTAL){
            for(int h=1;h<=5;h++)assertTrue(p.at(face.getStepX()*5,h,face.getStepZ()*5).is(WATER));
        }
    }

    @Test void guardEverySideOfTheFourJetsButKeepTheCascade(){
        var p=LanternSquare.PLAN;
        var air=net.minecraft.world.level.EmptyBlockGetter.INSTANCE;
        var origin=net.minecraft.core.BlockPos.ZERO;
        for(var face:net.minecraft.core.Direction.Plane.HORIZONTAL){
            int x=face.getStepX()*5,z=face.getStepZ()*5;
            assertTrue(p.at(x,5,z).getFluidState().isSource());
            for(int h=2;h<=4;h++)assertFalse(p.at(x,h,z).getFluidState().isSource());
            for(var d:net.minecraft.core.Direction.Plane.HORIZONTAL){
                int a=x+d.getStepX(),b=z+d.getStepZ();
                for(int h=2;h<=5;h++){
                    var state=p.at(a,h,b);
                    if(h==4){
                        assertTrue(state==null || state.isAir(),"jet hidden at "+a+","+b);
                        continue;
                    }
                    assertTrue(state.isCollisionShapeFullBlock(air,origin));
                    assertTrue(state.getFluidState().isEmpty());
                    if(h==2)assertTrue(state.is(COPPER_GRATE.waxed().weathered()));
                    if(h==3)assertTrue(state.is(STAINED_GLASS.lightBlue()));
                }
            }
        }
    }

    @Test void crewCitizensAndBridgeUsers(){
        int n=0,ribbons=0,parade=0,relay=0;
        for(var who:OathholdPopulation.sampleAllPlannedCitizens()){
            int x=who.lx(),z=who.lz(),y=who.ly()-1;
            if(Math.abs(x)>26||z<0||z>212)continue;
            if(z==54 && Math.abs(x)<=12)clear(SixLightCanal.span(56),x,y,-2);
            else if(z>=150)clear(LanternSquare.PLAN,x,y,z-176);
            else if(z==56||z==116)clear(SixLightCanal.span(z),x,y,0);
            else if(Math.abs(x)<10)clear(BellFleet.PLAN,x,y,z);
            else clear(SixLightCanal.bank(),x,y,z);
            if(ButtonFolk.at(x,who.ly(),z,who.archetype())!=null)ribbons++;
            else if(SunBearer.at(x,who.ly(),z,who.archetype())!=null)parade++;
            else if(RelayHand.at(x,who.ly(),z,who.archetype())!=null)relay++;
            else n++;
        }
        assertEquals(2,relay);
        assertEquals(28,n);
        assertEquals(4,ribbons);
        assertEquals(2,parade);
    }

    @Test void dryGoodsStayDry(){
        var fish=new OathholdBuildings.Shop(7,6,OathholdBuildings.Trade.FISH,net.minecraft.core.Direction.SOUTH);
        int n=0;
        for(var p:java.util.List.of(BellFleet.PLAN,GrandBazaar.PLAN,fish.plan())){
            var bounds=p.bounds();
            for(int x=bounds[0];x<=bounds[2];x++)for(int z=bounds[1];z<=bounds[3];z++)for(int y=1;y<=6;y++){
                var b=p.at(x,y,z);
                if(b==null)continue;
                assertTrue(b.getFluidState().isEmpty(),"water source "+b);
                if(b.is(SEA_PICKLE)||b.is(DEAD_HORN_CORAL)||b.is(DEAD_BRAIN_CORAL))n++;
            }
        }
        assertTrue(n>=8);
    }
}
