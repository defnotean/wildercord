package dev.wildercord.world.sites;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.oathhold.*;
import java.util.HashMap;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.world.sites.oathhold.FestivalStage.*;
import static dev.wildercord.world.sites.MakingWingsTest.use;
import static java.lang.Math.*;

/** Two games with the actual player controls. Move between pitches
 * and put the camera by the two performers for their chats. Never
 * move the player for a strike, adjust the clock or award a point. */
public final class BorrowedLegsTest extends CrewWalkTest {
    private final HashMap<Integer,UUID> people=new HashMap<>();
    private static final BlockPos CITY=new BlockPos(0,169,0);

    @Override protected int delay(boolean first){return first?75:15;}
    @Override protected int distance(){return 9;}
    @Override protected int fieldOfView(){return 65;}

    private void roster(){
        var crowd=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(pos(-50,1,258),pos(50,10,278)),
            a->a.performer()!=null);
        check(crowd.size()==12,"TROUPE expected twelve, found "+crowd.size());
        for(var a:crowd){
            var f=a.performer();
            var k=f.post();
            check(a.getName().getString().contains(f.name()),"wrong person "+f.name());
            check(a.workplace().equals(CITY.offset(k.lx(),k.ly(),k.lz())),"home "+f);
            var who=people.putIfAbsent(f.id(),a.getUUID());
            check(who==null || who.equals(a.getUUID()),"cast changed "+f);
        }
        check(people.size()==12,"missing actor");
    }
    private OathholdCitizen actor(int n){return (OathholdCitizen)level.getEntity(people.get(n));}
    private boolean dancing(boolean west){
        var a=actor(FestivalStage.actor(west,0));var b=actor(FestivalStage.actor(west,1));
        return a!=null && b!=null && a.lighting() && b.lighting();
    }
    private void watch(){
        long start=world.getServer().computeOnServer(s->level.getGameTime());
        double[] moved=new double[13];
        Vec3[] last=new Vec3[13];
        int[] together=new int[2];
        world.getServer().waitFor(s->{
            long t=level.getGameTime();
            for(int i=1;i<=12;i++){
                var a=actor(i);
                var at=a.position();
                if(last[i]!=null)moved[i]+=last[i].distanceTo(at);
                last[i]=at;
            }
            if(dancing(false))together[0]++;
            if(dancing(true)){
                together[1]++;
                var gap=last[7].distanceTo(last[8]);
                check(gap>1.092 && gap<2.397,"seam "+gap+" at "+t);
            }
            return t-start>SunTroupe.LOOP;
        },700);
        System.out.println("TROUPE in step "+java.util.Arrays.toString(together)+" metres "+java.util.Arrays.toString(moved));
        check(together[0]>350 && together[1]>350,"missing props");
        for(int i=1;i<=12;i++)check(moved[i]>2.58,"blocked "+SunTroupe.get(i).name());
    }
    private void films(){
        view("shallows",46.343,4.65,270.013,40,3.591,268);
        roll("feathers",176,(i,t)->{
            double a=.416*cos(i*PI/175.);
            angle(t,46.38,4.053+.63*sin(i*PI/175.),268.46+5.471*a,
                40.782,3.516,268.5-.891*a);
        });
        view("face",-45.869,3.534,271.648,-39.7,4.097,268.5);
        world.getServer().waitFor(s->dancing(true) && SunTroupe.beat(level.getGameTime())<=6,508);
        roll("lion",326,(i,t)->{
            double u=i/325.;
            double angle=.856-2.447*u;
            double x=-39.5-5.616*sin(angle),z=268.5+5.968*cos(angle);
            double h=3.581+1.456*sin(PI*u);
            angle(t,x,h,z,SunTroupe.centreX(t)+.5,3.784+.566*SunTroupe.jump(t),SunTroupe.centreZ(t)+.5);
        });
    }
    private void go(boolean west){
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().setSelectedSlot(8);
            check(p.getMainHandItem().isEmpty(),"need an empty hand");
            var at=Vec3.atBottomCenterOf(CITY.offset(copper(west,0)).above());
            p.teleportTo(level,at.x,at.y+.018,at.z,Set.of(),west?-90:90,9,false);
            p.setDeltaMovement(Vec3.ZERO);
            p.resetFallDistance();
        });
        client.waitTicks(6);
        world.getServer().waitFor(s->dancing(west) && user().onGround(),268);
        server(()->{
            var p=user();
            check(use(p,CITY.offset(copper(west,0)),Direction.UP).consumesAction(),"board");
            check(FeatherGame.active(p),"start "+p.position());
        });
    }
    private void exit(){
        try{client.getInput().pressKey(InputConstants.KEY_ESCAPE);client.waitTicks(2);}
        finally{client.getInput().releaseKey(InputConstants.KEY_ESCAPE);}
        client.waitTicks(5);
    }
    private void interrupt(){
        // Leaving the pitch and talking to the server never forfeits
        // the competition. Meet Tavi before the first return is due.
        server(()->{
            var p=user();
            var a=actor(1);
            p.teleportTo(level,a.getX()+1.278,a.getY()+.008,a.getZ()+.647,Set.of(),107,9,false);
            a.mobInteract(p,InteractionHand.MAIN_HAND);
            check(FolkTalk.listening(p,a),"no answer");
        });
        client.waitForScreen(ConversationScreen.class);
        pick(0);
        picture("tavi");
        world.getServer().waitFor(s->!dancing(false),63);
        var cue=world.getServer().computeOnServer(s->FeatherGame.playing(user()));
        check(cue!=null,"step outside");
        world.getServer().waitFor(s->level.getGameTime()>=cue.time()+9,191);
        server(()->check(FeatherGame.active(user()) && FeatherGame.attempts(user())==0 &&
            FeatherGame.playing(user()).time()>cue.time(),"interrupt costs a turn"));
        exit();
        server(()->{
            level.getServer().getCommands().performPrefixedCommand(user().createCommandSourceStack(),"adventurer feather leave");
            check(!FeatherGame.active(user()),"leave");
        });
    }
    private void move(boolean west,int row){
        double aim=268.5+row,z=client.computeOnClient(mc->mc.player.getZ());
        if(abs(z-aim)<.458)return;
        boolean more=z<aim,left=more!=west;
        var input=client.getInput();
        if(left)input.holdKey(o->o.keyLeft);
        else input.holdKey(o->o.keyRight);
        try{
            client.waitFor(mc->more?mc.player.getZ()>aim-.514:mc.player.getZ()<aim+.514,42);
        }finally{
            if(left)input.releaseKey(o->o.keyLeft);
            else input.releaseKey(o->o.keyRight);
        }
    }
    private void perform(boolean west){
        var host=world.getServer();
        go(west);
        client.waitTicks(3);
        for(int i=0;i<rounds(west);i++){
            var cue=host.computeOnServer(s->FeatherGame.playing(user()));
            check(cue!=null,"lost place "+i);
            move(west,cue.row());
            host.waitFor(s->level.getGameTime()>=cue.time()-4,115);
            client.getInput().holdKeyFor(o->o.keyShift,3);
            host.runOnServer(s->System.out.println("TROUPE "+west+" turn "+cue.index()+" row "+cue.row()+
                " offset "+(level.getGameTime()-cue.time())+" at "+user().position()));
            host.waitFor(s->level.getGameTime()>cue.time()+LATE,42);
        }
        host.runOnServer(s->{
            int n=FeatherGame.flags(user());
            check(!FeatherGame.active(user()) && (n&(west?MOON:STAR))!=0,"score "+n+" west "+west);
            user().setGameMode(GameType.SPECTATOR);
        });
    }
    private void command(){
        var p=user();
        level.getServer().getCommands().performPrefixedCommand(p.createCommandSourceStack(),"adventurer feather leap");
    }
    private void prize(){
        meet("Ivy Fen","ivy",a->a.performer()==SunTroupe.get(7));
        pick(0);picture("ivy_story");pick(0);
        pick(0);picture("ivy_after");pick(0);
        pick(2);picture("scarlet");
        exit();
        world.getServer().waitFor(s->user().onGround(),72);
        server(()->{
            command();
            var p=user();
            check(FeatherGame.sun(FeatherGame.flags(p)) && p.hasEffect(MobEffects.JUMP_BOOST)
                && p.hasEffect(MobEffects.SLOW_FALLING),"leap");
        });
        client.waitTicks(7);
        picture("leap");
        server(()->user().setGameMode(GameType.SPECTATOR));
    }
    @Override protected void record(){
        street("plaza",-99,205,99,330,true);
        time(2910);
        view("street",.238,3.667,288.445,.22,4.48,265);
        loaded(44,1,268);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,180);
        server(this::roster);
        watch();
        films();
        go(false);
        interrupt();
        perform(false);
        perform(true);
        prize();
        time(15590);
        view("plum",-45.67,3.566,264.83,-40.6,3.235,268.81);
        view("orange",46.482,3.835,262.518,42.2,3.167,266.338);
        view("sun",.54,3.417,270.61,0,11,228);
        server(this::roster);
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var next=save.open()){
            client.waitFor(mc->mc.player!=null && Playbill.watching(mc.player)!=null,459);
            var host=next.getServer();
            host.runOnServer(s->level=s.overworld());
            host.waitFor(s->people.values().stream().allMatch(id->level.getEntity(id)!=null),359);
            host.runOnServer(s->{
                roster();
                var p=user();
                var n=FeatherGame.flags(p);
                check(FeatherGame.sun(n) && gold(n) && complete(n) && (n&TOLD)!=0,"bells after reload");
                check(FolkTalk.book(p).find("troupe/7")==2 && FolkTalk.book(p).find("troupe/1")==1,"stories");
                check(FeatherGame.step(p)>0 && !FeatherGame.active(p),"clock after reload");
            });
        }
    }
}
