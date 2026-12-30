"""The Walking Orchard. A garden rides inside the chain of flared
scutes. The animals' three live planting schemes sit on the crown,
so the shell's border is free for tiny fly agarics and hanging moss.
"""
from math import sin, cos, radians, degrees, pi, hypot
from carving import bands, bevel, ring as R, strip
from encounter_sculpture import keel, taper
from wild_sculpture import side, eye
from rig_art import Rig

MEADOW={
    'ink':'16111a 21161a 31232a',
    'moss':'212c10 394d17 536e12',
    'gold':'a96d28 e8ae3f ffe578',
    'glint':'f7ffcf fffff1 ffffff',
    'liver':'3b3225 695331 8e7441',
    'edge':'806021 a77729 d9a637 fabf3f ffe968',
    'plate':'201522 2e2330 44303a 593830 815641',
    'ring':'33252b 52352e 725041 8e5f40 ae7346',
    'horn':'352a29 67452a 866034',
    'flax':'c4923b eeb857 ffe992',
    'cream':'cea15c f7d891 ffe4a7',
    'sun':'f8b529 ffd139 ffff9c',
    'bay':'878238 beae47 e3ce5b',
    'neck':'49442a 6a622b 8b7f2e a79832 ddbb47',
    'lime':'846625 ab8b31 cea93e e9cb56 fff38c',
    'chin':'a6792f d5a442 f8d97a ffe390 fff0b1',
    'paw':'5e5633 817324 9b9132 c3a636 dcb640',
    'dusk':'243015 324617 525b18',
    'herb':'364415 5f8216 95b725',
    'leaf':'6d8c15 a7c516 dbdb35',
    'seed':'a0cf31 f5f441 fffda7',
    'cap':'af1322 de201b fb3827',
    'indigo':'282568 422799 5c41ba',
    'iris':'293bbe 4a69ef 7384fd 809eff 97baff',
    'sky':'4375df 559bfd 65b2fb 95ceff cbe7ff',
    'ice_blue':'aac9ff d3eaff eaffff',
    'lilac':'bfb6ff d4dcff ead9ff',
    'lip':'960c71 b5258c e64b9f',
    'rose':'f038ae ff7dbe ffafd5',
    'berry':'a00813 dc0c20 f34825',
}


def neck(root):
    n=root.joint('neck',0,8.89,-10.62)
    bands(n,('neck','neck','lime','bay'),
          R(6.74,5.41,5.07,1.57,0,-10.64),
          R(8.83,5.97,6.93,1.87,0,-11.13),
          R(10.21,5.69,6.04,1.77,0,-12.76),
          R(12.91,4.66,5.17,1.36,0,-14.84),
          R(14.73,4.41,4.57,1.39,0,-15.41))
    for i in range(4):
        bands(n,('liver','chin'),
              R(8.14+i*1.13,3.43,.97,.24,0,-14.01-i*.88),
              R(8.44+i*1.13,3.59,1.11,.26,0,-14.34-i*.88),
              R(9.38+i*1.13,3.51,1.37,.44,0,-14.96-i*.81))
    h=n.joint('head',0,13.34,-15.28)
    keel(h,('neck','lime','lime','flax'),
         (-13.47,0,14.03,3.13,3.09,.29),(-15.36,0,14.54,5.59,4.94,.34),
         (-17.57,0,14.79,5.79,5.07,.34),(-19.21,0,14.79,4.81,4.31,.31),
         (-20.77,0,14.82,2.93,2.63,.31))
    jaw=h.joint('jaw',0,13.11,-16.34)
    keel(jaw,'chin',(-15.14,0,13.01,4.77,2.71,.32),(-17.94,0,13.02,5.03,2.09,.29),
         (-19.91,0,13.68,3.81,1.59,.31),(-20.73,0,13.87,2.79,.97,.34))
    for s in (-1,1):
        eye(h,s,2.78,15.28,-18.07,1.77,2.03,25,'sun',ring='neck',base='liver')
        taper(h,'bay',(s*2.39,15.86,-19.03,.51),(s*2.64,16.28,-18.11,.67),
              (s*2.52,16.51,-16.94,.29))
        taper(h,'horn',(s*2.61,13.74,-17.4,.13),(s*2.49,13.53,-18.61,.19),
              (s*1.77,14.08,-20.31,.18),(s*.93,14.11,-20.78,.13))
        bevel(h,'ink',s*.94,15.46,-20.73,.51,.38,.16,.21,ry=21*s)
        for x,y,z,w in [(2.69,14.76,-16.11,.81),(2.57,15.61,-16.6,.54),
                         (2.47,14.61,-15.1,.68),(2.57,16.37,-17.43,.57)]:
            bevel(h,'neck',s*x,y,z,.61,w,w*.91,.27,rz=-14*s)
        for k in range(5):
            bevel(n,'moss' if k%2 else 'bay',s*(2.71-.12*k),9.17+k*.93,
                  -12.84-.63*k,.64,.87,.76,.27,rx=-17)
            bevel(n,'liver',s*(2.88-.11*k),9.36+k*.84,-11.91-.63*k,.73,.79,.87,.31,rx=-16)
            bevel(n,'lime',s*(2.59-.13*k),9.49+k*.91,-13.56-.69*k,.77,.84,.92,.29,rx=-23)
        taper(h,'neck',(2.59*s,15.34,-16.24,.59),(2.72*s,15.16,-15.71,.49),
              (2.11*s,14.91,-14.36,.07))
    bevel(h,'liver',0,14.14,-20.76,2.13,.14,.16,.17)


def feet(root,s,rear):
    z=7.46 if rear else -7.47
    x=s*7.07
    a=root.joint(('rear_' if rear else 'fore_')+side(s),x,7.13,z)
    bands(a,('neck','paw','paw','neck'),
          R(.04,4.71,4.94,1.31,x*1.16,z-.41),R(1.08,5.16,5.43,1.47,x*1.14,z-.29),
          R(3.78,5.61,5.87,1.58,x*1.1,z+.09),
          R(6.47,5.38,5.37,1.54,x*1.03,z+.04),
          R(8.63,4.41,4.66,1.36,x*.99,z+.29))
    for k in range(4):
        u=x*1.15+s*(k-1.5)*.99
        v=z-2.87+.31*abs(k-1.5)
        bands(a,'horn',R(.03,.96,1.64,.31,u,v),
              R(.74,1.06,1.47,.36,u,v+.24),R(1.54,.67,1.07,.28,u,v+.49))
    # Three staggered ranks of big, pale armoured scales.
    for row in range(3):
        y=1.91+2.04*row
        d=1.94-.14*row
        for k in range(4):
            ang=radians(30*k+6+14*(row%2))
            u=x*(1.14-.049*row)+s*2.54*sin(ang)
            v=z-2.64*cos(ang)
            # A dark rim separates the scutes even when walking.
            # Offset the center of each plaque out along its own normal.
            h=y+.24*(k%2)
            bevel(a,'neck',u,h,v,1.66,d+.12,1.19,.37,ry=-s*degrees(ang),rz=-s*14)
            bevel(a,'lime' if (row+k)%3 else 'flax',
                  u+.21*s*sin(ang),h+.053,v-.21*cos(ang),1.42,d-.24,1.21,
                  .36,ry=-s*degrees(ang),rz=-s*14)


def scutes(shell):
    bands(shell,('horn','liver','plate','plate','ring'),
          R(5.34,14.19,17.06,4.67),R(6.84,17.87,20.46,5.47),
          R(9.26,20.1,23.71,5.97),R(11.04,19.39,22.37,5.47),
          R(15.21,13.66,16.63,4.16),R(17.04,9.64,10.53,2.91))
    for i in range(16):
        ang=i*pi/8
        r=1/hypot(sin(ang)/10.31,cos(ang)/11.93)
        w=.393*r
        bands(shell,('edge','gold','ring','plate'),
              R(8.54,w*.84,2.59,.79,0,-r+.43),
              R(8.84,w,2.68,.79,0,-r+.14),
              R(9.39,w*1.03,2.53,.86,0,-r+.03),
              R(10.67,w*1.04,2.16,.71,0,-r+.04),
              R(11.81,w*.89,2.19,.74,0,-r+.78),
              ry=-degrees(ang),pivot=(0,0,0))
        bands(shell,('horn','plate','ring'),
              R(10.83,w*.94,2.26,.71,0,-r+1.36),
              R(11.54,w*.99,2.67,.83,0,-r+1.31),
              R(14.69,w*.69,2.17,.67,0,-r+3.44),
              R(15.64,w*.43,2.11,.67,0,-r+4.51),
              ry=-degrees(ang),pivot=(0,0,0))
    # A second rim under the scutes follows the actual narrowing
    # plastron. Its corner scales end before the legs fold inside.
    for s in (-1,1):
        for k in range(5):
            z=-7.91+k*3.96
            u=(8.28-.029*z*z)*s
            bevel(shell,'liver',u,7.33,z,1.57,1.66,4.13,.31,rz=-27*s,ry=-s*z*2.71)
            bevel(shell,'flax',u+s*.29,7.86,z,1.69,.41,4.03,.29,rz=-17*s,ry=-s*z*2.71)


def cap(g,x,y,z,r):
    # Tiny toadstools along the rim. The main red or brown mushroom
    # in a living garden is still a vanilla block model on top.
    bands(g,('cream','flax'),
          R(y,.59*r,.58*r,.16*r,x,z),
          R(y+r*.61,.42*r,.5*r,.14*r,x,z),
          R(y+r*1.62,.47*r,.49*r,.13*r,x+.09*r,z))
    bands(g,('cream','berry','cap'),
          R(y+1.42*r,1.81*r,1.79*r,.51*r,x,z),
          R(y+1.59*r,2.19*r,2.17*r,.62*r,x,z),
          R(y+2.01*r,1.31*r,1.3*r,.41*r,x,z),
          R(y+2.19*r,.61*r,.64*r,.16*r,x,z))
    for k in range(5):
        a=k*2*pi/5
        bevel(g,'glint',x+.84*r*sin(a),y+1.86*r,z+.82*r*cos(a),.33*r,.26*r,.36*r,.23)


def marsh_blooms(moss):
    # Two sprays open away from one another. Seen in profile the bloom
    # behind the taller one presents its back. Each stem bends at its root.
    for i,(x,z,u,v,y,r,a) in enumerate((
            (-2.2,-2.5,-2.07,-2.74,23.22,1.48,-1.08),
            (-.8,3.2,1.08,4.19,22.66,1.38,1.27))):
        stalk=moss.joint('orchid_'+str(i),x,16.94,z)
        taper(stalk,('herb','leaf','moss'),
              (x,16.81,z,.49),(x+.29,19.23,z,.46),
              (u,21.22,v+.71,.34),(u,y,v,.28))
        for j in range(4):
            yaw=a+.25+j*1.58
            dx,dz=sin(yaw),-cos(yaw)
            k=2.81+.49*(j%3)
            taper(stalk,('herb','leaf','moss'),
                  (x,16.91,z,.32),(x+dx,18.39,z+dz,1.01,.42),
                  (x+k*.74*dx,19.32+.39*(j%2),z+k*.74*dz,1.27,.29),
                  (x+k*dx,19.07,z+k*dz,.08,.13))

        def site(p,h,d,w,t):
            return (u+r*(p*cos(a)+d*sin(a)),y+r*h,v+r*(p*sin(a)-d*cos(a)),r*w,r*t)

        # Overlapping sepals, round lateral petals, a raised yellow
        # column and a curled magenta lip. Both sides carry pigment.
        for j,angle in enumerate((.041,2.44,-2.44,1.37,-1.37)):
            dx,dy=sin(angle),cos(angle)
            front=.29 if j>=3 else -.13
            k=1.11 if j>=3 else 1 if j==0 else .89
            taper(stalk,('indigo','iris','sky','ice_blue'),
                  site(0,0,0,.55,.42),
                  site(dx*.87,dy*.87,front,1.42,.92),
                  site(dx*1.68*k,dy*1.68*k,front+.26,1.9,1.13),
                  site(dx*2.26*k,dy*2.26*k,front+.23,1.37,.89),
                  site(dx*2.49*k,dy*2.49*k,front+.17,.48,.52))
            taper(stalk,'lilac',
                  site(dx*.33,dy*.33,front+.64,.27,.22),
                  site(dx*1.68*k,dy*1.68*k,front+.79,.101,.12))
        for s in (-1,1):
            taper(stalk,('lip','rose','lip'),
                  site(0,.12,.47,.54,.46),site(.41*s,-.29,1.06,.65,.62),
                  site(.59*s,-.91,1.24,.83,.78),site(.37*s,-1.07,1.37,.59,.57))
        bevel(stalk,'sun',*site(0,.12,.97,1.01,.86),1.16*r)
        bevel(stalk,'glint',*site(.12,.28,1.49,.36,.38),.22*r)


def garden(shell):
    moss=shell.joint('moss',0,14,0)
    for i in range(12):
        ang=i*pi/6+.17
        x,z=6.59*sin(ang),-7.86*cos(ang)
        taper(moss,('herb','moss'),(x*.67,16.76,z*.67,2.39,2.44),
              (x,15.53,z,3.77,3.64),(x*1.21,13.58,z*1.16,2.39,2.17))
        for k in range(3):
            a=ang+.17*k-.16
            u,v=sin(a),-cos(a)
            y=16.41+.36*((i+k)%3)
            taper(moss,'leaf' if (k+i)%3 else 'herb',
                  (x*.81,y,z*.81,1.49),
                  (u*6.74,y+.26,v*7.63,1.06),
                  (u*8.49,y-.49*k,v*9.23,.09))
        bevel(moss,'seed',x,16.62,z,.31,.39,.34)
    marsh_blooms(moss)
    fine=moss.joint('fine_hangers',0,13.71,0)
    for s in (-1,1):
        for i in range(5):
            z=-6.21+3.21*i
            x=s*(10.97-.041*z*z)
            h=5.01+1.41*(i%3)
            taper(fine,('dusk','herb','herb'),
                  (x*.79,14.31,z,1.37),(x,11.73,z+.36,1.76),
                  (x*1.07,9.61,z-.19,.43),(x*1.03,h,z+.39,.17))
            for k in range(5):
                y=11.74-k*(11.74-h)*.18
                w=1 if k%2==0 else -1
                taper(fine,'leaf' if k%3 else 'moss',
                      (x*1.04,y,z+.11,.69),(x*1.09,y-.79,z+.91*w,.076))
            if i%2:
                bevel(fine,'seed',x*1.087,8.63,z-.19,.37,.34,.33)
        for x,y,z,w in [(6.51,16.17,.77,2.07),(6.79,16.41,-2.82,1.43),
                         (9.81,11.31,4.33,1.23),(10.03,11.32,1.11,1.04),
                         (8.31,12.91,-5.36,1.03)]:
            cap(moss,s*x,y,z,w)


def mossback_tortoise():
    r=Rig('field/mossback_tortoise',MEADOW,dict.fromkeys(('seed','sun'),'glow'))
    shell=r.root.joint('shell',0,11,0)
    scutes(shell)
    garden(shell)
    neck(r.root)
    for s in (-1,1):
        feet(r.root,s,False)
        feet(r.root,s,True)
    tail=r.root.joint('tail',0,7.74,10.16)
    taper(tail,('neck','lime'),(0,7.74,10.16,2.37),(0,7.68,12.01,1.91),
          (0,7.09,14.31,.11))
    idle=r.clip('idle',4.52,True)
    idle.sway('shell',(0,.124,0),move=True)
    idle.sway('neck',(4.16,3.3,1.81),.3)
    idle.sway('tail',(0,5.51,0))
    return r
