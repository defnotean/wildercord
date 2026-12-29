package dev.wildercord.wildlife;

import dev.wildercord.folk.KeeperGreeting;

/** The head stays up between scent samples. Uses the same server start
 * stamp as {@link KeeperGreeting#pulse(long,long,float)} and no extra sync. */
public final class DormousePosture {
    private DormousePosture(){}
    private static float ease(float t){
        t=Math.clamp(t,0F,1F);
        return t*t*(3-2*t);
    }
    public static float attention(long stamp,long now,float partial){
        if(stamp<=0)return 0;
        float t=now-((stamp>>>2)-1)+partial;
        if(t<=0 || t>=38)return 0;
        return switch((int)(stamp&3)){
            case 1 -> .72F*ease(t/9)*ease((23-t)/8);
            case 2 -> ease(t/12)*ease((38-t)/12);
            case 3 -> ease(t/8)*ease((38-t)/8);
            default -> 0;
        };
    }
}
