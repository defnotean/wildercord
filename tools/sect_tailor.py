"""House clothes and what a pupil brings out between lessons.

The stitch charts below are drawn on the atlas. Plates, photographs and
captured pixels never enter the generator. Keep the same UV layout when
changing houses. The structure of the silhouette belongs to the wearer.
"""
from folk_art import S, HAND as X, star
from sect_art import C, F, M, U, Y, ribbon, tassel
from folk_motion import hold


# Plumage, folded wing, the descending tail, and its return in the hem.
PHOENIX = (
    '           3       ',
    '          23  3    ',
    '   3    223  23    ',
    '  23   243  232  2 ',
    ' 243  244  243  23 ',
    '  342244  242  23  ',
    '3  2444  243 233  3',
    '23   44 243223  23 ',
    ' 243  344444  233  ',
    '  2443244344433    ',
    '     3444 2244 32  ',
    '    244344  343 32 ',
    '  3433  433  42  2 ',
    ' 324  343    3     ',
    '  2  344  2  3     ',
    '    343  22  2     ',
    '   243  22         ',
    '  243  3   3   32  ',
    '  44  32  23  2 3  ',
    '   433   23  22    ',
    '2   244332  32     ',
    ' 32   223343       ',
    '  2343   23    32  ',
    '     233    222    ',
)


def stitching(p):
    def plume(x,y):
        if (y,x) in ((4,13),(4,14),(8,14),(9,15),(18,17),(22,15)):
            return 'white',3
        ink=PHOENIX[y][x]
        if ink!=' ':return M,int(ink)
        if x and y and PHOENIX[y-1][x-1]!=' ':return F,1
    def leaf(x,y):
        if x in (1,12):return M,2
        if x in (0,13):return 'belt',1
        if y in (0,18):return M,4
        dx=abs(x-6.5)
        if abs(dx-abs(9-y)*.58)<.66:return M,4 if x<7 else 2
        if 3<y<15 and (x+2*y)%7==0:return F,3
    def gold(x,y):
        if (x+y*2)%8==0:return M,4
        if y==4 or y==0:return M,2
        if (x+2*y)%8==7:return M,1
    p.rig.texture('phoenix',19,24,plume)
    p.rig.texture('band',22,5,gold)
    p.rig.texture('stole',14,19,leaf)


def collar(p,i):
    # Round the neck with two distinct lapels, lay a knot in front,
    # and let the loose third fold trail the body as it changes direction.
    a=p.trim
    if i not in (2,4,9,16,19,20):
        tone=U if i in (0,6,7,8,11,18) else C
        nextcolor='belt' if i in (0,5,8,11,12) else M if i in (1,3,10,13,14,15,17) else C
        a.box(tone,1.45,20.16,-4.01,2.14,7.84,.42,rz=-29)
        a.box(nextcolor,2.41,20.65,-4.29,.35,7.93,.25,rz=-29)
        a.box(tone,-1.26,19.88,-4.48,2.14,8.33,.58,rz=32)
        a.box(nextcolor,-.47,19.14,-4.83,.43,8.48,.24,rz=32)
    if i not in (2,4,8,19,20):
        a.box('belt',0,13.97,-3.86,9.04*p.width,2.15,.97)
        a.box(C,0,14.32,-4.41,9.19*p.width,.72,.39,rz=4)
        a.box(C,.26,13.42,-4.62,8.71*p.width,.68,.41,rz=-5)
        a.box(M,1.39,13.75,-4.98,1.53,1.43,.81,rz=43)
        a.box('belt',1.39,13.75,-5.47,.71,.72,.36,rz=43)
        if i in (3,7,11,13,17,18):
            a.box(M,1.44,12.02,-5.04,.36,2.58,.55)
            a.box(M,1.43,10.57,-5.04,1.42,1.39,.64,rz=45)
            a.box(F,1.47,9.24,-5.05,.63,1.52,.49)
    if i in (0,1,3,4,7,9,10,11,12,13,14,15,16,17,18):
        hue=(U if i in (0,4,7,18) else 'belt' if i==14 else C)
        length={0:4.2,1:6.4,3:6.86,4:4.6,7:10,9:3.7,10:4.1,11:9,12:6.3,13:10.6,14:7,15:8.8,16:7,17:11.6,18:9.3}[i]
        x=-2.47 if i in (3,7,11,13,17) else -1.17
        width=5.42 if length>7 else 4.18
        a=p.skirt
        a.box(hue,x,12.97-length*.5,-4.98,width,length,.49,rz=-8,north='phoenix')
        a.box('paper' if hue==U else M,x-.38,13.02-length,-5.03,width+.19,.44,.49,rz=-8)
    if i in (0,3,4,5,9,10,12,14,16,19,20):
        # The folds sit on the thigh, the bindings on the lower leg.
        for s in S:
            pants='belt' if i==14 else 'iron' if i==19 else 'ink'
            if i==4:pants=F
            if i==10:pants=U
            if i==20:pants='hide'
            leg=p.legs[s]
            leg.box(pants,s*2.39,8.07,-.44,4.31,5.04,5.22,rz=7*s)
            leg.box(pants,s*2.61,6.67,-.59,4.64,1.72,5.42,rz=4*s)
            if i in (0,3,5,9,10):
                calf=p.rig.joints['shin_'+('right' if s>0 else 'left')]
                for j in range(2):
                    calf.box('paper',2.09*s,3.66+j*1.31,-2.17,3.87,.72,.48,rz=s*13)
    if i in (0,4,5,10,12,16):
        a=p.trim
        a.box(U if i in (0,4) else C,-2.79,20.53,-4.41,3.05,3.69,.76,rz=9,north='phoenix')


def face(p,i):
    # Tiny corners, lashes and a second glint. Leave the centre free
    # for the mouth and the pupil clear of the moving upper lid.
    f=p.face
    if i not in (4,6,15,16,19):
        for s in S:
            x=s*(1.84+(i*3%5)*.082) if i<16 else 1.84*s
            if i in (1,2,3,5,7,8,11,13,14,17):
                f.box('pupil',x+1.02*s,28.29,-4.73,.74,.25,.21,rz=13*s)
                f.box('pupil',x+1.21*s,28.47,-4.62,.27,.26,.24)
            if i in (2,5,7,8,11,14):
                for j in range(2):f.box('blush',s*(2.76+j*.48),26.46,-4.36,.29,.51,.16,rz=-23)
    if i in (0,3,5,19):
        p.mouth.box('paper',-.2,25.58,-4.53,1.68,.31,.21,rz=-7)
        p.mouth.box('belt',.82,25.41,-4.49,.74,.21,.22,rz=20)
    if i==0:
        f.box('white',3.08,26.28,-4.48,1.13,.59,.29,rz=21)
        f.box('paper',3.03,26.26,-4.64,.44,.55,.13,rz=21)
    if i in (6,19):
        for s in S:
            if i==19:f.box('skin',s*2,27.69,-4.93,2.81,1.97,.39)
            f.box('belt',s*2,27.58,-5.11,1.74,.33,.28,rz=6*s)
            f.box('pupil',s*2.91,27.54,-5.12,.61,.35,.3,rz=-19*s)
    if i in (12,13,17):
        f.box('lip',0,25.49,-4.47,1.29,.34,.23)
        f.box('blush',-.25,25.24,-4.49,.81,.14,.16)

def head(p,i):
    h=p.hair
    k='locks'
    if i in (0,2,9,10,14,19):
        # Jagged stepped contour, with a few locks on a different plane.
        sign=-1 if i in (2,10,14) else 1
        for j,(x,y,z,size) in enumerate([(-4,30.6,-3.2,3),(-3.4,32,-2,4.3),(-2,33,-1,3.5),
                                        (.7,33.5,-2,4),(2,32.6,-3.6,4.7),(4,32,-2.4,3.2),
                                        (4.5,30.5,-3,2.8)]):
            h.box(k,sign*x,y-(1 if i==19 else 0),z,1.5,size,2.21,rz=sign*(35+j*6))
            if i==2:h.box(k,sign*x,y-.78,z-.67,1.21,2.43,1.38,rz=-sign*(31+j*7))
        for j in (-1,1):
            h.box(k,j*3.94,28.81,-3.95,1.24,3.71,1.68,rz=-j*12)
    if i==0:
        h.box(C,.13,29.84,-4.63,9.46,1.16,.37,rz=1)
        h.box(k,3.38,30.31,-5.01,1.24,4.42,.8,rz=-26)
        h.box(k,1.94,31.28,-5.24,1.37,2.78,.87,rz=-43)
        for n,y in zip(('knot_tail','knot_tip'),(28.3,27.1)):
            strand=p.rig.joints[n]
            strand.box(C,12.27,y,5.8,4.36,1.15,.76,rz=-49)
            strand.box(C,14.48,y-2.26,6.43,2.68,.93,.74,rz=-19)
    if i==1:
        for s in S:
            for j in range(3):
                h.box(k,s*(4.51+j*.49),34.74-j*.56,.34,1.96,2.03,3.42,rz=s*(25*j+10))
            h.box(C,s*6.21,33.85,-.57,5.48,.46,.53,rz=s*14)
            h.box(C,s*6.28,33.79,-.49,6.21,.53,.51,rz=-s*22)
            h.box(k,s*4.13,27.81,-4.03,1.16,5.96,1.36,rz=s*4)
    if i in (3,5,13,17):
        sign=1
        a=p.head.joint('horsetail',sign*1.4,32,3.12)
        # Loop the tail out around the shoulder. Keep it off the face.
        if i==3:
            for dx,dy in ((1,0),(3,-.8),(4,-2),(5.2,-4),(6,-5),(5,-6.7),(4.7,-8.3)):
                a.box(k,sign*dx*1.62,35+dy,2.21,4.34,4.67,5.61,rz=dx*17)
            a.path(C,[(2,33,5.61),(9.2,28,4.89),(11.86,24,4.11),(13.41,20.21,4.09)],1.49,.73)
        else:
            colors=k
            for u in range(3):
                y0=34-u*2
                for v,(x,y,z,angle) in enumerate([(4,0,4.3,52),(6,-2.1,4.8,33),(7.75,-5,5.27,14),
                                                    (8.73,-8,5.42,19),(10,-11,5.53,32),(12,-12.86,6.13,52)]):
                    if i==5:x*=1.15;y*=.73
                    if i==17:y*=1.61;x*=1.24
                    a.box(colors,sign*(x-u*.46),y0+y,z+u*.72,2.62-v*.17,4.8 if i==17 else 3.88,
                          2.42-u*.28,rz=angle*sign)
            if i!=17:
                a.path(C,[(sign*3.21,34,2.2),(sign*6.1,33.93,3.44),
                          (sign*9.4,28.76,4.07),(sign*12.06,27.52,4.93)],.91,.64)
        p.motion.append(('horsetail',(8,9,6*sign),.14))
    if i in (12,13,17):
        for s in S:
            h.box(k,s*3.88,26.13,-4.44,1.13,8.06,1.68,rz=s*4)
            h.box(k,s*4.31,21.01,-4.38,.74,3.23,.94,rz=s*15)
            for n in range(4):
                h.box(M,s*(3.04+n*.65),33.44+n*.37,1.93,.78,2.31+n*.35,.79,rz=-s*(25+n*12))
            h.box(M,s*4.72,25.23,-2.91,.57,2.91,.61)
            h.box('fire',s*4.69,23.69,-2.89,1,1.12,.82,rz=46)
    if i==6:
        for s in S:
            for j in range(3):
                p.cape.box(U,s*(6.65+j*1.12),14.13-j*1.61,3.38,4.21,15.6-1.22*j,4.31,rz=s*(8+j*2))
            for j in range(4):
                p.body.box(U,s*(3.58+1.71*j),22.57-.29*j,-3.85+.16*j,2,2.61,2.96,rz=s*(14*j-23))
                h.box(U,s*5.18,30.65-j*2.11,-3.19,1.52,2.62,2.23,rz=s*(4*j-14))
        h.box(k,1.12,29.57,-4.74,1.45,4.13,1.83,rz=-35)
    if i==7:
        for j in range(3):
            strand=p.rig.joints['cascade']
            for n in range(5):
                strand.box(k,4.16+j*1.12+n*1.49,27.74-n*4.23+j*.69,2.53+j*.43,1.75-j*.29,5.73,1.38,
                           rz=14+n*3)
        for j in range(4):
            h.box(C,4+j*.4,31.31+(j%2)*1.17,-4.57,1.54,1.53,1.21,rz=j*23)
            h.box(M,5.06+j*.27,29.47-j,-4.01,.38,1.34,.33)
        h.box(C,6.23,26.14,-3.77,.77,1.96,.53)
    if i==8:
        for s in S:
            strand=p.rig.joints['braid_'+('east' if s>0 else 'west')]
            for j in range(4):
                strand.box(k,s*(11.1+j*.48),12.31-j*1.51,1.64,1.78-j*.32,2.19,1.42,rz=-s*18)
            strand.box(C,s*11.18,13.62,1.49,2.4,1.36,2.27,rz=-s*15)
        h.box(k,-1.16,30.28,-4.57,2.11,4.78,2.17,rz=-34)
    if i==9:
        for j in range(4):
            h.box('cloud',2.47-j*.61,32-j*.76,-4.99,1.39,1.63,1.28,rz=-26)
        h.box('cloud',.76,29.21,-5.06,1.33,2.55,1.06)
    if i==11:
        for s in S:
            for j in range(4):
                h.box(k,s*(4.43+.68*(j%2)),29.36-j*1.38,-1.08+j*.18,
                      2.03+j*.23,3.39,5.41,rz=s*(15+j*11))
        star(h,4.06,30.49,-4.84,M,1.19)
    if i==18:
        h.box(M,-5.7,34.37,-.79,2.41,1.03,1.91,rz=-15)
        h.box(C,0,35.21,-4.74,9.62,1.43,1.21,rz=3,north='band')


def garments(p,i):
    for s in S:
        x=X*s
        a=p.arms[s]
        f=p.fore[s]
        if i in (0,2,5,8,9):
            a.box(C if i in (0,5) else U,x,18.17,0,4.62,1.79,4.93,rz=-s*4)
        if i in (0,3,4,5,9,10):
            f.box('belt',x,14.54,.12,3.97,3.13,4.33)
            for j in range(2):
                f.box(C if i in (0,5) else M,x,13.91+j*1.36,-2.11,3.75,.42,.44,rz=s*8)
        if i in (1,6,7,8,11,13,17,18):
            cloth=C if i in (13,17) else U
            dim=U if i in (13,17) else 'paper'
            distance={1:5,6:6,7:9,8:2.4,11:6.81,13:8,17:12,18:8}[i]
            for j in range(3):
                z=3.3+j*distance/3
                f.box(cloth,x,14.31-.82*j,z,4.69+j*.22,4.52,distance*.44+1.31,rx=12)
                f.box(dim,x+s*2.41,14.14-.82*j,z,.69,4.24,distance*.4+1.44,rx=12)
            f.box(M if i in (1,11,13,17,18) else C,x,11.62,3.36+distance*.71,5.49,1.16,3.22,
                  rx=22,north='band')
        if i in (12,13,16,17):
            tone='ink' if i in (16,17) else C
            a.box(tone,x+s*.18,21.31,-2.91,5.19,3.38,1.16,rz=-s*13,north='phoenix')
            a.box(M,x+s*.53,19.82,-3.37,5.58,.51,.65,rz=-s*13)
            if i in (13,17):
                for j in range(3):
                    a.box(M,x+s*(.1+.86*j),22.2+j*.19,-3.34,4.76-.77*j,.79,.88,rz=s*(15+j*13))
        if i in (1,3,7,11,12,13,15,17,18):
            width={1:5.31,3:5.36,7:8.4,11:6.71,12:6.05,13:9.74,15:6.72,17:10.3,18:7.23}[i]
            hue=U if i in (1,7,18) else C
            if i==15:hue='ink'
            hem={1:6.86,3:6.89,7:11.96,11:10.01,12:6.32,13:11.94,15:8.74,17:12.13,18:10.81}[i]
            for j in range(3):
                u=j/2
                at=3.95+u*(width-3.95)
                yy=12.77-(.18+.32*j)*hem
                p.skirt.box(hue,s*at,yy,-.44,3.19+u*1.32,hem*.4,6.97+u*1.82,
                            rz=s*14,north='stole' if j==2 else hue)
                p.skirt.box('paper' if hue==U else M,s*(at+1.39+u*.68),yy,-3.89-u*.88,
                            .46,hem*.4,.46,rz=s*13)
        if i in (0,3,4,5,9,10,12):
            # The loose panels move with each knee even when feet cross.
            hue=F if i==4 else U if i==10 else 'ink'
            leg=p.legs[s]
            breadth={0:5.78,3:4.92,4:6.33,5:5.79,9:4.89,10:6.21,12:5.03}[i]
            leg.box(hue,s*(breadth/2+.08),8.07,-.34,breadth,5.31,6.31,rz=s*7)
            leg.box(hue,s*(breadth/2+.24),6.38,-.63,breadth,1.98,6.16,rz=s*5)
            for j in range(3):
                leg.box(hue,s*(1.16+j*(breadth-1.6)*.5),8.42,-3.63,1.45,4.71,.68,rz=s*(3+4*j))
            leg.box('belt' if i!=10 else 'paper',s*2.57,5.62,-.41,4.9,.87,5.39,rz=-s*4)
            if i in (0,4,5,10):
                leg.box('ink' if i!=10 else 'hide',s*2.61,5.43,-3.27,4.68,.46,.45,rz=-s*4)
        if i in (7,13,17,18):
            # The leading folds lie over the toes, high at the back heel.
            hue=U if i in (7,18) else C
            for j in range(4):
                x=1.29+j*1.67
                p.skirt.box(hue,s*x,3.45,-3.26+j*.11,2.13,4.91,3.15,
                            rz=s*(5+j*3))
                p.skirt.box(M if i!=7 else C,s*x,1.41,-4.89+j*.11,2.04,.47,.36,rz=s*4)
            if i==17:
                p.cape.box('ink',s*8.61,12.74,4.35,6.83,21.53,2.27,rz=s*17)
                p.cape.box('ink',s*11.06,7.71,3.64,6.28,12.39,1.97,rz=s*21,north='phoenix')
                p.cape.box(M,s*13.78,7.04,2.49,.68,12.81,.48,rz=s*22)
        if i==4:
            for j in range(3):
                a.box('belt',x-1.73*s+j*1.32,21.6+1.22*(2-j),-3.61,1.91,1.89,1.68,rz=18*j)
            if s>0:
                a.box('skin',x,19.43,-.06,4.44,4.63,4.81)
                a.box('skin',x+.52,20.7,-.18,3.84,3.79,4.84,rz=-6)
            else:a.box(U,x,19.48,0,4.98,4.41,5.35,rz=-21)
        if i==10:
            # Woven conical hat carried by the straps, away from the rod.
            p.pack.box('straw',5.73*s,23.78,4.36,5.11,10.44,1.23,rz=-s*31)
            p.pack.box('belt',3.78*s,22.13,3.51,.56,7.96,.6,rz=-s*8)
        if i==19:
            p.arms[s].box('coal',x,19.02,0,4.55,4.37,4.87)
            p.arms[s].box('paper',x,17.9,0,4.77,1.56,4.95)
    if i==9:
        p.trim.box(C,-4.45,15.83,-4.81,6.65,9.13,1.09,rz=-18,north='phoenix')
        for j in range(4):
            n=8+j*1.29
            p.trim.box(C,-4.46-1.69*j,13.04-n*.5,-3.63+j*.4,1.87,n,1.16,rz=-13)
            p.trim.box(C,-5.39-1.69*j,12-n,-3.46+j*.43,1.45,2.02,1.06,rz=-9+j*2)
    if i==8:
        p.skirt.box('paper',-.12,9.16,-5.31,8.74,7.38,.57,north='phoenix')
    if i==17:
        p.skirt.box(C,3.5,6.53,-4.64,5.47,11.21,.76,rz=15,north='phoenix')
    if i==20:
        p.trim.box('sage',-.33,16.18,-4.27,8.21,9.26,.49,north='stole')
        for j in range(4):
            p.trim.box('jade',-3+j*.71,16.41+j%2,-4.81,1.21,3.63,.86,rz=j*21-42)
        p.trim.box('belt',-2.04,14.37,-4.77,3.62,2.71,1.12)


def fit(p,i):
    stitching(p)
    head(p,i)
    face(p,i)
    collar(p,i)
    garments(p,i)


def belongings(p,i):
    from sect_tools import kit,roll
    if i in (0,3,5,9):
        # A plain wooden practice blade, with its own wrap and worn bevel.
        # Only used between exercises. Practice always uses ranked steel.
        a=kit(p,'waster')
        n={0:11.97,3:12.36,5:16.41,9:11.5}[i]
        a.box('belt',X,Y-.1,-.26,1.32,6.75,1.34)
        a.box(M,X,Y-3.18,-.26,1.49,.73,1.62)
        a.box('wood',X,Y+2.31,-.29,3.74,.98,1.8)
        a.box('brass',X,Y+2.78,-.27,3.99,.41,1.96)
        a.box('wood',X,Y+3+n/2,-.29,1.87,n,1.28)
        a.box('hide',X+.75,Y+3+n/2,-.93,.43,n,.32)
        a.box('wood',X-.17,Y+3.29+n,-.28,1.39,1.13,1.23,rz=31)
        if i==5:
            for j in range(4):a.box(C,X,Y-1.82+j,-.26,1.4,.49,1.47,rz=14)
    if i==1:
        # A sealed roll over the crook of the copyist's arm.
        a=kit(p,'roll')
        a.box('paper',X,Y,-1.41,2.63,11.09,2.48,rz=-22)
        for j in (-1,1):
            a.box('belt',X+j*.93,Y+j*2.23,-1.38,2.83,.47,2.76,rz=-22)
            a.box('wood',X+j*2.19,Y+j*5.36,-1.38,1.96,1.18,1.88,rz=-22)
        a.box(C,X,Y,-2.87,2.48,1.36,.49,rz=-22)
        star(a,X,Y,-3.13,M,.73)
    if i==8:
        a=kit(p,'mortar')
        for k in range(4):
            w=4.14+k*.97
            a.box('wood' if k<3 else 'hide',X,Y-.88+k*.92,-1.91,w,1.16,w*.83)
        a.box('moss',X,Y+2.43,-1.94,5.79,.31,4.57)
        for j in range(-1,2):
            a.box('sage',X+j*1.49,Y+2.61,-2.7,.83,.43,2.42,ry=22+31*j)
        a.box('wood',X-1.31,Y+5.22,-1.68,1.07,7.86,1.18,rz=24)
        a.box('paper',X-2.74,Y+8.57,-1.68,1.09,1.63,1.22,rz=24)
    if i==10:
        a=kit(p,'catch',-1)
        a.path('wood',[(-X,Y-5,-.49),(-X,Y+4,-.49),(-X-3.27,Y+9,-.49),
                       (-X-7.93,Y+13.12,-1),(-X-12.43,Y+14.83,-1.26)],.77)
        for k in (-4,-1,2):a.box('hide',-X,Y+k,-.49,1.23,1.92,1.08)
        b=a.joint('minnow',-X-12.43,Y+14.83,-1.26)
        b.box('belt',-X-12.43,Y+10.59,-1.26,.26,8.63,.25)
        b.box('brass',-X-12.43,Y+8.81,-1.26,.78,1.31,.77)
        b.box('silver',-X-12.43,Y+4.91,-1.26,2.61,3.14,1.32,rz=14)
        b.box('iron',-X-11.67,Y+4.83,-1.31,1.53,2.19,1.44,rz=14)
        b.box('ink',-X-12.48,Y+5.76,-2,.42,.42,.29)
        for s in S:
            b.box('iron',-X-12.66-s*.62,Y+2.92,-1.26,.96,1.47,.87,rz=31*s)
        p.motion.append(('minnow',(3,11,9),.21))
    if i==11:
        a=kit(p,'ledger')
        a.box('belt',X,Y+.29,-1,5.47,7.61,1.63)
        a.box('paper',X,Y+.29,-1.17,5.14,7.43,1.61)
        a.box('hide',X,Y+.3,-1.98,5.43,7.61,.44,north='stole')
        a.box('belt',X-2.51,Y+.29,-1.18,.47,7.69,2.24)
        a.box(C,X+1.42,Y-3.52,-1.08,.52,3.85,.49,rz=8)


def carry(d):
    i=d.i
    if i not in (*range(12),18,19):return
    a=d.work(5.9+d.phase*1.18,'at_ease')
    right,left,head,body={
        0:(hold(19,22,-157,out=11,roll=37),hold(-21,69,48,reach=39,out=24,swing=31),
           (-1,6,-2),(-1,-8,1)),
        1:(hold(36,63,-9,reach=54,out=5,roll=59),hold(32,58,65,reach=48,out=2),
           (-3,3,1),(-1,-9,1)),
        2:(hold(33,46,1,reach=57,out=1),hold(34,39,3,reach=16,out=3),
           (-3,7,-4),(-2,-13,1)),
        3:(hold(7,26,-153,out=9,roll=42),hold(-4,26,0,reach=7,out=13),
           (2,-6,3),(2,15,-2)),
        4:(hold(4,8,11,reach=-12,out=15),hold(-4,21,14,reach=-1,out=9),
           (6,-10,0),(4,17,1)),
        5:(hold(75,82,31,reach=0,out=14,roll=-104),hold(-9,27,11,reach=-7,out=18),
           (3,4,-3),(4,-18,1)),
        6:(hold(-2,13,3,out=9),hold(6,15,5,out=7),
           (-8,6,-6),(-12,-7,3)),
        7:(hold(19,43,71,reach=54,out=2),hold(16,44,-9,reach=31,out=7,roll=-9),
           (3,-8,1),(4,16,0)),
        8:(hold(35,42,3,reach=38,out=0),hold(43,48,67,reach=31,out=2),
           (-9,7,-2),(-5,7,0)),
        9:(hold(7,27,-154,out=9,roll=45),hold(-4,12,4,reach=-6,out=14),
           (-2,12,6),(0,-11,-3)),
        10:(hold(-4,43,72,reach=17,out=19),hold(24,85,4,reach=22,out=15,roll=4),
            (1,-12,3),(1,21,-4)),
        11:(hold(39,65,-3,reach=56,out=3,roll=15),hold(26,64,68,reach=49,out=2),
            (1,-7,-5),(1,9,2)),
        18:(hold(19,54,4,reach=13,out=14,roll=5),hold(57,84,-4,reach=-19,out=28,roll=-56),
            (3,5,1),(0,-11,2)),
        19:(hold(101,63,87,out=16,reach=4),hold(13,48,0,out=13,roll=-5),
            (-6,9,3),(-2,-11,1))
    }[i]
    d.keep(a,1,right)
    d.keep(a,-1,left)
    a.sway('body',(1.33,2.3,1.6),.15,body)
    a.sway('head',(3,6,2),.21,head)
    stance={0:16,3:12,4:11,5:13,9:10,10:14}.get(i,5)
    a.rot('leg_right',{0:(2+i%4,5+i%5,stance+i%4)})
    a.rot('leg_left',{0:(-4-i%3,-7,-stance-i%3)})
    d.soften(a)
