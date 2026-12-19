plugins {
    id("dev.kikugie.stonecutter")
    id("org.polyfrost.mod.root")
}

stonecutter active "26.4-fabric" /* [SC] DO NOT EDIT */

polyfrost {
    replacements {
        legacyNames()
        classTweakerNamed()
    }
    format { ratchetFrom = "origin/main" }
}
