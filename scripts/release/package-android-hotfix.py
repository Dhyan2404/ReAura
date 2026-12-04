from pathlib import Path
import zipfile,hashlib
r=Path(__file__).resolve().parent;out=r.parent.parent/'deliverables';p=out/'Dhyan-17.0.0-Source.zip'
exclude={'node_modules','build','private-signing','.git','.cache','__pycache__'}
with zipfile.ZipFile(p,'w',zipfile.ZIP_DEFLATED,compresslevel=6) as z:
 for f in sorted(r.rglob('*')):
  rel=f.relative_to(r)
  if not f.is_file() or any(part in exclude or part.startswith('.') for part in rel.parts):continue
  if f.suffix.lower() in {'.p12','.jks','.keystore','.log','.pyc'} or f.name=='signing-password.txt':continue
  z.write(f,'Regain-Dhyan-Source/'+rel.as_posix())
for f in [p,out/'Dhyan-17.0.0.apk']:
 with zipfile.ZipFile(f) as z:
  assert z.testzip() is None
  assert not any(any(term in n.lower() for term in ['private-signing/','signing-password.txt','.p12','.jks','/build/ui-']) for n in z.namelist())
 print(f.name,f.stat().st_size,hashlib.sha256(f.read_bytes()).hexdigest())
