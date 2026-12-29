"""The Order's fitted harnesses, cut from the outside of the existing rig.

Arms are separate root children positioned by oath_drill.reach. The
hand, held metal, shield and their collision geometry live in oath_forge.
The legs use each boot's actual stagger in the formation, not a mirrored
front silhouette. All four have closed backs and soles.
"""
from math import radians, sin, cos
from rig_art import ZERO, SIDES, tone
from carving import ring as R, bands, cut, strip, bevel


def point(a,b,t):
    return tuple(x+(y-x)*t for x,y in zip(a,b))


def shifted(a,x=0,y=0,z=0):return a[0]+x,a[1]+y,a[2]+z


def tempered(mat,x,y,w,h):
    # Narrow polished ridges and cool half-tones on rolled steel.
    # Recessed fabric stays matte, even along the very small folds.
    cloth=mat in ('garnet','wine','silk','ruby','pine','green','blue','navy','ocean','ultramarine')
    bevelled=mat in ('gold','brass','quill','ermine','pearl','silver','snow','glint')
    column=x*10//w
    level=(2,2,3,3,3,2,2,2,1,1)[column]
    if w<4:level=2+(x==0)
    if bevelled and not cloth:level+=1
    if y==h-1 and h>3:level-=1
    if x==0 and y==0:level+=1
    if not cloth and w>4 and h>5:
        if (x+y//3)%8==2:level+=1
        if (x//2*7+y*3+13)%31==1:level-=1
    return mat,max(0,min(4,level))


def dress(r,k):
    # Keep the emissive rails distinct from the painted reflections.
    palette={
        'iron':'18111f 2a2030 463946 645664 8c7980',
        'mail':'120e1c 231929 332738 4e4054 6f5a63',
        'steel':'301f32 564451 887581 bfabac e7d7d7',
        'silver':'5c3e55 806676 a999a6 d8c6cb fff8f4',
        'pearl':'735764 a58d93 c6adb5 ebe0dc fffcf4',
        'glint':'6b596d 9a889b c6bac6 eddde1 fffdf7',
        'quill':'68566c 967e88 c8b4b2 f6e2d5 fff5dd',
        'garnet':'3c051d 63071e 820a21 ad1533 d42a4a',
        'wine':'210b16 3c0a17 54091c 730b21 a21027',
        'silk':'52031a 75081e 990d2a c61c3d e93652',
        'ruby':'360717 57091d 730a26 920924 c02341',
        'navy':'0d0c24 181636 262353 393979 5d55a2',
        'ocean':'060f2d 0e1b4f 172b75 234092 4664cb',
        'ultramarine':'101441 132280 26379c 324bd1 476afe',
        'blue':'11132b 1c1838 2b294d 423e6b 636086',
        'lunar':'332639 6c5a73 a298af c8bfd6 fbeff1',
        'gold':'783219 a85323 d38634 f3b756 ffdd8d',
        'brass':'612811 823917 af5d29 dc8f35 ffc663',
        'green':'0a1924 0e2a27 1b463c 266551 3e8765',
        'pine':'08121c 112322 18342d 24463e 37634f',
        'ermine':'77575a ab867b d1b1a2 f7ddcc fff7e9',
        'snow':'645052 91736d b79588 dcc0a9 fbead7',
    }
    if k=='marshal':
        palette['gold']='8d4217 c56c17 e99923 fbc55d ffecaf'
        palette['silver']='6e534b 9f7965 c79b83 ebceae fff8dd'
    for name,v in palette.items():
        if name not in r.skin.order:r.skin.order[name]=len(r.skin.order)
        r.skin.color[name]=tone(v)
        r.skin.brushes[name]=tempered
    # Embroider the fleur on the cloth, leaving free drape below it.
    for fabric in ('garnet','ruby','wine','green'):
        def fleur(x,y,f=fabric):
            glyph=(
                '         2         ',
                '        242        ',
                '       24432       ',
                '       24432       ',
                '        432        ',
                '  2332  432  2332  ',
                ' 243432 432 244332 ',
                ' 332 432432243 222 ',
                '  2  24343243   1  ',
                '      244332       ',
                '     23344332      ',
                '       2432        ',
                '      244332       ',
                '      22 322       ',
                '         2         ',
            )
            c=glyph[y][x]
            if c!=' ':return 'gold',int(c)
            return f,2 if x not in (6,7,8) else 3
        r.texture('lily_'+fabric,19,15,fleur)


def star(a,x,y,z,r,n=8,ray='gold',core='brass',fire=None):
    bevel(a,core,x,y,z,r*1.18,r*1.17,.86,rz=45)
    for j in range(n):
        angle=j*6.283185307179586/n
        s,c=sin(angle),cos(angle)
        size=r*(.79 if j%2 else 1)
        strip(a,ray,(x+.37*r*s,y+.37*r*c,z-.257),(x+size*s,y+size*c,z-.497),
              .246*r,.38,end=(.052*r,.27))
    bevel(a,ray,x,y,z-.528,r*.779,r*.798,.628,corner=.286)
    if fire:bevel(a,fire,x,y,z-.778,r*.536,r*.542,.262,corner=.286)


def foot(boot,s,k,width,metal,trim):
    x,_,z=boot.point
    # Fan the toe forward from the ankle. Six unequal lames curve down
    # to a narrow toe plate rather than forming one rectangular shoe.
    bulk=k=='bastion'
    d=1.31 if bulk else 1
    w=width
    q=z-1.339*d
    bands(boot,['mail',metal,metal],
          R(0,w*.974,6.533*d,w*.193,x,q),
          R(.547,w,6.608*d,w*.176,x,q),
          R(1.461*d,w*.931,5.492*d,w*.194,x,q+.521*d,.04*s,.126),
          R(2.619*d,w*.741,3.361*d,w*.194,x,z+.122*d,.043*s,.049))
    bevel(boot,trim,x,.461,q,w*1.009,.372,6.72*d,corner=.18)
    for j in range(3):
        f=j*.5
        h=(1.084 if bulk else .773)+f*1.347*d
        mid=z-(4.12-f*2.482)*d
        a=w*(.786+.128*f)
        bevel(boot,metal,x,h,mid,a,.869*d,1.717*d,rx=-27)
        bevel(boot,trim,x,h+.239*d,mid-.143*d,a*1.048,.374*d,.487*d,rx=-25)
    strip(boot,trim,(x,.497,z-4.929*d),(x,2.602*d,z-1.125*d),
          w*.173,.631,end=(w*.094,.399))


def knee_cap(g,knee,s,w,colours,style):
    plate,edge=colours
    x,y,z=knee
    z-=w*.449
    if style=='bastion':
        bevel(g,'iron',x,y,z+.912,w*1.071,w*.566,3.291)
        bevel(g,'gold',x,y+.155,z+.51,w*1.14,w*.214,4.221)
        for j in range(-2,3):
            bevel(g,'gold',x+w*j*.211,y+(j%2)*.491,z-1.212,w*.123,w*.321,.921)
        return
    for u in (-1,1):
        q=(x,y+w*.711*u,z-.467)
        strip(g,plate,q,(x,y,z-.946),.481,.819,end=(w*.842,2.003))
        for v in (-1,1):
            strip(g,edge,(x+w*.497*v,y+.094*u,z+.238),q,w*.127,.549,end=(w*.077,.526))
        strip(g,edge,(x,y+.787*w*u,z-.622),(x,y+.373*w*u,z-1.726),
              w*.117,.379,end=(w*.563,.495))
    bevel(g,plate,x,y,z-1.364,w*.589,w*.589,1.33,rz=45)
    strip(g,edge,(x,y-.429*w,z-1.852),(x,y+.427*w,z-1.847),.27,.322)


def greaves(r,k):
    dress(r,k)
    # Joint centres must match the fitted strikes, paired passes and
    # walking solves, including the forward knee of the crouched falcon.
    old_width,hip,feet,depth,w,shoe,metal,edge={
        'champion':(4.06,18.23,4.87,5.41,3.044,3.427,'steel','glint'),
        'bastion':(8.1,16.6,8.7,4.05,7.006,8.316,'iron','gold'),
        'falcon':(4.65,13.5,10.47,4.33,3.411,3.321,'blue','lunar'),
        'marshal':(4.96,18.62,7.03,2.54,3.851,4.042,'silver','gold')
    }[k]
    for s,n in SIDES:
        x=s*feet
        z=-s*depth
        thigh=r.root.joint(n+'_thigh',s*old_width*.68,hip,0)
        shin=thigh.joint(n+'_greave',x,8.5 if k=='bastion' else 9.68,z-2.15)
        boot=shin.joint(n+'_boot',x*1.25 if k=='falcon' else x,2.18,z)
        h=thigh.point
        knee=shin.point
        end=boot.point
        strip(thigh,'mail',h,knee,w*1.06,w*1.213,end=(w*.828,w*.853),lap=.673)
        strip(thigh,metal,point(h,knee,.126),point(h,knee,.837),
              w*1.166,w*1.394,end=(w*.986,w*1.189))
        if k=='falcon':
            from oath_armour_falcon import talons
            talons(thigh,shin,boot,s,w)
            continue
        strip(thigh,edge,shifted(point(h,knee,.513),s*w*.34,0,-w*.516),
              shifted(point(h,knee,.919),s*w*.223,0,-w*.438),w*.167,.551,end=(w*.081,.324))
        def r0(t,size,d):
            a,b,c=point(end,knee,t)
            return R(b,w*size,w*d,w*.187,a,c)
        bands(shin,['mail',metal,metal,'mail'],r0(.003 if k=='bastion' else -.121,.594,.689),r0(.167,.624,.767),
              r0(.684,.779,1.051),r0(.927,1.072,1.106),r0(1.158,.831,.862))
        strip(shin,edge,shifted(point(end,knee,.083),z=-.351*w),
              shifted(point(end,knee,.831),z=-w*.528),w*.116,.482,end=(w*.196,.657))
        for v in (-1,1):
            strip(shin,edge,shifted(end,y=1.679,z=-w*.41),
                  shifted(end,v*w*.437,.686,-w*.237),.436,.613,end=(.443,.87))
        if k=='bastion':
            for j in (0,1):
                y=end[1]+3.661+j*2.424
                bevel(shin,'iron',x,y,z-1.36-j*.849,7.636+j*.436,3.357,8.358)
                bevel(shin,'gold',x,y-1.461,z-1.36-j*.849,7.922+j*.456,.777,8.582)
            strip(thigh,'steel',shifted(point(h,knee,.594),z=-w*.574),
                  shifted(knee,z=-w*.556),.574,.748)
            bevel(thigh,'iron',x,11.984,z-1.391,w*1.113,2.363,8.423)
            bevel(thigh,'steel',x,11.237,z-1.391,w*1.141,.617,8.632)
        knee_cap(shin,knee,s,w,(metal,edge),k)
        foot(boot,s,k,shoe,metal,edge)


def vambraces(r,k):
    # The original grip solve uses two equal arm segments. Protect the
    # wrist without adding invisible length to the gauntlet.
    metal,trim,w,length={
        'champion':('steel','glint',2.552,8.32),
        'marshal':('silver','gold',3.397,8.34),
        'bastion':('iron','gold',6.377,9.83),
        'falcon':('blue','lunar',3.02,9.4)
    }[k]
    for s,n in SIDES:
        arm=r.root.joint(n+'_arm',*ZERO)
        fore=r.root.joint(n+'_cuff',*ZERO)
        def ring(y,a,d=1):
            return R(y,w*a,w*a*d,w*a*.197)
        bands(arm,['mail',metal],ring(-length*.981,.789,1.13),ring(-length*.661,.897,1.15),
              ring(.664,1.233,1.18))
        bevel(arm,'mail',0,-length*.928,0,w*.953,.854*w,w*.929)
        for j in range(2):
            y=-length*(.578-.274*j)
            cut(arm,metal,ring(y,1.194+.14*j,1.113),ring(y+length*.281,1.027+.183*j,1.079))
            bevel(arm,trim,0,y,0,w*(1.22+.148*j),.39,w*(1.36+.148*j))
        # Alternating bright and shaded longitudinal flutes follow the
        # forearm taper. The cuff lip surrounds the wrist.
        bands(fore,['mail',metal,metal],ring(-length*.946,.753),ring(-length*.758,.784),
              ring(-length*.271,.968),ring(.415,1.167))
        cut(fore,trim,ring(-length*.821,.996),ring(-length*.748,.937))
        cut(fore,trim,ring(-length*.289,1.119),ring(-length*.236,1.132))
        strip(fore,'silver' if trim=='glint' else trim,(s*.151*w,-length*.772,-.378*w),
              (s*.254*w,-length*.191,-.436*w),.418,.571,end=(.63,.692))
        if k=='bastion':
            bevel(fore,metal,0,-1.416,0,w*1.201,3.36,w*1.21)
            bevel(fore,trim,0,-.169,0,w*1.238,.799,w*1.259)
            for side,_ in SIDES:
                strip(fore,trim,(side*w*.348,-length*.787,-w*.322),
                      (side*w*.421,-.369,-w*.377),.708,.834)
        else:
            bevel(fore,metal,0,-.332,0,w*1.147,w*1.181,w*1.172,rz=s*7)
            strip(fore,metal,(0,-1.591,-w*.452),(s*.307*w,2.649,-w*.699),
                  w*1.31,w*.53,end=(.317,.576))
            for u in (-1,1):
                strip(fore,trim,(u*w*.671,-1.293,-w*.524),(s*.307*w,2.677,-w*.714),
                      .392,.497,end=(.194,.333))
            bevel(fore,trim,0,-1.477,0,w*1.319,.487,w*1.321)
