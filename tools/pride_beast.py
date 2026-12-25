"""The glacier pride. This skeleton belongs to the giant alone.
Its looping tail is a chain of tapered spotted vertebrae. The dark
rosettes and the tapered markings around the eyes are atlas tiles."""
from math import cos, sin, radians
from rig_art import Rig, ZERO, SIDES, offset, backhand


def giant_matriarch():
    r=Rig('overhaul/giant_matriarch',{
        'smoke':'37355e 595882 8784ab b3afcc d9d7ee',
        'kit':'697098 9ea0c4 cdcbe3 e4e0ee f9f7ff',
        'milk':'83789a c4bacc e9e4ee fbf2ec fffbfd',
        'indigo':'131431 21213f 393661 535078 7c7794',
        'jet':'100d25 161332 252044 3d416e 615986',
        'gum':'2a142a 5b2142 943d56 c45c74 ef92a7',
        'ear':'673550 99495c c97889 f2abb4 ffe0d9',
        'tusk':'aa8c88 dcbf9f fae6ca fff1dc fffaf0',
        'ridge':'0e1a42 203765 345799 5887ce 81acf3',
        'icicle':'283e83 4568aa 78b3ef b5daff e2f6ff',
        'ice':'4264ac 779dde b0dcff cfefff f1feff',
        'blue':'0a306a 08539e 098fde 44c2ff a8f2ff',
        'flare':'269bfa 64cdff 8fe5ff d2f3ff f8feff',
        'stare':'1392be 1adcee 27fffc 9bffff f0ffff',
    },{'blue':'glow','stare':'eyes','flare':'glow'})
    spots=(
        '..###.....##....',
        '.#..##...#..#...',
        '.#.o.#...#..#..#',
        '.##..#....##....',
        '..###..#......#.',
        '...........#....',
        '.....###..#.#...',
        '.##..#.#...#..##',
        '#..#..#......##.',
        '#.o#....###..#..',
        '.##....#..##..##',
        '.....#.#.o.#....',
        '..#.....#..#...#',
        '.#.#....###.....',
        '..#...#......##.',
        '.............##.'
    )
    def rosette(x,y):
        c=spots[y%16][x%16]
        if c=='#':return 'indigo',1+(x+y)%2
        if c=='o':return 'smoke',1
        return ('milk' if y%16>13 else 'kit',2+int((x//3+2*(y//2))%5==0))
    for key,n in [('cat_coat',30),('paw_spots',10),('belly',19)]:
        r.texture(key,n,round(n*.82),rosette)
    r.texture('shin_coat',9,25,rosette)
    def fur(j,m,p,w,h,d,t='cat_coat',rx=0,rz=0):
        return j.box(m,*p,w,h,d,rx=rx,rz=rz,
                     north=t,south=t,east=t,west=t,up=t,down='milk')
    # The hips sit above the head. The spine drops forward in a hanging arc.
    rump=r.root.joint('croup',0,19,14)
    ribs=rump.joint('ribs',0,20,2)
    throat=ribs.joint('mantle',0,22,-11)
    head=throat.joint('face',0,23,-18)
    fur(rump,'kit',(0,22,14),17,14,19,'belly',-7)
    fur(rump,'kit',(0,28,16),13,5,13,'belly')
    fur(ribs,'kit',(0,21,6),15,11,27,'cat_coat',5)
    ribs.box('milk',0,16,5,10,5,27,-7)
    fur(ribs,'kit',(0,20,-8),19,17,20,'belly',-7)
    throat.box('ridge',0,21,-13,20,19,13,9)
    throat.box('icicle',0,15,-15,15,11,10,8)
    # Three layers of feathered ice. Leave a clear space in front of the jaw.
    def shard(j,p,q,b,base,facet,glint):
        f=lambda t:tuple(a+t*(z-a) for a,z in zip(p,q))
        j.beam(base,p,f(.64),b,b*.84)
        j.beam(facet,f(.55),f(.86),b*.68,b*.56)
        j.beam(glint,f(.84),q,b*.31,b*.28)
        j.beam(glint,offset(f(.17),z=-b*.405),offset(f(.67),z=-b*.376),b*.18,b*.18)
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
            m=('ridge','icicle','ice') if i<5 else ('icicle','ice','ice')
            shard(wing,(s*x,h,d),(s*X*.93,Y,Z-3),b*.93,*m)
    # Crown is a different joint from the ruff and folds away on a leap.
    coronet=throat.joint('coronet',0,27,-17)
    for a,h in ((0,23),(18,18),(34,21),(49,18),(65,19),(81,16),(95,14)):
        for s in ((1,) if a==0 else (-1,1)):
            d=radians(a*s)
            p=sin(d)*6,24+cos(d)*5,-16
            q=sin(d)*h,24+cos(d)*h,-16+a*.031
            shard(coronet,p,q,3.32,'ridge','blue','flare')
            coronet.beam('blue',offset(p,z=-1.35),offset(q,z=-.58),.53,.36)
    fur(head,'kit',(0,24,-21),16,13,12,'belly')
    fur(head,'kit',(0,29,-22),12.5,6,9,'belly')
    head.box('milk',0,21,-26,13,6,6)
    head.box('jet',0,18.5,-26,8,4,5)
    head.box('gum',0,18,-28.5,5.3,3.2,1)
    jaw=head.joint('jaw',0,19,-22)
    jaw.box('milk',0,17,-25,7.5,3.5,7,7)
    jaw.box('gum',0,18.5,-26.5,6.4,1.3,5)
    head.box('kit',0,24,-28,3.6,6,3.8,-13)
    head.box('jet',0,21.32,-30.4,3.1,1.7,1.5)
    head.box('ear',0,21.78,-30.71,2.35,1.05,1.42)
    head.box('jet',0,20.25,-30.1,.51,1.6,.68)
    head.box('indigo',0,29,-27.08,1,3,.4)
    for s,n in SIDES:
        ear=head.joint('ear_'+n,s*6,28,-20)
        for i in range(4):
            ear.box('jet',s*(6.66+i*.52),29+i*1.84,-21+i*.34,6-i*1.39,2.85,3-i*.4,0,0,-s*11)
            if i<3:
                ear.box('ear',s*(6.66+i*.52),29+i*1.84,-22.58+i*.54,3.76-i*1.18,2.4,.57,0,0,-s*11)
        for i in range(3):
            head.beam('kit' if i%2==0 else 'milk',(s*6,26-i*2,-24),(s*(10+i*.55),24-i*3.22,-22+i),3,3.86)
            head.box('indigo',s*(6.5+i*.81),24-i*2.24,-26.81+i*1.13,1.32,1.03,.5,rz=s*25)
        # Eyeliner, narrowed irises, swept white brows, black trailing marks.
        head.box('jet',s*4.05,25,-27.8,6,2.92,1.61,rz=s*20)
        head.box('stare',s*3.97,24.95,-28.69,3.37,1.94,.68,rz=s*18)
        head.box('jet',s*3.48,25.3,-29,.86,1.66,.6,rz=-s*12)
        head.box('milk',s*4.38,25.36,-29.1,.62,.56,.36)
        head.beam('milk',(1*s,25.44,-28.91),(s*7,28.57,-28),1.67,1.6)
        head.beam('jet',(2*s,23.76,-28.81),(s*3,21.64,-29.03),.84,.74)
        for i in range(2):
            head.beam('indigo',(s*(1.3+2.6*i),27.64+i*.14,-27.41),(s*(2.93+2.95*i),30.35,-26.53),.95,.79)
        head.box('milk',s*2.54,20.72,-28.06,4.53,3.14,4.08,rz=-s*6)
        for i in range(3):
            head.box('indigo',s*(2+i*.84),21.29-(i%2)*.8,-30.19,.42,.4,.41)
            head.beam('milk',(s*3.76,20.91-i*.56,-29.57),(s*(11.4-i*.88),21.1-i*1.71,-31+i*.45),.24,.24)
        head.beam('tusk',(s*3.59,19.9,-28.51),(s*3.36,15.98,-29.04),2.1,2.19)
        head.beam('tusk',(s*3.36,16.45,-29.04),(s*3.03,13.63,-29.11),1.45,1.49)
        head.beam('tusk',(s*3.03,14,-29.11),(s*2.65,12.19,-28.62),.77,.76)
        for rear in (False,True):
            x,z,y=(s*7,15,23) if rear else (s*7.5,-9,20)
            knee=(s*9,13,11-2*s) if rear else (s*9.5,12,-11+s*2)
            hock=(s*10,7,23-s*3) if rear else (s*11.5,6,-20+s*7.5)
            tag=('hind_' if rear else 'fore_')+n
            thigh=(rump if rear else ribs).joint(tag,x,y,z)
            wrist=thigh.joint('shin_'+tag,*knee)
            paw=wrist.joint('pad_'+tag,*hock)
            thigh.beam('kit',(x,y+1,z),knee,8.87 if rear else 7.85,11 if rear else 8,
                       north='paw_spots',east='belly',west='belly',south='belly')
            fur(thigh,'smoke',(x,y,z),9,12,12,'belly',-22 if rear else 14,rz=s*6)
            marks='shin_coat' if s<0 else 'paw_spots'
            wrist.beam('kit',knee,hock,6.27,5.86,north=marks,east=marks,west=marks)
            paw.box('milk',*hock,5.25,5.4,5.76,rx=15,north='paw_spots')
            if rear:
                paw.beam('kit',hock,offset(hock,y=-4,z=-2),4.81,north='paw_spots')
            else:
                paw.beam('milk',hock,offset(hock,y=-3,z=-3),5,5.5)
            px,_,pz=offset(hock,z=-4.4 if rear else -5.33)
            paw.box('milk',px,3.1,pz,7.19,4.8,8,11,0,0,up='paw_spots')
            for i in range(4):
                xx=px+(i-1.5)*1.92
                front=pz-3.89+abs(i-1.5)*.75
                paw.box('milk',xx,1.95,front,1.91,3.7,3.8)
                paw.box('jet',xx,1.23,front-1.97,1.04,2.01,1.85,-13)
    tail=rump
    chain=[(0,23,21),(6,20,29),(16,18,34),(25,21,37),(31,27,37),(33,35,34),
           (31,42,29),(25,46,24),(18,46,19),(14,42,16)]
    chain=[(-x,y,z) for x,y,z in chain]
    for i,(p,q) in enumerate(zip(chain,chain[1:])):
        tail=tail.joint('tail_'+str(i),*p)
        w=5.02+i*.54
        tail.beam('kit',p,q,w,w,lap=2.4,north='paw_spots',east='paw_spots',west='paw_spots',
                  up='paw_spots',south='paw_spots',down='milk')
    tail.box('milk',*chain[-1],9,9,9,rx=23,rz=-28,north='paw_spots')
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
        c.sway('jaw',(-2.1,0,0),.51,(-9,0,0))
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
                    c.sway(tag,(-.76,s*.91,-s*.53),.06*s)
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
