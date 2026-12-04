liquidGL 3.0.0, commit 88f681ab7035fd55b04f63edff1841e32c4199e9.
Source: https://github.com/naughtyduk/liquidGL

Local compatibility guard: the inline blob worker is disabled when window.__liquidGLDisableWorker__ is true. Chrome MV3 forbids this worker; Regain uses a static, local background scene and needs no heavy dynamic rasterization. No license-excluded demo assets are included.

Opt-in static-scene mode: `__liquidGLStaticScene__` stops the perpetual requestAnimationFrame ticker. Dhyan requests a frame on initialization, resize, scroll and theme changes; asynchronous texture capture retains upstream redraws. Dynamic library consumers keep the original ticker when the flag is absent.
