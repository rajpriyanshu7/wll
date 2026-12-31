"""Reassemble the signed APK with unchanged payloads from the previous release."""
from pathlib import Path
from hashlib import sha256
import base64, gzip, json
root=Path(__file__).resolve().parent
original=b''.join((root.parent/'v3'/'parts'/('ASH-3.0.apk.%02d'%i)).read_bytes() for i in range(7))
if sha256(original).hexdigest()!='7097d7b9cef065f798391f24c3a4bd3d2d4b8ee491f8baa9727ca9cce50a0f91':
    raise ValueError('Unexpected ASH 3 input')
blocks=json.loads(gzip.decompress((root/'changes.json.gz').read_bytes()))
with open('ASH-4.0.apk','wb') as apk:
    for block in blocks:
        if isinstance(block,str):
            apk.write(base64.b64decode(block,validate=True))
        else:
            offset,size=block
            apk.write(original[offset:offset+size])
