# Checking Sword Master trials

Each trial runs on a private native client with scripted Survival challengers. The local player observes. Keep the receipts together by revision and suite. The world, characters and attacks run on the integrated server. These checks measure specific inputs and do not estimate human win rates.

## Start with the roster

Run `master-bells` on the candidate. In the server log there must be a pair of `BELLS` lines for each case. The local challenger has Form and the visiting player is a simulated Sovereign. The visitor watches, arrives too late to join, signs up then leaves or dies, or withdraws during preparation.

| Case | Players present after the change | Locked size | Threat | Maximum HP | Damage from a base 20 hit before armour |
|---|---|---|---|---|---|
| ALONE, WATCH, LATE, WITHDRAW | 1 | 1 | 12 | 4,840 | 32 |
| LEAVE, DIE | 1 | 2 | 15 | 8,525 | 35 |

Present counts active enrolled players. A spectator or a stronger onlooker must never raise threat. A challenger who leaves during combat must never lower it. The damage column checks the tempering calculation separately from a hit.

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

The independent `FINISH` lane starts each master at 6 HP once and leaves regeneration enabled. Protocol 1 used the same stepping routine as `READ`. Protocol 2 stays close behind a real shield, lowers it at recovery and waits at least two ticks into the opening before a return. A late block, a poor angle or a delay can still lose this exchange. Only this lane changed protocol. Its rows stay outside the seven full-health comparisons, even when their two revisions used different finishing routines.

For a full-health duel with a supplied endgame kit, run `duels-first` and `duels-final` on the same revision. Then use `python tools/master_endurance.py review/duels $FirstEight $FinalEight`. Keep those outcomes separate from the seven approaches and the short finishing exercise.
