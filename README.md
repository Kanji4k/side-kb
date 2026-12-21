# Sideways Knockback (Fabric, client-side)

When you hit a player, their model slides sideways (left/right alternating) and settles back.
Visual only: the real knockback on a server is decided by the server.
Triggers on every hit that actually lands (any weapon or item, bare hands, bows, tridents, snowballs, wind charges, fishing rods).
It detects the victim's hurt animation, so missed or cooldown-blocked clicks do nothing.

## Build
1. Install JDK 21.
2. Check https://fabricmc.net/develop and put the right versions in gradle.properties
   (minecraft_version, yarn_mappings, loader_version, fabric_version).
3. Run `gradle build` (or `./gradlew build` if you add the wrapper).
4. Jar: build/libs/sideways-knockback-1.0.0.jar -> put in .minecraft/mods with Fabric API.

## Tweak
Edit DISTANCE, DURATION, ALTERNATE, MELEE_WINDOW, RANGED_WINDOW at the top of SideKbClient.java.

## Get the jar from GitHub (no local setup)
1. Create a new GitHub repo and upload everything in this folder (including the hidden `.github` folder).
2. Open the repo's **Actions** tab. The `build` workflow runs on every push (or press "Run workflow").
3. When it finishes, open the run and download **sideways-knockback-jar** under Artifacts.
   Unzip it and use the jar that does NOT end in `-sources.jar`.
4. Put the jar in `.minecraft/mods` together with Fabric API.
If the build fails, open the failed step and send me the red error text.
