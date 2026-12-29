"""Burr Lane. Russet spines with honey-coloured ends overlap a soft
underside. Each trinket rides the mantle when it rolls into a ball.
"""
from math import cos, sin, radians
from rig_art import Rig
from carving import ring as R, bands, bevel, strip
from encounter_sculpture import keel, taper
from wild_sculpture import eye


def side(s):
    # In the upright field frame the right paw is on +X.
    return 'right' if s>0 else 'left'

BURR={
    'ink':'140c18 180e17 261326',
    'glint':'ffe9cc fffaf8 ffffff',
    'chestnut':'682423 8d331d d47933',
    'nut':'46202a 81301a b5521c ef8b29 f2ad44',
    'nose':'28091c 590d1f 820f1f b72836 de4851',
    'lobe':'752e24 9a5031 cc7151',
    'inside':'622632 773932 ab5350',
    'skin':'c48167 e89d84 ffc997',
    'ear':'ba775c eca579 ffbf8e',
    'apricot':'da8358 f6a684 ffc69a ffcca3 ffeac0',
    'bisque':'e7ab76 f7c691 ffebbd fff0c6 fff8dc',
    'milk':'be8665 d4a17b eabb93 f9ce9b ffe3ac',
    'feet':'8c4744 c17d68 e9a575',
    'quill':'260e22 3f1721 4d1a1d 68281b 78391e',
    'auburn':'331021 581d1e 70251c 813323 ac4826',
    'root':'2c0b1a 381224 511723 65271a 743327',
    'burr':'903a23 d57625 f69e31 ffd77b ffe697',
    'tip':'cb651e f98e28 ffd864',
    'light':'ec9741 ffe37b fffdb4',
    'leaf':'254429 557720 8da213',
    'bud':'940955 d63c7c f36c9d',
    'berry':'8c0431 d91139 ff4f36',
}


def face(b):
    h=b.joint('head',0,4.61,-3.28)
    keel(h,('milk','bisque','apricot','bisque'),
         (-1.36,0,4.51,5.13,4.71,.31),(-3.46,0,4.94,6.24,5.71,.32),
         (-4.46,0,4.92,5.87,5.27,.32),(-5.61,0,4.77,4.37,3.91,.31),
         (-6.23,0,4.72,3.04,2.91,.32))
    snout=h.joint('snout',0,4.62,-5.51)
    keel(snout,('bisque','apricot','skin'),
         (-5.49,0,4.6,4.23,3.17,.28),(-6.52,0,4.66,3.17,2.46,.34),
         (-7.86,0,5,1.83,1.58,.32),(-8.24,0,5.33,.99,.97,.28))
    keel(snout,'nose',(-7.87,0,5.49,.97,.91,.34),(-8.39,0,5.58,1.13,1.07,.29),
         (-8.61,0,5.64,.61,.78,.31))
    bevel(snout,'glint',.29,5.94,-8.57,.32,.28,.24)
    for s in (-1,1):
        eye(h,s,2.26,5.52,-5.39,1.54,1.72,29,'chestnut')
        # The lip starts low at the tip of the snout and curls into
        # the cheek well behind the hinge of the nose.
        taper(snout,'lobe',(.31*s,5.06,-8.34,.09),(.88*s,4.72,-7.89,.11),
              (1.51*s,4.36,-6.73,.109),(1.83*s,4.59,-6.18,.092))
        bevel(snout,'inside',1.74*s,4.58,-6.18,.14,.18,.24)
        for i in range(4):
            x=s*(2.11+i*.14)
            y=5.23-i*.56
            taper(h,('bisque','milk'),(x,y,-4.69,1.14,1.16),
                  (x*1.26,y-.46,-4.09,1.51,1.46),
                  (x*1.45,y-1.11,-2.69+i*.19,.11))
        for k in range(5):
            x=s*(.68+.47*k)
            taper(h,('milk','bisque'),
                  (x,3.98+.19*k,-4.81,1.21,1.16),
                  (x*1.19,3.21+.22*k,-5.37,1.19,1.19),
                  (x*1.36,1.51+.37*k,-4.97-.15*k,.09))
        ear=h.joint('ear_'+side(s),2.74*s,6.21,-3.57)
        for layer,(color,size) in enumerate((('apricot',1),('ear',.88),('inside',.68))):
            x=(2.94+layer*.189)*s
            z=-3.58-.113*layer
            y=6.47
            bands(ear,color,R(y-1.07*size,.51*size,1.21*size,.15,x,z),
                  R(y-.46*size,.89*size,2.09*size,.34*size,x,z),
                  R(y+.48*size,.86*size,2.13*size,.31*size,x,z),
                  R(y+.99*size,.64*size,1.33*size,.24*size,x,z),
                  ry=29*s,pivot=(x,y,z))
        taper(ear,'skin',(3.41*s,5.96,-3.61,.51),
              (3.49*s,6.04,-3.87,.43),(3.51*s,6.36,-4.24,.09))
        for i in range(3):
            x=.43+.61*i
            taper(h,'bisque',(s*x,6.84,-4.53,.83),
                  (s*(x+.32),7.77-.19*i,-3.68,.073))


def trinkets(m):
    bloom=m.joint('trinket_0',1.46,8.19,1.72)
    taper(bloom,'leaf',(1.46,8.19,1.72,.29),(2.09,10.07,1.84,.26))
    for i in range(7):
        a=radians(360*i/7)
        taper(bloom,'bud',(2.09,9.88,1.84,.58),
              (2.09+.74*cos(a),10.46,1.84+.74*sin(a),.56),
              (2.09+.84*cos(a),11.23-.23*(i%3),1.84+.84*sin(a),.09))
    bevel(bloom,'tip',2.09,10.61,1.84,.86,.94,.88,.32)
    leaf=m.joint('trinket_1',-1.47,8.11,1.73)
    strip(leaf,'leaf',(-.26,8.51,1.92),(-2.19,9.21,2.69),1.31,2.64,end=(.21,.29))
    strip(leaf,'burr',(-.29,8.99,1.99),(-2.31,9.29,2.72),.14,.17,end=(.09,.11))
    berry=m.joint('trinket_2',-1.05,8.41,.51)
    bands(berry,'berry',R(8.57,.99,1.14,.31,-1,.58),R(8.94,1.67,1.89,.49,-1,.56),
          R(9.63,1.68,1.73,.6,-1,.54),R(10.07,.91,.94,.39,-1,.46))
    bevel(berry,'glint',-1.39,9.71,-.17,.32,.24,.31)
    strip(berry,'leaf',(-.94,9.9,.41),(-.21,10.56,.79),.39,.33,end=(.29,.23))


def fringe(m):
    # The quills are rooted on the hood, not on the face. During a
    # defensive curl this last row unfolds along the lower rim.
    r=m.joint('ruff',0,4.72,-3.76)
    keel(r,('root','quill','auburn'),
         (-2.01,0,4.19,6.09,5.51,.28),(-3.38,0,4.52,6.54,6.41,.33),
         (-4.41,0,4.57,5.67,5.11,.3),(-5.19,0,4.47,3.26,2.71,.26))
    for j in range(5):
        count=(5,5,5,4,3)[j]
        for i in range(-count,count+1):
            k=(j*17+i*3)%5
            a=radians(i*81/count+7*(j%2))
            depth=(1.26,1.72,1.82,1.56,.81)[j]
            x=(3.14-.091*j)*sin(a)
            y=6.91-1.19*j+.11*(k%3)-.56*sin(a)**2*(1-.37*j)
            z=-3.43-depth*cos(a)
            tg=(1.11,1.36,1.49,1.17,.74)[j]
            taper(r,('quill' if k in (1,4) else 'root','burr' if k else 'tip'),
                  (x*.84,y+.61,z+.82,1.17,1.44),
                  (x*(1.04+.019*k),y-.27,z-.31,.71,.81),
                  (x*(1.16+.033*k),y-.66-.14*k,z-.54*tg-.093*k,.063,.081))
    rump=m.rig.joints['body'].joint('rump',0,4.39,3.61)
    keel(rump,('root','quill'),(6.03,0,4.06,2.84,4.91,.28),
         (5.23,0,4.11,5.71,5.37,.31),(3.84,0,4.32,7.04,5.73,.31))
    for j in range(4):
        for i in range(-3,4):
            a=radians(23*i+11*(j%2)-5)
            k=(i*7+j*13)%5
            x=2.89*sin(a)
            y=5.83-1.18*j-.71*sin(a)**2*(1-.53*j)
            z=3.87+2.19*cos(a)-.07*(j-1.47)**2
            taper(rump,('root' if (j+i)%2 else 'quill','tip' if k else 'burr'),
                  (x*.86,y+.47,z-.93,1.24,1.49),
                  (x*1.11,y+.07,z+.41,.8,.91),
                  (x*1.24,y-.46-.114*k,z+1.29+.18*k,.101,.086))
    for s in (-1,1):
        for k in range(3):
            taper(rump,('root','burr'),(s*2.27,5.71-k*.87,3.71,1.23,1.44),
                  (s*2.99,5.67-k*.96,4.73,.86,.91),
                  (s*3.67,5.11-k*.96,5.31,.091,.13))


def thistle_hedgehog():
    r=Rig('field/thistle_hedgehog',BURR,{})
    b=r.root.joint('body',0,4.58,.46)
    keel(b,'milk',(5.49,0,4.13,3.16,3.91,.32),(3.61,0,4.23,6.61,5.67,.31),
         (1.09,0,4.19,7.27,6.56,.33),(-2.16,0,4.04,6.66,6.39,.32),
         (-4.23,0,4.21,4.69,4.98,.31))
    m=b.joint('mantle',0,4.62,.84)
    keel(m,('root','quill','root','root','quill'),
         (5.96,0,4.77,2.34,2.84,.33),(4.78,0,4.81,5.53,5.09,.31),
         (2.11,0,5.57,7.54,7.81,.32),(-.59,0,5.72,7.36,7.74,.31),
         (-2.27,0,6.01,6.26,6.31,.29),(-3.99,0,6.28,4.94,3.93,.31))
    # Rows sweep along longitudinal sections. Each ends in a golden
    # point, with the inner bar exposed where the next spine overlaps.
    for i,angle in enumerate((-55,-41,-26,-12,2,17,32,49,66,81)):
        group=m.joint(('fine_' if i%2 else '')+'quill_'+str(i),0,4.72,1.11)
        a=radians(angle)
        n=6 if i in (2,3,4,5,6) else 5 if i in (1,7) else 4
        for j in range(-n,n+1):
            tilt=radians((j+(i%2)*.41)*(130 if i>1 else 81)/n)
            v,w=sin(tilt),cos(tilt)
            x=3.68*cos(a)*v
            y=5.14+4.54*cos(a)*w
            z=.59+4.93*sin(a)
            k=(i*17+j*11)%5
            q=.71+.048*k
            length=(1.13+.11*k)*(.82 if i<2 else 1)
            l=length*(.58 if i<2 else 1.23)
            tx=x+.67*v*length
            ty=y+w*length*(1.79 if i<2 else .84)-.09
            tz=z+l
            taper(group,('auburn' if k%2 else 'quill',
                         ('burr','tip','tip','light','burr')[k]),
                  (x*.84,4.86+(y-4.86)*.81,z-.54,q*1.39,q*1.47),
                  (x*.51+tx*.49,y*.57+ty*.43,z+l*.41,q*.77,q*.91),
                  (tx,ty,tz,.091,.063))
    # The short, upright fringe ahead of the main rows is what gives
    # the profile a rounded brow and leaves both ears exposed.
    for i in range(-6,7):
        x=.48*i
        y=7.57-.059*i*i
        taper(m,('root','light' if i%2 else 'tip'),
              (x*.91,y-.21,-4.23,1.03,1.29),(x,y+.58,-4.24,.59,.76),
              (x*1.09,y+1.42+.33*(i%3),-3.97,.061))
    fringe(m)
    face(b)
    for s in (-1,1):
        for j in (0,1):
            z=2.93 if j else -2.64
            x=s*(1.91 if j else 1.84)
            paw=r.root.joint(('hind_' if j else 'fore_')+side(s),x,2.39,z)
            bands(paw,('feet','milk'),
                  R(.073,1.34,1.39,.46,x,z-.26),R(.61,1.42,1.84,.47,x,z-.28),
                  R(2.49,1.64,1.77,.54,x,z))
            for i in (-1,0,1):
                bevel(paw,'feet',x+.41*i,.32,z-1.04,.43,.57,.83,.24)
                strip(paw,'quill',(x+.41*i,.37,z-1.37),(x+.42*i,.13,z-1.71),
                      .21,.17,end=(.046,.067))
        for i in range(4):
            x=s*(.68+i*.61)
            taper(b,'bisque',(x,4.17,-4.39,1.63),
                  (x*1.16,2.94,-4.11,1.44),(x*1.39,1.24+.09*i+.39*(i%2),-4.17+.41*i,.171))
    trinkets(m)
    for i in range(3):
        r.joints['trinket_'+str(i)].translate(0,1.86,0)
    idle=r.clip('idle',2.11,True)
    idle.sway('head',(4.23,5.71,0))
    idle.sway('snout',(1.47,1.94,0),.23,cycles=5)
    idle.sway('ear_left',(5.1,-5.3,0),.18)
    return r
