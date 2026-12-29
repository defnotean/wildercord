"""The Last Edition. Twin covers hinge around a floating eye and the loose
folios fan into separate pinions. Each key hangs from its own two-link chain.
"""
from rig_art import Rig, SIDES, ZERO
from carving import ring as R, cut, bevel, strip, bands
from encounter_sculpture import cross, keel, taper


def archivist():
    r=Rig('overhaul/archivist',{
        'ink':'090e1c 14172c 242845 39436a 59699a',
        'binding':'1c1420 302139 48324c 664361 956480',
        'blue':'0f1025 1c2545 303f70 485b9c 7185bd',
        'gold':'64311a 955125 ca8132 f4c259 fff3b4',
        'edge':'834420 cd8437 f3b950 ffdb83 fff8c7',
        'vellum':'80604b b88461 dfb787 f6dbaf fff4d6',
        'paper':'896752 c49a74 f5dab7 fce9d2 fff9ee',
        'print':'533034 965f53 ac7963 c28f70 d89f79',
        'bookmark':'510f2a 821331 b21e37 e43c40 ff7561',
        'glint':'885128 ffc46a fff5bb',
        'iris':'075462 158c91 10c7bb 41e9d6 a5fff4',
        'pearl':'8affec d6fff8 ffffff',
        'pupil':'010417 04192d 05283a',
    },{'glint':'runes','iris':'eyes','pearl':'eyes'})
    for s,side in SIDES:
        def cover(x,y,sign=s):
            # Inlaid maze with a scroll at each turn, terminating at
            # the two small clasps on the fore-edge.
            if sign>0:x=31-x
            if y in (0,44) or x in (0,31):return 'binding',1
            if y in (1,43) or x in (1,30):return 'blue',4 if y<2 else 2
            v=min(y,44-y)
            if (v==6 and 6<=x<=25 or x==25 and 6<=v<=22
                or x==7 and 4<=v<=9 or x in (16,17) and 6<=v<=12
                or x in (20,21) and 10<=v<=13 or v==13 and 16<=x<=21
                or x in (22,23,24,25,26,27) and v in (16,17)
                or x==22 and 16<=v<=19 or v==9 and 19<=x<=23):
                return 'gold',2+(x+y*7)%5//4
            if (abs(x-11)+abs(v-6)<=2 or abs(x-25)+abs(v-13)==1):
                return 'edge',3 if v<7 else 1
            if (x+v*4)%41==3:return 'blue',2
            return 'blue',1 if v>3 and x<29 else 0
        r.texture(side+'_cover',32,45,cover)

    def script(x,y):
        # Broken spiral and a partly erased rubric.
        if y in (0,9):return 'paper',3
        if x in (4,25) and 1<y<8 or y in (2,7) and (4<=x<=8 or 19<=x<=25):
            return 'print',3
        if x in (12,18) and 1<=y<=8 or y in (1,8) and 12<=x<=18 or (x==15 and 4<=y<=8) or (y==4 and 15<=x<=17):
            return 'print',1
        if y in (3,5) and x in (20,21,6,7,9):return 'print',2
        return 'paper',1 if y>7 else 2+(x+y*3)%19//17
    r.texture('script',10,22,lambda x,y:script(29-y*29//21,x))
    r.texture('ghost',10,22,lambda x,y:('print',4) if script(29-y*29//21,x)[0]=='print' else ('paper',3))
    r.texture('bands',10,22,lambda x,y:('print',4) if y%6==0 and x in (3,4,6,7) else ('paper',3))
    def iris(x,y):
        # Stars reflected around the inner ring. The pupil moves separately.
        u,v=int((x+6)*3),int(y*3)
        d=(x*x+1.12*(y-20)**2)**.5
        if d>4.49:return 'pupil',0 if y>20 else 2
        if d>3.96:return 'iris',0
        if d<1.17:return 'pupil',2
        light=1+int(y<21.34)+int(y<19.73)+int(2.11<d<2.69)
        if (u*3+v*7)%19<2:light+=1
        return 'iris',min(light,4)
    spine=r.root.joint('spine',0,20,0)
    spine.box('binding',0,20,-.35,3.9,19.5,5.1)
    for y in (10.9,13.6,26.4,29.1):
        spine.box('gold',0,y,-.3,4.28,1.13,5.64)
    spine.box('edge',0,29.5,-2.5,3.7,3.7,2,rz=45)
    spine.box('glint',0,29.5,-3.64,1.91,1.91,.64,rz=45)
    # The spine sits behind the jewel. Offset the four bars in Z to
    # avoid a shared plane where the corners cross.
    lens=spine.joint('lens',0,20,-5.31)
    keel(lens,'ink',(-3,0,20,8.7,7.4,.28),(-5.56,0,20,12.41,7.11,.31))
    outline=[(15.8,.41),(17.11,4.28),(18.48,8.43),(20,12.39),
             (21.53,8.43),(22.89,4.28),(24.19,.41)]
    for j,((a,u),(b,v)) in enumerate(zip(outline,outline[1:])):
        def facet(x,y,a=a,b=b,u=u,v=v):
            f=1-(y+.5)/5
            return iris(((x+.5)/36-.5)*(u*(1-f)+v*f),a*(1-f)+b*f)
        key='lens'+str(j)
        r.texture(key,36,5,facet)
        cut(lens,'pupil',R(a,u,1.33,.11,0,-5.97),R(b,v,1.33,.11,0,-5.97),north=key)
    gaze=lens.joint('gaze',0,20,-6.87)
    bands(gaze,'pupil',R(16.99,.27,.29,.07,0,-6.81),R(18.43,1.22,.58,.21,0,-6.79),
          R(20.67,1.61,.59,.21,0,-6.79),R(22.97,.41,.42,.12,0,-6.82))
    gaze.box('pearl',-.92,21.27,-7.19,.94,.98,.38)
    gaze.box('pearl',-1.64,20.83,-7.19,.42,.57,.33)
    gaze.box('pearl',1.07,18.7,-7.21,.51,.58,.43)
    lens.box('pearl',3.16,20.38,-6.76,.31,.44,.26)
    for sy in (-1,1):
        lid=spine.joint('lid_'+str(sy+1),0,20+5.19*sy,-6)
        for s,n in SIDES:
            strip(lid,'gold',(s*.16,20+4.74*sy,-6.62),(s*6.87,20,-6.48),1.24,1.52,end=(.89,1.37))
            strip(lid,'edge',(s*.34,20+4.68*sy,-7.43),(s*6.29,20,-7.26),.51,.39,end=(.34,.48))
        bevel(lid,'gold',0,20+4.91*sy,-7.18,1.91,1.86,1.71,rz=45)
        bevel(lid,'glint',0,20+5.03*sy,-8.11,.89,1.06,.65,.27,rz=45)
        bevel(lid,'gold',0,20+6.27*sy,-7.12,.63,2.29,1.1)
        bevel(lid,'binding',0,20+6.31*sy,-6.54,2.79,1.31,1.18,.15,rz=45)
    strip(spine,'gold',(0,29.26,-4.31),(0,24.99,-7.01),1.38,1.33,end=(.97,.92))
    bevel(spine,'gold',0,28.11,-5.97,2.79,2.79,1.79,.16,rz=45)
    bevel(spine,'binding',0,28.11,-6.93,1.57,1.57,.87,.13,rz=45)
    bevel(spine,'glint',0,28.11,-7.47,.91,.91,.65,.21)
    for s,n in SIDES:
        bevel(spine,'gold',s*6.94,20,-6.59,1.25,1.44,1.69,rz=45)
        cover=spine.joint('cover_'+n,s*.63,20,0)
        # The books flare at the headcap. Tilt the two exposed margins
        # independently and stack the folios behind the calfskin.
        def page(mat,x,y,z,w,h,d,**k):
            slope=.073*s
            def margin(v):
                t=1+.142*v/10
                return R(y+v,w*t,d,min(w*t,d)*.125,x*s*t,z,slope)
            cut(cover,mat,margin(-h*.5),margin(h*.5),ry=s*10,pivot=(0,20,0),**k)
        page('binding',7.43,20,1.61,13.42,19.7,.95)
        page('vellum',7.3,20,-.07,12.43,18.95,2.65)
        for j in range(5):
            page('paper',7.34,20,1.04-.47*j,12.55+(.14 if j%2 else .3),19.04,.17)
        page('ink',7.43,20,-2.19,13.67,19.82,1.72)
        page('blue',7.38,20,-3.11,13.27,19.55,.63,north=n+'_cover')
        # Lift two leaves away from the folded edge, still attached at the spine.
        for j in (0,1):
            x=1.44+j
            y=29.21+j*.63
            z=-.91+j*.63
            cross(cover,'vellum' if j==0 else 'paper',s,
                  (x,y,z,1.71,.47,.18),(4.86,y+1.93,z-.51,2.41,.42,.21),
                  (8.57,y+2.57,z-1.81,2.73,.51,.18),(12.61-j*1.86,y+2.8+j*1.73,z-2.25,.23,.18,.17),
                  north='bands')
        # Rolled ridges in the top and bottom, each curving away from the hinge.
        for sy in (-1,1):
            t=1+.142*sy
            v=20+sy*9.62
            taper(cover,'binding',(s*1.03,v-.41,-3.32,1.01,.83),
                  (s*4.85*t,v+.88,-4.14,1.18,1.06),
                  (s*9.43*t,v+1.16,-5.01,1.14,1.23),
                  (s*13.31*t,v+1.13,-5.64,.85,1.08))
            taper(cover,'edge',(s*1.38,v-.32,-3.82,.35,.49),
                  (s*4.85*t,v+.95,-4.62,.45,.38),
                  (s*9.43*t,v+1.21,-5.57,.41,.48),
                  (s*13.31*t,v+1.17,-6.01,.33,.47))
            cx=s*(13.21*t-.46)
            cy=v+.79-1.21*sy
            cz=-1.37-13.07*t*.17
            bevel(cover,'gold',cx,cy,cz,3.52,3.73,6.27,.18,ry=s*10,rz=-s*9)
            bevel(cover,'ink',cx,cy,cz-3.2,1.42,1.59,.52,ry=s*10,rz=-s*9)
            bevel(cover,'gold',cx,cy,cz-3.57,.83,.89,.61,ry=s*10,rz=-s*9)
            bevel(cover,'edge',cx,cy+1.54*sy,cz-3.31,3.92,.78,.74,ry=s*10,rz=s*2)
            bevel(cover,'edge',cx+s*1.36,cy,cz-3.47,.68,3.76,.63,ry=s*10,rz=-s*9)
        bevel(cover,'gold',s*13.09,20,-3.69,2.32,2.41,5.94,.15,ry=s*10,rz=-s*9)
        bevel(cover,'binding',s*13,20,-6.68,1.18,1.34,.46,.19,rz=-s*9)
        bevel(cover,'gold',s*13,20,-6.97,.62,.71,.48,.19,rz=-s*9)
        # Seven parchment pinions, stepped and splayed around the book hinge.
        wing=cover.joint('fan_'+n,5*s,19,1)
        for i in range(7):
            p=wing.joint('page_'+n+'_'+str(i),6.3*s,19.1,1.5+i*.48)
            z=1.5+i*.48
            start=(.91,3.69,5.46,7.6,8.1,8.63,7.54)[i]
            # Rolled leaves and crenellated ends. A back sheet peeks
            # from the gap between two moving illuminated leaves.
            end=(8.61,19.69,22.37,25.44,25.95,22.16,18.71)[i]
            ey=(32.61,37.13,32.79,27.37,22.27,17.93,11.19)[i]
            h=(3.31,7.04,6.24,5.61,5.2,4.16,3.52)[i]
            start_y=19.65+(3-i)*2.64
            bend=(start+end)*.5
            sweep=(ey+start_y)*.5+((1.63,-1.2,-.61,.11,.93,1.36,1.59)[i])
            tip=3.1 if i in (1,3,4,5) else 1.89
            cross(p,'vellum',s,(start,start_y+.4,z+.48,h*.74,.53,.21),
                  (bend,sweep+.69,z+.71,h,.41,.19),
                  (end+.36,ey+.7,z+.21,h*.42,.16,.2))
            cross(p,'paper',s,(start,start_y,z,h*.87,.42,.16),
                  (bend,sweep,z-.96,h,.51,.19))
            cross(p,'paper',s,(bend,sweep,z-.96,h,.51,.19),
                  (end,ey,z-.64,h*.85,.35,.12,.21 if i<5 else -.33),north='script' if i in (1,2,3) else 'ghost')
            cross(p,'paper',s,(end,ey,z-.64,h*.85,.35,.12,.21 if i<5 else -.33),
                  (end+tip,ey+h*.48,z-.93,.11,.17,.2))
            if i in (1,3,4):
                taper(p,'paper',(s*(end-2.11),ey+.43,z-.74,1.31,.48),
                      (s*(end+.32),ey+.76,z-.38,1.97,.29),
                      (s*(end+(3.86 if i==3 else 2.91)),ey+(.81 if i==1 else -.94),z-.47,.12,.14))
        wing.translate(s*1.66,.89,-2.19)
        # Two brass keys, different lengths. The gaps in the bows are real.
        for i in range(2):
            x=s*(7.25+4.37*i)
            y=10+i*1.4
            hook=cover.joint('chain_'+n+str(i),x,y,0)
            xx=x+s*(2.11 if i else .84)
            bow=y-(5.54 if i else 6.71)
            # Alternating edge-on links and square bows, a continuous
            # hanging chain instead of keys hovering beneath the book.
            hook.beam('gold',(x,y+1.84,0),(x,y-.68,0),.51)
            for j in range(4):
                p=x+(xx-x)*j/3
                h=y-.61-(y-bow-2.74)*j/3
                if j%2==1:hook.hoop('gold',p,h,0,.81,.38,.53,6)
                else:strip(hook,'edge',(p-s*.17,h+.93,0),(p+s*.17,h-.92,0),.46,.76)
            key=hook.joint('key_'+n+str(i),xx,bow+1.4,0)
            key.hoop('gold',xx,bow,0,1.43,.67,.89,4,45,405)
            end=y-(10.48 if i else 12.67)
            bevel(key,'gold',xx,(bow+end)/2-.42,0,.84,bow-end-.38,.97)
            bevel(key,'edge',xx+s*.32,(bow+end)/2-.42,-.54,.19,bow-end-.76,.23)
            for j in range(2):
                bevel(key,'gold',xx+s*.76,end+.42+j*1.24,0,1.59-j*.45,.81,1.01)
            hook.translate(s*.6,-.45,-2.3)
        # Swag pinned at either end, attached to the cover as it shuts.
        for i,(x,y) in enumerate(((1.44,10.45),(1.83,8.91),(2.65,7.49),(3.91,6.38),
                                  (5.52,5.48),(7.16,5.21),(8.81,5.36),(10.26,6.18),
                                  (11.51,7.38),(11.91,8.97),(11.46,10.49))):
            if i%2==0:cover.hoop('gold',x*s,y,-2.49,.86,.46,.68,6)
            else:bevel(cover,'edge',x*s,y,-2.49,2.21,.49,.89,.26,rz=s*(i-5)*18)
    # A worn key hangs behind the silk on a shorter chain.
    witness=spine.joint('ward',-1.11,10,1.11)
    strip(witness,'binding',(-1.11,10,1.11),(-3.66,3.17,.31),.57,.66)
    witness.hoop('gold',-3.71,2.73,.31,.87,.44,.53,4,45,405)
    strip(witness,'gold',(-3.71,2.09,.31),(-3.73,-1.92,.23),.71,.83)
    bevel(witness,'binding',-3.24,-1.49,.23,1.43,.88,.82)
    ribbon=spine.joint('bookmark',0,14.9,-5.23)
    cut(ribbon,'bookmark',R(.11,4.29,1.16,.21,0,-5.32),R(15.81,2.98,.83,.23,0,-5.81))
    for s,n in SIDES:
        strip(ribbon,'bookmark',(s*1.31,14.72,-6.15),(s*1.85,.89,-5.97),.58,.53,end=(.77,.47))
    tip=ribbon.joint('bookmark_tip',0,8,-4.77)
    cut(tip,'bookmark',R(3.71,3.84,1.09,.21,0,-5.17),R(8.17,3.68,1.1,.25,0,-5.32))
    for s,n in SIDES:
        strip(tip,'bookmark',(s*1.02,4.94,-5.24),(s*1.92,1.31,-5.24),2.08,.89,end=(.57,.83))
        strip(tip,'edge',(0,4.37,-5.83),(s*1.84,1.62,-5.86),.79,.61,end=(.52,.57))
        bevel(tip,'gold',s*1.79,3.58,-5.73,.31,3.82,.38)
    bevel(tip,'edge',0,6.47,-5.89,.5,2.5,.51)
    bevel(tip,'edge',0,6.71,-5.91,1.77,.57,.52)
    bevel(tip,'gold',0,6.7,-6.22,.79,.79,.41,rz=45)

    tip.translate(0,-7.62,0)
    spine.translate(0,8.67,0)
    for name,tempo,sweep in [('idle',3.4,1),('walk',1.32,1.62)]:
        clip=r.clip(name,tempo,True)
        clip.sway(spine,(0,1.02*sweep,0),move=True).sway(spine,(2.3*sweep,3.7,1.4),.21)
        clip.move(gaze,{0:ZERO,.11:(.61,0,0),.21:(.61,0,0),.24:(-.23,0,0),
                        .46:(-.23,.12,0),.5:(-.82,.11,0),.69:(-.82,.11,0),.73:ZERO,1:ZERO})
        for sy in (-1,1):
            clip.move('lid_'+str(sy+1),{0:ZERO,.76:ZERO,.79:(0,-sy*3.88,-.7),.82:ZERO,1:ZERO})
        clip.sway(ribbon,(8,5,4),.63).sway(tip,(14,-9,7),.49)
        clip.sway(witness,(6,0,7),.29)
        for s,n in SIDES:
            clip.sway('cover_'+n,(1,s*4.6,s*1.85),.45)
            clip.sway('fan_'+n,(-2,s*8*sweep,s*4.63*sweep),.31,base=(0,s*10,0))
            for i in range(7):
                clip.sway('page_'+n+'_'+str(i),(3,s*6,s*3.71),.36-.036*i)
            for i in range(2):
                clip.sway('chain_'+n+str(i),(8*s,0,9),.56+i*.2)
                clip.sway('key_'+n+str(i),(0,18,11),.42+i*.2)
    # Launching, closing, reading and turning pages use separate time lines.
    for action,length,at,pitch,lift,shut,twist in [
        ('cast',1.4,.55,-27,4,-31,12),
        ('rewrite',2.36,.72,26,5,58,-19),
        ('trick_slam',1.2,.46,-43,7,44,0),
        ('tomes',1.55,.51,37,2,-44,13),
        ('quill',1.34,.5,-21,3,-26,42),
        ('recite',2.2,.57,22,2,-33,9),
        ('snap',1.09,.51,-31,4,63,13),
        ('erase',2.05,.6,-22,3,25,-61),
        ('bind',1.49,.66,14,1,29,15),
        ('bookmark_throw',1.41,.58,-46,5,36,21),
        ('hush',1.87,.64,14,2,58,0)]:
        c=r.clip(action,length)
        c.attack(spine,(pitch,-twist,twist*.42),(-pitch*.77,twist,-twist*.32),(6,5,-2),at)
        c.attack(spine,(0,lift,1.6),(0,.21,-2.6),(0,-.36,0),at,True)
        c.attack(witness,(18,6,-twist*.41),(-13,0,twist*.82),ZERO,at+.04)
        c.attack(lens,(0,0,0),(pitch*.63,-twist,0),(0,-5,0),at)
        c.attack(lens,(0,0,.3),(0,0,-1.71),ZERO,at,True)
        c.attack(ribbon,(-14,0,twist),(66 if action=='bookmark_throw' else 31,0,-twist*.54),(-12,0,3),at+.03)
        c.attack(tip,(-9,-17,7),(32,6,-11),(-24,8,0),at+.07)
        for s,n in SIDES:
            c.attack('cover_'+n,(0,-s*shut*.48,s*9),(0,s*shut,-s*4),(0,s*12,0),at)
            c.attack('fan_'+n,(-7,-s*32,19*s),(9,36*s,-15*s),(0,-9*s,5*s),at)
            for i in range(7):
                d=i-3
                c.attack('page_'+n+'_'+str(i),(-10,s*(20+i*2),-s*d*3),
                         (13,-s*(d*5+29),s*d*2.4),(0,-s*4,0),at+.011*d)
            for i in range(2):
                c.attack('chain_'+n+str(i),(-24,5,s*11),(37,3,s*24),(-15,0,-11*s),at+.02)
                c.attack('key_'+n+str(i),(-15,-13,-7*s),(31,23,22*s),(-5,11,-11*s),at+.071)
    return r
