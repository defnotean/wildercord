package dev.wildercord.aura.world;

import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import static dev.wildercord.aura.world.ExchangeRead.*;
import static dev.wildercord.aura.world.FencingPass.*;
import static org.junit.jupiter.api.Assertions.*;

class LiftBindTest {
    private static final Student STRONG=new Student(91,92,65,79,40,60,12,14,0,false,0);
    private static final Student NEW=new Student(24,54,40,39,53,46,10,1,0,false,8);

    private static int code(int school,int pair,int card,boolean wins){
        int setup=OPEN|FencingPass.deal(school,card,71,pair,61,49)|card<<23;
        return new Decision(Turn.RISE,wins,(card&1)==0).apply(setup);
    }

    private static LiftBind.Edge edge(Motion m,int school,int seat,boolean lead,
                                      int code,BlockPos mark,FencingGround floor,Vec3 shift){
        var person=SectCast.at(seat);
        var grade=DiscipleForm.of(person).grade(DiscipleLife.initial(person));
        return LiftBind.edge(m,lead,person.height,SwordMesh.practice(school,grade),floor,code,mark,shift);
    }

    @Test void theMovingContactSurvivesEveryBearingAndEitherChangeOfInitiative(){
        int ticks=0,turns=0;
        for(int school=0;school<16;school++)for(int pair:new int[]{12,14})for(int card=0;card<4;card++){
            int code=code(school,pair,card,false);
            int reversed=code^(2<<23);
            var old=new FencingPass(school,pair,code);
            var keep=new FencingPass(school,pair,code^32);
            assertEquals(old.duration(),keep.duration());
            assertTrue(old.catchAt()>0 && old.loadAt()>old.catchAt() && old.freeAt()>old.loadAt());
            assertEquals(old.freeAt(),keep.freeAt());
            for(float t=0;t<=old.loadAt();t+=.25F)assertEquals(old.sample(t),keep.sample(t));
            int first=old.leader(),second=first^1;
            var a=new BlockPos(29999770,68,-29999770);
            var b=BlockPos.containing(SectSparring.world(a,code,0,0,-24));
            for(boolean pressure:new boolean[]{false,true}){
                var bind=new LiftBind();
                var pass=old;
                var floor=card%2==0?FencingGround.FLAT:carpet();
                for(float time=pass.catchAt();time<=pass.freeAt();time+=.25F){
                    var m=pass.sample(time);
                    var right=edge(m,school,first,true,code,a,floor,Vec3.ZERO);
                    var left=edge(m,school,second,false,reversed,b,floor,Vec3.ZERO);
                    String label=school+" seats "+pair+" bearing "+card+" at "+time+" pressure "+pressure;
                    assertNotNull(right,label+" lead");
                    assertNotNull(left,label+" reply");
                    assertEquals(0,right.point().distanceTo(left.point()),.003,label);
                    if(time!=(int)time)continue;
                    assertTrue(bind.follow(pass,(int)time,right,left),label);
                    if(time==pass.loadAt()){
                        boolean lead=bind.press(pass,pressure?STRONG:NEW,pressure?NEW:STRONG);
                        assertEquals(pressure,lead,label);
                        pass=lead?keep:old;
                        turns++;
                    }
                    ticks++;
                }
                assertTrue(bind.complete(pass));
                int at=pass.freeAt();
                var counter=pass.beats().stream().filter(k->k.tick()>at && k.cue()==Cue.CROSS).findFirst().orElseThrow();
                assertEquals(pressure,pass.leader()==pass.winner());
                assertSame(GuardPose.LUNGE,pressure?counter.lead().pose():counter.reply().pose());
                assertEquals(pressure,pass.sample(counter.tick()-.25F).initiator());
            }
        }
        System.out.println("LOW BIND "+turns+" returns "+ticks+" supported contacts");
        assertEquals(256,turns);
    }

    @Test void aMovingBindTracksTheRealSoleHeightsOnOppositeSidesOfAStep(){
        for(float height:new float[]{-8,-4,-1,1,4,8}){
            float[] left=new float[100];
            float[] right=new float[100];
            for(int i=0;i<100;i++){
                left[i]=i%10<5?height:0;
                right[i]=i%10<5?0:height;
            }
            var l=new FencingGround(left);
            var r=new FencingGround(right);
            int stood=0;
            for(int school=0;school<16;school++)for(int p:new int[]{12,14})for(boolean won:new boolean[]{false,true}){
                int code=code(school,p,2,won);
                var pass=new FencingPass(school,p,code);
                var bind=new LiftBind();
                var a=new BlockPos(12,74,-19);
                var b=BlockPos.containing(SectSparring.world(a,code,0,0,-24));
                for(int t=pass.catchAt();t<=pass.freeAt();t++){
                    var m=pass.sample(t);
                    var first=edge(m,school,pass.leader(),true,code,a,l,Vec3.ZERO);
                    var other=edge(m,school,pass.leader()^1,false,code^(2<<23),b,r,Vec3.ZERO);
                    assertTrue(bind.follow(pass,t,first,other),"lost support on "+height+" at "+t);
                    if(t==pass.loadAt())
                        assertEquals(won,bind.press(pass,won?STRONG:NEW,won?NEW:STRONG));
                    if(t==pass.freeAt()){
                        assertTrue(bind.complete(pass));
                        stood++;
                    }
                }
            }
            System.out.println("LOW STEP "+height+" supported "+stood);
            assertEquals(64,stood);
        }
    }

    private static FencingGround carpet(){
        var tiles=new float[100];
        for(int i=0;i<tiles.length;i++)if(i%10==3 || i%10==6)tiles[i]=1;
        return new FencingGround(tiles);
    }

    private static LiftBind.Edge arm(float grip,float balance){
        return new LiftBind.Edge(Vec3.ZERO,grip,balance,0);
    }

    @Test void aBetterSectionOfBladeOrBetterSupportCanChangeTheSameExchange(){
        var pass=new FencingPass(3,12,code(3,12,0,true));
        for(boolean leverage:new boolean[]{false,true})for(boolean lead:new boolean[]{false,true}){
            var first=arm(.41F,.93F);
            var weak=leverage?arm(.89F,.93F):arm(.41F,.24F);
            var test=new LiftBind();
            for(int t=pass.catchAt();t<=pass.loadAt();t++)
                assertTrue(test.follow(pass,t,lead?first:weak,lead?weak:first));
            assertEquals(lead,test.press(pass,STRONG,STRONG));
            assertThrows(IllegalStateException.class,()->test.press(pass,NEW,STRONG));
            assertFalse(test.complete(pass),"credit before unloading the blades");
        }
    }

    @Test void aMissingPartnerBumpedRootOrLostFootingCannotEarnTheReply(){
        int code=code(3,12,0,false);
        var pass=new FencingPass(3,12,code);
        var m=pass.sample(pass.catchAt());
        var at=BlockPos.ZERO;
        assertNull(edge(m,3,pass.leader(),true,code,at,FencingGround.FLAT,new Vec3(.11,0,0)));
        float[] hole=new float[100];
        Arrays.fill(hole,Float.NaN);
        assertNull(edge(m,3,pass.leader(),true,code,at,new FencingGround(hole),Vec3.ZERO));
        var test=new LiftBind();
        var a=arm(.46F,.9F);
        assertFalse(test.follow(pass,pass.catchAt(),a,null));
        assertFalse(test.follow(pass,pass.catchAt(),a,new LiftBind.Edge(new Vec3(.12,0,0),.4F,.9F,0)));
        assertTrue(test.follow(pass,pass.catchAt(),a,a));
        assertFalse(test.follow(pass,pass.catchAt()+2,a,a));
        assertThrows(IllegalStateException.class,()->test.press(pass,STRONG,NEW));
        assertFalse(test.complete(pass));
        assertEquals(-1,new FencingPass(0,12,FencingPass.deal(0,1,21,12,88,74)).catchAt());
    }
}
