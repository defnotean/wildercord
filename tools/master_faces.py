"""The face a pupil sees at the head of their school."""
from master_tailor import gem, bell, pendant
from rig_art import arc

S=(-1,1)
# Eye level, separation, brow pitch, mouth turn, arch. No skin slot here.
EXPRESSION={
    'ember':(3.31,1.61,19,14,-1),
    'gale':(3.27,1.47,9,-1,0),
    'stone':(3.32,1.77,17,0,1),
    'rime':(3.61,1.49,12,-9,1),
    'thunder':(3.26,1.61,25,-11,0),
    'verdant':(3.22,1.69,-2,19,0),
    'hollow':(3.61,1.51,6,0,0),
    'starlit':(3.41,1.59,-7,-4,1),
    'hourglass':(3.28,1.62,21,-15,0),
    'crimson':(3.26,1.57,17,9,1),
    'tide':(3.44,1.59,12,21,-1),
    'iron':(3.46,1.72,8,0,0),
    'dune':(3.21,1.57,16,0,0),
    'echo':(3.26,1.52,6,17,-1),
    'dawn':(3.55,1.6,-9,16,0),
    'venom':(3.47,1.38,22,15,1)
}


def face(p):
    h=p.head
    key=p.school
    hair=p.hair
    w,y=p.hx,p.hy
    shadow=key in ('hollow','venom','iron')
    old=key in ('dawn','hourglass')
    covered=key in ('dune','venom','gale','stone','iron','hollow')
    ash='black' if shadow else 'skin'
    h.box(ash,0,y/2,-.1,w,y,6.38)
    h.box(ash,0,.49,.22,w*.59,1.83,4.43)
    if not shadow:
        for s in S:
            h.box('skin',s*w*.51,2.73,.32,1.03,1.93,1.37)
        h.box(hair,0,y*.67,2.52,w+.27,y*.87,2.66)
        h.box(hair,0,y-.44,-.08,w+.45,1.73,7.24)
        for s in S:
            h.box(hair,s*(w*.5-.18),5.01,.41,1.31,3.89,5.78)
    a,b,brow,smile,g=EXPRESSION[key]
    tall=key in ('verdant','crimson','starlit','echo','rime','gale')
    for s in S:
        x=s*b
        if not shadow:
            h.box(hair,x,a+.95+s*.09*g,-3.54,2.37,.43 if tall else .62,.41,rz=s*brow)
            h.box(hair,x+s*1.11,a+1.08+s*.11*g,-3.55,.73,.32,.31,rz=-s*19)
            if old:
                h.box('hide',x+s*1.13,a-.43,-3.35,.49,.16,.2,rz=s*12)
                h.box('ivory',x+s*1.13,a-.61,-3.36,.47,.21,.23,rz=s*7)
        mark=len(h.boxes)
        if not shadow and key!='dawn':
            width=1.87 if tall else 1.74
            iris=.85 if tall else .73
            h.box('white',x,a,-3.36,width,iris,.27,rz=s*brow*.34)
            h.box(p.eye,x-s*.1,a,-3.54,iris+.15,iris+.09,.26,rz=s*brow*.35)
            h.box('pupil',x-s*.1,a+.09,-3.67,iris*.82,iris*.83,.21)
            h.box('white',x-s*.1-.21,a+.23,-3.81,.26,.22,.15)
            h.box('raven',x,a+iris*.46,-3.77,width+.23,.23,.24,rz=s*brow*.45)
            if tall:h.box('raven',x+s*.93,a+.52,-3.73,.69,.27,.29,rz=s*22)
        elif key=='dawn':
            h.box('raven',x-.41*s,a,-3.57,1.07,.29,.31,rz=s*13)
            h.box('raven',x+.46*s,a,-3.57,1.08,.28,.33,rz=-s*16)
        else:
            h.box(p.lamp,x,a,-3.63 if key=='hollow' else -4.06,
                  1.1 if key=='hollow' else 1.94,.66 if key=='hollow' else .44,.42,rz=brow*s)
        if key!='iron':
            p.eyes(*h.boxes[mark:])
            h.box(hair if not shadow else 'black',x,a-.21,-3.62,1.85,.24,.19,rz=-s*8)
            p.lids(h.boxes[-1])
    if not covered:
        h.box('skin',0,2.59,-3.48,.73,.66,.56,rx=-8)
        h.box('lip',.03,1.53,-3.36,1.57,.22,.21)
        if key in ('tide','ember','dawn'):h.box('ivory',.14,1.55,-3.5,1.42,.24,.19)
        for s in S:
            h.box('lip',s*.88,1.53+smile*.007,-3.41,.68,.21,.23,rz=s*smile)
            if tall:
                h.box('blossom',s*2.32,2.32,-3.36,.52,.13,.14,rz=13*s)
    if key in ('ember','thunder','hourglass','dawn','tide'):
        for s in S:
            if old:
                h.box(hair,s*1.03,2.13,-3.74,2.11,.83,1.1,rz=-s*14)
                h.box(hair,s*2.29,1.41,-3.26,1.08,2.13,1.54,rz=-s*36)
                h.box(hair,s*2.84,1.97,-2.96,1.16,2.57,1.34,rz=-s*9)
            if key=='ember':h.box(hair,s*2.69,2.77,-2.39,1.24,2.11,1.53,rz=-s*9)
        h.box(hair,.08,.28,-3.34,1.67,.97,1.11)
        if key=='hourglass':
            for j in range(4):
                h.box(hair,0,.11-j*.87,-3.72-j*.21,2.08-j*.51,1.07,1.45-j*.27,rx=9)
        elif key=='dawn':
            for j in range(-2,3):
                h.box(hair,j*.91,.42+abs(j)*.14,-3.33+.16*abs(j),1.46,1.99,1.62,rz=22*j)
                h.box(hair,j*.74,-.68+abs(j)*.27,-3.56,1.21,1.43,1.36,rz=-j*11)
        elif key!='tide':
            h.box(hair,.11,-.25,-3.45,1.29,.81,1.01)


def plait(b,x,y,z,s,n,hue,cap):
    for j in range(n):
        u=j/(n-1)
        w=2.09-.82*u
        p=x+s*(2.66*u+.43*(j%2))
        b.box(hue,p,y,z,w,2.18,w,rz=s*(28 if j%2 else -18))
        b.box(hue,p+s*.66,y+.21,z-.66,1.02,1.48,1.05,rz=-23*s)
        if j in (1,n-2):b.box(cap,p,y-.38,z,w+.53,.75,w+.47,rz=s*14)
        y-=1.51
    b.box(hue,p+s*.74,y-.29,z,.89,2.34,1.11,rz=s*28)


def bun(p,hue,x=0,y=8.4,z=2.5,size=1):
    for j in range(5):
        p.head.box(hue,x+(j-2)*.98*size,y-abs(j-2)*.31*size,z,1.7*size,
                   (3.96-abs(j-2)*.54)*size,4.13*size,rz=14*(2-j))


def wisps(h,hue,w=3.18,n=2):
    for s in S:
        h.box(hue,w*s,4.89,-3.12,1.15,3.7,1.43,rz=9*s)
        for j in range(n):
            h.box(hue,(w+.18*j)*s,3.24-j*1.87,-3.1,1.09-.19*j,2.12,1.21-.15*j,rz=s*(7+j*6))
        h.box(hue,2.32*s,6.14,-3.46,1.23,2.9,1.35,rz=33*s)


def tails(b,s,hue,n=2):
    for j in range(n):
        x=0
        y=j*.31
        for u,v in [(3.41,.32),(6.8,1.51),(10.13,4.42),(12.87,5.18),(14.11,7.45)]:
            a=s*(u-.8*j)
            c=-v-1.49*j
            b.beam(hue,(x,y,1.34*j),(a,c,1.34*j),1.26-j*.22,.62)
            x,y=a,c


def portrait(p):
    face(p)
    h=p.head
    key=p.school
    m,k,c,a,d,t,e=p.metal,p.hair,p.cloth,p.light,p.dark,p.contrast,p.lamp
    pony=p.ponytail
    band=p.band_tails
    if key=='ember':
        bun(p,k,-1.11,10.72,1.69,1.32)
        for j,(x,y) in enumerate([(-6.24,7.38),(-5.1,9.78),(-3.29,10.63),(-1.89,12.35),(.29,10.21),(2.83,8.51)]):
            h.box(k,x,y,1.5,2.14,4.11,3.63,rz=37+j*8)
        h.box(a,-.74,8.65,1.94,5.63,1.28,5.69,rz=-4)
        h.box(k,-3.16,12.84,.11,3.18,1.47,2.79,rz=-39)
        gem(h,m,e,.03,5.97,-3.89,1.31)
        for s in S:
            h.box(k,3.29*s,4.42,-1.48,1.17,3.74,3.36,rz=s*9)
            for j in range(3):
                h.box('brass',s*(3.58+j*.5),5.94+.38*j,-2.97,1.33,2.67,1.76,rz=-s*29)
                h.box('lava',s*(3.86+j*.51),6.42+.62*j,-3.58,1.12,2.47,1.53,rz=-s*26)
            h.box(e,s*5.41,8.35,-3.61,1.19,2.66,1.17,rz=s*17)
            h.box('white',s*5.27,9.54,-3.8,.71,1.77,.62,rz=s*19)
        for j in range(3):
            pony.box(k,-3.38-j,2.17-j,1.76+j*.67,7.77,1.77,2.11,rz=16*j-24)
        tails(band,-1,a)
    elif key=='gale':
        wisps(h,k,3.05,1)
        h.box('depth',0,1.37,-.45,7.06,2.34,6.86)
        for s in S:
            h.box('teal',1.52*s,1.97,-3.73,4.01,1.45,.79,rz=-s*14)
        for j in range(6):
            r=9.71-j*1.51
            hue=m if j in (0,5) else 'mint'
            for angle in (0,45):
                h.box(hue,0,5.74+j*.69,.08,r*1.96,.82,r*.85,ry=angle)
                h.box(hue,0,5.74+j*.69,.08,r*.85,.82,r*1.96,ry=angle)
        for s in S:
            h.beam(m,(s*1.47,9.36,-1.47),(s*3.18,5.72,-8.92),.61)
            h.beam(m,(s*1.42,9.38,.06),(s*9.01,5.69,.15),.64)
        h.box(m,0,9.7,0,1.72,.88,1.79)
        plait(pony,-4.41,-1.77,-2.46,-1,12,k,m)
        # Two ribbons fly from the pin at the apex of the hat.
        for j in (0,1):
            pts=[(0,4.32,.14),(4.06,4.18,.95),(8.51,3.47,2.24),
                 (12.31,2.26-2*j,2.73),(15.66,3.17-5.19*j,3.82),(17.32,1.76-7.7*j,4.12)]
            for u,v in zip(pts,pts[1:]):band.beam('lagoon',u,v,.91+j*.46,.67)
    elif key=='stone':
        h.box('char',0,1.18,-2.96,7.73,2.42,2.83)
        h.box(c,0,1.37,-4.33,3.66,2.19,1.61)
        h.box('steel',0,1.56,-5.13,1.04,1.89,.42)
        h.box(c,0,6.26,0,9.42,2.35,8.95)
        h.box('steel',0,5.69,-4.16,9.69,.93,1.11)
        for j in range(-2,3):
            x=j*2.12
            h.box('char',x,7.71+(j%2)*.79,.03,1.49+(j==0)*.32,2.57,6.99)
            h.box(c,x,8.79+(j%2)*.79,-2.53,1.51,.78,2.16)
        gem(h,m,e,0,6.72,-4.99,1.87)
        for s in S:
            h.box('char',s*3.97,3.66,-1.82,1.65,4.2,4.16)
            h.box(m,s*4.47,2.96,-3.76,1.04,1.5,1.27)
            plait(h,s*2.61,1.94,-4.56,s,6,'raven',m)
    elif key=='rime':
        bun(p,k,0,7.61,2.68,.78)
        wisps(h,k,2.92,4)
        for j in range(-3,4):
            pony.box(k,1.29*j,-2.17+abs(j)*.23,1.61,2.01,12.89-abs(j)*.77,2.73,rz=j*6,rx=-21)
            pony.box(k,1.73*j,-9.52+abs(j)*.61,4.41,1.62,6.39-abs(j)*.21,1.92,rz=j*7,rx=-18)
        for s in S:
            for n in range(4):
                angle=n*19+22
                x,y,_=arc(3.01,4.3,4.1+.61*n,angle)
                h.beam('frost',(s*3.12,4.36,.23),(s*x,y,.32),1.19,1.59)
                h.beam('glacier',(s*3.31,4.39,-.56),(s*x,y,-.57),.49,.46)
                q,r,_=arc(x,y,1.63,angle)
                h.beam(e,(x*s,y,.33),(s*q,r,.24),.51,.68)
    elif key=='thunder':
        for j in range(-3,4):
            h.box(k,j*1.32,8.62-abs(j)*.87,-1.24,2.1,6.54-abs(j)*.76,4.64,rz=-j*12)
            h.box(k,j*1.63,7.11-abs(j)*.43,1.9,2.22,4.89,3.61,rz=-j*15)
        for j in range(3):
            h.box(m,-.1+.59*(j%2),9.67-j*1.63,-3.41,1.36,2.22,.79,rz=27)
        for s in S:
            h.box('gold',s*1.53,6.75,-3.59,1.04,3.06,.72,rz=-s*32)
            h.box(m,s*2.59,3.34,-3.98,3.34,.49,.58)
            h.box(m,s*4.54,3.52,0,1.51,1.55,6.87)
            h.path(m,[(s*4.66,3.64,-2.1),(s*4.64,7.13,-2.09),(s*5.99,7.13,-2.09),
                      (s*5.99,10.04,-2.09),(s*5.19,10.04,-2.09),(s*5.19,12.23,-2.09)],.69,1.04)
            h.box(e,s*5.19,12.27,-2.23,.61,.91,.67)
    elif key=='verdant':
        bun(p,k,-3.27,7.12,2.06,1.58)
        for s in S:
            h.box(m,s*3.31,1.46,-1.86,.68,2.27,.73)
            for j in range(3):
                h.box(k,s*(2.81+j*.48),4.89-j,1.16-j*1.31,2.04,2.83,3.33,rz=s*19)
        for j in range(5):
            h.box(k,-1.73-j*.68,6.49-j*.94,-3.13,2.39,2.68,2.32,rz=42+j*4)
        for n,(x,y,rot) in enumerate([(1.12,9.71,14),(3.67,10.49,-34),(5.98,9.41,-61),
                                       (5.65,7.64,-83),(3.89,8.51,-25)]):
            h.box('leaf' if n%2==0 else 'fir',x,y,.08,1.66,3.98,1.74,rz=rot)
            h.box('willow',x,y,-.86,.33,3.67,.24,rz=rot)
        h.beam('scarlet',(2.33,7.36,-2.43),(5.89,3.43,-2.71),.49)
        for j in range(3):gem(h,'brass',m,2.14+j*1.15,7.13-j*.91,-2.86,.82)
        pendant(h,'scarlet','gold',5.87,3.22,-2.61,2.24,.68)
    elif key=='hollow':
        h.box(d,0,3.66,2.55,9.41,9.53,5.04)
        for s in S:
            h.box(c,s*3.83,3.07,-1.49,2.53,8.11,6.44,rz=-s*8)
            h.box(c,s*2.45,7.29,-1.24,2.89,7.68,7.85,rz=s*42)
            h.box('orchid',s*2.33,7.04,-5.28,.68,7.71,.68,rz=s*42)
            h.box('plum',s*3.52,2.19,-4.72,1.01,5.74,1.38,rz=-s*8)
        for j in range(-4,5):
            x,y,_=arc(0,5.93,9.31,90+j*22)
            h.box('amethyst',x,y,1.22,1.98-.11*abs(j),1.61-.12*abs(j),1.64,rz=-j*22,ry=j*13)
            h.box('mauve',x,y+.44,.39,1.54-.12*abs(j),.39,.69,rz=-j*22)
    elif key=='starlit':
        wisps(h,k,3.17,1)
        for s in S:
            h.box(k,s*3.56,3.74,1.42,2.41,4.88,5.98,rz=-s*21)
            h.box(m,s*3.61,1.08,-1.99,.74,1.87,.67)
            for j in range(4):
                x=s*(4.25+j*1.71)
                y=6.49+j*.26
                h.box(a,x,y,.59,1.94,2.71+j*.66,1.87,rz=7*s)
                h.box(m,x,y-1.61-j*.31,-.18,2.03,.46,.68,rz=s*8)
                h.box(m,x,y+1.61+j*.31,-.18,2.03,.32,.64,rz=s*13)
                h.box('sun',x,y+.59*(j%2)-.38,-.41,.38,.58,.23)
            h.box(a,s*8.69,10.07,.71,.98,3.71,1.32,rz=s*16)
        h.box('ivory',2.97,5.93,-3.36,1.18,4.48,1.18,rz=21)
        for j in range(4):
            h.box(m,0,11.69,-.63,.57,9.81 if j%2==0 else 6.82,.78,rz=45*j)
        gem(h,m,e,0,11.69,-1.32,1.31)
        h.box(m,0,7.32,-.41,.64,.62,.59)
    elif key=='hourglass':
        bun(p,k,-1.93,8.71,1.01,.72)
        for s in S:
            h.box(k,s*1.59,6.64,-3.06,3.19,1.94,1.88,rz=-s*16)
            h.box('walnut',s*4.24,3.21,-1.23,2.57,4.21,4.31)
            h.hoop(m,s*4.41,3.29,-3.52,1.74,.63,.61,n=12)
            h.box('tawny',s*4.41,3.27,-3.59,2.72,2.74,.51)
            h.box('char',s*4.41,3.67,-3.99,.33,1.31,.33,rz=18*s)
            h.box('char',s*4.73,3.24,-4.01,1.01,.33,.3,rz=-21*s)
            h.hoop(m,s*4.41,3.29,-3.95,1.28,.16,.29,n=8)
        h.box('walnut',0,7.32,.27,7.19,1.2,6.93)
        h.box('char',0,8.57,.56,5.87,1.79,5.86)
        h.box(m,0,8.43,-.12,10.19,.57,.94)
        for s in S:
            h.box(m,s*5.07,8.47,-.12,1.13,1.21,1.12)
            h.box(m,0,9.09+s*2.03,-3.17,3.88,.61,2.33)
            h.box('ivory',0,9.1,-3.41,.29,4.44,.3,rz=s*37)
            h.box('gold',0,9.1+s*1.46,-3.69,1.86,.55,.52)
        h.box(e,0,9.06,-3.99,.31,.73,.3)
    elif key=='crimson':
        bun(p,k,-.55,7.99,2.69,1.39)
        wisps(h,k,3.09,2)
        for s in S:
            h.box(m,s*3.52,1.13,-1.97,.39,2.21,.52)
            h.box('garnet',s*3.49,.47,-2,1.01,.94,.91)
            for j,(x,y,w,deg) in enumerate(((2.72,6.73,1.79,-68),(4.52,7.93,1.51,-23),
                                             (4.68,9.83,1.16,12),(3.82,11.44,.81,31),(2.69,12.71,.42,51))):
                h.box(a,x*s,y,-1.22,w,2.26,w*1.11,rz=deg*s)
                h.box(t,x*s,y,-1.34-w*.53,w*.41,1.94,.29,rz=deg*s)
            h.box(m,s*3.33,6.92,-1.32,.61,2.18,2.31,rz=21*s)
            h.box(t,s*1.04,8.01,-2.51,1.02,2.81,1.25,rz=-28*s)
        for j in range(5):
            pony.box(k,-1.89-j*.65,-3.44-j*.94,1.68,2.32,13.21+j*.62,3.88,rz=-14,rx=-11)
            pony.box('garnet',-4.86-j*.89,-10.91-j*.55,1.06,1.16,9.3-j*.66,1.21,rz=-21,rx=-13)
        tails(band,-1,t)
        h.hoop(t,-4.26,6.27,2.41,1.63,.81,1.33,9)
    elif key=='tide':
        for j in range(-3,4):
            h.box(k,j*1.13,5.94+.37*(j%2),-3.19,1.72,2.51,1.83,rz=j*19+11)
        for s in S:
            h.box(c,4.17*s,4.83,.72,2.1,8.63,7.24,rz=s*14)
            h.box(c,2.45*s,7.58,-.32,2.86,5.63,6.93,rz=s*67)
            h.box(t,2.48*s,7.23,-3.92,.56,5.54,.56,rz=s*68)
            for j in range(3):
                h.box(a,s*(5.63+j*.27),3.51+j*1.42,.08,1.83,4.32,1.96,rz=-s*(49-j*7))
                h.box(t,s*(5.97+j*.21),4.32+j*1.37,-.86,.57,4.57,.63,rz=-s*(58-j*6))
                pony.box(k,s*(1.23+j*.84),-.43-j*1.63,1.72,3.36,3.77,3.51,rz=26*j)
            h.box('gold',s*3.29,1.83,-3.36,.34,2.36,.37)
            h.box('ivory',s*3.27,1.43,-3.48,1.09,1.09,1.26,rz=45)
            h.box('white',s*3.28,.25,-3.53,1.12,1.32,1.29,rz=37)
            h.path(m,[(0,8.63,-3.58),(s*1.96,8.78,-3.53),(s*2.37,10.94,-3.54)],.67)
        h.box(m,0,9.55,-3.86,.74,5.31,.96)
        h.box('white',0,12.12,-3.89,1.09,1.06,.89,rz=45)
    elif key=='iron':
        h.box(c,0,1.35,-3.5,6.84,2.57,1.83)
        h.box(a,0,1.6,-4.43,.76,3.18,.57)
        for s in S:
            h.box(d,s*3.17,3.31,-2.56,1.01,4.57,3.72)
            h.box(c,s*1.65,1.51,-4.21,2.49,2.43,.71,rz=s*16)
        for i,(height,w) in enumerate(((5.38,7.33),(6.08,6.49),(6.73,5.41),(7.54,4.04),(8.37,3.84),(9.06,3.11),(9.67,1.22))):
            for ry in (0,45):
                h.box(c,0,height,0,w*2,.98,w*.83,ry=ry)
                h.box(c,0,height,0,w*.83,.98,w*2,ry=ry)
            if i in (0,2,4):
                h.box(a,0,height-.36,-.01,w*2+.11,.37,w*.83+.16)
                for t in (-2,-1,0,1,2):h.box(a,t*w*.39,height+.06,-w*.49,.52,.53,.66,rz=45)
        h.box(a,0,10.41,-.04,1.86,.83,1.87)
        h.box('char',0,11.05,0,2.28,1.16,2.21)
        h.box(m,0,11.73,0,2.51,.47,2.58)
    elif key=='dune':
        h.box('tawny',0,1.48,-1.17,7.01,2.3,6.35)
        h.box('tawny',0,1.94,-4.25,7.17,1.14,1.13,rz=14)
        for s in S:
            h.box(k,s*3.28,4.29,-1.89,.99,3.47,3.33,rz=s*3)
        for j in range(4):
            h.box('ivory',0,5.43+j*1.09,.31,9.25-j*.47,1.96,8.64-.43*j,
                  rz=13 if j%2 else -9,rx=j-2)
            h.box('paper',.03,5.24+j*1.1,-3.93+.18*j,8.91-j*.46,.47,.42,
                  rz=13 if j%2 else -9)
        h.hoop('gold',3.32,6.83,-4.61,1.86,.68,.82,12)
        for j in range(8):
            x,y,_=arc(3.32,6.83,2.53,j*45)
            h.box('gold',x,y,-4.52,.6,1.91,.7,rz=j*45+90)
        gem(h,'tawny','gold',3.32,6.83,-4.74,1.33)
        pendant(h,'tawny','gold',4.91,4.82,-3.58,2.77,.64)
        tails(band,-1,'scarlet')
    elif key=='echo':
        for s in S:
            for j in range(4):
                h.box(c,s*(2.67+j*.53),4.58-.24*j,.24+j*.32,1.67,6.66-j*.61,5.91-j*.48,rz=s*(7+3*j))
            h.box(k,s*1.63,5.84,-3.4,2.16,4.17,2.16,rz=-s*32)
            h.box(c,s*2.79,5.31,-3.54,1.61,3.82,1.96,rz=-s*24)
            h.box(m,s*4.28,3.49,-1.67,1.53,1.56,2.26)
            h.box(m,s*5.29,3.54,-1.96,2.28,.76,1.25)
            h.box('glacier',s*5.38,4.62,-2.07,.79,2.1,1.31,rz=-s*9)
            h.box(e,s*5.65,5.38,-2.08,1.69,.77,1.23,rz=-s*9)
            for j in (-1,1):
                h.box(e,s*(5.86+j*.78),6.96,-2.1,.61,3.22,1.18,rz=-s*9)
            bell(h,s*5.61,2.04,-1.78,1.1)
        h.box(k,-.72,6.94,-3.22,1.17,3.26,2.03,rz=36)
        h.box('orchid',.27,5.79,-3.81,1.16,3.48,1.29,rz=16)
    elif key=='dawn':
        for s in S:
            for j in range(4):
                h.box('snow',s*(3.22-j*.86),5.18+.69*j,-2.66+.33*j,2.04,2.11,3.31,rz=s*(j*17-36))
            h.box('white',s*2.41,6.26,-1.66,2.64,2.53,3.71,rz=s*34)
        h.box('white',0,7.41,-2.69,2.48,2.11,2.61,rz=19)
        h.hoop(m,0,3.36,1.53,5.88,.89,.98,18,-6,186)
        for j in range(9):
            theta=j*22.5
            for k in range(3):
                x,y,_=arc(0,3.36,6.99+1.51*k,theta)
                h.box(m if k!=2 else e,x,y,1.51,1.42-k*.48,1.68,.91,rz=theta-90)
    elif key=='venom':
        # One face looks straight ahead while the two eyes of the hood watch over it.
        h.box(d,0,1.52,-3.28,6.14,2.56,1.98)
        h.box('gold',.23,1.06,-4.32,1.79,.29,.42,rz=21)
        h.box(c,0,6.52,-.22,7.87,2.72,8.33)
        for s in S:
            h.box(d,s*2.01,4.67,-3.64,3.21,1.12,1.21,rz=27*s)
            h.box('royal',s*1.87,6.74,-4.57,3.31,2.33,1.33,rz=-14*s)
            h.box(e,s*2.29,6.71,-5.22,1.44,.71,.53,rz=29*s)
            h.box(m,s*1.77,5.32,-5.16,.69,2.01,.78,rz=-s*17)
            for j,(x,y,w) in enumerate([(3.39,7.37,2.62),(4.7,6.37,3.34),(5.52,4.93,3.91),
                                         (5.29,3.34,3.83),(4.56,1.74,3.51),(3.66,.14,2.63)]):
                h.box(c,s*x,y,1.74,w,2.12,5.04,ry=21*s)
                h.box('plum',s*(x+.71),y,-.51,w+.57,1.94,1.47,ry=-17*s)
                h.box('amethyst',s*(x+w*.49),y,-.93,1.26,2.05,1.23,rz=(j*11-31)*s)
                h.box(m,s*(x+w*.61),y,-1.67,.44,1.83,.58,rz=(j*11-31)*s)
            h.box('plum',s*4.18,2.54,-1.73,1.71,5.54,1.13,rz=s*13)
    else:raise ValueError(key)
