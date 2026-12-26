package dev.wildercord.aura.world;

import static dev.wildercord.aura.world.GuardPose.*;

/**
 * Identifiable opening guards and characteristic replies. The two
 * students may study the same cut and still weight it very differently.
 */
enum FencingSchool {
    EMBER(HIGH,SWING,BRACE,RISE,FOLLOW, 0, 3,7),
    GALE(FLOAT,RISE,DUCK,SWING,PAST, 1, 8,4),
    STONE(HIGH,DROP,ROOF,CHECK,DOWN, 2, 6,10),
    RIME(COIL,LUNGE,PARRY,SWING,FOLLOW, 3, 7,2),
    THUNDER(COIL,LUNGE,SLIP,RISE,PAST, 4, 9,1),
    VERDANT(DRAW,RISE,COVER,CHECK,LEFT, 5, 2,11),
    HOLLOW(LEFT,SWING,SLIP,LUNGE,PAST, 6, 1,9),
    STARLIT(FLOAT,DROP,PARRY,RISE,FOLLOW, 7, 11,0),
    HOURGLASS(WIDE,SWING,DEFLECT,LUNGE,FOLLOW, 8, 4,5),
    CRIMSON(DRAW,SWING,DUCK,RISE,DOWN, 9, 5,6),
    TIDE(LEFT,SWING,COVER,RISE,PAST, 10, 2,8),
    IRON(HIGH,DROP,BRACE,LUNGE,DOWN, 11, 0,7),
    DUNE(WIDE,SWING,SLIP,CHECK,FOLLOW, 1, 5,8),
    ECHO(LEFT,SWING,PARRY,SWING,FOLLOW, 7, 4,10),
    DAWN(HIGH,RISE,ROOF,DROP,LEFT, 5, 11,0),
    VENOM(DRAW,LUNGE,DEFLECT,LUNGE,PAST, 4, 6,9);

    private static final FencingSchool[] ALL=values();
    static FencingSchool of(int id){
        return ALL[SchoolCadence.of(MastersRules.schoolId(id)).ordinal()];
    }

    final GuardPose prepare,blow,answer,riposte,follow;
    final int[] lessons;
    FencingSchool(GuardPose prepare,GuardPose blow,GuardPose answer,GuardPose riposte,GuardPose follow,
                  int first,int second,int third){
        this.prepare=prepare;
        this.blow=blow;
        this.answer=answer;
        this.riposte=riposte;
        this.follow=follow;
        lessons=new int[]{first,second,third};
    }

    GuardPose rest(int seat){
        var pose=switch(this){
            case EMBER -> READY.body(-13,16,-4,-2.3F,4,0).lead(0,-5,-5,25,42,18);
            case GALE -> READY.body(-18,-27,-10,-2,-3,0).lead(6,-3,3,128,5,73).free(-2,0,-6);
            case STONE -> BRACE.body(-8,4,2,-3.6F,-4,0).lead(-4,-3,-4,4,78,10);
            case RIME -> READY.body(-3,41,-2,-1.7F,4,0).lead(-2,-3,-6,-8,7,-23);
            case THUNDER -> COIL.body(-21,-27,6,-3.4F,-5,0).lead(1,-5,1,16,5,77);
            case VERDANT -> DRAW.body(-7,-13,-10,-1.8F,-3,0).lead(4,-6,-2,67,-13,24);
            case HOLLOW -> LEFT.body(6,47,12,-2,4,0).lead(-7,-1,-3,-89,23,62);
            case STARLIT -> HIGH.body(4,-33,19,-1.5F,-3,0).lead(4,4,-1,51,81,43);
            case HOURGLASS -> READY.body(6,23,-8,-2.4F,4,0).lead(-3,-6,-2,-27,45,-13);
            case CRIMSON -> DRAW.body(-29,-16,-14,-4.4F,-4,0).lead(2,-5,2,141,-3,46);
            case TIDE -> LEFT.body(-8,36,7,-2.7F,4,0).lead(-7,-3,0,-64,14,79);
            case IRON -> HIGH.body(-6,-24,5,-2.8F,-4,0).lead(2,1,-3,69,64,8);
            case DUNE -> WIDE.body(-12,-40,6,-2.2F,-3,0).lead(6,-4,-2,98,8,87);
            case ECHO -> COVER.body(1,30,-14,-1.7F,4,0).lead(-5,1,-4,-62,57,12);
            case DAWN -> READY.body(5,14,4,-1,2,0).lead(-1,-4,-7,-16,52,9).free(-6,0,2);
            case VENOM -> COIL.body(-26,24,-22,-4,4,0).lead(2,-2,-5,13,1,-59);
        };
        return switch(seat){
            case 12 -> pose.body(pose.lean()-3,pose.turn()+5,pose.bank(),pose.lift()-.3F,pose.step(),0);
            case 13 -> pose.free(-3,1,-4);
            case 14 -> pose.body(pose.lean(),pose.turn()-11,pose.bank()+8,pose.lift(),pose.step(),2)
                .free(-5,-1,1);
            default -> pose.body(pose.lean()-2,pose.turn(),pose.bank()-6,pose.lift()-.74F,pose.step()*1.15F,0)
                .free(3,0,-6);
        };
    }
}
