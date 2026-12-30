"""Fine carving shared by the school outfits. Each face chart is
constructed from silk, leather and metal ramps in the suit's own atlas.
"""
from math import cos, sin, pi
from carving import bevel, bands, cut, ring as R, strip
from master_measures import chart, colours, shoe, hand
from master_tailor import gem
S=(-1,1)


class Loom:
    """An embroidery frame in texels. Work from the dark under-thread
    toward the surface. A diagonal border follows the actual hem."""
    def __init__(self,p,name,w,h,mat,tone=2,fold=7):
        def silk(x,y):
            v=tone
            if fold:
                x=(x+y//(fold+4))%fold
                if x==0:v=max(0,v-1)
                if x==2:v=min(4,v+1)
            return mat,v
        self.w,self.h=w,h
        self.stitches=[[silk(x,y) for x in range(w)] for y in range(h)]
        p.r.texture(name,w,h,lambda x,y:self.stitches[y][x])

    def dot(self,mat,x,y,value=3,r=0):
        for j in range(-r,r+1):
            for i in range(-r,r+1):
                if i*i+j*j>r*r+.15:continue
                a,b=round(x)+i,round(y)+j
                if 0<=a<self.w and 0<=b<self.h:self.stitches[b][a]=mat,value

    def line(self,mat,*nodes,v=3,r=0):
        for (x,y),(u,z) in zip(nodes,nodes[1:]):
            n=1+round(max(abs(u-x),abs(z-y))*2)
            for i in range(n+1):self.dot(mat,x+(u-x)*i/n,y+(z-y)*i/n,v,r)
        return self

    def outline(self,mat,n=1,v=3,top=False):
        w,h=self.w-1,self.h-1
        for i in range(n):
            self.line(mat,(i,0),(i,h-i),(w-i,h-i),(w-i,0),v=v)
            if top:self.line(mat,(i,i),(w-i,i),v=v)
        return self

    def arc(self,mat,x,y,rx,ry,start=0,end=360,v=3,r=0):
        n=max(8,round(abs(end-start)*max(rx,ry)/37))
        self.line(mat,*[(x+rx*cos(a*pi/180),y+ry*sin(a*pi/180))
                        for a in (start+(end-start)*i/n for i in range(n+1))],v=v,r=r)
        return self

    def fill(self,mat,*poly,v=3):
        for y in range(self.h):
            spans=[]
            for (x0,y0),(x1,y1) in zip(poly,poly[1:]+poly[:1]):
                if (y0<=y<y1) or (y1<=y<y0):
                    spans.append(x0+(x1-x0)*(y-y0)/(y1-y0))
            spans.sort()
            for i,j in zip(spans[::2],spans[1::2]):
                self.line(mat,(i,y),(j,y),v=v)
        return self


# Lid opening, iris width, outer lift, upper lash thickness, brow rise.
# The dawn teacher smiles with closed eyes. Iron, Hollow and Venom
# have their own helmet, recess and mask respectively.
LOOK={
    'ember':(.308,.316,.098,.093,.348),
    'tide':(.397,.384,.071,.079,.468),
    'stone':(.298,.311,.115,.123,.326),
    'gale':(.359,.351,.073,.089,.426),
    'rime':(.326,.427,.068,.096,.388),
    'thunder':(.281,.292,.138,.112,.304),
    'verdant':(.5,.481,-.033,.079,.549),
    'starlit':(.489,.436,-.016,.081,.541),
    'hourglass':(.304,.316,.021,.093,.352),
    'crimson':(.311,.338,.142,.098,.351),
    'dune':(.364,.397,.082,.105,.414),
    'echo':(.473,.469,.064,.071,.534),
}


def eyelids(p,s,x,y,z,width,gaze=0):
    h=p.head
    high,span,lift,lash,_=LOOK[p.school]
    start=len(h.boxes)
    dx=lift*s
    u=x+gaze-s*.032
    v=y+.012
    # Taper the white toward the lower lid. Keep it just inside
    # the lashes and let the upper arc obscure the top of the iris.
    cut(h,'tooth',R(y-high*.43,width*.74,.101,.034,x-s*.018,z-.038,dx*.233),
        R(y+high*.438,width,.121,.033,x,z-.041,dx))
    cut(h,p.eye,R(v-high*.445,span*.744,.072,.024,u,z-.116,dx*.201),
        R(v+high*.417,span,.083,.026,u,z-.117,dx*.544))
    h.box('pupil',u,v+high*.062,z-.169,span*.456,high*.673,.058)
    h.box(p.eye,u,v-high*.349,z-.174,span*.594,high*.156,.047)
    h.box('glint',u-.079,v+.072,z-.216,.113,.112,.051)
    if p.school in ('echo','verdant','starlit','tide'):
        h.box('glint',u+.074,v-.082,z-.204,.054,.055,.033)
    inx=x-s*width*.547
    out=x+s*width*.506
    ridge=y+.479*high
    strip(h,'raven',(inx,ridge-lift*.537-.023,z-.156),
          (x+s*.085,ridge+.059,z-.206),.067,.108,end=(lash+.026,.109))
    strip(h,'raven',(x+s*.064,ridge+.059,z-.207),
          (out,ridge+lift*.432,z-.154),lash+.031,.101,end=(lash,.081))
    if p.school in ('crimson','verdant','rime','gale','starlit','echo'):
        strip(h,'raven',(out-s*.092,ridge+.032,z-.173),
              (out+s*.137,ridge+lift*.517+.123,z-.142),lash,.093,end=(.031,.045))
    p.eyes(*h.boxes[start:])
    h.box('raven',x,y-.068,z-.109,width*.96,.102,.109,rz=-s*8)
    p.lids(h.boxes[-1])


def cheeks(p,y=1.89,eye=.79,brows=.16,bend=8,mouth=0,*,jaw=.5,covered=False,old=False,
           blush=False,ear=True,gaze=0,smile=0,shade='skin',arch=0):
    """Short facet rows at the jaw, with separate socket, lip and brow
    profiles. The cheek planes share the temple's front light."""
    pupils={
        'stone':'6a2c13 b76717 eb8c28 ffc052 ffe590',
        'rime':'122142 1e4483 2c84c0 5dc7ff b8f5ff',
        'crimson':'6e0e2a 9e0e34 c92042 f04247 ff7969',
        'dune':'2f1820 4e2924 734235 9c6949 c39463',
        'echo':'233558 2f6095 3098ca 49d4ef 9ef9ff',
        'verdant':'452418 672f1f b15d24 e89628 ffd27c',
        'thunder':'4f251a 743320 ab5a21 cd8221 f1bb54',
        'starlit':'1f1634 272453 274694 4281c8 8bbbed',
        'hourglass':'1d1012 3e2525 5a332b 6d4134 9e6951',
        'tide':'23333c 274853 3a806e 469d89 69cdb2',
        'gale':'352019 483123 825330 b08545 c59651'}
    if p.school in pupils:
        colours(p,{'iris_paint':pupils[p.school]})
        p.eye='iris_paint'
    h=p.head
    w=p.hx
    nose=-1.486
    if shade=='skin':
        top='2333333333333332' if p.school=='rime' else '2222222222222222'
        edge='2333333333333332' if p.school=='rime' else '2233333333333322'
        chart(p,'cheeks',shade,[
            top,top,edge,'2333333333333332',
            '2333333343333332','2333333343333332','3333333333333333','3333333333333333',
            '3333333333333333','3333333333333333','3333333333333333','3333333333333333',
            '3333333333333333','2333333333333332','2333333333333332',edge])
    # A heavier lower jaw on the two smiths, a smaller turning
    # plane at the lip on the younger teachers, and a deeper oval
    # on the winter coat. Keep the neck anchor below the chin.
    plane,base,depth={
        'rime':(.644,.623,2.395),'starlit':(.821,.52,2.539),
        'echo':(.807,.47,2.43),'crimson':(.747,.472,2.48),
        'verdant':(.841,.52,2.473),'thunder':(.902,.587,2.7),
        'gale':(.803,.476,2.586),'tide':(.887,.524,2.61)
    }.get(p.school,(.865,.588,2.594))
    low=R(.015,w*jaw,1.984,.348,0,-.243)
    cheek=R(base,w*plane,depth,.346,0,-1.431+depth*.5)
    crest=R(1.258,w,2.894,.342,0,-.05)
    cut(h,shade,low,cheek)
    cut(h,shade,cheek,crest,north='cheeks' if shade=='skin' else shade)
    cut(h,shade,R(1.258,w,2.894,.342,0,-.05),R(y+1.71,w*1.047,3.077,.392),
        north='cheeks' if shade=='skin' else shade)
    for s in S:
        x=s*w*.226
        if ear:
            bevel(h,shade,s*w*.499,1.32,-.21,.452,.665,.724,rz=-s*11)
            h.box('lip',s*w*.521,1.367,-.542,.236,.346,.103)
            h.box(shade,s*w*.521,1.253,-.601,.208,.211,.077)
        if p.school!='dawn':
            rise=y+LOOK[p.school][4]+s*arch
            # Feathered outer tip and a heavier inner edge on the
            # stern brows. Softer faces lift over the pupil.
            angle=sin(bend*pi/180)
            mid=x+s*.139
            arc=.104 if p.school in ('echo','verdant','starlit') else .047
            strip(h,p.hair,(x-s*.398,rise-.337*angle,nose-.147),
                (mid,rise+.19*angle+arc,nose-.163),brows,.138,end=(brows*.829,.136))
            strip(h,p.hair,(mid,rise+.19*angle+arc,nose-.163),
                (x+s*.564,rise+.262*angle-.033,nose-.109),brows*.826,.121,end=(.031,.056))
        if old:
            h.box('seam',x+s*.373,y-.219,nose-.058,.231,.077,.071,rz=s*18)
            h.box('paper',x+s*.334,y-.311,nose-.079,.263,.081,.102,rz=s*8)
        if p.school=='dawn':
            strip(h,'raven',(x-s*.019,y+.052,nose-.137),(x+s*.428,y-.058,nose-.088),.093,.118,end=(.051,.092))
            strip(h,'raven',(x-s*.027,y+.052,nose-.139),(x-s*.388,y-.034,nose-.103),.094,.119,end=(.043,.081))
            p.eyes(*h.boxes[-2:])
            h.box('raven',x,y-.09,nose-.129,.862,.096,.114,rz=-s*9)
            p.lids(h.boxes[-1])
        else:
            eyelids(p,s,x,y,nose-.061,eye,gaze)
        if blush:
            h.box('blossom',x+s*.171,y-.336,nose-.069,.274,.088,.056,rz=s*9)
        if not covered:
            outer=.407 if p.school=='echo' else .436 if smile<0 else .564
            strip(h,'lip',(x*.197,.726+mouth,nose-.038),
                  (s*outer,.734+mouth+smile*.0093,nose+.031),
                  .068,.106,end=(.042,.073))
    if not covered:
        if p.school not in ('starlit','tide','echo','crimson','verdant'):
            size=(.146,.115) if p.school=='rime' else (.203,.173)
            strip(h,shade,(.049,1.16,nose-(.127 if p.school=='rime' else .159)),(-.013,1.382,nose-.019),
                  *size,end=(.14,.151))
        h.box('lip',.009,.721+mouth,nose-.041,.361,.079,.081)
        if smile>9 and p.school!='echo':
            h.box('tooth',.031,.779+mouth,nose-.081,.653,.068,.071,rz=4)


def cap(p,material=None,w=3.68,high=4.48):
    h=p.head
    ink=material or p.hair
    bands(h,ink,R(.55,w*.71,1.28,.347,0,.852),R(2.883,w,2.133,.481,0,.829),
          R(high-.48,w*.935,2.39,.562,0,.579))
    bands(h,ink,R(2.61,w*.968,3.329,.56),R(high-.79,w,3.48,.54),R(high,w*.72,2.591,.483))
    for s in S:
        cut(h,ink,R(1.741,.463,1.263,.129,s*(p.hx/2),-.756),
            R(3.381,.827,2.52,.224,s*(w*.404),-.539))


def pendant(a,x,y,z,n,mat,metal,w=.53):
    bevel(a,metal,x,y-n*.5,z,.177,n,.173)
    bevel(a,metal,x,y-n,z,w*1.23,.51,w*1.17)
    cut(a,mat,R(y-n-2.169,w*1.36,w,.14,x,z-.21),R(y-n-.18,w*.76,w*.73,.112,x,z))
    for s in S:
        a.box(mat,x+s*w*.29,y-n-1.299,z-w*.55,.129,2.064,.194,rz=s*3)


def torso(p,mat,skin='skin',*,depth=2.803,armhole=.0,collar=.0,waist=None,bust=0):
    """Wrap the turn between chest and hips with overlapping layers.
    The body is tapered at the sash and chamfered under both arms."""
    m=p.measure
    w=m.waist
    b=m.chest
    r=m.high
    base=waist or mat
    cut(p.torso,base,R(-.147,m.socket*2+.66,depth,.58),R(m.sash,w,depth*.894,.48))
    cut(p.torso,base,R(m.sash,w,depth*.894,.48),R(4.54,w*1.04,depth*.945,.56))
    bands(p.chest,mat,R(-.61,w*.948,depth*.901,.473),R(r*.388,b*.944,depth,.558),
          R(r*.703,b,depth+bust,.561,0,-bust*.39),R(r+.21,b-.12,depth*.867,.615),
          R(r+.63,b*.684,depth*.69,.48))
    h=p.chest
    if skin:
        cut(h,skin,R(r+.17,b*.442,depth*.564,.314,0,-.064),R(m.neck+.659,1.249,1.371,.347))
        if armhole:
            for s in S:
                strip(h,skin,(s*b*.269,r-.043,0),(s*m.span,r,0),armhole,armhole)
    if collar:
        cut(h,mat,R(m.neck-collar,1.681,1.811,.333),
            R(m.neck+.026,1.729,1.968,.334))
    return m


def belt(p,body,edge,h=1.32,depth=2.82,width=None):
    w=width or p.waist+.32
    y=p.measure.sash
    bevel(p.hips,body,0,y,0,w,h,depth,.174)
    for s in S:bevel(p.hips,edge,0,y+s*(.5*h-.078),0,w+.041,.159,depth+.043,.177)


def limb(p,a,f,b,s,sleeve='skin',fore='skin',glove='skin',*,size=1,tip=None,curve=.37):
    m=p.measure
    r=size
    bands(a,sleeve,R(-m.upper-.342,1.04*r,1.142*r,.251*r),
          R(-m.upper*.73,1.21*r,1.246*r,.289*r),R(-1.13,1.334*r,1.462*r,.324*r),
          R(.14,1.504*r,1.56*r,.36*r),R(.721,1.011*r,1.253*r,.291*r))
    bands(f,fore,R(.64-m.reach,.877*r,.913*r,.174*r),R(-m.reach*.407,1.169*r,1.264*r,.298*r),
          R(-.618,1.324*r,1.23*r,.246*r),R(.309,1.063*r,1.174*r,.247*r))
    hand(p,b,s,glove,tip=tip,curve=curve)


def stockings(p,a,b,c,s,pants,boot,leather,sole,*,size=1,welt=None):
    m=p.measure
    r=size
    bands(a,pants,R(-m.thigh-.43,1.31*r,1.541*r,.335*r),R(-m.thigh*.743,1.623*r,1.96*r,.384*r),
          R(-2.337,1.98*r,2.219*r,.426*r),R(1.131,2.193*r,2.354*r,.538*r))
    bands(b,boot,R(-m.calf-.29,1.066*r,1.102*r,.236*r),R(-m.calf*.73,1.263*r,1.36*r,.31*r),
          R(-m.calf*.316,1.679*r,1.876*r,.369*r),R(.441,1.348*r,1.61*r,.291*r))
    shoe(p,c,s,leather,sole,welt=welt)


def pleat(a,mat,m,s,x,y,z,width,extend,drop,*,motif=None,angle=0,depth=.391,side=.0,back=False):
    """A tapered front or back lap with its upper edge tucked into the sash."""
    options={}
    if motif:options['south' if back else 'north']=motif
    cut(a,mat,R(y-drop,width+extend,depth,.117,x+side*s,z+(.44 if back else -.44),angle*s),
        R(y,width,depth,.114,x,z),**options)


def pad(a,mat,edge,x,y,z,w,d,h,angle):
    bevel(a,mat,x,y,z,w,h,d,corner=.199,rz=angle)
    bevel(a,edge,x+sin(angle*pi/180)*h*.464,y-cos(angle*pi/180)*h*.464,z,
          w+.047,.186,d+.048,corner=.193,rz=angle)


def link(a,mat,x,y,z,r=1):
    a.hoop(mat,x,y,z,.496*r,.139*r,.182*r,n=9)


def tassel(a,metal,base,x,y,z,n,w=.48):
    bevel(a,metal,x,y,z,w*1.18,.39,w*1.13)
    cut(a,base,R(y-n,1.33*w,1.1*w,w*.277,x,z-.22),
        R(y-.138,.82*w,.891*w,.189*w,x,z))
    for s in S:a.box(base,x+.31*s*w,y-n*.54,z-.58*w,.111,n-.26,.172,rz=s*2)


def star(a,x,y,z,mat,core,r=1):
    for i in range(4):
        angle=i*pi*.5
        dx=sin(angle)*r
        dy=cos(angle)*r
        strip(a,mat,(x+dx*.16,y+dy*.16,z),(x+dx,y+dy,z),.317*r,.297*r,
              end=(.098*r,.081*r),lap=.009)
    gem(a,mat,core,x,y,z,r*.397)



def leaf(a,mat,vein,root,tip,w,t=.282):
    x,y,z=root
    u,v,k=tip
    mid=(x*.469+u*.531,y*.469+v*.531,z*.469+k*.531)
    strip(a,mat,root,mid,w*.173,t*.69,end=(w,t))
    strip(a,mat,mid,tip,w,t,end=(w*.081,t*.469),lap=.013)
    strip(a,vein,(x,y,z-.397*t),(u,v,k-.467*t),.073,.129,end=(.037,.052),lap=.011)
