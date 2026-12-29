"""The four sacred beasts. The village and companion cats keep their
smaller, familiar models. The trial bodies use four different skeletons.
Coordinates are in model pixels. The shrine robes use custom tiles."""
from math import cos,sin,radians,pi,atan2,degrees,asin
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig,offset,ZERO,SIDES,add
from folk_motion import matrix,product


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
    'linen':'b17154 d99c77 edbc95 f9d9b6 ffe9cb',
    'cord':'14151e 152323 21372e 425636 697148',
    'braid':'152324 283d30 535e39 757d4a 97a462',
    'eye':'49722a 719436 93b451 bfd471 f4f7ba'
}
ODIE={
    'night':'28131d 301819 351719 3d1f24 4a2722',
    'shade':'62221a 842f14 9f3a15 ba571f d07834',
    'coat':'80341a b54d1b d26925 e78538 f69547',
    'pale':'99401b d76920 e9903f fbb460 ffdb8a',
    'ruff':'ab5128 db7a32 f3a24e f7c179 ffd99d',
    'peach':'bf6941 db8657 f8b775 ffce8b ffdd9b',
    'honey':'ac4a20 d36c2d e37d35 f09648 f8ac5c',
    'cord':'370e21 611325 942134 be3335 d34538',
    'braid':'722032 98233a be2c3a df4840 f76943',
    'eye':'9e3609 d9710d f99c20 ffc74b fff190'
}
FREYA={
    'shade':'292036 372941 49395a 59496e 76638f',
    'pupil':'170f23 2c1733 50354c 8a5973 a86c7a',
    'coat':'31263d 514465 69577c 856d92 a188b0',
    'pale':'594769 766885 9484a0 b2a1ba c7b3cc',
    'ruff':'735b72 95839a aa90aa c6acc0 e4c4d1',
    'satin':'604558 876373 ae8e96 cca9af e7d6d7',
    'pearl':'7f6678 b9999d d8c2be f5e1dc fffff2',
    'leaf':'23361d 526328 7c8732 9da138 c9cc4c',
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
    'silkblue':'17091e 301532 442041 5c2d59 773d74',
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
    def spot(x,y):
        # Embroidered silk. A peach blossom opens over a hooked,
        # discontinuous stem. Alternate petals carry a different dye.
        if x==0 or x==19 or y==24:return 'gold',2+(x+y)%2
        if x==1 or x==18 or y==23:return 'gold',4
        if y==22 or x in (2,17):return 'cord',1
        if (x-10)**2+(y-11)**2<3:return 'ring',3
        for i,(u,v) in enumerate(((10,7),(6,10),(8,14),(12,14),(14,10))):
            if (x-u)**2+(y-v)**2<=5:return ('braid' if ramp==KURO else 'gold'),3-(x<u)
        if x==4+((29-y)//2) and 13<y<22:return 'gold',2
        if x>=11 and y in (19,20) and x-12<5-2*(y-19):return 'gold',3
        return 'cord',2+(x//3+y//5)%2-(y>17)
    def iris(x,y):
        light=min(4,max(0,x//3))
        return 'eye',light
    r.texture('tabby',32,18,stripes)
    r.texture('silk',12,16,silk)
    r.texture('blossom',20,25,spot)
    r.texture('jade_left',13,5,iris)
    r.texture('jade_right',13,5,lambda x,y:iris(12-x,y))
    return r


def tassel(j,name,p,mat='cord',h=5):
    b=j.joint(name,*p)
    bevel(b,'gold',*offset(p,y=-.74),1.92,1.64,1.92,.29)
    for ht in (-.25,-1.39):
        bevel(b,'ring',*offset(p,y=ht),2.01,.27,2.01,.29)
    for i in range(7):
        u,v=sin(i*pi*2/7),cos(i*pi*2/7)
        a=offset(p,u*.52,-1.54,v*.52)
        q=offset(p,u*1.31,-h-1.35-abs(u)*.36,v*1.31)
        strip(b,mat if i%2==0 else 'braid',a,q,.46,.61,end=(1.1,1.09))
    return b


def petal(j,x,y,z,w,brim='braid',bead='ring'):
    for i in range(5):
        a=i*2*pi/5
        strip(j,brim,(x+w*.24*sin(a),y+w*.24*cos(a),z),
              (x+w*1.36*sin(a),y+w*1.36*cos(a),z-w*.08),w*.47,w*.55,end=(w*1.17,w*.74))
    bevel(j,bead,x,y,z-w*.27,w*.71,w*.72,w*.62,.28,rx=-90)


def iris(skull,s,n,z,y,kind):
    if kind=='odie':
        # Contented squint, outer tips lifted out of the cheek.
        strip(skull,'eye',(s*2.11,y+.78,z-.87),(s*5.68,y+1.37,z-.39),.23,.33)
        taper(skull,'night',(s*1.83,y+.11,z-1.34,.24,.41),
              (s*2.69,y+1.03,z-1.17,.63,.69),(s*4.32,y+1.44,z-.98,.71,.61),
              (s*6.26,y+1.47,z-.66,.57,.59),(s*7.84,y+1.04,z+.11,.17,.31))
        return
    # (face radius, eye line, forward projection, lid aperture)
    profile={
        'yuki':((1.62,.16,-1.11,.18),(2.81,.86,-1.09,2.14),
                (4.31,1.31,-.97,2.39),(5.51,1.61,-.58,1.91),(6.39,2.18,-.04,.12)),
        'kuro':((1.91,-1.01,-1.09,.16),(2.61,-.21,-1.07,1.68),
                (3.83,.61,-.92,2.08),(4.76,1.17,-.63,1.56),(5.66,2.17,.06,.1)),
        'freya':((1.64,.44,-1.28,.21),(2.44,.96,-1.12,2.53),
                 (4.16,1.39,-1.01,3.16),(5.77,1.69,-.61,2.59),(6.67,2.25,-.09,.16))
    }[kind]
    for fill in (False,True):
        stations=[]
        for u,v,w,h in profile:
            stations.append((u,y+v,z+w+(.53 if not fill else 0),h+(.61 if not fill else 0),
                             1.33 if not fill else .66,.17))
        cross(skull,'eye' if fill else 'night',s,*stations,**({'north':'jade_'+n} if fill else {}))
    v,w,h={'yuki':(1.27,1.04,2.22),'kuro':(.64,.54,1.97),'freya':(1.36,1.17,2.97)}[kind]
    xp=s*3.89
    bands(skull,'night',R(y+v-h*.5,w*.24,.27,.03,xp,z-1.43),R(y+v,w,.55,.11,xp,z-1.47),
          R(y+v+h*.46,w*.71,.41,.07,xp,z-1.39))
    lash=[(u*s,y+c+t*.5+.25,z+a-.34,.41 if i==0 else .53,.48)
          for i,(u,c,a,t) in enumerate(profile)]
    taper(skull,'night',*lash,(s*7.67,y+profile[-1][1]+.79,z+.11,.12,.24))
    d=.36 if kind=='kuro' else .67
    bevel(skull,'light',s*4.41,y+v+.84,z-1.74,d,d,.31,.23)
    if kind=='freya':
        bevel(skull,'glint',s*3.41,y+.34,z-1.75,.34,.29,.28)


def face(skull,z,y,kind):
    """Each house has its own eye line, snout length, ears and ruff."""
    long=kind in ('yuki','odie')
    sleek=kind=='kuro'
    rounder=kind=='freya'
    warm=kind=='odie'
    mask='ruff' if rounder else 'shade' if sleek else 'snow'
    width=20.66 if warm else 18.2 if rounder else 15.26
    depth=10.86 if sleek else 12.72
    bands(skull,('shade','coat','coat','coat','coat'),
          R(y-6.31,width*.56,depth*.65,1.72,0,z+5.02),
          R(y-4.46,width*.89,depth*.89,2.89,0,z+4.92),
          R(y-2.23,width*1.03,depth,3.53,0,z+5.72),
          R(y+2.14,width*.93,depth,3.01,0,z+6.19),
          R(y+5.51,width*.78,depth*.84,2.67,0,z+6.42),
          R(y+7.32,width*.44,depth*.57,1.84,0,z+6.29))
    bands(skull,mask,R(y-6.69,8.64 if rounder else 6.57,5.67,1.41,0,z+1.69),
          R(y-5.52,width*.62 if rounder else width*.54,6.52,1.61,0,z+1.76),
          R(y-3.92,width*.75,6.1,2.01,0,z+1.87))
    chin=skull.joint('chin',0,y-4,z+3.94)
    bevel(chin,'tongue' if not sleek else 'night',0,y-4.26,z-.46,4.82,1.21,3.21,.25)
    if rounder:
        bands(chin,'ruff',R(y-6.46,5.53,3.01,1.06,0,z-.18),R(y-5.32,9.14,4.97,1.54,0,z-.24),
              R(y-4.24,9.61,4.69,1.66,0,z-.29))
    else:
        cut(chin,mask,R(y-6.29,3.67,2.93,.84,0,z-.34),R(y-4.29,6.12,4.01,1.11,0,z-.51))
    bridge='snow' if kind=='yuki' else 'pale' if warm else 'coat'
    bands(skull,bridge,R(y-2.37,2.91,2.91,.71,0,z-1.12),R(y+.96,2.16,2.59,.61,0,z-.35),
          R(y+4.81,1.71,2.47,.41,0,z+.71),R(y+6.91,1.33,2.52,.33,0,z+2.11))
    for s,n in SIDES:
        ear=skull.joint('ear_'+n,s*6.13,y+5.1,z+5)
        # Kuro has the nick in the outer rim of his left ear.
        xp,yp=(7.26,11.42) if sleek else (9.13,11.06) if rounder else (10.37,10.52) if warm else (8.77,11.69)
        base=6.41*s
        mid=base*.41+s*xp*.59
        edge='shade' if not rounder else 'coat'
        notch=s==-1 and sleek
        bands(ear,edge,R(y+3.31,7.33,5.09,1.31,base,z+4.94),
              R(y+7.41,4.33 if notch else 5.87,4.17,1.03,mid+(.68 if notch else 0),z+4.93),
              R(y+yp-.89,2.67,2.83,.81,s*xp,z+5.61),R(y+yp,.77,1.66,.31,s*xp,z+5.66))
        if notch:
            strip(ear,'shade',(-9.37,y+4.86,z+4.46),(-9.52,y+7.39,z+4.68),2.17,3.1,end=(.69,1.19))
        bands(ear,'ear',R(y+4.37,4.36,1.66,.49,base,z+2.77),
              R(y+7.12,3.06 if not notch else 2.37,1.31,.38,mid+(.71 if notch else 0),z+2.91),
              R(y+yp-1.44,.47,.83,.15,s*xp,z+4.01))
        if long or rounder:
            for i in range(3):
                p=(s*5.32,y+4.66+i*.47,z+3.14,1.69,1.74)
                q=(s*(10.72-i*.97),y+4.72+i*1.69,z+1.86,.21,.47)
                taper(ear,'snow' if long else 'ruff',p,q)
        if long:
            for i in range(3):
                taper(skull,'shade',(s*(2.43+i*1.86),y+6.96-i*.68,z+2.57,1.98,2.61),
                      (s*(1.82+i*1.64),y+4.76-i*.47,z+.41+.4*i,1.16,1.71),
                      (s*(1.36+i*1.86),y+2.59+i*.23,z-.72+.41*i,.32,.46))
        elif rounder:
            keel(skull,'pale',(z+3.6,s*6,y-2.08,6.1,4.86,.32),(z+.46,s*5.37,y-2.01,5.6,4.34,.26),
                 (z-.85,s*5.07,y-2.17,3.67,2.46,.31))
        iris(skull,s,n,z,y,kind)
        keel(skull,mask,(z+1.06,s*2,y-2.77,5.21,4.19,.31),(z-2.11,s*1.93,y-2.91,4.41,3.26,.27),
             (z-2.81,s*1.61,y-2.93,3.01,2.25,.27))
        taper(skull,'pupil',(0,y-3.26,z-2.97,.23),(s*1.86,y-(3.72 if warm else 4.13),z-2.94,.27),
              (s*2.88,y-4.13+(1.02 if warm else .4),z-2.83,.12))
        for i in range(3):
            dx=3 if rounder else 1.6 if sleek else 0
            taper(skull,'silver' if sleek else 'snow',
                  (s*(2.47+i*.17),y-2.31-i*.47,z-2.91,.23),
                  (s*(7.48+i*.18-dx*.41),y-2.01-1.14*i,z-3.74+i*.32,.16),
                  (s*(13.9-i*1.09-dx*.86),y-2.27-i*(1.88 if rounder else 2.34),z-3.32+i*.41,.069))
        if long:
            for i in range(4):
                p=s*5.66,y+3.31-i*2.24,z+3.49
                q=s*(9.09+i*.97),y+2.61-i*2.61,z+2.57+i*.36
                tip=s*(11.24+i*1.22),y+3.86-i*3.27,z+1.31+i*.56
                tone=('pale','shade','ruff','coat')[i] if warm else ('shade','coat','shade','pale')[i]
                taper(skull,tone,(*p,4.11,5.47),(*q,3.72,4.84),(*tip,.41,.84))
                strip(skull,'ruff' if warm else 'pale',offset(p,z=-2.1),offset(q,x=1.11*s,z=-2.4),
                      1.64,1.77,end=(.22,.76))
            if not warm:
                taper(skull,'snow',(s*2.73,y-2.52,z-.61,3.43,2.4),(s*7.47,y-4.61,z-1.26,1.36,.41),
                      (s*10.51,y-6.78,z-.29,.23,.41))
    snout='pupil' if sleek or rounder else 'tongue'
    cut(skull,'pupil',R(y-2.56,.46,.53,.15,0,z-3.13),R(y-1.21,2.31,1.54,.42,0,z-2.67))
    cut(skull,snout,R(y-2.32,.56,.49,.14,0,z-3.31),R(y-1.17,2.01,1.42,.41,0,z-2.95))
    strip(skull,'pupil',(0,y-2.23,z-3.26),(0,y-3.31,z-2.97),.22,.26)


def pad(j,mat,x,y,z,w):
    # The knuckles meet the floor individually. The carpus is set back
    # from the toes so the same paw can tuck, lift and extend.
    bands(j,mat,R(y+.21,w*.83,w,.96,x,z-1.26),R(y+2.23,w,w*1.13,1.46,x,z-1.31),
          R(y+4.76,w*.73,w*.84,1.24,x,z-.47))
    for i in (-1,0,1):
        a=x+i*w*.32
        b=z-3.67+abs(i)*.58
        bands(j,mat,R(y+.09,w*.29,2.76,.43,a,b),
              R(y+1.93,w*.32,3.57,.56,a,b-.03),
              R(y+3.11-abs(i)*.21,w*.26,3.12,.51,a,b+.73),
              R(y+3.83-abs(i)*.36,w*.19,2.56,.4,a,b+1.44))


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
        x=s*dx
        if kind=='freya':
            bands(j,('coat','coat','pale'),R(3.24,4.31,4.76,1.19,x,dz),
                  R(8,4.64,5.82,1.43,x,dz+.19),R(14.73,6.33,7.27,1.93,s*4.04,d-1),
                  R(18.52,4.89,5.45,1.42,s*4.14,d))
            bevel(j,'silver',x,5.3,dz,5.36,2.77,5.66,.29)
            for y in (4.07,6.43):bevel(j,'glint',x,y,dz,5.51,.43,5.71,.29)
            petal(j,x,5.26,dz-2.91,.46,'glint','light')
        elif kind=='kuro':
            mid=(s*5.52,7.29,-8.72) if s==-1 else (s*5.89,6.17,-2.25)
            taper(j,('shade','coat'),(*shoulder,6.78,6.86),(*mid,5.31,5.71),(*wrist,3.8,4.12))
            strip(j,'shade',offset(shoulder,y=1,z=-.4),offset(mid,y=.19,z=-1.65),
                  4.63,4.89,end=(3.91,3.17))
        elif kind=='odie':
            keel(j,'coat',(1,7*s,6.31,8.21,8.11,.28),(-7,7.53*s,5.97,9.93,8.81,.33),
                 (dz-.11,6.52*s,5.12,9.43,8.11,.29),(dz-2.17,5.71*s,4.01,7.22,6.12,.34),
                 north='tabby',east='tabby',west='tabby')
            for i in range(2):
                bevel(j,'shade',s*10.02,5,-7.56-i*3.14,3.14,6.52,1.21,.27,rx=-23)
        else:
            elbow=(s*6.6,12.96,-6.61) if lift else (s*6.29,8.03,-4.68)
            start=offset(shoulder,y=5.74,z=.37) if lift else shoulder
            strip(j,'coat',start,elbow,w*1.28,w*1.37,end=(w,w*1.03),east='tabby',west='tabby')
            strip(j,'coat',elbow,wrist,w,w*1.08,end=(w*.83,w*.89))
            for i in range(2):
                u=.19+i*.44
                a,b=[tuple(a+(b-a)*k for a,b in zip(elbow,wrist)) for k in (u,u+.21)]
                strip(j,'shade',a,b,w*1.03,w*1.1,end=(w*.98,w*1.06))
        toe_mat='snow' if kind in ('yuki','odie') else 'pale' if kind=='freya' else 'shade'
        pad(palm,toe_mat,x+(-.54*s if kind=='odie' else 0),lift,dz,7.64 if kind=='odie' else 5.62)
        px,hy,hz,tx,tz={
            'yuki':(5.62,16,9,7.71,12+s*2.7),
            'odie':(9,8,8,9,4+s),
            'freya':(6,8,4,7,3),
            'kuro':(5.34,16,10,6.46,17+s*4.48)
        }[kind]
        hip=hips.joint(rear,s*px,hy,hz)
        ankle=hip.joint('heel_'+n,s*tx,5,tz)
        suit='tabby' if kind in ('yuki','odie') else 'coat'
        if hy>10:
            knee=(s*px,hy-5.61,hz-2.36)
            foot=(s*tx,4,tz)
            heel=(s*(tx+.21),7.11,tz+1.13)
            bands(hip,'coat',R(hy-7.34,5.11,7.12,1.33,knee[0],knee[2]),
                  R(hy-.31,8.77,11.43,3.31,s*px,hz),
                  R(hy+3.98,6.61,8.48,2.42,s*(px-.91),hz+.97),
                  R(hy+5.45,2.83,4.54,.96,s*(px-1.42),hz+1.17),east=suit,west=suit,north=suit)
            taper(hip,('coat','shade'),(*knee,5.74,6.48),(*heel,4.71,5.47),(*foot,4.23,4.41))
            if kind=='yuki':
                strip(hip,'shade',offset(heel,y=-.66),offset(heel,y=1.61),5.41,5.26)
                for i in range(2):
                    strip(hip,'shade',(s*9.33,16-i*3,8),(s*8.89,10-i*2,5),3.21,4.52,end=(.42,.54))
        else:
            w=9.51 if kind=='freya' else 11.58
            bands(hip,('shade','coat','coat','coat'),R(1.15,w*.67,8.81,2.61,s*tx,tz+1.02),
                  R(2.21,w*.96,11.31,3.17,s*tx,tz),R(6.9,w,11.74,3.31,s*tx,hz),
                  R(10.94,w*.84,9.56,2.72,s*px,hz+.51),R(13.67,w*.47,6.11,1.67,s*px,hz+1.11),
                  east=suit,west=suit,north=suit)
        pad(ankle,toe_mat,s*tx,0,tz,5.89)


def tail(hips,kind,chain):
    piece=hips
    widths={
        'yuki':(7.53,9.72,11.84,13.41,12.04,11.71,8.66,2.41),
        'odie':(8.91,11.07,10.28,9.37,8.46,8.34,8.13,7.83,6.44,4.31),
        'freya':(4.52,4.61,4.83,4.91,4.94,5.15,5.35,4.21),
        'kuro':(3.33,3.36,3.44,3.27,3.19,3.07,2.98,2.85,2.73,2.37,.89)
    }[kind]
    for i,(p,q) in enumerate(zip(chain,chain[1:])):
        piece=piece.joint('tail_'+str(i),*p)
        thick=kind in ('yuki','odie')
        w,e=widths[i:i+2]
        if thick:
            mat={'odie':('coat','shade','coat','shade','honey','peach','peach','honey','ruff'),
                 'yuki':('shade','coat','shade','coat','linen','snow','shade')}[kind][i]
            strip(piece,mat,p,q,w,w,end=(e,e),lap=min(w,e)*.38,up='pale' if i==4 else mat)
            for s,n in SIDES:
                u='pale' if mat=='coat' else 'ruff' if mat=='snow' else mat
                strip(piece,u,offset(p,x=s*w*.31),offset(q,x=s*e*.51,y=1.14),w*.38,w*.77,
                      end=(e*.09,e*.18),lap=min(w,e)*.17)
            strip(piece,mat,offset(p,y=-w*.31),offset(q,y=-e*.62),w*.61,w*.41,
                  end=(e*.16,e*.11),lap=min(w,e)*.23)
        else:
            strip(piece,'coat',p,q,w,w,end=(e,e),lap=min(w,e)*.39)
        if kind=='odie' and i>=2:
            # A single cream curl winds inwards over the orange
            # undercoat. Follow the face of the rotating tail, carrying
            # each fold on the corresponding link.
            def crest(t):
                a=radians(-52+375*t)
                r=8.82-8.31*t
                depth=3.77+3.67*t
                return (-14.09-.942*r*cos(a)-.335*depth,25.47+r*sin(a),
                        11.86+.335*r*cos(a)-.942*depth)
            if i==4:
                bevel(piece,'shade',-14.09,25.47,12.16,13.91,4.71,12.91,.33,rx=-90)
            for j in range((i-2)*3,(i-1)*3):
                t=j/21
                a,b=crest(t),crest((j+1)/21)
                d=3.89-2.56*t
                strip(piece,'shade',offset(a,x=.21,y=-.81,z=.69),offset(b,x=.21,y=-.81,z=.69),
                      d*1.53,d*1.27,end=(d*1.43,d*1.16),lap=.73)
                strip(piece,'peach' if t>.31 else 'ruff',a,b,d,d,end=(d*.98,d*.98),lap=.61)
                u=offset(a,x=-d*.17,y=.09,z=-d*.43)
                v=offset(b,x=-d*.17,y=.09,z=-d*.43)
                strip(piece,'snow' if t>.42 else 'peach',u,v,d*.71,d*.49,
                      end=(d*.67,d*.47),lap=.47)
        if kind=='yuki':
            for j in (-1,0,1):
                a=offset(p,z=-w*.26,x=w*j*.26)
                b=offset(q,z=-e*.39,x=e*j*.33,y=.23)
                c=offset(q,z=-e*.45,x=e*j*.43,y=-4.31+(i%2)*.84 if i<=4 else -3.92-j*.62)
                taper(piece,('snow' if i>=5 else 'shade' if i%2 else 'pale',mat),
                      (*a,w*.39,w*.42),(*b,e*.32,e*.37),(*c,.21,.46))
            if i in (1,2,4):
                strip(piece,'shade',offset(p,x=-.41*w,y=-1.07),offset(q,x=-.56*e,y=-3.37),
                      w*.67,w*.71,end=(.47,1.22))
            if i in (4,5):
                # A broad cap of overlapping cream locks swept outwards
                # over the dark, downward-hooked terminal fan.
                for v in range(5):
                    u=(v-2)*1.97
                    a=offset(p,x=.3+u*.24,y=.61,z=u)
                    b=offset(p,x=-2.41+.33*u,y=5.87-.31*abs(u),z=u-.36)
                    c=offset(q,x=-1.41+.41*u,y=4.01-.26*abs(u),z=u-.71)
                    d=offset(q,x=-4.76+.31*u,y=1.74-.17*abs(u),z=u-.71)
                    taper(piece,('linen','snow','snow' if v%2==1 else 'linen'),
                          (*a,5.34,3.74),(*b,3.81,3.31),(*c,2.93,2.83),(*d,.47,.67))
                for j in range(3):
                    x=p[0]-j*1.71
                    taper(piece,'linen' if j==0 else 'snow',
                          (x,p[1]+4.63,p[2]-3.36,4.13,4.36),
                          (x-.33,p[1]+1.14,p[2]-5.49,3.52,3.81),
                          (x-1.84,p[1]-3.77+j*.89,p[2]-5.28,.27,.61))
            elif i==6:
                for j in (-1,0,1):
                    taper(piece,'shade',(*offset(p,z=j*2.24),4.64),
                          (*offset(q,x=.91,y=1.81,z=j*1.69),2.61),
                          (*offset(q,x=-.76,y=-1.61+j*.78,z=j*1.62),.33))
        if kind=='kuro' and i in (3,4,5):
            f=lambda t:tuple(a+(b-a)*t for a,b in zip(p,q))
            strip(piece,'gold',f(.24),f(.72),w+.43,w+.43)
            for t in (.28,.65):
                strip(piece,'ring',f(t),f(t+.059),w+.61,w+.61)
        if kind=='freya' and i==6:
            bevel(piece,'coat',*q,e,4.16,e,.32)
    return len(chain)-1


def guardian_yuki():
    r=court('guardian_yuki',YUKI)
    hips=r.root.joint('hips',0,15,9)
    chest=hips.joint('chest',0,16,0)
    mane=chest.joint('mantle',0,21,-6)
    head=mane.joint('head',0,26,-11)
    keel(hips,'coat',(18,0,15.13,8.71,8.47,.27),(13,0,15.46,16.67,14.51,.31),
         (5,0,15.12,16.16,13.28,.29),(-3,0,15.41,14.77,15.74,.31),west='tabby',east='tabby')
    bands(chest,('shade','coat','coat'),R(8.74,7.91,9.56,2.26,0,-3.26),
          R(13.38,15.41,14.78,4.04,0,-3.45),R(18.43,18.91,16.47,4.81,0,-4.14),
          R(24.13,13.07,12.84,3.64,0,-6.21))
    bands(mane,('pale','ruff','snow'),R(11.07,6.87,6.9,1.94,0,-9.11),
          R(16.11,17.31,12.32,3.67,0,-8.21),R(21.86,20.07,14.11,3.91,0,-7.75),
          R(25.15,14.61,11.94,3.16,0,-8.04))
    face(head,-17.8,26.41,'yuki')
    for s,n in SIDES:
        for i in range(4):
            x=s*(6.44+i*1.21)
            taper(mane,'shade' if i%2 else 'coat',(x,26,-7+i*.33,4.94,5.79),
                  (x+1.27*s,20.13,-5,5.77,6.11),(x+3.33*s,14+i*.94,-4,.47,1.31))
            taper(mane,'shade' if i%2 else 'pale',(x,26-i*2.01,-8,4.11,4.57),
                  (x+2.14*s,22-i*1.85,-8.77,3.45,3.72),(x+3.99*s,20-i*1.87,-8.34,.29,.61))
            # Each side of the cream bib overlaps the following lock.
            a=s*(1+i*2.81)
            x=s*(.17+i*2.81)
            taper(mane,'snow' if i%2==0 else 'ruff',(a,21.36,-11.46,4.41,4.83),
                  (x,15+i*.86,-12.77,3.71,4.56),(x-.81*s,8.14+i*1.22,-12.04,.42,.67))
            taper(mane,'snow',(s*(1.62+i*2.71),22.37-i*.26,-13.41,4.36,4.41),
                  (x,18.01+i*.49,-16.02,3.46,3.59),(x-.69*s,14.18+i*1.38,-16.36,.34,.59))
            z=-1.3+i*3.82
            taper(hips,'coat' if i%2 else 'shade',(s*7.47,19.82,z,3.42,4.63),
                  (s*7.96,13.64,z+1.62,3.46,3.66),(s*9.23,10.23,z+3.81,.43,.57))
        # Each braid alternates over and under the dark cord.
        path=[(0,13,-16.82),(5.8*s,15,-16.46),(10.8*s,17.81,-13.77),
              (13.31*s,19.11,-7),(11.27*s,21,-2.17)]
        for p,q in zip(path,path[1:]):
            strip(mane,'cord',p,q,2.76,2.61,lap=.49)
            for i in range(3):
                a,b=[tuple(x+(z-x)*k for x,z in zip(p,q)) for k in (i/3,i/3+.21)]
                strip(mane,'braid',offset(a,y=.83,z=-.94),offset(b,y=-.71,z=-.96),1.48,1.49)
                strip(mane,'cord',offset(a,y=-.84,z=-.83),offset(b,y=.71,z=-.83),1.46,1.25)
        paper=mane.joint('paper_'+n,s*4,14.38,-17.2)
        for i in range(3):
            x=s*4+.64*(i%2)
            bevel(paper,'snow',x,13.29-i*1.67,-18.29-.31*i,2.36,2.38,.37,.14,
                  rz=41,ry=-s*14)
        if s==-1:
            bevel(mane,'cord',-13.9,18.94,-8.51,3.66,3.59,3.45,.31)
            tassel(mane,'cord_knot',(-14.37,18.11,-9.47),'braid',5.33)
    paws(hips,chest,'yuki')
    k=tail(hips,'yuki',[(0,15,14),(-5,17,20),(-11,20,21),(-14,26,19),
                       (-12,31,17),(-15,34,15),(-20,35,13),(-27,31,12)])
    shrine_moves(r,'yuki',k)
    return r


def guardian_odie():
    r=court('guardian_odie',ODIE)
    hips=r.root.joint('hips',0,11,8)
    chest=hips.joint('chest',0,10,1)
    mane=chest.joint('mantle',0,12,-6)
    head=mane.joint('head',0,16,-10)
    bands(hips,('ruff','coat','coat','pale','coat'),R(.41,18.91,18.21,4.36,0,5.11),
          R(4.76,26.84,23.48,6.72,0,5.47),R(11.87,28.92,25.54,7.44,0,4.52),
          R(17.04,25.63,23.24,7.09,0,3.98),R(21.51,17.81,17.11,5.18,0,3.88),
          R(22.61,8.49,9.45,2.66,0,3.42),east='tabby',west='tabby',south='tabby')
    bands(chest,('ruff','coat','pale'),R(.63,18.61,11.73,3.71,0,-6.17),
          R(5.55,24.72,17.13,4.37,0,-6.21),R(12.84,24.21,16.83,5.33,0,-5.62),
          R(17.76,17.41,12.31,3.64,0,-4.18))
    cut(mane,'cord',R(7.86,22.48,14.73,3.71,0,-8.24),R(13.61,27.33,18.41,4.81,0,-7.41))
    face(head,-17.58,18.4,'odie')
    crown=head.joint('daybreak',0,25,-12)
    bevel(crown,'gold',0,25,-13,8.33,3.32,8.67,.29,rx=-90)
    crown.hoop('ring',0,25,-14.48,4.33,.72,1.31,n=10,start=0,stop=180)
    keel(crown,'gold',(-13.88,0,25,7.31,7.31,.29),(-15.45,0,25,6.31,6.31,.29),
         (-15.87,0,25,4.28,4.28,.32))
    bevel(crown,'ring',1.16,27.11,-15.58,.83,.74,.82)
    for i in range(5):
        a=radians(i*36+18)
        p=(4.46*cos(a),25+4.46*sin(a),-12.65)
        q=(8.73*cos(a),25+8.73*sin(a),-12.65)
        strip(crown,'gold',p,q,1.11,1.21,end=(1.35,1.44),up='ring')
    for s,n in SIDES:
        cross(mane,'cord',s,(-.16,8.04,-16.47,4.21,3.23,.23),(5.91,8.88,-16.18,4.04,4.52,.26),
              (12.22,11.64,-14.14,5.11,4.32,.29),(14.31,12.84,-10,4.67,5.21,.27))
        for i in range(3):
            x=s*(2.16+i*4.21)
            petal(mane,x,8.11+i*1.03,-18.41+max(0,i-1)*1.19,.54+i*.12,'gold','ring')
            strip(mane,'gold',(x,7.43+i*1.06,-18.24+i*.51),
                  (x-2.62*s,6.73+i*.97,-18.26+i*.31),.34,.37,end=(.16,.24))
            taper(mane,'snow',(s*(2.77+i*2.37),16.19,-14.92,5.14,5.47),
                  (s*(2.49+i*3.11),12.76,-16.93,4.61,4.54),(s*(.21+i*3.31),9.48+i*.96,-18.17,.61,1.43))
            taper(mane,'peach',(s*(6.81+i*2.11),15.11+i*.66,-12.67,4.11,4.98),
                  (s*(7.32+i*2.06),12.13+i*.88,-16.48,3.83,3.67),
                  (s*(8.47+i*2.33),11.19+i*1.07,-17.22,.71,.87))
            z=1.44+i*4.44
            taper(hips,'shade',(s*9.13,19.84,z,4.67,3.41),
                  (s*13.91,11.71,z-.74,3.45,3.97),(s*14.93,5.76,z+1.66,.41,1.62))
            taper(hips,'pale',(s*12.21,14.36,z+2.44,4.51,3.67),
                  (s*14.09,9.17,z+1.32,4.43,3.17),(s*15.61,5.4,z+2.46,.48,.97))
        robe=mane.joint('robe_'+n,-12,15,-8)
        x=-13.83+s*2.89
        bands(robe,'cord',R(3.11,5.84,2.56,.52,x-.64,-15.01),
              R(9.46,5.71,2.94,.72,x,-13.57),R(13.11,5.44,3.04,.68,x+.69,-10.65),
              north='blossom')
        for j in (-2,-1,0,1,2):
            strip(robe,'braid',(x-.59+j*1.02,3.53,-15.24),(x-.71+j*1.34,.99,-15.91),.61,1.13,
                  end=(1.01,1.22))
    paws(hips,chest,'odie')
    k=tail(hips,'odie',[(0,12,14),(-7,14,18),(-13.7,18.9,16.87),(-18.9,21.3,15.37),
                        (-20.1,26.2,14.3),(-16.83,29.48,12.61),(-11.65,29.73,11),
                        (-8.54,25.81,10.24),(-11.14,23.47,9.01),(-14.08,24.23,8.09)])
    shrine_moves(r,'odie',k)
    return r


def guardian_freya():
    r=court('guardian_freya',FREYA)
    hips=r.root.joint('hips',0,9,5)
    chest=hips.joint('chest',0,11,2)
    mane=chest.joint('mantle',0,21,-3)
    head=mane.joint('head',0,25,-5)
    bands(hips,('shade','shade','coat'),R(.28,13.3,15.31,4.21,0,4.51),
          R(4.11,17.13,17.66,5.01,0,4.29),R(11.31,15.87,15.61,4.8,0,4.24),
          R(14.47,10.21,10.68,2.91,0,3.78))
    bands(chest,('coat','coat','shade'),R(5,10.12,10.09,2.91,0,.51),
          R(13.13,13.31,12.31,3.62,0,-1.24),R(17.84,14.43,13.51,3.84,0,-1.96),
          R(21.98,9.82,10.22,2.91,0,-2.51))
    bands(chest,'pale',R(10.68,3.51,3.67,1.12,0,-5.89),
          R(16.47,9.17,5.71,1.61,0,-5.82),R(19.52,5.38,4.97,1.62,0,-5.28))
    bevel(mane,'coat',0,21.67,-3.87,9.91,3.36,9.47,.31)
    face(head,-12.15,28.12,'freya')
    # A flowering kanzashi that sways independently of the collar.
    sprig=head.joint('sakura',8,34,-7)
    for x,y,z,w in [(9.26,30.27,-11.67,1.53),(10.87,33.21,-9.01,.94),(6.87,34.09,-10.94,1.4)]:
        petal(sprig,x,y,z,w)
        for s in (-1,1):
            bevel(sprig,'light',x+s*w*.28,y+w*.19,z-.42*w,.23,.21,.21)
    for x,y,z,dx in [(6.99,33.61,-9.19,-2.93),(10.59,30.46,-9.78,3.41)]:
        taper(sprig,'leaf',(x,y,z,.82),(x+dx*.6,y+.92,z-.31,1.46),(x+dx,y+1.23,z-.66,.21))
    for i in range(3):
        x=9.52+i*1.31
        z=-9.47+i*.57
        strip(sprig,'gold',(x-.71,31.41,z),(x+.21,26-i,z-.88),.26,.29)
        for y in (27.91-i,25.18-i):
            bands(sprig,('cord','braid'),R(y-.92,.51,.68,.17,x,z-.86),
                  R(y,1.26,1.36,.36,x,z-.79),R(y+.84,.63,.77,.19,x,z-.61))
    bevel(mane,'cord',0,20,-2.51,14.61,3.41,13.72,.29)
    for j in (-1,1):
        bevel(mane,'braid',0,20+j*1.54,-2.5,14.79,.53,13.89,.29)
        petal(mane,j*3.98,20,-9.46,.74,'braid','snow')
        petal(mane,j*6.64,20,-7.37,.67,'braid','snow')
    bell=mane.joint('suzu',0,20,-10.21)
    bell.hoop('gold',0,19,-10.66,1.44,.66,1.13,10)
    bands(bell,('satin','satin','pearl','pearl','satin','pearl'),
          R(10.84,2.21,2.26,.61,0,-11.36),R(11.96,5.69,5.81,1.62,0,-11.37),
          R(13.91,7.48,7.41,2.17,0,-11.36),R(14.62,7.51,7.44,2.17,0,-11.36),
          R(16.46,5.96,5.77,1.74,0,-11.41),R(17.37,3.28,3.26,1.01,0,-11.41),
          R(18.36,1.79,1.93,.56,0,-11.41))
    bevel(bell,'pearl',0,14.26,-11.46,8.13,.59,8.16,.29)
    bevel(bell,'night',0,12.86,-15.03,1.24,.86,1.26,.31,rx=-90)
    taper(bell,'night',(0,12.83,-15.14,.38),(.29,11.79,-14.37,.41),(.91,10.91,-12.47,.32))
    bevel(bell,'light',1.14,15.97,-14.54,.97,.91,.54,rz=-23)
    for s,n in SIDES:
        taper(bell,'cord',(s*1.56,18.61,-10.37,.74),(s*3.54,17.33,-10.63,.71),
              (s*4.41,13.52,-11.73,.64))
        tassel(bell,'ribbon_'+n,(s*4.41,13.52,-11.73),'braid',5.21)
    paws(hips,chest,'freya')
    k=tail(hips,'freya',[(0,6,11),(6,6,10),(12,5,8),(15,4.2,3),(16,3.44,-2),(14,3.4,-6),
                          (10,3.37,-8.14),(7,3.39,-9.87)])
    shrine_moves(r,'freya',k)
    return r


def guardian_kuro():
    r=court('guardian_kuro',KURO)
    hips=r.root.joint('hips',0,17,10)
    chest=hips.joint('chest',0,14,0)
    mane=chest.joint('mantle',0,12,-6)
    head=mane.joint('head',0,13,-9)
    keel(hips,('shade','coat','coat','shade'),
         (17.51,0,16.87,6.67,6.24,.31),(12.86,0,17.19,12.64,11.33,.29),
         (7,0,16.49,12.19,11.26,.29),(2.61,0,13.76,10.14,9.16,.29),
         (-3.76,0,12.37,12.53,10.92,.31))
    keel(chest,'shade',(5.13,0,14.26,10.47,9.73,.32),
         (-3.46,0,12.18,14.16,11.14,.29),(-11.73,0,11.47,10.84,9.68,.27))
    face(head,-18.1,14.03,'kuro')
    bands(mane,('cord','braid','cord'),R(6.83,10.41,8.67,2.36,0,-6.66),
          R(11.32,17.37,13.88,4.38,0,-5.88),R(13.31,17.69,14.11,4.17,0,-5.73),
          R(16.74,14.22,10.51,3.16,0,-5.17))
    # Each pair of violet ribbons leaves one knot. The inner lengths
    # dip towards the paws and the outer tails curl behind the haunches.
    # Carry one embroidery across the three panels of each turning end.
    def scroll(x,y):
        if y==0 or x==28:return 'gold',3
        if y==1 or x==27:return 'gold',2
        if y>14:return 'cord',1
        if 5<x<14 and (3<y<5 and x<9 or x==9 and 4<y<8):return 'braid',3
        for i in range(19):
            a=i*.41
            radius=6-.251*i
            if abs(10+radius*cos(a)-x)<1.11 and abs(8+radius*sin(a)-y)<1.1:
                return 'braid',3 if y<9 else 4
        if (x,y) in ((24,9),(25,10),(25,11),(26,12),(21,10),(21,11),(19,8),(25,4)):
            return 'gold',3
        if x>16 and (abs(y-6)<=1 and 20<=x<=24 or abs(x-22)<=1 and 4<=y<=8):
            return 'gold',3 if y>=6 else 4
        if x>16 and y==4+(x-18)//3 and x<23:return 'gold',2
        return 'silkblue',1+(x//4+y//3)%2
    for s,n in SIDES:
        taper(mane,('cord','braid'),(s*3.67,16.61,-2.51,3.81),
              (s*8.41,13.61,-6.26,4.28),(s*9.69,10.93,-10.94,3.31))
        for j in range(3):
            r.texture(n+'_fan_'+str(j),16,10,lambda x,y:scroll(j*10+9-y,x if s<0 else 15-x))
        for i in range(2):
            low=(s==1 and i==1)
            x,y,z=(6.11,12.13,-7.76) if i==0 else (6.21,14.91,-3.89)
            scarf=mane.joint(n+'_cloak_'+str(i),s*x,y,z)
            a=(x,y,z,4.62,1.17,.26,.21)
            if i==0:
                b=(10.17,11.29,-9.44,4.27,1.08,.21,-.21)
                c=(13.21,7.43,-9.57,4.79,.93,.21,.31)
                d=(15.64,6.41,-10.83,5.24,1.07,.2,-.18)
                e=(18.41,6.86,-11.37,5.13,1.04,.24,.17)
                f=(20.16,5.39,-12.91,5.28,.95,.24,.09)
            else:
                b=(10.81,14.57,.14,5.19,1.13,.26,.17)
                c=(15.83,10.68,3.13,5.17,1.28,.24,-.11)
                d=(18.73,9.83,5.44,5.71,1.11,.23,-.19)
                e=(22.64,11.48,7.36,5.42,.99,.24,-.24)
                f=(26.71,10.23,9.17,5.51,.96,.27,-.12)
                if low:
                    c,d,e,f=[(u*.83,v-2.29,w,*end) for u,v,w,*end in (c,d,e,f)]
            tip=scarf.joint(n+'_silk_'+str(i),s*c[0],c[1],c[2])
            cross(scarf,'silkblue',s,a,b,c)
            for j,(p,q) in enumerate(zip((c,d,e),(d,e,f))):
                tile=n+'_fan_'+str(j)
                cross(tip,'silkblue',s,p,q,north=tile,south=tile)
            for part,p,q in ((scarf,a,b),(scarf,b,c),(tip,c,d),(tip,d,e),(tip,e,f)):
                def hem(k,sign):
                    return s*(k[0]+sign*k[3]*k[6]*.46),k[1]+sign*k[3]*.46,k[2]-k[4]*.48
                strip(part,'gold',hem(p,-1),hem(q,-1),.24,.33)
                strip(part,'braid',hem(p,1),hem(q,1),.29,.39)
    mane.hoop('gold',-9.22,10.52,-14.47,2.39,.91,1.35,13,38,309)
    mane.hoop('ring',-9.31,10.52,-15.07,2.01,.53,.34,13,48,304)
    for i in (-1,1):
        taper(mane,'gold',(-9.34,8.92,-14.74,.31),(-9.34+i*1.46,7.22,-14.82,.33),
              (-9.31+i*1.77,6.58,-14.78,.47))
    tassel(mane,'night_knot',(-9.24,7.71,-14.53),'cord',4.54)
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


def footfall(c,kind,s,n,rear,walk):
    """Roll a planted paw flat in the road frame, then convert the
    wrist pose to its moving shoulder frame. A passing leg can pitch
    and draw inward. The other diagonal continues to carry the cat.
    Only the walking and breathing clips receive these corrections.
    """
    upper=('leg_' if rear else 'arm_')+n
    lower=('heel_' if rear else 'toe_')+n
    joints=c.rig.joints
    shoulder=joints[upper]
    foot=joints[lower]
    salute=kind=='yuki' and s==-1 and not rear
    stalk=kind=='kuro' and s==-1 and not rear
    # Sweep, step height, direction of the loaded toes, and shoulder roll.
    stride,rise,opening,swing={
        'yuki':(3.68,2.61,5,18),
        'odie':(2.33,1.54,8,8),
        'freya':(2.17,1.83,3,9),
        'kuro':(4.47,3.14,6,20)
    }[kind]
    periods=32 if walk else 8
    steps={}
    carpus={}
    arms={}

    def dot(a,b):
        return sum(i*j for i,j in zip(a,b))

    def apply(m,v):
        return tuple(dot(a,v) for a in m)

    def delta(a,b):
        return tuple(x-y for x,y in zip(a,b))

    def sample(name,key,t):
        track=c.tracks.get(name,{}).get(key)
        if not track:return ZERO
        u=t*(len(track)-1)
        i=min(int(u),len(track)-2)
        a,b=list(track.values())[i:i+2]
        return tuple(x+(y-x)*(u-i) for x,y in zip(a,b))

    def frame(name,t):
        if not name:return matrix(ZERO),ZERO
        j=joints[name]
        parent,origin=frame(j.data.get('parent'),t)
        pos=apply(parent,add(j.point,sample(name,'position',t)))
        rotate=product(parent,matrix(sample(name,'rotation',t)))
        return rotate,add(origin,delta(pos,apply(rotate,j.point)))

    for i in range(periods+1):
        t=i/periods
        phase=(t+(.5 if s==1 else 0)+(.5 if rear else 0))*2*pi
        crossing=max(0,cos(phase))**2 if walk else 0
        reach=sin(phase) if walk else 0
        # Kuro's left paw reaches across the line of the opposite paw.
        # Yuki makes a half-curled greeting with the same paw in repose.
        lean=-27 if stalk and not walk else -12 if stalk else 0
        angles=(swing*reach,lean+3*s*reach,s*2.7*crossing)
        arms[t]=angles
        parent,origin=frame(shoulder.data['parent'],t)
        limb=product(parent,matrix(angles))
        pivot=add(origin,apply(parent,shoulder.point))
        ankle=add(pivot,apply(limb,delta(foot.point,shoulder.point)))
        pitch=-.89*rise*5*crossing+(-13 if salute and not walk else 0)
        target=matrix((pitch,-s*opening+lean*.5,-s*4*crossing))
        local=product(tuple(zip(*limb)),target)
        carpus[t]=tuple(map(degrees,(atan2(local[2][1],local[2][2]),
                          asin(max(-1,min(1,-local[2][0]))),atan2(local[1][0],local[0][0]))))
        x,y,z=foot.point
        base=y-(6 if salute and walk else 0)
        if salute and walk:
            z+=1.47
        if stalk:
            x+=7.46 if not walk else 2.14
            z-=3.24 if not walk else 1.24
        goal=(x+s*crossing*.46,base+rise*crossing,z-stride*reach)
        steps[t]=apply(zip(*parent),delta(goal,ankle))
    c.rot(upper,arms)
    c.rot(lower,carpus)
    c.move(upper,steps)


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
        gaze={'yuki':(9,52,1),'odie':(6,18,0),'freya':(5,6,-2),'kuro':(-3,22,0)}[kind]
        c.sway('head',(1,4,3) if walk else (2,7 if not seat else 2.3,1.84),.18,
               (1,0,0) if walk else gaze)
        c.sway('chin',(1,0,0),.33)
        if walk and seat:
            c.sway('hips',(0,.62,0),.43,(0,2,0),cycles=2,move=True)
        for s,n in SIDES:
            p=.5 if s==1 else 0
            c.sway('ear_'+n,(s*7.6,s*4.6,s*1.71),p+.19,cycles=1 if s==1 else 2)
            for rear in (False,True):
                footfall(c,kind,s,n,rear,walk)
        for i in range(length):
            bent=kind in ('yuki','odie') and i>=2
            swing=(.43,.66,.36) if bent else (1.7,4,1.41) if not seat else (.41,2.4,.27)
            c.sway('tail_'+str(i),swing,-i*.089)
        for i,n in enumerate(pendants):
            if '_cloak_' in n or '_silk_' in n:
                a=(.87+i%3,4.72,3.29 if walk else 2.11)
            else:
                a=(3+i%5,3,7 if walk else 3.11)
            c.sway(n,a,.33+i*.1,cycles=2 if walk else 1)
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
