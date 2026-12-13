## Beast Breathing First form: pierce

Choose the single sword sound or the two swords sound based on if the user is dual wielding or not

Choose the hit sound or the miss sound based on if there is at least one entity that gets damaged by this form

Single sword miss: beast_pierce_miss
Two swords miss: beast_pierce_dual_miss

Single sword hit: beast_pierce_hit
Two swords hit: beast_pierce_dual_hit

## Beast Breathing Second form: slice

Play the beast_dash sound at the very start of the form at 1.4 pitch

The slice sound happens during the double sword overhead animation, like when it actually does both swings

Choose the single sword sound or the two swords sound based on if the user is dual wielding or not

Choose the hit sound or the miss sound based on if there is at least one entity that gets damaged by this form

Single sword miss: beast_slice_miss
Two swords miss: beast_slice_dual_miss

Single sword hit: beast_slice_hit
Two swords hit: beast_slice_dual_hit

## Beast Breathing Third form: devour

The devour sound happens during the attack, like when it actually swings the swords and does the damage

Choose the single sword sound or the two swords sound based on if the user is dual wielding or not

Choose the hit sound or the miss sound based on if there is at least one entity that gets damaged by this form

Single sword miss: beast_devour_miss
Two swords miss: beast_devour_dual_miss

Single sword hit: beast_devour_hit
Two swords hit: beast_devour_dual_hit

## Beast Breathing Fourth form: Slice n' Dice

Play the beast_dash sound at the beginning of the form

Then during the attack, play the appropriate beast_dice sound

Choose the single sword sound or the two swords sound based on if the user is dual wielding or not

Choose the hit sound or the miss sound based on if there is at least one entity that gets damaged by this form

Single sword miss: beast_dice_miss
Two swords miss: beast_dice_dual_miss

Single sword hit: beast_dice_hit
Two swords hit: beast_dice_dual_hit

## Beast Breathing Fifth form: Crazy Cutting

Play the beast_crazy_cutting sound at the beggining of the form

Play the beast_cut_hit sound (a random one) every time an entity gets damaged by this form, right on the entity that gets damaged

## Beast Breathing Sixth form: Palisade Bite

The new palisade bite will start with an initial strike (which is a leap forward while playing the beast_palisade_strike animation, and playing the speed_attack_sword first person animation on both hands)

Play the palisade_strike sound at the start of the form. If the form doesn't hit a target entity, then it ends early. Otherwise, if it hits a target entity, play the palisade_strike_hit sound effect on that target entity, and the form will continue locked on to that target entity.

During the sawing action, it should play the palisade_sawing sound

At the end when it does those two big slashes, it should do the palisade_final_slash sound

## Beast Breathing Seventh form: Spatial Awareness

Play the spatial_awareness sound at the start of the form. 

## Beast Breathing Eighth form: Explosive Rush

Play the beast_take_off sound on the user. 

## Beast Breathing Ninth form: Extending Bendy Slash

At the start of the form, play the beast_dislocating sound effect on the user

When the swing actually happens, if there is a target entity that gets damaged, play the beast_nine_hit sound on both the user and on the target entity. Otherwise, if there is no target entity that gets damaged, then play the beast_nine_miss sound on the user and also on the end of the arm tentacle.

## Beast Breathing Tenth form: Whirling fans

If the user has two swords (dual wielding), play the beast_whirling_blade_double sound effect on the user (following the user), otherwise play the beast_whirling_blade_single sound effect on the user.

For all entities that get hit by the whirling blades during this form, so all entities that get damaged during this form, play a beast_whirling_hit sound (chosen at random) on them.

## Beast Breathing Eleventh form: Sudden throwing strike

When each sword item gets launched, play the vanilla projectile launch sound effect

Each sword should play the blade_flying sound effect on that blade, on repeat, and the sound effect should be following that projectile as it flies through the air. The blade_flying event randomly chooses one of its 14 short variants.

Each time the user catches a returning sword (so each time a sword is returned to the user's hand/incentory), it should play the beast_blade_catch sound effect on the user.
