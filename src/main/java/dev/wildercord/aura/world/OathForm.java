package dev.wildercord.aura.world;

import net.minecraft.util.Mth;

/** The drill clock shared by the painting, rehearsal and contact passes.
 * A loaded pose holds at .8 seconds. Each active stroke has .4 seconds
 * of authored animation and takes span() ticks, with separate gaps for
 * stances and changes of direction. A return to guard cannot hurt. */
public record OathForm(House house,int move) {
    public enum House {
        BASTION("bastion",0xffc362), CHAMPION("blade_champion",0xff5159),
        FALCON("halberdier",0x7de6ff), MARSHAL("banner_marshal",0xfde882);
        public final String model;
        public final int tint;
        House(String name,int tint){model="oathbound_"+name;this.tint=tint;}
    }

    public interface Knight {
        int move();
        int tell();
        float elapsed(float partial);
        boolean empowered();
        House house();
        default float answer(float partial){return -1;}
        default OathForm form(){return new OathForm(house(),move());}
    }

    public static final int ANSWER_TELL=8;
    public static final int CHECK=20, GIVE_GROUND=21;
    public boolean closeWork(){return move==CHECK || move==GIVE_GROUND;}

    public boolean brace(){return switch(house){
        case CHAMPION,BASTION -> move==1;
        case MARSHAL -> move==2;
        case FALCON -> false;
    };}
    public boolean stagger(){return move==(house==House.BASTION?6:5);}
    public boolean counter(){return brace() && house!=House.BASTION;}
    public boolean damage(){return move>0 && !stagger() && !(move==1 && (house==House.BASTION || house==House.MARSHAL));}

    public int strokes(){return switch(house){
        case BASTION -> move==14?2:move==15?3:1;
        case CHAMPION -> switch(move){case 8,18 -> 2;case 9 -> 4;case 16 -> 5;default -> 1;};
        case FALCON -> switch(move){case 8,9 -> 3;case 15,16 -> 2;default -> 1;};
        case MARSHAL -> 1;
    };}

    /** Contact group on the model. A null group is an actual spell cast. */
    public String bone(int stroke){
        if(!damage())return null;
        if(closeWork())return switch(house){
            case BASTION,MARSHAL -> "board";
            case FALCON -> "sword";
            case CHAMPION -> "pommel";
        };
        return switch(house){
        case BASTION -> switch(move){
            case 2,4,10 -> "board";
            case 14 -> stroke==0?"board":"edge";
            case 12 -> "sword";
            case 5,9,11,16 -> "edge";
            default -> null;
        };
        case CHAMPION -> move==3?"pommel":"edge";
        case FALCON -> switch(move){
            case 4,12,13,18 -> null;
            case 7 -> "right_boot";
            default -> "edge";
        };
        case MARSHAL -> switch(move){
            case 10,12 -> "board";
            case 2,3,6,7,13,16 -> "edge";
            default -> null;
        };
    };}

    public int warning(int base,boolean empowered) {
        if(closeWork()){
            int beats=switch(house){case BASTION->16;case CHAMPION->12;case FALCON->13;case MARSHAL->15;};
            return beats+(move==GIVE_GROUND?2:0)-(empowered?2:0);
        }
        if(base<=0)return 0;
        int required;
        if(!damage() || brace())required=base;
        else if(bone(0)==null)required=Math.max(20,base+6);
        else required=Math.max(switch(house){
            case BASTION -> 18;
            case CHAMPION -> 15;
            case FALCON -> 14;
            case MARSHAL -> 16;
        },base+4);
        return empowered?Math.max(4,Math.round(.85F*required)):required;
    }

    public int duration(int tell) {
        return through(tell)+settle();
    }

    public int span(){
        if(closeWork())return (house==House.BASTION?6:house==House.CHAMPION?4:5)+(move==GIVE_GROUND?2:0);
        return switch(house){
        case BASTION -> switch(move){case 2 -> 12;case 10,11 -> 8;default -> 5;};
        case CHAMPION -> switch(move){case 9 -> 3;case 10 -> 7;case 16,3 -> 6;default -> 4;};
        case FALCON -> switch(move){case 1,9,11,16 -> 7;case 8 -> 3;default -> 5;};
        case MARSHAL -> move==10?8:5;
    };}

    public int contact(int tell,int stroke) {
        return start(tell,stroke)+(span()+1)/2;
    }

    public int gap(){return switch(house){
        case BASTION -> 12;
        case CHAMPION -> move==9?8:move==16?6:10;
        case FALCON -> move==8?8:7;
        case MARSHAL -> 10;
    };}
    public int start(int tell,int stroke){return tell+stroke*(span()+gap());}
    public int through(int tell){return start(tell,strokes()-1)+span();}
    public int settle(){return switch(house){
        case BASTION -> 16;
        case CHAMPION -> move==4 || move==17 ? 16:12;
        case FALCON -> 11;
        case MARSHAL -> 15;
    };}
    public int stroke(float age,int tell){
        return Math.clamp((int)((age-tell)/(span()+gap())),0,strokes()-1);
    }
    public float time(float age,int tell) {
        if(age<=tell)return .8F*Mth.clamp(age/Math.max(1,tell),0,1);
        int i=stroke(age,tell);
        float into=age-start(tell,i),entry=.8F+.7F*i;
        if(into<=span())return entry+.4F*into/span();
        if(i+1<strokes())return entry+.4F+.3F*(into-span())/gap();
        return entry+.4F+.8F*Mth.clamp((into-span())/settle(),0,1);
    }

    /** Signed distance over the committed travel. The body moves once per
     * tick through level collision. The intent echo uses the same curve. */
    public double travel(){
        if(move==GIVE_GROUND)return -.56;
        if(move==CHECK)return 0;
        return switch(house){
        case BASTION -> switch(move){case 2 -> 8.4;case 4 -> .91;case 5,9 -> .66;
            case 10 -> 4.16;case 12 -> 1.36;case 14 -> .92;default -> 0;};
        case CHAMPION -> switch(move){case 3 -> 2.68;case 6 -> 2.35;
            case 11 -> -1.29;case 14 -> 1.36;case 18 -> 2.12;default -> 0;};
        case FALCON -> switch(move){case 2 -> 2.17;case 7 -> 1.82;case 9 -> 2.55;
            case 10 -> 3.35;case 17 -> 1.82;default -> 0;};
        case MARSHAL -> switch(move){case 2,7 -> .67;case 10 -> 4.17;
            case 12 -> .92;case 16 -> .66;default -> 0;};
    };}

    public static VecMotion direction(float yaw){
        double a=Math.toRadians(yaw);
        return new VecMotion(new net.minecraft.world.phys.Vec3(-Math.sin(a),0,Math.cos(a)));
    }
    public record VecMotion(net.minecraft.world.phys.Vec3 forward) {
        /** Stop the rehearsal and the actual step at the first solid wall.
         * Project onto the locked bearing so a diagonal cannot slide around it. */
        public double clear(net.minecraft.world.entity.Mob mob,double blocks) {
            if(Math.abs(blocks)<1e-7)return 0;
            var requested=forward.scale(blocks);
            var step=net.minecraft.world.entity.Entity.collideBoundingBox(mob,requested,
                mob.getBoundingBox(),mob.level(),java.util.List.of());
            double fraction=1;
            if(Math.abs(requested.x)>1e-7)fraction=Math.min(fraction,step.x/requested.x);
            if(Math.abs(requested.z)>1e-7)fraction=Math.min(fraction,step.z/requested.z);
            return blocks*Math.max(0,fraction);
        }
    }

    public double distance(float age,int tell) {
        double total=travel();
        if(total==0 || age<=tell)return 0;
        if(house==House.FALCON && move==9)
            return total*Mth.clamp((age-tell)/(through(tell)-tell),0F,1F);
        double t=Mth.clamp((age-tell)/span(),0F,1F);
        if(house==House.BASTION && move==2)return total*t;
        if(move==GIVE_GROUND)t=Math.min(1,t*1.72);
        return total*t*t*(3-2*t);
    }
}
