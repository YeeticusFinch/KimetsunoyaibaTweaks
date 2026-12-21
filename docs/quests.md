A quest can have multiple parts to it, completing a part of a quest will grant rewards (such as XP, items, or unlocking abilities). And each part can have multiple steps.

“Quest Entity” refers to the entity that the player uses for quests, such as a Kasugai Crow, could be Princess (the poodle dog entity), the Eye Familiar…

Whenever “Player” is referenced for a dialog, it should use the player’s username

# Main story quests

## Cruel

The main story quest for Demon Slayers, focuses on destroying demons

### Mission No.1 - Kidnapper's Bog

The player obtains this quest after completing final selection

Step 1: travel to a swamp village structure
Quest Entity: “A demon lurks in the swamp! Several villagers have gone missing!”

Step 2: talk to Kazumi
Kazumi will talk about how his fiancée Satoko disappeared last night, and he will lead you to the spot that she disappeared
Kazumi: "Y-you’re a Demon Slayer… right?"
Kazumi: "Please… you have to help me!"
Kazumi: "My fiancée, Satoko… she disappeared last night… right before my eyes!"
Kazumi: "I’ll take you to where it happened… maybe you can find something I missed."
Kazumi: "This is it… this is where she was taken…"
Kazumi: "Please… bring her back…"

Step 3: encounter the swamp demon
You must wait until night time at the location that Kazumi brought you to
Numa: "Heh… another one has come to be devoured…"
Numa: "You Demon Slayers are always so predictable…"

Step 4: enter the swamp domain and look for Satoko
The swamp demon can use its blood demon art to summon a portal to the swamp domain
You must enter the swamp domain and search for Satoko
Inside the swamp domain, there will be a swamp demon wearing Satoko’s Bow on its head, killing that swamp demon will give you the bow
In the spawnSwampDomainDemons() function in SwampDemonArt.java, we should modify it such that if the LivingEntity target is a player that is currently doing the kidnapper’s bog quest, then the first swamp demon that gets spawned in the spawnSwampDomainDemons() function will be wearing Satoko’s bow item on its head
Player: “Hey! You’re wearing Satoko’s bow in your hair!”
Numa: “A trophy from my last meal!”
Player: “Where is Satotko?”
Numa: “You’re too late! I’ve already eaten her!”
Numa: “I keep artifacts from all my victims! I think I’ll keep your sword!”
Player: “Not if I kill you first!”
Numa: “"You think you can defeat me in MY domain?!"
Numa: "I’ll drag you into the swamp just like the others!"

Step 5: kill the swamp demon
When the original Swamp Demon is low health (less than 20% HP):
Numa: "Impossible… how can a human… be this strong…?!"

Step 6: return the hairpin to Kazumi
Kazumi: "You’re back…! Did you find her?!"
The player is prompted to give the Satoko’s Bow
Kazumi: "...That’s… Satoko’s…"
Kazumi: “...She’s gone… isn’t she…?"
Kazumi: "Thank you… for finding the truth…"

Reward: 50 XP + 10 yen

### Mission No.2 - Asakusa

The player travels to Tamayo’s House to better understand demons and to find out if violence is the only solution, and then Susumaru and Yahaba attack

"Your Kasugai Crow has received new orders."
"A demon doctor named Tamayo wishes to speak with Demon Slayers."

Step 1: travel to Tamayo's House

- The waypoint will point to the `kimetsunoyaiba:house_tamayo` structure
- If the location of the house_tamayo structure is at the positive X positive Z corner
  - Save those structure coordinates as pos_x pos_y pos_z
    - To get the pos_y coordinate, we'll need to find the grass_block on the surface at that x and z coordinate
- But the house_tamayo structure could be rotated in any orientation (in increments of 90 degrees)
  - The following coordinate points are calculated assuming that pos_x pos_y pos_z are at the positive X positive Z corner
  - For example, that first quest point is at x = (pos_x - 16), y = (pos_x + 1), z = (pos_z - 16)
  - But if the pos_x pos_y pos_z is at the negative X negative Z corner, then the first quest point is at x = (pos_x + 16), y = (pos_x + 1), z = (pos_z + 16)
  - So we need to take the rotation into consideration when calculating all these quest points

Step 2: talk to Tamayo and Yushiro

- `kimetsunoyaiba:tamayo` and `kimetsunoyaiba:yushiro` could be anywhere in the structure
  - At this point they will pathfind to x = (pos_x - 16), y = (pos_x + 1), z = (pos_z - 16)
  - If it takes more than 30 seconds for both of them to pathfind to that position, then those entities will be teleported there
  - If tamayo and/or yushiro don't exist within 100 blocks of the structure, then they will be spawned at that point
- The quest waypoint will point to x = (pos_x - 16), y = (pos_x + 1), z = (pos_z - 16)
- Once the quest player and both tamayo and yushiro arrive within 6 blocks of that point, the dialogs will start
- They will tell you about their work in helping demons, and studying the demon blood, and that they need to collect Kizuki blood (it's closely related to Muzan’s blood) in order to make a cure
  This will unlock the Doctor's Request side quest

Yushiro: ...A Demon Slayer?
Yushiro: Why did Lady Tamayo allow someone like you here?
Yushiro: If you try anything suspicious, I’ll kill you myself.
Tamayo: Please forgive Yushiro. He is… overly protective.
Tamayo: Welcome. I am Tamayo.
Tamayo: You are likely confused to see a demon who does not attack humans.
Tamayo: Come see my work in the basement

Step 3: go see Tamayo's basement

- A `kimetsunoyaibamultiplayer:demon_villager` entity will spawn at x = (pos_x - 17), y = (pos_y - 4), z = (pos_z - 17), unless there is already a demon_villager within 5 blocks of that location
  - That demon villager will be given slowness 10 and weakness 10, and those potion effects should have hidden particles
- The quest will now point towards x = (pos_x - 14), y = (pos_y - 4), z = (pos_z - 17)
- Tamayo and Yushiro will pathfind towards that point
  - There will be a trapdoor at x = (pos_x - 11), y = (pos_y + 1), z = (pos_z - 20)
  - Tamayo and Yushiro will need to pathfind to that trapdoor point first, open the trapdoor, then go down the ladder to pathfind to x = (pos_x - 14), y = (pos_y - 4), z = (pos_z - 17)
  - If it takes more than 30 seconds for them to get to within 3 blocks of x = (pos_x - 14), y = (pos_y - 4), z = (pos_z - 17), then they will teleport there
- Once the quest player, Tamayo, and Yushiro arrive within 3 blocks of x = (pos_x - 14), y = (pos_y - 4), z = (pos_z - 17), the dialogs will continue

Tamayo: Not all demons desire violence.
Tamayo: Some of us struggle endlessly against Muzan Kibutsuji’s influence.
Tamayo: I have devoted myself to studying demon blood."
Tamayo: If a cure exists… it may be possible to save both humans and demons alike.
Yushiro: Lady Tamayo has spent centuries researching this.
Yushiro: Unlike the Demon Slayers, she actually seeks a permanent solution.
Tamayo: However… ordinary demon blood is not enough.
Tamayo: The Twelve Kizuki possess blood far closer to Muzan’s own.
Tamayo: If samples from the Kizuki can be obtained… my research may finally progress.

Side Quest Unlocked: Doctor’s Request

Tamayo: ...Wait.
Yushiro: ...Someone’s here.

A sinister presence approaches…

The quest will now point towards x = (pos_x - 16), y = (pos_x + 1), z = (pos_z - 16)
Tamayo and Yushiro will pathfind to x = (pos_x - 16), y = (pos_x + 1), z = (pos_z - 16)

- If they take more 30 seconds to reach within 3 blocks of that location, they will get teleported there
- The next step will start once Tamayo, Yushiro, and the quest player reach within 3 blocks of that point

Step 4: defend Tamayo and Yushiro against Susumaru and Yahaba
`kimetsunoyaiba:susamaru` and `kimetsunoyaiba:yahaba` spawn at x = (pos_x - 34), y = (pos_y), z = (pos_z - 19)

Susamaru: Found yooou!"
Susamaru: Muzan-sama said there was a traitor hiding here!
Susamaru: Can I rip them apart now?!
Tamayo: ...So Muzan has found us after all.

There will be a tnt explosion at x = (pos_x - 22), y = (pos_y + 2), z = (pos_z - 12)

Now the quest objective is tto kill susamaru and yahaba

The quest will fail if tamayo entity dies, or if the player entity dies

After the battle:
Tamayo: Your strength may prove vital in the battles to come.
Yushiro: At least you weren’t completely useless.
Tamayo: Please remember what you learned here today.
Tamayo: And if my research succeeds… perhaps this endless tragedy can finally end.

**Rank** - After completing Asakusa, the user can now rank up to Mizunoe

### Mission No.3 - Tsuzumi Mansion

The player(s) will venture to the nearest Tsuzumi Mansion structure.

"Your Kasugai Crow has received new orders."
"Kids are trapped in a building with demons, they need rescuing before it's too late."

Step 1: Before arriving to the mansion, slightly earlier in the way you’ll meet Zenitsu, he’s crying and complaining that a girl just rejected him, he’ll cry and yell about him being weak, about how scared he is.

- When the player enters within 100 blocks of the Tsuzumi mansion structure (`tzusumi_mansion.nbt` structure), kimetsunoyaiba:zenitsu will spawn (if the mod has a kimetsunoyaibamultiplayer:zenitsu, then it will use that entity instead).

- When Zenitsu spawns, he should be using the crying animation from our biped.animation.json geckolib animation file in kimetsunoyaibamultiplayer, this animation will be playing on repeat. While crying, he cannot move.

_There should be a 30 tick delay between each of these dialogs_

Zenitsu: Waaaahhh...
Zenitsu: She rejected me!
Zenitsu: I went into financial dept to win her affection, but she left me for another guy!
Zenitsu: Jigoro-san paid my depts. But I will never be a Demon Slayer! I'm too weak!
Zenitsu: I hear demons in that house... I'm so scared
Zenitsu: The kids need my help and I'm too scared and weak!
Player: It's okay, I'm here now, I'm strong and fearless, we'll save the kids together!

_At this point Zenitsu stops playing the crying animation_

Step 2: After calming Zenitsu down, he’ll follow you to the Tsuzumi mansion outside you’ll find (Teruko and Shoichi) letting you know their brother (Kiyoshi) is inside with a demon, you will ask Zenitsu to join you but he’ll tell you he can’t and he’s weak, after a bit, he’ll tell you he’ll go in when he’s calmed down, which won’t be soon, you must go in alone and take his word for it (that way there’s no need to do more for Zen)

_The waypoint is set to the structure marker of id "outside" from the `tzusumi_mansion` structure, and that is where Teruko and Shoichi have spawned, Teruko and Shoichi entities are from our mod_

Teruko: Help! A demon has kidnapped our older brother Kiyoshi!
Shoichi: Kiyoshi is trapped in the mansion! Please help us kind sir!
Player: We are demon slayers! We will go save your brother!
Zenitsu: Actually... I'll stay out here with the kids...

Next quest step is called "Find the demon"

_The waypoint will then point to the "entrance" structure marker_

_Once entrance is reached, waypoint will point to `hall_0`, then `hall_1`, then `hall_2`, then `hall_3`, then `hall_4`, then `hall_5`, then `room_center`_

_Once `room_center` is reached, kimetsunoyaibamultiplayer:kyogai will spawn at the structure marker with id `kyogai`, facing the `room_center` structure marker_

If during this time (before step 3) any of the players participating in the quest approaches within 4 blocks of `stairs_top` structure marker, then the `kimetsunoyaibamultiplayer:drum_back` sound effect will be played on that player and they will immediately be teleported to the `stairs_bottom` structure marker, facing the direction of the `hall_0` structure marker.

Step 3: Inside you’ll encounter Kyogai, after a bit of dialogue, Inosuke walks in, you’ll fight alongside him for a bit, but you’ll suddenly be teleported to another room, where Kiyoshi and Teruko have a Kyogai drum, (skipping protecting the little girl Teruko), after they explain about the rare blood and about the drum (Kiyoshi is holding the drum), they’ll tell you they’ll stay hiding here, you must find Kyogai in a room

_Kyogai doesn't attack yet, and for the duration of this dialog he is immune to all damage and attacks. Each dialog line should take 20 ticks between lines_

Kyogai: Who dares enter my mansion?
Player: I do, I'm looking for Kiyoshi.
Kyogai: This mansion is my masterpiece!
Kyogai: Kiyoshi and his siblings have the rare Marechi blood type. Eating one kid is like eating 100 humans!
Kyogai: Once I eat all 3 kids, I will regain my place amongst the Kizuki ranks!
Inosuke: Step aside, I'm COMING THROUGH!

_Inosuke (from our mod) spawns at the structure marker of id `inosuke`, and then a redstone block is temporarily placed at the structure marker of id `door_open`, and then 40 ticks later that redstone block is removed and replaced by air_

_At this point, Kyogai is no longer invulnerable. Inosuke will target kyogai and attack him. And kyogai will start attacking the quest players and also attacking Inosuke._

_Once Kyogai's HP drops below 75%, Kyogai will become invulnerable again and all players in the quest will instantly be teleported to the structure marker labeled `kiyoshi` while the `drum_back` sound effect plays. And Inosuke will be removed._

_Our Kiyoshi entity will spawn at the `kiyoshi` structure marker, alongside Teruko, if Teruko is already in this world, like within render distance, then it will teleport the nearest Teruko over to the kiyoshi structure marker. Otherwise, it will spawn a new Teruko entity on the kiyoshi structure marker location._

Kiyoshi: I found you! You're safe now.
Teruko: Please kind sir, help us find the exit.
Kiyoshi: The demons can smell our rare Marechi blood type, they want to eat us!
Player: I will go slay the demon. If a demon approaches, use the drum!

_The quest waypoint will then point to `top_0`, then to `top_1`, then to `top_2`, then to `top_3`, and finally to the structure marker with id `inosuke`._

_The quest will prompt the players to push the button to open the hidden door, and the waypoint will be pointing back towards kyogai (kyogai must be a persistent entity, such that he doesn't despawn during this)_

Step 4: Round two against Kyogai, without Inosuke’s help, defeat Kyogai

_Kyogai is no longer invulnerable, the player(s) must now defeat Kyogai._

Kyogai: You have returned, shall we finish what we started?
Player: Yes, I came back to slaughter you!

Step 5: get out of the mansion, outside, Zenitsu and Inosuke will be there with the kids (Teruko, Shoichi, and Kiyoshi), to your surprise, Zenitsu led them out and saved them from demons, as Inosuke will brag about how he defeated some

Waypoint will point to hall_5, then hall_4, then hall_3, then hall_2, then hall_1, then hall_0, then entrance, then outside.

At this point, Shoichi, Kiyoshi, Teruko, Zenitsu, and Inosuke will all be teleported to the outside structure marker

Once the players reach the outside structure marker, Zenitsu and Inosuke will begin following the player, teleporting to the player if either of them ever finds themselves in a chunk that is getting unloaded, or more than 100 blocks away from the player.

Zenitsu: I got all the kids out of the house and I slayed some demons!
Inosuke: And I killed even more demons!
Inosuke: Did you know that I completed final selection the fastest?
Zenitsu: Yes, he was the first one up the mountain, and the first one down.
Teruko: Thank you for saving us from the demons.
Zenitsu: It was our pleasure!

Step 6: Travel with Zenitsu and Inosuke to the Wisteria House to meet the old lady, quests here will be temporarily paused, you can continue the quests whenever you're ready and whenever you have obtained enough resources again, when you’re ready, talk to your crow again

The waypoint will point to the nearest `kimetsunoyaibamultiplayer:wisteria_house` structure. Once you arrive at this structure, Zenitsu and Inosuke will stop following the player, and the quest will be complete

### Mission No.4 - Mount Natagumo

During the Mount Natagumo quest, there will be a variable counter that keeps track of how many demon slayers the players kill in Mount Natagumo (this includes demon slayers with the spider puppetry effect).

Step 1: Travel to Mount Natagumo, Inosuke and Zenitsu will stay since they’re still recovering, meet Tanjiro outside the Wisteria house, he’ll tell you he came to rest as he’s wounded by entirely different battles, he carries Nezuko on his back (this way you will fight the demons alone)

The quest starts at kimetsunoyaibamultiplayer:wisteria_house

Talk to Tanjiro. The waypoint will point to Tanjiro (in the `kimetsunoyaibamultiplayer:wisteria_house` structure, if there is no tanjiro entity in that structure, then one will spawn). If the player isn't near a `kimetsunoyaibamultiplayer:wisteria_house` structure, then the waypoint will point towards the nearest `kimetsunoyaibamultiplayer:wisteria_house` structure. Inosuke will be standing next to Tanjiro (if there is an inosuke entity in the `kimetsunoyaibamultiplayer:wisteria_house` structure, then Inosuke will pathfind/teleport over to be 2 blocks away from Tanjiro, otherwise a new inosuke will spawn).
Talk to Tanjiro. The quest starts at the nearest `kimetsunoyaibamultiplayer:wisteria_house` structure, and the waypoint points to Tanjiro outside it. If there is no Tanjiro entity in that structure, one will spawn. Inosuke will be standing 2 blocks away from Tanjiro; an existing Inosuke will be moved there, otherwise a new Inosuke will spawn. Tanjiro carries Nezuko on his back.

40 ticks between each dialog line. After the first Kasugai Crow caw, wait an additional 60 ticks before continuing:

Tanjiro: I came here to rest and recover from my battles.
Tanjiro: I am chasing a dangerous demon who goes by the name "Mukago".
Inosuke: Then I shall come with you, Kampachiro!
Kasugai Crow: CAWWWW!
Zenitsu: A Kasugai Crow!
Inosuke: Let's eat it!
Kasugai Crow: CAWWWW! There's trouble on Mount Natagumo!
Tanjiro: [insert player username], you shall go to Mount Natagumo in the meantime.

The waypoint will then point towards the closest edge of the nearest Mount Natagumo, using the peak location and Mount Natagumo radius.

Step 2: Arrive at the edge of Mt Natagumo, meet Murata at the start of the mountain, he’ll warn you of what happened to his fellow demon slayers, enter the mount.

Once the player gets near Mount Natagumo (within 20 blocks of the edge of Mount Natagumo, not the peak, but the edge), Murata will spawn right on the edge of Mount Natagumo.

20 ticks between dialog lines:

Murata: You're the backup I called for? I asked for at least 3 Hashiras!
Player: What is going on?
Murata: This mountain is a NIGHTMARE!
Murata: My squad were all strung up onto webs like puppets, they are killing eachother!
Player: So? Just use Galaxy Breathing
Murata: ...
Murata: My friends are dying... now is not the time for memes...
Murata: The demon slayers will attack you, but please don't kill them. Don't kill my friends!

Step 3: You’ll be attacked by demon slayers controlled as puppets by strings, avoid fighting them, try to free them or evade them, these puppets are the first demon line of defense of Mt Natagumo, go forward up and eliminate the strongest puppet, other wise, you can’t go further up on the mountain. (A message will appear)

The quest waypoint will point towards the nearest point in the headless puppet ring. Once the player enters the headless puppet ring, the headless puppet demon will spawn in a point within the headless puppet ring, within 100 blocks of the player, and the quest waypoint will point towards that headless puppet demon (this headless puppet demon will have a bossbar).

Demon slayers with the puppetry effect (20 minutes of it) will spawn near the player (within 50 blocks) in the puppets ring.

At this stage, the quest players can enter the puppets ring and the headless puppet ring of Mount Natagumo. The following areas still remain locked: Rui's Mother ring, Boss Minions ring, Rui's Brother area, Rui's Sister area, Rui's Father area, and Rui's area (the boss area).
If a quest player tries to enter any of those locked areas, they will be forcefully pushed back where they came from, being entirely prevented from entering the locked areas.

Step 4: After defeating the headless puppet, find and eliminate Rui’s mother, the puppet master. (you cannot go further up until you have eliminated her)

At this stage, the quest players can now enter Rui's Mother ring of Mount Natagumo. The following areas still remain locked: Boss Minions ring, Rui's Brother area, Rui's Sister area, Rui's Father area, and Rui's area (the boss area).
If a quest player tries to enter any of those locked areas, they will be forcefully pushed back where they came from, being entirely prevented from entering the locked areas.

The waypoint points towards the nearest point in the Rui's Mother ring to the player. Once the player enters Rui's Mother ring, the spider demon mother (from our mod) will spawn somewhere within 100 blocks in the Rui's Mother ring (spider demon mother will have a bossbar), and more demon slayers with the puppetry effect will spawn, with their owner being that spider demon mother.

The waypoint now points towards the spider demon mother. During this battle, more demon slayers with the puppetry effect will occasionally spawn near the players (their owner being that spider demon mother).

Step 5: Choose your path to climb the mountain, depending on what direction you take you may find different minions leading to different bosses (Rui’s family members) you must eliminate at least one to move on to the top of the mount; you can continue exploring and defeat them all if you feel brave.

At this stage, the quest players can now enter the Boss Minions ring of Mount Natagumo, including the Rui's Brother area, the Rui's Sister area, and the Rui's Father area. The following areas still remain locked: Rui's area (the boss area).
If a quest player tries to enter any of those locked areas, they will be forcefully pushed back where they came from, being entirely prevented from entering the locked areas.

The waypoint will just point towards the Mount Natagumo peak (until the player enters one of the boss minion areas, such as Rui's Brother area, Rui's Sister area, or Rui's Father area.

When the player enters either Rui's Brother area, Rui's Sister area, or Rui's Father area, it will spawn the respective boss somewhere in that area, and the quest waypoint will switch to pointing towards that boss, and that boss will have a bossbar.

Once at least one is defeated (out of Spider Demon Brother, Spider Demon Sister, or Spider Demon Father), Rui's area will unlock (the boss area), so now all areas of Mount Natagumo are unlocked, and the waypoint will point up towards Rui's area.

Step 6: After defeating at least one of them, reach the top of the mountain, there you will find Rui, he will be angry as you’ve killed his family. Fight Rui.

Once the player enters Rui's area.

Dialogs have 20 ticks between dialog lines.

Rui: You killed my family
Player: They deserved it...
Rui: I sentence you with extinction!

Rui (from our mod) will spawn somewhere in the Rui area (with a bossbar), and the quest waypoint will point towards Rui.

Step 7: Fight Rui. What happens next depends on if the player defeats Rui, or if Rui defeats the player.

Ending 1 will activate as soon as the player is about to die (the killing blow will be cancelled, whatever damage was about to kill the player will be cancelled and the player will instantly be given the resistance 5 potion effect and slowness 5 potion effect and blindness potion effect for 5 seconds and be teleported to the Butterfly Mansion (and Rui is removed).

Ending 2 activates if Rui dies.

Ending 1 (Rui defeats the player): If you are defeated by Rui, Giyu Tomioka will arrive and deal with him, meanwhile Shinobu will take you to safety, you will be teleported to the Butterfly Mansion, and you will be told you must stay and complete training before being able to go on another mission. Missions will pause again, you will have to reach a certain rank before being able to continue. (you can’t farm ranks without missions), you can occasionally find Tanjiro Zenitsu and Inosuke around the insect mansion just greeting, training and more, Kanao won’t talk (...) (Slayer Route)

- When the player drops to 0 HP, that damage is cancelled, and all quest players are given 5 seconds of resistance 5, slowness 5, and blindness, and all players are immediately teleported to the Butterfly Mansion, and Rui is removed (perform an entity cleanup on Mount Natagumo)
- Shinobu will spawn next to the player (or if there is already a Shinobu in butterfly mansion, Shinobu will be teleported to be near the player, her pathfinding keeping her within 3 blocks of the player), after 4 seconds, the Shinobu dialog will start (with 30 ticks between dialog lines)
- [if the player(s) killed less than 4 demon slayers on Mount Natagumo (including demon slayers with the puppetry effect]:
  - Shinobu: You're finally awake
    Player: What happened?
    Shinobu: You took quite the fall in Mount Natagumo.
    Shinobu: Giyu and I arrived in time to save you.
    Player: And what about Rui?
    Shinobu: Rui is dead. Kanao, Giyu, and I cleared out all the demons on that mountain.
    Shinobu: I am now sending you to Rehabilitation Training.
- [if the player(s) killed 4 or more demon slayers on Mount Natagumo (including demon slayers with the puppetry effect]:
  - Shinobu: Oh, you woke up...
    Player: What happened?
    Shinobu: Giyu and I cleaned up the mess you made.
    Player: What about Rui?
    Shinobu: Despite your reckless behavior, Giyu decapitated Rui.
    Shinobu: You are a liability.
    Shinobu: You killed [insert demon slayer kill count] demon slayers on Mount Natagumo!
    Shinobu: Now get up and come to Rehabilitation Training!
- Once the dialog finishes, the player will unlock the sidequest "Rehabilitation Training"

Ending 2 (The player defeats Rui): If you defeat Rui alone, Giyu and Shinobu will arrive to the scene and be impressed that a low rank slayer has defeated a kizuki, you’ll rank up and be taken (teleported) to the Demon Slayer Headquarters and witness the hashira meeting, the master will inform them of your achievement and you’ll be recognized, you’ll be taken to Shinobu’s mansion for training and recovery, since you already leveled up, you can go to the next mission immediately. (Prodigy route)

- When Rui is killed, 3 seconds later, both Giyu and Shinobu will spawn, their pathfinding will keep them within 5 blocks of the player (30 ticks between dialog lines).
  - Shinobu: You defeated a Kizuki demon all on your own?
  - Giyu: Very impressive, especially for a Mizunoe rank
  - [if the player(s) killed 4 or more demon slayers in mount natagumo, then play these dialogs]:
  - Shinobu: You need to learn some discipline.
  - Shinobu: You killed [insert demon slayer kill count] demon slayers on Mount Natagumo!
  - Giyu: No accomplishments will erase the blood on your hands
- Once the dialogs are complete, the quest waypoint will point towards the nearest Demon Slayer Headquarters structure
- Shinobu: We will clean up the mountain, and then we will meet you at headquarters.
- For the next 60 ticks, Shinobu and Giyu will each start sprinting in a random direction (choosing a random pathfinding target within 200 blocks), and then after those 60 ticks they will both be removed
- The player is teleported to the path_0 structure marker in demon slayer headquarters, facing path_1
  - The quest waypoint points towards path_1, once the player reaches path_1, the waypoint will point towards path_2, then the waypoint will point towards path_3, then the waypoint will point towards path_4, then the waypoint will point towards yard_1
  - The hashira entities will spawn within 5 blocks of yard_0, yard_1, and yard_2, facing towards the ubuyashiki structure marker, and kimetsunoyaiba:ubuyashiki will spawn on the ubuyashiki structure marker, facing yard_1, and none of the hashira entities nor ubuyashiki will do any moving, in fact the hashira entities should play the kneel animation from kimetsunoyaiba mod
  - Hashira entities include kimetsunoyaibamultiplayer:kanawo, kimetsunoyaibamultiplayer:muichiro, kimetsunoyaiba:uzui, kimetsunoyaiba:rengoku, kimetsunoyaiba:iguro, kimetsunoyaiba:shinazugawa, kimetsunoyaiba:tomioka, and kimetsunoyaiba:kocho
- Once the player arrives at the Demon Slayer Headquarters structure, these dialogs will play (30 ticks between each line):
  - Ubuyashiki: [player name], you defeated lower rank 5 demon all on your own, that is very impressive.

**Rank** - After completing Mount Natagumo, the player can now rank up to Kanoto

### Sidequest - Rehabilitation Training

### Mission No.5 - Mugen Train

_Prerequisit: Quest players must be at least Kanoto rank to start this quest_

### Mission No.7 - Entertainment District

### Mission No.8 - Swordsmith Village

### Mission No.9 - Hashira Training

### Mission No.10 - Infinity Castle

### Mission No.11 - Sunrise Countdown

## Permanence

The main story quest for demons, focuses on eradicating demon slayers and finding the blue spider lilly

### Stage No.1 - First Taste of Blood

Kill and eat 10 humans of any kind (villagers, demon slayers, sword smiths, non demon players…)

### Stage No.2 - Hunger Unending

Enter a village and eat 10 humans in their sleep without getting detected (no demon slayer or iron golems will detect you)

Step 1: Travel to the nearest village at night

Step 2: Kill and eat 10 villagers in their sleep

### Stage No.3 - Slayer’s Blood

This stage should feel unsettling and educational at the same time. Kamanue is cowardly and curious rather than openly aggressive, treating the player as an apprentice learning about humanity's greatest weapon.

An Orochi entity (black snake with glowing red eyes) will find the demon player (an Orochi will spawn, and be immediately tamed by the player, and the Orochi entity is a quest entity, used for waypoints and stuff)

The Orochi will tell the demon player that the strength they have shown has gotten the attention of a powerful demon.

Step 1: Travel to a dungeon (large cave)

- Objective: Travel to the dungeon where a Lower Moon demon resides.
- "Rumors speak of a powerful demon dwelling deep beneath the earth..."

Step 2: Find Kamanue living there and talk to Kamanue learn about demon slayers, and Kamanue will instruct you to capture a demon slayer and bring it back here

Kamanue's Dialogs (30 tick delay in between lines):

Kamanue: "Ah... another demon..."
Kamanue: "You haven't fought many Demon Slayers yet, have you?"
Kamanue: "Humans are weak. Demon Slayers are different."
Kamanue: "I want you to bring one here."
Player: "Dead?"
Kamanue: "Yes. I wish to study their dying breath"
Kamanue: "Bring me a slayer and I'll teach you something useful."

Quest Update: Capture a Demon Slayer and bring them to Kamanue.

Step 3: Terrorize a village until demon slayers arrive

- Objective: Attack villagers until Demon Slayers arrive.
- The quest will point to the nearest vanilla minecraft village
- Once at least one villager has been killed, a small squad of 4 demon slayers of power levels 0 and 1 will spawn somewhere in the village, and will target the demon player
- "The village is gripped by fear..."
- "Your actions have attracted attention."

Step 4: Kill a Demon Slayer

- Objective: Defeat the Demon Slayer
- When one dies: They drop Demon Slayer Human Flesh (this is already part of the base mod, no need to implement this).

Quest Update: Return the Demon Slayer's remains to Kamanue.

Step 5: Return to Kamanue

- Objective: Bring the Demon Slayer's flesh back to Kamanue.

Upon interacting: Kamanue takes the demon slayer's Human Flesh.

Step 6: Witness the Resurrection

(30 tick delay between dialogue)

Kamanue: "Excellent..."
Kamanue: "This one still has one last breath."
Kamanue: "Watch carefully."
Kamanue: "Muzan's blood reshapes the body..."
Kamanue: "...and it rewrites its instincts."
Kamanue: "Even on death's door, it still has potential."

_Kamanue injects Muzan Blood into the demon slayer's flesh. A demonized demon slayer is created._

Step 7: Defeat the Demonized Demon Slayer

Objective: Defeat the resurrected Demon Slayer.

The resurrected slayer begins at full health.
They retain their Nichirin sword.
They gain demon regeneration and increased physical abilities.
They attack only the quest player(s).
Kamanue does not participate.

When the Demonized Slayer Dies:
Kamanue: "You've learned something important today."
Kamanue: "The greatest weapon of humanity..."
Kamanue: "...can become one of demonkind's greatest assets."
Kamanue: "To defeat your enemy..."
Kamanue: "...you must first understand them."

Rewards: 3 muzan blood, 1 cushion, 200 experience

Kamanue: "Now sit on this cushion and meditate."

# Stage No.4 - The Spider Family

A spider familiar will find the player (a Spider Manifestation will spawn and be tamed by the player), and the Spider Manifestation is a quest entity used for quest waypoints.

This spider familiar will tell the player that a demon child is in peril, and will ask the player to go rescue that demon child from the demon slayers.

Step 1: Find the demon child

The demon child is named Ryoko (this is actually Spider Demon Daughter in her original form), and she is surrounded by demon slayers that aren’t currently attacking, but will attack as soon as the player approached (ie. once step 2 starts)

Step 2: Kill the demon slayers before they kill the demon child

If Ryoko dies, then the quest fails and must be restarted.

Step 3: Talk to the demon child, she will thank you for saving her, and she will ask if she can travel with you, introducing herself as Ryoko

Step 4: Take Ryoko to Mount Natagumo.

The spider familiar will tell the player to bring Ryoko back to her home in Mount Natagumo, where her mother is waiting and is very worried. If Ryoko dies, then the quest fails and must be restarted

Step 5: Talk to Ryoko’s mother

At this point, both Ryoko and Spider Demon Mother are invulnerable for quest purposes
This is Spider Demon Mother. As soon as you approach Mother, Ryoko will say “No! Please don’t bring me back here!”, and then spider webs will grab her and trap her here. Ryoko’s mother will thank the player for bringing back her Daughter, and then she will reprimand Daughter for running away, and also say “you know He doesn’t like when you don’t keep up appearances”, and then Ryoko will transform back into Spider Demon Daughter form.
As a reward, Spider Demon Mother will offer the player a place in the Spider Family.

Step 6: Join the Spider Family

The waypoint directs the player to the Spider Family’s house, where all the Spider Family demons await. For quest purposes, all Spider Demon Family members are invulnerable right now

Rui will welcome you to the family as a sibling (thanking you for saving his sister), and offer you Spider Demon Blood. Upon consuming the Spider Demon Blood, it’s the equivalent of consuming 1 Muzan blood, plus it grants 1 spider demon transformation for the player to choose from (this is an armor to equip).

Rewards: 1 Spider Demon Blood (given from Rui), 400 xp

# Stage No.5 - Demonweb Prince

At any point in this quest, if the player tries attacking Rui, Rui won’t take any damage from the player, Rui will be invulnerable for most steps of this quest stage

Step 1: Witness Daughter’s punishment

The player will be directed to the courtyard where all of the Spider Family has been gathered. Rui will reprimand Daughter for risking the lives of the family by running away, and then Rui will chop her up into many pieces using his sharp webs, and leave her as a bloody mess on the ground as she heals herself.

For quest purposes, all spider demon family members are invulnerable, but Daughter will be brought down to 2 HP when Rui attacks her.

Step 2: Talk to Daughter

After Rui and the rest of the family leaves, the player will talk to Daughter, and she will say that this is a violent and abusive family, and that Rui must be destroyed. Daughter will say that she is too weak to run away again, and that no demon is strong enough to defeat Rui, so you must find the demon slayers.

Step 3: Talk to Rui

Rui will say that the Spider Family is built on trust, and they protect each other from the horrors of this cruel world (such as the demon slayers), and that he is Muzan’s favorite. He will then tell the player that Daughter trusts the player, and that she has broken the family’s trust and brings danger to the family, so she must die. He will then tell the player to kill Daughter, to prove loyalty to the family, otherwise Rui will kill both the player and Daughter

At this point there are two paths the player can follow:

- Daughter Path (kill Rui)
- Rui Path (kill Daughter)

The player will immediately have to pick one from a UI (or from the chat), and that will determine the next quest steps the player is given. If there are multiple players playing this quest together, one of the players will be given the choice, and that will make the choice for all players (so you can’t have two different players simultaneously doing different choices for this same quest at the same time in the same Mount Natagumo biome).

## Daughter Path

Step 3 (Daughter path): Terrorize a village as a spider demon

Wearing a spider demon transformation item, the player must attack a village until demon slayers arrive.

Step 4 (Daughter path): Return to Mount Natagumo

Once the player returns to Mt. Natagumo, the player will overhear a conversation between Father and Rui

Father: “Rui, you owe Daughter an apology. Daughter is not the traitor.”

Rui: “Is that so?

Daughter: “Yes, the traitor is <player>.”

Father: “Daughter never ran away, <player> kidnapped her.”

Daughter: “And now <player> is bringing the demon slayers to kill us all!”

Rui: “They can't hurt us anymore, I'll make sure of it. And <player> must be destroyed.”

At this point the first wave of demon slayers will arrive and target Rui and Father. Just some regular demon slayers. The player doesn’t have to fight, the player is directed to run away and go find Mother.

The spider family is still invulnerable (just for quest purposes so that they don't die early).

New Objective: Survive Rui’s Wrath

Step 5 (Daughter path): Gather allies, talk to Mother

During this step, any demon slayers that come near Mother will instantly turn into puppets and get pulled up into the trees

Player: “Help! Daughter has betrayed me, and now Rui is going to kill me!”

Mother: “You expect me to be grateful you rescued Daughter? I resent you for it!”

Mother: “If you want to survive as a demon you must eliminate all traces of humanity within you. Daughter is not a helpless child, she’s a century-old demon that will kill all of us if given the chance.”

Player: “The demon slayers are here, Rui’s time will soon come to an end”

Mother: “Rui has killed hundreds of demon slayers, and if I let you live then he will kill me too”

Step 6 (Daughter path): Circus of Horrors

Mother will get pulled up into the trees by her own webs, and then 10 demon slayer puppets will descend onto the Player and attack. These demon slayer puppets will all have the puppetry potion effect (with no particles) for 15 minute duration.

The player must destroy all demon slayer puppets

After the demon slayer puppets have been killed, Tanjiro will spawn at Mother’s location and kill her.

Step 7 (Daughter path): Confront Daughter

Daughter: “Now’s our chance to run away! Mother is dead, Rui is distracted…”

Player: “You betrayed me, you will die with the rest of your wretched family”

_Shinobu spawns_

Shinobu: “You will all die”

Shinobu will chase Daughter. Giyu will spawn and attack the player (Giyu will be invulnerable for quest purposes)

Step 8 (Daughter path): Finish what you started

Giyu will spawn and target the player. The player must run from Giyu and find Rui. Rui is no longer invulnerable. Giyu will target Rui as soon as Rui is found and Giyu will kill Rui.

Step 9 (Daughter path): Flee Mount Natagumo

The player must exit the Mount Natagumo biome without getting killed. All the demon slayers from this quest will despawn as soon as the player exits Mount Natagumo.

## Rui Path

Step 3 (Rui path): Confront Daughter

Find Daughter. Once the player finds Daughter, they will discover that Daughter has been fully healed, and Daughter will trap player in a ball of silk and then escape.

Daughter: “You aim to betray me? Fine, I do not need your help, I will get the demon slayers myself and burn this whole family to the ground!”

_Father spawns_

Father: “<player> you will be punished for your insolence!"

Step 4 (Rui path): Defeat Father

Father will attack the player, and the player must defeat Father.

Once Father dies, Rui will tell the player "Stop wasting your time and go kill daughter!"

Step 5 (Rui path): Find Daughter at the village

The quest marker will point to the nearest village. Once the player arrives at the village, the player will notice that all the villagers are in daughter's cocoons.

Daughter will be in the center of the village in Ryoko form (resembling a human).

Ryoko: Help! The demon is here!

_Zenitsu spawns_

Zenitsu: I'll save you Ryoko-chan!

Zenitsu picks up Ryoko (Daughter) and they both disappear in a flash of thunder.

A group of demon slayers spawns and immediately ambush the player.

Step 6 (Rui path): Defeat the Demon Slayers

The player will need to defeat the demon slayers in the village.

Step 7 (Rui path): Warn the Spider Family

The player must return to Mount Natagumo to warn the Spider Family about the incoming Demon Slayer attack. The player must find Mother and warn her.

Player: Daughter betrayed us, the Demon Slayers are coming to exterminate our family!

Mother: Lure the demon slayers into my traps, we will build an army of puppets to defend our family!

Step 8 (Rui path): Build the army of puppets

Spider Manifestations will be hidden throughout the forest (Mount Natagumo is a forest), the player must bring 15 demon slayers into range of Spider Manifestations. Each time a demon slayer is brought within 5 blocks of a Spider Manifestation, the demon slayer will become a puppet (they will gain the Puppetry potion effect with no particles for 20 minute duration, with the owner tag being set to Mother).

Demon slayers will spawn throughout the forest, and the player must lure them over to the spider manifestations, this step will be completed once 15 slayers have been given the puppetry effect.

_The puppetry potion effect is a new potion effect. When an entity is under the puppetry potion effect, each of their bones will have a thin straight white bezier line connecting to the bone, and extending out in a random direction. For each of those thin straight white bezier lines, it should store the location (in the global space) that the line extends out towards, so each line should be drawn from the entity with the puppetry potion effect, to a random location within 30 blocks, and that location should be stored such that it only chooses a random location once per new line, such that these lines aren't constantly changing directions, they should always be pointed towards that same location. Also, the line should gradually fade out the further it gets from the entity with the puppetry potion effect, like it should get more and more transparent the further from the entity, so the lines just fade out into full transparency towards the end, and these lines should be 20 blocks long. When an entity gets the puppetry potion effect, it should immediately store a position in the entity's NBT (the position being the location that entity was at when they received the puppetry effect), and the entity cannot move more than 20 blocks away from that location, whenever the entity tries moving further than 20 blocks from that location, that entity will jut get pulled back towards the location. Also, when the puppetry potion effect is applied, that entity will get a puppet owner in the NBT, the puppet owner just pointing to a LivingEntity. If the puppet owner dies or despawns or becomes null or invalid, then the puppetry potion effect will immediately end. While the puppetry effect is active, the entity will be entirely controlled by a different entity controller, even players, so like if a player has the puppetry effect, the player will have no control of their character for the duration. For the duration of the puppetry effect, the entity/player will stay still if they are not aggro on anything, they won't walk around randomly, they won't even look around randomly, they will just stay still, also they can hover, they don't fall, they should pathfind like a parrot where they can fly but also still pathfind towards enemies to attack them. Entities/players with the puppetry effect will automatically aggro on and attack any entities that the puppet owner is aggro on, or any entities that have attacked the puppet owner. If the puppet owner is a demon, then the entity will automatically aggro on and attack demon slayers and humans and non-demon players. Every time an entity with the puppetry effect takes damage, it subtracts 40 seconds from the effect duration. Once the puppetry effect is over, it should clear all the puppetry effect stuff for that entity, it should remove the thin white lines that are rendered, it should make them no longer floating, and it should give them control of themselves again, essentially reverting the entity back to its former self._

After the army of puppets is created, Rui will arrive (teleport over, or spawn if there is no Rui in a loaded chunk within 500 blocks).

Rui: “<player> you are proving to be a valuable member of the family, now find Daughter and kill her!”

Step 9 (Rui path): Finish what you started

The player must find Daughter. Daughter now resembles a helpless little human child (she is still in her Ryoko form), and she is being protected by Zenitsu and some demon slayers

Zenitsu: “You monster! Leave this girl alone!”

Player: "She's a demon, just like me"

Zenitsu: "Ryoko-chan is not a monster like you, I won't let you murder her!"

The player must kill Daughter without getting killed. The step will complete itself as soon as Daughter dies. The player does not need to kill Zenitsu or any of the other demon slayers for this step.

Daughter will be using her blood demon art to fight the player. This is a boss battle, with Daughter having the bossbar for her health.

Step 10 (Rui path): Report back to Rui

While still evading Zenitsu (or not, if Zenitsu is dead), the player must return back to Rui. Upon returning to Rui, the player will witness Rui getting instantly killed by Giyu.

There will be more demon slayers spawning, and there will also be one Tanjiro, the same Zenitsu from earlier (if not already killed), one Inosuke, one Giyu, and one Shinobu entity.

Step 11 (Rui path): Flee Mount Natagumo

The player must exit the Mount Natagumo biome without getting killed. All the demon slayers and demons from this quest will despawn as soon as the player exits Mount Natagumo.

Rewards: 4 Muzan blood, 800 xp
