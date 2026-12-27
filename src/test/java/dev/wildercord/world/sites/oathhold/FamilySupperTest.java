package dev.wildercord.world.sites.oathhold;

import org.junit.jupiter.api.Test;
import java.util.HashSet;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.world.sites.oathhold.FamilySupper.*;

class FamilySupperTest {
    static int finish(int ink,int i){
        int base=ink;
        int next=order(ink,i);
        assertEquals(i,open(next));
        for(int j=0;j<4;j++){
            assertEquals(j,steps(next));
            int pan=next(next);
            for(int wrong=-1;wrong<=5;wrong++)if(pan!=wrong)assertEquals(next,stir(next,wrong));
            for(int boat=0;boat<6;boat++)assertEquals(next,order(next,boat));
            assertEquals(next,give(next,i,true));
            assertEquals(j==3,pan==3);
            next=stir(next,pan);
        }
        assertEquals(-1,open(next));
        assertEquals(-1,next(next));
        assertEquals(0,steps(next));
        assertEquals(base|(1<<i),next);
        return next;
    }

    @Test void sixRecipesAndBothChoicesInAnyOrder(){
        var recipes=new HashSet<String>();
        for(int i=0;i<6;i++){
            var keys=new HashSet<Integer>();
            assertTrue(recipes.add(recipe(i)));
            for(int j=0;j<4;j++)assertTrue(keys.add(pan(i,j)));
            var q=GalleyStory.of(i);
            assertNotEquals(q.home(),q.sea());
            assertNotEquals(q.after(),q.echo());
        }
        for(int mask=0;mask<=ALL;mask++){
            int bits=0;
            for(int i:new int[]{1,3,2,4,0,5})bits=finish(bits,i);
            assertEquals(ALL,basket(bits));
            assertEquals(0,served(bits));
            bits=pack(bits);
            assertEquals(ALL,bread(bits));
            assertEquals(bits,pack(bits));
            for(int i:new int[]{5,1,2,3,0,4}){
                boolean branch=(mask&1<<i)!=0;
                int served=answer(bits,CrewSeat.get(i+7),branch?6:5);
                assertEquals(branch,second(served,i));
                assertEquals(branch?3:2,CrewVoice.answerMark(CrewSeat.get(i+7),served,1));
                assertEquals(0,(basket(served)&1<<i));
                assertEquals(served,give(served,i,!branch));
                assertEquals(served,order(served,i));
                bits=served;
            }
            assertEquals(0,basket(bits));
            assertEquals(ALL,served(bits));
            assertEquals(mask,bits>>>12&ALL);
            assertEquals(ALL,bread(bits));
        }
    }

    @Test void aPartlyCookedMealCanSurviveAnotherDelivery(){
        int a=finish(0,2);
        int b=order(a,5);
        b=stir(b,pan(5,0));
        int bread=pack(b);
        assertEquals(4,bread(bread));
        int c=give(bread,2,true);
        assertEquals(5,open(c));
        assertEquals(1,steps(c));
        for(int i=1;i<4;i++)c=stir(c,next(c));
        assertEquals(32,basket(c));
        assertEquals(4,bread(c));
        assertEquals(4,served(c));
        assertTrue(second(c,2));
        assertEquals(36,bread(pack(c)));
    }

    @Test void exactOrderAndSpeakerMatter(){
        int bits=finish(0,5);
        var greetings=new HashSet<String>();
        for(var at:CrewSeat.ALL){
            var voice=CrewVoice.menu(at,0,0,false,false);
            assertTrue(greetings.add(voice.words().getString()),at.name());
            assertFalse(voice.menu().isEmpty());
            for(int n=0;n<=13;n++){
                int answer=answer(bits,at,n);
                if(at.job()!=CrewSeat.Job.GUEST || at.boat()!=5 || (n!=5 && n!=6))
                    assertEquals(0,served(answer));
                if(at.job()!=CrewSeat.Job.BAKER || n!=4)assertEquals(0,bread(answer));
                if(at.job()!=CrewSeat.Job.COOK || n!=3)assertEquals(-1,open(answer));
                for(int test:new int[]{0,bits,ALL,ALL|ALL<<6,ALL|ALL<<6|ALL<<12}){
                    var page=CrewVoice.menu(at,test,n,true,false);
                    assertTrue(page.words().getString().length()<=204,at.name()+" "+page.words().getString());
                    assertTrue(page.menu().size()<=3);
                    for(var choice:page.menu()){
                        assertTrue(choice.text().getString().length()<=60,choice.text().getString());
                        assertTrue(choice.next()>=0 && choice.next()<=13);
                    }
                }
            }
        }
    }

    @Test void invalidAndRepeatedInputsDoNothing(){
        for(int n:new int[]{-1,6,19,1000}){
            assertEquals(0,order(0,n));
            assertEquals(0,give(0,n,true));
            assertEquals(-1,pan(n,0));
        }
        assertEquals(-1,next(7<<24));
        assertEquals(0,pack(0));
        assertEquals(0,stir(0,3));
        assertEquals(0,give(0,3,true));
        assertEquals(ALL,order(ALL,0));
        assertEquals(ALL,stir(ALL,0));
    }
}
