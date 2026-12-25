package dev.wildercord.trials;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.Vec3;

/** Shared world-space readout of live, synchronized trial objectives.
 * A zero radius identifies an interactable block. A positive radius is
 * the area where a challenger can help shoulder the incoming attack. */
public record TrialStation(Vec3 floor,float radius,int color,boolean held,int duration) {
    public static List<TrialStation> active(TrialBoss boss,float age) {
        if(!boss.isAlive() || age<0 || (boss.move()!=3 && boss.move()!=4))return List.of();
        var center=Vec3.atBottomCenterOf(boss.effectiveCenter());
        return switch(boss){
            case KharvokBoss k -> k.move()==KharvokRules.CHAIN_SHACKLE
                ? blocks(center,k.ventMask(),KharvokRules.VENT_OFFSETS,0xff8e39,age,KharvokRules.SHACKLE_WINDOW_TICKS)
                : refuges(center,k,KharvokRules.MELTDOWN_SOAK_OFFSETS,KharvokRules.SOAK_RADIUS,0xff8e39,age,KharvokRules.MELTDOWN_TELL_TICKS);
            case NyxaraBoss n -> n.move()==NyxaraRules.PRISM_CONVERGENCE
                ? blocks(center,n.prismMask(),NyxaraRules.PRISM_OFFSETS,0xd47bff,age,NyxaraRules.PRISM_WINDOW_TICKS)
                : refuges(center,n,NyxaraRules.ECLIPSE_SOAK_OFFSETS,NyxaraRules.SOAK_RADIUS,0xd47bff,age,NyxaraRules.ECLIPSE_TELL_TICKS);
            case VaelkhorBoss v -> v.move()==VaelkhorRules.BELL_TOLL_CONDUIT
                ? blocks(center,v.conduitMask(),VaelkhorRules.CONDUIT_OFFSETS,0xffce56,age,VaelkhorRules.CONDUIT_WINDOW_TICKS)
                : refuges(center,v,VaelkhorRules.SOAK_OFFSETS,VaelkhorRules.SOAK_RADIUS,0xffce56,age,VaelkhorRules.CATACLYSM_TELL_TICKS);
            default -> List.of();
        };
    }

    static List<TrialStation> blocks(Vec3 center,int mask,int[][] coords,int signal,float age,int window){
        if(age>=window || mask==0)return List.of();
        var out=new ArrayList<TrialStation>(coords.length);
        for(int i=0;i<coords.length;i++) if((mask&(1<<i))!=0)
            out.add(new TrialStation(center.add(coords[i][0],0,coords[i][1]),0,
                age>.8F*window?0xff7642:signal,false,window));
        return List.copyOf(out);
    }

    private static List<TrialStation> refuges(Vec3 center,TrialBoss boss,double[][] coords,double radius,
                                              int signal,float age,int duration){
        if(age>=duration)return List.of();
        var out=new ArrayList<TrialStation>(coords.length);
        for(int i=0;i<Math.min(coords.length,boss.soakCount());i++){
            double x=boss instanceof VaelkhorBoss v?v.soakOffsetX(i):coords[i][0];
            double z=boss instanceof VaelkhorBoss v?v.soakOffsetZ(i):coords[i][1];
            boolean held=(boss.soakFilledMask()&(1<<i))!=0;
            out.add(new TrialStation(center.add(x,0,z),(float)radius,held?0x40e6ad:signal,held,duration));
        }
        return List.copyOf(out);
    }
}
