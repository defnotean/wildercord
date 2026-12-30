# Checking Sword Master trials

Each trial runs on a private native client with scripted Survival challengers. The local player joins the roster check and observes the scored bouts. Keep the receipts together by revision and suite. The world, characters and attacks run on the integrated server. These checks measure specific inputs and do not estimate human win rates.

## Measuring actual losses in the long duels

`tools/master_endurance.py` takes an output directory and the two full-health receipts for one strategy. Keep early and final-edge timings in different directories. It writes the summary and, when both receipts have damage diagnostics, `Endurance-contacts.tsv`. A contact row is a call to the damage hook. The columns record whether that call was accepted, the force before and after armour and enchantments, and the combined change to health and absorption. A rejected pass can be a genuine shield defence or immunity window. An overkill can have greater post-armour force than the remaining health. Compare the recorded loss before calling something a one-hit kill.

On `3ede9446`, the early response scored no wins, fifteen deaths and one timeout. The final-edge response scored nine wins, five deaths and two timeouts. Across 1,405 calls, no individual pass removed 36 points. The largest combined loss on one pass was 28.07. These trials measure two responses in a single equipment set with one client observing scripted challengers. They leave circling, repeated evasion, healing and other equipment sets to separate tests.

## Start with the roster

Run `master-bells` on the candidate. In the server log there must be a pair of `BELLS` lines for each case. The local challenger has Form and the visiting player is a simulated Sovereign. The visitor watches, arrives too late to join, signs up then leaves or dies, or withdraws during preparation.

| Case | Players present after the change | Locked size | Threat | Maximum HP | Damage from a base 20 hit before armour |
|---|---|---|---|---|---|
| ALONE, WATCH, LATE, WITHDRAW | 1 | 1 | 12 | 4,840 | 32 |
| LEAVE, DIE | 1 | 2 | 15 | 8,525 | 35 |

Present counts active enrolled players. A spectator or a stronger onlooker must never raise threat. A challenger who leaves during combat must never lower it. The damage column checks the tempering calculation separately from a hit.

Before leaving, the second challenger takes one controlled projection in Protection IV netherite. Read both `MASTER_PLATE` lines in this order.

| Pass | Compare against |
|---|---|
| armour | Vanilla armour and toughness at that pass's input |
| protection | Vanilla protection points at that pass's input |

Each pass restores 45% of what the defence would have stopped. The 40% general boss minimum is already covered. `actual` should equal `single` each time. `stacked` shows the former 67% calculation for comparison. The same master hitting with a different source or striking another player must never borrow this cut's claim. These readings test the damage path only. The projection is supplied directly and provides no evidence of blade contact.

## Collect the seven approaches

Run the following eight small suites on one revision. Each runs two schools, eight separate lanes per school and up to 1,080 server ticks per round. The ordinary trials have a 20 HP challenger with Sovereign Gale, Protection IV netherite, a Sharpness V sword, shield, Power V bow and arrows. Each solo master should start with 5,500 HP under this loadout.

| Suite | Schools |
|---|---|
| outcomes-ember | Ember, Gale |
| outcomes-stone | Stone, Rime |
| outcomes-thunder | Thunder, Verdant |
| outcomes-hollow | Hollow, Starlit |
| outcomes-hourglass | Hourglass, Crimson |
| outcomes-tide | Tide, Iron |
| outcomes-dune | Dune, Echo |
| outcomes-dawn | Dawn, Venom |

`CIRCLE` circles, `STEP` attempts repeated Aura Steps, `YIELD` backs away, `HUG` closes and swings, `SHIELD` holds a shield, `BOW` kites and fires real arrows, and `READ` times an alternating dodge and a charged return. Keep the same loadout and revision in all eight receipts. Each command below takes the receipt directory containing `result.json`, `manifest.json` and `native.log`.

~~~powershell
python tools/master_outcomes.py review/pair $EmberReceipt --partial
python tools/master_outcomes.py review/all $EmberReceipt $StoneReceipt $ThunderReceipt $HollowReceipt $HourglassReceipt $TideReceipt $DuneReceipt $DawnReceipt
python tools/master_outcomes.py review/delta $NewEmber $NewStone --earlier $OldEmber --earlier $OldStone --partial
python tools/master_outcomes.py review/controls --controls $OldSevenReads $NewSevenReads
python tools/master_outcomes.py review/diagnostics --inspect-starts $UnequalReceipt
~~~

`--partial` accepts a smaller set of whole pairs. A comparison still requires the same schools, loadout, protocol and starting health, on two different revisions. `--controls` keeps the separate 512 HP Seven Reads data in its own tables. `--inspect-starts` checks the original server events in one receipt, even if maximum health varied across lanes. It writes a diagnostic only. The normal comparison rejects those unequal starts.

## Read the outcomes

Read `Master-outcomes.md` together with `Master-trial-events.jsonl` for individual warning, health and recovery ticks. One clear needs a recorded school victory. Surviving to the time limit does not establish a win. The clean opening count excludes responses that cost health before the first charged opportunity in reach. Timing correlations are reported separately from direct contact.

Use `Master-openings.tsv` for the timing of each visible recovery. A clean attacking reply needs a damaging sword swing in that recovery with no health loss since the master declared the move. The challenger must stay unhurt for twelve more ticks or earn the clear sooner. A short observation at timeout remains censored. A later death can end an otherwise well-timed attempt. An opening's close tick is excluded. The first loss field can include a later exchange and is blank if no loss followed the declaration.

Use `Master-endings.tsv` for the first health decrease and how much damage remained on the master when each attempt ended. Several simultaneous hits can combine into one HP sample. A first lethal decrease does not prove a single source. HP restored covers all observed gains, including any school-specific healing. These tables contain the seven full starts only. A paired comparison also writes `Master-matched-health.tsv` with the earlier and later figures alongside one another.

The independent `FINISH` lane starts each master at 6 HP once and leaves regeneration enabled. Protocol 1 used the same stepping routine as `READ`. Protocol 2 stays close behind a real shield, lowers it at recovery and waits at least two ticks into the opening before a return. A late block, a poor angle or a delay can still lose this exchange. Only this lane changed protocol. Its rows stay outside the seven full-health comparisons, even when their two revisions used different finishing routines.

For a full-health duel with a supplied endgame kit, run `duels-first` and `duels-final` on the same revision. Then use `python tools/master_endurance.py review/duels $FirstEight $FinalEight`. Keep those outcomes separate from the seven approaches and the short finishing exercise.

### Two timings with the same gear

Run `guard-first` and `guard-final` on the same candidate as the two `duels` suites. All four use the same unmodified health pool, armour, Aura school, weapon, arena dimensions, initial effects, movement policy, contact rules, attack delay and time limit. The order in the name refers to which eight schools are present. The two `guard` runs save the Aura tap for the last displayed edge of a named sequence. Both respond to an ordinary cut in the same way. A held shield can still lose to a change of direction.

~~~powershell
python tools/master_endurance.py review/early $DuelFirst $DuelFinal
python tools/master_endurance.py review/late $GuardFirst $GuardFinal
~~~

Each variable is the directory containing the corresponding native receipt. Check the reported candidate, school, strategy and equipment first. Compare `Endurance.tsv` for per-school outcome, time, phases, catches, damaging returns, attack count, repeated declarations and escapes. The per-swing table includes tick, opening, distance, charge, damage endpoints and return rank. A legal return spends an earlier catch, at most 42 ticks old. Returning successfully again within 145 ticks can increase rank to three. A wound or interruption can break the chain. The report rejects a missing catch, duplicated spend, free rank, fake damage, mixed strategies or mixed revisions. Older event logs leave the return field blank.

A single success demonstrates a possible win with that loadout. Neither one run per strategy nor an aggregate across different schools estimates player win rates. Keep player recordings, these simulated challengers and the short finishing exercise separate.

### Optional paired launch

`outcomes-tide-dune` runs the complete Tide and Iron class followed by the complete Dune and Echo class. They share JVM startup. Each class creates a fresh integrated server, runs the same sixteen lanes, closes its server and checks that the server thread stopped, the actors were removed, the rig setting and client options were restored, and the close handshake completed once.

Use the one grouped receipt in place of both `outcomes-tide` and `outcomes-dune`. For a focused report run `python tools/master_outcomes.py review/coast $GroupReceipt --partial`. For the full report pass that receipt alongside Ember, Stone, Thunder, Hollow, Hourglass and Dawn. The receipt remains one launch. A missing close, mixed revision, failed second class or repeated school invalidates the grouped result. Run the original suites independently when isolating a problem or collecting independent process timings.
