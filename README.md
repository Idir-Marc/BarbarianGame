# Barbarian Game

A project by André Léon and Idir Marc.
Made for our university module on native mobile development.

This is a reduced recreation of the game "La Brute", produced in 2008 by Motion-Twin.

## Lexicon

* `we`: Us, creators of this project, _André Léon_ and _Idir Marc_

* `the application`: this application, theoretically installed on a device.

* `service`: the backend online service with which the application communicates and that stores actual game data.

* `player`: the user of the application.

## How to play

### Login

In order to play the game, it will be required to have an account to log in.

In order to log in, one needs the account's username and password.

If one has no password, it is possible to create an account from the application directly.

The username and password are final and cannot be modified.

If trying to create an account with an already taken username, the service will deny the account creation,
and the user will be notified of it by a text showing up on the account creation menu.

After creating an account, it is still required to log into said account with the appropriate username and password.

### Barbarian

The game progress is translated via a barbarian.

An account can only have a single barbarian.

A new account is created without a barbarian.

A barbarian must be created with a name and avatar.

The name is an arbitrary text ; the avatar is selected in a finite list provided by the service.

A barbarian has a level ("LOVE") that increases as playing goes on.

A barbarian has experience points ("Exp") that increases as playing goes on,
and every time it reaches a threshold set by the server, it is reset and the level increments.

Upon leveling up, a barbarian gains a number of stat points decided by the service.

A barbarian has four statistics: "Attack", "Defense", "Accuracy" and "Evasion".

A barbarian has a number of health points ("HP") based on its level and defense statistic.

Each of these statistics determine how well the barbarian will bear in a [fight](#fight)

The player can distribute their barbarian's stat points across the barbarian's statistics as they see fit.

Upon confirmation, distributed stat points cannot be taken back.

The player can at all time delete their account's existing barbarian by creating a new one.

### Fight

The player can send their barbarian to fight a random other barbarian randomly selected by the service.

The opponent is selected after the player has initiated the fight, and the fight cannot be canceled.

The player has to wait a `60 seconds` cooldown after initiating a fight in order to start a new one.

Each of the two opponents starts with their appointed HP, which will go down as the fight goes on,
but does not affect the long term HP.

A fight happens in a series of rounds, during which each of the two opponent will take turns at trying to attack.

Whether an attack land is based on the attacker's precision and its opponent's evasion statistics.

How much damage is dealt is based on the attacker's attack and its opponent's defense statistics.

Once any of the two opponents' HP reaches `0`, it is defeated, and the other wins the fight.

Both opponents in a fight gain an arbitrary amount of exp determined by the service.

In all circumstances, winning a fight provides more exp than losing it.

### Leaderboard

The player can view a leaderboard of the best `10` barbarians, by level and experience.

Accessing the leaderboard can be done by swiping right from the home screen.

Swiping left from the leaderboard leads back to the home screen.

### Battle history

The player can, at all time, view a history of their barbarian's battles.

This history includes battles initiated by other players.

Accessing the battle history can be done by swiping left from the home screen.

Swiping right from the battle history leads back to the home screen.

### Notifications

Once every `60 minutes`, starting from when the application is closed, and unless the application is opened again,
it will automatically communicate with the service, en enquire about fights initiated by other users,
that would involve the player's barbarian.

If any such fight happened, the application will send out a notification on the device,
indicating how many battles has the barbarian fought, and how many level or exp points it has won,
since the application was last opened.

Interacting with this application (simple tap) will open the application.

Discarding the application will just make it disappear until the application fires it again.

If the application sends a notification while one already exist, the old one will be replaced instead.

If the account connection gets invalidated, the application will catch the failure to connect
and stop the hourly notification update.

---

## Technical notes

Library dependencies are set to avoid conflicts, hence not being all on the latest available versions.

This especially is the case with some kotlin serialization modules,
that also comes as a sub-dependency of other utility we depend on.