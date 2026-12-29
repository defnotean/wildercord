"""Check the three rest poses on the actual school shells."""
from math import dist, hypot
from unittest import TestCase

if __package__:
    from .test_sect_court_silk import CourtPose, actions, bottom, corners, model, transform
else:
    from test_sect_court_silk import CourtPose, actions, bottom, corners, model, transform


def marks(bones, part):
    return tuple(corners(bones[part], bones[part]['pivot']))


class WristTest(TestCase):
    def test_two_different_trainers_stay_outside_the_trouser_legs_and_boots(self):
        for role in ('sprinter', 'wanderer'):
            bones = model(role)
            pose = CourtPose(bones, actions(role)['at_ease'])
            trainer = marks(bones, 'kit_waster')
            blade = [v for v in trainer if v[1] > 1.9]
            tip = (0, max(v[1] for v in trainer), 0)
            trousers = marks(bones, 'leg_right')
            shin = marks(bones, 'shin_right')
            boot = marks(bones, 'foot_right')
            for j in range(65):
                at = pose.at(j/64)
                x, y, z = at('kit_waster', tip)
                low = bottom(at, 'kit_waster', trainer)
                outside = min(at('kit_waster', v)[0] for v in blade)
                self.assertGreater(outside, max(at('leg_right', v)[0] for v in trousers))
                self.assertGreater(outside, max(at('shin_right', v)[0] for v in shin))
                if role == 'sprinter':
                    self.assertGreater(x, 12)
                    self.assertLess(z, -5)
                    self.assertGreater(low, .89)
                    self.assertLess(y, 2.1)
                    self.assertGreater(outside, max(at('foot_right', v)[0] for v in boot))
                else:
                    # The traveller angles the short trainer back over the
                    # hip. Its near tip clears the boot even in profile.
                    self.assertLess(x, 9)
                    self.assertGreater(z, 5)
                    self.assertLess(y, 6)
                    self.assertGreater(low, max(at('foot_right', v)[1] for v in boot))

    def test_votary_keeps_the_fists_low_and_the_right_elbow_out(self):
        bones = model('votary')
        pose = CourtPose(bones, actions('votary')['at_ease'])
        for j in range(49):
            at = pose.at(j/48)
            right, left = at('hand_right'), at('hand_left')
            elbow = at('fore_right')
            self.assertGreater(right[0]-left[0], 13.25)
            self.assertGreater(elbow[0], right[0]+.19)
            self.assertGreater(right[0], at('foot_right')[0]+1.5)
            self.assertLess(right[1], at('body')[1]+.2)
            self.assertLess(left[1], at('body')[1]+.9)

    def test_votary_eyelids_cover_the_higher_eyes_at_vigil(self):
        bones = model('votary')
        eye = marks(bones, 'still_eyes')
        blink = marks(bones, 'blink')
        vigil = CourtPose(bones, actions('votary')['vigil'])
        for j in range(17):
            at = vigil.at(j/16)
            local = transform(at, 'still_eyes', (0, 0, 0))
            lid = [local(at('blink', v)) for v in blink]
            for axis in (0, 1):
                self.assertLess(min(v[axis] for v in lid), min(v[axis] for v in eye))
                self.assertGreater(max(v[axis] for v in lid), max(v[axis] for v in eye))
            self.assertLess(min(v[2] for v in lid), min(v[2] for v in eye))

    def test_wooden_blades_keep_their_full_diagonal_and_span_during_wrist_motion(self):
        # Include the bevel, the active wrist track and the swaying torso.
        # A backwards blade must stand off the leg and keep its depth.
        for role, length, diagonal in (('novice', 14, 6.9), ('sprinter', 13.956, 5.9),
                                       ('runner', 18.231, 16.9), ('wanderer', 11.296, 8.2)):
            with self.subTest(role=role):
                bones = model(role)
                pose = CourtPose(bones, actions(role)['at_ease'])
                blade = marks(bones, 'kit_waster')
                for frame in range(193):
                    at = pose.at(frame/192)
                    x, y, z = at('kit_waster')
                    points = [at('kit_waster', v) for v in blade]
                    self.assertGreater(min(b for a, b, c in points), .25)
                    self.assertGreater(max(abs(a-x) for a, b, c in points), 5)
                    self.assertGreater(max(hypot(a-x, c-z) for a, b, c in points), diagonal)
                    self.assertAlmostEqual(max(dist((x, y, z), p) for p in points), length, delta=.003)
