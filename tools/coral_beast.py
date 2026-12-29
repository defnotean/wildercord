"""Painted jungle scales and the flowering cobra at the front of a 41-joint spine."""
from math import sin, cos, pi, hypot, atan2, degrees
from PIL import Image
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig, ZERO, SIDES, offset, tone

MOSS={
    'jade':'0e261b 1e3b20 365325 59782c a5ba46',
    'pine':'0f1b1b 16251b 253522 394528 607a30',
    'leaf':'202b17 465924 69832b 98a53d cdd053',
    'pith':'604b1d 906925 b68c29 e5b342 ffd876',
    'ochre':'603114 93541e cd8834 f6b559 ffde85',
    'bark':'230f18 432221 6f3621 984821 d17a3c',
    'ink':'0e0712 210e15 34131b',
    'coral':'581225 a62135 d83d3b fc6f52 ff9680',
    'throat':'300918 5c1229 89162a 9e2536 f74239',
    'rose':'a51e28 e63f42 f95e47 ff9267 ffd379',
    'tooth':'70442b b9844e dfac73 f9d9a0 fff9cf',
    'flame':'d73b03 ff9411 ffff81',
    'spore':'9c5719 ffc13d fff98b',
}


def bark_leaf(x,y):
    d=abs(x-7)
    vein=(y-d//2+1)%5
    if d==0 and y<14:return 'leaf',3 if y<8 else 2
    if (x+3*y)%47==0 and y<3:return 'leaf',3
    if y>=17-d:return 'pine',2
    if y>=16-d:return 'leaf',2
    if x==0 or x==14:return 'jade',1
    if vein==0:return 'jade',1
    if vein==1 and y<9:return 'jade',3
    return ('jade' if x<7 else 'pine'),2+(y<7)


def forest_scales(g):
    # Four repeating bands with a continuous yellow ventral stripe.
    # Side to back to side to belly, in joint order.
    palette={k:tone(v) for k,v in MOSS.items()}
    skin=Image.new('RGB',(128,64))
    for y in range(64):
        for x in range(128):
            u=(x-32+64)%128-64
            a=abs(u)
            if a>48:
                d=(y-a//4)%8
                mat,shade='ochre',[0,2,4,3,3,2,2,1][d]
                if a>56:shade=min(4,shade+1)
            elif a>45:
                mat,shade='pith',(3 if a>42 else 1)
            else:
                v=(y-a//4+32)%64
                row=v//8
                p=abs(((u+8*(row%2)+8)%16)-8)
                w=(v%8+p//2)
                mat=['jade','leaf','jade','pine'][(u//8+row)%4]
                shade=2+int(p<=1)-int(w>=7)
                if w==7:mat,shade='pine',0
                if w==6:mat,shade='pith',1+int(row%3==0)
                if w==3 and p<5:shade=3
                if w==2 and p<3:shade=4
            skin.putpixel((x,y),palette[mat][shade])
    g.save(skin,g.ASSETS/'textures/entity/overhaul/forest_scales.png')


def flower(j,x,y,z,w,bright,tilt=0):
    # The hood's flowers look forward. Spine flowers open across the
    # leaves to keep their petals clear of the next whorl on a bend.
    sn,cs=sin(tilt),cos(tilt)
    def point(a,b,c):
        return x+a*w,y+(b*cs-c*sn)*w,z+(b*sn+c*cs)*w
    for i in range(5):
        t=i*2*pi/5+.47
        u,v=sin(t),cos(t)
        def radial(d,a,h):return point(u*d+v*a,v*d-u*a,-h)
        taper(j,('coral','coral','rose'),(*radial(0,0,0),1.61*w,1.66*w),
              (*radial(3.34,0,1.94),4.9*w,1.67*w),
              (*radial(5.97,.34,2.28),4.18*w,1.23*w),
              (*radial(7.41,1.52,.31),.56*w,.61*w))
        taper(j,'coral',(*radial(.48,0,1.32),1.28*w),
              (*radial(5.51,.38,2.91),.37*w))
    bevel(j,'ochre',*point(0,0,-2),3.21*w,3.22*w,2.76*w)
    taper(j,'pith',(*point(0,0,-2),.76*w),(*point(-1.63,3.52,-5.75),.49*w))
    for a,b in [(-.71,2.73),(-2.46,3.07),(-1.79,4.28)]:
        bevel(j,bright,*point(a,b,-5.52),.94*w,1.01*w,.91*w)


def rootcoil_serpent():
    r=Rig('overhaul/rootcoil_serpent',MOSS,{'flame':'eyes','spore':'glow'})
    r.texture('blade',15,17,bark_leaf)
    h=r.root.joint('skull',0,0,0)
    keel(h,('pine','jade','jade','leaf','leaf'),
         (8,0,1.71,13.83,9.47,.28),(0,0,1.2,20.24,14.51,.31),
         (-9,0,1.23,22,11,.27),(-13,0,1.56,17.38,8.03,.28),
         (-18,0,1.48,13.38,6.33,.23),(-21.01,0,.89,11.33,4.49,.23))
    keel(h,'throat',(-7,0,-2.41,14.61,3.33,.24),(-15,0,-1.88,13.63,2.01,.2),
         (-20,0,-1.48,11.7,1.24,.27))
    cut(h,'ink',R(-10,10.97,5.24,1.16,0,-8.04),R(-2.78,12.54,7.17,1.38,0,-9.56))
    crown=h.joint('crown',0,7.66,-3.18)
    keel(crown,('pine','jade','leaf'),(7.77,0,5.62,10.46,5.26,.27),
         (-2,0,6.46,17.33,7.19,.27),(-9,0,6.37,13.67,5.14,.21),
         (-16.48,0,4.13,6.34,2.13,.26))
    taper(crown,'jade',(0,8.92,-6.67,4.82,2.01),(0,8.62,-10.56,3.32,1.74),
          (0,4.41,-16.32,.42))
    lower=h.joint('lower',0,-3.41,-7.34)
    keel(lower,('jade','leaf'),(-6,0,-5.37,15,5.46,.3),
         (-15,0,-5.84,13.89,5.18,.22),(-21,0,-5.31,10.63,3.7,.31))
    keel(lower,'ochre',(-7,0,-7.31,9.83,2.71,.22),(-17,0,-7.53,11.61,2.21,.18),
         (-20.96,0,-6.49,9.87,1.87,.21))
    keel(lower,('ink','throat'),(-6,0,-4.42,11.91,2.67,.24),(-14,0,-3.49,11.67,1.93,.27),
         (-20.54,0,-3.82,10.03,1.26,.27))
    tongue=lower.joint('tongue',0,-3.16,-13)
    taper(tongue,'coral',(0,-3.56,-10.26,2.61,.96),(0,-3.01,-16.27,2.28,.91),
          (0,-2.94,-21.3,1.08,.62))
    for s,n in SIDES:
        bevel(h,'ink',s*3.1,1.91,-21.04,1.31,.62,1.21,rz=-s*21)
        for i in range(3):
            bevel(h,'leaf',s*(1.53+1.76*i),.03,-20.79+.19*i,1.76,1.92,.91,rz=-s*8)
        bevel(h,'pine',s*8.87,2.18,-10.43,6.72,7.34,7.41,ry=-s*22)
        taper(h,'leaf',(s*4.98,-.14,-17.41,2.17),(s*9.14,.81,-14.47,2.88),
              (s*12.87,1.92,-10.46,.92))
        for i in range(2):
            bevel(h,'jade',s*(1.54+1.64*i),3.61+i*.16,-18.12,2.63,1.35,3.41,ry=-s*12,rz=5*s)
        # The amber lens tucks behind the top scale, the iris remains
        # upright while the brows pull back for a strike.
        for ink,dia,dep,z in [('ink',5.66,2.66,-14.06),('coral',4.87,2.25,-15.09),
                              ('flame',3.86,1.64,-16.08)]:
            bevel(h,ink,s*(8.68+.39*(z+14)),3.62,z,dia,dep,dia*.83,.29,rx=-90,ry=-s*27,rz=14*s)
        bevel(h,'ink',s*7.71,3.63,-16.88,.62,3.31,.74,ry=-s*24,rz=3*s)
        bevel(h,'spore',s*7.11,4.25,-17.22,.81,.76,.74)
        brow=h.joint('brow_'+n,s*6,6,-13.16)
        taper(brow,'jade',(s*4.11,4.21,-16.09,1.97,2.09),(s*9.36,6.59,-14.29,3.84,3.97),
              (s*13.47,9.43,-10.82,3.09,2.61),(s*16.07,11.39,-8.38,.26))
        taper(brow,'leaf',(s*4.42,5.13,-17.1,1.73),(s*10.74,7.12,-15.28,2.53,1.39),
              (s*13.03,9.57,-12.76,.21))
        # The two torn bracts under the antler emerge above the hood.
        taper(brow,'jade',(s*8.71,5.44,-11,3.97,3.94),(s*12.88,10.27,-7.21,4.68,3.91),
              (s*13.82,17.17,-5.09,.27,.69),north='blade')
        taper(brow,'leaf',(s*9.17,7.42,-12.92,1.91,1.69),
              (s*12.09,11.27,-9.63,2.1,1.85),(s*13.68,16.83,-5.43,.27))
        fang=h.joint('fang_'+n,s*5.52,-.98,-17.6)
        taper(fang,'tooth',(s*5.34,-.8,-18.26,3.21,3.72),(s*5.51,-4.71,-18.67,2.86),
              (s*5.39,-8.53,-17.86,1.73),(s*4.51,-11.63,-15.51,.14))
        taper(fang,'tooth',(s*7.17,-1.28,-13.07,1.8),(s*6.88,-6.42,-12.31,.19))
        for j in range(3):
            x=s*(3.19+j*.91)
            z=-19.41+j*3.73
            taper(lower,'tooth',(x,-4.89,z,2.09 if j==0 else 1.41),
                  (x,-2.14,z-.37,1.34 if j==0 else .77),(x*.96,1.67-j*1.39,z+1.26,.17))
        taper(tongue,'coral',(s*.41,-3.25,-21.1,.76),(s*2.01,-4.78,-25.83,.13))
        cheek=h.joint('cheek_'+n,s*10,2,-6)
        for j in range(3):
            taper(cheek,'jade',(s*7.83,1.17,-11+j*2.21,4.42,2.87),
                  (s*(11.33+j*1.71),-1.77,-8+j*2.51,5.96,2.47),
                  (s*(14.43+j*1.72),-6.11-j*2.56,-5+j*2.38,.31,.57),north='blade')

        hood=h.joint('hood_'+n,s*8.5,4.93,.2)
        vein=hood.joint('rib_'+n,s*14.37,7.17,.8)
        # The main leaf flares beside the temple, follows a gold vein
        # and turns down. Lobes overlap from the bottom row upward.
        cut(hood,'pine',R(-13.1,14.03,4.62,1.84,s*14,1.1),R(2,24.33,5.13,1.59,s*17,1.41))
        taper(vein,'jade',(s*6.01,8.74,1.54,6.74,3.31),(s*14.46,12.61,-.51,8.76,3.43),
              (s*22.61,11.61,-.74,4.71,2.91),(s*26.64,9.08,-1.18,.27),north='blade')
        taper(vein,'leaf',(s*8.16,11.07,-1.23,2.63),(s*14.11,12.27,-3.91,3.17),
              (s*18.43,9.13,-5.73,.16))
        for k in range(5):
            shade=vein if k<3 else hood
            height=12.33-k*5.72
            span=(29.44,33.41,34.67,30.62,24.87)[k]
            z=-2.72+k*.37
            taper(shade,'pine',(s*7,height-1,z+2.32,7.47,4.24),
                  (s*span*.7,height,z+2.87,10.28,4.43),
                  (s*span,height-5.21,z+2.33,.71,1.11))
            taper(shade,'pith',(s*9.14,height-4.13,z-2.31,1.33),
                  (s*span*.71,height-.13,z-2.03,1.11),(s*(span-1.37),height-4.87,z-1.53,.33))
            for m in range(3):
                u=8+(span-12.35)*m/3
                v=height-1.29+max(0,2-m)*.34
                taper(shade,'jade',(s*u,v,z+.84,6.47,2.87),
                      (s*(u+5.94),v-3.98,z+.09,7.88,2.54),
                      (s*(u+9.03),v-9.97+m*.52,z-.31,.32,.62),north='blade')
            taper(shade,'leaf',(s*(span-8.61),height+1,z,5.4,2.67),
                  (s*(span-2.11),height-2.33,z-.41,5.97,2.21),
                  (s*(span+.66),height-8.42,z-1.02,.32))
        taper(hood,'ochre',(s*11.73,8.01,-5.62,1.34),(s*14.27,-8.72,-4.87,1.46),
              (s*11.66,-19.21,-4.61,.34))
        branch=hood.joint('branch_'+n,s*18,11,1)
        taper(branch,'bark',(s*9,6,1,2.8),(s*15,15,0,2.63),(s*23,17,-2,2.1),
              (s*29,13,-3,1.47),(s*34,14,-2,1.19))
        taper(branch,'bark',(s*24,16,-2,1.68),(s*26,21,-2,1.06),(s*29,22,0,.38))
        taper(branch,'leaf',(s*26.02,20,-1,1.11),(s*30.5,21,1.6,3.16),
              (s*33.71,19,2.47,.21),north='blade')
        tendril=branch.joint('ivy_'+n,s*33.17,15,-2)
        taper(tendril,'bark',(s*33,14,-2,1.41),(s*37,10,-1,1.32),(s*36,6,-4,.97),
              (s*37,1,-4,.94),(s*36,-4,-6,.79),(s*34,-7,-5,.36))
        for i in range(5):
            x=s*(36+(1 if i%2 else -1))
            y=9-4*i
            taper(tendril,'leaf',(x,y+1,-4-i*.27,1.78),
                  (x+s*(1 if i%2 else -1),y-2.89,-4-i*.27,.18))
        if s==-1:
            bloom=branch.joint('flower',s*21,15,-4)
            flower(bloom,-15.44,13.83,-7.71,1.17,'spore')
            flower(bloom,-21.86,10.61,-5,.54,'spore')
        else:
            flower(hood,23.01,-13,-3.97,.66,'spore')
        taper(crown,'bark',(s*7,8,-2,2.92),(s*11,12,-1,2.37),(s*18,16,0,1.88),
              (s*19,20,1,1.41),(s*22.37,22,1,.49))
        taper(crown,'bark',(s*11,12,-1,1.18),(s*10.09,17,2,.97),(s*7.11,21.41,1,.39))
        taper(crown,'leaf',(s*9.73,16.33,1,1.07),(s*6.17,17.9,1.37,2.76),
              (s*4.12,20.64,1,.24))
    for name,seconds,power in [('idle',3.47,1),('walk',1.52,1.79)]:
        c=r.clip(name,seconds,True)
        c.sway('skull',(2*power,1.43,1.3*power),.3)
        c.sway('flower',(0,3,6),.25)
        c.sway('tongue',(4,2,0),.16,cycles=4)
        c.sway('tongue',(0,0,3),.11,(0,0,2.47),move=True)
        c.sway('lower',(3*power,0,0),.32,(-10,0,0))
        c.sway('crown',(3,2,1),.14)
        for s,n in SIDES:
            c.sway('hood_'+n,(3,s*4,-s*3),s*.09,(0,s*23,-4*s))
            c.sway('rib_'+n,(0,s*4,s*6),.22*s)
            c.sway('ivy_'+n,(5*power,s*6,5),.22*s)
            c.sway('branch_'+n,(s*3,1,s*3),s*.16)
            c.sway('cheek_'+n,(2,3,s*3),s*.17)
            c.sway('brow_'+n,(1,s*2,s*3),s*.16,cycles=2)
            c.sway('fang_'+n,(3,0,0),.17,(-65,0,0))
    # A separate jaw and hood curve is sampled at the pose computed by
    # SerpentSpine. The coils can be asleep, moving, striking or spent.
    for name,spread,stretch,roll in [
        ('watch',24,0,0),('sleep',41,-4,0),('lash',14,7,1),
        ('pin',29,11,-1),('spray',-11,6,0),('grasp',16,5,0),
        ('plough',53,0,-1),('wilt',47,3,1),('crown',-3,13,0)]:
        c=r.clip(name,1)
        c.rot('skull',{0:(0,0,roll*4),1:(3,-roll*3,-roll*5)})
        c.rot('lower',{0:(-2,0,0),1:(-57-stretch,0,0)})
        c.rot('crown',{0:ZERO,1:(17,0,-roll*8)})
        c.rot('flower',{0:ZERO,1:(5,0,-18)})
        c.rot('tongue',{0:ZERO,1:(16,0,0)})
        c.move('tongue',{0:(0,-1,6),1:(0,0,-5)})
        for s,n in SIDES:
            c.rot('fang_'+n,{0:(-82,0,0),.62:(-18,0,0),1:(2,0,s*4)})
            c.rot('brow_'+n,{0:ZERO,1:(-3,-s*2,s*6)})
            c.rot('hood_'+n,{0:(7,-s*spread,-4*s),1:(-9,s*(-spread+12),s*7)})
            c.rot('rib_'+n,{0:(0,-s*8,0),1:(5,s*7,s*3)})
            c.rot('cheek_'+n,{0:ZERO,1:(-9,s*16,s*13)})
            c.rot('branch_'+n,{0:ZERO,1:(4,s*3,-s*7)})
            c.rot('ivy_'+n,{0:ZERO,1:(16,s*4,-s*16)})
    return r

def rootcoil_leaf():
    # A whorl over each joint of the continuous tube. The neighbour
    # underneath stays sealed through the tightest turn.
    r=Rig('overhaul/rootcoil_leaf',MOSS,{})
    r.texture('blade',15,17,bark_leaf)
    c=r.root
    # Rendered 38 times along the spine. Keep the number of surfaces
    # modest and stagger the leaves so the coat closes over a bend.
    taper(c,'jade',(0,11.98,-7.36,8.94,2.94),(0,13.63,4.73,14.69,3.52),
          (0,15.18,13.41,.49,1.18),north='blade')
    c.beam('leaf',(0,14.39,-4.31),(0,16.48,11.17),.86,.72)
    for s,_ in SIDES:
        taper(c,'jade',(s*6.96,10.81,-6.72,7.41,3.74),(s*10.34,11.71,2.94,8.76,3.34),
              (s*13.61,10.83,12.77,.72,.82),north='blade')
        taper(c,'jade',(s*13.07,5.37,-6.91,3.41,9.72),(s*15.47,4.28,4.09,3.51,10.74),
              (s*15.64,1.44,12.39,.54,.81),east='blade',west='blade')
        taper(c,'jade',(s*14.28,2.23,-6.63,3.56,6.62),
              (s*15.3,-3.91,3.13,4.03,8.46),(s*13.33,-8.61,10.19,.46,1.36),
              east='blade',west='blade')
        strip(c,'leaf',(s*15.94,.37,1.26),(s*14.01,-7.56,8.36),.79,1.27,end=(.24,.66))
    return r


def rootcoil_bloom():
    r=Rig('overhaul/rootcoil_bloom',MOSS,{})
    c=r.root
    taper(c,'bark',(-8,11,-4,2.26),(-3,16,5,2.11),(6,19,3,1.42),(12.62,18,1,.53))
    taper(c,'bark',(-5,16,2,1.78),(-10,20,6,1.24),(-14.32,18.87,6,.63))
    taper(c,'leaf',(-3.86,16.19,2.13,1.42),(-9.6,19.12,2.14,4.65),(-15.57,18,3.47,.14))
    flower(c,1.22,19.54,.81,1.43,'ochre',.97)
    return r
