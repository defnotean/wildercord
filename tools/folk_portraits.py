"""Tailoring of the sixteen public occupations, in CityDress order.

The civil clothes and window workers share a new set of elbow, hip and
ankle lengths. In each occupation the four cuts keep one grip position
so another tool, a visible swing and the server's strike all agree.
"""
from folk_art import Person, SWATCH
from folk_city import A,F,K,E
from folk_windows import WOOL
from folk_window_cut import frame

(DESK,MASTER,SMITH,HERB,BAKER,TAILOR,SAILOR,SCHOLAR,
 BANKER,HERALD,MASON,CLERIC,WATCH,SWEEP,MARKET,NOBLE) = range(16)

# The first style in the civic register. The others have their own
# partings, cut, layers and resting gestures, with the same trade duties.
FIRST=(1,0,0,1,1,0,0,1,1,0,1,0,1,0,1,0)
# Centre of the right shoulder from the spine, in model units.
SHOULDER=(4.38,6.61,6.78,4.11,5.72,3.78,6.19,3.86,
          4.69,4.51,4.09,4.40,5.31,3.61,5.15,4.08)
# Chest, waist, hips, chest and waist depths, band height, neck, sleeve and palm.
MEASUREMENTS=(
    (7.846,6.054,7.461,5.028,4.244,16.43,2.336,2.178,1.041),
    (12.36,11.51,12.68,7.863,7.427,16.884,3.909,3.254,1.361),
    (12.62,11.41,11.98,7.911,7.257,16.17,3.601,3.814,1.341),
    (7.411,5.937,7.219,4.711,4.221,15.417,2.281,2.094,.984),
    (10.39,9.613,10.97,7.246,6.628,15.692,3.261,3.181,1.137),
    (6.827,5.672,6.294,4.264,3.897,16.882,2.222,1.882,.932),
    (11.82,11.06,11.21,7.679,7.043,15.797,3.471,3.516,1.253),
    (7.137,5.886,6.935,4.473,3.961,16.126,2.219,2.039,.977),
    (8.718,7.148,8.527,5.017,4.71,15.783,2.593,2.371,1.036),
    (8.056,6.332,7.284,4.967,4.487,16.844,2.483,2.179,1.051),
    (7.114,5.487,6.937,4.484,4.116,16.941,1.917,1.949,.963),
    (7.941,6.871,7.987,5.35,4.915,15.742,2.736,2.089,1.084),
    (9.697,7.431,8.588,6.263,5.241,16.225,2.794,2.798,1.188),
    (6.553,5.557,6.114,4.233,3.709,15.823,2.007,1.831,.967),
    (9.452,8.377,9.597,6.356,5.812,15.957,2.897,2.681,1.132),
    (7.189,5.453,6.429,4.374,3.769,17.089,1.843,1.903,.966),
)
DYES={
    **WOOL,
    'porphyry':'342739 5c505a 86737a a18b8b d7b8a7',
    'pumice':'4e4147 67545b 987f86 c7ada6 f4e2d7',
    'tuff':'2c2131 51434e 6d5c69 887681 b6a5a3',
    'chamomile':'77431c a8781d d09f31 f7d25f ffe9a2',
    'yarrow':'402b22 64501b 9d8229 d2b644 f6d76e',
    'chervil':'122326 27442a 537039 93aa51 d6d25c',
    'lilac':'41243c 74376c aa55aa da80d7 f9c9fe',
    'blown':'556679 888398 c0b8bc e6dcc9 fffad9',
    'claypestle':'523539 89564f bc8474 e5ad91 ffdcc1',
    'river_ink':'15142e 28244b 34375c 48547d 7679a0',
    'umber_curl':'361725 75302a ae4c30 d9764a ffb67b',
    'deep':'111126 1c1c35 292b4a 3c426a 596491',
    'quiet':'242030 363245 4a4958 757185 a493a9',
    'vintage':'875d4b ca926b e8ba93 ffdeae fff2d7',
    'asea':'143232 295153 3f7f7b 7bc7b0 c8ebc7',
    'horology':'0c1f28 132934 1c3b44 2a5051 4c7575',
    'sable_ink':'1a1922 24202e 312e40 464159 625f76',
    'coalcake':'170e15 382520 5e382a 844f39 a66b3f',
    'lute':'27162a 462e39 6c4447 a06559 d7956b',
    'slub':'52321e 824922 b3702e e29a49 f6c26b',
    'briar':'1e2418 343720 474d28 626933 889345',
    'thorn':'22240e 494d16 69711e 9da628 d5cf40',
    'sorrel':'2c1117 57231c 843320 b94e26 fc8c46',
    'plaster':'56434e 806964 ae9480 dabc9c fbe7cf',
    'mallet':'211a25 352735 524143 836962 b8997a',
    'bellmetal':'723818 b66418 e09b2c f8c65a fff0ab',
    'palace':'211338 352342 4d2549 753961 975595',
    'dustwhite':'9b7066 c99481 eab896 f8d7b4 fff3d5',
    'seam':'170d20 291522 482330 713036 ae4c47',
    'kiln':'2f171d 492724 713724 a9552e e48932',
    'morning':'142239 233665 344989 566cb4 7e91c3',
    'saffronred':'48101b 89252a bf3e27 dc5437 fe7a56',
    'oilskin':'27232c 393837 504d41 686652 928670',
    'verdigris':'191f1e 253327 344e32 60704a 8c9c74',
    'dawn':'35212a 724129 b96e32 e3a046 fcd98e',
    'pumpkin':'451e17 8b3d14 ca7319 e89922 f7bc53',
    'cream':'875947 c08765 e1b698 f6d6b8 fff2da',
    'winter':'96796e cbb3a6 eddcd1 f8ede2 fffff3',
    'powder':'85696a c09c94 dbc8bf f2e6dc fff7ec',
    'pique':'aa7e72 cdad9b e9d5bf fbe9d3 fff9e9',
    'willow':'5d3326 804326 af6032 c88342 f4b962',
    'crust':'81421e b76b30 dd8f41 f6b55b ffc276',
    'crumb':'b46731 d99549 f6b562 ffce88 ffedbb',
    'shears':'615863 897887 aa999d d6c7c3 f8ebd9',
    'rush':'8a4a21 bb7530 eca752 ffcf73 ffe799',
    'shingle':'343132 565248 736e5e 999487 c7c1b4',
    'gull':'43445b 6a6a83 848aab bec0cf f1eadd',
    'haircoal':'120e17 20161f 2b1c23 403037 6c4748',
    'heather':'2c1c43 492c70 714096 ac67cf ec9cfe',
    'aubergine':'271320 481c31 692841 8c4052 b05764',
    'amaranth':'1b1117 331823 502631 743c44 9d5f60',
    'olive':'24201a 393120 544a31 796644 ac8855',
    'marl':'291c1d 4e3727 725039 a7784f c79b6c',
    'ginger':'3c1712 713018 a95022 d68043 f0c07b',
    'gear':'191621 352a31 534548 876f6b b4a198',
    'links':'30262a 4f3d42 685956 907977 b19d91',
    'light':'78411a ac6023 e59c33 ffcd58 fff2ad',
    'frost':'481f47 694374 9158ad c97cdc fec5e8',
}
# Hair, outer fabric and turned edge of the foremost outfit.
LIVERY=(
    ('umber_curl','river_ink','deep'), ('winter','deep','river_ink'),
    ('honey','saddle','suede'), ('raven','thorn','briar'),
    ('sorrel','cream','indigo'), ('amaranth','aubergine','seam'),
    ('copper','oilskin','indigo'), ('haircoal','deep','indigo'),
    ('haircoal','verdigris','briar'), ('bark','carmine','berryred'),
    ('sorrel','saddle','indigo'), ('winter','cream','asea'),
    ('bark','morning','indigo'), ('ginger','olive','marl'),
    ('haircoal','pumpkin','indigo'), ('powder','palace','seam'),
)


class Cut:
    def __init__(self, i, v):
        self.job=i
        self.v=v
        self.girl=v%2
        self.first=v==FIRST[i]
        self.alt=v>=2
        self.shoulder=SHOULDER[i]
        self.stocky=i in (MASTER,SMITH,SAILOR,BAKER,MARKET)
        self.senior=i in (MASTER,CLERIC,NOBLE)
        (self.chest,self.waist,self.hip,self.deep,self.depth,self.band,
         self.neck,self.sleeve,self.palm)=MEASUREMENTS[i]
        if not self.first:
            # Change the cut of the coat, leaving the shoulder bearing
            # unchanged for live solved actions and all carried objects.
            self.chest *= (.991,.97,1.023,.941)[v]
            self.waist *= (.99,.947,1.061,.964)[v]
            self.hip *= (1.013,1.059,.963,1.039)[v]
        if i==SAILOR and v:
            self.shoulder=(6.19,4.53,4.81,4.61)[v]
            self.chest,self.waist,self.hip,self.deep,self.depth=(
                (8.291,6.623,7.966,5.178,4.473),
                (8.762,7.934,8.607,5.917,5.191),
                (8.593,7.128,8.341,5.016,4.537))[v-1]
            self.sleeve,self.palm=2.474,1.012


class Citizen(Person):
    def bend_knees(self):
        # Journey clips also request knees for older street rigs.
        if 'shin_right' not in self.rig.joints:
            super().bend_knees()


def figure(name,i,v,swatches,*,rain=False,workshop=None,stage=0):
    cloth=Cut(i,v)
    shades=LIVERY[i]
    if rain:
        assert i==SAILOR and v==0
        name+='_rain'
        shades=(shades[0],'gear','asea')
    if i==SAILOR and v:
        shades=(('haircoal','saffronred','lapis'),('powder','deep','goldfoil'),
                ('haircoal','breadcloth','indigo'))[v-1]
    for mat,colour in zip((K,A,F),shades):
        shift,dyes=swatches[mat]
        if mat!=K or v<2 or i==SAILOR:
            ref=DYES.get(colour,SWATCH.get(colour))
            assert ref is not None,colour
            dyes=tuple(dict.fromkeys((ref,*dyes[1:],dyes[0])))[:4]
        swatches[mat]=(shift,dyes)
    assert all(len(set(ramps))==4 for _,ramps in swatches.values()),(i,v)
    if workshop:
        from folk_workshop import prepare
        prepare(cloth,swatches,workshop)
        name+='_'+workshop
    role='city_'+name+('_'+str(v) if v else '')
    stage_dyes={}
    if stage:
        from folk_masques import measure, PAINT
        measure(cloth,stage,swatches)
        role='city_masque_'+str(stage)
        stage_dyes=PAINT
    p=Citizen(role,3,K,A,'linen','suede',bald=True,eye=E,
              dyes={**DYES,**stage_dyes,**{k:m[1][0] for k,m in swatches.items()}})
    p.swatches=swatches
    p.trade=i
    p.fold=p.cut=v
    p.fit=cloth
    frame(p,cloth)
    from folk_street_heads import portrait
    from folk_street_basics import body
    portrait(p,cloth)
    if stage:
        from folk_masques import dress
        dress(p,cloth)
        return p
    body(p,cloth)
    if i<=HERB:
        from folk_street_guild import guild
        guild(p,cloth)
    elif i==SAILOR:
        from folk_street_wharf import wharf
        wharf(p,cloth,rain=rain)
    elif i<=BANKER:
        from folk_street_stalls import stalls
        stalls(p,cloth)
    elif i<=WATCH:
        from folk_street_tower import tower
        tower(p,cloth)
    elif workshop:
        from folk_workshop import clothes
        clothes(p,cloth,workshop)
    else:
        from folk_street_road import road
        road(p,cloth)
    return p


def close_stitches(p):
    # Keep each chamfer on fingers, embroidery and basket stitching in
    # close views. Beyond 24 blocks the existing renderer skips fine_
    # parts. Keep the flowers and the pilot's coiled ropes at all ranges.
    candidates={'body','fore_right','fore_left','hem','work_apron',
                'static_fingers_right','static_fingers_left','cradle',
                'wrapped_right','wrapped_left','basket_right','basket_left',
                'loaves','apples','bucket_hold','goose','eagle_rest'}
    if p.trade not in (HERB,SAILOR):candidates.add('pack')
    for name,joint in tuple(p.rig.joints.items()):
        if name not in candidates:continue
        trim=[]
        main=[]
        for box in joint.boxes:
            x,y,z=box['size']
            if ('wildercord_sections' in box and max(x,y,z)<2.05
                    and x*y+x*z+y*z<4.91):
                trim.append(box)
            else:main.append(box)
        # The body already has its own fixed layer. For a moving part
        # reuse its exact pivot and avoid a new joint for sparse marks.
        if name=='body':detail=p.trim
        elif len(trim)>=8:detail=joint.joint('fine_stitch_'+name,*joint.point)
        else:continue
        detail.boxes.extend(trim)
        joint.boxes[:]=main


def refine(p,i,v):
    from folk_street_motion import fit
    assert (p.trade,p.fold)==(i,v)
    fit(p,p.fit)
    if hasattr(p.fit,'workshop'):
        from folk_workshop import fit_speech
        fit_speech(p)
    if i!=WATCH:close_stitches(p)
