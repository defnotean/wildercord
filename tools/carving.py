"""Faceted tailoring in model pixels. A cut is a strip between two
independent octagonal cross sections. Keep the six UV charts, pivot,
rotation and a normal cuboid envelope for simple geometry consumers.
"""
from math import atan2, degrees, hypot, dist
from rig_art import vector


def ring(y,w,d,r,x=0,z=0,slope=0,pitch=0):
    assert min(w,d)>2*r>0,(y,w,d,r)
    return (y,x,z,w,d,r,slope,pitch)


def cut(a,ink,low,high,*,rx=0,ry=0,rz=0,pivot=None,**faces):
    y,x,z,w,d=low[:5]
    b,u,v,q,e=high[:5]
    assert b>y,(a.name,low,high)
    cx=(x+u)/2
    cz=(z+v)/2
    a.box(ink,cx,(y+b)/2,cz,(w+q)/2,b-y,(d+e)/2,
          rx=rx,ry=ry,rz=rz,pivot=pivot,**faces)
    a.boxes[-1]['wildercord_sections']=[vector((s[1]-cx,s[2]-cz,*s[3:])) for s in (low,high)]
    # Give contiguous skin planes a continuous local lighting direction.
    # A shallow jaw bevel otherwise throws a harsh horizontal stripe
    # through the mouth. Hair, beards, ears and hats keep crisp edges.
    if a.name in ('head','speaking_jaw') and ink=='skin' and min(w,d,q,e)>2.75:
        a.boxes[-1]['wildercord_cheek']=True
    return a


def bevel(a,ink,x,y,z,w,h,d,corner=.21,**faces):
    r=min(w,d)*corner
    return cut(a,ink,ring(y-h/2,w,d,r,x,z),ring(y+h/2,w,d,r,x,z),**faces)


def strip(a,ink,p,q,width,depth,*,end=None,lap=.08,**faces):
    """A tapered solid with its centreline passing through p and q."""
    h=dist(p,q)+lap
    x,y,z=((a+b)*.5 for a,b in zip(p,q))
    dx,dy,dz=(b-a for a,b in zip(p,q))
    u,v=end or (width,depth)
    cut(a,ink,ring(y-h/2,width,depth,min(width,depth)*.2,x,z),
        ring(y+h/2,u,v,min(u,v)*.2,x,z),
        rx=degrees(atan2(dz,hypot(dx,dy))),rz=degrees(atan2(-dx,dy)),**faces)


def bands(a,material,*levels,**faces):
    for k in range(1,len(levels)):
        ink=material if isinstance(material,str) else material[k-1]
        cut(a,ink,levels[k-1],levels[k],**faces)
