"""Unit tests for tools/modrinth_upload.py security and deduplication guards (no network needed)."""

from pathlib import Path
import unittest

SCRIPT = Path(__file__).resolve().parent / "modrinth_upload.py"


class ModrinthUploadContractTest(unittest.TestCase):
    def setUp(self):
        self.text = SCRIPT.read_text(encoding="utf-8")

    def test_token_never_passed_on_curl_argv(self):
        self.assertNotIn('f"Authorization: {token}"', self.text)
        self.assertIn('"-K", str(cfg_file)', self.text)
        self.assertIn("os.chmod(cfg_file, 0o600)", self.text)

    def test_curl_returncode_and_redaction_checked(self):
        self.assertIn("check=False", self.text)
        self.assertIn("proc.returncode != 0", self.text)
        self.assertIn('body[:2000].replace(token, "[redacted]")', self.text)
        self.assertIn('stderr = (proc.stderr or "").replace(token, "[redacted]")', self.text)

    def test_requests_disable_redirects_and_check_project_fetch(self):
        self.assertGreaterEqual(self.text.count("allow_redirects=False"), 4)
        self.assertIn('check(session.get(f"{API}/project/{args.project}"', self.text)

    def test_deduplicates_by_project_and_sha256(self):
        self.assertIn('u.get("sha256") == digest and u.get("project") == args.project', self.text)
        self.assertIn('u.get("sha256") == digest and u.get("project") == project_id', self.text)


if __name__ == "__main__":
    unittest.main()
