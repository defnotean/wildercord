"""Ceremonial tailoring for the sixteen martial schools. A seven by
seven stitch appears on the sash, the mantle, and the school banners.
Every disciple's practice sword is attached to the articulated right hand.
"""
from folk_art import Person,SWATCH,S,HAND,brim,purse,star

# Silk, secondary cloth, metal, luminous inlay, crest rows.
HOUSES={
    'ember': ('carmine','ochre','gold','cinder','08 49 6b 3e 1c 2a 49'),
    'gale': ('sea','jade','silver','wisp','07 0e 1b 36 2c 58 20'),
    'stone': ('sage','hide','brass','lantern','08 1c 3e 77 55 5d 7f'),
    'rime': ('blue','mist','silver','wisp','08 2a 1c 7f 1c 2a 08'),
    'thunder': ('indigo','blue','gold','lantern','04 0c 18 3e 0c 18 10'),
    'verdant': ('jade','sage','gold','jade','41 49 2a 1c 3e 08 36'),
    'hollow': ('violet','coal','silver','gem','1c 22 49 55 49 22 1c'),
    'starlit': ('indigo','violet','gold','wisp','08 08 1c 77 1c 08 08'),
    'hourglass': ('mulberry','ochre','gold','lantern','7f 22 14 08 14 2a 7f'),
    'crimson': ('berry','carmine','brass','cinder','1e 30 61 65 63 36 1c'),
    'tide': ('blue','sea','silver','wisp','0e 13 26 47 49 36 00'),
    'iron': ('iron','coal','brass','cinder','1c 08 7f 3e 1c 1c 3e'),
    'dune': ('ochre','hide','gold','lantern','08 2a 41 1c 3e 63 3e'),
    'echo': ('violet','mulberry','silver','gem','08 1c 22 2a 22 7f 08'),
    'dawn': ('ochre','carmine','gold','lantern','08 2a 08 1c 22 7f 3e'),
    'venom': ('moss','sea','silver','jade','3e 41 66 1c 08 08 14')
}
ORDER=('novice','outer','intermediate','inner','instructor','archivist','sweeper','elder')
C='silk'
F='accent'
M='thread'
K='raven'
U='white'
Y=12.47


def robes(name,school,skin,hair,coat,shirt,trousers,**kwargs):
    a,b,c,d,mark=HOUSES[school]
    # These four slots have constant tile coordinates across all variants.
    dyes={k:SWATCH[v] for k,v in [(C,a),(F,b),(M,c),('fire',d)]}
    dyes['locks']=SWATCH[hair]
    dyes['blush']='8b3932 b75e4f e4836b f09b7d fbc3aa'
    if name!='outer':
        from folk_art import SKINS
        dyes['skin']=SKINS[skin]
        if school=='ember':
            dyes[C]='511926 822338 b33535 df5540 ff9256'
            dyes[F]='622128 a44127 d4753c f1a54b ffc87c'
            dyes[M]='753432 b65b31 e59e4b ffda7b fff0ad'
            if hair==K:dyes['locks']='10101a 211b25 312530 483841 71514e'
            if hair=='cloud':dyes['locks']='686178 9f96a4 cdc4c5 e4dede fff2e9'
            if name=='herbalist':dyes['locks']='192724 30413d 536659 76887a b4c19b'
            if name=='orchard':dyes['locks']='5f2821 a84221 d47038 f69b57 ffc386'
            if name=='reader':dyes['skin']=SKINS[0]
            if name=='copyist':dyes['skin']=SKINS[6]
            if name=='sprinter':dyes['skin']='361723 69362c 915138 b67347 e39765'
            if name=='instructor':dyes['skin']=SKINS[0]
            if name=='wanderer':dyes['skin']='3b1c25 67332d 90533a ba754f dba675'
            if name=='elder':dyes['skin']=SKINS[3]
            if name=='sweeper':dyes['skin']=SKINS[0]
            if name=='sweeper':dyes['iron']='2b2028 403033 614844 85665a b1907a'
    p=Person(name,skin,'locks',coat,shirt,trousers,dyes=dyes,**kwargs)
    rows=[int(row,16) for row in mark.split()]
    p.rig.texture('crest',11,11,lambda x,y:
        (M,2+((x+y)%3)) if 2<=x<=8 and 2<=y<=8 and rows[y-2]&(1<<(8-x)) else None)
    return p

def ribbon(parent,name,x,y,z,s,mat=C,width=1.24):
    r=parent.joint(name,x,y,z)
    r.box(mat,x+s*1.45,y+.17,z+.5,3.42,width,.64,ry=-s*19,rz=s*14)
    r.box(mat,x+s*4.25,y-.43,z+1.64,3.73,width,.66,ry=-s*22,rz=-s*29)
    r.box(mat,x+s*6.76,y-1.72,z+2.72,2.19,width,.69,ry=-s*27,rz=-s*4)
    r.box(M,x+s*7.46,y-1.85,z+3.02,.48,width+.06,.73,ry=-s*25)
    return r


def tassel(h,name,x,y,z,hue=C,size=1):
    r=h.joint(name,x,y,z)
    r.box(M,x,y-.47*size,z,.32,size,.34)
    r.box(M,x,y-1.27*size,z,.97*size,.97*size,.83*size,rz=45)
    r.box('belt',x,y-1.97*size,z,.66*size,.51*size,.71*size)
    r.box(hue,x,y-3.27*size,z,1.07*size,2.17*size,.89*size)
    r.box(F,x,y-3.31*size,z-.51,.28,2.34*size,.26)
    return r


def sash(p,coat,lapel,lining,*,length=8,proud=False,cut=None):
    # Overlapping lapels, angled hem, crest and a belt with braided ties.
    b=p.body
    t=p.trim
    b.box(coat,0,18.91,-2.49*p.width,8.25*p.width,8.22,.65)
    for s in S:
        x=1.83*s
        z=(-3.01 if s>0 else -3.41)*p.width
        t.box(lining,x,20.15,z,2.31,7.81,.66,rz=-s*34)
        t.box(lapel,x,20.15,z-.35,1.39,7.98,.42,rz=-s*34)
        t.box(lining,x-.73*s,20.61,z-.6,.27,7.56,.23,rz=-s*34)
    b.box(lapel,0,14.07,-.08,9.37*p.width,2.35,6.17*p.width)
    t.box(lining,0,14.24,-3.23*p.width,9.39*p.width,.52,.43,rz=-5)
    star(t,0,14.11,-3.62*p.width,'fire',1.26 if proud else .88)
    t.box(lapel,3.92,13.31,.69,2.43,1.8,4.12,rz=-12)
    ribbon(b,'tie',4.06,13.94,1,1,lapel,1.44 if proud else .83)
    tassel(b,'knot',2.39,13.22,-4.16,lapel,1.27 if proud else .91)
    p.motion.extend((('tie',(9,10,8),.11),('knot',(6,0,8),.6)))
    # Short jackets end at the hip. Let the leg, rather than the
    # hanging robe, carry the gathered folds of these garments.
    if cut in (0,3,4,5,9,10,12):
        for s in S:
            p.legs[s].box(coat,s*2.48,13-length*.52,-.08,5.03,length,6.59,rz=8*s)
            p.legs[s].box(lining,s*2.49,13-length,-.11,5.24,.42,6.73,rz=8*s)
        b.box(coat,0,19.14,2.82*p.width,7.31,7.34,.52,south='crest')
        return
    for s in S:
        a=p.skirt
        for i in range(3):
            y=13-(i+.5)*length/3
            x=(2.34+i*.7)*s
            a.box(coat,x,y,0,4.98+i*.93,length*.36,6.66+i*.46,rz=8*s)
            a.box(lining,x+s*(2.18+i*.4),y,-3.33-.23*i,.6,length*.38,.75,rz=9*s)
        a.box(lapel,3.65*s,13-length,-.08,7.09,.78,7.88,rz=6*s)
        if proud:a.box(M,3.61*s,13.75-length,-3.92,6.96,.47,.39,rz=6*s)
    a.box(lining,-.53,12.59-length*.5,-3.84,4.05,length+1,.82,rz=-6)
    a.box(coat,-.69,12.95-length*.5,-4.32,3.41,length+.48,.43,rz=-6,north='crest')
    a.box(M,-1.11,13.34-length,-4.63,3.41,.38,.32,rz=-6)
    b.box(coat,0,19.14,2.82*p.width,7.31,7.34,.52,south='crest')


def hair(p,kind,high=False):
    h=p.head
    a=p.hair
    color=p.hair_color
    if kind=='student':
        h.box(C,0,29.89,-.15,9.6,1.62,9.04)
        a.box(F,0,29.3,-4.67,9.67,.37,.25)
        for i in (-3,-2,-1,0,1,2,3):
            a.box(color,i*1.17,32.76-abs(i)*.43,-1.94,1.91,3.11,5.04,rx=7+i*4,rz=-29+i*4)
        for s in S:
            a.box(color,4.38*s,29.64,-3.28,1.34,4.57,1.98,rz=17*s)
            a.box(color,4.77*s,32.12,-.7,1.29,3.77,3.24,rz=-54*s)
        a.box(color,.35,33.37,2.14,2.89,3.31,4.44,rx=-25,rz=19)
        a.box(color,-2.6,30.54,-4.47,1.32,3.19,1.02,rz=-29)
        a.box(color,2.8,29.81,-4.69,1.39,4.55,.97,rz=-29)
        ribbon(h,'knot_tail',3.43,30.41,3.07,1)
        ribbon(h,'knot_tip',3.43,29.44,3.47,1,F).translate(-1,-.56,0)
        p.motion.extend((('knot_tail',(3,12,9),.26),('knot_tip',(7,16,8),.4)))
        return
    for s in S:
        for i in range(3):
            a.box(color,s*(1.46+i*1.41),31.56-i*.49,-3.84,1.79,3+i*.45,2.42,
                  rx=-6,rz=-s*(28+i*2))
        a.box(color,s*4.15,28.1,-3.97,1.13,5.83,1.48,rz=s*9)
        a.box(color,s*3.39,29.83,-4.67,1.16,2.77,1.21,rz=-s*19)
        if s==1:
            a.box(color,2.26,31.21,-4.91,1.21,3.74,1.12,rz=24)
        if kind=='elder':
            a.box(color,s*4.47,29.73,1.83,2.83,4.34,7.53,rz=17*s)
        if kind in ('long','elder','flow'):
            a.box(color,s*4.7,23.34,-3.41,1.16,5.12,1.58,rz=-s*13)
            a.box(color,s*5.1,20.08,-3.19,.76,2.49,1.28,rz=s*19)
    h.box(color,0,32.71,2.07,6.4,2.77,6.78,rx=8)
    if kind=='book':
        h.box(color,0,26.41,3.84,7.5,7.39,2.02)
        return
    h.box(C,0,33.89,4.12,5.4,2.28,5.62,rx=18)
    h.box(color,0,35.31,4.33,5.46,3.23,5.22,rx=26)
    h.box(M,0,34.27,4.4,5.85,.85,5.78,rx=17)
    if high:
        h.box(M,0,34.19,1.08,4.37,1.21,1.41)
        h.box(M,0,35.04,1.34,1.21,3.3,1.21,rx=-13)
        star(a,0,34.49,.19,'fire',.86)
        for s in S:
            h.box(M,s*1.81,35.14,1.31,.94,2.36,1.18,rz=-s*33)
            a.box(M,s*3.36,33.95,3.45,3.79,.45,.55,rz=s*7)
            tassel(h,'crown_'+str(s),5*s,34.11,3.52,C,.78)
            p.motion.append(('crown_'+str(s),(8,1,s*6),.07*s))
    if kind in ('flow','high','elder','long'):
        tall=kind in ('flow','elder')
        a=h.joint('fall',0,34,5.41)
        a.box(color,0,33.12,6.51,6.36,5.41,3.4,rx=-19)
        a.box(color,0,28.21,7.76,5.7,6.82,3.7,rx=-11)
        for s in S:
            a.box(color,s*2.92,26.49,7.66,2.31,9.56,2.73,rx=-9,rz=8*s)
            if tall:
                for i in range(3):
                    a.box(color,s*(2.11+1.62*i),21.33-i*4.78,8.56+i*1.12,
                          4.74-i,5.87,3.57-i*.31,rx=-11,rz=s*(21-7*i))
                    a.box(color,s*(4.25+1.69*i),20.73-i*4.78,8.16+i*1.1,
                          1.51,5.81,2.23,rx=-13,rz=s*(9+6*i))
        if tall:
            a.box(color,0,20.29,9.04,4.68,12.6,3.33,rx=-14)
            a.box(color,0,12.18,10.56,3.17,5.39,2.48,rx=-6)
        ribbon(a,'wake',3.14,32.69,7.44,1,C,1.33)
        p.motion.extend((('fall',(4.5,6,4),.4),('wake',(11,13,10),.11)))

def shoulders(p,k):
    for s in S:
        a=p.arms[s]
        x=HAND*s
        frame=M if k>=3 else F
        body='ink' if k==4 else C
        a.box(body,x,21.76,.16,4.69,2.64,5.56,rz=-s*8)
        a.box(frame,x+s*.34,21.17,0,5.12,.67,5.98,rz=-s*12)
        a.box(body,x+s*.58,20,0,4.86,1.81,5.81,rz=-s*12,north='crest')
        if k>=3:
            for i in range(3):
                a.box(M,x+s*(.83+i*.21),22.73-i*.76,-2.51,4.49-i*.56,.74,1,
                      ry=-s*12,rz=s*(31-11*i))
            star(a,x-.45*s,22.26,-3.26,'fire',.85)
        a=p.fore[s]
        if k not in (3,5,7):
            a.box('coal',x,15.36,0,3.72,3.47,4.1)
            a.box(M,x,16.82,0,4.13,.73,4.45)
            a.box(C,x,13.8,0,4.02,.77,4.42)
            continue
        # Hanging panel under the arm, cut away to leave the hand free.
        for i in range(3):
            a.box(body,x,16.07-i*1.33,.51+i*.52,4.24+i*.59,1.97,5.21+i*.92)
        a.box(frame,x,12.17,1.82,5.87,.81,7.32)
        a.box(U,x,11.64,2.14,5.11,.76,6.13)
        a.box('skin',x,11.46,-1.42,3.42,2.94,2.97)
        a.box(body,x,14.14,4.88,5.51,4.76,4.03,south='crest')
        a.box(frame,x,12,5.57,5.82,.66,3.51)


def sword(p,grade):
    # The articulated marker is the only pivot from which the school
    # blade and its trail are drawn. It carries no duplicate steel.
    p.grip[1].joint('kit_steel',HAND,Y,-.24)


def pupil(grade,school,variation=0):
    coat=[U,U,C,C][grade]
    skin=[0,3,1,3][grade]
    locks=[K,'chestnut',K,K][grade]
    if variation:
        skin,locks=((1,'coal'),(2,K),(3,'copper'))[variation-1]
    p=robes(ORDER[grade],school,skin,locks,
            coat,U if grade<3 else C,'ink' if grade!=1 else 'paper',
            brow=[12,19,23,7][grade],smile=[1,0,-1,0][grade],eye=C if grade>=2 else 'chestnut')
    hair(p,['student','high','long','flow'][grade],grade>0)
    sash(p,coat,C if grade<2 else 'ink',F if grade==1 else 'paper' if grade<3 else M,
         length=[4.7,6,6,10.1][grade],proud=grade>1)
    if grade<2:
        for s in S:
            x=s*HAND
            p.arms[s].box('paper',x,17.53,0,4.41,1.56,4.55)
            p.arms[s].box(U,x,18.38,0,4.62,.72,4.68)
            p.fore[s].box(C,x,14.1,0,3.56,1.42,3.87)
            p.legs[s].box('belt',s*2.09,5.88,0,4.11,1.29,4.23)
        p.body.box(coat,3,20,-3.12,3.65,3.88,.51,north='crest')
    else:
        p.cloak(C if grade==3 else 'belt',M,18 if grade==3 else 9)
        shoulders(p,grade)
        for s in S:
            p.legs[s].box(M,s*2.09,6,0,4.27,1.24,4.31)
            p.legs[s].box(M,s*2.09,3.8,-2.12,1.04,4.26,.75)
    sword(p,grade)
    return p


def command(school):
    p=robes('instructor',school,1,K,'ink','coal','coal',width=1.17,brow=24,age=True)
    hair(p,'bun')
    f=p.face
    for s in S:
        f.box(K,s*1.2,25.67,-4.66,2.5,.84,.93,rz=-s*16)
        f.box(K,s*2.8,24.81,-4.14,1.43,2.38,1.45,rz=-s*16)
        f.box(K,s*3.7,25.93,-3.59,1.02,2.98,2.02)
    f.box(K,0,24,-4.47,5.2,1.67,1.49)
    f.box(K,0,23.59,-4.86,3.61,1.71,1.15)
    f.box('lip',2.93,26.19,-4.45,.38,1.93,.31,rz=-28)
    f.box('lip',3.27,28.66,-4.44,.39,1.61,.33,rz=-28)
    sash(p,'ink',C,M,length=7,proud=True)
    shoulders(p,4)
    for s in S:
        p.arms[s].box('skin',s*HAND,17.59,-.15,4.71,3.06,4.44)
        p.fore[s].box('skin',s*HAND,15.46,-.14,4.26,3.91,4.48)
        p.fore[s].box('ink',s*HAND,13.63,-.54,4.47,2.64,4.61)
        p.fore[s].box(M,s*HAND,14.77,-.55,4.55,.54,4.73)
    a=p.pack
    a.beam('ink',(-9,4,4),(7,25,4),2.67,2.19)
    a.beam(M,(-9,4,4),(-8.22,5,4),3,2.55)
    a.beam(M,(6,24,4),(12.5,32.52,4),1.2)
    a.beam('belt',(7,25,4),(11.93,31.4,4),1.46)
    a.beam(M,(3,27.5,4),(10,22.15,4),1.28,2.51)
    a.box(M,12.12,31.71,4,2.14,1.54,2.18,rz=-36)
    tassel(a,'pennon',12.45,31.91,4.54,C,1.4)
    p.motion.append(('pennon',(5,11,12),.2))
    return p


def keeper(school):
    p=robes('archivist',school,0,'chestnut',U,'paper',C,smile=1,brow=-6)
    hair(p,'book')
    sash(p,U,C,M,length=9.34,proud=True)
    shoulders(p,5)
    h=p.head
    h.box(C,0,33.73,.08,9.48,5.41,9.31,north='crest')
    h.box(M,0,31.19,.02,9.84,.76,9.51)
    h.box('belt',0,36.79,0,12,.72,11.79)
    for s in S:
        h.box(C,s*5.68,33.46,.4,3.68,.68,3.85,rz=s*15)
        tassel(h,'drop_'+str(s),7.19*s,33.81,.43)
        p.motion.append(('drop_'+str(s),(4,3,s*8),s*.18))
    a=p.grip[1].joint('kit_brush',HAND,Y,0)
    a.box('belt',HAND,Y,-1.86,4.65,9.2,4.2,north='crest')
    for t in S:
        a.box(M,HAND,Y+4.19*t,-1.81,4.94,.61,4.44)
        a.box('paper',HAND+t,Y+5.46,-1.71,1.78,3.51+.41*t,2.32,rz=-t*9)
        a.box('wood',HAND+t*1.19,Y+7.12+.26*t,-1.73,1.08,.88,1.26)
    a=p.grip[-1].joint('kit_pen',-HAND,Y,0)
    a.box('wood',-HAND,Y-.22,-.54,.95,11.64,.92)
    a.box(M,-HAND,Y+5.44,-.58,1.01,1.04,1.06)
    a.box(M,-HAND,Y-5.77,-.56,.93,1.27,1)
    a.box('paper',-HAND,Y-7.01,-.54,1.26,2.1,1.14)
    a.box('ink',-HAND,Y-8.29,-.53,.65,1.54,.78)
    return p


def helper(school):
    p=robes('sweeper',school,1,K,'iron','mist','coal',smile=1,brow=-9)
    hair(p,'book')
    sash(p,'iron','belt',C,length=5.54)
    h=p.head
    brim(h,'straw',32.5,8,.99,8,-8)
    brim(h,'hide',33.12,6.4,.68,8,-8)
    brim(h,'straw',33.65,5.4,1,8,-8)
    brim(h,'straw',34.51,4.39,1.25,8,-8)
    brim(h,'belt',35.17,3.71,.83,8,-8)
    brim(h,'straw',35.91,3.34,1,8,-8)
    purse(p.trim,4.74,12.65,-2.26,3.82,'hide')
    p.body.box('paper',3,19.48,-3.32,2.66,7.34,1.59,rz=4)
    p.body.box(U,3.07,16.37,-3.6,2.82,.81,1.57)
    for s in S:p.arms[s].box('iron',s*HAND,17.96,0,4.37,1.76,4.77)
    a=p.grip[-1].joint('kit_broom',-HAND,Y,0)
    a.box('wood',-HAND,Y-.81,-.24,1.19,24.52,1.19)
    for j in range(4):
        a.box('hide',-HAND,Y-7.88+6.18*j,-.24,1.41,.62,1.41)
    a.box('straw',-HAND,Y-10.36,-.24,3.81,4.34,3.86)
    a.box('belt',-HAND,Y-9.81,-.24,4.22,.82,4.26)
    for j in range(-2,3):
        a.box('straw',-HAND+j*1.18,Y-13.58,-.24,1.46,5.26-abs(j)*.48,5.27,rz=j*13)
    return p


def matriarch(school):
    p=robes('elder',school,4,'cloud','ink','ink',C,eye=C,brow=8)
    hair(p,'elder',True)
    sash(p,C,'ink',M,length=11.74,proud=True)
    p.cloak('ink',C,21)
    shoulders(p,7)
    for s in S:
        a=p.skirt
        ribbon(p.cape,'silk_'+str(s),4.68*s,19.36,3.68,s,C,1.69)
        p.motion.append(('silk_'+str(s),(12,16,9),.56*s))
        for j in range(3):
            a.box('ink',s*(4.88+j*1.27),10.8-j*4.37,.42,3.25,5.03,7.44+j*.42,rz=s*18)
            a.box(M,s*(4.45+j*1.27),10.83-j*4.37,-3.41-j*.21,.51,5.03,.71,rz=s*18)
        a.box(C,s*6.76,2.43,-3.72,4.61,4.58,1.41,rz=8*s,north='crest')
        for i in range(3):
            p.head.box(M,s*(3.71+i),34.65-i*.64,.78,1,4.33,1.39,rz=-s*(33+i*16))
        p.head.box(M,s*6.39,33.41,1.28,4.53,.44,.52)
        tassel(p.head,'earring_'+str(s),s*8.31,33.28,1.26,M,.62)
        p.motion.append(('earring_'+str(s),(6,0,8*s),.4*s))
    star(p.face,0,29.88,-4.61,'fire',.6)
    # Gem spinning freely above the palm. The ritual is harmless.
    palm=p.grip[-1].joint('kit_ember',-HAND,Y,0)
    palm.box('skin',-HAND-.61,Y+.27,-1.42,4.66,1.68,4.17)
    for j in range(3):
        palm.box('skin',-HAND-2.69,Y+1.01,-.62-j,1.41,.97,.92,rz=-34)
    h=palm.joint('pearl',-HAND,Y+6.46,-.61)
    h.box('fire',-HAND,Y+6.46,-.61,3.71,3.71,3.38,ry=45,rz=45)
    h.box(C,-HAND,Y+6.46,-.61,2.89,4.93,3.42,ry=45)
    h.box(M,-HAND,Y+4.71,-.61,3.6,.48,3.61,ry=45)
    h.box(M,-HAND,Y+8.84,-.61,1.42,1.42,1.51,rz=45)
    for s in S:
        h.box('fire',-HAND+4.08*s,Y+6.48+s,-.63,.67,.67,.67,rz=45)
        h.box(M,-HAND+3.52*s,Y+6.4,-.4,.48,.47,2.53,ry=34)
    return p


def write(g):
    from sect_motion import study
    for k,name in [(1,'outer')]:
        for school in HOUSES:
            p=pupil(k,school) if k<4 else (command,keeper,helper,matriarch)[k-4](school)
            r=p.rig
            if school=='ember':
                study(p,k)
                r.write(g)
                skeleton=[j.data for j in r.joints.values()]
            else:
                assert skeleton==[j.data for j in r.joints.values()],(name,school)
                g.save(r.skin.textures['skin'],g.ASSETS/f'textures/entity/folk/{name}_{school}.png')
