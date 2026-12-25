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


def write(g):
    for make in (archivist,cinder_warden,thalassor,nyxara,kharvok,vaelkhor,
                 tide_scribe,star_eater,storm_conductor,root_guardian,gravekeeper,ashen_stag,ember_deer):
        make().write(g)
