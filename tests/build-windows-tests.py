from pathlib import Path
import subprocess,json
r=Path(__file__).resolve().parents[1];tools=r.parent.parent/'tools';out=r/'build/windows-tests';out.mkdir(parents=True,exist_ok=True)
(out/'NativeSync.cs').write_text((r/'windows-compact/NativeSync.cs').read_text())
(out/'NativeIdentity.cs').write_text((r/'windows-compact/NativeIdentity.cs').read_text())
(out/'JsonCompatibility.cs').write_text((r/'windows-compact/JsonCompatibility.cs').read_text())
test=(r/'tests/NativeWindowsTest.cs').read_text();begin=test.index('static class Data {');finish=test.index('class NativeWindowsTest',begin);test=test[:begin]+test[finish:]
(out/'NativeWindowsTest.cs').write_text(test)
view=(r/'windows-compact/NativeView.cs').read_text();usage=view[view.index('static class UsageMath'):view.rfind('\n}')];(out/'UsageMath.cs').write_text('using System;using System.Linq;using System.Collections.Generic;namespace RegainDhyan{'+usage+'}')
# DPAPI itself requires Windows; this test-only shim isolates lifecycle and storage behavior.
(out/'ProtectedDataFixture.cs').write_text('namespace RegainDhyan {static class ProtectedData {public static byte[] Protect(byte[] bytes,byte[] entropy,System.Security.Cryptography.DataProtectionScope scope)=>(byte[])bytes.Clone();public static byte[] Unprotect(byte[] bytes,byte[] entropy,System.Security.Cryptography.DataProtectionScope scope)=>(byte[])bytes.Clone();}}')
refs=next((tools/'dotnet/packs/Microsoft.NETCore.App.Ref').iterdir())/'ref/net8.0';lines=['/nologo','/target:exe','/langversion:latest','/nostdlib+','/out:'+str(out/'NativeWindowsTest.dll')];lines+=['/reference:'+str(p) for p in refs.glob('*.dll')];lines+=['/reference:'+str(tools/'dotnet/sdk/8.0.426/System.Security.Cryptography.ProtectedData.dll')];lines+=[str(p) for p in out.glob('*.cs')];rsp=out/'compile.rsp';rsp.write_text('\n'.join(lines));subprocess.run([str(tools/'dotnet/dotnet'),'exec',str(tools/'dotnet/sdk/8.0.426/Roslyn/bincore/csc.dll'),'@'+str(rsp)],check=True)
(out/'NativeWindowsTest.runtimeconfig.json').write_text(json.dumps({'runtimeOptions':{'tfm':'net8.0','framework':{'name':'Microsoft.NETCore.App','version':'8.0.0'}}}));import shutil
shutil.copy2(tools/'dotnet/sdk/8.0.426/System.Security.Cryptography.ProtectedData.dll',out/'System.Security.Cryptography.ProtectedData.dll')
