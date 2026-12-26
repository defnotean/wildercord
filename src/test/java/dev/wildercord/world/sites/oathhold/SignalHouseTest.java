package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static net.minecraft.world.level.block.Blocks.*;

class SignalHouseTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void seeTheCallAndSaveThePartYouKnow(){
        for(int start:new int[]{0,Daybreak.TURN*230261,-3*Daybreak.TURN}){
            int book=64;
            assertEquals(64,Daybreak.press(65,1));
            for(int i=0;i<4;i++){
                int beat=start+i*Daybreak.BEAT+22;
                int index=Daybreak.shown(beat);
                assertEquals(index!=2,Daybreak.arm(beat,-1));
                assertEquals(index!=0,Daybreak.arm(beat,1));
                book=Daybreak.press(book,index);
                assertEquals(64+i+1,book);
            }
            assertEquals(-1,Daybreak.shown(start+4*Daybreak.BEAT+3));
            assertEquals(68,Daybreak.press(book,2));
        }
    }
    private static void empty(CivicPlan p,int x,int y,int z){
        var b=p.at(x,y,z);
        assertTrue(b==null || b.isAir(),()->x+" "+y+" "+z+" "+b);
    }
    @Test void roadAndBothGangwaysStayOpen(){
        var hall=SignalHouse.PLAN;
        var gallery=BoatChapel.PLAN;
        for(int y=2;y<=4;y++)for(int x=-2;x<=2;x++){
            for(int z=-12;z<=12;z++)empty(hall,x,y,z);
            for(int z=-8;z<=8;z++)empty(hall,z,y,x);
            for(int u=-14;u<=14;u++)empty(gallery,u,y,x);
        }
        for(int i=-1;i<=1;i++)assertTrue(hall.at(-6+i,2,-4).is(CHISELED_QUARTZ_BLOCK));
        for(int i=-6;i<=6;i+=2)assertTrue(gallery.at(i,2,-5).is(GILDED_BLACKSTONE));
        for(int i=2;i<=11;i++)for(int s:new int[]{-1,1}){
            assertTrue(hall.at(-3,i,s*10).is(LADDER));
            assertTrue(hall.at(-3,i,s*11)!=null && !hall.at(-3,i,s*11).isAir());
        }
        for(int s:new int[]{-1,1}){
            for(int x=12;x<=13;x++)for(int z=-8;z<=-3;z++){
                empty(gallery,s*x,2,z);
                empty(gallery,s*x,3,z);
            }
            for(int x=-5;x<=5;x++){
                empty(hall,x,11,5*s);
                empty(hall,x,12,5*s);
            }
        }
        for(var m:PierWatch.ALL){
            boolean crew=m.lx()<840;
            int x=m.lx()-(crew?766:920);
            for(int i=0;i<=1;i++)empty(crew?hall:gallery,x,m.ly()+i,m.lz());
        }
        assertTrue(hall.at(0,23,0).is(SEA_LANTERN));
        assertTrue(gallery.at(0,7,-7).is(SEA_LANTERN));
    }
}
