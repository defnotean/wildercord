package dev.wildercord.aura.world;

import com.mojang.authlib.GameProfile;
import dev.wildercord.aura.AuraAttachments;
import dev.wildercord.aura.AuraRules;
import dev.wildercord.aura.BreathingMethods;
import dev.wildercord.client.auraworld.VisitingFeet;
import dev.wildercord.gametest.MastersNpcCaptureProbe;
import dev.wildercord.world.sites.StreetSoundRoll;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** The teacher's living introduction, through both separate opt-ins.
 * No pose commands, forced paths, suspended ticks or camera rail. */
public final class MasterArrivalTest implements FabricClientGameTest {
    private ServerLevel level;
    private ServerPlayer local;
    private Vec3 at,first,prev;
    private Duelist teacher;
    private SwordMaster master;
    private int frame,body;
    private int moves;
    private double travel,fastest;
    private static final class Other extends FakePlayer {
        Other(ServerLevel level){
            super(level,new GameProfile(new UUID(54181098815L,210712038L),"Visitor"));
        }
    }
    private static void need(boolean ok,String message){
        if(!ok)throw new AssertionError(message);
    }

    private void courtyard(ServerPlayer player){
        local=player;
        level=local.level();
        local.setGameMode(GameType.SURVIVAL);
        local.setAttached(AuraAttachments.AURA,new AuraAttachments.Data("gale",AuraRules.FORM,
                AuraRules.threshold(AuraRules.FORM),100,0));
        at=new Vec3(local.getBlockX()+.5,180,local.getBlockZ()+.5);
        var origin=BlockPos.containing(at);
        for(int x=-5;x<=15;x++)for(int z=-8;z<=8;z++){
            int side=Math.abs(z);
            var p=origin.offset(x,-1,z);
            var floor=side==4 || x==11?Blocks.DEEPSLATE_TILES:side>4?Blocks.SPRUCE_PLANKS:
                    ((x+3*z)&3)==0?Blocks.ANDESITE:Blocks.STONE_BRICKS;
            level.setBlock(p,floor.defaultBlockState(),2);
            if(side==8 || x==15){
                for(int y=1;y<=6;y++)level.setBlock(p.above(y),
                        (y==1 || y==6?Blocks.DEEPSLATE_BRICKS:y==5?Blocks.STRIPPED_DARK_OAK_LOG:
                        x==15 && side<3?Blocks.STRIPPED_SPRUCE_LOG:Blocks.TERRACOTTA).defaultBlockState(),2);
            }
            boolean beam=x==12 && (side==3 || side==7) || side==5 && x%5==0;
            if(beam){
                for(int h=1;h<=6;h++)level.setBlock(p.above(h),
                        (h==1?Blocks.POLISHED_TUFF:Blocks.STRIPPED_DARK_OAK_LOG).defaultBlockState(),2);
            }
            if(x==12 || side==5)
                level.setBlock(p.above(6),Blocks.DARK_OAK_PLANKS.defaultBlockState(),2);
            if(side>4 || x>11)level.setBlock(p.above(7),Blocks.DEEPSLATE_TILES.defaultBlockState(),2);
            if(x==12 && (side==1 || side==5) || side==5 && x%5==2)
                level.setBlock(p.above(5),Blocks.LANTERN.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.LanternBlock.HANGING,true),2);
            if(side==4 && (x==3 || x==8 || x==13)){
                level.setBlock(p.above(),Blocks.MUD_BRICKS.defaultBlockState(),2);
                level.setBlock(p.above(2),Blocks.AZALEA.defaultBlockState(),2);
            }
        }
        local.teleportTo(level,at.x,at.y,at.z,Set.of(),-90,9,false);
    }

    private void invite(int school){
        teacher=AuraWorld.DUELIST.create(level,EntitySpawnReason.COMMAND);
        teacher.setMethod(BreathingMethods.byId(MastersRules.schoolId(school)).orElseThrow());
        teacher.snapTo(at.x-.6,at.y,at.z-1.9,0,0);
        teacher.setNoAi(true);
        need(level.addFreshEntity(teacher),"teacher");
        local.setShiftKeyDown(true);
        try{
            teacher.mobInteract(local,InteractionHand.MAIN_HAND);
            need(near().isEmpty(),"first question enrolled pupil");
            teacher.mobInteract(local,InteractionHand.MAIN_HAND);
        }finally{local.setShiftKeyDown(false);}
        var here=near();
        need(here.size()==1,"visitor count "+here.size()+" for "+school+" "+teacher.method().id());
        master=here.getFirst();
        body=master.getId();
        first=prev=master.position();
        moves=0;
        travel=fastest=0;
        need(master.school()==school && first.distanceTo(at)>7.5 && !master.state(AuraFighter.DRAWN),
                "expected "+school+" got "+master.school()+" at "+first+" sword "+master.state(AuraFighter.DRAWN));
    }
    private List<SwordMaster> near(){
        return level.getEntitiesOfClass(SwordMaster.class,local.getBoundingBox().inflate(12));
    }
    private void measure(){
        var pos=master.position();
        var delta=pos.distanceTo(prev);
        if(delta>.01)moves++;
        travel+=delta;
        fastest=Math.max(fastest,delta);
        prev=pos;
        need(master.isAlive() && master.getTarget()==null && !master.started()
                && !master.state(AuraFighter.DRAWN) && master.attackAnimation()==0,"unsafe introduction");
        need(master.distanceTo(local)>2 && Math.abs(at.y-pos.y)<.05,"unsafe route "+pos);
    }
    private void consent(String name){
        double end=master.distanceTo(local);
        var message=name+" steps "+moves+" walked "+travel+" peak "+fastest+" finish "+end+" at "+prev.subtract(at);
        System.out.println("VISIT route "+message);
        need(end<=4 && end>2 && moves>=10 && fastest<.65 && travel>3 && travel<7.8,message);
        var other=new Other(level);
        other.snapTo(prev.x,prev.y,prev.z+1,0,0);
        other.setGameMode(GameType.SURVIVAL);
        master.mobInteract(other,InteractionHand.MAIN_HAND);
        master.mobInteract(other,InteractionHand.MAIN_HAND);
        need(!master.state(AuraFighter.DRAWN) && !master.started(),"lost reservation");
        master.mobInteract(local,InteractionHand.MAIN_HAND);
        need(!master.state(AuraFighter.DRAWN) && !master.started(),"greeting enrolled pupil");
        master.mobInteract(local,InteractionHand.MAIN_HAND);
        need(master.state(AuraFighter.DRAWN) && !master.started(),"second acceptance skipped the lobby");
    }

    private void visit(ClientGameTestContext c,TestSingleplayerContext world,StreetSoundRoll film,int school){
        var server=world.getServer();
        var feet=new VisitingFeet();
        var name=MastersRules.schoolId(school);
        try{
            server.runOnServer(s->invite(school));
            // Stone settles much later than Gale. Wait for the actual
            // greeting instead of accepting before the last step.
            int consent=-1;
            for(int n=0;n<=264;n++){
                if(consent<0 && (feet.greeted() || n==221)){
                    consent=n;
                    server.runOnServer(s->consent(name));
                }else if(consent<0)server.runOnServer(s->measure());
                film.throttle();
                String take="bench_"+(++frame);
                c.runOnClient(mc->{
                    film.render(mc,take,name);
                    feet.see(mc,body,name);
                });
                int beat=consent<0?-1:n-consent;
                String mark=beat==0?"greeting":beat==Math.round(.52f*MasterApproach.drawTicks(name))?"turn":
                        beat==39?"ready":n==18?"enter":n==39?"stride":null;
                if(mark!=null)c.takeScreenshot(TestScreenshotOptions.of("gate_"+name+"_"+mark).disableCounterPrefix());
                c.waitTicks(1);
                if(beat==39)break;
            }
            c.runOnClient(mc->feet.check(name));
            server.runOnServer(s->need(SwordMaster.ready(local)==1 && !master.started(),"unavailable trial"));
        }finally{
            server.runOnServer(s->dismiss());
            c.waitTicks(4);
        }
    }
    private void dismiss(){
        if(master!=null)master.discard();
        if(teacher!=null && !teacher.isRemoved())teacher.discard();
        teacher=null;master=null;
    }
    private void blocked(ClientGameTestContext c,TestSingleplayerContext world){
        var server=world.getServer();
        server.runOnServer(s->{
            invite(MastersRules.STONE);
            for(int i=-5;i<=5;i++)level.setBlock(BlockPos.containing(at).offset(6,0,i),
                    Blocks.MAGMA_BLOCK.defaultBlockState(),2);
        });
        c.waitTicks(50);
        server.runOnServer(s->{
            need(master.position().distanceTo(first)<.05 && !master.started(),"walked into a hazard");
            dismiss();
            for(int i=-5;i<=5;i++)level.setBlock(BlockPos.containing(at).offset(6,0,i),
                    Blocks.AIR.defaultBlockState(),2);
            invite(MastersRules.GALE);
        });
        c.waitTicks(11);
        server.runOnServer(s->{
            need(master.position().distanceTo(first)>.1,"did not leave gate");
            prev=master.position();
            local.teleportTo(level,at.x-3,at.y,at.z,Set.of(),-90,9,false);
        });
        c.waitTicks(48);
        server.runOnServer(s->{
            need(master.position().distanceTo(prev)<1 && !master.started(),"followed a departing pupil");
            dismiss();
        });
    }
    private void crossing(ClientGameTestContext c,TestSingleplayerContext world){
        var server=world.getServer();
        server.runOnServer(s->{
            local.teleportTo(level,at.x,at.y,at.z,Set.of(),-90,9,false);
            invite(MastersRules.STONE);
            // A direct call from the far end cannot accept the trial.
            master.mobInteract(local,InteractionHand.MAIN_HAND);
            master.mobInteract(local,InteractionHand.MAIN_HAND);
            need(!master.state(AuraFighter.DRAWN),"remote admission");
        });
        c.waitTicks(24);
        server.runOnServer(s->{
            need(master.position().distanceTo(first)>.1,"walk never began");
            teacher.snapTo(at.x+5,at.y,at.z,90,0);
        });
        c.waitTicks(64);
        server.runOnServer(s->{
            double stop=master.getX()-at.x;
            need(stop>5.8 && stop<7.81 && master.getNavigation().isDone(),"did not yield "+stop);
            teacher.discard();
            prev=master.position();
        });
        c.waitTicks(24);
        server.runOnServer(s->{
            need(master.position().distanceTo(prev)<.06,"pushed on after yielding");
            local.teleportTo(level,prev.x-2.8,prev.y,prev.z,Set.of(),-90,9,false);
            master.mobInteract(local,InteractionHand.MAIN_HAND);
            master.mobInteract(local,InteractionHand.MAIN_HAND);
            need(master.state(AuraFighter.DRAWN) && SwordMaster.ready(local)==1,"early ready");
            need(SwordMaster.ready(local)==0,"lobby stayed open");
        });
        c.waitTicks(16);
        server.runOnServer(s->need(!master.started() && master.attackAnimation()==0,"attack during draw"));
        server.waitFor(s->master.started(),25);
        server.runOnServer(s->{
            need(master.unclasp()<0 && master.state(AuraFighter.DRAWN),"still drawing");
            System.out.println("VISIT clear reserved, blocked, withdrawn, yielded, early ready");
            dismiss();
        });
    }

    @Override public void runTest(ClientGameTestContext c){
        var saved=c.computeOnClient(MastersNpcCaptureProbe.Options::save);
        try(var lens=new MasterLens(c);var world=c.worldBuilder().create()){
            c.waitTicks(30);
            var server=world.getServer();
            for(String command:List.of("difficulty normal","gamerule spawn_mobs false",
                "gamerule advance_time false","time set 3000","weather clear"))server.runCommand(command);
            server.runOnServer(s->courtyard(s.getPlayerList().getPlayers().getFirst()));
            c.runOnClient(mc->{
                MastersNpcCaptureProbe.configure(mc);
                if(!mc.gui.hud.isHidden())mc.gui.hud.toggle();
                mc.options.fov().set(55);
            });
            c.waitTicks(15);
            world.getConnection().waitForChunksRender();
            try(var film=new StreetSoundRoll(c,true)){
                var failures=new java.util.ArrayList<String>();
                for(int i=0;i<MastersRules.SCHOOLS;i++){
                    try{visit(c,world,film,i);}
                    catch(AssertionError problem){
                        String detail=MastersRules.schoolId(i)+" "+problem.getMessage();
                        System.out.println("VISIT failed "+detail);
                        failures.add(detail);
                    }
                }
                need(failures.isEmpty(),failures.toString());
            }
            blocked(c,world);
            crossing(c,world);
        }finally{
            c.runOnClient(mc->{MastersNpcCaptureProbe.end();saved.restore(mc);});
        }
    }
}
