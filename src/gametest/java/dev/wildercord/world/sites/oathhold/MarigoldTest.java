package dev.wildercord.world.sites.oathhold;

import dev.wildercord.client.ConversationScreen;
import dev.wildercord.client.oathhold.MasquePose;
import dev.wildercord.client.oathhold.StreetVoices;
import dev.wildercord.folk.Life;
import dev.wildercord.folk.Speech;
import dev.wildercord.world.sites.CrewWalkTest;
import dev.wildercord.world.sites.StreetSoundRoll;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import static dev.wildercord.folk.LifeHistory.Event.*;
import static dev.wildercord.world.sites.oathhold.FerryGrip.*;
import static dev.wildercord.world.sites.oathhold.MasqueLines.*;

/** An unprompted exchange on the original pavement, the fourth option
 * on the existing dancer menu, another turn with the dragon, and the
 * same hand and visitor after a real save and reload. The clock skips
 * overnight. No one calls the script or forces a performer into place. */
public final class MarigoldTest extends CrewWalkTest {
    private OathholdCitizen tyne,nash;
    private UUID guest;
    private int frames;
    private static final double AISLE_X=-41,AISLE_Z=621.87,CENTRE=-41.73;
    @Override protected int distance(){return 6;}
    @Override protected int fieldOfView(){return 68;}
    @Override protected int delay(boolean first){return first?51:8;}
    // The dragon crosses more than six blocks of paving in one turn.
    // Stand in the open aisle beside the seats at walking eye height.
    // The planter behind the row blocks voices even if a spectator
    // can see out through its leaves.
    private void audience(String name){
        view(name,AISLE_X,2.62,AISLE_Z,CENTRE,1.8,628);
    }
    private void frame(){
        var eye=user().getEyePosition();
        var forward=pos(CENTRE,0,628).subtract(pos(AISLE_X,0,AISLE_Z)).normalize();
        check(level.noCollision(user(),user().getBoundingBox().deflate(.001)),"audience inside scenery "+eye);
        for(var performer:new OathholdCitizen[]{tyne,nash}){
            var delta=performer.position().subtract(eye);
            double depth=delta.dot(forward);
            double extent=Math.abs(delta.x*forward.z-delta.z*forward.x)+.6;
            check(depth>2.58 && extent<1.13*depth && user().distanceToSqr(performer)<=121
                && user().hasLineOfSight(performer),"outside the clear audience view "+eye+" "+detail());
        }
    }

    private OathholdCitizen cast(Mummer role){
        var home=role.home();
        var post=BlockPos.containing(pos(home.lx(),home.ly(),home.lz()));
        var m=OathholdContent.CITIZEN.create(level,EntitySpawnReason.STRUCTURE);
        m.configure(home.archetype(),home.lx(),home.ly(),home.lz(),post,home.tether());
        m.snapTo(post.getX()+.5,post.getY(),post.getZ()+.5,home.yaw(),0);
        m.finalizeSpawn(level,level.getCurrentDifficultyAt(post),EntitySpawnReason.STRUCTURE,null);
        check(m.mask()==role && level.addFreshEntity(m),"missing performer "+role.title());
        return m;
    }
    private String detail(){
        return tyne.position()+" "+tyne.day().goal()+" "+tyne.day().stage().beat()+" / "+
            nash.position()+" "+nash.day().goal()+" sight "+tyne.hasLineOfSight(nash)+
            " grip "+tyne.day().stage().grip()+" time "+level.getOverworldClockTime();
    }
    private void until(int limit,String what,BooleanSupplier ready){
        for(int i=0;i<limit;i+=4){
            if(world.getServer().computeOnServer(server->ready.getAsBoolean()))return;
            client.waitTicks(4);
        }
        server(()->check(ready.getAsBoolean(),what+" "+detail()));
    }
    private static float stride(OathholdCitizen actor){
        var state=new LivingEntityRenderState();
        MasquePose.capture(actor,state,.5F);
        var pose=MasquePose.read(state);
        return pose==null?-1:pose.stride();
    }
    private void planted(){
        int id=tyne.getId();
        client.waitTicks(10);
        var step=client.computeOnClient(mc->mc.level.getEntity(id) instanceof OathholdCitizen dancer?
            stride(dancer):-1F);
        check(step>=0 && step<.02F,"still running in place while answering "+step);
        System.out.println("MARIGOLD talking on planted feet "+step);
    }
    private void listen(StreetSoundRoll roll,MasqueLines lines,String episode){
        until(1550,"missing "+episode,()->tyne.day().stage().lines()==lines);
        int bits=0,audio=0,played=0;
        boolean running=false;
        int a=tyne.getId(),b=nash.getId();
        for(int i=0;i<810;i++){
            if(!world.getServer().computeOnServer(s->{
                boolean here=tyne.day().stage().lines()==lines;
                if(here)frame();
                return here;
            }))break;
            if(roll.enabled())roll.throttle();
            boolean sample=!running;
            int flags=client.computeOnClient(mc->{
                int seen=0;
                if(sample && mc.level.getEntity(a) instanceof OathholdCitizen dancer && stride(dancer)>.5F)seen|=4096;
                String remark=StreetVoices.remark();
                for(int beat=0;beat<4;beat++){
                    int id=lines.startsLeft(beat)?a:b;
                    var status=StreetVoices.status(id);
                    if(status!=null && lines.key(beat).equals(status.key())){
                        seen|=1<<beat;
                        if(status.submitted())seen|=16<<beat;
                        if(status.playing())seen|=256<<beat;
                    }else if(lines.words(beat).equals(remark))seen|=1<<beat;
                }
                if(roll.enabled())roll.render(mc,"marigold_"+episode+"_"+(++frames),Long.toString(mc.level.getGameTime()));
                return seen;
            });
            if((flags&15&~bits)!=0){
                System.out.println("MARIGOLD "+episode+" client "+(flags&15)+" "+i);
                if(!roll.enabled())picture("marigold_"+episode+"_"+(flags&15));
            }
            bits|=flags&15;audio|=(flags>>>4)&15;played|=(flags>>>8)&15;
            running|=(flags&4096)!=0;
            client.waitTicks(1);
        }
        System.out.println("MARIGOLD "+episode+" heard "+bits+" submitted "+audio+" playing "+played);
        check(bits==15,"missed a client line "+episode+" "+bits);
        check(running,"did not take up the dance "+episode);
        for(int i=0;i<4;i++)if(Speech.get(lines.key(i))!=null)
            check((audio&(1<<i))!=0,"missing submitted voice "+lines.key(i));
    }
    private int strings(){return user().getInventory().getItem(14).getCount();}
    private void mark(){
        var grip=tyne.day().stage().grip();
        check(grip!=null && grip.tried() && grip.neighbour().equals(nash.getUUID()) && grip.helper().equals(guest)
            && grip.braid()==STRING && tyne.masqueWrap()==STRING && tyne.mask()==Mummer.of(-1,5)
            && nash.masqueWrap()==0 && nash.mask()==Mummer.of(-1,6),"lost the binding "+detail());
        check(Life.history(tyne).last(nash.getUUID(),REPAIR)!=null &&
            Life.history(nash).last(tyne.getUUID(),HELP)!=null && Life.history(tyne).last(guest,GIFT)!=null,"missing memories");
    }
    @Override protected void record(){
        place("marigold",-67,607,-19,649,c->{
            OathholdTerrain.prepareChunk(c);
            OathholdFortifications.build(c);
            OathholdInnerCore.build(c);
            OathholdOuterLandmarks.build(c);
            OathholdOuterWards.build(c);
            OathholdSectorPiece.homes(c);
        });
        time(1980);
        audience("street");
        loaded(-44,0,628);
        server(()->{
            OathholdLaw.registerCityNow(level,0,169,0);
            user().setGameMode(GameType.SURVIVAL);
            guest=user().getUUID();
            user().getInventory().clearContent();
            user().getInventory().setItem(14,new ItemStack(Items.STRING,2));
        });
        // Let the first city welcome and recipe unlock complete during
        // setup. Do not hide the HUD or clear anything during a turn.
        client.waitTicks(103);
        client.runOnClient(mc->{mc.gui.toastManager().clear();mc.gui.hud.getChat().clearMessages(false);});
        boolean hidden=client.computeOnClient(mc->mc.gui.hud.isHidden());
        if(hidden)client.runOnClient(mc->mc.gui.hud.toggle());
        try(var roll=new StreetSoundRoll(client)){
            server(()->{
                tyne=cast(Mummer.of(-1,5));nash=cast(Mummer.of(-1,6));
            });
            world.getServer().runCommand("gamerule advance_time true");
            listen(roll,NAIL,"glove");
            server(()->check(tyne.day().stage().grip()!=null && tyne.masqueWrap()==BARE,"premature repair"));
            var a=tyne.getUUID();
            meet("Tyne Velvet","marigold_listen",m->m.getUUID().equals(a));
            pick(3);
            picture("marigold_offer");
            planted();
            pick(0);
            picture("marigold_thanks");
            server(()->check(strings()==1 && tyne.masqueWrap()==STRING && !tyne.day().stage().grip().tried(),
                "binding or inventory "+detail()));
            check(client.computeOnClient(mc->mc.level.getEntity(tyne.getId()) instanceof OathholdCitizen t
                && t.masqueWrap()==STRING && t.mask()==Mummer.of(-1,5)),"wrong client mask");
            leave();
            audience("poles");
            server(()->user().setGameMode(GameType.SURVIVAL));
            listen(roll,SWEET,"pink");
            server(()->check(!tyne.day().stage().grip().tried(),"trial before next shift"));
            time(25980);
            listen(roll,TRIAL,"weight");
            server(()->{mark();System.out.println("MARIGOLD tested at "+detail());});
        }finally{
            world.getServer().runCommand("gamerule advance_time false");
            if(hidden)client.runOnClient(mc->mc.gui.hud.toggle());
        }
    }
    @Override protected void afterClose(TestWorldSave save){
        UUID a=tyne.getUUID(),b=nash.getUUID();
        try(var opened=save.open()){
            world=opened;
            var s=world.getServer();
            s.waitFor(server->server.overworld().getEntity(a)!=null && server.overworld().getEntity(b)!=null,370);
            s.runOnServer(server->{
                level=server.overworld();
                tyne=(OathholdCitizen)level.getEntity(a);nash=(OathholdCitizen)level.getEntity(b);
                mark();
            });
            client.waitTicks(27);
            meet("Tyne Velvet","marigold_revisit",m->m.getUUID().equals(a));
            pick(3);
            String reply=client.computeOnClient(mc->((ConversationScreen)mc.gui.screen()).getNarrationMessage().getString());
            check(reply.contains("your string"),reply);
            server(()->check(strings()==1,"charged twice"));
            picture("marigold_recognised");
            planted();
            picture("marigold_waiting");
            System.out.println("MARIGOLD saved repair "+reply);
            leave();
        }
    }
}
