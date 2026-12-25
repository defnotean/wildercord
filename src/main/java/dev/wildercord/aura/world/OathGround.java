package dev.wildercord.aura.world;

import dev.wildercord.combat.Omen;
import dev.wildercord.combat.StrikeField;
import static dev.wildercord.combat.StrikeField.draw;

/** Only a cast can request a damage field. Every other attack must
 * acquire a particular moving contact bone from OathSteel. */
final class OathGround {
    private OathGround(){}

    static Omen sign(OathForm.House house){
        return switch(house){
            case BASTION -> Omen.KEEP;
            case CHAMPION -> Omen.PENNON;
            case FALCON -> Omen.SQUALL;
            case MARSHAL -> Omen.AURORA;
        };
    }

    static StrikeField spell(OathForm form,int i) {
        if(!form.damage() || form.bone(i)!=null)throw new IllegalArgumentException("Weapon has no cast field");
        var field=switch(form.house()){
            case BASTION -> switch(form.move()){
                case 3 -> draw().floor().circle(0,0,OathboundBastionRules.ANVIL_SHOCKWAVE_RADIUS);
                case 7 -> draw().line(0,.35,0,9,1.38).high().fan(0,8,0,0,2.33,83);
                case 8 -> draw().floor().ring(0,0,1.35,5.42);
                case 13 -> draw().floor().circle(0,2.9,3.17).full().circle(0,2.9,1.14);
                case 15 -> switch(i) {
                    case 0 -> draw().line(0,.6,-2.61,6.44,1.28);
                    case 1 -> draw().high().line(-2.61,6.44,3.21,5.31,1.29);
                    default -> draw().line(3.21,5.31,0,.88,1.31);
                };
                case 17 -> draw().high().ring(0,0,.61,6.39);
                case 18 -> draw().floor().line(0,0,0,8.92,1.27).circle(0,8.41,1.59);
                case 19 -> draw().floor().spokes(0,0,4,0,1.77,7.45,1.01).full().circle(0,0,2.73);
                default -> throw new IllegalStateException(form.toString());
            };
            case FALCON -> switch(form.move()){
                case 4 -> draw().floor().spokes(0,0,4,0,1.37,
                    OathboundHalberdierRules.CRASH_CROSS_LENGTH,OathboundHalberdierRules.CRASH_CROSS_HALF_WIDTH)
                    .full().circle(0,0,OathboundHalberdierRules.CRASH_CLOSE_RADIUS);
                case 12 -> draw().high().line(-.3,.45,0,9.22,1.46).circle(0,9.28,1.81);
                case 13 -> draw().floor().spokes(0,0,4,45,.32,7.22,1.09).full().circle(0,0,1.82);
                case 18 -> draw().high().ring(0,0,2,6.3).full().spokes(0,0,4,0,.4,7.77,.88);
                default -> throw new IllegalStateException(form.toString());
            };
            case MARSHAL -> switch(form.move()){
                case 4 -> draw().circle(0,0,OathboundBannerMarshalRules.JUDGMENT_INNER_RADIUS)
                    .floor().ring(0,0,2.49,OathboundBannerMarshalRules.JUDGMENT_OUTER_RADIUS);
                case 8 -> draw().high().fan(0,0,0,0,7.27,125);
                case 9 -> draw().spokes(0,0,8,0,1.34,6.82,.78);
                case 11 -> draw().line(0,.64,0,10.67,1.31).floor().line(-3.1,7.55,3.1,7.55,1.01);
                case 14 -> draw().floor().ring(0,0,1.87,6.01);
                case 15 -> draw().circle(0,5.1,1.89).circle(-3.5,2.45,1.49).circle(3.5,2.45,1.49);
                case 17 -> draw().floor().circle(0,0,3.18).high().ring(0,0,3.27,6.44);
                case 18 -> draw().spokes(0,0,6,30,1.2,7.2,.86).high().circle(0,0,2.56)
                    .floor().ring(0,0,4.96,6.67);
                default -> throw new IllegalStateException(form.toString());
            };
            case CHAMPION -> throw new IllegalStateException("The Champion only deals physical hits");
        };
        return field.build();
    }
}
