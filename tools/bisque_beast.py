"""Kiln Widow. A flowered firing pot, one hinged petal lid over each
shoulder and a belly gate that slides out of the bed of coals on a cast.
"""
from math import pi, sin, cos, tan
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import taper
from bisque_steps import LEGS, footwork
from rig_art import Rig, ZERO, SIDES, offset


def kiln_widow():
    r=Rig('overhaul/kiln_widow',{
        'kiln':'110b11 1d1119 341a1b 582722 933622',
        'iron':'0b0a11 19161c 30282c 47414a 6a5c50',
        'clay':'32171b 5b2520 9a3d22 b85e2c d38f4c',
        'brass':'5e2b18 80411e b57335 e2994a ffd487',
        'chine':'725957 987963 c9a691 e7c7a9 ffe8cf',
        'glaze':'8b6553 b38f7a e3bd99 f3d7bb ffead4',
        'cobalt':'191933 2f2c65 3e4288 53579f 737fb1',
        'flame':'bd2202 ff4a06 ffe540',
        'crack':'b5260d f65405 ffc236',
        'oxidized':'4c120c 8d2011 c24415 ed6b17 ff9c32',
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
        return 'glaze',2+int(((x//4+y//5*3)%7)<2)

    def brick(x,y):
        if (x+(y//4)*4)%7==0 or y%4==3:return 'kiln',2
        return 'clay',1+int((x//4+y//3)%3==0)+int(y%4==0)

    def enamel(owner,name,y0,y1,r0,r1,t=.94,count=12,ink='glaze',start=0,stop=32):
        """Lathe one painted band. Sloping pieces share a motif."""
        def level(y,d):
            return R(y,2*(d+t*.11)*tan(pi/count),t,.033,0,-d)
        if name:
            r.texture(name,21,stop-start,lambda x,y:paint(x,start+y))
        if name and name!='vase':
            # Intervening white tiles with scattered florets instead of
            # a second complete spray between each main painted stem.
            def scattered(x,y):
                u,v=x,start+y
                if v<9 or (u<8 and v<22):return 'glaze',2+int(u<4 and v<11)
                ink,shade=paint(20-u,31-v)
                return (ink,shade)
            r.texture(name+'s',21,stop-start,scattered)
        for i in range(count):
            tile=name+'s' if name and name!='vase' and i%2 else name
            cut(owner,ink,level(y0,r0),level(y1,r1),ry=-360*i/count,pivot=ZERO,
                **({'north':tile} if tile else {}))
    r.texture('flower',21,23,paint)
    r.texture('masonry',16,19,brick)
    belly=r.root.joint('pot',0,20,0)
    bands(belly,('kiln','clay','kiln','clay'),R(7.41,4.34,4.34,1.24),
          R(10.17,18.31,18.31,5.11),R(15.2,26.91,26.91,7.84),
          R(21,29.11,29.11,8.43),R(32,24.26,24.26,7.03))
    enamel(belly,None,10.02,14.69,7.21,13.51,1.63,12,'clay')
    enamel(belly,'lower',10.21,17.07,9.41,15.16,1.51,start=23,stop=32)
    enamel(belly,'waist',17,21.44,15.13,16.31,1.56,start=16,stop=23)
    enamel(belly,'round',21.39,27.31,16.31,16.11,1.59,start=6,stop=16)
    enamel(belly,'upper',27.21,31.2,16.14,14.27,1.52,start=0,stop=6)
    enamel(belly,None,29.4,33.53,14.72,12,1.48,12,'iron')
    enamel(belly,None,30.23,31.44,14.96,14.62,1.16,12,'crack')
    # The lifted lid reveals the hot inner sleeve, without daylight
    # between the base of the flues and the pottery below.
    cut(belly,'kiln',R(31.24,24.1,24.1,7.03),R(36.23,18.21,18.21,5.31))
    cut(belly,'crack',R(32.41,23.64,23.64,6.94),R(33.81,22.11,22.11,6.34))
    taper(belly,'glaze',(0,11.62,0,8.13),(0,7.91,0,4.71),(0,5.97,0,.31))
    for i in range(10):
        a=i*2*pi/10
        taper(belly,'chine',(9.23*sin(a),11.86,-9.23*cos(a),2.98),
              (8.97*sin(a),8.91,-8.97*cos(a),.41))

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
    taper(belly,'glaze',(0,13.56,-16.83,5.13,3.81),(0,10.67,-17.69,3.86,2.11),
          (0,8.12,-16.54,.31))
    bevel(belly,'brass',0,23.63,-20.01,2.27,1.93,2.31)
    bevel(belly,'kiln',0,23.92,-21.12,1.14,1.03,.33)
    bevel(belly,'clay',0,13.14,-19.75,1.39,1.41,2.46,rz=45)
    for s,n in SIDES:
        for j in range(3):
            bevel(belly,'kiln',s*4.78,15.64+j*1.57,-19.87,2.06,1.37,2.57)
            bevel(belly,'brass',s*4.78,15.76+j*1.57,-21.21,.67,.67,.47,rz=45)
        bevel(belly,'brass',s*5.52,17.76,-20.83,.86,5.73,.72)
        taper(belly,'glaze',(s*4.58,14.12,-16.74,3.27),
              (s*6.12,10.48,-15.24,.24))
        # A stoneware fault branches from the eye to the ash drawer.
        marks=[(s*x,y,z) for x,y,z in [(4.71,27.66,-17.19),(5.21,25.34,-17.23),
            (7.33,24.23,-15.68),(8.12,22.33,-15.4),(11.14,20.71,-13.52),
            (12.61,18.97,-11.46),(13.46,16.13,-9.32)]]
        belly.path('clay',marks,1.36)
        belly.path('crack',[offset(p,z=-.71) for p in marks],.73,.61)
        bevel(belly,'kiln',s*4.41,28.21,-17.64,4.78,2.91,2.16,ry=-17*s,rz=21*s)
        bevel(belly,'pupil',s*4.49,27.71,-18.79,2.61,1.19,.94,ry=-17*s,rz=21*s)
        taper(belly,'kiln',(s*4.63,27.38,-17.63,1.32),
              (s*4.32,28.61,-19.12,1.23))
        f=belly.joint('whisker_'+n,s*4.31,28.64,-19.63)
        taper(f,'crack',(s*4.16,27.64,-17.84,1.02),(s*5.43,31,-20.16,.87),
              (s*10.44,34.37,-21.13,1.13),(s*17.37,42,-20.41,.99),
              (s*20.14,42.19,-20,.96),(s*22.96,44.31,-19.43,.88),
              (s*25.94,44.97,-19.17,.86),(s*28.76,43.61,-19.31,.76),
              (s*30.18,40.72,-19.81,.62),(s*29.44,37.21,-20.27,.51),
              (s*27.72,34.61,-20.14,.41),(s*26.11,32.61,-19.87,.13))

        for i,(x,y,z) in enumerate(((5.43,31,-20.16),(10.44,34.37,-21.13),
                                     (17.37,42,-20.41),(20.14,42.19,-20),(22.96,44.31,-19.43),
                                     (25.94,44.97,-19.17),(28.76,43.61,-19.31))):
            d=1.31-i*.086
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
        for i,(x,y,z,k) in enumerate([(8.04,43.8,6.27,4.46),(11.93,39.42,9.31,4.98),
                                     (15.89,34.83,6.89,3.96),(18.41,30.21,3.57,4.97)]):
            bore=(1.92,1.66,1.63,1.41)[i]
            mouth=x+k
            def pipe(rad,at,h):return R(h,2*rad,2*rad,rad*.58,s*at,z)
            # Through-bands share their cross section at each miter.
            bands(wing,'iron',pipe(bore,x-4.17,22.8),pipe(bore,x,27.82),pipe(bore,x,y-1.27),
                  pipe(bore,x+.83,y+.37),pipe(bore,mouth-.87,y+1.71),
                  pipe(bore,mouth,y+3.04),pipe(bore,mouth,y+7.11))
            for height,dx in ((y-4.06,x if i<3 else x-1.42),(y-1.72,x),(y+3.83,mouth)):
                cut(wing,'brass',pipe(bore*1.09,dx,height),pipe(bore*1.09,dx,height+.47))
            cut(wing,'brass',pipe(bore*1.19,mouth,y+6.53),pipe(bore*1.29,mouth,y+7.19))
            cut(wing,'kiln',pipe(bore*1.26,mouth,y+7.17),pipe(bore*1.31,mouth,y+7.58))
            cut(wing,'iron',pipe(bore*.96,mouth,y+7.53),pipe(bore*.96,mouth,y+7.67))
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
    # Six long porcelain shins. The last joint can stay on the tile
    # while the leg folds, and can turn to show the burnt edge.
    for s,n in SIDES:
        for k,(leg,start,high,ankle,toe) in enumerate(LEGS):
            name=leg+'_'+n
            p,joint,mid,end=((s*x,y,z) for x,y,z in (start,high,ankle,toe))
            socket=(s*8.13,14.03,p[2]*.63)
            taper(belly,'kiln',(*socket,5.37),(*p,4.31))
            bevel(belly,'brass',*p,3.98,4.32,4.57,.27,ry=-s*(39-35*k))
            upper=belly.joint(name,*p)
            lower=upper.joint('knee_'+name,*joint)
            spike=lower.joint('iron_'+name,*mid)
            taper(upper,'iron',(*p,3.66),(*joint,3.18))
            taper(upper,'chine',(*offset(p,y=1.36),2.33,4.06),
                  (*offset(joint,y=1.39),4.36,4.56))
            bevel(upper,'clay',*joint,4.13,4.11,4.37,ry=-s*(39-35*k),rz=42)
            bevel(upper,'brass',*offset(joint,z=-2.24),1.87,1.89,.91,rz=45)
            def point(t):return tuple(a*(1-t)+b*t for a,b in zip(mid,end))
            taper(lower,'clay',(*joint,3.97),(*mid,2.71))
            taper(lower,'glaze',(*offset(joint,z=-.34),3.76),(*offset(mid,z=-.34),2.91))
            taper(lower,'glaze',(*offset(joint,x=s*.33,y=1.32),2.89,3.15),
                  (*offset(mid,x=-s*.41,y=2.39),4.39,4.36),(*offset(mid,x=s*.41,y=-.61),2.46))
            taper(spike,('chine','glaze','brass','oxidized','kiln','iron'),
                  (*mid,3.21),(*point(.21),3.57),(*point(.37),2.91),(*point(.44),2.69),
                  (*point(.61),2.07),(*point(.78),1.42),(*end,.16))
            taper(spike,'crack',(*offset(point(.27),z=-1.53),.68),
                  (*offset(point(.62),z=-1.13),.49))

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
            c.sway('whisker_'+n,(4.57*w,3*s,4*s),s*.19,cycles=3)
            c.sway('flue_'+n,(3*w,s,-2*s),.17*s,cycles=2)
        footwork(c,name)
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
                 rest=(5,-4,13) if name=='die' else ZERO)
        c.attack('pot',(0,rise*.72,1),(0,-1,-rise*.63),(0,1,0),
                 move=True,rest=(0,-2.8,0) if name=='die' else ZERO)
        c.attack('gate',(0,door*.49,0),(0,door,0),(0,door*.25,0),move=True)
        c.attack('lid',(0,-.74,0),(0,1+.49*count,.25),(0,1,0),move=True)
        for i in range(8):
            force=1 if min(i,8-i)*2<=count else .22
            c.attack('petal_'+str(i),flare(i,-3),flare(i,(21+door*2)*force),flare(i,9*force))
        for s,n in SIDES:
            c.attack('whisker_'+n,(-7,-s*7,s*18),(tilt,-s*22,-s*29),(0,0,13*s))
            c.attack('flue_'+n,(6,0,-s*2),(-13,-s*4,s*12),(7,0,-s*7),at=.59)
        footwork(c,name)
    return r
