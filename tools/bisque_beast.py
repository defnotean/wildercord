"""Kiln Widow. A flowered firing pot, one hinged petal lid over each
shoulder and a belly gate that slides out of the bed of coals on a cast.
"""
from math import atan2, degrees, pi, sin, cos, tan, hypot
from rig_art import Rig, ZERO, SIDES, offset


def kiln_widow():
    r=Rig('overhaul/kiln_widow',{
        'kiln':'110b11 1d1119 341a1b 582722 933622',
        'iron':'130f19 211d27 37303a 494658 78615b',
        'clay':'32171b 5b2520 9a3d22 b85e2c d38f4c',
        'brass':'5e2b18 80411e b57335 e2994a ffd487',
        'chine':'746074 9c7e77 c6a494 e8c9b5 f4ddc7',
        'glaze':'826259 b99585 e8d3bf f6e8d8 fff8e4',
        'cobalt':'12173a 182462 293792 3f64bc 708fdf',
        'flame':'d43e09 ff7c0a fff8a0',
        'crack':'b93811 ff6e18 ffd45e',
        'pupil':'ee6411 ffc729 ffff9f'
    },{'pupil':'eyes','flame':'glow','crack':'glow'})

    # A hand painted peony, its trailing stem and a repaired seam.
    def paint(x,y):
        a,b=x-7,y-7
        if (a,b) in ((0,0),(0,1),(1,0)):return 'brass',4
        for k in range(5):
            u=2*pi*k/5+.19
            dx,dy=a*cos(u)+b*sin(u),b*cos(u)-a*sin(u)
            if (dx-3.45)**2*.65+(dy-.4)**2<3.68:return 'cobalt',1+int(dx>=3)+int(dy<0)
        if y in (0,20):return 'brass',3-int(y>15)
        if y==1 or y==19:return 'cobalt',2
        if (y in (2,18) and x%5<=2) or (y==17 and x%5==1):return 'cobalt',3
        if y>=10:
            stem=round(7-4*sin((y-10)*.71))
            if x==stem:return 'cobalt',2
            if abs(x-11)+abs(y-13)<3 or abs(x-2)+abs(y-15)<2:return 'cobalt',3
        if x==[1,2,2,1,1,1,2,1][y%8] and y>4:return 'brass',2
        return 'glaze',3 if x<6 and y<17 else (1 if x==14 else 2)

    def brick(x,y):
        if (x+(y//4)*4)%7==0 or y%4==3:return 'kiln',2
        return 'clay',1+int((x//4+y//3)%3==0)+int(y%4==0)

    r.texture('flower',15,21,paint)
    r.texture('masonry',16,19,brick)
    belly=r.root.joint('pot',0,20,0)
    belly.box('kiln',0,20,0,20,18,20,north='masonry')
    belly.box('iron',0,9.9,0,16.79,3.53,16.79)
    belly.box('clay',0,12.11,0,21.21,4.36,21.21,ry=45)
    def skin(owner,mat,y0,y1,r0,r1,thick,n,art=None):
        rad=(r0+r1)/2
        width=2*max(r0,r1)*tan(pi/n)+.14
        for i in range(n):
            a=i*2*pi/n
            owner.box(mat,sin(a)*rad,(y0+y1)*.5,-cos(a)*rad,width,
                      hypot(y1-y0,r1-r0)+.12,thick,rx=degrees(atan2(r0-r1,y1-y0)),ry=-360*i/n,
                      **({'north':art} if art else {}))
    skin(belly,'clay',11,15,10.92,15.53,2.13,12,'masonry')
    skin(belly,'brass',14,15.4,15.51,15.77,2.74,12)
    skin(belly,'glaze',15.28,23.84,15.65,17.4,2.07,12,'flower')
    skin(belly,'glaze',23.67,31.2,17.34,13.48,2.31,12,'flower')
    skin(belly,'brass',23.16,24.12,17.58,17.51,2.22,12)
    skin(belly,'iron',29.4,33.53,15.28,12,2.37,12)
    skin(belly,'crack',30.23,31.44,15.35,14.62,2.24,12)

    # Firebrick oven mouth. Teeth on either side of a real sliding grate.
    fire=belly.joint('gate',0,23,-18.6)
    belly.box('kiln',0,18.07,-17.54,10.61,9.17,4.27,north='masonry')
    belly.box('crack',0,18.11,-19.74,7.91,6.87,.57)
    belly.box('flame',0,17.39,-20.29,6.89,5.54,.62)
    for i in range(5):
        x=(i-2)*1.37
        belly.box('pupil',x,16.79,-20.67,.96,3.24+((i*5)%3),.34)
        fire.box('iron',x,18.13,-21.1,.6,7.55,1.07)
    fire.box('brass',0,21.62,-21.12,7.72,.94,1.38)
    belly.box('kiln',0,14.23,-19.94,13.43,1.29,5.41)
    belly.box('brass',0,14.8,-22.26,13.77,1.02,1.61)
    belly.box('glaze',0,11.5,-18.35,5.37,5.37,3.63,rz=45)
    belly.box('cobalt',0,11.45,-20.34,2.72,2.72,1.17,rz=45)
    belly.box('brass',0,11.47,-21.04,1.63,1.63,1.27,rz=45)
    for s,n in SIDES:
        for j in range(3):
            b=belly
            b.box('clay',s*4.81,16.61+j*2.08,-20.51,2.37,1.84,2.71)
            b.box('brass',s*4.81,16.88+j*2.08,-21.92,.87,.87,.47,rz=45)
        b.box('kiln',s*2.37,22.26,-19.77,7.36,3.24,3.21,rz=-29*s)
        b.box('brass',s*2.49,22.73,-21.39,6.81,1.16,1.94,rz=-29*s)
        b.box('brass',s*6.76,21.25,-19.17,1.31,5.71,1.34,rz=9*s)
        # Small inset eyes in the seam under the roof.
        b.box('iron',s*5.16,27.52,-17.84,6.43,3.63,2,ry=-17*s,rz=21*s)
        b.box('pupil',s*5.35,27.24,-19.03,4.7,1.28,1.31,ry=-17*s,rz=21*s)
        b.box('kiln',s*5.31,27.3,-19.83,.68,1.56,.68,rz=-8*s)
        f=b.joint('whisker_'+n,s*4.31,28.64,-19.63)
        f.path('flame',[(s*x,y,z) for x,y,z in [(4.31,28.64,-19.63),(9,31,-21.6),(11,36,-22),(21,42,-21),(23,44,-20)]],.71)
        f.path('crack',[(s*x,y,z) for x,y,z in [(23,44,-20),(26,44.4,-19),(29,41,-18),(28,37.1,-17)]],.47)

    lid=belly.joint('lid',0,32,3)
    skin(lid,'glaze',32,36,15.62,9,2.49,12,'flower')
    skin(lid,'brass',35.34,36.28,10.21,9.82,3.23,12)
    skin(lid,'glaze',36.25,42,10.7,6,2.21,10,'flower')
    skin(lid,'cobalt',41.53,42.78,6.61,6.12,2.14,10)
    skin(lid,'brass',42.74,43.7,6.01,5.67,2.11,10)
    skin(lid,'glaze',43.34,50,5.6,4.2,2.12,8,'flower')
    skin(lid,'cobalt',49.7,51.38,4.76,4.98,2.22,8)
    skin(lid,'brass',51.37,52.25,5,5.1,2.54,8)
    lid.box('kiln',0,49.91,0,6.83,1.41,6.83)
    lid.box('flame',0,50.87,0,4.64,.98,4.64)
    for s,n in SIDES:
        wing=lid.joint('flue_'+n,s*8,34,6)
        for i,(x,y,z,k) in enumerate([(10,45,8,4.5),(12,42,12,1.3),(15,38,5,4.7),(16,36,0,6)]):
            bore=1.54 if i in (0,3) else 1.24
            wing.box('iron',s*x,(y+26)/2,z,bore*2,y-26,bore*2)
            wing.beam('iron',(s*x,y-.7,z),(s*(x+k),y+2.2,z),bore*2)
            wing.box('iron',s*(x+k),y+3.7,z,bore*2,4.62,bore*2)
            for off in (y-5,y-1.3):
                wing.box('brass',s*x,off,z,bore*2.26,.87,bore*2.26)
            wing.box('brass',s*(x+k),y+5.44,z,bore*2.5,.92,bore*2.5)
            wing.box('kiln',s*(x+k),y+6.1,z,bore*2.3,.48,bore*2.3)
            wing.box('crack',s*(x+k),y+6.4,z,bore*1.24,.23,bore*1.24)
    for i in range(8):
        a=i*pi/4
        x,z=sin(a),-cos(a)
        plate=lid.joint('petal_'+str(i),x*9,36,z*9)
        def leaf(mat,rad,y,w,h,d,**faces):
            plate.box(mat,x*rad,y,z*rad,w,h,d,rx=48,ry=-45*i,**faces)
        leaf('brass',14.37,31.31,11.8,13.8,2.54)
        leaf('glaze',14.93,32.34,11.64,13.14,2.6,north='flower')
        leaf('glaze',19.88,27.87,8.39,2.11,1.87)
        leaf('cobalt',21.13,26.84,5.42,1.89,1.21)
        leaf('brass',22.12,26,2.6,1.79,1.42)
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
            upper=belly.joint(name,*p)
            lower=upper.joint('knee_'+name,*joint)
            upper.beam('iron',p,joint,3.58)
            upper.beam('glaze',offset(p,y=1.33),offset(joint,y=1.33),3.81,4.31,north='flower')
            upper.box('clay',*joint,4.36,4.36,4.36,ry=-s*(39-35*k),rz=45)
            upper.box('brass',*offset(joint,z=-2.24),3.13,3.13,.88,rz=45)
            upper.box('cobalt',*offset(joint,z=-2.78),1.72,1.72,.6,rz=45)
            mid=(s*(fx+.53),y*.64,fz*.88+z*.12)
            def toe(t):return tuple(a*(1-t)+b*t for a,b in zip(mid,end))
            lower.beam('chine',joint,mid,3.88,3.55)
            lower.beam('glaze',offset(joint,x=s*.53),offset(mid,x=s*.53),3.71,3.36,north='flower')
            lower.beam('glaze',mid,toe(.43),3.19)
            lower.beam('brass',toe(.4),toe(.52),3.29)
            lower.beam('clay',toe(.51),toe(.7),2.61)
            lower.beam('crack',toe(.68),toe(.74),2.27)
            lower.beam('kiln',toe(.71),toe(.89),1.89)
            lower.beam('iron',toe(.88),end,.98)

    def flare(i,amt):
        a=i*pi/4
        return (cos(a)*amt,0,sin(a)*amt)

    for name,span,w in [('idle',3.27,1),('walk',.97,1.7)]:
        c=r.clip(name,span,True)
        c.sway('pot',(1.66*w,0,.9*w),.31)
        c.sway('pot',(0,.83*w,0),.09,cycles=2,move=True)
        c.sway('gate',(0,.55,0),.06,(0,.55,0),cycles=3,move=True)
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
