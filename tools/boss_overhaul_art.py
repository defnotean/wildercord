"""Original articulated boss rigs for BedrockGeoRig."""
from archive_beast import archivist
from kiln_beast import cinder_warden
from manta_beast import thalassor
from eclipse_beast import nyxara
from crucible_beast import kharvok
from leyline_beast import vaelkhor
from nautilus_beast import tide_scribe
from midnight_beast import star_eater
from pipe_beast import storm_conductor
from terrace_beast import root_guardian
from barrow_beast import gravekeeper
from cinderstag_beast import ashen_stag,ember_deer
from flotsam_beast import drowned_bell_warden
from wing_beast import frost_wyrmling
from elegy_beast import lantern_bearer
from weaver_beast import hollow_matron,silk_strand
from sextant_beast import glass_cartographer
from punt_beast import reed_crowned_ferryman
from belfry_beast import hollow_bell
from bisque_beast import kiln_widow
from geode_beast import sandmaw_wyrm
import trial_stations
from event_leaders import mirror_coat,riftcaller,bandit_captain,tribulation_herald,tribulation_shadow
import order_yard
from shrine_beasts import guardian_yuki,guardian_odie,guardian_freya,guardian_kuro
from oldgrowth_beast import giant_elder
from caldera_beast import giant_colossus
from pride_beast import giant_matriarch
from timber_beast import timbermaul_bear
from coral_beast import rootcoil_serpent,rootcoil_leaf,rootcoil_bloom,forest_scales


def write(g):
    for make in (archivist,cinder_warden,thalassor,nyxara,kharvok,vaelkhor,
                 tide_scribe,star_eater,storm_conductor,root_guardian,gravekeeper,ashen_stag,ember_deer,
                 drowned_bell_warden,frost_wyrmling,lantern_bearer,hollow_matron,silk_strand,
                 glass_cartographer,reed_crowned_ferryman,hollow_bell,kiln_widow,
                 rootcoil_serpent,rootcoil_leaf,rootcoil_bloom,sandmaw_wyrm,timbermaul_bear,
                 giant_elder,giant_colossus,giant_matriarch,
                 riftcaller,bandit_captain,tribulation_herald,tribulation_shadow,
                 guardian_yuki,guardian_odie,guardian_freya,guardian_kuro):
        make().write(g)
    order_yard.write(g)
    forest_scales(g)
    mirror_coat(g)
    trial_stations.write(g)


# The isolated portrait pass leaves supporting actors, stations and the
# Order's yard to the full asset build.
PORTRAITS=(
    archivist,cinder_warden,thalassor,kharvok,
    nyxara,vaelkhor,tide_scribe,star_eater,
    storm_conductor,root_guardian,gravekeeper,ashen_stag,
    drowned_bell_warden,frost_wyrmling,lantern_bearer,hollow_matron,
    glass_cartographer,reed_crowned_ferryman,rootcoil_serpent,rootcoil_leaf,
    rootcoil_bloom,sandmaw_wyrm,hollow_bell,kiln_widow,
    timbermaul_bear,giant_matriarch,giant_elder,giant_colossus,
    guardian_yuki,guardian_odie,guardian_freya,guardian_kuro,
    bandit_captain,riftcaller,tribulation_herald,tribulation_shadow,
)


def selected(names):
    if not names:return PORTRAITS
    by_name={make.__name__:make for make in PORTRAITS}
    unknown=set(names)-by_name.keys()
    if unknown:raise ValueError(f'Unknown portrait(s) {sorted(unknown)}')
    return tuple(by_name[name] for name in names)


if __name__=='__main__':
    import sys
    import generate_assets
    for make in selected(sys.argv[1:]):
        actor=make()
        actor.write(generate_assets)
        if make is rootcoil_serpent:
            forest_scales(generate_assets)
        print(actor.summary())
