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
    # The adult road coats use their house's original cloth and hair.
    if name!='outer' and not name.startswith('traveller_'):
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


def write(g):
    # A legacy or summoned Outer with no matching seat keeps its stable
    # model and animation IDs. The body uses the outer copyist's frame.
    from sect_class import equipped
    from sect_motion import study
    from sect_stride import follow
    for school in HOUSES:
        p=equipped(1,school)
        r=p.rig
        if school=='ember':
            r.name=p.role='outer'
            r.stem='folk/outer'
            study(p,1)
            follow(p,1)
            r.write(g)
            skeleton=[j.data for j in r.joints.values()]
        else:
            assert skeleton==[j.data for j in r.joints.values()],school
            g.save(r.skin.textures['skin'],g.ASSETS/f'textures/entity/folk/outer_{school}.png')
