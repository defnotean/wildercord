package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import dev.wildercord.aura.world.SectRole;
import java.util.HashSet;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.CourtVoice.*;
import static org.junit.jupiter.api.Assertions.*;

final class CourtRollTest {
    @BeforeAll static void start(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}

    private static CourtRoll.Host school(Petition p,boolean second){
        int seat=p.number(second);
        return new CourtRoll.Host(SectRole.school(p.road.tokens.get(second?1:0).id),seat,991+seat,
            new UUID(871,seat),new BlockPos(22,18,319+seat),Long.MIN_VALUE);
    }

    @Test void allTwoHundredAndFiftySixRollsHaveAPrivateEndingAndTwoScrolls(){
        var patterns=new HashSet<Long>();
        var clerk=CourtGuest.get(20);
        for(int mask=0;mask<256;mask++){
            var b=CourtRoll.EMPTY;
            for(var q:Petition.ALL){
                var voice=CourtGuest.get(q.number(false));
                var partner=CourtGuest.get(q.number(true));
                boolean drill=(mask&q.road.bit)!=0;
                assertSame(b,step(b,clerk,WANT));
                assertSame(b,b.pledge(q,true));
                assertSame(b,b.file(q));
                assertSame(b,b.redeem());
                assertSame(b,b.give(q,school(q,false)));
                b=step(b,voice,WANT);
                assertFalse(b.both(q));
                assertSame(b,step(b,voice,KITCHEN));
                assertTrue(words(voice,b,WANT).words().getString().contains(partner.name()));
                b=step(b,partner,WANT);
                assertTrue(b.both(q));
                assertEquals(3,words(partner,b,COMPARE).menu().size());
                b=step(b,voice,drill?KITCHEN:LESSON);
                b=step(b,partner,drill?LESSON:KITCHEN);
                assertEquals(drill,b.drill(q));
                assertNotNull(words(voice,b,WHERE).words());
                assertTrue(b.offered(q));
                assertSame(b,b.file(q));
                var another=Petition.ALL.get((q.ordinal()+1)%8);
                assertSame(b,b.give(q,school(another,true)));
                var host=school(q,!drill);
                b=b.give(q,host);
                assertSame(b,b.give(q,school(q,drill)));
                assertSame(b,b.pledge(q,!drill));
                assertSame(b,b.visit(q,host.who(),1));
                assertTrue(b.delivered(q));
                assertEquals(q,b.ready());
                assertFalse(b.filed(q));
                assertSame(b,step(b,voice,FILE+q.road.slot));
                assertSame(b,step(b,CourtGuest.get(17),FILE+q.road.slot));
                assertEquals(FILE+q.road.slot,words(clerk,b,0).menu().getFirst().next());
                b=step(b,clerk,FILE+q.road.slot);
                assertTrue(b.filed(q));
                assertSame(b,b.file(q));
                assertNull(b.ready());
                assertEquals(q.claim(drill).outcome(),words(CourtGuest.get(q.number(drill)),b,0).words().getString());
                assertEquals(q.claim(!drill).alternative(),words(CourtGuest.get(q.number(!drill)),b,0).words().getString());
                assertSame(b,b.visit(q,new UUID(87,263),15));
                b=b.visit(q,host.who(),15);
                assertEquals(15,b.host(q).day());
                assertSame(b,b.visit(q,host.who(),15));
                assertSame(b,b.visit(q,host.who(),14));
                if(b.count()%4==0){
                    assertEquals(1,b.available());
                    b=b.redeem();
                    assertSame(b,b.redeem());
                }
            }
            assertEquals(8,b.count());
            assertEquals(8,b.hosts().size());
            assertEquals(2,b.scrolls());
            assertTrue(patterns.add(b.ink()));
            assertTrue(directions(b).contains("eight"));
            for(var q:Petition.ALL)assertEquals((mask&q.road.bit)!=0,b.drill(q));
        }
        assertEquals(0,CourtRoll.EMPTY.count());
        assertTrue(CourtRoll.EMPTY.hosts().isEmpty());
    }

    @Test void aReloadKeepsNamesPartialPetitionsAndUnspentCredit(){
        var b=CourtRoll.EMPTY;
        for(var r:Petition.ALL){
            b=b.hear(r,true);
            if(r.road.slot>=7)continue;
            b=b.hear(r,false).pledge(r,true);
            if(r.road.slot>=6)continue;
            b=b.give(r,school(r,true));
            if(r.road.slot>=5)continue;
            b=b.file(r);
        }
        assertEquals(5,b.count());
        assertEquals(1,b.available());
        var data=CourtRoll.CODEC.encodeStart(JsonOps.INSTANCE,b).getOrThrow();
        var loaded=CourtRoll.CODEC.parse(JsonOps.INSTANCE,data).getOrThrow();
        assertEquals(b,loaded);
        assertNotNull(loaded.ready());
        assertTrue(loaded.heard(Petition.CHOIR,true));
        assertFalse(loaded.both(Petition.CHOIR));
        assertThrows(UnsupportedOperationException.class,()->loaded.hosts().clear());
        assertEquals(0,loaded.redeem().available());
    }

    @Test void everyWindowHasBothVoicesAndAReachableMenu(){
        var lines=new HashSet<String>();
        for(var f:CourtGuest.ALL){
            assertTrue(lines.add(f.greeting()));
            if(f.hearing()!=null){
                var q=f.hearing();
                var pledge=q.claim(f.drill());
                assertTrue(lines.add(pledge.outcome()));
                assertTrue(lines.add(pledge.alternative()));
                assertTrue(lines.add(pledge.purpose()));
                assertEquals(pledge.first(),f.greeting());
                assertEquals(WANT,words(f,CourtRoll.EMPTY,0).menu().getFirst().next());
                assertEquals(q.road.tokens.get(f.drill()?1:0).rgb,f.colour());
            }
            for(int page=0;page<16;page++){
                var line=words(f,CourtRoll.EMPTY,page);
                assertTrue(line.words().getString().length()<=238,f.name());
                assertTrue(line.menu().size()<=6);
            }
        }
    }

    @Test void theMapRemembersAFriendButNeverMovesASignature(){
        var old=new CourtMap(java.util.Optional.of(new BlockPos(-2043,110,305)),java.util.List.of());
        var notes=CourtRoll.EMPTY;
        var map=old;
        int n=0;
        for(var p:Petition.ALL){
            var a=school(p,true);
            var b=school(p,false);
            map=map.meet(a);
            assertSame(map,map.meet(a));
            assertEquals(a,map.address(notes,n));
            assertEquals(n,CourtMap.suggest(notes.ink()));
            notes=notes.hear(p,false);
            assertTrue(CourtMap.stop(n,notes.ink()).hint().contains(p.lesson.name()));
            notes=notes.hear(p,true).pledge(p,false);
            assertTrue(CourtMap.stop(n,notes.ink()).hint().contains(p.kitchen.request()));
            assertTrue(CourtMap.stop(n,notes.ink()).hint().length()<=165);
            notes=notes.give(p,b);
            assertEquals(CourtMap.DESK,CourtMap.suggest(notes.ink()));
            assertEquals(b,map.address(notes,n));
            notes=notes.file(p);
            assertTrue(CourtMap.stop(n,notes.ink()).done());
            assertEquals(p.title,CourtMap.stop(n,notes.ink()).name());
            assertEquals(b,map.meet(a).address(notes,n));
            n++;
        }
        assertTrue(old.friends().isEmpty());
        assertEquals(8,map.friends().size());
        var both=map.meet(school(Petition.SKY,false));
        assertEquals(9,both.friends().size());
        assertEquals(school(Petition.SKY,true),both.atSchool(school(Petition.SKY,true).school()));
        assertEquals(school(Petition.SKY,false),both.address(CourtRoll.EMPTY,Petition.SKY.ordinal()));
        assertEquals(school(Petition.SKY,false),both.meet(school(Petition.SKY,true)).address(notes,Petition.SKY.ordinal()));
        assertTrue(CourtMap.stop(CourtMap.DESK,notes.ink()).done());
        assertNull(map.address(notes,CourtMap.DESK));
        var raw=CourtMap.CODEC.encodeStart(JsonOps.INSTANCE,map).getOrThrow();
        assertEquals(map,CourtMap.CODEC.parse(JsonOps.INSTANCE,raw).getOrThrow());
    }
}
