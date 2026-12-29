"""A chapel hollowed for a brood, its lancets still lit through old silk.
Eight three-jointed limbs move in diagonal groups under the reliquary."""
from math import sin, cos, pi
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig, SIDES, ZERO, offset
from weaver_steps import buried, footwork, silk_origin


def hollow_matron():
    r=Rig('overhaul/hollow_matron',{
        'hole':'0c0815 160d1d 23132d 36183e 451a48',
        'dark':'160d24 281132 45153c 66264f 8e3c76',
        'plate':'2f0f36 471446 69225b 922e70 c25b9b',
        'garnet':'420e39 5d1451 85206c b43189 e65f9d',
        'shell':'63424c 8f6157 b8866b dfa782 f6c8a4',
        'ivory':'85605a af826d dfb595 f7dbb6 fff0d2',
        'lace':'8a6271 b78c86 dab9a9 f9dfc6 fff8de',
        'strand':'866379 b38aa0 e4bec4 f1dcce fffaf1',
        'venom':'741648 a61776 df49ac',
        'eye':'d02882 ff63d2 fff0ec'
    },{'venom':'glow','eye':'eyes'})
    def tracery(x,y):
        a=abs(x-9)
        if a+max(0,10-y)>8:return 'hole',2
        if a==8 or (a==0 and y>13):return 'hole',3
        if a==0 and y<12 or a+abs(y-14) in (4,9) or abs(y-24)+abs(a-5)==4:return 'hole',1
        if y>9 and a==7 or a in (1,5) and y+2*a==16:return 'dark',0
        if abs(a-3)+abs(y-14)<2 or a+abs(y-8)<2 or (a==1 and y==20):return 'venom',1
        if abs(a-4)+abs(y-23)<2:return 'garnet',4
        if a==4 and y>19:return 'hole',0
        if a+abs(y-14)==6 or abs(a-2)+abs(y-9)==2:return 'garnet',3
        if (a==3 and 7<=y<=11 or a==6 and 11<=y<16) and (y+a)%4:return 'venom',1
        return 'garnet',1+(x//3*7+y//2)%2 if y<23 else 0
    r.texture('rose',19,31,tracery)
    body=r.root.joint('heart',0,22,0)
    keel(body,('hole','dark','plate'),(13,0,24,21,13,.29),(2,0,23,27,21,.27),
         (-10,0,23,24,17,.34),(-17,0,25,17,13,.31))
    head=body.joint('head',0,20,-12)
    keel(head,('dark','plate','garnet'),(-10,0,20,14,12,.31),(-16,0,20,18,14,.27),
         (-21,0,19.6,17,12,.35),(-23,0,19,10,8,.28))
    bevel(head,'ivory',0,25,-20.92,2.5,2.5,2.8,rz=45)
    bevel(head,'venom',0,25,-22.46,1.78,1.74,.77,rz=45)
    for s,n in SIDES:
        # Double irises, lower two eyes recessed under a hood of chitin.
        for i,(x,y,z,d) in enumerate([(3.06,20.32,-22.96,2.59),(7,19.82,-21.52,1.62),
                                     (5.98,17.12,-22.03,1.54),(1,17.43,-22.83,1.09)]):
            for ink,dia,depth in [('hole',d+1.58,.13),('dark',d+.68,.81),
                                  ('venom',d,.99),('eye',d*.72,1.28)]:
                bevel(head,ink,x*s,y,z-depth,dia,1.34,dia,.3,rx=-90,ry=-s*12)
            if i<2:head.box('lace',x*s+.23,y+.5,z-1.96,.64,.62,.28)
        taper(head,'ivory',(0,25.18,-21.23,1.33),(s*4,26,-20,1.31),
              (s*7.5,23,-19.8,1.09),(s*8.71,21.24,-19.5,.41))
        taper(head,'lace',(0,25.23,-22.17,1.03),(s*3.31,25.59,-21.67,1.11),
              (s*6.76,23.76,-21.43,.83),(s*8.33,21.17,-20.92,.26))
        taper(head,'strand',(s*4.12,25.91,-20,1.07),(s*5.78,27.81,-20.2,.19))
        taper(head,'lace',(s*6.3,24.23,-20.5,.94),(s*6.18,22.62,-21.65,.23))
        taper(head,'ivory',(s*2.43,25.71,-21.47,.71),(s*3.44,27.49,-21.57,.16))
        bevel(head,'eye',s*4.91,23.29,-21.43,.63,.61,.59,.27)
        fang=head.joint('fang_'+n,s*3.9,16,-21)
        bevel(fang,'dark',s*3.9,15.63,-22.61,4.72,4.23,4.66,rz=s*20)
        taper(fang,('shell','ivory','lace','ivory'),(s*3.96,16.1,-22.91,3.34),
              (s*4.33,14,-24.37,2.98),(s*4.09,10,-25.84,1.92),
              (s*2.73,6.7,-26.33,.82),(s*1.43,4.9,-26.2,.13))
        taper(fang,'venom',(s*5.21,13.94,-24.16,.41),(s*5.23,7.49,-24.16,.19),
              (s*5.23,6.98,-24.16,.47))
        palp=head.joint('palp_'+n,s*7.65,15,-15)
        taper(palp,('plate','ivory','dark'),(s*7.65,15,-15,2.96),
              (s*10.55,15,-20,2.66),(s*9.45,12.67,-22.04,1.81),(s*8.83,10,-24,.24))
    head.translate(0,7.41,-1.51)
    # The spinneret sits between the two palps at launch.
    bevel(head,'dark',0,23.11,-25.31,2.93,2.33,.93,.23)
    bevel(head,'venom',0,23.11,-25.79,1.36,.79,.47,.22)
    # The eight pointed lancets sit on the eight facets of a vaulted dome.
    dome=body.joint('chapel',0,22,6)
    bands(dome,('dark','plate','garnet','plate','dark'),R(14,24,24,7.01,0,8),
          R(26,41.5,41.5,12.16,0,9),R(40,41.11,41.11,12.04,0,9),
          R(49,33,33,9.67,0,9),R(56,14,14,4.1,0,9),R(59,3.6,3.6,1,0,9))
    for i in range(8):
        a=pi*i/4
        x,z=sin(a)*19.69,9-cos(a)*19.69
        bevel(dome,'hole',x,34,z,14.83,23.26,2.95,ry=-i*45)
        bevel(dome,'plate',x*1.052,36,9+(z-9)*1.052,11.56,23.1,2.42,ry=-i*45,north='rose')
        for s,n in SIDES:
            def pos(rad,dx,y):
                rad+=2.71
                dx*=1.11
                return sin(a)*rad+cos(a)*dx,y,9-cos(a)*rad+sin(a)*dx
            taper(dome,('shell','ivory','lace'),(*pos(19,s*5.53,24),1.23),
                  (*pos(19.5,s*5.53,41),1.6),(*pos(19.92,s*3.76,44.4),1.09),(*pos(19.7,0,48.4),1.06))
            taper(dome,'lace',(*pos(19.55,s*5.48,40),1.51),(*pos(19.66,s*5.48,44),1.2),
                  (*pos(19.67,s*5.48,46.56),.19))
        taper(dome,'lace',(*pos(19.7,0,47),1.69),(*pos(19.46,0,50),1.26),(*pos(19.44,0,53),.33))
        dome.box('ivory',*pos(19.19,0,50.5),2.4,1.41,1.84,rz=13,ry=-i*45)
        cusp=a+pi/8
        def tip(u,v):
            u*=1.14
            return sin(cusp)*u,v,9-cos(cusp)*u
        taper(dome,'lace',(*tip(20,25),1.36),(*tip(19.8,40),1.7),(*tip(15.7,49),1.69),
              (*tip(7.13,56),1.15),(*tip(0,59),1))
        taper(dome,'strand',(*tip(20,40),1.35),(*tip(22,30),.89),(*tip(25,22),.3))
        taper(dome,'ivory',(*tip(15.61,47),1.4),(*tip(15.61,52),1.02),(*tip(15.61,57.3),.17))
        dome.box('ivory',*tip(15.61,51.75),2.05,1.43,1.97,rz=7)
        dome.beam('strand',tip(19.64,38),pos(19,1,32),.69)
    # Traction silk stays under strain over the heavy dome. A hanging web
    # is flatter on the shoulders and rises to one pale knot on top.
    for s,n in SIDES:
        apex=(s*.34,60,8)
        corner=(s*16.61,48.11,-.82)
        knee=(s*24.4,37.4,-4)
        edge=(s*36.4,27.61,2)
        taper(dome,'lace',(*apex,1.87),(*corner,2.46),(*knee,1.84),(*edge,.58))
        taper(dome,'lace',(*apex,1.3),(s*7.35,49,-9.21,1.67),
              (s*11.28,37,-11.48,1.44),(s*13.5,30.6,-11,.68))
        taper(dome,'lace',(s*3.57,57.49,3.49,1.57),(s*7.53,53.76,-4.71,2.43),
              (s*8.39,47.87,-9.71,2.74),(s*10.16,40.33,-12.51,2.63),
              (s*9.74,32.13,-12.73,.44))
        taper(dome,'strand',(s*4.91,55.41,1.17,1.11),(s*11.34,48.33,-5,1.31),
              (s*14.37,45.11,-7.77,2.01),(s*16.41,34.39,-8.03,.36))
        taper(dome,'strand',(*corner,2.32),(s*16.2,38,-8.8,1.16),(s*18,27.4,-10.6,.41))
        for j in range(3):
            first=(s*(7.41+1.44*j),50-j*5.17,-10.37)
            mid=(s*(12.8+1.85*j),45.36-j*5,-11.72)
            last=(s*(15+3*j),46.71-j*4.67,-8.34)
            taper(dome,'lace',(*first,1.47),(*mid,1.11),(*last,2.31))
            taper(dome,'strand',(*mid,1.47),(*offset(mid,y=-3.36-j),.25))
            taper(dome,'lace',(*first,1.97),(*offset(first,s*.63,-2.91,-.47),1.13),
                  (*offset(first,s*.73,-5.19,-.81),.24))
        for j in range(3):
            upper=(s*(24.6-j*2.3),38.2+j*2.8,-3.93+j*1.65)
            tip=(s*(29.1-j*1.66),29.87+j*.56,-1.13+j)
            taper(dome,'lace',(*upper,1.23),(*tip,1.17),(tip[0]+s*.43,tip[1]-5.82+j,tip[2],.16))
        taper(dome,'strand',(*edge,1.11),(s*26,28,-3,1.25),(s*21,29,-6,.96),(*knee,1.19))
        for j in range(6):
            x=24.5+j*2
            height=37.47-j*1.64
            taper(dome,'lace',(s*x,height,-3.94+j,2.55),(s*x,height-3,-3.74+j,1.61),
                  (s*(x+.29),height-4.73-4*(j%2),-3.7+j,.19))
    # The cathedral's windward veil is torn. Its edge hangs well clear
    # of the leg pivots and the loose strands continue below its ribs.
    for i in range(4):
        a=(2.24+i*3.96,58.14-i*3.17,4.96-i*2.13)
        b=(12.36+i*3.37,48.83-i*3.41,2.51-i*.91)
        c=(23.32+i*2.87,40.56-i*3.07,1.42-i*.39)
        d=(33.91+i*1.97,30.86-i*3.21,1.31-i*.57)
        taper(dome,'lace',(*a,2.31),(*b,2.14),(*c,1.78),(*d,1.21))
        for k,(u,v) in enumerate(zip((a,b,c),(b,c,d))):
            p=tuple(x*.43+y*.57 for x,y in zip(u,v))
            q=offset(p,x=2.46+.27*k,y=-4.12-1.51*k,z=-.39)
            taper(dome,'lace',(*p,1.48),(*q,1.13),(*offset(v,x=1.16,y=-3.64),1.17))
            taper(dome,'strand',(*q,1.39),(*offset(q,x=.35,y=-3.31-i*.71),.11))
    # Broad drapes are perforated by the spaces between the scallops.
    for j,stations in enumerate([
            [(1.11,58.31,6.3),(7.93,52.31,-6.31),(13.33,46.83,-9.41),(19.71,42.74,-9.17)],
            [(9.23,50.71,-4.71),(17.37,46.21,-8.39),(24.11,38.27,-7.81),(30.76,31.27,-7.69)],
            [(17.19,45.41,-7.31),(23.41,35.77,-9.91),(28.71,29.89,-9.29),(34.71,25.41,-7.36)]]):
        cross(dome,'lace',1,*[(x,y,z,2.28+.87*((j+i)%3),1.17,.27)
                               for i,(x,y,z) in enumerate(stations)])
        for i,(x,y,z) in enumerate(stations[1:]):
            w=1.51+(i+j)%3
            taper(dome,'lace',(x,y,z,w),(x-.14,y-3.16,z-.61,w*.79),
                  (x-.57,y-7.11-i,z-.74,.17))
            taper(dome,'strand',(x+.17,y-.29,z,1.16),(x+3.71,y-5.48,z-.21,.47),
                  (x+4.31,y-4.89,z-.27,.81))
    bevel(dome,'shell',0,58.91,9,4.69,4.13,4.67)
    taper(dome,'lace',(0,60,9,2.62),(0,62.3,9,1.71),(0,66.89,9,.17))
    dome.box('lace',0,62.38,9,4.82,1.16,1.08)
    for i in range(7):
        x=(i-3)*3.63
        drip=body.joint('brood'+str(i),x,18,5)
        length=1+(i*7+3)%5
        taper(drip,('plate','venom','venom'),(x,19,5,1.18),(x,13+length*.5,3,.69),
              (x,11.87-length,3,.13),(x,11.13-length,3,.53))
        if i!=3:
            # The second, shorter strand clears the chapel's belly.
            z=-11.56+(i%2)*3.39
            taper(drip,('plate','venom'),(x,20.16,z,1.46),(x,13.21,z,.91),(x,6.51+length,z,.33))
            bevel(drip,'venom',x,6.33+length,z,.87,1.07,.81,.31)
    # Front pair reaches forward under the mandibles. Rear pair carries
    # the bulk of the dome, with loose web spanning the outer arches.
    for s,n in SIDES:
        for i,(w,h,z,x,fz) in enumerate([(15.71,30.51,-24.31,12.81,-31.67),(22.61,33.39,-14.21,26.44,-21.33),
                                         (25.41,32.17,4.63,34.61,1.54),(21.19,31.57,18.31,34.71,24.37)]):
            tag=n+str(i)
            hip=(s*9.41,21.23,i*5-10)
            knee=(s*w,h,z)
            ankle=(s*x,11,fz)
            toe=(s*(x+1.4),.31,fz-1.23)
            leg=body.joint('leg_'+tag,*hip)
            taper(leg,'dark',(*hip,4.81),(*knee,6.11))
            taper(leg,'plate',(*offset(hip,y=1.1),3.68),(*offset(knee,y=1.29),4.18))
            bevel(leg,'shell',*knee,5.89,6.12,6.12,rz=s*16)
            cut(leg,'ivory',R(h-.01,6.31,6.39,1.59,s*w,z),R(h+4.21,3.26,3.42,1.26,s*(w-.57),z+.4))
            shin=leg.joint('shin_'+tag,*knee)
            taper(shin,'plate',(*knee,5.59),(*ankle,4.38))
            taper(shin,'garnet',(*offset(knee,z=-2.21),3.33,1.83),(*offset(ankle,z=-1.91),2.14,1.24))
            mid=tuple(a*.37+b*.63 for a,b in zip(knee,ankle))
            taper(shin,'ivory',(*offset(mid,y=2.61),4.47),(*offset(mid,y=-1.39),5.97))
            for j in (-1,0,1):
                p=offset(mid,x=j*1.43,y=1.12,z=-2.17)
                taper(shin,'ivory',(*p,1.51),(*offset(p,x=.31*j,y=-2.58,z=-.33),1.29),
                      (*offset(p,x=.14*j,y=-3.71-(j+i)%3,z=-.59),.18))
            for center in [knee,mid]:
                for q in (-1,1):
                    ridge=offset(center,x=q*1.3,z=-2.15,y=1.44)
                    taper(shin,'lace',(*ridge,1.68),(*offset(ridge,x=q*1.31,y=-4.81,z=-.34),.38))
            if i<3:
                hook=offset(knee,x=-s*1.82,z=-2.26)
                taper(shin,'strand',(*hook,1.42),(*offset(hook,x=-s*.91,y=-6.32),.74),
                      (*offset(hook,x=-s*1.06,y=-9.47),.14))
                taper(shin,'venom',(*offset(mid,x=-s*1.46,z=-1.79),.74),
                      (*offset(mid,x=-s*1.62,y=-5.81+i*.74,z=-1.61),.21))
            tip=shin.joint('tip_'+tag,*ankle)
            taper(tip,('shell','ivory','lace'),(*ankle,3.89),(*offset(toe,y=8),3.11),
                  (*offset(toe,y=5),1.89),(*toe,.16))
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
        c.sway(head,(3.41,6,3.17),.41,base=(-2.43,0,0))
        c.sway(dome,(-3.3,-2,1.84),.22)
        for s,n in SIDES:
            c.sway('fang_'+n,(2,s*7.41,6*s),s*.19)
            c.sway('palp_'+n,(13,19*s,4),s*.25)
        for j in range(7):c.sway('brood'+str(j),(8,-1,-6),.13*j)
        footwork(c,key)
    c=r.clip('bed',4.51,True)
    c.sway(body,(2,3,2),.35,(-61,0,0))
    c.sway(body,(0,.67,0),.1,(0,10.57,-4.21),move=True)
    c.sway(head,(3,6,2),.7,(29,0,0))
    c.sway(dome,(-1.3,2,2),.34,(47,0,0))
    for s,n in SIDES:
        c.sway('fang_'+n,(2,3*s,-2*s),s*.13,(16,s*11,-s*4))
        c.sway('palp_'+n,(7,6*s,1),s*.23,(7,s*12,1))
    footwork(c,'bed')
    buried(r.clip('m20',1.5))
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
        ('m19',1.93,29,-22,32,-5,21),
        ('m21',2.1,11,12,33,-9,-19),('cast',1.79,18,19,38,3,6),
        ('open',1.63,0,-29,23,7,-13),('die',2.3,25,17,39,11,3)]:
        c=r.clip(name,length)
        c.attack(body,(arch*.69,-twist*.71,2),(-arch*.51,twist*.79,-4),(2,4,0))
        c.attack(body,(0,2.4,3),(0,-fall*.33,-4.8),(0,0,-2),move=True)
        c.attack(dome,(-arch*.47,-8,3),(arch*.54,-12,4),at=.62)
        if name in ('m6','m16'):silk_origin(c,name=='m6')
        else:c.attack(head,(9,7,1),(-arch*.81,-4,5),(-3,-6,0))
        for s,n in SIDES:
            c.attack('fang_'+n,(-9,-27*s,31*s),(22,bite*s,-13*s))
            c.attack('palp_'+n,(0,-28*s,11*s),(-17,26*s,-19*s))
        footwork(c,name,reach)
    return r


def silk_strand():
    r=Rig('overhaul/silk_strand',{'braid':'714357 d4a490 fff8dc'},{})
    r.root.box('braid',0,8,0,1.08,16,1.08)
    r.clip('walk',1,True).sway('root',(0,3,0))
    return r
