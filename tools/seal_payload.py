#!/usr/bin/env python3
"""Seal the payload apk into the stub's asset slot.

Asset layout consumed by AssetHelper + PayloadCipher:
    4 byte big-endian header length (0), then a 12 byte random IV, then the
    payload sealed with AES-256-GCM under SHA-256(secret).

Usage:
    python tools/seal_payload.py --verify <asset>
    python tools/seal_payload.py <payload.apk>
"""
import hashlib
import pathlib
import sys

from cryptography.hazmat.primitives.ciphers.aead import AESGCM

SECRET = b"vppz4.aX=qv!;%JT"
ASSET = pathlib.Path("app/src/main/assets/data/p.bin")


def _key() -> bytes:
    return hashlib.sha256(SECRET).digest()


def seal(plain: bytes) -> bytes:
    import os

    iv = os.urandom(12)
    sealed = AESGCM(_key()).encrypt(iv, plain, None)
    return (0).to_bytes(4, "big") + iv + sealed


def unseal(blob: bytes) -> bytes:
    if len(blob) <= 4 + 12 + 16:
        raise ValueError("asset too short")
    header_length = int.from_bytes(blob[0:4], "big")
    offset = 4 + header_length
    if offset <= 0 or offset + 12 + 16 > len(blob):
        raise ValueError("bad header length")
    iv = blob[offset:offset + 12]
    return AESGCM(_key()).decrypt(iv, blob[offset + 12:], None)


def main() -> int:
    if len(sys.argv) == 3 and sys.argv[1] == "--verify":
        path = pathlib.Path(sys.argv[2])
        if not path.is_file():
            print("missing asset: %s" % path)
            return 1
        plain = unseal(path.read_bytes())
        print("round trip %d bytes, magic %r" % (len(plain), plain[:4]))
        return 0 if plain[:2] == b"PK" else 1

    if len(sys.argv) != 2:
        print(__doc__)
        return 2

    source = pathlib.Path(sys.argv[1])
    if not source.is_file():
        print("missing payload: %s" % source)
        return 1

    plain = source.read_bytes()
    if plain[:2] != b"PK":
        print("payload is not a zip")
        return 1

    blob = seal(plain)
    if unseal(blob) != plain:
        print("round trip check failed")
        return 1

    ASSET.parent.mkdir(parents=True, exist_ok=True)
    ASSET.write_bytes(blob)
    print("sealed %d -> %d bytes into %s" % (len(plain), len(blob), ASSET))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
