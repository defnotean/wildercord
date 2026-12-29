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
