"""Individually tailored inhabitants of the school.

The twelve trainees wear one house insignia, each with a different cut
of clothes. Skin, hair, eyes, hair ornaments, sleeves, footwear and the
pieces they carry tell their own stories. The silhouette belongs to the
person and the colours of the silk and thread belong to the house.
"""
from folk_art import HAND,S,SWATCH,brim,purse,star,roll
from sect_art import C,F,K,M,U,HOUSES,hair,ribbon,robes,sash,shoulders,sword,tassel

# id, grade, complexion, hair, undercoat, sleeve, trousers, width, brow,
# expression, eye, skirt. In the same order as the marked places.
TAILOR=(
    ('novice',0,6,K,U,'paper','ink',1.0,16,1,'chestnut',4.7),
    ('copyist',1,1,'chestnut',F,U,'paper',.88,-4,1,'ochre',6.7),
    ('orchard',0,3,'copper',U,U,'hide',.91,-11,0,'sage',7.1),
    ('sprinter',1,7,K,C,'skin','coal',1.03,17,1,'brass',5.8),
    ('votary',1,5,'coal',U,U,F,1.15,11,-1,'belt',5.2),
    ('runner',0,0,K,C,C,'ink',.94,15,1,C,3.2),
    ('sleeper',1,0,'blond','paper','paper','belt',.92,-13,-1,'sage',6.9),
    ('dancer',0,3,K,U,U,C,.9,6,0,C,10.6),
    ('herbalist',0,6,'sea','paper',U,C,.99,-5,1,'moss',8.8),
    ('wanderer',1,2,K,'paper',U,'ink',.95,8,-1,'iron',4.7),
    ('angler',0,1,'raven',C,'skin',U,1.06,0,1,'coal',4.1),
    ('reader',1,6,'chestnut',C,U,'berry',.93,-3,1,'chestnut',9.2),
    ('intermediate',2,1,K,C,U,'ink',1.04,23,-1,C,6),
    ('inner',3,3,K,C,C,'ink',.91,7,0,C,10.1),
    ('ringer',2,2,'copper','ink',F,'belt',.97,22,1,'moss',7.4),
    ('sentinel',3,5,'grey','ink',C,'ink',1.16,11,-1,'iron',8.2),
    ('instructor',4),('elder',7),('archivist',5),('sweeper',6),('gardener',6)
)


def glasses(p,mat='gold',one=False):
    a=p.face
    for s in (1,) if one else S:
        a.hoop(mat,2*s,27.51,-5.05,1.59,.29,.25,n=8,start=22.5,stop=382.5)
        a.box(mat,3.99*s,27.88,-4.42,1.34,.29,1.49)
        a.box('white',2*s-.75,28.53,-5.21,.53,.29,.19,rz=38)
    if one:
        a.path('brass',[(3.68,27.76,-5),(4.36,25.1,-4.5),(5.1,26.61,-2.7)],.23)
    else:a.box(mat,0,27.56,-5.06,1.14,.29,.22)


def braid(p,s,x,y,z,n):
    name='braid_'+('east' if s>0 else 'west')
    b=p.head.joint(name,x,y,z)
    x0=x
    for i in range(n):
        u=(i+1)/n
        x=x0+s*(u*(5.69 if n==8 else 6.31 if n==7 else 2.66)+min(u*5,1)*(.95 if n>=7 else 0))
        w=2.58-u*.85+(.36 if n>=7 else 0)
        b.box('locks',x,y,z,w,2.87,w,rz=s*(25 if i%2==0 else -18))
        b.box('locks',x+.48*s*(-1)**i,y-.55,z-.87,w*.76,1.49,1.31,rz=-s*34)
        y-=2.02
        if i in (0,n-1):
            b.box(C,x,y+.56,z,w+.27,.66,w+.21)
            for a in S:b.box(C,x+1.36*a,y+.51,z-.5,1.62,.82,.79,rz=a*31)
    b.box('locks',x+.48*s,y-.85,z,1.43,2.43,1.96,rz=s*19)
    p.motion.append((name,(5,7,6*s),.12*s))


def hairpin(h,x,y,z,s,material=C):
    for dx,dy in [(0,1.03),(1,.28),(.61,-.88),(-.59,-.88),(-1,.28)]:
        h.box(material,x+dx,y+dy,z,1.25,1.24,1.28,rz=-22*s)
    h.box(M,x,y,z-.56,.91,.94,.91,rz=45)


def locks(p,i):
    h=p.head
    a=p.hair
    if i==4:
        h.box('skin',0,31.51,0,7.53,1.08,7.57)
        a.box('skin',0,32.11,0,6.13,.58,6.16)
        for s in S:
            a.box('grey',s*4.21,28.99,.77,.34,2.03,6.28)
            a.box('grey',s*4.19,30.17,1.37,.24,.48,4.97)
            a.box('locks',s*2.03,28.98,-4.58,2.81,.88,.57,rz=16*s)
        return
    if i in (0,5,10,12,13,14,15):
        style={0:'student',5:'flow',10:'bun',12:'long',13:'flow',14:'high',15:'bun'}[i]
        hair(p,style,i in (5,12,13,15))
    if i==1:
        p.locks(-1)
        for s in S:
            h.box('locks',s*4.94,33.35,1.91,4.16,4.61,4.78,rz=-s*19)
            h.box(C,s*4.93,33.24,1.37,4.52,.73,5.73,rz=s*12)
            h.box('brass',s*5.39,33.19,.36,6.54,.51,.55,rz=s*18)
            h.box('wood',s*5.46,33.39,.46,6.71,.47,.44,rz=-s*29)
            tassel(h,'ribbons_'+str(s),s*7.38,32.45,.37,C,.87)
            p.motion.append(('ribbons_'+str(s),(4,0,9*s),.11*s))
        glasses(p,one=True)
    if i==2:
        for j in range(7):
            a.box('locks',(j-3)*1.39,30.96-abs(j-3)*.27,-4.12,1.77,3.72-j%2,1.74,rz=-15-j*4)
            a.box('locks',(j-3)*1.51,32.61-abs(j-3)*.46,-1.8,2.46,2.78,4.88,rx=14,rz=-26)
        for s in S:
            for j in range(4):
                p.face.box('copper',s*(1.57+j*.54),26.57-j%2*.29,-4.39,.25,.23,.23)
        braid(p,1,4.81,28.44,-1.83,7)
    if i==3:
        for s in S:
            for j in range(3):
                h.box('locks',3.56*s,31.32-j*.45,-3.51+j*2.21,2.61,3.41,2.7,rz=s*27)
                h.box('locks',s*(.61+j*1.21),31.44+(j%2),-3.78,1.77,2.26,1.97,rz=-21*s)
            a.box(M,4.75*s,25.73,-1.11,.67,2.04,.63)
            a.box(M,4.75*s,24.89,-1.11,1.27,.46,1.3)
        for j in range(7):
            h.box('locks',(j-3)*.81,34.04+(j%3)*.85,3.91+(j%2)*1.37,3.51,3.82,3.83,rx=j*25,rz=22*j)
        h.box(C,0,33.51,2.74,6.42,1.12,6.28)
        ribbon(h,'tail',-1.37,33.18,4.5,-1,C,1.87)
        p.motion.append(('tail',(13,8,7),.42))
    if i==6:
        h.box(U,0,31.76,1.17,10.34,3.48,10.68,rx=12)
        h.box(U,0,29.31,4.17,10.74,8.34,4.51,rx=-21)
        for s in S:
            h.box('paper',s*4.66,28.87,.87,1.93,8.45,8.77,rz=9*s)
            h.box(U,s*5.21,27.36,-2.52,1.51,6.34,2.9,rz=7*s)
            p.face.box('skin',s*2,28.06,-4.93,2.14,.81,.18)
            p.face.box('ink',s*2,27.79,-5.03,2.26,.26,.17,rz=3*s)
        for j in range(-2,3):
            a.box('locks',j*1.67,30.38,-4.29,2.14,3.02-(j%2)*.57,2.21,rz=-33)
    if i==7:
        a.box('locks',0,30.9,-4.49,8.48,2.7,1.15)
        for s in S:
            h.box('locks',s*4.27,25.79,-2.42,1.37,10.54,3.35)
            h.box('locks',s*4.71,20.97,-2.51,1.04,8.35,2.87,rz=6*s)
        a=p.head.joint('cascade',0,27.84,3.46)
        for j in range(-2,3):
            a.box('locks',j*2,18.62,4.89,2.36,21-abs(j)*1.33,2.74,rx=-8,rz=6*j)
        hairpin(h,4.21,30.82,-3.68,1)
        tassel(h,'petals',5.42,30.08,-3.91,C,.94)
        p.motion.extend((('cascade',(3,7,4),.3),('petals',(11,0,6),.4)))
    if i==8:
        p.locks(-1)
        h.box('locks',0,32.69,.03,8.33,2.16,7.38,rz=-9)
        for s in S:braid(p,s,s*4.49,27.55,1.48,8)
    if i==9:
        for j in range(-3,4):
            m='cloud' if j==1 else 'locks'
            a.box(m,j*1.29,30.76-abs(j)*.24,-4.36,1.18,3.33+abs(j%3)*.99,1.93,rz=17)
            a.box(m,j*1.24,32.56,-1.53,1.53,2.33,5.99,rx=-17,rz=11)
        for s in S:
            h.box('locks',s*4.39,29.67,1.02,1.52,4.91,6.27)
            a.hoop(M,s*4.79,25.52,-1.87,1,.31,n=8)
        a.box('lip',-2.89,26.4,-4.28,.34,1.54,.21,rz=26)
    if i==11:
        p.locks()
        for s in S:
            a.box('locks',4.16*s,27.88,.72,2.05,7.35,7.38,rz=s*17)
            a.box('locks',4.87*s,26.21,-1.38,1.77,3.33,4.81,rz=-26*s)
            a.box(M,3.88*s,32.58,-3.17,1.12,2.39,1.07,rz=31*s)
        h.box(M,0,33.45,-.72,7.94,.66,6.71)
        star(h,4.23,32.19,-4.11,'lantern',1.1)
        glasses(p,'brass')
    if i==14:
        for s in S:
            braid(p,s,3.86*s,27.68,-2.51,6)
            p.face.box('berry',s*3,26.41,-4.32,1.31,.28,.22,rz=s*19)
    if i==15:
        for s in S:
            a.box('locks',s*1.09,25.76,-4.57,2.3,.56,.83,rz=-s*22)
            a.box('locks',s*2.99,24.91,-4.22,1.36,2.09,.9)
        a.box('locks',0,23.68,-4.34,3.91,1.11,1.37)
        a.box('locks',0,22.81,-4.74,1.82,1.29,1.32)


def basket(a,x,y,z,wide=5):
    a.box('wood',x,y,z,wide,4.82,wide)
    a.box('straw',x,y+.21,z,wide+.22,3.92,wide+.21)
    for j in range(3):a.box('hide',x,y-1.69+1.66*j,z,wide+.49,.46,wide+.47)
    for s in S:
        a.box('brass',x+s*wide*.52,y+.78,z,.42,5.97,.56,rz=-s*6)
        a.box('wood',x+s*1.4,y+3.93,z,3.17,.56,.57,rz=-s*14)


def satchel(p,s,cover='hide'):
    p.trim.box('belt',.3,18.34,-4.09,.89,11.74,.59,rz=39*s)
    p.trim.box(M,-2.55*s,21.97,-4.36,1.26,1.11,.32,rz=39*s)
    purse(p.trim,s*4.93,12.76,-2.23,4.15,cover)
    roll(p.trim,s*5.01,14.94,-2.19,4.86,.72,wrap='paper')


def clothes(p,i,coat):
    a=p.trim
    b=p.body
    for s in S:
        x=s*HAND
        if i in (3,4,5,9,10):
            p.fore[s].box('belt',x,14.4,0,3.71,2.93,3.89)
            for k in (13.25,15.56):
                p.fore[s].box(M,x,k,-.02,3.9,.52,4.11)
        if i in (0,2,5,8,9):
            p.arms[s].box(C if i in (0,5) else 'paper',x,17.97,0,4.35,1.59,4.61)
            p.arms[s].box(U,x,18.97,0,4.51,.72,4.68)
        if i in (1,6,7,11):
            p.fore[s].box(U,x,15.61,.37,4.15,3.64,4.26)
            p.fore[s].box('paper',x,14.73,.97,4.39,3.21,5.44)
            p.fore[s].box(U,x,13.6,2.18,4.69,1.22,7.52)
            p.fore[s].box(C if i in (7,11) else M,x,13.46,2.17,4.87,.67,7.72)
        if i in (2,3,4,10):
            p.arms[s].box(M if i in (3,4,10) else 'belt',x,19.42,0,4.06,.78,4.56)
        if i in (0,3,5,9,10):
            a1=p.legs[s]
            for k in (2.79,3.83,4.87):
                a1.box(U if i!=3 else M,s*2.09,k,0,3.99,.62,4.12,rz=s*9)
        if i in (0,4,5,10):
            p.legs[s].box(['coal',U,F][2 if i==4 else 1 if i==10 else 0],s*2.25,8.35,0,4.52,5.47,5)
    if i in (0,1,3,5,7,9,10,11):
        a.box(coat,2.91,19.58,-3.24,3.65,3.88,.51,north='crest')
        if i not in (0,3,4,5,9,10,11):
            p.skirt.box(C,-.88,9.51,-4.67,2.86,5.87,.6,rz=-8,north='crest')
    if i in (0,8,10):
        x=4.54
        a.box('hide',x,11.71,-2.61,2.46,2.57,2.48)
        a.box('straw',x,11.49,-2.61,2.53,1.47,2.56)
        a.box('wood',x,13.47,-2.61,1.31,1.81,1.37)
        a.box(M,x,13.84,-2.61,1.55,.55,1.57)
    if i in (1,5,9,11):
        satchel(p,1,C if i==11 else 'belt')
    if i in (2,8):
        cloth=C if i==2 else 'paper'
        a.box(cloth,0,17.33,-4.13,6.35,6.45,.76,north='crest')
        a.box(cloth,0,9.97,-4.74,8.42,7.59,.77,north='crest')
        a.box(U,0,6.94,-4.73,8.61,.69,.93)
        for s in S:a.box('belt',s*2.58,21.34,-3.58,1.2,4.57,.8,rz=-s*8)
        purse(a,-3.86,12.49,-3.73,2.78,'hide')
        if i==8:
            a.box('moss',-4.22,14.66,-3.97,.72,2.82,.79,rz=28)
            a.box('jade',-3.54,14.63,-3.87,.79,2.13,.79,rz=-18)
        else:
            for n in range(4):a.box(U,1.36+n*.46,9.11+(n%2)*.66,-5.16,.58,.57,.21)
    if i==4:
        # One draped shoulder and large prayer beads.
        a.box('skin',2.54,20.16,-3.03,4.71,6.18,1.39)
        a.box(U,-.25,18.27,-4.14,3.78,10.21,1.16,rz=52)
        a.box(M,.88,17.92,-4.79,.46,9.61,.49,rz=52)
        p.arms[1].box('skin',HAND,20.13,0,4.29,5.39,4.62)
        for j in range(7):
            x=j-3
            a.box('belt',x*1.71,19.16+x*x*.42,-5.29,2,2.06,1.98,rz=21*x)
            a.box('hide',x*1.71+.35,19.58+x*x*.42,-6.26,.57,.36,.21,rz=21*x)
    if i==6:
        p.cloak(U,'paper',16)
        for j in range(8):
            x=(j-3.5)*2.02
            b.box(U,x,22.18-.74*(j%2),-2.63,2.48,2.53,2.26,rz=21*(j%3))
        roll(p.pack,0,14.48,5.71,9.72,1.83,wrap='mist')
    if i==7:
        for s in S:
            p.skirt.box(U,5.18*s,6.98,.42,3.74,12.84,7.39,rz=14*s)
            p.skirt.box(C,5.18*s,2.27,-3.56,4.16,.99,.71,rz=14*s)
            p.skirt.box('paper',s*3.4,8.56,-3.93,2.73,9.42,.56,rz=s*5)
        hairpin(a,3.97,13.83,-3.91,1)
    if i==9:
        p.scarf(C,M)
        p.cape.box(C,-3.17,16.29,3.93,6.32,12.98,1.39,rz=-9)
        p.trim.box(C,-3.97,18,-4.01,6.28,7.49,1.16,rz=-17,north='crest')
        for j in range(4):
            length=7+(j*7)%5
            p.cape.box(C,-2.36-j*1.62,11.38-length/2,4.67,1.49,length,1.01,rz=-11)
        p.arms[-1].box(C,-HAND,21.58,.11,4.96,3.42,5.62,rz=19)
    if i==10:
        a=p.pack
        a.box('straw',0,22.13,4.57,12.83,12.67,1.47,rz=12)
        a.box('straw',0,22.14,4.58,12.84,12.62,1.45,rz=57)
        a.box('hide',0,22.13,5.16,8.18,8.16,1.69,rz=23)
        a.box('straw',0,22.16,6.51,6.23,6.26,2.06)
        basket(p.pack,4.33,14.65,4.29,4.66)
    if i==11:
        p.skirt.box('paper',-3.56,9.56,-4.12,4.13,8.66,1.23,rz=-13)
        hairpin(p.trim,3.68,13.34,-4.13,1,'paper')
    if i>=12:
        p.cloak(C if i in (13,15) else 'belt',M,(9,18,12,15)[i-12])
        shoulders(p,3 if i in (13,15) else 2)
        for s in S:
            p.legs[s].box(M,s*2.09,6,0,4.27,1.24,4.31)
            p.legs[s].box(M,s*2.09,3.8,-2.12,1.04,4.26,.75)
        if i==14:
            p.scarf(F)
            for j in range(3):
                x=-2.72-j*1.56
                a.box('brass',x,11.14,-4.81,1.4,1.3,1.76)
                a.box(M,x,10.36,-4.79,1.81,.72,1.92)
        if i==15:
            for j in range(3):
                a.box('iron',0,19-j*1.47,-3.41,7.74,1.49,.93)
                a.box(M,0,18.42-j*1.47,-3.92,7.67,.33,.38)
            p.arms[1].box('iron',HAND,19.66,0,5.56,4.12,5.73,north='crest')


def dressed(i,school):
    from sect_art import command,matriarch,keeper,helper
    if i in (16,17,18,19):
        return (command,matriarch,keeper,helper)[i-16](school)
    if i==20:
        p=robes('gardener',school,5,'copper','sage',U,'belt',brow=-6,smile=1,width=.97,face=13)
        locks(p,8)
        sash(p,'sage','paper',C,length=6.71)
        p.scarf(F)
        p.cuffs('sage','belt','hide')
        basket(p.pack,0,17.27,5.74,8.44)
        for j in range(5):
            x=(j-2)*1.52
            p.pack.box('moss',x,21.04+j%2,5.83,1.35,4.29,1.46,rz=-x*6)
            hairpin(p.pack,x,22.43+j%2,5.02,1,'blossom' if j%2 else 'paper')
        return p
    name,grade,skin,hue,coat,shirt,pants,width,brow,mouth,eye,hem=TAILOR[i]
    district=list(HOUSES).index(school)
    if district:
        skin=(0,1,2,6,3,7,5)[(i*3+district)%7]
        if i in (0,1,5,7,10,11,12,13,14):
            hue=(K,'copper','chestnut','coal','grey','blond')[(district*3+i+district//3)%6]
    p=robes(name,school,skin,hue,coat,shirt,pants,width=width,eye=eye,brow=brow,
            smile=mouth,face=i,bald=i==4)
    locks(p,i)
    lapel=F if i in (1,3,5,10) else 'ink' if grade>=2 else C
    sash(p,coat,lapel,M if i in (3,7,11,13,15) else U if i in (2,6,8) else 'paper',
         length={0:2.91,3:3.7,4:1.89,5:1.38,9:2.84,10:1.55,12:3.71}.get(i,hem),
         proud=grade>1,cut=i)
    clothes(p,i,coat)
    p.bend_knees()
    sword(p,grade)
    return p


def tailor(i):
    if i==0:
        import ember_novice
        return ember_novice
    if 1<=i<=3:
        import sect_youth
        return sect_youth
    if i in (12,13):
        import sect_court
        return sect_court
    return None


def make(i,school):
    if (specialist:=tailor(i)):return specialist.make(i,school)
    from sect_tailor import fit
    p=dressed(i,school)
    fit(p,i)
    return p


def write(g):
    from sect_forms import timing
    timing(g)
    from sect_motion import study
    from sect_tools import tools
    from sect_idle import life
    for i,profile in enumerate(TAILOR):
        name,k=profile[:2]
        for school in HOUSES:
            p=make(i,school)
            tools(p,i)
            from sect_tailor import belongings
            belongings(p,i)
            if (specialist:=tailor(i)):
                from sect_anatomy import equip
                specialist.finish(p,i)
                equip(p)
            r=p.rig
            if school=='ember':
                study(p,k)
                life(p,i,k)
                if specialist:
                    from sect_stride import follow
                    specialist.pose(p,i)
                    follow(p,i)
                r.write(g)
                template=[j.data for j in r.joints.values()]
            else:
                assert template==[j.data for j in r.joints.values()],(i,school)
                g.save(r.skin.textures['skin'],g.ASSETS/f'textures/entity/folk/{name}_{school}.png')
