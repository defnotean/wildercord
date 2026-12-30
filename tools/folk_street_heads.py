"""Face planes, expressions and the separate coils, knots and plaits.

Leave eyelids, lips, brows and the resting irises on the replaceable
joints. Spectacles and the jeweler's lens stay attached to the skull.
"""
from math import sin,cos,radians
from carving import ring as R,cut,bands,bevel,strip
from sect_anatomy import swatch
from folk_window_cut import H,K,E,F,G,S
from folk_window_head import lock,coil
from folk_portraits import (DESK,MASTER,SMITH,HERB,BAKER,TAILOR,SAILOR,SCHOLAR,
    BANKER,HERALD,MASON,CLERIC,WATCH,SWEEP,MARKET,NOBLE)

# Cheekbone span, chin span and height, brow, eye opening, mouth, corner.
SHAPES=(
    (6.463,4.439,25.619,-5,1.223,1.812,.277),
    (7.658,5.217,25.133,9,.572,1.981,-.113),
    (7.518,5.457,25.067,6,.916,2.694,.33),
    (6.517,4.441,25.427,-7,1.181,1.731,.231),
    (7.266,5.118,25.211,-8,1.027,2.29,.342),
    (6.193,4.339,25.344,3,.893,1.824,.149),
    (7.384,5.463,25.178,9,.836,2.487,.291),
    (6.287,4.447,25.512,-3,1.083,1.718,.18),
    (6.872,4.729,25.379,4,.877,1.726,.241),
    (6.913,4.796,25.294,-5,.951,2.518,.327),
    (6.176,3.933,25.62,12,.693,2.112,.243),
    (7.028,4.824,25.137,-9,.529,1.792,.083),
    (6.626,4.936,25.329,14,.669,1.817,-.163),
    (6.131,4.092,25.604,-14,1.178,1.987,.203),
    (7.031,4.938,25.331,-5,1.092,2.236,.324),
    (6.143,3.964,25.537,6,.497,2.017,.127),
)


def street_cut(f,job):
    """Keep actors in costume and the workshop casts on their own face charts."""
    return f.job==job and f.first and not hasattr(f,'workshop') and not getattr(f,'onstage',False)


def portrait(p,f):
    j=f.job
    h=p.head
    # Paint the chin as a continuation of the cheek, not an outline.
    if j==BAKER and f.first:
        def blush(x,y):
            # Keep the flush in the wearer's own complexion ramp.
            w=min(x,19-x)
            return (H,2 if y==0 or w<4 and y==1 or 6<=y<=8 and w<=10-y else 3)
        p.rig.texture('cheeks',20,10,blush)
    else:swatch(p,'cheeks',H,['222222222222','233333333332','333333333333','333333333333',
        '333333333333','333333333333','333333333333','333333333333','333333333333'])
    swatch(p,'curl',K,['33332','33222','22222','22222','22221'])
    swatch(p,'ear',H,['2222','2112','2122','2222','2332'])
    swatch(p,'shine',E,['00000','00000','11111','11222','22222','23332'])
    w,jaw,chin,brows,lid,mouth,tilt=SHAPES[j]
    if street_cut(f,SWEEP):
        w,jaw,chin,brows,lid,mouth,tilt=6.537,4.138,25.121,-11,.699,2.328,.219
    if street_cut(f,SMITH):
        brows,lid,mouth,tilt=-7,.834,2.913,.309
    if street_cut(f,HERALD):
        brows,mouth,tilt=-8,2.927,.364
    if not f.first:
        w+=(-.157,-.343,.22,-.119)[f.v]
        jaw+=(.173,-.251,.292,-.219)[f.v]
        chin+=(.077,-.063,-.144,.089)[f.v]
        brows+=(6,4,-7,-5)[f.v]
        lid+=(.013,.095,-.076,.082)[f.v]
        if j==SAILOR:
            w-=.487
            brows=(9,-3,-1,3)[f.v]
            tilt=(.291,.324,.112,.171)[f.v]
            lid=(.836,1.117,.676,.983)[f.v]
            mouth=(2.487,2.137,1.613,1.937)[f.v]
    if hasattr(f,'workshop'):
        w,jaw,chin,brows,lid,mouth,tilt={
            'chime':(6.413,3.813,25.37,-9,.95,1.976,.336),
            'satchel':(6.552,4.021,25.394,7,1.094,2.22,.28),
            'striker':(6.663,4.151,25.285,-7,.81,2.361,.298),
            'brush':(6.337,3.923,25.404,-4,.859,1.782,.238),
        }[f.workshop]
    cut(p.body,H,R(23.661,f.neck*1.246,f.neck*1.18,.417,0,-.138),
        R(26.711,f.neck,f.neck+.162,.413,0,.053))
    r1=R(chin,jaw,4.751,.619,0,-.557)
    r2=R(26.217,jaw*.527+w*.497,5.56,.782,0,-.418)
    r3=R(27.293,w,6.109,.716,0,-.264)
    r4=R(30.677,w+.251,6.672,.811,0,.008)
    # The top ring stays on the cheeks as the lower jaw opens.
    mandible=h.joint('speaking_jaw',0,27.293,-.264)
    if street_cut(f,SWEEP):
        # The chin projects under the smile. Step back into the jaw in
        # profile, keeping the cheek seam and lip positions fixed.
        bands(mandible,H,R(chin,jaw,3.219,.371,0,-1.681),
              R(25.417,4.399,4.316,.432,0,-1.148),
              R(26.499,5.427,5.743,.748,0,-.451),r3,north='shell_light')
    elif j==NOBLE and f.first:
        # Hard lower edge running back from the chin to a high jaw hinge.
        # Leave the front lip surface and eye plane fixed for speech.
        bands(mandible,H,R(25.522,3.682,3.174,.297,0,-1.681),
              R(25.777,4.164,3.859,.487,0,-1.337),
              R(26.436,5.169,5.512,.782,0,-.493),r3,north='shell_light')
    elif j in (HERB,TAILOR,SCHOLAR,WATCH,MASON,NOBLE) or hasattr(f,'workshop'):
        # Keep the exact cheek surface for the sockets, eyelids and
        # lips. Taper the underside in two stages toward the neck.
        bottom=R(chin-.068,jaw*.711,3.567,.878,0,-.697)
        crease=R(chin+.273,jaw*.984,4.794,1.063,0,-.565)
        r2=R(26.434,jaw*.526+w*.499,5.702,.893,0,-.397)
        bands(mandible,H,bottom,crease,r2,r3,north='shell_light')
    else:
        bands(mandible,H,r1,r2,r3,north='shell_light')
    cut(h,H,r3,r4,north='cheeks')
    cut(h,H,r4,R(32.024,w*.925,6.061,1.102,0,.043))
    cut(h,K,R(26.984,w,3.018,.493,0,1.436),R(31.792,w+1.23,4.383,.889,0,1.783),south='curl')
    bevel(h,K,0,30.245,1.498,w+1.063,4.246,4.673,.247)
    if j==CLERIC and f.first:
        # Leave a broad, sunlit forehead below the circlet. The hair
        # recedes at the temples and fans down behind the ear.
        bands(h,H,R(30.433,w+.321,6.826,1.081,0,-.033),
              R(31.635,w-.176,6.587,1.219,0,-.066),
              R(32.486,w-1.479,4.966,1.277,0,.192))
    else:
        bands(h,K,R(30.763,w+.56,6.97,1.134),R(31.728,w+1.077,7.147,1.418),
              R(32.916,w-.137,5.848,1.481),north='curl')
    for s in S:
        x=s*w*.524
        bevel(h,H,x,27.811,-1.219,1.265,1.854,1.497,.227,rz=-s*13)
        bevel(h,H,x+s*.194,27.818,-1.934,.768,1.192,.412,.223,north='ear')
        bevel(h,H,x+s*.213,27.412,-2.097,.611,.496,.294,.214)
        t=s*(w*.5+.112)
        cut(h,K,R(28.29,1.063,2.139,.228,t,-1.848,.341*s),
            R(31.617,1.432,3.262,.349,t,-1.593),north='curl')
        lock(h,t,29.756,1.084,1.407,4.184,2.783,-s*7)
        if f.girl or (f.alt and s>0 and j!=SAILOR and not hasattr(f,'workshop')):
            if j in (DESK,HERB,SCHOLAR,BANKER,WATCH):
                bevel(h,G,x+s*.168,26.881,-1.99,.327,.637,.369)
                bevel(h,G,x+s*.246,26.379,-2.007,.864,.972,.618,.122,rz=-s*7)
                h.box('light',x+s*.238,26.372,-2.347,.478,.661,.17,rz=-s*7)
            elif j!=BAKER:
                h.hoop(G,x+.216*s,26.723,-1.964,.569,.235,.298,8)
    expression(p,f,w,brows,lid,mouth,tilt)
    coiffure(p,f,w)
    if j in (TAILOR,SCHOLAR,BANKER):
        eyewear(p,f,w)
    if not f.girl and not hasattr(f,"workshop"):
        whiskers(p,f,w)


def expression(p,f,w,slope,lid,mouth,rise):
    face=p.face
    eyes=p.rig.joints['still_eyes']
    # Only the iris, pupil and catchlight travel. Lashes, whites and
    # closed smiles stay in place. The blink still covers the entire eye.
    j=f.job
    close=f.first and j in (SMITH,BAKER,TAILOR,SAILOR,HERALD)
    if f.v==2 and j in (HERB,NOBLE):close=True
    # The smith has one eye open. Both eyes are creased shut on a broad smile.
    iris=None if close and j!=SMITH else eyes.joint('iris_track',0,25.19,0)
    for s in S:
        x=s*1.49
        y=28.42
        # The forge portrait has one eye screwed shut beside the raised
        # hammer. Both eye shapes belong to the replaceable eye joint.
        wink=j==SMITH and f.first
        if street_cut(f,SWEEP):
            # A small dark glance under one raised brow. The tip of
            # the eyelid stays on the cheek when the iris tracks a guest.
            t=-.151-.034*s
            eyes.box('white',x,y-.032,-3.375,1.283,lid,.124,north='vellum',rz=4*s)
            eyes.box('hairline',x+.028*s,y+.287,-3.551,1.317,.167,.147,rz=s*4)
            iris.box(E,x+t,y-.016,-3.458,.731,lid,.132,north='shine')
            iris.box('hairline',x+t-.057,y+.021,-3.543,.532,lid*.819,.123)
            iris.box('white',x+t+.062,y+.121,-3.622,.126,.135,.079)
        elif street_cut(f,SMITH) and s<0:
            # A raised cheek closes the right eye in a wink. The
            # other is still fixed on the visitor past the hammer haft.
            t=-.124
            h=lid
            eyes.box('white',x,y-.033,-3.349,1.343,h,.133,north='vellum')
            face.box('hairline',x+s*.038,y+h*.394,-3.556,1.539,.217,.163,rz=s*6)
            iris.box(E,x+t,y-.021,-3.464,.933,h+.036,.137,north='shine')
            iris.box('hairline',x+t,y+.046,-3.541,.663,h*.906,.079)
            iris.box('white',x+t+.114,y+.021,-3.634,.139,.109,.08)
        elif j in (NOBLE,MASON) and f.first:
            # Closely set ink lashes, with a strip of iris underneath.
            # The mason glances toward the hand carrying the mallet.
            t=-.164 if j==MASON else -.067
            eyes.box('white',x,y-.036,-3.364,1.437,lid+.024,.126,north='vellum')
            iris.box(E,x+t,y-.041,-3.456,.866,lid-.019,.139,north='shine')
            iris.box('hairline',x+t-.083,y+.047,-3.537,.57,lid*.698,.116)
            eyes.box('hairline',x+s*.053,y+lid*.488,-3.539,1.379,.129,.104,rz=s*3)
            iris.box('white',x+t+.071,y+.117,-3.611,.144,.139,.089)
        elif j==WATCH and f.first:
            eyes.box('white',x,y-.033,-3.379,1.443,.511,.149,north='vellum')
            iris.box(E,x-.177,y-.021,-3.481,.852,.597,.149,north='shine')
            iris.box('hairline',x-.199,y,-3.573,.487,.472,.083)
            iris.box('white',x-.004,y+.125,-3.625,.137,.113,.064)
        elif j==CLERIC and f.first:
            # A narrow, high glance under a pair of snowy brows.
            eyes.box('white',x,y-.014,-3.37,1.397,lid*.67,.146,north='vellum')
            iris.box(E,x-.12,y+.033,-3.463,1.149,lid,.137,north='shine')
            iris.box('hairline',x-.213,y+.149,-3.543,.817,.431,.101)
            iris.box('white',x+.036,y+.094,-3.614,.167,.122,.079)
        elif j==HERB and f.first:
            # Keep her gaze on the flower to the right in the still.
            # The animation and speech overlays take over in motion.
            eyes.box('white',x,y,-3.354,1.394,lid*.882,.137,north='vellum')
            iris.box(E,x-.247,y+.086,-3.442,.894,lid*.937,.125,north='shine')
            iris.box('hairline',x-.297,y+.121,-3.509,.581,lid*.706,.083)
            iris.box('white',x-.121,y+.29,-3.563,.173,.154,.074,north='vellum')
        elif close and (not wink or s==1):
            for sign in (-1,1):
                eyes.box(E,x+sign*.323,y-.127,-3.452,.784,.388,.171,rz=-sign*19,north='shine')
                eyes.box('hairline',x+sign*.328,y-.106,-3.567,.748,.264,.144,rz=-sign*19)
        else:
            eyes.box('white',x,y,-3.36,1.507,lid,.136,north='vellum')
            iris.box(E,x-s*.114,y,-3.455,.937,lid+.046,.127,north='shine')
            iris.box('hairline',x-s*.108,y+.067,-3.536,.577,lid*.729,.079)
            iris.box('white',x-s*.16+.197,y+.206,-3.611,.219,.226,.092,north='vellum')
            face.box('hairline',x,y+lid*.498,-3.552,1.568,.224,.175,rz=s*slope*.353)
        if f.girl:
            face.box('hairline',x+s*.776,y+(-.164 if close else lid*.514),-3.509,.448,.191,.144,rz=s*18)
        thick=.563 if f.stocky or f.senior or j==WATCH else .344
        if j==SAILOR and f.girl:thick=.376
        if j==BAKER and f.first:thick=.358
        high=1.197+.149*(s==1 and j in (BANKER,MASON,HERALD,SWEEP))
        if street_cut(f,SWEEP):
            high-=.232 if s<0 else .109
            thick=.427
        if street_cut(f,SMITH):
            high-=.361 if s>0 else .189
            thick=.481
            face.box('chestnut',x,y+high-.123,-3.642,1.717,.379,.198,rz=s*(slope+6))
        elif wink:
            high+=.156 if s<0 else -.053
            face.box('chestnut',x,y+high-.089,-3.674,1.961,.504,.213,rz=s*(slope+4))
        if j==WATCH and f.first:
            high-=.277
            thick=.417
        if j==NOBLE and f.first:
            high-=.232
            thick=.421
        if j==MASON and f.first:
            high-=.181
        if j==CLERIC and f.first:
            high-=.169
            thick=.711
        brow=face.joint('brow_right' if s==1 else 'brow_left',x,y+high,-3.504)
        brow.box(K,x,y+high,-3.504,1.83,thick,.435,rz=s*slope)
        brow.box(K,x+s*.878,y+high+slope*.015-.115,-3.452,.482,.297,.347,rz=s*(slope-27))
        p.lids.box(H,x,y+1.291,-2.681,1.984,lid+.461,.234,north='shell_light')
        p.lids.box('hairline',x,y+.783,-2.792,1.938,.179,.179)
        if j in (DESK,MASON,SWEEP) or f.alt or j==SAILOR and f.v==1:
            cheek=face.joint('cheek_right' if s==1 else 'cheek_left',x,27.615,-3.354)
            if street_cut(f,SWEEP):
                for a,z,r in ((1.067,.085,.12),(1.412,-.051,.153),(1.731,.127,.135),
                              (2.141,-.017,.149),(2.386,.223,.108)):
                    if a==2.141 and s<0:continue
                    cheek.box(H,s*a,27.591+z+s*.037,-3.358,r,r*.842,.126,north='ear')
            else:
                for k in range(3):
                    cheek.box(H,s*(1.16+.361*k),27.615+.19*(k%2),-3.354,.162,.142,.114,north='ear')
        if j==SAILOR and f.v==3 and s>0:
            face.box(K,2.479,27.467,-3.391,.296,.296,.171,rz=12)
        if f.senior:
            face.box(H,x+s*.733,y-.563,-3.397,.441,.113,.16,rz=-17*s,north='ear')
    width=.833 if f.stocky or f.senior else .586
    if street_cut(f,SWEEP):
        cut(face,H,R(27.604,.634,.784,.13,0,-3.614),R(28.598,.34,.294,.076,0,-3.345))
        bevel(face,H,-.043,27.628,-3.879,.689,.349,.547,.109)
        face.box(H,-.041,27.469,-3.756,.543,.113,.491,north='ear')
    elif j==CLERIC and f.first:
        cut(face,H,R(27.543,.911,.884,.18,0,-3.673),R(28.931,.467,.391,.107,0,-3.263))
        bevel(face,H,0,27.643,-3.857,1.006,.493,.881,.143)
        for s in S:
            bevel(face,H,s*.518,27.573,-3.501,.521,.443,.509,.133)
    elif j==NOBLE and f.first:
        # Long dry bridge with a wedge under the tip.
        cut(face,H,R(27.572,.658,.781,.078,0,-3.629),
            R(28.754,.392,.396,.077,0,-3.341))
        bevel(face,H,.038,27.584,-3.809,.693,.263,.558,.067)
        face.box(H,0,27.457,-3.695,.582,.074,.645,north='ear')
    elif j in (HERB,SCHOLAR,TAILOR) and f.first:
        bevel(face,H,0,27.703,-3.369,.446,.421,.47,.128)
    else:
        bevel(face,H,0,27.726,-3.541,width,.641,.849,.174)
        face.box(H,0,27.482,-3.656,width,.194,.742,north='ear')
    m=p.mouth
    if street_cut(f,SMITH):
        # Keep the lights on the teeth, not on the moustache. The smile
        # travels on the lip bone, with the jawline clear beneath it.
        cut(m,'lip',R(26.383,1.914,.337,.081,-.082,-3.423),
            R(27.171,mouth,.331,.093,.037,-3.412),rz=4)
        m.box('white',.034,26.939,-3.637,2.248,.354,.146,rz=4,north='vellum')
        m.box('lip',1.273,27.183,-3.498,.712,.246,.186,rz=27)
        m.box('lip',-1.261,26.998,-3.477,.464,.173,.193,rz=-19)
        return
    if street_cut(f,HERALD):
        # In the middle of a call the lower teeth are almost hidden.
        cut(m,'lip',R(25.714,1.689,.294,.034,-.017,-3.272),
            R(26.442,2.751,.347,.057,.098,-3.407))
        cut(m,'lip',R(26.442,2.751,.347,.057,.098,-3.407),
            R(27.268,mouth,.257,.039,-.057,-3.481))
        m.box('white',-.003,27.043,-3.647,2.321,.293,.113,rz=2,north='vellum')
        m.box('blossom',-.116,26.084,-3.582,1.677,.374,.179,rz=3)
        return
    if street_cut(f,SWEEP):
        # One corner is already halfway to a grin as he lifts the broom.
        m.box('lip',.024,26.954,-3.385,mouth*.702,.154,.207,rz=-2)
        m.box('lip',-.997,26.984,-3.371,.547,.159,.202,rz=-13)
        m.box('lip',1.009,27.069,-3.361,.748,.165,.189,rz=19)
        m.box(H,1.364,27.188,-3.343,.157,.187,.147,north='ear')
        return
    if hasattr(f,'workshop'):
        # Each smile sits on the moving lip bone. The articulated voice
        # mask replaces this whole set when conversation begins.
        gap={'chime':.783,'striker':.498,'brush':.246,'satchel':.627}[f.workshop]
        cut(m,'lip',R(27.111-gap,mouth*.487,.236,.038,0,-3.361),
            R(27.152,mouth,.227,.044,0,-3.374))
        m.box('white',.024,27.087,-3.551,mouth*.763,.154+gap*.142,.132,north='vellum')
        if f.girl:m.box('blossom',-.094,27.198-gap,-3.513,mouth*.393,.115,.157)
    elif j in (DESK,SMITH,BAKER,HERALD,MARKET) or j==SAILOR and f.v<2:
        h=1.146 if j==HERALD else .838 if j in (DESK,MARKET,SAILOR) else .984 if j==SAILOR and f.v==1 else .661 if j==SMITH else .523
        cut(m,'lip',R(27.187-h,mouth*.561,.217,.031,0,-3.477),
            R(27.241,mouth,.238,.024,0,-3.452),north=None)
        grin=f.first and j in (SAILOR,SMITH,BAKER)
        m.box('white',0,27.046 if grin else 27.111,-3.594,mouth*.819,
              .339 if grin else .174,.129,north='vellum')
        if h>.68:m.box('blossom',-.078,26.556,-3.601,mouth*.432,.16,.136)
    elif j in (MASON,NOBLE) and f.first:
        m.box('lip',0,26.97,-3.298,mouth*.706,.136,.217)
        for s in S:
            lift=(.026 if s==-1 else .114) if j==NOBLE else (.206 if s==-1 else .056)
            m.box('lip',s*mouth*.428,26.97+lift*.493,-3.31,mouth*.318,.141,.214,rz=s*lift*125)
        return
    elif j in (HERB,SCHOLAR,TAILOR) and f.first:
        # Keep the corners in the cheek plane. The lower edge stays under
        # the moving jaw so a raised chin doesn't reveal a floating smile.
        m.box('lip',0,26.852,-3.198,mouth*.739,.123,.292)
        for s in S:
            m.box('lip',s*.414*mouth,26.946,-3.244,mouth*.334,.128,.216,rz=s*19)
        return
    else:m.box('lip',0,27.013,-3.421,mouth*.821,.176,.238)
    for s in S:
        m.box('lip',s*.432*mouth,27.049+rise*.342,-3.451,mouth*.313,.171,.192,rz=s*84*rise)


def eyewear(p,f,w):
    a=p.head.joint('eyewear',0,28.42,-3.866)
    j=f.job
    for s in ((-1,) if j==BANKER else S):
        x=s*1.489
        if j==TAILOR:
            for q in S:
                a.box(G,x,28.459+q*.795,-3.884,2.158,.208,.247)
                a.box(G,x+q*.976,28.458,-3.883,.199,1.797,.243,rz=s*4)
        else:
            a.hoop(G,x,28.389,-3.915,1.104 if j==SCHOLAR else .907,.186,.223,10)
        a.box('white',x+.598,29.101,-4.061,.523,.119,.161,rz=-39)
        a.beam('marigold',(x+s*1.024,28.523,-3.866),(s*w*.523,28.498,-2.108),.169,.153)
        if j in (BANKER,TAILOR):
            end=(s*3.684,27.821,-1.077)
            pts=[(x+s*.774,27.843,-3.976),(s*2.64,25.017,-3.913),
                 (s*3.179,24.706,-3.584),(s*3.577,25.423,-2.763),end]
            a.path(G,pts,.126,.138,.093)
            for n in range(4):
                bevel(a,'marigold',x+s*(.824+.094*n),27.129-.512*n,-3.987,
                      .224,.259,.257,.213,rz=s*24)
    if j!=BANKER:a.box(G,0,28.534,-3.867,1.046,.174,.227)


def coif(b,side,width,volume,tight=1):
    # Soft, offset ringlets with a broken contour at the ear.
    for i,(a,h,z,r) in enumerate(((.141,31.71,-3.461,1.271),(.63,31.151,-3.278,1.106),
            (.846,30.413,-2.884,1.296),(1.042,29.773,-1.734,1.113),
            (1.176,29.453,-.114,1.309),(1.081,30.887,.984,1.426),
            (.674,32.123,.291,1.298))):
        coil(b,a*width*.577*side,h+.171*side,z,r*volume,side*(11+i*8),side*(i-3)*6)
    for n in range(tight):
        x,z,y=(1.121,1.614,27.733) if not n else (.843,2.533,26.424)
        coil(b,side*x*width*.572,y,z,1.491*volume,-side*33)
        coil(b,side*x*width*.642,y,z+1.588,1.563*volume,side*13)


def plait(p,name,start,end,r=1,metal=G):
    x,y,z=start
    a=p.head.joint(name,x,y,z)
    n=6 if y-end[1]>7 else 4
    for i in range(n):
        t=i/(n-1)
        X,Y,Z=[q*(1-t)+b*t for q,b in zip(start,end)]
        sign=1 if i%2 else -1
        lock(a,X+.294*r*sign,Y,Z,1.819*r,2.197*r,1.957*r,sign*37,6*sign)
        lock(a,X-.407*r*sign,Y-.367*r,Z-.431*r,1.333*r,1.73*r,1.464*r,-sign*32)
    x,y,z=end
    bevel(a,metal,x,y-.627*r,z,1.893*r,.792*r,2.082*r,.223,rz=-8)
    lock(a,x+.181*r,y-1.719*r,z,1.73*r,1.681*r,1.798*r,8)
    p.motion.append((name,(4.131,2.84,3.647),.307+x*.039))


def knot(p,x,y,z,r):
    k=p.hair
    for n in range(7):
        u=radians(n*360/7)
        lock(k,x+r*cos(u),y+r*sin(u),z,1.468*r,1.64*r,2.049*r,n*51+13)
    bevel(k,F,x,y-.902*r,z-.061,3.168*r,.612*r,3.187*r,.25,rz=-7)


def coiffure(p,f,w):
    j=f.job
    k=p.hair
    part=(-1,1,1,-1)[f.v]
    if getattr(f,'workshop',None) in ('striker','brush'):
        # A loose fringe over the head scarf and a tumbled copper curl
        # on either side of the flat cap.
        brush=f.workshop=='brush'
        for s in S:
            for n,(x,y,z,r) in enumerate(((2.744,30.819,-2.993,1.133),(3.572,30.073,-2.303,1.278),
                    (3.918,29.592,-1.008,1.185),(4.157,29.918,.536,1.472),
                    (3.951,28.842,1.864,1.402),(3.479,27.481,2.693,1.317))):
                if brush or n>2:coil(k,x*s,y+s*.23,z,r,s*(17+7*n))
                else:lock(k,s*x,y+.233*s,z,1.516,2.812,1.678,s*29,-s*17)
            lock(k,s*3.461,28.294,-2.273,.804,2.448,1.031,-s*18)
        lock(k,.847,30.541,-3.561,1.153,2.608,1.073,34,-11)
        lock(k,-1.927,30.513,-3.412,1.478,2.174,1.332,41,-21)
    elif j==SAILOR and not f.v:
        for s in S:
            lock(k,s*3.233,29.399,-1.842,1.692,3.382,1.149,-s*9)
    elif j==SAILOR and f.girl:
        # Draw hair away from the eyes toward the tied plaits.
        for s in S:
            lock(k,s*2.441,30.467,-2.967,2.234,2.472,2.043,s*36,-18*s)
            lock(k,s*3.477,29.137,-2.019,1.417,3.161,2.263,s*12,-14*s)
            lock(k,s*3.634,28.372,.021,1.937,3.183,2.979,-s*13,17*s)
            lock(k,s*3.079,28.179,2.721,2.631,3.113,3.013,-s*16)
            bevel(p.head,G,s*3.907,26.819,-2.316,.734,1.129,.638,.162,rz=4*s)
        lock(k,-.384,31.077,-2.782,3.141,1.936,2.349,11,-13,12)
        if f.v==1:
            lock(k,-2.619,28.377,-2.813,.791,3.881,1.131,-6)
            knot(p,-.817,29.639,4.043,1.479)
    elif j==SAILOR and f.v==2:
        for s in S:
            lock(k,s*3.417,29.166,-2.219,1.184,2.596,1.491,s*3)
            for n in range(3):
                lock(k,s*(3.994-.173*n),29.988-.897*n,-.184+n*.997,
                     2.447,1.137,2.977,s*(16-14*n),-8*s)
    elif j==TAILOR and f.first:
        # Away from his forehead. One dark waved crest and two curls
        # behind the ears leave the glasses and their chain in daylight.
        for s in S:
            lock(k,s*2.679,31.124,-2.426,2.312,1.816,2.392,s*-31,s*-21)
            lock(k,s*3.401,30.511,-1.269,1.898,2.526,3.282,s*-34,s*16)
            coil(k,s*3.719,30.327,.862,1.449,-s*21)
            coil(k,s*3.974,28.947,2.422,1.623,-s*29)
            lock(k,s*2.876,28.182,2.976,3.352,1.686,3.012,s*17)
        lock(k,.59,32.285,-2.633,2.453,2.309,3.236,-24,13,16)
        lock(k,-.904,31.456,-3.287,1.897,1.482,2.014,26,11,-12)
        coil(k,3.947,31.736,1.814,1.073,16)
        # Two swept-back locks cover the hinge underneath the ear.
        lock(k,4.112,30.244,3.648,1.831,1.417,3.031,-19,-21)
        lock(k,4.321,28.733,4.181,1.867,1.563,3.718,-28,-27)
        lock(k,3.239,27.729,3.678,2.144,1.623,2.421,17,12)
        lock(k,-1.974,31.785,-2.817,1.199,1.338,2.621,17)
    elif j==BANKER and f.first:
        for s in S:
            for n,(x,h,z,r) in enumerate(((2.997,30.071,-2.938,1.114),(3.574,28.869,-1.717,1.063),
                    (4.047,29.217,.277,1.367),(4.388,27.742,2.174,1.549),
                    (4.076,26.321,2.811,1.637),(1.084,29.793,3.351,1.441))):
                coil(k,s*x,h,z,r,(31+n*17)*s)
        lock(k,1.561,30.912,-3.074,3.437,1.244,2.671,-17)
        lock(k,-2.921,30.244,-3.083,1.557,1.531,1.934,22)
        lock(k,-3.114,29.027,-3.421,.827,1.981,.983,-36)
        coil(k,5.079,27.207,3.841,1.211,43)
    elif j==BAKER and f.first:
        # A high, off-centre gap above her smiling eyes. Leave the
        # scullery knot and the near gold earring outside the fringe.
        for s in S:
            coil(k,s*3.476,30.167,-2.243,1.422,-s*27)
            coil(k,s*4.067,29.657,-.372,1.399,-s*7)
            coil(k,s*4.114,27.627,1.287,1.341,s*29)
            coil(k,s*3.719,26.336,2.627,1.686,-s*11)
            bevel(p.head,G,s*3.944,26.701,-2.336,.824,1.029,.696,.178,rz=s*17)
        lock(k,-2.596,31.344,-3.218,1.357,2.577,1.576,33,12)
        coil(k,-1.321,32.093,-3.064,1.217,-13)
        lock(k,.771,31.494,-3.494,3.277,1.567,2.313,-17,-3,16)
        lock(k,2.324,30.912,-3.338,1.812,1.462,2.238,-19,-26,3)
    elif j==SMITH and f.first:
        # Hair swept into a knot, temples clipped back on both sides.
        # Keep his raised brow exposed under the bright forelock.
        for s in S:
            lock(k,s*3.243,30.902,-2.341,1.923,2.276,2.829,s*-23,s*-13)
            lock(k,s*3.944,29.924,-1.157,1.388,2.766,2.492,-s*13,s*9)
            lock(k,s*3.56,30.116,1.266,2.281,2.711,3.066,-s*23,-s*14)
        lock(k,-1.22,32.16,-2.731,3.839,1.461,2.177,-12,3,16)
        lock(k,1.08,31.674,-3.207,3.367,1.658,2.043,-13,2,-7)
        lock(k,2.345,31.186,-3.074,2.19,1.672,1.971,-31,-7,12)
    elif j==DESK and f.first:
        # Offset the part to leave the far brow and ear in daylight.
        for s in S:
            for n,(x,h,z,r) in enumerate(((2.937,31.271,-2.501,1.297),
                    (3.831,30.731,-1.287,1.269),(4.572,29.271,-.824,1.311),
                    (4.383,27.216,-.253,1.173),(3.996,28.172,1.861,1.652),
                    (3.642,30.291,2.031,1.436),(2.117,32.518,.517,1.557))):
                coil(k,x*s,h-.328*s,z,r,-s*(14+n*13),s*19)
        # Short, turned-under curls on the exposed cheek. Let the
        # earring peek through with the head turned either way.
        for s in S:
            coil(k,s*4.397,28.174,-1.671,1.329,-s*21)
            coil(k,s*4.137,26.293,.865,1.296,s*37)
            coil(k,s*3.899,30.007,-2.218,1.148,s*17)
        coil(k,-.916,32.733,-2.517,1.478,-22,8)
        coil(k,1.028,32.276,-2.816,1.277,21)
        coil(k,2.347,31.039,-3.168,1.046,-38)
        lock(k,3.764,28.918,-2.459,1.117,2.347,1.583,-39)
    elif j==MARKET and f.first:
        # The tied scarf sits behind the parting. Long falling curls
        # frame the near cheek without hiding the eyes or earring.
        for s in S:
            for i,(x,y,z,r) in enumerate(((2.771,31.441,-2.771,1.433),
                    (3.816,30.139,-1.829,1.471),(4.469,28.749,.041,1.416),
                    (4.583,27.526,1.017,1.626),(4.113,26.184,2.916,1.714),
                    (3.531,25.129,4.211,1.809))):
                coil(k,s*x,y,z,r,s*(17-i*12))
        coil(k,-1.061,32.068,-2.586,1.471,-12)
        lock(k,.971,31.737,-3.136,2.824,1.976,2.738,-27,6,-9)
        lock(k,-1.847,31.391,-3.357,1.574,1.612,1.567,22)
        coil(k,-4.831,27.686,-1.981,1.216,34)
        coil(k,-5.746,27.089,.121,1.539,-17)
        coil(k,-5.174,25.73,1.564,1.471,19)
        coil(k,5.774,26.761,3.724,1.761,-26)
        coil(k,6.047,25.161,4.727,1.729,14)
        coil(k,5.926,23.639,4.533,1.672,24)
    elif j==SWEEP and f.first:
        # Fringe under the cap, ears and the outside brow in daylight.
        for s in S:
            coil(k,s*3.571,29.879,-1.953,1.054,-s*12)
            coil(k,s*3.726,29.035,-.183,1.376,s*37)
            coil(k,s*3.867,28.347,1.721,1.244,-s*17)
            lock(k,s*3.012,27.489,2.834,2.524,2.039,2.637,-s*16)
        # A long part over his left temple and two loose ends in the
        # gap under the turned-up side. Stop short of the outer lid.
        coil(k,-2.976,30.927,-3.122,1.381,-19)
        lock(k,-3.992,30.114,-2.876,1.782,1.419,1.817,-28,11,-14)
        lock(k,-2.559,29.868,-3.486,1.128,1.821,1.476,28,-7)
        lock(k,-.517,30.896,-3.634,2.972,1.414,1.889,-28,7)
        lock(k,.861,30.469,-3.857,1.833,1.261,1.298,-19,22)
        lock(k,2.748,29.729,-3.168,1.536,1.643,1.551,-41,21)
        lock(k,-3.977,28.836,-2.675,1.273,1.863,1.734,11,-9,-16)
        lock(k,-4.241,28.527,-2.897,1.327,.917,1.117,-26,-9,17)
        if street_cut(f,SWEEP):
            lock(k,3.016,28.294,-2.491,.687,1.737,.804,-15,6)
            lock(k,-2.336,30.314,-3.914,.932,1.621,.81,21,-23)
            lock(k,1.777,30.186,-3.588,1.118,.954,1.164,-27,7)
    elif j==HERALD and f.first:
        for s in S:
            for i in range(4):
                coil(k,s*(4.136+.193*cos(i*2)),29.738-i*.796,-.343+i*1.033,
                     1.267+.134*i,s*(16-i*9))
            lock(k,s*2.483,30.967,-2.711,2.757,1.832,2.176,s*-21)
        coil(k,-1.517,32.064,-2.586,1.38,-12)
        lock(k,.447,32.23,-2.864,2.367,2.218,2.798,-19,7,-18)
        lock(k,.754,31.112,-3.349,1.031,1.454,1.762,14,-11,-11)
        lock(k,-2.874,30.613,-3.218,1.139,1.719,1.574,38)
    elif j==HERB and f.first:
        # The striped kerchief sits on the crown. Curl the short fringe
        # beneath the seam to expose both the cotton and her raised brow.
        for s in S:
            for m,(x,y,z,r) in enumerate(((.696,30.973,-3.021,.886),
                    (2.134,30.684,-3.028,.973),(3.281,29.877,-2.471,1.063),
                    (3.943,29.823,-.407,1.276),(4.123,28.011,.919,1.173),
                    (3.407,27.183,2.316,1.368),(3.927,26.779,.827,1.147),
                    (4.113,25.984,2.239,1.077))):
                coil(k,s*x,y+.181*s,z,r,s*(9+8*m),-s*17)
    elif j in (DESK,HERB,BAKER,TAILOR,SCHOLAR,BANKER,HERALD,MARKET) and f.v!=2:
        for s in S:
            loops=2 if f.girl and j in (BANKER,MARKET,SCHOLAR) else 1
            coif(k,s,w,1.182 if j in (BANKER,MARKET,DESK) else 1.04,loops)
    elif j==MASON and f.girl:
        # One shorn temple below the kerchief, long red curls on the
        # far side. Keep the near eye, high brow and ear uncovered.
        for i in range(5):
            coil(k,-1.164-i*.809,32.164-i*.517,-3.197+i*.307,1.431,-52+i*11)
        for i in range(3):
            coil(k,-4.467-i*.593,29.986-i*1.401,-1.137+i*.331,1.493,-28+i*11)
        lock(k,-3.062,30.284,-3.597,2.178,2.179,1.737,34,-23)
        lock(k,-1.398,31.652,-3.598,1.182,2.004,1.361,27,-17)
        lock(k,1.684,31.182,-2.972,2.712,1.073,1.342,16)
        lock(k,3.024,29.908,-2.487,1.191,1.914,1.298,12)
        for i,(x,y,z) in enumerate(((-4.791,30.374,-2.411),(-5.817,29.647,-1.812),
                                   (-5.732,27.034,-1.139))):
            strip(k,K,(x,y,z),(x-1.357,y-.416,z-.733),
                  1.033,1.067,end=(.761,.873))
            strip(k,K,(x-1.357,y-.416,z-.733),(x-1.451,y-1.368,z-.937),
                  .774,.841,end=(.538,.613))
            if i:
                strip(k,K,(x-1.451,y-1.368,z-.937),(x-.983,y-1.779,z-1.047),
                      .612,.676,end=(.312,.342))
    elif j in (MASTER,CLERIC,NOBLE):
        # Comb silver hair back over the temple in steps. The high
        # hairline leaves visible space between the brows and the crown.
        for s in S:
            for i in range(1 if j==CLERIC and f.first else 0,3):
                lock(k,s*(w*.361+i*.666),31.527-i*.991,-2.197+i*1.421,
                     2.036,1.736,3.191,s*(-33+6*i),-12*s,23)
            lock(k,s*w*.482,28.245,1.824,1.832,2.319,3.782,-s*16,0,24)
            lock(k,s*3.146,27.823,3.217,2.116,1.943,3.064,-s*28)
        if j==CLERIC:
            for s in S:
                if f.first:
                    lock(k,s*3.643,29.536,.376,1.282,2.877,2.631,s*16,0,11)
                    lock(k,s*4.038,27.996,1.37,1.417,3.016,2.467,s*15,0,-9)
                    lock(k,s*3.743,26.033,1.921,1.774,2.671,2.761,s*17,0,-13)
                else:
                    lock(k,s*3.401,28.587,.064,1.826,3.379,3.517,s*23,-4,-16)
                lock(k,s*3.212,26.573,2.964,2.016,2.526,3.186,s*13)
                lock(k,s*2.491,26.739,3.782,2.654,2.743,2.671,-s*17,6,-13)
        elif j==MASTER:
            lock(k,.122,32.351,-1.969,4.247,1.629,3.781,-4,1,15)
            lock(k,2.263,31.688,-2.976,2.213,1.421,1.743,23,-21,11)
            if not f.alt:
                lock(k,3.157,29.147,3.897,3.919,2.141,2.827,21,14)
                lock(k,4.766,28.341,4.512,2.637,1.684,2.367,-11,16)
        elif j==NOBLE:
            # Parted waves over the crown and tightly curled temples.
            # Pull the lowest forelock up from the raised brow.
            lock(k,part*.663,32.067,-2.119,2.598,2.113,3.128,21*part,22*part,-16)
            lock(k,-part*1.36,32.541,-2.214,2.041,1.773,3.341,-11*part,-23*part,13)
            lock(k,-part*1.233,31.526,-3.078,3.126,1.281,1.721,27*part)
            for s in S:
                lock(k,s*3.294,29.371,-1.663,2.272,1.527,2.738,-s*17,14)
                coil(k,s*3.379,30.827,-1.737,1.367,s*13)
                coil(k,s*3.791,29.971,.746,1.476,s*27)
                if f.first:
                    # An upswept roll behind the ear, clear of the mantle.
                    lock(k,s*3.988,29.83,2.416,2.143,1.57,2.197,s*24,7,-17)
                    lock(k,s*3.619,28.892,2.982,1.912,1.443,2.268,-s*13,19,8)
                    lock(k,s*2.488,27.463,2.945,2.186,1.376,2.117,-s*11,7,14)
                else:
                    lock(k,s*4.194,29.712,2.713,2.666,1.713,2.734,-s*21,11,-6)
                    lock(k,s*3.742,28.569,3.482,2.961,1.918,2.858,s*16,23,9)
                    lock(k,s*2.582,27.167,3.394,2.651,1.711,2.619,-s*12,18,-11)
    else:
        for i in range(5):
            x=(i-2)*1.274
            lock(k,part*x,31.27+.133*x,-3.478+.105*x*x,
                 1.548,2.741-i*.129,1.872,-part*(11+8*i),-12*part)
        for s in S:
            lock(k,s*w*.548,29.357,.063,1.426,3.611,2.361,-11*s)
            lock(k,s*w*.417,28.297,2.449,1.824,2.916,2.989,s*26)
    if f.alt and j!=SAILOR:
        lock(k,-1.137*part,30.728,-3.889,1.387,2.043,.963,-31*part)
        lock(k,2.107*part,30.756,-3.752,1.162,2.592,.887,31*part)
    if j==SMITH:
        if street_cut(f,SMITH):
            # Lift the knot clear of the peen, with a leather band
            # behind the crown where the hair gathers.
            lock(k,2.389,32.817,2.717,3.387,2.277,3.473,-16,-11)
            knot(p,3.019,35.047,2.217,1.488)
        elif f.first:knot(p,3.877,33.578,2.792,1.672)
        else:knot(p,2.874,32.557,2.793,1.659)
    if j==BANKER or j==MARKET:
        knot(p,1.369,27.878,5.198,1.847)
        for n in range(4):
            coil(k,3.797+.667*n,25.671+.793*n,4.58,1.442,16+n*9)
    if f.girl and j not in (MASON,HERALD):
        for s in (S if f.alt else [1]):
            name='braid'+str(1+s)
            if j==WATCH:
                # Let the braid pass over the right pauldron. Its tie
                # should fall beside the tower badge as she looks out.
                plait(p,name,(s*3.831,27.247,-1.288),(s*7.467,20.088,-3.672),.969,'gear')
            elif j==SAILOR and f.v in (1,3):
                plait(p,name,(s*3.526,27.429,-1.141),(s*4.143,19.611,-4.754),
                      1.142,'ruby' if f.v==1 else G)
            elif j in (HERB,DESK,SCHOLAR,TAILOR,BANKER):
                plait(p,name,(s*3.149,28.459,2.7),(s*4.21,24.016,4.414),.981,F)
            else:plait(p,name,(s*3.237,28.479,2.566),(s*4.278,19.357,4.832),1.153,F)


def whiskers(p,f,w):
    i=f.job
    q=p.head
    if i==TAILOR:
        cut(q,K,R(25.159,.993,.827,.213,.096,-2.469),
                R(25.714,1.353,.673,.163,.066,-2.785))
        q.box(K,.134,25.697,-3.067,.341,.394,.279,rz=-4)
        return
    if f.v==2 and i not in (MASTER,CLERIC,SAILOR,SMITH):
        lock(q,-.174,25.802,-3.252,1.814,.597,1.211,6)
        lock(q,.21,26.034,-3.421,.395,.536,.814,-4)
        return
    if i not in (MASTER,SMITH,SAILOR,CLERIC,WATCH):return
    if i==SAILOR and f.v==2:
        for s in S:
            lock(q,s*1.134,27.347,-3.941,.782,2.446,1.17,s*76)
            lock(q,s*2.279,27.311,-3.987,.667,1.388,1.003,-s*46)
            lock(q,s*2.647,27.818,-3.871,.724,.961,.874,-s*19)
        return
    if street_cut(f,SMITH):
        # Bare chin framed by two heavy golden hanks. The moustache
        # rises away from the corners, leaving the whole grin exposed.
        for s in S:
            lock(q,s*3.471,27.284,-2.095,1.439,3.624,2.111,-s*13)
            lock(q,s*2.979,26.219,-2.914,1.217,2.661,1.691,s*23)
            lock(q,s*2.537,25.377,-3.217,1.306,1.896,1.251,s*31)
            lock(q,s*1.806,27.537,-3.612,.492,1.543,.746,s*67)
            lock(q,s*2.181,27.303,-3.468,.581,1.199,.759,s*57)
            braid='beard_'+str(1+s)
            y=22.903+s*.293
            a=q.joint(braid,s*2.691,26.119,-3.344)
            # Three folded cords above the metal clasp, a single tuft
            # below. Keep the shirt opening visible between the hanks.
            for n in range(3):
                lock(a,s*(2.651+.131*n),26.044-.961*n,-3.567-.468*n,
                     1.731,1.619,1.893,s*(18 if n%2 else -12),6*s)
                lock(a,s*(2.901-.108*n),25.629-.881*n,-4.073-.437*n,
                     1.253,1.397,1.181,s*(-24 if n%2 else 31),-7*s)
            bevel(a,'gear',s*2.798,y,-4.986,1.998,1.022,2.294,.24,rz=-9*s)
            bevel(a,'links',s*2.816,y+.278,-5.051,2.017,.197,2.322,.25,rz=-9*s)
            lock(a,s*2.927,y-1.233,-5.369,1.619,1.642,1.845,s*21)
            p.motion.append((braid,(3.471,2.81,3.922),.307+s*.11))
        lock(q,.017,25.457,-3.047,1.464,.723,.972,9)
        return
    if i in (MASTER,CLERIC):
        winter_beard(p,f,w)
        return
    chin={SMITH:25.271,SAILOR:23.674,WATCH:24.889}[i]
    if i==SAILOR and f.first:chin-=.484
    if f.alt:chin+=.193 if i==SMITH else .694
    for s in S:
        lock(q,s*w*.461,27.199,-1.967,1.393,3.839,2.519,-s*8)
        lock(q,s*w*.359,26.439,-2.617,1.788,2.43,2.153,s*19)
        if i!=SMITH:
            lock(q,s*1.481,27.386,-3.827,.648,3.057,1.167,s*75)
            lock(q,s*2.276,26.696,-3.937,.633,1.666,1.164,s*29)
    high=25.793
    cut(q,K,R(chin,w*.729,4.013,.912,0,-2.031),R(high,w*1.13,4.994,1.193,0,-1.739),north='curl')
    for n in range(6):
        x=(n-2.5)*w*.156
        y=chin+.157*x*x
        length=max(.733,high-y+.242)
        lock(q,x,y+length*.474,-3.889+.074*x*x,w*.209,length,2.072,x*4)
    if i==SMITH:
        for s in S:
            # The open space between the two bound braids extends all
            # the way down from the jawline over the shirt opening.
            lock(q,s*1.834,27.463,-3.757,.541,1.891,.673,s*72)
            plait(p,'beard_'+str(1+s),(s*2.792,26.099,-3.097),
                  (s*3.261,21.847+s*.383,-4.771),1.093 if f.first else .932,'gear')


def winter_beard(p,f,w):
    q=p.head
    master=f.job==MASTER
    chin=(23.471 if master else 21.647)+.621*f.alt
    for s in S:
        lock(q,s*w*.467,27.198,-1.964,1.271,3.651,2.021,-s*4)
        lock(q,s*w*.397,26.122,-2.861,1.992,2.194,2.178,s*12)
        # The moustache parts directly beneath the nose, turning out
        # over the cheek. Keep the corners of the mouth visible below it.
        strip(q,K,(s*.034,27.583,-4.069),(s*1.407,27.339,-4.159),
              .642,.967,end=(.786,1.173))
        strip(q,K,(s*1.368,27.372,-4.133),(s*2.431,26.782,-4.082),
              .843,1.219,end=(.737,.931))
        strip(q,K,(s*2.324,26.788,-4.138),(s*2.944,26.632,-3.978),
              .814,1.014,end=(.428,.657))
    if not master and f.first:
        # The two outer fans stop at the hollow below each cheek.
        # The locks down the middle extend in front of the amice.
        bands(q,K,R(22.051,2.029,2.357,.594,0,-3.418),
              R(23.461,4.694,3.941,1.117,0,-2.814),
              R(25.439,7.017,4.574,1.279,0,-2.243),
              R(26.341,6.282,4.622,1.148,0,-2.019),north='curl')
        for n in range(-3,4):
            x=n*.979
            y=(21.261,21.888,23.002,23.912)[abs(n)]+(.231 if n>0 else 0)
            z=-5.138+.158*x*x
            bands(q,K,R(y,.781,1.141,.189,x*.821,z+.336),
                  R(y+.629,1.094,1.393,.271,x*.941,z),
                  R(25.277,1.25,1.462,.344,x*1.037,z+.127),
                  R(26.312-.036*x*x,1.191,1.288,.313,x*.937,z+.692),north='curl')
        return
    # A deep, rounded beard in staggered sections. Shorter layers on
    # the sides make the cleric’s chin read in profile below the circlet.
    bands(q,K,R(chin,w*.397,3.016,.719,0,-2.683),
          R(chin+.773,w*.846,4.069,.986,0,-2.468),
          R(25.622,w*1.114,4.731,1.051,0,-2.136),
          R(26.423,w*.934,4.647,1.127,0,-1.948),north='curl')
    for n in range(-3,4):
        x=n*w*.136
        y=chin+(.113 if master else .143)*x*x+.169*abs(n%2)
        top=26.388-.053*x*x
        mid=top+(y-top)*.36
        bands(q,K,R(y,1.023,1.459,.263,x*.914,-4.357+.119*x*x),
              R(mid,1.469,1.767,.318,x*1.055,-4.291+.103*x*x),
              R(top,1.417,1.524,.263,x*.907,-3.897+.068*x*x),north='curl')
    if master and f.first:
        # The seal keeper's chin is split by a short, bound tail. Drop
        # its ends in front of the coat instead of making a flat bib.
        tie=q.joint('knot',0,24.041,-4.336)
        bands(tie,K,R(19.394,1.272,1.372,.384,0,-5.451),
              R(20.526,2.347,2.368,.523,0,-5.269),
              R(21.487,1.798,2.011,.464,0,-5.042),
              R(22.998,3.035,2.537,.687,0,-4.692),
              R(24.321,2.868,2.631,.709,0,-4.073),north='curl')
        for s in S:
            lock(tie,s*.674,20.412+s*.122,-5.479,1.057,1.821,1.694,s*6)
            lock(tie,s*.889,23.211,-5.371,1.298,2.148,1.731,-s*17)
        bevel(tie,G,0,21.652,-4.991,2.221,.691,2.456,.217,rz=6)
        bevel(tie,'marigold',0,21.582,-4.987,2.294,.254,2.544,.235,rz=6)
        p.motion.append(('knot',(3.193,2.314,3.067),.307))
    elif master and not f.alt:
        tie=q.joint('knot',0,24.041,-4.336)
        bands(tie,K,R(19.191,1.727,1.913,.417,0,-5.111),
              R(20.312,2.724,2.695,.613,0,-5.041),
              R(21.613,1.913,2.047,.442,0,-4.916),
              R(23.248,3.284,3.317,.722,0,-4.614),
              R(24.461,2.814,2.881,.669,0,-4.039),north='curl')
        for s in S:
            lock(tie,s*.817,20.076,-5.481,1.249,1.751,1.912,-s*5)
        bevel(tie,G,0,21.469,-4.973,2.502,.782,2.576,.207,rz=4)
        bevel(tie,'marigold',0,21.378,-4.953,2.597,.277,2.691,.214,rz=4)
        p.motion.append(('knot',(3.193,2.314,3.067),.307))
