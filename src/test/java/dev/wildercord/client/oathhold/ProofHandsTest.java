package dev.wildercord.client.oathhold;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.world.sites.oathhold.CityDress;
import dev.wildercord.world.sites.oathhold.GuildHand;
import dev.wildercord.world.sites.oathhold.GuildSquare;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static dev.wildercord.world.sites.oathhold.ProofPulse.*;
import static org.junit.jupiter.api.Assertions.*;

final class ProofHandsTest {
    @org.junit.jupiter.api.BeforeAll static void loadCity(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
    private static LampHands at(GuildHand f,float size,int move,int style,double tick){
        int p=read(cue(1555,move,SPAN,style),1555+tick,0);
        return LampHands.at(f,1555+tick,0,size,true,0,move==CARRY?.41:0,false,p);
    }
    @Test void onlyTheWorkshopSpeakerFollowsTheVoicedPhonemes(){
        var actor=GuildHand.ALL.getFirst();
        // Use an aligned recording as a timing fixture. No workshop line
        // should be given the recording's voice through a role fallback.
        var line=dev.wildercord.folk.Speech.get("tyne/hand");
        int open=0,shut=0;
        for(int ms=0;ms<line.duration()+150;ms+=16){
            var pose=SpeakingPose.frame(line,ms,true,0,0,6);
            double tick=ms/50.;
            var talk=at(actor,1,SAY,0,tick);
            var listen=at(actor,1,LISTEN,0,tick);
            assertEquals(0,talk.joints().get("mouth").x,1e-6);
            assertEquals(0,listen.perform(pose,0).joints().get("mouth").x,1e-6);
            var jaw=talk.perform(pose,0).joints().get("mouth").x;
            assertEquals(Math.sin(.263*.5*pose.mouth().open()),jaw,1e-6);
            if(jaw>0)open++;else shut++;
        }
        assertTrue(open>5 && shut>5);
    }
    @Test void modelAndBothWristsAgreeAtAll942ExistingPosts(){
        var rigs=new HashMap<String,Map<String,Vector3f>>();
        int frames=0;
        for(var actor:GuildHand.ALL){
            var p=actor.post();
            var id=OathholdCitizenRules.identityFor(p.lx(),p.ly(),p.lz(),p.archetype());
            int outfit=CityDress.outfit(id,p.lx(),p.ly(),p.lz());
            String rig=CityDress.rig(p.archetype(),outfit,actor);
            var mesh=rigs.computeIfAbsent(rig,NaveFaceTest::pivots);
            float size=CityDress.height(p.archetype(),outfit);
            int[] moves=switch(actor.duty()){
                case 0->new int[]{SAY,LISTEN,MAKE};
                case 1->new int[]{SAY,LISTEN,DRAW,TEACH};
                case 2->new int[]{SAY,LISTEN,GIVE,TAKE};
                case 4->new int[]{SAY,LISTEN,CARRY,GIVE,TAKE};
                default->new int[]{SAY,LISTEN};
            };
            for(int move:moves)for(double tick:new double[]{1.5,23,CONTACT,66,90.5}){
                var hands=at(actor,size,move,1+actor.id()%2,tick);
                assertTrue(ProofHands.live(hands));
                assertTrue(hands.joints().get("mouth").equals(new Quaternionf(),.001F),"speech without a voice");
                for(int side:new int[]{-1,1}){
                    var wrist=NaveFaceTest.wrist(hands,side,mesh);
                    var missed=wrist.distance(hands.hand(side));
                    assertTrue(missed<.013,()->actor.name()+" "+rig+" "+side+" "+move+" "+tick+" gap="+missed);
                }
                if(handover(hands.settlement()) && tick==CONTACT){
                    var middle=hands.hand(1).lerp(hands.hand(-1),.5F);
                    var placed=ProofHands.contact(hands,middle).mul(size/16);
                    assertTrue(placed.distance(0,(float)HEIGHT,(float)-REACH)<.0001);
                }
                frames++;
            }
        }
        assertEquals(15700,frames);
    }
    @Test void theLeatherAndToolPocketFollowTheHigherThighAfterPlanting(){
        var worker=GuildHand.ALL.stream().filter(f->"city_townsfolk_striker_2".equals(CityDress.workshop(f))).findFirst().orElseThrow();
        var mesh=NaveFaceTest.pivots(CityDress.workshop(worker));
        var waist=mesh.get("hem");
        var hinge=mesh.get("swing_apron");
        var hip=mesh.get("leg_right");
        float min=5,least=2,most=0;
        for(int t=0;t<worker.period()*2;t++){
            var hands=LampHands.at(worker,t,0,.978F,true,t*.141,.237-.236*Math.cos(.043*t),false);
            var pose=dev.wildercord.aura.world.FencerFit.civic(hands.joints(),mesh.get("arm_right").x,hip.x);
            var q=pose.angles();
            var cloth=q.get("swing_apron");
            least=Math.min(least,cloth.angle());
            most=Math.max(most,cloth.angle());
            for(var side:new String[]{"left","right"}){
                var key="leg_"+side;
                for(int i=0;i<11;i++){
                    var pt=new Vector3f(0,-2.48F-.352F*i,0).rotate(q.get(key)).add(mesh.get(key));
                    if(pose.shifts().containsKey(key))pt.add(pose.shifts().get(key));
                    pt.sub(mesh.get("body")).rotate(new Quaternionf(q.get("body")).conjugate())
                        .add(mesh.get("body")).sub(waist).rotate(new Quaternionf(q.get("hem")).conjugate())
                        .add(waist).sub(hinge).rotate(new Quaternionf(cloth).conjugate());
                    float clearance=.984F*pt.z-.18F*pt.y;
                    min=Math.min(min,clearance);
                }
            }
        }
        System.out.println("LEATHER "+min+" over the thigh, turn "+least+" .. "+most);
        assertTrue(most-least>.15);
        assertTrue(min>2.12,"leather crossing trouser front "+min);
    }

    @Test void theSwitchBroomStaysOnTheShoulderSideUntilMatthiasSweepsTheFloor(){
        var porter=GuildHand.ALL.stream().filter(f->"city_sweeper_brush_2".equals(CityDress.workshop(f))).findFirst().orElseThrow();
        int side=porter.id()%3==1?-1:1,carries=0,tidies=0;
        float near=50,far=-50;
        var mesh=NaveFaceTest.pivots(CityDress.workshop(porter));
        for(int t=0;t<porter.period();t++){
            var pose=LampHands.at(porter,t,0,.935F,true,t*.37,.17,false);
            double tidy=GuildTools.tidying(porter,t,pose.work());
            var grip=pose.hand(side);
            var point=GuildTools.bristles(side,GuildTools.tick(porter,t),tidy,pose.work());
            double distance=grip.distance(point);
            assertTrue(distance>15 && distance<25.5,()->"brush slips out of hand at "+distance);
            assertTrue(grip.distance(NaveFaceTest.wrist(pose,side,mesh))<.013);
            assertTrue(point.y>=.30 && point.y<1.21);
            if(tidy==0){
                assertTrue(point.x*side>grip.x*side && grip.y>21);
                carries++;
            }else{
                near=Math.min(near,point.x*side);
                far=Math.max(far,point.x*side);
                tidies++;
            }
        }
        assertTrue(far-near>10 && tidies>100 && carries>300);
    }
    @Test void theBadgeAppearsOnContactAndStaysPinnedDuringSpeech(){
        for(int pattern:new int[]{1,2}){
            long preview=cue(110,DRAW,SPAN,pattern);
            int planning=read(preview,154,0);
            assertEquals(pattern,design(planning));assertEquals(0,badge(planning));
            int signed=read(preview,155,pattern);
            assertEquals(pattern,badge(signed));assertEquals(pattern,design(signed));
            for(int motion:new int[]{SAY,LISTEN,TEACH,TAKE,GIVE,CARRY}){
                int printed=read(cue(231,motion,SPAN,pattern),273,pattern+2);
                assertEquals(pattern+2,badge(printed));assertEquals(pattern,design(printed));
            }
        }
    }
    @Test void oneFoldPassesBetweenTheTwoActualActors(){
        long start=(1L<<40)-21;
        for(int quarter=0;quarter<SPAN*4;quarter++){
            double now=start+quarter/4.;
            int send=read(cue(start,GIVE,SPAN,1),now,0);
            int take=read(cue(start,TAKE,SPAN,1),now,0);
            assertNotEquals(paper(send),paper(take));
            assertEquals(quarter<CONTACT*4,paper(send));
            assertEquals(reach(send),reach(take));
            assertEquals(quarter/4.,age(send));
            if(quarter==CONTACT*4)assertEquals(1,reach(send));
        }
        assertEquals(3,design(read(-1,start,3)));
        assertEquals(0,move(read(cue(start,DRAW,SPAN,1),start+SPAN,4)));
    }
    @Test void everyWorkshopHasTwoVisiblyDifferentMovingSamples(){
        var ink=new NaveFaceTest.Count();
        var paint=new FairPaint(new PoseStack().last(),ink,true);
        var origin=paint.pos(2,3,4);
        var models=new HashSet<Long>();
        for(var trade:GuildSquare.Trade.values())for(boolean second:new boolean[]{false,true}){
            var motion=new HashSet<Long>();
            for(double at:new double[]{13,25,35,45,54,71}){
                ink.vertices=0;ink.point=0;ink.pigment=0;
                ProofModel.draw(paint,trade,second,at,1);
                assertEquals(origin,paint.pos(2,3,4));
                assertTrue(ink.vertices>=72 && ink.vertices<2450,trade+" "+ink.vertices);
                motion.add(ink.point*17+ink.pigment);
            }
            assertTrue(motion.size()>1,trade+" "+second);
            assertTrue(models.add(motion.stream().mapToLong(Long::longValue).sum()),trade+" "+second);
        }
        assertEquals(64,models.size());
    }
    @Test void theGuestSeesTheClockOrHammerOnTheBackOfTheFold(){
        var inks=new java.util.HashSet<Long>();
        for(int yard:new int[]{5,10})for(int style:new int[]{1,2}){
            var ink=new NaveFaceTest.Count();
            var paint=new FairPaint(new PoseStack().last(),ink,true);
            var origin=paint.pos(2,3,4);
            var courier=GuildHand.assigned(dev.wildercord.world.sites.oathhold.GuildSquare.get(yard),4);
            var h=at(courier,1,OFFER,style,CONTACT);
            h.draw(paint,2,15728880);
            assertEquals(origin,paint.pos(2,3,4));
            assertTrue(ink.vertices>=240 && ink.vertices<26000);
            assertTrue(inks.add(ink.point*17L+ink.pigment));
        }
    }
    @Test void clocksAndKnockersStayInTheHandsDuringAnExchange(){
        var ink=new NaveFaceTest.Count();
        var paint=new FairPaint(new PoseStack().last(),ink,true);
        var origin=paint.pos(2,3,4);
        var tools=new HashSet<Long>();
        for(int address:new int[]{5,10}){
            var f=GuildHand.assigned(GuildSquare.get(address),1);
            var p=f.post();
            var id=OathholdCitizenRules.identityFor(p.lx(),p.ly(),p.lz(),p.archetype());
            int style=CityDress.outfit(id,p.lx(),p.ly(),p.lz());
            var mesh=NaveFaceTest.pivots(CityDress.rig(p.archetype(),style,f));
            float size=CityDress.height(p.archetype(),style);
            var samples=new HashSet<Long>();
            for(int tick=0;tick<83;tick+=3){
                var h=LampHands.at(f,1555.+tick,0,size,true,0,0,false,0);
                var hi=h.hand(1);
                var lo=h.hand(-1);
                for(int side:new int[]{-1,1})assertTrue(
                    NaveFaceTest.wrist(h,side,mesh).distance(h.hand(side))<.013,f.name()+" "+tick);
                ink.vertices=0;ink.point=0;ink.pigment=0;
                paint.push(0,0,0).scale(size/16.);
                GuildTools.draw(paint,f,hi,lo,new Vector3f(hi).lerp(lo,.5F),h.t(),1,2,h.work(),h.lift());
                paint.pop();
                assertEquals(origin,paint.pos(2,3,4));
                assertTrue(ink.vertices>=140 && ink.vertices<4000,f.name()+" "+ink.vertices);
                samples.add(ink.point);
                if(tick==0)assertTrue(tools.add(ink.pigment));
            }
            assertTrue(samples.size()>25);
        }
    }
    @Test void scaledClockAndHammerMarksRemainOnTheFold(){
        class Extents extends NaveFaceTest.Count{
            float x,y,z;
            @Override public com.mojang.blaze3d.vertex.VertexConsumer addVertex(float a,float b,float c){
                x=Math.max(x,Math.abs(a));y=Math.max(y,Math.abs(b));z=Math.max(z,Math.abs(c));
                return super.addVertex(a,b,c);
            }
        }
        for(double unit:new double[]{.044,.065,.082}){
            for(int yard:new int[]{5,10}){
                var ink=new Extents();
                var paint=new FairPaint(new PoseStack().last(),ink,true);
                var f=GuildHand.assigned(GuildSquare.get(yard),4);
                paint.push(0,0,0).scale(unit);
                ProofHands.printFace(paint,f,read(cue(110,OFFER,SPAN,1),130,1),2);
                paint.pop();
                assertTrue(ink.vertices>125 && ink.x<3*unit && ink.y<.5*unit && ink.z<1.49*unit,
                    yard+" "+unit+" "+ink.x+" "+ink.y+" "+ink.z);
            }
        }
    }
    @Test void paintingToolsTabsAndEyesBalancesTheRenderStack(){
        var ink=new NaveFaceTest.Count();
        var paint=new FairPaint(new PoseStack().last(),ink,true);
        var origin=paint.pos(2,3,4);
        for(var f:GuildHand.ALL)if(f.trim()==0){
            int action=switch(f.duty()){
                case 0->MAKE;case 1->DRAW;case 2->TAKE;case 4->GIVE;default->LISTEN;
            };
            var h=at(f,1,action,1,CONTACT);
            ink.vertices=0;
            NaveHands.perform(paint,h.wearing(ProofHands.face(h,318)),318,2);
            h.draw(paint,2,15728880);
            assertEquals(origin,paint.pos(2,3,4));
            assertTrue(ink.vertices>=240 && ink.vertices<26000,f.name()+" "+ink.vertices);
        }
    }
}
