"""The glacier pride. This skeleton belongs to the giant alone.
Its looping tail is a chain of tapered spotted vertebrae. The dark
rosettes and the tapered markings around the eyes are atlas tiles."""
from math import atan2, cos, degrees, hypot, sin, radians
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig, ZERO, SIDES, offset, backhand


def giant_matriarch():
    r=Rig('overhaul/giant_matriarch',{
        'smoke':'4a406d 6f6294 988eb7 c5bcd4 e2d8e4',
        'kit':'756d99 a995b0 d8c6d1 eedee0 fdf2ec',
        'milk':'907e94 bfa7b2 e7d2d1 fcebe3 fffbfd',
        'indigo':'221c42 30294d 403b61 524a73 7c7697',
        'jet':'0f1123 161330 272447 333660 4f4e77',
        'gum':'221222 40192c 582832 8b364c c0616c',
        'ear':'673550 99495c c97889 f2abb4 ffe0d9',
        'tusk':'aa8c88 dcbf9f fae6ca fff1dc fffaf0',
        'ridge':'0e1a42 203765 345799 5887ce 81acf3',
        'icicle':'283e83 4568aa 78b3ef b5daff e2f6ff',
        'ice':'4264ac 779dde b0dcff cfefff f1feff',
        'blue':'0a306a 08539e 098fde 44c2ff a8f2ff',
        'flare':'269bfa 64cdff 8fe5ff d2f3ff f8feff',
        'stare':'1392be 1adcee 27fffc 9bffff f0ffff',
    },{'blue':'glow','stare':'eyes','flare':'glow'})
    # Stagger the large split rosettes. One narrow line of little dots
    # crosses the bridge of the nose. Keep the chin and belly light.
    def coat(x,y):
        for u,v in ((3,5),(11,2),(12,11),(4,15),(20,5),(21,14)):
            d=(x-u)**2+(y-v)**2
            if 3<=d<11 and (x-u,y-v)!=(2,-1):
                return 'indigo',1+(x+y)%6//4
            if d<3:return 'smoke',3
        if (x+17*y)%149==67:return 'indigo',2
        return 'kit',2+int((x//3+2*(y//2))%4!=0)
    for key,w,h in [('trunk',23,17),('shoulder',14,13),('spine',11,11),
                    ('flank',16,11),('spot',10,10),('hock',9,16)]:
        r.texture(key,w,h,coat)
    def scarf(x,y):
        if (x-5)**2+(y-5)**2 in (4,5,8,9,10,13) and (x,y)!=(2,4):return 'indigo',1+(x+y)%4//2
        if x+y in (0,1) or x==9 and y==7:return 'indigo',2
        return 'kit',2+(x+y//3)%5//2
    r.texture('ring',11,11,scarf)
    def cheek(x,y):
        if (x-7)**2+(y-6)**2>43:return 'milk',2
        if (x,y) in ((3,2),(7,1),(11,2),(6,4),(8,4),(2,6),(12,6),(5,8),(9,8)):
            return 'indigo',2
        return 'kit',2+(y<9)
    r.texture('muzzle',15,12,cheek)
    # The hips sit above the head. The spine drops forward in a hanging arc.
    rump=r.root.joint('croup',0,19,14)
    ribs=rump.joint('ribs',0,20,2)
    throat=ribs.joint('mantle',0,22,-11)
    head=throat.joint('face',0,23,-18)
    keel(rump,('kit','kit','milk'),(24.46,0,22.47,9.81,10.67,.31),
         (18.77,0,22.47,17.71,16.84,.29),(12.71,0,23.34,17.76,17.19,.31),
         (4.41,0,22.13,13.11,11.13,.29),east='shoulder',west='shoulder',north='flank',south='shoulder')
    keel(ribs,'kit',(19.91,0,21.68,13.42,11.81,.28),(9.43,0,20.43,13.44,11.73,.27),
         (1.26,0,20.23,15.43,14.34,.29),(-7.39,0,19.74,19.17,18.13,.27),
         (-16.46,0,20.41,13.36,15.23,.31),east='flank',west='flank',north='shoulder',south='shoulder')
    keel(ribs,'milk',(17.36,0,17.19,8.01,3.36,.25),(5,0,15.44,10.11,3.87,.27),
         (-7.81,0,12.96,11.17,5.39,.22))
    keel(throat,('ridge','icicle'),(-6,0,21.11,18.74,19.46,.33),
         (-13.46,0,20,22.76,21.69,.33),(-19.11,0,19.83,15.23,17.34,.29))
    # Every shard tapers from the dark underlayer to a slanted facet.
    def shard(j,p,q,b,base,facet,glint):
        def f(t):return tuple(a+t*(z-a) for a,z in zip(p,q))
        taper(j,(base,facet),(*p,b*.67,b*.64),(*f(.65),b,b*.57),(*q,.13,.17))
        taper(j,glint,(*offset(f(.34),z=-b*.31),b*.11,b*.13),
              (*offset(f(.71),z=-b*.26),b*.16,b*.14),(*q,.05,.07))
    for s,n in SIDES:
        wing=throat.joint('frill_'+n,s*8,22,-12)
        for i,(x,h,d,X,Y,Z,b) in enumerate([
            (5,23,-9,15,35,2,4),(8,21,-8,19,29,4,5),(8,21,-8,22,20,3,6),
            (8,19,-9,22,12,1,5),(7,16,-10,17,6,-2,6),
            (6,22,-15,14,33,-9,4),(8,22,-15,18,26,-7,5.5),
            (7,20,-15,19,16,-6,6),(7,18,-16,18,9,-7,5),
            (6,17,-15,13,3,-9,5),(4,15,-17,8,3,-12,5),
            (7,23,-18,15,24,-14,4),(7,21,-18,16,15,-12,4),
            (6,18,-18,14,10,-14,4),(4,17,-19,10,6,-15,4),
            (2,13,-17,2,4,-16,4)
        ]):
            m=('ridge','icicle','ice') if i<5 else ('icicle','ice','milk')
            shard(wing,(s*x,h,d),(s*X*.94,Y,Z-3),b*1.47,*m)
        for i in range(6):
            x=s*(2.79+i*1.41)
            y=11.44+i*1.47
            shard(wing,(x,y+6.21,-14.41),(x+s*(1.06+i*.73),y-7.67,-16.21+i*.91),
                  5.83,'ridge','icicle','ice')
    # Crown is a different joint from the ruff and folds away on a leap.
    coronet=throat.joint('coronet',0,27,-17)
    for a,h in ((0,23),(18,18),(34,21),(49,18),(65,19),(81,16),(95,14)):
        for s in ((1,) if a==0 else (-1,1)):
            d=radians(a*s)
            p=sin(d)*6,24+cos(d)*5,-16
            q=sin(d)*h,24+cos(d)*h,-16+a*.031
            shard(coronet,p,q,3.43,'blue','icicle','flare')
            strip(coronet,'ice',offset(p,z=-1.11),offset(q,z=-.13),.33,.31,end=(.11,.14))
    keel(head,('kit','kit','milk'),(-14.66,0,24.71,13.46,11.71,.27),
         (-20.47,0,24.66,17.11,15.71,.3),(-25.19,0,24.21,14.71,13.41,.29),
         (-28.14,0,23.93,10.21,9.11,.31),
         east='spot',west='spot',north='muzzle',south='muzzle')
    keel(head,'milk',(-23,0,20.73,11.61,6.13,.27),(-28.53,0,20.91,8.11,4.31,.25))
    bevel(head,'jet',0,18.14,-26.7,7.21,3.71,4.23)
    bevel(head,'gum',0,18.04,-28.5,5.3,3.12,.72)
    jaw=head.joint('jaw',0,19,-22)
    keel(jaw,'milk',(-21.61,0,17.83,7.63,3.73,.27),(-28.91,0,17.04,5.16,2.67,.28))
    bevel(jaw,'gum',0,18.5,-26.5,5.76,1.18,4.36)
    bands(head,'kit',R(21.41,3.33,3.66,.71,0,-28.63),
          R(23.11,3.47,4.27,1,0,-28.12),R(27.11,3.17,3.22,.83,0,-26.74),north='muzzle')
    bands(head,'jet',R(20.47,.62,1.03,.13,0,-30.46),R(22.01,3.91,1.53,.29,0,-30.68))
    cut(head,'ear',R(20.86,.68,.51,.13,0,-31.06),R(21.91,3.31,.71,.21,0,-31.27))
    head.box('jet',0,20.19,-30.16,.44,1.56,.66)
    for s,n in SIDES:
        ear=head.joint('ear_'+n,s*6,28,-20)
        bands(ear,'jet',R(27.41,6.21,4.31,1.11,s*6.41,-20.69),
              R(31.11,5.11,3.17,.79,s*7.36,-19.96),R(35.14,1.17,1.27,.36,s*8.44,-19.71))
        bands(ear,'ear',R(28.01,4.17,2.33,.61,s*6.36,-22.56),
              R(30.88,3.62,1.74,.56,s*7.18,-21.39),R(34.07,.42,.94,.11,s*8.17,-20.49))
        for i in range(3):
            taper(ear,'milk',(s*5.11,28.93+i*.63,-22.61,1.33),
                  (s*(7.64+i*.47),29.16+i*.94,-22.67,.21))
            y=26.71-i*2.11
            taper(head,'kit' if i%2==0 else 'milk',(s*6,y,-24.11,3.37,3.6),
                  (s*8.1,y-.31,-23.73+i*.43,3.44,3.37),
                  (s*(10.61+i*.47),y-1.07-i*.84,-22.31+i,.13,.37))
            bevel(head,'indigo',s*(6.01+i*.41),24.11-i*1.83,-26.11+i*.42,1.08,1.03,.58,rz=s*25)
        # Eyeliner, narrowed irises and a small streak of reflected ice.
        taper(head,'kit',(s*2.67,27.11,-25.68,2.97),(s*5.16,28.46,-25.01,3.31),
              (s*6.69,28.64,-22.64,.27))
        bevel(head,'jet',s*3.83,24.78,-27.91,5.29,2.18,1.47,.27,rz=s*21,ry=-s*19)
        bevel(head,'stare',s*3.73,24.73,-28.63,2.87,.68,1.79,.28,rx=-90,rz=s*18)
        bevel(head,'jet',s*3.47,25.11,-28.99,1.27,.54,1.73,.29,rx=-90)
        bevel(head,'milk',s*4.02,25.16,-29.31,.48,.49,.37)
        taper(head,'milk',(1*s,25.47,-28.93,1.21),(s*4.16,26.61,-28.43,1.83),
              (s*7.49,28.61,-25.31,.47))
        taper(head,'jet',(s*5.61,25.36,-28.56,.71),(s*7.36,26.22,-26.14,.19))
        taper(head,'indigo',(s*2.11,24.02,-28.61,.56),(s*2.67,22.61,-28.94,.11))
        for x,y,z in [(1.11,28,-27.63),(2.26,29.56,-26.11),(4.06,29.3,-25.86),
                      (3.43,27.86,-26.93),(1.76,31.17,-24.46),(5.33,27.41,-26.52)]:
            bevel(head,'indigo',s*x,y,z,.81,1.26,.92,rz=-16*s)
        keel(head,'milk',(-26.16,s*2.27,21.38,5.13,4.27,.29),
             (-29.61,s*2.39,20.86,4.94,3.66,.27),(-30.59,s*2.29,20.61,3.13,2.41,.29))
        for i in range(3):
            bevel(head,'indigo',s*(1.96+i*.68),21.19-(i%2)*.74,-30.63,.39,.34,.27)
            taper(head,'milk',(s*3.43,20.91-i*.56,-29.81,.24),
                  (s*7.31,21.33-i*1.13,-30.11,.19),(s*(11.4-i*.88),21.1-i*1.71,-31+i*.45,.09))
        taper(head,'tusk',(s*3.27,19.99,-28.84,2.14,2.27),
              (s*3.07,16.47,-29.37,1.8,1.83),(s*2.64,12.17,-28.62,.16,.22))
        for rear in (False,True):
            x,z,y=(s*7,15,23) if rear else (s*7.5,-9,20)
            knee=(s*9,13,11-2*s) if rear else (s*9.5,12,-11+s*2)
            hock=(s*10,7,23-s*3) if rear else (s*11.5,6,-20+s*7.5)
            tag=('hind_' if rear else 'fore_')+n
            thigh=(rump if rear else ribs).joint(tag,x,y,z)
            wrist=thigh.joint('shin_'+tag,*knee)
            paw=wrist.joint('pad_'+tag,*hock)
            taper(thigh,'kit',(x,y+1,z,9.11 if rear else 8.11,10.9 if rear else 8.71),
                  (*knee,6.44,7.01),north='spot',east='shoulder',west='shoulder',south='spot')
            bevel(thigh,'kit',x,y,z,9.49,12.01,11.37,.31,rx=-22 if rear else 14,rz=s*6,
                  east='shoulder',west='shoulder',north='spot',south='spot')
            taper(wrist,'kit',(*knee,6.51,6.94),(*hock,4.71,5.11),north='hock',east='hock',west='hock')
            bevel(paw,'milk',*hock,4.71,4.81,4.77,.27,rx=15,north='spot')
            taper(paw,'kit' if rear else 'milk',(*hock,4.71),
                  (*offset(hock,y=-4 if rear else -3,z=-2.81),4.67,5.23))
            px,_,pz=offset(hock,z=-4.4 if rear else -5.33)
            bevel(paw,'milk',px,2.91,pz,7.34,4.21,8.24,.29,rx=11,up='spot')
            for i in range(4):
                xx=px+(i-1.5)*1.92
                front=pz-3.89+abs(i-1.5)*.75
                bevel(paw,'milk',xx,1.91,front,2.01,3.71,3.89,.29)
                taper(paw,'jet',(xx,2.33,front-1.63,1.08),
                      (xx,1.26,front-2.06,.94),(xx,.16,front-2.29,.27))
    tail=rump
    chain=[(0,23,21),(6,20,29),(16,18,34),(25,21,37),(31,27,37),(33,35,34),
           (31,42,29),(25,46,24),(18,46,19),(14,42,16)]
    chain=[(-x,y,z) for x,y,z in chain]
    # Each vertebra ends along the bisector of the two connected
    # tangents. The rounded coat overlaps lightly through the tail curl.
    def unit(p,q):
        v=tuple(b-a for a,b in zip(p,q))
        return tuple(d/hypot(*v) for d in v)
    axes=[unit(p,q) for p,q in zip(chain,chain[1:])]
    for i,(p,q) in enumerate(zip(chain,chain[1:])):
        tail=tail.joint('tail_'+str(i),*p)
        u,v,w=axis=axes[i]
        h=hypot(u,v)
        right=(v/h,-u/h,0)
        up=(-u*w/h,-v*w/h,h)
        x,y,z=((a+b)/2 for a,b in zip(p,q))
        reach=hypot(*(a-b for a,b in zip(p,q)))*.5+.94
        def station(k,radius,sign):
            def dot(other):return sum(a*b for a,b in zip(axes[k],other))
            n=1+dot(axis)
            return R(y+reach*sign,radius,radius,radius*.294,x,z,-dot(right)/n,-dot(up)/n)
        width=6.61+i*.41
        cut(tail,'kit',station(max(0,i-1),width,-1),station(min(8,i+1),width+.41,1),
            rx=degrees(atan2(w,h)),rz=degrees(atan2(-u,v)),
            north='ring',east='ring',west='ring',up='kit',south='ring',down='kit')
    bevel(tail,'milk',*chain[-1],8.76,8.23,8.91,.29,rx=23,rz=-28,north='ring')
    for k in range(5):
        x,y,z=chain[-1]
        taper(tail,'milk',(x-3.63+k*1.77,y,z,2.91,4.13),
              (x-2.49+k*1.49,y-5.13-k*.46,z-1.67,.69,.94))
    rump.translate(0,0,5)
    ribs.translate(0,0,-8)
    for s,n in SIDES:
        r.joints['hind_'+n].translate(0,0,-2.6*s)
    pride_steps(r)
    backhand(r,'m3','m26')
    backhand(r,'m4','m27')
    backhand(r,'m6','m28')
    return r


def pride_steps(r):
    # Walk: four contacts in sequence, with the forward paws
    # reaching first and the hocks coming through behind them.
    for walking in (False,True):
        c=r.clip('walk' if walking else 'idle',1.42 if walking else 3.65,True)
        c.sway('croup',(2,4,2) if walking else (.7,.4,.4))
        c.sway('ribs',(-2,-6,-3) if walking else (1.9,1.2,.4),.12)
        c.sway('mantle',(1,5,1.5),.33,(0,0 if walking else 8,0))
        c.sway('face',(-1.6,17 if not walking else -2.5,2.1),.18,(1,0 if walking else 5,0))
        c.sway('jaw',(-2.1,0,0),.51,(-5,0,0))
        c.sway('coronet',(2,1,1),.36)
        for i in range(9):
            c.sway('tail_'+str(i),(2.7,3.87,-1.73),-i*.095)
        for s,n in SIDES:
            c.sway('frill_'+n,(2,2*s,3*s),s*.09)
            c.sway('ear_'+n,(s*6,s*3,s*3),s*.17,cycles=2 if s==1 else 1)
            for rear in (False,True):
                tag=('hind_' if rear else 'fore_')+n
                if walking:
                    p=(.25 if rear else 0)+(.5 if s==1 else 0)
                    c.sway(tag,(16 if rear else 19,0,-2*s),p)
                    c.sway('shin_'+tag,(-14 if rear else -11,-s*4,0),p+.21)
                    c.sway('pad_'+tag,(-16 if rear else -18,s*5,0),p-.17)
                    c.move(tag,{i/16:(0,4.4*max(0,sin((i/16+p+.25)*6.283185307)),
                                      -3*sin((i/16+p)*6.283185307)) for i in range(17)})
                else:
                    c.sway(tag,(-.76,s*.91,-s*.53),.06*s,(0,-s*(21 if not rear else 8),0))
    # Lean, tuck, turn to load, turn across, lift of muzzle,
    # stretch of foreleg, dominant paw and lash of the tail.
    cues={
        'cast':(-5,6,0,0,29,11,0,16),'open':(4,-11,4,-7,-12,-6,0,-11),
        'die':(12,-23,8,34,-8,-13,-1,-17),
        'm1':(-10,5,-4,1,6,51,0,13),      # stalk then spring
        'm2':(4,-10,0,-9,-7,28,0,-8),     # sprawled
        'm3':(1,-4,-32,25,-7,55,1,-10),   # alternating paw
        'm4':(4,0,53,-86,8,21,-1,32),     # tail flick
        'm5':(1,17,2,3,33,5,0,-6),        # cub call
        'm6':(12,-2,3,0,-4,9,0,7),        # frost breath
        'm7':(-3,-11,-9,17,-12,33,-1,22), # dissolve
        'm8':(-13,9,19,-16,11,48,1,16),   # rush
        'm9':(-9,13,-13,-3,20,-5,0,4),    # icefall
        'm10':(-6,20,2,0,28,-13,0,8),     # rouse
        'm11':(9,-6,14,-34,8,58,-1,-11),  # snow hook
        'm12':(2,-3,-18,42,5,67,1,14),    # reverse
        'm13':(13,-11,5,1,3,44,0,-7),     # split rime
        'm14':(-11,12,22,-14,17,38,1,23), # mirror jump
        'm15':(-9,8,-19,10,9,63,-1,21),
        'm16':(16,-8,-9,6,-9,19,0,15),    # crush
        'm17':(-4,8,35,-69,4,15,-1,27),   # curling current
        'm18':(8,-5,-35,73,9,21,1,-33),
        'm19':(-8,18,11,7,24,11,-1,7),    # crown fan
        'm20':(14,3,-14,11,-17,19,0,9),
        'm21':(-9,9,-8,-3,8,64,0,-16),    # whiteout pursuit
        'm22':(11,-4,-29,31,2,46,1,-15),
        'm23':(2,6,41,-27,13,56,-1,10),
        'm24':(1,15,17,-17,26,-9,0,3),
        'm25':(14,-13,-4,5,-8,49,0,17)
    }
    for name,(up,down,spin,swat,muzzle,paw,lead,curl) in cues.items():
        if name=='m6':
            glacier_breath(r)
            continue
        c=r.clip(name,1.72)
        dead=name=='die'
        sweep=name in ('m4','m17','m18')
        prostrate=name in ('open','m2','m7')
        leap=name in ('m1','m14','m15','m21','m8')
        c.attack('croup',(up*.39,spin*.61,-lead*4),(down*.35,swat*.62,80 if dead else 6*lead),
                 (down*.18,swat*.28,91 if dead else -2*lead))
        c.attack('ribs',(up*.61,spin*.39,-lead*4),(down*.65,swat*.38,lead*6),(down*.4,swat*.22,lead*3))
        c.attack('root',(0,-1 if up<0 else 0,2),(0,-6 if dead else -3 if prostrate else .27,-3 if leap else 0),
                 (0,-3 if dead else -1.06,1.1),move=True)
        c.attack('face',(-up*.73,-spin*.49,lead*9),(muzzle-down,-swat*.66,-lead*13),
                 (muzzle*.37,-swat*.39,-lead*5))
        c.attack('mantle',(0,0,2),(0,0,-4 if leap else -1),move=True)
        c.attack('jaw',(-14 if muzzle>10 else -31,0,0),(-43 if muzzle>10 else -8,0,0),(-15,0,0),rest=(-9,0,0))
        c.attack('coronet',(12,0,0),((43 if leap else -24),-swat*.32,4),(-2,2,-4))
        for s,n in SIDES:
            active=not lead or s==lead
            c.attack('frill_'+n,(-4,-9*s,-17*s),(-9,8*s,26*s if not leap else -16*s),(3,3*s,-5*s))
            c.attack('ear_'+n,(26,8*s,-14*s),(-13,-3*s,12*s),(5,-3*s,-3*s))
            c.attack('fore_'+n,(-up*.67+(32 if lead and active else -4),-s*12,s*34 if lead and active else 3*s),
                     (paw if active else -down*.9,s*4,-32*s if active and lead else s*5),(10,0,2*s))
            c.attack('shin_fore_'+n,(-18,s*4,2*s),(12 if active else -4,6*s,s*5),(-15,0,0))
            c.attack('pad_fore_'+n,(27,0,-7*s),(-33 if active else 3,0,6*s),(13,0,0))
            c.attack('hind_'+n,(-up*.56,s*7,4*s),(-43 if leap else down*.52,-swat*.23,7*s),(15 if leap else 3,0,0))
            c.attack('shin_hind_'+n,(18,-s*6,s*2),(-13 if leap else 4,-s*9,s*3),(7,0,0))
            c.attack('pad_hind_'+n,(-8,0,2*s),(14 if leap else 3,s*7,s*2))
        for i in range(9):
            c.attack('tail_'+str(i),(1.1*i,-curl*.39,4-i),(curl*.48 if i<3 else 3,
                     curl*(.54-i*.071),-14 if sweep else 8-i),(4,-curl*.28,i-6))


def glacier_breath(r):
    # Reach the starting edge at one second, then carry the head
    # across the same 90 degrees in 30 ticks as Matriarch.breathAngle.
    c=r.clip('m6',3)
    for joint,f,w in [('ribs',.16,3),('mantle',.31,-1),('face',.53,-7)]:
        c.rot(joint,{0:ZERO,.23:(w+4,32*f,0),1/3:(w,45*f,0),.583333:(w,0,0),
                     5/6:(w,-45*f,0),1:ZERO})
    c.rot('jaw',{0:(-9,0,0),.23:(-4,0,0),1/3:(-39,0,0),5/6:(-38,0,0),1:(-9,0,0)})
    c.rot('coronet',{0:ZERO,.23:(15,0,0),1/3:(-11,0,0),5/6:(-12,0,0),1:ZERO})
    for s,n in SIDES:
        c.rot('frill_'+n,{0:ZERO,1/3:(-8,6*s,23*s),.58:(-6,2*s,14*s),5/6:(-7,3*s,22*s),1:ZERO})
        c.rot('fore_'+n,{0:ZERO,1/3:(-3,-7.2,0),5/6:(-3,7.2,0),1:ZERO})
