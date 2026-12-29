package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import static java.lang.Math.*;

/** One uninterrupted turn of each lantern. The same four encounters
 * as the survival test, seen at eye level on the home street. */
public final class LightOnTheRoadTest extends FourLightsTest {
    @Override protected int fieldOfView(){return 48;}
    private void visit(int r,String tag){
        settle(r,tag);
        var l=GuildLane.ALL.get(14*r);
        time(12320+374*r);
        stand(l,11.7,-13,true);
        var key=client.getInput();
        try{
            key.holdKey(o->o.keyShift);
            client.waitFor(mc->mc.player.isShiftKeyDown() && mc.player.isHolding(Items.COMPASS),62);
            client.waitTicks(18);
            var book=client.computeOnClient(mc->GuildOrders.book(mc.player));
            check(book.rank(r)==1 && book.light()==r+1,"street order");
            roll(tag,117,(i,t)->{
                double w=.5-.5*cos(PI*i/116.);
                double a=11.712+2.432*w,b=-.362+.318*sin(w*PI);
                double back=-.683+.292*sin(PI*w);
                angle(t,l.east(a,b)-.5,2.283,l.south(a,b)-.5,
                    l.east(a+8.81,back)-.5,4.539,l.south(a+8.81,back)-.5);
            });
        }finally{key.releaseKey(o->o.keyShift);}
        server(()->user().setGameMode(GameType.SPECTATOR));
    }
    @Override protected void exposure(String title,int frame,long tick){
        if(frame%12!=0)return;
        client.runOnClient(mc->check(mc.player.isShiftKeyDown() && mc.player.isHolding(Items.COMPASS) &&
            !mc.player.isSpectator() && !mc.player.isInvisible() && GuildLight.lit(mc.player)!=0,
            "light with visitor "+title+" "+frame));
    }
    @Override protected void record(){
        visit(0,"bobbin");
        visit(1,"flint");
        visit(2,"aster");
        visit(3,"keel");
    }
    @Override protected void afterClose(TestWorldSave save){}
}
