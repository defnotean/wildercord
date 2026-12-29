package dev.wildercord.world.sites.oathhold;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.RotatedPillarBlock;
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

    private static void openWalk(int x,int z){
        var p=WinterGarden.PLAN;
        assertTrue(p.at(x,0,z).isSolidRender(),()->"soft ground at "+x+","+z);
        for(int y=1;y<=2;y++){
            var b=p.at(x,y,z);
            assertTrue(b==null || b.isAir(),()->"no walk at "+x+","+z+" "+b);
        }
    }

    @Test void senCanOfferTheSpareFromEitherSideOfTheLoom(){
        var p=WinterGarden.PLAN;
        for(int x=79;x<=86;x++)if(x!=82)openWalk(x,-605);
        assertTrue(p.at(82,1,-605).is(GILDED_BLACKSTONE));
        assertTrue(p.at(82,0,-605).is(RoyalMasonry.BRASS));
        assertNull(p.at(82,2,-605));
        for(int z=-609;z<=-604;z++)if(z!=-605)assertTrue(p.at(81,1,z).is(LOOM));
        // Neither the pail on the last loom nor the basket on the
        // first should intersect a lintel or the folded wool.
        assertNull(p.at(81,2,-604));
        assertNull(p.at(81,2,-609));
        for(int z=-619;z<=-602;z++){
            openWalk(80,z);
            for(int x=84;x<=86;x++)openWalk(x,z);
        }
    }

    @Test void theDryingLineHangsBetweenBothPegsAndTheSeatLooksTowardThePool(){
        var p=WinterGarden.PLAN;
        int start=WinterGarden.CZ+WashCourt.LINE;
        for(int z:new int[]{start,start+9})assertTrue(p.at(78,4,z).is(STRIPPED_BIRCH_LOG));
        for(int z=start+1;z<start+9;z++){
            for(int y=2;y<=4;y++)for(int x=77;x<=78;x++)assertNull(p.at(x,y,z),x+","+y+","+z);
        }
        for(int z=-607;z<=-605;z++){
            var s=p.at(78,1,z);
            assertTrue(s.is(CHERRY_STAIRS));
            assertEquals(net.minecraft.core.Direction.EAST,StreetSeat.Place.facing(s));
            assertNull(p.at(78,2,z));
            assertNull(p.at(78,3,z));
            openWalk(79,z);
        }
        // Use only the part of the plan on this side of the abbey.
        var works=new CivicPlan(a->{
            a.box(-40,0,-10,-20,0,9,STONE_BRICKS);
            WashCourt.draw(a);
        },true);
        ShipyardTest.together("wash arcade",works);
        for(int z=-615;z<=-607;z++)for(int x=89;x<=93;x++){
            if(x==93 && (z==-615 || z==-607))continue;
            assertTrue(p.at(x,1,z).is(WATER));
        }
        assertTrue(p.at(93,2,-611).is(WATER_CAULDRON));
        assertTrue(p.at(93,3,-611).is(GOLD_BLOCK));
        for(int x=89;x<=92;x++)assertTrue(p.at(x,1,-605).is(WATER_CAULDRON));
    }

    @Test void orrisCanStillReachHisHivesAndEveryCordHasWoodAboveIt(){
        var p=WinterGarden.PLAN;
        var origin=new BlockPos(0,0,WinterGarden.CZ);
        assertEquals(3,FrostPear.BOUGHS.size());
        for(var branch:FrostPear.BOUGHS){
            var at=branch.hook(origin);
            var peg=p.at(at.getX(),at.getY(),at.getZ());
            assertTrue(peg.is(STRIPPED_OAK_LOG));
            assertEquals(Direction.Axis.X,peg.getValue(RotatedPillarBlock.AXIS));
            assertTrue(p.at(at.getX()-1,at.getY(),at.getZ()).is(OAK_LOG));
            for(int y=3;y<at.getY();y++)assertNull(p.at(at.getX(),y,at.getZ()));
        }
        assertTrue(p.at(77,1,-550).is(OAK_LOG));
        for(int z=-557;z<=-543;z++){
            openWalk(76,z);
            if(z!=-550)openWalk(77,z);
            for(int x=84;x<=86;x++)openWalk(x,z);
        }
        for(int z:new int[]{-553,-549,-545}){
            assertTrue(p.at(91,2,z).is(BEEHIVE));
            for(int x=79;x<=90;x++)for(int y=3;y<=5;y++)assertNull(p.at(x,y,z));
        }
        assertTrue(p.at(88,1,-549).is(GILDED_BLACKSTONE));
        openWalk(87,-549);
        openWalk(87,-548);
        ShipyardTest.together("split pear",new CivicPlan(FrostPear::grow,true));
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
