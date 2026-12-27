package dev.wildercord.world.sites;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.aura.world.Friendship;
import dev.wildercord.aura.world.MastersRules;
import dev.wildercord.aura.world.SectCast;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.lore.Postbag;
import dev.wildercord.world.sites.masters.SchoolCourtPiece;
import dev.wildercord.world.sites.oathhold.*;
import java.util.*;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.WingYard.*;
import static dev.wildercord.world.sites.oathhold.WingYard.Bench.*;
import static java.lang.Math.*;

/** Complete the city route and travel back to it with a real Rime
 * novice. Use the dialogue buttons to earn trust and answer letters.
 * First visit to a distant school uses camera transfer. Subsequent
 * trips are the visitor's own two birds. */
public final class TwoInBrassTest extends MakingWingsTest {
    private int school;
    private UUID friend;
    private BlockPos gate;
    private TwinBook.Friend found;
    private int strength,affinity,peer;
    private long day;
    private void pair(){
        road();
        approach(SONG);server(()->hit(SONG,1));
        approach(HEAT);server(()->hit(HEAT,2));
        approach(HAMMER);
        press(38);
        world.getServer().waitFor(s->floorMod(level.getGameTime(),62)<18,90);
        press(42);
        approach(BATH);server(()->hit(BATH,5));
        client.waitFor(mc->TwinBook.read(mc.player).made(),68);
        picture("made");
    }
    private SectMember atSchool(){
        if(friend!=null && level.getEntity(friend) instanceof SectMember m)return m;
        var actors=level.getEntitiesOfClass(SectMember.class,new AABB(gate).inflate(132,25,132),
            p->p.isAlive() && p.person()==SectCast.NOVICE && p.resident() && p.address()==gate.asLong());
        check(actors.size()==1,"student count "+actors.size());
        return actors.getFirst();
    }
    private void academy(){
        time(2209);
        server(()->{
            var p=user();
            p.setGameMode(GameType.SPECTATOR);
            var upper=new SchoolCourtPiece(new BlockPos(1824,184,56),Direction.EAST,"rime",-15);
            var campus=SchoolCourtPiece.campus(upper,-6);
            gate=campus.localPosition(0,1,0);
            p.teleportTo(level,gate.getX()+.5,gate.getY()+22,gate.getZ()+.5,Set.of(),0,46,false);
            terrain(campus.getBoundingBox(),gate.getY()-7,Blocks.GRASS_BLOCK);
            place(campus);
        });
        client.waitFor(mc->mc.level.hasChunkAt(gate) && mc.level.getBlockState(gate.below()).isSolid(),369);
        client.waitTicks(54);
        server(()->{
            var a=atSchool();
            school=a.school();
            check(MastersRules.schoolId(school).equals("rime"),"school id");
            friend=a.getUUID();strength=a.strength();
            check(Friendship.of(user(),a).affinity()==0,"fresh visit");
            check(Postbag.record(user())==0,"no gifts");
        });
    }

    private void greet(String tag){
        server(()->{
            var a=atSchool();
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            for(double r:new double[]{2.067,1.433,2.716,1.104})for(int j=0;j<12;j++){
                double u=j*PI/6;
                var q=new Vec3(a.getX()+r*sin(u),rint(a.getY()),a.getZ()-r*cos(u));
                var box=p.getBoundingBox().move(q.subtract(p.position()));
                if(!level.noCollision(p,box) || level.noCollision(p,box.move(0,-.15,0)))continue;
                p.teleportTo(level,q.x,q.y,q.z,Set.of(),(float)toDegrees(u),10,false);
                p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
                if(!p.hasLineOfSight(a))continue;
                a.mobInteract(p,InteractionHand.MAIN_HAND);
                check(FolkTalk.listening(p,a),"greeting");
                return;
            }
            throw new AssertionError("no floor for visitor");
        });
        client.waitForScreen(ConversationScreen.class);
        client.waitTicks(11);
        picture(tag);
    }
    private void closeMenu(){
        client.getInput().pressKey(InputConstants.KEY_ESCAPE);
        client.waitTicks(2);
        client.getInput().releaseKey(InputConstants.KEY_ESCAPE);
        client.waitTicks(7);
    }
    private void offer(){
        greet("novice");
        pick(3);pick(4);picture("strangers");
        server(()->check(TwinBook.read(user()).friends().isEmpty(),"too early"));
        pick(0);pick(0);pick(0);pick(1);pick(2);
        pick(3);pick(4);picture("invitation");
        pick(0);picture("brass");
        server(()->{
            var p=user();var m=atSchool();
            found=TwinBook.read(p).friend(school);
            check(found!=null && found.livesHere(m),"no bird "+m.address()+" "+gate);
            check(found.crest(level),"crest");
            affinity=Friendship.of(p,m).affinity();
            check(affinity>=25 && m.strength()>=strength+2,"earned strength and friendship "+affinity+" / "+m.strength());
            strength=m.strength();
            peer=m.friends().affinity(m.person().friend());
            day=Friendship.day(m);
            System.out.println("WINGS keeper "+found+" strength "+strength+" affinity "+affinity);
        });
        closeMenu();
        picture("perch");
    }

    private void checkFlight(String why){
        server(()->{
            var p=user();
            check(LetterFlight.flying(p) && LetterFlight.lift(p)!=0,"flight "+why+" "+p.onGround()+" "+p.getAbilities().flying+
                " "+p.position()+" "+p.hurtTime+" "+dev.wildercord.cast.Mastery.inDungeon(level,p.blockPosition()));
        });
    }
    private void arrive(String shot,BlockPos at){
        checkFlight(shot);
        client.waitTicks(17);
        picture(shot+"_wings");
        client.waitTicks(21);
        picture(shot+"_lift");
        world.getServer().waitFor(s->!LetterFlight.flying(user()),189);
        server(()->check(at.closerToCenterThan(user().position(),1.858),"landing "+shot+" "+at+" actual "+user().position()));
        client.waitFor(mc->at.closerToCenterThan(mc.player.position(),2.422) && mc.level.hasChunkAt(at),389);
        client.waitTicks(44);
        picture(shot);
    }
    private void tripHome(String tag,int index){
        pick(index);
        checkFlight("from menu "+tag);
        closeMenu();
        arrive(tag,CITY.offset(arrival()));
    }
    private void stand(int n){
        server(()->stepIn(user(),plinth(n).offset(CITY),Direction.NORTH));
        client.waitTicks(11);
        picture("post"+n);
    }
    private void launch(int n,boolean expect){
        server(()->{
            var p=user();
            var key=plinth(n).offset(CITY);
            var r=use(p,key,Direction.NORTH);
            check(r==InteractionResult.SUCCESS_SERVER,"stand "+r);
            check(LetterFlight.flying(p)==expect,"no launch "+n+" "+p.position()+" "+p.onGround());
        });
    }
    private void cross(){
        greet("return");pick(3);pick(4);
        tripHome("forge",0);
        stand(0);
        launch(0,false);
        stand(school);
        picture("named");
        launch(school,true);
        client.waitTicks(16);
        server(()->{
            var p=user();
            p.teleportTo(level,p.getX(),p.getY(),p.getZ()-1,Set.of(),180,0,false);
        });
        client.waitTicks(14);
        server(()->check(!LetterFlight.flying(user()) && abs(user().getX())<300,"stop"));
        // Obstruct the true landing stone in this isolated test save.
        server(()->{
            var a=found.landing();
            level.getChunkAt(a);
            check(level.getBlockState(a).isAir(),"before obstruction");
            level.setBlockAndUpdate(a,Blocks.STONE.defaultBlockState());
        });
        launch(school,true);
        client.waitTicks(93);
        server(()->{
            check(!LetterFlight.flying(user()) && abs(user().getX())<300,"obstruction ignored");
            level.setBlockAndUpdate(found.landing(),Blocks.AIR.defaultBlockState());
        });
        stand(school);launch(school,true);
        arrive("mosaic",found.landing());
    }

    private void lesson(int path){
        world.getServer().runCommand("time add 24000");
        client.waitTicks(16);
        var prefix=path==0?"postcard":"postscript";
        greet(prefix);
        pick(3);pick(4);pick(0);picture(prefix+"_question");
        int[] b=world.getServer().computeOnServer(s->{
            var m=atSchool();
            return new int[]{m.strength(),m.friends().affinity(m.person().friend()),Friendship.of(user(),m).affinity()};
        });
        pick(path);picture(prefix+"_end");
        server(()->{
            var m=atSchool();
            var p=user();
            var f=TwinBook.read(p).friend(school);
            check(f.letters()==path+1 && !f.due(Friendship.day(m)),"mail "+f);
            var bond=Friendship.of(p,m);
            int peerNow=m.friends().affinity(m.person().friend());
            check(bond.affinity()>=b[2]+(path==0?3:7),"letter bond");
            if(path==0)check(m.strength()>b[0],"a private lesson");
            else check(peerNow>=b[1]+4,"a letter to a friend "+b[1]+" "+peerNow);
            strength=m.strength();affinity=bond.affinity();peer=peerNow;
            day=Friendship.day(m);
            found=f;
            System.out.println("WINGS reply "+path+" strength "+strength+" affinity "+affinity+" friend "+peer+" day "+day);
        });
        pick(0);
        server(()->{
            check(TwinBook.read(user()).friend(school).equals(found),"second letter");
            check(Friendship.of(user(),atSchool()).affinity()==affinity,"second reward");
        });
        if(path==0)closeMenu();
        else tripHome("together",1);
    }
    private void sky(){
        server(()->{
            check(TwinBook.read(user()).flightDay()<day,"no fare for the stand");
            check(!gift(school).earned(Postbag.record(user())),"no outside travel");
        });
        var command="adventurer wings visit "+found.house();
        server(()->level.getServer().getCommands().performPrefixedCommand(user().createCommandSourceStack(),command));
        client.waitTicks(8);
        server(()->{
            var p=user();
            check(!LetterFlight.flying(p),"unearned flight");
            // A controlled reward fixture only for the optional open-sky fare.
            check(Postbag.grant(p,gift(school)),"fixture trophy");
            check(p.level().canSeeSky(p.blockPosition()),"sky at city arrival");
        });
        server(()->level.getServer().getCommands().performPrefixedCommand(user().createCommandSourceStack(),command));
        arrive("master",found.landing());
        server(()->check(TwinBook.read(user()).flightDay()==day,"fare saved"));
        server(()->level.getServer().getCommands().performPrefixedCommand(user().createCommandSourceStack(),command));
        client.waitTicks(8);
        server(()->check(!LetterFlight.flying(user()),"daily limit"));
    }
    @Override protected void record(){
        pair();academy();offer();cross();
        lesson(0);lesson(1);sky();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.level!=null && mc.player!=null && found.equals(TwinBook.read(mc.player).friend(school)),297);
            client.waitTicks(59);
            again.getServer().runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                var m=(SectMember)p.level().getEntity(friend);
                var f=TwinBook.read(p).friend(school);
                check(m!=null && f.livesHere(m),"wrong person");
                check(TwinBook.read(p).flightDay()==day && f.letters()==2 && f.answer()==2,"lost letter");
                check(Friendship.of(p,m).affinity()==affinity && m.strength()>=strength,"lost growth");
                check(m.friends().affinity(m.person().friend())>=peer,"lost friend");
                check(!LetterFlight.flying(p) && LetterFlight.lift(p)==0,"ghost flight");
            });
        }
    }
}
