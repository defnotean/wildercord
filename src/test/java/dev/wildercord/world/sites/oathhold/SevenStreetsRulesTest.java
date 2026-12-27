package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.VisitorBook;
import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.SevenStreets.*;
import static org.junit.jupiter.api.Assertions.*;

class SevenStreetsRulesTest {
    @BeforeAll static void init(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    @Test void theThreePossibleRecipesAreIndependentOfTheTrim(){
        var flavors=new HashSet<String>();
        int seed=ASKED|PRIVATE;
        assertEquals(0,weave(0,0));
        assertEquals(0,pour(0,0));
        assertEquals(seed,weave(seed,1));
        for(int side:new int[]{-1,1}){
            int start=weave(weave(seed,0),side);
            assertEquals(ASKED|PRIVATE|BLUE|WOVEN|(side<0?0:SCARLET),start);
            assertEquals(start,weave(start,-side));
            for(int menu=0;menu<81;menu++){
                int bits=start|SCALE;
                int n=menu;
                for(int j=0;j<4;j++){
                    bits=pour(bits,n%3);
                    n/=3;
                    assertEquals(start|SCALE,bits&(ASKED|PRIVATE|BLUE|WOVEN|SCARLET|SCALE));
                    assertTrue(weight(bits)<=7 && scoops(bits)<=4);
                    assertEquals(weight(bits)==7,(bits&BALANCED)!=0);
                    if(weight(bits)==7){
                        flavors.add(filling(bits));
                        for(int i=0;i<3;i++)assertEquals(bits,pour(bits,i));
                    }
                }
            }
        }
        assertEquals(3,flavors.size());
        assertEquals(SCALE,pour(pour(SCALE,2),2));
        int small=SCALE;
        for(int j=0;j<4;j++)small=pour(small,0);
        assertEquals(SCALE,small);
    }

    @Test void inviteFamiliarFacesBeforeFillingFromTheOldStreets(){
        var book=VisitorBook.EMPTY;
        assertEquals(7,guests(letters(book)).size());
        for(String who:new String[]{"PIP","SEN","JO","LOU","TOB","MIRI","REN"})
            book=book.with("dawn/"+who,who.equals("PIP")?3:1);
        var picked=guests(letters(book));
        for(var who:new DawnWitness[]{DawnWitness.JUNE,DawnWitness.BALA,DawnWitness.PIP,DawnWitness.FER,
                DawnWitness.REN,DawnWitness.MIRI,DawnWitness.TOB})assertTrue(picked.contains(who));
        assertEquals(7,new HashSet<>(picked).size());
        for(var w:DawnWitness.values()){
            book=book.with("dawn/"+w.name(),3);
            var seats=guests(letters(book));
            assertEquals(7,seats.size());
            assertEquals(seats.contains(DawnWitness.PIP),seats.contains(DawnWitness.FER));
        }
    }

    @Test void aPilotGetsOneSeat(){
        var seats=guests(letters(dev.wildercord.folk.VisitorBook.EMPTY.with("dawn/OSA",3)));
        assertTrue(seats.contains(DawnWitness.OSA));
        assertFalse(seats.contains(DawnWitness.PIP));
        assertEquals(7,seats.size());
    }
    @Test void everyInvitationHasItsOwnMealAndHomecoming(){
        var meals=new HashSet<String>();
        var thanks=new HashSet<String>();
        var places=new HashSet<Company.Outing>();
        int mask=0;
        for(var c:Company.values()){
            assertEquals(c,Company.of(c.friend));
            assertEquals(c,Company.find(c.ordinal()));
            assertTrue(meals.add(c.meal));
            assertTrue(thanks.add(c.home));
            assertTrue(c.memory.length()>52);
            assertEquals(0,mask&c.bit());
            mask|=c.bit();
            places.add(c.outing);
        }
        assertEquals(7,places.size());
        assertEquals(29,Integer.bitCount(mask));
        assertEquals(DawnWitness.values().length,Company.count());
    }
}
