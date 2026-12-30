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

    // Angles in degrees. Resting weight, chin, the open side of the
    // body and which hand approaches the hip are personal, even when
    // there is no challenger. Hands and feet still use combat joints.
    record Rest(float open,float lean,float chin,float spread,
                float right,float rightBend,float left,float leftBend) {}
    static Rest ease(String id) {
        return switch(id) {
            case "ember" -> new Rest(-17, 1, 2,9, 19,20,18,17);
            case "gale" -> new Rest(-23,-2,-2,3, 11,13,17,7);
            case "stone" -> new Rest(-7,0,-1,10, 21,22,24,17);
            case "rime" -> new Rest(-25,1,-1,5, 16,21,17,8);
            case "thunder" -> new Rest(-17,-2,2,6, 21,16,18,11);
            case "verdant" -> new Rest(-21,1,-3,6, 14,52,19,53);
            case "hollow" -> new Rest(-23,-2,-3,4, 19,13,19,8);
            case "starlit" -> new Rest(-15,0,3,6, 13,15,21,145);
            case "hourglass" -> new Rest(-19,-1,4,5, 18,14,19,22);
            case "crimson" -> new Rest(-24,0,2,4, 23,11,15,14);
            case "tide" -> new Rest(-17,1,3,9, 17,17,23,11);
            case "iron" -> new Rest(-12,-1,-1,11, 19,22,16,13);
            case "dune" -> new Rest(-16,-1,1,7, 18,17,16,11);
            case "echo" -> new Rest(-16,0,-2,8, 20,17,21,14);
            case "dawn" -> new Rest(-7,0,-4,4, 19,52,20,49);
            case "venom" -> new Rest(-16,1,-4,8, 20,19,24,11);
            default -> throw new IllegalArgumentException(id);
        };
    }

    static void rest(MasterRig rig,MasterRig.Pose pose,String school){
        var s=of(school);
        var r=ease(school);
        final float rad=(float)Math.PI/180;
        int hip=rig.index("hips");
        float spread=r.spread*rad;
        pose.p[hip*3+1]=2f+10f*(float)Math.cos(spread);
        SchoolGuard.set(pose,hip,new Quaternionf().rotateY(r.open*rad));
        SchoolGuard.set(pose,rig.torso,new Quaternionf().rotateZ(r.lean*rad));
        SchoolGuard.set(pose,rig.index("chest"),new Quaternionf().rotateY(r.open*.11f*rad));
        SchoolGuard.set(pose,rig.head,new Quaternionf().rotationYXZ(-r.open*(school.equals("ember")?.31f:.94f)*rad,r.chin*rad,
                ((school.equals("echo")?-.59f:.26f)*s.cant-r.lean)*rad));
        for(int i:new int[]{-1,1}){
            String end=i<0?"_r":"_l";
            float shoulder=i<0?r.right:r.left;
            float bent=i<0?r.rightBend:r.leftBend;
            SchoolGuard.set(pose,rig.index("arm"+end),
                    new Quaternionf().rotationZYX((i*shoulder-r.lean)*rad,.06f*i,(-bent*.32f-1)*rad));
            SchoolGuard.set(pose,rig.index("forearm"+end),
                    new Quaternionf().rotationZYX(-i*bent*.38f*rad,i*bent*.15f*rad,bent*rad));
            SchoolGuard.set(pose,rig.index("hand"+end),
                    new Quaternionf().rotateY(i*(bent>35?1.23f:.16f)));
            if(school.equals("starlit")&&i>0){
                // Raise the left hand as though weighing a distant sun.
                SchoolGuard.set(pose,rig.index("arm_l"),new Quaternionf()
                        .rotateZ((shoulder-r.lean)*rad).rotateX(-.087f));
                SchoolGuard.set(pose,rig.index("forearm_l"),new Quaternionf()
                        .rotateZ(-.508f).rotateX(bent*rad));
                SchoolGuard.set(pose,rig.index("hand_l"),new Quaternionf()
                        .rotateX(-.582f).rotateY(-1.177f).rotateZ(.119f));
            }
            if(school.equals("dawn")){
                // The priest turns both hands outward from under the
                // heavy cuffs. Leave enough space for the gold lining.
                SchoolGuard.set(pose,rig.index("arm"+end),new Quaternionf()
                        .rotateZ(i*shoulder*rad).rotateX(-.048f));
                SchoolGuard.set(pose,rig.index("forearm"+end),new Quaternionf()
                        .rotateZ(-i*.227f).rotateY(-i*.403f).rotateX(bent*rad));
                SchoolGuard.set(pose,rig.index("hand"+end),new Quaternionf()
                        .rotateZ(i*.51f).rotateX(.111f).rotateY(i*.487f));
            }
            if(school.equals("verdant")){
                // The gardener's open invitation. The two palms tilt
                // toward the listener and the sleeves fall behind them.
                SchoolGuard.set(pose,rig.index("arm"+end),new Quaternionf()
                        .rotationZYX((i*shoulder-r.lean)*rad,-i*.071f,-.101f));
                SchoolGuard.set(pose,rig.index("forearm"+end),new Quaternionf()
                        .rotateZ(-i*.184f).rotateY(-i*.384f).rotateX(bent*rad));
                SchoolGuard.set(pose,rig.index("hand"+end),new Quaternionf()
                        .rotateZ(i*.702f).rotateX(-.392f).rotateY(i*.741f));
            }
            SchoolGuard.set(pose,rig.index("leg"+end),new Quaternionf().rotateZ(spread*i));
            SchoolGuard.set(pose,rig.index("shin"+end),new Quaternionf());
            SchoolGuard.set(pose,rig.index("foot"+end),new Quaternionf().rotateZ(-spread*i)
                    .rotateY(-i*(.087f+spread*.73f)));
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
