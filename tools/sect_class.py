"""Individually tailored inhabitants of the school.

The twelve trainees wear one house insignia, each with a different cut
of clothes. Skin, hair, eyes, hair ornaments, sleeves, footwear and the
pieces they carry tell their own stories. The silhouette belongs to the
person and the colours of the silk and thread belong to the house.
"""
from folk_art import S
from sect_art import C,F,K,U,HOUSES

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
    # Wide, swept braids clear the school robes. Travellers still wear
    # the narrower braid fitted between their cloak and shoulder plate.
    broad=n>=7 and not p.rig.name.startswith('traveller_')
    span=(5.69 if n==8 else 6.31 if n==7 else 2.66) if broad else 2.66
    for i in range(n):
        u=(i+1)/n
        x=x0+s*(u*span+min(u*5,1)*(.95 if broad else 0))
        w=2.58-u*.85+(.36 if broad else 0)
        b.box('locks',x,y,z,w,2.87,w,rz=s*(25 if i%2==0 else -18))
        b.box('locks',x+.48*s*(-1)**i,y-.55,z-.87,w*.76,1.49,1.31,rz=-s*34)
        y-=2.02
        if i in (0,n-1):
            b.box(C,x,y+.56,z,w+.27,.66,w+.21)
            for a in S:b.box(C,x+1.36*a,y+.51,z-.5,1.62,.82,.79,rz=a*31)
    b.box('locks',x+.48*s,y-.85,z,1.43,2.43,1.96,rz=s*19)
    p.motion.append((name,(5,7,6*s),.12*s))


def basket(a,x,y,z,wide=5):
    a.box('wood',x,y,z,wide,4.82,wide)
    a.box('straw',x,y+.21,z,wide+.22,3.92,wide+.21)
    for j in range(3):a.box('hide',x,y-1.69+1.66*j,z,wide+.49,.46,wide+.47)
    for s in S:
        a.box('brass',x+s*wide*.52,y+.78,z,.42,5.97,.56,rz=-s*6)
        a.box('wood',x+s*1.4,y+3.93,z,3.17,.56,.57,rz=-s*14)


def tailor(i):
    if i==0:
        import ember_novice
        return ember_novice
    if 1<=i<=11:
        import sect_youth
        return sect_youth
    if 12<=i<len(TAILOR):
        import sect_court
        return sect_court
    raise IndexError(i)


def make(i,school):
    return tailor(i).make(i,school)


def equipped(i,school):
    from sect_tools import tools
    from sect_tailor import belongings
    from sect_anatomy import equip
    p=make(i,school)
    tools(p,i)
    belongings(p,i)
    tailor(i).finish(p,i)
    equip(p)
    from sect_footing import divisions
    divisions(p,i)
    return p


def write(g):
    from sect_forms import timing
    from sect_motion import study
    from sect_idle import life
    from sect_stride import follow
    timing(g)
    for i,profile in enumerate(TAILOR):
        name,k=profile[:2]
        for school in HOUSES:
            p=equipped(i,school)
            r=p.rig
            if school=='ember':
                study(p,k)
                life(p,i,k)
                tailor(i).pose(p,i)
                follow(p,i)
                r.write(g)
                template=[j.data for j in r.joints.values()]
            else:
                assert template==[j.data for j in r.joints.values()],(i,school)
                g.save(r.skin.textures['skin'],g.ASSETS/f'textures/entity/folk/{name}_{school}.png')
