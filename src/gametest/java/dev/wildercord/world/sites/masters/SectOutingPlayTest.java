package dev.wildercord.world.sites.masters;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.aura.world.Friendship;
import dev.wildercord.aura.world.Friendship.Outing;
import dev.wildercord.aura.world.SectCast;
import dev.wildercord.aura.world.SectDuty;
import dev.wildercord.aura.world.SectErrand;
import dev.wildercord.aura.world.SectMember;
import dev.wildercord.aura.world.SectPantry;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.folk.Life;
import dev.wildercord.world.dungeons.BuildingGallery;
import dev.wildercord.world.sites.oathhold.Knock;
import java.util.ArrayDeque;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static dev.wildercord.aura.world.SectDuty.*;

/** Fresh academy. Place the camera only at the start of each activity.
 * The client then walks the pupil's actual route using ordinary inputs.
 * No staged inventory, path override, pose, completed flag or free meal. */
public final class SectOutingPlayTest extends BuildingGallery {
    private final EnumMap<SectCast,SectMember> roll=new EnumMap<>(SectCast.class);
    private final Set<SectDuty> seen=new HashSet<>();
    private AABB bounds;
    private SectCast water;
    private long address;
    private boolean turned;
    private Friendship.Memory saved;

    @Override protected int distance(){return 16;}
    @Override protected int fieldOfView(){return 78;}
    private ServerPlayer visitor(){return level.getServer().getPlayerList().getPlayers().getFirst();}
    private SectPantry.Stock stock(){return SectPantry.of(level).at(address);}
    private Friendship.Memory memory(SectMember m){return Friendship.of(visitor(),m);}
    private boolean paired(SectMember m){return !Knock.free(visitor(),roll.get(SectCast.ELDER)) && Knock.free(visitor(),m);}
    private boolean remembers(SectMember m,String subject){
        var who=Life.identity(visitor());
        return Life.history(m).memories().stream().anyMatch(note->note.other().equals(who) && note.subject().equals(subject));
    }

    @Override protected void verify(){
        bounds=new AABB(pos(-115,-3,-32),pos(115,18,32));
        discover();
        address=roll.get(SectCast.NOVICE).address();
        for(var actor:roll.values()){
            if(SectErrand.duty(actor.person(),0,actor.campus())==SectErrand.WATERCOURSE)water=actor.person();
        }
        check(water==SectCast.DANCER,"unexpected test rota "+water);
    }
    private void discover(){
        roll.clear();
        for(var m:level.getEntitiesOfClass(SectMember.class,bounds))roll.put(m.person(),m);
        check(roll.size()==21,"missing pupils "+roll.keySet());
    }

    private void stand(Vec3 near){
        server(()->{
            var p=visitor();
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(level,near.x,near.y,near.z,Set.<Relative>of(),180,8,false);
        });
        client.waitTicks(9);
    }
    private void shot(String name){
        client.runOnClient(mc->mc.gui.toastManager().clear());
        client.takeScreenshot(TestScreenshotOptions.of("school_outing_"+name).disableCounterPrefix());
    }
    private void key(int number){
        client.getInput().pressKey(InputConstants.KEY_1+number-1);
        client.waitTicks(6);
    }
    private String words(){
        return client.computeOnClient(mc->mc.gui.screen() instanceof ConversationScreen c?c.getNarrationMessage().getString():"closed");
    }
    private void topic(SectMember m){
        server(()->{
            var p=visitor();
            check(p.hasLineOfSight(m) && p.distanceToSqr(m)<32,"lost speaker "+m.position()+" "+p.position());
            check(p.getMainHandItem().isEmpty(),"hand before");
            m.mobInteract(p,InteractionHand.MAIN_HAND);
        });
        client.waitTicks(7);
        check(!words().equals("closed"),"missing invitation "+m.person());
        key(2);
        key(5);
    }
    private void choose(SectMember m,String shot){
        topic(m);
        shot(shot+"_offer");
        key(1);
        String line=words();
        check(line.contains("Close this page"),"refused "+m.person()+" "+line);
        client.getInput().pressKey(InputConstants.KEY_ESCAPE);
        client.waitTicks(4);
        server(()->check(paired(m),"companion not reserved"));
    }

    private record Step(Vec3 at,SectDuty duty,double distance,boolean watching,boolean joined,boolean done){}
    private void follow(SectMember m,Outing expected,int timeout){
        var trail=new ArrayDeque<Vec3>();
        var old=client.computeOnClient(mc->new boolean[]{mc.options.keyUp.isDown(),mc.options.keyShift.isDown(),mc.options.keyJump.isDown()});
        int atWork=0;
        int actor=world.getServer().computeOnServer(s->m.getId());
        SectDuty previous=null;
        try{
            for(int ticks=0;ticks<timeout;ticks+=2){
                Step step=world.getServer().computeOnServer(s->new Step(m.position(),m.duty(),m.distanceToSqr(visitor()),
                    visitor().hasLineOfSight(m),paired(m),!memory(m).available(expected,Friendship.day(m))));
                if(step.done && !step.joined)return;
                if(!step.joined)break;
                if(trail.isEmpty() || step.at.distanceToSqr(trail.getLast())>.19)trail.add(step.at);
                boolean hands=switch(step.duty){
                    case PREPARE, COOK, EAT, DRAW_WATER, SWEEP -> true;
                    default -> false;
                };
                if(previous!=step.duty){
                    previous=step.duty;
                    atWork=0;
                }
                if(step.watching && step.distance<16)atWork+=2;
                client.runOnClient(mc->{
                    var p=mc.player;
                    while(trail.size()>1 && p.position().distanceToSqr(trail.getFirst())<1.21)trail.removeFirst();
                    boolean move=step.distance>4.75 || !step.watching;
                    var host=mc.level.getEntity(actor);
                    var target=move?trail.getFirst():host!=null?host.position():step.at;
                    var look=target.add(0,step.duty==EAT?.92:step.duty==VIGIL?1.45:1.14,0).subtract(p.getEyePosition());
                    p.setYRot((float)Math.toDegrees(Math.atan2(-look.x,look.z)));
                    p.setXRot((float)-Math.toDegrees(Math.atan2(look.y,look.horizontalDistance())));
                    mc.options.keyUp.setDown(move);
                    mc.options.keyJump.setDown(move && (p.horizontalCollision || target.y>p.getY()+.64));
                    mc.options.keyShift.setDown(!move && hands);
                });
                client.waitTicks(2);
                // Wait for the new task on BOTH sides and give the camera a
                // chance to follow the cook around the corner to the stove.
                int poseAt=switch(step.duty){
                    case PREPARE, DRAW_WATER, SWEEP->16;
                    case COOK, WATER->20;
                    case EAT->44;
                    case VIGIL->50;
                    default->Integer.MAX_VALUE;
                };
                if(atWork>=poseAt && !seen.contains(step.duty) && client.computeOnClient(mc->{
                    if(!(mc.level.getEntity(actor) instanceof SectMember host) || host.duty()!=step.duty
                            || !mc.player.hasLineOfSight(host))return false;
                    if(step.duty==VIGIL && (!host.skyWatch() || host.getXRot()>-18))return false;
                    var toward=host.getBoundingBox().getCenter().subtract(mc.player.getEyePosition());
                    return toward.lengthSqr()<16 && toward.normalize().dot(mc.player.getLookAngle())>.84;
                })){
                    shot(step.duty.name().toLowerCase(java.util.Locale.ROOT));
                    seen.add(step.duty);
                }
                if(step.duty==VIGIL && seen.contains(VIGIL) && !turned && atWork>=94 && client.computeOnClient(mc->{
                    if(!(mc.level.getEntity(actor) instanceof SectMember host) || !host.skyWatch()
                            || host.getXRot()<-12 || !mc.player.hasLineOfSight(host))return false;
                    var direction=mc.player.getEyePosition().subtract(host.getEyePosition()).normalize();
                    return host.getLookAngle().dot(direction)>.88;
                })){
                    shot("night_turn");
                    turned=true;
                }
            }
            server(()->check(false,"missed "+expected+" at "+m.position()+" guest "+visitor().position()+
                " duty "+m.duty()+" heading "+m.destination()+" diary "+memory(m)+" pantry "+stock()+" seen "+seen));
        }finally{
            client.runOnClient(mc->{
                mc.options.keyUp.setDown(old[0]);
                mc.options.keyShift.setDown(old[1]);
                mc.options.keyJump.setDown(old[2]);
            });
        }
    }

    @Override protected void record(){
        client.runOnClient(mc->{
            mc.options.broadcastOptions();
            if(mc.gui.hud.isHidden())mc.gui.hud.toggle();
        });
        server(()->{
            var list=level.getServer().getPlayerList();
            list.setViewDistance(distance());
            list.setSimulationDistance(distance());
        });
        var upper=new SchoolCourtPiece(BlockPos.ZERO,Direction.SOUTH,"tide",-12);
        mount("outing",SchoolCourtPiece.campus(upper,-6),-6);
        time(905);
        stand(pos(67,1,-14));
        var cook=roll.get(SectCast.HERBALIST);
        world.getServer().waitFor(s->cook.duty()==PREPARE,1230);
        server(()->{
            visitor().getFoodData().setFoodLevel(10);
            check(stock().pots()==0 && stock().wheat()==4,"ingredients "+stock());
        });
        choose(cook,"pot");
        follow(cook,Outing.TABLE,970);
        server(()->{
            check(!memory(cook).available(Outing.COOK,0) && remembers(cook,"school.pot.broth"),"unearned kitchen");
            check(remembers(cook,"school.bowl.broth") && cook.life().meals()==1,"missed dish "+memory(cook));
            check(stock().pots()==1 && stock().eaten()==1 && stock().portions()==37,"extra servings "+stock());
            check(visitor().getFoodData().getFoodLevel()>10 && visitor().getMainHandItem().isEmpty(),"visitor did not eat");
            System.out.println("SHARED COOKING "+memory(cook)+" "+stock());
        });
        time(5410);
        stand(pos(96,1,.05));
        var carrier=roll.get(water);
        world.getServer().waitFor(s->carrier.duty()==DRAW_WATER,1700);
        choose(carrier,"spring");
        follow(carrier,Outing.FIELD,760);
        server(()->{
            check(carrier.gathering().deliveries()==1 && stock().water()==4,"water missing "+stock());
            check(remembers(carrier,"school.spring"),"no recollection");
            check(memory(carrier).affinity()>=8 && memory(carrier).gifts()==0,"wrong reward "+memory(carrier));
            System.out.println("SHARED SHIFT "+memory(carrier)+" "+stock());
        });
        time(14700);
        stand(pos(-6,1,12));
        world.getServer().waitFor(s->carrier.duty()==LEISURE,1000);
        choose(carrier,"clear_night");
        follow(carrier,Outing.SKY,1020);
        server(()->{
            check(remembers(carrier,"school.night"),"no stars");
            check(turned,"student never looked back at the visitor");
            check(seen.containsAll(Set.of(PREPARE,COOK,EAT,DRAW_WATER,WATER,VIGIL)),"missing steps "+seen);
            saved=memory(carrier);
            check(!saved.available(Outing.FIELD,0) && !saved.available(Outing.SKY,0),"daily actions "+saved);
            check(visitor().getMainHandItem().isEmpty(),"hand after");
            System.out.println("SHARED SKY "+saved+" "+carrier.position()+" "+seen);
        });
    }

    @Override protected void afterClose(TestWorldSave save){
        try(var session=save.open()){
            world=session;
            client.waitTicks(35);
            session.getServer().runOnServer(s->{
                level=s.overworld();
                discover();
                var m=roll.get(water);
                check(saved.equals(memory(m)) && remembers(m,"school.night") && remembers(m,"school.spring"),"lost outing on reload");
                check(!m.skyWatch(),"stale watch stance");
                check(Knock.free(visitor(),roll.get(SectCast.ELDER)),"orphaned reservation");
                System.out.println("SHARED RETURN "+memory(m));
            });
        }
    }
}
