"""The forge master. One unarmoured arm, three flame plates on the
other side, a double rope knot and asymmetrical, bordered split panels."""
from carving import bevel, bands, cut, ring as R, strip
from master_measures import colours, hand, shoe, sheath, chart
from master_tailor import gem


def dyes(p):
    colours(p,{
        'skin':'7f3929 b65c39 e7915f ffb87e ffd39d',
        'shadow':'481b23 823a28 ac522e cf6c3c eba060',
        'peach':'a05036 d27d52 ed9b68 fcb981 ffdea9',
        'hair':'110e18 1c131e 281e27 3b2a33 5c4447',
        'waistcoat':'130f18 231921 30252e 40343e 634949',
        'trouser':'1d151d 2e1f29 41323b 574149 755957',
        'rope':'4f1823 75202a 9d2833 c5353d fb5a42',
        'seal':'331524 4d1926 78212f a72b36 d4383a',
        'border':'76291e a44b28 e29649 ffc464 ffe699',
        'bracer':'291622 40262a 784432 ae7548 e5aa63',
        'burn':'601221 a33028 e15d27 ffaf35 ffe798',
        'coalplate':'200f1b 361424 561f29 702334 9a3440'
    })
    chart(p,'broad','skin',[
        '112222222222111','222222222222221','222233333333222','233333333333322',
        '233333334333332','233333334333332','233333333333332','233333333333332',
        '233333333333332','233333333333332','233333333333332','233333333333332',
        '233333333333332','223333333333332','222333333333322','222222222222222'])
    chart(p,'fold','trouser',[
        '11221122221111','11221122221111','12221122221111','12222122221111','22222122221112',
        '22222122221112','22222122221112','22222122221112','22222122221122','23222122221122',
        '23222122221122','23222122221122','23222122221122','23222122221122','23222122221122',
        '23222122221122','23222122221122','23222122221122','23222122221122','23222122221122',
        '23222122221122','12221122211122','12221122211122','11221122211121'])
    chart(p,'strands','hair',[
        '2333322','2322322','2222221','2222221','2222221','2222211',
        '2212211','2212211','2212211','2111111','1111110'])
    chart(p,'tempered','bracer',['33333343333','33333333333','22222222222','12222212221'])
    chart(p,'teeth','tooth',['33444444','22333333'])
    def smoke(x,y):
        if x in (0,1,22,23) or y>=46:return 'border',2 if x==0 or y==47 else 3
        a=(x+2)//4
        return ('seal',2 if a%3 else 3) if y>=22 else ('waistcoat',2 if a%3 else 3)
    def lick(x,y):
        join=(44,42,39,35,33,32,29,28,23,18,20,22,25,30,31,32,29,27,22,18,14,10,8,6)
        if abs(y-join[x])<=1 or 10<=x<=14 and abs(y-24+x-10)<=2:
            return 'border',3 if y<join[x] else 2
        if abs(x-7)<=1 and 30<=y<=39:return 'border',2
        if y<25:return 'waistcoat',2+int((x+3)%11<2)
        return smoke(x,y)
    def fork(x,y):
        if y>44:return 'border',3
        if x<=1:return 'border',2
        if abs(44-y-.65*x)<1.43 or abs(y-38+abs(x-16)*1.8)<1.21 and x>9:return 'border',3
        if abs(x-9)<1.3 and 25<y<37:return 'border',2
        if y>24:return 'seal',3 if (x+1)%13<3 else 2
        return 'waistcoat',3 if (x+2)%14<3 else 2
    def dragon(x,y):
        path=(41,39,38,37,36,36,35,34,33,30,28,24,22,22,24,24,22,20,17,14,14,13,11,9)
        if abs(path[x]-y)<=1 or 9<x<20 and abs(y-37+.36*(x-12))<1.45:
            return 'border',2+int(y<path[x])
        if x in (13,14,15) and 8<y<23 or abs(y-2*x+14)<1.9 and x in range(9,17):
            return 'border',2+int(x%2==0)
        if 3<x<10 and abs(y-21-1.17*(x-8))<1.86 or x==5 and 10<y<18:return 'border',2
        return 'waistcoat',3 if (x+y//4)%19<4 else 2
    for name,pattern in [('running_flame',lick),('flame_hem',fork),('fire_drake',dragon)]:
        p.r.texture(name,24,48,pattern)


def face(p):
    h=p.head
    # The cheek ends just ahead of the ear. The short black beard is
    # separated from the collar and leaves the jaw line visible.
    cut(h,'skin',R(.02,1.87,2.16,.38,0,-.29),R(.56,2.78,3.08,.42,0,-.12))
    cut(h,'skin',R(.56,2.78,3.08,.42,0,-.12),R(3.81,3.28,3.43,.35,0,-.03),north='broad')
    for s in (-1,1):
        x=s*.702
        bevel(h,'skin',s*1.52,1.51,-.32,.53,.78,.91,rz=-s*6)
        h.box('shadow',s*1.63,1.49,-.804,.32,.41,.086)
        h.box('peach',s*1.57,1.41,-.872,.18,.26,.068)
        h.box('hair',s*1.443,2.132,-1.197,.43,1.57,.81,rz=s*2)
        h.box('hair',s*1.264,1.79,-1.54,.21,.93,.33)
        h.box('hair',s*1.34,.43,-.82,.34,.58,.43,rz=s*22)
        h.box('shadow',x,2.35,-1.742,1.13,.24,.123,rz=s*13)
        h.box('hair',x,2.409,-1.811,.99,.197,.143,rz=s*17)
        h.box('hair',s*1.18,2.533,-1.78,.31,.164,.092,rz=-s*11)
        k=len(h.boxes)
        h.box('tooth',x,2.034,-1.734,.823,.287,.142,rz=7*s,north='teeth')
        h.box('honey',x-s*.05,2.021,-1.811,.382,.308,.091)
        h.box('hair',x-s*.054,2.057,-1.885,.249,.247,.072)
        h.box('glint',x+.047,2.104,-1.934,.089,.091,.063)
        h.box('hair',x+s*.033,2.189,-1.862,.87,.103,.092,rz=7*s)
        p.eyes(*h.boxes[k:])
        h.box('hair',x,1.987,-1.823,.86,.104,.119,rz=-7*s)
        p.lids(h.boxes[-1])
        h.box('shadow',x+s*.23,1.805,-1.724,.43,.056,.064,rz=s*6)
        h.box('hair',s*.598,1.169,-1.76,.285,.079,.11,rz=s*19)
        h.box('hair',s*.754,1.08,-1.738,.083,.167,.111,rz=-s*31)
        strip(h,'hair',(s*.39,.15,-1.62),(s*1.05,.376,-1.316),.149,.21)
    cut(h,'peach',R(1.45,.381,.41,.082,0,-1.76),R(2.28,.214,.188,.054,0,-1.71))
    h.box('shadow',0,1.457,-1.912,.364,.089,.086)
    h.box('lip',0,1.073,-1.748,1.228,.189,.149,rz=2)
    h.box('tooth',0,1.128,-1.834,1.088,.101,.076,north='teeth',rz=3)
    bevel(h,'hair',0,.293,-1.588,.832,.75,.492)
    h.box('hair',0,.654,-1.722,.417,.411,.271,rz=-4)
    h.box('seam',.21,.231,-1.843,.156,.31,.073)
    bands(h,'hair',R(.51,2.69,1.61,.51,0,.87),R(2.81,3.94,2.39,.59,0,.87),R(4.08,3.41,2.61,.43,0,.58))
    bands(h,'hair',R(2.68,3.68,3.68,.59),R(4.04,4.18,3.91,.72,-.21,0),R(4.71,2.74,2.81,.54,-.23,.26))
    for i,(x,y,z,w,h0,depth,angle) in enumerate([
        (-1.64,3.85,-1.019,.72,1.79,1.26,-9),(-1.14,4.04,-1.258,.78,1.46,1.17,-16),
        (-.58,4.021,-1.625,.86,1.221,1.08,-29),(.12,4.027,-1.46,.77,1.338,1.14,16),
        (.784,3.978,-1.271,.79,1.34,1.29,14),(1.39,3.746,-.973,.77,1.593,1.22,19),
        (1.69,3.477,-.157,.61,1.738,1.17,-7),(-1.84,2.673,.24,.78,2.11,1.37,-17),
        (-1.64,1.774,.62,.79,2.21,1.38,-21),(-1.34,1.012,.94,.68,1.62,1.31,7)]):
        h.box('hair',x,y,z,w,h0,depth,rz=angle,north='strands')
    bevel(h,'seal',-.712,4.86,.57,1.98,.61,2.09,rz=11)
    bevel(h,'rope',-.717,4.927,.566,2.06,.31,2.14,rz=11)
    # A tied-up mane streams behind the band. Its tips have their own
    # delayed rotation through the turn, carried by the old tail bones.
    for row,(x,y,z,w,span,roll) in enumerate([
        (-.89,5.47,.89,1.51,1.98,23),(-1.51,6.01,.67,1.08,2.04,39),
        (-2.18,6.36,.78,.73,1.74,67),(-2.69,6.57,.73,.54,1.64,71),(-3.26,6.91,.66,.39,.78,9),
        (-2.08,5.242,1.16,.81,2.67,64),(-3.15,5.13,1.32,.68,1.86,121),
        (-3.11,4.34,1.11,1.21,3.04,119),(-4.23,4.248,1.39,.861,2.67,111),
        (-4.937,4.73,1.52,.64,1.35,54),(-5.441,5.06,1.38,.482,.816,18),
        (-3.08,3.65,1.08,.87,3.21,46),(-4.04,2.94,1.09,.74,2.49,48),
        (-5.23,2.74,1.54,.53,1.92,81),(-5.97,2.987,1.37,.53,.88,41),
        (-3.11,2.33,1.88,.84,2.81,46),(-4.637,2.041,1.78,.54,1.38,64)]):
        p.ponytail.box('hair',x,y-6,z-4,w,span,.84+min(.96,w),rz=roll,north='strands')
    for height,path in ((.19,[(-.68,3.31,1.61),(-2.84,1.19,2.22),(-4.89,1.13,2.06),(-6.42,.29,1.56),(-6.81,-1.09,1.11)]),
                        (-.25,[(-1.01,3.12,1.68),(-2.46,2.26,1.73),(-3.37,.48,2.26),(-4.88,-.16,1.81),(-5.42,-.96,1.23)])):
        p.band_tails.path('rope',[(x,y-5+height,z-4.5) for x,y,z in path],.47,.289,.13)
    # Black temple band, jewel and two individual tongues of fire.
    bevel(h,'hair',0,3.188,-.084,4.139,.411,4.32)
    gem(h,'border','sun',.047,3.311,-2.327,.548)
    for s in (-1,1):
        bevel(h,'coalplate',2.047*s,2.838,-1.031,1.17,.534,1.29)
        bevel(h,'border',2.078*s,2.937,-1.183,1.108,.292,1.278)
        curve=[(1.64*s,2.934,-1.651),(1.98*s,3.564,-1.619),(2.481*s,3.638,-1.613),
               (2.64*s,4.327,-1.584),(2.29*s,4.731,-1.516),(2.287*s,5.256,-1.479)]
        h.path('burn',curve,.372,.392)
        h.path('sun',[(x,y,z-.202) for x,y,z in curve[1:]],.25,.29,.13)
        h.path('glint',[(2.49*s,4.27,-1.775),(2.31*s,4.693,-1.756),(2.34*s,5.178,-1.684)],.163,.187,.08)
        strip(h,'burn',(2.023*s,3.401,-1.52),(1.798*s,4.251,-1.472),.323,.472,end=(.072,.171))


def arms(p):
    for s,a,f,b in p.sides('arm','forearm','hand'):
        bands(a,'skin',R(-4.59,1.71,1.83,.36),R(-3.92,1.78,1.96,.39),R(-2.46,2.46,2.39,.5),
              R(-1.53,2.34,2.28,.47),R(.18,2.61,2.62,.59),R(.88,2.01,2.23,.42),R(1.07,1.38,1.6,.34))
        cut(a,'peach',R(-2.76,1.06,.81,.19,.182*s,-.764),R(-1.23,1.61,.97,.28,.13*s,-.677))
        if s<0:
            # Only a narrow reinforced shoulder seam on the exposed arm.
            bevel(a,'seal',.78,-.17,0,.62,2.85,3.19,rx=31)
            bevel(a,'border',.65,-.143,0,.26,2.916,3.24,rx=31)
            a.box('waistcoat',.64,.867,0,1.17,.68,2.46,rz=-14)
            a.box('border',.44,1.14,0,.692,.138,2.634,rz=-14)
        else:
            for row,(x,y,w,d) in enumerate(((.718,-1.897,3.38,3.24),(.692,-.723,3.958,3.54),(.578,.408,4.31,3.838))):
                turn=-39+row*3
                bevel(a,'coalplate',x,y,0,w,1.41,d,corner=.18,rz=turn)
                bevel(a,'seal',x,y+.298,0,w+.081,.411,d+.076,corner=.166,rz=turn)
                a.box('border',x-.025,y-.586,-d*.5,w*.71,.122,.119,rz=turn)
                if row<2:
                    for k in (-1,0,1):
                        a.box('burn',x+.741*k,y-.291*k,-d*.5,.546,.35,.114,rz=turn)
                        a.box('sun',x+.741*k+.126,y-.291*k,-d*.5-.083,.281,.241,.077,rz=turn)
            bevel(a,'coalplate',.42,1.12,.12,2.59,.763,3.71,rz=-36)
        bands(f,'skin',R(-3.91,1.31,1.38,.31),R(-2.35,1.76,1.81,.47),
              R(-1.23,2.107,2.042,.51),R(-.38,2.016,1.981,.41),R(.377,1.64,1.72,.37))
        cut(f,'seam',R(-3.86,1.66,1.74,.36),R(-1.46,2.09,2.19,.43))
        for j in range(4):
            w=1.73+.128*j
            bevel(f,'bracer',0,-3.544+j*.664,-.04,w,.363,w+.12,north='tempered',rz=s*(3-j))
            if j in (0,3):bevel(f,'border',0,-3.438+j*.664,-.04,w+.032,.093,w+.162)
        hand(p,b,s,nails=True,curve=.46)


def tunic(p):
    a=p.torso
    # The waist strip ends underneath the ribcage. Both shapes follow
    # the spine through the draw and still meet under a deep forward bend.
    bands(a,'waistcoat',R(-.29,5.38,3.99,.88),R(2.91,4.54,3.27,.77),R(4.62,5.31,3.92,.78))
    a=p.chest
    cut(a,'waistcoat',R(-.67,4.58,3.45,.75),R(2.43,5.98,4.047,.89))
    cut(a,'waistcoat',R(2.43,5.98,4.047,.89),R(4.121,5.93,3.32,.85))
    cut(a,'waistcoat',R(4.121,5.93,3.32,.85),R(4.584,4.793,2.81,.64))
    # Reserve the open V at the throat. The descending flame is woven
    # into the right lapel, with a thick seam tapering towards the belt.
    cut(a,'skin',R(1.83,.32,.242,.081,.471,-2.013),
        R(4.61,3.19,.44,.121,.09,-1.688))
    cut(a,'skin',R(4.13,2.22,2.41,.45,0,-.319),R(6.24,1.46,1.57,.39,0,.047))
    cut(a,'peach',R(4.04,2.4,1.29,.29,0,-.99),R(4.76,1.86,1.46,.35,0,-.428))
    cut(a,'waistcoat',R(-.69,2.05,.292,.11,-1.08,-2.03),R(4.16,2.361,.371,.11,-1.452,-2.064),
        north='fire_drake')
    strip(a,'seal',(-1.908,4.62,-1.594),(.421,1.491,-2.309),.531,.329)
    strip(a,'seal',(-.111,-.629,-2.029),(1.78,4.634,-1.847),.591,.572)
    strip(a,'waistcoat',(.35,-.614,-2.065),(2.291,4.437,-1.762),.717,.41)
    for s in (-1,1):
        cut(a,'seal',R(3.236,.663,2.499,.267,1.79*s,-.26),R(6.13,1.156,3.13,.31,2.27*s,.16,s*.043))
        bevel(a,'border',2.231*s,6.171,.16,1.249,.132,3.32,rz=s*4)
    # Raised collar at the nape and a gold return down the back.
    bevel(a,'waistcoat',0,5.134,1.438,5.11,2.13,.621)
    a.box('seal',0,5.906,1.814,5.16,.49,.191)
    cut(a,'waistcoat',R(-.52,2.47,.3,.11,0,1.86),R(4.36,2.99,.31,.094,0,1.89),south='fire_drake')
    bands(p.hips,['waistcoat','rope','seal','waistcoat'],
          R(1.64,5.26,4.31,.73),R(2.203,5.12,4.51,.82),R(2.95,5.28,4.54,.87),
          R(3.143,5.27,4.62,.78),R(3.73,5.03,4.28,.77))
    # Knotted cord. One loop sits over the other, free ends on the
    # animated front drop below, with their own ferrules.
    a=p.hips
    x,y,z=.768,2.902,-2.61
    for s in (-1,1):
        a.hoop('rope',x+s*.678,y+s*.014,z,.632,.394,.529,n=9)
        a.hoop('seal',x+s*.407,y+s*.081,z-.147,.477,.374,.509,n=8)
        a.path('rope',[(x,y,z-.19),(2.42*s,y-.543,-1.917),(3.065*s,.34,-1.15),
                       (3.12*s,.12,1.18),(2.08*s,.07,1.96)],.471,.389)
    bevel(a,'rope',x,y,z-.22,.646,1.592,.644,rz=-32)
    bevel(a,'seal',x+.111,y+.17,z-.52,.672,.577,.491,rz=28)
    for k,length in enumerate((5.11,7.18)):
        x=1.01+k*.604
        y=-1.73-k*1.79
        strip(p.ribbons,'rope',(.848,-.51,-.379),(x,y,-.82),.544,.421)
        bevel(p.ribbons,'border',x,y,-.82,.802,.62,.673)
        cut(p.ribbons,'seal',R(-length,1.079,.67,.17,x,-.95),R(y-.27,.639,.43,.164,x,-.82))
        for j in (-1,0,1):
            p.ribbons.box('rope',x+j*.236,(y-.31-length)*.5,-1.263,.183,length+y-.423,.161)


def legs(p):
    for s,a,b,c,t in p.sides('leg','shin','foot','coat'):
        bands(a,'trouser',R(-8.491,4.22,4.39,.82,.344*s),R(-7.457,4.624,4.68,.94,.368*s),
              R(-2.981,3.774,4.02,.88,.161*s),R(1.717,3.11,3.93,.64),north='fold')
        bands(b,'trouser',R(-2.956,2.581,2.664,.48,.04*s),R(-2.461,3.26,3.42,.68,.196*s),
              R(-1.124,4.371,4.34,.88,.36*s),R(.641,4.23,4.29,.91,.34*s),north='fold')
        for i in (-1,1):
            cut(b,'trouser',R(-2.342,.58,.861,.187,i*.894,-1.27),
                R(.271,.792,1.162,.219,i*1.139,-1.68),north='fold')
        bands(b,'ivory',R(-6.761,1.416,1.618,.382),R(-4.918,1.651,1.89,.413),R(-2.614,1.927,2.21,.487))
        for i in range(4):
            w=1.69+.125*i
            bevel(b,'paper' if i%2 else 'ivory',0,-5.94+i*.858,0,w,.543,w+.349,rz=s*(6 if i%2 else -4))
        shoe(p,c,s,'waistcoat','ivory')
        bevel(c,'paper',0,.541,0,1.958,.56,2.125)
        # Each front panel travels with its thigh. The rear split and
        # scarlet lining stream separately several frames behind a pivot.
        hem=-4.78 if s<0 else -7.19
        cut(a,'seal',R(hem,4.158,.453,.112,s*.39,-2.54,s*-.198),R(1.973,2.667,.341,.123,s*.04,-2.249),
            north='running_flame' if s<0 else 'flame_hem')
        strip(a,'border',(-s*1.579,hem+.346,-2.764),(-s*1.207,1.961,-2.419),.138,.151)
        cut(a,'seal',R(-7.215,1.64,4.12,.57,3.09*s,-.03,-s*.14),R(1.72,.91,3.519,.32,s*.799,.123))
        cut(a,'border',R(-7.31,1.69,4.19,.56,3.09*s,-.03,-s*.14),R(-7.12,1.671,4.23,.54,3.049*s,-.03,-s*.14))
        cut(t,'seal',R(-11.31,3.67,.751,.245,1.281*s,.442,-s*.337),
            R(1.44,2.91,.593,.21,0,.31),south='flame_hem')
        cut(t,'rope',R(-10.074,3.981,.471,.168,1.31*s,1.126,-s*.32),
            R(1.38,3.01,.473,.18,0,.71),south='running_flame')


def robe(p):
    dyes(p)
    face(p)
    arms(p)
    tunic(p)
    legs(p)
    sheath(p,'waistcoat','border','rope')
