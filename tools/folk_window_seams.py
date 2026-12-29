"""Hems, small belongings, raised metalwork and coloured stitch charts."""
from math import cos,sin,pi
from carving import ring as R,cut,strip,bevel
from folk_window_cut import A,G,L,B,D,S


def chart(p,name,rows):
    inks={
        '0':(G,1),'1':(G,2),'2':(G,3),'3':(G,4),
        's':('seaweed',1),'l':('shamrock',2),'f':('shamrock',3),
        'r':('berryred',2),'p':('ruby',3),'b':('ruby',4),'x':('berryred',1),
        'a':('saddle',2),'j':('marigold',2),'c':('marigold',3),
        'w':('linen',3),'q':('linen',1),'v':('linen',2),
    }
    m=max(len(line) for line in rows)
    def sample(x,y):
        return inks.get(rows[y][x]) if x<len(rows[y]) else None
    return p.rig.texture(name,m,len(rows),sample)


def wheat(p):
    return chart(p,'miller',[
        '         2',
        '        232',
        '        232',
        '        122',
        '    2    1    2',
        '   32   010   23',
        '   232   1   232',
        '    222  1  222',
        '     121 2 121',
        '  2   1122211   2',
        ' 222    131    232',
        '  222   121   222',
        '  1222   1   2221',
        '   1121  1  1221',
        '     121 2 121',
        '       12221',
        '        121',
        '         2',
        '         1',
        '   221   2   122',
        '  132222222222231',
        '         1',
    ])


def silk(p):
    return chart(p,'silk_rose',[
        '         s',
        '        sss           s',
        '        lls          sl',
        '         sl         lls',
        '     s   s       l  ls',
        '     sl  s       ll ls       r',
        '     sll s   f    lsl       rpr',
        '      sls   l     lls   s  xprr',
        '       ss  ll      sl   ls xrprx',
        '      xrrrll       s  llss  xp',
        '     rrppprr     xrr   ll   s',
        ' s  xppprpppr    rppx   s  sl',
        ' slsrrpprrprpx  rppprx  s  l',
        '  slrrprwrrppx   rrrx    ss',
        '   sxrrrwpprpx    rs   sls',
        '    xrprrrprr      s  lls',
        '    srrppprr     s s ls',
        ' slls  rrrx       sls',
        '  slsl    ss     slss    s',
        '   ss sl    ss   ls    lls',
        '            ls  ss    sls',
        '  rrrrrrrrrrrrrrrrrrrrrrrrrrrr',
        '  r r   r   r   r   r   r   r',
    ])


def sprig(p):
    return chart(p,'verbena',[
        '          ls',
        '         flls',
        '        fllls',
        '        lllss',
        '        ssss   s',
        '         s    llls',
        '        s    slllls',
        '     s  s    sllss',
        '   flss  s  llss',
        '   fllls ssl',
        '   sllls  s',
        '     ss   s    lls',
        '       s  s   fllls',
        '  lls   s s  flllls',
        '  fllls  ss  sllss',
        '  slllls ss ss',
        '    sslls ss',
        '       lsss',
        '        sss',
        '         s',
    ])


def goldleaf(p,flowers=False):
    lines=[
        '           2',
        '          232',
        '         1222',
        '          122',
        '          01     1',
        '      12   1    232',
        '      122   1   122   2',
        '       112  1   11    22',
        '        11  1  1    12222',
        '          1 1 1      121',
        '    2      121   1    1',
        '   212      2  122',
        '  21212     2 1222',
        '   212     01011',
        '    2    1   1    22',
        '     1   12  1   1222',
        '  12 1  122   1  122',
        '  2221  11    1 1',
        '    1211      21',
        '      1       2    12211',
        '      21     12  12222',
        '  221  121  121 111',
        '  12222 11112211',
        '     11110210',
        '  2        1          2',
        '  232222222222222222232',
        '  211111111111111111112',
    ]
    if flowers:
        for x,y in ((5,13),(20,8)):
            for i,st in enumerate(('  prr  ',' rpppr ',' rprpr ','rrp3prr','rpprppr',' rpppr ','  rxr  ')):
                line=lines[y+i-3].ljust(25)
                lines[y+i-3]=line[:x-3]+st+line[x+4:]
    return chart(p,'briar' if flowers else 'wisteria',lines)


def border(p):
    return chart(p,'gimp',[
        '121111111111111111111111111112',
        '2 21 1    22      22    1 12 2',
        '1  21 1  1221    1221  1 12  1',
        '2  1   122  21  12  221   1  2',
        '1  21  1  2  1221  2  1  12  1',
        '2  12 1   21  22  12   1 21  2',
        '1    1                      1',
        '222222222222222222222222222222',
    ])


def belt(p,f,ink=D,trim=L,dy=0,wide=1.536,angle=0,plain=False):
    b=p.trim
    y=f.band+dy
    w=f.waist+.891
    d=f.depth+.923
    z=-d*.5-.206
    bevel(b,ink,0,y,-.147,w,wide,d,.188,rz=angle)
    for s in S:
        bevel(b,trim,0,y+s*(wide*.5-.083),-.158,w+.117,.174,d+.128,.19,rz=angle)
    if plain:return
    size=1.301 if f.stocky else .824
    for s in S:
        b.box(G,0,y+s*.749*size,z,2.071*size,.349*size,.472,rz=angle)
        b.box(G,s*.887*size,y,z,.389*size,1.683*size,.416,rz=angle)
        b.box('marigold',s*1.783*size,y,z+.03,.184,.196,.286)
    b.box(G,.652*size,y,z-.227,1.163*size,.279,.321)
    b.box('marigold',1.163*size,y,z-.196,.177,.511,.238)
    b.box(ink,0,y,z+.109,1.996*size,1.376*size,.158)


def skirt(p,f,ink,low,w,d,*,top=None,depth=None,band=None,folds=11,edge=None,off=0,fall=0):
    b=p.skirt
    y=f.band if band is None else band
    top=top or f.hip+.52
    depth=depth or f.depth+.469
    def ring(t):
        r=1-t
        q=w*r+top*t
        k=d*r+depth*t
        return R(low*r+y*t,q,k,k*.281,off*r,.077,fall*r)
    # Project each crease down both sides of the flared core; the last
    # layer turns under the edge instead of punching through the lining.
    cut(b,ink,ring(0),ring(1))
    for i in range(2*folds):
        t=(i+.337)*pi/folds
        a=abs(cos(t))
        cx=cos(t)*(1+.127*(1-a))
        cz=sin(t)*(1+.094*a)
        x0=off+cx*w*.497
        z0=cz*d*.494
        x1=cx*top*.493
        z1=cz*depth*.484
        base=low+.216+.153*cos(7*t)+fall*(x0-off)
        fw=(.94+.27*sin(5*t))*(w/folds)
        fd=fw*.539
        cut(b,ink,R(base,fw,fd,.147*fd,x0,z0,fall),
            R(y-.282,fw*.457,fd*.479,.113*fd,x1,z1),north='wool' if ink==A and i%3==0 else None)
    if edge is not None:
        def r(v):
            y0,x,z,u,q,c,tilt,_=ring(v)
            return R(y0,u+.417,q+.448,c,x,z,tilt)
        cut(b,edge,r(.034),r(.087))


def pouch(b,x,y,z,w,h,d,*,flap=True,roll=9,strap=L):
    origin=(x,y,z)
    def box(ink,u,v,q,a,c,e):
        bevel(b,ink,x+u,y+v,z+q,a,c,e,.135,pivot=origin,rz=roll)
    box('suede',0,.13,0,w,h,d)
    box('stout',0,-.443*h,.014,w+.083,.321,d+.16)
    for n in range(4):
        box(L if n%2 else 'lock',(n-1.5)*w*.244,-.034,-d*.475,
            w*.236,h*.846,.301)
    box(strap,0,h*.267,-.176,w+.243,.713,d+.517)
    for s in S:
        box(G,s*w*.401,h*.26,-d*.581-.366,.184,.19,.246)
    if flap:
        box(strap,0,h*.183,-d*.5-.32,w*.976,h*.467,.691)
        box(B,0,-.07,-d*.5-.761,w*.224,h*.369,.316)
        box(G,0,-h*.123,-d*.5-.939,w*.241,.644,.337)
        box('stout',0,-h*.112,-d*.5-1.129,w*.121,.229,.139)


def toolbag(p,f,x,y,z,w=4.571,h=4.311,d=2.61,*,roll=9,hinge=True):
    b=p.pack
    strip(b,D,(x*.678,f.band+.129,z+.211),(x+.16,y+.261,z+.341),.648,.631)
    pouch(b,x,y,z,w,h,d,flap=False,roll=roll)
    for n in range(4):
        u=x+(n-1.5)*w*.21
        v=y+h*.667+.68*(n%2)
        r=roll+9-n*6
        length=2.778+(n%2)*.68
        bevel(b,'saddle' if n%2 else B,u,v-.667,z,.581,length,.587,.16,rz=r)
        bevel(b,G if n%2 else 'silver',u-.175,v+.363,z,.451,1.181,.403,.184,rz=r)
        if n==0 and hinge:b.hoop('silver',u-.31,v+1.262,z-.059,.337,.196,.319,n=7)
        else:bevel(b,'silver' if hinge else G,u-.338,v+1,z,.557,.481,.531,.171,rz=r)
