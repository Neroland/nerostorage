import za.co.neroland.gradle.nerolandNode

// A MinecraftForge node (:forge:<mc>). Everything shared - ForgeGradle, JarJar, the legacy renamer and mixin refmap,
// common/ source, Maven publishing, Neroland Core, Sentry, mods.toml tokens, the wiki bundle, runs, ecjCheck - is
// za.co.neroland.forge; this file holds what NeroStorage does differently.
plugins {
    id("za.co.neroland.forge")
}

// NeroLogistics and NeroTech, compileOnly against their public APIs (compat/*); never shipped or required.
dependencies {
    nerolandNode.siblingCompileOnly("nerologistics", rootProject.property("nerologistics_version").toString())
    nerolandNode.siblingCompileOnly("nerotech", rootProject.property("nerotech_version").toString())
}
