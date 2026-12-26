"""Personal translations of the sixteen school forms. The time markers
also drive the live ribbon on the blade and the optional partner game.
A marker always falls at the end of an actual cutting motion."""
from folk_motion import hold
import json

# Ticks at an unhurried pace, release beats, hip, leading foot (x, z),
# wrist roll and clearance under the trailing foot. Each of the two
# pairs on the dais studies the other partner's answering beat.
DRILLS={
    'novice':      (117,(.48,),     .83, .6,2.3,-9, 14),
    'copyist':     (106,(.34,.68),  .68,-1.7,1.6,26, 8),
    'orchard':     (128,(.52,),    1.19,1.3,1.8,-16,9),
    'sprinter':    (86,(.31,.59),   .85,-.86,5.2,5,38),
    'votary':      (136,(.61,),     .43,.32,1.2,13,6),
    'runner':      (93,(.39,.71),  1.05,2.61,3.7,-22,32),
    'sleeper':     (144,(.53,),     1.1,-2.2,2.27,20,24),
    'dancer':      (101,(.35,.7),  1.31,3.52,2.1,31,49),
    'herbalist':   (112,(.45,),     .74,-2.6,2.4,-19,12),
    'wanderer':    (103,(.38,.72), 1.27,2.36,3.17,-34,21),
    'angler':      (121,(.55,),    1.07,-.93,2.72,8,11),
    'reader':      (110,(.41,.67), .51,-1.11,2.46,18,10),
    'intermediate':(94,(.38,),      .94,1.13,3.67,8,17),
    'inner':       (94,(.71,),     1.02,-1.58,3.96,21,23),
    'ringer':      (84,(.32,.55),  1.18,2.24,2.38,-24,33),
    'sentinel':    (84,(.745,),     .62,-.71,2.58,4,9),
}


# The release carries the student's own handwriting. Upper arm, elbow,
# elevation, out, reach, yaw of the point, roll, cant of the torso,
# weight dropped through the front leg. The school biases the plane of
# the entire action including the coil and the final follow-through.
LINES={
    'novice':       (68,19,-97, 13,  9,  6,-10,  5, .53), # cuts too deep
    'copyist':      (44,57,-51, 17, 24, 46, 17, -6, .45), # flick the brush
    'orchard':      (93,29,-31, 34, -6,-14,-26, -8,1.72), # lift from a squat
    'sprinter':     (77, 8,-73,  7, 14,  2,  4, 11,1.92), # full extension
    'votary':       (54,37,-89,  6, 36, -7,  2,  0, .08), # centreline
    'runner':       (65,22,-65, 71,  5,-49, 12,-15, .42), # passing sweep
    'sleeper':      (37,49,-93, 42,-14,-25,-36, 19,1.32), # slipping low
    'dancer':       (89,36,-28, 74, 39, 21, 61,-16,-.64), # suspended fan
    'herbalist':    (52,47,-60,  5, 43, 36,-24,  4, .69), # cross the basket
    'wanderer':     (91,14,-84, 29, 31, 58, -6, 18,1.58), # long backhand
    'angler':       (74,56,-14, 47, -4,-42, 17,  8, .22), # draw the line up
    'reader':       (61,16,-76, 13, -7,-21, 24, -6, .95), # narrow point
    'intermediate': (82, 9,-96, 36, 20, 21, 14, 13,1.37), # break a guard
    'inner':        (61,35,-36, 14, 11,-38,-26, -4, .38), # parry and lift
    'ringer':       (86,31,-89, 58, -7,-55,  9, -9, .74), # strike both bells
    'sentinel':     (49,41,-67,  3, 37, 11,-21,  1, .12), # stop and turn it
}


def release(who,cut,high,spread,lean,roll,beat,continuation):
    arm,elbow,slope,out,reach,yaw,bank,_,_=LINES[who]
    if beat:
        slope=-81 if who in ('reader','sprinter') else -77-slope*.48
        yaw=-yaw*.7
        out=18 if who in ('copyist','reader') else 41
        arm=78
        elbow=12
    a=1 if continuation else 0
    tilt=max(-136,min(18,slope+(cut+73)*.53+(a*(-16 if high else 19))))
    return hold(arm+.31*lean-a*9,elbow+4*a,tilt,reach=reach+8*a,
                out=out+.24*(spread-27)+4*a,turn=yaw+(cut+73)*.2+7*a,
                roll=bank+.14*roll-7*a)


def tutor(m,form,values):
    who=m.p.role
    tempo,beats,hip,side,step,roll,lift=DRILLS[who]
    start,cut,spread,twist,lean=values
    t=beats[0]
    a=m.work(4.8,'form_'+form)
    high=start>0
    twist*=hip
    # Six stations. These describe the trajectory of the steel in the
    # school. The path through the stations belongs to its wielder.
    ready=hold(19,46,-24,reach=14,out=13,roll=roll-8)
    take=hold(98 if high else 12,53 if high else 36,start,reach=11,out=spread,roll=roll)
    bank,drop=LINES[who][-2:]
    through=hold(63+lean*.24,18,cut-17 if high else cut+16,reach=27,out=16,roll=-22)
    catch=hold(38,65,-16,reach=42,out=19,roll=66)
    guard=hold(31,52,-29,reach=11,out=28,roll=-53)
    low=hold(9,21,-126,reach=6,out=34,roll=-34)
    point=hold(69,18,-86,reach=26,out=10,roll=-14)
    liftup=hold(83,61,16,reach=9,out=26,roll=-13)
    offer=hold(61,17,77,reach=41,out=17)
    brace=hold(29,64,72,reach=54,out=3,swing=22)
    fan=hold(-28,15,6,out=53)
    close=hold(21,66,89,reach=37)
    # Independently choreographed preparations, recoveries and off hands.
    if who=='novice': # tests the weight, almost drops the point
        r={.11:ready,.19:guard,.25:ready,.66:low,.79:hold(23,29,-74),.93:ready}
        l={.12:brace,.3:offer,.5:fan,.61:offer,.86:close}
    elif who=='copyist': # a dot and a long ink stroke
        r={.07:catch,.18:ready,.47:catch,.55:guard,.89:catch}
        l={.12:hold(22,73,72,reach=33),.305:offer,.39:close,.55:offer,.68:brace,.88:close}
    elif who=='orchard': # squat, raise both hands under the basket, heave
        r={.11:low,.24:hold(32,41,-60,reach=17),.35:liftup,.7:through,.91:low}
        l={.11:offer,.23:brace,.39:hold(84,49,47,reach=41),.52:offer,.86:close}
    elif who=='sprinter': # running lunge, short snap, skip back
        r={.07:low,.16:guard,.412:point,.448:catch,.71:point,.83:low}
        l={.12:offer,.25:hold(19,95,51,out=8),.31:fan,.44:offer,.58:fan,.72:brace}
    elif who=='votary': # planted, prayer guard and one committed cut
        r={.08:catch,.29:hold(28,77,1,reach=34),.44:catch,.756:through,.92:catch}
        l={.1:brace,.32:hold(32,82,23,reach=39),.49:brace,.63:offer,.84:brace}
    elif who=='runner': # rush to the side and turn through the second
        r={.1:ready,.21:low,.51:liftup,.578:catch,.88:guard}
        l={.15:fan,.28:close,.4:offer,.5:brace,.61:fan,.727:offer,.93:close}
    elif who=='sleeper': # wandering point, late save over the head
        r={.08:low,.21:hold(7,7,-151,out=23),.31:low,.366:catch,.69:point,.84:low}
        l={.13:hold(48,95,-6,reach=39),.3:close,.43:offer,.56:fan,.89:close}
    elif who=='dancer': # fan opposite the edge, back leg raised
        r={.06:catch,.172:liftup,.474:low,.52:guard,.87:liftup,.945:catch}
        l={.12:hold(122,22,15,out=61),.265:fan,.35:offer,.54:hold(137,21,48,out=52),.69:fan,.82:brace}
    elif who=='herbalist': # protect the basket at the hip, flick away
        r={.096:low,.27:catch,.58:guard,.71:hold(24,78,-17,out=24),.87:catch}
        l={.09:brace,.23:hold(17,91,94,reach=28),.41:brace,.58:hold(31,55,71,reach=33),.8:close}
    elif who=='wanderer': # draw behind the shoulder, turn the wrist past the ear
        r={.09:guard,.21:hold(-14,37,-137,out=32),.49:through,.58:liftup,.89:low}
        l={.1:fan,.21:offer,.4:brace,.55:offer,.72:fan,.88:brace}
    elif who=='angler': # cast, let out the line and haul it back in
        r={.08:ready,.241:liftup,.396:hold(78,43,34,out=28),.68:point,.79:catch,.89:ready}
        l={.1:close,.23:offer,.43:hold(51,52,54),.583:brace,.74:offer,.86:close}
    elif who=='reader': # defend book side, narrow thrust and sidestep
        r={.14:catch,.239:ready,.49:guard,.527:catch,.868:ready}
        l={.12:close,.32:brace,.41:hold(21,83,36,reach=31),.59:close,.76:brace}
    elif who=='intermediate':
        r={.07:guard,.167:ready,.527:through,.63:catch,.71:hold(48,61,-7,roll=57,reach=28),.83:guard}
        l={.13:close,.27:offer,.393:fan,.59:brace,.71:offer,.9:close}
    elif who=='inner':
        r={.09:low,.24:catch,.38:hold(41,59,-11,roll=68,reach=47),.42:catch,.533:guard,.855:through}
        l={.09:offer,.23:brace,.387:close,.52:offer,.61:fan,.72:brace,.91:offer}
    elif who=='ringer':
        r={.06:liftup,.148:guard,.39:catch,.67:guard,.745:catch,.81:hold(39,73,-12,roll=66),.91:low}
        l={.17:offer,.325:fan,.435:brace,.549:offer,.72:brace,.8:close,.931:fan}
    else: # sentinel gives ground twice before the reply
        r={.11:guard,.26:catch,.32:hold(34,61,-12,roll=71),.42:low,.52:guard,
           .551:hold(57,44,-23,roll=-63,reach=19),.6:liftup,.889:through}
        l={.13:brace,.31:offer,.46:brace,.55:close,.64:offer,.751:fan,.889:close}

    torso={}
    head={}
    legs={}
    heel={}
    move={}
    cloth={}
    drift={}
    for n,beat in enumerate(beats):
        flip=-1 if n else 1
        turn=flip*twist
        # Off the forward knee, down, across or up according to school.
        main=release(who,cut,high,spread,lean,roll,n,False)
        coil=take if n==0 else hold(37,66,cut+18,reach=8,out=spread,roll=roll+39)
        r[beat-.105]=coil
        r[beat-.083]=coil
        r[beat]=main
        r[beat+.048]=release(who,cut,high,spread,lean,roll,n,True)
        x=side*flip
        z=step*(1.04 if n else 1)
        shoulder=lean+(.6 if n else 0)
        torso.update({beat-.132:(5,turn*.88,-roll*.18),beat-.081:(7,turn,-8*flip),
                      beat-.032:(shoulder*.32,.38*turn,-2*flip),
                      beat:(shoulder,-turn*.49,bank*flip),beat+.035:(shoulder-2,-turn*.61,(bank+2)*flip),
                      beat+.098:(-6,-turn*.37,5*flip)})
        head.update({beat-.15:(1,-turn*.52,-5),beat-.079:(-2,-turn*.7,5),
                     beat:(-shoulder*.63,turn*.32,-6),beat+.085:(-1,turn*.4,3)})
        legs.update({beat-.117:(9,13,8),beat-.084:(15+3*z,22,7+3*x),beat-.047:(23,13,8+x),
                     beat:(16+z,10,8+x),beat+.087:(11,11,7)})
        heel.update({beat-.11:(-7,-12,-7),beat-.04:(-12,-19,-13),
                     beat+.016:(-13-lift,-28,-8-x),beat+.095:(-11,-19,-9)})
        move.update({beat-.122:(-x*.32,-.42,z*.24),beat-.076:(0,-.74,z*.11),
                     beat-.041:(x*.23,-.93,-z*.49),beat:(x,-drop-z*.22,-z),
                     beat+.065:(x*.87,-drop*.87,-z*.91),beat+.119:(x*.42,-.34,-z*.51)})
        cloth.update({beat-.127:(-6,0,3),beat:(-13-z,turn*.32,-6),beat+.086:(-6,turn*.25,2)})
        drift.update({beat-.083:(-2,-6,4),beat+.04:(-33-z*3,turn*.43,8),beat+.11:(-13,-13,-7)})
    if who in ('inner','sentinel'):
        move[.32 if who=='sentinel' else .38]=(side,-.81,1.74)
        torso[.32 if who=='sentinel' else .38]=(7,-14,11)
    if who=='sleeper':
        head[.22]=(-24,12,-21)
        torso[.24]=(-19,10,-9)
    if who=='dancer':
        torso[.506]=(7,59,-13)
        heel[.47]=(-38,11,-41)
    if who=='orchard':
        move[.19]=(.31,-2.52,.91)
        legs[.19]=(29,26,16)
    if who=='votary':head[.28]=(-14,1,0)
    m.arms(a,1,r)
    m.arms(a,-1,l)
    for node,keys in [('body',torso),('head',head),('leg_right',legs),('leg_left',heel),
                      ('root',move),('hem',cloth),('cape',drift),('fall',drift)]:
        if node in m.p.rig.joints:m.turn(a,node,keys,node=='root')
    m.soften(a)


def timing(g):
    (g.ASSETS/'rigs/disciple_forms.json').write_text(json.dumps(
        {k:{'period':row[0],'beats':row[1]} for k,row in DRILLS.items()},indent=2)+'\n',
        encoding='utf8',newline='\n')
