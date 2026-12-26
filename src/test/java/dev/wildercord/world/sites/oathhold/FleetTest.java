package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class FleetTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }


    private static void clear(ShipRegister f,int x,int y,int z){
        var p=ImperialFleet.plan(f);
        var below=p.at(f.turn*x,y,f.turn*z);
        assertTrue(below!=null && !below.isAir(),"no floor "+f+" "+x+" "+y+" "+z);
        for(int v=1;v<=3;v++){
            var b=p.at(x*f.turn,y+v,z*f.turn);
            assertTrue(b==null || b.isAir(),"closed at "+f+" "+x+","+(y+v)+","+z+" by "+b);
        }
    }

    @Test void rigging(){
        var east=net.minecraft.world.level.block.CrossCollisionBlock.EAST;
        var west=net.minecraft.world.level.block.CrossCollisionBlock.WEST;
        var test=new CivicPlan(p->p.rib(-18,10,0,17,34,0,DARK_OAK_FENCE),true);
        for(int x=-18;x<17;x++){
            int y=10+Math.round((x+18)*24f/35);
            assertTrue(test.at(x,y,0).getValue(east));
            assertTrue(test.at(x+1,y,0).getValue(west));
        }
        for(var f:ShipRegister.values()){
            var p=ImperialFleet.plan(f);
            int links=0;
            for(int x=-57;x<=57;x++)for(int y=25;y<84;y++){
                var b=p.at(x,y,0);
                if(b!=null && b.is(DARK_OAK_FENCE) && b.getValue(east))links++;
            }
            assertTrue(links>8,"missing stays on "+f+" "+links);
        }
    }

    @Test void posts(){
        assertEquals(76,ShipCompany.ALL.size());
        for(var person:ShipCompany.ALL){
            var f=java.util.Arrays.stream(ShipRegister.values())
                .min(java.util.Comparator.comparingInt(s->Math.abs(person.lx()-s.x)+Math.abs(person.lz()-s.z))).orElseThrow();
            clear(f,(person.lx()-f.x)*f.turn,person.ly()-1,(person.lz()-f.z)*f.turn);
        }
    }
    @Test void shipColours(){
        var shapes=new java.util.HashSet<String>();
        for(var f:ShipRegister.values()){
            var p=ImperialFleet.plan(f);
            int center=ShipColours.pile(f);
            assertEquals(switch(f){
                case SUN_CROWN, SCARLET_KITE -> 18;
                case PEARL_HART, GREEN_BELL -> 27;
                case TWILIGHT_SCHOOL, FIRE_SALT -> 199;
            },Math.abs(f.z(center*f.berth())));
            for(int u=4;u<=8;u++){
                int z=f.z(f.berth()*(f.bridge()-(f.outer()?1:0)));
                var lamp=HarborPiers.PLAN.at(f.x(u),3,z);
                assertFalse(lamp!=null && lamp.is(LANTERN),"quay light in gangway "+f);
            }
            for(int i=center-3;i<=center+3;i++)for(int x=4;x<=8;x++){
                clear(f,x,1,i*f.berth());
                var b=p.at(x*f.turn,5,i*f.berth()*f.turn);
                assertTrue(b==null || b.isAir(),"gangway "+f+" "+i+" "+x+" "+b);
            }
            var profile=new StringBuilder();
            int at=center*f.turn*f.berth();
            for(int x=-7;x<=7;x++)for(int h=7;h<=17;h++){
                var block=p.at(f.turn*(6+x),h,at);
                profile.append(block==null || block.isAir()?' ':'#');
            }
            assertTrue(shapes.add(profile.toString()),"same silhouette "+f);
            assertTrue(p.at(f.turn*6,1,at).is(OCHRE_FROGLIGHT));
        }
        assertEquals(6,shapes.size());
    }

    @Test void flightDecks(){
        for(var f:ShipRegister.values()){
            for(int s:new int[]{-1,1}){
                for(int i=0;i<4;i++)for(int z=4;z<=5;z++)clear(f,-16+4*i,1,z*s);
                for(int y=f.deck;y<=f.stern;y++)clear(f,-17+(f.stern-y),y,s*6);
                for(int y=f.deck;y<=f.bow;y++)clear(f,18-(f.bow-y),y,s*6);
                clear(f,-18,f.stern,s*6);
                clear(f,19,f.bow,s*6);
            }
            clear(f,-14*f.turn,1,0);
            clear(f,-12,f.deck,2);
            clear(f,16,1,-2);
            for(int i=1;i<=f.deck;i++)clear(f,i,i,0);
            for(int i=f.beam-3;i<=f.bridge();i++){
                int y=Math.min(f.deck,Math.max(1,f.deck+6+f.beam-i));
                clear(f,6,y,i*f.berth());
            }
        }
    }

    @Test void berthsAndChannels(){
        var pier=HarborPiers.PLAN;
        for(int start:new int[]{729,798,879}){
            for(int x=start-5;x<=start+5;x++)for(int z=-7;z<=7;z++){
                assertTrue(OathholdTerrain.isHarborBasinWater(x,z));
                for(int y=-2;y<4;y++)assertNull(pier.at(x,y,z),"blocked at "+x+" "+z+" "+y);
            }
        }
        var ships=new java.util.HashSet<String>();
        var people=OathholdPopulation.sampleAllPlannedCitizens();
        for(var p:ShipCompany.ALL)assertTrue(people.contains(p));
        for(var f:ShipRegister.values()){
            int[] limits=ImperialFleet.plan(f).bounds();
            assertTrue(limits[0]>=-65 && limits[2]<=65 && limits[1]>=-62 && limits[3]<=62);
            assertTrue(ships.add(f.name));
            assertTrue(ships.add(f.log.get(0)));
            assertTrue(ships.add(f.order));
            var deck=pier.at(f.x(6),1,f.z(f.berth()*f.bridge()));
            assertTrue(deck!=null && !deck.isAir());
        }
        var hart=ShipRegister.PEARL_HART;
        assertTrue(ImperialFleet.plan(hart).at(-2,18,0).is(DARK_OAK_LOG));
    }
}
