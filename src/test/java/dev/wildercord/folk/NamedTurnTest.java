package dev.wildercord.folk;

import io.netty.buffer.Unpooled;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityTypes;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NamedTurnTest {
    private static final UUID CONTACT=new UUID(1,7),OTHER=new UUID(2,8),CAPTAIN=new UUID(3,9);
    private static final Component NAME=Component.literal("Florian Fenn"),POST=Component.literal("Rigger");
    @BeforeAll static void bootstrap(){
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }

    private NamedTurn.Scene deliver(Component script){
        var registry=RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        var b=new RegistryFriendlyByteBuf(Unpooled.buffer(),registry);
        try{
            var command=new FolkTalk.Say(44,815L,true,POST,script,List.of(Component.literal("Tell me more.")),0);
            FolkTalk.Say.CODEC.encode(b,command);
            var message=FolkTalk.Say.CODEC.decode(b);
            assertEquals(44,message.id());
            assertEquals(815L,message.offer());
            assertEquals(command.answers(),message.answers());
            assertEquals(script.getString(),message.words().getString());
            assertFalse(b.isReadable());
            return NamedTurn.scene(CONTACT,NAME,message.place(),message.words());
        }finally{b.release();}
    }

    @Test void oneSpeakerCanBeHeardThroughADifferentPersonsVisit(){
        var scene=deliver(NamedTurn.line(EntityTypes.VILLAGER,CAPTAIN,"Bram Harker","Bram","Mind the knot."));
        assertEquals("Bram Harker",scene.name().getString());
        assertEquals("Mind the knot.",scene.words().getString());
        assertEquals("Florian Fenn   ·   Rigger",scene.place().getString());
        assertEquals(CAPTAIN,scene.turns().getFirst().actor());
        var own=deliver(NamedTurn.line(EntityTypes.VILLAGER,CONTACT,"Florian Fenn","Florian","My turn."));
        assertEquals(POST,own.place());
    }

    @Test void historiesKeepTheSpeakersAndTheirExactOrderThroughTheLivePacketCodec(){
        var script=NamedTurn.join(
            NamedTurn.line(EntityTypes.VILLAGER,OTHER,"Roran Fenn","Roran","Leave me some rope."),
            NamedTurn.line(EntityTypes.VILLAGER,CAPTAIN,"Bram Harker","Bram","How much?"),
            NamedTurn.line(EntityTypes.VILLAGER,OTHER,"Roran Fenn","Roran","Two turns."),
            Component.literal("Hold this end."));
        var scene=deliver(script);
        assertEquals(NAME,scene.name());
        assertEquals(POST,scene.place());
        assertEquals("Roran · Leave me some rope.\nBram · How much?\nRoran · Two turns.\nHold this end.",
            scene.words().getString());
        assertEquals(List.of(OTHER,CAPTAIN,OTHER,CONTACT),scene.turns().stream().map(NamedTurn::actor).toList());
        assertEquals(List.of("Roran Fenn","Bram Harker","Roran Fenn","Florian Fenn"),
            scene.turns().stream().map(t->t.name().getString()).toList());
        assertEquals(List.of("Leave me some rope.","How much?","Two turns.","Hold this end."),
            scene.turns().stream().map(t->t.words().getString()).toList());
    }
    @Test void arbitraryNamesInInstructionsDoNotCreateAPretendSpeaker(){
        var label=Component.empty().append(Component.literal("Bram · ").withColor(0xFAD193)).append("Look for the last step.");
        var scene=deliver(label);
        assertEquals(NAME,scene.name());
        assertEquals(1,scene.turns().size());
        assertEquals(CONTACT,scene.turns().getFirst().actor());
        assertEquals(label.getString(),scene.words().getString());
    }
}
