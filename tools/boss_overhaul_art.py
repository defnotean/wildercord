"""Six original articulated boss rigs for BedrockGeoRig."""
from archive_beast import archivist
from kiln_beast import cinder_warden
from manta_beast import thalassor
from eclipse_beast import nyxara
from crucible_beast import kharvok
from leyline_beast import vaelkhor


def write(g):
    for make in (archivist,cinder_warden,thalassor,nyxara,kharvok,vaelkhor):
        make().write(g)
