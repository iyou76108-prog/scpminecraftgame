# SCP canon reference — BREACH PROTOCOL

This is a compact reference for game design, not a transcription of the source entries. “Article-backed” describes what the cited entry depicts or states. “Game adaptation” describes custom mechanics and balance decisions that are not asserted as canon.

## SCP-173 — The Sculpture
- **Author:** Moto42.
- **Object class:** Euclid.
- **Source:** https://scp-wiki.wikidot.com/scp-173
- **Article-backed:** A hostile sculpture that can move when not directly observed and attacks people at close range. The containment notes mention scraping sounds.
- **Behaviour / limits:** Observation is an effective countermeasure in the source concept; the page does not provide a game-like cooldown or hit-point model.
- **Game adaptation:** Server-side line-of-sight plus view-cone checks from Defender players; freeze while observed; short lunge and close-range elimination damage. The exact cone angle, radius, speed, and cooldown are balance values.
- **Assets:** The repository uses an original stylized sculpture model/texture. It does not use the former SCP-173 / Untitled 2004 image.

## SCP-096 — The Shy Guy
- **Author:** Dr Dan.
- **Object class:** Euclid.
- **Source:** https://scp-wiki.wikidot.com/scp-096
- **Article-backed:** Usually hides its face; viewing its face provokes a highly violent pursuit of the viewer.
- **Behaviour / limits:** The source describes the triggering viewer as the focus of the attack and a calm period after the target is killed.
- **Game adaptation:** The nearest Defender whose view cone and line of sight include the SCP is tagged as the provoker; the SCP player receives a pursuit speed increase and target outline. Exact detection thresholds and reset timing are gameplay choices.

## SCP-106 — The Old Man
- **Author:** Dr Gears.
- **Object class:** Keter.
- **Source:** https://scp-wiki.wikidot.com/scp-106
- **Article-backed:** A corrosive humanoid that can pass through solid matter, leave corrosive effects, abduct people, and use a pocket-dimension-like space.
- **Behaviour / limits:** Its source entry describes stalking and a dormancy pattern; this is not represented as a simple damage sponge.
- **Game adaptation:** A configured pocket spawn, timed incapacitation on arrival, corrosive zone effects, and teleport/phase-like movement. The current first iteration has the pocket transfer; fully collision-free phasing and a multi-room escape puzzle are not yet implemented.

## SCP-049 — The Plague Doctor
- **Author:** Gabriel Jade; current entry is a collaboration/rewrite with djkaktus.
- **Object class:** Euclid.
- **Source:** https://scp-wiki.wikidot.com/scp-049
- **Article-backed:** A sapient plague-doctor-like humanoid that believes in a “Pestilence”; its touch can kill, and it can create SCP-049-2 instances through post-mortem procedures.
- **Behaviour / limits:** The exact nature of the Pestilence is intentionally unresolved in the entry.
- **Game adaptation:** Diagnosis is represented by selecting a nearby opponent; a weakened target can be killed and converted by the game into a player-controlled SCP-049-2. The health threshold and instant conversion are balance abstractions, not the article’s surgery sequence.

## SCP-049-2 — Reanimated subjects
- **Source / author:** Derived from SCP-049 by Gabriel Jade and djkaktus; no separate source article is claimed here.
- **Object class:** Derived instance type; this plugin does not assign an independent canon object class.
- **Source:** https://scp-wiki.wikidot.com/scp-049
- **Article-backed:** SCP-049 can produce reanimated subjects described as SCP-049-2 instances.
- **Game adaptation:** A converted participant becomes a separate playable class while retaining the same Minecraft Player UUID and connection. The infection does not spawn an NPC or mob. Its speed, health, cooldown, and leap ability are custom PvP values.

## SCP-939 — With Many Voices
- **Authors:** Adam Smascher and EchoFourDelta.
- **Object class:** Keter.
- **Source:** https://scp-wiki.wikidot.com/scp-939
- **Article-backed:** Predatory entities able to imitate human speech/voices to lure victims.
- **Behaviour / limits:** Their mimicry is a hunting tactic; this project does not claim to read actual player voice chat.
- **Game adaptation:** Positional vanilla sounds create a decoy, and the SCP player can briefly hide. The server cannot access ordinary proximity voice-chat streams without a separate voice plugin integration.

## SCP-682 — Hard-to-Destroy Reptile
- **Author:** Dr Gears (original article credit).
- **Object class:** Keter.
- **Source:** https://scp-wiki.wikidot.com/scp-682
- **Article-backed:** An extremely hostile, highly durable reptilian entity with regeneration and adaptation to threats.
- **Behaviour / limits:** “Hard to destroy” does not mean literally invulnerable to every conceivable force; the entry records containment/testing and adaptation.
- **Game adaptation:** High health, regeneration, incoming-damage reduction, and a defensive phase triggered by exposure to different damage causes. Exact resistance multipliers are balance parameters.

## SCP-076-2 — Able
- **Authors:** Kain Pathos Crow (original); DrClef authored the current rewrite.
- **Object class:** Keter.
- **Source:** https://scp-wiki.wikidot.com/scp-076
- **Article-backed:** A highly dangerous humanoid combatant associated with SCP-076-1; it can manifest weapons and returns through its associated anomalous process after death.
- **Behaviour / limits:** The article’s cycle is tied to SCP-076-1; a normal Minecraft respawn timer is not a canon claim.
- **Game adaptation:** High mobility, a custom melee combo and temporary defensive window. The full SCP-076-1 resurrection chamber loop remains a later gameplay feature.

## SCP-035 — Possessive Mask
- **Author:** Kain Pathos Crow.
- **Object class:** Keter.
- **Source:** https://scp-wiki.wikidot.com/scp-035
- **Article-backed:** A sapient mask that can exert influence over a wearer; corrosive secretion and manipulative behaviour feature in the entry.
- **Behaviour / limits:** Its influence is tied to possession/wearing and the specific properties of the mask.
- **Game adaptation:** A short-range disorientation/control pulse and weakness effects. The plugin does not claim literal unrestricted mind control.

## SCP-999 — The Tickle Monster
- **Author:** ProfSnider.
- **Object class:** Safe.
- **Source:** https://scp-wiki.wikidot.com/scp-999
- **Article-backed:** A friendly orange gelatinous entity that induces positive emotional responses and is helpful rather than predatory.
- **Behaviour / limits:** The source portrays it as benevolent and non-hostile; no offensive hunter kit is assigned.
- **Game adaptation:** Healing pulse, removal of selected negative effects, and a small passive ally-heal radius.

## SCP-131 — The Eye Pods
- **Author:** Unknown Author in the archived attribution metadata; check the current SCPPER contributor record before redistributing any updated derivative work.
- **Object class:** Safe.
- **Source:** https://scp-wiki.wikidot.com/scp-131
- **Article-backed:** Two small, curious, one-eyed creatures (SCP-131-A and -B) that are permitted to roam some Foundation areas.
- **Behaviour / limits:** The article describes attachment to personnel and helpful behaviour. It is not a combat monster.
- **Game adaptation:** Small support/scout player class with a pulse that reveals nearby enemies. The scan radius and outline duration are balance values.

## SCP-343 — God
- **Author:** Unknown Author.
- **Object class:** Safe.
- **Source:** https://scp-wiki.wikidot.com/scp-343
- **Article-backed:** A seemingly ordinary older humanoid who claims omnipotence; the entry describes disappearing/reappearing, walking through a wall, and returning with an object.
- **Behaviour / limits:** Apparent omnipotence is presented through claims and reported events; the article does not specify a combat boss kit or prove every possible power.
- **Game adaptation:** Very rare support-side role with a limited reality-step, object creation and high resistance. The duration, cooldown, and item choice are game constraints, not canon limitations.

## SCP-001 — The Gate Guardian (Dr Clef’s Proposal only)
- **Author:** DrClef.
- **Object class:** Euclid/Keter.
- **Proposal ID:** `dr-clef`.
- **Source:** https://scp-wiki.wikidot.com/dr-clef-s-proposal
- **Article-backed:** The selected proposal depicts a monumental figure with four flaming wing-like appendages, an intensely destructive presence near it, a flame-emitting weapon, and anomalous directives.
- **Behaviour / limits:** This implementation uses only Dr Clef’s Proposal. It does not combine the Gate Guardian with other SCP-001 proposals.
- **Game adaptation:** Scenario-only, once-per-round role with proximity damage, fire and a command/repulsion pulse. Scenario gating and numerical values are gameplay rules; the HUD explicitly labels “Dr Clef’s Proposal”.

## Licensing notes
All SCP-derived game summaries and original SCP-inspired assets in this repository are intended to be released under CC BY-SA 3.0. Attribute the original work, author, SCP Wiki, and source URL. See [the SCP Wiki Licensing Guide](https://scp-wiki.wikidot.com/licensing-guide). Do not use the former SCP-173 image or third-party visual/audio assets without independent license verification.
