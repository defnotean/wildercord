package dev.wildercord.client;

import dev.wildercord.folk.ConversationEnd;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.wildlife.SakuraVillager;
import dev.wildercord.wildlife.ShrineCatContent;
import dev.wildercord.world.sites.CrewWalkTest;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.GameType;

/** Order the introduction before the add-entity packet, as happens
 * on crossing into tracking range. Exercise one real audience, then
 * replay packet orderings without granting any transaction. */
public final class SpeakerArrivalTest extends CrewWalkTest {
    private SakuraVillager host;
    private int id;

    private void prepare(){
        host=ShrineCatContent.SAKURA_VILLAGER.create(level,EntitySpawnReason.STRUCTURE);
        check(host!=null,"tea master");
        host.configure(SakuraVillager.TEA_MASTER);
        host.setPersistenceRequired();
        host.snapTo(.5,169,-1.43,0,0);
        id=host.getId();
    }
    private void add(){
        check(level.addFreshEntity(host),"could not track speaker");
    }
    private void send(long offer,boolean first){
        ServerPlayNetworking.send(user(),new FolkTalk.Say(id,offer,first,Component.literal("Tea counter"),
            Component.literal("We have time for another cup."),List.of(Component.literal("Thank you.")),0));
    }
    private void expectClear(){
        client.runOnClient(mc->check(mc.gui.screen()==null,"a late page reclaimed focus"));
    }
    private void clear(){
        server(()->host.discard());
        client.waitFor(mc->mc.level.getEntity(id)==null,60);
    }
    private void late(long number,int delay,boolean first,boolean revoke,boolean opens){
        server(()->{
            prepare();send(number,first);
            if(revoke)ServerPlayNetworking.send(user(),
                new ConversationEnd(user().getUUID(),host.getUUID(),id,number));
        });
        client.waitTicks(delay);
        expectClear();
        server(this::add);
        client.waitFor(mc->mc.level.getEntity(id)!=null,60);
        if(opens){
            client.waitFor(mc->mc.gui.screen() instanceof ConversationScreen c && c.offer()==number
                && c.speakerId()==id && c.answerCount()==1,40);
            client.runOnClient(mc->mc.gui.screen().onClose());
        }
        client.waitTicks(13);
        expectClear();
        server(()->check(!FolkTalk.inConversation(user()),"unoffered page created an audience"));
        System.out.println("ARRIVAL delay="+delay+" first="+first+" revoke="+revoke+" opened="+opens);
        clear();
    }
    @Override protected void record(){
        square("arrival",12);
        server(()->{
            user().setGameMode(GameType.SURVIVAL);
            user().teleportTo(level,.5,169,2.13,Set.<Relative>of(),180,6,false);
        });
        client.waitFor(mc->mc.player!=null && mc.player.onGround() && !mc.player.isSpectator()
            && mc.player.getY()==169 && mc.gui.screen()==null,180);
        server(()->{
            prepare();
            check(FolkTalk.greet(user(),host),"server refused first greeting");
            add();
            check(FolkTalk.listening(user(),host),"server lost the actor");
        });
        client.waitFor(mc->mc.gui.screen() instanceof ConversationScreen c &&
            c.speakerId()==id && c.answerCount()>0,64);
        picture("tea_master_arrives");
        server(()->check(FolkTalk.inConversation(user()),"live page has no matching audience"));
        client.runOnClient(mc->mc.gui.screen().onClose());
        world.getServer().waitFor(s->!FolkTalk.inConversation(user()),44);
        client.waitTicks(12);
        expectClear();
        clear();

        late(5101,2,true,false,true);
        late(5102,2,true,true,false);
        late(5103,2,false,false,false);
        late(5104,15,true,false,false);
        server(()->user().setGameMode(GameType.SPECTATOR));
    }
    @Override protected void afterClose(TestWorldSave save){}
}
