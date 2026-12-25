"""A chapel hollowed for a brood, its lancets still lit through old silk.
Eight three-jointed limbs move in diagonal groups under the reliquary."""
from math import sin, cos, pi
from rig_art import Rig, SIDES, ZERO, offset


def hollow_matron():
    r=Rig('overhaul/hollow_matron',{
        'hole':'0c0815 160d1d 23132d 36183e 451a48',
        'dark':'170c24 26122f 3e1847 5e2956 834266',
        'plate':'30102e 501945 772253 9d3571 c54885',
        'garnet':'4a0e2f 761340 a91855 df3970 f4718d',
        'shell':'532331 81413b ac6853 d79570 f4c59b',
        'ivory':'784848 a27259 d39a70 f2c69a fff1c9',
        'lace':'8a6271 b78c86 dab9a9 f9dfc6 fff8de',
        'strand':'665070 976e8d be96a0 e2bcb5 fff6d5',
        'venom':'741648 bf1b68 f45291',
        'eye':'d02882 ff63d2 fff0ec'
    },{'venom':'glow','eye':'eyes'})
    def tracery(x,y):
        a=abs(x-6)
        if a+max(0,6-y)>5:return 'hole',2
        if a==5 or (a==0 and y>8):return 'dark',3
        d=abs(y-10)
        if a+d in (2,3,6) or a==0 and y<8:return 'venom',1+(a+y)%3
        if abs(a-3)+abs(y-17)<2:return 'eye',1
        return 'garnet',1+(x*7+y*2)%3
    r.texture('rose',13,22,tracery)
    body=r.root.joint('heart',0,17,0)
    body.box('hole',0,18,-2,23,14,26)
    body.box('dark',0,20,-3,24,15,23,north='rose')
    body.box('plate',0,24,-4,20,11,22)
    head=body.joint('head',0,20,-12)
    head.box('dark',0,18,-15.72,16.64,11.47,11.1,rx=-9)
    head.box('plate',0,20.5,-17.11,17.48,8.84,10.73,rx=-9)
    head.box('garnet',0,22.7,-17.2,11.73,6.28,9.85,rz=10)
    head.box('ivory',0,25,-17.42,4.6,4.58,5.67,rz=45)
    head.box('venom',0,25,-20.62,2.69,2.6,1.27,rz=45)
    for s,n in SIDES:
        for i,(x,y,z,d) in enumerate([(3.22,20.22,-22.8,3.67),(7,19.82,-20.3,2.51),
                                     (6.44,16.81,-21.54,1.94),(1,17.43,-22.1,1.11)]):
            head.box('hole',x*s,y,z,d+1.41,d+1.44,2.66,rz=45,ry=-s*9)
            head.box('venom',x*s,y,z-1.45,d+.46,d+.51,1.62,rz=45,ry=-s*9)
            head.box('eye',x*s,y+.12,z-2.37,.75*d,.8*d,1.18,rz=45,ry=-s*11)
            if i<2:head.box('lace',x*s-.51,y+.55,z-3.12,.85,.85,.64)
        head.path('ivory',[(0,25.18,-21.23),(s*5,24.36,-20.54),(s*9,21.7,-19)],1.37)
        head.beam('lace',(s*5,24.36,-20.54),(s*6.37,27.5,-20.98),1.46)
        fang=head.joint('fang_'+n,s*3.9,16,-21)
        fang.box('shell',s*3.9,15.63,-22.61,4.66,4.16,4.58,rz=s*21)
        fang.beam('ivory',(s*3.91,15.5,-23.16),(s*4.09,10,-25.84),2.91)
        fang.beam('lace',(s*4.09,10,-25.84),(s*2.73,6.7,-26.33),1.67)
        fang.beam('ivory',(s*2.73,6.7,-26.33),(s*1.43,4.9,-26.2),.84)
        fang.box('venom',s*4.82,10.2,-24.54,.62,5.92,.71)
        palp=head.joint('palp_'+n,s*7.65,15,-15)
        palp.beam('plate',(s*7.65,15,-15),(s*11,15,-20),3.11)
        palp.beam('ivory',(s*11,15,-20),(s*9.58,11,-23),2.02)
    # The dome has a square nave with angled side chapels. The stained glass
    # catches the eye above the eight real eyes, even while inverted.
    dome=body.joint('chapel',0,22,6)
    dome.box('dark',0,33,9,31,27,27.6)
    dome.box('plate',0,43.11,9,28,14.27,25)
    dome.box('garnet',0,49.63,9,19,9.54,16.5)
    dome.box('dark',0,54.5,9,12.68,7.32,12.33)
    for i in range(8):
        a=pi*i/4
        x,z=sin(a)*14.6,9-cos(a)*14.6
        dome.box('hole',x,35.5,z,12.44,23.1,6.38,ry=-i*45)
        dome.box('plate',x*1.18,36,9+(z-9)*1.18,10.14,17.75,2.2,ry=-i*45,north='rose')
        for s,n in SIDES:
            def pos(rad,dx,y):return sin(a)*rad+cos(a)*dx,y,9-cos(a)*rad+sin(a)*dx
            dome.beam('shell',pos(18.46,s*5,26),pos(18.58,s*5,42),1.42)
            dome.path('ivory',[pos(18.58,s*5,42),pos(18.38,s*4,45.4),pos(17.67,0,49.81)],1.39)
        dome.beam('lace',pos(17.68,0,47),pos(17.55,0,52.55),1.26)
        dome.box('ivory',*pos(17.52,0,50.5),2.57,2.53,2,rz=45)
        cusp=a+pi/8
        def tip(u,v):return sin(cusp)*u,v,9-cos(cusp)*u
        dome.path('lace',[tip(20,25),tip(19.3,40),tip(14,49),tip(6,56),tip(0,59)],1.51)
        dome.path('strand',[tip(20,39),tip(22,30),tip(25,22)],.89)
        dome.beam('lace',tip(14,48),tip(14.3,54.7),1)
        dome.box('ivory',*tip(14.27,51.75),2,2,2,rz=45)
        dome.beam('strand',tip(19.64,38),pos(19,1,32),.69)
    # Traction silk stays under strain over the heavy dome. A hanging web
    # is flatter on the shoulders and rises to one pale knot on top.
    for s,n in SIDES:
        apex=(s*.47,60,-.44)
        corner=(s*14.8,47,-7.8)
        knee=(s*24.4,37.4,-4)
        edge=(s*30.6,28.63,2)
        dome.path('lace',[apex,corner,knee,edge],1.4)
        dome.path('lace',[apex,(s*7.35,49,-10.7),(s*11.28,37,-10.48),(s*13.5,30.6,-11)],1.18)
        dome.path('strand',[corner,(s*16.2,38,-8.8),(s*18,27.4,-10.6)],1.46)
        for j in range(3):
            first=(s*(7.41+1.44*j),50-j*5.17,-10.9)
            mid=(s*(12.8+1.85*j),45.36-j*5,-10.72)
            last=(s*(15+3*j),46.71-j*4.67,-8.34)
            dome.path('lace',[first,mid,last],.77)
        dome.path('strand',[knee,(s*22.6,31,-6),(s*20.3,29.6,-8),corner],.93)
        for j in range(4):
            dome.box('lace',s*(23.5+j*1.92),33.2-j*2.38,-4.61+1.41*j,1.19,5+j%2*4,1.36,rz=-6*s)
    dome.box('shell',0,58.91,9,5.7,4.2,5.7)
    dome.box('ivory',0,62.54,9,2.24,7.41,2.24)
    dome.box('lace',0,62.38,9,6.33,1.35,1.38)
    for i in range(7):
        x=(i-3)*3.63
        drip=body.joint('brood'+str(i),x,16,5)
        drip.box('plate',x,12.45,5,1.7,8.34,1.73)
        drip.box('venom',x,9.28,5,.82,5+i%3*3,.82)
    # Front pair reaches forward under the mandibles. Rear pair carries
    # the bulk of the dome, with loose web spanning the outer arches.
    for s,n in SIDES:
        for i,(w,h,z,x,fz) in enumerate([(16.5,27,-22,14,-33),(26,29.6,-12,28,-21),
                                           (32,27,3,41,1),(28.4,31,17,41.6,31)]):
            tag=n+str(i)
            hip=(s*9,17,i*5-10)
            knee=(s*w,h,z)
            ankle=(s*x,11,fz)
            toe=(s*(x+1.4),.45,fz-1.23)
            leg=body.joint('leg_'+tag,*hip)
            leg.beam('dark',hip,knee,5,5.4,.75)
            leg.beam('plate',offset(hip,y=1.73),offset(knee,y=1.68),3.5,3.88)
            leg.box('shell',*knee,5.93,6.36,6.18,rx=21,rz=s*16)
            leg.box('ivory',*offset(knee,y=1.53),5.2,4.7,5.66,rx=18,rz=s*22)
            shin=leg.joint('shin_'+tag,*knee)
            shin.beam('dark',knee,ankle,4.61,5.04)
            shin.beam('plate',offset(knee,z=-2),offset(ankle,z=-1.68),3.43,2.67)
            mid=tuple(a*.37+b*.63 for a,b in zip(knee,ankle))
            shin.box('ivory',*mid,5.65,3.58,5.7,rx=9,rz=17*s)
            shin.box('shell',*offset(mid,y=-1.42),4.68,2.93,5.13,rx=9,rz=17*s)
            shin.beam('lace',offset(mid,x=s*1.7),offset(mid,x=s*4.3,y=-6),1.19)
            tip=shin.joint('tip_'+tag,*ankle)
            tip.beam('ivory' if i%2==0 else 'shell',ankle,offset(toe,y=5),3.1)
            tip.beam('lace',offset(toe,y=5),toe,1.56)
            if i>1:
                leg.path('strand',[offset(hip,y=1),offset(knee,x=-s*4,y=-9),offset(knee,y=-2)],.81)
        for i in range(3):
            a=(s*17,31+i*5.35,7-i*4.54)
            b=(s*(26-i*1.8),22+i*2,5-i*8.1)
            dome.beam('lace',a,b,.96)
            dome.beam('strand',b,offset(b,y=-7.63+i),.53)

    for key,length,walk in [('idle',3.2,False),('walk',.89,True)]:
        c=r.clip(key,length,True)
        c.sway(body,(2,2,2),.19)
        c.sway(body,(0,.74 if walk else .42,0),.4,cycles=2 if walk else 1,move=True)
        c.sway(head,(8,8,4),.41)
        c.sway(dome,(-3.3,-2,1.84),.22)
        for s,n in SIDES:
            c.sway('fang_'+n,(2,s*7.41,6*s),s*.19)
            c.sway('palp_'+n,(13,19*s,4),s*.25)
            for i in range(4):
                tag=n+str(i)
                p=(s+1)*.25+i*.54
                c.sway('leg_'+tag,(4 if walk else 1,16*s if walk else s,7*s if walk else 1),p)
                c.sway('shin_'+tag,(-13 if walk else -2,3*s,-10*s if walk else 1),p+.23)
                c.sway('tip_'+tag,(11 if walk else 1,-2,4*s),p+.33)
        for j in range(7):c.sway('brood'+str(j),(8,-1,-6),.13*j)
    c=r.clip('bed',4.51,True)
    c.sway(body,(2,5,2),.35,(-68,0,0))
    c.sway(body,(0,1,0),.1,(0,6,0),move=True)
    c.sway(head,(5,10,2),.7,(34,0,0))
    for s,n in SIDES:
        for i in range(4):
            tag=n+str(i)
            c.sway('leg_'+tag,(4,5,3),s*.12+i*.1,(8,2,-42*s))
            c.sway('shin_'+tag,(8,7,5),s*.27+i*.13,(17,2,49*s))
    for name,length,arch,twist,reach,fall,bite in [
        ('m1',1.71,24,8,26,8,3),('m2',1.43,9,8,10,-1,8),
        ('m3',1.88,-22,6,-14,-7,6),('m4',1.38,17,16,24,1,26),
        ('m5',1.81,9,53,38,2,11),('m6',1.72,17,-22,14,-4,-17),
        ('m7',1.54,23,-9,33,6,13),('m8',1.27,2,-32,21,-1,8),
        ('m9',1.48,-7,8,-2,5,4),('m10',1.29,8,18,17,-3,-11),
        ('m11',1.56,-25,14,21,-6,12),('m12',1.85,-19,-17,13,-4,3),
        ('m13',1.49,28,4,40,9,23),('m14',1.66,-28,37,-17,8,13),
        ('m15',1.68,8,0,33,4,17),('m16',1.97,-5,18,27,-4,28),
        ('m17',1.56,14,14,16,-2,16),('m18',1.75,6,-12,45,-3,-8),
        ('m19',1.93,29,-22,32,-5,21),('m20',1.73,13,-31,-12,6,27),
        ('m21',2.1,11,12,33,-9,-19),('cast',1.79,18,19,38,3,6),
        ('open',1.63,0,-29,23,7,-13),('die',2.3,25,17,39,11,3)]:
        c=r.clip(name,length)
        c.attack(body,(arch,-twist,2),(-arch*.73,twist,-6),(2,4,0))
        c.attack(body,(0,2.4,3),(0,-fall,-4.8),(0,0,-2),move=True)
        c.attack(dome,(-arch*.61,-8,3),(arch*.72,-12,4),at=.62)
        c.attack(head,(9,7,1),(-arch,-4,6),(-3,-6,0))
        for s,n in SIDES:
            c.attack('fang_'+n,(-9,-27*s,31*s),(22,bite*s,-13*s))
            c.attack('palp_'+n,(0,-28*s,11*s),(-17,26*s,-19*s))
            for i in range(4):
                tag=n+str(i)
                height=reach*(1-i*.27)
                c.attack('leg_'+tag,(17-i*7,-twist*.61,height*s),(-14+i*5,twist*.71,-height*s*.47),at=.54+i*.019)
                c.attack('shin_'+tag,(4,-18*s,-height*s*.6),(17,9,s*14),at=.57+i*.02)
                c.attack('tip_'+tag,(12,-7,-3*s),(-17,7,3*s),at=.61+i*.02)
    return r


def silk_strand():
    r=Rig('overhaul/silk_strand',{'braid':'714357 d4a490 fff8dc'},{})
    r.root.box('braid',0,8,0,1.08,16,1.08)
    r.clip('walk',1,True).sway('root',(0,3,0))
    return r
