package app.template.patches.eink

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_BRAVE

private const val EXTENSION = "Lapp/template/extension/EinkFlags;"

// Die Methode, die "chrome-native://newtab/" in die tatsächliche Adresse umwandelt (Klasse
// heißt in 1.101.67 "eml", Methode "a"). Gefunden wird sie an ihren Texten, nicht an den Namen.
private object NewTabUrlFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("chrome://newtab/", "chrome://history/", "chrome://bookmarks/"),
)

@Suppress("unused")
val newTabHomepagePatch = patch(
    name = "E-Ink: Neue Tabs öffnen die Startseite",
    description = "Neue Tabs zeigen die eingestellte Startseite statt des bunten Neuer-Tab-Bildschirms.",
    default = true
) {
    compatibleWith(COMPATIBILITY_BRAVE)

    dependsOn(menuEntry("newtab"))

    extendWith("extensions/extension.mpe")

    execute {
        // p1 ist der String-Parameter (p0 = this). Danach läuft die Originallogik mit der neuen Adresse.
        NewTabUrlFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p1}, $EXTENSION->homepageForNewTab(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p1
            """
        )
    }
}
