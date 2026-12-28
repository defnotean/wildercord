package dev.wildercord.world.sites.oathhold;

import dev.wildercord.lore.Keepsake;
import dev.wildercord.world.sites.oathhold.MarinerChart.Pin;
import java.util.ArrayList;
import java.util.List;
import static dev.wildercord.world.sites.oathhold.MarinerRoute.*;

/** Addresses in the lost post. These are chart destinations only.
 * Looking one up cannot sign for cargo, grow a flower or spend a flight. */
public final class SatchelRoads {
    private SatchelRoads(){}

    public static List<Pin> forGift(Keepsake gift){
        if(gift==Keepsake.SATCHEL)return List.of(new Pin(VOYAGES,-1));
        var choices=new ArrayList<Pin>(5);
        for(var boat:Manifest.ALL)if(boat.proof==gift)choices.add(new Pin(VOYAGES,boat.ordinal()));
        for(var street:GardenStreet.ALL)if(street.road.tokens.contains(gift))
            // The chart follows walking order. A seed record uses road.slot instead.
            choices.add(new Pin(GARDENS,street.ordinal()));
        for(var fighter:SandFighter.ALL)if(gift.source.equals("master_"+fighter.school())){
            choices.add(new Pin(SAND,fighter.ordinal()));
            choices.add(new Pin(BRASS,-1));
            choices.add(new Pin(COURT,Petition.forSchool(fighter.school()).road.slot));
        }
        for(var bell:BellMould.ALL)if(bell.proof==gift)choices.add(new Pin(BELLS,bell.slot));
        int bed=Ward.printed(gift);
        if(bed>=0)choices.add(new Pin(WARDS,bed));
        return List.copyOf(choices);
    }
}
