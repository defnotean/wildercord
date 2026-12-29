"""Solid sections for the articulated encounter figures.

Portraits are measured in the same rest frame as the existing clips.  The
unrotated ring extends in X and Z.  A transverse section faces outwards on
the animal's side and a keel section faces the muzzle.  The bevelled solids
retain their six UV charts and the original rig's parent/pivot convention.
"""
from math import dist
from carving import ring as R, cut, bevel, strip, bands


def cross(joint,mat,side,*stations,**surfaces):
    """Sweep out from the centre. Each station is
    (distance, height at centre, depth at centre, height, thickness,
    fraction to bevel, optional horizontal shear per unit height).
    """
    rings=[]
    for x,y,z,h,d,corner,*shear in stations:
        slope=shear[0] if shear else 0
        rings.append(R(x,h,d,min(h,d)*corner,-side*y,z,-side*slope))
    bands(joint,mat,*rings,rz=-side*90,pivot=(0,0,0),**surfaces)


def keel(joint,mat,*stations,**surfaces):
    """Sweep from the back towards the face. Stations are
    (Z, X, Y, width, height, bevel fraction, optional Y tilt).
    """
    rings=[]
    for z,x,y,w,h,corner,*tilt in stations:
        pitch=tilt[0] if tilt else 0
        rings.append(R(-z,w,h,min(w,h)*corner,x,y,0,-pitch))
    bands(joint,mat,*rings,rx=-90,pivot=(0,0,0),**surfaces)


def taper(joint,mat,*stations,**surfaces):
    """A chain of articulated material, fading to a hand-set point.
    Each entry is (X, Y, Z, width, optional thickness).
    """
    for i,(low,high) in enumerate(zip(stations,stations[1:])):
        start=low[3],low[4] if len(low)>4 else low[3]
        end=high[3],high[4] if len(high)>4 else high[3]
        a,b=low[:3],high[:3]
        overlap=min(dist(a,b)*.13,min(*start,*end)*.33)
        strip(joint,mat if isinstance(mat,str) else mat[i],a,b,*start,
              end=end,lap=overlap,**surfaces)
