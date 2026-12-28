package dev.wildercord.world.sites;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.world.sites.oathhold.FamilySupper;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import java.util.*;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/** Buy an order in the lower town, carry it across the covered bridge,
 * stop for bread and find Old Mallow on the upper terrace. After entering
 * the district all movement, clicks and speech use normal client input.
 * No speed change, jump, second teleport, forced loads or town fixtures. */
public final class LongTableOnFootTest extends WalkingVisitor {
    @Override String route(){return "SUPPER WALK";}

    @Override public void runTest(ClientGameTestContext c){
        client=c;
        OathholdMegacityTest.visit(c,(world,ox,by,oz)->{
            x=ox;y=by;z=oz;
            var host=world.getServer();
            host.runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                p.teleportTo(s.overworld(),x+83.368,y+1.02,z+101.071,Set.of(),0,7,false);
                p.setDeltaMovement(Vec3.ZERO);
            });
            c.waitFor(mc->mc.level.getChunkSource().hasChunk((x+86)>>4,(z+111)>>4) &&
                mc.player.distanceToSqr(x+83.368,y+1,z+101.071)<2,600);
            host.runOnServer(s->{
                var p=s.getPlayerList().getPlayers().getFirst();
                p.setGameMode(GameType.SURVIVAL);
                p.resetFallDistance();
            });
            c.waitTicks(123);
            previous=c.computeOnClient(mc->mc.player.position());
            check(ink()==0,"existing order");
            talk(1);
            key(InputConstants.KEY_1);
            shot("recipe");
            close();
            check(FamilySupper.open(ink())==0,"missing order");
            dish(0,101);
            walk("beet",83.37,104.33,9);
            dish(1,106);
            walk("leek",83.37,114.28,9);
            dish(2,116);
            walk("stove",83.37,118.35,9);
            dish(3,120);
            check(FamilySupper.basket(ink())==1,"order not in basket");
            walk("aisle",86.5,120.5,8);
            face(86.5,4.48,107);
            shot("01_aisle");
            walk("owl",86.5,92.5,-4);
            face(57.5,4.3,92.5);
            shot("02_inn");
            walk("turn",30.5,92.5,0);
            face(30.5,3.6,61);
            shot("03_canal");
            walk("approach",30.5,56.5,2);
            face(0,6.4,56.5);
            shot("04_approach");
            walk("bridge",.5,56.5,-3);
            check(client.computeOnClient(mc->mc.player.getY()-y>4.8),"bridge");
            shot("05_bridge");
            walk("west",-27.5,56.5,6);
            face(-27.5,3.1,27);
            shot("06_oven");
            // The two wing sellers now stand between the bridge and
            // the bakery. Follow their customer aisle back to the oven.
            walk("blue awning",-33.5,51.5,2);
            face(-30.6,3.14,42.344);
            shot("06_blue");
            walk("wing merchants",-33.5,37.5,1);
            walk("bakery turn",-28.5,36.5,2);
            walk("loaves",-28.26,20.54,3);
            talk(23);
            key(InputConstants.KEY_1);
            shot("07_bread");
            close();
            check(FamilySupper.bread(ink())==1,"missing loaf");
            walk("parade",-27.5,-8.5,0);
            face(-79,4.4,-8.5);
            shot("08_parade");
            walk("clock",-85.5,-8.5,0);
            shot("09_west");
            walk("turn2",-131.5,-8.5,0);
            face(-131.5,12,-45);
            shot("10_stairs");
            walk("terrace",-131.5,-58.5,-8);
            check(client.computeOnClient(mc->mc.player.getY()-y>16.8),"terrace");
            shot("11_hall");
            walk("roses",-131.5,-73.5,-1);
            face(-165.5,19.876,-73.5);
            shot("12_garden");
            walk("crossing",-164.5,-73.5,3);
            face(-164.5,20.159,-85);
            shot("13_tables");
            walk("bowl",-167.325,-81.93,6);
            talk(7);
            key(InputConstants.KEY_1);
            shot("14_choice");
            key(InputConstants.KEY_2);
            shot("15_reply");
            close();
            shot("16_toast");
            check(FamilySupper.served(ink())==1 && FamilySupper.second(ink(),0),"missing meal");
            check(total>=455 && known.size()>12,"missing street or people");
            System.out.printf(Locale.ROOT,
                "SUPPER WALK %.2f blocks %d visible residents %d/%d views widest %.1f near %s real recipe, loaf, second answer%n",
                total,known.size(),withPeople,checks,widest,end);
        });
    }
    private int ink(){return client.computeOnClient(mc->FamilySupper.page(mc.player));}

    private void talk(int id){
        boolean facing=false;
        for(int i=0;i<23;i++){
            client.runOnClient(mc->{
                var who=mc.level.getEntitiesOfClass(OathholdCitizen.class,mc.player.getBoundingBox().inflate(6),
                    m->m.crewSeat()!=null && m.crewSeat().id()==id);
                if(!who.isEmpty())turn(mc,who.getFirst().position().add(0,1.262,0));
            });
            client.waitTicks(4);
            if(client.computeOnClient(mc->mc.hitResult instanceof EntityHitResult hit &&
                hit.getEntity() instanceof OathholdCitizen m && m.crewSeat()!=null && m.crewSeat().id()==id)){
                facing=true;
                break;
            }
        }
        check(facing,"cannot see speaker "+id+" from "+local());
        client.getInput().pressKey(o->o.keyUse);
        client.waitForScreen(ConversationScreen.class);
        client.waitTicks(6);
    }
    private void dish(int pan,int v){
        check(FamilySupper.next(ink())==pan,"expected "+pan);
        boolean hit=false;
        var block=new BlockPos(x+80,y+1,z+v);
        for(int i=0;i<36;i++){
            face(80.928,i%3==1?1.4:1.872,v+(i%2==0?.125:.51));
            if(client.computeOnClient(mc->mc.hitResult instanceof BlockHitResult h && h.getBlockPos().equals(block))){
                hit=true;
                break;
            }
        }
        check(hit,"cannot see pan "+pan+" from "+local());
        shot("pan"+pan);
        client.getInput().pressKey(o->o.keyUse);
        client.waitTicks(8);
        check(FamilySupper.next(ink())!=pan,"pan "+pan+" unchanged");
    }

}
