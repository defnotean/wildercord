package dev.wildercord.world.sites.oathhold;

import dev.wildercord.folk.VisitorBook;
import io.netty.buffer.Unpooled;
import java.util.HashSet;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.world.sites.oathhold.ReaderCard.*;

class ReaderCardTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void allLoanOrdersRoundTripWithoutManufacturingAnEnding(){
        var valid=new HashSet<ReaderCard>();
        var buf=Unpooled.buffer(8);
        try{
            for(int i=-1;i<=649;i++){
                var card=read(i);
                if(i<0 || i>=216 && i!=431 && i!=647){assertSame(BLANK,card);continue;}
                assertTrue(valid.add(card));
                assertEquals(i,card.code());
                assertEquals(card,SAVE.parse(com.mojang.serialization.JsonOps.INSTANCE,
                    new com.google.gson.JsonPrimitive(i)).getOrThrow());
                WIRE.encode(buf.clear(),card);
                assertEquals(card,WIRE.decode(buf));
                assertEquals(0,buf.readableBytes());
                for(int j=0;j<3;j++){
                    var old=card.loan(j);
                    for(int n=0;n<4;n++){
                        var q=card.choose(j,n);
                        boolean can=(n==1 || n==2) && old.choose();
                        assertEquals(can,!card.equals(q));
                        assertEquals(0,q.award(card));
                        if(can){
                            assertSame(q,q.choose(j,3-n));
                            var turn=q.recite(j);
                            assertEquals(n==BlueBinding.volume(j).match()?65:0,turn.award(q));
                            assertSame(turn,turn.recite(j));
                            if(turn.loan(j)==Loan.RETURNED){
                                assertTrue(turn.loan(j).choose());
                                assertEquals(Loan.LOVED,turn.choose(j,3-n).recite(j).loan(j));
                            }else assertSame(turn,turn.ask(j).choose(j,n));
                        }
                        for(int k=0;k<3;k++)if(k!=j)assertEquals(card.loan(k),q.recite(j).loan(k));
                    }
                    assertEquals(old==Loan.UNMET?Loan.ASKED:old,card.ask(j).loan(j));
                }
                for(var e:Ending.values()){
                    var after=card.bind(e);
                    boolean publish=!card.bound() && card.settled()==3 && e!=Ending.OPEN;
                    assertEquals(publish?135:0,after.award(card));
                    if(!publish)assertSame(card,after);
                    else assertSame(after,after.bind(Ending.WHEELS).bind(Ending.BUTTON));
                }
            }
        }finally{buf.release();}
        assertEquals(218,valid.size());
        assertEquals(BLANK,read(Integer.MAX_VALUE));
        assertEquals(BLANK,read(Integer.MIN_VALUE));
    }
    @Test void shelvesAreForTheReaderYouHeardAndNeverBlockAPartnersStory(){
        var titles=new HashSet<String>();
        var state=BLANK;
        for(int j:new int[]{1,2,0}){
            var f=FeatherFolk.get(5+j*2);
            var seat=FeatherFolk.get(11+j*2);
            var b=VisitorBook.EMPTY.with(LeafVoices.key(f.mate()),2);
            assertEquals(3,FirstReader.menu(state,f,0,b).menu().size());
            state=state.ask(j);
            var page=FirstReader.menu(state,f,0,b);
            for(int k=0;k<4;k++)assertEquals(k+1,page.menu().get(k).next());
            for(int k=0;k<3;k++)if(k!=j && state.loan(k)==Loan.UNMET)
                assertEquals(2,FirstReader.menu(state,FeatherFolk.get(5+k*2),0,b).menu().size());
            var sample=BlueBinding.volume(j);
            for(int n:new int[]{1,2}){
                var story=sample.sample(n);
                assertTrue(titles.add(story.title()));
                var preview=FirstReader.menu(state,f,n+4,b);
                assertEquals(n+6,preview.menu().getFirst().next());
                assertEquals(7-n,preview.menu().get(1).next());
                assertTrue(preview.words().getString().endsWith(story.page()));
                var loan=state.choose(j,n);
                var read=FirstReader.menu(loan,seat,4,b);
                assertEquals(preview.words().getString(),read.words().getString());
                assertEquals(9,read.menu().getFirst().next());
                assertEquals(n==sample.match()?sample.yes():sample.no(),FirstReader.menu(loan,seat,9,b).words().getString());
            }
            state=state.choose(j,sample.match()).recite(j);
            assertEquals(sample.again(),FirstReader.menu(state,seat,4,b).words().getString());
            assertEquals(sample.thanks(),FirstReader.menu(state,f,4,b).words().getString());
        }
        assertEquals(6,titles.size());
        var author=FeatherFolk.get(1);
        assertEquals(1,FirstReader.menu(BLANK,author,4,VisitorBook.EMPTY).menu().size());
        assertEquals(3,FirstReader.menu(state,author,4,VisitorBook.EMPTY).menu().size());
        for(int i:new int[]{10,11}){
            var e=Ending.values()[i-9];
            var last=FirstReader.menu(state,author,i,VisitorBook.EMPTY);
            assertEquals(BlueBinding.last(e),last.words().getString());
            var book=BlueBinding.copy(e,"Ink");
            assertEquals(11,book.pages().size());
            assertTrue(book.pages().getFirst().raw().getString().contains("Ink"));
            assertTrue(book.pages().get(9).raw().getString().contains(last.words().getString()));
            for(var p:book.pages())assertTrue(p.raw().getString().length()<197);
        }
    }
}
