package dev.wildercord.client.render;

import dev.wildercord.world.sites.oathhold.CityDress;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;

/** Weather gear for the dockhand who normally wears the knitted watch cap.
 * Only the visible rig changes. The four cuts, dyes and work clock remain
 * those of the saved citizen. */
final class QuayOilskin {
    private static final String WATCH_CAP="city_fishmonger";
    private QuayOilskin(){}

    static String rig(OathholdCitizen wearer,Archetype job,int style){
        String dry=CityDress.rig(job,style,wearer.archetype()==job && wearer.style()==style
            && wearer.chorus()==null && wearer.buttonMaker()==null && wearer.puppets()==null && !wearer.atGames()
                ?wearer.guildHand():null);
        // Avoid both a sky query for the crowd and a borrowed costume
        // taking the dockhand's rain gear during a performance.
        if(!dry.equals(WATCH_CAP) || wearer.archetype()!=job || wearer.style()!=style
                || wearer.chorus()!=null || wearer.buttonMaker()!=null || wearer.puppets()!=null
                || wearer.atGames() || wearer.isSleeping())return dry;
        return exposed(dry,wearer.level().isRainingAt(wearer.blockPosition().above()));
    }

    static String exposed(String dry,boolean raining){
        return raining && WATCH_CAP.equals(dry)?"city_fishmonger_rain":dry;
    }
}
