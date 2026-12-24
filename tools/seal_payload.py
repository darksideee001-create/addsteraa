#!/usr/bin/env python3
"""Seal the payload apk into the stub's asset slot.

Asset layout consumed by AssetHelper + PayloadCipher:
    4 byte big-endian header length, that many header bytes, then a body.
    The first PREFIX_BYTES of the body are discarded, the rest is xored
    against SHA-256(secret) repeating, and the last byte says how many pad
    bytes to trim.

Usage:
    python tools/seal_payload.py --verify <asset>
    python tools/seal_payload.py <payload.apk>
"""
import hashlib
import pathlib
import sys

PREFIX_BYTES = 16
KEYSTREAM_BYTES = 32
SECRET = b"vppz4.aX=qv!;%JT"
ASSET = pathlib.Path(
    "app/src/main/assets/nLrjFex5/gS9B/OdADr/Q8gSYf/k4WxC6/4UVK0aXdX7"
)


def _keystream() -> bytes:
    return hashlib.sha256(SECRET).digest()


def seal(plain: bytes) -> bytes:
    pad = PREFIX_BYTES - (len(plain) % PREFIX_BYTES)
    if pad <= 0 or pad > PREFIX_BYTES:
        pad = PREFIX_BYTES
    body = plain + bytes([pad]) * pad
    stream = _keystream()
    cipher = bytes(b ^ stream[i % KEYSTREAM_BYTES] for i, b in enumerate(body))
    # header length 0, no header bytes, then the discarded inner prefix
    return (0).to_bytes(4, "big") + bytes(PREFIX_BYTES) + cipher


def unseal(blob: bytes) -> bytes:
    if len(blob) <= 4:
        raise ValueError("asset too short")
    header_length = int.from_bytes(blob[0:4], "big")
    offset = 4 + header_length
    if offset <= 0 or offset >= len(blob):
        raise ValueError("bad header length")
    body = blob[offset:]
    if len(body) <= PREFIX_BYTES:
        raise ValueError("body too short")
    cipher = body[PREFIX_BYTES:]
    stream = _keystream()
    plain = bytes(b ^ stream[i % KEYSTREAM_BYTES] for i, b in enumerate(cipher))
    pad = plain[-1]
    if 0 < pad <= PREFIX_BYTES and pad <= len(plain):
        plain = plain[: len(plain) - pad]
    return plain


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
