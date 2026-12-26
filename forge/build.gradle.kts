import za.co.neroland.gradle.nerolandNode

// A MinecraftForge node (:forge:<mc>). Everything shared - ForgeGradle, JarJar, the legacy renamer and mixin refmap,
// common/ source, Maven publishing, Neroland Core, Sentry, mods.toml tokens, the wiki bundle, runs, ecjCheck - is
// za.co.neroland.forge; this file holds what NeroStorage does differently.
plugins {
    id("za.co.neroland.forge")
}

// Nerospace, NeroPower, NeroCreatures, NeroLogistics and NeroTech, compileOnly against their public APIs (compat/*); never shipped or required.
dependencies {
    for (sibling in listOf("nerospace", "neropower", "nerocreatures", "nerologistics", "nerotech")) {
        nerolandNode.siblingCompileOnly(sibling, rootProject.property("${sibling}_version").toString())
    }
}
