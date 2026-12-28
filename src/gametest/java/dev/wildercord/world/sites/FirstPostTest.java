package dev.wildercord.world.sites;

import dev.wildercord.aura.world.*;
import dev.wildercord.cooking.SchoolDish;
import dev.wildercord.world.sites.masters.SchoolCourtPiece;
import dev.wildercord.world.sites.oathhold.*;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** Interview all eight people. Real use callbacks turn two notes into
 * a proof, a page, a bound book and a new printing with a school reply. */
public final class FirstPostTest extends CrewWalkTest {
    @Override protected int fieldOfView(){return 58;}
    @Override protected int distance(){return 8;}
    @Override protected int delay(boolean first){return first?39:9;}
    private FirstPost edition;
    private UUID pupil,peer;
    private int before,after,mateBefore,mateAfter;
    private Vec3 centre;
    private double rightX,rightZ;
    private String student;

    private void look(PostHouse h,String id,int u,double y,int v,int tu,double ty,int tv){
        view(id,h.x(u,v),y+h.deck(),h.z(u,v),h.x(tu,tv),ty+h.deck(),h.z(tu,tv));
    }
    private void approach(PostHouse h,boolean build){
        int x=h.x(0,0),z=h.z(0,0);
        String kind=h.name().toLowerCase(java.util.Locale.ROOT);
        if(build)street("post_"+kind,x-55,z-55,x+55,z+55,true);
        look(h,build?"square":"return",1,4.481,-16,0,5.35,0);
        loaded(h.x(14,0),6+h.deck(),h.z(14,0));
        client.waitFor(mc->Playbill.watching(mc.player)!=null,140);
    }
    private void use(PostHouse h,int side){
        int u=side==0?14:side==1?15:13;
        touch(h.x(u,-2),h.deck()+1,h.z(u,-2),h.gate.face().getOpposite());
    }
    private void hear(RelayHand f,boolean pin){
        var h=f.house();
        String label="witness_"+f.id();
        meet(f.name(),label,c->c.relay()==f);
        if(pin){
            pick(2);picture(label+"_map");pick(0);
            server(()->{
                var map=MarinerChart.pin(LanternRegister.letters(user()));
                check(map!=null && map.route()==MarinerRoute.POST && map.stop()==-1,"follow First Post");
            });
        }
        server(()->check(!FirstPost.read(user()).heard(f),"greeting set a page"));
        pick(0);picture(label+"_night");leave();
        server(()->check(FirstPost.read(user()).heard(f),"interview missing "+f));
    }
    private void page(PostHouse h){
        int i=h.ordinal();
        var a=RelayHand.get(i*2+1);
        var b=a.other();
        int side=i%2+1;
        approach(h,true);
        look(h,"press",14,3.194,-9,14,3,0);
        look(h,"trough",-14,3.427,-9,-14,3,0);
        look(h,"horse",-21,3.268,-5,-17,2.71,1);
        hear(a,i==0);
        server(()->{
            use(h,side);
            use(h,0);
            check(FirstPost.read(user()).proof(h)==0,"one witness");
            check(MarinerRoute.POST.suggest(FirstPost.read(user()).ink())==b.id()-1,"find the other witness");
        });
        hear(b,false);
        server(()->{
            use(h,0);
            check(!FirstPost.read(user()).printed(h),"nothing on the press");
            use(h,3-side);
            check(FirstPost.read(user()).proof(h)==3-side,"test proof");
        });
        look(h,"firstproof",14,2.839,-8,14,3.036,-1);
        server(()->{
            use(h,side);
            check(FirstPost.read(user()).proof(h)==side,"change the headline");
            int xp=user().totalExperience;
            use(h,0);
            var gift=FirstPost.read(user());
            check(gift.count()==i+1 && gift.printed(h),"printed page "+i);
            check(user().totalExperience==xp+(i==3?180:55),"payment for page "+i);
            // If the book reached the selected slot, put it away.
            var bag=user().getInventory();
            for(int j=0;j<9;j++)if(bag.getItem(j).isEmpty()){bag.setSelectedSlot(j);break;}
            use(h,3-side);use(h,0);
            check(gift.equals(FirstPost.read(user())) && user().totalExperience==xp+(i==3?180:55),"repeated payment");
        });
        client.waitFor(mc->FirstPost.read(mc.player).printed(h),92);
        look(h,"news",14,3.638,-10,14,3.606,-2);
        meet(b.name(),"return_"+i,c->c.relay()==b);
        leave();
        meet(a.name(),"issued_"+i,c->c.relay()==a);
        leave();
        System.out.println("FIRST POST printed "+h+" choice "+side+" "+h.horse);
    }
    private SectMember onRoll(UUID id){return (SectMember)level.getEntity(id);}
    private boolean space(Vec3 v,SectMember actor){
        var area=actor.getBoundingBox().move(v.subtract(actor.position()));
        return level.noCollision(actor,area) && !level.noCollision(actor,area.move(0,-.123,0)) &&
            !level.containsAnyLiquid(area);
    }
    private int find(int pages){
        var p=user();
        for(int j=0;j<36;j++){
            var stack=p.getInventory().getItem(j);
            if(MorningEdition.own(FirstPost.read(p),stack) &&
                stack.get(DataComponents.WRITTEN_BOOK_CONTENT).pages().size()==pages)return j;
        }
        throw new AssertionError("missing edition "+pages);
    }
    private boolean openStage(Vec3 eye,Vec3 reader,Vec3 friend){
        var box=new AABB(reader,friend).minmax(new AABB(eye,eye)).inflate(1.68,.01,1.68);
        var space=new AABB(box.minX,reader.y+.11,box.minZ,box.maxX,reader.y+3.42,box.maxZ);
        return level.noCollision(null,space);
    }
    private void giveToFriend(BlockPos gate){
        var p=user();
        p.setGameMode(GameType.SURVIVAL);
        var bag=p.getInventory();
        int slot=find(10);
        check(slot<9 && bag.countItem(Items.WRITTEN_BOOK)==1,"first book in hand");
        bag.setSelectedSlot(slot);
        var group=level.getEntitiesOfClass(SectMember.class,new AABB(gate).inflate(77,23,77),
            a->a.address()==gate.asLong() && a.isAlive() && a.duty()==SectDuty.DRILL &&
                a.matchStart()==0 && !a.inCircle() && a.speechEnd()<=level.getGameTime());
        // Prefer a pupil already standing in the open. If the whole
        // class is close to the colonnade, stage the reading a few
        // blocks away on the very same floor of the practice yard.
        for(int offset:new int[]{0,3,-3,5,-5,8,-8})for(var a:group)for(var side:Direction.Plane.HORIZONTAL){
            var here=a.position().add(side.getStepX()*offset,0,side.getStepZ()*offset);
            var beside=here.add(side.getStepX()*2.43,0,side.getStepZ()*2.43);
            if(!space(here,a) || !space(beside,a))continue;
            var middle=here.lerp(beside,.5);
            for(int sign:new int[]{-1,1}){
                var eye=middle.add(side.getStepZ()*sign*4.291,0,-side.getStepX()*sign*4.291);
                if(!openStage(eye,here,beside))continue;
                var box=p.getBoundingBox().move(eye.subtract(p.position()));
                if(!level.noCollision(p,box) || level.noCollision(p,box.move(0,-.122,0)))continue;
                var mate=group.stream().filter(other->other!=a).min(java.util.Comparator.comparingDouble(other->
                    other.distanceToSqr(beside))).orElse(null);
                if(mate==null)continue;
                var near=level.getEntitiesOfClass(SectMember.class,AABB.ofSize(here,9,9,9),q->q!=a && q!=mate &&
                    q.isAlive() && q.resident() && q.distanceToSqr(here)<16);
                if(!near.isEmpty())continue;
                p.teleportTo(level,eye.x,eye.y,eye.z,Set.of(),side.getClockWise().toYRot(),3,false);
                p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
                // The test supplies a nearby classmate and one story's
                // affinity. The game selects the listener and their lines.
                a.snapTo(here.x,here.y,here.z,side.toYRot(),0);
                a.setDeltaMovement(Vec3.ZERO);
                mate.snapTo(beside.x,beside.y,beside.z,side.getOpposite().toYRot(),0);
                mate.setDeltaMovement(Vec3.ZERO);
                check(a.hasLineOfSight(mate) && p.hasLineOfSight(mate) && p.hasLineOfSight(a),"open yard");
                a.mobInteract(p,InteractionHand.MAIN_HAND);
                check(!a.readingNews() && FirstPost.read(p).notes()==0,"stranger refusal");
                Friendship.write(p,Friendship.of(p,a).share(Friendship.Part.STORY,8,Friendship.day(a),0));
                a.mobInteract(p,InteractionHand.MAIN_HAND);
                check(a.readingNews() && a.duty()==SectDuty.STUDY,"read the issue");
                var others=level.getEntitiesOfClass(SectMember.class,a.getBoundingBox().inflate(5),m->m!=a && m.readingNews());
                check(others.size()==1,"listener "+others);
                var b=others.getFirst();
                check(b==mate && b.duty()==SectDuty.LISTEN,"listen "+b.duty());
                check(FirstPost.read(p).notes()==0,"no immediate credit");
                a.mobInteract(p,InteractionHand.MAIN_HAND);
                check(FirstPost.read(p).notes()==0,"repeated click");
                centre=a.position().lerp(b.position(),.5);
                var axis=b.position().subtract(a.position()).normalize();
                rightX=axis.z*sign;
                rightZ=-axis.x*sign;
                pupil=a.getUUID();peer=b.getUUID();
                before=a.friends().affinity(b.person());mateBefore=b.friends().affinity(a.person());
                student=a.person().nameIn(a.campus());
                p.sendOverlayMessage(Component.empty());
                return;
            }
        }
        throw new AssertionError("no readers in the practice yard "+group.size());
    }

    private void classVisit(){
        time(2513);
        var upper=new SchoolCourtPiece(new BlockPos(1600,184,56),Direction.EAST,"ember",-15);
        var campus=SchoolCourtPiece.campus(upper,-6);
        var gate=campus.localPosition(0,1,0);
        server(()->{
            user().teleportTo(level,gate.getX()+.5,gate.getY()+22,gate.getZ()+.5,Set.of(),0,46,false);
            terrain(campus.getBoundingBox(),gate.getY()-7,Blocks.GRASS_BLOCK);
            place(campus);
        });
        client.waitFor(mc->mc.level.hasChunkAt(gate) && mc.level.getBlockState(gate.below()).isSolid(),420);
        client.waitTicks(72);
        server(()->giveToFriend(gate));
        var slot=world.getServer().computeOnServer(s->find(10));
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(slot));
        client.waitFor(mc->mc.level.getEntity(pupil) instanceof SectMember a && a.pages()>0 &&
            mc.level.getEntity(peer) instanceof SectMember b && a.pages()==-b.pages(),25);
        boolean hidden=client.computeOnClient(mc->mc.gui.hud.isHidden());
        if(hidden)client.runOnClient(mc->{mc.gui.hud.getChat().clearMessages(false);mc.gui.hud.toggle();});
        double x=centre.x-.5,y=centre.y-169,z=centre.z-.5;
        try{roll("reading",135,(j,t)->{
            double u=j/134.,r=4.291-.319*sin(u*PI),q=.361*(1-2*u);
            angle(t,x+r*rightX-rightZ*q,y+1.638,z+r*rightZ+rightX*q,x,y+1.508,z);
            var a=onRoll(pupil);var b=onRoll(peer);
            if(j==14)check(a.readingNews() && b.readingNews(),"reading interrupted");
            if(j==47)check(a.speechEnd()>t && a.words().getString().equals(
                MorningEdition.remark(FirstPost.read(user()),SchoolDish.EMBER)),"the lead");
            if(j==112)check(b.speechEnd()>t && b.words().getString().equals(
                MorningEdition.comment(b.person())),"the reply");
        });}finally{if(hidden)client.runOnClient(mc->mc.gui.hud.toggle());}
        client.waitTicks(29);
        server(()->{
            var a=onRoll(pupil);var b=onRoll(peer);var p=user();
            after=a.friends().affinity(b.person());mateAfter=b.friends().affinity(a.person());
            check(after==min(100,before+2) && mateAfter==min(100,mateBefore+2),"reading together");
            check(Friendship.of(p,a).affinity()==11 && !a.readingNews() && !b.readingNews() && a.pages()==0 && b.pages()==0,"free for class");
            edition=FirstPost.read(p);
            check(edition.notes()==1 && edition.reader(0).equals(student),"letter signed "+student);
            check(find(10)==slot,"preserve the first run");
            p.setGameMode(GameType.SPECTATOR);
        });
    }
    private void saved(){
        var p=user();
        check(edition.equals(FirstPost.read(p)) && edition.count()==4 && edition.notes()==1,"four pressed pages");
        check(p.totalExperience==345,"single payment "+p.totalExperience);
        check(p.getInventory().countItem(Items.WRITTEN_BOOK)==2 && find(10)!=find(11),"separate runs");
        check(p.getInventory().countItem(Items.BOOK)==0,"paper charged");
        var mark=MarinerChart.pin(LanternRegister.letters(p));
        check(mark!=null && mark.route()==MarinerRoute.POST && mark.stop()==-1,"press pin");
    }
    private void reprint(){
        approach(PostHouse.SUN,false);
        var a=RelayHand.get(1);
        meet(a.name(),"postbag",c->c.relay()==a);
        pick(3);picture("from_school");leave();
        server(()->{
            var p=user();
            var bag=p.getInventory();
            check(bag.getItem(8).isEmpty(),"hand");
            bag.setItem(8,new ItemStack(Items.BOOK));
            bag.setSelectedSlot(8);
            use(PostHouse.SUN,0);
            saved();
            p.setGameMode(GameType.SURVIVAL);
            int index=find(11);
            check(index<9,"fresh copy in hand");
            bag.setSelectedSlot(index);
        });
        int index=world.getServer().computeOnServer(s->find(11));
        client.waitFor(mc->FirstPost.read(mc.player).notes()==1 && MorningEdition.own(
            FirstPost.read(mc.player),mc.player.getInventory().getItem(index)),160);
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(index));
        client.waitTicks(6);
        client.runOnClient(mc->mc.gameMode.useItem(mc.player,InteractionHand.MAIN_HAND));
        client.waitForScreen(BookViewScreen.class);
        for(int j=0;j<11;j++){
            int page=j;
            client.runOnClient(mc->{
                var content=mc.player.getMainHandItem().get(DataComponents.WRITTEN_BOOK_CONTENT);
                var lines=content.pages().get(page).raw();
                check(mc.font.split(lines,114).size()<=14,"book page too long "+page+" "+lines.getString());
                if(page==10)check(lines.getString().contains(student),"missing byline");
                ((BookViewScreen)mc.gui.screen()).setPage(page);
            });
            picture("post_page"+j);
        }
        client.runOnClient(mc->mc.gui.setScreen(null));
        server(()->user().setGameMode(GameType.SPECTATOR));
    }

    @Override protected void record(){
        time(2200);
        for(var h:PostHouse.ALL)page(h);
        classVisit();
        reprint();
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var next=save.open()){
            client.waitFor(mc->mc.player!=null && FirstPost.read(mc.player).notes()==1,430);
            next.getServer().runOnServer(s->{
                level=s.overworld();
                saved();
                user().teleportTo(level,centre.x,centre.y+4,centre.z,Set.of(),0,57,false);
            });
            next.getServer().waitFor(s->onRoll(pupil)!=null && onRoll(peer)!=null,390);
            next.getServer().runOnServer(s->{
                var a=onRoll(pupil);var b=onRoll(peer);
                check(!a.readingNews() && !b.readingNews(),"reading released");
                check(a.friends().affinity(b.person())==after && b.friends().affinity(a.person())==mateAfter
                    && Friendship.of(user(),a).affinity()==11,"memory after school reload");
                System.out.println("FIRST POST 8 witnesses, 4 headlines and 345 experience, signed by "+
                    student+" in a second printing. Friendship "+before+" to "+after+", "+mateBefore+" to "+mateAfter);
            });
        }
    }
}
