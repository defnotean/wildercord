"""Painted jungle scales and the flowering cobra at the front of a 41-joint spine."""
from math import sin, cos, pi, asin, atan2, degrees
from PIL import Image
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig, ZERO, SIDES, offset, tone

MOSS={
    'jade':'12261b 203d23 425c24 6b8731 a7be44',
    'pine':'0e1b1d 18281d 273c23 3d5529 638335',
    'leaf':'202b17 465924 69832b 98a53d cdd053',
    'pith':'604b1d 906925 b68c29 e5b342 ffd876',
    'ochre':'703413 a5641d db9631 fbc359 ffe89b',
    'bark':'230f18 432221 6f3621 984821 d17a3c',
    'ink':'0e0712 210e15 34131b',
    'coral':'68182a ae2737 dd3937 fa624d ffaf85',
    'throat':'300918 5c1229 89162a 9e2536 f74239',
    'rose':'a9212c e93d3c fc644d ff8a5e ffe083',
    'tooth':'8b5130 c68a56 ecc284 fce1af ffffdd',
    'flame':'d73b03 ff9411 ffff81',
    'spore':'ae5411 ffc11b ffed57',
}


def bark_leaf(x,y):
    d=abs(x-7)
    mid=2 if x<7 else 1
    if d==0 and y<15:return 'leaf',3 if y<7 else 2
    if d>=6 or 18-y<d:return 'pine',mid
    if d==5 or 17-y==d:return 'leaf',3-int(y>8)
    if (y+d//2)%8==0 and y<13:return 'jade',3
    if (y+d//2)%8==1 and y<11:return 'pine',2
    return 'jade',mid+int(y<9)


def forest_scales(g):
    # Four repeating bands with a continuous yellow ventral stripe.
    # Side to back to side to belly, in joint order.
    palette={k:tone(v) for k,v in MOSS.items()}
    skin=Image.new('RGB',(128,64))
    for y in range(64):
        for x in range(128):
            u=(x-32+64)%128-64
            a=abs(u)
            if a>=39:
                # Wider than the dark rim below the leaves. The long
                # ventral scutes are pale across the centre and hooked
                # just at the edges, like overlapping shells.
                v=(y-max(0,55-a)//6)%8
                mat,shade='ochre',[1,4,4,3,3,3,2,2][v]
                shade=max(0,shade-int(a<46)-int(a<41))
                if (a+int(y/8)*5)%11<2 and v==3:shade=min(4,shade+1)
                if a>=53 and v==2:shade=4
            elif a>=36:
                mat,shade='pith',1+int(a>36)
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
    # Each curved petal uses the same transform throughout its length.
    # Rolling the bank first keeps the stems joined even upside down.
    for i in range(5):
        t=i*2*pi/5+.43
        f=(.98,1.10,.93,1.08,.86)[i]
        lean=(1.46,.48,1.97,-.41,1.27)[i]
        def section(radius,shift,height,span,thickness):
            return R(y+radius*f*w,span*w,thickness*w,min(span,thickness)*.37*w,
                     x+shift*lean*w,z-height*w)
        bands(j,('coral','coral','coral','rose','coral'),
              section(0,0,0,1.34,1.28),section(2.66,.15,1.97,4.56,1.04),
              section(4.89,.23,2.86,5.01,.93),section(6.11,.39,2.49,4.56,.78),
              section(7.14,.73,1.26,3.12,.81),section(7.66,1,-.51,.43,.46),
              pivot=(x,y,z),rx=degrees(atan2(sn*cos(t),cs)),ry=degrees(asin(sn*sin(t))),
              rz=degrees(atan2(-cs*sin(t),cos(t))))
        def ridge(d,a,h):return point(sin(t)*d*f+cos(t)*a*lean,cos(t)*d*f-sin(t)*a*lean,-h)
        taper(j,'rose',(*ridge(.76,.06,1.08),.69*w),(*ridge(3.87,.19,3.11),.61*w),
              (*ridge(5.93,.38,2.91),.11*w))
    bevel(j,'ochre',*point(0,0,-1.44),2.21*w,2.23*w,2.41*w)
    taper(j,'pith',(*point(0,0,-1.73),.74*w),(*point(-1.79,3.85,-5.97),.36*w))
    for a,b in [(-.65,3.73),(-2.34,3.47),(-1.79,4.35),(-1.36,3.38)]:
        taper(j,'pith',(*point(-1.12,2.57,-4.5),.25*w),(*point(a,b,-5.86),.18*w))
        bevel(j,bright,*point(a,b,-5.89),.91*w,.93*w,.94*w)


def rootcoil_serpent():
    r=Rig('overhaul/rootcoil_serpent',MOSS,{'flame':'eyes','spore':'glow'})
    r.texture('blade',15,17,bark_leaf)
    h=r.root.joint('skull',0,0,0)
    keel(h,('pine','jade','jade','leaf','leaf'),
         (8,0,1.71,13.83,9.47,.28),(0,0,1.2,20.24,14.51,.31),
         (-9,0,1.23,22,11,.27),(-13,0,1.56,17.38,8.03,.28),
         (-18,0,1.24,12.91,5.37,.28),(-21.01,0,.63,10.62,3.79,.31))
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
        bevel(h,'ink',s*2.73,1.43,-21.05,1.36,.58,.94,rz=-s*26)
        for i in range(3):
            bevel(h,'leaf',s*(.94+1.76*i),-.23,-20.89+.19*i,1.88,2.03,1.04,rz=-s*11)
        bevel(h,'pine',s*8.87,2.18,-10.43,6.72,7.34,7.41,ry=-s*22)
        taper(h,'leaf',(s*4.98,-.14,-17.41,2.17),(s*9.14,.81,-14.47,2.88),
              (s*12.87,1.92,-10.46,.92))
        for i in range(2):
            bevel(h,'jade',s*(1.43+1.74*i),2.95+i*.22,-18.26,2.91,1.23,4.11,ry=-s*(22-9*i),rz=12*s)
        # The amber lens tucks behind the top scale, the iris remains
        # upright while the brows pull back for a strike.
        for ink,dia,dep,z in [('ink',5.66,2.66,-14.06),('coral',4.87,2.25,-15.09),
                              ('flame',3.86,1.64,-16.08)]:
            bevel(h,ink,s*(8.68+.39*(z+14)),3.62,z,dia,dep,dia*.83,.29,rx=-90,ry=-s*27,rz=14*s)
        bevel(h,'ink',s*7.71,3.69,-16.88,.79,3.62,.89,ry=-s*24,rz=5*s)
        bevel(h,'spore',s*7.17,4.45,-17.29,.76,.73,.79)
        brow=h.joint('brow_'+n,s*6,6,-13.16)
        taper(brow,'jade',(s*4.11,4.21,-16.09,1.97,2.09),(s*9.36,6.59,-14.29,3.84,3.97),
              (s*13.47,9.43,-10.82,3.09,2.61),(s*16.07,11.39,-8.38,.26))
        taper(brow,'leaf',(s*4.42,5.13,-17.1,1.73),(s*10.74,7.12,-15.28,2.53,1.39),
              (s*13.03,9.57,-12.76,.21))
        # The two torn bracts under the antler emerge above the hood.
        taper(brow,'jade',(s*8.71,5.44,-11,3.97,3.94),(s*12.88,10.27,-7.21,4.68,3.91),
              (s*13.19,13.31,-5.07,.27,.69),north='blade')
        taper(brow,'leaf',(s*9.17,7.42,-12.92,1.91,1.69),
              (s*12.09,11.27,-9.63,2.1,1.85),(s*13.61,13.21,-5.53,.27))
        fang=h.joint('fang_'+n,s*5.52,-.98,-17.6)
        # The upper pair fold against the roof of the mouth. The
        # shorter opposing fangs travel with the opening lower jaw.
        bands(fang,'tooth',
              R(-10.21,.13,.18,.05,s*4.93,-16.17),R(-7.61,1.24,1.42,.46,s*5.31,-17.96),
              R(-5.08,2.02,2.14,.68,s*5.51,-18.63),R(-2.49,2.75,2.92,.87,s*5.32,-18.53),
              R(-.78,2.94,3.24,.98,s*5.32,-18.29))
        taper(fang,'tooth',(s*7.17,-1.28,-13.07,1.72),(s*6.88,-6.42,-12.31,.19))
        spur=lower.joint('spur_'+n,s*3.32,-4.53,-19.47)
        bands(spur,'tooth',
              R(-5.03,2.35,2.53,.73,s*3.41,-19.53),R(-2.76,2.09,2.34,.71,s*3.51,-19.79),
              R(.13,1.44,1.68,.42,s*3.27,-19.15),R(2.03,.16,.21,.05,s*3.07,-18.19))
        for j in range(3):
            x=s*(4.62+j*.32)
            z=-16.95+j*2.64
            taper(lower,'tooth',(x,-4.81,z,1.42),
                  (x,-3.14,z-.21,1.07),(x*.93,-1.87-j*.17,z+.73,.13))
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
            height=11.26-k*5.95
            span=(28.87,33.19,34.87,30.62,24.87)[k]
            z=-2.72+k*.37
            taper(shade,'pine',(s*7,height-1,z+2.32,7.47,4.24),
                  (s*span*.7,height,z+2.87,10.28,4.43),
                  (s*span,height-5.21,z+2.33,.71,1.11))
            taper(shade,'pith',(s*11.39,height-4.13,z-2.31,1.68),
                  (s*span*.71,height-.13,z-2.03,1.54),(s*(span-1.37),height-4.87,z-1.53,.33))
            for m in range(3):
                u=8+(span-12.35)*m/3
                v=height-1.29+max(0,2-m)*.34
                taper(shade,'jade',(s*u,v,z+.84,6.47,2.87),
                      (s*(u+5.94),v-3.98,z+.09,7.88,2.54),
                      (s*(u+9.03),v-9.97+m*.52,z-.31,.32,.62),north='blade')
            taper(shade,'leaf',(s*(span-8.61),height+1,z,5.4,2.67),
                  (s*(span-2.11),height-2.33,z-.41,5.97,2.21),
                  (s*(span+.66),height-8.42,z-1.02,.32))
        taper(hood,'ochre',(s*11.79,7.06,-4.53,1.87),(s*13.51,-7.61,-4.66,1.74),
              (s*13.77,-18.16,-4.49,.44))
        branch=hood.joint('branch_'+n,s*18,11,1)
        taper(branch,'bark',(s*9,6,1,2.8),(s*17,13,1,2.26),(s*23,14,.8,1.97),
              (s*29,12,1,1.48),(s*34,13,.1,1.19))
        taper(branch,'bark',(s*24,14,1,1.47),(s*27,18,-.5,1.16),(s*29,19,-.68,.47))
        if s==1:
            taper(branch,'bark',(s*26,17,-.3,1.07),(s*23,20,1,.98),
                  (s*24.11,23,.41,.46))
        else:
            taper(branch,'leaf',(s*26,17,-.3,1.47),(s*30.58,17.36,-.93,3.41),
                  (s*33.71,15.26,-1.1,.21),north='blade')
        tendril=branch.joint('ivy_'+n,s*33.17,12,-.14)
        taper(tendril,'bark',(s*33,13,0,1.41),(s*37,11,-1,1.32),(s*38,7,-3,.97),
              (s*39,1,-2,.94),(s*38,-4,-3,.79),(s*39,-11,-3,.36))
        for i in range(5):
            x=s*(38+(1 if i%2 else -1))
            y=9-4.7*i
            taper(tendril,'leaf',(x,y+1,-2-i*.18,1.78),
                  (x+s*(1 if i%2 else -1),y-3.29,-2-i*.18,.18))
        if s==-1:
            bloom=branch.joint('flower',s*21,15,-4)
            flower(bloom,-15.36,13.37,-7.85,1.09,'spore')
            flower(bloom,-21.87,8.91,-5,.45,'spore')
        else:
            flower(hood,19.67,-18.39,-4.81,.65,'spore')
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
            c.sway('spur_'+n,(3,0,0),.19,(52,0,0))
    # A separate jaw and hood curve is sampled at the pose computed by
    # SerpentSpine. The coils can be asleep, moving, striking or spent.
    for name,spread,stretch,roll in [
        ('watch',24,0,0),('sleep',41,-4,0),('lash',14,7,1),
        ('pin',29,11,-1),('spray',-11,12,0),('grasp',16,5,0),
        ('plough',53,0,-1),('wilt',47,3,1),('crown',-3,13,0)]:
        c=r.clip(name,1)
        c.rot('skull',{0:(0,0,roll*4),1:(3,-roll*3,-roll*5)})
        c.rot('lower',{0:(2,0,0),1:(-57-stretch,0,0)})
        c.rot('crown',{0:ZERO,1:(17,0,-roll*8)})
        c.rot('flower',{0:ZERO,1:(5,0,-18)})
        c.rot('tongue',{0:ZERO,.5:(12,0,0),1:(-5,0,0)})
        c.move('tongue',{0:(0,-1,6),.42:(0,0,-2.86),.79:(0,0,4),1:(0,.6,5.7)})
        for s,n in SIDES:
            c.rot('fang_'+n,{0:(-82,0,0),.62:(-18,0,0),1:(2,0,s*4)})
            c.rot('spur_'+n,{0:(61,0,0),.37:(36,0,s*3),.75:(2,0,-s*4),1:(-9,0,0)})
            c.rot('brow_'+n,{0:(-6,s*3,-s*11) if name=='sleep' else ZERO,1:(-3,-s*2,s*6)})
            c.rot('hood_'+n,{0:(7,-s*spread,-4*s),1:(-9,s*(-spread+12),s*7)})
            c.rot('rib_'+n,{0:(0,-s*8,0),1:(5,s*7,s*3)})
            c.rot('cheek_'+n,{0:ZERO,1:(-9,s*16,s*13)})
            c.rot('branch_'+n,{0:ZERO,1:(4,s*3,s*6)})
            c.rot('ivy_'+n,{0:ZERO,1:(5,s*4,-s*3)})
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
        taper(c,'jade',(s*13.07,5.37,-6.91,3.41,9.72),(s*15.19,5.39,3.21,3.86,9.21),
              (s*15.64,3.88,11.87,.54,.81),east='blade',west='blade')
        taper(c,'jade',(s*14.28,3.17,-6.63,3.97,5.46),
              (s*15.19,1.11,3.13,4.69,6.51),(s*15.98,-3.41,9.43,.58,.64),
              east='blade',west='blade')
        strip(c,'leaf',(s*17.33,1.49,.21),(s*16.52,-2.69,8.51),.81,1.26,end=(.24,.66))
    return r


def rootcoil_bloom():
    r=Rig('overhaul/rootcoil_bloom',MOSS,{})
    c=r.root
    taper(c,'bark',(-8,11,-4,2.26),(-3,16,5,2.11),(6,19,3,1.42),(12.62,18,1,.53))
    taper(c,'bark',(-5,16,2,1.78),(-10,20,6,1.24),(-14.32,18.87,6,.63))
    taper(c,'leaf',(-3.86,16.19,2.13,1.42),(-9.6,19.12,2.14,4.65),(-15.57,18,3.47,.14))
    flower(c,1.22,19.54,.81,1.33,'ochre',1.13)
    return r
