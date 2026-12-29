"""The hood with no face. A floating seven-piece amethyst arch follows
the eyes. The two ragged sleeves have separate outer, inner and cuff folds."""
from math import cos,sin,pi
from carving import bevel,bands,cut,ring as R,strip
from master_measures import colours,hand,sheath
from master_needle import S,Loom,belt,torso,stockings
from master_tailor import gem


def dyes(p):
    colours(p,{
        'void':'010003 020104 040208 050307 06050a',
        'smoke':'100e15 16121d 211925 322635 453046',
        'dusk':'1a1020 291832 412a43 633659 85496b',
        'amaranth':'371831 5d2a4e 874573 ac6297 d488ba',
        'inside':'693769 a25d9e ca80be eaa7cd fec3e4',
        'iris':'240e2d 491858 742484 a83db3 d37bd8',
        'onyx':'0b0910 161219 211922 2b2327 423231',
        'brass':'623622 90522b b57336 e5a552 ffc975',
        'gold':'79431c ad6729 d18a33 fab34e ffe189'
    })
    for i,cloth in enumerate(('dusk','amaranth','inside','smoke')):
        a=Loom(p,'shadow'+str(i),14,43,cloth,2,8)
        a.fill(cloth,(0,0),(4,0),(8,42),(0,42),v=1)
        a.fill(cloth,(11,2),(10,10),(10,36),(13,31),(13,9),v=3)
    a=Loom(p,'trim',19,57,'dusk',1,13)
    a.outline('amaranth',2)
    a.line('brass',(0,0),(0,56),(18,56),(18,48),v=3,r=1)
    a=Loom(p,'facet',14,11,'iris',2,0)
    a.fill('iris',(0,0),(13,0),(13,4),(6,3),(0,8),v=3)
    a.line('iris',(0,8),(6,3),(13,4),v=4)


def eclipse(p):
    h=p.head
    # A recess under the folded cowl. No mouth, nose or ears.
    bands(h,'void',R(-.17,1.582,2.329,.372,0,-.223),R(.697,3.293,3.384,.547),
          R(2.483,3.271,3.468,.536),R(3.883,.521,1.217,.187,.09,-.667))
    for s in S:
        h.box('gold',s*.497,1.813,-1.815,.309,.262,.139,rz=s*14)
        h.box('sun',s*.518,1.821,-1.896,.234,.211,.089,rz=s*12)
        p.eyes(*h.boxes[-2:])
        h.box('brass',s*.489,1.748,-1.788,.311,.062,.113,rz=-s*6)
        p.lids(h.boxes[-1])
        bands(h,'dusk',R(-.518,.633,2.772,.211,s*1.226,-.243),
              R(.836,1.146,4.121,.44,s*1.791,-.174),R(2.796,1.559,3.723,.528,s*1.322,-.109),
              R(4.972,.639,2.743,.246,s*.181,-.064),north='shadow0')
        for j in range(2):
            a=s*(1.236+j*.128)
            z=-2.172-j*.052
            strip(h,'dusk',(s*.124,4.999,z-.061),(a,3.409,z),.759,.717)
            strip(h,'dusk',(a,3.409,z),(s*1.557,1.869,z-.064),.517,.633)
        strip(h,'amaranth',(s*.097,4.693,-2.467),(s*1.319,2.738,-2.509),.314,.221,
              end=(.204,.229))
        strip(h,'dusk',(s*1.487,2.243,-1.729),(s*2.622,.86,-1.942),.937,.941,
              end=(.646,.756))
        strip(h,'dusk',(s*2.588,.906,-1.929),(s*.838,-.768,-1.774),.809,.666)
    bands(h,'smoke',R(-.341,3.947,2.631,.693,0,.637),R(1.962,4.164,2.732,.671,0,.889),
          R(3.634,3.211,2.278,.623,0,.737),R(4.991,.887,1.568,.323,0,.466))
    # The central gem is the only horizontal one.
    for j in range(-3,4):
        t=j*pi*.172
        x=3.643*sin(t)
        y=2.127+4.091*cos(t)
        w=1.713-abs(j)*.261
        d=1.019-abs(j)*.209
        bevel(h,'iris',x,y,.75,w,d,.784,.174,rz=-j*29,north='facet')
        strip(h,'iris',(x-.45*w*cos(t),y+.45*w*sin(t)+d*.34,.277),
              (x+.45*w*cos(t),y-.45*w*sin(t)+d*.34,.277),.067,.069)


def cowl(p):
    m=torso(p,'smoke','void',depth=2.566,collar=1.67)
    a=p.chest
    cut(a,'dusk',R(3.229,3.829,3.319,.767,0,.133),R(5.332,5.063,3.803,.813,0,.338))
    for i in range(3):
        y=5.397-i*.748
        x=-2.113-i*.163
        a.path('smoke',[(x,y,-.316),(x-.317,y-.174,-1.071),(x+.399,y-.178,-1.974),
                        (1.793,y-1.876,-1.836),(2.437,y-1.929,-.424)],.582,.613)
    a.path('dusk',[(-2.49,5.013,-1.826),(-1.361,5.116,-2.282),
                   (.459,4.257,-2.417),(2.237,3.13,-1.759)],.588,.547)
    strip(a,'amaranth',(-2.117,5.341,-2.427),(1.766,3.263,-2.426),.174,.267)
    for j in range(2):
        x=-.846+j*.412
        y=4.091-j*1.397
        bevel(a,'brass',x,y,-2.447,.716,.687,.308,.133,rz=8)
        a.box('gold',x,y,-2.621,.557,.538,.174,rz=9)
        a.box('dusk',x,y,-2.714,.235,.247,.129,rz=9)
    strip(a,'amaranth',(-.721,2.823,-1.997),(.941,-.671,-1.618),.317,.317)
    strip(a,'dusk',(1.047,3.241,-1.796),(1.291,-.838,-1.454),.293,.298)
    for s,a,f,b in p.sides('arm','forearm','hand'):
        bands(a,'smoke',R(-m.upper-.351,1.29,1.482,.326),
              R(-m.upper+.681,1.637,1.603,.372),R(-2.029,1.426,1.624,.311),
              R(.523,1.881,1.978,.415))
        bevel(a,'smoke',.157*s,.509,.055,2.386,.757,2.994,.239,rz=-s*43)
        bevel(a,'dusk',.336*s,-1.752,0,1.828,.639,1.911,.182,rz=-s*39)
        bevel(a,'smoke',.241*s,-3.507,0,1.833,.923,1.833,.196,rz=-s*21)
        cut(f,'onyx',R(-m.reach+.624,.772,.911,.163),
            R(.494,1.549,1.626,.377))
        bevel(f,'brass',0,-m.reach+1.276,.011,.944,.278,1.032)
        cut(f,'smoke',R(-1.898,2.622,2.758,.561),R(.356,1.518,1.836,.316))
        cut(f,'dusk',R(-2.813,2.741,2.818,.599),R(-1.131,2.181,2.284,.398))
        for k in S:
            cut(f,'inside',R(-3.841,.611,2.327,.228,k*1.199,.167,.729*k),
                R(-1.361,.711,1.877,.232,k*.723,.037,.491*k))
            strip(f,'inside',(0,-2.212,-1.179),(k*1.217,-3.626,-1.107),.529,.529)
        hand(p,b,s,'onyx','gold',curve=.678,fan=.463)
        for i in range(3):
            x=s*(.32+i*.623)
            y=-10.265-i*1.713+s*(1.293 if i!=1 else -.516)
            z=1.016+i*.466
            # Pale lining catches light at the two breaks in the cuff.
            crease=-5.677-.61*i
            mid=x*.677
            cut(f,'inside',R(crease-.131,1.307,.492,.219,mid,z-.238,.291*s),
                R(-1.697,1.19,.543,.197,x*.314,.936+i*.234),north='shadow2')
            cut(f,'inside',R(y,1.381,.481,.181,x+.014*s,z,-s*.776),
                R(crease,1.316,.506,.209,mid,z-.228,.291*s),north='shadow2')
            if i==2:
                cut(f,'dusk',R(crease-2.058,.491,.581,.137,x+.237*s,z+.162,.649*s),
                    R(-2.464,1.314,.877,.268,x*.526,z-.577),north='shadow0')
            cut(f,'dusk',R(y+1.173,1.126,.443,.191,x+.099*s,z+.386,-s*.685),
                R(-1.374,1.113,.521,.186,x-.317*s,1.107+i*.147),south='shadow0')
            cut(f,'inside',R(y-1.013,.23,.274,.081,x+.33*s,z-.079),
                R(y+.527,1.114,.441,.137,x+.076*s,z,.422*s),north='shadow2')
    belt(p,'dusk','amaranth',1.023,2.754,2.751)
    a=p.hips
    bevel(a,'brass',.511,m.sash,-1.518,.861,.779,.431,.097,rz=-8)
    a.box('gold',.511,m.sash,-1.793,.66,.574,.234,rz=-8)
    a.box('smoke',.511,m.sash,-1.922,.297,.298,.131,rz=-8)
    b=p.ribbons
    b.box('dusk',.516,-1.136,.182,.491,2.412,.633)
    bevel(b,'gold',.519,-1.554,-.218,.707,.991,.398)
    b.box('brass',.519,-1.556,-.461,.316,.582,.236)
    for s in S:
        bevel(b,'brass',.517+s*.215,-3.448,-.217,.201,2.857,.271)
    for y in (-2.286,-4.864):
        bevel(b,'gold',.517,y,-.219,.762,.409,.439)


def coat(p):
    m=p.measure
    for s,a,b,c,t in p.sides('leg','shin','foot','coat'):
        stockings(p,a,b,c,s,'onyx','onyx','smoke','void',size=.858)
        c.box('dusk',0,-1.086,-1.993,1.348,.866,.768,rx=17)
        for i in range(3):
            cut(a,'smoke',R(1.809-i*2.189,1.286,2.762,.478,(1.017+i*.449)*s,.072,.358*s),
                R(3.469,1.076,2.353,.366,.076*s,0),north='shadow3')
        for i in range(3):
            x=s*(.514+i*.837)
            y=-(16.093-i*1.191)
            z=-1.31-i*.307
            cut(a,'smoke',R(y,1.728,.467,.167,x,z,s*.511),
                R(3.611,1.257,.467,.158,s*.028,-1.187+i*.083),north='shadow0' if i==0 else 'shadow3')
            cut(a,'dusk',R(y-.478,.154,.216,.06,x+.737*s,z,.317*s),
                R(y+1.862,1.54,.387,.131,x,z-.089),north='shadow3')
            j=i+1
            y=-16.679+i*2.69
            x=s*(1.983+j*.776)
            cut(t,'smoke',R(y,2.693,.662,.157,x,1.441,s*.653),R(3.057,1.437,.372,.123,0,.01),south='shadow3')
            cut(t,'smoke',R(y-1.013,.171,.312,.061,x+.926*s,1.443),
                R(y+2.061,2.198,.657,.197,x,1.356),south='shadow0')
        for i in range(2):
            x=s*(1.637-i*.879)
            y=-8.776-i*1.531
            z=-1.991-.226*i
            cut(a,'amaranth',R(y,1.614,.449,.143,x,z,s*(.918-i*.176)),
                R(3.516,1.411,.419,.164,-.416*s,-1.62+i*.074),north='shadow1' if i==0 else 'shadow0')
        cut(a,'dusk',R(-5.582,1.646,.341,.119,-s*.36,-2.342,s*.661),
            R(3.532,.794,.371,.126,-s*.656,-1.691),north='shadow2')
        for i in range(2):
            cut(a,'dusk',R(-1.567-i*2.326,2.461,.489,.151,s*1.209,-2.042,.447*s),
                R(3.607,1.306,.444,.128,-s*.327,-1.414),north='shadow0')
    cut(p.hips,'smoke',R(-12.361,2.869,.712,.184,-.148,-.332,-.503),
        R(2.534,1.843,.627,.162,0,-.426),north='shadow3')
    cut(p.hips,'smoke',R(-7.863,1.781,.412,.142,.61,-2.578,-.716),
        R(3.392,1.092,.399,.142,.67,-1.812),north='trim')


def robe(p):
    dyes(p)
    eclipse(p)
    cowl(p)
    coat(p)
    sheath(p,'onyx','brass','amaranth')
