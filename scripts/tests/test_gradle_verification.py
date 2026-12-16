from __future__ import annotations

import contextlib
import importlib.util
import io
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch


ROOT = Path(__file__).resolve().parents[2]
SCRIPT = ROOT / "scripts" / "check-gradle-verification.py"
SPEC = importlib.util.spec_from_file_location("check_gradle_verification", SCRIPT)
assert SPEC and SPEC.loader
CHECKER = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(CHECKER)

PRIMARY = "8b4103cc1412eb838a33c36b0e5c6e63bd0cace4c30ab9658f3861e41fc08389"
PORTAL = "45c2d0d6f1f62b1f724900693d48a68f58be3d73602e29f9167489d2332a5fb6"
MARKER_GROUP = "org.jetbrains.kotlin.android"
MARKER_NAME = "org.jetbrains.kotlin.android.gradle.plugin"
MARKER_POM = f"{MARKER_NAME}-2.2.21.pom"


def metadata(group: str, name: str, artifact: str, checksum_body: str = "") -> str:
    if checksum_body:
        checksum = (
            f'<sha256 value="{PRIMARY}" origin="{CHECKER.VERIFIED_ORIGIN}">'
            f"{checksum_body}</sha256>"
        )
    else:
        checksum = f'<sha256 value="{PRIMARY}" origin="{CHECKER.VERIFIED_ORIGIN}"/>'
    return f"""<?xml version="1.0" encoding="UTF-8"?>
<verification-metadata xmlns="https://schema.gradle.org/dependency-verification">
   <configuration>
      <verify-metadata>true</verify-metadata>
      <verify-signatures>false</verify-signatures>
   </configuration>
   <components>
      <component group="{group}" name="{name}" version="2.2.21">
         <artifact name="{artifact}">
            {checksum}
         </artifact>
      </component>
   </components>
</verification-metadata>
"""


class GradleVerificationTests(unittest.TestCase):
    def parse(self, text: str):
        temporary = tempfile.TemporaryDirectory()
        self.addCleanup(temporary.cleanup)
        path = Path(temporary.name) / "verification-metadata.xml"
        path.write_text(text, encoding="utf-8")
        return CHECKER.parse_metadata(path, set())

    def test_combined_check_shares_only_identical_downloads(self) -> None:
        common = (("https://example.org/file",), PRIMARY, "file")
        different_hash = (common[0], PORTAL, "file")
        different_source = (("https://example.org/other",), PRIMARY, "file")
        args = ["verify", "--online", "--strict-metadata", "strict", "smoke"]
        with (
            patch("sys.argv", args),
            patch.object(CHECKER, "parse_metadata", side_effect=[
                [common, different_hash], [common, different_source]
            ]),
            patch.object(CHECKER, "verify_remote") as verify,
            contextlib.redirect_stdout(io.StringIO()),
        ):
            self.assertEqual(CHECKER.main(), 0)
        self.assertCountEqual(
            [c.args[0] for c in verify.call_args_list], [common, different_hash, different_source]
        )

    def test_combined_check_keeps_smoke_local_trust_out_of_sdk(self) -> None:
        smoke = str(ROOT / "smoke/android/gradle/verification-metadata.xml")
        args = [
            "verify", "--online", "--allow-local-trust", "io.github.aimalygin:xray-rust-mobile",
            "--strict-metadata", smoke, smoke,
        ]
        with (
            patch("sys.argv", args),
            patch.object(CHECKER, "verify_online") as online,
            contextlib.redirect_stderr(io.StringIO()) as err,
        ):
            self.assertEqual(CHECKER.main(), 1)
        self.assertIn("trusted artifacts differ", err.getvalue())
        online.assert_not_called()

    def test_marker_pom_also_trusts_a_portal_digest_checked_on_the_portal(self) -> None:
        items = self.parse(
            metadata(MARKER_GROUP, MARKER_NAME, MARKER_POM, f'<also-trust value="{PORTAL}"/>')
        )
        self.assertEqual(len(items), 2)
        urls, checksum, _ = items[0]
        self.assertEqual(checksum, PRIMARY)
        self.assertEqual(urls[0].split("/org/")[0], CHECKER.CENTRAL_ROOT)
        portal_urls, portal_checksum, label = items[1]
        self.assertEqual(portal_checksum, PORTAL)
        self.assertEqual(
            portal_urls,
            (
                f"{CHECKER.PLUGIN_ROOT}/org/jetbrains/kotlin/android/{MARKER_NAME}/2.2.21/"
                f"{MARKER_POM}",
            ),
        )
        self.assertIn("Plugin Portal marker", label)

    def test_only_a_marker_pom_may_also_trust(self) -> None:
        for name, artifact in (
            (MARKER_NAME, f"{MARKER_NAME}-2.2.21.jar"),
            ("kotlin-gradle-plugin", "kotlin-gradle-plugin-2.2.21.pom"),
        ):
            with self.subTest(artifact=artifact):
                with self.assertRaisesRegex(CHECKER.VerificationError, "only a plugin marker POM"):
                    self.parse(
                        metadata(MARKER_GROUP, name, artifact, f'<also-trust value="{PORTAL}"/>')
                    )

    def test_malformed_or_duplicate_also_trust_is_rejected(self) -> None:
        cases = {
            "malformed": f'<also-trust value="{PORTAL[:-1]}"/>',
            "extra attribute": f'<also-trust value="{PORTAL}" origin="x"/>',
            "other element": f'<sha512 value="{PORTAL}"/>',
            "duplicate": f'<also-trust value="{PRIMARY}"/>',
        }
        for case, body in cases.items():
            with self.subTest(case=case):
                with self.assertRaises(CHECKER.VerificationError):
                    self.parse(metadata(MARKER_GROUP, MARKER_NAME, MARKER_POM, body))

    def test_checked_in_metadata_trusts_the_portal_kotlin_android_marker(self) -> None:
        for relative in (
            "android/gradle/verification-metadata.xml",
            "smoke/android/gradle/verification-metadata.xml",
        ):
            with self.subTest(metadata=relative):
                allowed = (
                    {("io.github.aimalygin", "xray-rust-mobile")}
                    if relative.startswith("smoke/")
                    else set()
                )
                items = CHECKER.parse_metadata(ROOT / relative, allowed)
                portal = [
                    item
                    for item in items
                    if item[2].startswith(f"{MARKER_GROUP}:{MARKER_NAME}:")
                    and item[0][0].startswith(CHECKER.PLUGIN_ROOT)
                    and len(item[0]) == 1
                ]
                self.assertEqual(len(portal), 1, portal)


if __name__ == "__main__":
    unittest.main()
