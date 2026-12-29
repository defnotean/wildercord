"""Sculpt the four haunted armours. Vertices are in sixteenths, +Y up, -Z ahead.

The edge, pommel and shield bones carry the actual contact surfaces. Keep
them in their respective grip frames. OathSteel reads these very cubes and
the same tracks on the logical server, including off-axis hooks and spikes.
"""
from math import cos, sin, pi, radians
from rig_art import Rig, ZERO, SIDES, arc
from oath_drill import drill
from oath_armour import greaves, vambraces


PALETTE={
    'night':'070814 131120 212435 403349 6a5061',
    'leather':'180f1a 321927 633328 9e5f3c e5955e',
    'mail':'0b0f20 1b1d30 333246 57506b 8b7a85',
    'iron':'110e1c 252334 494456 706779 aca1a2',
    'steel':'251e38 565672 898aa3 cdc5c4 fff0d3',
    'pearl':'4c3950 8f7b84 c7b9b5 f8e7d7 fffffa',
    'snow':'5c4448 a78274 d3bba4 f9e8cb fffaf2',
    'ermine':'936b61 b99485 ecd1b5 fff4e0 fffffb',
    'quill':'655575 988ba0 e6d3d6 fcf0e3 fffffb',
    'silk':'3a0b18 720b29 ad133d d32a4a ff635c',
    'ultramarine':'0a1030 111b5c 132b9e 2d54cf 6087f8',
    'old':'3c1923 693329 995935 d99a4b f7d16b',
    'gold':'632525 a7592f eaae4e ffda84 fff3ba',
    'sun':'965024 ffd374 ffffcd',
    'garnet':'260e22 510e24 8b1432 c42e40 f0754f',
    'wine':'190d1e 340f26 5e0e28 97142d de2a41',
    'red':'761527 e92f36 ffa75c',
    'rose':'d32932 ff8260 fffbe1',
    'navy':'0b0d21 171535 282451 403c7a 70619c',
    'ocean':'0a1023 142258 274393 4663d0 8aa5ff',
    'blue':'11132a 1b2752 334276 5b74ad a3b7e4',
    'lunar':'332946 646182 9f9cbd d0d8f5 f7ffff',
    'ice':'073158 126d9e 29bed1 86f6ff eaffff',
    'aqua':'0875aa 62f5ff d6ffff',
    'green':'091f27 103b3d 166152 319467 8ed382',
    'pine':'0b1522 11272e 163f3b 225941 3d9262',
    'eye':'e47920 ffc53d fffcc1',
    'amber':'984023 ff9f1c fff05f'
}


def smith(name):
    return Rig('overhaul/oathbound_'+name, PALETTE,
               {'eye':'eyes','rose':'eyes','aqua':'eyes','sun':'eyes',
                'red':'glow','amber':'glow','ice':'glow'})


def gem(part,x,y,z,size,inside='amber',rim='gold',depth=1.1):
    part.box(rim,x,y,z,size,size,depth,rz=45)
    part.box(inside,x,y,z-depth*.48,size*.64,size*.64,depth*.57,rz=45)


def sunburst(part,x,y,z,r,spokes=12,ring='gold',fire='amber',corona=None):
    for i in range(spokes):
        a=i*360/spokes
        q=(1 if i%2==0 else .77)*r
        part.beam(corona or ring,arc(x,y,r*.42,a,z),arc(x,y,q*.85,a,z),r*.126,.63)
        part.beam(corona or ring,arc(x,y,q*.77,a,z),arc(x,y,q,a,z),r*.062,.57)
    part.hoop(ring,x,y,z-.07,r*.39,r*.158,.88)
    part.box(ring,x,y,z-.09,r*.60,r*.60,.6,rz=45)
    for j in (-1,0,1):
        part.box(fire,x,y+j*r*.184,z-.33,(.57-.123*abs(j))*r,r*.187,.81)


def blade_grip(r,kind):
    # Closed fist in the same coordinate frame as every grip. The first
    # finger crosses the clasp. The free thumb lies inside the hand.
    palm=r.root.joint('sword',*ZERO)
    other=r.root.joint('off',*ZERO)
    for hand,side in ((palm,1),(other,-1)):
        w={'bastion':4.8,'champion':3.4,'falcon':3.5,'marshal':3.75}[kind]
        mat={'bastion':'iron','champion':'steel','falcon':'blue','marshal':'steel'}[kind]
        hand.box('mail',0,0,0,w,w*.88,w*1.18)
        hand.box(mat,.39*side*w,.05*w,0,w*.32,w*.94,w*1.08,rz=-side*8)
        for j in range(4):
            hand.box(mat,-.12*side*w,-.32*w,(j-1.5)*w*.302,w*.92,.47*w,.28*w)
            hand.box(mat,-.43*side*w,-.11*w,(j-1.5)*w*.302,.32*w,.48*w,.26*w,rz=side*8)
        hand.box(mat,-.35*side*w,w*.34,-.26*w,w*.52,w*.39,w*.6,ry=-22*side)
    loaf=palm.joint('ration',*ZERO)
    loaf.box('leather',0,.33,-2.14,2.89,2.46,4.6)
    loaf.box('old',0,.74,-2.17,2.56,2.53,4.31)
    for i in range(3):
        loaf.box('gold',-.07,2.07,-1-i*1.29,1.83,.29,.52,ry=27)
    loop=palm.joint('key_ring',*ZERO)
    for s,_ in SIDES:
        loop.box('old',s*.8,-1.55,-.67,.4,2.74,.52)
        loop.box('gold',0,s*1.22-1.55,-.67,1.88,.48,.44)
        loop.box('gold',s*.56,-4,-.72,.4,3.32,.53,rz=s*7)
        loop.box('old',s*1.18,-5.31,-.72,1.18,.57,.62)
    palm.joint('haft',*ZERO)
    # Folded issue blanket, fastened at the shoulders. Its axes follow
    # the reclining suit. No metal hips or spurs through the covers.
    quilt=r.root.joint('guard_quilt',0,0,0)
    colour={'falcon':'blue','marshal':'green','bastion':'navy','champion':'garnet'}[kind]
    trim='lunar' if kind=='falcon' else 'gold'
    top={'falcon':22.17,'marshal':26.78,'bastion':27.31,'champion':27.12}[kind]
    quilt.box(colour,0,top-14.66,-.66,18.64,29.68,10.73)
    quilt.box(colour,0,top-12,-4.46,16.66,25.03,5.37)
    quilt.box(colour,0,top-5,-6.11,14.52,10.73,4.26)
    quilt.box('ermine',0,top-1.33,-7.77,17.4,3.71,2.74)
    quilt.box('snow',0,top-3.61,-7.94,16.71,1.23,2.01)
    for sign,_ in SIDES:
        quilt.box(trim,sign*7.6,top-14.81,-6.63,1.03,21.98,1.39)
        quilt.box('iron',sign*8.4,top-17.62,-1.11,1.92,18.44,3.81)
        quilt.box(colour,sign*9.11,top-16.62,-.35,1.73,21.86,8.94)
        for row in range(3):
            quilt.box(trim,sign*1.76,top-7.29-row*3.95,-8.28+row*.48,
                      4.86,.77,.83,rz=sign*28)
    quilt.box(trim,0,top-25.03,-6.41,17.37,1.34,1.71)
    quilt.box(colour,0,top-27.12,-4.04,17.73,3.17,4.16)
    return palm,other


def duel_sword(r):
    palm,off=blade_grip(r,'champion')
    r.joints['haft'].box('wine',0,0,3.52,1.58,1.58,16.5)
    for j in range(9):
        r.joints['haft'].box('garnet',0,0,2.78+j*.97,1.68,1.68,.53,rx=-14)
    for k in (-3.15,10.6,11.6):
        r.joints['haft'].box('gold',0,0,k,2.07,2.07,.73,rz=45)
    pom=palm.joint('pommel',*ZERO)
    pom.box('gold',0,0,13.37,2.92,3.66,3.66,rx=45)
    for s,_ in SIDES:
        pom.box('red',s*1.51,0,13.37,.57,2.16,2.16,rx=45)
        # Swept quillons turn back in on themselves above the ricasso.
        r.joints['haft'].path('old',[(0,s*1.15,-4.38),(0,s*5.3,-3.36),(0,s*7.29,-3.99),
                         (0,s*8.4,-5.82),(0,s*7.8,-7.56)],1.89,1.77)
        r.joints['haft'].path('gold',[(0,s*1.24,-4.36),(0,s*5.3,-3.36),(0,s*7.3,-3.99),
                          (0,s*8.39,-5.82),(0,s*7.8,-7.53)],2.14,1.17)
        r.joints['haft'].box('gold',0,s*7.48,-7.76,1.33,1.37,1.61,rx=s*29)
        r.joints['haft'].beam('gold',(0,s*1.61,-4.9),(0,s*3.13,-10.56),1.48,1.1)
        r.joints['haft'].beam('gold',(0,s*1.63,-5.11),(0,s*.54,-11.6),1.63,1.18)
        r.joints['haft'].box('old',0,s*4.21,-3.64,2.32,1.05,2.48,rx=-s*17)
    r.joints['haft'].box('gold',0,0,-4.92,3.01,4.53,4.53,rx=45)
    for s,_ in SIDES:
        r.joints['haft'].box('red',s*1.65,0,-4.92,.53,2.82,2.82,rx=45)
        r.joints['haft'].box('rose',s*1.94,.61,-4.95,.24,.64,1.24,rx=45)
    edge=palm.joint('edge',*ZERO)
    edge.box('iron',0,0,-10.34,1.51,3.02,8.38)
    edge.box('steel',0,0,-13.38,1.75,3.78,2.15,rz=45)
    edge.box('steel',0,0,-34.14,1.39,3.66,40.23)
    # A dark red fuller, opposing bevels and silver foible.
    edge.box('wine',0,0,-33.54,1.50,1.04,41.62)
    edge.box('red',0,0,-32.67,1.56,.47,38.44)
    for s,_ in SIDES:
        edge.box('lunar' if s<0 else 'pearl',0,s*2.11,-34.21,.87,.75,40.13)
        edge.box('pearl',0,s*2.51,-34.19,.37,.24,40.12)
        edge.box('iron',0,s*1.69,-11.92,1.29,1.4,3.1,rx=s*33)
        edge.beam('pearl',(0,s*1.12,-12.36),(0,s*4.69,-9.84),.86,1.02)
        edge.beam('pearl',(0,s*2.31,-54),(0,s*.15,-61.88),.63,.57)
    for i in range(8):
        edge.box('steel',0,0,-54.65-i*.92,1.31-i*.119,4.27-.527*i,1.02)
    edge.box('pearl',0,0,-62.05,.46,.4,.95)
    return palm,off


def radiant_sword(r):
    palm,off=blade_grip(r,'marshal')
    r.joints['haft'].box('pine',0,0,1.65,1.67,1.67,11.42)
    for k in (3.27,4.75,6.28,-2.78):
        r.joints['haft'].box('gold',0,0,k,2.16,2.16,.62,rz=45)
    pom=palm.joint('pommel',*ZERO)
    pom.box('gold',0,0,7.94,2.97,2.62,2.62,rx=45)
    for s,_ in SIDES:
        r.joints['haft'].beam('gold',(0,0,-4.66),(0,s*5.6,-3.38),1.57,1.28)
        r.joints['haft'].box('gold',0,s*5.98,-3.32,1.7,1.72,1.72,rx=45)
        r.joints['haft'].box('sun',0,s*6.29,-3.88,.88,.97,.97,rx=45)
        r.joints['haft'].beam('old',(0,s*2.11,-4.33),(0,s*1.65,-10.74),1.19,.76)
        r.joints['haft'].box('gold',0,s*2.04,-7.8,1.3,1.18,1.2,rx=45)
    r.joints['haft'].box('gold',0,0,-4.9,2.79,4.16,4.16,rx=45)
    for s,_ in SIDES:
        r.joints['haft'].box('garnet',s*1.47,0,-4.92,.48,2.34,2.34,rx=45)
        r.joints['haft'].box('amber',s*1.75,0,-4.92,.3,1.48,1.48,rx=45)
    edge=palm.joint('edge',*ZERO)
    edge.box('gold',0,0,-22.36,1.08,3.02,32.21)
    edge.box('amber',0,0,-23.09,1.21,2.21,31.12)
    edge.box('sun',0,0,-24.4,1.26,.72,29.33)
    for s,_ in SIDES:
        edge.box('sun',0,s*1.47,-23.44,.51,.39,30.62)
        edge.beam('sun',(0,s*1.48,-38.56),(0,0,-45.43),.53,.42)
    for j in range(6):
        edge.box('amber',0,0,-39-j*1.06,.96-j*.11,2.72-j*.447,1.29)
    return palm,off


def keep_mace(r):
    palm,off=blade_grip(r,'bastion')
    r.joints['haft'].box('leather',0,0,-4.56,2.48,2.48,22.56)
    for i in range(6):
        r.joints['haft'].box('iron',0,0,-9.89+i*2.71,2.56,2.57,1.11,rx=-8)
    for i in (-13.22,-10.8,-3.57,4.93):
        r.joints['haft'].box('gold',0,0,i,3.31,3.31,1.33,rz=45)
    r.joints['haft'].box('old',0,0,6.74,3.48,3.48,1.98)
    edge=palm.joint('edge',*ZERO)
    edge.box('old',0,0,-18.13,7.72,7.72,8.07)
    edge.box('gold',0,0,-18.13,7.46,7.46,7.17,rz=45)
    for j in range(8):
        a=j*45
        x,y,_=arc(0,0,4.37,a)
        edge.box('gold',x,y,-18.18,2.43,2.67,4.94,rz=a)
        for n in range(3):
            x,y,_=arc(0,0,5.67+n*1.02,a)
            edge.box('old' if n==0 else 'gold',x,y,-18.13,1.15,2.12-.72*n,2.36-.77*n,rz=a)
    edge.box('gold',0,0,-22.86,5.68,5.68,1.52,rz=45)
    for n in range(4):
        edge.box('gold',0,0,-24.03-1.03*n,4.41-n*1.26,4.41-n*1.26,1.12,rz=45)
    return palm,off


def storm_glaive(r):
    palm,off=blade_grip(r,'falcon')
    r.joints['haft'].box('blue',0,0,-13.21,1.93,1.93,56.4)
    for z in (12.64,4,-5,-12,-21,-31,-39.84):
        r.joints['haft'].box('lunar',0,0,z,2.46,2.46,1.5,rz=45)
        r.joints['haft'].box('iron',0,0,z+.85,2.48,2.48,.51,rz=45)
    r.joints['haft'].box('steel',0,0,15.11,2.81,2.81,2.21,rz=45)
    for j in range(4):
        r.joints['haft'].box('lunar',0,0,16.6+1.11*j,2.44-.71*j,2.44-.71*j,1.21,rz=45)
    edge=palm.joint('edge',*ZERO)
    edge.box('iron',0,0,-46.32,2.83,3.81,11.47)
    # Splintered beak, a hooked upper spur and a hollow lower blade
    # edged with successive strips of storm glass.
    edge.path('blue',[(0,1.37,-44.6),(0,4.1,-46.8),(0,6.5,-45.9),(0,8.3,-43.1),
                       (0,9.8,-39.6),(0,10.16,-36.58)],1.85,1.79)
    edge.path('lunar',[(0,5.63,-50.11),(0,8.1,-47.25),(0,10.18,-42.9),
                       (0,10.99,-39.61),(0,10.53,-35.54)],1.06,1.09)
    edge.beam('ice',(0,1.9,-49.7),(0,6.19,-50.11),1.64,1.7)
    for j in range(5):
        edge.box('steel',0,2.55+j*1.55,-47.52+j*1.03,1.24,1.76,4.27+j*.29,rx=20)
    edge.beam('blue',(0,-1.61,-45.12),(0,-6.52,-46.27),1.81,2.24)
    for i in range(12):
        a=radians(i*9-101)
        y,z=12.73*sin(a),-38.64-12.73*cos(a)
        e=radians(i*8.5-96)
        p,q=9.11*sin(e),-37.82-9.11*cos(e)
        edge.beam('ice',(0,p,q),(0,y,z),1.53,2.27,lap=.48)
        edge.box('aqua',0,y,z,.83,2.45,.65,rx=101-i*9)
        if i>=2:
            edge.box('blue',0,p,q,1.81,2.12,2.12,rx=-i*8.5)
    for j in range(7):
        edge.box('lunar',0,0,-50.53-1.95*j,1.65-.17*j,3.06-.44*j,2.11,rz=45)
    edge.box('lunar',0,0,-45.34,3.09,4.83,4.83,rx=45)
    for s,_ in SIDES:
        edge.box('blue',s*1.57,0,-45.34,.71,3.2,3.2,rx=45)
        edge.box('aqua',s*1.94,0,-45.34,.51,1.87,1.87,rx=45)
    # The collar of the crescent is forged onto the cutting edge.
    # The upper hook is blued steel, with a lower band of ice glass.
    for i in range(8):
        a=radians(i*10-79)
        p,q=6.99*sin(a),-39.61-6.99*cos(a)
        v,w=10.83*sin(a),-38.72-10.83*cos(a)
        edge.beam('ice',(0,p,q),(0,v,w),1.88,1.68,lap=.51)
        edge.box('aqua',0,v,w,1.95,1.77,.58,rx=79-i*10)
    edge.path('quill',[(0,2.07,-50.23),(0,5.07,-48.86),(0,6.79,-51.18),
                (0,7.34,-53.13)],1.82,1.57)
    edge.path('ice',[(0,1.64,-50.75),(0,4.01,-49.71),(0,6.27,-51.62),
                (0,7.01,-53.45)],1.94,1.29)
    return palm,off

def sun_anvil(off):
    board=off.joint('board',*ZERO)
    board.box('leather',0,0,-3.78,7.53,8.85,3.31)
    # Faceted iron slab. Crenellations are solid, including their rim.
    board.box('iron',0,0,-5.24,13.1,28,2.25)
    board.box('mail',0,0,-6.39,12.87,26.3,.56)
    for s,_ in SIDES:
        board.box('iron',s*7.11,0,-4.61,2.78,27.5,2.3,ry=-s*26)
        board.box('gold',s*8.37,0,-4.14,1.23,28.5,2.86,ry=-s*26)
        board.box('old',s*6.09,0,-6.08,.68,27.2,.86)
        for i in (-10,-6,0,6,10):
            board.box('gold',s*6.17,i,-6.83,.58,.67,.36)
        for i in (-8,8):
            board.box('old',s*8.39,i,-4.17,1.61,2.66,3.41,ry=-s*26)
        board.box('gold',0,s*13.54,-5.32,14.54,1.52,3.37)
        for j in range(-2,3):
            x=j*3.82
            z=-5.29 if abs(j)<2 else -4.51
            board.box('gold',x,s*14.93,z,2.13,3.45,2.7)
            board.box('old',x,s*14.92,z-1.36,1.09,1.81,.32)
    for a in range(0,181,18):
        board.beam('gold',arc(0,.3,3.58,a,-7),arc(0,.3,5.32+5*sin(radians(a))**2,a,-7),.62,.54)
    for i in range(5):
        board.box('amber',0,.3+i*.68,-7.08,6.31-.28*i*i,.77,.98)
    board.box('gold',0,-.93,-7.16,11.55,1.58,1.16)
    for i,w in enumerate((9,7,4.8,3.31,3.16,5.15,7.5)):
        board.box('old' if i in (0,4) else 'gold',0,-2.21-i*.94,-7.09,w,1.04,1.01)
    gem(board,0,-2.21,-7.72,1.83)
    return board


def mirror_shield(off):
    board=off.joint('board',*ZERO)
    board.box('old',0,0,-2.78,6.9,7,2.29)
    rim=[(-2.9,-10,-4.83),(-6.83,-2,-4.83),(-6.83,5,-4.83),(-3,9,-4.83),
         (3,9,-4.83),(6.83,5,-4.83),(6.83,-2,-4.83),(2.9,-10,-4.83)]
    for i in range(20):
        w=6.55 if 8<=i<=15 else (2.72+.48*i if i<8 else 6.55-.92*(i-15))
        board.box('pine' if i<10 else 'green',0,i-10.09,-4.26,2*w,1.06,2.6)
    board.path('gold',rim+[rim[0]],.98,2.73,lap=.46)
    board.box('pearl',0,-.73,-5.66,3.21,18.23,1.07)
    board.box('pearl',0,.14,-5.56,13.27,2.37,1.04)
    for s,_ in SIDES:
        board.box('gold',s*1.65,-.61,-6.14,.49,17.99,.67)
        board.box('gold',0,s*1.39,-6.11,13.44,.46,.59)
        for t,_ in SIDES:
            board.beam('gold',(0,0,-6.21),(s*5.16,t*5.16,-6.21),.39,.66)
    board.box('gold',0,0,-6.34,3.28,3.28,1.35,rz=45)
    board.hoop('old',0,0,-6.44,2.73,1.05,1.3)
    board.hoop('gold',0,0,-6.68,2.4,.51,1.31)
    gem(board,0,0,-7.31,2.74,'sun','gold')
    return board


def walking_keep():
    from oath_armour_keep import bastion
    r=smith('bastion')
    greaves(r,'bastion')
    vambraces(r,'bastion')
    _,off=keep_mace(r)
    sun_anvil(off)
    bastion(r)
    return drill(r,'bastion')

def crimson_duelist():
    from oath_armour_crimson import champion
    r=smith('blade_champion')
    greaves(r,'champion')
    vambraces(r,'champion')
    duel_sword(r)
    champion(r)
    return drill(r,'champion')

def storm_falcon():
    from oath_armour_falcon import falcon
    r=smith('halberdier')
    greaves(r,'falcon')
    vambraces(r,'falcon')
    storm_glaive(r)
    falcon(r)
    return drill(r,'falcon')

def dawn_regent():
    from oath_armour_marshal import marshal
    r=smith('banner_marshal')
    greaves(r,'marshal')
    vambraces(r,'marshal')
    _,off=radiant_sword(r)
    mirror_shield(off)
    marshal(r)
    return drill(r,'marshal')
