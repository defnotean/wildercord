package dev.wildercord.world.sites;

import dev.wildercord.aura.world.*;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.masters.SchoolCourtPiece;
import dev.wildercord.world.sites.oathhold.*;
import java.util.HashMap;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.TwinWindows.*;
import static dev.wildercord.world.sites.MakingWingsTest.use;
import static java.lang.Math.*;

/** Follow both streets and take the ordinary trip out and back. The
 * fixture supplies a real school and a prior acquaintance. The crane
 * must find its own landing on both sides, including across a save. */
public final class TwoWindowsTest extends CrewWalkTest {
    private UUID pupil;
    private BlockPos gate;
    private String student;
    private final HashMap<Integer,UUID> people=new HashMap<>();
    private static final BlockPos CITY=new BlockPos(0,169,0);

    @Override protected int delay(boolean first){return first?75:15;}
    @Override protected int distance(){return 9;}
    @Override protected int fieldOfView(){return 62;}

    private void roster(){
        var crowd=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(-50,1,-278),pos(50,10,-258)),
            a->a.artisan()!=null);
        check(crowd.size()==16,"CRANE expected sixteen, found "+crowd.size());
        for(var a:crowd){
            var f=a.artisan();
            var k=f.post();
            check(a.getName().getString().contains(f.name()),"wrong person "+f.name());
            check(a.workplace().equals(CITY.offset(k.lx(),k.ly(),k.lz())),"home "+f);
            var who=people.putIfAbsent(f.id(),a.getUUID());
            check(who==null || who.equals(a.getUUID()),"cast changed "+f);
        }
        check(people.size()==16,"missing actor");
    }
    private OathholdCitizen actor(int n){return (OathholdCitizen)level.getEntity(people.get(n));}
    private void watch(){
        long start=world.getServer().computeOnServer(s->level.getGameTime());
        double[] moved=new double[17];
        Vec3[] last=new Vec3[17];
        int[] working=new int[17];
        world.getServer().waitFor(s->{
            for(int i=1;i<=16;i++){
                var a=actor(i);
                var at=a.position();
                if(a.lighting())working[i]++;
                if(last[i]!=null)moved[i]+=last[i].distanceTo(at);
                last[i]=at;
            }
            return level.getGameTime()-start>LanternFamily.LOOP;
        },737);
        System.out.println("CRANE walking "+java.util.Arrays.toString(moved)+" active "+java.util.Arrays.toString(working));
        for(int i=1;i<=16;i++)check(moved[i]>3.32 && working[i]>182,"blocked "+LanternFamily.get(i).name());
    }
    private void streetFilm(){
        time(2460);
        view("avenue",.174,3.07,-251.242,0,6.03,-268);
        loaded(41,1,-268);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,180);
        server(this::roster);
        watch();
        view("paper",-35.23,3.858,-268.16,-41,4.473,-268);
        view("faces",-46.387,3.625,-265.926,-40.6,3.52,-268.572);
        view("bay",25.44,4.267,-264.4,41,6.137,-267.21);
        view("framed",40.5,3.602,-250.3,41,6.32,-268);
        view("eaves",-34.7,19.65,-252.67,-41.03,7.8,-267);
        view("sky",0,6.183,-249.771,16.45,13.819,-261);
        // Begin before the downstroke that brings the blue crane over
        // Abbey Road. Follow the long axis of the bird into the turn.
        world.getServer().waitFor(s->level.getGameTime()%302<2,375);
        roll("redcrown",198,(i,t)->{
            double a=t*2*PI/302+1.134,u=i/197.;
            double x=22+19*cos(a),z=-268+14.33*sin(a);
            double h=13.78+.173*x+2.283*exp(-pow((x-10)/4.83,2))-6.663*exp(-pow((x-2.066)/4.1,2));
            angle(t,x-10.5*cos(a)-3.43,h-3.08-.74*cos(u*2*PI),z-10.5*sin(a)+4.11,
                x-.262*sin(a),h-.644,z+.356*cos(a));
        });
    }
    private void ready(boolean east){
        var pad=CITY.offset(east?LIGHT:FOLD);
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().setSelectedSlot(8);
            check(p.getMainHandItem().isEmpty(),"empty hand");
            var at=Vec3.atBottomCenterOf(pad.above());
            p.teleportTo(level,at.x,at.y+.019,at.z,Set.of(),east?90:-90,25,false);
            p.setDeltaMovement(Vec3.ZERO);
            p.resetFallDistance();
        });
        client.waitTicks(6);
        world.getServer().waitFor(s->user().onGround(),118);
    }
    private void touch(boolean east,boolean crouch){
        var p=user();
        p.setShiftKeyDown(crouch);
        try{
            check(use(p,CITY.offset(east?LIGHT:FOLD),Direction.UP).consumesAction(),"inlay in the floor "+east);
        }finally{p.setShiftKeyDown(false);}
    }
    private void sisters(){
        ready(false);
        server(()->{touch(false,true);check(score(user())==0,"no lamp yet");});
        meet("Willa Aster","willa",a->a.artisan()==LanternFamily.get(1));
        pick(0);picture("half");leave();
        server(()->check(score(user())==WILLA,"first window"));
        view("wick",36.633,3.784,-268.77,41,3.53,-268.28);
        meet("Bryn Aster","bryn",a->a.artisan()==LanternFamily.get(9));
        pick(0);picture("other_half");leave();
        server(()->check(score(user())==3,"second window"));
        ready(true);
        server(()->{touch(true,false);check(score(user())==3,"need paper");});
        ready(false);
        server(()->{touch(false,true);check(score(user())==(3|PAPER|BLUE),"fold a memory");});
        time(15420);
        ready(true);
        server(()->{
            touch(true,false);
            long now=level.getGameTime();
            check(lit(score(user())) && lifted(user())==now,"lights");
            touch(true,false);
            check(user().totalExperience==125 && lifted(user())==now,"single lighting");
            user().setGameMode(GameType.SPECTATOR);
        });
        client.waitFor(mc->lit(score(mc.player)) && lifted(mc.player)>0,50);
        roll("windows",186,(i,t)->{
            double u=i/185.,v=.5-.5*cos(PI*u);
            // Remain over the lane until well clear of the opposite gable.
            angle(t,46.483+3.214*v+7.548*pow(v,6),3.644+21.115*v,-267.476-.83*v,
                40.33-13.654*pow(v,2),4.46+20.82*v+3.144*sin(PI*v),-268);
        });
        view("gold",35.944,3.577,-268.488,41.12,4.21,-268.1);
        view("lamp",-37.248,3.759,-269.14,-41,3.568,-267.77);
        server(this::roster);
    }

    private void enrol(){
        time(2513);
        var upper=new SchoolCourtPiece(new BlockPos(1600,184,56),Direction.EAST,"ember",-15);
        var campus=SchoolCourtPiece.campus(upper,-6);
        gate=campus.localPosition(0,1,0);
        server(()->{
            user().teleportTo(level,gate.getX()+.5,gate.getY()+22,gate.getZ()+.5,Set.of(),0,46,false);
            terrain(campus.getBoundingBox(),gate.getY()-7,Blocks.GRASS_BLOCK);
            place(campus);
        });
        client.waitFor(mc->mc.level.hasChunkAt(gate) && mc.level.getBlockState(gate.below()).isSolid(),420);
        client.waitTicks(72);
        server(()->{
            var group=level.getEntitiesOfClass(SectMember.class,new AABB(gate).inflate(77,23,77),
                a->a.address()==gate.asLong() && a.isAlive() && a.duty()==SectDuty.DRILL &&
                   a.matchStart()==0 && a.seat()<12 && !a.inCircle());
            check(!group.isEmpty(),"the morning class");
            var a=group.stream().min(java.util.Comparator.comparingInt(SectMember::seat)).orElseThrow();
            var p=user();
            CourtMap.visit(p,a);
            check(selected(p)==null,"stranger");
            // Only the prior acquaintance is supplied. Get the real
            // address from the school, including the person's UUID.
            Friendship.write(p,Friendship.of(p,a).share(Friendship.Part.STORY,8,Friendship.day(a),0));
            CourtMap.visit(p,a);
            pupil=a.getUUID();
            student=selected(p).name();
            check(selected(p).here(a) && selected(p).gate().equals(gate),"address "+student);
            System.out.println("CRANE destination "+student+" at "+gate+" above "+level.getBlockState(gate.below()));
        });
    }
    private void command(String text){
        var p=user();
        level.getServer().getCommands().performPrefixedCommand(p.createCommandSourceStack(),"adventurer "+text);
    }
    private void embark(){
        time(2513);
        ready(false);
        server(()->{
            touch(false,true);
            check(!blue(score(user())) && lit(score(user())),"change paper");
            touch(false,true);touch(false,false);
            check(blue(score(user())) && selected(user()).who().equals(pupil),"the right name");
            command("register map cranes");
        });
        ready(true);
        server(()->{
            var p=user();
            touch(true,true);
            check(CranePassage.flying(p),"first takeoff");
            p.teleportTo(level,p.getX(),p.getY(),p.getZ()+.943,Set.of(),90,0,false);
        });
        client.waitTicks(9);
        server(()->check(!CranePassage.flying(user()) && CranePassage.guest(user())==null,"cancelled"));
        ready(true);
        server(()->{
            touch(true,true);
            check(CranePassage.flying(user()),"second takeoff");
        });
        client.waitFor(mc->CranePassage.start(mc.player)>0,56);
        client.waitTicks(68);
        picture("takeoff");
        world.getServer().waitFor(s->!CranePassage.flying(user()),763);
        server(()->{
            var p=user();var seat=CranePassage.guest(p);
            check(seat!=null && seat.who().equals(pupil) && gate.closerToCenterThan(p.position(),2.5),
                "arrival "+p.position()+" ticket "+seat+" time "+level.getGameTime());
            command("cranes stay");
            check(CranePassage.guest(p)!=null,"return requires confirmation");
        });
        world.getServer().waitFor(s->level.getEntity(pupil) instanceof SectMember m &&
            LanternRegister.guide(user())!=null && LanternRegister.guide(user()).at().closerToCenterThan(m.position(),2.5),430);
        client.waitFor(mc->mc.level.getEntity(pupil)!=null && CranePassage.guest(mc.player)!=null,210);
        client.waitTicks(46);
        picture("at_school");
    }
    private SectMember onRoll(UUID id){return (SectMember)level.getEntity(id);}
    private boolean space(Vec3 v,SectMember actor){
        var area=actor.getBoundingBox().move(v.subtract(actor.position()));
        return level.noCollision(actor,area) && !level.noCollision(actor,area.move(0,-.123,0)) &&
            !level.containsAnyLiquid(area);
    }
    private void handover(){
        var a=onRoll(pupil);
        var p=user();
        check(a!=null && invited(p,a) && a.lantern()==0 && p.getMainHandItem().isEmpty(),"addressed to "+student);
        var group=level.getEntitiesOfClass(SectMember.class,new AABB(gate).inflate(65,19,65),
            b->b!=a && b.school()==a.school() && b.resident());
        check(!group.isEmpty() && group.stream().noneMatch(b->invited(p,b)),"only the addressee");
        // Find a clear spot on the real mosaic to see their hands.
        for(int i=0;i<7;i++)for(int j=-1;j<=1;j++)for(var side:Direction.Plane.HORIZONTAL){
            var v=Vec3.atBottomCenterOf(gate).add(i,0,3*j);
            var near=v.add(3.526*side.getStepX(),0,3.526*side.getStepZ());
            if(!space(v,a) || !space(near,a))continue;
            var box=new AABB(v,near).inflate(1,.01,1);
            if(!level.noCollision(null,new AABB(box.minX,v.y+.07,box.minZ,box.maxX,v.y+5,box.maxZ)))continue;
            if(group.stream().anyMatch(b->b.distanceToSqr(v)<9 || b.distanceToSqr(near)<4))continue;
            float yaw=side.getOpposite().toYRot();
            p.teleportTo(level,near.x,near.y,near.z,Set.of(),yaw,6,false);
            p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
            a.snapTo(v.x,v.y,v.z,side.toYRot(),0);
            a.setDeltaMovement(Vec3.ZERO);
            check(a.hasLineOfSight(p) && p.hasLineOfSight(a),"clear sight");
            p.setShiftKeyDown(true);
            try{a.mobInteract(p,InteractionHand.MAIN_HAND);}
            finally{p.setShiftKeyDown(false);}
            check(a.lantern()<0,"accept the blue paper "+a.duty()+" beat "+a.action()+" time "+level.getGameTime());
            p.sendOverlayMessage(Component.empty());
            return;
        }
        throw new AssertionError("no open ground");
    }
    private void lightAtSchool(){
        server(this::handover);
        client.waitFor(mc->mc.level.getEntity(pupil) instanceof SectMember m && m.lantern()<0,27);
        boolean hidden=client.computeOnClient(mc->mc.gui.hud.isHidden());
        if(hidden)client.runOnClient(mc->{mc.gui.hud.getChat().clearMessages(false);mc.gui.hud.toggle();});
        client.waitTicks(4);
        try{roll("lantern",147,(j,t)->{
            var a=onRoll(pupil);
            // Keep the visitor's feet on the court. Only the pitch of
            // their gaze changes as the lantern goes up.
            user().connection.send(new net.minecraft.network.protocol.game.ClientboundSetTimePacket(t,java.util.Map.of()));
            check(user().isAlive() && user().onGround(),"feet on the ground at "+j+" "+user().position());
            if(j==36)check(a.lantern()<0 && a.speechEnd()>t && !a.words().getString().isEmpty(),"the memory");
            if(j==109)check(heard(score(user()),a.school()) && Friendship.of(user(),a).affinity()==12,"the reply");
        });}finally{if(hidden)client.runOnClient(mc->mc.gui.hud.toggle());}
        client.waitTicks(22);
        server(this::remembered);
    }
    @Override protected void exposure(String title,int frame,long tick){
        if(!title.equals("lantern"))return;
        double u=frame/146.;
        float pitch=(float)(4.24-33.41*pow(max(0,u-.487)/.513,2));
        client.runOnClient(mc->mc.player.setXRot(pitch));
        client.waitTicks(1);
    }
    private void remembered(){
        var p=user();var a=onRoll(pupil);
        check(a!=null && a.lantern()==0 && Friendship.of(p,a).affinity()==12,"kept at school");
        check(heard(score(p),a.school()) && blue(score(p)) && answers(score(p))==1,"one reply");
        check(p.totalExperience==215,"125 + 90 XP, got "+p.totalExperience);
        check(invited(p,a) && CranePassage.guest(p).gate().equals(gate),"return from school");
        var letters=LampLetters.of(p).letters();
        check(letters.size()==1 && letters.getFirst().name().equals(student) && letters.getFirst().blue()
            && letters.getFirst().letter().equals(LampLetters.wish(a.person(),true)),"a memory on the string");
        check(FolkTalk.book(p).find("two_windows/1")==1 && FolkTalk.book(p).find("two_windows/9")==1,"both stories");
    }
    @Override protected void record(){
        enrol();
        street("crane",-94,-332,94,-205,true);
        streetFilm();
        sisters();
        embark();
        lightAtSchool();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var next=save.open()){
            var host=next.getServer();
            client.waitFor(mc->mc.player!=null && CranePassage.guest(mc.player)!=null,442);
            host.runOnServer(s->level=s.overworld());
            host.waitFor(s->onRoll(pupil)!=null && user().onGround(),420);
            host.runOnServer(s->{
                remembered();
                command("cranes home");
                check(CranePassage.flying(user()),"ticket after restart");
            });
            host.waitFor(s->!CranePassage.flying(user()),760);
            host.runOnServer(s->{
                check(CranePassage.guest(user())==null && CITY.offset(LIGHT).above().closerToCenterThan(user().position(),2.5),
                    "return to High Bell "+user().position());
                check(user().totalExperience==215,"same experience on return");
                command("cranes home");
                check(!CranePassage.flying(user()),"one return");
            });
            host.waitFor(s->people.values().stream().allMatch(id->level.getEntity(id)!=null),430);
            client.waitFor(mc->mc.level.getEntity(people.get(9))!=null && LampLetters.of(mc.player).memories()==1,354);
            host.runOnServer(s->{
                roster();
                command("register clear");
                var bryn=actor(9);
                check(bryn.hasLineOfSight(user()),"back at the second window");
                bryn.mobInteract(user(),InteractionHand.MAIN_HAND);
                check(FolkTalk.listening(user(),bryn),"Bryn has the answer");
            });
            client.waitForScreen(dev.wildercord.client.ConversationScreen.class);
            client.waitTicks(6);
            pick(0);picture("folded");
            pick(0);picture("letter");
            client.getInput().pressKey(com.mojang.blaze3d.platform.InputConstants.KEY_ESCAPE);
            client.waitTicks(2);
            client.getInput().releaseKey(com.mojang.blaze3d.platform.InputConstants.KEY_ESCAPE);
            host.runOnServer(s->{
                command("cranes read");
                System.out.println("CRANE both sisters, sixteen artisans, takeoff cancelled and retried, blue memory with "+
                    student+", bond 8 to 12, one trip home after reload.");
            });
        }
    }
}
