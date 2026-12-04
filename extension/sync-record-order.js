// Offscreen events may be queued while other browser work runs. Never apply an older snapshot.
export function mergeRemote(previous,incoming){const next={...previous};for(const r of incoming){const old=next[r.id];if(!old||r.updatedAt>old.updatedAt||(r.updatedAt===old.updatedAt&&r.rev>old.rev))next[r.id]=r;}return next;}
