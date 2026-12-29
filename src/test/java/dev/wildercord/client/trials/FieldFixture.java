package dev.wildercord.client.trials;

import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Bake an actual field model using the same cutter and UVs as the client. */
public final class FieldFixture {
    private FieldFixture() {}

    public static BedrockGeoRig bake(String name) throws IOException {
        var base=Path.of("src/main/resources/assets/wildercord");
        var path="animations/entity/field/"+name+".animation.json";
        var geo=JsonParser.parseString(Files.readString(base.resolve("models/entity/field/"+name+".geo.json"))).getAsJsonObject();
        var clips=JsonParser.parseString(Files.readString(base.resolve(path))).getAsJsonObject().getAsJsonObject("animations");
        return BedrockGeoRig.bake(geo,path,clips,false);
    }
}
