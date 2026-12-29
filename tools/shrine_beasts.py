"""The four sacred beasts. The village and companion cats keep their
smaller, familiar models. The trial bodies use four different skeletons.
Coordinates are in model pixels. The shrine robes use custom tiles."""
from math import cos,sin,radians,pi,atan2,degrees,asin
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig,offset,ZERO,SIDES,add
from folk_motion import matrix,product
from shrine_balance import arrange,lid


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
    'shade':'21151f 2a202a 3a2a32 503840 6b4e4e',
    'snow':'b3816c d4aa8b f4d9bb fee8ce fff2db',
    'coat':'32212c 4a343c 64474b 775658 906963',
    'pale':'54393f 715456 957068 ac8474 cba48b',
    'ruff':'734945 a46c53 d4986b eab686 f7d7ac',
    'linen':'b17154 d99c77 edbc95 f9d9b6 ffe9cb',
    'cord':'14151e 152323 21372e 425636 697148',
    'braid':'152324 283d30 535e39 757d4a 97a462',
    'eye':'394621 576121 86973e a2b652 c4dc7e'
}
ODIE={
    'night':'28131d 301819 351719 3d1f24 4a2722',
    'shade':'592515 89341b a4401c b54f24 c5602d',
    'snow':'b9815d d39e77 f3cea9 ffddb8 ffeacb',
    'coat':'823819 b45121 d26b25 e78536 f8994d',
    'pale':'9b491e cb6426 e78a3a f3a058 ffc17c',
    'ruff':'ab5128 db7a32 f3a24e f7c179 ffd99d',
    'peach':'bf6941 db8657 f8b775 ffce8b ffdd9b',
    'honey':'ac4a20 d36c2d e37d35 f09648 f8ac5c',
    'cord':'4d0f1b 691220 87182b a62337 c93941',
    'braid':'711829 8f1e35 b1293c d83747 e65c57',
    'eye':'9e3609 d9710d f99c20 ffc74b fff190'
}
FREYA={
    'shade':'2c2139 372c46 493858 534264 69557d',
    'pupil':'170f23 2c1733 50354c 8a5973 a86c7a',
    'coat':'483953 5b4c6a 756182 836d95 917ca4',
    'pale':'645376 7b6989 95819d a690af b59dbd',
    'ruff':'7e6981 98839c ac94ac b098b2 c6aabd',
    'satin':'604558 876373 ae8e96 cca9af e7d6d7',
    'pearl':'7f6678 b9999d d8c2be f5e1dc fffff2',
    'leaf':'23361d 526328 7c8732 9da138 c9cc4c',
    'ear':'833c60 ac4e76 d7799d f497b4 ffcfd0',
    'cord':'6c273d 9b3a51 bd4c63 d96475 ee8191',
    'braid':'af4357 d65e75 ee8b9e ffaabd ffdada',
    'eye':'204273 335e93 578dc7 77b8ef 99dcfb'
}
KURO={
    'shade':'0b0712 17111f 241929 2e2337 392b43',
    'coat':'130e1b 20172b 342638 413047 4e3a57',
    'pale':'181324 2b2038 3e3048 584064 715d7a',
    'ruff':'36243f 51354a 68425a 885570 a26877',
    'ear':'4e2438 71304d 933d59 ad4c63 cd6c7b',
    'cord':'25132f 3b1f42 572e5a 723868 874977',
    'braid':'451244 5e2959 824372 b16a98 cb8da3',
    'silkblue':'201226 3b233f 4b2953 623661 804678',
    'eye':'b05209 cb7015 e79017 fcb525 ffe467'
}


def court(name,ramp):
    r=Rig('overhaul/'+name,{**FUR,**ramp},{'eye':'eyes','light':'eyes','ring':'glow'})
    def stripes(x,y):
        if y>=15:return ('coat' if ramp==YUKI else 'ruff'),2 if y<17 else 3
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
        eye=skull.joint('smile_'+n,s*3.47,y,z-.81)
        strip(eye,'eye',(s*2.11,y+.78,z-.87),(s*5.68,y+1.37,z-.39),.23,.33)
        taper(eye,'night',(s*1.83,y+.11,z-1.34,.24,.41),
              (s*2.69,y+1.03,z-1.17,.63,.69),(s*4.32,y+1.44,z-.98,.71,.61),
              (s*6.26,y+1.47,z-.66,.57,.59),(s*7.84,y+1.04,z+.11,.17,.31))
        return
    # (face radius, eye line, forward projection, lid aperture)
    profile={
        'yuki':((1.62,.16,-1.11,.18),(2.81,.86,-1.09,2.14),
                (4.31,1.31,-.97,2.39),(5.51,1.61,-.58,1.91),(6.39,2.18,-.04,.12)),
        'kuro':((1.91,-1.01,-1.09,.16),(2.61,-.21,-1.07,1.91),
                (3.83,.57,-.92,2.61),(4.76,1.17,-.63,1.87),(5.66,2.17,.06,.1)),
        'freya':((1.58,.41,-1.28,.17),(2.52,.95,-1.14,2.34),
                 (4.09,1.29,-1.01,2.97),(5.52,1.59,-.61,2.29),(6.43,2.11,-.29,.17))
    }[kind]
    lid(skull,s,n,kind,y,z,profile)
    for fill in (False,True):
        stations=[]
        for u,v,w,h in profile:
            stations.append((u,y+v,z+w+(.53 if not fill else 0),h+(.61 if not fill else 0),
                             1.33 if not fill else .66,.17))
        cross(skull,'eye' if fill else 'night',s,*stations,**({'north':'jade_'+n} if fill else {}))
    v,w,h={'yuki':(1.27,1.04,2.22),'kuro':(.61,.47,2.26),'freya':(1.29,.99,2.61)}[kind]
    xp=s*3.89
    bands(skull,'night',R(y+v-h*.5,w*.24,.27,.03,xp,z-1.43),R(y+v,w,.55,.11,xp,z-1.47),
          R(y+v+h*.46,w*.71,.41,.07,xp,z-1.39))
    lash=[(u*s,y+c+t*.5+.25,z+a-.34,.41 if i==0 else .53,.48)
          for i,(u,c,a,t) in enumerate(profile)]
    taper(skull,'night',*lash,(s*7.67,y+profile[-1][1]+.79,z+.11,.12,.24))
    d=.28 if kind=='kuro' else .51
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
    width=20.66 if warm else 18.01 if rounder else 15.26
    depth=10.86 if sleek else 12.72
    bands(skull,('shade','coat','coat','coat','coat','coat'),
          R(y-6.31,width*.56,depth*.65,1.72,0,z+5.02),
          R(y-4.46,width*.89,depth*.89,2.89,0,z+4.92),
          R(y-2.23,width*1.03,depth,3.53,0,z+5.72),
          R(y+2.14,width*.93,depth,3.01,0,z+6.19),
          R(y+5.51,width*.78,depth*.84,2.67,0,z+6.42),
          R(y+7.16,width*.47,depth*.57,1.84,0,z+6.29),
          R(y+7.63,width*.26,depth*.37,1.37,0,z+6.17))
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
        xp,yp=(7.26,11.42) if sleek else (8.87,10.43) if rounder else (10.37,10.52) if warm else (8.77,11.69)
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
            # Whiskers on the medallion side graze the pin's upper edge.
            dx=3 if rounder else (5.33 if s<0 else 2.41) if sleek else 0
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
        b=z-3.67-max(0,w-5.89)*.77+abs(i)*.58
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
            'yuki':(5.7,16.51,-6,6.47,-11.91+s*.39),
            'odie':(8.4,8,-5,5.13,-13-s*.69),
            'freya':(4.76,16.84,-5,2.81,-7.4),
            'kuro':(4.6,11,-5.9,6.51,-11+s*6.51)
        }[kind]
        shoulder=(5*s,h,d)
        wrist=(s*dx,4+lift,dz)
        j=chest.joint(front,*shoulder)
        palm=j.joint('toe_'+n,*wrist)
        x=s*dx
        if kind=='freya':
            bands(j,('coat','coat','coat','pale'),R(3.24,4.14,4.63,1.18,x,dz),
                  R(7.21,4.47,5.36,1.43,x,dz+.19),R(13.39,4.71,5.61,1.55,s*3.41,d-1.61),
                  R(16.81,5.81,6.72,1.91,s*4.27,d-.47),R(20.68,4.87,5.47,1.43,s*3.79,d))
            bevel(j,'silver',x,5.03,dz,5.06,2.49,5.41,.27)
            for y in (3.91,6.16):bevel(j,'glint',x,y,dz,5.17,.27,5.48,.26)
            petal(j,x,5.01,dz-2.82,.48,'glint','pearl')
        elif kind=='kuro':
            mid=(s*5.74,7.73,-9.69) if s==-1 else (s*5.79,6.17,-2.25)
            taper(j,('shade','coat'),(*shoulder,6.81,6.93),(*mid,5.48,5.74),(*wrist,4.06,4.38))
            strip(j,'shade',offset(shoulder,y=1,z=-.4),offset(mid,y=.19,z=-1.65),
                  4.63,4.89,end=(3.91,3.17))
            if s==-1:
                taper(j,'coat',(*offset(mid,x=-.94,z=.67),4.54,4.68),
                      (*offset(mid,x=-.43,y=-.73,z=-4.31),3.91,3.76),
                      (*offset(wrist,x=-.37,z=1.47),3.39,3.36))
        elif kind=='odie':
            keel(j,'coat',(1,7*s,6.31,8.21,8.11,.28),(-7,7.53*s,5.97,9.93,8.81,.33),
                 (dz-.11,6.52*s,5.12,9.43,8.11,.29),(dz-2.17,5.71*s,4.01,7.22,6.12,.34),
                 north='tabby',east='tabby',west='tabby')
            for i in range(2):
                bevel(j,'shade',s*10.02,5,-7.56-i*3.14,3.14,6.52,1.21,.27,rx=-23)
        else:
            elbow=(s*6.6,13.46,-6.61) if lift else (s*6.09,8.97,-8.34)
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
            'yuki':(5.71,16.94,11.17,7.87,13.41-s*2.47),
            'odie':(9,8,9.26,8.51,5.41+s),
            'freya':(5.84,8,4,6.03,4.84),
            'kuro':(5.47,16.42,10,6.73,15.94-s*2.87)
        }[kind]
        hip=hips.joint(rear,s*px,hy,hz)
        ankle=hip.joint('heel_'+n,s*tx,5,tz)
        suit='tabby' if kind in ('yuki','odie') else 'coat'
        if hy>10:
            knee=(s*px,hy-5.61,hz-2.36)
            foot=(s*tx,4,tz)
            heel=(s*(tx+.21),7.11,tz+1.13)
            if kind=='kuro':
                knee=s*(px+.89),hy-5.17,hz-1.96-1.11*s
                heel=s*(tx+.37),6.63,tz+.29
            if kind=='yuki':
                knee=s*(px+1.32),hy-4.69,hz-.36-.53*s
                heel=s*(tx+.11),6.34,tz+.74
            bands(hip,'coat',R(hy-7.34,5.11,7.12,1.33,knee[0],knee[2]),
                  R(hy-.31,8.77,11.43,3.31,s*px,hz),
                  R(hy+3.98,6.61,8.48,2.42,s*(px-.91),hz+.97),
                  R(hy+5.45,2.83,4.54,.96,s*(px-1.42),hz+1.17),east=suit,west=suit,north=suit)
            taper(hip,('coat','shade'),(*knee,5.74,6.48),(*heel,4.71,5.47),(*foot,4.23,4.41))
            if kind=='kuro':
                taper(hip,'coat',(*offset(knee,x=s*.67,y=1.57,z=.89),5.67,6.38),
                      (*offset(knee,x=s*.71,y=-1.28,z=3.19),4.97,5.41),
                      (*offset(heel,x=s*.37),3.23,3.37))
            if kind=='yuki':
                strip(hip,'shade',offset(heel,y=-.54),offset(heel,y=.94),5.01,4.91)
                taper(hip,('coat','shade'),(*offset(knee,x=s*1.19,y=2.38),5.17,5.26),
                      (*offset(knee,x=s*1.38,z=2.01),4.76,5.21),(*offset(heel,x=s*.91,y=1),3.33,3.92))
                for i in range(3):
                    strip(hip,'shade',(s*(9.63-i*.37),16.47-i*2.37,10.14+i),
                          (s*(9.06+i*.16),13.31-i*2.61,7.61+i*2.43),2.31,3.61,end=(.66,.86))
        else:
            w=9.19 if kind=='freya' else 11.58
            bands(hip,('shade','coat','coat','coat'),R(1.15,w*.67,8.81,2.61,s*tx,tz+1.02),
                  R(2.21,w*.96,11.31,3.17,s*tx,tz),R(6.9,w,11.74,3.31,s*tx,hz),
                  R(10.94,w*.84,9.56,2.72,s*px,hz+.51),R(13.67,w*.47,6.11,1.67,s*px,hz+1.11),
                  east=suit,west=suit,north=suit)
        pad(ankle,'shade' if kind=='freya' else toe_mat,s*tx,0,tz,5.89)


def fan(piece,i,p,q,w,e):
    # A high plume swept over itself. Lay a tapered tuft across the
    # boundary of successive links, so bending reveals the dark undercoat.
    color=('coat','shade','coat','shade','coat','shade','shade')[i]
    strip(piece,color,p,q,w,w*.91,end=(e,e*.96),lap=min(w,e)*.47)
    if i<4:
        for j in (-2,-1,0,1,2):
            a=radians(43*j+33)
            x,z=-sin(a),-cos(a)
            broad=3.43+.59*(i%2)
            taper(piece,('coat','shade','shade') if (i+j)%2 else ('shade','coat','coat'),
                  (*offset(q,x=x*e*.22,y=1.67,z=z*e*.22),broad,4.21),
                  (*offset(q,x=x*e*.39,y=-.54,z=z*e*.39),broad,3.94),
                  (*offset(q,x=x*e*.51,y=-2.66,z=z*e*.51),broad*.67,3.37),
                  (*offset(q,x=x*e*.56,y=-5.13-(j%2)*.61,z=z*e*.56),.43,.87))
        taper(piece,'shade' if i%2 else 'pale',(*offset(p,x=-w*.47),2.89,3.46),
              (*offset(q,x=-e*.39,y=1.1,z=-e*.31),2.87,4.39),
              (*offset(q,x=-e*.16,y=2.31,z=-e*.59),.33,1.03))
        return
    if i==4:
        taper(piece,'linen',(*offset(p,y=1.11,z=.36),7.59,8.33),
              (*offset(q,y=.17,z=-.11),7.91,8.41),(*offset(q,y=2.69,z=-.24),6.81,6.97))
        for j in (-1,0,1):
            taper(piece,'linen' if j else 'snow',(*offset(q,x=j*2.31,y=2.76,z=-.19),3.29,4.67),
                  (*offset(q,x=j*2.13,y=.18,z=-2.87),3.57,4.33),
                  (*offset(p,x=j*2.26,y=1.07,z=-5.49),2.93,3.67),
                  (*offset(p,x=j*2.41,y=-1.24+.57*j,z=-5.12),.47,.73))
    if i in (5,6):
        # A single broad, pale, swept crest and a lower black hook.
        for j in range(-2,3):
            z=j*1.81
            warm='snow' if j in (0,1) else 'linen'
            a=offset(p,x=1.17,y=2.09-.46*abs(j),z=z)
            b=offset(p,x=-1.81,y=3.3-.37*abs(j),z=z)
            u=offset(q,x=-.43,y=2.81-.46*abs(j),z=z*.91)
            v=offset(q,x=-2.31,y=1.79-.39*abs(j),z=z*.83)
            taper(piece,(warm,warm,'linen' if i==5 else 'pale'),(*a,4.14,3.34),
                  (*b,3.71,3.14),(*u,2.84,2.86),(*v,.52,.97))
            if i==6:
                taper(piece,'shade',(*offset(p,z=z*.83),4.46,3.19),
                      (*offset(q,x=1.84,y=.91,z=z*.74),3.76,2.37),
                      (*offset(q,x=-.36,y=-.81,z=z*.61),1.91,2.14),
                      (*offset(q,x=-.79,y=-2.34-.31*j,z=z*.54),.37,.76))


def tail(hips,kind,chain):
    piece=hips
    widths={
        'yuki':(6.94,8.77,10.41,10.07,9.46,9.38,8.41,3.43),
        'odie':(9.18,12.47,12.01,11.59,10.64,10.58,9.33,8.11,7.22,4.71),
        'freya':(4.23,4.29,4.47,4.64,4.91,5.04,5.17,4.63),
        'kuro':(3.33,3.36,3.44,3.27,3.19,3.07,2.98,2.85,2.73,2.37,.89)
    }[kind]
    for i,(p,q) in enumerate(zip(chain,chain[1:])):
        piece=piece.joint('tail_'+str(i),*p)
        thick=kind in ('yuki','odie')
        w,e=widths[i:i+2]
        if kind=='yuki':
            fan(piece,i,p,q,w,e)
            continue
        if thick:
            mat=('coat','shade','coat','shade','honey','peach','peach','honey','ruff')[i]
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
                r=8.93-8.42*t
                depth=4.29+3.59*t
                return (-14.27-.814*r*cos(a)-.581*depth,26.16+r*sin(a),
                        13.81+.581*r*cos(a)-.814*depth)
            if i==4:
                def rosette(y,w,d,bevel):
                    return R(26.16+y,w,d,bevel,-14.27,13.81)
                bands(piece,('shade','honey','coat','honey'),
                      rosette(-5.31,14.73,14.57,4.63),rosette(-1.67,17.44,17.31,5.56),
                      rosette(2.87,16.91,16.77,5.66),rosette(5.11,12.84,12.97,4.16),
                      rosette(6.13,8.61,9.11,2.71),rx=-90,ry=36,pivot=(-14.27,26.16,13.81))
            for j in range((i-2)*3,(i-1)*3):
                t=j/21
                a,b=crest(t),crest((j+1)/21)
                d=5.11-3.07*t
                strip(piece,'shade',offset(a,x=.21,y=-.81,z=.69),offset(b,x=.21,y=-.81,z=.69),
                      d*1.53,d*1.27,end=(d*1.43,d*1.16),lap=.73)
                strip(piece,'peach' if t>.31 else 'ruff',a,b,d,d,end=(d*.98,d*.98),lap=.61)
                u=offset(a,x=-d*.29,y=.13,z=-d*.38)
                v=offset(b,x=-d*.29,y=.13,z=-d*.38)
                strip(piece,'peach' if t>.17 else 'honey',u,v,d*.81,d*.76,
                      end=(d*.79,d*.69),lap=.61)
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
    keel(hips,('shade','coat','coat','coat'),(20.86,0,15.71,8.76,8.67,.29),
         (16.31,0,15.84,16.67,14.44,.31),(11.46,0,15.46,16.87,14.16,.34),
         (5,0,15.68,16.24,14.29,.32),(-3,0,16.02,15.07,15.74,.31),west='tabby',east='tabby')
    bands(chest,('shade','coat','coat'),R(8.74,7.91,9.56,2.26,0,-3.26),
          R(13.38,15.41,14.78,4.04,0,-3.45),R(18.43,18.91,16.47,4.81,0,-4.14),
          R(24.13,13.07,12.84,3.64,0,-6.21))
    bands(mane,('pale','ruff','snow'),R(11.07,6.87,6.9,1.94,0,-9.11),
          R(16.11,17.31,12.32,3.67,0,-8.21),R(21.86,20.07,14.11,3.91,0,-7.75),
          R(25.15,14.61,11.94,3.16,0,-8.04))
    bands(mane,('coat','coat','shade'),R(15.96,14.41,10.11,3.07,0,-3.79),
          R(21.74,18.44,13.27,4.21,0,-4.49),R(24.81,16.67,12.31,4.09,0,-5.31),
          R(28.81,10.31,9.63,3.13,0,-7.17))
    face(head,-17.26,26.41,'yuki')
    for s,n in SIDES:
        for i in range(4):
            x=s*(5.79+i*1.14)
            taper(mane,'shade' if i%2 else 'coat',(x*.71,27.21-i*.66,-7+i*.33,3.81,4.21),
                  (x,23.53-i*.43,-6.81,4.63,5.34),
                  (x+1.09*s,20.13,-5,5.19,5.71),(x+3.33*s,14+i*.94,-4,.47,1.31))
            taper(mane,'shade' if i%2 else 'pale',(x,26-i*2.01,-8,4.11,4.57),
                  (x+2.14*s,22-i*1.85,-8.77,3.45,3.72),(x+3.99*s,20-i*1.87,-8.34,.29,.61))
            # Each side of the cream bib overlaps the following lock.
            a=s*(1+i*2.81)
            x=s*(.17+i*2.81)
            taper(mane,'snow' if i%2==0 else 'linen',(a,21.36,-11.46,4.41,4.83),
                  (x,15+i*.86,-12.77,3.71,4.56),(x-.81*s,8.24+i*1.22,-12.04,.42,.67))
            taper(mane,'snow',(s*(1.62+i*2.71),21.17-i*.21,-12.73,4.53,4.16),
                  (x+s*.36,18.36+i*.47,-14.31,3.67,3.46),(x-.73*s,14.61+i*1.36,-15.37,.31,.56))
            z=-1.1+i*4.36
            taper(hips,'coat' if i%2 else 'shade',(s*7.47,19.82,z,3.42,4.63),
                  (s*7.96,13.64,z+1.62,3.46,3.66),(s*9.23,10.23,z+3.81,.43,.57))
        for i in range(3):
            # Fine cream locks fall toward the knot, across the larger
            # shoulder tufts. A second layer is visible from behind.
            x=s*(3.41+2.67*i)
            taper(mane,'linen' if i%2 else 'snow',(x,22.31,-10.46,3.71,3.73),
                  (x-s*.69,19.41,-12.67,3.67,4.26),(x-2.11*s,15.61+i*1.37,-14.57,.41,.74))
            z=7.17+i*4.47
            taper(hips,'shade',(s*5.47,21.96,z,4.94,3.64),
                  (s*8.03,17.46,z+.91,3.77,2.97),(s*9.14,13.69,z+3.37,1.93,2.33),
                  (s*9.71,11.86,z+4.94,.42,.81))
            taper(hips,'coat' if i%2 else 'pale',(s*5.87,20.61,z+2.13,4.56,3.36),
                  (s*8.14,16.47,z+2.77,3.61,3.07),(s*9.87,12.01,z+5.19,.33,.61))
        for j in range(4):
            x=1.71+j*2.11
            taper(head,'snow' if j<2 else 'linen',(s*x,24.11-j*.36,-13.37,3.77,4.37),
                  (s*(x+.47),21.11-j*.33,-13.91,3.47,3.89),
                  (s*(x-.14),19.07+.29*j,-14.78,2.91,3.34),
                  (s*(x-1.26),15.87+j*.97,-15.34,.31,.66))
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
    mane.translate(0,2.86,-.11)
    paws(hips,chest,'yuki')
    k=tail(hips,'yuki',[(0,15,15),(-3.27,17.17,20.1),(-8.1,20.25,22.1),(-11.86,25.7,20.39),
                       (-9.64,30.16,18.51),(-10.74,34.44,14.87),(-15.31,35.11,15.67),(-21.62,32.37,15.01)])
    r.joints['tail_0'].translate(.84,.11,-.61)
    shrine_moves(r,'yuki',k)
    return r


def guardian_odie():
    r=court('guardian_odie',ODIE)
    hips=r.root.joint('hips',0,11,8)
    chest=hips.joint('chest',0,10,1)
    mane=chest.joint('mantle',0,12,-6)
    head=mane.joint('head',0,16,-10)
    bands(hips,('ruff','coat','coat','pale','coat'),R(.36,24.83,24.47,6.19,0,7.77),
          R(3.36,30.17,28.11,8.13,0,7.16),R(10.61,31.77,29.57,9.24,0,6.81),
          R(16.13,28.11,26.91,8.77,0,6.39),R(20.46,19.13,18.01,5.73,0,6.17),
          R(22.21,9.84,9.63,3.11,0,5.39),east='tabby',west='tabby',south='tabby')
    bands(chest,('ruff','coat','pale'),R(.63,18.61,11.73,3.71,0,-6.17),
          R(5.55,24.72,17.13,4.37,0,-6.21),R(12.84,24.21,16.83,5.33,0,-5.62),
          R(17.76,17.41,12.31,3.64,0,-4.18))
    cut(mane,'cord',R(7.86,22.48,14.73,3.71,0,-8.24),R(13.61,27.33,18.41,4.81,0,-7.41))
    face(head,-17.58,17.91,'odie')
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
            taper(mane,'snow',(s*(2.77+i*2.37),14.17,-13.82,4.77,4.61),
                  (s*(2.49+i*3.11),11.87,-15.53,4.43,3.29),(s*(.83+i*3.31),9.48+i*.96,-17.61,.59,.94))
            taper(mane,'peach',(s*(6.81+i*2.11),14.76+i*.66,-11.87,3.87,4.51),
                  (s*(7.32+i*2.06),12.13+i*.73,-14.07,3.73,3.61),
                  (s*(8.47+i*2.33),11.19+i*.98,-15.13,.71,.87))
        # A rounded rump under the tail. The pad of fur wraps around
        # the flank and the stripes narrow before the pale lower edge.
        cross(hips,('coat','coat','honey'),s,(7.67,10.64,8.21,20.07,22.64,.29),
              (12.17,9.73,8.91,18.17,21.73,.31),(15.37,8.96,9.24,14.91,16.73,.31),
              (16.61,8.13,9.87,9.41,10.21,.31))
        for k in range(4):
            z=1.19+4.39*k
            dx=abs(k-1.64)*.87
            taper(hips,'coat',(s*(12.61-dx),16.18,z,6.18,5.44),
                  (s*(14.71-dx),13.34,z+1.16,5.33,5.41),
                  (s*(15.37-dx),10.11,z+2.21,4.21,4.87),
                  (s*(15.77-dx),7.88+.61*(k%3),z+3.51,.39,1.13))
            taper(hips,'shade',(s*(9.17-dx),20.03,z+.79,3.91,2.81),
                  (s*(13.64-dx),16.67,z+1.91,2.61,2.71),
                  (s*(15.67-dx),13.08,z+3.42,.77,1.04),
                  (s*(16.03-dx),11.69,z+3.74,.11,.21))
            taper(hips,'pale',(s*(13.31-dx),13.11,z+2.61,3.44,2.91),
                  (s*(15.77-dx),11.37,z+2.28,2.97,2.77),
                  (s*(16.14-dx),9.31,z+1.43,.43,.56))
        robe=mane.joint('robe_'+n,-12,15,-8)
        x=-12.91+s*2.81
        bands(robe,'cord',R(3.11,5.84,2.56,.52,x-.64,-15.01),
              R(9.46,5.71,2.94,.72,x,-13.57),R(13.11,5.44,3.04,.68,x+.69,-10.65),
              north='blossom')
        for j in (-2,-1,0,1,2):
            strip(robe,'braid',(x-.59+j*1.02,3.53,-15.24),(x-.71+j*1.34,.99,-15.91),.61,1.13,
                  end=(1.01,1.22))
    head.translate(0,.58,-.93)
    paws(hips,chest,'odie')
    k=tail(hips,'odie',[(0,13,16),(-7.91,15.84,21),(-14,19.4,18.87),(-18.81,22.3,17.31),
                        (-19.81,27.18,15.34),(-16.93,30.19,14.61),(-11.96,30.13,12.49),
                        (-8.54,26.31,11.94),(-11.14,23.87,10.54),(-14.08,24.87,9.47)])
    r.joints['tail_0'].translate(1.93,.26,-1.74)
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
    bands(chest,('coat','coat','shade'),R(5,10.52,10.09,2.91,0,.51),
          R(14.34,13.47,12.76,3.71,0,-1.21),R(19.51,14.47,13.53,3.81,0,-1.96),
          R(24.49,10.21,11.61,2.91,0,-2.67))
    bands(chest,'pale',R(10.68,3.51,3.67,1.12,0,-5.89),
          R(16.47,9.17,5.71,1.61,0,-5.82),R(19.52,5.38,4.97,1.62,0,-5.28))
    # A continuous neck through the rotating chin, including the sloped
    # underside, so the collar never has daylight above its front lip.
    bands(mane,('coat','coat','pale'),R(17.64,10.01,10.64,3.04,0,-3.39),
          R(20.12,12.76,12.06,3.47,0,-3.37),R(22.46,13.92,12.84,3.63,0,-3.83),
          R(25.97,13.93,13.17,4.01,0,-5.06))
    face(head,-11.91,27.83,'freya')
    # A flowering kanzashi that sways independently of the collar.
    sprig=head.joint('sakura',8,34,-7)
    for x,y,z,w in [(9.17,30.07,-11.58,1.47),(10.13,32.38,-9.41,.97),(6.81,33.39,-10.91,1.61)]:
        petal(sprig,x,y,z,w)
        for s in (-1,1):
            bevel(sprig,'light',x+s*w*.28,y+w*.19,z-.42*w,.23,.21,.21)
    for x,y,z,dx in [(6.99,33.61,-9.19,-2.93),(10.59,30.46,-9.78,3.41)]:
        taper(sprig,'leaf',(x,y,z,.82),(x+dx*.6,y+.92,z-.31,1.46),(x+dx,y+1.23,z-.66,.21))
    for i in range(3):
        x=8.84+i*1.06
        z=-9.47+i*.57
        strip(sprig,'gold',(x-.71,31.41,z),(x+.21,26-i,z-.88),.26,.29)
        for y in (27.91-i,24.84-i):
            bands(sprig,('cord','braid'),R(y-.92,.51,.68,.17,x,z-.86),
                  R(y,1.26,1.36,.36,x,z-.79),R(y+.84,.63,.77,.19,x,z-.61))
    bands(mane,'cord',R(18.24,13.78,13.49,3.87,0,-2.97),
          R(19.84,14.03,13.91,4.11,0,-2.97),R(21.73,13.81,13.79,4.07,0,-2.97))
    for j in (-1,1):
        bevel(mane,'braid',0,20+j*1.51,-2.96,14.07,.37,14.16,.29)
        petal(mane,j*3.98,20,-9.71,.72,'braid','snow')
        petal(mane,j*6.64,20,-7.37,.67,'braid','snow')
    bell=mane.joint('suzu',0,20,-10.21)
    bell.hoop('gold',0,19,-10.66,1.44,.66,1.13,10)
    bands(bell,('satin','satin','pearl','pearl','satin','pearl'),
          R(10.84,2.21,2.26,.61,0,-11.36),R(11.96,5.69,5.81,1.62,0,-11.37),
          R(13.91,6.86,7.21,2.17,0,-11.36),R(14.62,6.97,7.24,2.17,0,-11.36),
          R(16.46,5.96,5.77,1.74,0,-11.41),R(17.37,3.28,3.26,1.01,0,-11.41),
          R(18.36,1.79,1.93,.56,0,-11.41))
    bevel(bell,'pearl',0,14.26,-11.46,7.53,.51,7.96,.29)
    bevel(bell,'night',0,12.86,-15.03,1.24,.86,1.26,.31,rx=-90)
    taper(bell,'night',(0,12.83,-15.14,.38),(.29,11.79,-14.37,.41),(.91,10.91,-12.47,.32))
    bevel(bell,'light',1.14,15.97,-14.54,.81,.89,.47,rz=-23)
    bevel(bell,'glint',.67,16.29,-14.57,.87,.51,.48,rz=-13)
    for s,n in SIDES:
        taper(bell,'cord',(s*1.56,18.61,-10.37,.74),(s*3.54,17.33,-10.63,.71),
              (s*4.13,12.79,-11.91,.69))
        tassel(bell,'ribbon_'+n,(s*4.13,12.84,-11.91),'braid',5.19)
    mane.translate(0,1.98,.21)
    paws(hips,chest,'freya')
    k=tail(hips,'freya',[(0,7.81,11),(5.47,9.31,9.31),(10.31,10.83,7.14),
                          (13.31,8.47,2.51),(13.91,4.61,-2.61),(11.94,3.84,-6.86),
                          (9.11,3.59,-8.71),(7.43,3.4,-9.41)])
    shrine_moves(r,'freya',k)
    return r


def guardian_kuro():
    r=court('guardian_kuro',KURO)
    hips=r.root.joint('hips',0,17,10)
    chest=hips.joint('chest',0,14,0)
    mane=chest.joint('mantle',0,12,-6)
    head=mane.joint('head',0,13,-9)
    keel(hips,('shade','coat','coat','shade'),
         (17.81,0,16.87,6.83,6.63,.31),(12.86,0,17.51,13.18,12.89,.29),
         (7,0,16.73,12.41,12.23,.29),(2.61,0,13.99,11.06,10.18,.29),
         (-3.76,0,12.37,12.53,10.92,.31))
    keel(chest,'shade',(5.13,0,14.26,10.47,9.73,.32),
         (-3.46,0,12.18,14.16,11.14,.29),(-11.73,0,11.47,10.84,9.68,.27))
    face(head,-17.61,14.67,'kuro')
    for s,_ in SIDES:
        taper(head,'coat',(s*6.16,17.56,-14.96,2.94,3.61),
              (s*7.49,15.34,-14.61,2.36,3.11),(s*8.64,14.69,-14.04,.54,.91))
        taper(head,'shade',(s*6.27,14.51,-15.14,2.64,3.11),
              (s*7.89,13.78,-14.81,2.67,2.97),(s*8.69,12.91,-14.29,.34,.71))
        taper(hips,'pale',(s*.34,22.04,15.74,.76),(s*2.21,23.26,11.86,1.17),
              (s*2.34,22.24,7.26,.84),(s*2.54,19.42,4.21,.33))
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
                c=(13.21,7.7,-9.57,4.79,.93,.21,.31)
                d=(15.64,6.83,-10.83,5.24,1.07,.2,-.18)
                e=(18.41,6.49,-11.37,5.13,1.04,.24,.17)
                f=(20.16,4.46,-12.91,5.28,.95,.24,.09)
                if s<0:
                    c=(13.31,7.71,-8.97,4.79,.93,.21,.31)
                    d=(15.97,6.27,-8.79,5.19,1.07,.2,-.18)
                    e=(18.91,5.61,-8.61,5.13,1.04,.24,.17)
                    f=(21.17,4.39,-8.41,5.21,.95,.24,.09)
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
    taper(mane,'cord',(-7.91,13.03,-9.44,3.84),(-10.62,11.53,-11.43,3.23),
          (-12.39,10.43,-11.17,2.17))
    moon=mane.joint('crescent',-9.22,10.52,-14.47)
    moon.hoop('gold',-9.22,10.52,-14.47,2.12,1.07,1.35,13,214,501)
    moon.hoop('ring',-9.31,10.52,-15.07,1.71,.57,.34,13,228,484)
    for i in (-1,1):
        taper(moon,'gold',(-9.34,8.92,-14.74,.31),(-9.34+i*1.46,7.22,-14.82,.33),
              (-9.31+i*1.77,6.58,-14.78,.47))
    for j in range(3):
        bevel(moon,'gold',-7.89+.23*j,8.47-j*.84,-14.94,.63,.89,.47,.22,rz=21)
        bevel(moon,'cord',-7.89+.23*j,8.47-j*.84,-15.21,.22,.43,.22,.21,rz=21)
        strip(moon,'gold',(-10.47-j*.23,8.24-j*.69,-14.74),(-10.74-j*.26,7.61-j*.71,-14.91),.29,.31)
    tassel(moon,'night_knot',(-9.24,7.71,-14.53),'cord',4.33)
    moon.translate(-3.51,-.31,2.37)
    paws(hips,chest,'kuro')
    k=tail(hips,'kuro',[(0,17,14),(-4,15,18),(-9,17,21),(-13,22,21),(-13.84,28,19.91),
                        (-11.47,33,17.81),(-6.44,35.67,16.37),(-1.41,35,15),
                        (2.29,31.71,14.19),(1.71,28.69,13.47),(-1.34,29.77,14.37)])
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
        # Broad forepaws pass nearer the ground. Odie flexes his longer
        # toes upwards until they clear the street.
        arc=.69 if kind=='odie' and not rear else .89
        pitch=-arc*rise*5*crossing+(-13 if salute and not walk else 0)
        target=matrix((pitch,-s*opening+lean*.5,-s*4*crossing))
        local=product(tuple(zip(*limb)),target)
        carpus[t]=tuple(map(degrees,(atan2(local[2][1],local[2][2]),
                          asin(max(-1,min(1,-local[2][0]))),atan2(local[1][0],local[0][0]))))
        x,y,z=foot.point
        base=y-(6 if salute and walk else 0)
        if salute and walk:
            z+=1.47
        if stalk:
            x+=6.39 if not walk else 2.14
            z-=3.71 if not walk else 1.24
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
        gaze={'yuki':(4.36,60,1.21),'odie':(1.44,31.73,-1.41),'freya':(-3,4,-1),'kuro':(-5.21,39,1.41)}[kind]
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
        # Turn away from heavy adornments as the guardian yields. The
        # hanging knot and spiral roll over the back instead of under it.
        side=-1 if kind in ('odie','yuki') else 1
        c.attack('hips',(rise*.48,-turn*.56,-lead*6),(drop*.45,turn*.51,63*side if dead else lead*8),
                 (drop*.22,turn*.18,80*side if dead else -lead*3))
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
            # Odie carries the tight curl on the first two links. Keep
            # its inner loops together when the base whips around.
            flex=.17 if kind=='odie' and i>=2 else 1
            def tip(*vec):
                return tuple(x*flex for x in vec)
            c.attack('tail_'+str(i),tip(i*.36,-curl*.47,3-i),tip(3-i*.42,curl*(.57-i*.026),.6*lead*i),
                     tip(-2,-curl*.2,lead*i*.52))
        for i,n in enumerate(pendants):
            d=-1 if 'left' in n else 1
            f=41 if n=='suzu' else 27 if kind=='kuro' else 15
            c.rot(n,{0:ZERO,.31:(f*.38,0,-d*18),.53:(f*.18,0,-d*13),.62+.013*i:(-f,turn*.56,d*17),
                     .84:(f*.45,-turn*.43,-d*12),1:ZERO})

    arrange(r,kind)
