package app.template.patches.eink

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_BRAVE
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION = "Lapp/template/extension/EinkPolicies;"

// Chromiums AppRestrictionsProvider (in 1.101.67 "nd0.c"): liest die Verwaltungs-Richtlinien der App
// von Android. Brave schaltet Rewards, Wallet usw. ueber genau diese Richtlinien offiziell ab.
private object AppRestrictionsFingerprint : Fingerprint(
    returnType = "Landroid/os/Bundle;",
    parameters = listOf("Landroid/os/UserManager;", "Ljava/lang/String;"),
    filters = listOf(
        methodCall(definingClass = "Landroid/os/UserManager;", name = "getApplicationRestrictions"),
    ),
)

// Ein Patch je Richtlinie, damit jede einzeln an- und abwaehlbar ist. Jeder haengt seinen Aufruf direkt
// hinter das move-result-object; eigene Java-Methoden je Richtlinie, damit keine freien Register noetig sind.
private fun policyPatch(title: String, text: String, helper: String) = patch(
    name = "E-Ink: $title",
    description = text,
    default = true
) {
    compatibleWith(COMPATIBILITY_BRAVE)

    dependsOn(menuEntry(helper))

    extendWith("extensions/extension.mpe")

    execute {
        val index = AppRestrictionsFingerprint.instructionMatches[0].index
        val method = AppRestrictionsFingerprint.method
        val register = method.getInstruction<OneRegisterInstruction>(index + 1).registerA
        method.addInstructions(
            index + 2,
            """
                invoke-static {v$register}, $EXTENSION->$helper(Landroid/os/Bundle;)Landroid/os/Bundle;
                move-result-object v$register
            """
        )
    }
}

@Suppress("unused")
val rewardsOffPatch = policyPatch(
    "Brave Rewards aus",
    "Entfernt Brave Rewards (Belohnungen, BAT-Symbol).",
    "rewards"
)

@Suppress("unused")
val walletOffPatch = policyPatch(
    "Brave Wallet aus",
    "Entfernt das Krypto-Wallet.",
    "wallet"
)

@Suppress("unused")
val newsOffPatch = policyPatch(
    "Brave News aus",
    "Entfernt Brave News.",
    "news"
)

@Suppress("unused")
val vpnOffPatch = policyPatch(
    "Brave VPN aus",
    "Entfernt das (kostenpflichtige) Brave VPN.",
    "vpn"
)

@Suppress("unused")
val talkOffPatch = policyPatch(
    "Brave Talk aus",
    "Entfernt Brave Talk (Videoanrufe).",
    "talk"
)

@Suppress("unused")
val leoOffPatch = policyPatch(
    "Leo (KI) aus",
    "Entfernt den KI-Assistenten Leo.",
    "leo"
)

@Suppress("unused")
val playlistOffPatch = policyPatch(
    "Playlist aus",
    "Entfernt die Brave-Playlist.",
    "playlist"
)

@Suppress("unused")
val p3aOffPatch = policyPatch(
    "Nutzungsstatistik aus",
    "Sendet keine Produktstatistik (P3A) an Brave.",
    "p3a"
)

@Suppress("unused")
val statsPingOffPatch = policyPatch(
    "Nutzungs-Ping aus",
    "Sendet keinen täglichen Nutzungs-Ping an Brave.",
    "statsPing"
)

@Suppress("unused")
val webDiscoveryOffPatch = policyPatch(
    "Web Discovery aus",
    "Nimmt nicht am Web Discovery Project teil.",
    "webDiscovery"
)
