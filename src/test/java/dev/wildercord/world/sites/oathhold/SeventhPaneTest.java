package dev.wildercord.world.sites.oathhold;

import dev.wildercord.lore.Keepsake;
import java.util.HashSet;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.SeventhPane.*;
import static org.junit.jupiter.api.Assertions.*;

class SeventhPaneTest {
    @Test void onlyOneOrderMakesGlass(){
        int winners=0;
        for(int k=0;k<81;k++){
            int ink=0x91;
            for(int n=k,i=0;i<4;i++,n/=3)ink=strike(ink,n%3);
            if((ink&GLASS)!=0)winners++;
            assertEquals(0x91,ink&ALL);
        }
        assertEquals(1,winners);
        int ink=0x53;
        for(int i:new int[]{1,0,2,0,1,2,0,2,1,2})ink=strike(ink,i);
        assertEquals(GLASS|0x53,ink);
        assertEquals(ink,strike(ink,1));
        assertEquals(ink,strike(ink,-1));
    }
    @Test void aWitnessAndATokenLightOneLamp(){
        for(var route:GlassRoad.ROUTES){
            int before=route.bit;
            var gift=route.tokens.getLast();
            assertEquals(before,hang(before,gift.bit));
            int hung=hang(before|GLASS,gift.bit);
            assertEquals(before,lamps(hung));
            assertEquals(1,count(hung));
            assertEquals(hung,hang(hung,gift.bit));
            assertEquals(1,count(hang(GLASS,gift.bit)));
            assertEquals(1,count(hang(GLASS|before,0)));
        }
        assertEquals(0,count(hang(GLASS,~Keepsake.GIFTS)));
        assertEquals(8,count(hang(GLASS,Keepsake.GIFTS)));
    }
    @Test void nellNeedsAFullBookAndAHumanAnswer(){
        int before=GLASS|0x7f00;
        assertEquals(before,lastLetter(before,GlassFolk.HESTER,4));
        int full=hang(before,Keepsake.GIFTS);
        assertEquals(full,lastLetter(full,GlassFolk.NELL,5));
        int letter=lastLetter(full,GlassFolk.HESTER,4);
        assertTrue((letter&HESTER)!=0);
        assertEquals(letter,lastLetter(letter,GlassFolk.FINCH,6));
        int stay=lastLetter(letter,GlassFolk.NELL,5),road=lastLetter(letter,GlassFolk.NELL,6);
        assertEquals(HEARTH,stay&END);
        assertEquals(TRAVELLER,road&END);
        assertEquals(road,lastLetter(road,GlassFolk.NELL,5));
        assertEquals(stay,lastLetter(stay,GlassFolk.NELL,6));
        assertEquals(80,GlassHome.delay(stay));
        assertEquals(40,GlassHome.delay(road));
        assertEquals(8,count(stay));
        assertEquals(4,stage(road));
    }
    @Test void signedLeafAndWalkingDirections(){
        var slip=new OwlCompass.Leaf(987,50);
        for(int i=-2;i<12;i++){
            var trace=new OwlCompass.Trace(987,i);
            assertEquals(i>=-1&&i<8,OwlCompass.validChoice(slip,trace,49));
            assertFalse(OwlCompass.validChoice(slip,trace,51));
            assertFalse(OwlCompass.validChoice(slip,new OwlCompass.Trace(9876,i),0));
            assertFalse(OwlCompass.validChoice(null,trace,0));
        }
        var directions=new HashSet<String>();
        for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++){
            var hint=OwlFlight.bearing(BlockPos.ZERO,new BlockPos(dx*70,144,dz*70));
            assertTrue(directions.add(hint));
        }
        assertTrue(OwlFlight.bearing(BlockPos.ZERO,new BlockPos(-90,84,0)).startsWith("west"));
        assertTrue(OwlFlight.bearing(BlockPos.ZERO,new BlockPos(85,2,-85)).startsWith("northeast"));
    }
}
