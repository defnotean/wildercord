package dev.wildercord.presentation;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Authored paths shared by rune jewellery, seals and the moving light at the tip of each stroke. */
public record RuneStroke(char gesture, List<Segment> lines) {
    public record Segment(float x, float y, float endX, float endY) {}
    private static final Map<String, RuneStroke> ALL = load();

    public static RuneStroke of(String id) {
        return id == null ? null : ALL.get(id);
    }

    public static int count() {
        return ALL.size();
    }

    private static float coord(char c) {
        if (c < '0' || c > '8') throw new IllegalArgumentException("Stroke point outside grid");
        return (c - '4') * .25F;
    }

    private static Map<String, RuneStroke> load() {
        Map<String, RuneStroke> all = new HashMap<>();
        var stream = Objects.requireNonNull(RuneStroke.class.getResourceAsStream("/wildercord-strokes.txt"));
        try (var in = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String row;
            while ((row = in.readLine()) != null) {
                int split = row.indexOf(' ');
                if (split < 0 || row.startsWith("#")) continue;
                String code = row.substring(split + 1);
                var segments = new ArrayList<Segment>();
                for (String path : code.substring(1).split("[.]")) {
                    for (int i = 2; i < path.length(); i += 2) {
                        float x = coord(path.charAt(i - 2)), y = -coord(path.charAt(i - 1));
                        float u = coord(path.charAt(i)), v = -coord(path.charAt(i + 1));
                        if (x != u || y != v) segments.add(new Segment(x, y, u, v));
                    }
                }
                var stroke = new RuneStroke(code.charAt(0), List.copyOf(segments));
                if (segments.isEmpty() || segments.size() > 24 || "RDSFWTBCPO".indexOf(stroke.gesture) < 0
                        || all.put("wildercord:" + row.substring(0, split), stroke) != null) {
                    throw new IllegalArgumentException(row);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return Map.copyOf(all);
    }

    /** Pose in the moving projectile frame. Phase runs from zero to one. */
    public record Point(float x, float y, float depth) {}

    public Point pose(float x, float y, float phase) {
        double turn = phase * Math.PI * 2;
        float sin = (float)Math.sin(turn), cos = (float)Math.cos(turn);
        float wave = (float)Math.sin(turn + x * 2.5F);
        float pulse = .86F - .14F * cos;
        return switch (gesture) {
            case 'R' -> new Point(x + .13F * wave, y + .38F * sin, y * .35F);
            case 'D' -> new Point(x * pulse, y - .4F * sin, -y * .42F);
            case 'S' -> new Point(x * cos - y * sin, y * cos + x * sin, .28F * wave);
            case 'F' -> new Point(x * (.76F + .24F * cos), y, Math.abs(x) * sin);
            case 'W' -> new Point(x, y + wave * .3F, .4F * wave);
            case 'T' -> new Point(x * pulse, y * pulse, x * .55F + sin * .7F);
            case 'B' -> new Point(x * pulse, y * pulse, (x*x + y*y) * .38F * sin);
            case 'C' -> new Point(x * (1.7F - pulse), y * (1.7F - pulse), -.6F * cos);
            case 'O' -> new Point(x + .32F * cos, y + .32F * sin, .35F * sin);
            default -> new Point(x * pulse, y * pulse, 0);
        };
    }
}
