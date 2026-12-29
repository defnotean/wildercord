"""The last ferry, an old heron in a sedge cape. The tiller, lily crown,
oar blade, anchor and the hanging brass lamps rock in counterpoint."""
from math import pi, sin, cos
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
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
        'white':'91705a b99779 e3c7a1 f8e0bf fffbee',
        'bone':'746454 9f9480 d9ccba f3e8d9 fffaf1',
        'sage':'1b2a24 314636 405f39 697e40 a1a857',
        'lamp':'ca6c1f fabe42 ffffad',
        'sea':'109378 47e2a9 d2ffe1'
    },{'lamp':'glow','sea':'eyes'})
    def sash(x,y):
        if x in (1,10) or y in (1,20):return 'gold',3
        a=abs(6-x)
        if y==17 and a<4 or 13<=y<=16 and (a==0 or y==12+a):return 'gold',3
        if x==6 and 3<=y<13 or a+abs(y-8)==4 or y in (5,11) and a==3:return 'gold',2
        return 'pond',2+(x+y//3)%6//5
    r.texture('patron',12,22,sash)
    def bloom(b,x,y,z):
        for j in range(7):
            a=j*2*pi/7
            sn,cs=sin(a),cos(a)
            taper(b,'bone',(x,y,z,.79,.57),(x+sn*1.52,y+.69,z+cs*1.52,1.51,.65),
                  (x+sn*2.82,y+1.64+(j%2)*.33,z+cs*2.82,.16,.25))
        bevel(b,'lamp',x,y+.53,z,1.22,1.34,1.23)
    hull=r.root.joint('boat',0,5,0)
    bands(hull,('night','wood','oak','night'),R(.29,26.4,9,2),R(3.18,31.71,13.24,3.04),
          R(7.8,37.3,14.9,2.87),R(8.64,37.53,15,2.89),R(9,34.1,13.26,2.96))
    for z in [-7.28,7.28]:
        hull.box('bronze',0,7.21,z,31.6,1.13,.97)
        hull.box('gold',0,4.11,z,29.25,.45,.93)
        for x in range(-14,15,7):
            hull.box('bronze',x,5.51,z,1.17,6.82,1.17)
            hull.box('gold',x,7.23,z*1.093,.74,.81,.73,rz=45)
    for j in range(5):
        k=j-2
        taper(hull,'gold',(k*.42,4,-8.34,.62,.4),(k*1.6,6.1-abs(k)*.37,-8.23,1.86,.73),
              (k*2.35,9.07-abs(k)*1.23,-8.17,.13,.28))
    for s,n in SIDES:
        cross(hull,('wood','wood','oak'),s,(13.62,4.8,0,7.16,13.46,.23),
              (18.2,6.39,0,8.14,12.59,.22),(22.47,9.46,0,6.38,8.23,.29),(24.06,12.66,0,4.76,4.17,.28))
        for q in (-1,1):
            taper(hull,'oak',(12.36*s,8.11,q*6.93,1.13),(s*17.39,9.27,q*6.46,1.46),
                  (s*21.22,11.66,q*5.42,1.52),(s*23.61,14.13,q*2.26,1.19))
            taper(hull,'gold',(s*13,4.12,q*7.3,.48),(s*17,4.43,q*6.92,.58),
                  (s*21,7.46,q*5.88,.61),(s*23.14,10.3,q*3.72,.76))
        taper(hull,'wood',(s*22.72,11.33,0,3.96),(s*23,23,0,2.21),
              (s*24.4,25.83,0,2.06),(s*27.31,27.07,0,2.1),(s*29.67,25.2,0,2.22),(s*30,22.8,0,1.86))
        taper(hull,'bronze',(s*22.72,12.72,-1.46,.81),(s*23,23,-1.08,.62),
              (s*24.4,25.83,-1.1,.72),(s*27.31,27.07,-1.1,.87),(s*29.67,25.2,-1.1,.76))
        for y in [14.12,19.12,20.43,23.33]:
            bevel(hull,'bronze',s*23,y,0,3.32,.92,3.48)
        bevel(hull,'gold',s*30,23.31,0,2.38,1.02,2.36)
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
    for j in range(6):
        bevel(chain,'bronze',-23.38-min(j,2)*.97,13.47-j*1.53,-5.53,
              1.69 if j%2 else .77,1.91,.93,rz=-15)
    for s,n in SIDES:
        taper(chain,'night',(-25.31,1.49,-5.62,1.03),(-25.31+s*2.79,3.21,-5.62,.85),
              (-25.31+s*4.49,6.38,-5.61,.11))
    chain.box('night',-25.31,4.57,-5.64,1.04,6.43,1.11)
    chain.box('bronze',-25.31,7.34,-5.66,4.62,.72,.85)
    hull.box('pond',-13,6.41,-7.62,4.13,8.39,1.24,north='patron')
    bevel(hull,'leaf',15,9.54,0,9.31,1.61,8.23,.3)
    blossom=hull.joint('blossom',16,11.67,-1)
    bloom(blossom,13.67,10.59,-1)
    # Wooden creels and bait jars abut the rear gunwale.
    for x,y,w in [(-16,10.31,4.73),(-11,9,4),(-15,15,3.8)]:
        bevel(hull,'wood',x,y+2.52,2,w,5.17,w,.21)
        for py in (.69,4.82):
            bevel(hull,'bronze',x,y+py,2,w+.29,.61,w+.26)
    for s,n in SIDES:
        taper(hull,'night',(s*3.35,34.1,0,1.79),(s*3.27,20.63,1.09,1.12),
              (s*3.72,18.91,1,1.51),(s*4.21,10.67,-.56,.94))
        bevel(hull,'gold',s*3.49,19.35,1,1.83,.71,1.87)
        for i in [-1,0,1]:
            taper(hull,'night',(s*4.22,10.85,-.36,.89),(s*4.55+i*1.53,9.57,-3.77,.71),
                  (s*4.58+i*2,9.04,-5.11,.18))
    body=hull.joint('mantle',0,26,0)
    bands(body,('night','pond','sage'),R(24,7.26,6.84,1.81),R(32,10.82,8.32,2.77),
          R(39,14.13,10.43,2.84),R(43,7.82,6.91,1.81))
    cut(body,'pond',R(18,5.62,.81,.17,-5.81,-6.41),R(39,4.83,.87,.19,-4.52,-6.14),north='patron')
    for s,n in SIDES:
        mantle=body.joint('feathers_'+n,s*4,40,1)
        # Layered leaves flow leeward. The sun-bleached side spreads much
        # wider than the dark shoreward side carrying two bronze bells.
        for i in range(5):
            for j in range(4):
                x=s*(3.61+i*.71+j*.3)
                y=38.24-j*3.18+(i%2)*1.31
                z=(i-2.4)*2.94
                ink=('sage','leaf','pond','rush')[(i+j*2)%4]
                if s>0 and i<2:ink=('reed','white','reed','leaf')[j]
                if s<0 and i<2:ink=('leaf','sage','pond','sage')[j]
                x2=x+s*(8.51+j*1.76 if s>0 else 2+j*.52)
                y2=y-9.52-j*1.74-i%2*1.11
                taper(mantle,ink,(x*.72,y+2,z*.67,1.93,2.67),(x,y,z*.91,3.92,2.22),
                      ((x+x2)*.51,(y+y2)*.5,z+1.15,3.09,1.63),(x2,y2,z+1.43,.19,.42))
                if j!=0 and (j+i)%2==0:
                    taper(mantle,'reed' if s>0 else 'leaf',(x,y,z,1.17),
                          (x2+s*1.18,y2+1,z+.67,.16))
            taper(mantle,'leaf',(0,42,-2.3,1.57),(s*4.4,40,-5+i*1.33,3.27,1.63),
                  (s*(9.2+i*.41),37.71-i,-4+i*1.19,.29))
        if s>0:
            for j,ink in enumerate(('reed','leaf','sage','pond','rush','leaf')):
                x=4.14+j*.83
                z=-6.71+j*1.96
                taper(mantle,ink,(x,33.17,z,3.67,3.11),(x+6.72,23.37,z+.67,4.26,2.31),
                      (x+9.71,18.49,z-.94,2.61,1.21),(x+10.56,13.27+j%3,z-.74,.22))
        taper(body,'gold',(0,41,-4.9,.52),(s*5,39,-6.14,.41),(s*7.16,39.66,-3.18,.31))
        bevel(body,'gold',s*4.8,38.63,-6.23,.82,1.72,.83)
    taper(body,'bird',(0,40,-1,4.16),(2.1,47,-3.54,4.61))
    head=body.joint('head',2,45.3,-3)
    keel(head,('bone','bone','bird'),(0,1.81,46.69,4.53,4.61,.29),
         (-3.79,2.28,47.06,7.03,7.11,.3),(-8.87,4.14,46.6,6.32,5.21,.28),
         (-11.09,5.13,45.77,3.41,2.86,.32))
    for s,n in SIDES:
        x=4.29+s*2.31
        z=-9.66+s*1.23
        bevel(head,'night',x,46.62,z,2.38,1.77,2.37,.27,rx=-90,ry=-31+s*9)
        bevel(head,'pond',x+.45,46.47,z-.91,1.49,.94,1.54,.27,rx=-90,ry=-31+s*8)
        bevel(head,'sea',x+.66,46.47,z-1.44,.69,.46,.66,.29,rx=-90,ry=-31+s*8)
        for k in range(3):
            taper(head,'bone',(2+s*2.38,47-k*.72,-5.21-k*1.4,1.12),
                  (1+s*(4.01+k*.22),44.57-k*.73,-3.51-k*1.5,1.17),
                  (s*(5.41-k*.24),42.22-k*1.24,-2-k*1.37,.19))
    taper(head,'bronze',(5.08,45.53,-10.86,2.58,2.27),(11.4,40.5,-17,1.42,1.41),
          (16.4,36.5,-22.78,.68),(18.4,34.63,-25.32,.11))
    taper(head,'gold',(5.32,46.16,-11.31,1.68,1.94),(11.59,40.88,-17.47,1.12),
          (16.64,36.67,-23,.43),(18.4,34.63,-25.32,.09))
    crown=head.joint('hat',2,51,-3)
    bands(crown,('wood','oak','rush'),R(49.5,27.54,24,7.2,2,-3),R(50.4,27.69,24.26,7.31,2,-3),
          R(53.26,16.42,14.54,4.73,2,-3),R(54.51,9.61,8.73,2.74,2,-3))
    for i in range(20):
        a=i*pi/10
        sn,cs=sin(a),cos(a)
        x,z=2+8.32*sn,-3-7.43*cs
        taper(crown,'oak' if i%3 else 'bronze',(2+4*sn,54,-3-4*cs,1.45,.62),
              (2+13.47*sn,49.67,-3-11.98*cs,2.53,.98))
        if i%2 or i%5==0:
            d=5+(i*7)%9
            shoot=(x-1.34-(i*23%6)*.63,52.79+d*.6,z+i%3)
            tip=offset(shoot,x=-2.65-i%4,y=.29+(i*3%7)*.42-d*.07)
            taper(crown,'sage',(x,52,z,.72),(*shoot,.46),(*tip,.29))
            taper(crown,'oak',(*tip,.77),(*offset(tip,x=-2.62,y=.47),.43))
        if i in (3,6,8,14):
            x,z=2+12.81*sn,-3-11.71*cs
            taper(crown,'leaf',(x*.54,53,z*.58,.64),(x,50.61,z,.57),
                  (x+1.84,46,z+.41,.43),(x+1.39,42-(i%3)*1.72,z+.47,.23))
    for i in range(6):
        x=-5.2+2.78*i
        z=-6.12+.83*(i%4)
        taper(crown,'leaf' if i%2 else 'sage',(x,52.9,z,2.23,1.37),
              (x-(2 if i%3 else -1.38),56.27,z+1.34,1.88,.82),
              (x-(4.66 if i%3 else -2.42),58.79+i%3,z+2.23,.22))
    for j in (1,3,6):
        a=pi*(j+.61)/10
        x,z=2+12.78*sin(a),-3-11.26*cos(a)
        taper(crown,'leaf',(x,49.86,z,.72),(x+2.41,46.11,z-.51,1.04),
              (x+3.43,41.18-j*.63,z-.87,.22))
        strip(crown,'sage',(x+2.31,46.11,z-.51),(x+4.81,42.49,z-.36),1.71,1.14,end=(.21,.31))
    bloom(crown,5,54,-9)
    bloom(crown,10,52.71,-5)
    oar=body.joint('oar',-3,31,-10.23)
    taper(oar,'wood',(-18,49,-10,1.12),(16,9,-10.59,1.27))
    taper(oar,('oak','bronze'),(14,11,-10.54,1.61,1.41),(21,2.69,-10.61,4.31,1.66),
          (25,-2,-10.67,3.91,1.12))
    taper(oar,'gold',(15,10.32,-11.31,.76),(24,-1.87,-11.27,.27))
    for x,y in [(-14.64,45),(-3.73,32.11),(3.55,23.88),(12.5,13.1)]:
        bevel(oar,'bronze',x,y,-10.37,1.88,.77,1.73,rz=40)
    for x,y,s in [(-13,43,-1),(2.3,24.85,1)]:
        elbow=(-9,34,-7) if s<0 else (8,30,-5.32)
        taper(oar,'night',(-3,31,-7.33,2.37),(*elbow,2.16))
        taper(oar,'bone',(*elbow,1.31),(x,y,-10.33,1.14))
        bevel(oar,'bird',x+.47,y-.61,-10.27,2.63,2.68,1.61,rz=40)
        for j in range(4):
            q=x+j*.51
            w=y-j*.62
            taper(oar,'bone',(q+s*1.22,w+s*.83,-10.26,.63),(q+s*.39,w+s*.28,-11.36,.58),
                  (q-s*.79,w-s*.61,-11.02,.42))
    for j in range(2):
        x=-12.16+j*1.01
        y=34.41-j*6.94
        taper(body,'rush',(-6.36,40,-3.61,.54),(-10.62,38.84,-4.23,.56),(x,y,-4.29,.26))
        bands(body,('bronze','gold'),R(y-2.83,1.66,1.64,.45,x,-4.28),
              R(y-1.88,1.39,1.34,.41,x,-4.28),R(y,.79,.83,.21,x,-4.28))
    body.translate(0,5.52,0)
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
