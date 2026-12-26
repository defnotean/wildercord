package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static net.minecraft.world.level.block.Blocks.*;

class WinterGardenTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void everyoneHasRoom(){
        var p=WinterGarden.PLAN;
        for(var a:GarthHands.ALL){
            int x=a.lx(),y=a.ly(),z=a.lz();
            for(int i=0;i<=1;i++){
                var b=p.at(x,y+i,z);
                assertTrue(b==null || b.isAir(),()->"Garth "+x+" "+y+" "+z+" "+b);
            }
            assertFalse(p.at(x,y-1,z).isAir(),a.toString());
        }
        for(int side:new int[]{-1,1}){
            for(int y=1;y<=7;y++){
                var rung=p.at(93*side,y,-580+10*side);
                assertTrue(rung.is(LADDER));
                assertTrue(p.at(94*side,y,-580+10*side).is(STRIPPED_DARK_OAK_LOG));
            }
            assertTrue(p.at(89*side,6,-580).is(SEA_LANTERN));
        }
        for(int[] point:new int[][]{{87,-576},{-87,-585},{-87,-584},{-87,-583},{88,-549},{82,-605}}){
            assertTrue(p.at(point[0],1,point[1]).is(GILDED_BLACKSTONE));
            assertTrue(p.at(point[0],0,point[1]).is(RoyalMasonry.BRASS));
        }
    }

    @Test void witnessesHaveUniqueSeatsAndNames(){
        var census=OathholdPopulation.sampleAllPlannedCitizens();
        for(var w:DawnWitness.values()){
            assertEquals(1,census.stream().filter(p->DawnWitness.at(p.lx(),p.ly(),p.lz(),p.archetype())==w).count(),w.name);
            assertEquals(w.name,OathholdCitizenRules.identityFor(w.x,w.y,w.z,w.role).givenName());
            assertEquals(w,DawnWitness.restore(w.name(),w.role));
            assertEquals(w,DawnWitness.named(w.ordinal()+1));
            assertEquals("dawn_"+w.name().toLowerCase(java.util.Locale.ROOT),w.rig());
        }
    }

    @Test void unknownFacesUseTheOrdinaryWardOutfit(){
        for(int code:new int[]{-1,0,DawnWitness.values().length+1,Integer.MAX_VALUE}){
            assertNull(DawnWitness.named(code));
        }
    }

    @Test void inkHasOneReadingAndNeverErasesAnotherStory(){
        int bare=Daybreak.CALL|Daybreak.WAKE|Daybreak.PATCH|4096;
        assertEquals(bare,AbbeyLinen.press(bare,1));
        for(int extra:new int[]{0,Daybreak.FLEECE}){
            int clean=bare|Daybreak.MEND|extra;
            int first=AbbeyLinen.press(clean,1);
            int second=AbbeyLinen.press(first,0);
            assertEquals(1,AbbeyLinen.count(first));
            assertEquals(2,AbbeyLinen.count(second));
            assertEquals(clean,AbbeyLinen.press(first,2));
            assertEquals(clean,AbbeyLinen.press(second,1));
            int end=AbbeyLinen.press(second,2);
            assertEquals(clean|Daybreak.PROOF,end);
            assertEquals(3,AbbeyLinen.count(end));
            for(int i=-1;i<=3;i++)assertEquals(end,AbbeyLinen.press(end,i));
        }
    }
}
