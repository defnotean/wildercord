"""Kiln Widow. A flowered firing pot, one hinged petal lid over each
shoulder and a belly gate that slides out of the bed of coals on a cast.
"""
from math import atan2, degrees, pi, sin, cos, tan, hypot
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig, ZERO, SIDES, offset


def kiln_widow():
    r=Rig('overhaul/kiln_widow',{
        'kiln':'110b11 1d1119 341a1b 582722 933622',
        'iron':'130f19 211d27 37303a 494658 78615b',
        'clay':'32171b 5b2520 9a3d22 b85e2c d38f4c',
        'brass':'5e2b18 80411e b57335 e2994a ffd487',
        'chine':'746074 9c7e77 c6a494 e8c9b5 f4ddc7',
        'glaze':'83665e b18f80 ddbda6 f0d3bb fde4ce',
        'cobalt':'11162f 222458 343478 494e98 6777b4',
        'flame':'bd2202 ff4a06 ffe540',
        'crack':'a41e0d ff6007 ffad1c',
        'pupil':'ee6411 ffc729 ffff9f'
    },{'pupil':'eyes','flame':'glow','crack':'glow'})

    # One branch of cobalt peonies continues through each flare and
    # over the shoulder. The blue is reserved for painted surfaces.
    def paint(x,y):
        for px,py,size in [(9,10,1.04),(17,17,.67),(4,23,.64),(16,28,.42)]:
            a,b=(x-px)/size,(y-py)/size
            if a*a+b*b<2:return 'brass',3
            for k in range(5):
                u=2*pi*k/5+.19
                dx,dy=a*cos(u)+b*sin(u),b*cos(u)-a*sin(u)
                if (dx-3.68)**2*.63+(dy-.4)**2<3.64:
                    return 'cobalt',1+int(dx>=3)+int(dy<0)
        if y>=12:
            stem=round(9+3.48*sin((y-12)*.36))
            if x==stem or (x==stem-1 and y>20):return 'cobalt',1
            if 18<=y<25 and x==round(34-y):return 'cobalt',2
            if y>=27 and x==y-17:return 'cobalt',2
            if (x-5)**2+(y-17)**2<5:return 'cobalt',3
        if x==int(3-1.64*sin(y*.34)) and y>7 and y<15:return 'chine',3
        return 'glaze',2+(x+y//3)%11//7

    def brick(x,y):
        if (x+(y//4)*4)%7==0 or y%4==3:return 'kiln',2
        return 'clay',1+int((x//4+y//3)%3==0)+int(y%4==0)

    def enamel(owner,name,y0,y1,r0,r1,t=.94,count=12,ink='glaze',start=0,stop=32):
        """Lathe one painted band. Sloping pieces share a motif."""
        def level(y,d):
            return R(y,2*(d+t*.11)*tan(pi/count),t,.033,0,-d)
        if name:
            r.texture(name,21,stop-start,lambda x,y:paint(x,start+y))
        for i in range(count):
            cut(owner,ink,level(y0,r0),level(y1,r1),ry=-360*i/count,pivot=ZERO,
                **({'north':name} if name else {}))
    r.texture('flower',21,32,paint)
    r.texture('masonry',16,19,brick)
    belly=r.root.joint('pot',0,20,0)
    bands(belly,('kiln','clay','kiln','clay'),R(7.41,4.34,4.34,1.24),
          R(10.67,17.17,17.17,4.96),R(15.2,26.91,26.91,7.84),
          R(21,29.11,29.11,8.43),R(32,24.26,24.26,7.03))
    enamel(belly,None,10.02,14.69,7.21,13.51,1.63,12,'clay')
    enamel(belly,'lower',11.21,17.07,9.03,14.97,1.51,start=23,stop=32)
    enamel(belly,'waist',17,21.44,14.94,16.31,1.56,start=16,stop=23)
    enamel(belly,'round',21.39,27.31,16.31,16.11,1.59,start=6,stop=16)
    enamel(belly,'upper',27.21,31.2,16.14,14.27,1.52,start=0,stop=6)
    enamel(belly,None,29.4,33.53,14.72,12,1.48,12,'iron')
    enamel(belly,None,30.23,31.44,14.96,14.62,1.16,12,'crack')
    taper(belly,'glaze',(0,11.62,0,7.52),(0,7.11,0,3.09),(0,4.86,0,.26))
    for i in range(10):
        a=i*2*pi/10
        taper(belly,'chine',(9.23*sin(a),11.86,-9.23*cos(a),2.98),
              (9.84*sin(a),8.56,-9.84*cos(a),.31))

    # Firebrick oven mouth. Teeth on either side of a real sliding grate.
    fire=belly.joint('gate',0,23,-18.6)
    bevel(belly,'kiln',0,17.71,-16.67,10.61,8.12,4.87,north='masonry')
    bevel(belly,'kiln',0,19.28,-17.03,10.91,4.93,10.38,.29,rx=-90)
    bevel(belly,'crack',0,18.11,-19.63,7.98,.52,8.29,.29,rx=-90)
    bevel(belly,'flame',0,17.39,-19.94,7.78,.54,6.31,.29,rx=-90)
    for i in range(5):
        x=(i-2)*1.47
        taper(belly,'pupil',(x,14.91,-20.24,.98,.36),
              (x,17.48+((i*5)%3),-20.21,.18,.16))
        bevel(fire,'kiln',x,17.78,-20.56,.54,7.03-abs(i-2)*.58,.63)
    bevel(fire,'brass',0,20.52,-20.67,6.73,.63,.71)
    bevel(belly,'kiln',0,14.21,-18.92,12.01,1.29,5.19)
    bevel(belly,'clay',0,14.83,-21.17,11.67,.87,1.28)
    belly.hoop('kiln',0,18.21,-20.02,5.23,1.68,1.26,11,start=0,stop=180)
    belly.hoop('brass',0,18.21,-20.73,5.19,.41,.57,11,start=0,stop=180)
    taper(belly,'glaze',(0,13.56,-16.83,4.78,3.61),(0,8.92,-15.54,.31))
    for s,n in SIDES:
        for j in range(3):
            bevel(belly,'kiln',s*4.78,15.64+j*1.57,-19.87,2.06,1.37,2.57)
            bevel(belly,'brass',s*4.78,15.76+j*1.57,-21.21,.67,.67,.47,rz=45)
        bevel(belly,'brass',s*5.52,17.76,-20.83,.86,5.73,.72)
        taper(belly,'glaze',(s*4.58,14.12,-16.74,3.27),
              (s*6.12,10.48,-15.24,.24))
        # A stoneware fault branches from the eye to the ash drawer.
        marks=[(s*x,y,z) for x,y,z in [(4.71,27.66,-16.9),(5.21,25.34,-16.96),
            (7.33,24.23,-15.68),(8.12,22.33,-15.4),(11.14,20.71,-13.52),
            (12.61,18.97,-11.46),(13.46,16.13,-9.32)]]
        belly.path('clay',marks,1.11)
        belly.path('crack',[offset(p,z=-.61) for p in marks],.52,.49)
        bevel(belly,'kiln',s*4.36,28.17,-17.27,4.28,2.41,1.83,ry=-17*s,rz=21*s)
        bevel(belly,'pupil',s*4.62,27.53,-18.12,2.41,.96,.81,ry=-17*s,rz=21*s)
        taper(belly,'kiln',(s*4.63,27.38,-17.63,1.32),
              (s*4.32,28.61,-19.12,1.23))
        f=belly.joint('whisker_'+n,s*4.31,28.64,-19.63)
        taper(f,'crack',(s*4.16,27.64,-17.84,1.02),(s*5.43,31,-20.16,.87),
              (s*10.44,34.37,-21.13,.94),(s*17.37,42,-20.41,.86),
              (s*20.14,42.19,-20,.83),(s*22.96,44.31,-19.43,.76),
              (s*25.94,44.97,-19.17,.74),(s*28.76,43.61,-19.31,.66),
              (s*30.18,40.72,-19.81,.58),(s*29.44,37.21,-20.27,.49),
              (s*27.48,35.13,-20.14,.37),(s*25.21,34.36,-19.87,.13))

        for i,(x,y,z) in enumerate(((5.43,31,-20.16),(10.44,34.37,-21.13),
                                     (17.37,42,-20.41),(22.96,44.31,-19.43))):
            d=.94-i*.09
            bevel(f,'flame',s*x,y,z,d,d,d,.26,rz=s*13)

    lid=belly.joint('lid',0,32,3)
    enamel(lid,'shoulder',30.21,36.08,16.24,9.41,1.49,start=16)
    enamel(lid,'neck',36,40.14,9.51,5.81,1.44,start=0,stop=16)
    enamel(lid,None,40.14,42.11,5.84,5.16,1.67,12,'cobalt')
    enamel(lid,None,42.04,42.63,5.37,5.24,1.77,12,'brass')
    enamel(lid,'vase',42.53,48.39,5.13,4.28,1.23,10)
    enamel(lid,None,48.37,50.84,4.28,4.67,1.34,12)
    enamel(lid,None,50.81,51.44,4.64,4.77,1.39,12,'brass')
    enamel(lid,None,51.42,52.26,4.81,5.09,1.51,12,'cobalt')
    bevel(lid,'kiln',0,49.91,0,8.04,1.41,8.04,.29)
    bevel(lid,'flame',0,50.87,0,5.37,.98,5.34,.29)
    for s,n in SIDES:
        wing=lid.joint('flue_'+n,s*8,34,6)
        for i,(x,y,z,k) in enumerate([(8.35,44,7.42,4.14),(11.4,40,10.52,1.07),
                                     (14.37,35.01,6.7,4.1),(16.04,31.1,1.63,5.48)]):
            bore=1.51 if i in (0,3) else 1.19
            lip=s*(x+k)
            taper(wing,'iron',(s*(x-2.07),26,z,bore*2),(s*x,31,z,bore*2),
                  (s*x,y-.76,z,bore*2),(lip,y+2.08,z,bore*2),(lip,y+6.71,z,bore*2))
            for off in (y-5,y-1.3):
                bevel(wing,'brass',s*x,off,z,bore*2.19,.49,bore*2.19,.3)
            bevel(wing,'brass',lip,y+6.52,z,bore*2.54,.72,bore*2.54,.3)
            bevel(wing,'kiln',lip,y+6.97,z,bore*2.34,.49,bore*2.34,.3)
            bevel(wing,'clay',lip,y+7.26,z,bore*1.63,.18,bore*1.63,.3)
    for i in range(8):
        a=i*pi/4
        x,z=sin(a),-cos(a)
        plate=lid.joint('petal_'+str(i),x*9,36,z*9)
        def petal(y,rad,w,d):return R(y,w,d,.17,0,-rad)
        p=dict(ry=-45*i,pivot=ZERO)
        cut(plate,'glaze',petal(29.41,18.39,13.86,1.91),
            petal(36.67,9.37,7.22,1.73),north='flower',**p)
        cut(plate,'chine',petal(28.91,19.21,11.93,1.64),
            petal(29.54,18.13,13.71,1.96),**p)
        for s,n in SIDES:
            cut(plate,'glaze',R(27.62,1.32,1.09,.21,s*4.73,-19.82),
                R(29.64,5.91,1.83,.29,s*3.39,-18.37),**p)
        cut(plate,'glaze',petal(26.93,20.67,.88,1.03),
            petal(29.72,18.39,7.61,1.98),**p)
    # Three differently raked legs on each side, tapering into black iron.
    for s,n in SIDES:
        for k,(leg,x,y,z,fx,fz) in enumerate([
                ('foot',17.7,19,-16.31,21,-22),
                ('flank',26.62,22,-1.53,31.25,-.3),
                ('heel',18.5,17,14.7,22,21.5)]):
            name=leg+'_'+n
            p=(s*11.4,13.51,z*.54)
            joint=(s*x,y,z)
            end=(s*fx,.15,fz)
            socket=(s*8.13,14.03,z*.39)
            taper(belly,'kiln',(*socket,5.37),(*p,4.31))
            bevel(belly,'brass',*p,3.98,4.32,4.57,.27,ry=-s*(39-35*k))
            upper=belly.joint(name,*p)
            lower=upper.joint('knee_'+name,*joint)
            taper(upper,'iron',(*p,3.51),(*joint,2.71))
            taper(upper,'chine',(*offset(p,y=1.36),1.96,3.66),
                  (*offset(joint,y=1.39),3.66,3.72))
            bevel(upper,'clay',*joint,3.97,4.01,4.17,ry=-s*(39-35*k),rz=42)
            bevel(upper,'brass',*offset(joint,z=-2.24),1.79,1.79,.88,rz=45)
            mid=(s*(fx-.36),y*.63,fz*.88+z*.12)
            def toe(t):return tuple(a*(1-t)+b*t for a,b in zip(mid,end))
            taper(lower,'iron',(*joint,3.06),(*mid,2.34))
            taper(lower,'glaze',(*offset(joint,x=s*.33,y=1.67),2.37,2.52),
                  (*offset(mid,x=-s*.77,y=2.32),4.23,4.07),(*offset(mid,x=s*.69,y=-1.12),1.66))
            taper(lower,('chine','glaze','brass','clay','kiln','iron'),
                  (*mid,2.94),(*toe(.21),3.34),(*toe(.44),2.5),(*toe(.53),2.22),
                  (*toe(.66),1.76),(*toe(.81),1.11),(*end,.16))
            taper(lower,'crack',(*offset(toe(.31),z=-1.43),.43),
                  (*offset(toe(.62),z=-1.13),.27))

    def flare(i,amt):
        a=i*pi/4
        return (cos(a)*amt,0,sin(a)*amt)

    for name,span,w in [('idle',3.27,1),('walk',.97,1.7)]:
        c=r.clip(name,span,True)
        c.sway('pot',(1.66*w,0,.9*w),.31)
        c.sway('pot',(0,.83*w,0),.09,cycles=2,move=True)
        c.sway('gate',(0,.91,0),.06,(0,1.02,0),cycles=3,move=True)
        c.sway('lid',(0,.48,0),0,(0,.38,0),cycles=2,move=True)
        for i in range(8):
            c.sway('petal_'+str(i),flare(i,4.2*w),i*.123,flare(i,1.67))
        for s,n in SIDES:
            c.sway('whisker_'+n,(5.57*w,3*s,6*s),s*.19,cycles=3)
            c.sway('flue_'+n,(3*w,s,-2*s),.17*s,cycles=2)
            for k,leg in enumerate(('foot','flank','heel')):
                part=leg+'_'+n
                p=.23*s+k*.45
                c.sway(part,(12 if w>1 else 2.3,s*12 if w>1 else 0,s*(3+w)),p)
                c.sway('knee_'+part,(3,0,-s*6),p+.36)
    # Rise, turn, lean, damper height, leading leg, number of lid petals
    # that kick up hard. Each chimney rocks back against the pressure.
    poses=[(4,0,-16,6,0,8),(6,-14,11,2,-1,2),(3,26,-6,6,1,4),
           (2,0,-8,3,0,2),(1,-9,8,1,-1,6),(6,9,-6,6,1,8),
           (2,11,-21,7,1,4),(5,17,3,1,1,5),(1,-29,-8,7,-1,2),
           (4,0,-15,2,0,4),(1,16,13,5,1,7),(7,0,-4,6,0,8)]
    other=[('open',(1,0,8,7,0,0)),('cast',(5,4,-16,6,0,8)),('die',(3,6,4,0,1,4))]
    for name,(rise,yaw,tilt,door,side,count) in other+[('m'+str(i+1),p) for i,p in enumerate(poses)]:
        c=r.clip(name,1.56)
        c.attack('pot',(-tilt*.41,-yaw*.37,side*4),(tilt,yaw,-side*5),(tilt*.25,2,0),
                 rest=(12,-6,25) if name=='die' else ZERO)
        c.attack('pot',(0,rise*.72,1),(0,-1,-rise*.63),(0,1,0),
                 move=True,rest=(0,-6,0) if name=='die' else ZERO)
        c.attack('gate',(0,door*.49,0),(0,door,0),(0,door*.25,0),move=True)
        c.attack('lid',(0,-.74,0),(0,1+.49*count,.25),(0,1,0),move=True)
        for i in range(8):
            force=1 if min(i,8-i)*2<=count else .22
            c.attack('petal_'+str(i),flare(i,-3),flare(i,(21+door*2)*force),flare(i,9*force))
        for s,n in SIDES:
            u=s*side
            c.attack('whisker_'+n,(-7,-s*7,s*18),(tilt,-s*22,-s*29),(0,0,13*s))
            c.attack('flue_'+n,(6,0,-s*2),(-13,-s*4,s*12),(7,0,-s*7),at=.59)
            for k,leg in enumerate(('foot','flank','heel')):
                part=leg+'_'+n
                boost=1.35 if k==0 and u>=0 else .58 if k==1 else .2
                extend=boost*(1+.34*u)
                c.attack(part,(3*boost,9*s,s*13*extend),(-23*extend,s*-19*extend,-s*6),(2,s*7,s*3))
                c.attack('knee_'+part,(0,4*s,s*17*boost),(13*extend,3*s,-20*s*extend),(8,0,-2*s))
    return r
