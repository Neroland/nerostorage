import za.co.neroland.gradle.nerolandNode

// A NeoForge node (:neoforge:<mc>). Everything shared - ModDevGradle, common/ source, Maven publishing, Neroland
// Core, Sentry JarJar, unit tests, neoforge.mods.toml tokens, the wiki bundle, runs, ecjCheck - is
// za.co.neroland.neoforge; this file holds what NeroStorage does differently.
plugins {
    id("za.co.neroland.neoforge")
}

// Nerospace, NeroPower, NeroCreatures, NeroLogistics and NeroTech, compileOnly against their public APIs (compat/*); never shipped or required.
dependencies {
    for (sibling in listOf("nerospace", "neropower", "nerocreatures", "nerologistics", "nerotech")) {
        nerolandNode.siblingCompileOnly(sibling, rootProject.property("${sibling}_version").toString())
    }
}

// The shared unit tests also read fixtures from common/src/test/resources.
sourceSets.test.get().resources.srcDir("${rootProject.projectDir}/common/src/test/resources")
