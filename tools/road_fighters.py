"""Original travelling teachers, revenant and breaker.
The travelling coats split at the hip and fasten on both thighs.
Every weapon is a separate forge, see travel_arms.py.
"""
from folk_art import SWATCH,Person,HAND as X,S,brim,purse,star
from sect_art import HOUSES,C,M,F,U,K,robes,ribbon,tassel,hair
from sect_class import braid
from math import sin,cos,radians


# Tanned skin, hair, coat, shirt, brows, width, eye, hem
DRESS={
    'ember':    (2,K,'carmine','carmine',14,1,'chestnut',4),
    'gale':     (1,'cloud','sage','sage',-5,.94,'sea',7),
    'starlit':  (4,'mist','indigo','violet',6,.95,'gem',8),
    'thunder':  (5,K,'ochre','skin',19,1.12,'belt',6),
    'rime':     (6,'grey','blue','mist',4,.92,'glass',6),
    'stone':    (7,'coal','sage','hide',8,1.19,'moss',4),
    'verdant':  (3,'copper','moss','jade',-3,.94,'moss',7),
    'hollow':   (5,'raven','coal','violet',14,.96,'violet',9),
    'hourglass':(1,'chestnut','mulberry','ochre',7,1.06,'chestnut',6),
    'crimson':  (0,'raven','berry','coal',19,.95,'lip',4),
    'tide':     (2,'copper','sea','paper',11,1.08,'blue',6),
    'iron':     (3,'coal','coal','iron',21,1.1,'iron',5),
    'dune':     (7,'raven','paper','hide',6,.98,'gold',7),
    'echo':     (0,'chestnut','violet','mulberry',-4,.98,'mist',8),
    'dawn':     (1,'blond','white','ochre',6,1,'blue',7),
    'venom':    (6,'raven','moss','sea',18,1.01,'jade',6)
}


def boots(p,s,plate='iron',band='brass'):
    x=2.09*s
    a=p.legs[s]
    a.box(plate,x,3.88,-1.67,3.7,3.1,1,rx=-6)
    a.box(band,x,2.87,-1.89,3.81,.49,.84,rx=-6)
    a.box(plate,x,5.79,-2.16,2.42,2.42,1.23,rz=45)
    a.box(band,x,5.79,-2.89,1.33,1.33,.51,rz=45)
    a.box(plate,x,1.32,-2.4,4.14,1.34,2.53,rx=-8)


def coat(p,cloth,under,edge,hem):
    b=p.body
    w=p.width
    for s in S:
        x=1.89*s
        z=-(2.97 if s>0 else 3.43)*w
        b.box(under,x,20.03,z,3.42,7.52,.64,rz=-s*37)
        b.box(cloth,x,20.01,z-.42,2.48,7.84,.56,rz=-s*37)
        b.box(edge,x-.97*s,20.63,z-.79,.46,7.77,.37,rz=-s*37)
        # Cloth hangs at the back and over the outside of the knee.
        l=p.legs[s]
        for i in range(2):
            dh=hem*.5
            y=12.46-dh*(i+.5)
            x=s*(3.16+.48*i)
            l.box(cloth,x,y,0,4.14+i*.94,dh+.42,5.43+.51*i,rz=8*s)
            l.box(edge,x+1.74*s,y,-2.74-i*.31,.41,dh+.39,.54,rz=8*s)
        l.box(under,x,12.72-hem,-.06,5.57,.87,6.22,rz=9*s)
        p.skirt.box(cloth,2.74*s,12.75-hem*.52,3.1,5.53,hem+1,1.45,rx=-5,rz=7*s)
        p.skirt.box(edge,2.74*s,12.11-hem,3.46,5.55,.38,1.51,rx=-5,rz=7*s)
    b.box('belt',0,14.21,0,9.24*w,2.87,6.67*w)
    b.box(under,0,15.28,-.02,9.53*w,.87,6.98*w)
    b.box(edge,0,14.04,-3.64*w,3.19,2.4,.91)
    b.box('ink',0,14.06,-4.05*w,2.23,1.39,.45)
    b.box(edge,0,14.01,-4.29*w,1.12,.39,.39)
    purse(p.trim,-3.91,13.85,-3.38,2.74,'hide')


def shoulder(p,s,mat,trim,scale=1):
    a=p.arms[s]
    for i in range(3):
        x=s*(X+i*.44)
        y=22.25-i*1.09
        a.box(mat,x,y,0,(4.52-i*.59)*scale,1.91,(5.31+i*.24)*scale,rz=13*s)
        a.box(trim,x+s*(2.12-i*.21),y-.35,0,.67,.64,(5.55+i*.25)*scale,rz=13*s)
    a.box(trim,s*6.62,21.28,-2.94*scale,1.49,1.49,.58,rz=45)


def baldric(p,wood,trim):
    # The scabbard follows the hip in the travelling and seated poses.
    b=p.body.joint('kit_case',-4,13,2)
    for z,h in [(-6.77,7.17),(1,8.16),(9.5,9.42),(18.44,9.41)]:
        b.box('belt' if z<0 else wood,-4.93,14.54-z*.18,z,1.64,1.98,h,rx=10)
    for z in (-10.1,-3.91,-2.74,4.94,12.84,22.34):
        b.box(trim,-4.93,14.54-z*.18,z,1.92,2.33,.81,rx=10)
    b.box(trim,-4.93,15.11,-3.25,3.05,5.37,.78,rx=10)
    star(b,-4.93,15.13,-3.79,'fire',.62)


def scarf(p,cloth,trim):
    p.scarf(cloth,trim)
    for s in S:
        a=p.cape.joint('fall' if s<0 else 'tie',s*2.26,22.61,3)
        for i in range(4):
            x=s*(2.6+i*1.45)
            y=21.92-i*2.28+1.3*sin(i*1.87+s)
            z=4.51+i*3.04
            a.box(cloth,x,y,z,.91,3.85,5,rx=16,ry=21*s,rz=-s*18)
        a.box(trim,x+.62*s,y-.23,z+1.08,1.06,.42,2.62,ry=21*s,rz=-s*18)
        a.box(trim,x+.68*s,y-.92,z+1.31,1.03,.41,2.63,ry=21*s,rz=-s*18)


def fray(p,cloth,edge,width,drop):
    for i in range(-4,5):
        n=(i*7+16)%5
        x=i*width*.121
        length=drop-abs(i)*.97-n*.66
        for j in range(3):
            r=(j+.5)/3
            p.cape.box(cloth if n!=0 or j!=2 else edge,x*(1+r*.45),22.16-r*length,
                3.97+r*r*6.14,width*.153+j*.31,length*.38,.93,rx=-8-j*12,rz=i*2)
        p.cape.box(edge,x*1.45,22.41-length,9.72,width*.15,.66,.81,rx=-31,rz=i*3)


def old_man(p):
    for s in S:
        p.face.box('locks',s*1.25,25.73,-4.72,2.92,.73,.73,rz=-s*19)
        p.face.box('locks',s*2.63,25.02,-4.78,.84,1.92,.77,rz=s*12)
    p.face.box('locks',0,23.79,-4.74,2.42,2.84,1.34,rx=13)
    p.face.box('locks',.19,22.07,-5.31,1.48,2.12,.96,rx=7,rz=-9)


def feather(h,x,y,z,hue,rz=32):
    for i in range(6):
        u=1.55*i
        x1=x-u*cos(radians(rz))
        y1=y+u*sin(radians(rz))-.15*i*i
        h.box(hue,x1,y1,z+i*.48,2.53,1.07+(i%2)*.55,.79,ry=17,rz=13*i-rz)
        h.box(U,x1,y1-.36,z+i*.48-.41,2.54,.35,.36,ry=17,rz=13*i-rz)


def hat(p,cloth,outer):
    h=p.head
    for i in range(5):
        brim(h,outer if i==0 else cloth,31.43+i*.93,10.34-1.83*i,1.11,rx=4,rz=-5)
    for i in range(23):
        a=2*3.14159*i/23
        u,v=cos(a),sin(a)
        h.box('paper' if i%3==0 else 'moss',u*6.17,33.42-u*.57-v*.54,v*6.17,
              .72,.74,6.38,rx=18,ry=90-i*360/23)
    tassel(h,'rain_left',-8.62,31.72,-1.26,'sage',1.31)
    tassel(h,'rain_right',8.86,30.77,1.4,'straw',.81)


def mantle(p,hue,edge):
    for s in S:
        for j in range(4):
            a=p.arms[s]
            a.box(hue,s*(6.72+j*.68),21.18-j*.78,.92,3.75,2.22,6.35,rz=s*34)
            a.box(edge,s*(7.97+j*.68),20.18-j*.78,.89,.74,.52,6.61,rz=s*34)


def buns(p):
    h=p.head
    p.locks()
    h.box('carmine',0,30.23,0,9.64,1.34,9.76,rz=-4)
    h.box('copper',0,30.78,-4.91,9.79,.34,.34,rz=-4)
    ribbon(h,'knot_tail',4.64,30.37,2.12,1,C,1.72)
    for s in S:
        for i in range(3):
            x=s*(4.06+.93*i)
            h.box('locks',x,32.56+i*.24,.06,3.74,5.09,5.31,rx=i*26,rz=s*(16-i*19))
        h.box('gold',s*4.28,32,.08,.81,5.37,5.53,rz=23*s)
        h.box(M,s*4.12,26.15,-3.57,.57,1.76,.58)
        star(h,s*4.07,25.05,-3.94,'gold',.64)


def star_cap(p,hue):
    h=p.head
    p.locks()
    h.box(hue,0,33.24,.56,9.48,6.37,9.31,rx=11,rz=5)
    h.box(M,0,31.34,-.36,9.91,.93,9.81,rx=11,rz=5)
    h.box(M,0,36.16,.84,9.62,.58,9.43,rx=11,rz=5)
    h.box('gold',-3.38,33.51,-4.13,.41,5.04,.65,rx=11,rz=5)
    star(h,3.35,32.44,-4.71,'fire',.93)
    feather(h,-4.12,33.22,-.35,'blossom',48)
    feather(h,-4.12,32.28,-.31,'mist',23)
    tassel(h,'lantern',-4.8,31.21,.4,'mist',1.64)
    for s in S:
        p.fore[s].box(hue,X*s,14.58,2.83,4.83,5.35,6.92,rz=-s*7)
        p.fore[s].box('mist',X*s,14.76,6.24,5.02,5.7,.77,rz=-s*7)
        for j in range(3):
            p.fore[s].box(M,(X+2.45)*s,14.67+.38*(-1)**j,1.36+j*1.72,.37,.81,.81,rx=45)


def beads(p):
    p.body.box('skin',-1.25,19.78,-2.57,5.87,6.66,.87)
    p.body.box('ochre',1.26,19.46,-3.43,4.33,10.12,1.44,rz=-38)
    p.body.box('paper',-.49,20.77,-4.18,.48,9.42,.54,rz=-38)
    for j in range(-3,4):
        p.body.box('belt',j*1.62,19.71+j*j*.39,-4.77+abs(j)*.36,1.86,1.91,1.87,rz=j*22)
    for s in S:
        p.head.box('gold',s*4.58,26.02,-.68,1.15,1.51,1.23,rz=33)
    p.head.box('white',0,30.2,-4.31,.57,2.87,.37)
    p.head.box('white',0,29.74,-4.37,.97,.97,.38,rz=45)
    shoulder(p,1,'ochre','paper',1.24)


def hood(p,cloth,edge):
    h=p.head
    h.box(cloth,0,31.74,.25,10.51,3.22,10.21,rx=-7)
    h.box(cloth,0,32.94,3.51,9.31,3.5,10.91,rx=11)
    h.box(cloth,0,32.14,9.33,6.36,2.81,4.13,rx=24)
    h.box(cloth,0,30.79,11.25,3.71,2.78,3.51,rx=38)
    h.box(cloth,0,29.56,-4.73,10.09,1.35,2.73,rx=-22)
    for s in S:
        h.box(cloth,s*4.78,27.95,.12,1.79,8.54,10.63,rz=-s*7)
        h.box(edge,s*4.49,27.18,-5.23,.98,8.08,1.11,rz=-s*7)
        h.box(cloth,s*2.81,29.54,-6.14,5.87,1.16,.91,rz=-s*14)


def traveller(name):
    skin,locks,cloth,shirt,brow,width,eye,length=DRESS[name]
    p=robes('traveller_'+name,name,skin,locks,cloth,shirt,'coal',width=width,
            eye=eye,brow=brow,smile=1 if name in ('dawn','gale','verdant') else 0,
            age=name in ('gale','hourglass','stone'),face=list(HOUSES).index(name),
            bald=name=='thunder')
    h=p.head
    for s in S:
        boots(p,s,'iron' if name!='ember' else 'hide',M)
    p.cuffs('belt',M,'belt' if name not in ('gale','dawn','starlit') else None)
    coat(p,cloth,'paper' if name!='hollow' else F,M,length)
    baldric(p,'coal',M)
    p.trim.box(cloth,2.38,16.18,-3.57,3.42,3.43,.81,north='crest')
    if name=='ember':
        buns(p)
        scarf(p,C,'ochre')
        for s in S:p.arms[s].box('paper',X*s,17.69,0,4.32,1.95,5.06,rz=8*s)
    elif name=='gale':
        p.locks()
        old_man(p)
        hat(p,'sage','paper')
        fray(p,C,'mist',12,17)
        mantle(p,'sage','paper')
        braid(p,1,3.73,29.82,4.52,6)
    elif name=='starlit':
        star_cap(p,'indigo')
        braid(p,-1,-3.11,27.61,3.91,7)
        p.cloak('violet','mist',16.52)
        shoulder(p,-1,C,M)
    elif name=='thunder':
        beads(p)
        fray(p,'ochre','paper',10,16)
    elif name=='rime':
        hair(p,'flow',True)
        p.cloak('mist','white',17.74)
        p.scarf('white','silver')
        for s in S:
            shoulder(p,s,'blue','silver')
            feather(h,s*-4,30.72,1.02,'mist',47)
            h.box('silver',3.34*s,30.68,-4.76,2.97,.91,.97,rz=s*42)
        star(h,0,31.14,-4.9,'glass',1.41)
    elif name=='stone':
        p.locks()
        old_man(p)
        for s in S:
            shoulder(p,s,'hide',M,1.27)
            p.fore[s].box('iron',X*s,14.33,.06,4.7,4.22,4.42)
        p.head.box('sage',0,30.62,0,10.17,2.14,9.71)
        star(h,-4.17,30.64,-4.91,'gold',1)
        p.stash()
    elif name=='verdant':
        hair(p,'book')
        for s in S:braid(p,s,4.12*s,28.51,-2.83,6)
        for j in range(7):
            a=(j-3)*.43
            star(h,4.33*sin(a),30.68+sin(j*5)*.49,-4.61*cos(a),'blossom' if j%2 else 'ochre',1.27)
        fray(p,'sage','jade',10,17)
        mantle(p,'jade','gold')
    elif name=='hollow':
        hood(p,'coal',F)
        fray(p,'violet','raven',11.78,20)
        p.face.box('ink',0,25.64,-4.36,8.99,3.02,1.39)
        for i in range(-2,3):p.face.box('mist',i*1.43,25.69,-5.16,.56,2.07,.52,rz=i*12)
        shoulder(p,-1,'coal','mist',1.17)
        tassel(h,'knot',-5.64,25.42,-5.04,'violet',1.07)
    elif name=='hourglass':
        star_cap(p,'mulberry')
        old_man(p)
        for s in S:
            h.box(M,s*1.96,27.43,-5.26,2.94,2.16,.31)
            h.box('glass',s*1.96,27.44,-5.44,2.38,1.81,.22)
        p.cloak('mulberry','ochre',12.16)
        roll=p.pack
        for i in range(3):
            roll.box('paper',3.15,19.56+i*1.73,5.51,7.48,1.64,1.92,rz=-13)
            roll.box('belt',4.87,19.13+i*1.73,5.51,.74,1.8,2.13,rz=-13)
    elif name=='crimson':
        hair(p,'student')
        braid(p,-1,-3.65,31.26,4.25,9)
        scarf(p,'berry','carmine')
        shoulder(p,-1,'coal','brass')
        h.box('berry',-1.91,27.76,-5.21,3.57,2.33,.65,rz=7)
        h.box('belt',0,28.8,-4.94,9.64,.77,.46,rz=21)
    elif name=='tide':
        hair(p,'elder')
        old_man(p)
        h.box(C,0,30.56,-.04,9.82,2.11,9.94)
        star(h,1.3,30.68,-5.11,'wisp',.86)
        p.cloak('blue','sea',16.67)
        shoulder(p,1,'sea',M,1.34)
        p.scarf('paper','brass')
        for j in range(3):
            p.cape.box('silver',-4.63+j,19.26+j*.33,5.16,.88,1,.94,rz=45)
    elif name=='iron':
        p.locks()
        h.box('iron',0,32.24,0,10.14,3.19,10.49)
        for s in S:
            shoulder(p,s,'iron','brass',1.22)
            h.box('iron',s*4.44,27.62,-1.6,1.46,7.59,6.32,rz=-s*11)
            h.box('brass',s*3.42,30.81,-5.1,3.81,1.23,1.47,rz=s*22)
        h.box('brass',0,32.14,-.31,1.73,5.17,11.42)
        scarf(p,'coal','hide')
    elif name=='dune':
        p.locks()
        for j in range(3):
            h.box('paper' if j!=1 else C,0,30.64+j*1.32,0,10.12,2.9,10.12,rz=8*(-1)**j,ry=6*j)
        star(h,-2.85,31.25,-5.69,'cinder',1.39)
        for s in S:
            h.box('paper',4.68*s,26.42,.48,1.88,10.11,8.13,rz=-s*7)
        p.scarf('ochre','gold')
        fray(p,'paper','straw',11.57,15.84)
    elif name=='echo':
        p.locks()
        for s in S:braid(p,s,4.24*s,30.83,2.44,5)
        hat(p,'violet','mulberry')
        p.cloak('mulberry','mist',16.6)
        for i in range(-3,4):
            h.box('silver',i*2.41,30.94-.27*i,-8.51,1.33,1.18,1.02)
            h.box('gold',i*2.42,30.24-.27*i,-8.51,.67,.57,.76)
    elif name=='dawn':
        hair(p,'long')
        for i in range(-3,4):
            h.box('gold',i*1.34,32.27-abs(i)*.47,-4.65,1.12,4.73-abs(i)*.54,.83,rz=-i*13)
        star(h,0,31.24,-5.22,'cinder',1.28)
        p.cloak('white','gold',16.12)
        mantle(p,'ochre','white')
    elif name=='venom':
        hair(p,'flow')
        p.scarf('jade','moss')
        p.face.box('sea',0,25.47,-4.43,8.71,3.18,1.69)
        for s in S:
            p.face.box('paper',s*2,25.32,-5.21,.64,2.09,.64,rz=-s*17)
            p.fore[s].box('moss',X*s,13.88,.11,4.07,1.83,4.24,rz=13*s)
        ribbon(h,'knot_tip',3.23,32.8,.47,1,'moss')
        fray(p,'sea','sage',9.87,16.16)
    return p


def fallen():
    p=Person('fallen_crown',2,'coal','ink','iron','coal',bald=True,width=1.16)
    h=p.head
    p.face.boxes.clear()
    p.mouth.boxes.clear()
    p.lids.boxes.clear()
    h.box('iron',0,28,0,10.22,9.45,9.82)
    h.box('coal',0,28,-4.93,9.58,8.17,1.14)
    h.box('ink',0,28.47,-5.78,9.14,2.34,.74)
    h.box('ink',0,26.71,-5.99,2.48,6.41,.81)
    fire=h.joint('lit_eyes',0,28,-5)
    fire.box('wisp',0,26.74,-6.5,.71,6.45,.64)
    for s in S:
        fire.box('wisp',s*2.12,28.48,-6.16,3.16,.59,.37,rz=9*s)
        h.box('iron',s*2.88,29.91,-5.81,4.81,1.68,1.35,rz=s*11)
        h.box('iron',s*3.16,25.42,-5.43,3.45,4.27,1.43,ry=-s*19,rz=-s*7)
        h.box('silver',s*1.66,25.29,-6.47,.38,4.33,.39,rz=-s*6)
        for j in range(3):
            h.box('coal',s*(2.37+j*.74),25.47+j*.11,-6.31,.39,1.79,.57,rz=s*13)
            h.box('grey',s*(5.09+j*.42),26.41-j*.94,j*2.8-1.88,1.37,6.77+j,2.11,rx=-21,rz=-s*11)
        shoulder(p,s,'iron','silver',1.38)
        for j in range(3):
            p.legs[s].box('iron',s*(3.32+j*.29),11.67-j*1.52,.42,4.87-j*.42,2.13,6.75,rz=16*s)
            p.fore[s].box('iron',s*X,16.3-j*1.24,-.18,4.79-j*.31,1.87,4.88-j*.31,rz=7*s)
        boots(p,s,'iron','silver')
    # The coronet has snapped on the left, breaking the symmetry of the mask.
    h.box('brass',0,31.42,0,11.58,2.11,11.87,rz=-6)
    h.box('gold',0,31.19,0,11.82,.52,12.12,rz=-6)
    for j in range(-3,4):
        x=j*1.8
        y=31.47-x*.11
        h.box('gold',x,y+1.74,-5.71,1.33,(1.07,3.24,2.42,5.71,2.34,1.84,4.55)[j+3],1.03,rz=-5*j-6)
        h.box('brass',x,y,-6.26,1.04,1.04,.76,rz=45)
    star(h,0,32.1,-6.48,'wisp',1.06)
    p.body.box('iron',0,19.59,-.69,10.39,6.74,6.85)
    p.body.box('coal',0,15.56,0,10.63,2.34,7.38)
    p.body.box('brass',0,14.66,0,10.89,.89,7.45)
    for s in S:
        p.body.box('silver',s*2.39,19.37,-4.21,5.31,1.15,.48,rz=s*28)
        p.body.box('iron',s*1.49,9.34,-3.85,2.84,8.74,.82,rz=s*5)
    p.body.box('brass',0,14.57,-4.02,2.56,2.56,.88,rz=45)
    f=p.body.joint('lit_crack',0,20,0)
    for i in range(5):
        f.box('wisp',-2.85+i*.41,21.92-i*1.21,-4.51,.36,1.59,.31,rz=18+(-1)**i*18)
    p.cuffs('iron','silver','coal')
    fray(p,'berry','carmine',13.46,21)
    p.scarf('berry','brass')
    return p


def hunter():
    p=Person('null_warden',0,'coal','coal','raven','coal',width=.98,bald=True,
             brow=22,eye='cinder',face=2,dyes={'skin':'352637 5c4d59 877884 b0a0a6 d4c4b9'})
    hood(p,'raven','iron')
    h=p.head
    h.box('grey',0,26.77,-6.33,1.76,1.67,4.31,rx=-14)
    h.box('mist',0,26.15,-8.61,1.32,1.19,1.72,rx=-14)
    h.box('ink',0,29.24,-4.86,6.53,.75,.41)
    h.box('coal',0,25.66,-4.64,3.36,.63,.41)
    l=h.joint('lit_pupils',0,27,0)
    for s in S:
        l.box('cinder',s*2,27.68,-4.92,.87,.71,.23)
        boots(p,s,'coal','iron')
        shoulder(p,s,'raven','coal',1.18)
        p.body.box('iron',4.08*s,22.56,.49,1.07,4.58,8.08,rz=s*-26)
        p.body.box('coal',4.16*s,22.88,.52,1.33,4.13,7.59,rz=s*-26)
        p.arms[s].box('iron',s*7.62,21.62,.39,6.61,.81,6.53,rz=13*s)
        for i in range(2):
            p.legs[s].box('grey' if i==1 else 'coal',(3.11+i*.63)*s,10.04-i*3.53,.33,4.44,4.68,6.37,rz=s*11)
    p.cuffs('iron','mist','coal')
    fray(p,'coal','grey',12,18)
    for i in range(3):
        y=20.87-2.93*i
        p.body.box('belt',0,y,-.15,9.36,1.36,6.16,rz=i*4)
        p.body.box('silver',-.31,y,-3.45,2.62,2.12,.62,rz=i*4)
        p.body.box('belt',-.11,y,-3.89,1.65,1.13,.42,rz=i*4)
    purse(p.trim,3.47,12.53,-3.13,3.36)
    for j in range(4):
        x=-3.02+j*1.48
        p.fore[-1].box('iron',x-X+1,12.36,-2.21,.74,1.65,1.03,rz=-11)
    p.fore[-1].joint('lit_void',-X,14,-.1).box('gem',-X,14.79,-2.5,1.47,1.47,.34,rz=45)
    return p


def wrists(p):
    """Separate the existing knuckles, glove and thumb at the grip.
    Their UVs are allocated already. Cuffs, plate and hanging sleeves
    must stay on the forearm when the sword rolls over the wrist.
    """
    for side,suffix in ((-1,'left'),(1,'right')):
        fore=p.fore[side]
        hand=fore.joint('hand_'+suffix,*p.grip[side].point)
        for cube in list(fore.boxes):
            if cube['origin'][1]+cube['size'][1]*.5 < 13:
                fore.boxes.remove(cube)
                hand.boxes.append(cube)
        assert len(hand.boxes)>=2, (p.rig.name,suffix)


def write(g):
    import travel_arms
    travel_arms.write(g)
    for p in [*(traveller(k) for k in HOUSES),fallen(),hunter()]:
        p.bend_knees()
        wrists(p)
        r=p.rig
        # An idle for static viewers. The game solves the whole body
        # including both hands directly from the actor's current action.
        c=r.clip('idle',3,True)
        c.rot('body',{0:(-5,7,1),.5:(-3,9,0),1:(-5,7,1)})
        c.rot('head',{0:(4,8,0),.5:(1,-6,2),1:(4,8,0)})
        c.rot('arm_right',{0:(26,4,14),.5:(28,4,19),1:(26,4,14)})
        c.rot('arm_left',{0:(-15,3,-7),.5:(-12,5,-12),1:(-15,3,-7)})
        r.write(g)
