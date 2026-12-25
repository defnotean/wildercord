"""Shipwreck on its knuckles, a lighthouse bell split down to its sea fire.
The slumped arch on its back and each of its cargo chains ride separate bones."""
from math import pi, cos, sin, tan
from rig_art import Rig, SIDES, ZERO, offset


def drowned_bell_warden():
    r=Rig('overhaul/drowned_bell_warden',{
        'tar':'0e090f 1b1217 251920 392420 51332b',
        'wreck':'24151a 3d2421 5b382d 82563d ba8450',
        'oak':'402223 673c2c 965a3a c58559 f3ba7c',
        'rot':'443028 584135 80705b ae9870 eace9a',
        'iron':'130f1a 251d26 402f2b 73513a bd8761',
        'tin':'382628 593b27 89613d b48852 e2be7f',
        'bell':'553421 8b562a b17a35 d99e54 ffca7b',
        'edge':'76411e b67933 e6ab51 ffda7c fff6c9',
        'verdigris':'15222a 264040 336459 568879 83b398',
        'coral':'471b21 81302b be4636 f57957 ffb782',
        'kelp':'131b1b 273124 414932 78783a bab36c',
        'sail':'441722 6e182a 94253b c54b48 f7a062',
        'bone':'775346 ab835c d4b07c f6dca6 fff2da',
        'fire':'098e92 11ecbe f7ffde',
        'drip':'0a5f62 07ada5 62fcd4'
    },{'drip':'glow','fire':'eyes'})
    def metal(x,y):
        p=abs(x-6)
        if y in (1,13):return 'edge',3
        if 3<=y<=12 and (p==0 or p==1 and y in (4,9) or p==2 and y==5):return 'edge',4 if y<7 else 2
        if (x*12+y*3+x*y)%31<6 or min(x,12-x)<2 and y>9:return 'verdigris',1+(x*y%3)
        return 'bell',min(4,1+(x//3)%3+int(y==2))
    def wood(x,y):
        if (x+y//6)%8 in (0,1):return 'tar',2
        if x in (3,11) and y in (2,24):return 'tin',3
        if (x*13+y//3)%9<2:return 'oak',1+(x+y//4)%3
        return 'wreck',(1 if y>17 else 2)+(x*y%7==0)
    r.texture('weathered',13,15,metal)
    r.texture('grain',15,27,wood)
    b=r.root.joint('wreck',0,25,6)
    b.box('tar',0,33,4,28,26,23,rx=-7)
    for i in range(7):
        x=(i-3)*4.6
        b.box('wreck',x,30+i%3,-7,4.7,21+3*(i%2),8,rz=(i-3)*-3,north='grain')
        b.box('iron',x,39,12,5.2,27,10,rz=(i-3)*-4)
    b.box('iron',0,43,2,47,12,21,rx=-8)
    b.box('oak',0,45,-9,47,5,6,rz=-6)
    # The bell is hollow, with an entire polygon removed from the front.
    # A broken piece survives just above the lip.
    head=b.joint('bell',0,56,-10)
    head.hoop('iron',0,56,-13,5.4,2.6,6,9,-10,188)
    head.box('tin',0,61.4,-12,3.66,3.5,9)
    head.box('bell',0,52,-15,14,7.1,13)
    for i in range(12):
        a=i*pi/6
        for j,(mat,y,radius,thick,height) in enumerate((
            ('edge',52.4,8.4,2.4,2),('tin',50.5,9.5,2.8,2.1),
            ('bell',44.1,10,2.5,11.86),('tin',37.3,11.52,3.5,3.33),
            ('edge',35.45,12.33,3,1.65))):
            if not i and j>=2:continue
            x,z=sin(a)*radius,-15.32-cos(a)*radius
            w=radius*tan(pi/12)*2.3
            head.box(mat,x,y,z,w,height,thick,rx=8 if j==2 else 0,ry=-i*30,
                     north='weathered' if j==2 else mat)
    head.box('bell',-.25,47.7,-25,6.48,5,2.78,rz=-11)
    head.box('tin',2.1,43.3,-25.68,2.11,6.5,2.8,rz=17)
    head.box('iron',0,42,-16.2,15.4,13.3,13.26)
    head.box('fire',-.41,39.63,-23.24,2.92,7.6,2.62,rz=-14)
    head.box('drip',.33,44.38,-24.69,1.1,4,1.79,rz=26)
    head.box('fire',-1.28,36.36,-23.67,3.72,2.2,3.14,rz=39)
    tongue=head.joint('tongue',0,44,-16.3)
    tongue.box('tin',0,35,-16,3.8,12,3.8)
    tongue.box('fire',0,30,-16,6.14,5.9,6.14,rz=45)
    for j in range(5):
        tongue.box('drip' if j%2==0 else 'fire',1.88*(j-2),32-j%3,-22-j%2,
                   .8,10+(j*5)%8,.77,rz=4)
    # Torn pennants below the bell leave daylight through the ribs.
    for i,x in enumerate([-12,-7,-3,2,7,12]):
        rag=b.joint('rag'+str(i),x,36,-11)
        h=[14,20,18,24,16,13][i]
        rag.box('sail' if i!=2 else 'tar',x,36-h/2,-12-i%3,4.3,h,1,rz=(i-2)*3)
        rag.box('tin',x-1,39-h,-13.28-i%3,.8,5,1)
        rag.box('sail',x+.73,36-h,-12-i%3,2.18,5+i%3,1)
    abbey=b.joint('railing',0,46,10)
    for i in range(11):
        x=(i-5)*4.8
        h=8+(5*i)%13
        abbey.box('wreck',x,45+h/2+x*.12,10,4.6,h,4.7,rz=-6,north='grain')
        if i%3==0:abbey.box('iron',x,45+h+x*.12,10,5.6,2.3,6)
    for y in [48,54]:abbey.box('oak',0,y,5.78,55,2.8,3.3,rz=7)
    abbey.path('iron',[(-24,44,6),(-25,62,6),(-21,68,6),(-15,73,6),(-9,67,6),(-8,62,6),(-8,47,6)],3,5)
    abbey.box('oak',-16,63.5,6,1.4,16,1.4)
    abbey.box('tin',-16,62,6,7,2,2,rz=45)
    abbey.box('tin',-16,62,6,7,2,2,rz=-45)
    def coral(j,x,y,z,m):
        j.path('coral',[(x,y,z),(x+2*m,y+4,z),(x+m,y+9,z)],1.26)
        j.path('coral',[(x+2*m,y+4,z),(x+5*m,y+6,z),(x+5*m,y+8.7,z)],1)
        j.path('coral',[(x+m,y+2,z),(x-3*m,y+5,z),(x-3*m,y+8,z)],1.1)
        j.beam('coral',(x-3*m,y+5,z),(x-5*m,y+6,z),.92)
    def shells(j,x,y,z,s):
        for i,h in enumerate([1.8,2.4,1.37]):
            a=x+s*(i-1)*3.11
            j.box('bone',a,y+i%2,z,2*h,1.7*h,1.3*h,rz=s*(i-1)*12)
            j.box('tar',a,y+.52+i%2,z-.68*h,.81*h,.75*h,.66)
    for s,n in SIDES:
        thigh=b.joint('thigh_'+n,10*s,27,7)
        thigh.beam('tar',(9*s,27,7),(14*s,14,10),12,15)
        thigh.box('wreck',12*s,18,4,11,12,9,rz=-s*10,north='grain')
        shin=thigh.joint('shin_'+n,14*s,15,8)
        shin.box('tar',14*s,9.8,9,10.7,16,11)
        shin.box('iron',14*s,9.2,9,12.7,2.4,13)
        shin.box('wreck',14*s,3.2,5,13.4,6.3,17)
        for j in [-1,0,1]:
            shin.box('oak',14*s+j*4.5,3.32,-3.3,4.27,6.18,7.8,rx=8,north='grain')
        upper=b.joint('shoulder_'+n,18*s,44,0)
        upper.beam('tar',(18*s,46,2),(26*s,26,-5),15,15)
        for i in range(6):
            a=i*pi/3
            x,z=24*s+6.72*cos(a),-2+6.72*sin(a)
            upper.box('wreck' if i%2 else 'oak',x,36,z,7.33,24-i%3,6.9,rx=14,rz=17*s,north='grain')
        upper.box('iron',23*s,43,-1,21,7,19.5,rz=11*s,rx=10)
        upper.box('tin',23*s,45.3,-1,21.6,2.82,20,rz=11*s,rx=10)
        upper.box('rot',22*s,47,-1.8,18.36,4.24,18.22,rz=13*s,rx=6)
        shells(upper,23*s,47,-10,s)
        if s<0:
            coral(upper,26*s,49,-2,s)
            coral(upper,20*s,49,-6,-s)
            upper.box('bone',19*s,45,-11,5.3,3.7,3.6,rz=-28)
            for j in range(6):
                upper.box('bone',s*(13+j*3.22),44,-11.9,2.91,6+j%4*3,1.5,rz=j*2-9)
        else:
            upper.box('kelp',25,47,2,12,4,18)
            for j in range(4):
                upper.box('kelp',20+j*3.6,42,-11.43,2.8,6+j*3.11,1.22,rz=8-j*4)
        cuff=upper.joint('cuff_'+n,26*s,27,-5)
        cuff.beam('tar',(26*s,28,-4),(26*s,9,-14),17,17)
        for j in range(-2,3):
            cuff.box(('rot','wreck','oak')[j%3],26*s+j*3.53,19,-16.64-j%2,
                     3.68,19.4+abs(j)*1.42,6.3,rx=28,rz=-j*4,north='grain')
        cuff.box('iron',26*s,24,-7.75,19.73,5.2,21.4,rx=22)
        if s<0:
            for k,y in enumerate([15,24]):
                for i in range(16):
                    a=i*pi/8
                    x,z=-26+10.65*sin(a),-11.4-cos(a)*11.2+3.41*k
                    # Alternate broad and edge-on chain links around the broken beam.
                    cuff.box('bell' if i%2 else 'edge',x,y-4.2*cos(a)+1.5*sin(a),z,5.42,
                             2.42 if i%2 else 4.4,2.37 if i%2 else 1.8,ry=-22.5*i,rz=10)
                    if i%2==0 and cos(a)>.25:
                        cuff.box('iron',x+.99*sin(a),y-4.2*cos(a)+1.5*sin(a),z-1.1*cos(a),
                                 2.93,1.88,.57,ry=-22.5*i,rz=10)
        else:
            cuff.box('verdigris',26,19.2,-10,20.2,4.3,21.42,rx=23,rz=13)
            shells(cuff,27,20,-21.5,1)
            coral(cuff,34,23,-14,1)
            for j in range(5):
                cuff.box('kelp',31+j*1.36,16,-18+j*3.3,2.7,14+(j*7)%9,2,rz=7)
        fist=cuff.joint('knuckles_'+n,26*s,11.6,-15)
        fist.box('wreck',26*s,7.7,-16.23,19.14,11,17.6,rx=5)
        for j in range(4):
            x=26*s+(j-1.5)*5.25
            z=-23.28+abs(j-1.5)*1.81
            fist.box('oak',x,6.56,z,5.11,12.34,9,rx=5,rz=(j-1.5)*-4,north='grain')
            fist.box('rot',x,9.16,z-3.97,4.7,4.2,2.7,rx=14,rz=(j-1.5)*-4)
            fist.box('iron',x,2,z-2.3,5.13,3.41,5,rx=4)
        fist.beam('wreck',(19*s,11.8,-17),(15*s,4.3,-22.3),5.4)
        shells(cuff,22*s,26,-17.2,s)
    for label,duration,walk in [('idle',4.35,False),('walk',1.91,True)]:
        c=r.clip(label,duration,True)
        c.sway(b,(1.5 if walk else .32,.97,.49),.4,(0,1.1,0),move=True)
        c.sway(b,(2.5,6 if walk else 1.94,2),.82)
        c.sway(head,(5,6,4),.23,(18,0,13))
        c.sway(tongue,(10,1,11),.41)
        c.sway(abbey,(4,2,3),.31)
        for i in range(6):c.sway('rag'+str(i),(6,-4,9),i*.09)
        for s,n in SIDES:
            phase=s*.25
            c.sway('thigh_'+n,(23 if walk else 2,0,0),phase)
            c.sway('shin_'+n,(12 if walk else 1,0,2*s),phase+.21)
            c.sway('shoulder_'+n,(-18 if walk else -2,5,2*s),phase)
            c.sway('cuff_'+n,(10 if walk else 2,2,0),phase+.06)
            c.sway('knuckles_'+n,(7 if walk else 3,-2,s*4),phase+.26)
    bed=r.clip('bed',5.2,True)
    bed.sway(b,(1,0,.6),.1,(-12,3,-6))
    bed.sway(b,(0,.6,0),.31,(0,-11,1),move=True)
    bed.sway(head,(1,0,2),.6,(-11,0,25))
    bed.sway(tongue,(1,0,4),.2)
    for s,n in SIDES:
        bed.sway('shoulder_'+n,(2,0,0),.1,(16,s*24,s*15))
        bed.sway('cuff_'+n,(1,1,0),.5,(27,0,0))
    # Time, body twist, bell swing, chained forearm, free forearm, vertical blow.
    for name,t,twist,clang,p,q,weight in [
        ('m1',2.1,-4,42,16,22,-4),('m2',1.57,15,21,13,7,-1),
        ('m3',1.9,7,36,-6,-7,4),('m4',1.54,43,19,71,8,2),
        ('m5',1.76,-22,41,17,91,5),('m6',1.92,7,32,68,77,7),
        ('m7',1.28,3,53,39,29,1),('m8',1.32,-13,-12,-24,45,-4),
        ('m9',1.34,12,4,11,27,-2),('m10',1.72,2,-8,44,44,2),
        ('m11',2.16,-4,69,27,19,-5),('m12',1.81,-29,32,86,-12,-1),
        ('m13',1.36,24,-19,43,37,3),('m14',1.92,9,81,31,9,-3),
        ('m15',1.85,-24,48,24,32,4),('m16',1.4,-15,28,36,8,6),
        ('m17',1.64,22,-12,-12,1,-5),('m18',2.44,15,91,72,52,-3),
        ('open',1.5,-14,1,-7,-9,4),('cast',1.7,7,54,26,13,-3),
        ('die',2.38,27,-21,16,18,14)]:
        c=r.clip(name,t)
        shell=name in ('m10','m13')
        c.attack(b,(weight*1.4,-twist,4),(-weight*1.3,twist,-4),(-4,-6,-2))
        c.attack(b,(0,2.7,2),(0,-weight,-3),(0,0,-1),move=True)
        c.attack(head,(-7,13,-9),(clang,-19,23),(18,3,9),rest=(18,0,13))
        c.attack(tongue,(-28,10,13),(42,0,-27),(-17,0,14),at=.62)
        c.attack(abbey,(13,4,6),(-9,1,-8),(4,2,3),at=.61)
        for s,n in SIDES:
            lift=p if s<0 else q
            c.attack('shoulder_'+n,(lift,-12*s,13*s),
                     (44 if shell else max(0,weight*2),s*(32 if shell else 5),3*s),(9,0,7*s))
            c.attack('cuff_'+n,(27,3*s,9*s),(17 if shell else -9,s*36,-14*s),(2,7*s,6*s),at=.57)
            c.attack('knuckles_'+n,(-19,0,6*s),(36,5,-11*s),at=.58)
            c.attack('thigh_'+n,(-4,6*s,6*s),(weight*1.2,0,-3*s))
        for i in range(6):c.attack('rag'+str(i),(13,6,-14),(-18,2,17),at=.58+.01*i)
    return r
