package dev.wildercord.client.auraworld;

import dev.wildercord.aura.world.SwordGrip.Grip;
import dev.wildercord.aura.world.SwordGrip.Palm;
import dev.wildercord.aura.world.SwordGrip.Ready;
import org.joml.Quaternionf;

/** A school's answer to a formal challenge. One hand still carries the
 * real blade. Both arms are solved again after the spine dips. */
final class MasterCourtesy {
    private MasterCourtesy(){}

    record Salute(Grip guard,Palm hand,float bow,float nod,float cant) {}
    static Salute of(String school) {
        return switch(school) {
            case "ember" -> new Salute(new Grip(-6,-4,-5,-76,61,2),new Palm(4,0,-7),12,15,3);
            case "gale" -> new Salute(new Grip(-9,-4,2,-114,9,19),new Palm(4,5,-5),26,9,-11);
            case "stone" -> new Salute(new Grip(-3,2,-6,-95,69,-13),new Palm(1,0,-5),2,17,-1);
            case "rime" -> new Salute(new Grip(-6,-2,-4,-48,74,-25),new Palm(8,-4,3),19,4,2);
            case "thunder" -> new Salute(new Grip(-9,1,-3,-92,44,9),new Palm(6,-6,-2),4,-12,-8);
            case "verdant" -> new Salute(new Grip(-5,-5,-5,-68,26,76),new Palm(2,-2,-7),32,17,6);
            case "hollow" -> new Salute(new Grip(-8,-2,-1,-103,3,14),new Palm(3,3,-6),8,-17,19);
            case "starlit" -> new Salute(new Grip(-6,1,-4,-67,82,8),new Palm(9,2,-4),17,-13,11);
            case "hourglass" -> new Salute(new Grip(-4,-4,-6,-24,86,1),new Palm(-1,1,-5),28,13,-2);
            case "crimson" -> new Salute(new Grip(-11,-1,0,-136,25,13),new Palm(2,3,-5),8,7,-16);
            case "tide" -> new Salute(new Grip(-8,-1,-4,-35,14,-69),new Palm(8,3,-5),14,-11,8);
            case "iron" -> new Salute(new Grip(-4,-2,-6,-86,57,-12),new Palm(-1,1,-4),22,3,-1);
            case "dune" -> new Salute(new Grip(-8,-3,-1,-120,6,-42),new Palm(2,5,-6),24,10,15);
            case "echo" -> new Salute(new Grip(-7,-1,-4,-64,27,-28),new Palm(8,5,-1),7,6,-17);
            case "dawn" -> new Salute(new Grip(-6,-3,-6,-95,12,14),new Palm(9,-2,-5),36,11,1);
            case "venom" -> new Salute(new Grip(-10,-3,-2,-86,37,-49),new Palm(2,0,-6),3,-1,8);
            default -> throw new IllegalArgumentException(school);
        };
    }

    static void rest(MasterRig rig,MasterRig.Pose pose,String school){
        var s=of(school);
        float turn=s.cant*(float)Math.PI/180;
        pose.preRotate(rig.head,new Quaternionf().rotateZ(turn*.31f));
        for(int i:new int[]{-1,1}){
            String end=i<0?"_r":"_l";
            SchoolGuard.set(pose,rig.index("arm"+end),
                    new Quaternionf().rotationZYX(i*(.225f+.003f*s.bow),turn*.24f,-.07f+i*turn*.32f));
            SchoolGuard.set(pose,rig.index("forearm"+end),new Quaternionf().rotateX(.18f+.17f*(1+i*turn)));
            SchoolGuard.set(pose,rig.index("hand"+end),new Quaternionf());
            SchoolGuard.set(pose,rig.index("leg"+end),new Quaternionf().rotateZ(.104f*i));
            SchoolGuard.set(pose,rig.index("shin"+end),new Quaternionf());
            SchoolGuard.set(pose,rig.index("foot"+end),new Quaternionf().rotateZ(-.104f*i));
        }
    }

    static Ready bend(MasterRig rig, MasterRig.Pose out,String school,Ready standing,float weight) {
        var s=of(school);
        float rad=(float)Math.PI/180*weight;
        out.preRotate(rig.torso,new Quaternionf().rotateX(-s.bow*rad));
        out.preRotate(rig.head,new Quaternionf().rotateX(-s.nod*rad).rotateZ(s.cant*rad));
        var a=standing.free();
        var b=s.hand();
        // Start the second hand near the pommel before carrying it to
        // the face or heart. Never use a two-hand bind as a salute.
        if(a==null)a=new Palm(1,-3,-5);
        return new Ready(standing.sword().mix(s.guard,weight),
            new Palm(a.x()+(b.x()-a.x())*weight,a.y()+(b.y()-a.y())*weight,a.z()+(b.z()-a.z())*weight));
    }
}
