package dev.wildercord.world.sites;

import dev.wildercord.world.sites.oathhold.*;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

import static dev.wildercord.world.sites.oathhold.ReaderCard.*;

/** The visitor takes a wrong book to the pilot, compares the two
 * romances at the counter, finishes in a different order and reads
 * the entire bound copy. No commands grant loans or progress. */
public class FirstReaderTest extends BookClubTest {
    private int xp;
    protected Ending ending(){return Ending.BUTTON;}
    private String result(){return ending()==Ending.BUTTON?"moon":"wheels";}
    private void path(int id,String tag,int... choices){
        var f=FeatherFolk.get(id);
        meet(f.name(),tag,a->a.atFairDesk()==f);
        for(int i=0;i<choices.length;i++){
            pick(choices[i]);
            picture(tag+"_"+i);
        }
        leave();
    }
    private void loan(int row,Loan stage,int earned){
        server(()->{
            check(FirstReader.card(user()).loan(row)==stage,"expected "+stage+" got "+FirstReader.card(user()));
            check(user().totalExperience-xp==earned,"award while "+stage+" "+(user().totalExperience-xp));
        });
        client.waitFor(mc->FirstReader.card(mc.player).loan(row)==stage,80);
    }
    private int edition(){
        var p=user();
        check(p.totalExperience-xp==330 && p.getInventory().countItem(Items.WRITTEN_BOOK)==1,"one copy and one payment "+(p.totalExperience-xp));
        check(FirstReader.card(p).ending()==ending(),"personal copy");
        for(int i=0;i<36;i++){
            var c=p.getInventory().getItem(i).get(DataComponents.WRITTEN_BOOK_CONTENT);
            if(c==null || !BlueBinding.TITLE.equals(c.title().raw()))continue;
            check(c.pages().size()==11 && c.pages().getFirst().raw().getString().contains(p.getGameProfile().name()),"byline");
            String end=c.pages().get(9).raw().getString();
            check(end.contains(ending()==Ending.BUTTON?"button off":"turn driving"),"wrong last line "+end);
            return i;
        }
        throw new AssertionError("where is the fair copy?");
    }
    private void read(){
        int index=world.getServer().computeOnServer(s->edition());
        server(()->{
            var p=user();
            p.setGameMode(GameType.SURVIVAL);
            check(index<9,"hotbar");
            p.getInventory().setSelectedSlot(index);
        });
        client.waitFor(mc->FirstReader.card(mc.player).ending()==ending() &&
            mc.player.getInventory().getItem(index).is(Items.WRITTEN_BOOK),116);
        client.runOnClient(mc->mc.player.getInventory().setSelectedSlot(index));
        client.waitTicks(6);
        client.runOnClient(mc->mc.gameMode.useItem(mc.player,InteractionHand.MAIN_HAND));
        client.waitForScreen(BookViewScreen.class);
        for(int i=0;i<11;i++){
            int page=i;
            client.runOnClient(mc->{
                var content=mc.player.getMainHandItem().get(DataComponents.WRITTEN_BOOK_CONTENT);
                var lines=content.pages().get(page).raw();
                check(mc.font.split(lines,114).size()<=14,"book page too long "+page+" "+lines.getString());
                ((BookViewScreen)mc.gui.screen()).setPage(page);
            });
            picture(result()+"_leaf"+i);
        }
        client.runOnClient(mc->mc.gui.setScreen(null));
        server(()->user().setGameMode(GameType.SPECTATOR));
    }
    @Override protected void record(){
        ready();
        server(()->xp=user().totalExperience);
        view("short",479.53,2.62,-264.58,479.5,3.92,-254.5);
        view("lamp",481.217,2.841,-263.766,481,3.045,-260.535);
        view("sail",481.639,2.804,-248.285,481,3.097,-251.513);
        path(2,"names",2);
        page(13,"listen",0);
        loan(1,Loan.ASKED,0);
        path(7,"roof",2,1,0);
        loan(1,Loan.SECOND,0);
        path(13,"fog",2,0);
        loan(1,Loan.RETURNED,0);
        path(7,"map",2,0,0);
        loan(1,Loan.FIRST,0);
        page(11,"palm",0);
        page(15,"watch",0);
        path(5,"compare",2,0,1,0);
        loan(0,Loan.SECOND,0);
        path(9,"music",2,1,0);
        loan(2,Loan.SECOND,0);
        path(15,"walk",2,0);
        loan(2,Loan.LOVED,65);
        path(13,"bells",2,0);
        loan(1,Loan.LOVED,130);
        path(11,"oven",2,0);
        loan(0,Loan.LOVED,195);
        path(11,"later",2);
        path(7,"chart",2);
        loan(0,Loan.LOVED,195);
        time(12030);
        view("boots",484.079,2.48,-277.429,481.616,2.188,-275.962);
        view("soundings",483.68,1.794,-265.553,481.62,1.974,-265.097);
        view("rhythm",483.98,2.418,-246.84,481.773,2.013,-245.874);
        path(1,"end",2,ending()==Ending.BUTTON?0:1);
        path(2,"reply",2);
        path(1,"last",2);
        read();
        server(()->System.out.println("BOOKFAIR "+ending()+" 330 XP, revisit and 11 pages"));
    }
    @Override protected void afterClose(TestWorldSave save){
        try(var again=save.open()){
            client.waitFor(mc->mc.player!=null && FirstReader.card(mc.player).ending()==ending(),406);
            var host=again.getServer();
            host.runOnServer(s->{
                level=s.overworld();edition();
                System.out.println("BOOKFAIR "+ending()+" still in the pack and three readers kept their books");
            });
        }
    }
}
