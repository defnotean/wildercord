package dev.wildercord.familiar;

import com.mojang.serialization.JsonOps;
import dev.wildercord.folk.LifeHistory;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static org.junit.jupiter.api.Assertions.*;

class LanternBookTest {
    private final UUID owner=new UUID(73,300),one=new UUID(80,88),two=new UUID(90,25);
    private Bonds.Bond bond(UUID id){return new Bonds.Bond(id.toString(),"life","",0,false);}
    private LifeHistory firstLight(UUID id){
        return LifeHistory.EMPTY.learn(id,new LifeHistory.Memory(owner,LifeHistory.NONE,SHARED,
                "first_light",new BlockPos(1,72,3),40,0));
    }
    @Test void anOlderKeyHasAStableOwnerSpecificFallback(){
        assertEquals(one,WispVisits.identity(owner,one.toString()));
        var old=WispVisits.identity(owner,"bad-key");
        assertEquals(old,WispVisits.identity(owner,"bad-key"));
        assertNotEquals(old,WispVisits.identity(two,"bad-key"));
        assertNotEquals(old,WispVisits.identity(owner,"x"));
        assertNotEquals(LifeHistory.NONE,WispVisits.identity(owner,LifeHistory.NONE.toString()));
    }
    @Test void onePrivateJournalPerKnownBond(){
        var held=Bonds.NONE.with(bond(one)).with(bond(two));
        var page=new WispVisits.Page(one,firstLight(one),44);
        var second=new WispVisits.Page(two,LifeHistory.EMPTY,-1);
        var book=WispVisits.Book.EMPTY.save(owner,held,page).save(owner,held,second);
        assertEquals(2,book.pages().size());
        assertEquals(firstLight(one),book.find(one).history());
        assertEquals(LifeHistory.EMPTY,book.find(two).history());
        assertSame(book,book.save(owner,held,new WispVisits.Page(owner,firstLight(one),0)));
        var wire=WispVisits.Book.CODEC.encodeStart(JsonOps.INSTANCE,book).getOrThrow();
        assertEquals(book,WispVisits.Book.CODEC.parse(JsonOps.INSTANCE,wire).getOrThrow());
        assertFalse(Bonds.CODEC.encodeStart(JsonOps.INSTANCE,held).getOrThrow().toString().contains("first_light"));
        assertEquals(1,book.save(owner,Bonds.NONE.with(bond(one)),page).pages().size());
        assertFalse(page.missed(2443));assertTrue(page.missed(2444));
        assertFalse(second.missed(99999));
    }
    @Test void boundedByTheLanternLimit(){
        Bonds held=Bonds.NONE;
        for(int i=0;i<20;i++)held=held.with(bond(new UUID(90,i)));
        var book=WispVisits.Book.EMPTY;
        for(var bond:held.bonds())book=book.save(owner,held,
                new WispVisits.Page(UUID.fromString(bond.id()),LifeHistory.EMPTY,-1));
        assertEquals(WispRules.MAX_BONDS,book.pages().size());
        var encoded=WispVisits.Book.CODEC.encodeStart(JsonOps.INSTANCE,book).getOrThrow();
        var overflow=encoded.getAsJsonArray();
        overflow.add(overflow.get(0));
        assertTrue(WispVisits.Book.CODEC.parse(JsonOps.INSTANCE,overflow).error().isPresent());
    }
    @Test void trustAndInjuryChangeTheSameWispsFlight(){
        var cool=WispVisits.flight(one,LifeHistory.EMPTY,owner);
        var familiar=WispVisits.flight(one,firstLight(one),owner);
        var same=WispVisits.flight(one,firstLight(one),owner);
        assertNotEquals(familiar,WispVisits.flight(two,firstLight(two),owner));
        assertEquals(familiar,same);
        assertEquals(Math.signum(cool.side()),Math.signum(familiar.side()));
        assertTrue(Math.abs(familiar.side())<Math.abs(cool.side()));
        for(long tick=20;tick<400;tick++){
            var field=familiar.offset(tick,false,false);
            var watch=familiar.offset(tick,true,false);
            assertTrue(Math.abs(field.x)<1.22 && Math.abs(field.x)>.34 && field.z>.09);
            assertTrue(watch.y<field.y);
            assertEquals(field,same.offset(tick,false,false));
            assertTrue(field.distanceTo(familiar.offset(tick+1,false,false))<.05);
        }
    }
}
