package dev.wildercord.world.sites;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import static dev.wildercord.world.sites.MakingWingsTest.use;
import static dev.wildercord.world.sites.oathhold.RailLesson.*;

/** Practice on the real client, with the same keys as a visitor.
 * Leave the first ribbon on the floor. Pick it up on a second visit.
 * No editing player bounds, scores, sword angle or lesson clock. */
public final class FerrymanTest extends CrewWalkTest {
    private static final BlockPos CITY=new BlockPos(0,169,0);
    private UUID ollie;
    private int xp;

    @Override protected int delay(boolean first){return first?74:17;}
    @Override protected int distance(){return 8;}
    @Override protected int fieldOfView(){return 68;}
    private void people(int s){
        for(var f:CurioHands.ALL)if(f.side()==s){
            var b=f.post();
            var mark=CITY.offset(b.lx(),b.ly(),b.lz());
            var group=level.getEntitiesOfClass(OathholdCitizen.class,new AABB(mark).inflate(9,5,9),a->a.curio()==f);
            check(group.size()==1,"post "+f.name()+" count "+group.size());
            var a=group.getFirst();
            check(a.getName().getString().contains(f.name()) && mark.equals(a.workplace()),f.name());
            if(f.id()==2)ollie=a.getUUID();
        }
        System.out.println("GLOVES all hands at "+s);
    }
    private void ask(int id,String tag){
        var f=CurioHands.get(id);
        meet(f.name(),tag,a->a.curio()==f);
    }
    private void learn(int id,String tag,int choice){
        ask(id,tag);pick(choice);picture(tag+"_reply");leave();
    }
    private void before(long tick){
        world.getServer().waitFor(s->level.getGameTime()>=tick,184);
    }
    private void stand(int s){
        var mark=RailLesson.print(CITY,s);
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().setSelectedSlot(8);
            p.teleportTo(level,mark.getX()+.5,mark.getY()+1.003,mark.getZ()+.5,Set.of(),s<0?180:0,90,false);
            p.resetFallDistance();
            p.setDeltaMovement(Vec3.ZERO);
        });
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(8));
        client.waitTicks(9);
        client.waitFor(mc->mc.hitResult instanceof BlockHitResult b && mark.equals(b.getBlockPos()) &&
            mc.player.getMainHandItem().isEmpty() && mc.player.onGround(),120);
        var keys=client.getInput();
        try{
            keys.pressKey(o->o.keyUse);
            client.waitFor(mc->FerryKnot.round(mc.player)!=null,58);
        }finally{keys.releaseKey(o->o.keyUse);}
        server(()->{
            var p=user();var round=FerryKnot.round(p);
            check(round!=null && round.side()==s && round.home().equals(CITY),"wrong slip");
            check(use(p,mark,Direction.UP).consumesAction() && round.equals(FerryKnot.round(p)),"second touch");
        });
        client.runOnClient(mc->WalkingVisitor.turn(mc,Vec3.atBottomCenterOf(mark.above()).add(0,1.76,s*3.26)));
    }
    private void sideStep(boolean right){
        var keys=client.getInput();
        keys.holdKey(o->right?o.keyRight:o.keyLeft);
        try{client.waitTicks(6);}
        finally{keys.releaseKey(o->right?o.keyRight:o.keyLeft);}
    }
    private void testPass(int s,int n,boolean drop,long start){
        var form=frame(s,start).form();
        long hit=start+form.hit;
        boolean miss=drop && n==0;
        boolean duck=form.action==Cut.DUCK;
        boolean jump=form.action==Cut.JUMP;
        var keys=client.getInput();
        before(hit-15);
        server(()->{
            var r=FerryKnot.round(user());
            System.out.println("GLOVES "+form+" begin "+user().position()+" "+r);
            check(r!=null && r.state()==FerryKnot.ARMED,"step too early "+form+" "+r);
        });
        boolean right=(n&1)==0;
        if(!miss){
            if(s>0)sideStep(right);
            else if(jump){
                before(hit-7);
                keys.holdKey(o->o.keyJump);
                try{client.waitTicks(3);}finally{keys.releaseKey(o->o.keyJump);}
            }else keys.holdKey(o->o.keyShift);
        }
        try{
            if(!drop && !jump)picture("intent_"+form);
            before(hit+1);
            server(()->{
                var p=user();var r=FerryKnot.round(p);
                System.out.println("GLOVES "+form+" at "+p.position()+" height "+p.getBbHeight()+" "+r);
                check(r!=null && (miss || r.state()==FerryKnot.ARMED),"late move "+r+" "+form);
            });
            if(!drop)picture("edge_"+form);
            before(hit+8);
        }finally{if(duck && !miss)keys.releaseKey(o->o.keyShift);}
        server(()->{
            int k=n+1-(drop?1:0);
            var p=user();var r=FerryKnot.round(p);
            if(n==3)check(r==null && FerryKnot.book(p).best(s)==k,"marks "+FerryKnot.book(p));
            else check(r!=null && r.score()==k,"pass "+form+" "+r);
        });
        if(s>0 && n<3)sideStep(!right);
    }
    private void lesson(int s,boolean drop){
        stand(s);
        var host=world.getServer();
        long t=host.computeOnServer(a->FerryKnot.round(user()).start());
        boolean hidden=client.computeOnClient(mc->mc.gui.hud.isHidden());
        if(hidden)client.runOnClient(mc->{mc.gui.hud.getChat().clearMessages(false);mc.gui.hud.toggle();});
        try{
            for(int i=0;i<4;i++)testPass(s,i,drop,t+i*LENGTH);
            client.waitFor(mc->FerryKnot.round(mc.player)==null && FerryKnot.book(mc.player).best(s)==(drop?3:4),85);
            picture(drop?"three":s<0?"rime":"iron");
        }finally{if(hidden)client.runOnClient(mc->mc.gui.hud.toggle());}
        server(()->{
            var p=user();
            check(p.getHealth()==p.getMaxHealth(),"cut in practice");
            check(p.totalExperience==xp+(drop?75:s<0?100:200),"ribbon XP "+p.totalExperience);
            p.setGameMode(GameType.SPECTATOR);
        });
    }
    private void slips(){
        street("slips",-572,-88,-497,88,true);
        time(3718);
        view("arch",-526.416,5.617,-42.111,-537,6.7,-54);
        loaded(-537,0,-53);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,236);
        server(()->{people(-1);xp=user().totalExperience;});
        view("boat",-537,3.32,-44.5,-537,3.14,-54);
        view("under",-538.791,2.76,-50.62,-536.434,2.788,-55.435);
        learn(3,"race",0);learn(4,"lesson",1);
        lesson(-1,true);lesson(-1,false);
        view("north",-537,3.99,-47,-537,2.636,-54);
        time(13568);
        view("crane",-530.354,4.177,45.682,-537,6.022,54);
        loaded(-537,0,53);
        server(()->people(1));
        view("ribs",-537,3.67,44.28,-537,3.77,54);
        view("iron",-534.261,2.18,52.29,-537,2.784,56.6);
        learn(7,"keel",1);learn(8,"chalk",0);
        lesson(1,false);
        view("south",-537,3.99,47,-537,2.636,54);
    }
    private void tie(int i,String tag){
        ask(2,tag);
        pick(2);picture(tag+"_rope");
        pick(i);picture(tag+"_reply");leave();
        client.waitFor(mc->FerryKnot.book(mc.player).tie()==i+1,65);
        server(()->check(user().totalExperience==xp+350 && FerryKnot.book(user()).worn(),"knot"));
    }
    private void story(){
        var desk=WatchLights.logAt(CITY,3);
        int x=desk.getX(),z=desk.getZ();
        view("river",1,3.55,z-7,x,2,z);loaded(x,1,z);
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,desk.getX()+1.66,desk.getY()+.12,desk.getZ()+.5,Set.of(),90,38,false);
            check(p.getMainHandItem().isEmpty() && use(p,desk,Direction.UP)==net.minecraft.world.InteractionResult.PASS,"log");
            check(WatchLights.read(WatchLights.record(p),3),"stone loach");
            level.getBlockState(desk).useWithoutItem(level,p,new BlockHitResult(Vec3.atCenterOf(desk),Direction.UP,desk,false));
        });
        client.waitFor(mc->mc.gui.screen()!=null,78);
        picture("log");
        client.getInput().pressKey(InputConstants.KEY_ESCAPE);
        client.waitTicks(2);
        client.getInput().releaseKey(InputConstants.KEY_ESCAPE);
        client.waitFor(mc->mc.gui.screen()==null,75);
        server(()->user().setGameMode(GameType.SPECTATOR));
        street("barracks",-176,-192,-81,-97);
        time(3536);
        view("beds",-132,21.2,-144,-132,21,-172);
        loaded(-136,22,-170);
        var voice=RailWatch.get(10);
        meet(voice.name(),"pavel",a->a.rail()==voice);
        pick(0);picture("measure");pick(1);leave();
        server(()->{check(WatchLights.met(WatchLights.record(user()),10),"Pavel");xp=user().totalExperience;});
        view("news",28.987,2.848,83.874,34,2.7,84);loaded(34,1,84);
        world.getServer().waitFor(a->level.getEntity(ollie)!=null,205);
        ask(2,"boy");pick(3);picture("boy_reply");leave();
        client.waitFor(mc->FerryKnot.book(mc.player).letter(),76);
        server(()->check(user().totalExperience==xp+90 && FerryKnot.book(user()).rest()==200,"letter"));
    }
    @Override protected void record(){
        slips();
        street("curios",-24,39,75,121,true);
        time(5620);
        view("sign",27.228,3.312,70.228,34,4.314,78);
        loaded(34,1,78);
        server(()->people(0));
        view("armour",29.944,2.973,71.09,34,2.633,72);
        view("needle",31.277,2.841,77.621,34,2.45,77.943);
        learn(1,"pina",0);
        tie(0,"red");
        view("red",29.244,2.64,77.456,34.551,2.53,78.098);
        tie(1,"brass");
        learn(2,"tip",3);
        view("before",29.478,2.69,84.813,34.316,2.41,84);
        view("first_load",45.5,5.73,87.7,45.5,6.32,81.5);
        story();
        view("other_rail",45.5,5.73,87.7,45.5,6.32,81.5);
        time(14407);
        view("after",29.478,2.69,84.813,34.316,2.41,84);
        view("walk",28.277,2.696,74.23,34.084,3.28,81);
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var opened=save.open()){
            client.waitFor(mc->mc.player!=null && FerryKnot.book(mc.player).letter(),474);
            var host=opened.getServer();
            host.runOnServer(s->level=s.overworld());
            host.waitFor(s->level.getEntity(ollie)!=null,414);
            host.runOnServer(s->{
                check(FerryKnot.book(user()).equals(new SecondHand(4,4,SecondHand.BRASS,false,false,true)) &&
                    FerryKnot.round(user())==null && SlippingSteel.open(user())==null,"lost the loop");
                check(((OathholdCitizen)level.getEntity(ollie)).curio()==CurioHands.get(2),"Ollie post");
                System.out.println("GLOVES restart with both marks, knot, letter and ferryman");
            });
        }
    }
}
