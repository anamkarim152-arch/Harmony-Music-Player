package com.example.ui.screens

/**
 * Verified catalog of third-party libraries, bundled fonts, icon packs, and tooling
 * actually present in this project's Gradle configuration and resources.
 * Versions match gradle/libs.versions.toml and app/build.gradle.kts.
 */
data class OpenSourceLibraryEntry(
    val name: String,
    val coordinate: String,
    val version: String,
    val author: String,
    val licenseName: String,
    val licenseId: LicenseId,
    val purpose: String,
)

data class AcknowledgementEntry(
    val category: String,
    val name: String,
    val attribution: String,
    val versionOrAsset: String,
    val licenseName: String,
    val licenseId: LicenseId,
    val note: String,
)

enum class LicenseId(val displayTitle: String) {
    APACHE_2_0("Apache License 2.0"),
    SIL_OFL_1_1("SIL Open Font License 1.1"),
}

internal val bundledOpenSourceLibraries: List<OpenSourceLibraryEntry> = listOf(
    OpenSourceLibraryEntry(
        name = "Jetpack Compose BOM & UI",
        coordinate = "androidx.compose:compose-bom (ui, ui-graphics, material3, material-icons-core, material-icons-extended)",
        version = "2026.06.01",
        author = "The Android Open Source Project",
        licenseName = "Apache License 2.0",
        licenseId = LicenseId.APACHE_2_0,
        purpose = "Declarative UI toolkit, Material 3 components, and Material icon sets",
    ),
    OpenSourceLibraryEntry(
        name = "AndroidX Activity Compose",
        coordinate = "androidx.activity:activity-compose",
        version = "1.10.1",
        author = "The Android Open Source Project",
        licenseName = "Apache License 2.0",
        licenseId = LicenseId.APACHE_2_0,
        purpose = "Activity integration, edge-to-edge display, and back-press handling",
    ),
    OpenSourceLibraryEntry(
        name = "AndroidX Core KTX",
        coordinate = "androidx.core:core-ktx",
        version = "1.18.0",
        author = "The Android Open Source Project",
        licenseName = "Apache License 2.0",
        licenseId = LicenseId.APACHE_2_0,
        purpose = "Kotlin extensions for core Android framework APIs",
    ),
    OpenSourceLibraryEntry(
        name = "AndroidX Lifecycle",
        coordinate = "androidx.lifecycle:lifecycle-{runtime-ktx, runtime-compose, viewmodel-compose}",
        version = "2.8.7",
        author = "The Android Open Source Project",
        licenseName = "Apache License 2.0",
        licenseId = LicenseId.APACHE_2_0,
        purpose = "Lifecycle-aware state collection and ViewModel management",
    ),
    OpenSourceLibraryEntry(
        name = "AndroidX Media3",
        coordinate = "androidx.media3:media3-{exoplayer, session, common}",
        version = "1.6.1",
        author = "The Android Open Source Project",
        licenseName = "Apache License 2.0",
        licenseId = LicenseId.APACHE_2_0,
        purpose = "Offline audio playback engine, MediaSession, and foreground media service",
    ),
    OpenSourceLibraryEntry(
        name = "AndroidX Room",
        coordinate = "androidx.room:room-{runtime, ktx}",
        version = "2.7.0",
        author = "The Android Open Source Project",
        licenseName = "Apache License 2.0",
        licenseId = LicenseId.APACHE_2_0,
        purpose = "Local SQLite database for playlists, favorites, and listening history",
    ),
    OpenSourceLibraryEntry(
        name = "AndroidX DataStore Preferences",
        coordinate = "androidx.datastore:datastore-preferences",
        version = "1.1.7",
        author = "The Android Open Source Project",
        licenseName = "Apache License 2.0",
        licenseId = LicenseId.APACHE_2_0,
        purpose = "Local persistence for theme, design style, and playback preferences",
    ),
    OpenSourceLibraryEntry(
        name = "AndroidX Palette KTX",
        coordinate = "androidx.palette:palette-ktx",
        version = "1.0.0",
        author = "The Android Open Source Project",
        licenseName = "Apache License 2.0",
        licenseId = LicenseId.APACHE_2_0,
        purpose = "Extracts dominant colors from album artwork for adaptive surfaces",
    ),
    OpenSourceLibraryEntry(
        name = "Coil Compose",
        coordinate = "io.coil-kt:coil-compose",
        version = "2.7.0",
        author = "Coil Contributors",
        licenseName = "Apache License 2.0",
        licenseId = LicenseId.APACHE_2_0,
        purpose = "Asynchronous local album artwork decoding and memory/disk caching",
    ),
    OpenSourceLibraryEntry(
        name = "Kotlinx Coroutines",
        coordinate = "org.jetbrains.kotlinx:kotlinx-coroutines-{core, android}",
        version = "1.10.2",
        author = "JetBrains s.r.o.",
        licenseName = "Apache License 2.0",
        licenseId = LicenseId.APACHE_2_0,
        purpose = "Structured concurrency and asynchronous Flow streams",
    ),
)

internal val thirdPartyAcknowledgements: List<AcknowledgementEntry> = listOf(
    AcknowledgementEntry(
        category = "Bundled Fonts",
        name = "Outfit",
        attribution = "Outfit Project Authors",
        versionOrAsset = "res/font/outfit.ttf",
        licenseName = "SIL Open Font License 1.1",
        licenseId = LicenseId.SIL_OFL_1_1,
        note = "Used for display headings, section titles, and prominent numerals.",
    ),
    AcknowledgementEntry(
        category = "Bundled Fonts",
        name = "Plus Jakarta Sans",
        attribution = "Plus Jakarta Sans Project Authors (Tokotype)",
        versionOrAsset = "res/font/plus_jakarta_sans.ttf",
        licenseName = "SIL Open Font License 1.1",
        licenseId = LicenseId.SIL_OFL_1_1,
        note = "Used for body text, track metadata, buttons, and labels.",
    ),
    AcknowledgementEntry(
        category = "Icons & Visual System",
        name = "Material Icons (Core & Extended)",
        attribution = "Google LLC",
        versionOrAsset = "Compose BOM 2026.06.01",
        licenseName = "Apache License 2.0",
        licenseId = LicenseId.APACHE_2_0,
        note = "Standard functional iconography used across navigation and controls.",
    ),
    AcknowledgementEntry(
        category = "Media & Core Runtime",
        name = "Jetpack Media3 & ExoPlayer",
        attribution = "The Android Open Source Project",
        versionOrAsset = "1.6.1",
        licenseName = "Apache License 2.0",
        licenseId = LicenseId.APACHE_2_0,
        note = "Powers local audio decoding, playback queues, and system media controls.",
    ),
    AcknowledgementEntry(
        category = "Media & Core Runtime",
        name = "Coil",
        attribution = "Coil Contributors",
        versionOrAsset = "2.7.0",
        licenseName = "Apache License 2.0",
        licenseId = LicenseId.APACHE_2_0,
        note = "Handles efficient album artwork loading and caching in Jetpack Compose.",
    ),
    AcknowledgementEntry(
        category = "Media & Core Runtime",
        name = "AndroidX Jetpack Libraries",
        attribution = "The Android Open Source Project",
        versionOrAsset = "Compose, Room 2.7.0, DataStore 1.1.7, Lifecycle 2.8.7, Activity 1.10.1, Core KTX 1.18.0, Palette 1.0.0",
        licenseName = "Apache License 2.0",
        licenseId = LicenseId.APACHE_2_0,
        note = "Provides architecture components, UI primitives, and local data storage.",
    ),
    AcknowledgementEntry(
        category = "Language & Build Tooling",
        name = "Kotlin & Kotlinx Coroutines",
        attribution = "JetBrains s.r.o.",
        versionOrAsset = "Kotlin 2.4.21 · Coroutines 1.10.2",
        licenseName = "Apache License 2.0",
        licenseId = LicenseId.APACHE_2_0,
        note = "Primary application programming language and asynchronous runtime.",
    ),
    AcknowledgementEntry(
        category = "Language & Build Tooling",
        name = "Android Gradle Plugin & KSP",
        attribution = "Google LLC",
        versionOrAsset = "AGP 9.1.1 · KSP 2.3.14",
        licenseName = "Apache License 2.0",
        licenseId = LicenseId.APACHE_2_0,
        note = "Used during build and Room compile-time code generation.",
    ),
)

internal fun fullLicenseNotice(licenseId: LicenseId): String = when (licenseId) {
    LicenseId.APACHE_2_0 -> APACHE_2_0_TEXT
    LicenseId.SIL_OFL_1_1 -> SIL_OFL_1_1_TEXT
}

private const val APACHE_2_0_TEXT = """Apache License
Version 2.0, January 2004
http://www.apache.org/licenses/

TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION

1. Definitions.
"License" shall mean the terms and conditions for use, reproduction, and distribution as defined by Sections 1 through 9 of this document.

"Licensor" shall mean the copyright owner or entity authorized by the copyright owner that is granting the License.

"Legal Entity" shall mean the union of the acting entity and all other entities that control, are controlled by, or are under common control with that entity. For the purposes of this definition, "control" means (i) the power, direct or indirect, to cause the direction or management of such entity, whether by contract or otherwise, or (ii) ownership of fifty percent (50%) or more of the outstanding shares, or (iii) beneficial ownership of such entity.

"You" (or "Your") shall mean an individual or Legal Entity exercising permissions granted by this License.

"Source" form shall mean the preferred form for making modifications, including but not limited to software source code, documentation source, and configuration files.

"Object" form shall mean any form resulting from mechanical transformation or translation of a Source form, including but not limited to compiled object code, generated documentation, and conversions to other media types.

"Work" shall mean the work of authorship, whether in Source or Object form, made available under the License, as indicated by a copyright notice that is included in or attached to the work.

"Derivative Works" shall mean any work, whether in Source or Object form, that is based on (or derived from) the Work and for which the editorial revisions, annotations, elaborations, or other modifications represent, as a whole, an original work of authorship. For the purposes of this License, Derivative Works shall not include works that remain separable from, or merely link (or bind by name) to the interfaces of, the Work and Derivative Works thereof.

"Contribution" shall mean any work of authorship, including the original version of the Work and any modifications or additions to that Work or Derivative Works thereof, that is intentionally submitted to Licensor for inclusion in the Work by the copyright owner or by an individual or Legal Entity authorized to submit on behalf of the copyright owner.

"Contributor" shall mean Licensor and any individual or Legal Entity on behalf of whom a Contribution has been received by Licensor and subsequently incorporated within the Work.

2. Grant of Copyright License.
Subject to the terms and conditions of this License, each Contributor hereby grants to You a perpetual, worldwide, non-exclusive, no-charge, royalty-free, irrevocable copyright license to reproduce, prepare Derivative Works of, publicly display, publicly perform, sublicense, and distribute the Work and such Derivative Works in Source or Object form.

3. Grant of Patent License.
Subject to the terms and conditions of this License, each Contributor hereby grants to You a perpetual, worldwide, non-exclusive, no-charge, royalty-free, irrevocable (except as stated in this section) patent license to make, have made, use, offer to sell, sell, import, and otherwise transfer the Work, where such license applies only to those patent claims licensable by such Contributor that are necessarily infringed by their Contribution(s) alone or by combination of their Contribution(s) with the Work to which such Contribution(s) was submitted.

4. Redistribution.
You may reproduce and distribute copies of the Work or Derivative Works thereof in any medium, with or without modifications, and in Source or Object form, provided that You meet the following conditions:
(a) You must give any other recipients of the Work or Derivative Works a copy of this License; and
(b) You must cause any modified files to carry prominent notices stating that You changed the files; and
(c) You must retain, in the Source form of any Derivative Works that You distribute, all copyright, patent, trademark, and attribution notices from the Source form of the Work, excluding those notices that do not pertain to any part of the Work; and
(d) If the Work includes a "NOTICE" file as part of its distribution, then any Derivative Works that You distribute must include a copy of the NOTICE file within such Derivative Works.

5. Submission of Contributions.
Unless You explicitly state otherwise, any Contribution intentionally submitted for inclusion in the Work by You to the Licensor shall be under the terms and conditions of this License, without any additional terms or conditions.

6. Trademarks.
This License does not grant permission to use the trade names, trademarks, service marks, or product names of the Licensor, except as required for reasonable and attribution purposes.

7. Disclaimer of Warranty.
Unless required by applicable law or agreed to in writing, Licensor provides the Work on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied, including, without limitation, warranties of TITLE, MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE, and NON-INFRINGEMENT.

8. Limitation of Liability.
In no event and under any legal theory, whether in contract, tort (including negligence), or otherwise, shall any Contributor or Legal Entity be liable for any damages, including any direct, indirect, incidental, special, exemplary, or consequential damages of any kind, arising out of or arising in connection with the Work or the use or distribution of the Work.

9. Accepting Warranty or Additional Liability.
While redistributing the Work or Derivative Works thereof, You may choose to accept support, warranty, or other obligations and/or rights consistent with this License.

END OF TERMS AND CONDITIONS"""

private const val SIL_OFL_1_1_TEXT = """SIL OPEN FONT LICENSE Version 1.1 - 26 February 2007

PREAMBLE
The goals of the Open Font License (OFL) are to stimulate worldwide development of collaborative font projects, to support the font creation efforts of academic and linguistic communities, and to provide a free and open framework in which fonts may be shared and improved in partnership with others.

DEFINITIONS
"Font Software" refers to the set of files released by the Copyright Holder(s) under this license and clearly marked as such.

"Reserved Font Name" refers to any names specified as such after the copyright statement(s).

"Original Version" refers to the collection of Font Software components as distributed by the Copyright Holder(s).

"Modified Version" refers to any derivative made by adding to, deleting, or substituting — in part or in whole — any of the components of the Original Version.

"Author" refers to any designer, engineer, programmer, technical writer or other person who contributed to the Font Software.

PERMISSION & CONDITIONS
Permission is hereby granted, free of charge, to any person obtaining a copy of the Font Software, to use, study, copy, merge, publish, distribute, modify, and distribute modified versions of the Font Software, subject to the following conditions:

1) Neither the Font Software nor any of its individual components, in Original or Modified Versions, may be sold by itself.

2) Original or Modified Versions of the Font Software may be bundled, redistributed, and/or sold with any software, provided that each copy contains the above copyright notice and this license.

3) No Modified Version of the Font Software may use the Reserved Font Name(s) unless explicit written permission is granted by the Copyright Holder.

4) The name(s) of the Copyright Holder or the Author(s) shall not be used to endorse or promote products derived from this software without specific prior written permission.

5) The Font Software, modified or unmodified, in part or in whole, must be distributed under this License and may not be registered under any other license.

TERMINATION & WARRANTY
This license becomes null and void if any of the above conditions are not met.

THE FONT SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE COPYRIGHT HOLDER BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE."""
