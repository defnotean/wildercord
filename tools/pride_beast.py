"""The glacier pride. This skeleton belongs to the giant alone.
Its looping tail is a chain of tapered spotted vertebrae. The dark
rosettes and the tapered markings around the eyes are atlas tiles."""
from math import atan2, cos, degrees, hypot, sin, radians, pi
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper
from rig_art import Rig, ZERO, SIDES, offset, backhand, add
from beast_steps import (scale,length,difference,align,angles,matrix,apply,frame,
                         transpose,product,hinge_point)


def giant_matriarch():
    r=Rig('overhaul/giant_matriarch',{
        'smoke':'4a406d 6f6294 988eb7 c5bcd4 e2d8e4',
        'kit':'86769b b5a1b1 dec7ca f1dcda fff3ee',
        'ruff':'3e477b 676e9c 8e9bc1 bbc7e2 e5e7f3',
        'frost':'7c8cbb 9aafd4 bdcce9 dfe5f7 fbf7f8',
        'milk':'9c8595 c6a9b0 e6cdcb fce9de fffbf8',
        'indigo':'1e1c46 332f59 403662 564679 76669b',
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
    def spot(x,y,u,v,d):
        i,j=x-u,y-v
        r=i*i+j*j
        if r>=(d+.36)**2:return
        if r<(d-1.8)**2:return 'smoke',2+(x+y)%3//2
        if i>=1 and j==-2 and (u+v)%3==0:return 'kit',2
        return 'indigo',1+(x//2+y//3)%4//2
    def coat(x,y):
        for u,v,d in ((3,5,3),(11,2,3),(12,11,3.7),(4,15,3),(20,5,3.2),(21,14,3.1)):
            result=spot(x,y,u,v,d)
            if result:return result
        if (x+17*y)%149==67:return 'indigo',2
        return 'kit',2+int((x//3+2*(y//2))%4!=0)
    # A bevel uses only the outer fifth of the following side tile. Keep
    # the dark marking clear of that strip. The long and short sides of
    # a vertebra have different pixel density around the bend.
    r.texture('spot',10,10,coat)
    def leopard(centres):
        def paint(x,y):
            if x<2 and y%19 in (4,5,6,7,8,9):
                if x==0 and y%19 in (6,7):return 'smoke',2
                return 'indigo',2
            if x>=2:
                for u,v,d in centres:
                    result=spot(x,y,u,v,d)
                    if result:return result
            return 'kit',2+int((y//5+x//4)%5!=0 and x>1)
        return paint
    for w,h,key,marks in [
        (12,19,'shoulder',[(7,4,3.8),(6,14,3.71),(11,10,2.13)]),
        (16,19,'flank',[(6,4,3.71),(14,10,3.91),(7,15,4.11)]),
        (9,27,'hock',[(5,4,3),(6,13,3.44),(5,21,2.72)]),
        (9,18,'ring',[(5,8,3.61),(8,1,1.56),(3,17,1.74)]),
        (9,25,'ring_long',[(5,7,3.77),(6,19,3.61)]),
        (11,15,'ring_soft',[(6,7,3.91)])]:
        r.texture(key,w,h,leopard(marks))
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
    keel(ribs,'kit',(23.71,0,22.41,14.43,12.33,.28),(10.63,0,21.73,13.19,11.34,.27),
         (1.26,0,20.83,14.97,13.19,.29),(-7.39,0,19.74,17.33,16.61,.27),
         (-16.46,0,20.41,13.36,15.23,.31),east='flank',west='flank',north='shoulder',south='shoulder')
    keel(ribs,'milk',(17.36,0,17.19,8.01,3.36,.25),(5,0,15.44,10.11,3.87,.27),
         (-7.81,0,12.96,11.17,5.39,.22))
    keel(throat,('ridge','ruff'),(-6,0,21.11,18.74,19.46,.33),
         (-13.46,0,20,22.76,21.69,.33),(-19.11,0,19.83,15.23,17.34,.29))
    # Every shard tapers from the dark underlayer to a slanted facet.
    def shard(j,p,q,b,base,facet,glint):
        def f(t):return tuple(a+t*(z-a) for a,z in zip(p,q))
        taper(j,(base,facet),(*p,b*.67,b*.64),(*f(.65),b,b*.57),(*q,.13,.17))
        if base=='blue':
            taper(j,glint,(*offset(f(.34),z=-b*.31),b*.11,b*.13),
                  (*offset(f(.71),z=-b*.26),b*.16,b*.14),(*q,.05,.07))
    for s,n in SIDES:
        wing=throat.joint('frill_'+n,s*8,22,-12)
        for i,(x,h,d,X,Y,Z,b) in enumerate([
            (5,23,-9,15,35,2,4),(8,21,-8,19,29,4,5),(8,21,-8,22,20,3,6),
            (8,19,-9,22,12,1,5),(7,16,-10,17,6,-2,6),
            (6,22,-15,14,33,-9,4),(8,22,-15,18,26,-7,5.5),
            (7,20,-15,19,16,-6,6),(7,18,-16,18,9,-7,5),
            (6,17,-15,13,5,-9,5),(4,15,-17,8,4,-12,5),
            (7,23,-18,15,24,-14,4),(7,21,-18,16,15,-12,4),
            (6,18,-18,14,10,-14,4),(4,17,-19,10,6,-15,4),
            (2,13,-17,2,5,-16,4)
        ]):
            m=('ridge','ruff','ice') if i<5 else ('ruff','frost','milk')
            shard(wing,(s*x,h,d),(s*X*.86,Y,Z-3),b*1.41,*m)
        for i in range(6):
            x=s*(2.79+i*1.41)
            y=12.91+i*1.47
            shard(wing,(x,y+6.21,-14.41),(x+s*(1.06+i*.73),y-7.67,-16.21+i*.91),
                  5.21,'ruff','frost','milk')
        for i in range(4):
            shard(wing,(s*(4.93+i*.81),21.39+i*1.11,-18.93),
                  (s*(6.47+i*2.04),7.11+i*3.69,-17.47+i*.71),
                  5.03,'ruff','frost','milk')
        for i in range(3):
            shard(wing,(s*(6.19+i*1.49),19.99+i*2.31,-16.93),
                  (s*(9.41+i*3.97),7.31+i*4.76,-13.11+i*1.74),
                  5.38,'ruff','frost','milk')
    # Crown is a different joint from the ruff and folds away on a leap.
    coronet=throat.joint('coronet',0,27,-17)
    for a,h in ((0,22),(13,13),(24,18),(37,16),(51,17),(65,16),(81,15),(95,13)):
        for s in ((1,) if a==0 else (-1,1)):
            d=radians(a*s)
            p=sin(d)*6,24+cos(d)*5,-16
            q=sin(d)*h,24+cos(d)*h,-16+a*.031
            shard(coronet,p,q,3.49 if a==0 else 2.73,'blue','icicle','flare')
            strip(coronet,'ice',offset(p,z=-1.11),offset(q,z=-.13),.33,.31,end=(.11,.14))
    keel(head,('kit','kit','milk'),(-14.66,0,24.71,13.46,11.71,.27),
         (-20.47,0,24.66,17.11,15.71,.3),(-25.19,0,24.21,14.71,13.41,.29),
         (-28.14,0,23.93,10.21,9.11,.31),
         east='spot',west='spot',north='muzzle',south='muzzle')
    keel(head,'milk',(-23,0,20.73,11.61,6.13,.27),(-28.53,0,20.91,8.11,4.31,.25))
    bands(head,'kit',R(26.44,9.37,7.31,1.96,0,-23.71),
          R(29.97,11.37,7.67,2.13,0,-23.86),R(32.11,7.71,6.36,2.14,0,-22.28),
          R(32.54,3.19,4.33,1.11,0,-21.86),north='muzzle')
    bevel(head,'jet',0,18.14,-26.7,6.74,3.57,4.28)
    bevel(head,'gum',0,17.61,-28.5,4.29,1.73,.67)
    for j in range(4):
        x=(j-1.5)*.93
        strip(head,'tusk',(x,19.18,-28.74),(x,18.57,-28.91),.74,.73,end=(.41,.63))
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
        bevel(head,'stare',s*3.73,24.45,-28.81,2.43,.71,1.73,.32,rx=-90,rz=s*22)
        bevel(head,'jet',s*3.61,24.83,-29.19,1.37,.57,1.47,.31,rx=-90,rz=s*11)
        bevel(head,'milk',s*3.99,24.97,-29.49,.43,.41,.28)
        taper(head,'jet',(s*1.31,24.41,-29.23,.49),
              (s*4.39,25.94,-29.11,.59),(s*6.81,26.81,-26.97,.14))
        taper(head,'jet',(s*1.73,24.17,-29.12,.37),
              (s*3.49,23.61,-29.09,.27),(s*5.67,24.47,-28.83,.16))
        taper(head,'kit',(1*s,25.43,-28.93,1.08),(s*4.16,26.83,-28.43,1.59),
              (s*7.49,28.61,-25.31,.47))
        taper(head,'jet',(s*5.61,25.36,-28.56,.71),(s*7.36,26.22,-26.14,.19))
        taper(head,'indigo',(s*2.11,24.02,-28.61,.56),(s*2.67,22.61,-28.94,.11))
        for x,y,z in [(1.11,28,-27.81),(2.26,29.56,-27.78),(4.06,29.3,-27.03),
                      (3.43,27.86,-27.77),(1.76,31.17,-26.21),(5.33,27.41,-26.92),
                      (1.03,26.94,-28.71),(5.97,23.17,-27.81),(6.51,24.59,-26.74)]:
            bevel(head,'indigo',s*x,y,z,.77,1.06,.84,.31,rz=-16*s)
        keel(head,'milk',(-26.16,s*2.27,21.38,5.13,4.27,.29),
             (-29.61,s*2.39,20.86,4.94,3.66,.27),(-30.59,s*2.29,20.61,3.13,2.41,.29))
        for i in range(3):
            bevel(head,'indigo',s*(1.96+i*.68),21.19-(i%2)*.74,-30.63,.39,.34,.27)
            taper(head,'milk',(s*3.43,20.91-i*.56,-29.81,.24),
                  (s*7.31,21.33-i*1.13,-30.11,.19),(s*(11.4-i*.88),21.1-i*1.71,-31+i*.45,.09))
        taper(head,'tusk',(s*3.13,19.67,-29.51,1.89,2.13),
              (s*2.89,16.29,-29.84,1.44,1.68),(s*2.41,12.83,-29.33,.16,.22))
        for rear in (False,True):
            x,z,y=(s*7,15,23) if rear else (s*7.5,-9,20)
            knee=(s*8.71,13,8.41) if rear else (s*9.47,10,-2.33)
            hock=(s*10.21,7,18.61) if rear else (s*11.17,6,-15.23)
            tag=('hind_' if rear else 'fore_')+n
            thigh=(rump if rear else ribs).joint(tag,x,y,z)
            wrist=thigh.joint('shin_'+tag,*knee)
            paw=wrist.joint('pad_'+tag,*hock)
            taper(thigh,'kit',(x,y+1,z,9.11 if rear else 7.61,10.9 if rear else 8.43),
                  (*knee,6.44,7.01),north='spot',east='shoulder',west='shoulder',south='spot')
            bevel(thigh,'kit',x,y,z,9.49,12.01,11.37,.31,rx=-22 if rear else 14,rz=s*6,
                  east='shoulder',west='shoulder',north='spot',south='spot')
            taper(wrist,'kit',(*knee,6.59,6.18),(*hock,4.78,4.91),
                  north='hock',south='hock',east='hock',west='hock')
            bevel(wrist,'kit',*knee,6.57,6.43,6.31,.31,north='spot',east='spot',west='spot')
            for j in range(2):
                p=offset(knee,x=s*(2.11+j*.17),y=.71+j*1.17,z=.79)
                strip(wrist,'milk',p,offset(p,x=s*1.73,y=.17,z=3.17-j*.67),1.73,1.87,
                      end=(.21,.34))
            bevel(paw,'milk',*hock,4.86,4.49,4.86,.31,rx=21,north='spot')
            taper(paw,'kit' if rear else 'milk',(*hock,4.71),
                  (*offset(hock,y=-4 if rear else -3,z=-2.81),4.67,5.23))
            px,_,pz=offset(hock,z=-4.4 if rear else -5.33)
            bevel(paw,'milk',px,2.97,pz,7.73,4.18,7.86,.29,rx=11,up='spot')
            for i in range(4):
                xx=px+(i-1.5)*2.04
                front=pz-3.89+abs(i-1.5)*.75
                bevel(paw,'milk',xx,1.99,front,2.17,3.71,4.03,.31)
                taper(paw,'jet',(xx,2.36,front-1.81,1.03),
                      (xx,1.36,front-2.17,.91),(xx,.26,front-2.42,.58))
    tail=rump
    chain=[(0,23,21),(5,21,26),(12,20,29),(18,22,31),(22,27,32),(23,35,31),
           (20,42,28),(15,47,24),(9,48,20),(4,43,17)]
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
        reach=hypot(*(a-b for a,b in zip(p,q)))*.5+.57
        def station(k,radius,sign):
            def dot(other):return sum(a*b for a,b in zip(axes[k],other))
            n=1+dot(axis)
            return R(y+reach*sign,radius,radius,radius*.294,x,z,-dot(right)/n,-dot(up)/n)
        width=7.11+i*.43
        ink='ring_long' if i<3 else 'ring' if i<7 else 'ring_soft'
        cut(tail,'kit',station(max(0,i-1),width,-1),station(min(8,i+1),width+.41,1),
            rx=degrees(atan2(w,h)),rz=degrees(atan2(-u,v)),
            north=ink,east=ink,west=ink,up='kit',south=ink,down='kit')
    bevel(tail,'milk',*chain[-1],8.76,8.23,8.91,.29,rx=23,rz=-28,north='ring')
    for k in range(5):
        x,y,z=chain[-1]
        taper(tail,'milk',(x-3.19+k*1.49,y+1.23,z,3.21,5.19),
              (x-1.13+k*1.71,y-3.14,z-1.64,3.23,5.44),
              (x+.07+k*1.47,y-7.01+k%3*.83,z-2.53,2.04,2.96))
    rump.translate(0,0,9)
    ribs.translate(0,0,-12)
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
        c.sway('mantle',(1,4,1.5),.33,(0,0 if walking else 16,0))
        c.sway('face',(-1.6,8 if not walking else -2.5,1.6),.18,(-1,0 if walking else 20,0))
        c.sway('jaw',(-1.6,0,0),.51,(-1,0,0))
        c.sway('coronet',(2,1,1),.36)
        for i in range(9):
            c.sway('tail_'+str(i),(1.7,1.61,-1.24),-i*.095)
        for s,n in SIDES:
            c.sway('frill_'+n,(2,2*s,3*s),s*.09)
            c.sway('ear_'+n,(s*6,s*3,s*3),s*.17,cycles=2 if s==1 else 1)
        pride_stance(c,'walk' if walking else 'idle')
    # Lean, tuck, turn to load, turn across, lift of muzzle,
    # stretch of foreleg, dominant paw and lash of the tail.
    cues={
        'cast':(-5,6,0,0,29,11,0,16),'open':(4,-11,4,-7,-12,-6,0,-11),
        'die':(6,-5,4,-9,-27,-13,-1,-6),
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
        c.attack('croup',(up*.39,spin*.61,-lead*4),(down*.35,swat*.62,12 if dead else 6*lead),
                 (down*.18,swat*.28,11 if dead else -2*lead))
        c.attack('ribs',(up*.61,spin*.39,-lead*4),(down*.65,swat*.38,lead*6),(down*.4,swat*.22,lead*3))
        c.attack('root',(0,-1 if up<0 else 0,2),(0,-4.21 if dead else -2.41 if prostrate else .27,-3 if leap else 0),
                 (0,-3 if dead else -1.06,1.1),move=True)
        c.attack('face',(-up*.73,-spin*.49,lead*9),(muzzle-down,-swat*.66,-lead*13),
                 (muzzle*.37,-swat*.39,-lead*5))
        c.attack('mantle',(0,0,2),(0,0,-4 if leap else -1),move=True)
        c.attack('jaw',(-14 if muzzle>10 else -31,0,0),(-43 if muzzle>10 else -8,0,0),(-15,0,0),rest=(-9,0,0))
        c.attack('coronet',(12,0,0),((43 if leap else -24),-swat*.32,4),(-2,2,-4))
        for s,n in SIDES:
            active=not lead or s==lead
            c.attack('frill_'+n,(-4,-9*s,-17*s),(-9,8*s,26*s if not leap else -16*s),(3,3*s,-5*s))
            # The loose under-frill flares outward when the shoulders
            # sink. The inside of a bank catches more of the collar.
            tuck=max(.54,-up*.39-2.97)
            load=max(0,-down*.43-1.81)
            bank=max(0,-s*lead)*(3.14 if sweep else 1.79)
            fan=1.41+load+bank+(2.34 if prostrate or dead else 0)
            c.attack('frill_'+n,(s*.79,tuck,.57),(s*fan*.41,fan,1.34),
                     (s*.44,.91,.53),move=True)
            c.attack('ear_'+n,(26,8*s,-14*s),(-13,-3*s,12*s),(5,-3*s,-3*s))
        pride_stance(c,name,lead,paw)
        for i in range(9):
            c.attack('tail_'+str(i),(1.1*i,-curl*.39,4-i),(curl*.48 if i<3 else 3,
                     curl*(.54-i*.071),-6 if sweep else 4-i),(4,-curl*.28,i-6))


def glacier_breath(r):
    # MatriarchFight.mouth() is a fixed emitter 0.5 block beyond the
    # 2.7-wide cat and at 65% of her 2.85-block height. She straightens
    # her back and counterbalances the sweeping head with her shoulders.
    # The mouth stays over that point during the entire ice fan.
    c=r.clip('m6',3)
    ribs,ruff,face=[r.joints[n].point for n in ('ribs','mantle','face')]
    origin=(0,18.53,-32.53)
    target=scale((0,2.85*.65,-1.85),16/1.03)
    poses={joint:{0:ZERO,1:ZERO} for joint in ('ribs','mantle','face')}
    chest={0:ZERO,1:ZERO}
    collar={0:ZERO,1:ZERO}
    for tick in range(31):
        t=(20+tick)/60
        side=1-tick/15
        spine=matrix((21,-22.5*side,-1.7*side))
        mane=matrix((19,-16*side,0))
        head=matrix((-7,45*side,0))
        poses['ribs'][t]=angles(spine)
        poses['mantle'][t]=angles(product(transpose(spine),mane))
        poses['face'][t]=angles(product(transpose(mane),head))
        q=add(ribs,apply(spine,difference(ruff,ribs)))
        q=add(q,apply(mane,difference(face,ruff)))
        mouth=add(q,apply(head,difference(origin,face)))
        delta=difference(target,mouth)
        chest[t]=scale(delta,.53)
        collar[t]=scale(apply(transpose(spine),delta),.47)
    for joint,turns in poses.items():
        turns[.23]=scale(turns[1/3],.77)
        c.rot(joint,turns)
    for joint,positions in [('ribs',chest),('mantle',collar)]:
        positions[.23]=scale(positions[1/3],.77)
        c.move(joint,positions)
    c.rot('jaw',{0:(-9,0,0),.23:(-4,0,0),1/3:(-39,0,0),5/6:(-38,0,0),1:(-9,0,0)})
    c.rot('coronet',{0:ZERO,.23:(15,0,0),1/3:(-11,0,0),5/6:(-12,0,0),1:ZERO})
    for s,n in SIDES:
        c.rot('frill_'+n,{0:ZERO,1/3:(-8,6*s,23*s),.58:(-6,2*s,14*s),5/6:(-7,3*s,22*s),1:ZERO})
    pride_stance(c,'m6')


def pride_stance(c,mode,lead=0,paw=0):
    """Walk the shoulders over the planted pads. Use an overhand catch
    from a raised lead paw for the swipes. The other paw bears her weight.
    """
    leap=mode in ('m1','m14','m15','m21','m8')
    lash=mode in ('m4','m17','m18')
    pose=mode in ('idle','walk')
    keys=(0,.041,.085,.17,.256,.311,.3416,.41,.47,.4775,.485,.4925,.5,.5075,.515,.5225,
          .53,.5375,.545,.5525,.56,.59,.62,.648,.675,.703,.73,.759,.785,.804,.821,.831,.8416,.88,.92,.96,1)
    if pose:keys=[i/32 for i in range(33)]
    if mode=='m6':keys=sorted({i/60 for i in range(61)}|{.23})
    for rear in (False,True):
        for s,n in SIDES:
            name=('hind_' if rear else 'fore_')+n
            shoulder=c.rig.joints[name]
            shin=c.rig.joints['shin_'+name]
            pad=c.rig.joints['pad_'+name]
            upper=difference(shin.point,shoulder.point)
            lower=difference(pad.point,shin.point)
            a,b=length(upper),length(lower)
            shifts={}
            reach={}
            fold={}
            roll={}
            for t in keys:
                parent,offset=frame(c,shoulder.data['parent'],t,spherical=True)
                base=add(offset,apply(parent,shoulder.point))
                y=pad.point[1]
                yaw=degrees(atan2(parent[0][2],parent[2][2]))
                pitch=0
                if mode=='idle':
                    # One forefoot well ahead, the other braced against
                    # the ribcage, hind feet held in the opposite stride.
                    x=s*(11.73 if rear else 12.67)
                    z=(24.61 if s>0 else 41.31) if rear else (-25.41 if s>0 else -10.81)
                    target=(x,y,z)
                    heading=0
                elif mode=='m6':
                    # Brace the paws on either side of the passing breath.
                    target=(s*(10.63 if rear else 11.87),y,27.21 if rear else -18.03)
                    heading=0
                elif mode=='walk':
                    phase=2*pi*(t+(.28 if rear else 0)+(.5 if s>0 else 0))
                    lift=max(0,cos(phase))**2
                    stride=-5.37*sin(phase)
                    target=(s*(10.83+lift*.61),y+lift*3.37,(27.71 if rear else -19.67)+stride)
                    heading=0
                    pitch=-9*lift
                else:
                    press=min(1,t/.3416)
                    snap=min(1,max(0,(t-.47)/.09))
                    release=min(1,max(0,(t-.62)/.2216))
                    wind=press*(1-snap)
                    strike=snap*(1-release)
                    turn=matrix((0,yaw,0))
                    if rear:
                        height=4.11*strike if leap else 0
                        spread=s*(3.83+1.91*wind)
                        stretch=3.83+(13.21 if leap else 0)*strike
                        pitch=-8*strike if leap else 0
                    else:
                        taking=s==lead and not lash
                        active=taking or leap or (not lead and paw>10)
                        height=(9.61 if taking else 0)*wind
                        height+=min(7.31,max(0,paw)*.124)*strike if active else 0
                        if leap:height=11.67*strike+3.94*wind
                        spread=s*(4.71+(9.91 if taking else 0)*wind-(7.21 if taking else 0)*strike)
                        stretch=-8.11-(2.11 if taking else 0)*wind-(13.26 if active else 0)*strike
                        pitch=-13*wind if taking else 0
                        if active:pitch+=6*strike
                    dx,_,dz=apply(turn,(spread,0,stretch))
                    target=(base[0]+dx,y+height,base[2]+dz)
                    heading=yaw
                vector=difference(target,base)
                span=length(vector)
                slide=scale(vector,1-min(a+b-.31,max(abs(a-b)+.31,span))/span)
                base=add(base,slide)
                guide=apply(matrix((0,yaw,0)),(s*.33,.26,-1 if rear else 1))
                joint=hinge_point(base,target,guide,a,b)
                first=align(upper,difference(joint,base))
                second=align(lower,difference(target,joint))
                shifts[t]=apply(transpose(parent),slide)
                reach[t]=angles(product(transpose(parent),first))
                fold[t]=angles(product(transpose(first),second))
                roll[t]=angles(product(transpose(second),matrix((pitch,heading-s*5,0))))
            c.move(shoulder,shifts)
            c.rot(shoulder,reach)
            c.rot(shin,fold)
            c.rot(pad,roll)
