"""Tailoring blocks for the eight wayhouses, the Sakura coast and the deep.

Geometry is measured in model pixels, Y up. The two hands are built around
their equipment at a local origin. Once the props and fingers are fitted,
seat() moves each assembly, including the prop's pivots, to its wrist.
"""
from math import cos, radians, sin
from carving import bevel, strip, bands, cut, ring as R
from folk_art import SWATCH, SKINS, Person
from rig_art import Rig, SIDES, arc


LINEN = {
    'chalk':'947576 bc8e80 e5b496 f7d4b1 fff1d3',
    'flour':'a7786e cfa085 e9c6ac f9dabe fff3da',
    'milk':'b7887f e0b6a0 f9e1cd fff4e1 fffdf4',
    'smoke':'443041 624353 87625e b99079 e4bf98',
    'night':'100b19 1f1321 2a1d2b 372734 503745',
    'shade':'190f1d 2a1724 41232a 6b392b 9b5939',
    'velvet':'340e28 571225 822037 a53543 d34a51',
    'flame':'6b2023 a13424 d34629 e7612d ff9843',
    'lace':'9f5a56 cc8572 e8ad93 f6c6a1 fee0b9',
    'tea':'47222a 633024 8a4828 ae6838 d9904a',
    'strap':'321723 53271e 773925 97532e b97b45',
    'bark':'24131b 3d1d1d 55281d 773829 a56537',
    'clove':'261621 3d2023 5c362c 754736 996245',
    'honey':'663026 a65c2d d58b40 f2b957 ffdf8b',
    'cloudlet':'614558 815c6d b18481 d8aba0 f3d7b9',
    'closed':'311627 542330 803138 a84a46 dd7963',
    'laugh':'320c18 44131f 5d1724 8a2c33 b74a4b',
    'tongue':'972d3b c43b4c e95e62 f88378 ffad83',
    'sole':'100e17 241620 341f28 563330 754a41',
}


def weave(ink,x,y,w,h):
    # Connected horizontal folds and narrow rolls of reflected light.
    v=3 if w<4 or h<3 else (2,3,3,2,2,2,2,3,2,2)[10*x//w]
    if y==0:v+=1
    if y==h-1 and h>2:v-=1
    if w*h>32:
        if x==w-1:v-=1
        if (x+y//3+3*(x//2))%13==4:v+=1
        if (y//2+7*x+5*(y//5))%23==3:v-=1
    return ink,max(0,min(4,v))


def flesh(ink,x,y,w,h):
    return ink, 3 if x>0 and (y<h-1 or h<4) else 2


def briar(ink,x,y,w,h):
    v=2+(x*4//w in (1,2))+(y==0)-(y==h-1)
    return ink,v


def chart(a,name,rows,inks):
    """Pixel embroidery on a chosen chart. Dots use the material below."""
    assert all(len(row)==len(rows[0]) for row in rows),name
    def stitch(x,y):
        cell=rows[y][x]
        return None if cell=='.' else inks[cell]
    return a.rig.texture(name,len(rows[0]),len(rows),stitch)


def line(a,mat,points,w,d=None,lap=.09):
    for u,v in zip(points,points[1:]):
        strip(a,mat,u,v,w,w if d is None else d,lap=lap)


def disc(a,mat,x,y,z,w,h,d=None,**kw):
    d=w if d is None else d
    bevel(a,mat,x,y,z,w,h,d,corner=.292,**kw)


def ring(a,mat,x,y,z,r,w,d=None,n=8,start=0,stop=360):
    line(a,mat,[arc(x,y,r,start+(stop-start)*i/n,z) for i in range(n+1)],w,d,w*.19)


def medallion(a,x,y,z,r,mat='honey',tip='chalk',n=6):
    for j in range(n):
        v=arc(x,y,r*(1 if j%2==0 else .81),j*360/n,z)
        strip(a,mat,(x,y,z),v,.52*r,.28*r,end=(.17*r,.24*r))
    bevel(a,tip,x,y,z-.146*r,.67*r,.68*r,.36*r,rz=45)


def purse(a,x,y,z,w,h=None,cloth='strap',flap='tea',angle=0):
    h=h or w*.89
    d=w*.471
    kw=dict(rz=angle,pivot=(x,y,z))
    bevel(a,cloth,x,y,z,w,h,d,**kw)
    bevel(a,flap,x,y+.217*h,z-.12*d,w*1.042,h*.519,d*1.091,**kw)
    bevel(a,'bark',x,y-.019*h,z-.646*d,.232*w,.62*h,.26*d,**kw)
    bevel(a,'honey',x,y-.072*h,z-.802*d,.177*w,.202*h,.16*d,**kw)
    for s in (-1,1):
        a.box('honey',x+.384*w*s,y+.116*h,z-.699*d,.086*w,.091*h,.11*d,**kw)


def buckle(a,x,y,z,w,h=None,colour='honey',leather='bark'):
    h=h or w*.89
    bevel(a,colour,x,y,z,w,h,.487,corner=.27)
    bevel(a,leather,x,y,z-.241,w*.662,h*.651,.164)
    bevel(a,colour,x+w*.179,y,z-.348,w*.432,h*.146,.16)


def mount(a,mat,x,y,z,r,d,**kw):
    """A round end facing the viewer."""
    disc(a,mat,x,y,z,r*2,d,rx=90,**kw)


def roll(a,x,y,z,w,r,cloth,strap='belt'):
    disc(a,cloth,x,y,z,2*r,w,rz=90)
    for s in (-1,1):
        disc(a,strap,x+w*.302*s,y,z,2.17*r,w*.091,rz=90)
        disc(a,'tea',x+w*.5*s,y,z,r*1.424,.28,rz=90)
        disc(a,cloth,x+(w*.5+.14)*s,y,z,r*1.044,.23,rz=90)
        disc(a,'clove',x+(w*.5+.259)*s,y,z,r*.437,.16,rz=90)


def flare(a,mat,y,w,d,top,waist,depth,z=0,slope=0,**kw):
    cut(a,mat,R(y,w,d,min(w,d)*.20,0,z,slope),
        R(top,waist,depth,min(waist,depth)*.187,0,.04),**kw)


class Actor(Person):
    """The clavicle, knee spread and arm lengths follow the individual.
    Working equipment and the carried cloth all inherit the same gait.
    """
    def __init__(self,role,tone,hair,shoulder,hips,stance,*,dyes=None,variant=0,lead=.65,
                 length=9.88,mass=1,turn=11,heel=1.46,weight=0):
        self.v=variant
        self.role=role+('_'+str(variant) if variant else '')
        self.skin=tone
        self.hair_color=hair
        self.motion=[]
        self.x=shoulder
        self.width=shoulder/4.84
        self.hips=hips
        self.turn=turn
        self.mass=mass
        self.stance=stance
        self.lead=lead
        self.heel=heel
        self.weight=weight
        self.wrist=22.14-length
        self.elbow=22.14-length*.506
        bank={**SWATCH,**LINEN,'skin':SKINS[tone],**(dyes or {})}
        self.rig=r=Rig('folk/'+self.role,bank,{})
        for mat in bank:r.skin.brushes[mat]=weave
        r.skin.brushes['skin']=flesh
        r.skin.brushes[hair]=briar
        self.body=b=r.root.joint('body',0,12.47,0)
        self.head=h=b.joint('head',0,23.93,0)
        self.face=h.joint('fine_face',0,23.93,0)
        self.mouth=h.joint('mouth',0,25.14,-3.16)
        self.lids=h.joint('blink',0,28.61,-3.39)
        self.hair=h.joint('fine_locks',0,29,0)
        self.trim=b.joint('fine_trim',0,14,0)
        self.skirt=b.joint('hem',0,14.26,0)
        self.pack=b.joint('pack',0,19.6,2.45)
        self.cape=b.joint('cape',0,22.28,2.51)
        self.legs,self.shins,self.feet={},{},{}
        self.arms,self.fore,self.grip={},{},{}
        for s,side in SIDES:
            x=s*hips
            self.legs[s]=r.root.joint('leg_'+side,x,12.59,0)
            self.shins[s]=self.legs[s].joint('shin_'+side,x,6.91,0)
            self.feet[s]=self.shins[s].joint('foot_'+side,x,heel,0)
            x=s*shoulder
            self.arms[s]=b.joint('arm_'+side,x,22.14,0)
            self.fore[s]=self.arms[s].joint('fore_'+side,x,self.elbow,0)
            self.grip[s]=self.fore[s].joint('grip_'+side,0,0,0)

    def seat(self):
        for s,side in SIDES:
            assert self.grip[s].point==(0,0,0)
            self.grip[s].translate(self.x*s,self.wrist,0)

    def vest(self,cloth,waist,chest,depth,*,hip=None,neck='skin',belly=0,front=None):
        hip=hip or waist*1.21
        a=self.body
        def r(y,w,d,z=0):return R(y,w,d,d*.218,0,z)
        bands(a,cloth,r(11.52,hip,depth*.98),r(14.94,waist,depth*.901,-.08),
              r(17.81,(waist+chest)*.496+belly,depth*.991+belly*.5,-.24*belly),
              r(20.72,chest,depth,-.21),r(22.18,chest*.981,depth*.908),
              r(23.29,chest*.737,depth*.747))
        disc(a,neck,0,23.581,0,2.636*self.mass,2.93,2.522*self.mass)
        if front:
            cut(a,front,R(15.483,waist*.614,.253,.061,0,-depth*.477),
                R(21.872,chest*.687,.338,.077,0,-depth*.528-.186))

    def belt(self,mat,y,w,d,h=1.38,bow='honey',x=0):
        bevel(self.body,mat,0,y,-.037,w,h,d,corner=.214)
        if bow:buckle(self.body,x,y,-d*.5-.167,2.16*self.mass,h*1.23,bow)

    def sleeve(self,s,cloth,*,under='skin',edge=None,rolled=False,tip=None,cuff=None,size=1,armour=False):
        """Follow the upper arm and forearm independently, overlapping
        them just at the elbow so a deeply folded arm stays closed."""
        x=s*self.x
        u=self.arms[s]
        v=self.fore[s]
        e=self.elbow
        h=self.wrist
        k=size*self.mass
        def r(y,w,d=1,z=0):return R(y,k*w,k*w*d,k*w*.206,x,z)
        bands(u,cloth,r(e-.747,2.19,1.065),r(e+.718,2.368,1.071),r(20.86,2.974,1.148),
              r(22.44,2.843,1.088),r(23.112,1.962))
        disc(u,cloth,x,e,.046,2.414*k,1.936*k,2.62*k)
        if rolled:
            for j in range(2):
                bevel(u,edge or cloth,x,e+.691+j*.746,-.04,
                      k*(3.037+j*.137),.98,k*(3.216+j*.217),rz=s*(j*10-8))
        elif edge:
            bevel(u,edge,x,e+.762,0,k*2.773,.56,k*3.009,rz=s*6)
        cut(v,under,r(h-.178,1.64),r(e+.592,2.29,1.041))
        if tip:
            bands(v,tip,r(h+.61,2.757),r(e-1.573,2.526),r(e+.622,2.752))
            bevel(v,edge or tip,x,h+.677,0,k*2.917,.573,k*2.956)
        if cuff:
            bevel(v,cuff,x,h+1.494,0,k*2.294,1.741,k*2.339)
            bevel(v,'strap',x,h+.701,0,k*2.388,.429,k*2.45)
            if armour:
                bevel(v,'honey',x,h+1.276,-k*1.123,.627,.594,.41,rz=45)

    def hand(self,s,mat='skin',style='grasp',size=1):
        """A bent index and thumb wrap each haft. Open palms have
        separate fingers and space for a small offering or a cup."""
        hand=self.grip[s]
        k=size*self.mass
        if style=='palm':
            bevel(hand,mat,0,-.103,0,1.963*k,.989*k,2.174*k)
            for j in range(4):
                x=(.68-.446*j)*k
                strip(hand,mat,(x,.004,-.721*k),(x*1.292,.288*k,(-1.679-.16*(j%3))*k),
                      .522*k,.539*k,end=(.397*k,.422*k),lap=.173)
            strip(hand,mat,(-s*.663*k,0,-.11),(-s*1.423*k,.61*k,-.746*k),.564*k,.657*k)
        elif style=='flat':
            bevel(hand,mat,0,0,0,1.812*k,1.963*k,.939*k)
            for j in range(4):
                x=(.67-.446*j)*k
                strip(hand,mat,(x,-.732*k,.006),(x*1.156,(-1.588-.167*(j%3))*k,-.122),
                      .483*k,.559*k,end=(.37*k,.398*k),lap=.196)
            strip(hand,mat,(-s*.65*k,.212,-.102),(-s*1.187*k,-.756*k,-.53*k),.551*k,.616*k)
        else:
            bevel(hand,mat,0,0,.298*k,1.928*k,1.961*k,1.41*k)
            for j in range(4):
                y=(.721-.48*j)*k
                strip(hand,mat,(s*.699*k,y,.151*k),
                      (s*(.783-.047*j)*k,y-.072*k,-.83*k),.584*k,.527*k,lap=.218)
                strip(hand,mat,(s*(.783-.047*j)*k,y-.071*k,-.799*k),
                      (-s*(.571+.108*(j%2))*k,y-.141*k,-1.053*k),.463*k,.521*k,lap=.173)
            strip(hand,mat,(-s*.79*k,.841*k,.192*k),(-s*1.015*k,.25*k,-.693*k),.643*k,.76*k)
            strip(hand,mat,(-s*1.012*k,.25*k,-.68*k),(-s*.368*k,-.027*k,-1.112*k),.56*k,.638*k)
        return hand

    def trousers(self,pants,stock='clove',shoe='clove',*,boot=False,flare=1,sandals=False,wrap='strap'):
        k=self.mass
        for s,side in SIDES:
            a=self.legs[s]
            x=s*self.hips
            def r(y,w,d=1,z=0):return R(y,w*k,d*w*k,.212*w*k,x,z)
            bands(a,pants,r(6.313,2.92*flare),r(7.838,3.34*flare,1.111),
                  r(11.531,3.357,1.234),r(13.717,3.146,1.149))
            b=self.shins[s]
            bands(b,stock,r(1.12,2.09),r(4.959,2.746),r(7.362,2.819))
            bands(b,shoe if boot else pants,r(4.872 if boot else 5.448,2.718*flare),
                  r(5.704,3.273*flare,1.168),r(7.244,3.328*flare))
            if boot:
                bevel(b,shoe,x,3.64,-.024,3.038*k,3.622,3.166*k)
                bevel(b,wrap,x,5.104,0,3.651*k,.887,3.624*k,rz=s*4)
                bevel(b,wrap,x,2.411,0,3.209*k,.58,3.329*k,rz=s*8)
            else:
                bevel(b,wrap,x,4.918,0,2.894*k,.696,2.882*k,rz=-s*6)
            f=self.feet[s]
            def foot(y,w,d,z):return R(y,w*k,d*k,w*k*.19,x,z*k)
            bands(f,'sole',foot(0,3.577,4.739,-.59),foot(.541,3.611,4.763,-.61))
            if sandals:
                disc(f,shoe,x,.733,-.588*k,3.58*k,.419,4.74*k)
                cut(f,stock,foot(.808,3.047,4.008,-.574),foot(1.609,2.58,3.016,-.372))
                for j in (-1,1):
                    strip(f,wrap,(x+j*1.451*k,1.111,-.881*k),
                          (x,1.729,-2.168*k),.482*k,.541*k)
            else:
                bands(f,shoe,foot(.479,3.53,4.753,-.599),foot(1.181,3.49,4.636,-.563),
                      foot(1.812,2.908,3.358,-.234),foot(2.341,2.713,2.813,.028))
                bevel(f,wrap,x,1.881,-.38,2.914*k,.563,3.394*k,rx=-12)
