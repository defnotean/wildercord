"""Bakery, draper, scholar and coin desk. The ledgers, tools and baskets
are in hand space, apart from the two-handed loads under body.
"""
from math import sin,cos,pi
from carving import ring as R,bevel,bands,strip
from folk_window_cut import A,F,G,D,L,U,B,S,panel,PALM as Y
from folk_window_seams import skirt,belt,goldleaf,pouch,border,chart
from folk_window_caps import brass,leaf,star,cap
from folk_street_guild import quill,shawl,badge,steady,pinch
from rig_art import SIDES
from folk_portraits import BAKER,TAILOR,SCHOLAR,BANKER


# The two palms and the body-relative basket share one support point.
BREAD_LOAD=(19.147,-7.819)
MARKET_LOAD=(17.413,-7.176)


def wicker(p,bread):
    # Alternate the direction of the rushes at each upright. One edge
    # catches the sun while the next length vanishes under the upright.
    def reed(x,y):
        if bread:
            tone=((1,3,4,3,2),(1,2,3,3,2),(0,1,2,2,1))[y][x]
            return ('saddle' if x==0 else 'willow',tone)
        if x==0:return 'lock',1
        if x==1:return 'lock',3 if y<2 else 2
        return 'saddle',(3,2,1)[y] if x<4 else (2,2,1)[y]

    def roll(x,y):
        k=(x+y//2)%5
        if bread:return 'willow',(1,3,4,4,2)[k] if y<2 else (0,2,3,3,1)[k]
        return ('lock',1) if k==0 else ('straw',(2,3,3,2,1)[k] if y<2 else 1)

    return p.rig.texture('rushes',5,3,reed),p.rig.texture('rim',35,4,roll)


def basket(p,f,bread):
    y,z=BREAD_LOAD if bread else MARKET_LOAD
    r=5.667 if bread else 5.412
    name='loaves' if bread else 'apples'
    b=p.body.joint(name,0,y,z)
    # A willow hoop rests against the heel of each hand. Four small
    # fingers curl over the front edge as the load tips and rises.
    palm=5.761 if bread else 5.561
    for s,side in SIDES:
        edge=s*palm
        hand=b.joint('basket_'+side,edge,y,z)
        strip(hand,'skin',(edge,y,z),(s*(r-.041),y-.233,z-2.391),
              1.252*f.palm,2.137*f.palm,end=(1.459*f.palm,2.279*f.palm))
        for n in range(4):
            q=(1.827 if not bread else 2.049)-.218*abs(n-1.338)
            h=y-.932+n*.489
            strip(hand,'skin',(s*r,h,z-2.014),(s*(r-.473),h+.117,z-3.151),
                  .546,.886,end=(.487,.749))
            strip(hand,'skin',(s*(r-.443),h+.117,z-3.127),(s*(r-q),h+.173,z-3.941),
                  .51,.816,end=(.416,.619))
        strip(hand,'skin',(edge+s*.114,y+.513,z-1.623),(s*(r-.573),y+1.282,z-2.957),
              .689,.843,end=(.634,.61))
    # Draw in the rear of the basket against the apron. Leave the
    # forward weave in the same place under the fingers.
    weave,binding=wicker(p,bread)
    tuck=.811 if bread else .681
    for n in range(4):
        w=r-.883+.333*n
        d=2.871+.217*n
        gap=tuck+.089*(3-n)
        bands(b,'saddle' if n%2 else 'lock',
              R(y-2.763+n*1.044,w*2,2*(d-gap),.418*d,0,z-gap),
              R(y-1.737+n*1.044,w*2+.718,2*(d-gap+.089)+.51,.487*d,0,z-gap+.089),
              east=weave,west=weave)
        for k in range(8):
            u=(k-3.5+.26*(n%2))*w*.232
            e=z-d-.196+.106*max(0,abs(u)-2.481)**2
            b.box('willow' if bread else ('saddle' if (n+k)%3 else 'lock'),u,y-2.257+n*1.044,e,
                  w*.234,.861,.471,ry=-u*2.67,north=weave)
    # Tuck the rim in at each elbow. The fingertips stay in place.
    tuck+=.269
    bevel(b,'saddle',0,y+1.468,z-tuck,2*r+.942,.734,7.729-2*tuck,.214,north=binding)
    bevel(b,'lock',0,y+1.922,z-tuck,2*r+1.176,.461,7.821-2*tuck,.204,north=binding)
    for n in range(-4,5):
        x=1.257*n
        bevel(b,'willow' if bread else ('canary' if n%3==0 else 'saddle'),x,y+1.857,z-3.856+.163*max(0,abs(x)-3.55),
              1.023 if bread else .686,.716 if bread else .566,.488,.203,rz=8,ry=-x*2.84)
    if bread:
        bevel(b,'lock',-.647,y+1.721,z-4.141,1.198,1.287,.347,.134)
        bevel(b,'marigold',-.647,y+1.569,z-4.263,.831,1.701,.373,.143)
        b.box('canary',-.531,y+2.178,z-4.476,.641,.304,.128)
    for s in S:
        bevel(b,'marigold',s*r*.713,y+1.497,z-3.646,.782,1.748,1.019,.133,rz=-s*14)
    p.motion.append((name,(.97,1.186,1.039),.14 if bread else .21))
    if bread:
        # Three scored loaves and a round boule nestled in front.
        # Form a cut through the loaf. The darker lip follows the bread
        # around each shoulder and the porous crumb widens at its centre.
        def mealy(x,v):
            lines=('11122332311','12233343221','11233233211','00111212100')
            return 'crumb',int(lines[v][x])
        score=p.rig.texture('flour',11,4,mealy)
        def flour(x,v):
            seed=(17*x+v*23+x*v*3)%43
            if seed in (5,29):return 'crumb',4
            return 'crust',3 if seed<9 else 2 if seed<38 else 1
        dust=p.rig.texture('dusted',12,14,flour)
        for k in range(3):
            x=.867-2.457*k
            h=y+(9.151,9.245,6.983)[k]
            u=z+.921-.527*k
            pivot=(x,y+1.147,u)
            lean=(15,23,27)[k]
            bands(b,'crust',
                  R(y+.634,2.324,2.692,.566,x,u),
                  R(h-2.761,2.776,2.964,.718,x,u),
                  R(h-.673,2.379,2.537,.592,x,u),
                  R(h+.181,1.621,1.721,.368,x,u),
                  R(h+.377,.802,.923,.192,x,u),
                  rz=lean,pivot=pivot,north=dust,east=dust)
            for n in range(3):
                yy=h-4.893+n*1.767
                if yy<y+1.537:continue
                a=lean*pi/180
                cx=x-(yy-y-1.147)*sin(a)
                cy=pivot[1]+(yy-pivot[1])*cos(a)
                length=(1.159,1.116,1.023)[n]
                cy+=.051*(k-n)
                def point(dx,dz):
                    angle=(lean+13+3*((n+k)%3))*pi/180
                    return (cx+dx*cos(angle),cy+dx*sin(angle),u-dz)
                crust=1.443 if n<2 else 1.331
                start,middle,tip=point(-length,crust-.247),point(-.02,crust+.03),point(length,crust-.235)
                strip(b,'crumb',start,middle,.212,.309,end=(.593,.372),north=score)
                strip(b,'crumb',middle,tip,.593,.371,end=(.159,.211),north=score)
        u=z-1.541
        bands(b,'crust',R(y+1.29,5.597,3.927,.837,2.116,u),
              R(y+2.731,6.472,4.452,1.138,2.116,u),
              R(y+4.038,5.172,3.818,1.103,2.116,u),
              R(y+4.617,3.811,2.869,.993,2.116,u),
              R(y+4.746,2.536,1.633,.547,2.116,u),north=dust,east=dust)
        for k in (-1,0,1):
            peak=y+4.816-.317*k*k
            dx=2.213+1.527*k
            strip(b,'crumb',(dx-.842,peak-.363,u+1.583),(dx,peak,u-.093),.583,.387)
            strip(b,'crumb',(dx,peak,u-.093),(dx+.761,peak-.811,u-1.866+.21*k*k),.614,.393,
                  north=score)
            strip(b,'crumb',(dx+.741,peak-.784,u-1.853+.21*k*k),
                  (dx+1.029,peak-1.397,u-2.23+.335*k*k),.459,.347,end=(.147,.167))
    else:
        # Three irregular rows. A taller rosy apple and two branches
        # stand above the rest. The fruit moves with the same willow rim.
        for i,(x,v,w,hue,size) in enumerate((
                (-3.274,2.538,-2.17,'berryred',.946),(-.579,2.714,-2.227,'indianred',1.023),
                (2.134,2.374,-2.421,'ruby',.957),(4.111,2.019,-1.143,'shamrock',.789),
                (3.463,3.796,.573,'indianred',.864),(.971,3.343,.511,'berryred',1.044),
                (-1.748,3.922,.096,'ruby',.977),(-4.033,3.391,.328,'pepper',.817),
                (-.763,4.804,1.311,'sorrel',.932),(2.311,4.327,1.369,'saffronred',.786))):
            h=y+v
            u=z+w
            def ring(t,a):return R(h+t*size,2.688*a*size,2.691*a*size,.498*a*size,x,u)
            bands(b,hue,ring(-1.076,.602),ring(-.067,1),ring(.707,.884),ring(1.043,.599))
            for s in S:
                bevel(b,hue,x+.451*size*s,h+.936*size,u,1.042*size,.533*size,1.097*size,
                      .192,rz=11*s)
            b.box(D,x+.083,h+1.279*size,u,.226,.762,.231,rz=17+i)
            if i%2:
                leaf(b,x,h+1.273*size,u,.774,1.473,49+7*i)
            if i in (1,2,6,7):
                bevel(b,'cream',x-.448*size,h+.623*size,u-1.171*size,.339,.376,.167,.137,rz=-13)
        strip(b,'seaweed',(-2.991,y+2.217,z-.211),(-5.121,y+5.118,z-.413),.251,.227)
        for n in range(3):
            leaf(b,-5.027+.413*n,y+4.961-.636*n,z-.716,1.071,2.111,71+n*17,'briar','seaweed')
        # Alternating blush and dark threads turn with the gingham,
        # including the short return folded over the lip of the basket.
        def checks(u,v):
            a=(u+1)%6<2
            b=(v+2)%6<2
            if a and b:return ('berryred',2)
            if a or b:return ('berryred',4) if u%2 else ('dustwhite',1)
            return ('pique',4 if (u+v)%4 else 3)
        gingham=p.rig.texture('checked_napkin',15,16,checks)
        panel(b,U,(-3.243,y-1.966,z-4.458,3.927),(-2.379,y+2.366,z-3.809,4.271),
              d=.613,fall=.291,lean=.119,face=gingham)
        bevel(b,'pique',-2.437,y+2.04,z-3.192,4.352,.586,1.51,.171,rz=6,north=gingham)
        for n in range(3):
            u=-4.073+n*1.417
            strip(b,'berryred',(u,y+2.247,z-2.461),(u-.181,y+2.382,z-3.917),.469,.419)
        for n in range(5):
            u=-4.959+.751*n
            h=y-2.57+.218*n
            strip(b,'pique',(u,h+.269,z-4.463),(u-.194,h-.359,z-4.637),.384,.513)


def baker(p,f):
    belt(p,f,D,B)
    a=p.head
    # Linen gathered into a low side knot. The bridge of the cap arches
    # over the fringe and the pleats turn under at the nape.
    bands(a,'pique',
          R(29.737,8.394,7.716,1.643,1.584,1.586,-.14),
          R(31.502,10.861,8.971,2.141,1.206,.936,-.224),
          R(33.397,9.843,8.596,2.176,.813,.617,-.161),
          R(34.699,6.751,6.931,1.649,.647,.254,-.114),
          R(35.121,4.468,4.593,1.106,.758,-.131,-.105))
    for n in range(9):
        t=-.937+n*pi/5.4
        c,s=cos(t),sin(t)
        dx=1.434+4.617*c
        dz=.489+3.711*s
        y=31.739-1.029*c-.424*s
        bands(a,'pique' if n%3 else 'cream',
              R(y-1.783,2.431,2.919,.656,dx-.653*c,dz-.33*s),
              R(y-.229,3.183,3.481,.821,dx,dz),
              R(y+1.417,2.841,2.984,.693,dx-.854*c,dz-1.119*s),
              R(y+2.596,1.984,2.013,.413,dx-2.177*c,dz-1.799*s))
    strip(a,'pique',(5.871,29.547,-.661),(4.631,32.119,-2.476),1.376,2.373)
    strip(a,'pique',(4.641,32.017,-2.471),(1.649,34.363,-2.786),1.694,2.286)
    strip(a,'pique',(1.693,34.303,-2.762),(-1.964,34.697,-2.177),1.316,2.414)
    a=p.head.joint('cap_knot',5.197,29.812,2.891)
    bevel(a,F,5.386,29.447,2.794,1.741,1.873,1.856,.218,rz=34)
    for s in S:
        strip(a,F,(5.517,29.391,2.994),(8.721+s*.871,27.008+s*.893,5.941),
              1.461,1.411,end=(2.146,1.049))
    p.motion.append(('cap_knot',(5.46,3.619,5.731),.26))
    for s in S:
        strip(p.body,F,(s*3.886,24.916,-2.417),(s*3.773,17.013,-3.617),1.441,1.231)
        strip(p.body,F,(s*3.844,24.903,-2.648),(s*4.023,24.719,2.551),1.471,1.277)
        bevel(p.body,G,s*3.798,21.271,-3.867,.729,.739,.556,.144,rz=11*s)
    bevel(p.body,F,0,19.978,-3.478,7.178,3.477,1.416,.186)
    hem=3.631 if f.girl else 7.911
    skirt(p,f,'saddle',hem,19.776 if f.girl else 14.347,10.644,
          folds=11,fall=-.062 if f.girl else 0)
    a=p.skirt
    panel(a,F,(-1.819,hem-.164,-5.527,7.065),(-.946,15.929,-3.434,5.341),d=.923)
    # Work the two ochre ears into the cloth on the full apron.
    # A separate patch at the same depth floats off the shorter cut.
    ears=[
        '            c',
        '       j   jc  j',
        '  c    jj  aj jc',
        '  jc    aj  a aj',
        '  aj c   aj jaj',
        'j  a jj   aa a',
        'jc ajja j   a c',
        ' aj aa  aj aa jc',
        '   aa    ajaj aj',
        ' jc a c   aaaaj',
        '  ajajc    aa',
        '    aa    a',
        '    aj   a',
        '     aj a',
        '      aa',
        '       a',
    ]
    rows=[' ']*(22 if f.girl else 7)+[' '*12+row for row in ears]
    rows.extend((' ','  jc  '*7,'a'*42,' ',' '))
    panel(a,A,(0,hem+2.011,-6.069,11.737),(0,16.718,-3.744,8.46),
          d=1.089,fall=-.082,face=chart(p,'oat_stitch',rows))
    # A second towel folds over the apron. Let the border and wheat
    # motif remain visible on the longer working layer.
    if f.girl:
        panel(a,U,(4.977,10.229,-6.196,4.643),(3.661,16.953,-4.059,3.019),d=1.179,fall=-.149)
        panel(a,'wash',(4.823,10.794,-6.751,4.491),(4.749,11.128,-6.688,4.434),d=.564,
              fall=-.141,lean=-.132)
        panel(a,F,(-2.012,hem-.096,-5.731,6.891),(-1.872,hem+2.274,-5.357,6.166),
              d=.796,fall=-.043)
        for n in range(4):
            bevel(a,'marigold',-4.227+n*1.387,hem+.771,-6.141,.821,.512,.247,.178,rz=16)
    pouch(p.pack,7.121,10.021,-2.589,4.203,4.729,3.929,flap=False,roll=16,strap='wash')
    panel(p.pack,'wash',(7.411,8.634,-4.461,4.028),(6.612,12.717,-4.973,3.644),d=.696,fall=-.29)
    panel(p.pack,'pique',(6.887,11.967,-5.321,4.481),(6.587,12.877,-5.301,4.117),
          d=.391,fall=-.302,lean=-.296)
    tie=p.pack.joint('apron_tie',4.089,16.382,3.556)
    for s in S:
        strip(tie,U,(4.077,16.536,3.69),(7.137,17.124+s*1.109,5.841),
              1.37,1.412,end=(2.417,2.829))
        strip(tie,U,(5.643,16.038,4.311),(8.143+s*.811,9.634+s*.669,5.178),
              1.274,1.218,end=(2.132,1.791))
    p.motion.append(('apron_tie',(4.13,4.211,2.741),.16))
    for s in (-1,0,1):
        x=6.917+s*.701
        strip(p.pack,'canary',(x,11.416,-4.433),(x+s*1.197,15.784,-4.851),.253,.289)
        for k in range(3):
            bevel(p.pack,'marigold',x+s*(.457+.276*k),13.927+k*.797,-4.932,
                  .736,1.254,.791,.227,rz=-26*s+21*(-1)**k)
    basket(p,f,True)


def tailor(p,f):
    belt(p,f,D,B,.147,1.668)
    a=p.body
    # Folded white shirt within the lapels, narrow stock at the throat.
    panel(a,'pique',(0,20.111,-2.598,.741),(0,24.289,-2.068,3.533),d=.913)
    bevel(a,'pique',0,24.247,-.111,3.419,1.227,3.232,.216)
    bevel(a,'wash',0,23.697,-2.267,1.573,.643,1.083,.223)
    for s in S:
        strip(a,F,(s*.287,20.071,-2.692),(s*2.879,24.491,-1.963),1.291,.996)
        strip(a,'pique',(s*.134,23.671,-2.473),(s*1.783,24.998,-1.452),.776,.817)
        panel(a,'pique',(s*.447,21.873,-2.963,.978),(s*.226,23.386,-2.668,.436),d=.312,fall=s*.14)
        for n in range(3):
            x=s*(1.041+n*.176)
            y=18.526+n*1.273
            bevel(a,'bellmetal',x,y,-2.937,.591,.589,.421,.136,rz=-s*12)
            bevel(a,'marigold',x-.036,y+.049,-3.141,.41,.357,.212,.141,rz=-s*12)
    # The gold tendril follows the lower half of the turned-out tail.
    # A straight line across the bottom would miss the sloping hem.
    line=chart(p,'ravel',[
        '          2',
        '         232',
        '    2     2',
        '   212   12',
        '   2 1   1112',
        '     12  1',
        '  2   1 12',
        '  211 121',
        '    0221  12',
        '    12111122',
        '   21 1',
        '  11  1',
        '  12  1 22',
        '   1212 031',
        '     1   12',
        ' 2   12112 2',
        '112   1   21',
        ' 1   121   1',
        ' 11212321211',
        '   010101',
    ])
    for s in S:
        q=p.skirt
        # Tuck in the seam on the roll-case side. Only the front
        # brocade extends down the thigh. The other tail fans over the hip.
        low=12.337 if s==1 else 5.313
        edge,width=(5.747,3.972) if s>0 else (-4.411,2.166)
        lip,breadth=(5.747,3.994) if s>0 else (-5.116,3.189)
        panel(q,A,(edge,low,-1.389,width),(s*2.099,17.213,-.881,2.661),
              d=4.641,fall=-.321*s)
        panel(q,F,(lip,low+.176,-3.721,breadth),(s*2.051,17.362,-2.501,2.791),
              d=.54,fall=-.311*s)
        if s>0:
            panel(q,A,(lip-.054,low+.647,-4.088,breadth-.207),(2.313,17.446,-2.819,2.327),
                  d=.286,fall=-.317)
        else:
            # A narrow upper panel keeps the brocade at its true aspect.
            panel(q,A,(-3.131,11.049,-3.57,3.013),(-2.313,17.446,-2.819,2.327),
                  d=.286,fall=.312)
            panel(q,A,(lip+.054,low+.523,-4.088,3.568),(-3.165,11.273,-3.616,3.029),
                  d=.319,fall=.423,lean=.291,face=line)
            strip(q,'marigold',(lip-1.674,low-.317,-4.141),
                  (lip+1.807,low+1.156,-4.141),.382,.311)
        back=4.268 if s>0 else -3.491
        panel(p.cape,A,(back,6.846,3.268,4.113),(s*2.013,23.781,1.633,3.341),
              d=2.217,fall=.382*s)
        a=p.trim
        x=s*2.723
        top=(s*2.317,24.661,-1.296)
        bottom=12.638 if s==1 else 14.783
        strip(a,'marigold',(s*2.537,21.983,-3.264),top,1.061,.576)
        strip(a,'marigold',(x,bottom,-3.794),(s*2.543,22.089,-3.301),1.042,.523)
        for n in range(16 if s==1 else 12):
            a.box(B,x-s*(n*.014+.056),bottom+.26+n*.621,-4.067+n*.033,
                  .677 if n%2==0 else .382,.107,.167)
    b=p.pack
    # Narrow cylindrical quiver. The three bolts fan outward above
    # the rim and have separate pale cloth edges and hollow cores.
    bucket=-9.04
    bands(b,'indigo',R(2.16,3.791,3.736,.793,bucket,.446),
          R(3.414,4.147,3.987,.838,bucket,.477),
          R(9.827,4.781,4.382,1.058,bucket+.117,.518))
    for h,x0,w in ((2.417,bucket,4.137),(9.927,bucket+.118,5.029)):
        bevel(b,G,x0,h,.481,w,.673,w*.926,.219)
    brass(b,bucket+.157,6.113,-1.641,1.062,.317)
    star(b,bucket+.163,6.127,-1.864,1.464,13)
    for k,(key,angle,span) in enumerate(((A,9,8.276),('plum',16,7.241),('indigo',24,5.386))):
        x=bucket+1.217-1.187*k
        z=.933 if k!=1 else -.348
        pivot=(x,8.626,z)
        bevel(b,key,x,8.626+span*.5,z,1.716,span,1.717,.261,pivot=pivot,rz=angle)
        # A band of light cloth below the open lip, then the dark tube.
        for ink,h,w,size in (('flax',span-.714,1.782,.418),
                             (key,span+.117,1.817,.337),(D,span+.317,1.181,.143)):
            bevel(b,ink,x,8.626+h,z,w,size,w,.237,pivot=pivot,rz=angle)
    # A short sling stitched into the belt connects to the socket
    # at the rim. The outer loop turns with the case.
    b=b.joint('sling',-3.354,17.041,.341)
    strip(b,D,(-3.354,17.041,.341),(-6.734,10.027,.677),1.117,.673,
          end=(.837,.544))
    strip(b,L,(-3.171,16.814,.063),(-6.388,10.28,.36),.287,.219)
    bevel(b,G,-6.796,10.194,.692,1.137,1.344,1.121,.179,rz=-24)
    bevel(b,D,-6.734,10.441,.276,.784,.693,.756,.196,rz=-24)
    bevel(p.body,L,-3.171,16.773,.436,1.191,1.796,1.647,.203,rz=-21)
    x=f.shoulder
    # Pin cushion attached to the working wrist above the thumb.
    b=p.fore[1]
    bevel(b,'berryred',x+1.229,16.338,-1.073,2.374,2.214,2.581,.243,rz=8)
    bevel(b,'berryred',x+1.483,16.314,-1.893,2.063,2.218,2.287,.339,rz=11)
    for n in range(4):
        y=15.476+.566*n
        dx=1.683+.447*(-1)**n
        start=(x+dx,y,-2.487)
        top=(x+dx+.177+(.911 if n%2==0 else -.567),y+.417*n-.418,-3.971)
        strip(b,'silver',start,top,.184,.193)
        bevel(b,('ruby',G,'pique','heather')[n],*top,.512,.503,.517,.231)
    b=p.grip[-1]
    # Pivot, two finger loops and the opposing scissor edges. Each
    # blade slides along its own plane while the outer faces pass.
    bevel(b,'links',-x,Y+2.419,-1.113,1.146,1.228,1.297,.221)
    bevel(b,'skin',-x-.194,Y+.141,-.744,1.631,2.337,1.884,.222,rz=13)
    for n in range(3):
        bevel(b,'skin',-x-.341+n*.038,Y+.761-n*.604,-1.941,1.689-.141*n,
              .654,.817-.041*n,.204,rz=11)
    bevel(b,U,-x,Y-.821,-.711,2.521,1.127,2.241,.244,rz=11)
    for s in S:
        blade=b.joint('snip'+str(1+s),-x,Y+2.437,-1.099)
        z=-1.179-s*.287
        blade.hoop(G,-x+s*.817,Y+.236,z,.741,.339,.549,9)
        bevel(blade,'skin',-x+s*.761,Y+.233,z-.368,.997,.957,.668,.237,rz=s*22)
        strip(blade,D,(-x+s*.723,Y+.819,z),(-x,Y+2.472,z),.532,.488)
        strip(blade,'shears',(-x,Y+2.328,z),(-x-s*1.419,Y+5.914,z),
              1.247,.523,end=(1.568,.514))
        strip(blade,'shears',(-x-s*1.423,Y+5.824,z),(-x-s*1.785,Y+9.473,z),
              1.487,.511,end=(.114,.156))
        strip(blade,'pique',(-x-s*.746,Y+5.811,z-.264),(-x-s*1.779,Y+9.441,z-.089),
              .297,.073,end=(.054,.046))
    bevel(b,G,-x,Y+2.437,-1.802,.791,.781,.346,.219,rz=18)
    b.box('marigold',-x,Y+2.437,-2.023,.412,.453,.167,rz=18)


def scholar(p,f):
    low=2.069 if f.girl else 3.086
    belt(p,f,D,L)
    skirt(p,f,U,low,14.134,8.854,folds=10)
    a=p.skirt
    for s in S:
        panel(a,A,(s*5.883,low+1.124,-1.916,5.354),(s*1.813,16.441,-1.143,2.617),
              d=5.966,fall=-s*.29)
        x=s*3.698
        if s==1:
            panel(a,F,(x,low+2.843,-4.833,4.717),(1.833,16.129,-2.693,2.486),
                  d=.681,fall=-.077)
            panel(a,A,(x,low+3.176,-5.303,3.961),(1.777,16.121,-2.948,1.971),
                  d=.393,fall=-.066)
        else:
            # The sash has one pointed tail with an eight-spoke sun.
            # Keep the opposite panel plain under the turning armillary.
            panel(a,G,(x,low+.753,-5.281,.511),(-3.693,low+2.337,-5.09,4.483),d=.644)
            panel(a,G,(-3.693,low+2.334,-5.097,4.493),(-1.821,16.129,-2.833,2.757),d=.641)
            panel(a,A,(x,low+1.341,-5.636,.431),(-3.66,low+2.671,-5.385,3.651),d=.412)
            panel(a,A,(-3.66,low+2.669,-5.389,3.673),(-1.795,16.193,-3.167,2.063),d=.421)
            star(a,x+.326,low+4.047,-5.941,1.231,-9)
            brass(a,x+.326,low+4.047,-6.067,.647,.248)
    b=p.cape
    panel(b,F,(0,6.147,5.021,17.997),(0,24.316,1.781,7.046),d=2.829)
    for s in S:
        panel(b,A,(s*7.416,7.237,2.327,5.673),(s*3.287,24.087,.511,3.649),d=4.693,fall=-s*.249)
        panel(b,G,(s*9.911,6.692,-.137,.423),(s*4.032,23.868,-1.572,.361),d=.441)
        strip(b,G,(s*4.747,7.914,-.214),(s*10.187,6.557,-.173),.384,.493)
    for s,side in SIDES:
        # Anchor the cloth at the turned forearm, just beyond the elbow.
        # The lining drops lower under the books. Keep it close to the
        # quill wrist so the gold braid follows as the scholar writes.
        x=s*f.shoulder
        outer=p.fore[s].joint('drape_'+side,x,16.376,.061)
        low_cuff=10.491 if s>0 else 11.613
        tuck=.751 if s>0 else .853
        bands(outer,U,R(low_cuff,4.243,4.197,1.021,x,.373+tuck),
              R(low_cuff+1.304,4.787,4.382,.917,x+s*.133,.317+tuck),
              R(16.796,3.371,3.467,.867,x,.013+tuck))
        panel(outer,A,(x+s*1.372,low_cuff-.616,.703+tuck,3.536),
              (x+s*.819,16.767,.053+tuck,2.041),d=4.396,fall=-.35*s)
        strip(outer,G,(x+s*.263,low_cuff-.143,-1.531+tuck),(x+s*3.051,low_cuff-.889,-1.506+tuck),.396,.481)
        strip(outer,G,(x+s*.189,low_cuff-.113,-1.543+tuck),(x+s*.193,16.477,-2.117+tuck),.387,.453)
        if s<0:
            bands(p.fore[s],['pique','wash','pique'],
                  R(14.037,2.641,2.611,.554,x,-.147),
                  R(14.686,3.572,3.781,.864,x,-.127),
                  R(15.281,3.92,3.776,.891,x,-.101),
                  R(16.889,3.562,3.446,.857,x,.104))
        strip(p.fore[s],U,(x,14.746,-.024),(x,18.247,0),2.337,2.739,
              end=(3.144,3.311))
    shawl(p,f,A,G)
    p.body.box(U,0,23.883,-2.389,4.917,1.529,1.582,rz=9)
    # Leather under the turned-out stole, below the standing collar.
    panel(p.body,A,(0,15.719,-2.445,6.783),(0,21.346,-2.657,7.815),d=1.069)
    panel(p.trim,L,(0,15.307,-2.96,7.923),(0,17.463,-3.177,7.623),d=.829,fall=.043)
    for s in S:
        bevel(p.trim,G,s*.929,16.432,-3.642,.341,1.929,.436,.141)
        bevel(p.trim,G,0,16.432+s*.819,-3.662,2.017,.338,.422,.145)
        strip(p.body,U,(s*.317,22.712,-3.193),(s*2.472,24.537,-2.036),.613,.647)
    brass(p.body,-.319,21.299,-4.678,.676,.324)
    a=p.head
    cap(a,A,31.316,9.328,8.586,2.482,-12,.411)
    bevel(a,F,.441,33.299,.686,13.773,.768,11.571,.073,rz=-17,ry=-8,rx=9)
    bevel(a,A,.432,33.621,.707,13.76,.756,11.636,.069,rz=-17,ry=-8,rx=9)
    panel(a,A,(2.546,30.784,-4.584,4.076),(2.434,33.893,-4.817,3.943),
          d=1.471,fall=-.311,lean=-.311)
    star(a,2.464,32.274,-5.637,1.046,-17)
    brass(a,2.464,32.274,-5.716,.491,.201)
    # Fasten the tassel to the far edge of the cap. Its arc must stay
    # behind the top volume when she inclines her head to read it.
    strip(a,G,(6.717,31.148,1.796),(8.804,30.941,2.793),.418,.417)
    a=a.joint('tassel',8.782,30.952,2.774)
    bevel(a,G,8.783,28.648,2.773,.251,4.668,.307,.213)
    bevel(a,'marigold',8.776,26.152,2.782,1.169,1.089,1.181,.218,rz=9)
    for n in range(5):
        bevel(a,G if n%2 else 'marigold',8.869+(n-2)*.213,24.541,2.708+.154*(n%2),
              .451,2.898,1.328,.202,rz=(n-2)*5)
    p.motion.append(('tassel',(5.212,4.133,8.847),.14))
    b=p.skirt.joint('armillary',3.683,14.443,-3.991)
    b.hoop(G,3.683,13.661,-4.068,.627,.214,.362,8)
    strip(b,L,(3.677,13.146,-4.112),(3.616,11.81,-4.523),.276,.278)
    b.hoop(G,3.631,9.919,-4.757,2.121,.377,.547,n=13)
    b.box('marigold',3.631,9.921,-4.829,5.116,.367,.737,rz=-13)
    b.box(G,3.633,9.913,-4.712,.348,5.263,.661,rz=-9)
    # A second, foreshortened hoop and the hanging meridian stay attached
    # to the same pivot as the armillary over the moving skirt.
    b.hoop('marigold',3.631,9.919,-4.731,2.212,.167,.227,n=16)
    b.box('bellmetal',3.678,9.921,-4.341,4.481,.273,.521,rz=21)
    bevel(b,G,3.617,7.334,-4.721,.517,.671,.571,.128,rz=7)
    bevel(b,'marigold',3.628,9.923,-4.757,1.178,1.121,1.188,.263,rz=19)
    b.translate(0,0,-1.734)
    p.motion.append(('armillary',(3.13,8.443,3.996),.32))
    pouch(p.pack,-5.161,12.991,-2.644,3.73,4.278,2.529,roll=-11)
    strip(p.pack,D,(-2.474,16.088,-2.221),(-5.141,13.217,-2.419),.778,.568)
    b=p.grip[1]
    x=f.shoulder
    for k,ink in enumerate((A,'indigo','berryred')):
        h=Y+1.337+k*1.794
        u=x+.182+.376*(k%2)
        v=10-k*7
        # The bindings wrap one side of each volume. The short
        # ivory edges face the writing hand under the reader's chin.
        pivot=(u,h,-.584)
        bevel(b,'pique',u,h,-1.109,7.783,1.451,3.382,.089,ry=v,pivot=pivot)
        for s in S:
            bevel(b,ink,u,h+s*.752,-1.129,7.99,.241,3.774,.116,ry=v,pivot=pivot)
            b.box('wash',u-2.318,h+s*.187,-2.833,2.374,.127,.143,pivot=pivot,ry=v)
        bevel(b,ink,u+1.314,h,-2.874,5.451,1.731,.561,.147,ry=v,pivot=pivot)
        for delta in (-.821,2.982):
            bevel(b,G,u+delta,h,-3.093,.316,1.742,.341,.143,ry=v,pivot=pivot)
        dx=1.137*cos(v*pi/180)-2.678*sin(v*pi/180)
        dz=-1.137*sin(v*pi/180)-2.678*cos(v*pi/180)
        b.box(G,u+dx,h,dz-.584,.618,.733,.207,ry=v,rz=45)
        if k==2:
            b.hoop(G,u+dx,h,dz-.567,.472,.119,.231,8)
            star(b,u+dx,h,dz-.691,.657,11)
            bevel(b,'marigold',u+2.746,h,-3.094,.267,1.863,.261,.141,ry=v,pivot=pivot)
    steady(b,x,Y+.196,-3.332,f.palm,True)
    quill(p.grip[-1],-x,Y,-1.153,'cream')
    pinch(p,f,-1.153)


def banker(p,f):
    belt(p,f,D,B,0,1.671)
    skirt(p,f,'gear',5.883,14.124,9.174,folds=9)
    # The leaves are scattered on the coat and more closely repeated
    # around each short sleeve. Reserve the brightest metal for the coin.
    line=chart(p,'mintCoat',[
        '   0         ',
        '  00   0     ',
        '   10  1     ',
        '    001      ',
        '      0      ',
        '             ',
        '           0 ',
        '  1       00 ',
        '  01     01  ',
        '   00   00   ',
        '     1 1     ',
        '      0      ',
        '             ',
        '             ',
        '   10     1  ',
        '   01    10  ',
        '    00  00   ',
        '      1      ',
        '     010     ',
        '00   010   00',
        '1100  0  0011',
        '  001000100  ',
        '             ',
        '0011100011100'])
    gold=chart(p,'mintSleeves',[
        ' ss      s   ',
        '  0     s0   ',
        '  10   s  ss ',
        ' s 0  s  0s  ',
        '    1   s    ',
        '    s s   0s ',
        ' 0  10   s   ',
        ' ss  s  s    ',
        '   0s s1s    ',
        '  s   0      '])
    a=p.cape
    panel(a,A,(0,5.816,5.107,16.541),(0,23.217,2.513,8.751),d=3.027)
    for s in S:
        x=s*6.941
        panel(a,A,(x,6.287,1.717,5.716),(s*3.711,23.991,1.031,3.571),d=5.131,fall=-s*.273)
        panel(a,A,(x,6.331,-1.193,5.417),(s*5.911,11.61,-1.027,4.446),d=.539,face=line,fall=-s*.278)
        panel(p.skirt,A,(s*4.058,6.497,-4.548,5.391),(s*2.173,15.913,-2.533,3.491),
              d=1.127,fall=s*.146,face=line)
        strip(p.skirt,G,(s*1.371,6.167,-5.121),(s*.437,15.93,-3.135),.294,.237)
        panel(p.body,A,(s*1.838,16.237,-2.853,3.169),(s*3.096,23.788,-2.147,2.93),
              d=1.141,face=line)
        strip(p.body,G,(s*.389,16.427,-3.398),(s*3.169,23.894,-2.901),.294,.431)
        b=p.arms[s]
        # Narrow fitted shoulder, puffed and gathered above the elbow.
        u=s*f.shoulder
        bands(b,A,R(18.713,4.448,4.797,.861,u,-.044,s*.127),
              R(19.621,5.187,5.438,1.168,u+s*.297,.026,s*.119),
              R(22.164,4.733,5.213,1.249,u+s*.031,.119,s*.053),
              R(23.889,4.171,4.532,1.096,u-s*.467,.014,-s*.147),
              north=gold,east=gold,west=gold)
        bevel(b,A,u+s*.273,19.687,.021,5.244,1.193,5.451,.233,rz=s*7)
        pouch(p.pack,s*5.133,12.927,-3.231,3.814,4.061,2.899,roll=11*s)
        strip(p.pack,D,(s*3.013,15.83,-2.532),(s*5.143,13.842,-3.157),.727,.781)
        brass(p.pack,s*4.977,13.348,-5.623,.551)
    for n in range(6):
        bevel(p.body,U,(n-2.5)*.59,23.969,-2.297,.711,1.663,1.083,.219,rz=19-9*n)
    panel(p.body,F,(0,17.431,-2.997,1.716),(0,23.37,-2.752,4.043),d=.637,face=line)
    panel(p.skirt,'wash',(0,8.373,-4.819,3.373),(0,15.729,-3.441,1.694),d=.497,face=line)
    for n in range(3):
        brass(p.trim,.038,17.671+n*1.089,-3.442,.414,.173)
    for s in S:
        strip(p.trim,G,(s*1.072,14.707,-3.921),(s*1.024,16.753,-3.651),.364,.561)
        bevel(p.trim,G,0,15.791+s*.882,-3.839,2.284,.341,.593,.161)
    a=p.head
    cap(a,'verdigris',31.061,10.27,9.559,3.063,-7,.617)
    bevel(a,G,.414,31.373,.117,10.93,.863,10.397,.227,rz=-7)
    # The left corner turns up over her monocle. A shaped brim
    # reveals hair under the lower right side of the crown.
    path=[(-5.164,33.337,-2.111),(-4.214,33.828,-4.353),(-2.537,33.271,-4.951),
          (.134,32.519,-5.183),(2.861,31.831,-5.047),(4.88,31.457,-3.617),
          (5.773,31.586,-1.677),(5.557,32.19,1.956),(4.281,32.677,3.784),
          (.411,33.317,4.661),(-3.931,33.593,3.847),(-5.293,33.616,1.491)]
    for n,point in enumerate(path):
        strip(a,A,point,path[(n+1)%len(path)],1.769,1.973,lap=.419)
    bands(a,A,R(32.457,10.316,8.463,1.921,.371,.319,-.216),
          R(33.516,9.451,7.184,1.849,-.213,.616,-.124),
          R(34.293,6.444,6.241,1.533,-.033,.874,-.113))
    strip(a,G,(-4.786,33.584,-3.741),(-3.281,33.681,-4.637),.207,.151)
    brass(a,2.892,31.498,-5.321,1.023,.374)
    feather=a.joint('goose',2.916,32.228,-4.412)
    # The shaft curves over the brim. Each overlapping pair of vanes
    # leaves a notch, including on the far side when the head turns.
    path=[(2.791,32.381,-4.932),(4.057,34.188,-4.879),(5.876,34.846,-4.563),
          (7.487,34.647,-4.289),(9.193,33.506,-3.984),(10.327,31.668,-3.491),
          (11.032,29.524,-2.989),(11.427,26.923,-2.851)]
    barbs=[(3.377,35.173,5.276,33.037),(5.184,35.846,6.096,32.984),
           (7.452,35.573,7.994,32.441),(9.646,34.627,8.393,31.093),
           (11.164,32.937,9.007,29.532),(12.063,30.557,9.576,27.316),
           (12.171,28.637,10.687,26.628)]
    for i,(q,r) in enumerate(zip(path,path[1:])):
        x,y,u,v=barbs[i]
        strip(feather,'sea',q,r,1.433,1.197,end=(1.761 if i!=6 else .236,.937),lap=.312)
        strip(feather,'asea' if i!=1 else 'sage',(q[0],q[1],q[2]-.368),
              (x,y,q[2]-.637),1.737,1.291,end=(.816,1.181),lap=.247)
        strip(feather,'asea' if i%3 else 'sea',(q[0],q[1],q[2]+.197),
              (u,v,q[2]+.891),1.217,1.387,end=(.493,.793))
        feather.beam('sage',(q[0],q[1],q[2]-.719),(r[0],r[1],r[2]-.737),.229,.243)
    p.motion.append(('goose',(3.811,4.699,6.744),.22))
    x=f.shoulder
    a=p.grip[1]
    bevel(a,U,x,Y+1.499,-.717,4.581,5.464,1.511,.122,rz=17)
    for s in S:bevel(a,D,x,Y+1.482,-.814+s*.921,4.823,5.673,.439,.165,rz=17)
    a.box(G,x,Y+1.481,-2.026,2.919,3.067,.284,rz=17)
    a.box(D,x,Y+1.497,-2.193,2.594,2.718,.157,rz=17,north=badge(p))
    # Palm comes up around the bottom corner of the ledger and the
    # other thumb holds the coin against the crook of a bent finger.
    steady(a,x,Y-1.294,-2.283,f.palm,False)
    bevel(a,'skin',x-.062,Y-.172,-2.409,1.427,.617,.594,.241,rz=-13)
    pinch(p,f,-1.182)
    bevel(p.grip[-1],'skin',-x+.391,Y+1.193,-1.861,.797,.811,.667,.247,rz=32)
    a=p.grip[-1].joint('shilling',-x,Y+2.247,-1.183)
    a.hoop(G,-x,Y+2.242,-1.139,1.601,.369,.661,11)
    bevel(a,'marigold',-x,Y+2.239,-1.113,2.939,2.838,.491,.228,rz=11)
    for n in range(3):a.box(G,-x+(n-1)*.55,Y+2.163,-1.543,.239,1.541,.281)
    a.box(G,-x,Y+2.707,-1.531,1.594,.283,.287)
    for s in S:
        bevel(a,G,-x+s*.491,Y+2.884,-.851,.814,.264,.237,.151,rz=-s*27)
        a.box(G,-x+s*.671,Y+2.127,-.827,.207,1.487,.221)


def stalls(p,f):
    {BAKER:baker,TAILOR:tailor,SCHOLAR:scholar,BANKER:banker}[f.job](p,f)
