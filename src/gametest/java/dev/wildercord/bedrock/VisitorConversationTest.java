package dev.wildercord.bedrock;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.platform.InputConstants;
import dev.wildercord.client.ConversationScreen;
import dev.wildercord.aura.world.AuraWorld;
import dev.wildercord.aura.world.OathboundHalberdierRules;
import dev.wildercord.folk.FolkTalk;
import dev.wildercord.world.dungeons.BuildingGallery;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdContent;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import java.util.ArrayList;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.Blocks;

/** Server-side visitor transport inside a real integrated world. These two
 * simulated listeners do not exercise a Geyser proxy or a physical controller. */
public final class VisitorConversationTest extends BuildingGallery {
    private static final class Visitor extends FakePlayer {
        final ArrayList<String> pages=new ArrayList<>();
        Visitor(ServerLevel level,String name,double x){
            this(level,new GameProfile(UUID.randomUUID(),name),x);
        }
        Visitor(ServerLevel level,GameProfile profile,double x){
            super(level,profile);
            snapTo(x,169,2.5,180,0);
        }
        @Override public void sendSystemMessage(Component message){
            if(pages!=null && message.getString().contains("/wc reply "))pages.add(message.getString());
        }
        String words(){return pages.getLast();}
        String ticket(){return words().split("/wc reply ")[1].split(" ")[0];}
        void command(String text){
            level().getServer().getCommands().performPrefixedCommand(createCommandSourceStack(),"wc "+text);
        }
        void choose(String ticket,int n){command("reply "+ticket+" "+n);}
    }

    private OathholdCitizen resident(Archetype role,int x,int z,int at){
        var actor=OathholdContent.CITIZEN.create(level,EntitySpawnReason.STRUCTURE);
        actor.configure(role,x,1,z,new BlockPos(at,169,0),4);
        actor.snapTo(at+.5,169,.5,0,0);
        actor.setNoAi(true);
        check(level.addFreshEntity(actor) && actor.personalVoice()!=null,"missing resident");
        return actor;
    }

    private void signals(Visitor guest){
        for(var kind:BedrockConversation.Material.values()){
            var id=net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.getKey(kind.sound());
            check(id!=null && id.getNamespace().equals("minecraft"),"unregistered fallback "+kind);
        }
        var knight=AuraWorld.OATHBOUND_HALBERDIER.create(level,EntitySpawnReason.STRUCTURE);
        knight.snapTo(.5,169,-2.5,0,0);
        knight.setNoAi(true);
        check(level.addFreshEntity(knight),"knight");
        check(BedrockVfxBridge.officerPackets(guest).isEmpty(),"idle knight warning");
        knight.startMove(level,OathboundHalberdierRules.SHADOWSTEP_THRUST,guest);
        var visible=BedrockVfxBridge.officerPackets(guest);
        check(!visible.isEmpty() && visible.size()<=12,"missing weapon at draw");
        var wall=new BlockPos(0,170,1);
        level.setBlock(wall,Blocks.STONE.defaultBlockState(),3);
        check(BedrockVfxBridge.officerPackets(guest).isEmpty(),"warning through a wall");
        level.setBlock(wall,Blocks.AIR.defaultBlockState(),3);
        knight.discard();
    }

    private OathholdCitizen tenant,baker;
    private Visitor a,b;
    private ServerPlayer visitor;
    private long offer(){
        client.waitForScreen(ConversationScreen.class);
        return client.computeOnClient(mc->((ConversationScreen)mc.gui.screen()).offer());
    }
    private void delayed(long old){
        client.runOnClient(mc->ClientPlayNetworking.send(new FolkTalk.Reply(old,0)));
        client.waitTicks(6);
    }
    private void switchWhileWalking(){
        // A real Java client, two independent simulated visitors and
        // two claimable residents. Keep the old offer open while walking.
        server(()->{
            visitor=level.getServer().getPlayerList().getPlayers().getFirst();
            visitor.setGameMode(GameType.SURVIVAL);
            visitor.teleportTo(level,1.5,169,2.5,java.util.Set.of(),180,0,false);
            visitor.resetFallDistance();
        });
        client.waitTicks(8);
        server(()->check(FolkTalk.greet(visitor,tenant),"Java greeting failed"));
        long first=offer();
        try{client.getInput().pressKey(InputConstants.KEY_APOSTROPHE);client.waitTicks(3);}
        finally{client.getInput().releaseKey(InputConstants.KEY_APOSTROPHE);}
        check(client.computeOnClient(mc->mc.gui.screen()==null),"could not walk away from the first menu");
        server(()->{
            check(FolkTalk.listening(visitor,tenant) && !FolkTalk.greet(a,tenant),"private visit lost while walking");
            check(FolkTalk.greet(visitor,baker) && FolkTalk.listening(visitor,baker),"could not switch speakers");
            // Same tick. No goal or timeout has had time to repair an
            // abandoned lock on the first resident's personal business.
            check(FolkTalk.greet(a,tenant),"first speaker never heard the visitor leave");
            check(!FolkTalk.greet(b,baker),"second visitor stole the fresh offer");
        });
        long next=offer();
        check(first!=next,"offer reused");
        delayed(first);
        check(next==offer(),"old reply replaced the live conversation");
        server(()->{
            check(FolkTalk.listening(visitor,baker) && FolkTalk.listening(a,tenant),"late close crossed visits");
            check(baker.hurtServer(level,level.damageSources().generic(),1),"injury rejected");
            check(!FolkTalk.listening(visitor,baker) && !FolkTalk.inConversation(visitor),"server retained injured speaker");
            check(!FolkTalk.greet(b,baker),"distressed baker admitted another visitor");
        });
        client.waitFor(mc->mc.gui.screen()==null,40);
        client.waitTicks(14);
        server(()->check(FolkTalk.greet(b,baker),"recovered speaker's old visitor lock remained"));
        delayed(next);
        server(()->{
            check(FolkTalk.listening(b,baker) && FolkTalk.listening(a,tenant),"stale answer consumed a different visit");
            a.choose(a.ticket(),0);
            b.choose(b.ticket(),0);
            check(!FolkTalk.inConversation(a) && !FolkTalk.inConversation(b),"dangling visitors");
            visitor.setGameMode(GameType.SPECTATOR);
            System.out.println("Visitor handover verified: same-tick release, injured speaker, two stale Java answers, independent guests");
        });
    }
    private void reconnect(){
        // Model quick re-entry on two connection objects. Neither
        // simulated visitor registers a duplicate name in PlayerList.
        var back=new Visitor(level,a.getGameProfile(),.5);
        check(FolkTalk.greet(a,tenant) && FolkTalk.greet(back,tenant),"rejoining visitor refused");
        check(!FolkTalk.listening(a,tenant) && FolkTalk.listening(back,tenant),"two sessions for the same guest");
        a.choose(a.ticket(),0);
        check(!FolkTalk.greet(b,tenant),"old disconnect released the returning guest's seat");
        back.choose(back.ticket(),1);
        check(back.words().contains("When can I find you?"),"rejoined guest lost their first reply");
        back.choose(back.ticket(),0);
        check(FolkTalk.greet(b,tenant),"returning guest could not release the seat");
        b.choose(b.ticket(),0);
        System.out.println("Visitor reconnect verified with simulated old and new connection objects");
    }
    @Override protected void record(){
        square("visitors",9);
        server(()->{
            tenant=resident(Archetype.TOWNSFOLK,643,-943,0);
            baker=resident(Archetype.BAKER_COOK,652,-949,3);
            a=new Visitor(level,"SageVisitor",.5);
            b=new Visitor(level,"CoveVisitor",3.5);
            check(FolkTalk.greet(a,tenant) && a.pages.size()==1 && b.pages.isEmpty(),"greeting delivery");
            check(!FolkTalk.greet(b,tenant),"claimed somebody else's private visit");
            check(FolkTalk.greet(b,baker) && b.pages.size()==1,"parallel teller");
            check(a.words().contains("How's your day?"),"missing personal choices "+a.words());
            String one=a.ticket(),two=b.ticket();
            b.choose(one,1);
            check(b.pages.size()==1 && b.ticket().equals(two) && FolkTalk.listening(b,baker),"foreign ticket");
            a.command("talk");
            check(a.pages.size()==2 && one.equals(a.ticket()),"resume changed turn");
            a.choose(one,1);
            check(a.pages.size()==3 && !a.ticket().equals(one) && a.words().contains("When can I find you?"),
                "did not follow the actual resident branch");
            a.choose(one,1);
            check(a.pages.size()==3,"replay accepted");
            a.choose(a.ticket(),0);
            check(!FolkTalk.inConversation(a) && FolkTalk.inConversation(b),"leave crossed visitors");
            check(FolkTalk.greet(a,tenant),"could not return");
            var wall=new BlockPos(0,170,1);
            level.setBlock(wall,Blocks.STONE.defaultBlockState(),3);
            a.choose(a.ticket(),1);
            check(!FolkTalk.listening(a,tenant) && a.pages.size()==4,"answered through wall");
            level.setBlock(wall,Blocks.AIR.defaultBlockState(),3);
            check(FolkTalk.greet(a,tenant),"speaker stayed occupied");
            a.snapTo(.5,169,9.5,180,0);
            a.choose(a.ticket(),1);
            check(!FolkTalk.listening(a,tenant) && a.pages.size()==5,"answered after leaving");
            check(FolkTalk.greet(b,tenant) && !FolkTalk.listening(b,baker),"switch retained previous speaker");
            b.choose(two,1);
            check(b.pages.size()==2 && FolkTalk.listening(b,tenant),"previous speaker replay");
            b.choose(b.ticket(),0);
            check(!FolkTalk.inConversation(b),"did not leave second visit");
            a.snapTo(.5,169,2.5,180,0);
            signals(a);
            System.out.println("Visitor fallback verified in a Java test world with two simulated visitors");
        });
        switchWhileWalking();
        server(this::reconnect);
    }
}
