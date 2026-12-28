package dev.wildercord.world.sites.oathhold;

import com.mojang.serialization.JsonOps;
import dev.wildercord.aura.world.Friendship;
import dev.wildercord.aura.world.SectCast;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.SharedConstants;
import static dev.wildercord.world.sites.oathhold.LentButton.*;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;
import static org.junit.jupiter.api.Assertions.*;

class OrchardWalkTest {
    @BeforeAll static void init(){
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
    private static void clear(CivicPlan p,int x,int z,int height){
        for(int y=1;y<=height;y++){
            var state=p.at(x,y,z);
            assertTrue(state==null || state.isAir(),"blocked "+x+","+y+","+z+" "+state);
        }
    }

    @Test void sixLanesByThePressAndTheLongWalkToTheCanal(){
        var yard=OrchardWalk.PLAN;
        for(int x=-196;x<=-124;x++)for(int z=5;z<=10;z++){
            assertNotNull(yard.at(x,0,z));
            clear(yard,x,z,4);
        }
        var south=RibbonSquare.PLAN;
        for(int x=-121;x<=98;x++){
            int from=x< -43?152:150;
            int end=x< -43?154:151;
            for(int z=from;z<=end;z++)clear(south,x,z,4);
        }
        for(int x=-10;x<=10;x++)for(int z=100;z<150;z++)
            for(int y=0;y<=3;y++)assertNull(south.at(x,y,z));
        for(int x=53;x<=57;x++)for(int z=132;z<159;z++)clear(south,x,z,3);
    }

    @Test void theCoatHasOnlyFiveOfItsButtons(){
        var p=RibbonSquare.PLAN;
        int gilt=0;
        for(int x=-35;x<=-27;x++)for(int y=6;y<=12;y++)
            if(p.at(x,y,143)!=null && p.at(x,y,143).is(GOLD_BLOCK))gilt++;
        assertEquals(5,gilt);
        assertEquals(DYED_TERRACOTTA.red(),p.at(-31,6,143).getBlock());
        assertTrue(OrchardWalk.PLAN.at(-180,1,13).is(CAULDRON));
        assertTrue(OrchardWalk.PLAN.at(-180,4,14).is(CHISELED_COPPER.waxed().unaffected()));
    }

    @Test void freeStandingTablesLeaveTheInnAndExistingJobsAccessible(){
        for(var p:new CivicPlan[]{OrchardWalk.PLAN,RibbonSquare.PLAN}){
            for(var member:OathholdPopulation.sampleAllPlannedCitizens())
                if(member.ly()==1)clear(p,member.lx(),member.lz(),2);
            var bounds=p.bounds();
            for(int z=bounds[1];z<=bounds[3];z++)for(int x=bounds[0];x<=bounds[2];x++)for(int y=0;y<=16;y++){
                var b=p.at(x,y,z);
                if(b!=null)assertTrue(b.getFluidState().isEmpty(),"spill at "+x+","+y+","+z);
            }
        }
    }

    @Test void everyNeighbourCanReachTheirPartnerAndStillGetThrough(){
        var posts=OathholdPopulation.sampleAllPlannedCitizens();
        var scripts=new java.util.HashSet<String>();
        assertEquals(56,ButtonFolk.ALL.size());
        for(var a:ButtonFolk.ALL){
            var f=a.post();
            assertTrue(posts.contains(f),a.name());
            assertSame(a,ButtonFolk.at(f.lx(),f.ly(),f.lz(),f.archetype()));
            assertSame(a,a.partner().partner());
            assertNotSame(a,a.partner());
            assertTrue(scripts.add(a.name()));
            assertEquals(1,posts.stream().filter(q->q.lx()==f.lx() && q.lz()==f.lz() && q.ly()==f.ly()).count(),a.name());
            var line=PressStories.get(a.id());
            for(var text:new String[]{line.opening(),line.reply()}){
                assertTrue(text.length()>36 && text.length()<173,text);
                assertTrue(scripts.add(text),text);
            }
            var p=a.west()?OrchardWalk.PLAN:RibbonSquare.PLAN;
            double extent=0;
            for(int i=-1;i<524;i++){
                var pose=a.step(i);
                var next=a.step(i+1);
                int x=f.lx()+(int)round(pose.dx()),z=f.lz()+(int)round(pose.dz());
                clear(p,x,z,2);
                var distance=hypot(pose.dx(),pose.dz());
                extent=max(distance,extent);
                assertTrue(distance<f.tether(),a.name());
                assertTrue(hypot(next.dx()-pose.dx(),next.dz()-pose.dz())<.148,a.name());
                assertTrue(pose.work()>=0 && pose.work()<=1.000001);
                if(a.dancer()>=0){
                    var back=a.catchUp(pose,0,0);
                    assertTrue(hypot(f.lx()+back.dx()-86,f.lz()+back.dz()-134)>3.54);
                }
            }
            assertTrue(extent>=2.9,a.name());
        }
    }

    @Test void pairsHaveTheirOwnSpaceEvenWhenTheDanceChangesDirection(){
        for(int t=0;t<2239;t++){
            var cast=ButtonFolk.ALL;
            var steps=new LoftFolk.Step[cast.size()];
            for(int i=0;i<cast.size();i++){
                var a=cast.get(i);
                var p=steps[i]=a.step(t);
                for(int j=0;j<i;j++){
                    var b=cast.get(j);
                    var q=steps[j];
                    if(abs(a.post().lz()+p.dz()-b.post().lz()-q.dz())>.69)continue;
                    if(abs(a.post().lx()+p.dx()-b.post().lx()-q.dx())<=.69)
                        fail(a.name()+" met "+b.name()+" too closely at "+t);
                }
            }
        }
    }

    @Test void bothSidesMustHearTheNewsAndOnlyTheFirstNinePairsLendBuckets(){
        var b=Book.EMPTY;
        assertFalse(b.met(0));
        assertFalse(b.met(57));
        for(int pair=0;pair<28;pair++){
            var left=ButtonFolk.get(2*pair+1);
            var right=left.partner();
            assertSame(b,b.answer(left));
            b=b.meet(left);
            assertSame(b,b.meet(left));
            assertSame(b,b.answer(left));
            b=b.meet(right).answer(right);
            assertSame(b,b.answer(right));
            assertEquals(pair,b.pairs());
            b=b.answer(left);
            assertEquals(pair+1,b.pairs());
            assertEquals(min(pair+1,9),b.lenders());
            assertEquals(pair>=2,b.full());
            assertEquals(pair>=10,b.ready());
        }
        var winner=b.settle(ButtonFolk.get(ButtonFolk.HOST),COAT_GIFT);
        assertEquals(COAT_GIFT,winner.gift());
        var json=Book.CODEC.encodeStart(JsonOps.INSTANCE,winner).getOrThrow();
        assertEquals(winner,Book.CODEC.parse(JsonOps.INSTANCE,json).getOrThrow());
        assertEquals(56,Long.bitCount(winner.heard()));
        assertEquals(winner.heard(),winner.answered());
        assertSame(winner,winner.settle(ButtonFolk.get(ButtonFolk.HOST),HAT_GIFT));
    }

    @Test void onlyEddaCanOfferTheFirstButtonAndOnlyItsNewTailorCanChangeIt(){
        var coat=ButtonFolk.get(ButtonFolk.COAT);
        var hat=ButtonFolk.get(ButtonFolk.HAT);
        var host=ButtonFolk.get(ButtonFolk.HOST);
        var a=Book.EMPTY.catchCount(4).meet(host).meet(coat).meet(hat);
        assertFalse(a.ready());
        assertSame(a,a.catchCount(APPLES+1));
        a=a.catchCount(6);
        assertFalse(a.ready());
        assertSame(a,a.settle(host,HAT_GIFT));
        var b=a.meet(ButtonFolk.get(ButtonFolk.PRESS));
        assertTrue(b.ready());
        for(var p:ButtonFolk.ALL)if(p!=host)assertSame(b,b.settle(p,COAT_GIFT));
        assertSame(b,b.settle(host,3));
        assertSame(b,b.settle(host,0));
        var chosen=b.settle(host,HAT_GIFT);
        assertEquals(HAT_GIFT,chosen.gift());
        assertSame(chosen,chosen.catchCount(2));
        assertSame(chosen,chosen.settle(hat,COAT_GIFT));
        assertEquals(chosen,chosen.settle(coat,COAT_GIFT).settle(hat,HAT_GIFT));
        assertEquals(6,chosen.settle(coat,COAT_GIFT).best());
    }

    @Test void allPressConversationsFitAndLeadToAnotherValidPage(){
        var b=Book.EMPTY;
        for(var a:ButtonFolk.ALL)b=b.meet(a);
        var everyone=b;
        for(var a:ButtonFolk.ALL)b=b.answer(a);
        for(var a:ButtonFolk.ALL){
            for(var state:new Book[]{Book.EMPTY, everyone,b,b.settle(ButtonFolk.get(35),1),b.settle(ButtonFolk.get(35),2)}){
                for(int i=0;i<=12;i++){
                    var p=ButtonVoice.words(a,state,i%2==0?0:-1,i);
                    String phrase=p.words().getString();
                    assertTrue(phrase.length()<=195 && phrase.length()>9,phrase);
                    assertTrue(!p.menu().isEmpty() && p.menu().size()<=(a.dancer()>=0?4:3));
                    for(var option:p.menu()){
                        var text=option.text().getString();
                        assertTrue(text.length()<=34 && option.next()>=0 && option.next()<=(a.dancer()>=0?13:12),text);
                    }
                }
            }
        }
    }

    @Test void sevenFallingApplesReachAllThreeLanesAndStandingStillNeverWins(){
        var plans=new java.util.HashSet<String>();
        var pos=new BlockPos(-180,169,8);
        assertTrue(OrchardWalk.PLAN.at(X,0,Z).is(CHISELED_COPPER.waxed().weathered()));
        assertNull(OrchardWalk.PLAN.at(X,2,Z+5));
        for(int seed=0;seed<6;seed++){
            var a=new Toss(pos,812,seed,0);
            String lanes="";
            for(int i=0;i<APPLES;i++){
                lanes+=a.lane(i)+",";
                long t=a.start()+SPAN*i+FLIGHT;
                var at=a.basket(i);
                assertEquals(new Vec3(-179.5+a.lane(i),170,8.5),at);
                assertSame(a,a.catchAt(t-4,at));
                assertSame(a,a.catchAt(t+5,at));
                assertSame(a,a.catchAt(t,at.add(0,.31,0)));
                assertSame(a,a.catchAt(t,at.add(0,0,1.9)));
                assertSame(a,a.catchAt(t,at.add(1.28,0,0)));
                var b=a.catchAt(t-3,at);
                assertEquals(b,a.catchAt(t+4,at));
                assertSame(b,b.catchAt(t,at));
                assertEquals(i+1,b.score());
                a=b;
            }
            assertTrue(plans.add(lanes));
            assertEquals(0,a.lane(6));
            for(int lane:new int[]{-3,0,3}){
                var fixed=new Toss(pos,812,seed,0);
                for(var t=800;t<=1250;t++)fixed=fixed.catchAt(t,new Vec3(-179.5+lane,170,8.5));
                assertEquals(lane==0?3:2,fixed.score());
            }
        }
    }

    @Test void aFriendGetsTheFirstCatchOncePerDayAndOnlyAimedGuestsHavePriority(){
        var at=Vec3.ZERO;
        var dir=new Vec3(0,0,1);
        assertTrue(Double.isInfinite(FruitFly.aim(at,dir,dir.reverse(),.6)));
        assertTrue(Double.isInfinite(FruitFly.aim(at,dir,new Vec3(2,0,5),.6)));
        assertTrue(FruitFly.aim(at,dir,new Vec3(0,0,6),.6)<FruitFly.aim(at,dir,new Vec3(.59,0,6),.6));
        assertEquals(9,FruitFly.range(COAT_GIFT));
        assertEquals(6,FruitFly.amount(COAT_GIFT));
        assertEquals(18,FruitFly.range(HAT_GIFT));
        assertEquals(4,FruitFly.amount(HAT_GIFT));
        var travel=new FruitFly.Flight(8,23,22,HAT_GIFT);
        var to=new Vec3(0,2,15);
        assertEquals(at,travel.at(at,to,22));
        assertEquals(to,travel.at(at,to,47));
        assertTrue(travel.at(at,to,34).y()>3);
        var lines=new java.util.HashSet<String>();
        for(var pupil:SectCast.values()){
            String first=FruitFly.answer(pupil,true);
            assertTrue(lines.add(first));
            assertNotEquals(first,FruitFly.answer(pupil,false));
            var b=new Friendship.Memory(pupil.name()).share(Friendship.Part.CATCH,2,9,0);
            assertEquals(2,b.affinity());
            assertSame(b,b.share(Friendship.Part.CATCH,2,9,0));
            assertFalse(b.available(Friendship.Part.CATCH,8));
            assertTrue(b.available(Friendship.Part.MEAL,9));
            assertEquals(4,b.share(Friendship.Part.CATCH,2,10,0).affinity());
        }
        assertEquals(21,lines.size());
    }
}
