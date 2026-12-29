"""A Light at Dusk. The leading pair of wings carries waxing moons.
A violet eyespot, with a double border, runs across the plates below.
The three natural colour forms share the same bones and vein paths.
"""
from math import hypot, sin, ceil
from rig_art import Rig
from carving import bevel, strip
from encounter_sculpture import cross, keel, taper
from wild_sculpture import side

MOON={
    'ink':'190c25 261631 342447',
    'iris':'00375a 0096bc 48ffff',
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
    'iris':'6d1835 c81e71 ff86b4',
}
AMBER={
    'night':'6e2d17 8e3e17 b7581e','jewel':'9a4119 cf6e21 f59225',
    'wave':'e0781e ffac30 ffd974','shade':'481322 6c111c 93281c',
    'petal':'9d1619 bd3318 d9441e','orchid':'c64c12 f87629 ffb76c',
    'lip':'c8861f ffda63 fff48e','light':'fbb644 ffd778 fff6cc',
    'iris':'7d2e10 cc551a ffb51d',
}

# Distance from the thorax, leading and trailing extent, rise, thickness.
FORE=((.47,-1.42,.21,4.52,.31),(1.32,-1.79,1.61,4.63,.29),
      (2.86,-2.52,2.41,4.73,.27),(4.41,-2.98,2.77,4.78,.24),
      (5.63,-3.21,2.68,4.66,.21),(6.53,-3.26,2.06,4.54,.173),
      (7.23,-3.17,1.12,4.47,.14),(7.87,-2.97,.31,4.43,.121),
      (8.46,-2.69,-.94,4.61,.094),(8.71,-2.42,-1.69,4.76,.073))
HIND=((.39,.07,1.37,4.13,.23),(.97,.84,3.81,4.09,.21),
      (1.87,1.21,5.55,3.96,.19),(2.54,1.57,6.37,3.84,.17),
      (3.32,1.89,7.88,3.79,.16),(3.87,1.95,6.64,3.77,.16),
      (4.68,2.06,5.68,3.73,.13),(5.39,2.17,4.79,3.86,.11),
      (5.78,2.53,3.57,3.89,.09))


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
    a,front,back,_,_=row[i]
    b,be,bt,_,_=row[i+1]
    w=round(11*max(back-front,bt-be))
    h=max(3,round(11*(b-a)))

    def scale(u,v):
        t=1-(v+.5)/h
        x=a+t*(b-a)
        near=front+t*(be-front)
        far=back+t*(bt-back)
        s=(u+.5)/w
        z=near+(1-s if reverse else s)*(far-near)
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
            if hypot(x-5.15,z+.94)<.87 and hypot(x-5.34,z+1.31)>.63:
                return 'light',4 if glints<5 else 3
            if hypot(x-6.19,z-.36)<.33 or hypot(x-3.38,z+.44)<.128:
                return 'light',4
            for k,(slope,curve) in enumerate(((-.331,.031),(-.14,.048),(.17,.041),(.34,.049),(.61,.033))):
                y=-1.07+(x-.81)*(slope+curve*(x-.81))
                if abs(y-z)<.053+.024*sin(x*1.7+k):
                    return ('lemon' if k%2 else 'wave'),3
                if abs(y-z)<.14:
                    return 'night',1
            if s<.084 or s>.91:
                return 'jewel',4
            return ('night' if z<-.44 else 'jewel' if z<.64 else 'wave'),2+(glints%8==0)
        d=hypot(x-3.39,z-3.97)
        if hypot(x-3.85,z-3.63)<.142 or hypot(x-3.11,z-3.69)<.118:
            return 'glint',4
        if d<.91:
            if hypot(x-3.25,z-3.61)<.711:return 'water',1
            return ('lemon' if z<4.38 else 'light'),3
        if d<1.09:
            return ('purple' if z<3.9 else 'water'),1
        if d<1.32:
            return 'purple',2
        vein=(x-.46)/(z+.17)
        if min(abs(vein-a) for a in (.29,.41,.63,.93,1.2))<.017:
            return 'orchid',4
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


def form(colors):
    r=Rig('field/glimmerwing',colors,dict.fromkeys(('iris','lemon','light','glint','wave'),'glow'))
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
            y=4.89-.046*k
            x=s*(.16+.184*k)
            taper(body,('fluff','down'),(x,y,-1.14,.74),
                  (x*1.37,y+.11,-.31,.64),(x*1.56,y+.19,.91-.184*k,.049))
        for k in range(3):
            z=k*.56-.99
            taper(body,'malt',(s*.34,3.79,z,.19),(s*.99,3.66,z-.51,.121),
                  (s*1.54,3.27,z-.43,.061))
        bevel(h,'ink',s*.63,4.49,-1.48,.74,.91,.94,.32)
        bevel(h,'iris',s*.68,4.69,-1.57,.58,.76,.69,.32)
        bevel(h,'glint',s*.61,5.07,-1.69,.22,.19,.21,.21)
        feeler=h.joint('feeler_'+side(s),s*.33,4.48,-1.91)
        taper(feeler,'amber',(s*.33,4.48,-1.91,.149),(s*.74,4.76,-3.09,.16),
              (s*1.36,4.81,-4.12,.13),(s*2.41,4.79,-4.89,.107),
              (s*3.39,4.71,-4.99,.124),(s*4.11,4.62,-4.62,.128),
              (s*4.11,4.61,-3.93,.117),(s*3.67,4.59,-3.68,.124),
              (s*3.39,4.57,-3.96,.11),(s*3.56,4.63,-4.16,.079))
        for k in range(10):
            t=k/9
            x=.71+1.49*t
            z=-3.05-1.71*t-.21*sin(t*3.14)
            for e in (-1,1):
                taper(feeler,'lemon',(s*x,4.79,z,.139),
                      (s*(x+e*(.63-.29*t)),4.81,z-.17+.27*e,.046))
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
