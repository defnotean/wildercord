package dev.wildercord.world.sites.oathhold;

import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import dev.wildercord.aura.world.Friendship;
import dev.wildercord.aura.world.SectCast;
import dev.wildercord.aura.world.MastersRules;
import dev.wildercord.world.sites.masters.SectSilk;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.wildercord.world.sites.oathhold.WingYard.*;
import static dev.wildercord.world.sites.oathhold.TwinBook.*;
import static dev.wildercord.world.sites.oathhold.WingYard.Bench.*;

class WingYardTest {
    @BeforeAll static void boot(){SharedConstants.tryDetectVersion();Bootstrap.bootStrap();}
    @Test void instructionsAndRoad(){
        for(var a:Bench.ALL){
            var t=a.at;
            assertTrue(PLAN.at(t.getX(),1,t.getZ()).is(a.button));
            assertTrue(PLAN.at(t.getX(),0,t.getZ()).is(Blocks.GOLD_BLOCK));
        }
        assertTrue(PLAN.at(FORGE,0,WAY).is(Blocks.CHISELED_TUFF_BRICKS));
        for(int i=0;i<16;i++){
            assertEquals(i,WingForge.stand(plinth(i)));
            assertNotNull(SectSilk.of(MastersRules.schoolId(i)));
            assertEquals(gift(i).source,"master_"+MastersRules.schoolId(i));
            assertTrue(PLAN.at(plinthX(i),1,FLIGHT).is(Blocks.LODESTONE));
        }
        for(int x=-192;x<=-26;x++)for(int z=30;z<=125;z++){
            if(Math.abs(z-WAY)<2 && x<=-35 || Math.abs(x-FORGE)<3 && z>80 ||
                Math.abs(x+126)<2 && z>46 || Math.abs(x+35)<3 && z<=WAY){
                for(int y=1;y<=3;y++)assertNull(PLAN.at(x,y,z),"road "+x+" "+z);
            }
        }
    }
    @Test void workshopCensus(){
        var known=new HashSet<String>();
        var words=new HashSet<String>();
        var trades=new HashSet<WingMaker.Job>();
        for(var a:LoftFolk.ALL)known.add(a.name());
        for(var a:RiverHand.ALL)known.add(a.name());
        for(var a:PostFolk.ALL)known.add(a.name());
        var all=OathholdPopulation.sampleAllPlannedCitizens();
        var paths=new HashSet<Long>();
        assertEquals(72,WingMaker.ALL.size());
        for(var f:WingMaker.ALL){
            trades.add(f.job());
            assertTrue(known.add(f.name()),f.name());
            assertTrue(words.add(f.story()));
            assertEquals(f.story(),MakerVoice.words(f,EMPTY,0,false).words().getString());
            var p=f.post();
            assertSame(f,WingMaker.at(p.lx(),1,p.lz(),p.archetype()));
            assertSame(f,WingMaker.read(f.id(),p.archetype()));
            assertEquals(1,all.stream().filter(a->a.lx()==p.lx() && a.lz()==p.lz() && a.ly()==1).count(),f.name());
            int n=Math.abs(f.dx())+Math.abs(f.dz());
            for(int a=0;a<=n;a++){
                var q=new BlockPos(p.lx()+f.dx()*a/n,1,p.lz()+f.dz()*a/n);
                assertTrue(paths.add(q.asLong()),f.name());
                for(int y=1;y<4;y++)assertNull(PLAN.at(q.getX(),y,q.getZ()),f.name());
            }
            var last=f.step(-1);
            int moving=0,working=0;
            for(int t=0;t<f.period();t++){
                var s=f.step(t);
                double v=Math.hypot(s.dx()-last.dx(),s.dz()-last.dz());
                assertTrue(v<.147,f.name()+" "+v);
                assertTrue(Math.hypot(s.dx(),s.dz())<p.tether()-1);
                if(v>.02)moving++;
                if(s.work()>.9)working++;
                last=s;
            }
            assertTrue(moving>84 && working>70,f.name()+" "+moving+" "+working);
        }
        assertEquals(804,paths.size());
        assertEquals(WingMaker.Job.values().length,trades.size());
    }
    private final BlockPos city=new BlockPos(77,-5,1011);
    private TwinBook pair(){
        return EMPTY.work(SONG,city,0).work(HEAT,city,9).work(HAMMER,city,34)
            .work(HAMMER,city,95).work(BATH,city,114);
    }
    @Test void waitForTheOtherWing(){
        var a=EMPTY;
        assertSame(a,a.work(BATH,city,1));
        a=a.work(SONG,city,1);
        assertSame(a,a.work(HEAT,city.south(),20));
        a=a.work(HEAT,city,20);
        assertSame(a,a.work(HAMMER,city,27));
        for(long t=-62;t<125;t++){
            var b=a.work(HAMMER,city,t);
            if(WingForge.low(t)){
                assertEquals(3,b.step());
                for(long u=t;WingForge.beat(u)==WingForge.beat(t);u++)assertSame(b,b.work(HAMMER,city,u));
                assertEquals(4,b.work(HAMMER,city,t+62).step());
            }else assertSame(a,b);
        }
        assertTrue(pair().made());
        assertNull(pair().next());
        var done=pair();
        for(var b:Bench.ALL)assertSame(done,done.work(b,city,203));
    }
    @Test void onlyOneReplyPerMorning(){
        var a=pair();
        var scenes=new HashSet<String>();var voices=new HashSet<String>();
        for(int school=0;school<16;school++)for(var who:SectCast.ROLL){
            var f=new Friend(school,who.ordinal(),33,UUID.randomUUID(),BlockPos.ZERO,school%4,1,0,0);
            var q=f.reply(1,1);
            assertSame(f,f.reply(0,1));
            assertSame(f,f.reply(1,0));
            assertSame(q,q.reply(1,2));
            assertEquals(2,q.reply(2,2).letters());
            assertEquals(1,q.answer());
            assertEquals(0,f.answer());
            assertNotEquals(FeatherPost.later(q),FeatherPost.later(f.reply(1,2)));
            assertTrue(FeatherPost.later(f.reply(1,2)).contains(who.friend().nameIn(33)));
            voices.add(NotesOfHome.welcome(who));
            for(int n=0;n<14;n++){
                var event=NotesOfHome.read(f,n);
                assertNotEquals(event.first(),event.second());
                scenes.add(event.trouble());
            }
            a=a.perch(f);
            assertSame(f,a.friend(school));
            assertEquals(school+1,a.friends().size());
        }
        assertEquals(21,voices.size());
        assertEquals(49,scenes.size());
        a=a.away(3);
        JsonElement json=TwinBook.CODEC.encodeStart(JsonOps.INSTANCE,a).getOrThrow();
        assertEquals(a,TwinBook.CODEC.parse(JsonOps.INSTANCE,json).getOrThrow());
        var memory=new Friendship.Memory("home");
        memory=memory.share(Friendship.Part.WING,12,5,0);
        assertSame(memory,memory.share(Friendship.Part.WING,12,6,0));
        var day=memory.share(Friendship.Part.HOMELETTER,7,6,0);
        assertSame(day,day.share(Friendship.Part.HOMELETTER,7,6,0));
        assertEquals(26,day.share(Friendship.Part.HOMELETTER,7,7,0).affinity());
    }
}
