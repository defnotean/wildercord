package dev.wildercord.aura.world;

import net.minecraft.world.phys.Vec3;

/**
 * Commit a footprint and a facing before the wind-up starts. The last
 * two ticks are planted, so the actual cut has one unambiguous world
 * transform. Footwork cannot chase an opponent after the preview.
 */
record SwordApproach(Vec3 foot,Vec3 landing,Vec3 aim,Vec3 flank,SchoolCadence pace,int tell) {
    private static double crossing(double flank){return Math.clamp(flank*.31,-1.13,1.13);}
    private static double spacing(double drive){return Math.clamp(2.53-.19*drive,1.72,2.77);}
    private static double travel(int tell,double reach){return Math.max(0,Math.min(reach,(tell-2)*.39));}

    /** Furthest mark at which this particular step can still plant at
     * its intended spacing. A crossing spends some travel sideways. */
    static double opening(SchoolForms.Form form){
        var beat=form.beats().getFirst();
        double distance=spacing(beat.advance()),angle=crossing(beat.across());
        double side=distance*Math.sin(angle),budget=travel(beat.tell(),form.range());
        return distance*Math.cos(angle)+Math.sqrt(Math.max(0,budget*budget-side*side));
    }

    static SwordApproach plan(Vec3 here,Vec3 marked,Vec3 facing,SchoolCadence pace,int tell,
                              double flank,double drive,double reach,boolean reverse) {
        var flat=marked.subtract(here).multiply(1,0,1);
        var toward=flat.lengthSqr()<.0001?facing:flat.normalize();
        var side=new Vec3(-toward.z,0,toward.x);
        // A passing step turns into the committed opening. The older
        // steps marched straight past the place the sword should meet.
        double angle=crossing(flank);
        var attack=toward.scale(Math.cos(angle)).subtract(side.scale(Math.sin(angle)));
        double distance=spacing(drive);
        var offset=flat.subtract(attack.scale(distance));
        double budget=travel(tell,reach);
        if(offset.lengthSqr()>budget*budget) offset=offset.normalize().scale(budget);
        var finalAim=flat.subtract(offset);
        if(finalAim.lengthSqr()<.01) finalAim=toward;
        double bow=Math.min(1,offset.length()*.74);
        return new SwordApproach(here,here.add(offset),finalAim.normalize(),
            side.scale((reverse?-1:1)*bow),pace,tell);
    }

    static SwordApproach planted(Vec3 foot,Vec3 aim,SchoolCadence pace,int tell) {
        return new SwordApproach(foot,foot,aim,Vec3.ZERO,pace,tell);
    }

    float yaw() { return (float)Math.toDegrees(Math.atan2(-aim.x,aim.z)); }

    Vec3 at(int remaining) {
        double f=1-(remaining-2.0)/Math.max(1,tell-2);
        return foot.lerp(landing,pace.progress(f)).add(flank.scale(pace.arc(f)));
    }

    Vec3 step(int remaining) { return at(remaining).subtract(at(remaining+1)); }
}
