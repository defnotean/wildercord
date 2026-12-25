"""The last ferry, an old heron in a sedge cape. The tiller, lily crown,
oar blade, anchor and the hanging brass lamps rock in counterpoint."""
from math import pi, sin, cos
from rig_art import Rig, SIDES, ZERO, offset


def reed_crowned_ferryman():
    r=Rig('overhaul/reed_crowned_ferryman',{
        'night':'0e0d18 181621 272028 493339 835249',
        'wood':'201116 3b2021 603829 965838 c88750',
        'oak':'442422 6d4130 915d39 c5844c e5aa73',
        'bronze':'4d281a 794322 a66431 cf8f49 f2bd72',
        'gold':'844927 ad6728 cf963b f0c65b ffefa3',
        'rush':'222416 454121 6a652b a89948 d9c470',
        'pond':'101b20 152b2b 204744 3e6d59 638e64',
        'leaf':'1f2a20 37482a 50682e 73893a adbc50',
        'reed':'3b4625 66612c 889442 b3bd55 e7de93',
        'bird':'73524a a17950 c8a56f f7d590 fff1b9',
        'white':'987753 c3986b e4c384 f6dea2 fffce3',
        'lamp':'ca6c1f fabe42 ffffad',
        'sea':'109378 47e2a9 d2ffe1'
    },{'lamp':'glow','sea':'eyes'})
    def sash(x,y):
        if x in (1,10) or y in (1,20):return 'gold',3
        if y>15:return 'rush',2
        if x==6 or abs(6-x)+abs(y-8)==4 or y in (5,11) and abs(6-x)==3:return 'gold',3
        return 'pond',2+(x+y//3)%6//5
    r.texture('patron',12,22,sash)
    def bloom(b,x,y,z):
        for j in range(6):
            a=j*pi/3
            b.box('white',x+1.86*sin(a),y,z+1.87*cos(a),1.81,1.06,3.47,rx=-28,ry=j*60)
        b.box('lamp',x,y+.29,z,1.95,2.23,1.96)
    hull=r.root.joint('boat',0,5,0)
    hull.box('night',0,2.82,0,34.22,5.37,11.4)
    hull.box('wood',0,5.86,0,39.5,5.36,14.37)
    hull.box('oak',0,8.32,0,41.41,1.7,15)
    hull.box('night',0,9,0,38.36,.81,12.8)
    for z in [-7.28,7.28]:
        hull.box('bronze',0,7.21,z,43.2,1.31,1)
        hull.box('gold',0,4.11,z,35.25,.63,1.1)
        for x in range(-16,17,8):
            hull.box('bronze',x,5.68,z,1.83,7.73,1.64)
            hull.box('gold',x,7.23,z*1.13,1.41,1.32,1.26,rz=45)
    hull.box('bronze',0,6,-8.51,6,6,2,rz=45)
    hull.box('pond',0,6,-9.34,4.4,4.39,1.5,rz=45)
    for j in range(5):
        hull.box('gold',(j-2)*1.17,6.66-abs(j-2)*.34,-10.3,1.13,3.55-abs(j-2)*.38,.68,rz=(2-j)*25)
    for s,n in SIDES:
        hull.beam('wood',(s*16.5,4.46,0),(s*23.6,9.77,0),6.23,12.69)
        hull.beam('oak',(s*19,8.09,0),(s*23.6,11.75,0),2,12.72)
        hull.beam('gold',(s*18,3,-6.7),(s*24,8.3,-6.7),.72)
        hull.path('wood',[(s*23,10,0),(s*23,23,0),(s*26,26,0),(s*29,25.4,0),(s*30,22.8,0)],2.52)
        for y in [12.36,15.92,20.11,23.33]:
            hull.box('bronze',s*23,y,0,3.52,1.52,3.51)
        lamp=hull.joint('lamp_'+n,s*29.82,23,0)
        lamp.box('night',s*29.82,20.51,0,.73,5.63,.75)
        lamp.box('lamp',s*29.82,16.64,0,3.67,5.76,3.67)
        lamp.box('sea',s*29.82,17.27,-1.85,1.45,3.38,.55)
        for y in [14.24,19.26]:
            lamp.box('bronze',s*29.82,y,0,5.51,1.27,5.51)
            lamp.box('gold',s*29.82,y-.53,0,4.62,.87,4.65)
        for k in [-1,1]:
            lamp.box('night',s*29.82+1.94*k,16.64,-1.9,.64,5.05,.65)
    chain=hull.joint('anchor',-23,14,-5)
    for j in range(5):
        chain.box('bronze',-24.34,13-j*1.78,-5.9,2.17 if j%2 else 1,2.68,1.25,rz=-15)
    chain.path('night',[(-28,5.47,-6),(-27,3.22,-6),(-24.36,1.99,-6),(-21.36,3.22,-6),(-20.55,5.47,-6)],1.3)
    chain.box('night',-24.34,4.77,-6,1.27,6.5,1.34)
    chain.box('bronze',-24.34,7,-6,5.14,.83,.95)
    hull.box('pond',-13,7.46,-7.52,6.84,11.53,1.93,north='patron')
    hull.box('leaf',16,9.96,0,11.55,2.23,9.6)
    blossom=hull.joint('blossom',16,11.67,-1)
    bloom(blossom,16,11.67,-1)
    for s,n in SIDES:
        hull.beam('night',(s*3.35,28,0),(s*3.27,18,1),1.91)
        hull.beam('night',(s*3.27,18,1),(s*4.6,10.7,-.6),1.72)
        hull.box('gold',s*3.27,18.33,1,2.16,1.11,2.2)
        for i in [-1,0,1]:
            hull.beam('night',(s*4.6,11.5,-.36),(s*4.7+i*1.7,9.87,-4.13),1.23)
    body=hull.joint('mantle',0,26,0)
    body.box('night',0,32.88,0,9.26,16.4,8.27)
    body.box('pond',0,35.31,0,13.89,14.28,11.44)
    body.box('pond',-3.4,28.5,-6.11,6.7,21.4,1.65,north='patron')
    for s,n in SIDES:
        mantle=body.joint('feathers_'+n,s*4,40,1)
        for i in range(4):
            for j in range(4):
                x=s*(3+i*1.76+j*1.52)
                y=30+j*3.83-i*1.51
                z=(i-2)*3
                mat=('pond','leaf','reed','rush')[(i+j*2)%4]
                length=13.33-j*1.56
                mantle.box(mat,x,y,z,3.42,length,3.86,rz=s*(16+6*i))
                mantle.box('reed' if j%3 else 'leaf',x+s*1.6,y-length*.46,z-.17,1.2,4.29,2,rz=26*s)
    body.beam('bird',(0,40,-1),(2.1,47,-3.54),4.36)
    head=body.joint('head',2,45.3,-3)
    head.box('white',2.5,47.2,-4.44,8.49,8.3,9.24,ry=-26)
    head.box('bird',4.2,45.4,-8.62,6.58,5.33,6.27,ry=-23)
    for s,n in SIDES:
        head.box('night',4.6+s*2.28,47.44,-10.75+s*.77,2.77,3.32,2.41,rz=14*s)
        head.box('sea',4.83+s*2.25,47.33,-11.86+s*.81,1.41,1.52,1.48,rz=14*s)
    head.beam('bronze',(5,45.45,-10.89),(11.4,40.5,-17),3.32,3.01)
    head.beam('gold',(5.31,46.29,-11.2),(11.62,41.44,-17.4),2.46,2.92)
    head.beam('gold',(11.22,41,-17),(16.4,36.5,-22.78),1.83)
    head.beam('bronze',(16.36,36.5,-22.73),(18.4,34.63,-25.32),.77)
    crown=head.joint('hat',2,51,-3)
    crown.box('rush',2,52,-3,16,5.38,15)
    for i in range(16):
        a=i*pi/8
        x,z=2+9*sin(a),-3-9*cos(a)
        crown.box('oak',x,51,z,4.64,2.33,7.85,ry=-i*22.5,rx=-18)
        crown.box('gold',2+12.41*sin(a),49.89,-3-12.41*cos(a),5.16,.9,1.28,ry=-i*22.5)
        if i%2 or i%5==0:
            d=5+(i*7)%9
            shoot=(x-4,53+d*.61,z+i%3)
            crown.beam('leaf',(x,52,z),shoot,1)
            crown.beam('reed',shoot,offset(shoot,x=-3,y=1.17),.97)
            crown.beam('rush',offset(shoot,x=-2,y=.74),offset(shoot,x=-5,y=1.67),1.31)
        if i in (5,8,10,14):
            crown.box('leaf',2+12.1*sin(a),46,-3-12.1*cos(a),.9,9.53+i%4*2,.84,rz=-8)
    bloom(crown,5,54,-9)
    bloom(crown,10,53,-5)
    oar=body.joint('oar',-3,31,-10.23)
    oar.beam('wood',(-18,49,-10),(20,4,-10.59),1.31)
    oar.beam('bronze',(14,11,-10.54),(20,4,-10.59),3.66)
    oar.beam('gold',(16,9,-10.54),(22.4,1.71,-10.61),4.27,1.86)
    oar.beam('wood',(16,9,-11.54),(22.4,1.71,-11.61),.91,.92)
    for x,y in [(-14.64,45),(-3.73,32.11),(3.55,23.88),(12.5,13.1)]:
        oar.box('gold',x,y,-10.52,2.36,1.29,2,rz=40)
    for x,y,s in [(-13,43,-1),(2.3,24.85,1)]:
        oar.beam('night',(s*5,37,-2),(s*10,28,-6),3)
        oar.beam('white',(s*10,28,-6),(x,y,-10.33),1.47)
        for j in range(3):
            oar.box('white',x+j*.74,y-j*.91,-11.26,3.31,.84,1.74,rz=40)
    body.translate(0,5.52,0)
    for s,n in SIDES:
        hull.beam('night',(s*3.35,33.52,0),(s*3.4,25.55,0),2.12)
        hull.beam('bronze',(s*3.35,28,0),(s*3.35,26,0),2.42)
        head.beam('white',(2+s*2.76,46,-5.31),(s*5.8,42.8,-2.78),1.48)
        head.beam('white',(s*5.8,42.8,-2.78),(s*6.1,40.67,.42),.86)
    for j in range(5):
        i=j-2
        body.beam('reed' if j%2 else 'leaf',(6,37,i*1.31),(14+i*1.07,25,2+i*1.44),2.14,1.7)
        body.beam('rush',(14+i*1.07,25,2+i*1.44),(20+i*1.63,20+i,3+i*1.43),1.27)
    oar.beam('bronze',(21,4,-10.6),(25,-2,-10.67),3.81,1.9)
    oar.beam('gold',(20,4,-11.6),(24,-2,-11.67),1.13,.78)
    for key,length,walk in [('idle',4.84,False),('walk',2.07,True)]:
        c=r.clip(key,length,True)
        c.sway(hull,(1.66,2.11,2.27),.11)
        c.sway(hull,(0,.51,0),.34,(0,.72,0),move=True)
        c.sway(body,(3,8,2),.31)
        c.sway(head,(3,6,4),.67)
        c.sway(crown,(3,2,4),.52,(6,0,-6))
        c.sway(oar,(7,6,9 if walk else 3),.12)
        c.sway(chain,(4,-18,7),.3)
        c.sway(blossom,(11,21,13),.62)
        for s,n in SIDES:
            c.sway('lamp_'+n,(9,-6,7),.15*s)
            c.sway('feathers_'+n,(7,s*11,4),.27+s*.09)
    for name,length,pull,hook,roll,tip,heave in [
        ('m1',1.69,56,11,13,8,6),('m2',1.84,7,-96,-9,19,7),
        ('m3',1.99,-31,-18,8,-7,9),('m4',1.63,-59,24,-11,27,3),
        ('m5',1.72,-14,-78,7,29,8),('m6',1.87,41,-37,16,-6,5),
        ('cast',1.71,21,-39,9,4,3),('open',1.43,17,-7,2,-17,5),
        ('die',2.14,46,13,-31,-26,-3)]:
        c=r.clip(name,length)
        c.attack(hull,(4,-7,-roll*.4),(-2,7,roll*.42),(1,-1,-2))
        c.attack(hull,(0,heave,0),(0,1,0),(0,1.6,0),move=True)
        c.attack(body,(8,-pull*.53,5),(-11,pull*.5,-roll),(2,6,2))
        c.attack(head,(12,7,3),(-tip,-24,6))
        c.attack(crown,(6,-11,-12),(-4,21,6),rest=(1,0,-8))
        c.attack(oar,(23,-pull,-27),(-12,pull,26),(3,12,11))
        c.attack(chain,(26,3,-23),(hook,-9,-26),at=.61)
        for s,n in SIDES:
            c.attack('lamp_'+n,(16,1,13*s),(-32,11,-29*s),(13,0,15*s),at=.63)
            c.attack('feathers_'+n,(13,11,8*s),(-9,8,19*s),at=.59)
    return r
