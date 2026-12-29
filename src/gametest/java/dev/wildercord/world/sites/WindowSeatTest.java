package dev.wildercord.world.sites;

import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.sites.oathhold.*;
import java.util.HashMap;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.AABB;
import static java.lang.Math.*;

/** Same streets as TownhouseDoorsTest. Verify the actual pavement
 * under the customers, stop a conversation, bring both a poor and a
 * good idea back and check the two personal rates after a restart. */
public class WindowSeatTest extends FourTradesTest {
    private final HashMap<Integer,UUID> faces=new HashMap<>();
    private int steps,xp;

    @Override protected int distance(){return 9;}
    @Override protected int delay(boolean first){return first?91:13;}
    private static SillFolk atWindow(int id){return SillFolk.get(3*(id/2)+1+id%2);}
    private OathholdCitizen find(SillFolk f){
        return (OathholdCitizen)level.getEntity(faces.get(f.id()));
    }
    private void census(SillFolk f,boolean walk){
        var p=f.post();
        var pos=new BlockPos(p.lx(),170,p.lz());
        var near=new AABB(pos).inflate(10,4,10);
        var found=level.getEntitiesOfClass(OathholdCitizen.class,near,a->a.atSill()==f);
        check(found.size()==1,f.name()+" count "+found.size());
        var a=found.getFirst();
        check(faces.computeIfAbsent(f.id(),n->a.getUUID()).equals(a.getUUID()),"lost "+f.name());
        check(a.getName().getString().contains(f.name()) && pos.equals(a.workplace()),"post "+f);
        if(!walk)return;
        for(int j=0;j<2*f.trip();j+=3){
            var q=f.step(j);
            double x=p.lx()+.5+q.dx(),z=p.lz()+.5+q.dz();
            var box=new AABB(x-.312,170.014,z-.312,x+.312,171.967,z+.312);
            check(level.noCollision(box) && !level.noCollision(box.move(0,-.139,0)),
                f.name()+" visit "+j+" at "+x+" "+z);
            steps++;
        }
    }
    private void ward(String title,int x0,int z0,int x1,int z1,int n){
        street(title,x0,z0,x1,z1,true);
        time(3430);
        double x=(x0+x1)*.5,z=(z0+z1)*.5;
        view("above",x+1,68,z-8,x,0,z);
        client.waitFor(mc->Playbill.watching(mc.player)!=null,371);
        server(()->{
            int before=faces.size();
            for(var f:SillFolk.ALL){
                var h=f.shop();
                if(h.cx()>=x0 && h.cx()<=x1 && h.cz()>=z0 && h.cz()<=z1)census(f,true);
            }
            check(faces.size()==before+n,"roll "+title+" "+faces.size());
            System.out.println("SILLS "+title+" "+n+" residents, "+steps+" steps so far");
        });
    }
    private void lit(OpenHouses h){
        var key=new BlockPos(h.x(-3),172,h.z(0));
        client.waitFor(mc->mc.level.hasChunkAt(key),271);
        if(client.computeOnClient(mc->mc.level.getBrightness(LightLayer.BLOCK,key)<12)){
            // The fixture rebuilds a whole ward in one tick. If the
            // initial chunk was sent before the light update, request
            // the actual lighting data again before photographing it.
            server(()->{
                var engine=level.getChunkSource().getLightEngine();
                System.out.println("SILLS light at "+key+" server "+level.getBrightness(LightLayer.BLOCK,key));
                engine.checkBlock(key.above());
                engine.checkBlock(key);
            });
            world.getServer().waitFor(s->level.getBrightness(LightLayer.BLOCK,key)>=12,233);
            server(()->{
                var engine=level.getChunkSource().getLightEngine();
                for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++){
                    var chunk=level.getChunkAt(key.offset(dx*16,0,dz*16));
                    user().connection.send(new net.minecraft.network.protocol.game.ClientboundLightUpdatePacket(
                        chunk.getPos(),engine,null,null));
                }
            });
        }
        client.waitFor(mc->mc.level.getBrightness(LightLayer.BLOCK,key)>=12,267);
    }
    private void work(int id,String tag){
        var f=atWindow(id);
        var h=f.shop();
        view(tag+"_entry",h.east(-1.96)-.5,2.62,h.south(4.326)-.5,h.east(-2.82)-.5,3.182,h.south(-.043)-.5);
        lit(h);
        loaded(h.x(-3),1,h.z(0));
        world.getServer().waitFor(s->{
            long t=level.getGameTime();
            return find(f)!=null && find(f).lighting() && f.attention(t)==0 && f.attention(t+35)==0;
        },271);
        view(tag+"_work",h.east(-2.804)-.5,2.625,h.south(1.836)-.5,h.east(-3.105)-.5,2.489,h.south(-1.032)-.5);
        view(tag+"_hands",h.east(-4.056)-.5,2.591,h.south(1.316)-.5,h.east(-3.116)-.5,2.423,h.south(-.899)-.5);
    }
    private void walk(int x,int z){
        time(2830);
        view("morning",x+.53-10,2.62,z+.42,x+.5,3.92,z+.5);
        loaded(x,0,z);
        view("street",x+.53-10,2.62,z+.42,x+.5,3.92,z+.5);
        view("return",x+.37+10,2.62,z+.54,x+.5,3.41,z+.5);
        time(14248);
        view("night",x+.53-10,2.62,z+.42,x+.5,3.92,z+.5);
        time(7708);
    }
    private void call(SillFolk visitor){
        var h=visitor.shop();
        view("pavement",h.east(-5.868)-.5,2.617,h.south(3.506)-.5,h.east(-3)-.5,2.76,h.south(.081)-.5);
        lit(h);
        boolean hidden=client.computeOnClient(mc->mc.gui.hud.isHidden());
        if(hidden)client.runOnClient(mc->mc.gui.hud.toggle());
        try{
            var maker=visitor.friend(0);
            world.getServer().waitFor(s->{
                long t=level.getGameTime();
                return visitor.phase(t)>=9 && visitor.phase(t)<16 && visitor.together(find(visitor),t)
                    && maker.together(find(maker),t);
            },681);
            picture("customer");
            world.getServer().waitFor(s->{
                long t=level.getGameTime();
                return visitor.phase(t)>=43 && visitor.phase(t)<54 && maker.together(find(maker),t);
            },91);
            picture("answer");
            server(()->check(abs(find(visitor).distanceTo(find(maker))-2.181)<.184,"counter gap"));
        }finally{
            if(hidden)client.runOnClient(mc->mc.gui.hud.toggle());
        }
        double start=world.getServer().computeOnServer(s->find(visitor).getX());
        world.getServer().waitFor(s->find(visitor).getX()>start+6.1,302);
        view("crossing",h.east(-3)-.5+11.416,2.588,h.south(2.87)-.5,h.east(-3)-.5+8.035,2.021,h.south(2)-.5);
    }
    private void listen(SillFolk f,String tag,int expected,int... menu){
        meet(f.name(),tag,a->a.atSill()==f);
        server(()->{
            long t=level.getGameTime();
            var a=find(f);
            check(FolkTalk.listening(user(),a) && !a.lighting(),"listening "+f.name());
            check(!f.together(a,t),"paused "+f.name());
            if(f.buyer())for(int i=0;i<2;i++){
                var other=f.friend(i);
                check(!other.together(find(other),t),"trader should wait for "+f.name());
            }
        });
        for(int i=0;i<menu.length;i++){
            pick(menu[i]);
            picture(tag+"_"+i);
        }
        server(()->{
            check(SmallKindnesses.list(user()).page(f.pair())==expected,tag+" state "+SmallKindnesses.list(user()));
            level.getServer().getCommands().performPrefixedCommand(user().createCommandSourceStack(),"adventurer gifts");
        });
        client.waitFor(mc->SmallKindnesses.list(mc.player).page(f.pair())==expected,169);
        leave();
    }
    private void trade(SillFolk f,String tag,boolean completed){
        server(()->{
            var p=user();
            var a=find(f);
            var h=f.shop();
            p.setGameMode(GameType.SURVIVAL);
            p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            p.teleportTo(level,h.east(-3),170,h.south(1.239),Set.of(),h.north()?0:180,13,false);
            check(p.hasLineOfSight(a) && p.distanceTo(a)<2.877,"see over counter "+f.name());
            p.setShiftKeyDown(true);
            try{a.mobInteract(p,InteractionHand.MAIN_HAND);}
            finally{p.setShiftKeyDown(false);}
            check(p.containerMenu instanceof MerchantMenu && a.isTrading(),"trade "+f.name());
            var old=a.localOffers(OathholdQuests.rank(p));
            var list=a.getOffers();
            int change=completed?1:0;
            check(list.size()==old.size()+change,"stock "+list.size()+" vs "+old.size());
            if(completed){
                var sample=list.getFirst().getResult();
                check(sample.has(DataComponents.LORE) && sample.getHoverName().getString().contains(f.first()),"signed keepsake");
            }
            int savings=0;
            for(int i=0;i<old.size();i++){
                var base=old.get(i);
                var sale=list.get(i+change);
                var cost=base.getCostA();
                int off=cost.is(Items.EMERALD) && cost.getCount()>1?change:0;
                check(sale.getCostA().getCount()==cost.getCount()-off,"price "+f.name()+" "+i);
                check(ItemStack.matches(base.getResult(),sale.getResult()),"changed output "+i);
                savings+=off;
            }
            check((savings>0)==completed,"savings "+savings);
            System.out.println("SILLS "+f.name()+" "+savings+" reductions");
        });
        client.waitFor(mc->mc.player.containerMenu instanceof MerchantMenu,171);
        client.waitTicks(9);
        picture(tag);
        server(()->{user().closeContainer();user().setGameMode(GameType.SPECTATOR);});
        client.waitTicks(8);
    }
    private void finished(){
        var p=user();
        var book=SmallKindnesses.list(p);
        check(book.complete(3) && book.complete(30) && book.count()==2,"two favours "+book);
        check(p.totalExperience==xp+40,"XP "+p.totalExperience+" expected "+(xp+40));
        for(int id:new int[]{10,11,12,92,93})
            check(FolkTalk.book(p).find("window/"+id)!=0,"knows "+id);
    }
    private void wheel(int i,String label){
        var h=atWindow(i).shop();
        view(label,h.east(.758)-.5,3.132,h.south(4.381)-.5,h.east(-.097)-.5,3.976,h.south(1.604)-.5);
    }
    @Override protected void record(){
        ward("west",-96,-16,-17,63,6);
        server(()->{KindnessTrades.all();xp=user().totalExperience;});
        work(20,"smith");
        work(22,"cash");
        ward("lean",-208,112,-17,207,36);
        walk(-157,160);
        work(8,"horse");
        work(6,"box");
        var v=SillFolk.get(12);
        call(v);
        trade(v.friend(0),"before",false);
        listen(v,"esme",1,0);
        listen(v.friend(0),"valo",2,0);
        listen(v,"bird",4,0);
        server(()->check(user().totalExperience==xp,"reward for wrong idea"));
        listen(v.friend(1),"hua",3,0);
        listen(v,"knots",5,0,0);
        listen(v,"opening",5,0,0);
        server(()->check(user().totalExperience==xp+20,"paid once"));
        trade(v.friend(0),"valos_music",true);
        trade(v.friend(1),"huas_cloth",true);
        wheel(6,"first");
        wheel(7,"second");
        ward("east",16,-16,207,79,36);
        work(41,"map");
        work(33,"fish");
        ward("beams",48,80,207,207,54);
        work(62,"pestle");
        work(60,"thread");
        work(61,"dough");
        walk(152,128);
        var cook=SillFolk.get(93);
        listen(cook,"nao",1,0);
        listen(cook.friend(1),"ari",3,0);
        listen(cook,"birthday",5,0,0);
        trade(cook.friend(1),"aris_cake",true);
        wheel(60,"button");
        server(()->{
            check(faces.size()==132 && steps>20000,"coverage "+faces.size()+" "+steps);
            finished();
            System.out.println("SILLS all 132, "+steps+" supported steps, 40 XP, two happy endings");
        });
        view("closing",144.3,2.719,128.027,153.344,4.087,127.981);
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && SmallKindnesses.list(mc.player).count()==2,526);
            var h=again.getServer();
            h.runOnServer(s->level=s.overworld());
            h.waitFor(s->find(SillFolk.get(93))!=null && find(SillFolk.get(91))!=null,523);
            h.runOnServer(s->{
                finished();
                for(int id=91;id<=93;id++)census(SillFolk.get(id),false);
                System.out.println("SILLS two favours persisted with XP and both windows");
            });
            client.waitTicks(44);
            picture("saved_windows");
        }
    }
}
