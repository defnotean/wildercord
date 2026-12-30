"""A Light at Dusk. The leading pair of wings carries waxing moons.
A violet eyespot, with a double border, runs across the plates below.
The three natural colour forms share the same bones and vein paths.
"""
from math import hypot, sin, ceil
from rig_art import Rig
from carving import bevel, strip, bands, ring as R
from encounter_sculpture import cross, keel, taper
from wild_sculpture import side

MOON={
    'ink':'190c25 261631 342447',
    'socket':'341f21 5b3022 824627',
    'iris':'00375a 0096bc 48ffff',
    'frost':'07536f 05cbdb 43f9ff',
    'malt':'70351b a84e21 db8827',
    'amber':'8f3614 e78521 ffc337',
    'down':'df8727 ffbe3b ffd674',
    'fluff':'e99428 ffc350 ffeed4',
    'lip':'d4821d ffb534 ffd070',
    'lemon':'eaa533 ffdb52 ffff86',
    'light':'f1cc41 fff691 ffffe8',
    'edge':'91462c f0a727 ffe672',
    'night':'103242 005960 00796f',
    'jewel':'046757 008c79 17c698',
    'wave':'1a9787 25dfa6 84ffe4',
    'shade':'481449 6e114e a50c68',
    'petal':'8a205a d32287 e848a3',
    'orchid':'c72a76 f354a5 ff9dc7',
    'purple':'260932 4c0c4e 64115b',
    'water':'121337 2f1045 580951',
    'glint':'fff3c9 fffdf0 ffffff',
}
ROSE={
    'night':'551538 871f54 b0296b','jewel':'94204f d04477 f16998',
    'wave':'ee3b70 ff7aa4 ffafc8','shade':'501549 690b63 821387',
    'petal':'7c188a 9f2cba c85fce','orchid':'9f34a8 e579ea fab5fe',
    'lip':'e97760 ffa783 ffbeb5','light':'f99fb3 ffc8d4 ffe9e3',
    'iris':'6d1835 c81e71 ff86b4','frost':'931b48 fb619a fff3e7',
}
AMBER={
    'night':'6e2d17 8e3e17 b7581e','jewel':'9a4119 cf6e21 f59225',
    'wave':'e0781e ffac30 ffd974','shade':'481322 6c111c 93281c',
    'petal':'9d1619 bd3318 d9441e','orchid':'c64c12 f87629 ffb76c',
    'lip':'c8861f ffda63 fff48e','light':'fbb644 ffd778 fff6cc',
    'iris':'7d2e10 cc551a ffb51d','frost':'a55b18 ffd142 fffce4',
}

# Distance from the thorax, leading and trailing extent, rise, thickness.
FORE=((.47,-1.42,.21,4.52,.31),(1.32,-1.79,1.61,4.63,.29),
      (2.86,-2.52,2.41,4.73,.27),(4.41,-2.98,2.77,4.78,.24),
      (5.63,-3.21,2.68,4.66,.21),(6.53,-3.26,2.06,4.54,.173),
      (7.23,-3.17,1.12,4.47,.14),(7.87,-2.97,.31,4.43,.121),
      (8.46,-2.69,-.94,4.61,.094),(8.71,-2.42,-1.69,4.76,.073))
HIND=((.39,.07,1.37,4.13,.23),(.83,.84,3.73,4.09,.21),
      (1.33,1.21,4.91,4.06,.19),(1.83,1.34,5.47,3.96,.18),
      (2.53,1.57,6.06,3.84,.17),(2.97,1.76,6.61,3.81,.16),
      (3.43,1.81,7.91,3.79,.16),(3.58,1.86,7.81,3.77,.16),
      (3.77,1.93,6.87,3.73,.16),(4.11,1.96,6.19,3.76,.16),
      (4.99,2.06,5.41,3.79,.13),(5.67,2.14,4.61,3.86,.11),
      (5.91,2.37,4.01,3.91,.097),(5.99,2.61,3.47,3.92,.087))


def refine(row):
    # Narrow gores under the crescents, so the two triangles of each
    # sloping face don't introduce a zigzag in the radial markings.
    points=[]
    for a,b in zip(row,row[1:]):
        n=max(1,ceil((b[0]-a[0])/.36))
        for j in range(n):
            points.append(tuple(x+(y-x)*j/n for x,y in zip(a,b)))
    points.append(row[-1])
    return tuple(points)


FORE=refine(FORE)
HIND=refine(HIND)


def tile(r,kind,i,row,reverse):
    a,front,back,_,thickness=row[i]
    b,be,bt,_,end=row[i+1]
    w=round(14*max(back-front,bt-be))
    h=max(2,round(14*(b-a)))
    # Match the two triangles of the bevel's broad face. Around a
    # swallowtail the far corner moves more than a pixel per row.
    low,high=front+.19*thickness,back-.19*thickness
    first,last=be+.19*end,bt-.19*end
    if reverse:
        low,high=high,low
        first,last=last,first

    def scale(u,v):
        t=1-(v+.5)/h
        x=a+t*(b-a)
        near=front+t*(be-front)
        far=back+t*(bt-back)
        s=(u+.5)/w
        if s<=1-t:
            z=t*first+(1-t-s)*low+s*high
        else:
            z=(1-s)*first+(1-t)*high+(s+t-1)*last
        rim=min(z-near,far-z,row[-1][0]-x)
        glints=(u*11+v*13+i*7+u*v)%17
        if rim<.063:
            return 'edge',3
        if rim<.17:
            return 'lemon',3 if glints<7 else 4
        if rim<.28:
            return 'light',4
        if kind=='fore':
            # A broken golden crescent and a small comet as the wing
            # narrows. All scales use the whole wing's coordinates.
            if hypot(x-5.11,z+1.31)<.841 and hypot(x-5.39,z+1.67)>.591:
                return 'light',4 if glints<4 else 3
            if hypot(x-6.29,z+.41)<.32 or hypot(x-3.47,z+.57)<.107:
                return 'light',4
            if hypot(x-5.21,z+1.57)<.193:
                return 'wave',2
            if abs(x-5.71)+abs(z+.04)<.177:
                return 'lemon',4
            for k,(slope,curve) in enumerate(((-.331,.031),(-.14,.048),(.17,.041),(.34,.049),(.61,.033))):
                y=-1.07+(x-.81)*(slope+curve*(x-.81))
                distance=abs(y-z)
                if distance<.073+.021*sin(x*1.7+k):
                    return ('lemon' if k%2 else 'wave'),3
                if distance<.159:
                    return 'night',1
            if s<.084 or s>.91:
                return 'jewel',4
            return ('night' if z<-.44 else 'jewel' if z<.64 else 'wave'),2+(glints%8==0)
        d=hypot((x-3.34)*.964,z-3.84)
        if abs(x-3.67)+abs(z-3.29)<.171 or hypot(x-2.94,z-3.51)<.099:
            return 'glint',4
        if d<.89:
            if hypot((x-3.24)*.97,z-3.53)<.633:return 'water',1
            return ('lemon' if z<4.18 else 'light'),3
        if d<1.09:
            return ('purple' if z<3.79 else 'water'),1
        if d<1.34:
            return 'purple',2
        vein=(x-.46)/(z+.17)
        if min(abs(vein-a) for a in (.29,.41,.63,.93,1.2))<.026:
            return 'orchid',4
        if z>5.11 and abs(vein-.529)<.027:
            return 'shade',1
        return ('purple' if z<1.46 else 'shade' if z<2.36 else 'petal' if rim>.66 else 'orchid'),2+(glints%5==0)

    return r.texture(kind+str(i)+'_'+str(int(reverse)),w,h,scale)


def wing(body,s,fore,maps):
    row=FORE if fore else HIND
    name='fore' if fore else 'hind'
    arm=body.joint(name+'_'+side(s),.64*s,4.41 if fore else 4.23,-.74 if fore else .69)

    def section(k):
        x,lo,hi,y,h=row[k]
        return (x,y,(lo+hi)/2,h,hi-lo,.19)

    for i,(west,east) in enumerate(maps):
        cross(arm,'edge',s,section(i),section(i+1),east=east,west=west)

    rim=(*row[:-1:3],row[-1])
    for a,b in zip(rim,rim[1:]):
        x,lo,hi,y,h=a
        u,front,back,v,w=b
        strip(arm,'lip',(s*x,y,lo),(s*u,v,front),h*.59,h*.64,end=(w*.63,w*.57),lap=.041)
        strip(arm,'lemon',(s*x,y,hi),(s*u,v,back),h*.61,h*.59,end=(w*.56,w*.51),lap=.039)


def optics(head,s):
    # Three arcs of a cut stone run from the shadow beneath the eye,
    # through the glint near the top to the long reflected lower edge.
    x=s*.71
    bands(head,('socket','ink','ink'),
          R(4.03,.36,.61,.14,x,-1.51),
          R(4.29,.91,.94,.32,x,-1.49),
          R(4.86,.92,1.06,.34,x,-1.58),
          R(5.22,.36,.63,.13,x,-1.54))
    bands(head,('iris','iris','frost'),
          R(4.48,.44,.42,.14,x+s*.18,-1.81),
          R(4.79,.66,.79,.24,x+s*.13,-1.69),
          R(5.13,.66,.69,.23,x+s*.04,-1.61),
          R(5.26,.26,.36,.09,x,-1.57))
    bevel(head,'glint',x-s*.053,5.23,-1.74,.139,.13,.17,.27)
    bevel(head,'glint',x+s*.11,5.11,-1.91,.079,.104,.082,.23)


def feelers(head,s):
    b=head.joint('feeler_'+side(s),s*.33,4.48,-1.91)
    taper(b,('amber','amber','lip','lip','lemon','down','amber','lip','lip','lemon','down','lemon'),
          (s*.33,4.48,-1.91,.151),(s*.74,4.76,-3.09,.16),
          (s*1.36,4.81,-4.12,.137),(s*2.11,4.81,-4.71,.134),
          (s*2.83,4.78,-5.06,.129),(s*3.51,4.71,-5.04,.131),
          (s*4.06,4.69,-4.74,.134),(s*4.29,4.67,-4.31,.137),
          (s*4.17,4.61,-3.94,.131),(s*3.91,4.59,-3.69,.133),
          (s*3.57,4.57,-3.67,.124),(s*3.38,4.58,-3.91,.141),
          (s*3.53,4.61,-4.14,.087))
    for k in range(11):
        t=k/10
        x=.74+1.73*t
        z=-3.07-1.83*t-.31*sin(t*3.14)
        # Curved fan under the thread, much shorter on the other side.
        taper(b,('down','lemon'),
              (s*x,4.79,z,.111),
              (s*(x+.24),4.81,z+.24-.09*t,.117),
              (s*(x+.64+.19*sin(t*3.14)),4.86,z+.31-.13*t,.037))
        taper(b,'lemon',(s*x,4.79,z,.094),
              (s*(x-.11-.13*t),4.84,z-.29,.029))


def form(colors):
    r=Rig('field/glimmerwing',colors,dict.fromkeys(('iris','frost','lemon','light','glint','wave'),'glow'))
    maps={name:[(tile(r,name,i,row,False),tile(r,name,i,row,True)) for i in range(len(row)-1)]
          for name,row in (('fore',FORE),('hind',HIND))}
    body=r.root.joint('body',0,4,0)
    keel(body,('malt','amber','down'),(1.37,0,4,1.46,1.09,.29),
         (.64,0,4.16,1.78,1.76,.36),(-.32,0,4.19,1.94,1.74,.33),(-1.13,0,4.14,1.57,1.19,.29))
    abdomen=body.joint('abdomen',0,4.06,1)
    for k in range(5):
        d=1.72-.29*k
        z=1.06+.67*k
        keel(abdomen,('malt','down'),(z+.74,0,4.13,d*.61,d*.67,.31),
             (z+.53,0,4.11,d*.87,d*.81,.31),(z-.1,0,4.1,d,d*.94,.31))
        bevel(abdomen,'light',0,4.09+d*.41,z+.1,d*.61,.11,.21,.24)
    h=body.joint('head',0,4.16,-.87)
    keel(h,'down',(-.74,0,4.14,1.11,.92,.29),(-1.57,0,4.21,1.57,1.37,.32),
         (-1.96,0,4.24,.86,.91,.29))

    for s in (-1,1):
        wing(body,s,True,maps['fore'])
        wing(body,s,False,maps['hind'])
        for k in range(5):
            y=4.84-.091*k
            x=s*(.16+.183*k)
            taper(body,('down','amber'),
                  (x,y,-1.04,.75),(x*1.26,y+.21,-.31,.69),
                  (x*1.29,y+.19,1.14-.22*k,.067))
            x=s*(.14+.19*k)
            y=5.01-.037*k
            taper(body,('lemon' if k%2 else 'fluff','down','fluff' if k%2 else 'down'),
                  (x,y,-1.11,.53),(x*1.19,y+.11,-.49,.51),
                  (x*1.47,y+.21,.24-.11*k,.39),
                  (x*1.89,y+.13,.87-.26*k,.039))
            taper(body,('down','lemon'),
                  (x,y,-.63,.39),(x*1.44,y+.19,-.16-.11*k,.34),
                  (x*1.97,y+.27,.37-.24*k,.061))
        taper(body,'lemon',(s*.11,5.09,-1.16,.23),(s*.19,5.47,-.17,.11),
              (s*.33,5.44,.31,.037))
        for k in range(3):
            z=k*.56-.99
            taper(body,'malt',(s*.34,3.79,z,.19),(s*.99,3.66,z-.51,.121),
                  (s*1.54,3.27,z-.43,.061))
        optics(h,s)
        feelers(h,s)
    idle=r.clip('idle',.87,True)
    for s in (-1,1):
        idle.sway('fore_'+side(s),(0,0,s*14))
        idle.sway('hind_'+side(s),(0,0,s*11),.083)
    return r


def glimmerwing():
    r=form(MOON)
    for key,swatches in (('rose',ROSE),('amber',AMBER)):
        alternate=form(MOON|swatches)
        assert [j.data for j in alternate.joints.values()]==[j.data for j in r.joints.values()]
        for layer,image in alternate.skin.textures.items():
            r.skin.textures[key+('_glow' if layer=='glow' else '')]=image
    return r
