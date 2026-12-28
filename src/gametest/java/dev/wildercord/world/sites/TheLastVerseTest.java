package dev.wildercord.world.sites;

import dev.wildercord.aura.world.*;
import dev.wildercord.lore.*;
import dev.wildercord.world.sites.masters.SchoolCourtPiece;
import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** All eight plays. Follow one company from a distance, then
 * bring a letter to an actual reader. Supply the field victory
 * token and submit the reader's own second choice on the server.
 * Use the public dialogue for the loan and both attempts at pay. */
public final class TheLastVerseTest extends CrewWalkTest {
    private static final int FIRST=24,LAST=31;
    private static final BlockPos CITY=new BlockPos(0,169,0);
    private static final PennyPlayer STAR=PennyPlayer.get(4*LAST+1);
    private final UUID[] actors=new UUID[4];
    private int xp;

    @Override protected int delay(boolean first){return first?70:11;}
    @Override protected int distance(){return 8;}
    @Override protected int fieldOfView(){return 65;}
    private OathholdCitizen body(int j){return (OathholdCitizen)level.getEntity(actors[j]);}

    private void line(int number){
        server(()->{
            var house=ShowStreet.ALL.get(number);
            var center=CITY.offset(house.x(0,0),1,house.z(0,0));
            var group=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(center).inflate(26,6,26),
                f->f.puppets()!=null && f.puppets().street()==house);
            check(group.size()==4,house.house()+" players "+group.size());
            for(var a:group){
                var f=a.puppets();var p=f.post();
                check(a.workplace().equals(CITY.offset(p.lx(),p.ly(),p.lz())),f.name());
                check(a.getName().getString().contains(f.name()),"bill "+f);
                actors[f.role().ordinal()]=a.getUUID();
            }
        });
        client.waitFor(mc->mc.level.getEntity(actors[0])!=null && mc.level.getEntity(actors[2])!=null,300);
    }
    private void take(String title,int seat,boolean near){
        var at=world.getServer().computeOnServer(s->body(seat).position().subtract(pos(0,0,0)));
        double z=at.z+(seat==0?-1.976:0);
        int dir=seat==0 || seat==3?-1:1;
        // The paper dancer crosses the west edge. Stay inside that lane.
        double eye=near?2.932:3.023;
        view(title,at.x+dir*eye,near?3.198:2.681,z+(near?.489:1.717),
            at.x,seat==0?3.014:2.377,z);
    }

    private void watch(){
        double[] paths=new double[4];
        Vec3[] last=new Vec3[4];
        int[] working=new int[4];
        var host=world.getServer();
        long start=host.computeOnServer(s->level.getGameTime());
        host.waitFor(s->{
            for(int i=0;i<4;i++){
                var a=body(i);
                check(a!=null && a.isAlive(),"lost actor "+i);
                if(last[i]!=null)paths[i]+=last[i].distanceTo(a.position());
                last[i]=a.position();
                if(a.lighting())working[i]++;
            }
            return level.getGameTime()-start>=PennyPlayer.PERIOD;
        },1172);
        System.out.println("PENNY Kestrel walking "+java.util.Arrays.toString(paths)+" active "+java.util.Arrays.toString(working));
        for(int i=0;i<4;i++)check(paths[i]>(i==3?9:41) && working[i]>428,"blocked "+i);
    }

    private void parade(){
        street("verse",228,-274,334,274,true);
        time(2508);
        for(int i=FIRST;i<=LAST;i++){
            int z=-ShowStreet.ALL.get(i).block();
            view("street"+i,285,2.622,z+18,285,3.78,z-7);
            loaded(285,0,z);
            line(i);
            take("play"+ShowStreet.ALL.get(i).play(),0,true);
            take("actor"+i,1+i%3,false);
        }
        check(STAR.play()==3,"the cup");
        view("eastbank",283,2.62,-221,283,3.02,-201);
        watch();
        time(17380);
        view("late",285,2.721,-202,285,4.27,-235);
        take("night",0,false);
        time(1940);
        // Move at cart speed. The boom eases from street level to
        // the turntable and back as the antlers come into view.
        world.getServer().waitFor(s->STAR.moment(level.getGameTime())<3,1022);
        roll("kestrel",276,(j,t)->{
            var spot=body(0).position().subtract(pos(0,0,0));
            double z=spot.z-1.983,u=j/275.,v=pow(sin(u*PI),3.4);
            double x=spot.x-2.446-1.68*(1-v);
            double w=z+8.242*cos(PI*u)-.528;
            angle(t,x,2.477+.774*v+.383*u,w,spot.x-.692*(1-v),2.874+.352*v,z+.532*(1-v));
        });
    }

    private void talk(String tag){
        meet(STAR.name(),tag,a->a.puppets()==STAR);
        pick(3);
        picture(tag+"_reply");
        leave();
    }
    private void command(String text){
        var p=user();
        level.getServer().getCommands().performPrefixedCommand(p.createCommandSourceStack(),"adventurer theatre "+text);
    }

    private void lesson(){
        server(()->{
            check(LastVerse.player(user())==3,"loan");
            command("8");
            check(LastVerse.player(user())==3,"no other puppet");
            user().setGameMode(GameType.SURVIVAL);
            check(Postbag.grant(user(),Keepsake.ANTLERS),"token");
            user().setGameMode(GameType.SPECTATOR);
        });
        var upper=new SchoolCourtPiece(new BlockPos(1600,184,56),Direction.EAST,"ember",-15);
        var campus=SchoolCourtPiece.campus(upper,-6);
        var gate=campus.localPosition(0,1,0);
        time(2513);
        server(()->{
            user().teleportTo(level,gate.getX()+.5,gate.getY()+22,gate.getZ()+.5,Set.of(),0,46,false);
            terrain(campus.getBoundingBox(),gate.getY()-7,Blocks.GRASS_BLOCK);
            place(campus);
        });
        client.waitFor(mc->mc.level.hasChunkAt(gate) && mc.level.getBlockState(gate.below()).isSolid(),501);
        client.waitTicks(54);
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,gate.getX()+.5,gate.getY()+.027,gate.getZ()+.5,Set.of(),0,0,false);
            p.resetFallDistance();
            p.setDeltaMovement(Vec3.ZERO);
        });
        client.waitFor(mc->mc.level.getEntity(LastVerse.eyes(mc.player)) instanceof SectMember,376);
        server(()->{
            var p=user();
            var m=(SectMember)level.getEntity(LastVerse.eyes(p));
            check(m!=null && RoadLetters.reader(3,m) && m.address()==gate.asLong(),"wrong reader");
            var look=m.position().subtract(p.position());
            float yaw=(float)toDegrees(atan2(-look.x,look.z));
            p.teleportTo(level,p.getX(),p.getY(),p.getZ(),Set.of(),yaw,13,false);
        });
        client.waitTicks(9);
        picture("reader");
        server(()->{
            var p=user();
            var m=(SectMember)level.getEntity(LastVerse.eyes(p));
            var options=RoadLetters.read(p,m,RoadLetters.POST,()->{});
            check(options.menu().size()==3,"two answers");
            RoadLetters.read(p,m,options.menu().get(1).next(),()->{});
            check(Keepsake.alternative(Postbag.record(p),3),"three cups");
            xp=p.totalExperience;
            p.setGameMode(GameType.SPECTATOR);
        });
        client.waitFor(mc->LastVerse.eyes(mc.player)==0 && STAR.street().ending(Postbag.record(mc.player))==2,140);
        view("returned",285,2.65,-216,287,2.825,-210);
        loaded(285,0,-216);
        line(LAST);
        take("three",0,true);
        talk("ending");
        server(()->check(user().totalExperience==xp+90,"theatre pay "+user().totalExperience+" was "+xp));
        talk("repeat");
        server(()->{
            var p=user();
            check(p.totalExperience==xp+90,"second pay");
            command("quiet");check(LastVerse.player(p)<0,"curtain");
            command("4");check(LastVerse.player(p)==3,"encore");
        });
        client.waitFor(mc->LastVerse.player(mc.player)==3,146);
    }
    @Override protected void record(){
        parade();
        talk("pocket");
        lesson();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var next=save.open()){
            client.waitFor(mc->mc.player!=null && LastVerse.player(mc.player)==3 &&
                STAR.street().ending(Postbag.record(mc.player))==2,476);
            var host=next.getServer();
            host.runOnServer(s->level=s.overworld());
            host.waitFor(s->body(0)!=null,416);
            host.runOnServer(s->{
                check(body(0).puppets()==STAR,"lost actor");
                check(user().totalExperience==xp+90,"restart");
                command("quiet");check(LastVerse.player(user())<0,"curtain after restart");
                System.out.println("PENNY eight plays. Kestrel cast, loan, reader, three cups, payment once and restart.");
            });
        }
    }
}
