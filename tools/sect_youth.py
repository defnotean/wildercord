"""The children of the second courtyard.

Each wears the same house dyes, adapted to a different life and trade.
The hand tools use workshop coordinates until sect_anatomy.equip rebases
the whole branch onto these slimmer figures. No picture inputs.
"""
from math import atan2, degrees, hypot, sqrt
from folk_motion import matrix, product
from sect_art import C, F, M, U, HOUSES, robes, sword
from sect_anatomy import (frame, yarn, angles, transpose, stand, set_pose,
                          SHOULDER, TOP, ELBOW, PALM)
from sect_tailor import stitching
from rig_art import SIDES

# Linen, hair ribbons, leather, soles and the colours of the land.
YARNS={
    'clog':'19131c 2e2024 402f30 533833 765147',
    'sole':'27171a 573831 7e5040 ac7154 d89a64',
    'welt':'5a342d 8a4f32 b56e40 c6966e f5c898',
    'laces':'88614d ba977b dbb99c f8e3cd fff7e6',
    'rice':'a07863 cba587 e8c6ac f9e2d0 fff9ec',
    'silkshade':'653b30 92614c b98a6d ddb597 eacbac',
    'sable':'160f14 241a1e 35272a 493436 654443',
    'glove':'1c1416 302123 442d29 603d32 805749',
    'solewrap':'341f1c 5a382a 704635 8e6245 b8835a',
    'inkwell':'0f0c13 181119 231719 312128 4b3033',
    'oath':'4d1821 782224 9c2d29 c24032 e55f45',
    'sedge':'30261e 56502d 73723b a3984d d1ba72',
    'apple':'80271f a73829 d45936 f78a5e ffd79a',
    'willow':'57311c 784227 a76439 d89455 ebb670',
    'portrait':'572128 97392a bb5034 df7856 fca47e',
    'butter':'bd9983 e7caa5 fcdcab fff3d9 fffff4',
    'umbral':'19181a 282126 3c3031 4c3e3a 795e53',
    'wheat':'4f2a18 95522b c67d4a dcab64 f5d195',
}

# The value differences in a dark iris should survive indoor light.
DYE={
    1:('753925 ab5f3a cd885b eda873 ffc78b','20141a 302124 43302e 563b32 79503b',
       '3c1416 682c1b 9b542f cf8042 f6b86b'),
    2:('ad5641 de8669 f2aa8b ffd7b4 ffe2c7','612318 8a3821 ad512a d8733e f0a35f',
       '20201b 323020 4a5030 677247 9b9d5f'),
    3:('401c1b 643124 86462f af6540 d88a53','100e16 1b161a 2c2225 403031 60413c',
       '210f12 451a15 7b3322 b26236 ebac66'),
}


def make(i,school):
    from sect_class import TAILOR
    from sect_youth_portraits import portrait
    from sect_youth_cloth import dress
    name,grade,skin,hue,coat,shirt,pants,width,brow,mouth,eye,hem=TAILOR[i]
    n=list(HOUSES).index(school)
    if n:
        skin=(0,1,2,6,3,7,5)[(i*3+n)%7]
        if i in (1,5,7,10,11):hue=('raven','copper','chestnut','coal','grey','blond')[(n*3+i+n//3)%6]
    p=robes(name,school,skin,hue,coat,shirt,pants,width=width,eye=eye,brow=brow,smile=mouth,face=i)
    p.bend_knees()
    for joint in p.rig.joints.values():joint.boxes.clear()
    bank=p.rig.skin
    bank.tiles.clear()
    bank.shelves.clear()
    for im in bank.textures.values():im.paste((0,0,0,0),(0,0,*im.size))
    frame(p)
    if 'still_eyes' not in p.rig.joints:p.head.joint('still_eyes',0,25.19,0)
    yarn(p,YARNS)
    yarn(p,{'iris':DYE[i][2]})
    if not n:
        yarn(p,{'skin':DYE[i][0],'locks':DYE[i][1],
                C:'4a151c 752024 972928 b84231 e66645',
                F:'622521 863921 a84125 c46132 e79458',
                M:'6c3522 b46534 d99b52 f6c967 ffe48c'})
    stitching(p)
    portrait(p,i)
    dress(p,i)
    sword(p,grade)
    return p


def finish(p,i):
    from sect_youth_carry import shape
    shape(p,i)
    # Colour the tiny facets by the same bands as the broad panels.
    # A one-texel accent gets one colour rather than a white corner on
    # every single tooth, stitch, knuckle or small fold.
    bank=p.rig.skin
    im=bank.textures['skin']
    for (dye,w,h,pattern),tile in bank.tiles.items():
        if pattern:continue
        u,v=tile['uv']
        mid=3 if dye in ('skin','rice','laces','butter','thread') else 2
        hair=dye in ('locks','sable','glove','inkwell')
        for y in range(-1,h+1):
            j=min(h-1,max(0,y))
            for x in range(-1,w+1):
                a=min(w-1,max(0,x))
                key=(17*(a//2)+11*(j//3)+w+h)%17
                tone=mid
                if h>3 and j==h-1:tone-=1
                elif h>5 and j==0 and key<10:tone+=1
                if w>4 and a==w-1 and j:tone=min(tone,mid-1)
                if w>4 and a==0 and j+2<h:tone=mid+1
                if min(w,h)>4 and 0<a<w-1 and 0<j<h-1:
                    if key==3 or hair and key==5:tone-=1
                    if key==9 and not hair:tone+=1
                value=bank.color[dye][min(4,max(0,tone))]
                im.putpixel((u+x,v+y),(*value,255))


def _sub(v,w):
    return tuple(a-b for a,b in zip(v,w))


def _mul(v,s):
    return tuple(a*s for a in v)


def _dot(v,w):
    return sum(a*b for a,b in zip(v,w))


def _unit(v):
    return _mul(v,1/hypot(*v))


def _cross(v,w):
    x,y,z=v
    a,b,c=w
    return y*c-z*b,z*a-x*c,x*b-y*a


def _aim(v,length,back):
    # The forearm carries a grip slightly forward of the elbow. Match
    # its rest direction exactly before posing the hand or held object.
    y=_unit(_mul(v,-1))
    z=(0,0,1) if abs(y[2])<.985 else (0,1,0)
    x=_unit(_cross(y,z))
    basis=transpose((x,y,_cross(x,y)))
    return product(basis,matrix((-degrees(atan2(back,length)),0,0)))


def solve(s,position,pole,tool=(0,0,0),fingers=(0,0,0)):
    """Solve the two arm links at authoring time. Points, elbow hints
    and the two wrist angles all live in the chest's moving frame."""
    origin=(s*SHOULDER,TOP,.12)
    delta=_sub(position,origin)
    d=hypot(*delta)
    u=TOP-ELBOW
    v=ELBOW-PALM
    length=hypot(u,.12)
    reach=hypot(v,.24)
    if not abs(length-reach)<d<length+reach:
        raise ValueError(('unreachable grip',position,d,length+reach))
    axis=_unit(delta)
    outward=_unit(_sub(pole,_mul(axis,_dot(pole,axis))))
    along=(d*d+length*length-reach*reach)/(2*d)
    bend=sqrt(length*length-along*along)
    elbow=_sub(_mul(axis,along),_mul(outward,-bend))
    a=_aim(elbow,u,.12)
    b=_aim(_sub(delta,elbow),v,.24)
    return (angles(a),angles(product(transpose(a),b)),angles(product(transpose(b),matrix(tool))),
            angles(product(transpose(b),matrix(fingers))))


def seat(p,i):
    from sect_youth_carry import POSES
    body,head,feet,right,left=POSES[i]
    clip=p.rig.clips['animation.'+p.role+'.at_ease']
    stand(clip,*feet)
    set_pose(clip,'body',body,(.86,1.16,.59),.073*i)
    set_pose(clip,'head',head,(1.23,2.43,1.06),.23*i)
    for side,name in SIDES:
        v=solve(side,*(right if side==1 else left))
        for channel,rotation in zip(('arm','fore','grip','hand'),v):
            set_pose(clip,channel+'_'+name,rotation)
    return clip


def pose(p,i):
    from sect_youth_carry import fidget
    clip=seat(p,i)
    fidget(p,i,clip)
