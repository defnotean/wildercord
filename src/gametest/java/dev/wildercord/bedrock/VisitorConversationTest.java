package dev.wildercord.bedrock;

import com.mojang.authlib.GameProfile;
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
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.Blocks;

/** Server-side visitor transport inside a real integrated world. These two
 * simulated listeners do not exercise a Geyser proxy or a physical controller. */
public final class VisitorConversationTest extends BuildingGallery {
    private static final class Visitor extends FakePlayer {
        final ArrayList<String> pages=new ArrayList<>();
        Visitor(ServerLevel level,String name,double x){
            super(level,new GameProfile(UUID.randomUUID(),name));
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

    @Override protected void record(){
        square("visitors",9);
        server(()->{
            var tenant=resident(Archetype.TOWNSFOLK,643,-943,0);
            var baker=resident(Archetype.BAKER_COOK,652,-949,3);
            var a=new Visitor(level,"SageVisitor",.5);
            var b=new Visitor(level,"CoveVisitor",3.5);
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
    }
}
