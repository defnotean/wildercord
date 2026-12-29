package dev.wildercord.aura.world;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.classfile.ClassFile;
import java.lang.classfile.instruction.InvokeInstruction;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/** Both the live Hinge wrapper and the instrumented client must bind the
 * same physical strike. A lambda containing projected(...) compiles to a
 * separate method and is not an injection point in tickAttack. */
final class MasterHingeContractTest {
    private static final Pattern WRAP = Pattern.compile(
        "@WrapOperation\\s*\\(\\s*method\\s*=\\s*\"([^\"]+)\"[^;]*?target\\s*=\\s*\"([^\"]+)\"");
    private static final String CONTACT = "Ldev/wildercord/aura/world/SwordMaster;bladeHit"
        + "(Lnet/minecraft/server/level/ServerPlayer;D)F";

    @Test void productionUsesTheReleasedSteel() throws IOException {
        check("main/java/dev/wildercord/mixin/SwordMasterStoneHingeMixin.java");
    }

    @Test void peerProbeObservesTheSameRelease() throws IOException {
        check("gametest/java/dev/wildercord/gametest/stonehinge/mixin/StoneHingeMasterProbeMixin.java");
    }

    private static void check(String mixin) throws IOException {
        // Game-test sources are outside the ordinary unit test classpath.
        var annotation = WRAP.matcher(Files.readString(Path.of("src", mixin)));
        assertTrue(annotation.find(), "Missing @WrapOperation target in " + mixin);
        String methodName = annotation.group(1);
        String target = annotation.group(2);
        assertEquals("tickAttack", methodName, mixin);
        assertEquals(CONTACT, target, mixin);
        var matches = new ArrayList<String>();
        try (var stream = MasterHingeContractTest.class.getResourceAsStream("SwordMaster.class")) {
            assertNotNull(stream);
            for (var method : ClassFile.of().parse(stream.readAllBytes()).methods()) {
                if (!method.methodName().equalsString(methodName)) continue;
                for (var element : method.code().orElseThrow()) {
                    if (!(element instanceof InvokeInstruction call)) continue;
                    String descriptor = "L" + call.owner().asInternalName() + ";" + call.name().stringValue()
                        + call.type().stringValue();
                    if (target.equals(descriptor)) matches.add(descriptor);
                }
            }
        }
        assertEquals(1, matches.size(), mixin + " needs exactly one call to " + target + " in " + methodName);
    }
}
