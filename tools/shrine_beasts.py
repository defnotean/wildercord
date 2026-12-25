"""The four sacred beasts. The village and companion cats keep their
smaller, familiar models. The trial bodies use four different skeletons.
Coordinates are in model pixels. The shrine robes use custom tiles."""
from math import cos,sin,radians,pi
from rig_art import Rig,offset,ZERO,SIDES


FUR={
    'night':'090819 100d1b 1a1421 281e30 41364b',
    'pupil':'0b0717 180e1c 29182a 42263c 5c3e50',
    'tongue':'853349 a84457 d66170 f59992 ffc6ae',
    'ear':'7a3544 994858 c66d74 e6918e ffaea0',
    'snow':'b69275 dab48d f4d7b6 fdebd0 fff5e0',
    'silver':'4f4354 716678 998994 c9c3c7 e6e5ed',
    'glint':'8b8099 c5becb e4e6ed fbf4f1 fffff3',
    'gold':'72361b 9e501f d27d28 e9a844 ffd76c',
    'ring':'c36e09 d8851a ffb83a ffd369 fffca4',
    'light':'fff1bf fff5e9 ffffff'
}
YUKI={
    'shade':'1b101a 2b2029 39262a 51383a 725453',
    'coat':'2a1e25 473137 624744 825f51 b4846f',
    'pale':'473239 775851 a27a67 cf9e83 e3bda5',
    'ruff':'734945 a46c53 d4986b eab686 f7d7ac',
    'cord':'14151e 152323 21372e 425636 697148',
    'braid':'152324 283d30 535e39 757d4a 97a462',
    'eye':'3c6f22 69a932 88cc46 c6ea70 f1ffb3'
}
ODIE={
    'shade':'752318 98331a b64818 d76820 e99745',
    'coat':'802718 b54514 de6719 f79832 fbb653',
    'pale':'99401b d76920 e9903f fbb460 ffdb8a',
    'ruff':'ab5128 db7a32 f3a24e f7c179 ffd99d',
    'cord':'370e21 611325 942134 be3335 d34538',
    'braid':'722032 98233a be2c3a df4840 f76943',
    'eye':'9e3609 d9710d f99c20 ffc74b fff190'
}
FREYA={
    'shade':'292036 372941 49395a 59496e 76638f',
    'pupil':'170f23 2c1733 50354c 8a5973 a86c7a',
    'coat':'31263d 514465 69577c 856d92 a188b0',
    'pale':'594769 766885 9484a0 b2a1ba c7b3cc',
    'ruff':'756279 978098 b796a9 d3b1c0 f4d3df',
    'ear':'833c60 ac4e76 d7799d f497b4 ffcfd0',
    'cord':'61172e 9c2d52 c1456c df6386 f18193',
    'braid':'a13754 cf587b e87f9d fda9b6 ffd6d6',
    'eye':'2062bd 4f93d6 6eb9f9 8dddff cffaff'
}
KURO={
    'shade':'090614 120c18 1e1524 302339 41344c',
    'coat':'120d17 221728 302336 43324e 563e64',
    'pale':'181324 2b2038 3e3048 584064 715d7a',
    'ruff':'36243f 51354a 68425a 885570 a26877',
    'ear':'4e2438 71304d 933d59 ad4c63 cd6c7b',
    'cord':'230f2d 341438 531c51 742d6a 9e4887',
    'braid':'451142 602658 874378 ae6086 d986a4',
    'eye':'c45d04 e79012 f7bc26 ffd641 fff694'
}


def court(name,ramp):
    r=Rig('overhaul/'+name,{**FUR,**ramp},{'eye':'eyes','light':'eyes','ring':'glow'})
    def stripes(x,y):
        if y>=15:return 'ruff',2 if y<17 else 3
        t=(x-2*((y//3)%3)+y//5)%10
        if t<5-y//4:return 'shade',1+(x%5==0)
        if t==5-y//4:return 'pale',2
        return 'coat',1+(y<11)+(x%4<2)
    def silk(x,y):
        if y in (0,15) or x in (0,11):return 'gold',2+(x+y)%2
        if x in (1,10) or y in (1,14):return 'cord',1
        if (y+3+x//3*2)%12==4:return 'gold',2
        if 4<x<8 and 6<y<10:return 'ring',3
        if (abs(x-6)==2 and abs(y-8)<2 or abs(y-8)==2 and abs(x-6)<2):
            return 'braid',4
        return 'cord',2+(x%4==0)
    r.texture('tabby',32,18,stripes)
    r.texture('silk',12,16,silk)
    return r


def tassel(j,name,p,mat='cord',h=5):
    b=j.joint(name,*p)
    b.beam('gold',p,offset(p,y=-1.48),1.94,1.94)
    b.box('ring',*offset(p,y=-1.33),2.11,.59,2.11)
    for i in range(5):
        x=(i%3)-1
        d=(i//3)-.5
        b.beam(mat if i%2==0 else 'braid',offset(p,x*.53,-1.54,d*.68),
               offset(p,x*1.29,-h-1.35-abs(x)*.36,d*2),.95,1.1)
    return b


def face(skull,z,y,kind):
    """Sculpt the mask around the nose. Narrow pupils and distinct cheek and
    eye shapes keep the faces readable when the glamour fades in combat."""
    r=skull.rig
    long=kind in ('yuki','odie')
    sleek=kind=='kuro'
    rounder=kind=='freya'
    warm=kind=='odie'
    mask='pale' if rounder else 'shade' if sleek else 'snow'
    width=20 if warm else 18 if rounder else 16
    skull.box('coat',0,y,z+6,width,12 if sleek else 13,12)
    skull.box('coat',0,y+5.41,z+6,width-3.31,5,10.7,rx=8)
    skull.box('coat',0,y-3.72,z+4,width+1.21,6.26,7,rx=-9)
    skull.box(mask,0,y-6,z+2.91,width*.68,4,6,rx=6)
    chin=skull.joint('chin',0,y-4,z+3.94)
    chin.box('tongue' if not sleek else 'night',0,y-5,z-.46,5.64,2,3.57)
    chin.box(mask,0,y-6.23,z-.18,6.41,2.5,4.42)
    if kind=='yuki':
        skull.beam('snow',(0,y-1,z-1.23),(0,y+7.69,z+1.47),2.77,2.12)
    elif kind=='odie':
        skull.box('pale',0,y+1.07,z+.1,4.33,5.33,2)
    skull.box(mask,0,y-2,z-.58,4.41,4.04,3.7,rx=-13)
    for s,n in SIDES:
        x=s*4.19
        ear=skull.joint('ear_'+n,s*6.13,y+5.1,z+5)
        for i in range(5):
            if i==2 and sleek and s==-1:
                ear.box('shade',s*7.48,y+9.03,z+4.97,2.32,2.09,2.21)
                continue
            h=(1.71 if sleek else 1.51)*i
            b=7.06-i*1.46
            a=s*(6.41+i*.59)
            ear.box('shade' if not rounder else 'coat',a,y+5.6+h,z+4.1+i*.36,b,2.48,4-i*.42,rz=-s*11)
            if i<4:
                ear.box('ear',a-s*.11,y+5.22+h,z+2.14+i*.55,b-1.94,2.36,.8,rz=-s*11)
        if long or rounder:
            for i in range(2):
                ear.beam('snow' if long else 'ruff',(s*5.7,y+5.1+i,z+3.17),
                         (s*(10.96-i),y+5.71+2.25*i,z+1.76),1.49,1.69)
        if long:
            for i in range(3):
                skull.beam('shade',(s*(2.05+i*2),y+6.76-i*.54,z+.31),
                           (s*(1.6+i*1.73),y+3.48+i*.65,z-.51),1.36,1.33)
        elif rounder:
            skull.box('pale',s*6,y-2.55,z-.22,6.22,4.68,2,ry=-s*18,rz=s*13)
        if warm:
            # Lifted corners on a sleepy cat. Small fleck of amber under the lid.
            skull.box('eye',x,y+.44,z-.78,3.47,.48,.71)
            skull.path('night',[(s*1.92,y+.21,z-1.19),(x,y+1.28,z-1.52),(s*6.21,y+1.32,z-1.12),
                                (s*7.62,y+.62,z-.62)],1.11,.91)
        else:
            tilt=29 if sleek else 18 if long else 12
            ey=2.71 if sleek else 3.16 if long else 4.47
            skull.box('night',x,y+.9,z-.31,5.81,ey+1.49,1.35,rz=s*tilt)
            skull.box('eye',x,y+.73,z-1.09,4.64,ey,.74,rz=s*tilt)
            skull.beam('night',(s*1.69,y+ey*.43,z-1.49),
                       (s*7.88,y+ey*.44+(3.03 if sleek else 1.56),z-.87),1.07,1.2)
            skull.box('night',s*3.9,y+.91,z-1.53,1.12 if not rounder else 1.55,ey*1.03,.77)
            skull.box('light',s*4.64,y+1.51,z-1.92,.81,.83,.54)
            if rounder:
                skull.box('glint',s*3.08,y-.24,z-1.53,.81,.66,.33)
        skull.box(mask,s*1.93,y-3.56,z-.84,4.38,3.36,3.77,rz=-s*10)
        skull.beam('pupil',(0,y-4,z-2.94),(s*2.47,y-5.07,z-2.73),.36,.35)
        for i in range(3):
            a=s*(3.11+i*.18),y-3.02-i*.53,z-2.52
            b=s*(8.98+i),y-2.62-1.33*i,z-3.72+i*.36
            d=s*(15-i*.96),y-2.18-i*2.84,z-3.62+i*.44
            skull.path('silver' if sleek else 'snow',[a,b,d],.23,.23)
        if long:
            for i in range(3):
                p=s*6.1,y+3.28-i*3.01,z+3
                q=s*(11.47+i*1.4),y+4.5-i*4.11,z+1.87+i*.64
                skull.beam('shade' if i==0 else 'coat',p,q,4.32,5.42)
                skull.beam('pale' if i!=1 else 'shade',offset(q,-s*2,.84,-1),offset(q,s*1.33,1.45,0),1.81,3.22)
        if long:
            # Tear the squared outline into cheek locks of different lengths.
            for i in range(4):
                base=(s*(6.62+.28*i),y+3.18-i*2.5,z+.57)
                end=(s*(11.3+i*1.13),y+4.11-i*3.28,z-.27+i*.29)
                tone=('pale','shade','ruff','pale')[i]
                skull.beam(tone,base,end,2.01,1.98)
                skull.beam(tone,offset(end,x=-s*.84,y=.14),offset(end,x=1.56*s,y=.59-.39*i),.83,1.11)
            if not warm:
                skull.beam('snow',(s*2.44,y-2.38,z-1.14),(s*7.81,y-3.45,z-1.91),1.8,1.7)
                skull.beam('ruff',(s*7.11,y-3.28,z-1.79),(s*10.13,y-5.17,z-1.32),1.27,1.3)
                skull.beam('snow',(s*4.1,y-5.34,z-1.22),(s*6.52,y-8.33,z-1.69),1.41,1.63)
                skull.beam('ruff',(s*1.88,y+5.83,z-.58),(s*4.62,y+4.22,z-.88),.86,.96)
    skull.box('pupil',0,y-2,z-2.64,2.49,1.29,1.22)
    skull.box('pupil' if sleek or rounder else 'tongue',0,y-1.71,z-2.92,2.34,1,.97)
    skull.box('pupil',0,y-3.37,z-2.85,.39,1.65,.37)


def paws(hips,chest,kind):
    # Origins and toes differ for each stance. Kuro reaches forward,
    # Yuki salutes, Odie flattens and Freya plants both paws together.
    for s,n in SIDES:
        front='arm_'+n
        rear='leg_'+n
        lift=6 if kind=='yuki' and s==-1 else 0
        w,h,d,dx,dz={
            'yuki':(5.7,15,-6,6.6,-10+s*2.7),
            'odie':(8.4,8,-5,5.4,-13-s*.64),
            'freya':(4.76,15,-5,3.1,-7.4),
            'kuro':(4.6,11,-6,6.5,-11+s*6.5)
        }[kind]
        shoulder=(5*s,h,d)
        wrist=(s*dx,4+lift,dz)
        j=chest.joint(front,*shoulder)
        palm=j.joint('toe_'+n,*wrist)
        suit='tabby' if kind in ('yuki','odie') else 'coat'
        j.beam('coat',shoulder,wrist,w,w*1.13,north=suit,west=suit,east=suit)
        if kind=='freya':
            j.box('silver',s*dx,5.3,dz,5.36,2.77,5.64)
            for y in (4.07,6.43):j.box('glint',s*dx,y,dz,5.51,.5,5.71)
            j.box('light',s*dx,5.26,dz-2.91,.77,.77,.58,rz=45)
        elif kind=='kuro':
            j.beam('shade',offset(shoulder,y=1,z=-.4),offset(wrist,y=3,z=.27),4.63,4.87)
        else:
            j.box('shade',s*dx,5.49+lift,dz+1,5.85,2.67,6,rx=31)
        toe_mat='snow' if kind in ('yuki','odie') else 'pale' if kind=='freya' else 'shade'
        x=s*dx
        palm.box(toe_mat,x,3.06+lift,dz-1.09,5.52,4.22,5.62,rx=12)
        for i in (-1,0,1):
            palm.box(toe_mat,x+i*1.85,1.81+lift,dz-3.34+abs(i)*.62,1.79,3.55,3.17,rx=4)
        px,hy,hz,tx,tz={
            'yuki':(5.62,16,9,7.71,12+s*2.7),
            'odie':(9,8,8,9,4+s),
            'freya':(6,8,4,7,3),
            'kuro':(5.34,16,10,6.46,17+s*4.48)
        }[kind]
        hip=hips.joint(rear,s*px,hy,hz)
        ankle=hip.joint('heel_'+n,s*tx,5,tz)
        hip.box('coat',s*px,hy-1,hz,8.74,11 if hy>10 else 9,11.28,rx=-13,east=suit,west=suit,north=suit)
        hip.beam('shade',(s*px,hy-3,hz-1),(s*tx,4,tz),4.73,6.2)
        ankle.box(toe_mat,s*tx,2.41,tz-1.64,5.96,4.51,7.72,rx=4)
        for i in range(3):
            ankle.box(toe_mat,s*tx+(i-1)*1.91,1.55,tz-4.55,1.86,3.01,2.72)


def tail(hips,kind,chain):
    piece=hips
    for i,(p,q) in enumerate(zip(chain,chain[1:])):
        piece=piece.joint('tail_'+str(i),*p)
        thick=kind in ('yuki','odie')
        w=(7.1+min(3,i)*.72 if thick else 4.56 if kind=='freya' else 2.91)
        w-=max(0,(i+3-len(chain)))*(1.79 if thick else .84)
        mat='coat' if not thick else 'shade' if i%3==0 else 'coat'
        if kind=='yuki' and i>4:mat='snow'
        piece.beam(mat,p,q,w,w,lap=w*.27)
        if thick:
            for s,n in SIDES:
                piece.beam('pale' if mat=='coat' else mat,offset(p,x=s*w*.39),
                           offset(q,x=s*(w*.54),y=1.04),w*.36,w*.62)
        if kind=='kuro' and i in (3,4,5):
            f=lambda t:tuple(a+(b-a)*t for a,b in zip(p,q))
            piece.beam('gold',f(.34),f(.72),w+.43,w+.43)
            piece.beam('ring',f(.45),f(.52),w+.61,w+.61)
    return len(chain)-1


def guardian_yuki():
    r=court('guardian_yuki',YUKI)
    hips=r.root.joint('hips',0,15,9)
    chest=hips.joint('chest',0,16,0)
    mane=chest.joint('mantle',0,21,-6)
    head=mane.joint('head',0,26,-11)
    hips.box('coat',0,15,6,16.56,13,20,north='tabby',east='tabby',west='tabby',up='tabby')
    chest.box('shade',0,17,-3,18,18,17,rx=15)
    mane.box('ruff',0,21,-8,19,14,14,rx=9)
    face(head,-17.8,26.41,'yuki')
    for s,n in SIDES:
        for i in range(4):
            x=s*(6.44+i*1.61)
            mane.beam('shade' if i%2 else 'coat',(x,26,-7+i*.33),
                      (x+s*2.84,16-i,-4),5.17,6.21)
            mane.beam('shade' if i%2 else 'pale',(x,26-i*2.21,-8),
                      (x+3*s,22-i*2.65,-8.77),2.76,3.66)
            mane.beam('snow' if i%2==0 else 'ruff',(s*(1+i*2.81),21,-11.46),
                      (s*(.37+i*2.77),12.5+i*.72,-12.63),3.9,4.15)
            mane.beam('snow',(s*(1+i*2.91),22-i*.42,-13.41),
                      (s*(.27+i*2.93),17+i*.21,-16.06),2.93,3.66)
        # Each braid alternates over and under the dark cord.
        path=[(0,13,-16),(5.8*s,15,-16.46),(10.8*s,17.81,-13.77),(13.31*s,19,-7)]
        mane.path('cord',path,2.91)
        for p,q in zip(path,path[1:]):
            for i in range(2):
                a,b=[tuple(x+(z-x)*k for x,z in zip(p,q)) for k in (i*.5,i*.5+.31)]
                mane.beam('braid',offset(a,y=.8,z=-1),offset(b,y=-.8,z=-1),1.52,1.54)
        paper=mane.joint('paper_'+n,s*4,14.38,-17.2)
        for i in range(3):
            paper.box('snow',s*4+.55*(i%2),13.29-i*1.99,-17.17-.33*i,2.27,2.29,.53,rz=41)
        if s==-1:tassel(mane,'cord_knot',(-13.71,19,-9.47),'braid',6)
    paws(hips,chest,'yuki')
    k=tail(hips,'yuki',[(0,15,14),(-5,17,20),(-12,22,21),(-15,28,20),
                       (-13,34,18),(-16,38,16),(-22,39,14),(-26,36,12)])
    shrine_moves(r,'yuki',k)
    return r


def guardian_odie():
    r=court('guardian_odie',ODIE)
    hips=r.root.joint('hips',0,11,8)
    chest=hips.joint('chest',0,10,1)
    mane=chest.joint('mantle',0,12,-6)
    head=mane.joint('head',0,16,-10)
    hips.box('coat',0,11.29,5,24.12,18.6,23,west='tabby',east='tabby',up='tabby',south='tabby')
    hips.box('coat',0,19,4,18,6.34,18,up='tabby')
    chest.box('pale',0,10,-4,24.6,14,14,west='tabby',east='tabby')
    chest.box('ruff',0,5,-6,20.71,9,13)
    mane.box('cord',0,10,-8,25,7,17,rx=13)
    face(head,-17.58,18.4,'odie')
    crown=head.joint('daybreak',0,25,-12)
    crown.box('gold',0,26.5,-13,8.33,4.85,3.32)
    crown.hoop('ring',0,25,-14.48,4.33,.91,1.31,n=8,start=0,stop=180)
    crown.box('eye',0,26.4,-14.98,4.61,2.89,1.21)
    for i in range(7):
        a=radians(i*26+12)
        p=(4.52*cos(a),25+4.52*sin(a),-12.65)
        q=(8.53*cos(a),25+8.53*sin(a),-12.65)
        crown.beam('gold',p,q,1.19,1.27)
        crown.box('ring',*q,1.06,1.06,1.17)
    for s,n in SIDES:
        mane.beam('cord',(0,8.2,-16.68),(s*12.22,12.07,-14),4.66,3.31)
        for i in range(3):
            x=s*(1.7+i*3.95)
            mane.box('gold',x,8.7+i*1.16,-18.3+i*.8,1.33,1.24,.63,rz=45)
            mane.beam('snow',(s*(5+i*2),14.87,-12.72),(s*(3+i*3.44),11.6,-14.65),3.19,3.6)
            hips.beam('shade',(s*10.73,18,2+i*4.47),(s*12,8,i*4.47),2.84,2.21)
            hips.beam('pale',(s*10.83,13,4+i*4.34),(s*14,7,3+i*4.34),2.56,3.46)
        strip=mane.joint('robe_'+n,-12,15,-8)
        x=-11.31+s*2.85
        strip.beam('cord',(x,12,-11.64),(x-.37,3,-13.39),5.58,2.21,north='silk')
        for j in (-1,0,1):
            strip.box('braid',x-.53+j*1.76,2.29,-13.47,1.28,3.36,1.47,rz=-j*6)
    paws(hips,chest,'odie')
    k=tail(hips,'odie',[(0,12,14),(-8,12,19),(-15,17,19),(-17,24,16),(-14,29,12),
                        (-8,30,9),(-4,28,8),(-3,24,9),(-7,23,9),(-10,25,9)])
    shrine_moves(r,'odie',k)
    return r


def guardian_freya():
    r=court('guardian_freya',FREYA)
    hips=r.root.joint('hips',0,9,5)
    chest=hips.joint('chest',0,11,2)
    mane=chest.joint('mantle',0,21,-3)
    head=mane.joint('head',0,25,-5)
    hips.box('shade',0,7.4,4.31,17.52,13.62,18.87)
    chest.box('coat',0,14,-1,14.71,15.81,13,rx=-8)
    chest.box('pale',0,15.4,-3,10.22,11,12,rx=-9)
    face(head,-12.15,28.12,'freya')
    # A flowering kanzashi that sways independently of the collar.
    sprig=head.joint('sakura',8,34,-7)
    for x,y,z,w in [(9.1,32,-11,1.07),(11.11,35.66,-9,.81),(6.28,35.33,-10,.63)]:
        for i in range(5):
            a=(i+.11)*2*pi/5
            sprig.box('braid',x+w*1.91*cos(a),y+w*1.91*sin(a),z,2.37*w,2.38*w,1.69*w,
                      rz=17+i*72)
        sprig.box('ring',x,y,z-1.02,w*1.67,w*1.67,w*1.12,rz=45)
    for i in range(2):
        x=10+i*1.74
        sprig.beam('gold',(x,32,-9.23),(x+.25,28-i,-8.71),.53)
        sprig.box('braid',x+.25,27.79-i,-8.71,1.26,1.62,1.5,rz=i*13)
    mane.box('cord',0,20,-2.51,16.14,3.39,14)
    for j in (-1,1):
        mane.box('braid',0,20+j*1.54,-2.5,16.33,.6,14.58)
        for i in range(2):
            x=j*(3.71+i*2.86)
            mane.box('braid',x,20,-9.77,1.72,1.78,.79,rz=45)
            mane.box('snow',x,20,-10.14,.76,.76,.64)
    bell=mane.joint('suzu',0,20,-10.21)
    bell.hoop('gold',0,19,-10.66,1.44,.66,1.13,10)
    bell.box('silver',0,14,-11.36,7.66,6.13,6.81)
    bell.box('glint',0,16.91,-11.41,5.66,2.39,5.67)
    bell.box('silver',0,11.45,-11.37,5.61,2.16,5.17)
    bell.box('glint',0,14.26,-11.46,8.42,1.03,7.78)
    bell.box('night',0,12.82,-14.98,1.48,1.47,.84,rz=45)
    bell.box('night',0,11.64,-14.28,.65,1.96,1.5)
    bell.box('light',1.66,16.28,-14.92,1.4,.91,.69,rz=-23)
    for s,n in SIDES:
        bell.beam('cord',(s*1.71,18.62,-10.37),(s*5.12,13.31,-10.87),.83,.79)
        tassel(bell,'ribbon_'+n,(s*5.12,13.31,-10.87),'braid',6)
    paws(hips,chest,'freya')
    k=tail(hips,'freya',[(0,6,11),(6,6,10),(12,5,8),(15,4,3),(16,3,-2),(14,2.8,-6),
                          (10,2.8,-8.14),(7,2.8,-9.87)])
    shrine_moves(r,'freya',k)
    return r


def guardian_kuro():
    r=court('guardian_kuro',KURO)
    hips=r.root.joint('hips',0,17,10)
    chest=hips.joint('chest',0,14,0)
    mane=chest.joint('mantle',0,12,-6)
    head=mane.joint('head',0,13,-9)
    hips.box('coat',0,16,7,13.11,10,18.27,rx=-13)
    chest.box('shade',0,12,-4,14.4,11.55,17,rx=-8)
    face(head,-18.1,14.03,'kuro')
    mane.box('cord',0,12,-5.33,16.65,10,13.19,rx=-11)
    # Four cloth panels with a band of stars. They lift in the slipstream.
    for s,n in SIDES:
        mane.beam('braid',(s*4.11,15,-3.25),(s*10,11,-10),3.84)
        for i in range(2):
            v=-8+i*9
            scarf=mane.joint(n+'_cloak_'+str(i),s*5,13,v)
            tip=scarf.joint(n+'_silk_'+str(i),s*15,9,v+6)
            k=(s*6,13,v)
            p=(s*15,9+i*4,v+6)
            q=(s*(22+4*i),5+4*i,v+8+i*5)
            scarf.beam('cord',k,p,5.31,2.46)
            scarf.beam('gold',offset(k,x=.8*s,y=-1.76,z=-1.11),offset(p,x=.51*s,y=-2.21,z=-1.16),.49)
            tip.beam('cord',p,q,5.71,2.4,north='silk',up='silk')
            tip.beam('gold',offset(p,y=-2.17,z=-.89),offset(q,y=-2.1,z=-.96),.51)
    mane.hoop('gold',-9.22,10.52,-13.47,2.71,1.09,1.35,11,38,309)
    mane.box('ring',-9.11,10.43,-13.62,1.47,1.38,1.61,rz=45)
    tassel(mane,'night_knot',(-9.24,7.71,-13.35),'cord',4.54)
    paws(hips,chest,'kuro')
    k=tail(hips,'kuro',[(0,17,14),(-5,15,20),(-11,17,23),(-15,22,24),(-16,28,22),
                        (-14,33,20),(-9,36,18),(-4,35,17),(-1,32,16),(-2,29,16),(-5,29,16)])
    shrine_moves(r,'kuro',k)
    return r


# Twelve authored movements per house. In order: pitch at load and hit,
# hip turn, attacking side, shoulder drive, head tilt, spring, tail turn.
KATA={
    'yuki':[(3,-4,26,-1,45,8,.3,-11), (1,6,29,1,61,-7,1.2,14), (8,-11,4,0,51,13,.2,19),
            (-9,7,16,-1,36,2,4,-9), (5,-5,-11,1,58,4,1.6,17), (3,15,7,0,27,22,2,1),
            (22,-4,3,0,17,-6,.2,15), (3,1,41,1,53,-3,0,-15), (4,7,38,-1,48,9,.8,12),
            (-2,11,13,0,37,4,.2,-4), (13,-7,7,-1,70,-11,2,17), (-4,18,-13,1,32,21,3,-15)],
    'odie':[(3,14,6,0,28,27,2,11), (11,-17,3,0,14,-10,-.7,21), (-4,9,7,1,39,11,4,-17),
            (2,-7,23,-1,41,19,.9,14), (1,-6,17,1,26,12,.6,-16), (7,14,0,0,70,17,5,6),
            (11,4,9,-1,61,13,2,1), (11,8,-4,1,51,9,4,-7), (19,-9,0,0,31,-6,1,10),
            (13,-6,24,1,41,-13,4,18), (12,-4,30,-1,48,-9,3,-17), (-7,16,4,0,23,26,5,-1)],
    'freya':[(7,-8,-11,1,15,-13,.5,6), (-5,12,5,0,21,13,1,-4), (11,-4,9,-1,26,-11,.7,8),
             (6,7,27,-1,46,11,2,14), (2,7,36,1,53,13,3,-17), (11,-11,1,0,4,-2,.1,2),
             (3,12,11,-1,55,19,.2,9), (9,-7,16,1,33,7,.3,-7), (-2,14,5,0,41,25,3,6),
             (7,9,13,1,27,7,1,-12), (9,1,15,-1,26,5,2,8), (6,-7,24,0,37,11,1,17)],
    'kuro':[(-13,5,34,-1,59,6,1.9,18), (-9,8,33,1,65,7,2.4,-22), (7,-6,5,0,68,-1,.4,7),
            (1,-4,66,-1,39,-11,1.8,-20), (2,1,74,1,44,13,1.6,17), (9,-8,4,0,57,-7,1.1,-14),
            (-7,7,-27,-1,55,16,3.8,21), (-12,8,-23,1,62,4,4.3,-16), (13,-5,17,1,64,-7,.4,-9),
            (-4,-8,48,-1,36,5,.8,16), (8,7,-39,1,38,-7,2,-9), (-13,11,19,0,76,17,4,18)]
}


def shrine_moves(r,kind,length):
    pendants=[k for k in r.joints if (k.startswith(('paper_','robe_','ribbon_')) or
              k in ('cord_knot','night_knot','suzu','sakura','daybreak') or '_cloak_' in k or '_silk_' in k)]
    seat=kind in ('odie','freya')
    speed={'yuki':1.19,'odie':1.56,'freya':1.38,'kuro':.84}[kind]
    for walk in (False,True):
        c=r.clip('walk' if walk else 'idle',speed if walk else 3.42*speed,True)
        c.sway('hips',(1.3,6.7,1.72) if walk else (.3,1.26,.5))
        c.sway('chest',(-2,-9,-2) if walk else (1.36,1.47,.71),.18)
        c.sway('mantle',(-1.31,5.42,.85) if walk else (1.64,1.08,.9),.31)
        c.sway('head',(1,4,3) if walk else (2,7 if not seat else 2.3,1.84),.18,
               (1,0 if walk else 11 if kind in ('yuki','kuro') else 3.8,0))
        c.sway('chin',(1,0,0),.33)
        if walk and seat:
            c.sway('hips',(0,.62,0),.43,(0,2,0),cycles=2,move=True)
        for s,n in SIDES:
            p=.5 if s==1 else 0
            c.sway('ear_'+n,(s*7.6,s*4.6,s*1.71),p+.19,cycles=1 if s==1 else 2)
            for j,(limb,toe) in enumerate((('arm_','toe_'),('leg_','heel_'))):
                if walk:
                    c.sway(limb+n,(31 if seat else 24,3*s,s*2),p+j*.5)
                    c.sway(toe+n,(-19,-2*s,-s*3),p+j*.5-.05)
                    rest=(0,-4 if s==-1 and j==0 and kind=='yuki' else 0,0)
                    c.sway(limb+n,(0,2.41,0),p+.25+.5*j,rest,move=True)
                else:
                    c.sway(limb+n,(-.84,1.1*s,-s*.42),.23*s)
                    c.sway(toe+n,(2 if seat else .76,s,-s),p+.15)
        for i in range(length):
            c.sway('tail_'+str(i),(1.7 if not seat else .41,4 if not seat else 2.4,1.41 if not seat else .27),-i*.089)
        for i,n in enumerate(pendants):
            c.sway(n,(3+i%5,3,7 if walk else 3.11),.33+i*.1,cycles=2 if walk else 1)
    poses={'cast':(-3,16,0,0,30,19,1,9),'open':(3,-11,-4,0,-7,-8,-1,-9),
           'die':(12,-19,2,-1,7,-14,-2,-9)}
    poses.update({'m'+str(i+1):v for i,v in enumerate(KATA[kind])})
    for name,(rise,drop,swing,lead,push,nod,hop,curl) in poses.items():
        c=r.clip(name,1.69)
        dead=name=='die'
        turn=lead*swing
        c.attack('hips',(rise*.48,-turn*.56,-lead*6),(drop*.45,turn*.51,63 if dead else lead*8),
                 (drop*.22,turn*.18,80 if dead else -lead*3))
        c.attack('chest',(rise*.52,-turn*.44,lead*4),(drop*.55,turn*.49,-lead*3),(drop*.45,turn*.34,lead*4))
        c.attack('head',(-rise*.73,turn*.58,lead*8),(nod-drop,-turn*.62,-lead*14),
                 (nod*.21,-turn*.29,lead*5))
        c.attack('mantle',(0,0,1),(0,0,-push/27),(0,0,-1),move=True)
        c.attack('chin',(-8,0,0),(-26 if kind=='odie' or nod>11 else -11,0,0),(-3,0,0))
        c.attack('root',(0,-.62,1.21),(0,hop,-push*.039),(0,-.52,-1),move=True)
        for s,n in SIDES:
            go=lead==0 or s==lead
            c.attack('ear_'+n,(27,2*s,-13*s),(-12,-3*s,11*s),(6,3*s,-3*s))
            c.attack('arm_'+n,(-rise*.51+(21 if go else 3),-s*6,s*20 if go else 0),
                     (push if go else -drop*.62,s*7,-s*24 if go and lead else 3*s),(8,4*s,3*s))
            c.attack('toe_'+n,(22,-s*4,-s*5),(-38 if go else 2,13*s,-5*s),(6,0,s))
            c.attack('leg_'+n,(-rise*.56,-turn*.33,s*4),(-hop*5.33,-turn*.32,3*s),(13,0,2*s))
            c.attack('heel_'+n,(3,0,s*2),(hop*2.15,s*5,4*s))
        for i in range(length):
            c.attack('tail_'+str(i),(i*.36,-curl*.47,3-i),(3-i*.42,curl*(.57-i*.026),.6*lead*i),
                     (-2,-curl*.2,lead*i*.52))
        for i,n in enumerate(pendants):
            d=-1 if 'left' in n else 1
            f=41 if n=='suzu' else 27 if kind=='kuro' else 15
            c.rot(n,{0:ZERO,.31:(f*.38,0,-d*18),.53:(f*.18,0,-d*13),.62+.013*i:(-f,turn*.56,d*17),
                     .84:(f*.45,-turn*.43,-d*12),1:ZERO})
