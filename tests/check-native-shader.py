"""Compile the exact Android shader strings with Skia's runtime-effect compiler.
This checks shader syntax, not Android hardware or accessibility service behavior.
"""
import pathlib,re,json,skia
root=pathlib.Path(__file__).resolve().parents[1];source=(root/'android/src/com/dhyan/regain/LiquidSurface.java').read_text()
def string_constants(text):return ''.join(json.loads(x) for x in re.findall(r'"(?:\\.|[^"\\])*"',text))
scene=string_constants(source.split('static final String SCENE=',1)[1].split('static final String SOURCE=',1)[0])
parts=source.split('static final String SOURCE=',1)[1].split('+SCENE+',1)
shader=string_constants(parts[0])+scene+string_constants(parts[1].rsplit(';',1)[0])
for name,code in [('surface',shader),('scene','uniform float2 sceneSize;'+scene+'half4 main(float2 p){return half4(scene(p,sceneSize,0.),1.);}')]:
 effect=skia.RuntimeEffect.MakeForShader(code);assert effect;print('Native '+name+' shader compiled')
