package dev.wildercord.aura.world;

/**
 * A fighter faces down -Z. Coordinates are in sixteenths. Positive X
 * is the sword side. The hands are offsets from the rotated shoulders.
 * The inclination and bearing belong to the steel, not to the torso.
 * A positive step puts the right foot forward. An elevated foot follows
 * the side of the step. Lift is hip height relative to standing straight.
 */
public record GuardPose(float lean,float turn,float bank,float lift,float step,float raised,
                        float x,float y,float z,float bearing,float incline,float edge,
                        float offX,float offY,float offZ){
    public GuardPose body(float nod,float twist,float roll,float sink,float feet,float toe){
        return new GuardPose(nod,twist,roll,sink,feet,toe,x,y,z,bearing,incline,edge,offX,offY,offZ);
    }
    public GuardPose lead(float across,float up,float forward,float yaw,float pitch,float roll){
        return new GuardPose(lean,turn,bank,lift,step,raised,across,up,forward,yaw,pitch,roll,offX,offY,offZ);
    }
    public GuardPose free(float across,float up,float forward){
        return new GuardPose(lean,turn,bank,lift,step,raised,x,y,z,bearing,incline,edge,across,up,forward);
    }

    public static final GuardPose SALUTE=new GuardPose(-9,5,0,-.55F,1,0,-4,-4,-4,-8,82,24,4,-4,-4);
    public static final GuardPose READY=new GuardPose(-8,13,0,-1.2F,3,0,-2,-3,-6,3,29,9,2,-2,-5);
    public static final GuardPose HIGH=new GuardPose(9,-35,12,-2,-4,0,1,5,-4,67,112,6,-1,0,-7);
    public static final GuardPose WIDE=new GuardPose(-2,-54,-13,-2,-5,1,6,-1,3,129,6,85,2,0,-7);
    public static final GuardPose DRAW=new GuardPose(-25,-40,-16,-3,-4,0,2,-7,-2,106,-12,63,2,-1,-6);
    public static final GuardPose COIL=new GuardPose(-12,-13,11,-3,4,1,0,-1,3,10,-3,61,0,-1,-8);
    public static final GuardPose LEFT=new GuardPose(4,58,15,-2,3,0,-6,2,-3,-105,32,74,-3,-7,-1);
    public static final GuardPose FLOAT=new GuardPose(-16,9,17,4,4,8,3,5,-1,83,74,33,-3,-4,5);
    public static final GuardPose SWING=new GuardPose(-17,41,-11,-2.9F,5,0,-2,-2,-8,-22,4,77,-2,-4,5);
    public static final GuardPose LUNGE=new GuardPose(-28,53,-7,-3.4F,6,0,-1,-1,-9,-4,4,22,-3,-1,7);
    public static final GuardPose DROP=new GuardPose(-32,26,-17,-4.4F,5,0,-2,-5,-7,-4,8,0,-5,-5,3);
    public static final GuardPose RISE=new GuardPose(1,47,16,-1.3F,3,0,-5,2,-6,-4,34,26,-4,-4,3);
    public static final GuardPose FOLLOW=new GuardPose(-23,61,-17,-3,5,0,-6,-6,0,-95,-21,72,-3,-3,6);
    public static final GuardPose PAST=new GuardPose(-6,-33,16,-1.6F,-4,0,6,-4,1,96,15,71,2,-5,-5);
    public static final GuardPose DOWN=new GuardPose(-41,49,-21,-4.8F,5,0,0,-3,-5,28,-19,6,-4,-3,6);
    public static final GuardPose COVER=new GuardPose(-5,-8,8,-2.3F,-4,0,4,0,-6,-58,43,-25,3,-1,-6);
    public static final GuardPose BRACE=new GuardPose(-11,8,13,-3.2F,-5,0,3,-1,-6,-18,68,22,4,-1,-6);
    public static final GuardPose ROOF=new GuardPose(-8,-18,8,-4,-4,0,3,6,-4,-83,18,-11,3,0,-7);
    public static final GuardPose PARRY=new GuardPose(-11,47,-11,-2,4,0,-6,0,-4,40,34,-52,-4,-4,-3);
    public static final GuardPose DEFLECT=new GuardPose(-5,12,8,-2,-4,0,5,-6,-3,-13,5,72,-1,2,-5);
    public static final GuardPose OPEN=new GuardPose(17,-34,15,-1.5F,-3,2,5,1,-2,75,55,22,-5,1,-2);
    public static final GuardPose DUCK=new GuardPose(-53,4,24,-5,4,0,4,-6,3,117,9,76,-1,-6,-3);
    public static final GuardPose SLIP=new GuardPose(27,-23,-34,-3,-3,0,4,-4,2,97,-17,61,-4,0,-4);
    public static final GuardPose CROUCH=new GuardPose(-45,-7,-21,-6,3,0,5,-3,-3,56,41,43,-2,-8,-2);
    public static final GuardPose KNEEL=new GuardPose(-7,6,12,-6.2F,5,1,3,3,-6,-60,33,-9,2,-4,-6);
    public static final GuardPose STAGGER=new GuardPose(32,-22,19,-3,-4,5,6,-3,4,109,2,54,-5,-3,-2);
    public static final GuardPose HEEL=new GuardPose(23,31,31,-1,-10,10,4,-5,-1,77,24,62,-4,-1,4);
    public static final GuardPose CHECK=new GuardPose(-18,-48,5,-3,-5,0,4,-1,1,49,74,9,0,-1,-9);
    public static final GuardPose SEATED=new GuardPose(22,-9,12,-8,6,0,4,2,-5,-56,34,-17,-2,-8,4);
    public static final GuardPose BREATHE=new GuardPose(-22,13,-5,-2.4F,3,0,3,-7,-1,33,-22,31,1,-6,-4);
}
