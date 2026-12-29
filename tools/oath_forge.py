"""Sculpt the four haunted armours. Vertices are in sixteenths, +Y up, -Z ahead.

The edge, pommel and shield bones carry the actual contact surfaces. Keep
them in their respective grip frames. OathSteel reads these very cubes and
the same tracks on the logical server, including off-axis hooks and spikes.
"""
from math import cos, sin, pi, radians
from rig_art import Rig, ZERO, SIDES, arc
from oath_drill import drill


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


def greaves(r,kind):
    bulk=kind=='bastion'
    falcon=kind=='falcon'
    regent=kind=='marshal'
    metal,trim,width,hip,feet,depth={
        'bastion':('iron','gold',8.1,16.6,8.7,4.05),
        'champion':('steel','pearl',4.06,18.23,4.87,5.41),
        'marshal':('pearl','gold',4.96,18.62,7.03,2.54),
        'falcon':('blue','lunar',4.65,13.5,10.47,4.33)
    }[kind]
    for s,n in SIDES:
        x=s*feet
        z=-s*depth
        upper=r.root.joint(n+'_thigh',s*width*.68,hip,0)
        foot=upper.joint(n+'_greave',x,8.5 if bulk else 9.68,z-2.15)
        knee=foot.point
        boot=foot.joint(n+'_boot',x*1.25 if falcon else x,2.18,z)
        upper.beam('mail',upper.point,knee,width*.92,width)
        upper.beam(metal,(s*width*.84,hip-2,-.65*z),knee,width*.83,width*.96)
        if bulk:
            upper.box('iron',x*.79,12.21,z*.7,8.38,6.55,9.05,rx=11,rz=9*s)
            upper.box('old',x*.81,13.7,z*.7,8.92,1.2,9.32,rx=11,rz=9*s)
        if falcon:
            foot.beam('iron',knee,(x*1.11,4.67,z+2.5),4.32,4.87)
            foot.beam('blue',(x*1.11,4.67,z+2.5),(x*1.25,1.77,z),3.2,3.71)
            foot.beam('lunar',(x*1.12,4.7,z+2.11),(x*1.3,6.17,z+4.8),1.32,1.32)
            boot.box('blue',x*1.25,1.75,z-1.16,6.32,2.63,6.37,ry=-s*21)
            for j in range(-1,2):
                tx=x*1.25+j*2.07
                boot.box('steel',tx,1.25,z-4.01+abs(j)*.37,1.57,2.17,3.17,rx=7)
                boot.box('lunar',tx,.61,z-5.87+abs(j)*.36,1,.98,1.44,rx=-22)
        else:
            foot.box(metal,x,6.07,z,width*.96,7.72,width*1.04,rx=-11)
            boot.box('mail',x,2.24,z,width*1.04,2.01,width*1.17)
            boot.box(metal,x,1.61,z-width*.29,width*1.11,2.93,width*1.48)
            boot.box(trim,x,1.97,z-width*.83,width*1.07,1.65,width*.71,rx=-21)
            boot.box(trim if bulk else 'iron',x,.59,z-width*.3,width*1.14,.94,width*1.8)
            boot.box(trim,x,3.17,z-.26,width*1.09,1.09,width*1.17,rx=-13)
            foot.beam(trim,(x,2.77,z-width*.55),(x,8.68,z-width*.68),.61 if not bulk else 1.77,.84)
        foot.box(metal,*knee,width*1.16,width*.98,width*.87,rx=7)
        if bulk:
            # Deeply stepped sabaton and a separate gilded knee collar.
            for i in range(3):
                boot.box('iron',x,1.74+i*.63,z-8.26+i*1.77,8.41,.88,3.62,rx=-11)
                boot.box('gold',x,1.46+i*.62,z-9.73+i*1.77,8.62,.57,1.19,rx=-11)
            for j in (-1,1):
                foot.box('old',x+3.85*j,5.98,z-3.47,.91,4.07,1.21,rx=-12)
                foot.box('gold',x+3.98*j,5.12,z-3.98,1.16,.92,.74)
                foot.box('gold',x+3.33*j,8.72,z-5.62,1,1.06,.62,rz=45)
                foot.box('gold',x+3.26*j,10.51,z-6.08,2.37,2.07,1.27)
            foot.box('gold',x,9.52,z-6.17,2.85,2.85,1.31,rz=45)
            foot.box('old',x,8.27,z-6.23,1.76,1.98,1.36)
            foot.box(trim,x,knee[1]+1.87,knee[2],9.98,1.31,7.52)
            foot.box('old',x,knee[1]-2.26,knee[2],9.92,1.22,7.53)
        else:
            foot.box(trim,x,knee[1]+.77,knee[2]-width*.45,width*.73,width*.73,1.44,rz=45)
            foot.box(metal,x,knee[1]+.43,knee[2]-width*.47,width*.54,width*.54,1.57,rz=45)
            foot.beam(trim,(x,knee[1]+1,knee[2]-width*.46),(x,knee[1]+4.78,knee[2]-width*.52),1.06,1.15)
            if regent:
                foot.box('gold',x,knee[1]-1.86,knee[2],5.77,.78,4.41)

def vambraces(r,kind):
    metal,trim,w,length={
        'bastion':('iron','gold',6.69,9.83),
        'marshal':('pearl','gold',4.39,8.34),
        'champion':('steel','pearl',3.87,8.32),
        'falcon':('blue','lunar',4.3,9.4)
    }[kind]
    for side,n in SIDES:
        arm=r.root.joint(n+'_arm',*ZERO)
        fore=r.root.joint(n+'_cuff',*ZERO)
        arm.box('mail',0,-length*.48,0,w*.86,length,w*.92)
        arm.box(metal,0,-length*.43,0,w*1.14,length*.57,w*1.14)
        arm.box(trim,0,-length*.57,0,w*1.18,.69,w*1.18)
        arm.box('iron',0,-length*.92,0,w*.91,w*.87,w*.96)
        fore.box('mail',0,-length*.45,0,w*.78,length*.96,w*.78)
        fore.box(metal,0,-length*.39,0,w*.98,length*.64,w*.99)
        fore.box(trim,0,-length*.69,0,w*1.05,.72,w*1.08)
        fore.box(metal,0,-length*.2,0,w*1.16,length*.37,w*1.18)
        fore.box(trim,0,-length*.073,0,w*1.19,.65,w*1.21)
        fore.box(metal,0,-.78,-w*.59,w*.76,w*.76,1.17,rz=45)
        if kind in ('falcon','champion'):
            fore.path(trim,[(0,-3.22,-w*.59),(0,.5,-w*.76),(0,3.4,-w*1.03)],1.22,1.18)
            fore.box('lunar',0,-length*.444,-w*.49,.5,length*.51,.66)
        else:
            fore.box('gold',side*w*.42,-length*.51,0,1.31,length*.61,w*.24)
            gem(fore,0,-.69,-w*.7,w*.49,'old' if kind=='bastion' else 'amber')


def walking_keep():
    r=smith('bastion')
    greaves(r,'bastion')
    vambraces(r,'bastion')
    palm,off=keep_mace(r)
    sun_anvil(off)
    body=r.root.joint('breast',0,15.5,0)
    body.box('mail',0,19.47,0,16.67,10.17,12.33)
    body.box('iron',0,24.55,0,19.22,9.66,13.91)
    body.box('navy',0,22.52,-6.93,11.75,10.41,1.45)
    for s,n in SIDES:
        body.box('old',s*5.67,22.53,-7.49,1.03,10.25,1.09)
        body.beam('gold',(s*1.19,20.51,-7.95),(s*4.89,21.26,-7.95),.72,.85)
        body.beam('gold',(s*1.38,22.26,-7.95),(s*3.27,24.39,-7.95),.73,.66)
        body.box('iron',s*9.03,25.9,.17,8.63,9.26,13.86,rz=-s*7)
        body.box('old',s*9.21,24.2,.17,9.1,1.02,14.03,rz=-s*7)
        body.box('iron',s*10.47,27.86,.18,10.94,6.31,14.24,rz=-s*17)
        body.box('gold',s*10.94,26.37,.13,11.41,1.08,14.63,rz=-s*17)
        # The broad, raised ermine ruff rests on the pauldron, with
        # three banks of distinct locks turning over the outside.
        for j in range(7):
            a=5.17+j*1.76
            x=s*a
            y=33.84-.39*j-.11*j*j
            body.box('snow',x,y,-.86,4.29,4.61,12.07,rz=s*(21-j*7))
            for i in range(3):
                u=x+s*(i*.53-.52)
                top=y+1.77-i*.76+(j%2)*.49
                front=-4.9-1.78*i
                body.beam('ermine',(u,top,front),(u+s*2.19,top-.99-i*.24,front-1.17),2.07,2.38)
                body.beam('ermine' if i!=1 else 'snow',(u+s*1.64,top-1.02,front-.88),
                          (u+s*3.07,top-2.23-.42*i-.18*(j%3),front-1.69),1.25,1.19)
        # A double mantle of heavy, irregular fox fur tufts
        for j in range(6):
            x=s*(4.72+j*1.98)
            y=31.77-.87*j
            body.box('snow',x,y,0,4.69,5.07,14.26,rz=s*(27-j*6))
            body.box('snow',x,y+.74,-6.09,3.34,3.37,4.3,rz=s*(7+j*9))
            body.beam('snow',(x,y+.34,-6.8),(x+s*2.17,y-2.66-(j%2)*.97,-8.12),2.31,1.86)
            body.beam('snow',(x+s*1.59,y-1.58,-7.77),(x+s*2.97,y-3.61-(j%2)*.92,-8.38),1.14,1.07)
            body.beam('snow',(x,y+1,5.27),(x+s*2.2,y-2.9,7.86),2.7,2.17)
        body.box('old',s*6.4,27.97,-8.35,3.83,3.83,1.36,rz=45)
        body.hoop('gold',s*6.4,27.97,-9.21,1.86,.63,.6,n=8)
        gem(body,s*6.4,27.97,-9.18,1.74)
        skirt=body.joint(n+'_fold',s*6.43,17,0)
        skirt.box('navy',s*9.17,11.63,0,4.68,10.91,12.36,rz=s*24)
        skirt.box('gold',s*11.02,6.92,0,4.89,1.29,12.69,rz=s*24)
        skirt.box('navy',s*8.26,16.73,8.18,9.96,24.03,3.21,rx=-18,rz=s*14)
        skirt.box('old',s*11,5.54,11.76,10.15,1.61,3.53,rx=-18,rz=s*14)
    body.path('gold',[(-5.49,27.92,-8.15),(-2.14,26.39,-8.22),(2.14,26.39,-8.22),(5.49,27.92,-8.15)],.74,.76)
    sunburst(body,0,22.14,-8.11,3.77,10,'gold','old')
    body.box('gold',0,21.22,-7.95,3.24,2.27,.94)
    body.box('leather',0,17,-.42,19.34,3.45,14.33)
    body.box('gold',0,16.92,-7.93,6.83,3.53,1.16)
    body.box('iron',0,16.91,-8.54,5.32,2.68,1.24)
    gem(body,0,16.93,-9.25,1.64,'old')
    body.box('navy',0,10.14,-6.28,6.86,11.51,1.63)
    body.box('gold',0,5.09,-6.49,7.14,.98,1.86)
    for x in (-2.83,0,2.83):
        body.box('old',x,6.16,-7.04,1.24,1.99,.71)
    helm=body.joint('mask',0,30,-1)
    helm.box('iron',0,34,-1.38,10.27,10.6,9.76)
    helm.box('night',0,34,-6.42,9.98,3.5,1.29)
    helm.box('iron',0,35.97,-6.32,11.12,1.34,1.79)
    helm.box('gold',0,31.63,-6.63,10.91,1.21,1.25)
    helm.box('eye',0,34.21,-7.19,6.29,.76,.51)
    helm.box('amber',0,33.23,-7.2,1.06,2.85,.63)
    helm.box('gold',0,38.02,-1.43,11.24,1.37,10.54)
    for s,n in SIDES:
        for j in (-1,0,1):
            helm.box('gold',j*4.44,39.71,-1.43+s*4.53,1.99,3.13,1.77)
        helm.box('gold',s*4.73,39.61,-1.43,1.67,2.91,1.73)
        helm.box('iron',s*4.67,33.73,-6.39,1.66,4.69,2.23,rz=-s*8)
    for j in range(-2,3):
        helm.box('gold',j*2.23,40.01,-6.22,1.26,3.59 if j%2==0 else 1.9,1.4)
        helm.box('old',j*2.23,39.31,-6.97,.45,1.78,.46)
    gem(helm,0,38.63,-6.99,1.63,'amber')
    return drill(r,'bastion')

def crimson_duelist():
    r=smith('blade_champion')
    greaves(r,'champion')
    vambraces(r,'champion')
    duel_sword(r)
    body=r.root.joint('breast',0,17,0)
    body.box('mail',0,22,.23,8.54,10.39,6.23)
    for j in range(4):
        body.box('steel',0,20.03+j*1.69,0,8.71+j*.64,2.65,6.92+j*.36)
        for s,_ in SIDES:
            body.box('pearl',s*2.27,19.9+j*1.65,-3.67-j*.18,5,.84,.66,rz=s*22)
    body.box('steel',0,26.33,-.05,11.89,5.71,8.14)
    body.box('pearl',0,25.23,-4.36,1.25,6.39,1.01,rz=13)
    body.box('wine',0,24.34,-5.02,14.66,3.32,1.78,rz=-37)
    body.box('garnet',0,25.17,-5.66,14.77,1.22,.91,rz=-37)
    body.box('wine',0,19.03,.04,11.93,2.67,8.81,rz=9)
    body.box('gold',0,18.66,-4.53,9.66,.61,1.01,rz=9)
    gem(body,.86,18.65,-5.13,2.69,'garnet')
    for s,n in SIDES:
        body.box('steel',s*6.34,27.24,-.29,5.21,4.76,7.47,rz=-s*23)
        for j in range(3):
            x=s*(6.55+j*.92)
            y=28.32-j*1.41
            z=j*.07
            body.box('steel',x,y,z,5.1-j*.52,2.56,8.08,rz=-s*31)
            body.box('pearl',x+s*.25,y+.65,z,5.3-j*.54,.64,8.21,rz=-s*31)
        body.beam('gold',(s*4.43,27.13,-4.24),(s*7.6,29.54,-4.24),.62,.51)
        body.beam('gold',(s*6.71,28.85,-4.24),(s*10.09,26.63,-4.24),.57,.52)
        # Tassets swing away from the leading knee.
        skirt=body.joint(n+'_fold',s*4.73,18.72,0)
        for j in range(4):
            x=s*(4.96+j*.76)
            y=17.1-j*1.94
            skirt.box('steel',x,y,.19,4.12-j*.43,3.6,7.71-j*.34,rz=s*29)
            skirt.box('pearl',x+s*.53,y-.9,.19,4.18-j*.46,.61,8.08-j*.36,rz=s*29)
        # Two separated, gold-tipped tails. Segments are offset toward
        # the trailing shoulder to expose the hips in the guard.
        cape=body.joint(n+'_mantle',s*3.33,28,3.37)
        # Two overlapping folds along a continuous cast hem. The dark
        # cloth beneath the fold closes gaps even on the widest turn.
        rail=[(s*(3.35+j*1.33)-j*4.31,26.43-j*(3.82 if s>0 else 2.84),
               4.77+j*1.36) for j in range(7)]
        for j,(a,b) in enumerate(zip(rail,rail[1:])):
            width=7.41+j*.91
            cape.beam('wine' if j<3 else 'garnet',a,b,width,2.1,1.24)
            cape.beam('wine',(a[0]+s*1.45,a[1],a[2]-.73),
                      (b[0]+s*1.45,b[1],b[2]-.73),width*.31,1.32,.91)
        ux,uy=(-.48,.88) if s<0 else (.85,-.51)
        for edge in (-1,1):
            hem=[(x+edge*(3.1+j*.327)*ux,y+edge*(3.1+j*.327)*uy,z-.39) for j,(x,y,z) in enumerate(rail)]
            cape.path('old',hem,1.13,1.88,.62)
            cape.path('gold',[(x,y,z-.82) for x,y,z in hem],.64,.8,.34)
        x,y,z=rail[-1]
        cape.beam('gold',(x-ux*5.1,y-uy*5.1,z),(x+ux*5.1,y+uy*5.1,z),.88,2.14)
        x,y,z=rail[-2]
        gem(cape,x,y,z-1.17,2.21,'wine','gold')
        for v in (-1,1):
            cape.path('gold',[(x,y,z-1.48),(x+1.24*v,y+1.58,z-1.66),
                       (x+2.19*v,y+1.69,z-1.62),(x+2.7*v,y+1.05,z-1.5)],.61,.69)
        cape.beam('silk',(-4,24,7.11),(-18+s*5.61,6.,10.61),11.01,1.21)
        cape.beam('wine',(-1,24,7.31),(-10+s*4.78,4.61,9.46),9.63,1.31)
        for i in (range(4) if s<0 else []):
            x=-8.14-i*4.04
            y=20.67-i*3.07
            cape.box('silk' if i<2 else 'garnet',x-4.13,y,9,12.8,8.52,2.89,rz=18)
            cape.beam('wine',(x,y+2.22,7.26),(x-6.44,y-1.77,8.11),1.87,1.99)
            cape.beam('silk',(x+2.11,y+3.18,6.71),(x-5.94,y-1.77,7.81),1.11,.74)
    gem(body,-4.39,27.65,-5.6,2.66,'red')
    body.box('wine',0,12.12,-4.25,5.63,12.66,1.46,rx=9,rz=-9)
    for s,_ in SIDES:
        body.box('gold',s*2.67,12.12,-4.93,.64,12.78,.59,rx=9,rz=-9)
        body.beam('gold',(0,8,-5.6),(s*1.43,9.82,-5.61),.51,.52)
    body.box('gold',-.72,5.82,-5.28,5.91,.72,.83,rz=7)
    head=body.joint('mask',0,28.27,-.46)
    head.box('mail',0,30.22,-.45,6.98,4.85,6.99)
    head.box('iron',0,33.5,-.71,7.75,7.57,7.42)
    head.box('night',0,33,-4.56,7.62,5.32,.77)
    for s,n in SIDES:
        head.box('steel',s*3.42,33.25,-.68,2.38,8.47,7.85,rz=-s*6)
        head.box('pearl',s*1.99,35.86,-4.73,4.85,2.44,1.82,rz=s*26)
        head.box('steel',s*2.66,31.03,-4.62,3.27,4.14,1.67,rz=-s*12)
        head.box('pearl',s*1.14,31.37,-5.33,.56,4.65,.68,rz=-s*8)
        head.beam('red',(s*3.93,34.58,-5.67),(0,33.12,-5.95),.81,.79)
        head.beam('rose',(s*2.64,34.11,-6.02),(0,33.08,-6.23),.37,.37)
        head.beam('lunar',(s*3.76,35.63,-3.36),(s*2.76,38.51,-.26),2.74,2.26)
    head.box('red',0,31.76,-5.82,.86,3.86,.82)
    head.box('pearl',0,36.44,-5.41,2.36,2.36,1.38,rz=45)
    head.box('steel',0,37.68,-.52,4.17,2.16,7.36)
    for i in range(4):
        head.box('pearl',0,37.3+i*1.03,-4.32+i*.47,3.18-i*.82,1.91,2.58,rx=24)
        head.box('lunar',0,37.3+i*1.09,-5.68+i*.47,1.08-i*.24,1.97,.54,rx=24)
    head.box('gold',0,38.84,-.14,2.26,1.71,2.39)
    plume=head.joint('crest',0,39.26,-.21)
    points=[(0,39,0),(-1,42.14,1.25),(-4.2,43.13,3.12),(-7.31,42.1,5),
            (-10.42,39.26,6.44),(-14.8,38.11,7.3),(-18,39.03,8.71),
            (-22,38.81,10.06),(-25.57,36.51,10.83),(-27.12,34.24,11.21)]
    plume.path('wine',[(x,y-.73,z) for x,y,z in points],3.56,3.33)
    plume.path('garnet',points,2.64,3.22)
    plume.path('garnet',[(x,y+1.04,z-.43) for x,y,z in points[1:]],1.34,1.89)
    plume.path('wine',[points[6],(-21,34,10),(-24,31.2,12),(-25,27.6,12),
                       (-23,24.88,12),(-23.1,22.57,12),(-25.24,21.36,12)],1.82,1.44)
    arc=[(0,39.3,.3),(-1.3,42.5,1),(-3.34,44.07,2.5),(-6.97,44.82,3.34),
         (-9.26,44.02,4),(-13.27,40.31,5.21),(-16.6,39.71,5.93),(-21,40.53,6.43),
         (-25.3,41.04,7.07),(-28.3,40.42,7.61),(-31.41,38.02,8)]
    plume.path('wine',arc,4.92,4.27,1.49)
    plume.path('garnet',[(x,y+1.39,z-1.26) for x,y,z in arc],3.48,2.81,.92)
    plume.path('silk',[(x,y+2.02,z-2.41) for x,y,z in arc],1.66,1.12,.59)
    plume.path('silk',[(x,y+3.64,z-1.69) for x,y,z in arc[6:]]+[(-34,38.2,8)],.84,.83)
    plume.path('wine',[arc[4],(-13,34,4),(-16,32,6),(-21,30,7),(-25,30.4,8),
                       (-29,29,8.4),(-31.6,26,9),(-31.7,23,9),(-29.7,20.3,9.2)],3.3,3.21,1.18)
    plume.path('silk',[(-17,33,4.1),(-23,32,5),(-28,32.07,7.41),(-31,30.84,8.6),
                 (-34.54,27,8.63),(-34,23.31,8.97),(-31,21.39,8.2)],1.43,1.27)
    return drill(r,'champion')

def storm_falcon():
    r=smith('halberdier')
    greaves(r,'falcon')
    vambraces(r,'falcon')
    storm_glaive(r)
    body=r.root.joint('breast',0,13.5,0)
    body.box('mail',0,19,.36,9.67,12.53,7.3)
    for j in range(4):
        body.box('blue',0,16.53+2.23*j,0,9.06+j*1.44,3.26,8.37+j*.54)
        for s,_ in SIDES:
            body.beam('lunar',(0,16+j*2.23,-4.26-j*.28),
                      (s*(4.25+j*.64),18.77+j*2.23,-4.26-j*.28),.68,.91)
    body.box('ocean',0,16.49,-4.61,4.12,7.27,1.71,rz=12)
    gem(body,0,17.59,-5.53,2.43,'ice')
    body.box('iron',0,14,-.15,11.87,2.14,8.63)
    body.box('ocean',0,9.55,-4.25,4.42,10.47,1.45,rx=17,rz=12)
    for s,n in SIDES:
        body.beam('pearl',(-1.04,5.49,-6.24),(s*2.74,8.98,-5.64),.71,.47)
        body.box('steel',s*6.76,24.11,.64,6.84,5.92,8.21,rz=-s*25)
        for j in range(3):
            x=s*(7.64+1.22*j)
            y=24.76-1.51*j
            body.box('blue',x,y,0,5.21,2.82,8.26,rz=-s*33)
            body.box('lunar',x,y-.79,0,5.4,.58,8.51,rz=-s*33)
        skirt=body.joint(n+'_fold',s*5.12,14.39,0)
        skirt.box('blue',s*6.62,11,.47,3.34,8.68,8.46,rz=s*22)
        skirt.beam('steel',(s*4.94,14,-3.74),(s*8.74,7,-3.16),.88,1.13)
        scarf=body.joint(n+'_mantle',s*4.22,24.22,3.04)
        shift=3.84*s
        # The windward scarf divides into uneven trailing streamers.
        pts=[(s*3.71,25.3,2.23),(6.27,24.29+shift*.53,8.06),
             (14.68,27.11+shift,8.28),(22.42,27.65+shift,8.13),
             (31.47,27.34+shift,8.61),(36.93-s*2.2,25.08+shift,8.87),
             (40.36-s*2.48,21.4+shift,9.23)]
        scarf.path('ultramarine',pts,4.21 if s<0 else 2.55,2.51)
        if s>0:
            scarf.path('ultramarine',[(8,26,6.4),(14,32,7),(19,36,7.63),
                (23,36.5,7.97),(29,34,8.3),(31,31.12,9.72)],2.7,2.56)
            scarf.path('ocean',[(23,36.5,7.97),(27,35.17,8.51),(29,32,9.67)],1.39,1.31)
        else:
            scarf.path('blue',[(11,25.43,7.1),(17,20.3,7.2),(25,19.71,8.09),
                 (33,21.84,8.41),(36,20.64,8.81),(37,16.87,9.22),(36,15.21,9.7)],2.73,2.12)
        scarf.path('blue',[(x,y+1.06,z-.38) for x,y,z in pts],1.79,1.47)
        if s<0:
            scarf.path('lunar',[(x,y-1.31,z-.45) for x,y,z in pts[1:-1]],.68,1.51)
            for j in range(3):
                scarf.beam('lunar',(15.1+j*1.58,22.47,7.18),(18.83+j*1.58,25.49,7.36),.93,.65)
    body.box('ocean',0,25.27,-1.29,12.62,3.48,11.2,rz=-8)
    body.box('blue',0,24.19,-5.03,10.66,2.81,4.48,rz=10)
    head=body.joint('mask',0,26,-1.71)
    head.box('iron',0,29,-1.68,8.2,7.43,8.66)
    head.box('night',0,29.3,-6.25,9.21,3.34,3.4)
    head.box('blue',0,31.73,-2.22,9.52,4.21,9.17)
    head.box('lunar',0,31.45,-6.54,1.27,4.21,6.6,rx=-33)
    for s,n in SIDES:
        head.box('blue',s*3.65,27.66,-5.29,2.31,2.2,6.09,rx=-19,rz=-s*11)
        head.beam('aqua',(s*4.53,30.48,-7.68),(s*.48,28.91,-8.35),1,.81)
        head.beam('lunar',(s*4.98,31.44,-7.53),(s*.69,29.9,-8.69),1.45,1.08)
        head.box('steel',s*4.73,30.62,-2.66,1.86,4.02,4.12,rx=45)
        gem(head,s*4.49,30.62,-5.05,1.84,'aqua','blue')
        wing=head.joint(n+'_wing',s*4.8,30,-1.91)
        for j in range(4):
            x=s*(10.3+j*2.71)
            y=31.5+j*3.03
            z=6.85+j*1.08
            wing.beam('steel',(s*4.39,29.31+j,-2.47),(x,y,z),2.17,2.04)
            wing.beam('lunar',(s*6.28,29.69+j*1.22,-1.16),(x,y+1.21,z),1.46,1.46)
            wing.beam('quill',(x,y+1.21,z),(x+1.69*s,y+j*.72+1.68,z+1.31),1.09,1.01)
            wing.beam('quill',(s*5.43,30.17+j*.68,-2.54),(x,y+.33,z-1.33),1.25,1.57)
            wing.beam('lunar',(s*6.18,30.21+j*.38,-2.63),(x*.68,y*.92,z*.59-1.88),1.39,1.65)
    for j in range(5):
        head.box('steel',0,29.68-.56*j,-8.37-1.27*j,3.42-.62*j,3.76-.38*j,1.75,rx=-26)
        head.box('lunar',0,31.37-.86*j,-8.37-1.27*j,1.27-.17*j,.72,1.91,rx=-34)
    head.box('lunar',0,25.98,-13.63,.68,2.36,.94,rx=14)
    return drill(r,'falcon')

def dawn_regent():
    r=smith('banner_marshal')
    greaves(r,'marshal')
    vambraces(r,'marshal')
    palm,off=radiant_sword(r)
    mirror_shield(off)
    body=r.root.joint('breast',0,17.5,0)
    body.box('pine',0,23,0,10.33,13.35,8.36)
    body.box('green',0,25,.21,13.22,8.53,9.8)
    body.box('pearl',0,25.65,-4.44,10.69,6.12,1.31)
    body.box('old',0,19.84,0,12.24,2.15,9.37)
    body.box('gold',0,19.98,-.17,12.6,1.23,9.84)
    gem(body,0,19.79,-5.34,2.94,'amber')
    banner=body.joint('crest',-3,27,4.88)
    banner.box('old',-4.28,32.64,6.96,1.67,32.33,1.72)
    banner.box('gold',-4.28,31.38,6.29,.75,30.97,.83)
    banner.box('gold',-4.28,46.64,6.96,20.96,1.62,1.96)
    banner.box('gold',-4.28,48.59,6.9,1.8,1.81,1.89,rz=45)
    for s,n in SIDES:
        banner.box('old',-4.28+s*9.01,46.64,6.96,1.32,2.35,2.51)
        banner.box('gold',-4.28+s*10.76,46.64,6.96,2.09,2.09,2.35,rz=45)
    cloth=banner.joint('standard',-4.28,46.51,6.91)
    for i in range(-3,4):
        x=-4.28+i*2.22
        z=6.03+.35*(i%2)
        h=18.96+(3-abs(i))*1.26
        cloth.box('green' if i%2 else 'pine',x,46.79-h*.5,z,2.35,h,1.21)
        cloth.box('gold',x,46.79-h,z,2.36,1.17,1.37)
        if abs(i)==3:
            cloth.box('garnet',x,37.14,z-.33,2.3,18.42,1.44)
            cloth.box('gold',x-i/4,37.08,z-1.05,.41,18.54,.54)
    sunburst(cloth,-4.28,39.96,4.83,6.08,10,'gold','gold')
    banner.translate(-5.11,6.98,0)
    body.beam('old',(-3.17,19.41,4.11),(-9.39,27.1,6.96),1.63,1.73)
    body.beam('gold',(-8.87,24.08,6.96),(-9.39,34.73,6.96),.92,1.94)
    body.box('green',0,11.41,-5.03,12.51,15.43,1.88)
    body.box('wine',0,11.41,-6.16,4.54,15.76,1.13)
    body.box('gold',0,3.94,-5.43,12.74,.9,2.96)
    for j in range(3):
        gem(body,0,6.11+4.12*j,-6.82,1.7,'wine','gold',.58)
    for s,n in SIDES:
        body.box('gold',s*2.27,11.54,-6.74,.48,15.32,.65)
        body.box('gold',s*6.23,11.54,-6.02,.61,15.53,.78)
        for j in range(4):
            body.beam('gold',(s*3.76,5.69+1.82*j,-6.17),(s*5.41,7.22+1.82*j,-6.17),.57,.61)
        skirt=body.joint(n+'_fold',s*4.7,18.52,.48)
        skirt.box('pine',s*8.84,10.4,.16,6.81,18.54,9.75,rz=s*17)
        skirt.box('pearl',s*10.87,10.63,-1.97,2.45,19.89,7.51,rz=s*17)
        for i in range(4):
            skirt.box('gold',s*(9.71-i*.93),11.34+i*2.45,-4.85,3.91,.68,1.94,rz=-s*11)
        skirt.box('old',s*11,2.31,.07,7.03,1.62,10.12)
        cape=body.joint(n+'_mantle',s*5.4,28,4)
        cape.box('green',s*8.47,15.61,7.61,10.36,25.69,3.12,rx=-15,rz=s*14)
        cape.box('old',s*11.38,3.46,10.83,10.48,2.36,3.55,rx=-15,rz=s*14)
        cape.box('gold',s*13.26,16.24,7.61,1.08,27.56,3.26,rx=-15,rz=s*14)
        body.box('old',s*7.81,27,.37,7.59,6.64,10.24,rz=s*14)
        body.box('wine',s*6.87,24.65,-4.87,3.04,10.58,1.14,rz=-s*6)
        gem(body,s*7,22.58,-5.49,1.49,'garnet')
        body.box('gold',s*7.13,20.51,-4.99,3.17,.84,1.34)
        wing=body.joint(n+'_wing',s*6.61,27.72,0)
        for j in range(4):
            x=10.54+j*.68
            y=24.38+j*1.87
            wing.box('pearl',s*x,y,0,7.68-j*.37,2.21,8.06-j*.58,rz=s*(12+j*4))
            wing.box('snow',s*x,y+.42,-.24,7.88-j*.42,.91,8.43-j*.61,rz=s*(12+j*4))
            wing.box('pearl',s*(x+2.92),y+j*.32+.63,-.03,3.78,1.31,6.68-j*.5,rz=s*(12+j*4))
        wing.beam('gold',(s*6.16,28.62,-4.04),(s*16.51,34.86,-2.5),1.41,1.55)
        for i in range(4):
            tip=s*(13.16+i*1.21)
            y=23.42+i*2.19
            wing.beam('ermine',(s*7.89,26.51+i*.87,-4.21),(tip,y,-4.11),1.76,1.55)
            wing.beam('quill',(s*10.27,26.38+i*.79,-4.09),(tip+s*1.18,y+.15,-3.83),.91,1.86)
        wing.box('gold',s*9.11,30.43,-4.46,1.44,6.74,1.51,rz=34*s)
        gem(wing,s*7.32,28.12,-4.45,3.06,'old')
    sunburst(body,0,25.38,-5.66,6.3,12,'gold','sun')
    head=body.joint('mask',0,28.41,-.48)
    head.box('pine',0,32.76,-1.06,8.94,8.65,7.62)
    head.box('night',0,33.32,-4.35,7.86,6.5,2.97)
    head.box('pearl',0,36.71,-.68,8.03,3.48,9.21)
    head.box('gold',0,34.52,-5.24,7.81,1.46,1.38)
    head.box('sun',0,32.26,-5.96,.96,4.34,.78)
    for s,n in SIDES:
        head.beam('eye',(0,33.22,-5.98),(s*3.38,34.03,-5.98),.73,.78)
        head.box('snow',s*4.35,32.81,.13,2.82,10.33,9.51,rz=s*16)
        head.beam('pearl',(s*1.32,38.35,-4.2),(s*4.37,35.47,-4.37),2.7,2.67)
        head.beam('gold',(s*4.82,29.04,-4.77),(s*2.91,36.16,-5.43),.76,1.09)
        head.beam('gold',(s*3.22,35.84,-5.43),(0,38.58,-5.3),.87,1.16)
        for j in range(4):
            head.box('gold',s*(3.8+j*.72),35.31+j*1.38,-2.21,1.61,.79,1.17,rz=-s*47)
    gem(head,0,36.93,-5.54,1.75)
    halo=head.joint('halo',0,34.69,2.56)
    halo.hoop('amber',0,34.98,2.42,8.02,.62,.77,n=20)
    for i in range(11):
        a=-22.5+i*22.5
        halo.beam('gold',arc(0,34.98,8,a,2.42),arc(0,34.98,9.94+i%2*1.01,a,2.42),.74,.62)
    for s,n in SIDES:
        for i in range(4):
            head.box('gold',s*(3.78+i*.51),35.38+i*1.36,-4.72,.82,2.48,.76,rz=-s*42)
            head.box('gold',s*(4.34+i*.51),35.68+i*1.36,-4.63,.65,2.02,.67,rz=s*19)
        cloak=body.joint(n+'_train',s*6.31,25.72,2)
        cloak.box('green',s*13.43,12.61,5.99,9.64,26.14,2.65,rz=s*26)
        cloak.box('gold',s*18.66,2.16,6.16,9.74,1.18,3.15,rz=s*6)
        cloak.box('ermine',s*18.01,13.34,6.08,1.37,26.28,2.37,rz=s*23)
    return drill(r,'marshal')
