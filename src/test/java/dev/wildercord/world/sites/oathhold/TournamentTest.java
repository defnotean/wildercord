package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class TournamentTest {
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

    @Test void civicPostsAndEquipment(){
        var p=TournamentGround.PLAN;
        var all=OathholdPopulation.sampleAllPlannedCitizens();
        for(var guest:TournamentSeats.ALL)assertTrue(all.contains(guest));
        int n=0;
        int fighters=0,supporters=0;
        for(var who:all){
            int x=who.lx()+612,z=who.lz(),y=who.ly()-1;
            if(Math.abs(x)>72 || Math.abs(z)>72)continue;
            clear(p,x,y,z);
            assertTrue(p.at(x,y,z)!=null && !p.at(x,y,z).isAir(),"ground missing "+who);
            if(SandFighter.at(who.lx(),who.ly(),who.lz(),who.archetype())!=null)fighters++;
            else if(SandStand.at(who.lx(),who.ly(),who.lz(),who.archetype())!=null)supporters++;
            else n++;
        }
        assertEquals(118,n);
        assertEquals(16,fighters);
        assertEquals(96,supporters);
        for(var guest:SandStand.ALL){
            assertTrue(all.contains(guest.post()));
            assertSame(guest,SandStand.decode(guest.ticket()));
            assertNull(SandCard.fighter(guest.ticket()));
            assertNull(SandCard.read(guest.ticket()));
            var post=guest.post();
            assertEquals(1,all.stream().filter(a->a.lx()==post.lx() && a.ly()==post.ly() && a.lz()==post.lz()).count());
        }
        for(var fighter:SandFighter.ALL)assertTrue(all.contains(fighter.post));
        clear(p,37,14,0);
        clear(p,37,14,-3);
        clear(p,-38,14,2);
        clear(p,68,0,-6);
        clear(p,-46,0,3);
        clear(p,46,0,-3);
        clear(p,-3,0,-46);
    }

    @Test void floorAndFourFightersGates(){
        var p=TournamentGround.PLAN;
        assertTrue(p.at(0,0,-14).is(SAND));
        assertTrue(p.at(0,0,0).is(GOLD_BLOCK));
        for(int x=-29;x<=29;x++)for(int z=-29;z<=29;z++){
            if(x*x+z*z<29*29)clear(p,x,0,z);
        }
        for(int s:new int[]{-1,1})for(int u=-2;u<=2;u++)for(int i=0;i<=76;i++){
            clear(p,s*i,0,u);
            clear(p,u,0,s*i);
        }
    }

    @Test void theSparringMarksStayLitBetweenMatches(){
        var p=TournamentGround.PLAN;
        for(int i=0;i<3;i++){
            int row=SandCard.row(i),lamps=0;
            for(int x=-6;x<=6;x++)for(int z=-6;z<=6;z++){
                if(p.at(x,0,z+row).is(OCHRE_FROGLIGHT)){
                    clear(p,x,0,z+row);
                    lamps++;
                }
            }
            assertEquals(8,lamps);
        }
    }

    @Test void pairedFlights(){
        var p=TournamentGround.PLAN;
        for(int s:new int[]{-1,1})for(int t:new int[]{-1,1}){
            for(int h=1;h<=16;h++){
                for(int k=8;k<=10;k++){
                    clear(p,s*k,h,t*(31+h));
                    clear(p,t*(31+h),h,s*k);
                    assertTrue(p.at(s*k,h,t*(31+h)).getBlock() instanceof net.minecraft.world.level.block.StairBlock);
                }
            }
            for(int h=1;h<=10;h++)for(int k=50;k<=52;k++){
                clear(p,s*(1+h),16+h,t*k);
                clear(p,t*k,16+h,s*(1+h));
            }
        }
    }
}
