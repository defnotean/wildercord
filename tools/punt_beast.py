"""The last ferry, an old heron in a sedge cape. The tiller, lily crown,
oar blade, anchor and the hanging brass lamps rock in counterpoint."""
from math import pi, sin, cos
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig, SIDES, ZERO, offset, add
from beast_steps import (difference,scale,length,align,angles,apply,frame,hinge_point,
                         transpose,product)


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
        'petal':'d09f79 eed3a5 ffecc8 fff7dd fffff6',
        'fern':'394526 5b7032 7d9743 adc254 d7db90',
        'feather':'8f694c b99465 e2bd7b f6dd9e fff5dc',
        'bark':'120e10 271619 462923 71402e a36743',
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
    def braid(x,y):
        if x in (0,16) or y in (0,29):return 'gold',3
        if x in (1,15):return 'rush',1
        j=abs(x-8)
        if 3<=y<=14 and j==0 or 7<=y<=9 and j<=1:return 'gold',3
        if j==1 and y==3 or y==6 and j<=4 or y in (5,7) and j==5:return 'gold',2
        if y==14-j and 0<j<6 or j==5 and y in (9,10,11):return 'bird',2
        if y==24-j and j<=5 or y==19+j and j<3 or y==24 and j<6:return 'gold',2
        if y==26 and j<=6 or y==18 and j==0:return 'bird',3
        return 'pond',1+int(x>3)+int(x>12)-(y//4+x//6)%2
    r.texture('marsh',17,30,braid)
    def bloom(b,x,y,z):
        for j in range(7):
            a=j*2*pi/7
            sn,cs=sin(a),cos(a)
            taper(b,'petal',(x,y,z,.79,.57),(x+sn*1.46,y+.91,z+cs*1.46,1.57,.87),
                  (x+sn*2.41,y+1.86+(j%2)*.61,z+cs*2.41,.16,.25))
        bevel(b,'lamp',x,y+1.21,z,1.56,1.64,1.57)
    hull=r.root.joint('boat',0,5,0)
    bands(hull,('night','bark','wood','bark','oak','night'),
          R(.29,26.4,9,2),R(1.33,29.54,11.86,2.43),R(3.18,31.71,13.24,3.04),
          R(5.48,34.39,14.02,2.97),R(7.8,37.3,14.9,2.87),R(8.64,37.53,15,2.89),
          R(9,34.1,13.26,2.96))
    for z in [-7.28,7.28]:
        hull.box('wood',0,7.51,z,31.6,1.03,.93)
        hull.box('bronze',0,3.11,z*.91,29.25,.43,.93)
        for x in range(-14,15,7):
            hull.box('bronze',x,5.28,z,.81,6.66,.79,rx=6 if z>0 else -6)
            hull.box('gold',x,8.04,z*1.073,1.11,1.37,1.03)
    for j in range(5):
        k=j-2
        taper(hull,'gold',(k*.52,3.41,-8.34,.62,.4),(k*1.4,6.12-abs(k)*.67,-8.23,1.96,.73),
              (k*2.05,8.14-abs(k)*1.21,-8.17,.13,.28))
    bevel(hull,'bronze',0,2.67,-8.06,.44,3.36,.53)
    bevel(hull,'gold',0,5.61,-8.79,1.29,1.83,.61,rz=38)
    for s,n in SIDES:
        cross(hull,('wood','wood','oak'),s,(13.62,4.8,0,7.16,13.46,.23),
              (18.2,6.39,0,8.14,12.59,.22),(22.47,9.46,0,6.38,8.23,.29),(24.06,12.66,0,4.76,4.17,.28))
        for q in (-1,1):
            taper(hull,'oak',(12.36*s,8.11,q*6.93,1.13),(s*17.39,9.27,q*6.46,1.46),
                  (s*21.22,11.66,q*5.42,1.52),(s*23.61,14.13,q*2.26,1.19))
            taper(hull,'gold',(s*13,4.12,q*7.3,.48),(s*17,4.43,q*6.92,.58),
                  (s*21,7.46,q*5.88,.61),(s*23.14,10.3,q*3.72,.76))
        # One tall weather-beaten stern hook, one lower bow hook.
        # Independent heights keep the two beads of light from reading
        # like perfectly paired eyes on the front of the boat.
        top=36.43 if s>0 else 33.92
        x=s*21.31
        taper(hull,'bark',(s*22.43,11.23,0,3.86),(x,18.31,0,2.91),
              (x,top-5.47,0,1.81),(x,top-2.18,0,2.14),
              (s*23.49,top,0,1.96),(s*25.81,top,0,1.79),
              (s*27.53,top-1.67,0,1.68),(s*27.53,top-4.66,0,1.61),
              (s*25.67,top-4.74,0,1.29),(s*25.43,top-3.06,0,.93))
        taper(hull,'wood',(s*22.71,11.83,-1.66,.82),(x,19.11,-1.21,.78),
              (x,top-2.18,-.97,.67),(s*23.44,top,-1.01,.78),
              (s*25.84,top,-1.01,.71),(s*27.57,top-1.58,-.78,.58))
        taper(hull,'bronze',(s*17.19,11.13,-5.83,.61),(s*21.88,13.82,-4.14,.89),
              (s*22.86,16.74,-3.83,1.43),(s*24.41,17.26,-3.77,1.16),
              (s*24.84,15.72,-3.73,.66))
        for y in [15.12,top-8.71,top-7.61,top-3.37]:
            bevel(hull,'bronze',x,y,0,2.86,.86,3.14)
        bevel(hull,'gold',s*27.53,top-4.17,0,1.98,1.03,1.99)
        lamp=hull.joint('lamp_'+n,s*27.48,top-4.66,0)
        x=s*27.48
        y=top-12.87 if s>0 else top-10.41
        bevel(lamp,'night',x,(top-4.66+y)*.5,0,.43,top-4.46-y,.47)
        for i in range(3 if s>0 else 2):
            bevel(lamp,'bronze',x,top-5.44-i*.81,0,.67,.67,.77,.29)
        bevel(lamp,'lamp',x,y,0,3.78,4.26,3.78,.23)
        for k in (-1,1):
            bevel(lamp,'sea',x,y,-1.93*k,1.53,3.19,.37)
            bevel(lamp,'night',x+1.64*k,y,-1.68,.37,4.62,.44)
            bevel(lamp,'night',x+1.64*k,y,1.68,.37,4.62,.44)
            bevel(lamp,'bronze',x,y+2.24*k,0,5.14,1.13,5.14,.19)
            bevel(lamp,'gold',x,y+1.86*k,0,4.38,.47,4.38,.17)
        cut(lamp,'bark',R(y+2.78,4.51,4.51,.93,x,0),R(y+3.92,1.27,1.27,.29,x,0))
        cut(lamp,'bark',R(y-4.06,.83,.83,.19,x,0),R(y-2.71,4.26,4.26,.78,x,0))
        bevel(lamp,'gold',x,y-3.33,0,2.41,.52,2.41,.27)
    chain=hull.joint('anchor',-23,14,-5)
    for j in range(6):
        bevel(chain,'bronze',-23.38-min(j,2)*.97,13.47-j*1.53,-5.53,
              1.69 if j%2 else .77,1.91,.93,rz=-15)
    for s,n in SIDES:
        taper(chain,'night',(-25.31,1.49,-5.62,1.03),(-25.31+s*2.79,3.21,-5.62,.85),
              (-25.31+s*4.49,6.38,-5.61,.11))
    chain.box('night',-25.31,4.57,-5.64,1.04,6.43,1.11)
    chain.box('bronze',-25.31,7.34,-5.66,4.62,.72,.85)
    cut(hull,'pond',R(2.47,2.38,1.19,.21,-12.31,-7.89,.47),
        R(9.09,2.69,1.09,.23,-12.04,-7.32),north='patron')
    cut(hull,'pond',R(8.13,2.11,1.17,.29,-19.33,-6.51,-.41),
        R(12.33,2.68,1.09,.28,-19.19,-5.97),north='patron')
    bevel(hull,'leaf',15,9.54,0,9.31,1.61,8.23,.3)
    bevel(hull,'sage',15,10.69,2.91,6.34,2.28,4.26,.33)
    blossom=hull.joint('blossom',16,11.67,-1)
    bloom(blossom,13.67,10.59,-2.49)
    for i in range(4):
        taper(blossom,'fern' if i%2 else 'leaf',(14.32,10.21,-2.31,1.46),
              (11.37+i*2,12.71,-.51,1.88),(10.31+i*2.41,13.43+i%3*1.57,1.11,.18))
    # Wooden creels and bait jars abut the rear gunwale.
    for x,y,w in [(-15.76,10.31,4.67),(-10.63,9,4),(-14.97,15.11,3.86)]:
        bevel(hull,'wood',x,y+2.52,2,w,5.17,w,.21)
        for py in (.69,4.82):
            bevel(hull,'night',x,y+py,2,w+.29,.53,w+.26)
        for s in [-1,1]:bevel(hull,'oak',x+s*w*.19,y+2.43,1.93-w*.5,.41,3.64,.26)
        bevel(hull,'gold',x,y+4.82,1.82-w*.5,.47,.47,.27)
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
    cut(body,'pond',R(17.81,5.14,.86,.19,-5.39,-6.62),
        R(37.84,4.41,.83,.19,-4.11,-5.56),north='marsh')
    for s,n in SIDES:
        mantle=body.joint('feathers_'+n,s*4,40,1)
        # Hanging ribbons of grass make a ragged edge around the long legs.
        for j in range(8):
            x=s*(2.37+j*.79)
            z=(j%4-1)*2.37
            tip=12.91+(j*3)%7
            drift=7.46 if s>0 else 1.39
            taper(mantle,('sage','pond','leaf')[j%3],(x*.63,38.12,z,2.71,2.46),
                  (x,29,z,2.08,2.13),(x+s*drift*.76,21.54,z-.29,1.68,1.73),
                  (x+s*drift,tip,z+.41,.51,.67))
        for i in range(4):
            for j in range(3):
                x=s*(3.47+i*.73+j*.32)
                y=38.54-j*3.21+(i%2)*1.23
                z=(i-1.7)*2.94
                ink=('sage','leaf','pond','rush')[(i+j*2)%4]
                x2=x+s*(5.47+j*1.43 if s>0 else 2+j*.52)
                y2=y-8.51-j*2.41-i%2*1.31
                taper(mantle,ink,(x*.69,y+2,z*.67,2.31,2.67),(x,y,z*.91,3.72,2.22),
                      ((x+x2)*.51,(y+y2)*.5,z+1.15,3.09,1.63),(x2,y2,z+1.43,.19,.42))
            taper(mantle,'leaf',(0,42,-2.3,1.57),(s*4.4,40,-5+i*1.33,3.27,1.63),
                  (s*(9.2+i*.41),37.71-i,-4+i*1.19,.29))
        if s>0:
            # Long heron plumes drape over a second layer of dark reeds.
            # Start each vane independently to avoid parallel cut edges.
            for row,(ink,extra) in enumerate([('leaf',1.61),('reed',.71),('feather',.49),
                                               ('feather',-.32),('leaf',-.83)]):
                for j in range(3):
                    y=33.62+row*1.74-j*.58
                    z=-5.82-row*.24+j*.21
                    x=4.31-j*1.21
                    u=x+8.13+extra+(j%2)*1.33
                    v=y-12.21-j*1.22+row*1.41
                    mat=('sage' if row<2 else 'white') if j==2 and row!=4 else ink
                    taper(mantle,mat,(x-.89,y+1.87,z+.81,1.94,1.47),
                          (x+1.73,y-2.01,z-.49,2.64,1.39),
                          (u-2.71,v+2.03,z-.11,1.86,.91),(u,v,z+.76,.19,.18))
                    if (j+row)%2==0:
                        strip(mantle,'fern' if row not in (2,3) else 'bird',
                              (x+1.21,y-.97,z-1.24),(u-1.17,v+1.41,z-.71),.37,.31,end=(.18,.23))
            for j in range(4):
                x=2.47+j*.83
                y=38.81-j*.66
                z=-7.11+.71*j
                tip=26.41+j%2*2.17
                taper(mantle,'feather' if j!=2 else 'white',(x,y,z,1.68,1.71),
                      (x+2.41,33.31,z-.43,2.24,1.36),(x+5.94,tip+1.66,z-.31,1.21,1.04),
                      (x+7.77,tip,z-.03,.18,.19))
        for j in range(4):
            x=s*(1.27+j*1.51)
            z=-6.47+j*.37
            taper(mantle,('sage','reed','leaf','sage')[j],(x*.54,42.41,z+.83,1.14,.91),
                  (x,40.46,z,2.23,1.16),(x+s*(1.73+j*.27),37.31+j*.77,z-.41,.19,.27))
        taper(body,'gold',(0,41,-5.7,.53),(s*4.38,39,-6.29,.43),(s*6.77,39.66,-3.31,.33))
        for j in range(3):
            bevel(body,'bird',s*(1.84+j*1.14),39.41-j*.34,-6.46,.58,.76,.54)
    # Slender articulated neck and white skull with a long, closed bill.
    taper(body,'night',(0,40,-1,2.91),(1.26,47,-3.11,2.66))
    for j in (-1,1):
        taper(body,'bone',(j*1.71,44.78,-3.39,1.14),
              (j*1.67,42.93,-4.41,1.31),(j*1.41,38.91,-6.27,.23))
    head=body.joint('head',1.66,45.31,-3)
    keel(head,('bone','bone','white'),(0,.68,46.78,3.83,4.61,.29),
         (-3.46,1.34,47.21,5.14,6.11,.31),(-7.19,3.17,46.77,4.17,3.97,.29),
         (-8.31,3.66,46.14,2.53,1.97,.32))
    for s,n in SIDES:
        x=2.83+s*1.91
        z=-7.09+s*.87
        bevel(head,'night',x,46.94,z,2.13,1.81,1.78,.29,rx=-90,ry=-31+s*9)
        bevel(head,'pond',x+.34,46.76,z-.73,1.49,.98,1.33,.27,rx=-90,ry=-31+s*8)
        bevel(head,'sea',x+.48,46.78,z-1.26,.41,.34,.47,.29,rx=-90,ry=-31+s*8)
        strip(head,'bone',(x-.81,48.01,z-.17),(x+1.24,47.87,z-.28),.58,1.41)
        for k in range(3):
            taper(head,'bone',(1.41+s*1.84,47-k*.72,-4.63-k*.91,1.06),
                  (1.12+s*(3.03+k*.22),44.53-k*.71,-2.49-k*1.16,1.31),
                  (s*(4.14-k*.24),42.93-k*1.21,-1.51-k*1.19,.16))
    taper(head,'bronze',(3.41,45.97,-8.16,1.91,1.78),(7.72,41.01,-12.67,1.26,1.31),
          (10.42,37.67,-15.63,.64),(12.49,35.31,-17.96,.11))
    taper(head,'gold',(3.78,46.43,-8.48,1.47,1.84),(8.03,41.38,-12.97,1.01),
          (10.73,37.93,-15.84,.41),(12.49,35.31,-17.96,.09))
    taper(head,'wood',(3.72,46.01,-8.87,.39),(7.97,40.89,-13.32,.23),(11.76,36.09,-17.67,.08))
    crown=head.joint('hat',2,51,-3)
    bands(crown,('bark','wood','oak','rush'),R(48.91,20.87,18.37,5.42,2,-3),
          R(49.33,22.17,19.14,5.97,2,-3),R(50.11,22.23,19.17,5.97,2,-3),
          R(52.19,13.47,11.73,3.43,2,-3),R(53.47,8.19,7.74,2.64,2,-3))
    for i in range(24):
        a=i*pi/12
        sn,cs=sin(a),cos(a)
        taper(crown,'oak' if i%3 else 'bronze',(2+3.64*sn,53.39,-3-3.41*cs,1.13,.52),
              (2+10.91*sn,49.88,-3-9.54*cs,2.37,.96))
        if i%2==1:
            taper(crown,'bark',(2+1.86*sn,49.04,-3-1.81*cs,.87,.67),
                  (2+10.76*sn,48.91,-3-9.47*cs,1.02,.91))
    for i in range(6):
        x=-6.87+1.91*i
        z=-5.71+.83*(i%4)
        taper(crown,'leaf' if i%2 else 'sage',(x,51.18,z,2.23,1.37),
              (x-(2 if i%3 else -1.38),54.64,z+1.34,1.88,.82),
              (x-(4.66 if i%3 else -2.42),56.67+i%3,z+2.23,.22))
    for j,(x,y,z) in enumerate([(-13.63,49.63,-4.27),(-11.82,53.14,-5.42),
                                 (-7.31,56.14,-4.29),(-3.81,57.09,-1.61),
                                 (-1.41,58.61,-3.84),(5.83,56.3,-1.32)]):
        origin=(1.91-j%4*1.81,52.36,-2.91+j*.33)
        tip=(x-3.36+(1.36 if j>1 else 0),y+(-1.04,.21,.67,1.18,1.91,2.73)[j],z)
        shoulder=(x*.61,y-.34+max(0,1.91-j*.8),z+1.12)
        taper(crown,'leaf',(*origin,.64),(*shoulder,.41),(x,y,z,.31))
        taper(crown,'oak',(x,y,z,.84),(*tip,.68))
        strip(crown,'rush',tip,offset(tip,x=-.74,y=.37),.24,.31)
    for j in (1,3,5,8):
        a=pi*(j+.61)/12
        x,z=2+10.91*sin(a),-3-9.43*cos(a)
        y=47.18-(j*3)%7
        taper(crown,'leaf',(4,53.14,-5.87,.71),(x,50.46,z,.57),
              (x+2.69,47.71,z-.66,.56),(x+2.94,y,z-.46,.29))
        if j==3:
            strip(crown,'gold',(x+2.94,y,z-.46),(x+2.91,y-2.67,z-.58),.33,.31)
        elif j==5:
            strip(crown,'oak',(x+2.94,y,z-.46),(x+3.16,y-2.16,z-.51),.57,.48)
    bloom(crown,4.51,53.14,-7.01)
    bloom(crown,8.21,51.63,-3.61)
    # Both wrists grip the same hewn staff. The forearms articulate back
    # to the shoulders under the cloak at every catch and recovery.
    def point(y):
        return -5.31-.59*(y-34.14),y,-10.37
    oar=body.joint('oar',*point(34.14))
    strip(oar,'bark',point(48.21),point(3.81),.92,1.13,end=(.86,.94))
    strip(oar,'wood',offset(point(48.21),z=-.51),offset(point(3.81),z=-.42),.51,.27)
    taper(oar,('oak','bronze'),(*point(7.36),1.31,1.41),
          (*point(1.91),3.76,1.61),(*point(-3.21),3.01,1.24))
    for j in range(-1,2):
        w=.76 if j==0 else .39
        strip(oar,'gold' if j==0 else 'oak',offset(point(5.71-abs(j)*3.17),x=j*1.33,z=-.74),
              offset(point(-3.14),x=j*.96,z=-.69),w,.36,end=(.49,.29))
    for y in [47.81,45.02,37.71,28.21,9.31]:
        bevel(oar,'bronze',*point(y),1.53,.81,1.53,rz=30.54)
    for s,n in SIDES:
        x,y,z=point(41.46 if s<0 else 29.61)
        bevel(oar,'bird',x,y,z+.41,2.31,2.47,1.48,.27,rz=30.54)
        for j in range(4):
            q=x+(j-1.5)*.29
            w=y-(j-1.5)*.51
            taper(oar,'bone',(q+s*1.12,w+s*.67,z,.55),(q+s*.39,w+s*.21,z-.93,.51),
                  (q-s*.74,w-s*.47,z-.73,.39))
        taper(oar,'bone',(x-s*.87,y+.13,z+.31,.63),(x-s*.89,y+.84,z-.33,.44),
              (x-s*.38,y+1.21,z-.57,.42))
        wrist=oar.joint('wrist_'+n,x,y,z+.54)
        shoulder=body.joint('wing_'+n,s*4.19,38.72,-2.14)
        elbow=shoulder.joint('elbow_'+n,s*6.67,32.97,-5.31)
        strip(shoulder,'night',shoulder.point,elbow.point,2.19,1.91,end=(1.33,1.41))
        strip(elbow,'bone',elbow.point,wrist.point,1.27,1.38,end=(.78,.81))
        bevel(elbow,'bird',*elbow.point,1.41,1.53,1.41,.27)
    for j in range(2):
        x=-11.13+j*.87
        y=34.41-j*6.94
        taper(body,'rush',(-6.36,40,-3.61,.54),(-10.62,38.84,-4.23,.56),(x,y,-4.29,.26))
        bands(body,('bronze','gold'),R(y-2.83,1.66,1.64,.45,x,-4.28),
              R(y-1.88,1.39,1.34,.41,x,-4.28),R(y,.79,.83,.21,x,-4.28))
    body.translate(0,5.52,0)
    for key,length,walk in [('idle',4.84,False),('walk',2.07,True)]:
        c=r.clip(key,length,True)
        c.sway(hull,(1.03,1.91,1.46),.11)
        c.sway(hull,(0,.51,0),.34,(0,.72,0),move=True)
        c.sway(body,(3,8,2),.31)
        c.sway(head,(3,6,4),.67)
        c.sway(crown,(2,2,3),.52,(-2,0,-12))
        c.sway(oar,(4,3,7 if walk else 2.41),.12,base=(0,0,4.67 if walk else 1.92))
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
        c.attack(hull,(0,heave,0),(0,1.83,0),(0,1.6,0),move=True)
        c.attack(body,(8,-pull*.53,5),(-11,pull*.5,-roll),(2,6,2))
        c.attack(head,(12,7,3),(-tip,-24,6))
        c.attack(crown,(6,-11,-13),(-4,21,5),rest=(-2,0,-12))
        c.attack(oar,(23,-pull,-27),(-12,pull,26),(3,12,11))
        c.attack(chain,(26,3,-23),(hook,-9,-26),at=.61)
        for s,n in SIDES:
            c.attack('lamp_'+n,(16,1,13*s),(-32,11,-29*s),(13,0,15*s),at=.63)
            c.attack('feathers_'+n,(13,11,8*s),(-9,8,19*s),at=.59)
    for c in r.clips.values():
        for s,n in SIDES:oar_grip(c,n,s)
    return r


def oar_grip(c,side,s):
    joints=c.rig.joints
    arm=joints['wing_'+side].point
    elbow=joints['elbow_'+side].point
    wrist=joints['wrist_'+side].point
    upper=difference(elbow,arm)
    lower=difference(wrist,elbow)
    a,b=length(upper),length(lower)
    keys=[i/16 for i in range(17)] if c.contact is None else (
        0,.06,.12,.18,.24,.28,.3,.32,.3416,.47,.4775,.485,.4925,.5,.5075,.515,.5225,
        .53,.5375,.545,.5525,.56,.62,.675,.73,.785,.8416,.92,1)
    shifts={}
    reach={}
    fold={}
    for t in keys:
        parent,offset=frame(c,'mantle',t,spherical=True)
        rod,point=frame(c,'oar',t,spherical=True)
        target=apply(transpose(parent),difference(add(point,apply(rod,wrist)),offset))
        span=difference(target,arm)
        dist=length(span)
        # The scapula glides a little under the cloak at the extremes.
        slide=scale(span,1-min(a+b-.34,max(abs(a-b)+.34,dist))/dist)
        start=add(arm,slide)
        hinge=hinge_point(start,target,(s*.91,-1.43,.71),a,b)
        turn=align(upper,difference(hinge,start))
        shifts[t]=slide
        reach[t]=angles(turn)
        fold[t]=angles(product(transpose(turn),align(lower,difference(target,hinge))))
    c.rot('wing_'+side,reach)
    c.move('wing_'+side,shifts)
    c.rot('elbow_'+side,fold)
