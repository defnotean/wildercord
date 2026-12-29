package dev.wildercord.client.render;

/** The engine accumulates four phase units per block for an adult at
 * walking speed, smoothed on departure and arrival. A short coat uses
 * shorter steps for the same distance. Work settles first, then the
 * lifted foot takes the weight. The hand, its tool and the body share
 * the same layered pose throughout. */
final class StreetStride {
    private StreetStride(){}

    static boolean articulated(String rig){
        return rig.startsWith("city_") || rig.startsWith("road_");
    }

    static float phase(String rig,float position,float size){
        float scale=articulated(rig) && size>0?size:1;
        return position*.16F/scale;
    }

    static float work(float speed){
        return 1-ramp(speed,.002F,.058F);
    }

    static float walk(float speed){
        return ramp(speed,.058F,.205F);
    }

    private static float ramp(float speed,float start,float end){
        float t=Math.clamp((speed-start)/(end-start),0,1);
        return t*t*(3-2*t);
    }
}
