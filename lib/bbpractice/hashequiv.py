import hashlib
import os
import stat

import bb
import bb.siggen


def output_hash(path, sigfile, task, d):
    root = os.path.abspath(path)

    if not os.path.isdir(root):
        bb.fatal("output_hash expected an existing directory: %s" % root)

    digest = hashlib.sha256()
    header = b"PracticeOutputHash-v1\n"
    digest.update(header)

    if sigfile:
        sigfile.write(header)

    for current, dirs, files in os.walk(root, topdown=True, followlinks=False):
        dirs.sort()
        files.sort()

        for name in sorted(dirs + files):
            full_path = os.path.join(current, name)
            relative_path = os.path.relpath(full_path, root)
            info = os.lstat(full_path)

            if stat.S_ISLNK(info.st_mode):
                kind = b"symlink"
                payload = os.fsencode(os.readlink(full_path))
            elif stat.S_ISDIR(info.st_mode):
                kind = b"directory"
                payload = b""
            elif stat.S_ISREG(info.st_mode):
                kind = b"file"
                content_digest = hashlib.sha256()
                with open(full_path, "rb") as output_file:
                    while True:
                        chunk = output_file.read(1024 * 1024)
                        if not chunk:
                            break
                        content_digest.update(chunk)
                payload = content_digest.hexdigest().encode("ascii")
            else:
                bb.fatal("Unsupported output file type: %s" % full_path)

            entry = b"\0".join((
                os.fsencode(relative_path),
                kind,
                ("%o" % stat.S_IMODE(info.st_mode)).encode("ascii"),
            )) + b"\0"

            record = entry + len(payload).to_bytes(8, "big") + payload + b"\n"
            digest.update(record)

            if sigfile:
                sigfile.write(record)

    return digest.hexdigest()


class SignatureGeneratorPracticeEquivHash(
    bb.siggen.SignatureGeneratorUniHashMixIn,
    bb.siggen.SignatureGeneratorBasicHash,
):
    name = "PracticeEquivHash"

    def init_rundepcheck(self, data):
        super().init_rundepcheck(data)
        self.server = data.getVar("BB_HASHSERVE")
        self.method = data.getVar("SSTATE_HASHEQUIV_METHOD")

        if not self.server:
            bb.fatal("PracticeEquivHash requires BB_HASHSERVE")
        if not self.method:
            bb.fatal("PracticeEquivHash requires SSTATE_HASHEQUIV_METHOD")


bb.siggen.SignatureGeneratorPracticeEquivHash = SignatureGeneratorPracticeEquivHash
