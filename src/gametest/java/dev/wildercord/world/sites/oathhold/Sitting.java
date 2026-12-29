package dev.wildercord.world.sites.oathhold;

/** Pose an ordinary configured resident at a work mark. Same synced
 * signal as reaching the counter. Do not install any renderer overrides. */
public final class Sitting {
    private Sitting(){}
    public static void stand(OathholdCitizen actor,SillFolk f){
        var p=f.post();
        actor.configure(p.archetype(),p.lx(),p.ly(),p.lz(),actor.blockPosition(),p.tether());
        actor.setNoAi(true);
        actor.setYRot(0);
        actor.setYHeadRot(0);
        actor.setYBodyRot(0);
        actor.atLamp(true);
    }
}
